/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Space.
 */
package dev.jstech.space.hangar;

import dev.jstech.core.text.TextKey;
import dev.jstech.space.flight.TransferPlan;
import dev.jstech.space.orbit.Rocketry;
import dev.jstech.space.universe.SolarBody;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Where a rocket designed on a world can go, and the delta-v each asks for, summed from the legs of the trip as the
 * Flight Computer plans them: the climb off the world it leaves to a low orbit; for another world, the transfer to it
 * in its window; and the burn down to its ground where it has no air to brake in, as the Moon has none. From the
 * Overworld, a low orbit asks 9,400 m/s, the Moon 15,200, Mars 13,000; from the Moon, home asks 2,600.
 */
public final class DesignDestinations {

    /* The worlds a rocket can go to, in the order the screen lists them. */
    private static final List<SolarBody> WORLDS = List.of(SolarBody.OVERWORLD, SolarBody.MOON, SolarBody.MARS);

    private DesignDestinations() {
    }

    /** The destinations of a rocket that leaves {@code from}: its low orbit first, then the other worlds. */
    public static List<Reach> from(final SolarBody from) {
        final double climb = Rocketry.climbFrom(from);
        final List<Reach> reaches = new ArrayList<>();
        reaches.add(new Reach(DesignTexts.LOW_ORBIT, Optional.empty(), climb, 0));
        for (final SolarBody to : WORLDS) {
            final Optional<TransferPlan> plan = TransferPlan.of(from, to, 0);
            if (plan.isPresent()) {
                final double landing = plan.get().aerobraking() ? 0 : Rocketry.climbFrom(to);
                reaches.add(new Reach(name(to), Optional.of(to), climb + plan.get().deltaVWindow() + landing,
                        landing));
            }
        }
        return List.copyOf(reaches);
    }

    private static TextKey name(final SolarBody body) {
        return switch (body) {
            case OVERWORLD -> DesignTexts.OVERWORLD;
            case MOON -> DesignTexts.MOON;
            case MARS -> DesignTexts.MARS;
        };
    }

    /**
     * What a rocket has for a trip, counted as its flight computer counts it: a lander's descent stage is kept for its
     * landing and its ascent stage for the way back, so neither is there for the climb or the transfer.
     *
     * @param flying  the delta-v of the stages that climb and make the transfer, in metres a second
     * @param landing the delta-v of the lander's descent stage, which lands alone; none for a rocket with no lander
     *                over its stages, which lands on what it has left
     */
    public record Budget(double flying, OptionalDouble landing) {
    }

    /**
     * A destination, and what it asks.
     *
     * @param name    its name
     * @param world   the world it is, or none for the low orbit of the world left
     * @param need    the delta-v it asks for, from the ground of the world left, in metres a second
     * @param landing how much of that is the burn down to its ground
     */
    public record Reach(TextKey name, Optional<SolarBody> world, double need, double landing) {

        /**
         * How far short of it a rocket with {@code has} falls, in metres a second; nothing when it reaches. What a
         * lander's stages have to spare makes up for nothing the stages under it lack, nor the other way round.
         */
        public double shortBy(final Budget has) {
            if (has.landing().isEmpty()) {
                return Math.max(0, this.need - has.flying());
            }
            return Math.max(0, this.need - this.landing - has.flying())
                    + Math.max(0, this.landing - has.landing().getAsDouble());
        }

        /** What the stages that fly a rocket with {@code has} there have left once it is there, in metres a second. */
        public double spare(final Budget has) {
            return Math.max(0, has.flying() - (has.landing().isEmpty() ? this.need : this.need - this.landing));
        }
    }
}
