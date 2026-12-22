/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.client.portable.MobileCanvas;
import dev.jstech.computers.client.portable.MobileSession;
import dev.jstech.computers.client.portable.MobileTap;
import dev.jstech.computers.client.portable.PortableApps;
import dev.jstech.computers.client.portable.PortableScreen;
import dev.jstech.computers.client.portable.PortableViews;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableBoot;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWifi;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The portables' cameras on the player's game: a picture and a video taken with a qPhone X, aimed with the mouse free,
 * kept on the server and seen in its gallery: in its album, open out of it playing, on its side filling the glass, and
 * being cut; its screen recorded.
 */
public final class PortableCameraClientTests {

    private static final int SETTLE = 6;
    private static final int DATA = 30;
    private static final int WAIT = 400;
    private static final int LONG_WAIT = 1_200;
    /* How long a video is taken for, in ticks. */
    private static final int FILMED = 50;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos ACCESS_POINT = new BlockPos(5, 2, 2);
    private static final BlockPos PLAYER = new BlockPos(5, 2, 8);

    private PortableCameraClientTests() {
    }

    @ClientTest(timeoutTicks = 6000)
    public static void camera_takesPicturesAndVideos(final ClientTestContext ctx) {
        start(ctx);
        open(ctx, MobileApp.CAMERA)
                .thenWaitUntil(() -> PortableApps.gallery(device(ctx)) != null, WAIT, "the gallery told")
                .thenScreenshot(DATA, "photo")
                .then(0, () -> shutter(ctx))
                .thenWaitUntil(() -> pictures(ctx).size() == 1, LONG_WAIT, "the picture kept")
                .thenAssert(0, () -> pictures(ctx).getFirst().take().width() == 4_032
                        && !pictures(ctx).getFirst().take().video(), "a picture at the qPhone X's twelve megapixels")
                // The middle of its three modes is the video; its shutter aims the device, and the view turns.
                .then(0, () -> press(ctx, "video", press -> near(press.w(), 112 / 3.0F) && near(centre(press), 56)))
                .thenScreenshot(SETTLE, "video")
                .then(0, () -> shutter(ctx))
                .thenAwaitNoScreen(WAIT)
                .then(FILMED / 2, () -> ctx.player().setYRot(ctx.player().getYRot() + 25.0F))
                .thenScreenshot(FILMED / 2, "filming")
                .then(0, () -> KeyMapping.click(ctx.mc().options.keyAttack.getKey()))
                .thenWaitUntil(() -> pictures(ctx).size() == 2, LONG_WAIT, "the video kept")
                .thenAssert(0, () -> pictures(ctx).getLast().take().video()
                        && pictures(ctx).getLast().take().millis() > 1_000, "a video of more than a second")
                .then(0, () -> KeyMapping.click(ctx.mc().options.keyUse.getKey()))
                .thenAwaitScreen(PortableScreen.class, WAIT);
        open(ctx, MobileApp.GALLERY).thenScreenshot(DATA, "album")
                // The chosen one, the newest, opens out of the album.
                .then(0, () -> press(ctx, "open", press -> press.h() == 14 && press.x() > 20))
                .thenScreenshot(DATA, "viewer")
                .then(0, () -> press(ctx, "the picture", press -> press.x() == 0 && press.w() == 112
                        && press.h() > 60))
                .thenScreenshot(DATA, "wide")
                .then(0, () -> tap(ctx, MobileTap.BACK))
                .then(SETTLE, () -> press(ctx, "edit", press -> press.x() > 60 && press.h() == 16))
                .thenScreenshot(DATA, "cutting")
                .then(0, () -> tap(ctx, MobileTap.BACK))
                .then(0, () -> tap(ctx, MobileTap.BACK));
        put(ctx);
    }

    @ClientTest(timeoutTicks = 4800)
    public static void screen_isRecorded(final ClientTestContext ctx) {
        start(ctx);
        open(ctx, MobileApp.CLOCK)
                .thenWaitUntil(() -> PortableApps.gallery(device(ctx)) != null, WAIT, "the gallery told")
                .then(0, () -> tap(ctx, MobileTap.HOME))
                .then(0, () -> tap(ctx, MobileTap.CONTROL))
                .thenScreenshot(SETTLE, "recorder")
                // The recorder is the last tile, on its own under the others.
                .then(0, () -> clickLast(ctx))
                .thenScreenshot(DATA, "recording")
                .then(0, () -> tap(ctx, MobileTap.open(MobileApp.CALCULATOR)))
                .then(DATA, () -> press(ctx, "the clock", press -> press.x() == 0 && press.y() == 0
                        && press.h() == 12))
                .thenWaitUntil(() -> pictures(ctx).size() == 1, LONG_WAIT, "the recording kept")
                .thenAssert(0, () -> pictures(ctx).getFirst().take().height()
                        > pictures(ctx).getFirst().take().width(), "a video as tall as the glass is");
        open(ctx, MobileApp.GALLERY)
                .then(DATA, () -> press(ctx, "open", press -> press.h() == 14 && press.x() > 20))
                .thenScreenshot(DATA, "recorded");
        put(ctx);
    }

