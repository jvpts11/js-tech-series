/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.listing;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.zip.Deflater;
import java.util.zip.InflaterInputStream;

/**
 * A listing compressed, as the tools that pack an executable do with a real one: a line that says so, and the listing
 * under it in lines of letters. A program too long for a file is kept this way, and the packages of the telephones'
 * apps keep theirs so, whatever its length. {@link AsmReader} opens one as it opens any other, so what runs is the
 * listing that was packed.
 *
 * <p>Pure: no part of the game.
 */
public final class PackedListing {

    /** The line a packed listing begins with. */
    public static final String HEAD = ".packed";

    /* The line every listing begins with, before its version. */
    private static final String LISTING = ".asm";
    /* The most a listing is once it is opened, in bytes: a packed one cannot fill the memory of whoever reads it. */
    private static final int MOST = 1 << 20;
    /* How long the lines of letters are. */
    private static final int LINE = 76;
    /* What compressing may add to a listing too short to gain from it, in bytes. */
    private static final int SLACK = 64;

    private PackedListing() {
    }

    /** {@code text} as it is, or packed when it is a listing of more than {@code most} characters. */
    public static String fitted(final String text, final int most) {
        return text.length() <= most || !text.startsWith(LISTING) ? text : packed(text);
    }

    /** {@code listing} packed. */
    public static String packed(final String listing) {
        return HEAD + "\n" + Base64.getMimeEncoder(LINE, new byte[] {'\n'}).encodeToString(
                deflated(listing.getBytes(StandardCharsets.UTF_8))) + "\n";
    }

    /** The listing in {@code text}: itself, unless it is packed; empty when what was packed cannot be read back. */
    public static String opened(final String text) {
        if (!text.startsWith(HEAD)) {
            return text;
        }
        try {
            final byte[] listing = inflated(Base64.getMimeDecoder().decode(text.substring(HEAD.length())));
            return listing.length > MOST ? "" : new String(listing, StandardCharsets.UTF_8);
        } catch (final IOException | IllegalArgumentException damaged) {
            return "";
        }
    }

    /* As small as it gets: a listing is packed once, as it is built, and has to fit in a file. */
    private static byte[] deflated(final byte[] bytes) {
        final Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        try {
            deflater.setInput(bytes);
            deflater.finish();
            byte[] out = new byte[bytes.length + SLACK];
            int made = 0;
            while (!deflater.finished()) {
                if (made == out.length) {
                    out = Arrays.copyOf(out, out.length * 2);
                }
                made += deflater.deflate(out, made, out.length - made);
            }
            return Arrays.copyOf(out, made);
        } finally {
            deflater.end();
        }
    }

    /* Read no further than one byte past the most there may be, which is how the caller knows there was more. */
    private static byte[] inflated(final byte[] bytes) throws IOException {
        try (InflaterInputStream in = new InflaterInputStream(new ByteArrayInputStream(bytes))) {
            return in.readNBytes(MOST + 1);
        }
    }
}
