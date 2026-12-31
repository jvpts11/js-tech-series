/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.advancement.HardwareMilestones;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.advancement.MachineOperators;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.audio.MachineVoices;
import dev.jstech.computers.benchmark.BenchDesk;
import dev.jstech.computers.audio.MusicDownloads;
import dev.jstech.computers.audio.MusicPlayer;
import dev.jstech.computers.audio.ProgramCue;
import dev.jstech.computers.audio.ProgramSounds;
import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.block.IEraChassisBlock;
import dev.jstech.computers.client.audio.MachineSoundSources;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.dialup.DialUpCall;
import dev.jstech.computers.dialup.DialUpCalls;
import dev.jstech.computers.dialup.InstalledModem;
import dev.jstech.computers.dialup.TelephoneDirectory;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.hardware.CaseCooling;
import dev.jstech.computers.hardware.CaseFanSpec;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.MachineReadings;
import dev.jstech.computers.hardware.MachineReadingsNbt;
import dev.jstech.computers.hardware.ComputerDef;
import dev.jstech.computers.hardware.CoolerSpec;
import dev.jstech.computers.hardware.CoolingFit;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.hardware.ThermalModel;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.hardware.TowerBoards;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.ExpansionSlotGroup;
import dev.jstech.computers.hardware.GpuBridgeSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.LinkedGraphics;
import dev.jstech.computers.hardware.WifiCardSpec;
import dev.jstech.computers.hardware.MachinePorts;
import dev.jstech.computers.hardware.ModemCardSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PartFitting;
import dev.jstech.computers.hardware.PhiCoprocessorSpec;
import dev.jstech.computers.hardware.PsuTexts;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.hardware.SoundCardSpec;
import dev.jstech.computers.hardware.WorkshopCardSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.item.BayDriveItem;
import dev.jstech.computers.item.GpuBridgeItem;
import dev.jstech.computers.machine.BroughtWork;
import dev.jstech.computers.machine.ComputerEvents;
import dev.jstech.computers.machine.FileCopyJobs;
import dev.jstech.computers.machine.HarborPrograms;
import dev.jstech.computers.machine.MachineJournals;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.machine.NetworkReadService;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.machine.ServiceRunner;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.monitor.VideoMemory;
import dev.jstech.computers.operation.MemoryCopies;
import dev.jstech.computers.operation.payload.DesktopBalloonPayload;
import dev.jstech.computers.operation.payload.MachineReadingsPayload;
import dev.jstech.computers.operation.payload.OpenSystemBootPayload;
import dev.jstech.computers.operation.payload.crash.MemoryAskPayload;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.program.DesktopShellPayloads;
import dev.jstech.computers.os.FirmwareSettings;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.player.SystemRun;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.SharedGlass;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.os.boot.BootIdentity;
import dev.jstech.computers.os.boot.BootLines;
import dev.jstech.computers.os.boot.BootRunner;
import dev.jstech.computers.os.boot.BootSequence;
import dev.jstech.computers.os.boot.BootSplash;
import dev.jstech.computers.os.boot.BootTiming;
import dev.jstech.computers.os.boot.DiskCheck;
import dev.jstech.computers.os.boot.DiskChecks;
import dev.jstech.computers.os.boot.SystemWelcome;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.crash.CrashPage;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.install.OsInstallRunner;
import dev.jstech.computers.os.defrag.DefragRunner;
import dev.jstech.computers.teracoin.LightkeepRunner;
import dev.jstech.computers.teracoin.MinerRunner;
import dev.jstech.computers.teracoin.WalletPrinting;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.portable.AlertKind;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.job.MachineJobs;
import dev.jstech.computers.registry.ComputerRegistry;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.Corruption;
import dev.jstech.computers.storage.DiskCorruption;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wireless.KnownWifi;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.computers.wireless.WifiJoin;
import dev.jstech.computers.wireless.WirelessLink;
import dev.jstech.core.audio.IAudioHost;
import dev.jstech.core.audio.LoopRequest;
import dev.jstech.core.audio.StereoSide;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.LongField;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.peripheral.ControlLinks;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwnerSupport;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.jstechseries.peripheral.PeripheralPorts;
import dev.jstech.core.jstechseries.peripheral.PeripheralReconciler;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.moving.BlockMove;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.persistence.HeldIdentities;
import dev.jstech.core.persistence.IIdentified;
import dev.jstech.core.persistence.IIdentityHolder;
import dev.jstech.core.persistence.Identity;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Shared base for every computer that is a BLOCK (Personal Computer, Mainframe, Crafting Computer, and
 * future ones such as Subframe / Supercomputer / AI Server).
 *
 * <p>What a computer is made of is held in parts, each owning one matter of it: the hardware installed and
 * what it adds up to, the power, where it stands on the data network, what hangs off its peripheral cables,
 * the system it boots and the session it runs it in, the console that rides on its disk, the programs it is
 * running, the players watching it, and what it sends them.
 *
 * <p>This class is where those parts are put together. It holds them, answers to the names the rest of the
 * mod has always called, decides what THIS kind of computer accepts in a slot, which is the one thing each
 * kind settles for itself, and saves each part in turn.
 */
