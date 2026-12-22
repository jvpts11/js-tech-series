/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.edit.project;

import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.vm.listing.AsmProgram;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A project as the studio keeps it on the disk: what it is, what it is made of, and what it builds.
 *
 * <p>One line per fact, {@code key: value}, so a player can read it at the prompt and fix it in any
 * editor. A project of a library kind has no entry, since it compiles into the projects that reference
 * it rather than into a listing of its own.
 *
 * @param name       what the project is called, which is also its folder and its output
 * @param kind       the shape of program it makes
 * @param language   the language its sources are in, by registry id
 * @param sources    its source files, relative to the project folder
 * @param references the names of the library projects it compiles with
 * @param entry      the listing it builds, relative to the project folder, or empty for a library
 * @param platform   the instruction set it is built for, by id (a platform target, as the studio it imitates says)
 * @param languageVersion the version of the language it is held to ({@code langversion}), or 0 for none, which
 *                        leaves it to the compiler installed on the machine
 * @param defines    the symbols it defines for its sources' directives, besides the ones every build defines
 * @param heap       the memory its program asks for, in megabytes, or 0 for the machine's own default
 * @param icon       the picture its program shows, a path in the project folder, or empty for none
 */
public record ProjectFile(String name, Kind kind, String language, List<String> sources,
                          List<String> references, String entry, String platform, int languageVersion,
                          List<String> defines, int heap, String icon) {

    /** The shapes a project can have. */
    public enum Kind {
        /** A program with a Main that runs at the terminal and returns. */
        CONSOLE,
        /** A program that stays up: set up once, called every tick, told when it stops. */
        SCRIPT,
        /** Classes shared by other projects, with no entry of its own. */
        LIBRARY,
        /** A project with nothing in it yet. */
        EMPTY,
        /** A program with its own window, started from the Start menu or the desktop. */
        DESKTOP,
        /** A program that runs in the background from boot, with no window, started and stopped from Services. */
        SERVICE,
        /** Other projects wrapped into one package the package manager installs. */
        PACKAGE,
        /** A system of the player's own, built into a system image and the files that install it. */
        SYSTEM,
        /** A Blazar site: pages a server serves to the browsers on its network, installed on it as a service. */
        WEB_APP,
        /** An app for the players' telephones: built into a package a family's store serves, tried in the studio. */
        PHONE_APP;

        /** The kind as the file writes it. */
        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** Whether Build makes a program of this kind that starts: not a library, a package, a system or nothing. */
        public boolean buildsAProgram() {
            return this == CONSOLE || this == SCRIPT || this == DESKTOP || this == SERVICE || this == WEB_APP
                    || this == PHONE_APP;
        }

        /** The kind a file names, or {@link #EMPTY} for a word nobody knows. */
        public static Kind of(final String key) {
            for (final Kind kind : values()) {
                if (kind.key().equalsIgnoreCase(key == null ? "" : key.trim())) {
                    return kind;
                }
            }
            return EMPTY;
        }
    }

    /**
     * The extension a project file carries when its language has none of its own to give it: a Σ# project's, and
     * what a project in a language an addon brought falls back on.
     */
    public static final String EXTENSION = LanguageLevel.SIGMA_SHARP.projectExtension();

    public ProjectFile {
        sources = List.copyOf(sources);
        references = List.copyOf(references);
        entry = entry == null ? "" : entry;
        platform = platform == null || platform.isEmpty() ? AsmProgram.DEFAULT_ISA : platform;
        languageVersion = Math.max(0, languageVersion);
        defines = defines == null ? List.of() : List.copyOf(defines);
        heap = Math.max(0, heap);
        icon = icon == null ? "" : icon;
    }

    /**
     * A project that asks for no memory of its own and shows no icon, as every one written before the studio's
     * Properties could set them does.
     */
    public ProjectFile(final String name, final Kind kind, final String language, final List<String> sources,
                       final List<String> references, final String entry, final String platform,
                       final int languageVersion, final List<String> defines) {
        this(name, kind, language, sources, references, entry, platform, languageVersion, defines, 0, "");
    }

    /** A project that defines no symbols of its own, as every one written before a project could does. */
    public ProjectFile(final String name, final Kind kind, final String language, final List<String> sources,
                       final List<String> references, final String entry, final String platform,
                       final int languageVersion) {
        this(name, kind, language, sources, references, entry, platform, languageVersion, List.of());
    }

    /**
     * A project held to no version of its own, which builds at whatever the installed compiler knows. Every project
     * written before a project could name one is one of these.
     */
    public ProjectFile(final String name, final Kind kind, final String language, final List<String> sources,
                       final List<String> references, final String entry, final String platform) {
        this(name, kind, language, sources, references, entry, platform, 0);
    }

    /**
     * A project built for the instruction set a program gets when nobody asks for one, which is the oldest that
     * runs it. Every project written before the studio could be told otherwise is one of these.
     */
    public ProjectFile(final String name, final Kind kind, final String language, final List<String> sources,
                       final List<String> references, final String entry) {
        this(name, kind, language, sources, references, entry, AsmProgram.DEFAULT_ISA);
    }

    /** The file name a Σ# project of that name keeps itself in. */
    public static String fileName(final String name) {
        return name + "." + EXTENSION;
    }

    /**
     * The file this project keeps itself in, which says what it is written in before anybody opens it: a Σ
     * project is not a Σ# one, and a player looking at a folder should not have to read the file to find out.
     */
    public String fileName() {
        return this.name + "." + extensionFor(this.language);
    }

    /** The extension a project written in that language keeps itself in. */
    public static String extensionFor(final String languageId) {
        final LanguageLevel level = LanguageLevel.ofId(languageId);
        return level == null ? EXTENSION : level.projectExtension();
    }

    /** Whether a file of that name is a project, of any of the languages that have a project file of their own. */
    public static boolean isProjectFile(final String path) {
        final String lower = path == null ? "" : path.toLowerCase(Locale.ROOT);
        for (final LanguageLevel level : LanguageLevel.values()) {
            if (lower.endsWith("." + level.projectExtension())) {
                return true;
            }
        }
        return false;
    }

    /** Where a project's listing goes when it has one: the build folder, named after the project. */
    public static String defaultEntry(final String name) {
        return "build/" + name + ".asm";
    }

    /** Whether the project builds a program of its own that starts. */
    public boolean buildsAListing() {
        return this.kind.buildsAProgram() && !this.entry.isEmpty();
    }

    /** The project with one more source, or the same one when it is already there. */
    public ProjectFile withSource(final String source) {
        if (this.sources.contains(source)) {
            return this;
        }
        final List<String> more = new ArrayList<>(this.sources);
        more.add(source);
        return new ProjectFile(this.name, this.kind, this.language, more, this.references, this.entry,
                this.platform, this.languageVersion, this.defines, this.heap, this.icon);
    }

    /** The project without that source, or the same one when it was not there. */
    public ProjectFile withoutSource(final String source) {
        if (!this.sources.contains(source)) {
            return this;
        }
        final List<String> fewer = new ArrayList<>(this.sources);
        fewer.remove(source);
        return new ProjectFile(this.name, this.kind, this.language, fewer, this.references, this.entry,
                this.platform, this.languageVersion, this.defines, this.heap, this.icon);
    }

    /** The project with one more reference, or the same one when it is already there. */
    public ProjectFile withReference(final String reference) {
        if (this.references.contains(reference) || reference.equals(this.name)) {
            return this;
        }
        final List<String> more = new ArrayList<>(this.references);
        more.add(reference);
        return new ProjectFile(this.name, this.kind, this.language, this.sources, more, this.entry,
                this.platform, this.languageVersion, this.defines, this.heap, this.icon);
    }

    /** The project built for that instruction set instead, or the same one when it is already the one. */
    public ProjectFile withPlatform(final String isa) {
        if (this.platform.equals(isa)) {
            return this;
        }
        return new ProjectFile(this.name, this.kind, this.language, this.sources, this.references, this.entry, isa,
                this.languageVersion, this.defines, this.heap, this.icon);
    }

    /** The project held to that version of its language instead, 0 for none; the same one when it already is. */
    public ProjectFile withLanguageVersion(final int version) {
        if (this.languageVersion == Math.max(0, version)) {
            return this;
        }
        return new ProjectFile(this.name, this.kind, this.language, this.sources, this.references, this.entry,
                this.platform, version, this.defines, this.heap, this.icon);
    }

    /** The project made into another kind, with the entry a program of that kind builds, or none for a library. */
    public ProjectFile withKind(final Kind next) {
        return new ProjectFile(this.name, next, this.language, this.sources, this.references,
                next.buildsAProgram() ? defaultEntry(this.name) : "", this.platform, this.languageVersion,
                this.defines, this.heap, this.icon);
    }

    /** The project with the memory its program asks for, in megabytes, 0 for the machine's own default. */
    public ProjectFile withHeap(final int megabytes) {
        return new ProjectFile(this.name, this.kind, this.language, this.sources, this.references, this.entry,
                this.platform, this.languageVersion, this.defines, megabytes, this.icon);
    }

    /** The project with that picture as its program's icon, a path in the project folder, or none. */
    public ProjectFile withIcon(final String picture) {
        return new ProjectFile(this.name, this.kind, this.language, this.sources, this.references, this.entry,
                this.platform, this.languageVersion, this.defines, this.heap, picture);
    }

    /**
     * Where Build puts the program, in the project folder: {@code bin/Debug} or {@code bin/Release}, under the name
     * the machine's system runs programs by ({@code name.exe} on the Frames).
     */
    public String output(final Platform system, final boolean release) {
        // A Blazar site is a site on every system, the server running it as a program.
        final String built = this.kind == Kind.WEB_APP ? MachineListing.builtSite(this.name)
                : MachineListing.builtName(this.name, system);
        return "bin/" + (release ? "Release" : "Debug") + "/" + built;
    }

    /** The file's text. */
    public String write() {
        final StringBuilder out = new StringBuilder();
        out.append("name: ").append(this.name).append('\n');
        out.append("kind: ").append(this.kind.key()).append('\n');
        out.append("language: ").append(this.language).append('\n');
        // One line per entry: a file name may hold a comma, which a joined list could not tell from a separator.
        for (final String source : this.sources) {
            out.append("source: ").append(source).append('\n');
        }
        for (final String reference : this.references) {
            out.append("reference: ").append(reference).append('\n');
        }
        out.append("entry: ").append(this.entry).append('\n');
        out.append("platform: ").append(this.platform).append('\n');
        // Only a project that asked for one says so; without the line it builds at the compiler's own version.
        if (this.languageVersion > 0) {
            out.append("langversion: ").append(this.languageVersion).append('\n');
        }
        for (final String symbol : this.defines) {
            out.append("define: ").append(symbol).append('\n');
        }
        if (this.heap > 0) {
            out.append("heap: ").append(this.heap).append('\n');
        }
        if (!this.icon.isEmpty()) {
            out.append("icon: ").append(this.icon).append('\n');
        }
        return out.toString();
    }

    /**
     * Reads a file's text. A line that is not {@code key: value} is skipped, and a key that is not
     * there gets the plainest value, so a file edited by hand and half wrong still opens.
     */
    public static ProjectFile read(final String text) {
        String name = "";
        Kind kind = Kind.EMPTY;
        String language = "";
        final List<String> sources = new ArrayList<>();
        final List<String> references = new ArrayList<>();
        String entry = "";
        String platform = AsmProgram.DEFAULT_ISA;
        int languageVersion = 0;
        final List<String> defines = new ArrayList<>();
        int heap = 0;
        String icon = "";
        for (final String raw : (text == null ? "" : text).split("\n")) {
            final String line = raw.trim();
            final int colon = line.indexOf(':');
            if (colon <= 0) {
                continue;
            }
            final String key = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
            final String value = line.substring(colon + 1).trim();
            switch (key) {
                case "name" -> name = value;
                case "kind" -> kind = Kind.of(value);
                case "language" -> language = value;
                case "source" -> addEntry(sources, value);
                case "reference" -> addEntry(references, value);
                // The older form, a comma-separated list on one line, which is still read.
                case "sources" -> sources.addAll(list(value));
                case "references" -> references.addAll(list(value));
                case "entry" -> entry = value;
                case "platform" -> platform = value;
                case "langversion" -> languageVersion = number(value);
                case "define" -> addEntry(defines, value);
                case "heap" -> heap = number(value);
                case "icon" -> icon = value;
                default -> { }
            }
        }
        return new ProjectFile(name, kind, language, sources, references, entry, platform, languageVersion,
                defines, heap, icon);
    }

    /** A version as a file writes it, or 0 when a hand left something that is not a number. */
    private static int number(final String value) {
        try {
            return Integer.parseInt(value);
        } catch (final NumberFormatException notANumber) {
            return 0;
        }
    }

    private static void addEntry(final List<String> into, final String value) {
        if (!value.isEmpty()) {
            into.add(value);
        }
    }

    private static List<String> list(final String value) {
        final List<String> out = new ArrayList<>();
        for (final String part : value.split(",")) {
            final String item = part.trim();
            if (!item.isEmpty()) {
                out.add(item);
            }
        }
        return out;
    }
}
