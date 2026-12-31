/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * A .nix file read: its settings in the order they are written, or the first thing in it that could not be read.
 *
 * @param groups where the name of each set in braces stands, by that name written out whole
 */
public record NixFile(List<NixSetting> settings, Map<String, NixSpot> groups, @Nullable NixFault fault) {

    public NixFile {
        settings = List.copyOf(settings);
        groups = new LinkedHashMap<>(groups);
    }

    /** What an option is given in this file, or null when the file does not set it. */
    @Nullable
    public INixValue value(final String option) {
        for (final NixSetting setting : settings) {
            if (setting.option().equals(option)) {
                return setting.value();
            }
        }
        return null;
    }

    /** Where the first letters of an option's name stand: with the option itself, or with the braces it is in. */
    NixSpot nameOf(final String part, final NixSetting setting) {
        for (final Map.Entry<String, NixSpot> group : groups.entrySet()) {
            final String name = group.getKey();
            if ((name + ".").startsWith(part + ".") && setting.option().startsWith(name + ".")) {
                return group.getValue();
            }
        }
        return setting.at();
    }
}
