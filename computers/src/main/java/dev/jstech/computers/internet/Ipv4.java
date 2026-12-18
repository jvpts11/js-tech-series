/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.Optional;

/**
 * An IPv4 address, its four octets packed into one int as the real ones are, written in dotted form.
 *
 * @param bits the address, the first octet in the highest byte
 */
public record Ipv4(int bits) {

    private static final int OCTETS = 4;
    private static final int OCTET = 8;
    private static final int MOST_OCTET = 255;

    /** The address {@code a.b.c.d}; each octet is taken from its lowest eight bits. */
    public static Ipv4 of(final int a, final int b, final int c, final int d) {
        return new Ipv4((a & MOST_OCTET) << 24 | (b & MOST_OCTET) << 16 | (c & MOST_OCTET) << OCTET
                | d & MOST_OCTET);
    }

    /** The address {@code text} writes in dotted form, if it is one: four numbers of 0 to 255, nothing else. */
    public static Optional<Ipv4> parse(final String text) {
        final String[] parts = text.strip().split("\\.", -1);
        if (parts.length != OCTETS) {
            return Optional.empty();
        }
        int bits = 0;
        for (final String part : parts) {
            if (part.isEmpty() || part.length() > 3 || !part.chars().allMatch(Character::isDigit)) {
                return Optional.empty();
            }
            final int octet = Integer.parseInt(part);
            if (octet > MOST_OCTET) {
                return Optional.empty();
            }
            bits = bits << OCTET | octet;
        }
        return Optional.of(new Ipv4(bits));
    }

    /** Octet {@code index}, 0 the first, as 0 to 255. */
    public int octet(final int index) {
        return bits >>> (OCTET * (OCTETS - 1 - index)) & MOST_OCTET;
    }

    /** This address plus {@code offset}, as the host {@code offset} of a range starting here. */
    public Ipv4 plus(final int offset) {
        return new Ipv4(bits + offset);
    }

    @Override
    public String toString() {
        return octet(0) + "." + octet(1) + "." + octet(2) + "." + octet(3);
    }
}
