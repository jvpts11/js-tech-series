/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.interac.InteracCommand;
import dev.jstech.computers.program.cli.man.ManCommands;
import dev.jstech.computers.program.cli.menushell.DosShellCommand;
import dev.jstech.computers.program.cli.msd.MsdCommand;
import dev.jstech.computers.program.iql.IqlVerb;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The shell verbs that ship with the mod. Each is a small, self-contained {@link ICliCommand}; add-ons add their own the same way. They talk only to the {@link ICliComputer} facade, so the whole set is exercised in unit tests against a fake computer.
 */
public final class BuiltinCommands {

    private BuiltinCommands() {
    }

    /** The DOS-only verbs: everything else in {@link #all()} is shared with the POSIX shell. */
    private static final Set<String> DOS_ONLY = Set.of(
            "cls", "dir", "cd", "type", "del", "write", "run", "mkdir", "rmdir", "copy", "move", "ren",
            // The POSIX shell formats with mkfs and removes packages through its package manager.
            "format", "uninstall",
            /*
             * pckmgr is the Frames package manager: a Linux distribution keeps apt/dnf/pacman/emerge,
             * and offering both on the same shell would be two doors to one room.
             */
            "pckmgr",
            /*
             * The tools whose names both families use for work that is nearly, but not quite, the same: DOS
             * FIND is text in a file and Unix find is files by name; the switches of SORT and MORE are each
             * family's own. Each shell takes the one that is its own, so neither shadows the other.
             */
            "find", "sort", "more",
            // And the ones whose DOS names are that family's own: the Unix shells have ps, kill, which, date.
            "tasklist", "taskkill", "where", "mem", "date", "tree",
            // A Unix shell prints with lp, and lists what waits with lpstat.
            "print",
            // START and AT are this family's jobs; the Unix systems have & with jobs and crontab.
            "start", "at");

    /** The verbs both shell families share (network, programs, config, maintenance); no DOS file verbs. */
    public static List<ICliCommand> shared() {
        final List<ICliCommand> out = new ArrayList<>();
        for (final ICliCommand command : all()) {
            if (!DOS_ONLY.contains(command.name())) {
                out.add(command);
            }
        }
        return out;
    }

    /** Every built-in command, in the order they appear in {@code help}. */
    public static List<ICliCommand> all() {
        final List<ICliCommand> out = new ArrayList<>(base());
        /*
         * The toolchain's verbs come from the toolchain, so adding one there is enough to have it. Two
         * lists of the same commands is two lists that eventually disagree, and the one that loses is
         * always the one a player types into.
         */
        out.addAll(SigmaCommands.all());
        // The DOS family's own tools for working on lines, which its pipes feed the same way.
        out.addAll(PipeCommands.dos());
        /*
         * listcmd, which is every family's and nobody's: one word that lists all a computer can run, off
         * unless a server turns it on. The DOS family's own way of teaching is HELP and /?, which it keeps.
         */
        out.addAll(ManCommands.dos());
        // The same small tools, under the names and switches this family writes them with.
        out.addAll(MachineToolCommands.dos());
        // Frames' diskpart and MC-DOS's FDISK, which change the disks' partitions.
        out.addAll(DiskToolCommands.dos());
        // And its own way of leaving a machine with work: START and AT.
        out.addAll(JobCommands.dos());
        // PRINT, which prints in the background from a resident part, as this family's own.
        out.addAll(PrintCommands.dos());
        // Giving a name a value, which both families do and only the words differ over.
        out.addAll(VariableCommands.shared());
        // The Frames' second shell, and the names its prompt opens programs by.
        out.addAll(FramesShellCommands.all());
        // The Unix tools that read the process list as a tree and with its figures.
        out.addAll(ProcessToolCommands.all());
        // The hypervisors' own commands: Integrity VM, Logical Domains and KVM.
        out.addAll(VmCommands.all());
        // DTrace, on Solarix 10 and later and on FreeBSD.
        out.addAll(DtraceCommands.all());
        // Solarix's zones, from Solarix 10 on.
        out.addAll(ZoneCommands.all());
        // Solarix's NFS faces on the computer's shares.
        out.addAll(NfsCommands.all());
        // The network tools: addresses, ping, the DNS and the way to a computer, in each system's words.
        out.addAll(InternetCommands.all());
        out.addAll(PortCommands.all());
        out.addAll(FirewallCommands.all());
        out.addAll(WebCommands.all());
        // The dialers: wvdial, poff and pppd on Linux, ppp and pppctl on the BSDs.
        out.addAll(DialUpCommands.all());
        // Solaris JumpStart's install server.
        out.addAll(JumpStartCommands.all());
        // Sun Ray Server Software's utwho.
        out.addAll(SunRayCommands.all());
        // Pakard's GlancePlus at the prompt, and PK-UX's own tools for the machine under it.
        out.addAll(GlanceCommands.all());
        out.addAll(PkuxCommands.all());
        // The driver of an Envya card brings its System Management Interface.
        out.add(new EnvyaSmiCommand());
        // Pakard's Serviceward cluster.
        out.addAll(ServicewardCommands.all());
        // Blockwright's pools, kept from the prompt of the server that runs one.
        out.addAll(PoolCommands.all());
        // Harborer's containers on Linux.
        out.addAll(HarborerCommands.all());
        // Helmsman's cluster on Linux.
        out.addAll(HelmsmanCommands.all());
        // mdadm's RAID 1 arrays on Linux.
        out.addAll(MdadmCommands.all());
        // Courier's playbooks over the network's machines.
        out.addAll(CourierCommands.all());
        return List.copyOf(out);
    }

