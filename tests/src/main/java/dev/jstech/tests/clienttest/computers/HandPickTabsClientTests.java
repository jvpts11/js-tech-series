/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.chain.machine.MoulderBlockEntity;
import dev.jstech.computers.chain.machine.MouldCutting;
import dev.jstech.computers.chain.machine.WaferMachineBlockEntity;
import dev.jstech.core.client.machine.MachineScreen;
import dev.jstech.core.machine.MachineMenu;
import dev.jstech.core.machine.MachineScreenLayout;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Vintage made with no computer (computers/docs/design/survival.md): the Injection Moulder's Pantograph tab and the
 * Vintage Lithography Station's Masks tab, each opened on its machine with a blank in its slot, a row picked and the
 * button pressed, as their approved mocks show them: the list on its green LCD, the slot, the LCD counting down.
 */
public final class HandPickTabsClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final BlockPos CORNER = new BlockPos(2, 2, 4);
    /* The tab of the machine's own, the sixth; on its face the second row of the list, and each tab's button. */
    private static final int OWN_TAB = MachineScreenLayout.TABS;
    private static final int[] SECOND_ROW = {100, 61};
    private static final int[] CUT = {46, 95};
    private static final int[] WRITE = {64, 77};

    private HandPickTabsClientTests() {
    }

    @ClientTest(timeoutTicks = 1600)
    public static void moulder_pantographTabCutsAVintageMould(final ClientTestContext ctx) {
        final ChainMachine machine = ChainMachines.byId("injection_moulder").orElseThrow();
        final BlockPos terminal = terminalOf(machine);
        ctx.thenServer(0, level -> ctx.serverPlayer().getInventory().clearContent())
                .thenBuild(0, world -> build(world::setBlock, machine))
                .thenWaitUntilServer(level -> moulder(ctx, level, terminal).formed(), SETTLE * 30,
                        "the Injection Moulder to form", level -> "it stands unformed")
                .thenServer(SETTLE, level -> moulder(ctx, level, terminal).getInventory().insertItem(0,
                        new ItemStack(ChainChips.MOULD_BLANK.get()), false))
                .thenTeleport(SETTLE, terminal.north(2), Direction.SOUTH)
                .thenRightClick(SETTLE, terminal)
                .thenAwaitScreen(MachineScreen.class, SCREEN_WAIT)
                .then(SETTLE, () -> {
                    ctx.assertTrue(menu(ctx).tabs() == OWN_TAB + 1, "the moulder's screen has its Pantograph tab after"
                            + " the five: " + menu(ctx).tabs() + " tabs");
                    tab(ctx, OWN_TAB);
                })
                .then(SETTLE, () -> face(ctx, SECOND_ROW))
                .thenWaitUntilServer(level -> moulder(ctx, level, terminal).picks().picked(MouldCutting.byHand())
                        == 1, SCREEN_WAIT, "the second row to be picked", level -> "not picked")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "pantograph-ready")
                .then(0, () -> face(ctx, CUT))
                .thenWaitUntilServer(level -> moulder(ctx, level, terminal).cuts() != null, SCREEN_WAIT,
                        "CUT to start the cutting", level -> "refused: " + moulder(ctx, level, terminal).picks()
                                .refusal())
                .thenScreenshot(SETTLE * 20, "pantograph-cutting")
                .thenWaitUntilServer(level -> !moulder(ctx, level, terminal).getInventory().getStackInSlot(0)
                        .is(ChainChips.MOULD_BLANK.get()), SCREEN_WAIT * 2, "the mould to be cut on the blank",
                        level -> "still a blank");
    }

    @ClientTest(timeoutTicks = 1600)
    public static void vintageStation_masksTabWritesAMask(final ClientTestContext ctx) {
        final ChainMachine machine = ChainMachines.byId("lithography_vintage").orElseThrow();
        final BlockPos terminal = terminalOf(machine);
        ctx.thenServer(0, level -> ctx.serverPlayer().getInventory().clearContent())
                .thenBuild(0, world -> build(world::setBlock, machine))
                .thenWaitUntilServer(level -> station(ctx, level, terminal).formed(), SETTLE * 30,
                        "the Vintage Lithography Station to form", level -> "it stands unformed")
                .thenServer(SETTLE, level -> station(ctx, level, terminal).getInventory().insertItem(1,
                        new ItemStack(ChainChips.MASK_BLANK.get()), false))
                .thenTeleport(SETTLE, terminal.north(2), Direction.SOUTH)
                .thenRightClick(SETTLE, terminal)
                .thenAwaitScreen(MachineScreen.class, SCREEN_WAIT)
                .then(SETTLE, () -> {
                    ctx.assertTrue(menu(ctx).tabs() == OWN_TAB + 1, "the station's screen has its Masks tab after the"
                            + " five: " + menu(ctx).tabs() + " tabs");
                    tab(ctx, OWN_TAB);
                })
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "masks-ready")
                .then(0, () -> face(ctx, WRITE))
                .thenWaitUntilServer(level -> station(ctx, level, terminal).writes() != null, SCREEN_WAIT,
                        "WRITE to start the writing", level -> "refused: " + station(ctx, level, terminal).picks()
                                .refusal())
                .thenScreenshot(SETTLE * 20, "masks-writing");
    }

    /* Lays {@code machine}'s blocks from {@link #CORNER} facing north, its terminal at its place. */
    private static void build(final Placer world, final ChainMachine machine) {
        final List<List<String>> layers = machine.layers();
        for (int y = 0; y < layers.size(); y++) {
            for (int z = 0; z < layers.get(y).size(); z++) {
                final String row = layers.get(y).get(z);
                for (int x = 0; x < row.length(); x++) {
                    final char letter = row.charAt(x);
                    final Block block = letter == '#' ? ChainMachines.terminalOf(machine).get()
                            : ChainMachineBlocks.byId(machine.legend().get(letter)).get();
                    final BlockState state = block.defaultBlockState();
                    world.place(CORNER.offset(x, y, z), state.hasProperty(HorizontalDirectionalBlock.FACING)
                            ? state.setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH) : state);
                }
            }
        }
    }

    /* Where {@link #build} lays the terminal of {@code machine}. */
    private static BlockPos terminalOf(final ChainMachine machine) {
        final List<List<String>> layers = machine.layers();
        for (int y = 0; y < layers.size(); y++) {
            for (int z = 0; z < layers.get(y).size(); z++) {
                final int x = layers.get(y).get(z).indexOf('#');
                if (x >= 0) {
                    return CORNER.offset(x, y, z);
                }
            }
        }
        throw new IllegalArgumentException(machine.id() + " has no terminal");
    }

    private static MoulderBlockEntity moulder(final ClientTestContext ctx, final ServerLevel level,
                                              final BlockPos terminal) {
        return (MoulderBlockEntity) level.getBlockEntity(ctx.abs(terminal));
    }

    private static WaferMachineBlockEntity station(final ClientTestContext ctx, final ServerLevel level,
                                                   final BlockPos terminal) {
        return (WaferMachineBlockEntity) level.getBlockEntity(ctx.abs(terminal));
    }

    private static MachineMenu menu(final ClientTestContext ctx) {
        return ((MachineScreen) Objects.requireNonNull(ctx.mc().screen, "no screen")).getMenu();
    }

    /* Clicks tab {@code index} of the machine's screen, drawn in the middle of the window. */
    private static void tab(final ClientTestContext ctx, final int index) {
        ctx.click(left(ctx) + MachineScreenLayout.tabX(index) + MachineScreenLayout.TAB_WIDTH / 2.0,
                top(ctx) + MachineScreenLayout.TAB_HEIGHT / 2.0);
    }

    /* Clicks the point {@code at} of the steel face. */
    private static void face(final ClientTestContext ctx, final int[] at) {
        ctx.click(left(ctx) + MachineScreenLayout.faceX(at[0]) + 0.5, top(ctx) + MachineScreenLayout.faceY(at[1])
                + 0.5);
    }

    private static int left(final ClientTestContext ctx) {
        return (ctx.mc().getWindow().getGuiScaledWidth() - MachineScreenLayout.WIDTH) / 2;
    }

    private static int top(final ClientTestContext ctx) {
        return (ctx.mc().getWindow().getGuiScaledHeight() - MachineScreenLayout.HEIGHT) / 2;
    }

    /* Where the machine's blocks are set: the test's builder. */
    @FunctionalInterface
    private interface Placer {
        void place(BlockPos at, BlockState state);
    }
}
