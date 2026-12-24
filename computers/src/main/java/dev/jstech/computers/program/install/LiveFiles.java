/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * The files an installation by hand touches, and where the session is standing among them.
 *
 * <p>Not a filesystem: the few files a person really reads or writes while installing by hand, so that what
 * the steps wrote is what reading them shows, and what somebody wrote into the build options is what the
 * compile afterwards reads. What the medium carries, its guide and the files of its disc, is put here when the
 * session starts and is never saved, since it belongs to the medium and not to the installation.
 *
 * <p>Inside the new system a path is that system's own. {@code /etc/fstab} typed in there is the file the
 * step outside wrote under the mount point, because that is the same file seen from inside. It is the one
 * thing about a chroot that has to be true for any of the rest to make sense.
 */
@TextHolder
final class LiveFiles {

    private final Map<String, String> files = new LinkedHashMap<>();
    private final Set<String> dirs = new LinkedHashSet<>();
    /** What is the medium's own among them, its guide and its disc's files and folders, which is never saved. */
    private final Set<String> medium = new HashSet<>();

    /** Where the disk being installed onto hangs while the session is outside it. */
    private final String root;
    private String cwd = HOME;
    private boolean inside;

    /** Where a live session starts, and what its prompt writes as a tilde. */
    static final String HOME = "/root";

    /** The guide the medium carries. */
    private static final String GUIDE = HOME + "/install.txt";
    /** A block of the live system's disk, which ls and du count in, as ext4 gives them. */
    private static final long BLOCK = 4096L;
    private static final long KIB = 1024L;

    /*
     * The most text the files the session writes hold together. The session is kept in the machine's save, and
     * without a ceiling a line like cat f >> f, run again and again, doubles it every time.
     */
    static final int MOST_CHARS = 131_072;
    /*
     * The most files and folders the session makes, a ceiling of their own: an empty file and a folder hold no text,
     * and every one of them is written with each save and gone through by each ls -l and du.
     */
    static final int MOST_NAMES = 1_024;

    /*
     * What the shell and its tools say when a path is wrong. The tool's name and the path go in front as data,
     * the way the tools print them; only what went wrong is a sentence.
     */
    private static final TextKey CANNOT_ACCESS = TextKey.of("jsc.install.live_files.cannot_access",
            "ls: cannot access '%s': No such file or directory");
    private static final TextKey NO_SUCH_FILE = TextKey.of("jsc.install.live_files.no_such_file",
            "%s: No such file or directory");
    private static final TextKey IS_A_DIRECTORY = TextKey.of("jsc.install.live_files.is_a_directory",
            "%s: Is a directory");
    private static final TextKey NOT_A_DIRECTORY = TextKey.of("jsc.install.live_files.not_a_directory",
            "%s: Not a directory");
    private static final TextKey MKDIR_FILE_EXISTS = TextKey.of("jsc.install.live_files.mkdir_file_exists",
            "mkdir: cannot create directory '%s': File exists");
    private static final TextKey MKDIR_NOT_A_DIRECTORY = TextKey.of("jsc.install.live_files.mkdir_not_a_directory",
            "mkdir: cannot create directory '%s': Not a directory");
    private static final TextKey MKDIR_NO_SPACE = TextKey.of("jsc.install.live_files.mkdir_no_space",
            "mkdir: cannot create directory '%s': No space left on device");
    private static final TextKey USAGE = TextKey.of("jsc.install.live_files.usage", "Usage: %s <file>");
    private static final TextKey SYNTAX_ERROR = TextKey.of("jsc.install.live_files.syntax_error",
            "bash: syntax error near unexpected token `newline'");
    private static final TextKey NO_SPACE = TextKey.of("jsc.install.live_files.no_space",
            "%s: No space left on device");

    /**
     * @param root  where the new system's disk is mounted, which is this distribution's own choice of place
     * @param guide the walkthrough the medium carries in the root user's home
     */
    LiveFiles(final String root, final String guide) {
        this.root = root;
        this.dirs.add("/");
        this.dirs.add(HOME);
        this.dirs.add("/mnt");
        this.dirs.add(root);
        this.files.put(GUIDE, guide);
        this.medium.add(GUIDE);
    }

    /** Puts a file of the medium's disc where the disc is mounted, {@code folder} the mount or a folder of it. */
    void onTheDisc(final String mount, final String folder, final String name) {
        this.dirs.add(mount);
        this.dirs.add(folder);
        this.files.put(folder + "/" + name, "");
        this.medium.addAll(List.of(mount, folder, folder + "/" + name));
    }

