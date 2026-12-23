/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.client.AutopilotAnswerers;
import dev.jstech.computers.api.client.IAutopilotAnswerer;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.AskAutopilotPayload;
import dev.jstech.computers.operation.payload.desktop.AutopilotReplyPayload;
import dev.jstech.computers.os.autopilot.Autopilot;
import dev.jstech.computers.os.autopilot.AutopilotIntents;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Frames 12's Autopilot on the desk (computers/docs/design/operating-systems.md): the box that asks it in the taskbar,
 * right of Start, and its pane docked at the right of the screen, the conversation in it, what it did or would do on a
 * card, and the yes it asks before it changes files. The answers are the machine's; this draws them and sends what is
 * typed. It is there only on Frames 12 with a neural processor strong enough, which the machine says when the desk
 * first asks.
 */
@PaletteHolder
@TextHolder
public final class FramesAutopilot {

    /** The box in the taskbar, and the room it takes there with the gap after it. */
    static final int BOX_W = 86;
    static final int BOX_ROOM = BOX_W + 4;
    private static final int BOX_H = 13;
    private static final int PANE_W = 152;
    private static final int PAD = 6;
    private static final int INPUT_H = 14;
    private static final int BUTTON_H = 11;
    private static final int CARET_TICKS = 10;
    private static final int MOST_MESSAGES = 24;
    private static final ResourceLocation FRAMES_12 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_12");

    /** The taskbar box's and the pane's colours, as the approved picture draws them. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/autopilot",
            new Colours(0xFF262C38, 0xFF3A4356, 0xFFAEB6C6, 0xFF2B7DE9, 0xFF1F3B2E, 0xFF7FE0A0, 0xFFF4F6FB,
                    0xFFC8CDDA, 0xFF1B1B1F, 0xFF6B6E78, 0xFFDBE7FB, 0xFFFFFFFF, 0xFFDFE2EA, 0xFF2D7C31, 0xFF9A5A00,
                    0xFF3A6AE0));

    private static final TextKey TITLE = TextKey.of("jsc.autopilot.pane.title", "Autopilot");
    private static final TextKey HOUSE = TextKey.of("jsc.autopilot.pane.house", "Midsoft");
    private static final TextKey ASK = TextKey.of("jsc.autopilot.pane.ask", "Ask Autopilot");
    private static final TextKey GREETING = TextKey.of("jsc.autopilot.pane.greeting",
            "Ask me to change a setting, tidy your files, open a program, or tell you about this PC.");
    private static final TextKey ASKS_FIRST = TextKey.of("jsc.autopilot.pane.asks_first",
            "Autopilot asks before it changes your files.");
    private static final TextKey DO_IT = TextKey.of("jsc.autopilot.pane.do_it", "Move them");
    private static final TextKey SHOW_FIRST = TextKey.of("jsc.autopilot.pane.show_first", "Show first");
    private static final TextKey ON_NPU = TextKey.of("jsc.autopilot.pane.on_npu", "On this PC's NPU, %s TOPS");
    private static final TextKey ANSWERS = TextKey.of("jsc.autopilot.pane.answers", "Also answering: %s");

    /* Each machine's Autopilot as this client has it: whether it runs there, the conversation, and the box typed in. */
    private static final Map<IHostAddress, Pane> PANES = new HashMap<>();

    private FramesAutopilot() {
    }

    /** What the machine answered, put in its pane: whether it runs there, and the answer to what was asked. */
    public static void accept(final AutopilotReplyPayload reply) {
        final Pane pane = PANES.computeIfAbsent(reply.hostPos(), host -> new Pane());
        pane.available = reply.available();
        pane.tops = reply.tops();
        if (reply.request().isBlank()) {
            return;
        }
        for (final Text said : reply.said()) {
            pane.add(new Message(false, said));
        }
        pane.plan = reply.plan();
        pane.asks = reply.asks();
        pane.request = reply.request();
        pane.waiting = false;
        if (!reply.open().isEmpty()) {
            pane.pendingOpen = reply.open();
        }
    }

    /** Whether that desk is Frames 12's with Autopilot on it; the first time it is asked, the machine is asked. */
    static boolean on(final DesktopState desktop) {
        if (!FRAMES_12.equals(desktop.desktopId())) {
            return false;
        }
        final Pane pane = PANES.computeIfAbsent(desktop.host(), host -> new Pane());
        if (!pane.probed) {
            pane.probed = true;
            PacketDistributor.sendToServer(new AskAutopilotPayload(desktop.host(), "", false));
        }
        return pane.available;
    }

