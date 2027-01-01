/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.CoolingItems;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ComputerKit;
import dev.jstech.computers.chain.machine.LargeKit;
import dev.jstech.computers.chain.machine.PrebuilderBlockEntity;
import dev.jstech.computers.chain.machine.PreinstallerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.os.BoardFirmware;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.ChainMachineSite;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The two large machines at work (computers/docs/design/survival.md): the Large Prebuilder rolls the empty cabinet out
 * and its two arms bring every part to its seat, the scanner passes over it and it rolls back in; the Large
 * Preinstaller plugs into the machine and writes it, its console saying how far. Before they form they are their
 * blocks, and each has its own window.
 */
public final class LargeMachineClientTests {

    private static final int SETTLE = 4;
    private static final int WAIT = 1_600;
    private static final BlockPos CORNER = new BlockPos(3, 2, 6);
    private static final BlockPos IN_FRONT = CORNER.offset(1, 1, -6);
    private static final BlockPos TO_THE_SIDE = CORNER.offset(-3, 2, -4);
    private static final Vec3 MIDDLE = new Vec3(3.5, 1.9, 1.5);
    /* How far through the job each picture is taken. */
    private static final float[] BUILDING = {0.02F, 0.12F, 0.3F, 0.45F, 0.6F, 0.75F, 0.88F, 0.93F};
    private static final float[] WRITING = {0.05F, 0.14F, 0.24F, 0.3F, 0.5F, 0.7F, 0.82F, 0.95F};
    private static final float[] PLUGGED = {0.14F, 0.24F, 0.3F, 0.5F, 0.82F};

    private LargeMachineClientTests() {
    }

    @ClientTest(timeoutTicks = 6000)
    public static void largePrebuilder_putsAMainframeTogetherPartByPart(final ClientTestContext ctx) {
        final BlockPos terminal = stands(ctx, "large_prebuilder");
        builds(ctx, terminal, "large-prebuilder-mainframe", mainframeKit());
        window(ctx, terminal, "large-prebuilder-window");
    }

