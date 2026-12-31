/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Every graphics card's fans turn. A part's fan is a bone named for the axis it turns about, spin_x_, spin_y_ or
 * spin_z_; one called anything else is drawn and stands still, which nothing else would tell.
 */
class PartFansTest {

    private static final Path PARTS = Path.of("src", "main", "resources", "assets", "jsc", "geo", "part");
    private static final Pattern BONE = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]*fan[^\"]*)\"");
    private static final Pattern TURNS = Pattern.compile("spin_[xyz]_.+");

    @Test
    void graphicsCards_haveNoFanThatStandsStill() throws IOException {
        final List<Path> cards;
        try (Stream<Path> files = Files.list(PARTS)) {
            cards = files.filter(file -> file.getFileName().toString().startsWith("gpu_")).sorted().toList();
        }
        assertFalse(cards.isEmpty());

        final List<String> still = new ArrayList<>();
        for (final Path card : cards) {
            final Matcher bones = BONE.matcher(Files.readString(card));
            while (bones.find()) {
                if (!TURNS.matcher(bones.group(1)).matches()) {
                    still.add(card.getFileName() + ": " + bones.group(1));
                }
            }
        }
        assertEquals(List.of(), still);
    }
}
