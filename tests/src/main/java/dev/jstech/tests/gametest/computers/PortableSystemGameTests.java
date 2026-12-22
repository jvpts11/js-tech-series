/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.PortableItems;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileLock;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableLock;
import dev.jstech.computers.portable.PortableSystem;
import dev.jstech.computers.portable.PortableTimes;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestPhones;
import java.util.List;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A portable's own system (computers/docs/design/wireless.md): its settings are kept by the server, its lock is
 * checked there and holds out whoever does not know it, its Clock rings by the world's time, its battery is spent by
 * what it does, its apps are moved and deleted, and it is erased only once what it holds is out of it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PortableSystemGameTests {

    private static final String ARENA = "empty";
    private static final int HOUR = 60;

    private PortableSystemGameTests() {
    }

    @GameTest(template = ARENA)
    public static void settings_areKeptWithinTheirEnds(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "settings-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.SUNSUNG_NEBULA_S10.get());
        TestPhones.act(player, phone, Action.SET, MobileSetting.BRIGHTNESS.serializedName(), "", 400L);
        TestPhones.act(player, phone, Action.SET, MobileSetting.DARK_MODE.serializedName(), "", 1L);
        TestPhones.act(player, phone, Action.SET, "no such setting", "", 1L);
        helper.assertValueEqual(TestPhones.state(player, phone).settings().value(MobileSetting.BRIGHTNESS), 100,
                "brought to its most");
        helper.assertTrue(TestPhones.state(player, phone).settings().on(MobileSetting.DARK_MODE), "dark mode is on");
        helper.succeed();
    }

    /** The first to carry it on is its owner; its lock holds others out and lets its owner back in. */
    @GameTest(template = ARENA)
    public static void lock_holdsOutWhoDoesNotKnowItAndLetsItsOwnerBackIn(final GameTestHelper helper) {
        final ServerPlayer owner = TestPhones.player(helper, "lock-owner");
        final ItemStack phone = TestPhones.hold(owner, PortableItems.QPHONE_X.get());
        helper.assertTrue(TestPhones.state(owner, phone).belongsTo(owner.getUUID()), "who carried it first owns it");
        TestPhones.act(owner, phone, Action.SET_LOCK, MobileLock.DIGITS_6.serializedName(), "\n123456", 0L);
        helper.assertTrue(TestPhones.state(owner, phone).lock().asks(), "it asks for six digits now");
        TestPhones.act(owner, phone, Action.LOCK, "", "", 0L);

        final ServerPlayer finder = TestPhones.player(helper, "lock-finder");
        finder.setItemInHand(InteractionHand.MAIN_HAND, phone);
        owner.getInventory().clearContent();
        TestPhones.act(finder, phone, Action.SET, MobileSetting.BRIGHTNESS.serializedName(), "", 10L);
        helper.assertValueEqual(TestPhones.state(finder, phone).settings().value(MobileSetting.BRIGHTNESS),
                MobileSetting.BRIGHTNESS.factory(), "locked, nothing else on it answers");
        for (int n = 0; n < PortableLock.TRIES; n++) {
            TestPhones.act(finder, phone, Action.OPEN_LOCK, "", "000000", 0L);
        }
        helper.assertTrue(Portables.shown(phone).locked(), "a wrong code opens nothing");
        TestPhones.act(finder, phone, Action.OPEN_LOCK, "", "123456", 0L);
        helper.assertTrue(Portables.shown(phone).locked(), "after five wrong ones even the right one waits");
        TestPhones.act(finder, phone, Action.FORGOT_LOCK, "", "", 0L);
        helper.assertTrue(Portables.shown(phone).locked(), "nobody but its owner says they forgot it");

        owner.setItemInHand(InteractionHand.MAIN_HAND, phone);
        finder.getInventory().clearContent();
        TestPhones.act(owner, phone, Action.FORGOT_LOCK, "", "", 0L);
        helper.assertTrue(!Portables.shown(phone).locked() && !TestPhones.state(owner, phone).lock().asks(),
                "its owner is let in, and the lock is off");
        helper.succeed();
    }

    /** The right code lets go, and a lock that asks is changed only by who knows it. */
    @GameTest(template = ARENA)
    public static void lock_isOpenedAndChangedByItsCode(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "lock-code");
        final ItemStack phone = TestPhones.hold(player, PortableItems.HIGHTIDE_WAVE.get());
        TestPhones.act(player, phone, Action.SET_LOCK, MobileLock.PATTERN.serializedName(), "\n14789", 0L);
        TestPhones.act(player, phone, Action.SET_LOCK, MobileLock.NONE.serializedName(), "1236\n", 0L);
        helper.assertTrue(TestPhones.state(player, phone).lock().kind() == MobileLock.PATTERN,
                "a wrong pattern changes nothing");
        TestPhones.act(player, phone, Action.LOCK, "", "", 0L);
        TestPhones.act(player, phone, Action.OPEN_LOCK, "", "14789", 0L);
        helper.assertTrue(!Portables.shown(phone).locked(), "the right one lets go");
        TestPhones.act(player, phone, Action.SET_LOCK, MobileLock.NONE.serializedName(), "14789\n", 0L);
        helper.assertTrue(!TestPhones.state(player, phone).lock().asks(), "and takes it off");
        helper.succeed();
    }

    /** An alarm is set by its minute of the day, turned off and deleted; one that names no minute is not set. */
    @GameTest(template = ARENA)
    public static void clock_keepsTheAlarmsItIsGiven(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "clock-alarm");
        final ItemStack phone = TestPhones.hold(player, PortableItems.QPHONE_5.get());
        final int now = PortableTimes.minuteOf(helper.getLevel().getDayTime());
        TestPhones.act(player, phone, Action.ALARM_SET, "Harvest", now + " 0", -1L);
        TestPhones.act(player, phone, Action.ALARM_SET, "Later", (now + 5 * HOUR) % PortableTimes.MINUTES_A_DAY
                + " 0", -1L);
        TestPhones.act(player, phone, Action.ALARM_SET, "nonsense", "seven", -1L);
        final List<PortableTimes.Alarm> set = TestPhones.state(player, phone).times().alarms();
        helper.assertValueEqual(set.size(), 2, "the two that name a minute");
        final PortableTimes.Alarm later = set.stream().filter(alarm -> "Later".equals(alarm.label())).findFirst()
                .orElseThrow();
        TestPhones.act(player, phone, Action.ALARM_TURN, "off", "", later.number());
        helper.assertTrue(TestPhones.state(player, phone).times().alarms().stream().anyMatch(alarm ->
                alarm.number() == later.number() && !alarm.on()), "switched off, it is kept");
        TestPhones.act(player, phone, Action.ALARM_DELETE, "", "", later.number());
        helper.assertValueEqual(TestPhones.state(player, phone).times().alarms().size(), 1, "deleted, it is gone");
        final PortableTimes again = PortableTimes.read(TestPhones.state(player, phone).times().written());
        helper.assertTrue(again.alarms().equals(TestPhones.state(player, phone).times().alarms()),
                "what is saved reads back the same");
        helper.succeed();
    }

    /** An alarm rings once as its minute of the world's day comes, and one that rings once is off from then on. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void clock_alarmRingsOnceAsItsMinuteComes(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "clock-rings");
        final ItemStack phone = TestPhones.hold(player, PortableItems.QPHONE_5.get());
        final UUID id = Portables.id(phone);
        final PortableDevices devices = PortableDevices.get(player.server);
        final int now = PortableTimes.minuteOf(helper.getLevel().getDayTime());
        TestPhones.act(player, phone, Action.ALARM_SET, "Soon", (now + 2) % PortableTimes.MINUTES_A_DAY + " 0", -1L);
        TestPhones.act(player, phone, Action.ALARM_SET, "Daily", (now + 2) % PortableTimes.MINUTES_A_DAY + " 1", -1L);
        TestPhones.act(player, phone, Action.ALARM_SET, "Gone by", Math.floorMod(now - 5,
                PortableTimes.MINUTES_A_DAY) + " 1", -1L);
        PortableSystem.ring(helper.getLevel(), devices, id, devices.find(id));
        helper.assertTrue(devices.find(id).alerts().isEmpty(), "nothing rings before its minute");
        helper.startSequence()
                .thenExecuteFor(80, () -> PortableSystem.ring(helper.getLevel(), devices, id, devices.find(id)))
                .thenExecute(() -> {
                    final List<String> rang = devices.find(id).alerts().stream()
                            .map(alert -> alert.title().english()).sorted().toList();
                    helper.assertTrue(rang.equals(List.of("Daily", "Soon")), "each rang once; got " + rang);
                    helper.assertTrue(devices.find(id).times().alarms().stream()
                            .allMatch(alarm -> alarm.on() == alarm.daily()), "only the daily ones are still on");
                })
                .thenSucceed();
    }

    /** A timer runs by the game's ticks, stands still while paused, and is told once it ran out. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void clock_timerRunsOutAndIsTold(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "clock-timer");
        final ItemStack phone = TestPhones.hold(player, PortableItems.HIGHTIDE_POCKET.get());
        final UUID id = Portables.id(phone);
        final PortableDevices devices = PortableDevices.get(player.server);
        TestPhones.act(player, phone, Action.TIMER_START, "", "", 30L);
        TestPhones.act(player, phone, Action.STOPWATCH, "", "", 0L);
        TestPhones.act(player, phone, Action.TIMER_PAUSE, "", "", 0L);
        helper.startSequence()
                .thenExecuteAfter(20, () -> {
                    helper.assertValueEqual(devices.find(id).times().timerLeft(helper.getLevel().getGameTime()), 30L,
                            "paused, it stands still");
                    TestPhones.act(player, phone, Action.TIMER_PAUSE, "", "", 0L);
                    TestPhones.act(player, phone, Action.LAP, "", "", 0L);
                    helper.assertValueEqual(devices.find(id).times().laps().size(), 1, "the stopwatch kept a lap");
                })
                .thenExecuteAfter(40, () -> {
                    PortableSystem.ring(helper.getLevel(), devices, id, devices.find(id));
                    helper.assertTrue(devices.find(id).alerts().stream().anyMatch(alert ->
                            MobileApp.CLOCK.serializedName().equals(alert.app())), "it says it ran out");
                })
                .thenSucceed();
    }

    /** A brighter screen spends more, saving power less, and what is spent is counted for the app on the screen. */
    @GameTest(template = ARENA)
    public static void battery_isSpentByWhatTheDeviceDoes(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "battery-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.QPHONE_X.get());
        TestPhones.act(player, phone, Action.RAISED, "", "", 0L);
        TestPhones.act(player, phone, Action.SHOWN, "APP:maps", "", 0L);
        final int easy = drawn(player, phone);
        TestPhones.act(player, phone, Action.SET, MobileSetting.BRIGHTNESS.serializedName(), "", 100L);
        final int bright = drawn(player, phone);
        TestPhones.act(player, phone, Action.SET, MobileSetting.LOW_POWER.serializedName(), "", 1L);
        final int saving = drawn(player, phone);
        helper.assertTrue(bright > easy && saving < bright, "bright " + bright + ", as it comes " + easy
                + ", saving power " + saving);
        helper.assertTrue(TestPhones.state(player, phone).use().shares().stream().anyMatch(share ->
                share.app().equals(MobileApp.MAPS.serializedName())), "Maps is told what it spent");
        helper.succeed();
    }

    /** An app from the store is deleted; one from the factory stays; the icons keep the order they were put in. */
    @GameTest(template = ARENA)
    public static void home_isRearrangedAndItsAppsDeleted(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "home-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.QPHONE_5.get());
        PortableDevices.get(player.server).install(Portables.id(phone), MobileApp.MESSENGER);
        TestPhones.act(player, phone, Action.UNINSTALL, MobileApp.MESSENGER.serializedName(), "", 0L);
        TestPhones.act(player, phone, Action.UNINSTALL, MobileApp.NETWORK.serializedName(), "", 0L);
        helper.assertFalse(TestPhones.state(player, phone).installed().contains(MobileApp.MESSENGER), "deleted");
        helper.assertTrue(TestPhones.state(player, phone).installed().contains(MobileApp.NETWORK),
                "the factory's stay");
        TestPhones.act(player, phone, Action.ARRANGE, "", "maps,camera,network", 0L);
        helper.assertTrue(TestPhones.state(player, phone).settings().order().subList(0, 3)
                .equals(List.of("maps", "camera", "network")), "in the order they were put; got "
                + TestPhones.state(player, phone).settings().order());
        helper.succeed();
    }

    /** Erasing refuses while the device holds items of the network, and then leaves it as it came. */
    @GameTest(template = ARENA)
    public static void erase_refusesWhileItHoldsItemsThenLeavesItAsItCame(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "erase-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.QPHONE_5.get());
        final UUID id = Portables.id(phone);
        final PortableDevices devices = PortableDevices.get(player.server);
        final StorageKey iron = StorageKey.of(Items.IRON_INGOT);
        devices.insert(id, iron, 5L);
        TestPhones.act(player, phone, Action.SET, MobileSetting.BRIGHTNESS.serializedName(), "", 90L);
        TestPhones.act(player, phone, Action.ERASE, "", "", 0L);
        helper.assertValueEqual(devices.find(id).stored().getOrDefault(iron, 0L), 5L, "its items keep it whole");
        helper.assertTrue(PortableSystem.whyNotErased(helper.getLevel(), devices.find(id))
                == PortableSystem.Keeps.ITEMS, "and it says so");
        devices.extract(id, iron, 5L);
        TestPhones.act(player, phone, Action.ERASE, "", "", 0L);
        helper.assertValueEqual(devices.of(id, PortableItems.QPHONE_5.get().model()).settings()
                .value(MobileSetting.BRIGHTNESS), MobileSetting.BRIGHTNESS.factory(), "erased, it is as it came");
        helper.succeed();
    }

    private static int drawn(final ServerPlayer player, final ItemStack phone) {
        final PortableDevices devices = PortableDevices.get(player.server);
        final UUID id = Portables.id(phone);
        return PortableSystem.draw(devices, id, devices.find(id), Portables.shown(phone), 1_000);
    }
}
