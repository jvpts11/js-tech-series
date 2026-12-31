/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.install.DiskSpot;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.install.MountPicks;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The window of Mint's "Something else" that makes a partition in free space, or changes one: how large and at which
 * end, what it is used as, whether it is formatted, and which folder of the system goes on it.
 */
final class MintPartitionForm {

    private final MintPartitionPage page;
    private final MountPicks.Place place;
    private final DiskSpot spot;
    private final boolean creating;
    private final StringBuilder size = new StringBuilder();
    private int use;
    private boolean atEnd;
    private boolean format;
    /* The folder that goes on it, or null for none. */
    @Nullable
    private String folder;
    /* The list that is open, and whether it is the one of the folders. */
    @Nullable
    private DropList open;
    private boolean folders;

    /* What a partition can be used as, by the file system it is given: the last is the EFI system partition. */
    private static final List<Use> USES = List.of(new Use(FileSystemType.EXT4, false, MintPartitionTexts.USE_EXT4),
            new Use(FileSystemType.BTRFS, false, MintPartitionTexts.USE_BTRFS),
            new Use(FileSystemType.XFS, false, MintPartitionTexts.USE_XFS),
            new Use(FileSystemType.FAT32, false, MintPartitionTexts.USE_FAT32),
            new Use(FileSystemType.SWAP, false, MintPartitionTexts.USE_SWAP),
            new Use(FileSystemType.FAT32, true, MintPartitionTexts.USE_EFI));
    /* What each folder is for, said beside it in the list. */
    private static final Map<String, TextKey> FOR = Map.of(MountPicks.ROOT, MintPartitionTexts.THE_SYSTEM,
            "home", MintPartitionTexts.YOUR_FILES, "boot", MintPartitionTexts.WHAT_STARTS_IT,
            "var", MintPartitionTexts.LOGS, "srv", MintPartitionTexts.SERVED);
    private static final String[] ROUND = {".XXXXX.", "X.....X", "X.....X", "X.....X", "X.....X", "X.....X",
        ".XXXXX."};
    private static final String NOWHERE = "-";
    private static final int WIDE = 280;
    private static final int TALL = 196;
    private static final int LABELS = 12;
    private static final int FIELDS = 88;
    private static final int FIELD_W = WIDE - 100;
    private static final int SIZE_W = 64;
    private static final int NOTES = 44;
    private static final int MOST_DIGITS = 9;
    private static final int CARET_TICKS = 10;
    private static final float WORD = 3.4F;

    MintPartitionForm(final MintPartitionPage page, final MountPicks.Place place, final DiskSpot spot) {
        this.page = page;
        this.place = place;
        this.spot = spot;
        this.creating = spot.isFree();
        this.size.append(spot.sizeMb());
        // The first partition made is taken to be the system's, which nothing is installed without.
        this.folder = this.creating && page.picks().of(MountPicks.ROOT) == null ? MountPicks.ROOT
                : page.picks().on(place);
        this.format = this.creating || MountPicks.ROOT.equals(this.folder) && page.rootIsFormatted();
        for (int i = 0; i < USES.size(); i++) {
            final Use each = USES.get(i);
            if (each.fs().serializedName().equals(spot.fs()) && each.efi() == (spot.role() == PartitionRole.EFI)) {
                this.use = i;
            }
        }
    }

    /** What a partition is used as: its file system, whether it is the EFI system partition, and its words. */
    private record Use(FileSystemType fs, boolean efi, TextKey words) {
    }

    void draw(final ShellPen pen, final MintPartitionPage.Colours c, final int x, final int y, final int blink) {
        LiveWindow.draw(pen.graphics(), pen.font(), x, y, WIDE, TALL, word(this.creating ? MintPartitionTexts.CREATE
                : MintPartitionTexts.EDIT), true);
        pen.hit("form.close", LiveWindow.closeX(x, WIDE), y + 2, LiveWindow.closeSide(), LiveWindow.closeSide(),
                this.page::closeForm);
        final int top = y + LiveWindow.BAR;
        pen.rect(x, top, WIDE, TALL - LiveWindow.BAR, c.window());
        final float lx = x + LABELS;
        final float fx = x + FIELDS;
        this.sized(pen, c, lx, fx, top, blink);
        pen.text(word(MintPartitionTexts.USE_AS), lx, top + 51, c.ink(), MintPartitionPage.SMALL);
        final boolean uses = this.open != null && !this.folders;
        MintPartitionPage.field(pen, c, fx, top + 48, FIELD_W, word(USES.get(this.use).words()), uses);
        pen.glyph(UnixMarks.DOWN, fx + FIELD_W - 11, top + 53, c.dim());
        pen.hit("form.use", fx, top + 48, FIELD_W, MintPartitionPage.BUTTON_H,
                () -> this.toggle(false, fx, top + 62));
        final boolean mountable = this.mountable();
        pen.text(word(MintPartitionTexts.MOUNT), lx, top + 70, mountable ? c.ink() : c.off(), MintPartitionPage.SMALL);
        final boolean picking = this.open != null && this.folders;
        MintPartitionPage.field(pen, c, fx, top + 67, FIELD_W, !mountable ? NOWHERE
                : this.folder != null ? MountPicks.shown(this.folder) : picking ? "" : NOWHERE, picking);
        pen.glyph(UnixMarks.DOWN, fx + FIELD_W - 11, top + 72, mountable ? c.dim() : c.off());
        if (mountable) {
            pen.hit("form.mount", fx, top + 67, FIELD_W, MintPartitionPage.BUTTON_H,
                    () -> this.toggle(true, fx, top + 81));
        }
        final float by = y + TALL - 18;
        final float ok = MintPartitionPage.buttonTo(pen, c, "form.ok", x + WIDE - 11, by, word(MintPartitionTexts.OK),
                true, this::ok);
        MintPartitionPage.buttonTo(pen, c, "form.cancel", ok - 3, by, word(MintPartitionTexts.CANCEL), false,
                this.page::closeForm);
        if (this.open != null) {
            this.open.draw(pen, c);
        }
    }

