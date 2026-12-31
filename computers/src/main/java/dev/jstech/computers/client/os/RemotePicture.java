/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.live.RenderTargets;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * A remote session's picture at the rate its line carries (computers/docs/design/programs.md): the far screen is drawn
 * only as often as the session's frames come (60 a second over fibre, 2 over a telephone line), and between them the
 * last frame that came stays up, as a real remote picture does. A session through the WAN comes in fewer colours.
 *
 * <p>Each frame that comes is drawn into a target of the picture's own, never onto what the window is drawn on, and
 * the area it fills there is copied into a texture held until the next one. What is seen is always the frame held, so
 * a frame that has just come and one that stays up are the same picture at the same place: a picture copied off the
 * window instead had to guess where on it the area fell, and a window moved or scaled before it drew, or drawn for a
 * monitor's face in the world, was copied from somewhere else.
 */
public final class RemotePicture {

    /* Each picture's own textures, by a number of its own, so two sessions open at once never share one. */
    private final ResourceLocation heldName;
    private final ResourceLocation reducedName;
    /* What a frame is drawn into, the size of whatever the window is being drawn on. */
    @Nullable
    private TextureTarget drawn;
    @Nullable
    private TextureTarget held;
    @Nullable
    private DynamicTexture reduced;
    private boolean registered;
    private long lastFrameAt = Long.MIN_VALUE;
    private int heldW;
    private int heldH;
    /* How many frames came since the session began; what a test counts against the time it watched. */
    private int frames;

    /* The bits a colour channel keeps in a picture of fewer colours: 4096 colours, a 12-bit picture. */
    private static final int REDUCED_MASK = 0xF0;
    /* What a pixel keeps of a picture of fewer colours: its alpha whole, each channel to its top four bits. */
    private static final int REDUCED_KEEP = ~0 << 24 | REDUCED_MASK << 16 | REDUCED_MASK << 8 | REDUCED_MASK;
    private static final long MS_A_SECOND = 1000L;
    /* A viewport is read as its corner and its size. */
    private static final int VIEWPORT_VALUES = 4;
    private static int made;

