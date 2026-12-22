/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.splash;

import dev.jstech.computers.os.boot.BootIdentity;
import dev.jstech.core.jstechseries.tier.Era;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * One moment of a system's own start screen, or of the one it closes behind: where the glass is, how far through its
 * wait the machine has got, and who is coming up.
 *
 * @param g        what it is drawn with
 * @param font     the game's font
 * @param x        the glass's left edge
 * @param y        its top
 * @param w        how wide it is
 * @param h        how tall it is
 * @param ticks    how far into the wait the machine is
 * @param total    how long the whole wait is
 * @param loop     where what turns round is, in ticks on the motion clock, still while motion is reduced
 * @param who      the desktop, the system and the machine's name; no desktop on the way down
 * @param era      the machine's generation, which some systems change their look by
 * @param endsDark whether a dark monitor follows, rather than the machine starting over
 * @param title    what a first start greets the machine with, or empty
 * @param subtitle the line under it, or what the system says while it closes
 */
public record SplashFrame(GuiGraphics g, Font font, int x, int y, int w, int h, int ticks, int total, double loop,
                          BootIdentity who, Era era, boolean endsDark, String title, String subtitle) {

    /** How far through the wait it is, from 0 at its first tick to 1 at its last. */
    public float at() {
        return this.total <= 0 ? 1.0F : Math.min(1.0F, this.ticks / (float) this.total);
    }

    /** How far it is between two points of the wait: 0 until {@code from}, 1 from {@code to} on. */
    public float between(final float from, final float to) {
        return Math.max(0.0F, Math.min(1.0F, (this.at() - from) / (to - from)));
    }

    /** Whether the system is closing rather than coming up. */
    public boolean going() {
        return this.who.desktopId().isEmpty();
    }

    /** The middle of the glass across. */
    public int centre() {
        return this.x + this.w / 2;
    }

    /** Fills the whole glass with a colour. */
    public void fill(final int colour) {
        this.g.fill(this.x, this.y, this.x + this.w, this.y + this.h, colour);
    }
}
