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
import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.desktop.AskAutopilotPayload;
import dev.jstech.computers.operation.payload.desktop.AutopilotReplyPayload;
import dev.jstech.computers.os.autopilot.Autopilot;
import dev.jstech.computers.os.autopilot.AutopilotIntents;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Frames 12's Autopilot on the desk (computers/docs/design/operating-systems.md): the box that asks it in the taskbar,
 * right of Start, and its pane docked at the right of the screen, the conversation in it, what it did or would do on a
 * card, and the yes it asks before it changes files. The answers are the machine's; this draws them and sends what is
 * typed. It is there only on Frames 12 with a neural processor strong enough, which the machine says when the desk
 * first asks.
 */
@TextHolder
public final class FramesAutopilot {

    /* The least and the most the box in the taskbar is wide, as its words are in the player's language; and its gap. */
    private static final int BOX_LEAST = 96;
    private static final int BOX_MOST = 150;
    private static final int BOX_GAP = 6;
    /* The room beside the tray the neural processor's mark stands in. */
    private static final int MARK_ROOM = 26;
    private static final int BOX_H = 16;
    private static final int PANE_W = 168;
    private static final int PAD = 7;
    /** How tall the pane's head is, a line under it. */
    private static final int HEAD_H = 32;
    /** Where Autopilot's words begin, right of its plane. */
    private static final int WORDS_X = 21;
    private static final int LINE_H = 10;
    /** The room between one thing said and the next. */
    private static final int GAP = 7;
    private static final int INPUT_H = 18;
    private static final int BUTTON_H = 14;
    /** How tall a row of the card is, and the square its mark stands on. */
    private static final int ROW_H = 16;
    private static final int TILE = 13;
    private static final int SCROLL_STEP = 24;
    private static final int CARET_TICKS = 10;
    private static final int MOST_MESSAGES = 24;
    /* How long an answer is waited for: the machine's comes at once, another mod's model may think for a while. */
    private static final long MACHINE_PATIENCE_MS = 10_000L;
    private static final long ANSWERER_PATIENCE_MS = 120_000L;
    private static final ResourceLocation FRAMES_12 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_12");

    private static final TextKey TITLE = TextKey.of("jsc.autopilot.pane.title", "Autopilot");
    private static final TextKey ASK = TextKey.of("jsc.autopilot.pane.ask", "Ask Autopilot");
    private static final TextKey GREETING = TextKey.of("jsc.autopilot.pane.greeting",
            "Ask me to change a setting, tidy your files, open a program, or tell you about this PC.");
    private static final TextKey ASKS_FIRST = TextKey.of("jsc.autopilot.pane.asks_first",
            "Autopilot asks before it changes your files.");
    private static final TextKey DO_IT = TextKey.of("jsc.autopilot.pane.do_it", "Move them");
    private static final TextKey SHOW_FIRST = TextKey.of("jsc.autopilot.pane.show_first", "Show first");
    private static final TextKey ON_NPU = TextKey.of("jsc.autopilot.pane.on_npu", "On this PC's NPU, %s TOPS");
    private static final TextKey ANSWERS = TextKey.of("jsc.autopilot.pane.answers", "Also answering: %s");
    private static final TextKey WHAT_IS = TextKey.of("jsc.autopilot.pane.what_is", "What is %s?");
    private static final TextKey NO_ANSWER = TextKey.of("jsc.autopilot.pane.no_answer",
            "Autopilot did not answer. Ask again.");

    /* Each machine's Autopilot as this client has it: whether it runs there, the conversation, and the box typed in. */
    private static final Map<IHostAddress, Pane> PANES = HostMemory.ofAll();

    private FramesAutopilot() {
    }

    /** Forgets every machine's pane, as the player leaves a world, so the next one's machines are asked afresh. */
    static void forgetAll() {
        PANES.clear();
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
        // Only from the player's own screen: a machine answers nobody who merely passes by its monitor in the world.
        if (!pane.probed && !OffscreenDesktop.drawingFace()) {
            pane.probed = true;
            PacketDistributor.sendToServer(new AskAutopilotPayload(desktop.host(), "", false));
        }
        return pane.available;
    }

