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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A Blazar site put together for the Sigma# compiler (computers/docs/design/internet.md): each component read into its
 * class, the runtime before them, the list of the site's pages by their addresses after them, and, for a site that
 * brings no Sigma# of its own, an entry that serves it on port 80. A site's own {@code .sgs} files are taken as they
 * are, its entry among them.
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

    private BlazarBuild() {
    }

    /** The site of {@code sources} as Sigma# sources, and what could not be read of its components. */
    public static Built assemble(final List<SourceText> sources) {
        final List<SourceText> files = new ArrayList<>();
        final List<Complaint> complaints = new ArrayList<>();
        final Map<String, String> pages = new LinkedHashMap<>();
        boolean ownSources = false;
        files.add(new SourceText(BlazarRuntime.FILE, BlazarRuntime.SOURCE));
        for (final SourceText source : sources) {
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
            files.add(new SourceText(source.name() + ".sgs", read.source()));
            if (!read.path().isEmpty()) {
                pages.putIfAbsent(read.path(), read.className());
            }
        }
        if (pages.isEmpty() && complaints.isEmpty()) {
            final String first = sources.isEmpty() ? PAGES_FILE : sources.getFirst().name();
            complaints.add(new Complaint(first, 1, 1, "BLZ008", BlazarTexts.NO_PAGES.text()));
        }
        files.add(new SourceText(PAGES_FILE, pagesSource(pages)));
        if (!ownSources) {
            files.add(new SourceText(ENTRY_FILE, ENTRY.formatted(DEFAULT_PORT)));
        }
        return new Built(files, complaints);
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
     */
    public record Built(List<SourceText> files, List<Complaint> complaints) {

        public Built {
            files = List.copyOf(files);
            complaints = List.copyOf(complaints);
        }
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
