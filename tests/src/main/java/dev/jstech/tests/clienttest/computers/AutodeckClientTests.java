/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaBoards;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.autodeck.AutodeckFace;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.CommandPromptScreen;
import dev.jstech.computers.client.os.AutodeckApp;
import dev.jstech.computers.client.os.AutodeckKeys;
import dev.jstech.computers.client.os.AutodeckSession;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.jstechseries.projector.StructureProjector;
import dev.jstech.core.jstechseries.projector.StructureProjectorBlockEntity;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * AutodeckCAD as a player uses it: on Frames 10 a floor of oak planks drawn at the command line, priced against the
 * network's stock, what is short requested and crafted, and the drawing sent to the Structure Projector beside the
 * computer; the Exa's and Frames XP's faces drawing the same; and on MC-DOS the whole terminal taken by {@code adk}.
 */
public final class AutodeckClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 120;
    private static final int WORK_WAIT = 800;
    private static final int BOOT_WAIT = 1_200;
    /* How far down the player looks at the projector beside the computer, in degrees. */
    private static final float LOOK_AT_PROJECTOR = 35.0F;
    /* Where the crafting network's Mainframe stands. */
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PROJECTOR = new BlockPos(5, 2, 3);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final String PROGRAM = Programs.AUTODECK.toString();
    private static final String PLANKS = "minecraft:oak_planks";
    /* A floor of four by four. */
    private static final int FLOOR = 16;
    private static final ResourceLocation MC_DOS = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mc_dos");

    private AutodeckClientTests() {
    }

    /** A floor drawn and priced, what is short crafted, and the drawing sent to the projector beside the computer. */
    @ClientTest(timeoutTicks = 3600)
    public static void standard_drawsPricesRequestsAndSends(final ClientTestContext ctx) {
        open(ctx, "frames_10")
                .then(0, () -> expect(ctx, app(ctx).face() == AutodeckFace.STANDARD,
                        "Frames 10 wears the Standard face; got " + app(ctx).face()))
                .then(SETTLE, () -> {
                    app(ctx).submit("USE oak planks");
                    app(ctx).submit("FILL 0,0,0 3,0,3");
                })
                .thenWaitUntil(() -> session(ctx).drawing().count() == FLOOR, SCREEN_WAIT,
                        "the floor to be drawn", () -> "it holds " + session(ctx).drawing().count())
                .then(SETTLE, () -> session(ctx).askStock())
                .thenWaitUntil(() -> session(ctx).stock().containsKey(PLANKS), SCREEN_WAIT,
                        "the network's stock of the planks", () -> "said " + session(ctx).said())
                .then(0, () -> expect(ctx, session(ctx).shortOf().getOrDefault(PLANKS, 0L) == FLOOR,
                        "none in stock, all sixteen short; short " + session(ctx).shortOf()))
                .then(0, () -> expect(ctx, !session(ctx).network().isEmpty(), "the ribbon names the network"))
                .then(0, () -> quiet(ctx))
                .thenScreenshot(SETTLE, "autodeck-standard")
                .then(SETTLE, () -> app(ctx).submit("REQUEST"))
                .thenWaitUntilServer(level -> planks(ctx, level) >= FLOOR, WORK_WAIT,
                        "the network to craft the planks", level -> "it holds " + planks(ctx, level))
                .then(SETTLE, () -> session(ctx).askStock())
                .thenWaitUntil(() -> session(ctx).shortOf().isEmpty(), SCREEN_WAIT, "nothing to be short",
                        () -> "short " + session(ctx).shortOf())
                .then(SETTLE, () -> app(ctx).openSend())
                .thenWaitUntil(() -> session(ctx).projectors().size() == 1, SCREEN_WAIT,
                        "the projector beside the computer to be listed", () -> "said " + session(ctx).said())
                .then(0, () -> quiet(ctx))
                .thenScreenshot(SETTLE, "autodeck-send")
                .then(SETTLE, () -> app(ctx).send())
                .thenWaitUntilServer(level -> projector(ctx, level).sentDrawing().isPresent(), SCREEN_WAIT,
                        "the projector to show the drawing", level -> "it holds nothing")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT)
                // The projector seen from its side, where the computer's peripheral port is.
                .thenTeleport(SETTLE, PROJECTOR.east(2), Direction.WEST)
                .then(SETTLE, () -> {
                    ctx.mc().player.setXRot(LOOK_AT_PROJECTOR);
                    ctx.mc().gui.getChat().clearMessages(false);
                    quiet(ctx);
                })
                .thenScreenshot(SETTLE * 5, "projector-ports");
    }

    /** Frames 12 wears the Exa's face, where a sentence the command line does not know goes to Assist. */
    @ClientTest(timeoutTicks = 2400)
    public static void exa_drawsAndHandsASentenceToAssist(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final PersonalComputerBlockEntity pc = exaComputer(world);
                    if (!pc.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_12"))) {
                        throw new IllegalStateException("could not install Frames 12 on the Exa computer");
                    }
                    pc.console().install(PROGRAM);
                    pc.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(PROGRAM))
                .thenWaitUntil(() -> app(ctx) != null, SCREEN_WAIT, "AutodeckCAD to open")
                .then(0, () -> expect(ctx, app(ctx).face() == AutodeckFace.EXA,
                        "Frames 12 wears the Exa face; got " + app(ctx).face()))
                .then(SETTLE, () -> {
                    app(ctx).submit("USE stone bricks");
                    app(ctx).submit("WALL 0,0 6,0 3");
                })
                .thenWaitUntil(() -> session(ctx).drawing().count() > 0, SCREEN_WAIT, "the wall to be drawn")
                .then(SETTLE, () -> app(ctx).submit("a gatehouse, nine by seven, battlements"))
                .thenWaitUntil(() -> !session(ctx).status().english().isEmpty(), SCREEN_WAIT,
                        "Assist to answer the sentence")
                .then(0, () -> quiet(ctx))
                .thenScreenshot(SETTLE, "autodeck-exa")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** Frames XP wears 2002's face, with its menus, and draws the same. */
    @ClientTest(timeoutTicks = 2400)
    public static void legacy_drawsUnderItsMenus(final ClientTestContext ctx) {
        open(ctx, "frames_xp")
                .then(0, () -> expect(ctx, app(ctx).face() == AutodeckFace.LEGACY,
                        "Frames XP wears the Legacy face; got " + app(ctx).face()))
                .then(SETTLE, () -> {
                    app(ctx).submit("USE stone bricks");
                    app(ctx).submit("FILL 0,0,0 4,2,4 hollow");
                })
                .thenWaitUntil(() -> session(ctx).drawing().count() > 0, SCREEN_WAIT, "the box to be drawn")
                .then(0, () -> quiet(ctx))
                .thenScreenshot(SETTLE, "autodeck-legacy")
                .then(SETTLE, () -> app(ctx).submit("EXPORT"))
                .thenWaitUntil(() -> app(ctx).exporting(), SCREEN_WAIT, "the Export menu to open")
                .then(0, () -> quiet(ctx))
                .thenScreenshot(SETTLE, "autodeck-legacy-export")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** On MC-DOS {@code adk} takes the whole terminal, and a FILL typed at its command line draws. */
    @ClientTest(timeoutTicks = 3200)
    public static void mcDos_adkTakesTheTerminalAndDraws(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.setBlock(COMPUTER, ComputingModule.VINTAGE_PERSONAL_COMPUTER.get());
                    final PersonalComputerBlockEntity pc = world.blockEntity(COMPUTER,
                            PersonalComputerBlockEntity.class);
                    buildVintage(pc);
                    pc.installOs(MC_DOS);
                    pc.console().install(PROGRAM);
                    pc.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST, ComputingModule.VINTAGE_MONITOR.get());
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(CommandPromptScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.type("adk gate.adk"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> AutodeckKeys.openSession().isPresent(), SCREEN_WAIT,
                        "adk to take the terminal")
                .then(SETTLE, () -> {
                    ctx.type("USE stone bricks");
                    ctx.key(GLFW.GLFW_KEY_ENTER);
                    ctx.type("FILL 0,0,0 3,2,3 hollow");
                    ctx.key(GLFW.GLFW_KEY_ENTER);
                })
                .thenWaitUntil(() -> AutodeckKeys.openSession().map(open -> open.drawing().count() > 0)
                        .orElse(false), SCREEN_WAIT, "the FILL to draw", () -> "said " + AutodeckKeys.openSession()
                        .map(AutodeckSession::said).orElse(null))
                .then(SETTLE, () -> {
                    ctx.key(GLFW.GLFW_KEY_LEFT);
                    ctx.key(GLFW.GLFW_KEY_UP);
                    quiet(ctx);
                })
                .thenScreenshot(SETTLE, "autodeck-dos");
    }

    /* A Crafting Computer of the crafting network on that Frames, AutodeckCAD on it, a projector beside it. */
    private static ClientTestContext open(final ClientTestContext ctx, final String frames) {
        return ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), ResourceLocation.fromNamespaceAndPath(
                            JsComputers.MODID, frames), Programs.AUTODECK);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    net.cc().loadPattern(CraftFiles.oakPlanks());
                    net.seed(Items.OAK_LOG, 8);
                    world.placeMonitor(MONITOR, Direction.EAST);
                    world.setBlock(PROJECTOR, StructureProjector.BLOCK.get());
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(PROGRAM))
                .thenWaitUntil(() -> app(ctx) != null, SCREEN_WAIT, "AutodeckCAD to open");
    }

    /* The toasts of what was just earned go first, so the window is seen alone. */
    private static void quiet(final ClientTestContext ctx) {
        ctx.mc().getToasts().clear();
    }

    /* An assertion read when its step runs, so its words may say what the window shows then. */
    private static void expect(final ClientTestContext ctx, final boolean condition, final String message) {
        ctx.assertTrue(condition, message);
    }

    private static void leave(final ClientTestContext ctx) {
        ctx.key(GLFW.GLFW_KEY_ESCAPE);
        if (ctx.mc().screen != null) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
        if (ctx.mc().screen != null) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
    }

    /* The network's oak planks, counted through its Mainframe. */
    private static long planks(final ClientTestContext ctx, final ServerLevel level) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.at(level, ctx.origin()).blockEntity(MAINFRAME,
                MainframeBlockEntity.class);
        return mainframe.networkUuid() == null ? 0L
                : NetworkStorage.of(level, mainframe.networkUuid()).count(Items.OAK_PLANKS);
    }

    private static StructureProjectorBlockEntity projector(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(PROJECTOR, StructureProjectorBlockEntity.class);
    }

    private static AutodeckSession session(final ClientTestContext ctx) {
        return app(ctx).session();
    }

    @Nullable
    private static AutodeckApp app(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(PROGRAM);
        return window != null && window.app() instanceof AutodeckApp app ? app : null;
    }

    /* An Exa Personal Computer built from the parts its board takes, switched off, with no system yet. */
    private static PersonalComputerBlockEntity exaComputer(final TestWorldBuilder world) {
        world.setBlock(COMPUTER, ComputingModule.EXA_PERSONAL_COMPUTER.get());
        final PersonalComputerBlockEntity computer = world.blockEntity(COMPUTER, PersonalComputerBlockEntity.class);
        final ItemStackHandler hardware = computer.getHardware();
        final Item board = ExaBoards.MOTHERBOARD_ATX_EXA_1954.get();
        hardware.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT, new ItemStack(board));
        hardware.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT, new ItemStack(EraParts.cpuFor(board)));
        // The Exa has no stock cooler of its own: its desks carry the Advanced's on.
        hardware.setStackInSlot(computer.hardwareLayout().coolerStart(),
                new ItemStack(EraParts.coolerFor(HardwareEra.ADVANCED)));
        hardware.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START, new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT, new ItemStack(EraParts.psuFor(HardwareEra.EXA)));
        hardware.setStackInSlot(PersonalComputerBlockEntity.GPU_SLOTS_START,
                new ItemStack(EraParts.cardFor(board, GpuSpec.class)));
        hardware.setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(EraParts.diskFor(HardwareEra.EXA)));
        return computer;
    }

    /** A Vintage machine's parts: its board, a CPU, memory, a supply, a VGA card for its monitor and a disk. */
    private static void buildVintage(final PersonalComputerBlockEntity computer) {
        final ItemStackHandler hardware = computer.getHardware();
        hardware.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_BABYAT_VINTAGE.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_486SX.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_SIMM_4.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT, new ItemStack(HardwareItems.PSU_300.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.GPU_SLOTS_START,
                new ItemStack(HardwareItems.GPU_VGA_256.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
    }
}
