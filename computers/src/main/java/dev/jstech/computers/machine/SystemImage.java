/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A system a player built, as the file its build writes ({@code out\BulkStoreOS-1.0.img}): which system the world
 * keeps it as, and what a person reads of it. Easy Disc Creator burns one onto a blank disc, which then installs the
 * system as a medium the build wrote at once would; the install files beside it carry the same image in
 * {@code sources\install.img}.
 *
 * @param system  the system the world keeps, by its id
 * @param label   its name and version as a person reads them
 * @param author  who wrote it
 * @param needs   what it needs: its memory and instruction set
 */
public record SystemImage(ResourceLocation system, String label, String author, String needs) {

    /** The extension of an image file. */
    public static final String EXTENSION = "img";
    /** The first line of every image, which tells it from any other text. */
    private static final String HEADER = "jsc system image";

    /** The image as its file holds it, one fact a line. */
    public String write() {
        return HEADER + "\nsystem=" + this.system + "\nlabel=" + this.label + "\nauthor=" + this.author
                + "\nneeds=" + this.needs + "\n";
    }

    /** The image a file holds, or null when the text is not one. */
    @Nullable
    public static SystemImage read(final String text) {
        if (text == null || !text.startsWith(HEADER)) {
            return null;
        }
        final Map<String, String> facts = new LinkedHashMap<>();
        for (final String line : text.split("\n")) {
            final int equals = line.indexOf('=');
            if (equals > 0) {
                facts.put(line.substring(0, equals).trim(), line.substring(equals + 1).trim());
            }
        }
        final ResourceLocation system = ResourceLocation.tryParse(facts.getOrDefault("system", ""));
        return system == null ? null : new SystemImage(system, facts.getOrDefault("label", ""),
                facts.getOrDefault("author", ""), facts.getOrDefault("needs", ""));
    }
}
