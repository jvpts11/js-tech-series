/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.advancement.ProgramTravels;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.machine.DebugSession;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.PackageService;
import dev.jstech.computers.machine.PlayerBuilds;
import dev.jstech.computers.sigma.DesktopFacts;
import dev.jstech.computers.sigma.SystemFacts;
import dev.jstech.computers.machine.ProgramService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.SystemdUnits;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.defrag.DefragRunner;
import dev.jstech.computers.teracoin.MinerConsole;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.CommandScope;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.program.cli.ICliKnot;
import dev.jstech.computers.program.cli.Signals;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliMachine;
import dev.jstech.computers.program.cli.PosixPath;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.program.install.LiveTurn;
import dev.jstech.computers.program.job.JobWhen;
import dev.jstech.computers.program.job.MachineJobs;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Backs the Command Prompt's {@link ICliComputer} facade with a real computer and its network. Every command the shell
 * runs ultimately calls one of these methods on the server; effecting verbs route through the same Mainframe operation
 * dispatch the graphical terminal uses, so the CLI is a true alternative interface, not a parallel code path.
 *
 * <p>Laid out in layers, one per part of the machine a command reaches: the machine itself ({@link ServerCliShell}),
 * its files ({@link ServerCliFiles}), its network and the work it asks of it ({@link ServerCliNetwork}), and here its
 * software, its settings, its jobs and the programs it runs.
 */
@TextHolder
public final class ServerCliComputer extends ServerCliNetwork {

    /** The word the program runner is typed as, which is also what its complaints open with. */
    private static final String SIGMA = "sigma";

    private static final TextKey FORGOTTEN =TextKey.of("jsc.cli.variable.forgotten", "%s is forgotten");
    private static final TextKey CANNOT_RUN =
            TextKey.of("jsc.cli.sigma.cannot_run", "this machine cannot run programs");
    private static final TextKey SERVICE_ENDED = TextKey.of("jsc.cli.kill.service_ended", "stopped %s");
    /** What a process list says of a process the system started for itself: it runs as long as the system does. */
    private static final String RUNNING = "running";

    public ServerCliComputer(final IComputerTerminalHost host, final ServerLevel level) {
        this(host, level, null);
    }

    /** The same, for a shell somebody is typing at, which is what the words about the player need. */
    public ServerCliComputer(final IComputerTerminalHost host, final ServerLevel level,
                             @Nullable final ServerPlayer typist) {
        super(host, level, typist);
    }

    /** The shell family of the OS installed on {@code host} (DOS when it has no OS or is not a computer). */
    public static ShellFamily shellFamilyOf(final Object host) {
        if (host instanceof IOsHost computer) {
            final OsDef os = computer.installedOs();
            final KernelDef kernel = os == null ? null : OsRegistry.kernelOf(os);
            if (kernel != null) {
                return kernel.shellFamily();
            }
        }
        return ShellFamily.DOS;
    }

    /** The build every package the Mirror serves is currently at: the mod's own version. */
    public static String modVersion() {
        return PackageService.modVersion();
    }

    @Override
    public String defrag(final String request) {
        return host instanceof IOsHost machine ? DefragRunner.reply(machine, level, request) : "";
    }

    @Override
    public String disks(final String request) {
        return host instanceof IOsHost machine ? DiskTools.reply(machine, level, request) : "";
    }

    @Override
    @Nullable
    public MinerConsole miner() {
        return host instanceof IOsHost machine && machine.console() != null
                ? new MinerConsole(machine, level, hostBlock.getBlockPos()) : null;
    }

    @Override
    @Nullable
    public ICliKnot knot() {
        final KnotHubs.Reach reach = KnotHubs.of(level, host.networkUuid());
        if (reach == null) {
            return null;
        }
        final KnotRepository repository = reach.host().holder().knotAt(reach.host().slot());
        if (repository == null) {
            return null;
        }
        // A player at the machine signs what they push; a program the machine runs signs with the machine's name.
        return new KnotAtPrompt(reach, repository, typist != null ? typist.getGameProfile().getName() : hostname(),
                level);
    }

    @Override
    public List<ProgramInfo> programs() {
        return installs().programs();
    }

    @Override
    public OpResult install(final String programId) {
        return installs().install(programId);
    }

    @Override
    public List<ProgramInfo> programsOnMedia() {
        final List<ProgramInfo> out = new ArrayList<>();
        for (final ProgramSpec spec : installs().onMedia()) {
            out.add(new ProgramInfo(spec.commandName(), spec.id().toString()));
        }
        return out;
    }

