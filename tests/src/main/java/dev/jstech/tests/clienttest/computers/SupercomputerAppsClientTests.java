/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.SeismicDevices;
import dev.jstech.computers.block.SeismicStationBlock;
import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.SeismicStationScreen;
import dev.jstech.computers.client.os.ClusterManagerApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.SeismicViewerApp;
import dev.jstech.computers.client.os.WeatherApp;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.gui.layout.ClusterSectionsLayout;
import dev.jstech.computers.gui.layout.SeismicStationLayout;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.program.Programs;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The supercomputers' windows as a player sees them (computers/docs/design/servers-and-racks.md): the Weather
 * program and the Seismic Viewer opened on a network's computer, a Seismic Survey Station's own window, and each tab
 * of the reworked Cluster Manager, every one photographed for the mocks to be held against.
 */
public final class SupercomputerAppsClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 200;
    private static final int WAIT = 400;
    private static final int BOOT_WAIT = 1_200;
    // The crafting network's computer and its monitor, as the test kit builds it.
    private static final BlockPos COMPUTER_MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos AT_COMPUTER = new BlockPos(8, 2, 2);
    // The Cluster Manager on a datacenter section's backbone.
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 3);
    private static final BlockPos CABLE_A = new BlockPos(2, 2, 3);
    private static final BlockPos CABLE_B = new BlockPos(3, 2, 3);
    private static final BlockPos MANAGER = new BlockPos(3, 2, 2);
    private static final BlockPos MANAGER_MONITOR = MANAGER.west();
    private static final BlockPos AT_MANAGER = MANAGER_MONITOR.north(2);
    private static final BlockPos ROUTER = new BlockPos(4, 2, 3);
    private static final BlockPos SECTION_CABLE = new BlockPos(5, 2, 3);
    private static final BlockPos RACK = new BlockPos(6, 2, 3);
    // A seismic station south of the backbone's second cable, its rear's port on the cable.
    private static final BlockPos STATION_REAR = new BlockPos(3, 2, 4);
    private static final BlockPos STATION_FRONT = new BlockPos(3, 2, 5);
    private static final BlockPos AT_STATION = new BlockPos(5, 2, 4);
    private static final String WEATHER = Programs.WEATHER.toString();
    private static final String SEISMIC_VIEWER = Programs.SEISMIC_VIEWER.toString();
    private static final String CLUSTER_MANAGER = Programs.CLUSTER_MANAGER.toString();
    /* Inventory, Jobs, Images, Monitoring and Alerts; Research only with J's Industrial. */
    private static final String[] SECTIONS = {"inventory", "jobs", "images", "monitoring", "alerts"};
    /* The rows "New group..." stands under: every machine, and the one section. */
    private static final int NEW_GROUP_AFTER = 2;

    private SupercomputerAppsClientTests() {
    }

    /** The Weather program and the Seismic Viewer open on a computer of the network and answer from it. */
    @ClientTest(timeoutTicks = 3000)
    public static void weatherAndSeismicViewer_openOnANetworksComputer(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), ResourceLocation.fromNamespaceAndPath(
                            JsComputers.MODID, "frames_10"), Programs.WEATHER, Programs.SEISMIC_VIEWER);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(COMPUTER_MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, AT_COMPUTER, Direction.WEST)
                .thenRightClick(SETTLE, COMPUTER_MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(WEATHER))
                .thenWaitUntil(() -> DesktopSteps.app(ctx, WEATHER, WeatherApp.class) != null, SCREEN_WAIT,
                        "the Weather program to open")
                .then(SETTLE * 10, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "weather")
                .then(SETTLE, () -> DesktopScreen.requestOpen(SEISMIC_VIEWER))
                .thenWaitUntil(() -> DesktopSteps.app(ctx, SEISMIC_VIEWER, SeismicViewerApp.class) != null,
                        SCREEN_WAIT, "the Seismic Viewer to open")
                .then(SETTLE * 10, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "seismic-viewer");
    }

    /** A Seismic Survey Station on the network opens its own window: its name, the squares, the machines, START. */
    @ClientTest(timeoutTicks = 2000)
    public static void seismicStation_opensItsWindow(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.placeRunningMainframe(MAINFRAME);
                    world.setBlock(CABLE_A, ComputingModule.HBW_CABLE);
                    world.setBlock(CABLE_B, ComputingModule.HBW_CABLE);
                    final BlockState rear = SeismicDevices.SEISMIC_STATION.get().defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH)
                            .setValue(SeismicStationBlock.PART, SeismicStationBlock.REAR);
                    world.setBlock(STATION_REAR, rear);
                    world.setBlock(STATION_FRONT, rear.setValue(SeismicStationBlock.PART, SeismicStationBlock.FRONT));
                })
                .thenWaitUntilServer(level -> mainframe(ctx, level).networkUuid() != null, WAIT,
                        "the Mainframe to run its network", level -> "no network yet")
                .thenTeleport(SETTLE * 5, AT_STATION, Direction.WEST)
                .thenRightClick(SETTLE, STATION_REAR)
                .thenAwaitScreen(SeismicStationScreen.class, SCREEN_WAIT)
                .then(SETTLE * 10, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "seismic-station");
        // Each square a click away: the largest, then the smallest.
        for (final int side : new int[] {SeismicStationLayout.SIDES - 1, 0}) {
            ctx.then(SETTLE, () -> ctx.clickGui(SeismicStationLayout.RIGHT_X + SeismicStationLayout.COLUMN_W / 2,
                            SeismicStationLayout.rowY(SeismicStationLayout.TOP_Y, side)
                                    + SeismicStationLayout.ROW_PITCH / 2))
                    .thenWaitUntilServer(level -> station(ctx, level).sideIndex() == side, SCREEN_WAIT,
                            "a click to choose square " + side, level -> "side=" + station(ctx, level).sideIndex());
        }
    }

    /** Each tab of the reworked Cluster Manager, a datacenter section on its network. */
    @ClientTest(timeoutTicks = 3000)
    public static void clusterManager_showsEachOfItsTabs(final ClientTestContext ctx) {
        ClientTestContext steps = managerOpen(ctx);
        for (int i = 0; i < SECTIONS.length; i++) {
            final int tab = i;
            steps = steps.then(SETTLE * 2, () -> ctx.clickDesktop(manager(ctx).sectionPoint(tab)))
                    .then(SETTLE * 6, () -> ctx.mc().getToasts().clear())
                    .thenScreenshot(SETTLE, "cluster-manager-" + SECTIONS[tab]);
        }
    }

    /**
     * What is typed last in one of the Cluster Manager's dialogs is sent by its OK: the button takes the keyboard from
     * the field, which keeps its text only then, before it reads it.
     */
    @ClientTest(timeoutTicks = 3000)
    public static void clusterManager_sendsWhatWasTypedLastInADialog(final ClientTestContext ctx) {
        managerOpen(ctx)
                .then(SETTLE * 2, () -> ctx.clickDesktop(manager(ctx).pointNear(ClusterSectionsLayout.LEFT,
                        ClusterSectionsLayout.newGroupButton(NEW_GROUP_AFTER))))
                .thenWaitUntil(() -> manager(ctx).asking(), SCREEN_WAIT, "\"New group...\" to open its dialog")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).fieldPoint(0)))
                .then(SETTLE, () -> ctx.type("Compute"))
                // The OK is the leftmost of the dialog's two buttons, along its foot.
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).pointNear(0, ClusterSectionsLayout.HEIGHT)))
                .thenWaitUntil(() -> !manager(ctx).asking(), SCREEN_WAIT, "OK to close the dialog")
                .thenWaitUntilServer(level -> ClusterBook.groups(level.getServer(), mainframe(ctx, level)
                                .networkUuid()).containsKey("Compute"), WAIT, "the group typed to be made",
                        level -> "groups " + ClusterBook.groups(level.getServer(), mainframe(ctx, level)
                                .networkUuid()).keySet());
    }

    /* The Cluster Manager open and maximized on a computer whose network has one datacenter section. */
    private static ClientTestContext managerOpen(final ClientTestContext ctx) {
        return ctx.thenBuild(0, world -> {
                    world.placeRunningMainframe(MAINFRAME);
                    world.setBlock(CABLE_A, ComputingModule.HBW_CABLE);
                    world.setBlock(CABLE_B, ComputingModule.HBW_CABLE);
                    world.setBlock(ROUTER, ComputingModule.SERVER_ROUTER.get().defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
                    world.setBlock(SECTION_CABLE, ComputingModule.HBW_CABLE);
                    world.setBlock(RACK, ComputingModule.SERVER_RACK.get().defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
                    TestWorldBuilder.mountDefaultServer(world.blockEntity(RACK, ServerRackBlockEntity.class), 0);
                    world.setBlock(MANAGER, ComputingModule.CLUSTER_MANAGEMENT_COMPUTER.get());
                    world.faceRearTowardCable(MANAGER);
                    final ClusterManagementComputerBlockEntity manager = world.blockEntity(MANAGER,
                            ClusterManagementComputerBlockEntity.class);
                    build(manager.getHardware());
                    manager.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_10"));
                    manager.console().install(CLUSTER_MANAGER);
                    manager.togglePower();
                    world.placeMonitor(MANAGER_MONITOR, Direction.SOUTH);
                })
                .thenWaitUntilServer(level -> mainframe(ctx, level).networkUuid() != null, WAIT,
                        "the Mainframe to run its network", level -> "no network yet")
                .thenTeleport(SETTLE * 10, AT_MANAGER, Direction.SOUTH)
                .thenRightClick(SETTLE, MANAGER_MONITOR)
                .thenAwaitScreen(DesktopScreen.class, SCREEN_WAIT * 2)
                .then(SETTLE * 4, () -> DesktopScreen.requestOpen(CLUSTER_MANAGER))
                .thenWaitUntil(() -> manager(ctx) != null, SCREEN_WAIT, "the Cluster Manager to open")
                .then(SETTLE, () -> ctx.clickDesktop(ctx.screen(DesktopScreen.class).windowFor(CLUSTER_MANAGER)
                        .buttonCentre(DesktopWindow.BUTTON_MAXIMIZE)))
                .thenWaitUntil(() -> manager(ctx).clustersKnown() == 1, SCREEN_WAIT,
                        "the manager to know the section");
    }

    /* The manager built as a Standard desktop computer with the Fabric Host Adapter and a disk for its system. */
    private static void build(final ItemStackHandler hardware) {
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get()));
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_CENTRO_C7_4790K.get()));
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.PSU_SLOT,
                new ItemStack(ComputingModule.PSU_650G.get()));
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.PCIE_SLOTS_START,
                new ItemStack(ComputingModule.FABRIC_HOST_ADAPTER.get()));
        hardware.setStackInSlot(ClusterManagementComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
    }

    private static MainframeBlockEntity mainframe(final ClientTestContext ctx, final ServerLevel level) {
        return (MainframeBlockEntity) level.getBlockEntity(ctx.abs(MAINFRAME));
    }

    private static SeismicStationBlockEntity station(final ClientTestContext ctx, final ServerLevel level) {
        return (SeismicStationBlockEntity) level.getBlockEntity(ctx.abs(STATION_REAR));
    }

    private static ClusterManagerApp manager(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, CLUSTER_MANAGER, ClusterManagerApp.class);
    }
}
