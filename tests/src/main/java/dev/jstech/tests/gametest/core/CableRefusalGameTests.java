/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import com.mojang.authlib.GameProfile;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.CableItem;
import dev.jstech.core.cable.CableRuns;
import dev.jstech.core.cable.CableType;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.grid.CoreGrids;
import dev.jstech.core.grid.Grid;
import dev.jstech.core.jstechseries.lines.SharedPipes;
import dev.jstech.core.protection.Actor;
import dev.jstech.core.protection.IProtectionAdapter;
import dev.jstech.core.protection.ProtectedAction;
import dev.jstech.core.protection.Protection;
import dev.jstech.tests.JsTests;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A cable goes nowhere its player may not put one: a run stops where another mod refuses it, and a wire laid into a
 * cable that already stands is refused the same way, both taken back whole; a claim is asked about the block the cable
 * goes in, not only about the one clicked; and nobody in adventure mode lays a run. Cables that go together leave the
 * rest of their line as it was.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CableRefusalGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos FROM = new BlockPos(1, 2, 1);
    private static final BlockPos TO = new BlockPos(5, 2, 1);
    private static final BlockPos GROUND = new BlockPos(3, 1, 3);
    private static final int STACK = 64;

    private CableRefusalGameTests() {
    }

    @GameTest(template = ARENA)
    public static void run_stopsWhereAnotherModRefusesIt(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final FakePlayer player = player(helper, "jst_run_refused");
        final BlockPos refused = helper.absolutePos(FROM.east(2));
        final int[] laid = new int[1];
        refusing(player, refused, () -> laid[0] = CableRuns.lay(player, level, helper.absolutePos(FROM),
                helper.absolutePos(TO), InteractionHand.MAIN_HAND));
        helper.assertTrue(laid[0] == 2, "two pipes laid before the place the mod refuses: " + laid[0]);
        helper.assertTrue(level.getBlockState(refused).isAir(), "the one refused is taken back");
        helper.assertTrue(level.getBlockState(refused.east()).isAir(), "and nothing is laid past it");
        helper.assertTrue(player.getMainHandItem().getCount() == STACK - 2, "only the two that stay are spent");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void wire_laidIntoAStandingCableIsTakenBackWhenRefused(final GameTestHelper helper) {
        final BlockPos beside = GROUND.above();
        helper.setBlock(GROUND, Blocks.STONE);
        CableItem.lay(helper.getLevel(), helper.absolutePos(beside), SharedPipes.IRON_GAS_PIPE.get());
        final FakePlayer player = player(helper, "jst_wire_refused");
        refusing(player, helper.absolutePos(beside), () -> clickTheGround(helper, player));
        helper.assertTrue(helper.getBlockEntity(beside) instanceof CableBlockEntity cable
                && cable.holds(SharedPipes.IRON_GAS_PIPE.get()) && !cable.holds(SharedPipes.COPPER_PIPE.get()),
                "the cable that stood there stands as it was");
        helper.assertTrue(player.getMainHandItem().getCount() == STACK, "and no pipe is spent");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void click_besideAClaimAsksAboutThePlaceTheCableGoesIn(final GameTestHelper helper) {
        if (!Protection.names().contains(Hedge.NAME)) {
            Protection.register(Hedge.NAME, new Hedge());
        }
        final BlockPos beside = GROUND.above();
        helper.setBlock(GROUND, Blocks.STONE);
        final FakePlayer player = player(helper, Hedge.KEPT_OUT);
        clickTheGround(helper, player);
        helper.assertTrue(helper.getBlockState(beside).isAir(), "no cable is laid in the claimed place");
        CableItem.lay(helper.getLevel(), helper.absolutePos(beside), SharedPipes.IRON_GAS_PIPE.get());
        clickTheGround(helper, player);
        helper.assertTrue(helper.getBlockEntity(beside) instanceof CableBlockEntity cable
                && !cable.holds(SharedPipes.COPPER_PIPE.get()), "and none into the cable of who owns it");
        helper.assertTrue(player.getMainHandItem().getCount() == STACK, "no pipe is spent");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void run_isNotLaidInAdventureMode(final GameTestHelper helper) {
        final FakePlayer player = player(helper, "jst_run_adventure");
        final boolean before = player.getAbilities().mayBuild;
        try {
            player.getAbilities().mayBuild = false;
            helper.assertFalse(Protection.mayChangeTheWorld(player), "they may not change the world");
            final int laid = CableRuns.lay(player, helper.getLevel(), helper.absolutePos(FROM),
                    helper.absolutePos(TO), InteractionHand.MAIN_HAND);
            helper.assertTrue(laid == 0 && helper.getBlockState(FROM).isAir(), "so no run is laid: " + laid);
        } finally {
            player.getAbilities().mayBuild = before;
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void cables_leavingTogetherLeaveTheRestOfTheLineAsItWas(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final CableType pipe = SharedPipes.COPPER_PIPE.get();
        for (int x = 0; x < 5; x++) {
            CableItem.lay(level, helper.absolutePos(FROM.east(x)), pipe);
        }
        final Grid grid = CoreGrids.of(level, pipe.grid());
        helper.startSequence()
                // A cable laid is in its grid from the next tick on.
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(grid.connected(number(helper, 0), number(helper, 4)), "one line of five");
                    CoreGrids.leavingTogether(level, () -> {
                        helper.setBlock(FROM.east(1), Blocks.AIR);
                        helper.setBlock(FROM.east(2), Blocks.AIR);
                    });
                    helper.assertTrue(Cables.number(level, helper.absolutePos(FROM.east(1)), pipe).isEmpty()
                            && Cables.number(level, helper.absolutePos(FROM.east(2)), pipe).isEmpty(),
                            "the two are out of the grid");
                    helper.assertTrue(grid.connected(number(helper, 3), number(helper, 4))
                            && !grid.connected(number(helper, 0), number(helper, 4)), "and the line is in two");
                    // One goes and comes back within the same work, as a cable set anew in its place does.
                    CoreGrids.leavingTogether(level, () -> {
                        helper.setBlock(FROM.east(3), Blocks.AIR);
                        CableItem.lay(level, helper.absolutePos(FROM.east(3)), pipe);
                    });
                    CableItem.lay(level, helper.absolutePos(FROM.east(1)), pipe);
                    CableItem.lay(level, helper.absolutePos(FROM.east(2)), pipe);
                })
                .thenExecuteAfter(2, () -> helper.assertTrue(grid.connected(number(helper, 0), number(helper, 4)),
                        "laid again, it is one line"))
                .thenSucceed();
    }

    /* The number the grid knows the pipe {@code along} blocks from the line's start by. */
    private static long number(final GameTestHelper helper, final int along) {
        return Cables.number(helper.getLevel(), helper.absolutePos(FROM.east(along)), SharedPipes.COPPER_PIPE.get())
                .orElse(-1L);
    }

    /* Clicks the top of the ground block with what the player holds, which goes in the place above it. */
    private static void clickTheGround(final GameTestHelper helper, final FakePlayer player) {
        final BlockPos ground = helper.absolutePos(GROUND);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(
                Vec3.atCenterOf(ground).add(0.0, 0.5, 0.0), Direction.UP, ground, false)));
    }

    /* Does {@code work} while another mod refuses {@code player} whatever they place at {@code pos}. */
    private static void refusing(final FakePlayer player, final BlockPos pos, final Runnable work) {
        final Consumer<BlockEvent.EntityPlaceEvent> refusal = event -> {
            if (event.getEntity() == player && event.getPos().equals(pos)) {
                event.setCanceled(true);
            }
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, BlockEvent.EntityPlaceEvent.class, refusal);
        try {
            work.run();
        } finally {
            NeoForge.EVENT_BUS.unregister(refusal);
        }
    }

    /* A player of the test's own by the run's start, holding a stack of copper pipes. */
    private static FakePlayer player(final GameTestHelper helper, final String name) {
        final FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.nameUUIDFromBytes(
                name.getBytes(StandardCharsets.UTF_8)), name));
        final BlockPos start = helper.absolutePos(FROM);
        player.moveTo(start.getX() + 0.5, start.getY(), start.getZ() - 1.5);
        player.setItemInHand(InteractionHand.MAIN_HAND, SharedPipes.COPPER_PIPE.stack(STACK));
        return player;
    }

    /** A claim of the test mod that keeps one player out of every place but the ground they click. */
    private static final class Hedge implements IProtectionAdapter {

        static final String NAME = "jstests:hedge";
        static final String KEPT_OUT = "jst_hedge";
        private static final UUID KEPT_OUT_ID = UUID.nameUUIDFromBytes(KEPT_OUT.getBytes(StandardCharsets.UTF_8));

        @Override
        public Verdict ask(final Actor actor, final ProtectedAction action, final ServerLevel level,
                           final BlockPos pos) {
            return actor.who().equals(Optional.of(KEPT_OUT_ID)) && !level.getBlockState(pos).is(Blocks.STONE)
                    ? Verdict.DENY : Verdict.ABSTAIN;
        }
    }
}
