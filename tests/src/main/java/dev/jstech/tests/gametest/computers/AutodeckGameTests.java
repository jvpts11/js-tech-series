/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.autodeck.AdkDrawing;
import dev.jstech.computers.autodeck.AdkFile;
import dev.jstech.computers.autodeck.AdkPacked;
import dev.jstech.computers.autodeck.AdkTexts;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.operation.payload.AutodeckActionPayload;
import dev.jstech.computers.operation.payload.AutodeckReplyPayload;
import dev.jstech.computers.operation.payload.autodeck.AutodeckPayloads;
import dev.jstech.computers.operation.payload.autodeck.AutodeckTransfers;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.install.SetupGate;
import dev.jstech.computers.os.work.Workloads;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.projector.ProjectedDrawing;
import dev.jstech.core.jstechseries.projector.ProjectorSettings;
import dev.jstech.core.jstechseries.projector.StructureProjector;
import dev.jstech.core.jstechseries.projector.StructureProjectorBlockEntity;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * AutodeckCAD's work on the computer: the Structure Projector beside it listed and sent a drawing it shows, keeps
 * through a save and lets go when switched off; a projector out of reach refused; the network's stock of the blocks a
 * drawing takes counted; what is short requested as a craft; Assist refused without a neural processor; a Create
 * schematic refused without Create; and the program asking two cores
 * (computers/docs/design/programs.md).
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class AutodeckGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final int STOCK = 200;
    private static final int WINDOW = 3;
    private static final BlockPos COMPUTER = new BlockPos(4, 2, 2);
    private static final BlockPos PROJECTOR = COMPUTER.south();
    private static final BlockPos FAR_PROJECTOR = new BlockPos(1, 2, 6);
    private static final BlockPos RACK = new BlockPos(3, 2, 2);
    private static final String STONE = "minecraft:stone_bricks";
    /* The transfers the tests sent, each numbered as a window numbers its own. */
    private static int transfers;

    private AutodeckGameTests() {
    }

    /** The projector beside the computer is listed, shows the drawing sent, keeps it saved and lets it go when off. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void send_putsTheDrawingOnTheProjectorBesideTheComputer(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        final StructureProjectorBlockEntity projector = projector(helper, PROJECTOR);
        final ServerPlayer player = GameTestPlayers.join(helper, "drafter");
        final long at = projector.getBlockPos().asLong();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(projector.linkedOwner().isPresent(),
                        "the projector links to the computer it stands against"))
                .thenExecute(() -> {
                    final AutodeckReplyPayload listed = answer(helper, player, pc, AutodeckActionPayload.PROJECTORS,
                            "", "");
                    helper.assertTrue(listed.ok() && listed.numbers().equals(List.of(at)),
                            "the projector is listed by its place; got " + listed.numbers());
                    final AutodeckReplyPayload sent = answer(helper, player, pc, AutodeckActionPayload.SEND,
                            at + ";1;0;0;0", AdkFile.write(gatehouse()));
                    helper.assertTrue(sent.ok(), "the drawing is sent; said " + sent.message().english());
                    final ProjectedDrawing drawing = projector.sentDrawing().orElse(null);
                    helper.assertTrue(drawing != null && "Gatehouse".equals(drawing.name())
                            && drawing.cells().length == 3, "the projector holds the drawing with its three blocks");
                    helper.assertTrue(!drawing.origin().isEmpty(), "named by the program that sent it");
                    int lowest = Integer.MAX_VALUE;
                    for (final int cell : drawing.cells()) {
                        lowest = Math.min(lowest, Math.min(ProjectedDrawing.xOf(cell),
                                Math.min(ProjectedDrawing.yOf(cell), ProjectedDrawing.zOf(cell))));
                    }
                    helper.assertValueEqual(lowest, 0, "the drawing's low corner is its origin");
                    final ProjectorSettings shown = projector.settings();
                    helper.assertTrue(shown.chosen().equals(Optional.of(ProjectedDrawing.CHOSEN)) && shown.on()
                            && shown.turn() == 1, "and shows it, switched on, turned as the window asked");
                    helper.assertTrue(projector.preview().isPresent(), "with a preview to draw");
                })
                .thenExecute(() -> {
                    final CompoundTag saved = projector.saveWithoutMetadata(helper.getLevel().registryAccess());
                    final StructureProjectorBlockEntity copy = new StructureProjectorBlockEntity(
                            projector.getBlockPos(), projector.getBlockState());
                    copy.loadWithComponents(saved, helper.getLevel().registryAccess());
                    helper.assertTrue(copy.sentDrawing().equals(projector.sentDrawing()),
                            "the drawing is kept through a save");
                    projector.apply(new ProjectorSettings(Optional.empty(), 0, false, 0, false, false));
                    helper.assertTrue(projector.sentDrawing().isEmpty(), "and let go when it is switched off");
                    GameTestPlayers.leave(player);
                })
                .thenSucceed();
    }

    /** A projector the computer's cable does not reach is neither listed nor sent to; an empty drawing is refused. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void send_toAProjectorOutOfReachIsRefused(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        final StructureProjectorBlockEntity far = projector(helper, FAR_PROJECTOR);
        final ServerPlayer player = GameTestPlayers.join(helper, "drafter");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final AutodeckReplyPayload listed = answer(helper, player, pc, AutodeckActionPayload.PROJECTORS,
                            "", "");
                    helper.assertTrue(!listed.ok() && listed.numbers().isEmpty(), "no projector is listed");
                    final AutodeckReplyPayload sent = answer(helper, player, pc, AutodeckActionPayload.SEND,
                            far.getBlockPos().asLong() + ";0;0;0;0", AdkFile.write(gatehouse()));
                    helper.assertTrue(!sent.ok() && far.sentDrawing().isEmpty(),
                            "the drawing is not sent; said " + sent.message().english());
                    final AutodeckReplyPayload empty = answer(helper, player, pc, AutodeckActionPayload.SEND,
                            far.getBlockPos().asLong() + ";0;0;0;0", AdkFile.write(new AdkDrawing("blank")));
                    helper.assertValueEqual(empty.message().english(), AdkTexts.UNREADABLE.text().english(),
                            "a drawing with no block is refused as unreadable");
                    GameTestPlayers.leave(player);
                })
                .thenSucceed();
    }

    /** The stock is the network's count of each block named, in the order asked, nothing for a name of no block. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void stock_countsTheNetworksBlocksByTheirIds(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final ServerPlayer player = GameTestPlayers.join(helper, "drafter");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> rack(helper).getServerStorage(0).insert(Items.COBBLESTONE, STOCK))
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().snapshot()
                        .getOrDefault(StorageKey.of(Items.COBBLESTONE), 0L) == STOCK, "the network indexes the stone"))
                .thenExecute(() -> {
                    final AutodeckReplyPayload stock = answer(helper, player, mainframe, AutodeckActionPayload.STOCK,
                            "minecraft:cobblestone;" + STONE + ";not a block", "");
                    helper.assertTrue(stock.ok(), "the stock is read");
                    helper.assertTrue(stock.words().equals(List.of("minecraft:cobblestone", STONE, "not a block")),
                            "every name asked, in order; got " + stock.words());
                    helper.assertTrue(stock.numbers().equals(List.of((long) STOCK, 0L, 0L)),
                            "with the network's counts; got " + stock.numbers());
                    helper.assertTrue(!stock.network().isEmpty(), "and the network named, for the ribbon");
                    GameTestPlayers.leave(player);
                })
                .thenSucceed();
    }

    /** What is short is requested as a craft the network makes; a lone computer and names of no block ask nothing. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void request_craftsWhatIsShort(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final ServerPlayer player = GameTestPlayers.join(helper, "drafter");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.OAK_LOG, 2);
                    net.cc().loadPattern(CraftFiles.oakPlanks());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final AutodeckReplyPayload nothing = answer(helper, player, net.mainframe(),
                            AutodeckActionPayload.REQUEST, "nothing here=8;minecraft:oak_planks=x", "");
                    helper.assertTrue(!nothing.ok() && nothing.words().isEmpty(), "nothing readable, nothing asked");
                    final AutodeckReplyPayload asked = answer(helper, player, net.mainframe(),
                            AutodeckActionPayload.REQUEST, "minecraft:oak_planks=8", "");
                    helper.assertTrue(asked.ok() && asked.words().size() == 1,
                            "one Operation is queued; said " + asked.message().english());
                })
                .thenWaitUntil(() -> helper.assertTrue(net.storage(helper.getLevel()).count(Items.OAK_PLANKS) == 8,
                        "and the network crafts the 8 planks"))
                .thenExecute(() -> GameTestPlayers.leave(player))
                .thenSucceed();
    }

    /** A computer on no network has no stock to read and nothing to request from. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void request_onAComputerWithNoNetworkIsRefused(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        final ServerPlayer player = GameTestPlayers.join(helper, "drafter");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final String noNetwork = AdkTexts.NO_NETWORK.text().english();
                    helper.assertValueEqual(answer(helper, player, pc, AutodeckActionPayload.STOCK, STONE, "")
                            .message().english(), noNetwork, "no stock without a network");
                    final AutodeckReplyPayload request = answer(helper, player, pc, AutodeckActionPayload.REQUEST,
                            STONE + "=4", "");
                    helper.assertValueEqual(request.message().english(), noNetwork, "no request without a network");
                    helper.assertValueEqual(request.network(), "", "and no network named");
                    GameTestPlayers.leave(player);
                })
                .thenSucceed();
    }

    /** Assist drafts only on a machine with a neural processor strong enough; a desktop computer is told so. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void assist_needsANeuralProcessor(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        final ServerPlayer player = GameTestPlayers.join(helper, "drafter");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final AutodeckReplyPayload drafted = answer(helper, player, pc, AutodeckActionPayload.ASSIST,
                            "a gatehouse, nine by seven, battlements", "");
                    helper.assertTrue(!drafted.ok() && drafted.words().isEmpty(),
                            "no draft without a neural processor; said " + drafted.message().english());
                    GameTestPlayers.leave(player);
                })
                .thenSucceed();
    }

    /** Without Create a drawing is not printed as a schematic, and the window is told why. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void printSchematic_withoutCreateIsRefused(final GameTestHelper helper) {
        if ("present".equals(System.getProperty("jsc.gametests.create"))) {
            helper.succeed();
            return;
        }
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        final ServerPlayer player = GameTestPlayers.join(helper, "drafter");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final AutodeckReplyPayload printed = answer(helper, player, pc,
                            AutodeckActionPayload.PRINT_SCHEMATIC, "", AdkFile.write(gatehouse()));
                    helper.assertTrue(!printed.ok() && printed.message().english().equals(
                            AdkTexts.NO_CREATE.text().english()), "refused for want of Create; said "
                            + printed.message().english());
                    GameTestPlayers.leave(player);
                })
                .thenSucceed();
    }

    /** AutodeckCAD asks the two cores of a Workstation Computer, and installs where there are as many. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void setup_asksTwoCoresAndInstallsWhereTheyAre(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ProgramSpec spec = Programs.get(Programs.AUTODECK);
                    helper.assertTrue(spec != null, "AutodeckCAD is a program");
                    helper.assertValueEqual(Workloads.minCores(spec.id().toString()), 2,
                            "it asks two cores, as a professional program does");
                    helper.assertTrue(pc.cpuCores() >= 2, "the desktop computer has them; it has "
                            + pc.cpuCores());
                    helper.assertTrue(SetupGate.refusal(pc, spec, false, true).isEmpty(),
                            "so it installs there; said " + SetupGate.refusal(pc, spec, false, true)
                                    .map(said -> said.english()).orElse(""));
                })
                .thenSucceed();
    }

    private static AutodeckReplyPayload answer(final GameTestHelper helper, final ServerPlayer player,
                                               final AbstractComputerBlockEntity computer, final int action,
                                               final String arg, final String drawing) {
        // The drawing travels as the window sends it: packed, in parts, then the action naming the transfer.
        final AdkDrawing read = AdkFile.read(drawing).orElse(new AdkDrawing("blank"));
        final List<byte[]> parts = AdkPacked.parts(AdkPacked.pack(read));
        final int transfer = ++transfers;
        for (int i = 0; i < parts.size(); i++) {
            AutodeckTransfers.part(player.getUUID(), transfer, i, parts.size(), parts.get(i));
        }
        final AutodeckReplyPayload reply = AutodeckPayloads.answer(helper.getLevel(), player,
                new AutodeckActionPayload(computer.hostAddress(), WINDOW, action, arg, transfer, read.count()));
        if (reply == null) {
            throw new IllegalStateException("no computer answered at " + computer.getBlockPos());
        }
        helper.assertValueEqual(reply.window(), WINDOW, "the answer goes to the window that asked");
        return reply;
    }

    /* A small drawing: two stone-brick blocks and one above, away from the drawing's corner. */
    private static AdkDrawing gatehouse() {
        final AdkDrawing drawing = new AdkDrawing("Gatehouse");
        drawing.put(5, 3, 7, STONE);
        drawing.put(6, 3, 7, STONE);
        drawing.put(5, 4, 7, STONE);
        return drawing;
    }

    private static StructureProjectorBlockEntity projector(final GameTestHelper helper, final BlockPos at) {
        helper.setBlock(at, StructureProjector.BLOCK.get());
        if (helper.getBlockEntity(at) instanceof StructureProjectorBlockEntity projector) {
            return projector;
        }
        throw new IllegalStateException("no projector at " + at);
    }

    /** A running Mainframe, a cable and a rack with one server, the rack behind the cable. */
    private static MainframeBlockEntity storageNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe =
                TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        TestWorldBuilder.forGameTest(helper).placeSeededRack(RACK, Direction.EAST);
        return mainframe;
    }

    private static ServerRackBlockEntity rack(final GameTestHelper helper) {
        if (helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        throw new IllegalStateException("no rack at " + RACK);
    }
}
