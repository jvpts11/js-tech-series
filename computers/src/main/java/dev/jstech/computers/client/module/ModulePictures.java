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
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.util.CommonColors;

/**
 * The pictures of the modules, each as the module it is of is inside: the Storage Module's caddies, the Card Expansion
 * Module's cards over their switch, the Memory Expansion Module's drawers, the Power Module's packs between the line and
 * the Mainframe, and the Cooling Module's plates between the two waters.
 */
public final class ModulePictures {

    /* A disk past this many hundredths is shown in amber, as its fact is. */
    private static final int FULL = 85;
    private static final int PACKS = 6;
    private static final int PACK_BARS = 8;
    private static final int PERMILLE = 1_000;
    private static final int PLATES = 11;
    /* How far apart the marks that ride a pipe or a wire are, and the ticks one takes to come to the next's place. */
    private static final int MARK_GAP = 8;
    private static final double MARK_TICKS = 16.0;

    private static final Map<MainframeModuleKind, Consumer<ModuleCanvas>> BY_KIND = Map.of(
            MainframeModuleKind.STORAGE, ModulePictures::storage,
            MainframeModuleKind.CARD_EXPANSION, ModulePictures::cards,
            MainframeModuleKind.MEMORY_EXPANSION, ModulePictures::memory,
            MainframeModuleKind.POWER, ModulePictures::power,
            MainframeModuleKind.COOLING, ModulePictures::cooling,
            MainframeModuleKind.TAPE_LIBRARY, TapePicture::draw,
            MainframeModuleKind.IO, IoPicture::draw);

    private ModulePictures() {
    }

    /** Draws the picture of the module {@code canvas} is of, in its cage. */
    static void draw(final ModuleCanvas canvas) {
        final MainframeModuleKind kind = canvas.menu().module().kind();
        canvas.cage(ModuleWindowLayout.ART_W, ModuleWindowLayout.artH(kind));
        final Consumer<ModuleCanvas> picture = BY_KIND.get(kind);
        if (picture != null) {
            picture.accept(canvas);
        }
    }

    private static void storage(final ModuleCanvas c) {
        final ModuleReadings read = c.read();
        for (int bay = 0; bay < MainframeModuleKind.STORAGE.places(); bay++) {
            final int x = ModuleWindowLayout.BAY_X + bay * ModuleWindowLayout.BAY_PITCH;
            final boolean in = !c.menu().getSlot(bay).getItem().isEmpty();
            final int full = Math.max(0, read.figure(bay));
            c.fill(x, 6, x + 34, 97, c.steel(in ? 0.02 : -0.4));
            c.frame(x, 6, x + 34, 97, c.steel(0.28));
            c.fill(x + 4, 9, x + 30, 14, in ? c.metal().bar() : c.steel(-0.2));
            c.plate(x + 4, 17, 26, GameText.resolve(ModuleWindowTexts.BAY.with(bay + 1)));
            c.seat(x + 9, 30, SeatKind.DISK, !in);
            c.plate(x + 4, 51, 26, in ? c.say(read.word(bay)) : c.say(ModuleWindowTexts.EMPTY),
                    in ? c.words() : c.faint());
            if (in) {
                c.fill(x + 5, 63, x + 29, 66, c.steel(-0.75));
                c.fill(x + 5, 63, x + 5 + Math.max(full > 0 ? 1 : 0, 24 * full / 100), 66,
                        c.lit(full >= FULL ? JsTechTheme.amber() : JsTechTheme.accent()));
            }
            for (int slit = 0; slit < 5; slit++) {
                c.fill(x + 5, 71 + slit * 3, x + 29, 72 + slit * 3, c.steel(-0.6));
            }
            c.lamp(x + 8, 89, JsTechTheme.green(), in);
            c.lamp(x + 15, 89, JsTechTheme.amber(), in && full >= FULL);
        }
    }

