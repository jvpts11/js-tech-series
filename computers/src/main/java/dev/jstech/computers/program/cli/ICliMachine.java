/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.ai.CardReport;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.SystemdUnits;
import dev.jstech.computers.os.UnixTree;
import dev.jstech.computers.os.devices.DeviceMap;
import dev.jstech.computers.os.journal.JournalEntry;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.computers.program.job.JobWhen;
import dev.jstech.computers.program.job.MachineJobs;
import dev.jstech.computers.quantum.QuizkitConsole;
import dev.jstech.computers.rack.NeverstopFacts;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.teracoin.LightkeepConsole;
import dev.jstech.computers.teracoin.MinerConsole;
import dev.jstech.computers.teracoin.MiningPool;
import dev.jstech.computers.teracoin.PoolDesk;
import dev.jstech.computers.teracoin.StakingPool;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * What a command reaches of the computer it runs on: what the computer is called and built from, whether it runs, what
 * hangs off it, and the restart a command can ask for once it is done.
 *
 * <p>Every member answers as a computer that says nothing about itself would, so a computer made for a test writes only
 * what its commands read.
 */
public interface ICliMachine {

    /** The name the computer is known by, or empty when it has none. */
    default String name() {
        return "";
    }

    /** The computer's node on its network, or null for one with no node yet. */
    @Nullable
    default NodeUuid hostNode() {
        return null;
    }

    /**
     * The machine's Defrag after doing what {@code request} asks of it ({@code defrag:start:1}), as the lines its state
     * travels in (computers/docs/design/storage.md); empty where the machine has none.
     */
    default String defrag(final String request) {
        return "";
    }

    /**
     * The machine's disks after doing what {@code request} asks of them ({@code disks:delete/0/2}), as the lines its
     * disk tools read (computers/docs/design/storage-devices.md); empty where the machine has none.
     */
    default String disks(final String request) {
        return "";
    }

    /** Whether the machine has a graphics card of Envya's, whose driver brings tools of its own. */
    default boolean hasEnvyaCard() {
        return false;
    }

    /** What the driver of Envya's cards says of the machine's: their heat, watts, memory and work, and what is on. */
    default CardReport graphicsCards() {
        return CardReport.NONE;
    }

    /** The machine's Teracoin miner, or null where the machine cannot mine. */
    @Nullable
    default MinerConsole miner() {
        return null;
    }

    /** The Mining Pool this server runs, for whoever is at its own prompt; null on a machine that runs none. */
    @Nullable
    default PoolDesk<MiningPool> miningPool() {
        return null;
    }

    /** The Staking Pool this server runs, for whoever is at its own prompt; null on a machine that runs none. */
    @Nullable
    default PoolDesk<StakingPool> stakingPool() {
        return null;
    }

    /** The machine's Lightkeep, Ethera's validator client, or null where the machine cannot run one. */
    @Nullable
    default LightkeepConsole lightkeep() {
        return null;
    }

    /** Quizkit on the machine, or null where the machine cannot be on a network. */
    @Nullable
    default QuizkitConsole quizkit() {
        return null;
    }

    /**
     * How the machine stands with its Neverstop partner (computers/docs/design/servers-and-racks.md); empty for every
     * machine but a Pakard NS16200 in a rack.
     */
    default Optional<NeverstopFacts> neverstop() {
        return Optional.empty();
    }

    /** The KnotHub the machine reaches, on its network or across a federation, or null where it reaches none. */
    @Nullable
    default ICliKnot knot() {
        return null;
    }

    /** A human label for the computer kind, e.g. {@code "Personal Computer"} or {@code "Mainframe"}. */
    default String type() {
        return "";
    }

    /** A short, stable identifier for this node (the head of its UUID), for display. */
    default String nodeId() {
        return "";
    }

    /** Whether the computer is switched on. */
    default boolean running() {
        return false;
    }

