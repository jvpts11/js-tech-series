/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.NetworkFixtures.placeRunningPC;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.block.MonitorKind;
import dev.jstech.computers.block.MonitorPanel;
import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.monitor.VideoMemory;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Exa's displays: the Exa Monitor, a flat panel that joins the panels like it, its touch version, used by touching
 * its glass, and the Holographic Monitor, a low plinth whose picture is projected in the air over it, as wide as the
 * player sets by sneaking at it, kept with the world, holding four monitors' video memory for each block of its width
 * and keeping its computer working; and the Exa's titanium peripheral cable, reaching 24.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ExaMonitorGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final List<BlockEntry<MonitorBlock>> DISPLAYS = List.of(ComputingModule.EXA_MONITOR,
            ComputingModule.EXA_TOUCH_MONITOR, ComputingModule.HOLOGRAPHIC_MONITOR);
    /* The plinth's height, in blocks. */
    private static final double PLINTH = 6.0 / 16.0;

    private ExaMonitorGameTests() {
    }

    @GameTest(template = ARENA)
    public static void everyExaDisplay_placesAMonitorAndGivesItselfBack(final GameTestHelper helper) {
        for (final BlockEntry<MonitorBlock> display : DISPLAYS) {
            helper.setBlock(WHERE, display.get());
            helper.assertTrue(helper.getBlockEntity(WHERE) instanceof MonitorBlockEntity,
                    display.getId().getPath() + " keeps a monitor's machine");
            helper.assertTrue(display.get().era() == HardwareEra.EXA, display.getId().getPath() + " is the Exa's");
            helper.getLevel().destroyBlock(helper.absolutePos(WHERE), true);
            helper.assertItemEntityPresent(display.get().asItem(), WHERE, 2.0);
            helper.killAllEntities();
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void kinds_touchTheTouchOneAndProjectTheHolographicOne(final GameTestHelper helper) {
        helper.assertTrue(MonitorKind.EXA.flat() && !MonitorKind.EXA.touch() && !MonitorKind.EXA.hologram(),
                "the Exa Monitor is a flat panel, neither touched nor projecting");
        helper.assertTrue(MonitorKind.TOUCH_EXA.flat() && MonitorKind.TOUCH_EXA.touch(),
                "its touch version is touched on its glass");
        helper.assertTrue(MonitorKind.HOLOGRAPHIC.hologram() && !MonitorKind.HOLOGRAPHIC.flat()
                && !MonitorKind.HOLOGRAPHIC.touch(), "the Holographic Monitor projects and joins nothing");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void holographicMonitor_standsOnALowPlinth(final GameTestHelper helper) {
        helper.setBlock(WHERE, ComputingModule.HOLOGRAPHIC_MONITOR.get());
        final double top = helper.getBlockState(WHERE).getShape(helper.getLevel(), helper.absolutePos(WHERE),
                CollisionContext.empty()).max(Direction.Axis.Y);
        helper.assertTrue(Math.abs(top - PLINTH) < 1.0E-6, "the plinth stands six sixteenths tall: " + top);
        helper.setBlock(WHERE, ComputingModule.EXA_MONITOR.get());
        final double whole = helper.getBlockState(WHERE).getShape(helper.getLevel(), helper.absolutePos(WHERE),
                CollisionContext.empty()).max(Direction.Axis.Y);
        helper.assertTrue(Math.abs(whole - 1.0) < 1.0E-6, "the Exa Monitor is a whole block: " + whole);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void holographicMonitor_sneakingWidensItsPictureAndTheWorldKeepsIt(final GameTestHelper helper) {
        helper.setBlock(WHERE, ComputingModule.HOLOGRAPHIC_MONITOR.get().defaultBlockState()
                .setValue(MonitorBlock.FACING, Direction.NORTH));
        final MonitorBlockEntity monitor = entity(helper, WHERE);
        helper.assertTrue(monitor.hologramWidth() == 1, "it projects one block wide at first");
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(),
                "hologram-test"));
        player.setShiftKeyDown(true);
        final BlockPos at = helper.absolutePos(WHERE);
        final BlockState state = helper.getLevel().getBlockState(at);
        final BlockHitResult top = new BlockHitResult(new Vec3(at.getX() + 0.5, at.getY() + PLINTH, at.getZ() + 0.5),
                Direction.UP, at, false);
        for (final int expected : new int[] {2, 3, MonitorBlockEntity.WIDEST_HOLOGRAM, 1, 2}) {
            state.useWithoutItem(helper.getLevel(), player, top);
            helper.assertTrue(monitor.hologramWidth() == expected,
                    "a sneak at the plinth makes it " + expected + " wide, not " + monitor.hologramWidth());
        }
        final CompoundTag saved = monitor.saveWithoutMetadata(helper.getLevel().registryAccess());
        helper.assertTrue(saved.getInt("HologramWidth") == 2, "the width is kept with the world: " + saved);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void holographicMonitor_holdsFourMonitorsOfMemoryForEachBlockOfWidth(final GameTestHelper helper) {
        final long block = VramLedger.monitorKbPerBlock(HardwareEra.EXA, true);
        helper.setBlock(WHERE.east(2), ComputingModule.EXA_MONITOR.get());
        helper.assertTrue(VideoMemory.monitorKb(entity(helper, WHERE.east(2))) == block,
                "an Exa Monitor holds one block of the Exa's video memory");
        helper.setBlock(WHERE, ComputingModule.HOLOGRAPHIC_MONITOR.get());
        final MonitorBlockEntity hologram = entity(helper, WHERE);
        helper.assertTrue(VideoMemory.monitorKb(hologram) == 4 * block,
                "a projection one block wide holds four: " + VideoMemory.monitorKb(hologram));
        hologram.widenHologram();
        hologram.widenHologram();
        helper.assertTrue(VideoMemory.monitorKb(hologram) == 12 * block,
                "three blocks wide, twelve: " + VideoMemory.monitorKb(hologram));
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void holographicMonitor_keepsItsComputerWorking(final GameTestHelper helper) {
        final BlockPos pc = new BlockPos(1, 2, 2);
        final BlockPos cable = new BlockPos(2, 2, 2);
        final BlockPos mon = new BlockPos(3, 2, 2);
        final PersonalComputerBlockEntity computer = placeRunningPC(helper, pc);
        // Eight gigabytes: room for a projection one block wide, which holds four of the Exa's 1 GB blocks.
        computer.getHardware().setStackInSlot(PersonalComputerBlockEntity.GPU_SLOTS_START,
                new ItemStack(HardwareItems.GPU_VERTEX_GTX_1080.get()));
        TestCables.lay(helper, cable, ComputingModule.PERIPHERAL_CABLE);
        helper.setBlock(mon, ComputingModule.HOLOGRAPHIC_MONITOR.get().defaultBlockState()
                .setValue(MonitorBlock.FACING, Direction.WEST));
        helper.startSequence()
                .thenExecuteAfter(40, () -> {
                    final MonitorBlockEntity hologram = entity(helper, mon);
                    helper.assertTrue(helper.getBlockState(mon).getValue(MonitorBlock.LIT),
                            "the projection lights once linked: linked to " + hologram.ownerPos() + ", needs "
                                    + hologram.starvedNeedKb() + " KB, " + hologram.starvedFreeKb() + " KB free");
                    final double share = VideoMemory.hologramLoad(helper.getLevel(), computer);
                    helper.assertTrue(Math.abs(share - 0.15) < 1.0E-9, "one block wide, it keeps its computer"
                            + " at fifteen hundredths of all it can do: " + share);
                    helper.assertTrue(computer.loadPercent() >= 15, "and the computer works that hard: "
                            + computer.loadPercent() + "%");
                })
                .thenSucceed();
    }

    /**
     * A server in a rack drawing a projection works for it as a desk computer does: its picture took the server's
     * video memory, yet the server neither worked nor drew any harder for it.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void holographicMonitor_keepsItsServerWorking(final GameTestHelper helper) {
        final BlockPos at = new BlockPos(1, 2, 1);
        final ServerRackBlockEntity rack = TestWorldBuilder.forGameTest(helper).placeSeededRack(at);
        // Eight gigabytes on the server's card: room for a projection one block wide.
        rack.getServers().setStackInSlot(0, ServerStacks.withCard(ComputingModule.SERVER.get(),
                HardwareItems.GPU_VERTEX_GTX_1080.get()));
        final BlockPos origin = helper.absolutePos(at);
        final List<BlockPos> cabinet = ServerRackStructure.allPositions(origin,
                helper.getBlockState(at).getValue(ServerRackBlock.FACING));
        final Direction out = Direction.Plane.HORIZONTAL.stream()
                .filter(side -> !cabinet.contains(origin.relative(side))).findFirst().orElseThrow();
        final BlockPos mon = at.relative(out, 2);
        TestCables.lay(helper, at.relative(out), ComputingModule.PERIPHERAL_CABLE);
        helper.setBlock(mon, ComputingModule.HOLOGRAPHIC_MONITOR.get().defaultBlockState()
                .setValue(MonitorBlock.FACING, out.getOpposite()));
        helper.startSequence()
                .thenExecuteAfter(40, () -> {
                    final MonitorBlockEntity hologram = entity(helper, mon);
                    helper.assertTrue(helper.getBlockState(mon).getValue(MonitorBlock.LIT),
                            "the projection lights once linked: linked to " + hologram.ownerPos() + ", needs "
                                    + hologram.starvedNeedKb() + " KB, " + hologram.starvedFreeKb() + " KB free");
                    final double share = VideoMemory.hologramLoad(helper.getLevel(), rack);
                    helper.assertTrue(Math.abs(share - 0.15) < 1.0E-9, "one block wide, it keeps its server at"
                            + " fifteen hundredths of all it can do: " + share);
                    helper.assertTrue(rack.loadPercent(0) >= 15, "and the server works that hard: "
                            + rack.loadPercent(0) + "%");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void exaMonitors_joinIntoOneScreen(final GameTestHelper helper) {
        helper.setBlock(WHERE, ComputingModule.EXA_MONITOR.get().defaultBlockState()
                .setValue(MonitorBlock.FACING, Direction.SOUTH));
        helper.setBlock(WHERE.east(), ComputingModule.EXA_MONITOR.get().defaultBlockState()
                .setValue(MonitorBlock.FACING, Direction.SOUTH));
        helper.setBlock(WHERE.west(), ComputingModule.HOLOGRAPHIC_MONITOR.get().defaultBlockState()
                .setValue(MonitorBlock.FACING, Direction.SOUTH));
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    final MonitorPanel panel = entity(helper, WHERE).panel();
                    helper.assertTrue(panel != null && panel.width() == 2 && panel.height() == 1,
                            "two Exa Monitors side by side make one screen two wide");
                    helper.assertTrue(entity(helper, WHERE.west()).panel() == null,
                            "a Holographic Monitor beside them joins nothing");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void exaPeripheralCable_reachesTwentyFour(final GameTestHelper helper) {
        helper.assertTrue(PeripheralLine.range(HardwareEra.EXA) == 24, "the Exa's titanium cable reaches 24 cables");
        helper.assertTrue(ComputingModule.EXA_PERIPHERAL_CABLE.get() != null, "and is a cable of its own");
        helper.succeed();
    }

    private static MonitorBlockEntity entity(final GameTestHelper helper, final BlockPos at) {
        if (!(helper.getBlockEntity(at) instanceof MonitorBlockEntity monitor)) {
            throw new IllegalStateException("no monitor at " + at);
        }
        return monitor;
    }
}
