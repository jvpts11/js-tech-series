/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * The classes of chip each model took in the last published version, which it keeps for good: a player's stored chips
 * carry their class's number, and a pattern asks for it, so a model added to a family takes a class none of these has
 * and moves none of them. Read from {@code chip_classes.txt}, a line a recipe, {@code <id> <class>}, 0 for one that
 * took the plain chip; the models of each version are added to it when that version is published.
 */
final class ChipPins {

    private final Map<ResourceLocation, Integer> classes = new HashMap<>();

    private static final String FILE = "chip_classes.txt";
    private static final char COMMENT = '#';

    private ChipPins() {
    }

    /** The published classes, from the file beside this class. */
    static ChipPins published() {
        final ChipPins pins = new ChipPins();
        try (InputStream in = ChipPins.class.getResourceAsStream(FILE)) {
            if (in == null) {
                throw new IllegalStateException(FILE + " is missing beside " + ChipPins.class.getName());
            }
            final BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                if (!line.isBlank() && line.charAt(0) != COMMENT) {
                    final int space = line.indexOf(' ');
                    pins.classes.put(ResourceLocation.parse(line.substring(0, space)),
                            Integer.parseInt(line.substring(space + 1)));
                }
            }
        } catch (final IOException unreadable) {
            throw new UncheckedIOException(unreadable);
        }
        return pins;
    }

    /** The class the recipe {@code id} took of its chip, 0 for the plain one; none for a recipe newer than the file. */
    Optional<Integer> of(final ResourceLocation id) {
        return Optional.ofNullable(this.classes.get(id));
    }
}
