/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.video;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.jstech.core.client.live.RenderTargets;
import dev.jstech.core.video.VideoFrame;
import dev.jstech.core.video.VideoShape;
import java.nio.ByteBuffer;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;

/**
 * Brings pictures from the graphics card as a video keeps them without the game waiting for any: one is asked for in
 * one frame and read in a later one, once the card says it is there. Pictures it has no room to ask for are left out.
 */
final class FrameTaker implements AutoCloseable {

    /* How many may be on their way at once: a card runs a frame or two behind the game. */
    private static final int ON_THEIR_WAY = 4;
    /* How long the last ones are waited for, in nanoseconds: a card that takes longer has stopped. */
    private static final long LONGEST_WAIT = 250_000_000L;

    private final VideoShape shape;
    private final int bytes;
    private final TextureTarget packed;
    private final int[] buffers = new int[ON_THEIR_WAY];
    private final long[] fences = new long[ON_THEIR_WAY];
    private final long[] times = new long[ON_THEIR_WAY];
    private int asked;
    private int read;

    /** @param shape what the pictures are taken as; its width is a multiple of eight */
    FrameTaker(final VideoShape shape) {
        if (shape.width() % 8 != 0) {
            throw new IllegalArgumentException("a picture " + shape.width() + " wide is not taken in whole steps");
        }
        this.shape = shape;
        this.bytes = shape.width() * shape.height() * 3 / 2;
        this.packed = RenderTargets.make(shape.width() / 4, shape.height() * 3 / 2);
        for (int n = 0; n < ON_THEIR_WAY; n++) {
            buffers[n] = GL15.glGenBuffers();
            GlStateManager._glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, buffers[n]);
            GL15.glBufferData(GL21.GL_PIXEL_PACK_BUFFER, bytes, GL15.GL_STREAM_READ);
        }
        GlStateManager._glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, 0);
    }

    /** Asks for {@code source} as the picture of the time {@code at}; says whether there was room to ask. */
    boolean ask(final VideoSource source, final long at) {
        final ShaderInstance shader = VideoShaders.take();
        if (shader == null || asked - read >= ON_THEIR_WAY) {
            return false;
        }
        final int[] bound = RenderTargets.bound();
        GlStateManager._disableScissorTest();
        packed.bindWrite(true);
        shader.safeGetUniform("Part").set(source.left(), source.top(), source.right(), source.foot());
        shader.safeGetUniform("Size").set((float) shape.width(), (float) shape.height());
        shader.safeGetUniform("Spread").set(source.across() > shape.width() ? 0.25F : 0.0F);
        RenderSystem.setShaderTexture(0, source.texture());
        // Between its pixels it is read as their mix, which the game does not read its own picture by.
        GlStateManager._bindTexture(source.texture());
        final int smaller = GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER);
        final int larger = GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        VideoShaders.fill(shader);
        GlStateManager._bindTexture(source.texture());
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, smaller);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, larger);
        final int slot = asked % ON_THEIR_WAY;
        GlStateManager._glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, buffers[slot]);
        GlStateManager._pixelStore(GL11.GL_PACK_ALIGNMENT, 4);
        GlStateManager._pixelStore(GL11.GL_PACK_ROW_LENGTH, 0);
        GL11.glReadPixels(0, 0, packed.width, packed.height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, 0L);
        GlStateManager._glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, 0);
        fences[slot] = GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE, 0);
        times[slot] = at;
        asked++;
        RenderTargets.rebind(bound);
        return true;
    }

    /**
     * Hands over every picture that has come, oldest first, each written into one of {@code empty}'s; where that has
     * none, the picture is dropped and handed over as null. When {@code all}, those not come yet are waited for.
     */
    void come(final Supplier<VideoFrame> empty, final BiConsumer<VideoFrame, Long> ready, final boolean all) {
        while (read < asked) {
            final int slot = read % ON_THEIR_WAY;
            final int state = GL32.glClientWaitSync(fences[slot], GL32.GL_SYNC_FLUSH_COMMANDS_BIT,
                    all ? LONGEST_WAIT : 0L);
            if (state != GL32.GL_ALREADY_SIGNALED && state != GL32.GL_CONDITION_SATISFIED) {
                return;
            }
            GL32.glDeleteSync(fences[slot]);
            fences[slot] = 0L;
            read++;
            final VideoFrame frame = empty.get();
            if (frame != null) {
                copy(buffers[slot], frame);
            }
            ready.accept(frame, times[slot]);
        }
    }

    @Override
    public void close() {
        for (int n = 0; n < ON_THEIR_WAY; n++) {
            if (fences[n] != 0L) {
                GL32.glDeleteSync(fences[n]);
                fences[n] = 0L;
            }
            GlStateManager._glDeleteBuffers(buffers[n]);
        }
        read = asked;
        RenderTargets.release(packed);
    }

    private void copy(final int buffer, final VideoFrame frame) {
        GlStateManager._glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, buffer);
        final ByteBuffer from = GL30.glMapBufferRange(GL21.GL_PIXEL_PACK_BUFFER, 0L, bytes, GL30.GL_MAP_READ_BIT);
        if (from != null) {
            final int width = shape.width();
            final int height = shape.height();
            for (int y = 0; y < height; y++) {
                from.get(y * width, frame.luma(), y * frame.stride(), width);
            }
            final int half = width / 2;
            for (int y = 0; y < height / 2; y++) {
                final int at = (height + y) * width;
                from.get(at, frame.blue(), y * frame.stride() / 2, half);
                from.get(at + half, frame.red(), y * frame.stride() / 2, half);
            }
            GL15.glUnmapBuffer(GL21.GL_PIXEL_PACK_BUFFER);
            frame.pad();
        }
        GlStateManager._glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, 0);
    }
}
