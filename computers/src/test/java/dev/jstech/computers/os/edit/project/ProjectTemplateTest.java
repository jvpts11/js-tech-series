/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.edit.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ProjectTemplateTest {

    private static final LanguageLevel SHARP = LanguageLevel.SIGMA_SHARP;
    private static final LanguageLevel SIGMA = LanguageLevel.SIGMA;

    @Test
    void project_startsWithOneSourceNamedAfterTheProject() {
        final ProjectFile file = ProjectTemplate.CONSOLE_APP.project("Sorter", SHARP);
        assertEquals("Sorter", file.name());
        assertEquals(ProjectFile.Kind.CONSOLE, file.kind());
        assertEquals(List.of("Sorter.sgs"), file.sources());
        assertEquals("build/Sorter.asm", file.entry());
        assertEquals("jsc:sigma_sharp", file.language());
        assertEquals("Sorter.sgsproj", file.fileName());
    }

    /** A project in the smaller language is its own kind of file, of its own sources, for the oldest machines. */
    @Test
    void project_inTheSmallerLanguage_isItsOwnKindOfFileBuiltForTheOldestMachines() {
        final ProjectFile file = ProjectTemplate.CONSOLE_APP.project("Sorter", SIGMA);
        assertEquals(List.of("Sorter.sg"), file.sources());
        assertEquals("jsc:sigma", file.language());
        assertEquals("Sorter.sgproj", file.fileName());
        assertEquals("jsc:ia_16", file.platform());
        assertEquals("jsc:x86", ProjectTemplate.CONSOLE_APP.project("Sorter", SHARP).platform());
        assertEquals(file, ProjectFile.read(file.write()), "and it reads back as it was written");
    }

    @Test
    void isProjectFile_knowsBothKindsAndNothingElse() {
        assertTrue(ProjectFile.isProjectFile("Projects/Farm/Farm.sgsproj"));
        assertTrue(ProjectFile.isProjectFile("Projects/Farm/Farm.SGPROJ"));
        assertFalse(ProjectFile.isProjectFile("Projects/Farm/Farm.sln"));
        assertFalse(ProjectFile.isProjectFile("Projects/Farm/Farm.sg"));
        assertEquals("Farm/Farm.sgproj",
                SolutionFile.projectPath(ProjectTemplate.EMPTY_PROJECT.project("Farm", SIGMA)));
    }

    @Test
    void project_ofALibraryOrEmptyHasNoEntry() {
        assertEquals("", ProjectTemplate.CLASS_LIBRARY.project("Helpers", SHARP).entry());
        final ProjectFile empty = ProjectTemplate.EMPTY_PROJECT.project("Blank", SHARP);
        assertEquals("", empty.entry());
        assertTrue(empty.sources().isEmpty());
        assertEquals("", ProjectTemplate.EMPTY_PROJECT.firstSource("Blank", SHARP));
    }

    @Test
    void source_namesTheClassAfterTheProject() {
        assertTrue(ProjectTemplate.CONSOLE_APP.source("Sorter", SHARP).contains("class Sorter {"));
        assertTrue(ProjectTemplate.CONSOLE_APP.source("Sorter", SHARP).contains("static void Main()"));
        assertTrue(ProjectTemplate.SCRIPT.source("Watch", SHARP).contains("class Watch : IScript"));
        assertTrue(ProjectTemplate.SCRIPT.source("Watch", SHARP).contains("OnTick()"));
        assertTrue(ProjectTemplate.CLASS_LIBRARY.source("Helpers", SHARP).contains("class Helpers {"));
        assertEquals("", ProjectTemplate.EMPTY_PROJECT.source("Blank", SHARP));
    }

    /** The smaller language is written in functions: its script is on_init and on_tick, its library brought by use. */
    @Test
    void source_inTheSmallerLanguage_isTheFunctionsTheMachineCalls() {
        final String script = ProjectTemplate.SCRIPT.source("Watch", SIGMA);
        assertTrue(script.contains("void on_init(void)"), script);
        assertTrue(script.contains("void on_tick(void)"), script);
        assertTrue(script.contains("use standard;"), script);
        assertFalse(script.contains("class") || script.contains("System"), script);
    }

    /**
     * Every line of the studio's list starts as something that already builds, in the language it says it is
     * in. A library has no entry of its own, so it is built the way it always is: into a program that uses it. An
     * empty project and a package start with no source at all, so there is nothing of theirs to build yet; a system
     * written in Σ is built part by part, which its own template's test covers.
     */
    @Test
    void everyOffer_startsAsSomethingThatBuildsInItsOwnLanguage() {
        for (final ProjectTemplate.Offer offer : ProjectTemplate.Offer.all()) {
            // A Blazar shape starts as components, which the Blazar build compiles (BlazarBuildTest), not Sigma# alone.
            // What a phone app has besides its source is what it says of itself, so it is built as the others are.
            final boolean parts = offer.template() != ProjectTemplate.PHONE_APP
                    && !offer.moreFiles("Sample").isEmpty();
            if (offer.template() == ProjectTemplate.EMPTY_PROJECT || offer.template() == ProjectTemplate.PACKAGE
                    || offer.template().blazar() || parts) {
                continue;
            }
            final List<SourceFile> sources = new ArrayList<>();
            sources.add(new SourceFile(offer.firstSource("Sample"), offer.source("Sample")));
            if (offer.template() == ProjectTemplate.CLASS_LIBRARY) {
                sources.add(offer.language().full()
                        ? new SourceFile("Uses.sgs", "using Sample.*; namespace Uses; class Uses { "
                        + "static void Main() { int answer = Sample.Answer(); } }")
                        : new SourceFile("uses.sg", "int main(void) { int got = answer(); return got; }\n"));
            }
            final SigmaCompiler.Result built =
                    SigmaCompiler.compile(sources, offer.project("Sample").platform(), offer.language());
            assertTrue(built.ok(), offer.title() + " in " + offer.language().mark() + ": " + built.diagnostics());
        }
    }

    @Test
    void offers_areEveryShapeInBothLanguagesTheFullOneFirst() {
        final List<ProjectTemplate.Offer> all = ProjectTemplate.Offer.all();
        // Every shape in both languages, but the ones only Sigma# writes, which come once.
        final long once = Stream.of(ProjectTemplate.values()).filter(ProjectTemplate::sharpOnly).count();
        assertEquals(5, once);
        assertEquals(ProjectTemplate.values().length * 2 - once, all.size());
        assertTrue(all.stream().filter(offer -> offer.template().blazar())
                .allMatch(offer -> offer.language() == SHARP));
        assertEquals(new ProjectTemplate.Offer(ProjectTemplate.CONSOLE_APP, SHARP), all.getFirst());
        assertEquals(SIGMA, all.getLast().language());
    }

    @Test
    void tags_carryTheLanguageThePlatformsAndTheKind() {
        assertEquals(List.of("Σ#", "Frames", "Linux", "Console"), ProjectTemplate.CONSOLE_APP.tags(SHARP));
        assertEquals(List.of("Σ#", "Frames", "Linux"), ProjectTemplate.EMPTY_PROJECT.tags(SHARP));
        assertEquals(List.of("Σ", "Frames", "Linux", "Script"), ProjectTemplate.SCRIPT.tags(SIGMA));
    }

    @Test
    void isKind_filtersByTheKindWordOrNotAtAll() {
        assertTrue(ProjectTemplate.SCRIPT.isKind("Script"));
        assertFalse(ProjectTemplate.SCRIPT.isKind("Console"));
        assertTrue(ProjectTemplate.SCRIPT.isKind(""));
        assertTrue(ProjectTemplate.SCRIPT.isKind(null));
    }

    @Test
    void isValidProjectName_acceptsOnlyIdentifiers() {
        assertTrue(ProjectTemplate.isValidProjectName("Sorter_2"));
        assertTrue(ProjectTemplate.isValidProjectName("_x"));
        assertFalse(ProjectTemplate.isValidProjectName(""));
        assertFalse(ProjectTemplate.isValidProjectName(null));
        assertFalse(ProjectTemplate.isValidProjectName("2048"));
        assertFalse(ProjectTemplate.isValidProjectName("my-app"));
        assertFalse(ProjectTemplate.isValidProjectName("a\"b"));
        assertFalse(ProjectTemplate.isValidProjectName("Sorter,v2"));
        assertFalse(ProjectTemplate.isValidProjectName("My.App"));
    }

    @Test
    void isValidProjectName_refusesReservedWords() {
        assertFalse(ProjectTemplate.isValidProjectName("class"));
        assertFalse(ProjectTemplate.isValidProjectName("using"));
        assertFalse(ProjectTemplate.isValidProjectName("static"));
        assertTrue(ProjectTemplate.isValidProjectName("Class"));
    }

    @Test
    void isValidProjectName_refusesTheTypesAScriptStandsOn() {
        assertFalse(ProjectTemplate.isValidProjectName("Script"));
        assertFalse(ProjectTemplate.isValidProjectName("IScript"));
        assertTrue(ProjectTemplate.isValidProjectName("Scripts"));
    }
}
