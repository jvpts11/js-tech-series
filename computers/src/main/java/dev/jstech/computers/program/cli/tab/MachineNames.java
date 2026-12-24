/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.SystemdUnits;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.program.cli.ICliCommand;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliWifi;
import dev.jstech.computers.program.cli.man.ManTopics;
import dev.jstech.computers.program.install.LiveInstallState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What a computer can name of itself and of its network, for a word of a command that names one of them: its files,
 * its commands, its packages, its services, the computers it reaches. Each is read where the command that lists it
 * reads it, so nothing is looked for that a listing would not look for, and nothing is offered that is not there.
 */
public final class MachineNames {

    /** The most items of the network offered at once. */
    public static final int MOST_ITEMS = 64;

    /* The words a usage writes for each thing, whichever way the tool's own manual writes it. */
    private static final Map<String, Function<WordAt, Offered>> CALLED = Map.ofEntries(
            Map.entry("file", at -> Offered.anyFile()), Map.entry("files", at -> Offered.anyFile()),
            Map.entry("source", at -> Offered.anyFile()), Map.entry("destination", at -> Offered.anyFile()),
            Map.entry("path", at -> Offered.anyFile()), Map.entry("config", at -> Offered.anyFile()),
            Map.entry("configuration", at -> Offered.anyFile()),
            Map.entry("folder", at -> Offered.folders()), Map.entry("directory", at -> Offered.folders()),
            Map.entry("dir", at -> Offered.folders()),
            Map.entry("command", MachineNames::commands), Map.entry("package", MachineNames::packages),
            Map.entry("service", MachineNames::services), Map.entry("unit", MachineNames::services),
            Map.entry("daemon", MachineNames::services),
            Map.entry("host", MachineNames::hosts), Map.entry("hostname", MachineNames::hosts),
            Map.entry("client", MachineNames::hosts),
            Map.entry("user", at -> Offered.words("root", "player")),
            Map.entry("pid", MachineNames::processes), Map.entry("process", MachineNames::processNames),
            Map.entry("image name", MachineNames::processNames),
            Map.entry("drive", MachineNames::drives), Map.entry("item", MachineNames::items),
            Map.entry("network", MachineNames::wireless), Map.entry("ssid", MachineNames::wireless),
            Map.entry("NAME", MachineNames::variables));
    /* A file of one kind, written as "file.asm", or of several, "file.asm|.sg". */
    private static final Pattern FILE_KIND = Pattern.compile("[a-z]+((?:\\|?\\.[a-z0-9]{2,6})+)");
    /* A number out of a few, written as "1-4". */
    private static final Pattern RANGE = Pattern.compile("(\\d)-(\\d)");

    private MachineNames() {
    }

    /** What a word of a usage stands for on this computer; nothing for one that nobody can list. */
    static Offered called(final String name, final WordAt at) {
        final Function<WordAt, Offered> known = CALLED.get(name);
        if (known != null) {
            return known.apply(at);
        }
        final Matcher kind = FILE_KIND.matcher(name);
        if (kind.matches()) {
            return Offered.filesEnding(Arrays.stream(kind.group(1).split("\\|")).filter(one -> !one.isEmpty())
                    .toList());
        }
        final Matcher range = RANGE.matcher(name);
        if (range.matches()) {
            final List<String> numbers = new ArrayList<>();
            for (char n = range.group(1).charAt(0); n <= range.group(2).charAt(0); n++) {
                numbers.add(String.valueOf(n));
            }
            return Offered.words(numbers);
        }
        Offered offered = Offered.NOTHING;
        if (name.indexOf('|') > 0) {
            for (final String one : name.split("\\|")) {
                offered = offered.and(called(one, at));
            }
        }
        return offered;
    }

    /** Whether a bare word of a usage stands for something this knows. */
    static boolean knows(final String name) {
        return CALLED.containsKey(name) || FILE_KIND.matcher(name).matches();
    }

    /** The commands this computer has here and now, by every word that runs them. */
    public static Offered commands(final WordAt at) {
        final Set<String> words = new LinkedHashSet<>();
        final LiveInstallState live = at.computer().liveInstall();
        for (final ICliCommand command : at.shell().commands()) {
            if (command.available(at.computer()) && (live == null || live.has(command.name()))) {
                words.add(command.name());
                for (final String alias : command.aliases()) {
                    // A question mark runs help, and begins no word anybody would finish.
                    if (Character.isLetterOrDigit(alias.charAt(0))) {
                        words.add(alias);
                    }
                }
            }
        }
        return Offered.words(words);
    }

    /** The pages the manual has: the commands', and the subjects it has pages of its own on. */
    public static Offered manualPages(final WordAt at) {
        return commands(at).and(Offered.words(ManTopics.onPlatform(at.computer().platform()).stream()
                .map(ManTopics.Topic::name).toList()));
    }

    /** The packages the Mirror offers this computer. */
    public static Offered packages(final WordAt at) {
        return Offered.words(at.computer().packagesAvailable().stream().map(ICliComputer.PackageInfo::name).toList());
    }