    private static List<ICliCommand> base() {
        return List.of(
                new ShellCommands.Help(),
                new ShellCommands.Clear(),
                new ShellCommands.Echo(),
                new ShellCommands.Version(),
                new ShellCommands.Whoami(),
                new MachineCommands.Status(),
                new NetworkCommands.Net(),
                /*
                 * What the network holds and what it is doing are words of interac now, not seven loose verbs
                 * of their own: one program for the network, the way one program is what a player opens for it
                 * on a desktop. IQL stays beside it for whoever wants to write a statement out.
                 */
                new NetworkCommands.Operation(),
                new InteracCommand(),
                new MachineCommands.Devices(),
                // The Vintage systems' diagnostics, where they disable a device, having no Device Manager.
                new MsdCommand(),
                // MC-DOS's Defrag, which repairs a corrupted disk on a screen of its own.
                new DefragCommand(),
                // MC-DOS's menu shell, the desktop a machine of its age had none of.
                new DosShellCommand(),
                new NetworkCommands.Ssh(),
                new ScpCommand(),
                // Blockwright's Teracoin miner, once its package is installed, and Ethera's validator client.
                new MinerCommand(),
                new LightkeepCommand(),
                // IMB's tool for the network's quantum computers.
                new QuizkitCommand(),
                new DatacompCommand(),
                new LithoCommand(),
                new NeuralCommand(),
                new MortonCommand(),
                new AutodeckCommand(),
                // Vaultis's archiver and Knot, once each is installed: what a program keeping a log packs and shares.
                new ArkCommand(),
                new KnotCommand(),
                new ShellCommands.Exit(),
                new SoftwareCommands.Pckmgr("pckmgr", Set.of(Platform.FRAMES)),
                new SoftwareCommands.ProgramsList(),
                new SoftwareCommands.Install(),
                new SoftwareCommands.Store(),
                new SoftwareCommands.IqlEngineCommand(),
                new SoftwareCommands.Services(),
                // The Messenger Service's conversations, at the server that keeps them.
                new MsgsvcCommand(),
                new SoftwareCommands.Maint("analyze", IqlVerb.ANALYZE),
                new SoftwareCommands.Maint("reindex", IqlVerb.REINDEX),
                new SoftwareCommands.Maint("vacuum", IqlVerb.VACUUM),
                new MachineCommands.Config(),
                new MachineCommands.Reboot(),
                new ClusterCommand(),
                new SlurryCommand(SlurryCommand.Kind.SBATCH),
                new SlurryCommand(SlurryCommand.Kind.SQUEUE),
                new SlurryCommand(SlurryCommand.Kind.SCANCEL),
                new PasswdCommand(),
                new GatewayCommand(),
                new BorderLinkCommand(),
                new MirrorCommand(),
                new SoftwareCommands.Uninstall(CommandScope.everywhere(), List.of()),
                new DosFileCommands.Format(),
                new DosDirCommand(),
                new DosFileCommands.Cd(),
                new DosFileCommands.Type(),
                new DosFileCommands.Del(),
                new DosFileCommands.Write(),
                new DosFileCommands.Run(),
                new DosFileCommands.Mkdir(),
                new DosFileCommands.Rmdir(),
                new DosFileCommands.Copy(),
                new DosFileCommands.Move(),
                new DosFileCommands.Ren(),
                /*
                 * The editors that take the terminal rather than opening a window. They are verbs like
                 * any other, so they are listed by help and gated by whether the machine has them,
                 * which is what lets a headless server be programmed at all.
                 */
                new TtyEditorCommand("vim", TtyEditorCommand.EDITS_A_FILE, "vim", CommandScope.EVERY_SYSTEM),
                new TtyEditorCommand("emacs", TtyEditorCommand.EDITS_A_FILE, "emacs", CommandScope.EVERY_SYSTEM),
                /*
                 * vi and ee come bundled with the systems that have them (the BSDs, UNIX, Solarix and PK-UX,
                 * FreeBSD alone for ee), so they need no install step: available() reads that straight off the
                 * machine's own program list, the same way every other bundled program is found there.
                 */
                new TtyEditorCommand("vi", TtyEditorCommand.EDITS_A_FILE, "vi",
                        Set.of(Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD, Platform.UNIX, Platform.SOLARIX,
                                Platform.PK_UX)),
                new TtyEditorCommand("ee", TtyEditorCommand.EDITS_A_FILE, "ee", Set.of(Platform.FREEBSD)));
    }

    // meta

    // this computer

    // storage

    // operations

    // filesystem

}
