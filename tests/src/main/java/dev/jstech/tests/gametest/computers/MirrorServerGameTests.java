/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.item.TapeItem;
import dev.jstech.computers.machine.HttpAnswer;
import dev.jstech.computers.machine.HttpService;
import dev.jstech.computers.machine.IHttpRequester;
import dev.jstech.computers.machine.PackageService;
import dev.jstech.computers.mirror.MirrorAdmin;
import dev.jstech.computers.mirror.MirrorChange;
import dev.jstech.computers.mirror.MirrorDisk;
import dev.jstech.computers.mirror.MirrorIndex;
import dev.jstech.computers.mirror.MirrorJobs;
import dev.jstech.computers.mirror.MirrorMedia;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.mirror.MirrorRepository;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.operation.payload.OpenInstallerPayload;
import dev.jstech.computers.operation.payload.firmware.NetworkBoot;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.media.InstallMedia;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.sigma.pack.Manifest;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TerminalHand;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import dev.jstech.tests.testkit.computers.WanFixtures;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Mirror Server (computers/docs/design/internet.md): a mirror that starts empty fills with what a computer of the
 * network installed, its package manager then installs from it while it offers nothing it does not hold, and a second
 * mirror syncs the first by name. It serves everything that asks for a Mirror: a system installed by hand, a guided
 * installer's desktops, a boot from the network, and a federated Mainframe that names it. Every package it may serve
 * comes on a disc there is, and a server with nothing but a terminal is filled at its prompt.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MirrorServerGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation UBUNTU = id("ubuntu");
    private static final MirrorChange ADDED = new MirrorChange(1, 0, 1, MirrorChange.How.UPLOADED, "a disc");
    /* The rack row a tape library goes in under the seeded server, and its first tape's front slot. */
    private static final int LIBRARY_ROW = 4;
    private static final int FIRST_TAPE = LIBRARY_ROW * RackLayout.SLOTS_PER_U;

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

    /*
     * A player's repository is synced with the packages themselves, one longer than a file holds among them, and again
     * when its player publishes the next version; a repository others may not sync stays where it is.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void mirrorServer_syncsAPlayersRepositoryWithItsPackages(final GameTestHelper helper) {
        final Network net = network(helper);
        net.source().console().install(MirrorServers.PROGRAM.toString());
        final MirrorRepository alex = MirrorRepositories.player("alex");
        final MirrorRepository steve = MirrorRepositories.player("steve");
        final String first = hello("1.0", "x".repeat(70_000));
        final String next = hello("1.1", "; hello");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MirrorServers.Served served = MirrorAdmin.servedBy(helper.getLevel(), net.mirror())
                            .orElseThrow();
                    MirrorAdmin.newRepository(helper.getLevel(), served, "alex", "alex", true);
                    MirrorAdmin.newRepository(helper.getLevel(), served, "steve", "", false);
                    helper.assertTrue(published(helper, net, alex, "1.0", first)
                            && published(helper, net, steve, "1.0", first), "both are published");
                    helper.assertTrue(first.equals(MirrorDisk.readPackage(shell(helper, net.mirror()), alex, "hello")),
                            "a package longer than a file is read back whole");
                    helper.assertTrue(MirrorAdmin.syncFrom(helper.getLevel(), second(helper, net),
                            net.mirror().hostname()), "the second mirror syncs the first");
                })
                .thenWaitUntil(() -> helper.assertTrue(first.equals(MirrorDisk.readPackage(shell(helper, net.source()),
                        alex, "hello")), "alex's package is on the second mirror, whole"))
                .thenExecute(() -> {
                    final ServerCliComputer ours = shell(helper, net.source());
                    helper.assertTrue(!MirrorDisk.release(ours, alex).admits("steve"),
                            "who may publish to it is the same there");
                    helper.assertTrue(!MirrorDisk.players(ours).contains(steve), "steve's may not be synced");
                    helper.assertTrue(published(helper, net, alex, "1.1", next), "alex publishes the next version");
                    MirrorAdmin.syncNow(helper.getLevel(), second(helper, net));
                })
                .thenWaitUntil(() -> helper.assertTrue(next.equals(MirrorDisk.readPackage(shell(helper, net.source()),
                        alex, "hello")), "and syncing again brings it, with nothing left of the longer one"))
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

    /*
     * A system being installed by hand on a network whose only Mirror is a Mirror Server takes from it what it holds
     * of that system's repository, and nothing it does not hold.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirrorServer_servesASystemBeingInstalledByHand(final GameTestHelper helper) {
        final Network net = network(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    holds(helper, net, MirrorRepositories.ARCH, "screenfetch");
                    net.source().console().startLiveInstall(LiveInstallState.Distro.ARCH, true);
                    final PackageService packages = net.source().services().packages();
                    helper.assertTrue(packages.mirror().reachable(), "the mirror answers the machine being installed");
                    helper.assertTrue(packages.whileInstalling("screenfetch", false) != null,
                            "what it holds for Arch goes into the new system");
                    helper.assertTrue(packages.whileInstalling("vim", false) == null,
                            "and what it does not hold is not found");
                })
                .thenSucceed();
    }

    /* A guided installer offers the desktops the network's Mirror Server holds, by the server's name. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirrorServer_offersItsDesktopsToAGuidedInstaller(final GameTestHelper helper) {
        final Network net = network(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final OsDef fedora = OsRegistry.getOs(id("fedora"));
                    helper.assertTrue(Installers.beginning(net.source(), helper.getLevel(), fedora, 10.0).desktops()
                            .isEmpty(), "an empty mirror has no desktop to offer");
                    holds(helper, net, MirrorRepositories.FEDORA, OsRegistry.getProgram(id("gnome")).commandName());
                    final InstallerFlow flow = Installers.beginning(net.source(), helper.getLevel(), fedora, 10.0);
                    helper.assertValueEqual(flow.mirrorHost(), net.mirror().hostname(), "the Mirror's name");
                    helper.assertValueEqual(flow.desktops().stream().map(InstallerFlow.Desktop::id).toList(),
                            List.of("jsc:gnome"), "the one desktop it holds");
                })
                .thenSucceed();
    }

    /* The firmware boots over the network the boot images a Mirror Server holds, and only those. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirrorServer_bootsTheImagesItHolds(final GameTestHelper helper) {
        final Network net = network(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(NetworkBoot.listing(helper.getLevel(), net.source()) == null,
                            "a mirror with no boot image answers no network boot");
                    holds(helper, net, MirrorRepositories.BOOT, "fedora");
                    final NetworkBoot.Listing listing = NetworkBoot.listing(helper.getLevel(), net.source());
                    helper.assertTrue(listing != null, "with one it does");
                    helper.assertValueEqual(listing.offers().stream().map(NetworkBoot.Offer::id).toList(),
                            List.of("jsc:fedora"), "the systems offered");
                    helper.assertValueEqual(listing.mirror(), net.mirror().hostname(), "the Mirror's name");
                    final Text refused = NetworkBoot.boot(helper.getLevel(), net.source(), "jsc:fedora");
                    helper.assertTrue(refused == null, "and its installer comes up; got "
                            + (refused == null ? "" : refused.english()));
                    final InstallerFlow flow = net.source().installer();
                    helper.assertTrue(flow != null && flow.overNetwork(),
                            "which knows its system comes over the network, whatever is in the machine's drives");
                    final CompoundTag pages = new CompoundTag();
                    Installers.savePlacement(pages, flow);
                    flow.readFrom(null);
                    Installers.restorePlacement(pages, flow);
                    helper.assertTrue(flow.overNetwork(), "and still does when the world comes back");
                    helper.assertTrue(OpenInstallerPayload.of(IHostAddress.NOWHERE, IHostAddress.NOWHERE, flow, 0)
                            .flow().overNetwork(), "as the screen is told");
                })
                .thenSucceed();
    }

    /* What a manager prints names the mirror that answers. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirrorServer_isNamedInWhatThePackageManagerPrints(final GameTestHelper helper) {
        final Network net = network(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    holds(helper, net, MirrorRepositories.DEBIAN, "vim");
                    final TerminalHand hand = new TerminalHand(net.source(), helper.getLevel());
                    final String said = hand.type("sudo apt update");
                    helper.assertTrue(said.contains("mirror://" + net.mirror().hostname()),
                            "apt reads the mirror by its name; got " + said);
                })
                .thenSucceed();
    }

    /**
     * A mirror lists its repositories at its web address, the one its sources lists name, and its service is one of
     * the computer's: listed by systemctl, and stopped by it.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void mirrorServer_isAServiceAndShowsItsRepositoriesOnTheWeb(final GameTestHelper helper) {
        final Network net = network(helper);
        final Map<String, HttpAnswer> pages = new HashMap<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    holds(helper, net, MirrorRepositories.DEBIAN, "vim");
                    final IHttpRequester http = HttpService.forDevice(helper.getLevel(), net.source().networkUuid(),
                            HostIndex.hostnameOf(helper.getLevel(), net.source().networkUuid(),
                                    net.source().hostname()).orElseThrow());
                    for (final String path : List.of("/", "/debian", "/debian/Packages", "/fedora")) {
                        http.requestFor(answer -> pages.put(path, answer), "GET",
                                "http://" + net.mirror().hostname() + path, "", List.of(), false);
                    }
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 4, "the four pages are answered"))
                .thenExecute(() -> {
                    helper.assertTrue(pages.get("/").body().contains("href=\"/debian\""), "its root lists them; got "
                            + pages.get("/"));
                    helper.assertTrue(pages.get("/debian").status() == 200
                            && pages.get("/debian").body().contains("<td>vim</td>"), "each lists what it holds; got "
                            + pages.get("/debian"));
                    helper.assertTrue(pages.get("/debian/Packages").body().startsWith("vim"), "and its index; got "
                            + pages.get("/debian/Packages"));
                    helper.assertFalse(pages.get("/fedora").status() == 200, "but none it does not hold");
                    final TerminalHand hand = new TerminalHand(net.mirror(), helper.getLevel());
                    helper.assertTrue(hand.type("systemctl list-units").contains("mirror-server.service"),
                            "systemctl lists it");
                    hand.type("sudo systemctl stop mirror-server");
                    helper.assertFalse(MirrorServers.serves(net.mirror()), "and stops it");
                })
                .thenSucceed();
    }

    /*
     * A Mainframe with no Mirror on its own network installs from a Mirror Server of a network it is federated with,
     * once its sources list names it by the address that network's DNS gives it.
     */
    @GameTest(template = "wan", timeoutTicks = 600)
    public static void mirrorServer_servesAFederatedNetworksMainframeByItsAddress(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity near = world.placeMainframeWithSystem(WanFixtures.NEAR_MAINFRAME, id("arch"));
        WanFixtures.nearGateway(helper);
        final MainframeBlockEntity far = world.placeMainframeWithSystem(WanFixtures.FAR_MAINFRAME, UBUNTU);
        WanFixtures.farGateway(helper);
        WanFixtures.line(helper);
        far.console().install(MirrorServers.PROGRAM.toString());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(near.networkUuid() != null && far.networkUuid() != null
                        && NetworkDns.reached(helper.getLevel(), near.networkUuid()).contains(far.networkUuid()),
                        "the two networks are federated"))
                .thenExecute(() -> {
                    final ServerCliComputer nearShell = new ServerCliComputer(near, helper.getLevel());
                    helper.assertTrue(!nearShell.mirrorReachable(), "no Mirror on its own network");
                    MirrorDisk.add(new ServerCliComputer(far, helper.getLevel()), MirrorRepositories.ARCH,
                            List.of(new MirrorIndex.Entry("screenfetch", "3.9.1", 4, "utils")), ADDED);
                    final String address = far.hostname() + "." + NetworkDns.zone(helper.getLevel().getServer(),
                            far.networkUuid());
                    helper.assertTrue(nearShell.writeFile("/etc/pacman.d/mirrorlist",
                            "Server = http://" + address + "/arch/$repo/os/$arch").ok(), "the list is written");
                })
                .thenExecuteAfter(2, () -> {
                    final ServerCliComputer nearShell = new ServerCliComputer(near, helper.getLevel());
                    helper.assertTrue(nearShell.mirrorReachable(), "the far network's mirror answers by its address; "
                            + nearShell.mirrorSources());
                    helper.assertTrue(names(nearShell.packagesAvailable()).contains("screenfetch"),
                            "and what it holds is offered; got " + names(nearShell.packagesAvailable()));
                })
                .thenSucceed();
    }

    /*
     * Nothing a Mirror can serve is out of a player's reach: every package of every repository comes on the disc of a
     * system of it or on its program's own, which abandoned buildings hold and the Programmer sells. The desktops come
     * on no disc of their own, so each must be on a system's.
     */
    @GameTest(template = ARENA)
    public static void everyPackage_comesOnADiscThereIs(final GameTestHelper helper) {
        final List<String> nowhere = new ArrayList<>();
        for (final MirrorRepository repository : MirrorRepositories.ALL) {
            final Set<String> brought = new HashSet<>();
            for (final OsDef system : OsRegistry.oses()) {
                MirrorMedia.carried(InstallerStacks.forSystem(system), InstallMedia.forSystem(system.minEra()),
                        repository).forEach(entry -> brought.add(entry.name()));
            }
            for (final ProgramSpec program : OsRegistry.programs()) {
                if (program.installable() && program.kind() != ProgramKind.DESKTOP_ENVIRONMENT) {
                    MirrorMedia.carried(InstallerStacks.forProgram(program), InstallMedia.forProgram(program.era(),
                            program.kind()), repository).forEach(entry -> brought.add(entry.name()));
                }
            }
            for (final MirrorIndex.Entry entry : MirrorRepositories.catalogue(repository)) {
                if (!brought.contains(entry.name())) {
                    nowhere.add(repository.id() + "/" + entry.name());
                }
            }
        }
        helper.assertTrue(nowhere.isEmpty(), "every package comes from somewhere; not " + nowhere);
        helper.succeed();
    }

    /*
     * A Mainframe alone with Arch and a terminal: it takes the Mirror Server off its own disc, fills it at the prompt
     * from the disc Arch was installed from, and pacman installs a desktop from it.
     */
    @GameTest(template = ARENA, timeoutTicks = 1_200)
    public static void mirrorCommand_fillsALoneServerFromTheDiscInItsDrive(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final BlockPos at = new BlockPos(2, 2, 2);
        final MainframeBlockEntity mainframe = world.placeMainframeWithSystem(at, id("arch"));
        // A graphics card gives the machine the peripheral ports its drive links to.
        mainframe.getInventory().setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START,
                new ItemStack(ComputingModule.GPU_HD_7970.get()));
        world.setBlock(at.east(), ComputingModule.CD_DRIVE.get());
        final MediaReaderBlockEntity drive = world.blockEntity(at.east(), MediaReaderBlockEntity.class);
        drive.mediaSlot().setStackInSlot(0, InstallerStacks.forProgram(MirrorServers.PROGRAM));
        final TerminalHand hand = new TerminalHand(mainframe, helper.getLevel());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(helper.absolutePos(at).equals(drive.ownerPos())
                        && mainframe.networkUuid() != null, "the drive links to the Mainframe, on its network"))
                .thenExecute(() -> {
                    helper.assertTrue(hand.type("mirror").contains("command not found"),
                            "a machine with no Mirror Server has no mirror command");
                    final String installed = hand.type("install mirror-server");
                    helper.assertTrue(mainframe.console().isInstalled(MirrorServers.PROGRAM.toString()),
                            "it installs from its disc; got " + installed);
                    final String empty = hand.type("mirror");
                    helper.assertTrue(empty.contains("It holds nothing yet"), "it starts empty; got " + empty);
                    drive.mediaSlot().setStackInSlot(0, InstallerStacks.forSystem(id("arch")));
                    final String offered = hand.type("mirror upload");
                    helper.assertTrue(offered.contains("arch") && offered.contains("boot"),
                            "the disc has packages of Arch and its boot image; got " + offered);
                    final String unknown = hand.type("mirror upload slackware");
                    helper.assertTrue(unknown.contains("there is no repository slackware"),
                            "a repository nobody keeps is refused; got " + unknown);
                    final String uploading = hand.type("mirror upload arch");
                    helper.assertTrue(uploading.contains("uploading"), "it uploads them; got " + uploading);
                })
                .thenWaitUntil(() -> helper.assertTrue(MirrorJobs.of(mainframe.nodeUuid()).isEmpty(),
                        "the upload to end"))
                .thenExecute(() -> {
                    final String status = hand.type("mirror status");
                    helper.assertTrue(status.contains("arch") && status.contains(" of "),
                            "status says how much of Arch it holds; got " + status);
                    final String missing = hand.type("mirror missing arch");
                    helper.assertTrue(missing.contains("its installation disc") && !missing.contains("cinnamon"),
                            "what it lacks comes on discs of its own, and no desktop is lacking; got " + missing);
                    final String made = hand.type("mirror new alex");
                    helper.assertTrue(made.contains("made ppa/alex"), "a player's repository is made; got " + made);
                    final String said = hand.yes("pacman -S cinnamon");
                    helper.assertTrue(id("cinnamon").equals(mainframe.installedDesktopId()),
                            "and pacman installs a desktop from it; got " + said);
                })
                .thenSucceed();
    }

    /* Several packages on one line are set up one after the other, and a name that is no package stops them all. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void packageManager_installsAndRemovesEveryPackageNamedOnTheLine(final GameTestHelper helper) {
        final Network net = network(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    holds(helper, net, MirrorRepositories.DEBIAN, "vim", "emacs");
                    final TerminalHand hand = new TerminalHand(net.source(), helper.getLevel());
                    final String none = hand.type("apt install vim nothing emacs");
                    helper.assertTrue(none.contains("E: unable to locate package nothing")
                                    && !net.source().console().isInstalled("jsc:vim"),
                            "a name that is no package stops them all; got " + none);
                    final String said = hand.type("sudo apt install -y vim emacs");
                    helper.assertTrue(net.source().console().isInstalled("jsc:vim")
                                    && net.source().console().isInstalled("jsc:emacs"),
                            "both are installed; got " + said);
                    final String gone = hand.type("apt remove vim emacs");
                    helper.assertTrue(!net.source().console().isInstalled("jsc:vim")
                                    && !net.source().console().isInstalled("jsc:emacs"),
                            "and both are taken off; got " + gone);
                })
                .thenSucceed();
    }

    /* A tape library with two complete mirrors: once the first is held, restoring goes on to the second. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void mirrorRestore_goesOnToTheTapeWhoseRepositoryIsLacking(final GameTestHelper helper) {
        NetworkFixtures.storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerRackBlockEntity rack = NetworkFixtures.seededRack(helper);
                    rack.getServers().insertItem(LIBRARY_ROW, new ItemStack(ComputingModule.TAPE_LIBRARY.get()),
                            false);
                    rack.getFrontSlots().insertItem(FIRST_TAPE, tapeOf(MirrorRepositories.DEBIAN), false);
                    rack.getFrontSlots().insertItem(FIRST_TAPE + 1, tapeOf(MirrorRepositories.ARCH), false);
                    rack.unitHost(0).installOs(id("debian"));
                    rack.unitHost(0).console().install(MirrorServers.PROGRAM.toString());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final IOsHost server = NetworkFixtures.seededRack(helper).unitHost(0);
                    final MirrorServers.Served served = MirrorAdmin.servedBy(helper.getLevel(), server).orElseThrow();
                    final MirrorAdmin.TapeFind first = MirrorAdmin.tapeIn(helper.getLevel(), served).orElseThrow();
                    helper.assertTrue(first.slot() == 1 && first.repository().equals(MirrorRepositories.DEBIAN),
                            "an empty mirror starts with the first tape; got " + first);
                    helper.assertTrue(served.onIt(helper.getLevel(), shell -> MirrorDisk.add(shell,
                            MirrorRepositories.DEBIAN, MirrorRepositories.catalogue(MirrorRepositories.DEBIAN),
                            ADDED)), "the mirror takes all of Debian");
                    final MirrorAdmin.TapeFind next = MirrorAdmin.tapeIn(helper.getLevel(), served).orElseThrow();
                    helper.assertTrue(next.slot() == 2 && next.repository().equals(MirrorRepositories.ARCH),
                            "with Debian whole, the next tape is the one to read; got " + next);
                    helper.assertTrue(MirrorAdmin.restore(helper.getLevel(), served)
                            && MirrorJobs.of(served.node()).isPresent(), "and restoring reads it");
                })
                .thenSucceed();
    }

    /* The tape with every repository on it: restoring it leaves nothing for the mirror to ask for. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void mirrorRestore_ofTheWholeMirrorsTapeReadsEveryRepository(final GameTestHelper helper) {
        NetworkFixtures.storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerRackBlockEntity rack = NetworkFixtures.seededRack(helper);
                    rack.getServers().insertItem(LIBRARY_ROW, new ItemStack(ComputingModule.TAPE_LIBRARY.get()),
                            false);
                    rack.getFrontSlots().insertItem(FIRST_TAPE, TapeItem.withMirror(
                            new ItemStack(ComputingModule.LTO6_TAPE.get()), MirrorRepositories.EVERYTHING), false);
                    rack.unitHost(0).installOs(id("debian"));
                    rack.unitHost(0).console().install(MirrorServers.PROGRAM.toString());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final IOsHost server = NetworkFixtures.seededRack(helper).unitHost(0);
                    final MirrorServers.Served served = MirrorAdmin.servedBy(helper.getLevel(), server).orElseThrow();
                    final MirrorAdmin.TapeFind found = MirrorAdmin.tapeIn(helper.getLevel(), served).orElseThrow();
                    helper.assertTrue(found.repositories().size() > 1
                                    && found.repositories().contains(MirrorRepositories.DEBIAN)
                                    && found.repositories().contains(MirrorRepositories.ARCH),
                            "one tape, every repository; got " + found);
                    helper.assertTrue(MirrorAdmin.restore(helper.getLevel(), served), "and restoring reads them");
                    for (final MirrorRepository repository : found.repositories()) {
                        helper.assertTrue(served.onIt(helper.getLevel(), shell -> MirrorDisk.add(shell, repository,
                                MirrorRepositories.catalogue(repository), ADDED)), "the disk takes " + repository);
                    }
                    helper.assertFalse(MirrorAdmin.restore(helper.getLevel(), served),
                            "a mirror that holds them all has nothing to read from it");
                })
                .thenSucceed();
    }

    /* An LTO-6 tape holding {@code repository} complete, as a datacenter kept it. */
    private static ItemStack tapeOf(final MirrorRepository repository) {
        final ItemStack tape = new ItemStack(ComputingModule.LTO6_TAPE.get());
        tape.set(ComputingComponents.MIRROR_TAPE.get(), repository.id());
        return tape;
    }

    /* Puts {@code names} into {@code repository} of the network's mirror. */
    private static void holds(final GameTestHelper helper, final Network net, final MirrorRepository repository,
                              final String... names) {
        final List<MirrorIndex.Entry> entries = new ArrayList<>();
        for (final String name : names) {
            entries.add(new MirrorIndex.Entry(name, "1.0", 4, "utils"));
        }
        helper.assertTrue(MirrorDisk.add(shell(helper, net.mirror()), repository, entries, ADDED),
                "the mirror takes " + entries);
    }

    /* The Mirror Server on the network's other computer. */
    private static MirrorServers.Served second(final GameTestHelper helper, final Network net) {
        return MirrorAdmin.servedBy(helper.getLevel(), net.source()).orElseThrow();
    }

    /* A player's package named hello, at {@code version}, whose one file is {@code text}. */
    private static String hello(final String version, final String text) {
        return new Packed(new Manifest("hello", version, "alex", "Hello.asm", Manifest.DEFAULT_ICON, 1,
                List.of("Hello.asm"), "Hello", Manifest.PROGRAM), Map.of("Hello.asm", text)).write();
    }

    /* Publishes {@code packed} as hello {@code version} into the player's repository of the network's mirror. */
    private static boolean published(final GameTestHelper helper, final Network net, final MirrorRepository repository,
                                     final String version, final String packed) {
        return MirrorDisk.publish(shell(helper, net.mirror()), repository, new MirrorIndex.Entry("hello", version, 1,
                "sigma"), packed, new MirrorChange(1, 0, 1, MirrorChange.How.PUBLISHED, "alex"));
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath("jsc", path);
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
