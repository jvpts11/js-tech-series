/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.ICliCommand;
import dev.jstech.computers.program.cli.ICliComputer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The lines a journey types at a machine's prompt to run every command its system offers, each with arguments that
 * work: the first line the command's manual page gives to try, or, for a command that works on something the machine
 * must have first, a line of a short sequence that makes it (a folder, a file in it, a copy, a move) before the
 * commands that read, rename and remove it. A command whose page gives no line and needs none runs by its name.
 *
 * <p>Some commands end what the journey is doing, and run elsewhere: {@link #ELSEWHERE} names each with where.
 */
public final class JourneyCommands {

    /* What covers a command that puts software on a machine, or takes it off, from what the network serves. */
    private static final String FROM_A_MIRROR = "needs a package mirror on the network: the programs area serves one";

    /** The commands a journey's shell area does not type, each with the area or the reason that covers it. */
    public static final Map<String, String> ELSEWHERE = Map.ofEntries(
            Map.entry("reboot", "restarts the machine: typed last by the client journey"),
            Map.entry("shutdown", "turns the machine off or restarts it: the DOS prompt's tests ask it for each"),
            Map.entry("format", "wipes the system's disk: formatting and reinstalling is the systems area"),
            Map.entry("print", "needs a printer: printing is the peripherals area"),
            Map.entry("taskkill", "stops a running Σ program: the programming area starts one and stops it"),
            Map.entry("install", "needs the program's disc in a linked drive: installing from media is the programs "
                    + "area"),
            Map.entry("uninstall", "takes off what install put on: the programs area installs and removes"),
            Map.entry("pckmgr", "needs a package mirror on the network: the programs area serves one"),
            Map.entry("diskpart", "takes the terminal over with a prompt of its own: the disk tools are the storage "
                    + "area's"),
            Map.entry("fdisk", "takes the terminal over with a menu of its own on MC-DOS and UNIX: the disk tools are "
                    + "the storage area's"),
            Map.entry("nc", "needs a program listening on another computer: the ports tests start one"),
            Map.entry("zlogin", "needs a running zone: the guest zone tests boot one and log in"),
            Map.entry("certutil", "needs a network's exported root certificate: the certificates tests make one"),
            Map.entry("ipf", "loads a rules file the player writes first: the firewall tests write one"),
            Map.entry("wvdial", "needs a modem card and a number to dial: the dial-up tests seat both"),
            Map.entry("pppd", "needs a modem card to answer on: the dial-up tests seat one"),
            Map.entry("ppp", "needs a modem card and a number to dial: the dial-up tests seat both"),
            Map.entry("pppctl", "asks about a call ppp dialled: the dial-up tests dial one"),
            Map.entry("kill", "stops a process by its number: the process tests start one and stop it"),
            Map.entry("end", "stops a process by its number: the MC-NET tests start one and stop it"),
            Map.entry("lp", "needs a printer: printing is the peripherals area"),
            Map.entry("lpstat", "needs a printer: printing is the peripherals area"),
            Map.entry("fsck", "mends a disk of its own: the storage area corrupts one and mends it"),
            Map.entry("bioctl", "asks about an array of disks: the storage area builds one"),
            Map.entry("startx", "needs a desktop installed: the systems area installs one and starts it"),
            Map.entry("rc-service", "starts a service the player wrote: the services tests write one"),
            Map.entry("rc-update", "starts a service the player wrote with the system: the services tests write one"),
            Map.entry("installpkg", "needs a package medium in a drive: the programs area puts one in"),
            Map.entry("make", "builds from the ports tree, fetched first: the programs area fetches it"),
            Map.entry("dpkg", FROM_A_MIRROR), Map.entry("nix-shell", FROM_A_MIRROR),
            Map.entry("portsnap", FROM_A_MIRROR), Map.entry("cvs", FROM_A_MIRROR),
            Map.entry("syspatch", FROM_A_MIRROR), Map.entry("pkg_add", FROM_A_MIRROR),
            Map.entry("pkg_delete", FROM_A_MIRROR), Map.entry("pkgadd", FROM_A_MIRROR),
            Map.entry("pkgrm", FROM_A_MIRROR), Map.entry("pkg", FROM_A_MIRROR), Map.entry("emerge", FROM_A_MIRROR));
    /* The folder a Unix machine's sequence makes and works in. */
    private static final String FOLDER = "journey/";

    /*
     * The sequence of the commands that work on something, for each family of shell: each line leans on the lines
     * before it, in this order, so the folder exists before a file goes in it and a file is copied before the copy is
     * renamed and moved.
     */
    private static final Map<ShellFamily, Map<String, String>> SEQUENCES = Map.of(
            ShellFamily.DOS, dos(), ShellFamily.POSIX, posix(), ShellFamily.NET, net());

    private JourneyCommands() {
    }

    /** The lines to type at {@code computer}'s prompt, in order: the sequence's first, then every other command. */
    public static List<String> lines(final ICliComputer computer) {
        // What its own prompt offers: a Unix machine's file words are no part of the list DOS starts from.
        final List<ICliCommand> commands = CliCommands.commandsFor(computer.shellFamily()).stream()
                .filter(command -> command.available(computer)).sorted(Comparator.comparing(ICliCommand::name)).toList();
        final Set<String> offered = new HashSet<>();
        commands.forEach(command -> offered.add(command.name()));
        final Map<String, String> sequence = SEQUENCES.get(computer.shellFamily());
        final List<String> lines = new ArrayList<>();
        // Droidix's shell makes no folder, so what goes in one stands where the shell does.
        final boolean folders = offered.contains("mkdir");
        // A file of statements is for a network to answer, and a machine on none has no iql either.
        final boolean asks = offered.contains("iql");
        sequence.forEach((name, line) -> {
            if (!line.isEmpty() && offered.contains(name.split("#")[0]) && (asks || !name.equals("run"))) {
                lines.add(folders ? line : line.replace(FOLDER, ""));
            }
        });
        // exit leaves a session on another machine, so it follows one opened on a machine the network has.
        if (offered.contains("ssh") && !computer.reachableHosts().isEmpty()) {
            final String host = computer.reachableHosts().getFirst().hostname();
            lines.add("ssh " + host);
            lines.add("exit");
            // The file the sequence left in its folder goes to the same machine; MC-NET's shell makes none to send.
            if (offered.contains("scp") && computer.shellFamily() != ShellFamily.NET) {
                lines.add("scp " + (computer.shellFamily() == ShellFamily.DOS ? "journey\\query.iql"
                        : folders ? FOLDER + "note.txt" : "note.txt") + " " + host + ":");
            }
        }
        for (final ICliCommand command : commands) {
            if (!ELSEWHERE.containsKey(command.name()) && sequence.keySet().stream()
                    .noneMatch(key -> key.split("#")[0].equals(command.name()))) {
                lines.add(command.examples().isEmpty() ? command.name() : command.examples().getFirst().line());
            }
        }
        return lines;
    }

    private static Map<String, String> posix() {
        final Map<String, String> lines = new LinkedHashMap<>();
        lines.put("mkdir", "mkdir journey");
        lines.put("mkdir#box", "mkdir journey/box");
        lines.put("cd", "cd journey");
        lines.put("cd#back", "cd ..");
        lines.put("echo", "echo hello from the journey > journey/note.txt");
        lines.put("cat", "cat journey/note.txt");
        lines.put("less", "less journey/note.txt");
        lines.put("sed", "sed 's/hello/goodbye/' journey/note.txt");
        lines.put("grep", "grep -n hello journey/note.txt");
        lines.put("cp", "cp journey/note.txt journey/copy.txt");
        lines.put("mv", "mv journey/copy.txt journey/box");
        lines.put("rm", "rm journey/box/copy.txt");
        lines.put("rmdir", "rmdir journey/box");
        lines.put("touch", "touch journey/empty.txt");
        lines.put("vi", "vi journey/note.txt");
        lines.put("vim", "vim journey/note.txt");
        lines.put("ee", "ee journey/note.txt");
        lines.put("write", "write journey/query.iql SELECT 1 Cobblestone");
        lines.put("run", "run journey/query.iql");
        lines.put("iql", "iql SELECT 1 Cobblestone");
        lines.put("open", "open journey/note.txt");
        lines.put("xdg-open", "xdg-open journey/note.txt");
        // The manual's entries go by their names on every system but the Linuxes, and man's own page on them all.
        lines.put("man", "man man");
        lines.put("whatis", "whatis echo");
        lines.put("which", "which echo");
        lines.put("export", "export JOURNEY=begun");
        lines.put("unset", "unset JOURNEY");
        lines.put("sudo", "sudo whoami");
        // Its example sends a craft to the background, which wants a pattern this network has none of.
        lines.put("jobs", "jobs");
        // What each family's own tools read of the machine as it stands.
        lines.put("journalctl", "journalctl -n 5");
        lines.put("systemctl", "systemctl list-units");
        lines.put("pciconf", "pciconf -l -v");
        lines.put("swapctl", "swapctl -l");
        lines.put("apt", "apt list");
        lines.put("dnf", "dnf list");
        lines.put("pacman", "pacman -Q");
        lines.put("keg", "keg list");
        lines.put("nix-env", "nix-env -q");
        lines.put("nixos-rebuild", "nixos-rebuild list-generations");
        // A folder is shared before it is taken off the network, and a JumpStart server made before it names clients.
        lines.put("share", "share journey");
        lines.put("unshare", "unshare journey");
        lines.put("setup_install_server", "setup_install_server");
        lines.put("add_install_client", "add_install_client journey-client");
        lines.put("rm_install_client", "rm_install_client journey-client");
        lines.put("scp", "");
        lines.put("ssh", "");
        lines.put("exit", "");
        return lines;
    }

    private static Map<String, String> net() {
        final Map<String, String> lines = new LinkedHashMap<>();
        lines.put("write", "write notes.txt the cable runs north");
        lines.put("read", "read notes.txt");
        lines.put("seefile", "seefile notes.txt");
        lines.put("findtext", "findtext cable notes.txt");
        lines.put("sortlines", "sortlines notes.txt");
        lines.put("copy", "copy notes.txt more.txt");
        lines.put("rename", "rename more.txt last.txt");
        lines.put("delete", "delete last.txt");
        lines.put("write#query", "write query.iql SELECT 1 Cobblestone");
        lines.put("run", "run query.iql");
        lines.put("findcommand", "findcommand findtext");
        lines.put("netgetter", "netgetter list");
        lines.put("iql", "iql SELECT 1 Cobblestone");
        lines.put("scp", "");
        lines.put("ssh", "");
        lines.put("exit", "");
        return lines;
    }

    private static Map<String, String> dos() {
        final Map<String, String> lines = new LinkedHashMap<>();
        lines.put("mkdir", "mkdir journey");
        lines.put("mkdir#box", "mkdir journey\\box");
        lines.put("write", "write journey\\note.txt hello from the journey");
        lines.put("type", "type journey\\note.txt");
        lines.put("more", "more journey\\note.txt");
        lines.put("find", "find \"hello\" journey\\note.txt");
        lines.put("findstr", "findstr hello journey\\note.txt");
        lines.put("xcopy", "xcopy journey twin /S /Y");
        lines.put("robocopy", "robocopy journey twin /S /Y");
        lines.put("copy", "copy journey\\note.txt journey\\copy.txt");
        lines.put("ren", "ren journey\\copy.txt moved.txt");
        lines.put("move", "move journey\\moved.txt journey\\box");
        lines.put("del", "del journey\\box\\moved.txt");
        lines.put("rmdir", "rmdir journey\\box");
        lines.put("write#query", "write journey\\query.iql SELECT 1 Cobblestone");
        lines.put("run", "run journey\\query.iql");
        lines.put("iql", "iql SELECT 1 Cobblestone");
        lines.put("where", "where dir");
        lines.put("start", "start dir");
        lines.put("del#note", "del journey\\note.txt");
        // ssh, exit and scp are added by the lines themselves: the host is whichever the network has.
        lines.put("scp", "");
        lines.put("ssh", "");
        lines.put("exit", "");
        return lines;
    }
}
