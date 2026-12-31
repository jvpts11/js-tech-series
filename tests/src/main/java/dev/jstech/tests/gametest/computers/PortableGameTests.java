/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.block.ChargingDockBlock;
import dev.jstech.computers.blockentity.ChargingDockBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NodeLink;
import dev.jstech.computers.operation.payload.network.NetworkPayloads;
import dev.jstech.computers.operation.payload.network.NetworkWirelessPayload;
import dev.jstech.computers.operation.payload.network.NetworkWirelessPayloads;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.portable.AlertKind;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.computers.portable.PortableBattery;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableDocking;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableLink;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.PortableStore;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.portable.store.AppDownloads;
import dev.jstech.computers.portable.store.StoreListing;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.computers.wireless.WirelessStandard;
import dev.jstech.core.jstechseries.energy.SharedEnergy;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.ShortId;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestComputerEnergy;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestWifi;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import dev.jstech.testkit.gametest.GameTestPlayers;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The portable devices and their docks (computers/docs/design/wireless.md): a device carried takes its id, its state
 * with the apps it comes with, and switches on; it draws its battery and switches off flat; it joins the network of the
 * nearest access point that reaches its player at the older end's speed and shows on the Network Manager; its store
 * installs only while the Mirror serves; its alerts are seen and let go; and a dock of its era charges it from the
 * energy behind it, refuses another era's, and gives it back to be switched on again.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PortableGameTests {

    private static final String ARENA = "empty";
    /* The batch whose draw is on, which ComputerEnergyGameTests turns on and off round it. */
    private static final String ENERGY = TestComputerEnergy.BATCH;
    /* The chain the network meets the Mainframe by, the access point at its end, and where its player stands. */
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos ACCESS_POINT = new BlockPos(5, 2, 2);
    private static final BlockPos NEAR = new BlockPos(5, 2, 6);
    /* An inventory slot past the hotbar, in no hand. */
    private static final int OUT_OF_HAND = 20;
    private static final BlockPos DOCK = new BlockPos(3, 2, 3);
    private static final int SETTLE = 60;
    /* The game's ticks in a second, as a portable's lock times count. */
    private static final long TICKS = 20L;

    private PortableGameTests() {
    }

    /** A device carried the first time takes an id, comes full and on, with the apps its kind and era come with. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void portable_carriedTakesItsIdAndItsAppsAndSwitchesOn(final GameTestHelper helper) {
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = carry(player, PortableItems.QPHONE.get());
        final UUID id = Portables.id(phone);
        helper.assertTrue(id != null, "it takes an id");
        helper.assertTrue(Portables.isOn(phone), "and switches on");
        helper.assertValueEqual(Portables.battery(phone, PortableModel.QPHONE),
                PortableBattery.capacity(PortableModel.QPHONE), "full");
        final PortableState state = PortableDevices.get(helper.getLevel().getServer()).find(id);
        helper.assertTrue(state != null && state.installed().equals(EnumSet.of(MobileApp.NETWORK, MobileApp.ALERTS,
                        MobileApp.BROWSER, MobileApp.CAMERA, MobileApp.GALLERY, MobileApp.MAPS, MobileApp.NOTES,
                        MobileApp.MUSIC, MobileApp.CLOCK, MobileApp.CALCULATOR)),
                "a Transition smartphone comes with the network, the alerts, the browser, the camera, the gallery,"
                        + " Maps, the notes, the music player, the clock and the calculator; got "
                        + (state == null ? null : state.installed()));
        final ItemStack pda = carry(player, PortableItems.HIGHTIDE_POCKET.get());
        final PortableState pdaState = PortableDevices.get(helper.getLevel().getServer()).find(Portables.id(pda));
        helper.assertTrue(pdaState != null && pdaState.installed().equals(EnumSet.of(MobileApp.NETWORK,
                MobileApp.ALERTS, MobileApp.BROWSER, MobileApp.NOTES, MobileApp.MUSIC, MobileApp.CLOCK,
                MobileApp.CALCULATOR)),
                "a Legacy PDA has its browser, its notes, its media player, its clock and its calculator, but no"
                        + " camera, no GPS, nothing of later eras; got "
                        + (pdaState == null ? null : pdaState.installed()));
        helper.succeed();
    }

    /*
     * A device switched on draws nothing on that tick, even one where a step of drawing falls due: it has been on for
     * no time. Carried on such a tick, a new one came out a step short of full.
     */
    @GameTest(template = ARENA, timeoutTicks = 2 * Portables.DRAW_EVERY + 20)
    public static void portable_switchedOnOnADrawingTickComesFull(final GameTestHelper helper) {
        final ServerPlayer player = player(helper, NEAR);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getGameTime() % Portables.DRAW_EVERY == 0,
                        "a tick when a step of drawing falls due"))
                .thenExecute(() -> {
                    final ItemStack phone = carry(player, PortableItems.QPHONE.get());
                    helper.assertTrue(Portables.isOn(phone), "it switches on");
                    helper.assertValueEqual(Portables.battery(phone, PortableModel.QPHONE),
                            PortableBattery.capacity(PortableModel.QPHONE), "full");
                })
                .thenSucceed();
    }

    /** A device on draws its battery while carried, in steps, and switches off when it is flat. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void portable_drawsItsBatteryAndSwitchesOffFlat(final GameTestHelper helper) {
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = carry(player, PortableItems.QPHONE_5.get());
        Portables.setBattery(phone, PortableModel.QPHONE_5, PortableBattery.DRAWN_A_TICK * Portables.DRAW_EVERY);
        helper.startSequence()
                .thenExecuteFor(Portables.DRAW_EVERY + 2, () -> tick(player, phone))
                .thenExecute(() -> {
                    helper.assertValueEqual(Portables.battery(phone, PortableModel.QPHONE_5), 0, "drawn flat");
                    helper.assertFalse(Portables.isOn(phone), "and switched off");
                    tick(player, phone);
                    helper.assertFalse(Portables.isOn(phone), "a flat device stays off");
                })
                .thenSucceed();
    }

    /**
     * Carried where an access point reaches its player, a device joins that network at the older end's speed: a qPhone
     * X through a Transition access point goes at 802.11n; the Network Manager lists it as a smartphone on Wi-Fi.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void portable_joinsTheAccessPointInReachAtTheOlderSpeed(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = carry(player, PortableItems.QPHONE_X.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "the network is up"))
                .thenExecuteFor(Portables.LOOK_EVERY * 3, () -> tick(player, phone))
                .thenExecute(() -> {
                    final PortableLink link = phone.get(ComputingComponents.PORTABLE_LINK.get());
                    helper.assertTrue(link != null && link.speed() == WirelessStandard.TRANSITION
                                    && link.network().equals(ShortId.of(mainframe.networkUuid().asString()))
                                    && link.accessPoint().startsWith("AP-"),
                            "linked through the access point at 802.11n; got " + link);
                    final NetworkNodeInfo node = NetworkPayloads.collectNetworkManager(helper.getLevel(), mainframe)
                            .nodes().stream().filter(found -> found.kind() == NetworkNodeInfo.KIND_SMARTPHONE)
                            .findFirst().orElse(null);
                    final NodeLink.Wifi wifi = node == null ? null : node.link().wifi();
                    helper.assertTrue(node != null && node.online() && "qphone_x".equals(node.detail())
                                    && wifi != null && "advanced".equals(wifi.card())
                                    && "transition".equals(wifi.accessPoint()),
                            "the Network Manager lists it as a smartphone on Wi-Fi; got " + node);
                })
                .thenSucceed();
    }

    /**
     * A device joins only a Wi-Fi it was joined to, as a phone does: in reach of one it never joined, it stays off it;
     * joined from its Wi-Fi page once, it is on it, and it keeps the Wi-Fi to join by itself from then on.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void wifi_aDeviceJoinsOnlyAWifiItWasJoinedTo(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = hold(player, PortableItems.QPHONE_X.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "the network is up"))
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tickUnjoined(player, phone))
                .thenExecute(() -> {
                    helper.assertTrue(phone.get(ComputingComponents.PORTABLE_LINK.get()) == null,
                            "a Wi-Fi it never joined is not joined by itself");
                    joinWifi(helper, player, phone, mainframe, "");
                })
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tickUnjoined(player, phone))
                .thenExecute(() -> {
                    helper.assertTrue(phone.get(ComputingComponents.PORTABLE_LINK.get()) != null,
                            "joined once from its page, it is on the network");
                    helper.assertTrue(phone.getOrDefault(ComputingComponents.KNOWN_WIFI.get(), List.of()).size() == 1,
                            "and it keeps the Wi-Fi to join by itself");
                })
                .thenSucceed();
    }

    /**
     * A Wi-Fi that asks for a password is joined only with it; a device keeps the password it was given, and once the
     * network's password changes, it no longer joins by itself.
     */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void wifi_aSecuredWifiIsJoinedOnlyWithItsPassword(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = hold(player, PortableItems.QPHONE_X.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "the network is up"))
                .thenExecute(() -> {
                    NetworkWifi.set(helper.getLevel().getServer(), mainframe.networkUuid(), "Lab", "quince", true);
                    joinWifi(helper, player, phone, mainframe, "pear");
                })
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tickUnjoined(player, phone))
                .thenExecute(() -> {
                    helper.assertTrue(phone.get(ComputingComponents.PORTABLE_LINK.get()) == null
                                    && phone.getOrDefault(ComputingComponents.KNOWN_WIFI.get(), List.of()).isEmpty(),
                            "a wrong password joins nothing and is not kept");
                    joinWifi(helper, player, phone, mainframe, "quince");
                })
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tickUnjoined(player, phone))
                .thenExecute(() -> {
                    final PortableLink link = phone.get(ComputingComponents.PORTABLE_LINK.get());
                    helper.assertTrue(link != null && "Lab".equals(link.wifi()),
                            "the right password joins it, and its settings name the Wi-Fi; got " + link);
                    NetworkWifi.set(helper.getLevel().getServer(), mainframe.networkUuid(), "Lab", "apple", true);
                })
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tickUnjoined(player, phone))
                .thenExecute(() -> helper.assertTrue(phone.get(ComputingComponents.PORTABLE_LINK.get()) == null,
                        "the password changed, it no longer joins by itself"))
                .thenSucceed();
    }

    /**
     * The Network Manager's Wireless tab shows the network's Wi-Fi, named after the network until it is named, and
     * every access point of the network, where it stands and its era.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void networkWireless_showsTheWifiAndTheAccessPoints(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "the network is up"))
                .thenWaitUntil(() -> {
                    final NetworkWirelessPayload tab = NetworkWirelessPayloads.collect(helper.getLevel(), mainframe);
                    helper.assertTrue(tab != null && tab.points().size() == 1, "the access point is listed");
                    final NetworkWirelessPayload.Point point = tab.points().getFirst();
                    helper.assertTrue(point.name().startsWith("AP-")
                                    && point.pos().equals(helper.absolutePos(ACCESS_POINT))
                                    && point.era() == EraCodecs.placeOf(HardwareEra.TRANSITION),
                            "by its name, where it stands and its era; got " + point);
                    helper.assertTrue(tab.name().startsWith("Wi-Fi ") && !tab.asks(),
                            "an open Wi-Fi named after the network; got " + tab.name());
                })
                .thenSucceed();
    }

    /** Out of every access point's reach, a device is on no network and its link says so. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void portable_outOfReachHasNoLink(final GameTestHelper helper) {
        network(helper);
        final ServerPlayer player = player(helper, NEAR);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(NEAR)).add(200, 0, 0));
        final ItemStack phone = carry(player, PortableItems.QPHONE.get());
        helper.startSequence()
                .thenIdle(SETTLE)
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tick(player, phone))
                .thenExecute(() -> helper.assertTrue(phone.get(ComputingComponents.PORTABLE_LINK.get()) == null,
                        "no link out of reach"))
                .thenSucceed();
    }

    /**
     * The store installs an app the device can have only while its network's Mirror serves; a device cannot have an
     * app of a later era or of hardware it lacks.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void store_installsOnlyWhileTheMirrorServes(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = carry(player, PortableItems.QPHONE.get());
        final UUID id = Portables.id(phone);
        player.setItemInHand(InteractionHand.MAIN_HAND, phone);
        final PortableDevices devices = PortableDevices.get(helper.getLevel().getServer());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "the network is up"))
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tick(player, phone))
                .thenExecute(() -> {
                    install(helper, player, id, MobileApp.CRYPTO_WALLET);
                    helper.assertFalse(devices.find(id).installed().contains(MobileApp.CRYPTO_WALLET),
                            "no Mirror, nothing installs");
                    TestMirrors.whole(mainframe);
                })
                .thenWaitUntil(() -> helper.assertTrue(MirrorServers.serves(mainframe), "the Mirror serves"))
                .thenExecute(() -> {
                    install(helper, player, id, MobileApp.CRYPTO_WALLET);
                    install(helper, player, id, MobileApp.MESSENGER);
                    helper.assertFalse(devices.find(id).installed().contains(MobileApp.CRYPTO_WALLET),
                            "it comes over the Wi-Fi first");
                    helper.assertTrue(devices.find(id).store().downloads().find("messenger") == null,
                            "the Messenger is the Standard's");
                })
                .thenWaitUntil(() -> {
                    tick(player, phone);
                    helper.assertTrue(devices.find(id).installed().contains(MobileApp.CRYPTO_WALLET),
                            "the Crypto Wallet installs from the Transition on, once it is whole");
                })
                .thenExecute(() -> {
                    final PortableState state = devices.find(id);
                    final StoreListing wallet = StoreListing.of(MobileApp.CRYPTO_WALLET);
                    helper.assertValueEqual(state.store().version(MobileApp.CRYPTO_WALLET),
                            wallet.newest(PortableStore.day(helper.getLevel())).version(), "the version out today");
                    helper.assertTrue(state.room().apps() > 0L, "and it takes its room");
                    helper.assertTrue(state.store().downloads().isEmpty(), "nothing is left on its way");
                })
                .thenSucceed();
    }

    /** With the Mirror off, what has come of an app waits, and the rest comes once it serves again. */
    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void store_waitsForTheMirrorHalfWay(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = carry(player, PortableItems.QPHONE.get());
        final UUID id = Portables.id(phone);
        player.setItemInHand(InteractionHand.MAIN_HAND, phone);
        final PortableDevices devices = PortableDevices.get(helper.getLevel().getServer());
        final int[] came = {0};
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "the network is up"))
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tick(player, phone))
                .thenExecute(() -> TestMirrors.whole(mainframe))
                .thenWaitUntil(() -> helper.assertTrue(MirrorServers.serves(mainframe), "the Mirror serves"))
                .thenExecute(() -> install(helper, player, id, MobileApp.SOUNDFOUNDRY))
                .thenWaitUntil(() -> {
                    tick(player, phone);
                    final AppDownloads.Coming coming = devices.find(id).store().downloads().find("soundfoundry");
                    helper.assertTrue(coming != null && coming.got() > 0, "part of it has come");
                    came[0] = coming.got();
                })
                .thenExecute(() -> {
                    // Off the network, as out of reach of every access point.
                    phone.remove(ComputingComponents.PORTABLE_LINK.get());
                    PortableLinks.left(helper.getLevel(), id);
                    PortableStore.step(player, helper.getLevel(), id, devices.find(id));
                    helper.assertValueEqual(devices.find(id).store().downloads().find("soundfoundry").got(), came[0],
                            "what had come waits");
                })
                .thenWaitUntil(() -> {
                    tick(player, phone);
                    helper.assertTrue(devices.find(id).installed().contains(MobileApp.SOUNDFOUNDRY),
                            "back in reach, the rest comes and it is installed");
                })
                .thenSucceed();
    }

    /** An app given up on its way leaves nothing behind. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void store_givesUpAnAppOnItsWay(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = carry(player, PortableItems.QPHONE.get());
        final UUID id = Portables.id(phone);
        player.setItemInHand(InteractionHand.MAIN_HAND, phone);
        final PortableDevices devices = PortableDevices.get(helper.getLevel().getServer());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "the network is up"))
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tick(player, phone))
                .thenExecute(() -> TestMirrors.whole(mainframe))
                .thenWaitUntil(() -> helper.assertTrue(MirrorServers.serves(mainframe), "the Mirror serves"))
                .thenExecute(() -> {
                    install(helper, player, id, MobileApp.SOUNDFOUNDRY);
                    helper.assertTrue(devices.find(id).store().downloads().find("soundfoundry") != null,
                            "it is on its way");
                    Portables.act(PortableActionPayload.named(id, PortableActionPayload.Action.INSTALL_CANCEL,
                            "soundfoundry"), player, helper.getLevel());
                    helper.assertTrue(devices.find(id).store().downloads().isEmpty(), "and then it is not");
                })
                .thenExecuteFor(PortableStore.STEP_EVERY * 4, () -> tick(player, phone))
                .thenExecute(() -> {
                    helper.assertFalse(devices.find(id).installed().contains(MobileApp.SOUNDFOUNDRY),
                            "nothing was installed");
                    helper.assertValueEqual(devices.find(id).room().apps(), 0L, "nor takes any room");
                })
                .thenSucceed();
    }

    /** Alerts come in unseen, are marked seen when looked at, and go when let go. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void alerts_areSeenAndLetGo(final GameTestHelper helper) {
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = carry(player, PortableItems.SUNSUNG_NEBULA_S10.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, phone);
        final UUID id = Portables.id(phone);
        final PortableDevices devices = PortableDevices.get(helper.getLevel().getServer());
        for (int k = 0; k < PortableState.MOST_ALERTS + 3; k++) {
            devices.deliver(id, PortableAlert.ofNetwork(AlertKind.UPS, Text.literal("UPS on battery"),
                    Text.literal("PowerGuard 1500"), k));
        }
        helper.assertValueEqual(devices.find(id).alerts().size(), PortableState.MOST_ALERTS, "as many as are kept");
        // Newest first: the last delivered leads, and the three oldest are the ones gone.
        helper.assertValueEqual(devices.find(id).alerts().getFirst().at(), (long) PortableState.MOST_ALERTS + 2,
                "the newest leads");
        helper.assertValueEqual(devices.find(id).alerts().getLast().at(), 3L, "the oldest kept is the fourth");
        helper.assertValueEqual(devices.find(id).unseen(), PortableState.MOST_ALERTS, "none seen yet");
        Portables.act(PortableActionPayload.of(id, PortableActionPayload.Action.SEE_ALERTS), player,
                helper.getLevel());
        helper.assertValueEqual(devices.find(id).unseen(), 0, "seen once looked at");
        Portables.act(PortableActionPayload.of(id, PortableActionPayload.Action.CLEAR_ALERTS), player,
                helper.getLevel());
        helper.assertTrue(devices.find(id).alerts().isEmpty(), "let go");
        helper.succeed();
    }

    /**
     * With the energy drawn, a dock charges the portable in it only from the energy brought behind it, its lamp lit
     * while it does; no energy comes in at its front.
     */
    @GameTest(template = ARENA, timeoutTicks = 300, batch = ENERGY)
    public static void dock_chargesFromTheEnergyBehindIt(final GameTestHelper helper) {
        final ChargingDockBlockEntity dock = dock(helper, PortableItems.TRANSITION_CHARGING_DOCK.get());
        final ItemStack phone = new ItemStack(PortableItems.QPHONE.get());
        Portables.setBattery(phone, PortableModel.QPHONE, 0);
        // Set down in it, the phone is heard clicking into its contacts, at the dock.
        final Vec3 at = Vec3.atCenterOf(dock.getBlockPos());
        final int[] clicks = new int[1];
        final Consumer<PlayLevelSoundEvent.AtPosition> hearing = event -> clicks[0] += event.getSound() != null
                && event.getSound().value().getLocation().equals(ComputingSounds.DOCK_PLACE.id())
                && event.getPosition().distanceToSqr(at) < 0.01 ? 1 : 0;
        NeoForge.EVENT_BUS.addListener(hearing);
        dock.put(phone);
        NeoForge.EVENT_BUS.unregister(hearing);
        helper.assertTrue(clicks[0] == 1, "set down in the dock, the phone clicks into it: " + clicks[0]);
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertValueEqual(Portables.battery(dock.held(), PortableModel.QPHONE), 0,
                            "no energy, no charge");
                    helper.assertTrue(dock.energyPort(Direction.EAST) == null, "nothing at its front");
                    TestComputerEnergy.feed(dock.energyPort(Direction.WEST));
                })
                .thenWaitUntil(() -> helper.assertTrue(Portables.battery(dock.held(), PortableModel.QPHONE) > 0
                        && dock.isCharging(), "fed from behind, it charges"))
                .thenSucceed();
    }

    /** A player using the device in a dock uses it no longer once they leave the game. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void dock_usedByAPlayerWhoLeaves_isUsedNoLonger(final GameTestHelper helper) {
        final ChargingDockBlockEntity dock = dock(helper, PortableItems.STANDARD_CHARGING_DOCK.get());
        final ItemStack phone = new ItemStack(PortableItems.QPHONE_5.get());
        phone.set(ComputingComponents.PORTABLE_ID.get(), UUID.randomUUID());
        dock.put(phone);
        final ServerPlayer player = GameTestPlayers.connected(helper, "dock-user");
        player.setPos(Vec3.atCenterOf(helper.absolutePos(DOCK.south(2))));
        PortableDocking.use(player, helper.absolutePos(DOCK));
        final UUID id = Portables.id(dock.held());
        helper.assertFalse(PortableDocking.used(player, id).isEmpty(), "near it, they use the device in the dock");
        GameTestPlayers.leave(player);
        helper.assertTrue(PortableDocking.used(player, id).isEmpty(), "gone, they use it no longer");
        helper.succeed();
    }

    /** A dock holds a portable of its era alone; one of another era is left in the hand. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void dock_refusesAPortableOfAnotherEra(final GameTestHelper helper) {
        final ChargingDockBlockEntity dock = dock(helper, PortableItems.TRANSITION_CHARGING_DOCK.get());
        final ServerPlayer player = player(helper, DOCK.south(2));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(PortableItems.HIGHTIDE_POCKET.get()));
        helper.useBlock(DOCK, player);
        helper.assertTrue(dock.held().isEmpty(), "a Legacy PDA does not go in a Transition dock");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(PortableItems.HIGHTIDE_POCKET_PRO.get()));
        helper.useBlock(DOCK, player);
        helper.assertTrue(dock.held().is(PortableItems.HIGHTIDE_POCKET_PRO.get())
                && player.getMainHandItem().isEmpty(), "a Transition one does");
        helper.succeed();
    }

    /**
     * A portable stood in a dock stays on and charges; used with an empty hand, it is used where it stands; taken out
     * by a sneaking hand, it runs on in the hand; a dock broken lets it fall.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void dock_keepsItOnAndGivesItBackToASneakingHand(final GameTestHelper helper) {
        final ChargingDockBlockEntity dock = dock(helper, PortableItems.STANDARD_CHARGING_DOCK.get());
        final ServerPlayer player = player(helper, DOCK.south(2));
        final ItemStack phone = carry(player, PortableItems.QPHONE_5.get());
        Portables.setBattery(phone, PortableModel.QPHONE_5, PortableBattery.capacity(PortableModel.QPHONE_5) / 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, phone);
        helper.useBlock(DOCK, player);
        helper.assertTrue(Portables.isOn(dock.held()), "it stays on in the dock");
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertTrue(Portables.battery(dock.held(), PortableModel.QPHONE_5)
                            > PortableBattery.capacity(PortableModel.QPHONE_5) / 2, "charging");
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    helper.useBlock(DOCK, player);
                    helper.assertFalse(dock.held().isEmpty(), "used, it is used where it stands");
                    player.setShiftKeyDown(true);
                    helper.useBlock(DOCK, player);
                    player.setShiftKeyDown(false);
                    helper.assertTrue(dock.held().isEmpty(), "taken out by a sneaking hand");
                    final ItemStack back = player.getInventory().items.stream()
                            .filter(stack -> stack.getItem() instanceof PortableItem).findFirst()
                            .orElse(ItemStack.EMPTY);
                    tick(player, back);
                    helper.assertTrue(Portables.isOn(back), "running on in the hand");
                    dock.put(new ItemStack(PortableItems.QPAD_AIR.get()));
                    helper.setBlock(DOCK, Blocks.AIR);
                })
                .thenExecuteAfter(2, () -> {
                    final AABB around = new AABB(helper.absolutePos(DOCK)).inflate(2.0);
                    helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, around).stream()
                                    .anyMatch(item -> item.getItem().is(PortableItems.QPAD_AIR.get())),
                            "a dock broken lets its portable fall");
                })
                .thenSucceed();
    }

    /** A portable's screen locks once left unused for its time, its system's or its own; held up, it never does. */
    @GameTest(template = ARENA)
    public static void shown_locksOnceLeftUnusedForItsTime(final GameTestHelper helper) {
        final PortableModel model = PortableModel.QPHONE_5;
        final int after = model.system().lockDefault();
        final long closed = 1_000L;
        final PortableShown left = PortableShown.NEW.on("HOME", Optional.empty()).putDown(closed);
        helper.assertFalse(left.locksAt(model, closed + after * TICKS - 1), "not before its time");
        helper.assertTrue(left.locksAt(model, closed + after * TICKS), "at its time it locks");
        helper.assertFalse(left.heldUp().locksAt(model, Long.MAX_VALUE / 2), "held up, never");
        helper.assertFalse(left.autoLockAfter(MobileSystem.NEVER).locksAt(model, Long.MAX_VALUE / 2),
                "set to lock never, never");
        helper.assertTrue(left.autoLockAfter(after * 2).lockAfter(model) == after * 2,
                "its own setting before its system's");
        helper.assertTrue(left.lock().page().equals("HOME"), "locked, it keeps the page it opens on again");
        helper.succeed();
    }

    /**
     * What a portable's screen shows is kept as its player's game tells the server: held up, on a page, put down, set
     * to lock after one of its system's times and locked; switched off, it locks.
     */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void screen_keepsWhatItShowsAndLocksWhenSwitchedOff(final GameTestHelper helper) {
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = hold(player, PortableItems.QPHONE_5.get());
        final UUID id = Portables.id(phone);
        final List<Integer> times = PortableModel.QPHONE_5.system().lockTimes();
        Portables.act(PortableActionPayload.of(id, PortableActionPayload.Action.RAISED), player, helper.getLevel());
        helper.assertTrue(Portables.shown(phone).closedAt() == PortableShown.HELD_UP, "held up");
        Portables.act(PortableActionPayload.named(id, PortableActionPayload.Action.SHOWN, "SETTINGS"), player,
                helper.getLevel());
        helper.assertTrue(Portables.shown(phone).page().equals("SETTINGS") && !Portables.shown(phone).locked(),
                "on its settings, unlocked");
        Portables.act(PortableActionPayload.numbered(id, PortableActionPayload.Action.AUTO_LOCK, "",
                times.getFirst()), player, helper.getLevel());
        helper.assertTrue(Portables.shown(phone).autoLock() == times.getFirst(), "set to lock after its least time");
        Portables.act(PortableActionPayload.numbered(id, PortableActionPayload.Action.AUTO_LOCK, "", 7), player,
                helper.getLevel());
        helper.assertTrue(Portables.shown(phone).autoLock() == times.getFirst(), "a time its system lacks is refused");
        Portables.act(PortableActionPayload.of(id, PortableActionPayload.Action.PUT_DOWN), player, helper.getLevel());
        helper.assertTrue(Portables.shown(phone).closedAt() == helper.getLevel().getGameTime(), "put down now");
        Portables.act(PortableActionPayload.of(id, PortableActionPayload.Action.LOCK), player, helper.getLevel());
        helper.assertTrue(Portables.shown(phone).locked() && Portables.shown(phone).page().equals("SETTINGS"),
                "locked by its button, keeping its page");
        Portables.act(PortableActionPayload.named(id, PortableActionPayload.Action.SHOWN, "HOME"), player,
                helper.getLevel());
        Portables.switchOff(helper.getLevel(), phone);
        helper.assertTrue(Portables.shown(phone).locked(), "switched off, it locks");
        helper.succeed();
    }

    /** Carried, a portable left unused past its time locks. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void carried_locksAPortableLeftUnusedPastItsTime(final GameTestHelper helper) {
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = hold(player, PortableItems.QPHONE_5.get());
        final long now = helper.getLevel().getGameTime();
        final int after = PortableModel.QPHONE_5.system().lockDefault();
        phone.set(ComputingComponents.PORTABLE_SHOWN.get(), PortableShown.NEW.on("HOME", Optional.empty())
                .putDown(now - after * TICKS - 1));
        helper.assertTrue(Portables.autoLock(phone, PortableModel.QPHONE_5, now), "it locks now");
        helper.assertTrue(Portables.shown(phone).locked(), "and stays locked");
        helper.assertFalse(Portables.autoLock(phone, PortableModel.QPHONE_5, now), "once");
        helper.succeed();
    }

    /**
     * A device held up and then put out of its player's hands (another hotbar slot, the inventory, a logout with it
     * raised) has its screen closed, so its auto-lock time starts and it is no longer drawn held up.
     */
    @GameTest(template = ARENA)
    public static void heldUp_putOutOfTheHand_hasItsScreenClosed(final GameTestHelper helper) {
        final ServerPlayer player = player(helper, NEAR);
        final ItemStack phone = hold(player, PortableItems.QPHONE_5.get());
        phone.set(ComputingComponents.PORTABLE_SHOWN.get(), PortableShown.NEW.on("HOME", Optional.empty()).heldUp());
        Portables.carried(player, phone, PortableModel.QPHONE_5);
        helper.assertTrue(Portables.shown(phone).closedAt() == PortableShown.HELD_UP, "in the hand it stays held up");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(OUT_OF_HAND, phone);
        Portables.carried(player, phone, PortableModel.QPHONE_5);
        helper.assertTrue(Portables.shown(phone).closedAt() != PortableShown.HELD_UP,
                "out of the hand, its screen is closed");
        helper.succeed();
    }

    /** A device taken out of its dock while someone used it where it stood has its screen closed. */
    @GameTest(template = ARENA)
    public static void dock_deviceTakenOutWhileUsed_hasItsScreenClosed(final GameTestHelper helper) {
        final ChargingDockBlockEntity dock = dock(helper, PortableItems.STANDARD_CHARGING_DOCK.get());
        final ItemStack phone = new ItemStack(PortableItems.QPHONE_5.get());
        phone.set(ComputingComponents.PORTABLE_ID.get(), UUID.randomUUID());
        dock.put(phone);
        // Used where it stands, as a player near it does: its screen is up.
        dock.held().set(ComputingComponents.PORTABLE_SHOWN.get(), Portables.shown(dock.held()).heldUp());
        final ItemStack taken = dock.take();
        helper.assertTrue(!taken.isEmpty() && Portables.shown(taken).closedAt() != PortableShown.HELD_UP,
                "taken out, its screen is closed");
        helper.succeed();
    }

    /** A dock takes its energy through its back alone. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void dock_takesItsEnergyBehindItAlone(final GameTestHelper helper) {
        dock(helper, PortableItems.ADVANCED_CHARGING_DOCK.get());
        final ChargingDockBlock block = PortableItems.ADVANCED_CHARGING_DOCK.get();
        helper.assertTrue(block.accepts(helper.getBlockState(DOCK), Direction.WEST, SharedEnergy.LOW_VOLTAGE_LINE),
                "behind it");
        helper.assertFalse(block.accepts(helper.getBlockState(DOCK), Direction.EAST, SharedEnergy.LOW_VOLTAGE_LINE),
                "not in front");
        helper.succeed();
    }

    /* A running Mainframe, a router onto the access line, and a Transition desk access point at its end. */
    private static MainframeBlockEntity network(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        helper.setBlock(ACCESS_POINT, ComputingModule.TRANSITION_ACCESS_POINT.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
        return mainframe;
    }

    /* A dock of {@code block} at its place, facing east, its back to the west. */
    private static ChargingDockBlockEntity dock(final GameTestHelper helper, final ChargingDockBlock block) {
        helper.setBlock(DOCK, block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        return TestWorldBuilder.forGameTest(helper).blockEntity(DOCK, ChargingDockBlockEntity.class);
    }

    /* A fake player of the test's own, standing at {@code at}, with nothing on them. */
    private static ServerPlayer player(final GameTestHelper helper, final BlockPos at) {
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "portable-test"));
        player.getInventory().clearContent();
        player.setPos(Vec3.atCenterOf(helper.absolutePos(at)));
        return player;
    }

    /* A new device of {@code item} in {@code player}'s inventory, carried once. */
    private static ItemStack carry(final ServerPlayer player, final PortableItem item) {
        final ItemStack stack = new ItemStack(item);
        player.getInventory().add(stack);
        final ItemStack held = player.getInventory().items.stream().filter(found -> found.is(item))
                .reduce((first, second) -> second).orElse(stack);
        tick(player, held);
        return held;
    }

    /* The game's tick of a carried device, its player having picked the Wi-Fi in reach once, as a joined one's has. */
    private static void tick(final ServerPlayer player, final ItemStack stack) {
        TestWifi.pickInReach(player, stack);
        stack.getItem().inventoryTick(stack, player.level(), player, 0, false);
    }

    /* The game's tick of a carried device whose player picked no Wi-Fi. */
    private static void tickUnjoined(final ServerPlayer player, final ItemStack stack) {
        stack.getItem().inventoryTick(stack, player.level(), player, 0, false);
    }

    /* A new device of {@code item} in {@code player}'s main hand, switched on, joined to no Wi-Fi. */
    private static ItemStack hold(final ServerPlayer player, final PortableItem item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        final ItemStack held = player.getMainHandItem();
        tickUnjoined(player, held);
        return held;
    }

    /* Joins the device to the Wi-Fi of {@code mainframe}'s network from its Wi-Fi page, with {@code password}. */
    private static void joinWifi(final GameTestHelper helper, final ServerPlayer player, final ItemStack device,
                                 final MainframeBlockEntity mainframe, final String password) {
        Portables.act(new PortableActionPayload(Portables.id(device), PortableActionPayload.Action.WIFI_JOIN,
                mainframe.networkUuid().asString(), password, Optional.empty(), 0L), player, helper.getLevel());
    }

    /* Installs {@code app} on the device {@code device}, as its store does. */
    private static void install(final GameTestHelper helper, final ServerPlayer player, final UUID device,
                                final MobileApp app) {
        Portables.act(PortableActionPayload.named(device, PortableActionPayload.Action.INSTALL,
                app.serializedName()), player, helper.getLevel());
    }
}
