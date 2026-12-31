/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.platform.Window;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.PointerShape;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.motion.MotionKinds;
import dev.jstech.core.motion.MotionSpec;
import dev.jstech.core.motion.Rhythm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

/**
 * The pointer a desktop draws over the monitor's glass, in its own system's cursors: Frames 95's arrow and hourglass,
 * Frames XP's with the sand falling, the Aero ring of Frames 11, the X core cursors of CDE, GNOME 1 and KDE 2 and 3,
 * Plasma's Breeze, GNOME's Adwaita and Cinnamon's DMZ-White. Each comes out the size of the computer's own pointer:
 * one texel to one pixel of the game's window at the display's scale, however large the desktop is drawn.
 *
 * <p>The pointer is busy while the program in front waits on the machine; it works, with clicks still going through,
 * while a program starts or a copy runs, and is busy instead on a system that had no such pointer; on KDE a program
 * starting bounces its icon beside the arrow. How fast each turns is in the system's motion profile, and with motion
 * reduced each stands in its first picture.
 */
final class DesktopPointers {

    private final DesktopState desktop;

    /* The double arrows of the X core cursors, which every early Unix desktop pointed with. */
    private static final Sizes X_SIZES = sizes("x", 17, 9, 13, 0);
    private static final Set FRAMES_95 = new Set(art("frames_95_arrow", 12, 19, 1, 0, 0),
            art("frames_95_busy", 13, 20, 1, 6, 10), art("frames_95_working", 20, 22, 1, 0, 0), null, null,
            sizes("frames_95", 21, 9, 17, 0));
    private static final Set FRAMES_XP = new Set(art("frames_xp_arrow", 15, 22, 1, 0, 0),
            art("frames_xp_busy", 25, 25, 16, 12, 12), art("frames_xp_working", 22, 24, 16, 0, 0), null, null,
            sizes("frames_xp", 21, 9, 17, 3));
    private static final Set AERO = new Set(art("frames_aero_arrow", 15, 22, 1, 0, 0),
            art("frames_aero_busy", 16, 16, 18, 8, 8), art("frames_aero_working", 22, 24, 18, 0, 0), null, null,
            sizes("frames_aero", 21, 9, 17, 3));
    private static final Set CDE = new Set(art("cde_arrow", 10, 16, 1, 0, 0), art("cde_busy", 16, 16, 1, 8, 8),
            null, null, null, X_SIZES);
    private static final Set GNOME1 = new Set(art("gnome1_arrow", 10, 16, 1, 0, 0),
            art("gnome1_busy", 16, 16, 1, 8, 8), null, null, null, X_SIZES);
    private static final Set KDE2 = new Set(art("kde2_arrow", 10, 16, 1, 0, 0), art("kde2_busy", 16, 16, 1, 8, 8),
            null, art("kde2_launch", 24, 26, 12, 0, 0), null, X_SIZES);
    private static final Set PLASMA = new Set(art("plasma_arrow", 15, 22, 1, 0, 0),
            art("plasma_busy", 14, 14, 18, 7, 7), art("plasma_working", 22, 24, 18, 0, 0),
            art("plasma_launch", 24, 26, 12, 0, 0), null, sizes("plasma", 19, 10, 15, 3));
    private static final Set GNOME = new Set(art("gnome_arrow", 15, 22, 1, 0, 0),
            art("gnome_busy", 14, 14, 16, 7, 7), art("gnome_working", 22, 24, 16, 0, 0), null, null,
            sizes("gnome", 19, 10, 15, 3));
    private static final Set CINNAMON = new Set(art("cinnamon_arrow", 15, 22, 1, 0, 0),
            art("cinnamon_busy", 14, 14, 8, 7, 7), art("cinnamon_working", 22, 24, 8, 0, 0), null, null,
            sizes("cinnamon", 19, 10, 15, 3));
    /*
     * Quince's black arrow with its white edge on every one of its systems, its I-beam over text and its pointing hand
     * over a link: the watch on the classic two; the spinning disc after them, with the open hand over what can be
     * dragged about and the closed one while it is.
     */
    private static final Art QUINCE_ARROW = art("quince_arrow", 11, 17, 1, 0, 0);
    private static final Art QUINCE_IBEAM = art("quince_ibeam", 7, 15, 1, 3, 7);
    private static final Art QUINCE_HAND = art("quince_hand", 16, 17, 1, 5, 0);
    private static final Sizes QUINCE_SIZES = sizes("quince", 17, 9, 13, 0);
    private static final Set QUINCE_CLASSIC = new Set(QUINCE_ARROW, art("quince_watch", 9, 10, 1, 4, 5), null, null,
            new Shapes(QUINCE_IBEAM, QUINCE_HAND, null, null), QUINCE_SIZES);
    private static final Set QUINCE_X = new Set(QUINCE_ARROW, art("quince_spin", 16, 16, 8, 8, 8), null, null,
            new Shapes(QUINCE_IBEAM, QUINCE_HAND, art("quince_open_hand", 16, 16, 1, 8, 8),
                    art("quince_closed_hand", 15, 16, 1, 8, 8)), QUINCE_SIZES);

