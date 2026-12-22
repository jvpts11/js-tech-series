/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A computer's Lightkeep, Ethera's validator client (computers/docs/design/teracoin.md, "Ethera"): whether it runs in
 * the background, the validator key files it found on the computer, looked for again every half minute, and how its
 * last signature for each went. Only whether it runs is saved; the rest is found again. Pure.
 */
public final class LightkeepClient {

    private final Map<Integer, Staking.SignResult> results = new LinkedHashMap<>();
    private boolean running;
    private List<ValidatorKeys.KeyFile> keys = List.of();
    private long nextScan = -1L;
    private int sinceSign;

    /** How often the client looks for key files again: half a minute. */
    public static final long SCAN_TICKS = 600L;
    /* The ticks between two signatures: a second. */
    private static final int SIGN_EVERY = 20;

    /** Whether it runs in the background, the computer on. */
    public boolean running() {
        return running;
    }

    public void setRunning(final boolean on) {
        running = on;
        nextScan = -1L;
        sinceSign = SIGN_EVERY;
        if (!on) {
            results.clear();
        }
    }

    /** The key files it signs for. */
    public List<ValidatorKeys.KeyFile> keys() {
        return keys;
    }

    /** Whether it should look for key files again at {@code now}. */
    public boolean scanDue(final long now) {
        return nextScan < 0L || now >= nextScan;
    }

    /** It looked at {@code now} and found {@code found}. */
    public void found(final List<ValidatorKeys.KeyFile> found, final long now) {
        keys = List.copyOf(found);
        nextScan = now + SCAN_TICKS;
        results.keySet().removeIf(index -> keys.stream().noneMatch(key -> key.index() == index));
    }

    /** Counts a tick of it running; true once a second, when it signs. */
    public boolean secondDue() {
        sinceSign++;
        if (sinceSign < SIGN_EVERY) {
            return false;
        }
        sinceSign = 0;
        return true;
    }

    /** Its signature for the validator {@code index} went {@code result}. */
    public void signed(final int index, final Staking.SignResult result) {
        results.put(index, result);
    }

    /** How its last signature for the validator {@code index} went, or null before its first. */
    public Staking.SignResult result(final int index) {
        return results.get(index);
    }
}
