/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.ServerDrivesHandler;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ServerStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A server's drives go with it (computers/docs/design/servers-and-racks.md): a broken rack's servers fall out with
 * their drives inside, the server's assembly screen puts drives into its item and takes them out, and a server
 * carrying drives seated in an Immersion Tank puts them into that seat's bays.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ServerDrivesGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos RACK = new BlockPos(2, 1, 2);
    private static final BlockPos TANK = new BlockPos(3, 1, 2);

    private ServerDrivesGameTests() {
    }

    @GameTest(template = ARENA)
    public static void brokenRack_dropsItsServersWithTheirDrivesInside(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = place(helper, ComputingModule.SERVER_RACK.get(), RACK,
                ServerRackBlockEntity.class);
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        rack.insertDrive(0, drive());
        rack.insertDrive(0, drive());
        helper.getLevel().destroyBlock(helper.absolutePos(RACK), true);
        final AABB around = new AABB(helper.absolutePos(RACK)).inflate(4.0);
        ItemStack server = ItemStack.EMPTY;
        int looseDrives = 0;
        for (final ItemEntity entity : helper.getLevel().getEntitiesOfClass(ItemEntity.class, around)) {
            if (entity.getItem().is(ComputingModule.SERVER.get())) {
                server = entity.getItem();
            } else if (DriveVolumes.isDisk(entity.getItem())) {
                looseDrives += entity.getItem().getCount();
            }
        }
        final ItemContainerContents carried = server.get(ComputingComponents.SERVER_DRIVES.get());
        helper.assertTrue(carried != null && carried.nonEmptyStream().count() == 2,
                "the server fell out with its two drives inside; got " + carried);
        helper.assertTrue(looseDrives == 0, "and no drive fell out loose; got " + looseDrives);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void assemblyHandler_putsDrivesIntoTheServersItem(final GameTestHelper helper) {
        final ItemStack server = new ItemStack(ComputingModule.STORAGE_SERVER.get());
        final ServerDrivesHandler bays = new ServerDrivesHandler(() -> server, () -> { });
        helper.assertTrue(bays.getSlots() == 10, "a storage server's ten bays of its own; got " + bays.getSlots());
        helper.assertTrue(bays.insertItem(3, drive(), false).isEmpty(), "a drive goes into its fourth bay");
        final ItemContainerContents carried = server.get(ComputingComponents.SERVER_DRIVES.get());
        helper.assertTrue(carried != null && DriveVolumes.isDisk(carried.getStackInSlot(3))
                && carried.nonEmptyStream().count() == 1, "the item carries it in that bay; got " + carried);
        helper.assertTrue(!bays.insertItem(3, drive(), false).isEmpty(), "a bay holds one drive");
        helper.assertTrue(DriveVolumes.isDisk(bays.extractItem(3, 1, false))
                && !server.has(ComputingComponents.SERVER_DRIVES.get()), "taken out, the item carries none");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void assemblyHandler_takesNoDriveNewerThanTheServer(final GameTestHelper helper) {
        final ItemStack vintage = new ItemStack(ComputingModule.VINTAGE_STORAGE_SERVER.get());
        final ServerDrivesHandler bays = new ServerDrivesHandler(() -> vintage, () -> { });
        helper.assertFalse(bays.isItemValid(0, drive()), "a Vintage server's bays take no NVMe drive");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void tankSeat_takesTheDrivesTheServerCarries(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = place(helper, ComputingModule.IMMERSION_TANK.get(), TANK,
                ImmersionTankBlockEntity.class);
        final ItemStack server = ServerStacks.defaultServer();
        new ServerDrivesHandler(() -> server, () -> { }).insertItem(0, drive(), false);
        helper.assertTrue(tank.getServers().insertItem(2, server, false).isEmpty(), "the tank seats the server");
        helper.assertTrue(DriveVolumes.isDisk(tank.getFrontSlots().getStackInSlot(2 * RackLayout.SLOTS_PER_U))
                        && !tank.getServers().getStackInSlot(2).has(ComputingComponents.SERVER_DRIVES.get()),
                "its drive went into its seat's first bay");
        helper.succeed();
    }

    /* {@code block} facing north at {@code at}, raised whole as a player's placing raises it. */
    private static <T> T place(final GameTestHelper helper, final Block block, final BlockPos at, final Class<T> type) {
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
        if (!type.isInstance(helper.getBlockEntity(at))) {
            throw new IllegalStateException("no " + type.getSimpleName() + " at " + at);
        }
        return type.cast(helper.getBlockEntity(at));
    }

    private static ItemStack drive() {
        return new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
    }
}
