/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.storage.SystemShare;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The volume a server's system runs from keeps a share of itself out of the network's storage: filled as far as the
 * network may fill it, the server still has room to write its own files.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SystemShareGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final StorageKey COBBLE = StorageKey.of(Items.COBBLESTONE);

    private SystemShareGameTests() {
    }

    /** A server with no system is as big as its drives; one with a system keeps the system's share of its volume. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void serverStore_keepsAShareOfTheSystemVolumeFree(final GameTestHelper helper) {
        final ServerRackBlockEntity rack =
                TestWorldBuilder.forGameTest(helper).placeSeededRack(new BlockPos(2, 2, 2));
        TestWorldBuilder.takeSystem(rack, 0);
        final long perDrive = DiskSize.TB_1.capacityItems();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerStore blank = rack.getServerStorage(0);
                    helper.assertTrue(blank.capacity() == perDrive * 2,
                            "with no system it is both drives whole; got " + blank.capacity());
                    helper.assertTrue(blank.insert(COBBLE, 1L) == 0L, "and it takes nothing, with no system to keep it");
                    helper.assertTrue(rack.unitHost(0).installOs(
                                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian")),
                            "the system goes on the server's first drive");
                    final ServerStore store = rack.getServerStorage(0);
                    final long share = perDrive * SystemShare.PERCENT / 100L;
                    helper.assertTrue(store.capacity() <= perDrive * 2 - share,
                            "the system's volume keeps its share and the system's own room; capacity "
                                    + store.capacity());
                    helper.assertTrue(store.capacity() > perDrive, "and the other drive is lent whole");
                    final long stored = store.insert(COBBLE, perDrive * 2);
                    helper.assertTrue(stored == store.capacity() && store.count(COBBLE) == stored,
                            "the network fills it only as far as that; stored " + stored);
                    helper.assertTrue(store.insert(COBBLE, 1L) == 0L, "and then takes nothing more");
                    // Half the share is asked for: the installer may have laid a small partition beside the system's.
                    helper.assertTrue(rack.unitHost(0).systemDiskFreeWeight()
                                    >= share * StorageKey.MB_EQ_PER_ITEM / 2L,
                            "the server still has its share to write to; free weight "
                                    + rack.unitHost(0).systemDiskFreeWeight());
                    helper.assertTrue(store.extract(COBBLE, stored) == stored, "and all of it comes out again");
                })
                .thenSucceed();
    }
}
