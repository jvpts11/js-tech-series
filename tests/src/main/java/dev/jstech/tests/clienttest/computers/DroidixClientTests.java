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
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.YourPhoneApp;
import dev.jstech.computers.client.portable.PortableViews;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortablePicture;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestMessenger;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestPhones;
import dev.jstech.tests.testkit.computers.TestWifi;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.UUID;
import javax.imageio.ImageIO;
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
 * Droidix on a computer (computers/docs/design/operating-systems.md), at each of its faces: signing in, the desk with
 * its widgets, the drawer and what it finds, its windows by night and by day with their menu, the desks, the notices,
 * the quick settings, its Store, and Your phone with a Nebula S10 on its screen. Shot for the side-by-side with their
 * mocks.
 */
public final class DroidixClientTests {

    private static final int SETTLE = 6;
    private static final int WAIT = 200;
    private static final int BOOT_WAIT = 1_600;
    /* Long enough for the widgets, the Messenger and the phone to have asked and been answered. */
    private static final int LOOK_WAIT = 70;
    private static final int MODULES = 4;
    private static final int LINES = 20;
    private static final long NOON = 128L * 24_000L + 6_000L;
    private static final BlockPos MACHINE = TestPhones.COMPUTER;
    private static final BlockPos MONITOR = MACHINE.west();
    private static final BlockPos AT_MONITOR = MONITOR.south(2);
    private static final String NETWORK = "jsc:droidix_network";
    private static final String FILES = "jsc:files";
    private static final String CALCULATOR = "jsc:calculator";
    private static final String MESSENGER = "jsc:messenger";
    private static final String PHONE = "jsc:your_phone";
    private static final String STORE = "jsc:droidix_store";
    private static final String KAI = "kai";

    private DroidixClientTests() {
    }

    /** It asks who comes at every start, and lets them in to the desk with its widgets. */
    @ClientTest(timeoutTicks = 6_000)
    public static void desk_signsInAndShowsItsWidgetsTheDrawerAndTheSearch(final ClientTestContext ctx) {
        atTheMachine(ctx, "desk");
        ctx.thenAssert(0, () -> ctx.screen(DesktopScreen.class).greeting(), "it asks who comes")
                .thenScreenshot(SETTLE, "lock");
        signedIn(ctx);
        ctx.thenScreenshot(LOOK_WAIT, "home")
                .then(0, () -> press(ctx, "shelf.apps"))
                .thenScreenshot(SETTLE * 2, "drawer")
                .then(0, () -> ctx.type("sto"))
                .thenScreenshot(SETTLE * 4, "search")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAssert(1, () -> ctx.openScreen(DesktopScreen.class) != null, "Escape puts the drawer away alone");
    }

    /** Its windows, by day and by night, the menu of one, and every one of them over the desks. */
    @ClientTest(timeoutTicks = 6_000)
    public static void windows_openByDayAndByNightAndSpreadOverTheDesks(final ClientTestContext ctx) {
        atTheMachine(ctx, "windows");
        signedIn(ctx);
        ctx.then(SETTLE, () -> DesktopScreen.requestOpen(NETWORK))
                .thenWaitUntil(() -> window(ctx, NETWORK) != null, WAIT, "the Network to open")
                .thenScreenshot(LOOK_WAIT, "network")
                .then(SETTLE, () -> DesktopScreen.requestOpen(FILES))
                .thenWaitUntil(() -> window(ctx, FILES) != null, WAIT, "Files to open")
                .then(SETTLE, () -> DesktopScreen.requestOpen(CALCULATOR))
                .thenWaitUntil(() -> window(ctx, CALCULATOR) != null, WAIT, "the Calculator to open")
                .thenScreenshot(SETTLE * 3, "windows")
                .then(0, () -> {
                    final DesktopWindow files = window(ctx, FILES);
                    ctx.clickDesktop(new int[] {files.x() + 12, files.y() + 9});
                })
                .thenScreenshot(SETTLE, "window-menu")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(SETTLE, () -> press(ctx, "shelf.desks"))
                .thenScreenshot(SETTLE * 2, "overview")
                .then(0, () -> press(ctx, "desk.new"))
                .thenScreenshot(SETTLE * 2, "overview-second")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(SETTLE, () -> press(ctx, "status.quick"))
                .thenScreenshot(SETTLE * 2, "quick")
                // The Dark theme's.
                .then(0, () -> press(ctx, "tile.3"))
                .thenScreenshot(SETTLE * 4, "quick-night")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenScreenshot(SETTLE * 2, "windows-night");
    }

