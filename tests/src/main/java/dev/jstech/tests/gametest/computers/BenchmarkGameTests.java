/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.benchmark.BenchBoard;
import dev.jstech.computers.benchmark.BenchDesk;
import dev.jstech.computers.benchmark.BenchJob;
import dev.jstech.computers.benchmark.BenchRun;
import dev.jstech.computers.benchmark.BenchScores;
import dev.jstech.computers.benchmark.StressTest;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.benchmark.BenchActPayload;
import dev.jstech.computers.operation.payload.benchmark.BenchPayloads;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The benchmarks on a real machine: a run keeps it busy and scores an overclock over its own settings, a stress test
 * goes to its end, a machine that falls in the middle says so, and only a score that is sent is on the server's list.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BenchmarkGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos PC = new BlockPos(3, 2, 3);
    private static final int AN_OVERCLOCK = 10;

    private BenchmarkGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void run_scoresAnOverclockOverItsOwnSettings(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        final BenchDesk desk = pc.benchmarks();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(up(pc), "its system is up"))
                .thenExecute(() -> {
                    pc.overclock(new Overclock(AN_OVERCLOCK, 50));
                    desk.run(helper.getLevel());
                    helper.assertTrue(desk.job().at(BenchJob.RUN), "a run is at work: " + desk.job());
                })
                .thenExecuteAfter(260, () -> helper.assertTrue(pc.loadPercent() == 100 && !desk.job().made().isEmpty(),
                        "with every core at work and the first tests made: " + pc.loadPercent() + " " + desk.job()))
                .thenWaitUntil(() -> helper.assertTrue(desk.runs().size() == 1, "it ends: " + desk.job()))
                .thenExecute(() -> {
                    final BenchRun run = desk.runs().getFirst();
                    helper.assertTrue(run.number() == 1 && run.setting().overclocked(), "its first overclock: " + run);
                    helper.assertTrue(BenchScores.over(run.scores().every(), run.own().every()) == AN_OVERCLOCK,
                            "as much over its own settings as its clock: " + run);
                    helper.assertTrue(run.scores().graphics() > 0 && run.setting().cards() == 1, "its card: " + run);
                    final CompoundTag saved = pc.saveWithoutMetadata(helper.getLevel().registryAccess());
                    desk.forget(run.id());
                    helper.assertTrue(desk.runs().isEmpty(), "forgotten when asked");
                    pc.loadWithComponents(saved, helper.getLevel().registryAccess());
                    helper.assertTrue(desk.runs().equals(List.of(run)), "and kept with the machine: "
                            + desk.runs());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void stress_goesToItsEndAndHolds(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        final BenchDesk desk = pc.benchmarks();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(up(pc), "its system is up"))
                .thenExecute(() -> {
                    desk.stress(helper.getLevel(), 31);
                    helper.assertTrue(desk.stress() == null, "only for the lengths it offers");
                    desk.stress(helper.getLevel(), BenchDesk.MINUTES.getFirst());
                    desk.run(helper.getLevel());
                    helper.assertTrue(desk.job().at(BenchJob.STRESS), "one at a time: " + desk.job());
                })
                .thenWaitUntil(() -> helper.assertTrue(desk.job().what().isEmpty(), "it ends: " + desk.job()))
                .thenExecute(() -> {
                    final StressTest test = desk.stress();
                    helper.assertTrue(test.minutesDone() == 30 && test.slips() == 0, "no core slips at its own"
                            + " settings: " + test.events());
                    helper.assertTrue(test.celsius().size() > 100 && test.celsius().getLast() > test.celsius()
                            .getFirst(), "it warmed: " + test.celsius());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void run_saysWhenTheSystemFell(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        final BenchDesk desk = pc.benchmarks();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(up(pc), "its system is up"))
                .thenExecute(() -> {
                    desk.stress(helper.getLevel(), BenchDesk.MINUTES.getFirst());
                    pc.overclock(new Overclock(100, 0));
                })
                .thenWaitUntil(() -> helper.assertTrue(desk.fell() && desk.job().what().isEmpty(),
                        "the test falls with the machine: " + desk.job()))
                .thenExecute(() -> helper.assertTrue(desk.stress().events().getLast().kind() == StressTest.Kind.FELL,
                        "and says so: " + desk.stress().events()))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void marcAndMorton_measureAndOnlyWhatIsSentIsListed(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        final BenchDesk desk = pc.benchmarks();
        // Somebody new in every run: the server's lists are kept with the world, which a second run finds as it was.
        final UUID id = UUID.randomUUID();
        final String name = "marc" + id.toString().substring(0, 8);
        final FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(id, name));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(up(pc), "its system is up"))
                .thenExecute(() -> ask(helper, pc, BenchActPayload.THREEDMARC, BenchActPayload.RUN, 0, player))
                .thenWaitUntil(() -> helper.assertTrue(desk.marcs().size() == 1, "3DMarc ends: " + desk.job()))
                .thenExecute(() -> {
                    final int score = desk.marcs().getFirst().scores().score();
                    helper.assertTrue(BenchBoard.of(player.server, BenchBoard.THREEDMARC).stream().noneMatch(one ->
                            one.player().equals(name)), "a score nobody sent is on no list");
                    final BenchStatePayload now = ask(helper, pc, BenchActPayload.THREEDMARC, BenchActPayload.SEND,
                            desk.marcs().getFirst().id(), player);
                    helper.assertTrue(BenchBoard.of(player.server, BenchBoard.THREEDMARC).stream().anyMatch(one ->
                            one.every() == score && one.player().equals(name)), "sent, it is: " + now.board());
                    helper.assertTrue(now.runs().isEmpty() && now.marcs().size() == 1, "each is told its own");
                    ask(helper, pc, BenchActPayload.MORTON, BenchActPayload.RUN, 0, player);
                })
                .thenWaitUntil(() -> helper.assertTrue(desk.index().size() == 10 && desk.job().what().isEmpty(),
                        "Morton measures a few times: " + desk.index()))
                .thenExecute(() -> {
                    final BenchStatePayload now = ask(helper, pc, BenchActPayload.MORTON, BenchActPayload.PRINT, 0,
                            player);
                    helper.assertTrue(now.facts().size() == 9 && now.index().equals(desk.index()), "its facts: " + now
                            .facts().stream().map(Text::english).toList());
                    helper.assertTrue(now.said().english().contains("No printer"), "nothing to print on: " + now.said());
                })
                .thenSucceed();
    }

    private static boolean up(final PersonalComputerBlockEntity pc) {
        return pc.isRunning() && !pc.needsPost() && !pc.booting();
    }

    private static BenchStatePayload ask(final GameTestHelper helper, final PersonalComputerBlockEntity pc,
                                         final byte program, final byte action, final int number,
                                         final FakePlayer player) {
        final BenchActPayload asked = new BenchActPayload(IHostAddress.of(pc.getBlockPos()), program, action, number);
        final Text said = BenchPayloads.act(helper.getLevel(), pc, asked, player);
        return BenchPayloads.of(helper.getLevel(), pc, asked, said);
    }
}