    DesktopPointers(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** What the pointer shows this frame. */
    State state() {
        if (desktop.frontWaiting()) {
            return State.BUSY;
        }
        final Set set = set();
        if (desktop.starting() && set.launch() != null) {
            return State.LAUNCH;
        }
        if (desktop.starting() || desktop.copying()) {
            return set.working() != null ? State.WORKING : State.BUSY;
        }
        // The shape what is under it asked for, where the system has a pointer for it; its arrow where it has none.
        final State shaped = switch (PointerShape.asked()) {
            case TEXT -> State.TEXT;
            case LINK -> State.LINK;
            case GRAB -> State.GRAB;
            case GRABBING -> State.GRABBING;
            case SIZE_ACROSS -> State.SIZE_ACROSS;
            case SIZE_UPRIGHT -> State.SIZE_UPRIGHT;
            case SIZE_FALLING -> State.SIZE_FALLING;
            case SIZE_RISING -> State.SIZE_RISING;
            case ARROW -> State.ARROW;
        };
        return set.shaped(shaped) != null ? shaped : State.ARROW;
    }

    /**
     * Draws the pointer with its hot spot at the desktop point ({@code x}, {@code y}), which may fall between two
     * desktop pixels: it lands on the nearest pixel of the window, so it moves as finely as the mouse does.
     */
    void draw(final GuiGraphics g, final double x, final double y) {
        final State state = state();
        final Set set = set();
        final Art art = switch (state) {
            case BUSY -> set.busy();
            case WORKING -> set.working() != null ? set.working() : set.busy();
            case LAUNCH -> set.launch() != null ? set.launch() : set.busy();
            case ARROW -> set.arrow();
            default -> set.shaped(state) != null ? set.shaped(state) : set.arrow();
        };
        final int frame = art.frames() > 1 ? frame(state, art) : 0;
        final Window window = Minecraft.getInstance().getWindow();
        final double guiScale = window.getGuiScale();
        // The size of the computer's own pointer: whole pixels of the window to a texel, at the display's own scale.
        final float texel = (float) (pixelsPerTexel(window) / (guiScale * desktop.view().scale()));
        /*
         * The tip lands on a whole pixel of the window. Between two, every column of the picture was sampled off its
         * texel's middle, and some came out twice and some not at all: the pointer looked chewed.
         */
        final Matrix4f pose = g.pose().last().pose();
        final float atX = (float) (pose.m00() * x + pose.m30());
        final float atY = (float) (pose.m11() * y + pose.m31());
        final float snapX = (float) ((Math.round(atX * guiScale) / guiScale - atX) / pose.m00());
        final float snapY = (float) ((Math.round(atY * guiScale) / guiScale - atY) / pose.m11());
        g.pose().pushPose();
        g.pose().translate((float) x + snapX, (float) y + snapY, 0);
        g.pose().scale(texel, texel, 1);
        Draw.blended(() -> g.blit(art.texture(), -art.hotX(), -art.hotY(), frame * art.w(), 0, art.w(), art.h(),
                art.frames() * art.w(), art.h()));
        g.pose().popPose();
    }

    /*
     * How many pixels of the game's window a texel of the pointer takes: the display's scale (125 or 150 percent on
     * Windows), which is the size the system's own pointer is drawn at, rounded to whole pixels. A texel of one and a
     * quarter pixels drew some of the picture's columns once and some twice.
     */
    private static int pixelsPerTexel(final Window window) {
        final float[] scaleX = new float[1];
        final float[] scaleY = new float[1];
        GLFW.glfwGetWindowContentScale(window.getWindow(), scaleX, scaleY);
        final float display = scaleX[0] > 0.0F ? scaleX[0] : 1.0F;
        return Math.max(1, Math.round(display));
    }

    /* The picture a turning pointer stands at, by the system's own pace. */
    private int frame(final State state, final Art art) {
        final String kind = switch (state) {
            case WORKING -> MotionKinds.POINTER_WORKING;
            case LAUNCH -> MotionKinds.POINTER_LAUNCH;
            default -> MotionKinds.POINTER_BUSY;
        };
        final MotionSpec spec = desktop.motion().ongoing(kind);
        return Math.min(art.frames() - 1, Rhythm.frame(spec, MotionClock.loopMs()));
    }

    /* This desktop's cursors, by the look of its system and its generation. */
    private Set set() {
        final boolean period = desktop.periodPanel();
        // A system whose pointers were deleted points with the plainest set there is.
        if (desktop.lacks(SystemTree.Role.CURSOR)) {
            return PLASMA;
        }
        return switch (desktop.panelStyle()) {
            case FRAMES_95 -> FRAMES_95;
            case FRAMES_XP -> FRAMES_XP;
            // The Aero pointers came with 7 and stayed through 10 and 11.
            case FRAMES_7, FRAMES_10, FRAMES_11 -> AERO;
            // A player's desktop draws no pointers of its own, so it points with the plainest of today's.
            case KDE, PLAYER -> period ? KDE2 : PLASMA;
            case GNOME -> period ? GNOME1 : GNOME;
            // Droidix and ChromoOS point with the plain arrow GNOME's is drawn like.
            case DROIDIX, CHROMO -> GNOME;
            case CINNAMON -> CINNAMON;
            // OpenWindows pointed with the same X arrow CDE did after it.
            case CDE, OPEN_LOOK, CTWM -> CDE;
            case QUINCE_CLASSIC -> QUINCE_CLASSIC;
            case QUINCE_X -> QUINCE_X;
        };
    }

    private static Art art(final String name, final int w, final int h, final int frames, final int hotX,
                           final int hotY) {
        return new Art(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/cursor/" + name + ".png"),
                w, h, frames, hotX, hotY);
    }

    /*
     * A system's double arrows: the one that goes across is {@code across} by {@code deep}, the one upright the same
     * turned, the two slanted {@code slant} each way, and all of them {@code shade} more for the shadow under them.
     */
    private static Sizes sizes(final String system, final int across, final int deep, final int slant,
                               final int shade) {
        return new Sizes(
                art(system + "_size_we", across + shade, deep + shade, 1, across / 2, deep / 2),
                art(system + "_size_ns", deep + shade, across + shade, 1, deep / 2, across / 2),
                art(system + "_size_nwse", slant + shade, slant + shade, 1, slant / 2, slant / 2),
                art(system + "_size_nesw", slant + shade, slant + shade, 1, slant / 2, slant / 2));
    }

    /** What the pointer shows. */
    enum State {
        ARROW, BUSY, WORKING, LAUNCH, TEXT, LINK, GRAB, GRABBING, SIZE_ACROSS, SIZE_UPRIGHT, SIZE_FALLING, SIZE_RISING
    }

    /**
     * One pointer picture: its strip, how big each picture is, how many it has side by side, and its hot spot, the
     * arrow's tip or a lone ring's middle.
     */
    record Art(ResourceLocation texture, int w, int h, int frames, int hotX, int hotY) {
    }

    /**
     * A system's cursors: the arrow, the busy one, the working and launching ones it had, or null, and the shapes it
     * takes over what is under it, or null where it has none and stays an arrow, and its double arrows.
     */
    record Set(Art arrow, Art busy, @Nullable Art working, @Nullable Art launch, @Nullable Shapes shapes,
               Sizes sizes) {

        /** Its pointer for {@code state} over what is under it, or null when it has none. */
        @Nullable
        Art shaped(final State state) {
            return switch (state) {
                case SIZE_ACROSS -> sizes.across();
                case SIZE_UPRIGHT -> sizes.upright();
                case SIZE_FALLING -> sizes.falling();
                case SIZE_RISING -> sizes.rising();
                case ARROW -> arrow;
                case BUSY, WORKING, LAUNCH -> null;
                default -> shapes == null ? null : shapes.of(state);
            };
        }
    }

    /** The double arrows of a window's edges and corners: side to side, up and down, and along the two slants. */
    record Sizes(Art across, Art upright, Art falling, Art rising) {
    }

    /** The pointers a system has over text, a link, what can be dragged and what is being dragged, or null. */
    record Shapes(@Nullable Art text, @Nullable Art link, @Nullable Art grab, @Nullable Art grabbing) {

        @Nullable
        Art of(final State state) {
            return switch (state) {
                case TEXT -> text;
                case LINK -> link;
                case GRAB -> grab;
                case GRABBING -> grabbing;
                default -> null;
            };
        }
    }
}
