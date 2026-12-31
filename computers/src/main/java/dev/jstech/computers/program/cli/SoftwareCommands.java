/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;


import dev.jstech.computers.mirror.SourcesLists;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.program.iql.IqlVerb;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * The commands that install, list and remove software, and the services a network runs.
 *
 * <p>Moved here from BuiltinCommands, which keeps the lists that say which system gets which command.
 */
final class SoftwareCommands {

    /** What a network's own services are worked from: the Mainframe that orchestrates it, on any system. */
    private static final CommandScope MAINFRAME_SERVICE = CommandScope.everywhere()
            .onHost(HostScope.MAINFRAME).needing(CommandScope.Need.NETWORK);

    private SoftwareCommands() {
    }

    /**
     * A package manager over the network's Mirror, under whichever name its family gave it.
     *
     * <p>The Frames family calls it {@code pckmgr} and the network appliance calls it {@code netgetter}, and
     * they are the same manager fetching from the same mirror: one implementation wearing two names, so a
     * fix to how packages install is a fix on both machines. MC-DOS has neither and installs from media.
     */
    @TextHolder
    static final class Pckmgr implements ICliCommand {

        private final String name;
        private final Set<Platform> systems;

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.software.pckmgr.summary",
                "install, remove, search and update packages from the network mirror");
        private static final TextKey USAGE = TextKey.of("jsc.cli.software.pckmgr.usage",
                "install|remove|search|list|update|source [name]");
        private static final TextKey VERB_SOURCE = TextKey.of("jsc.cli.software.pckmgr.verb.source",
                "  source list|add <name> <address>|remove <name>  the mirrors it asks, in order");
        private static final TextKey SOURCE_SUMMARY = TextKey.of("jsc.cli.software.pckmgr.source_summary",
                "%s, %s%%");
        private static final TextKey SOURCE_DOWN = TextKey.of("jsc.cli.software.pckmgr.source_down",
                "no Mirror Server answers");
        private static final TextKey SOURCE_DEFAULT = TextKey.of("jsc.cli.software.pckmgr.source_default",
                "No sources listed: this computer asks the Mirror Servers of its network.");
        private static final TextKey SOURCE_ADDED = TextKey.of("jsc.cli.software.pckmgr.source_added",
                "Source %s added: what %s lacks comes from it.");
        private static final TextKey SOURCE_ADDED_FIRST = TextKey.of("jsc.cli.software.pckmgr.source_added_first",
                "Source %s added.");
        private static final TextKey SOURCE_REMOVED = TextKey.of("jsc.cli.software.pckmgr.source_removed",
                "Source %s removed.");
        private static final TextKey SOURCE_NO_SUCH = TextKey.of("jsc.cli.software.pckmgr.source_no_such",
                "No source is named %s.");
        private static final TextKey SOURCE_USAGE = TextKey.of("jsc.cli.software.pckmgr.source_usage",
                "source list|add <name> <address>|remove <name>");
        private static final TextKey SOURCE_NOT_WRITTEN = TextKey.of("jsc.cli.software.pckmgr.source_not_written",
                "Could not write the sources: %s");
        private static final TextKey UNKNOWN_OPTION = TextKey.of("jsc.cli.software.pckmgr.unknown_option",
                "%s list: unknown option %s (did you mean --available?)");
        /* The verbs as the usage lists them, each with what it does; the spacing keeps the second column straight. */
        private static final TextKey VERB_INSTALL = TextKey.of("jsc.cli.software.pckmgr.verb.install",
                "  install <name>   fetch and set up a package");
        private static final TextKey VERB_REMOVE = TextKey.of("jsc.cli.software.pckmgr.verb.remove",
                "  remove <name>    uninstall a package");
        private static final TextKey VERB_SEARCH = TextKey.of("jsc.cli.software.pckmgr.verb.search",
                "  search [text]    find packages the mirror offers");
        private static final TextKey VERB_LIST = TextKey.of("jsc.cli.software.pckmgr.verb.list",
                "  list [--available]  installed packages, or everything on offer");
        private static final TextKey VERB_UPDATE = TextKey.of("jsc.cli.software.pckmgr.verb.update",
                "  update           bring installed packages to the current build");
        private static final TextKey NEEDS_NAME = TextKey.of("jsc.cli.software.pckmgr.needs_name",
                "this verb needs a package name");
        private static final TextKey NO_MIRROR = TextKey.of("jsc.cli.software.pckmgr.no_mirror",
                "could not resolve mirror:// - no package source reachable");
        /* A package's name and where it stands with this computer, as a row of the listing opens. */
        private static final TextKey LISTED = TextKey.of("jsc.cli.software.pckmgr.listed", "  %s  [%s]");
        private static final TextKey INSTALLED = TextKey.of("jsc.cli.software.pckmgr.installed", "installed");
        private static final TextKey COMMUNITY = TextKey.of("jsc.cli.software.pckmgr.community", "community");
        private static final TextKey AVAILABLE = TextKey.of("jsc.cli.software.pckmgr.available", "available");
        private static final TextKey NONE_INSTALLED = TextKey.of("jsc.cli.software.pckmgr.none_installed",
                "No packages installed.");
        private static final TextKey NOTHING_OFFERED = TextKey.of("jsc.cli.software.pckmgr.nothing_offered",
                "The mirror offers nothing for this computer.");
        private static final TextKey NO_MATCH = TextKey.of("jsc.cli.software.pckmgr.no_match",
                "No package matches %s.");
        private static final TextKey DID_YOU_MEAN = TextKey.of("jsc.cli.software.pckmgr.did_you_mean",
                "  did you mean: %s");
        private static final int MOST_SUGGESTED = 3;

