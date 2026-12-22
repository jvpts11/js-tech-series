/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import net.minecraft.nbt.CompoundTag;

/**
 * What a portable's lock asks for, kept on the server (computers/docs/design/wireless.md): the kind of lock, and the
 * digits or the pattern as a salted digest, never as they are, so neither the save nor the player's game holds them.
 * Whoever gets them wrong {@link #TRIES} times over waits before trying again.
 */
public final class PortableLock {

    private MobileLock kind = MobileLock.NONE;
    private byte[] salt = {};
    private byte[] digest = {};
    /* The tries got wrong since the last right one, and the game time the next is taken at. */
    private int wrong;
    private long waitsUntil;
    /* The tries answered since the world was loaded: whoever tried hears by it that theirs was. */
    private int answered;

    /** The wrong tries before it makes whoever tries wait. */
    public static final int TRIES = 5;
    /** How long that wait is, in ticks: a minute. */
    public static final long WAIT = 1_200L;

    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    /** What it asks for. */
    public MobileLock kind() {
        return kind;
    }

    /** Whether it asks for anything. */
    public boolean asks() {
        return kind.asks();
    }

    /** The tries got wrong since the last right one. */
    public int wrong() {
        return wrong;
    }

    /** The game time the next try is taken at. */
    public long waitsUntil() {
        return waitsUntil;
    }

    /** How many tries were answered since the world was loaded, right or wrong. */
    public int answered() {
        return answered;
    }

    /** Whether {@code secret} lets go of it at the game time {@code now}: right, and not while it makes them wait. */
    boolean open(final String secret, final long now) {
        answered++;
        if (!kind.asks()) {
            return true;
        }
        if (now < waitsUntil) {
            return false;
        }
        if (MessageDigest.isEqual(digest, digestOf(salt, secret))) {
            wrong = 0;
            waitsUntil = 0L;
            return true;
        }
        wrong++;
        if (wrong % TRIES == 0) {
            waitsUntil = now + WAIT;
        }
        return false;
    }

    /** Locks with {@code secret} from now on, or with nothing; false for a secret the kind does not take. */
    boolean set(final MobileLock to, final String secret) {
        if (to.asks() && !to.takes(secret)) {
            return false;
        }
        kind = to;
        wrong = 0;
        waitsUntil = 0L;
        if (to.asks()) {
            salt = new byte[SALT_BYTES];
            RANDOM.nextBytes(salt);
            digest = digestOf(salt, secret);
        } else {
            salt = new byte[0];
            digest = new byte[0];
        }
        return true;
    }

    void load(final CompoundTag tag) {
        kind = MobileLock.byName(tag.getString("Kind"));
        salt = tag.getByteArray("Salt");
        digest = tag.getByteArray("Digest");
        wrong = Math.max(0, tag.getInt("Wrong"));
        waitsUntil = tag.getLong("WaitsUntil");
        if (kind.asks() && digest.length == 0) {
            // A lock whose digest was lost would never let go again.
            kind = MobileLock.NONE;
        }
    }

    void save(final CompoundTag tag) {
        tag.putString("Kind", kind.serializedName());
        if (kind.asks()) {
            tag.putByteArray("Salt", salt);
            tag.putByteArray("Digest", digest);
            tag.putInt("Wrong", wrong);
            tag.putLong("WaitsUntil", waitsUntil);
        }
    }

    private static byte[] digestOf(final byte[] salt, final String secret) {
        try {
            final MessageDigest sha = MessageDigest.getInstance("SHA-256");
            sha.update(salt);
            return sha.digest(secret.getBytes(StandardCharsets.UTF_8));
        } catch (final NoSuchAlgorithmException missing) {
            throw new IllegalStateException("every Java has SHA-256", missing);
        }
    }
}
