/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.power;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a UPS's window shows besides how it stands (computers/docs/design/power.md): what comes in from the line, what
 * its loads draw and what goes into its battery, in watts over its last second, the computers it carries, and how its
 * last test went.
 *
 * @param inWatts       what the line brought
 * @param loadWatts     what its loads draw
 * @param chargingWatts what its battery took in
 * @param test          how its battery's test stands
 * @param loads         the computers standing against it
 */
public record UpsPanel(int inWatts, int loadWatts, int chargingWatts, UpsSelfTest.State test, List<Load> loads) {

    /** What a window shows before the server has told it anything. */
    public static final UpsPanel NONE = new UpsPanel(0, 0, 0, UpsSelfTest.State.NEVER, List.of());
    /** The most computers that stand against one block. */
    public static final int MOST_LOADS = 6;
    public static final StreamCodec<RegistryFriendlyByteBuf, UpsPanel> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, UpsPanel::inWatts,
            ByteBufCodecs.VAR_INT, UpsPanel::loadWatts,
            ByteBufCodecs.VAR_INT, UpsPanel::chargingWatts,
            ByteBufCodecs.VAR_INT.map(UpsSelfTest.State::byId, UpsSelfTest.State::id), UpsPanel::test,
            Load.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_LOADS)), UpsPanel::loads,
            UpsPanel::new);

    public UpsPanel {
        loads = List.copyOf(loads);
    }

    /**
     * One computer it carries.
     *
     * @param name    the name it goes by
     * @param watts   what it draws, nothing while it is off
     * @param running whether it is on
     */
    public record Load(String name, int watts, boolean running) {

        static final StreamCodec<RegistryFriendlyByteBuf, Load> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Load::name,
                ByteBufCodecs.VAR_INT, Load::watts,
                ByteBufCodecs.BOOL, Load::running,
                Load::new);
    }
}
