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
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.jstech.core.JsCore;
import dev.jstech.core.client.live.RenderTargets;
import dev.jstech.core.video.VideoFrame;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

/**
 * A video's picture as a texture screens draw by name, its top row first as every texture's is. It is kept at every
 * smaller size too, so a large video shown small on a telephone does not shimmer. Used and let go on the game's thread.
 */
public final class VideoTexture implements AutoCloseable {

    private static long made;

    private final ResourceLocation name;
    private final int[] planes = new int[3];
    private int width;
    private int height;
    private int stride;
    @Nullable
    private TextureTarget target;
    @Nullable
    private ByteBuffer carried;

    public VideoTexture() {
        this.name = ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "video/" + made++);
        Minecraft.getInstance().getTextureManager().register(name, new Shown());
    }

    /** The name to draw it by; there is nothing to draw until {@link #ready()}. */
    public ResourceLocation name() {
        return name;
    }

    /** Whether it has a picture. */
    public boolean ready() {
        return target != null;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** Shows {@code frame} from now on. */
    public void show(final VideoFrame frame) {
        final ShaderInstance shader = VideoShaders.show();
        if (shader == null) {
            return;
        }
        fit(frame);
        carry(planes[0], frame.luma(), frame.stride(), frame.rows());
        carry(planes[1], frame.blue(), frame.stride() / 2, frame.rows() / 2);
        carry(planes[2], frame.red(), frame.stride() / 2, frame.rows() / 2);
        final int[] bound = RenderTargets.bound();
        GlStateManager._disableScissorTest();
        target.bindWrite(true);
        // The planes are padded to whole blocks, and only the picture's own part of them is shown.
        GlStateManager._viewport(0, 0, stride, frame.rows());
        for (int n = 0; n < planes.length; n++) {
            RenderSystem.setShaderTexture(n, planes[n]);
        }
        VideoShaders.fill(shader);
        GlStateManager._bindTexture(target.getColorTextureId());
        GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
        GlStateManager._bindTexture(0);
        RenderTargets.rebind(bound);
    }

    @Override
    public void close() {
        Minecraft.getInstance().getTextureManager().release(name);
        letGo();
    }

    /* Makes what it is drawn through of the picture's size, once, and again when the size changes. */
    private void fit(final VideoFrame frame) {
        if (target != null && width == frame.width() && height == frame.height()) {
            return;
        }
        letGo();
        width = frame.width();
        height = frame.height();
        stride = frame.stride();
        target = RenderTargets.make(width, height);
        GlStateManager._bindTexture(target.getColorTextureId());
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        for (int n = 0; n < planes.length; n++) {
            planes[n] = TextureUtil.generateTextureId();
            GlStateManager._bindTexture(planes[n]);
            final int part = n == 0 ? 1 : 2;
            GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_R8, frame.stride() / part, frame.rows() / part,
                    0, GL11.GL_RED, GL11.GL_UNSIGNED_BYTE, null);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        }
        GlStateManager._bindTexture(0);
        carried = MemoryUtil.memAlloc(frame.luma().length);
    }

    private void carry(final int texture, final byte[] plane, final int across, final int rows) {
        carried.clear();
        carried.put(plane).flip();
        GlStateManager._bindTexture(texture);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 1);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, across, rows, GL11.GL_RED, GL11.GL_UNSIGNED_BYTE, carried);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 4);
    }

    private void letGo() {
        if (target == null) {
            return;
        }
        RenderTargets.release(target);
        target = null;
        for (final int plane : planes) {
            TextureUtil.releaseTextureId(plane);
        }
        MemoryUtil.memFree(carried);
        carried = null;
    }

    /* The picture's texture, under a name the screens can draw. */
    private final class Shown extends AbstractTexture {

        @Override
        public void load(final ResourceManager manager) {
            // Nothing to load: its pictures are drawn in as the video plays.
        }

        @Override
        public int getId() {
            return target == null ? super.getId() : target.getColorTextureId();
        }

        @Override
        public void releaseId() {
            // The texture is its target's, let go with it.
            super.releaseId();
        }
    }
}
