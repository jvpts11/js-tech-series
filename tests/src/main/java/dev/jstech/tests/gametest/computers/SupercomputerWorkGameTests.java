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
import dev.jstech.computers.SeismicDevices;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.block.SeismicStationBlock;
import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.cluster.GroupInstalls;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.SupercomputerTraining;
import dev.jstech.computers.operation.payload.supercomputer.AnswerText;
import dev.jstech.computers.operation.payload.supercomputer.ClusterAnswers;
import dev.jstech.computers.operation.payload.supercomputer.SeismicAnswers;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.iql.query.QueryEvaluator;
import dev.jstech.computers.seismic.OreCells;
import dev.jstech.computers.seismic.SameOre;
import dev.jstech.computers.seismic.SeismicSurvey;
import dev.jstech.computers.seismic.SeismicSurveys;
import dev.jstech.computers.seismic.SurveyView;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.JobState;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.supercomputer.ParallelQueries;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.computers.top500.Top500;
import dev.jstech.computers.weather.NetworkForecasts;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.UUID;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a supercomputer does in the world: Slurry runs its jobs on the nodes that are ready and finishes them, refuses
 * what the machine cannot take, holds and cancels; LINPACK enters the machine on the TOP500 and first place is its
 * owner's advancement; a seismic station records on its network and an imaged survey is whole; and the Cluster
 * Manager's and the Seismic Viewer's answers read all of it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SupercomputerWorkGameTests {

    private static final String ARENA = "empty";
    private static final int TIMEOUT = 600;
    /* A job this small is done within a step of the queue, so a test sees it run and finish without its real wait. */
    private static final double TINY_WORK = 1.0;
    /* A job this large outlasts any test, so it holds its nodes for as long as the test looks. */
    private static final double ENDLESS_WORK = 1.0e30;
    private static final int NODES = 2;
    private static final int SETTLE = 20;

    // The backbone: a running Mainframe and two bandwidth cables.
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 3);
    private static final BlockPos CABLE_A = new BlockPos(2, 2, 3);
    private static final BlockPos CABLE_B = new BlockPos(3, 2, 3);
    // A supercomputer on the backbone: its interface on the second cable, a fabric cable, a cabinet above it.
    private static final BlockPos HUB = new BlockPos(3, 2, 4);
    private static final BlockPos FABRIC = new BlockPos(4, 2, 4);
    private static final BlockPos NODE_RACK = new BlockPos(4, 3, 4);
    // A seismic station north of the second cable, its rear's port on the cable, its front further north.
    private static final BlockPos STATION_REAR = new BlockPos(3, 2, 2);
    private static final BlockPos STATION_FRONT = new BlockPos(3, 2, 1);

    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");
    private static final ResourceLocation FRAMES_7 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_7");
    // A model trained on the supercomputer, and the files it and its dataset lie in on the Mainframe's disk.
    private static final String TRAINED = "slurried";
    private static final String MODEL_FILE = "models/slurried.mdl";
    private static final String DATASET_FILE = "datasets/slurried.ds";
    private static final String STONE = "minecraft:cobblestone";
    /* A dataset small enough to train within the queue's shortest job, three of its four samples synthetic. */
    private static final long SAMPLES = 4L;
    private static final long SYNTHETIC = 3L;

    private SupercomputerWorkGameTests() {
    }

    // Slurry

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void slurry_runsAJobOnItsReadyNodesAndFinishesIt(final GameTestHelper helper) {
        placeSupercomputer(helper, true);
        final int[] id = {0};
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> {
                    final Slurry.Submission sent = Slurry.submit(helper.getLevel(), network(helper), hubAt(helper),
                            JobKind.WEATHER, "5", NODES, TINY_WORK, "", null);
                    helper.assertTrue(sent.queued() && sent.job() != null, "two ready nodes take a two-node job");
                    id[0] = sent.job().id();
                })
                .thenWaitUntil(() -> helper.assertTrue(state(helper, id[0]) == JobState.DONE,
                        "the job ran on its nodes and finished; it is " + state(helper, id[0])))
                .thenExecute(() -> {
                    final NetworkForecasts.Kept kept = NetworkForecasts.keptOf(helper.getLevel(), network(helper));
                    helper.assertTrue(kept.job() == id[0] && kept.nodes() == NODES && kept.madeAt() > 0L,
                            "the finished WEATHER job is the network's forecast now");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void slurry_aRunningJobWorksItsNodesFlatOutSoTheirCabinetHeats(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeSupercomputer(helper, true);
        final int[] id = {0};
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> {
                    final Slurry.Submission sent = Slurry.submit(helper.getLevel(), network(helper), hubAt(helper),
                            JobKind.WEATHER, "5", NODES, ENDLESS_WORK, "", null);
                    helper.assertTrue(sent.queued() && sent.job() != null, "the job is queued");
                    id[0] = sent.job().id();
                })
                .thenWaitUntil(() -> helper.assertTrue(state(helper, id[0]) == JobState.RUNNING, "the job runs"))
                .thenWaitUntil(() -> helper.assertTrue(rack.loadPercent(0) == 100 && rack.loadPercent(2) == 100,
                        "both nodes the job holds work flat out; at " + rack.loadPercent(0) + "% and "
                                + rack.loadPercent(2) + "%"))
                .thenExecute(() -> Slurry.cancel(helper.getLevel(), network(helper), id[0]))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void slurry_refusesWhatTheMachineCannotTake(final GameTestHelper helper) {
        placeSupercomputer(helper, true);
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final Slurry.Submission big = Slurry.submit(level, network(helper), hubAt(helper), JobKind.WEATHER,
                            "5", NODES + 1, TINY_WORK, "", null);
                    helper.assertTrue(!big.queued() && big.refusal() == Slurry.Refusal.TOO_SMALL,
                            "a job wanting more nodes than the machine has is refused as too small");
                    final Slurry.Submission research = Slurry.submit(level, network(helper), hubAt(helper),
                            JobKind.RESEARCH, "", 1, TINY_WORK, "", null);
                    helper.assertTrue(!research.queued() && research.refusal() == Slurry.Refusal.NOT_YET,
                            "a kind the queue does not take yet is refused as such");
                    helper.assertTrue(Slurry.jobs(level, network(helper)).isEmpty(), "nothing refused is queued");
                })
                .thenSucceed();
    }

    /**
     * What is refused says why: a five-day forecast how many nodes it needs and how many there are, one sent to a
     * name nobody goes by that there is no such machine, rather than going to another.
     */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void slurry_saysWhyItRefusesAForecast(final GameTestHelper helper) {
        placeSupercomputer(helper, true);
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final Slurry.Submission far = NetworkForecasts.runFor(level, network(helper), "", 5, null);
                    final String why = far.said().english();
                    helper.assertTrue(far.refusal() == Slurry.Refusal.TOO_SMALL
                                    && why.contains(Integer.toString(NetworkForecasts.NODES))
                                    && why.contains(Supercomputers.name(level, hubAt(helper)) + " has " + NODES),
                            "it names the nodes it needs and the nodes there are; said " + why);
                    final Slurry.Submission nobody = NetworkForecasts.runFor(level, network(helper), "nobody", 1, null);
                    helper.assertTrue(!nobody.queued() && nobody.said().english().contains("nobody"),
                            "a name nobody goes by is refused by that name; said " + nobody.said().english());
                    helper.assertTrue(NetworkForecasts.runFor(level, network(helper), "", 1, null).queued(),
                            "a day ahead takes one node, and with no name it goes to the first machine");
                })
                .thenSucceed();
    }

    /** A job over is an alert of the machine it ran on, until its network turns alerts of jobs off. */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void alerts_aFinishedJobIsToldUntilJobsAreTurnedOff(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeSupercomputer(helper, true);
        final int[] id = {0};
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> {
                    final Slurry.Submission sent = Slurry.submit(helper.getLevel(), network(helper), hubAt(helper),
                            JobKind.WEATHER, "1", 1, TINY_WORK, "", UUID.randomUUID());
                    helper.assertTrue(sent.queued() && sent.job() != null, "the job is queued");
                    id[0] = sent.job().id();
                })
                .thenWaitUntil(() -> helper.assertTrue(state(helper, id[0]) == JobState.DONE, "the job finished"))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final String machine = Supercomputers.name(level, hubAt(helper));
                    helper.assertTrue(alerts(helper, rack).stream().anyMatch(cells -> cells[3].equals(machine)
                                    && AnswerText.read(cells[6]).english().contains("Job " + id[0] + " finished")),
                            "the Alerts tab tells of the job on " + machine);
                    ClusterBook.alertOn(level.getServer(), network(helper), ClusterBook.Alerts.JOB, false);
                    helper.assertTrue(alerts(helper, rack).stream().noneMatch(cells -> AnswerText.read(cells[6])
                            .english().contains("finished")), "with jobs turned off it tells of none");
                })
                .thenSucceed();
    }

    /** A program a group's machine cannot take is an alert of that machine, by its own name. */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void alerts_anInstallPassedOverNamesItsMachine(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeSupercomputer(helper, false);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(network(helper) != null
                        && rack.unitHost(0).nodeUuid() != null, "the first node is on the network, with no system yet"))
                .thenExecute(() -> helper.assertTrue(GroupInstalls.start(helper.getLevel(), network(helper),
                        GroupInstalls.Mode.INSTALL, "web", Programs.DATA_COMPRESSOR, "mirror",
                        List.of(new GroupInstalls.Target("web-b.net-1.jsnet", level -> rack.unitHost(0))), 1),
                        "the install starts"))
                .thenWaitUntil(() -> helper.assertTrue(alerts(helper, rack).stream().anyMatch(cells ->
                        cells[3].equals("web-b")), "the machine passed over is named in its own column"))
                .thenSucceed();
    }

    /** A node goes by the hostname its system was given, in the cluster as in the list of every machine. */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void nodeName_isTheHostnameSetInItsSystem(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeSupercomputer(helper, true);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.consoleOf(0) != null && rack.consoleOf(0).setChosenHostname("hpc-1"),
                            "the first node takes the hostname");
                    helper.assertValueEqual(ClusterManagementComputerBlockEntity.nodeName(rack, 0), "hpc-1",
                            "what the cluster calls the node");
                    helper.assertValueEqual(rack.hostnameOf(0), "hpc-1", "what the network calls it");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void slurry_holdsReleasesAndCancelsAWaitingJob(final GameTestHelper helper) {
        placeSupercomputer(helper, false);
        final int[] id = {0};
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(network(helper) != null
                        && hubAt(helper).clusterNodes().size() == NODES, "the cluster's two nodes are on the network"))
                .thenExecute(() -> {
                    final Slurry.Submission sent = Slurry.submit(helper.getLevel(), network(helper), hubAt(helper),
                            JobKind.WEATHER, "5", NODES, TINY_WORK, "", null);
                    helper.assertTrue(sent.queued() && sent.job() != null, "the job is queued");
                    id[0] = sent.job().id();
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(state(helper, id[0]) == JobState.WAITING,
                            "nodes with no system are not ready, so the job waits");
                    helper.assertTrue(Slurry.hold(helper.getLevel(), network(helper), id[0])
                            && state(helper, id[0]) == JobState.HELD, "a waiting job is held");
                    helper.assertTrue(Slurry.release(helper.getLevel(), network(helper), id[0])
                            && state(helper, id[0]) == JobState.WAITING, "a held job is released to wait again");
                    helper.assertTrue(Slurry.cancel(helper.getLevel(), network(helper), id[0])
                            && state(helper, id[0]) == JobState.CANCELLED, "a waiting job is cancelled");
                    helper.assertFalse(Slurry.cancel(helper.getLevel(), network(helper), id[0]),
                            "a cancelled job cannot be cancelled twice");
                })
                .thenSucceed();
    }

    // Big IQL queries

    /**
     * A query on a network reads only what its Mainframe reads alone until a supercomputer there is ready to work it
     * in parallel, and a million rows from then on, so one large table reaches the parallel plan.
     */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void parallelQueries_aReadySupercomputerLetsAQueryReadAMillionRows(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeSupercomputer(helper, false);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(network(helper) != null, "the supercomputer joins the network"))
                .thenExecute(() -> helper.assertTrue(ParallelQueries.mostScanned(helper.getLevel(), network(helper))
                        == QueryEvaluator.MOST_SCANNED, "with no node ready, a query reads what the Mainframe does"))
                .thenExecute(() -> {
                    for (final int row : new int[] {0, 2}) {
                        helper.assertTrue(rack.unitHost(row).installOs(DEBIAN), "Debian goes on node " + row);
                    }
                })
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> helper.assertTrue(ParallelQueries.mostScanned(helper.getLevel(), network(helper))
                        == ParallelQueries.PARALLEL_MOST_SCANNED, "with its nodes ready, a query reads a million rows"))
                .thenSucceed();
    }

    // LINPACK and the TOP500

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void top500_linpackEntersTheMachineAndFirstPlaceIsItsOwnersAdvancement(
            final GameTestHelper helper) {
        placeSupercomputer(helper, true);
        final ServerPlayer owner = GameTestPlayers.join(helper, "linpacker");
        final int[] id = {0};
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> {
                    final Slurry.Submission sent = Slurry.submit(helper.getLevel(), network(helper), hubAt(helper),
                            JobKind.HPL, "HPL", NODES, TINY_WORK, "", owner.getUUID());
                    helper.assertTrue(sent.queued() && sent.job() != null, "LINPACK is queued");
                    id[0] = sent.job().id();
                })
                .thenWaitUntil(() -> helper.assertTrue(state(helper, id[0]) == JobState.DONE, "LINPACK finished"))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final String name = Supercomputers.name(level, hubAt(helper));
                    final List<Top500.Entry> ranked = Top500.ranked(level.getServer());
                    helper.assertTrue(ranked.stream().anyMatch(entry -> entry.system().equals(name)
                                    && entry.nodes() == NODES && entry.rmax() > 0.0),
                            "the machine is on the TOP500 with its nodes and the Rmax it reached");
                    helper.assertTrue(done(owner, "hardware/number_one"),
                            "first place on the list is its owner's Number One");
                    GameTestPlayers.leave(owner);
                })
                .thenSucceed();
    }

    // Seismic surveys

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void seismic_stationRecordsOnItsNetworkAndTheViewerFindsIt(final GameTestHelper helper) {
        placeBackbone(helper);
        placeStation(helper);
        final ServerPlayer viewer = GameTestPlayers.join(helper, "surveyor");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(stationAt(helper).network() != null,
                        "the station joins the network through the port at its rear"))
                .thenExecute(() -> {
                    final SeismicStationBlockEntity station = stationAt(helper);
                    station.chooseSide(0);
                    station.startOrStop(helper.getLevel());
                    helper.assertTrue(station.surveying(), "START sets the station recording");
                })
                .thenWaitUntil(() -> helper.assertTrue(stationAt(helper).strikes() >= 2,
                        "the reaction mass strikes the ground and each strike reads its columns"))
                .thenExecute(() -> {
                    final SeismicStationBlockEntity station = stationAt(helper);
                    final SeismicAnswers.Answer answer = SeismicAnswers.answer(helper.getLevel(), station.network(),
                            asking(helper), SeismicAnswers.STATIONS, "", viewer);
                    helper.assertTrue(answer != null && answer.ok() && answer.rows().stream()
                                    .anyMatch(row -> row.startsWith(station.name() + "|")),
                            "the Seismic Viewer lists the station by its name; got "
                                    + (answer == null ? "nothing" : answer.rows()));
                    station.startOrStop(helper.getLevel());
                    helper.assertFalse(station.surveying(), "STOP ends the recording");
                    GameTestPlayers.leave(viewer);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void seismic_imagingMakesTheSurveyWhole(final GameTestHelper helper) {
        placeSupercomputer(helper, true);
        final int[] survey = {0};
        final int[] id = {0};
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final SeismicSurvey written = SeismicSurveys.write(level, network(helper), new SeismicSurvey(0,
                            "rig-1", 0, 0, 32, 64, level.getDayTime(), List.of("minecraft:iron_ore"),
                            List.of(), 0.0, 0, "", 0));
                    helper.assertTrue(written.id() > 0, "the survey is kept with a number of its own");
                    survey[0] = written.id();
                    final Slurry.Submission sent = Slurry.submit(level, network(helper), hubAt(helper),
                            JobKind.SEISMIC, written.fileName(), NODES, TINY_WORK, Integer.toString(written.id()),
                            null);
                    helper.assertTrue(sent.queued() && sent.job() != null, "its imaging is queued");
                    id[0] = sent.job().id();
                })
                .thenWaitUntil(() -> helper.assertTrue(state(helper, id[0]) == JobState.DONE, "the imaging finished"))
                .thenExecute(() -> {
                    final SeismicSurvey kept = SeismicSurveys.get(helper.getLevel(), network(helper), survey[0])
                            .orElseThrow();
                    helper.assertTrue(kept.imaged() >= 1.0, "a finished imaging leaves the survey whole; it is at "
                            + kept.imaged());
                })
                .thenSucceed();
    }

    /** The viewer is told of an ore body where it lies in the world, wherever the survey's square is. */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void seismic_anOreBodyIsToldWhereItLiesInTheWorld(final GameTestHelper helper) {
        placeSupercomputer(helper, true);
        final ServerPlayer viewer = GameTestPlayers.join(helper, "prospector");
        final int[] survey = {0};
        final int[] id = {0};
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final SeismicSurvey written = SeismicSurveys.write(level, network(helper), new SeismicSurvey(0,
                            "rig-2", 65, -341, 32, 64, level.getDayTime(), List.of("minecraft:diamond_ore"),
                            List.of(OreCells.pack(18, 11, -52, 0)), 0.0, 0, "", 0));
                    survey[0] = written.id();
                    final Slurry.Submission sent = Slurry.submit(level, network(helper), hubAt(helper),
                            JobKind.SEISMIC, written.fileName(), NODES, TINY_WORK, Integer.toString(written.id()),
                            null);
                    helper.assertTrue(sent.queued() && sent.job() != null, "its imaging is queued");
                    id[0] = sent.job().id();
                })
                .thenWaitUntil(() -> helper.assertTrue(state(helper, id[0]) == JobState.DONE, "the imaging finished"))
                .thenExecute(() -> {
                    final SeismicAnswers.Answer answer = SeismicAnswers.answer(helper.getLevel(), network(helper),
                            asking(helper), SeismicAnswers.SURVEY, survey[0] + "|", viewer);
                    final SurveyView view = SurveyView.read(answer.rows(), answer.numbers()).orElseThrow();
                    final SurveyView.Body body = view.bodies().getFirst();
                    final SurveyView.Cell cell = view.cells().getFirst();
                    helper.assertTrue(body.x() == 83 && body.y() == -52 && body.z() == -330,
                            "the body is at 83 -52 -330; told " + body);
                    helper.assertTrue(cell.x() == body.x() && cell.y() == body.y() && cell.z() == body.z(),
                            "where its one block is; told " + cell);
                    GameTestPlayers.leave(viewer);
                })
                .thenSucceed();
    }

    /** An ore in deepslate is counted with the same ore in stone, and another ore apart. */
    @GameTest(template = ARENA)
    public static void sameOre_isOneWhateverRockItLiesIn(final GameTestHelper helper) {
        final String iron = SameOre.idOf(Blocks.IRON_ORE);
        helper.assertValueEqual(SameOre.idOf(Blocks.DEEPSLATE_IRON_ORE), iron, "iron in deepslate");
        helper.assertFalse(SameOre.idOf(Blocks.GOLD_ORE).equals(iron), "gold is another ore");
        helper.assertValueEqual(SameOre.idOf(Blocks.STONE), "minecraft:stone", "what is no ore goes by its own id");
        helper.succeed();
    }

    // The Cluster Manager's answers

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void clusterAnswers_jobsTabSendsAJobAndListsTheMachineAndItsQueue(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeSupercomputer(helper, true);
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final String name = Supercomputers.name(level, hubAt(helper));
                    final SeismicAnswers.Answer sent = ClusterAnswers.answer(level, network(helper),
                            rack.unitHost(0), ClusterAnswers.SUBMIT, "WEATHER|" + name + "|1", null);
                    helper.assertTrue(sent != null && sent.ok(), "the Jobs tab's SUBMIT is taken");
                    final List<SlurryJob> jobs = Slurry.jobs(level, network(helper));
                    helper.assertTrue(jobs.size() == 1 && jobs.getFirst().kind() == JobKind.WEATHER
                            && jobs.getFirst().nodes() == 1,
                            "the queue holds the job the tab sent, on the one node a day's forecast takes");
                    final SeismicAnswers.Answer usual = ClusterAnswers.answer(level, network(helper),
                            rack.unitHost(0), ClusterAnswers.SUBMIT, "WEATHER|" + name + "|", null);
                    helper.assertTrue(usual != null && !usual.ok(),
                            "with no days typed it asks for the usual five, more nodes than this machine has");
                    helper.assertTrue(usual.rows().getFirst().startsWith("N|") && AnswerText.read(
                                    usual.rows().getFirst().substring(2)).english().contains(name + " has " + NODES),
                            "and it is told why, first of all; got " + usual.rows());
                    final SeismicAnswers.Answer listed = ClusterAnswers.answer(level, network(helper),
                            rack.unitHost(0), ClusterAnswers.JOBS, "", null);
                    helper.assertTrue(listed != null && listed.ok(), "JOBS answers");
                    helper.assertTrue(listed.rows().stream().anyMatch(row -> row.startsWith("M|" + name + "|")),
                            "the machine is listed by its name; got " + listed.rows());
                    helper.assertTrue(listed.rows().stream().anyMatch(row -> row.startsWith("J|"
                            + jobs.getFirst().id() + "|WEATHER|")), "the job is listed with its kind");
                    helper.assertTrue(listed.rows().stream().anyMatch(row -> row.startsWith("T|")),
                            "the answer says what time it is, for the jobs' times");
                })
                .thenSucceed();
    }

    /**
     * The Monitor tab says how much of a server's memory is taken, which a system up holds some of, and how hard its
     * processor works, which a job on it does flat out.
     */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void clusterAnswers_monitorShowsTheMemoryAndTheWorkOfAServer(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeSupercomputer(helper, false);
        // A system heavy enough to be seen as a share of the node's memory.
        helper.assertTrue(rack.unitHost(0).installOs(FRAMES_7) && rack.unitHost(2).installOs(DEBIAN),
                "a system goes on each node");
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecuteAfter(SETTLE, () -> {
                    final String node = fullName(helper, rack);
                    ClusterBook.add(helper.getLevel().getServer(), network(helper), "forecast", node);
                    final RamLedger ram = rack.unitHost(0).ramLedger();
                    final int memory = Integer.parseInt(monitored(helper, rack)[3]);
                    helper.assertTrue(memory > 0 && memory == 100 * ram.usedMb() / ram.totalMb(),
                            "its memory is the share its own system says is taken, " + ram + "; got " + memory);
                    helper.assertTrue(Slurry.submit(helper.getLevel(), network(helper), hubAt(helper),
                            JobKind.WEATHER, "5", NODES, ENDLESS_WORK, "", null).queued(), "a job goes on both");
                })
                .thenWaitUntil(() -> helper.assertTrue(Integer.parseInt(monitored(helper, rack)[2]) > 50,
                        "with a job on it its processor works; got " + monitored(helper, rack)[2]))
                .thenSucceed();
    }

    /**
     * {@code sbatch} takes a forecast's days, not its nodes, as {@code sbatch weather} says it does; and a job is of
     * whoever typed it, whose name the TOP500 lists (computers/docs/design/servers-and-racks.md).
     */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void sbatch_takesDaysAndTheJobIsOfWhoeverTypedIt(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeSupercomputer(helper, true);
        final ServerPlayer typist = GameTestPlayers.join(helper, "typist");
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                // The cabinet hears which network its fabric is on a tick after the interface counts its nodes.
                .thenExecuteAfter(SETTLE, () -> rack.asUnit(0, () -> {
                    rack.console().install(Programs.SLURRY.toString());
                    final ServerCliComputer shell = new ServerCliComputer(rack, helper.getLevel(), typist);
                    helper.assertTrue(typed(shell, "sbatch weather 1").contains("Submitted batch job"),
                            "a day ahead takes one node; got " + typed(shell, "squeue"));
                    final SlurryJob forecast = Slurry.jobs(helper.getLevel(), network(helper)).getFirst();
                    helper.assertTrue(forecast.nodes() == 1 && typist.getUUID().equals(forecast.owner().orElse(null)),
                            "one node, for whoever typed it; got " + forecast);
                    helper.assertTrue(!typed(shell, "sbatch weather 10").contains("Submitted"),
                            "ten days take more nodes than the two there are");
                    helper.assertTrue(typed(shell, "sbatch hpl").contains("Submitted batch job"), "HPL is queued");
                    helper.assertTrue(Slurry.jobs(helper.getLevel(), network(helper)).stream()
                            .anyMatch(job -> job.kind() == JobKind.HPL
                                    && typist.getUUID().equals(job.owner().orElse(null))),
                            "and its place in the TOP500 will be its sender's");
                    return null;
                }))
                .thenExecute(() -> GameTestPlayers.leave(typist))
                .thenSucceed();
    }

    // Training a model

    /**
     * A TRAIN sent to the supercomputer runs as a Slurry job on its nodes, and when it is done the model knows the
     * dataset's item. Trained on a dataset more than half synthetic, the model collapses, and whoever sent the job
     * watched it: Model Collapse (computers/docs/design/ai.md).
     */
    @GameTest(template = ARENA, timeoutTicks = 2 * TIMEOUT)
    public static void slurry_trainsAModelOnItsNodesAndOneOnASyntheticDatasetCollapses(final GameTestHelper helper) {
        placeSupercomputer(helper, true);
        final ServerPlayer owner = GameTestPlayers.join(helper, "trainer");
        final int[] id = {0};
        helper.startSequence()
                .thenWaitUntil(() -> assertReady(helper, NODES))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final MainframeBlockEntity mainframe = mainframe(helper);
                    final ModelFile model = ModelFile.create(UUID.randomUUID(), TRAINED, "", "", Architecture.MLP,
                            100_000L, 4_096L).writing(ModelFile.WRITTEN);
                    helper.assertTrue(NeuralFiles.write(level, network(helper), mainframe.nodeUuid(), MODEL_FILE,
                            model.write()), "the model is written on the Mainframe's disk");
                    NeuralState.of(level.getServer()).seeModel(network(helper), mainframe.nodeUuid(), MODEL_FILE,
                            model);
                    helper.assertTrue(NeuralFiles.write(level, network(helper), mainframe.nodeUuid(), DATASET_FILE,
                            DatasetFile.ofItems(STONE, SAMPLES, SYNTHETIC, "").write()),
                            "and the dataset beside it, more than half synthetic");
                    final Slurry.Submission sent = SupercomputerTraining.run(level, network(helper), hubAt(helper),
                            TRAINED, DATASET_FILE, mainframe.nodeUuid(), NODES, owner.getUUID());
                    helper.assertTrue(sent != null && sent.queued() && sent.job() != null,
                            "the TRAIN is queued as a job on two nodes; got "
                                    + (sent == null ? "nothing" : sent.refusal()));
                    id[0] = sent.job().id();
                })
                .thenWaitUntil(() -> helper.assertTrue(state(helper, id[0]) == JobState.DONE,
                        "the TRAIN ran on the nodes and finished; it is " + state(helper, id[0])))
                .thenExecute(() -> {
                    final ModelFile trained = NeuralState.of(helper.getLevel().getServer())
                            .model(network(helper), TRAINED).orElseThrow().model();
                    helper.assertTrue(trained.knows(STONE) && trained.collapsed(),
                            "the model learned cobblestone and collapsed on the synthetic dataset; knows "
                                    + trained.known());
                    helper.assertTrue(done(owner, "networks/model_collapse"),
                            "whoever sent the job watched it collapse: Model Collapse");
                    GameTestPlayers.leave(owner);
                })
                .thenSucceed();
    }

    /**
     * A TRAIN that cannot be taken says which of its parts is wrong, and the same one is not taken twice while the
     * first waits: its nodes would give their time to teach what is learned already.
     */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void slurry_saysWhyItRefusesATrainAndTakesTheSameOneOnce(final GameTestHelper helper) {
        // With no system on its nodes the machine is never ready, so what is sent stays in the queue.
        placeSupercomputer(helper, false);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(network(helper) != null
                        && hubAt(helper).clusterNodes().size() == NODES, "the cluster's two nodes are on the network"))
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerLevel level = helper.getLevel();
                    final NodeUuid via = mainframe(helper).nodeUuid();
                    final ModelFile model = ModelFile.create(UUID.randomUUID(), TRAINED, "", "", Architecture.MLP,
                            100_000L, 4_096L).writing(ModelFile.WRITTEN);
                    helper.assertTrue(NeuralFiles.write(level, network(helper), via, MODEL_FILE, model.write())
                            && NeuralFiles.write(level, network(helper), via, DATASET_FILE,
                            DatasetFile.ofItems(STONE, SAMPLES, 0L, "").write()),
                            "the model and the dataset are there");
                    NeuralState.of(level.getServer()).seeModel(network(helper), via, MODEL_FILE, model);
                    helper.assertTrue(train(helper, "nobody", DATASET_FILE).said().english().contains("nobody"),
                            "a model that is not there is named");
                    helper.assertTrue(train(helper, TRAINED, "datasets/none.ds").said().english()
                            .contains("datasets/none.ds"), "a dataset that is not there is named by its path");
                    final Slurry.Submission first = train(helper, TRAINED, DATASET_FILE);
                    helper.assertTrue(first.queued(), "the first is queued; said " + first.said().english());
                    final Slurry.Submission again = train(helper, TRAINED, DATASET_FILE);
                    helper.assertTrue(again.refusal() == Slurry.Refusal.QUEUED_ALREADY
                                    && again.said().english().contains("Job " + first.job().id()),
                            "the same again is told of the first; said " + again.said().english());
                })
                .thenSucceed();
    }

    // fixtures

    /* A TRAIN of {@code model} on {@code dataset}, a path on the Mainframe's disk, sent to both nodes. */
    private static Slurry.Submission train(final GameTestHelper helper, final String model, final String dataset) {
        return SupercomputerTraining.run(helper.getLevel(), network(helper), hubAt(helper), model, dataset,
                mainframe(helper).nodeUuid(), NODES, null);
    }

    /* The rows of the Alerts tab, asked from the rack's first server, each in its cells. */
    private static List<String[]> alerts(final GameTestHelper helper, final ServerRackBlockEntity rack) {
        return ClusterAnswers.answer(helper.getLevel(), network(helper), rack.unitHost(0), ClusterAnswers.ALERTS, "",
                null).rows().stream().filter(row -> row.startsWith("A|")).map(row -> row.split("\\|", -1)).toList();
    }

    /** A running Mainframe and the two bandwidth cables of the backbone. */
    private static void placeBackbone(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE_A, ComputingModule.HBW_CABLE);
        TestCables.lay(helper, CABLE_B, ComputingModule.HBW_CABLE);
    }

    /** The backbone and a supercomputer of two nodes on it, each with a drive and, when asked, a system installed. */
    private static ServerRackBlockEntity placeSupercomputer(final GameTestHelper helper, final boolean systems) {
        placeBackbone(helper);
        helper.setBlock(HUB, ComputingModule.HBW_INTERFACE.get());
        TestCables.lay(helper, FABRIC, ComputingModule.HPC_CABLE);
        helper.setBlock(NODE_RACK, ComputingModule.SUPERCOMPUTER_RACK.get());
        if (!(helper.getBlockEntity(NODE_RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no rack at " + NODE_RACK);
        }
        for (final int row : new int[] {0, 2}) {
            rack.getServers().setStackInSlot(row, ServerStacks.defaultSupercomputerNode());
            if (!rack.insertDrive(row, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)))) {
                throw new IllegalStateException("the node in row " + row + " took no drive");
            }
            if (systems && !rack.unitHost(row).installOs(DEBIAN)) {
                throw new IllegalStateException("could not install Debian on the node in row " + row);
            }
        }
        return rack;
    }

    /* What {@code shell} prints for {@code line}, its lines in one text. */
    private static String typed(final ServerCliComputer shell, final String line) {
        return TestShell.text(CliCommands.shellFor(shell, TestShell.WIDTH).run(line, shell));
    }

    /* What the Monitor tab is told of the rack's first server: its name, processor, memory and the rest, in cells. */
    private static String[] monitored(final GameTestHelper helper, final ServerRackBlockEntity rack) {
        final String node = fullName(helper, rack);
        final SeismicAnswers.Answer answer = ClusterAnswers.answer(helper.getLevel(), network(helper),
                rack.unitHost(0), ClusterAnswers.MONITOR, "", null);
        return answer.rows().stream().filter(line -> line.startsWith("C|" + node + "|")).findFirst()
                .orElseThrow(() -> new IllegalStateException("no row for " + node + ": " + answer.rows()))
                .split("\\|");
    }

    /* The full name the rack's first server has on the network, by which a group of the Cluster Manager keeps it. */
    private static String fullName(final GameTestHelper helper, final ServerRackBlockEntity rack) {
        return HostIndex.nodeOf(helper.getLevel(), network(helper), rack.unitHost(0).nodeUuid())
                .map(host -> host.fqdn(helper.getLevel(), network(helper)))
                .orElseThrow(() -> new IllegalStateException("the first node has no name on the network"));
    }

    /** The station's two blocks, facing north, the port on its rear's back meeting the second cable. */
    private static void placeStation(final GameTestHelper helper) {
        final BlockState rear = SeismicDevices.SEISMIC_STATION.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(SeismicStationBlock.PART, SeismicStationBlock.REAR);
        helper.setBlock(STATION_REAR, rear);
        helper.setBlock(STATION_FRONT, rear.setValue(SeismicStationBlock.PART, SeismicStationBlock.FRONT));
    }

    private static HbwInterfaceBlockEntity hubAt(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(HUB) instanceof HbwInterfaceBlockEntity hub)) {
            throw new IllegalStateException("no HBW Interface at " + HUB);
        }
        return hub;
    }

    private static SeismicStationBlockEntity stationAt(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(STATION_REAR) instanceof SeismicStationBlockEntity station)) {
            throw new IllegalStateException("no seismic station at " + STATION_REAR);
        }
        return station;
    }

    /* The computer asking, for an answer that reads only the network: the Mainframe. */
    private static IOsHost asking(final GameTestHelper helper) {
        return mainframe(helper);
    }

    private static MainframeBlockEntity mainframe(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(MAINFRAME) instanceof MainframeBlockEntity mainframe)) {
            throw new IllegalStateException("no Mainframe at " + MAINFRAME);
        }
        return mainframe;
    }

    private static NetworkUuid network(final GameTestHelper helper) {
        return hubAt(helper).networkUuid();
    }

    /** Fails until the supercomputer is on a network with at least {@code nodes} nodes ready for work. */
    private static void assertReady(final GameTestHelper helper, final int nodes) {
        helper.assertTrue(network(helper) != null, "the supercomputer is on the network");
        final int ready = Supercomputers.figures(helper.getLevel(), hubAt(helper)).readyNodes();
        helper.assertTrue(ready >= nodes, "the nodes with a system are ready; " + ready + " are");
    }

    private static JobState state(final GameTestHelper helper, final int id) {
        return Slurry.job(helper.getLevel(), network(helper), id).map(SlurryJob::state).orElse(null);
    }

    private static boolean done(final ServerPlayer player, final String path) {
        final AdvancementHolder holder = player.server.getAdvancements()
                .get(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path));
        if (holder == null) {
            throw new IllegalStateException("no advancement " + path);
        }
        return player.getAdvancements().getOrStartProgress(holder).isDone();
    }
}
