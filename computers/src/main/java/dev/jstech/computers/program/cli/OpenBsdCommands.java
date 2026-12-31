/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.PfRules;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * The tools OpenBSD keeps a machine with, secure by default: {@code rcctl} for its daemons, {@code syspatch} for the
 * release's patches, {@code pfctl} for its firewall and {@code doas} for running a command as another user
 * (computers/docs/design/operating-systems.md).
 *
 * <p>The player is root until accounts come, so doas runs what it is given as it is, and pf's rules wait for the
 * network's security; both are here as the system has them.
 */
final class OpenBsdCommands {

    private OpenBsdCommands() {
    }

    /** Every one of them, each on OpenBSD alone. */
    static List<ICliCommand> all() {
        return List.of(new Rcctl(), new Syspatch(), new Pfctl(), new Doas(), new Netstat(), new Bioctl());
    }

    /** {@code rcctl}: which daemons start with the system, and starting and stopping them now. */
    @TextHolder
    static final class Rcctl implements ICliCommand {

        /* What rcctl ls lists, which is typed the same in every language. */
        private static final List<String> LISTS = List.of("all", "on", "off", "started", "stopped");

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.openbsd.rcctl.summary",
                "switch the system's daemons on and off, and start and stop them");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.openbsd.rcctl.about",
                "Every daemon this system runs is named here: the base system's, xenodm when a desktop is"
                        + " installed, and every service installed, which comes switched off. enable and disable say"
                        + " whether a daemon starts with the system; start and stop act on it now.");
        private static final TextKey ABOUT_BASE = TextKey.of("jsc.cli.openbsd.rcctl.about.base",
                "cron and sshd are this machine's own switches, so starting one switches it on and stopping it"
                        + " switches it off. pf, pflogd and syslogd are the base system's and always run.");
        private static final TextKey OPTION_LS = TextKey.of("jsc.cli.openbsd.rcctl.option.ls",
                "list the daemons: all, on, off, started or stopped");
        private static final TextKey OPTION_ENABLE = TextKey.of("jsc.cli.openbsd.rcctl.option.enable",
                "start the daemon with the system from now on");
        private static final TextKey OPTION_DISABLE = TextKey.of("jsc.cli.openbsd.rcctl.option.disable",
                "leave the daemon stopped when the system comes up");
        private static final TextKey OPTION_START = TextKey.of("jsc.cli.openbsd.rcctl.option.start",
                "start the daemon now; one switched off needs -f");
        private static final TextKey OPTION_STOP = TextKey.of("jsc.cli.openbsd.rcctl.option.stop",
                "stop the daemon now, until the machine starts over");
        private static final TextKey OPTION_CHECK = TextKey.of("jsc.cli.openbsd.rcctl.option.check",
                "say whether the daemon is running");
        private static final TextKey EXAMPLE_ON = TextKey.of("jsc.cli.openbsd.rcctl.example.on",
                "every daemon switched on here");
        private static final TextKey EXAMPLE_XENODM = TextKey.of("jsc.cli.openbsd.rcctl.example.xenodm",
                "come up at the desktop from the next start on");
        private static final TextKey NO_SUCH = TextKey.of("jsc.cli.openbsd.rcctl.no_such",
                "rcctl: service %s does not exist");
        private static final TextKey ALWAYS_ON = TextKey.of("jsc.cli.openbsd.rcctl.always_on",
                "rcctl: %s is part of the base system and always runs");
        private static final TextKey NEEDS_FORCE = TextKey.of("jsc.cli.openbsd.rcctl.needs_force",
                "%1$s: need -f to force start since %1$s_flags=NO");

        @Override
        public CommandScope scope() {
            return CommandScope.on(Platform.OPENBSD);
        }

        @Override
        public String name() {
            return "rcctl";
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public Text usage() {
            return Text.literal("ls all|on|off|started|stopped | enable|disable daemon | [-f] start|stop|check daemon");
        }

        @Override
        public List<Text> description() {
            return List.of(ABOUT.text(), ABOUT_BASE.text());
        }

        @Override
        public List<Option> options() {
            return List.of(new Option("ls", OPTION_LS), new Option("enable", OPTION_ENABLE),
                    new Option("disable", OPTION_DISABLE), new Option("start", OPTION_START),
                    new Option("stop", OPTION_STOP), new Option("check", OPTION_CHECK));
        }

        @Override
        public List<Example> examples() {
            return List.of(new Example("rcctl ls on", EXAMPLE_ON), new Example("rcctl enable xenodm", EXAMPLE_XENODM));
        }

        @Override
        public List<String> seeAlso() {
            return List.of("syspatch", "pkg_add");
        }

        @Override
        public void run(final CliContext ctx) {
            final List<String> words = new ArrayList<>(ctx.args());
            final boolean force = words.remove("-f");
            final String verb = words.isEmpty() ? "" : words.getFirst().toLowerCase(Locale.ROOT);
            final String daemon = words.size() > 1 ? words.get(1) : "";
            if (verb.equals("ls") && words.size() == 2) {
                list(ctx, daemon.toLowerCase(Locale.ROOT));
                return;
            }
            if (daemon.isEmpty() || words.size() > 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final OpenBsdServices.Daemon found = find(ctx.computer(), daemon);
            if (found == null) {
                if (!own(ctx, verb, daemon, force)) {
                    ctx.out().error(NO_SUCH.with(daemon));
                }
                return;
            }
            switch (verb) {
                case "enable", "disable" -> {
                    if (!ctx.computer().enableDaemon(daemon, verb.equals("enable"))) {
                        ctx.out().error(ALWAYS_ON.with(daemon));
                    }
                }
                case "start" -> {
                    if (!found.enabled() && !force) {
                        ctx.out().error(NEEDS_FORCE.with(daemon));
                    } else if (found.fixed() || ctx.computer().startDaemon(daemon, true)) {
                        said(ctx, daemon, true);
                    }
                }
                case "stop" -> {
                    if (found.fixed()) {
                        ctx.out().error(ALWAYS_ON.with(daemon));
                    } else if (ctx.computer().startDaemon(daemon, false)) {
                        said(ctx, daemon, true);
                    }
                }
                case "check" -> said(ctx, daemon, found.started());
                default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
        }

        /* The daemons the word asks for, a name to a line, as rcctl ls prints them. */
        private void list(final CliContext ctx, final String which) {
            if (!LISTS.contains(which)) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            for (final OpenBsdServices.Daemon daemon : ctx.computer().daemons()) {
                final boolean listed = switch (which) {
                    case "on" -> daemon.enabled();
                    case "off" -> !daemon.enabled();
                    case "started" -> daemon.started();
                    case "stopped" -> !daemon.started();
                    default -> true;
                };
                if (listed) {
                    ctx.out().line(daemon.name());
                }
            }
            // The scripts the player put in /etc/rc.d, which rcctl lists with the rest.
            ctx.computer().reloadServices();
            for (final ServiceReport one : ctx.computer().serviceReports()) {
                final boolean on = one.unit().startup() == ServiceUnit.Startup.AUTOMATIC;
                final boolean listed = switch (which) {
                    case "on" -> on;
                    case "off" -> !on;
                    case "started" -> one.run().active();
                    case "stopped" -> !one.run().active();
                    default -> true;
                };
                if (listed) {
                    ctx.out().line(one.unit().name());
                }
            }
        }

        /*
         * rcctl on a script the player put in /etc/rc.d (computers/docs/design/internet.md): enable writes it into
         * pkg_scripts, start needs it enabled unless forced; false when there is no such script.
         */
        private boolean own(final CliContext ctx, final String verb, final String name, final boolean force) {
            final ICliComputer c = ctx.computer();
            c.reloadServices();
            final ServiceReport one = ServiceShows.find(c, name, "");
            if (one == null) {
                return false;
            }
            final boolean on = one.unit().startup() == ServiceUnit.Startup.AUTOMATIC;
            switch (verb) {
                case "enable", "disable" -> c.setServiceStartup(name, verb.equals("enable")
                        ? ServiceUnit.Startup.AUTOMATIC : ServiceUnit.Startup.MANUAL);
                case "start" -> {
                    if (!on && !force) {
                        ctx.out().error(NEEDS_FORCE.with(name));
                    } else {
                        started(ctx, name, c.serviceCommand(name, ServiceReport.Verb.START));
                    }
                }
                case "stop" -> said(ctx, name, c.serviceCommand(name, ServiceReport.Verb.STOP)
                        == ServiceReport.Outcome.DONE);
                case "restart" -> started(ctx, name, c.serviceCommand(name, ServiceReport.Verb.RESTART));
                case "check" -> said(ctx, name, one.run().active());
                default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
            return true;
        }

        @Nullable
        private static OpenBsdServices.Daemon find(final ICliComputer computer, final String name) {
            for (final OpenBsdServices.Daemon daemon : computer.daemons()) {
                if (daemon.name().equals(name)) {
                    return daemon;
                }
            }
            return null;
        }

        /* What rc says of a service it started: (ok), or (failed) and why. */
        private static void started(final CliContext ctx, final String name, final ServiceReport.Outcome outcome) {
            final boolean up = outcome == ServiceReport.Outcome.DONE;
            said(ctx, name, up);
            if (!up) {
                ServiceShows.why(ctx, name);
            }
        }

        /* What rc says of a daemon it acted on or was asked about: its name, and (ok) or (failed). */
        private static void said(final CliContext ctx, final String daemon, final boolean ok) {
            ctx.out().line(CliLine.build().plain(daemon)
                    .add(ok ? "(ok)" : "(failed)", ok ? CliStyle.OK : CliStyle.ERROR).done());
        }
    }

    /** {@code syspatch}: the patches published for this release, listed, installed and taken back off. */
    @TextHolder
    static final class Syspatch implements ICliCommand {

        /* The release's patches in the order they were published, with how many kilobytes each one's file is. */
        private static final List<String> PATCHES = List.of("001_ksh", "002_sshd");
        private static final List<Integer> SIZES_KB = List.of(612, 1204);
        /* How many kilobytes the Mirror sends in a second. */
        private static final int KB_PER_SECOND = 1000;
        /* The fewest stars a progress bar is drawn with, however narrow the terminal. */
        private static final int MIN_BAR = 5;

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.openbsd.syspatch.summary",
                "install the release's patches from the network mirror");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.openbsd.syspatch.about",
                "Installs every patch published for this release of the system that is not installed yet, fetched"
                        + " from the network's Mirror, and links the kernel anew after them.");
        private static final TextKey OPTION_CHECK = TextKey.of("jsc.cli.openbsd.syspatch.option.check",
                "list the patches not installed yet");
        private static final TextKey OPTION_LIST = TextKey.of("jsc.cli.openbsd.syspatch.option.list",
                "list the patches installed");
        private static final TextKey OPTION_REVERT = TextKey.of("jsc.cli.openbsd.syspatch.option.revert",
                "take the last patch installed back off");
        private static final TextKey EXAMPLE_CHECK = TextKey.of("jsc.cli.openbsd.syspatch.example.check",
                "what there is to install");
        private static final TextKey EXAMPLE_ALL = TextKey.of("jsc.cli.openbsd.syspatch.example.all",
                "install all of it");
        private static final TextKey INSTALLING = TextKey.of("jsc.cli.openbsd.syspatch.installing",
                "Installing patch %s");
        private static final TextKey REVERTING = TextKey.of("jsc.cli.openbsd.syspatch.reverting",
                "Reverting patch %s");
        private static final TextKey RELINKING = TextKey.of("jsc.cli.openbsd.syspatch.relinking",
                "Relinking to create unique kernel... done.");
        private static final TextKey ERRATA = TextKey.of("jsc.cli.openbsd.syspatch.errata",
                "Errata can be reviewed under /var/syspatch");
        private static final TextKey NO_MIRROR = TextKey.of("jsc.cli.openbsd.syspatch.no_mirror",
                "syspatch: https://mirror.network/pub/OpenBSD/syspatch/7.5/: no route to the Mirror");

        @Override
        public CommandScope scope() {
            return CommandScope.on(Platform.OPENBSD);
        }

        @Override
        public String name() {
            return "syspatch";
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public Text usage() {
            return Text.literal("[-c | -l | -r]");
        }

        @Override
        public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override
        public List<Option> options() {
            return List.of(new Option("-c", OPTION_CHECK), new Option("-l", OPTION_LIST),
                    new Option("-r", OPTION_REVERT));
        }

        @Override
        public List<Example> examples() {
            return List.of(new Example("syspatch -c", EXAMPLE_CHECK), new Example("syspatch", EXAMPLE_ALL));
        }

        @Override
        public List<String> seeAlso() {
            return List.of("rcctl", "pkg_add");
        }

        @Override
        public void run(final CliContext ctx) {
            final int installed = Math.min(PATCHES.size(), ctx.computer().patchesInstalled());
            final String flag = ctx.hasArgs() ? ctx.arg(0) : "";
            switch (flag) {
                case "-l" -> PATCHES.subList(0, installed).forEach(ctx.out()::line);
                case "-c" -> {
                    if (reachesMirror(ctx)) {
                        PATCHES.subList(installed, PATCHES.size()).forEach(ctx.out()::line);
                    }
                }
                case "-r" -> {
                    if (installed > 0) {
                        ctx.out().line(REVERTING.with(PATCHES.get(installed - 1)));
                        ctx.computer().setPatchesInstalled(installed - 1);
                    }
                }
                case "" -> install(ctx, installed);
                default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
        }

        /* One progress line of a fetch done: the file, a full bar of that many stars, its size and its time. */
        private static String progress(final String file, final String bar, final int kb) {
            return String.format(Locale.ROOT, "%-38s %4s |%s| %5d KB    00:%02d", file, "100%", bar, kb,
                    kb / KB_PER_SECOND);
        }

        /* Every patch not installed yet, fetched, verified and installed, then the kernel linked anew. */
        private void install(final CliContext ctx, final int installed) {
            if (installed >= PATCHES.size() || !reachesMirror(ctx)) {
                return;
            }
            for (int at = installed; at < PATCHES.size(); at++) {
                final int kb = SIZES_KB.get(at);
                final String file = "Get/Verify syspatch75-" + PATCHES.get(at) + ".tgz";
                // The bar takes what the line leaves of the terminal's width, as ftp's does, so the line never wraps.
                final int rest = progress(file, "", kb).length();
                ctx.out().line(progress(file, "*".repeat(Math.max(MIN_BAR, ctx.out().width() - 1 - rest)), kb));
                ctx.out().line(INSTALLING.with(PATCHES.get(at)));
            }
            ctx.out().line(RELINKING);
            ctx.out().line(ERRATA);
            ctx.computer().setPatchesInstalled(PATCHES.size());
        }

        private static boolean reachesMirror(final CliContext ctx) {
            if (ctx.computer().mirrorReachable()) {
                return true;
            }
            ctx.out().error(NO_MIRROR);
            return false;
        }
    }

    /** {@code pfctl}: pf's state as the firewall keeps it, and the rules it was given. */
    @TextHolder
    static final class Pfctl implements ICliCommand {

        /* How many lookups a second pf makes of its state table on a quiet machine, and how often it adds one. */
        private static final double SEARCHES_PER_SECOND = 1.2;
        private static final int SECONDS_PER_INSERT = 25;
        private static final int CURRENT_ENTRIES = 4;

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.openbsd.pfctl.summary",
                "show the state of pf, the system's firewall, and its rules");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.openbsd.pfctl.about",
                "pf keeps its rules in /etc/pf.conf: pass or block, in or out, by protocol and port, the last rule"
                        + " that matches a packet deciding it. pfctl -f loads them, -sr shows them.");
        private static final TextKey OPTION_INFO = TextKey.of("jsc.cli.openbsd.pfctl.option.info",
                "how long pf has run and what its state table holds");
        private static final TextKey OPTION_RULES = TextKey.of("jsc.cli.openbsd.pfctl.option.rules",
                "the rules pf runs by");
        private static final TextKey EXAMPLE_INFO = TextKey.of("jsc.cli.openbsd.pfctl.example.info",
                "pf's state");
        private static final TextKey ENABLED_FOR = TextKey.of("jsc.cli.openbsd.pfctl.enabled_for",
                "Status: Enabled for %s days %s");
        private static final TextKey STATE_TABLE = TextKey.of("jsc.cli.openbsd.pfctl.state_table", "State Table");
        private static final TextKey TOTAL = TextKey.of("jsc.cli.openbsd.pfctl.total", "Total");
        private static final TextKey RATE = TextKey.of("jsc.cli.openbsd.pfctl.rate", "Rate");
        /** The file pf reads its rules from at boot. */
        private static final String PF_CONF = "/etc/pf.conf";

        // FreeBSD runs pf too, from the same file.
        @Override
        public CommandScope scope() {
            return CommandScope.on(Platform.OPENBSD, Platform.FREEBSD);
        }

        @Override
        public String name() {
            return "pfctl";
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public Text usage() {
            return Text.literal("-si | -sr | -f [file] | -e | -d | -F all");
        }

        @Override
        public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override
        public List<Option> options() {
            return List.of(new Option("-si", OPTION_INFO), new Option("-sr", OPTION_RULES));
        }

        @Override
        public List<Example> examples() {
            return List.of(new Example("pfctl -si", EXAMPLE_INFO));
        }

        @Override
        public List<String> seeAlso() {
            return List.of("rcctl");
        }

        @Override
        public void run(final CliContext ctx) {
            final String flag = ctx.hasArgs() ? ctx.arg(0) : "";
            final ICliComputer computer = ctx.computer();
            switch (flag) {
                case "-si" -> info(ctx);
                case "-sr" -> PfRules.lines(computer.firewall(), FirewallCommands.ownRange(computer), false)
                        .forEach(ctx.out()::line);
                // The rules of /etc/pf.conf, or of the file named, put in place of the ones pf runs by.
                case "-f" -> FirewallCommands.load(ctx, "pfctl", ctx.argCount() > 1 ? ctx.arg(1) : PF_CONF);
                case "-e" -> {
                    computer.setFirewall(computer.firewall().turned(true));
                    ctx.out().line("pf enabled");
                }
                case "-d" -> {
                    computer.setFirewall(computer.firewall().turned(false));
                    ctx.out().line("pf disabled");
                }
                case "-F" -> {
                    computer.setFirewall(Firewall.OPEN.turned(computer.firewall().on()));
                    ctx.out().line("rules cleared");
                }
                default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
        }

        /* How long pf has run, which is how long the system has, and its state table over that time. */
        private static void info(final CliContext ctx) {
            final ICliComputer.SystemInfo system = ctx.computer().systemInfo();
            final long seconds = system == null ? 0L : system.uptimeTicks() / 20L;
            final String clock = String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600 % 24, seconds / 60 % 60,
                    seconds % 60);
            final long inserts = seconds / SECONDS_PER_INSERT;
            final long current = Math.min(CURRENT_ENTRIES, inserts);
            ctx.out().line(CliLine.of(CliSpan.plain(ENABLED_FOR.with(seconds / 86_400, clock)), CliSpan.pad(48),
                    CliSpan.plain("Debug: err")));
            ctx.out().blank();
            ctx.out().line(CliLine.of(CliSpan.plain(STATE_TABLE.text()), CliSpan.pad(36), CliSpan.plain(TOTAL.text()),
                    CliSpan.pad(56), CliSpan.plain(RATE.text())));
            row(ctx, "current entries", current, "");
            row(ctx, "searches", Math.round(seconds * SEARCHES_PER_SECOND),
                    String.format(Locale.ROOT, "%.1f/s", seconds == 0 ? 0.0 : SEARCHES_PER_SECOND));
            row(ctx, "inserts", inserts, String.format(Locale.ROOT, "%.1f/s", 1.0 / SECONDS_PER_INSERT));
            row(ctx, "removals", inserts - current, String.format(Locale.ROOT, "%.1f/s", 1.0 / SECONDS_PER_INSERT));
        }

        private static void row(final CliContext ctx, final String counter, final long total, final String rate) {
            ctx.out().line(String.format(Locale.ROOT, "  %-28s %12d %18s", counter, total, rate).stripTrailing());
        }
    }

    /**
     * {@code doas}: a command run as another user, root by default. The player is root until accounts come and the
     * one rule permits the wheel group, which root is in, so it runs what it is given exactly as typed alone.
     */
    @TextHolder
    static final class Doas implements ICliCommand, CliShell.IRunsTheRest {

        /* The one file doas reads its rules from, and the one user there is besides the one logged in. */
        private static final String CONFIG = "/etc/doas.conf";
        private static final List<String> USERS = List.of("root", "player");

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.openbsd.doas.summary",
                "run a command as another user");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.openbsd.doas.about",
                "Runs the command as root, or as the user -u names, when /etc/doas.conf permits it. Until there are"
                        + " accounts, you are root and every command is permitted.");
        private static final TextKey OPTION_USER = TextKey.of("jsc.cli.openbsd.doas.option.user",
                "run it as that user instead of root");
        private static final TextKey OPTION_CHECK = TextKey.of("jsc.cli.openbsd.doas.option.check",
                "say whether the rules in that file permit the command, without running it");
        private static final TextKey EXAMPLE_CHECK = TextKey.of("jsc.cli.openbsd.doas.example.check",
                "whether the rules permit installing packages");
        private static final TextKey NO_CONFIG = TextKey.of("jsc.cli.openbsd.doas.no_config",
                "doas: can't open config file %s: No such file or directory");
        private static final TextKey UNKNOWN_USER = TextKey.of("jsc.cli.openbsd.doas.unknown_user",
                "doas: unknown user");

        @Override
        public CommandScope scope() {
            return CommandScope.on(Platform.OPENBSD);
        }

        @Override
        public String name() {
            return "doas";
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public Text usage() {
            return Text.literal("[-n] [-C config] [-u user] command [arg ...]");
        }

        @Override
        public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override
        public List<Option> options() {
            return List.of(new Option("-u", OPTION_USER), new Option("-C", OPTION_CHECK));
        }

        @Override
        public List<Example> examples() {
            return List.of(new Example("doas -C /etc/doas.conf pkg_add", EXAMPLE_CHECK));
        }

        @Override
        public List<String> seeAlso() {
            return List.of("rcctl");
        }

        /* The command after the switches, unless the switches are doas's own work: a check, or a user nobody is. */
        @Override
        @Nullable
        public String lineToRun(final String typedAfter) {
            // Only the switches are taken off: the command is handed on as it was typed, its quotes and spacing kept.
            String rest = typedAfter.strip();
            while (rest.startsWith("-")) {
                final String flag = CliContext.firstWord(rest);
                rest = CliContext.after(rest, 1);
                if (flag.equals("-u") && USERS.contains(CliContext.firstWord(rest))) {
                    rest = CliContext.after(rest, 1);
                } else if (!flag.equals("-n")) {
                    return null;
                }
            }
            return rest.isEmpty() ? null : rest;
        }

        /* What is left once the line is not one to run: the check, a user there is none of, or nothing to run. */
        @Override
        public void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            final int check = args.indexOf("-C");
            if (check >= 0 && check + 1 < args.size()) {
                if (!args.get(check + 1).equals(CONFIG)) {
                    ctx.out().error(NO_CONFIG.with(args.get(check + 1)));
                } else if (check + 2 < args.size()) {
                    // The one rule permits the wheel group, and root, the one user there is, is in it.
                    ctx.out().line("permit");
                }
                return;
            }
            if (args.contains("-u")) {
                ctx.out().error(UNKNOWN_USER);
                return;
            }
            ctx.out().error(CliTexts.USAGE.with(name(), usage()));
        }
    }

    /**
     * {@code netstat}: the machine's connections. A remote shell it has open is one; with -a, the ssh daemon waiting
     * for one is listed too.
     */
    @TextHolder
    static final class Netstat implements ICliCommand {

        private static final String ROW = "%-5s %6s %6s  %-22s %-22s %s";
        private static final TextKey SUMMARY = TextKey.of("jsc.cli.openbsd.netstat.summary",
                "list the machine's network connections");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.openbsd.netstat.about", "Lists the connections"
                + " this machine has open: a remote shell it is in. With -a, what waits for one is listed as well:"
                + " sshd, while it runs.");
        private static final TextKey HEADING = TextKey.of("jsc.cli.openbsd.netstat.heading",
                "Active Internet connections");
        private static final TextKey HEADING_ALL = TextKey.of("jsc.cli.openbsd.netstat.heading_all",
                "Active Internet connections (including servers)");

        @Override
        public CommandScope scope() {
            return CommandScope.on(Platform.OPENBSD);
        }

        @Override
        public String name() {
            return "netstat";
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public Text usage() {
            return Text.literal("[-an]");
        }

        @Override
        public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override
        public void run(final CliContext ctx) {
            boolean all = false;
            for (final String arg : ctx.args()) {
                if (!arg.matches("-[an]+")) {
                    ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                    return;
                }
                all |= arg.indexOf('a') >= 0;
            }
            final ICliComputer computer = ctx.computer();
            ctx.out().line(all ? HEADING_ALL : HEADING);
            ctx.out().line(String.format(Locale.ROOT, ROW, "Proto", "Recv-Q", "Send-Q", "Local Address",
                    "Foreign Address", "(state)"));
            if (!computer.sshSession().isEmpty()) {
                ctx.out().line(String.format(Locale.ROOT, ROW, "tcp", 0, 0, computer.hostname() + ".40122",
                        computer.sshSession() + ".ssh", "ESTABLISHED"));
            }
            if (all && computer.daemons().stream().anyMatch(d -> d.name().equals("sshd") && d.started())) {
                ctx.out().line(String.format(Locale.ROOT, ROW, "tcp", 0, 0, "*.ssh", "*.*", "LISTEN"));
            }
            // What the machine's own programs listen on and hold open, as on the other BSDs.
            PortCommands.bsdRows(computer.hostBlock(), all).forEach(ctx.out()::line);
        }
    }

    /**
     * {@code bioctl}: the RAID volumes softraid keeps. This machine's disks are plain ones, so softraid0 has no volume
     * and a disk named is no volume of it, as the real one says of a disk that is not.
     */
    @TextHolder
    static final class Bioctl implements ICliCommand {

        private static final String SOFTRAID = "softraid0";
        private static final TextKey SUMMARY = TextKey.of("jsc.cli.openbsd.bioctl.summary",
                "show the RAID volumes softraid keeps");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.openbsd.bioctl.about", "Shows the volumes of"
                + " softraid0, the disks it joins into one, or of a volume named. A plain disk is none of them.");
        private static final TextKey CANNOT_LOCATE = TextKey.of("jsc.cli.openbsd.bioctl.cannot_locate",
                "bioctl: Can't locate %s device via /dev/bio");

        @Override
        public CommandScope scope() {
            return CommandScope.on(Platform.OPENBSD);
        }

        @Override
        public String name() {
            return "bioctl";
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public Text usage() {
            return Text.literal("device");
        }

        @Override
        public Offered next(final WordAt at) {
            return at.following(SOFTRAID);
        }

        @Override
        public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override
        public void run(final CliContext ctx) {
            if (ctx.argCount() != 1) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            if (!ctx.arg(0).equals(SOFTRAID)) {
                ctx.out().error(CANNOT_LOCATE.with(ctx.arg(0)));
                return;
            }
            ctx.out().line("Volume      Status               Size Device");
        }
    }
}
