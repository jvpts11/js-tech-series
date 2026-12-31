/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.dialup.DialUpCalls;
import dev.jstech.computers.dialup.DialUpServer;
import dev.jstech.computers.dialup.InstalledModem;
import dev.jstech.computers.dialup.TelephoneNumbers;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.internet.NetTools;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteLine;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.text.Text;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Dial-up (computers/docs/design/internet.md): a modem is given its number when first put in a computer, dials another
 * network's modem in the same dimension, and while the call is up the two networks are federated at the slower
 * modem's pace, the caller's network doing on the other what the Dial-Up Server allows; hanging up, or the answering
 * computer losing its modem, ends it. wvdial and pppd on Linux, ppp and pppctl on FreeBSD, do the same from a shell.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DialUpGameTests {

    private static final String ARENA = "empty";
    private static final ResourceLocation FRAMES_95 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_95");
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath("jsc", "debian");
    private static final ResourceLocation FREEBSD = ResourceLocation.fromNamespaceAndPath("jsc", "freebsd");
    /* The rows the two networks stand on, apart so their cables never meet. */
    private static final int NEAR_ROW = 2;
    private static final int FAR_ROW = 6;
    /* The PCI seat of the Legacy board: after its x16 and x1 slots. */
    private static final int PCI_SEAT = PersonalComputerBlockEntity.GPU_SLOTS_START + 2;

    private DialUpGameTests() {
    }

    /**
     * A call with the right password comes up after the modems' handshake and federates the two networks at the
     * V.92's pace, allowing what the Dial-Up Server allows; a wrong password is turned down once the modems agree and
     * not before, ping waits what the line does, and hanging up ends it.
     */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void aCall_federatesTheTwoNetworksAtTheModemsPaceUntilHungUp(final GameTestHelper helper) {
        final PersonalComputerBlockEntity caller = network(helper, NEAR_ROW, FRAMES_95,
                ComputingModule.HAYZES_ACCURA_V92.get());
        final PersonalComputerBlockEntity answerer = network(helper, FAR_ROW, FRAMES_95,
                ComputingModule.HAYZES_ACCURA_V92.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(ready(helper, caller) && ready(helper, answerer),
                        "both computers run on their own networks, their modems numbered"))
                .thenExecute(() -> {
                    helper.assertTrue(!caller.modem().number().equals(answerer.modem().number()),
                            "each modem has a number of its own");
                    answerer.console().dialUp().setServer(DialUpServer.OFF.allowing(true).withPassword("secret"));
                    final Optional<Text> wrong = DialUpCalls.of(helper.getLevel()).dial(helper.getLevel(), caller,
                            answerer.modem().number(), "guess");
                    helper.assertTrue(wrong.isEmpty() && refusal(helper, caller).isEmpty(),
                            "a wrong password dials like any other: the far end has not asked for it yet");
                })
                .thenWaitUntil(() -> helper.assertTrue(DialUpCalls.of(helper.getLevel()).callOf(caller.getBlockPos())
                        .isEmpty(), "asked for it, the far end hangs up"))
                .thenExecute(() -> {
                    final Text why = refusal(helper, caller);
                    helper.assertTrue(why.english().contains("did not accept"), "and says why; got " + why.english());
                    helper.assertTrue(refusal(helper, caller).isEmpty(), "once");
                    helper.assertTrue(path(helper, caller, answerer).isEmpty(), "the networks never federated");
                    final Optional<Text> right = DialUpCalls.of(helper.getLevel()).dial(helper.getLevel(), caller,
                            answerer.modem().number(), "secret");
                    helper.assertTrue(right.isEmpty(), "the right one dials; got "
                            + right.map(Text::english).orElse(""));
                    helper.assertTrue(path(helper, caller, answerer).isEmpty(),
                            "while the modems shake hands the networks are not federated yet");
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, answerer).isPresent(),
                        "the call comes up and the networks are federated"))
                .thenExecute(() -> {
                    final FederationPath way = path(helper, caller, answerer).orElseThrow();
                    helper.assertValueEqual(way.ticksPerItem(), 5, "an item every five ticks, the V.92's pace");
                    helper.assertValueEqual(way.lagTicks(), 3, "the V.92's lag on a call");
                    helper.assertTrue(way.allows(WanRight.CALL) && way.allows(WanRight.TAKE)
                            && !way.allows(WanRight.CRAFT), "the caller may do what the Dial-Up Server allows");
                    helper.assertTrue(path(helper, answerer, caller).map(p -> !p.allows(WanRight.SEE)).orElse(false),
                            "and the answering network nothing on the caller's");
                    final String far = Addresses.handPublic(helper.getLevel().getServer(), answerer.networkUuid())
                            .toString();
                    final NetTools.Target reached = NetTools.self(caller).flatMap(self -> NetTools.reach(self, far))
                            .orElseThrow();
                    helper.assertTrue(reached.waitMs() >= 150.0,
                            "ping across the call waits what the line does; got " + reached.waitMs() + " ms");
                    DialUpCalls.of(helper.getLevel()).hangUp(helper.getLevel(), caller.getBlockPos(),
                            DialUpCalls.hungUp());
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, answerer).isEmpty()
                                && DialUpCalls.of(helper.getLevel()).callOf(caller.getBlockPos()).isEmpty(),
                        "hung up, the federation ends"))
                .thenSucceed();
    }

    /**
     * Nothing answers a number that is no number, the modem's own, or a modem whose Dial-Up Server takes no calls; and
     * a call drops when the answering computer loses its modem.
     */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void dialling_refusesWhatCannotAnswerAndACallDropsWithTheModem(final GameTestHelper helper) {
        final PersonalComputerBlockEntity caller = network(helper, NEAR_ROW, FRAMES_95,
                ComputingModule.HAYZES_ACCURA_V92.get());
        final PersonalComputerBlockEntity answerer = network(helper, FAR_ROW, FRAMES_95,
                ComputingModule.HAYZES_ACCURA_V92.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(ready(helper, caller) && ready(helper, answerer),
                        "both computers run"))
                .thenExecute(() -> {
                    final DialUpCalls calls = DialUpCalls.of(helper.getLevel());
                    helper.assertTrue(said(calls.dial(helper.getLevel(), caller, "12-34", ""), "is no telephone"),
                            "a number that is none is refused");
                    helper.assertTrue(said(calls.dial(helper.getLevel(), caller, caller.modem().number(), ""),
                            "own number"), "and the modem's own");
                    helper.assertTrue(said(calls.dial(helper.getLevel(), caller, answerer.modem().number(), ""),
                            "does not take calls"), "a modem that takes no calls does not answer");
                    answerer.console().dialUp().setServer(DialUpServer.OFF.allowing(true));
                    helper.assertTrue(calls.dial(helper.getLevel(), caller, answerer.modem().number(), "").isEmpty(),
                            "once it answers, the call starts");
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, answerer).isPresent(), "the call is up"))
                .thenExecute(() -> answerer.getHardware().setStackInSlot(PCI_SEAT, ItemStack.EMPTY))
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, answerer).isEmpty()
                                && DialUpCalls.of(helper.getLevel()).callOf(caller.getBlockPos()).isEmpty(),
                        "the answering modem pulled out, the call drops"))
                .thenSucceed();
    }

    /**
     * PC Elsewhere calls a host by its telephone number (computers/docs/design/programs.md): the first call dials it,
     * and once the modems agree the next reaches the computer whose modem answered, whose picture the telephone line
     * makes grey, with no port of its network forwarded; a caller the Dial-Up Server lets call nothing is turned away.
     */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void pcElsewhere_reachesAHostByItsTelephoneNumber(final GameTestHelper helper) {
        final PersonalComputerBlockEntity caller = network(helper, NEAR_ROW, FRAMES_95,
                ComputingModule.HAYZES_ACCURA_V92.get());
        final PersonalComputerBlockEntity host = network(helper, FAR_ROW, FRAMES_95,
                ComputingModule.HAYZES_ACCURA_V92.get());
        final ServerPlayer steve = GameTestPlayers.connected(helper, "steve");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(ready(helper, caller) && ready(helper, host),
                        "both computers run"))
                .thenExecute(() -> {
                    host.console().install("jsc:pc_elsewhere");
                    host.console().dialUp().setServer(DialUpServer.OFF.allowing(true));
                    final RemoteConnect.Outcome nobody = call(helper, steve, caller, "555-9999");
                    helper.assertTrue(nobody.refusal() != null && nobody.refusal().english().contains("NO ANSWER"),
                            "a number no modem has does not answer; got " + nobody.refusal());
                    final RemoteConnect.Outcome first = call(helper, steve, caller, host.modem().number());
                    helper.assertTrue(first.refusal() != null && first.refusal().english().contains("Dialling")
                            && DialUpCalls.of(helper.getLevel()).callOf(caller.getBlockPos()).isPresent(),
                            "the host's number is dialled; got " + first.refusal());
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, host).isPresent(), "the call is up"))
                .thenExecute(() -> {
                    final RemoteConnect.Outcome on = call(helper, steve, caller, host.modem().number());
                    helper.assertTrue(on.refusal() == null && Hosts.addressOf(host).equals(on.far()),
                            "with the call up, the number reaches the host; refused with " + on.refusal());
                    helper.assertValueEqual(on.line(), RemoteLine.TELEPHONE, "the line it is reached over");
                    RemoteSessions.end(steve.getUUID());
                    host.console().dialUp().setServer(DialUpServer.OFF.allowing(true).withRights(
                            DialUpServer.OFF.rights().with(WanRight.CALL, false)));
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, host)
                        .filter(way -> !way.allows(WanRight.CALL)).isPresent(), "the host's owner forbids calls"))
                .thenExecute(() -> {
                    final RemoteConnect.Outcome forbidden = call(helper, steve, caller, host.modem().number());
                    helper.assertTrue(forbidden.refusal() != null && forbidden.far() == null,
                            "and the number reaches nothing any more");
                    GameTestPlayers.leave(steve);
                })
                .thenSucceed();
    }

    /** On Linux, pppd passive answers and wvdial dials what /etc/wvdial.conf says; poff hangs up. */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void wvdialAndPoff_dialFromLinuxToAModemPppdAnswers(final GameTestHelper helper) {
        final PersonalComputerBlockEntity caller = network(helper, NEAR_ROW, DEBIAN,
                ComputingModule.HAYZES_ACCURA_V92.get());
        final PersonalComputerBlockEntity answerer = network(helper, FAR_ROW, DEBIAN,
                ComputingModule.HAYZES_ACCURA_V92.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(ready(helper, caller) && ready(helper, answerer),
                        "both computers run"))
                .thenExecute(() -> {
                    final TerminalAt far = new TerminalAt(answerer, helper.getLevel());
                    final String answering = far.type("pppd passive password secret");
                    helper.assertTrue(answering.contains("Waiting for a call") && answerer.console().dialUp()
                            .server().allow(), "pppd passive answers; got " + answering);
                    final TerminalAt near = new TerminalAt(caller, helper.getLevel());
                    near.type("echo '[Dialer Defaults]' > /etc/wvdial.conf");
                    near.type("echo 'Phone = " + answerer.modem().number() + "' >> /etc/wvdial.conf");
                    near.type("echo 'Username = steve' >> /etc/wvdial.conf");
                    near.type("echo 'Password = guess' >> /etc/wvdial.conf");
                    near.type("wvdial");
                })
                .thenWaitUntil(() -> helper.assertTrue(caller.console().glass().stream()
                                .anyMatch(line -> line.text().contains("did not accept")),
                        "a password turned down is said at the terminal once the modems have agreed"))
                .thenExecute(() -> {
                    final TerminalAt near = new TerminalAt(caller, helper.getLevel());
                    near.type("echo 'Password = secret' >> /etc/wvdial.conf");
                    final String dialled = near.type("wvdial");
                    helper.assertTrue(dialled.contains("--> Waiting for carrier.") && dialled.contains("poff hangs up"),
                            "wvdial dials and leaves the call to come up; got " + dialled);
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, answerer).isPresent(), "the call is up"))
                .thenExecute(() -> {
                    final String hung = new TerminalAt(caller, helper.getLevel()).type("poff");
                    helper.assertTrue(!hung.contains("No pppd"), "poff hangs up the call; got " + hung);
                    final String again = new TerminalAt(caller, helper.getLevel()).type("poff");
                    helper.assertTrue(again.contains("No pppd is running"), "with none, poff says so; got " + again);
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, answerer).isEmpty(), "the call is over"))
                .thenSucceed();
    }

    /**
     * A federated network that lets this one call its computers is worked from here: ssh opens a shell on one of them
     * by its full name and is cut off as the federation ends, scp carries files and folders both ways, and the prompt
     * and IQL say which networks there are.
     */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void sshAndScp_reachAComputerOfAFederatedNetwork(final GameTestHelper helper) {
        final PersonalComputerBlockEntity caller = network(helper, NEAR_ROW, DEBIAN,
                ComputingModule.HAYZES_ACCURA_V92.get());
        final PersonalComputerBlockEntity answerer = network(helper, FAR_ROW, DEBIAN,
                ComputingModule.HAYZES_ACCURA_V92.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(ready(helper, caller) && ready(helper, answerer),
                        "both computers run"))
                .thenExecute(() -> {
                    answerer.console().dialUp().setServer(DialUpServer.OFF.allowing(true));
                    final Optional<Text> refused = DialUpCalls.of(helper.getLevel()).dial(helper.getLevel(), caller,
                            answerer.modem().number(), "");
                    helper.assertTrue(refused.isEmpty(), "the call starts");
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, answerer).isPresent(), "the call is up"))
                .thenExecute(() -> {
                    final String far = NetTools.self(answerer).flatMap(NetTools::hostOf).orElseThrow()
                            .fqdn(helper.getLevel(), answerer.networkUuid());
                    final String domain = far.substring(far.indexOf('.') + 1);
                    final TerminalAt near = new TerminalAt(caller, helper.getLevel());
                    final TerminalAt there = new TerminalAt(answerer, helper.getLevel());
                    final String listed = near.type("net list");
                    helper.assertTrue(listed.contains(domain) && listed.contains("0.2 it/t"),
                            "net list names the network called; got " + listed);
                    final String queried = near.type("iql QUERY networks");
                    helper.assertTrue(!queried.contains("no rows") && !queried.contains("no table"),
                            "and so does IQL's networks table; got " + queried);
                    near.type("echo hello > note.txt");
                    final String sent = near.type("scp note.txt " + far + ":");
                    helper.assertTrue(sent.contains("100%") && there.type("cat note.txt").contains("hello"),
                            "scp puts the file in the home folder there; got " + sent);
                    there.type("mkdir box");
                    there.type("echo inside > box/a.txt");
                    helper.assertTrue(near.type("scp " + far + ":box .").contains("not a regular file"),
                            "a folder goes only with -r");
                    final String brought = near.type("scp -r " + far + ":box .");
                    helper.assertTrue(near.type("cat box/a.txt").contains("inside"),
                            "and with it, all that is in it; got " + brought);
                    helper.assertTrue(near.type("ssh nobody." + domain).contains("Could not resolve hostname"),
                            "a name nobody has is said to be one");
                    final String opened = near.type("ssh " + far);
                    helper.assertTrue(opened.contains("Connected to " + far), "ssh connects; got " + opened);
                    final SshTerminal.Session session = SshTerminal.open(caller, helper.getLevel());
                    helper.assertTrue(session != null && session.terminal() == answerer,
                            "to the computer of the other network");
                    DialUpCalls.of(helper.getLevel()).hangUp(helper.getLevel(), caller.getBlockPos(),
                            DialUpCalls.hungUp());
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, answerer).isEmpty(), "the call is over"))
                .thenExecute(() -> helper.assertTrue(SshTerminal.open(caller, helper.getLevel()) == null,
                        "and the session with it"))
                .thenSucceed();
    }

    /** On FreeBSD, ppp -background dials a label of /etc/ppp/ppp.conf, and pppctl tells of the call and ends it. */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void pppAndPppctl_dialFromFreeBsdAndHangUp(final GameTestHelper helper) {
        final PersonalComputerBlockEntity caller = network(helper, NEAR_ROW, FREEBSD,
                ComputingModule.HAYZES_ACCURA_V92.get());
        final PersonalComputerBlockEntity answerer = network(helper, FAR_ROW, FRAMES_95,
                ComputingModule.HAYZES_ACCURA_V92.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(ready(helper, caller) && ready(helper, answerer),
                        "both computers run"))
                .thenExecute(() -> {
                    answerer.console().dialUp().setServer(DialUpServer.OFF.allowing(true));
                    final TerminalAt near = new TerminalAt(caller, helper.getLevel());
                    helper.assertTrue(near.type("ppp -background iron").contains("ppp.conf"),
                            "without its file ppp says so");
                    near.type("echo 'iron:' > /etc/ppp/ppp.conf");
                    near.type("echo ' set phone " + answerer.modem().number() + "' >> /etc/ppp/ppp.conf");
                    final String dialled = near.type("ppp -background iron");
                    helper.assertTrue(dialled.contains("Working in background mode"),
                            "ppp dials the label; got " + dialled);
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, answerer).isPresent(), "the call is up"))
                .thenExecute(() -> {
                    final TerminalAt near = new TerminalAt(caller, helper.getLevel());
                    final String shown = near.type("pppctl /var/run/ppp show");
                    helper.assertTrue(shown.contains("opened") && shown.contains("56,000"),
                            "pppctl show tells of the call; got " + shown);
                    near.type("pppctl /var/run/ppp quit");
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, caller, answerer).isEmpty(),
                        "pppctl quit hangs up"))
                .thenSucceed();
    }

    // helpers

    /*
     * A network on row {@code z}: a running Mainframe, its cable to a router, and a Legacy Personal Computer with
     * {@code os} and that modem in its PCI slot.
     */
    private static PersonalComputerBlockEntity network(final GameTestHelper helper, final int z,
                                                       final ResourceLocation os, final Item modem) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(new BlockPos(1, 2, z));
        world.setBlock(new BlockPos(2, 2, z), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, z), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, z), ComputingModule.ETHERNET_CABLE);
        final BlockPos at = new BlockPos(5, 2, z);
        helper.setBlock(at, ComputingModule.LEGACY_PERSONAL_COMPUTER.get());
        NetworkFixtures.faceRearTowardCable(helper, at);
        final PersonalComputerBlockEntity pc = helper.getBlockEntity(at);
        final ItemStackHandler hardware = pc.getHardware();
        hardware.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_PENTIX_4_560.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_DDR_1024.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT, new ItemStack(HardwareItems.PSU_500B.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        hardware.setStackInSlot(PCI_SEAT, new ItemStack(modem));
        pc.installOs(os);
        pc.togglePower();
        return pc;
    }

    /* Whether {@code pc} runs on a network of its own Mainframe, with its modem given a number. */
    private static boolean ready(final GameTestHelper helper, final PersonalComputerBlockEntity pc) {
        final InstalledModem modem = pc.modem();
        if (!pc.isRunning() || pc.networkUuid() == null || modem == null || !TelephoneNumbers.valid(modem.number())) {
            return false;
        }
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(helper.getLevel(), pc.networkUuid());
        return mainframe != null && mainframe.ownsANetwork();
    }

    private static Optional<FederationPath> path(final GameTestHelper helper, final PersonalComputerBlockEntity from,
                                                 final PersonalComputerBlockEntity to) {
        if (from.networkUuid() == null || to.networkUuid() == null) {
            return Optional.empty();
        }
        return WanFederation.of(helper.getLevel()).path(from.networkUuid(), to.networkUuid(),
                helper.getLevel().getGameTime());
    }

    /* PC Elsewhere's Call from {@code from} at what was typed in its field, its session in a window. */
    private static RemoteConnect.Outcome call(final GameTestHelper helper, final ServerPlayer player,
                                              final PersonalComputerBlockEntity from, final String typed) {
        return RemoteConnect.connect(helper.getLevel(), player, from, Hosts.addressOf(from), typed,
                RemoteProtocol.PC_ELSEWHERE, true);
    }

    /* Why the call {@code caller} dialled last was turned down, as its window would hear of it. */
    private static Text refusal(final GameTestHelper helper, final PersonalComputerBlockEntity caller) {
        return caller.console().dialUp().takeRefusal(helper.getLevel().getGameTime());
    }

    private static boolean said(final Optional<Text> refusal, final String words) {
        return refusal.map(text -> text.english().contains(words)).orElse(false);
    }
}
