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
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.backup.TapeDrive;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.mainframe.TapeModuleBlockEntity;
import dev.jstech.computers.mainframe.window.ModuleReadings;
import dev.jstech.computers.mainframe.window.TapeReadings;
import dev.jstech.computers.menu.MainframeMenu;
import dev.jstech.computers.menu.MainframeModuleMenu;
import dev.jstech.computers.os.media.IDriveFront;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.plant.CoolingModuleBlockEntity;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.machine.MachineMenu;
import dev.jstech.core.text.GameText;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The windows of a Mainframe's modules (computers/docs/design/computers.md): an empty hand opens one, and from it the
 * others of the rows and the Mainframe; its parts go in and out where its picture has them, not under a cover, in a
 * shut drive or while a tape is at work; and it says where a module docked on nothing stands.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MainframeModuleWindowGameTests {

    private static final String ARENA = "wan";
    private static final BlockPos MAINFRAME = new BlockPos(7, 1, 4);
    private static final Direction FACING = Direction.NORTH;
    private static final int SETTLE = 4;
    private static final StorageKey DIAMOND = StorageKey.of(Items.DIAMOND);
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");

    private MainframeModuleWindowGameTests() {
    }

    @GameTest(template = ARENA)
    public static void emptyHand_opensTheWindowAndFromItTheRest(final GameTestHelper helper) {
        NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final BlockEntity storage = place(helper, MainframeSide.LEFT, 1, MainframeModuleKind.STORAGE);
        final BlockEntity cards = place(helper, MainframeSide.LEFT, 2, MainframeModuleKind.CARD_EXPANSION);
        final BlockEntity power = place(helper, MainframeSide.RIGHT, 1, MainframeModuleKind.POWER);
        final ServerPlayer player = GameTestPlayers.connected(helper, "module-window");
        helper.runAfterDelay(SETTLE, () -> {
            try {
                stand(helper, player);
                use(helper, storage, player);
                helper.assertTrue(shows(player, storage), "an empty hand opens the Storage Module: "
                        + player.containerMenu);
                press(player, MainframeModuleMenu.BUTTON_LEFT + 2);
                helper.assertTrue(shows(player, cards), "its row opens the one after it");
                press(player, MainframeModuleMenu.BUTTON_RIGHT + 1);
                helper.assertTrue(shows(player, power), "and the other row's");
                press(player, MainframeModuleMenu.BUTTON_RIGHT + 2);
                helper.assertTrue(shows(player, power), "a place with none in it opens nothing");
                press(player, MainframeModuleMenu.BUTTON_MAINFRAME);
                helper.assertTrue(player.containerMenu instanceof MainframeMenu, "and the Mainframe its own");
            } finally {
                GameTestPlayers.leave(player);
            }
            helper.succeed();
        });
    }

    /* A disk goes in by a shift-click, counts as the Mainframe's, and leaves without what its mirror keeps. */
    @GameTest(template = ARENA)
    public static void storageWindow_takesDisksInAndOut(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final BlockEntity storage = place(helper, MainframeSide.LEFT, 1, MainframeModuleKind.STORAGE);
        final ServerPlayer player = GameTestPlayers.connected(helper, "module-storage");
        helper.runAfterDelay(SETTLE, () -> {
            try {
                final MainframeModuleMenu window = open(helper, player, storage);
                final int before = disks(mainframe);
                shiftIn(window, player, disk());
                shiftIn(window, player, disk());
                helper.assertValueEqual(disks(mainframe), before + 2, "disks the Mainframe has");
                helper.assertValueEqual(fact(window, 0), "2 of 6", "what the window says is in it");
                final MdArrays.Result made = MdArrays.create(mainframe, "md0", List.of("sdb", "sdc"), 0L);
                helper.assertTrue(made.ok(), "the mirror is made; said " + made.message().english());
                helper.assertValueEqual(mainframe.localStore().insert(DIAMOND, 90L), 90L, "diamonds kept");
                window.quickMoveStack(player, 1);
                helper.assertTrue(window.getSlot(1).getItem().isEmpty(), "a shift-click takes the second out");
                helper.assertValueEqual(new LocalStore(List.of(pulled(player)), () -> { }).count(DIAMOND), 0L,
                        "what left with it");
                helper.assertValueEqual(mainframe.localStore().count(DIAMOND), 90L, "what the Mainframe still holds");
            } finally {
                GameTestPlayers.leave(player);
            }
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void cardWindow_isShutUnderItsCover(final GameTestHelper helper) {
        NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final BlockEntity cards = place(helper, MainframeSide.LEFT, 1, MainframeModuleKind.CARD_EXPANSION);
        final ServerPlayer player = GameTestPlayers.connected(helper, "module-cards");
        helper.runAfterDelay(SETTLE, () -> {
            try {
                final MainframeModuleMenu window = open(helper, player, cards);
                final Item card = ComputingModule.GPU_HD_7970.get();
                shiftIn(window, player, new ItemStack(card));
                helper.assertTrue(window.getSlot(0).getItem().isEmpty(), "nothing goes in under the cover");
                window.clickMenuButton(player, MainframeModuleMenu.BUTTON_COVER);
                shiftIn(window, player, new ItemStack(card));
                helper.assertTrue(window.getSlot(0).getItem().is(card), "with it off the card goes in");
                window.clickMenuButton(player, MainframeModuleMenu.BUTTON_COVER);
                helper.assertFalse(window.getSlot(0).mayPickup(player), "and stays in with it back on");
                helper.assertValueEqual(fact(window, 2), "+1", "the queue the card gives");
                // A disk held over its window is told why it stays out, once the cover is off.
                window.clickMenuButton(player, MainframeModuleMenu.BUTTON_COVER);
                window.setCarried(disk());
                helper.assertTrue(read(window).noted() == ModuleReadings.Tone.RED, "a disk over the cards is refused");
                window.setCarried(ItemStack.EMPTY);
            } finally {
                GameTestPlayers.leave(player);
            }
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void tapeWindow_keepsTheTapeAtWork(final GameTestHelper helper) {
        NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final BlockEntity library = place(helper, MainframeSide.RIGHT, 1, MainframeModuleKind.TAPE_LIBRARY);
        final ServerPlayer player = GameTestPlayers.connected(helper, "module-tape");
        helper.runAfterDelay(SETTLE, () -> {
            try {
                final MainframeModuleMenu window = open(helper, player, library);
                shiftIn(window, player, new ItemStack(ComputingModule.LTO6_TAPE.get()));
                shiftIn(window, player, new ItemStack(ComputingModule.LTO6_TAPE.get()));
                final TapeDrive drive = ((TapeModuleBlockEntity) library).tapeDrive(0);
                helper.assertTrue(drive.start(0, 200L, TapeDrive.State.WRITING), "the drive takes the first tape");
                helper.assertValueEqual(read(window).figure(TapeReadings.IN_DRIVE), 0, "the tape in the drive");
                window.quickMoveStack(player, 0);
                helper.assertFalse(window.getSlot(0).getItem().isEmpty(), "the tape at work stays");
                window.quickMoveStack(player, 1);
                helper.assertTrue(window.getSlot(1).getItem().isEmpty(), "the other comes out");
                drive.finish();
                window.quickMoveStack(player, 0);
                helper.assertTrue(window.getSlot(0).getItem().isEmpty(), "and so does the first once it is done");
            } finally {
                GameTestPlayers.leave(player);
            }
            helper.succeed();
        });
    }

    /* A system's disc goes on the tray only with it out, and starting from it brings the Mainframe up at it. */
    @GameTest(template = ARENA)
    public static void ioWindow_startsTheMainframeFromItsDisc(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final BlockEntity io = place(helper, MainframeSide.LEFT, 1, MainframeModuleKind.IO);
        final ServerPlayer player = GameTestPlayers.connected(helper, "module-io");
        helper.runAfterDelay(SETTLE, () -> {
            try {
                final IoModuleBlockEntity front = (IoModuleBlockEntity) io;
                final MainframeModuleMenu window = open(helper, player, io);
                shiftIn(window, player, debianDisc());
                helper.assertTrue(front.held(0).isEmpty(), "no disc goes in a shut drive");
                window.clickMenuButton(player, MainframeModuleMenu.BUTTON_TRAY);
                helper.assertTrue(front.tray(0).isOpen(), "its button opens the tray");
                shiftIn(window, player, debianDisc());
                helper.assertFalse(front.held(0).isEmpty(), "and the disc goes on it");
                helper.assertValueEqual(read(window).figure(0), 0, "the slot it can start from");
                window.clickMenuButton(player, MainframeModuleMenu.BUTTON_BOOT);
                helper.assertFalse(front.tray(0).isOpen(), "starting from it slides the tray in");
                helper.assertTrue(mainframe.installing() != null, "and the Mainframe installs from it");
                helper.assertTrue(mainframe.isRunning(), "running");
                window.clickMenuButton(player, MainframeModuleMenu.BUTTON_TRAY);
                helper.assertFalse(front.tray(0).isOpen(), "the tray stays in while the disc is read");
                mainframe.setInstalling(null);
                // A stick in a port and a disk in the hot-swap bay come out at any time.
                front.insert(IDriveFront.portSlot(0), new ItemStack(ComputingModule.USB_FLASH_DRIVE.get()));
                helper.assertTrue(window.getSlot(IDriveFront.portSlot(0)).mayPickup(player), "a stick comes out");
            } finally {
                GameTestPlayers.leave(player);
            }
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void looseModule_saysTheSideIsFull(final GameTestHelper helper) {
        NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        for (int place = 1; place <= MainframeModuleStructure.MOST_A_SIDE; place++) {
            place(helper, MainframeSide.LEFT, place, MainframeModuleKind.STORAGE);
        }
        final BlockEntity fifth = place(helper, MainframeSide.LEFT, MainframeModuleStructure.MOST_A_SIDE + 1,
                MainframeModuleKind.STORAGE);
        ((PartsModuleBlockEntity) fifth).setPart(0, disk());
        final ServerPlayer player = GameTestPlayers.connected(helper, "module-loose");
        helper.runAfterDelay(SETTLE, () -> {
            try {
                final MainframeModuleMenu window = open(helper, player, fifth);
                helper.assertValueEqual(GameText.resolve(read(window).state()), "LOOSE", "its state");
                helper.assertValueEqual(GameText.resolve(read(window).title()), "THE SIDE IS FULL", "what it says");
                helper.assertValueEqual(fact(window, 0), "1 of 6", "what is in it");
                helper.assertValueEqual(fact(window, 3), "0 of 4", "the other side");
                window.broadcastChanges();
                helper.assertTrue(window.row().loose() && window.row().isHere(MainframeSide.LEFT,
                        MainframeModuleStructure.MOST_A_SIDE + 1), "it stands fifth on the row, docked on nothing");
                window.quickMoveStack(player, 0);
                helper.assertTrue(window.getSlot(0).getItem().isEmpty(), "and what it holds comes out all the same");
            } finally {
                GameTestPlayers.leave(player);
            }
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void coolingWindow_saysWhatItLacks(final GameTestHelper helper) {
        final BlockState cabinet = ComputingModule.ADVANCED_MAINFRAME.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, FACING);
        helper.setBlock(MAINFRAME, cabinet);
        cabinet.getBlock().setPlacedBy(helper.getLevel(), helper.absolutePos(MAINFRAME), cabinet, null,
                ItemStack.EMPTY);
        final BlockEntity cooling = place(helper, MainframeSide.RIGHT, 1, MainframeModuleKind.COOLING,
                MainframeStyle.ADVANCED);
        final ServerPlayer player = GameTestPlayers.connected(helper, "module-cooling");
        helper.runAfterDelay(SETTLE, () -> {
            try {
                final MainframeModuleMenu window = open(helper, player, cooling);
                helper.assertValueEqual(((CoolingModuleBlockEntity) cooling).water(false), 0, "Cold Water in it");
                helper.assertValueEqual(GameText.resolve(read(window).title()), "NO COLD WATER", "what it says");
                helper.assertValueEqual(fact(window, 2), "0 of 2000", "its Cold Water");
                press(player, MainframeModuleMenu.BUTTON_CONTROLS);
                helper.assertTrue(player.containerMenu instanceof MachineMenu,
                        "its fuse and its switch are on the window every machine has");
            } finally {
                GameTestPlayers.leave(player);
            }
            helper.succeed();
        });
    }

    private static ItemStack disk() {
        return new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500));
    }

    private static ItemStack debianDisc() {
        final ItemStack disc = new ItemStack(ComputingModule.BD_ROM.get());
        MediaItem.setKind(disc, MediaKind.OS_INSTALL);
        MediaItem.setPayload(disc, DEBIAN);
        return disc;
    }

    /* The disks the Mainframe has, in its own bays and its modules'. */
    private static int disks(final MainframeBlockEntity mainframe) {
        int disks = 0;
        for (int slot = 0; slot < mainframe.diskSlots(); slot++) {
            disks += DriveVolumes.isDisk(mainframe.diskInSlot(slot)) ? 1 : 0;
        }
        return disks;
    }

    /* The disk among what the player holds. */
    private static ItemStack pulled(final ServerPlayer player) {
        for (final ItemStack stack : player.getInventory().items) {
            if (stack.is(disk().getItem())) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /* What the window says now, worked out again as its next tick would. */
    private static ModuleReadings read(final MainframeModuleMenu window) {
        window.broadcastChanges();
        return window.readings();
    }

    private static String fact(final MainframeModuleMenu window, final int at) {
        return GameText.resolve(read(window).facts().get(at).value());
    }

    /* One of {@code stack} in the player's first slot, shift-clicked into the module. */
    private static void shiftIn(final MainframeModuleMenu window, final ServerPlayer player, final ItemStack stack) {
        window.getSlot(window.parts()).set(stack);
        window.quickMoveStack(player, window.parts());
    }

    private static MainframeModuleMenu open(final GameTestHelper helper, final ServerPlayer player,
                                            final BlockEntity module) {
        stand(helper, player);
        final MainframeModuleMenu window = new MainframeModuleMenu(1, player.getInventory(), module);
        player.containerMenu = window;
        return window;
    }

    private static void stand(final GameTestHelper helper, final ServerPlayer player) {
        player.setPos(Vec3.atCenterOf(helper.absolutePos(MAINFRAME.north(2))));
        player.getInventory().clearContent();
    }

    private static void use(final GameTestHelper helper, final BlockEntity module, final ServerPlayer player) {
        final BlockPos at = module.getBlockPos();
        ((MainframeModuleBlock) module.getBlockState().getBlock()).used(ItemStack.EMPTY, helper.getLevel(), at, at,
                player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), FACING, at, false));
    }

    private static void press(final ServerPlayer player, final int button) {
        player.containerMenu.clickMenuButton(player, button);
    }

    private static boolean shows(final ServerPlayer player, final BlockEntity module) {
        return player.containerMenu instanceof MainframeModuleMenu window && window.module() == module;
    }

    /* The Standard module of {@code kind}, raised whole at the {@code n}th place of the {@code side} row. */
    private static BlockEntity place(final GameTestHelper helper, final MainframeSide side, final int n,
                                     final MainframeModuleKind kind) {
        return place(helper, side, n, kind, MainframeStyle.STANDARD);
    }

    private static BlockEntity place(final GameTestHelper helper, final MainframeSide side, final int n,
                                     final MainframeModuleKind kind, final MainframeStyle style) {
        final BlockPos at = MainframeModuleStructure.place(MAINFRAME, FACING, side, n);
        final MainframeModuleBlock block = MainframeModules.block(kind, style);
        if (block == null) {
            throw new IllegalStateException("no " + kind + " module of " + style);
        }
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, FACING);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
        return helper.getBlockEntity(at);
    }
}
