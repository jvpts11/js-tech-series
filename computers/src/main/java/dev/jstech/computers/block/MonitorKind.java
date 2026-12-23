/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.jstech.core.gui.Tube;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.ApiStatus;

/**
 * Which monitor a monitor block is: its era, the tube its picture goes through, whether it is a flat panel that joins
 * the panels beside it into one big screen, and where on its front the glass and the power button are.
 *
 * <p>The Vintage era is the decade of the terminal tubes: the paper-white Mono I, the green Mono II, the amber one,
 * and the sixteen colours of the CGA, the only colour monitor of its time. Then the colour picture tubes of the Legacy
 * era, and the flat panels from the Transition on, which are the only ones that join. One another mod brings stands
 * beside them, under a name with its mod's id.
 *
 * <p>The glass and the button are given in sixty-fourths of the block's front, counted from its top left as the front
 * is seen, the way the front's texture is drawn: {@code (x0, y0, x1, y1)}.
 */
@ApiStatus.Experimental
public final class MonitorKind {

    private final String id;
    private final Era era;
    private final Tube tube;
    private final Build build;
    private final Rim rim;
    private final int[] glass;
    private final int[] button;

    /** The front is drawn this many units across. */
    public static final int FRONT = 64;
    /* Every one, by the name its block is written under; before the constants, which join it. */
    private static final Map<String, MonitorKind> BY_NAME = new ConcurrentHashMap<>();
    public static final Codec<MonitorKind> CODEC = Codec.STRING.comapFlatMap(MonitorKind::named, MonitorKind::id);

    public static final MonitorKind MONO_I = own("mono_i", HardwareEra.VINTAGE, Tube.WHITE, Build.TUBE,
            Rim.STANDARD, new int[] {8, 7, 56, 39}, new int[] {50, 48, 56, 54});
    public static final MonitorKind MONO_II = own("mono_ii", HardwareEra.VINTAGE, Tube.GREEN, Build.TUBE,
            Rim.STANDARD, new int[] {6, 9, 48, 37}, new int[] {51, 48, 57, 54});
    public static final MonitorKind AMBER = own("amber", HardwareEra.VINTAGE, Tube.AMBER, Build.TUBE,
            Rim.STANDARD, new int[] {10, 9, 54, 38}, new int[] {49, 49, 55, 55});
    public static final MonitorKind CGA = own("cga", HardwareEra.VINTAGE, Tube.SIXTEEN, Build.TUBE,
            Rim.STANDARD, new int[] {6, 9, 48, 37}, new int[] {51, 48, 57, 54});
    public static final MonitorKind LEGACY = own("legacy", HardwareEra.LEGACY, Tube.COLOUR, Build.TUBE,
            Rim.STANDARD, new int[] {8, 7, 56, 39}, new int[] {49, 49, 55, 54});
    public static final MonitorKind TRANSITION = own("transition", HardwareEra.TRANSITION, Tube.COLOUR, Build.PANEL,
            Rim.TRANSITION, new int[] {5, 5, 59, 41}, new int[] {51, 52, 57, 58});
    public static final MonitorKind STANDARD = own("standard", HardwareEra.STANDARD, Tube.COLOUR, Build.PANEL,
            Rim.STANDARD, new int[] {3, 3, 61, 42}, new int[] {53, 52, 58, 57});
    public static final MonitorKind COLOR = own("advanced", HardwareEra.ADVANCED, Tube.COLOUR, Build.PANEL,
            Rim.ADVANCED, new int[] {1, 1, 63, 42}, new int[] {29, 57, 35, 62});
    /** The touch versions of the two flat panels: the same glass, flush to the bezel, the touch mark on the chin. */
    public static final MonitorKind TOUCH_STANDARD = own("touch_standard", HardwareEra.STANDARD, Tube.COLOUR,
            Build.TOUCH_PANEL, Rim.STANDARD, new int[] {3, 3, 61, 42}, new int[] {53, 52, 58, 57});
    public static final MonitorKind TOUCH_ADVANCED = own("touch_advanced", HardwareEra.ADVANCED, Tube.COLOUR,
            Build.TOUCH_PANEL, Rim.ADVANCED, new int[] {1, 1, 63, 42}, new int[] {29, 57, 35, 62});
    /**
     * The Exa's displays (computers/docs/design/peripherals.md): the Exa Monitor's glass edge to edge in a titanium
     * hairline over a titanium chin with its cyan line and the round button; its touch version; and the Holographic
     * Monitor, a low plinth whose top projects the picture into the air above it, its button on the plinth's front.
     */
    public static final MonitorKind EXA = own("exa", HardwareEra.EXA, Tube.COLOUR, Build.PANEL, Rim.EXA,
            new int[] {1, 1, 63, 42}, new int[] {30, 55, 34, 59});
    public static final MonitorKind TOUCH_EXA = own("touch_exa", HardwareEra.EXA, Tube.COLOUR, Build.TOUCH_PANEL,
            Rim.EXA, new int[] {1, 1, 63, 42}, new int[] {30, 55, 34, 59});
    public static final MonitorKind HOLOGRAPHIC = own("holographic", HardwareEra.EXA, Tube.COLOUR, Build.HOLOGRAM,
            Rim.STANDARD, new int[] {1, 1, 63, 42}, new int[] {30, 55, 34, 59});
    /**
     * Quince's displays, one an era from the Legacy on, for the towers that have no screen of their own: the tube in
     * clear graphite plastic, then the aluminium-framed flat panel, the black glass to its rim and the hairline bezel.
     */
    public static final MonitorKind QUINCE_LEGACY = own("quince_legacy", HardwareEra.LEGACY, Tube.COLOUR, Build.TUBE,
            Rim.STANDARD, new int[] {8, 7, 56, 39}, new int[] {50, 52, 56, 57});
    public static final MonitorKind QUINCE_TRANSITION = own("quince_transition", HardwareEra.TRANSITION, Tube.COLOUR,
            Build.PANEL, Rim.ALUMINIUM, new int[] {4, 4, 60, 41}, new int[] {55, 50, 59, 54});
    public static final MonitorKind QUINCE_STANDARD = own("quince_standard", HardwareEra.STANDARD, Tube.COLOUR,
            Build.PANEL, Rim.BLACK_GLASS, new int[] {4, 5, 60, 42}, new int[] {55, 55, 59, 59});
    public static final MonitorKind QUINCE_ADVANCED = own("quince_advanced", HardwareEra.ADVANCED, Tube.COLOUR,
            Build.PANEL, Rim.ALUMINIUM, new int[] {3, 4, 61, 43}, new int[] {55, 55, 59, 59});

