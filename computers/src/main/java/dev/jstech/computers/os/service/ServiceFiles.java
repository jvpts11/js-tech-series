/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * How each system writes a service down, read into a {@link ServiceUnit} (computers/docs/design/internet.md): a systemd
 * unit file on Linux, a script of OpenRC's on Gentoo, an rc.d script and its line in rc.conf on the BSDs, and the words
 * {@code sc create} takes on Frames. Pure text in, a service out; nothing here touches a machine.
 */
public final class ServiceFiles {

    /** Where a Linux system keeps the units its administrator wrote. */
    public static final String SYSTEMD_DIR = "/etc/systemd/system/";
    /** Where OpenRC, Gentoo's init, keeps the scripts of its services. */
    public static final String INIT_DIR = "/etc/init.d/";
    /** Where FreeBSD keeps the rc.d scripts of what was installed on it. */
    public static final String FREEBSD_RC_DIR = "/usr/local/etc/rc.d/";
    /** Where NetBSD and OpenBSD keep their rc.d scripts. */
    public static final String RC_DIR = "/etc/rc.d/";
    /** The BSDs' file of what starts with the system. */
    public static final String RC_CONF = "/etc/rc.conf";
    /** OpenBSD's local part of it, where rcctl writes. */
    public static final String RC_CONF_LOCAL = "/etc/rc.conf.local";
    /** A unit file's name ends in this. */
    public static final String UNIT_SUFFIX = ".service";
    /** How long systemd waits before starting a fallen service again when its unit says nothing: 100 ms. */
    public static final int SYSTEMD_RESTART_TICKS = 2;
    /** How long FreeBSD's daemon(8) waits with -r: one second; Frames' recovery is set the same. */
    public static final int DAEMON_RESTART_TICKS = 20;
    private static final int TICKS_PER_SECOND = 20;
    private static final int MS_PER_TICK = 50;
    /* daemon(8)'s flags that take a value after them, which is not the program it runs. */
    private static final Set<String> DAEMON_VALUED = Set.of("-P", "-p", "-t", "-u", "-o", "-T", "-l", "-s", "-m",
            "-R", "-c");
    private static final String DAEMON = "/usr/sbin/daemon";
    /* OpenRC's own supervisor, and how long it waits before starting its program again when its script says nothing. */
    private static final String SUPERVISE_DAEMON = "supervise-daemon";
    private static final int RESPAWN_TICKS = 1;

    private ServiceFiles() {
    }

    /** What reading a service's file gave: the service, or what is wrong with the file. */
    public record Read(@Nullable ServiceUnit unit, Problem problem, boolean installable) {

        /** Whether the file made a service. */
        public boolean ok() {
            return unit != null;
        }

        static Read of(final ServiceUnit unit, final boolean installable) {
            return new Read(unit, Problem.NONE, installable);
        }

        static Read failed(final Problem problem) {
            return new Read(null, problem, false);
        }
    }

    /** What can be wrong with a service's file, as the system says it. */
    public enum Problem {
        NONE,
        /** A unit with no {@code ExecStart=}, or a script with no {@code command=}. */
        NO_PROGRAM,
        /** A program named by a path that does not start at the root. */
        NOT_ABSOLUTE,
        /** A name a service cannot have. */
        BAD_NAME
    }

    /**
     * A systemd unit file, read as systemd does: its {@code Description=}, the program and words of {@code ExecStart=},
     * {@code Restart=} and {@code RestartSec=}, and whether its {@code [Install]} section lets it be enabled. A
     * {@code MemoryMax=} given as a share of the machine's memory is of no machine here, and holds nothing.
     */
    public static Read systemd(final String name, final String text) {
        return systemd(name, text, 0);
    }

    /** The same on a machine of {@code machineMb} of memory, which a {@code MemoryMax=50%} is a share of. */
    public static Read systemd(final String name, final String text, final int machineMb) {
        if (!ServiceUnit.validName(name)) {
            return Read.failed(Problem.BAD_NAME);
        }
        final SystemdKeys keys = systemdKeys(text);
        final List<String> words = execWords(keys.exec);
        if (words.isEmpty()) {
            return Read.failed(Problem.NO_PROGRAM);
        }
        if (!words.getFirst().startsWith("/")) {
            return Read.failed(Problem.NOT_ABSOLUTE);
        }
        return Read.of(new ServiceUnit(name, keys.description, words.getFirst(), words.subList(1, words.size()),
                keys.restart, keys.restartTicks, ServiceUnit.Startup.MANUAL, megabytesOf(keys.memoryMax, machineMb)),
                keys.installable);
    }

