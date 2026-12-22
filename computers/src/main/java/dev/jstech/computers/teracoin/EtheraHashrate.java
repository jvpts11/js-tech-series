/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.computers.hardware.ComputerBuild;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A computer's hashrate on Ethera (computers/docs/design/teracoin.md): memory-hard, so only graphics cards mine, each
 * only while its video memory holds the whole DAG; processors and ASICs do nothing. A card's hashrate is its power
 * times {@link #PER_POWER}, which puts a GTX 1060 near its real 24 MH/s; linked cards mine each on its own, with no
 * gain from their link. Pure.
 */
public final class EtheraHashrate {

    /** What a graphics card's power is worth in hashes a second on Ethera. */
    public static final long PER_POWER = 7_650L;

    private EtheraHashrate() {
    }

    /** The hashrate of {@code build} on the block after {@code height}, its cards cut by their slots off risers. */
    public static long of(final ComputerBuild build, final boolean onRisers, final int height) {
        long total = 0L;
        for (final Card card : cards(build, onRisers, height)) {
            total += card.hashes();
        }
        return total;
    }

    /** Each graphics card's part, in the order they sit. */
    public static List<Card> cards(final ComputerBuild build, final boolean onRisers, final int height) {
        final List<Card> out = new ArrayList<>();
        for (final ComputerBuild.Graphics unit : build.graphics()) {
            out.add(card(unit.card().power(), onRisers ? 1.0 : unit.cut(), unit.cards(), unit.card().vramMb(),
                    height));
        }
        return out;
    }

    /**
     * One card's part: {@code cards} cards of {@code power} each, cut to {@code cut} by their slot, with {@code vramMb}
     * of video memory each, on the block after {@code height}.
     */
    public static Card card(final long power, final double cut, final int cards, final int vramMb, final int height) {
        final boolean fits = EtheraDag.fits(vramMb, height);
        final long hashes = fits ? Math.round(power * PER_POWER * cut) * Math.max(1, cards) : 0L;
        return new Card(hashes, vramMb, fits, EtheraDag.outgrowsAt(vramMb));
    }

    /** {@code hashes} a second written as an Ethera miner shows it: 950 kH/s, 24.6 MH/s, 1.25 GH/s. */
    public static String format(final long hashes) {
        if (hashes < 1_000_000L) {
            return String.format(Locale.ROOT, "%.0f kH/s", hashes / 1_000.0);
        }
        if (hashes < 1_000_000_000L) {
            return String.format(Locale.ROOT, "%.1f MH/s", hashes / 1_000_000.0);
        }
        return String.format(Locale.ROOT, "%.2f GH/s", hashes / 1_000_000_000.0);
    }

    /** A difficulty written as a miner shows it: 3.82 G, 450 M. */
    public static String difficulty(final long value) {
        if (value >= 1_000_000_000L) {
            return String.format(Locale.ROOT, "%.2f G", value / 1_000_000_000.0);
        }
        return String.format(Locale.ROOT, "%.0f M", value / 1_000_000.0);
    }

    /**
     * One card's part on Ethera.
     *
     * @param hashes     what it hashes a second, 0 when the DAG no longer fits
     * @param vramMb     its video memory
     * @param fits       whether its memory holds the DAG
     * @param outgrowsAt the first DAG epoch its memory no longer holds
     */
    public record Card(long hashes, int vramMb, boolean fits, int outgrowsAt) {
    }
}
