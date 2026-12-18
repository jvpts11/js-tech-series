/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;

/**
 * Why an HTTP request got no answer from a server (computers/docs/design/internet.md), as a browser tells it apart to
 * draw its own page for each: curl writes the same cases as its errors, the browsers as their pages.
 */
public enum HttpRefusal implements IStableName {
    /** It was answered. */
    NONE("none"),
    /** The machine is on no network. */
    NO_NETWORK("no_network"),
    /** What was typed is no URL a browser fetches. */
    BAD_URL("bad_url"),
    /** No computer answers to that name. */
    NO_HOST("no_host"),
    /** There is no way to that computer: another network that does not let this one call, no port forwarding. */
    UNREACHABLE("unreachable"),
    /** This computer's own firewall holds it back. */
    BLOCKED_HERE("blocked_here"),
    /** Nobody answers in time: a firewall on the way drops it, or the server never replies. */
    TIMED_OUT("timed_out"),
    /** Nothing listens on that port. */
    REFUSED("refused"),
    /** Something took the connection but answered nothing HTTP reads. */
    EMPTY("empty"),
    /** The server ended before it answered. */
    RESET("reset"),
    /** HTTPS asked of a server that serves plain HTTP. */
    WRONG_VERSION("wrong_version"),
    /** The server's certificate has run out. */
    CERT_EXPIRED("cert_expired"),
    /** The server's certificate is not for the name asked. */
    CERT_NAME("cert_name"),
    /** The server signed its certificate itself. */
    CERT_SELF_SIGNED("cert_self_signed"),
    /** The certificate's authority took it back. */
    CERT_REVOKED("cert_revoked"),
    /** No authority this machine trusts issued the certificate. */
    CERT_UNTRUSTED("cert_untrusted");

    private final String id;

    private static final StableNames<HttpRefusal> NAMES = StableNames.of(HttpRefusal.class);

    HttpRefusal(final String id) {
        this.id = id;
    }

    @Override
    public String serializedName() {
        return id;
    }

    /** Whether it is a problem with the server's certificate, which a browser shows as "not private". */
    public boolean certificate() {
        return this == CERT_EXPIRED || this == CERT_NAME || this == CERT_SELF_SIGNED || this == CERT_REVOKED
                || this == CERT_UNTRUSTED;
    }

    /** The refusal {@code id} names, or {@link #NONE} for one this build does not know. */
    public static HttpRefusal byId(final String id) {
        return NAMES.byName(id, NONE);
    }

    /** What a certificate check found, as the refusal a browser draws. */
    public static HttpRefusal of(final CertificateBook.Verdict verdict) {
        return switch (verdict) {
            case VALID -> NONE;
            case SELF_SIGNED -> CERT_SELF_SIGNED;
            case NO_NAME -> CERT_NAME;
            case EXPIRED -> CERT_EXPIRED;
            case REVOKED -> CERT_REVOKED;
        };
    }
}
