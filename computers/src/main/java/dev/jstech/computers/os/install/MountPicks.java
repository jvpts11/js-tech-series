/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Where a player who lays the disk out by hand has said each folder of the system goes, before anything is installed:
 * the system itself at {@link #ROOT}, and any of {@link InstallerFlow#OWN_FOLDERS} on a partition of its own. All of
 * them are on one disk, the one the system starts from.
 */
public final class MountPicks {

    private final Map<String, Place> picks = new LinkedHashMap<>();

    /** The system's own name in the list: the partition everything not put elsewhere is on. */
    public static final String ROOT = "";
    /** Every place there is to pick, in the order they are offered. */
    public static final List<String> ALL = all();

    /** Whether a folder may be put on a partition. */
    public enum Offer {
        /** It may. */
        OPEN,
        /** It is on another partition already. */
        TAKEN,
        /** The others are on another disk. */
        ELSEWHERE
    }

    /** A partition, by the slot of its disk and where it starts on it, in megabytes. */
    public record Place(int slot, long startMb) {
    }

    /** What a person calls it: {@code /} for the system, {@code /home} for a folder. */
    public static String shown(final String folder) {
        return "/" + folder;
    }

    /** Puts the folder on that partition, off whatever it was on; the partition keeps no other. */
    public void put(final String folder, final Place place) {
        this.leave(place);
        this.picks.put(folder, place);
    }

    /** Has nothing be on that partition. */
    public void leave(final Place place) {
        this.picks.values().removeIf(place::equals);
    }

    /** Has nothing be on that disk. */
    public void leaveDisk(final int slot) {
        this.picks.values().removeIf(place -> place.slot() == slot);
    }

    public void clear() {
        this.picks.clear();
    }

    /** All of it written down, a partition a line, for another screen of the same installer; {@link #read} reads it. */
    public List<String> written() {
        final List<String> out = new ArrayList<>();
        this.picks.forEach((folder, place) -> out.add(place.slot() + " " + place.startMb() + " " + folder));
        return out;
    }

    /** Puts everything where {@code written} says, off wherever it was; a line {@link #written} never wrote is none. */
    public void read(final List<String> written) {
        this.picks.clear();
        for (final String line : written) {
            final String[] parts = line.split(" ", 3);
            if (parts.length == 3) {
                this.picks.put(parts[2], new Place(Integer.parseInt(parts[0]), Long.parseLong(parts[1])));
            }
        }
    }

    /** The folder on that partition, or null when none is. */
    @Nullable
    public String on(final Place place) {
        for (final Map.Entry<String, Place> pick : this.picks.entrySet()) {
            if (pick.getValue().equals(place)) {
                return pick.getKey();
            }
        }
        return null;
    }

    /** Where that folder is, or null when it is on no partition of its own. */
    @Nullable
    public Place of(final String folder) {
        return this.picks.get(folder);
    }

    /** Whether that folder may be put on that partition. */
    public Offer offer(final String folder, final Place place) {
        final Place now = this.picks.get(folder);
        if (now != null && !now.equals(place)) {
            return Offer.TAKEN;
        }
        for (final Place other : this.picks.values()) {
            if (other.slot() != place.slot() && !other.equals(place)) {
                return Offer.ELSEWHERE;
            }
        }
        return Offer.OPEN;
    }

    /** The folders on partitions of their own, each with where it starts; the system itself is not among them. */
    public Map<String, Long> folders() {
        final Map<String, Long> out = new LinkedHashMap<>();
        this.picks.forEach((folder, place) -> {
            if (!folder.equals(ROOT)) {
                out.put(folder, place.startMb());
            }
        });
        return out;
    }

    private static List<String> all() {
        final List<String> out = new ArrayList<>(List.of(ROOT));
        out.addAll(InstallerFlow.OWN_FOLDERS);
        return List.copyOf(out);
    }
}
