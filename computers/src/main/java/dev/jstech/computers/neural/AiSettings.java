/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import com.mojang.serialization.Codec;
import dev.jstech.computers.ai.AiList;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.core.config.ConfigFile;
import dev.jstech.core.config.ConfigFiles;
import dev.jstech.core.config.ConfigKey;
import java.util.List;

/**
 * The AI's settings in {@code jscomputers-server.toml} (computers/docs/design/ai.md): the AI's list, apart from the 3D
 * Printer's, of what can be generated and the tokens each item costs; and whether the items an INFER fails to make
 * come out as AI Slop. There is no switch to turn the AI off.
 */
public final class AiSettings {

    /** The section of the AI's settings. */
    public static final String SECTION = "ai";
    /** What can be generated, and the tokens each item costs: {@code minecraft:diamond=3000000}. */
    public static final ConfigKey<List<String>> LIST = ConfigKey.of(SECTION + ".list", Codec.STRING.listOf(),
                    AiList.DEFAULTS)
            .comment("What an INFER can generate, as item=tokens: the tokens generating one item costs. An item that "
                    + "is not on the list is never generated; a count outside 1 to 1,000,000,000,000 is pulled in.")
            .named("The AI's list");
    /** Whether an INFER's misses come out as AI Slop. */
    public static final ConfigKey<Boolean> SLOP = ConfigKey.flag(SECTION + ".slop", true)
            .comment("Whether each item an INFER fails to make comes out as one AI Slop. Off, the failures give "
                    + "nothing.")
            .named("AI Slop");

    /* The list as last read, kept while the setting it was read from is the same. */
    private static List<String> readFrom = List.of();
    private static AiList parsed = AiList.defaults();

    private AiSettings() {
    }

    /** Adds the settings to the server's file, with their section. */
    public static ConfigFile.Builder addTo(final ConfigFile.Builder file) {
        return file.key(LIST).key(SLOP)
                .sectionNamed(SECTION, "Artificial intelligence")
                .sectionComment(SECTION, "What the AI generates and what each item costs it.");
    }

    /** The AI's list as the server has it now. */
    public static synchronized AiList list() {
        final List<String> now = ConfigFiles.forData(ComputersServerConfig.FILE).get(LIST);
        if (!now.equals(readFrom)) {
            readFrom = List.copyOf(now);
            parsed = AiList.parse(now);
        }
        return parsed;
    }

    /** Whether an INFER's misses come out as AI Slop. */
    public static boolean slop() {
        return ConfigFiles.forData(ComputersServerConfig.FILE).get(SLOP);
    }
}
