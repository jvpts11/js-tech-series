/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * The architectures a model is built on, by their real dates, and how each plays (computers/docs/design/ai.md): the
 * era its framework brings it in, whether it generates items, forecasts or both, its factor on items per tick, the
 * highest accuracy it reaches on an item, the largest context window it can be given, what each token of that window
 * costs in video memory, and how many parameters it spends on each item it learns.
 *
 * <p>The window is the only gate on what an architecture can make: an item whose tokens do not fit in it cannot be
 * generated, so each era's architectures reach that era's items and no further. The forecasting ones look days ahead
 * instead.
 *
 * <p>A set another mod adds to while the game loads, under names of its own ({@code mymod:perceiver}); this mod's own
 * are the constants here. Pure: no part of the game.
 */
@ApiStatus.Experimental
public final class Architecture implements IStableName {

    private final String name;
    private final Era era;
    private final Role role;
    private final int factorMilli;
    private final int ceilingBp;
    private final long largestWindow;
    private final long windowDivisor;
    private final long paramsPerItem;
    private final int forecastDays;

    /** A GAN's accuracy swings this many basis points either way from batch to batch. */
    public static final int GAN_SWING_BP = 1_500;
    /*
     * The most a token of a context window costs, in bytes, however many parameters the model has: 4 MB. A real model's
     * keys and values follow its width and its layers, not its parameters, and the largest share them between heads.
     */
    private static final long MOST_PER_TOKEN = 4L << 20;

    /* Every one, by the name it is saved under, in the order declared; before the constants, which join it. */
    private static final Map<String, Architecture> BY_NAME = new LinkedHashMap<>();

    public static final Architecture MLP = declare(new Architecture("mlp", HardwareEra.VINTAGE, Role.GENERATES,
            1_000, 8_000, 4_096L, 0L, 2_000L, 0));
    public static final Architecture RNN = declare(new Architecture("rnn", HardwareEra.VINTAGE, Role.FORECASTS,
            0, 0, 0L, 0L, 1L, 7));
    public static final Architecture CNN = declare(new Architecture("cnn", HardwareEra.VINTAGE, Role.GENERATES,
            1_200, 9_000, 16_384L, 1_048_576L, 50_000L, 0));
    public static final Architecture LSTM = declare(new Architecture("lstm", HardwareEra.VINTAGE, Role.FORECASTS,
            0, 0, 0L, 0L, 1L, 30));
    public static final Architecture DBN = declare(new Architecture("dbn", HardwareEra.TRANSITION, Role.GENERATES,
            1_000, 9_200, 262_144L, 1_048_576L, 500_000L, 0));
    public static final Architecture VAE = declare(new Architecture("vae", HardwareEra.STANDARD, Role.GENERATES,
            1_500, 9_000, 1_048_576L, 131_072L, 5_000_000L, 0));
    public static final Architecture GAN = declare(new Architecture("gan", HardwareEra.STANDARD, Role.GENERATES,
            3_000, 9_500, 2_097_152L, 131_072L, 5_000_000L, 0));
    public static final Architecture TRANSFORMER = declare(new Architecture("transformer", HardwareEra.ADVANCED,
            Role.BOTH, 1_000, 9_900, 33_554_432L, 16_384L, 100_000_000L, 30));
    public static final Architecture MOE = declare(new Architecture("moe", HardwareEra.ADVANCED, Role.GENERATES,
            2_000, 9_700, 8_388_608L, 131_072L, 20_000_000L, 0));
    public static final Architecture DIFFUSION = declare(new Architecture("diffusion", HardwareEra.ADVANCED,
            Role.GENERATES, 250, 9_950, 67_108_864L, 16_384L, 200_000_000L, 0));
    public static final Architecture SSM = declare(new Architecture("ssm", HardwareEra.ADVANCED, Role.BOTH,
            1_500, 9_700, 16_777_216L, 1_048_576L, 50_000_000L, 30));

    /**
     * @param name          the name it is saved under and typed by: {@code transformer}, {@code mymod:perceiver}
     * @param factorMilli  its factor on items per tick, in thousandths
     * @param ceilingBp     the highest accuracy it reaches on an item, in basis points
     * @param largestWindow the largest context window it can be given, in tokens
     * @param windowDivisor the parameters a byte of video memory per window token stands for (0: the window is free)
     * @param paramsPerItem the parameters it spends on each item it learns, its capacity's unit
     * @param forecastDays  how far ahead it forecasts, in days, or 0 for one that does not
     */
    public Architecture(final String name, final Era era, final Role role, final int factorMilli,
                        final int ceilingBp, final long largestWindow, final long windowDivisor,
                        final long paramsPerItem, final int forecastDays) {
        this.name = name;
        this.era = era;
        this.role = role;
        this.factorMilli = factorMilli;
        this.ceilingBp = ceilingBp;
        this.largestWindow = largestWindow;
        this.windowDivisor = windowDivisor;
        this.paramsPerItem = paramsPerItem;
        this.forecastDays = forecastDays;
    }

    /** The architecture saved under {@code name}, or null for any other text. */
    @Nullable
    public static Architecture named(@Nullable final String name) {
        return name == null ? null : BY_NAME.get(name);
    }

    /** Every architecture, this mod's own first, by date. */
    public static List<Architecture> all() {
        return List.copyOf(BY_NAME.values());
    }

    /**
     * Declares one, while the game loads.
     *
     * @throws IllegalStateException when one of the same name is declared already
     */
    public static Architecture declare(final Architecture architecture) {
        if (BY_NAME.putIfAbsent(architecture.name, architecture) != null) {
            throw new IllegalStateException("the architecture " + architecture.name + " is declared twice");
        }
        return architecture;
    }

    @Override
    public String serializedName() {
        return name;
    }

    public Era era() {
        return era;
    }

    public Role role() {
        return role;
    }

    public boolean generates() {
        return role != Role.FORECASTS;
    }

    public boolean forecasts() {
        return role != Role.GENERATES;
    }

    public int factorMilli() {
        return factorMilli;
    }

    public int ceilingBp() {
        return ceilingBp;
    }

    public long largestWindow() {
        return largestWindow;
    }

    public long paramsPerItem() {
        return paramsPerItem;
    }

    public int forecastDays() {
        return forecastDays;
    }

    /** Whether its accuracy swings from batch to batch, as a GAN's does. */
    public boolean unstable() {
        return this == GAN;
    }

    /**
     * What a context window of {@code window} tokens costs in video memory on a model of {@code parameters}, in
     * bytes: the real KV cache, nothing on the smallest architectures, very much on a Transformer, which grows with
     * the model's size up to 4 MB a token, and little on an SSM.
     */
    public long windowBytes(final long window, final long parameters) {
        if (windowDivisor <= 0L || window <= 0L || parameters <= 0L) {
            return 0L;
        }
        final long perToken = Math.max(1L, Math.min(MOST_PER_TOKEN, parameters / windowDivisor));
        final long bytes = window * perToken;
        return Math.multiplyHigh(window, perToken) != 0L || bytes < 0L ? Long.MAX_VALUE : bytes;
    }

    /** Whether {@code era} has this architecture's framework yet. */
    public boolean availableIn(final Era era) {
        return era.isAtLeast(this.era);
    }

    /** What an architecture is for. */
    public enum Role {
        GENERATES,
        FORECASTS,
        BOTH
    }
}