    /** How strong the machine's neural processor is, as it last said, in TOPS; nothing before it did. */
    static int tops(final DesktopState desktop) {
        final Pane pane = PANES.get(desktop.host());
        return pane == null ? 0 : pane.tops;
    }

    /** Switches it on or off on the machine, and asks it how it stands. */
    static void turn(final DesktopState desktop, final boolean on) {
        PacketDistributor.sendToServer(new SetSettingPayload(desktop.host(), "autopilot", on ? "on" : "off"));
        PacketDistributor.sendToServer(new AskAutopilotPayload(desktop.host(), "", false));
    }

    /** The room the box takes in the taskbar after Start: nothing where Autopilot is not. */
    static int room(final DesktopState desktop) {
        return on(desktop) ? boxWidth() + BOX_GAP : 0;
    }

    /* How wide the box in the taskbar is: what it says, with the plane before it. */
    private static int boxWidth() {
        return Math.clamp(AutopilotArt.boxWidth(Minecraft.getInstance().font, GameText.resolve(ASK.text())),
                BOX_LEAST, BOX_MOST);
    }

    /** The room the neural processor's mark takes beside the tray: nothing where Autopilot is not. */
    static int markRoom(final DesktopState desktop) {
        return on(desktop) ? MARK_ROOM : 0;
    }

    /** The box that asks Autopilot, at {@code x} in the taskbar, and the NPU's mark by the tray at {@code trayX}. */
    static void drawBox(final GuiGraphics g, final Font font, final DesktopState desktop, final int x, final int tbY,
                        final int trayX, final int mx, final int my) {
        if (!on(desktop)) {
            return;
        }
        final AutopilotArt.Colours c = AutopilotArt.colours();
        final int y = tbY + (DesktopScreen.TASKBAR_H - BOX_H) / 2;
        final int wide = boxWidth();
        final boolean hot = open(desktop) || mx >= x && mx < x + wide && my >= tbY;
        AutopilotArt.box(g, font, GameText.resolve(ASK.text()), x, y, wide, BOX_H, hot);
        final int mark = trayX - MARK_ROOM + 2;
        g.fill(mark, y + 2, mark + 20, y + BOX_H - 2, c.npuEdge());
        g.fill(mark + 1, y + 3, mark + 19, y + BOX_H - 3, c.npu());
        TextWall.centered(g, font, "NPU", mark + 10, y + 5, c.npuText());
    }

    /** A click on the taskbar box at {@code x}: the pane opens, or closes again. */
    static boolean clickBox(final DesktopState desktop, final double mx, final double my, final int x,
                            final int tbY) {
        if (mx < x || mx >= x + boxWidth() || my < tbY) {
            return false;
        }
        return toggle(desktop);
    }

    /** Opens the pane, or closes it again; false on a desk Autopilot is not on. */
    static boolean toggle(final DesktopState desktop) {
        if (!on(desktop)) {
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
        pane.expire();
        pane.hits.clear();
        final AutopilotArt.Colours c = AutopilotArt.colours(desktop.prefs().darkMode());
        final int x0 = sw - PANE_W - 6;
        final int x1 = sw - 6;
        final int y0 = 6;
        final int y1 = tbY - 6;
        g.fill(x0, y0, x1, y1, c.paneEdge());
        g.fillGradient(x0 + 1, y0 + 1, x1 - 1, y1 - 1, c.pane(), c.paneLow());
        head(g, font, c, pane, desktop, x0, x1, y0);
        final int inputTop = y1 - INPUT_H - 8;
        talk(g, font, c, pane, desktop, x0, x1, y0 + HEAD_H + 1, inputTop - 4);
        input(g, font, c, pane, desktop, x0, x1, inputTop, blink);
    }

    /** The wheel turned over the pane: the conversation goes up or down. */
    static boolean scrolled(final DesktopState desktop, final double mx, final double my, final int sw,
                            final int tbY, final double delta) {
        if (!open(desktop) || mx < sw - PANE_W - 6 || my >= tbY) {
            return false;
        }
        PANES.get(desktop.host()).up += delta > 0 ? SCROLL_STEP : -SCROLL_STEP;
        return true;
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
        return mx >= sw - PANE_W - 6 && my < tbY;
    }

    /**
     * The middle of a button of the pane as it was last drawn, or null while it shows none of that name: {@code close},
     * {@code do} and {@code show} on the card of what it would do, and {@code send}.
     */
    @Nullable
    static int[] button(final DesktopState desktop, final String name) {
        final Pane pane = PANES.get(desktop.host());
        return pane == null ? null : pane.hits.stream().filter(hit -> hit.name().equals(name)).findFirst()
                .map(hit -> new int[] {hit.x() + hit.w() / 2, hit.y() + hit.h() / 2}).orElse(null);
    }

    /** A character typed while the pane is open, into its box. */
    static boolean typed(final DesktopState desktop, final char letter) {
        if (!open(desktop)) {
            return false;
        }
        final Pane pane = PANES.get(desktop.host());
        pane.typing.type(letter);
        return true;
    }

    /** A key while the pane is open: Enter sends what is typed, Escape closes it, the rest are its line's own. */
    static boolean key(final DesktopState desktop, final int key, final int modifiers) {
        if (!open(desktop)) {
            return false;
        }
        final Pane pane = PANES.get(desktop.host());
        switch (key) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> send(desktop, pane);
            case GLFW.GLFW_KEY_ESCAPE -> pane.open = false;
            default -> pane.typing.press(key, modifiers);
        }
        return true;
    }

