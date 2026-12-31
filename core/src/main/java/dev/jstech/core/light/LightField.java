/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongConsumer;
import org.jetbrains.annotations.Nullable;

/**
 * The light of every source, summed place by place: what draws the world asks a place for its light and gets it at
 * once, however many lamps light it. Kept in volumes of sixteen places a side, as the world's sections are, only where
 * light falls. A source's light is added when it is found and taken away, to the last part, when it goes, so the rest
 * is never worked out again. Beside the sum each place keeps the level the game's own light would have there from the
 * sources summed, so light the field knows nothing of can be told from theirs.
 *
 * <p>Written by one thread and read by any: a reader that catches a place between two lamps is told to read again by
 * whoever wrote it. Pure.
 */
public final class LightField {

    private final Map<Long, Volume> volumes = new ConcurrentHashMap<>();

    /** The places along a volume's side. */
    public static final int SIDE = 16;

    /* A channel's bits in a sum: more than five hundred lamps on one place before one runs into the next. */
    private static final int BITS = 21;
    private static final long CHANNEL = (1L << BITS) - 1;
    private static final int LOW = SIDE - 1;
    private static final int SHIFT = 4;
    /* A volume's three places packed into one number, along x, z and y from the highest bits down. */
    private static final int X_SHIFT = 42;
    private static final int Z_SHIFT = 20;
    private static final long XZ_MASK = 0x3FFFFF;
    private static final long Y_MASK = 0xFFFFF;

    /** The volume the volumes' own coordinates {@code sx, sy, sz} name, packed as the game packs a section's. */
    public static long volumeAt(final int sx, final int sy, final int sz) {
        return (sx & XZ_MASK) << X_SHIFT | (sz & XZ_MASK) << Z_SHIFT | sy & Y_MASK;
    }

    /** The red of a sum, in {@link LightFall#WHOLE}ths of a lamp's whole light. */
    public static int red(final long sum) {
        return (int) (sum & CHANNEL);
    }

    /** The green of a sum. */
    public static int green(final long sum) {
        return (int) (sum >>> BITS & CHANNEL);
    }

    /** The blue of a sum. */
    public static int blue(final long sum) {
        return (int) (sum >>> 2 * BITS & CHANNEL);
    }

    static long packed(final long red, final long green, final long blue) {
        return red | green << BITS | blue << 2 * BITS;
    }

    /**
     * Adds the light of {@code flood}, a source of {@code strength}.
     *
     * @param counted whether the game's own light has it too
     * @param touched told every volume whose places are lit otherwise now, or look into a place that is
     */
    public void add(final LightFlood flood, final double strength, final boolean counted,
                    final LongConsumer touched) {
        lay(flood, new Given(strength, counted, 1), touched);
    }

    /** Takes away the light of {@code flood}, added before at the same {@code strength} and as much counted. */
    public void remove(final LightFlood flood, final double strength, final boolean counted,
                       final LongConsumer touched) {
        lay(flood, new Given(strength, counted, -1), touched);
    }

    /** The volume packed as {@code at}; none where no light falls. */
    @Nullable
    public Volume volume(final long at) {
        return this.volumes.get(at);
    }

    /** The light at {@code x, y, z}, its channels packed. */
    public long sum(final int x, final int y, final int z) {
        final Volume volume = this.volumes.get(volumeAt(x >> SHIFT, y >> SHIFT, z >> SHIFT));
        return volume == null ? 0 : volume.sum(x & LOW, y & LOW, z & LOW);
    }

    /** The level the game's own light would have at {@code x, y, z} from the sources summed. */
    public float known(final int x, final int y, final int z) {
        final Volume volume = this.volumes.get(volumeAt(x >> SHIFT, y >> SHIFT, z >> SHIFT));
        return volume == null ? 0 : volume.known(x & LOW, y & LOW, z & LOW);
    }

    /** Tells {@code each} every volume light falls in. */
    public void each(final LongConsumer each) {
        this.volumes.keySet().forEach(each::accept);
    }

    /** Whether no light falls anywhere. */
    public boolean dark() {
        return this.volumes.isEmpty();
    }

    /** Lets all of it go. */
    public void clear() {
        this.volumes.clear();
    }

    private void lay(final LightFlood flood, final Given given, final LongConsumer touched) {
        final int reach = flood.reach();
        for (int sx = flood.x() - reach >> SHIFT; sx <= flood.x() + reach >> SHIFT; sx++) {
            for (int sy = flood.y() - reach >> SHIFT; sy <= flood.y() + reach >> SHIFT; sy++) {
                for (int sz = flood.z() - reach >> SHIFT; sz <= flood.z() + reach >> SHIFT; sz++) {
                    layIn(flood, given, sx, sy, sz, touched);
                }
            }
        }
    }

