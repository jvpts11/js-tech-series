/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.neural.InferOperation;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A program's AI asks (computers/docs/design/ai.md): each of Sigma's Operations calls for the AI is asked as its IQL
 * statement is, so a SAMPLE from a program writes its dataset, a TRAIN or LOAD of a model the network lacks is
 * refused, and an INFER is queued to wait for a model.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class IqlAiGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final int STOCK = 32;
    private static final int SAMPLED = 16;
    private static final String PROGRAM = """
            using System.*; using System.Operations.*; namespace Programs;
            class Asker {
                static void Main() {
                    AskResult sampled = Operations.Sample("minecraft:cobblestone", 16, "datasets/train.ds");
                    AskResult trained = Operations.Train("nothing", "datasets/train.ds");
                    AskResult inferred = Operations.Infer("minecraft:diamond", 4);
                    AskResult loaded = Operations.Load("nothing", "srv-none");
                    Console.PrintLine((sampled.Ok ? "y" : "n") + (trained.Ok ? "y" : "n")
                            + (inferred.Ok ? "y" : "n") + (loaded.Ok ? "y" : "n"));
                    Console.PrintLine(trained.Message);
                }
            }
            """;

    private IqlAiGameTests() {
    }

    /**
     * A program asks the AI as IQL does: its SAMPLE starts and reads the cobblestone away into a dataset on the
     * computer's disk, its TRAIN and LOAD of a model the network lacks are refused with why, and its INFER is queued.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void aProgramsAiAsks_runAsTheirStatementsDo(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.COBBLESTONE, STOCK);
                    final MachinePrograms.Started started = net.cc().programs().start("asker.asm", listing(PROGRAM),
                            1, net.cc());
                    helper.assertTrue(started.ok(), "the program starts: " + started.message());
                    net.cc().programs().tick(100_000);
                    final List<String> said = net.cc().programs().byId(started.id()).process().console();
                    helper.assertTrue(said.size() == 2 && said.getFirst().equals("ynyn"),
                            "the SAMPLE and the INFER are taken, the TRAIN and the LOAD refused; said " + said);
                    helper.assertTrue(!said.get(1).isBlank(), "a refusal says why; said " + said);
                })
                .thenWaitUntil(() -> {
                    final Optional<NeuralState.DatasetEntry> dataset = AiFixtures.dataset(helper.getLevel(),
                            net.mainframe().networkUuid());
                    helper.assertTrue(dataset.isPresent() && dataset.get().dataset().samples() == SAMPLED,
                            "the program's SAMPLE wrote " + SAMPLED + " samples; got " + dataset);
                })
                .thenExecute(() -> {
                    final long left = NetworkStorage.of(helper.getLevel(), net.mainframe().networkUuid())
                            .count(Items.COBBLESTONE);
                    helper.assertTrue(left == STOCK - SAMPLED, "the samples were read away, " + left + " left");
                    helper.assertTrue(net.mainframe().liveOperations().stream()
                            .anyMatch(InferOperation.class::isInstance), "the INFER waits for a model");
                    net.mainframe().liveOperations().stream().filter(InferOperation.class::isInstance)
                            .forEach(INetworkOperation::cancel);
                })
                .thenSucceed();
    }

    /* Compiles {@code source} and gives back the listing the computer is asked to run. */
    private static String listing(final String source) {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Asker.sgs", source)));
        if (!built.ok()) {
            throw new IllegalStateException(String.join("\n", built.lines()));
        }
        return built.assembly();
    }
}