    /** Brings the pane out and asks {@code words} in it, as if they were typed there. */
    static void ask(final DesktopState desktop, final String words) {
        if (!on(desktop)) {
            return;
        }
        final Pane pane = PANES.get(desktop.host());
        pane.open = true;
        pane.typing.set(words.length() > AskAutopilotPayload.MOST_REQUEST
                ? words.substring(0, AskAutopilotPayload.MOST_REQUEST) : words);
        send(desktop, pane);
    }

    /** Brings the pane out and asks what the file or folder at {@code path} is, by its {@code name}. */
    static void askAbout(final DesktopState desktop, final String path, final String name) {
        if (!on(desktop)) {
            return;
        }
        final Pane pane = PANES.get(desktop.host());
        pane.expire();
        pane.open = true;
        if (pane.waiting) {
            return;
        }
        pane.add(new Message(true, WHAT_IS.with(name)));
        pane.plan = List.of();
        pane.asks = false;
        pane.up = 0;
        pane.waitFor(MACHINE_PATIENCE_MS);
        final String where = path.isEmpty() ? "C:/" : path.indexOf('/') < 0 ? "C:/" + path : path;
        PacketDistributor.sendToServer(new AskAutopilotPayload(desktop.host(), "what is \"" + where + "\"", false));
    }

    private static void send(final DesktopState desktop, final Pane pane) {
        final String request = pane.typing.text().trim();
        pane.expire();
        if (request.isEmpty() || pane.waiting) {
            return;
        }
        pane.add(new Message(true, Text.literal(request)));
        pane.typing.clear();
        pane.plan = List.of();
        pane.asks = false;
        pane.up = 0;
        final Launcher asked = askedToOpen(desktop, request);
        if (asked != null) {
            pane.add(new Message(false, Autopilot.opening(asked.label())));
            desktop.opener().run(asked);
            return;
        }
        // What asks for nothing the small model does goes to whatever another mod answers questions with, if anything.
        final IAutopilotAnswerer answerer = AutopilotIntents.asksNothingKnown(request)
                ? AutopilotAnswerers.readyOn(desktop.host()).orElse(null) : null;
        if (answerer == null) {
            pane.waitFor(MACHINE_PATIENCE_MS);
            PacketDistributor.sendToServer(new AskAutopilotPayload(desktop.host(), request, false));
        } else {
            pane.waitFor(ANSWERER_PATIENCE_MS);
            answerer.answer(desktop.host(), request, new Reply(pane, pane.question, new AtomicBoolean()));
        }
    }

