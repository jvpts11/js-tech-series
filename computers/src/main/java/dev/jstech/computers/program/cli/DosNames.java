/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.fs.StoredFile;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.jetbrains.annotations.Nullable;

/**
 * The names a DOS family prompt puts between per cent signs, and what each stands for: whatever the player set, and
 * the ones the machine answers for out of what it is.
 *
 * <p>A name is looked up only when a line writes it, since one of them, {@code %PATH%}, is read from the disk. A name
 * nothing stands for stays in the line as it was typed, per cent signs and all, as it does at a real prompt: a line of
 * a program written with {@code echo} keeps its {@code %d}.
 */
public final class DosNames {

    /* The longest a line comes out with its names filled in, as many letters as a file holds. */
    private static final int MOST_LETTERS = StoredFile.MOST_CHARS;
    /* What each processor's instruction set is called on this family, which never took the makers' names for them. */
    private static final Map<String, String> PROCESSORS = Map.of("x86", "x86", "x86_64", "AMD64", "x86_64_apx",
            "AMD64", "ia_64", "IA64", "arm64", "ARM64", "armv9", "ARM64", "arm32", "ARM", "powerpc", "PPC");
    private static final String USER = "player";
    /* The names the machine answers for that a list of them shows; %CD% and %ERRORLEVEL% are never in one. */
    private static final List<String> ANSWERED = List.of("COMPUTERNAME", "HOMEDRIVE", "HOMEPATH",
            "NUMBER_OF_PROCESSORS", "OS", "PATH", "PROCESSOR_ARCHITECTURE", "PROGRAMFILES", "PROGRAMFILES(X86)",
            "SYSTEMDRIVE", "SYSTEMROOT", "TEMP", "TMP", "USERDOMAIN", "USERNAME", "USERPROFILE", "WINDIR");

    private DosNames() {
    }

    /** The line with every name in it that stands for something put in, and the rest as it was typed. */
    public static String expand(final String line, final ICliComputer computer) {
        int open = line.indexOf('%');
        if (open < 0) {
            return line;
        }
        final StringBuilder out = new StringBuilder(line.length());
        int at = 0;
        while (open >= 0 && out.length() < MOST_LETTERS) {
            final int close = line.indexOf('%', open + 1);
            if (close < 0) {
                break;
            }
            final String value = close == open + 1 ? null : standsFor(line.substring(open + 1, close), computer);
            if (value == null) {
                // The second sign may open a name of its own: only the first is known to be a letter like any other.
                out.append(line, at, close);
                at = close;
                open = close;
            } else {
                out.append(line, at, open).append(value);
                at = close + 1;
                open = line.indexOf('%', at);
            }
        }
        out.append(line.substring(at));
        return out.length() > MOST_LETTERS ? out.substring(0, MOST_LETTERS) : out.toString();
    }

    /** What {@code name} stands for here, whatever its letters' case, or null when nothing does. */
    @Nullable
    static String standsFor(final String name, final ICliComputer computer) {
        final String given = given(name, computer);
        if (given != null) {
            return given;
        }
        final boolean frames = computer.platform() == Platform.FRAMES;
        return switch (name.toUpperCase(Locale.ROOT)) {
            case "HOSTNAME", "COMPUTERNAME" -> computer.hostname();
            case "USER", "USERNAME" -> USER;
            case "OS" -> computer.platform().label();
            case "CD" -> computer.currentLocation().dosPath();
            case "ERRORLEVEL" -> String.valueOf(computer.exitStatus());
            case "PATH" -> ByNameProgram.defaultPath(computer);
            case "PROCESSOR_ARCHITECTURE" -> frames ? processor(computer) : null;
            case "NUMBER_OF_PROCESSORS" -> frames ? String.valueOf(computer.cores()) : null;
            case "WINDIR" -> frames ? "C:\\" + FramesTree.SYSTEM : null;
            case "TEMP", "TMP" -> frames ? home(computer) : null;
            // The rest came with the systems that have a person's folder, from Frames XP on.
            default -> frames && computer.osEdition() > 1 ? newer(name.toUpperCase(Locale.ROOT), computer) : null;
        };
    }

    private static String newer(final String name, final ICliComputer computer) {
        return switch (name) {
            case "SYSTEMDRIVE", "HOMEDRIVE" -> "C:";
            case "SYSTEMROOT" -> "C:\\" + FramesTree.SYSTEM;
            case "USERPROFILE" -> home(computer);
            case "HOMEPATH" -> home(computer).substring(2);
            case "USERDOMAIN" -> computer.hostname().toUpperCase(Locale.ROOT);
            case "PROGRAMFILES" -> "C:\\" + FramesTree.PROGRAM_FILES;
            case "PROGRAMFILES(X86)" -> FramesTree.ofRank(computer.osEdition()).hasOlderProgramFiles()
                    ? "C:\\" + FramesTree.PROGRAM_FILES_X86 : null;
            default -> null;
        };
    }

    /** The folder of whoever sits at the machine, whole: {@code C:\Users\Public} from Frames 7 on. */
    static String home(final ICliComputer computer) {
        return "C:\\" + FramesTree.ofRank(computer.osEdition()).home().replace('/', '\\');
    }

    /** Every name the machine answers for, with what the player set over it, as {@code set} lists them. */
    static Map<String, String> environment(final ICliComputer computer) {
        final Map<String, String> out = new TreeMap<>();
        for (final String name : ANSWERED) {
            final String value = standsFor(name, computer);
            if (value != null) {
                out.put(name, value);
            }
        }
        out.putAll(computer.shellVariables());
        return out;
    }

    /** What the player gave {@code name} to stand for, whatever its letters' case, or null when they never did. */
    @Nullable
    static String given(final String name, final ICliComputer computer) {
        for (final Map.Entry<String, String> set : computer.shellVariables().entrySet()) {
            if (set.getKey().equalsIgnoreCase(name)) {
                return set.getValue();
            }
        }
        return null;
    }

    /** What this family calls the kind of processor the machine runs. */
    static String processor(final ICliComputer computer) {
        return PROCESSORS.getOrDefault(computer.processorIsa(), computer.processorBits() >= 64 ? "AMD64" : "x86");
    }
}
