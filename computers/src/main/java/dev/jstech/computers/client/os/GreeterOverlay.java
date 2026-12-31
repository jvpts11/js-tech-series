/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.MachinePowerPayload;
import dev.jstech.computers.operation.payload.desktop.GreeterLoginPayload;
import dev.jstech.computers.operation.payload.desktop.GreeterPayload;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.GreeterSessions;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A Linux machine's greeter over its desktop, where more than one desktop is installed: LightDM's box on Mint, GDM's
 * middle on Ubuntu, Debian and Fedora, SDDM's clock and power buttons on a KDE system, each with its session menu.
 * Logging in remembers the session and comes up in it; until then it takes every click and key but Escape. There are
 * no passwords on these machines, so the password field is the dots and Enter.
 */
@PaletteHolder
@TextHolder
final class GreeterOverlay {

    private final DesktopState desktop;
    /* Where each clickable thing was drawn last, with what clicking it does. */
    private final List<Hit> hits = new ArrayList<>();
    @Nullable
    private GreeterPayload greeter;
    private String chosen = "";
    private boolean menuOpen;
    private boolean powerOpen;
    /* How each greeter is drawn. */
    private final Map<GreeterSessions.Greeter, IPainter> painters = new EnumMap<>(GreeterSessions.Greeter.class);

    private static final int FIELD_H = 12;
    private static final int ROW = 11;
    /* SDDM's power buttons: how far apart they stand at least, and the room kept between two of their words. */
    private static final int POWER_STEP = 45;
    private static final int POWER_GAP = 12;
    private static final int DROIDIX_DOTS = 5;
    private static final String DOTS = "\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022";
    /* What each distribution's name reads as at the foot of GDM. */
    private static final Map<String, String> DISTRIBUTIONS = Map.of("jsc:fedora", "fedora", "jsc:ubuntu", "ubuntu",
            "jsc:debian", "debian", "jsc:nixos", "nixos");
    /** The three greeters' colours, as the approved pictures draw them. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/greeters",
            new Colours(0xFF1E1E1E, 0xFFFFFFFF, 0xC0101410, 0xFF69B03B, 0xFF24252B, 0xFF000000, 0xFF3584E4,
                    0xFF3A3B45, 0xFFC0C4CC, 0xB0102030, 0xFF3DAEE9, 0xFF2E3238, 0xFF101010, 0xFF9A9A9A));

    private static final TextKey GUEST = TextKey.of("jsc.desktop.greeter.guest", "Guest Session");
    private static final TextKey SIGN_IN = TextKey.of("jsc.desktop.greeter.sign_in", "Sign In");
    private static final TextKey NOT_LISTED = TextKey.of("jsc.desktop.greeter.not_listed", "Not listed?");
    private static final TextKey SUSPEND = TextKey.of("jsc.desktop.greeter.suspend", "Suspend");
    private static final TextKey RESTART = TextKey.of("jsc.desktop.greeter.restart", "Restart");
    private static final TextKey SHUT_DOWN = TextKey.of("jsc.desktop.greeter.shut_down", "Shut Down");
    private static final TextKey SESSION = TextKey.of("jsc.desktop.greeter.session", "Desktop Session: %s");
    private static final TextKey LAYOUT = TextKey.of("jsc.desktop.greeter.layout", "Keyboard Layout: us");
    private static final TextKey X11 = TextKey.of("jsc.desktop.greeter.x11", "%s (X11)");
    private static final TextKey WAYLAND = TextKey.of("jsc.desktop.greeter.wayland", "%s (Wayland)");
    private static final TextKey ON_XORG = TextKey.of("jsc.desktop.greeter.on_xorg", "%s on Xorg");
    private static final TextKey CHECK = TextKey.of("jsc.desktop.greeter.check", "\u2713 %s");

    GreeterOverlay(final DesktopState desktop) {
        this.desktop = desktop;
        painters.put(GreeterSessions.Greeter.LIGHTDM, this::lightdm);
        painters.put(GreeterSessions.Greeter.GDM, this::gdm);
        painters.put(GreeterSessions.Greeter.SDDM, this::sddm);
        painters.put(GreeterSessions.Greeter.DROIDIX, this::droidix);
    }

    /** Whether a greeter is up over the desktop. */
    boolean active() {
        return greeter != null;
    }

