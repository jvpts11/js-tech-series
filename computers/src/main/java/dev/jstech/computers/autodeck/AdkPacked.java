/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

/**
 * A drawing packed to travel from the window to the machine: its blocks and its cells in a compact binary form,
 * compressed, as large as a drawing gets whichever way it lies (a wall along z is as small as one along x), and cut
 * into parts that each fit a packet. Unpacking takes every cell or nothing: the count it was told must match, a cell
 * outside the drawing space or of a kind it does not list refuses the whole drawing, and what it inflates is capped,
 * so a broken or forged packet never lands half a drawing or floods the server.
 *
 * <p>Pure: no part of the game.
 */
public final class AdkPacked {

    /** The most bytes one part carries, well inside a packet from the client. */
    public static final int PART = 30_000;
    /** The most parts a drawing travels in. */
    public static final int MOST_PARTS = 16;
    private static final int VERSION = 1;
    /* The most a packed drawing may inflate to: every cell at its widest, its names and its view, with room left. */
    private static final int MOST_INFLATED = 1 << 20;

    private AdkPacked() {
    }

    /** {@code drawing} packed: its name, layer, view, blocks and cells, compressed. */
    public static byte[] pack(final AdkDrawing drawing) {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(new DeflaterOutputStream(bytes))) {
            out.writeByte(VERSION);
            out.writeUTF(drawing.name());
            out.writeShort(drawing.layer());
            out.writeByte((drawing.hideAbove() ? 1 : 0) | (drawing.ghostBelow() ? 2 : 0));
            out.writeUTF(drawing.view());
            out.writeShort(drawing.blocks().size());
            for (final String block : drawing.blocks()) {
                out.writeUTF(block);
            }
            final TreeMap<Integer, Integer> cells = new TreeMap<>(drawing.cells());
            out.writeInt(cells.size());
            // Each cell as how far its key is past the last one's, which is small along any line of cells.
            int last = 0;
            for (final Map.Entry<Integer, Integer> cell : cells.entrySet()) {
                writeVarInt(out, cell.getKey() - last);
                out.writeByte(cell.getValue());
                last = cell.getKey();
            }
        } catch (final IOException never) {
            throw new IllegalStateException(never);
        }
        return bytes.toByteArray();
    }

    /** {@code packed} cut into parts of at most {@link #PART} bytes, in order. */
    public static List<byte[]> parts(final byte[] packed) {
        final List<byte[]> parts = new ArrayList<>();
        for (int at = 0; at < packed.length; at += PART) {
            final byte[] part = new byte[Math.min(PART, packed.length - at)];
            System.arraycopy(packed, at, part, 0, part.length);
            parts.add(part);
        }
        if (parts.isEmpty()) {
            parts.add(new byte[0]);
        }
        return List.copyOf(parts);
    }

    /**
     * The drawing {@code packed} holds, which must have exactly {@code cells} cells; nothing when it is broken, holds
     * another count, a cell outside the drawing space, a kind it does not list, or more than a drawing holds.
     */
    public static Optional<AdkDrawing> unpack(final byte[] packed, final int cells) {
        if (cells < 0 || cells > AdkDrawing.MOST_BLOCKS) {
            return Optional.empty();
        }
        try (DataInputStream in = new DataInputStream(new Capped(new InflaterInputStream(
                new ByteArrayInputStream(packed)), MOST_INFLATED))) {
            if (in.readUnsignedByte() != VERSION) {
                return Optional.empty();
            }
            final AdkDrawing drawing = new AdkDrawing(in.readUTF());
            drawing.layer(in.readShort());
            final int flags = in.readUnsignedByte();
            drawing.hideAbove((flags & 1) != 0);
            drawing.ghostBelow((flags & 2) != 0);
            drawing.view(in.readUTF());
            final int kinds = in.readUnsignedShort();
            if (kinds > AdkDrawing.MOST_KINDS) {
                return Optional.empty();
            }
            final List<String> blocks = new ArrayList<>(kinds);
            for (int i = 0; i < kinds; i++) {
                blocks.add(in.readUTF());
            }
            if (in.readInt() != cells) {
                return Optional.empty();
            }
            drawing.begin();
            int key = 0;
            for (int i = 0; i < cells; i++) {
                key += readVarInt(in);
                final int kind = in.readUnsignedByte();
                final int x = AdkDrawing.xOf(key);
                final int y = AdkDrawing.yOf(key);
                final int z = AdkDrawing.zOf(key);
                if (kind >= blocks.size() || !AdkDrawing.inside(x, y, z) || AdkDrawing.key(x, y, z) != key
                        || !drawing.put(x, y, z, blocks.get(kind))) {
                    return Optional.empty();
                }
            }
            drawing.end();
            return drawing.count() == cells ? Optional.of(drawing.copy()) : Optional.empty();
        } catch (final IOException | IllegalArgumentException wrong) {
            return Optional.empty();
        }
    }

    private static void writeVarInt(final DataOutputStream out, final int value) throws IOException {
        int left = value;
        while ((left & ~0x7F) != 0) {
            out.writeByte((left & 0x7F) | 0x80);
            left >>>= 7;
        }
        out.writeByte(left);
    }

    private static int readVarInt(final DataInputStream in) throws IOException {
        int value = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            final int b = in.readUnsignedByte();
            value |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return value;
            }
        }
        throw new IOException();
    }

    /* A stream that stops with an error once it has given {@code most} bytes, so nothing inflates without end. */
    private static final class Capped extends InputStream {

        private final InputStream inner;
        private final int most;
        private int read;

        Capped(final InputStream inner, final int most) {
            this.inner = inner;
            this.most = most;
        }

        @Override
        public int read() throws IOException {
            if (read >= most) {
                throw new IOException();
            }
            final int b = inner.read();
            if (b >= 0) {
                read++;
            }
            return b;
        }

        @Override
        public int read(final byte[] into, final int off, final int len) throws IOException {
            if (read >= most) {
                throw new IOException();
            }
            final int got = inner.read(into, off, Math.min(len, most - read));
            if (got > 0) {
                read += got;
            }
            return got;
        }

        @Override
        public void close() throws IOException {
            inner.close();
        }
    }
}
