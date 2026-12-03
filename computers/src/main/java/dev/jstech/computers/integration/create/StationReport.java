/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * What a Station Monitor reads of the Train Station it stands against, naming nothing of Create's: the station's name
 * and the trains that stop there, each with its cargo, its passengers, its whole schedule and where it is in it.
 *
 * @param station the station's name; empty when the monitor stands against no station bound to a track
 * @param trains  the trains that stop there, the one at the platform first, then by when they arrive
 */
public record StationReport(String station, List<Train> trains) {

    /** The most trains a report keeps. */
    public static final int MOST_TRAINS = 16;
    /** The most steps of a schedule a report keeps. */
    public static final int MOST_STEPS = 32;

    /** No station. */
    public static final StationReport EMPTY = new StationReport("", List.of());

    public static final StreamCodec<RegistryFriendlyByteBuf, StationReport> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, StationReport::station,
            Train.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_TRAINS)), StationReport::trains,
            StationReport::new);

    public StationReport {
        trains = List.copyOf(trains);
    }

    /** The train standing at the platform, or null. */
    public @Nullable Train atPlatform() {
        for (final Train train : trains) {
            if (train.atPlatform()) {
                return train;
            }
        }
        return null;
    }

    /** The next train to come that is not at the platform and has a known time to arrive, or null. */
    public @Nullable Train next() {
        Train soonest = null;
        for (final Train train : trains) {
            if (!train.atPlatform() && train.etaTicks() >= 0
                    && (soonest == null || train.etaTicks() < soonest.etaTicks())) {
                soonest = train;
            }
        }
        return soonest;
    }

    /** The train of {@code id}, or null. */
    public @Nullable Train train(final UUID id) {
        for (final Train train : trains) {
            if (train.id().equals(id)) {
                return train;
            }
        }
        return null;
    }

    /** The same report, each train marked held as {@code held} says. */
    public StationReport holding(final Set<UUID> held) {
        final List<Train> marked = new ArrayList<>();
        for (final Train train : trains) {
            marked.add(train.held() == held.contains(train.id()) ? train : train.withHeld(held.contains(train.id())));
        }
        return new StationReport(station, marked);
    }

    /** The order a report lists its trains in: the one at the platform, then the soonest, then the unknown. */
    public static final Comparator<Train> ORDER = Comparator.comparing((Train train) -> !train.atPlatform())
            .thenComparingInt(train -> train.etaTicks() < 0 ? Integer.MAX_VALUE : train.etaTicks());

    /**
     * A train that stops at the station.
     *
     * @param id          the train
     * @param name        its name
     * @param atPlatform  whether it stands at the platform now
     * @param destination where it is bound for, empty when it is going nowhere
     * @param etaTicks    how many ticks until it arrives here, 0 at the platform, -1 when unknown
     * @param carriages   how many carriages it has
     * @param items       how many items its cargo holds
     * @param fluidMb     how many millibuckets of fluid its cargo holds
     * @param cargo       its cargo written out, the most of each kind first
     * @param passengers  how many ride it
     * @param held        whether the monitor holds it at the platform
     * @param waiting     what it is waiting for, as Create says it, empty when it is not waiting
     * @param steps       its schedule, a step a card
     */
    public record Train(UUID id, String name, boolean atPlatform, String destination, int etaTicks, int carriages,
                        long items, long fluidMb, String cargo, int passengers, boolean held, String waiting,
                        List<Step> steps) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Train> STREAM_CODEC = StreamCodec.of(
                (buf, train) -> {
                    UUIDUtil.STREAM_CODEC.encode(buf, train.id);
                    buf.writeUtf(train.name);
                    buf.writeBoolean(train.atPlatform);
                    buf.writeUtf(train.destination);
                    buf.writeVarInt(train.etaTicks);
                    buf.writeVarInt(train.carriages);
                    buf.writeVarLong(train.items);
                    buf.writeVarLong(train.fluidMb);
                    buf.writeUtf(train.cargo);
                    buf.writeVarInt(train.passengers);
                    buf.writeBoolean(train.held);
                    buf.writeUtf(train.waiting);
                    Step.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_STEPS)).encode(buf, train.steps);
                },
                buf -> new Train(UUIDUtil.STREAM_CODEC.decode(buf), buf.readUtf(), buf.readBoolean(), buf.readUtf(),
                        buf.readVarInt(), buf.readVarInt(), buf.readVarLong(), buf.readVarLong(), buf.readUtf(),
                        buf.readVarInt(), buf.readBoolean(), buf.readUtf(),
                        Step.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_STEPS)).decode(buf)));

        public Train {
            steps = List.copyOf(steps);
        }

        /** The same train, held or not. */
        public Train withHeld(final boolean holding) {
            return new Train(id, name, atPlatform, destination, etaTicks, carriages, items, fluidMb, cargo,
                    passengers, holding, waiting, steps);
        }
    }

    /**
     * A card of a schedule, as Create's editor shows it.
     *
     * @param entry   the schedule's entry it belongs to, from 0
     * @param travel  whether it is a journey to a station; a wait otherwise
     * @param what    the station it goes to, or what it waits for, as Create writes it
     * @param current whether the train is at this card now
     * @param done    whether the train is past it on this round of the schedule
     */
    public record Step(int entry, boolean travel, String what, boolean current, boolean done) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Step> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Step::entry,
                ByteBufCodecs.BOOL, Step::travel,
                ByteBufCodecs.STRING_UTF8, Step::what,
                ByteBufCodecs.BOOL, Step::current,
                ByteBufCodecs.BOOL, Step::done,
                Step::new);
    }
}