    /** Orchestration capacity in items per tick. */
    default long cpuCapacity() {
        return 0L;
    }

    /** RAM buffer in items. */
    default long ramBuffer() {
        return 0L;
    }

    /** The block entity behind this shell, for commands that exist on one kind of machine only. */
    default Object hostBlock() {
        return null;
    }

    /**
     * The computer's hardware and ports as its Device Manager reads them, or null when there is no machine to read:
     * what the device tools of a prompt list.
     */
    @Nullable
    default DeviceMap devices() {
        return null;
    }

    /**
     * Disables or enables the device standing at {@code pos} (packed) on one of the computer's own ports, as its
     * Device Manager does; false when no device of the machine's stands there.
     */
    default boolean setDeviceDisabled(final long pos, final boolean disabled) {
        return false;
    }

    /** This computer's hostname, the short name its network knows it by. */
    default String hostname() {
        return "computer";
    }

    /**
     * Sets this computer's hostname in its system, as {@code hostname NAME} does; {@code ""} goes back to the
     * automatic one. False, and nothing set, when the name is not a hostname or the machine keeps none.
     */
    default boolean setHostname(final String name) {
        return false;
    }

    /** What to say of this computer's hostname when another computer of its network has it too; empty for none. */
    default Text hostnameConflict() {
        return Text.EMPTY;
    }

    /**
     * This computer's firewall, as its system keeps it (computers/docs/design/internet.md); an open one on a machine
     * that keeps none.
     */
    default Firewall firewall() {
        return Firewall.OPEN;
    }

    /** Sets this computer's firewall, as nft, pfctl or the Frames Firewall do; false on a machine that keeps none. */
    default boolean setFirewall(final Firewall firewall) {
        return false;
    }

    /** The command-syntax family of the installed OS's kernel; DOS when nothing says otherwise. */
    default ShellFamily shellFamily() {
        return ShellFamily.DOS;
    }

    /**
     * Whether this shell is Megashell, the Frames' second shell beside the Command Prompt; false where there is none.
     */
    default boolean megashell() {
        return false;
    }

    /**
     * Whether this shell is a Megashell window of its own, which {@code exit} closes, rather than Megashell started
     * from the prompt, which {@code exit} returns to.
     */
    default boolean megashellWindow() {
        return false;
    }

    /** Puts this shell in Megashell, as a window of its own or started from the prompt; nothing where there is none. */
    default void enterMegashell(final boolean window) {
    }

    /** Takes this shell back to the Command Prompt. */
    default void leaveMegashell() {
    }

    /** Starts cmd inside this shell's Megashell, which the cmd's {@code exit} comes back to. */
    default void cmdInMegashell() {
    }

    /** Whether this prompt was started from a Megashell, which its {@code exit} returns to. */
    default boolean returnsToMegashell() {
        return false;
    }

    /** Leaves a cmd started from Megashell, back to that Megashell. */
    default void backToMegashell() {
    }

    /** Rings the terminal's bell, as a program printing the bell character does; nothing where there is none. */
    default void bell() {
    }

    /**
     * The family of the installed system, which is what its tools name the kernel after; Linux when nothing
     * says otherwise, since that is the family most Unix prompts here belong to.
     */
    default Platform platform() {
        return Platform.LINUX;
    }

    /** Where the installed system keeps the home and mounts the other drives, which is its family's habit. */
    default UnixTree tree() {
        return UnixTree.of(platform());
    }

    /**
     * Where the installed system stands in its family's order, counting from one, so a command can belong to one
     * edition onwards; nought when the system puts itself nowhere in an order.
     */
    default int osEdition() {
        return 0;
    }

    /**
     * The hardware era of the board installed in this computer, which is what tells a Vintage machine, which
     * never holds the Sigma Runtime, apart from every later one. {@link HardwareEra#STANDARD} on a machine with
     * no board of its own to read one from (a network appliance, a computer made for a test).
     */
    default Era era() {
        return HardwareEra.STANDARD;
    }

