/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.menu.ServerRackMenu;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a rack's servers and drives hold while they are moved: a server taken from one rack to another over a drive
 * somebody left there, and servers and drives taken out and put back in the rack's window by a shift-click and by a
 * number key, which take them out as a hand does.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class RackWindowGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 8;
    private static final BlockPos ALONE = new BlockPos(2, 2, 2);
    /* North of the storage network's cable, its back to it. */
    private static final BlockPos SECOND_RACK = new BlockPos(2, 2, 1);
    private static final long STOCK = 100L;
    private static final long LEFT = 7L;
    private static final int DRIVES = 3;
    private static final StorageKey COBBLESTONE = StorageKey.of(Items.COBBLESTONE);
    private static final StorageKey DIAMOND = StorageKey.of(Items.DIAMOND);

    private RackWindowGameTests() {
    }

    /**
     * A server put in a rack over a drive another one left there keeps its own drive for that bay in its item, and the
     * one found stays the rack's: taken back to its first rack, it has all it held, once.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void server_movedOverADriveLeftInTheRack_keepsItsOwn(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        final ServerRackBlockEntity first = NetworkFixtures.seededRack(helper);
        helper.setBlock(SECOND_RACK, ComputingModule.SERVER_RACK.get());
        final ServerRackBlockEntity second = TestWorldBuilder.forGameTest(helper).blockEntity(SECOND_RACK,
                ServerRackBlockEntity.class);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertValueEqual(first.getServerStorage(0).insert(COBBLESTONE, STOCK), STOCK,
                            "the cobblestone the server takes");
                    final ItemStack left = drive();
                    DriveVolumes.of(left).add(DIAMOND, LEFT);
                    second.getFrontSlots().setStackInSlot(0, left);
                    move(helper, first, second);
                })
                .thenWaitUntil(() -> helper.assertTrue(stored(helper, mainframe, DIAMOND) == LEFT,
                        "the server works the drive it found in its bay; the network has "
                                + stored(helper, mainframe, DIAMOND) + " diamonds"))
                .thenExecute(() -> move(helper, second, first))
                .thenWaitUntil(() -> helper.assertTrue(stored(helper, mainframe, COBBLESTONE) == STOCK,
                        "back in its rack, the server has what it held; the network has "
                                + stored(helper, mainframe, COBBLESTONE) + " cobblestone"))
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertValueEqual(stored(helper, mainframe, COBBLESTONE), STOCK,
                            "the cobblestone the network counts once the server has settled in");
                    helper.assertValueEqual(stored(helper, mainframe, DIAMOND), 0L,
                            "the diamonds that came along with the server");
                    helper.assertValueEqual(DriveVolumes.peek(second.getFrontSlots().getStackInSlot(0)).count(DIAMOND),
                            LEFT, "the diamonds on the drive that stayed in the second rack");
                })
                .thenSucceed();
    }

    /** A server with an array, taken out by a number key, takes its drives with it, and is the same array put back. */
    @GameTest(template = ARENA)
    public static void numberKey_onAServer_takesItsArrayWhole(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = mirror(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.setRaidMode(0, RaidMode.RAID1), "the three drives form a mirror");
                    rack.getServerStorage(0).insert(COBBLESTONE, STOCK);
                    final Player player = player(helper);
                    final ServerRackMenu menu = new ServerRackMenu(0, player.getInventory(), rack);
                    menu.clicked(0, 0, ClickType.SWAP, player);
                    final ItemStack taken = player.getInventory().getItem(0);
                    helper.assertTrue(taken.is(ComputingModule.STORAGE_SERVER.get()) && drivesIn(taken) == DRIVES,
                            "the server is in the hand with its drives in it; got " + taken + " with "
                                    + drivesIn(taken));
                    helper.assertTrue(rack.getFrontSlots().getStackInSlot(0).isEmpty(), "and not in the rack");

                    menu.clicked(0, 0, ClickType.SWAP, player);
                    helper.assertTrue(player.getInventory().getItem(0).isEmpty(), "the same key puts it back");
                    helper.assertTrue(rack.raidModeOf(0) == RaidMode.RAID1 && !rack.raidDegraded(0)
                            && !rack.raidFailed(0), "its mirror as whole as it was");
                    helper.assertValueEqual(rack.getServerStorage(0).count(COBBLESTONE), STOCK, "what it holds");
                })
                .thenSucceed();
    }

    /**
     * A mirror's drive taken out in the window by a shift-click or a number key leaves it as one pulled out by hand
     * does: blank, with the items on the drives that stay. Shift-clicked back, it goes in a bay and not in a row.
     */
    @GameTest(template = ARENA)
    public static void shiftClickAndNumberKey_onADrive_leaveItsItemsInTheMirror(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = mirror(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.setRaidMode(0, RaidMode.RAID1), "the three drives form a mirror");
                    rack.getServerStorage(0).insert(COBBLESTONE, STOCK);
                    final Player player = player(helper);
                    final ServerRackMenu menu = new ServerRackMenu(0, player.getInventory(), rack);
                    menu.quickMoveStack(player, ServerRackMenu.RACK_SLOTS);
                    final int at = slotOfADriveInHand(menu);
                    helper.assertTrue(at >= 0 && rack.getFrontSlots().getStackInSlot(0).isEmpty(),
                            "the shift-click takes the first drive out");
                    helper.assertTrue(DriveVolumes.peek(menu.getSlot(at).getItem()).isEmpty(), "blank");
                    helper.assertValueEqual(rack.getServerStorage(0).count(COBBLESTONE), STOCK,
                            "what the mirror holds on two drives");

                    menu.quickMoveStack(player, at);
                    helper.assertTrue(DriveVolumes.isDisk(rack.getFrontSlots().getStackInSlot(0))
                            && slotOfADriveInHand(menu) < 0, "shift-clicked again, it is back in its bay");

                    menu.clicked(ServerRackMenu.RACK_SLOTS + 1, 0, ClickType.SWAP, player);
                    final ItemStack taken = player.getInventory().getItem(0);
                    helper.assertTrue(DriveVolumes.isDisk(taken) && DriveVolumes.peek(taken).isEmpty(),
                            "the number key takes the second out, blank too; got " + taken);
                    helper.assertValueEqual(rack.getServerStorage(0).count(COBBLESTONE), STOCK,
                            "what the mirror holds then");
                })
                .thenSucceed();
    }

    /* A rack on no network with a storage server of three drives at its top, whose card can make an array of them. */
    private static ServerRackBlockEntity mirror(final GameTestHelper helper) {
        helper.setBlock(ALONE, ComputingModule.SERVER_RACK.get());
        final ServerRackBlockEntity rack = TestWorldBuilder.forGameTest(helper).blockEntity(ALONE,
                ServerRackBlockEntity.class);
        rack.getServers().setStackInSlot(0, ServerStacks.raidStorageServer());
        for (int i = 0; i < DRIVES; i++) {
            helper.assertTrue(rack.insertDrive(0, drive()), "the server takes drive " + (i + 1));
        }
        TestWorldBuilder.giveSystemOnLastDrive(rack, 0);
        return rack;
    }

    /* Takes the server at the top of {@code from} out and mounts it at the top of {@code to}. */
    private static void move(final GameTestHelper helper, final ServerRackBlockEntity from,
                             final ServerRackBlockEntity to) {
        final ItemStack server = from.getServers().extractItem(0, 1, false);
        helper.assertFalse(server.isEmpty(), "the server comes out");
        helper.assertTrue(to.getServers().insertItem(0, server, false).isEmpty(), "and the other rack takes it");
    }

    private static ItemStack drive() {
        return new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
    }

    private static long drivesIn(final ItemStack server) {
        return server.getOrDefault(ComputingComponents.SERVER_DRIVES.get(), ItemContainerContents.EMPTY)
                .nonEmptyStream().count();
    }

    /* The place in the window of the drive the player carries, or -1 with none. */
    private static int slotOfADriveInHand(final ServerRackMenu menu) {
        for (int slot = ServerRackMenu.RACK_SLOTS + ServerRackMenu.FRONT_SLOT_COUNT; slot < menu.slots.size();
                slot++) {
            if (DriveVolumes.isDisk(menu.getSlot(slot).getItem())) {
                return slot;
            }
        }
        return -1;
    }

    /* A player of the test's own, with nothing on them. */
    private static Player player(final GameTestHelper helper) {
        return FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "rack-window"));
    }

    private static long stored(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                               final StorageKey key) {
        return mainframe.networkUuid() == null ? 0L
                : NetworkStorage.of(helper.getLevel(), mainframe.networkUuid()).count(key);
    }
}
