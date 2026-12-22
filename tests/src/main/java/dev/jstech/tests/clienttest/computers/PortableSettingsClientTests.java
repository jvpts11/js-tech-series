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
import dev.jstech.computers.client.portable.ClockState;
import dev.jstech.computers.client.portable.MobileCanvas;
import dev.jstech.computers.client.portable.MobilePage;
import dev.jstech.computers.client.portable.MobileSession;
import dev.jstech.computers.client.portable.MobileTap;
import dev.jstech.computers.client.portable.PortableApps;
import dev.jstech.computers.client.portable.PortableScreen;
import dev.jstech.computers.client.portable.PortableViews;
import dev.jstech.computers.client.portable.SettingsPage;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileLock;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableBoot;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWifi;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The portables' settings, locks and daily apps (computers/docs/design/wireless.md), in each family's look: the pages
 * of the settings, a passcode and a pattern set and asked for, the Clock, the Calculator and the Weather, the control
 * centre, the quick settings, the drawer, the apps last open and the home's icons being moved.
 */
public final class PortableSettingsClientTests {

    private static final int SETTLE = 6;
    private static final int DATA = 40;
    private static final int WAIT = 200;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos ACCESS_POINT = new BlockPos(5, 2, 2);
    private static final BlockPos PLAYER = new BlockPos(5, 2, 8);

    private PortableSettingsClientTests() {
    }

    /** The settings' pages of a qPhone X, a Nebula S10 and a Hightide Pocket Pro, each in its family's look. */
    @ClientTest(timeoutTicks = 4800)
    public static void settings_ofEachFamily(final ClientTestContext ctx) {
        start(ctx, List.of(PortableItems.QPHONE_X.get(), PortableItems.SUNSUNG_NEBULA_S10.get(),
                PortableItems.HIGHTIDE_POCKET_PRO.get()));
        final List<SettingsPage> pages = List.of(SettingsPage.DISPLAY, SettingsPage.LOCK, SettingsPage.BATTERY,
                SettingsPage.STORAGE, SettingsPage.ABOUT, SettingsPage.ERASE);
        final String[] names = {"qphone_x", "s10", "pocket"};
        for (int slot = 0; slot < names.length; slot++) {
            raise(ctx, slot);
            open(ctx, MobileApp.SETTINGS).thenScreenshot(DATA, names[slot] + "_settings");
            for (final SettingsPage page : pages) {
                ctx.then(0, () -> session(ctx).settings().open(page))
                        .thenScreenshot(DATA, names[slot] + "_" + page.name().toLowerCase(Locale.ROOT))
                        .then(0, () -> tap(ctx, MobileTap.BACK));
            }
            put(ctx);
        }
        // Dark mode turns the S10's pages dark, and seven taps on its build number bring Developer options.
        raise(ctx, 1);
        ctx.then(0, () -> set(ctx, MobileSetting.DARK_MODE, 1));
        open(ctx, MobileApp.SETTINGS).thenScreenshot(DATA, "s10_dark")
                .then(0, () -> set(ctx, MobileSetting.DEVELOPER, 1))
                .then(0, () -> session(ctx).settings().open(SettingsPage.DEVELOPER))
                .thenScreenshot(DATA, "s10_developer");
        put(ctx);
    }

    /**
     * A qPhone X given a passcode asks for it on its lock: a wrong one leaves it locked, its server refusing what is
     * done on it, and the right one lets it go. A Nebula S10 asks for its pattern the same way.
     */
    @ClientTest(timeoutTicks = 3200)
    public static void lock_asksForItsSecret(final ClientTestContext ctx) {
        start(ctx, List.of(PortableItems.QPHONE_X.get(), PortableItems.SUNSUNG_NEBULA_S10.get()));
        raise(ctx, 0);
        open(ctx, MobileApp.SETTINGS)
                .then(SETTLE, () -> session(ctx).settings().setLock(MobileLock.DIGITS_4, MobileLock.NONE))
                .thenScreenshot(SETTLE, "qphone_x_new_passcode")
                .then(0, () -> type(ctx, "2580"))
                .then(SETTLE, () -> type(ctx, "2580"))
                .thenWaitUntil(() -> PortableViews.setup(device(ctx)).lock() == MobileLock.DIGITS_4, WAIT,
                        "the passcode set")
                .then(0, () -> session(ctx).lock(PacketDistributor::sendToServer))
                .then(SETTLE, () -> tap(ctx, MobileTap.UNLOCK))
                .thenScreenshot(SETTLE, "qphone_x_passcode")
                .then(0, () -> type(ctx, "1111"))
                .thenWaitUntil(() -> !session(ctx).pad().waiting(), WAIT, "the wrong passcode answered")
                .then(SETTLE, () -> PacketDistributor.sendToServer(
                        PortableActionPayload.named(device(ctx), Action.SHOWN, "HOME")))
                .thenAssert(SETTLE, () -> session(ctx).page() == MobilePage.LOCK
                        && Portables.shown(ctx.player().getMainHandItem()).locked(),
                        "a wrong passcode leaves it locked, on its server too")
                .then(0, () -> type(ctx, "2580"))
                .thenWaitUntil(() -> session(ctx).page() == MobilePage.APP, WAIT,
                        "the right passcode to let it go onto the settings it was on");
        put(ctx);
        raise(ctx, 1);
        ctx.thenServer(SETTLE, level -> PortableDevices.get(level.getServer()).setLock(device(ctx), MobileLock.PATTERN,
                        "12357"))
                .thenWaitUntil(() -> PortableViews.setup(device(ctx)).lock() == MobileLock.PATTERN, WAIT,
                        "the pattern set")
                .then(0, () -> session(ctx).lock(PacketDistributor::sendToServer))
                .then(SETTLE, () -> tap(ctx, MobileTap.UNLOCK))
                .then(SETTLE, () -> draw(ctx, "123", false))
                .thenScreenshot(SETTLE, "s10_pattern")
                .then(0, () -> draw(ctx, "12357", true))
                .thenWaitUntil(() -> session(ctx).page() != MobilePage.LOCK, WAIT, "the pattern to let it go");
        put(ctx);
    }

