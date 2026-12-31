/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;


import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.program.install.voice.PackageManagerVoices;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * The package managers of each family, one command per manager, over the network Mirror.
 *
 * <p>Moved here from PosixSystemCommands, which keeps what a system says about itself.
 */
final class PackageCommands {

    private PackageCommands() {
    }

    /**
     * What a package manager said when it did what it was asked, a line to a row: the last line is the one that
     * says it went well, so it alone is coloured so. The lines are the ones the answer was put together from, not
     * its English cut apart, so each is read in its reader's language.
     */
    static void done(final CliContext ctx, final Text said) {
        final List<Text> rows = ICliPackages.rows(said);
        for (int i = 0; i < rows.size(); i++) {
            if (i == rows.size() - 1) {
                ctx.out().ok(rows.get(i));
            } else {
                ctx.out().line(rows.get(i));
            }
        }
    }

    /**
     * A distribution's package manager ({@code apt}, {@code dnf}, {@code pacman}, {@code emerge}), speaking its
     * own flags but all resolving packages against the network's Mirror service. Only the manager the installed
     * OS ships is available, so {@code apt} does not exist on Arch and {@code pacman} does not exist on Ubuntu.
     */
    @TextHolder
    static final class PackageManagerCommand implements ICliCommand {

        private final PackageManagerKind kind;
        /* The word it is typed as: the manager's own, or one of OpenBSD's three tools, which share the one manager. */
        private final String name;

