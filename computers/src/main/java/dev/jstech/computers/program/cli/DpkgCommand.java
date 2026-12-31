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
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Glob;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * {@code dpkg}, what Debian, Ubuntu and Mint keep their packages with under {@code apt}
 * (computers/docs/design/programs.md): it knows only what is installed here, so it answers with no Mirror, and fetches
 * nothing. It lists the packages, tells of one, lists the files of one, says whose a file is, and takes one off. A
 * package comes as a name from the Mirror and never as a file, so there is none for its {@code -i} to install.
 */
@TextHolder
final class DpkgCommand implements ICliCommand {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.dpkg.summary",
            "look into the packages installed on this computer");
    private static final TextKey USAGE = TextKey.of("jsc.cli.dpkg.usage",
            "-l [pattern] | -s <package> | -L <package> | -S <file> | -r <package> | --print-architecture");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.dpkg.about", "What apt puts packages in with: it keeps"
            + " the list of what is installed here, and answers with no network. To fetch a package, use apt.");
    private static final TextKey OPTION_LIST = TextKey.of("jsc.cli.dpkg.option.list",
            "list the packages installed, all of them or the ones a pattern such as gn* names");
    private static final TextKey OPTION_STATUS = TextKey.of("jsc.cli.dpkg.option.status", "tell of one package");
    private static final TextKey OPTION_FILES = TextKey.of("jsc.cli.dpkg.option.files", "list the files of a package");
    private static final TextKey OPTION_OWNER = TextKey.of("jsc.cli.dpkg.option.owner",
            "say which package a file came with");
    private static final TextKey OPTION_REMOVE = TextKey.of("jsc.cli.dpkg.option.remove", "take a package off");
    private static final TextKey OPTION_ARCH = TextKey.of("jsc.cli.dpkg.option.arch",
            "print the architecture packages here are built for");
    private static final TextKey LIST_EXAMPLE = TextKey.of("jsc.cli.dpkg.example.list", "what is installed here");
    private static final TextKey NOT_INSTALLED = TextKey.of("jsc.cli.dpkg.not_installed",
            "dpkg-query: package '%s' is not installed");
    private static final TextKey NO_MATCH = TextKey.of("jsc.cli.dpkg.no_match",
            "dpkg-query: no packages found matching %s");
    private static final TextKey NO_OWNER = TextKey.of("jsc.cli.dpkg.no_owner",
            "dpkg-query: no path found matching pattern %s");
    private static final TextKey NO_ARCHIVE = TextKey.of("jsc.cli.dpkg.no_archive",
            "dpkg: error: cannot access archive '%s': packages come by name from the Mirror, with apt install");
    /* What a Debian calls each processor a Linux names otherwise. */
    private static final Map<String, String> ARCHES = Map.of("x86_64", "amd64", "i686", "i386", "aarch64", "arm64",
            "armv7l", "armhf", "ppc", "powerpc");
    private static final String BIN = "/usr/bin/";
    private static final String SHARE = "/usr/share/";
    private static final String NO_VERSION = "1.0";
    private static final int NAME_W = 18;
    private static final int VERSION_W = 9;

    @Override
    public CommandScope scope() {
        return CommandScope.on(Platform.LINUX).forManager(PackageManagerKind.APT);
    }

    @Override
    public String name() {
        return "dpkg";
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
        return USAGE.text();
    }

    @Override
    public List<Text> description() {
        return List.of(ABOUT.text());
    }

    @Override
    public List<Option> options() {
        return List.of(new Option("-l", OPTION_LIST), new Option("-s", OPTION_STATUS),
                new Option("-L", OPTION_FILES), new Option("-S", OPTION_OWNER), new Option("-r", OPTION_REMOVE),
                new Option("--print-architecture", OPTION_ARCH));
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("dpkg -l", LIST_EXAMPLE));
    }

    @Override
    public List<String> seeAlso() {
        return List.of("apt");
    }

    @Override
    public Offered next(final WordAt at) {
        return at.following("(-l | -s | -L | -S | -r) [<package>]", Map.of("package", MachineNames::installed));
    }

    @Override
    public void run(final CliContext ctx) {
        final String named = ctx.arg(1);
        switch (ctx.hasArgs() ? ctx.arg(0) : "") {
            case "-l", "--list" -> list(ctx, named);
            case "--print-architecture" -> ctx.out().line(architecture(ctx.computer()));
            case "-s", "--status" -> withPackage(ctx, named, DpkgCommand::status);
            case "-L", "--listfiles" -> withPackage(ctx, named,
                    (on, one) -> files(on.computer(), one).forEach(on.out()::line));
            case "-S", "--search" -> owner(ctx, named);
            case "-r", "-P", "--remove", "--purge" -> withPackage(ctx, named, (on, one) -> {
                final ICliComputer.OpResult gone = on.computer().packageRemove(one.name());
                on.out().styled(gone.message(), gone.ok() ? CliStyle.OK : CliStyle.ERROR);
            });
            case "-i", "--install" -> ctx.out().error(NO_ARCHIVE.with(named));
            default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
        }
    }

    /* The table the real one prints, its flags and all, which reads the same in every language. */
    private static void list(final CliContext ctx, final String pattern) {
        final String arch = architecture(ctx.computer());
        final List<ICliComputer.PackageInfo> found = ctx.computer().packagesInstalled().stream()
                .filter(one -> pattern.isEmpty() || Glob.matches(pattern, one.name(), true)).toList();
        if (found.isEmpty()) {
            ctx.out().error(NO_MATCH.with(pattern.isEmpty() ? "*" : pattern));
            return;
        }
        ctx.out().line("Desired=Unknown/Install/Remove/Purge/Hold");
        ctx.out().line("| Status=Not/Inst/Conf-files/Unpacked/halF-conf/Half-inst/trig-aWait/Trig-pend");
        ctx.out().line("|/ Err?=(none)/Reinst-required (Status,Err: uppercase=bad)");
        ctx.out().header("||/ " + CliText.pad("Name", NAME_W) + CliText.pad("Version", VERSION_W)
                + CliText.pad("Architecture", 13) + "Description");
        for (final ICliComputer.PackageInfo one : found) {
            ctx.out().line(Text.literal("ii  " + CliText.pad(one.name(), NAME_W)
                    + CliText.pad(version(ctx.computer(), one), VERSION_W) + CliText.pad(arch, 13)
                    + one.description()));
        }
    }

    private static void status(final CliContext ctx, final ICliComputer.PackageInfo one) {
        ctx.out().line("Package: " + one.name());
        ctx.out().line("Status: install ok installed");
        final ProgramSpec spec = Programs.named(one.name());
        if (spec != null) {
            ctx.out().line("Installed-Size: " + CliText.group(spec.minDiskMb() * 1_024L));
        }
        ctx.out().line("Architecture: " + architecture(ctx.computer()));
        ctx.out().line("Version: " + version(ctx.computer(), one));
        ctx.out().line("Description: " + one.description());
    }

    private static void owner(final CliContext ctx, final String path) {
        for (final ICliComputer.PackageInfo one : ctx.computer().packagesInstalled()) {
            if (files(ctx.computer(), one).contains(path)) {
                ctx.out().line(one.name() + ": " + path);
                return;
            }
        }
        ctx.out().error(NO_OWNER.with(path));
    }

    /* The files a package laid: its program, and what is in the folder it shares. */
    private static List<String> files(final ICliComputer computer, final ICliComputer.PackageInfo one) {
        final List<String> out = new ArrayList<>(List.of(BIN + one.name(), SHARE + one.name()));
        for (final ICliComputer.FsEntry entry : computer.listDisk(PosixPath.typed(computer, SHARE + one.name()))
                .entries()) {
            out.add(SHARE + one.name() + "/" + entry.name());
        }
        return out;
    }

    private static String version(final ICliComputer computer, final ICliComputer.PackageInfo one) {
        final ProgramSpec spec = Programs.named(one.name());
        final String kept = spec == null ? "" : computer.installedVersion(spec.id().toString());
        return kept.isEmpty() ? NO_VERSION : kept;
    }

    private static String architecture(final ICliComputer computer) {
        final String linux = KernelNames.architecture(Platform.LINUX, computer.processorBits(),
                computer.processorIsa());
        return ARCHES.getOrDefault(linux, linux);
    }

    private static void withPackage(final CliContext ctx, final String named, final IOnPackage does) {
        for (final ICliComputer.PackageInfo one : ctx.computer().packagesInstalled()) {
            if (one.name().equalsIgnoreCase(named)) {
                does.run(ctx, one);
                return;
            }
        }
        ctx.out().error(named.isEmpty() ? CliTexts.USAGE.with("dpkg", USAGE.text()) : NOT_INSTALLED.with(named));
    }

    /** What is done with a package that is there. */
    @FunctionalInterface
    private interface IOnPackage {
        void run(CliContext ctx, ICliComputer.PackageInfo one);
    }
}
