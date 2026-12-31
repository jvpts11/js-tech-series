/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.ModuleBays;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.menu.MainframeModuleMenu;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The bays of a Mainframe's modules worked by hand on their fronts (computers/docs/design/computers.md): a click pulls a
 * sled or a drawer out, a part in the hand goes in that one, a sneaking empty hand takes it back and an empty hand
 * shuts it; the card module's cover swings open on its slots; the disk the Mainframe runs from stays in; and the rest
 * of a module's front still opens its window.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ModuleBaysGameTests {

    private static final String ARENA = "wan";
    private static final BlockPos MAINFRAME = new BlockPos(7, 1, 4);
    private static final Direction FACING = Direction.NORTH;
    private static final int SETTLE = 4;

    private ModuleBaysGameTests() {
    }

    @GameTest(template = ARENA)
    public static void sleds_openTakeADiskGiveItBackAndShut(final GameTestHelper helper) {
        with(helper, MainframeModuleKind.STORAGE, MainframeStyle.STANDARD, hands -> {
            for (int bay = 0; bay < ModuleBays.SLEDS; bay++) {
                hands.click(bay, ItemStack.EMPTY);
                helper.assertTrue(hands.module().isOut(bay), "a click pulls sled " + bay + " out");
                hands.click(bay, disk());
                helper.assertFalse(hands.module().part(bay).isEmpty(), "a disk goes in sled " + bay);
                hands.click(bay, disk());
                helper.assertValueEqual(hands.module().held().size(), bay + 1, "disks, a full sled taking no other");
                hands.click(bay, ItemStack.EMPTY);
                helper.assertFalse(hands.module().isOut(bay), "an empty hand pushes sled " + bay + " in");
            }
            hands.click(2, ItemStack.EMPTY);
            hands.sneak(2);
            helper.assertTrue(hands.module().part(2).isEmpty() && hands.module().isOut(2),
                    "a sneaking hand takes the disk and leaves the sled out");
            helper.assertTrue(hands.player().getInventory().contains(disk()), "the disk is the player's");
        });
    }

    @GameTest(template = ARENA)
    public static void vintageSleds_lieTwoByTwo(final GameTestHelper helper) {
        with(helper, MainframeModuleKind.STORAGE, MainframeStyle.VINTAGE, hands -> {
            for (int bay = 0; bay < ModuleBays.SLEDS; bay++) {
                hands.click(bay, ItemStack.EMPTY);
                helper.assertTrue(hands.module().isOut(bay), "sled " + bay + " comes out");
            }
        });
    }

    @GameTest(template = ARENA)
    public static void drawers_holdFourEach(final GameTestHelper helper) {
        with(helper, MainframeModuleKind.MEMORY_EXPANSION, MainframeStyle.STANDARD, hands -> {
            hands.click(1, ItemStack.EMPTY);
            for (int k = 0; k < ModuleBays.BANKS + 1; k++) {
                hands.click(1, new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
            }
            helper.assertValueEqual(hands.module().held().size(), ModuleBays.BANKS, "modules in the second drawer");
            helper.assertFalse(hands.module().part(ModuleBays.BANKS).isEmpty(), "from its own first bank");
            helper.assertTrue(hands.module().part(0).isEmpty(), "and none in the first drawer");
            hands.sneak(1);
            helper.assertTrue(hands.module().part(2 * ModuleBays.BANKS - 1).isEmpty(), "the last one comes out first");
        });
    }

    @GameTest(template = ARENA)
    public static void cover_swingsOpenOnItsSlots(final GameTestHelper helper) {
        with(helper, MainframeModuleKind.CARD_EXPANSION, MainframeStyle.STANDARD, hands -> {
            final ItemStack card = new ItemStack(ComputingModule.OPTICAL_NETWORK_CARD.get());
            hands.click(0, card);
            helper.assertFalse(hands.module().coverOn(), "a click opens the cover");
            helper.assertTrue(hands.module().held().isEmpty(), "with the card still in the hand");
            hands.click(4, card);
            helper.assertFalse(hands.module().part(4).isEmpty(), "the card goes in the slot it is held to");
            hands.sneak(4);
            helper.assertTrue(hands.module().held().isEmpty(), "and comes out of it");
            hands.click(4, ItemStack.EMPTY);
            helper.assertTrue(hands.module().coverOn(), "an empty hand shuts the cover");
        });
    }

    @GameTest(template = ARENA)
    public static void theDiskItRunsFrom_staysIn(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final PartsModuleBlockEntity storage = place(helper, MainframeModuleKind.STORAGE, MainframeStyle.STANDARD);
        helper.runAfterDelay(SETTLE, () -> {
            // The disk its system is on goes from the cabinet to the module's fourth sled.
            final int own = MainframeBlockEntity.DISK_SLOTS_START;
            final ItemStack system = mainframe.getHardware().getStackInSlot(own).copy();
            storage.setPart(3, system);
            mainframe.getHardware().setStackInSlot(own, ItemStack.EMPTY);
            if (!mainframe.isRunning()) {
                mainframe.togglePower();
            }
        });
        helper.runAfterDelay(SETTLE * 3, () -> {
            final ServerPlayer player = GameTestPlayers.connected(helper, "module-bays");
            try {
                final Hands hands = new Hands(helper, storage, player);
                hands.stand();
                helper.assertTrue(mainframe.isRunning() && mainframe.systemDisk() == storage.disk(3),
                        "the Mainframe runs from the module's disk");
                hands.click(3, ItemStack.EMPTY);
                helper.assertFalse(storage.isOut(3), "its sled stays in while it runs");
                hands.click(2, ItemStack.EMPTY);
                helper.assertTrue(storage.isOut(2), "the one beside it comes out");
                mainframe.togglePower();
                hands.click(3, ItemStack.EMPTY);
                helper.assertTrue(storage.isOut(3), "and it too, with the Mainframe off");
            } finally {
                GameTestPlayers.leave(player);
            }
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void theFrameRoundTheBays_opensTheWindow(final GameTestHelper helper) {
        with(helper, MainframeModuleKind.STORAGE, MainframeStyle.STANDARD, hands -> {
            hands.elsewhere();
            helper.assertTrue(hands.player().containerMenu instanceof MainframeModuleMenu window
                    && window.module() == hands.module(), "a click below the bays opens the window");
        });
    }

    /* Raises a module of {@code kind}, docked on nothing, and lets a player work it. */
    private static void with(final GameTestHelper helper, final MainframeModuleKind kind, final MainframeStyle style,
                             final Consumer<Hands> work) {
        final PartsModuleBlockEntity module = place(helper, kind, style);
        final ServerPlayer player = GameTestPlayers.connected(helper, "module-bays");
        helper.runAfterDelay(SETTLE, () -> {
            try {
                final Hands hands = new Hands(helper, module, player);
                hands.stand();
                work.accept(hands);
            } finally {
                GameTestPlayers.leave(player);
            }
            helper.succeed();
        });
    }

    private static PartsModuleBlockEntity place(final GameTestHelper helper, final MainframeModuleKind kind,
                                                final MainframeStyle style) {
        final BlockPos at = MainframeModuleStructure.place(MAINFRAME, FACING, MainframeSide.LEFT, 1);
        final MainframeModuleBlock block = MainframeModules.block(kind, style);
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, FACING);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
        return helper.getBlockEntity(at);
    }

    private static ItemStack disk() {
        return new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.TB_4));
    }

    /** A player before a module, whose clicks land where a look at a bay lands: on the front of its box. */
    private record Hands(GameTestHelper helper, PartsModuleBlockEntity module, ServerPlayer player) {

        void stand() {
            player.setPos(Vec3.atCenterOf(module.getBlockPos().relative(FACING, 2)));
            player.getInventory().clearContent();
        }

        void click(final int bay, final ItemStack held) {
            use(bay, held);
        }

        void sneak(final int bay) {
            player.setShiftKeyDown(true);
            use(bay, ItemStack.EMPTY);
            player.setShiftKeyDown(false);
        }

        /* On the foot of its front, below every bay. */
        void elsewhere() {
            final BlockPos at = module.getBlockPos();
            used(at, new Vec3(at.getX() + 0.5, at.getY() + 0.05, at.getZ()), ItemStack.EMPTY);
        }

        private void use(final int bay, final ItemStack held) {
            final List<ModuleBays.Spot> spots = ModuleBays.spots(module.kind(), module.style(), 0,
                    !module.coverOn());
            final ModuleBays.Spot spot = spots.stream().filter(each -> each.bay() == bay).findFirst().orElseThrow();
            final BlockPos at = spot.upper() ? module.getBlockPos().above() : module.getBlockPos();
            final AABB box = spot.box(FACING);
            // North is toward less z: the front of the box is its least.
            used(at, new Vec3(at.getX() + box.getCenter().x, at.getY() + box.getCenter().y, at.getZ() + box.minZ),
                    held);
        }

        private void used(final BlockPos at, final Vec3 location, final ItemStack held) {
            player.setItemInHand(InteractionHand.MAIN_HAND, held.copy());
            ((MainframeModuleBlock) module.getBlockState().getBlock()).used(player.getMainHandItem(),
                    helper.getLevel(), module.getBlockPos(), at, player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(location, FACING, at, false));
        }
    }
}