    /*
     * The program of this desk a request asks for and nothing else, by its name alone or after "open", or null. The
     * desk knows it by every name its Start menu's search does, and has the ones that are no program of the disk's,
     * such as Settings.
     */
    @Nullable
    private static Launcher askedToOpen(final DesktopState desktop, final String request) {
        if (AutopilotIntents.asksNothingKnown(request)) {
            return desktop.catalogue().named(request);
        }
        final List<AutopilotIntents.Intent> asked = AutopilotIntents.parse(request);
        return asked.size() == 1 && asked.getFirst().kind() == AutopilotIntents.Kind.OPEN
                && !asked.getFirst().argument().isEmpty()
                ? desktop.catalogue().named(asked.getFirst().argument()) : null;
    }

    /* The player's yes to what it planned: the same request again, confirmed. */
    private static void confirm(final DesktopState desktop, final Pane pane) {
        pane.asks = false;
        pane.waitFor(MACHINE_PATIENCE_MS);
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

    /* The fade over everything, the plane and the name, what answers on this machine, and the cross that closes it. */
    private static void head(final GuiGraphics g, final Font font, final AutopilotArt.Colours c, final Pane pane,
                             final DesktopState desktop, final int x0, final int x1, final int y0) {
        AutopilotArt.fade(g, x0 + 1, y0 + 1, PANE_W - 2, 2);
        AutopilotArt.plane(g, x0 + PAD + 1, y0 + 9);
        Draw.text(g, font, Component.literal(GameText.resolve(TITLE.text())).withStyle(ChatFormatting.BOLD),
                x0 + PAD + 16, y0 + 9, c.ink());
        // Its own model on the NPU, or beside it what another mod answers with, when it can answer here.
        final String answers = AutopilotAnswerers.readyOn(desktop.host())
                .map(answerer -> GameText.resolve(ANSWERS.with(answerer.name().getString())))
                .orElseGet(() -> GameText.resolve(ON_NPU.with(pane.tops)));
        TextWall.draw(g, font, TextWall.clip(font, answers, PANE_W - 2 * PAD - 20), x0 + PAD + 16, y0 + 20, c.dim());
        AutopilotArt.Glyph.CROSS.draw(g, x1 - 14, y0 + 10, c.dim());
        pane.hits.add(new Hit("close", x1 - 18, y0 + 6, 13, 13, () -> pane.open = false));
        g.fill(x0 + 1, y0 + HEAD_H, x1 - 1, y0 + HEAD_H + 1, c.line());
    }

    /* The conversation and, under it, what it did or would do; its end is what is seen, the rest a turn of the wheel up. */
    private static void talk(final GuiGraphics g, final Font font, final AutopilotArt.Colours c, final Pane pane,
                             final DesktopState desktop, final int x0, final int x1, final int top, final int bottom) {
        final List<Message> all = pane.messages.isEmpty() ? List.of(new Message(false, GREETING.text()))
                : pane.messages;
        final int width = PANE_W - WORDS_X - PAD - 1;
        int tall = GAP;
        for (final Message message : all) {
            tall += lines(font, GameText.resolve(message.text()), width).size() * LINE_H + (message.mine() ? 6 : 0)
                    + GAP;
        }
        final int note = pane.asks ? lines(font, GameText.resolve(ASKS_FIRST.text()), width * 4 / 3).size()
                * TextWall.ROW + 5 : 0;
        tall += pane.plan.isEmpty() ? 0 : cardHeight(pane) + note + 4;
        final int hidden = Math.max(0, tall - (bottom - top));
        pane.up = Math.clamp(pane.up, 0, hidden);
        int y = top + GAP - hidden + pane.up;
        Draw.pushScissor(g, x0 + 1, top, x1 - 1, bottom);
        for (final Message message : all) {
            final List<String> words = lines(font, GameText.resolve(message.text()), width);
            y = message.mine() ? mine(g, font, c, words, x1, y) : answer(g, font, c, words, x0, y);
        }
        if (!pane.plan.isEmpty()) {
            final int hits = pane.hits.size();
            card(g, font, c, pane, desktop, x0 + WORDS_X, x1 - PAD - 1, y);
            // A button turned out of sight takes no click where something else is seen.
            pane.hits.subList(hits, pane.hits.size()).removeIf(hit -> hit.y() < top || hit.y() + hit.h() > bottom);
            if (pane.asks) {
                TextWall.paragraph(g, font, GameText.resolve(ASKS_FIRST.text()), x0 + WORDS_X,
                        y + cardHeight(pane) + 5, width, c.dim());
            }
        }
        Draw.popScissor(g);
    }

    /* The player's words, at the right on the fade's own blue. */
    private static int mine(final GuiGraphics g, final Font font, final AutopilotArt.Colours c,
                            final List<String> words, final int x1, final int y) {
        int widest = 0;
        for (final String line : words) {
            widest = Math.max(widest, font.width(line));
        }
        final int w = widest + 14;
        final int h = words.size() * LINE_H + 6;
        AutopilotArt.across(g, x1 - PAD - 1 - w, y, w, h, c.mineFrom(), c.mineTo());
        for (int i = 0; i < words.size(); i++) {
            Draw.text(g, font, words.get(i), x1 - PAD - 1 - w + 7, y + 4 + i * LINE_H, c.mineText());
        }
        return y + h + GAP;
    }

    /* Autopilot's words, beside its plane. */
    private static int answer(final GuiGraphics g, final Font font, final AutopilotArt.Colours c,
                              final List<String> words, final int x0, final int y) {
        AutopilotArt.plane(g, x0 + PAD, y - 1);
        for (int i = 0; i < words.size(); i++) {
            Draw.text(g, font, words.get(i), x0 + WORDS_X, y + i * LINE_H, c.ink());
        }
        return y + words.size() * LINE_H + GAP;
    }

    private static int cardHeight(final Pane pane) {
        return pane.plan.size() * ROW_H + 7 + (pane.asks ? BUTTON_H + 5 : 0);
    }

    /* What it did or would do, a row each with how many files it is about, and, while a row waits, its two buttons. */
    private static void card(final GuiGraphics g, final Font font, final AutopilotArt.Colours c, final Pane pane,
                             final DesktopState desktop, final int x0, final int x1, final int y) {
        final int h = cardHeight(pane);
        g.fill(x0, y, x1, y + h, c.line());
        g.fill(x0 + 1, y + 1, x1 - 1, y + h - 1, c.card());
        int ty = y + 5;
        for (final Autopilot.Row row : pane.plan) {
            g.fill(x0 + 5, ty, x0 + 5 + TILE, ty + TILE, row.done() ? c.doneTile() : c.laterTile());
            if (row.done()) {
                AutopilotArt.Glyph.TICK.draw(g, x0 + 8, ty + 4, c.done());
            } else {
                AutopilotArt.Glyph.FOLDER.draw(g, x0 + 7, ty + 3, c.later());
            }
            final String count = row.count() == 0 ? "" : Integer.toString(row.count());
            final int room = x1 - x0 - TILE - 18 - (count.isEmpty() ? 0 : font.width(count) + 4);
            // A name too long for its row is told in small letters before it is told in part.
            final String name = GameText.resolve(row.text());
            if (font.width(name) <= room) {
                Draw.text(g, font, name, x0 + TILE + 10, ty + 3, c.ink());
            } else {
                TextWall.draw(g, font, TextWall.clip(font, name, room), x0 + TILE + 10, ty + 4, c.ink());
            }
            Draw.text(g, font, count, x1 - 8 - font.width(count), ty + 3, c.dim());
            ty += ROW_H;
        }
        if (pane.asks) {
            final int by = y + h - BUTTON_H - 5;
            final int doW = button(g, font, c, GameText.resolve(DO_IT.text()), x0 + 5, by, true);
            pane.hits.add(new Hit("do", x0 + 5, by, doW, BUTTON_H, () -> confirm(desktop, pane)));
            final int showX = x0 + doW + 9;
            final int showW = button(g, font, c, GameText.resolve(SHOW_FIRST.text()), showX, by, false);
            pane.hits.add(new Hit("show", showX, by, showW, BUTTON_H, () -> openProgram(desktop, "jsc:files")));
        }
    }

    private static int button(final GuiGraphics g, final Font font, final AutopilotArt.Colours c, final String label,
                              final int x, final int y, final boolean primary) {
        final int w = font.width(label) + 10;
        if (primary) {
            AutopilotArt.across(g, x, y, w, BUTTON_H, c.mineFrom(), c.mineTo());
        } else {
            g.fill(x, y, x + w, y + BUTTON_H, c.line());
            g.fill(x + 1, y + 1, x + w - 1, y + BUTTON_H - 1, c.card());
        }
        Draw.text(g, font, label, x + 5, y + 3, primary ? c.mineText() : c.ink());
        return w;
    }

    /* The box at the foot of the pane that is typed in, the fade round it, its placeholder and its send button. */
    private static void input(final GuiGraphics g, final Font font, final AutopilotArt.Colours c, final Pane pane,
                              final DesktopState desktop, final int x0, final int x1, final int top,
                              final int blink) {
        AutopilotArt.fade(g, x0 + PAD, top, PANE_W - 2 * PAD, INPUT_H);
        g.fill(x0 + PAD + 1, top + 1, x1 - PAD - 1, top + INPUT_H - 1, c.card());
        final int room = PANE_W - 2 * PAD - 30;
        if (pane.typing.isEmpty()) {
            Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(ASK.text()), room), x0 + PAD + 8, top + 5,
                    c.dim());
        }
        pane.typing.draw(g, font, x0 + PAD + 6, top + 5, room, c.ink(), blink / CARET_TICKS % 2 == 0);
        final int sx = x1 - PAD - 16;
        AutopilotArt.across(g, sx, top + 3, 13, INPUT_H - 6, c.mineFrom(), c.mineTo());
        AutopilotArt.Glyph.UP.draw(g, sx + 3, top + 5, c.mineText());
        pane.hits.add(new Hit("send", sx, top, 14, INPUT_H, () -> send(desktop, pane)));
    }

    /* Words folded to that width, a row each, the breaks written in them kept. */
    private static List<String> lines(final Font font, final String text, final int width) {
        final List<String> out = new ArrayList<>();
        for (final String written : text.split("\n")) {
            String line = "";
            for (final String word : written.split(" ")) {
                final String trial = line.isEmpty() ? word : line + " " + word;
                if (font.width(trial) > width && !line.isEmpty()) {
                    out.add(line);
                    line = word;
                } else {
                    line = trial;
                }
            }
            out.add(line);
        }
        return out;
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
        /* Until when an answer is waited for, and which question it is to, counted from the first. */
        private long patientUntil;
        private int question;
        private boolean asks;
        /** How far up from its end the conversation is turned, in pixels. */
        private int up;
        private final TypedText typing = new TypedText(AskAutopilotPayload.MOST_REQUEST);
        private String request = "";
        private String pendingOpen = "";
        private List<Autopilot.Row> plan = List.of();

        private void add(final Message message) {
            this.messages.add(message);
            while (this.messages.size() > MOST_MESSAGES) {
                this.messages.removeFirst();
            }
        }

        /* Another question asked, whose answer is waited for that long. */
        private void waitFor(final long patienceMs) {
            this.question++;
            this.waiting = true;
            this.patientUntil = Util.getMillis() + patienceMs;
        }

        /*
         * Stops waiting for an answer that is never coming: a machine broken or gone out of reach meanwhile answers
         * nothing, and the pane would take no other question.
         */
        private void expire() {
            if (this.waiting && Util.getMillis() >= this.patientUntil) {
                this.waiting = false;
                add(new Message(false, NO_ANSWER.text()));
            }
        }
    }

    /**
     * An answer another mod writes into the pane, from whatever thread it works on: the last message, put again as it
     * grows.
     *
     * @param question which question of the pane it answers: one given up on is not shown under the next
     * @param begun    whether anything was shown of it yet, so the first piece adds a message and the rest replace it
     */
    private record Reply(Pane pane, int question, AtomicBoolean begun) implements IAutopilotAnswerer.IReply {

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
                if (!pane.waiting || pane.question != question) {
                    return;
                }
                // Words still coming are an answer on its way, waited for as long again.
                pane.patientUntil = Util.getMillis() + ANSWERER_PATIENCE_MS;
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

    /** Something drawn that a click lands on, by a name of its own, and what it does. */
    private record Hit(String name, int x, int y, int w, int h, Runnable action) {
    }
}
