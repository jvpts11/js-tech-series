/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

/**
 * The PC's modems, each by its real date (computers/docs/design/peripherals.md): how fast a call runs, how long the
 * modems take to agree on it, how long a call across it waits, and the serial port the system finds it on. A call runs
 * at the slower modem's: two modems agree on what both can do.
 */
public enum ModemModel {

    /** Hayzes' Smartmodem 2400B, 1985: 2,400 bits a second, a quick handshake, the longest lag. */
    SMARTMODEM_2400B("Hayzes Smartmodem 2400B", 2_400, 20, 6, 260, "COM2"),
    /** The Accura 56K, 1998: what a telephone line carries at most, after a long training of the line. */
    ACCURA_56K("Hayzes Accura 56K", 53_333, 7, 15, 180, "COM2"),
    /** The Accura V.92, 2001, on PCI: as fast, its quick connect cutting the handshake short, and a shorter lag. */
    ACCURA_V92("Hayzes Accura V.92", 56_000, 5, 7, 140, "COM3");

    /* A second, in ticks. */
    private static final int TICKS_PER_SECOND = 20;
    /* A tick, in milliseconds. */
    private static final int MS_PER_TICK = 50;

    private final String shown;
    private final int bitsPerSecond;
    private final int ticksPerItem;
    private final int connectSeconds;
    private final int lagMs;
    private final String port;

    ModemModel(final String shown, final int bitsPerSecond, final int ticksPerItem, final int connectSeconds,
               final int lagMs, final String port) {
        this.shown = shown;
        this.bitsPerSecond = bitsPerSecond;
        this.ticksPerItem = ticksPerItem;
        this.connectSeconds = connectSeconds;
        this.lagMs = lagMs;
        this.port = port;
    }

    /** Its name as the system shows it, with its maker's. */
    public String shown() {
        return shown;
    }

    /** The speed it connects at, in bits a second, as Dial-Up Networking says it. */
    public int bitsPerSecond() {
        return bitsPerSecond;
    }

    /** How many ticks pass between two items a call carries (an estimate: one item a second for the 2400B). */
    public int ticksPerItem() {
        return ticksPerItem;
    }

    /** How long, in ticks, two modems take from the dial to the call being up. */
    public int connectTicks() {
        return connectSeconds * TICKS_PER_SECOND;
    }

    /** How long a call across it waits, in milliseconds. */
    public int lagMs() {
        return lagMs;
    }

    /** The same, in whole ticks, rounded up. */
    public int lagTicks() {
        return (lagMs + MS_PER_TICK - 1) / MS_PER_TICK;
    }

    /** The serial port the system finds it on. */
    public String port() {
        return port;
    }

    /** The model a call between {@code a} and {@code b} runs at: the slower one's. */
    public static ModemModel agreed(final ModemModel a, final ModemModel b) {
        return a.bitsPerSecond <= b.bitsPerSecond ? a : b;
    }
}
