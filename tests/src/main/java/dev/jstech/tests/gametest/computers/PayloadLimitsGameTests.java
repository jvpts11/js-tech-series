/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.AutodeckActionPayload;
import dev.jstech.computers.operation.payload.AutodeckReplyPayload;
import dev.jstech.computers.operation.payload.ClusterManagerStatePayload;
import dev.jstech.computers.operation.payload.DesktopFilesPayload;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.FaceListingPayload;
import dev.jstech.computers.operation.payload.ItemRecipesPayload;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.operation.payload.NetworkInteractorPayload;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.ThisPcPayload;
import dev.jstech.computers.os.DesktopEffects;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a player may type, name or build past what a message carries is held to it before it is sent. A word or a list
 * past its cap throws as it is written, which drops whoever was to receive it, every time they try again: a pin of a
 * long word, a machine of many drives or many programs, a database with a long name, a commit with a long message.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PayloadLimitsGameTests {

    private static final String ARENA = "empty";
    private static final IHostAddress HOST = IHostAddress.of(new BlockPos(12, -40, 900));
    /* Longer than any id, name or word a message carries. */
    private static final String LONG = "a".repeat(300);

    private PayloadLimitsGameTests() {
    }

    /** A pin or a tile of a word nobody has a program for is left out, and the desktop and its monitor still come. */
    @GameTest(template = ARENA)
    public static void desktop_withAPinTooLongStillReachesWhoeverOpensItOrSeesItsMonitor(
            final GameTestHelper helper) {
        final DesktopFilesPayload listing = new DesktopFilesPayload(List.of(), "", "", "Desk", List.of("vim"),
                List.of(), List.of(), new DesktopFilesPayload.Prefs(0, 100, false, true, false, 100,
                DesktopEffects.ALL_ON), List.of(), List.of("files", LONG), List.of("files:m", LONG + ":s"), Map.of(),
                false, Map.of(), 160.0F, List.of(new DesktopFilesPayload.WirePartition(LONG, 1, 2)));
        final DesktopFilesPayload read = sent(helper, DesktopFilesPayload.STREAM_CODEC, listing);
        helper.assertTrue(read.pinned().equals(List.of("files")), "the real pin comes alone; got " + read.pinned());
        helper.assertTrue(read.startTiles().equals(List.of("files:m")), "and the real tile; got "
                + read.startTiles());
        helper.assertTrue(read.partitions().isEmpty(), "and no block for a program that is none");
        final FaceListingPayload face = sent(helper, FaceListingPayload.STREAM_CODEC,
                new FaceListingPayload(new BlockPos(1, 2, 3), listing));
        helper.assertTrue(face.listing().pinned().size() == 1, "a monitor in sight draws the same");
        helper.succeed();
    }

    /** Eight docks of three disks and more are all listed; past what the message names, the first ones are. */
    @GameTest(template = ARENA)
    public static void drives_ofAMachineWithManyDocksAreListed(final GameTestHelper helper) {
        final DiskFilesPayload forty = sent(helper, DiskFilesPayload.STREAM_CODEC, files(40));
        helper.assertValueEqual(forty.volumes().size(), 40, "every one of forty drives is listed");
        final DiskFilesPayload most = sent(helper, DiskFilesPayload.STREAM_CODEC,
                files(DiskFilesPayload.MAX_VOLUMES + 5));
        helper.assertValueEqual(most.volumes().size(), DiskFilesPayload.MAX_VOLUMES, "the first ones, past the most");
        helper.succeed();
    }

    /** This PC opens on a machine with a hundred and fifty programs, and names every one of them. */
    @GameTest(template = ARENA)
    public static void thisPc_opensOnAMachineOfManyPrograms(final GameTestHelper helper) {
        final List<String> installed = new ArrayList<>();
        for (int i = 0; i < 150; i++) {
            installed.add("jsc:program_" + i);
        }
        final ThisPcPayload read = sent(helper, ThisPcPayload.STREAM_CODEC, new ThisPcPayload(HOST,
                ThisPcPayload.WireMachine.EMPTY, List.of(), List.of(), installed));
        helper.assertTrue(read.installedPrograms().equals(installed), "all of them are named; got "
                + read.installedPrograms().size());
        helper.succeed();
    }

    /** An item's page opens though it lies in a table of a database with a long name. */
    @GameTest(template = ARENA)
    public static void itemRecipes_carryALongTablesName(final GameTestHelper helper) {
        final ItemRecipesPayload read = sent(helper, ItemRecipesPayload.STREAM_CODEC, new ItemRecipesPayload(
                IHostAddress.NOWHERE, StorageKey.of(Items.DIAMOND), "", List.of(), List.of(),
                List.of(new ItemRecipesPayload.Where(LONG + "." + LONG, LONG, 3L, false))));
        helper.assertTrue(read.where().getFirst().qty() == 3L && LONG.startsWith(read.where().getFirst().table()),
                "the row comes with its name cut short");
        helper.succeed();
    }

    /** The Cluster Manager opens while a craft asked for by a computer with a long name waits in a queue. */
    @GameTest(template = ARENA)
    public static void clusterManager_opensWithACraftOfALongRequester(final GameTestHelper helper) {
        final ClusterManagerStatePayload.WireCraft read = sent(helper,
                ClusterManagerStatePayload.WireCraft.STREAM_CODEC, new ClusterManagerStatePayload.WireCraft(
                        Text.literal("Oak Planks"), LONG.substring(0, 63) + " (Interactor)", 2, true));
        helper.assertTrue(read.requester().length() == ClusterManagerStatePayload.MOST_REQUESTER && read.slots() == 2,
                "the requester is cut to what travels; got " + read.requester());
        final ClusterManagerStatePayload.WireLane lane = sent(helper, ClusterManagerStatePayload.WireLane.STREAM_CODEC,
                new ClusterManagerStatePayload.WireLane(LONG, 500));
        helper.assertValueEqual(lane.name().length(), ClusterManagerStatePayload.MOST_LABEL, "and a lane's name");
        helper.succeed();
    }

    /** Knot opens on a history with a commit whose message is longer than a window lets one be written. */
    @GameTest(template = ARENA)
    public static void knot_opensOnACommitWithALongMessage(final GameTestHelper helper) {
        final KnotStatePayload.Row read = sent(helper, KnotStatePayload.Row.STREAM_CODEC,
                new KnotStatePayload.Row("a4f19c2", LONG, LONG, 12L, 1, List.of(), List.of()));
        helper.assertTrue(read.column() == 1 && LONG.startsWith(read.title()) && LONG.startsWith(read.author()),
                "the commit comes with its message cut short");
        helper.succeed();
    }

    /** The Network Interactor opens on a computer that stars a word too long to be anything. */
    @GameTest(template = ARENA)
    public static void networkInteractor_opensWithAStarTooLong(final GameTestHelper helper) {
        final NetworkInteractorPayload read = sent(helper, NetworkInteractorPayload.STREAM_CODEC,
                new NetworkInteractorPayload(HOST, List.of(), List.of(), true, 0L, 0, List.of(),
                        List.of("item|minecraft:diamond", LONG), 0L, 0L, 0L));
        helper.assertTrue(read.favourites().equals(List.of("item|minecraft:diamond")),
                "the real star comes alone; got " + read.favourites());
        helper.succeed();
    }

    /** An AutodeckCAD answer with a drawing longer than a file never takes its player's connection with it. */
    @GameTest(template = ARENA)
    public static void autodeck_answersWithADrawingTooLongForAFile(final GameTestHelper helper) {
        final AutodeckReplyPayload read = sent(helper, AutodeckReplyPayload.STREAM_CODEC, new AutodeckReplyPayload(1,
                AutodeckActionPayload.ASSIST, true, Text.EMPTY, LONG, List.of("a".repeat(40_000), "small"),
                List.of(1L, 2L)));
        helper.assertTrue(read.words().size() == 2 && "small".equals(read.words().get(1)),
                "every row keeps its place beside its number");
        helper.succeed();
    }

    /** The outside of a survey from the top of the world comes whole, which is the only way the viewer draws it. */
    @GameTest(template = ARENA)
    public static void supercomputer_sendsTheOutsideOfTheTallestSurveyWhole(final GameTestHelper helper) {
        final int columns = 64;
        final int layers = helper.getLevel().getMaxBuildHeight() - helper.getLevel().getMinBuildHeight();
        final List<Integer> numbers = Collections.nCopies(columns * columns + 4 * columns * layers, 7);
        final SupercomputerAppReplyPayload read = sent(helper, SupercomputerAppReplyPayload.STREAM_CODEC,
                new SupercomputerAppReplyPayload(1, 1, 1, true, List.of("64|1"), numbers));
        helper.assertValueEqual(read.numbers().size(), numbers.size(), "not a number of it is cut");
        helper.succeed();
    }

    /* A listing of a machine of that many drives. */
    private static DiskFilesPayload files(final int drives) {
        final List<DiskFilesPayload.WireVolume> volumes = new ArrayList<>();
        for (int i = 0; i < drives; i++) {
            volumes.add(new DiskFilesPayload.WireVolume("media:" + i, Text.literal("Disk " + i)));
        }
        return new DiskFilesPayload(HOST, "", List.of(), volumes, 0L, 0L);
    }

    /* The payload written to the wire and read back, as it reaches a player. */
    private static <T> T sent(final GameTestHelper helper,
                              final StreamCodec<? super RegistryFriendlyByteBuf, T> codec, final T payload) {
        final RegistryFriendlyByteBuf wire = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        try {
            codec.encode(wire, payload);
            final T read = codec.decode(wire);
            helper.assertTrue(wire.readableBytes() == 0, "nothing is left unread");
            return read;
        } finally {
            wire.release();
        }
    }
}
