/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.CableEnd;
import dev.jstech.core.cable.CableType;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.grid.CoreGrids;
import dev.jstech.core.grid.EndMode;
import dev.jstech.core.grid.GridMemo;
import dev.jstech.core.jstechseries.lines.SharedPipes;
import dev.jstech.tests.JsTests;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a machine works out from where its cables lead is kept until one of them changes: laid, turned off at an end or
 * broken; and is worked out again after a while all the same. Each step is asked within one tick, since every other
 * test's cables are in the same world.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class GridMemoGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos FIRST = new BlockPos(1, 2, 1);
    private static final BlockPos SECOND = FIRST.east();
    /* Longer than anything is kept while the cables stay as they are. */
    private static final int LONG_ENOUGH = GridMemo.LOOKED_AGAIN_TICKS * 2;

    private GridMemoGameTests() {
    }

    @GameTest(template = ARENA)
    public static void get_worksOutAgainOnlyWhenACableChanges(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final CableType pipe = SharedPipes.COPPER_PIPE.get();
        final GridMemo<Integer> memo = new GridMemo<>(pipe.grid(), 0);
        final AtomicInteger worked = new AtomicInteger();
        final Supplier<Integer> work = worked::incrementAndGet;
        memo.get(level, work);
        memo.get(level, work);
        helper.assertTrue(worked.get() == 1, "asked twice, worked out once: " + worked.get());

        Cables.lay(level, helper.absolutePos(FIRST), pipe);
        Cables.lay(level, helper.absolutePos(SECOND), pipe);
        helper.assertTrue(memo.get(level, work) == 2 && memo.get(level, work) == 2,
                "worked out once more after cables were laid: " + worked.get());

        if (!(helper.getBlockEntity(FIRST) instanceof CableBlockEntity cable)) {
            throw new IllegalStateException("no cable laid");
        }
        helper.assertTrue(cable.setEnd(pipe, Direction.EAST, CableEnd.DEFAULT.withMode(EndMode.OFF)),
                "its end is turned off");
        helper.assertTrue(memo.get(level, work) == 3, "and after one was turned off at an end: " + worked.get());

        memo.forget();
        helper.assertTrue(memo.get(level, work) == 4, "and when it is told to forget: " + worked.get());
        final int[] before = new int[1];
        helper.startSequence()
                // A cable laid is in its grid from the next tick on, and only one in it leaves it.
                .thenExecuteAfter(2, () -> {
                    before[0] = memo.get(level, work);
                    helper.setBlock(SECOND, Blocks.AIR);
                    helper.assertTrue(memo.get(level, work) == before[0] + 1, "and after one was broken: "
                            + worked.get());
                    before[0] = worked.get();
                })
                .thenExecuteAfter(LONG_ENOUGH, () -> helper.assertTrue(memo.get(level, work) > before[0],
                        "and after a while with nothing said"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void tapsChanged_isSeenByWhatIsKept(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final CableType pipe = SharedPipes.COPPER_PIPE.get();
        final long before = CoreGrids.version(level, pipe.grid());
        CoreGrids.tapsChanged(level, pipe.grid());
        helper.assertTrue(CoreGrids.version(level, pipe.grid()) != before,
                "a device that passes a way on says when it stops");
        helper.succeed();
    }
}