    /** The room the box takes in the taskbar after Start: nothing where Autopilot is not. */
    static int room(final DesktopState desktop) {
        return on(desktop) ? BOX_ROOM : 0;
    }

    /** The box that asks Autopilot, at {@code x} in the taskbar, and the NPU's mark by the tray at {@code trayX}. */
    static void drawBox(final GuiGraphics g, final Font font, final DesktopState desktop, final int x, final int tbY,
                        final int trayX) {
        if (!on(desktop)) {
            return;
        }
        final Colours c = PALETTE.get();
        final int y = tbY + (DesktopScreen.TASKBAR_H - BOX_H) / 2;
        g.fill(x, y, x + BOX_W, y + BOX_H, c.box());
        Draw.outline(g, x, y, BOX_W, BOX_H, c.boxEdge());
        Glyph.AUTOPILOT.draw(g, x + 3, y + 2, c.mark());
        TextWall.draw(g, font, GameText.resolve(ASK.text()), x + 14, y + 4, c.boxText());
        g.fill(trayX - 24, y + 1, trayX - 4, y + BOX_H - 1, c.npu());
        TextWall.centered(g, font, "NPU", trayX - 14, y + 3, c.npuText());
    }

    /** A click on the taskbar box at {@code x}: the pane opens, or closes again. */
    static boolean clickBox(final DesktopState desktop, final double mx, final double my, final int x,
                            final int tbY) {
        if (!on(desktop) || mx < x || mx >= x + BOX_W || my < tbY) {
            return false;
        }
        final Pane pane = PANES.get(desktop.host());
        pane.open = !pane.open;
        return true;
    }

    /** Whether the pane is open on that desk, which takes the keys typed. */
    static boolean open(final DesktopState desktop) {
        final Pane pane = PANES.get(desktop.host());
        return pane != null && pane.open && on(desktop);
    }

    /** The pane, docked at the right of the screen above the taskbar, when it is open. */
    static void render(final GuiGraphics g, final Font font, final DesktopState desktop, final int sw,
                       final int tbY, final int blink) {
        final Pane pane = PANES.get(desktop.host());
        if (pane == null) {
            return;
        }
        if (!pane.pendingOpen.isEmpty()) {
            openProgram(desktop, pane.pendingOpen);
            pane.pendingOpen = "";
        }
        if (!pane.open || !on(desktop)) {
            return;
        }
        pane.hits.clear();
        final Colours c = PALETTE.get();
        final int x0 = sw - PANE_W - 4;
        final int x1 = sw - 4;
        final int y0 = 6;
        final int y1 = tbY - 4;
        g.fill(x0, y0, x1, y1, c.pane());
        Draw.outline(g, x0, y0, PANE_W, y1 - y0, c.paneEdge());
        Glyph.AUTOPILOT.draw(g, x0 + PAD, y0 + 6, c.mark());
        Draw.textScaled(g, font, GameText.resolve(TITLE.text()), x0 + PAD + 12, y0 + 4, c.ink(), 1.0F);
        TextWall.draw(g, font, GameText.resolve(HOUSE.text()), x0 + PAD + 12, y0 + 14, c.dim());
        Glyph.CROSS.draw(g, x1 - 12, y0 + 6, c.ink());
        pane.hits.add(new Hit(x1 - 14, y0 + 4, 11, 11, () -> pane.open = false));
        g.fill(x0 + 1, y0 + 24, x1 - 1, y0 + 25, c.cardEdge());
        final int inputTop = y1 - INPUT_H - 13;
        final int textW = PANE_W - 2 * PAD - 12;
        int y = y0 + 30;
        if (pane.messages.isEmpty()) {
            Glyph.AUTOPILOT.draw(g, x0 + PAD, y, c.mark());
            y = TextWall.paragraph(g, font, GameText.resolve(GREETING.text()), x0 + PAD + 12, y, textW, c.ink()) + 4;
        }
        // The newest messages that fit above the card, the conversation scrolling up past the header.
        final int planH = pane.plan.isEmpty() ? 0 : pane.plan.size() * (TextWall.ROW + 4) + 6
                + (pane.asks ? BUTTON_H + 4 + 2 * TextWall.ROW : 0);
        final List<Message> shown = fitting(font, pane.messages, inputTop - planH - 6 - y, textW);
        for (final Message message : shown) {
            y = message.mine() ? bubble(g, font, c, message.text(), x0, x1, y, textW)
                    : answer(g, font, c, message.text(), x0, y, textW);
        }
        if (!pane.plan.isEmpty()) {
            y = card(g, font, c, pane, desktop, x0 + PAD + 12, x1 - PAD, y);
        }
        input(g, font, c, pane, desktop, x0, x1, inputTop, blink);
        // Beside its own model on the NPU, what another mod answers with, when it can answer here.
        final String foot = AutopilotAnswerers.readyOn(desktop.host())
                .map(answerer -> GameText.resolve(ANSWERS.with(answerer.name().getString())))
                .orElseGet(() -> GameText.resolve(ON_NPU.with(pane.tops)));
        TextWall.draw(g, font, TextWall.clip(font, foot, PANE_W - 2 * PAD), x0 + PAD, y1 - 9, c.dim());
    }

