/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What one network's certificate authority keeps (computers/docs/design/internet.md): the authority itself, if the
 * network runs one, and the certificates it issued, with the serial the next one gets. Pure: what is issued, renewed
 * and revoked, and how a name asked for over HTTPS is answered.
 *
 * @param authority    the authority, or empty when the network runs none
 * @param certificates the certificates issued, in the order they were
 * @param nextSerial   the serial the next certificate gets
 */
public record CertificateBook(Optional<Authority> authority, List<Certificate> certificates, int nextSerial) {

    /** A network that runs no authority and has issued nothing. */
    public static final CertificateBook EMPTY = new CertificateBook(Optional.empty(), List.of(), 1);
    /** The most certificates one authority keeps. */
    public static final int MOST_CERTIFICATES = 64;

    public CertificateBook {
        authority = authority == null ? Optional.empty() : authority;
        certificates = certificates == null ? List.of() : List.copyOf(certificates);
        nextSerial = Math.max(1, nextSerial);
    }

    /**
     * A network's certificate authority: its name, the server it runs on (by its node and its hostname), and the day it
     * was set up.
     */
    public record Authority(String name, String node, String hostname, long created) {
    }

    /** What a certificate check of a name found. */
    public enum Verdict {
        /** A valid certificate for the name. */
        VALID,
        /** The network runs no authority, so its server's certificate is its own, signed by itself. */
        SELF_SIGNED,
        /** The authority issued nothing for the name. */
        NO_NAME,
        EXPIRED,
        REVOKED
    }

    /** The same book with its authority set up. */
    public CertificateBook withAuthority(final Authority set) {
        return new CertificateBook(Optional.of(set), this.certificates, this.nextSerial);
    }

    /**
     * The same book with a certificate issued for {@code names} on {@code today}. A book that holds its most lets go
     * of the oldest certificate revoked or run out to make room for it; empty when every one it holds is valid.
     */
    public Optional<CertificateBook> issued(final List<String> names, final Certificate.Validity validity,
                                            final long today) {
        final List<Certificate> out = new ArrayList<>(this.certificates);
        for (int i = 0; i < out.size() && out.size() >= MOST_CERTIFICATES; i++) {
            if (out.get(i).state(today) != Certificate.State.VALID) {
                out.remove(i--);
            }
        }
        if (out.size() >= MOST_CERTIFICATES) {
            return Optional.empty();
        }
        out.add(new Certificate(this.nextSerial, names, today, validity.expiresFrom(today), false));
        return Optional.of(new CertificateBook(this.authority, out, this.nextSerial + 1));
    }

    /** The same book with certificate {@code serial} issued again from {@code today} under a new serial. */
    public CertificateBook renewed(final int serial, final long today) {
        final List<Certificate> out = new ArrayList<>();
        int next = this.nextSerial;
        for (final Certificate one : this.certificates) {
            if (one.serial() == serial) {
                out.add(one.renewed(next++, today));
            } else {
                out.add(one);
            }
        }
        return new CertificateBook(this.authority, out, next);
    }

    /** The same book with certificate {@code serial} revoked. */
    public CertificateBook revoked(final int serial) {
        final List<Certificate> out = new ArrayList<>();
        for (final Certificate one : this.certificates) {
            out.add(one.serial() == serial ? one.revoke() : one);
        }
        return new CertificateBook(this.authority, out, this.nextSerial);
    }

    /**
     * How the server answering {@code name} proves itself on {@code today}: with a valid certificate the authority
     * issued for it, or why not. A name the authority issued several certificates for is answered with the best one.
     */
    public Verdict check(final String name, final long today) {
        if (this.authority.isEmpty()) {
            return Verdict.SELF_SIGNED;
        }
        Verdict best = Verdict.NO_NAME;
        for (final Certificate one : this.certificates) {
            if (!one.covers(name)) {
                continue;
            }
            final Certificate.State state = one.state(today);
            if (state == Certificate.State.VALID) {
                return Verdict.VALID;
            }
            best = state == Certificate.State.EXPIRED || best == Verdict.NO_NAME ? stateVerdict(state) : best;
        }
        return best;
    }

    private static Verdict stateVerdict(final Certificate.State state) {
        return state == Certificate.State.EXPIRED ? Verdict.EXPIRED : Verdict.REVOKED;
    }
}
