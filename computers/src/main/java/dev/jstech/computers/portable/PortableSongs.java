/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.os.fs.RecordingFile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * The songs a portable keeps (computers/docs/design/wireless.md), copied onto it from a computer: each its file's name
 * and the recording it names, which the server keeps once however many devices and disks hold it, and which weighs on
 * the device's storage what the song weighs. Its music player plays them.
 */
public final class PortableSongs {

    private final List<Song> songs = new ArrayList<>();
    /* The song the player is on, -1 for none. */
    private int current = -1;

    /** The most songs a device keeps. */
    public static final int MOST_SONGS = 64;

    /**
     * One song on the device.
     *
     * @param fileName  the name of the file it was copied from
     * @param recording the recording file's content, which names the recording and says what it is
     */
    public record Song(String fileName, String recording) {

        /** What the song is, or null when its file no longer reads. */
        @Nullable
        public RecordingFile file() {
            return RecordingFile.read(recording);
        }
    }

    /** The songs, in the order they were copied. */
    public List<Song> songs() {
        return Collections.unmodifiableList(songs);
    }

    /** The song the player is on, -1 for none. */
    public int current() {
        return current >= songs.size() ? -1 : current;
    }

    /** Whether a song naming the same recording is already on the device. */
    public boolean holds(final RecordingFile file) {
        for (final Song song : songs) {
            final RecordingFile kept = song.file();
            if (kept != null && kept.media().equals(file.media())) {
                return true;
            }
        }
        return false;
    }

    /** How many bytes the songs take. */
    public long bytes() {
        long total = 0L;
        for (final Song song : songs) {
            final RecordingFile file = song.file();
            total += file == null ? 0L : file.bytes();
        }
        return total;
    }

    /** Adds a song; false when the device holds as many as it can or already has it. */
    boolean add(final String fileName, final RecordingFile file) {
        if (songs.size() >= MOST_SONGS || holds(file)) {
            return false;
        }
        songs.add(new Song(fileName, file.write()));
        return true;
    }

    /** Deletes the song at {@code index}; false when there is none. */
    boolean delete(final int index) {
        if (index < 0 || index >= songs.size()) {
            return false;
        }
        songs.remove(index);
        if (current == index) {
            current = -1;
        } else if (current > index) {
            current--;
        }
        return true;
    }

    /** The player is on the song at {@code index}, or none for -1; false when nothing changed. */
    boolean select(final int index) {
        final int to = index < 0 || index >= songs.size() ? -1 : index;
        if (to == current) {
            return false;
        }
        current = to;
        return true;
    }

    void save(final CompoundTag tag) {
        final ListTag list = new ListTag();
        for (final Song song : songs) {
            final CompoundTag row = new CompoundTag();
            row.putString("File", song.fileName());
            row.putString("Recording", song.recording());
            list.add(row);
        }
        tag.put("Songs", list);
        tag.putInt("Current", current);
    }

    void load(final CompoundTag tag) {
        songs.clear();
        for (final Tag one : tag.getList("Songs", Tag.TAG_COMPOUND)) {
            final CompoundTag row = (CompoundTag) one;
            if (songs.size() < MOST_SONGS) {
                songs.add(new Song(row.getString("File"), row.getString("Recording")));
            }
        }
        current = tag.contains("Current") ? tag.getInt("Current") : -1;
    }
}
