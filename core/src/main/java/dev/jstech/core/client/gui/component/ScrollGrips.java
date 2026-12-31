/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * Every scroll bar of a screen held and dragged by the mouse, whoever draws it. A bar says where it stands as it is
 * drawn, each frame, and that is all it does: a press on its thumb takes hold of it, one on the rest of it brings the
 * thumb there first, and it goes on being held wherever the pointer goes until the button is let go.
 *
 * <p>What is drawn over a bar has to say so ({@link #cover}), or a press on it would reach the bar beneath: the Core's
 * own menus, lists dropped down and dialogs do, and a desktop says it for each of its windows. Only what the screen
 * that is up draws counts; one drawn for a picture of itself, or in the world, has no bars to hold.
 */
@ApiStatus.Experimental
public final class ScrollGrips {

    private static final List<Place> PLACES = new ArrayList<>();
    /* How wide a bar is to the mouse at the least, for the ones drawn two or three pixels wide. */
    private static final float LEAST = 6.0F;
    private static final int LEFT_BUTTON = 0;
    private static boolean watching;
    private static int unwatched;
    @Nullable
    private static Place held;
    /* How far into the thumb it was taken hold of. */
    private static double into;

    private ScrollGrips() {
    }

    /** A screen that wants to know when one of its bars is taken hold of, so what the bar is on comes to the front. */
    public interface IHost {

        /** A bar was taken hold of at that point of the screen. */
        void barTaken(double mouseX, double mouseY);

        /** What a bar scrolls was moved by it. */
        void barMoved();
    }

    /** Hands the game's bus what this answers, once, from the mod's client setup. */
    public static void listen() {
        final IEventBus game = NeoForge.EVENT_BUS;
        game.addListener(ScreenEvent.Render.Pre.class, event -> {
            PLACES.clear();
            watching = true;
        });
        game.addListener(ScreenEvent.Render.Post.class, event -> watching = false);
        game.addListener(ScreenEvent.Closing.class, event -> {
            PLACES.clear();
            held = null;
        });
        game.addListener(ScreenEvent.MouseButtonPressed.Pre.class, event -> {
            if (event.getButton() == LEFT_BUTTON && press(event.getMouseX(), event.getMouseY())) {
                if (event.getScreen() instanceof IHost host) {
                    host.barTaken(event.getMouseX(), event.getMouseY());
                    host.barMoved();
                }
                event.setCanceled(true);
            }
        });
        game.addListener(ScreenEvent.MouseDragged.Pre.class, event -> {
            if (held != null && event.getMouseButton() == LEFT_BUTTON) {
                drag(event.getMouseX(), event.getMouseY());
                if (event.getScreen() instanceof IHost host) {
                    host.barMoved();
                }
                event.setCanceled(true);
            }
        });
        game.addListener(ScreenEvent.MouseButtonReleased.Pre.class, event -> {
            if (held != null && event.getButton() == LEFT_BUTTON) {
                held = null;
                event.setCanceled(true);
            }
        });
    }

    /**
     * Says a bar that goes up and down stands here: the whole of it from ({@code x}, {@code y}), its thumb from {@code
     * thumbY}, {@code thumb} tall, in what goes from 0 to {@code most}; {@code to} is told where it is brought.
     */
    public static void upright(final GuiGraphics g, final float x, final float y, final float width,
                               final float height, final float thumbY, final float thumb, final int most,
                               final IntConsumer to) {
        if (watched() && most > 0 && height > thumb) {
            final Matrix4f at = g.pose().last().pose();
            PLACES.add(new Place(true, at.m30() + x * at.m00(), at.m31() + y * at.m11(), width * at.m00(),
                    height * at.m11(), at.m31() + thumbY * at.m11(), thumb * at.m11(), most, to));
        }
    }

    /** The same for a bar that goes from side to side, its thumb from {@code thumbX}, {@code thumb} wide. */
    public static void lying(final GuiGraphics g, final float x, final float y, final float width,
                             final float height, final float thumbX, final float thumb, final int most,
                             final IntConsumer to) {
        if (watched() && most > 0 && width > thumb) {
            final Matrix4f at = g.pose().last().pose();
            PLACES.add(new Place(false, at.m30() + x * at.m00(), at.m31() + y * at.m11(), width * at.m00(),
                    height * at.m11(), at.m30() + thumbX * at.m00(), thumb * at.m00(), most, to));
        }
    }

    /** Says something stands over whatever was drawn there before: a window, a menu, a dialog. */
    public static void cover(final GuiGraphics g, final int x, final int y, final int width, final int height) {
        if (watched()) {
            final Matrix4f at = g.pose().last().pose();
            PLACES.add(new Place(true, at.m30() + x * at.m00(), at.m31() + y * at.m11(), width * at.m00(),
                    height * at.m11(), 0.0F, 0.0F, 0, null));
        }
    }

    /** Draws what is only a picture of something, a window in little say, whose bars are not there to be held. */
    public static void picture(final Runnable drawing) {
        unwatched++;
        try {
            drawing.run();
        } finally {
            unwatched--;
        }
    }

    /** Whether a bar is being held. */
    public static boolean holding() {
        return held != null;
    }

    private static boolean watched() {
        return watching && unwatched == 0;
    }

    private static boolean press(final double mx, final double my) {
        for (int i = PLACES.size() - 1; i >= 0; i--) {
            final Place place = PLACES.get(i);
            if (!place.contains(mx, my)) {
                continue;
            }
            if (place.to() == null) {
                return false;
            }
            held = place;
            final double along = place.upright() ? my : mx;
            final boolean onThumb = along >= place.thumbAt() && along < place.thumbAt() + place.thumb();
            into = onThumb ? along - place.thumbAt() : place.thumb() / 2.0;
            if (!onThumb) {
                drag(mx, my);
            }
            return true;
        }
        return false;
    }

    private static void drag(final double mx, final double my) {
        final Place place = held;
        final double from = place.upright() ? place.y() : place.x();
        final double room = (place.upright() ? place.height() : place.width()) - place.thumb();
        final double gone = (place.upright() ? my : mx) - into - from;
        place.to().accept((int) Math.round(Math.max(0.0, Math.min(1.0, gone / room)) * place.most()));
    }

    /*
     * A bar, or, with nobody to tell where it is brought, something that covers what was drawn before it; all of it
     * where it is on the screen, whatever the drawing was moved and scaled by.
     */
    private record Place(boolean upright, float x, float y, float width, float height, float thumbAt, float thumb,
                         int most, @Nullable IntConsumer to) {

        boolean contains(final double mx, final double my) {
            // A thin bar is wider to the mouse than to the eye, as far to one side as to the other.
            final float sides = to == null || !upright ? 0.0F : Math.max(0.0F, LEAST - width) / 2.0F;
            final float ends = to == null || upright ? 0.0F : Math.max(0.0F, LEAST - height) / 2.0F;
            return mx >= x - sides && mx < x + width + sides && my >= y - ends && my < y + height + ends;
        }
    }
}
