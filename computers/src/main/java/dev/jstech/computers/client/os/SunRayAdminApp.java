/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.SunRayAdminPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Sun Ray Server Software's administration in the browser (computers/docs/design/operating-systems.md): the desktop
 * units that spoke to the server with the card in each and its user, the cards, the sessions with where they started
 * and moved, the server; Restart Unit, End Session and Move Session for the chosen unit, and the chosen unit's session
 * told in a box below.
 */
@TextHolder
public final class SunRayAdminApp implements IDesktopApp {

    private static final Set<SunRayAdminApp> OPEN = new HashSet<>();

    private final IHostAddress host;
    private SunRayAdminPayload view;
    private int tab;
    private int chosen;
    private String said = "";
    private long askedAt = Long.MIN_VALUE;
    private OsSkin skin = OsSkin.fallback();
    private final SunWebBrowser browser = new SunWebBrowser(this, "sun_ray_admin", this::tabs, () -> this.tab,
            at -> this.tab = at, () -> this.ask(""));
    private int lastX;
    private int lastY;
    private int lastW;

    private static final int ROW_H = 12;
    private static final long ASK_EVERY_TICKS = 40L;

    private static final TextKey TITLE = TextKey.of("jsc.sun_ray_admin.title", "Sun Ray Administration - Mozilla");
    private static final TextKey NAME = TextKey.of("jsc.sun_ray_admin.name", "Sun Ray Administration");
    private static final TextKey TAB_UNITS = TextKey.of("jsc.sun_ray_admin.tab_units", "Desktop Units");
    private static final TextKey TAB_CARDS = TextKey.of("jsc.sun_ray_admin.tab_cards", "Cards");
    private static final TextKey TAB_SESSIONS = TextKey.of("jsc.sun_ray_admin.tab_sessions", "Sessions");
    private static final TextKey TAB_SERVERS = TextKey.of("jsc.sun_ray_admin.tab_servers", "Servers");
    private static final TextKey TAB_ADVANCED = TextKey.of("jsc.sun_ray_admin.tab_advanced", "Advanced");
    private static final TextKey HEADING = TextKey.of("jsc.sun_ray_admin.heading",
            "Desktop Units on %s: %s, %s with a card in");
    private static final TextKey UNIT = TextKey.of("jsc.sun_ray_admin.unit", "Unit");
    private static final TextKey ETHERNET = TextKey.of("jsc.sun_ray_admin.ethernet", "Ethernet");
    private static final TextKey STATE = TextKey.of("jsc.sun_ray_admin.state", "State");
    private static final TextKey CARD = TextKey.of("jsc.sun_ray_admin.card", "Card");
    private static final TextKey USER = TextKey.of("jsc.sun_ray_admin.user", "User");
    private static final TextKey ADDRESS = TextKey.of("jsc.sun_ray_admin.address", "Address");
    private static final TextKey CARD_IN = TextKey.of("jsc.sun_ray_admin.card_in", "card in");
    private static final TextKey WAITING = TextKey.of("jsc.sun_ray_admin.waiting", "waiting");
    private static final TextKey RESTART = TextKey.of("jsc.sun_ray_admin.restart", "Restart Unit");
    private static final TextKey END = TextKey.of("jsc.sun_ray_admin.end", "End Session");
    private static final TextKey MOVE = TextKey.of("jsc.sun_ray_admin.move", "Move Session to...");
    private static final TextKey SESSION_OF = TextKey.of("jsc.sun_ray_admin.session_of", "%s: %s's session");
    private static final TextKey STARTED = TextKey.of("jsc.sun_ray_admin.started", "Started %s on %s.");
    private static final TextKey MOVED = TextKey.of("jsc.sun_ray_admin.moved",
            "Started %s on %s, moved here with the card at %s.");
    private static final TextKey RUNS_ON = TextKey.of("jsc.sun_ray_admin.runs_on",
            "Runs on %s: %s windows, %s MB of the server's memory.");
    private static final TextKey NO_UNITS = TextKey.of("jsc.sun_ray_admin.no_units",
            "No unit has spoken to this server yet: cable a Sun Ray to its network and use it.");
    private static final TextKey MOVE_HINT = TextKey.of("jsc.sun_ray_admin.move_hint",
            "A session moves with its card: take the card out and put it into the other unit.");
    private static final TextKey RESTARTED = TextKey.of("jsc.sun_ray_admin.restarted",
            "%s restarted: it shows its card's session again.");
    private static final TextKey NOT_ANSWERING = TextKey.of("jsc.sun_ray_admin.not_answering",
            "%s did not answer: it is off this server's network, or it was taken away.");
    private static final TextKey ENDED = TextKey.of("jsc.sun_ray_admin.ended", "%s's session ended.");
    private static final TextKey SERVER_LINE = TextKey.of("jsc.sun_ray_admin.server_line",
            "%s: Sun Ray Server Software 4, %s units, %s sessions.");
    private static final TextKey ADVANCED_LINE = TextKey.of("jsc.sun_ray_admin.advanced_line",
            "Sessions stay on the server while their card is out; a session ends when the server restarts.");
    private static final TextKey CARD_OUT = TextKey.of("jsc.sun_ray_admin.card_out", "(card out)");