    String root() {
        return this.root;
    }

    /** Where the session is standing, as somebody standing there would write it. */
    String cwd() {
        return this.cwd;
    }

    /** Where the session is standing as the prompt writes it, the root user's home being a tilde. */
    String cwdForPrompt() {
        return HOME.equals(this.cwd) ? "~" : this.cwd;
    }

    boolean inside() {
        return this.inside;
    }

    /** Steps into the new system, which drops the session at its root. */
    void enter() {
        this.inside = true;
        this.cwd = "/";
    }

    /** Steps back out onto the medium, where the session was standing before it went in. */
    void leave() {
        this.inside = false;
        this.cwd = HOME;
    }

    /** The whole path something typed names, from wherever the session is standing. */
    String resolve(final String typed) {
        final String path = typed.isEmpty() ? this.cwd : typed;
        final String whole = path.startsWith("/") ? path : (this.cwd.equals("/") ? "" : this.cwd) + "/" + path;
        final String tidy = tidy(whole);
        return this.inside ? tidy(this.root + tidy) : tidy;
    }

    /** How a whole path reads back to somebody standing where the session is. */
    String asTyped(final String whole) {
        if (!this.inside) {
            return whole;
        }
        return whole.equals(this.root) ? "/"
                : whole.startsWith(this.root + "/") ? whole.substring(this.root.length()) : whole;
    }

    /** A path inside the new system by its own name there, wherever the session is standing. */
    String inNewSystem(final String path) {
        return this.root + path;
    }

    boolean isFile(final String whole) {
        return this.files.containsKey(whole);
    }

    boolean isDir(final String whole) {
        return this.dirs.contains(whole);
    }

    /** Whether the place at that whole path is the medium's own, its disc's mount or what is on it. */
    boolean isMediums(final String whole) {
        return this.medium.contains(whole);
    }

    /** Takes away all there is in the new system, as a filesystem made again on its disk does. */
    void emptyNewSystem() {
        final String under = this.root + "/";
        this.files.keySet().removeIf(file -> file.startsWith(under) && !this.medium.contains(file));
        this.dirs.removeIf(dir -> dir.startsWith(under) && !this.medium.contains(dir));
    }

    /** What a file holds, or null when there is no such file. */
    String read(final String whole) {
        return this.files.get(whole);
    }

    /**
     * Writes a file, making the directories above it. A file standing where one of them goes makes way: what a player
     * types is refused there first ({@link #underAFile}), and what a step lays down is the system's.
     */
    void write(final String whole, final String content) {
        this.files.put(whole, content);
        this.dirsAbove(whole);
        this.dirs.add("/");
    }

    /** Whether one of the places above that path is a file, under which there can be nothing. */
    boolean underAFile(final String whole) {
        String at = whole;
        while (at.lastIndexOf('/') > 0) {
            at = at.substring(0, at.lastIndexOf('/'));
            if (this.files.containsKey(at)) {
                return true;
            }
        }
        return false;
    }

    /** Whether that content, written at that path, keeps the session's files within what the session holds. */
    boolean roomFor(final String whole, final String content) {
        if (!this.namesFit(whole)) {
            return false;
        }
        long total = content.length();
        for (final Map.Entry<String, String> file : this.files.entrySet()) {
            if (!file.getKey().equals(whole) && !this.medium.contains(file.getKey())) {
                total += file.getValue().length();
            }
        }
        return total <= MOST_CHARS;
    }

    /** Makes a directory and those above it, as a step of the installation lays it down: a file there makes way. */
    void makeDir(final String whole) {
        this.files.remove(whole);
        this.dirs.add(whole);
        this.dirsAbove(whole);
    }

    /**
     * {@code mkdir} of one place, the directories above it with it: refused over a file, under one, and once the
     * session holds as many names as it does.
     */
    LiveTurn mkdir(final String typed) {
        final String whole = this.resolve(typed);
        if (this.files.containsKey(whole)) {
            return LiveTurn.refused(MKDIR_FILE_EXISTS.with(typed));
        }
        if (this.underAFile(whole)) {
            return LiveTurn.refused(MKDIR_NOT_A_DIRECTORY.with(typed));
        }
        if (!this.namesFit(whole)) {
            return LiveTurn.refused(MKDIR_NO_SPACE.with(typed));
        }
        this.makeDir(whole);
        return LiveTurn.silent();
    }

