/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.block.NetworkGatewayBlock;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.chain.ChainBenches;
import dev.jstech.computers.client.DosTerminalScreen;
import dev.jstech.computers.client.LinuxTtyScreen;
import dev.jstech.computers.client.NetworkGatewayScreen;
import dev.jstech.computers.client.OsInstallScreen;
import dev.jstech.computers.client.PlayerTextScreen;
import dev.jstech.computers.client.RescueScreen;
import dev.jstech.computers.client.SeismicMapScreen;
import dev.jstech.computers.client.SunRayWaitingScreen;
import dev.jstech.computers.client.WanGatewayScreen;
import dev.jstech.computers.client.WorkbenchScreen;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.operation.payload.desktop.SunRayWaitingPayload;
import dev.jstech.computers.operation.payload.firmware.RescuePayloads;
import dev.jstech.computers.seismic.SeismicMapData;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TerminalHand;
import dev.jstech.testkit.client.ClientTestHelper;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The machine screens no other test opens, each opened the way a player opens it and drawn: an electronics workbench,
 * a Network Gateway and a WAN Gateway Computer, MC-DOS's and a Linux's text screens at a monitor, a machine's rescue
 * tools and its install, a player's own system's screen, a Sun Ray waiting for its server, and a Seismic Map read in
 * the hand.
 */
