/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.ChainMachineSite.build;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.machine;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.machineAt;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.place;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.chain.machine.ChainWorkingBlock;
import dev.jstech.tests.JsTests;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The chain machines' working blocks, which look at whoever placed them: a machine forms whichever way they were
 * turned and gives each back as it was, and a world saved before they turned still has every one of them.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ChainWorkingBlockGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos FLOOR = new BlockPos(1, 1, 1);

    private ChainWorkingBlockGameTests() {
    }

    @GameTest(template = ARENA)
    public static void workingBlock_looksAtWhoeverPlacesIt(final GameTestHelper helper) {
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.fromString("5c0a2f6e-30a1-4b51-9b0e-1f4a43a7c0d1"), "block-placer"));
        player.setYRot(Direction.EAST.toYRot());
        ChainMachineBlocks.all().forEach((id, entry) -> {
            if (entry.get() instanceof ChainWorkingBlock block) {
                final BlockPos on = helper.absolutePos(FLOOR);
                final BlockState placed = block.getStateForPlacement(new BlockPlaceContext(helper.getLevel(), player,
                        InteractionHand.MAIN_HAND, new ItemStack(block),
                        new BlockHitResult(Vec3.atCenterOf(on), Direction.UP, on, false)));
                helper.assertValueEqual(placed.getValue(HorizontalDirectionalBlock.FACING), Direction.WEST,
                        "the way the " + id + " looks, placed by a player looking east");
            }
        });
        helper.succeed();
    }

    /* A world of an earlier version keeps no way a working block looks: each loads as itself, looking north. */
    @GameTest(template = ARENA)
    public static void workingBlock_savedBeforeItTurned_loadsAsItself(final GameTestHelper helper) {
        ChainMachineBlocks.all().forEach((id, entry) -> {
            final CompoundTag saved = new CompoundTag();
            saved.putString("Name", entry.getId().toString());
            final BlockState loaded = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), saved);
            helper.assertValueEqual(loaded, entry.get().defaultBlockState(), "the " + id + " an older world saved");
        });
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void machine_formsWhicheverWayItsBlocksLookAndGivesThemBackSo(final GameTestHelper helper) {
        final ChainMachine crusher = machine("crusher");
        final BlockPos terminal = build(helper, crusher);
        final BlockPos roll = place(crusher, "crusher_roll");
        final Block block = ChainMachineBlocks.byId("crusher_roll").get();
        final BlockState turned = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
        helper.setBlock(roll, turned);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(machineAt(helper, terminal).formed()
                        && !helper.getBlockState(roll).is(block), "the crusher stands formed, its roll merged"))
                .thenExecute(() -> helper.destroyBlock(terminal))
                .thenWaitUntil(() -> helper.assertTrue(helper.getBlockState(roll).equals(turned),
                        "taken apart, its roll looks east again, not " + helper.getBlockState(roll)))
                .thenSucceed();
    }
}
