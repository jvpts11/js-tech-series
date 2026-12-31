/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.CoolingItems;
import dev.jstech.computers.ExaBoards;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.ExaProcessors;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.block.SubframeBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.SubframeBlockEntity;
import dev.jstech.computers.client.MainframeScreen;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Subframes as the player sees them: every age's cabinet running with its door shut, then open on its supply, its
 * disks and its board; one with the Mainframe's modules at both sides; and its assembly window with the second supply.
 */
public final class SubframeClientTests {

    private static final int SETTLE = 6;
    private static final int SPACING = 3;
    private static final int ROW_Z = 4;
    /* Long enough for the door to swing all the way. */
    private static final int SWING = 24;
    private static final int RUNS_WITHIN = 100;
    /** The six cabinets, each with a server's build of its own age. */
    private static final List<Cabinet> CABINETS = List.of(
            new Cabinet("vintage", ComputingModule.VINTAGE_SUBFRAME, HardwareItems.MOTHERBOARD_EEB_VINTAGE,
                    HardwareItems.CPU_INTEGRA_PENTIX_PRO_200, CoolingItems.VINTAGE_STOCK_COOLER, HardwareItems.RAM_SIMM_16,
                    HardwareItems.PSU_300),
            new Cabinet("legacy", ComputingModule.LEGACY_SUBFRAME, HardwareItems.MOTHERBOARD_EATX_LEGACY_604,
                    HardwareItems.CPU_INTEGRA_SERVO_2800, CoolingItems.LEGACY_STOCK_COOLER, HardwareItems.RAM_DDR_1024,
                    HardwareItems.PSU_500B),
            new Cabinet("transition", ComputingModule.TRANSITION_SUBFRAME, HardwareItems.MOTHERBOARD_EEB_T_1366,
                    HardwareItems.CPU_INTEGRA_SERVO_5570, CoolingItems.TRANSITION_STOCK_COOLER,
                    HardwareItems.RAM_DDR3_4096, HardwareItems.PSU_2000P),
            new Cabinet("standard", ComputingModule.SUBFRAME, ComputingModule.MOTHERBOARD_EEB_S_2011,
                    ComputingModule.CPU_SERVO_2620, CoolingItems.STANDARD_TOWER_COOLER, ComputingModule.RAM_DDR3_8192,
                    HardwareItems.PSU_2000P),
            new Cabinet("advanced", ComputingModule.ADVANCED_SUBFRAME, HardwareItems.MOTHERBOARD_EEB_A_SP3,
                    HardwareItems.CPU_VELOCION_EPIC_7302, CoolingItems.ADVANCED_TOWER_COOLER,
                    HardwareItems.RAM_DDR4_65536_RDIMM, HardwareItems.PSU_2000P),
            new Cabinet("exa", ComputingModule.EXA_SUBFRAME, ExaBoards.MOTHERBOARD_EEB_EXA_DUAL_SP7,
                    ExaProcessors.CPU_VELOCION_EPIC_9996, CoolingItems.EXA_TOWER_COOLER,
                    HardwareItems.RAM_DDR5_65536_RDIMM, ExaModules.PSU_5500T));

    private SubframeClientTests() {
    }

