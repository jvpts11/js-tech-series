/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.IndexMemory;
import dev.jstech.computers.database.IndexWeight;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.machine.InstallService;
import dev.jstech.computers.machine.IqlService;
import dev.jstech.computers.machine.MachineConfigService;
import dev.jstech.computers.machine.MachineJournals;
import dev.jstech.computers.machine.MainframeStatsService;
import dev.jstech.computers.machine.NetworkPathResolver;
import dev.jstech.computers.machine.NetworkReadService;
import dev.jstech.computers.machine.OpenComputer;
import dev.jstech.computers.machine.OperationsService;
import dev.jstech.computers.machine.PackageService;
import dev.jstech.computers.machine.PortsService;
import dev.jstech.computers.machine.ProgramService;
import dev.jstech.computers.machine.ReadySiteText;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.payload.files.FileAccess;
import dev.jstech.computers.operation.payload.social.KeptConversations;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.MachineMemory;
import dev.jstech.computers.os.MachineSwap;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.UnixTree;
import dev.jstech.computers.os.boot.BootLines;
import dev.jstech.computers.os.devices.DeviceMap;
import dev.jstech.computers.os.devices.DeviceMaps;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.LinuxDisks;
import dev.jstech.computers.os.journal.JournalEntry;
import dev.jstech.computers.os.journal.MachineJournal;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.IKeptConversations;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.TtyScriptProcess;
import dev.jstech.computers.rack.NeverstopFacts;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.sigma.blazar.ReadySite;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwner;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The machine a shell runs on: what it is, what system it runs, the services a command reaches it through, and who
 * is typing. The first layer of {@link ServerCliComputer}, which the files, the network and the software are each
 * laid over in a layer of their own.
 */
@TextHolder
abstract class ServerCliShell implements ICliComputer {

    /* The drive the system is on, which what is installed is on with it. */
    private static final String SYSTEM_DRIVE = "C:";
    private static final TextKey WORLD_TIME = TextKey.of("jsc.cli.machine.world_time", "Day %s, %s");
    /* A system with no desktop says what it has instead, which is its own terminal. */
    private static final TextKey NO_DESKTOP = TextKey.of("jsc.cli.machine.no_desktop", "none (%s)");
    /* A program of the machine's by its name, and what it does. */
    private static final TextKey PROGRAM_IS = TextKey.of("jsc.cli.machine.program_is", "%s: %s");
    /* The numbers given to what runs with no number of its own, past the programs' first ones. */
    private static final int FIRST_UNNUMBERED_PID = 1_000;
    private static final int UNNUMBERED_PIDS = 3_000;
    /* What each desktop's file manager is started by; KDE had Konqueror for it before Dolphin, and keeps both. */
    private static final Map<String, List<String>> FILE_MANAGERS = Map.of("gnome", List.of("nautilus"),
            "kde_plasma", List.of("dolphin", "konqueror"), "cinnamon", List.of("nemo"), "cde", List.of("dtfile"),
            "openwindows", List.of("filemgr"));
    private static final List<String> FRAMES_FILE_MANAGER = List.of("explorer");

    protected final IComputerTerminalHost host;
    protected final BlockEntity hostBlock;
    protected final ServerLevel level;
    /**
     * Who is typing, when somebody is.
     *
     * <p>Most of what a machine does is the machine's own and has no one in front of it: a program, a service,
     * a schedule. A few words are about the person at the keyboard, though, and those are exactly the words
     * that cannot work from anywhere else: taking items into your own hands, or handing over what you are
     * holding. A shell built with nobody typing simply has no one to hand anything to, which is what a session
     * opened on another machine is, and it says so rather than reaching across the world for a player.
     */
    @Nullable
    protected final ServerPlayer typist;
    /** The terminal this prompt speaks for: the one being spoken for as it was made, unless it is told another. */
    protected int session = AtTerminal.now();
    /** Where a job left with the machine stands, which moves no window's prompt; null for a shell somebody types at. */
    @Nullable
    protected DosPath.Location jobAt;
    // Set by the reboot verb during a command run; the payload handler reads it once the shell returns.
    private boolean firmwareReboot;
    private boolean reboot;
    private boolean rebootAfterWords;

    protected ServerCliShell(final IComputerTerminalHost host, final ServerLevel level,
                             @Nullable final ServerPlayer typist) {
        this.host = host;
        this.hostBlock = (BlockEntity) host;
        // A machine reached over a network linked from another dimension is in that one, its cables and disks with it.
        this.level = hostBlock.getLevel() instanceof ServerLevel own ? own : level;
        this.typist = typist;
    }