    /** The names standing right inside the directory at that whole path, in order; none for a place that is not one. */
    SortedSet<String> namesIn(final String whole) {
        final SortedSet<String> here = new TreeSet<>();
        final String prefix = whole.equals("/") ? "/" : whole + "/";
        for (final String dir : this.dirs) {
            if (dir.startsWith(prefix) && !dir.equals(whole)) {
                here.add(firstStep(dir.substring(prefix.length())));
            }
        }
        for (final String file : this.files.keySet()) {
            if (file.startsWith(prefix)) {
                here.add(firstStep(file.substring(prefix.length())));
            }
        }
        return here;
    }

    LiveTurn ls(final String arg) {
        return ls(arg.isEmpty() ? List.of() : List.of(arg));
    }

    /**
     * {@code ls} with what was typed after it: its options anywhere, as letters run together or apart ({@code -l}
     * the long listing, {@code -h} sizes a person reads, {@code -a} the names starting with a dot, which a live
     * session has none of), and the one place to list.
     */
    LiveTurn ls(final List<String> args) {
        final String flags = flags(args);
        final String arg = operand(args);
        final boolean longFormat = flags.indexOf('l') >= 0;
        final boolean human = flags.indexOf('h') >= 0;
        final String whole = this.resolve(arg);
        if (this.files.containsKey(whole)) {
            return LiveTurn.said(longFormat ? longLine(whole, human) : this.asTyped(whole));
        }
        if (!this.dirs.contains(whole)) {
            return LiveTurn.refused(CANNOT_ACCESS.with(arg.isEmpty() ? this.asTyped(this.cwd) : arg));
        }
        final SortedSet<String> here = this.namesIn(whole);
        final String prefix = whole.equals("/") ? "/" : whole + "/";
        if (!longFormat) {
            return here.isEmpty() ? LiveTurn.silent() : LiveTurn.said(String.join("  ", here));
        }
        // As GNU ls -l lists them: the blocks used first, then one line each.
        final List<String> lines = new ArrayList<>();
        long blocks = 0L;
        for (final String name : here) {
            final String path = prefix + name;
            blocks += kibUsed(path);
            lines.add(this.files.containsKey(path) ? longLine(path, human).replace(this.asTyped(path), name)
                    : dirLine(name, human));
        }
        lines.addFirst("total " + (human ? humanSize(blocks * KIB) : Long.toString(blocks)));
        return LiveTurn.said(lines.toArray(String[]::new));
    }

    /**
     * {@code du}: what each directory under the place holds, deepest first and the place itself last, in kibibytes
     * or ({@code -h}) sizes a person reads; {@code -s} the place alone.
     */
    LiveTurn du(final List<String> args) {
        final String flags = flags(args);
        final String arg = operand(args);
        final boolean human = flags.indexOf('h') >= 0;
        final String whole = this.resolve(arg.isEmpty() ? "." : arg);
        final String shown = arg.isEmpty() ? "." : arg;
        if (!this.dirs.contains(whole) && !this.files.containsKey(whole)) {
            return LiveTurn.refused(CANNOT_ACCESS.with(shown));
        }
        final List<String> lines = new ArrayList<>();
        if (flags.indexOf('s') < 0 && this.dirs.contains(whole)) {
            final String prefix = whole.equals("/") ? "/" : whole + "/";
            final SortedSet<String> under = new TreeSet<>(Comparator.reverseOrder());
            for (final String dir : this.dirs) {
                if (dir.startsWith(prefix) && !dir.equals(whole)) {
                    under.add(dir);
                }
            }
            for (final String dir : under) {
                final long kib = kibUsed(dir);
                lines.add((human ? humanSize(kib * KIB) : Long.toString(kib)) + "\t" + shown
                        + (shown.endsWith("/") ? "" : "/") + dir.substring(prefix.length()));
            }
        }
        final long kib = kibUsed(whole);
        lines.add((human ? humanSize(kib * KIB) : Long.toString(kib)) + "\t" + shown);
        return LiveTurn.said(lines.toArray(String[]::new));
    }

    /* The options typed, every letter after a dash run together; a lone dash or a path is no option. */
    private static String flags(final List<String> args) {
        final StringBuilder letters = new StringBuilder();
        for (final String arg : args) {
            if (arg.length() > 1 && arg.startsWith("-")) {
                letters.append(arg, 1, arg.length());
            }
        }
        return letters.toString();
    }

