/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.os.install.DiskChoices;
import dev.jstech.computers.os.install.InstallPlan;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The disk step of Frames XP's Setup and Frames Server 2003's (computers/docs/design/operating-systems.md): the blue
 * text screen that lists the partitions in a box, the one chosen in a band of grey, and the two pages it turns to, one
 * to make a partition in the space chosen and one to ask before one is deleted. Each tells its keys in white.
 */
@TextHolder
final class XpTextPages {

    private static final TextKey ARROWS = TextKey.of("jsc.installer.xp.arrows",
            "Use the UP and DOWN ARROW keys to select an item in the list.");
    private static final TextKey SET_UP = TextKey.of("jsc.installer.xp.set_up",
            "To set up %s on the selected item, press %s.");
    private static final TextKey CREATE = TextKey.of("jsc.installer.xp.create",
            "To create a partition in the unpartitioned space, press %s.");
    private static final TextKey DELETE = TextKey.of("jsc.installer.xp.delete",
            "To delete the selected partition, press %s.");

    private static final TextKey ASKED_DELETE = TextKey.of("jsc.installer.xp.asked_delete",
            "You asked Setup to delete the partition");
    private static final TextKey DO_DELETE = TextKey.of("jsc.installer.xp.do_delete",
            "To delete this partition, press %s.");
    private static final TextKey NOT_DELETE = TextKey.of("jsc.installer.xp.not_delete",
            "To return to the previous screen without deleting the partition, press %s.");
    private static final TextKey CAUTION = TextKey.of("jsc.installer.xp.caution", "CAUTION:");
    private static final TextKey ALL_LOST = TextKey.of("jsc.installer.xp.all_lost",
            "All data on this partition will be lost.");
    private static final TextKey DELETE_KEYS = TextKey.of("jsc.installer.xp.delete_keys", "L=Delete   ESC=Cancel");

    private static final TextKey ASKED_CREATE = TextKey.of("jsc.installer.xp.asked_create",
            "You asked Setup to create a new partition");
    private static final TextKey DO_CREATE = TextKey.of("jsc.installer.xp.do_create",
            "To create the new partition, enter a size below and press %s.");
    private static final TextKey NOT_CREATE = TextKey.of("jsc.installer.xp.not_create",
            "To go back to the previous screen without creating the partition, press %s.");
    private static final TextKey LARGEST = TextKey.of("jsc.installer.xp.largest",
            "The largest size for the new partition is %s megabytes (MB).");
    private static final TextKey SIZE = TextKey.of("jsc.installer.xp.size", "Create partition of size (in MB):");
    private static final TextKey CREATE_KEYS = TextKey.of("jsc.installer.xp.create_keys",
            "ENTER=Create   ESC=Cancel");

    private static final String ENTER = "ENTER";
    private static final String ESC = "ESC";
    /* What stands for a key in a sentence until it is written, so it can be found and written in white. */
    private static final char KEY = '\u0001';
    /* The frame stands this far inside the glass, and its first line this far under the top. */
    private static final int INSET = 16;
    private static final int FRAME_TOP = 36;
    private static final int FRAME_FOOT = 54;
    private static final int BAR = 14;
    private static final int TOP = 27;
    private static final int OPTION_X = 24;
    private static final int STAR_X = 12;
    /* With more rows than this the page closes up, so the list still ends over the keys. */
    private static final int ROOMY = 7;
    private static final int FIELD_W = 58;
    private static final int CARET_MS = 500;

    private XpTextPages() {
    }

