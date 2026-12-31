/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.module;

import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.gui.layout.ModuleWindowLayout;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.window.ModuleReadings;
import dev.jstech.computers.mainframe.window.ModuleWindowTexts;
import dev.jstech.computers.mainframe.window.TapeReadings;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import net.minecraft.util.CommonColors;

/**
 * The Tape Library Module's front: its two columns of shelves, every tape with its coloured tab and its bar code, the
 * rail between them with the picker that carries a tape, and beside them the drive, with its slot and its display.
 */
final class TapePicture {

    private static final int SHELF_W = 104;
    private static final int LABEL_X = 22;
    private static final int NUMBER_X = 27;
    private static final int CODE_X = 46;
    private static final int LABEL_END = 102;
    private static final int RAIL_X = 110;
    private static final int RAIL_W = 20;
    private static final int PICKER_H = 18;
    /* The picker goes to a shelf and back to the drive in this many ticks, resting a while at each end. */
    private static final double TRIP_TICKS = 120.0;
    private static final double REST = 0.3;
    private static final int REST_Y = 48;
    private static final int NEARLY_FULL = 89;
    private static final int PERMILLE = 1_000;
    private static final int TENTHS = 10;
    private static final int SECONDS_A_MINUTE = 60;
    /* The bars of a label, drawn from its shelf's number so each tape keeps its own. */
    private static final int CODE_STEP = 1_103_515_245;
    private static final int CODE_ADD = 12_345;

    private TapePicture() {
    }

    static void draw(final ModuleCanvas c) {
        final ModuleReadings read = c.read();
        final int working = read.figures().isEmpty() ? -1 : read.figure(TapeReadings.IN_DRIVE);
        for (int shelf = 0; shelf < MainframeModuleKind.TAPE_LIBRARY.places(); shelf++) {
            shelf(c, shelf, shelf == working);
        }
        rail(c, working);
        drive(c, working);
    }

    private static void shelf(final ModuleCanvas c, final int slot, final boolean out) {
        final ModuleInk.Shared ink = ModuleInk.shared();
        final int x = ModuleWindowLayout.SHELF_X + slot / ModuleWindowLayout.SHELVES * ModuleWindowLayout.SHELF_PITCH_X;
        final int y = ModuleWindowLayout.shelfY(slot % ModuleWindowLayout.SHELVES);
        final boolean in = !c.menu().getSlot(slot).getItem().isEmpty();
        c.fill(x, y, x + SHELF_W, y + 21, c.steel(-0.55));
        c.fill(x, y + 21, x + SHELF_W, y + 23, c.steel(0.18));
        c.fill(x, y + 21, x + SHELF_W, y + 22, c.steel(0.42));
        c.seat(x + 3, y + 2, SeatKind.DISK, !in);
        final String name = TapeReadings.named(slot);
        if (!in) {
            c.small(name, x + 25, y + 4, c.faint());
            c.small(c.say(ModuleWindowTexts.FREE), x + 25, y + 12, c.faint());
            return;
        }
        if (out) {
            // It lies in the drive: its shelf keeps only its place.
            c.fill(x + 3, y + 2, x + 19, y + 18, AssemblyPainter.withAlpha(CommonColors.BLACK, 150));
            final int amber = c.lit(JsTechTheme.amber());
            c.frame(x + LABEL_X, y + 2, x + LABEL_END, y + 11, amber);
            c.small(c.cut(GameText.resolve(ModuleWindowTexts.IN_THE_DRIVE.with(name)), 76), x + 25, y + 4, amber);
        } else {
            label(c, slot, x + LABEL_X, y + 2, LABEL_END - LABEL_X);
            c.small(name, x + NUMBER_X + 2, y + 4, ink.labelInk());
        }
        final int full = Math.max(0, c.read().figure(TapeReadings.FIRST_TAPE + slot));
        c.small(c.cut(c.say(c.read().word(TapeReadings.FIRST_TAPE + slot)), 63), x + LABEL_X, y + 14,
                full == 0 ? c.faint() : c.words());
        c.fill(x + 88, y + 15, x + LABEL_END, y + 18, c.steel(-0.85));
        c.fill(x + 88, y + 15, x + 88 + Math.round(14 * full / 100f), y + 18,
                c.lit(full > NEARLY_FULL ? JsTechTheme.amber() : JsTechTheme.accent()));
    }

    /* A tape's label: its coloured tab, the paper, and the bars after the room its number takes. */
    private static void label(final ModuleCanvas c, final int slot, final int x, final int y, final int w) {
        final ModuleInk.Shared ink = ModuleInk.shared();
        final int tab = c.vintage() ? JsTechTheme.dim() : ModuleInk.tab(slot);
        c.fill(x, y, x + 5, y + 9, tab);
        c.fill(x, y, x + 5, y + 1, AssemblyPainter.mix(tab, CommonColors.WHITE, 0.35f));
        c.fill(x + 5, y, x + w, y + 9, c.vintage() ? JsTechTheme.text() : ink.label());
        int seed = (slot + 1) * 7_919 + 13;
        int at = x + CODE_X - LABEL_X + 2;
        final int end = x + w - 2;
        while (at < end) {
            seed = seed * CODE_STEP + CODE_ADD & Integer.MAX_VALUE;
            final int thick = 1 + (seed >> 9) % 2;
            c.fill(at, y + 1, Math.min(at + thick, end + 1), y + 8, ink.labelInk());
            at += thick + 1 + (seed >> 13) % 2;
        }
    }

