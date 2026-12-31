/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.create.PortableComputationalInterfaceBlock;
import dev.jstech.computers.program.Programs;
import dev.jstech.tests.testkit.TestCables;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;

/**
 * Two places a long-distance line apart, in the {@code wan} arena: near, a WAN Gateway Computer facing north whose port
 * 1 takes the line, its Mainframe on the backbone at its east end; far, a gateway facing south whose port 4 takes the
 * other end of the line, its Mainframe and a seeded rack beside it. Each piece is laid on its own, so a test leaves out
 * what it is about (the far Mainframe, for an extension).
 */
public final class WanFixtures {

    public static final BlockPos NEAR_GATEWAY = new BlockPos(4, 2, 1);
    public static final BlockPos NEAR_MAINFRAME = new BlockPos(7, 2, 1);
    public static final BlockPos FAR_GATEWAY = new BlockPos(4, 2, 7);
    public static final BlockPos FAR_MAINFRAME = new BlockPos(8, 2, 7);
    public static final BlockPos FAR_RACK = new BlockPos(8, 2, 9);
    public static final BlockPos NEAR_RACK = new BlockPos(7, 2, 3);
    /** The near gateway's port the line takes, and the far one's. */
    public static final int NEAR_PORT = 1;
    public static final int FAR_PORT = 4;
    /** The two Portable Computational Interfaces a docked line crosses: the near run's end, and the far run's start. */
    public static final BlockPos DOCK_NEAR = new BlockPos(2, 2, 4);
    public static final BlockPos DOCK_FAR = new BlockPos(2, 2, 5);
    /* The line, from the back of the near port 1 round to the back of the far port 4, touching no other port. */
    private static final List<BlockPos> LINE = List.of(new BlockPos(2, 2, 3), new BlockPos(2, 2, 4),
            new BlockPos(2, 2, 5), new BlockPos(3, 2, 5));
    /*
     * The same line laid as two runs either side of the docked interfaces: the near one up to the back of the first,
     * the far one from the back of the second, over its top and down to the back of the far port 4.
     */
    private static final List<BlockPos> NEAR_RUN = List.of(new BlockPos(2, 2, 3));
    private static final List<BlockPos> FAR_RUN = List.of(new BlockPos(2, 2, 6), new BlockPos(2, 3, 6),
            new BlockPos(2, 3, 5), new BlockPos(3, 3, 5), new BlockPos(3, 2, 5));

    private WanFixtures() {
    }

    /** Two networks joined by their gateways, each with a Mainframe and a rack, for a test in any world. */
    public record Joined(MainframeBlockEntity near, ServerRackBlockEntity nearRack, WanGatewayBlockEntity nearGateway,
                         MainframeBlockEntity far, ServerRackBlockEntity farRack, WanGatewayBlockEntity farGateway) {
    }

