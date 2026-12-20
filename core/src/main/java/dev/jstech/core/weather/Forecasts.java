/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.weather;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.JsCore;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.DimensionState;
import dev.jstech.core.weather.cycle.Sky;
import dev.jstech.core.weather.cycle.WeatherCycle;
import dev.jstech.core.weather.cycle.WeatherDraw;
import dev.jstech.core.weather.cycle.WeatherPlan;
import dev.jstech.core.weather.cycle.WeatherTimers;
import dev.jstech.core.world.event.WorldEvent;
import dev.jstech.core.world.event.WorldEvents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.ApiStatus;

/**
 * The world's weather known ahead. The Core draws the game's weather before the game needs it (the same draws, from
 * the same ranges, the game would make) and keeps them per dimension, so the rain, the thunder and the clear spells
 * of the next ten days are known: a forecast reads them, and the game then takes them as their time comes.
 *
 * <p>A forecast is honest about how sure it is. Once a day every draw the weather will not take within that day is
 * drawn again with a chance, so the next day never changes while a storm five days off may still move; the "sure" of
 * a spell is the chance its draws last until it starts. A command that sets the weather is the new start the
 * forecast runs from, and with the weather cycle turned off the weather is held.
 *
 * <pre>{@code
 * Forecast next = Forecasts.ahead(level, 5 * WeatherCycle.DAY);
 * for (WeatherCycle.Span span : next.spans()) { ... span.sky(), span.sure() ... }
 * }</pre>
 */
@ApiStatus.Experimental
public final class Forecasts {

    /** How far the weather is drawn ahead, and the furthest a forecast reaches: ten days. */
    public static final int REACH = 10 * WeatherCycle.DAY;
    /** The chance, each day, that a draw further off than a day is drawn again; an estimate to calibrate. */
    public static final double REDRAW = 0.12;
    private static final int EVERY = 20;
    private static final Codec<WeatherDraw> DRAW_CODEC = Codec.STRING.comapFlatMap(Forecasts::drawNamed,
            WeatherDraw::name);
    private static final Codec<WeatherPlan> PLAN_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(DRAW_CODEC, Codec.INT.listOf()).fieldOf("draws").forGetter(WeatherPlan::draws),
            Codec.LONG.fieldOf("rerolled_on").forGetter(WeatherPlan::rerolledOn)
    ).apply(instance, WeatherPlan::new));
    private static final DimensionState<WeatherPlan> PLAN = CoreState.builder(
            ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "weather_plan"), PLAN_CODEC, WeatherPlan.EMPTY)
            .dimension();

    private Forecasts() {
    }

    /** Registers the dimensions' plans and the daily redraw, once, from the Core's constructor. */
    public static void listen() {
        CoreStates.register(PLAN);
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level && level.getGameTime() % EVERY == 0) {
                redrawDaily(level);
            }
        });
    }

    /**
     * The weather of {@code level} for the next {@code ticks} (at most {@link #REACH}): its spells, how sure each
     * is, and the world events planned to start within that time, the series' weathers among them.
     */
    public static Forecast ahead(final ServerLevel level, final int ticks) {
        final int reach = Math.max(0, Math.min(ticks, REACH));
        final long now = level.getGameTime();
        final List<WorldEvent> events = new ArrayList<>();
        for (final WorldEvent event : WorldEvents.planned(level)) {
            if (event.startsAt() <= now + reach && event.endsAt() > now) {
                events.add(event);
            }
        }
        final WeatherTimers timers = timers(level);
        if (timers == null || !cycling(level)) {
            final Sky sky = Sky.of(level.isRaining(), level.isThundering());
            return new Forecast(now, List.of(new WeatherCycle.Span(0, reach, sky, WeatherCycle.SUREST)),
                    List.copyOf(events), true);
        }
        final WeatherPlan plan = planOf(level);
        return new Forecast(now, WeatherCycle.outlook(WeatherCycle.run(timers, plan, reach), REDRAW),
                List.copyOf(events), false);
    }

    /**
     * For the game's weather cycle: the value it takes for {@code provider} now, the first of the plan's draws for
     * it, the plan topped up again behind it.
     */
    @ApiStatus.Internal
    public static int draw(final ServerLevel level, final IntProvider provider) {
        final WeatherDraw draw = drawOf(provider);
        final RandomSource random = level.getRandom();
        final WeatherPlan.Taken taken = PLAN.get(level).take(draw, random::nextInt);
        PLAN.set(level, taken.rest());
        return taken.value();
    }

    /* Which of the game's four draws {@code provider} is: three are named by the game, the fourth is the rest. */
    private static WeatherDraw drawOf(final IntProvider provider) {
        if (provider == ServerLevel.RAIN_DELAY) {
            return WeatherDraw.RAIN_DELAY;
        }
        if (provider == ServerLevel.RAIN_DURATION) {
            return WeatherDraw.RAIN_LENGTH;
        }
        return provider == ServerLevel.THUNDER_DURATION ? WeatherDraw.THUNDER_LENGTH : WeatherDraw.THUNDER_DELAY;
    }

    /* The plan of {@code level}, every draw topped up, kept when topping up changed it. */
    private static WeatherPlan planOf(final ServerLevel level) {
        final WeatherPlan kept = PLAN.get(level);
        final RandomSource random = level.getRandom();
        final WeatherPlan full = kept.filled(random::nextInt);
        if (!full.equals(kept)) {
            PLAN.set(level, full);
        }
        return full;
    }

    /* Once a game day, the draws further off than a day drawn again, each with the chance REDRAW. */
    private static void redrawDaily(final ServerLevel level) {
        final long day = Math.floorDiv(level.getGameTime(), WeatherCycle.DAY);
        final WeatherTimers timers = timers(level);
        if (timers == null || !cycling(level) || PLAN.get(level).rerolledOn() >= day) {
            return;
        }
        final RandomSource random = level.getRandom();
        PLAN.set(level, WeatherCycle.rerolled(timers, planOf(level), REDRAW, random::nextDouble, random::nextInt)
                .rerolledOn(day));
    }

    /* Whether the weather of {@code level} moves on by itself: a sky, and the weather cycle on. */
    private static boolean cycling(final ServerLevel level) {
        return level.dimensionType().hasSkyLight() && level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE);
    }

    /* The game's own timers of {@code level}, or null where its data keeps none. */
    private static WeatherTimers timers(final ServerLevel level) {
        if (!(level.getLevelData() instanceof ServerLevelData data)) {
            return null;
        }
        return new WeatherTimers(data.getClearWeatherTime(), data.getThunderTime(), data.getRainTime(),
                data.isThundering(), data.isRaining());
    }

    /* The draw named {@code name}, as the plan was saved. */
    private static DataResult<WeatherDraw> drawNamed(final String name) {
        for (final WeatherDraw draw : WeatherDraw.values()) {
            if (draw.name().equals(name)) {
                return DataResult.success(draw);
            }
        }
        return DataResult.error(() -> name);
    }
}
