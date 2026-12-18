/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.id.StableNames;

/**
 * The last change made to a mirror, as its {@code LastChange} file keeps it: the day and time of the world it was made,
 * how many packages, how they came and from where ("Day 291 10:12, 38 packages uploaded from a DVD").
 *
 * <p>Pure: no part of the game.
 *
 * @param day     the world's day
 * @param minutes the minutes into that day
 * @param count   how many packages
 * @param how     how they came
 * @param from    from what or where: a medium, a mirror's address, a tape
 */
public record MirrorChange(long day, int minutes, int count, How how, String from) {

    /** A mirror nothing was ever put in. */
    public static final MirrorChange NONE = new MirrorChange(0, 0, 0, How.NONE, "");
    private static final String SEPARATOR = "\t";
    private static final int FIELDS = 5;

    public MirrorChange {
        from = from.replace(SEPARATOR, " ").replace('\n', ' ');
    }

    /** The change {@code text} keeps, or {@link #NONE} for one that is not. */
    public static MirrorChange read(final String text) {
        final String[] parts = text.trim().split(SEPARATOR, FIELDS);
        if (parts.length < FIELDS) {
            return NONE;
        }
        final How how = How.NAMES.find(parts[3]);
        if (how == null) {
            return NONE;
        }
        try {
            return new MirrorChange(Long.parseLong(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                    how, parts[4]);
        } catch (final NumberFormatException notAChange) {
            return NONE;
        }
    }

    /** The line its file keeps. */
    public String write() {
        return day + SEPARATOR + minutes + SEPARATOR + count + SEPARATOR + how.serializedName() + SEPARATOR + from;
    }

    /** How packages came into a mirror, by the id it travels by and the name its file keeps. */
    public enum How implements IStableId, IStableName {
        NONE(0, "none"),
        UPLOADED(1, "uploaded"),
        SYNCED(2, "synced"),
        RESTORED(3, "restored"),
        PUBLISHED(4, "published");

        private final int id;
        private final String serializedName;

        private static final StableIds<How> IDS = StableIds.of(How.class);
        private static final StableNames<How> NAMES = StableNames.of(How.class);

        How(final int id, final String serializedName) {
            this.id = id;
            this.serializedName = serializedName;
        }

        @Override
        public int id() {
            return id;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }

        /** The way of id {@code id}, or none for one no way has. */
        public static How byId(final int id) {
            return IDS.byId(id, NONE);
        }
    }
}
