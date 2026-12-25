/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import dev.jstech.computers.hardware.BayDriveSpec;
import java.util.Arrays;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The caddies of a front's hot-swap bays as a player's game draws them: when each last rode in with its disk or out
 * with it, told from the front's updates, so a caddy is seen riding once and otherwise stands where it is. A front
 * that only comes into view has moved nothing.
 */
public final class CaddyRide {

    private final IDriveFront front;
    private final long[] movedAt = new long[IDriveFront.BAYS];
    private final boolean[] wentIn = new boolean[IDriveFront.BAYS];
    private final boolean[] seen = new boolean[IDriveFront.BAYS];
    /* Whether the client has heard the front once: what it held then came into view, it did not move. */
    private boolean heard;

    /* Longer than the caddy's clip of riding in or out, after which it is drawn standing where it is. */
    private static final int TICKS = 14;
    /* Long before any world began, so a caddy that never moved is drawn at rest from the first frame. */
    private static final long NEVER = Long.MIN_VALUE / 2;

    /** The caddies of {@code front}. */
    public CaddyRide(final IDriveFront front) {
        this.front = front;
        Arrays.fill(movedAt, NEVER);
    }

    /** Before an update from the server is read, on the client: whether each bay's disk is in as it stands. */
    public void beforeClientUpdate() {
        for (int bay = 0; bay < IDriveFront.BAYS; bay++) {
            seen[bay] = in(bay);
        }
    }

    /** Once it is read: a caddy whose disk went in or came out rides, unless the front is only now heard at all. */
    public void afterClientUpdate() {
        final Level level = front.level();
        for (int bay = 0; bay < IDriveFront.BAYS; bay++) {
            final boolean in = in(bay);
            if (heard && level != null && in != seen[bay] && front.kind(bay) == BayDriveSpec.Kind.HOT_SWAP) {
                movedAt[bay] = level.getGameTime();
                wentIn[bay] = in;
            }
        }
        heard = true;
    }

    /** Whether the caddy of bay {@code bay} is still riding from its disk going in or coming out. */
    public boolean moving(final int bay, @Nullable final Level level) {
        return level != null && level.getGameTime() - movedAt[bay] < TICKS;
    }

    /** Whether the caddy of bay {@code bay} last rode in, with a disk, rather than out. */
    public boolean wentIn(final int bay) {
        return wentIn[bay];
    }

    /** Whether the caddy of bay {@code bay} is drawn: its disk is in, or is still riding out. */
    public boolean shown(final int bay) {
        return !front.held(bay).isEmpty() || !wentIn[bay] && moving(bay, front.level());
    }

    private boolean in(final int bay) {
        return front.kind(bay) == BayDriveSpec.Kind.HOT_SWAP && !front.held(bay).isEmpty();
    }
}
