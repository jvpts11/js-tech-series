/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ServerStacks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A rack's CXL pools (computers/docs/design/servers-and-racks.md): over the CXL Switch, the Memory Pool lends its
 * modules to the rack's servers, the reserve the player pinned first; without the switch it lends nothing; and memory
 * lent goes back when its pool goes down.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CxlGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos RACK = new BlockPos(2, 1, 2);
    private static final int SECOND = 20;
    private static final long MODULE_MB = 49_152L;
    private static final long RESERVE_MB = 64L * 1024L;
    private static final int SERVER_ROW = 0;
    private static final int SWITCH_ROW = 2;
    private static final int POOL_ROW = 3;

    private CxlGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void memoryPool_lendsThePinnedReserveAndTakesItBackWhenItGoesDown(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = pooledRack(helper, true);
        rack.pinCxlReserve(SERVER_ROW, RESERVE_MB, 0);
        helper.startSequence()
                .thenExecuteAfter(2 * SECOND + 2, () -> helper.assertTrue(rack.cxlPooledMb(SERVER_ROW)
                        == 2 * MODULE_MB, "two 48 GB modules hold the 64 GB pinned; got "
                        + rack.cxlPooledMb(SERVER_ROW)))
                .thenExecute(() -> rack.getServers().extractItem(POOL_ROW, 1, false))
                .thenExecuteAfter(2 * SECOND + 2, () -> helper.assertTrue(rack.cxlPooledMb(SERVER_ROW) == 0L,
                        "its pool taken out, nothing is lent; got " + rack.cxlPooledMb(SERVER_ROW)))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void memoryPool_lendsNothingWithoutTheSwitch(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = pooledRack(helper, false);
        rack.pinCxlReserve(SERVER_ROW, RESERVE_MB, 0);
        helper.runAfterDelay(2 * SECOND + 2, () -> {
            helper.assertTrue(rack.cxlPooledMb(SERVER_ROW) == 0L, "no switch, no loan; got "
                    + rack.cxlPooledMb(SERVER_ROW));
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void memoryPool_traysTakeOnlyTheNewestMemory(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = pooledRack(helper, true);
        final List<Integer> trays = rack.frontSlotsOf(RackLayout.SlotRole.MODULE);
        helper.assertTrue(trays.size() == 10, "the Memory Pool's ten trays; got " + trays.size());
        helper.assertTrue(!rack.getFrontSlots().insertItem(trays.getFirst(),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get()), true).isEmpty(), "a tray takes no DDR3 module");
        helper.succeed();
    }

    /* An Exa Server Rack with a server, the CXL Switch if {@code withSwitch}, and a Memory Pool of 48 GB modules. */
    private static ServerRackBlockEntity pooledRack(final GameTestHelper helper, final boolean withSwitch) {
        final BlockState state = ComputingModule.EXA_SERVER_RACK.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        helper.setBlock(RACK, state);
        state.getBlock().setPlacedBy(helper.getLevel(), helper.absolutePos(RACK), state, null, ItemStack.EMPTY);
        if (!(helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no rack at " + RACK);
        }
        rack.getServers().setStackInSlot(SERVER_ROW, ServerStacks.defaultServer());
        if (withSwitch) {
            rack.getServers().setStackInSlot(SWITCH_ROW, new ItemStack(ComputingModule.CXL_SWITCH.get()));
        }
        rack.getServers().setStackInSlot(POOL_ROW, new ItemStack(ComputingModule.CXL_MEMORY_POOL.get()));
        for (final int tray : rack.frontSlotsOf(RackLayout.SlotRole.MODULE).subList(0, 2)) {
            rack.getFrontSlots().insertItem(tray, new ItemStack(ExaModules.RAM_DDR5_49152.get()), false);
        }
        return rack;
    }
}