    /** The partitions and the unpartitioned space of every disk, each disk under its line. */
    static InstallerDiskPages.Drawn list(final GuiGraphics g, final IInstallerPen pen, final InstallerFrames.Frame f,
                                         final InstallerFlow flow, final int selection) {
        final InstallerFrames.Paint p = f.paint();
        final InstallerFrames.Paint band = InstallerFrames.boxedList(flow.style());
        final int step = pen.row();
        final int left = f.x() - INSET;
        blank(g, pen, f, flow, flow.style().hint(flow.page()));
        final List<DiskChoices.Pick> picks = DiskChoices.picks(flow);
        final long disks = picks.stream().mapToInt(DiskChoices.Pick::diskIndex).distinct().count();
        final boolean roomy = picks.size() + disks <= ROOMY;
        int ty = f.y() - FRAME_TOP + TOP;
        ty = InstallerDiskPages.paragraph(g, pen, of(flow.style().heading(flow.page(), flow.systemName())),
                left + STAR_X, ty, f.w(), p.text()) + (roomy ? step / 2 : 1);
        pen.say(g, of(ARROWS.text()), left + STAR_X, ty, p.text());
        ty += step + (roomy ? step / 2 : 2);
        final int between = step + (roomy ? 2 : 0);
        keyed(g, pen, SET_UP.with(flow.systemName(), KEY), ENTER, left + OPTION_X, ty, f.w(), p);
        ty += between;
        keyed(g, pen, CREATE.with(KEY), "C", left + OPTION_X, ty, f.w(), p);
        ty += between;
        keyed(g, pen, DELETE.with(KEY), "D", left + OPTION_X, ty, f.w(), p);
        ty += step + (roomy ? step / 2 : 3);

        final Map<Integer, String> letters = InstallerDiskPages.framesLetters(picks);
        final List<Integer> rowMap = new ArrayList<>();
        final int bx = left + 9;
        final int bw = f.w() + 2 * INSET - 18;
        final int top = ty + 4;
        ty = top;
        int lastDisk = -1;
        for (int i = 0; i < picks.size(); i++) {
            final DiskChoices.Pick pick = picks.get(i);
            if (pick.diskIndex() != lastDisk) {
                // A line between two disks, where there is room for one.
                if (lastDisk >= 0 && roomy) {
                    rowMap.add(-1);
                    ty += step;
                }
                lastDisk = pick.diskIndex();
                pen.say(g, of(InstallerScreenTexts.XP_DISK_LINE.with(pick.disk().sizeMb(), pick.diskIndex(),
                        InstallerDiskPages.schemeWord(pick.disk().scheme()))), bx + 6, ty, p.bright());
                rowMap.add(-1);
                ty += step;
            }
            final boolean here = i == selection;
            if (here) {
                g.fill(bx + 6, ty - 1, bx + bw - 6, ty + step - 1, InstallerFrames.listBox(flow.style()));
            }
            InstallerDiskPages.xpRow(g, pen, bx, bw, ty, pick, letters.getOrDefault(i, ""),
                    here ? band.select() : p.text());
            rowMap.add(i);
            ty += step;
        }
        outline(g, bx, top - 5, bw, ty - top + 7, p.text());
        final InstallPlan.Plan plan = flow.plan();
        final String note = plan.ok() ? of(InstallerScreenTexts.XP_LEAVES_OTHERS.with(flow.systemName(),
                InstallerDiskPages.whereXp(flow, picks, letters)))
                : of(InstallPlan.reason(plan.problem(), flow.systemName()));
        if (ty + step + 4 < f.y() + f.h()) {
            InstallerDiskPages.paragraph(g, pen, note, left + STAR_X, ty + 6, f.w(), plan.ok() ? p.dim()
                    : p.accent());
        }
        return new InstallerDiskPages.Drawn(top, rowMap, List.of());
    }

    /** The question before the partition chosen goes, on a page of its own. */
    static void delete(final GuiGraphics g, final IInstallerPen pen, final InstallerFrames.Frame f,
                       final InstallerFlow flow, final int selection) {
        final InstallerFrames.Paint p = f.paint();
        final int left = f.x() - INSET + STAR_X;
        int ty = about(g, pen, f, flow, selection, ASKED_DELETE, DELETE_KEYS);
        ty = option(g, pen, DO_DELETE.with(KEY), "L", left, ty, f, p);
        ty = option(g, pen, NOT_DELETE.with(KEY), ESC, left, ty, f, p) + pen.row();
        final String caution = of(CAUTION.text());
        pen.say(g, caution, left, ty, p.accent());
        pen.say(g, of(ALL_LOST.text()), left + pen.width(caution + " "), ty, p.bright());
    }

    /** The size of the partition to be made in the space chosen, on a page of its own. */
    static void create(final GuiGraphics g, final IInstallerPen pen, final InstallerFrames.Frame f,
                       final InstallerFlow flow, final int selection, final InstallerDiskPages.Sizing sizing) {
        final InstallerFrames.Paint p = f.paint();
        final int left = f.x() - INSET + STAR_X;
        int ty = about(g, pen, f, flow, selection, ASKED_CREATE, CREATE_KEYS);
        ty = option(g, pen, DO_CREATE.with(KEY), ENTER, left, ty, f, p);
        ty = option(g, pen, NOT_CREATE.with(KEY), ESC, left, ty, f, p) + pen.row() / 2;
        pen.say(g, of(LARGEST.with(sizing.mostMb())), left, ty, p.text());
        ty += pen.row() * 2;
        final String asks = of(SIZE.text());
        pen.say(g, asks, left, ty, p.bright());
        final int fx = left + pen.width(asks + " ");
        g.fill(fx, ty - 1, fx + FIELD_W, ty + pen.row() - 1, InstallerFrames.listBox(flow.style()));
        final boolean caret = System.currentTimeMillis() / CARET_MS % 2 == 0;
        pen.say(g, sizing.typed() + (caret ? "_" : ""), fx + 2, ty, InstallerFrames.boxedList(flow.style()).select());
    }

