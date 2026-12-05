/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.client.PortableComputationalInterfaceRenderer;
import dev.jstech.computers.client.RotationalInterfaceScreen;
import dev.jstech.computers.client.RotationalScannerScreen;
import dev.jstech.computers.client.StationMonitorScreen;
import dev.jstech.computers.client.bus.LogisticsUplinkScreen;
import dev.jstech.computers.gui.layout.LogisticsUplinkLayout;
import dev.jstech.computers.gui.layout.RotationalInterfaceLayout;
import dev.jstech.computers.gui.layout.StationMonitorLayout;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.create.CreateComputers;
import dev.jstech.computers.integration.create.PortableComputationalInterfaceBlockEntity;
import dev.jstech.computers.integration.create.RotationalInterface;
import dev.jstech.computers.integration.create.RotationalScanner;
import dev.jstech.computers.integration.create.StationMonitorBlockEntity;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.testkit.client.ClientTestFailure;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/**
 * J's Computers' blocks for Create (computers/docs/CREATE.md) as a player works them, set beside their approved mocks:
 * a Rotational Interface's window drives its shaft, sets its speed and takes its name, the shaft drawn turning as
 * Create draws its own; a Rotational Scanner's window shows the network it reads; a Station Monitor takes its name in
 * its window's title; a Logistics Uplink's window shows each of its tabs; and two Portable Computational Interfaces
 * stand face to face. Run with {@code -PwithCreate}; without Create each passes at once.
 */
public final class CreateDevicesClientTests {

    /* A row along z 4: the interface's computer, the interface, a shaft, the scanner and its computer. */
    private static final BlockPos PC = new BlockPos(0, 2, 4);
    private static final BlockPos ROTATION = PC.east();
    private static final BlockPos SHAFT = ROTATION.east();
    private static final BlockPos SCANNER = SHAFT.east();
    private static final BlockPos SCANNER_PC = SCANNER.east();
    /* West of it, the monitor with its computer at its back, the uplink and the two portable interfaces. */
    private static final BlockPos MONITOR = new BlockPos(-2, 2, 4);
    private static final BlockPos MONITOR_PC = MONITOR.south();
    private static final BlockPos UPLINK = new BlockPos(-4, 2, 4);
    private static final BlockPos PORTABLE_WEST = new BlockPos(-8, 2, 4);
    private static final BlockPos PORTABLE_EAST = new BlockPos(-6, 2, 4);
    /* Where the player looks at the row from, and stands to work each block. */
    private static final BlockPos STAND = new BlockPos(-1, 3, -1);
    private static final BlockPos AT_THE_SHAFT = new BlockPos(2, 2, 2);
    private static final BlockPos AT_THE_MONITOR = new BlockPos(-3, 2, 2);
    private static final BlockPos AT_THE_PORTABLES = new BlockPos(-7, 2, 2);
    private static final int LINK_WAIT = 200;
    private static final int SCREEN_WAIT = 160;
    private static final int SETTLE = 4;
    /* How long the two portable interfaces take to find each other and push their connectors out, in ticks. */
    private static final int DOCKING = 60;
    /* The least brightness, the sum of red, green and blue, of a connector lit by the daylight around it. */
    private static final int LIT = 120;
    private static final String LIFT = "Lift";
    private static final String YARD = "Ore yard";

    private CreateDevicesClientTests() {
    }

