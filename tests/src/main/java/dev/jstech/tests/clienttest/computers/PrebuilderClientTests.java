/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.chain.machine.PrebuilderBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Prebuilder puts a rack server together as it does a tower (computers/docs/design/survival.md): its chassis comes
 * up open, standing on its side, and the arms bring the board, the processors, the memory, the cards, the supply and
 * the drives to their places one by one.
 */
public final class PrebuilderClientTests {

    private static final int SETTLE = 4;
    private static final int WAIT = 1_200;
    private static final BlockPos CORNER = new BlockPos(2, 2, 4);
    private static final BlockPos IN_FRONT = CORNER.offset(1, 0, -2);
    /* How far through the server each picture is taken, closer together as a computer's cables go in. */
    private static final float[] MOMENTS = {0.06F, 0.2F, 0.35F, 0.5F, 0.55F, 0.6F, 0.64F, 0.68F, 0.72F, 0.75F, 0.8F,
        0.9F};

    private PrebuilderClientTests() {
    }

    @ClientTest(timeoutTicks = 4800)
    public static void prebuilder_putsAServerTogetherPartByPart(final ClientTestContext ctx) {
        builds(ctx, "prebuilder-server", List.of(new ItemStack(ComputingModule.SERVER.get()),
                new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get()),
                new ItemStack(ComputingModule.CPU_SERVO_2690.get(), 2),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 8),
                new ItemStack(ComputingModule.GPU_HD_7970.get(), 2), new ItemStack(ComputingModule.PSU_650G.get()),
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.TB_1), 2),
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.TB_1), 2)));
    }

    /** A computer goes together part by part as a server does, its parts on the trays and in the arms. */
    @ClientTest(timeoutTicks = 4800)
    public static void prebuilder_putsAComputerTogetherPartByPart(final ClientTestContext ctx) {
        builds(ctx, "prebuilder-computer", List.of(new ItemStack(ComputingModule.PERSONAL_COMPUTER.get()),
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get()),
                new ItemStack(HardwareItems.CPU_INTEGRA_CENTRO_C5_4690K.get()),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 2),
                new ItemStack(ComputingModule.GPU_HD_7970.get()), new ItemStack(ComputingModule.PSU_650G.get()),
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.TB_1))));
    }

    @ClientTest(timeoutTicks = 4800)
    public static void prebuilder_putsAStorageServerOfTheVintageTogether(final ClientTestContext ctx) {
        builds(ctx, "prebuilder-vintage", List.of(new ItemStack(ComputingModule.VINTAGE_COMPUTE_SERVER.get()),
                new ItemStack(HardwareItems.MOTHERBOARD_EEB_VINTAGE.get()),
                new ItemStack(HardwareItems.CPU_INTEGRA_PENTIX_PRO_200.get(), 2),
                new ItemStack(HardwareItems.RAM_EDO_32.get(), 4),
                new ItemStack(HardwareItems.PSU_300.get())));
    }

    /* Builds the server of {@code kit}, its case first, and shoots it at every moment. */
    private static void builds(final ClientTestContext ctx, final String label, final List<ItemStack> kit) {
        final ChainMachine machine = ChainMachines.byId("prebuilder").orElseThrow();
        final BlockPos terminal = terminalOf(machine);
        ctx.thenGive(0)
                .thenBuild(0, world -> build(world, machine))
                .thenWaitUntilServer(level -> prebuilder(ctx, level, terminal).formed(), SETTLE * 30,
                        "the Prebuilder to form", level -> "it stands unformed")
                .thenServer(SETTLE, level -> {
                    for (final ItemStack part : kit) {
                        final ItemStack left = ItemHandlerHelper.insertItem(
                                prebuilder(ctx, level, terminal).getInventory(), part.copy(), false);
                        ctx.assertTrue(left.isEmpty(), "the Prebuilder takes " + part);
                    }
                })
                .thenTeleport(SETTLE, IN_FRONT, Direction.SOUTH)
                .then(SETTLE, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(CORNER.offset(1, 1, 0))).add(0, -0.35, 0)))
                .thenWaitUntilServer(level -> prebuilder(ctx, level, terminal).status() == MachineStatus.WORKING, WAIT,
                        "the Prebuilder to build it", level -> "status " + prebuilder(ctx, level, terminal).status());
        for (final float moment : MOMENTS) {
            ctx.thenWaitUntil(() -> ctx.mc().level.getBlockEntity(ctx.abs(terminal))
                            instanceof PrebuilderBlockEntity shown && shown.done() >= moment, WAIT,
                    "the server to be " + moment + " done")
                    .thenScreenshot(0, label + "-" + Math.round(moment * 100));
        }
    }

    private static PrebuilderBlockEntity prebuilder(final ClientTestContext ctx, final ServerLevel level,
                                                    final BlockPos terminal) {
        return (PrebuilderBlockEntity) TestWorldBuilder.at(level, ctx.origin()).blockEntity(terminal,
                ChainMachineBlockEntity.class);
    }

    /* Lays {@code machine}'s blocks from {@link #CORNER} facing north, its Machine Terminal at its place. */
    private static void build(final TestWorldBuilder world, final ChainMachine machine) {
        final List<List<String>> layers = machine.layers();
        for (int y = 0; y < layers.size(); y++) {
            for (int z = 0; z < layers.get(y).size(); z++) {
                final String row = layers.get(y).get(z);
                for (int x = 0; x < row.length(); x++) {
                    final char letter = row.charAt(x);
                    final Block block = letter == '#' ? ChainMachines.terminalOf(machine).get()
                            : ChainMachineBlocks.byId(machine.legend().get(letter)).get();
                    final BlockState state = block.defaultBlockState();
                    world.setBlock(CORNER.offset(x, y, z), state.hasProperty(HorizontalDirectionalBlock.FACING)
                            ? state.setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH) : state);
                }
            }
        }
    }

    /* Where {@link #build} lays the Machine Terminal of {@code machine}. */
    private static BlockPos terminalOf(final ChainMachine machine) {
        final List<List<String>> layers = machine.layers();
        for (int y = 0; y < layers.size(); y++) {
            for (int z = 0; z < layers.get(y).size(); z++) {
                final int x = layers.get(y).get(z).indexOf('#');
                if (x >= 0) {
                    return CORNER.offset(x, y, z);
                }
            }
        }
        throw new IllegalArgumentException(machine.id() + " has no terminal");
    }
}
