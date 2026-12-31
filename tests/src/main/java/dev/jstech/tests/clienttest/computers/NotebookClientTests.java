/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.block.NotebookDock;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.client.NotebookChargerScreen;
import dev.jstech.computers.client.NotebookDockScreen;
import dev.jstech.computers.client.NotebookScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.notebook.NotebookCatalogue;
import dev.jstech.computers.notebook.NotebookMachines;
import dev.jstech.computers.notebook.PowerMode;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/**
 * The notebooks as a player sees them: standing open on a desk, closed, set on their era's dock and plugged into their
 * charger's cord; the window of a notebook's underside, of its charger and of its dock; and a notebook battery's two
 * bars in the hotbar, its wear and its charge.
 */
public final class NotebookClientTests {

    private static final BlockPos DESK = new BlockPos(3, 2, 6);
    private static final BlockPos DOCKED = new BlockPos(1, 2, 6);
    private static final BlockPos BRICK = new BlockPos(5, 2, 6);
    private static final int SETTLE = 6;
    private static final int SCREEN_WAIT = 60;
    /* Long enough for a notebook to test itself and bring its system up, and the whole test round it. */
    private static final int BOOT_WAIT = 1_200;
    private static final int BOOT_TIMEOUT = 1_800;
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_10");
    /* A Midsoft Surfaze Pro: Standard, its memory and its storage soldered to its board. */
    private static final String SOLDERED_THROUGHOUT = "midsoft_surfaze_pro";
    /* A Dwell XPZ 13: Standard, its memory soldered, its SSD in a seat. */
    private static final String SOLDERED_MEMORY = "dwell_xpz_13";
    /* Sixty-fourths across and down the front: the middle, and low on the dock's plate under the notebook. */
    private static final double MIDDLE = 32.0;
    private static final double ON_THE_PLATE = 62.0;

    private NotebookClientTests() {
    }

    @ClientTest(timeoutTicks = 1200)
    public static void notebooks_standOpenClosedDockedAndChargedAndOpenTheirWindows(final ClientTestContext ctx) {
        ctx.thenGive(0).thenServer(0, level -> {
            place(ctx, level, DESK, "imb_thinkpack_t40", NotebookDock.NONE);
            place(ctx, level, DOCKED, "legendo_thinkpack_t60", NotebookDock.PORT_REPLICATOR);
            final Block brick = Notebooks.CHARGERS.get(HardwareEra.seriesLevel(HardwareEra.LEGACY)).get();
            level.setBlock(ctx.abs(BRICK), brick.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), Block.UPDATE_ALL);
        })
                .thenServer(SETTLE, level -> charger(ctx, level).plug(ctx.abs(DESK)))
                .thenTeleport(SETTLE, DESK.south(3), Direction.NORTH)
                .thenScreenshot(SETTLE * 3, "notebooks-open-docked-and-plugged")
                .thenServer(0, level -> notebook(ctx, level, DESK).setLidOpen(false))
                .thenScreenshot(SETTLE * 3, "notebook-closed")
                // Closed, a sneaking click opens its underside.
                .thenSneakClick(SETTLE, DESK, Direction.SOUTH)
                .thenAwaitScreen(NotebookScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE, "notebook-underside")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenRightClick(SETTLE, BRICK)
                .thenAwaitScreen(NotebookChargerScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE, "notebook-charger-window")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenTeleport(SETTLE, DOCKED.south(2), Direction.NORTH)
                .thenRightClickFront(SETTLE, DOCKED, MIDDLE, ON_THE_PLATE)
                .thenAwaitScreen(NotebookDockScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE, "notebook-dock-window")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /**
     * On every dock a notebook lies on the plate as it leans, in front of the row of ports at its back: the small ones
     * within it, and the largest reaching out over its front.
     */
    @ClientTest(timeoutTicks = 600)
    public static void notebooks_lieOnTheirDocksInFrontOfThePorts(final ClientTestContext ctx) {
        ctx.thenGive(0).thenServer(0, level -> {
            place(ctx, level, new BlockPos(0, 2, 5), "imb_thinkpack_700c", NotebookDock.EXPANSION_BASE);
            place(ctx, level, new BlockPos(2, 2, 5), "legendo_thinkpack_t60", NotebookDock.PORT_REPLICATOR);
            place(ctx, level, new BlockPos(4, 2, 5), "midsoft_surfaze_laptop_3", NotebookDock.USB_DOCK);
            place(ctx, level, new BlockPos(6, 2, 5), "formwork_notebook_13", NotebookDock.USB_C_DOCK);
            place(ctx, level, new BlockPos(8, 2, 5), "formwork_notebook_13_exa", NotebookDock.EXA_DOCK);
            place(ctx, level, new BlockPos(3, 2, 2), "alienwarp_m17x", NotebookDock.PORT_REPLICATOR);
            place(ctx, level, new BlockPos(5, 2, 2), "alienwarp_m18", NotebookDock.USB_C_DOCK);
            place(ctx, level, new BlockPos(1, 2, 2), "midsoft_surfaze_pro_3", NotebookDock.USB_DOCK);
        })
                .thenTeleport(SETTLE, new BlockPos(1, 2, 7), Direction.NORTH)
                .then(SETTLE, () -> {
                    ctx.mc().gui.getChat().clearMessages(true);
                    ctx.lookAt(Vec3.atBottomCenterOf(ctx.abs(new BlockPos(1, 2, 5))));
                })
                .thenScreenshot(SETTLE * 2, "docks-first")
                .thenTeleport(SETTLE, new BlockPos(5, 2, 7), Direction.NORTH)
                .then(SETTLE, () -> ctx.lookAt(Vec3.atBottomCenterOf(ctx.abs(new BlockPos(5, 2, 5)))))
                .thenScreenshot(SETTLE * 2, "docks-middle")
                .thenTeleport(SETTLE, new BlockPos(8, 2, 7), Direction.NORTH)
                .then(SETTLE, () -> ctx.lookAt(Vec3.atBottomCenterOf(ctx.abs(new BlockPos(7, 2, 5)))))
                .thenScreenshot(SETTLE * 2, "docks-last")
                .thenTeleport(SETTLE, new BlockPos(3, 2, 4), Direction.NORTH)
                .then(SETTLE, () -> ctx.lookAt(Vec3.atBottomCenterOf(ctx.abs(new BlockPos(3, 2, 2)))))
                .thenScreenshot(SETTLE * 2, "docks-large");
    }