    @ClientTest(timeoutTicks = 1600)
    public static void rotationalInterface_windowDrivesItsShaftAndTakesItsName(final ClientTestContext ctx) {
        if (!CreateComputers.on()) {
            return;
        }
        atTheRow(ctx)
                .thenTeleport(SETTLE, AT_THE_SHAFT, Direction.SOUTH)
                .thenRightClick(SETTLE, ROTATION)
                .thenAwaitScreen(RotationalInterfaceScreen.class, SCREEN_WAIT)
                .then(SETTLE, () -> ctx.click(rotationWindow(ctx).rockerCentre(true)[0],
                        rotationWindow(ctx).rockerCentre(true)[1]))
                .thenWaitUntilServer(level -> rotation(ctx, level, ROTATION).drives(), SCREEN_WAIT,
                        "DRIVE to reach the interface", level -> "it still reads")
                .then(SETTLE, () -> ctx.click(rotationWindow(ctx).knobSide(true)[0],
                        rotationWindow(ctx).knobSide(true)[1]))
                .thenWaitUntilServer(level -> rotation(ctx, level, ROTATION).targetSpeed() > 0, SCREEN_WAIT,
                        "the knob to speed it up", level -> "its speed is "
                                + rotation(ctx, level, ROTATION).targetSpeed())
                .then(SETTLE, () -> ctx.click(rotationWindow(ctx).getGuiLeft() + RotationalInterfaceLayout.PLATE_X
                        + RotationalInterfaceLayout.PLATE_MOST / 2, rotationWindow(ctx).getGuiTop()
                        + RotationalInterfaceLayout.PLATE_Y + RotationalInterfaceLayout.PLATE_H / 2))
                .then(SETTLE, () -> ctx.type(LIFT))
                .thenScreenshot(4, "rotational-interface-window")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenWaitUntilServer(level -> LIFT.equals(rotation(ctx, level, ROTATION).peripheral().name()),
                        SCREEN_WAIT, "the name typed on its plate, taken as the window closes",
                        level -> "it is called '" + rotation(ctx, level, ROTATION).peripheral().name() + "'")
                .thenTeleport(SETTLE, STAND, Direction.SOUTH)
                .thenScreenshot(20, "rotational-interface-turning");
    }

    @ClientTest(timeoutTicks = 1600)
    public static void rotationalScanner_windowShowsTheNetworkItReads(final ClientTestContext ctx) {
        if (!CreateComputers.on()) {
            return;
        }
        atTheRow(ctx)
                .thenServer(0, level -> rotation(ctx, level, ROTATION).drive(64, 2048, ""))
                .thenWaitUntilServer(level -> scanner(ctx, level).scan().members().size() >= 3, LINK_WAIT,
                        "the scanner to read the interface, the shaft and itself",
                        level -> "it reads " + scanner(ctx, level).scan().members().size() + " blocks")
                .thenTeleport(SETTLE, AT_THE_SHAFT, Direction.SOUTH)
                .thenRightClick(SETTLE, SCANNER)
                .thenAwaitScreen(RotationalScannerScreen.class, SCREEN_WAIT)
                .thenScreenshot(20, "rotational-scanner-window")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    @ClientTest(timeoutTicks = 1200)
    public static void stationMonitor_takesItsNameInItsWindowsTitle(final ClientTestContext ctx) {
        if (!CreateComputers.on()) {
            return;
        }
        atTheRow(ctx)
                .thenTeleport(SETTLE, AT_THE_MONITOR, Direction.SOUTH)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(StationMonitorScreen.class, SCREEN_WAIT)
                .then(SETTLE, () -> ctx.click(monitorWindow(ctx).getGuiLeft() + StationMonitorLayout.TITLE_X + 20,
                        monitorWindow(ctx).getGuiTop() + StationMonitorLayout.TITLE_Y + 4))
                .then(SETTLE, () -> ctx.type(YARD))
                .thenScreenshot(4, "station-monitor-window")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenWaitUntilServer(level -> YARD.equals(monitor(ctx, level).name()), SCREEN_WAIT,
                        "the name typed in its title, taken as the window closes",
                        level -> "it is called '" + monitor(ctx, level).name() + "'");
    }

    @ClientTest(timeoutTicks = 1200)
    public static void logisticsUplink_windowShowsEachTab(final ClientTestContext ctx) {
        if (!CreateComputers.on()) {
            return;
        }
        final String[] tabs = {"configure", "create-stock", "activity", "software"};
        ClientTestContext steps = atTheRow(ctx)
                .thenTeleport(SETTLE, AT_THE_MONITOR, Direction.SOUTH)
                .thenRightClick(SETTLE, UPLINK)
                .thenAwaitScreen(LogisticsUplinkScreen.class, SCREEN_WAIT);
        for (int i = 0; i < tabs.length; i++) {
            final int tab = i;
            steps = steps
                    .then(SETTLE, () -> ctx.click(uplinkWindow(ctx).getGuiLeft() + LogisticsUplinkLayout.tabX(tab)
                            + LogisticsUplinkLayout.TAB_W[tab] / 2, uplinkWindow(ctx).getGuiTop()
                            + LogisticsUplinkLayout.TAB_Y + LogisticsUplinkLayout.TAB_H / 2))
                    .thenWaitUntil(() -> uplinkWindow(ctx).tab() == tab, SCREEN_WAIT, "the " + tabs[tab] + " tab")
                    .thenScreenshot(4, "logistics-uplink-" + tabs[tab]);
        }
        steps.then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* Two portable interfaces face to face push their connectors out to meet in the gap, lit as the day around them. */
    @ClientTest(timeoutTicks = 600)
    public static void portableInterfaces_standFaceToFace(final ClientTestContext ctx) {
        if (!CreateComputers.on()) {
            return;
        }
        final int[] seen = new int[1];
        ctx.afterTest(() -> ctx.mc().options.hideGui = false);
        cabled(atTheRow(ctx))
                .thenTeleport(SETTLE, AT_THE_PORTABLES, Direction.SOUTH)
                .then(DOCKING, () -> ctx.mc().options.hideGui = true)
                .then(0, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(PORTABLE_WEST.east()))))
                .then(3, () -> seen[0] = brightness(ctx.pixel(ctx.mc().getWindow().getGuiScaledWidth() / 2,
                        ctx.mc().getWindow().getGuiScaledHeight() / 2)))
                .thenAssert(0, () -> seen[0] >= LIT, "the connectors meeting in the gap are lit as the day around"
                        + " them: brightness " + seen[0])
                .thenScreenshot(20, "portable-interfaces");
    }

