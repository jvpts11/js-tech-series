/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import dev.jstech.computers.api.language.IProgrammingLanguage.Complaint;
import dev.jstech.computers.api.language.IProgrammingLanguage.SourceText;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * A Blazar site put together for the Sigma# compiler (computers/docs/design/internet.md): each component read into its
 * class, the runtime before them, the list of the site's pages by their addresses after them, and, for a site that
 * brings no Sigma# of its own, an entry that serves it on port 80. A site's own {@code .sgs} files are taken as they
 * are, its entry among them; when none of them starts anything, the site is given that same entry.
 *
 * <p>Pure: no part of the game.
 */
public final class BlazarBuild {

    /** The extension a component is written in. */
    public static final String EXTENSION = "blz";
    /** The language a Blazar project names, as the registry knows it. */
    public static final String LANGUAGE = "jsc:blazar";
    /** The entry a Blazar Web App starts with: its site served on the port it is given, 80 when it is given none. */
    public static final String TEMPLATE_ENTRY = """
            using System.*;
            using System.Execution.*;
            using Blazar.*;

            namespace %s;

            class Site : IScript {
                Host host;
                public void OnInit() {
                    host = Host.Listening(Program.Args, 80);
                    host.Start();
                }
                public void OnTick() { }
                public void OnDestroy() {
                    host.Stop();
                }
            }
            """;
    static final String PAGES_FILE = "Blazar.Pages.sgs";
    static final String ENTRY_FILE = "Blazar.Site.sgs";
    /** The port a site with no entry of its own is served on: HTTP's own. */
    static final int DEFAULT_PORT = 80;
    private static final String ENTRY = BlazarTranspiler.USINGS + """

            namespace Blazar;
            class Site : IScript {
                Host host;
                public void OnInit() {
                    host = Host.Listening(Program.Args, %d);
                    host.Start();
                }
                public void OnTick() { }
                public void OnDestroy() {
                    host.Stop();
                }
            }
            """;
    /* The files a site serves as they are, by their extensions, and what each is said to be when it is asked for. */
    private static final Map<String, String> SERVED = Map.of("css", "text/css", "pix", "image/pix");
    /* The sources of a site that are in no file of its player's. */
    private static final Set<String> MADE = Set.of(BlazarRuntime.FILE, PAGES_FILE, ENTRY_FILE);

    private BlazarBuild() {
    }

    /** The site of {@code sources} as Sigma# sources, and what could not be read of its components. */
    public static Built assemble(final List<SourceText> sources) {
        final List<SourceText> files = new ArrayList<>();
        final List<Complaint> complaints = new ArrayList<>();
        final Map<String, String> pages = new LinkedHashMap<>();
        final Map<String, String> named = new HashMap<>();
        final Map<String, Component> components = new HashMap<>();
        final Map<String, SourceText> served = new LinkedHashMap<>();
        boolean ownSources = false;
        files.add(new SourceText(BlazarRuntime.FILE, BlazarRuntime.SOURCE));
        for (final SourceText source : sources) {
            if (isServed(source.name())) {
                final SourceText first = served.putIfAbsent(addressOf(source.name()), source);
                if (first != null) {
                    complaints.add(new Complaint(source.name(), 1, 1, "BLZ010", BlazarTexts.FILE_TAKEN.with(
                            addressOf(source.name()).substring(1), first.name())));
                }
                continue;
            }
            if (!isComponent(source.name())) {
                files.add(source);
                ownSources = true;
                continue;
            }
            final BlazarTranspiler.Translation read = BlazarTranspiler.translate(source.name(), source.text());
            for (final BlazarTranspiler.Problem problem : read.problems()) {
                complaints.add(new Complaint(source.name(), problem.line(), problem.column(), problem.code(),
                        problem.message()));
            }
            // Two folders may each hold an Exhibit.blz, and both would be one class: said here, by the files' names.
            final String first = named.putIfAbsent(read.className(), source.name());
            if (first != null) {
                complaints.add(new Complaint(source.name(), 1, 1, "BLZ009", BlazarTexts.NAME_TAKEN.with(
                        read.className().substring(0, read.className().length()
                                - BlazarTranspiler.PAGE_SUFFIX.length()), first)));
            }
            files.add(new SourceText(source.name() + ".sgs", read.source()));
            components.put(source.name() + ".sgs", new Component(source.name(), read.origins()));
            if (!read.path().isEmpty()) {
                pages.putIfAbsent(read.path(), read.className());
            }
        }
        if (pages.isEmpty() && complaints.isEmpty()) {
            final String first = sources.isEmpty() ? PAGES_FILE : sources.getFirst().name();
            complaints.add(new Complaint(first, 1, 1, "BLZ008", BlazarTexts.NO_PAGES.text()));
        }
        files.add(new SourceText(PAGES_FILE, pagesSource(pages) + servedSource(served)));
        final String owner = sources.isEmpty() ? PAGES_FILE : sources.getFirst().name();
        final Built built = new Built(files, complaints, components, owner);
        return ownSources ? built : built.started();
    }

