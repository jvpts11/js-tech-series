/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.ForeignCraftOperation;
import dev.jstech.computers.wan.ForeignSupplies;
import dev.jstech.computers.wan.IForeignSupply;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import dev.jstech.tests.JsTests;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static dev.jstech.tests.testkit.computers.WanFixtures.nearMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearRack;

/**
 * An order of something nothing on the network makes, nor a network it is federated with, is made on another mod's
 * network joined to it (computers/docs/AE2_AND_REFINED_STORAGE.md): IQL's CRAFT has it made there and brought into the
 * network's storage, an Operation of its own in the log. The other mod's network here is one that makes what it is
 * asked at once, standing for AE2, Refined Storage or Create's logistics behind their blocks.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ForeignCraftGameTests {

    private static final String ARENA = "wan";
    private static final StorageKey SLAB = StorageKey.of(Items.COBBLESTONE_SLAB);
    private static final long ORDERED = 6;
    /* The block that stands for the one joining the other mod's network, where it publishes it. */
    private static final BlockPos JOINER = new BlockPos(9, 2, 2);

    private ForeignCraftGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void craft_ofWhatOnlyAnotherModsNetworkMakesIsMadeThereAndBroughtIn(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearRack(helper);
        final MakesAtOnce other = new MakesAtOnce();
        final long joiner = helper.absolutePos(JOINER).asLong();
        helper.onEachTick(() -> {
            if (near.networkUuid() != null) {
                ForeignSupplies.of(helper.getLevel()).publish(joiner, near.networkUuid(), other,
                        helper.getLevel().getGameTime());
            }
        });
        final ServerCliComputer cli = new ServerCliComputer(near, helper.getLevel());
        final CliShell shell = CliCommands.newShell(60);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(near.networkUuid() != null && near.isRunning(),
                        "the Mainframe runs"))
                .thenIdle(2)
                .thenExecute(() -> {
                    final String said = shell.run("iql CRAFT " + ORDERED + " minecraft:cobblestone_slab", cli)
                            .lines().stream().map(CliLine::text).collect(Collectors.joining("\n"));
                    helper.assertTrue(said.contains("CRAFT queued"),
                            "nothing here makes it, so the other mod's network is asked to; got " + said);
                })
                .thenWaitUntil(() -> helper.assertTrue(near.networkIndex().available(SLAB) == ORDERED,
                        "what it made is brought into the network's storage"))
                .thenWaitUntil(() -> helper.assertTrue(near.recentOperations().stream().anyMatch(record ->
                        record.kind().equals(ForeignCraftOperation.KIND) && record.moved() == ORDERED
                                && record.type() == OperationRecord.TYPE_CRAFT
                                && record.status() == OperationStatus.COMPLETED.id()),
                        "and the order is in the log, completed"))
                .thenSucceed();
    }

    /* Another mod's network that makes whatever it is asked for at once. */
    private static final class MakesAtOnce implements IForeignSupply {

        @Override
        public String name() {
            return "Other mod";
        }

        @Override
        public Map<StorageKey, Long> stock() {
            return Map.of();
        }

        @Override
        public Set<StorageKey> makes() {
            return Set.of(SLAB);
        }

        @Override
        public @Nullable Delivery bring(final StorageKey key, final long amount, final boolean made,
                                        final IDataSink into) {
            return made && key.equals(SLAB) ? new Made(key, amount, into) : null;
        }
    }

    /* What it makes, put into the order's pool on the first tick. */
    private static final class Made implements IForeignSupply.Delivery {

        private final StorageKey key;
        private final long amount;
        private final IDataSink into;
        private long brought;

        private Made(final StorageKey key, final long amount, final IDataSink into) {
            this.key = key;
            this.amount = amount;
            this.into = into;
        }

        @Override
        public void tick() {
            if (brought < amount) {
                brought += into.insert(key, amount - brought, false);
            }
        }

        @Override
        public boolean done() {
            return brought >= amount;
        }

        @Override
        public long brought() {
            return brought;
        }

        @Override
        public @Nullable OperationFailure failure() {
            return null;
        }

        @Override
        public void cancel() {
        }
    }
}
