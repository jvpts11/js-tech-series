/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.benchmark;

import dev.jstech.computers.benchmark.BenchBoard;
import dev.jstech.computers.benchmark.BenchJob;
import dev.jstech.computers.benchmark.BenchRun;
import dev.jstech.computers.benchmark.BenchSetting;
import dev.jstech.computers.benchmark.MarcRun;
import dev.jstech.computers.benchmark.StressTest;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what a machine measured of itself, what is at work on it now, and who sent their scores to the
 * server's list.
 *
 * @param program the benchmark it is for, one of {@link BenchActPayload}'s
 * @param runs    Nerdbench's runs, and {@code marcs} 3DMarc's, the last first; only those of the one asked for
 * @param index   Morton's last runs, in tenths, each at the clock of the same place in {@code indexMhz}
 * @param facts   what Morton SysInfo says the machine is, in the order it lists them
 * @param said    what came of what was asked, or empty
 */
public record BenchStatePayload(IHostAddress host, byte program, Machine machine, BenchJob job, boolean fell,
                                List<BenchRun> runs, List<MarcRun> marcs, Optional<Stress> stress,
                                List<BenchBoard.Place> board, List<Integer> index, List<Integer> indexMhz,
                                List<Text> facts, Text said) implements CustomPacketPayload {

    private static final int NAME = 64;

    public static final CustomPacketPayload.Type<BenchStatePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "bench_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BenchStatePayload> STREAM_CODEC =
            StreamCodec.of(BenchStatePayload::write, BenchStatePayload::read);

    private static final StreamCodec<ByteBuf, List<Integer>> NUMBERS =
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list());

    /**
     * The machine as it stands.
     *
     * @param now    the world's time of day, for how long ago a run was
     * @param supply the watts its supply gives, and {@code watts} what it draws
     * @param limit  the heat it slows itself at, in degrees
     * @param tunes  whether its firmware sets its clock, and {@code open} whether its processors' clock is open to it
     */
    public record Machine(String name, BenchSetting setting, long now, int clockPercent, int watts, int supply,
                          int limit, boolean draws, boolean tunes, boolean open) {

        private void write(final RegistryFriendlyByteBuf buf) {
            buf.writeUtf(this.name, NAME);
            SETTING.encode(buf, this.setting);
            buf.writeVarLong(this.now);
            buf.writeVarInt(this.clockPercent);
            buf.writeVarInt(this.watts);
            buf.writeVarInt(this.supply);
            buf.writeVarInt(this.limit);
            buf.writeBoolean(this.draws);
            buf.writeBoolean(this.tunes);
            buf.writeBoolean(this.open);
        }

        private static Machine read(final RegistryFriendlyByteBuf buf) {
            return new Machine(buf.readUtf(NAME), SETTING.decode(buf), buf.readVarLong(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean(),
                    buf.readBoolean());
        }
    }

    /**
     * A stress test, going on or over.
     *
     * @param slipped the core that got a sum wrong, from 0, or -1
     * @param lowest  the slowest it ran, in megahertz
     * @param least   the least room it had to the fastest clock its processor holds, in hundredths
     */
    public record Stress(int minutes, int done, int cores, int slipped, int slips, int lowest, int least,
                         List<Integer> mhz, List<Integer> celsius, List<Integer> watts,
                         List<StressTest.Event> events) {

        /** What {@code test} is now. */
        public static Stress of(final StressTest test) {
            return new Stress(test.minutes(), test.minutesDone(), test.cores(), test.slipped(), test.slips(),
                    test.lowest(), test.least(), test.mhz(), test.celsius(), test.watts(), test.events());
        }

        private void write(final RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(this.minutes);
            buf.writeVarInt(this.done);
            buf.writeVarInt(this.cores);
            buf.writeInt(this.slipped);
            buf.writeVarInt(this.slips);
            buf.writeVarInt(this.lowest);
            buf.writeInt(this.least);
            NUMBERS.encode(buf, this.mhz);
            NUMBERS.encode(buf, this.celsius);
            NUMBERS.encode(buf, this.watts);
            buf.writeVarInt(this.events.size());
            for (final StressTest.Event event : this.events) {
                buf.writeVarLong(event.at());
                buf.writeUtf(event.kind().serializedName(), NAME);
                buf.writeVarInt(event.number());
            }
        }

        private static Stress read(final RegistryFriendlyByteBuf buf) {
            return new Stress(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readInt(), NUMBERS.decode(buf), NUMBERS.decode(buf), NUMBERS.decode(buf),
                    buf.readList(from -> new StressTest.Event(from.readVarLong(), StressTest.Kind.named(from.readUtf(
                            NAME)), from.readVarInt())));
        }

        public Stress {
            mhz = List.copyOf(mhz);
            celsius = List.copyOf(celsius);
            watts = List.copyOf(watts);
            events = List.copyOf(events);
        }
    }

    public BenchStatePayload {
        runs = List.copyOf(runs);
        marcs = List.copyOf(marcs);
        board = List.copyOf(board);
        index = List.copyOf(index);
        indexMhz = List.copyOf(indexMhz);
        facts = List.copyOf(facts);
    }

    private static final StreamCodec<RegistryFriendlyByteBuf, BenchSetting> SETTING =
            ByteBufCodecs.fromCodecWithRegistries(BenchSetting.CODEC);
    private static final StreamCodec<RegistryFriendlyByteBuf, List<BenchRun>> RUNS =
            ByteBufCodecs.fromCodecWithRegistries(BenchRun.CODEC).apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<MarcRun>> MARCS =
            ByteBufCodecs.fromCodecWithRegistries(MarcRun.CODEC).apply(ByteBufCodecs.list());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<BenchBoard.Place>> BOARD =
            ByteBufCodecs.fromCodecWithRegistries(BenchBoard.Place.CODEC).apply(ByteBufCodecs.list());

    private static void write(final RegistryFriendlyByteBuf buf, final BenchStatePayload payload) {
        IHostAddress.write(buf, payload.host);
        buf.writeByte(payload.program);
        payload.machine.write(buf);
        buf.writeUtf(payload.job.what(), NAME);
        buf.writeVarInt(payload.job.step());
        buf.writeVarInt(payload.job.steps());
        buf.writeVarInt(payload.job.percent());
        NUMBERS.encode(buf, payload.job.made());
        buf.writeBoolean(payload.fell);
        RUNS.encode(buf, payload.runs);
        MARCS.encode(buf, payload.marcs);
        buf.writeBoolean(payload.stress.isPresent());
        payload.stress.ifPresent(stress -> stress.write(buf));
        BOARD.encode(buf, payload.board);
        NUMBERS.encode(buf, payload.index);
        NUMBERS.encode(buf, payload.indexMhz);
        buf.writeVarInt(payload.facts.size());
        payload.facts.forEach(fact -> TextCodecs.STREAM_CODEC.encode(buf, fact));
        TextCodecs.STREAM_CODEC.encode(buf, payload.said);
    }

    private static BenchStatePayload read(final RegistryFriendlyByteBuf buf) {
        return new BenchStatePayload(IHostAddress.read(buf), buf.readByte(), Machine.read(buf), new BenchJob(
                buf.readUtf(NAME), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), NUMBERS.decode(buf)),
                buf.readBoolean(), RUNS.decode(buf), MARCS.decode(buf), buf.readBoolean() ? Optional.of(Stress.read(
                        buf)) : Optional.empty(), BOARD.decode(buf), NUMBERS.decode(buf), NUMBERS.decode(buf),
                buf.readList(TextCodecs.STREAM_CODEC::decode), TextCodecs.STREAM_CODEC.decode(buf));
    }

    @Override
    public CustomPacketPayload.Type<BenchStatePayload> type() {
        return TYPE;
    }
}