    /** Puts the greeter up, on the session last logged into. */
    void open(final GreeterPayload payload) {
        greeter = payload;
        chosen = payload.chosen();
        menuOpen = false;
        powerOpen = false;
    }

    /** Draws the greeter over the whole desktop {@code w} by {@code h}. */
    void render(final GuiGraphics g, final int w, final int h, final int mouseX, final int mouseY) {
        final GreeterPayload up = greeter;
        if (up == null) {
            return;
        }
        hits.clear();
        painters.get(GreeterSessions.greeterNamed(up.greeter())).paint(g, desktop.textFont(), PALETTE.get(), up, w, h);
    }

    /** A click while the greeter is up: it takes every one. */
    boolean click(final double mx, final double my) {
        if (greeter == null) {
            return false;
        }
        for (final Hit hit : List.copyOf(hits)) {
            if (mx >= hit.x() && mx < hit.x() + hit.w() && my >= hit.y() && my < hit.y() + hit.h()) {
                hit.action().run();
                return true;
            }
        }
        menuOpen = false;
        powerOpen = false;
        return true;
    }

    /** Enter logs in; every other key but Escape stays with the greeter. */
    boolean key(final int key) {
        if (greeter == null || key == GLFW.GLFW_KEY_ESCAPE) {
            return false;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            login();
        }
        return true;
    }

    /* Mint's LightDM: the bar with the machine's name and the clock, the user's box, the session behind a button. */
    private void lightdm(final GuiGraphics g, final Font font, final Colours c, final GreeterPayload up, final int w,
                         final int h) {
        g.fill(0, 0, w, h, c.veil());
        g.fill(0, 0, w, 13, c.bar());
        Draw.text(g, font, up.machine(), 5, 3, c.ink());
        power(g, font, c, w - 12, 2, w);
        final String clock = desktop.prefs().clockText();
        Draw.text(g, font, clock, w - 18 - font.width(clock), 3, c.ink());
        final int bx = w / 8 + 34;
        final int by = h / 2 - 22;
        g.fill(bx - 34, by + 4, bx - 6, by + 32, c.tile());
        avatar(g, c.mint(), bx - 28, by + 10, 16);
        g.fill(bx, by, bx + 150, by + 46, c.box());
        Draw.outline(g, bx, by, 150, 46, c.mint());
        Draw.text(g, font, userName(), bx + 7, by + 7, c.ink());
        g.fill(bx + 129, by + 4, bx + 143, by + 18, c.tile());
        Draw.outline(g, bx + 132, by + 7, 8, 8, c.mint());
        hits.add(new Hit(bx + 129, by + 4, 14, 14, () -> menuOpen = !menuOpen));
        g.fill(bx + 7, by + 24, bx + 143, by + 24 + FIELD_H, c.field());
        Draw.text(g, font, DOTS, bx + 10, by + 26, c.dark());
        final String guest = GameText.resolve(GUEST);
        Draw.text(g, font, guest, bx + 7, by + 54, c.ink());
        hits.add(new Hit(bx + 7, by + 52, font.width(guest), 10, this::login));
        hits.add(new Hit(bx + 7, by + 24, 136, FIELD_H, this::login));
        if (menuOpen) {
            sessionMenu(g, font, c, bx + 155, by + 2, c.mint(), c.bar());
        }
    }

