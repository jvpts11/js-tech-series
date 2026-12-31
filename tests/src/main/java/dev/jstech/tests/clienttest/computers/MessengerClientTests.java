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
import dev.jstech.computers.QuinceItems;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.CommandPromptScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.MessengerApp;
import dev.jstech.computers.client.os.MessengerServiceApp;
import dev.jstech.computers.client.os.MessengerTalkApp;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestMessenger;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Messenger with accounts on each kind of desktop, as its own day's messengers were (computers/docs/design/
 * programs.md): signing in and making an account, the friends and a conversation in its own window or beside them, a
 * room with its settings, somebody who asks to be a friend; and the Messenger Service's window and its command at the
 * server that runs it. Shot for the side-by-side with their mocks.
 */
public final class MessengerClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 200;
    private static final int BOOT_WAIT = 900;
    /* Long enough for the window to ask the service for what it shows, twice over, and draw it. */
    private static final int LOOK_WAIT = 70;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final BlockPos RACK = new BlockPos(4, 2, 4);
    private static final BlockPos QUINCE = new BlockPos(2, 2, 3);
    private static final BlockPos PLAYER_AT_QUINCE = new BlockPos(2, 2, 6);
    private static final BlockPos RACK_MONITOR = new BlockPos(5, 2, 4);
    private static final BlockPos PLAYER_AT_RACK_MONITOR = new BlockPos(5, 2, 6);
    private static final double ON_THE_GLASS_X = 32.0;
    private static final double ON_THE_GLASS_Y = 24.0;
    private static final String MESSENGER = "jsc:messenger";
    private static final String SERVICE = "jsc:messenger_service";

    private MessengerClientTests() {
    }

    /* Nobody has an account: the door, and one made a page at a time, which ends signed in. */
    @ClientTest(timeoutTicks = 4000)
    public static void door_onFramesXp_makesAnAccount(final ClientTestContext ctx) {
        atMainframe(ctx, "frames_xp", null, false);
        opened(ctx)
                .thenWaitUntil(() -> app(ctx).online(), SCREEN_WAIT, "the Messenger to reach the service")
                .thenScreenshot(LOOK_WAIT, "xp-sign-in")
                .then(0, () -> press(ctx, "make"))
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).dialogTitles().isEmpty(), SCREEN_WAIT,
                        "the window that makes an account")
                .thenScreenshot(SETTLE * 3, "xp-new-name")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ENTER));
        dialogPress(ctx, "next").thenScreenshot(SETTLE * 3, "xp-new-picture");
        dialogPress(ctx, "picture.cake");
        dialogPress(ctx, "next").thenScreenshot(SETTLE * 3, "xp-new-password");
        dialogPress(ctx, "next").thenScreenshot(SETTLE * 3, "xp-new-friends");
        dialogPress(ctx, "next")
                .thenWaitUntil(() -> app(ctx).signedInAs() != null, SCREEN_WAIT, "the account to be made, and in")
                .thenScreenshot(LOOK_WAIT, "xp-new-in");
    }

    @ClientTest(timeoutTicks = 4000)
    public static void talk_onFramesXp(final ClientTestContext ctx) {
        atMainframe(ctx, "frames_xp", null, true);
        signedIn(ctx).thenScreenshot(LOOK_WAIT, "xp-list")
                .then(0, () -> press(ctx, "row.kai"))
                .thenWaitUntil(() -> talk(ctx, TestMessenger.WITH_KAI) != null && talk(ctx, TestMessenger.WITH_KAI)
                        .conversationText().contains("powered"), SCREEN_WAIT, "the conversation in a window of its own")
                .thenScreenshot(LOOK_WAIT, "xp-talk")
                .then(0, () -> ctx.clickDesktop(talk(ctx, TestMessenger.WITH_KAI).composePoint()))
                .then(SETTLE, () -> {
                    ctx.type("sending them to your chest now");
                    ctx.key(GLFW.GLFW_KEY_ENTER);
                })
                .thenWaitUntil(() -> talk(ctx, TestMessenger.WITH_KAI).conversationText().contains(
                        "Dev: sending them to your chest now"), SCREEN_WAIT, "what was typed to be said")
                .thenScreenshot(SETTLE * 3, "xp-said");
    }

    @ClientTest(timeoutTicks = 4000)
    public static void talk_onFrames95(final ClientTestContext ctx) {
        atMainframe(ctx, "frames_95", null, true);
        ownWindow(ctx, "95");
    }

    @ClientTest(timeoutTicks = 4000)
    public static void talk_onFrames7(final ClientTestContext ctx) {
        atMainframe(ctx, "frames_7", null, true);
        ownWindow(ctx, "7");
    }

    @ClientTest(timeoutTicks = 4000)
    public static void talk_onQuinceOsX(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    build(world, "mc_net", null);
                    world.setBlock(COMPUTER.west(2), ComputingModule.PERSONAL_ROUTER.get());
                    world.setBlock(COMPUTER.west(3), ComputingModule.ETHERNET_CABLE);
                    world.setBlock(QUINCE, ComputingModule.QRUSSET_WHITE.get().defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
                    final PersonalComputerBlockEntity machine = world.blockEntity(QUINCE,
                            PersonalComputerBlockEntity.class);
                    parts(machine, QuinceItems.BOARD_QRUSSET_WHITE.get());
                    machine.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "quince_os_x"));
                    machine.console().install(MESSENGER);
                    machine.togglePower();
                })
                .thenTeleport(SETTLE, PLAYER_AT_QUINCE, Direction.NORTH)
                .thenRightClickFront(SETTLE, QUINCE, ON_THE_GLASS_X, ON_THE_GLASS_Y)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
        filled(ctx, "quince", true);
        ownWindow(ctx, "osx");
    }

    @ClientTest(timeoutTicks = 4000)
    public static void talk_onKde(final ClientTestContext ctx) {
        atMainframe(ctx, "ubuntu", "jsc:kde_plasma", true);
        signedIn(ctx)
                .then(SETTLE, () -> press(ctx, "row." + TestMessenger.CREW))
                .then(LOOK_WAIT / 2, () -> press(ctx, "row.kai"))
                .thenWaitUntil(() -> app(ctx).conversationText().contains("powered"), SCREEN_WAIT, "the conversation")
                .thenScreenshot(LOOK_WAIT, "kde-talk");
        // Control and Tab go round the conversations with a tab, and Control and F to finding somebody.
        final String[] first = new String[1];
        ctx.then(SETTLE, () -> first[0] = app(ctx).conversationText())
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_TAB, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntil(() -> !app(ctx).conversationText().equals(first[0]), SCREEN_WAIT,
                        "Control+Tab to show the other conversation")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_TAB, GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SHIFT))
                .thenWaitUntil(() -> app(ctx).conversationText().equals(first[0]), SCREEN_WAIT,
                        "Control+Shift+Tab to go back to it")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_F, GLFW.GLFW_MOD_CONTROL))
                .then(1, () -> ctx.type("rosa"))
                .thenScreenshot(LOOK_WAIT, "kde-find");
    }

    @ClientTest(timeoutTicks = 4800)
    public static void room_onFrames11(final ClientTestContext ctx) {
        atMainframe(ctx, "frames_11", null, true);
        signedIn(ctx)
                .then(SETTLE, () -> press(ctx, "row." + TestMessenger.CREW))
                .thenWaitUntil(() -> app(ctx).conversationText().contains("powered"), SCREEN_WAIT, "the room")
                .thenScreenshot(LOOK_WAIT, "11-room")
                .then(0, () -> press(ctx, "settings"))
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).dialogTitles().isEmpty(), SCREEN_WAIT,
                        "the room's settings")
                .thenScreenshot(SETTLE * 4, "11-settings");
        dialogPress(ctx, "cancel")
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).dialogTitles().isEmpty(), SCREEN_WAIT,
                        "the settings to be put away")
                .then(SETTLE, () -> press(ctx, "asks"))
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).dialogTitles().isEmpty(), SCREEN_WAIT,
                        "somebody's ask")
                .thenScreenshot(SETTLE * 4, "11-asks");
        dialogPress(ctx, "accept")
                .thenWaitUntilServer(level -> rack(ctx, level).messengerAt(0).find("dev").friends().contains("rosa"),
                        SCREEN_WAIT, "to be friends", level -> "they are not")
                .thenScreenshot(LOOK_WAIT, "11-friends");
    }

    @ClientTest(timeoutTicks = 6000)
    public static void service_onItsServersDesktop(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            build(world, "mc_net", null, "frames_10");
            world.placeMonitor(RACK_MONITOR, Direction.SOUTH);
        });
        filled(ctx, "service", true);
        ctx.thenTeleport(SETTLE, PLAYER_AT_RACK_MONITOR, Direction.NORTH)
                .thenRightClick(SETTLE, RACK_MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains("Messenger Service"),
                        SCREEN_WAIT, "the server's desktop to list the service among its programs", () ->
                                "it lists " + ctx.screen(DesktopScreen.class).launcherLabels())
                .then(SETTLE, () -> DesktopScreen.requestOpen(SERVICE))
                .thenWaitUntil(() -> service(ctx) != null && service(ctx).desk().there(), SCREEN_WAIT,
                        "the service's own window to hear what it keeps")
                .then(SETTLE, () -> ctx.clickDesktop(service(ctx).point("account.kai")))
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(LOOK_WAIT, "service-accounts")
                .then(0, () -> ctx.clickDesktop(service(ctx).point("password")))
                .thenScreenshot(SETTLE * 2, "service-password")
                .then(0, () -> ctx.clickDesktop(service(ctx).point("tab.rooms")))
                .thenScreenshot(SETTLE * 2, "service-rooms")
                .then(0, () -> ctx.clickDesktop(service(ctx).point("tab.keeps")))
                .thenScreenshot(SETTLE * 2, "service-keeps")
                .then(0, () -> ctx.clickDesktop(service(ctx).point("tab.rules")))
                .thenScreenshot(SETTLE * 2, "service-rules")
                .then(0, () -> ctx.clickDesktop(service(ctx).point("rule.far")))
                .thenWaitUntilServer(level -> !rack(ctx, level).messengerAt(0).rules().federated(), SCREEN_WAIT,
                        "the rule to be turned off", level -> "it still stands");
    }

    @ClientTest(timeoutTicks = 6000)
    public static void msgsvc_atTheServersConsole(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            build(world, "mc_net", null);
            world.placeMonitor(RACK_MONITOR, Direction.SOUTH);
        });
        filled(ctx, "console", true);
        ctx.thenTeleport(SETTLE, PLAYER_AT_RACK_MONITOR, Direction.NORTH)
                .thenRightClick(SETTLE, RACK_MONITOR)
                .thenAwaitScreen(CommandPromptScreen.class, BOOT_WAIT);
        for (final String line : new String[] {"msgsvc accounts", "msgsvc rooms", "msgsvc list", "msgsvc status"}) {
            ctx.then(SETTLE * 2, () -> ctx.type(line)).then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER));
        }
        ctx.thenWaitUntil(() -> ctx.mc().screen instanceof CommandPromptScreen<?> screen && screen.scrollbackText()
                        .stream().anyMatch(line -> line.contains("Messengers open")), SCREEN_WAIT, "msgsvc to answer")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE * 3, "msgsvc-at-the-console");
    }

    /* A list of friends with the conversation picked from it in a window of its own. */
    private static void ownWindow(final ClientTestContext ctx, final String label) {
        signedIn(ctx)
                .then(SETTLE, () -> press(ctx, "row.kai"))
                .thenWaitUntil(() -> talk(ctx, TestMessenger.WITH_KAI) != null && talk(ctx, TestMessenger.WITH_KAI)
                        .conversationText().contains("powered"), SCREEN_WAIT, "the conversation in a window of its own")
                .thenScreenshot(LOOK_WAIT, label + "-talk");
    }

    private static ClientTestContext signedIn(final ClientTestContext ctx) {
        return opened(ctx)
                .thenWaitUntil(() -> app(ctx).signedInAs() != null, SCREEN_WAIT, "Dev, who needs no password, to be in")
                // Those of the test come in once the player has.
                .thenServer(SETTLE, level -> TestMessenger.here(level, rack(ctx, level).messengerAt(0)))
                .then(LOOK_WAIT, () -> ctx.mc().getToasts().clear());
    }

    private static ClientTestContext opened(final ClientTestContext ctx) {
        return ctx.thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(MESSENGER))
                .thenWaitUntil(() -> app(ctx) != null, SCREEN_WAIT, "the Messenger to open")
                .then(SETTLE, () -> ctx.mc().getToasts().clear());
    }

    /* The Mainframe of {@code system} at its desktop, its rack's server running the service. */
    private static void atMainframe(final ClientTestContext ctx, final String system, @Nullable final String desktop,
                                    final boolean people) {
        ctx.thenBuild(0, world -> build(world, system, desktop));
        filled(ctx, desktop == null ? system : desktop.substring(desktop.indexOf(':') + 1), people);
        ctx.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
    }

    /* The network named and its service up, with people on it or none. */
    private static void filled(final ClientTestContext ctx, final String label, final boolean people) {
        ctx.thenWaitUntilServer(level -> {
            final ServerRackBlockEntity rack = rack(ctx, level);
            return rack.networkUuid() != null && rack.unitHost(0).isRunning() && !rack.unitHost(0).booting()
                    && !rack.unitHost(0).needsPost();
        }, BOOT_WAIT, "the rack's server to come up", level -> "running " + rack(ctx, level).unitHost(0).isRunning())
                .thenServer(SETTLE, level -> {
                    // Named for its test: no two networks of one world go by the same name.
                    NetworkNames.name(level.getServer(), rack(ctx, level).networkUuid(), "Main " + label);
                    if (people) {
                        final MessengerBook book = TestMessenger.fill(level, rack(ctx, level),
                                ctx.serverPlayer().getGameProfile().getName());
                        TestMessenger.here(level, book);
                    }
                });
    }

    private static void build(final TestWorldBuilder world, final String system, @Nullable final String desktop) {
        build(world, system, desktop, "debian");
    }

    /* The Mainframe and its rack, whose server runs the service on {@code server}. */
    private static void build(final TestWorldBuilder world, final String system, @Nullable final String desktop,
                              final String server) {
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
        machine.console().install(MESSENGER);
        machine.togglePower();
        world.placeMonitor(MONITOR, Direction.EAST);
        world.setBlock(COMPUTER.west(), ComputingModule.HBW_CABLE);
        world.setBlock(COMPUTER.west().south(), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = world.placeSeededRack(RACK, Direction.SOUTH);
        TestWorldBuilder.takeSystem(rack, 0);
        rack.unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, server));
        rack.consoleOf(0).install(Programs.MESSENGER_SERVICE.toString());
    }

    /* The parts in the slots the machine's own map has for them. */
    private static void parts(final PersonalComputerBlockEntity machine, final Item board) {
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        hardware.setStackInSlot(map.ramSlot(0), new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(EraParts.board(board).era())));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(EraParts.diskFor(EraParts.board(board).era())));
    }

    private static ServerRackBlockEntity rack(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(RACK, ServerRackBlockEntity.class);
    }

    private static void press(final ClientTestContext ctx, final String id) {
        final int[] at = app(ctx).point(id);
        ctx.assertTrue(at != null, "the Messenger shows " + id);
        ctx.clickDesktop(at);
    }

    /* Presses something in the window that is over the Messenger. */
    private static ClientTestContext dialogPress(final ClientTestContext ctx, final String id) {
        return ctx.then(SETTLE, () -> {
            final int[] at = MessengerApp.pointInDialog(ctx.screen(DesktopScreen.class).dialogWindowFor(MESSENGER), id);
            ctx.assertTrue(at != null, "the window over the Messenger shows " + id);
            ctx.clickDesktop(at);
        });
    }

    @Nullable
    private static MessengerApp app(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(MESSENGER);
        return window != null && window.app() instanceof MessengerApp app ? app : null;
    }

    @Nullable
    private static MessengerServiceApp service(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(SERVICE);
        return window != null && window.app() instanceof MessengerServiceApp app ? app : null;
    }

    @Nullable
    private static MessengerTalkApp talk(final ClientTestContext ctx, final String room) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(MessengerTalkApp.keyOf(room));
        return window != null && window.app() instanceof MessengerTalkApp app ? app : null;
    }
}