    /** The whole of both places and the line between them, as the parts below build them one by one. */
    public static Joined joined(final TestWorldBuilder world) {
        final MainframeBlockEntity near = world.placeMainframeWithSystem(NEAR_MAINFRAME, TestWorldBuilder.NETWORK_OS);
        final WanGatewayBlockEntity nearGateway = gateway(world, NEAR_GATEWAY, Direction.NORTH, NEAR_PORT);
        world.setBlock(new BlockPos(6, 2, 1), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(7, 2, 2), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity nearRack = world.placeSeededRack(NEAR_RACK, Direction.SOUTH);
        final MainframeBlockEntity far = world.placeMainframeWithSystem(FAR_MAINFRAME, TestWorldBuilder.NETWORK_OS);
        final WanGatewayBlockEntity farGateway = gateway(world, FAR_GATEWAY, Direction.SOUTH, FAR_PORT);
        world.setBlock(new BlockPos(7, 2, 7), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(8, 2, 8), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity farRack = world.placeSeededRack(FAR_RACK, Direction.SOUTH);
        LINE.forEach(at -> world.setBlock(at, ComputingModule.VLDC_CABLE));
        return new Joined(near, nearRack, nearGateway, far, farRack, farGateway);
    }

    /** The near gateway, running MC-NET and BorderLink, a VLDC Card for its port 1, the backbone at its east end. */
    public static WanGatewayBlockEntity nearGateway(final GameTestHelper helper) {
        final WanGatewayBlockEntity gateway = gateway(helper, NEAR_GATEWAY, Direction.NORTH, NEAR_PORT);
        TestCables.lay(helper, new BlockPos(6, 2, 1), ComputingModule.HBW_CABLE);
        return gateway;
    }

    /** The far gateway, the same, with VLDC Cards for its four ports and the backbone at its east end. */
    public static WanGatewayBlockEntity farGateway(final GameTestHelper helper) {
        final WanGatewayBlockEntity gateway = gateway(helper, FAR_GATEWAY, Direction.SOUTH, FAR_PORT);
        TestCables.lay(helper, new BlockPos(7, 2, 7), ComputingModule.HBW_CABLE);
        return gateway;
    }

    /** The near place's Mainframe, at the end of its backbone, running a network system. */
    public static MainframeBlockEntity nearMainframe(final GameTestHelper helper) {
        return TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(NEAR_MAINFRAME,
                TestWorldBuilder.NETWORK_OS);
    }

    /** The far place's Mainframe. */
    public static MainframeBlockEntity farMainframe(final GameTestHelper helper) {
        return TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(FAR_MAINFRAME,
                TestWorldBuilder.NETWORK_OS);
    }

    /** A rack on the near place's backbone, behind its Mainframe, with a server and its drives. */
    public static ServerRackBlockEntity nearRack(final GameTestHelper helper) {
        TestCables.lay(helper, new BlockPos(7, 2, 2), ComputingModule.HBW_CABLE);
        return TestWorldBuilder.forGameTest(helper).placeSeededRack(NEAR_RACK, Direction.SOUTH);
    }

    /** A rack on the far place's backbone, past its Mainframe, with a server and its drives. */
    public static ServerRackBlockEntity farRack(final GameTestHelper helper) {
        TestCables.lay(helper, new BlockPos(8, 2, 8), ComputingModule.HBW_CABLE);
        return TestWorldBuilder.forGameTest(helper).placeSeededRack(FAR_RACK, Direction.SOUTH);
    }

    /**
     * A running Crafting Computer on the far place's network, east of its Mainframe: the backbone on to a Personal
     * Router, and an Ethernet cable from it to the computer's rear. What a test has crafted there, it makes.
     */
    public static CraftingComputerBlockEntity farCraftingComputer(final GameTestHelper helper) {
        return craftingComputerPast(helper, FAR_MAINFRAME);
    }

    /** One on the near place's network, east of its Mainframe the same way. */
    public static CraftingComputerBlockEntity nearCraftingComputer(final GameTestHelper helper) {
        return craftingComputerPast(helper, NEAR_MAINFRAME);
    }

    /** The long-distance line between the two ports, of the Standard's VLDC. */
    public static void line(final GameTestHelper helper) {
        for (final BlockPos at : LINE) {
            TestCables.lay(helper, at, ComputingModule.VLDC_CABLE);
        }
    }

    /** One of the line's cables, the one in the middle. */
    public static BlockPos middleOfLine() {
        return LINE.get(1);
    }

    /**
     * The line laid as two runs of VLDC, each ending at the back of a Portable Computational Interface, the two
     * interfaces docked face to face between them, as a train's at a station.
     */
    public static void dockedLine(final GameTestHelper helper) {
        for (final BlockPos at : NEAR_RUN) {
            TestCables.lay(helper, at, ComputingModule.VLDC_CABLE);
        }
        for (final BlockPos at : FAR_RUN) {
            TestCables.lay(helper, at, ComputingModule.VLDC_CABLE);
        }
        helper.setBlock(DOCK_NEAR, IntegrationBlocks.PCI.get().defaultBlockState()
                .setValue(PortableComputationalInterfaceBlock.FACING, Direction.SOUTH));
        helper.setBlock(DOCK_FAR, IntegrationBlocks.PCI.get().defaultBlockState()
                .setValue(PortableComputationalInterfaceBlock.FACING, Direction.NORTH));
    }

    private static CraftingComputerBlockEntity craftingComputerPast(final GameTestHelper helper,
                                                                    final BlockPos mainframe) {
        TestCables.lay(helper, mainframe.east(), ComputingModule.HBW_CABLE);
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(mainframe.east(2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, mainframe.east(3), ComputingModule.ETHERNET_CABLE);
        return world.placeRunningCraftingComputer(mainframe.east(4));
    }

    /*
     * A Standard gateway at {@code origin}, formed, built with a disk, switched on with MC-NET and BorderLink, and a
     * VLDC Card in each slot up to the one for {@code port}.
     */
    private static WanGatewayBlockEntity gateway(final GameTestHelper helper, final BlockPos origin,
                                                 final Direction facing, final int port) {
        return gateway(TestWorldBuilder.forGameTest(helper), origin, facing, port);
    }

    private static WanGatewayBlockEntity gateway(final TestWorldBuilder world, final BlockPos origin,
                                                 final Direction facing, final int port) {
        final WanGatewayBlockEntity gateway = NetworkFixtures.formRunningGateway(world, origin, facing);
        gateway.getInventory().setStackInSlot(AbstractCabinetComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        for (int k = 0; k < port; k++) {
            gateway.getInventory().setStackInSlot(AbstractCabinetComputerBlockEntity.GPU_SLOTS_START + k,
                    new ItemStack(ComputingModule.VLDC_CARD.get()));
        }
        if (!gateway.installOs(TestWorldBuilder.NETWORK_OS)) {
            throw new IllegalStateException("could not install the network system on the gateway at " + origin);
        }
        gateway.console().install(Programs.BORDERLINK.toString());
        return gateway;
    }
}