public abstract class AbstractComputerBlockEntity extends SyncedBlockEntity
        implements IPeripheralOwnerSupport, IOsHost, IKernelHost, IWatchedConsole, IIdentityHolder {

    /** What this computer is, read from the computers registry by its block, which never changes under it. */
    private final ComputerDef computer;
    /** The parts installed and what they add up to; it is built with the layout, so the constructor sets it. */
    private final ComputerHardware hardware;
    /** Whether it is on, whether it comes up by itself, and whether the next look at it shows the self-test. */
    private final ComputerPower power = new ComputerPower(this::setChanged, this::endSession, this::switched);
    /* What it drew, took from the line and read hot over the last hour, day and week, for its system monitors. */
    private final MachineReadings readings = new MachineReadings();
    /* Ticks since its last reading, one a second. */
    private int sinceReading;
    /*
     * What it draws from the grid through its power supply, and the store the grid fills. The store changes every
     * tick, so it only marks the block for saving: a full setChanged would write the console back to its disk and
     * make the network read the computer's storage again, each tick, for nothing.
     */
    private final ComputerEnergy energy = new ComputerEnergy(this::markDirtyOnly);
    /** When the power supply is next due to wear while the machine runs. */
    private final PsuWearing.Clock psuClock = new PsuWearing.Clock();
    /** How hot it is against what its case, coolers and fans take away; nothing for a machine cooled from outside. */
    private final ComputerHeat heat = new ComputerHeat();
    /** What it measured of itself with its benchmarks, and the one at work on it. */
    private final BenchDesk benchmarks = new BenchDesk(this);
    /** The chunks round it its Network Anchor Card keeps loaded while it runs. */
    private final ChunkAnchor anchor = new ChunkAnchor();
    /**
     * The item in each hardware slot, air where there is none, told to the players who see the machine so they see
     * each part inside it. It is the hardware's own record, worked out again whenever the hardware changes or is read.
     */
    private final ValueField<List<ResourceLocation>> installed =
            fields().value("Installed", ResourceLocation.CODEC.listOf(), List.of()).toClient();
    /*
     * The network the machine last ran on: its supply's wear is worked out once more as it stops, by when it may have
     * left the network, and what that wear comes to is still told to the network it ran on.
     */
    @Nullable
    private NetworkUuid ranOn;
    /** What its system does when it runs short: the page it goes down on, and what its kernel ends for memory. */
    private final MachineKernel kernel = new MachineKernel(power.phases());
    /** Where this computer stands on the data network: its node, its network, and the cable it reads. */
    private final NetworkAttachment attachment = new NetworkAttachment(this);
    /** Which of its node and its disks are its own, and not copies of another's, by the world's book. */
    private final HeldIdentities<AbstractComputerBlockEntity> identities = new HeldIdentities<>(this);
    /** The client's copy of whether its case shows a second row it takes no more. */
    private boolean clientSecondRow;
    /** On the client: the telephone call it is in, up, as the tray's modem lights show it; null for none. */
    @Nullable
    private ClientDialUp clientDialUp;
    /** What is on the far end of its peripheral cables. */
    private final PeripheralEndpoints peripherals = new PeripheralEndpoints();
    /** The system it boots and the session it runs: disks, desktop, windows, installing and formatting. */
    private final OsSession session = new OsSession(this);
    /** The console it keeps, which rides on the system disk rather than on the machine. */
    private final DiskConsole diskConsole = new DiskConsole(this);
    /** The programs it is running and what they reach through it. */
    private final ProgramHost host = new ProgramHost(this);
    /** The virtual machines and zones this machine runs, each with its own programs, services and files. */
    private final GuestSpaces guests = new GuestSpaces();
    /** What an operating system a player wrote has said while it runs here, when the machine runs one. */
    private final SystemRun systemRun = new SystemRun();
    /** The program tick, made once rather than on every tick it is run inside its operator's scope. */
    private final Runnable sigmaTick = this::tickSigma;
    /** The players with this computer's console on screen. */
    private final Viewers viewers = new Viewers(this::hostAddress);
    /** What it sends them: the windows its programs have open, and what those programs print. */
    private final ClientReplication replication = new ClientReplication(this);
    /** What moves the tool in front of its terminal along, and sends what that tool prints. */
    private final TerminalFeed terminalFeed = TerminalFeed.of(this);
    /** The tools its jobs left running, which nobody at a terminal sees. */
    private final JobTools jobTools = new JobTools();
    /** What sends whoever is at its terminal what the program in front of it prints. */
    private final ProgramFeed programFeed = new ProgramFeed(IFedTerminal.of(this));
    /**
     * A reboot asked for at a terminal that waits until its last words have been read, such as an installer's
     * "Rebooting into the new system", with who asked for it and the monitor they were at; null when none waits. Kept
     * for a moment only, so it is not saved.
     */
    @Nullable
    private PendingReboot pendingReboot;
    /** What it sounds like as a machine: its power button, its start-up, its hard drive. */
    private final ComputerSounds sounds = new ComputerSounds(this);
    /** The music of a game played on it, while the game asks for it. */
    private final GameMusic gameMusic = new GameMusic(this);
    /** What its system's sound plays through, and where it comes out. */
    private final ComputerAudioHost audio = new ComputerAudioHost(this);
    /** The voices of its sound hardware and the sounds holding them; before the music, which takes them. */
    private final MachineVoices voices = new MachineVoices(this);
    private final MusicPlayer music = new MusicPlayer(this);
    /** The songs Soundfoundry is fetching over the network. */
    private final MusicDownloads musicDownloads = new MusicDownloads(this);
    /** What the programs running on it play: their tunes, their beeps and their recordings. */
    private final ProgramSounds programSounds = new ProgramSounds(this);
    /** Ticks left before it walks its industrial control cables again, while it has machines to read. */
    private int controlKeepIn;
    /** Whether it owned links on the industrial control cable at its last look, so a change is told to its cables. */
    private boolean wasController;
    /* Whether the telephone directory was told where its modem is since this block came to stand here. */
    private boolean modemListed;
    /* Whether it was switched on with no network to tell, which the one it joins is told of. */
    private boolean onUntold;
    /*
     * Whether a power-on while sneaking asked for its firmware's start-up choices, which its self-test waits at until
     * one is made. Transient: a machine saved there starts again past them.
     */
    private boolean startupChoices;

    /**
     * The name a player gave this computer: the machine's own, and no part's; the players who see it are sent it.
     * The system on the disk carries a copy, kept the same by {@link #setCustomName} and by the console as it is
     * read off a disk.
     */
    private final ValueField<String> computerName;

    /*
     * The recipe drafts the Pattern Studio edits, kept out of the session deliberately: a power cut ends a
     * session and closes its windows, while a draft half laid out is still there afterwards, for whoever
     * sits down next.
     */
    private final PatternWorkbench studio =
            new PatternWorkbench();
    /*
     * The video memory the machine has, and what its lit monitors hold of it, sent to the players who see the machine
     * so its desktop can weigh a graphics window against what is left before opening it.
     */
    private final LongField vramTotalKb = fields().longInteger("VramTotalKb", 0L).toClient();
    private final LongField vramMonitorsKb = fields().longInteger("VramMonitorsKb", 0L).toClient();
    /*
     * The memory the machine's ledger says is in use, sent to the players who see it so every desktop and monitor
     * showing the machine draws its tray meter from the one figure, and not from the windows each view holds itself.
     */
    private final IntField ramUsedMb = fields().integer("RamUsedMb", 0).toClient();
    /*
     * The id of the system the machine boots, sent to the players who see it: the disks it is read from stay on the
     * server, so without it the player's side never knows the system and a help program cannot open its book.
     */
    private final ValueField<String> clientOs = fields().value("ClientOs", Codec.STRING, "").toClient();
    /*
     * What it runs for the devices linked to it (a Lithography Station's exposure), by the process's name and the
     * device's position: the megabytes it holds and the tick it holds them until, unless the device asks again before.
     */
    private final Map<Hosted, long[]> hosted = new HashMap<>();
    /* What its power draws, shown on its assembly screen while that is open: its parts, its supply, the line. */
    private final DerivedInt partsWattsShown = fields().derived("PartsWatts", this::partsWatts).toMenu();
    private final DerivedInt psuWattsShown = fields().derived("PsuWatts", this::psuWatts).toMenu();
    private final DerivedInt lineWattsShown = fields().derived("LineWatts", this::lineWatts).toMenu();
    private final DerivedInt energizedShown = fields().derived("Energized", this::energized).toMenu();
    /* How its heat stands, shown on its assembly screen while that is open. */
    private final DerivedInt tempShown = fields().derived("TempShown", () -> thermal().celsius()).toMenu();
    /* Its Network Anchor Card's quota while the card is refused chunks, which its case's panel shows. */
    private final DerivedInt anchorUsedShown = fields().derived("AnchorUsed", () -> anchor.shortUsed()).toMenu();
    private final DerivedInt anchorLimitShown = fields().derived("AnchorLimit", () -> anchor.shortLimit()).toMenu();
    private final DerivedInt clockShown = fields().derived("ClockShown", () -> thermal().clockPercent()).toMenu();
    private final DerivedInt budgetShown = fields().derived("BudgetShown", () -> thermal().budgetWatts()).toMenu();
    private final DerivedInt ambientShown = fields().derived("AmbientShown", () -> thermal().ambient()).toMenu();
    private final DerivedInt fansShown = fields().derived("FansShown", () -> thermal().fans()).toMenu();
    private final DerivedInt seatsShown = fields().derived("FanSeatsShown", () -> thermal().fanSeats()).toMenu();
    private final DerivedInt bareShown = fields().derived("BareShown", () -> thermal().bareProcessors()).toMenu();
    private final DerivedInt tripShown = fields().derived("TripShown", () -> thermal().lastTrip()).toMenu();
    private final DerivedInt heatFlagsShown = fields().derived("HeatFlagsShown", this::heatFlags).toMenu();
    /** How the UPS it stands against stands, as that UPS last told it, for the battery its system shows. */
    private final UpsFeed upsFeed = new UpsFeed(fields());

    /** How often the system it boots is looked at again for the players who see it: once a second. */
    private static final int OS_CHECK_TICKS = 20;
    /** How often a live system looks for its medium in the drive, in ticks. */
    private static final long LIVE_MEDIUM_TICKS = 20L;
    /** How long a reboot with last words waits, so they are read: two seconds. */
    private static final int REBOOT_WORDS_TICKS = 40;
    /** How often the memory in use is told to the players who see the machine: twice a second. */
    private static final int RAM_PUBLISH_TICKS = 10;
    /* What keeping its memory alone draws from the line while it stands by, whatever the machine is made of. */
    private static final double STAND_BY_WATTS = 5.0;
    /* The bits of its heat's flags as its screen is told them. */
    private static final int HEAT_KNOWN = 1;
    private static final int HEAT_THROTTLED = 2;
    private static final int HEAT_COOLING = 4;

    /*
     * Each part is saved in turn, in the order declared here: the hardware first, because the console rides on the
     * system disk and has to be pushed onto it before the disk stacks are written. Where each part sits follows from
     * the parts the computer's case counts.
     */
    protected AbstractComputerBlockEntity(final BlockEntityType<?> type, final BlockPos pos,
                                          final BlockState state) {
        super(type, pos, state);
        this.computer = ComputerRegistry.require(state.getBlock());
        this.hardware = new ComputerHardware(this, ComputerHardwareLayout.of(computer.parts(), computer.cooling()));
        fields().part("Hardware", IFieldPart.of((tag, registries) -> {
            diskConsole.flush();
            hardware.save(tag, registries, hardwareNbtKey());
        }, (tag, registries) -> {
            hardware.load(tag, registries, hardwareNbtKey());
            hardware.markDirty();
            recordParts();
        })).save();
        fields().part("SecondRow", IFieldPart.of(
                (tag, registries) -> tag.putBoolean("SecondRow", hardware.keepsSecondRow()),
                (tag, registries) -> clientSecondRow = tag.getBoolean("SecondRow"))).toClient();
        fields().part("Power", IFieldPart.of((tag, registries) -> power.save(tag),
                (tag, registries) -> power.load(tag))).save();
        fields().part("Readings", IFieldPart.of((tag, registries) -> MachineReadingsNbt.save(readings, tag),
                (tag, registries) -> MachineReadingsNbt.load(readings, tag))).save();
        fields().part("Energy", energy.store()).save();
        fields().part("EnergyOwed", IFieldPart.of((tag, registries) -> energy.saveDebt(tag),
                (tag, registries) -> energy.loadDebt(tag))).save();
        fields().part("Heat", IFieldPart.of((tag, registries) -> heat.save(tag),
                (tag, registries) -> heat.load(tag))).save();
        fields().part("Session", IFieldPart.of(session::save, session::load)).save();
        fields().part("Benchmarks", IFieldPart.of(benchmarks::save, benchmarks::load)).save();
        fields().part("OutOfMemory", IFieldPart.of((tag, registries) -> kernel.save(tag),
                (tag, registries) -> kernel.load(tag))).save();
        this.computerName = fields().value("ComputerName", Codec.STRING, "").save().toClient();
        fields().part("Attachment", new AttachmentPart()).save().toClient();
        fields().part("Peripherals", IFieldPart.of((tag, registries) -> peripherals.save(tag),
                (tag, registries) -> peripherals.load(tag))).save();
        fields().part("Studio", IFieldPart.of(this::saveStudio, this::loadStudio)).save();
        fields().part("Programs", IFieldPart.of((tag, registries) -> host.save(tag),
                (tag, registries) -> host.load(tag))).save();
        fields().part("Guests", IFieldPart.of((tag, registries) -> guests.save(tag),
                (tag, registries) -> guests.load(tag, this))).save();
        fields().part("PlayerSystem", IFieldPart.of((tag, registries) -> systemRun.save(tag),
                (tag, registries) -> systemRun.load(tag))).save();
        fields().part("JobTools", IFieldPart.of((tag, registries) -> jobTools.save(tag),
                (tag, registries) -> jobTools.load(tag))).save();
        // The console rides on the disk with the system; a machine with none, or of an older world, carries its own.
        fields().part("LegacyConsole", IFieldPart.of((tag, registries) -> diskConsole.saveWithoutDisk(tag),
                (tag, registries) -> diskConsole.loadWithoutDisk(tag))).save();
        fields().part("Sounds", new SoundsPart()).save().toClient();
        fields().part("DialUp", new DialUpPart()).toClient();
    }

    /* The parts installed have changed: the build is worked out again and the power reconsidered. */
    void hardwareChanged() {
        identities.changed();
        if (level != null) {
            psuClock.restart(level.getGameTime());
        }
        // A machine set to start by itself waits, as the button does, while it is still too hot from a trip.
        power.hardwareChanged(buildValid() && heat.mayStart());
        setChanged();
        HardwareMilestones.report(this);
        reportCooling();
        recordParts();
        if (level instanceof ServerLevel server) {
            // A modem put in for the first time is given its number; any modem put in is listed where it now is.
            TelephoneDirectory.seat(server, worldPosition, getHardware());
        }
    }

    /** The id of the item in hardware slot {@code slot}, as the players who see the machine know it, or null. */
    public @Nullable ResourceLocation installedPart(final int slot) {
        final List<ResourceLocation> parts = installed.get();
        if (slot < 0 || slot >= parts.size()) {
            return null;
        }
        final ResourceLocation part = parts.get(slot);
        return part.equals(BuiltInRegistries.ITEM.getKey(Items.AIR)) ? null : part;
    }

    /** The item in every hardware slot as the players who see the machine know them, air where there is none. */
    protected List<ResourceLocation> installedParts() {
        return installed.get();
    }

    /**
     * The parts in the machine have changed or been read from the save, {@code before} what they were: a machine that
     * shows them updates its look.
     */
    protected void partsChanged(final List<ResourceLocation> before) {
    }

    /* The record of the parts written again from the hardware, and whatever shows them told. */
    private void recordParts() {
        /*
         * The record is the server's to tell. A client's copy of the hardware holds only what an open screen's slots
         * carry, so a rig's cards, seated in the world and in none of its slots, would drop out of it there.
         */
        if (level == null || !level.isClientSide()) {
            showOwnParts();
        }
    }

    /**
     * Writes down the parts its hardware holds as the ones seen in it: what a copy of a machine made only to be looked
     * at does on a client, where no server tells it of any.
     */
    public void showOwnParts() {
        final ItemStackHandler slots = getHardware();
        final List<ResourceLocation> parts = new ArrayList<>(slots.getSlots());
        for (int slot = 0; slot < slots.getSlots(); slot++) {
            parts.add(BuiltInRegistries.ITEM.getKey(slots.getStackInSlot(slot).getItem()));
        }
        final List<ResourceLocation> before = installed.get();
        installed.set(List.copyOf(parts));
        partsChanged(before);
    }

    /**
     * How many bays of the case's front a disk can slide into, which the system counts as disk slots after the
     * layout's own: none unless the machine's case has a hot-swap bay to offer.
     */
    protected int frontDiskSlots() {
        return 0;
    }

    /** The disk in front bay {@code bay}, or nothing when it holds none or is no hot-swap bay. */
    protected ItemStack frontDisk(final int bay) {
        return ItemStack.EMPTY;
    }

    /** Puts back the disk in front bay {@code bay} as the system changed it, writing a system or a file onto it. */
    protected void putFrontDisk(final int bay, final ItemStack disk) {
    }

    /**
     * The cards a machine holds outside its board's own slots, behind a switch of their own, as a Mainframe's Card
     * Expansion Modules hold them: none unless the machine has such.
     */
    protected List<ItemStack> moduleCards() {
        return List.of();
    }

    /**
     * The memory a machine works in that its board's own banks do not hold, as a WAN Gateway Computer's Memory
     * Expansion Modules hold it: none unless the machine has such.
     */
    protected List<ItemStack> moduleMemory() {
        return List.of();
    }

    /**
     * The watts a machine's heat is carried away by from outside its case, as a Mainframe's Cooling Modules carry it
     * into the facility's water, which its thermal budget counts on top of its own: none unless it has such.
     */
    protected int moduleCoolingWatts() {
        return 0;
    }

    /** {@code cpu}, the processor {@code stack} is, as this machine runs it: as it was sold, unless it is tuned. */
    protected CpuSpec tuned(final ItemStack stack, final CpuSpec cpu) {
        return cpu;
    }

    /** How far under its surroundings its processors stand with no work, in °C: none, unless something chills them. */
    protected double chill() {
        return 0.0;
    }

    /**
     * A disk went into a bay of the case's front or came out of one: to the machine it is a part put in or taken out,
     * so its build is worked out again, with all that follows from it, as for a part on the assembly screen.
     */
    void frontDisksChanged() {
        hardware.markDirty();
        hardwareChanged();
    }

    /**
     * Its build as its power reaches the parts: the build itself on a machine of one supply, which feeds them all. A
     * machine of more leaves out the parts whose supply gives nothing.
     */
    ComputerBuild fed(final ComputerBuild build) {
        return build;
    }

    /** What the supply in its slot gives {@code build}'s parts at full load, in watts: all they draw, when alone. */
    int supplyLoad(final ComputerBuild build) {
        return build.powerDraw();
    }

    /** What {@code build}'s parts draw at full load as the machine runs them now, in watts. */
    int fullDraw(final ComputerBuild build) {
        return build.powerDraw();
    }

    // Hardware assembly

    /** What this computer is, as its entry in the computers registry says: its case's era, boards, machine, parts. */
    public ComputerDef computer() {
        return computer;
    }

    @Override
    public HostScope machine() {
        return computer.machine();
    }

    /**
     * Whether {@code stack} is a motherboard this computer accepts: of a form factor its case takes, and of the case's
     * own era, so a Legacy and a Standard ATX board are not interchangeable. It gates both slot insertion and the
     * computed build: a board of another era is neither installable nor counted.
     */
    protected boolean isAcceptedBoard(final ItemStack stack) {
        final MotherboardSpec board = HardwareRegistry.board(stack);
        return board != null && computer.takesBoard(board);
    }

    /**
     * Whether an earlier version let the machine take the board in {@code stack}, which its case takes no more: a
     * workstation's EATX of its era, in a Personal Computer's tower ({@link TowerBoards#personalComputerBefore}). A
     * world kept from then goes on running on it.
     */
    boolean tookBoardBefore(final ItemStack stack) {
        final MotherboardSpec board = HardwareRegistry.board(stack);
        return board != null && computer.formFactors().equals(TowerBoards.personalComputer(computer.era()))
                && computer.machine() != HostScope.CRAFTING_COMPUTER
                && PartFitting.boardFits(board, TowerBoards.personalComputerBefore(computer.era()), computer.era());
    }

    /** Its parts came with the item it was placed from. */
    final void placedWithItsParts() {
        hardware.placedWithItsParts();
    }

    /**
     * Whether its window shows the second row of a workstation's board though its case takes none: one kept from an
     * earlier version, and what is still in that row.
     */
    public boolean keepsSecondRow() {
        return level != null && level.isClientSide ? clientSecondRow : hardware.keepsSecondRow();
    }

    /** Whether {@code stack} is a processor this machine's board can seat ({@link PartFitting#cpuFits}). */
    protected boolean isValidCpu(final ItemStack stack) {
        final CpuSpec cpu = HardwareRegistry.cpu(stack);
        return cpu != null && PartFitting.cpuFits(cpu, seatedBoard());
    }

    /** Whether {@code stack} is memory this machine's board takes ({@link PartFitting#ramFits}). */
    protected boolean isValidRam(final ItemStack stack) {
        final RamSpec ram = HardwareRegistry.ram(stack);
        return ram != null && PartFitting.ramFits(ram, seatedBoard());
    }

    protected boolean isValidPcieCard(final ItemStack stack) {
        final IExpansionCardSpec card = HardwareRegistry.card(stack);
        if (card == null || card instanceof WorkshopCardSpec && !takesWorkshopCards()) {
            return false;
        }
        if (card instanceof PhiCoprocessorSpec) {
            // A co-processor adds crafts to a supercomputer's nodes alone, so only a node's server seats one.
            return false;
        }
        return PartFitting.cardFits(card, seatedBoard(), computer.machine());
    }

    /**
     * Whether its board slot holds a board its case does not take, as a world kept from before its case changed may:
     * such a board yields no build, so the machine stays dark until the board is out. It is never trapped.
     */
    public boolean seatsRefusedBoard() {
        final ItemStack stack = getHardware().getStackInSlot(layout().motherboardSlot());
        return HardwareRegistry.board(stack) != null && !isAcceptedBoard(stack) && !hardware.keepsOlderBoard();
    }

    /* The board in the board slot, or the one it is built on, or null when there is none yet. */
    @Nullable
    private MotherboardSpec seatedBoard() {
        final BuiltInParts builtIn = builtInParts();
        return builtIn != null ? builtIn.board()
                : HardwareRegistry.board(getHardware().getStackInSlot(layout().motherboardSlot()));
    }

    /** Whether this computer seats the personal-use cards, which only a Personal Computer has a program for. */
    protected boolean takesWorkshopCards() {
        return computer.machine() == HostScope.PERSONAL_COMPUTER;
    }

    /** Whether its graphics cards sit on risers, where mining ignores the slot's cut: a Mining Computer's do. */
    public boolean cardsOnRisers() {
        return false;
    }

    public boolean isValidForSlot(final int slot, final ItemStack stack) {
        if (slot == layout().motherboardSlot()) {
            return isAcceptedBoard(stack);
        }
        if (slot == layout().psuSlot()) {
            return HardwareRegistry.psu(stack) != null;
        }
        if (offTheBoard(slot)) {
            return false;
        }
        if (layout().isCpu(slot)) {
            return isValidCpu(stack) && !sinkMeetsCooler(layout().cpuIndex(slot), stack);
        }
        if (layout().isRam(slot)) {
            return isValidRam(stack);
        }
        if (layout().isPcie(slot)) {
            return isValidPcieCard(stack) && seatHolds(slot, stack)
                    && !(isSoundCard(stack) && anotherSoundCardSeated(slot));
        }
        if (layout().isDisk(slot)) {
            return acceptsDisk(stack);
        }
        if (layout().isBay(slot)) {
            // Any internal drive or the hot-swap bay, in a bay the case really has.
            return stack.getItem() instanceof BayDriveItem && slot - layout().bayStart() < caseBays();
        }
        if (layout().isCooler(slot)) {
            return coolerRefusal(slot - layout().coolerStart(), stack) == null;
        }
        if (layout().isFan(slot)) {
            return fanRefusal(slot - layout().fanStart(), stack) == null;
        }
        if (layout().isBridge(slot)) {
            return bridgeRefusal(stack) == null;
        }
        return false;
    }

    /**
     * Why {@code stack} stays out of {@code slot}, for the player holding it there: the rule of
     * {@link #isValidForSlot} it breaks, read in the order that method reads them; null when it goes in.
     */
    @Nullable
    public TextKey refusal(final int slot, final ItemStack stack) {
        if (stack.isEmpty() || isValidForSlot(slot, stack)) {
            return null;
        }
        if (slot == layout().motherboardSlot()) {
            return HardwareRegistry.board(stack) != null ? PartRefusals.BOARD : PartRefusals.NOT_THIS_SLOT;
        }
        if (offTheBoard(slot)) {
            return PartRefusals.NOT_ON_THE_BOARD;
        }
        if (layout().isCpu(slot)) {
            if (HardwareRegistry.cpu(stack) == null) {
                return PartRefusals.NOT_THIS_SLOT;
            }
            return isValidCpu(stack) ? PartRefusals.COOLER_IN_ITS_PLACE : PartRefusals.CPU;
        }
        if (layout().isRam(slot)) {
            return HardwareRegistry.ram(stack) != null ? PartRefusals.RAM : PartRefusals.NOT_THIS_SLOT;
        }
        if (layout().isPcie(slot)) {
            return cardRefusal(stack, slot);
        }
        if (layout().isDisk(slot)) {
            return HardwareRegistry.disk(stack) != null ? PartRefusals.DISK_TOO_NEW : PartRefusals.NOT_THIS_SLOT;
        }
        if (layout().isBay(slot)) {
            return stack.getItem() instanceof BayDriveItem ? PartRefusals.NO_BAY : PartRefusals.NOT_THIS_SLOT;
        }
        if (layout().isCooler(slot)) {
            return coolerRefusal(slot - layout().coolerStart(), stack);
        }
        if (layout().isFan(slot)) {
            return fanRefusal(slot - layout().fanStart(), stack);
        }
        if (layout().isBridge(slot)) {
            return bridgeRefusal(stack);
        }
        return PartRefusals.NOT_THIS_SLOT;
    }

    /** What is said of {@code stack} kept out of a seat for {@code why}: its name, the rule, and what goes there. */
    public List<Component> refusalLines(final TextKey why, final ItemStack stack) {
        return PartRefusals.seatLines(why, stack, false, seatedBoard(), computer);
    }

    /*
     * What the advancements are told of how the machine is cooled: a cooler made with thermal paste, one of the Legacy
     * or later, over a processor; and every fan seat of the case holding an Advanced case fan.
     */
    private void reportCooling() {
        if (level == null || level.isClientSide()) {
            return;
        }
        for (int i = 0; i < Math.min(layout().coolerCount(), layout().cpuCount()); i++) {
            final CoolerSpec cooler = hardware.cooler(i);
            if (cooler != null && !cooler.era().isAtMost(HardwareEra.VINTAGE)
                    && !getHardware().getStackInSlot(layout().cpuSlot(i)).isEmpty()) {
                JscEvents.awardOperator(this, JscEvents.PASTE_FITTED);
                break;
            }
        }
        boolean advanced = layout().fanCount() > 0;
        for (int seat = 0; seat < layout().fanCount() && advanced; seat++) {
            final CaseFanSpec fan = HardwareRegistry.caseFan(getHardware().getStackInSlot(layout().fanStart() + seat));
            advanced = fan != null && fan.era() == HardwareEra.ADVANCED;
        }
        if (advanced) {
            JscEvents.awardOperator(this, JscEvents.ADVANCED_FANS);
        }
    }

    /*
     * Whether {@code stack} is a processor carrying its own heat sink, for processor {@code index}'s place, while a
     * cooler sits on that processor's seat, where the sink would go.
     */
    private boolean sinkMeetsCooler(final int index, final ItemStack stack) {
        final CpuSpec cpu = HardwareRegistry.cpu(stack);
        return cpu != null && cpu.design().heatSinkWatts() > 0 && index >= 0 && index < layout().coolerCount()
                && !getHardware().getStackInSlot(layout().coolerStart() + index).isEmpty();
    }

    /*
     * Why {@code stack} stays off processor {@code index}'s cooler seat, or null when it goes on: a cooler of the
     * case's era or an older one, and a water cooler only where its radiator finds a pair of free fan seats, with the
     * water coolers before it taking theirs first.
     */
    @Nullable
    private TextKey coolerRefusal(final int index, final ItemStack stack) {
        final CoolerSpec cooler = HardwareRegistry.cooler(stack);
        if (cooler == null) {
            return PartRefusals.NOT_THIS_SLOT;
        }
        if (!PartFitting.coolerFits(cooler, computer.era())) {
            return PartRefusals.COOLER_TOO_NEW;
        }
        final CpuSpec under = index < layout().cpuCount()
                ? HardwareRegistry.cpu(getHardware().getStackInSlot(layout().cpuSlot(index))) : null;
        if (under != null && under.design().heatSinkWatts() > 0) {
            return PartRefusals.OWN_HEAT_SINK;
        }
        if (cooler.radiatorFans() == 0) {
            return null;
        }
        final CaseCooling cooling = computer.cooling();
        final List<CoolerSpec> coolers = new ArrayList<>(layout().coolerCount());
        int water = 0;
        for (int i = 0; i < layout().coolerCount(); i++) {
            final CoolerSpec seated = i == index ? cooler : hardware.cooler(i);
            coolers.add(seated);
            water += seated != null && seated.radiatorFans() > 0 ? 1 : 0;
        }
        if (water > cooling.radiatorPairs().size()) {
            return PartRefusals.NO_RADIATOR_ROOM;
        }
        for (final int seat : cooling.radiatorSeats(coolers)) {
            if (seat < layout().fanCount() && !getHardware().getStackInSlot(layout().fanStart() + seat).isEmpty()) {
                return PartRefusals.NO_RADIATOR_ROOM;
            }
        }
        return null;
    }

    /* Why {@code stack} stays out of fan seat {@code seat}, or null when it goes in. */
    @Nullable
    private TextKey fanRefusal(final int seat, final ItemStack stack) {
        final CaseFanSpec fan = HardwareRegistry.caseFan(stack);
        if (fan == null) {
            return PartRefusals.NOT_THIS_SLOT;
        }
        if (seat >= computer.cooling().fans()) {
            return PartRefusals.NO_FAN_SEAT;
        }
        if (!PartFitting.caseFanFits(fan, computer.era())) {
            return PartRefusals.FAN_TOO_NEW;
        }
        return hardware.radiatorSeats(computer.cooling()).contains(seat) ? PartRefusals.UNDER_RADIATOR : null;
    }

    /**
     * Whether a disk fits this computer, in one of its disk slots or in a hot-swap bay on its front: a disk of the
     * computer's era or of an older one ({@link PartFitting#diskFits}). A disk put in before this rule stays where it
     * is.
     */
    public boolean acceptsDisk(final ItemStack stack) {
        final DiskSpec disk = HardwareRegistry.disk(stack);
        return disk != null && PartFitting.diskFits(disk, displayEra());
    }

    public ItemStackHandler getHardware() {
        return hardware.handler();
    }

    @Override
    public List<ItemStack> hardwareStacks() {
        final ItemStackHandler slots = hardware.handler();
        final List<ItemStack> out = new ArrayList<>(slots.getSlots());
        for (int i = 0; i < slots.getSlots(); i++) {
            if (!slots.getStackInSlot(i).isEmpty()) {
                out.add(slots.getStackInSlot(i));
            }
        }
        return out;
    }

    static boolean isSoundCard(final ItemStack stack) {
        return HardwareRegistry.card(stack) instanceof SoundCardSpec;
    }

    /* A machine plays its sound through one card: a second one would take a slot and power and play nothing. */
    private boolean anotherSoundCardSeated(final int slot) {
        final ItemStackHandler slots = getHardware();
        for (int i = 0; i < slots.getSlots(); i++) {
            if (i != slot && layout().isPcie(i) && isSoundCard(slots.getStackInSlot(i))) {
                return true;
            }
        }
        return false;
    }

    /*
     * Which rule keeps a card out of an expansion slot, read in the order isValidPcieCard and the sound rule read; a
     * slot past every one of its own for a card that would sit behind another's switch.
     */
    final TextKey cardRefusal(final ItemStack stack, final int slot) {
        final IExpansionCardSpec card = HardwareRegistry.card(stack);
        if (card == null) {
            return PartRefusals.NOT_THIS_SLOT;
        }
        if (card instanceof WorkshopCardSpec && !takesWorkshopCards()) {
            return PartRefusals.WORKSHOP_CARD;
        }
        if (card instanceof PhiCoprocessorSpec) {
            return PartRefusals.PHI;
        }
        if (!card.kind().fitsIn(computer.machine())) {
            // A card made for another machine says which one, as its kind declares.
            return Objects.requireNonNull(card.kind().refusal());
        }
        if (PartFitting.soundCardOfAnotherAge(card, seatedBoard())) {
            return PartRefusals.SOUND_ERA;
        }
        if (isValidPcieCard(stack) && isSoundCard(stack) && anotherSoundCardSeated(slot)) {
            return PartRefusals.ONE_SOUND_CARD;
        }
        final ExpansionSlotGroup seat = seatGroup(slot);
        if (seat != null && card.fits(seat.bus()) && !seat.takes(card)) {
            return PartRefusals.tooWide(card.width());
        }
        return PartRefusals.CARD_BUS;
    }

    /*
     * Whether {@code slot} is a processor's, a memory module's, a card's or a disk's seat past the ones the board in
     * the machine wires, as its assembly window shows it closed: a part put there by a machine or a pipe would sit
     * unseen and unread. With no board yet every seat is open, to stage parts in.
     */
    private boolean offTheBoard(final int slot) {
        if (seatedBoard() == null) {
            return false;
        }
        if (layout().isCpu(slot)) {
            return layout().cpuIndex(slot) >= boardCpuSlots();
        }
        if (layout().isRam(slot)) {
            return layout().ramIndex(slot) >= boardRamSlots();
        }
        if (layout().isPcie(slot)) {
            return slot - layout().pcieStart() >= boardPcieSlots();
        }
        return layout().isDisk(slot) && slot - layout().diskStart() >= boardDiskSlots();
    }

    /*
     * Whether the board's slot at expansion slot {@code slot} holds {@code stack}'s card: of its bus, and as long as
     * the card or on a riser. A board's own check says only that some slot of it would.
     */
    private boolean seatHolds(final int slot, final ItemStack stack) {
        final IExpansionCardSpec card = HardwareRegistry.card(stack);
        final ExpansionSlotGroup seat = seatGroup(slot);
        return card == null || seat == null || seat.takes(card);
    }

    /*
     * Why a bridge held over the bridge seat stays out, or null when it goes in: across cards that link by its link
     * (computers/docs/design/hardware.md), each in a slot wired with eight lanes or more.
     */
    @Nullable
    private TextKey bridgeRefusal(final ItemStack stack) {
        final GpuBridgeSpec bridge = GpuBridgeItem.of(stack);
        if (bridge == null) {
            return PartRefusals.NOT_THIS_SLOT;
        }
        /*
         * Read from the board and the cards seated on it, not from a whole build: the bridge goes on while the machine
         * is being put together, before it has the supply that makes it a computer.
         */
        final MotherboardSpec board = seatedBoard();
        if (board == null) {
            return PartRefusals.BRIDGE_NO_PAIR;
        }
        final List<IExpansionCardSpec> cards = new ArrayList<>();
        final List<Integer> seats = new ArrayList<>();
        for (int seat = 0; seat < Math.min(layout().pcieCount(), board.pcieSlots()); seat++) {
            final IExpansionCardSpec card = HardwareRegistry.card(getHardware().getStackInSlot(
                    layout().pcieStart() + seat));
            if (card != null) {
                cards.add(card);
                seats.add(seat);
            }
        }
        return switch (LinkedGraphics.check(cards, ComputerBuild.lanes(board, seats), bridge).why()) {
            case LINKED -> null;
            case NO_PAIR -> PartRefusals.BRIDGE_NO_PAIR;
            case MISMATCH -> bridge.link().sameChip() ? PartRefusals.BRIDGE_ONE_CHIP : PartRefusals.BRIDGE_ONE_FAMILY;
            case LANES -> PartRefusals.BRIDGE_LANES;
            case OTHER_LINK -> PartRefusals.BRIDGE_OTHER_LINK;
            case BRIDGELESS -> PartRefusals.BRIDGE_NOT_WANTED;
        };
    }

    /* The seated board's slot at expansion slot {@code slot}, or null with no board or past its slots. */
    @Nullable
    private ExpansionSlotGroup seatGroup(final int slot) {
        final MotherboardSpec board = seatedBoard();
        return board == null ? null : board.slotAt(slot - layout().pcieStart());
    }

    /** Which hardware slot takes which part: the board's, the processors', the memory's, the disks', and on. */
    public ComputerHardwareLayout hardwareLayout() {
        return layout();
    }

    /** Where this computer's slots are: which one takes the board, which ones take disks, and how many. */
    ComputerHardwareLayout layout() {
        return hardware.layout();
    }

    /**
     * The parts it is built with that no seat holds, as a notebook's soldered ones; null for a machine whose every
     * part is an item in a seat, as every desk machine is.
     */
    @Nullable
    BuiltInParts builtInParts() {
        return null;
    }

    /**
     * Before the machine draws its tick of {@code watts} from {@code line}: a machine with a battery of its own makes
     * up from it what the line lacks, as a notebook does; none has one, for most.
     */
    void feedFromBattery(final IUpsLine line, final double watts) {
    }

    /** After it drew its tick of {@code watts}: a machine with a battery of its own charges it from what was left. */
    void chargeBattery(final IUpsLine line, final double watts) {
    }

    /* Charges its battery from its line while the machine draws nothing, as a notebook asleep on its dock does. */
    void chargeAsleep() {
        sizeLine();
        chargeBattery(energy, 0.0);
    }

    protected void markBuildDirty() {
        hardware.markDirty();
    }

    @Override
    @Nullable
    public ComputerBuild currentBuild() {
        return hardware.current();
    }

    public boolean buildValid() {
        return hardware.valid();
    }

    /* Switched on with parts that make a computer and a board whose firmware brings it up. */
    public boolean isRunning() {
        return poweredUp() && !firmwareMissing();
    }

    @Override
    public long upTicks(final long now) {
        return isRunning() ? power.upFor(now) : 0L;
    }

    /**
     * Whether it is switched on with parts that make a computer: its fans turn and its power lamp is lit, though a
     * board with no firmware brings nothing more up (computers/docs/design/survival.md).
     */
    public boolean poweredUp() {
        return buildValid() && power.on();
    }

    /** Whether the board in it came out of the chain blank, so switched on it turns its fans and nothing more. */
    @Override
    public boolean firmwareMissing() {
        return hardware.firmwareMissing();
    }
    public boolean isManualOn() {
        return power.on();
    }

    public boolean isAutoStart() {
        return power.autoStart();
    }

    public void togglePower() {
        final boolean wasOn = isRunning();
        if (level instanceof ServerLevel server) {
            sounds.pressed(server);
        }
        // A computer with no energy to run on, or still too hot from a trip, does not start: nothing comes up.
        if (!power.on() && buildValid() && (!energized() || !heat.mayStart())) {
            return;
        }
        power.toggle();
        if (wasOn && !isRunning()) {
            showShutdown(false);
        }
        testedInvalidBuild();
    }

    @Override
    public void setPowered(final boolean on) {
        if (on && !power.on() && buildValid() && (!energized() || !heat.mayStart())) {
            return;
        }
        final boolean wasOn = isRunning();
        final boolean wasSwitchedOn = power.on();
        power.setPowered(on);
        if (wasOn && !on) {
            showShutdown(false);
        }
        // The Rescue Stick's system lived in the machine's memory, which switching it off empties.
        if (!on && console() != null && console().rescue()) {
            console().endRescue();
        }
        if (!wasSwitchedOn) {
            testedInvalidBuild();
        }
    }

    /**
     * Whether a moving contraption must leave the machine where it is now (computers/docs/design/implementation.md,
     * "Create"): it is doing what it cannot lose, a copy under way or a system being installed, which its own screens
     * show while it goes on.
     */
    public boolean heldInPlace(final ServerLevel level) {
        return FileCopyJobs.runningOn(level, hostAddress()) > 0 || installing() != null;
    }

    /** The machine used its disk: a turning hard drive is heard seeking for a moment. */
    @Override
    public void diskWorked(final ServerLevel level) {
        sounds.diskWorked(level);
    }

    /** Whether the machine worked its disk a moment ago, on the server. */
    boolean diskBusy() {
        return level != null && sounds.diskBusy(level.getGameTime());
    }

    /**
     * What else the machine keeps sounding while it does it, over its disk, heard from its block: nothing for most
     * machines. Read on the client, from what the server sent it.
     */
    public List<LoopRequest> machineLoops() {
        return List.of();
    }

    /**
     * A game played on the machine asks for its music, or for it to stop. It plays from the sound card or, with none,
     * from the speaker in the case, and stops by itself unless the game asks again within a few seconds.
     */
    public void gameMusic(final ServerLevel level, final boolean on) {
        gameMusic(level, on, 0L);
    }

    /**
     * The same, for a game played for {@code playedMs} so far: its tune is where the game is, so music that comes back
     * after it stopped goes on from there.
     */
    public void gameMusic(final ServerLevel level, final boolean on, final long playedMs) {
        gameMusic.ask(level, on, playedMs);
    }

    /** Whether a game's music plays on the machine now, on whichever side reads it. */
    public boolean playsGameMusic() {
        return !gameMusic.loops().isEmpty();
    }

    /** Where the game's music plays from: the game tick at which its tune stood at its beginning. */
    public long gameMusicBegan() {
        return gameMusic.began();
    }

    /* The game's music the client keeps running, read from what the server sent. */
    List<LoopRequest> gameMusicLoops() {
        return gameMusic.loops();
    }

    /**
     * Starts the machine over: the system says goodbye first, and the self-test begins when it has finished.
     *
     * <p>A restart is not a power cut. The system that is running closes its programs and shows what it shows
     * while it does, exactly as it does on the way to being switched off, and only then does the machine test
     * itself again. A machine with nothing running, or with a system of an age that had no such screen, starts
     * over at once, which is also what those machines did.
     */
    @Override
    public void restart() {
        if (!(level instanceof ServerLevel server) || !isRunning()) {
            setNeedsPost(true);
            return;
        }
        // A system that went down waits on its page: restarting is what lets the page go and starts the self-test.
        if (kernel.letGo(server.getGameTime())) {
            return;
        }
        final int ticks = showShutdown(true);
        if (ticks <= 0) {
            setNeedsPost(true);
            return;
        }
        power.beginDown(server.getGameTime(), ticks);
    }

    /**
     * Shuts the machine down from inside its system: the system says goodbye in front of whoever is watching, and
     * the power goes when it has finished. A machine with nothing running, or with a system of an age that had no
     * such screen, goes dark at once.
     */
    @Override
    public void shutDown() {
        if (!(level instanceof ServerLevel server) || !isRunning()) {
            setPowered(false);
            return;
        }
        final int ticks = showShutdown(false);
        if (ticks <= 0) {
            power.setPowered(false);
            return;
        }
        power.beginDown(server.getGameTime(), ticks, true);
    }

    @Override
    public boolean poweringOff() {
        return power.poweringOff();
    }

    @Override
    public void finishShutdown() {
        power.setPowered(false);
    }

    /**
     * Puts the system's own goodbye in front of whoever is watching, and answers how long it runs for.
     *
     * <p>Only the two ways a machine really stops: switched off, or started over. A machine that went dark
     * because its parts no longer make a computer lost its power rather than being shut down, and nothing says
     * goodbye when the plug comes out. The systems of the earliest ages have nothing to show either, so their
     * monitors simply go dark where they stand, which is what a length of zero means here.
     *
     * @param restarting the machine is coming straight back up, which every system words differently
     */
    private int showShutdown(final boolean restarting) {
        if (!(level instanceof ServerLevel server)) {
            return 0;
        }
        MachineJournals.goodbye(this, restarting);
        final BootSequence sequence = BootLines.shutdownFor(this, restarting);
        if (sequence.isEmpty()) {
            return 0;
        }
        final int ticks = BootTiming.shutdownTicks(
                BootRunner.bootLength(this));
        // A system that says goodbye on its screen says it out loud too.
        systemSound(server, SystemSound.SHUTDOWN);
        ScreenSessions.eachAtMachine(server, hostAddress(), (player, monitor) -> {
            PacketDistributor.sendToPlayer(player,
                    new OpenSystemBootPayload(
                            hostAddress(), monitor, ticks, ticks, sequence, !restarting,
                            installedOs() == null ? BootSplash.PLAIN : installedOs().bootSplash(),
                            /* A machine on its way down shows no desktop coming up, so it names none. */
                            new BootIdentity("", installedOs() == null ? "" : installedOs().displayName(),
                                    Installers.hostName(this), "",
                                    installedOs() == null ? "" : installedOs().ownSplash())));
            // The words and the screen that shows them, as everywhere else: one without the other shows nothing.
            MonitorBlock.openSession(player, server, monitor, hostAddress(), this,
                    MonitorSessionMenu.Phase.SYSTEM_BOOT);
        });
        return ticks;
    }

    public void toggleAutoStart() {
        power.toggleAutoStart(buildValid() && heat.mayStart());
    }

    /* Switched on with parts that do not make a computer: the board tests itself all the same and beeps its failure. */
    private void testedInvalidBuild() {
        if (power.on() && !buildValid() && level instanceof ServerLevel server) {
            sounds.postFailed(server);
        }
    }

    /*
     * Its switch went on or off: the network it is on writes that down in its event log. One coming on is on no network
     * yet, so its word waits for the network it joins.
     */
    private void switched(final boolean on) {
        this.onUntold = on && networkUuid() == null;
        if (!this.onUntold) {
            tellSwitched(on);
        }
        ComputerEvents.switched(this, on);
    }

    /** The machine came onto its network: a switching on that no network had heard of is written into its log now. */
    void joinedNetwork() {
        if (this.onUntold) {
            this.onUntold = false;
            tellSwitched(true);
        }
    }

    private void tellSwitched(final boolean on) {
        final NodeUuid node = nodeUuid();
        if (level instanceof ServerLevel server && node != null) {
            NetworkEvents.switched(server, networkUuid(), node,
                    NetworkEvents.machineName(customName(), machine(), node), on);
        }
    }

    private void endSession() {
        MachineJournals.ended(console(), level);
        session.drop();
        kernel.runEnded();
        // A restart asked for in the run that ends is not owed by the next one, nor is what its jobs were at.
        pendingReboot = null;
        jobTools.clear();
        // A run that ends takes what it was running with it: a restart closes every program, as on any machine.
        if (!programs().isEmpty()) {
            programs().stopAll();
        }
        /*
         * The terminal's lines belong to the run of the machine that printed them, and this is where a run
         * ends: a restart, a power cut, a cold start. Counting the run up is what lets a terminal opened
         * afterwards start clean instead of coming up showing somebody else's installation.
         */
        if (console() != null) {
            console().newSession();
        }
    }

    /** Whether the machine owes a power-on self-test or is in the middle of one. */
    @Override
    public boolean needsPost() {
        return power.needsPost();
    }

    /** Whether the machine is standing at the end of a self-test that found nothing to boot. */
    @Override
    public boolean haltedAtPost() {
        return power.halted();
    }

    @Override
    public void resumeFromHalt() {
        power.resume();
    }

    @Override
    public boolean atFirmware() {
        return power.phases().atFirmware();
    }

    @Override
    public void standAtFirmware() {
        power.phases().standAtFirmware();
        setChanged();
    }

    @Override
    public void bootPastFirmware() {
        power.phases().bootPastFirmware();
    }

    @Override
    public SharedGlass glass(final MonitorSessionMenu.Phase screen) {
        return power.phases().glass(screen);
    }

    @Override
    public FirmwareSettings firmwareSettings() {
        return session.firmwareSettings();
    }

    @Override
    public void setFirmwareSettings(final FirmwareSettings settings) {
        session.setFirmwareSettings(settings);
    }

    /**
     * Its power button was pressed: switched on while sneaking, a machine whose firmware has start-up choices opens
     * them (computers/docs/design/quince.md); any other press asks for none.
     */
    public void askStartupChoices(final boolean sneakingOn) {
        startupChoices = sneakingOn && quinceStart().hasChoices();
    }

    @Override
    public boolean atStartupChoices() {
        return startupChoices && isRunning() && needsPost();
    }

    @Override
    public void leaveStartupChoices() {
        startupChoices = false;
    }

    @Override
    @Nullable
    public Text hardwareFault() {
        final ComputerBuild build = currentBuild();
        if (!power.on() || buildValid() || build == null) {
            return null;
        }
        final List<Text> problems = build.validate().problems();
        return problems.isEmpty() ? null : problems.getFirst();
    }

    /** The ticks the self-test still has to run, for a monitor opened while it is under way. */
    @Override
    public int postRemaining() {
        return level == null ? 0 : power.postRemaining(level.getGameTime());
    }

    @Override
    public boolean keepsInstalls() {
        return true;
    }

    @Override
    public void markChanged() {
        setChanged();
    }

    @Override
    public void markUnsaved() {
        // The save part flushes the console itself, so the chunk only has to be told it has something to write.
        if (level != null) {
            level.blockEntityChanged(getBlockPos());
        }
    }

    /** The system being copied onto a disk right now, or nothing. */
    @Override
    @Nullable
    public OsInstallJob installing() {
        return session.installing();
    }

    /** Starts, replaces or ends the copy this machine is doing. */
    public void setInstalling(@Nullable final OsInstallJob job) {
        session.setInstalling(job);
    }

    @Override
    public SystemWelcome systemWelcome() {
        return session.welcome();
    }

    @Override
    public void setSystemWelcome(final SystemWelcome welcome) {
        session.setWelcome(welcome);
    }

    /** The installer this machine is in: the page it is on and what has been answered so far. */
    @Nullable
    public InstallerFlow installer() {
        return session.installer();
    }

    /** Puts the machine in an installer, or takes it out of one. */
    public void setInstaller(@Nullable final InstallerFlow flow) {
        session.setInstaller(flow);
        power.phases().wipeGlass(MonitorSessionMenu.Phase.INSTALLER);
    }

    /** Whether that system could go on that disk, asked before a copy starts rather than after it ends. */
    public boolean canTakeOs(final ResourceLocation osId, final int preferredSlot) {
        return session.canTakeOs(osId, preferredSlot);
    }

    /** Boots that system on that disk for this boot only, leaving what the disk boots by default alone. */
    public void setBootOnce(final int slot, @Nullable final ResourceLocation osId) {
        session.setBootOnce(slot, osId);
    }

    /** Boots that system on that partition of that disk for this boot only; 0 for whatever the disk has open. */
    public void setBootOnce(final int slot, final int partition, @Nullable final ResourceLocation osId) {
        session.setBootOnce(slot, partition, osId);
    }

    /**
     * Carries this machine up: the self-test, the wait at a boot manager, and the system coming up.
     *
     * <p>The machine keeps these times rather than the screen doing it. Closing the monitor halfway through no
     * longer stops a machine coming up, opening it again shows how far it has got, and a machine nobody is
     * looking at boots all the same, which is what a machine does.
     */
    protected void tickBootPhases(final ServerLevel level) {
        BootRunner.tick(this, power.phases(), level, getBlockPos());
        kernel.tick(this, level);
        // A live system's medium is looked for once a second: pulled out, the system loses its root.
        if (level.getGameTime() % LIVE_MEDIUM_TICKS == 0L) {
            session.checkLiveMedium(level);
        }
    }

    /**
     * What the machine's system holds is weighed against what it has, once a second and again at once when a desktop
     * hands the machine its windows, for a kernel that lets every window open and makes the room after.
     */
    @Override
    public void weighMemory() {
        if (level instanceof ServerLevel server) {
            kernel.weigh(this, server);
        }
    }

    /** Whether the machine is stopped at its boot menu. */
    @Override
    public boolean atBootMenu() {
        return power.atMenu();
    }

    /** The ticks left before the menu boots its first entry by itself, or zero once a key has stopped it. */
    @Override
    public int menuRemaining() {
        return level == null ? 0 : power.menuRemaining(level.getGameTime());
    }

    /** A key was pressed at the menu: the machine waits there for a choice. */
    @Override
    public void holdBootMenu() {
        power.holdMenu();
    }

    /** F12 opened the one-time boot menu over the self-test: it waits at its end for the choice. */
    public void holdPost() {
        power.phases().holdPost();
    }

    /** Whether its self-test waits at its end for a choice from the one-time boot menu. */
    public boolean postHeld() {
        return power.phases().postHeld();
    }

    /** The one-time boot menu was put away: the self-test ends as it would have. */
    public void releasePost() {
        power.phases().releasePost();
    }

    /** Leaves the menu and brings the chosen system up, or stands at the menu the choice hands over to. */
    @Override
    public void leaveBootMenu() {
        if (level instanceof ServerLevel server) {
            BootRunner.chosen(this, power.phases(), server);
            return;
        }
        power.endMenu();
        power.beginBoot();
    }

    @Override
    public void restartFromBootMenu() {
        power.endMenu();
        setNeedsPost(true);
    }

    /** Whether the system is coming up on this machine right now. */
    @Override
    public boolean booting() {
        return power.booting();
    }

    /** The ticks the system still needs, for a monitor opened while it comes up. */
    @Override
    public int bootRemaining() {
        return level == null ? 0 : power.bootRemaining(level.getGameTime());
    }

    /** How long the coming-up under way takes in all, for the bar on the screen watching it. */
    @Override
    public int bootTotal() {
        return power.bootTotal();
    }

    @Override
    public DiskCheck diskCheck() {
        return power.phases().diskCheck();
    }

    /** Whether the machine is closing its system down on its way to starting over. */
    @Override
    public boolean goingDown() {
        return power.goingDown();
    }

    /** How long that closing-down takes in all, and how much of it a monitor opened now would join. */
    @Override
    public int downTotal() {
        return power.downTotal();
    }

    @Override
    public int downRemaining() {
        return level == null ? 0 : power.downRemaining(level.getGameTime());
    }

    /** The machine closes its programs for that long, as a crash does, and then starts over. */
    @Override
    public void goDown(final long now, final int ticks) {
        power.beginDown(now, ticks);
    }

    @Override
    public boolean crash(final CrashCause cause, final CrashPages.Moment moment) {
        return level instanceof ServerLevel server && kernel.crash(this, server, cause, moment);
    }

    @Override
    public boolean panic(final CrashPage page) {
        return level instanceof ServerLevel server && kernel.panic(this, server, page);
    }

    @Override
    public boolean memoryShort(final String program, final int needMb) {
        return level instanceof ServerLevel server && kernel.memoryShort(this, server, program, needMb);
    }

    @Override
    public boolean killsForMemory() {
        return kernel.killsForMemory(this);
    }

    @Override
    public List<String> memoryLog() {
        return kernel.memoryLog();
    }

    @Override
    public boolean serviceEnded(final ResourceLocation service) {
        return kernel.serviceEnded(service);
    }

    @Override
    public void endService(final ResourceLocation service) {
        kernel.endService(service);
        setChanged();
    }

    @Override
    public void startService(final ResourceLocation service) {
        kernel.startService(service);
        setChanged();
    }

    /**
     * Runs {@code process} for the device linked to it at {@code device}, holding {@code mb} megabytes, until the
     * tick {@code until} unless the device asks again before.
     */
    public void host(final String process, final long device, final int mb, final long until) {
        hosted.put(new Hosted(process, device), new long[] {mb, until});
    }

    /** The megabytes it holds for {@code process} for the device at {@code device} at the tick {@code now}, or 0. */
    public int hostedMb(final String process, final long device, final long now) {
        final long[] held = hosted.get(new Hosted(process, device));
        return held == null || held[1] < now ? 0 : (int) held[0];
    }

    @Override
    public List<RamLedger.Entry> hostedWork(final long now) {
        hosted.values().removeIf(held -> held[1] < now);
        final List<RamLedger.Entry> out = new ArrayList<>();
        hosted.forEach((key, held) -> out.add(new RamLedger.Entry(key.process(), (int) held[0],
                RamLedger.Kind.PROCESS)));
        return out;
    }

    @Override
    public int lockCopiesMb() {
        return level instanceof ServerLevel serverLevel
                ? MemoryCopies.mbOn(serverLevel, networkUuid(), nodeUuid()) : 0;
    }

    @Override
    public void systemCameUp() {
        kernel.cameUp(this);
        // The self-test on the way up warned of the trip that last shut it down; once up, that is said.
        heat.warned();
    }

    /**
     * The kernel ended things for their memory: the lines it logged go to the consoles watching, a program ended in
     * front of a terminal gives the prompt back with the shell's word for it, and the desktops showing the machine
     * close the windows that went.
     */
    @Override
    public void memoryFreed(final ServerLevel level, final List<String> lines, final List<String> windows,
                            final Set<Integer> frontKilled) {
        replication.kernelSays(level, lines);
        programFeed.frontKilled(level, frontKilled);
        ClientReplication.windowsEnded(consoleViewers(level), hostAddress(), windows);
    }

    @Override
    public void memoryAsked(final ServerLevel level, final List<MemoryAskPayload.Asked> programs) {
        ClientReplication.memoryAsked(consoleViewers(level), hostAddress(), programs);
    }

    @Override
    public boolean askingForMemory() {
        return kernel.asking();
    }

    @Override
    public void forceQuit(final List<String> tokens) {
        if (level instanceof ServerLevel server) {
            kernel.forceQuit(this, server, tokens);
        }
    }

    /**
     * A part came out of this machine while it ran: a stick of its memory, a card or the disk its system runs from
     * leaves the system nothing to stand on, and it goes down on its red page. The rest (the processor, the board,
     * the supply) take the machine with them at once, with no page, as a power cut does; a disk the system does not
     * run from is only a disk gone, and a hot-swap bay is made to be emptied.
     */
    void partTaken(final int slot, final ItemStack part) {
        final ComputerHardwareLayout layout = layout();
        final OsDef up = kernel.upSystem();
        final boolean systemDisk = layout.isDisk(slot) && up != null && OsDisks.systemsOn(part).has(up.id());
        // An Itanic machine's machine-check architecture maps a lost memory module out and runs on with the rest.
        if (layout.isRam(slot) && itanic() && memoryLeftWithout(slot)) {
            return;
        }
        if (layout.isRam(slot) || layout.isPcie(slot) || systemDisk) {
            crash(CrashCause.HARDWARE, CrashPages.Moment.hardware(part.getHoverName().getString()));
        }
    }

    /* Whether the machine's processors are Itanic, whose machines carry on past a memory error (RAS). */
    private boolean itanic() {
        final ComputerBuild build = currentBuild();
        if (build == null) {
            return false;
        }
        for (final CpuSpec cpu : build.cpus()) {
            if (cpu.isa() == Isas.IA_64) {
                return true;
            }
        }
        return false;
    }

    /* Whether some memory module stays in the machine besides the one in {@code slot}. */
    private boolean memoryLeftWithout(final int slot) {
        final ComputerHardwareLayout layout = layout();
        // By slot, not by the list of what is installed, which leaves the empty slots out and so counts them wrong.
        final ItemStackHandler slots = getHardware();
        for (int i = 0; i < slots.getSlots(); i++) {
            if (i != slot && layout.isRam(i) && HardwareRegistry.ram(slots.getStackInSlot(i)) != null) {
                return true;
            }
        }
        return false;
    }

    @Override
    @Nullable
    public CrashPage crashPage() {
        return level == null ? null : kernel.page(level.getGameTime());
    }

    @Override
    public int crashRemaining() {
        return level == null ? 0 : kernel.remaining(level.getGameTime());
    }

    @Override
    public boolean crashHeld() {
        return level != null && kernel.held(level.getGameTime());
    }

    @Override
    public boolean crashEndsDark() {
        return kernel.endsDark();
    }

    @Override
    public void crashKey() {
        if (level instanceof ServerLevel server) {
            kernel.key(this, server);
        }
    }

    /** What this machine's system shows while it comes up. */
    @Override
    public BootSequence bootSequence() {
        return BootLines.forMachine(this, level instanceof ServerLevel server ? server : null);
    }

    /** Whether a drive this machine reaches holds something it could boot instead of one of its own disks. */
    @Override
    public boolean hasBootableMedium() {
        return level != null && MachineMedia.of(this, level).installing(MediaKind.OS_INSTALL) != null;
    }

    public void setNeedsPost(final boolean value) {
        power.setNeedsPost(value);
    }

    @Override
    public int pendingInstallSlot() {
        return session.pendingInstallSlot();
    }

    @Override
    public void setPendingInstallSlot(final int slot) {
        session.setPendingInstallSlot(slot);
    }

    @Override
    @Nullable
    public ResourceLocation bootedDesktopId() {
        return session.bootedDesktopId();
    }

    @Override
    public void setBootedDesktopId(@Nullable final ResourceLocation id) {
        session.setBootedDesktopId(id);
    }

    @Override
    public PatternWorkbench studio() {
        return studio;
    }

    @Override
    public List<OpenWindow> openWindows() {
        return session.openWindows();
    }

    @Override
    public void setOpenWindows(final List<OpenWindow> windows) {
        final List<OpenWindow> before = session.openWindows();
        session.setOpenWindows(OpenWindow.numbered(windows));
        ClosedTerminals.end(console(), programs(), session.openWindows());
        ComputerEvents.windows(this, before, session.openWindows());
    }

    @Override
    public int desktopWorkspace() {
        return session.desktopWorkspace();
    }

    @Override
    public void setDesktopWorkspace(final int workspace) {
        session.setDesktopWorkspace(workspace);
    }

    /** What its parts can orchestrate, in items a tick, under the clock its heat leaves it. */
    public long capacity() {
        return (long) (hardware.capacity() * heatClock());
    }

    /**
     * The share of its clock its heat leaves it, from a quarter to all of it (computers/docs/design/temperature.md):
     * what its capacity and its programs' credits run at. All of it for a machine cooled from outside, or switched off.
     */
    @Override
    public double heatClock() {
        return computer.cooled() && isRunning() ? heat.reading().clock() : 1.0;
    }

    /** How its heat stands: what it reads, what it makes and takes away, its fans; nothing for one cooled outside. */
    @Override
    public ThermalState thermal() {
        if (!computer.cooled()) {
            return ThermalState.NONE;
        }
        final ThermalModel.Reading reading = heat.reading();
        final CoolingFit cooling = hardware.cooling();
        return new ThermalState(ThermalModel.shown(reading.celsius(), ThermalState.MOST_SHOWN),
                isRunning() ? reading.clockPercent() : 100, isRunning() && reading.throttled(), partsWatts(),
                cooling.budgetWatts(), (int) Math.round(heat.ambient()), cooling.fans(), cooling.fanSeats(),
                cooling.bareProcessors(), !heat.mayStart(), heat.lastTrip());
    }

    /** What it measured of itself with its benchmarks, and the one at work on it. */
    public BenchDesk benchmarks() {
        return benchmarks;
    }

    /** Jumps its temperature to where its load leaves it, as if it had run long enough: for a test or a command. */
    public void settleHeat() {
        if (level != null) {
            heat.settle(level.getGameTime());
        }
    }

    /** How its heat stands as its open assembly screen was last told; none for a machine cooled from outside. */
    public ThermalState thermalShown() {
        final int flags = heatFlagsShown.getAsInt();
        if ((flags & HEAT_KNOWN) == 0) {
            return ThermalState.NONE;
        }
        return new ThermalState(tempShown.getAsInt(), clockShown.getAsInt(), (flags & HEAT_THROTTLED) != 0,
                partsWattsShown.getAsInt(), budgetShown.getAsInt(), ambientShown.getAsInt(), fansShown.getAsInt(),
                seatsShown.getAsInt(), bareShown.getAsInt(), (flags & HEAT_COOLING) != 0, tripShown.getAsInt());
    }

    /**
     * Whether fan seat {@code seat} of its case takes a fan: one its case has, and no water cooler's radiator sits in.
     * Read on either side, from the parts seated.
     */
    public boolean fanSeatOpen(final int seat) {
        return seat < computer.cooling().fans() && !hardware.radiatorSeats(computer.cooling()).contains(seat);
    }

    /* Whether it has a temperature, throttles and is cooling from a trip, a bit each, for its screen. */
    private int heatFlags() {
        final ThermalState thermal = thermal();
        return (thermal.known() ? HEAT_KNOWN : 0) | (thermal.throttled() ? HEAT_THROTTLED : 0)
                | (thermal.cooling() ? HEAT_COOLING : 0);
    }

    public long ramBuffer() {
        return hardware.ramBuffer();
    }

    public int boardCpuSlots() {
        return hardware.boardCpuSlots();
    }

    public int boardRamSlots() {
        return hardware.boardRamSlots();
    }

    public int boardPcieSlots() {
        return hardware.boardPcieSlots();
    }

    /** The hardware slot of the bridge across linked graphics cards; below zero for a machine with no seat for one. */
    public int bridgeSlot() {
        return layout().bridgeSlot();
    }

    public int boardDiskSlots() {
        return hardware.boardDiskSlots();
    }

    /**
     * How many 5.25-inch bays this computer's case has on its front, where an internal drive or the hot-swap bay goes:
     * its case's, and none on a machine that has no such case.
     */
    public int caseBays() {
        return getBlockState().getBlock() instanceof IEraChassisBlock chassis
                ? hardware.caseBays(chassis.caseBays()) : 0;
    }

    /** The hardware era of the installed motherboard, or {@code null} when no board is present. */
    @Nullable
    public Era installedEra() {
        return hardware.installedEra();
    }

    /**
     * The hardware era the GUI should wear. A per-era chassis (a Vintage or Legacy computer block) fixes its era
     * regardless of what is installed, so its assembly GUI shows the right era skin even when empty; every other
     * computer takes its look from the installed board, falling back to {@code null} (the STANDARD skin) when bare.
     */
    @Nullable
    public Era displayEra() {
        return getBlockState().getBlock() instanceof IEraChassisBlock chassis
                ? chassis.chassisEra()
                : installedEra();
    }

    public int installedCpus() {
        return hardware.installedCpus();
    }

    public int installedRam() {
        return hardware.installedRam();
    }

    /** The memory modules its board seats, as items. */
    public List<ItemStack> seatedRam() {
        return hardware.seatedRam();
    }

    public int installedGpus() {
        return hardware.installedGpus();
    }

    /** The best (max) CPU clock in MHz across installed CPUs, or 0 when there is no valid build. */
    public int maxCpuMhz() {
        return hardware.maxCpuMhz();
    }

    /** The usable VRAM in MB across installed GPUs, or 0 when there is no valid build. */
    public int totalVramMb() {
        return hardware.totalVramMb();
    }

    /**
     * Free space on the system disk in real MB, for the program-install disk-footprint gate: the free
     * mB-equivalent weight ({@link #systemDiskFreeWeight()}) at what an item costs on that disk's era.
     */
    public long systemDiskFreeMb() {
        return session.systemDiskFreeMb();
    }

    public int installedDisks() {
        return hardware.installedDisks();
    }

    /*
     * Host-facing slot-count names (alias the board-derived counts), so subclasses that implement
     * IComputerTerminalHost inherit these without boilerplate.
     */
    public int cpuSlots() {
        return boardCpuSlots();
    }

    public int ramSlots() {
        return boardRamSlots();
    }

    public int gpuSlots() {
        return boardPcieSlots();
    }

    /**
     * The disk slots the system sees: those the board wires, and after every disk slot of the layout the bays of the
     * case's front a disk slides into, so a disk in one keeps its number whatever board goes in.
     */
    public int diskSlots() {
        final int front = frontDiskSlots();
        return front == 0 ? boardDiskSlots() : layout().diskCount() + front;
    }

    /** The disk slots the board wires, which a terminal counts the machine's installed disks against. */
    public int wiredDiskSlots() {
        return boardDiskSlots();
    }

    // Identity & name

    public NodeUuid nodeUuid() {
        return attachment.node();
    }

    @Nullable
    public NetworkUuid networkUuid() {
        return attachment.network();
    }

    @Override
    public boolean networkAttached() {
        return attachment.attached();
    }

    /**
     * What the network this machine is on is holding, and how much room it has for more.
     *
     * <p>Asked of the machine that orchestrates that network, because the index of what is where is kept
     * there and nowhere else. Every machine used to answer nothing at all, the orchestrator excepted, so a
     * terminal on a personal computer said the network held nothing while showing what it held.
     *
     * <p>No {@code @Override} because the terminal host interface is implemented by the machines below this
     * class rather than by this one; a method inherited from here answers it for each of them.
     */
    public long networkStorageUsed() {
        final MainframeBlockEntity orchestrator = networkOrchestrator();
        return orchestrator == null ? 0L : orchestrator.networkStorageUsed();
    }

    public long networkStorageTotal() {
        if (networkUuid() == null || !(level instanceof ServerLevel serverLevel)) {
            return 0L;
        }
        // In items as the racks registered them: what a megabyte holds differs by era, an item does not.
        return NetworkSystem.get(serverLevel).totalStorageItemsOf(networkUuid());
    }

    /** The machine that orchestrates this one's network, or null when it is on none or none is running. */
    @Nullable
    private MainframeBlockEntity networkOrchestrator() {
        if (networkUuid() == null || !(level instanceof ServerLevel serverLevel)) {
            return null;
        }
        return NetworkSystem.get(serverLevel).mainframePositionOf(networkUuid())
                .map(pos -> Loaded.blockEntity(serverLevel, BlockPos.of(pos))
                        instanceof MainframeBlockEntity mainframe ? mainframe : null)
                .orElse(null);
    }

    /** Where this computer stands on the data network, for a Mainframe, which owns its network itself. */
    protected NetworkAttachment attachment() {
        return attachment;
    }

    /** The blocks this computer's body fills, whose faces a cable meets it on: its own block, for most. */
    public List<BlockPos> bodyBlocks() {
        return List.of(getBlockPos());
    }

    /** Whether this computer reads its network off {@code wire}: any line of the network's, for most. */
    protected boolean readsNetworkOff(final Wire wire) {
        return DataWires.isNetwork(wire);
    }

    /**
     * The data cables this computer is wired to the network by: for most, the one cable at its side; for one on Wi-Fi,
     * its access point's, which is as far along the network as it reaches.
     */
    public Set<Long> networkCables(final ServerLevel level) {
        final long cable = attachment.cable(level);
        if (cable != NetworkAttachment.NO_CABLE) {
            return Set.of(cable);
        }
        final BlockPos through = attachment.joinedThrough();
        return through != null && Loaded.blockEntity(level, through) instanceof AccessPointBlockEntity point
                ? Set.copyOf(point.cables(level)) : Set.of();
    }

    /**
     * Its Wi-Fi, or null: the Wi-Fi card in it, or else the Wi-Fi its board carries, as an all-in-one's does. A small
     * computer with either joins the network through an access point.
     */
    @Nullable
    public WifiCardSpec wifiCard() {
        final ComputerBuild build = currentBuild();
        if (build == null) {
            return null;
        }
        for (final IExpansionCardSpec card : build.cardsOfKind(ExpansionCardKind.WIFI)) {
            if (card instanceof WifiCardSpec wifi) {
                return wifi;
            }
        }
        final MotherboardSpec board = build.motherboard();
        return board.hasBuiltInWifi() ? new WifiCardSpec(board.era(), board.pcieGeneration()) : null;
    }

    /**
     * The modem card in it and the telephone number it answers at (computers/docs/design/internet.md), or null with
     * none; the number is empty until the server has given it one.
     */
    @Nullable
    public InstalledModem modem() {
        for (final ItemStack stack : hardwareStacks()) {
            if (HardwareRegistry.card(stack) instanceof ModemCardSpec spec) {
                return new InstalledModem(spec.model(),
                        stack.getOrDefault(ComputingComponents.MODEM_NUMBER.get(), ""));
            }
        }
        return null;
    }

    /** Writes {@code message} about a telephone call into its network's event log. */
    public void logCall(final ServerLevel server, final EventLevel what, final Text message) {
        logEvent(server, what, message);
    }

    /** Says {@code line} at its terminal of its own accord, as a dialler left in the background does. */
    public void sayAtTerminal(final ServerLevel server, final CliLine line) {
        terminalFeed.tell(server, List.of(WireLine.of(line)));
    }

    /** A call of its came up or ended: the players who see it are told, for the modem lights in its tray. */
    public void callChanged() {
        fields().syncToClients();
    }

    /** On the client: the telephone call it is in, up; null when it is in none. */
    @Nullable
    public ClientDialUp clientDialUp() {
        return clientDialUp;
    }

    /**
     * A telephone call up, as the client is told it: who is on the far end, the speed the modems agreed on in bits a
     * second, and the game tick it came up at.
     */
    public record ClientDialUp(String farEnd, int bitsPerSecond, long upAt) {
    }

    /**
     * Every Wi-Fi network in reach of its Wi-Fi card, the strongest first, the one it is on marked, as its system's
     * Wi-Fi picker lists them (computers/docs/design/wireless.md); none without a card.
     */
    public List<WifiInReach> wifiInReach(final ServerLevel level) {
        return wifiCard() == null ? List.of() : attachment.wifiInReach(level);
    }

    /**
     * Joins its Wi-Fi card to the Wi-Fi of {@code network} with {@code password}, as its system's picker or a command
     * does. When {@code remember} it joins that network by itself from then on whenever it is in reach; otherwise for
     * as long as it stays loaded.
     */
    public WifiJoin joinWifi(final ServerLevel level, final NetworkUuid network, final String password,
                             final boolean remember) {
        return attachment.joinWifi(level, network, password, remember);
    }

    /** The Wi-Fi networks its system was joined to and remembers, the one picked last first. */
    public List<KnownWifi> knownWifi() {
        return attachment.knownWifi();
    }

    /** The Wi-Fi network it is on, by its id, or null when it is on none or on a cable. */
    @Nullable
    public NetworkUuid wifiNetwork() {
        return attachment.wifiNetwork();
    }

    /** Whether its Wi-Fi radio is on, which its system's picker or a command switches. */
    public boolean wifiRadio() {
        return attachment.wifiRadio();
    }

    /** Switches its Wi-Fi radio on or off; off, it leaves its Wi-Fi at once and joins none. */
    public void setWifiRadio(final boolean on) {
        attachment.setWifiRadio(on);
    }

    /** On the client: whether its Wi-Fi radio is on. */
    public boolean clientWifiRadio() {
        return attachment.clientWifiRadio();
    }

    /** On the client: how strong its Wi-Fi is, in whole percent, which its network icon shows; -1 off Wi-Fi. */
    public int clientWifiSignal() {
        return attachment.clientWifiSignal();
    }

    /** On the client: whether it has a Wi-Fi card, whose icon its network icon becomes off a cable. */
    public boolean clientWifiCard() {
        return attachment.clientWifiCard();
    }

    /** How it is on its network by Wi-Fi, or null when it is on a cable or on none. */
    @Nullable
    public WirelessLink wirelessLink(final ServerLevel level) {
        final BlockPos through = attachment.joinedThrough();
        final WifiCardSpec card = wifiCard();
        if (through == null || card == null
                || !(Loaded.blockEntity(level, through) instanceof AccessPointBlockEntity point)) {
            return null;
        }
        return new WirelessLink(through, point.nodeUuid(), card.standard(), point.standard());
    }

    /**
     * The most items a tick its own link carries: its Wi-Fi's, which no cable on the way makes faster; no bound of its
     * own on a cable, where the cables decide.
     */
    public int ownLinkItemsPerTick(final ServerLevel level) {
        final WirelessLink link = wirelessLink(level);
        return link == null ? Integer.MAX_VALUE : link.itemsPerTick();
    }

    /**
     * The slowest cable between this computer and that one, which is as fast as data can go between them, or
     * empty when no cable joins them.
     */
    public Optional<DataLink> slowestCableTo(final ServerLevel level, final AbstractComputerBlockEntity other) {
        return NetworkSystem.get(level).connectivity()
                .slowestBetween(networkCables(level), other.networkCables(level));
    }

    public String customName() {
        return computerName.get();
    }

    /**
     * Names the machine, and its system with it.
     *
     * <p>The machine has one name, whichever side it was typed on: the assembly screen, the system's settings,
     * the prompt or the installer all end here. The system keeps a copy on its disk, so a disk moved to a machine
     * that has no name of its own brings the name along; a machine that has one keeps it over the disk's.
     */
    public void setCustomName(final String name) {
        final String trimmed = name.strip();
        computerName.set(trimmed.length() > 32 ? trimmed.substring(0, 32) : trimmed);
        console().setComputerName(computerName.get());
    }

    /*
     * OS installation (shared across all computer block entities)
     * The OS lives on the system disk's SYSTEM_OS component so it travels with the disk.
     */

    /**
     * Returns the first installed disk stack whose {@code SYSTEM_OS} component points to a
     * registered OS, or {@link ItemStack#EMPTY} when no bootable disk is present.
     *
     * <p>The system disk is defined as the first disk slot (lowest index) holding a
     * disk with a {@code SYSTEM_OS} component that maps to a known {@link OsDef}.
     */
    public ItemStack systemDisk() {
        return session.systemDisk();
    }

    /** The slot of the disk the machine booted, a one-time boot's included, or -1 when it runs off its memory. */
    @Override
    public int systemDiskSlot() {
        return session.systemDiskSlot();
    }

    @Override
    public boolean liveSession() {
        return session.liveSession();
    }

    @Override
    public boolean keepsLiveSessions() {
        return true;
    }

    @Override
    public boolean startLiveSession(final ResourceLocation systemId, final boolean overNetwork) {
        session.requestLive(systemId, overNetwork);
        return true;
    }

    @Override
    public boolean powerwash() {
        return session.powerwash();
    }

    @Override
    public boolean liveOverNetwork() {
        return session.liveOverNetwork();
    }

    @Override
    public void settleLiveSession() {
        session.settleLive();
    }

    @Override
    public void openBootPartitions() {
        session.openBootPartitions();
    }

    /** The disk slot index the firmware boots first, or {@code -1} for "the first disk with a system". */
    public int bootDiskSlot() {
        return session.bootDiskSlot();
    }

    /** Sets the preferred boot disk slot ({@code -1} = automatic) and marks the computer dirty. */
    public void setBootDiskSlot(final int slot) {
        session.setBootDiskSlot(slot);
    }

    /**
     * The desktop environment this computer boots into: the OS's bundled one (the Frames editions), else the
     * first desktop-environment package installed on it (a Linux distribution after {@code apt install gnome}),
     * else null (a TTY-only or network OS).
     */
    public ResourceLocation installedDesktopId() {
        return session.installedDesktopId();
    }

    /** The operating space this computer draws with, or null when it comes up at its prompt and nothing else. */
    @Override
    public ResourceLocation installedSpaceId() {
        return session.installedSpaceId();
    }

    public boolean hasOs() {
        return session.hasOs();
    }

    /**
     * Returns the stacks in this computer's disk slots, in slot order. Entries may be empty or hold
     * non-disk items; callers filter as needed (used by the "This PC" disk listing).
     */
    public List<ItemStack> diskStacks() {
        return session.diskStacks();
    }

    /** The disk stack in the given 0-based disk slot (for renaming a specific installed disk), or EMPTY. */
    public ItemStack diskInSlot(final int slot) {
        return session.diskInSlot(slot);
    }

    /**
     * Returns the registry key of the OS on the system disk, or {@code null} when no bootable
     * disk is installed.
     */
    @Nullable
    public ResourceLocation installedOsId() {
        if (level != null && level.isClientSide()) {
            return clientOs.get().isEmpty() ? null : ResourceLocation.tryParse(clientOs.get());
        }
        // A virtual machine in focus runs its own system; a zone runs its machine's.
        final GuestSpaces.Space guest = guests.focused();
        if (guest != null && guest.system() != null) {
            return guest.system();
        }
        return session.installedOsId();
    }

    /**
     * Returns the {@link OsDef} for the OS on the system disk, or {@code null} when no bootable
     * disk is installed or the registry entry is absent.
     */
    @Nullable
    public OsDef installedOs() {
        if (level != null && level.isClientSide()) {
            final ResourceLocation id = installedOsId();
            return id == null ? null : OsRegistry.getOs(id);
        }
        return session.installedOs();
    }

    /**
     * Returns the disk footprint of the installed OS in item-equivalents, or zero when no OS is
     * present. This is subtracted from the usable storage capacity so the OS competes for disk
     * space alongside stored data.
     */
    public long reservedByOs() {
        return session.reservedByOs();
    }

    /**
     * Free weight in mB-equivalents available on the system disk for user files: the disk capacity
     * minus the stored items, the existing files, and the installed OS footprint. Returns 0 when no
     * system disk is present.
     */
    public long systemDiskFreeWeight() {
        return session.systemDiskFreeWeight();
    }

    /**
     * Installs the OS identified by {@code osId} onto a disk in this computer's hardware inventory.
     *
     * <p>The method scans disk slots in order and picks the first slot holding a disk (preferring
     * one that already carries a {@code SYSTEM_OS} over a plain data disk, so re-installing the
     * same OS is idempotent). The OS footprint in mB-equivalents must fit within the chosen disk's
     * free weight ({@code capacity − stored items' weight − FILESYSTEM.usedWeight}).
     *
     * <p>Returns {@code false} without making any change when:
     * <ul>
     *   <li>the id is unknown to the registry,</li>
     *   <li>no disk is installed in the hardware inventory, or</li>
     *   <li>the OS footprint does not fit the chosen disk's free space.</li>
     * </ul>
     *
     * Returns {@code true} on success; the component is written to the disk stack in the slot,
     * the change is persisted, and clients are notified.
     */
    public boolean installOs(final ResourceLocation osId) {
        return installOs(osId, -1);
    }

    /**
     * Reboots in a moment rather than now, for {@code player} at {@code monitorPos}: what a terminal's reboot does
     * when its command still has a last line to show, so the line is read before the console closes.
     */
    public void rebootAfterWords(final ServerPlayer player, final IHostAddress monitorPos) {
        if (level != null) {
            pendingReboot = new PendingReboot(player.getUUID(), monitorPos,
                    level.getGameTime() + REBOOT_WORDS_TICKS);
        }
    }

    /** Moves whatever is running in front of this computer's terminal along, and tells whoever is watching. */
    public void tickTerminal(final ServerLevel level) {
        final PendingReboot due = pendingReboot;
        if (due != null && level.getGameTime() >= due.at()) {
            pendingReboot = null;
            final ServerPlayer asked = level.getServer().getPlayerList().getPlayer(due.player());
            /*
             * Whoever asked is taken along only while still at that monitor; one who has left is not pulled back. A
             * machine that went dark meanwhile has nothing to restart and no self-test to show.
             */
            if (isRunning() && asked != null && asked.containerMenu instanceof IMonitorMenu at
                    && due.monitor().equals(at.screenAddress())) {
                DesktopShellPayloads.rebootNow(asked, level, due.monitor(), hostAddress());
            } else if (isRunning()) {
                restart();
            }
        }
        terminalFeed.tick(level);
        PeripheralReconciler.reconcile(this, level, getBlockPos().asLong());
        // Whether its players still know the system it boots is checked once a second, a change sent at once.
        if (level.getGameTime() % OS_CHECK_TICKS == 0) {
            final ResourceLocation os = session.installedOsId();
            clientOs.set(os == null ? "" : os.toString());
        }
    }

    /**
     * Every player with this computer's console on screen: its terminal menus, or its open desktop.
     *
     * <p>The list is the machine's own, kept on the server thread: read it, do not keep it.
     */
    public List<ServerPlayer> consoleViewers(
            final ServerLevel level) {
        return viewers.at(level);
    }

    /**
     * The windows this machine owes that player, counted as sent from here on: everything its programs have
     * open that the player has not been given already.
     *
     * <p>Somebody who has just opened the desktop is owed all of them, which is how a second person at the
     * same machine is shown what the first is already looking at.
     */
    public List<UiWindowPayload> takeWindowsOwed(
            final ServerPlayer viewer) {
        return replication.takeOwed(viewer);
    }

    @Override
    public void consoleOpenedBy(final ServerPlayer viewer) {
        this.viewers.opened(viewer);
    }

    @Override
    public void consoleClosedBy(final ServerPlayer viewer) {
        this.viewers.closed(viewer);
    }

    /** Whether this is the first {@code viewer}'s desktop here asks for since it opened: the time to greet it. */
    public boolean desktopFirstAsks(final ServerPlayer viewer) {
        return this.viewers.firstAsk(viewer);
    }

    /**
     * Whether this computer still has something to run: the installed OS on a disk, or a live-install
     * session whose medium is still in a linked drive. A live session whose medium was pulled out is
     * dropped here (the machine "crashed"), so the next boot lands on the firmware instead of a ghost
     * installer shell.
     */
    public boolean validateOsSession() {
        return session.validateOsSession();
    }

    @Override
    public boolean settleLiveInstall() {
        return session.settleLiveInstall();
    }

    /**
     * Formats disk slot {@code slot}: erases the installed system, every file, the item storage and the
     * privacy split on it, leaving a blank disk. The boot-order pointer is cleared when it pointed here.
     * Returns whether a disk was actually formatted.
     */
    public boolean formatDisk(final int slot) {
        return session.formatDisk(slot);
    }

    /**
     * A disk carrying a system was just formatted. The console that lived on it has already been wiped by the
     * caller, which still held it; asking for the console here would give the one of whatever system boots now,
     * which on a dual-boot machine is another disk's. Subclasses hosting software services (the Mainframe)
     * extend this to switch those off too.
     */
    protected void onSystemErased() {
    }

    /**
     * The disk slot the firmware installs onto by default: the first disk without a system (so a second OS
     * lands beside the first for dual boot), else the first disk; {@code -1} when no disk is installed.
     */
    public int defaultInstallSlot() {
        return session.defaultInstallSlot();
    }

    /**
     * Installs {@code osId} onto disk slot {@code preferredSlot}, or ({@code -1}) onto the default target:
     * a slot already carrying this OS (an idempotent re-install), else the first disk without a system, else
     * the first disk. Returns false when the OS is unknown, no disk is present, or the footprint does not fit.
     */
    public boolean installOs(final ResourceLocation osId, final int preferredSlot) {
        return session.installOs(osId, preferredSlot);
    }

    /**
     * Removes the OS from the system disk. A no-op when no bootable disk is installed.
     */
    public void uninstallOs() {
        session.uninstallOs();
    }

    /*
     * Peripheral ownership: the links and the standard owner methods come from IPeripheralOwnerSupport; only how
     * many ports of each kind the machine has depends on its hardware.
     */

    @Override
    public PeripheralPorts peripheralPorts() {
        return peripherals.ports();
    }

    @Override
    public void markPeripheralChange() {
        setChanged();
    }

    /**
     * Its screens and devices on the peripheral cable, and, while its cards read machines or it still holds some, its
     * machines on the industrial control cable.
     */
    @Override
    public boolean linksOver(final PeripheralCableType type) {
        return type == cableType() || type == PeripheralCableType.INDUSTRIAL_CONTROL
                && (ports(PortKind.CONTROL) > 0 || portsInUse(PortKind.CONTROL) > 0);
    }

    /**
     * Its board's device ports, its graphics cards' video outputs, its audio output and its field bus cards' machines;
     * none without a build.
     */
    @Override
    public int ports(final PortKind kind) {
        final ComputerBuild build = currentBuild();
        return build == null ? 0 : MachinePorts.of(build, kind);
    }

    /*
     * Network participation (default: a passive client that reads its network from a cable).
     * The Mainframe overrides this entirely (it owns and orchestrates a network).
     */

    protected abstract void registerNode(NetworkSystem system, NetworkUuid network);

    protected abstract void unregisterNode(NetworkSystem system, NetworkUuid network);

    /** Its energy port, which the grid's cables fill: J's Energy in the low voltage class. */
    public IEnergyPort energyPort() {
        return energy.store();
    }

    /** What the game's FE capability sees of it: its store, while the series takes FE; nothing otherwise. */
    @Nullable
    public IEnergyStorage feEnergy() {
        return energy.fe();
    }

    /** Whether it has a build and the energy to run a tick of it, or the server lets computers run free. */
    public boolean energized() {
        final ComputerBuild build = currentBuild();
        return build != null && energy.canRun(ComputerEnergy.lineWatts(fullDraw(build), build.psu()));
    }

    /**
     * What its parts take at full load, in watts, through a supply rated at {@link #psuWatts}; nothing without a build.
     * What they take now is {@link #drawnWatts}.
     */
    public int partsWatts() {
        final ComputerBuild build = currentBuild();
        return build == null ? 0 : fullDraw(build);
    }

    /** Its supply's rating in watts, or nothing without a build. */
    public int psuWatts() {
        final ComputerBuild build = currentBuild();
        return build == null ? 0 : build.psu().wattage();
    }

    /**
     * What its parts take from the line now, in watts: what they draw by how hard it worked its last tick, over its
     * supply's efficiency.
     */
    public int lineWatts() {
        final ComputerBuild build = currentBuild();
        return build == null ? 0 : (int) Math.ceil(ComputerEnergy.lineWatts(
                ComputerLoad.drawn(fullDraw(build), host.load().now()), build.psu()));
    }

    /** Whether it still owes energy for work its cards did, which their new work waits behind. */
    public boolean owesEnergy() {
        return energy.owing();
    }

    /**
     * Owes {@code joules} for work its cards did, paid out of its store over the next ticks as the grid fills it, a
     * tick's draw always kept back; nothing while the server lets computers run free.
     */
    public void oweEnergy(final long joules) {
        energy.owe(joules);
    }

    /** What it still owes for work its cards did, in joules. */
    public long energyOwed() {
        return energy.debt();
    }

    /**
     * Says it worked {@code share} of what it can this tick, from nothing to all
     * (computers/docs/design/temperature.md): the most said in a tick is how hard it worked, which its parts draw and
     * heat it by from the next.
     */
    public void reportLoad(final double share) {
        host.load().report(share);
    }

    /** How hard it worked its last tick, in whole percent. */
    public int loadPercent() {
        return host.load().percent();
    }

    /** What its parts draw now, in watts, by how hard it worked its last tick; nothing while it is off. */
    public double drawnWatts() {
        return isRunning() ? ComputerLoad.drawn(partsWatts(), host.load().now()) : 0.0;
    }

    /** Its readings over the last {@code hours} (1, 24 or 168) and now, as its system monitors draw them. */
    public MachineReadingsPayload readingsOver(final int hours) {
        final long now = level == null ? 0L : level.getGameTime();
        final ComputerBuild build = currentBuild();
        final boolean running = isRunning() && build != null;
        final double parts = running ? ComputerLoad.drawn(fullDraw(build), host.load().now()) : 0.0;
        return new MachineReadingsPayload(hostAddress(), hours,
                readings.series(now, MachineReadings.DRAW, hours), readings.series(now, MachineReadings.LINE, hours),
                readings.series(now, MachineReadings.TEMPERATURE, hours),
                (int) Math.round(parts), build == null ? 0 : build.psu().wattage(),
                running ? (int) Math.round(ComputerEnergy.lineWatts(parts, build.psu())) : 0,
                ThermalModel.shown(heat.reading().celsius(), ThermalState.MOST_SHOWN),
                (int) Math.round(heat.ambient()), computer.cooled(), readings.joulesToday(now),
                running ? host.load().shownPercent() : 0);
    }

    /**
     * How hard it has worked about the last second, in whole percent, as its system monitors show it: a tick between
     * a craft's steps or a transfer's moves is not a machine at rest.
     */
    public int shownLoadPercent() {
        return isRunning() ? host.load().shownPercent() : 0;
    }

    /** That load from nothing to all, which its programs and its own work share between them on its process list. */
    public double shownLoad() {
        return isRunning() ? host.load().shown() : 0.0;
    }

    /** What its power draws as its open assembly screen was last told: its parts, its supply, the line, in watts. */
    public PowerShown powerShown() {
        return new PowerShown(partsWattsShown.getAsInt(), psuWattsShown.getAsInt(), lineWattsShown.getAsInt(),
                energizedShown.getAsInt() != 0);
    }

    /**
     * A tick of what the machine draws through its power supply: its store sized to the supply in it, and a machine
     * that runs without the energy for the tick goes dark, as a computer whose plug is pulled does; what is left over
     * pays what its cards' work owes. Then the supply wears for the time the machine has been on. Every kind of
     * computer calls it first in its tick.
     */
    protected void drawEnergy(final ServerLevel level) {
        upsFeed.tick(level.getGameTime());
        final ComputerBuild build = sizeLine();
        // Its parts draw by how hard it worked the last tick: a share of their watts at rest, all of them at full load.
        if (level.getGameTime() % MachineReadings.SAMPLE_TICKS == 0L) {
            // What its programs' windows ask of its graphics card, worked out once a second.
            host.load().drawing(ProcessTable.drawingAsked(this));
        }
        final double load = host.load().turn();
        // A lit holographic projection keeps the machine working this tick, drawing its picture for every view.
        if (isRunning()) {
            reportLoad(VideoMemory.hologramLoad(level, this));
        }
        benchmarks.tick(level);
        final double parts = build == null ? 0.0 : ComputerLoad.drawn(fullDraw(build), load);
        final double watts = build == null ? 0.0 : ComputerEnergy.lineWatts(parts, build.psu());
        feedFromBattery(energy, isRunning() ? watts : 0.0);
        if (isRunning() && !energy.draw(watts)) {
            powerLost(level, energy.wavering());
        }
        chargeBattery(energy, isRunning() ? watts : 0.0);
        energy.payDebt(watts);
        wearPsu(level, build);
        tickHeat(level, parts);
        // A reading a second for the system monitors' graphs: what the parts draw, what the line gives, how hot.
        if (++sinceReading >= MachineReadings.SAMPLE_TICKS) {
            sinceReading = 0;
            final boolean running = isRunning() && build != null;
            readings.read(level.getGameTime(), running ? (int) Math.round(parts) : 0,
                    running ? (int) Math.round(watts) : 0,
                    computer.cooled() ? ThermalModel.shown(heat.reading().celsius(), ThermalState.MOST_SHOWN)
                            : MachineReadings.NONE);
        }
    }

    /**
     * A tick of a machine that stands by: its line keeps its memory alone, a few watts, and what was open goes with it
     * when even those are missing. It makes no heat to speak of, and cools.
     */
    protected final void tickStandingBy(final ServerLevel level) {
        upsFeed.tick(level.getGameTime());
        sizeLine();
        feedFromBattery(energy, STAND_BY_WATTS);
        if (!energy.draw(STAND_BY_WATTS)) {
            powerLost(level, energy.wavering());
        }
        chargeBattery(energy, STAND_BY_WATTS);
        coolAtRest(level);
    }

    /* Sizes its line's store for its supply, as built now, and answers that build; null with no board or supply. */
    @Nullable
    private ComputerBuild sizeLine() {
        final ComputerBuild build = currentBuild();
        energy.sizeFor(build == null ? 0.0 : ComputerEnergy.lineWatts(build.psu().wattage(), build.psu()));
        return build;
    }

    /*
     * Its heat for the tick: where what its parts draw, {@code parts} watts, leaves it against its cooling, and the
     * trip when not even a quarter of its clock holds the heat, which brings the system down on its red page and the
     * machine dark at once.
     */
    private void tickHeat(final ServerLevel level, final double parts) {
        if (!computer.cooled()) {
            return;
        }
        final boolean running = isRunning();
        // A processor under no cooler heats by itself, whatever the case takes away.
        if (heat.tick(level, getBlockPos(), level.getGameTime(), running, running ? parts : 0,
                hardware.cooling().budgetWatts(), hardware.cooling().bareProcessors(), chill())) {
            stopSuddenly(CrashCause.THERMAL_TRIP, CrashPages.Moment.none());
            JscEvents.awardOperator(this, JscEvents.THERMAL_TRIP);
            logEvent(level, EventLevel.ERROR, NetworkEvents.THERMAL_TRIP.with(heat.lastTrip(),
                    heat.restartBelow()));
            tripCorrupts(level);
        }
    }

    /**
     * A tick of its heat for a machine that is not ticked as a computer, as a notebook asleep with its lid closed is
     * not: it makes no heat and cools to its surroundings, as one switched off does. Without it the temperature it
     * went to sleep at stayed for as long as it slept, and it woke as hot and as slow as it had been.
     */
    protected final void coolAtRest(final ServerLevel level) {
        if (computer.cooled()) {
            heat.tick(level, getBlockPos(), level.getGameTime(), false, 0.0, hardware.cooling().budgetWatts(), 0,
                    chill());
        }
    }

    /*
     * A thermal trip may corrupt the disks the machine had in use (computers/docs/design/temperature.md): each one by
     * chance, a share of what corruption can reach on it and of its system files.
     */
    private void tripCorrupts(final ServerLevel level) {
        int hit = 0;
        for (int slot = 0; slot < diskSlots(); slot++) {
            final ItemStack disk = diskInSlot(slot);
            if (DriveVolumes.isDisk(disk) && level.random.nextDouble() < Corruption.TRIP_CHANCE
                    && corrupts(disk, Corruption.TRIP_SHARE, true, level.random)) {
                hit++;
            }
        }
        if (hit > 0) {
            setChanged();
            logEvent(level, EventLevel.ERROR, NetworkEvents.DISKS_CORRUPTED.with(hit));
        }
    }

    /**
     * What corruption can reach of {@code disk}'s items: all of them here, null; a Personal Computer keeps its private
     * part out of reach.
     */
    @Nullable
    protected Map<StorageKey, Long> corruptible(final ItemStack disk) {
        return null;
    }

    /**
     * Corrupts {@code share} of what corruption can reach on {@code disk}, and of its system files with
     * {@code systemFiles}; whether anything was. A disk that dies of it takes with it only what a software array of the
     * machine's keeps on no other disk.
     */
    protected boolean corrupts(final ItemStack disk, final double share, final boolean systemFiles,
                               final RandomSource random) {
        final MdArrays.Copied copied = MdArrays.copied(this, disk);
        final boolean hit = DiskCorruption.corrupt(disk, share, corruptible(disk), systemFiles, random);
        if (hit && !copied.isEmpty() && DriveVolumes.health(disk).dead()) {
            MdArrays.outlive(this, disk, copied);
        }
        return hit;
    }

    @Override
    public UpsReading upsReading() {
        return upsFeed.reading();
    }

    /** The UPS it stands against, {@code name}, tells it, in tick {@code gameTime}, how it stands. */
    void upsTold(final UpsReading reading, final Text name, final long gameTime) {
        upsFeed.told(reading, name, gameTime);
    }

    @Override
    public Text upsName() {
        return upsFeed.name();
    }

    /** The power supply in its slot, the stack that carries its wear; empty for none. */
    @Override
    public ItemStack psuStack() {
        return hardware.psu();
    }

    /** Whether the machine's last stop was sudden, a power loss or a failing supply, until it is switched on again. */
    public boolean stoppedSuddenly() {
        return power.stoppedSuddenly();
    }

    /** Its id, which tells it apart from machines of the same name ({@code CC-4a91e2}); empty before it has one. */
    public String machineId() {
        final NodeUuid node = nodeUuid();
        return node == null ? "" : NetworkEvents.machineId(machine(), node);
    }

    /**
     * The machine goes dark suddenly: when {@code cause} has a page, the system goes down on it first and the page
     * stands its time over the dark machine; the disks its system had in use are left to be checked at the next start,
     * and what the Operations it ran were carrying is lost rather than handed back. The heat, a failing supply and
     * unstable power come this way; a power loss with no page passes nothing.
     */
    public void stopSuddenly(@Nullable final CrashCause cause, final CrashPages.Moment moment) {
        // Asked before the page, which takes the system down and with it the sign that it was up.
        final boolean mounted = power.phases().systemMounted();
        if (cause != null) {
            crash(cause, moment);
        }
        if (mounted) {
            DiskChecks.markUnclean(this);
            // A system with no page to go down on fell all the same.
            MachineJournals.fell(this, cause, moment);
        }
        power.lose();
    }

    /*
     * The power went: a line that still brought something, only too little, brings the system down on its red page
     * first; either way the machine goes dark at once, with no goodbye, and the network's log says why.
     */
    private void powerLost(final ServerLevel level, final boolean wavering) {
        final boolean writing = power.phases().systemMounted();
        stopSuddenly(wavering ? CrashCause.UNSTABLE_POWER : null, CrashPages.Moment.none());
        logEvent(level, EventLevel.ERROR, (wavering ? NetworkEvents.UNSTABLE_POWER : NetworkEvents.POWER_LOST).text());
        // A disk cut off mid-write may keep it broken, as after a thermal trip; the journal or copy-on-write recovers.
        if (writing) {
            tripCorrupts(level);
        }
    }

    /*
     * The supply wears for the time the machine has been on, once a minute and when it stops. Degraded or short of a
     * unit, the network's log warns; failed, the system goes down on its red page, the machine goes dark at once and
     * stays so until the supply is replaced.
     */
    private void wearPsu(final ServerLevel level, @Nullable final ComputerBuild build) {
        if (isRunning() && networkUuid() != null) {
            ranOn = networkUuid();
        }
        final long ticks = psuClock.due(level.getGameTime(), isRunning());
        // A machine its heat slows wears its supply twice as fast.
        final boolean hot = computer.cooled() && heat.reading().slowed();
        final PsuWearing.Outcome worn = ticks <= 0L || build == null ? null
                : PsuWearing.wear(hardware.psu(), supplyLoad(build), ticks, hot, level.random);
        if (worn == null) {
            return;
        }
        markDirtyOnly();
        final String supply = hardware.psu().getHoverName().getString();
        if (worn.failedNow() && spareTakesOver()) {
            logAlert(level, EventLevel.ERROR, AlertKind.POWER, PsuTexts.LOG_SPARE_TOOK_OVER.with(supply,
                    hardware.psu().getHoverName().getString()));
            JscEvents.awardOperator(this, JscEvents.PSU_FAILED);
        } else if (worn.failedNow()) {
            final boolean writing = power.phases().systemMounted();
            stopSuddenly(CrashCause.POWER_SUPPLY, CrashPages.Moment.hardware(supply));
            hardware.markDirty();
            hardwareChanged();
            logAlert(level, EventLevel.ERROR, AlertKind.POWER, PsuTexts.LOG_FAILED.with(supply));
            JscEvents.awardOperator(this, JscEvents.PSU_FAILED);
            if (writing) {
                tripCorrupts(level);
            }
        } else {
            supplyWarns(level, worn, supply);
        }
    }

    /**
     * Its supply has just failed: whether a second one it carries is in its slot now, so the machine never goes dark.
     * A computer has only the one, but for a Subframe.
     */
    boolean spareTakesOver() {
        return false;
    }

    /** Tells the network's log of a supply, {@code supply} its name, that lost a unit or is worn, and still gives. */
    void supplyWarns(final ServerLevel level, final PsuWearing.Outcome worn, final String supply) {
        if (worn.unitLost()) {
            JscEvents.awardOperator(this, JscEvents.PSU_UNIT_LOST);
            logAlert(level, EventLevel.WARN, AlertKind.POWER, PsuTexts.LOG_UNIT_FAILED.with(
                    worn.after().failedUnits(worn.spec()), worn.spec().units(), supply));
        } else if (worn.degradedNow()) {
            logAlert(level, EventLevel.WARN, AlertKind.POWER, PsuTexts.LOG_DEGRADED.with(supply,
                    PsuTexts.percent(worn.after().worst(worn.spec()))));
        }
    }

    /**
     * Writes {@code message} into the log of the network the machine is on, or of the one it last ran on when it has
     * just left it, under this machine's name.
     */
    protected void logEvent(final ServerLevel level, final EventLevel what, final Text message) {
        final NodeUuid node = nodeUuid();
        if (node != null) {
            NetworkEvents.record(level, networkUuid() != null ? networkUuid() : ranOn, what, node,
                    NetworkEvents.machineName(customName(), machine(), node), message);
        }
    }

    /**
     * Writes {@code message} into the same log as {@link #logEvent} does, and tells the network's portables that take
     * alerts of {@code kind} (computers/docs/design/wireless.md).
     */
    void logAlert(final ServerLevel level, final EventLevel what, final AlertKind kind, final Text message) {
        final NodeUuid node = nodeUuid();
        if (node != null) {
            NetworkEvents.alert(level, networkUuid() != null ? networkUuid() : ranOn, what, kind, node,
                    NetworkEvents.machineName(customName(), machine(), node), message);
        }
    }

    /** Writes into the same log what the Operations it ran were carrying when it went dark, {@code lost} by kind. */
    protected void logItemsLost(final ServerLevel level, final Map<StorageKey, Long> lost) {
        logItemsLost(level, lost, NetworkEvents.ITEMS_LOST);
    }

    /** The same, in the words of how they were lost: in a network conflict, or when the network split. */
    protected void logItemsLost(final ServerLevel level, final Map<StorageKey, Long> lost, final TextKey wording) {
        final NodeUuid node = nodeUuid();
        if (node != null) {
            NetworkEvents.itemsLost(level, networkUuid() != null ? networkUuid() : ranOn, node,
                    NetworkEvents.machineName(customName(), machine(), node), lost, wording);
        }
    }

    /**
     * Before anything reads what the machine holds: its node, or a disk just put in it, may be a copy of one that is
     * elsewhere, made with its data by a creative player or a world editor, and then becomes its own.
     */
    protected final void settleIdentities(final ServerLevel level) {
        identities.tick(level);
    }

    /**
     * Tells the telephone directory where the machine's modem is, on its first tick where it stands: set down there by
     * a contraption or a moving structure, no part of it changed to say so.
     */
    protected final void listModem(final ServerLevel level) {
        if (modemListed) {
            return;
        }
        modemListed = true;
        if (TelephoneDirectory.seat(level, getBlockPos(), getHardware())) {
            setChanged();
        }
    }

    /** What the machine holds with an identity changed: it is settled again on its next tick. */
    protected final void identitiesChanged() {
        identities.changed();
    }

    /** The machine's own identities, those its kind has besides its node added by it. */
    protected void ownIdentities(final List<Identity> into) {
        final NodeUuid node = attachment.knownNode();
        if (node != null) {
            into.add(new Identity(MachineIdentities.NODE, node.value()));
        }
    }

    /** It is a copy of a machine that stands elsewhere: it takes a node of its own, off the network it was read on. */
    protected void becomeItsOwn() {
        if (level instanceof ServerLevel server) {
            attachment.separate(server);
        }
        setChanged();
    }

    /** What the machine holds with an identity: itself, its disks, and the media in its case's front. */
    @Override
    public Map<Integer, IIdentified> identified() {
        final Map<Integer, IIdentified> out = new TreeMap<>();
        out.put(0, new IIdentified() {

            @Override
            public List<Identity> identities() {
                final List<Identity> own = new ArrayList<>(2);
                ownIdentities(own);
                return own;
            }

            @Override
            public void becomeItsOwn() {
                AbstractComputerBlockEntity.this.becomeItsOwn();
            }
        });
        MachineIdentities.disks(out, diskStacks(), MachineIdentities.DISKS, this::setChanged);
        return out;
    }

    protected void tickNode(final ServerLevel level) {
        settleIdentities(level);
        listModem(level);
        drawEnergy(level);
        tickTerminal(level);
        tickBootPhases(level);
        tickSounds(level);
        OsInstallRunner.tick(this, level, hostAddress());
        // What the machine's programs and jobs ask the network for is the doing of whoever works it.
        Acting.asOperatorOf(this, sigmaTick);
        SetupRunner.tick(this, level, hostAddress());
        DefragRunner.tick(this, level);
        // A service that fell is started again, as its unit says, once its wait is over.
        ServiceRunner.tick(this, power.phases(), level);
        HarborPrograms.tick(this, level);
        BroughtWork.tick(this);
        MinerRunner.tick(this, level, getBlockPos(), cardsOnRisers());
        LightkeepRunner.tick(this, level, getBlockPos());
        WalletPrinting.tickAuto(this, level, getBlockPos());
        keepAnchored(level);
        attachment.tick(level);
        // A computer whose cards read machines keeps its links on the industrial control cable, once a second.
        if (--controlKeepIn <= 0) {
            controlKeepIn = ControlLinks.KEEP_EVERY;
            // Carried in the hand, it is in no block for a cable to meet.
            final boolean controller = !attachment.carried() && linksOver(PeripheralCableType.INDUSTRIAL_CONTROL);
            if (controller != wasController) {
                // A card put in or taken out makes it a controller or not: the control cables beside it look again.
                wasController = controller;
                level.updateNeighborsAt(getBlockPos(), getBlockState().getBlock());
            }
            if (controller) {
                ControlLinks.keep(level, getBlockPos(), this);
            }
        }
        publishVideoMemory(level);
    }

    /**
     * Tells the client the machine's video memory and what its monitors take of it, which its desktop asks before it
     * opens a window that draws. Every computer's own tick calls this, a Mainframe's included, whose tick is its own.
     */
    protected void publishVideoMemory(final ServerLevel level) {
        final VramLedger video = VideoMemory.of(level, this).ledger();
        vramTotalKb.set(video.totalKb());
        vramMonitorsKb.set(video.usedKb(VramLedger.Kind.MONITOR));
        // The ledger reads every program the machine has, so twice a second is often enough for a meter.
        if (level.getGameTime() % RAM_PUBLISH_TICKS == 0L) {
            ramUsedMb.set(ramLedger().usedMb());
        }
    }

    /** The memory the machine's ledger last said was in use, as its tray meter shows it; 0 before it was told. */
    public int ramUsedMb() {
        return ramUsedMb.get();
    }

    /*
     * While it runs, its Network Anchor Card keeps the chunks round it loaded under its operator's name; the network's
     * log says so once when their quota or the server's budget leaves some of them out.
     */
    private void keepAnchored(final ServerLevel level) {
        final int reach = isRunning() ? ChunkAnchor.reachOf(currentBuild()) : -1;
        final ChunkAnchor.Refusal refused =
                anchor.tick(level, getBlockPos(), MachineOperators.idOf(this).orElse(null), reach);
        if (refused == null) {
            return;
        }
        /*
         * A machine on no network yet has no log to say it in: it is told again once it joins one, and its case's
         * panel shows the quota meanwhile.
         */
        if (networkUuid() == null || nodeUuid() == null) {
            return;
        }
        logEvent(level, EventLevel.WARN, NetworkEvents.ANCHOR_SHORT.with(refused.kept(), refused.wanted()));
        // Its desktop says so too, to whoever is at it.
        final DesktopBalloonPayload balloon = new DesktopBalloonPayload(hostAddress(), ChunkAnchor.CARD.text(),
                (refused.server() ? ChunkAnchor.SERVER_FULL : ChunkAnchor.QUOTA_FULL).with(refused.used(),
                        refused.limit(), RemoteComputerService.typeOf(this)), "");
        for (final ServerPlayer viewer : consoleViewers(level)) {
            PacketDistributor.sendToPlayer(viewer, balloon);
        }
        anchor.told();
    }

    /** The chunks its card's owner has loaded while the card is refused more, or 0, as its case's panel shows. */
    public int anchorShortUsed() {
        return anchorUsedShown.getAsInt();
    }

    /** The most its card's owner may load while the card is refused more, or 0, as its case's panel shows. */
    public int anchorShortLimit() {
        return anchorLimitShown.getAsInt();
    }

    /** The video memory this machine has, in kilobytes, as its players were last told. */
    public long vramTotalKb() {
        return vramTotalKb.get();
    }

    /** What its lit monitors hold of its video memory, in kilobytes, as its players were last told. */
    public long vramMonitorsKb() {
        return vramMonitorsKb.get();
    }

    public void onBroken(final ServerLevel level) {
        attachment.leave(level);
        ControlLinks.release(level, getBlockPos(), this);
    }

    /**
     * Hears the machine come on and go off, keeps its hard drive turning in between, and keeps Soundfoundry going:
     * the song it plays and the songs it is fetching.
     */
    protected void tickSounds(final ServerLevel level) {
        sounds.tick(level);
        gameMusic.tick(level);
        music.tick(level);
        musicDownloads.tick(level);
        programSounds.tick(level);
        // A machine that is off plays nothing, so whatever held its voices has stopped.
        if (!isRunning()) {
            voices.silence(level);
        }
    }

    /** Soundfoundry playing on this machine. */
    public MusicPlayer musicPlayer() {
        return music;
    }

    /** The voices of its sound hardware, and the sounds holding them. */
    public MachineVoices voices() {
        return voices;
    }

    /** What the programs running on it play. */
    public ProgramSounds programSounds() {
        return programSounds;
    }

    /** The songs Soundfoundry is fetching over this machine's network. */
    public MusicDownloads musicDownloads() {
        return musicDownloads;
    }

    /** What its system's sound plays through and where it comes out. */
    public IAudioHost audioHost() {
        return audio;
    }

    /*
     * Its system's own sounds, unless their files were deleted; nothing at all without its sound driver
     * (computers/docs/design/operating-systems.md).
     */
    @Override
    public void systemSound(final ServerLevel level, final SystemSound sound) {
        if (!lacks(SystemTree.Role.AUDIO) && !lacks(SystemTree.Role.SOUND)) {
            audio.play(level, sound);
        }
    }

    @Override
    public void programSound(final ServerLevel level, final ProgramCue sound) {
        if (!lacks(SystemTree.Role.AUDIO)) {
            audio.play(level, sound);
        }
    }

    @Override
    public void bell(final ServerLevel level) {
        audio.bell(level);
    }

    /** How many speakers are linked to it. */
    public int speakerCount() {
        return audio.speakerCount();
    }

    /** Which side of a stereo recording the speaker at {@code speaker} plays for it. */
    public StereoSide speakerSide(final BlockPos speaker) {
        return audio.sideOf(speaker);
    }

    /** The speakers linked to it, in a fixed order. */
    public List<SpeakerBlockEntity> linkedSpeakers() {
        return audio.linkedSpeakers();
    }

    /** Whether a subwoofer stands against one of its Transition satellites, which then play the bass too. */
    public boolean hasSubwoofer() {
        return audio.hasSubwoofer();
    }

    /** Whether its speakers play, by the output its system chose and what is linked. */
    public boolean speakersPlay() {
        return audio.speakersPlay();
    }

    /** Whether its monitors play, by the output its system chose and what is linked. */
    public boolean monitorsPlay() {
        return audio.monitorsPlay();
    }

    /** What plays its system's sound, named for a screen: its sound card, the board's own sound, or the case's. */
    public Text soundHardwareLabel() {
        return audio.hardwareLabel();
    }

    /** Whether its system's sound plays recordings, rather than only the beeps of the speaker in its case. */
    public boolean playsRecordings() {
        return audio.audioDevice().samples();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide()) {
            MachineSoundSources.track(sounds);
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        identities.unloading();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        identities.removed();
        /*
         * The block's onRemove only fires on destruction; a plain chunk unload removes the block entity
         * without it, so without this the node would stay registered in the still-loaded per-level
         * network as a phantom. onBroken is idempotent, so the destruction path running both is safe.
         */
        if (level instanceof ServerLevel serverLevel) {
            onBroken(serverLevel);
            music.removed(serverLevel);
            voices.silence(serverLevel);
        } else if (level != null && level.isClientSide()) {
            MachineSoundSources.untrack(sounds);
        }
    }

    /** Moved with a structure: a system being copied goes on from its reader, which moved with the machine. */
    @Override
    public void moved(final BlockPos was, final BlockMove move) {
        super.moved(was, move);
        final OsInstallJob job = installing();
        if (job != null && job.hasReader()) {
            setInstalling(job.readAt(move.where(BlockPos.of(job.readerPos())).asLong()));
        }
    }

    /** The Σ# programs this machine is running, or the guest's in focus. */
    @Override
    public MachinePrograms programs() {
        final GuestSpaces.Space guest = guests.focused();
        return guest != null ? guest.programs() : host.programs();
    }

    @Override
    public <T> T asGuest(final GuestKey guest, final Supplier<T> body) {
        return guests.within(this, guest, body);
    }

    @Override
    public boolean openGuestConsole(final GuestKey guest, final ServerPlayer viewer, final int window,
                                    final IHostAddress at) {
        return guests.openConsole(this, guest, viewer, window, at);
    }

    @Override
    @Nullable
    public String guestRoot() {
        final GuestSpaces.Space guest = guests.focused();
        return guest == null ? null : guest.root();
    }

    @Override
    public int guestMemoryMb() {
        final GuestSpaces.Space guest = guests.focused();
        return guest == null ? 0 : guest.memoryMb();
    }

    /** What the system a player wrote has said while it runs here (computers/docs/design/player-systems.md). */
    @Override
    public SystemRun systemRun() {
        return systemRun;
    }

    /** A computer a player sits at runs a system a player wrote. */
    @Override
    public boolean runsPlayerSystems() {
        return true;
    }

    /** What the Σ# programs on this machine reach through it, or what the guest's in focus reach. */
    @Override
    public MachineServices services() {
        final GuestSpaces.Space guest = guests.focused();
        return guest != null ? guest.services() : host.services();
    }

    /** The data network as what runs on this machine reads it. */
    @Override
    public NetworkReadService networkService() {
        return host.services().network();
    }

    /**
     * How much of that the network holds, for the programs watching it.
     *
     * <p>Off a network, everything reads as none: a watch on a machine with no cable simply never goes
     * off, which is the truthful answer and not an error.
     */
    public long networkStock(final String item) {
        return host.networkStock(item);
    }

    /**
     * The prompt this machine's shell would show in shell window {@code session}, 0 for its own prompt, a run at a
     * time, in the colours the shell gives it.
     */
    CliLine shellPromptLine(final int session) {
        return host.shellPromptLine(session);
    }

    /**
     * How many instructions this machine's processors are worth in one tick.
     *
     * <p>A machine with no build is worth nothing, which is the honest answer for one whose parts have
     * been taken out from under a running program.
     */
    public int sigmaCredits() {
        return host.credits();
    }

    /**
     * Runs whatever scripts the machine has, or stops them all if it is no longer up.
     *
     * <p>A computer that has been switched off is not running programs, so they are told so and given
     * their chance to say goodbye rather than being left frozen for whenever it comes back on.
     */
    protected void tickSigma() {
        /*
         * The machine's own work comes first and on its own: a computer with no program running still has the
         * jobs it was left with, and the program host has nothing to do on such a machine and says so.
         */
        if (level instanceof ServerLevel world && isRunning() && this instanceof IComputerTerminalHost terminal
                && jobTools.tick(terminal, world, lines -> terminalFeed.tell(world, lines))) {
            setChanged();
        }
        // Each running guest's programs run on their own, each guest in focus while its programs take their turn.
        guests.tick(this);
        final boolean ran = host.tick();
        final List<WireLine> falls = host.falls();
        if (!falls.isEmpty() && level instanceof ServerLevel world) {
            terminalFeed.tell(world, falls);
        }
        if (!ran || !(level instanceof ServerLevel server)) {
            /*
             * A machine whose last program has just ended runs nothing, and still owes whoever watches it the word
             * that the program's windows are gone; without it they would stay on the screen.
             */
            if (level instanceof ServerLevel world && replication.holdsSentWindows()) {
                replication.pushWindows(world);
            }
            return;
        }
        programFeed.push(server);
        replication.pushWindows(server);
        host.hearGateways();
    }

    @Override
    public List<MachineJobs.Job> listedJobs() {
        return jobsInFocus().listed(console());
    }

    @Override
    public boolean stopJob(final int id) {
        final boolean stopped = jobsInFocus().stop(console(), id, level == null ? 0L : level.getGameTime());
        if (stopped) {
            setChanged();
        }
        return stopped;
    }

    /* What its jobs left running, or those of its guest in focus, which has a list and tools of its own. */
    private JobTools jobsInFocus() {
        final GuestSpaces.Space guest = guests.focused();
        return guest == null ? jobTools : guest.jobs();
    }

    /** Says a Gateway linked to this machine has something waiting for its programs. */
    public void gatewayMailWaits() {
        host.gatewayMailWaits();
    }

    /*
     * Provided here (no @Override: this base does not itself declare IComputerTerminalHost) so the
     * computer subclasses that ARE hosts inherit it and satisfy the interface's console() method.
     */
    public ComputerConsoleState console() {
        // A guest in focus has a system of its own, with its own hostname and its own programs installed.
        final GuestSpaces.Space guest = guests.focused();
        if (guest != null) {
            return guest.console();
        }
        return diskConsole.state();
    }

    @Override
    public void setChanged() {
        /*
         * Every mutation of installed software ends in setChanged, so this is the one place that
         * guarantees the disk is current before the player can pull it out. Without it, installing a
         * program and immediately removing the drive would lose the install: the in-memory state is
         * discarded when the slot changes, and the world may not have saved in between.
         */
        diskConsole.flush();
        super.setChanged();
    }

    /**
     * Marks the chunk as needing a save without writing the console back to the system disk. For state that
     * changes every tick and lives outside the console (the progress of running operations), where the console
     * flush would rebuild its whole tag for nothing.
     */
    public void markDirtyOnly() {
        if (level != null) {
            level.blockEntityChanged(getBlockPos());
        }
    }

    // Persistence: each part is declared in the constructor, and the players are sent what each part says

    /**
     * The NBT key the hardware {@link ItemStackHandler} is stored under. Overridable so a subclass with
     * pre-existing saved worlds (the Mainframe, which historically persisted under {@code "Inventory"})
     * can keep its key and load every existing component without data migration.
     */
    protected String hardwareNbtKey() {
        return "Hardware";
    }

    private void saveStudio(final CompoundTag tag, final HolderLookup.Provider registries) {
        final CompoundTag studioTag = new CompoundTag();
        studio.save(studioTag, registries);
        tag.put("Studio", studioTag);
    }

    private void loadStudio(final CompoundTag tag, final HolderLookup.Provider registries) {
        if (tag.contains("Studio")) {
            studio.load(tag.getCompound("Studio"), registries);
        }
    }

    /* A process run for one linked device: two devices of a kind each hold their own memory. */
    private record Hosted(String process, long device) {
    }

    /* A reboot that waits for its last words: who asked for it, at which monitor, and the game tick it is due. */
    private record PendingReboot(UUID player, IHostAddress monitor, long at) {
    }

    /** Where the machine stands on the network: saved whole, and whether it is on one sent to the players. */
    private final class AttachmentPart implements IFieldPart {

        @Override
        public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
            attachment.save(tag);
        }

        @Override
        public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
            attachment.load(tag);
        }

        @Override
        public void writeClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            attachment.saveForClient(tag);
        }

        @Override
        public void readClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            attachment.loadFromClient(tag);
        }
    }

    /** The telephone call it is in, sent to the players while it is up and never saved: the call itself is not. */
    private final class DialUpPart implements IFieldPart {

        private static final String FAR_END = "FarEnd";
        private static final String BPS = "Bps";
        private static final String UP_AT = "UpAt";

        @Override
        public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
        }

        @Override
        public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
        }

        @Override
        public void writeClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            if (!(level instanceof ServerLevel server)) {
                return;
            }
            DialUpCalls.of(server).callOf(worldPosition).filter(DialUpCall::up).ifPresent(call -> {
                tag.putString(FAR_END, DialUpCalls.farName(server, call, worldPosition));
                tag.putInt(BPS, call.model().bitsPerSecond());
                tag.putLong(UP_AT, call.upAt());
            });
        }

        @Override
        public void readClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            clientDialUp = tag.contains(UP_AT) ? new ClientDialUp(tag.getString(FAR_END), tag.getInt(BPS),
                    tag.getLong(UP_AT)) : null;
        }
    }

    /**
     * What the machine sounds like: nothing of it is saved, and a machine read back from a save listens afresh for
     * whether it runs; the players are sent whether its disk is turning and seeking, which they hear.
     */
    private final class SoundsPart implements IFieldPart {

        @Override
        public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
        }

        @Override
        public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
            sounds.loaded();
        }

        @Override
        public void writeClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            sounds.saveForClient(tag);
            gameMusic.saveForClient(tag);
        }

        @Override
        public void readClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            sounds.loadFromClient(tag);
            gameMusic.loadFromClient(tag);
        }
    }
}
