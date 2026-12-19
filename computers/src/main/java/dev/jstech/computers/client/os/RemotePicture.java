/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.JsComputers;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * A remote session's picture at the rate its line carries (computers/docs/design/programs.md): the far screen is drawn
 * only as often as the session's frames come (60 a second over fibre, 2 over a telephone line), and between them the
 * last frame that came stays up, as a real remote picture does. A session through the WAN comes in fewer colours.
 *
 * <p>The frame that came is copied off the screen as it is drawn, a texture held until the next one.
 */
final class RemotePicture {

    /* Each picture's own textures, by a number of its own, so two sessions open at once never share one. */
    private final ResourceLocation heldName;
    private final ResourceLocation reducedName;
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
    private static int made;

    RemotePicture() {
        made++;
        this.heldName = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "dynamic/remote_picture_" + made);
        this.reducedName = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                "dynamic/remote_picture_reduced_" + made);
    }

    /** How many frames have come so far. */
    int frames() {
        return frames;
    }

    /**
     * Shows the far screen in the area {@code (x, y, w, h)} at {@code fps} frames a second: {@code live} draws it when
     * a frame is due, else the last frame stays up; {@code fewerColours} reduces each frame that comes.
     */
    void paint(final GuiGraphics g, final int x, final int y, final int w, final int h, final int fps,
               final boolean fewerColours, final Runnable live) {
        final long now = Util.getMillis();
        final boolean due = held == null || w != heldW || h != heldH
                || now - lastFrameAt >= MS_A_SECOND / Math.max(1, fps);
        if (!due) {
            show(g, x, y, w, h, fewerColours);
            return;
        }
        live.run();
        g.flush();
        capture(x, y, w, h, fewerColours);
        lastFrameAt = now;
        heldW = w;
        heldH = h;
        frames++;
        if (fewerColours) {
            // A frame of fewer colours is seen as it came: reduced, over what was just drawn.
            show(g, x, y, w, h, true);
        }
    }

    /** Lets go of the frames held, when the session ends. */
    void close() {
        final Minecraft mc = Minecraft.getInstance();
        if (registered) {
            mc.getTextureManager().release(heldName);
            registered = false;
        }
        if (held != null) {
            held.destroyBuffers();
            held = null;
        }
        if (reduced != null) {
            // The texture manager closes it as it lets it go.
            mc.getTextureManager().release(reducedName);
            reduced = null;
        }
    }

    /* Copies the area just drawn off the screen, upright, into the frame held; reduced too when asked. */
    private void capture(final int x, final int y, final int w, final int h, final boolean fewerColours) {
        final Minecraft mc = Minecraft.getInstance();
        final RenderTarget main = mc.getMainRenderTarget();
        final double scale = mc.getWindow().getGuiScale();
        final int pw = Math.max(1, (int) Math.round(w * scale));
        final int ph = Math.max(1, (int) Math.round(h * scale));
        final int px = (int) Math.round(x * scale);
        // The screen's rows count up from its foot, a window's down from its top.
        final int py = main.height - (int) Math.round(y * scale) - ph;
        if (held == null) {
            held = new TextureTarget(pw, ph, false, Minecraft.ON_OSX);
        } else if (held.width != pw || held.height != ph) {
            held.resize(pw, ph, Minecraft.ON_OSX);
        }
        register(mc);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, held.frameBufferId);
        // Copied upside down, so the frame held reads from its top as a window's pictures do.
        GlStateManager._glBlitFrameBuffer(px, py, px + pw, py + ph, 0, ph, pw, 0, GL11.GL_COLOR_BUFFER_BIT,
                GL11.GL_NEAREST);
        main.bindWrite(false);
        if (fewerColours) {
            reduce(mc, pw, ph);
        }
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
