/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.weather.Forecast;
import dev.jstech.core.weather.Forecasts;
import dev.jstech.core.weather.cycle.Sky;
import dev.jstech.core.weather.cycle.WeatherCycle;
import dev.jstech.tests.JsTests;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The world's weather known ahead: a forecast covers the time asked, from now, with the sky the world has now, and
 * the weather cycle's draws are taken from the plan within the game's own ranges.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ForecastsGameTests {

    private static final String ARENA = "empty";
    private static final int DRAWS = 12;

    private ForecastsGameTests() {
    }

    @GameTest(template = ARENA)
    public static void ahead_coversTheTimeAskedFromTheSkyTheWorldHasNow(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Forecast forecast = Forecasts.ahead(level, 2 * WeatherCycle.DAY);
        final List<WeatherCycle.Span> spans = forecast.spans();
        final Sky now = Sky.of(level.isRaining(), level.isThundering());
        helper.assertTrue(forecast.at() == level.getGameTime(), "a forecast is made from now");
        helper.assertTrue(!spans.isEmpty() && spans.getFirst().from() == 0 && spans.getFirst().sky() == now,
                "the first spell starts now, with the sky the world has now");
        helper.assertTrue(spans.getLast().to() == 2 * WeatherCycle.DAY, "the spells reach as far as asked");
        for (int i = 1; i < spans.size(); i++) {
            helper.assertTrue(spans.get(i).from() == spans.get(i - 1).to(),
                    "each spell starts where the one before it ends");
        }
        final boolean cycling = level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE);
        if (cycling) {
            helper.assertFalse(forecast.held(), "with the weather cycle on, the weather is planned, not held");
        } else {
            helper.assertTrue(forecast.held() && spans.size() == 1
                            && spans.getFirst().sure() == WeatherCycle.SUREST,
                    "with the weather cycle off, the weather is held as it is, as sure as a forecast gets");
        }
        helper.assertTrue(Forecasts.ahead(level, 100 * WeatherCycle.DAY).spans().getLast().to() == Forecasts.REACH,
                "no forecast reaches further than the plan is drawn");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void draw_takesEveryDrawWithinTheGamesOwnRange(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        // The game keeps the thunder's delay private; the other three ranges stand for the four.
        for (final IntProvider provider : List.of(ServerLevel.RAIN_DELAY, ServerLevel.RAIN_DURATION,
                ServerLevel.THUNDER_DURATION)) {
            for (int i = 0; i < DRAWS; i++) {
                final int drawn = Forecasts.draw(level, provider);
                helper.assertTrue(drawn >= provider.getMinValue() && drawn <= provider.getMaxValue(),
                        "a planned draw stays in the range the game would draw from; got " + drawn + " for "
                                + provider);
            }
        }
        helper.succeed();
    }
}
