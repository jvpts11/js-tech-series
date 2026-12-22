/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import org.jetbrains.annotations.Nullable;

/**
 * What a payment out of a site's escrow is for, as the chain's ledger keeps it (computers/docs/design/teracoin.md,
 * "OpenSouk"): its kind and its order, written as data rather than words, so each player's wallet says it in the
 * player's own language.
 *
 * <p>Pure: no part of the game.
 *
 * @param kind  a sale, the site's fee or a refund
 * @param order the order it is of
 */
public record SoukLabel(SoukSite.PayoutKind kind, int order) {

    private static final String PREFIX = "opensouk:";

    /** What {@code label} says, or null for a label no site wrote. */
    @Nullable
    public static SoukLabel read(final String label) {
        final String[] parts = label.startsWith(PREFIX) ? label.substring(PREFIX.length()).split(":", -1)
                : new String[0];
        if (parts.length != 2) {
            return null;
        }
        try {
            return new SoukLabel(SoukSite.PayoutKind.named(parts[0]), Integer.parseInt(parts[1]));
        } catch (final NumberFormatException noOrder) {
            return null;
        }
    }

    /** The label as the ledger keeps it. */
    public String written() {
        return PREFIX + kind.serializedName() + ":" + order;
    }
}
