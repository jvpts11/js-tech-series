/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.os.MachineMemory;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Locks with a name, a time and a copy in memory; what a request does with held items; an Operation paused, resumed
 * and tried again; composed Operations; and two Operations waiting on each other, on one network.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class OperationsRoundGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final StorageKey IRON = StorageKey.of(Items.IRON_INGOT);

    private OperationsRoundGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void namedLock_runsOutByItselfAndLeavesItsRows(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 128);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IqlEngine.Outcome said = iql(helper, mainframe, "LOCK 64 iron_ingot AS 'rocket' FOR 2s");
                    helper.assertTrue(said.ok(), "the lock is taken; got " + said.message());
                    final HandLocks.HandLock lock = mainframe.networkIndex().handLocks().named("ROCKET");
                    helper.assertTrue(lock != null && lock.amount() == 64L, "by its name, in any case");
                    helper.assertTrue(lock.ownerName().length() > 0, "with whoever took it");
                    helper.assertTrue(logged(mainframe, OperationRecord.TYPE_LOCK), "and a LOCK row in the log");
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().handLocks().named("rocket") == null,
                        "it lets go by itself when its time runs out"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void unlockByName_letsGoOfThatLockAlone(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 128);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "LOCK 32 iron_ingot AS 'a'").ok(), "the first lock");
                    helper.assertTrue(iql(helper, mainframe, "LOCK 32 iron_ingot AS 'b'").ok(), "the second lock");
                    helper.assertTrue(iql(helper, mainframe, "UNLOCK 'a'").ok(), "the first let go of");
                    final HandLocks locks = mainframe.networkIndex().handLocks();
                    helper.assertTrue(locks.named("a") == null && locks.named("b") != null,
                            "only the lock named goes");
                    helper.assertTrue(logged(mainframe, OperationRecord.TYPE_UNLOCK), "an UNLOCK row in the log");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void usingLock_spendsWhatTheLockHolds(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "LOCK 64 iron_ingot AS 'r'").ok(), "everything held");
                    final IqlEngine.Outcome drop = iql(helper, mainframe, "DROP 24 iron_ingot USING LOCK 'r'");
                    helper.assertTrue(drop.ok(), "the DROP spends the lock; got " + drop.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().available(IRON) == 0L
                        && mainframe.networkIndex().grossAvailable(IRON, null) == 40L, "24 are dropped"))
                .thenExecute(() -> {
                    final HandLocks.HandLock lock = mainframe.networkIndex().handLocks().named("r");
                    helper.assertTrue(lock != null && lock.amount() == 40L,
                            "and what it spent left the lock; got " + (lock == null ? "none" : lock.amount()));
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void nowait_failsAtOnceOnHeldItems(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "LOCK 64 iron_ingot").ok(), "everything held");
                    iql(helper, mainframe, "DROP 10 iron_ingot NOWAIT");
                })
                .thenWaitUntil(() -> helper.assertTrue(settled(mainframe, OperationRecord.TYPE_DROP)
                        == OperationRecord.STATUS_FAILED, "the DROP fails at once"))
                .thenExecute(() -> helper.assertTrue(mainframe.networkIndex().grossAvailable(IRON, null) == 64L,
                        "and drops nothing"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void skipLocked_takesWhatIsFreeAndEndsPartial(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "LOCK 40 iron_ingot").ok(), "40 held");
                    iql(helper, mainframe, "DROP 64 iron_ingot SKIP LOCKED");
                })
                .thenWaitUntil(() -> helper.assertTrue(settled(mainframe, OperationRecord.TYPE_DROP)
                        == OperationRecord.STATUS_PARTIAL, "the DROP ends partial"))
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().grossAvailable(IRON, null) == 40L,
                        "having dropped the 24 that were free; "
                                + mainframe.networkIndex().grossAvailable(IRON, null) + " left"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void pause_holdsAnOperationUntilItIsResumed(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 128);
        final MainframeBlockEntity mainframe = network.mainframe();
        final UUID[] id = new UUID[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MainframeBlockEntity.Started<IqlEngine.Outcome> ran =
                            mainframe.capturingStarted(() -> iql(helper, mainframe, "DROP 128 iron_ingot"));
                    helper.assertTrue(!ran.operations().isEmpty(), "the DROP starts");
                    id[0] = ran.operations().getFirst();
                    helper.assertTrue(mainframe.pauseOperation(id[0], true), "and can be paused");
                })
                .thenExecuteAfter(20, () -> {
                    final INetworkOperation live = mainframe.findOperation(id[0]);
                    helper.assertTrue(live != null && !live.isDone() && live.paused(), "paused, it waits");
                    helper.assertTrue(live.liveRecord().hold() == OperationRecord.HOLD_PAUSED, "and shows paused");
                    helper.assertTrue(mainframe.pauseOperation(id[0], false), "it is resumed");
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().grossAvailable(IRON, null) == 0L,
                        "and goes on to the end"))
                .thenSucceed();
    }

    /** {@code @last} is the last Operation whoever asks started, in a statement of its own as in a body. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void last_namesTheOperationStartedLast(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 128);
        final MainframeBlockEntity mainframe = network.mainframe();
        final UUID[] id = new UUID[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertFalse(iql(helper, mainframe, "PAUSE OPERATION @last").ok(),
                            "with none started there is none to name");
                    id[0] = mainframe.capturingStarted(() -> iql(helper, mainframe, "DROP 128 iron_ingot"))
                            .operations().getFirst();
                    final IqlEngine.Outcome paused = iql(helper, mainframe, "PAUSE OPERATION @last");
                    helper.assertTrue(paused.ok(), "the DROP is paused; got " + paused.message());
                })
                .thenExecuteAfter(20, () -> {
                    final INetworkOperation live = mainframe.findOperation(id[0]);
                    helper.assertTrue(live != null && live.paused(), "paused, it waits");
                    helper.assertTrue(iql(helper, mainframe, "SET PRIORITY HIGH FOR OPERATION @last").ok()
                            && iql(helper, mainframe, "RESUME OPERATION @last").ok(), "and is there for the others");
                    final IqlEngine.Outcome cancelled = iql(helper, mainframe, "CANCEL @last");
                    helper.assertTrue(cancelled.ok() && live.isDone(), "CANCEL takes it too; got "
                            + cancelled.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(settled(mainframe, OperationRecord.TYPE_DROP)
                        == OperationRecord.STATUS_DISCARDED, "it is let go"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome retried = iql(helper, mainframe, "RETRY OPERATION @last");
                    helper.assertTrue(retried.ok(), "and RETRY runs it again; got " + retried.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().grossAvailable(IRON, null) == 0L,
                        "to its end"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void retry_runsAFailedOperationAgain(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "LOCK 64 iron_ingot").ok(), "everything held");
                    iql(helper, mainframe, "DROP 10 iron_ingot NOWAIT");
                })
                .thenWaitUntil(() -> helper.assertTrue(settled(mainframe, OperationRecord.TYPE_DROP)
                        == OperationRecord.STATUS_FAILED, "the DROP fails"))
                .thenExecute(() -> {
                    helper.assertTrue(iql(helper, mainframe, "UNLOCK iron_ingot").ok(), "the lock goes");
                    final IqlEngine.Outcome retried = iql(helper, mainframe, "RETRY OPERATION "
                            + failed(mainframe, OperationRecord.TYPE_DROP));
                    helper.assertTrue(retried.ok(), "the DROP runs again; got " + retried.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().grossAvailable(IRON, null) == 54L,
                        "and drops its 10 this time"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void composed_chainHoldsToItsEndThenLetsGo(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        network.seed(Items.GOLD_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IqlEngine.Outcome said = iql(helper, mainframe,
                            "LOCK 10 iron_ingot THEN LOCK 5 gold_ingot");
                    helper.assertTrue(said.ok(), "the composed Operation starts; got " + said.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(settled(mainframe, OperationRecord.TYPE_COMPOSED)
                        == OperationRecord.STATUS_COMPLETED, "it completes"))
                .thenExecute(() -> {
                    helper.assertTrue(mainframe.networkIndex().handLocks().all().isEmpty(),
                            "and lets go of everything it held at its end");
                    final OperationRecord row = record(mainframe, OperationRecord.TYPE_COMPOSED);
                    helper.assertTrue(row != null && row.subs().size() >= 2, "its steps are its SubOperations");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void composed_aFailedStepEndsItAndLetsGoOfWhatItHeld(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> iql(helper, mainframe,
                        "LOCK 10 iron_ingot THEN SEND 5 iron_ingot TO NETWORK 'Nowhere'"))
                .thenWaitUntil(() -> helper.assertTrue(settled(mainframe, OperationRecord.TYPE_COMPOSED)
                        == OperationRecord.STATUS_FAILED, "it fails at its second step"))
                .thenExecute(() -> helper.assertTrue(mainframe.networkIndex().handLocks().all().isEmpty(),
                        "and what the first step held is let go"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void deadlock_oneGivesWayAndTheOtherGoesOn(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        network.seed(Items.GOLD_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    // Each takes all of one first, then waits for all of the other, which the other holds.
                    helper.assertTrue(iql(helper, mainframe, "LOCK 64 iron_ingot THEN LOCK 64 gold_ingot").ok(),
                            "the first starts");
                    helper.assertTrue(iql(helper, mainframe, "LOCK 64 gold_ingot THEN LOCK 64 iron_ingot").ok(),
                            "the second starts");
                })
                .thenWaitUntil(() -> helper.assertTrue(count(mainframe, OperationRecord.STATUS_RESOURCE_LOCKED) == 1
                        && count(mainframe, OperationRecord.STATUS_COMPLETED) >= 1,
                        "one gives way and the other completes"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void lockInMemory_warmsACopyThatTheMainframesMemoryCounts(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 16);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IqlEngine.Outcome said = iql(helper, mainframe, "LOCK 16 iron_ingot IN MEMORY AS 'hot'");
                    helper.assertTrue(said.ok(), "the lock warms its copy; got " + said.message());
                })
                .thenWaitUntil(() -> {
                    final HandLocks locks = mainframe.networkIndex().handLocks();
                    helper.assertTrue(locks.copies().warmOf(locks.named("hot")) == 16L, "all 16 come warm");
                })
                .thenExecute(() -> {
                    int held = 0;
                    for (final RamLedger.Entry entry : mainframe.ramLedger().entries()) {
                        if (MachineMemory.LOCK_COPIES.equals(entry.name())) {
                            held += entry.mb();
                        }
                    }
                    helper.assertTrue(held == 16 * 4, "and the Mainframe's memory counts 4 MB an item; got " + held);
                    helper.assertTrue(iql(helper, mainframe, "UNLOCK 'hot'").ok(), "unlocked");
                    helper.assertFalse(mainframe.networkIndex().handLocks().copies().any(), "the copy goes too");
                })
                .thenSucceed();
    }

    /* The log names who asked for a SCRUB and for a copy warmed in memory, as it does for every other Operation. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void scrubAndWarming_areLoggedWithWhoAskedForThem(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 16);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "LOCK 16 iron_ingot IN MEMORY AS 'hot'").ok(), "held");
                    helper.assertTrue(iql(helper, mainframe, "SCRUB").ok(), "the scrub starts");
                    helper.assertFalse(mainframe.liveOperations().isEmpty(), "both are under way");
                    for (final INetworkOperation operation : mainframe.liveOperations()) {
                        helper.assertFalse(operation.askedBy().isEmpty(), operation.typeId() + " names who asked");
                    }
                    final IqlEngine.Outcome none = iql(helper, mainframe, "UNLOCK 'cold'");
                    helper.assertTrue(!none.ok() && none.message().contains("cold is not locked"),
                            "a lock there is not is told as one; said " + none.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.recentOperations().stream().anyMatch(record
                        -> record.type() == OperationRecord.TYPE_SCRUB && !record.by().isEmpty()
                        && record.status() == OperationRecord.STATUS_COMPLETED), "the scrub reads every disk through"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void locksTable_listsEachLockWithItsNameOwnerAndTime(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "LOCK 8 iron_ingot AS 'one' FOR 10m").ok(), "one");
                    helper.assertTrue(iql(helper, mainframe, "LOCK 8 iron_ingot AS 'two'").ok(), "two");
                    final IqlEngine.Outcome rows = iql(helper, mainframe, "QUERY locks WHERE name = 'one'");
                    helper.assertTrue(rows.ok() && rows.table().rows().size() == 1,
                            "one row a lock, found by its name; got " + rows.message());
                    final StringBuilder shown = new StringBuilder();
                    for (final Text cell : rows.table().rows().getFirst()) {
                        shown.append(cell.english()).append(' ');
                    }
                    helper.assertTrue(shown.toString().contains("min"), "with the time it has left; got " + shown);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void waitUntilStock_holdsTheBodyUntilTheStockComes(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "CREATE PROCEDURE restock AS"
                            + " { WAIT UNTIL STOCK iron_ingot >= 10; DROP 4 iron_ingot }").ok(), "the procedure");
                    helper.assertTrue(iql(helper, mainframe, "EXEC restock").ok(), "runs and waits");
                })
                .thenExecuteAfter(30, () -> {
                    helper.assertFalse(logged(mainframe, OperationRecord.TYPE_DROP), "nothing dropped meanwhile");
                    network.seed(Items.IRON_INGOT, 16);
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().grossAvailable(IRON, null) == 12L,
                        "the rest of the body runs once the stock is there"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void waitForOperation_goesOnOnceTheLastOneSettles(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 16);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "CREATE PROCEDURE twice AS"
                            + " { DROP 8 iron_ingot; WAIT FOR OPERATION @last; DROP 2 iron_ingot }").ok(),
                            "the procedure");
                    helper.assertTrue(iql(helper, mainframe, "EXEC twice").ok(), "runs");
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().grossAvailable(IRON, null) == 6L,
                        "both DROPs ran, the second after the first settled"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void shownName_namesTheItemAsTheIdDoes(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IqlEngine.Outcome said = iql(helper, mainframe, "LOCK 8 'iron ingot' AS 'shown'");
                    helper.assertTrue(said.ok(), "a lock by the name the game shows; got " + said.message());
                    final HandLocks.HandLock lock = mainframe.networkIndex().handLocks().named("shown");
                    helper.assertTrue(lock != null && lock.key().equals(IRON), "holds the iron the name stands for");
                    helper.assertFalse(iql(helper, mainframe, "LOCK 8 'No Such Thing'").ok(),
                            "a name nothing goes by is refused");
                })
                .thenSucceed();
    }

    private static IqlEngine.Outcome iql(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                         final String statement) {
        return NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, helper.getLevel()), statement);
    }

    private static boolean logged(final MainframeBlockEntity mainframe, final byte type) {
        return record(mainframe, type) != null;
    }

    private static OperationRecord record(final MainframeBlockEntity mainframe, final byte type) {
        for (final OperationRecord row : mainframe.recentOperations()) {
            if (row.type() == type) {
                return row;
            }
        }
        return null;
    }

    /* The status the newest settled Operation of {@code type} ended in, or -1 while none has. */
    private static byte settled(final MainframeBlockEntity mainframe, final byte type) {
        final OperationRecord row = record(mainframe, type);
        return row == null ? -1 : row.status();
    }

    private static String failed(final MainframeBlockEntity mainframe, final byte type) {
        final OperationRecord row = record(mainframe, type);
        return row == null ? "" : row.id().toString();
    }

    private static int count(final MainframeBlockEntity mainframe, final byte status) {
        int found = 0;
        for (final OperationRecord row : mainframe.recentOperations()) {
            if (row.type() == OperationRecord.TYPE_COMPOSED && row.status() == status) {
                found++;
            }
        }
        return found;
    }
}