    @ClientTest(timeoutTicks = 1_200)
    public static void subframes_ofEveryAgeStandShutAndOpen(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            for (int i = 0; i < CABINETS.size(); i++) {
                final Cabinet cabinet = CABINETS.get(i);
                final SubframeBlockEntity subframe = raise(world, origin(i), cabinet.block().get());
                cabinet.install(subframe.getHardware());
                subframe.togglePower();
            }
        }).thenWaitUntil(() -> IntStream.range(0, CABINETS.size()).allMatch(i -> runs(ctx, origin(i))),
                RUNS_WITHIN, "every Subframe to run, as the player sees it");
        ctx.thenTeleport(SETTLE, new BlockPos(SPACING * CABINETS.size() / 2 - 1, 2, ROW_Z + 9), Direction.NORTH)
                .thenScreenshot(SETTLE, "subframes-row");
        for (int i = 0; i < CABINETS.size(); i++) {
            final BlockPos at = origin(i);
            ctx.thenTeleport(SETTLE, at.south(3), Direction.NORTH)
                    .thenScreenshot(SETTLE, "subframe-" + CABINETS.get(i).name() + "-shut")
                    .thenBuild(0, world -> world.blockEntity(at, SubframeBlockEntity.class).toggleServicePanel())
                    .thenScreenshot(SWING, "subframe-" + CABINETS.get(i).name() + "-open")
                    .thenBuild(0, world -> world.blockEntity(at, SubframeBlockEntity.class).toggleServicePanel());
        }
    }

    @ClientTest(timeoutTicks = 600)
    public static void subframe_withModulesAndItsWindow(final ClientTestContext ctx) {
        final BlockPos at = new BlockPos(6, 2, ROW_Z);
        ctx.thenBuild(0, world -> {
            final SubframeBlockEntity subframe = raise(world, at, ComputingModule.SUBFRAME.get());
            CABINETS.get(3).install(subframe.getHardware());
            subframe.getHardware().setStackInSlot(SubframeBlockEntity.GPU_SLOTS_START,
                    new ItemStack(ComputingModule.GPU_HD_7970.get()));
            subframe.installOs(EraKit.NETWORK_OS);
            // Its Mainframe, behind it, on the backbone that meets both.
            world.placeRunningMainframe(new BlockPos(2, 2, ROW_Z - 2)).setCustomName("exa-main");
            for (int x = 3; x <= at.getX(); x++) {
                world.setBlock(new BlockPos(x, 2, ROW_Z - 2), ComputingModule.HBW_CABLE);
            }
            subframe.spare().setStackInSlot(0, new ItemStack(HardwareItems.PSU_2000P.get()));
            subframe.togglePower();
            module(world, at, MainframeSide.LEFT, MainframeModuleKind.STORAGE);
            module(world, at, MainframeSide.RIGHT, MainframeModuleKind.POWER);
        }).thenWaitUntil(() -> runs(ctx, at), RUNS_WITHIN, "the Subframe to run");
        ctx.thenTeleport(SETTLE, at.south(4), Direction.NORTH).thenScreenshot(SETTLE, "subframe-with-modules")
                // The first click opens the door, the second what is behind it.
                .thenRightClickFront(SETTLE, at, 32, 32)
                .thenWaitUntil(() -> ctx.mc().level.getBlockEntity(ctx.abs(at)) instanceof SubframeBlockEntity
                        subframe && subframe.servicePanelOff(), RUNS_WITHIN, "the door to open")
                .thenRightClickFront(SETTLE, at, 32, 32)
                .thenAwaitScreen(MainframeScreen.class, RUNS_WITHIN)
                .thenScreenshot(SWING, "subframe-window")
                .then(0, () -> ctx.player().closeContainer())
                .thenScreenshot(2, "subframe-open-beside-modules");
    }

    private static SubframeBlockEntity raise(final TestWorldBuilder world, final BlockPos at,
                                             final SubframeBlock block) {
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
                Direction.SOUTH);
        world.setBlock(at, state);
        block.setPlacedBy(world.level(), world.absolute(at), state, null, ItemStack.EMPTY);
        return world.blockEntity(at, SubframeBlockEntity.class);
    }

    private static void module(final TestWorldBuilder world, final BlockPos subframe, final MainframeSide side,
                               final MainframeModuleKind kind) {
        final BlockPos at = MainframeModuleStructure.place(subframe, Direction.SOUTH, side, 1, 0);
        final MainframeModuleBlock block = MainframeModules.block(kind, MainframeStyle.STANDARD);
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
                Direction.SOUTH);
        world.setBlock(at, state);
        block.setPlacedBy(world.level(), world.absolute(at), state, null, ItemStack.EMPTY);
    }

    private static BlockPos origin(final int index) {
        return new BlockPos(index * SPACING, 2, ROW_Z);
    }

    private static boolean runs(final ClientTestContext ctx, final BlockPos relative) {
        return ctx.mc().level != null && ctx.mc().level.getBlockEntity(ctx.abs(relative))
                instanceof MainframeBlockEntity mainframe && mainframe.visualRunning() && mainframe.visualBuildValid();
    }

    /** A cabinet and the parts of its age it is built with, a processor and a cooler on every socket it has. */
    private record Cabinet(String name, BlockEntry<SubframeBlock> block, Supplier<? extends Item> board,
                           Supplier<? extends Item> cpu, Supplier<? extends Item> cooler, Supplier<? extends Item> ram,
                           Supplier<? extends Item> psu) {

        void install(final ItemStackHandler slots) {
            slots.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT, new ItemStack(board.get()));
            final int sockets = HardwareRegistry.board(new ItemStack(board.get())).cpuSlots();
            for (int k = 0; k < sockets; k++) {
                slots.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START + k, new ItemStack(cpu.get()));
                slots.setStackInSlot(MainframeBlockEntity.COOLER_SLOTS_START + k, new ItemStack(cooler.get()));
            }
            for (int k = 0; k < MainframeBlockEntity.RAM_SLOTS; k++) {
                slots.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START + k, new ItemStack(ram.get()));
            }
            slots.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(psu.get()));
            for (int k = 0; k < MainframeBlockEntity.DISK_SLOTS; k++) {
                slots.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START + k,
                        new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
            }
        }
    }
}
