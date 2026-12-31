/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.chain.machine.ChainShapes;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.multiblock.MultiblockPatterns;
import dev.jstech.core.multiblock.ShapeMatch;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;

/**
 * A chain machine stood up in a test's arena (computers/docs/design/survival.md): its blocks laid as its shape has
 * them, its front to the north and its front west corner at {@link #CORNER}, round its own terminal.
 */
public final class ChainMachineSite {

    /** Where a machine's front west corner stands, its front to the north. */
    public static final BlockPos CORNER = new BlockPos(2, 1, 2);
    /* The machines that serve every era and came only with the Exa. */
    private static final Set<String> EXAS_OWN = Set.of("hybrid_bonder", "fibre_draw_tower");
    /*
     * The most any machine is long and deep, as the Large Prebuilder, and tall, as the Fibre Draw Tower, which clearing
     * the arena covers.
     */
    private static final int LONGEST = 7;
    private static final int TALLEST = 6;

    private ChainMachineSite() {
    }

    /** The machine of {@code id}. */
    public static ChainMachine machine(final String id) {
        return ChainMachines.byId(id).orElseThrow();
    }

    /**
     * The era {@code machine} is first built in, whose shelf it is on and whose upgrades it takes: its own, when each
     * era has one of it; the Exa for the two machines that came with it; the Vintage for the rest.
     */
    public static Era firstEra(final ChainMachine machine) {
        if (machine.era() != null) {
            return machine.era();
        }
        return EXAS_OWN.contains(machine.id()) ? HardwareEra.EXA : HardwareEra.VINTAGE;
    }

    /**
     * Builds {@code machine} round its own terminal, its shape standing whole, which the terminal forms a few ticks on;
     * its terminal's place.
     */
    public static BlockPos formed(final GameTestHelper helper, final ChainMachine machine) {
        return formed(helper, machine, CORNER);
    }

    /** The same, its front west corner at {@code corner}, for an arena with other things at {@link #CORNER}. */
    public static BlockPos formed(final GameTestHelper helper, final ChainMachine machine, final BlockPos corner) {
        final BlockPos terminal = build(helper, machine, corner);
        helper.assertTrue(stands(helper, machine, terminal), machine.id() + " stands whole");
        return terminal;
    }

    /** Whether {@code machine}'s shape stands whole round its terminal at {@code terminal}, as the terminal checks. */
    public static boolean stands(final GameTestHelper helper, final ChainMachine machine, final BlockPos terminal) {
        return MultiblockPatterns.get(machine.patternId()).map(pattern -> pattern.check(MultiblockPatterns.provider(
                helper.getLevel()), helper.absolutePos(terminal).asLong()) instanceof ShapeMatch.Formed).orElse(false);
    }

    /** Lays {@code machine}'s blocks at {@link #CORNER} facing north, its own terminal at its place; that place. */
    public static BlockPos build(final GameTestHelper helper, final ChainMachine machine) {
        return build(helper, machine, CORNER);
    }

    /** The same, its front west corner at {@code corner}. */
    public static BlockPos build(final GameTestHelper helper, final ChainMachine machine, final BlockPos corner) {
        return lay(machine, corner, helper::setBlock);
    }

    /** The same through {@code put}, as a client test's world lays blocks; the places left free are not touched. */
    public static BlockPos lay(final ChainMachine machine, final BlockPos corner,
                               final BiConsumer<BlockPos, BlockState> put) {
        BlockPos terminal = corner;
        final List<List<String>> layers = machine.layers();
        for (int y = 0; y < layers.size(); y++) {
            for (int z = 0; z < layers.get(y).size(); z++) {
                final String row = layers.get(y).get(z);
                for (int x = 0; x < row.length(); x++) {
                    final BlockPos at = corner.offset(x, y, z);
                    final char letter = row.charAt(x);
                    if (letter == ChainShapes.FREE) {
                        continue;
                    }
                    if (letter == '#') {
                        terminal = at;
                    }
                    final Block block = letter == '#' ? ChainMachines.terminalOf(machine).get()
                            : ChainMachineBlocks.byId(machine.legend().get(letter)).get();
                    final BlockState state = block.defaultBlockState();
                    put.accept(at, state.hasProperty(HorizontalDirectionalBlock.FACING)
                            ? state.setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH) : state);
                }
            }
        }
        return terminal;
    }

    /** The place of the first block of {@code id} in {@code machine}'s shape, as {@link #build} lays it. */
    public static BlockPos place(final ChainMachine machine, final String id) {
        final List<List<String>> layers = machine.layers();
        for (int y = 0; y < layers.size(); y++) {
            for (int z = 0; z < layers.get(y).size(); z++) {
                final String row = layers.get(y).get(z);
                for (int x = 0; x < row.length(); x++) {
                    if (id.equals(machine.legend().get(row.charAt(x)))) {
                        return CORNER.offset(x, y, z);
                    }
                }
            }
        }
        throw new IllegalArgumentException(machine.id() + " has no " + id);
    }

    /**
     * The side the port at {@code at}, a place in the world, opens on for {@code capability}: a port meets what stands
     * against the faces its model draws it on alone, so a pipe, a bus or a test asks there. Up when it opens there or
     * on no side at all, so a port that opens nowhere is still asked, and found wanting.
     */
    public static <T> Direction portSide(final GameTestHelper helper, final BlockPos at,
                                         final BlockCapability<T, Direction> capability) {
        if (helper.getLevel().getCapability(capability, at, Direction.UP) != null) {
            return Direction.UP;
        }
        for (final Direction side : Direction.values()) {
            if (helper.getLevel().getCapability(capability, at, side) != null) {
                return side;
            }
        }
        return Direction.UP;
    }

    /** Clears the arena where a machine stood. */
    public static void clear(final GameTestHelper helper) {
        for (int y = 0; y < TALLEST; y++) {
            for (int z = 0; z < LONGEST; z++) {
                for (int x = 0; x < LONGEST; x++) {
                    helper.setBlock(CORNER.offset(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    /** The machine whose terminal is at {@code terminal}. */
    public static ChainMachineBlockEntity machineAt(final GameTestHelper helper, final BlockPos terminal) {
        return (ChainMachineBlockEntity) helper.getBlockEntity(terminal);
    }

    /** Whether the machine's outputs hold at least {@code count} of {@code item}. */
    public static boolean holds(final ChainMachineBlockEntity machine, final Item item, final int count) {
        return made(machine, item).getCount() >= count;
    }

    /** What the machine's outputs hold of {@code item}, all of it; empty for none. */
    public static ItemStack made(final ChainMachineBlockEntity machine, final Item item) {
        int found = 0;
        ItemStack first = ItemStack.EMPTY;
        for (int slot = 0; slot < machine.getInventory().getSlots(); slot++) {
            final ItemStack stack = machine.getInventory().getStackInSlot(slot);
            if (stack.is(item) && machine.layout().isOutput(slot)) {
                found += stack.getCount();
                first = first.isEmpty() ? stack : first;
            }
        }
        return found == 0 ? ItemStack.EMPTY : first.copyWithCount(found);
    }
}