    /** Whether this computer is of the kind a command asks for (any computer, a Mainframe, a Cluster Manager). */
    default boolean hostIs(final HostScope scope) {
        return scope == HostScope.ANY;
    }

    /** Whether the system keeps files at all, which a network system such as MC-NET does not. */
    default boolean hasFiles() {
        return false;
    }

    /**
     * Whether this machine can run a program of its own at all, which is true of every computer with a
     * processor of its own and false of a server that only holds a network's files and drives on a board with
     * nothing to run one on. A word that answers to a listing on such a machine is not a program it runs either,
     * so a shell asks this before trying one by its bare name.
     */
    default boolean canRunPrograms() {
        return true;
    }

    /**
     * What the program installed here that goes by that word is, its name and a line on what it does, for one that is
     * no command of the shell; null when the machine has none.
     */
    @Nullable
    default Text programNamed(final String word) {
        return null;
    }

    /**
     * Whether that word is a program installed here that shows itself only in windows, on a system with no desktop
     * running to show them: its name is a program the machine has, and still nothing a prompt can open.
     */
    default boolean windowsWithoutDesktop(final String word) {
        return false;
    }

    /**
     * The Setup of the ready-made website that goes by the command {@code word}, asked in text, on a server with no
     * desktop to show its window on; null when the word is no such site's.
     */
    @Nullable
    default ITtyProcess siteSetup(final String word) {
        return null;
    }

    /**
     * The program with a window of its own that goes by the command {@code word}, on this computer and on a desktop
     * that shows it: what the desktop starts it by, or null when none does.
     */
    @Nullable
    default String windowNamed(final String word) {
        return null;
    }

    /** Whether the computer has ports for peripherals. */
    default boolean hasPorts() {
        return false;
    }

    /** Whether the system has its manual's pages: every one but an OpenBSD installed without the man set. */
    default boolean hasManual() {
        return true;
    }

    /** Whether the system has its compiler and tools: every one but an OpenBSD installed without the comp set. */
    default boolean hasCompiler() {
        return true;
    }

    /** OpenBSD's daemons as {@code rcctl} lists them, by name; none on any other system. */
    default List<OpenBsdServices.Daemon> daemons() {
        return List.of();
    }

    /** Whether the machine runs its scheduled jobs, which an installer's services page turns on as cron. */
    default boolean cronEnabled() {
        return false;
    }

    /** Whether the machine takes logins from the network, which an installer's services page turns on as sshd. */
    default boolean sshdEnabled() {
        return false;
    }

    /**
     * Switches that daemon on or off for when the system comes up.
     *
     * @return false for a daemon there is none of, or one of the base system's that always runs
     */
    default boolean enableDaemon(final String name, final boolean on) {
        return false;
    }

    /**
     * Starts or stops that daemon now, until the machine starts over.
     *
     * @return false for a daemon there is none of, or one of the base system's that always runs
     */
    default boolean startDaemon(final String name, final boolean on) {
        return false;
    }

    /** A Linux distribution's services as {@code systemctl} lists them, by name; none on any other system. */
    default List<SystemdUnits.Unit> units() {
        return List.of();
    }

    /**
     * Starts or stops that unit now, until the machine starts over.
     *
     * @return false for a unit there is none of
     */
    default boolean startUnit(final String name, final boolean on) {
        return false;
    }

    /**
     * What answers at the port the service {@code name} serves its pages at, by its name, when it is another program of
     * this machine: the service runs and nobody reaches it. Empty for one that has its port to itself.
     */
    default String portTaker(final String name) {
        return "";
    }

    /** The programs this system runs as services (computers/docs/design/internet.md); none on a machine with none. */
    default List<ServiceReport> serviceReports() {
        return List.of();
    }