    /* GDM: the user in the middle of a dark ground, Sign In beside the field and the session behind the gear. */
    private void gdm(final GuiGraphics g, final Font font, final Colours c, final GreeterPayload up, final int w,
                     final int h) {
        g.fill(0, 0, w, h, c.gdmGround());
        g.fill(0, 0, w, 13, c.black());
        final String clock = desktop.prefs().clockText();
        Draw.text(g, font, clock, (w - font.width(clock)) / 2, 3, c.ink());
        power(g, font, c, w - 12, 2, w);
        final int cx = w / 2;
        final int ay = h / 2 - 50;
        g.fill(cx - 20, ay, cx + 20, ay + 40, c.gdmTile());
        avatar(g, c.gdmFace(), cx - 12, ay + 8, 24);
        Draw.text(g, font, userName(), cx - font.width(userName()) / 2, ay + 46, c.ink());
        final int fy = ay + 58;
        g.fill(cx - 60, fy, cx + 60, fy + FIELD_H, c.gdmTile());
        Draw.outline(g, cx - 60, fy, 120, FIELD_H, c.blue());
        Draw.text(g, font, DOTS, cx - 56, fy + 2, c.ink());
        hits.add(new Hit(cx - 60, fy, 120, FIELD_H, this::login));
        final String sign = GameText.resolve(SIGN_IN);
        g.fill(cx + 63, fy, cx + 67 + font.width(sign) + 6, fy + FIELD_H, c.blue());
        Draw.text(g, font, sign, cx + 66, fy + 2, c.ink());
        hits.add(new Hit(cx + 63, fy, font.width(sign) + 10, FIELD_H, this::login));
        final int gear = cx + 74 + font.width(sign) + 6;
        g.fill(gear, fy, gear + FIELD_H, fy + FIELD_H, c.gdmTile());
        Draw.outline(g, gear + 3, fy + 3, 6, 6, c.ink());
        hits.add(new Hit(gear, fy, FIELD_H, FIELD_H, () -> menuOpen = !menuOpen));
        final String notListed = GameText.resolve(NOT_LISTED);
        Draw.text(g, font, notListed, cx - font.width(notListed) / 2, fy + 22, c.dim());
        final String distribution = DISTRIBUTIONS.getOrDefault(up.system(), "");
        Draw.text(g, font, distribution, 8, h - 14, c.gdmFace());
        if (menuOpen) {
            sessionMenu(g, font, c, gear + 16, fy - 30, c.blue(), c.gdmTile());
        }
    }

    /* SDDM in Breeze: the clock and the date, the user, the power buttons, and the session at the foot. */
    private void sddm(final GuiGraphics g, final Font font, final Colours c, final GreeterPayload up, final int w,
                      final int h) {
        g.fill(0, 0, w, h, c.sddmVeil());
        final String clock = desktop.prefs().clockText();
        Draw.textScaled(g, font, clock, (w - font.width(clock) * 3) / 2, 16, c.ink(), 3.0F);
        final int cx = w / 2;
        final int ay = h / 2 - 50;
        g.fill(cx - 18, ay, cx + 18, ay + 36, c.sddmTile());
        avatar(g, c.ink(), cx - 12, ay + 6, 24);
        Draw.text(g, font, userName(), cx - font.width(userName()) / 2, ay + 41, c.ink());
        final int fy = ay + 54;
        g.fill(cx - 50, fy, cx + 46, fy + FIELD_H, c.field());
        Draw.outline(g, cx - 50, fy, 96, FIELD_H, c.breeze());
        Draw.text(g, font, DOTS, cx - 46, fy + 2, c.dark());
        hits.add(new Hit(cx - 50, fy, 96, FIELD_H, this::login));
        g.fill(cx + 49, fy, cx + 61, fy + FIELD_H, c.field());
        Draw.text(g, font, "+", cx + 52, fy + 2, c.dark());
        hits.add(new Hit(cx + 49, fy, 12, FIELD_H, this::login));
        final int py = h - 46;
        final TextKey[] words = {SUSPEND, RESTART, SHUT_DOWN};
        final int[] actions = {MachinePowerPayload.ACTION_LOG_OFF, MachinePowerPayload.ACTION_RESTART,
                MachinePowerPayload.ACTION_SHUTDOWN};
        // As far apart as the longest of the words needs in the player's language, so no two of them run together.
        int step = POWER_STEP;
        for (final TextKey word : words) {
            step = Math.max(step, font.width(GameText.resolve(word)) + POWER_GAP);
        }
        for (int i = 0; i < words.length; i++) {
            final int bx = cx + (i - 1) * step;
            g.fill(bx - 7, py, bx + 7, py + 14, c.sddmTile());
            Draw.text(g, font, "o", bx - 2, py + 3, c.ink());
            final String word = GameText.resolve(words[i]);
            Draw.text(g, font, word, bx - font.width(word) / 2, py + 18, c.ink());
            final int action = actions[i];
            hits.add(new Hit(bx - step / 2, py, step, 28, () -> desktop.cyclePower(action)));
        }
        final String session = GameText.resolve(SESSION.with(labelOf(chosen))) + " v";
        Draw.text(g, font, session, 8, h - 12, c.ink());
        hits.add(new Hit(8, h - 14, font.width(session), 11, () -> menuOpen = !menuOpen));
        Draw.text(g, font, GameText.resolve(LAYOUT), 20 + font.width(session), h - 12, c.ink());
        if (menuOpen) {
            final List<String> sessions = sessions();
            sessionMenu(g, font, c, 8, h - 16 - sessions.size() * ROW - 4, c.breeze(), c.sddmTile());
        }
    }

