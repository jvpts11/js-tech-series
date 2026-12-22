/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.machine.ProcessingInput;
import dev.jstech.core.matter.MatterStack;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Air Separation Unit at work (computers/docs/design/survival.md, "The chain's numbers"): its compressor draws the
 * air round it, which no inlet gives, and each step separates it into 780 mB of nitrogen, 210 of oxygen, 9 of argon
 * and 1 each of krypton and helium, out of its gas outlets, the last two by one of them. Krypton is raised well above
 * its real share, or the Legacy's laser would take hours to fill, and helium with it, for the Exa's refrigerators. It
 * works while it has room for all five.
 */
public class AirSeparationBlockEntity extends ChainMachineBlockEntity {

    private static final int TICKS = 20;

    public AirSeparationBlockEntity(final ChainMachine machine, final BlockPos pos, final BlockState state) {
        super(machine, pos, state);
    }

    /** What a step separates out of the air, in the order its tanks fill: what its recipe page shows too. */
    public static List<MatterStack> step() {
        return List.of(new MatterStack(Elements.of(Element.NITROGEN), 780),
                new MatterStack(Elements.of(Element.OXYGEN), 210), new MatterStack(Elements.of(Element.ARGON), 9),
                new MatterStack(Elements.of(Element.KRYPTON), 1), new MatterStack(Elements.of(Element.HELIUM), 1));
    }

    /* The outlet of its rare gases is marked as krypton's, which comes out of it first. */
    @Override
    protected Optional<ResourceLocation> markOf(final Set<ResourceLocation> products) {
        final ResourceLocation krypton = Elements.of(Element.KRYPTON).id();
        return products.contains(krypton) ? Optional.of(krypton) : super.markOf(products);
    }

    /* A step of the air round it, always. */
    @Override
    protected Optional<Processing> process(final Level level, final ProcessingInput input) {
        return run(level, input, new Processing(List.of(), List.of(), List.of(), List.of(), machine().seconds() * TICKS,
                0, List.of(), step(), List.of(), List.of()), null);
    }
}