    /* The first thing typed that is not an option, empty for none. */
    private static String operand(final List<String> args) {
        for (final String arg : args) {
            if (!(arg.length() > 1 && arg.startsWith("-"))) {
                return arg;
            }
        }
        return "";
    }

    /* A file's line of ls -l: its mode, one link, root's, its size and its name. */
    private String longLine(final String path, final boolean human) {
        final long size = this.files.get(path).getBytes(StandardCharsets.UTF_8).length;
        return "-rw-r--r-- 1 root root " + (human ? humanSize(size) : Long.toString(size)) + " "
                + this.asTyped(path);
    }

    /* A directory's line of ls -l, a directory taking one block. */
    private static String dirLine(final String name, final boolean human) {
        return "drwxr-xr-x 2 root root " + (human ? humanSize(BLOCK) : Long.toString(BLOCK)) + " " + name;
    }

    /* What a file or a directory and all under it take on the disk, in kibibytes: whole blocks, as ext4 gives. */
    private long kibUsed(final String path) {
        if (this.files.containsKey(path)) {
            return blocksOf(this.files.get(path)) * (BLOCK / KIB);
        }
        final String prefix = path.equals("/") ? "/" : path + "/";
        long kib = BLOCK / KIB;
        for (final String dir : this.dirs) {
            if (dir.startsWith(prefix) && !dir.equals(path)) {
                kib += BLOCK / KIB;
            }
        }
        for (final Map.Entry<String, String> file : this.files.entrySet()) {
            if (file.getKey().startsWith(prefix)) {
                kib += blocksOf(file.getValue()) * (BLOCK / KIB);
            }
        }
        return kib;
    }

    private static long blocksOf(final String content) {
        final long size = content.getBytes(StandardCharsets.UTF_8).length;
        return Math.max(1L, (size + BLOCK - 1) / BLOCK);
    }

    /* A size as -h gives it: bytes, then K, M and G with one decimal below ten. */
    private static String humanSize(final long bytes) {
        if (bytes < KIB) {
            return Long.toString(bytes);
        }
        final String[] units = {"K", "M", "G", "T"};
        double value = bytes;
        int unit = -1;
        while (value >= KIB && unit < units.length - 1) {
            value /= KIB;
            unit++;
        }
        return (value < 10 ? String.format(Locale.ROOT, "%.1f", value) : Long.toString(Math.round(value)))
                + units[unit];
    }

    LiveTurn cat(final String arg, final boolean paged) {
        if (arg.isEmpty()) {
            return LiveTurn.refused(USAGE.with(paged ? "less" : "cat"));
        }
        final String whole = this.resolve(arg);
        if (this.dirs.contains(whole)) {
            return LiveTurn.refused(IS_A_DIRECTORY.with("cat: " + arg));
        }
        final String content = this.files.get(whole);
        if (content == null) {
            return LiveTurn.refused(NO_SUCH_FILE.with(paged ? arg : "cat: " + arg));
        }
        final List<String> out = new ArrayList<>(List.of(content.split("\n", -1)));
        if (paged) {
            // The pager has nowhere to page to on a screen this size, so it says what a pager says at the end.
            out.add("(END)");
        }
        return LiveTurn.said(out.toArray(String[]::new));
    }

    LiveTurn cd(final String arg) {
        final String whole = this.resolve(arg.isEmpty() ? HOME : arg);
        if (this.files.containsKey(whole)) {
            return LiveTurn.refused(NOT_A_DIRECTORY.with("cd: " + arg));
        }
        if (!this.dirs.contains(whole)) {
            return LiveTurn.refused(NO_SUCH_FILE.with("cd: " + arg));
        }
        this.cwd = this.asTyped(whole);
        return LiveTurn.silent();
    }

    /**
     * Says something, or puts it in a file.
     *
     * <p>How a line of configuration gets written without an editor, which is what anybody in a hurry does:
     * {@code echo 'MAKEOPTS="-j4"' >> /etc/portage/make.conf}.
     */
    LiveTurn echo(final String line) {
        final String said = line.length() > 4 ? line.substring(4).trim() : "";
        final int append = said.lastIndexOf(">>");
        final int over = append >= 0 ? -1 : said.lastIndexOf('>');
        if (append < 0 && over < 0) {
            return LiveTurn.said(unquote(said));
        }
        final int at = append >= 0 ? append : over;
        return this.putInto(said.substring(at + (append >= 0 ? 2 : 1)).trim(),
                unquote(said.substring(0, at).trim()), append >= 0);
    }

