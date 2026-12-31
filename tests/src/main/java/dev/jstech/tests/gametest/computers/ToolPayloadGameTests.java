/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.benchmark.BenchBoard;
import dev.jstech.computers.benchmark.BenchJob;
import dev.jstech.computers.benchmark.BenchRun;
import dev.jstech.computers.benchmark.BenchScores;
import dev.jstech.computers.benchmark.BenchSetting;
import dev.jstech.computers.benchmark.MarcRun;
import dev.jstech.computers.benchmark.MarcScores;
import dev.jstech.computers.benchmark.StressTest;
import dev.jstech.computers.contraption.ContraptionRule;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ItemStandingPayload;
import dev.jstech.computers.operation.payload.benchmark.BenchActPayload;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload;
import dev.jstech.computers.operation.payload.contraption.ContraptionActPayload;
import dev.jstech.computers.operation.payload.contraption.ContraptionHullPayload;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload;
import dev.jstech.computers.operation.payload.wan.FederationRequestPayload;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What the desktop's tools send and are told comes out of the wire as it went in: the one request window, the
 * Contraption Manager and the benchmarks.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ToolPayloadGameTests {

    private static final String ARENA = "empty";
    private static final IHostAddress HOST = IHostAddress.of(new BlockPos(12, -40, 900));
    private static final IHostAddress MONITOR = IHostAddress.of(new BlockPos(13, -40, 900));

    private ToolPayloadGameTests() {
    }

    @GameTest(template = ARENA)
    public static void request_roundTrips(final GameTestHelper helper) {
        final StorageKey iron = StorageKey.of(Items.IRON_INGOT);
        there(helper, ItemStandingPayload.STREAM_CODEC, new ItemStandingPayload(HOST, iron, "", 6_412L, 128L, 6_412L, 64L,
                49L, "hbw", List.of(new ItemStandingPayload.Place("master.items@iql-01", "iql-01", "master.items", 4_096L,
                true), new ItemStandingPayload.Place("quarry.plan@web-01", "web-01", "quarry.plan", 128L, false))));
        there(helper, ItemStandingPayload.Ask.STREAM_CODEC, new ItemStandingPayload.Ask(HOST, MONITOR, "Old Iron", iron,
                ItemStandingPayload.Ask.LOCK, 64L));
        there(helper, FederationRequestPayload.STREAM_CODEC, new FederationRequestPayload(HOST, MONITOR, "Old Iron",
                FederationRequestPayload.SEND_STORED, Optional.of(iron), 64L, new FederationRequestPayload.How(List.of(
                "old-srv-1", "old-srv-2"), "files-01", OperationPriority.HIGH)));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void contraption_roundTrips(final GameTestHelper helper) {
        final ContraptionRule rule = new ContraptionRule(ContraptionRule.HEIGHT, ContraptionRule.Is.UNDER, -57, List.of(
                new ContraptionRule.Act("redstone/burner", 12), new ContraptionRule.Act("rotation/propeller", -48)),
                false);
        there(helper, ContraptionActPayload.STREAM_CODEC, new ContraptionActPayload(HOST, MONITOR, "ship-1",
                ContraptionActPayload.RULE, "", 2, "words", Optional.of(rule)));
        there(helper, ContraptionActPayload.STREAM_CODEC, new ContraptionActPayload(HOST, MONITOR, "ship-1",
                ContraptionActPayload.SET, "rotation/propeller", -64, "", Optional.empty()));
        final CompoundTag copycat = new CompoundTag();
        copycat.putString("Material", "minecraft:oak_planks");
        there(helper, ContraptionHullPayload.STREAM_CODEC, new ContraptionHullPayload(HOST, "ship-1", 1, List.of(
                Blocks.OAK_PLANKS.defaultBlockState(), Blocks.WHITE_WOOL.defaultBlockState()), new int[] {0, 0, 0, 0, -3,
                    4, 7, 1}, List.of(new ContraptionHullPayload.Held(1, copycat))));
        there(helper, ContraptionsPayload.STREAM_CODEC, new ContraptionsPayload(HOST, List.of(new ContraptionsPayload.Row(
                "ship-1", "North Wind", "ship", Text.literal("flying"), ContraptionsPayload.Row.GOING, true),
                new ContraptionsPayload.Row("train-7", "Train 7", "train", Text.literal("last seen"),
                        ContraptionsPayload.Row.STILL, false)), Optional.of(new ContraptionsPayload.Detail("ship-1", -57, 64,
                -2, 16, 94, 5, 1_412L, 3_456L, 2_912L, 4_096L, 612, List.of(new ContraptionsPayload.Thing("redstone/burner",
                "Burner", Text.literal("Redstone Interface"), 9, 0, 1.5F, 2F, -3F)), List.of("redstone/burner|switch"),
                List.of(rule), List.of(-57, -56, 118)))));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void benchmarks_roundTrip(final GameTestHelper helper) {
        final BenchSetting set = new BenchSetting(Text.literal("Centro Ultra c9"), 1, Text.literal("Vertex RTX 5080"), 2,
                "water", 5_700, 5_100, 50, 66);
        final BenchScores scores = new BenchScores(3_214, 24_806, 31_420, List.of(3_480, 3_120, 3_350));
        final BenchStatePayload.Machine machine = new BenchStatePayload.Machine("forge", set, 11_958L, 92, 284, 850, 90,
                true, true, false);
        there(helper, BenchActPayload.STREAM_CODEC, new BenchActPayload(HOST, BenchActPayload.NERDBENCH,
                BenchActPayload.STRESS, 30));
        there(helper, BenchStatePayload.STREAM_CODEC, new BenchStatePayload(HOST, BenchActPayload.NERDBENCH, machine,
                new BenchJob(BenchJob.STRESS, 12, 30, 40, List.of()), true, List.of(new BenchRun(7, 3, 11_900L, set, scores,
                BenchScores.NONE, 4, 9, 40)), List.of(), Optional.of(new BenchStatePayload.Stress(30, 12, 24, 15, 1, 5_640,
                -2, List.of(5_700, 5_690), List.of(60, 71), List.of(270, 284), List.of(new StressTest.Event(11_746L,
                StressTest.Kind.STARTED, 24), new StressTest.Event(11_749L, StressTest.Kind.WRONG, 16)))),
                List.of(new BenchBoard.Place("mira", 3_400, 26_140, 40_000, set)), List.of(), List.of(), List.of(),
                Text.EMPTY));
        there(helper, BenchStatePayload.STREAM_CODEC, new BenchStatePayload(HOST, BenchActPayload.MORTON, machine,
                BenchJob.NONE, false, List.of(), List.of(new MarcRun(2, 40L, set, new MarcScores(List.of(710, 473, 886, 319),
                3_120, 584, 8_416))), Optional.empty(), List.of(), List.of(347, 346), List.of(33, 33), List.of(
                Text.literal("IMB PC AT")), Text.literal("sent")));
        helper.succeed();
    }

    private static <T> void there(final GameTestHelper helper, final StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                  final T payload) {
        final String name = payload.getClass().getSimpleName();
        final RegistryFriendlyByteBuf first = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel()
                .registryAccess());
        final RegistryFriendlyByteBuf second = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel()
                .registryAccess());
        try {
            codec.encode(first, payload);
            final byte[] written = ByteBufUtil.getBytes(first);
            final T read = codec.decode(first);
            helper.assertTrue(first.readableBytes() == 0, name + " left " + first.readableBytes() + " bytes unread");
            codec.encode(second, read);
            helper.assertTrue(Arrays.equals(written, ByteBufUtil.getBytes(second)), name
                    + " does not write back to the same bytes");
        } finally {
            first.release();
            second.release();
        }
    }
}
