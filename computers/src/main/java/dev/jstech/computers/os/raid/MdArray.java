/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.raid;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A Linux software RAID 1 array, md (computers/docs/design/storage.md): two disks holding the same copy, told by the
 * bays they sit in and by the array's own id, which each of them carries: another disk in the same bay is no member.
 * While both are in the array is clean; with one gone it is degraded and runs on the other; a disk added in its place
 * rebuilds the copy at the disks' speed, and the array is clean again when it is done.
 *
 * <p>Pure: a settings line holds it.
 *
 * @param name        its device name, {@code md0}
 * @param members     the bays of its disks
 * @param sizeMb      what it holds: its smallest disk
 * @param rebuilding  the bay whose copy is being rebuilt, or -1
 * @param rebuildFrom the tick the rebuild started
 * @param createdAt   the tick it was made
 * @param id          what its disks carry to be known by; empty for one kept from before they carried anything
 */
public record MdArray(String name, List<Integer> members, long sizeMb, int rebuilding, long rebuildFrom,
                      long createdAt, String id) {

    /** How fast a copy is rebuilt, in megabytes a second. */
    public static final int REBUILD_MB_S = 210;

    private static final char FIELD = '\u001F';
    /* The fields of a line, and of one written before an array had an id. */
    private static final int FIELDS = 7;
    private static final int FIELDS_BEFORE = 6;

    public MdArray {
        members = List.copyOf(members);
        id = id == null ? "" : id;
    }

    /** One whose disks carry nothing yet. */
    public MdArray(final String name, final List<Integer> members, final long sizeMb, final int rebuilding,
                   final long rebuildFrom, final long createdAt) {
        this(name, members, sizeMb, rebuilding, rebuildFrom, createdAt, "");
    }

    /** How the array stands. */
    public enum State {
        CLEAN("clean"), DEGRADED("degraded"), REBUILDING("rebuilding"), FAILED("failed");

        private final String id;

        State(final String id) {
            this.id = id;
        }

        /** The word it travels and is read by. */
        public String id() {
            return id;
        }
    }

    /** How it stands at {@code now}, {@code present} the bays that hold a disk of the array. */
    public State state(final Set<Integer> present, final long now) {
        int in = 0;
        for (final int bay : members) {
            in += present.contains(bay) ? 1 : 0;
        }
        if (in == 0) {
            return State.FAILED;
        }
        if (rebuilding >= 0 && present.contains(rebuilding) && progressPercent(now) < 100) {
            return State.REBUILDING;
        }
        return in < members.size() ? State.DEGRADED : State.CLEAN;
    }

    /** How far the rebuild is at {@code now}, in percent; 100 with none. */
    public int progressPercent(final long now) {
        if (rebuilding < 0 || sizeMb <= 0) {
            return 100;
        }
        final long copied = Math.max(0L, now - rebuildFrom) / 20L * REBUILD_MB_S;
        return (int) Math.min(100L, copied * 100L / sizeMb);
    }

    /** The minutes the rebuild has left at {@code now}. */
    public long minutesLeft(final long now) {
        final long copied = Math.max(0L, now - rebuildFrom) / 20L * REBUILD_MB_S;
        return Math.max(0L, (sizeMb - copied) / REBUILD_MB_S / 60L);
    }

    /** The same with {@code bay} added in place of a disk gone, its copy rebuilt from {@code now}. */
    public MdArray adding(final int bay, final Set<Integer> present, final long now) {
        final List<Integer> next = new ArrayList<>();
        boolean placed = false;
        for (final int member : members) {
            if (!placed && !present.contains(member)) {
                next.add(bay);
                placed = true;
            } else {
                next.add(member);
            }
        }
        if (!placed) {
            next.add(bay);
        }
        return new MdArray(name, next, sizeMb, bay, now, createdAt, id);
    }

    /** The same, known by {@code given}, which its disks are to carry. */
    public MdArray known(final String given) {
        return new MdArray(name, members, sizeMb, rebuilding, rebuildFrom, createdAt, given);
    }

    /** Whether the disk in {@code bay} holds the whole copy at {@code now}, rather than one still being rebuilt. */
    public boolean inSync(final int bay, final long now) {
        return bay != rebuilding || progressPercent(now) >= 100;
    }

    /** Its line in the machine's settings. */
    public String serialised() {
        final List<String> bays = new ArrayList<>();
        for (final int bay : members) {
            bays.add(String.valueOf(bay));
        }
        return name + FIELD + String.join(",", bays) + FIELD + sizeMb + FIELD + rebuilding + FIELD + rebuildFrom
                + FIELD + createdAt + FIELD + id;
    }

    /** The array a settings line holds, or nothing. */
    public static Optional<MdArray> parse(final String line) {
        final String[] parts = line.split(String.valueOf(FIELD), -1);
        if (parts.length != FIELDS && parts.length != FIELDS_BEFORE) {
            return Optional.empty();
        }
        try {
            final List<Integer> bays = new ArrayList<>();
            for (final String bay : parts[1].split(",")) {
                if (!bay.isBlank()) {
                    bays.add(Integer.parseInt(bay.strip()));
                }
            }
            return Optional.of(new MdArray(parts[0], bays, Long.parseLong(parts[2]), Integer.parseInt(parts[3]),
                    Long.parseLong(parts[4]), Long.parseLong(parts[5]), parts.length == FIELDS ? parts[6] : ""));
        } catch (final NumberFormatException e) {
            return Optional.empty();
        }
    }

    /** The Linux name of the disk at position {@code index} of the machine: sda, sdb... */
    public static String deviceName(final int index) {
        return "sd" + (char) ('a' + Math.max(0, Math.min(25, index)));
    }
}
