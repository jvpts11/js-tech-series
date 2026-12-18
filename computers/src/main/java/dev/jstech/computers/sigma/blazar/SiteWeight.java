/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

/**
 * What a Blazar site weighs on its server (computers/docs/design/internet.md), as Blazor Server's circuits do: a base
 * for its program, and for every browser on it a session, and for every page it keeps rendered a share; all of them
 * grow with the site's size. A memory limit holds as many sessions as fit after the base, one session's room kept for
 * the cached pages; the next browser is answered 503.
 *
 * <p>Pure: no part of the game.
 *
 * @param baseMb    what the site's program holds, in megabytes
 * @param sessionMb what a browser's session holds
 * @param pageMb    what a cached page holds
 */
public record SiteWeight(int baseMb, double sessionMb, double pageMb) {

    /** The limit a site is held to when nothing sets one: a service's default. */
    public static final int DEFAULT_LIMIT_MB = 512;
    /* The base of any site, and the bytes of its listing each further megabyte of base and of session takes. */
    private static final int BASE_MB = 64;
    private static final int BYTES_A_BASE_MB = 75_000;
    private static final double SESSION_MB = 4.0;
    private static final double BYTES_A_SESSION_MB = 1_090_000.0;
    /* A cached page holds a little over half a session: the page, without the state behind it. */
    private static final double PAGE_SHARE = 0.54;
    private static final double TENTHS = 10.0;

    /** What a site whose listing runs {@code listingBytes} weighs. */
    public static SiteWeight of(final long listingBytes) {
        final long bytes = Math.max(0L, listingBytes);
        final double session = tenths(SESSION_MB + bytes / BYTES_A_SESSION_MB);
        return new SiteWeight(BASE_MB + (int) (bytes / BYTES_A_BASE_MB), session, tenths(session * PAGE_SHARE));
    }

    /** How many sessions the limit {@code limitMb} holds: what fits after the base, less one kept for the pages. */
    public int capacity(final int limitMb) {
        return Math.max(0, (int) Math.floor((limitMb - baseMb) / sessionMb) - 1);
    }

    /**
     * What the site holds with {@code sessions} sessions and {@code pages} pages cached, in whole megabytes: its parts
     * as they are shown, added.
     */
    public int usedMb(final int sessions, final int pages) {
        return baseMb + sessionsMb(sessions) + pagesMb(pages);
    }

    /** What its sessions hold between them. */
    public int sessionsMb(final int sessions) {
        return (int) Math.round(sessions * sessionMb);
    }

    /** What its cached pages hold between them. */
    public int pagesMb(final int pages) {
        return (int) Math.round(pages * pageMb);
    }

    private static double tenths(final double mb) {
        return Math.round(mb * TENTHS) / TENTHS;
    }
}
