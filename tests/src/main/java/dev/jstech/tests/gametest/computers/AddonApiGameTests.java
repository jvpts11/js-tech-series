/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.api.ai.ITokenLease;
import dev.jstech.computers.api.ai.LanguageModelDef;
import dev.jstech.computers.api.ai.LanguageModels;
import dev.jstech.computers.api.ai.LoadedLanguageModel;
import dev.jstech.computers.api.chain.WaferStep;
import dev.jstech.computers.api.machine.CommandAnswer;
import dev.jstech.computers.api.machine.ComputerFolder;
import dev.jstech.computers.api.machine.Computers;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.machine.IPrompt;
import dev.jstech.computers.api.machine.PaintPicture;
import dev.jstech.computers.api.network.FederatedNetwork;
import dev.jstech.computers.api.network.IAskedOperation;
import dev.jstech.computers.api.network.INetwork;
import dev.jstech.computers.api.network.Networks;
import dev.jstech.computers.api.network.QueryAnswer;
import dev.jstech.computers.api.web.IWebReply;
import dev.jstech.computers.api.web.WebAnswer;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.PrinterBlockEntity;
import dev.jstech.computers.blockentity.ScannerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.chain.machine.MaskWriting;
import dev.jstech.computers.chain.machine.MouldCutting;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.lithography.FilmPrinting;
import dev.jstech.computers.mainframe.AbstractMainframeModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.boot.BootSplash;
import dev.jstech.computers.portable.app.BroughtPhoneApps;
import dev.jstech.computers.printer.PrintedDocument;
import dev.jstech.computers.printer.Printers;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestAddon;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.ChainMachineSite;
import dev.jstech.tests.testkit.computers.CraftingFixtures;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import dev.jstech.tests.testkit.computers.WanFixtures;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Nullable;

