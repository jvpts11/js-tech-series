/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.core.config.ConfigFile;
import dev.jstech.tests.JsTests;
import java.util.Map;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The computers' settings file of a server from before the drives had a speed: they held nothing back then, so it
 * keeps its pace, while a new file has the drives as fast as they are.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DriveSpeedUpgradeGameTests {

    private static final String ARENA = "empty";
    private static final String SPEED = "disk_speed_scale";

    private DriveSpeedUpgradeGameTests() {
    }

    @GameTest(template = ARENA)
    public static void driveSpeed_keepsThePaceOfAFileFromBefore(final GameTestHelper helper) {
        helper.assertTrue(speed(Map.of("hdd_latency_ticks", 30), 1) >= 100.0,
                "a file with no speed for the drives does not start holding them back");
        helper.assertTrue(speed(Map.of(SPEED, 2.5), 1) == 2.5, "one that has a speed keeps it");
        helper.assertTrue(speed(Map.of(), 2) == 1.0, "a file of today's layout has the drives' own speed");
        helper.succeed();
    }

    private static double speed(final Map<String, Object> balance, final int layout) {
        return ComputersServerConfig.FILE.peek(ComputersServerConfig.DISK_SPEED_SCALE,
                Map.of(ConfigFile.VERSION_KEY, layout, ComputersServerConfig.BALANCE, balance));
    }
}