    /* Droidix: the status of the machine, the hour large, and a pane with who comes, their dots and Sign in. */
    private void droidix(final GuiGraphics g, final Font font, final Colours c, final GreeterPayload up, final int w,
                         final int h) {
        final List<DroidixPen.Hit> pressed = new ArrayList<>();
        final DroidixPen pen = new DroidixPen(g, font, pressed, -1, -1);
        final DroidixInk.Colours ink = pen.colours();
        pen.glyph(desktop.wifiSignal() >= 0 ? DroidixMarks.WIFI : DroidixMarks.CABLE, w - 28, 5, ink.bar());
        pen.glyph(DroidixMarks.POWER, w - 14, 4.6F, ink.bar());
        pen.hit("power", w - 18, 0, 18, 15, () -> powerOpen = !powerOpen);
        final Minecraft game = Minecraft.getInstance();
        final long now = game.level == null ? 0L : game.level.getDayTime();
        pen.textMid(desktop.prefs().clockText(), w / 2.0F, 46, ink.bar(), 7.0F);
        pen.textMid(DroidixPen.say(DroidixTexts.WEEKDAY.with(DroidixDesk.weekday(now).text(),
                desktop.prefs().dayOfWorld())), w / 2.0F, 106, ink.bar(), DroidixPen.WORDS);
        final int x = w / 2 - 78;
        final int y = Math.min(150, h - 150);
        pen.panel(x, y, 156, 118);
        if (game.player != null) {
            PlayerFaceRenderer.draw(g, game.player.getSkin(), x + 62, y + 12, 32);
        }
        pen.textMid(userName(), w / 2.0F, y + 50, ink.ink(), DroidixPen.WORDS);
        pen.rect(x + 14, y + 65, 128, 17, ink.high());
        pen.rect(x + 14, y + 81, 128, DroidixPen.LINE, ink.accent());
        for (int i = 0; i < DROIDIX_DOTS; i++) {
            pen.rect(x + 21 + i * 7, y + 71.6F, 4, 4, ink.ink());
        }
        pen.hit("password", x + 14, y + 65, 128, 17, this::login);
        pen.button("sign_in", DroidixPen.say(DroidixTexts.SIGN_IN), x + 14, y + 92, 128, 17, true, this::login);
        // Whoever else comes is whoever is at the machine: its accounts are the players'. On a ground of its own, since
        // the wallpaper under it is dark in one place and light in another.
        final String someoneElse = DroidixPen.say(DroidixTexts.SOMEONE_ELSE);
        final float elseW = pen.wide(someoneElse, DroidixPen.SMALL) + 18;
        pen.panel(w / 2.0F - elseW / 2, y + 123, elseW, 15);
        pen.textMid(someoneElse, w / 2.0F, y + 127.5F, ink.ink(), DroidixPen.SMALL);
        pen.hit("someone_else", w / 2.0F - elseW / 2, y + 123, elseW, 15, this::login);
        for (final DroidixPen.Hit hit : pressed) {
            hits.add(new Hit((int) hit.x(), (int) hit.y(), (int) hit.w(), (int) hit.h(), hit.pressed()));
        }
        if (powerOpen) {
            power(g, font, c, w - 14, 2, w);
        }
    }