/**
 * J's Computers' public API, seen from an add-on made with it alone ({@link TestAddon}): computers opened and their
 * files, their prompt and their programs reached; what happens to them heard; a network read, given work and asked;
 * and computers, devices, models, resources, repositories and engines of the add-on's own working beside this mod's.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class AddonApiGameTests {

    private static final String ARENA = "empty";
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");
    private static final BlockPos COMPUTER = new BlockPos(4, 2, 2);
    private static final int SETTLE = 10;
    private static final int LONG = 1_200;
    /* The Exa computer beside the crafting network, on a cable off its line. */
    private static final BlockPos EXA_CABLE = new BlockPos(4, 2, 3);
    private static final BlockPos EXA = new BlockPos(4, 2, 4);

    private AddonApiGameTests() {
    }

    /** A computer is opened as it is: its era, its system, its memory, its files read and written, its parts. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void computer_isOpenedWithItsFilesAndItsMemory(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = computer(helper);
        final IComputer opened = open(helper, pc);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(opened.ready(), "its system comes up"))
                .thenExecute(() -> {
                    helper.assertTrue(opened.running() && opened.machine() == HostScope.PERSONAL_COMPUTER
                            && opened.system().map(OsDef::id).equals(Optional.of(TestWorldBuilder.DESKTOP_OS))
                            && opened.address().equals(pc.hostAddress()) && opened.cards().size() == 1,
                            "it is the computer it is: " + opened.machine() + ", " + opened.system());
                    helper.assertTrue(opened.memory().totalMb() == pc.ramTotalMb()
                            && opened.memory().freeMb() < opened.memory().totalMb(), "its memory: " + opened.memory());
                    helper.assertTrue(opened.files().write("C:/notes/plan.lab", "one").ok()
                                    || opened.files().makeFolder("C:/notes").ok()
                                            && opened.files().write("C:/notes/plan.lab", "one").ok(),
                            "a file is written where the player would write it");
                    helper.assertTrue(opened.files().append("C:/notes/plan.lab", " two").ok()
                            && opened.files().read("C:/notes/plan.lab").content().equals("one two"),
                            "and added to: " + opened.files().read("C:/notes/plan.lab"));
                    helper.assertTrue(opened.files().list("C:/notes").stream().anyMatch(each ->
                            each.name().equals("plan.lab") && !each.folder()), "it is listed in its folder: "
                            + opened.files().list("C:/notes"));
                    helper.assertTrue(opened.files().delete("C:/notes/plan.lab").ok()
                            && !opened.files().exists("C:/notes/plan.lab"), "and deleted");
                    helper.assertFalse(opened.files().read("C:/notes/plan.lab").ok(),
                            "a file that is gone is not read");
                    final List<String> seen = seen(helper, COMPUTER);
                    helper.assertTrue(seen.stream().anyMatch(each -> each.startsWith("changed ")
                                    && each.endsWith("plan.lab")) && seen.stream().anyMatch(each ->
                                    each.startsWith("gone ") && each.endsWith("plan.lab")),
                            "the files' events are heard: " + seen);
                })
                .thenSucceed();
    }

    /** What happens to a computer is heard as it happens, and nothing after it is off. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void computer_saysWhenItIsOnAndItsSystemUp(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = computer(helper);
        final IComputer opened = open(helper, pc);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(seen(helper, COMPUTER).contains("started"),
                        "its system is heard to start: " + seen(helper, COMPUTER)))
                .thenExecute(() -> {
                    helper.assertTrue(seen(helper, COMPUTER).indexOf("on") < seen(helper, COMPUTER).indexOf("started"),
                            "after the computer: " + seen(helper, COMPUTER));
                    pc.togglePower();
                })
                .thenWaitUntil(() -> helper.assertTrue(seen(helper, COMPUTER).contains("off"),
                        "and it is heard to go off: " + seen(helper, COMPUTER)))
                .thenExecute(() -> helper.assertFalse(opened.running(), "off, it says so"))
                .thenSucceed();
    }

    /** A program goes on a computer and off it, works while it is there, and holds what it says of the memory. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void program_isInstalledWorksAndIsRemoved(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = computer(helper);
        final IComputer opened = open(helper, pc);
        final AtomicReference<Integer> free = new AtomicReference<>();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(opened.ready(), "its system comes up"))
                .thenExecute(() -> {
                    free.set(opened.memory().freeMb());
                    final Optional<Text> refused = opened.install(TestAddon.PROBE);
                    helper.assertTrue(refused.isEmpty(), "the program starts to install: " + refused);
                    helper.assertTrue(opened.install(TestAddon.PROBE).isPresent(), "one at a time");
                    TestWorldBuilder.finishSetup(pc, helper.getLevel(), helper.absolutePos(COMPUTER));
                    helper.assertTrue(opened.hasProgram(TestAddon.PROBE)
                            && opened.programs().contains(TestAddon.PROBE), "it is there once it is done");
                })
                .thenWaitUntil(() -> helper.assertTrue(seen(helper, COMPUTER).contains("worked"),
                        "and works on the computer: " + seen(helper, COMPUTER)))
                .thenExecute(() -> {
                    helper.assertTrue(opened.memory().freeMb() == free.get() - TestAddon.PROBE_MB,
                            "holding its memory: " + opened.memory() + " after " + free.get());
                    helper.assertTrue(opened.remove(TestAddon.PROBE).isEmpty(), "it starts to go");
                    TestWorldBuilder.finishSetup(pc, helper.getLevel(), helper.absolutePos(COMPUTER));
                    helper.assertFalse(opened.hasProgram(TestAddon.PROBE), "and is gone");
                    final List<String> seen = seen(helper, COMPUTER);
                    helper.assertTrue(seen.contains("installed " + TestAddon.PROBE)
                            && seen.contains("removed " + TestAddon.PROBE), "both are heard: " + seen);
                })
                .thenSucceed();
    }

    /** A program types at a computer's prompt, in a session of its own, and reads what the machine says back. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void prompt_runsWhatIsTypedAndSaysWhetherItFailed(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = computer(helper);
        final IComputer opened = open(helper, pc);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(opened.ready(), "its system comes up"))
                .thenExecute(() -> {
                    final IPrompt prompt = opened.prompt(TestAddon.PROBE, null);
                    helper.assertTrue(prompt.type("labprobe one two").failed(),
                            "the command comes with its program, which is not here");
                    pc.console().install(TestAddon.PROBE.toString());
                    final CommandAnswer said = prompt.type("labprobe one two");
                    helper.assertTrue(!said.failed() && words(said).equals(List.of("probe: one two (0 piped)")),
                            "the add-on's command answers: " + words(said));
                    helper.assertTrue(prompt.type("labprobe fail").failed(), "and what it says went wrong is told");
                    helper.assertTrue(prompt.type("no_such_command").failed(), "as is a command there is not");
                    prompt.type("cd C:/Users");
                    final String here = opened.prompt(TestAddon.PROBE, null).prompt().text();
                    final String own = opened.prompt(TestAddon.MODEL, null).prompt().text();
                    helper.assertTrue(here.contains("Users") && !own.equals(here),
                            "a program's window keeps its folder, apart from another's: " + here + " and " + own);
                    helper.assertFalse(prompt.busy(), "and nothing is left running");
                })
                .thenSucceed();
    }

    /** A page of help that would open in a reader of its own is read by a program as its lines. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void prompt_readsAPageOfHelpAsItsLines(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(
                COMPUTER, ResourceLocation.fromNamespaceAndPath("jsc", "debian"));
        final IComputer opened = open(helper, pc);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(opened.ready(), "its system comes up"))
                .thenExecute(() -> {
                    final IPrompt prompt = opened.prompt(TestAddon.PROBE, null);
                    for (final String line : List.of("man ls", "info ls")) {
                        final CommandAnswer said = prompt.type(line);
                        helper.assertTrue(!said.failed() && words(said).toString().contains("ls - "),
                                line + " is told in words: " + words(said));
                    }
                    helper.assertTrue(prompt.type("nano notes.txt").failed(), "an editor still wants a terminal");
                })
                .thenSucceed();
    }

    /** A program keeps a site on the computers that have it, which the network's machines fetch. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void site_answersOnTheComputersWithItsProgram(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(networkOf(helper, net.mainframe()).isPresent()
                        && open(helper, net.cc()).ready(), "the network and its computer come up"))
                .thenExecuteAfter(SETTLE, () -> {
                    final IComputer computer = open(helper, net.cc());
                    final IPrompt prompt = computer.prompt(TestAddon.PROBE, null);
                    prompt.type("curl http://localhost/lab");
                    helper.assertFalse(glass(prompt).contains("<h1>"), "no site without its program: " + glass(prompt));
                    net.cc().console().install(TestAddon.PROBE.toString());
                })
                .thenWaitUntil(() -> helper.assertFalse(open(helper, net.cc()).prompt(TestAddon.PROBE, null).busy(),
                        "the first answer comes"))
                .thenExecute(() -> open(helper, net.cc()).prompt(TestAddon.PROBE, null)
                        .type("curl http://localhost/lab"))
                .thenWaitUntil(() -> {
                    final IComputer computer = open(helper, net.cc());
                    helper.assertTrue(glass(computer.prompt(TestAddon.PROBE, null)).contains("<h1>" + computer.name()
                            + "</h1>GET"), "the program's page is served: "
                            + glass(computer.prompt(TestAddon.PROBE, null)));
                })
                .thenSucceed();
    }

    /**
     * A network says which others it reaches, and a computer of its asks a site there by its full name, once the far
     * network lets it call.
     */
    @GameTest(template = "wan", timeoutTicks = LONG)
    public static void networks_reachOneAnotherAndTheirSites(final GameTestHelper helper) {
        final MainframeBlockEntity near = WanFixtures.nearMainframe(helper);
        WanFixtures.nearGateway(helper);
        final MainframeBlockEntity far = WanFixtures.farMainframe(helper);
        final WanGatewayBlockEntity gateway = WanFixtures.farGateway(helper);
        gateway.setPortSettings(WanFixtures.FAR_PORT, gateway.portSettings(WanFixtures.FAR_PORT)
                .with(WanRight.CALL, false));
        final CraftingComputerBlockEntity here = WanFixtures.nearCraftingComputer(helper);
        final CraftingComputerBlockEntity there = WanFixtures.farCraftingComputer(helper);
        for (final CraftingComputerBlockEntity each : List.of(here, there)) {
            // Between two that speak IPv6, as Frames XP does, no gateway has to forward anything.
            TestWorldBuilder.installDesktop(each, FRAMES_XP);
            each.togglePower();
            each.togglePower();
        }
        there.console().install(TestAddon.PROBE.toString());
        there.console().install(Programs.TENSORSTREAM.toString());
        WanFixtures.line(helper);
        final List<String> came = new ArrayList<>();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(reached(near, far).isPresent()
                        && Stream.of(here, there).map(each -> Computers.of(each).orElseThrow())
                                .allMatch(each -> each.ready() && each.hostname().isPresent()),
                        "the two are federated, and their computers up"))
                .thenExecute(() -> {
                    final FederatedNetwork reached = reached(near, far).orElseThrow();
                    helper.assertTrue(!reached.calls(), "the far one lets nobody call");
                    AiFixtures.load(helper.getLevel(), far.networkUuid(), there.nodeUuid(), ModelFile.read(
                            LanguageModels.file(LanguageModels.get(TestAddon.MODEL).orElseThrow(), 8_192L)),
                            Offload.NONE);
                    helper.assertTrue(modelsSeenFrom(near).isEmpty(), "so its model talks to nobody here");
                    final String said = Computers.of(near).flatMap(Networks::of).orElseThrow().query(
                            "SEND 1 dirt TO NETWORK '" + reached.name() + "'", 1).said().english();
                    helper.assertFalse(said.contains("no network called"), "a statement knows it by its name: " + said);
                    askLab(here, there, came);
                })
                .thenWaitUntil(() -> helper.assertTrue(came.size() == 1, "word comes of the first question"))
                .thenExecute(() -> {
                    helper.assertTrue(came.getFirst().startsWith("refused: "), "it is refused: " + came);
                    gateway.setPortSettings(WanFixtures.FAR_PORT, gateway.portSettings(WanFixtures.FAR_PORT)
                            .with(WanRight.CALL, true));
                })
                .thenWaitUntil(() -> helper.assertTrue(reached(near, far).filter(FederatedNetwork::calls).isPresent(),
                        "now it lets it call"))
                .thenExecute(() -> askLab(here, there, came))
                .thenWaitUntil(() -> helper.assertTrue(came.size() == 2, "and of the second"))
                .thenExecute(() -> {
                    helper.assertTrue(came.getLast().startsWith("200 <h1>") && came.getLast().endsWith("POST"),
                            "the far computer's site answers: " + came);
                    final List<LoadedLanguageModel> models = modelsSeenFrom(near);
                    helper.assertTrue(models.size() == 1 && models.getFirst().computer().network().orElseThrow()
                            .equals(far.networkUuid()), "and its model talks to the near one's computers: " + models);
                    gateway.setPortSettings(WanFixtures.FAR_PORT, gateway.portSettings(WanFixtures.FAR_PORT)
                            .with(WanRight.CALL, false));
                })
                .thenWaitUntil(() -> helper.assertTrue(modelsSeenFrom(near).isEmpty(),
                        "until it lets nobody call again"))
                .thenSucceed();
    }

    /* The language models a computer of the network of {@code from} may talk to, none of which is its own. */
    private static List<LoadedLanguageModel> modelsSeenFrom(final MainframeBlockEntity from) {
        return LanguageModels.reachable(Computers.of(from).flatMap(Networks::of).orElseThrow());
    }

    /* How the first network sees the second, when it reaches it. */
    private static Optional<FederatedNetwork> reached(final MainframeBlockEntity from, final MainframeBlockEntity to) {
        return Computers.of(from).flatMap(Networks::of).stream().flatMap(network -> network.federated().stream())
                .filter(each -> each.network().id().equals(to.networkUuid())).findFirst();
    }

    private static void askLab(final CraftingComputerBlockEntity from, final CraftingComputerBlockEntity of,
                               final List<String> came) {
        final String host = Computers.of(of).orElseThrow().hostname().orElseThrow();
        Computers.of(from).orElseThrow().ask("POST", "http://" + host + ":7070/lab", List.of(), "", new IWebReply() {
            @Override
            public void answered(final WebAnswer answer) {
                came.add(answer.status() + " " + answer.body());
            }

            @Override
            public void refused(final Text why) {
                came.add("refused: " + why.english());
            }
        });
    }

    /** A network is read, given and asked for what it stores, written about in its log, and answers a query. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void network_storesGivesAndAnswers(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final StorageKey iron = StorageKey.of(Items.IRON_INGOT);
        final AtomicLong put = new AtomicLong(-1);
        final AtomicLong taken = new AtomicLong();
        final AtomicLong over = new AtomicLong(-1);
        final AtomicReference<OperationStatus> ended = new AtomicReference<>();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(networkOf(helper, net.mainframe()).map(INetwork::running)
                        .orElse(false), "the network runs"))
                .thenExecuteAfter(SETTLE, () -> {
                    final INetwork network = networkOf(helper, net.mainframe()).orElseThrow();
                    helper.assertTrue(network.capacityMb() > 0 && network.computers().size() >= 2,
                            "it has room and computers: " + network.computers().size());
                    helper.assertTrue(network.put(iron, 40, "lab", (status, done) -> put.set(done)).isPresent(),
                            "it takes the iron on");
                })
                .thenWaitUntil(() -> helper.assertTrue(put.get() == 40, "all of it goes in: " + put.get()))
                .thenExecute(() -> {
                    final INetwork network = networkOf(helper, net.mainframe()).orElseThrow();
                    helper.assertTrue(network.stored(iron) == 40 && network.contents().get(iron) == 40,
                            "and is stored: " + network.contents());
                    final QueryAnswer rows = network.query("QUERY items", 10);
                    helper.assertTrue(rows.ok() && !rows.rows().isEmpty() && !rows.columns().isEmpty(),
                            "a query has a row of it: " + rows);
                    helper.assertFalse(network.query("QUERY nothing at all", 10).ok(), "a bad one says so");
                    helper.assertTrue(network.take(iron, 15, (kind, amount, simulate) -> {
                        if (!simulate) {
                            taken.addAndGet(amount);
                        }
                        return amount;
                    }, "lab", (status, done) -> {
                        ended.set(status);
                        over.set(done);
                    }).isPresent(), "it takes the pull on");
                    network.log(EventLevel.WARN, null, Text.literal("the lab was here"));
                })
                .thenWaitUntil(() -> helper.assertTrue(over.get() == 15 && taken.get() == 15,
                        "the iron comes out: " + taken.get() + " of 15, told " + over.get() + ", " + ended.get()))
                .thenExecute(() -> {
                    final INetwork network = networkOf(helper, net.mainframe()).orElseThrow();
                    helper.assertTrue(network.stored(iron) == 25, "the rest stays: " + network.stored(iron));
                    final IAskedOperation tooMuch = network.take(StorageKey.of(Items.DIAMOND), 5,
                            (kind, amount, simulate) -> amount, "lab", null).orElseThrow();
                    helper.assertTrue(tooMuch.over() && tooMuch.status() == OperationStatus.FAILED
                            && tooMuch.why().isPresent(), "what is not stored is not taken, and it says why: "
                            + tooMuch.status() + ", " + tooMuch.why());
                    helper.assertFalse(NetworkEventLog.of(helper.getLevel()).newest(network.id(),
                            helper.getLevel().getGameTime(), event -> event.level() == EventLevel.WARN
                                    && event.message().english().equals("the lab was here"), 1).isEmpty(),
                            "its log has the line");
                })
                .thenSucceed();
    }

    /** What a mod brings to be stored that is no item and no fluid is kept, named and read as everything else is. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void resource_isStoredByTheNetwork(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final StorageKey mana = StorageKey.resource(TestAddon.MANA);
        final AtomicLong put = new AtomicLong(-1);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(networkOf(helper, net.mainframe()).map(INetwork::running)
                        .orElse(false), "the network runs"))
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(networkOf(helper, net.mainframe()).orElseThrow()
                        .put(mana, 900, "lab", (status, done) -> put.set(done)).isPresent(), "it takes mana on"))
                .thenWaitUntil(() -> helper.assertTrue(put.get() == 900, "all of it: " + put.get()))
                .thenExecute(() -> {
                    helper.assertTrue(networkOf(helper, net.mainframe()).orElseThrow().stored(mana) == 900,
                            "and it is stored");
                    helper.assertTrue(StorageKey.byId(mana.id()) != null && mana.equals(StorageKey.byId(mana.id()))
                            && mana.displayName().getString().equals("Mana"), "under its id and its name: "
                            + mana.id() + ", " + mana.displayName().getString());
                })
                .thenSucceed();
    }

    /** A mod's own computer is a computer in everything, and does what its behaviour does while it is on. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void ownComputer_worksAsAComputerAndCountsItsTicks(final GameTestHelper helper) {
        final PersonalComputerBlockEntity standard = computer(helper);
        final BlockPos at = COMPUTER.east(3);
        helper.setBlock(at, TestAddon.COMPUTER.get());
        final PersonalComputerBlockEntity lab = (PersonalComputerBlockEntity) helper.getBlockEntity(at);
        final ItemStackHandler from = standard.getHardware();
        for (int slot = 0; slot < from.getSlots(); slot++) {
            lab.getHardware().setStackInSlot(slot, from.getStackInSlot(slot).copy());
        }
        lab.installOs(TestWorldBuilder.DESKTOP_OS);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(behaviour(helper, lab).ticks() == 0, "off, it counts nothing");
                    lab.togglePower();
                })
                .thenWaitUntil(() -> helper.assertTrue(open(helper, lab).ready() && behaviour(helper, lab).ticks() > 0,
                        "on, its system comes up and it counts"))
                .thenExecute(() -> {
                    final CompoundTag saved = lab.saveWithoutMetadata(helper.getLevel().registryAccess());
                    final int ticks = behaviour(helper, lab).ticks();
                    lab.loadWithComponents(saved, helper.getLevel().registryAccess());
                    helper.assertTrue(behaviour(helper, lab).ticks() == ticks, "and the count is saved with it");
                    helper.assertTrue(open(helper, standard).behaviour(TestAddon.LabBehaviour.class).isEmpty(),
                            "a computer of this mod's own does nothing of it");
                })
                .thenSucceed();
    }

    /** A system says where it keeps a person's folders, and a picture kept there is hung as the desktop's wallpaper. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void folders_areSaidAndAPictureOfOneIsHung(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = computer(helper);
        final IComputer opened = open(helper, pc);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(opened.ready(), "its system comes up"))
                .thenExecute(() -> {
                    helper.assertTrue(opened.files().folder(ComputerFolder.HOME).equals("C:/Users/Public")
                            && opened.files().folder(ComputerFolder.DOCUMENTS).equals("C:/Users/Public/Documents"),
                            "the folders of a Frames: " + opened.files().folder(ComputerFolder.HOME));
                    final String pictures = opened.files().folder(ComputerFolder.PICTURES);
                    final int[] sky = new int[256 * 128];
                    Arrays.fill(sky, 0xFF3399CC);
                    final PaintPicture picture = PaintPicture.of(256, 128, sky);
                    helper.assertTrue(opened.files().write(pictures + "/sky.pix", picture.file()).ok(),
                            "the picture is kept");
                    helper.assertTrue(opened.hangWallpaper(pictures + "/sky.pix")
                                    && pc.console().desktop().wallpaper().equals("pix:Users/Public/Pictures/sky.pix"),
                            "and hung: " + pc.console().desktop().wallpaper());
                    opened.files().write(pictures + "/words.txt", "no picture");
                    helper.assertTrue(!opened.hangWallpaper(pictures + "/none.pix")
                            && !opened.hangWallpaper(pictures + "/words.txt"), "what is no picture is not hung");
                    helper.assertTrue(PaintPicture.read(opened.files().read(pictures + "/sky.pix").content())
                            .filter(read -> read.width() == 128 && read.height() == 64
                                    && read.argb()[0] == 0xFF3399CC).isPresent(), "and read back as it was drawn");
                })
                .thenSucceed();
    }

    /** On a Linux the folders are the home's, written as its prompt writes them, and a command knows its own. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void folders_ofALinuxAreItsHomes(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(
                COMPUTER, ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu"));
        final IComputer opened = open(helper, pc);
        final AtomicReference<IPrompt> prompt = new AtomicReference<>();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(opened.ready(), "its system comes up"))
                .thenExecute(() -> {
                    final String documents = opened.files().folder(ComputerFolder.DOCUMENTS);
                    helper.assertTrue(documents.equals("/home/player/Documents"), "a Linux's documents: " + documents);
                    helper.assertTrue(opened.files().write(documents + "/plan.txt", "one").ok()
                            && opened.files().read("~/Documents/plan.txt").content().equals("one"),
                            "a file is where the folder says");
                    pc.console().install(TestAddon.PROBE.toString());
                    prompt.set(opened.prompt(TestAddon.PROBE, null));
                    prompt.get().type("cd ~/Documents");
                    final List<String> said = words(prompt.get().type("labprobe where"));
                    helper.assertTrue(said.contains("at /home/player/Documents"), "a command knows its folder: "
                            + said);
                })
                .thenSucceed();
    }

    /** A chest leaves a mod's own language model on a medium, named in its table; one nobody brings leaves none. */
    @GameTest(template = ARENA)
    public static void languageModel_isLeftInAChestByItsName(final GameTestHelper helper) {
        final ModelFile found = carried(drawn(helper, TestAddon.MODEL.toString()));
        helper.assertTrue(found != null && found.name().equals("Babble") && found.speaks()
                && found.language().equals(TestAddon.MODEL.toString()) && found.window() == 32_768L,
                "the medium carries the model as it was brought: " + found);
        helper.assertTrue(carried(drawn(helper, "jstests:nobody")) == null, "and none of a mod that is not there");
        final ModelFile given = carried(LanguageModels.on(new ItemStack(ComputingModule.disk(StorageTier.SSD,
                DiskSize.GB_500)), LanguageModels.get(TestAddon.MODEL).orElseThrow(), 8_192L));
        helper.assertTrue(given != null && given.name().equals("Babble") && given.window() == 8_192L,
                "a mod puts one on a disk the same way: " + given);
        helper.succeed();
    }

    /** A mod's own computer broken by a player comes back once, with its parts in it, as this mod's own do. */
    @GameTest(template = ARENA)
    public static void ownComputer_brokenComesBackOnceAndWhole(final GameTestHelper helper) {
        helper.setBlock(COMPUTER, TestAddon.COMPUTER.get());
        final PersonalComputerBlockEntity lab = (PersonalComputerBlockEntity) helper.getBlockEntity(COMPUTER);
        lab.getHardware().setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get()));
        final BlockPos at = helper.absolutePos(COMPUTER);
        final FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.setPos(Vec3.atCenterOf(at.above(2)));
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        helper.assertTrue(player.gameMode.destroyBlock(at), "the player breaks it");
        final List<ItemStack> dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(3))
                .stream().map(ItemEntity::getItem).toList();
        helper.assertTrue(dropped.size() == 1 && dropped.getFirst().is(TestAddon.COMPUTER.get().asItem())
                && dropped.getFirst().getCount() == 1, "it comes back once, its parts inside: " + dropped);
        helper.succeed();
    }

    /** A mod's own printer, scanner and monitor link to a computer and work, each as its mod says. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void ownDevices_linkAndWork(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = computer(helper);
        helper.setBlock(COMPUTER.south(), TestAddon.PRINTER.get());
        helper.setBlock(COMPUTER.north(), TestAddon.SCANNER.get());
        helper.setBlock(COMPUTER.west(), TestAddon.MONITOR.get().defaultBlockState());
        final PrinterBlockEntity printer = (PrinterBlockEntity) helper.getBlockEntity(COMPUTER.south());
        final ScannerBlockEntity scanner = (ScannerBlockEntity) helper.getBlockEntity(COMPUTER.north());
        printer.paper().setStackInSlot(0, new ItemStack(Items.PAPER, 5));
        helper.assertTrue(printer.model().pageTicks() == 12 && printer.model().queueName().equals("plotter")
                && printer.model().color(), "the printer is the mod's: " + printer.model().serializedName());
        helper.assertTrue(scanner.model().pageTicks() == 7, "and the scanner: " + scanner.model());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(Printers.of(helper.getLevel(), pc).contains(printer)
                        && helper.getBlockEntity(COMPUTER.west()) instanceof MonitorBlockEntity
                        && open(helper, pc).ready(), "the printer links to the computer"))
                .thenExecute(() -> {
                    final PrintedDocument page = Printers.text("lab.txt", "lab", "Lab", "one page", false, 1, 1);
                    helper.assertTrue(Printers.print(helper.getLevel(), printer, page, 1, "lab").ok(),
                            "it takes a page");
                })
                .thenWaitUntil(() -> helper.assertTrue(!printer.output().getStackInSlot(0).isEmpty(),
                        "and the page comes out"))
                .thenSucceed();
    }

    /** A mod's own rack unit takes its rows, draws, cools and works on every tick of its rack. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void ownRackUnit_isSeatedDrawsCoolsAndWorks(final GameTestHelper helper) {
        final BlockPos at = new BlockPos(2, 2, 2);
        final ServerRackBlockEntity rack = TestWorldBuilder.forGameTest(helper).placeSeededRack(at);
        final int budget = rack.thermalBudgetWatts();
        final double drawn = rack.drawnWatts();
        helper.assertTrue(rack.getServers().insertItem(2, new ItemStack(TestAddon.COUNTER.get()), false).isEmpty(),
                "the rack seats it at row 2");
        helper.assertFalse(rack.getServers().isItemValid(3, new ItemStack(TestAddon.COUNTER.get())),
                "and it covers row 3, two rows tall");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.thermalBudgetWatts() == budget + TestAddon.COUNTER_COOLS,
                            "it takes heat away: " + budget + " to " + rack.thermalBudgetWatts());
                    helper.assertTrue(rack.drawnWatts() >= drawn + TestAddon.COUNTER_WATTS,
                            "and draws: " + drawn + " to " + rack.drawnWatts());
                    helper.assertTrue(rack.unitCodeAt(2) == ServerRackBlockEntity.UNIT_CXL_MEMORY_POOL
                            && RackUnitItem.kindOf(rack.getServers().getStackInSlot(2)) == RackUnitItem.Kind.BROUGHT,
                            "it is drawn with the face its mod chose: " + rack.unitCodeAt(2));
                    helper.assertTrue(seen(helper, at).contains("unit 2 on with 1"),
                            "and works beside the rack's server: " + seen(helper, at));
                    rack.toggleBayPower(2);
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(seen(helper, at).contains("unit 2 off with 1")
                        && rack.drawnWatts() < drawn + TestAddon.COUNTER_WATTS, "switched off, it draws nothing"))
                .thenSucceed();
    }

    /** A mod's own Mainframe module docks on the Mainframe of its style, and does what its behaviour does. */
    @GameTest(template = "wan", timeoutTicks = 200)
    public static void ownModule_docksAndTakesTheHand(final GameTestHelper helper) {
        final BlockPos mainframe = new BlockPos(7, 1, 4);
        final Direction facing = Direction.NORTH;
        NetworkFixtures.formRunningMainframe(helper, mainframe, facing);
        final BlockPos at = MainframeModuleStructure.place(mainframe, facing, MainframeSide.LEFT, 1);
        final Block block = TestAddon.MODULE.get();
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(seen(helper, at).contains("docked on "
                        + HostScope.MAINFRAME.id()), "it docks on the Mainframe: " + seen(helper, at)))
                .thenExecute(() -> {
                    final AbstractMainframeModuleBlockEntity module =
                            (AbstractMainframeModuleBlockEntity) helper.getBlockEntity(at);
                    helper.assertTrue(module.getType() == MainframeModules.BROUGHT_BE.get(), "as a brought module");
                    module.used(ItemStack.EMPTY, helper.absolutePos(at), FakePlayerFactory.getMinecraft(
                            helper.getLevel()), InteractionHand.MAIN_HAND, null);
                    helper.assertTrue(seen(helper, at).contains("used"), "the player's hand reaches it");
                    helper.getLevel().destroyBlock(helper.absolutePos(at), false);
                    helper.assertTrue(seen(helper, at).contains("spilled"), "and broken it drops what it held: "
                            + seen(helper, at));
                })
                .thenSucceed();
    }

    /** A mod's language model is a file, loads as every model does, and its conversations hold its machine's tokens. */
    @GameTest(template = ARENA, timeoutTicks = 2_400)
    public static void languageModel_loadsAndItsConversationsHoldTokens(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        world.setBlock(EXA_CABLE, ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity exa = AiFixtures.exaComputer(world, EXA, ItemStack.EMPTY,
                Programs.NEURAL_MANAGER);
        final LanguageModelDef babble = LanguageModels.get(TestAddon.MODEL).orElseThrow();
        helper.assertTrue(LanguageModels.all().contains(babble), "the model is one there is");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(open(helper, exa).ready() && networkOf(helper, net.mainframe())
                        .isPresent() && LanguageModels.windowOn(open(helper, exa), babble) > 0,
                        "the computer comes up and the model fits it"))
                .thenExecute(() -> {
                    final IComputer computer = open(helper, exa);
                    final long window = LanguageModels.windowOn(computer, babble);
                    helper.assertTrue(window <= babble.largestWindow(), "with a window it takes: " + window);
                    computer.files().makeFolder("C:/models");
                    helper.assertTrue(computer.files().write("C:/models/babble.mdl",
                            LanguageModels.file(babble, 8_192L)).ok(), "its file is written");
                    final LanguageModels.Answer answer = LanguageModels.load(networkOf(helper, net.mainframe())
                            .orElseThrow(), "babble", computer, "lab");
                    helper.assertTrue(answer.ok(), "the network takes the load on: " + answer.said().english());
                })
                .thenWaitUntil(() -> helper.assertTrue(LanguageModels.loaded(networkOf(helper, net.mainframe())
                        .orElseThrow()).size() == 1, "and it is loaded"))
                .thenExecute(() -> {
                    final INetwork network = networkOf(helper, net.mainframe()).orElseThrow();
                    final LoadedLanguageModel loaded = LanguageModels.loaded(network).getFirst();
                    final int room = loaded.roomFor();
                    helper.assertTrue(loaded.model() == babble && loaded.window() == 8_192L && room > 0,
                            "with room to talk: " + loaded);
                    final List<ITokenLease> talks = new ArrayList<>();
                    for (int talk = 0; talk < room; talk++) {
                        talks.add(LanguageModels.hold(loaded, "talk " + talk).orElseThrow());
                    }
                    helper.assertTrue(LanguageModels.hold(loaded, "one more").isEmpty(),
                            "every token held, there is room for no more");
                    talks.getFirst().release();
                    helper.assertTrue(LanguageModels.hold(loaded, "one more").isPresent(),
                            "a conversation over leaves its room");
                    talks.forEach(ITokenLease::release);
                    helper.assertTrue(LanguageModels.unload(network, "babble", open(helper, exa)).ok(), "it goes");
                })
                .thenWaitUntil(() -> helper.assertTrue(LanguageModels.loaded(networkOf(helper, net.mainframe())
                        .orElseThrow()).isEmpty(), "and is loaded no more"))
                .thenSucceed();
    }

    /** An engine of a mod's own runs the plan its planner finds the cheapest, not the first that fits. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void engine_plansAsItsPlannerSays(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final CraftingPattern fromBamboo = new CraftingPattern(CraftingFixtures.grid(Items.BAMBOO),
                new ItemStack(Items.STICK, 4));
        final List<CraftingPattern> patterns = List.of(fromBamboo, CraftingFixtures.sticksPattern(),
                CraftingFixtures.planksPattern(4));
        final Map<StorageKey, Long> stock = Map.of(StorageKey.of(Items.BAMBOO), 8L, StorageKey.of(Items.OAK_LOG), 8L);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MainframeBlockEntity mainframe = net.mainframe();
                    helper.assertTrue(steps(mainframe, patterns, stock) == 1,
                            "the engine a Mainframe comes with takes the first that fits");
                    mainframe.installEngine(TestAddon.ENGINE);
                    helper.assertTrue(mainframe.activateEngine(TestAddon.ENGINE), "the add-on's engine runs");
                    helper.assertTrue(steps(mainframe, patterns, stock) == 2,
                            "which finds the plan with the most steps the cheapest: "
                                    + steps(mainframe, patterns, stock));
                })
                .thenSucceed();
    }

    /**
     * What the add-on makes on the chain is offered with this mod's own: its mould at the moulder, its film at the
     * printer, and its chip, whose mask the stations of its era write and whose wafers say where they stand.
     */
    @GameTest(template = ARENA)
    public static void chain_knowsAnAddonsMouldFilmAndChip(final GameTestHelper helper) {
        helper.assertTrue(MouldCutting.offerOf(TestAddon.MOULD).map(MouldCutting.Offer::kind)
                        .equals(Optional.of(MouldCutting.Kind.FANS)) && MouldCutting.isTool(TestAddon.MOULD)
                        && MouldCutting.toolOf(TestAddon.MOULDED).equals(Optional.of(TestAddon.MOULD)),
                "the moulder cuts its mould, and shapes its part in it");
        helper.assertTrue(FilmPrinting.offerOf(TestAddon.FILM).isPresent(), "the printer prints its film");
        helper.assertTrue(MaskWriting.offers(ChainMachineSite.machine("lithography_arf"),
                        HardwareEra.STANDARD).stream().anyMatch(offer -> offer.mask() == TestAddon.CHIP_MASK),
                "the station of its era writes its chip's mask");
        Map.of(WaferStep.EXPOSED, ChipWafers.Step.EXPOSED, WaferStep.ETCHED, ChipWafers.Step.ETCHED, WaferStep.DOPED,
                ChipWafers.Step.DOPED, WaferStep.FINISHED, ChipWafers.Step.FINISHED).forEach((said, step) ->
                helper.assertTrue(ChipWafers.stageOf(TestAddon.WAFERS.get(said).asItem()).map(ChipWafers.Stage::step)
                        .equals(Optional.of(step)), "its wafer is known as " + step.path()));
        helper.assertTrue(ChipWafers.ofChip(TestAddon.CHIP).isPresent() && ChipWafers.isMask(TestAddon.CHIP_MASK),
                "and so are its chip and its mask");
        helper.succeed();
    }

    /** What the add-on declared as the game loaded is there, and what it may not declare was refused. */
    @GameTest(template = ARENA)
    public static void kinds_areThereOnceTheGameHasLoaded(final GameTestHelper helper) {
        final Architecture perceiver = Architecture.named(TestAddon.ARCHITECTURE);
        helper.assertTrue(perceiver != null && Architecture.all().contains(perceiver) && perceiver.generates(),
                "the architecture is one there is: " + perceiver);
        helper.assertTrue(MirrorRepositories.byId(TestAddon.REPOSITORY).map(each -> MirrorRepositories.ALL
                .contains(each)).orElse(false), "the mirrors list the add-on's repository");
        helper.assertTrue(BroughtPhoneApps.of(TestAddon.PHONE_APP.toString()).isPresent(),
                "the stores have its phone app");
        helper.assertTrue(JsComputersApi.program(TestAddon.PROBE).isPresent()
                && JsComputersApi.operatingSystem(TestWorldBuilder.DESKTOP_OS).isPresent()
                && JsComputersApi.program(TestAddon.MANA).isEmpty(), "programs and systems are found by their ids");
        helper.assertTrue(TestAddon.refused().contains(TestAddon.PROBE.getPath()),
                "a second program of the same path is refused as the game loads: " + TestAddon.refused());
        final ResourceLocation picture = ResourceLocation.fromNamespaceAndPath(JsTests.MODID, "lab_splash");
        final OsDef system = JsComputersApi.operatingSystem(TestWorldBuilder.DESKTOP_OS).orElseThrow();
        helper.assertTrue(system.ownSplash().isEmpty() && system.withSplash(picture).ownSplash().equals(
                picture.toString()) && system.withSplash(picture).bootSplash() != BootSplash.PLAIN,
                "a system with a picture of its mod's names it, and keeps its family's for a client without it");
        helper.succeed();
    }

    private static int steps(final MainframeBlockEntity mainframe, final List<CraftingPattern> patterns,
                             final Map<StorageKey, Long> stock) {
        final CraftPlanner.Plan plan = mainframe.networkOperations().planner().plan(StorageKey.of(Items.STICK), 4,
                patterns, List.of(), stock);
        return plan.steps().size();
    }

    /* The one stick a chest gives whose table names that language model. */
    private static ItemStack drawn(final GameTestHelper helper, final String model) {
        final JsonElement table = JsonParser.parseString("""
                {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item",
                 "name": "jsc:usb_flash_drive_64g", "functions": [{"function": "jsc:pretrained_model",
                 "language": "%s"}]}]}]}""".formatted(model));
        return LootTable.DIRECT_CODEC.parse(helper.getLevel().registryAccess().createSerializationContext(
                        JsonOps.INSTANCE), table).getOrThrow()
                .getRandomItems(new LootParams.Builder(helper.getLevel()).withParameter(LootContextParams.ORIGIN,
                        Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO))).create(LootContextParamSets.CHEST))
                .getFirst();
    }

    @Nullable
    private static ModelFile carried(final ItemStack medium) {
        final String file = medium.get(ComputingComponents.CARRIED_MODEL.get());
        return file == null ? null : ModelFile.read(file);
    }

    private static PersonalComputerBlockEntity computer(final GameTestHelper helper) {
        return TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(COMPUTER);
    }

    private static IComputer open(final GameTestHelper helper, final PersonalComputerBlockEntity computer) {
        return Computers.at(helper.getLevel(), IHostAddress.of(computer.getBlockPos())).orElseThrow();
    }

    private static IComputer open(final GameTestHelper helper,
                                  final CraftingComputerBlockEntity computer) {
        return Computers.at(helper.getLevel(), IHostAddress.of(computer.getBlockPos())).orElseThrow();
    }

    private static TestAddon.LabBehaviour behaviour(final GameTestHelper helper,
                                                    final PersonalComputerBlockEntity computer) {
        return open(helper, computer).behaviour(TestAddon.LabBehaviour.class).orElseThrow();
    }

    private static Optional<INetwork> networkOf(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return mainframe.networkUuid() == null ? Optional.empty()
                : Networks.of(helper.getLevel(), mainframe.networkUuid());
    }

    private static List<String> seen(final GameTestHelper helper, final BlockPos at) {
        return List.copyOf(TestAddon.seen(helper.getLevel(), helper.absolutePos(at)));
    }

    /* What the machine's terminal shows, line under line. */
    private static String glass(final IPrompt prompt) {
        return prompt.terminal().stream().map(CliLine::text).collect(Collectors.joining("\n"));
    }

    private static List<String> words(final CommandAnswer answer) {
        return answer.lines().stream().map(CliLine::text).filter(line -> !line.isBlank()).toList();
    }
}