    /*
     * Every face of a docked connector is handed to the game wound the way its normal points, out of the part, which
     * is the side a solid face is drawn from. Wound the other way, the connector was drawn inside out, its near sides
     * gone and its far ones showing through, and still as bright as the day around it.
     */
    @ClientTest(timeoutTicks = 600)
    public static void portableInterfaces_drawEveryFaceOfTheirConnectorsOutwards(final ClientTestContext ctx) {
        if (!CreateComputers.on()) {
            return;
        }
        cabled(atTheRow(ctx))
                .thenTeleport(SETTLE, AT_THE_PORTABLES, Direction.SOUTH)
                .thenWaitUntil(() -> portable(ctx) != null && portable(ctx).docked(), LINK_WAIT,
                        "the two portable interfaces to dock")
                .then(SETTLE, () -> {
                    final FaceWinding winding = new FaceWinding();
                    new PortableComputationalInterfaceRenderer(null).render(portable(ctx), 0, new PoseStack(),
                            type -> winding, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                    ctx.assertTrue(winding.faces > 0 && winding.inward == 0,
                            "every face of the docked connector looks out of it: " + winding.inward + " of "
                                    + winding.faces + " look in");
                });
    }

    /*
     * An Ethernet cable at the back of each portable interface: two dock only over a cable of the same kind, and
     * without one they stand with their connectors in.
     */
    private static ClientTestContext cabled(final ClientTestContext ctx) {
        return ctx.thenBuild(0, world -> {
            world.setBlock(PORTABLE_WEST.west(), ComputingModule.ETHERNET_CABLE);
            world.setBlock(PORTABLE_EAST.east(), ComputingModule.ETHERNET_CABLE);
        });
    }

    /* The west portable interface as the client holds it, which is what is drawn; null until it has arrived. */
    private static PortableComputationalInterfaceBlockEntity portable(final ClientTestContext ctx) {
        return ctx.mc().level.getBlockEntity(ctx.abs(PORTABLE_WEST))
                instanceof PortableComputationalInterfaceBlockEntity face ? face : null;
    }

    /*
     * The row: the Rotational Interface against its computer, its shaft going east into a shaft and the Rotational
     * Scanner looking back at it, the scanner's computer at its port; then the monitor, the uplink and the portable
     * interfaces. The player stands before it once the interface and the scanner are linked.
     */
    private static ClientTestContext atTheRow(final ClientTestContext ctx) {
        return ctx.thenBuild(0, world -> {
                    world.placeRunningPersonalComputer(PC);
                    world.setBlock(ROTATION, facing(IntegrationBlocks.ROTATIONAL_INTERFACE.get(), Direction.EAST));
                    world.setBlock(SHAFT, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:shaft"))
                            .defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
                    world.setBlock(SCANNER, facing(IntegrationBlocks.ROTATIONAL_SCANNER.get(), Direction.WEST));
                    world.placeRunningPersonalComputer(SCANNER_PC);
                    world.setBlock(MONITOR, IntegrationBlocks.STATION_MONITOR.get().defaultBlockState());
                    world.placeRunningPersonalComputer(MONITOR_PC);
                    world.setBlock(UPLINK, facing(IntegrationBlocks.LOGISTICS_UPLINK.get(), Direction.NORTH));
                    world.setBlock(PORTABLE_WEST, facing(IntegrationBlocks.PCI.get(), Direction.EAST));
                    world.setBlock(PORTABLE_EAST, facing(IntegrationBlocks.PCI.get(), Direction.WEST));
                })
                .thenTeleport(SETTLE, STAND, Direction.SOUTH)
                .thenWaitUntilServer(level -> rotation(ctx, level, ROTATION).peripheral().live()
                                && scanner(ctx, level).peripheral().live(), LINK_WAIT,
                        "the interface and the scanner to link to their computers",
                        level -> "interface linked " + rotation(ctx, level, ROTATION).peripheral().live()
                                + ", scanner linked " + scanner(ctx, level).peripheral().live());
    }

    private static BlockState facing(final Block block, final Direction way) {
        return block.defaultBlockState().setValue(BlockStateProperties.FACING, way);
    }

    private static RotationalInterfaceScreen rotationWindow(final ClientTestContext ctx) {
        return ctx.screen(RotationalInterfaceScreen.class);
    }

    private static StationMonitorScreen monitorWindow(final ClientTestContext ctx) {
        return ctx.screen(StationMonitorScreen.class);
    }

    private static LogisticsUplinkScreen uplinkWindow(final ClientTestContext ctx) {
        return ctx.screen(LogisticsUplinkScreen.class);
    }

    /* The Rotational Interface at {@code relative}, as the server holds it, asked on the server's thread. */
    private static RotationalInterface rotation(final ClientTestContext ctx, final ServerLevel level,
                                                final BlockPos relative) {
        final RotationalInterface found = RotationalInterface.of(level.getBlockEntity(ctx.abs(relative)));
        if (found == null) {
            throw new ClientTestFailure("no Rotational Interface at " + relative);
        }
        return found;
    }

    private static RotationalScanner scanner(final ClientTestContext ctx, final ServerLevel level) {
        final RotationalScanner found = RotationalScanner.of(level.getBlockEntity(ctx.abs(SCANNER)));
        if (found == null) {
            throw new ClientTestFailure("no Rotational Scanner at " + SCANNER);
        }
        return found;
    }

    private static StationMonitorBlockEntity monitor(final ClientTestContext ctx, final ServerLevel level) {
        if (!(level.getBlockEntity(ctx.abs(MONITOR)) instanceof StationMonitorBlockEntity found)) {
            throw new ClientTestFailure("no Station Monitor at " + MONITOR);
        }
        return found;
    }

    /* The sum of an ARGB colour's red, green and blue. */
    private static int brightness(final int argb) {
        return (argb >> 16 & 0xFF) + (argb >> 8 & 0xFF) + (argb & 0xFF);
    }

    /*
     * Takes the faces a renderer hands the game, four corners and a normal each, and counts those wound against their
     * normal: the game draws a solid face from the side its corners go round counter-clockwise.
     */
    private static final class FaceWinding implements VertexConsumer {

        private final List<float[]> corners = new ArrayList<>(4);
        private int faces;
        private int inward;

        @Override
        public VertexConsumer addVertex(final float x, final float y, final float z) {
            corners.add(new float[] {x, y, z});
            return this;
        }

        @Override
        public VertexConsumer setColor(final int red, final int green, final int blue, final int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(final float u, final float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(final int u, final int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(final int u, final int v) {
            return this;
        }

        /* The last thing given of a corner: once a face's fourth has its normal, the face is whole. */
        @Override
        public VertexConsumer setNormal(final float x, final float y, final float z) {
            if (corners.size() < 4) {
                return this;
            }
            final float[] a = corners.get(0);
            final float[] b = corners.get(1);
            final float[] c = corners.get(2);
            final float abx = b[0] - a[0];
            final float aby = b[1] - a[1];
            final float abz = b[2] - a[2];
            final float bcx = c[0] - b[0];
            final float bcy = c[1] - b[1];
            final float bcz = c[2] - b[2];
            final float wound = (aby * bcz - abz * bcy) * x + (abz * bcx - abx * bcz) * y
                    + (abx * bcy - aby * bcx) * z;
            faces++;
            if (wound < 0) {
                inward++;
            }
            corners.clear();
            return this;
        }
    }
}
