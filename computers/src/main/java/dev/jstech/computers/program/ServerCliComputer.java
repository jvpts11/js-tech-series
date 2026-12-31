/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.advancement.MachineOperators;
import dev.jstech.computers.advancement.ProgramTravels;
import dev.jstech.computers.ai.CardReport;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.blockentity.WindowKills;
import dev.jstech.computers.dialup.DialUpCall;
import dev.jstech.computers.dialup.DialUpCalls;
import dev.jstech.computers.dialup.DialUpServer;
import dev.jstech.computers.dialup.DialUpState;
import dev.jstech.computers.dialup.InstalledModem;
import dev.jstech.computers.dialup.ModemReading;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.internet.NameConflicts;
import dev.jstech.computers.machine.DebugSession;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.machine.HarborStore;
import dev.jstech.computers.machine.MachineHostname;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.PackageService;
import dev.jstech.computers.mirror.MirrorConsole;
import dev.jstech.computers.mirror.MirrorReach;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.machine.PlayerBuilds;
import dev.jstech.computers.sigma.DesktopFacts;
import dev.jstech.computers.sigma.SystemFacts;
import dev.jstech.computers.machine.ProgramService;
import dev.jstech.computers.machine.SecureCopy;
import dev.jstech.computers.machine.ServiceRunner;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.desktop.SetupOffers;
import dev.jstech.computers.operation.payload.neural.CardReports;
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
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.defrag.DefragRunner;
import dev.jstech.computers.teracoin.LightkeepConsole;
import dev.jstech.computers.teracoin.MinerConsole;
import dev.jstech.computers.teracoin.MiningPool;
import dev.jstech.computers.teracoin.MiningPools;
import dev.jstech.computers.teracoin.PoolDesk;
import dev.jstech.computers.teracoin.StakingPool;
import dev.jstech.computers.teracoin.StakingPools;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.JumpStart;
import dev.jstech.computers.os.nix.INixTools;
import dev.jstech.computers.os.nix.NixMachine;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessActions;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.os.cluster.Serviceward;
import dev.jstech.computers.os.sunray.SunRayRegistry;
import dev.jstech.computers.os.courier.Courier;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.harbor.HarborSaid;
import dev.jstech.computers.os.harbor.OwnImage;
import dev.jstech.computers.os.helm.Helmsman;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.Hypervisor;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.VmLedger;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.cli.ICliProcesses;
import dev.jstech.computers.program.cli.ICliVirtual;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.CommandScope;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.program.cli.ICliKnot;
import dev.jstech.computers.program.cli.ICliPackages;
import dev.jstech.computers.program.cli.SecureCopied;
import dev.jstech.computers.program.cli.Signals;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliMachine;
import dev.jstech.computers.program.cli.PosixPath;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.program.install.LiveTurn;
import dev.jstech.computers.program.job.JobWhen;
import dev.jstech.computers.program.job.MachineJobs;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.computers.quantum.QuizkitConsole;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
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

    private static final TextKey FORGOTTEN = TextKey.of("jsc.cli.variable.forgotten", "%s is forgotten");
    private static final TextKey INSTALLER_OPENED = TextKey.of("jsc.cli.packages.installer_opened",
            "The %s Installer is open on the desktop: choose there what goes in.");
    private static final TextKey CANNOT_RUN =
            TextKey.of("jsc.cli.sigma.cannot_run", "this machine cannot run programs");
    private static final TextKey SERVICE_ENDED = TextKey.of("jsc.cli.kill.service_ended", "stopped %s");
    private static final TextKey BAD_NAME = TextKey.of("jsc.cli.cluster.bad_name",
            "%s: a name is letters, digits, dashes and underscores");
    private static final TextKey TOO_MANY_NODES = TextKey.of("jsc.cli.cluster.too_many_nodes",
            "A cluster holds at most %s nodes.");
    private static final TextKey TOO_MANY_PACKAGES = TextKey.of("jsc.cli.cluster.too_many_packages",
            "A cluster holds at most %s packages.");
    private static final TextKey NO_SUCH_SERVICE = TextKey.of("jsc.cli.cluster.no_such_service",
            "%s: no service is called that; give its name at the prompt, as loadbal, or its id");
    private static final TextKey TOO_MANY_CLIENTS = TextKey.of("jsc.cli.jumpstart.too_many_clients",
            "An install server names at most %s clients.");
    /* Whose an image is that was built on a computer with no name, as a package's is. */
    private static final String UNSIGNED = "unsigned";
    /* What a cluster and an install server keep, so a typed list cannot grow the machine's save without end. */
    private static final int MOST_CLUSTER_NODES = 16;
    private static final int MOST_CLUSTER_PACKAGES = 32;
    private static final int MOST_INSTALL_CLIENTS = 64;
    /** What a process list says of a process the system started for itself: it runs as long as the system does. */
    private static final String RUNNING = "running";
    /* mdadm's verbs, each its work on the machine's arrays. */
    private static final Map<String, MdVerb> MD_VERBS = Map.of(
            "create", MdArrays::create,
            "add", (machine, name, devices, now) -> MdArrays.add(machine, name, devices.isEmpty() ? ""
                    : devices.getFirst(), now),
            "stop", (machine, name, devices, now) -> MdArrays.stop(machine, name));

    /* An mdadm verb's work: the machine, the array, the disks and the tick. */
    @FunctionalInterface
    private interface MdVerb {
        MdArrays.Result apply(IOsHost machine, String name, List<String> devices, long now);
    }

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
        final IOsHost machine = machineWithDisks();
        return machine != null ? DefragRunner.reply(machine, level, request) : "";
    }

    @Override
    public String disks(final String request) {
        final IOsHost machine = machineWithDisks();
        return machine != null ? DiskTools.reply(machine, level, request) : "";
    }

    @Override
    public boolean hasEnvyaCard() {
        return host instanceof IOsHost machine && CardReports.hasCard(machine);
    }

    @Override
    public CardReport graphicsCards() {
        return host instanceof IOsHost machine ? CardReports.of(level, machine) : CardReport.NONE;
    }

    @Override
    @Nullable
    public MinerConsole miner() {
        return host instanceof IOsHost machine && machine.console() != null
                ? new MinerConsole(machine, level, hostBlock.getBlockPos()) : null;
    }

    @Override
    @Nullable
    public PoolDesk<MiningPool> miningPool() {
        final ServerServices.Host here = serviceHere(Programs.MINING_POOL);
        return here == null ? null : new PoolDesk<>(MiningPools.state(here), MiningPools.server(here),
                level.getServer().overworld().getGameTime(), TeracoinState.of(level.getServer()).chain()::pays,
                here::changed);
    }

    @Override
    @Nullable
    public PoolDesk<StakingPool> stakingPool() {
        final ServerServices.Host here = serviceHere(Programs.STAKING_POOL);
        if (here == null) {
            return null;
        }
        final TeracoinState chain = TeracoinState.of(level.getServer());
        return new PoolDesk<>(StakingPools.state(level, here), StakingPools.server(here),
                level.getServer().overworld().getGameTime(), chain.ethera()::pays, () -> {
                    chain.staking().touched();
                    chain.setDirty();
                });
    }

    @Override
    @Nullable
    public LightkeepConsole lightkeep() {
        return host instanceof IOsHost machine && machine.console() != null
                ? new LightkeepConsole(machine, level) : null;
    }

    @Override
    @Nullable
    public QuizkitConsole quizkit() {
        return host instanceof IOsHost machine ? new QuizkitConsole(machine, level, hostname()) : null;
    }

    @Override
    @Nullable
    public ICliKnot knot() {
        // A player at the machine signs what they commit; a program the machine runs signs with the machine's name.
        return host instanceof IOsHost machine ? new KnotAtMachine(machine, level,
                typist != null ? typist.getGameProfile().getName() : hostname()) : null;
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
    public OpResult setup(final String programId, final List<String> words) {
        return installs().setup(programId, words, typist);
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
    @Nullable
    public String setupAt(final String typed) {
        // A Unix runs a file by its path alone, never by a bare name, which it looks for on the PATH.
        if (shellFamily() == ShellFamily.POSIX && !typed.contains("/")) {
            return null;
        }
        final ResourceLocation program = files().setupAt(PosixPath.typed(this, typed));
        return program == null ? null : program.toString();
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
    public String mirrorAddress() {
        return packages().mirror().address();
    }

    @Override
    public List<SourceState> mirrorSources() {
        final List<SourceState> out = new ArrayList<>();
        for (final MirrorReach.Answered source : packages().reach().sources()) {
            out.add(new SourceState(source.host(), source.repository().name(), source.held().size(),
                    MirrorRepositories.catalogue(source.repository()).size(), source.up()));
        }
        return out;
    }

    @Override
    @Nullable
    public MirrorConsole mirrorServer() {
        return host instanceof IOsHost machine && machine.console() != null
                ? new MirrorConsole(machine, level) : null;
    }

    @Override
    public List<Text> drainNotices() {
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
                files, builder()) : Kept.refused(KEEPS_NOTHING.text());
    }

    @Override
    public Kept keepDesktop(final DesktopFacts facts, final String folder, final Map<String, String> files) {
        return PlayerBuilds.keepDesktop(level, facts, wholeFolder(folder), files, builder());
    }

    @Override
    public Published publishSystems(final String folder) {
        return host instanceof IOsHost machine ? PlayerBuilds.publish(machine, level, wholeFolder(folder))
                : Published.refused(KEEPS_NOTHING.text());
    }

    @Override
    public Installing packageInstall(final String name, final boolean ask) {
        // A package built here is a file, installed by naming it as pkgmgr, dpkg and pacman -U take one.
        if (name != null && name.trim().toLowerCase(Locale.ROOT).endsWith(Packed.EXTENSION)) {
            return packages().installFile(PosixPath.typed(this, name.trim()));
        }
        // A program with an installer of its own opens it on the desktop of whoever typed this, where they choose what
        // goes in; typed anywhere else, by a script or over ssh, its usual parts go in with nothing asked.
        if (host instanceof IOsHost machine && typist != null && typist.containerMenu instanceof DesktopMenu desk
                && machine.hostAddress().equals(desk.hostAddress())) {
            final ProgramSpec own = packages().withItsOwnInstaller(name);
            if (own != null) {
                SetupOffers.offerFromMirror(machine, level, typist, machine.hostAddress(), own);
                return Installing.said(OpResult.ok(INSTALLER_OPENED.with(own.name())));
            }
        }
        return packages().install(name, ask);
    }

    @Override
    public boolean packageServed(final String name) {
        return packages().serves(name);
    }

    @Override
    public boolean settingUp() {
        return host.console() != null && host.console().setup() != null;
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
    @Nullable
    public INixTools nix() {
        final ComputerConsoleState console = host.console();
        return host instanceof IOsHost machine && console != null && NixMachine.is(machine)
                ? new NixMachine(machine, level, packages(), session,
                        statement -> runStatements(statement, 1)) : null;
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
    public List<String> clusterLines() {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null) {
            return List.of();
        }
        final Serviceward.View view = Serviceward.view(level, machine);
        if (view.name().isEmpty()) {
            return List.of();
        }
        final List<String> out = new ArrayList<>();
        out.add(String.format(Locale.ROOT, "CLUSTER        STATUS"));
        out.add(String.format(Locale.ROOT, "%-14s %s", view.name(), "up"));
        out.add("");
        out.add("  NODE           STATUS       STATE");
        for (final Serviceward.Node node : view.nodes()) {
            out.add(String.format(Locale.ROOT, "  %-14s %-12s %s", node.name(), node.up() ? "up" : "down",
                    node.up() ? "running" : "failed"));
        }
        out.add("");
        out.add("    PACKAGE        STATUS       STATE        AUTO_RUN     NODE");
        for (final Serviceward.Package pkg : view.packages()) {
            out.add(String.format(Locale.ROOT, "    %-14s %-12s %-12s %-12s %s", pathOf(pkg.service()),
                    pkg.up() ? "up" : "down", pkg.up() ? "running" : "halted", "enabled",
                    pkg.up() ? pkg.on() : "-"));
        }
        return out;
    }

    @Override
    public boolean setHostname(final String name) {
        final IOsHost machine = machineWithOwnProcesses();
        return machine != null && MachineHostname.set(machine, name);
    }

    @Override
    public Text hostnameConflict() {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null || machine.networkUuid() == null ? Text.EMPTY
                : NameConflicts.said(level, machine.networkUuid(), machine.nodeUuid(), hostname());
    }

    @Override
    public Firewall firewall() {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null || machine.console() == null ? Firewall.OPEN : machine.console().firewall();
    }

    @Override
    public boolean setFirewall(final Firewall firewall) {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null || machine.console() == null) {
            return false;
        }
        machine.console().setFirewall(firewall);
        machine.setChanged();
        return true;
    }

    @Override
    public OpResult cluster(final String verb, final List<String> words) {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null || machine.console() == null) {
            return OpResult.fail(CliTexts.NOT_FOUND.with(verb));
        }
        final ComputerSettings settings = machine.console().settings();
        if (verb.equals("apply") && !words.isEmpty()) {
            for (final String word : words) {
                if (!GuestVm.validName(pathOf(word))) {
                    return OpResult.fail(BAD_NAME.with(word));
                }
            }
            if (words.size() - 1 > MOST_CLUSTER_NODES) {
                return OpResult.fail(TOO_MANY_NODES.with(MOST_CLUSTER_NODES));
            }
            settings.setClusterName(words.getFirst());
            settings.setClusterNodes(words.subList(1, words.size()));
        } else if (verb.equals("package") && !words.isEmpty()) {
            // Kept by its id, which is what a node is asked whether it has installed.
            final ProgramSpec service = Programs.named(words.getFirst());
            if (service == null) {
                return OpResult.fail(NO_SUCH_SERVICE.with(words.getFirst()));
            }
            final List<String> packages = new ArrayList<>(settings.clusterPackages());
            final String id = service.id().toString();
            if (!packages.contains(id)) {
                if (packages.size() >= MOST_CLUSTER_PACKAGES) {
                    return OpResult.fail(TOO_MANY_PACKAGES.with(MOST_CLUSTER_PACKAGES));
                }
                packages.add(id);
            }
            settings.setClusterPackages(packages);
        } else if (verb.equals("delete")) {
            settings.setClusterName("");
            settings.setClusterNodes(List.of());
            settings.setClusterPackages(List.of());
        }
        machine.setChanged();
        return OpResult.ok("");
    }

    /* A service's id without its namespace, as a package is named. */
    private static String pathOf(final String id) {
        final int colon = id.indexOf(':');
        return colon < 0 ? id : id.substring(colon + 1);
    }

    @Override
    public String jumpStartSystem() {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null || machine.console() == null) {
            return "";
        }
        final ResourceLocation id = ResourceLocation.tryParse(machine.console().settings().jumpStartSystem());
        final OsDef system = id == null ? null : OsRegistry.getOs(id);
        return system == null ? "" : system.displayName();
    }

    @Override
    public List<String> jumpStartClients() {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null || machine.console() == null ? List.of()
                : machine.console().settings().jumpStartClients();
    }

    @Override
    public OpResult jumpStart(final String verb, final String client) {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null || machine.console() == null || machine.installedOs() == null) {
            return OpResult.fail(CliTexts.NOT_FOUND.with(verb));
        }
        final ComputerSettings settings = machine.console().settings();
        final List<String> clients = new ArrayList<>(settings.jumpStartClients());
        if (verb.equals("setup")) {
            settings.setJumpStartSystem(machine.installedOs().id().toString());
        } else if (verb.equals("add") && !JumpStart.names(clients, Hostnames.normalize(client))) {
            if (!GuestVm.validName(client) || Hostnames.normalize(client).isEmpty()) {
                return OpResult.fail(BAD_NAME.with(client));
            }
            if (clients.size() >= MOST_INSTALL_CLIENTS) {
                return OpResult.fail(TOO_MANY_CLIENTS.with(MOST_INSTALL_CLIENTS));
            }
            // Kept as the machine's own hostname is, which is what the machine asks for itself by.
            clients.add(Hostnames.normalize(client));
        } else if (verb.equals("remove")) {
            clients.removeIf(named -> Hostnames.normalize(named).equals(Hostnames.normalize(client)));
        }
        settings.setJumpStartClients(clients);
        machine.setChanged();
        return OpResult.ok("");
    }

    @Override
    public List<Container> containers() {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine != null) {
            // One whose program ended since the last look is shown as it is now.
            Harbor.settle(machine, level.getGameTime());
        }
        return machine == null ? List.of() : Harbor.containers(machine);
    }

    @Override
    public int containerMb(final Container container) {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null ? 0 : Harbor.heldMb(machine, container);
    }

    @Override
    public List<String> containerLog(final Container container, final int most) {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null ? List.of() : Harbor.log(machine, container, level.getGameTime(),
                network().indexedTypes(), most);
    }

    @Override
    public List<OwnImage> harborImages() {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null ? List.of() : HarborStore.images(machine);
    }

    @Override
    public String harborPorts(final String image) {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null ? "" : Harbor.freePorts(machine, Harbor.portOf(machine, image));
    }

    @Override
    public HarborSaid harborImage(final HarborImageVerb verb, final String ref, final String folder) {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null) {
            return HarborSaid.no(VirtualWords.NONE.text());
        }
        return switch (verb) {
            case BUILD -> HarborStore.build(machine, DosPath.resolve(currentLocation(), folder).dosPath(), ref,
                    name().isEmpty() ? UNSIGNED : name(), GameCalendar.day(level.getDayTime()));
            case PUSH -> HarborStore.push(machine, level, host.networkUuid(), ref);
            case PULL -> HarborStore.pull(machine, level, host.networkUuid(), ref);
            case ENSURE -> HarborStore.ensure(machine, level, host.networkUuid(), ref);
            case REMOVE -> HarborStore.remove(machine, ref);
        };
    }

    @Override
    public OpResult harbor(final HarborVerb verb, final String name, final String image, final int mb,
                           final String ports) {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null) {
            return OpResult.fail(VirtualWords.NONE.text());
        }
        final Harbor.Result result = VirtualOps.HARBOR.get(verb).apply(machine,
                new VirtualOps.HarborAsk(name, image, mb, ports, level.getGameTime()));
        return result.ok() ? OpResult.ok(result.message()) : OpResult.fail(result.message());
    }

    @Override
    public long gameTime() {
        return level.getGameTime();
    }

    @Override
    public Courier.Run courier(final String playbook, final String playbookText, final String inventory,
                               final String inventoryText) {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null ? null
                : Courier.run(level, machine, host, playbook, playbookText, inventory, inventoryText);
    }

    @Override
    public List<MdArrays.View> mdArrays() {
        final IOsHost machine = machineWithDisks() == null ? null : machineWithOwnProcesses();
        return machine == null ? List.of() : MdArrays.views(machine, level.getGameTime());
    }

    @Override
    public OpResult md(final String verb, final String name, final List<String> devices) {
        final IOsHost machine = machineWithDisks() == null ? null : machineWithOwnProcesses();
        final MdVerb work = machine == null ? null : MD_VERBS.get(verb);
        if (work == null) {
            return OpResult.fail(VirtualWords.NONE.text());
        }
        final MdArrays.Result result = work.apply(machine, name, devices, level.getGameTime());
        return result.ok() ? OpResult.ok(result.message()) : OpResult.fail(result.message());
    }

    @Override
    public Helmsman.View helmView() {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null ? Helmsman.View.NONE : Helmsman.view(level, machine);
    }

    @Override
    public OpResult helm(final Helmsman.Verb verb, final String name, final String image, final int replicas) {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null) {
            return OpResult.fail(VirtualWords.NONE.text());
        }
        final Helmsman.Result result = Helmsman.act(level, machine, verb, name, image, replicas);
        return result.ok() ? OpResult.ok(result.message()) : OpResult.fail(result.message());
    }

    @Override
    public List<String> mountedBy(final String path) {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null || machine.console() == null) {
            return List.of();
        }
        return new ArrayList<>(machine.console().mountsOf(path).keySet());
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
    public int exitStatus() {
        return host.console() == null ? 0 : host.console().exitStatus();
    }

    @Override
    public void setExitStatus(final int status) {
        if (host.console() != null) {
            host.console().setExitStatus(status);
        }
    }

    @Override
    public OpResult setShellVariable(final String name, final String value) {
        if (host.console() == null) {
            return OpResult.fail(ICliMachine.MachineWords.NO_NAMES);
        }
        if (value != null && value.length() > ComputerSettings.MOST_VARIABLE_LETTERS) {
            return OpResult.fail(ICliMachine.MachineWords.VALUE_TOO_LONG.with(ComputerSettings.MOST_VARIABLE_LETTERS));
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
        if (hostBlock instanceof IOsHost machine) {
            return machine.listedJobs();
        }
        return host.console() == null ? List.of() : host.console().jobs().all();
    }

    @Override
    public MachineJobs.Job addJob(final String line, final JobWhen when) {
        if (host.console() == null) {
            return null;
        }
        // What is left running goes on in the folder it was left from; a schedule has no window to have moved in.
        final MachineJobs.Job job = host.console().jobs().add(line, when,
                when.once() ? currentLocation().dosPath() : "");
        hostBlock.setChanged();
        return job;
    }

    @Override
    public boolean stopJob(final int id) {
        if (hostBlock instanceof IOsHost machine) {
            return machine.stopJob(id);
        }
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

    /* KnotHub and OpenSouk both answer at 80, and of the two on one server the shop is the one a browser meets. */
    @Override
    public String portTaker(final String name) {
        final ProgramSpec hub = OsRegistry.getProgram(Programs.KNOT_HUB);
        final ProgramSpec shop = OsRegistry.getProgram(Programs.OPENSOUK);
        return hub != null && shop != null && hub.commandName().equals(name) && hostBlock instanceof IOsHost machine
                && machine.serviceRunning(shop) ? shop.displayName() : "";
    }

    @Override
    public List<ServiceReport> serviceReports() {
        return hostBlock instanceof IOsHost machine ? ServiceRunner.reports(machine) : List.of();
    }

    @Override
    @Nullable
    public ServiceReport serviceReport(final String name) {
        return hostBlock instanceof IOsHost machine ? ServiceRunner.report(machine, name) : null;
    }

    @Override
    public ServiceReport.Outcome serviceCommand(final String name, final ServiceReport.Verb verb) {
        if (!(hostBlock instanceof IOsHost machine)) {
            return ServiceReport.Outcome.NO_SYSTEM;
        }
        return switch (verb) {
            case START -> ServiceRunner.start(machine, name);
            case STOP -> ServiceRunner.stop(machine, name);
            case RESTART -> ServiceRunner.restart(machine, name);
            case REMOVE -> ServiceRunner.remove(machine, name);
        };
    }

    @Override
    public ServiceReport.Outcome setServiceStartup(final String name, final ServiceUnit.Startup startup) {
        return hostBlock instanceof IOsHost machine ? ServiceRunner.setStartup(machine, name, startup)
                : ServiceReport.Outcome.NO_SYSTEM;
    }

    @Override
    public ServiceReport.Outcome setServiceRestart(final String name, final ServiceUnit.Restart restart,
                                                   final int ticks) {
        return hostBlock instanceof IOsHost machine ? ServiceRunner.setRestart(machine, name, restart, ticks)
                : ServiceReport.Outcome.NO_SYSTEM;
    }

    @Override
    public ServiceReport.Outcome defineService(final ServiceUnit unit) {
        return hostBlock instanceof IOsHost machine ? ServiceRunner.define(machine, unit)
                : ServiceReport.Outcome.NO_SYSTEM;
    }

    @Override
    public void reloadServices() {
        if (hostBlock instanceof IOsHost machine) {
            ServiceRunner.reload(machine);
        }
    }

    @Override
    public boolean trustAuthority(final String network) {
        final ComputerConsoleState console = hostBlock instanceof IOsHost machine ? machine.console() : null;
        final boolean added = console != null && console.trustAuthority(network);
        if (added) {
            hostBlock.setChanged();
        }
        return added;
    }

    @Override
    public ModemReading modemReading() {
        if (!(hostBlock instanceof AbstractComputerBlockEntity computer)) {
            return ModemReading.NONE;
        }
        final InstalledModem modem = computer.modem();
        if (modem == null) {
            return ModemReading.NONE;
        }
        final boolean answering = computer.console().dialUp().server().allow();
        final Optional<DialUpCall> call = DialUpCalls.of(level).callOf(computer.getBlockPos());
        return new ModemReading(modem.model().shown(), modem.model().port(), modem.number(), answering,
                call.isPresent(), call.map(DialUpCall::up).orElse(false),
                call.map(c -> DialUpCalls.farName(level, c, computer.getBlockPos())).orElse(""),
                call.map(c -> c.model().bitsPerSecond()).orElse(0));
    }

    @Override
    public SecureCopied secureCopy(final String from, final String to, final boolean folders) {
        return new SecureCopy(this, level, remotes()).copy(from, to, folders);
    }

    @Override
    public Optional<Text> dialOut(final String number, final String password) {
        if (!(hostBlock instanceof AbstractComputerBlockEntity computer)) {
            return Optional.empty();
        }
        // The prompt is back long before the modems agree, so a password turned down is said when it is.
        return DialUpCalls.of(level).dial(level, computer, number, password,
                why -> computer.sayAtTerminal(level, new CliLine(why, CliStyle.ERROR)));
    }

    @Override
    public boolean hangUpCall() {
        final boolean inCall = DialUpCalls.of(level).callOf(hostBlock.getBlockPos()).isPresent();
        DialUpCalls.of(level).hangUp(level, hostBlock.getBlockPos(), DialUpCalls.hungUp());
        return inCall;
    }

    @Override
    public void setAnswering(final boolean answer, @Nullable final String password) {
        if (hostBlock instanceof AbstractComputerBlockEntity computer) {
            final DialUpState state = computer.console().dialUp();
            final DialUpServer allowing = state.server().allowing(answer);
            state.setServer(password == null ? allowing : allowing.withPassword(password));
            computer.setChanged();
        }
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
     * The machine's programs when one of them has this shell's terminal, or null when the prompt is free.
     *
     * <p>A terminal has one prompt, so it has at most one program in front of it; whoever is at its
     * keyboard is typing at that program until it returns.
     */
    @Nullable
    public MachinePrograms foreground() {
        final ProgramService running = sigma();
        return running == null ? null : AtTerminal.of(session, running::foreground);
    }

    @Override
    public OpResult startSigma(final String path, final int heapMb) {
        return this.startSigma(path, heapMb, List.of());
    }

    @Override
    public OpResult startTool(final String name, final List<String> arguments) {
        final ProgramService running = sigma();
        final OpResult started = running == null ? OpResult.fail(CliTexts.SAID_BY.with(name, CANNOT_RUN))
                : AtTerminal.of(session, () -> running.startToolAtTerminal(name, arguments));
        if (started.ok()) {
            this.givesPromptBack();
        }
        return started;
    }

    @Override
    public OpResult startSigma(final String path, final int heapMb, final List<String> arguments) {
        final ProgramService running = sigma();
        final OpResult started = running == null ? OpResult.fail(CliTexts.SAID_BY.with(SIGMA, CANNOT_RUN))
                : AtTerminal.of(session, () -> backgrounded() ? running.startInBackground(path, heapMb, arguments)
                        : running.startAtTerminal(path, heapMb, arguments));
        if (started.ok()) {
            report(JscEvents.SIGMA_RUN, "");
            if (!backgrounded()) {
                this.givesPromptBack();
            }
            if (typist != null) {
                ProgramTravels.ran(typist, FsPaths.fileName(path.replace('\\', '/')),
                        hostBlock.getBlockPos().asLong());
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

    /* The prompt that comes back when what was just started returns is this one, in the folder it was started from. */
    private void givesPromptBack() {
        final MachinePrograms front = this.foreground();
        if (front != null) {
            final CliLine prompt = this.promptLine();
            AtTerminal.run(session, () -> front.holdPrompt(prompt));
        }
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

    @Override
    @Nullable
    public List<Text> sigmaLog(final int id) {
        final ProgramService running = sigma();
        return running == null ? null : running.printed(id);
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
        // Then the crowd the system runs of its own and the network's services, as a real list shows them.
        for (final LiveProcess own : ProcessTable.of(machine, level.getGameTime())) {
            if (own.pid() == out.getFirst().id() || own.group() == ProcessDef.Group.APPS) {
                continue;
            }
            final long held = own.memKb() * 1_024L;
            final ProgramSpec service = OsRegistry.serviceAt(SystemProcesses.serviceIndex(own.pid()));
            final String file = service == null ? own.image()
                    : SystemProcesses.serviceFile(platform, service.commandName());
            out.add(new SigmaProcess(own.pid(), own.command(), RUNNING, held, held, file));
        }
        return out;
    }

    @Override
    public List<LiveProcess> liveProcesses() {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null ? List.of() : ProcessTable.of(machine, level.getGameTime());
    }

    @Override
    public OpResult renice(final int pid, final int nice) {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine != null && ProcessActions.prioritise(machine, level.getGameTime(), pid,
                ProcessFigures.Priority.ofNice(nice))) {
            machine.setChanged();
            return OpResult.ok("");
        }
        return OpResult.fail(ICliProcesses.ProcessWords.NO_SUCH_PROCESS.with(pid));
    }

    @Override
    @Nullable
    public Hypervisor hypervisor() {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null ? null : VirtualHosts.hypervisorOf(machine).orElse(null);
    }

    @Override
    @Nullable
    public VmView virtualMachines() {
        final IOsHost machine = machineWithOwnProcesses();
        final Hypervisor hypervisor = machine == null ? null : VirtualHosts.hypervisorOf(machine).orElse(null);
        if (hypervisor == null) {
            return null;
        }
        final VmLedger ledger = VirtualHosts.ledger(machine, hypervisor);
        final List<GuestRow> rows = new ArrayList<>();
        for (final GuestVm guest : VirtualHosts.guests(machine)) {
            final ResourceLocation id = ResourceLocation.tryParse(guest.systemId());
            final OsDef system = id == null ? null : OsRegistry.getOs(id);
            rows.add(new GuestRow(guest, system == null ? guest.systemId() : system.displayName(),
                    system == null ? "" : system.platform().label().toUpperCase(Locale.ROOT)));
        }
        return new VmView(hypervisor.shown(), hostname(), ledger.hostCores(), ledger.hostMb(), ledger.keptCores(),
                ledger.keptMb(), ledger.freeCores(), ledger.freeMb(), hypervisor.overheadPercent(), rows);
    }

    @Override
    public OpResult virtual(final VmVerb verb, final String name, final String system, final int vcpus,
                            final int mb) {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null) {
            return OpResult.fail(ICliVirtual.VirtualWords.NONE.text());
        }
        final VirtualHosts.Result done = VirtualOps.VERBS.get(verb).apply(machine, new VirtualOps.Ask(name,
                VirtualHosts.systemFor(machine, system), vcpus, mb, level.getGameTime()));
        return new OpResult(done.ok(), done.message());
    }

    @Override
    public List<SunRayRegistry.Unit> sunRayUnits() {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null || machine.console() == null ? List.of() : machine.console().sunRays().units();
    }

    @Override
    public List<SunRayRegistry.Session> sunRaySessions() {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null || machine.console() == null ? List.of() : machine.console().sunRays().sessions();
    }

    @Override
    public List<ZoneDef> zones() {
        final IOsHost machine = machineWithOwnProcesses();
        return machine == null ? List.of() : Zones.of(machine);
    }

    @Override
    public OpResult zone(final Zones.Verb verb, final String name, final int shares, final int capMb) {
        final IOsHost machine = machineWithOwnProcesses();
        if (machine == null) {
            return OpResult.fail(ICliVirtual.VirtualWords.NONE.text());
        }
        final VirtualHosts.Result done = Zones.act(machine, verb, name, shares, capMb);
        return new OpResult(done.ok(), done.message());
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
        final Optional<ProgramSpec> service = ProcessTable.serviceAt(machine, pid);
        if (service.isPresent()) {
            machine.endService(service.get().id());
            return OpResult.ok(SERVICE_ENDED.with(pid));
        }
        // One of the crowd ends as its role says: the network's takes the network with it, init restarts it or not.
        // A window's program closes as the task manager closes it, so a kill of one is never a quiet nothing.
        final ProcessActions.Ending crowd = ProcessActions.end(machine, level.getGameTime(), pid, false, true,
                window -> WindowKills.end(machine, level, window));
        if (crowd == ProcessActions.Ending.ENDED || crowd == ProcessActions.Ending.SYSTEM_DOWN) {
            return OpResult.ok("");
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

    /* The service {@code program} as this very server runs it, or null when it is no server or does not run it now. */
    @Nullable
    private ServerServices.Host serviceHere(final ResourceLocation program) {
        if (!(hostBlock instanceof IServerHost holder)) {
            return null;
        }
        final int slot = holder.soleComputerSlot();
        return slot >= 0 && holder.serviceUp(slot, program) ? new ServerServices.Host(holder, slot) : null;
    }

    /*
     * This machine, when its own disks are this shell's to work on; null inside one of its guests, a virtual machine or
     * a zone, which is kept in its folder and never sees the disks under it.
     */
    @Nullable
    private IOsHost machineWithDisks() {
        return host instanceof IOsHost machine && machine.guestRoot() == null ? machine : null;
    }

    /*
     * This machine, when it is a computer or a server running a system whose own processes a prompt lists and reaches:
     * a Unix, Frames or NonStop OS. Null otherwise.
     */
    @Nullable
    private IOsHost machineWithOwnProcesses() {
        if (!(hostBlock instanceof IOsHost machine)) {
            return null;
        }
        final OsDef system = machine.installedOs();
        return system != null && (CommandScope.UNIX_SYSTEMS.contains(system.platform())
                || system.platform() == Platform.FRAMES || system.platform() == Platform.NONSTOP) ? machine : null;
    }

    /*
     * The folder a build or a publish named, as a whole path from the drive's root: "." or "..\minos" name the folder
     * the prompt stands in or one beside it, and the system is kept under that folder's own name.
     */
    private String wholeFolder(final String folder) {
        return DosPath.resolve(currentLocation(), folder).storagePath();
    }

    /*
     * Whose build this is: whoever is typing, or, for a job, a script or a remote shell, which have nobody at them,
     * whoever works the machine it runs on. Null when nobody ever did.
     */
    @Nullable
    private UUID builder() {
        return typist != null ? typist.getUUID() : MachineOperators.idOf(hostBlock).orElse(null);
    }
}
