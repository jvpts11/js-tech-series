/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;

/**
 * How a machine was set when it was measured: its parts, by their names, and what they ran at.
 *
 * @param processors how many of the processor it has
 * @param cards      how many cards
 * @param cooling    what cools its processors, by the kind of cooler, or empty for a machine cooled another way
 * @param mhz        what its processors are set to, and {@code ownMhz} what they were sold as
 * @param millivolts the voltage over their own
 * @param celsius    the hottest it got
 */
public record BenchSetting(Text processor, int processors, Text card, int cards, String cooling, int mhz, int ownMhz,
                           int millivolts, int celsius) {

    public static final BenchSetting NONE = new BenchSetting(Text.EMPTY, 0, Text.EMPTY, 0, "", 0, 0, 0, 0);
    public static final Codec<BenchSetting> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            TextCodecs.CODEC.optionalFieldOf("processor", Text.EMPTY).forGetter(BenchSetting::processor),
            Codec.INT.optionalFieldOf("processors", 1).forGetter(BenchSetting::processors),
            TextCodecs.CODEC.optionalFieldOf("card", Text.EMPTY).forGetter(BenchSetting::card),
            Codec.INT.optionalFieldOf("cards", 0).forGetter(BenchSetting::cards),
            Codec.STRING.optionalFieldOf("cooling", "").forGetter(BenchSetting::cooling),
            Codec.INT.optionalFieldOf("mhz", 0).forGetter(BenchSetting::mhz),
            Codec.INT.optionalFieldOf("own_mhz", 0).forGetter(BenchSetting::ownMhz),
            Codec.INT.optionalFieldOf("millivolts", 0).forGetter(BenchSetting::millivolts),
            Codec.INT.optionalFieldOf("celsius", 0).forGetter(BenchSetting::celsius)
    ).apply(instance, BenchSetting::new));

    /** Whether it ran at other settings than its processors were sold with. */
    public boolean overclocked() {
        return this.mhz != this.ownMhz || this.millivolts != 0;
    }

    /** The same, having got as hot as {@code hottest}. */
    public BenchSetting at(final int hottest) {
        return new BenchSetting(this.processor, this.processors, this.card, this.cards, this.cooling, this.mhz,
                this.ownMhz, this.millivolts, hottest);
    }
}
