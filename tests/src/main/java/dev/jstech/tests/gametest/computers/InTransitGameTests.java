/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.NetworkInsertOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.NetworkFixtures.storageNetwork;

/**
 * What an Operation has in its hands when a world is saved, closed or its chunk goes away
 * (computers/docs/design/operations.md): it is in no chest and on no disk, and it is never lost for it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class InTransitGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 8;
    private static final long AMOUNT = 60_000L;
    private static final StorageKey COBBLESTONE = StorageKey.of(Items.COBBLESTONE);

    private InTransitGameTests() {
    }

    /** A save taken in the middle of an INSERT says what is not stored yet, which its network is owed once read. */
    @GameTest(template = ARENA)
    public static void save_inTheMiddleOfAnInsert_keepsWhatIsStillInHand(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> insert(helper, mainframe))
                .thenExecuteAfter(2, () -> {
                    final NetworkUuid network = mainframe.networkUuid();
                    final long stored = stored(helper, network);
                    helper.assertTrue(stored < AMOUNT, "the INSERT is under way: " + stored);
                    final InTransit read = written(helper);
                    helper.assertValueEqual(read.owedTo(network).getOrDefault(COBBLESTONE, 0L), AMOUNT - stored,
                            "what a world read from this save owes the network");
                })
                .thenSucceed();
    }

    /** The Mainframe's chunk goes in the middle of one: its network gets the rest once it runs again. */
    @GameTest(template = ARENA)
    public static void unload_inTheMiddleOfAnInsert_owesTheRest(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final NetworkUuid[] network = new NetworkUuid[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    network[0] = mainframe.networkUuid();
                    insert(helper, mainframe);
                })
                .thenExecuteAfter(2, () -> {
                    mainframe.setRemoved();
                    final InTransit transit = InTransit.of(helper.getLevel().getServer());
                    final long owed = transit.owedTo(network[0]).getOrDefault(COBBLESTONE, 0L);
                    helper.assertValueEqual(stored(helper, network[0]) + owed, AMOUNT, "in storage and owed together");
                    final long back = transit.putBack(helper.getLevel(), network[0]);
                    helper.assertValueEqual(back + transit.owedTo(network[0]).getOrDefault(COBBLESTONE, 0L), owed,
                            "it goes back as far as there is room, and the rest is owed still");
                })
                .thenSucceed();
    }

    /** The world closes: everything in hand is settled before anything of it is saved. */
    @GameTest(template = ARENA)
    public static void close_inTheMiddleOfAnInsert_settlesIt(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> insert(helper, mainframe))
                .thenExecuteAfter(2, () -> {
                    final InTransit transit = new InTransit();
                    final NetworkUuid network = mainframe.networkUuid();
                    mainframe.settle(transit);
                    helper.assertValueEqual(stored(helper, network)
                            + transit.owedTo(network).getOrDefault(COBBLESTONE, 0L), AMOUNT,
                            "nothing of it is left in anybody's hands");
                    helper.assertTrue(mainframe.inHand().values().stream().allMatch(items -> items.isEmpty()),
                            "and nothing is counted twice");
                })
                .thenSucceed();
    }

    private static void insert(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        final NetworkInsertOperation operation = mainframe.submitNetworkInsert(COBBLESTONE, AMOUNT, "test");
        helper.assertTrue(operation != null, "the INSERT is accepted");
    }

    private static long stored(final GameTestHelper helper, final NetworkUuid network) {
        return NetworkStorage.of(helper.getLevel(), network).count(COBBLESTONE);
    }

    /* The world's own, written to a save and read back from it. */
    private static InTransit written(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final HolderLookup.Provider registries = server.registryAccess();
        final CompoundTag saved = InTransit.of(server).save(new CompoundTag(), registries);
        return InTransit.factory().deserializer().apply(saved, registries);
    }
}
