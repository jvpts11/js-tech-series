/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;

/** The frames a second of a view, read once a second while it is waited on, until it has read enough. */
public final class FrameRate implements BooleanSupplier {

    /** How long it may take, in ticks, for a wait on it. */
    public static final int MOST_TICKS = 600;
    /* Before frames are counted, and how many seconds they are counted over. */
    private static final int WARM = 60;
    private static final int SECONDS = 4;
    private static final int TICKS_A_SECOND = 20;
    private static final int UNLIMITED = 260;

    private int ticks;
    private int read;
    private double sum;

    @Override
    public boolean getAsBoolean() {
        this.ticks++;
        if (this.ticks > WARM && this.ticks % TICKS_A_SECOND == 0) {
            this.sum += Minecraft.getInstance().getFps();
            this.read++;
        }
        return this.read >= SECONDS;
    }

    /** The mean of what it read. */
    public double mean() {
        return this.read == 0 ? 0 : this.sum / this.read;
    }

    /** The game's frames let run as fast as they come, then put back as the player had them. */
    public static final class Uncapped {

        private final Minecraft mc;
        private final int limit;
        private final boolean vsync;

        /** What the player has now, kept to be put back. */
        public Uncapped(final Minecraft mc) {
            this.mc = mc;
            this.limit = mc.options.framerateLimit().get();
            this.vsync = mc.options.enableVsync().get();
        }

        /** Lets the frames run. */
        public void apply() {
            this.mc.options.framerateLimit().set(UNLIMITED);
            this.mc.options.enableVsync().set(false);
        }

        /** Puts back what the player had. */
        public void restore() {
            this.mc.options.framerateLimit().set(this.limit);
            this.mc.options.enableVsync().set(this.vsync);
        }
    }
}