    @ClientTest(timeoutTicks = 6000)
    public static void largePrebuilder_putsASubframeAModuleAndAGatewayTogether(final ClientTestContext ctx) {
        final BlockPos terminal = stands(ctx, "large_prebuilder");
        builds(ctx, terminal, "large-prebuilder-subframe", List.of(new ItemStack(ComputingModule.SUBFRAME.get()),
                new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get()),
                new ItemStack(ComputingModule.CPU_SERVO_2620.get(), 2),
                new ItemStack(CoolingItems.STANDARD_STOCK_COOLER.get(), 2),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 8),
                new ItemStack(ComputingModule.PSU_650G.get(), 2)));
        builds(ctx, terminal, "large-prebuilder-module", List.of(new ItemStack(MainframeModules.block(
                MainframeModuleKind.CARD_EXPANSION, MainframeStyle.ofEra(ComputingModule.MAINFRAME.get().era()))),
                new ItemStack(ComputingModule.GPU_HD_7970.get(), 5)));
        builds(ctx, terminal, "large-prebuilder-gateway", List.of(new ItemStack(ComputingModule.WAN_GATEWAY.get()),
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()),
                new ItemStack(ComputingModule.CPU_SERVO_2620.get(), 4),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 6), new ItemStack(ComputingModule.PSU_650G.get())));
    }

    @ClientTest(timeoutTicks = 6000)
    public static void largePreinstaller_writesAMainframe(final ClientTestContext ctx) {
        final BlockPos terminal = stands(ctx, "large_preinstaller");
        final List<ItemStack> kit = mainframeKit();
        kit.set(1, BoardFirmware.blanked(kit.get(1)));
        final ComputerKit.Built prebuilt = LargeKit.KIT.assemble(kit.getFirst(), kit.subList(1, kit.size()));
        final List<ItemStack> given = new ArrayList<>(List.of(prebuilt.computer()));
        given.addAll(InstallerStacks.disksOf(OsRegistry.getOs(EraKit.NETWORK_OS)));
        gives(ctx, terminal, given);
        shoots(ctx, terminal, "large-preinstaller-mainframe", WRITING, machine ->
                machine instanceof PreinstallerBlockEntity writing ? writing.done() : 0);
        window(ctx, terminal, "large-preinstaller-window");
    }

    /* Each cabinet is of a size and a front of its own: the head has to find the port of each. */
    @ClientTest(timeoutTicks = 12_000)
    public static void largePreinstaller_writesCabinetsOfOtherAgesASubframeAndAGateway(final ClientTestContext ctx) {
        final BlockPos terminal = stands(ctx, "large_preinstaller");
        writes(ctx, terminal, "vintage", List.of(new ItemStack(ComputingModule.VINTAGE_MAINFRAME.get()),
                new ItemStack(HardwareItems.MOTHERBOARD_MTX_VINTAGE.get()),
                new ItemStack(HardwareItems.CPU_INTEGRA_PENTIX_PRO_200.get(), 4),
                new ItemStack(CoolingItems.VINTAGE_STOCK_COOLER.get(), 4),
                new ItemStack(HardwareItems.RAM_SIMM_4.get(), 8), new ItemStack(HardwareItems.PSU_300.get()),
                new ItemStack(HardwareItems.DISK_TRENCH_200M.get(), 2)));
        writes(ctx, terminal, "advanced", List.of(new ItemStack(ComputingModule.ADVANCED_MAINFRAME.get()),
                new ItemStack(HardwareItems.MOTHERBOARD_MTX_A_SP3.get()),
                new ItemStack(HardwareItems.CPU_VELOCION_EPIC_7302.get(), 4),
                new ItemStack(CoolingItems.ADVANCED_TOWER_COOLER.get(), 4),
                new ItemStack(HardwareItems.RAM_DDR4_65536_RDIMM.get(), 8), new ItemStack(ExaModules.PSU_5500T.get()),
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.TB_1), 2)));
        writes(ctx, terminal, "subframe", List.of(new ItemStack(ComputingModule.SUBFRAME.get()),
                new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get()),
                new ItemStack(ComputingModule.CPU_SERVO_2620.get(), 2),
                new ItemStack(CoolingItems.STANDARD_STOCK_COOLER.get(), 2),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 4), new ItemStack(ComputingModule.PSU_650G.get(), 2),
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.TB_1))));
        writes(ctx, terminal, "gateway", List.of(new ItemStack(ComputingModule.WAN_GATEWAY.get()),
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()),
                new ItemStack(ComputingModule.CPU_SERVO_2620.get(), 4),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 6), new ItemStack(ComputingModule.PSU_650G.get()),
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.TB_1))));
    }

    /* Puts {@code kit} together, its board blank, gives it and the network's system to the machine and shoots it. */
    private static void writes(final ClientTestContext ctx, final BlockPos terminal, final String label,
                               final List<ItemStack> kit) {
        final List<ItemStack> parts = new ArrayList<>(kit.subList(1, kit.size()));
        parts.set(0, BoardFirmware.blanked(parts.getFirst()));
        final ComputerKit.Built built = LargeKit.KIT.assemble(kit.getFirst(), parts);
        ctx.then(0, () -> ctx.assertTrue(built.built(), label + " goes together: " + built.said()));
        final List<ItemStack> given = new ArrayList<>(List.of(built.computer()));
        given.addAll(InstallerStacks.disksOf(OsRegistry.getOs(EraKit.NETWORK_OS)));
        gives(ctx, terminal, given);
        shoots(ctx, terminal, "large-preinstaller-" + label, PLUGGED, machine ->
                machine instanceof PreinstallerBlockEntity writing ? writing.done() : 0);
        ctx.thenWaitUntilServer(level -> machine(ctx, level, terminal).status() != MachineStatus.WORKING, WAIT,
                "it to be written", level -> "still at work")
                .thenServer(0, level -> {
                    final ItemStackHandler slots = machine(ctx, level, terminal).getInventory();
                    for (int slot = 0; slot < slots.getSlots(); slot++) {
                        slots.setStackInSlot(slot, ItemStack.EMPTY);
                    }
                });
    }

    /* Raises the machine, shot as the blocks it is made of and then formed and idle, and stands the player before it. */
    private static BlockPos stands(final ClientTestContext ctx, final String id) {
        final ChainMachine machine = ChainMachineSite.machine(id);
        // Laid nowhere, only to learn where its terminal goes.
        final BlockPos terminal = ChainMachineSite.lay(machine, CORNER, (at, state) -> { });
        ctx.thenGive(0)
                .thenTeleport(SETTLE, TO_THE_SIDE, Direction.SOUTH)
                .thenBuild(0, world -> ChainMachineSite.lay(machine, CORNER, (at, state) -> {
                    if (!at.equals(terminal)) {
                        world.setBlock(at, state);
                    }
                }))
                .then(SETTLE, () -> ctx.lookAt(Vec3.atLowerCornerOf(ctx.abs(CORNER)).add(MIDDLE)))
                .thenScreenshot(SETTLE, id.replace('_', '-') + "-blocks")
                .thenBuild(0, world -> ChainMachineSite.lay(machine, CORNER, world::setBlock))
                .thenWaitUntilServer(level -> machine(ctx, level, terminal).formed(), SETTLE * 60,
                        "the " + id + " to form", level -> "it stands unformed")
                .thenTeleport(SETTLE, IN_FRONT, Direction.SOUTH)
                .then(SETTLE, () -> ctx.lookAt(Vec3.atLowerCornerOf(ctx.abs(CORNER)).add(MIDDLE)))
                .thenScreenshot(SETTLE * 3, id.replace('_', '-') + "-idle");
        return terminal;
    }

    private static void builds(final ClientTestContext ctx, final BlockPos terminal, final String label,
                               final List<ItemStack> kit) {
        gives(ctx, terminal, kit);
        shoots(ctx, terminal, label, BUILDING, machine ->
                machine instanceof PrebuilderBlockEntity building ? building.done() : 0);
        ctx.thenWaitUntilServer(level -> machine(ctx, level, terminal).status() != MachineStatus.WORKING, WAIT,
                "it to be built", level -> "still at work")
                .thenServer(0, level -> machine(ctx, level, terminal).getInventory().setStackInSlot(
                        PrebuilderBlockEntity.INPUTS, ItemStack.EMPTY));
    }

    private static void gives(final ClientTestContext ctx, final BlockPos terminal, final List<ItemStack> things) {
        ctx.thenServer(SETTLE, level -> {
            for (final ItemStack thing : things) {
                ctx.assertTrue(ItemHandlerHelper.insertItem(machine(ctx, level, terminal).getInventory(), thing.copy(),
                        false).isEmpty(), "the machine takes " + thing);
            }
        }).thenWaitUntilServer(level -> machine(ctx, level, terminal).status() == MachineStatus.WORKING, WAIT,
                "the machine to work", level -> "status " + machine(ctx, level, terminal).status() + ", "
                        + machine(ctx, level, terminal).note());
    }

    private static void shoots(final ClientTestContext ctx, final BlockPos terminal, final String label,
                               final float[] moments, final ToDoubleFunction<Object> done) {
        for (final float moment : moments) {
            ctx.thenWaitUntil(() -> done.applyAsDouble(ctx.mc().level.getBlockEntity(ctx.abs(terminal))) >= moment,
                    WAIT, label + " to be " + moment + " done")
                    .thenScreenshot(0, label + "-" + Math.round(moment * 100));
        }
    }

    private static void window(final ClientTestContext ctx, final BlockPos terminal, final String label) {
        ctx.thenTeleport(SETTLE, new BlockPos(terminal.getX(), CORNER.getY(), CORNER.getZ() - 2), Direction.SOUTH)
                .then(SETTLE, () -> ctx.rightClick(terminal, Direction.NORTH))
                .thenScreenshot(SETTLE * 5, label)
                .then(0, () -> ctx.mc().player.closeContainer());
    }

    private static ChainMachineBlockEntity machine(final ClientTestContext ctx, final ServerLevel level,
                                                   final BlockPos terminal) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(terminal, ChainMachineBlockEntity.class);
    }

    private static List<ItemStack> mainframeKit() {
        return new ArrayList<>(List.of(new ItemStack(ComputingModule.MAINFRAME.get()),
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()),
                new ItemStack(ComputingModule.CPU_SERVO_2620.get(), 4),
                new ItemStack(CoolingItems.STANDARD_TOWER_COOLER.get(), 4),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 8),
                new ItemStack(ComputingModule.GPU_HD_7970.get(), 2), new ItemStack(ExaModules.PSU_5500T.get()),
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.TB_1), 2),
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.TB_4))));
    }
}
