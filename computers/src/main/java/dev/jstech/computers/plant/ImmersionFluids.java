/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.plant;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.MaterialKind;
import dev.jstech.core.material.MaterialLiquids;
import dev.jstech.core.material.Materials;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * The two fluids an immersion tank's servers stand in (computers/docs/design/temperature.md), as in reality: a
 * single-phase synthetic dielectric oil, which never boils and carries the heat away by flowing, and a two-phase
 * fluorinated fluid, which boils on the hot chips and condenses on the tank's coil, carrying twice the heat, but
 * slowly evaporates and must be topped up. Neither conducts, so the servers run in them as they would in air.
 */
@TextHolder
public final class ImmersionFluids {

    public static final TextKey OIL_NAME = TextKey.of("jsc.material.immersion_oil", "Immersion Oil");
    public static final TextKey TWO_PHASE_NAME = TextKey.of("jsc.material.two_phase_coolant",
            "Two-Phase Immersion Fluid");

    /** The single-phase oil: amber, poured in at room temperature. */
    public static final Material OIL = fluid("immersion_oil", OIL_NAME, 0xC8A04A);
    /** The two-phase fluid: clear with a pale blue cast. */
    public static final Material TWO_PHASE = fluid("two_phase_coolant", TWO_PHASE_NAME, 0x96D7F5);
    public static final Supplier<Fluid> OIL_FLUID = MaterialLiquids.use(JsComputers.MODID, OIL, MaterialLiquids.ROOM);
    public static final Supplier<Fluid> TWO_PHASE_FLUID = MaterialLiquids.use(JsComputers.MODID, TWO_PHASE,
            MaterialLiquids.ROOM);

    private ImmersionFluids() {
    }

    /** Declares the fluids, from the mod's constructor. */
    public static void declare() {
        // Loading the class declares them.
    }

    /** Which of the two {@code stack} is, or none for any other fluid. */
    public static @Nullable Kind kindOf(final FluidStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        if (stack.is(OIL_FLUID.get())) {
            return Kind.SINGLE_PHASE;
        }
        return stack.is(TWO_PHASE_FLUID.get()) ? Kind.TWO_PHASE : null;
    }

    private static Material fluid(final String path, final TextKey name, final int colour) {
        return Materials.material(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path), MaterialKind.LIQUID,
                name).colour(colour).declare();
    }

    /**
     * The two kinds of immersion cooling, each with how much heat a full tank of it takes away at most, and the id a
     * tank's held fluid travels by (0 is no fluid).
     */
    public enum Kind implements IStableId {
        /** The oil: it carries the heat by flowing, up to about 100 kW a tank. */
        SINGLE_PHASE(1, 100_000),
        /** The fluorinated fluid: it boils on the chips and condenses on the coil, up to about 200 kW a tank. */
        TWO_PHASE(2, 200_000);

        private final int id;
        private final int mostWatts;

        private static final StableIds<Kind> IDS = StableIds.of(Kind.class);

        Kind(final int id, final int mostWatts) {
            this.id = id;
            this.mostWatts = mostWatts;
        }

        /** The kind whose id is {@code id}, or none for 0 or a number none has. */
        public static @Nullable Kind byId(final int id) {
            return IDS.find(id);
        }

        @Override
        public int id() {
            return id;
        }

        /** The most heat a full tank of it takes away, in watts. */
        public int mostWatts() {
            return mostWatts;
        }
    }
}
