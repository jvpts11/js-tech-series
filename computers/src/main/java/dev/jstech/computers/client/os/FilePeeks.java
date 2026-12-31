/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.os.autopilot.FileWords;
import dev.jstech.computers.os.fs.ColourPicture;
import dev.jstech.core.text.Text;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What the Explorer of Frames 12 shows of a file without opening it: the picture that is in it, small, and what
 * Autopilot says of it. A file is read once, when it is first looked at, and again when its size says it changed; the
 * pictures of the last ones looked at are kept and the older let go of.
 */
final class FilePeeks implements CodeFileReplies.IReader {

    /** What was looked at, the last looked at last. */
    private final Map<Asked, Peek> peeks = new LinkedHashMap<>(16, 0.75F, true);
    private final IHostAddress host;

    /* How many files are kept, and how many are waited for at once. */
    private static final int KEPT = 64;
    private static final int AT_ONCE = 4;
    private static final long ASK_AGAIN_MS = 8_000L;

    FilePeeks(final IHostAddress host) {
        this.host = host;
    }

    /** What is in that file, or null while it is on its way. */
    @Nullable
    Peek of(final String path, final long weight) {
        final Asked asked = new Asked(path, weight);
        final Peek held = this.peeks.get(asked);
        final long now = Util.getMillis();
        if (held != null && (held.told() || now - held.askedAt() < ASK_AGAIN_MS)) {
            return held.told() ? held : null;
        }
        if (held == null && this.peeks.values().stream().filter(peek -> !peek.told()
                && now - peek.askedAt() < ASK_AGAIN_MS).count() >= AT_ONCE) {
            return null;
        }
        this.keep(asked, new Peek(null, Text.EMPTY, now));
        CodeFileReplies.expectContent(this, path);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, path));
        return null;
    }

    @Override
    public void onContent(final String path, final String content, final boolean exists) {
        this.told(path, exists && ColourPicture.is(content) ? ColourPicture.decode(content) : null,
                exists ? FileWords.of(path, content) : Text.EMPTY);
    }

    @Override
    public void onContentTooLarge(final String path) {
        this.told(path, null, FileWords.TOO_LARGE.text());
    }

    /** Lets go of every picture, for a window that closes. */
    void release() {
        this.peeks.values().forEach(Peek::release);
        this.peeks.clear();
        CodeFileReplies.forget(this);
    }

    /* Every size of that file asked for is answered: the last one asked is the one that is there. */
    private void told(final String path, @Nullable final ColourPicture picture, final Text words) {
        Asked waiting = null;
        for (final Map.Entry<Asked, Peek> held : this.peeks.entrySet()) {
            if (held.getKey().path().equals(path) && !held.getValue().told()) {
                waiting = held.getKey();
            }
        }
        if (waiting != null) {
            this.keep(waiting, new Peek(picture == null ? null : PixTexture.of(picture),
                    words == Text.EMPTY ? FileWords.CANNOT_READ.text() : words, 0));
        }
    }

    private void keep(final Asked asked, final Peek peek) {
        final Peek before = this.peeks.put(asked, peek);
        if (before != null) {
            before.release();
        }
        final Iterator<Peek> oldest = this.peeks.values().iterator();
        while (this.peeks.size() > KEPT && oldest.hasNext()) {
            oldest.next().release();
            oldest.remove();
        }
    }

    /** A file by where it is and how large it was then. */
    private record Asked(String path, long weight) {
    }

    /**
     * What is in a file.
     *
     * @param picture its picture, or null for a file that is none
     * @param words   what Autopilot says of it, empty while it has not been read
     * @param askedAt when the machine was asked for it
     */
    record Peek(@Nullable PixTexture picture, Text words, long askedAt) {

        boolean told() {
            return this.words != Text.EMPTY;
        }

        /** Draws the picture whole in a box, as large as fits it, in the middle. */
        void draw(final GuiGraphics g, final float x, final float y, final float w, final float h) {
            if (this.picture == null) {
                return;
            }
            final float scale = Math.min(w / this.picture.width(), h / this.picture.height());
            g.pose().pushPose();
            g.pose().translate(x + (w - this.picture.width() * scale) / 2, y + (h - this.picture.height() * scale) / 2,
                    0.0F);
            g.pose().scale(scale, scale, 1.0F);
            this.picture.draw(g, 0, 0, this.picture.width(), this.picture.height());
            g.pose().popPose();
        }

        private void release() {
            if (this.picture != null) {
                this.picture.release();
            }
        }
    }
}