    /**
     * Says which terminal window's shell this is.
     *
     * <p>A window that has moved with {@code cd} is where it went, whatever the other windows and the
     * full-screen prompt are doing; one that has not is wherever the machine's prompt is.
     */
    public void useSession(final int session) {
        this.session = session;
    }

    /**
     * Says this shell runs a job left with the machine, in {@code folder}, a path from its drive's root, or where the
     * machine's prompt stands when that is empty. Moving with {@code cd} then moves the job and nobody's prompt, and a
     * program it starts leaves the terminal to whoever is at it.
     */
    public void inBackground(final String folder) {
        this.jobAt = folder.isEmpty() ? currentLocation() : DosPath.resolve(currentLocation(), folder);
    }

    /** Whether this shell runs a job left with the machine, with nobody typing at it. */
    protected boolean backgrounded() {
        return this.jobAt != null;
    }

    /** Who is typing, or empty when a script, a service or a program is. */
    public Optional<ServerPlayer> typist() {
        return Optional.ofNullable(typist);
    }

    /** The machine this shell is on, as another mod sees it; empty for a host that is no computer. */
    public Optional<IComputer> opened() {
        return OpenComputer.of(hostBlock);
    }

    /** The terminal window's shell session this one speaks for, 0 for the machine's own prompt. */
    public int session() {
        return this.session;
    }

    /** The name the network's log knows a statement typed here by: the computer's, and that it was IQL. */
    String originLabel() {
        return host.originLabel(MoveLabels.IQL);
    }

    /** The machine this shell is, on its network, or null for one with no node yet. */
    @Nullable
    @Override
    public NodeUuid hostNode() {
        return host instanceof IOsHost machine ? machine.nodeUuid() : null;
    }

    @Override
    public void report(final String event, final String detail) {
        if (typist != null) {
            JscEvents.award(typist, event, detail);
        } else {
            JscEvents.awardOperator(hostBlock, event, detail);
        }
    }

    @Override
    public String name() {
        // The Mainframe has no custom name; its kind is shown by type() instead.
        if (hostBlock instanceof IOsHost computer) {
            return computer.customName();
        }
        return "";
    }

    @Override
    public String type() {
        return RemoteComputerService.typeOf(hostBlock).english();
    }

    @Override
    public Object hostBlock() {
        return hostBlock;
    }

    /** The block this shell runs on. */
    public BlockEntity machine() {
        return hostBlock;
    }

    @Override
    public String nodeId() {
        final NodeUuid node;
        if (hostBlock instanceof IOsHost computer) {
            node = computer.nodeUuid();
        } else if (hostBlock instanceof MainframeBlockEntity mainframe) {
            node = mainframe.nodeUuid();
        } else {
            node = null;
        }
        return node == null ? "------" : ShortId.of(node.asString());
    }

    @Override
    public boolean running() {
        return host.computerRunning();
    }

    @Override
    public long cpuCapacity() {
        return host.orchestrationCapacity();
    }

    @Override
    public long ramBuffer() {
        return host.computerRamBuffer();
    }

    @Override
    public String hostname() {
        // The host resolves its own name so the shell, the provenance rows and the remote host list agree.
        return host.hostname();
    }

    @Override
    public DeviceMap devices() {
        return hostBlock instanceof IOsHost computer ? DeviceMaps.of(level, computer) : null;
    }

    @Override
    public boolean setDeviceDisabled(final long pos, final boolean disabled) {
        if (!(hostBlock instanceof IOsHost computer) || !computer.linkedEndpoints().contains(pos)) {
            return false;
        }
        computer.setDisabled(pos, disabled);
        return true;
    }

    @Override
    public ShellFamily shellFamily() {
        return ServerCliComputer.shellFamilyOf(hostBlock);
    }

    /** The machine's system rings its bell, or its case's speaker beeps where the system has none. */
    @Override
    public void bell() {
        if (hostBlock instanceof IOsHost machine) {
            machine.bell(level);
        }
    }

    @Override
    public Platform platform() {
        if (!(hostBlock instanceof IOsHost computer)) {
            return Platform.LINUX;
        }
        // A machine booted from Arch's or Gentoo's live medium runs Linux, whatever system its disk still holds.
        if (computer.console() != null && computer.console().liveInstall() != null) {
            return Platform.LINUX;
        }
        final OsDef os = computer.installedOs();
        return os == null ? Platform.LINUX : os.platform();
    }