    @Override
    public boolean hasProgram(final ResourceLocation id) {
        return installs().has(id);
    }

    @Override
    public LiveInstallState liveInstall() {
        return installs().live();
    }

    @Override
    public LiveTurn liveRun(final String line) {
        /*
         * The live medium's reboot is a real one: the shell closes, the POST replays, the new system boots. It waits
         * a moment first, so the installer's last line is read before the console goes.
         */
        return installs().liveRun(line, this::requestRebootAfterWords);
    }

    @Override
    public PackageManagerKind packageManager() {
        return packages().manager();
    }

    @Override
    public boolean mirrorReachable() {
        return packages().mirror().reachable();
    }

    @Override
    public OpResult mirrorControl(final String action) {
        return packages().mirror().control(action);
    }

    @Override
    public List<String> drainNotices() {
        return packages().notices();
    }

    @Override
    public List<PackageInfo> packagesAvailable() {
        return packages().available();
    }

    @Override
    public List<PackageInfo> packagesInstalled() {
        return packages().installed();
    }

    @Override
    public OpResult publishPackage(final String path) {
        return packages().mirror().publish(path);
    }

    @Override
    public OpResult unpublishPackage(final String name) {
        return packages().mirror().unpublish(name);
    }

    @Override
    public Kept keepSystem(final SystemFacts facts, final String folder, final Map<String, String> files) {
        return host instanceof IOsHost machine ? PlayerBuilds.keepSystem(machine, level, facts, wholeFolder(folder),
                files) : Kept.refused(KEEPS_NOTHING.text());
    }

    @Override
    public Kept keepDesktop(final DesktopFacts facts, final String folder, final Map<String, String> files) {
        return PlayerBuilds.keepDesktop(level, facts, wholeFolder(folder), files);
    }

    @Override
    public Published publishSystems(final String folder) {
        return host instanceof IOsHost machine ? PlayerBuilds.publish(machine, level, wholeFolder(folder))
                : Published.refused(KEEPS_NOTHING.text());
    }

    @Override
    public Installing packageInstall(final String name, final boolean ask) {
        return packages().install(name, ask);
    }

    @Override
    public OpResult packageUpdate() {
        return packages().update();
    }

    @Override
    public List<PackageUpdate> packageUpdates() {
        return packages().updates();
    }

    /**
     * Installs those of the Mirror's updates named, by their ids, as Settings' Update button and Linux Mint's Update
     * Manager ask; a name that is no update is passed over.
     *
     * @return how many were installed
     */
    public int packageUpgrade(final Collection<String> ids) {
        return packages().upgrade(ids::contains).size();
    }

    @Override
    public String installedVersion(final String programId) {
        return host.console() == null ? "" : host.console().installedVersion(programId);
    }

    @Override
    public OpResult packageRemove(final String name) {
        return packages().remove(name);
    }

    @Override
    public Installing portsnap(final List<String> commands) {
        return ports().snapshot(commands);
    }

    @Override
    public Installing cvsPorts(final boolean update) {
        return ports().checkout(update);
    }

    @Override
    public Installing makePort(final List<String> targets) {
        return ports().make(currentLocation(), PosixPath.render(tree(), currentLocation()), targets);
    }

    @Override
    public List<String> configSummary() {
        return config().summary();
    }

    @Override
    public OpResult setConfig(final String key, final String value) {
        return config().set(key, value);
    }

    @Override
    public List<ShareInfo> shares() {
        return config().shares();
    }

    @Override
    public List<String> favourites() {
        return host.console() == null ? List.of() : host.console().settings().favourites();
    }

    @Override
    public Map<String, String> shellVariables() {
        return host.console() == null ? Map.of() : host.console().settings().variables();
    }

    @Override
    public OpResult setShellVariable(final String name, final String value) {
        if (host.console() == null) {
            return OpResult.fail(ICliMachine.MachineWords.NO_NAMES);
        }
        host.console().settings().setVariable(name, value);
        hostBlock.setChanged();
        final String upper = name.toUpperCase(Locale.ROOT);
        return value == null || value.isEmpty()
                ? OpResult.ok(FORGOTTEN.with(upper))
                : OpResult.ok(Text.literal(upper + "=" + value));
    }

    @Override
    public List<MachineJobs.Job> jobs() {
        return host.console() == null ? List.of() : host.console().jobs().all();
    }