    /** A message that comes is answered in the notices, without opening its conversation. */
    @ClientTest(timeoutTicks = 6_000)
    public static void notices_answerAMessage(final ClientTestContext ctx) {
        atTheMachine(ctx, "notices");
        signedIn(ctx);
        ctx.then(SETTLE, () -> DesktopScreen.requestOpen(MESSENGER))
                .thenWaitUntil(() -> window(ctx, MESSENGER) != null, WAIT, "the Messenger to open")
                .thenScreenshot(LOOK_WAIT, "messenger")
                .thenServer(0, level -> rack(ctx, level).messengerAt(0).log().add(TestMessenger.WITH_KAI, KAI,
                        "Trains are running again. Are you coming?", level.getGameTime(), MessengerLine.Kind.SAID, 0,
                        false, null))
                .thenScreenshot(LOOK_WAIT, "notice-comes")
                .then(0, () -> press(ctx, "status.notices"))
                .thenScreenshot(SETTLE * 2, "notices")
                .then(0, () -> press(ctx, "reply"))
                .then(2, () -> ctx.type("yes, one minute"))
                .thenScreenshot(SETTLE, "notices-answer")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntilServer(level -> rack(ctx, level).messengerAt(0).log().room(TestMessenger.WITH_KAI, KAI,
                        LINES).stream().anyMatch(line -> line.text().equals("yes, one minute")), WAIT,
                        "the answer to be said", level -> "it was not");
    }

    /** The Store lists what the network's Mirror serves it, and gets it. */
    @ClientTest(timeoutTicks = 6_000)
    public static void store_getsAnAppTheMirrorServes(final ClientTestContext ctx) {
        atTheMachine(ctx, "store", true);
        signedIn(ctx);
        ctx.then(SETTLE, () -> DesktopScreen.requestOpen(STORE))
                .thenWaitUntil(() -> window(ctx, STORE) != null, WAIT, "the Store to open")
                .thenScreenshot(LOOK_WAIT, "store")
                .then(0, () -> press(ctx, "shelf.apps"))
                .then(SETTLE, () -> ctx.type("wea"))
                .thenScreenshot(SETTLE * 4, "search-store")
                .then(0, () -> press(ctx, "get"))
                .thenWaitUntilServer(level -> machine(ctx, level).console().installed().contains("jsc:weather"),
                        BOOT_WAIT, "the weather to be installed", level -> "it is not");
    }

