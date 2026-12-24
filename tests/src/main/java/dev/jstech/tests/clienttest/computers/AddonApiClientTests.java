/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.api.client.DesktopNotifications;
import dev.jstech.computers.api.client.DesktopPictures;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.ShellApp;
import dev.jstech.computers.client.os.ShellViews;
import dev.jstech.computers.client.portable.MobileTap;
import dev.jstech.computers.client.portable.PortableViews;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.tests.TestAddon;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.clienttest.TestAddonClient;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestPhones;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * What an add-on made on the public API draws: its computer and devices standing in the world beside this mod's; on a
 * desktop, its program over the whole terminal, its icon in the tray, its notice and its wallpaper, and the picture it
 * takes of it all; its app on a telephone; and its answers in Autopilot.
 */
public final class AddonApiClientTests {

    private static final int SETTLE = 6;
    private static final int WAIT = 400;
    private static final int BOOT_WAIT = 2_400;
    private static final int PICTURE_WIDTH = 400;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos AT_MONITOR = new BlockPos(8, 2, 2);
    private static final String TERMINAL = "Megashell";
    /* What the probe is asked, longer than any path the machine names things by. */
    private static final String ASKED = "hello" + " and hello again".repeat(16);

    private AddonApiClientTests() {
    }

    /** The add-on's computer, printer, scanner, monitor and Mainframe module, each drawn. */
    @ClientTest(timeoutTicks = 1200)
    public static void blocks_standInTheWorldDrawn(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    facing(world, new BlockPos(2, 2, 2), TestAddon.COMPUTER.get());
                    facing(world, new BlockPos(4, 2, 2), TestAddon.PRINTER.get());
                    facing(world, new BlockPos(6, 2, 2), TestAddon.SCANNER.get());
                    world.placeMonitor(new BlockPos(8, 2, 2), Direction.NORTH, TestAddon.MONITOR.get());
                    facing(world, new BlockPos(11, 2, 2), TestAddon.MODULE.get());
                })
                .thenTeleport(SETTLE, new BlockPos(6, 2, 8), Direction.NORTH)
                .thenAwaitLandDrawn(WAIT)
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "addon-blocks");
    }

    /** At a desktop on the add-on's own monitor: the terminal's glass, the tray, a notice and a picture of it all. */
    @ClientTest(timeoutTicks = 6000)
    public static void desktop_showsWhatTheAddOnBringsIt(final ClientTestContext ctx) {
        final AtomicReference<byte[]> picture = new AtomicReference<>();
        atTheDesktop(ctx)
                .then(0, () -> TestAddonClient.TRAY.set(true))
                .thenScreenshot(SETTLE, "addon-tray")
                .then(0, () -> DesktopSteps.launch(ctx, TERMINAL))
                .thenWaitUntil(() -> DesktopSteps.app(ctx, TERMINAL, ShellApp.class) != null, WAIT,
                        "the terminal to open", () -> ctx.screen(DesktopScreen.class).launcherLabels().toString())
                // A machine that names a program where nobody typed anything is not obeyed.
                .then(SETTLE, () -> ShellViews.accept(new DesktopShellOutputPayload(false, false, "", List.of(),
                        TestAddon.PROBE.toString(), TestAddon.PROBE.toString(), 0)))
                .thenAssert(SETTLE * 5, () -> TestAddonClient.TERMINAL.get() == null && !shell(ctx).editing(),
                        "with no line typed, the terminal is given to no program")
                .then(SETTLE, () -> ctx.type("labprobe glass " + ASKED))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> ASKED.equals(TestAddonClient.TERMINAL.get()), WAIT,
                        "the add-on's program to take the terminal", () -> String.valueOf(
                                TestAddonClient.TERMINAL.get()))
                .thenAssert(0, () -> TestAddonClient.TYPED.get().equals("labprobe glass " + ASKED),
                        "the program is told the line its player typed")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_X))
                .thenAssert(1, () -> TestAddonClient.KEYS.get() == 1, "the program is handed the keys")
                .thenScreenshot(SETTLE, "addon-terminal")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_Q))
                .thenWaitUntil(() -> TestAddonClient.TERMINAL.get() == null, WAIT, "Q to give the terminal back")
                // What the program said as it ended stands over the prompt, which is this window's own again.
                .thenWaitUntil(() -> shell(ctx).promptShown().startsWith("PS "), WAIT, "the window's own prompt",
                        () -> shell(ctx).promptShown())
                .thenAssert(0, () -> shell(ctx).scrollbackText().contains("the probe took 2 keys"),
                        "what the program left on the terminal")
                .then(SETTLE, () -> DesktopNotifications.show(host(ctx), Component.literal("Lab Probe"),
                        Component.literal("Samples ready"), Component.literal("Forty-two of them."), TestAddon.PROBE))
                .thenScreenshot(SETTLE, "addon-notice")
                .then(0, () -> {
                    ctx.assertTrue(DesktopPictures.take(host(ctx), PICTURE_WIDTH, picture::set),
                            "a picture of the desktop is taken");
                    ctx.assertTrue(!DesktopPictures.take(host(ctx), PICTURE_WIDTH, picture::set), "one at a time");
                    ctx.assertTrue(!DesktopPictures.take(IHostAddress.of(ctx.abs(COMPUTER).above(9)), PICTURE_WIDTH,
                            picture::set), "and none of a computer that is not in front of the player");
                })
                .thenWaitUntil(() -> picture.get() != null, WAIT, "the picture to come")
                .then(0, () -> check(ctx, picture.get()))
                .then(0, () -> TestAddonClient.TRAY.set(false));
    }

    /** The add-on's app is in the telephone's store, goes on it, and draws its page with the system's own pieces. */
    @ClientTest(timeoutTicks = 4000)
    public static void phone_runsTheAddOnsApp(final ClientTestContext ctx) {
        final String id = TestAddon.PHONE_APP.toString();
        ctx.thenBuild(0, world -> {
                    TestPhones.network(world);
                    world.placeRunningPersonalComputer(TestPhones.COMPUTER);
                })
                .thenTeleport(SETTLE, new BlockPos(5, 2, 8), Direction.NORTH)
                .thenWaitUntilServer(level -> mirror(ctx, level).networkUuid() != null, WAIT,
                        "the computer to be on the network", level -> "it is on none")
                // The stores' apps come from the network's Mirror, an add-on's as the players'.
                .thenServer(0, level -> TestMirrors.whole(mirror(ctx, level)));
        PhoneSteps.give(ctx, List.<PortableItem>of(PortableItems.QPHONE_X.get()));
        PhoneSteps.raise(ctx, 0)
                .then(SETTLE, () -> PacketDistributor.sendToServer(PortableActionPayload.numbered(
                        PhoneSteps.device(ctx), Action.OWN_INSTALL, id, 0L)))
                .thenWaitUntil(() -> PortableViews.of(PhoneSteps.device(ctx)).own().stream()
                        .anyMatch(own -> own.card().id().equals(id)), WAIT, "the app to be on the device")
                .thenScreenshot(SETTLE, "addon-phone-home")
                .then(0, () -> PhoneSteps.tap(ctx, MobileTap.openOwn(id)))
                .thenScreenshot(SETTLE * 4, "addon-phone-app");
        PhoneSteps.put(ctx);
    }

    /** What Autopilot has no command for, the add-on answers in its pane. */
    @ClientTest(timeoutTicks = 6000)
    public static void autopilot_isAnsweredByTheAddOn(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    AiFixtures.exaComputer(world, COMPUTER, ItemStack.EMPTY);
                    world.placeMonitor(MONITOR, Direction.EAST);
                });
        sit(ctx)
                .then(0, () -> TestAddonClient.ANSWERS.set(true))
                .then(SETTLE, () -> ctx.click(ctx.screen(DesktopScreen.class).startButtonX() + 30,
                        ctx.screen(DesktopScreen.class).startButtonY()))
                .then(SETTLE, () -> ctx.type("why is redstone red"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> TestAddonClient.ASKED.get().equals("why is redstone red"), WAIT,
                        "the question to reach the add-on", TestAddonClient.ASKED::get)
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "addon-autopilot")
                .then(0, () -> TestAddonClient.ANSWERS.set(false));
    }

    /* A computer with the probe on it, its desktop open on the add-on's own monitor. */
    private static ClientTestContext atTheDesktop(final ClientTestContext ctx) {
        return sit(ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity computer = world.placeRunningPersonalComputer(COMPUTER);
            computer.console().install(TestAddon.PROBE.toString());
            world.placeMonitor(MONITOR, Direction.EAST, TestAddon.MONITOR.get());
        }));
    }

    /* The player at the monitor, its computer's desktop come up. */
    private static ClientTestContext sit(final ClientTestContext ctx) {
        return ctx.thenTeleport(SETTLE, AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.mc().getToasts().clear());
    }

    /* The picture is a PNG of the glass alone, as wide as it was asked and of its own proportions. */
    private static void check(final ClientTestContext ctx, final byte[] png) {
        try (NativeImage image = NativeImage.read(new ByteArrayInputStream(png))) {
            ctx.assertTrue(image.getWidth() == PICTURE_WIDTH && image.getHeight() > PICTURE_WIDTH / 3
                            && image.getHeight() < PICTURE_WIDTH,
                    "the picture is of the glass: " + image.getWidth() + "x" + image.getHeight());
            image.writeToFile(ctx.mc().gameDirectory.toPath().resolve("screenshots").resolve("ct-addon-picture.png"));
        } catch (final IOException unreadable) {
            throw new IllegalStateException(unreadable);
        }
    }

    /* The computer that serves the network's Mirror, beside the telephone's access point. */
    private static PersonalComputerBlockEntity mirror(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(TestPhones.COMPUTER));
    }

    private static ShellApp shell(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, TERMINAL, ShellApp.class);
    }

    private static IHostAddress host(final ClientTestContext ctx) {
        return IHostAddress.of(ctx.abs(COMPUTER));
    }

    private static void facing(final TestWorldBuilder world, final BlockPos at, final Block block) {
        world.setBlock(at, block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
    }
}