public final class MachineScreensClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos MACHINE = new BlockPos(4, 2, 3);
    private static final BlockPos PLAYER = new BlockPos(4, 2, 6);
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = COMPUTER.east();
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    /* A system a player wrote, with a shell of its own: it says it came up and draws its screen itself. */
    private static final String LANTERN = """
            using System.OS.*;
            namespace Lantern;

            class LanternOs : ISystem {
                public string Name => "Lantern OS";
                public string Version => "2.1";
                public string Author => "Alex";
                public Era Era => Era.Standard;
                public Isa Isa => Isa.X86_64;
                public int MemoryMb => 48;
                public Kernel Kernel => Kernel.Own().Shell("own").Drivers("text");

                public void OnBoot() {
                    Boot.Line("Lighting the lantern...");
                    Boot.Progress(100);
                    Boot.Done();
                    Screen.Colours("yellow", "black");
                    Screen.WriteLine("Lantern OS 2.1");
                    Screen.Colours("white", "black");
                    Screen.WriteLine("The lantern is lit.");
                }
                public void OnTick() { }
                public void OnInput(InputEvent e) { }
                public void OnShutdown() { }
            }
            """;
    private static final ResourceLocation LANTERN_ID = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "player/alex/lantern-os/2.1");

    private MachineScreensClientTests() {
    }

    /* A Standard electronics workbench opens its window. */
    @ClientTest(timeoutTicks = 600)
    public static void workbench_opensItsWindow(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> world.setBlock(MACHINE, ChainBenches.STANDARD.get()));
        opened(ctx, WorkbenchScreen.class, "workbench");
    }

    /*
     * A Network Gateway opens its window, its buffer and the player's inventory, linked to no machine yet: clicked on
     * its front, as a player who has just placed one does.
     */
    @ClientTest(timeoutTicks = 600)
    public static void networkGateway_opensItsWindow(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> world.setBlock(MACHINE, ComputingModule.NETWORK_GATEWAY.get().defaultBlockState()
                        .setValue(NetworkGatewayBlock.FACING, Direction.SOUTH)))
                .thenTeleport(SETTLE, PLAYER, Direction.NORTH)
                .thenRightClickFront(SETTLE, MACHINE, ClientTestHelper.FRONT / 2.0, ClientTestHelper.FRONT / 2.0)
                .thenAwaitScreen(NetworkGatewayScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE * 2, "network-gateway")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* A WAN Gateway Computer, its whole cabinet placed, opens its window. */
    @ClientTest(timeoutTicks = 600)
    public static void wanGateway_opensItsWindow(final ClientTestContext ctx) {
        ctx.thenServer(0, level -> placed(ctx, level, ComputingModule.WAN_GATEWAY.get()));
        opened(ctx, WanGatewayScreen.class, "wan-gateway");
    }

    /* MC-DOS's monitor opens its text screen, at the prompt. */
    @ClientTest(timeoutTicks = 2400)
    public static void mcDos_opensItsTextScreen(final ClientTestContext ctx) {
        atMonitor(ctx, "mc_dos")
                .thenAwaitScreen(DosTerminalScreen.class, BOOT_WAIT)
                .thenScreenshot(SETTLE * 4, "dos-terminal")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* A Linux with no desktop opens its TTY at the monitor. */
    @ClientTest(timeoutTicks = 2400)
    public static void linuxWithNoDesktop_opensItsTty(final ClientTestContext ctx) {
        atMonitor(ctx, "debian")
                .thenAwaitScreen(LinuxTtyScreen.class, BOOT_WAIT)
                .thenScreenshot(SETTLE * 4, "linux-tty")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* A machine's rescue tools, then its install, each the session its monitor opens on. */
    @ClientTest(timeoutTicks = 2400)
    public static void rescueAndInstall_openTheirSessions(final ClientTestContext ctx) {
        atMonitor(ctx, "frames_10")
                .thenWaitUntilServer(level -> pc(ctx, level).isRunning(), BOOT_WAIT, "the computer to come up",
                        level -> "running " + pc(ctx, level).isRunning())
                .thenServer(SETTLE, level -> session(ctx, level, MonitorSessionMenu.Phase.RESCUE))
                .thenAwaitScreen(RescueScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE * 2, "rescue")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenServer(SETTLE, level -> session(ctx, level, MonitorSessionMenu.Phase.INSTALL_PROGRESS))
                .thenAwaitScreen(OsInstallScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE * 2, "os-install")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /*
     * A system a player wrote, with a shell of its own, built on the computer and installed on it: its monitor opens
     * the system's own screen, as it stands.
     */
    @ClientTest(timeoutTicks = 3600)
    public static void playerSystem_opensItsOwnScreen(final ClientTestContext ctx) {
        atMonitor(ctx, "frames_10")
                .thenWaitUntilServer(level -> pc(ctx, level).isRunning(), BOOT_WAIT, "the computer to come up",
                        level -> "running " + pc(ctx, level).isRunning())
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenServer(SETTLE, level -> {
                    final PersonalComputerBlockEntity pc = pc(ctx, level);
                    for (final String id : new String[] {"sgsc", "sigma"}) {
                        pc.console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, id).toString());
                    }
                    DiskFilesystem.write(pc.systemDisk(), "lantern/LanternOs.sgs", FileType.SGS, LANTERN,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final TerminalHand hand = new TerminalHand(pc, level);
                    hand.type("cd \\");
                    final String built = hand.type("sigma build --os lantern");
                    ctx.assertTrue(PlayerSystems.withFiles(LANTERN_ID) != null, "the system builds; got " + built);
                    pc.setPowered(false);
                    pc.formatDisk(0);
                    ctx.assertTrue(pc.installOs(LANTERN_ID), "the player's system installs");
                    pc.setPowered(true);
                })
                .thenWaitUntilServer(level -> pc(ctx, level).isRunning() && pc(ctx, level).systemRun() != null
                                && pc(ctx, level).systemRun().done(), BOOT_WAIT, "the player's system to come up",
                        level -> "running " + pc(ctx, level).isRunning() + ", os " + pc(ctx, level).installedOsId())
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(PlayerTextScreen.class, SCREEN_WAIT)
                .then(SETTLE * 4, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "player-system-screen")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* A Sun Ray whose server is not up waits for it, saying which. */
    @ClientTest(timeoutTicks = 400)
    public static void sunRay_waitsForItsServer(final ClientTestContext ctx) {
        ctx.then(0, () -> SunRayWaitingScreen.open(new SunRayWaitingPayload("sunray-01", "srv-solarix")))
                .thenAwaitScreen(SunRayWaitingScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE * 2, "sun-ray-waiting")
                .then(0, () -> Minecraft.getInstance().setScreen(null))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* A Seismic Map read in the hand: its square of ores, the band it was cut through and its key. */
    @ClientTest(timeoutTicks = 400)
    public static void seismicMap_showsItsOres(final ClientTestContext ctx) {
        final SeismicMapData map = new SeismicMapData("mesa_east, y -58 to -50", 1184, -320, 4, -58, -50,
                List.of("minecraft:iron_ore", "minecraft:gold_ore"), "a..b.aa..b.a.aab");
        ctx.then(0, () -> Minecraft.getInstance().setScreen(new SeismicMapScreen(map)))
                .thenAwaitScreen(SeismicMapScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE * 2, "seismic-map")
                .then(0, () -> Minecraft.getInstance().setScreen(null))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* The block at MACHINE opened by a click, its window drawn and closed again. */
    private static void opened(final ClientTestContext ctx, final Class<? extends Screen> screen, final String label) {
        ctx.thenTeleport(SETTLE, PLAYER, Direction.NORTH)
                .thenRightClick(SETTLE, MACHINE)
                .thenAwaitScreen(screen, SCREEN_WAIT)
                .thenScreenshot(SETTLE * 2, label)
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* A big block placed whole at MACHINE, facing the player, as a player's hand places it. */
    private static void placed(final ClientTestContext ctx, final ServerLevel level, final Block block) {
        final BlockPos at = ctx.abs(MACHINE);
        final BlockState state = block.defaultBlockState().setValue(WanGatewayBlock.FACING, Direction.SOUTH);
        level.setBlock(at, state, Block.UPDATE_ALL);
        block.setPlacedBy(level, at, state, null, ItemStack.EMPTY);
    }

    /* A running computer of {@code system} at its monitor, the player at it and its monitor clicked. */
    private static ClientTestContext atMonitor(final ClientTestContext ctx, final String system) {
        return ctx.thenBuild(0, world -> {
                    world.placeRunningPersonalComputer(COMPUTER,
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, system));
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR);
    }

    /* Opens the {@code phase} session on the computer at its monitor, as its monitor does for the player. */
    private static void session(final ClientTestContext ctx, final ServerLevel level,
                                final MonitorSessionMenu.Phase phase) {
        final IHostAddress owner = IHostAddress.of(ctx.abs(COMPUTER));
        final PersonalComputerBlockEntity pc = pc(ctx, level);
        if (phase == MonitorSessionMenu.Phase.RESCUE) {
            PacketDistributor.sendToPlayer(ctx.serverPlayer(), RescuePayloads.stateOf(owner, pc));
        }
        MonitorBlock.openSession(ctx.serverPlayer(), level, IHostAddress.of(ctx.abs(MONITOR)), owner, pc, phase);
    }

    private static PersonalComputerBlockEntity pc(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(COMPUTER));
    }
}