    /** The Clock, the Calculator and the Weather of each family, an alarm written and rung by the world's clock. */
    @ClientTest(timeoutTicks = 4800)
    public static void dailyApps_ofEachFamily(final ClientTestContext ctx) {
        start(ctx, List.of(PortableItems.QPHONE_X.get(), PortableItems.SUNSUNG_NEBULA_S10.get(),
                PortableItems.HIGHTIDE_POCKET_PRO.get()));
        final String[] names = {"qphone_x", "s10", "pocket"};
        for (int slot = 0; slot < names.length; slot++) {
            final String name = names[slot];
            raise(ctx, slot);
            ctx.thenServer(0, level -> PortableDevices.get(level.getServer()).install(device(ctx), MobileApp.WEATHER));
            open(ctx, MobileApp.CLOCK)
                    .then(0, () -> alarm(ctx, "Sunrise", "360 1"))
                    .then(0, () -> alarm(ctx, "Harvest the wheat", "780 0"))
                    .then(0, () -> alarm(ctx, "Sunset, back to base", "1080 1"))
                    .thenWaitUntil(() -> PortableViews.setup(device(ctx)).times().alarms().size() == 3, WAIT,
                            "the three alarms kept")
                    .thenScreenshot(SETTLE, name + "_clock")
                    .then(0, () -> session(ctx).clock().add())
                    .thenScreenshot(SETTLE, name + "_new_alarm")
                    .then(0, () -> session(ctx).clock().page(ClockState.Page.STOPWATCH))
                    .then(0, () -> PacketDistributor.sendToServer(PortableActionPayload.of(device(ctx),
                            Action.STOPWATCH)))
                    .thenScreenshot(DATA, name + "_stopwatch")
                    .then(0, () -> session(ctx).clock().page(ClockState.Page.TIMER))
                    .thenScreenshot(SETTLE, name + "_timer");
            open(ctx, MobileApp.CALCULATOR)
                    .then(SETTLE, () -> type(ctx, "64*16="))
                    .thenAssert(SETTLE, () -> "1,024".equals(session(ctx).calculator().display()),
                            "sixty-four times sixteen on the calculator")
                    .thenScreenshot(SETTLE, name + "_calculator");
            open(ctx, MobileApp.WEATHER)
                    .thenWaitUntil(() -> PortableApps.weather(device(ctx)) != null, WAIT, "the weather told")
                    .thenScreenshot(SETTLE, name + "_weather");
            put(ctx);
        }
    }