    @Override
    public UnixTree tree() {
        return UnixTree.of(platform());
    }

    @Override
    public int osEdition() {
        return hostBlock instanceof IOsHost computer ? OsRegistry.osVersionRank(computer.installedOsId()) : 0;
    }

    @Override
    public Era era() {
        final Era installed = hostBlock instanceof IOsHost computer ? computer.installedEra() : null;
        return installed == null ? HardwareEra.STANDARD : installed;
    }

    @Override
    public boolean hostIs(final HostScope scope) {
        /* A rack answers as the server mounted in it, which is what a server-only command belongs to. */
        return scope.admits(hostBlock instanceof IOsHost machine ? machine.machine() : HostScope.ANY);
    }

    @Override
    public boolean hasFiles() {
        return hostBlock instanceof IOsHost computer
                && FileAccess.filesystemKindOf(computer) != FilesystemKind.NONE;
    }

    /*
     * A rack's unit is an IOsHost with files of its own, but it is the rack block that runs no Sigma program: only
     * a computer with a board of its own, which is what sigma() answers for, ever holds one.
     */
    @Override
    public boolean canRunPrograms() {
        return sigma() != null;
    }

    @Override
    @Nullable
    public Text programNamed(final String word) {
        if (host.console() == null) {
            return null;
        }
        for (final ProgramSpec spec : Programs.all()) {
            if (spec.commandName().equalsIgnoreCase(word) && hasProgram(spec.id())) {
                return PROGRAM_IS.with(TextKey.of(spec.titleKey(), spec.displayName()),
                        TextKey.of(spec.descriptionKey(), spec.description()));
            }
        }
        return null;
    }

    /* Only a Unix-like system runs without a desktop and still has programs with windows to install. */
    @Override
    public boolean windowsWithoutDesktop(final String word) {
        if (!(hostBlock instanceof IOsHost computer) || computer.installedDesktopId() != null
                || shellFamily() != ShellFamily.POSIX || host.console() == null) {
            return false;
        }
        for (final ProgramSpec spec : Programs.all()) {
            if (spec.kind() == ProgramKind.APP && spec.commandName().equalsIgnoreCase(word)
                    && host.console().isInstalled(spec.id().toString())) {
                return true;
            }
        }
        return false;
    }

    @Override
    @Nullable
    public ITtyProcess siteSetup(final String word) {
        if (!(hostBlock instanceof IOsHost computer) || computer.networkUuid() == null || computer.nodeUuid() == null) {
            return null;
        }
        final NetworkHosts.Host server = HostIndex.nodeOf(level, computer.networkUuid(), computer.nodeUuid())
                .orElse(null);
        for (final ProgramSpec spec : Programs.all()) {
            final ReadySite site = server != null && spec.commandName().equalsIgnoreCase(word)
                    ? ReadySite.ofProgram(spec.id().getPath()).orElse(null) : null;
            if (site != null) {
                return new TtyScriptProcess(ReadySiteText.of(level, server, site, spec.displayName()));
            }
        }
        return null;
    }

    /* A program of the desktop the machine starts, by its command: installed, and one this kind of machine runs. */
    @Override
    @Nullable
    public String windowNamed(final String word) {
        if (!(hostBlock instanceof IOsHost computer) || computer.installedDesktopId() == null || dosMode()) {
            return null;
        }
        for (final ProgramSpec spec : Programs.all()) {
            if (Programs.launchedFromDesktop(spec) && spec.commandName().equalsIgnoreCase(word)
                    && spec.hostScope().admits(computer.machine()) && hasProgram(spec.id())) {
                return JsComputers.MODID.equals(spec.id().getNamespace()) ? spec.id().getPath()
                        : spec.id().toString();
            }
        }
        return null;
    }