    /* The network, the player with a qPhone X that knows the Wi-Fi in reach, held up and unlocked, and no motion. */
    private static void start(final ClientTestContext ctx) {
        ctx.afterTest(() -> MotionClock.setReduced(true));
        ctx.thenBuild(0, PortableCameraClientTests::build)
                .thenTeleport(SETTLE, PLAYER, Direction.NORTH)
                .then(0, () -> ctx.give(0, new ItemStack(PortableItems.QPHONE_X.get())))
                .thenWaitUntilServer(level -> TestWifi.pickInReachForAll(ctx.serverPlayer()), WAIT,
                        "the device to know the Wi-Fi in reach", level -> "the access point gives no network")
                .then(0, () -> MotionClock.setReduced(true))
                .then(0, () -> ctx.selectHotbar(0))
                .thenWaitUntil(() -> ready(ctx), WAIT, "the device to finish its start")
                .thenAwaitLandDrawn(WAIT)
                .then(2, () -> Objects.requireNonNull(ctx.mc().gameMode, "no game mode")
                        .useItem(ctx.player(), InteractionHand.MAIN_HAND))
                .thenAwaitScreen(PortableScreen.class, WAIT)
                .then(SETTLE, () -> tap(ctx, MobileTap.UNLOCK));
    }

    private static void build(final TestWorldBuilder world) {
        world.placeRunningMainframe(MAINFRAME);
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        world.setBlock(ACCESS_POINT, ComputingModule.TRANSITION_ACCESS_POINT.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
    }

    private static ClientTestContext open(final ClientTestContext ctx, final MobileApp app) {
        return ctx.then(SETTLE, () -> tap(ctx, MobileTap.open(app)));
    }

    private static void put(final ClientTestContext ctx) {
        ctx.then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE)).thenAwaitNoScreen(WAIT);
    }

    private static void tap(final ClientTestContext ctx, final MobileTap tap) {
        session(ctx).tap(tap, PacketDistributor::sendToServer);
    }

    /* The camera's shutter, twenty-two pixels across in the middle of its foot. */
    private static void shutter(final ClientTestContext ctx) {
        press(ctx, "the shutter", press -> press.w() == 22 && press.h() == 22);
    }

    /* Clicks the topmost place of the screen that {@code which} picks. */
    private static void press(final ClientTestContext ctx, final String what, final IPlace which) {
        final PortableScreen screen = ctx.screen(PortableScreen.class);
        final MobileCanvas.Press press = screen.presses().stream().filter(which::is).findFirst()
                .orElseThrow(() -> new AssertionError("nothing to press for " + what + " among " + screen.presses()));
        click(screen, press);
    }

    /* Clicks the lowest tile of the control centre. */
    private static void clickLast(final ClientTestContext ctx) {
        final PortableScreen screen = ctx.screen(PortableScreen.class);
        click(screen, screen.presses().stream().filter(press -> press.tap().action() == MobileTap.Action.RUN
                && press.w() < 60).max(Comparator.comparingDouble(MobileCanvas.Press::y)).orElseThrow());
    }

    private static void click(final PortableScreen screen, final MobileCanvas.Press press) {
        final double x = screen.guiX(press.x() + press.w() / 2.0);
        final double y = screen.guiY(press.y() + press.h() / 2.0);
        screen.mouseClicked(x, y, 0);
        screen.mouseReleased(x, y, 0);
    }

    private static boolean near(final float a, final float b) {
        return Math.abs(a - b) < 1.0F;
    }

    private static float centre(final MobileCanvas.Press press) {
        return press.x() + press.w() / 2.0F;
    }

    private static List<PortableGalleryPayload.Picture> pictures(final ClientTestContext ctx) {
        final PortableGalleryPayload gallery = PortableApps.gallery(device(ctx));
        return gallery == null ? List.of() : gallery.pictures();
    }

    private static MobileSession session(final ClientTestContext ctx) {
        return PortableViews.session(device(ctx));
    }

    private static UUID device(final ClientTestContext ctx) {
        return Objects.requireNonNull(Portables.id(ctx.player().getMainHandItem()), "a device carried");
    }

    private static boolean ready(final ClientTestContext ctx) {
        final ItemStack held = ctx.player().getMainHandItem();
        return held.getItem() instanceof PortableItem && PortableBoot.stage(Portables.onSince(held),
                ctx.mc().level.getGameTime()) == PortableBoot.Stage.READY;
    }

    /* Which place of the screen is meant. */
    @FunctionalInterface
    private interface IPlace {

        boolean is(MobileCanvas.Press press);
    }
}
