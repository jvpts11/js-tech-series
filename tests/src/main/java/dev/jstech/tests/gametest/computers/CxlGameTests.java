/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaGraphics;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.devices.DeviceMaps;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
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
 * lent goes back when its pool goes down. A card the Accelerator Pool lends is the server's to its system too.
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
    private static final int CARDS_ROW = 5;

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

    /* A card lent over CXL is the server's own to its system: listed among its parts and on its board's bus. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void acceleratorPool_cardLentIsListedByTheServersSystem(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = pooledRack(helper, true);
        rack.getServers().setStackInSlot(CARDS_ROW, new ItemStack(ComputingModule.ACCELERATOR_POOL.get()));
        final ItemStack card = new ItemStack(ExaGraphics.GPU_VERTEX_RTX_6070.get());
        rack.getFrontSlots().insertItem(rack.frontSlotsOf(RackLayout.SlotRole.CARD).getFirst(), card.copy(), false);
        final IOsHost server = rack.unitHost(SERVER_ROW);
        helper.assertTrue(cardsListed(helper, server, card) == 0, "nothing pinned, no card is lent yet");
        rack.pinCxlReserve(SERVER_ROW, 0L, 1);
        helper.startSequence()
                .thenExecuteAfter(2 * SECOND + 2, () -> {
                    helper.assertTrue(server.hardwareStacks().stream().filter(part -> part.is(card.getItem())).count()
                            == 1L, "the card lent is among the server's parts");
                    helper.assertTrue(cardsListed(helper, server, card) == 1, "and on its device list, once");
                })
                .thenExecute(() -> rack.pinCxlReserve(SERVER_ROW, 0L, 0))
                .thenExecuteAfter(2 * SECOND + 2, () -> helper.assertTrue(cardsListed(helper, server, card) == 0,
                        "given back, it is listed no more"))
                .thenSucceed();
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

    /* How many times the device list of {@code server} names {@code card}. */
    private static long cardsListed(final GameTestHelper helper, final IOsHost server, final ItemStack card) {
        final Text name = GameText.of(card.getHoverName());
        return DeviceMaps.of(helper.getLevel(), server).video().stream().filter(video -> video.name().equals(name))
                .count();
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
