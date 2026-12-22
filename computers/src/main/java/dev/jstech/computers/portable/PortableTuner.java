/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.program.SongRefs;
import dev.jstech.computers.program.SoundfoundryState;
import dev.jstech.computers.program.SoundfoundryStorage;
import dev.jstech.core.audio.media.MediaId;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Soundfoundry on a portable (computers/docs/design/sound.md), as the device keeps it: what is queued and how it
 * plays, the server picked, the songs its player likes, and the computer its music comes out of, if any. A song is
 * named as a computer's Soundfoundry names it, or, for one kept on the device, by the recording it is.
 */
public final class PortableTuner {

    private final SoundfoundryState queue = new SoundfoundryState();
    private final Set<String> liked = new LinkedHashSet<>();
    private String output = "";

    /** What a song kept on the device is named with, before its recording's name. */
    public static final String KEPT = "phone://";
    /** The most songs a player likes on one device. */
    public static final int MOST_LIKED = 256;

    /** The song kept on the device that {@code media} is. */
    public static String kept(final MediaId media) {
        return KEPT + media.fileName();
    }

    /** Whether {@code ref} plays through a Soundfoundry Server, unless the device keeps the same recording. */
    static boolean streamed(final String ref) {
        return SongRefs.streamed(ref);
    }

    /** What is queued, how it plays and the server picked. */
    public SoundfoundryState queue() {
        return queue;
    }

    /** The songs its player likes, the first liked first. */
    public Set<String> liked() {
        return Collections.unmodifiableSet(liked);
    }

    /** The computer its music comes out of, by its node, or empty for the device's own speaker. */
    public String output() {
        return output;
    }

    void output(final String node) {
        output = node;
    }

    /** Likes {@code ref}, or no longer; false when it likes as many as it can. */
    boolean like(final String ref) {
        if (liked.remove(ref)) {
            return true;
        }
        return liked.size() < MOST_LIKED && liked.add(ref);
    }

    CompoundTag write() {
        final CompoundTag tag = new CompoundTag();
        SoundfoundryStorage.save(queue, tag);
        final ListTag refs = new ListTag();
        liked.forEach(ref -> refs.add(StringTag.valueOf(ref)));
        tag.put("Liked", refs);
        tag.putString("Output", output);
        return tag;
    }

    void read(final CompoundTag tag) {
        SoundfoundryStorage.load(queue, tag);
        liked.clear();
        for (final Tag ref : tag.getList("Liked", Tag.TAG_STRING)) {
            if (liked.size() < MOST_LIKED) {
                liked.add(ref.getAsString());
            }
        }
        output = tag.getString("Output");
    }
}
