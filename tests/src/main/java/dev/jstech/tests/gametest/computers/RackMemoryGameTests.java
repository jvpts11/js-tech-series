/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.os.BoardFirmware;
import dev.jstech.computers.rack.ServerConsoles;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ServerStacks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a rack keeps of its servers from one tick to the next is never older than the servers: the disk a server starts
 * from follows what is installed, chosen, formatted, moved and pulled, all in one tick; a board whose firmware is
 * written where it sits lets its server run; and a server no player's system ran on keeps no screen in its session.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class RackMemoryGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos RACK = new BlockPos(2, 2, 2);
    private static final ResourceLocation MC_NET = system("mc_net");
    private static final ResourceLocation UBUNTU = system("ubuntu");
    /* Longer than a rack takes to turn every server on after it is placed. */
    private static final int SETTLE = 4;
    /* Where a session keeps the system a player wrote, and what of it is the screen that system draws on. */
    private static final String PLAYER_SYSTEM = "PlayerSystem";
    private static final List<String> SCREEN = List.of("Rows", "Fore", "Back", "Cursor");

    private RackMemoryGameTests() {
    }

    @GameTest(template = ARENA)
    public static void systemDisk_followsEveryChangeAtOnce(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = rackWith(helper, ServerStacks.defaultServer());
        rack.insertDrive(0, drive());
        rack.insertDrive(0, drive());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    is(helper, rack, null, "no system on either disk");
                    helper.assertTrue(rack.installOs(MC_NET, 1), "installed on the second disk");
                    is(helper, rack, MC_NET, "the second disk's system");
                    helper.assertTrue(rack.installOs(UBUNTU, 0), "installed on the first disk");
                    is(helper, rack, UBUNTU, "the first disk with a system comes before the second");
                    rack.setBootDiskSlot(1);
                    is(helper, rack, MC_NET, "told to start from the second disk");
                    helper.assertTrue(rack.formatDisk(1), "the second disk formatted");
                    is(helper, rack, UBUNTU, "the first disk's system, the only one left");
                    final ItemStack pulled = rack.getFrontSlots().extractItem(0, 1, false);
                    is(helper, rack, null, "the disk with the system pulled out");
                    helper.assertTrue(rack.getFrontSlots().insertItem(0, pulled, false).isEmpty(), "put back");
                    is(helper, rack, UBUNTU, "and back with its disk");
                    final ItemStack server = rack.getServers().extractItem(0, 1, false);
                    is(helper, rack, null, "no server, no system");
                    rack.getServers().setStackInSlot(0, server);
                    is(helper, rack, UBUNTU, "the server back over its disks");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void firmware_writtenWhereItSitsLetsTheServerRun(final GameTestHelper helper) {
        final ItemStack server = ServerStacks.defaultServer();
        ServerItem.replaceBoard(server, BoardFirmware.blanked(ServerItem.board(server)));
        final ServerRackBlockEntity rack = rackWith(helper, server);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.firmwareMissing() && !rack.unitRunning(0),
                            "a server with a blank board only turns its fans");
                    final ItemStack mounted = rack.getServers().getStackInSlot(0);
                    ServerItem.replaceBoard(mounted, BoardFirmware.written(ServerItem.board(mounted)));
                    helper.assertTrue(!rack.firmwareMissing() && rack.unitRunning(0),
                            "its firmware written, it runs without being taken out");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void session_keepsNoScreenNothingWasDrawnOn(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = rackWith(helper, ServerStacks.defaultServer());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    rack.saveWithoutMetadata(helper.getLevel().registryAccess());
                    final CompoundTag session = ServerConsoles.of(rack.getServers().getStackInSlot(0));
                    helper.assertTrue(session != null, "a server that has run keeps a session");
                    final CompoundTag system = session.getCompound(PLAYER_SYSTEM);
                    helper.assertTrue(!system.isEmpty(), "with its part for a system a player writes: "
                            + session.getAllKeys());
                    for (final String screen : SCREEN) {
                        helper.assertTrue(!system.contains(screen), "and no blank screen in it: "
                                + system.getAllKeys());
                    }
                })
                .thenSucceed();
    }

    private static ServerRackBlockEntity rackWith(final GameTestHelper helper, final ItemStack server) {
        helper.setBlock(RACK, ComputingModule.SERVER_RACK.get());
        if (!(helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no server rack placed");
        }
        rack.getServers().setStackInSlot(0, server);
        return rack;
    }

    private static ItemStack drive() {
        return new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
    }

    private static void is(final GameTestHelper helper, final ServerRackBlockEntity rack,
                           final ResourceLocation system, final String why) {
        final ResourceLocation found = rack.installedOsId();
        helper.assertTrue(system == null ? found == null : system.equals(found), why + ": found " + found);
    }

    private static ResourceLocation system(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