    /**
     * An rc.d script, read for what rc.subr reads of it: its {@code desc=}, its {@code command=} and
     * {@code command_args=}, or OpenBSD's {@code daemon=} and {@code daemon_flags=}. A script that runs its program
     * through daemon(8) with {@code -r} or {@code -R} has it started again when it falls.
     */
    public static Read rcScript(final String name, final String text) {
        if (!ServiceUnit.validName(name)) {
            return Read.failed(Problem.BAD_NAME);
        }
        final Map<String, String> vars = rcVars(name, text);
        final String command = vars.getOrDefault("command", vars.getOrDefault("daemon", ""));
        if (command.isEmpty()) {
            return Read.failed(Problem.NO_PROGRAM);
        }
        final List<String> given = words(vars.getOrDefault("command_args", vars.getOrDefault("daemon_flags", "")));
        final Launch launch = DAEMON.equals(command) ? throughDaemon(given)
                : new Launch(command, given, ServiceUnit.Restart.NO, DAEMON_RESTART_TICKS);
        if (launch == null) {
            return Read.failed(Problem.NO_PROGRAM);
        }
        if (!launch.program().startsWith("/")) {
            return Read.failed(Problem.NOT_ABSOLUTE);
        }
        return Read.of(new ServiceUnit(name, vars.getOrDefault("desc", name), launch.program(), launch.words(),
                launch.restart(), launch.restartTicks(), ServiceUnit.Startup.MANUAL), true);
    }

    /**
     * An OpenRC script of Gentoo's /etc/init.d, read for what openrc-run reads of it: its {@code description=}, its
     * {@code command=} and {@code command_args=}. With {@code supervisor=supervise-daemon} its program is started again
     * whenever it ends, after {@code respawn_delay=} seconds; {@code rc_cgroup_settings="memory.max 96M"} holds it to
     * that memory, a share of the {@code machineMb} of the machine with a percent sign.
     */
    public static Read openRcScript(final String name, final String text, final int machineMb) {
        if (!ServiceUnit.validName(name)) {
            return Read.failed(Problem.BAD_NAME);
        }
        final Map<String, String> vars = rcVars(name, text);
        final String command = vars.getOrDefault("command", "");
        if (command.isEmpty()) {
            return Read.failed(Problem.NO_PROGRAM);
        }
        if (!command.startsWith("/")) {
            return Read.failed(Problem.NOT_ABSOLUTE);
        }
        final boolean watched = SUPERVISE_DAEMON.equals(vars.get("supervisor"));
        final List<String> limits = words(vars.getOrDefault("rc_cgroup_settings", ""));
        final int limit = limits.indexOf("memory.max");
        return Read.of(new ServiceUnit(name, vars.getOrDefault("description", name), command,
                words(vars.getOrDefault("command_args", "")),
                watched ? ServiceUnit.Restart.ALWAYS : ServiceUnit.Restart.NO,
                ticksOf(vars.getOrDefault("respawn_delay", ""), RESPAWN_TICKS), ServiceUnit.Startup.MANUAL,
                limit < 0 || limit + 1 >= limits.size() ? 0 : megabytesOf(limits.get(limit + 1), machineMb)), true);
    }

    /** The script {@link #openRcScript} reads {@code unit} back from, as an installer writes one. */
    public static String openRcScript(final ServiceUnit unit) {
        final StringBuilder out = new StringBuilder("#!/sbin/openrc-run\n");
        out.append("description=\"").append(unit.description()).append("\"\n");
        out.append("command=\"").append(unit.path()).append("\"\n");
        out.append("command_args=\"").append(String.join(" ", unit.args())).append("\"\n");
        if (unit.restart() == ServiceUnit.Restart.NO) {
            out.append("command_background=\"yes\"\npidfile=\"/run/").append(unit.name()).append(".pid\"\n");
        } else {
            out.append("supervisor=\"").append(SUPERVISE_DAEMON).append("\"\n");
        }
        if (unit.memoryMaxMb() > 0) {
            out.append("rc_cgroup_settings=\"memory.max ").append(unit.memoryMaxMb()).append("M\"\n");
        }
        return out.toString();
    }

