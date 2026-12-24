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
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.virt.GuestHosts;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A Solarix zone is a computer of its own on the network while it runs: a host with its own name, programs of its own
 * apart from its machine's, and a shell that zlogin opens inside it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class GuestZoneGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final String ZONE = "web";
    private static final ResourceLocation SOLARIX = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "solarix_10");
    /* A program that keeps running until its computer stops it. */
    private static final String KEEPER = """
            using System.*;
            using System.Threading.*;
            namespace Programs;
            class Keeper {
                static void Main() {
                    while (true) {
                        Thread.Sleep(5);
                    }
                }
            }
            """;

    private GuestZoneGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void zone_isAComputerOfItsOwnWithItsOwnPrograms(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper)
                .placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity machine = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(5, 2, 2), SOLARIX);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final TerminalAt terminal = new TerminalAt(machine, helper.getLevel());
                    terminal.type("zonecfg -z " + ZONE + " create");
                    terminal.type("zoneadm -z " + ZONE + " install");
                    terminal.type("zoneadm -z " + ZONE + " boot");
                })
                .thenWaitUntil(() -> helper.assertTrue(zone(helper, mainframe).isPresent(),
                        "the running zone is a host of the network, by its own name"))
                .thenExecute(() -> {
                    final NetworkHosts.Host zone = zone(helper, mainframe).orElseThrow();
                    helper.assertTrue(zone.guest() != null, "described as a guest of its machine");
                    final IOsHost inside = zone.osHost().orElseThrow();
                    final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Keeper.sgs",
                            KEEPER)));
                    helper.assertTrue(built.ok(), "the keeper compiles");
                    final int zoneHad = inside.programs().view().size();
                    final int machineHad = machine.programs().view().size();
                    helper.assertTrue(inside.programs().start("keeper.asm", built.assembly(), 1, machine).ok(),
                            "a program starts inside the zone");
                    helper.assertTrue(inside.programs().view().size() == zoneHad + 1, "the zone lists it");
                    helper.assertTrue(machine.programs().view().size() == machineHad,
                            "and the machine itself does not: the zone's programs are its own");
                    final TerminalAt terminal = new TerminalAt(machine, helper.getLevel());
                    helper.assertTrue(terminal.type("zlogin " + ZONE).contains("Connected to zone '" + ZONE + "'"),
                            "zlogin opens a shell inside the zone");
                    helper.assertTrue(terminal.type("zlogin nowhere").contains("zone 'nowhere' unknown"),
                            "and names a zone that does not exist");
                })
                .thenSucceed();
    }

    /** A zone goes by the number it booted with until it halts: halting another moves nothing that runs in it. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void haltingAZone_leavesTheOthersAsTheyRun(final GameTestHelper helper) {
        final PersonalComputerBlockEntity machine = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(3, 2, 2), SOLARIX);
        final int[] program = new int[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    for (final String zone : new String[] {ZONE, "db"}) {
                        act(helper, machine, Zones.Verb.CREATE, zone);
                        act(helper, machine, Zones.Verb.INSTALL, zone);
                        act(helper, machine, Zones.Verb.BOOT, zone);
                    }
                    final GuestKey db = GuestKey.zone(Zones.find(Zones.of(machine), "db").number());
                    program[0] = inside(machine, db, inside -> {
                        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile(
                                "Keeper.sgs", KEEPER)));
                        helper.assertTrue(inside.programs().start("keeper.asm", built.assembly(), 1, machine).ok(),
                                "a program starts in the second zone");
                        return inside.programs().view().size();
                    });
                    act(helper, machine, Zones.Verb.HALT, ZONE);
                    helper.assertTrue(Zones.find(Zones.of(machine), "db").number() == db.number(),
                            "the second keeps its number");
                    act(helper, machine, Zones.Verb.BOOT, ZONE);
                    helper.assertTrue(Zones.find(Zones.of(machine), ZONE).number() > db.number(),
                            "and the first, booted again, takes a new one");
                })
                .thenIdle(30)
                .thenExecute(() -> {
                    final GuestKey db = GuestKey.zone(Zones.find(Zones.of(machine), "db").number());
                    helper.assertTrue(inside(machine, db, inside -> inside.programs().view().size()) == program[0],
                            "what ran in it runs on");
                    final GuestKey web = GuestKey.zone(Zones.find(Zones.of(machine), ZONE).number());
                    helper.assertTrue(inside(machine, web, inside -> inside.programs().view().size()) == 0,
                            "and nothing of it is in the other");
                })
                .thenSucceed();
    }

    private static void act(final GameTestHelper helper, final PersonalComputerBlockEntity machine,
                            final Zones.Verb verb, final String zone) {
        final VirtualHosts.Result done = Zones.act(machine, verb, zone, 0, -1);
        helper.assertTrue(done.ok(), verb + " " + zone + ": " + done.message().english());
    }

    /* Asks {@code question} of the guest {@code key} of {@code machine}, as the machine it is. */
    private static <T> T inside(final PersonalComputerBlockEntity machine, final GuestKey key,
                                final Function<IOsHost, T> question) {
        final IOsHost guest = GuestHosts.of(machine, key, machine.nodeUuid());
        return guest.asItself(() -> question.apply(guest));
    }

    /* The network's host that is the zone, once it runs. */
    private static Optional<NetworkHosts.Host> zone(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkHosts.on(helper.getLevel(), mainframe.networkUuid()).stream()
                .filter(host -> host.guest() != null && host.hostname().equalsIgnoreCase(ZONE)).findFirst();
    }
}
