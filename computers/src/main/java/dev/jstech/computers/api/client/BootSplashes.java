/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.client.splash.BroughtSplashes;
import dev.jstech.core.jstechseries.tier.Era;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/**
 * The pictures the systems mods bring come up behind, and go down behind, registered from client setup. A system names
 * its own with {@code OsDef.withSplash(id)}; one that names none, or whose picture nothing draws, wears its family's.
 */
@ApiStatus.Experimental
public final class BootSplashes {

    private BootSplashes() {
    }

    /** One drawing of a system's picture, over the whole of its monitor's glass. */
    @FunctionalInterface
    public interface ISplash {

        /** Draws it as {@code moment} has it. */
        void draw(GuiGraphics graphics, Font font, Moment moment);
    }

    /**
     * Where the machine is on its way up or down.
     *
     * @param x        the glass's left
     * @param y        its top
     * @param width    how wide it is
     * @param height   how tall
     * @param ticks    how far into the wait it is
     * @param total    how long the whole wait is
     * @param loop     the clock for what turns round, in ticks and smooth between them, still while motion is reduced
     * @param desktop  the desktop that comes up after it, by the path of its id; empty when none does, as on the way
     *                 down
     * @param title    what the system says over its picture, usually nothing
     * @param subtitle the line under it, usually nothing
     * @param system   the system's name
     * @param computer the computer's name
     * @param era      the computer's era
     */
    public record Moment(int x, int y, int width, int height, int ticks, int total, double loop, String desktop,
                         String title, String subtitle, String system, String computer, Era era) {
    }

    /**
     * Says what draws the picture of that id.
     *
     * @param ground the colour the picture is mostly made of, opaque, which is left over the desktop as the picture
     *               gives way to it
     */
    public static void register(final ResourceLocation id, final int ground, final ISplash splash) {
        BroughtSplashes.register(id, ground, splash);
    }
}
