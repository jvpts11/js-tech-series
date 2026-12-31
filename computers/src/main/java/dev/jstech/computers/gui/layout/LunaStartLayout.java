/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import java.util.ArrayList;
import java.util.List;

/**
 * Where everything of Frames XP's Start menu stands: the player's band across its head, the programs down its white
 * column, the internet and the mail first, then the ones they start the most, then All Programs; the system's places
 * down the blue one, in three groups; and Log Off and Turn Off Computer across its foot.
 *
 * <p>It opens at the size it is drawn for, and on a desktop too low for that it closes its places up and lists fewer
 * of the most used programs, so it never runs off the top.
 *
 * @param y      its top edge, on a desktop whose taskbar starts at {@code bottom}
 * @param bottom its foot, flush with the taskbar
 * @param pitch  the height of one of the places
 * @param used   how many of the most used programs it lists
 */
public record LunaStartLayout(int y, int bottom, int pitch, int used) {

    public static final int W = 244;
    public static final int HEAD_H = 39;
    /** The orange line under the head. */
    public static final int LINE_H = 1;
    public static final int FOOT_H = 25;
    /** The width of the white column. */
    public static final int LEFT_W = 127;
    public static final int PINNED_H = 21;
    public static final int USED_H = 19;
    public static final int ALL_H = 21;
    /** The gap the rule under the pinned two stands in. */
    public static final int RULE_H = 5;
    /** The gap a rule between two groups of places stands in. */
    public static final int PLACE_RULE_H = 5;
    /** The most of the used programs it lists. */
    public static final int MOST_USED = 6;
    private static final int BODY = 219;
    private static final int PITCH = 15;
    private static final int LEAST_PITCH = 11;
    private static final int PAD = 5;

    /**
     * The menu over a taskbar whose top is {@code taskbar}, with that many places in groups with {@code rules} rules
     * between them and that many pinned programs.
     */
    public static LunaStartLayout over(final int taskbar, final int places, final int rules, final int pinned) {
        final int body = Math.min(BODY, taskbar - HEAD_H - LINE_H - FOOT_H);
        final int pitch = Math.max(LEAST_PITCH, Math.min(PITCH,
                (body - 2 * PAD - rules * PLACE_RULE_H) / Math.max(1, places)));
        final int used = Math.max(0, Math.min(MOST_USED,
                (body - PAD - pinned * PINNED_H - RULE_H - ALL_H) / USED_H));
        return new LunaStartLayout(taskbar - HEAD_H - LINE_H - FOOT_H - body, taskbar, pitch, used);
    }

    public int height() {
        return this.bottom - this.y;
    }

    /** The top of the two columns, under the orange line. */
    public int body() {
        return this.y + HEAD_H + LINE_H;
    }

    /** The top of the band across the foot. */
    public int foot() {
        return this.bottom - FOOT_H;
    }

    /** The top of pinned program {@code i}. */
    public int pinned(final int i) {
        return this.body() + PAD + i * PINNED_H;
    }

    /** The rule under the pinned programs, when there are {@code pinned} of them. */
    public int rule(final int pinned) {
        return this.pinned(pinned) + RULE_H / 2;
    }

    /** The top of used program {@code i}, under {@code pinned} pinned ones. */
    public int used(final int pinned, final int i) {
        return this.pinned(pinned) + RULE_H + i * USED_H;
    }

    /** The top of the All Programs row. */
    public int all() {
        return this.foot() - ALL_H;
    }

    /** The top of each of the places, given how many each group of them has. */
    public List<Integer> places(final List<Integer> groups) {
        final List<Integer> out = new ArrayList<>();
        int at = this.body() + PAD;
        for (final int group : groups) {
            for (int i = 0; i < group; i++) {
                out.add(at);
                at += this.pitch;
            }
            at += PLACE_RULE_H;
        }
        return out;
    }

    /** The tops of the rules between the groups of places. */
    public List<Integer> placeRules(final List<Integer> groups) {
        final List<Integer> out = new ArrayList<>();
        int at = this.body() + PAD;
        for (int i = 0; i < groups.size() - 1; i++) {
            at += groups.get(i) * this.pitch;
            out.add(at + PLACE_RULE_H / 2);
            at += PLACE_RULE_H;
        }
        return out;
    }
}
