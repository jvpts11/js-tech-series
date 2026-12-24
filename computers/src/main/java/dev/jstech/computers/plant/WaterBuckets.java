/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.plant;

import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.function.Supplier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * A bucket of water used on something a cooling loop runs through (computers/docs/design/temperature.md): the CDU, a
 * rack cooled by water, an immersion tank, a Mainframe's Cooling Module. It empties into the loop, plain water taken
 * as Cold Water, as every COLD inlet takes it, and the player reads how much is there now. The bucket comes back empty,
 * or stays full for a creative player, as every bucket of the game does; one there is no room for stays as it is.
 */
public final class WaterBuckets {

    private WaterBuckets() {
    }

    /** Whether {@code held} is a bucket, or anything else, holding a water a loop takes: plain, or Cold Water. */
    public static boolean holdsWater(final ItemStack held) {
        return !held.isEmpty() && FluidUtil.getFluidContained(held).filter(ColdInlet::takes).isPresent();
    }

    /** The hand of {@code player} that holds {@code held}. */
    public static InteractionHand handOf(final Player player, final ItemStack held) {
        return player.getMainHandItem() == held ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    /** Empties what {@code player} holds in {@code hand} into {@code inlet}, and says what the inlet holds now. */
    public static ItemInteractionResult pour(final Player player, final InteractionHand hand,
                                             final IFluidHandler inlet) {
        return pour(player, hand, inlet, () -> PlantTexts.POURED.with(inlet.getFluidInTank(0).getAmount(),
                inlet.getTankCapacity(0)), () -> PlantTexts.FULL.with(inlet.getFluidInTank(0).getAmount(),
                inlet.getTankCapacity(0)));
    }

    /**
     * The same for a machine with words of its own: {@code poured} is said once the water went in, {@code full} when
     * there was no room for all of it. Asked on the server alone.
     */
    public static ItemInteractionResult pour(final Player player, final InteractionHand hand, final IFluidHandler inlet,
                                             final Supplier<Text> poured, final Supplier<Text> full) {
        final boolean went = FluidUtil.interactWithFluidHandler(player, hand, inlet);
        player.displayClientMessage(GameText.component(went ? poured.get() : full.get()), true);
        return ItemInteractionResult.CONSUME;
    }
}