    /** The packages this computer has. */
    public static Offered installed(final WordAt at) {
        return Offered.words(at.computer().packagesInstalled().stream().filter(ICliComputer.PackageInfo::installed)
                .map(ICliComputer.PackageInfo::name).toList());
    }

    /** The programs on the media in this computer's drives. */
    public static Offered onMedia(final WordAt at) {
        return Offered.words(at.computer().programsOnMedia().stream().map(ICliComputer.ProgramInfo::name).toList());
    }

    /** The services this computer runs: its system's own, and those installed on it. */
    public static Offered services(final WordAt at) {
        final Set<String> names = new LinkedHashSet<>();
        at.computer().units().stream().map(SystemdUnits.Unit::name).forEach(names::add);
        at.computer().daemons().stream().map(OpenBsdServices.Daemon::name).forEach(names::add);
        names.addAll(installedServices(at));
        return Offered.words(names);
    }

    /** The services installed on this computer, by name, without the system's own. */
    public static List<String> installedServices(final WordAt at) {
        return at.computer().serviceReports().stream().map(ServiceReport::unit).map(unit -> unit.name()).toList();
    }

    /** The other computers of the network, by host name, or by address once an address is being typed. */
    public static Offered hosts(final WordAt at) {
        return reachable(at, false);
    }

    /** The other computers of the network that are switched on now. */
    public static Offered runningHosts(final WordAt at) {
        return reachable(at, true);
    }

    /** The processes, each by its number, listed with its name. */
    public static Offered processes(final WordAt at) {
        final List<LineChoice> out = new ArrayList<>();
        for (final ICliComputer.SigmaProcess one : running(at)) {
            final String pid = String.valueOf(one.id());
            out.add(new LineChoice(pid, false, pid + " " + one.name()));
        }
        return Offered.choices(out);
    }

    /** What is running, by name. */
    public static Offered processNames(final WordAt at) {
        final Set<String> names = new LinkedHashSet<>();
        running(at).stream().map(ICliComputer.SigmaProcess::name).forEach(names::add);
        at.computer().liveProcesses().stream().map(LiveProcess::image).forEach(names::add);
        return Offered.words(names);
    }

    /** The programs running here, by number, without the system's own processes. */
    public static Offered programs(final WordAt at) {
        final List<LineChoice> out = new ArrayList<>();
        for (final ICliComputer.SigmaProcess one : at.computer().sigmaProcesses()) {
            final String pid = String.valueOf(one.id());
            out.add(new LineChoice(pid, false, pid + " " + one.name()));
        }
        return Offered.choices(out);
    }

    /** The drives with something in them, by letter and colon. */
    public static Offered drives(final WordAt at) {
        return lettered(at, ' ');
    }

    /** The drives but the one the system runs from, which is the one nothing may be done to while it does. */
    public static Offered otherDrives(final WordAt at) {
        return lettered(at, 'C');
    }

    /** The items of the network whose name begins with what is typed, as many as are worth showing. */
    public static Offered items(final WordAt at) {
        return Offered.words(at.computer().itemsBeginning(at.typed(), MOST_ITEMS));
    }

    /** The wireless networks in reach. */
    public static Offered wireless(final WordAt at) {
        return Offered.words(at.computer().wifiInReach().stream().map(ICliWifi.Wifi::name).distinct().toList());
    }

    /** The folders this computer shares, by the name each is shared under. */
    public static Offered shares(final WordAt at) {
        return Offered.words(at.computer().shares().stream().map(ICliComputer.ShareInfo::name).toList());
    }

    /** The names given a value at this shell. */
    public static Offered variables(final WordAt at) {
        return Offered.words(at.computer().shellVariables().keySet());
    }

    /** The lines this computer was left to run, by number, listed with what each runs. */
    public static Offered jobs(final WordAt at) {
        return Offered.choices(at.computer().jobs().stream().map(job -> new LineChoice(String.valueOf(job.id()), false,
                job.id() + " " + job.line())).toList());
    }

    private static List<ICliComputer.SigmaProcess> running(final WordAt at) {
        final List<ICliComputer.SigmaProcess> out = new ArrayList<>(at.computer().systemProcesses());
        out.addAll(at.computer().sigmaProcesses());
        return out;
    }

    private static Offered reachable(final WordAt at, final boolean on) {
        final boolean address = !at.typed().isEmpty() && Character.isDigit(at.typed().charAt(0));
        final Set<String> names = new LinkedHashSet<>();
        for (final ICliComputer.RemoteHost host : at.computer().reachableHosts()) {
            if (!on || host.running()) {
                names.add(host.hostname());
                if (address) {
                    names.add(host.address());
                }
            }
        }
        return Offered.words(names);
    }

    private static Offered lettered(final WordAt at, final char but) {
        final List<String> out = new ArrayList<>();
        for (final ICliComputer.MountInfo mount : at.computer().mounts()) {
            final char letter = Character.toUpperCase(mount.drive());
            if (mount.ready() && letter != but) {
                out.add(letter + ":");
            }
        }
        return Offered.words(out);
    }
}
