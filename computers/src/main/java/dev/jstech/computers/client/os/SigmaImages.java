/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestWallpaperImagePayload;
import dev.jstech.computers.os.fs.PixImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The pictures programs' image widgets show, read from the machine's disk once and kept: a picture is drawn every
 * frame, and asking the machine for its file that often would be absurd. A path that names no picture is asked for
 * again only every so often, for a file put there meanwhile.
 */
public final class SigmaImages {

    /* How long a picture that is not there is left before the machine is asked for it again, in milliseconds. */
    private static final long ASK_AGAIN_MS = 15_000L;
    /**
     * The pictures asked for, by the machine and the path, since two machines may each keep one under the same path:
     * empty while one is on its way, or when the path names no picture.
     */
    private static final Map<Asked, Held> PICTURES = new HashMap<>();

    private SigmaImages() {
    }

    /** The picture at that path, asking the machine for it the first time; empty while it is on its way or missing. */
    public static Optional<PixImage> get(final IHostAddress host, final String path) {
        if (path.isEmpty()) {
            return Optional.empty();
        }
        final Asked asked = new Asked(host, path);
        final Held held = PICTURES.get(asked);
        final long now = Util.getMillis();
        if (held != null && (held.image().isPresent() || now - held.askedAt() < ASK_AGAIN_MS)) {
            return held.image();
        }
        PICTURES.put(asked, new Held(Optional.empty(), now));
        PacketDistributor.sendToServer(new RequestWallpaperImagePayload(host, path));
        return Optional.empty();
    }

    /** Takes a picture the machine at {@code host} sent back, when one of the widgets asked it for it. */
    public static void accept(final IHostAddress host, final String path, final String content) {
        PICTURES.computeIfPresent(new Asked(host, path), (asked, held) -> new Held(content.isEmpty()
                ? Optional.empty() : Optional.ofNullable(PixImage.decode(content)), held.askedAt()));
    }

    /** Forgets every picture, for a world being left. */
    public static void clear() {
        PICTURES.clear();
    }

    /**
     * Draws a picture inside a rectangle, scaled by whole pixels where it fits and centred, a run of colour at a time;
     * a picture bigger than the rectangle is shown at its own size from its top left, clipped by the rectangle.
     */
    public static void paint(final GuiGraphics g, final PixImage image, final int x, final int y, final int w,
                             final int h) {
        final int scale = Math.max(1, Math.min(w / image.width(), h / image.height()));
        final int ox = x + Math.max(0, (w - image.width() * scale) / 2);
        final int oy = y + Math.max(0, (h - image.height() * scale) / 2);
        for (int row = 0; row < image.height(); row++) {
            final int sy = oy + row * scale;
            int runStart = -1;
            int runColour = 0;
            for (int column = 0; column <= image.width(); column++) {
                final int index = column < image.width() ? image.get(column, row) : 0;
                final int colour = column < image.width() && !PixImage.isTransparent(index)
                        ? PixImage.colourOf(index) : 0;
                if (colour == runColour) {
                    continue;
                }
                if (runStart >= 0 && runColour != 0) {
                    g.fill(ox + runStart * scale, sy, ox + column * scale, sy + scale, runColour);
                }
                runStart = column;
                runColour = colour;
            }
        }
    }

    /** A picture asked for: the machine it is on and where on its disk. */
    private record Asked(IHostAddress host, String path) {
    }

    /** What is held of a picture asked for: itself, or nothing yet, and when the machine was asked. */
    private record Held(Optional<PixImage> image, long askedAt) {
    }
}
