/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.pack;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * What a package says about itself.
 *
 * <p>It is plain text with one thing per line, so a player can write one by hand, read one someone else
 * wrote, and see in a diff what changed between two versions. Nothing here is compiled or encoded: a
 * package that cannot be read by eye is a package nobody can be sure of before installing it.
 */
@TextHolder
public record Manifest(String name, String version, String house, String entry, String icon,
                       int minRamMb, List<String> files, String about, String kind) {

    /** The name of the manifest a project keeps beside its source. */
    public static final String FILE = "package.cpk";

    /** What most packages are: a program, which a package manager installs. */
    public static final String PROGRAM = "program";
    /**
     * An operating system a player wrote (computers/docs/design/player-systems.md), which the firmware installs from
     * the Mirror through its network boot rather than a package manager.
     */
    public static final String SYSTEM = "system";
    /** A desktop a player wrote, which a package manager installs as it installs KDE Plasma. */
    public static final String DESKTOP = "desktop";

    /** An app for telephones (computers/docs/design/wireless.md), which a telephone's store installs. */
    public static final String APP = "app";

    /** The icons a package may wear, since it cannot bring artwork of its own. */
    public static final List<String> ICONS =
            List.of("gear", "chart", "box", "bell", "wrench", "flask", "eye", "clock");

    /** What a package gets when it names no icon. */
    public static final String DEFAULT_ICON = "gear";

    /*
     * What can be wrong with a manifest, each starting with the line it is about. That line's name is how the file
     * is written, the same in every language, so it goes in as data.
     */
    private static final TextKey BAD_NAME = TextKey.of("jsc.sigma.manifest.bad_name",
            "%s: must be lowercase letters, digits or dashes; got \"%s\"");
    private static final TextKey BAD_VERSION = TextKey.of("jsc.sigma.manifest.bad_version",
            "%s: must look like 1.0.0; got \"%s\"");
    private static final TextKey NO_ENTRY = TextKey.of("jsc.sigma.manifest.no_entry",
            "%s: name the listing the package runs");
    private static final TextKey ENTRY_NOT_A_LISTING = TextKey.of("jsc.sigma.manifest.entry_not_a_listing",
            "%s: must be a compiled listing; got \"%s\"");
    private static final TextKey ENTRY_NOT_IN_FILES = TextKey.of("jsc.sigma.manifest.entry_not_in_files",
            "%s: must include the entry, \"%s\"");
    private static final TextKey BAD_ICON = TextKey.of("jsc.sigma.manifest.bad_icon",
            "%s: must be one of %s; got \"%s\"");
    private static final TextKey NO_RAM = TextKey.of("jsc.sigma.manifest.no_ram",
            "%s: a package needs at least a megabyte to run in");
    private static final TextKey NO_FILES = TextKey.of("jsc.sigma.manifest.no_files",
            "%s: a package with no files in it is not a package");

    public Manifest {
        files = List.copyOf(files);
        kind = kind == null || kind.isBlank() ? PROGRAM : kind;
    }

    /** A manifest of a program, as every package was before systems and desktops came. */
    public Manifest(final String name, final String version, final String house, final String entry,
                    final String icon, final int minRamMb, final List<String> files, final String about) {
        this(name, version, house, entry, icon, minRamMb, files, about, PROGRAM);
    }

    /**
     * Whether a computer's package manager installs this: a program or a desktop, and neither a system, which the
     * firmware installs, nor an app, which a telephone does.
     */
    public boolean forComputers() {
        return !SYSTEM.equals(this.kind) && !APP.equals(this.kind);
    }

    /** Whether a package manager installs this as a program, which is everything but the kinds of their own. */
    public boolean program() {
        return PROGRAM.equals(this.kind);
    }

    /** Whether this could be published as it stands, and what is wrong if not, in English, as data. */
    public List<String> problems() {
        return this.problemTexts().stream().map(Text::english).toList();
    }

    /**
     * Whether this could be published as it stands, and what is wrong if not, as the player reads it.
     *
     * <p>Every one of these is something the player can fix in the file in front of them, so the
     * complaint names the line they would fix.
     */
    public List<Text> problemTexts() {
        final List<Text> found = new ArrayList<>();
        if (!isPlainName(this.name)) {
            found.add(BAD_NAME.with("name", this.name));
        }
        if (!isVersion(this.version)) {
            found.add(BAD_VERSION.with("version", this.version));
        }
        if (this.entry.isBlank()) {
            found.add(NO_ENTRY.with("entry"));
        } else if (!runsAsEntry(this.entry)) {
            found.add(ENTRY_NOT_A_LISTING.with("entry", this.entry));
        } else if (!this.files.contains(this.entry)) {
            found.add(ENTRY_NOT_IN_FILES.with("files", this.entry));
        }
        if (!ICONS.contains(this.icon)) {
            found.add(BAD_ICON.with("icon", String.join(", ", ICONS), this.icon));
        }
        if (this.minRamMb < 1) {
            found.add(NO_RAM.with("ram"));
        }
        if (this.files.isEmpty()) {
            found.add(NO_FILES.with("files"));
        }
        return found;
    }

    /*
     * Whether a file can be what a package runs: a listing, a program built to an .exe or an .app, or one a studio
     * built for a Unix into its project's bin folder, which goes by its bare name.
     */
    private static boolean runsAsEntry(final String entry) {
        final String lower = entry.toLowerCase(Locale.ROOT);
        final String leaf = lower.substring(lower.lastIndexOf('/') + 1);
        return lower.endsWith(".asm") || lower.endsWith(".exe") || lower.endsWith(".app")
                || lower.startsWith("bin/") && !leaf.isEmpty() && leaf.indexOf('.') < 0;
    }

    /** Writes it back out, in the order a person would want to read it. */
    public String write() {
        final StringBuilder text = new StringBuilder();
        text.append("name: ").append(this.name).append('\n');
        text.append("version: ").append(this.version).append('\n');
        text.append("house: ").append(this.house).append('\n');
        text.append("entry: ").append(this.entry).append('\n');
        text.append("icon: ").append(this.icon).append('\n');
        text.append("ram: ").append(this.minRamMb).append('\n');
        if (!this.about.isBlank()) {
            text.append("about: ").append(this.about).append('\n');
        }
        if (!this.program()) {
            text.append("kind: ").append(this.kind).append('\n');
        }
        for (final String file : this.files) {
            text.append("file: ").append(file).append('\n');
        }
        return text.toString();
    }

    /**
     * Reads one.
     *
     * <p>A line it does not know is passed over rather than refused: a manifest written by a later
     * version should still install here, without its newer ideas, instead of failing to be read at all.
     */
    public static Manifest read(final String text) {
        final Map<String, String> said = new LinkedHashMap<>();
        final List<String> files = new ArrayList<>();
        for (final String raw : text.split("\n", -1)) {
            final String line = strip(raw);
            final int colon = line.indexOf(':');
            if (line.isEmpty() || colon < 0) {
                continue;
            }
            final String key = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
            final String value = line.substring(colon + 1).trim();
            if ("file".equals(key)) {
                if (!value.isEmpty() && !files.contains(value)) {
                    files.add(value);
                }
            } else {
                said.putIfAbsent(key, value);
            }
        }
        return new Manifest(said.getOrDefault("name", ""), said.getOrDefault("version", ""),
                said.getOrDefault("house", ""), said.getOrDefault("entry", ""),
                said.getOrDefault("icon", DEFAULT_ICON), whole(said.get("ram")), files,
                said.getOrDefault("about", ""), said.getOrDefault("kind", PROGRAM));
    }

    /** A manifest for a project that has just been started, whose program is the listing of its name. */
    public static Manifest fresh(final String name, final String house) {
        return fresh(name, house, name + ".asm");
    }

    /**
     * A manifest for a project that has just been started, whose program is {@code entry}: what a studio's build made,
     * bin/Release/Restock.exe, or a listing.
     */
    public static Manifest fresh(final String name, final String house, final String entry) {
        return new Manifest(name, "1.0.0", house, entry, DEFAULT_ICON, 1, List.of(entry), "");
    }

    /** The same, running {@code program} instead, which takes the place of the old one among its files. */
    public Manifest withEntry(final String program) {
        final List<String> kept = new ArrayList<>();
        kept.add(program);
        for (final String file : this.files) {
            if (!file.equals(this.entry) && !file.equals(program)) {
                kept.add(file);
            }
        }
        return new Manifest(this.name, this.version, this.house, program, this.icon, this.minRamMb, List.copyOf(kept),
                this.about, this.kind);
    }

    /** The same, with these files in it. */
    public Manifest with(final List<String> found) {
        return new Manifest(this.name, this.version, this.house, this.entry, this.icon, this.minRamMb,
                found, this.about, this.kind);
    }

    /** What the package is called on the shelf: its name and what it is a build of. */
    public String label() {
        return this.name + " " + this.version;
    }

    /** A line with its edges trimmed, or nothing when the whole line is a comment; a '#' inside a value stays. */
    private static String strip(final String line) {
        final String trimmed = line.trim();
        return trimmed.startsWith("#") ? "" : trimmed;
    }

    private static int whole(final String value) {
        try {
            return value == null ? 1 : Integer.parseInt(value.trim());
        } catch (final NumberFormatException notANumber) {
            return 0;
        }
    }

    /** Lowercase letters, digits and dashes: what fits a file name on any of the filesystems here. */
    private static boolean isPlainName(final String name) {
        if (name == null || name.isBlank() || name.length() > 32) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            final char c = name.charAt(i);
            if (!(c >= 'a' && c <= 'z') && !(c >= '0' && c <= '9') && c != '-') {
                return false;
            }
        }
        return true;
    }

    private static boolean isVersion(final String version) {
        if (version == null || version.isBlank()) {
            return false;
        }
        final String[] parts = version.split("\\.", -1);
        if (parts.length != 3) {
            return false;
        }
        for (final String part : parts) {
            if (part.isEmpty() || part.length() > 4) {
                return false;
            }
            for (int i = 0; i < part.length(); i++) {
                if (part.charAt(i) < '0' || part.charAt(i) > '9') {
                    return false;
                }
            }
        }
        return true;
    }
}
