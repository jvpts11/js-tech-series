/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import org.jetbrains.annotations.Nullable;

/**
 * A drawing as one word that can be pasted in a chat and drawn again by whoever has it: its file, packed, in letters
 * that survive being sent. Pure: no part of the game.
 */
public final class DrawingCode {

    /** What every code begins with, so one is told from any other text. */
    public static final String HEAD = "VPX1-";
    /* A code opened comes to no more than this, whatever it says it holds. */
    private static final int MOST_LETTERS = 1 << 20;

    private DrawingCode() {
    }

    /** The code of a drawing. */
    public static String of(final Drawing drawing) {
        final Deflater packer = new Deflater(Deflater.BEST_COMPRESSION, true);
        packer.setInput(drawing.write().getBytes(StandardCharsets.UTF_8));
        packer.finish();
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final byte[] some = new byte[1024];
        while (!packer.finished()) {
            out.write(some, 0, packer.deflate(some));
        }
        packer.end();
        return HEAD + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    /** The drawing a code is of, whatever space came in with it, or null for what is no code. */
    @Nullable
    public static Drawing read(final String pasted) {
        final String code = pasted.replaceAll("\\s", "");
        if (!code.startsWith(HEAD)) {
            return null;
        }
        final Inflater opener = new Inflater(true);
        try {
            opener.setInput(Base64.getUrlDecoder().decode(code.substring(HEAD.length())));
            final ByteArrayOutputStream out = new ByteArrayOutputStream();
            final byte[] some = new byte[1024];
            while (!opener.finished()) {
                final int read = opener.inflate(some);
                if (read == 0 || out.size() + read > MOST_LETTERS) {
                    return null;
                }
                out.write(some, 0, read);
            }
            return Drawing.read(out.toString(StandardCharsets.UTF_8));
        } catch (final DataFormatException | IllegalArgumentException broken) {
            return null;
        } finally {
            opener.end();
        }
    }
}
