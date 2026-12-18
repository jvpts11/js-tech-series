/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A certificate a network's authority issued (computers/docs/design/internet.md): the names it covers, the day it was
 * issued, the day it runs out (or never), and whether it was revoked. Days are the world's days.
 *
 * @param serial  its number among the authority's
 * @param names   the names it covers, the first the one it is for
 * @param issued  the day it was issued
 * @param expires the day it runs out, or {@link #NEVER}
 * @param revoked whether it was revoked
 */
public record Certificate(int serial, List<String> names, long issued, long expires, boolean revoked) {

    /** The day a certificate with no limit runs out: never. */
    public static final long NEVER = -1L;
    /** The longest name a certificate covers. */
    public static final int MOST_NAME = 253;

    public Certificate {
        names = names == null ? List.of() : names.stream().map(n -> n.strip().toLowerCase(Locale.ROOT))
                .filter(n -> !n.isEmpty()).distinct().toList();
    }

    /** The name it is for. */
    public String name() {
        return this.names.isEmpty() ? "" : this.names.getFirst();
    }

    /** Whether it covers {@code name}, in any case. */
    public boolean covers(final String name) {
        return this.names.contains(name.strip().toLowerCase(Locale.ROOT));
    }

    /** Where it stands on {@code today}. */
    public State state(final long today) {
        if (this.revoked) {
            return State.REVOKED;
        }
        return this.expires != NEVER && today >= this.expires ? State.EXPIRED : State.VALID;
    }

    /** How many days it lasts from when it is issued; {@link #NEVER} for one with no limit. */
    public long lasts() {
        return this.expires == NEVER ? NEVER : this.expires - this.issued;
    }

    /** The same, issued again on {@code today} for as long as it lasted, as Renew does; one with no limit stays so. */
    public Certificate renewed(final int newSerial, final long today) {
        final long lasting = lasts();
        return new Certificate(newSerial, this.names, today, lasting == NEVER ? NEVER : today + lasting, false);
    }

    /** The same, revoked. */
    public Certificate revoke() {
        return new Certificate(this.serial, this.names, this.issued, this.expires, true);
    }

    /** Where a certificate stands, as the Certificates page says it. */
    public enum State {
        VALID("valid"),
        EXPIRED("expired"),
        REVOKED("revoked");

        private final String id;

        State(final String id) {
            this.id = id;
        }

        /** The word the page and the payload carry. */
        public String id() {
            return this.id;
        }

        /** The state of that word. */
        public static Optional<State> byId(final String typed) {
            for (final State one : values()) {
                if (one.id.equals(typed)) {
                    return Optional.of(one);
                }
            }
            return Optional.empty();
        }
    }

    /** How long a certificate issued is valid, as the Issue dialog offers it. */
    public enum Validity {
        DAYS_90(90),
        DAYS_365(365),
        NO_LIMIT(0);

        private final int days;

        Validity(final int days) {
            this.days = days;
        }

        /** The days it lasts; 0 for no limit. */
        public int days() {
            return this.days;
        }

        /** The day a certificate issued on {@code today} runs out. */
        public long expiresFrom(final long today) {
            return this.days == 0 ? NEVER : today + this.days;
        }

        /** The validity of that many days: 90, 365, or 0 for no limit. */
        public static Optional<Validity> byDays(final int days) {
            for (final Validity one : values()) {
                if (one.days == days) {
                    return Optional.of(one);
                }
            }
            return Optional.empty();
        }
    }
}