    /** The phone carried is on the screen, worked with the mouse; what it has is beside it, and a file goes to it. */
    @ClientTest(timeoutTicks = 8_000)
    public static void yourPhone_usesThePhoneCarried(final ClientTestContext ctx) {
        atTheMachine(ctx, "phone");
        ctx.then(0, () -> ctx.give(4, new ItemStack(PortableItems.SUNSUNG_NEBULA_S10.get())))
                .thenWaitUntilServer(level -> TestWifi.pickInReachForAll(ctx.serverPlayer()), WAIT,
                        "the phone to know the Wi-Fi in reach", level -> "the access point gives no network")
                .thenServer(SETTLE, level -> {
                    picture(level, ctx, "droidix_dark");
                    picture(level, ctx, "droidix");
                });
        signedIn(ctx);
        ctx.then(SETTLE, () -> DesktopScreen.requestOpen(MESSENGER))
                .thenWaitUntil(() -> window(ctx, MESSENGER) != null, WAIT, "the Messenger to open")
                .then(LOOK_WAIT, () -> DesktopScreen.requestOpen(PHONE))
                .thenWaitUntil(() -> app(ctx) != null && app(ctx).phone() != null, WAIT, "the phone to be on screen")
                .thenScreenshot(LOOK_WAIT, "phone-locked")
                .thenWaitUntilServer(level -> held(ctx, level), WAIT, "the phone to be used from the computer",
                        level -> "its screen is closed")
                .then(0, () -> unlock(ctx))
                .thenWaitUntil(() -> !app(ctx).phone().locked(), WAIT, "a swipe up its glass to unlock it")
                .then(LOOK_WAIT, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(1, "phone")
                .then(0, () -> ctx.clickDesktop(app(ctx).point("tab.pictures")))
                .thenScreenshot(SETTLE * 2, "phone-pictures")
                .then(0, () -> ctx.clickDesktop(app(ctx).point("tab.apps")))
                .thenScreenshot(SETTLE * 2, "phone-apps")
                .then(0, () -> ctx.clickDesktop(app(ctx).point("app.clock")))
                .thenWaitUntil(() -> PortableViews.session(phoneOf(ctx)).shownName().contains("clock"), WAIT,
                        "the clock to open on the phone")
                .thenScreenshot(SETTLE * 2, "phone-clock")
                // The Messenger stands over the file: brought forward from the bar, and put away from it again.
                .then(0, () -> press(ctx, "shelf.jsc:messenger"))
                .then(SETTLE, () -> press(ctx, "shelf.jsc:messenger"))
                .then(SETTLE * 3, () -> ctx.dragDesktop(filePoint(ctx), dropPoint(ctx)))
                .thenWaitUntilServer(level -> kept(ctx, level).notebook().notes().stream().anyMatch(note ->
                        note.text().contains("64 rails")), WAIT, "the text to be a note on the phone",
                        level -> "it is not")
                .thenScreenshot(SETTLE, "phone-given")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenWaitUntilServer(level -> !held(ctx, level), WAIT, "the phone to be put down",
                        level -> "it is held up still");
    }

    /* A slide up the phone's glass, as a finger makes it. */
    private static void unlock(final ClientTestContext ctx) {
        final DesktopWindow window = Objects.requireNonNull(window(ctx, PHONE), "Your phone");
        final int x = window.x() + 52;
        ctx.dragDesktop(new int[] {x, window.y() + 160}, new int[] {x, window.y() + 70});
    }

    private static int[] dropPoint(final ClientTestContext ctx) {
        return Objects.requireNonNull(app(ctx).point("drop"), "the place files are let go");
    }

    private static int[] filePoint(final ClientTestContext ctx) {
        return Objects.requireNonNull(ctx.screen(DesktopScreen.class).filePoint("rails.txt"), "the file on the desk");
    }

    private static UUID phoneOf(final ClientTestContext ctx) {
        return Objects.requireNonNull(app(ctx).phone(), "the phone on the screen").device();
    }

    private static boolean held(final ClientTestContext ctx, final ServerLevel level) {
        final ItemStack stack = ctx.serverPlayer().getInventory().getItem(4);
        return Portables.shown(stack).closedAt() < 0L;
    }

    private static PortableState kept(final ClientTestContext ctx, final ServerLevel level) {
        return PortableDevices.get(level.getServer()).find(Portables.id(ctx.serverPlayer().getInventory().getItem(4)));
    }

    /* One of the mod's own pictures, put in the phone's gallery as its camera would have taken it. */
    private static void picture(final ServerLevel level, final ClientTestContext ctx, final String name) {
        final String path = "/assets/jsc/textures/gui/wallpaper/" + name + ".png";
        try (InputStream in = JsComputers.class.getResourceAsStream(path)) {
            final BufferedImage read = ImageIO.read(Objects.requireNonNull(in, path));
            final BufferedImage small = new BufferedImage(PortablePicture.THUMBNAIL_WIDTH,
                    PortablePicture.THUMBNAIL_HEIGHT, BufferedImage.TYPE_INT_RGB);
            final Graphics2D g = small.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(read, 0, 0, small.getWidth(), small.getHeight(), null);
            g.dispose();
            final MediaId media = MediaStore.current().orElseThrow().put(png(read), "png");
            PortableDevices.get(level.getServer()).addPicture(Portables.id(ctx.serverPlayer().getInventory()
                    .getItem(4)), media, PortablePicture.Take.picture(read.getWidth(), read.getHeight(),
                    level.getDayTime()), png(small));
        } catch (final IOException unreadable) {
            throw new IllegalStateException(unreadable);
        }
    }

    private static byte[] png(final BufferedImage picture) throws IOException {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(picture, "png", out);
        return out.toByteArray();
    }

    private static void atTheMachine(final ClientTestContext ctx, final String label) {
        atTheMachine(ctx, label, false);
    }

    /* The player at an Exa computer with Droidix that has just come up, on a network with a Messenger and people. */
    private static void atTheMachine(final ClientTestContext ctx, final String label, final boolean mirror) {
        ctx.thenBuild(0, world -> {
                    final TestPhones.Base base = TestPhones.network(world);
                    base.rack().consoleOf(0).install(Programs.MESSENGER_SERVICE.toString());
                    if (mirror) {
                        TestMirrors.across(world, TestPhones.MAINFRAME);
                    }
                    machineOf(world).togglePower();
                    world.placeMonitor(MONITOR, Direction.SOUTH, ComputingModule.EXA_MONITOR.get());
                })
                .thenWaitUntilServer(level -> rack(ctx, level).networkUuid() != null
                        && machine(ctx, level).networkUuid() != null && rack(ctx, level).unitHost(0).isRunning()
                        && !rack(ctx, level).unitHost(0).booting(), BOOT_WAIT, "the network to come up",
                        level -> "it has not")
                .thenServer(SETTLE, level -> {
                    level.setDayTime(NOON);
                    level.setWeatherParameters(12_000, 0, false, false);
                    // Named for its test: no two networks of one world go by the same name.
                    NetworkNames.name(level.getServer(), rack(ctx, level).networkUuid(), "Droidix " + label);
                    TestMessenger.here(level, TestMessenger.fill(level, rack(ctx, level),
                            ctx.serverPlayer().getGameProfile().getName()));
                    final PersonalComputerBlockEntity machine = machine(ctx, level);
                    DiskFilesystem.write(machine.systemDisk(), SystemLayout.desktopDirFor(machine.installedOs(),
                            OsRegistry.kernelOf(machine.installedOs())) + "/rails.txt", FileType.TXT,
                            "64 rails, 6 powered", Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    machine.setChanged();
                })
                .thenTeleport(SETTLE, AT_MONITOR, Direction.NORTH)
                .thenRightClick(SETTLE * 2, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.mc().getToasts().clear());
    }

    private static void signedIn(final ClientTestContext ctx) {
        ctx.then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).greeting(), WAIT, "Enter to sign in")
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), WAIT,
                        "the desk to know its apps");
    }

    /* A computer of the Exa with Droidix on its disk, still off. */
    private static PersonalComputerBlockEntity machineOf(final TestWorldBuilder world) {
        world.setBlock(MACHINE, ComputingModule.EXA_PERSONAL_COMPUTER.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
        final PersonalComputerBlockEntity machine = world.blockEntity(MACHINE, PersonalComputerBlockEntity.class);
        final Item board = ExaBoards.MOTHERBOARD_ATX_EXA_1954.get();
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        for (int n = 0; n < Math.min(MODULES, EraParts.board(board).ramSlots()); n++) {
            hardware.setStackInSlot(map.ramSlot(n), new ItemStack(EraParts.ramFor(board)));
        }
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(HardwareEra.EXA)));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(EraParts.diskFor(HardwareEra.EXA)));
        hardware.setStackInSlot(map.pcieStart(), new ItemStack(EraParts.cardFor(board, GpuSpec.class)));
        // The Exa has no stock cooler of its own: its desks carry the Advanced's on.
        hardware.setStackInSlot(map.coolerStart(), new ItemStack(EraParts.coolerFor(HardwareEra.ADVANCED)));
        if (!machine.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "droidix"))) {
            throw new IllegalStateException("Droidix does not go on the machine");
        }
        machine.setSystemWelcome(machine.systemWelcome().met());
        machine.setChanged();
        return machine;
    }

    private static void press(final ClientTestContext ctx, final String id) {
        final int[] at = ctx.screen(DesktopScreen.class).droidixPoint(id);
        ctx.assertTrue(at != null, "Droidix shows " + id);
        ctx.clickDesktop(at);
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx, final String key) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(key);
    }

    @Nullable
    private static YourPhoneApp app(final ClientTestContext ctx) {
        final DesktopWindow window = window(ctx, PHONE);
        return window != null && window.app() instanceof YourPhoneApp app ? app : null;
    }

    private static PersonalComputerBlockEntity machine(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(MACHINE, PersonalComputerBlockEntity.class);
    }

    private static ServerRackBlockEntity rack(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(TestPhones.RACK, ServerRackBlockEntity.class);
    }
}