        /* The Data Compressor as it is asked for: by its package's name or by its command's. */
        private static final Set<String> DATA_COMPRESSOR = Set.of("data_compressor", "datacomp");
        /* The words by which the managers take a package off, and the tools that do nothing else. */
        private static final Set<String> REMOVES = Set.of("remove", "purge", "erase", "delete", "uninstall", "rm",
                "-R", "-Rs", "-Rns", "--unmerge", "-C", "--depclean", "-c", "-e", "--uninstall");
        private static final Set<String> REMOVERS = Set.of("pkg_delete", "pkgrm", "swremove");

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.package.summary",
                "install and remove packages from the network mirror");
        /* Each manager's own flags; the words in brackets are the reader's. */
        private static final TextKey USAGE_PACMAN = TextKey.of("jsc.cli.package.pacman.usage",
                "-S <package>... | -R <package>... | -Ss [term] | -Q | -Qu | -Syu");
        private static final TextKey USAGE_EMERGE = TextKey.of("jsc.cli.package.emerge.usage",
                "[--ask] <package>... | --unmerge <package>... | --search [term] | --sync | -pvuD @world"
                        + " | --update @world");
        private static final TextKey USAGE_PKG = TextKey.of("jsc.cli.package.pkg.usage",
                "install <package>... | delete <package>... | search [term] | info | version -vRL= | update"
                        + " | upgrade");
        private static final TextKey USAGE_KEG = TextKey.of("jsc.cli.package.keg.usage",
                "install <formula>... | uninstall <formula>... | search [term] | list | outdated | update"
                        + " | upgrade");
        private static final TextKey USAGE = TextKey.of("jsc.cli.package.usage",
                "install <package>... | remove <package>... | search [term] | list [--upgradable] | check-update"
                        + " | update | upgrade");
        private static final TextKey USAGE_PKG_ADD = TextKey.of("jsc.cli.package.pkg_add.usage",
                "<package>... | -u | -un");
        private static final TextKey USAGE_PKG_DELETE = TextKey.of("jsc.cli.package.pkg_delete.usage",
                "<package>...");
        private static final TextKey USAGE_PKG_INFO = TextKey.of("jsc.cli.package.pkg_info.usage",
                "[-Q term]");
        /* Solarix's three SVR4 tools, Prophet's Image Packaging System, PK-UX's Software Distributor, and Nix. */
        private static final TextKey USAGE_PKGADD = TextKey.of("jsc.cli.package.pkgadd.usage",
                "-d <package>... | -d /cdrom [package]");
        private static final TextKey NO_PACKAGES = TextKey.of("jsc.cli.package.pkgadd.no_packages",
                "pkgadd: ERROR: no packages were found in <%s>");
        private static final TextKey AVAILABLE = TextKey.of("jsc.cli.package.pkgadd.available",
                "The following packages are available:");
        private static final TextKey NAME_ONE = TextKey.of("jsc.cli.package.pkgadd.name_one",
                "Name the one to add: pkgadd -d %s <package>");
        private static final TextKey USAGE_PKGRM = TextKey.of("jsc.cli.package.pkgrm.usage", "<package>...");
        private static final TextKey USAGE_PKGINFO = TextKey.of("jsc.cli.package.pkginfo.usage", "[-l term]");
        private static final TextKey USAGE_IPS = TextKey.of("jsc.cli.package.ips.usage",
                "install <package>... | uninstall <package>... | search [term] | list | refresh | update");
        private static final TextKey USAGE_SWINSTALL = TextKey.of("jsc.cli.package.swinstall.usage",
                "-s <depot> <bundle>...");
        private static final TextKey USAGE_SWREMOVE = TextKey.of("jsc.cli.package.swremove.usage", "<bundle>...");
        private static final TextKey USAGE_SWLIST = TextKey.of("jsc.cli.package.swlist.usage", "[-a term]");
        private static final TextKey USAGE_NIX = TextKey.of("jsc.cli.package.nix.usage",
                "-iA nixos.<package>... | -e <package>... | -q | -qa [term] | -u");
        /* What OpenBSD's tools say of a repository they could not read. */
        private static final TextKey PKG_ADD_NO_MIRROR = TextKey.of("jsc.cli.package.pkg_add.no_mirror",
                "https://mirror.network/pub/OpenBSD/7.5/packages/: no route to the Mirror");
        /* How the apt family opens a line about a repository it could not read, and one about a refusal. */
        private static final TextKey ERR = TextKey.of("jsc.cli.package.err", "Err: %s");
        private static final TextKey REFUSED = TextKey.of("jsc.cli.package.refused", "E: %s");
        /* And how the others open theirs: pacman and Nix, dnf and keg, emerge, and the Software Distributor. */
        private static final TextKey ERROR_LINE = TextKey.of("jsc.cli.package.error_line", "error: %s");
        private static final TextKey ERROR_TITLED = TextKey.of("jsc.cli.package.error_titled", "Error: %s");
        private static final TextKey ERROR_MARKED = TextKey.of("jsc.cli.package.error_marked", "!!! %s");
        private static final TextKey ERROR_IN_CAPITALS = TextKey.of("jsc.cli.package.error_in_capitals",
                "ERROR:   %s");
        private static final TextKey NO_MIRROR = TextKey.of("jsc.cli.package.no_mirror",
                "could not resolve mirror://");
        private static final TextKey NOT_ON_A_MIRROR = TextKey.of("jsc.cli.package.not_on_a_mirror",
                "  This computer is not on a network with a Mirror.");
        private static final TextKey ALL_UP_TO_DATE = TextKey.of("jsc.cli.package.pkg.all_up_to_date",
                "All repositories are up to date.");
        private static final TextKey SYNCHRONIZING = TextKey.of("jsc.cli.package.pacman.synchronizing",
                ":: Synchronizing package databases (%s) ... done");
        private static final TextKey READING_LISTS = TextKey.of("jsc.cli.package.reading_lists",
                "Reading package lists from %s ... Done");
        private static final TextKey SOURCE_HIT = TextKey.of("jsc.cli.package.source_hit",
                "Hit:%s http://%s InRelease");
        private static final TextKey SOURCE_ERR = TextKey.of("jsc.cli.package.source_err",
                "Err:%s http://%s  Could not resolve the name");
        private static final TextKey SOURCE_HOLDS = TextKey.of("jsc.cli.package.source_holds",
                "N: %s holds %s of %s packages;");
        private static final TextKey SOURCE_REST = TextKey.of("jsc.cli.package.source_rest",
                "N: the rest come from %s.");
        private static final TextKey SOURCE_REST_OTHER = TextKey.of("jsc.cli.package.source_rest_other",
                "N: the rest come from the network's other Mirror, which goes by the same name.");
        private static final TextKey UPDATING_CATALOGUE = TextKey.of("jsc.cli.package.pkg.updating_catalogue",
                "Updating Mirror repository catalogue...");
        private static final TextKey CATALOGUE_UP_TO_DATE = TextKey.of("jsc.cli.package.pkg.catalogue_up_to_date",
                "Mirror repository is up to date.");
        private static final TextKey RESOLVING = TextKey.of("jsc.cli.package.resolving",
                "Resolving %s ...");
        /* A package's name, marked when this computer has it or another player wrote it. */
        private static final TextKey INSTALLED_TAG = TextKey.of("jsc.cli.package.installed_tag", "%s  [installed]");
        private static final TextKey COMMUNITY_TAG = TextKey.of("jsc.cli.package.community_tag", "%s  [community]");
        private static final TextKey NO_MATCH = TextKey.of("jsc.cli.package.no_match", "no packages match '%s'");
        private static final TextKey NONE_INSTALLED = TextKey.of("jsc.cli.package.none_installed",
                "no packages installed");
        /* What a dry run answers. */
        private static final TextKey WOULD_INSTALL = TextKey.of("jsc.cli.package.would_install",
                "%s would be installed. This was a dry run: nothing was.");
        private static final TextKey WOULD_REMOVE = TextKey.of("jsc.cli.package.would_remove",
                "%s would be removed. This was a dry run: nothing was.");
        private static final TextKey ALREADY_HERE = TextKey.of("jsc.cli.package.already_here",
                "%s is installed already: nothing would change.");
        /*
         * How each manager is told to say what it would do and do nothing: its option of one letter, alone or with
         * others behind one dash ({@code -pv}), and its options in full.
         */
        private static final Map<PackageManagerKind, DryRun> DRY_RUNS = Map.of(
                PackageManagerKind.APT, new DryRun("s", Set.of("--simulate", "--just-print", "--dry-run", "--recon",
                        "--no-act")),
                PackageManagerKind.DNF, new DryRun("", Set.of("--assumeno")),
                PackageManagerKind.PACMAN, new DryRun("p", Set.of("--print")),
                PackageManagerKind.EMERGE, new DryRun("p", Set.of("--pretend")),
                PackageManagerKind.PKG, new DryRun("n", Set.of("--dry-run")),
                PackageManagerKind.PKG_ADD, new DryRun("n", Set.of()),
                PackageManagerKind.KEG, new DryRun("n", Set.of("--dry-run")),
                PackageManagerKind.IPS, new DryRun("n", Set.of()),
                PackageManagerKind.SWINSTALL, new DryRun("p", Set.of()),
                PackageManagerKind.NIX, new DryRun("", Set.of("--dry-run")));