    /** The partition or free space what {@link #written} wrote is about. */
    static MountPicks.Place placeOf(final List<String> written) {
        return new MountPicks.Place(Integer.parseInt(written.get(0)), Long.parseLong(written.get(1)));
    }

    boolean isAt(final MountPicks.Place other) {
        return this.place.equals(other);
    }

    /** What is chosen and typed in it, for another screen of the same installer; {@link #read} reads it. */
    List<String> written() {
        return List.of(Integer.toString(this.place.slot()), Long.toString(this.place.startMb()),
                Integer.toString(this.use), Boolean.toString(this.atEnd), Boolean.toString(this.format),
                this.size.toString(), this.folder == null ? NOWHERE : this.folder);
    }

    void read(final List<String> written) {
        this.use = Math.clamp(Integer.parseInt(written.get(2)), 0, USES.size() - 1);
        this.atEnd = Boolean.parseBoolean(written.get(3));
        this.format = Boolean.parseBoolean(written.get(4));
        this.size.setLength(0);
        this.size.append(written.get(5));
        this.folder = NOWHERE.equals(written.get(6)) ? null : written.get(6);
    }

    void key(final int key) {
        final boolean enters = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (this.open != null) {
            if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) {
                this.open.step(key == GLFW.GLFW_KEY_DOWN ? 1 : -1);
            } else if (enters && !this.open.enter()) {
                this.open = null;
            }
            return;
        }
        if (enters) {
            this.ok();
        } else if (key == GLFW.GLFW_KEY_BACKSPACE && this.creating && !this.size.isEmpty()) {
            this.size.setLength(this.size.length() - 1);
        }
    }

    /** Puts an open list away; false when none is open, and the form itself is what Escape leaves. */
    boolean escape() {
        final boolean was = this.open != null;
        this.open = null;
        return was;
    }

    boolean typed(final char letter) {
        if (this.creating && this.open == null && Character.isDigit(letter) && this.size.length() < MOST_DIGITS) {
            this.size.append(letter);
        }
        return true;
    }

    /* How large, and at which end of the free space; a partition that is there says how large it is. */
    private void sized(final ShellPen pen, final MintPartitionPage.Colours c, final float lx, final float fx,
                       final int top, final int blink) {
        final float small = MintPartitionPage.SMALL;
        pen.text(word(MintPartitionTexts.SIZE), lx, top + 13, c.ink(), small);
        if (!this.creating) {
            final float wide = pen.text(grouped(this.spot.sizeMb()), fx, top + 13, c.ink(), small);
            pen.text(word(MintPartitionTexts.MB), fx + wide + 4, top + 13, c.dim(), small);
            MintPartitionPage.box(pen, c, fx, top + 32, this.format);
            final float words = pen.text(word(MintPartitionTexts.FORMAT_IT), fx + 11, top + 32, c.ink(), small);
            pen.hit("form.format", fx, top + 30, words + 12, 11, () -> this.format = !this.format);
            return;
        }
        MintPartitionPage.field(pen, c, fx, top + 10, SIZE_W, "", false);
        final float wide = pen.text(this.size.isEmpty() ? "" : grouped(this.wanted()), fx + 4, top + 10 + WORD, c.ink(),
                small);
        if (this.open == null && blink / CARET_TICKS % 2 == 0) {
            pen.rect(fx + 4.5F + wide, top + 13, ShellPen.THIN, 7, c.ink());
        }
        pen.text(ShellPen.say(MintPartitionTexts.MB_OF.with(grouped(this.spot.sizeMb()))), fx + SIZE_W + 6, top + 13,
                c.dim(), small);
        pen.text(word(MintPartitionTexts.PUT_IT), lx, top + 32, c.ink(), small);
        final float next = this.end(pen, c, "form.start", fx, top + 32, false, MintPartitionTexts.AT_START);
        this.end(pen, c, "form.end", Math.max(next, fx + 72), top + 32, true, MintPartitionTexts.AT_END);
    }

    /* One end of the free space to put it at; answers where what follows it may begin. */
    private float end(final ShellPen pen, final MintPartitionPage.Colours c, final String id, final float x,
                      final float y, final boolean last, final TextKey words) {
        final boolean on = this.atEnd == last;
        pen.glyph(ROUND, x, y, on ? c.accent() : c.box());
        if (on) {
            pen.rect(x + 2, y + 2, 3, 3, c.accent());
        }
        final float wide = pen.text(word(words), x + 11, y, c.ink(), MintPartitionPage.SMALL);
        pen.hit(id, x, y - 2, wide + 12, 11, () -> this.atEnd = last);
        return x + wide + 19;
    }

    /* Opens a list under its field, or puts it away when it is the one that is open. */
    private void toggle(final boolean ofFolders, final float x, final float y) {
        if (this.open != null && this.folders == ofFolders) {
            this.open = null;
            return;
        }
        this.folders = ofFolders;
        this.open = ofFolders ? this.folderList(x, y) : this.useList(x, y);
    }

    private DropList useList(final float x, final float y) {
        final List<DropList.Choice> choices = new ArrayList<>();
        for (int i = 0; i < USES.size(); i++) {
            final int nth = i;
            choices.add(new DropList.Choice(word(USES.get(i).words()), "", true, () -> {
                this.use = nth;
                // Another file system is only had by formatting it.
                this.format |= !USES.get(nth).fs().serializedName().equals(this.spot.fs());
                this.open = null;
            }));
        }
        return new DropList(x, y, FIELD_W, NOTES, choices, this.use);
    }

    /* The folders and what each is for: one that is on another partition says on which, and cannot be picked. */
    private DropList folderList(final float x, final float y) {
        final List<DropList.Choice> choices = new ArrayList<>();
        int lit = MountPicks.ALL.size();
        for (int i = 0; i < MountPicks.ALL.size(); i++) {
            final String each = MountPicks.ALL.get(i);
            final MountPicks.Offer offer = this.page.picks().offer(each, this.place);
            final MountPicks.Place now = this.page.picks().of(each);
            final String note = switch (offer) {
                case OPEN -> word(FOR.get(each));
                case TAKEN -> ShellPen.say(MintPartitionTexts.TAKEN.with(now == null ? "" : this.page.shortName(now)));
                case ELSEWHERE -> word(MintPartitionTexts.ELSEWHERE);
            };
            choices.add(new DropList.Choice(MountPicks.shown(each), note, offer == MountPicks.Offer.OPEN, () -> {
                this.folder = each;
                this.open = null;
            }));
            lit = each.equals(this.folder) ? i : lit;
        }
        choices.add(new DropList.Choice(NOWHERE, word(MintPartitionTexts.FOR_LATER), true, () -> {
            this.folder = null;
            this.open = null;
        }));
        return new DropList(x, y, FIELD_W, NOTES, choices, lit);
    }

    /* OK: the partition made or changed on the disk, and its folder kept for Install Now. */
    private void ok() {
        final Use chosen = USES.get(this.use);
        final String fs = chosen.fs().serializedName();
        final String marked = fs + (chosen.efi() ? Installers.EFI_MARK : "");
        final String on = this.mountable() ? this.folder : null;
        MountPicks.Place at = this.place;
        if (this.creating) {
            final long want = Math.max(1L, Math.min(this.spot.sizeMb(), this.wanted()));
            at = new MountPicks.Place(this.place.slot(),
                    this.atEnd ? this.spot.startMb() + this.spot.sizeMb() - want : this.spot.startMb());
            this.page.make(at, want, marked);
        } else if (this.format && !MountPicks.ROOT.equals(on)) {
            // The system's own is formatted as the install starts, so nothing of it is lost by looking.
            this.page.format(at, this.spot.number(), marked);
        }
        this.page.mount(at, on, fs, this.format);
        this.page.closeForm();
    }

    private long wanted() {
        return this.size.isEmpty() ? this.spot.sizeMb() : Long.parseLong(this.size.toString());
    }

    /* Only a file system of Linux's own holds one of its folders: not swap, and not one a Frames reads. */
    private boolean mountable() {
        final Use chosen = USES.get(this.use);
        return !chosen.efi() && chosen.fs() != FileSystemType.SWAP && chosen.fs() != FileSystemType.FAT32;
    }

    private static String word(final TextKey key) {
        return ShellPen.say(key);
    }

    private static String grouped(final long mb) {
        return String.format(Locale.ROOT, "%,d", mb);
    }
}