    /**
     * Whether rc.conf starts that script with the system: FreeBSD's {@code name_enable="YES"}, NetBSD's
     * {@code name=YES}, or OpenBSD's {@code pkg_scripts} listing it; the last line that says so wins, as the shell
     * reads them.
     */
    public static boolean rcEnabled(final String rcConf, final String name, final RcStyle style) {
        boolean on = false;
        final String var = switch (style) {
            case FREEBSD -> name + "_enable";
            case NETBSD -> name;
            case OPENBSD -> "pkg_scripts";
        };
        for (final String raw : lines(rcConf)) {
            final String line = raw.strip();
            if (line.startsWith(var + "=")) {
                final String value = unquote(line.substring(var.length() + 1).strip());
                on = style == RcStyle.OPENBSD ? words(value).contains(name) : yes(value);
            }
        }
        return on;
    }

    /** The rc.conf line that starts that script with the system, or stops it from: the form each BSD writes. */
    public static String rcLine(final String name, final RcStyle style, final boolean on) {
        return switch (style) {
            case FREEBSD -> name + "_enable=\"" + (on ? "YES" : "NO") + "\"";
            case NETBSD -> name + "=" + (on ? "YES" : "NO");
            case OPENBSD -> throw new IllegalArgumentException("OpenBSD lists its scripts in pkg_scripts");
        };
    }

    /**
     * rc.conf with that script switched on or off: its line put in place of the one there was, or added at the end.
     */
    public static String withRcLine(final String rcConf, final String name, final RcStyle style, final boolean on) {
        final String var = style == RcStyle.FREEBSD ? name + "_enable=" : name + "=";
        final StringBuilder out = new StringBuilder();
        boolean put = false;
        for (final String line : lines(rcConf)) {
            if (line.strip().startsWith(var)) {
                if (!put) {
                    out.append(rcLine(name, style, on)).append('\n');
                    put = true;
                }
                continue;
            }
            out.append(line).append('\n');
        }
        if (!put) {
            out.append(rcLine(name, style, on)).append('\n');
        }
        return out.toString();
    }

    /** OpenBSD's rc.conf.local with that script in its {@code pkg_scripts} or out of it. */
    public static String withPkgScript(final String local, final String name, final boolean on) {
        final List<String> scripts = new ArrayList<>();
        final StringBuilder out = new StringBuilder();
        for (final String line : lines(local)) {
            if (line.strip().startsWith("pkg_scripts=")) {
                scripts.addAll(words(unquote(line.strip().substring("pkg_scripts=".length()))));
                continue;
            }
            out.append(line).append('\n');
        }
        scripts.remove(name);
        if (on) {
            scripts.add(name);
        }
        if (!scripts.isEmpty()) {
            out.append("pkg_scripts=").append(String.join(" ", scripts)).append('\n');
        }
        return out.toString();
    }

    /**
     * What {@code sc create name binPath= "..." start= auto DisplayName= "..."} makes: the words after the name, each
     * option's value in the word after it as sc wants (or after its {@code =} in the same word). A service Frames makes
     * this way is started again a second after it falls, as its recovery is set.
     */
    public static Read scCreate(final String name, final List<String> options) {
        if (!ServiceUnit.validName(name)) {
            return Read.failed(Problem.BAD_NAME);
        }
        final Map<String, String> given = scOptions(options);
        final String binPath = given.getOrDefault("binpath", "");
        final List<String> words = words(binPath);
        if (words.isEmpty()) {
            return Read.failed(Problem.NO_PROGRAM);
        }
        final String program = words.getFirst();
        if (!(program.length() > 2 && program.charAt(1) == ':')) {
            return Read.failed(Problem.NOT_ABSOLUTE);
        }
        final ServiceUnit.Startup startup = ServiceUnit.Startup.byId(given.getOrDefault("start", "demand"))
                .orElse(ServiceUnit.Startup.MANUAL);
        return Read.of(new ServiceUnit(name, given.getOrDefault("displayname", name), program,
                words.subList(1, words.size()), ServiceUnit.Restart.ON_FAILURE, DAEMON_RESTART_TICKS, startup), true);
    }

    /** sc's options, by their names in lower case: {@code start= auto} or {@code start=auto} alike. */
    public static Map<String, String> scOptions(final List<String> options) {
        final Map<String, String> out = new HashMap<>();
        for (int i = 0; i < options.size(); i++) {
            final String word = options.get(i);
            final int eq = word.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            final String key = word.substring(0, eq).toLowerCase(Locale.ROOT);
            String value = word.substring(eq + 1);
            if (value.isEmpty() && i + 1 < options.size()) {
                value = options.get(++i);
            }
            out.put(key, value);
        }
        return out;
    }