    /* Lays the part of a source's light that falls in one volume, and tells of it and those that look into it. */
    private void layIn(final LightFlood flood, final Given given, final int sx, final int sy, final int sz,
                       final LongConsumer touched) {
        final int reach = flood.reach();
        final long key = volumeAt(sx, sy, sz);
        Volume volume = this.volumes.get(key);
        final int[] least = {SIDE, SIDE, SIDE};
        final int[] most = {-1, -1, -1};
        for (int x = Math.max(sx << SHIFT, flood.x() - reach); x <= Math.min((sx << SHIFT) + LOW, flood.x() + reach);
             x++) {
            for (int y = Math.max(sy << SHIFT, flood.y() - reach); y <= Math.min((sy << SHIFT) + LOW,
                    flood.y() + reach); y++) {
                for (int z = Math.max(sz << SHIFT, flood.z() - reach); z <= Math.min((sz << SHIFT) + LOW,
                        flood.z() + reach); z++) {
                    final int at = flood.at(x - flood.x(), y - flood.y(), z - flood.z());
                    final int share = flood.shareAt(at);
                    final int level = flood.levelAt(at);
                    if (share == 0 && level == 0) {
                        continue;
                    }
                    if (volume == null) {
                        volume = new Volume();
                        this.volumes.put(key, volume);
                    }
                    volume.change(Volume.place(x & LOW, y & LOW, z & LOW), given.at(flood.colourAt(at), share),
                            given.level(level));
                    widen(least, most, x & LOW, y & LOW, z & LOW);
                }
            }
        }
        if (most[0] < 0) {
            return;
        }
        if (volume.dark()) {
            this.volumes.remove(key);
        }
        for (int dx = least[0] == 0 ? -1 : 0; dx <= (most[0] == LOW ? 1 : 0); dx++) {
            for (int dy = least[1] == 0 ? -1 : 0; dy <= (most[1] == LOW ? 1 : 0); dy++) {
                for (int dz = least[2] == 0 ? -1 : 0; dz <= (most[2] == LOW ? 1 : 0); dz++) {
                    touched.accept(volumeAt(sx + dx, sy + dy, sz + dz));
                }
            }
        }
    }

    private static void widen(final int[] least, final int[] most, final int x, final int y, final int z) {
        least[0] = Math.min(least[0], x);
        least[1] = Math.min(least[1], y);
        least[2] = Math.min(least[2], z);
        most[0] = Math.max(most[0], x);
        most[1] = Math.max(most[1], y);
        most[2] = Math.max(most[2], z);
    }

    /** The light of sixteen places a side. */
    public static final class Volume {

        private final long[] sums = new long[SIDE * SIDE * SIDE];
        /* The sum of two to the power of each source's level: its highest bit is the brightest one's level. */
        private final int[] levels = new int[SIDE * SIDE * SIDE];
        private int lit;

        private Volume() {
        }

        /** The light at a place of it, each of its coordinates from 0 to 15. */
        public long sum(final int x, final int y, final int z) {
            return this.sums[place(x, y, z)];
        }

        /** The level the game's own light would have there from the sources summed. */
        public float known(final int x, final int y, final int z) {
            final int levels = this.levels[place(x, y, z)];
            return levels == 0 ? 0 : Math.min(LightMath.BRIGHTEST, Integer.SIZE - 1
                    - Integer.numberOfLeadingZeros(levels));
        }

        private boolean dark() {
            return this.lit == 0;
        }

        private void change(final int at, final long light, final int level) {
            final boolean was = this.sums[at] != 0 || this.levels[at] != 0;
            this.sums[at] += light;
            this.levels[at] += level;
            final boolean is = this.sums[at] != 0 || this.levels[at] != 0;
            this.lit += (is ? 1 : 0) - (was ? 1 : 0);
        }

        private static int place(final int x, final int y, final int z) {
            return (x << SHIFT | y) << SHIFT | z;
        }
    }

    /*
     * What a source gives, added or taken away: what each share of its light is in the colour last asked, worked out
     * once a share, and what each level counts.
     */
    private static final class Given {

        private final double strength;
        private final boolean counted;
        private final int sign;
        private final long[] shares = new long[LightFlood.SHARES];
        private int colour = -1;

        private static final long NOT_YET = Long.MIN_VALUE;

        private Given(final double strength, final boolean counted, final int sign) {
            this.strength = strength;
            this.counted = counted;
            this.sign = sign;
        }

        private long at(final int colour, final int share) {
            if (colour != this.colour) {
                this.colour = colour;
                Arrays.fill(this.shares, NOT_YET);
            }
            if (this.shares[share] == NOT_YET) {
                this.shares[share] = this.sign * LightFall.given(colour, this.strength, LightFlood.shareOf(share));
            }
            return this.shares[share];
        }

        private int level(final int level) {
            return this.counted && level > 0 ? this.sign * (1 << level) : 0;
        }
    }
}