    private static void cards(final ModuleCanvas c) {
        final ModuleInk.Shared ink = ModuleInk.shared();
        c.plate(6, 5, 70, c.say(ModuleWindowTexts.SWITCH));
        c.fill(6, 86, ModuleWindowLayout.ART_W - 6, 96, c.metal().board());
        for (int slot = 0; slot < MainframeModuleKind.CARD_EXPANSION.places(); slot++) {
            final int x = ModuleWindowLayout.CARD_X + slot * ModuleWindowLayout.CARD_PITCH;
            final int y = ModuleWindowLayout.CARD_Y;
            final boolean in = !c.menu().getSlot(slot).getItem().isEmpty();
            // The bracket at its back, the board under its cooler, and the end of its connector.
            c.fill(x - 2, y - 5, x + 18, y - 2, c.or(ink.bracket()));
            c.fill(x + 1, y - 4, x + 15, y - 3, c.steel(-0.7));
            if (in) {
                c.fill(x + 1, y + 17, x + 15, y + 48, c.vintage() ? c.metal().board() : ink.card());
                c.fill(x + 3, y + 20, x + 13, y + 44, c.vintage() ? JsTechTheme.track() : ink.cooler());
                for (int fin = y + 21; fin < y + 43; fin += 2) {
                    c.fill(x + 4, fin, x + 12, fin + 1, c.or(ink.fin()));
                }
            }
            c.fill(x + 6, y + 48, x + 10, y + 51, ink.foot());
            c.seat(x, y, SeatKind.CARD, !in);
            final int lanes = c.read().figure(slot);
            c.plate(x - 5, y + 52, 26, in && lanes > 0
                    ? GameText.resolve(ModuleWindowTexts.CARD_AT.with(slot + 1, lanes)) : String.valueOf(slot + 1));
            // Its lanes down to the switch's board.
            c.fill(x + 7, 86, x + 9, 96, in ? c.vintage() ? JsTechTheme.accent() : ink.data() : c.steel(-0.2));
            if (in) {
                c.fill(x + 7, 86, x + 8, 96, AssemblyPainter.mix(c.vintage() ? JsTechTheme.accent() : ink.data(),
                        CommonColors.WHITE, 0.3f));
            }
        }
    }

    private static void memory(final ModuleCanvas c) {
        for (int drawer = 0; drawer < ModuleWindowLayout.DRAWERS; drawer++) {
            final int out = ModuleWindowLayout.drawerX(drawer);
            final int y = 5 + drawer * ModuleWindowLayout.DRAWER_PITCH;
            c.fill(6 + out, y, 226 + out, y + 22, c.steel(0.06));
            c.frame(6 + out, y, 226 + out, y + 22, c.steel(0.3));
            c.fill(206 + out, y + 7, 222 + out, y + 15, c.metal().bar());
            c.plate(10 + out, y + 7, 41, GameText.resolve(ModuleWindowTexts.DRAWER.with(drawer + 1)));
            for (int stick = 0; stick < ModuleWindowLayout.STICKS; stick++) {
                final int x = ModuleWindowLayout.STICK_X + stick * ModuleWindowLayout.STICK_PITCH + out;
                final boolean in = !c.menu().getSlot(drawer * ModuleWindowLayout.STICKS + stick).getItem().isEmpty();
                c.seat(x, y + 3, SeatKind.RAM, !in);
                c.small(String.valueOf(stick + 1), x + 20, y + 9, in ? c.words() : c.faint());
            }
        }
    }

    private static void power(final ModuleCanvas c) {
        final ModuleReadings read = c.read();
        final int left = read.figure(0);
        final boolean line = read.figure(1) > 0;
        final boolean battery = read.figure(2) > 0;
        final boolean runs = read.figure(3) > 0;
        final int charge = left < PERMILLE / 2 || battery ? JsTechTheme.amber() : JsTechTheme.green();
        powerPart(c, 8, c.say(ModuleWindowTexts.LINE), c.say(read.word(0)),
                line ? JsTechTheme.green() : JsTechTheme.red());
        powerPart(c, 88, c.say(ModuleWindowTexts.BATTERIES), c.say(read.word(1)), charge);
        powerPart(c, 168, c.say(ModuleWindowTexts.MAINFRAME), c.say(read.word(2)),
                runs ? JsTechTheme.green() : JsTechTheme.dim());
        for (int mark = 0; mark < 3; mark++) {
            // What flows is seen flowing: one mark of three lit after the other, the way the energy goes.
            final int green = c.lit(JsTechTheme.green());
            final int flow = (int) (c.ticks() / 5.0) % 3 == mark ? green
                    : AssemblyPainter.mix(green, c.steel(-0.45), 0.5f);
            c.fill(73 + mark * 5, 19, 76 + mark * 5, 21, line ? flow
                    : mark == 1 ? c.lit(JsTechTheme.red()) : c.steel(-0.1));
            c.fill(153 + mark * 5, 19, 156 + mark * 5, 21, runs ? flow : c.steel(-0.1));
        }
        for (int pack = 0; pack < PACKS; pack++) {
            final int x = 8 + pack * 38;
            c.fill(x, 42, x + 34, 97, c.vintage() ? JsTechTheme.track() : ModuleInk.shared().well());
            c.frame(x, 42, x + 34, 97, c.steel(0.25));
            c.fill(x + 11, 40, x + 23, 43, c.steel(0.3));
            // The packs empty one after the other, the last of them first.
            final double share = Math.clamp(left * PACKS / (double) PERMILLE - pack, 0.0, 1.0);
            final int bars = (int) Math.ceil(share * PACK_BARS);
            for (int bar = 0; bar < PACK_BARS; bar++) {
                c.fill(x + 5, 82 - bar * 5, x + 29, 85 - bar * 5, bar >= bars ? c.steel(-0.88)
                        : c.lit(share > 0.5 ? JsTechTheme.green() : JsTechTheme.amber()));
            }
            c.plate(x + 3, 88, 28, GameText.resolve(ModuleWindowTexts.PACK.with(pack + 1)));
        }
    }

