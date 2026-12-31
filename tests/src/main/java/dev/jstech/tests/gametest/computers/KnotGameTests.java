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
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.knot.KnotFolder;
import dev.jstech.computers.knot.KnotHistory;
import dev.jstech.computers.knot.KnotHub;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Action;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Head;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Matter;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.View;
import dev.jstech.computers.operation.payload.knot.KnotHubPayloads;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.rack.ServerConsoles;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.TestShell.text;

/**
 * Knot on machines of a network (computers/docs/design/programs.md): a repository in a folder worked at the prompt and
 * sent to a KnotHub, what the hub's pages answer and to whom, and the hub an older world kept.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class KnotGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final BlockPos PC = new BlockPos(5, 2, 5);
    private static final String TRAINS = "using Sigma;\n\nvar cars = 3;\nNetwork.Send(cars);\n";

    private KnotGameTests() {
    }

    /** What the other tests stand on: a server that runs KnotHub, and a computer with Knot, on one network. */
    private record Base(ServerRackBlockEntity rack, PersonalComputerBlockEntity pc) {

        private KnotHub hub() {
            return this.rack.knotAt(0);
        }

        private String address(final GameTestHelper helper) {
            // Neither is on a network yet in the first ticks.
            if (this.pc.networkUuid() == null || this.rack.unitHost(0).nodeUuid() == null) {
                return "";
            }
            return HostIndex.nodeOf(helper.getLevel(), this.pc.networkUuid(), this.rack.unitHost(0).nodeUuid())
                    .map(NetworkHosts.Host::hostname).orElse("");
        }

        /** What a page of the hub answers {@code me}, after it went over the wire and came back. */
        private View asked(final GameTestHelper helper, final String me, final String target, final Action action,
                           final String... words) {
            final RegistryFriendlyByteBuf wire = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                    helper.getLevel().registryAccess());
            KnotHubPayload.Ask.STREAM_CODEC.encode(wire, new KnotHubPayload.Ask(this.pc.hostAddress(),
                    this.address(helper), 80, target, action, List.of(words)));
            final View view = KnotHubPayloads.answer(KnotHubPayload.Ask.STREAM_CODEC.decode(wire), me,
                    helper.getLevel());
            helper.assertTrue(view != null, "the hub answers " + target);
            wire.clear();
            View.STREAM_CODEC.encode(wire, view);
            final View read = View.STREAM_CODEC.decode(wire);
            // What it says is a key once over the wire; the words are the ones it was sent with.
            return new View(read.host(), read.urlHost(), read.target(), read.hub(), read.me(), view.note(), read.go(),
                    read.found(), read.page());
        }
    }

    private static Base base(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = world.placeSeededRack(new BlockPos(3, 2, 2), Direction.EAST);
        rack.unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath("jsc", "debian"));
        TestCables.lay(helper, new BlockPos(2, 2, 3), ComputingModule.HBW_CABLE);
        TestCables.lay(helper, new BlockPos(2, 2, 4), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(2, 2, 5), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(3, 2, 5), ComputingModule.ETHERNET_CABLE);
        world.setBlock(new BlockPos(4, 2, 5), ComputingModule.ETHERNET_CABLE);
        return new Base(rack, world.placeRunningPersonalComputer(PC));
    }

    private static void install(final Base base) {
        base.rack().consoleOf(0).install(Programs.KNOT_HUB.toString());
        base.pc().console().install(Programs.KNOT.toString());
    }

    private static String said(final ServerCliComputer cli, final String line) {
        return text(CliCommands.shellFor(cli, 80).run(line, cli));
    }

    /** A folder made a repository, sent to a hub, branched, and two branches settled where both changed a line. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void knot_atThePromptKeepsBranchesAndSettlesThem(final GameTestHelper helper) {
        final Base base = base(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(!base.address(helper).isEmpty(), "the two are on one network"))
                .thenExecuteAfter(SETTLE, () -> {
                    install(base);
                    final ServerCliComputer cli = new ServerCliComputer(base.pc(), helper.getLevel());
                    base.hub().create(cli.knot().author(), "netdesk", new KnotHub.Start("", true, false, true, true),
                            0L);
                    helper.assertTrue(said(cli, "knot status").contains("KnotHub on"),
                            "a folder in no repository has the hub's own to look at");
                    helper.assertTrue(said(cli, "knot init").contains("Empty repository in"), "knot init begins one");
                    cli.writeFile("trains.sgs", TRAINS);
                    helper.assertTrue(said(cli, "knot status").contains("not added  trains.sgs"),
                            "a file nobody added");
                    said(cli, "knot add trains.sgs");
                    final String first = said(cli, "knot commit -m \"First commit\"");
                    helper.assertTrue(first.contains("[main ") && first.contains("First commit, 1 file"),
                            "the commit says its branch and its files; got " + first);
                    final String address = "http://" + base.address(helper) + "/" + cli.knot().author() + "/netdesk";
                    said(cli, "knot remote add origin " + address);
                    final String pushed = said(cli, "knot push origin main");
                    helper.assertTrue(pushed.contains("new branch  main -> main"), "the push makes it; got " + pushed);
                    said(cli, "knot switch -c faster-trains");
                    cli.writeFile("trains.sgs", TRAINS.replace("cars = 3", "cars = 5"));
                    said(cli, "knot add .");
                    said(cli, "knot commit -m \"Five cars\"");
                    said(cli, "knot switch main");
                    helper.assertValueEqual(cli.readFile("trains.sgs").message().english(), TRAINS,
                            "the file is as main has it");
                    cli.writeFile("trains.sgs", TRAINS.replace("cars = 3", "cars = 4"));
                    said(cli, "knot add .");
                    said(cli, "knot commit -m \"Four cars\"");
                    final String merge = said(cli, "knot merge faster-trains");
                    helper.assertTrue(merge.contains("trains.sgs: both sides changed line 3")
                            && merge.contains("knot merge --abort"), "the line both changed; got " + merge);
                    helper.assertTrue(cli.readFile("trains.sgs").message().english().contains("<<<<<<<"),
                            "both sides stand in the file between marks");
                    helper.assertTrue(said(cli, "knot add trains.sgs").contains("still has both sides"),
                            "a file still with its marks is not taken");
                    cli.writeFile("trains.sgs", TRAINS.replace("cars = 3", "cars = 9"));
                    said(cli, "knot add trains.sgs");
                    said(cli, "knot commit -m Settled");
                    final String log = said(cli, "knot log --graph");
                    helper.assertTrue(log.contains("Settled") && log.contains("|\\") && log.contains("Five cars"),
                            "the log draws the branch; got " + log);
                    helper.assertTrue(said(cli, "knot status").contains("3 commits ahead of origin"),
                            "it says how far ahead it is; got " + said(cli, "knot status"));
                    said(cli, "knot push");
                    final KnotHub.Repo repo = base.hub().repo(cli.knot().author(), "netdesk");
                    helper.assertTrue(new KnotHistory(repo.shelf()).text(repo.at("main"), "trains.sgs")
                            .contains("cars = 9"), "the hub has what was settled");
                    // Another folder clones it and has the whole history.
                    said(cli, "knot clone " + address + " other");
                    helper.assertTrue(cli.readFile("other/trains.sgs").message().english().contains("cars = 9"),
                            "a clone has the files");
                })
                .thenSucceed();
    }

    /** The hub's pages: who sees what, and what a page's buttons do. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void knotHub_pagesDoWhatTheirButtonsSay(final GameTestHelper helper) {
        final Base base = base(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(!base.address(helper).isEmpty(), "the two are on one network"))
                .thenExecuteAfter(SETTLE, () -> {
                    install(base);
                    final View made = base.asked(helper, "ada", "/ada", Action.CREATE, "crane", "Moves it", "1", "1",
                            "1", "1");
                    helper.assertValueEqual(made.go(), "/ada/crane", "a new repository leads to its page");
                    final Head head = made.page().head().orElseThrow();
                    helper.assertTrue(head.may(Head.OWNS) && head.count(Head.COMMITS) == 1
                            && made.page().text().startsWith("# crane"), "it begins with a README");
                    helper.assertTrue(base.asked(helper, "ada", "/ada", Action.CREATE, "two words", "", "1", "0", "1",
                            "1").go().isEmpty(), "a name with a space is refused");
                    base.asked(helper, "ada", "/ada", Action.CREATE, "plans", "", "0", "1", "1", "1");
                    helper.assertTrue(!base.asked(helper, "grace", "/ada/plans", Action.VIEW).found(),
                            "a private one is not there for anybody else");
                    helper.assertValueEqual(base.asked(helper, "grace", "/", Action.VIEW).page().cards().size(), 1,
                            "nor in the lists");
                    base.asked(helper, "ada", "/ada/plans/settings", Action.LET, "grace", "1");
                    helper.assertTrue(base.asked(helper, "grace", "/ada/plans", Action.VIEW).found(),
                            "until its owner lets them");
                    base.asked(helper, "grace", "/ada/crane", Action.STAR);
                    final View issue = base.asked(helper, "grace", "/ada/crane/issues", Action.ISSUE, "It sticks",
                            "Halfway up.");
                    helper.assertValueEqual(issue.go(), "/ada/crane/issues/1", "an issue leads to its page");
                    base.asked(helper, "ada", "/ada/crane/issues/1", Action.SAY, "1", "Oil it.");
                    final View closed = base.asked(helper, "ada", "/ada/crane/issues/1", Action.CLOSE, "1");
                    helper.assertTrue(closed.page().said().size() == 2
                            && closed.page().matters().getFirst().state() == Matter.CLOSED, "said and closed");
                    helper.assertValueEqual(base.asked(helper, "linus", "/ada/crane/issues/1", Action.REOPEN, "1")
                            .note().english(), KnotHubPayloads.NOT_YOURS.text().english(), "not a stranger's to open");
                    // A fork, a branch of it asked to come in, and brought in by the owner.
                    helper.assertValueEqual(base.asked(helper, "grace", "/ada/crane", Action.FORK).go(), "/grace/crane",
                            "the fork is theirs");
                    final KnotHub.Repo fork = base.hub().repo("grace", "crane");
                    KnotHub.commit(fork.shelf(), KnotFolder.MAIN, Map.of("crane.sgs", TRAINS), "grace", 1L,
                            "The crane");
                    final View asked = base.asked(helper, "grace", "/ada/crane/merges", Action.ASK, "The crane itself",
                            "grace/crane", "main", "main");
                    helper.assertValueEqual(asked.go(), "/ada/crane/merges/2", "a merge leads to its page");
                    helper.assertTrue(asked.page().able() && asked.page().compared().size() == 1,
                            "it says it comes in as it is, and what changes");
                    helper.assertValueEqual(base.asked(helper, "ada", "/-/waiting", Action.VIEW).page().matters()
                            .size(), 1, "it waits for the owner");
                    final View brought = base.asked(helper, "ada", "/ada/crane/merges/2", Action.BRING, "2");
                    helper.assertValueEqual(brought.page().matters().getFirst().state(), Matter.MERGED, "it is in");
                    final View code = base.asked(helper, "ada", "/ada/crane", Action.VIEW);
                    helper.assertValueEqual(code.page().entries().stream().map(KnotHubPayload.Entry::name).toList(),
                            List.of("README.md", "crane.sgs"), "the files after it");
                    helper.assertValueEqual(code.page().entries().getLast().title(), "The crane",
                            "each with the commit that changed it");
                    helper.assertValueEqual(code.page().head().orElseThrow().languages().getFirst().name(), "Sigma#",
                            "what it is written in");
                    final View packed = base.asked(helper, "ada", "/ada/crane", Action.DOWNLOAD, "main");
                    helper.assertTrue(packed.note().english().contains("crane.ark"), "it comes as one archive; got "
                            + packed.note().english());
                    base.asked(helper, "grace", "/ada/crane/settings", Action.DROP);
                    helper.assertTrue(base.hub().repo("ada", "crane") != null, "only its owner deletes it");
                    helper.assertValueEqual(base.asked(helper, "ada", "/ada/crane/settings", Action.DROP).go(), "/ada",
                            "and is taken to their own page");
                    helper.assertTrue(base.hub().repo("ada", "crane") == null, "it is gone");
                })
                .thenSucceed();
    }

    /** A hub of an older world, one history of files signed by many: each repository is its first author's. */
    @GameTest(template = ARENA)
    public static void knotHub_ofAnOlderWorldKeepsItsHistory(final GameTestHelper helper) {
        final Base base = base(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    install(base);
                    base.rack().flushServices(0);
                    final ItemStack server = base.rack().getServers().extractItem(0, 1, false);
                    final CompoundTag saved = ServerConsoles.of(server).copy();
                    saved.remove("KnotHub");
                    final ListTag files = new ListTag();
                    files.add(before("netdesk/trains.sgs", new String[] {"1", "ada", "first", "one"},
                            new String[] {"3", "grace", "second", "two"}));
                    files.add(before("loose.sgs", new String[] {"2", "ada", "alone", "x"}));
                    saved.put("KnotFiles", files);
                    ServerConsoles.write(server, saved);
                    base.rack().getServers().setStackInSlot(0, server);
                    final KnotHub hub = base.hub();
                    final KnotHub.Repo repo = hub.repo("ada", "netdesk");
                    helper.assertTrue(repo != null, "the repository is its first author's; there are "
                            + hub.repos().stream().map(KnotHub.Repo::path).toList());
                    final KnotHistory history = new KnotHistory(repo.shelf());
                    helper.assertValueEqual(history.log(repo.at(repo.first()), 9).stream()
                            .map(one -> one.author() + " " + one.title()).toList(),
                            List.of("grace second", "ada first"), "its whole history");
                    helper.assertValueEqual(history.text(repo.at(repo.first()), "trains.sgs"), "two", "its last text");
                    helper.assertTrue(KnotHub.writes(repo, "grace"), "whoever wrote in it still may");
                    helper.assertTrue(hub.repo(KnotHub.NETWORK, KnotHub.FILES) != null,
                            "a file in no repository is the network's own");
                })
                .thenSucceed();
    }

    /* A file as an older world wrote it: its name and each revision's number, author, message and text. */
    private static CompoundTag before(final String file, final String[]... revisions) {
        final CompoundTag out = new CompoundTag();
        out.putString("File", file);
        final ListTag list = new ListTag();
        for (final String[] one : revisions) {
            final CompoundTag revision = new CompoundTag();
            revision.putInt("N", Integer.parseInt(one[0]));
            revision.putString("By", one[1]);
            revision.putString("Msg", one[2]);
            revision.putLong("At", Long.parseLong(one[0]) * 20L);
            revision.putString("Body", one[3]);
            list.add(revision);
        }
        out.put("Revisions", list);
        return out;
    }
}
