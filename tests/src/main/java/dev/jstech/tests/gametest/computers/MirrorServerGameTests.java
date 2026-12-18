/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.mirror.MirrorAdmin;
import dev.jstech.computers.mirror.MirrorChange;
import dev.jstech.computers.mirror.MirrorDisk;
import dev.jstech.computers.mirror.MirrorIndex;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.sigma.pack.Manifest;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Mirror Server (computers/docs/design/internet.md): a mirror that starts empty fills with what a computer of the
 * network installed, its package manager then installs from it while it offers nothing it does not hold, and a second
 * mirror syncs the first by name.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MirrorServerGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");

    private MirrorServerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void mirrorServer_fillsFromAComputerAndServesTheNetworkWhatItHolds(final GameTestHelper helper) {
        final Network net = network(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer source = new ServerCliComputer(net.source(), helper.getLevel());
                    helper.assertTrue(source.mirrorReachable(), "the empty mirror answers the network");
                    helper.assertTrue(names(source.packagesAvailable()).isEmpty(),
                            "an empty mirror offers nothing; got " + names(source.packagesAvailable()));
                    final MirrorServers.Served served = MirrorAdmin.servedBy(helper.getLevel(), net.mirror())
                            .orElseThrow();
                    helper.assertTrue(MirrorAdmin.uploadComputer(helper.getLevel(), served, MirrorRepositories.DEBIAN,
                            net.source().hostname()), "what the source computer installed starts uploading");
                })
                .thenWaitUntil(() -> helper.assertTrue(MirrorDisk.held(shell(helper, net.mirror()),
                        MirrorRepositories.DEBIAN).containsKey("screenfetch"), "screenfetch is uploaded"))
                .thenExecuteAfter(2, () -> {
                    final ServerCliComputer source = new ServerCliComputer(net.source(), helper.getLevel());
                    helper.assertTrue(names(source.packagesAvailable()).contains("screenfetch"),
                            "the network's package manager now offers what the mirror holds; got "
                                    + names(source.packagesAvailable()));
                    helper.assertTrue(MirrorDisk.lastChange(shell(helper, net.mirror())).how()
                            == MirrorChange.How.UPLOADED, "the mirror says its last change");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void mirrorServer_syncsAnotherMirrorByName(final GameTestHelper helper) {
        final Network net = network(helper);
        net.source().console().install(MirrorServers.PROGRAM.toString());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    MirrorDisk.add(shell(helper, net.mirror()), MirrorRepositories.DEBIAN, List.of(
                            new MirrorIndex.Entry("emacs", "29.2", 41, "editors"),
                            new MirrorIndex.Entry("knot", "2.4", 12, "devel"),
                            new MirrorIndex.Entry("ark", "6.7", 3, "utils")),
                            new MirrorChange(1, 0, 3, MirrorChange.How.UPLOADED, "a disc"));
                    final MirrorServers.Served second = MirrorAdmin.servedBy(helper.getLevel(), net.source())
                            .orElseThrow();
                    helper.assertTrue(MirrorAdmin.syncFrom(helper.getLevel(), second, net.mirror().hostname()),
                            "the second mirror reaches the first by its name");
                    helper.assertTrue(MirrorDisk.upstream(shell(helper, net.source()))
                            .equals(net.mirror().hostname()), "and keeps it to sync from again");
                })
                .thenWaitUntil(() -> helper.assertTrue(MirrorDisk.held(shell(helper, net.source()),
                        MirrorRepositories.DEBIAN).size() == 3, "the second mirror holds what the first does"))
                .thenExecute(() -> helper.assertTrue(MirrorAdmin.missing(helper.getLevel(), MirrorAdmin.servedBy(
                        helper.getLevel(), net.source()).orElseThrow(), MirrorRepositories.DEBIAN).syncable() == 0,
                        "nothing the first holds is still missing on the second"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirrorServer_playerRepositoryServesWhatIsPublishedToIt(final GameTestHelper helper) {
        final Network net = network(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MirrorServers.Served served = MirrorAdmin.servedBy(helper.getLevel(), net.mirror())
                            .orElseThrow();
                    helper.assertTrue(MirrorAdmin.newRepository(helper.getLevel(), served, "alex", "alex", true),
                            "the player's repository is made");
                    helper.assertTrue(!MirrorAdmin.newRepository(helper.getLevel(), served, "alex", "", true),
                            "a second one of the same name is not");
                    final Manifest manifest = new Manifest("hello", "1.0", "alex", "Hello.asm", Manifest.DEFAULT_ICON,
                            1, List.of("Hello.asm"), "Hello", Manifest.PROGRAM);
                    final String packed = new Packed(manifest, Map.of("Hello.asm", "; hello")).write();
                    final ServerCliComputer shell = shell(helper, net.mirror());
                    helper.assertTrue(MirrorDisk.release(shell, MirrorRepositories.player("alex")).admits("alex")
                            && !MirrorDisk.release(shell, MirrorRepositories.player("alex")).admits("steve"),
                            "only its publishers may publish to it");
                    helper.assertTrue(MirrorDisk.publish(shell, MirrorRepositories.player("alex"),
                            new MirrorIndex.Entry("hello", "1.0", 1, "sigma"), packed,
                            new MirrorChange(1, 0, 1, MirrorChange.How.PUBLISHED, "alex")), "hello is published");
                })
                .thenExecuteAfter(2, () -> {
                    final List<ICliComputer.PackageInfo> offered = new ServerCliComputer(net.source(),
                            helper.getLevel()).packagesAvailable();
                    helper.assertTrue(offered.stream().anyMatch(p -> p.name().equals("hello") && p.community()),
                            "the network's computers are offered the player's package; got " + names(offered));
                    helper.assertTrue(MirrorAdmin.view(helper.getLevel(), MirrorAdmin.servedBy(helper.getLevel(),
                            net.mirror()).orElseThrow()).repositories().stream()
                                    .anyMatch(r -> r.repository().id().equals("ppa/alex") && r.held() == 1),
                            "the Mirror Server lists the player's repository with its package");
                })
                .thenSucceed();
    }

    /* A Mainframe's network with two Ubuntu computers: the mirror, and a computer that installed screenfetch. */
    private static Network network(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        TestCables.lay(helper, new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity mirror = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU);
        final PersonalComputerBlockEntity source = world.placeRunningPersonalComputer(new BlockPos(5, 2, 3), UBUNTU);
        mirror.console().install(MirrorServers.PROGRAM.toString());
        source.console().install("jsc:screenfetch");
        return new Network(mirror, source);
    }

    private static ServerCliComputer shell(final GameTestHelper helper, final PersonalComputerBlockEntity pc) {
        return new ServerCliComputer(pc, helper.getLevel());
    }

    private static List<String> names(final List<ICliComputer.PackageInfo> packages) {
        return packages.stream().map(ICliComputer.PackageInfo::name).toList();
    }

    private record Network(PersonalComputerBlockEntity mirror, PersonalComputerBlockEntity source) {
    }
}
