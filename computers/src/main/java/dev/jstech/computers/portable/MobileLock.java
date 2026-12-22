/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.List;

/**
 * What a portable's lock asks for before it lets go (computers/docs/design/wireless.md): nothing, four or six digits,
 * or a pattern drawn over nine dots, by what its system's real one took in its year.
 *
 * <p>A pattern is written as the dots it goes through, numbered from 1 at the top left to 9 at the bottom right, each
 * at most once.
 *
 * <p>Pure: no part of the game.
 */
public enum MobileLock implements IStableName {

    NONE("none", 0, 0),
    DIGITS_4("digits_4", 4, 4),
    DIGITS_6("digits_6", 6, 6),
    PATTERN("pattern", 4, 9);

    private final String serializedName;
    private final int least;
    private final int most;

    private static final StableNames<MobileLock> NAMES = StableNames.of(MobileLock.class);
    /* The first qOS that asks for six digits. */
    private static final int SIX_SINCE = 2017;

    MobileLock(final String serializedName, final int least, final int most) {
        this.serializedName = serializedName;
        this.least = least;
        this.most = most;
    }

    /** The lock of that serialized name; an unknown one is none. */
    public static MobileLock byName(final String name) {
        return NAMES.byName(name, NONE);
    }

    /** What {@code system}'s settings offer to lock with, the one it proposes first, none last. */
    public static List<MobileLock> of(final MobileSystem system) {
        return switch (system.family()) {
            case FRAMES_POCKET -> List.of(DIGITS_4, NONE);
            case QOS -> system.year() >= SIX_SINCE ? List.of(DIGITS_6, DIGITS_4, NONE) : List.of(DIGITS_4, NONE);
            case DROIDIX -> List.of(PATTERN, DIGITS_4, NONE);
        };
    }

    /** Whether it asks for anything. */
    public boolean asks() {
        return this != NONE;
    }

    /** How many digits it takes, or the most dots a pattern goes through. */
    public int most() {
        return most;
    }

    /** Whether {@code secret} is one it can keep: as many digits as it takes, or a pattern of four dots or more. */
    public boolean takes(final String secret) {
        if (secret.length() < least || secret.length() > most) {
            return false;
        }
        for (int i = 0; i < secret.length(); i++) {
            final char one = secret.charAt(i);
            if (one < '0' || one > '9' || this == PATTERN && (one == '0' || secret.indexOf(one) != i)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String serializedName() {
        return serializedName;
    }
}