    /**
     * A notebook goes down from the hand as any block does, the player sneaking as they place (the kit's place step
     * sneaks, as players do to keep from using the block they click); only in the air does sneaking close its lid.
     */
    @ClientTest(timeoutTicks = 300)
    public static void notebook_goesDownFromASneakingHand(final ClientTestContext ctx) {
        final NotebookBlock block = Notebooks.block(NotebookCatalogue.byId("imb_thinkpack_t40").orElseThrow());
        ctx.thenGive(0)
                .thenTeleport(SETTLE, DESK.south(3), Direction.NORTH)
                .thenGive(0, new ItemStack(block))
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .thenPlace(1, DESK)
                .thenWaitUntilServer(level -> level.getBlockState(ctx.abs(DESK)).is(block), SCREEN_WAIT,
                        "the notebook to go down from the hand",
                        level -> "found " + level.getBlockState(ctx.abs(DESK)) + ", screen " + ctx.mc().screen);
    }

    /**
     * A notebook on a desk runs its system as a Personal Computer does: one whose memory and storage are soldered,
     * its system written on its soldered drive, comes up at its desktop when the player sits down at it.
     */
    @ClientTest(timeoutTicks = BOOT_TIMEOUT)
    public static void notebookOnTheDesk_runsItsSystemToItsDesktop(final ClientTestContext ctx) {
        ctx.thenGive(0).thenServer(0, level -> {
            place(ctx, level, DESK, SOLDERED_THROUGHOUT, NotebookDock.NONE);
            switchOn(ctx, notebook(ctx, level, DESK));
        })
                .thenTeleport(SETTLE, DESK.south(2), Direction.NORTH)
                .thenRightClick(SETTLE, DESK)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenScreenshot(SETTLE * 3, "notebook-desktop-on-the-desk")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /**
     * The battery on the taskbar opens a pane that tells how full it is, and the way it is spent is chosen there: the
     * notebook keeps it, and works at that pace.
     */
    @ClientTest(timeoutTicks = BOOT_TIMEOUT)
    public static void notebookBattery_opensOnTheTaskbarAndChangesHowItIsSpent(final ClientTestContext ctx) {
        ctx.thenGive(0).thenServer(0, level -> {
            place(ctx, level, DESK, SOLDERED_THROUGHOUT, NotebookDock.NONE);
            final NotebookBlockEntity notebook = notebook(ctx, level, DESK);
            notebook.battery().set(ComputingComponents.NOTEBOOK_BATTERY_CHARGE.get(), 720_000);
            switchOn(ctx, notebook);
        })
                .thenTeleport(SETTLE, DESK.south(2), Direction.NORTH)
                .thenRightClick(SETTLE, DESK)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE * 3, () -> {
                    final int[] battery = ctx.screen(DesktopScreen.class).batteryPoint();
                    ctx.click(battery[0], battery[1]);
                })
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).batteryPanePoint("saver") != null, SCREEN_WAIT,
                        "the battery's pane to come up")
                .thenScreenshot(SETTLE * 2, "notebook-battery-pane")
                .then(SETTLE, () -> ctx.clickDesktop(ctx.screen(DesktopScreen.class).batteryPanePoint("saver")))
                .thenWaitUntilServer(level -> notebook(ctx, level, DESK).powerMode() == PowerMode.SAVER, SCREEN_WAIT,
                        "the notebook to spend its battery sparingly", level -> "")
                .thenScreenshot(SETTLE, "notebook-battery-saver")
                .then(SETTLE, () -> ctx.clickDesktop(ctx.screen(DesktopScreen.class).batteryPanePoint("settings")))
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).windowFor("Settings") != null, SCREEN_WAIT,
                        "Power settings to open the settings")
                .thenScreenshot(SETTLE * 3, "notebook-power-settings");
    }

    /**
     * A notebook in the hand runs its system too, a machine standing in no block: opened, it is held up and comes up
     * at its desktop, framed in its own lid.
     */
    @ClientTest(timeoutTicks = BOOT_TIMEOUT)
    public static void notebookInTheHand_runsItsSystemToItsDesktop(final ClientTestContext ctx) {
        final NotebookBlock block = Notebooks.block(NotebookCatalogue.byId(SOLDERED_MEMORY).orElseThrow());
        ctx.thenGive(0, new ItemStack(block))
                .thenTeleport(SETTLE, DESK.south(2), Direction.NORTH)
                .then(SETTLE, () -> ctx.selectHotbar(0))
                // Carried a few ticks, it has its identity and its machine; that machine is given its system.
                .thenServer(SETTLE, level -> {
                    final ServerPlayer player = level.getServer().getPlayerList().getPlayers().getFirst();
                    switchOn(ctx, NotebookMachines.carried(player, player.getMainHandItem(), block));
                })
                .then(SETTLE, () -> Objects.requireNonNull(ctx.mc().gameMode, "no game mode")
                        .useItem(ctx.player(), InteractionHand.MAIN_HAND))
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenScreenshot(SETTLE * 3, "notebook-desktop-held-up")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    @ClientTest(timeoutTicks = 300)
    public static void notebookBattery_showsItsWearAndItsChargeAsTwoBars(final ClientTestContext ctx) {
        final ItemStack worn = new ItemStack(Notebooks.battery(HardwareEra.LEGACY));
        // Six hundred charges into it, and four tenths full.
        worn.set(ComputingComponents.NOTEBOOK_BATTERY_CYCLES.get(), 600_000_000);
        worn.set(ComputingComponents.NOTEBOOK_BATTERY_CHARGE.get(), 400_000);
        final ItemStack fresh = new ItemStack(Notebooks.battery(HardwareEra.STANDARD));
        fresh.set(ComputingComponents.NOTEBOOK_BATTERY_CHARGE.get(), 100_000);
        ctx.thenGive(0, worn, fresh)
                .thenScreenshot(SETTLE * 2, "notebook-battery-bars");
    }

    /* Frames 10 written on {@code notebook}'s disk, its first welcome done, and it switched on. */
    private static void switchOn(final ClientTestContext ctx, final NotebookBlockEntity notebook) {
        ctx.assertTrue(notebook.installOs(FRAMES_10), "Frames 10 goes onto the notebook's disk");
        notebook.setSystemWelcome(notebook.systemWelcome().met().showingAtStartup(false));
        notebook.togglePower();
    }

    /* The notebook {@code id} set down at {@code at}, facing the player, on {@code dock}. */
    private static void place(final ClientTestContext ctx, final ServerLevel level, final BlockPos at, final String id,
                              final NotebookDock dock) {
        final NotebookBlock block = Notebooks.block(NotebookCatalogue.byId(id).orElseThrow());
        final BlockState state = block.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH).setValue(NotebookBlock.DOCK, dock);
        level.setBlock(ctx.abs(at), state, Block.UPDATE_ALL);
        block.setPlacedBy(level, ctx.abs(at), state, null, ItemStack.EMPTY);
    }

    private static NotebookBlockEntity notebook(final ClientTestContext ctx, final ServerLevel level,
                                                final BlockPos at) {
        if (!(level.getBlockEntity(ctx.abs(at)) instanceof NotebookBlockEntity notebook)) {
            throw new ClientTestFailure("no notebook at " + at);
        }
        return notebook;
    }

    private static NotebookChargerBlockEntity charger(final ClientTestContext ctx, final ServerLevel level) {
        if (!(level.getBlockEntity(ctx.abs(BRICK)) instanceof NotebookChargerBlockEntity charger)) {
            throw new ClientTestFailure("no charger at " + BRICK);
        }
        return charger;
    }
}
