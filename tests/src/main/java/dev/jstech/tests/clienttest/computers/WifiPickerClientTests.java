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
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.WifiCardSpec;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Every system's own Wi-Fi picker (computers/docs/design/wireless.md), as a player meets it on a computer with a Wi-Fi
 * card in reach of an access point whose Wi-Fi asks for a password: it opens the way its system opened it, lists the
 * Wi-Fi in reach, asks the password where that system asked it, and joins the machine to the network, whose signal the
 * network icon then shows. Frames 11's refuses a wrong password first and asks again. Quince's towers take a card as
 * any computer does; its all-in-ones join on the Wi-Fi their board carries.
 */
public final class WifiPickerClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 1_600;
    private static final int JOIN_WAIT = 300;
    /* The network the machine joins: a Mainframe, a router and an access point down a row south of the machine. */
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 7);
    private static final BlockPos ACCESS_POINT = new BlockPos(5, 2, 7);
    /* The machine with its monitor and the player before it, as the other desktop tests stand them. */
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    /* A Quince all-in-one with the player before its glass, where a click opens its desktop. */
    private static final BlockPos ALL_IN_ONE = new BlockPos(3, 2, 3);
    private static final BlockPos PLAYER_AT_ALL_IN_ONE = ALL_IN_ONE.north(2);
    private static final int ON_THE_GLASS_X = 32;
    private static final int ON_THE_GLASS_Y = 22;
    private static final String WIFI = "Workshop";
    private static final String PASSWORD = "tin-roof-7";
    private static final String UBUNTU = "ubuntu";
    /** The Wi-Fi's tile among GNOME's quick settings. */
    private static final String QUICK_WIFI = "tile.wifi";
    /* The Apple menu's title, the first along Quince's bar, and the item Quince OS 9 keeps AirPort under. */
    private static final int FRUIT = 0;
    private static final String AIRPORT = "AirPort";

    private WifiPickerClientTests() {
    }

    @ClientTest(timeoutTicks = 4800)
    public static void frames11_refusesAWrongPasswordThenJoinsInTheRow(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onCraftingComputer(ctx, built, false, "frames_11", null), "ELEVEN", "frames11", true);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void framesXp_asksTheKeyTwiceInItsWindow(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onCraftingComputer(ctx, built, false, "frames_xp", null), "XP", "framesxp", false);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void frames7_asksTheKeyInConnectToANetwork(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onCraftingComputer(ctx, built, false, "frames_7", null), "SEVEN", "frames7", false);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void frames10_asksTheKeyInTheRow(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onCraftingComputer(ctx, built, false, "frames_10", null), "TEN", "frames10", false);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void gnome3_selectsTheNetworkFromItsSystemMenu(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onCraftingComputer(ctx, built, false, UBUNTU, "jsc:gnome"), "GNOME3", "gnome3", false);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void plasma_asksThePasswordInTheRow(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onCraftingComputer(ctx, built, false, UBUNTU, "jsc:kde_plasma"), "PLASMA", "plasma", false);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void cinnamon_joinsFromItsApplet(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onCraftingComputer(ctx, built, false, UBUNTU, "jsc:cinnamon"), "CINNAMON", "cinnamon",
                false);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void gnome2_dropsNmAppletsMenuFromItsTopPanel(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onCraftingComputer(ctx, built, true, UBUNTU, "jsc:gnome"), "GNOME2", "gnome2", false);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void kde4_opensNetworkManagement(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onCraftingComputer(ctx, built, true, UBUNTU, "jsc:kde_plasma"), "KDE4", "kde4", false);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void quinceOsX_dropsAirPortFromTheFan(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onQuinceTower(ctx, built, ComputingModule.TRANSITION_RUSSET_PRO.get(),
                QuinceItems.BOARD_PRO_2006.get(), ComputingModule.QUINCE_TRANSITION_MONITOR.get(), "quince_os_x"),
                "MENU_EXTRA", "quinceosx", false);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void quinceOs_dropsWifiFromTheFanOnTheBoardsOwnWifi(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onQuinceAllInOne(ctx, built, ComputingModule.QRUSSET_COLOURS.getFirst().get(),
                QuinceItems.BOARD_QRUSSET_COLOUR.get(), "quinceos"), "QUINCEOS", "quinceos", false);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void quinceOs9_opensAirPortFromTheAppleMenu(final ClientTestContext ctx) {
        final Built built = new Built();
        joins(ctx, built, onQuinceTower(ctx, built, ComputingModule.RUSSET_POWER_G4.get(),
                QuinceItems.BOARD_POWER_G4.get(), ComputingModule.QUINCE_LEGACY_MONITOR.get(), "quince_os_9"),
                "AIRPORT_CLASSIC", "quinceos9", false);
    }

    /*
     * Opens the picker as its system did, picks the Wi-Fi, gives its password (a wrong one first when
     * {@code wrongFirst}) and sees the machine join; the picture is of the password typed, before it is sent.
     */
    private static void joins(final ClientTestContext ctx, final Built built, final ClientTestContext atDesktop,
                              final String look, final String picture, final boolean wrongFirst) {
        final boolean airport = "AIRPORT_CLASSIC".equals(look);
        ClientTestContext steps = atDesktop
                .thenWaitUntil(() -> desktop(ctx).wifiOffered(), SCREEN_WAIT,
                        "the desktop to know the machine's Wi-Fi card");
        steps = airport
                ? steps.then(SETTLE, () -> ctx.clickDesktop(desktop(ctx).quinceTitlePoint(FRUIT)))
                        .thenWaitUntil(() -> desktop(ctx).quinceItemPoint(AIRPORT) != null, SCREEN_WAIT,
                                "the Apple menu to hold AirPort")
                        .then(SETTLE, () -> ctx.clickDesktop(desktop(ctx).quinceItemPoint(AIRPORT)))
                : steps.then(SETTLE, () -> click(ctx, desktop(ctx).wifiIconPoint(), "the network icon"));
        // GNOME's signs open its quick settings, whose Wi-Fi tile has the networks.
        if ("GNOME3".equals(look)) {
            steps = steps.thenWaitUntil(() -> desktop(ctx).unixPoint(QUICK_WIFI) != null, SCREEN_WAIT,
                            "the quick settings to open with the Wi-Fi among them")
                    .then(SETTLE, () -> click(ctx, desktop(ctx).unixPoint(QUICK_WIFI), "the Wi-Fi's tile"));
        }
        steps = steps
                .thenWaitUntil(() -> desktop(ctx).wifiPickerOpen() && desktop(ctx).wifiLook().equals(look),
                        SCREEN_WAIT, "it opens its system's own picker, " + look)
                // GNOME 3's system menu leads to its list by Select Network.
                .then(SETTLE, () -> {
                    if ("MENU".equals(desktop(ctx).wifiStage())) {
                        click(ctx, desktop(ctx).wifiPoint("select", 0), "Select Network");
                    }
                })
                .thenWaitUntil(() -> desktop(ctx).wifiNetworksShown() > 0, JOIN_WAIT, "it lists the Wi-Fi in reach")
                .then(SETTLE, () -> click(ctx, desktop(ctx).wifiPoint("row", 0), "the Wi-Fi's row"))
                // A list opens the network with its Connect; Quince OS 9's pop-up drops its networks to pick from.
                .then(SETTLE, () -> {
                    if (!keying(ctx)) {
                        click(ctx, desktop(ctx).wifiPoint(airport ? "row" : "connect", 0), "Connect");
                    }
                })
                .thenWaitUntil(() -> keying(ctx), SCREEN_WAIT, "it asks the Wi-Fi's password");
        if (wrongFirst) {
            steps = steps
                    .then(SETTLE, () -> type(ctx, look, "wrong-key"))
                    .then(SETTLE, () -> click(ctx, desktop(ctx).wifiPoint("ok", 0), "the button that joins"))
                    .thenWaitUntil(() -> desktop(ctx).wifiRefused() && keying(ctx), JOIN_WAIT,
                            "a wrong password is refused and asked again")
                    .thenAssert(0, () -> !joined(built), "and the machine stays off the network");
        }
        steps.then(SETTLE, () -> type(ctx, look, PASSWORD))
                .then(0, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "wifi-" + picture)
                .then(0, () -> click(ctx, desktop(ctx).wifiPoint("ok", 0), "the button that joins"))
                .thenWaitUntilServer(level -> joined(built), JOIN_WAIT, "the machine joins the network by its Wi-Fi",
                        level -> "on " + built.machine.networkUuid() + ", the Mainframe's "
                                + built.mainframe.networkUuid())
                .thenWaitUntil(() -> desktop(ctx).wifiSignalShown() >= 0, SCREEN_WAIT,
                        "the network icon shows the Wi-Fi's signal");
    }

    /*
     * A crafting computer at its desktop with a Wi-Fi card and the network beside it: Standard, or of the Transition
     * when {@code transition}, running {@code os} with {@code desktopPackage} on it for a Linux.
     */
    private static ClientTestContext onCraftingComputer(final ClientTestContext ctx, final Built built,
                                                        final boolean transition, final String os,
                                                        @Nullable final String desktopPackage) {
        return withNetwork(ctx, built, world -> {
                    final CraftingComputerBlockEntity computer = transition
                            ? world.placeRunningTransitionCraftingComputer(COMPUTER, jsc(os))
                            : world.placeRunningCraftingComputer(COMPUTER);
                    if (!transition) {
                        computer.installOs(jsc(os));
                    }
                    if (desktopPackage != null) {
                        computer.console().install(desktopPackage);
                    }
                    inFreeCardSlot(computer, transition ? ComputingModule.WIFI_CARD_TRANSITION.get()
                            : ComputingModule.WIFI_CARD_STANDARD.get());
                    world.placeMonitor(MONITOR, Direction.EAST);
                    return computer;
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
    }

    /*
     * A Quince all-in-one at its desktop, built on {@code board} with no card at all, running {@code os}: its board
     * carries its Wi-Fi.
     */
    private static ClientTestContext onQuinceAllInOne(final ClientTestContext ctx, final Built built,
                                                      final Block block, final Item board, final String os) {
        return withNetwork(ctx, built, world -> {
                    world.setBlock(ALL_IN_ONE, block.defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
                    final PersonalComputerBlockEntity machine = world.blockEntity(ALL_IN_ONE,
                            PersonalComputerBlockEntity.class);
                    seatParts(machine, board);
                    if (!machine.installOs(jsc(os))) {
                        throw new IllegalStateException(os + " does not install on " + block);
                    }
                    machine.togglePower();
                    return machine;
                })
                .thenTeleport(SETTLE, PLAYER_AT_ALL_IN_ONE, Direction.SOUTH)
                // On the glass, where a click opens the desktop; on the case it opens the machine's parts.
                .thenRightClickFront(SETTLE, ALL_IN_ONE, ON_THE_GLASS_X, ON_THE_GLASS_Y)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
    }

    /*
     * A Quince tower at its desktop on Quince's {@code display} of its era, built on {@code board} with its era's
     * graphics and Wi-Fi cards, running {@code os}.
     */
    private static ClientTestContext onQuinceTower(final ClientTestContext ctx, final Built built, final Block block,
                                                   final Item board, final Block display, final String os) {
        return withNetwork(ctx, built, world -> {
                    world.setBlock(COMPUTER, block.defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
                    final PersonalComputerBlockEntity machine = world.blockEntity(COMPUTER,
                            PersonalComputerBlockEntity.class);
                    seatParts(machine, board);
                    // A graphics card gives the machine the peripheral port its monitor links to.
                    inFreeCardSlot(machine, EraParts.cardFor(board, GpuSpec.class));
                    inFreeCardSlot(machine, EraParts.cardFor(board, WifiCardSpec.class));
                    if (!machine.installOs(jsc(os))) {
                        throw new IllegalStateException(os + " does not install on " + block);
                    }
                    machine.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST, display);
                    return machine;
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
    }

    /*
     * Builds the machine {@code place} puts down beside a running network whose access point reaches it, then names
     * the network's Wi-Fi and gives it a password once the Mainframe has brought the network up.
     */
    private static ClientTestContext withNetwork(final ClientTestContext ctx, final Built built,
                                                 final Function<TestWorldBuilder, AbstractComputerBlockEntity> place) {
        return ctx.thenBuild(0, world -> {
                    built.mainframe = world.placeRunningMainframe(MAINFRAME);
                    world.setBlock(MAINFRAME.east(), ComputingModule.HBW_CABLE);
                    world.setBlock(MAINFRAME.east(2), ComputingModule.PERSONAL_ROUTER.get());
                    world.setBlock(MAINFRAME.east(3), ComputingModule.ETHERNET_CABLE);
                    world.setBlock(ACCESS_POINT, ComputingModule.TRANSITION_ACCESS_POINT.get().defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                            .setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
                    built.machine = place.apply(world);
                })
                .thenWaitUntilServer(level -> built.mainframe.networkUuid() != null, JOIN_WAIT,
                        "the Mainframe to bring its network up", level -> "no network yet")
                .thenServer(0, level -> NetworkWifi.set(level.getServer(), built.mainframe.networkUuid(), WIFI,
                        PASSWORD, true));
    }

    /* The board, the strongest processor of its era, a module of its memory, its era's supply and disk. */
    private static void seatParts(final PersonalComputerBlockEntity machine, final Item board) {
        final MotherboardSpec spec = EraParts.board(board);
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        hardware.setStackInSlot(map.ramSlot(0), new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(spec.era())));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(EraParts.diskFor(spec.era())));
    }

    /* {@code card} in the first card slot left free. */
    private static void inFreeCardSlot(final AbstractSmallComputerBlockEntity machine, final Item card) {
        final ComputerHardwareLayout map = machine.hardwareLayout();
        final ItemStackHandler hardware = machine.getHardware();
        for (int slot = map.pcieStart(); slot < map.pcieStart() + map.pcieCount(); slot++) {
            // The first free slot that takes the card, of its bus and as long as it, as a player would find it.
            if (hardware.getStackInSlot(slot).isEmpty() && machine.isValidForSlot(slot, new ItemStack(card))) {
                hardware.setStackInSlot(slot, new ItemStack(card));
                return;
            }
        }
        throw new IllegalStateException("no free card slot for " + card + " in " + machine);
    }

    /* Types {@code text} where the password is asked; Frames XP asks it twice, the second in Confirm network key. */
    private static void type(final ClientTestContext ctx, final String look, final String text) {
        ctx.type(text);
        if ("XP".equals(look)) {
            ctx.key(GLFW.GLFW_KEY_TAB);
            ctx.type(text);
        }
    }

    private static boolean keying(final ClientTestContext ctx) {
        return "KEY".equals(desktop(ctx).wifiStage());
    }

    private static boolean joined(final Built built) {
        return built.mainframe.networkUuid() != null && built.mainframe.networkUuid().equals(
                built.machine.networkUuid());
    }

    private static void click(final ClientTestContext ctx, @Nullable final int[] point, final String what) {
        ctx.assertTrue(point != null, "the picker shows " + what);
        ctx.clickDesktop(point);
    }

    private static DesktopScreen desktop(final ClientTestContext ctx) {
        return ctx.screen(DesktopScreen.class);
    }

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /* The network's Mainframe and the machine that joins it by Wi-Fi, as the build puts them down. */
    private static final class Built {

        private MainframeBlockEntity mainframe;
        private AbstractComputerBlockEntity machine;
    }
}
