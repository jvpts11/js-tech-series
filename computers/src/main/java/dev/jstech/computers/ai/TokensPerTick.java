/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

/**
 * How many tokens a machine makes each tick (computers/docs/design/ai.md):
 *
 * <pre>
 * AI power of a card  = its power x its slot cut x its chip's matrix factor
 * tokens per tick     = (processors' capacity / 10 + the cards' and neural processors' AI power) x thermal cut
 * for each model      / (its share in video memory + 10 x its share in system memory)
 * </pre>
 *
 * A neural processor declares its AI power from its TOPS, 250 tokens a tick each, and only generates: a training sums
 * the processors and the graphics and compute cards. Worked out when the hardware changes, never each tick.
 *
 * <p>Pure: no part of the game.
 */
public final class TokensPerTick {

    /** The tokens per tick each TOPS of a neural processor gives. */
    public static final long TOKENS_PER_TOPS = 250L;
    /** How much slower the part of a model in system memory works than the part in video memory. */
    public static final int MEMORY_SLOWDOWN = 10;
    /** The share of the processors' capacity that goes to AI. */
    private static final long PROCESSOR_SHARE = 10L;

    private TokensPerTick() {
    }

    /**
     * A card's AI power: its {@code power} times its slot's cut, in thousandths ({@code slotCutMilli}, a thousand on an
     * AI Server's baseboard, where no slot cuts it), times its chip's matrix factor.
     */
    public static long cardAiPower(final long power, final int slotCutMilli, final int matrixFactor) {
        if (power <= 0L || slotCutMilli <= 0 || matrixFactor <= 0) {
            return 0L;
        }
        return saturate(saturate(power, slotCutMilli) / 1_000L, matrixFactor);
    }

    /**
     * The tokens a machine generates each tick: its processors' {@code processorCapacity}, its cards'
     * {@code cardsAiPower} and its neural processors' {@code npuTops}, under its thermal cut in thousandths.
     */
    public static long infer(final long processorCapacity, final long cardsAiPower, final long npuTops,
                             final int thermalMilli) {
        final long npu = saturate(Math.max(0L, npuTops), TOKENS_PER_TOPS);
        return cut(Math.max(0L, processorCapacity) / PROCESSOR_SHARE + Math.max(0L, cardsAiPower) + npu, thermalMilli);
    }

    /** The tokens a machine trains with each tick: as {@link #infer}, without the neural processors. */
    public static long train(final long processorCapacity, final long cardsAiPower, final int thermalMilli) {
        return infer(processorCapacity, cardsAiPower, 0L, thermalMilli);
    }

    /**
     * A model's tokens out of the machine's {@code tokens}, the part of it in system memory working ten times slower:
     * {@code memoryBp} of it, in basis points, is in system memory, the rest in video memory.
     */
    public static long forModel(final long tokens, final int memoryBp) {
        final long memory = Math.max(0, Math.min(SyntheticCeiling.WHOLE_BP, memoryBp));
        final long divisor = SyntheticCeiling.WHOLE_BP - memory + MEMORY_SLOWDOWN * memory;
        return saturate(tokens, SyntheticCeiling.WHOLE_BP) / divisor;
    }

    /**
     * How hard a machine that can make {@code most} tokens a tick works to make {@code tokens}, in thousandths: harder
     * than the share they are of it, as a real card does, whose first conversation keeps it busy between its tokens and
     * whose tenth rides along with the others in one batch. All of it is all of it.
     */
    public static int busyMilli(final long tokens, final long most) {
        if (tokens <= 0L) {
            return 0;
        }
        return most <= tokens ? 1_000 : (int) Math.clamp(Math.round(Math.sqrt((double) tokens / most) * 1_000.0), 10L,
                1_000L);
    }

    private static long cut(final long tokens, final int thermalMilli) {
        return saturate(tokens, Math.max(0, Math.min(1_000, thermalMilli))) / 1_000L;
    }

    private static long saturate(final long a, final long b) {
        return Math.multiplyHigh(a, b) != 0L || a * b < 0L ? Long.MAX_VALUE : a * b;
    }
}
