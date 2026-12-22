/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileLock;
import dev.jstech.core.client.motion.MotionClock;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * The lock of one portable that asks for a secret, on its player's game (computers/docs/design/wireless.md): let go, it
 * asks for the digits or the pattern, sends what it was given to the server, which alone knows whether it is right,
 * and lets go once the server says so, or shakes and asks again.
 */
public final class LockPad {

    private final LockEntry entry = new LockEntry();
    private MobileLock asks = MobileLock.NONE;
    private boolean open;
    private boolean emergency;
    /* The tries the server had answered when the last one was sent, or -1 while none is on its way. */
    private int sentAt = -1;
    private int answered;

    /** What the lock asks for, as the server last said. */
    public MobileLock asks() {
        return asks;
    }

    /** Whether it is asking for its secret now. */
    public boolean open() {
        return open;
    }

    /** Whether it shows whose the device is instead, which its Emergency word brings. */
    public boolean emergency() {
        return emergency;
    }

    /** The secret being given. */
    public LockEntry entry() {
        return entry;
    }

    /** Whether a try is on its way to the server. */
    public boolean waiting() {
        return sentAt >= 0;
    }

    /** Asks for the secret, when there is one to ask; false when the lock lets go of itself. */
    boolean ask() {
        if (!asks.asks()) {
            return false;
        }
        open = true;
        emergency = false;
        entry.start(asks);
        return true;
    }

    /** Puts the asking away. */
    void close() {
        open = false;
        emergency = false;
        sentAt = -1;
        entry.start(asks);
    }

    /** Shows whose the device is, or goes back to asking. */
    void showOwner(final boolean on) {
        emergency = on;
    }

    /** A digit was pressed. */
    void digit(final UUID device, final char digit, final Consumer<PortableActionPayload> send) {
        if (open && !waiting()) {
            PhoneSounds.key(device);
            give(device, entry.digit(digit), send);
        }
    }

    /** The finger went up at the end of a pattern. */
    void lift(final UUID device, final Consumer<PortableActionPayload> send) {
        if (open && !waiting()) {
            give(device, entry.lift(), send);
        }
    }

    /** The server said how the lock is set up: whether the try on its way let it go. */
    boolean told(final MobileSetup setup) {
        asks = setup.lock();
        answered = setup.guard().answered();
        if (sentAt < 0 || answered <= sentAt) {
            return false;
        }
        sentAt = -1;
        if (setup.guard().wrong() > 0) {
            entry.wrong(MotionClock.now());
            return false;
        }
        close();
        return true;
    }

    private void give(final UUID device, final String secret, final Consumer<PortableActionPayload> send) {
        if (!secret.isEmpty()) {
            sentAt = answered;
            send.accept(PortableActionPayload.texted(device, Action.OPEN_LOCK, "", secret, 0L));
        }
    }
}