    public SunRayAdminApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        ask("");
    }

    /** A server's units and sessions came back: each open administration of that server takes them. */
    public static void accept(final SunRayAdminPayload payload) {
        for (final SunRayAdminApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.view = payload;
                app.chosen = Math.min(app.chosen, Math.max(0, payload.units().size() - 1));
                app.hearRestart(payload.action());
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 420;
    }

    @Override
    public int defaultHeight() {
        return 250;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getGameTime() - askedAt >= ASK_EVERY_TICKS) {
            ask("");
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final String server = view == null || view.server().isEmpty() ? SunWebConsole.hostOf(host) : view.server();
        browser.head(g, font, skin, x, y, width, server, "units", GameText.resolve(NAME));
        page(g, font, x, y, width, height, server);
        browser.menus(g, new UiContext(skin, font, mouseX, mouseY, partialTick), x, y, width, height);
    }

    /* The tab in front, on the console's page. */
    private void page(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                      final int height, final String server) {
        final SunWebConsole.Colours web = SunWebConsole.colours(skin);
        final int top = y + SunWebConsole.HEAD_H + 2;
        g.fill(x + 2, top, x + width - 2, y + height - 2, web.page());
        if (view == null) {
            return;
        }
        switch (tab) {
            case 0 -> renderUnits(g, font, web, x, top, width, y + height - 4, server);
            case 1 -> renderCards(g, font, x, top, width);
            case 2 -> renderSessions(g, font, x, top, width);
            case 3 -> Draw.text(g, font, Texts.clip(font, GameText.resolve(SERVER_LINE.with(server,
                    view.units().size(), view.sessions().size())), width - 16), x + 8, top + 6, skin.text());
            default -> Draw.text(g, font, Texts.clip(font, GameText.resolve(ADVANCED_LINE), width - 16), x + 8,
                    top + 6, skin.text());
        }
        if (!said.isEmpty()) {
            Texts.small(g, font, Texts.clip(font, said, width - 12), x + 6, y + height - 9, skin.dim());
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (browser.clicked(mouseX, mouseY, button) || view == null || tab != 0 || view.units().isEmpty()) {
            return;
        }
        final Font font = Minecraft.getInstance().font;
        final int top = lastY + SunWebConsole.HEAD_H + 2;
        final int rowsTop = top + 16 + ROW_H;
        final int index = (int) ((mouseY - rowsTop) / ROW_H);
        if (mouseY >= rowsTop && index >= 0 && index < view.units().size()) {
            chosen = index;
            return;
        }
        final int buttonsY = rowsTop + view.units().size() * ROW_H + 6;
        if (mouseY >= buttonsY && mouseY < buttonsY + 12) {
            final SunRayAdminPayload.Desk unit = view.units().get(chosen);
            int bx = lastX + 8;
            for (final TextKey label : List.of(RESTART, END, MOVE)) {
                final int bw = SunWebConsole.buttonWidth(font, GameText.resolve(label));
                if (mouseX >= bx && mouseX < bx + bw) {
                    act(label, unit);
                    return;
                }
                bx += bw + 6;
            }
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return browser.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean wantsEscape() {
        return browser.menuOpen();
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("tab", () -> this.tab, told -> this.tab = told)
                .number("chosen", () -> this.chosen, told -> this.chosen = told);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    private List<String> tabs() {
        return List.of(GameText.resolve(TAB_UNITS), GameText.resolve(TAB_CARDS), GameText.resolve(TAB_SESSIONS),
                GameText.resolve(TAB_SERVERS), GameText.resolve(TAB_ADVANCED));
    }

    private void ask(final String action) {
        final Minecraft mc = Minecraft.getInstance();
        askedAt = mc.level == null ? 0L : mc.level.getGameTime();
        PacketDistributor.sendToServer(SunRayAdminPayload.asking(host, action));
    }

    /* What came of a unit's restart, when the server's answer carries it. */
    private void hearRestart(final String outcome) {
        if (outcome.startsWith(SunRayAdminPayload.RESTARTED)) {
            said = GameText.resolve(RESTARTED.with(outcome.substring(SunRayAdminPayload.RESTARTED.length())));
        } else if (outcome.startsWith(SunRayAdminPayload.UNANSWERED)) {
            said = GameText.resolve(NOT_ANSWERING.with(outcome.substring(SunRayAdminPayload.UNANSWERED.length())));
        }
    }

    private void act(final TextKey label, final SunRayAdminPayload.Desk unit) {
        if (label == END && !unit.card().isEmpty()) {
            ask("end:" + unit.card());
            said = GameText.resolve(ENDED.with(unit.user()));
        } else if (label == RESTART) {
            // The server says whether it was done, which is when the window does.
            ask(SunRayAdminPayload.RESTART + unit.name());
        } else if (label == MOVE) {
            said = GameText.resolve(MOVE_HINT);
        }
    }

    private void renderUnits(final GuiGraphics g, final Font font, final SunWebConsole.Colours web, final int x,
                             final int top, final int width, final int bottom, final String server) {
        final List<SunRayAdminPayload.Desk> units = view.units();
        int withCard = 0;
        for (final SunRayAdminPayload.Desk unit : units) {
            withCard += unit.card().isEmpty() ? 0 : 1;
        }
        Draw.text(g, font, GameText.resolve(HEADING.with(server, units.size(), withCard)), x + 8, top + 4,
                skin.text());
        if (units.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(NO_UNITS), width - 16), x + 8, top + 18, skin.dim());
            return;
        }
        final int tableY = top + 16;
        final int[] cols = {x + 10, x + width * 20 / 100, x + width * 37 / 100, x + width * 52 / 100,
            x + width * 72 / 100, x + width * 84 / 100};
        g.fill(x + 6, tableY, x + width - 6, tableY + ROW_H, web.rowAlt());
        Draw.outline(g, x + 6, tableY, width - 12, ROW_H * (units.size() + 1), web.edge());
        final TextKey[] heads = {UNIT, ETHERNET, STATE, CARD, USER, ADDRESS};
        for (int i = 0; i < heads.length; i++) {
            Texts.small(g, font, GameText.resolve(heads[i]), cols[i], tableY + 3, skin.text());
        }
        for (int i = 0; i < units.size(); i++) {
            final SunRayAdminPayload.Desk unit = units.get(i);
            final int ry = tableY + ROW_H * (i + 1);
            if (i == chosen) {
                g.fill(x + 7, ry, x + width - 7, ry + ROW_H, web.chosenTab());
            }
            final boolean in = !unit.card().isEmpty();
            Texts.small(g, font, unit.name(), cols[0], ry + 3, skin.text());
            Texts.small(g, font, unit.ethernet(), cols[1], ry + 3, skin.text());
            g.fill(cols[2], ry + 3, cols[2] + 6, ry + 9, in ? web.good() : web.warn());
            Texts.small(g, font, GameText.resolve(in ? CARD_IN : WAITING), cols[2] + 9, ry + 3, skin.text());
            Texts.small(g, font, in ? "Payflex." + unit.card() : "-", cols[3], ry + 3, skin.text());
            Texts.small(g, font, unit.user().isEmpty() ? "-" : unit.user(), cols[4], ry + 3, skin.text());
            Texts.small(g, font, unit.address(), cols[5], ry + 3, skin.text());
        }
        final int buttonsY = tableY + ROW_H * (units.size() + 1) + 6;
        int bx = x + 8;
        for (final TextKey label : List.of(RESTART, END, MOVE)) {
            final String words = GameText.resolve(label);
            SunWebConsole.button(g, font, bx, buttonsY, words, label == MOVE);
            bx += SunWebConsole.buttonWidth(font, words) + 6;
        }
        final SunRayAdminPayload.Desk unit = units.get(Math.min(chosen, units.size() - 1));
        final SunRayAdminPayload.Session session = sessionOn(unit);
        final int boxY = buttonsY + 18;
        if (session == null || boxY + 30 > bottom) {
            return;
        }
        g.fill(x + 6, boxY, x + width - 6, boxY + 32, web.rowAlt());
        Draw.outline(g, x + 6, boxY, width - 12, 32, web.edge());
        Texts.small(g, font, GameText.resolve(SESSION_OF.with(unit.name(), session.user())), x + 10, boxY + 3,
                skin.text());
        final String where = session.movedAt() < 0 ? GameText.resolve(STARTED.with(clock(session.startedAt()),
                session.startedOn())) : GameText.resolve(MOVED.with(clock(session.startedAt()), session.startedOn(),
                clock(session.movedAt())));
        Texts.small(g, font, Texts.clip(font, where, width - 24), x + 10, boxY + 12, skin.text());
        Texts.small(g, font, Texts.clip(font, GameText.resolve(RUNS_ON.with(view.server(), view.windows(),
                view.windowsMb())), width - 24), x + 10, boxY + 21, skin.text());
    }

    private void renderCards(final GuiGraphics g, final Font font, final int x, final int top, final int width) {
        int ry = top + 6;
        for (final SunRayAdminPayload.Session session : view.sessions()) {
            Draw.text(g, font, Texts.clip(font, "Payflex." + session.card() + "   " + session.user(), width - 16),
                    x + 8, ry, skin.text());
            ry += ROW_H;
        }
    }

    private void renderSessions(final GuiGraphics g, final Font font, final int x, final int top, final int width) {
        int ry = top + 6;
        for (final SunRayAdminPayload.Session session : view.sessions()) {
            final String line = session.user() + "   " + (session.unit().isEmpty()
                    ? GameText.resolve(CARD_OUT) : session.unit()) + "   " + clock(session.startedAt());
            Draw.text(g, font, Texts.clip(font, line, width - 16), x + 8, ry, skin.text());
            ry += ROW_H;
        }
    }

    private SunRayAdminPayload.Session sessionOn(final SunRayAdminPayload.Desk unit) {
        for (final SunRayAdminPayload.Session session : view.sessions()) {
            if (!unit.card().isEmpty() && session.card().equals(unit.card())) {
                return session;
            }
        }
        return null;
    }

    private static String clock(final long tick) {
        final long day = (tick + 6_000L) % 24_000L;
        return String.format(Locale.ROOT, "%02d:%02d", day / 1_000L, day % 1_000L * 60L / 1_000L);
    }
}