    /** That one service, as {@code systemctl status} shows it; null when the system has none of that name. */
    @Nullable
    default ServiceReport serviceReport(final String name) {
        for (final ServiceReport one : serviceReports()) {
            if (one.unit().name().equals(name)) {
                return one;
            }
        }
        return null;
    }

    /** Starts, stops, starts again or takes out that service. */
    default ServiceReport.Outcome serviceCommand(final String name, final ServiceReport.Verb verb) {
        return ServiceReport.Outcome.NO_SYSTEM;
    }

    /** Sets whether that service starts with the system; on the BSDs it is written in rc.conf. */
    default ServiceReport.Outcome setServiceStartup(final String name, final ServiceUnit.Startup startup) {
        return ServiceReport.Outcome.NO_SYSTEM;
    }

    /** Sets whether that service is started again when it falls, and how long after. */
    default ServiceReport.Outcome setServiceRestart(final String name, final ServiceUnit.Restart restart,
                                                    final int ticks) {
        return ServiceReport.Outcome.NO_SYSTEM;
    }

    /** Puts a service in, as {@code sc create} does. */
    default ServiceReport.Outcome defineService(final ServiceUnit unit) {
        return ServiceReport.Outcome.NO_SYSTEM;
    }

    /** Reads the services again from where the system writes them down, as {@code systemctl daemon-reload} does. */
    default void reloadServices() {
    }

    /**
     * Adds the certificate authority of the network {@code network} (its id, as a root certificate file names it) to
     * this system's trust store (computers/docs/design/internet.md); false when it was there already.
     */
    default boolean trustAuthority(final String network) {
        return false;
    }

    /**
     * The day and the hour by the clock of the world this machine stands in, as a person reads them.
     *
     * <p>There is one clock here and everything is timed by it: a job on a schedule, a line in a log, the hour
     * on a file. A machine that cannot see it says so rather than making an hour up.
     */
    default Text worldTime() {
        return MachineWords.NO_CLOCK.text();
    }

    /** What this machine's memory is spent on: what it has, what it promised, and what is really in it. */
    default ICliComputer.MemoryUse memory() {
        return new ICliComputer.MemoryUse(0, 0, 0L);
    }

    /** The swap behind this machine's memory; none for a machine with none. */
    default ICliComputer.SwapUse swap() {
        return ICliComputer.SwapUse.NONE;
    }

    /**
     * The network's index this machine keeps in its engine's memory, a line a database: none but on a Mainframe,
     * where htop shows it under the engine.
     */
    default List<IndexLine> indexLines() {
        return List.of();
    }

    /**
     * What the index keeps of one database, or the index's state.
     *
     * @param database the database, or empty for a line of the index's state
     * @param rows     the rows it keeps
     * @param bytes    what they weigh
     * @param onDisk   the share of the whole index lying on disk, in percent, for the state's line
     */
    record IndexLine(String database, long rows, long bytes, int onDisk) {
    }

    /**
     * What the kernel of this machine's system has logged in this run, oldest first: what it said of itself as it
     * came up, then what it ended for want of memory. Nothing for a machine whose system keeps no such log.
     */
    default List<String> kernelLog() {
        return List.of();
    }

    /**
     * The file that the package a player published runs, installed here under the name {@code word}, as this system's
     * prompt takes its path; null when no package of that name is here.
     */
    @Nullable
    default String packageProgram(final String word) {
        return null;
    }

    /** What this machine's system wrote down of itself, from this start and the ones before it, oldest first. */
    default List<JournalEntry> journal() {
        return List.of();
    }

    /**
     * The names the shell knows on this machine, by name in upper case.
     *
     * <p>They belong to the machine and not to a prompt, so a name set at a monitor stays there in a
     * window on the desktop, in a session opened from another machine, and after a restart. That is what a
     * player means by setting one: a shell that forgot everything the moment a window closed would be a
     * shell nobody could use.
     */
    default Map<String, String> shellVariables() {
        return Map.of();
    }

