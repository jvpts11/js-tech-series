/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What the machines of Create's that process are doing, as a Rotational Scanner reads them: the press, the mixer over
 * its basin, the deployer, the belt, the saw, the millstone and the fan. Each says whether it runs, how far along its
 * work it is, and what it holds; any other block is no machine here.
 */
final class CreateMachines {

    /* A mixer's stroke and a press's, in its own ticks: the share it has gone of either is its progress. */
    private static final int MIXER_STROKE = 40;
    /* How many kinds of thing a machine's holdings name before they say how many more there are. */
    private static final int NAMED = 3;

    private CreateMachines() {
    }

    /** What the machine {@code block} is doing, or null when it is none of Create's machines that process. */
    static @Nullable RotationalScanner.Machine read(final BlockEntity block) {
        final String name = block.getBlockState().getBlock().getName().getString();
        if (block instanceof MechanicalPressBlockEntity press) {
            final PressingBehaviour pressing = press.pressingBehaviour;
            return new RotationalScanner.Machine(name, block.getBlockPos(), state(pressing.running),
                    pressing.running ? share(Math.abs(pressing.runningTicks), PressingBehaviour.CYCLE) : 0,
                    basinBelow(block));
        }
        if (block instanceof MechanicalMixerBlockEntity mixer) {
            return new RotationalScanner.Machine(name, block.getBlockPos(), state(mixer.running),
                    mixer.running ? share(mixer.runningTicks, MIXER_STROKE) : 0, basinBelow(block));
        }
        if (block instanceof DeployerBlockEntity deployer) {
            final ItemStack held = deployer.getPlayer() == null ? ItemStack.EMPTY
                    : deployer.getPlayer().getMainHandItem();
            return new RotationalScanner.Machine(name, block.getBlockPos(),
                    state(deployer.getHandOffset(1f) > 0), 0, held.isEmpty() ? "" : stack(held));
        }
        if (block instanceof BeltBlockEntity belt) {
            if (!belt.isController() || belt.getInventory() == null) {
                return null;
            }
            final Map<String, Integer> carried = new LinkedHashMap<>();
            for (final TransportedItemStack moving : belt.getInventory().getTransportedItems()) {
                carried.merge(moving.stack.getHoverName().getString(), moving.stack.getCount(), Integer::sum);
            }
            return new RotationalScanner.Machine(name, block.getBlockPos(), state(!carried.isEmpty()), 0,
                    written(carried));
        }
        if (block instanceof SawBlockEntity saw) {
            final boolean working = !saw.inventory.isEmpty() && saw.inventory.recipeDuration > 0;
            return new RotationalScanner.Machine(name, block.getBlockPos(), state(working),
                    working ? share(saw.inventory.recipeDuration - saw.inventory.remainingTime,
                            saw.inventory.recipeDuration) : 0, holds(saw.inventory));
        }
        if (block instanceof MillstoneBlockEntity millstone) {
            final boolean working = millstone.timer > 0;
            return new RotationalScanner.Machine(name, block.getBlockPos(), state(working), 0,
                    holds(millstone.inputInv));
        }
        if (block instanceof EncasedFanBlockEntity fan) {
            final boolean blowing = fan.getAirCurrent() != null && fan.getSpeed() != 0;
            return new RotationalScanner.Machine(name, block.getBlockPos(), state(blowing), 0, "");
        }
        return null;
    }

    private static String state(final boolean running) {
        return running ? "running" : "idle";
    }

    private static int share(final float done, final float whole) {
        return whole <= 0 ? 0 : Math.max(0, Math.min(100, Math.round(done * 100 / whole)));
    }

    /* What the basin a press or a mixer works over, two blocks below it, holds; nothing without one. */
    private static String basinBelow(final BlockEntity block) {
        final Level level = block.getLevel();
        if (level == null || !level.isLoaded(block.getBlockPos().below(2))
                || !(level.getBlockEntity(block.getBlockPos().below(2)) instanceof BasinBlockEntity basin)) {
            return "";
        }
        final Container items = basin.getInputInventory();
        final Map<String, Integer> held = new LinkedHashMap<>();
        for (int slot = 0; slot < items.getContainerSize(); slot++) {
            final ItemStack stack = items.getItem(slot);
            if (!stack.isEmpty()) {
                held.merge(stack.getHoverName().getString(), stack.getCount(), Integer::sum);
            }
        }
        return written(held);
    }

    private static String holds(final @Nullable IItemHandler items) {
        if (items == null) {
            return "";
        }
        final Map<String, Integer> held = new LinkedHashMap<>();
        for (int slot = 0; slot < items.getSlots(); slot++) {
            final ItemStack stack = items.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                held.merge(stack.getHoverName().getString(), stack.getCount(), Integer::sum);
            }
        }
        return written(held);
    }

    private static String stack(final ItemStack stack) {
        return stack.getHoverName().getString() + " x" + stack.getCount();
    }

    /* What a machine holds, as "Iron Ore x16, Coal x4 and 2 more". */
    private static String written(final Map<String, Integer> held) {
        final List<String> parts = new ArrayList<>();
        for (final Map.Entry<String, Integer> entry : held.entrySet()) {
            if (parts.size() == NAMED) {
                parts.add("+" + (held.size() - NAMED));
                break;
            }
            parts.add(entry.getKey() + " x" + entry.getValue());
        }
        return String.join(", ", parts);
    }
}