        Pckmgr(final String name, final Set<Platform> systems) {
            this.name = name;
            this.systems = systems;
        }

        /*
         * The manager is the system's own, there with or without a network: off one it says it cannot reach the
         * Mirror, where it used to be missing and the prompt said it did not know the word.
         */
        @Override public CommandScope scope() {
            return CommandScope.on(this.systems);
        }

        @Override public String name() {
            return this.name;
        }

        @Override public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("install <package>... | remove|uninstall <installed>... | search <text>"
                    + " | list [--available]"
                    + " | update | source [list | add <name> <address> | remove <name>]",
                    Map.of("installed", MachineNames::installed));
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            final String verb = ctx.hasArgs() ? ctx.arg(0).toLowerCase(Locale.ROOT) : "";
            switch (verb) {
                // This manager ships what it installs already built, so everything it has to say is said at once.
                case "install" -> requireName(ctx, computer.packagesAvailable(),
                        name -> computer.packageInstall(name, false).said());
                case "remove", "uninstall" -> requireName(ctx, computer.packagesInstalled(), computer::packageRemove);
                case "update", "upgrade" -> report(ctx, computer.packageUpdate());
                /*
                 * search always looks at the whole shelf; list shows this computer's packages unless
                 * --available asks for everything the mirror offers.
                 */
                case "search" -> listPackages(ctx, String.join(" ", ctx.args().subList(1, ctx.argCount())), false);
                case "source", "sources" -> source(ctx);
                case "list" -> {
                    final String flag = ctx.argCount() > 1 ? ctx.arg(1) : "";
                    /*
                     * A mistyped flag must say so: silently listing something else is how a typo
                     * becomes "the feature is broken".
                     */
                    if (!flag.isEmpty() && !flag.equalsIgnoreCase("--available")) {
                        ctx.out().error(UNKNOWN_OPTION.with(this.name, flag));
                    } else {
                        listPackages(ctx, "", flag.isEmpty());
                    }
                }
                default -> {
                    ctx.out().error(CliTexts.USAGE.with(this.name, usage()));
                    ctx.out().line(VERB_INSTALL);
                    ctx.out().line(VERB_REMOVE);
                    ctx.out().line(VERB_SEARCH);
                    ctx.out().line(VERB_LIST);
                    ctx.out().line(VERB_UPDATE);
                    ctx.out().line(VERB_SOURCE);
                }
            }
        }

        /*
         * The Frames' sources (computers/docs/design/internet.md): the mirrors pckmgr asks, in order, a name and an
         * address on each line of its sources file; listed with how much each holds of what it is asked for.
         */
        private void source(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            final String sub = ctx.argCount() > 1 ? ctx.arg(1).toLowerCase(Locale.ROOT) : "list";
            final ICliComputer.FsResult read = computer.readFile(SourcesLists.PCKMGR);
            final List<String> lines = new ArrayList<>();
            if (read.ok()) {
                for (final String line : read.message().english().split("\n")) {
                    if (!line.isBlank()) {
                        lines.add(line.trim());
                    }
                }
            }
            switch (sub) {
                case "list" -> listSources(ctx, lines);
                case "add" -> {
                    if (ctx.argCount() < 4) {
                        ctx.out().error(CliTexts.USAGE.with(this.name, SOURCE_USAGE));
                        return;
                    }
                    final String typed = ctx.arg(3);
                    final String address = typed.contains("://") ? typed : "http://" + typed;
                    final String first = lines.isEmpty() ? "" : lines.getFirst().split("\\s+")[0];
                    lines.removeIf(line -> line.split("\\s+")[0].equalsIgnoreCase(ctx.arg(2)));
                    lines.add(ctx.arg(2) + " " + address);
                    if (write(ctx, lines)) {
                        ctx.out().line(first.isEmpty() || first.equalsIgnoreCase(ctx.arg(2))
                                ? SOURCE_ADDED_FIRST.with(ctx.arg(2)) : SOURCE_ADDED.with(ctx.arg(2), first));
                    }
                }
                case "remove", "rm" -> {
                    if (ctx.argCount() < 3) {
                        ctx.out().error(CliTexts.USAGE.with(this.name, SOURCE_USAGE));
                        return;
                    }
                    if (!lines.removeIf(line -> line.split("\\s+")[0].equalsIgnoreCase(ctx.arg(2)))) {
                        ctx.out().error(SOURCE_NO_SUCH.with(ctx.arg(2)));
                    } else if (write(ctx, lines)) {
                        ctx.out().line(SOURCE_REMOVED.with(ctx.arg(2)));
                    }
                }
                default -> ctx.out().error(CliTexts.USAGE.with(this.name, SOURCE_USAGE));
            }
        }

        private static void listSources(final CliContext ctx, final List<String> lines) {
            if (lines.isEmpty()) {
                ctx.out().line(SOURCE_DEFAULT);
                return;
            }
            final List<ICliPackages.SourceState> states = ctx.computer().mirrorSources();
            for (final String line : lines) {
                final String[] parts = line.split("\\s+", 2);
                final String address = parts.length > 1 ? parts[1] : "";
                final List<SourcesLists.Source> source = SourcesLists.read(address);
                String summary = GameText.resolve(SOURCE_DOWN);
                for (final ICliPackages.SourceState state : states) {
                    if (!source.isEmpty() && state.host().equalsIgnoreCase(source.getFirst().host()) && state.up()) {
                        summary = GameText.resolve(SOURCE_SUMMARY.with(state.repository(),
                                state.total() <= 0 ? 0 : Math.round(100.0 * state.held() / state.total())));
                    }
                }
                ctx.out().line(Text.literal(String.format(Locale.ROOT, "  %-12s%-44s%s", parts[0], address,
                        summary)));
            }
        }

        private boolean write(final CliContext ctx, final List<String> lines) {
            ctx.computer().makeDir("C:\\ProgramData");
            ctx.computer().makeDir("C:\\ProgramData\\pckmgr");
            final ICliComputer.FsResult written = ctx.computer().writeFile(SourcesLists.PCKMGR,
                    String.join("\n", lines) + "\n");
            if (!written.ok()) {
                ctx.out().error(SOURCE_NOT_WRITTEN.with(written.message()));
            }
            return written.ok();
        }

        /*
         * Each package named is looked up before anything is done, by the word it goes by or the name it is shown
         * under, and one that is no package stops them all: "virtual studio" went on past the word it did not know
         * and set up the Pattern Studio, which goes by "studio".
         */
        private void requireName(final CliContext ctx, final List<ICliComputer.PackageInfo> packages,
                                 final Function<String, ICliComputer.OpResult> action) {
            if (ctx.argCount() < 2) {
                ctx.out().error(CliTexts.SAID_BY.with(this.name, NEEDS_NAME));
                return;
            }
            final List<PackageNames.Known> known = packages.stream()
                    .map(info -> new PackageNames.Known(info.name(), info.description())).toList();
            final List<String> typed = ctx.args().subList(1, ctx.argCount());
            // With no list to look in, the Mirror unreachable, the machine itself says why nothing is done.
            final PackageNames.Named named = known.isEmpty() ? new PackageNames.Named(typed.subList(0, 1), List.of())
                    : PackageNames.among(typed, known);
            if (named.packages().isEmpty() && named.unknown().size() == 1) {
                report(ctx, action.apply(named.unknown().getFirst()));
                suggest(ctx, named.unknown().getFirst(), known);
                return;
            }
            if (!named.unknown().isEmpty()) {
                for (final String word : named.unknown()) {
                    ctx.out().error(ICliPackages.UNABLE_TO_LOCATE.with(word));
                    suggest(ctx, word, known);
                }
                return;
            }
            if (named.packages().size() == 1) {
                report(ctx, action.apply(named.packages().getFirst()));
                return;
            }
            // Several named are done one after the other, as the machine sets one thing up at a time.
            ctx.out().start(new PackageRun(ctx.computer(), named.packages(),
                    (name, out) -> report(new CliContext(ctx.args(), ctx.computer(), out, ctx.shell()),
                            action.apply(name))));
        }

        private static void suggest(final CliContext ctx, final String word, final List<PackageNames.Known> known) {
            final List<String> like = PackageNames.like(word, known, MOST_SUGGESTED);
            if (!like.isEmpty()) {
                ctx.out().dim(DID_YOU_MEAN.with(String.join(", ", like)));
            }
        }

        private static void report(final CliContext ctx, final ICliComputer.OpResult result) {
            if (!result.ok()) {
                ctx.out().error(result.message());
                return;
            }
            PackageCommands.done(ctx, result.message());
        }

        /**
         * Lists packages from the mirror, marking what this computer already has.
         *
         * @param filter        matches name or description; empty matches everything
         * @param onlyInstalled true for plain {@code list} (this computer's packages), false for
         *                      {@code search} and {@code list --available} (the whole shelf)
         */
        private static void listPackages(final CliContext ctx, final String filter,
                                         final boolean onlyInstalled) {
            // What the machine has is read from the machine, so a plain list answers off the network too.
            final List<ICliComputer.PackageInfo> packages = onlyInstalled ? ctx.computer().packagesInstalled()
                    : ctx.computer().packagesAvailable();
            if (packages.isEmpty() && !onlyInstalled) {
                ctx.out().error(NO_MIRROR);
                return;
            }
            final String needle = filter == null ? "" : filter.trim();
            int shown = 0;
            for (final ICliComputer.PackageInfo info : packages) {
                if (onlyInstalled && !info.installed()) {
                    continue;
                }
                if (!info.matches(needle)) {
                    continue;
                }
                /*
                 * Something another player wrote says so. Whether to install it is then an informed
                 * choice rather than a guess about where it came from.
                 */
                final TextKey state = info.installed() ? INSTALLED : info.community() ? COMMUNITY : AVAILABLE;
                ctx.out().row(LISTED.with(info.name(), state), Text.literal(info.description()));
                shown++;
            }
            if (shown == 0) {
                ctx.out().line(onlyInstalled ? NONE_INSTALLED.text()
                        : needle.isEmpty() ? NOTHING_OFFERED.text() : NO_MATCH.with(filter));
            }
        }
    }

    @TextHolder
    static final class ProgramsList implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.software.programs.summary",
                "list installed programs");
        private static final TextKey NONE = TextKey.of("jsc.cli.software.programs.none", "no programs installed");

        @Override public CommandScope scope() {
            return CommandScope.everywhere();
        }

        @Override public String name() {
            return "programs";
        }

        @Override public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        @Override public List<String> aliases() {
            return List.of("apps");
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            final List<ICliComputer.ProgramInfo> programs = ctx.computer().programs();
            if (programs.isEmpty()) {
                ctx.out().dim(NONE);
                return;
            }
            for (final ICliComputer.ProgramInfo program : programs) {
                ctx.out().row("  " + program.name(), program.id());
            }
        }
    }

    @TextHolder
    static final class Install implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.software.install.summary",
                "install a program on this computer");
        private static final TextKey USAGE = TextKey.of("jsc.cli.software.install.usage", "<program>");
        private static final TextKey SEE_PROGRAMS = TextKey.of("jsc.cli.software.install.see_programs",
                "usage: install <program>   (programs lists the ones there are)");

        @Override public CommandScope scope() {
            return CommandScope.everywhere();
        }

        @Override public String name() {
            return "install";
        }

        @Override public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        /* It installs from a disc in a drive, so what can be named is what the discs hold. */
        @Override public Offered next(final WordAt at) {
            return at.following("<program>", Map.of("program", MachineNames::onMedia));
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(SEE_PROGRAMS);
                return;
            }
            final ICliComputer.OpResult result = ctx.computer().install(ctx.arg(0));
            ctx.out().styled(result.message(), result.ok() ? CliStyle.OK : CliStyle.ERROR);
        }
    }

    /**
     * Takes a program off the machine. Every family says it the same way, so one implementation serves them
     * all and only the scope and the related commands differ.
     */
    @TextHolder
    static final class Uninstall implements ICliCommand {

        private final CommandScope scope;
        private final List<String> seeAlso;

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.software.uninstall.summary",
                "remove an installed program from this computer");
        private static final TextKey USAGE = TextKey.of("jsc.cli.software.uninstall.usage", "<program>");
        private static final TextKey SEE_PROGRAMS = TextKey.of("jsc.cli.software.uninstall.see_programs",
                "usage: uninstall <program>   (programs lists the ones there are)");

        Uninstall(final CommandScope scope, final List<String> seeAlso) {
            this.scope = scope;
            this.seeAlso = seeAlso;
        }

        @Override public CommandScope scope() {
            return this.scope;
        }

        @Override public List<String> seeAlso() {
            return this.seeAlso;
        }

        @Override public String name() {
            return "uninstall";
        }

        @Override public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("<program>", Map.of("program", MachineNames::installed));
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(SEE_PROGRAMS);
                return;
            }
            final ICliComputer.OpResult result = ctx.computer().packageRemove(ctx.arg(0));
            ctx.out().styled(result.message(), result.ok() ? CliStyle.OK : CliStyle.ERROR);
        }
    }

    @TextHolder
    static final class Store implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.software.store.summary",
                "list programs you can install on this computer");
        private static final TextKey NOTHING_ELSE = TextKey.of("jsc.cli.software.store.nothing_else",
                "nothing else to install");

        @Override public CommandScope scope() {
            return CommandScope.everywhere();
        }

        @Override public String name() {
            return "store";
        }

        @Override public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        @Override public List<String> aliases() {
            return List.of("available");
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            boolean any = false;
            for (final ProgramSpec program
                    : Programs.all()) {
                if (program.preinstalled()) {
                    continue;
                }
                // The line to type to install it, which is the same whatever language the reader has.
                ctx.out().row(Text.literal("  " + program.commandName()),
                        Text.literal("install " + program.commandName()));
                any = true;
            }
            if (!any) {
                ctx.out().dim(NOTHING_ELSE);
            }
        }
    }

    @TextHolder
    static final class IqlEngineCommand implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.software.iqlengine.summary",
                "start/stop the network's Midsoft IQL Server");

        /** A service of the network, run from the machine that orchestrates it. */
        @Override public CommandScope scope() {
            return MAINFRAME_SERVICE;
        }

        @Override public String name() {
            return "iqlengine";
        }

        /** Starting and stopping one of the network's services, which is where the services command stands too. */
        @Override public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        @Override public List<String> aliases() {
            return List.of("engine");
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        /** Nothing but the words it takes, which are typed as they are in every language. */
        @Override public Text usage() {
            return Text.literal(CliTexts.IQLENGINE_TAKES);
        }

        @Override public Offered next(final WordAt at) {
            return at.following("start | stop | status | role [orchestrator|subframe]");
        }

        @Override public boolean available(final ICliComputer computer) {
            // The scope says where, and the engine itself has to be installed on top of that.
            return ICliCommand.super.available(computer) && computer.iqlEngineInstalled();
        }

        @Override public void run(final CliContext ctx) {
            // The role is this Mainframe's own engine's; the rest is the network's engine's.
            final ICliComputer.OpResult result = ctx.hasArgs() && "role".equalsIgnoreCase(ctx.arg(0))
                    ? ctx.computer().engineRole(ctx.argCount() > 1 ? ctx.arg(1) : "")
                    : ctx.computer().engineControl(ctx.hasArgs() ? ctx.arg(0) : "status");
            ctx.out().styled(result.message(), result.ok() ? CliStyle.OK : CliStyle.ERROR);
        }
    }

    @TextHolder
    static final class Services implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.software.services.summary",
                "list the network's services and their state");
        private static final TextKey NONE = TextKey.of("jsc.cli.software.services.none", "no services");

        @Override public CommandScope scope() {
            return MAINFRAME_SERVICE;
        }

        @Override public String name() {
            return "services";
        }

        @Override public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && computer.iqlEngineInstalled();
        }

        @Override public void run(final CliContext ctx) {
            final List<ICliComputer.ServiceStatus> services = ctx.computer().services();
            if (services.isEmpty()) {
                ctx.out().dim(NONE);
                return;
            }
            for (final ICliComputer.ServiceStatus service : services) {
                ctx.out().row("  " + service.name(), service.state());
            }
        }
    }

    @TextHolder
    static final class Maint implements ICliCommand {

        private final String verb;
        private final IqlVerb action;

        /* What each upkeep does, in its own sentence, since a verb's word is not a word a translator can move. */
        private static final TextKey ANALYZE_SUMMARY = TextKey.of("jsc.cli.software.maint.analyze.summary",
                "mainframe: analyze the storage index");
        private static final TextKey REINDEX_SUMMARY = TextKey.of("jsc.cli.software.maint.reindex.summary",
                "mainframe: reindex the storage index");
        private static final TextKey VACUUM_SUMMARY = TextKey.of("jsc.cli.software.maint.vacuum.summary",
                "mainframe: vacuum the storage index");
        /* Any other upkeep a later verb brings, named by the word it is typed as. */
        private static final TextKey OTHER_SUMMARY = TextKey.of("jsc.cli.software.maint.summary",
                "mainframe: %s the storage index");

        Maint(final String verb, final IqlVerb action) {
            this.verb = verb;
            this.action = action;
        }

        /** The storage index is the Mainframe's, so its upkeep is offered nowhere else, whatever the system. */
        @Override public CommandScope scope() {
            return MAINFRAME_SERVICE;
        }

        @Override public String name() {
            return verb;
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return switch (this.action) {
                case ANALYZE -> ANALYZE_SUMMARY.text();
                case REINDEX -> REINDEX_SUMMARY.text();
                case VACUUM -> VACUUM_SUMMARY.text();
                default -> OTHER_SUMMARY.with(this.verb);
            };
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer.OpResult result = ctx.computer().maintenance(action);
            ctx.out().styled(result.message(), result.ok() ? CliStyle.OK : CliStyle.ERROR);
        }
    }
}