    /** A click while the pane is open: on what it shows, or anywhere else, which leaves it open but takes nothing. */
    static boolean click(final DesktopState desktop, final double mx, final double my, final int sw, final int tbY) {
        if (!open(desktop)) {
            return false;
        }
        final Pane pane = PANES.get(desktop.host());
        for (final Hit hit : List.copyOf(pane.hits)) {
            if (mx >= hit.x() && mx < hit.x() + hit.w() && my >= hit.y() && my < hit.y() + hit.h()) {
                hit.action().run();
                return true;
            }
        }
        return mx >= sw - PANE_W - 4 && my < tbY;
    }

    /** A character typed while the pane is open, into its box. */
    static boolean typed(final DesktopState desktop, final char letter) {
        if (!open(desktop)) {
            return false;
        }
        final Pane pane = PANES.get(desktop.host());
        if (letter >= ' ' && letter != 127 && pane.typing.length() < AskAutopilotPayload.MOST_REQUEST) {
            pane.typing += letter;
        }
        return true;
    }

    /** A key while the pane is open: Enter sends what is typed, Backspace takes a letter, Escape closes it. */
    static boolean key(final DesktopState desktop, final int key) {
        if (!open(desktop)) {
            return false;
        }
        final Pane pane = PANES.get(desktop.host());
        switch (key) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> send(desktop, pane);
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (!pane.typing.isEmpty()) {
                    pane.typing = pane.typing.substring(0, pane.typing.length() - 1);
                }
            }
            case GLFW.GLFW_KEY_ESCAPE -> pane.open = false;
            default -> {
            }
        }
        return true;
    }

    private static void send(final DesktopState desktop, final Pane pane) {
        final String request = pane.typing.trim();
        if (request.isEmpty() || pane.waiting) {
            return;
        }
        pane.add(new Message(true, Text.literal(request)));
        pane.typing = "";
        pane.plan = List.of();
        pane.asks = false;
        pane.waiting = true;
        // What asks for nothing the small model does goes to whatever another mod answers questions with, if anything.
        final IAutopilotAnswerer answerer = AutopilotIntents.asksNothingKnown(request)
                ? AutopilotAnswerers.readyOn(desktop.host()).orElse(null) : null;
        if (answerer == null) {
            PacketDistributor.sendToServer(new AskAutopilotPayload(desktop.host(), request, false));
        } else {
            answerer.answer(desktop.host(), request, new Reply(pane, new AtomicBoolean()));
        }
    }

    /* The player's yes to what it planned: the same request again, confirmed. */
    private static void confirm(final DesktopState desktop, final Pane pane) {
        pane.asks = false;
        pane.waiting = true;
        PacketDistributor.sendToServer(new AskAutopilotPayload(desktop.host(), pane.request, true));
    }

    /* The program Autopilot opened, through the launcher the desk has for it, as the Start menu opens it. */
    private static void openProgram(final DesktopState desktop, final String id) {
        final Launcher launcher = desktop.catalogue().find(l -> l.programId() != null
                && l.programId().toString().equals(id));
        if (launcher != null) {
            desktop.opener().run(launcher);
        }
    }

    /* The player's words, in a bubble at the right. */
    private static int bubble(final GuiGraphics g, final Font font, final Colours c, final Text text, final int x0,
                              final int x1, final int y, final int width) {
        final List<String> lines = lines(font, GameText.resolve(text), width);
        int widest = 0;
        for (final String line : lines) {
            widest = Math.max(widest, TextWall.width(font, line));
        }
        final int bx = x1 - PAD - widest - 8;
        g.fill(bx, y, x1 - PAD, y + lines.size() * TextWall.ROW + 6, c.bubble());
        int ty = y + 3;
        for (final String line : lines) {
            TextWall.draw(g, font, line, bx + 4, ty, c.ink());
            ty += TextWall.ROW;
        }
        return y + lines.size() * TextWall.ROW + 10;
    }

    /* Autopilot's words, beside its mark. */
    private static int answer(final GuiGraphics g, final Font font, final Colours c, final Text text, final int x0,
                              final int y, final int width) {
        Glyph.AUTOPILOT.draw(g, x0 + PAD, y, c.mark());
        return TextWall.paragraph(g, font, GameText.resolve(text), x0 + PAD + 12, y, width, c.ink()) + 4;
    }

    /* What it did or would do, a row each, and, while a row waits, its two buttons and what it promises. */
    private static int card(final GuiGraphics g, final Font font, final Colours c, final Pane pane,
                            final DesktopState desktop, final int x0, final int x1, final int y) {
        final int h = pane.plan.size() * (TextWall.ROW + 4) + 4;
        g.fill(x0, y, x1, y + h, c.card());
        Draw.outline(g, x0, y, x1 - x0, h, c.cardEdge());
        int ty = y + 4;
        for (final Autopilot.Row row : pane.plan) {
            if (row.done()) {
                Glyph.TICK.draw(g, x0 + 3, ty, c.tick());
            } else {
                g.fill(x0 + 4, ty + 1, x0 + 9, ty + 6, c.pending());
            }
            TextWall.draw(g, font, TextWall.clip(font, GameText.resolve(row.text()), x1 - x0 - 16), x0 + 13, ty,
                    c.ink());
            ty += TextWall.ROW + 4;
        }
        int by = y + h + 4;
        if (!pane.asks) {
            return by + 2;
        }
        final int doW = button(g, font, c, GameText.resolve(DO_IT.text()), x0, by, true);
        pane.hits.add(new Hit(x0, by, doW, BUTTON_H, () -> confirm(desktop, pane)));
        final int showX = x0 + doW + 4;
        final int showW = button(g, font, c, GameText.resolve(SHOW_FIRST.text()), showX, by, false);
        pane.hits.add(new Hit(showX, by, showW, BUTTON_H, () -> openProgram(desktop, "jsc:files")));
        by += BUTTON_H + 4;
        return TextWall.paragraph(g, font, GameText.resolve(ASKS_FIRST.text()), x0, by, x1 - x0, c.dim()) + 2;
    }

    private static int button(final GuiGraphics g, final Font font, final Colours c, final String label,
                              final int x, final int y, final boolean primary) {
        final int w = TextWall.width(font, label) + 12;
        g.fill(x, y, x + w, y + BUTTON_H, primary ? c.accent() : c.card());
        Draw.outline(g, x, y, w, BUTTON_H, primary ? c.accent() : c.paneEdge());
        TextWall.centered(g, font, label, x + w / 2, y + 2, primary ? c.card() : c.ink());
        return w;
    }

    /* The box at the foot of the pane that is typed in, its placeholder while empty, and its send button. */
    private static void input(final GuiGraphics g, final Font font, final Colours c, final Pane pane,
                              final DesktopState desktop, final int x0, final int x1, final int top,
                              final int blink) {
        g.fill(x0 + PAD - 2, top, x1 - PAD + 2, top + INPUT_H, c.card());
        Draw.outline(g, x0 + PAD - 2, top, x1 - x0 - 2 * PAD + 4, INPUT_H, c.paneEdge());
        final int room = x1 - x0 - 2 * PAD - 20;
        if (pane.typing.isEmpty()) {
            TextWall.draw(g, font, GameText.resolve(ASK.text()), x0 + PAD + 2, top + 4, c.dim());
        } else {
            final String shown = pane.typing + ((blink / CARET_TICKS) % 2 == 0 ? "_" : "");
            TextWall.draw(g, font, tail(font, shown, room), x0 + PAD + 2, top + 4, c.ink());
        }
        final int sx = x1 - PAD - 12;
        g.fill(sx, top + 1, sx + 12, top + INPUT_H - 1, c.accent());
        Glyph.UP.draw(g, sx + 3, top + 3, c.card());
        pane.hits.add(new Hit(sx, top, 12, INPUT_H, () -> send(desktop, pane)));
    }

    /* The newest messages whose lines fit in that height, oldest first. */
    private static List<Message> fitting(final Font font, final List<Message> all, final int height,
                                         final int width) {
        final List<Message> out = new ArrayList<>();
        int used = 0;
        for (int i = all.size() - 1; i >= 0; i--) {
            final Message message = all.get(i);
            final int h = lines(font, GameText.resolve(message.text()), width).size() * TextWall.ROW
                    + (message.mine() ? 10 : 4);
            if (used + h > height) {
                break;
            }
            used += h;
            out.addFirst(message);
        }
        return out;
    }

    /* Words folded to that width, a row each. */
    private static List<String> lines(final Font font, final String text, final int width) {
        final List<String> out = new ArrayList<>();
        String line = "";
        for (final String word : text.split(" ")) {
            final String trial = line.isEmpty() ? word : line + " " + word;
            if (TextWall.width(font, trial) > width && !line.isEmpty()) {
                out.add(line);
                line = word;
            } else {
                line = trial;
            }
        }
        if (!line.isEmpty()) {
            out.add(line);
        }
        return out;
    }

    /* The end of what is typed that fits the box, so the caret stays in sight. */
    private static String tail(final Font font, final String text, final int width) {
        String shown = text;
        while (shown.length() > 1 && TextWall.width(font, shown) > width) {
            shown = shown.substring(1);
        }
        return shown;
    }

    /** One machine's Autopilot as this client has it. */
    private static final class Pane {

        private final List<Message> messages = new ArrayList<>();
        private final List<Hit> hits = new ArrayList<>();
        private boolean probed;
        private boolean available;
        private int tops;
        private boolean open;
        private boolean waiting;
        private boolean asks;
        private String typing = "";
        private String request = "";
        private String pendingOpen = "";
        private List<Autopilot.Row> plan = List.of();

        private void add(final Message message) {
            this.messages.add(message);
            while (this.messages.size() > MOST_MESSAGES) {
                this.messages.removeFirst();
            }
        }
    }

    /**
     * An answer another mod writes into the pane, from whatever thread it works on: the last message, put again as it
     * grows.
     *
     * @param begun whether anything was shown of it yet, so the first piece adds a message and the rest replace it
     */
    private record Reply(Pane pane, AtomicBoolean begun) implements IAutopilotAnswerer.IReply {

        @Override
        public void soFar(final String text) {
            show(text, false);
        }

        @Override
        public void done(final String text) {
            show(text, true);
        }

        @Override
        public void failed(final Component why) {
            show(why.getString(), true);
        }

        private void show(final String text, final boolean over) {
            Minecraft.getInstance().execute(() -> {
                if (!pane.waiting) {
                    return;
                }
                final Message message = new Message(false, Text.literal(text));
                if (begun.getAndSet(true) && !pane.messages.isEmpty()) {
                    pane.messages.set(pane.messages.size() - 1, message);
                } else {
                    pane.add(message);
                }
                pane.waiting = !over;
            });
        }
    }

    /** One message of the conversation: the player's or Autopilot's. */
    private record Message(boolean mine, Text text) {
    }

    /** Something drawn that a click lands on, and what it does. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /** The marks the pane is drawn with, a pixel to a cell, as the approved picture draws them. */
    private enum Glyph {
        AUTOPILOT("...##...", "..#..#..", "..#..#..", ".######.", "#.#..#.#", "##....##", "#......#"),
        CROSS("#.....#", ".#...#.", "..#.#..", "...#...", "..#.#..", ".#...#.", "#.....#"),
        UP("...#...", "..###..", ".#####.", "#######", "...#...", "...#..."),
        TICK("......#", ".....##", "#...##.", "##.##..", ".###...", "..#....");

        private final List<String> rows;

        Glyph(final String... rows) {
            this.rows = List.of(rows);
        }

        void draw(final GuiGraphics g, final int x, final int y, final int ink) {
            for (int row = 0; row < this.rows.size(); row++) {
                final String line = this.rows.get(row);
                for (int col = 0; col < line.length(); col++) {
                    if (line.charAt(col) == '#') {
                        g.fill(x + col, y + row, x + col + 1, y + row + 1, ink);
                    }
                }
            }
        }
    }

    /** The box's and the pane's colours, as the palette above names them. */
    private record Colours(int box, int boxEdge, int boxText, int mark, int npu, int npuText, int pane, int paneEdge,
                           int ink, int dim, int bubble, int card, int cardEdge, int tick, int pending, int accent) {
    }
}