    /** What the last command run at this terminal ended with: 0 when it worked, as {@code $?} says it. */
    default int exitStatus() {
        return 0;
    }

    /** Keeps what a command ended with, for the next one of its line and for the next line. */
    default void setExitStatus(final int status) {
    }

    /** Gives a name a value on this machine, or forgets it when the value is blank. */
    default ICliComputer.OpResult setShellVariable(final String name, final String value) {
        return ICliComputer.OpResult.fail(MachineWords.NO_NAMES);
    }

    /** The work this machine does with nobody at it: lines left running and lines waiting for an hour. */
    default List<MachineJobs.Job> jobs() {
        return List.of();
    }

    /** Leaves a line for the machine to run, now or at an hour; null on a machine that keeps none. */
    @Nullable
    default MachineJobs.Job addJob(final String line, final JobWhen when) {
        return null;
    }

    /** Takes one off the list; false when there was none of that number. */
    default boolean stopJob(final int id) {
        return false;
    }

    /** How wide the processor's word is, which is what a system names its architecture after. */
    default int processorBits() {
        return 64;
    }

    /** The id of the processor's instruction set, which Quince's systems name their architecture after; empty if none. */
    default String processorIsa() {
        return "";
    }

    /**
     * The id of the design the processor is built on, its microarchitecture, which Solarix tells its machine classes
     * apart by; empty when the machine has no processor that says.
     */
    default String processorDesign() {
        return "";
    }

    /** Whether the machine's system has a desktop on it, up already or to come up with it. */
    default boolean hasDesktop() {
        return false;
    }

    /** The words this desktop's file manager is started by at the prompt; none on a machine with no desktop. */
    default List<String> fileManagers() {
        return List.of();
    }

    /** The system information for {@code screenfetch}, or null when no OS is installed. */
    default ICliComputer.SystemInfo systemInfo() {
        return null;
    }

    /** One-line summaries of the peripherals linked to this computer (monitors, drives, ...). */
    default List<String> peripherals() {
        return List.of();
    }

    /**
     * Asks the host to restart into its firmware setup once this command finishes (the {@code reboot --firmware}
     * verb).
     */
    default void requestFirmwareReboot() {
    }

    /** Whether a command asked for a restart into the firmware during this run. */
    default boolean firmwareRebootRequested() {
        return false;
    }

    /** Asks the host to restart once this command finishes: the monitor replays the POST, then boots. */
    default void requestReboot() {
    }

    /** Whether this run of the machine is Frames 95 restarted in MC-DOS mode, at the prompt. */
    default boolean dosMode() {
        return false;
    }

    /** How many processor cores the machine has, across its sockets, as htop draws a meter for each; one at least. */
    default int cores() {
        return 1;
    }

    /** Whether a command asked for a plain restart during this run. */
    default boolean rebootRequested() {
        return false;
    }

    /**
     * Tells the game a command did something worth an advancement, named by one of the stable event ids; the one
     * typing earns it, or whoever works the machine when nobody is. A computer made for a test lets it go.
     */
    default void report(final String event, final String detail) {
    }

    /**
     * The conversations the Messenger Service of this very machine keeps, for whoever is at it to look through and
     * delete; null when this machine runs no Messenger Service.
     */
    @Nullable
    default IKeptConversations keptConversations() {
        return null;
    }

    /**
     * What a computer that says nothing about itself answers. Named apart from the other parts' words, since a
     * computer is every one of these parts at once.
     */
    @TextHolder
    final class MachineWords {

        static final TextKey NO_CLOCK = TextKey.of("jsc.cli.machine.no_clock", "the clock is not set");
        public static final TextKey NO_NAMES = TextKey.of("jsc.cli.machine.no_names", "this machine keeps no names");
        public static final TextKey VALUE_TOO_LONG = TextKey.of("jsc.cli.machine.value_too_long",
                "value too long: a name holds at most %s letters");

        private MachineWords() {
        }
    }
}
