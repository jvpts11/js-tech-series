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
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.NetworkManagerApp;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Every page of the Network Manager on a network with something on it, each system listing its places in its own way
 * (computers/docs/design/interface.md): a rack of servers, a Crafting Computer, a personal computer and an Access
 * Point, some items put away and asked for. Shot for the side-by-side with their mocks.
 */
public final class NetworkManagerPagesClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 200;
    private static final int BOOT_WAIT = 900;
    /* Long enough for a page to ask the network for what it shows, twice over, and draw it. */
    private static final int PAGE_WAIT = 45;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final BlockPos RACK = new BlockPos(4, 2, 4);

    private NetworkManagerPagesClientTests() {
    }

    @ClientTest(timeoutTicks = 4000)
    public static void pages_onKde(final ClientTestContext ctx) {
        final ClientTestContext shown = opened(ctx, "ubuntu", "jsc:kde_plasma");
        for (final String page : new String[] {"overview", "devices", "map", "processes", "services", "log", "stats",
            "addressing", "wireless", "hardware"}) {
            shown.then(0, () -> ctx.clickDesktop(manager(ctx).tabPoint(page))).thenScreenshot(PAGE_WAIT, page);
        }
        shown.then(0, () -> ctx.clickDesktop(manager(ctx).tabPoint("devices")))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).pointOf("machine."
                        + manager(ctx).nodesShown().getFirst().id())))
                .thenScreenshot(PAGE_WAIT, "devices-picked")
                .then(0, () -> ctx.clickDesktop(manager(ctx).tabPoint("map")))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).pointOf("map.floor")))
                .thenScreenshot(PAGE_WAIT, "map-floor")
                .then(0, () -> ctx.clickDesktop(manager(ctx).pointOf("map.index")))
                .thenScreenshot(PAGE_WAIT, "map-index")
                .then(0, () -> ctx.clickDesktop(manager(ctx).tabPoint("addressing")))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).pointOf("address.0")))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).pointOf("address.rename")))
                .thenAssert(SETTLE, () -> manager(ctx).takesTyping(), "the hostname is typed as its field opens")
                .thenScreenshot(SETTLE, "addressing-rename");
    }

    @ClientTest(timeoutTicks = 3200)
    public static void pages_onGnome(final ClientTestContext ctx) {
        shot(ctx, opened(ctx, "ubuntu", "jsc:gnome"));
    }

    @ClientTest(timeoutTicks = 3200)
    public static void pages_onFrames95(final ClientTestContext ctx) {
        shot(ctx, opened(ctx, "frames_95", null));
    }

    @ClientTest(timeoutTicks = 3200)
    public static void pages_onFramesXp(final ClientTestContext ctx) {
        shot(ctx, opened(ctx, "frames_xp", null));
    }

    @ClientTest(timeoutTicks = 3200)
    public static void pages_onFrames11(final ClientTestContext ctx) {
        shot(ctx, opened(ctx, "frames_11", null));
    }

    private static void shot(final ClientTestContext ctx, final ClientTestContext shown) {
        for (final String page : new String[] {"overview", "devices", "map", "services"}) {
            shown.then(0, () -> ctx.clickDesktop(manager(ctx).tabPoint(page))).thenScreenshot(PAGE_WAIT, page);
        }
    }

    /* The network, and its Mainframe of {@code system} at its desktop with the Network Manager open. */
    private static ClientTestContext opened(final ClientTestContext ctx, final String system,
                                            @Nullable final String desktop) {
        return ctx.thenBuild(0, world -> build(world, system, desktop))
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntilServer(level -> mainframe(ctx, level).networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to own its network", level -> "running " + mainframe(ctx, level).isRunning())
                .thenServer(SETTLE, level -> {
                    // Named for its test: no two networks of one world go by the same name.
                    NetworkNames.name(level.getServer(), mainframe(ctx, level).networkUuid(), "Works "
                            + (desktop == null ? system : desktop.substring(desktop.indexOf(':') + 1)));
                    mainframe(ctx, level).submitNetworkInsert(Items.COBBLESTONE, 400, "test");
                    mainframe(ctx, level).submitNetworkInsert(Items.IRON_INGOT, 900, "test");
                    mainframe(ctx, level).submitNetworkInsert(Items.REDSTONE, 64, "test");
                })
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(NetworkManagerApp.TITLE))
                .thenWaitUntil(() -> manager(ctx) != null && manager(ctx).nodesShown().size() > 4, SCREEN_WAIT,
                        "the Network Manager to list the machines", () -> manager(ctx) == null
                                ? "it is not open; the programs are "
                                + ctx.screen(DesktopScreen.class).launcherLabels()
                                : "it lists " + manager(ctx).nodesShown())
                .then(PAGE_WAIT, () -> ctx.mc().getToasts().clear());
    }

    private static void build(final TestWorldBuilder world, final String system, @Nullable final String desktop) {
        world.setBlock(COMPUTER, ComputingModule.MAINFRAME.get());
        final MainframeBlockEntity machine = world.blockEntity(COMPUTER, MainframeBlockEntity.class);
        final ItemStackHandler inv = machine.getInventory();
        inv.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
        inv.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START, new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
        inv.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START, new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        inv.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(ComputingModule.PSU_650G.get()));
        inv.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START, new ItemStack(ComputingModule.GPU_HD_7970.get()));
        inv.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        machine.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, system));
        if (desktop != null) {
            machine.console().install(desktop);
        }
        machine.togglePower();
        world.placeMonitor(MONITOR, Direction.EAST);
        world.setBlock(COMPUTER.west(), ComputingModule.HBW_CABLE);
        world.setBlock(COMPUTER.west().south(), ComputingModule.HBW_CABLE);
        world.placeSeededRack(RACK, Direction.SOUTH);
        final ServerRackBlockEntity rack = world.blockEntity(RACK, ServerRackBlockEntity.class);
        TestWorldBuilder.mountDefaultServer(rack, 1);
        TestWorldBuilder.mountDefaultServer(rack, 2);
        world.setBlock(COMPUTER.west(2), ComputingModule.PERSONAL_ROUTER.get());
        for (int along = 3; along <= 5; along++) {
            world.setBlock(COMPUTER.west(along), ComputingModule.ETHERNET_CABLE);
        }
        world.placeRunningPersonalComputer(COMPUTER.west(3).south());
        world.placeRunningCraftingComputer(COMPUTER.west(5).south());
        world.setBlock(COMPUTER.west(6), ComputingModule.TRANSITION_ACCESS_POINT.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.WEST)
                .setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
    }

    private static MainframeBlockEntity mainframe(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(COMPUTER, MainframeBlockEntity.class);
    }

    @Nullable
    private static NetworkManagerApp manager(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(NetworkManagerApp.TITLE);
        return window != null && window.app() instanceof NetworkManagerApp app ? app : null;
    }
}
