/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Frames 12's Start, on one of Autopilot's panes in the middle of the screen: its box asks Autopilot as well as
 * searches, and between the programs and the files stands what Autopilot suggests now.
 */
@TextHolder
final class AutopilotStart extends PaneStart<AutopilotPen> {

    private static final int W = 276;
    private static final int CARD_Y = 145;
    private static final int CARD_H = 30;
    private static final int NIGHT_FROM = 19 * 60;
    private static final int NIGHT_TO = 6 * 60;
    private static final Form FORM = new Form(W, 268, 6, 42.5F, 48, 46, 2, 4, 24, List.of("files", "ledge", "settings",
            "command_prompt", "software_manager", "calculator", "editor", "paint", "media_player", "messenger",
            "task_manager", "knot"));

    private static final TextKey ASK_OR_SEARCH = TextKey.of("jsc.start_12.ask_or_search", "Ask Autopilot, or search");
    private static final TextKey SUGGESTS = TextKey.of("jsc.start_12.suggests", "Autopilot suggests");
    private static final TextKey ASK_THIS = TextKey.of("jsc.start_12.ask_this", "Ask Autopilot: %s");
    private static final CountText SHOTS = new CountText(
            TextKey.of("jsc.start_12.shots.one", "A screenshot is on the desktop. Put it in Pictures?"),
            TextKey.of("jsc.start_12.shots", "%s screenshots are on the desktop. Put them in Pictures?"));
    private static final TextKey GO_DARK = TextKey.of("jsc.start_12.go_dark", "It is getting dark. Turn dark mode on?");
    private static final TextKey GO_LIGHT = TextKey.of("jsc.start_12.go_light",
            "The sun is up. Go back to the light theme?");
    private static final TextKey ASK_ANYTHING = TextKey.of("jsc.start_12.ask_anything",
            "Ask what a file is, or to open a program.");

    AutopilotStart(final DesktopState desktop) {
        super(desktop, FORM);
    }

    /** Frames 12's Start is up on this desktop, and not Frames 11's. */
    boolean active() {
        return this.desktop().prefs().skin().twelve();
    }

    /** Asks Autopilot what is typed; answers whether it is there to be asked. */
    boolean ask() {
        if (!FramesAutopilot.on(this.desktop())) {
            return false;
        }
        final String words = this.desktop().start().searchText();
        this.desktop().start().close();
        FramesAutopilot.ask(this.desktop(), words);
        return true;
    }

    @Override
    protected AutopilotPen pen(final GuiGraphics g, final List<ShellPen.Hit> hits) {
        return new AutopilotPen(g, this.desktop().textFont(), this.desktop().prefs().darkMode(), hits,
                this.desktop().hoverX(), this.desktop().hoverY());
    }

    @Override
    protected Tones tones(final AutopilotPen pen) {
        return new Tones(pen.ink(), pen.dim(), pen.link(), pen.pale(), pen.chosen());
    }

    @Override
    protected void pane(final AutopilotPen pen, final int x, final int y, final int h) {
        pen.pane(x, y, W, h);
        pen.rule(x + ShellPen.THIN, y + h - FOOT_H, W - 2 * ShellPen.THIN);
    }

    @Override
    protected void box(final AutopilotPen pen, final int x, final int y) {
        final boolean asks = FramesAutopilot.on(this.desktop());
        pen.rect(x + BOX_X, y + BOX_Y, W - 2 * BOX_X, BOX_H, pen.colours().card());
        pen.frame(x + BOX_X, y + BOX_Y, W - 2 * BOX_X, BOX_H, pen.colours().paneEdge(), ShellPen.THIN);
        pen.line(x + BOX_X, y + 25.67F, W - 2 * BOX_X, ShellPen.EDGE);
        if (asks) {
            pen.plane(x + 16, y + 13.67F);
        } else {
            pen.glyph(UnixMarks.FIND, x + 17, y + 15, pen.dim());
        }
        this.typed(pen, x, y, ShellPen.say(asks ? ASK_OR_SEARCH : DesktopTexts.SEARCH_HINT));
    }

    @Override
    protected int between(final AutopilotPen pen, final int x, final int y) {
        if (!FramesAutopilot.on(this.desktop())) {
            return CARD_Y;
        }
        final Suggestion said = this.suggested();
        final int top = y + CARD_Y;
        final int wide = W - 2 * BOX_X;
        pen.card(x + BOX_X, top, wide, CARD_H, pen.over(x + BOX_X, top, wide, CARD_H));
        pen.plane(x + 17, top + 5);
        pen.bold(ShellPen.say(SUGGESTS), x + 31, top + 5, pen.link(), ShellPen.SMALL);
        pen.text(pen.cut(ShellPen.say(said.words()), W - 48, ShellPen.SMALL), x + 31, top + 17, pen.ink(),
                ShellPen.SMALL);
        pen.hit("suggestion", x + BOX_X, top, wide, CARD_H, () -> {
            this.desktop().start().close();
            FramesAutopilot.ask(this.desktop(), said.request());
        });
        return CARD_Y + CARD_H + 9;
    }

    /* The asking of what was typed, first where nothing goes by it. */
    @Override
    protected void after(final AutopilotPen pen, final int x, final float top, final boolean none) {
        if (!FramesAutopilot.on(this.desktop())) {
            return;
        }
        final int wide = W - 2 * BOX_X;
        if (none) {
            this.picked(pen, x, top);
        } else if (pen.over(x + BOX_X, top, wide, RESULT_H)) {
            pen.rect(x + BOX_X, top, wide, RESULT_H - 1, pen.pale());
        }
        pen.plane(x + 18, top + 5);
        pen.text(pen.cut(ShellPen.say(ASK_THIS.with(this.desktop().start().searchText())), W - 58, ShellPen.SMALL),
                x + 36, top + 6.33F, pen.link(), ShellPen.SMALL);
        pen.hit("ask", x + BOX_X, top, wide, RESULT_H, this::ask);
    }

    /* What is worth saying now: screenshots left on the desktop, the light against the hour, or what can be asked. */
    private Suggestion suggested() {
        int shots = 0;
        for (final DiskFilesPayload.WireFile file : this.desktop().deskFiles()) {
            shots += file.path().substring(file.path().lastIndexOf('/') + 1).toLowerCase(Locale.ROOT)
                    .startsWith("screenshot") ? 1 : 0;
        }
        if (shots > 0) {
            return new Suggestion(SHOTS.of(shots), "move my screenshots to Pictures/Screenshots");
        }
        final int minute = this.desktop().prefs().minuteOfDay();
        final boolean night = minute >= NIGHT_FROM || minute < NIGHT_TO;
        if (night != this.desktop().prefs().darkMode()) {
            return night ? new Suggestion(GO_DARK.text(), "turn dark mode on")
                    : new Suggestion(GO_LIGHT.text(), "turn dark mode off");
        }
        return new Suggestion(ASK_ANYTHING.text(), "help");
    }

    /** Something Autopilot offers to do: how it says it, and what is asked of it when it is pressed. */
    private record Suggestion(Text words, String request) {
    }
}