    /* Whether the machine has a port of any kind a peripheral could take. */
    @Override
    public boolean hasPorts() {
        if (!(hostBlock instanceof IPeripheralOwner owner)) {
            return false;
        }
        for (final PortKind kind : PortKind.values()) {
            if (owner.ports(kind) > 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int processorBits() {
        return hostBlock instanceof IOsHost computer ? computer.processorBits() : 64;
    }

    @Override
    public String processorIsa() {
        return hostBlock instanceof IOsHost computer ? computer.processorIsa() : "";
    }

    @Override
    public boolean hasDesktop() {
        return hostBlock instanceof IOsHost computer && computer.installedDesktopId() != null;
    }

    @Override
    public List<String> fileManagers() {
        if (!(hostBlock instanceof IOsHost computer) || computer.installedDesktopId() == null || dosMode()) {
            return List.of();
        }
        return platform() == Platform.FRAMES ? FRAMES_FILE_MANAGER
                : FILE_MANAGERS.getOrDefault(computer.installedDesktopId().getPath(), List.of());
    }

    @Override
    public String processorDesign() {
        final ComputerBuild build = hostBlock instanceof IOsHost computer ? computer.currentBuild() : null;
        if (build == null) {
            return "";
        }
        for (final CpuSpec cpu : build.cpus()) {
            if (cpu.design() != null) {
                return cpu.design().arch().id();
            }
        }
        return "";
    }

    @Override
    public void requestFirmwareReboot() {
        this.firmwareReboot = true;
    }

    @Override
    public boolean firmwareRebootRequested() {
        return firmwareReboot;
    }

    @Override
    public void requestReboot() {
        this.reboot = true;
    }

    @Override
    public boolean dosMode() {
        return host.console() != null && host.console().dosMode();
    }

    @Override
    public int cores() {
        return hostBlock instanceof IOsHost machine ? machine.cpuCores() : 1;
    }

    @Override
    public boolean rebootRequested() {
        return reboot;
    }

    /**
     * Asks for a reboot that waits a moment, so the last line the command printed, such as an installer's "Rebooting
     * into the new system", is read on the glass before the machine goes down.
     */
    public void requestRebootAfterWords() {
        this.reboot = true;
        this.rebootAfterWords = true;
    }

    /** Whether the reboot asked for waits until its last words have been read. */
    public boolean rebootAfterWords() {
        return rebootAfterWords;
    }

    @Override
    public SystemInfo systemInfo() {
        if (!(hostBlock instanceof IOsHost computer) || computer.installedOs() == null) {
            return null;
        }
        final OsDef os = computer.installedOs();
        final ResourceLocation desktopId = computer.installedDesktopId();
        final DesktopEnvironmentDef chrome = desktopId == null ? null : OsRegistry.getDesktop(desktopId);
        final ItemStack systemDisk = computer.systemDisk();
        // In megabytes, as what is free is counted: a disk holds so many items, each the era's megabytes.
        final long totalMb = HardwareRegistry.disk(systemDisk) instanceof DiskSpec spec
                ? DiskPartitions.capacityItems(systemDisk) * EraStorage.mbPerItem(spec.era()) : 0L;
        final long freeMb = Math.min(totalMb, computer.systemDiskFreeMb());
        final ComputerConsoleState console = host.console();
        final ProgramSpec prompt = OsRegistry.getProgram(Programs.COMMAND_PROMPT);
        return new SystemInfo(
                os.id().getPath(),
                os.displayName(),
                shellFamily() == ShellFamily.POSIX
                        ? KernelNames.kernel(os.platform(), computer.processorBits(), computer.processorIsa(),
                                os.id().getPath())
                        : os.platform() == Platform.FRAMES ? KernelNames.frames(os.familyRank())
                        : "JSC " + os.id().getPath(),
                hostname(),
                os.shell().serializedName(),
                chrome != null ? chrome.displayName()
                        : NO_DESKTOP.with(KernelNames.terminal(os.platform())).english(),
                chrome != null && prompt != null ? chrome.nameOf(prompt).english()
                        : KernelNames.terminal(os.platform()),
                computer.maxCpuMhz() + " MHz",
                MachineMemory.totalMb(computer),
                Math.max(0L, totalMb - freeMb),
                totalMb,
                console == null ? 0 : console.installed().size(),
                // Since the machine's system last came up: a reboot starts it again, as on a real one.
                computer.upTicks(level.getGameTime()));
    }

    @Override
    public Text worldTime() {
        /*
         * The world's own clock, read the way the game reads it: day zero is the first day, as every clock of the
         * machines counts it, and the hours run from six in the morning, which is when a day starts here.
         */
        final long time = level.getDayTime();
        final long day = time / 24000L;
        final long minutes = (time % 24000L) * 60L / 1000L + 6L * 60L;
        return WORLD_TIME.with(day, String.format(Locale.ROOT, "%02d:%02d", minutes / 60L % 24L, minutes % 60L));
    }

    /* The Messenger Service's conversations are kept by the server this shell addresses, in a rack or on the floor. */
    @Override
    @Nullable
    public IKeptConversations keptConversations() {
        if (!(hostBlock instanceof IServerHost holder) || holder.soleComputerSlot() < 0) {
            return null;
        }
        return KeptConversations.at(level, new ServerServices.Host(holder, holder.soleComputerSlot()));
    }

    @Override
    public Optional<NeverstopFacts> neverstop() {
        return hostBlock instanceof IOsHost computer ? computer.neverstop() : Optional.empty();
    }

    @Override
    public MemoryUse memory() {
        if (!(hostBlock instanceof IOsHost computer)) {
            return new MemoryUse(0, 0, 0L);
        }
        final RamLedger ledger = computer.ramLedger();
        return new MemoryUse(ledger.totalMb(), ledger.usedMb(), ledger.heldBytes());
    }

    @Override
    public List<IndexLine> indexLines() {
        if (!(hostBlock instanceof MainframeBlockEntity mainframe) || mainframe.networkUuid() == null) {
            return List.of();
        }
        final IndexMemory.State state = mainframe.indexMemory();
        final List<IndexLine> out = new ArrayList<>();
        final long masterRows = mainframe.networkIndex().catalogRows();
        out.add(new IndexLine(RowRunner.MASTER, masterRows, masterRows * IndexWeight.ITEM_ROW_BYTES, 0));
        for (final Database database : DatabaseStore.of(level.getServer()).on(mainframe.networkUuid().value())) {
            if (!RowRunner.MASTER.equalsIgnoreCase(database.name())) {
                out.add(new IndexLine(database.name(), database.rowCount(), database.rowBytes(), 0));
            }
        }
        final int onDisk = state.neededBytes() <= 0L ? 0
                : (int) Math.round(state.onDiskBytes() * 100.0 / state.neededBytes());
        out.add(new IndexLine("", state.neededBytes(), state.capacityBytes(), onDisk));
        return out;
    }

    @Override
    public SwapUse swap() {
        if (!(hostBlock instanceof IOsHost computer) || computer.installedOs() == null) {
            return SwapUse.NONE;
        }
        final MachineSwap.Swap swap = MachineSwap.of(computer);
        final RamLedger ledger = computer.ramLedger();
        final int used = ledger.swapUsedMb();
        // Each swap partition carries its share of what is in swap, by its size, as a kernel spreads it over them.
        final List<SwapArea> areas = new ArrayList<>();
        final LinuxDisks linux = DiskTools.linuxDisks(computer);
        for (final MachineSwap.Area area : swap.areas()) {
            areas.add(new SwapArea(MachineSwap.deviceName(computer.installedOs().platform(), area, linux),
                    area.sizeMb(), swap.sizeMb() == 0 ? 0 : (int) ((long) used * area.sizeMb() / swap.sizeMb())));
        }
        final List<SwapProgram> programs = new ArrayList<>();
        final Map<RamLedger.Entry, RamLedger.Swapped> inSwap = new HashMap<>();
        for (final RamLedger.Swapped swapped : ledger.swapped()) {
            inSwap.put(swapped.entry(), swapped);
        }
        for (final RamLedger.Entry entry : ledger.entries()) {
            if (entry.kind() == RamLedger.Kind.SYSTEM || entry.kind() == RamLedger.Kind.GRAPHICS) {
                continue;
            }
            final RamLedger.Swapped swapped = inSwap.get(entry);
            // A window's program goes by the number a process list gives it, not by the window's own.
            final int pid = entry.kind() == RamLedger.Kind.WINDOW
                    ? ProcessTable.windowPid(entry.id(), computer.installedOs().platform() == Platform.FRAMES)
                    : entry.id() > 0 ? entry.id() : stablePid(entry);
            programs.add(new SwapProgram(pid, entry.name(), entry.mb(),
                    entry.heldBytes(), swapped == null ? 0 : swapped.inSwapMb(),
                    swapped == null ? 100 : swapped.speedPercent()));
        }
        return new SwapUse(swap.sizeMb(), used, areas, swap.pageFile() == null ? "" : swap.pageFile(), programs,
                swap.speedPercent());
    }

    @Override
    public List<String> kernelLog() {
        if (!(hostBlock instanceof IOsHost computer)) {
            return List.of();
        }
        final List<String> log = new ArrayList<>(BootLines.kernelLog(computer));
        log.addAll(computer.memoryLog());
        return log;
    }

    @Override
    @Nullable
    public String packageProgram(final String word) {
        final ComputerConsoleState console = hostBlock instanceof IOsHost computer ? computer.console() : null;
        if (console == null) {
            return null;
        }
        final boolean dos = shellFamily() == ShellFamily.DOS;
        for (final ComputerConsoleState.Community each : console.community()) {
            // A desktop a player published is a folder, which nothing runs: it reads as no file at all.
            if ((dos ? each.name().equalsIgnoreCase(word) : each.name().equals(word))
                    && files().readFile(SYSTEM_DRIVE + each.entry()).ok()) {
                return dos ? SYSTEM_DRIVE + each.entry().replace('/', '\\') : each.entry();
            }
        }
        return null;
    }

    @Override
    public List<JournalEntry> journal() {
        final MachineJournal journal = hostBlock instanceof IOsHost computer ? MachineJournals.of(computer) : null;
        return journal == null ? List.of() : journal.entries();
    }

    @Override
    public boolean listsEverything() {
        return ComputersServerConfig.listCommands();
    }

    /** The Mainframe of the network this machine is on, or null off any network. */
    @Nullable
    public MainframeBlockEntity mainframe() {
        final NetworkUuid net = host.networkUuid();
        if (net == null) {
            return null;
        }
        return NetworkSystem.get(level).mainframePositionOf(net)
                .map(pos -> Loaded.blockEntity(level, BlockPos.of(pos)) instanceof MainframeBlockEntity mf ? mf : null)
                .orElse(null);
    }

    /** Where a path on another machine of the network leads, followed on that machine's own shell. */
    protected NetworkPathResolver networkPaths() {
        return remotes().paths();
    }

    /** What this machine keeps about itself, as this shell reads and changes it. */
    protected MachineConfigService config() {
        return new MachineConfigService(host, level, files());
    }

    /** The other computers of this machine's network, as this shell reaches them. */
    protected RemoteComputerService remotes() {
        return new RemoteComputerService(host, level);
    }

    /** What is installed on this machine, and the installing itself, as this shell reaches it. */
    protected InstallService installs() {
        return new InstallService(host, level, packages());
    }

    /** The packages this machine installs over its network's Mirror, as this shell reaches them. */
    protected PackageService packages() {
        return new PackageService(host, level, files(), iql());
    }

    /** The ports tree on this machine and the ports built from it, as this shell reaches them. */
    protected PortsService ports() {
        return new PortsService(host, level, packages());
    }

    /** The network's own language, as this shell speaks it. */
    protected IqlService iql() {
        return new IqlService(host, level, files(), operations(), networkReads());
    }

    /** What the Mainframe of this machine's network keeps about the work it has done. */
    protected MainframeStatsService mainframeStats() {
        return new MainframeStatsService(host, level);
    }

    /** The work this machine asks of its network, as this shell asks for it. */
    protected OperationsService operations() {
        return new OperationsService(host, level, this);
    }

    /** The data network this machine is on, as this shell reads it. */
    protected NetworkReadService networkReads() {
        return new NetworkReadService(host, level, this, operations());
    }

    /** This machine's drives as this shell reaches them, from where this shell's window stands. */
    protected FileService files() {
        return filesAt(this::currentLocation);
    }

    /** This machine's drives as this shell reaches them, from the folder {@code where} answers. */
    public FileService filesAt(final Supplier<DosPath.Location> where) {
        return new FileService(hostBlock, level, networkPaths(), where);
    }

    /**
     * The programs running on this machine, as this shell reaches them; null when the machine runs none at all.
     *
     * <p>Named for the language rather than for programs, since this shell already answers {@code programs()} with
     * what is installed, which is another thing entirely.
     */
    @Nullable
    protected ProgramService sigma() {
        if (hostBlock instanceof AbstractComputerBlockEntity computer) {
            return new ProgramService(computer, host, level, files(), remotes());
        }
        /*
         * A server runs programs as a computer does, each server its own; the rack or the Floor Server holding it
         * answers for this one.
         */
        return hostBlock instanceof AbstractServerHostBlockEntity holder && holder.programs() != null
                ? new ProgramService(holder, host, level, files(), remotes()) : null;
    }

    /*
     * A number for something running that has none of its own (a window, a service), the same every time it is asked,
     * so a listing of what runs reads the same twice.
     */
    private static int stablePid(final RamLedger.Entry entry) {
        return FIRST_UNNUMBERED_PID + Math.floorMod((entry.kind().serializedName() + entry.key() + entry.name())
                .hashCode(), UNNUMBERED_PIDS);
    }
}
