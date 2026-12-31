/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.api.language.IProgrammingLanguage.SourceText;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** The sites the manuals teach to write: every page a player may copy from them builds. */
class BlazarListingsTest {

    private static final Path MANUALS = Path.of("src/main/resources/assets/jsc/jstech/manuals");
    private static final List<String> TEACHERS = List.of("ship_it_on_friday", "guide_to_operations");
    private static final List<String> LANGUAGES = List.of("en_us", "pt_br");
    private static final Pattern LISTING = Pattern.compile("```(listing|sgs)\\R(.*?)```", Pattern.DOTALL);
    private static final String PAGE = "@page ";
    /* The files of the guide whose every listing is a site's, whole or a piece. */
    private static final String PAGES_ABOUT = "blazar_";
    /* Fewer pages than this in the book of sites, and its listings were lost on the way here. */
    private static final int FEWEST_PAGES = 5;

    @Test
    void everyPageTheManualsTeach_builds() {
        for (final String language : LANGUAGES) {
            final List<String> pages = new ArrayList<>();
            final List<SourceText> shared = new ArrayList<>();
            for (final String teacher : TEACHERS) {
                for (final Listing listing : listings(MANUALS.resolve(teacher).resolve(language))) {
                    if (listing.text().startsWith(PAGE)) {
                        pages.add(listing.text());
                    } else if (listing.kind().equals("listing") && listing.file().startsWith(PAGES_ABOUT)) {
                        // A piece to put in a page, or a component of its own: whole once it has an address.
                        pages.add(PAGE + "\"/piece\"\n" + listing.text());
                    } else if (listing.kind().equals("sgs") && teacher.equals(TEACHERS.getFirst())) {
                        shared.add(new SourceText("Shared" + shared.size() + ".sgs", listing.text()));
                    }
                }
            }
            assertTrue(pages.size() >= FEWEST_PAGES, language + " teaches " + pages.size() + " pages");
            for (final String page : pages) {
                builds(page, shared);
            }
        }
    }

    /** A listing is the same in every language: what is typed is typed as it is. */
    @Test
    void theBookOfSites_teachesTheSamePagesInEveryLanguage() {
        final Path book = MANUALS.resolve(TEACHERS.getFirst());
        assertEquals(listings(book.resolve("en_us")), listings(book.resolve("pt_br")));
    }

    /* A page builds with the classes the book has written beside it and the entry a new site starts with. */
    private static void builds(final String page, final List<SourceText> shared) {
        final List<SourceText> sources = new ArrayList<>(List.of(new SourceText("Pages/Index.blz", page)));
        if (page.contains("@using Coal")) {
            sources.addAll(shared);
            sources.add(new SourceText("Site.sgs", BlazarBuild.TEMPLATE_ENTRY.formatted("Coal")));
        }
        final BlazarBuild.Built built = BlazarBuild.assemble(sources);
        assertTrue(built.complaints().isEmpty(), built.complaints() + " in\n" + page);
        final SigmaCompiler.Result compiled = SigmaCompiler.compile(built.files().stream()
                .map(source -> new SourceFile(source.name(), source.text())).toList());
        assertTrue(compiled.ok(), String.join("\n", compiled.lines()) + " in\n" + page);
    }

    private static List<Listing> listings(final Path folder) {
        try (Stream<Path> files = Files.walk(folder)) {
            final List<Listing> out = new ArrayList<>();
            for (final Path file : files.filter(path -> path.toString().endsWith(".md")).sorted().toList()) {
                final Matcher found = LISTING.matcher(Files.readString(file));
                while (found.find()) {
                    out.add(new Listing(file.getFileName().toString(), found.group(1), found.group(2)));
                }
            }
            return out;
        } catch (final IOException unreadable) {
            throw new UncheckedIOException(unreadable);
        }
    }

    /**
     * A listing of a manual.
     *
     * @param file the page of the manual it is on
     * @param kind the language its fence names
     * @param text what it holds
     */
    private record Listing(String file, String kind, String text) {
    }
}
