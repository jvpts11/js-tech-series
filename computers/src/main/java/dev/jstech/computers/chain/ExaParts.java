/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain;

import static dev.jstech.computers.chain.ChainParts.part;

import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.world.item.Item;

/**
 * The parts only the Exa's things are made of (computers/docs/design/recipes.md): the memory stacked at the Hybrid
 * Bonder, the hollow-core fibre and what it is drawn from, the optics packaged beside their chip, the microLED screens
 * and the waveguides of the glasses, and the immersion tank's heat exchanger.
 */
public final class ExaParts {

    /** Twelve memory dies bonded copper to copper over their base die: an accelerator's memory. */
    public static final ItemEntry<Item> HBM4_STACK = part("hbm4_stack", HardwareEra.EXA).named("HBM4 Stack")
            .register();
    /** Memory dies bonded over a logic die that sorts, groups and joins in the memory itself. */
    public static final ItemEntry<Item> PIM_STACK = part("pim_stack", HardwareEra.EXA).named("PIM Stack").register();
    /** A fine glass tube, drawn on the Fibre Draw Tower. */
    public static final ItemEntry<Item> SILICA_CAPILLARY = part("silica_capillary", HardwareEra.EXA)
            .named("Silica Capillary").register();
    /** Capillaries stacked in a jacket tube: the fibre's cross-section, a thousand times its size. */
    public static final ItemEntry<Item> HOLLOW_CORE_PREFORM = part("hollow_core_preform", HardwareEra.EXA)
            .named("Hollow-Core Preform").register();
    /** Light carried in air down the middle: faster than in glass, with less loss. */
    public static final ItemEntry<Item> HOLLOW_CORE_FIBRE = part("hollow_core_fibre", HardwareEra.EXA)
            .named("Hollow-Core Fibre").register();
    /** A link's lasers and fibres bonded beside the chip they serve, with no cage and no module. */
    public static final ItemEntry<Item> CO_PACKAGED_OPTIC = part("co_packaged_optic", HardwareEra.EXA)
            .named("Co-Packaged Optic").register();
    /** A screen whose pixels are the LEDs themselves, moved whole from their wafer onto the glass. */
    public static final ItemEntry<Item> MICROLED_SCREEN = part("microled_screen", HardwareEra.EXA)
            .named("MicroLED Screen").register();
    /** The glasses' projector, a microLED array the size of a grain behind its lens. */
    public static final ItemEntry<Item> MICROLED_PROJECTOR = part("microled_projector", HardwareEra.EXA)
            .named("MicroLED Projector").register();
    /** High-index glass with gratings that carry a projector's picture across it to the eye. */
    public static final ItemEntry<Item> AR_WAVEGUIDE = part("ar_waveguide", HardwareEra.EXA).named("AR Waveguide")
            .register();
    /** An immersion tank's: its coils over the fluid, its pump, its water side to the room's loop. */
    public static final ItemEntry<Item> IMMERSION_HEAT_EXCHANGER = part("immersion_heat_exchanger", HardwareEra.EXA)
            .named("Immersion Heat Exchanger").register();

    private ExaParts() {
    }

    /** Declares the parts, from the mod's constructor. */
    public static void declare() {
        // Loading the class declares them.
    }
}
