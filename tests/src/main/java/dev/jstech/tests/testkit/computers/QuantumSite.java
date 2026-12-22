/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.QuantumDevices;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.hardware.QpuSpec;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.matter.IMatterHandler;
import dev.jstech.core.matter.MatterCapabilities;
import dev.jstech.core.matter.MatterStack;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * A quantum computer stood up in a test's arena (computers/docs/design/quantum.md), its front to the south and its
 * back, where its ports are, to the network the kit's fixtures lay along z 2: its data port stands a block south of
 * {@link #CABLE}, where one length of cable joins it to the backbone at (2, 2, 2).
 */
public final class QuantumSite {

    /** Where a data cable goes for it to join a fixture's network. */
    public static final BlockPos CABLE = new BlockPos(2, 2, 3);
    /** Its console, at the foot of its front. */
    public static final BlockPos CONSOLE = new BlockPos(1, 1, 6);
    /** Its ports, all on its back. */
    public static final BlockPos DATA = new BlockPos(2, 2, 4);
    public static final BlockPos HELIUM = new BlockPos(0, 2, 4);
    public static final BlockPos COLD = new BlockPos(0, 1, 4);
    public static final BlockPos WARM = new BlockPos(2, 1, 4);
    public static final BlockPos POWER = new BlockPos(1, 1, 4);
    /** The side its ports open on. */
    public static final Direction BACK = Direction.NORTH;
    /* A kilowatt, which a millibucket of water a second takes away, and the least its water is kept at. */
    private static final int KILOWATT = 1_000;
    private static final int LEAST_WATER = 120;
    /* More cold water than its tank holds, which lasts a Starling the best part of two minutes. */
    private static final int BRIMFUL = 16_000;
    /* Its blocks from the bottom up, each layer's rows from the front, each row from its left as it is looked at. */
    private static final List<List<String>> LAYERS = List.of(
            List.of("a#a", "ara", "wpc"),
            List.of("ggg", "gqg", "deh"),
            List.of("ggg", "gqg", "eee"),
            List.of("aaa", "ara", "aaa"));

    private QuantumSite() {
    }

    /** Lays its blocks and gives it a Starling, switched off, with nothing at its ports; its console. */
    public static QuantumComputerBlockEntity build(final GameTestHelper helper) {
        return build(helper, ExaModules.QPU_STARLING.get());
    }

    /** The same with the processor {@code module}. */
    public static QuantumComputerBlockEntity build(final GameTestHelper helper, final Item module) {
        return raise(helper.getLevel(), helper.absolutePos(BlockPos.ZERO), module);
    }

    /** The same in an arena whose first corner is at {@code origin}, for a test with no GameTest's helper. */
    public static QuantumComputerBlockEntity raise(final ServerLevel level, final BlockPos origin, final Item module) {
        final Map<Character, Block> blocks = Map.of('a', ChainMachineBlocks.MACHINE_CASING.get(),
                'g', Blocks.GLASS, 'q', QuantumDevices.CHANDELIER.get(),
                'r', QuantumDevices.DILUTION_REFRIGERATOR.get(), 'e', QuantumDevices.CONTROL_ELECTRONICS.get(),
                'd', ChainMachineBlocks.DATA_PORT.get(), 'c', ChainMachineBlocks.LIQUID_INLET.get(),
                'w', ChainMachineBlocks.LIQUID_OUTLET.get(), 'p', ChainMachineBlocks.POWER_ENTRY.get(),
                'h', ChainMachineBlocks.GAS_INLET.get());
        for (int y = 0; y < LAYERS.size(); y++) {
            for (int z = 0; z < LAYERS.get(y).size(); z++) {
                final String row = LAYERS.get(y).get(z);
                for (int x = 0; x < row.length(); x++) {
                    // Turned to face south, its left is to the east and its back to the north.
                    level.setBlock(origin.offset(2 - x, 1 + y, 6 - z), row.charAt(x) == '#'
                            ? facing(QuantumDevices.COMPUTER.get()) : facing(blocks.get(row.charAt(x))),
                            Block.UPDATE_ALL);
                }
            }
        }
        final QuantumComputerBlockEntity computer = at(level, origin);
        computer.setModule(new ItemStack(module));
        return computer;
    }

    /** The one stood up in the arena whose first corner is at {@code origin}. */
    public static QuantumComputerBlockEntity at(final ServerLevel level, final BlockPos origin) {
        if (level.getBlockEntity(origin.offset(CONSOLE)) instanceof QuantumComputerBlockEntity computer) {
            return computer;
        }
        throw new IllegalStateException("no quantum computer at " + CONSOLE);
    }

    /** Joins it to a fixture's network with one length of cable. */
    public static void cable(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).setBlock(CABLE, ComputingModule.HBW_CABLE);
    }

    /** Fills its refrigerator's mixture through its gas inlet, and gives how much of the helium it took. */
    public static long fillMixture(final GameTestHelper helper, final long amount) {
        return fillMixture(helper.getLevel(), helper.absolutePos(BlockPos.ZERO), amount);
    }

    /**
     * Tops up its cold water, to two seconds of its processor's so it is soon missed, and takes its warm water away,
     * as its lines do; how much warm water there was.
     */
    public static int water(final GameTestHelper helper) {
        final BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        final QpuSpec spec = at(helper.getLevel(), origin).spec();
        return water(helper.getLevel(), origin, Math.max(LEAST_WATER, spec == null ? 0
                : 2 * spec.watts() / KILOWATT));
    }

    /** Gives a formed one, once, its helium and all the cold water it holds, and has it switched on and cold. */
    public static void provide(final ServerLevel level, final BlockPos origin, final double cold) {
        final QuantumComputerBlockEntity computer = at(level, origin);
        fillMixture(level, origin, QuantumComputerBlockEntity.MIXTURE);
        water(level, origin, BRIMFUL);
        computer.cryostat().restore(cold, cold);
        if (!computer.switchedOn()) {
            computer.togglePower();
        }
    }

    /**
     * Stands one up on a fixture's network, switched on, with water for as long as {@code watered} says, cold and
     * calibrated at once instead of after the six minutes that takes.
     */
    public static QuantumComputerBlockEntity ready(final GameTestHelper helper, final boolean[] watered) {
        return ready(helper, watered, ExaModules.QPU_STARLING.get());
    }

    /** The same with the processor {@code module}. */
    public static QuantumComputerBlockEntity ready(final GameTestHelper helper, final boolean[] watered,
                                                   final Item module) {
        final QuantumComputerBlockEntity computer = build(helper, module);
        cable(helper);
        final boolean[] seen = {false};
        helper.onEachTick(() -> {
            if (!computer.formed()) {
                return;
            }
            if (computer.heldMixture() < QuantumComputerBlockEntity.MIXTURE) {
                fillMixture(helper, QuantumComputerBlockEntity.MIXTURE);
                computer.togglePower();
            }
            if (!seen[0]) {
                // Kept cold until it is seen ready: a second without energy yet would have it calibrated again.
                computer.cryostat().restore(1.0, 1.0);
                seen[0] = computer.ready();
            }
            if (watered[0]) {
                water(helper);
            }
        });
        return computer;
    }

    private static long fillMixture(final ServerLevel level, final BlockPos origin, final long amount) {
        final IMatterHandler inlet = level.getCapability(MatterCapabilities.GAS, origin.offset(HELIUM), BACK);
        if (inlet == null) {
            throw new IllegalStateException("its gas inlet does not open at its back");
        }
        return inlet.insert(new MatterStack(Elements.of(Element.HELIUM), amount), false);
    }

    private static int water(final ServerLevel level, final BlockPos origin, final int kept) {
        final IFluidHandler in = port(level, origin.offset(COLD));
        final int missing = kept - in.getFluidInTank(0).getAmount();
        if (missing > 0) {
            in.fill(new FluidStack(CoolingWater.COLD.get(), missing), FluidAction.EXECUTE);
        }
        return port(level, origin.offset(WARM)).drain(kept, FluidAction.EXECUTE).getAmount();
    }

    private static IFluidHandler port(final ServerLevel level, final BlockPos at) {
        final IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, at, BACK);
        if (handler == null) {
            throw new IllegalStateException("its water port at " + at + " does not open at its back");
        }
        return handler;
    }

    private static BlockState facing(final Block block) {
        final BlockState state = block.defaultBlockState();
        return state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH) : state;
    }
}