    /**
     * Puts what a tool said into a file instead of on the glass, when the line sent it there with {@code >} or
     * {@code >>} the way a shell does. A line that sent it nowhere, a tool that refused and a tool left running
     * are all handed back as they came.
     *
     * <p>This is how a table written by hand gets a filesystem's identifier into it without anybody copying
     * thirty-six characters off the glass: {@code blkid >> /etc/fstab}, and the editor to cut the line down.
     */
    LiveTurn redirected(final String line, final LiveTurn turn) {
        final int append = line.lastIndexOf(">>");
        final int over = append >= 0 ? -1 : line.lastIndexOf('>');
        if ((append < 0 && over < 0) || !turn.ok() || turn.tool() != null) {
            return turn;
        }
        return this.putInto(line.substring(append >= 0 ? append + 2 : over + 1).trim(), turn.text(), append >= 0);
    }

    /** Writes text to the file a redirection named, after what is there or over it. */
    private LiveTurn putInto(final String target, final String text, final boolean after) {
        if (target.isEmpty()) {
            return LiveTurn.refused(SYNTAX_ERROR.text());
        }
        final String whole = this.resolve(target);
        if (this.dirs.contains(whole)) {
            return LiveTurn.refused(IS_A_DIRECTORY.with("bash: " + target));
        }
        if (this.underAFile(whole)) {
            return LiveTurn.refused(NOT_A_DIRECTORY.with("bash: " + target));
        }
        final String had = after ? this.files.get(whole) : null;
        final String content = had == null || had.isEmpty() ? text : had + "\n" + text;
        if (!this.roomFor(whole, content)) {
            return LiveTurn.refused(NO_SPACE.with("bash: " + target));
        }
        this.write(whole, content);
        return LiveTurn.silent();
    }

    /** Writes down everything the installation made, a named line each, into what the state is saved as. */
    void save(final LiveSaved out) {
        out.put("cwd", this.cwd);
        out.put("inside", this.inside);
        for (final String dir : this.dirs) {
            if (!this.medium.contains(dir)) {
                out.put("dir:" + dir, "1");
            }
        }
        for (final Map.Entry<String, String> file : this.files.entrySet()) {
            if (!this.medium.contains(file.getKey())) {
                out.put("file:" + file.getKey(), file.getValue());
            }
        }
    }

    void load(final LiveSaved saved) {
        this.cwd = saved.value("cwd", HOME);
        this.inside = saved.flag("inside");
        for (final Map.Entry<String, String> line : saved.all().entrySet()) {
            if (line.getKey().startsWith("dir:")) {
                this.dirs.add(line.getKey().substring(4));
            } else if (line.getKey().startsWith("file:")) {
                this.files.put(line.getKey().substring(5), line.getValue());
            }
        }
    }

    /** The directories above that path, each made, a file standing in the place of one gone from it. */
    private void dirsAbove(final String whole) {
        String at = whole;
        while (at.lastIndexOf('/') > 0) {
            at = at.substring(0, at.lastIndexOf('/'));
            this.files.remove(at);
            this.dirs.add(at);
        }
    }

    /** Whether the names that path adds, its own and those of the places above it, are within what is kept. */
    private boolean namesFit(final String whole) {
        int added = 0;
        String at = whole;
        while (at.length() > 1) {
            if (!this.files.containsKey(at) && !this.dirs.contains(at)) {
                added++;
            }
            at = at.substring(0, at.lastIndexOf('/'));
        }
        return added == 0 || this.files.size() + this.dirs.size() - this.medium.size() + added <= MOST_NAMES;
    }

    /** A path with its dots resolved and its trailing slash gone, so two ways of writing one agree. */
    private static String tidy(final String path) {
        final Deque<String> parts = new ArrayDeque<>();
        for (final String part : path.split("/")) {
            if (part.isEmpty() || part.equals(".")) {
                continue;
            }
            if (part.equals("..")) {
                parts.pollLast();
                continue;
            }
            parts.addLast(part);
        }
        return parts.isEmpty() ? "/" : "/" + String.join("/", parts);
    }

    /** The first step of a path under a directory, which is what that directory lists. */
    private static String firstStep(final String rest) {
        final int slash = rest.indexOf('/');
        return slash < 0 ? rest : rest.substring(0, slash);
    }

    private static String unquote(final String text) {
        if (text.length() >= 2) {
            final char first = text.charAt(0);
            if ((first == '\'' || first == '"') && text.charAt(text.length() - 1) == first) {
                return text.substring(1, text.length() - 1);
            }
        }
        return text;
    }
}
