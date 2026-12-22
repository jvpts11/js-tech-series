/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import com.mojang.math.Axis;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableModel;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Where a portable held up stands in the player's view, and drawing it there: its face round its screen, at the size
 * the face was drawn, smaller only where the window has no room for it; upright, or on its side for a wide picture or
 * a video shown whole. A point of the window is told as one of its screen, whichever way it is held.
 */
final class PortableStand {

    private final PortableModel model;
    private final PortableFace face;
    private int left;
    private int top;
    private float scale = 1.0F;
    private boolean sideways;
    private int across;
    private int down;

    /* The room kept round the face, in the GUI's pixels. */
    private static final int MARGIN = 8;
    private static final float QUARTER = -90.0F;

    PortableStand(final PortableModel model) {
        this.model = model;
        this.face = PortableFace.of(model);
    }

    /** Whether what the device shows now is watched with it on its side, as its settings let it turn. */
    static boolean turns(final PortableModel model, @Nullable final MobileSession session, final MobileSetup setup) {
        return session != null && session.wide() && setup.on(MobileSetting.ROTATE)
                && model.screenHeight() > model.screenWidth();
    }

    /** Stands it in the middle of a view {@code width} by {@code height}, on its side when {@code turned}. */
    void fit(final int width, final int height, final boolean turned) {
        sideways = turned;
        across = width;
        down = height;
        final int w = turned ? face.height() : face.width();
        final int h = turned ? face.width() : face.height();
        scale = Math.min(1.0F, Math.min((float) (width - 2 * MARGIN) / w, (float) (height - 2 * MARGIN) / h));
        left = Math.round((width - w * scale) / 2.0F);
        top = Math.round((height - h * scale) / 2.0F);
    }

    /** Turns it, where it stands, when what it shows is watched the other way. */
    void turn(final boolean turned) {
        if (turned != sideways) {
            fit(across, down, turned);
        }
    }

    boolean sideways() {
        return sideways;
    }

    int left() {
        return left;
    }

    int top() {
        return top;
    }

    /** Where its foot is, down the view. */
    int foot() {
        return Math.round(top + (sideways ? face.width() : face.height()) * scale);
    }

    /** Where the point {@code x} pixels across its screen is, across the view. */
    double viewX(final double x) {
        return left + (glassX() + x) * scale;
    }

    double viewY(final double y) {
        return top + (glassY() + y) * scale;
    }

    /** Where the point {@code x} across the view is, across its screen. */
    double screenX(final double x) {
        return (x - left) / scale - glassX();
    }

    double screenY(final double y) {
        return (y - top) / scale - glassY();
    }

    /** What the button of its face at the point {@code (x, y)} of the view does, or null where there is none. */
    @Nullable
    MobileTap buttonAt(final double x, final double y) {
        final double fx = (x - left) / scale;
        final double fy = (y - top) / scale;
        return sideways ? face.buttonAt(face.width() - fy, fx) : face.buttonAt(fx, fy);
    }

    /**
     * Draws it: what its screen shows, the pointer at {@code (mouseX, mouseY)} of the view, or its empty battery when
     * {@code flat}; then its face round it. Returns the places of its screen that can be pressed.
     */
    List<MobileCanvas.Press> paint(final GuiGraphics g, final ItemStack stack, @Nullable final MobileSession session,
                                   final double mouseX, final double mouseY, final boolean flat) {
        g.pose().pushPose();
        g.pose().translate(left, top, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.pose().pushPose();
        g.pose().translate(glassX(), glassY(), 0.0F);
        final List<MobileCanvas.Press> presses;
        if (flat) {
            MobileDisplay.flat(g, model);
            presses = List.of();
        } else if (sideways && session != null) {
            presses = MobileDisplay.wide(g, stack, model, session, screenX(mouseX), screenY(mouseY));
        } else {
            presses = MobileDisplay.paint(g, stack, model, session, screenX(mouseX), screenY(mouseY));
        }
        g.pose().popPose();
        if (sideways) {
            // Turned to the left, its top at the left hand, as a telephone is.
            g.pose().translate(0.0F, face.width(), 0.0F);
            g.pose().mulPose(Axis.ZP.rotationDegrees(QUARTER));
        }
        g.blit(MobileArt.face(model), 0, 0, face.width(), face.height(), 0.0F, 0.0F, face.width() * 2,
                face.height() * 2, face.width() * 2, face.height() * 2);
        g.pose().popPose();
        return presses;
    }

    /** Has a video being taken of the screen of {@code device} take it, now that it is drawn. */
    void filmed(final GuiGraphics g, final UUID device) {
        if (CameraVideos.of(device) == null) {
            return;
        }
        g.flush();
        final double pixels = Minecraft.getInstance().getWindow().getGuiScale();
        CameraVideos.drawn(device, (int) Math.round(viewX(0) * pixels), (int) Math.round(viewY(0) * pixels),
                windowWidth(), windowHeight());
    }

    /** How wide its screen is on the window, in the window's own pixels. */
    int windowWidth() {
        return onWindow(sideways ? model.screenHeight() : model.screenWidth());
    }

    int windowHeight() {
        return onWindow(sideways ? model.screenWidth() : model.screenHeight());
    }

    private int onWindow(final int length) {
        return (int) Math.round(length * scale * Minecraft.getInstance().getWindow().getGuiScale());
    }

    private int glassX() {
        return sideways ? face.screenY() : face.screenX();
    }

    private int glassY() {
        return sideways ? face.width() - face.screenX() - model.screenWidth() : face.screenY();
    }
}