    @Override
    public MachineJobs.Job addJob(final String line, final JobWhen when) {
        if (host.console() == null) {
            return null;
        }
        final MachineJobs.Job job = host.console().jobs().add(line, when);
        hostBlock.setChanged();
        return job;
    }

    @Override
    public boolean stopJob(final int id) {
        if (host.console() == null || !host.console().jobs().remove(id)) {
            return false;
        }
        hostBlock.setChanged();
        return true;
    }

    @Override
    public List<OpenBsdServices.Daemon> daemons() {
        return hostBlock instanceof IOsHost machine ? OpenBsdServices.of(machine) : List.of();
    }

    @Override
    public boolean cronEnabled() {
        return host.console() != null && host.console().settings().cronEnabled();
    }

    @Override
    public boolean sshdEnabled() {
        return remoteAllowed();
    }

    @Override
    public boolean enableDaemon(final String name, final boolean on) {
        final boolean done = hostBlock instanceof IOsHost machine && OpenBsdServices.enable(machine, name, on);
        if (done) {
            hostBlock.setChanged();
        }
        return done;
    }

    @Override
    public boolean startDaemon(final String name, final boolean on) {
        final boolean done = hostBlock instanceof IOsHost machine && OpenBsdServices.start(machine, name, on);
        if (done) {
            hostBlock.setChanged();
        }
        return done;
    }

    @Override
    public List<SystemdUnits.Unit> units() {
        return hostBlock instanceof IOsHost machine ? SystemdUnits.of(machine) : List.of();
    }

    @Override
    public boolean startUnit(final String name, final boolean on) {
        final boolean done = hostBlock instanceof IOsHost machine && SystemdUnits.start(machine, name, on);
        if (done) {
            hostBlock.setChanged();
        }
        return done;
    }

    @Override
    public int patchesInstalled() {
        return host.console() == null ? 0 : host.console().settings().patchesInstalled();
    }

    @Override
    public void setPatchesInstalled(final int count) {
        if (host.console() != null) {
            host.console().settings().setPatchesInstalled(count);
            hostBlock.setChanged();
        }
    }

    @Override
    public boolean hasManual() {
        return !leftOut(InstallerFlow.NO_MAN);
    }

    @Override
    public boolean hasCompiler() {
        return !leftOut(InstallerFlow.NO_COMP);
    }

    /**
     * The machine's programs when one of them has the terminal, or null when the prompt is free.
     *
     * <p>A machine has one prompt, so it has at most one program in front of it; whoever is at the
     * keyboard is typing at that program until it returns.
     */
    @Nullable
    public MachinePrograms foreground() {
        final ProgramService running = sigma();
        return running == null ? null : running.foreground();
    }

    @Override
    public OpResult startSigma(final String path, final int heapMb) {
        return this.startSigma(path, heapMb, List.of());
    }

    @Override
    public OpResult startSigma(final String path, final int heapMb, final List<String> arguments) {
        final ProgramService running = sigma();
        final OpResult started = running == null ? OpResult.fail(CliTexts.SAID_BY.with(SIGMA, CANNOT_RUN))
                : running.startAtTerminal(path, heapMb, arguments);
        if (started.ok()) {
            report(JscEvents.SIGMA_RUN, "");
            // The prompt that comes back when the program returns is this one, in the folder it was started from.
            final MachinePrograms front = running.foreground();
            if (front != null) {
                front.holdPrompt(promptLine());
            }
            if (typist != null) {
                ProgramTravels.ran(typist, FsPaths.fileName(path), hostBlock.getBlockPos().asLong());
            }
        }
        return started;
    }

    @Override
    public DebugSession.Started debugSigma(final String path, final List<String> arguments) {
        final ProgramService running = sigma();
        return running == null ? null : running.debug(path, arguments);
    }

    @Override
    public OpResult stopSigma(final int id) {
        return this.stopSigma(id, true);
    }

    /* A program stopped with its farewell, or at once, as kill -9 stops one. */
    private OpResult stopSigma(final int id, final boolean farewell) {
        final ProgramService running = sigma();
        return running == null ? OpResult.fail(CliTexts.SAID_BY.with(SIGMA, CANNOT_RUN)) : running.stop(id, farewell);
    }

    @Override
    public List<SigmaProcess> sigmaProcesses() {
        final ProgramService running = sigma();
        return running == null ? List.of() : running.processes();
    }