    public RemotePicture() {
        made++;
        this.heldName = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "dynamic/remote_picture_" + made);
        this.reducedName = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                "dynamic/remote_picture_reduced_" + made);
    }

    /** How many frames have come so far. */
    public int frames() {
        return frames;
    }

    /**
     * Shows the far screen in the area {@code (x, y, w, h)} at {@code fps} frames a second: {@code live} draws it when
     * a frame is due, else the last frame stays up; {@code fewerColours} reduces each frame that comes.
     */
    public void paint(final GuiGraphics g, final int x, final int y, final int w, final int h, final int fps,
                      final boolean fewerColours, final Runnable live) {
        final long now = Util.getMillis();
        final boolean due = held == null || w != heldW || h != heldH
                || now - lastFrameAt >= MS_A_SECOND / Math.max(1, fps);
        if (due) {
            draw(g, x, y, w, h, fewerColours, live);
            lastFrameAt = now;
            heldW = w;
            heldH = h;
            frames++;
        }
        show(g, x, y, w, h, fewerColours);
    }

    /** Lets go of the frames held, when the session ends. */
    public void close() {
        final Minecraft mc = Minecraft.getInstance();
        if (registered) {
            mc.getTextureManager().release(heldName);
            registered = false;
        }
        if (held != null) {
            RenderTargets.release(held);
            held = null;
        }
        if (drawn != null) {
            RenderTargets.release(drawn);
            drawn = null;
        }
        if (reduced != null) {
            // The texture manager closes it as it lets it go.
            mc.getTextureManager().release(reducedName);
            reduced = null;
        }
    }

    /*
     * Draws a frame into the picture's own target and keeps the area it fills. The target is as large as what the
     * window is drawn on and is drawn into under the same view, pose and clip, so every pixel falls where it would
     * have on the window; what was bound, its viewport and its clip are put back whatever the drawing did.
     */
    private void draw(final GuiGraphics g, final int x, final int y, final int w, final int h,
                      final boolean fewerColours, final Runnable live) {
        final Minecraft mc = Minecraft.getInstance();
        // What the window has queued so far belongs on what it is drawn on, not in the frame.
        g.flush();
        final int[] bound = RenderTargets.bound();
        final int[] viewport = new int[VIEWPORT_VALUES];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        final int viewWidth = Math.max(1, viewport[2]);
        final int viewHeight = Math.max(1, viewport[3]);
        final int[] box = pixelsOf(g, x, y, w, h, viewWidth, viewHeight);
        try {
            final TextureTarget into = target(viewWidth, viewHeight);
            // Cleared whole: under the window's clip only the clipped part would be, and the rest keep an old depth.
            GlStateManager._disableScissorTest();
            into.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
            into.clear(Minecraft.ON_OSX);
            RenderTargets.rebind(bound);
            into.bindWrite(true);
            live.run();
            g.flush();
            keep(mc, into, box, fewerColours);
        } finally {
            RenderTargets.rebind(bound);
        }
    }

    /*
     * Where the area falls on what is drawn on, in its pixels, counted from its foot as its rows are: left, foot,
     * right and top. Read through everything a point drawn now goes through (the pose, the view and the projection),
     * so a window moved, scaled or shifted, on the game's window or on a monitor's own picture, is found where it is.
     */
    private static int[] pixelsOf(final GuiGraphics g, final int x, final int y, final int w, final int h,
                                  final int viewWidth, final int viewHeight) {
        final Matrix4f through = new Matrix4f(RenderSystem.getProjectionMatrix())
                .mul(RenderSystem.getModelViewMatrix()).mul(g.pose().last().pose());
        final Vector4f first = through.transform(new Vector4f(x, y, 0.0F, 1.0F));
        final Vector4f last = through.transform(new Vector4f(x + w, y + h, 0.0F, 1.0F));
        final float firstX = (first.x() / first.w() + 1.0F) / 2.0F * viewWidth;
        final float lastX = (last.x() / last.w() + 1.0F) / 2.0F * viewWidth;
        final float firstY = (first.y() / first.w() + 1.0F) / 2.0F * viewHeight;
        final float lastY = (last.y() / last.w() + 1.0F) / 2.0F * viewHeight;
        return new int[] {Math.round(Math.min(firstX, lastX)), Math.round(Math.min(firstY, lastY)),
            Math.round(Math.max(firstX, lastX)), Math.round(Math.max(firstY, lastY))};
    }

    /* Copies the area of the frame just drawn, upright, into the frame held; reduced too when asked. */
    private void keep(final Minecraft mc, final TextureTarget from, final int[] box, final boolean fewerColours) {
        final int pw = Math.max(1, box[2] - box[0]);
        final int ph = Math.max(1, box[3] - box[1]);
        if (held == null) {
            held = new TextureTarget(pw, ph, false, Minecraft.ON_OSX);
        } else if (held.width != pw || held.height != ph) {
            held.resize(pw, ph, Minecraft.ON_OSX);
        }
        register(mc);
        // The window's clip is where the area stands on the window; the frame held starts at its own corner.
        GlStateManager._disableScissorTest();
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, from.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, held.frameBufferId);
        // Copied upside down, so the frame held reads from its top as a window's pictures do.
        GlStateManager._glBlitFrameBuffer(box[0], box[1], box[2], box[3], 0, ph, pw, 0, GL11.GL_COLOR_BUFFER_BIT,
                GL11.GL_NEAREST);
        /*
         * What was drawn see-through left its own alpha behind, and the frame is laid over the window whole: it is
         * made solid, or the window would show through wherever the far screen's last stroke was see-through.
         */
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, held.frameBufferId);
        RenderSystem.colorMask(false, false, false, true);
        RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
        RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
        RenderSystem.colorMask(true, true, true, true);
        if (fewerColours) {
            reduce(mc, pw, ph);
        }
    }

    private TextureTarget target(final int width, final int height) {
        final TextureTarget had = drawn;
        if (had != null && had.width == width && had.height == height) {
            return had;
        }
        if (had != null) {
            RenderTargets.release(had);
        }
        final TextureTarget fresh = RenderTargets.make(width, height);
        drawn = fresh;
        return fresh;
    }

    /* The frame held, read back and brought down to fewer colours, as a WAN session's picture comes. */
    private void reduce(final Minecraft mc, final int pw, final int ph) {
        if (held == null) {
            return;
        }
        if (reduced == null || reduced.getPixels() == null || reduced.getPixels().getWidth() != pw
                || reduced.getPixels().getHeight() != ph) {
            if (reduced != null) {
                reduced.close();
            }
            reduced = new DynamicTexture(pw, ph, false);
            mc.getTextureManager().register(reducedName, reduced);
        }
        final NativeImage pixels = reduced.getPixels();
        held.bindRead();
        pixels.downloadTexture(0, false);
        held.unbindRead();
        for (int py = 0; py < ph; py++) {
            for (int px = 0; px < pw; px++) {
                pixels.setPixelRGBA(px, py, pixels.getPixelRGBA(px, py) & REDUCED_KEEP);
            }
        }
        reduced.upload();
    }

    private void show(final GuiGraphics g, final int x, final int y, final int w, final int h,
                      final boolean fewerColours) {
        g.blit(fewerColours && reduced != null ? reducedName : heldName, x, y, 0, 0, w, h, w, h);
    }

    private void register(final Minecraft mc) {
        if (!registered) {
            mc.getTextureManager().register(heldName, new HeldTexture());
            registered = true;
        }
    }

    /* The frame held as a texture a window draws by name. */
    private final class HeldTexture extends AbstractTexture {

        @Override
        public void load(final ResourceManager manager) {
            // Nothing to load: each frame is copied in as it comes.
        }

        @Override
        public int getId() {
            return held == null ? super.getId() : held.getColorTextureId();
        }

        @Override
        public void releaseId() {
            // The frame's texture is its target's, let go with the target.
        }
    }
}
