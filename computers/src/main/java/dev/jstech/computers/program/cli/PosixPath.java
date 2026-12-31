/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.UnixTree;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * The POSIX view over the computer's drives. Storage keeps the DOS model underneath (the system disk is
 * {@code C:}, further disks and media readers get the next letters), and this class maps a single rooted
 * tree onto it the way a Unix shell sees it:
 * <ul>
 *   <li>{@code /} is the root of the system disk, and {@code ~} is the user's home, which is where that system
 *       keeps it ({@code /home/player} on a Linux and FreeBSD, {@code /usr/player} on System V);</li>
 *   <li>every other drive is mounted by its letter under that system's mount point ({@code /media/d},
 *       {@code /mnt/d});</li>
 *   <li>relative paths, {@code .} and {@code ..} resolve against the current directory as usual.</li>
 * </ul>
 * Pure (no Minecraft types), so it is unit-tested; the command set converts every path argument through
 * {@link #toDos} and then reuses the same filesystem facade the DOS shell uses. The forms that name no tree are
 * the common one's, for what has no system to ask.
 */
public final class PosixPath {

    /** The drive whose root is {@code /}. */
    public static final char SYSTEM_DRIVE = 'C';
    /** The home directory segments under the root, on the common tree. */
    public static final List<String> HOME_SEGMENTS = UnixTree.HOME_AND_MEDIA.home();
    /** The mount point directory for the other drives, on the common tree. */
    public static final String MEDIA_ROOT = UnixTree.HOME_AND_MEDIA.mounts();
    /* A whole path as the drives write it: a letter, a colon and a stroke. */
    private static final Pattern ON_A_DRIVE = Pattern.compile("[A-Z]:\\\\.*");

    private PosixPath() {
    }

    /** The home directory as a location on the system drive. */
    public static DosPath.Location home() {
        return home(UnixTree.HOME_AND_MEDIA);
    }

    /** The home directory of a system that keeps that tree. */
    public static DosPath.Location home(final UnixTree tree) {
        return new DosPath.Location(SYSTEM_DRIVE, tree.home());
    }

    /**
     * A path typed at {@code computer}'s prompt, as its own file calls take one: on a Unix, {@code ~} and the folders
     * its other drives are mounted at are turned into what the drives understand, by the tree that system keeps; on any
     * other system it is the path as it was typed.
     *
     * <p>Every command, and the shell itself for the files a line reads and writes, takes a typed path through here, so
     * one path means one file whichever of them it is handed to.
     */
    public static String typed(final ICliComputer computer, final String path) {
        return computer.shellFamily() == ShellFamily.POSIX ? toDos(computer.tree(), plain(path)) : path;
    }

    /*
     * A path with a drive or a stroke of the other family in it, which here are letters like any other: the shell
     * takes the stroke off the letter after it, and what is left names something in this folder, never a drive. The
     * two strokes another machine's shared folder begins with are kept, for that is read before.
     */
    private static String plain(final String path) {
        if (path == null || NetPath.parse(path.trim()) != null) {
            return path;
        }
        final String said = path.replace("\\", "");
        return said.length() > 1 && said.charAt(1) == ':' ? "./" + said : said;
    }

    /**
     * Why a file call failed, in the call's own words, with a path of the line named as the player typed it and not as
     * the drive stores it: {@code ~/notes.txt}, never {@code C:\home\player\notes.txt}. A path the call made up itself,
     * the name a copy takes inside the folder it was sent to, is written as this system writes paths.
     *
     * @param message what the call answered
     * @param typed   the paths of the line, as they were typed, whichever of them the call was about
     */
    public static Text said(final ICliComputer computer, final Text message, final String... typed) {
        if (!(message instanceof Text.Translated translated)) {
            return message;
        }
        final boolean posix = computer.shellFamily() == ShellFamily.POSIX;
        // A Unix has a sentence of its own for nearly all of them, said after the path as it was typed.
        final Text why = posix && typed.length > 0 ? PosixWords.why(message) : null;
        if (why != null) {
            return CliTexts.SAID_BY.with(typed[0], why);
        }
        final Object[] args = translated.args().toArray();
        for (int i = 0; i < args.length; i++) {
            final String named = translated.args().get(i).english();
            if (posix && ON_A_DRIVE.matcher(named).matches()) {
                args[i] = render(computer.tree(), DosPath.resolve(DosPath.Location.root(SYSTEM_DRIVE), named));
            }
            for (final String path : typed) {
                if (!named.isEmpty() && named.equals(typed(computer, path))) {
                    args[i] = path;
                    break;
                }
            }
        }
        return translated.key().with(args);
    }

    /**
     * What the shell itself says when it cannot write the file an arrow names, or null when the folder it would stand
     * in is there: a shell makes no folder on the way to one, unlike the drives, which do for the programs' sake.
     *
     * @param named the file as it was typed
     */
    @Nullable
    public static Text noFolderFor(final ICliComputer computer, final String named) {
        return PosixWords.folderThere(computer, typed(computer, named)) ? null
                : shellSays(computer, CliTexts.NO_SUCH_FILE.with(named));
    }

    /** {@code words} with the name of the shell in front, as it opens what it says for itself. */
    public static Text shellSays(final ICliComputer computer, final Text words) {
        return CliTexts.SAID_BY.with(switch (computer.platform()) {
            case LINUX, UNIX -> "bash";
            case QUINCE -> "zsh";
            case OPENBSD -> "ksh";
            default -> "sh";
        }, words);
    }

    public static String toDos(final String input) {
        return toDos(UnixTree.HOME_AND_MEDIA, input);
    }

    /**
     * Converts a POSIX path argument into the DOS-form string {@link DosPath#resolve} understands. Absolute
     * paths become drive-qualified ({@code /x} is {@code C:\x}, {@code /media/d/x} is {@code D:\x}), a
     * leading {@code ~} expands to the home directory, and relative paths pass through unchanged (they are
     * resolved against the current directory, {@code .} and {@code ..} included).
     */
    public static String toDos(final UnixTree tree, final String input) {
        final String in = input == null ? "" : input.trim();
        if (in.isEmpty()) {
            return "";
        }
        final String home = SYSTEM_DRIVE + ":\\" + String.join("\\", tree.home());
        if (in.equals("~")) {
            return home;
        }
        if (in.startsWith("~/")) {
            return home + "\\" + in.substring(2);
        }
        // Another machine's shared folder: the same path a DOS shell writes with backslashes.
        final NetPath net = NetPath.parse(in);
        if (net != null) {
            return net.display();
        }
        if (!in.startsWith("/")) {
            return in;
        }
        final String rest = in.replaceFirst("^/+", "");
        final String mountPrefix = tree.mounts() + "/";
        if (rest.startsWith(mountPrefix)) {
            final String afterMount = rest.substring(mountPrefix.length());
            final int slash = afterMount.indexOf('/');
            final String mount = slash < 0 ? afterMount : afterMount.substring(0, slash);
            if (mount.length() == 1 && Character.isLetter(mount.charAt(0))) {
                final char drive = Character.toUpperCase(mount.charAt(0));
                final String tail = slash < 0 ? "" : afterMount.substring(slash + 1);
                return drive + ":\\" + tail.replace('/', '\\');
            }
        }
        return SYSTEM_DRIVE + ":\\" + rest.replace('/', '\\');
    }

    public static String render(final DosPath.Location location) {
        return render(UnixTree.HOME_AND_MEDIA, location);
    }

    /** Renders a location as an absolute POSIX path ({@code /}, {@code /home/player/docs}, {@code /media/d/x}). */
    public static String render(final UnixTree tree, final DosPath.Location location) {
        final String joined = String.join("/", location.segments());
        if (location.drive() == SYSTEM_DRIVE) {
            return "/" + joined;
        }
        final String letter = Character.toString(location.drive()).toLowerCase(Locale.ROOT);
        final String mount = "/" + tree.mounts() + "/" + letter;
        return joined.isEmpty() ? mount : mount + "/" + joined;
    }

    public static String renderForPrompt(final DosPath.Location location) {
        return renderForPrompt(UnixTree.HOME_AND_MEDIA, location);
    }

    /** Renders a location for the prompt, abbreviating the home directory to {@code ~}. */
    public static String renderForPrompt(final UnixTree tree, final DosPath.Location location) {
        final List<String> home = tree.home();
        if (location.drive() == SYSTEM_DRIVE && startsWith(location.segments(), home)) {
            final List<String> rest = location.segments().subList(home.size(), location.segments().size());
            return rest.isEmpty() ? "~" : "~/" + String.join("/", rest);
        }
        return render(tree, location);
    }

    private static boolean startsWith(final List<String> segments, final List<String> home) {
        if (segments.size() < home.size()) {
            return false;
        }
        for (int i = 0; i < home.size(); i++) {
            if (!segments.get(i).equalsIgnoreCase(home.get(i))) {
                return false;
            }
        }
        return true;
    }
}
