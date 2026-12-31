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
import dev.jstech.computers.benchmark.BenchJob;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.CommandPromptScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.NerdbenchApp;
import dev.jstech.computers.client.os.ThreeDMarcApp;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The three benchmarks as a player uses them: Nerdbench measuring an overclock, sending it and testing whether it
 * holds, 3DMarc's games on Frames XP, and Morton SysInfo on MC-DOS's whole glass.
 */
public final class BenchmarkClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    private static final int RUN_WAIT = 900;
    private static final int HOUR_WAIT = 1_400;
    private static final String NERDBENCH = "jsc:nerdbench";
    private static final String THREEDMARC = "jsc:threedmarc";
    private static final String MORTON = "jsc:morton_sysinfo";
    private static final BlockPos COMPUTER = new BlockPos(3, 2, 4);
    private static final BlockPos MONITOR = new BlockPos(4, 2, 4);
    private static final BlockPos PLAYER = new BlockPos(6, 2, 4);

    private BenchmarkClientTests() {
    }

    @ClientTest(timeoutTicks = 5000)
    public static void nerdbench_measuresSendsAndStresses(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, id("frames_11"));
                    pc.console().install(NERDBENCH);
                    pc.overclock(new Overclock(12, 50));
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(NERDBENCH))
                .thenWaitUntil(() -> nerd(ctx) != null && nerd(ctx).said() != null, SCREEN_WAIT, "Nerdbench to open")
                .then(SETTLE, () -> {
                    ctx.mc().getToasts().clear();
                    ctx.screen(DesktopScreen.class).windowFor(NERDBENCH).toggleMaximize();
                })
                .then(4, () -> ctx.clickDesktop(nerd(ctx).at("run.first")))
                .thenWaitUntil(() -> nerd(ctx).said().job().step() > 4, SCREEN_WAIT, "the first tests",
                        () -> "at " + nerd(ctx).said().job())
                .thenScreenshot(4, "nerd-running")
                .thenWaitUntil(() -> nerd(ctx).said().runs().size() == 1 && nerd(ctx).openPage().equals("results"),
                        RUN_WAIT, "the run to end and be shown", () -> "at " + nerd(ctx).said().job())
                .then(4, () -> ctx.clickDesktop(nerd(ctx).at("list.send")))
                .thenWaitUntil(() -> !nerd(ctx).said().board().isEmpty(), SCREEN_WAIT, "it to be on the list")
                .then(4, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(4, "nerd-results")
                .then(4, () -> ctx.clickDesktop(nerd(ctx).at("page.stress")))
                .then(4, () -> ctx.clickDesktop(nerd(ctx).at("stress.30")))
                .thenWaitUntil(() -> nerd(ctx).said().job().at(BenchJob.STRESS) && nerd(ctx).said().job().step() > 14,
                        RUN_WAIT, "half of it", () -> "at " + nerd(ctx).said().job())
                .thenScreenshot(4, "nerd-stress")
                .then(4, () -> ctx.clickDesktop(nerd(ctx).at("stress.stop")))
                .thenWaitUntil(() -> nerd(ctx).said().job().what().isEmpty(), SCREEN_WAIT, "it to stop")
                .thenScreenshot(4, "nerd-stopped")
                .then(4, () -> ctx.clickDesktop(nerd(ctx).at("page.mine")))
                .thenScreenshot(4, "nerd-mine")
                .then(4, () -> ctx.clickDesktop(nerd(ctx).at("page.list")))
                .thenScreenshot(4, "nerd-list")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    @ClientTest(timeoutTicks = 5000)
    public static void threeDMarc_playsItsGamesAndScores(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    EraNetwork.runningComputer(world, EraKit.LEGACY, COMPUTER).console().install(THREEDMARC);
                    world.placeMonitor(MONITOR, Direction.EAST, ComputingModule.LEGACY_MONITOR.get());
                })
                .thenTeleport(SETTLE, PLAYER, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(THREEDMARC))
                .thenWaitUntil(() -> marc(ctx) != null && marc(ctx).said() != null, SCREEN_WAIT, "3DMarc to open")
                .then(SETTLE, () -> {
                    ctx.mc().getToasts().clear();
                    ctx.screen(DesktopScreen.class).windowFor(THREEDMARC).toggleMaximize();
                })
                .then(4, () -> ctx.clickDesktop(marc(ctx).at("benchmark")))
                .thenWaitUntil(() -> marc(ctx).said().job().step() == 1, RUN_WAIT, "the second game",
                        () -> "at " + marc(ctx).said().job())
                .thenScreenshot(20, "marc-drawing")
                .thenWaitUntil(() -> marc(ctx).said().marcs().size() == 1, RUN_WAIT, "the score",
                        () -> "at " + marc(ctx).said().job())
                .then(4, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(4, "marc-score")
                .then(4, () -> ctx.clickDesktop(marc(ctx).at("game.0")))
                .thenScreenshot(4, "marc-mine")
                .then(4, () -> ctx.clickDesktop(marc(ctx).at("game.2")))
                .thenScreenshot(4, "marc-village")
                .then(4, () -> ctx.clickDesktop(marc(ctx).at("game.3")))
                .thenScreenshot(4, "marc-sea")
                .then(4, () -> ctx.clickDesktop(marc(ctx).at("results")))
                .thenScreenshot(4, "marc-results")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    @ClientTest(timeoutTicks = 5000)
    public static void morton_takesTheGlassOfMcDos(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.setBlock(COMPUTER, ComputingModule.VINTAGE_PERSONAL_COMPUTER.get());
                    world.faceRearTowardCable(COMPUTER);
                    final PersonalComputerBlockEntity pc = world.blockEntity(COMPUTER,
                            PersonalComputerBlockEntity.class);
                    vintage(pc);
                    pc.installOs(id("mc_dos"));
                    pc.console().install(MORTON);
                    pc.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST, ComputingModule.VINTAGE_MONITOR.get());
                })
                .thenTeleport(SETTLE, PLAYER, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(CommandPromptScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.type("si"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> glass(ctx).contains("Morton SysInfo 4.0") && glass(ctx).contains("MC-DOS")
                        && glass(ctx).contains("It was never measured"), SCREEN_WAIT, "what the machine is",
                        () -> glass(ctx))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_F3))
                .thenWaitUntil(() -> glass(ctx).contains("Index of the last 100 runs"), HOUR_WAIT, "an hour of runs",
                        () -> glass(ctx))
                .then(4, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(4, "morton-hour")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_F1))
                .thenWaitUntil(() -> glass(ctx).contains("How it is read"), SCREEN_WAIT, "its help")
                .thenScreenshot(4, "morton-help")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenWaitUntil(() -> prompt(ctx) != null && !prompt(ctx).editing(), SCREEN_WAIT,
                        "Esc to give the prompt back");
    }

    /* A 486DX, whose coprocessor is in it, with four megabytes and a VGA. */
    private static void vintage(final PersonalComputerBlockEntity pc) {
        final ItemStackHandler hardware = pc.getHardware();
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

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    private static void leave(final ClientTestContext ctx) {
        for (int i = 0; i < 4 && ctx.mc().screen != null; i++) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
    }

    @Nullable
    private static NerdbenchApp nerd(final ClientTestContext ctx) {
        return window(ctx, NERDBENCH) instanceof DesktopWindow window && window.app() instanceof NerdbenchApp app ? app
                : null;
    }

    @Nullable
    private static ThreeDMarcApp marc(final ClientTestContext ctx) {
        return window(ctx, THREEDMARC) instanceof DesktopWindow window && window.app() instanceof ThreeDMarcApp app
                ? app : null;
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx, final String program) {
        return ctx.mc().screen instanceof DesktopScreen desktop ? desktop.windowFor(program) : null;
    }

    @Nullable
    private static CommandPromptScreen<?> prompt(final ClientTestContext ctx) {
        return ctx.mc().screen instanceof CommandPromptScreen<?> prompt ? prompt : null;
    }

    private static String glass(final ClientTestContext ctx) {
        final CommandPromptScreen<?> screen = prompt(ctx);
        final TextScreen drawn = screen == null ? null : screen.editorScreen();
        return drawn == null ? "" : drawn.text();
    }
}