    /* The sessions offered, the chosen one checked; a click on one chooses it. */
    private void sessionMenu(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                             final int lit, final int face) {
        final List<String> sessions = sessions();
        int w = 40;
        for (final String session : sessions) {
            w = Math.max(w, font.width(GameText.resolve(CHECK.with(labelOf(session)))) + 10);
        }
        g.fill(x, y, x + w, y + sessions.size() * ROW + 4, face);
        Draw.outline(g, x, y, w, sessions.size() * ROW + 4, c.dim());
        for (int i = 0; i < sessions.size(); i++) {
            final String session = sessions.get(i);
            final int ry = y + 2 + i * ROW;
            final boolean on = session.equals(chosen);
            if (on) {
                g.fill(x + 1, ry, x + w - 1, ry + ROW, lit);
            }
            final String label = on ? GameText.resolve(CHECK.with(labelOf(session))) : "   " + labelOf(session);
            Draw.text(g, font, label, x + 4, ry + 2, c.ink());
            hits.add(new Hit(x, ry, w, ROW, () -> {
                chosen = session;
                menuOpen = false;
            }));
        }
    }

    /* The power icon in the corner, which opens shut down and restart under it. */
    private void power(final GuiGraphics g, final Font font, final Colours c, final int x, final int y, final int w) {
        Draw.outline(g, x, y + 2, 7, 7, c.ink());
        g.fill(x + 3, y, x + 4, y + 5, c.ink());
        hits.add(new Hit(x - 2, y - 1, 11, 11, () -> powerOpen = !powerOpen));
        if (powerOpen) {
            final String restart = GameText.resolve(RESTART);
            final String shutDown = GameText.resolve(SHUT_DOWN);
            final int mw = Math.max(font.width(restart), font.width(shutDown)) + 10;
            final int mx = w - mw - 2;
            g.fill(mx, y + 12, mx + mw, y + 12 + 2 * ROW + 4, c.bar());
            Draw.text(g, font, restart, mx + 5, y + 15, c.ink());
            Draw.text(g, font, shutDown, mx + 5, y + 15 + ROW, c.ink());
            hits.add(new Hit(mx, y + 13, mw, ROW, () -> desktop.cyclePower(MachinePowerPayload.ACTION_RESTART)));
            hits.add(new Hit(mx, y + 13 + ROW, mw, ROW,
                    () -> desktop.cyclePower(MachinePowerPayload.ACTION_SHUTDOWN)));
        }
    }

    /* Logs in: the session goes to the machine, which remembers it and comes up in it. */
    private void login() {
        final GreeterPayload up = greeter;
        if (up == null) {
            return;
        }
        PacketDistributor.sendToServer(new GreeterLoginPayload(up.hostPos(), desktop.monitorPos(), chosen));
        greeter = null;
    }

    private List<String> sessions() {
        return greeter == null ? List.of() : greeter.sessions();
    }

    /* A session as greeters list it: the desktop's name, and its way of running where it has more than one. */
    private static String labelOf(final String session) {
        final String desktopId = GreeterSessions.desktopIdOf(session);
        final ResourceLocation id = ResourceLocation.tryParse(desktopId);
        final DesktopEnvironmentDef def = id == null ? null : OsRegistry.getDesktop(id);
        final String name = def == null ? desktopId : def.displayName();
        if (GreeterSessions.waysOf(desktopId) < 2) {
            return name;
        }
        final int way = GreeterSessions.wayOf(session);
        if (desktopId.equals("jsc:gnome")) {
            return way == 0 ? name : GameText.resolve(ON_XORG.with(name));
        }
        return GameText.resolve((way == 0 ? X11 : WAYLAND).with(name));
    }

    private static String userName() {
        return Minecraft.getInstance().getUser().getName();
    }

    /* A person's head and shoulders, as the greeters draw a user with no picture. */
    private static void avatar(final GuiGraphics g, final int colour, final int x, final int y, final int size) {
        final int head = size / 3;
        g.fill(x + (size - head) / 2, y, x + (size + head) / 2, y + head, colour);
        g.fill(x + size / 6, y + head + 2, x + size - size / 6, y + size, colour);
    }

    /** Something drawn that a click lands on, and what it does. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /** How one greeter is drawn over the desktop. */
    @FunctionalInterface
    private interface IPainter {
        void paint(GuiGraphics g, Font font, Colours c, GreeterPayload up, int w, int h);
    }

    /** The greeters' colours, as the palette names them. */
    private record Colours(int bar, int ink, int veil, int mint, int gdmGround, int black, int blue, int gdmTile,
                           int gdmFace, int sddmVeil, int breeze, int sddmTile, int dark, int dim) {

        int field() {
            return ink;
        }

        int box() {
            return veil;
        }

        int tile() {
            return gdmTile;
        }
    }
}
