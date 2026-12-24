/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.hardware.IsaSpec;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.sigma.pack.Manifest;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.listing.PackedListing;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * An app made by a player as it travels (computers/docs/design/wireless.md): a package for one family of systems, a
 * {@code .cab} for Frames Pocket, a {@code .qpa} for qOS, an {@code .apk} for Droidix, with what the app says it is,
 * its program and the pictures it shows. It is the package every program goes in, of its own kind, so a Mirror keeps
 * it and a player reads it as any other; an app published for three families is three packages of one name each.
 *
 * <p>Pure: no part of the game.
 *
 * @param family   the family it runs on
 * @param facts    what the app says it is
 * @param listing  its program, built for the processors of phones
 * @param pictures the pictures it shows, by their files' names
 */
public record AppPackage(MobileFamily family, AppFacts facts, String listing, Map<String, String> pictures) {

    /** The kind its manifest gives. */
    public static final String KIND = Manifest.APP;
    /** The file its program goes in, packed as the real packages keep theirs. */
    public static final String PROGRAM = "app.asm";
    /** The most a package is, in characters, since a computer keeps it as a file; and the most pictures it brings. */
    public static final int MOST_CHARS = StoredFile.MOST_CHARS;
    public static final int MOST_PICTURES = 16;
    /* The memory an app is given, in megabytes, which its manifest asks for as every package's does. */
    private static final int MEMORY = 16;
    /* The longest a package's name runs, its family's mark after it. */
    private static final int MOST_NAME = 32;
    /* What stands where the program would in the package of another mod's app, and the most such a package weighs. */
    private static final String BROUGHT = "brought ";
    private static final int MOST_BROUGHT = MOST_CHARS / 2;

    public AppPackage {
        final Map<String, String> kept = new LinkedHashMap<>();
        pictures.forEach((name, picture) -> {
            if (kept.size() < MOST_PICTURES && Packed.isSafeFileName(name)) {
                kept.put(name, picture);
            }
        });
        pictures = kept;
    }

    /**
     * The app in the package {@code text}, or none when it is no package, or not an app's. One that names another
     * mod's app where its program goes is none either: only that mod brings its own, never a file a player may write.
     */
    public static Optional<AppPackage> read(final String text) {
        return kept(text).filter(app -> app.brought().isEmpty());
    }

    /** The app in the package {@code text} a device keeps, another mod's among them, which the device had from it. */
    static Optional<AppPackage> kept(final String text) {
        final Packed packed = text == null || text.length() > MOST_CHARS ? null : Packed.read(text);
        if (packed == null || !KIND.equals(packed.manifest().kind()) || !packed.problems().isEmpty()) {
            return Optional.empty();
        }
        final MobileFamily family = familyOf(packed.manifest().name());
        final String listing = PackedListing.opened(packed.files().getOrDefault(PROGRAM, ""));
        if (family == null || listing.isEmpty() ||!packed.files().containsKey(AppFacts.FILE)) {
            return Optional.empty();
        }
        final Map<String, String> pictures = new LinkedHashMap<>(packed.files());
        pictures.remove(PROGRAM);
        pictures.remove(AppFacts.FILE);
        return Optional.of(new AppPackage(family, AppFacts.read(packed.files().get(AppFacts.FILE))
                .madeBy(packed.manifest().house()), listing, pictures));
    }

    /**
     * The package of an app another mod brings, which names the app where a player's holds its program, and weighs
     * {@code chars} on a device.
     */
    static AppPackage brought(final MobileFamily family, final AppFacts facts, final String id, final int chars) {
        final String named = BROUGHT + id + "\n";
        return new AppPackage(family, facts, named + ".".repeat(Math.max(0, Math.min(MOST_BROUGHT, chars)
                - named.length())), Map.of());
    }

    /** The app of another mod's it is, by its id, or empty for one a player made. */
    public Optional<String> brought() {
        return listing.startsWith(BROUGHT) ? Optional.of(listing.substring(BROUGHT.length()).lines().findFirst()
                .orElse("")) : Optional.empty();
    }

    /**
     * What the package goes by on a Mirror and on a device: the app's name and its family's mark; another mod's app
     * goes by its id.
     */
    public String id() {
        return brought().orElseGet(this::fileId);
    }

    /* The name its manifest gives, whose end says its family. */
    private String fileId() {
        final String mark = "-" + family.packageExtension();
        final String name = facts.plainName();
        return name.substring(0, Math.min(name.length(), MOST_NAME - mark.length())).replaceAll("-+$", "") + mark;
    }

    /** The same, made by {@code by} when it names no maker of its own: whoever published it. */
    public AppPackage madeBy(final String by) {
        return new AppPackage(family, facts.madeBy(by), listing, pictures);
    }

    /** How many characters its program and its pictures are. */
    public int chars() {
        return listing.length() + pictures.values().stream().mapToInt(String::length).sum();
    }

    /** What the package's file is called, as {@code OreFinder.apk}. */
    public static String fileName(final String project, final MobileFamily family) {
        return project + "." + family.packageExtension();
    }

    /** The package as a file, which {@link #read} reads back. */
    public String write() {
        final Map<String, String> files = new LinkedHashMap<>();
        files.put(PROGRAM, PackedListing.packed(listing));
        files.put(AppFacts.FILE, facts.write());
        files.putAll(pictures);
        final String version = facts.version().chars().filter(c -> c == '.').count() < 2 ? facts.version() + ".0"
                : facts.version();
        return new Packed(new Manifest(fileId(), version, facts.maker(), PROGRAM, Manifest.DEFAULT_ICON, MEMORY,
                List.copyOf(files.keySet()), facts.title(), KIND), files).write();
    }

    /** The build of its program a processor of {@code isa} runs, or none when it was built for none of its line. */
    public Optional<AsmProgram> buildFor(final IsaSpec isa) {
        final AsmReader reader = new AsmReader(listing);
        final List<AsmProgram> builds = new ArrayList<>(reader.readAll());
        if (reader.hasProblems()) {
            return Optional.empty();
        }
        return builds.stream().filter(build -> isa.id().equals(build.isa())).findFirst();
    }

    /** The family whose mark ends {@code id}, or null when none does. */
    private static MobileFamily familyOf(final String id) {
        for (final MobileFamily family : MobileFamily.values()) {
            if (id.endsWith("-" + family.packageExtension())) {
                return family;
            }
        }
        return null;
    }
}