    /**
     * A Unix or a Frames machine's own processes: its first (a Unix's init at number 1, Frames' System at 4), holding
     * the system's share, then each service it runs at the number that service keeps. A language's runtime is no
     * process of its own: it is in each program it runs.
     */
    @Override
    public List<SigmaProcess> systemProcesses() {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null || !machine.isRunning()) {
            return List.of();
        }
        final OsDef system = machine.installedOs();
        final Platform platform = system.platform();
        final RamLedger ledger = machine.ramLedger();
        final long systemBytes = ledger.usedMb(RamLedger.Kind.SYSTEM) * RamLedger.BYTES_PER_MB;
        final List<SigmaProcess> out = new ArrayList<>();
        out.add(new SigmaProcess(SystemProcesses.firstPid(platform),
                SystemProcesses.initName(platform, system.packageManager()), RUNNING, systemBytes,
                systemBytes, SystemProcesses.initFile(platform)));
        for (final RamLedger.Entry entry : ledger.entries()) {
            final ProgramSpec service = runningService(entry);
            if (service != null) {
                out.add(new SigmaProcess(SystemProcesses.servicePid(OsRegistry.serviceIndex(service.id())),
                        service.commandName(), RUNNING, entry.heldBytes(), entry.mb() * RamLedger.BYTES_PER_MB,
                        SystemProcesses.serviceFile(platform, service.commandName())));
            }
        }
        return out;
    }

    /**
     * On a Unix or a Frames machine, a signal to its first process takes the system down: a Unix kernel panics with no
     * init left to run, and Frames stops on CRITICAL_PROCESS_DIED. One to a service's process ends the service until
     * the machine starts over; the rest go to the programs.
     */
    @Override
    public OpResult signal(final int pid, final int signal, final String typed) {
        final IOsHost machine = machineWithOwnProcesses();
        // KILL gives a program no farewell, so neither its finally blocks nor its goodbye run; every other signal does.
        final boolean farewell = signal != Signals.KILL;
        if (machine == null) {
            return stopSigma(pid, farewell);
        }
        if (pid == SystemProcesses.firstPid(machine.installedOs().platform())) {
            // The page keeps the line that did it as the console showed it, at the prompt it was typed at.
            final String line = SshTerminal.prompt(this, this) + " " + typed;
            machine.crash(CrashCause.INIT_KILLED, CrashPages.Moment.initKilled(line, signal));
            return OpResult.ok("");
        }
        final ProgramSpec named = OsRegistry.serviceAt(SystemProcesses.serviceIndex(pid));
        for (final RamLedger.Entry entry : machine.ramLedger().entries()) {
            final ProgramSpec service = runningService(entry);
            if (service != null && service == named) {
                machine.endService(service.id());
                return OpResult.ok(SERVICE_ENDED.with(pid));
            }
        }
        return stopSigma(pid, farewell);
    }

    /* Whether that OpenBSD set was left off this machine by its installer; nothing is left off any other system. */
    private boolean leftOut(final int set) {
        if (host.console() == null || !(hostBlock instanceof IOsHost machine) || machine.installedOs() == null) {
            return false;
        }
        return machine.installedOs().platform() == Platform.OPENBSD
                && (host.console().settings().setsLeftOut() & set) != 0;
    }

    /*
     * This machine, when it is a computer or a server running a system whose own processes a prompt lists and reaches:
     * a Unix or Frames. Null otherwise.
     */
    @Nullable
    private IOsHost machineWithOwnProcesses() {
        if (!(hostBlock instanceof IOsHost machine)) {
            return null;
        }
        final OsDef system = machine.installedOs();
        return system != null && (CommandScope.UNIX_SYSTEMS.contains(system.platform())
                || system.platform() == Platform.FRAMES) ? machine : null;
    }

    /*
     * The folder a build or a publish named, as a whole path from the drive's root: "." or "..\minos" name the folder
     * the prompt stands in or one beside it, and the system is kept under that folder's own name.
     */
    private String wholeFolder(final String folder) {
        return DosPath.resolve(currentLocation(), folder).storagePath();
    }

    /* The service a ledger entry is the running process of, or null for anything else or a language's runtime. */
    @Nullable
    private static ProgramSpec runningService(final RamLedger.Entry entry) {
        if (entry.kind() != RamLedger.Kind.SERVICE) {
            return null;
        }
        final ResourceLocation id = ResourceLocation.tryParse(entry.key());
        if (id == null || JsComputersApi.languages().get(id) != null || OsRegistry.serviceIndex(id) < 0) {
            return null;
        }
        return OsRegistry.getProgram(id);
    }
}