        /* A manager's options for a dry run: its letter, empty for one with none, and its words. */
        private record DryRun(String letter, Set<String> words) {

            boolean is(final String word) {
                return words.contains(word) || !letter.isEmpty() && word.length() > 1 && word.charAt(0) == '-'
                        && word.charAt(1) != '-' && word.contains(letter);
            }
        }

        PackageManagerCommand(final PackageManagerKind kind) {
            this(kind, kind.command());
        }

        /** One of the tools a manager is typed as, which OpenBSD's is: pkg_add, pkg_delete and pkg_info. */
        PackageManagerCommand(final PackageManagerKind kind, final String name) {
            this.kind = kind;
            this.name = name;
        }

        /*
         * Each manager is its own system's, and reaches the Mirror over the network; off one it is still there and
         * says it cannot reach the Mirror, rather than being a word the prompt does not know.
         */
        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS).forManager(this.kind);
        }

        @Override public String name() { return name; }

        @Override public CommandGroup group() { return CommandGroup.SOFTWARE; }

        @Override public Text summary() { return SUMMARY.text(); }

        /*
         * Removal is listed here on purpose: a verb the shell accepts but never advertises may as well
         * not exist, since the only way to find it is to already know it.
         */
        @Override public Text usage() {
            return switch (kind) {
                case PACMAN -> USAGE_PACMAN.text();
                case EMERGE -> USAGE_EMERGE.text();
                case PKG -> USAGE_PKG.text();
                case KEG -> USAGE_KEG.text();
                case PKG_ADD -> switch (name) {
                    case "pkg_delete" -> USAGE_PKG_DELETE.text();
                    case "pkg_info" -> USAGE_PKG_INFO.text();
                    default -> USAGE_PKG_ADD.text();
                };
                case PKGADD -> switch (name) {
                    case "pkgrm" -> USAGE_PKGRM.text();
                    case "pkginfo" -> USAGE_PKGINFO.text();
                    default -> USAGE_PKGADD.text();
                };
                case IPS -> USAGE_IPS.text();
                case SWINSTALL -> switch (name) {
                    case "swremove" -> USAGE_SWREMOVE.text();
                    case "swlist" -> USAGE_SWLIST.text();
                    default -> USAGE_SWINSTALL.text();
                };
                case NIX -> USAGE_NIX.text();
                default -> USAGE.text();
            };
        }

        /*
         * Every manager is read by its own usage, whose package, formula or bundle is one of those the computer has
         * after a verb that takes one off, and one of the Mirror's after any other.
         */
        @Override public Offered next(final WordAt at) {
            final Function<WordAt, Offered> named = REMOVERS.contains(name) || at.has(REMOVES)
                    ? MachineNames::installed : MachineNames::packages;
            return at.following(usage().english(), options(), Map.of("package", named, "formula", named, "bundle",
                    named));
        }

        /*
         * keg came to Quince OS X with the Standard: on a machine of the ages before it, Quince OS X installs from its
         * packages and its discs alone.
         */
        @Override public boolean available(final ICliComputer computer) {
            return computer.packageManager() == kind
                    && (kind != PackageManagerKind.KEG || !computer.era().isAtMost(HardwareEra.TRANSITION));
        }

        @Override public void run(final CliContext ctx) {
            final String verb = ctx.hasArgs() ? ctx.arg(0) : "";
            final String arg = ctx.argCount() > 1 ? ctx.rest(1) : "";
            switch (kind) {
                case PACMAN -> {
                    switch (verb) {
                        case "-S" -> install(ctx, arg, false);
                        case "-Ss" -> search(ctx, arg);
                        case "-Q" -> installed(ctx);
                        case "-Qu" -> upgradable(ctx);
                        case "-Sy" -> sync(ctx);
                        case "-Syu", "-Su" -> upgrade(ctx);
                        case "-R", "-Rs", "-Rns" -> remove(ctx, arg);
                        default -> ctx.out().error(usageLine());
                    }
                }
                case EMERGE -> {
                    switch (verb) {
                        case "--search", "-s" -> search(ctx, arg);
                        case "--sync" -> sync(ctx);
                        // @world after it is every package, which is all an upgrade here ever brings up.
                        case "--update", "-u", "-uDN", "-avuDN" -> upgrade(ctx);
                        // The same with --pretend in front: what it would merge, and nothing merged.
                        case "-pvuD", "-puD", "-pvuDN", "-puDN" -> upgradable(ctx);
                        case "" -> ctx.out().error(usageLine());
                        case "--ask", "-a", "-av" -> install(ctx, arg, true);
                        case "--unmerge", "-C", "--depclean", "-c" -> remove(ctx, arg);
                        default -> install(ctx, ctx.rest(0), false);
                    }
                }
                case KEG -> {
                    // keg's words, after Homebrew's: a formula is uninstalled, and what is installed is listed.
                    switch (verb) {
                        case "install" -> install(ctx, arg, false);
                        case "search" -> search(ctx, arg);
                        case "list" -> installed(ctx);
                        case "update" -> sync(ctx);
                        case "upgrade" -> upgrade(ctx);
                        case "outdated" -> upgradable(ctx);
                        case "uninstall", "remove", "rm" -> remove(ctx, arg);
                        default -> ctx.out().error(usageLine());
                    }
                }
                case PKG_ADD -> {
                    // OpenBSD's three tools: pkg_add brings and upgrades, pkg_delete takes off, pkg_info lists.
                    switch (name) {
                        case "pkg_delete" -> remove(ctx, ctx.hasArgs() ? ctx.rest(0) : "");
                        case "pkg_info" -> {
                            if (verb.equals("-Q")) {
                                search(ctx, arg);
                            } else {
                                installed(ctx);
                            }
                        }
                        default -> {
                            if (verb.equals("-u")) {
                                upgrade(ctx);
                            } else if (verb.equals("-un") || verb.equals("-nu")) {
                                // -n is pkg_add's dry run: what -u would bring up, and nothing brought.
                                upgradable(ctx);
                            } else {
                                install(ctx, ctx.hasArgs() ? ctx.rest(0) : "", false);
                            }
                        }
                    }
                }
                case PKGADD -> this.runSvr4(ctx, verb, arg);
                case SWINSTALL -> this.runDistributor(ctx, verb);
                case NIX -> {
                    // nix-env's flags; a package is named by its attribute, nixos.vim, which is the program's name.
                    switch (verb) {
                        case "-iA", "-i", "--install" -> install(ctx, arg, false);
                        case "-e", "--uninstall" -> remove(ctx, arg);
                        case "-q", "--query" -> installed(ctx);
                        case "-qa" -> search(ctx, arg);
                        case "-u", "--upgrade" -> upgrade(ctx);
                        default -> ctx.out().error(usageLine());
                    }
                }
                case PKG, IPS -> {
                    /*
                     * FreeBSD's pkg and Prophet's pkg share a name and most words: a package is deleted or
                     * uninstalled, and what is installed is info or a list. IPS refreshes its catalogue and its
                     * update brings the whole image up, where FreeBSD's update only reads the catalogue.
                     */
                    switch (verb) {
                        case "install", "add" -> install(ctx, arg, false);
                        case "search" -> search(ctx, arg);
                        case "info", "query", "list" -> installed(ctx);
                        case "refresh" -> sync(ctx);
                        case "update" -> {
                            if (kind == PackageManagerKind.IPS) {
                                upgrade(ctx);
                            } else {
                                sync(ctx);
                            }
                        }
                        case "upgrade" -> upgrade(ctx);
                        // Compared against the remote repository and only what is behind it, as -vRL= asks.
                        case "version" -> upgradable(ctx);
                        case "delete", "remove", "uninstall" -> remove(ctx, arg);
                        default -> ctx.out().error(usageLine());
                    }
                }
                default -> {
                    switch (verb) {
                        case "install" -> install(ctx, arg, false);
                        case "search" -> search(ctx, arg);
                        case "list" -> {
                            if (arg.trim().equals("--upgradable")) {
                                upgradable(ctx);
                            } else {
                                installed(ctx);
                            }
                        }
                        // dnf's own word for the list of what the repository has newer.
                        case "check-update" -> upgradable(ctx);
                        // apt's update reads the lists and its upgrade installs; dnf's two words both install.
                        case "update" -> {
                            if (kind == PackageManagerKind.DNF) {
                                upgrade(ctx);
                            } else {
                                sync(ctx);
                            }
                        }
                        case "upgrade", "full-upgrade", "dist-upgrade" -> upgrade(ctx);
                        case "remove", "purge", "erase" -> remove(ctx, arg);
                        default -> ctx.out().error(usageLine());
                    }
                }
            }
        }

        /** How this manager is typed, said when it was typed some other way. */
        private Text usageLine() {
            return CliTexts.USAGE.with(name, usage());
        }

        /*
         * Solarix's three tools, as SVR4 had them: pkgadd adds a package, from the device -d names or else by its name
         * alone, pkgrm removes one, and pkginfo lists what is installed, or looks one up with -l.
         */
        private void runSvr4(final CliContext ctx, final String verb, final String arg) {
            switch (name) {
                case "pkgrm" -> remove(ctx, ctx.hasArgs() ? ctx.rest(0) : "");
                case "pkginfo" -> {
                    if (verb.equals("-l")) {
                        search(ctx, arg);
                    } else {
                        installed(ctx);
                    }
                }
                default -> {
                    final String device = verb.equals("-d") ? CliContext.firstWord(arg) : "";
                    if (device.startsWith("/")) {
                        addFromDisc(ctx, device, CliContext.after(arg, 1));
                    } else {
                        install(ctx, verb.equals("-d") ? afterDevice(arg) : ctx.hasArgs() ? ctx.rest(0) : "", false);
                    }
                }
            }
        }

        /* The packages named after the device -d takes; the one word there is, when it is alone, is the package. */
        private static String afterDevice(final String words) {
            final String trimmed = words.trim();
            return trimmed.substring(trimmed.indexOf(' ') + 1);
        }

        /*
         * pkgadd -d /cdrom: a folder for a device is the disc in the drive, whose package is added when it is named or
         * when it holds no other; one that holds several says which they are, and is asked for one of them.
         */
        private static void addFromDisc(final CliContext ctx, final String device, final String named) {
            final List<ICliComputer.ProgramInfo> held = ctx.computer().programsOnMedia();
            if (held.isEmpty()) {
                ctx.out().error(NO_PACKAGES.with(device));
                return;
            }
            final List<String> asked = named.isBlank() && held.size() == 1 ? List.of(held.getFirst().name())
                    : List.of(named.trim().split("\\s+"));
            if (named.isBlank() && held.size() > 1) {
                ctx.out().line(AVAILABLE);
                for (int i = 0; i < held.size(); i++) {
                    ctx.out().line("  " + (i + 1) + "  " + held.get(i).name());
                }
                ctx.out().dim(NAME_ONE.with(device));
                return;
            }
            for (final String one : asked) {
                final ICliComputer.OpResult result = ctx.computer().install(one);
                ctx.out().styled(result.message(), result.ok() ? CliStyle.OK : CliStyle.ERROR);
            }
        }

        /*
         * PK-UX's Software Distributor: swinstall installs a bundle from the depot -s names, swremove takes one off,
         * and swlist lists what is installed, or the depot's bundles with -a.
         */
        private void runDistributor(final CliContext ctx, final String verb) {
            switch (name) {
                case "swremove" -> remove(ctx, ctx.hasArgs() ? ctx.rest(0) : "");
                case "swlist" -> {
                    if (verb.equals("-a")) {
                        search(ctx, ctx.argCount() > 1 ? ctx.rest(1) : "");
                    } else {
                        installed(ctx);
                    }
                }
                default -> {
                    // The depot is the Mirror whatever it is called, so the bundle is the word beside it; -p previews.
                    final String typed = ctx.hasArgs() ? ctx.rest(0) : "";
                    final List<String> bundles = new ArrayList<>();
                    for (int at = 0; at < ctx.argCount(); at++) {
                        if (ctx.arg(at).equals("-s")) {
                            at++;
                        } else if (!ctx.arg(at).startsWith("-")) {
                            bundles.add(ctx.arg(at));
                        }
                    }
                    // Named after -s alone, it is the bundle there is.
                    install(ctx, (dryRun(typed) ? "-p " : "")
                            + (bundles.isEmpty() ? lastWord(typed) : String.join(" ", bundles)), false);
                }
            }
        }

        /* The package named last on the line, after the device or depot it comes from when one is named. */
        private static String lastWord(final String words) {
            final String trimmed = words.trim();
            return trimmed.substring(trimmed.lastIndexOf(' ') + 1);
        }

        /* A Nix attribute as nix-env -iA takes it, nixos.vim, read as the package it names. */
        private static String attribute(final String arg) {
            final String trimmed = arg.trim();
            return trimmed.startsWith("nixos.") ? trimmed.substring("nixos.".length())
                    : trimmed.startsWith("nixpkgs.") ? trimmed.substring("nixpkgs.".length()) : trimmed;
        }

        private void sync(final CliContext ctx) {
            if (!ctx.computer().mirrorReachable()) {
                ctx.out().error(noMirror());
                ctx.out().dim(NOT_ON_A_MIRROR);
                return;
            }
            if (kind == PackageManagerKind.PKG) {
                catalogue(ctx);
                ctx.out().line(ALL_UP_TO_DATE);
                return;
            }
            final List<ICliPackages.SourceState> sources = ctx.computer().mirrorSources();
            if (kind == PackageManagerKind.APT) {
                // apt reads each source of its list in turn, numbered, and says the one that did not answer.
                for (int i = 0; i < sources.size(); i++) {
                    final ICliPackages.SourceState source = sources.get(i);
                    ctx.out().dim((source.up() ? SOURCE_HIT : SOURCE_ERR).with(i + 1, source.host()));
                }
            }
            ctx.out().dim(readingLists(ctx));
            // What the first mirror lacks, and where the rest come from (computers/docs/design/internet.md).
            final ICliPackages.SourceState first = sources.isEmpty() ? null : sources.getFirst();
            if (first != null && first.up() && first.held() < first.total()) {
                ctx.out().dim(SOURCE_HOLDS.with(first.host(), first.held(), first.total()));
                // Two computers nobody named may go by one name: then the other is only the other one.
                sources.stream().skip(1).filter(ICliPackages.SourceState::up).findFirst().ifPresent(other ->
                        ctx.out().dim(other.host().equals(first.host()) ? SOURCE_REST_OTHER.text()
                                : SOURCE_REST.with(other.host())));
            }
        }

        /**
         * Reads the repository and brings every installed package up to the version it serves, the one verb of each
         * manager that installs what moved on: a compiler updated this way knows the language's newer version.
         */
        private void upgrade(final CliContext ctx) {
            if (dryRun(ctx.rest(0))) {
                // Told only to say what it would do, it lists what there is to bring up and brings none of it.
                upgradable(ctx);
                return;
            }
            if (!ctx.computer().mirrorReachable()) {
                ctx.out().error(noMirror());
                ctx.out().dim(NOT_ON_A_MIRROR);
                return;
            }
            if (kind == PackageManagerKind.PKG) {
                catalogue(ctx);
            } else if (kind != PackageManagerKind.PKG_ADD) {
                ctx.out().dim(readingLists(ctx));
            }
            final ICliComputer.OpResult updated = ctx.computer().packageUpdate();
            if (!updated.ok()) {
                ctx.out().error(updated.message());
                return;
            }
            done(ctx, updated.message());
        }

        /**
         * Lists what the Mirror has newer than what is installed, the way this manager's own command for it does, and
         * installs nothing: each manager's mark for an update, as Settings has its own
         * (computers/docs/design/programs.md).
         */
        private void upgradable(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            if (!computer.mirrorReachable()) {
                ctx.out().error(noMirror());
                ctx.out().dim(NOT_ON_A_MIRROR);
                return;
            }
            final String arch = KernelNames.architecture(computer.platform(), computer.processorBits(),
                    computer.processorIsa());
            for (final Text line : PackageManagerVoices.upgradable(kind, computer.packageUpdates(), arch)) {
                ctx.out().line(line);
            }
        }

        /** What this manager says as it reads the lists of the Mirror that answers, by the Mirror's address. */
        private Text readingLists(final CliContext ctx) {
            return (kind == PackageManagerKind.PACMAN ? SYNCHRONIZING : READING_LISTS)
                    .with(ctx.computer().mirrorAddress());
        }

        /** What pkg says before anything that reads the repository, which is that it looked at it first. */
        private static void catalogue(final CliContext ctx) {
            ctx.out().line(UPDATING_CATALOGUE);
            ctx.out().line(CATALOGUE_UP_TO_DATE);
        }

        /**
         * The Mirror that could not be read, the way this manager opens such a line: pkg names itself, and OpenBSD's
         * tools name the tool and the address they asked.
         */
        private Text noMirror() {
            return switch (kind) {
                case APT -> ERR.with(NO_MIRROR);
                case PKG_ADD -> CliTexts.SAID_BY.with(name, PKG_ADD_NO_MIRROR);
                default -> refusal(NO_MIRROR.text());
            };
        }

        /** A package the manager would not install or remove, opened in its own way too. */
        private Text refusal(final Text why) {
            return switch (kind) {
                case PACMAN, NIX -> ERROR_LINE.with(why);
                case DNF, KEG -> ERROR_TITLED.with(why);
                case EMERGE -> ERROR_MARKED.with(why);
                case SWINSTALL -> ERROR_IN_CAPITALS.with(why);
                case PKG, PKG_ADD, PKGADD, IPS -> CliTexts.SAID_BY.with(name, why);
                default -> REFUSED.with(why);
            };
        }

        /**
         * Installs the packages named, one after the other, passing over whatever options were typed round them. As
         * the real ones do, each name is looked up before anything is fetched, and one that is no package stops them
         * all.
         *
         * @param ask whether the manager was told to list what it would do and ask first
         */
        private void install(final CliContext ctx, final String typed, final boolean ask) {
            final List<String> packages = packagesIn(typed);
            if (packages.isEmpty()) {
                ctx.out().error(usageLine());
                return;
            }
            if (dryRun(typed)) {
                packages.forEach(pkg -> wouldInstall(ctx, pkg));
                return;
            }
            final ICliComputer computer = ctx.computer();
            if (packages.size() == 1 || !computer.mirrorReachable() && kind != PackageManagerKind.PKG_ADD) {
                installOne(ctx, packages.getFirst(), ask);
                return;
            }
            // pkg_add takes a package from a disc too, which it finds as it comes to it.
            final List<String> unknown = kind == PackageManagerKind.PKG_ADD ? List.of()
                    : packages.stream().filter(pkg -> !computer.packageServed(pkg)).toList();
            if (!unknown.isEmpty()) {
                unknown.forEach(pkg -> ctx.out().error(refusal(ICliPackages.UNABLE_TO_LOCATE.with(pkg))));
                return;
            }
            ctx.out().start(new PackageRun(computer, packages,
                    (pkg, out) -> installOne(new CliContext(ctx.args(), computer, out, ctx.shell()), pkg, ask)));
        }

        /* Installs one package, as the manager was asked. */
        private void installOne(final CliContext ctx, final String pkg, final boolean ask) {
            if (kind == PackageManagerKind.PKG_ADD && fromDisc(ctx, pkg)) {
                return;
            }
            final ICliPackages.Installing result = ctx.computer().packageInstall(pkg, ask);
            if (result.tool() != null) {
                // A manager that builds what it installs holds the terminal from here until the build is over.
                ctx.out().start(result.tool());
                return;
            }
            if (kind == PackageManagerKind.PKG) {
                ctx.out().line(UPDATING_CATALOGUE);
                if (result.ok()) {
                    ctx.out().line(CATALOGUE_UP_TO_DATE);
                }
            } else if (kind != PackageManagerKind.PKG_ADD) {
                // pkg_add opens with the line its own voice gives, which says what it read first.
                ctx.out().dim(RESOLVING.with(ctx.computer().mirrorAddress()));
            }
            if (result.ok()) {
                done(ctx, result.message());
                // The Data Compressor acts on bay drives alone, which a server with none never gives it.
                if (DATA_COMPRESSOR.contains(pkg.toLowerCase(Locale.ROOT))
                        && DatacompCommand.bayDrives(ctx.computer()) == 0) {
                    ctx.out().styled(DatacompCommand.INSTALLED_NO_BAYS.with(ctx.computer().hostname()),
                            CliStyle.WARN);
                }
            } else {
                ctx.out().error(refusal(result.message()));
            }
        }

        /*
         * pkg_add reads a package from a disc as well as from the Mirror, as it reads from any place it is given: a
         * path names the package on a disc in a drive, and a name the Mirror does not serve is looked for on one. True
         * when it was taken from a disc; otherwise the Mirror is asked, and says what it says.
         */
        private static boolean fromDisc(final CliContext ctx, final String typed) {
            final String file = typed.substring(typed.lastIndexOf('/') + 1);
            final String name = file.endsWith(".tgz") ? file.substring(0, file.length() - ".tgz".length()) : file;
            final boolean path = typed.indexOf('/') >= 0;
            if (!path && ctx.computer().mirrorReachable() && ctx.computer().packagesAvailable().stream()
                    .anyMatch(p -> p.name().equalsIgnoreCase(name))) {
                return false;
            }
            final ICliComputer.OpResult result = ctx.computer().install(name);
            if (!result.ok() && !path) {
                return false;
            }
            ctx.out().styled(result.message(), result.ok() ? CliStyle.OK : CliStyle.ERROR);
            return true;
        }

        /* The packages a line names, each once and in its order, whatever options are typed round them. */
        private List<String> packagesIn(final String typed) {
            final Set<String> named = new LinkedHashSet<>();
            for (final String word : typed.trim().split("\\s+")) {
                if (!word.isEmpty() && !word.startsWith("-")) {
                    named.add(kind == PackageManagerKind.NIX ? attribute(word) : word);
                }
            }
            return List.copyOf(named);
        }

        /* Whether an option on the line has the manager say what it would do and do nothing. */
        private boolean dryRun(final String typed) {
            final DryRun switches = DRY_RUNS.get(kind);
            if (switches != null) {
                for (final String word : typed.trim().split("\\s+")) {
                    if (switches.is(word)) {
                        return true;
                    }
                }
            }
            return false;
        }

        /* What installing {@code pkg} would bring, off the Mirror's list, with nothing brought. */
        private void wouldInstall(final CliContext ctx, final String pkg) {
            if (pkg.startsWith("@")) {
                // A set of packages, @world, is everything there is to bring up.
                upgradable(ctx);
                return;
            }
            if (!ctx.computer().mirrorReachable()) {
                ctx.out().error(noMirror());
                ctx.out().dim(NOT_ON_A_MIRROR);
                return;
            }
            for (final ICliComputer.PackageInfo p : ctx.computer().packagesAvailable()) {
                if (p.name().equalsIgnoreCase(pkg)) {
                    ctx.out().line((p.installed() ? ALREADY_HERE : WOULD_INSTALL).with(p.name()));
                    return;
                }
            }
            ctx.out().error(NO_MATCH.with(pkg));
        }

        /* What removing {@code pkg} would take off, with nothing taken. */
        private void wouldRemove(final CliContext ctx, final String pkg) {
            for (final ICliComputer.PackageInfo p : ctx.computer().packagesInstalled()) {
                if (p.name().equalsIgnoreCase(pkg)) {
                    ctx.out().line(WOULD_REMOVE.with(p.name()));
                    return;
                }
            }
            ctx.out().error(NO_MATCH.with(pkg));
        }

        /* Takes off the packages named, one after the other, whatever options are typed round them. */
        private void remove(final CliContext ctx, final String typed) {
            final List<String> packages = packagesIn(typed);
            if (packages.isEmpty()) {
                ctx.out().error(usageLine());
                return;
            }
            if (dryRun(typed)) {
                packages.forEach(pkg -> wouldRemove(ctx, pkg));
                return;
            }
            if (packages.size() == 1) {
                removeOne(ctx, packages.getFirst());
                return;
            }
            final ICliComputer computer = ctx.computer();
            ctx.out().start(new PackageRun(computer, packages,
                    (pkg, out) -> removeOne(new CliContext(ctx.args(), computer, out, ctx.shell()), pkg)));
        }

        private void removeOne(final CliContext ctx, final String pkg) {
            final ICliComputer.OpResult result = ctx.computer().packageRemove(pkg);
            if (result.ok()) {
                done(ctx, result.message());
            } else {
                ctx.out().error(refusal(result.message()));
            }
        }

        private void search(final CliContext ctx, final String term) {
            if (!ctx.computer().mirrorReachable()) {
                ctx.out().error(noMirror());
                return;
            }
            final String needle = term.trim().toLowerCase(Locale.ROOT);
            boolean any = false;
            for (final ICliComputer.PackageInfo p : ctx.computer().packagesAvailable()) {
                if (!p.matches(needle)) {
                    continue;
                }
                any = true;
                final Text named = p.installed() ? INSTALLED_TAG.with(p.name())
                        : p.community() ? COMMUNITY_TAG.with(p.name()) : Text.literal(p.name());
                ctx.out().row(named, Text.literal(p.description()));
            }
            if (!any) {
                ctx.out().dim(NO_MATCH.with(needle));
            }
        }

        /* What the machine has, read from the machine, so it is listed off the network as well. */
        private void installed(final CliContext ctx) {
            final List<ICliComputer.PackageInfo> installed = ctx.computer().packagesInstalled();
            for (final ICliComputer.PackageInfo p : installed) {
                ctx.out().row(p.name(), p.description());
            }
            if (installed.isEmpty()) {
                ctx.out().dim(NONE_INSTALLED);
            }
        }
    }
}