    /* The head both questions share: what was asked for, the row it was asked of and the disk that is on. */
    private static int about(final GuiGraphics g, final IInstallerPen pen, final InstallerFrames.Frame f,
                             final InstallerFlow flow, final int selection, final TextKey asked,
                             final TextKey keys) {
        final InstallerFrames.Paint p = f.paint();
        final int step = pen.row();
        final int left = f.x() - INSET;
        blank(g, pen, f, flow, keys.text());
        int ty = f.y() - FRAME_TOP + TOP + step;
        pen.say(g, of(asked.text()), left + STAR_X, ty, p.text());
        ty += step * 2;
        final List<DiskChoices.Pick> picks = DiskChoices.picks(flow);
        if (selection >= 0 && selection < picks.size()) {
            final DiskChoices.Pick pick = picks.get(selection);
            InstallerDiskPages.xpRow(g, pen, left + 9, f.w() + 2 * INSET - 18, ty, pick,
                    InstallerDiskPages.framesLetters(picks).getOrDefault(selection, ""), p.bright());
            ty += step * 2;
            pen.say(g, of(InstallerScreenTexts.XP_ON_DISK.with(pick.disk().sizeMb(), pick.diskIndex(),
                    InstallerDiskPages.schemeWord(pick.disk().scheme()))), left + STAR_X, ty, p.text());
        }
        return ty + step * 2 + step / 2;
    }

    /* One of a question's answers after its star; answers where the next goes. */
    private static int option(final GuiGraphics g, final IInstallerPen pen, final Text words, final String key,
                              final int x, final int y, final InstallerFrames.Frame f, final InstallerFrames.Paint p) {
        pen.say(g, "*", x, y, p.bright());
        return keyed(g, pen, words, key, x + STAR_X, y, f.w() - STAR_X, p) + pen.row() / 2;
    }

    /* The ground under the title again, over what the frame wrote there, and the keys of this page along its foot. */
    private static void blank(final GuiGraphics g, final IInstallerPen pen, final InstallerFrames.Frame f,
                              final InstallerFlow flow, final Text keys) {
        final int left = f.x() - INSET;
        final int right = f.x() + f.w() + INSET;
        final int foot = f.y() - FRAME_TOP + f.h() + FRAME_FOOT;
        final InstallerFrames.Paint band = InstallerFrames.boxedList(flow.style());
        g.fill(left, f.y() - FRAME_TOP + TOP - 6, right, foot, band.select());
        g.fill(left, foot - BAR, right, foot, InstallerFrames.listBox(flow.style()));
        pen.say(g, of(keys), left + STAR_X, foot - BAR + 3, band.text());
    }

    /* A sentence with a key in it, the key in white, over as many lines as it needs; answers the line after it. */
    private static int keyed(final GuiGraphics g, final IInstallerPen pen, final Text words, final String key,
                             final int x, final int y, final int room, final InstallerFrames.Paint p) {
        int at = x;
        int ty = y;
        final int gap = pen.width(" ");
        for (final String word : of(words).split(" ")) {
            final int found = word.indexOf(KEY);
            final String before = found < 0 ? word : word.substring(0, found);
            final String after = found < 0 ? "" : word.substring(found + 1);
            final int wide = pen.width(before + (found < 0 ? "" : key) + after);
            if (at > x && at + wide > x + room) {
                at = x;
                ty += pen.row();
            }
            pen.say(g, before, at, ty, p.text());
            if (found >= 0) {
                final int white = at + pen.width(before);
                pen.say(g, key, white, ty, p.bright());
                pen.say(g, after, white + pen.width(key), ty, p.text());
            }
            at += wide + gap;
        }
        return ty + pen.row();
    }

    private static void outline(final GuiGraphics g, final int x, final int y, final int w, final int h,
                                final int colour) {
        g.fill(x, y, x + w, y + 1, colour);
        g.fill(x, y + h - 1, x + w, y + h, colour);
        g.fill(x, y, x + 1, y + h, colour);
        g.fill(x + w - 1, y, x + w, y + h, colour);
    }

    private static String of(final Text words) {
        return GameText.resolve(words);
    }
}