    private MonitorKind(final String id, final Era era, final Tube tube, final Build build, final Rim rim,
                        final int[] glass, final int[] button) {
        this.id = id;
        this.era = era;
        this.tube = tube;
        this.build = build;
        this.rim = rim;
        this.glass = glass.clone();
        this.button = button.clone();
    }

    /**
     * A monitor another mod brings, declared as its block is made.
     *
     * @throws IllegalStateException when one of the same name is declared already
     */
    public static MonitorKind brought(final String id, final Era era, final Tube tube, final Build build,
                                      final Rim rim, final int[] glass, final int[] button) {
        return declare(new MonitorKind(id, era, tube, build, rim, glass, button));
    }

    /** The name its model and textures go by, and its block is written under. */
    public String id() {
        return id;
    }

    /**
     * Whether its glass is a touch screen, which a player uses by touching it in the world rather than by sitting
     * down at it (computers/docs/design/peripherals.md).
     */
    public boolean touch() {
        return build == Build.TOUCH_PANEL;
    }

    /**
     * Whether it projects its picture into the air above it rather than showing it on a glass of its front: the
     * Holographic Monitor's plinth, whose picture is as wide as the player sets.
     */
    public boolean hologram() {
        return build == Build.HOLOGRAM;
    }

    public Era era() {
        return era;
    }

    /** What reaches its glass of what the machine draws. */
    public Tube tube() {
        return tube;
    }

    /** What its bezel is made of, which a big screen of its panels is framed in. */
    public Rim rim() {
        return rim;
    }

    /** Whether it is a flat panel, which joins the panels beside it into one screen. */
    public boolean flat() {
        return build == Build.PANEL || build == Build.TOUCH_PANEL;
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

    @Override
    public String toString() {
        return id;
    }

    private static MonitorKind own(final String id, final Era era, final Tube tube, final Build build, final Rim rim,
                                   final int[] glass, final int[] button) {
        return declare(new MonitorKind(id, era, tube, build, rim, glass, button));
    }

    private static MonitorKind declare(final MonitorKind kind) {
        if (BY_NAME.putIfAbsent(kind.id, kind) != null) {
            throw new IllegalStateException("the monitor " + kind.id + " is declared twice");
        }
        return kind;
    }

    private static DataResult<MonitorKind> named(final String id) {
        final MonitorKind found = BY_NAME.get(id);
        return found != null ? DataResult.success(found) : DataResult.error(() -> "no monitor is called " + id);
    }

    /** How a monitor is built, which decides how it is used. */
    public enum Build {
        /** A picture tube, which stands alone. */
        TUBE,
        /** A flat panel, which joins the panels beside it into one big screen. */
        PANEL,
        /** A flat panel a player touches in the world. */
        TOUCH_PANEL,
        /** A plinth that projects its picture into the air above it. */
        HOLOGRAM
    }

    /** What the bezel of a big screen is made of. */
    public enum Rim {
        /** Black plastic. */
        STANDARD,
        /** The grey plastic of the first flat panels, with a strip under the glass. */
        TRANSITION,
        /** A dark hairline. */
        ADVANCED,
        /** Aluminium all round. */
        ALUMINIUM,
        /** Black glass to the rim, over an aluminium chin. */
        BLACK_GLASS,
        /** Titanium, with a line of cyan light under the glass. */
        EXA
    }
}