    /** Whether the file {@code name} is one the site serves as it is, by its extension: a style sheet or a picture. */
    public static boolean isServed(final String name) {
        return SERVED.containsKey(name.toLowerCase(Locale.ROOT).substring(name.lastIndexOf('.') + 1));
    }

    /** The address a file the site serves is asked for by: its own name, whatever folder of the project it is in. */
    public static String addressOf(final String name) {
        return "/" + name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1);
    }

    /** Whether the file {@code name} is a component, by its extension. */
    public static boolean isComponent(final String name) {
        return name.toLowerCase(Locale.ROOT).endsWith("." + EXTENSION);
    }

    /**
     * A site put together.
     *
     * @param files      the Sigma# sources to compile
     * @param complaints what could not be read of its components; none when it reads
     * @param components the component each source made from one stands for, by that source's name
     * @param owner      the file of the player's that what is wrong with the site as a whole is said of
     */
    public record Built(List<SourceText> files, List<Complaint> complaints, Map<String, Component> components,
                        String owner) {

        public Built {
            files = List.copyOf(files);
            complaints = List.copyOf(complaints);
            components = Map.copyOf(components);
        }

        /** The same site with the entry every site starts with, for one whose own Sigma# starts nowhere. */
        public Built started() {
            final List<SourceText> more = new ArrayList<>(this.files);
            more.add(new SourceText(ENTRY_FILE, ENTRY.formatted(DEFAULT_PORT)));
            return new Built(more, this.complaints, this.components, this.owner);
        }

        /**
         * What the compiler said of one of the sources made here, told of the file its player wrote: the component's
         * own line for a page, and the site for what stands in no file of theirs.
         */
        public Complaint placed(final Complaint said) {
            final Component component = this.components.get(said.file());
            if (component != null) {
                final BlazarTranspiler.Origin origin = component.originOf(said.line());
                return new Complaint(component.file(), origin.line(), origin.written() ? said.column() : 1, said.code(),
                        said.message(), said.arguments());
            }
            return MADE.contains(said.file()) ? new Complaint(this.owner, 1, 1, said.code(), said.message(),
                    said.arguments()) : said;
        }
    }

    /**
     * A component of the site and where each line of the class made from it came from.
     *
     * @param file    the component's file
     * @param origins its lines' places, one for every line of the class
     */
    public record Component(String file, List<BlazarTranspiler.Origin> origins) {

        public Component {
            origins = List.copyOf(origins);
        }

        /** Where the line numbered {@code line}, from one, came from; the component's top for one past the class. */
        BlazarTranspiler.Origin originOf(final int line) {
            return line > 0 && line <= this.origins.size() ? this.origins.get(line - 1)
                    : new BlazarTranspiler.Origin(1, false);
        }
    }

    /* The files the site serves as they are, by address, and what each is and holds. */
    private static String servedSource(final Map<String, SourceText> served) {
        final StringBuilder out = new StringBuilder("class Served {\n    public static List<string> Paths() {\n")
                .append("        List<string> paths = new List<string>();\n");
        served.keySet().forEach(path -> out.append("        paths.Add(").append(BlazarTranspiler.literal(path))
                .append(");\n"));
        out.append("        return paths;\n    }\n    public static string Type(string path) {\n");
        served.forEach((path, file) -> out.append("        if (path == ").append(BlazarTranspiler.literal(path))
                .append(") { return ").append(BlazarTranspiler.literal(SERVED.get(path.toLowerCase(Locale.ROOT)
                        .substring(path.lastIndexOf('.') + 1)))).append("; }\n"));
        out.append("        return \"text/plain\";\n    }\n    public static string Text(string path) {\n");
        served.forEach((path, file) -> out.append("        if (path == ").append(BlazarTranspiler.literal(path))
                .append(") { return ").append(BlazarTranspiler.literal(file.text().replace("\r", ""))).append("; }\n"));
        return out.append("        return \"\";\n    }\n}\n").toString();
    }

    /* The site's pages by address: the page made for an address, and every address served. */
    private static String pagesSource(final Map<String, String> pages) {
        final StringBuilder out = new StringBuilder(BlazarTranspiler.USINGS)
                .append("\nnamespace ").append(BlazarTranspiler.NAMESPACE).append(";\nclass Pages {\n")
                .append("    public static Component Make(string path) {\n");
        pages.forEach((path, name) -> out.append("        if (path == ").append(BlazarTranspiler.literal(path))
                .append(") { return new ").append(name).append("(); }\n"));
        out.append("        return null;\n    }\n    public static List<string> Paths() {\n")
                .append("        List<string> paths = new List<string>();\n");
        pages.keySet().forEach(path -> out.append("        paths.Add(").append(BlazarTranspiler.literal(path))
                .append(");\n"));
        return out.append("        return paths;\n    }\n}\n").toString();
    }
}
