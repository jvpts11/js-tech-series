/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import java.util.List;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * The page of a portable's screen an app draws on, in the device's own pixels, which are smaller than the game's: a
 * phone's is some 90 wide. The status bar above it and the way home below it are the system's.
 *
 * <p>What is drawn with {@link #heading}, {@link #section}, {@link #row}, {@link #button} and {@link #toggle} looks as
 * the device's own system draws it, on each of the three; what is drawn with the rest is the app's own. A size of text
 * is a share of the game's own: 0.5 is what most of a system's words are written in.
 */
@ApiStatus.Experimental
public interface IPhoneScreen {

    /** Which device it is, for what an app keeps of its own by device. */
    UUID device();

    /** How wide the page is. */
    float width();

    /** How far from either side of the page the system's own rows and buttons keep. */
    float margin();

    /** Where the page starts, under the status bar. */
    float top();

    /** Where it ends. */
    float bottom();

    /** Whether the system is showing its pages light on dark. */
    boolean dark();

    /** The colour the system writes in. */
    int ink();

    /** The quieter one it writes what matters less in. */
    int dim();

    /** The system's own colour, for what is chosen or can be pressed. */
    int accent();

    /** The app's name at the head of its page; answers where the page goes on. */
    float heading(String title);

    /** The name of a section from {@code y}; answers where what is under it starts. */
    float section(float y, String label);

    /** A row of a list from {@code y}, pressed when {@code pressed} is not null; answers where the next one starts. */
    float row(float y, String name, String value, @Nullable Runnable pressed);

    /** A row with a switch at its end; answers where the next one starts. */
    float toggle(float y, String label, boolean on, Runnable pressed);

    /** A button {@code width} wide, filled when it is the page's main one; answers where it ends. */
    float button(float x, float y, float width, String label, boolean main, Runnable pressed);

    void rect(float x, float y, float width, float height, int argb);

    /** Writes from {@code (x, y)} and answers how wide it came. */
    float text(String text, float x, float y, int argb, float size);

    float textWidth(String text, float size);

    /** The lines {@code text} takes when none is wider than {@code most}. */
    List<String> wrap(String text, float most, float size);

    /** Draws a whole picture of {@code pictureWidth} by {@code pictureHeight} into the box. */
    void picture(ResourceLocation texture, int pictureWidth, int pictureHeight, float x, float y, float width,
                 float height);

    void item(ItemStack stack, float x, float y, float size);

    /** Draws only inside that box: a list that is scrolled, a map that is dragged. */
    void clipped(float x, float y, float width, float height, Runnable drawing);

    /** Has a touch inside that box do {@code pressed}. */
    void touch(float x, float y, float width, float height, Runnable pressed);
}
