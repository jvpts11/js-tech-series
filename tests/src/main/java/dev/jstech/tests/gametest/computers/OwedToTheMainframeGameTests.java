/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.backup.BackupJob;
import dev.jstech.computers.backup.BackupPart;
import dev.jstech.computers.backup.BackupSchedule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.PendingCraftOperation;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a Mainframe was asked for and has not taken on yet is not forgotten when it goes out of reach: a craft whose
 * plan was still being made is planned again once its chunk is back, and a timed backup changed meanwhile reaches its
 * Automation Engine as soon as it can.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class OwedToTheMainframeGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final StorageKey PLANKS = StorageKey.of(Items.OAK_PLANKS);
    private static final String JOB = "nightly";
    private static final int EARLY = 3;
    private static final int LATE = 21;

    private OwedToTheMainframeGameTests() {
    }

    /** Saved while its plan was still being made, a craft comes back with its Mainframe and makes what was asked. */
    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void craftBeingPlanned_isPlannedAgainAfterItsMainframeIsReloaded(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        final CompoundTag[] snapshot = new CompoundTag[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.OAK_LOG, 2);
                    net.cc().loadPattern(CraftFiles.oakPlanks());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final INetworkOperation asked = net.mainframe().submitCraftRequest(PLANKS, 8, false, "test", null);
                    helper.assertTrue(asked instanceof PendingCraftOperation, "its plan is still being made");
                    snapshot[0] = net.mainframe().saveWithoutMetadata(helper.getLevel().registryAccess());
                    helper.assertTrue(snapshot[0].contains("ActiveOperations"), "it is saved with its Mainframe");
                    // Torn down as a chunk unload tears it down, then its block taken so another can stand there.
                    world.blockEntity(MAINFRAME, MainframeBlockEntity.class).setRemoved();
                    helper.assertTrue(asked.isDone(), "gone with its chunk, it starts nothing here any more");
                    world.setBlock(MAINFRAME, Blocks.AIR);
                })
                .thenExecuteAfter(SETTLE, () -> {
                    world.setBlock(MAINFRAME, ComputingModule.MAINFRAME.get());
                    world.blockEntity(MAINFRAME, MainframeBlockEntity.class)
                            .loadWithComponents(snapshot[0], helper.getLevel().registryAccess());
                })
                .thenWaitUntil(() -> helper.assertTrue(net.storage(helper.getLevel()).count(PLANKS) == 8L,
                        "the planks asked for are made; got " + net.storage(helper.getLevel()).count(PLANKS)))
                .thenSucceed();
    }

    /** A timed backup changed with no Mainframe in reach is owed to it, the last change alone, until it is told. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void timedBackup_changedWithItsMainframeAway_reachesTheEngine(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeRunningMainframe(MAINFRAME);
        final ServerLevel level = helper.getLevel();
        final MinecraftServer server = level.getServer();
        final BackupJob early = daily(EARLY);
        final BackupJob late = daily(LATE);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "the network is up"))
                .thenExecute(() -> {
                    final NetworkUuid away = NetworkUuid.random();
                    helper.assertFalse(BackupSchedule.sync(level, away, null, early), "no Engine in reach runs it");
                    BackupSchedule.sync(level, away, early, late);
                    helper.assertValueEqual(BackupSchedule.OWED.get(server).get(away),
                            List.of(new BackupSchedule.Change(JOB, BackupSchedule.trigger(late.when()))),
                            "what the Engine is owed");
                    BackupSchedule.forget(server, away);
                    helper.assertFalse(BackupSchedule.OWED.get(server).containsKey(away), "a gone network's goes");
                    BackupSchedule.sync(level, mainframe.networkUuid(), null, early);
                    BackupSchedule.OWED.update(server, all -> {
                        final Map<NetworkUuid, List<BackupSchedule.Change>> out = new HashMap<>(all);
                        out.put(mainframe.networkUuid(), List.of(
                                new BackupSchedule.Change(JOB, BackupSchedule.trigger(late.when()))));
                        return Map.copyOf(out);
                    });
                    BackupSchedule.settleOwed(server);
                    final IqlSavedObject job = mainframe.iqlCatalog().get(IqlDefinition.ObjectType.JOB,
                            BackupSchedule.engineJob(JOB));
                    helper.assertTrue(job != null && job.triggerSpec().equals(BackupSchedule.trigger(late.when())),
                            "the Engine runs it at its new hour; has " + job);
                    helper.assertFalse(BackupSchedule.OWED.get(server).containsKey(mainframe.networkUuid()),
                            "and is owed nothing more");
                })
                .thenSucceed();
    }

    private static BackupJob daily(final int hour) {
        return new BackupJob(JOB, EnumSet.of(BackupPart.ITEMS), BackupJob.Target.NOWHERE,
                new BackupJob.Schedule(BackupJob.Schedule.Kind.DAILY, hour, 0), -1L, BackupJob.RunState.NEVER);
    }
}
