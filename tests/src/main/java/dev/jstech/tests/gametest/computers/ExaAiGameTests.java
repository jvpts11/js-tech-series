/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaGraphics;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.lithography.ModelCasting;
import dev.jstech.computers.neural.AiMachine;
import dev.jstech.computers.neural.Hx1Cards;
import dev.jstech.computers.neural.InferOperation;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.lithography.LithographyModelsPayload;
import dev.jstech.computers.operation.payload.neural.MachineRow;
import dev.jstech.computers.operation.payload.neural.NeuralStatePayload;
import dev.jstech.computers.operation.payload.neural.NeuralStates;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Exa's AI on an ordinary computer (computers/docs/design/ai.md): a model loaded in a computer's own memory serves
 * an INFER as an AI Server's does; a Tallas HX1 is cast with one trained model no larger than its die, and the
 * computer it sits in serves that model from the card; and the lithography's Models tab says which of the network's
 * models can be cast.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ExaAiGameTests {

    private static final String ARENA = "empty";
    private static final int LONG = 1200;
    private static final int ASKED = 4;
    private static final String STONE = "minecraft:cobblestone";
    private static final long SMALL = 1_000_000L;
    /* More parameters than a Tallas HX1's die holds. */
    private static final long TOO_BIG = Hx1Cards.MOST_PARAMETERS + 1L;
    /* An Exa computer over the network's own, on a cable climbing from the network's. */
    private static final BlockPos EXA_CABLE = new BlockPos(4, 3, 2);
    private static final BlockPos EXA_COMPUTER = new BlockPos(5, 3, 2);

    private ExaAiGameTests() {
    }

    /** A Tallas HX1 is cast with a trained model up to its die's size; a larger or an untrained one is refused. */
    @GameTest(template = ARENA)
    public static void hx1_isCastWithATrainedModelNoLargerThanItsDie(final GameTestHelper helper) {
        final ItemStack card = new ItemStack(ExaGraphics.TALLAS_HX1.get());
        final ModelFile small = stoneModel("small", SMALL);
        final ItemStack cast = Hx1Cards.cast(card, small);
        helper.assertTrue(Hx1Cards.castOn(cast).map(ModelFile::name).equals(Optional.of("small")),
                "the card carries the model it was cast with");
        helper.assertTrue(Hx1Cards.cast(card, stoneModel("big", TOO_BIG)).isEmpty(),
                "a model larger than the die is refused");
        final ModelFile untrained = ModelFile.create(small.id(), "blank", small.icon(), small.tile(),
                Architecture.MLP, SMALL, AiFixtures.SMALL_WINDOW).writing(ModelFile.WRITTEN);
        helper.assertTrue(Hx1Cards.cast(card, untrained).isEmpty(), "an untrained model is refused");
        helper.assertTrue(Hx1Cards.castOn(card).isEmpty(), "and a blank card carries none");
        helper.succeed();
    }

    /**
     * The lithography's Models tab lists the network's models with whether each can be cast, and a cast asked of a
     * desk with no Exa station is refused as needing one.
     */
    @GameTest(template = ARENA)
    public static void modelsTab_saysWhichModelsCanBeCast(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(net.cc().networkUuid() != null,
                        "the computer is on the network"))
                .thenExecute(() -> {
                    final NeuralState state = NeuralState.of(helper.getLevel().getServer());
                    final ModelFile untrained = ModelFile.create(UUID.randomUUID(), "a-blank", "", "",
                            Architecture.MLP, SMALL, AiFixtures.SMALL_WINDOW).writing(ModelFile.WRITTEN);
                    state.seeModel(net.cc().networkUuid(), net.cc().nodeUuid(), "models/a-blank.mdl", untrained);
                    state.seeModel(net.cc().networkUuid(), net.cc().nodeUuid(), "models/b-small.mdl",
                            stoneModel("b-small", SMALL));
                    state.seeModel(net.cc().networkUuid(), net.cc().nodeUuid(), "models/c-big.mdl",
                            stoneModel("c-big", TOO_BIG));
                    final List<LithographyModelsPayload.Row> rows = ModelCasting.rows(helper.getLevel(), net.cc());
                    helper.assertTrue(rows.size() == 3 && rows.get(0).state() == LithographyModelsPayload.Row.UNTRAINED
                                    && rows.get(1).state() == LithographyModelsPayload.Row.FITS
                                    && rows.get(2).state() == LithographyModelsPayload.Row.TOO_BIG,
                            "the tab says each model's state in order; got " + rows);
                    helper.assertTrue(rows.get(2).dieMm2() > rows.get(1).dieMm2(),
                            "and a larger model a larger die");
                    final Optional<TextKey> refused = ModelCasting.cast(helper.getLevel(), net.cc(), 0, 1);
                    helper.assertTrue(refused.equals(Optional.of(ModelCasting.NEEDS_EXA)),
                            "with no Exa station a cast is refused as needing one; got " + refused);
                })
                .thenSucceed();
    }

    /**
     * A computer with an AI framework and a model loaded in its own memory serves an INFER as an AI Server does, and
     * the Neural Manager's This PC page says the model runs from its memory.
     */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void infer_isServedFromAComputersOwnMemory(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = aiComputer(helper);
        final InferOperation[] infer = new InferOperation[1];
        final ModelFile model = stoneModel("in-memory", SMALL);
        helper.startSequence()
                .thenWaitUntil(() -> listed(helper, net))
                .thenExecute(() -> {
                    AiFixtures.load(helper.getLevel(), net.mainframe().networkUuid(), net.cc().nodeUuid(), model,
                            new Offload(0L, model.bytes()));
                    infer[0] = infer(helper, net);
                })
                .thenWaitUntil(() -> helper.assertTrue(infer[0].isDone(), "the INFER ends; made " + infer[0].made()))
                .thenExecute(() -> {
                    helper.assertTrue(infer[0].made() == ASKED && stone(helper, net) == ASKED,
                            "the computer made the four asked; storage holds " + stone(helper, net));
                    NeuralState.of(helper.getLevel().getServer()).unload(net.cc().nodeUuid(), model.id());
                })
                .thenSucceed();
    }

    /**
     * A Tallas HX1 cast with a model, in a computer with a framework, serves that model's INFER from the card with no
     * model loaded at all, and the This PC page lists the card running it.
     */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void infer_isServedByTheModelCastInAnHx1(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        final PersonalComputerBlockEntity exa = exaComputer(world, Hx1Cards.cast(
                new ItemStack(ExaGraphics.TALLAS_HX1.get()), stoneModel("on-card", SMALL)));
        final InferOperation[] infer = new InferOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> listed(helper, net, exa))
                .thenExecute(() -> {
                    helper.assertTrue(Hx1Cards.castIn(exa).isPresent(), "the computer holds the cast card");
                    infer[0] = infer(helper, net);
                })
                .thenWaitUntil(() -> helper.assertTrue(infer[0].isDone(), "the INFER ends; made " + infer[0].made()))
                .thenExecute(() -> {
                    helper.assertTrue(infer[0].made() == ASKED, "the card made the four asked");
                    final NeuralStatePayload.PcRow pc = NeuralStates.build(helper.getLevel(), net.mainframe(),
                            net.mainframe().networkUuid(), exa, Text.EMPTY).pc();
                    helper.assertTrue(pc.hx1().equals("on-card") && pc.machine().held().stream()
                                    .anyMatch(row -> row.kind() == MachineRow.HeldRow.CAST),
                            "This PC lists the card running its model; got " + pc);
                })
                .thenSucceed();
    }

    /* The crafting network, its computer given an AI framework so it serves models. */
    private static TestWorldBuilder.CraftingNetwork aiComputer(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        net.cc().console().install(Programs.TENSORSTREAM.toString());
        return net;
    }

    /* A trained model that knows cobblestone, of {@code parameters} parameters. */
    private static ModelFile stoneModel(final String name, final long parameters) {
        return AiFixtures.trained(name, Architecture.MLP, parameters, DatasetFile.ofItems(STONE, 1_024L, 0L, ""));
    }

    /* An Exa computer with {@code card} over the network's computer, on an Ethernet cable climbing to it. */
    private static PersonalComputerBlockEntity exaComputer(final TestWorldBuilder world, final ItemStack card) {
        world.setBlock(EXA_CABLE, ComputingModule.ETHERNET_CABLE);
        return AiFixtures.exaComputer(world, EXA_COMPUTER, card);
    }

    private static void listed(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        listed(helper, net, net.cc());
    }

    private static void listed(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                               final IOsHost computer) {
        helper.assertTrue(net.mainframe().networkUuid() != null && computer.nodeUuid() != null
                        && NeuralMachines.at(helper.getLevel(), net.mainframe().networkUuid(), computer.nodeUuid())
                        .filter(found -> found.machine().running() && found.machine().framework()).isPresent(),
                "the computer is up with its framework; running " + computer.isRunning() + ", on "
                        + computer.networkUuid() + ", as " + AiMachine.of(computer) + ", built "
                        + (computer.currentBuild() != null) + ", heat " + computer.thermal() + ", energized "
                        + (computer instanceof PersonalComputerBlockEntity pc && pc.energized()) + ", post "
                        + computer.needsPost() + "/" + computer.haltedAtPost() + ", switched "
                        + (computer instanceof PersonalComputerBlockEntity on && on.isManualOn())
                        + ", firmware missing " + computer.firmwareMissing() + ", problems "
                        + (computer.currentBuild() == null ? "-"
                        : computer.currentBuild().validate().problems().stream().map(Text::english).toList()));
    }

    private static InferOperation infer(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        final NeuralWork.Outcome started = NeuralWork.infer(net.mainframe(), StorageKey.of(Items.COBBLESTONE), ASKED,
                null, "", "IQL");
        helper.assertTrue(started.ok() && started.operation() instanceof InferOperation,
                "the INFER starts; said " + started.said().english());
        return (InferOperation) started.operation();
    }

    private static long stone(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        return NetworkStorage.of(helper.getLevel(), net.mainframe().networkUuid()).count(Items.COBBLESTONE);
    }
}
