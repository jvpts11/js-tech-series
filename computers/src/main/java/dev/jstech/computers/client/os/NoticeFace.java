/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.DesktopBalloonPayload;
import dev.jstech.computers.power.UpsTexts;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * How a system tells its owner something without asking for an answer: where on the desk it stands, how it is drawn,
 * and what of it can be pressed. What goes by {@code act} takes the notice up, {@code later} and {@code close} only
 * put it away, and anywhere else on it is taken as {@code ground}.
 */
@TextHolder
abstract class NoticeFace {

    protected final DesktopState desktop;

    /** The room between two lines of a notice's words. */
    protected static final int LINE = 11;
    protected static final float CROSS = 0.9F;
    private static final int BAR_H = 3;
    private static final String NETWORK = "jsc:network";

    private static final TextKey CLICK_FOR = TextKey.of("jsc.notice.click_for", "Click here: %s");
    private static final TextKey CLICK_TO_OPEN = TextKey.of("jsc.notice.click_to_open", "Click here to open it.");
    private static final TextKey SYSTEM = TextKey.of("jsc.notice.system", "System");
    protected static final TextKey DISMISS = TextKey.of("jsc.notice.dismiss", "Dismiss");
    protected static final TextKey OPEN = TextKey.of("jsc.notice.open", "Open");
    protected static final TextKey NOW = TextKey.of("jsc.notice.now", "now");
    protected static final TextKey JUST_NOW = TextKey.of("jsc.notice.just_now", "Just now");

    protected NoticeFace(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** Whether it waits to be put away, as a box with a button does, rather than going by itself. */
    boolean waits() {
        return false;
    }

    /** Where it stands on a desk {@code sw} wide whose panel's top is at {@code tbY}: left, top, width and height. */
    abstract int[] box(DesktopNotices.Balloon shown, int tbY, int sw);

    /** Draws it in that box, telling the pen what of it can be pressed. */
    abstract void paint(ShellPen pen, DesktopNotices.Balloon shown, int[] box);

    /** The pen this face is drawn with. */
    ShellPen pen(final GuiGraphics g, final List<ShellPen.Hit> to) {
        return new ShellPen(g, this.desktop.textFont(), to, this.desktop.hoverX(), this.desktop.hoverY());
    }

    /**
     * Its words broken to {@code room}, and under them the battery of the UPS that raised it, on a system that says it
     * in words; a Frames adds when it shuts itself down.
     */
    protected final List<String> words(final DesktopNotices.Balloon shown, final int room, final boolean battery) {
        final Font font = this.desktop.textFont();
        final int width = (int) (room / ShellPen.SMALL);
        final List<String> out = new ArrayList<>(TextTable.wrap(shown.body(), width, font::width));
        if (battery && shown.battery() != null) {
            final DesktopNotices.Battery held = shown.battery();
            out.addAll(TextTable.wrap(GameText.resolve(held.minutes() > 0L
                    ? UpsTexts.PERCENT_MINUTES_LEFT.with(held.percent(), held.minutes())
                    : UpsTexts.PERCENT.with(held.percent())), width, font::width));
            if (!this.desktop.panelStyle().unixLike() && !this.desktop.quince()) {
                out.addAll(TextTable.wrap(GameText.resolve(UpsTexts.SHUTS_DOWN), width, font::width));
            }
        }
        return out;
    }

    /** What it says on the systems with no button in a notice, of what a press on it does; empty for nothing. */
    protected static String click(final DesktopNotices.Balloon shown) {
        return !shown.action().isEmpty() ? GameText.resolve(CLICK_FOR.with(shown.action()))
                : shown.opens().isEmpty() ? "" : GameText.resolve(CLICK_TO_OPEN);
    }

    /** What the button that takes it up says, or empty where there is nothing to take up. */
    protected static String action(final DesktopNotices.Balloon shown) {
        return !shown.action().isEmpty() ? shown.action() : shown.opens().isEmpty() ? "" : GameText.resolve(OPEN);
    }

    /** What it comes from: what it says so itself, else the program it opens, else the system. */
    protected final String from(final DesktopNotices.Balloon shown) {
        final String program = about(shown);
        return !shown.from().isEmpty() ? shown.from() : program.isEmpty() ? GameText.resolve(SYSTEM)
                : this.desktop.nameOf(program);
    }

    /** The picture of what it opens, the battery of the UPS that raised it, or the system's own settings. */
    protected final void icon(final ShellPen pen, final DesktopNotices.Balloon shown, final float x, final float y,
                              final float side, final int ink, final int fill) {
        if (shown.battery() != null) {
            BatteryGlyph.draw(pen.graphics(), Math.round(x), Math.round(y + side / 4), Math.round(side),
                    Math.round(side / 2), shown.battery().percent(), ink, fill);
            return;
        }
        final String about = about(shown);
        final ResourceLocation program = about.isEmpty() ? null : this.desktop.programIdFor(about);
        pen.icon(program == null ? UnixShell.SETTINGS : program, this.desktop.icons(), x, y, side);
    }

    /** The bar of the UPS's battery, how full under its start and how long it lasts under its end. */
    protected final void battery(final ShellPen pen, final DesktopNotices.Battery held, final float x, final float y,
                                 final float w, final int track, final int fill, final int ink, final int dim) {
        pen.rect(x, y, w, BAR_H, track);
        pen.rect(x, y, w * held.percent() / 100, BAR_H, fill);
        pen.text(GameText.resolve(UpsTexts.PERCENT.with(held.percent())), x, y + 6, ink, ShellPen.SMALL);
        if (held.minutes() > 0L) {
            pen.textTo(GameText.resolve(UpsTexts.MINUTES_LEFT.with(held.minutes())), x + w, y + 6, dim,
                    ShellPen.SMALL);
        }
    }

    /** The lines of its words from {@code y} down, {@code step} apart; answers where the next would stand. */
    protected static float lines(final ShellPen pen, final List<String> words, final float x, final float y,
                                 final float step, final int ink) {
        float at = y;
        for (final String line : words) {
            pen.text(line, x, at, ink, ShellPen.SMALL);
            at += step;
        }
        return at;
    }

    /** The cross that puts it away. */
    protected static void cross(final ShellPen pen, final float x, final float y, final int ink) {
        pen.glyph(DroidixMarks.CROSS, x, y, ink, CROSS);
        pen.hit("close", x - 4, y - 4, 13, 13, () -> { });
    }

    /*
     * The program a notice is about by its key, or empty for one of the system's own: somebody's words are the
     * Messenger's, and two computers of one name are the network's.
     */
    private static String about(final DesktopNotices.Balloon shown) {
        return shown.opens().startsWith(UnixPanes.TALK) ? MessengerApp.KEY
                : DesktopBalloonPayload.RENAME_COMPUTER.equals(shown.opens()) ? NETWORK : shown.opens();
    }
}
