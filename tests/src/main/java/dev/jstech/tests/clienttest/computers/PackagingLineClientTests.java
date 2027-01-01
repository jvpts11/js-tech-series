/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ChipClasses;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.core.client.machine.MachineScreen;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.ChainMachineSite;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Packaging Line at work, shot once a second as it starts and goes round its loop once; and its screen, the chips
 * of a wafer each in the slot of its class, and a slot with none saying under the mouse whose it is.
 */
public final class PackagingLineClientTests {

    private static final int SETTLE = 4;
    private static final int WAIT = 600;
    private static final int SECOND = 20;
    /* The five seconds of its start and the eight of its loop, and one more, to see the loop join itself. */
    private static final int SHOTS = 14;
    private static final BlockPos CORNER = new BlockPos(2, 2, 5);
    private static final BlockPos IN_FRONT = CORNER.offset(1, 1, -3);
    private static final Vec3 MIDDLE = new Vec3(1.5, 1.1, 1.0);
    private static final int CHIPS = 8;
    private static final int HALF_SLOT = 8;

    private PackagingLineClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void packagingLine_worksAndSortsItsChipsByTheirClass(final ClientTestContext ctx) {
        final ChainMachine machine = ChainMachineSite.machine("packaging_line");
        // Laid nowhere, only to learn where its terminal goes.
        final BlockPos terminal = ChainMachineSite.lay(machine, CORNER, (at, state) -> { });
        final Item chip = ChainParts.MEMORY_CHIPS.getFirst().get();
        ctx.thenGive(0)
                .thenBuild(0, world -> ChainMachineSite.lay(machine, CORNER, world::setBlock))
                .thenWaitUntilServer(level -> line(ctx, level, terminal).formed(), WAIT, "the Packaging Line to form",
                        level -> "it stands unformed")
                .thenTeleport(SETTLE, IN_FRONT, Direction.SOUTH)
                .then(SETTLE, () -> ctx.lookAt(Vec3.atLowerCornerOf(ctx.abs(CORNER)).add(MIDDLE)))
                .thenScreenshot(SECOND, "packaging-line-idle")
                .thenServer(0, level -> feed(line(ctx, level, terminal).getInventory(), chip))
                .thenWaitUntilServer(level -> line(ctx, level, terminal).status() == MachineStatus.WORKING, WAIT,
                        "the line to package the wafers", level -> "status " + line(ctx, level, terminal).status());
        for (int shot = 0; shot < SHOTS; shot++) {
            ctx.thenScreenshot(SECOND, "packaging-line-" + shot);
        }
        ctx.thenWaitUntilServer(level -> !made(ctx, level, terminal, 1).isEmpty(), WAIT, "the line to sort a wafer",
                        level -> "its first class is empty")
                .then(SETTLE, () -> ctx.rightClick(terminal, Direction.NORTH))
                .thenAwaitScreen(MachineScreen.class, WAIT)
                .then(SETTLE, () -> pointAtOutput(ctx, terminal, ChipClasses.MOST))
                .thenScreenshot(SETTLE, "packaging-line-screen")
                .thenServer(0, level -> ctx.assertTrue(made(ctx, level, terminal, 0).is(chip)
                                && ChipClasses.of(made(ctx, level, terminal, 1)) == 1, "the plain chips in the first "
                                + "slot and class A's in the next: " + made(ctx, level, terminal, 0) + ", "
                                + made(ctx, level, terminal, 1)))
                .then(0, () -> ctx.mc().player.closeContainer());
    }

    /* Two finished memory wafers of the Vintage with the packages and the bonding wire their chips take. */
    private static void feed(final IItemHandler in, final Item chip) {
        in.insertItem(0, new ItemStack(ChipWafers.ofChip(chip).orElseThrow().at(ChipWafers.Step.FINISHED).get(), 2),
                false);
        in.insertItem(1, new ItemStack(ChainParts.CERAMIC_PACKAGE.get(), 2 * CHIPS), false);
        in.insertItem(2, new ItemStack(ChainParts.ALUMINIUM_BONDING_WIRE.get(), 4 * CHIPS), false);
    }

    /* Rests the mouse on the slot of the chips of class {@code grade}, 0 the plain ones. */
    private static void pointAtOutput(final ClientTestContext ctx, final BlockPos terminal, final int grade) {
        final MachineScreen screen = ctx.screen(MachineScreen.class);
        final int wanted = ChainMachineSite.machine("packaging_line").layout().laneOutput(0, grade);
        for (final Slot slot : screen.getMenu().slots) {
            if (slot.container != ctx.mc().player.getInventory() && slot.getContainerSlot() == wanted) {
                ctx.pointAt(screen.getGuiLeft() + slot.x + HALF_SLOT, screen.getGuiTop() + slot.y + HALF_SLOT);
                return;
            }
        }
        throw new IllegalStateException("no slot for class " + grade + " at " + terminal);
    }

    /* What the line has in the slot of class {@code grade}. */
    private static ItemStack made(final ClientTestContext ctx, final ServerLevel level, final BlockPos terminal,
                                  final int grade) {
        final ChainMachineBlockEntity line = line(ctx, level, terminal);
        return line.getInventory().getStackInSlot(line.layout().laneOutput(0, grade));
    }

    private static ChainMachineBlockEntity line(final ClientTestContext ctx, final ServerLevel level,
                                                final BlockPos terminal) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(terminal, ChainMachineBlockEntity.class);
    }
}
