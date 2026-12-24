/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.core.blockentity.FieldFluidTank;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * An empty bucket held to a chain machine's liquid inlet (computers/docs/design/survival.md): it takes back a bucket
 * of what waits in the machine's input tank, so a liquid put in by mistake never leaves the machine standing for good
 * over a tank no other liquid enters. A pipe still takes nothing out of an inlet. What the work in progress has
 * claimed stays, and what is left under a whole bucket, which no bucket holds, is poured away.
 */
@TextHolder
final class InletBuckets {

    static final TextKey POURED_AWAY = TextKey.of("jsc.chain_machine.poured_away",
            "Poured away the last %s mB of %s, less than a bucket");

    private InletBuckets() {
    }

    /** Whether {@code stack} holds liquids and is empty now, so it is held to an inlet to take some out. */
    static boolean empty(final ItemStack stack) {
        return FluidUtil.getFluidHandler(stack).isPresent() && FluidUtil.getFluidContained(stack).isEmpty();
    }

    /**
     * Fills the empty container in {@code player}'s {@code hand} out of the tank of {@code machine} that the liquid
     * inlet at {@code inlet} gives back from; on the server. Whether anything came out.
     */
    static boolean takeBack(final ChainMachineBlockEntity machine, final BlockPos inlet, final Player player,
                            final InteractionHand hand) {
        final Optional<FieldFluidTank> found = machine.givesBack(inlet);
        if (found.isEmpty()) {
            return false;
        }
        final FieldFluidTank tank = found.get();
        if (FluidUtil.interactWithFluidHandler(player, hand, new TankOut(tank))) {
            return true;
        }
        final FluidStack left = tank.getFluid().copy();
        if (!player.getItemInHand(hand).is(Items.BUCKET) || left.getAmount() >= FluidType.BUCKET_VOLUME) {
            return false;
        }
        tank.drainInside(left.getAmount(), IFluidHandler.FluidAction.EXECUTE);
        player.displayClientMessage(GameText.component(POURED_AWAY.with(left.getAmount(),
                GameText.of(left.getHoverName()))), true);
        return true;
    }

    /* An input tank as a hand draws on it: it gives, where a pipe is given nothing, and takes nothing. */
    private record TankOut(FieldFluidTank tank) implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(final int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(final int index) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(final int index, final FluidStack stack) {
            return false;
        }

        @Override
        public int fill(final FluidStack resource, final FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(final FluidStack resource, final FluidAction action) {
            return FluidStack.isSameFluidSameComponents(tank.getFluid(), resource)
                    ? tank.drainInside(resource.getAmount(), action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(final int maxDrain, final FluidAction action) {
            return tank.drainInside(maxDrain, action);
        }
    }
}