    /** The control centres, the quick settings, the drawer, the apps last open and the icons being moved. */
    @ClientTest(timeoutTicks = 4800)
    public static void homes_ofEachFamily(final ClientTestContext ctx) {
        start(ctx, List.of(PortableItems.QPHONE_X.get(), PortableItems.QPHONE_5.get(),
                PortableItems.SUNSUNG_NEBULA_S10.get(), PortableItems.HIGHTIDE_WAVE.get(),
                PortableItems.QPHONE.get(), PortableItems.MOTOROLLER_LANDMARK.get(), PortableItems.QPAD_PRO.get(),
                PortableItems.SUNSUNG_NEBULA_TAB_S7.get()));
        final String[] names = {"qphone_x", "qphone_5", "s10", "wave", "qphone", "landmark", "qpad_pro", "tab_s7"};
        for (int slot = 0; slot < names.length; slot++) {
            final String name = names[slot];
            final boolean droidix = "s10".equals(name) || "wave".equals(name) || "landmark".equals(name)
                    || "tab_s7".equals(name);
            raise(ctx, slot);
            open(ctx, MobileApp.NETWORK);
            open(ctx, MobileApp.SETTINGS);
            open(ctx, MobileApp.CLOCK)
                    .then(SETTLE, () -> tap(ctx, MobileTap.HOME))
                    .thenScreenshot(SETTLE, name + "_home")
                    .then(0, () -> tap(ctx, droidix ? MobileTap.ALERTS : MobileTap.CONTROL))
                    .thenScreenshot(DATA, name + (droidix ? "_shade" : "_control"))
                    .then(0, () -> tap(ctx, MobileTap.HOME))
                    .then(0, () -> tap(ctx, MobileTap.SWITCHER))
                    .thenScreenshot(SETTLE, name + "_switcher")
                    .then(0, () -> tap(ctx, droidix ? MobileTap.PROGRAMS : MobileTap.STORE))
                    .thenScreenshot(SETTLE, name + (droidix ? "_drawer" : "_store"))
                    .then(0, () -> tap(ctx, MobileTap.HOME))
                    .then(0, () -> session(ctx).home().rearrange(true))
                    .thenScreenshot(SETTLE, name + "_moving_icons")
                    .then(0, () -> session(ctx).home().rearrange(false));
            put(ctx);
        }
    }

    /* The network, the player with {@code devices} in their hotbar, each knowing the Wi-Fi in reach, and no motion. */
    private static void start(final ClientTestContext ctx, final List<Item> devices) {
        ctx.thenBuild(0, PortableSettingsClientTests::build)
                .thenTeleport(SETTLE, PLAYER, Direction.NORTH)
                .then(0, () -> {
                    for (int slot = 0; slot < devices.size(); slot++) {
                        ctx.give(slot, new ItemStack(devices.get(slot)));
                    }
                })
                .thenWaitUntilServer(level -> TestWifi.pickInReachForAll(ctx.serverPlayer()), WAIT,
                        "every device to know the Wi-Fi in reach", level -> "the access point gives no network")
                .then(0, () -> MotionClock.setReduced(true));
    }

    /* A running Mainframe, a router onto the access line, and an access point at its end. */
    private static void build(final TestWorldBuilder world) {
        world.placeRunningMainframe(MAINFRAME);
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        world.setBlock(ACCESS_POINT, ComputingModule.TRANSITION_ACCESS_POINT.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
    }

    /* Takes the device in the hotbar's slot {@code slot}, waits for its start and holds it up, unlocked. */
    private static void raise(final ClientTestContext ctx, final int slot) {
        ctx.then(0, () -> ctx.selectHotbar(slot))
                .thenWaitUntil(() -> ready(ctx), WAIT, "the device to finish its start")
                .then(2, () -> Objects.requireNonNull(ctx.mc().gameMode, "no game mode")
                        .useItem(ctx.player(), InteractionHand.MAIN_HAND))
                .thenAwaitScreen(PortableScreen.class, WAIT)
                .then(SETTLE, () -> tap(ctx, MobileTap.UNLOCK));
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

    private static void set(final ClientTestContext ctx, final MobileSetting setting, final long value) {
        PacketDistributor.sendToServer(PortableActionPayload.numbered(device(ctx), Action.SET, setting.serializedName(),
                value));
    }

    private static void alarm(final ClientTestContext ctx, final String label, final String when) {
        PacketDistributor.sendToServer(PortableActionPayload.texted(device(ctx), Action.ALARM_SET, label, when, -1L));
    }

    private static void type(final ClientTestContext ctx, final String letters) {
        for (final char letter : letters.toCharArray()) {
            ctx.screen(PortableScreen.class).charTyped(letter, 0);
        }
    }

    /* Draws the pattern through {@code dots} with the mouse over the pattern's own place, and lets go of it or not. */
    private static void draw(final ClientTestContext ctx, final String dots, final boolean letGo) {
        final PortableScreen screen = ctx.screen(PortableScreen.class);
        final MobileCanvas.Press place = screen.presses().stream()
                .filter(press -> press.tap().action() == MobileTap.Action.DRAG).findFirst().orElseThrow();
        // The dots stand eighteen pixels in from the place's edges, sixty-four from the first to the last.
        final double side = place.w() - 36.0;
        boolean down = false;
        double x = 0.0;
        double y = 0.0;
        for (final char dot : dots.toCharArray()) {
            final int n = dot - '1';
            x = screen.guiX(place.x() + 18.0 + n % 3 * side / 2.0);
            y = screen.guiY(place.y() + 18.0 + n / 3 * side / 2.0);
            if (down) {
                screen.mouseDragged(x, y, 0, 0.0, 0.0);
            } else {
                screen.mouseClicked(x, y, 0);
                down = true;
            }
        }
        if (letGo) {
            screen.mouseReleased(x, y, 0);
        }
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
}
