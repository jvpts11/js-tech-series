/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.core.config.ConfigFile;
import dev.jstech.core.config.ConfigKey;

/**
 * Ethera's settings in {@code jscomputers-server.toml} (computers/docs/design/teracoin.md, "Ethera"): how often its
 * mined blocks come, what they pay, and the block its Merge to proof of stake comes at. Its difficulty follows its
 * miners as Teracoin's does, every ten blocks and four times at most. The numbers are estimates.
 */
public final class EtheraSettings {

    /** The section of the second chain. */
    public static final String SECTION = "ethera";
    public static final ConfigKey<Integer> TARGET_SECONDS = ConfigKey.whole(SECTION + ".target_seconds", 15)
            .range(1, 3_600)
            .comment("A mined block's target time, before the Merge: the difficulty is adjusted every ten blocks to "
                    + "keep blocks coming this often.")
            .named("Target time")
            .unit("s");
    public static final ConfigKey<Double> REWARD = ConfigKey.number(SECTION + ".reward", 2.0)
            .range(0.0, 1_000_000.0)
            .comment("What a mined block pays, in ETA. Ethera does not halve.")
            .named("Reward")
            .unit("ETA");
    public static final ConfigKey<Integer> MERGE_HEIGHT = ConfigKey.whole(SECTION + ".merge_height", 20_000)
            .range(0, 100_000_000)
            .comment("The block Ethera's Merge comes at: from it on nothing is mined, and validators make the blocks, "
                    + "each staking 32 ETA. Mining stops there; 0 merges at once.")
            .named("Merge height")
            .unit("blocks");

    /** The difficulty Ethera starts at: a rig of four Transition cards finds a block about every fifteen seconds. */
    public static final long START_DIFFICULTY = 1_500_000_000L;

    private EtheraSettings() {
    }

    /** Adds the settings to the server's file, with their section. */
    public static ConfigFile.Builder addTo(final ConfigFile.Builder file) {
        return file.sectionNamed(SECTION, "Ethera")
                .sectionComment(SECTION, "The world's second chain: mined on graphics cards until its Merge, then "
                        + "staked.")
                .key(TARGET_SECONDS).key(REWARD).key(MERGE_HEIGHT);
    }

    /** Ethera's numbers as the server's settings give them now. */
    public static TeracoinRules rules() {
        final ConfigFile file = ComputersServerConfig.FILE;
        return rules(file.get(TARGET_SECONDS), Math.round(file.get(REWARD) * Trc.UNITS));
    }

    /** Ethera's numbers for blocks every {@code seconds} paying {@code reward}, with no halving and no rare item. */
    public static TeracoinRules rules(final int seconds, final long reward) {
        return new TeracoinRules(seconds * TeracoinRules.SECOND_TICKS, reward, false, 1,
                TeracoinRules.DEFAULT.floorDays(), 0.0, true, 0L, TeracoinRules.MOST_STEP, TeracoinRules.ADJUST_EVERY,
                START_DIFFICULTY);
    }

    /** The block the Merge comes at. */
    public static int mergeHeight() {
        return ComputersServerConfig.FILE.get(MERGE_HEIGHT);
    }
}
