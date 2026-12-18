/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable's notes app keeps on the device (computers/docs/design/wireless.md): its notes, each with its title,
 * its text and the day it was last changed; the device's clipboard, what was last copied on it and when; and the note
 * open now, which a qPhone hands to a quinceOS computer by Continuity.
 */
public final class PortableNotebook {

    private final List<Note> notes = new ArrayList<>();
    private int nextNote = 1;
    private String clipboard = "";
    private long clipboardAt;
    /* The note open on the device, -1 for none, and the game time it was opened. */
    private int open = -1;
    private long openAt;

    /** The most notes a device keeps. */
    public static final int MOST_NOTES = 32;
    /** The longest a note's title runs. */
    public static final int MOST_TITLE = 48;
    /** The longest a note's text runs. */
    public static final int MOST_TEXT = 2_000;
    /** The longest the clipboard holds. */
    public static final int MOST_CLIPBOARD = 512;

    /**
     * One note.
     *
     * @param number the number it is known by on its device
     * @param title  its title, its first line
     * @param text   what is written under it
     * @param day    the day it was last changed
     */
    public record Note(int number, String title, String text, long day) {

        public Note {
            title = clip(title, MOST_TITLE);
            text = clip(text, MOST_TEXT);
        }
    }

    /** The notes, the newest changed first. */
    public List<Note> notes() {
        return Collections.unmodifiableList(notes);
    }

    /** The note numbered {@code number}, or null when none is. */
    @Nullable
    public Note note(final int number) {
        for (final Note note : notes) {
            if (note.number() == number) {
                return note;
            }
        }
        return null;
    }

    /** What was last copied on the device, empty for nothing. */
    public String clipboard() {
        return clipboard;
    }

    /** The game time it was copied. */
    public long clipboardAt() {
        return clipboardAt;
    }

    /** The note open on the device, or null when none is. */
    @Nullable
    public Note open() {
        return open < 0 ? null : note(open);
    }

    /** The game time the open note was opened. */
    public long openAt() {
        return openAt;
    }

    /**
     * Writes the note numbered {@code number}, or a new one for -1, its title and text as given, changed on
     * {@code day}; the number it is kept under, or -1 when the device holds as many notes as it can.
     */
    int save(final int number, final String title, final String text, final long day) {
        final Note was = note(number);
        if (was == null && notes.size() >= MOST_NOTES) {
            return -1;
        }
        final int kept = was == null ? nextNote++ : number;
        if (was != null) {
            notes.remove(was);
        }
        notes.addFirst(new Note(kept, title.isBlank() ? firstLine(text) : title, text, day));
        return kept;
    }

    /** Deletes the note numbered {@code number}; false when there is none. */
    boolean delete(final int number) {
        final Note was = note(number);
        if (was == null) {
            return false;
        }
        notes.remove(was);
        if (open == number) {
            open = -1;
        }
        return true;
    }

    /** The note numbered {@code number} is open now, or none for -1; false when nothing changed. */
    boolean open(final int number, final long now) {
        final int to = number < 0 || note(number) == null ? -1 : number;
        if (to == open && (to < 0 || now == openAt)) {
            return false;
        }
        open = to;
        openAt = now;
        return true;
    }

    /** Copies {@code text} to the device's clipboard at {@code now}; false for nothing to copy. */
    boolean copy(final String text, final long now) {
        if (text.isEmpty()) {
            return false;
        }
        clipboard = clip(text, MOST_CLIPBOARD);
        clipboardAt = now;
        return true;
    }

    void save(final CompoundTag tag) {
        final ListTag list = new ListTag();
        for (final Note note : notes) {
            final CompoundTag row = new CompoundTag();
            row.putInt("Number", note.number());
            row.putString("Title", note.title());
            row.putString("Text", note.text());
            row.putLong("Day", note.day());
            list.add(row);
        }
        tag.put("Notes", list);
        tag.putInt("NextNote", nextNote);
        if (!clipboard.isEmpty()) {
            tag.putString("Clipboard", clipboard);
            tag.putLong("ClipboardAt", clipboardAt);
        }
        tag.putInt("Open", open);
        tag.putLong("OpenAt", openAt);
    }

    void load(final CompoundTag tag) {
        notes.clear();
        for (final Tag one : tag.getList("Notes", Tag.TAG_COMPOUND)) {
            final CompoundTag row = (CompoundTag) one;
            if (notes.size() < MOST_NOTES) {
                notes.add(new Note(row.getInt("Number"), row.getString("Title"), row.getString("Text"),
                        row.getLong("Day")));
            }
        }
        nextNote = Math.max(1, tag.getInt("NextNote"));
        for (final Note note : notes) {
            nextNote = Math.max(nextNote, note.number() + 1);
        }
        clipboard = clip(tag.getString("Clipboard"), MOST_CLIPBOARD);
        clipboardAt = tag.getLong("ClipboardAt");
        open = tag.contains("Open") ? tag.getInt("Open") : -1;
        openAt = tag.getLong("OpenAt");
    }

    /* The first line of a text, as a note untitled is named by it. */
    private static String firstLine(final String text) {
        final String trimmed = text.strip();
        final int end = trimmed.indexOf('\n');
        return end < 0 ? trimmed : trimmed.substring(0, end);
    }

    private static String clip(@Nullable final String value, final int most) {
        if (value == null) {
            return "";
        }
        return value.length() <= most ? value : value.substring(0, most);
    }
}