    /* The rail, and the picker on it: at rest in the middle, or going between the drive and the tape's own shelf. */
    private static void rail(final ModuleCanvas c, final int working) {
        final ModuleInk.Shared ink = ModuleInk.shared();
        final int foot = ModuleWindowLayout.artH(MainframeModuleKind.TAPE_LIBRARY) - 3;
        c.fill(RAIL_X, 3, RAIL_X + RAIL_W, foot, c.vintage() ? JsTechTheme.track() : ink.rail());
        c.fill(RAIL_X + 8, 3, RAIL_X + 12, foot, c.steel(0.4));
        c.fill(RAIL_X + 8, 3, RAIL_X + 9, foot, c.steel(0.7));
        for (int hole = 0; hole < 7; hole++) {
            c.fill(RAIL_X + 9, 10 + hole * 16, RAIL_X + 11, 12 + hole * 16, c.steel(-0.5));
        }
        int y = REST_Y;
        if (working >= 0) {
            final int shelf = ModuleWindowLayout.shelfY(working % ModuleWindowLayout.SHELVES) + 1;
            y = REST_Y + (int) Math.round((shelf - REST_Y) * trip(c.ticks() % TRIP_TICKS / TRIP_TICKS));
        }
        c.fill(RAIL_X, y, RAIL_X + RAIL_W, y + PICKER_H, c.vintage() ? c.steel(0.2) : ink.picker());
        c.frame(RAIL_X, y, RAIL_X + RAIL_W, y + PICKER_H, c.or(ink.pickerEdge()));
        c.fill(RAIL_X + 3, y + 4, RAIL_X + 17, y + 14, c.vintage() ? JsTechTheme.track() : ink.well());
        c.lamp(RAIL_X + 8, y + 7, working >= 0 ? JsTechTheme.amber() : JsTechTheme.green(), working < 0 || c.blink());
    }

    /* How far of the way to the shelf the picker is at {@code share} of its round: out, a rest, back, a rest. */
    private static double trip(final double share) {
        final double way = 0.5 - REST / 2;
        if (share < way) {
            return eased(share / way);
        }
        if (share < 0.5) {
            return 1.0;
        }
        return share < 0.5 + way ? 1.0 - eased((share - 0.5) / way) : 0.0;
    }

    private static double eased(final double t) {
        return t * t * (3 - 2 * t);
    }

    /* The drive, as its front is: the tape half in its slot, its display, and what it has left to do. */
    private static void drive(final ModuleCanvas c, final int working) {
        final ModuleInk.Shared ink = ModuleInk.shared();
        final ModuleReadings read = c.read();
        final int x = ModuleWindowLayout.FACT_X - ModuleWindowLayout.ART_X;
        final int w = ModuleWindowLayout.FACT_W;
        c.fill(x, 0, x + w, ModuleWindowLayout.DRIVE_H, c.vintage() ? JsTechTheme.track() : ink.well());
        c.frame(x, 0, x + w, ModuleWindowLayout.DRIVE_H, c.steel(0.35));
        c.plate(x + 4, 4, 60, GameText.resolve(ModuleWindowTexts.DRIVE.with(read.word(TapeReadings.FORMAT))));
        c.lamp(x + 90, 6, JsTechTheme.amber(), working >= 0 && c.blink());
        c.lamp(x + 97, 6, JsTechTheme.green(), true);
        c.fill(x + 6, 16, x + 100, 30, ink.mouth());
        c.fill(x + 6, 30, x + 100, 31, c.steel(0.3));
        if (working >= 0) {
            label(c, working, x + 12, 19, 68);
            c.small(TapeReadings.named(working), x + 19, 21, ink.labelInk());
        }
        c.fill(x + 86, 20, x + 96, 27, c.steel(0.25));
        final int glass = c.vintage() ? JsTechTheme.screen() : ink.glass();
        final int lit = c.vintage() ? JsTechTheme.text() : ink.glassInk();
        c.fill(x + 6, 35, x + 100, 60, glass);
        c.small(c.say(read.word(TapeReadings.DOES)), x + 10, 38, lit);
        if (working < 0) {
            return;
        }
        final int done = Math.clamp(read.figure(TapeReadings.DONE), 0, PERMILLE);
        c.smallRight(GameText.resolve(ModuleWindowTexts.PERCENT.with(done / TENTHS)), x + 96, 38, lit);
        c.small(c.cut(c.say(read.word(TapeReadings.JOB)), 86), x + 10, 46, lit);
        c.fill(x + 10, 55, x + 96, 57, c.vintage() ? JsTechTheme.line() : ink.glassTrack());
        c.fill(x + 10, 55, x + 10 + 86 * done / PERMILLE, 57, lit);
        final int seconds = read.figure(TapeReadings.SECONDS);
        c.smallRight(GameText.resolve(seconds < SECONDS_A_MINUTE ? ModuleWindowTexts.SECONDS_LEFT.with(seconds)
                : ModuleWindowTexts.MINUTES_LEFT.with(seconds / SECONDS_A_MINUTE)), x + 100, 64, c.words());
    }
}
