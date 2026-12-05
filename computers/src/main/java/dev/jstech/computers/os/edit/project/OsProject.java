/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.edit.project;

import dev.jstech.computers.vm.system.SystemApi;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What a system built of parts says of itself, in the {@code .osproj} file beside its parts
 * (computers/docs/design/player-systems.md): its name, version and author, the era and instruction set it is for, the
 * memory it asks for, and the file system it keeps, its own or the mod's {@code fs_fat}.
 *
 * <p>Written one {@code key=value} a line; a line starting {@code #} or {@code [} says nothing, and a key left out
 * keeps its default.
 *
 * @param name       what it is called, as the machine lists it
 * @param version    its version, as its image is named
 * @param author     who wrote it
 * @param era        the era it is for, as a system names one
 * @param isa        the instruction set it is built for, as a system names one
 * @param memoryMb   the memory it asks for
 * @param fileSystem the file system it keeps: the mod's {@code fs_fat}, or {@code own} for the one in its fs part
 */
@TextHolder
public record OsProject(String name, String version, String author, String era, String isa, int memoryMb,
                        String fileSystem) {

    /** The extension of the file, beside the parts it names. */
    public static final String EXTENSION = "osproj";
    /** The mod's file system library a system may keep instead of writing its own. */
    public static final String FS_FAT = "fs_fat";
    public static final String OWN = "own";

    /* What the file may say where it says nothing a system may. */
    private static final TextKey NOTHING = TextKey.of("jsc.os_project.nothing", "nothing");
    private static final TextKey A_NAME = TextKey.of("jsc.os_project.a_name", "a name");
    private static final TextKey MEGABYTES = TextKey.of("jsc.os_project.megabytes", "a number of megabytes");

    /** One value the file gives that is not one it may: the key, what it says, and what it may say. */
    public record Problem(String key, Object value, Object choices) {
    }

    /** Reads the file's text; what it leaves out is the default for a system of the Standard era. */
    public static OsProject read(final String text) {
        String name = "";
        String version = "1.0";
        String author = "";
        String era = "Standard";
        String isa = "X86_64";
        String memory = "64";
        String fileSystem = FS_FAT;
        for (final String raw : text.split("\n")) {
            final String line = raw.strip();
            final int equals = line.indexOf('=');
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("[") || equals < 0) {
                continue;
            }
            final String value = line.substring(equals + 1).strip();
            switch (line.substring(0, equals).strip().toLowerCase(Locale.ROOT)) {
                case "name" -> name = value;
                case "version" -> version = value;
                case "author" -> author = value;
                case "era" -> era = value;
                case "isa" -> isa = value;
                case "memory" -> memory = value;
                case "fs" -> fileSystem = value;
                default -> { }
            }
        }
        return new OsProject(name, version, author, era, isa, wholeOrZero(memory), fileSystem);
    }

    /** The file's text, as a new system's project starts. */
    public String write() {
        return "[system]\nname=" + this.name + "\nversion=" + this.version + "\nauthor=" + this.author + "\nera="
                + this.era + "\nisa=" + this.isa + "\nmemory=" + this.memoryMb + "\nfs=" + this.fileSystem + "\n";
    }

    /** What the file says that a system may not: an era or instruction set there is none of, no memory, no name. */
    public List<Problem> problems() {
        final List<Problem> out = new ArrayList<>();
        if (this.name.isBlank()) {
            out.add(new Problem("name", NOTHING.text(), A_NAME.text()));
        }
        if (!SystemApi.ERAS.contains(this.era)) {
            out.add(new Problem("era", this.era, String.join(", ", SystemApi.ERAS)));
        }
        if (!SystemApi.ISAS.contains(this.isa)) {
            out.add(new Problem("isa", this.isa, String.join(", ", SystemApi.ISAS)));
        }
        if (this.memoryMb <= 0) {
            out.add(new Problem("memory", String.valueOf(this.memoryMb), MEGABYTES.text()));
        }
        if (!FS_FAT.equals(this.fileSystem) && !OWN.equals(this.fileSystem)) {
            out.add(new Problem("fs", this.fileSystem, FS_FAT + ", " + OWN));
        }
        return out;
    }

    private static int wholeOrZero(final String text) {
        try {
            return Integer.parseInt(text);
        } catch (final NumberFormatException notOne) {
            return 0;
        }
    }
}