    /**
     * How long {@code sc failure}'s {@code actions= restart/60000} waits, in ticks; zero for none, -1 when the words
     * say no restart at all.
     */
    public static int scRestartTicks(final String actions) {
        final String first = actions == null ? "" : actions.split("/", -1)[0].strip().toLowerCase(Locale.ROOT);
        if (!"restart".equals(first)) {
            return -1;
        }
        final String[] parts = actions.split("/", -1);
        try {
            final int ms = parts.length > 1 ? Integer.parseInt(parts[1].strip()) : 0;
            return Math.max(1, (ms + MS_PER_TICK - 1) / MS_PER_TICK);
        } catch (final NumberFormatException notMs) {
            return DAEMON_RESTART_TICKS;
        }
    }

    /** The words of a command line, a double-quoted run being one word without its quotes. */
    public static List<String> words(final String line) {
        final List<String> out = new ArrayList<>();
        final StringBuilder word = new StringBuilder();
        boolean quoted = false;
        boolean any = false;
        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            if (c == '"') {
                quoted = !quoted;
                any = true;
            } else if (Character.isWhitespace(c) && !quoted) {
                if (any) {
                    out.add(word.toString());
                    word.setLength(0);
                    any = false;
                }
            } else {
                word.append(c);
                any = true;
            }
        }
        if (any) {
            out.add(word.toString());
        }
        return out;
    }

    /**
     * A systemd time span in ticks: {@code 5}, {@code 5s}, {@code 100ms}, {@code 2min}; what it was when the words make
     * no time.
     */
    static int ticksOf(final String span, final int otherwise) {
        final String text = span.strip().toLowerCase(Locale.ROOT);
        int digits = 0;
        while (digits < text.length() && (Character.isDigit(text.charAt(digits)) || text.charAt(digits) == '.')) {
            digits++;
        }
        if (digits == 0) {
            return otherwise;
        }
        final double amount;
        try {
            amount = Double.parseDouble(text.substring(0, digits));
        } catch (final NumberFormatException notANumber) {
            return otherwise;
        }
        final double seconds = switch (text.substring(digits).strip()) {
            case "ms", "msec" -> amount / 1000.0;
            case "min", "m", "minutes" -> amount * 60.0;
            case "", "s", "sec", "seconds" -> amount;
            default -> -1;
        };
        return seconds < 0 ? otherwise : Math.max(1, (int) Math.ceil(seconds * TICKS_PER_SECOND));
    }

    /* A unit file's keys, section by section, past its comments and blank lines. */
    private static SystemdKeys systemdKeys(final String text) {
        final SystemdKeys keys = new SystemdKeys();
        String section = "";
        for (final String raw : lines(text)) {
            final String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#") || line.startsWith(";")) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                section = line.substring(1, line.length() - 1).strip().toLowerCase(Locale.ROOT);
                continue;
            }
            final int eq = line.indexOf('=');
            if (eq > 0) {
                keys.take(section, line.substring(0, eq).strip(), line.substring(eq + 1).strip());
            }
        }
        return keys;
    }

    /* ExecStart's words. Its prefixes say how the line is run, not what runs: a dash takes a failure as a success. */
    private static List<String> execWords(@Nullable final String exec) {
        if (exec == null) {
            return List.of();
        }
        int start = 0;
        while (start < exec.length() && "-@:+!".indexOf(exec.charAt(start)) >= 0) {
            start++;
        }
        return words(exec.substring(start));
    }

    /* The variables an rc.d script sets, each line's value expanded with those set before it, as the shell does. */
    private static Map<String, String> rcVars(final String name, final String text) {
        final Map<String, String> vars = new HashMap<>();
        vars.put("name", name);
        for (final String raw : lines(text)) {
            final String line = raw.strip();
            final int eq = line.indexOf('=');
            if (line.startsWith("#") || eq <= 0 || line.substring(0, eq).contains(" ")) {
                continue;
            }
            vars.put(line.substring(0, eq), expand(unquote(line.substring(eq + 1).strip()), vars));
        }
        return vars;
    }

    /*
     * daemon(8) runs the program its flags end at, and starts it again with -r (after a second) or -R n; null when
     * its flags name no program.
     */
    @Nullable
    private static Launch throughDaemon(final List<String> words) {
        ServiceUnit.Restart restart = ServiceUnit.Restart.NO;
        int restartTicks = DAEMON_RESTART_TICKS;
        int i = 0;
        while (i < words.size() && words.get(i).startsWith("-")) {
            final String flag = words.get(i);
            if ("-r".equals(flag)) {
                restart = ServiceUnit.Restart.ON_FAILURE;
            } else if ("-R".equals(flag) && i + 1 < words.size()) {
                restart = ServiceUnit.Restart.ON_FAILURE;
                restartTicks = ticksOf(words.get(i + 1) + "s", DAEMON_RESTART_TICKS);
            }
            i += DAEMON_VALUED.contains(flag) ? 2 : 1;
        }
        if (i >= words.size()) {
            return null;
        }
        return new Launch(words.get(i), words.subList(i + 1, words.size()), restart, restartTicks);
    }

    private static boolean yes(final String value) {
        final String word = value.strip().toLowerCase(Locale.ROOT);
        return "yes".equals(word) || "true".equals(word) || "on".equals(word) || "1".equals(word);
    }

    private static String unquote(final String value) {
        if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
                || value.startsWith("'") && value.endsWith("'"))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

    /* A shell's ${var} and $var, from what the script set before. */
    private static String expand(final String value, final Map<String, String> vars) {
        String out = value;
        for (final Map.Entry<String, String> var : vars.entrySet()) {
            out = out.replace("${" + var.getKey() + "}", var.getValue());
        }
        return out.replace("$name", vars.getOrDefault("name", ""));
    }

    /* The file's lines, without the empty one after its last line break. */
    private static List<String> lines(final String text) {
        if (text == null || text.isEmpty()) {
            return List.of();
        }
        final List<String> all = List.of(text.split("\r?\n", -1));
        return all.getLast().isEmpty() ? all.subList(0, all.size() - 1) : all;
    }

    /** Which BSD's rc.conf a script is switched on in. */
    public enum RcStyle {
        FREEBSD,
        NETBSD,
        OPENBSD
    }

    /* What a script runs: its program, the words after it, and whether it is started again when it falls. */
    private record Launch(String program, List<String> words, ServiceUnit.Restart restart, int restartTicks) {
    }

    /* What systemd reads of a unit file; a key written twice keeps its last line, as systemd's does. */
    private static final class SystemdKeys {

        private String description = "";
        @Nullable
        private String exec;
        private ServiceUnit.Restart restart = ServiceUnit.Restart.NO;
        private int restartTicks = SYSTEMD_RESTART_TICKS;
        private boolean installable;
        private String memoryMax = "";

        private void take(final String section, final String key, final String value) {
            switch (section + "." + key) {
                case "unit.Description" -> description = value;
                case "service.ExecStart" -> exec = value;
                case "service.Restart" -> restart = ServiceUnit.Restart.byId(value).orElse(restart);
                case "service.RestartSec" -> restartTicks = ticksOf(value, restartTicks);
                case "service.MemoryMax" -> memoryMax = value;
                case "install.WantedBy", "install.RequiredBy", "install.Alias" -> installable = !value.isEmpty();
                default -> {
                }
            }
        }
    }

    /*
     * The megabytes a systemd size gives, as MemoryMax takes it: a number with K, M, G or T after it, bytes with a B or
     * none, or a share of the {@code machineMb} of the machine with a %; 0 for "infinity" and for anything it cannot
     * read, which holds nothing, as systemd leaves out a line it cannot read. A limit that is one is a megabyte at
     * the least, the smallest a service is held to here.
     */
    static int megabytesOf(final String value, final int machineMb) {
        final String plain = value.strip().toUpperCase(Locale.ROOT);
        if (plain.isEmpty()) {
            return 0;
        }
        final char last = plain.charAt(plain.length() - 1);
        final String digits = Character.isDigit(last) ? plain : plain.substring(0, plain.length() - 1).strip();
        final double amount;
        try {
            amount = Double.parseDouble(digits);
        } catch (final NumberFormatException notANumber) {
            return 0;
        }
        final double mb = switch (last) {
            case 'K' -> amount / 1024.0;
            case 'M' -> amount;
            case 'G' -> amount * 1024.0;
            case 'T' -> amount * 1024.0 * 1024.0;
            case 'B' -> amount / (1024.0 * 1024.0);
            case '%' -> amount * machineMb / 100.0;
            default -> Character.isDigit(last) ? amount / (1024.0 * 1024.0) : 0.0;
        };
        return mb <= 0.0 ? 0 : (int) Math.min(Integer.MAX_VALUE, Math.max(1L, Math.round(mb)));
    }

    /* The same with no machine to take a share of. */
    static int megabytesOf(final String value) {
        return megabytesOf(value, 0);
    }
}
