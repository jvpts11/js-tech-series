/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** An app's manifest, its package and how one is built, with no device to put it on. */
class AppPackageTest {

    private static final String MANIFEST = """
            title: Ore Finder
            version: 1.4.0
            maker: Kai
            kind: game
            about: Finds what is under your feet
            colour: #D8742C
            location: To know which veins are near you
            icon: ....XXXX....
            a line it does not know: passed over
            """;
    private static final String SOURCE = """
            using Phone.*;
            namespace OreFinder;
            class MainPage : Page {
                public override void Build(Screen s) { s.Title("Ore Finder"); }
            }
            """;

    @Test
    void facts_readBackWhatTheyWrite() {
        final AppFacts facts = AppFacts.read(MANIFEST);

        assertEquals("Ore Finder", facts.title());
        assertEquals("1.4.0", facts.version());
        assertTrue(facts.game());
        assertEquals(0xD8742C, facts.colour());
        assertEquals(Map.of(AppPermission.LOCATION, "To know which veins are near you"), facts.reasons());
        assertEquals(AppFacts.ICON, facts.icon().size(), "a drawing of too few rows is filled up");
        assertEquals(facts, AppFacts.read(facts.write()));
    }

    @Test
    void facts_missingOrMalformed_areANewProjects() {
        final AppFacts facts = AppFacts.read("version: newest\ncolour: orange\n");

        assertEquals("1.0.0", facts.version());
        assertEquals(AppFacts.FIRST_COLOUR, facts.colour());
        assertEquals(AppFacts.FIRST_ICON, facts.icon());
        assertFalse(facts.game());
        assertEquals("Kai", facts.madeBy("Kai").maker());
        assertEquals("Kai", AppFacts.read(MANIFEST).madeBy("somebody else").maker(), "its own maker stays");
    }

    @Test
    void build_makesOnePackageForBothProcessors() {
        final AppBuild.Built built = build(MobileFamily.DROIDIX, SOURCE);
        assertEquals(List.of(), built.complaints());
        final AppPackage app = built.app();

        assertEquals("ore-finder-apk", app.id());
        assertEquals("OreFinder.apk", AppPackage.fileName("OreFinder", MobileFamily.DROIDIX));
        for (final PortableModel model : PortableModel.values()) {
            assertTrue(app.buildFor(model.isa()).isPresent(), model + " runs it");
        }
        assertTrue(app.buildFor(Isas.IA_16).isEmpty(), "a computer of the Vintage does not");
    }

    @Test
    void write_readBack_isTheSameApp() {
        final AppPackage app = build(MobileFamily.QOS, SOURCE).app();
        final AppPackage again = AppPackage.read(app.write()).orElseThrow();

        assertEquals(app.id(), again.id());
        assertEquals(MobileFamily.QOS, again.family());
        assertEquals(app.facts(), again.facts());
        assertEquals(app.listing(), again.listing());
        assertEquals(Map.of("cover.pix", "a picture"), again.pictures());
    }

    /* The phone library goes into every app, twice over: a computer keeps the package as a file all the same. */
    @Test
    void write_leavesMostOfAFilesRoomToTheApp() {
        final AppPackage app = build(MobileFamily.DROIDIX, SOURCE).app();

        assertTrue(app.write().length() < AppPackage.MOST_CHARS / 2, () -> "a small app is " + app.write().length()
                + " of a file's " + AppPackage.MOST_CHARS + " characters");
        assertTrue(app.chars() > app.write().length(), "it takes on a device what it is once unpacked");
    }

    @Test
    void read_aDamagedProgram_isNothing() {
        final String text = build(MobileFamily.DROIDIX, SOURCE).app().write();
        final int program = text.indexOf("\n", text.lastIndexOf(AppPackage.PROGRAM));

        assertTrue(AppPackage.read(text.substring(0, program + 40) + "AAAA" + text.substring(program + 44)).isEmpty());
    }

    @Test
    void read_whatIsNoPackage_isNothing() {
        assertTrue(AppPackage.read("").isEmpty());
        assertTrue(AppPackage.read("a letter to a friend").isEmpty());
        assertTrue(AppPackage.read("x".repeat(AppPackage.MOST_CHARS + 1)).isEmpty());
    }

    @Test
    void build_withAMistake_saysWhereAndMakesNothing() {
        final AppBuild.Built built = build(MobileFamily.DROIDIX, SOURCE.replace("s.Title", "s.Titel"));

        assertEquals(null, built.app());
        assertEquals(1, built.complaints().size());
    }

    @Test
    void since_isTheFamilysFirstYear() {
        assertEquals(2009, AppBuild.since(MobileFamily.DROIDIX));
        assertEquals(2007, AppBuild.since(MobileFamily.QOS));
        assertEquals(2002, AppBuild.since(MobileFamily.FRAMES_POCKET));
    }

    private static AppBuild.Built build(final MobileFamily family, final String source) {
        return AppBuild.build(family, "OreFinder", MANIFEST, "", Map.of("cover.pix", "a picture"), isa -> {
            final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("MainPage.sgs", source)),
                    isa);
            return new IProgrammingLanguage.CompileResult(built.ok() ? built.assembly() : "", built.lines().stream()
                    .map(line -> new IProgrammingLanguage.Complaint("MainPage.sgs", 1, 1, "", Text.literal(line)))
                    .toList());
        });
    }
}
