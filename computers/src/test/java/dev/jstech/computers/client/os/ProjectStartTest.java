/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.edit.project.ProjectTemplate;
import dev.jstech.computers.sigma.LanguageLevel;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ProjectStartTest {

    @Test
    void sources_ofAProgramAreItsFirstSource() {
        final ProjectTemplate.Offer console =
                new ProjectTemplate.Offer(ProjectTemplate.CONSOLE_APP, LanguageLevel.SIGMA_SHARP);
        final Map<String, String> sources = ProjectStart.sources(console, "App");
        assertEquals(List.of("App.sgs"), List.copyOf(sources.keySet()));
        assertEquals(console.source("App"), sources.get("App.sgs"));
    }

    @Test
    void sources_ofASystemInPartsNameEveryPart() {
        final ProjectTemplate.Offer system =
                new ProjectTemplate.Offer(ProjectTemplate.OPERATING_SYSTEM, LanguageLevel.SIGMA);
        final Map<String, String> sources = ProjectStart.sources(system, "Own");
        assertEquals(system.firstSource("Own"), sources.keySet().iterator().next());
        assertTrue(sources.keySet().containsAll(system.moreFiles("Own").keySet()));
        assertEquals(system.moreFiles("Own").size() + 1, sources.size());
    }

    /** Whatever a template writes beyond its project file is in the list the wizard asks the machine about. */
    @Test
    void sources_ofEveryTemplateHoldAllItWrites() {
        for (final ProjectTemplate.Offer offer : ProjectTemplate.Offer.all()) {
            final Map<String, String> sources = ProjectStart.sources(offer, "Thing");
            final String first = offer.firstSource("Thing");
            assertTrue(first.isEmpty() || sources.containsKey(first), () -> offer + " leaves out " + first);
            assertTrue(sources.keySet().containsAll(offer.moreFiles("Thing").keySet()),
                    () -> offer + " leaves out one of its other files");
        }
    }

    @Test
    void sources_ofAnEmptyProjectAreNone() {
        final ProjectTemplate.Offer empty =
                new ProjectTemplate.Offer(ProjectTemplate.EMPTY_PROJECT, LanguageLevel.SIGMA_SHARP);
        assertTrue(ProjectStart.sources(empty, "Blank").isEmpty());
    }
}
