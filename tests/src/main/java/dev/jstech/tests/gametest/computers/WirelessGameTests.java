/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.QuinceItems;
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.machine.MachineStateService;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NodeLink;
import dev.jstech.computers.operation.payload.network.NetworkPayloads;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.computers.wireless.WifiJoin;
import dev.jstech.computers.wireless.WirelessLink;
import dev.jstech.computers.wireless.WirelessStandard;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.CableType;
import dev.jstech.core.connect.Connection;
import dev.jstech.core.energy.EnergyPorts;
import dev.jstech.core.jstechseries.energy.SharedEnergy;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.multipart.MicroShape;
import dev.jstech.core.multipart.Microblock;
import dev.jstech.core.multipart.SpaceSlots;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestComputerEnergy;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWifi;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Wireless (computers/docs/design/wireless.md): an access point on a data cable gives its network to the computers with
 * a Wi-Fi card it reaches, at the speed of the older of the two; a computer on a cable keeps its cable; one with no
 * card, or none in reach, stays off; one that is fixed comes off with what it is fixed to; and the Network Manager
 * shows the access point as a node and the computer's link as Wi-Fi.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class WirelessGameTests {

    private static final String ARENA = "empty";
    /* The batch whose draw is on, which ComputerEnergyGameTests turns on and off round it. */
    private static final String ENERGY = TestComputerEnergy.BATCH;
    /* The chain every machine of the network meets the Mainframe by: its backbone, a router, the access line. */
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos ACCESS_POINT = new BlockPos(5, 2, 2);
    private static final BlockPos PC = new BlockPos(5, 2, 8);
    /* The slot after the graphics card's, where a test machine's second card goes. */
    private static final int CARD_SLOT = PersonalComputerBlockEntity.GPU_SLOTS_START + 1;
    private static final int SETTLE = 60;
    /* A Wi-Fi its Network Manager named and gave a password. */
    private static final String LAB = "Lab";
    private static final String KEY = "tin-roof-7";
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ubuntu");
    private static final ResourceLocation FREEBSD = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "freebsd");

    private WirelessGameTests() {
    }

    /**
     * A computer with a Wi-Fi card and no cable joins the network of the access point that reaches it, at the speed of
     * the older end: a Standard card through a Legacy access point goes at the Legacy's 4 items a tick.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void accessPoint_givesItsNetworkToAComputerWithACardInReach(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final AccessPointBlockEntity point = deskAccessPoint(helper, ComputingModule.LEGACY_ACCESS_POINT.get());
        final PersonalComputerBlockEntity pc = withCard(helper, PC, ComputingModule.WIFI_CARD_STANDARD.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null
                        && mainframe.networkUuid().equals(point.serving()), "the access point gives the network"))
                .thenWaitUntil(() -> pick(helper, mainframe, pc))
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, pc), "the computer joins it by Wi-Fi"))
                .thenExecute(() -> {
                    final WirelessLink link = pc.wirelessLink(helper.getLevel());
                    helper.assertTrue(link != null && link.card() == WirelessStandard.STANDARD
                                    && link.accessPoint() == WirelessStandard.LEGACY
                                    && link.speed() == WirelessStandard.LEGACY,
                            "at the older end's speed; got " + link);
                    helper.assertValueEqual(pc.ownLinkItemsPerTick(helper.getLevel()), 4, "items a tick");
                    helper.assertTrue(!pc.networkCables(helper.getLevel()).isEmpty(),
                            "it is as far along the network as its access point's cable");
                })
                .thenSucceed();
    }

    /** A program reads the link its computer joined: the access point by its name, its card and the link's speed. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void sigma_readsTheLinkTheComputerJoined(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final AccessPointBlockEntity point = deskAccessPoint(helper, ComputingModule.LEGACY_ACCESS_POINT.get());
        final PersonalComputerBlockEntity pc = withCard(helper, PC, ComputingModule.WIFI_CARD_STANDARD.get());
        helper.startSequence()
                .thenWaitUntil(() -> pick(helper, mainframe, pc))
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, pc), "the computer joins by Wi-Fi"))
                .thenExecute(() -> {
                    final MachineStateService.Wifi wifi = pc.services().state().wifi();
                    // Six blocks of a Legacy access point's 24: a quarter of its reach gone.
                    helper.assertValueEqual(wifi, new MachineStateService.Wifi(true,
                            AccessPointBlockEntity.hostname(point.nodeUuid()), WirelessStandard.STANDARD.cardName(),
                            WirelessStandard.LEGACY.itemsPerTick(), 75), "what a program reads of its Wi-Fi");
                    helper.assertValueEqual(point.signalPercent(helper.absolutePos(ACCESS_POINT)), 100,
                            "the signal beside the access point");
                })
                .thenSucceed();
    }

    /** The Network Manager lists the access point as a node on its cable, and the computer's link as Wi-Fi. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void networkManager_showsTheAccessPointAndTheWirelessLink(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        deskAccessPoint(helper, ComputingModule.TRANSITION_ACCESS_POINT.get());
        final PersonalComputerBlockEntity pc = withCard(helper, PC, ComputingModule.WIFI_CARD_STANDARD.get());
        helper.startSequence()
                .thenWaitUntil(() -> pick(helper, mainframe, pc))
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, pc), "the computer joins by Wi-Fi"))
                .thenExecute(() -> {
                    final List<NetworkNodeInfo> nodes = NetworkPayloads.collectNetworkManager(helper.getLevel(),
                            mainframe).nodes();
                    final NetworkNodeInfo point = nodes.stream()
                            .filter(node -> node.kind() == NetworkNodeInfo.KIND_ACCESS_POINT).findFirst().orElse(null);
                    helper.assertTrue(point != null && point.online() && point.name().startsWith("AP-")
                                    && WirelessStandard.byName(point.detail()) == WirelessStandard.TRANSITION
                                    && point.link().dataLink() != null,
                            "the access point is a node on its cable; got " + point);
                    final NodeLink.Wifi wifi = nodes.stream().filter(node -> node.kind() == NetworkNodeInfo.KIND_PC)
                            .map(node -> node.link().wifi()).filter(found -> found != null).findFirst().orElse(null);
                    helper.assertTrue(wifi != null && wifi.card().equals("standard")
                                    && wifi.accessPoint().equals("transition") && wifi.through().equals(point.name()),
                            "the computer's link is Wi-Fi through it; got " + wifi);
                })
                .thenSucceed();
    }

    /**
     * A computer with a card joins only a Wi-Fi picked for it, as a phone does: in reach of an open one it stays off
     * until its player picks it, and then joins at once.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void computer_joinsOnlyAWifiPickedForIt(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        deskAccessPoint(helper, ComputingModule.TRANSITION_ACCESS_POINT.get());
        final PersonalComputerBlockEntity pc = withCard(helper, PC, ComputingModule.WIFI_CARD_STANDARD.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(hears(helper, mainframe, pc),
                        "the card hears the access point's Wi-Fi"))
                .thenIdle(SETTLE)
                .thenExecute(() -> helper.assertTrue(pc.networkUuid() == null && pc.knownWifi().isEmpty(),
                        "an open Wi-Fi nobody picked is not joined"))
                .thenWaitUntil(() -> pick(helper, mainframe, pc))
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, pc), "picked, it is joined"))
                .thenSucceed();
    }

    /**
     * A Wi-Fi that asks for its password is joined only with that password; a wrong one is refused and leaves nothing
     * remembered. Left unticked, Connect automatically joins it for this run alone, keeping nothing.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void computer_joinsASecuredWifiOnlyWithItsPassword(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        deskAccessPoint(helper, ComputingModule.TRANSITION_ACCESS_POINT.get());
        final PersonalComputerBlockEntity pc = withCard(helper, PC, ComputingModule.WIFI_CARD_STANDARD.get());
        final ServerLevel level = helper.getLevel();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(hears(helper, mainframe, pc), "the card hears the Wi-Fi"))
                .thenExecute(() -> {
                    final NetworkUuid network = mainframe.networkUuid();
                    NetworkWifi.set(level.getServer(), network, LAB, KEY, true);
                    helper.assertTrue(pc.joinWifi(level, network, "wrong", true) == WifiJoin.REFUSED
                            && pc.knownWifi().isEmpty(), "a wrong password is refused and nothing is kept");
                    helper.assertTrue(pc.joinWifi(level, network, KEY, false) == WifiJoin.JOINED
                            && pc.knownWifi().isEmpty(), "unticked, it joins with nothing kept");
                })
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, pc),
                        "it is on the network for this run"))
                .thenExecute(() -> helper.assertTrue(pc.joinWifi(level, mainframe.networkUuid(), KEY, true)
                        == WifiJoin.JOINED && pc.knownWifi().size() == 1, "ticked, the network is kept"))
                .thenSucceed();
    }

    /** Its radio switched off, a computer leaves its Wi-Fi and hears none; on again, it joins it by itself. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void computer_radioOffLeavesItsWifi(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        deskAccessPoint(helper, ComputingModule.TRANSITION_ACCESS_POINT.get());
        final PersonalComputerBlockEntity pc = withCard(helper, PC, ComputingModule.WIFI_CARD_STANDARD.get());
        helper.startSequence()
                .thenWaitUntil(() -> pick(helper, mainframe, pc))
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, pc), "it joins"))
                .thenExecute(() -> pc.setWifiRadio(false))
                .thenWaitUntil(() -> helper.assertTrue(pc.networkUuid() == null
                        && pc.wifiInReach(helper.getLevel()).isEmpty(), "off, it leaves and hears nothing"))
                .thenExecute(() -> pc.setWifiRadio(true))
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, pc),
                        "on again, it joins the network it knows by itself"))
                .thenSucceed();
    }

    /** Linux's nmcli lists the Wi-Fi in reach by its name and joins it with its password, refusing a wrong one. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void nmcli_listsTheWifiAndJoinsItWithItsPassword(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        deskAccessPoint(helper, ComputingModule.TRANSITION_ACCESS_POINT.get());
        final PersonalComputerBlockEntity pc = withCard(helper, PC, ComputingModule.WIFI_CARD_STANDARD.get(), UBUNTU);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(pc.isRunning() && hears(helper, mainframe, pc),
                        "the card hears the Wi-Fi"))
                .thenExecute(() -> {
                    NetworkWifi.set(helper.getLevel().getServer(), mainframe.networkUuid(), LAB, KEY, true);
                    helper.assertTrue(TestShell.says(TestShell.shell(helper, pc, "nmcli dev wifi list"), LAB),
                            "nmcli lists the Wi-Fi by its name");
                    helper.assertTrue(TestShell.says(TestShell.shell(helper, pc,
                            "nmcli dev wifi connect " + LAB + " password wrong"), "Secrets were required"),
                            "a wrong password is refused as NetworkManager refuses it");
                    helper.assertTrue(TestShell.says(TestShell.shell(helper, pc,
                            "nmcli dev wifi connect " + LAB + " password " + KEY), "successfully activated"),
                            "the right one joins it");
                })
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, pc), "the computer is on the network"))
                .thenSucceed();
    }

    /**
     * FreeBSD joins as the real one does: wpa_passphrase writes the network's key into /etc/wpa_supplicant.conf, and
     * service netif starts wpa_supplicant on what the file names.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void freebsd_netifJoinsWhatWpaPassphraseWrote(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        deskAccessPoint(helper, ComputingModule.TRANSITION_ACCESS_POINT.get());
        final PersonalComputerBlockEntity pc = withCard(helper, PC, ComputingModule.WIFI_CARD_STANDARD.get(), FREEBSD);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(pc.isRunning() && hears(helper, mainframe, pc),
                        "the card hears the Wi-Fi"))
                .thenExecute(() -> {
                    NetworkWifi.set(helper.getLevel().getServer(), mainframe.networkUuid(), LAB, KEY, true);
                    TestShell.shell(helper, pc, "wpa_passphrase " + LAB + " " + KEY + " >> /etc/wpa_supplicant.conf");
                    helper.assertTrue(TestShell.says(TestShell.shell(helper, pc, "service netif restart wlan0"),
                            "link state changed to UP"), "netif joins the network the file names");
                })
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, pc), "the computer is on the network"))
                .thenSucceed();
    }

    /**
     * Frames' netsh joins only a network the machine keeps a profile of, as the real one does; Frames XP's netsh has
     * no wlan context at all.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void netsh_joinsOnlyANetworkTheMachineKeeps(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        deskAccessPoint(helper, ComputingModule.TRANSITION_ACCESS_POINT.get());
        final PersonalComputerBlockEntity pc = withCard(helper, PC, ComputingModule.WIFI_CARD_STANDARD.get());
        final PersonalComputerBlockEntity xp = withCard(helper, new BlockPos(7, 2, 8),
                ComputingModule.WIFI_CARD_STANDARD.get(), TestWorldBuilder.LEGACY_DESKTOP_OS);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(pc.isRunning() && xp.isRunning()
                        && hears(helper, mainframe, pc), "the card hears the Wi-Fi"))
                .thenExecute(() -> {
                    final String name = NetworkWifi.of(helper.getLevel().getServer(), mainframe.networkUuid()).name();
                    helper.assertTrue(TestShell.says(TestShell.shell(helper, pc, "netsh wlan connect name=" + name),
                            "There is no profile"), "a network new to the machine has no profile");
                    helper.assertTrue(TestShell.says(TestShell.shell(helper, xp, "netsh wlan show networks"),
                            "was not found"), "Frames XP's netsh has no wlan");
                })
                .thenWaitUntil(() -> pick(helper, mainframe, pc))
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, pc),
                        "picked from the tray, it is joined"))
                .thenExecute(() -> {
                    final String name = NetworkWifi.of(helper.getLevel().getServer(), mainframe.networkUuid()).name();
                    helper.assertTrue(TestShell.says(TestShell.shell(helper, pc, "netsh wlan show profiles"), name),
                            "the machine now keeps its profile");
                    helper.assertTrue(TestShell.says(TestShell.shell(helper, pc, "netsh wlan connect name=" + name),
                            "completed successfully"), "and netsh joins it");
                })
                .thenSucceed();
    }

    /**
     * Quince's all-in-ones have no slot for a card, so their board carries their Wi-Fi: a qRusset with no card joins a
     * Wi-Fi picked for it, speaking its era's. The Russet 128K, older than Wi-Fi, carries none, and a tower takes a
     * card as any other computer does.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void quinceAllInOne_joinsByTheWifiOnItsBoard(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        deskAccessPoint(helper, ComputingModule.TRANSITION_ACCESS_POINT.get());
        final PersonalComputerBlockEntity white = runningQuince(helper, PC, ComputingModule.QRUSSET_WHITE.get(),
                QuinceItems.BOARD_QRUSSET_WHITE.get(), "quince_os_x");
        helper.assertFalse(EraParts.board(QuinceItems.BOARD_RUSSET_128K.get()).hasBuiltInWifi(),
                "the Russet 128K is older than Wi-Fi");
        helper.assertFalse(EraParts.board(QuinceItems.BOARD_POWER_G4.get()).hasBuiltInWifi(),
                "a tower takes a Wi-Fi card");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(white.wifiCard() != null
                                && white.wifiCard().standard() == WirelessStandard.TRANSITION,
                        "the qRusset's board carries the Transition's Wi-Fi, with no card in it"))
                .thenWaitUntil(() -> pick(helper, mainframe, white))
                .thenWaitUntil(() -> helper.assertTrue(onItsNetwork(mainframe, white), "and it joins the Wi-Fi picked"))
                .thenSucceed();
    }

    /** A computer with no Wi-Fi card stays off the network, however near the access point. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void computer_withNoCardStaysOff(final GameTestHelper helper) {
        network(helper);
        deskAccessPoint(helper, ComputingModule.LEGACY_ACCESS_POINT.get());
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        helper.startSequence()
                .thenIdle(SETTLE)
                .thenExecute(() -> helper.assertTrue(pc.networkUuid() == null && pc.wifiCard() == null,
                        "no card, no network"))
                .thenSucceed();
    }

    /** A computer on a cable keeps its cable for its link, card or no card. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void computer_onACableKeepsItsCable(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        deskAccessPoint(helper, ComputingModule.LEGACY_ACCESS_POINT.get());
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity pc = withCard(helper, new BlockPos(4, 2, 4),
                ComputingModule.WIFI_CARD_STANDARD.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null
                        && mainframe.networkUuid().equals(pc.networkUuid()), "the computer is on the network"))
                .thenExecute(() -> helper.assertTrue(pc.wirelessLink(helper.getLevel()) == null
                        && pc.ownLinkItemsPerTick(helper.getLevel()) == Integer.MAX_VALUE, "by its cable"))
                .thenSucceed();
    }

    /** An access point reaches as far as its era's Wi-Fi, as the crow flies. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void accessPoint_reachesAsFarAsItsEraSays(final GameTestHelper helper) {
        final AccessPointBlockEntity point = deskAccessPoint(helper, ComputingModule.LEGACY_ACCESS_POINT.get());
        final BlockPos at = point.getBlockPos();
        helper.assertTrue(point.reaches(at.east(24)), "24 blocks away is in reach");
        helper.assertFalse(point.reaches(at.east(25)), "25 is not");
        helper.assertFalse(point.reaches(at.offset(18, 0, 18)), "nor 25.5 across a diagonal");
        helper.succeed();
    }

    /** A Wi-Fi card goes in the small computers alone: the Mainframe and the racks stay on the backbone. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void wifiCard_goesInTheSmallComputersAlone(final GameTestHelper helper) {
        helper.assertTrue(ExpansionCardKind.WIFI.fitsIn(HostScope.PERSONAL_COMPUTER), "a Personal Computer");
        helper.assertTrue(ExpansionCardKind.WIFI.fitsIn(HostScope.CRAFTING_COMPUTER), "a Crafting Computer");
        helper.assertTrue(ExpansionCardKind.WIFI.fitsIn(HostScope.CLUSTER_MANAGEMENT_COMPUTER),
                "a Cluster Management Computer");
        helper.assertFalse(ExpansionCardKind.WIFI.fitsIn(HostScope.MAINFRAME), "not the Mainframe");
        helper.assertFalse(ExpansionCardKind.WIFI.fitsIn(HostScope.WAN_GATEWAY_COMPUTER), "nor a WAN gateway");
        helper.succeed();
    }

    /**
     * One fixed to a ceiling takes its lines through the top alone, and comes off with the block it hangs from,
     * dropping as itself.
     */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void fixedAccessPoint_takesItsLinesThroughItsPlateAndComesOffWithIt(final GameTestHelper helper) {
        final BlockPos ceiling = new BlockPos(3, 4, 3);
        final BlockPos hanging = ceiling.below();
        helper.setBlock(ceiling, Blocks.STONE);
        helper.setBlock(hanging, ComputingModule.STANDARD_ACCESS_POINT.get().defaultBlockState()
                .setValue(AccessPointBlock.MOUNT, AccessPointMount.CEILING));
        final AccessPointBlock block = ComputingModule.STANDARD_ACCESS_POINT.get();
        final BlockState state = helper.getBlockState(hanging);
        final Connection data = DataLines.upTo(HardwareEra.STANDARD, DataLine.ACCESS);
        helper.assertTrue(block.accepts(state, Direction.UP, data), "its data line comes in through the ceiling");
        helper.assertFalse(block.accepts(state, Direction.DOWN, data), "and through no other face");
        helper.assertFalse(block.accepts(state, Direction.UP, SharedEnergy.LOW_VOLTAGE_LINE),
                "and it takes no energy line, drawing none");
        helper.setBlock(ceiling, Blocks.AIR);
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    helper.assertBlockNotPresent(ComputingModule.STANDARD_ACCESS_POINT.get(), hanging);
                    final AABB around = new AABB(helper.absolutePos(hanging)).inflate(2.0);
                    helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, around).stream()
                                    .anyMatch(item -> item.getItem().is(ComputingModule.STANDARD_ACCESS_POINT.get()
                                            .asItem())),
                            "it drops as itself");
                })
                .thenSucceed();
    }

    /**
     * One fixed to a ceiling takes its cables through it, so they run inside the ceiling: a cable block there bringing
     * it a line it takes holds it, bare or behind a facade that closes the cable's face under it, and the facade,
     * hiding the wire, leaves it linked to the access point. Air is nothing to fix it to, and neither is an energy
     * cable alone, an access point drawing no energy.
     */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void fixedAccessPoint_hangsFromACableInTheCeilingThatBringsItALine(final GameTestHelper helper) {
        final BlockPos ceiling = new BlockPos(3, 4, 3);
        final BlockPos hanging = ceiling.below();
        final CableType gigabit = ComputingModule.GIGABIT_CABLE.get();
        final BlockState state = ComputingModule.STANDARD_ACCESS_POINT.get().defaultBlockState()
                .setValue(AccessPointBlock.MOUNT, AccessPointMount.CEILING);
        helper.assertFalse(state.canSurvive(helper.getLevel(), helper.absolutePos(hanging)),
                "nothing above holds no access point");
        TestCables.lay(helper, ceiling, SharedEnergy.INSULATED_COPPER_CABLE);
        helper.assertFalse(state.canSurvive(helper.getLevel(), helper.absolutePos(hanging)),
                "an energy cable alone holds none: it takes no energy");
        final CableBlockEntity cable = TestCables.lay(helper, ceiling, ComputingModule.GIGABIT_CABLE);
        helper.assertTrue(state.canSurvive(helper.getLevel(), helper.absolutePos(hanging)),
                "a bare cable bringing it its data line holds it");
        helper.assertTrue(cable.parts().add(new Microblock(new Microblock.MicroblockPiece(MicroShape.FACADE,
                MicroShape.COVER, Blocks.STONE), SpaceSlots.face(Direction.DOWN.get3DDataValue()), SpaceSlots.Y)),
                "a facade closes the cable's face under it");
        helper.assertTrue(state.canSurvive(helper.getLevel(), helper.absolutePos(hanging)),
                "behind the facade, the cable holds it");
        helper.setBlock(hanging, state);
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    helper.assertBlockPresent(ComputingModule.STANDARD_ACCESS_POINT.get(), hanging);
                    helper.assertTrue(cable.crosses(gigabit, Direction.DOWN),
                            "the facade hides the wire and leaves it linked to the access point");
                })
                .thenSucceed();
    }

    /*
     * Even with the energy drawn, an access point of any era is on with none brought to it, and takes energy on no
     * face: it draws none.
     */
    @GameTest(template = ARENA, timeoutTicks = 300, batch = ENERGY)
    public static void accessPoint_drawsNoEnergyAndIsOnWithNone(final GameTestHelper helper) {
        final AccessPointBlockEntity point = deskAccessPoint(helper, ComputingModule.LEGACY_ACCESS_POINT.get());
        helper.startSequence()
                .thenIdle(SETTLE)
                .thenExecute(() -> {
                    helper.assertTrue(point.isOn(), "with no energy brought to it, it is on");
                    for (final Direction face : Direction.values()) {
                        helper.assertTrue(helper.getLevel().getCapability(EnergyPorts.PORT,
                                helper.absolutePos(ACCESS_POINT), face) == null, "it takes no energy at " + face);
                    }
                })
                .thenSucceed();
    }

    /* A running Mainframe on its backbone, a Personal Router onto the access line, and the line run east. */
    private static MainframeBlockEntity network(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        return mainframe;
    }

    /* A desk access point at the end of the line, its back to it. */
    private static AccessPointBlockEntity deskAccessPoint(final GameTestHelper helper, final AccessPointBlock block) {
        helper.setBlock(ACCESS_POINT, block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
                Direction.EAST).setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
        return TestWorldBuilder.forGameTest(helper).blockEntity(ACCESS_POINT, AccessPointBlockEntity.class);
    }

    /*
     * Its player picks the Wi-Fi of the test's own network once, as on its system's network icon; fails until that
     * network is up and its access point reaches the computer.
     */
    private static void pick(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                             final PersonalComputerBlockEntity pc) {
        final NetworkUuid own = mainframe.networkUuid();
        helper.assertTrue(own != null && TestWifi.pick(helper.getLevel(), pc, own),
                "the computer's player picks the Wi-Fi of the test's network");
    }

    /* Whether the computer hears the Wi-Fi of the test's own network, its neighbours' aside. */
    private static boolean hears(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                 final PersonalComputerBlockEntity pc) {
        final NetworkUuid own = mainframe.networkUuid();
        return own != null && pc.wifiInReach(helper.getLevel()).stream()
                .anyMatch(network -> network.network().equals(own.asString()));
    }

    /* Whether the computer is on the test's own network. */
    private static boolean onItsNetwork(final MainframeBlockEntity mainframe, final PersonalComputerBlockEntity pc) {
        return mainframe.networkUuid() != null && mainframe.networkUuid().equals(pc.networkUuid());
    }

    /* A Quince machine built on {@code board} with its era's parts and no card, running {@code os}. */
    private static PersonalComputerBlockEntity runningQuince(final GameTestHelper helper, final BlockPos at,
                                                             final Block block, final Item board, final String os) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(at, block);
        final PersonalComputerBlockEntity machine = world.blockEntity(at, PersonalComputerBlockEntity.class);
        final MotherboardSpec spec = EraParts.board(board);
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        hardware.setStackInSlot(map.ramSlot(0), new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(spec.era())));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(EraParts.diskFor(spec.era())));
        helper.assertTrue(machine.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, os)),
                os + " installs on the machine");
        machine.togglePower();
        return machine;
    }

    /* A running Personal Computer with {@code card} in its slot after the graphics card's. */
    private static PersonalComputerBlockEntity withCard(final GameTestHelper helper, final BlockPos at,
                                                        final Item card) {
        return withCard(helper, at, card, TestWorldBuilder.DESKTOP_OS);
    }

    /* The same, running {@code os}. */
    private static PersonalComputerBlockEntity withCard(final GameTestHelper helper, final BlockPos at,
                                                        final Item card, final ResourceLocation os) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(at,
                os);
        pc.getHardware().setStackInSlot(CARD_SLOT, new ItemStack(card));
        return pc;
    }
}
