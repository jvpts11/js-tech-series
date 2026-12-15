/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.Codec;
import dev.jstech.core.gui.Tube;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.util.StringRepresentable;

/**
 * Which monitor a monitor block is: its era, the tube its picture goes through, whether it is a flat panel that joins
 * the panels beside it into one big screen, and where on its front the glass and the power button are.
 *
 * <p>The Vintage era is the decade of the terminal tubes: the paper-white Mono I, the green Mono II, the amber one,
 * and the sixteen colours of the CGA, the only colour monitor of its time. Then the colour picture tubes of the Legacy
 * era, and the flat panels from the Transition on, which are the only ones that join.
 *
 * <p>The glass and the button are given in sixty-fourths of the block's front, counted from its top left as the front
 * is seen, the way the front's texture is drawn: {@code (x0, y0, x1, y1)}.
 */
public enum MonitorKind implements StringRepresentable {

    MONO_I("mono_i", HardwareEra.VINTAGE, Tube.WHITE, false, new int[] {8, 7, 56, 39}, new int[] {50, 48, 56, 54}),
    MONO_II("mono_ii", HardwareEra.VINTAGE, Tube.GREEN, false, new int[] {6, 9, 48, 37}, new int[] {51, 48, 57, 54}),
    AMBER("amber", HardwareEra.VINTAGE, Tube.AMBER, false, new int[] {10, 9, 54, 38}, new int[] {49, 49, 55, 55}),
    CGA("cga", HardwareEra.VINTAGE, Tube.SIXTEEN, false, new int[] {6, 9, 48, 37}, new int[] {51, 48, 57, 54}),
    LEGACY("legacy", HardwareEra.LEGACY, Tube.COLOUR, false, new int[] {8, 7, 56, 39}, new int[] {49, 49, 55, 54}),
    TRANSITION("transition", HardwareEra.TRANSITION, Tube.COLOUR, true, new int[] {5, 5, 59, 41},
            new int[] {51, 52, 57, 58}),
    STANDARD("standard", HardwareEra.STANDARD, Tube.COLOUR, true, new int[] {3, 3, 61, 42},
            new int[] {53, 52, 58, 57}),
    COLOR("advanced", HardwareEra.ADVANCED, Tube.COLOUR, true, new int[] {1, 1, 63, 42},
            new int[] {29, 57, 35, 62}),
    /* The touch versions of the two flat panels: the same glass, flush to the bezel, and the touch mark on the chin. */
    TOUCH_STANDARD("touch_standard", HardwareEra.STANDARD, Tube.COLOUR, true, new int[] {3, 3, 61, 42},
            new int[] {53, 52, 58, 57}),
    TOUCH_ADVANCED("touch_advanced", HardwareEra.ADVANCED, Tube.COLOUR, true, new int[] {1, 1, 63, 42},
            new int[] {29, 57, 35, 62}),
    /*
     * The Exa's displays (computers/docs/design/peripherals.md): the Exa Monitor's glass edge to edge in a titanium
     * hairline over a titanium chin with its cyan line and the round button; its touch version; and the Holographic
     * Monitor, a low plinth whose top projects the picture into the air above it, its button on the plinth's front.
     */
    EXA("exa", HardwareEra.EXA, Tube.COLOUR, true, new int[] {1, 1, 63, 42}, new int[] {30, 55, 34, 59}),
    TOUCH_EXA("touch_exa", HardwareEra.EXA, Tube.COLOUR, true, new int[] {1, 1, 63, 42},
            new int[] {30, 55, 34, 59}),
    HOLOGRAPHIC("holographic", HardwareEra.EXA, Tube.COLOUR, false, new int[] {1, 1, 63, 42},
            new int[] {30, 55, 34, 59}),
    /*
     * Quince's displays, one an era from the Legacy on, for the towers that have no screen of their own: the tube in
     * clear graphite plastic, then the aluminium-framed flat panel, the black glass to its rim and the hairline bezel.
     */
    QUINCE_LEGACY("quince_legacy", HardwareEra.LEGACY, Tube.COLOUR, false, new int[] {8, 7, 56, 39},
            new int[] {50, 52, 56, 57}),
    QUINCE_TRANSITION("quince_transition", HardwareEra.TRANSITION, Tube.COLOUR, true, new int[] {4, 4, 60, 41},
            new int[] {55, 50, 59, 54}),
    QUINCE_STANDARD("quince_standard", HardwareEra.STANDARD, Tube.COLOUR, true, new int[] {4, 5, 60, 42},
            new int[] {55, 55, 59, 59}),
    QUINCE_ADVANCED("quince_advanced", HardwareEra.ADVANCED, Tube.COLOUR, true, new int[] {3, 4, 61, 43},
            new int[] {55, 55, 59, 59});

    private final String id;
    private final Era era;
    private final Tube tube;
    private final boolean flat;
    private final int[] glass;
    private final int[] button;

    public static final Codec<MonitorKind> CODEC = StringRepresentable.fromEnum(MonitorKind::values);
    /** The front is drawn this many units across. */
    public static final int FRONT = 64;

    MonitorKind(final String id, final Era era, final Tube tube, final boolean flat, final int[] glass,
                final int[] button) {
        this.id = id;
        this.era = era;
        this.tube = tube;
        this.flat = flat;
        this.glass = glass;
        this.button = button;
    }

    /**
     * Whether its glass is a touch screen, which a player uses by touching it in the world rather than by sitting
     * down at it (computers/docs/design/peripherals.md).
     */
    public boolean touch() {
        return this == TOUCH_STANDARD || this == TOUCH_ADVANCED || this == TOUCH_EXA;
    }

    /**
     * Whether it projects its picture into the air above it rather than showing it on a glass of its front: the
     * Holographic Monitor's plinth, whose picture is as wide as the player sets.
     */
    public boolean hologram() {
        return this == HOLOGRAPHIC;
    }

    /** The name its model and textures go by. */
    @Override
    public String getSerializedName() {
        return id;
    }

    public Era era() {
        return era;
    }

    /** What reaches its glass of what the machine draws. */
    public Tube tube() {
        return tube;
    }

    /** Whether it is a flat panel, which joins the panels beside it into one screen. */
    public boolean flat() {
        return flat;
    }

    /** Whether it is a picture tube, heard switching on and off. */
    public boolean tubeSounds() {
        return era.isAtMost(HardwareEra.LEGACY);
    }

    /**
     * Whether it goes to sleep switched on with no picture, its lamp amber: the monitors from the nineties on saved
     * power that way, while the ones of the eighties kept their lamp lit whether or not a picture came.
     */
    public boolean sleeps() {
        return era != HardwareEra.VINTAGE;
    }

    /** One edge of the glass, in sixty-fourths of the front: 0 left, 1 top, 2 right, 3 bottom. */
    public int glass(final int edge) {
        return glass[edge];
    }

    /** One edge of the power button, in sixty-fourths of the front, as {@link #glass}. */
    public int button(final int edge) {
        return button[edge];
    }

    /**
     * Whether a point of the front, in sixty-fourths from its top left as seen, is on the power button. A hair of
     * room round it, since the button stands out of the bezel and a click on its edge lands beside it.
     */
    public boolean onButton(final double x, final double y) {
        return x >= button[0] - 1 && x <= button[2] + 1 && y >= button[1] - 1 && y <= button[3] + 1;
    }
}
