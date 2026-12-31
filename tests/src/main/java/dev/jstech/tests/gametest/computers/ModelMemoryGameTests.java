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
import dev.jstech.computers.api.ai.ITokenLease;
import dev.jstech.computers.api.ai.LanguageModelDef;
import dev.jstech.computers.api.ai.LanguageModels;
import dev.jstech.computers.api.ai.LoadedLanguageModel;
import dev.jstech.computers.api.ai.ModelConversation;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.network.INetwork;
import dev.jstech.computers.api.network.Networks;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.OpenComputer;
import dev.jstech.computers.neural.ModelTalks;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.neural.ServedModel;
import dev.jstech.computers.operation.payload.neural.LoadPlacesPayload;
import dev.jstech.computers.operation.payload.neural.MachineRow;
import dev.jstech.computers.operation.payload.neural.MachineRows;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestAddon;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The one account of a machine's video memory (computers/docs/design/ai.md): a model that talks takes its weights and
 * nothing for conversations nobody holds; each conversation takes room as it grows, the one left alone the longest
 * waits in the computer's memory when the card is full, comes back when there is room, and gives it all up at the end.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ModelMemoryGameTests {

    private static final String ARENA = "empty";
    private static final int LONG = 1_200;
    private static final int A_SECOND = 25;
    private static final long WINDOW = 32_768L;
    private static final long TOKENS = 8_000L;
    private static final BlockPos CABLE = new BlockPos(4, 3, 2);
    private static final BlockPos EXA = new BlockPos(5, 3, 2);
    private static final String STONE = "minecraft:cobblestone";
    private static final String FILE = "C:\\models\\babble.mdl";

    private ModelMemoryGameTests() {
    }

    /**
     * Two conversations on a card with room for one and a half: the first waits whole in the computer's memory while
     * the second is answered, comes back when the second is forgotten, and both leave with the model.
     */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void conversations_waitInMemoryWhenTheCardIsFull(final GameTestHelper helper) {
        final Desk desk = desk(helper);
        final UUID first = UUID.randomUUID();
        final UUID second = UUID.randomUUID();
        final long each = Architecture.TRANSFORMER.windowBytes(TOKENS, babble().parameters());
        final ITokenLease[] lease = new ITokenLease[1];
        helper.startSequence()
                .thenWaitUntil(() -> desk.up(helper))
                .thenExecute(() -> {
                    final ModelFile talker = ModelFile.read(LanguageModels.file(babble(), WINDOW));
                    final long left = desk.found(helper).machine().vramBytes() - talker.bytes() - each * 3L / 2L;
                    desk.load(helper, talker);
                    desk.load(helper, AiFixtures.trained("filler", Architecture.MLP, left / 2L,
                            DatasetFile.ofItems(STONE, 1_024L, 0L, "")));
                })
                .thenIdle(A_SECOND)
                .thenExecute(() -> {
                    helper.assertTrue(desk.state(helper).loaded(desk.pc().nodeUuid()).stream()
                            .noneMatch(loaded -> loaded.offload().spilled()), "both models are on the card whole");
                    lease[0] = LanguageModels.hold(desk.model(), new ModelConversation(first, "Smelter", "Dev", TOKENS))
                            .orElseThrow();
                    helper.assertValueEqual(desk.talk(helper, first).offload(), new Offload(each, 0L),
                            "the first conversation's place");
                    lease[0].reaches(TOKENS / 2L);
                    helper.assertValueEqual(desk.talk(helper, first).offload().bytes(), each / 2L, "it takes less when"
                            + " it is shorter");
                    lease[0].reaches(TOKENS);
                    lease[0].release();
                })
                .thenIdle(2)
                .thenExecute(() -> {
                    lease[0] = LanguageModels.hold(desk.model(), new ModelConversation(second, "Rails", "Mira", TOKENS))
                            .orElseThrow();
                    helper.assertValueEqual(desk.talk(helper, second).offload(), new Offload(each, 0L),
                            "the one answered now is on the card");
                    helper.assertTrue(desk.talk(helper, first).waits(), "and the one left alone waits in memory: "
                            + desk.talk(helper, first));
                    final List<ServedModel> served = ServedModel.on(desk.pc());
                    helper.assertTrue(served.stream().anyMatch(model -> model.name().equals("Babble")
                                    && model.talks().size() == 2 && model.memoryKb() == each / 1_024L),
                            "the task manager says the same: " + served);
                })
                .thenIdle(A_SECOND)
                .thenExecute(() -> {
                    final MachineRow row = MachineRows.of(helper.getLevel(), desk.found(helper), null);
                    helper.assertTrue(row.load() > 0 && row.tokens() > 0L, "answering works the card: " + row.load()
                            + "%, " + row.tokens() + " tokens a second");
                    helper.assertTrue(row.held().stream().anyMatch(MachineRow.HeldRow::waits),
                            "the Neural Manager lists the one that waits: " + row.held());
                    lease[0].release();
                    LanguageModels.forget(desk.network(), second);
                })
                .thenIdle(A_SECOND)
                .thenExecute(() -> {
                    helper.assertValueEqual(desk.talk(helper, first).offload(), new Offload(each, 0L),
                            "the first comes back to the card");
                    desk.state(helper).unload(desk.pc().nodeUuid(), desk.state(helper).loaded(desk.pc().nodeUuid())
                            .getFirst().model().id());
                    helper.assertTrue(desk.state(helper).talks().on(desk.pc().nodeUuid()).isEmpty(),
                            "the model gone, so is what it held of the conversations");
                })
                .thenSucceed();
    }

    /**
     * A LOAD of a model that talks promises its weights and no window, says where it may go, and once it is loaded a
     * conversation may be as long as the model's own window.
     */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void load_takesTheWeightsAloneOfAModelThatTalks(final GameTestHelper helper) {
        final Desk desk = desk(helper);
        helper.startSequence()
                .thenWaitUntil(() -> desk.up(helper))
                .thenExecute(() -> {
                    helper.assertTrue(desk.open().files().write(FILE, LanguageModels.file(babble(), WINDOW)).ok(),
                            "the model's file is on the disk");
                    NeuralWork.lookOverDisks(helper.getLevel(), desk.pc().networkUuid());
                    final NeuralState.ModelEntry entry = desk.state(helper).model(desk.pc().networkUuid(), "Babble")
                            .orElseThrow();
                    final LoadPlacesPayload places = MachineRows.places(helper.getLevel(), desk.pc().networkUuid(),
                            entry, IHostAddress.NOWHERE);
                    final LoadPlacesPayload.Place here = places.machines().stream()
                            .filter(place -> place.name().equals(desk.pc().hostname())).findFirst().orElseThrow();
                    helper.assertTrue(here.fits() && here.spills() == 0L && !here.here()
                            && here.coming() == entry.model().bytes() && here.room() > WINDOW,
                            "its card takes it whole with room for conversations: " + here);
                    helper.assertTrue(places.perToken() > 0L && places.window() == WINDOW && places.readTicks() > 0L,
                            "and it says what a token takes and how long it reads: " + places);
                    final LanguageModels.Answer asked = LanguageModels.load(desk.network(), "Babble", desk.open(),
                            "tests");
                    helper.assertTrue(asked.ok(), asked.said().english());
                })
                .thenWaitUntil(() -> helper.assertTrue(!LanguageModels.loaded(desk.network()).isEmpty(),
                        "the model is read"))
                .thenExecute(() -> {
                    final NeuralState.Loaded loaded = desk.state(helper).loaded(desk.pc().nodeUuid()).getFirst();
                    helper.assertValueEqual(loaded.offload(), new Offload(loaded.model().bytes(), 0L),
                            "its weights and nothing else");
                    helper.assertValueEqual(desk.model().window(), WINDOW, "the longest conversation it takes");
                    final String said = new ServerCliComputer(desk.pc(), helper.getLevel()).graphicsCards().held()
                            .toString();
                    helper.assertTrue(said.contains("Babble"), "the driver's command sees it on the card: " + said);
                    final String printed = printed(desk, "envya-smi");
                    helper.assertTrue(printed.contains("ENVYA-SMI") && printed.contains("Babble"), printed);
                })
                .thenSucceed();
    }

    private static String printed(final Desk desk, final String line) {
        return desk.open().prompt(TestAddon.PROBE, null).type(line).lines().stream().map(said -> said.text())
                .collect(Collectors.joining("\n"));
    }

    private static LanguageModelDef babble() {
        return LanguageModels.get(TestAddon.MODEL).orElseThrow();
    }

    /* The network with an Exa computer on it, a graphics card in it and an inference service to serve models with. */
    private static Desk desk(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.buildCraftingNetwork();
        world.setBlock(CABLE, ComputingModule.ETHERNET_CABLE);
        return new Desk(AiFixtures.exaComputer(world, EXA, new ItemStack(ExaGraphics.TALLAS_HX1.get())));
    }

    /** The computer the models are on. */
    private record Desk(PersonalComputerBlockEntity pc) {

        void up(final GameTestHelper helper) {
            helper.assertTrue(pc.isRunning() && pc.networkUuid() != null && pc.nodeUuid() != null
                    && NeuralMachines.at(helper.getLevel(), pc.networkUuid(), pc.nodeUuid())
                    .filter(found -> found.machine().running() && found.machine().serves()).isPresent(),
                    "the computer serves models on the network");
        }

        NeuralMachines.Found found(final GameTestHelper helper) {
            return NeuralMachines.at(helper.getLevel(), pc.networkUuid(), pc.nodeUuid()).orElseThrow();
        }

        NeuralState state(final GameTestHelper helper) {
            return NeuralState.of(helper.getLevel().getServer());
        }

        void load(final GameTestHelper helper, final ModelFile model) {
            AiFixtures.load(helper.getLevel(), pc.networkUuid(), pc.nodeUuid(), model, Offload.NONE);
        }

        IComputer open() {
            return OpenComputer.of((IOsHost) pc).orElseThrow();
        }

        INetwork network() {
            return Networks.of(open()).orElseThrow();
        }

        LoadedLanguageModel model() {
            return LanguageModels.loaded(network()).stream().filter(loaded -> loaded.model().id()
                    .equals(TestAddon.MODEL)).findFirst().orElseThrow();
        }

        ModelTalks.Talk talk(final GameTestHelper helper, final UUID id) {
            return state(helper).talks().find(pc.nodeUuid(), id).orElseThrow();
        }
    }
}