    private static void powerPart(final ModuleCanvas c, final int x, final String name, final String says,
                                  final int ink) {
        c.panel(x, 6, 64, 28);
        c.small(name, x + 4, 10, JsTechTheme.dim());
        c.small(c.cut(says, 58), x + 4, 21, ink);
    }

    private static void cooling(final ModuleCanvas c) {
        final ModuleReadings read = c.read();
        final ModuleInk.Shared ink = ModuleInk.shared();
        final int cold = c.vintage() ? JsTechTheme.dim() : ink.cold();
        final int hot = c.vintage() ? JsTechTheme.accent() : ink.hot();
        final boolean moves = read.figure(0) > 0;
        c.pipe(60, 38, 36, 4, hot);
        c.pipe(60, 64, 36, 4, cold);
        c.pipe(144, 38, 34, 4, cold);
        c.pipe(144, 64, 34, 4, hot);
        coolingPart(c, 8, c.say(ModuleWindowTexts.MAINFRAME), c.say(read.word(0)), JsTechTheme.red(),
                c.say(read.word(1)), JsTechTheme.red());
        coolingPart(c, 178, c.say(ModuleWindowTexts.BUILDING), c.say(read.word(2)), ink.coldWords(),
                c.say(read.word(3)), JsTechTheme.red());
        c.fill(96, 14, 144, 90, c.steel(0.1));
        c.frame(96, 14, 144, 90, c.steel(0.4));
        for (int plate = 0; plate < PLATES; plate++) {
            final int water = plate % 2 == 0 ? hot : cold;
            c.fill(99 + plate * 4, 27, 100 + plate * 4, 86, water);
            c.fill(100 + plate * 4, 27, 101 + plate * 4, 86, AssemblyPainter.mix(water, CommonColors.BLACK, 0.4f));
        }
        c.plate(99, 17, 42, c.say(ModuleWindowTexts.PLATES));
        if (moves) {
            // The heat goes to the plates, and the cooled water back; the building's come in cold and leave hot.
            marks(c, 62, 34, 39, hot, true);
            marks(c, 145, 32, 39, cold, false);
            marks(c, 145, 32, 65, hot, true);
        }
        c.fan(78, 66, 9, moves);
        c.plate(66, 80, 25, c.say(ModuleWindowTexts.PUMP));
        c.smallIn(c.say(read.word(4)), 56, 38, 92, c.faint());
    }

    /* The marks of what flows along a pipe, riding right or left, each into the place of the one before it. */
    private static void marks(final ModuleCanvas c, final int x, final int w, final int y, final int water,
                              final boolean right) {
        final int gone = (int) (c.ticks() % MARK_TICKS / MARK_TICKS * MARK_GAP);
        final int light = AssemblyPainter.mix(water, CommonColors.WHITE, 0.55f);
        for (int at = right ? gone : MARK_GAP - 1 - gone; at < w - 2; at += MARK_GAP) {
            c.fill(x + at, y, x + at + 2, y + 2, light);
        }
    }

    private static void coolingPart(final ModuleCanvas c, final int x, final String name, final String first,
                                    final int firstInk, final String second, final int secondInk) {
        c.panel(x, 30, 54, 44);
        c.small(c.cut(name, 48), x + 4, 34, JsTechTheme.dim());
        c.small(c.cut(first, 48), x + 4, 47, firstInk);
        c.small(c.cut(second, 48), x + 4, 60, secondInk);
    }
}
