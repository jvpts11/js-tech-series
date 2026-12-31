/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ai.WaferScale;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.backup.BackupArchive;
import dev.jstech.computers.backup.BackupJobs;
import dev.jstech.computers.backup.LossCause;
import dev.jstech.computers.backup.NetworkLosses;
import dev.jstech.computers.backup.TapeDrive;
import dev.jstech.computers.backup.TapeFormat;
import dev.jstech.computers.backup.TapeWork;
import dev.jstech.computers.backup.TapeWorkNbt;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.block.FibreReach;
import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.block.ServerRackPartBlock;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.advancement.MachineOperators;
import dev.jstech.computers.datacenter.RackTraffic;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.MachinePorts;
import dev.jstech.computers.hardware.MachineReadings;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PartFitting;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.PsuTexts;
import dev.jstech.computers.hardware.RamForm;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.hardware.ThermalModel;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.internet.HostIdentities;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.item.BroughtRackUnitItem;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.item.TapeItem;
import dev.jstech.computers.knot.KnotHub;
import dev.jstech.computers.machine.BroughtWork;
import dev.jstech.computers.machine.ComputerEvents;
import dev.jstech.computers.machine.HarborPrograms;
import dev.jstech.computers.machine.MachineJournals;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.machine.StartRefusal;
import dev.jstech.computers.machine.ServiceRunner;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.monitor.VideoMemory;
import dev.jstech.computers.os.FirmwareSettings;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.plant.PlantTexts;
import dev.jstech.computers.plant.RackCoolant;
import dev.jstech.computers.portable.AlertKind;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.crash.MemoryAskPayload;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.SharedGlass;
import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.computers.os.boot.BootLines;
import dev.jstech.computers.os.boot.BootPhases;
import dev.jstech.computers.os.boot.BootRunner;
import dev.jstech.computers.os.boot.BootSequence;
import dev.jstech.computers.os.boot.DiskCheck;
import dev.jstech.computers.os.boot.DiskChecks;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.crash.CrashPage;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.install.OsInstallRunner;
import dev.jstech.computers.os.defrag.DefragRunner;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.LiveMedium;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.os.player.SystemRun;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.SoundfoundryListeners;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.program.job.MachineJobs;
import dev.jstech.computers.rack.CxlLending;
import dev.jstech.computers.rack.IMountableRackUnit;
import dev.jstech.computers.rack.NetworkCabinets;
import dev.jstech.computers.rack.NeverstopFacts;
import dev.jstech.computers.rack.NodeState;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.rack.RackThermals;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.computers.rack.ServerConsoles;
import dev.jstech.computers.rack.ServerSeats;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.Corruption;
import dev.jstech.computers.storage.DataCompression;
import dev.jstech.computers.storage.DiskCorruption;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.storage.StorageVolume;
import dev.jstech.computers.storage.StoreSink;
import dev.jstech.computers.teracoin.LightkeepRunner;
import dev.jstech.computers.teracoin.MinerRunner;
import dev.jstech.computers.teracoin.MiningPool;
import dev.jstech.computers.teracoin.TeracoinNbt;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.grid.GridKind;
import dev.jstech.core.grid.GridMemo;
import dev.jstech.core.jstechseries.network.ClusterNode;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwnerSupport;
import dev.jstech.core.jstechseries.peripheral.PeripheralPorts;
import dev.jstech.core.jstechseries.peripheral.PeripheralReconciler;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.moving.BlockMove;
import dev.jstech.core.persistence.HeldIdentities;
import dev.jstech.core.persistence.IIdentified;
import dev.jstech.core.persistence.IIdentityHolder;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.Arrays;
import java.util.function.BiFunction;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * A block holding network servers: the machinery a Server Rack and a Floor Server share. It is a passive container
 * (network Category A, no UUID of its own) measured in rack units: it offers {@link #CAPACITY_U} of them, a mounted
 * chassis occupies its height in consecutive rows, addressed by the row of its top edge (server slot i = rack-unit row
 * i, and a taller chassis blocks the rows it covers). A Floor Server holds its one server at row 0.
 *
 * <p>The front-panel hotswap slots belong to the HOST, five per rack unit: a mounted chassis
 * cables the slots of the rows it occupies up to its drive budget, and drives stay in
 * their slots when the server itself is pulled, and the next chassis mounted over those rows inherits
 * them. All server-side storage is therefore held by the bay drives (each drive's own disk
 * components), never by the Server item.
 *
 * <p>What a kind of host decides for itself is left to it: its era, the kind of chassis it seats and the cells it
 * stands in.
 */
public abstract class AbstractServerHostBlockEntity extends SyncedBlockEntity
        implements IPeripheralOwnerSupport,
        IOsHost,
        IKernelHost,
        IComputerTerminalHost,
        IWatchedConsole,
        IServerHost,
        IIdentityHolder {

    // the cabinet as one model: what the renderer needs to know about every row

    /** Codes for what a rack unit row holds, as the model names its bones. Row 0 is the bottom U. */
    public static final int UNIT_NONE = 0;
    public static final int UNIT_SERVER_STANDARD = 1;
    public static final int UNIT_SERVER_LEGACY = 2;
    public static final int UNIT_SERVER_VINTAGE = 3;
    public static final int UNIT_STORAGE_2U = 4;
    public static final int UNIT_COMPUTE_2U = 5;
    public static final int UNIT_NODE_2U = 6;
    public static final int UNIT_SERVER_TRANSITION = 7;
    public static final int UNIT_SERVER_ADVANCED = 8;
    public static final int UNIT_NODE_2U_ADVANCED = 9;
    public static final int UNIT_KVM_SWITCH = 10;
    public static final int UNIT_RACK_UPS = 11;
    public static final int UNIT_COOLING_UNIT = 12;
    public static final int UNIT_FIBRE_STANDARD = 13;
    public static final int UNIT_FIBRE_ADVANCED = 14;
    /*
     * The KVM Switches, UPSes and Cooling Units of the other eras, each kind's four in a row from the Vintage's to the
     * Advanced's, skipping the Standard's, which keeps the code above.
     */
    public static final int UNIT_KVM_SWITCH_VINTAGE = 15;
    public static final int UNIT_RACK_UPS_VINTAGE = 19;
    public static final int UNIT_COOLING_UNIT_VINTAGE = 23;
    /* The storage and compute servers of the other eras, four in a row each in the same way. */
    public static final int UNIT_STORAGE_2U_VINTAGE = 27;
    public static final int UNIT_COMPUTE_2U_VINTAGE = 31;
    /* The UPS Battery Expansions and the PDUs, each kind's five in a row from the Vintage's to the Advanced's. */
    public static final int UNIT_UPS_BATTERY_VINTAGE = 35;
    public static final int UNIT_PDU_VINTAGE = 40;
    public static final int UNIT_DRIVE_SHELF = 45;
    /* The Vent Panel, drawn in its rack's colour: five in a row from the Vintage's to the Advanced's, by the rack. */
    public static final int UNIT_VENT_PANEL_VINTAGE = 46;
    /* Quince's qServe, four in a row from the Legacy's to the Advanced's. */
    public static final int UNIT_QSERVE_LEGACY = 51;
    public static final int UNIT_QSERVE_ADVANCED = 54;
    /* The Tape Libraries, five in a row from the Vintage's to the Advanced's. */
    public static final int UNIT_TAPE_LIBRARY_VINTAGE = 55;
    /* The Exa's units, in its titanium rack: its four computers first, then what serves its cabinet. */
    public static final int UNIT_SERVER_EXA = 60;
    public static final int UNIT_STORAGE_2U_EXA = 61;
    public static final int UNIT_COMPUTE_2U_EXA = 62;
    public static final int UNIT_NODE_2U_EXA = 63;
    public static final int UNIT_KVM_SWITCH_EXA = 64;
    public static final int UNIT_RACK_UPS_EXA = 65;
    public static final int UNIT_COOLING_UNIT_EXA = 66;
    public static final int UNIT_FIBRE_EXA = 67;
    public static final int UNIT_UPS_BATTERY_EXA = 68;
    public static final int UNIT_PDU_EXA = 69;
    public static final int UNIT_VENT_PANEL_EXA = 70;
    public static final int UNIT_TAPE_LIBRARY_EXA = 71;
    /* The CXL units of the Exa's racks: the switch and the two pools it lends from. */
    public static final int UNIT_CXL_SWITCH = 72;
    public static final int UNIT_CXL_MEMORY_POOL = 73;
    public static final int UNIT_ACCELERATOR_POOL = 74;
    /*
     * The AI Rack's (computers/docs/design/ai.md), each in the Standard's, the Advanced's and the Exa's version: the AI
     * Server, the GPU Interconnect Switch, the rack's CDU (the Exa's last of all, after the rest), the Power Shelf and
     * the High Compute Switch.
     */
    public static final int UNIT_AI_SERVER_STANDARD = 75;
    public static final int UNIT_AI_SERVER_EXA = 77;
    public static final int UNIT_GPU_SWITCH_STANDARD = 78;
    public static final int UNIT_RACK_CDU_STANDARD = 81;
    public static final int UNIT_RACK_CDU_ADVANCED = 82;
    public static final int UNIT_POWER_SHELF_STANDARD = 83;
    public static final int UNIT_HC_SWITCH_STANDARD = 86;
    public static final int UNIT_RACK_CDU_EXA = 89;
    /* The Cerebrum Systems CS-3, three bays tall, the Advanced's wafer-scale engine. */
    public static final int UNIT_CEREBRUM_CS3 = 90;
    /** The most a Tape Library's drive keeps queued for the Backup Service, the one at the drive among them. */
    public static final int MOST_TAPE_WORK = 8;
    /* Where what waits at the Tape Libraries' drives is saved, a list for each row that has any. */
    private static final String TAPE_WORK = "TapeWork";
    /* Where a server's Mining Pool rides on its item. */
    private static final String MINING_POOL_TAG = "MiningPool";
    /** The kind a server's automatic hostname is made of: srv- and six characters of its node. */
    private static final String SERVER_KIND = "server";
    /*
     * What a system keeps its hostname under in its server's session (ComputerConsoleState), and what the hostname of
     * the server in a row goes to the client under, the row after it.
     */
    private static final String HOSTNAME = "Hostname";
    /* Where what a player's system said while it ran rides on its server's item. */
    private static final String PLAYER_SYSTEM_TAG = "PlayerSystem";
    /** What a Mining Pool's card reads: its miners (0 for no pool), hashrate, fee, blocks and last block's age. */
    public static final int POOL_MINERS = 0;
    public static final int POOL_HASHRATE = 1;
    public static final int POOL_FEE = 2;
    public static final int POOL_BLOCKS = 3;
    public static final int POOL_LAST_MINUTES = 4;
    private static final int POOL_FIGURES = 5;
    /** What a server's card reads of its CXL loans: a switch is mounted, its own memory, pooled, and its reserve. */
    public static final int CXL_SWITCH = 0;
    public static final int CXL_OWN_MB = 1;
    public static final int CXL_POOLED_MB = 2;
    public static final int CXL_POOLED_CARDS = 3;
    public static final int CXL_RESERVE_MB = 4;
    public static final int CXL_RESERVE_CARDS = 5;
    /* How each of those figures is read, in their order. */
    private static final List<ICxlReading> CXL_READINGS = List.of(
            (host, row) -> 1L,
            AbstractServerHostBlockEntity::ownMemoryMb,
            (host, row) -> host.cxl.pooledMb(row),
            (host, row) -> host.cxl.pooledCards(row).size(),
            (host, row) -> host.cxl.reserveOf(row).mb(),
            (host, row) -> host.cxl.reserveOf(row).cards());
    private static final int CXL_FIGURES = CXL_READINGS.size();
    /*
     * The 1U server's face of each era, and the supercomputer node's, which only the Standard, the Advanced and the
     * Exa make.
     */
    private static final EraTable<Integer> SERVER_FACES = EraTable.ofFive(UNIT_SERVER_VINTAGE, UNIT_SERVER_LEGACY,
            UNIT_SERVER_TRANSITION, UNIT_SERVER_STANDARD, UNIT_SERVER_ADVANCED).from(HardwareEra.EXA, UNIT_SERVER_EXA);
    private static final EraTable<Integer> NODE_FACES = EraTable.ofFive(UNIT_NODE_2U, UNIT_NODE_2U, UNIT_NODE_2U,
            UNIT_NODE_2U, UNIT_NODE_2U_ADVANCED).from(HardwareEra.EXA, UNIT_NODE_2U_EXA);
    /* The Fibre Optic Interface's face of each reach. */
    private static final Map<FibreReach, Integer> FIBRE_FACES = Map.of(FibreReach.NONE, UNIT_FIBRE_STANDARD,
            FibreReach.STANDARD, UNIT_FIBRE_STANDARD, FibreReach.ADVANCED, UNIT_FIBRE_ADVANCED, FibreReach.EXA,
            UNIT_FIBRE_EXA);

    /** The model bone names, indexed by unit code. */
    public static final String[] UNIT_BONES = {"", "server_1u_standard", "server_1u_legacy", "server_1u_vintage",
            "storage_2u", "compute_2u", "node_2u", "server_1u_transition", "server_1u_advanced", "node_2u_advanced",
            "kvm_switch", "rack_ups", "cooling_unit", "fibre_interface_standard", "fibre_interface_advanced",
            "kvm_switch_vintage", "kvm_switch_legacy", "kvm_switch_transition", "kvm_switch_advanced",
            "rack_ups_vintage", "rack_ups_legacy", "rack_ups_transition", "rack_ups_advanced",
            "cooling_unit_vintage", "cooling_unit_legacy", "cooling_unit_transition", "cooling_unit_advanced",
            "storage_2u_vintage", "storage_2u_legacy", "storage_2u_transition", "storage_2u_advanced",
            "compute_2u_vintage", "compute_2u_legacy", "compute_2u_transition", "compute_2u_advanced",
            "ups_battery_vintage", "ups_battery_legacy", "ups_battery_transition", "ups_battery_standard",
            "ups_battery_advanced", "pdu_vintage", "pdu_legacy", "pdu_transition", "pdu_standard", "pdu_advanced",
            "drive_shelf", "vent_panel_vintage", "vent_panel_legacy", "vent_panel_transition", "vent_panel_standard",
            "vent_panel_advanced", "qserve_legacy", "qserve_transition", "qserve_standard", "qserve_advanced",
            "tape_library_vintage", "tape_library_legacy", "tape_library_transition", "tape_library_standard",
            "tape_library_advanced", "server_1u_exa", "storage_2u_exa", "compute_2u_exa", "node_2u_exa",
            "kvm_switch_exa", "rack_ups_exa", "cooling_unit_exa", "fibre_interface_exa", "ups_battery_exa", "pdu_exa",
            "vent_panel_exa", "tape_library_exa", "cxl_switch", "cxl_memory_pool", "accelerator_pool",
            "ai_server_standard", "ai_server_advanced", "ai_server_exa", "gpu_switch_standard", "gpu_switch_advanced",
            "gpu_switch_exa", "cdu_standard", "cdu_advanced", "power_shelf_standard", "power_shelf_advanced",
            "power_shelf_exa", "hc_switch_standard", "hc_switch_advanced", "hc_switch_exa", "cdu_exa", "cs3_advanced"};

    /*
     * What the client copy knows about the cabinet: it holds no inventory, so the server sends the unit
     * code of every row, the bay power mask and the service panel state with each block update.
     */
    private final byte[] clientUnits = new byte[CAPACITY_U];
    /* The hostname set in each server's system, as the cabinet last told those who see it; empty where none is. */
    private final String[] clientHostnames = new String[CAPACITY_U];
    private int clientBayPowerOff;
    private boolean clientServicePanelOff;

    /** Supercomputer Rack only: the livery panel taken off, showing the nodes in the cavity. */
    private boolean servicePanelOff;

    /** What row {@code slot} holds, as a unit code, on either side. */
    public int unitCodeAt(final int slot) {
        if (level != null && level.isClientSide()) {
            return slot >= 0 && slot < CAPACITY_U ? clientUnits[slot] : UNIT_NONE;
        }
        final ItemStack stack = servers.getStackInSlot(slot);
        if (stack.isEmpty()) {
            return UNIT_NONE;
        }
        final RackChassis chassis = ServerItem.chassisOf(stack);
        if (chassis != null) {
            // A chassis is drawn as the face it names, in its era's version: an era after the Advanced has its own.
            return switch (chassis.look()) {
                case SERVER -> SERVER_FACES.get(chassis.era());
                case NODE -> NODE_FACES.get(chassis.era());
                case STORAGE -> exaOr(chassis.era(), UNIT_STORAGE_2U_EXA,
                        eraUnit(UNIT_STORAGE_2U, UNIT_STORAGE_2U_VINTAGE, chassis.era()));
                case COMPUTE -> exaOr(chassis.era(), UNIT_COMPUTE_2U_EXA,
                        eraUnit(UNIT_COMPUTE_2U, UNIT_COMPUTE_2U_VINTAGE, chassis.era()));
                case QSERVE -> Math.max(UNIT_QSERVE_LEGACY,
                        UNIT_QSERVE_LEGACY - 1 + HardwareEra.partsIndex(chassis.era()));
                case AI -> aiUnit(UNIT_AI_SERVER_STANDARD, chassis.era());
            };
        }
        if (!(stack.getItem() instanceof RackUnitItem unit)) {
            return UNIT_NONE;
        }
        // Each kind in its era's version, the Exa's its own.
        final Era era = unit.era();
        return switch (unit.face()) {
            case BROUGHT -> UNIT_NONE;
            case KVM_SWITCH -> exaOr(era, UNIT_KVM_SWITCH_EXA, eraUnit(UNIT_KVM_SWITCH, UNIT_KVM_SWITCH_VINTAGE, era));
            case RACK_UPS -> exaOr(era, UNIT_RACK_UPS_EXA, eraUnit(UNIT_RACK_UPS, UNIT_RACK_UPS_VINTAGE, era));
            case COOLING_UNIT -> exaOr(era, UNIT_COOLING_UNIT_EXA,
                    eraUnit(UNIT_COOLING_UNIT, UNIT_COOLING_UNIT_VINTAGE, era));
            case FIBRE_INTERFACE -> FIBRE_FACES.get(RackUnitItem.fibreReachOf(stack));
            case UPS_BATTERY -> exaOr(era, UNIT_UPS_BATTERY_EXA,
                    UNIT_UPS_BATTERY_VINTAGE + HardwareEra.partsIndex(era));
            case PDU -> exaOr(era, UNIT_PDU_EXA, UNIT_PDU_VINTAGE + HardwareEra.partsIndex(era));
            case DRIVE_SHELF -> UNIT_DRIVE_SHELF;
            case VENT_PANEL -> exaOr(hostEra(), UNIT_VENT_PANEL_EXA,
                    UNIT_VENT_PANEL_VINTAGE + HardwareEra.partsIndex(hostEra()));
            case TAPE_LIBRARY -> exaOr(era, UNIT_TAPE_LIBRARY_EXA,
                    UNIT_TAPE_LIBRARY_VINTAGE + HardwareEra.partsIndex(era));
            case CXL_SWITCH -> UNIT_CXL_SWITCH;
            case CXL_MEMORY_POOL -> UNIT_CXL_MEMORY_POOL;
            case ACCELERATOR_POOL -> UNIT_ACCELERATOR_POOL;
            case GPU_SWITCH -> aiUnit(UNIT_GPU_SWITCH_STANDARD, era);
            case POWER_SHELF -> aiUnit(UNIT_POWER_SHELF_STANDARD, era);
            case HC_SWITCH -> aiUnit(UNIT_HC_SWITCH_STANDARD, era);
            case RACK_CDU -> era.isAtLeast(HardwareEra.EXA) ? UNIT_RACK_CDU_EXA
                    : era.isAtLeast(HardwareEra.ADVANCED) ? UNIT_RACK_CDU_ADVANCED : UNIT_RACK_CDU_STANDARD;
            case CEREBRUM_CS3 -> UNIT_CEREBRUM_CS3;
        };
    }

    /** An AI unit's code in its era's version: the Standard's, the Advanced's or the Exa's, {@code base} on. */
    private static int aiUnit(final int base, final Era era) {
        if (era.isAtLeast(HardwareEra.EXA)) {
            return base + 2;
        }
        return era.isAtLeast(HardwareEra.ADVANCED) ? base + 1 : base;
    }

    /** Whether a unit code is a supercomputer node, of any era: the rows whose chassis bands light. */
    public static boolean isNodeUnit(final int unitCode) {
        return unitCode == UNIT_NODE_2U || unitCode == UNIT_NODE_2U_ADVANCED || unitCode == UNIT_NODE_2U_EXA;
    }

    /** Whether a unit code is a computer's, rather than a unit's that serves the cabinet. */
    public static boolean isComputerUnit(final int unitCode) {
        return unitCode > UNIT_NONE && unitCode <= UNIT_NODE_2U_ADVANCED
                || unitCode >= UNIT_STORAGE_2U_VINTAGE && unitCode < UNIT_UPS_BATTERY_VINTAGE
                || unitCode >= UNIT_QSERVE_LEGACY && unitCode <= UNIT_QSERVE_ADVANCED
                || unitCode >= UNIT_SERVER_EXA && unitCode <= UNIT_NODE_2U_EXA
                || unitCode >= UNIT_AI_SERVER_STANDARD && unitCode <= UNIT_AI_SERVER_EXA;
    }

    /** Whether the bay at {@code slot} is switched on, on either side. */
    public boolean bayLit(final int slot) {
        if (level != null && level.isClientSide()) {
            return (clientBayPowerOff & (1 << slot)) == 0;
        }
        return bayPowerOn(slot);
    }

    /** Whether any seated machine's bay is on: what spins the roof fans and lights the bar. */
    public boolean anyBayOn() {
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            if (isComputerUnit(unitCodeAt(slot)) && bayLit(slot)) {
                return true;
            }
        }
        return false;
    }

    /** Whether any computer at all is seated (the bar glows amber for "seated but dark"). */
    public boolean anyComputerSeated() {
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            if (isComputerUnit(unitCodeAt(slot))) {
                return true;
            }
        }
        return false;
    }

    public boolean servicePanelOff() {
        return level != null && level.isClientSide() ? clientServicePanelOff : servicePanelOff;
    }

    /** Takes the supercomputer's livery panel off or puts it back; a server rack has none. */
    public void toggleServicePanel() {
        if (rackType() != RackChassis.RackType.SUPERCOMPUTER) {
            return;
        }
        servicePanelOff = !servicePanelOff;
        setChanged();
        syncVisuals();
    }

    /** Sends the row contents, the bay power and the panel state to watching clients, at the end of the tick. */
    public void syncVisuals() {
        fields().syncToClients();
    }

    /** Runs {@code emptying} without a sound: the rack is being emptied because its block is going. */
    public void quietly(final Runnable emptying) {
        quiet = true;
        try {
            emptying.run();
        } finally {
            quiet = false;
        }
    }

    /* A unit went into a rack unit or came out of it, which its rails are heard doing. */
    private void railsMoved(final int slot, final boolean full) {
        if (slot < 0 || slot >= seated.length || seated[slot] == full) {
            return;
        }
        seated[slot] = full;
        if (!quiet && level instanceof ServerLevel server) {
            Audio.at(server, worldPosition, full ? ComputingSounds.RACK_SLIDE_IN : ComputingSounds.RACK_SLIDE_OUT);
        }
    }

    /** The whole footprint: the renderer draws the host from this block alone. */
    public AABB renderBox() {
        final BlockState state = getBlockState();
        if (!state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            return new AABB(worldPosition);
        }
        AABB box = new AABB(worldPosition);
        for (final BlockPos part : footprint(worldPosition, state.getValue(HorizontalDirectionalBlock.FACING))) {
            box = box.minmax(new AABB(part));
        }
        return box;
    }

    public static final int CAPACITY_U = 8;
    /*
     * What an AI Rack's Power Shelf gives each AI Server through its busbar: redundant units that size themselves to
     * what the server draws, as a rack's shelf of supplies does, so no server's own supply is too small for its cards.
     */
    private static final PsuSpec SHELF_SUPPLY = RackUnitItem.SHELF_SUPPLY;

    private final RackLayout layout = new RackLayout(CAPACITY_U);

    /** The drives of a bay treated as one volume: the arrays, what a pull costs, and the rebuilds. */
    private final RackArrays arrays = new RackArrays(this, CAPACITY_U);

    /** Which rack units hold something, so that only a unit going in or coming out is heard on its rails. */
    private final boolean[] seated = new boolean[CAPACITY_U];
    /** Whether the rack is being emptied because it is coming down, which its rails do not sound. */
    private boolean quiet;
    /* Whether drives are moving between the bays and a machine's item, or are written over where they stand. */
    private boolean drivesMoving;
    /** Whether the cabinet's rear cable (or fabric uplink) sits on a network; set once each server tick. */
    private boolean linked;
    /*
     * The network the cabinet's rear cable sits on, set once each server tick: what a machine that just went dark, and
     * so left the network, is still told of under.
     */
    @Nullable
    private NetworkUuid cableNetwork;
    /* The network it is listed under among the cabinets wired to one ({@link NetworkCabinets}), or null. */
    @Nullable
    private NetworkUuid listedOn;

    // Values the rack's screen shows, worked out on the server and mirrored to the client while it is open.
    private final DerivedInt linkedShown = fields().derived("Linked", () -> linked).toMenu();
    // Qualified with "this." because bayPowerOff is declared later in the file; a plain name would not compile.
    private final DerivedInt bayPowerShown = fields().derived("BayPower", () -> ~this.bayPowerOff & 0xFF).toMenu();
    private final DerivedInt throttleShown = fields().derived("Throttle", this::thermalThrottlePercent).toMenu();
    private final DerivedInt temperatureShown = fields().derived("RackTemp", () -> thermal().celsius()).toMenu();
    private final DerivedInt coolingShown = fields().derived("Cooling", this::liquidCooledWatts).toMenu();
    private final DerivedInt coolingAskedShown = fields().derived("CoolingAsked",
            () -> liquidCooled() ? this.coolant.askedWatts() : 0).toMenu();
    /** Rebuild progress in permille, one handle per unit, filled in the constructor. */
    private final DerivedInt[] rebuildShown = new DerivedInt[CAPACITY_U];
    /* The drive of each Tape Library, by the row it is topped at: what it winds and what it does there. */
    private final TapeDrive[] tapeDrives = new TapeDrive[CAPACITY_U];
    private final DerivedInt[] tapeDriveShown = new DerivedInt[CAPACITY_U];
    /* What the card of a server running the Mining Pool reads, by figure and by the row it is topped at. */
    private final DerivedInt[][] poolShown = new DerivedInt[POOL_FIGURES][CAPACITY_U];
    private final DerivedInt[][] cxlShown = new DerivedInt[CXL_FIGURES][CAPACITY_U];
    private final DerivedInt[][] neverstopShown = new DerivedInt[NeverstopPair.FIGURES][CAPACITY_U];
    /* How each node of a supercomputer stands, by the row it is topped at: why one is not online, in its tooltip. */
    private final DerivedInt[] nodeStateShown = new DerivedInt[CAPACITY_U];
    /*
     * What the Backup Service queued at each Tape Library's drive, by the row it is topped at, the first at the drive.
     * The count spares the tick a look. A save's queues wait as they were read until the first tick, which reads them
     * with the world's backups at hand; null once it has.
     */
    private final List<ArrayDeque<TapeWork>> tapeQueues = new ArrayList<>();
    private int tapeJobs;
    @Nullable
    private CompoundTag savedTapeWork;
    /** The row a linked monitor shows, plus one so that nothing shown travels as 0: what the unit card's KVM line reads. */
    private final DerivedInt screenShown = fields().derived("Screen", () -> soleComputerSlot() + 1).toMenu();
    /** Which of its servers and its drives are their own, and not copies of another's, by the world's book. */
    private final HeldIdentities<AbstractServerHostBlockEntity> identities = new HeldIdentities<>(this);

    private final ItemStackHandler servers = new ItemStackHandler(CAPACITY_U) {
        @Override
        public boolean isItemValid(final int slot, final ItemStack stack) {
            /*
             * Servers and rack equipment (KVM, UPS, cooling) bid for the same rack units, but a
             * computer only mounts in the cabinet its chassis belongs to.
             */
            final IMountableRackUnit unit =
                    IMountableRackUnit.of(stack);
            if (unit == null || !acceptsChassis(stack)) {
                return false;
            }
            return layout.canPlace(slot, unit.heightU(), mountedUnitsExcept(slot));
        }

        @Override
        public int getSlotLimit(final int slot) {
            return 1; // each Server is unique
        }

        @Override
        public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
            if (!simulate && amount > 0) {
                machineLeaves(slot);
            }
            return super.extractItem(slot, amount, simulate);
        }

        /* A machine swapped for another, or for nothing, leaves as one pulled out does, whatever the hand's gesture. */
        @Override
        public void setStackInSlot(final int slot, final ItemStack stack) {
            if (getStackInSlot(slot) != stack) {
                machineLeaves(slot);
            }
            super.setStackInSlot(slot, stack);
        }

        @Override
        protected void onLoad() {
            for (int i = 0; i < Math.min(getSlots(), seated.length); i++) {
                seated[i] = !getStackInSlot(i).isEmpty();
            }
        }

        @Override
        protected void onContentsChanged(final int slot) {
            identities.changed();
            unpackDrives(slot);
            railsMoved(slot, !getStackInSlot(slot).isEmpty());
            /*
             * A freshly mounted (or swapped) machine runs POST on its next session; whatever
             * console state the old occupant left in memory dies with the swap.
             */
            unitStates.remove(slot);
            // A Power Shelf seated or taken out changes how every AI Server of the rack is fed.
            Arrays.fill(buildCached, false);
            mountedCache = null;
            memory.unitsChanged();
            /*
             * A machine mounted with a failed supply sits dark, its switch off, until the supply is replaced; one
             * mounted in a cabinet still too hot from a trip, until it has cooled and the switch is thrown.
             */
            if (supplyFailed(slot) || !getStackInSlot(slot).isEmpty() && !heat.mayStart()) {
                bayPowerOff |= 1 << slot;
            }
            markStorageChanged(slot);
            // A drive shelf mounted or taken away right under a server changes that server's bays, so its storage.
            for (final RackLayout.Unit unit : mountedUnits()) {
                if (unit.role() == RackLayout.Role.COMPUTER && unit.topU() + unit.heightU() == slot) {
                    markStorageChanged(unit.topU());
                }
            }
            setChanged();
            updateBayVisuals();
            syncDisplayEra(); // a swapped machine can be of another era than the one it replaced
            updateFibrePort();
        }
    };

    /* One figure a server's card reads of its CXL loans, for the server topped at a row of {@code host}. */
    @FunctionalInterface
    private interface ICxlReading {
        long read(AbstractServerHostBlockEntity host, int row);
    }

    /**
     * The transient software state of the machine mounted at one rack-unit row: its console (loaded
     * from and flushed back to the Server item, so it persists with the item per the design), the
     * POST flag, and the firmware's preferred boot drive. Recreated on every mount.
     */
    private static final class UnitState {
        final ComputerConsoleState console =
                new ComputerConsoleState();
        /*
         * Where this machine is on its way up. A machine in a rack is a machine: it tests itself, it stops at
         * its boot manager and its system takes time to come up, all of it on its own clocks, whether or not
         * the monitor is showing this bay.
         */
        final BootPhases phases = new BootPhases();
        /** What its system does when it runs short, by the rule of that system, as on any computer. */
        final MachineKernel kernel = new MachineKernel(phases);
        /** What a system a player wrote has said while it runs here, as on any computer. */
        final SystemRun systemRun = new SystemRun();
        int bootDiskSlot = -1;
        /** What a maker's firmware keeps of this machine besides that order. */
        FirmwareSettings firmwareSettings = FirmwareSettings.NEW;
        /** The desktop this machine booted into, fixed at POST so later package changes wait for a reboot. */
        @Nullable
        ResourceLocation bootedDesktopId;
        /** The windows open on this machine's desktop; machine state that goes with the Server item. */
        final List<OpenWindow> openWindows = new ArrayList<>();
        /*
         * What this machine's own services are keeping. They ride on the Server item with everything else,
         * so pulling a server out of a rack takes its conversations and its source history with it, which
         * is what makes a service belong to a machine rather than to the network it happens to be on.
         */
        final MessengerBook messenger = new MessengerBook();
        final KnotHub knot = new KnotHub();
        final BackupJobs backups = new BackupJobs();
        /* The Mining Pool this machine runs: its settings, its round's work and the blocks it found. */
        final MiningPool miningPool = new MiningPool();
        /* The computers streaming from this machine's Soundfoundry Server; held only while they listen. */
        final SoundfoundryListeners listeners = new SoundfoundryListeners();
        /** Which of that desktop's workspaces is up, which goes wherever the windows it sorts go. */
        int desktopWorkspace;
        /** A guided installer that wrote the system but is still waiting for its reboot. */
        int pendingInstallSlot = IOsHost.NO_PENDING_INSTALL;
        /*
         * A system being copied onto this machine's drives right now, and the installer it belongs to. Kept per
         * bay and flushed onto the Server item with the rest of its session: a machine in a rack is a machine,
         * and its copy has to survive a save and go on with nobody watching, like any other's.
         */
        @Nullable
        OsInstallJob installing;
        @Nullable
        InstallerFlow installer;
        /** The installer's answers, waiting for a level to build it back from after a reload. */
        @Nullable
        CompoundTag installerMemo;
        /** The recipe drafts the Pattern Studio edits on this machine; ride on the Server item like the windows. */
        final PatternWorkbench studio =
                new PatternWorkbench();
        /*
         * The Σ# programs this machine runs and what they reach through it, as on any computer; run with the rack
         * addressing this machine, and saved on the Server item with the rest of its run.
         */
        final ProgramHost host;
        /** What the jobs left with this machine are at, those put in the background and those on its schedule. */
        final JobTools jobs = new JobTools();
        /** Its virtual machines and zones, each with its own programs, services and files. */
        final GuestSpaces guests = new GuestSpaces();
        /** Its programs as the Server item saved them, read back once the machine is in the rack's list. */
        @Nullable
        CompoundTag programsMemo;

        UnitState(final ProgramHost host) {
            this.host = host;
            // A machine that has just been mounted has never tested itself, so it owes one before anything else.
            phases.setNeedsPost(true);
        }

        /** Lets go of what {@code program} was keeping on this machine; false when it keeps nothing of its own. */
        boolean forget(final ResourceLocation program) {
            if (Programs.MESSENGER_SERVICE.equals(program)) {
                messenger.clear();
                return true;
            }
            if (Programs.KNOT_HUB.equals(program)) {
                knot.clear();
                return true;
            }
            if (Programs.BACKUP_SERVICE.equals(program)) {
                backups.clear();
                return true;
            }
            if (Programs.MINING_POOL.equals(program)) {
                miningPool.clear();
                return true;
            }
            return false;
        }
    }

    private final Map<Integer, UnitState> unitStates = new HashMap<>();

    /** Who is at the rack's glass, and what keeps each server's terminal moving. */
    private final RackTerminals terminals = new RackTerminals(this);
    /** The fans of the servers running in it. */
    private final RackSounds sounds = new RackSounds(this);

    @Override
    public void consoleOpenedBy(final ServerPlayer viewer) {
        terminals.opened(viewer);
    }

    @Override
    public void consoleClosedBy(final ServerPlayer viewer) {
        terminals.closed(viewer);
    }

    private UnitState unitState(final int slot) {
        final UnitState unit = unitStates.computeIfAbsent(slot, s -> {
            final UnitState state = new UnitState(new ProgramHost(this));
            // A hostname, guest or zone changed is the cabinet's network's to know, for the index of its computers.
            state.console.watchIdentity(() -> {
                HostIdentities.changed(networkUuid());
                if (level instanceof ServerLevel) {
                    fields().syncToClients(); // the rack's window shows it beside the name the player gave
                }
            });
            state.console.watchPrograms((program, installed) -> ComputerEvents.program(unitHost(s), program,
                    installed));
            final ItemStack stack = servers.getStackInSlot(s);
            final CompoundTag saved = ServerConsoles.of(stack);
            if (saved != null) {
                state.console.load(saved);
                // One name for the server and its system: the server's own wins, and a system that carries a
                // name gives it to a server that has none.
                if (!ServerItem.customName(stack).isEmpty()) {
                    state.console.setComputerName(ServerItem.customName(stack));
                } else if (!state.console.computerName().isEmpty()) {
                    ServerItem.setCustomName(stack, state.console.computerName());
                }
                // Absent keys mean a machine that was never brought up, which still needs POST.
                state.phases.setNeedsPost(!saved.contains("NeedsPost") || saved.getBoolean("NeedsPost"));
                state.bootDiskSlot = saved.contains("BootDiskSlot") ? saved.getInt("BootDiskSlot") : -1;
                state.firmwareSettings = FirmwareSettings.load(saved);
                if (saved.getBoolean("AtFirmware")) {
                    // Left at its firmware's setup, it had started nothing: it stands there again.
                    state.phases.standAtFirmware();
                }
                state.bootedDesktopId = saved.contains("BootedDesktop")
                        ? ResourceLocation.tryParse(saved.getString("BootedDesktop")) : null;
                state.openWindows.addAll(OpenWindow.loadAll(
                        saved.getList("OpenWindows", Tag.TAG_COMPOUND)));
                state.desktopWorkspace = WorkspaceSet.clampIndex(saved.getInt("DesktopWorkspace"));
                state.pendingInstallSlot = saved.contains("PendingInstall") ? saved.getInt("PendingInstall")
                        : IOsHost.NO_PENDING_INSTALL;
                if (saved.contains("Installing")) {
                    final CompoundTag copying = saved.getCompound("Installing");
                    state.installing = new OsInstallJob(
                            copying.getString("Os"), copying.getInt("Slot"), copying.getLong("Reader"),
                            copying.contains("ReaderBay") ? copying.getInt("ReaderBay") : MediaVolume.MEDIUM,
                            copying.getInt("Total"), copying.getInt("Left"));
                    if (copying.getBoolean("Found")) {
                        state.installing.markFound();
                    }
                    // One saved before a copy marked its disk marks it as it goes on.
                    if (copying.getBoolean("Aimed")) {
                        state.installing.aim();
                    }
                }
                state.installerMemo = saved.contains("Installer") ? saved.getCompound("Installer") : null;
                MessengerNbt.load(saved, state.messenger,
                        state.console.isInstalled(Programs.MESSENGER_SERVICE.toString()));
                KnotNbt.load(saved, state.knot);
                state.backups.load(saved);
                if (saved.contains(MINING_POOL_TAG)) {
                    TeracoinNbt.load(state.miningPool, saved.getCompound(MINING_POOL_TAG));
                }
                state.kernel.load(saved);
                state.systemRun.load(saved.getCompound(PLAYER_SYSTEM_TAG));
                if (saved.contains("Studio") && getLevel() != null) {
                    state.studio.load(saved.getCompound("Studio"), getLevel().registryAccess());
                }
                state.programsMemo = saved;
            }
            return state;
        });
        /*
         * Its programs are read back only now that the machine is in the list: a program is bound to what it reaches
         * through the rack as it is read, and the rack finds that through this machine's state.
         */
        if (unit.programsMemo != null) {
            final CompoundTag saved = unit.programsMemo;
            unit.programsMemo = null;
            asUnit(slot, () -> {
                unit.host.load(saved);
                unit.jobs.load(saved);
                unit.guests.load(saved, this);
                return null;
            });
        }
        return unit;
    }

    @Override
    @Nullable
    public PatternWorkbench studio() {
        final int slot = soleComputerSlot();
        return slot < 0 ? null : unitState(slot).studio;
    }

    /** The console of the machine mounted at {@code slot}, or null when that row holds none. */
    @Nullable
    public ComputerConsoleState consoleOf(final int slot) {
        if (slot < 0 || slot >= CAPACITY_U
                || !(servers.getStackInSlot(slot).getItem() instanceof ServerItem)) {
            return null;
        }
        return unitState(slot).console;
    }

    /**
     * The name of the machine mounted at {@code slot}, one name wherever it is shown: the one its system was given,
     * as its own desktop shows it, else the one on the server; empty for a machine nobody named.
     */
    public String unitName(final int slot) {
        final ComputerConsoleState console = consoleOf(slot);
        if (console != null && !console.computerName().isEmpty()) {
            return console.computerName();
        }
        return ServerItem.customName(servers.getStackInSlot(slot));
    }

    /**
     * The hostname of the server mounted at {@code slot}, as every computer has one
     * (computers/docs/design/internet.md): the one set in its system, else srv- and six characters of its node; empty
     * for a slot with no server yet a node.
     */
    @Override
    public String hostnameOf(final int slot) {
        if (slot < 0 || slot >= CAPACITY_U) {
            return "";
        }
        final ComputerConsoleState console = consoleOf(slot);
        if (console != null && !console.chosenHostname().isEmpty()) {
            return console.chosenHostname();
        }
        final UUID node = ServerItem.nodeUuid(servers.getStackInSlot(slot));
        return node == null ? "" : Hostnames.auto(SERVER_KIND, node);
    }

    /**
     * The hostname set in the system of the server at {@code slot}, or empty where none was: on a client, as the
     * cabinet last told those who see it.
     */
    public String chosenHostnameAt(final int slot) {
        if (slot < 0 || slot >= CAPACITY_U) {
            return "";
        }
        if (level != null && level.isClientSide()) {
            return clientHostnames[slot] == null ? "" : clientHostnames[slot];
        }
        final ItemStack server = servers.getStackInSlot(slot);
        if (!(server.getItem() instanceof ServerItem)) {
            return "";
        }
        final UnitState unit = unitStates.get(slot);
        if (unit != null) {
            return unit.console.chosenHostname();
        }
        // Off the session it keeps: telling who sees the cabinet its name brings up no machine nobody has asked for.
        final CompoundTag saved = ServerConsoles.of(server);
        return saved == null ? "" : saved.getString(HOSTNAME);
    }

    /**
     * Whether the machine at {@code slot} runs the given server service. Services are what give a
     * server its role: the hardware decides what it can do, the software decides what it does.
     */
    public boolean hasService(final int slot, final ResourceLocation program) {
        final ComputerConsoleState console = consoleOf(slot);
        return console != null && console.isInstalled(program.toString());
    }

    /**
     * Whether the machine at {@code slot} runs the given service and it is still up: one its kernel ended for memory
     * in this run, or a signal stopped, does nothing until the machine starts over, installed or not.
     */
    public boolean serviceUp(final int slot, final ResourceLocation program) {
        return hasService(slot, program) && !unitState(slot).kernel.serviceEnded(program);
    }

    /** Whether the machine at {@code slot} is switched on and its hardware can run at all. */
    public boolean unitRunning(final int slot) {
        return slot >= 0 && slot < CAPACITY_U && asUnit(slot, this::isRunning);
    }

    /** Whether the machine at {@code slot} runs and has started its system, past its firmware and its loader. */
    boolean unitSystemUp(final int slot) {
        return unitRunning(slot) && asUnit(slot, () -> installedOsId() != null && !booting() && !atBootMenu());
    }

    /**
     * The row of the first machine in this rack that is running {@code program}, or {@code -1}.
     *
     * <p>A service only answers on a machine that is up: a server somebody switched off is as good as one
     * that never had the software, which is the whole reason the service lives on a machine rather than on
     * the network.
     */
    public int serviceSlot(final ResourceLocation program) {
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            if (serviceUp(slot, program) && unitRunning(slot)) {
                return slot;
            }
        }
        return -1;
    }

    /** What the machine at {@code slot} keeps for the Messenger, or null when that row holds no machine. */
    @Nullable
    public MessengerBook messengerAt(final int slot) {
        return consoleOf(slot) == null ? null : unitState(slot).messenger;
    }

    /** The Mining Pool the machine at {@code slot} runs, or null when that row holds no machine. */
    @Nullable
    public MiningPool miningPoolAt(final int slot) {
        return consoleOf(slot) == null ? null : unitState(slot).miningPool;
    }

    /** The backup jobs the machine at {@code slot} keeps, or null when that row holds no machine. */
    @Nullable
    public BackupJobs backupsAt(final int slot) {
        return consoleOf(slot) == null ? null : unitState(slot).backups;
    }

    /** The repositories the machine at {@code slot} is keeping, or null when that row holds no machine. */
    @Nullable
    public KnotHub knotAt(final int slot) {
        return consoleOf(slot) == null ? null : unitState(slot).knot;
    }

    /** The computers listening to the machine at {@code slot}, or null when that row holds no machine. */
    @Nullable
    public SoundfoundryListeners listenersAt(final int slot) {
        return consoleOf(slot) == null ? null : unitState(slot).listeners;
    }

    /* A Soundfoundry Server holds a stream open for every computer listening to it. */
    @Override
    public int serviceLoadMb(final ProgramSpec service) {
        final int slot = soleComputerSlot();
        final SoundfoundryListeners listeners = listenersAt(slot);
        return listeners != null && level != null && Programs.SOUNDFOUNDRY_SERVER.equals(service.id())
                ? listeners.ramMb(level.getGameTime()) : 0;
    }

    /** Writes what the machine at {@code slot} holds back onto its item, after a service changed it. */
    public void flushServices(final int slot) {
        flushConsole(slot);
        setChanged();
    }

    /**
     * The machine at {@code slot} was changed where it stands, its parts or its name: as one taken out and put back,
     * its programs end, its session is written onto its item, and it is read afresh, its build and its bays with it.
     */
    protected void reseat(final int slot) {
        final UnitState state = unitStates.get(slot);
        if (state != null) {
            state.jobs.clear();
            state.host.programs().stopAll();
            state.guests.clear();
            // Its name is the item's, given or taken off there: the one its system kept would come back with it.
            state.console.setComputerName(ServerItem.customName(servers.getStackInSlot(slot)));
        }
        flushConsole(slot);
        servers.setStackInSlot(slot, servers.getStackInSlot(slot));
    }

    /**
     * The machine at {@code slot} loses its power for good where it stands: the programs it runs end and its session is
     * written onto its item. Its drives stay in their bays.
     */
    protected void writeLastSession(final int slot) {
        final UnitState state = unitStates.get(slot);
        if (state != null) {
            state.host.programs().stopAll();
        }
        flushConsole(slot);
    }

    /** Lets go of whatever the service taken off the machine at {@code slot} was keeping. */
    public void serviceUninstalled(final int slot, final ResourceLocation program) {
        // Every other service keeps nothing of its own, so there is nothing to write back for it.
        if (consoleOf(slot) != null && unitState(slot).forget(program)) {
            flushServices(slot);
        }
    }

    @Override
    public void serviceUninstalled(final ResourceLocation program) {
        serviceUninstalled(soleComputerSlot(), program);
    }

    /** Writes the in-memory console of the unit at {@code slot} back as its Server item's session (ServerConsoles). */
    private void flushConsole(final int slot) {
        final UnitState state = unitStates.get(slot);
        final ItemStack stack = servers.getStackInSlot(slot);
        if (state == null || !(stack.getItem() instanceof ServerItem)) {
            return;
        }
        final CompoundTag tag = new CompoundTag();
        state.console.save(tag);
        /*
         * A machine that is already up must still be up after a reload. Keeping the POST flag only in
         * memory made every server re-run POST when the world came back, as if it had been switched off.
         */
        tag.putBoolean("NeedsPost", state.phases.needsPost());
        tag.putInt("BootDiskSlot", state.bootDiskSlot);
        state.firmwareSettings.save(tag);
        tag.putBoolean("AtFirmware", state.phases.atFirmware());
        if (state.bootedDesktopId != null) {
            tag.putString("BootedDesktop", state.bootedDesktopId.toString());
        }
        if (!state.openWindows.isEmpty()) {
            tag.put("OpenWindows",
                    OpenWindow.saveAll(state.openWindows));
        }
        if (state.desktopWorkspace != 0) {
            tag.putInt("DesktopWorkspace", state.desktopWorkspace);
        }
        if (state.pendingInstallSlot != IOsHost.NO_PENDING_INSTALL) {
            tag.putInt("PendingInstall", state.pendingInstallSlot);
        }
        if (state.installing != null) {
            final CompoundTag copying = new CompoundTag();
            copying.putString("Os", state.installing.osId());
            copying.putInt("Slot", state.installing.targetSlot());
            copying.putLong("Reader", state.installing.readerPos());
            if (state.installing.readerBay() != MediaVolume.MEDIUM) {
                copying.putInt("ReaderBay", state.installing.readerBay());
            }
            copying.putInt("Total", state.installing.ticksTotal());
            copying.putInt("Left", state.installing.ticksLeft());
            if (state.installing.found()) {
                copying.putBoolean("Found", true);
            }
            if (state.installing.aimed()) {
                copying.putBoolean("Aimed", true);
            }
            tag.put("Installing", copying);
        }
        final CompoundTag pages = installerPages(state);
        if (pages != null) {
            tag.put("Installer", pages);
        }
        MessengerNbt.save(tag, state.messenger, hasService(slot, Programs.MESSENGER_SERVICE));
        KnotNbt.save(tag, state.knot);
        state.backups.save(tag);
        if (hasService(slot, Programs.MINING_POOL)) {
            tag.put(MINING_POOL_TAG, TeracoinNbt.save(state.miningPool));
        }
        state.kernel.save(tag);
        final CompoundTag playerSystem = new CompoundTag();
        state.systemRun.save(playerSystem);
        tag.put(PLAYER_SYSTEM_TAG, playerSystem);
        state.host.save(tag);
        state.jobs.save(tag);
        state.guests.save(tag);
        if (getLevel() != null) {
            final CompoundTag studioTag = new CompoundTag();
            state.studio.save(studioTag, getLevel().registryAccess());
            tag.put("Studio", studioTag);
        }
        ServerConsoles.write(stack, tag);
    }

    private static List<String> programsOf(final List<OpenWindow> windows) {
        return windows.stream().map(OpenWindow::key).toList();
    }

    private void flushConsoles() {
        for (final int slot : unitStates.keySet()) {
            flushConsole(slot);
        }
    }

    /*
     * A run of the machine at {@code slot} is over, by a restart, a power cut or a crash: its windows close, it leaves
     * the workspace it was on, a finished installer stops waiting for it, its kernel forgets what it ended, and every
     * program it was running ends, as on any machine. Its terminal's lines are that run's too, so the next one comes up
     * with none of them.
     */
    private void endRun(final int slot) {
        final UnitState state = unitState(slot);
        MachineJournals.ended(state.console, level);
        state.console.newSession();
        state.openWindows.clear();
        state.desktopWorkspace = 0;
        state.pendingInstallSlot = IOsHost.NO_PENDING_INSTALL;
        state.kernel.runEnded();
        state.jobs.clear();
        state.host.programs().stopAll();
        state.guests.clear();
    }

    /*
     * Runs {@code body} on the kernel of the machine the monitor shows, or the one a caller is addressing, with every
     * call it makes back into the rack pinned to that machine; {@code none} when there is no machine or no server side.
     */
    private <T> T onKernel(final T none, final BiFunction<MachineKernel, ServerLevel, T> body) {
        final int slot = soleComputerSlot();
        if (slot < 0 || !(level instanceof ServerLevel server)) {
            return none;
        }
        return asUnit(slot, () -> body.apply(unitState(slot).kernel, server));
    }

    /** The rack's CXL lending: who of its servers borrows which of its pools' modules and cards. */
    private final RackCxl cxl = new RackCxl(this);
    /** The rack's Neverstop pair: its first two NS16200, run as one. */
    private final NeverstopPair neverstop = new NeverstopPair(this);
    // Five hotswap slots per rack unit, owned by the rack: index = uRow * SLOTS_PER_U + column.
    private final ItemStackHandler frontSlots = new ItemStackHandler(CAPACITY_U * RackLayout.SLOTS_PER_U) {
        @Override
        public boolean isItemValid(final int slot, final ItemStack stack) {
            /*
             * Each front slot takes only what its role cables: a drive in a drive bay, a tape of the library's era in a
             * Tape Library's slot, nothing in a blocked one.
             */
            return switch (roleOfFrontSlot(slot)) {
                case DRIVE -> fitsBay(stack);
                case TAPE -> fitsTapeSlot(slot, stack);
                case MODULE -> fitsPoolModule(stack);
                case CARD -> fitsPoolCard(stack);
                case MEDIA -> fitsMediaSlot(stack);
                case BLOCKED_NO_UNIT, BLOCKED_BUDGET -> false;
            };
        }

        @Override
        public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
            if (!simulate && amount > 0) {
                driveLeaves(slot, ItemStack.EMPTY);
            }
            return super.extractItem(slot, amount, simulate);
        }

        /* A drive swapped for another, or for nothing, leaves its array as one pulled out does. */
        @Override
        public void setStackInSlot(final int slot, final ItemStack stack) {
            if (getStackInSlot(slot) != stack) {
                driveLeaves(slot, stack);
            }
            super.setStackInSlot(slot, stack);
        }

        /*
         * Pulling a member out of an array is the moment the array's promise is tested: a redundant array keeps its
         * data (and hands back a blank drive), a stripe dies. A software array of the server's own keeps it too.
         */
        private void driveLeaves(final int slot, final ItemStack coming) {
            if (!drivesMoving && level != null && !level.isClientSide()
                    && DriveVolumes.isDisk(getStackInSlot(slot))) {
                final RackLayout.Unit unit = RackLayout.ownerOfRow(slot / RackLayout.SLOTS_PER_U, mountedUnits());
                if (unit != null) {
                    MdArrays.diskLeaves(unitHost(unit.topU()), getStackInSlot(slot), coming);
                }
                arrays.onMemberRemoved(slot);
            }
        }

        @Override
        public int getSlotLimit(final int slot) {
            return 1; // one drive per hotswap slot
        }

        @Override
        protected void onContentsChanged(final int slot) {
            identities.changed();
            /*
             * Storage lives on the drives, so a hotswap is a storage change of the owning unit: the row's own, or the
             * server a drive shelf extends.
             */
            final RackLayout.Unit unit = RackLayout.ownerOfRow(slot / RackLayout.SLOTS_PER_U, mountedUnits());
            final int top = unit != null ? unit.topU() : slot / RackLayout.SLOTS_PER_U;
            markStorageChanged(top);
            // A replacement drive completing a degraded array starts the rebuild.
            arrays.maybeStartRebuild(top);
            // A pool's card or module is part of the build of whichever server borrows it, by what it is now.
            Arrays.fill(buildCached, false);
            setChanged();
        }
    };

    /*
     * The machine at {@code slot} is about to leave its row, by whatever gesture took it: the programs it runs end, as
     * it loses its power, its running session is written onto its item, and its drives go in it. The client's copy of
     * the rack only follows what the server says of its slots.
     */
    private void machineLeaves(final int slot) {
        final ItemStack stack = servers.getStackInSlot(slot);
        if (stack.isEmpty() || level == null || level.isClientSide()) {
            return;
        }
        writeLastSession(slot);
        packDrives(slot, stack);
    }

    /*
     * A machine's drives go with it (computers/docs/design/servers-and-racks.md): the drives of the bays its own rows
     * cable, in their order, are written into {@code stack}, the machine at {@code slot} leaving, and its bays are
     * emptied without the array's pulled-member test, since the array leaves whole with its controller. A shelf's
     * bays are the shelf's and stay. So does what stands in the bay of a drive the machine still carries, which was
     * there before it came and never was its own, and whatever is no drive.
     */
    private void packDrives(final int slot, final ItemStack stack) {
        final List<Integer> bays = ownBays(slot, stack);
        if (bays.isEmpty()) {
            return;
        }
        final ItemContainerContents carried = stack.getOrDefault(ComputingComponents.SERVER_DRIVES.get(),
                ItemContainerContents.EMPTY);
        final List<ItemStack> drives = new ArrayList<>(bays.size());
        boolean any = false;
        for (int i = 0; i < Math.max(bays.size(), carried.getSlots()); i++) {
            final ItemStack kept = i < carried.getSlots() ? carried.getStackInSlot(i) : ItemStack.EMPTY;
            final ItemStack seated = i < bays.size() ? frontSlots.getStackInSlot(bays.get(i)) : ItemStack.EMPTY;
            if (!kept.isEmpty() || !DriveVolumes.isDisk(seated)) {
                drives.add(kept.copy());
                any |= !kept.isEmpty();
                continue;
            }
            drives.add(seated.copy());
            any = true;
            final int bay = bays.get(i);
            reseating(() -> frontSlots.setStackInSlot(bay, ItemStack.EMPTY));
        }
        if (any) {
            stack.set(ComputingComponents.SERVER_DRIVES.get(), ItemContainerContents.fromItems(drives));
        }
    }

    /** Moves drives between the bays and what they are kept in, which no array takes for a member pulled out of it. */
    protected void reseating(final Runnable moving) {
        final boolean was = drivesMoving;
        drivesMoving = true;
        try {
            moving.run();
        } finally {
            drivesMoving = was;
        }
    }

    /*
     * A machine mounted with drives in its item puts them back into its own bays, in their order; a drive whose bay is
     * taken stays in the item, so nothing is lost.
     */
    private void unpackDrives(final int slot) {
        final ItemStack stack = servers.getStackInSlot(slot);
        final ItemContainerContents carried = stack.get(ComputingComponents.SERVER_DRIVES.get());
        if (carried == null || level != null && level.isClientSide()) {
            return;
        }
        final List<Integer> bays = ownBays(slot, stack);
        final List<ItemStack> left = new ArrayList<>();
        boolean any = false;
        for (int i = 0; i < carried.getSlots(); i++) {
            final ItemStack drive = carried.getStackInSlot(i).copy();
            if (!drive.isEmpty() && i < bays.size() && frontSlots.getStackInSlot(bays.get(i)).isEmpty()) {
                frontSlots.setStackInSlot(bays.get(i), drive);
                left.add(ItemStack.EMPTY);
            } else {
                left.add(drive);
                any |= !drive.isEmpty();
            }
        }
        if (any) {
            stack.set(ComputingComponents.SERVER_DRIVES.get(), ItemContainerContents.fromItems(left));
        } else {
            stack.remove(ComputingComponents.SERVER_DRIVES.get());
        }
    }

    /* The front slots a computer topped at {@code slot} cables of its own, in order; none for anything else. */
    static List<Integer> ownBays(final int slot, final ItemStack stack) {
        final RackChassis chassis = ServerItem.chassisOf(stack);
        if (chassis == null) {
            return List.of();
        }
        final List<Integer> bays = new ArrayList<>();
        final int rows = Math.min(chassis.heightU(), CAPACITY_U - slot);
        for (int ordinal = 0; ordinal < Math.min(ServerItem.ownBays(chassis), rows * RackLayout.SLOTS_PER_U);
                ordinal++) {
            bays.add((slot + ordinal / RackLayout.SLOTS_PER_U) * RackLayout.SLOTS_PER_U
                    + ordinal % RackLayout.SLOTS_PER_U);
        }
        return bays;
    }

    /*
     * A Fibre Optic Interface mounted here opens the cabinet's back to the fibre, the newest one mounted as far as it
     * reaches; the last one out shuts it.
     */
    private void updateFibrePort() {
        if (level == null || level.isClientSide() || !(getBlockState().getBlock() instanceof ServerRackBlock block)) {
            return;
        }
        FibreReach reach = ownFibre();
        for (int slot = 0; slot < servers.getSlots(); slot++) {
            final FibreReach unit = RackUnitItem.fibreReachOf(servers.getStackInSlot(slot));
            if (unit.compareTo(reach) > 0) {
                reach = unit;
            }
        }
        block.setFibre(level, worldPosition, reach);
    }

    /*
     * The code of a unit of {@code era}: the Standard's own, or its era's among the other four kept in a row, the
     * Vintage's first; an era after the Advanced is drawn as the Advanced.
     */
    /* The Exa's own unit code for a unit of the Exa or after, {@code before} for one of an earlier era. */
    private static int exaOr(final Era era, final int exa, final int before) {
        return era.isAtLeast(HardwareEra.EXA) ? exa : before;
    }

    private static int eraUnit(final int standard, final int vintage, final Era era) {
        final int index = HardwareEra.partsIndex(era);
        final int standardIndex = HardwareEra.seriesIndex(HardwareEra.STANDARD);
        if (index == standardIndex) {
            return standard;
        }
        return vintage + (index < standardIndex ? index : index - 1);
    }

    private void updateBayVisuals() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        final BlockState self = getBlockState();
        if (!(self.getBlock() instanceof ServerRackBlock)) {
            return;
        }
        final Direction facing = self.getValue(
                HorizontalDirectionalBlock.FACING);
        /*
         * The cabinet model still shows 4 visual bays over 8 rack units: bay b lights up when
         * either of its two rows carries part of a mounted unit.
         */
        final List<RackLayout.Unit> mounted = mountedUnits();
        for (int h = 0; h < 2; h++) {
            for (int w = 0; w < 2; w++) {
                final int bay = h * 2 + w;
                final boolean occupied = RackLayout.unitAt(bay * 2, mounted) != null
                        || RackLayout.unitAt(bay * 2 + 1, mounted) != null;
                final int bits = occupied ? 3 : 0;
                final BlockPos bayPos = ServerRackStructure
                        .bayBlockPos(worldPosition, facing, w, h);
                final BlockState bayState = serverLevel.getBlockState(bayPos);
                final boolean isRackBlock = bayState.getBlock()
                        instanceof ServerRackBlock
                        || bayState.getBlock()
                        instanceof ServerRackPartBlock;
                if (isRackBlock && bayState.getValue(
                        ServerRackBlock.BAYS) != bits) {
                    serverLevel.setBlock(bayPos, bayState.setValue(
                            ServerRackBlock.BAYS, bits),
                            Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    private final long[] storageModCounts = new long[CAPACITY_U];

    /*
     * Each mounted machine's build, parsed from its item once per mount instead of on every tick: the
     * tick, the thermal load and the port count all read it, and a rack of eight was re-parsing eight
     * hardware inventories twenty times a second.
     */
    private final ComputerBuild[] buildCache =
            new ComputerBuild[CAPACITY_U];
    private final boolean[] buildCached = new boolean[CAPACITY_U];

    /*
     * The units mounted in the cabinet, worked out when one goes in or out rather than every time they are
     * asked for. Nearly every question about a bay walks them (which front slot is whose drive, which disk a
     * machine starts from), and the tick asks those for every unit several times over, so building them afresh
     * on each ask made a rack of eight allocate dozens of lists a tick. Null while they need working out.
     */
    @Nullable
    private List<RackLayout.Unit> mountedCache;
    /* What else it keeps of its units between one change and the next. */
    private final RackMemory memory = new RackMemory();
    /* The data wires that reach its back, looked for again only when a cable of the data grid changes. */
    private final GridMemo<Set<Long>> wiring = new GridMemo<>(GridKind.DATA, worldPosition.asLong());

    /*
     * The bay capacity each unit registers, kept until its storage mod count moves (a drive or the machine
     * itself went in or out): the tick asks for it for every unit, every tick, and computing it walks the
     * chassis, the mounted units and the whole front panel. The room a drive had then, in hundredths, goes with it: 0
     * where nothing was worked out yet.
     */
    private final long[] bayItemsCache = new long[CAPACITY_U];
    private final long[] bayItemsMod = new long[CAPACITY_U];
    private final int[] bayItemsRoom = new int[CAPACITY_U];

    /** The build of the machine mounted at {@code slot} (null for none, or an invalid one), parsed once per mount. */
    @Nullable
    ComputerBuild buildAt(final int slot) {
        if (!buildCached[slot]) {
            final ComputerBuild own = ServerItem.build(servers.getStackInSlot(slot));
            // The cards the rack's Accelerator Pools lend it over CXL stand behind the switch, beside its own.
            final ComputerBuild lent = own == null ? null : own.withCardsBehindSwitch(pooledCardSpecs(slot));
            buildCache[slot] = lent != null && shelfFed(slot) ? lent.withSupply(SHELF_SUPPLY) : lent;
            buildCached[slot] = true;
        }
        return buildCache[slot];
    }

    /* The specs of the cards lent to the server in {@code slot} over CXL. */
    private List<IExpansionCardSpec> pooledCardSpecs(final int slot) {
        final List<IExpansionCardSpec> out = new ArrayList<>();
        for (final ItemStack stack : cxl.pooledCards(slot)) {
            final IExpansionCardSpec card = HardwareRegistry.card(stack);
            if (card != null) {
                out.add(card);
            }
        }
        return out;
    }

    /**
     * What the server in that bay adds up to, or null when the bay holds no server.
     *
     * <p>Worked out once and kept until the bay's parts change, so whoever needs a mounted machine's measures
     * asks the cabinet rather than building it again from the item.
     */
    @Nullable
    public ComputerBuild buildIn(final int slot) {
        return slot >= 0 && slot < CAPACITY_U ? buildAt(slot) : null;
    }

    public void markStorageChanged(final int slot) {
        if (slot >= 0 && slot < storageModCounts.length) {
            storageModCounts[slot]++;
        }
    }

    /**
     * Corrupts {@code share} of every drive the machine in {@code slot} claimed, its items and its system files, each
     * drive when {@code chance} draws it (computers/docs/design/storage.md). Returns how many drives were hit.
     */
    public int corruptBay(final int slot, final double share, final double chance, final RandomSource random) {
        int hit = 0;
        final List<ItemStack> drives = claimedDriveStacks(slot);
        for (int index = 0; index < drives.size(); index++) {
            final ItemStack drive = drives.get(index);
            if (random.nextDouble() >= chance) {
                continue;
            }
            // A drive that dies takes everything on it, sound or corrupted, and the network writes that down.
            final StorageVolume volume = DriveVolumes.peek(drive);
            final Map<StorageKey, Long> held = new HashMap<>(volume.items());
            volume.corrupted().forEach((key, count) -> held.merge(key, count, Long::sum));
            final boolean alive = !volume.dead();
            // A drive the server's own software array has a copy of loses nothing the other one has room for.
            final MdArrays.Copied copied =
                    alive ? MdArrays.copied(unitHost(slot), drive) : MdArrays.Copied.NONE;
            if (DiskCorruption.corrupt(drive, share, null, true, random)) {
                hit++;
                if (alive && volume.dead() && level instanceof ServerLevel server) {
                    final int disk = index + 1;
                    final Map<StorageKey, Long> lost = copied.isEmpty() ? held
                            : MdArrays.outlive(unitHost(slot), drive, copied);
                    asUnit(slot, () -> {
                        NetworkLosses.lost(server, this, lost, LossCause.DEAD_DISK, disk);
                        return null;
                    });
                }
            }
        }
        if (hit > 0) {
            markStorageChanged(slot);
            setChanged();
        }
        return hit;
    }

    public long storageModCount(final int slot) {
        return slot >= 0 && slot < storageModCounts.length ? storageModCounts[slot] : 0L;
    }

    private final Map<UUID, NetworkUuid> registered = new HashMap<>();

    // Per-bay power, stored inverted (bit set = switched OFF) so a fresh rack powers every bay on.
    private int bayPowerOff;
    /* The tick each bay's server has been up since, zero for one that is not: its uptime in the Network Manager. */
    private final long[] bayUpSince = new long[CAPACITY_U];
    /*
     * What the cabinet draws from the grid for the machines in its powered bays, each through its own supply. Its
     * store changes every tick, so it only marks the block for saving and wakes no neighbour.
     */
    private final ComputerEnergy energy = new ComputerEnergy(this::energyChanged);
    /* When each bay's power supply is next due to wear while its machine runs. */
    private final PsuWearing.Clock[] psuClocks = new PsuWearing.Clock[CAPACITY_U];
    /* When the Power Shelf is next due to wear while any AI Server it feeds runs. */
    private final PsuWearing.Clock shelfClock = new PsuWearing.Clock();
    /* The battery of the rack's UPS. */
    private final UpsBattery ups = new UpsBattery();
    /* How hot the cabinet is: one temperature for every machine in it (computers/docs/design/temperature.md). */
    private final ComputerHeat heat = new ComputerHeat();
    /* A Supercomputer or AI rack's liquid cooling: cold water in at one top port, hot water out at the other. */
    private final RackCoolant coolant = new RackCoolant();
    /* What the HBW Interface at the end of a compute cabinet's fabric told it: the network, and its nodes' slots. */
    private final RackFabric fabric = new RackFabric();
    /*
     * Whether an AI Server drove the rack's CS-3s this tick, and whether one did the tick before: what their wafers
     * draw and shed is read from the last whole tick, whichever order the work and the cabinet tick in.
     */
    private boolean waferWorking;
    private boolean waferWorked;
    /* The chunks round the cabinet its servers' Network Anchor Cards keep loaded while they run. */
    private final ChunkAnchor anchor = new ChunkAnchor();
    /* What its servers moved for the network since its section's router last read it. */
    private final RackTraffic traffic = new RackTraffic();

    /**
     * Says the server whose unit tops at {@code slot} worked {@code share} of what it can this tick, as its programs
     * say of themselves (computers/docs/design/temperature.md): the most said in a tick is how hard it works.
     */
    public void reportLoad(final int slot, final double share) {
        if (slot >= 0 && slot < CAPACITY_U) {
            unitState(slot).host.load().report(share);
        }
    }

    /** How hard the server whose unit tops at {@code slot} worked its last tick, in whole percent. */
    public int loadPercent(final int slot) {
        final UnitState unit = slot >= 0 && slot < CAPACITY_U ? unitStates.get(slot) : null;
        return unit == null ? 0 : unit.host.load().percent();
    }

    /** Whether the bay whose unit tops at {@code slot} has its power switch on. */
    public boolean bayPowerOn(final int slot) {
        return slot >= 0 && slot < CAPACITY_U && (bayPowerOff & (1 << slot)) == 0;
    }

    /** Flips the power switch of the bay at {@code slot}; a powered-off machine POSTs on power-up. */
    public void toggleBayPower(final int slot) {
        if (slot < 0 || slot >= CAPACITY_U) {
            return;
        }
        /*
         * A machine the cabinet has no energy for, whose supply has failed, or in a cabinet still too hot from a trip,
         * does not start: the switch is thrown and nothing comes up.
         */
        if (startRefusal(slot) != null) {
            return;
        }
        bayPowerOff ^= 1 << slot;
        /*
         * The bay switch is this machine's power button, so it does to the phases what a power button does:
         * whatever was under way stops, and a machine coming on owes a self-test before anything else.
         */
        unitState(slot).phases.powered(bayPowerOn(slot));
        MachineJournals.goodbye(unitHost(slot), false);
        /*
         * Off or a cold start, no desktop survives; writing the self-test flag directly here had let it skip
         * the clearing setNeedsPost does.
         */
        endRun(slot);
        flushConsole(slot);
        setChanged();
        bayPowerSwitched(slot);
    }

    @Override
    @Nullable
    public Text startRefusal(final int slot) {
        final ComputerBuild build = buildAt(slot);
        if (bayPowerOn(slot) || build == null || !build.isPowered()) {
            return null;
        }
        if (supplyFailed(slot)) {
            return shelfFed(slot) ? StartRefusal.shelf() : StartRefusal.supply(GameText.of(
                    ServerItem.psu(servers.getStackInSlot(slot)).getHoverName()));
        }
        if (!heat.mayStart()) {
            return StartRefusal.heat();
        }
        final double line = ComputerEnergy.lineWatts(build.powerDraw(), build.psu());
        return startsOn(drawnWatts() + line) ? null : StartRefusal.energy(line);
    }

    /**
     * Throws the power switch of the bay at {@code slot} to {@code on}, as its PDU does for the network; answers
     * whether the bay is now as asked, which a machine the cabinet has no energy for, or whose supply failed, does not
     * come to.
     */
    public boolean setBayPower(final int slot, final boolean on) {
        if (bayPowerOn(slot) != on) {
            toggleBayPower(slot);
        }
        return bayPowerOn(slot) == on;
    }

    /*
     * Whether the cabinet has a tick of {@code watts} for its machines: in its store, or from its UPS's battery, which
     * starts a machine in an outage as the line would, while it has more than a tenth and carries the lot.
     */
    private boolean startsOn(final double watts) {
        if (energy.canRun(watts)) {
            return true;
        }
        final UpsRating rating = upsRating();
        return rating != null && ups.mode() == UpsReading.Mode.ON_BATTERY && !rating.bypassedBy(watts)
                && !rating.shutsDownAt(ups.charge());
    }

    /** Whether a PDU is mounted, which lays the bays' power open to the network's language. */
    public boolean hasPdu() {
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            if (RackUnitItem.is(servers.getStackInSlot(slot), RackUnitItem.Kind.PDU)) {
                return true;
            }
        }
        return false;
    }

    protected AbstractServerHostBlockEntity(final BlockEntityType<?> type, final BlockPos pos,
                                            final BlockState state) {
        super(type, pos, state);
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            psuClocks[slot] = new PsuWearing.Clock();
        }
        fields().part("Rack", IFieldPart.of(this::saveRack, this::loadRack)).save();
        fields().part("Energy", energy.store()).save();
        fields().part("Heat", IFieldPart.of((tag, registries) -> heat.save(tag),
                (tag, registries) -> heat.load(tag))).save();
        fields().part("Coolant", IFieldPart.of(coolant::save, coolant::load)).save();
        fields().part("Neverstop", IFieldPart.of((tag, registries) -> neverstop.save(tag),
                (tag, registries) -> neverstop.load(tag))).save();
        fields().part(TAPE_WORK, IFieldPart.of((tag, registries) -> tag.put(TAPE_WORK, tapeWorkSaved()),
                (tag, registries) -> savedTapeWork = tag.getCompound(TAPE_WORK))).save();
        fields().part("Cabinet", new CabinetPart()).toClient();
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            final int row = slot;
            rebuildShown[slot] = fields().derived("Rebuild" + row, () -> raidRebuildPermille(row)).toMenu();
            tapeDrives[slot] = new TapeDrive();
            tapeDriveShown[slot] = fields().derived("TapeDrive" + row, () -> tapeDrives[row].state().id())
                    .toMenu();
            tapeQueues.add(new ArrayDeque<>());
            for (int figure = 0; figure < POOL_FIGURES; figure++) {
                final int which = figure;
                poolShown[figure][slot] = fields().derived("Pool" + which + "_" + row, () -> poolFigure(row, which))
                        .toMenu();
            }
            for (int figure = 0; figure < CXL_FIGURES; figure++) {
                final int which = figure;
                cxlShown[figure][slot] = fields().derived("Cxl" + which + "_" + row, () -> cxlFigure(row, which))
                        .toMenu();
            }
            for (int figure = 0; figure < NeverstopPair.FIGURES; figure++) {
                final int which = figure;
                neverstopShown[figure][slot] = fields().derived("Pair" + which + "_" + row,
                        () -> neverstop.figure(row, which, level == null ? 0L : level.getGameTime())).toMenu();
            }
            nodeStateShown[slot] = fields().derived("Node" + row, () -> level == null ? NodeState.NONE.id()
                    : fabric.stateOf(this, row, level.getGameTime()).id()).toMenu();
        }
    }

    /**
     * What the card of the Neverstop server topped at {@code row} reads of its pair: its partner's rack unit (0 for
     * none), how the pair stands (0 for no Neverstop server, else its state's place from 1), the last failover's day
     * (0 for none) and minute, and the rack unit of the server that went down then.
     */
    public int neverstopShown(final int row, final int figure) {
        return row >= 0 && row < CAPACITY_U && figure >= 0 && figure < NeverstopPair.FIGURES
                ? neverstopShown[figure][row].getAsInt() : 0;
    }

    /** How the server topped at {@code row} stands with its Neverstop partner, when it is a Neverstop server. */
    public Optional<NeverstopFacts> neverstopFacts(final int row) {
        return row < 0 || row >= CAPACITY_U ? Optional.empty()
                : neverstop.factsOf(row, level == null ? 0L : level.getGameTime());
    }

    @Override
    public Optional<NeverstopFacts> neverstop() {
        return neverstopFacts(soleComputerSlot());
    }

    /**
     * What the card of the server topped at {@code row} reads of its Mining Pool: one of the {@code POOL_} figures, 0
     * for every one when it runs no pool. The miners and the last block's minutes count from 1, so 0 says none.
     */
    public int poolShown(final int row, final int figure) {
        return row >= 0 && row < CAPACITY_U && figure >= 0 && figure < POOL_FIGURES
                ? poolShown[figure][row].getAsInt() : 0;
    }

    /**
     * What the card of the server topped at {@code row} reads of its CXL loans: one of the {@code CXL_} figures, in
     * megabytes for memory; 0 for every one in a rack with no CXL Switch.
     */
    public int cxlShown(final int row, final int figure) {
        return row >= 0 && row < CAPACITY_U && figure >= 0 && figure < CXL_FIGURES
                ? cxlShown[figure][row].getAsInt() : 0;
    }

    private int cxlFigure(final int row, final int figure) {
        if (!cxl.hasSwitch()) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, CXL_READINGS.get(figure).read(this, row));
    }

    /* The own memory of the server topped at {@code row}, in megabytes; none for a row with no server. */
    private long ownMemoryMb(final int row) {
        final ComputerBuild build = buildAt(row);
        return build == null ? 0L : build.ramBuffer() * RamLedger.MB_PER_BUFFER_ITEM;
    }

    private int poolFigure(final int row, final int figure) {
        final MiningPool pool = miningPoolAt(row);
        if (pool == null || level == null || !serviceUp(row, Programs.MINING_POOL) || !unitRunning(row)) {
            return 0;
        }
        final long now = level.getGameTime();
        return switch (figure) {
            case POOL_MINERS -> pool.members(now).size() + 1;
            case POOL_HASHRATE -> (int) Math.min(Integer.MAX_VALUE, pool.hashrate(now));
            case POOL_FEE -> pool.feePermille();
            case POOL_BLOCKS -> pool.foundCount();
            default -> pool.found().isEmpty() ? 0
                    : (int) Math.min(Integer.MAX_VALUE - 1, (now - pool.found().get(0).tick()) / 1_200L) + 1;
        };
    }

    /** The work at the drive of the Tape Library topped at {@code row}, or null when it has none. */
    @Nullable
    public TapeWork tapeWork(final int row) {
        return row >= 0 && row < CAPACITY_U ? tapeQueues.get(row).peekFirst() : null;
    }

    /** Everything queued at the drive of the Tape Library topped at {@code row}, the one at the drive first. */
    public List<TapeWork> tapeQueue(final int row) {
        return row >= 0 && row < CAPACITY_U ? List.copyOf(tapeQueues.get(row)) : List.of();
    }

    /** Queues {@code work} at the drive of the Tape Library topped at {@code row}; false when its queue is full. */
    public boolean queueTapeWork(final int row, final TapeWork work) {
        if (row < 0 || row >= CAPACITY_U || tapeQueues.get(row).size() >= MOST_TAPE_WORK) {
            return false;
        }
        tapeQueues.get(row).addLast(work);
        tapeJobs++;
        setChanged();
        return true;
    }

    /**
     * Puts {@code next} at the drive of the Tape Library topped at {@code row} in place of the work there: the next
     * part of a backup spanning tapes, which goes on before anything queued behind it.
     */
    public void continueTapeWork(final int row, final TapeWork next) {
        if (row >= 0 && row < CAPACITY_U && tapeQueues.get(row).pollFirst() != null) {
            tapeQueues.get(row).addFirst(next);
            setChanged();
        }
    }

    /** Lets the work at the drive of the Tape Library topped at {@code row} go, done or cut short. */
    public void tapeWorkDone(final int row) {
        if (row >= 0 && row < CAPACITY_U && tapeQueues.get(row).pollFirst() != null) {
            tapeJobs--;
            setChanged();
        }
    }

    /* The queues as they are saved, by the row each library is topped at. */
    private CompoundTag tapeWorkSaved() {
        if (savedTapeWork != null) {
            return savedTapeWork;
        }
        final CompoundTag tag = new CompoundTag();
        for (int row = 0; tapeJobs > 0 && row < CAPACITY_U; row++) {
            if (!tapeQueues.get(row).isEmpty()) {
                tag.put(Integer.toString(row), TapeWorkNbt.save(tapeQueues.get(row)));
            }
        }
        return tag;
    }

    /* Reads the queues a save left, now that the world's backups can be asked for: each drive takes its first again. */
    private void readTapeWork(final ServerLevel level, final CompoundTag saved) {
        savedTapeWork = null;
        tapeJobs = 0;
        for (int row = 0; row < CAPACITY_U; row++) {
            final ArrayDeque<TapeWork> queue = tapeQueues.get(row);
            queue.clear();
            final ListTag waiting = saved.getList(Integer.toString(row), Tag.TAG_COMPOUND);
            if (!waiting.isEmpty()) {
                queue.addAll(TapeWorkNbt.load(waiting, BackupArchive.of(level)));
                tapeJobs += queue.size();
            }
        }
    }

    /** The drive of the Tape Library topped at {@code row}: idle and holding nothing while no library is there. */
    public TapeDrive tapeDrive(final int row) {
        return tapeDrives[Math.max(0, Math.min(CAPACITY_U - 1, row))];
    }

    /** What the drive of the Tape Library topped at {@code row} is doing, as last shown to the open menu. */
    public TapeDrive.State tapeDriveShown(final int row) {
        return TapeDrive.State.byId(row >= 0 && row < CAPACITY_U ? tapeDriveShown[row].getAsInt() : 0);
    }

    public ItemStackHandler getServers() {
        return servers;
    }

    public ItemStackHandler getFrontSlots() {
        return frontSlots;
    }

    /**
     * Writes each mounted machine's session onto its item and puts its drives in it, as when it is pulled out: called
     * as the host breaks, so the machines fall out whole, and the drives a shelf holds fall out on their own.
     */
    public void packDrivesIntoMachines() {
        for (int slot = 0; slot < servers.getSlots(); slot++) {
            machineLeaves(slot);
        }
    }

    public RackLayout layout() {
        return layout;
    }

    /** Whether the cabinet's rear cable or fabric uplink sits on a network, as last shown to the open menu. */
    public boolean linkedShown() {
        return linkedShown.isSet();
    }

    /** The bay power mask (bit {@code slot} set = that bay switched on), as last shown to the open menu. */
    public int bayPowerShown() {
        return bayPowerShown.getAsInt();
    }

    /** The cabinet's thermal throttle in percent, as last shown to the open menu. */
    public int throttleShown() {
        return throttleShown.getAsInt();
    }

    /** The cabinet's temperature in whole °C, as last shown to the open menu. */
    /** The watts the rack's water carried in the last second, as the server last told the screen. */
    public int coolingShown() {
        return coolingShown.getAsInt();
    }

    /** The watts the rack asked of its water in the last second, as the server last told the screen. */
    public int coolingAskedShown() {
        return coolingAskedShown.getAsInt();
    }

    public int temperatureShown() {
        return temperatureShown.getAsInt();
    }

    /** Rebuild progress of unit {@code slot}'s array in permille, as last shown to the open menu. */
    public int rebuildShown(final int slot) {
        return slot >= 0 && slot < CAPACITY_U ? rebuildShown[slot].getAsInt() : 0;
    }

    /** The row whose machine a linked monitor shows, as last shown to the open menu, or -1 when it can show none. */
    public int screenShown() {
        return screenShown.getAsInt() - 1;
    }

    /** The occupancy and front-slot budgets of every mounted chassis. */
    public List<RackLayout.Unit> mountedUnits() {
        if (mountedCache == null) {
            mountedCache = List.copyOf(mountedUnitsExcept(-1));
        }
        return mountedCache;
    }

    /** The front slots whose role is {@code role} with the units mounted now, in rack order. */
    public List<Integer> frontSlotsOf(final RackLayout.SlotRole role) {
        final List<RackLayout.Unit> mounted = mountedUnits();
        final List<Integer> out = new ArrayList<>();
        for (int row = 0; row < CAPACITY_U; row++) {
            for (int column = 0; column < RackLayout.SLOTS_PER_U; column++) {
                if (layout().roleAt(row, column, mounted) == role) {
                    out.add(row * RackLayout.SLOTS_PER_U + column);
                }
            }
        }
        return out;
    }

    private List<RackLayout.Unit> mountedUnitsExcept(final int exceptSlot) {
        final List<RackLayout.Unit> mounted = new ArrayList<>();
        for (int i = 0; i < CAPACITY_U; i++) {
            if (i == exceptSlot) {
                continue;
            }
            final RackLayout.Unit unit = IMountableRackUnit.unitAt(servers.getStackInSlot(i), i);
            if (unit != null) {
                mounted.add(unit);
            }
        }
        return mounted;
    }

    /** The role of one front-panel slot given what is currently mounted. */
    public RackLayout.SlotRole roleOfFrontSlot(final int slot) {
        return layout.roleAt(slot / RackLayout.SLOTS_PER_U, slot % RackLayout.SLOTS_PER_U,
                mountedUnits());
    }

    /** The live stack in one front slot: writing its components writes the bay. */
    ItemStack frontSlot(final int index) {
        return frontSlots.getStackInSlot(index);
    }

    /** The live stack in one server bay, which is the machine mounted there. */
    ItemStack serverSlot(final int index) {
        return servers.getStackInSlot(index);
    }

    /** What a front slot of that row and column is for, given what is mounted in the rack. */
    RackLayout.SlotRole slotRoleAt(final int row, final int column, final List<RackLayout.Unit> mounted) {
        return layout.roleAt(row, column, mounted);
    }

    /** Which network each bay is registered on, by the machine's node id. */
    Map<UUID, NetworkUuid> registeredNetworks() {
        return registered;
    }

    /** Where the Mainframe of that network is, for a bay that has to tell its index something. */
    Optional<Long> mainframePositionOn(final ServerLevel level, final NetworkUuid network) {
        return NetworkSystem.get(level).mainframePositionOf(network);
    }

    /**
     * The drive stacks the unit mounted at {@code serverSlot} has claimed, in row-major slot order, a drive shelf's
     * right under it included. The returned stacks are the live front-slot stacks: writing their components writes
     * the bay.
     */
    public List<ItemStack> claimedDriveStacks(final int serverSlot) {
        if (ServerItem.chassisOf(servers.getStackInSlot(serverSlot)) == null) {
            return List.of();
        }
        final List<RackLayout.Unit> mounted = mountedUnits();
        final List<ItemStack> drives = new ArrayList<>();
        for (final int row : RackLayout.rowsServing(RackLayout.unitAt(serverSlot, mounted), mounted)) {
            for (int column = 0; column < RackLayout.SLOTS_PER_U; column++) {
                if (layout.roleAt(row, column, mounted) != RackLayout.SlotRole.DRIVE) {
                    continue;
                }
                final ItemStack stack = frontSlots.getStackInSlot(row * RackLayout.SLOTS_PER_U + column);
                if (DriveVolumes.isDisk(stack)) {
                    drives.add(stack);
                }
            }
        }
        return drives;
    }

    /** Inserts a drive into the first free claimed drive slot of the unit at {@code serverSlot}, a shelf's included. */
    public boolean insertDrive(final int serverSlot, final ItemStack drive) {
        if (ServerItem.chassisOf(servers.getStackInSlot(serverSlot)) == null || !fitsBay(drive)) {
            return false;
        }
        final List<RackLayout.Unit> mounted = mountedUnits();
        for (final int row : RackLayout.rowsServing(RackLayout.unitAt(serverSlot, mounted), mounted)) {
            for (int column = 0; column < RackLayout.SLOTS_PER_U; column++) {
                if (layout.roleAt(row, column, mounted) != RackLayout.SlotRole.DRIVE) {
                    continue;
                }
                final int slot = row * RackLayout.SLOTS_PER_U + column;
                if (frontSlots.getStackInSlot(slot).isEmpty()) {
                    frontSlots.setStackInSlot(slot, drive.copyWithCount(1));
                    return true;
                }
            }
        }
        return false;
    }

    // RAID: the bay's drives as one logical volume

    /** Whether the server at {@code serverSlot} has a RAID controller card seated, which its firmware sets up. */
    public boolean hasRaidController(final int serverSlot) {
        return serverSlot >= 0 && serverSlot < servers.getSlots() && !arrays.controller(serverSlot).isEmpty();
    }

    /** How much of its drives' read latency the server at {@code serverSlot}'s read cache takes away, or 0. */
    public int cacheCutPercent(final int serverSlot) {
        return serverSlot >= 0 && serverSlot < servers.getSlots() ? arrays.cacheCutPercent(serverSlot) : 0;
    }

    /** The RAID mode the unit at {@code serverSlot} runs, or {@link RaidMode#NONE}. */
    public RaidMode raidModeOf(final int serverSlot) {
        return arrays.modeOf(serverSlot);
    }

    /**
     * Sets the RAID mode of the unit at {@code serverSlot} and stamps the member count the array
     * forms with, so a later pull reads as a degraded array rather than a smaller one.
     */
    public boolean setRaidMode(final int serverSlot, final RaidMode mode) {
        // No unit to set it on, as when a firmware screen left open asks after its rack's only server was pulled.
        if (serverSlot < 0 || serverSlot >= servers.getSlots()) {
            return false;
        }
        return arrays.setMode(serverSlot, mode);
    }

    /** How many drives the unit's array was formed with (0 when it runs no array). */
    public int raidMemberCount(final int serverSlot) {
        return arrays.memberCount(serverSlot);
    }

    /** The size of the volume the unit's array was formed with (0 when it runs no array or none was kept). */
    public long raidPromisedVolume(final int serverSlot) {
        return arrays.promisedVolume(serverSlot);
    }

    /** The capacity in items of each disk in the unit's bay. */
    public List<Long> raidDriveSizes(final int serverSlot) {
        return arrays.driveSizes(serverSlot);
    }

    /** Whether the unit's array is missing members but still serving data. */
    public boolean raidDegraded(final int serverSlot) {
        return arrays.degraded(serverSlot);
    }

    /** Whether the unit's array has lost more members than its mode tolerates. */
    public boolean raidFailed(final int serverSlot) {
        return arrays.failed(serverSlot);
    }

    /** Whether the unit's array is currently rebuilding onto a replacement member. */
    public boolean raidRebuilding(final int serverSlot) {
        return arrays.rebuilding(serverSlot);
    }

    /** Rebuild progress of the unit's array in permille, or 0 when it is not rebuilding. */
    public int raidRebuildPermille(final int serverSlot) {
        return arrays.rebuildPermille(serverSlot);
    }

    /** The bay-backed storage capacity of the unit at {@code serverSlot}, in items: what the network registers. */
    public long bayStorageItems(final int serverSlot) {
        // The Data Compressor makes the same drives hold more while it runs, and touches none of them as it starts.
        final int room = DataCompression.roomPercent(this, serverSlot);
        if (bayItemsRoom[serverSlot] == room && bayItemsMod[serverSlot] == storageModCounts[serverSlot]) {
            return bayItemsCache[serverSlot];
        }
        // What its store takes, and not its drives added up: an array is one volume, the size its mode makes it.
        final long items = getServerStorage(serverSlot).capacity();
        bayItemsCache[serverSlot] = items;
        bayItemsMod[serverSlot] = storageModCounts[serverSlot];
        bayItemsRoom[serverSlot] = room;
        return items;
    }

    /** The bay-backed storage capacity of the unit at {@code serverSlot}, in megabytes (each drive at its own era). */
    public long bayStorageMb(final int serverSlot) {
        long mb = 0L;
        for (final ItemStack drive : claimedDriveStacks(serverSlot)) {
            final DiskSpec disk = HardwareRegistry.disk(drive);
            if (disk != null) {
                mb += disk.capacityMb();
            }
        }
        return mb;
    }

    public ServerStore getServerStorage(final int slot) {
        return new ServerStore(this, slot);
    }

    public static void serverTick(final Level level, final BlockPos pos,
                                  final BlockState state, final AbstractServerHostBlockEntity be) {
        if (level instanceof ServerLevel serverLevel) {
            be.tick(serverLevel);
        }
    }

    /** The cabinet's energy port, which the grid's cables fill for its machines: J's Energy at low voltage. */
    public IEnergyPort energyPort() {
        return energy.store();
    }

    /** What the game's FE capability sees of the cabinet: its store, while the series takes FE; nothing otherwise. */
    @Nullable
    public IEnergyStorage feEnergy() {
        return energy.fe();
    }

    /** How long the server in bay {@code slot} has been up, in ticks; zero for one that is not. */
    public long upTicks(final int slot, final long now) {
        return slot < 0 || slot >= CAPACITY_U || bayUpSince[slot] == 0L ? 0L : Math.max(0L, now - bayUpSince[slot]);
    }

    /** The same for the server addressed, as any machine says it. */
    @Override
    public long upTicks(final long now) {
        return upTicks(soleComputerSlot(), now);
    }

    /**
     * What the machines in the powered bays take from the line now, in watts, each through its own supply and by how
     * hard it worked its last tick.
     */
    public double drawnWatts() {
        double drawn = waferWatts() + unitWatts();
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            final ComputerBuild build = buildAt(slot);
            if (bayWatts(build, bayPowerOn(slot)) > 0.0) {
                drawn += ComputerEnergy.lineWatts(ComputerLoad.drawn(build.powerDraw(), bayLoad(slot)), build.psu());
            }
        }
        return drawn;
    }

    /** What the parts of the machine in {@code slot} draw now, in watts, by how hard it worked its last tick. */
    public double drawnWatts(final int slot) {
        final ComputerBuild build = buildAt(slot);
        return build == null || !bayPowerOn(slot) ? 0.0 : ComputerLoad.drawn(build.powerDraw(), bayLoad(slot));
    }

    /* How hard the machine in {@code slot} worked its last tick; nothing for a bay that has never run one. */
    private double bayLoad(final int slot) {
        final UnitState unit = unitStates.get(slot);
        return unit == null ? 0.0 : unit.host.load().now();
    }

    /**
     * What the server in {@code stack} adds up to in a cabinet, read off the item alone, as a screen has it: an AI
     * Server on its rack's Power Shelf, {@code shelf}, runs on the shelf's supply, however little its own gives. Null
     * for no server.
     */
    @Nullable
    public static ComputerBuild builtIn(final ItemStack stack, final boolean shelf) {
        final ComputerBuild own = ServerItem.build(stack);
        final RackChassis chassis = own == null || !shelf ? null : ServerItem.chassisOf(stack);
        return chassis != null && chassis.isAiServer() ? own.withSupply(SHELF_SUPPLY) : own;
    }

    /**
     * What the machine built as {@code build} takes from the line through its own supply, in watts, in a bay whose
     * switch is {@code powerOn}: nothing for no machine, or one switched off.
     */
    public static double bayWatts(@Nullable final ComputerBuild build, final boolean powerOn) {
        return build != null && build.isPowered() && powerOn
                ? ComputerEnergy.lineWatts(build.powerDraw(), build.psu()) : 0.0;
    }

    /** What the cabinet holds with an identity: each server, and each drive, disc or stick in its front bays. */
    @Override
    public Map<Integer, IIdentified> identified() {
        final Map<Integer, IIdentified> out = new TreeMap<>();
        for (int row = 0; row < CAPACITY_U; row++) {
            final ItemStack stack = servers.getStackInSlot(row);
            if (stack.getItem() instanceof ServerItem) {
                out.put(row, MachineIdentities.server(stack, this::setChanged));
            }
        }
        for (int bay = 0; bay < frontSlots.getSlots(); bay++) {
            final ItemStack stack = frontSlots.getStackInSlot(bay);
            if (MachineIdentities.isWrittenDisk(stack)) {
                out.put(MachineIdentities.DISKS + bay, MachineIdentities.disk(stack, this::setChanged));
            }
        }
        return out;
    }

    private void tick(final ServerLevel level) {
        /*
         * Before anything reads a session, a drive or a node: a server or a drive copied with its data (a creative
         * player's middle click) carries the ids of the one it was copied from, and becomes its own here.
         */
        identities.tick(level);
        tickHost(level);
        // Who borrows what of the CXL pools, each second; a server's memory follows its loans.
        if (neverstop.tick(level)) {
            setChanged();
        }
        if (cxl.tick(level)) {
            // The lent cards are part of each borrower's build: worked out again with the new loans.
            for (int slot = 0; slot < CAPACITY_U; slot++) {
                buildCached[slot] = false;
            }
            setChanged();
            fields().syncToClients();
        }
        drawEnergy(level);
        wearPsus(level);
        tickHeat(level);
        sounds.tick();
        PeripheralReconciler.reconcile(this, level, worldPosition.asLong());
        final NetworkSystem system = NetworkSystem.get(level);
        final NetworkUuid network = adjacentNetwork(level, system);
        cableNetwork = network;
        listOn(network);
        // Cached rather than worked out on every menu poll: the network lookup above bridges cable segments.
        linked = network != null;
        final boolean wasOn = !registered.isEmpty();
        arrays.tick();
        if (savedTapeWork != null) {
            readTapeWork(level, savedTapeWork);
        }
        if (tapeJobs > 0) {
            tickTapeWork(level);
        }
        tickBroughtUnits(level);

        final Set<UUID> present = new HashSet<>();
        int anchorReach = -1;
        for (int i = 0; i < CAPACITY_U; i++) {
            final ItemStack stack = servers.getStackInSlot(i);
            final boolean up = stack.getItem() instanceof ServerItem && bayPowerOn(i);
            final long since = !up ? 0L : bayUpSince[i] != 0L ? bayUpSince[i] : level.getGameTime();
            if (since != bayUpSince[i]) {
                bayUpSince[i] = since;
                setChanged();
            }
            if (!(stack.getItem() instanceof ServerItem)) {
                continue;
            }
            /*
             * Its programs run while it does, each server's on its own processors; one that has stopped tells
             * them so, and they end. What the one in front of its terminal printed goes to whoever watches it.
             */
            // Looked up once for the server's whole tick, not again by each part of it.
            final UnitState state = unitState(i);
            final ProgramHost programs = state.host;
            final int row = i;
            // The jobs left with it, in the background or on its schedule, run on its own clock as any computer's do.
            if (!state.jobs.idle(state.console) && asUnit(i, () -> isRunning()
                    && state.jobs.tick(this, level, lines -> terminals.tell(level, row, lines)))) {
                setChanged();
            }
            // Its guests' programs run next, each guest in focus, on their own shares of its processors.
            asUnit(i, () -> state.guests.tick(this));
            if (asUnit(i, programs::tick)) {
                terminals.programsRan(level, i);
            }
            final List<WireLine> falls = asUnit(i, programs::falls);
            if (!falls.isEmpty()) {
                terminals.tell(level, i, falls);
            }
            // A Server is a node only when it is a valid, powered computer whose bay switch is on.
            final ComputerBuild build = buildAt(i);
            if (build == null || !build.isPowered() || !bayPowerOn(i)) {
                continue;
            }
            anchorReach = Math.max(anchorReach, ChunkAnchor.reachOf(build));
            final UUID node = ensureNodeUuid(stack);
            present.add(node);
            /*
             * A machine in a rack is a machine: it comes up through its own self-test, boot manager and system,
             * it keeps setting a program up while it is a powered node, and it keeps a copy of its own going.
             */
            final IOsHost unit = unitHost(i);
            BootRunner.tick(unit, state.phases, level, worldPosition);
            // Its kernel weighs what its system holds once a second, as every computer's does.
            asUnit(i, () -> {
                state.kernel.tick(this, level);
                return null;
            });
            SetupRunner.tick(unit, level, hostAddress());
            DefragRunner.tick(unit, level);
            ServiceRunner.tick(unit, state.phases, level);
            HarborPrograms.tick(unit, level);
            BroughtWork.tick(unit);
            MinerRunner.tick(unit, level, worldPosition, false);
            LightkeepRunner.tick(unit, level, worldPosition);
            OsInstallRunner.tick(unit, level, hostAddress());
            // And whatever was left running in front of its terminal goes on running, watched or not.
            terminals.tick(level, i);

            final NetworkUuid previous = registered.get(node);
            if (network == null) {
                // No cable / not networked: the Server is inert, drop its registration.
                if (previous != null) {
                    leaves(system, new NodeUuid(node), previous);
                    registered.remove(node);
                }
                continue;
            }
            if (previous != null && !previous.equals(network)) {
                leaves(system, new NodeUuid(node), previous);
            }
            joins(system, new NodeUuid(node), network, i);
            registered.put(node, network);
        }

        // Unregister Servers that have left the Rack since the last tick.
        registered.entrySet().removeIf(entry -> {
            if (!present.contains(entry.getKey())) {
                leaves(system, new NodeUuid(entry.getKey()), entry.getValue());
                return true;
            }
            return false;
        });
        if (wasOn == registered.isEmpty()) {
            // The desktops of its machines show whether they are on a network, which the players' games are told.
            fields().syncToClients();
        }
        // The farthest anchor card of a running server keeps the chunks round the cabinet loaded.
        final ChunkAnchor.Refusal refused =
                anchor.tick(level, worldPosition, MachineOperators.idOf(this).orElse(null), anchorReach);
        if (refused != null && network != null) {
            NetworkEvents.record(level, network, EventLevel.WARN, null, "",
                    NetworkEvents.ANCHOR_SHORT.with(refused.kept(), refused.wanted()));
            anchor.told();
        }
    }

    /** What its servers moved for the network since its section's router last read it. */
    public RackTraffic traffic() {
        return traffic;
    }

    /* Lists the cabinet under {@code network}, or under none for null, where its dark servers are found. */
    private void listOn(@Nullable final NetworkUuid network) {
        if (!Objects.equals(listedOn, network)) {
            NetworkCabinets.moved(this, listedOn, network);
            listedOn = network;
        }
    }

    private UUID ensureNodeUuid(final ItemStack stack) {
        UUID node = ServerItem.nodeUuid(stack);
        if (node == null) {
            node = UUID.randomUUID();
            stack.set(ComputingComponents.SERVER_NODE_UUID.get(), node);
            // Written down at once: a copy made before it was would pass for the first, and the first for the copy.
            identities.changed();
            setChanged();
        }
        return node;
    }

    /*
     * Puts the machine {@code node} in {@code slot} on {@code network}: as a server with the room of the drives its
     * unit claims (never the item's), or, in a compute cabinet, as a supercomputer's node, which keeps none of the
     * network's items.
     */
    private void joins(final NetworkSystem system, final NodeUuid node, final NetworkUuid network, final int slot) {
        if (seatsServers()) {
            system.registerServer(new ServerNode(node, network, bayStorageItems(slot)), worldPosition.asLong(), slot);
        } else {
            system.registerClusterNode(new ClusterNode(node, network, worldPosition.asLong(), slot));
        }
    }

    /* Takes the machine {@code node} off {@code network}, whichever of the two it was there as. */
    private void leaves(final NetworkSystem system, final NodeUuid node, final NetworkUuid network) {
        if (seatsServers()) {
            system.unregisterServer(network, node);
        } else {
            system.unregisterClusterNode(network, node);
        }
    }

    @Nullable
    private NetworkUuid adjacentNetwork(final ServerLevel level, final NetworkSystem system) {
        if (!seatsServers()) {
            /*
             * A compute cabinet sits on the high-compute fabric and answers to nothing else: a data cable
             * on it is ignored, whatever the face, and it hands no network on from one cable to another. Its
             * nodes are computers of the network its fabric's HBW Interface is on, as a real cluster's are,
             * told of it by the interface's survey as it walks the fabric (every tick, any face of the cabinet).
             */
            return fabric.networkAt(level.getGameTime());
        }
        for (final long cable : wiring.get(level, () -> bridgeWiring(level, system))) {
            final Optional<NetworkUuid> net = system.connectivity().networkOf(cable);
            if (net.isPresent()) {
                return net.get();
            }
        }
        return null;
    }

    /*
     * The data wires reaching the cabinet, joined into one segment, so a Mainframe on one side and a standby on the
     * other are on a single network connected through the rack.
     */
    private Set<Long> bridgeWiring(final ServerLevel level, final NetworkSystem system) {
        final Direction facing = getBlockState().getValue(
                HorizontalDirectionalBlock.FACING);
        final Set<Long> inside = new HashSet<>();
        for (final BlockPos p : footprint(worldPosition, facing)) {
            if (p.equals(worldPosition)) {
                inside.add(p.asLong());
            } else if (level.getBlockEntity(p) instanceof BigBlockPartBlockEntity part
                    && worldPosition.equals(part.originPos())) {
                inside.add(p.asLong());
            }
        }
        /*
         * Cables attach ONLY through the cabinet's rear: the open front is the bay. The high-compute fabric
         * is the supercomputer cabinet's alone, so a server cabinet does not answer to it.
         */
        final Direction back = facing.getOpposite();
        final Set<Long> cables = new HashSet<>();
        for (final long posLong : inside) {
            final BlockPos p = BlockPos.of(posLong);
            final BlockPos neighbor = p.relative(back);
            if (inside.contains(neighbor.asLong())) {
                continue; // a face internal to the cabinet (the front layer's rear)
            }
            cables.addAll(DataWires.numbersReaching(level, p, back, wire -> {
                final DataLink link = DataWires.linkOf(wire);
                return link != null && link.line() != DataLine.HPC;
            }));
        }
        system.connectivity().bridge(worldPosition.asLong(), cables);
        return cables;
    }

    /**
     * An HBW Interface surveying its fabric found this cabinet on it, the interface on {@code network}, or on none.
     * Called every tick the cabinet is on a fabric; a cabinet not told for a couple of ticks has come off it.
     */
    public void noteFabricUplink(final long gameTime, @Nullable final NetworkUuid network) {
        fabric.told(gameTime, network);
    }

    /**
     * The same survey gave the node topped at {@code row} the interface's slot of that code, or
     * {@link RackFabric#PAST_THE_SLOTS} for one past the rated ones; said right after {@link #noteFabricUplink}.
     */
    void noteFabricSlot(final int row, final int code) {
        fabric.slot(row, code);
    }

    /**
     * Whether the machines seated here are servers of their network, whose drives are room of its storage. A
     * supercomputer's nodes are computers of the network and nothing more
     * (computers/docs/design/servers-and-racks.md).
     */
    public boolean seatsServers() {
        return rackType() != RackChassis.RackType.SUPERCOMPUTER;
    }

    /** How the supercomputer's node topped at {@code row} stands, as last shown to the open menu. */
    public NodeState nodeStateShown(final int row) {
        return NodeState.byId(row >= 0 && row < CAPACITY_U ? nodeStateShown[row].getAsInt() : 0);
    }

    public void onBroken(final ServerLevel level) {
        final NetworkSystem system = NetworkSystem.get(level);
        registered.forEach((node, network) -> leaves(system, new NodeUuid(node), network));
        registered.clear();
        listOn(null);
        system.connectivity().forgetBridge(worldPosition.asLong());
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide()) {
            sounds.track();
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
         * Unregister the housed Servers on chunk unload too, not just on destruction (the block's
         * onRemove), so they never linger in the still-loaded per-level network. onBroken is idempotent.
         */
        if (level instanceof ServerLevel serverLevel) {
            onBroken(serverLevel);
        } else if (level != null && level.isClientSide()) {
            sounds.untrack();
        }
    }

    /** Moved with a structure: each server's copy of a system goes on from its reader, which moved with the rack. */
    @Override
    public void moved(final BlockPos was, final BlockMove move) {
        super.moved(was, move);
        for (final int row : computerSlots()) {
            final OsInstallJob job = unitState(row).installing;
            if (job != null && job.hasReader()) {
                unitState(row).installing = job.readAt(move.where(BlockPos.of(job.readerPos())).asLong());
                flushConsole(row);
                setChanged();
            }
        }
    }

    /*
     * The rack as the mounted computer's face
     *
     * A monitor (or a media reader) cables to the RACK; with exactly one computer mounted, the rack
     * answers the whole OS-host contract by delegating to that machine, so the server runs the same
     * POST / firmware / boot / console pipeline as a desk computer. With two or more computers the
     * monitor cannot address the bays (that takes a KVM switch), so the delegating host goes dark.
     */

    private final PeripheralEndpoints linkedPeripherals = new PeripheralEndpoints();
    private NodeUuid fallbackNode;

    /*
     * Thermal budget: what a dense cabinet costs you
     *
     * Every mounted machine dumps its power draw into the cabinet as heat. A rack sheds a fixed
     * amount on its own; past that the cabinet heats up and its machines throttle unless cooling is
     * mounted, which is the trade-off the rack-unit budget is meant to create, since cooling spends
     * the same U a server would. The watt figures are balancing estimates.
     */

    /** What every machine switched on in this rack draws now, in watts, each by how hard it worked its last tick. */
    public int thermalLoadWatts() {
        double watts = waferWatts() + unitWatts();
        for (int i = 0; i < CAPACITY_U; i++) {
            final ComputerBuild build = buildAt(i);
            if (build != null && bayPowerOn(i)) {
                watts += ComputerLoad.drawn(build.powerDraw(), bayLoad(i));
            }
        }
        return (int) Math.round(watts);
    }

    /**
     * The heat this cabinet can shed: its own dissipation plus what every Cooling Unit mounted sheds, by its era, and
     * every Vent Panel; and for a liquid-cooled rack, what its water carried away in the last second.
     */
    public int thermalBudgetWatts() {
        return airBudgetWatts() + (liquidCooled() ? coolant.cooledWatts() : 0);
    }

    /** Whether the cabinet takes cold water at its top, as the Supercomputer Rack and the AI Rack do. */
    public boolean liquidCooled() {
        return rackType() == RackChassis.RackType.SUPERCOMPUTER || rackType() == RackChassis.RackType.AI;
    }

    /**
     * Where a bucket of water used on the cabinet goes, its COLD inlet: any of its blocks takes it, since a player
     * holds the bucket to the cabinet and only a pipe has to meet the port; none on a cabinet cooled by air only.
     */
    public @Nullable IFluidHandler waterInlet() {
        return liquidCooled() ? coolant.inlet() : null;
    }

    /** What the water port at {@code part}, one of its own blocks, is to a player who looks at it; null for no port. */
    public @Nullable TextKey waterPortName(final BlockPos part) {
        final IFluidHandler port = coolantPort(part, null);
        if (port == null) {
            return null;
        }
        return port == waterInlet() ? PlantTexts.COLD_INLET : PlantTexts.HOT_OUTLET;
    }

    /** The water's part of this rack's budget in the last second, in watts; nothing for a rack cooled by air only. */
    public int liquidCooledWatts() {
        return liquidCooled() ? coolant.cooledWatts() : 0;
    }

    /**
     * The fluid port at {@code part}, one of this cabinet's own blocks, as its {@code side} offers it: a rack's
     * coolant ports are taken from above; a cabinet of its own shape answers on its own.
     */
    public @Nullable IFluidHandler coolantPort(final BlockPos part, final @Nullable Direction side) {
        return side == null || side == Direction.UP ? coolantPort(part) : null;
    }

    /**
     * The coolant's port at {@code part}, one of this rack's own blocks, as its roof draws them to one facing its
     * front: the cold water's inlet in the top block at its back right, the hot water's outlet in the top block at its
     * front left; none elsewhere or on a rack cooled by air only.
     */
    public @Nullable IFluidHandler coolantPort(final BlockPos part) {
        if (!liquidCooled() || !getBlockState().hasProperty(ServerRackBlock.FACING)) {
            return null;
        }
        final Direction facing = getBlockState().getValue(ServerRackBlock.FACING);
        final int top = ServerRackStructure.HEIGHT - 1;
        if (part.equals(ServerRackStructure.at(worldPosition, facing, 0, top, 1))) {
            return coolant.inlet();
        }
        return part.equals(ServerRackStructure.at(worldPosition, facing, 1, top, 0)) ? coolant.outlet() : null;
    }

    /*
     * The water the cabinet moves at most each second: twice the rest's in an AI Rack whose CDU takes the water
     * straight onto the chips (computers/docs/design/ai.md).
     */
    private int waterPerSecond() {
        if (rackType() != RackChassis.RackType.AI) {
            return RackCoolant.MOST_A_SECOND;
        }
        return holdsUnit(RackUnitItem.Kind.RACK_CDU) ? 2 * RackCoolant.MOST_A_SECOND : RackCoolant.MOST_A_SECOND;
    }

    /** Whether a unit of {@code kind} is seated in the cabinet. */
    public boolean holdsUnit(final RackUnitItem.Kind kind) {
        return unitsHeld(kind) > 0;
    }

    /** How many units of {@code kind} are seated in the cabinet. */
    public int unitsHeld(final RackUnitItem.Kind kind) {
        int held = 0;
        for (int i = 0; i < CAPACITY_U; i++) {
            if (servers.getStackInSlot(i).getItem() instanceof RackUnitItem unit && unit.kind() == kind) {
                held++;
            }
        }
        return held;
    }

    /** How many AI Servers in the cabinet are running: those that share its CS-3s' wafers. */
    public int runningAiServers() {
        int running = 0;
        for (final int row : computerSlots()) {
            if (aiServerAt(row) && new RackUnitHost(this, row).isRunning()) {
                running++;
            }
        }
        return running;
    }

    /** Says an AI Server drove the cabinet's CS-3s this tick: their wafers draw from the line and heat the cabinet. */
    public void reportWaferWork() {
        waferWorking = true;
    }

    /* What the cabinet's CS-3s draw and shed now, in watts: each one's while a server drove them the last tick. */
    private int waferWatts() {
        return waferWorked ? unitsHeld(RackUnitItem.Kind.CEREBRUM_CS3) * WaferScale.WATTS : 0;
    }

    /* What the units other mods bring draw in the bays that are on, in watts. */
    private int unitWatts() {
        int watts = 0;
        for (int row = 0; row < CAPACITY_U; row++) {
            if (servers.getStackInSlot(row).getItem() instanceof RackUnitItem unit && bayPowerOn(row)) {
                watts += unit.watts();
            }
        }
        return watts;
    }

    /* Works the units other mods bring, each as its mod says. */
    private void tickBroughtUnits(final ServerLevel level) {
        for (int row = 0; row < CAPACITY_U; row++) {
            final ItemStack stack = servers.getStackInSlot(row);
            if (stack.getItem() instanceof BroughtRackUnitItem unit) {
                unit.work(level, this, row, stack);
            }
        }
    }

    /** Whether the server seated at {@code row} is an AI Server, whose baseboard pools its cards. */
    public boolean aiServerAt(final int row) {
        final RackChassis chassis = row >= 0 && row < CAPACITY_U
                ? ServerItem.chassisOf(servers.getStackInSlot(row)) : null;
        return chassis != null && chassis.isAiServer();
    }

    /**
     * Whether the AI Server at {@code row} is fed by its rack's Power Shelf through the busbar rather than by its own
     * supply (computers/docs/design/ai.md): its own supply neither limits nor wears while the shelf is there.
     */
    public boolean shelfFed(final int row) {
        return rackType() == RackChassis.RackType.AI && aiServerAt(row) && holdsUnit(RackUnitItem.Kind.POWER_SHELF);
    }

    /** The supply units of this rack's Power Shelf, which share its AI Servers' load; none without a shelf. */
    public int shelfUnits() {
        return rackType() == RackChassis.RackType.AI && holdsUnit(RackUnitItem.Kind.POWER_SHELF)
                ? SHELF_SUPPLY.units() : 0;
    }

    /* What the cabinet sheds by air: its own, its Cooling Units', its Vent Panels'. */
    private int airBudgetWatts() {
        return RackThermals.budgetWatts(rackType() == RackChassis.RackType.AI,
                memory.supplies(servers::getStackInSlot).coolingW());
    }

    /** How much of its capacity a machine in this rack delivers, in percent: what the cabinet's heat leaves it. */
    public int thermalThrottlePercent() {
        return heat.reading().clockPercent();
    }

    /** Whether the cabinet's heat is holding the machines in it back. */
    public boolean thermalThrottled() {
        return heat.reading().slowed();
    }

    /** How the cabinet's heat stands: one temperature for all its machines; Cooling Units and Vent Panels, no fans. */
    @Override
    public ThermalState thermal() {
        final ThermalModel.Reading reading = heat.reading();
        return new ThermalState(ThermalModel.shown(reading.celsius(), ThermalState.MOST_SHOWN),
                reading.clockPercent(), reading.throttled(), thermalLoadWatts(), thermalBudgetWatts(),
                (int) Math.round(heat.ambient()), 0, 0, 0, !heat.mayStart(), heat.lastTrip());
    }

    /** The share of their clock the cabinet's heat leaves its machines: what their programs' credits run at. */
    @Override
    public double heatClock() {
        return heat.reading().clock();
    }

    /** Jumps the cabinet's temperature to where its load leaves it, as if long enough had passed: for a test. */
    public void settleHeat() {
        if (level != null) {
            heat.settle(level.getGameTime());
        }
    }

    /** The name the terminal gives the server its screen acts on; a server host asks for it by the same name. */
    @Override
    public String hostname() {
        // Answering as a guest of its server, it goes by the guest's own, which its shell and its prompt then say.
        final GuestSpaces.Space guest = focusedGuest();
        if (guest != null && !guest.console().chosenHostname().isEmpty()) {
            return guest.console().chosenHostname();
        }
        final String own = hostnameOf(soleComputerSlot());
        return own.isEmpty() ? IComputerTerminalHost.super.hostname() : own;
    }

    /** The kind of cabinet this is: which chassis it seats. Rack units fit every rack. */
    public abstract RackChassis.RackType rackType();

    /** Whether this cabinet takes the given stack's chassis (rack equipment always fits). */
    public boolean acceptsChassis(final ItemStack stack) {
        final RackChassis chassis = ServerItem.chassisOf(stack);
        /*
         * The cabinet type must match, and a cabinet seats its own era or earlier: a Vintage server
         * still fits a Standard rack, a Standard server never fits a Vintage one. Rack equipment of an
         * era follows the same rule; a fibre interface serves only a cabinet on the backbone.
         */
        if (stack.getItem() instanceof RackUnitItem unit) {
            // An AI Rack takes only AI Servers and their units, with its vents, power and CXL; no other rack those.
            final boolean ai = rackType() == RackChassis.RackType.AI;
            if (ai ? !unit.fitsAiRack() : unit.kind().aiOnly()) {
                return false;
            }
            return unit.fitsRackOf(hostEra()) && (unit.kind() != RackUnitItem.Kind.FIBRE_INTERFACE
                    || rackType() == RackChassis.RackType.SERVER);
        }
        return chassis == null
                || (chassis.rackType() == rackType() && chassis.era().isAtMost(hostEra()));
    }

    /** Every cell the host stands in when its origin is at {@code origin} and it faces {@code facing}. */
    protected abstract List<BlockPos> footprint(BlockPos origin, Direction facing);

    /** How much of the fibre its back takes with no Fibre Optic Interface mounted: a rack none. */
    protected FibreReach ownFibre() {
        return FibreReach.NONE;
    }

    /** Works the drives of the host's Tape Libraries for a tick; only a rack holds any, so nothing by default. */
    protected void tickTapeWork(final ServerLevel level) {
    }

    /** What a kind of host sees to first each tick, before its servers run; nothing by default. */
    protected void tickHost(final ServerLevel level) {
    }

    /** Why {@code stack} stays out of rack row {@code slot}, for the player holding it there; null when it goes in. */
    @Nullable
    public TextKey rowRefusal(final int slot, final ItemStack stack) {
        if (stack.isEmpty() || servers.isItemValid(slot, stack)) {
            return null;
        }
        if (IMountableRackUnit.of(stack) == null) {
            return PartRefusals.NOT_THIS_SLOT;
        }
        if (acceptsChassis(stack)) {
            return ServerRackBlock.ROW_TAKEN;
        }
        return stack.getItem() instanceof RackUnitItem ? ServerRackBlock.WRONG_UNIT : ServerRackBlock.WRONG_CHASSIS;
    }

    /**
     * Why {@code stack} stays out of front bay {@code slot}, for the player holding it there; null when it goes in or
     * when the bay is blocked, which the screen says in its own words.
     */
    @Nullable
    public TextKey bayRefusal(final int slot, final ItemStack stack) {
        if (stack.isEmpty() || frontSlots.isItemValid(slot, stack)) {
            return null;
        }
        return switch (roleOfFrontSlot(slot)) {
            case DRIVE -> DriveVolumes.isDisk(stack) ? PartRefusals.DISK_TOO_NEW : PartRefusals.DRIVE_BAY;
            case TAPE -> TapeItem.formatOf(stack) != null ? PartRefusals.TAPE_OF_ITS_ERA : PartRefusals.TAPE_SLOT;
            case MODULE -> PartRefusals.POOL_MODULE;
            case CARD -> PartRefusals.POOL_CARD;
            case MEDIA -> PartRefusals.MEDIA_SLOT;
            case BLOCKED_NO_UNIT, BLOCKED_BUDGET -> null;
        };
    }

    /*
     * An AI Server's media slot, like a DGX's USB ports and front bays (computers/docs/design/ai.md): a USB stick, an
     * optical disc or a disk in a caddy, holding a dataset or a model, read at the medium's speed.
     */
    private boolean fitsMediaSlot(final ItemStack stack) {
        if (stack.getItem() instanceof FormattedMediaItem media) {
            return media.format() != MediaFormat.FLOPPY;
        }
        return DriveVolumes.isDisk(stack);
    }

    /* A Memory Pool's tray: a DDR5 or a DDR6 module, the memory CXL lends. */
    private boolean fitsPoolModule(final ItemStack stack) {
        final RamSpec ram = HardwareRegistry.ram(stack);
        return ram != null && ram.form() != RamForm.SO_DIMM
                && (ram.generation() == RamGeneration.DDR5 || ram.generation() == RamGeneration.DDR6);
    }

    /* An Accelerator Pool's sled: a graphics card or a compute card. */
    private boolean fitsPoolCard(final ItemStack stack) {
        final IExpansionCardSpec card = HardwareRegistry.card(stack);
        return card != null && (card.kind().equals(ExpansionCardKind.GPU) || card.kind().equals(ExpansionCardKind.PHI));
    }

    /* A tape of the library's own era, the only one its drive reads. */
    private boolean fitsTapeSlot(final int slot, final ItemStack stack) {
        final TapeFormat format = TapeItem.formatOf(stack);
        final RackLayout.Unit unit = RackLayout.unitAt(slot / RackLayout.SLOTS_PER_U, mountedUnits());
        return format != null && unit != null
                && servers.getStackInSlot(unit.topU()).getItem() instanceof RackUnitItem library
                && format.era().equals(library.era());
    }

    /** The rows holding computers, in rack order, the channels a KVM switch can address. */
    public List<Integer> computerSlots() {
        final List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < CAPACITY_U; i++) {
            if (servers.getStackInSlot(i).getItem() instanceof ServerItem) {
                slots.add(i);
            }
        }
        return slots;
    }

    /** Whether a KVM Switch is mounted, which is what lets a monitor address more than one machine. */
    public boolean hasKvmSwitch() {
        for (int i = 0; i < CAPACITY_U; i++) {
            if (RackUnitItem.is(
                    servers.getStackInSlot(i),
                    RackUnitItem.Kind.KVM_SWITCH)) {
                return true;
            }
        }
        return false;
    }

    /*
     * The bay a linked monitor is currently showing. Only meaningful with a KVM switch mounted;
     * a rack with a single computer always shows that one.
     */
    private int activeChannel;

    /** The channel (rack row) a linked monitor shows, clamped to the machines actually mounted. */
    public int activeChannel() {
        final List<Integer> computers = computerSlots();
        if (computers.isEmpty()) {
            return -1;
        }
        return computers.contains(activeChannel) ? activeChannel : computers.get(0);
    }

    /** Switches the monitor to the machine in {@code slot}; ignored when that row holds none. */
    public void setActiveChannel(final int slot) {
        if (computerSlots().contains(slot)) {
            activeChannel = slot;
            setChanged();
            syncDisplayEra(); // the new channel may be a machine of another era
        }
    }

    /**
     * The row of the machine a linked monitor addresses, or {@code -1} when it cannot address one.
     * One computer needs no extra hardware; two or more need a KVM Switch to pick between them,
     * and without one the monitor has no way to say which machine it means.
     */
    public int soleComputerSlot() {
        if (unitOverride >= 0) {
            return unitOverride; // a caller is addressing one unit directly (see asUnit)
        }
        return shownRow();
    }

    /** The row of the machine a linked monitor shows, whichever one a caller is addressing; -1 when it shows none. */
    public int shownRow() {
        final List<Integer> computers = computerSlots();
        if (computers.isEmpty()) {
            return -1;
        }
        if (computers.size() == 1) {
            return computers.get(0);
        }
        return hasKvmSwitch() ? activeChannel() : -1;
    }

    /*
     * The unit a caller is addressing directly, or -1 when the monitor's channel decides. Every
     * "this rack as a computer" method resolves its unit through soleComputerSlot(), so pointing that
     * one resolver at a row makes all of them act on that row, one code path, no second copy of the
     * machine logic per unit. Scoped, never persisted: the KVM channel is untouched.
     */
    private int unitOverride = -1;

    /** Runs {@code body} with every machine-level method of this rack addressing unit {@code row}. */
    public <T> T asUnit(final int row, final Supplier<T> body) {
        final int previous = unitOverride;
        unitOverride = row;
        try {
            return body.get();
        } finally {
            unitOverride = previous;
        }
    }

    /** The machine seated in {@code row} as a host of its own, independent of the monitor's channel. */
    public IOsHost unitHost(final int row) {
        return new RackUnitHost(this, row);
    }

    private ItemStack soleServerStack() {
        final int slot = soleComputerSlot();
        return slot < 0 ? ItemStack.EMPTY : servers.getStackInSlot(slot);
    }

    @Nullable
    private ComputerBuild soleBuild() {
        final int slot = soleComputerSlot();
        return slot < 0 ? null : buildAt(slot);
    }

    /** The front-slot index of the {@code i}-th DRIVE-role slot of the unit at {@code topRow}, or -1. */
    private int driveSlotIndex(final int topRow, final int i) {
        final int[] slots = memory.driveSlots(topRow, () -> driveSlotsOf(topRow));
        return i >= 0 && i < slots.length ? slots[i] : -1;
    }

    /* The front-slot index of every DRIVE-role slot of the unit at {@code topRow}, in their order; none for no unit. */
    private int[] driveSlotsOf(final int topRow) {
        if (ServerItem.chassisOf(servers.getStackInSlot(topRow)) == null) {
            return new int[0];
        }
        final List<RackLayout.Unit> mounted = mountedUnits();
        final IntArrayList slots = new IntArrayList();
        for (final int row : RackLayout.rowsServing(RackLayout.unitAt(topRow, mounted), mounted)) {
            for (int column = 0; column < RackLayout.SLOTS_PER_U; column++) {
                if (layout.roleAt(row, column, mounted) == RackLayout.SlotRole.DRIVE) {
                    slots.add(row * RackLayout.SLOTS_PER_U + column);
                }
            }
        }
        return slots.toIntArray();
    }

    // IOsHost: the machine identity and its bay-backed disks.

    @Override
    public boolean isRunning() {
        final ComputerBuild build = soleBuild();
        return build != null && build.isPowered() && bayPowerOn(soleComputerSlot()) && !firmwareMissing();
    }

    /* A server whose board came out of the chain blank turns its fans and nothing more. */
    @Override
    public boolean firmwareMissing() {
        final int slot = soleComputerSlot();
        return slot >= 0 && memory.firmwareBlank(slot, servers.getStackInSlot(slot));
    }

    /** How many memory modules the server it hosts seats: what its board has, as far as its case reaches. */
    public int boardRamSlots() {
        final RackChassis chassis = ServerItem.chassisOf(soleServerStack());
        final ComputerBuild build = soleBuild();
        return chassis == null || build == null ? 0 : ServerSeats.of(chassis, build.motherboard()).memory();
    }

    /** The machine of the server it hosts, as its chassis' entry names it: a server, for this mod's own. */
    @Override
    public HostScope machine() {
        final RackChassis chassis = ServerItem.chassisOf(soleServerStack());
        return chassis == null ? HostScope.SERVER : chassis.computer().machine();
    }

    @Override
    public void setPowered(final boolean on) {
        /*
         * A rack machine's power switch is its bay's, so shutting down from inside the system
         * flips the same switch the rack GUI shows.
         */
        final int slot = soleComputerSlot();
        if (slot >= 0 && bayPowerOn(slot) != on) {
            toggleBayPower(slot);
        }
    }

    @Override
    public boolean needsPost() {
        final int slot = soleComputerSlot();
        return slot >= 0 && unitState(slot).phases.needsPost();
    }

    @Override
    public boolean haltedAtPost() {
        final int slot = soleComputerSlot();
        return slot >= 0 && unitState(slot).phases.halted();
    }

    @Override
    public void resumeFromHalt() {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).phases.resume();
        }
    }

    @Override
    public boolean atFirmware() {
        final int slot = soleComputerSlot();
        return slot >= 0 && unitState(slot).phases.atFirmware();
    }

    @Override
    public void standAtFirmware() {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).phases.standAtFirmware();
            setChanged();
        }
    }

    @Override
    public void bootPastFirmware() {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).phases.bootPastFirmware();
        }
    }

    @Override
    @Nullable
    public SharedGlass glass(final MonitorSessionMenu.Phase screen) {
        final int slot = soleComputerSlot();
        return slot < 0 ? null : unitState(slot).phases.glass(screen);
    }

    @Override
    public FirmwareSettings firmwareSettings() {
        final int slot = soleComputerSlot();
        return slot < 0 ? FirmwareSettings.NEW : unitState(slot).firmwareSettings;
    }

    @Override
    public void setFirmwareSettings(final FirmwareSettings settings) {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).firmwareSettings = settings;
            setChanged();
        }
    }

    @Override
    public int postRemaining() {
        final int slot = soleComputerSlot();
        return slot < 0 || level == null ? 0 : unitState(slot).phases.postRemaining(level.getGameTime());
    }

    @Override
    public boolean atBootMenu() {
        final int slot = soleComputerSlot();
        return slot >= 0 && unitState(slot).phases.atMenu();
    }

    @Override
    public int menuRemaining() {
        final int slot = soleComputerSlot();
        return slot < 0 || level == null ? 0 : unitState(slot).phases.menuRemaining(level.getGameTime());
    }

    @Override
    public void holdBootMenu() {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).phases.holdMenu();
        }
    }

    @Override
    public void leaveBootMenu() {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).phases.endMenu();
            unitState(slot).phases.beginBoot();
        }
    }

    @Override
    public void restartFromBootMenu() {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).phases.endMenu();
            setNeedsPost(true);
        }
    }

    @Override
    public boolean booting() {
        final int slot = soleComputerSlot();
        return slot >= 0 && unitState(slot).phases.booting();
    }

    @Override
    public int bootRemaining() {
        final int slot = soleComputerSlot();
        return slot < 0 || level == null ? 0 : unitState(slot).phases.bootRemaining(level.getGameTime());
    }

    @Override
    public int bootTotal() {
        final int slot = soleComputerSlot();
        return slot < 0 ? 0 : unitState(slot).phases.bootTotal();
    }

    @Override
    public BootSequence bootSequence() {
        return BootLines.forMachine(this, level instanceof ServerLevel server ? server : null);
    }

    @Override
    public DiskCheck diskCheck() {
        final int slot = soleComputerSlot();
        return slot < 0 ? DiskCheck.NONE : unitState(slot).phases.diskCheck();
    }

    @Override
    @Nullable
    public ComputerBuild currentBuild() {
        return soleBuild();
    }

    /**
     * The parts of the cabinet's one computer, as its server item carries them, and after them the cards the rack
     * lends it over CXL, which its build counts too.
     */
    @Override
    public List<ItemStack> hardwareStacks() {
        final int slot = soleComputerSlot();
        if (slot < 0) {
            return List.of();
        }
        final List<ItemStack> out = new ArrayList<>();
        ServerItem.hardware(servers.getStackInSlot(slot)).nonEmptyItems().forEach(out::add);
        out.addAll(cxl.pooledCards(slot));
        return out;
    }

    @Override
    public boolean hasBootableMedium() {
        return level != null && MachineMedia.of(this, level).installing(MediaKind.OS_INSTALL) != null;
    }

    @Override
    public int pendingInstallSlot() {
        final int slot = soleComputerSlot();
        return slot < 0 ? IOsHost.NO_PENDING_INSTALL
                : unitState(slot).pendingInstallSlot;
    }

    @Override
    @Nullable
    public OsInstallJob installing() {
        final int slot = soleComputerSlot();
        return slot < 0 ? null : unitState(slot).installing;
    }

    @Override
    public void setInstalling(@Nullable
                              final OsInstallJob job) {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).installing = job;
            flushConsole(slot);
            setChanged();
        }
    }

    @Override
    @Nullable
    public InstallerFlow installer() {
        final int slot = soleComputerSlot();
        if (slot < 0) {
            return null;
        }
        final UnitState state = unitState(slot);
        /*
         * Built back from the answers the first time it is asked for after a reload, since the disks and the
         * desktops it offers are read off the world and a rack is loaded before it can reach one.
         */
        if (state.installer == null && state.installerMemo != null && getLevel() instanceof ServerLevel level) {
            final CompoundTag memo = state.installerMemo;
            state.installerMemo = null;
            final OsDef system = OsRegistry.getOs(
                    ResourceLocation.tryParse(memo.getString("Os")));
            if (system != null) {
                state.installer = Installers.restored(unitHost(slot), level, system, memo);
                Installers.restorePlacement(memo, state.installer);
            }
        }
        return state.installer;
    }

    @Override
    public void setInstaller(@Nullable
                             final InstallerFlow flow) {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).installer = flow;
            unitState(slot).installerMemo = null;
            unitState(slot).phases.wipeGlass(MonitorSessionMenu.Phase.INSTALLER);
            flushConsole(slot);
            setChanged();
        }
    }

    @Override
    public boolean keepsInstalls() {
        return true;
    }

    @Override
    public boolean onScreen() {
        // The switch shows one machine at a time, so only the bay it is on is the one being looked at.
        final int slot = soleComputerSlot();
        return slot >= 0 && (!hasKvmSwitch() || activeChannel() == slot);
    }

    @Override
    public void markChanged() {
        setChanged();
    }

    /** What the server the rack is addressing stores changed: the network's index reads its bay again. */
    @Override
    public void storageChanged() {
        markStorageChanged(soleComputerSlot());
        setChanged();
    }

    /** The installer's answers as they are written onto the Server item, or null when the bay is in none. */
    @Nullable
    private static CompoundTag installerPages(final UnitState state) {
        if (state.installer == null) {
            return state.installerMemo;
        }
        final CompoundTag pages = new CompoundTag();
        pages.putString("Os", state.installer.systemId());
        pages.putInt("Copy", state.installer.copyTicks());
        pages.putInt("Stage", state.installer.stageIndex());
        pages.putInt("Slot", state.installer.targetSlot());
        pages.putString("Name", state.installer.computerName());
        pages.putString("Desktop", state.installer.desktopId());
        pages.putInt("Erase", state.installer.eraseSlot());
        pages.putBoolean("Ports", state.installer.portsSelected());
        pages.putBoolean("UseMirror", state.installer.useMirror());
        pages.putBoolean("Cron", state.installer.cronEnabled());
        pages.putBoolean("Sshd", state.installer.sshdEnabled());
        pages.putInt("Options", state.installer.options());
        Installers.savePlacement(pages, state.installer);
        return pages;
    }

    @Override
    public void setPendingInstallSlot(final int value) {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).pendingInstallSlot = value;
            flushConsole(slot); // goes with the Server item, like the rest of the machine's session
            setChanged();
        }
    }

    @Override
    @Nullable
    public ResourceLocation bootedDesktopId() {
        final int slot = soleComputerSlot();
        return slot < 0 ? null : unitState(slot).bootedDesktopId;
    }

    @Override
    public void setBootedDesktopId(@Nullable final ResourceLocation id) {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).bootedDesktopId = id;
            flushConsole(slot);
            setChanged();
        }
    }

    @Override
    public List<OpenWindow> openWindows() {
        final int slot = soleComputerSlot();
        return slot < 0 ? List.of() : List.copyOf(unitState(slot).openWindows);
    }

    @Override
    public void setOpenWindows(final List<OpenWindow> windows) {
        final int slot = soleComputerSlot();
        if (slot < 0) {
            return;
        }
        final UnitState state = unitState(slot);
        final List<OpenWindow> before = List.copyOf(state.openWindows);
        state.openWindows.clear();
        for (final OpenWindow window : OpenWindow.numbered(windows)) {
            if (state.openWindows.size() >= OpenWindow.MAX) {
                break;
            }
            state.openWindows.add(window);
        }
        ClosedTerminals.end(state.console, programs(), state.openWindows);
        /*
         * The server's item is written at once when a program opens or closes. A page typed on or a window moved is
         * told several times a second, and waits for the rack to be saved, which writes every server it holds.
         */
        if (!programsOf(before).equals(programsOf(state.openWindows))) {
            flushConsole(slot);
        }
        setChanged();
        ComputerEvents.windows(unitHost(slot), before, List.copyOf(state.openWindows));
    }

    @Override
    public int desktopWorkspace() {
        final int slot = soleComputerSlot();
        return slot < 0 ? 0 : unitState(slot).desktopWorkspace;
    }

    @Override
    public void setDesktopWorkspace(final int workspace) {
        final int slot = soleComputerSlot();
        if (slot < 0) {
            return;
        }
        unitState(slot).desktopWorkspace = WorkspaceSet.clampIndex(workspace);
        flushConsole(slot);
        setChanged();
    }

    @Override
    public void setNeedsPost(final boolean value) {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).phases.setNeedsPost(value);
            if (value) {
                MachineJournals.goodbye(unitHost(slot), true);
                endRun(slot);
            }
            /*
             * Write it through immediately: the flag lives on the Server item, and a world that unloads
             * before the next save would otherwise forget that this machine had finished booting.
             */
            flushConsole(slot);
            setChanged();
        }
    }

    /*
     * The machine's kernel: a server follows the rule of its system as every computer does. Frames goes down on its
     * page, a Unix kernel ends what holds the most and panics with nothing left to end, and the earliest systems
     * refuse. Each machine in the rack has its own, and every call is pinned to the machine it is for.
     */

    /** Whether the switch of the machine's bay is on. */
    @Override
    public boolean isManualOn() {
        final int slot = soleComputerSlot();
        return slot >= 0 && bayPowerOn(slot);
    }

    /** Whether the machine's parts make a computer, which a server's always do while it is in the rack. */
    @Override
    public boolean buildValid() {
        final ComputerBuild build = soleBuild();
        return build != null && build.isPowered();
    }

    /** The machine closes down for that long on a crash, everything it was running ending with it. */
    @Override
    public void goDown(final long now, final int ticks) {
        final int slot = soleComputerSlot();
        if (slot < 0) {
            return;
        }
        final UnitState state = unitState(slot);
        state.phases.beginDown(now, ticks);
        // Whatever was running in front of its terminal goes down with it, unfinished.
        endRun(slot);
        flushConsole(slot);
        setChanged();
    }

    @Override
    public boolean goingDown() {
        final int slot = soleComputerSlot();
        return slot >= 0 && unitState(slot).phases.goingDown();
    }

    @Override
    public int downTotal() {
        final int slot = soleComputerSlot();
        return slot < 0 ? 0 : unitState(slot).phases.downTotal();
    }

    @Override
    public int downRemaining() {
        final int slot = soleComputerSlot();
        return slot < 0 || level == null ? 0 : unitState(slot).phases.downRemaining(level.getGameTime());
    }

    @Override
    public boolean crash(final CrashCause cause, final CrashPages.Moment moment) {
        return onKernel(false, (kernel, server) -> kernel.crash(this, server, cause, moment));
    }

    @Override
    public boolean memoryShort(final String program, final int needMb) {
        return onKernel(false, (kernel, server) -> kernel.memoryShort(this, server, program, needMb));
    }

    @Override
    public boolean killsForMemory() {
        return onKernel(false, (kernel, server) -> kernel.killsForMemory(this));
    }

    @Override
    public boolean askingForMemory() {
        return onKernel(false, (kernel, server) -> kernel.asking());
    }

    @Override
    public void forceQuit(final List<String> tokens) {
        onKernel(null, (kernel, server) -> {
            kernel.forceQuit(this, server, tokens);
            return null;
        });
    }

    @Override
    public void weighMemory() {
        onKernel(null, (kernel, server) -> {
            kernel.weigh(this, server);
            return null;
        });
    }

    @Override
    public List<String> memoryLog() {
        final int slot = soleComputerSlot();
        return slot < 0 ? List.of() : unitState(slot).kernel.memoryLog();
    }

    /** The Σ# programs of the machine the monitor shows, or of the one a caller is addressing; null with none. */
    @Override
    @Nullable
    public MachinePrograms programs() {
        final int slot = soleComputerSlot();
        if (consoleOf(slot) == null) {
            return null;
        }
        final GuestSpaces.Space guest = focusedGuest();
        return guest != null ? guest.programs() : unitState(slot).host.programs();
    }

    /** What the programs of that machine reach through it, with the rack addressing it while they run. */
    @Override
    @Nullable
    public MachineServices services() {
        final int slot = soleComputerSlot();
        if (consoleOf(slot) == null) {
            return null;
        }
        final GuestSpaces.Space guest = focusedGuest();
        return guest != null ? guest.services() : unitState(slot).host.services();
    }

    /** Runs {@code body} with the server the rack is addressing answering as its guest {@code guest}. */
    @Override
    public <T> T asGuest(final GuestKey guest, final Supplier<T> body) {
        final int slot = soleComputerSlot();
        return slot < 0 ? body.get() : unitState(slot).guests.within(this, guest, body);
    }

    /** Opens the console of a guest of the server the rack is addressing in a player's window. */
    @Override
    public boolean openGuestConsole(final GuestKey guest, final ServerPlayer viewer, final int window,
                                    final IHostAddress at) {
        final int slot = soleComputerSlot();
        return slot >= 0 && unitState(slot).guests.openConsole(this, guest, viewer, window, at);
    }

    /** The folder the guest in focus of the server the rack is addressing keeps its files in, null for none. */
    @Override
    @Nullable
    public String guestRoot() {
        final GuestSpaces.Space guest = focusedGuest();
        return guest == null ? null : guest.root();
    }

    /** The memory the guest in focus of the server the rack is addressing was given, 0 for none. */
    @Override
    public int guestMemoryMb() {
        final GuestSpaces.Space guest = focusedGuest();
        return guest == null ? 0 : guest.memoryMb();
    }

    /* The guest in focus of the server the rack is addressing, null while it answers as itself. */
    @Nullable
    private GuestSpaces.Space focusedGuest() {
        final int slot = soleComputerSlot();
        return slot < 0 ? null : unitState(slot).guests.focused();
    }

    /** What a system a player wrote has said while running on that machine (computers/docs/design/player-systems.md). */
    @Override
    @Nullable
    public SystemRun systemRun() {
        final int slot = soleComputerSlot();
        return consoleOf(slot) == null ? null : unitState(slot).systemRun;
    }

    /** A server in a rack runs a system a player wrote, as any computer does. */
    @Override
    public boolean runsPlayerSystems() {
        return true;
    }

    @Override
    public boolean serviceEnded(final ResourceLocation service) {
        final int slot = soleComputerSlot();
        return slot >= 0 && unitState(slot).kernel.serviceEnded(service);
    }

    @Override
    public void endService(final ResourceLocation service) {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).kernel.endService(service);
            flushConsole(slot);
            setChanged();
        }
    }

    @Override
    public void startService(final ResourceLocation service) {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).kernel.startService(service);
            flushConsole(slot);
            setChanged();
        }
    }

    /** The jobs left with the server the rack is addressing, or with its guest in focus. */
    @Override
    public List<MachineJobs.Job> listedJobs() {
        final JobTools jobs = jobsInFocus();
        return jobs == null ? List.of() : jobs.listed(console());
    }

    @Override
    public boolean stopJob(final int id) {
        final JobTools jobs = jobsInFocus();
        final boolean stopped = jobs != null && jobs.stop(console(), id, level == null ? 0L : level.getGameTime());
        if (stopped) {
            flushConsole(soleComputerSlot());
            setChanged();
        }
        return stopped;
    }

    /* What the jobs of the server the rack is addressing left running, or of its guest in focus; null for no server. */
    @Nullable
    private JobTools jobsInFocus() {
        final int slot = soleComputerSlot();
        if (slot < 0) {
            return null;
        }
        final GuestSpaces.Space guest = focusedGuest();
        return guest == null ? unitState(slot).jobs : guest.jobs();
    }

    @Override
    public void systemCameUp() {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            unitState(slot).kernel.cameUp(this);
        }
        // The self-test on the way up warned of the cabinet's last trip; once a system is up, that is said.
        heat.warned();
    }

    @Override
    @Nullable
    public CrashPage crashPage() {
        final int slot = soleComputerSlot();
        return slot < 0 || level == null ? null : unitState(slot).kernel.page(level.getGameTime());
    }

    @Override
    public int crashRemaining() {
        final int slot = soleComputerSlot();
        return slot < 0 || level == null ? 0 : unitState(slot).kernel.remaining(level.getGameTime());
    }

    @Override
    public boolean crashHeld() {
        final int slot = soleComputerSlot();
        return slot >= 0 && level != null && unitState(slot).kernel.held(level.getGameTime());
    }

    @Override
    public boolean crashEndsDark() {
        final int slot = soleComputerSlot();
        return slot >= 0 && unitState(slot).kernel.endsDark();
    }

    @Override
    public void crashKey() {
        onKernel(null, (kernel, server) -> {
            kernel.key(this, server);
            return null;
        });
    }

    /**
     * The machine's kernel ended things for their memory: whoever is at the rack's glass looking at that machine sees
     * the lines at its console and the windows close on its desktop. A server runs no program in front of its
     * terminal, so none is ever ended there.
     */
    @Override
    public void memoryFreed(final ServerLevel level, final List<String> lines, final List<String> windows,
                            final Set<Integer> frontKilled) {
        final int slot = soleComputerSlot();
        if (slot < 0) {
            return;
        }
        final List<ServerPlayer> watching = terminals.watching(level, slot);
        ClientReplication.kernelSays(watching, ClientReplication.keyboardOf(unitState(slot).console), lines);
        terminals.frontKilled(level, slot, frontKilled);
        ClientReplication.windowsEnded(watching, hostAddress(), windows);
    }

    @Override
    public void memoryAsked(final ServerLevel level, final List<MemoryAskPayload.Asked> programs) {
        final int slot = soleComputerSlot();
        if (slot >= 0) {
            ClientReplication.memoryAsked(terminals.watching(level, slot), hostAddress(), programs);
        }
    }

    /** Its own memory's buffer, and its CXL-pooled memory's at half: pooled memory answers about twice as slowly. */
    @Override
    public long ramBuffer() {
        final ComputerBuild build = soleBuild();
        return build == null ? 0L : build.ramBuffer() + cxl.pooledBufferItems(soleComputerSlot());
    }

    /** Its own memory and its CXL-pooled memory, both in full, as much as its programs can hold. */
    @Override
    public int ramTotalMb() {
        final ComputerBuild build = soleBuild();
        return build == null ? 0 : (int) Math.min(Integer.MAX_VALUE,
                build.ramBuffer() * RamLedger.MB_PER_BUFFER_ITEM + cxl.pooledMb(soleComputerSlot()));
    }

    /** The CXL pools' loans in this rack, as they stand. */
    public CxlLending.Loans cxlLoans() {
        return cxl.loans();
    }

    /** The memory pinned for the server in {@code row}, in megabytes, and the cards pinned for it. */
    public long cxlReserveMb(final int row) {
        return cxl.reserveOf(row).mb();
    }

    /** The cards pinned for the server in {@code row}. */
    public int cxlReserveCards(final int row) {
        return cxl.reserveOf(row).cards();
    }

    /**
     * Pins a reserve of the CXL pools for the server in {@code row}: {@code mb} megabytes of memory and {@code cards}
     * cards, lent whatever its demand.
     */
    public void pinCxlReserve(final int row, final long mb, final int cards) {
        cxl.pin(row, new RackCxl.Reserve(Math.max(0L, mb), Math.max(0, cards)));
        setChanged();
    }

    /** The memory lent to the server in {@code row} over CXL, in megabytes. */
    public long cxlPooledMb(final int row) {
        return cxl.pooledMb(row);
    }

    /** The cards lent to the server in {@code row} over CXL. */
    public List<ItemStack> cxlPooledCards(final int row) {
        return cxl.pooledCards(row);
    }

    @Override
    public int maxCpuMhz() {
        final ComputerBuild build = soleBuild();
        if (build == null) {
            return 0;
        }
        int max = 0;
        for (final CpuSpec cpu : build.cpus()) {
            max = Math.max(max, cpu.freqMhz());
        }
        return max;
    }

    @Override
    public int totalVramMb() {
        final ComputerBuild build = soleBuild();
        return build == null ? 0 : build.effectiveVramMb();
    }

    @Override
    public int diskSlots() {
        final RackChassis chassis = ServerItem.chassisOf(soleServerStack());
        if (chassis == null) {
            return 0;
        }
        // A drive shelf right under the server adds its bays to the server's own.
        final List<RackLayout.Unit> mounted = mountedUnits();
        final RackLayout.Unit shelf = RackLayout.shelfUnder(RackLayout.unitAt(soleComputerSlot(), mounted), mounted);
        return chassis.driveSlots() + (shelf == null ? 0 : shelf.driveSlots());
    }

    @Override
    public ItemStack diskInSlot(final int slot) {
        final int top = soleComputerSlot();
        final int index = top < 0 ? -1 : driveSlotIndex(top, slot);
        return index < 0 ? ItemStack.EMPTY : frontSlots.getStackInSlot(index);
    }

    @Override
    public List<ItemStack> diskStacks() {
        final List<ItemStack> out = new ArrayList<>(diskSlots());
        for (int i = 0; i < diskSlots(); i++) {
            out.add(diskInSlot(i));
        }
        return out;
    }

    private void setDiskInSlot(final ItemStack stack, final int slot) {
        final int top = soleComputerSlot();
        final int index = top < 0 ? -1 : driveSlotIndex(top, slot);
        if (index >= 0) {
            // The drive stands where it stood, written over: nothing left its bay.
            reseating(() -> frontSlots.setStackInSlot(index, stack));
        }
    }

    @Override
    public ItemStack systemDisk() {
        final int row = soleComputerSlot();
        return row < 0 ? ItemStack.EMPTY : memory.systemDisk(row, diskSlots(), this::diskInSlot, bootDiskSlot());
    }

    @Override
    public int bootDiskSlot() {
        final int slot = soleComputerSlot();
        return slot < 0 ? -1 : unitState(slot).bootDiskSlot;
    }

    @Override
    public void setBootDiskSlot(final int slot) {
        final int top = soleComputerSlot();
        if (top >= 0) {
            unitState(top).bootDiskSlot = slot;
            setChanged();
        }
    }

    @Override
    public int defaultInstallSlot() {
        return OsDisks.defaultInstallSlot(
                diskSlots(), this::diskInSlot);
    }

    @Override
    public boolean formatDisk(final int slot) {
        // Asked before the format, after which the machine's system disk is another one.
        final boolean running = slot >= 0 && !diskInSlot(slot).isEmpty() && diskInSlot(slot) == systemDisk();
        // A disk of a software array leaves it as it is formatted, and the array goes on from the other one.
        if (slot >= 0) {
            MdArrays.diskLeaves(this, diskInSlot(slot), ItemStack.EMPTY);
        }
        final OsDisks.FormatResult result =
                OsDisks.formatDisk(
                        diskSlots(), this::diskInSlot, this::setDiskInSlot, slot);
        if (!result.formatted()) {
            return false;
        }
        final int top = soleComputerSlot();
        if (top >= 0 && unitState(top).bootDiskSlot == slot) {
            unitState(top).bootDiskSlot = -1;
        }
        // Only the system it runs takes its programs with it: another disk's old system is just erased.
        if (result == OsDisks.FormatResult.ERASED_SYSTEM && running && console() != null) {
            console().wipeSoftware();
        }
        setChanged();
        return true;
    }

    @Override
    public boolean installOs(final ResourceLocation osId) {
        return installOs(osId, -1);
    }

    @Override
    public boolean installOs(final ResourceLocation osId, final int preferredSlot) {
        // A system the unit's processor cannot run is put on none of its disks, as on a desk computer.
        final OsDef system = OsRegistry.getOs(osId);
        if (system != null && !runsSystem(system)) {
            return false;
        }
        final boolean installed = OsDisks.installOs(
                diskSlots(), this::diskInSlot, this::setDiskInSlot, osId, preferredSlot);
        // A system arrives with the packages it comes with, its desktop among them, on a server as on a desk computer.
        if (installed && system != null && console() != null && OsDisks.shipPackages(system, console())) {
            setChanged();
        }
        /* A network system arrives with its interface on, on a rack unit as on a desk computer. */
        if (installed && OsDisks.installBundledSpace(OsRegistry.getOs(osId), console())) {
            setChanged();
        }
        if (installed) {
            fields().syncToClients();
        }
        return installed;
    }

    @Override
    public boolean hasOs() {
        return !systemDisk().isEmpty();
    }

    @Override
    @Nullable
    public ResourceLocation installedOsId() {
        // The client copy holds no mounted servers: it answers from what the server last sent.
        if (level != null && level.isClientSide()) {
            return clientOs;
        }
        // A virtual machine in focus runs its own system; a zone runs its server's.
        final GuestSpaces.Space guest = focusedGuest();
        if (guest != null && guest.system() != null) {
            return guest.system();
        }
        final ItemStack disk = systemDisk();
        return OsDisks.systemOn(disk);
    }

    @Override
    @Nullable
    public OsDef installedOs() {
        final ResourceLocation osId = installedOsId();
        return osId == null ? null : OsRegistry.getOs(osId);
    }

    @Override
    @Nullable
    public ResourceLocation installedDesktopId() {
        return OsDisks.installedDesktopId(
                installedOs(), console());
    }

    @Override
    @Nullable
    public ResourceLocation installedSpaceId() {
        return OsDisks.installedSpaceId(installedOs(), console());
    }

    @Override
    public boolean validateOsSession() {
        final LiveInstallState live = liveInstall();
        /* Asked, never acted on: see the same method on a personal computer for why that matters. */
        return (live != null
                && LiveMedium.holding(level, this, live) != LiveMedium.Answer.GONE)
                || installedOsId() != null;
    }

    @Override
    public boolean settleLiveInstall() {
        final LiveInstallState live = liveInstall();
        if (live == null || LiveMedium.holding(level, this, live)
                != LiveMedium.Answer.GONE) {
            return false;
        }
        console().clearLiveInstall();
        setChanged();
        return true;
    }

    /** The live installation the mounted unit is running, or nothing when it is not running one. */
    @Nullable
    private LiveInstallState liveInstall() {
        final ComputerConsoleState console = console();
        return console == null ? null : console.liveInstall();
    }

    @Override
    @Nullable
    public ComputerConsoleState console() {
        final int slot = soleComputerSlot();
        if (slot < 0) {
            return null;
        }
        // A guest in focus has a system of its own, with its own hostname and its own programs installed.
        final GuestSpaces.Space guest = focusedGuest();
        return guest != null ? guest.console() : unitState(slot).console;
    }

    @Override
    public NodeUuid nodeUuid() {
        final NodeUuid acting = actingNode();
        if (acting != null) {
            return acting;
        }
        if (fallbackNode == null) {
            fallbackNode = NodeUuid.random();
        }
        return fallbackNode;
    }

    /**
     * The node of the server the rack acts for now, the one its screen is turned to or its only one; null when it acts
     * for none, where {@link #nodeUuid()} answers with a node of the cabinet's own.
     */
    @Nullable
    public NodeUuid actingNode() {
        final ItemStack stack = soleServerStack();
        return stack.getItem() instanceof ServerItem ? new NodeUuid(ensureNodeUuid(stack)) : null;
    }

    @Override
    @Nullable
    public NetworkUuid networkUuid() {
        final ItemStack stack = soleServerStack();
        if (!(stack.getItem() instanceof ServerItem)) {
            return null;
        }
        final UUID node = ServerItem.nodeUuid(stack);
        return node == null ? null : registered.get(node);
    }

    @Override
    public String customName() {
        return ServerItem.customName(soleServerStack());
    }

    @Override
    public void setCustomName(final String name) {
        final ItemStack stack = soleServerStack();
        if (stack.getItem() instanceof ServerItem) {
            ServerItem.setCustomName(stack, name);
            // The system on the server carries the same name, so renaming on either side renames both.
            final ComputerConsoleState console = consoleOf(soleComputerSlot());
            if (console != null) {
                console.setComputerName(ServerItem.customName(stack));
            }
            setChanged();
        }
    }

    @Override
    public int installedCpus() {
        final ComputerBuild build = soleBuild();
        return build == null ? 0 : build.cpus().size();
    }

    @Override
    public long systemDiskFreeWeight() {
        return OsDisks.systemDiskFreeWeight(systemDisk());
    }

    @Override
    public long systemDiskFreeMb() {
        final ItemStack disk = systemDisk();
        return OsDisks.systemDiskFreeWeight(disk)
                * EraStorage.mbPerItem(diskEra(disk))
                / StorageKey.MB_EQ_PER_ITEM;
    }

    @Override
    public long reservedByOs() {
        // One lookup of the system disk serves both the system and the era the system sits on.
        final ItemStack disk = systemDisk();
        final ResourceLocation osId =
                OsDisks.systemOn(disk);
        final OsDef os =
                osId != null ? OsRegistry.getOs(osId) : null;
        return os != null ? OsDisks.footprintItemsOn(disk, os, diskEra(disk))
                + OsDisks.programItemsOn(disk, osId, diskEra(disk)) : 0L;
    }

    /*
     * The bays belong to the cabinet, so the cabinet's era sets which disks they take, as a computer's era sets its
     * disk slots': a disk of that era or an older one. A disk made for a later machine has nothing to plug into.
     */
    private boolean fitsBay(final ItemStack stack) {
        final DiskSpec disk = HardwareRegistry.disk(stack);
        return disk != null && PartFitting.diskFits(disk, hostEra());
    }

    /** The era a disk was made for, which sets what an item and a system cost on it; standard for no disk. */
    private static Era diskEra(final ItemStack disk) {
        final DiskSpec spec = HardwareRegistry.disk(disk);
        return spec != null ? spec.era() : HardwareEra.STANDARD;
    }

    @Override
    @Nullable
    public Era installedEra() {
        final int mobo = ServerHardwareHandler.MOBO;
        final ItemContainerContents parts =
                ServerItem.hardware(soleServerStack());
        /*
         * A server's hardware is a data component, so its container is only as long as what was written
         * to it: an empty one has no slots at all and rejects even index 0. Never index it blindly.
         */
        if (mobo >= parts.getSlots()) {
            return null;
        }
        final MotherboardSpec board = HardwareRegistry.board(parts.getStackInSlot(mobo));
        return board != null ? board.era() : null;
    }

    @Override
    @Nullable
    public Era displayEra() {
        /*
         * The client copy of a rack holds no mounted servers, so the era has to travel to it: screens
         * that dress themselves by era (the boot sequence, the terminal bezel) render client-side.
         */
        if (level != null && level.isClientSide()) {
            return clientEra;
        }
        // A server with no board yet is dressed in its chassis's era, as a computer is in its case's.
        final Era board = installedEra();
        if (board != null) {
            return board;
        }
        final RackChassis chassis = ServerItem.chassisOf(soleServerStack());
        return chassis == null ? null : chassis.era();
    }

    // IComputerTerminalHost: the physical terminal's monitoring surface over the same machine.

    @Override
    public boolean computerRunning() {
        return isRunning();
    }

    @Override
    public boolean computerBuildValid() {
        return isRunning();
    }

    @Override
    public int networkLinkState() {
        return networkUuid() != null ? 1 : 0; // a rack server reads its network from the rack cable
    }

    /** Its processor's capacity, with what its graphics cards add to what a server sends out, under the throttle. */
    @Override
    public long orchestrationCapacity() {
        final ComputerBuild build = soleBuild();
        return build == null ? 0L : throttled(build.totalCapacity() + build.serverGpuBonus());
    }

    /** Applies the cabinet's thermal throttle to a machine's capacity. */
    public long throttled(final long capacity) {
        final double clock = heat.reading().clock();
        return clock >= 1.0 ? capacity : (long) (capacity * clock);
    }

    @Override
    public int computerQueues() {
        final ComputerBuild build = soleBuild();
        return build == null || !build.isPowered() ? 0 : build.parallelQueues();
    }

    @Override
    public long computerRamBuffer() {
        return ramBuffer();
    }

    /** What the parts of the machine the monitor shows draw, in watts; nothing without one. */
    @Override
    public int partsWatts() {
        final ComputerBuild build = soleBuild();
        return build == null ? 0 : build.powerDraw();
    }

    /** What they take from the line now, in watts: their draw, by how hard the server works, over its supply's. */
    @Override
    public int lineWatts() {
        final ComputerBuild build = soleBuild();
        return build == null ? 0 : (int) Math.ceil(ComputerEnergy.lineWatts(
                ComputerLoad.drawn(build.powerDraw(), bayLoad(soleComputerSlot())), build.psu()));
    }

    @Override
    public String machineId() {
        final ItemStack stack = soleServerStack();
        final UUID node = stack.getItem() instanceof ServerItem ? ServerItem.nodeUuid(stack) : null;
        if (node == null) {
            return "";
        }
        final RackChassis chassis = ServerItem.chassisOf(stack);
        return NetworkEvents.machineId(chassis == null ? HostScope.SERVER : chassis.computer().machine(),
                new NodeUuid(node));
    }

    @Override
    public int networkServerCount() {
        final NetworkUuid network = networkUuid();
        if (network == null || !(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        return NetworkSystem.get(serverLevel).serversOf(network).size();
    }

    @Override
    public int cpuSlots() {
        final ComputerBuild build = soleBuild();
        final RackChassis chassis = ServerItem.chassisOf(soleServerStack());
        return build == null || chassis == null ? 0
                : Math.min(build.motherboard().cpuSlots(), chassis.maxCpus());
    }

    @Override
    public int installedRam() {
        final ComputerBuild build = soleBuild();
        return build == null ? 0 : build.rams().size();
    }

    @Override
    public int ramSlots() {
        final ComputerBuild build = soleBuild();
        // A server board can have more memory slots than a server's case holds modules; the case is what counts.
        return build == null ? 0 : Math.min(build.motherboard().ramSlots(), ServerHardwareHandler.RAM);
    }

    @Override
    public int installedGpus() {
        final ComputerBuild build = soleBuild();
        return build == null ? 0 : build.gpus().size();
    }

    @Override
    public int gpuSlots() {
        final ComputerBuild build = soleBuild();
        final RackChassis chassis = ServerItem.chassisOf(soleServerStack());
        return build == null || chassis == null ? 0
                : Math.min(build.motherboard().pcieSlots(), chassis.maxPcie());
    }

    @Override
    public int installedDisks() {
        int count = 0;
        for (final ItemStack disk : diskStacks()) {
            if (DriveVolumes.isDisk(disk)) {
                count++;
            }
        }
        return count;
    }

    @Override
    public LocalStore localStore() {
        final int slot = soleComputerSlot();
        if (slot < 0) {
            // No addressable computer: like the disks and the console, the local store is empty, not row 0's.
            return new LocalStore(List.of(), () -> {
            });
        }
        return new LocalStore(
                claimedDriveStacks(slot), () -> {
                    markStorageChanged(slot);
                    setChanged();
                });
    }

    /*
     * What may be stored on the drives of the server addressed: what its bay lends, which leaves the room of its
     * system out already, save over an array, whose one volume is the size its mode makes it.
     */
    private long netStorageItems() {
        final int slot = soleComputerSlot();
        if (slot < 0) {
            return 0L;
        }
        final long lent = bayStorageItems(slot);
        return raidModeOf(slot) == RaidMode.NONE ? lent : Math.max(0L, lent - reservedByOs());
    }

    @Override
    public long localStorageUsed() {
        return localStore().used();
    }

    @Override
    public long localStorageCapacity() {
        return netStorageItems();
    }

    @Override
    public IDataSink localStorage() {
        return new StoreSink(localStore());
    }

    @Override
    public int usableStorageSlots() {
        final long capacity = netStorageItems();
        return capacity <= 0 ? 0 : (int) Math.min(27, (capacity + 63) / 64);
    }

    @Override
    public boolean isMainframeHost() {
        return false;
    }

    // IPeripheralOwnerSupport: monitors and media readers cable to the rack itself.

    @Override
    public PeripheralPorts peripheralPorts() {
        return linkedPeripherals.ports();
    }

    @Override
    public void markPeripheralChange() {
        setChanged();
    }

    @Override
    public int ports(final PortKind kind) {
        /*
         * Cabling a monitor to the cabinet only needs SOME machine with ports, and which one the screen
         * ends up showing is the KVM's business, decided when the player uses the monitor. Reading
         * the active machine here would refuse the cable outright on a rack that merely lacks a
         * switch, and blame the hardware for it.
         */
        int ports = 0;
        for (final int slot : computerSlots()) {
            final ComputerBuild build = buildAt(slot);
            if (build != null) {
                ports = Math.max(ports, MachinePorts.of(build, kind));
            }
        }
        return ports;
    }

    @Override
    public Set<Long> occupiedPositions(final long ownerPos) {
        // A peripheral cable may touch any block of the host, not just the origin.
        final BlockState state = getBlockState();
        if (!state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            return Set.of(ownerPos);
        }
        final Direction facing = state.getValue(
                HorizontalDirectionalBlock.FACING);
        final Set<Long> positions = new HashSet<>();
        for (final BlockPos p : footprint(BlockPos.of(ownerPos), facing)) {
            positions.add(p.asLong());
        }
        return positions;
    }

    private void loadRack(final CompoundTag tag, final HolderLookup.Provider registries) {
        cxl.load(tag);
        servers.deserializeNBT(registries, tag.getCompound("Servers"));
        resizeAfterLoad(servers, CAPACITY_U);
        // Loading replaces the units without telling the handler's change hook, so what was kept of them goes.
        mountedCache = null;
        memory.unitsChanged();
        Arrays.fill(buildCached, false);
        frontSlots.deserializeNBT(registries, tag.getCompound("FrontSlots"));
        resizeAfterLoad(frontSlots, CAPACITY_U * RackLayout.SLOTS_PER_U);
        linkedPeripherals.load(tag);
        bayPowerOff = tag.getInt("BayPowerOff");
        final long[] upSince = tag.getLongArray("BayUpSince");
        Arrays.fill(bayUpSince, 0L);
        System.arraycopy(upSince, 0, bayUpSince, 0, Math.min(upSince.length, CAPACITY_U));
        servicePanelOff = tag.getBoolean("ServicePanelOff");
        // The machine the monitor was switched to; activeChannel() still falls back if that row is empty now.
        activeChannel = tag.getInt("ActiveChannel");
        arrays.load(tag);
        ups.load(tag);
    }

    /*
     * ItemStackHandler.deserializeNBT resizes the handler to the persisted Size, so a rack saved
     * under the old 4-bay layout would come back too small and out-of-range the rack-unit loops.
     * Re-expand it, keeping whatever fits (this is a size fixup, not a data migration).
     */
    private static void resizeAfterLoad(final ItemStackHandler handler, final int size) {
        if (handler.getSlots() == size) {
            return;
        }
        final NonNullList<ItemStack> kept = NonNullList.withSize(size, ItemStack.EMPTY);
        for (int i = 0; i < Math.min(handler.getSlots(), size); i++) {
            kept.set(i, handler.getStackInSlot(i));
        }
        handler.setSize(size);
        for (int i = 0; i < size; i++) {
            handler.setStackInSlot(i, kept.get(i));
        }
    }

    private void saveRack(final CompoundTag tag, final HolderLookup.Provider registries) {
        cxl.save(tag);
        /*
         * Each Server item names its machine's session in the world's save, so the live sessions are written there
         * before the stacks themselves are serialized.
         */
        flushConsoles();
        tag.put("Servers", servers.serializeNBT(registries));
        tag.put("FrontSlots", frontSlots.serializeNBT(registries));
        linkedPeripherals.save(tag);
        tag.putInt("BayPowerOff", bayPowerOff);
        tag.putLongArray("BayUpSince", bayUpSince);
        tag.putBoolean("ServicePanelOff", servicePanelOff);
        tag.putInt("ActiveChannel", activeChannel);
        arrays.save(tag);
        ups.save(tag);
    }

    /*
     * The era of the machine the monitor is currently showing, as last received from the server. Only
     * ever written on the client; the server always answers from the mounted hardware itself.
     */
    @Nullable
    private Era clientEra;

    /*
     * The system the machine the monitor is showing boots, as last received from the server: a help program on it
     * opens the book written for that system, and its files find the system's own desktop folder.
     */
    @Nullable
    private ResourceLocation clientOs;

    /** The client's copy of whether the rack is on a network; the server answers from its registered nodes. */
    private boolean clientNetworked;

    @Override
    public boolean networkAttached() {
        return level != null && level.isClientSide ? clientNetworked : networkUuid() != null;
    }

    /** Sends the active channel's era to watching clients, so era-dressed screens match the machine. */
    private void syncDisplayEra() {
        fields().syncToClients();
    }

    /*
     * A tick of what the powered bays draw: the store sized to a second of what every mounted supply can give, and
     * every powered machine going dark at once when the cabinet runs without the energy for the tick, as a rack whose
     * feed is cut does.
     */
    private void drawEnergy(final ServerLevel level) {
        if (level.getGameTime() % MachineReadings.SAMPLE_TICKS == 0L) {
            // What the programs open on each server ask of its graphics card, worked out once a second.
            unitStates.forEach((slot, unit) -> unit.host.load().drawing(ProcessTable.drawingAsked(unitHost(slot))));
        }
        // Each server's last tick of work becomes how hard it works, which it draws and heats the cabinet by.
        unitStates.values().forEach(unit -> unit.host.load().turn());
        // A lit holographic projection keeps the server it shows working this tick, as it does a desk computer.
        if (isRunning()) {
            reportLoad(soleComputerSlot(), VideoMemory.hologramLoad(level, this));
        }
        double supplies = 0.0;
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            final ComputerBuild build = buildAt(slot);
            if (build != null) {
                supplies += ComputerEnergy.lineWatts(build.psu().wattage(), build.psu());
            }
        }
        // A Rack UPS charges its battery from the line too, a tick of it on top of what the machines take.
        final UpsRating rating = upsRating();
        // With no supply in it the cabinet kept nothing, so its first one is not judged before the line had a tick.
        final boolean firstSupply = energy.store().capacity() <= 0L;
        energy.sizeFor(supplies, rating == null ? 0L : rating.chargePerTick());
        final double drawn = drawnWatts();
        final UpsReading.Mode was = ups.mode();
        final UpsReading.Mode mode = ups.carry(rating, energy, drawn);
        if (drawn > 0.0 && !energy.draw(drawn) && !firstSupply) {
            // A battery that ran out took the power with it, which no wavering line did.
            final boolean wavering = mode != UpsReading.Mode.ON_BATTERY && energy.wavering();
            for (int slot = 0; slot < CAPACITY_U; slot++) {
                final ComputerBuild build = buildAt(slot);
                if (build != null && build.isPowered() && bayPowerOn(slot)) {
                    bayPowerLost(level, slot, wavering);
                }
            }
        }
        ups.charge(rating, energy, drawn);
        energy.settle();
        if (mode == UpsReading.Mode.ON_BATTERY && was != UpsReading.Mode.ON_BATTERY) {
            forEachRunningBay(slot -> {
                UpsNotices.onBattery(hostAddress(), unitHost(slot), terminals.watching(level, slot),
                        ClientReplication.keyboardOf(unitState(slot).console), ups.reading(rating, drawn));
                logBayAlert(level, slot, EventLevel.WARN, AlertKind.UPS, NetworkEvents.ON_UPS.text());
                JscEvents.awardOperator(this, JscEvents.UPS_CARRIED);
            });
        }
        if (ups.low(rating)) {
            // As real UPS software does: the systems shut themselves down cleanly before the battery runs out.
            forEachRunningBay(slot -> {
                logBay(level, slot, EventLevel.WARN, UpsNotices.LOG_SHUTDOWN.text());
                unitHost(slot).shutDown();
            });
        }
        syncUps(rating, drawn);
    }

    /** The UPS the rack's units make up, or null without a Rack UPS. */
    @Nullable
    private UpsRating upsRating() {
        return memory.supplies(servers::getStackInSlot).ups();
    }

    /** How the rack's UPS stands, on either side: none without a Rack UPS. */
    public UpsReading upsReading() {
        if (level != null && level.isClientSide()) {
            return ups.shown();
        }
        return ups.reading(upsRating(), drawnWatts());
    }

    /** The rack's UPS by name, the first Rack UPS mounted in it; empty without one. */
    @Override
    public Text upsName() {
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            final ItemStack unit = servers.getStackInSlot(slot);
            if (RackUnitItem.is(unit, RackUnitItem.Kind.RACK_UPS)) {
                return GameText.of(unit.getHoverName());
            }
        }
        return Text.EMPTY;
    }

    /** The power supply of the server the rack addresses, which carries its wear; empty for none. */
    @Override
    public ItemStack psuStack() {
        return ServerItem.psu(soleServerStack());
    }

    /** Sets what the rack's UPS battery holds: a working abandoned building's charged, or a test's outage to start. */
    public void setUpsCharge(final long joules) {
        ups.setCharge(joules);
    }

    /*
     * Tells the players who see the cabinet how its UPS stands when that changes: where the power comes from, a
     * percent of charge, or a minute of what is left.
     */
    private void syncUps(@Nullable final UpsRating rating, final double drawn) {
        if (ups.shownChanged(ups.reading(rating, drawn))) {
            fields().syncToClients();
        }
    }

    /* Runs {@code body} for every bay whose machine is switched on and runs. */
    private void forEachRunningBay(final IntConsumer body) {
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            final ComputerBuild build = buildAt(slot);
            if (build != null && build.isPowered() && bayPowerOn(slot)) {
                body.accept(slot);
            }
        }
    }

    private void energyChanged() {
        if (level != null) {
            level.blockEntityChanged(worldPosition);
        }
    }

    /*
     * The power went from under the machine in {@code slot}: a line that still brought something, only too little,
     * brings its system down on its red page first; either way it goes dark at once, and the network's log says why.
     */
    private void bayPowerLost(final ServerLevel level, final int slot, final boolean wavering) {
        final boolean writing = unitState(slot).phases.systemMounted();
        bayStopsSuddenly(slot, wavering ? CrashCause.UNSTABLE_POWER : null, CrashPages.Moment.none());
        logBay(level, slot, EventLevel.ERROR,
                (wavering ? NetworkEvents.UNSTABLE_POWER : NetworkEvents.POWER_LOST).text());
        if (writing) {
            cutOffMidWrite(level, slot);
        }
    }

    /*
     * A server whose power went at once may keep broken what its drives were writing, each by the thermal trip's
     * chance; a journal or copy-on-write recovers at the next start as it always does.
     */
    private void cutOffMidWrite(final ServerLevel level, final int slot) {
        final int hit = corruptBay(slot, Corruption.TRIP_SHARE, Corruption.TRIP_CHANCE, level.random);
        if (hit > 0) {
            logBay(level, slot, EventLevel.ERROR, NetworkEvents.DISKS_CORRUPTED.with(hit));
        }
    }

    /*
     * The machine in {@code slot} goes dark suddenly: its system goes down on the page {@code cause} has first, when it
     * has one, and the disks it had in use are left to be checked at its next start.
     */
    private void bayStopsSuddenly(final int slot, @Nullable final CrashCause cause, final CrashPages.Moment moment) {
        // Asked before the page, which takes the system down and with it the sign that it was up.
        final boolean mounted = unitState(slot).phases.systemMounted();
        if (cause != null) {
            asUnit(slot, () -> crash(cause, moment));
        }
        if (mounted) {
            DiskChecks.markUnclean(unitHost(slot));
            // A system with no page to go down on fell all the same.
            MachineJournals.fell(unitHost(slot), cause, moment);
        }
        bayDark(slot);
        // What it stored left the network with it, and the orders that need it wait: the log says so.
        if (seatsServers() && level instanceof ServerLevel server && bayStorageMb(slot) > 0L) {
            logBay(server, slot, EventLevel.WARN, NetworkEvents.STORAGE_DARK.text());
        }
    }

    /* The machine in {@code slot} goes dark at once: its switch off, whatever it ran ended, with no goodbye. */
    private void bayDark(final int slot) {
        bayPowerOff |= 1 << slot;
        unitState(slot).phases.powered(false);
        endRun(slot);
        flushConsole(slot);
        setChanged();
    }

    /* Writes {@code message} into the network's log under the machine in {@code slot}. */
    void logBay(final ServerLevel level, final int slot, final EventLevel what, final Text message) {
        final ItemStack stack = servers.getStackInSlot(slot);
        final UUID node = stack.getItem() instanceof ServerItem ? ServerItem.nodeUuid(stack) : null;
        if (node != null) {
            // A server gone dark has left the network it ran on, which is the cabinet's: it is written down there.
            final NetworkUuid network = registered.containsKey(node) ? registered.get(node) : cableNetwork;
            NetworkEvents.record(level, network, what, new NodeUuid(node), machineNameIn(slot), message);
        }
    }

    /* The same, telling the network's portables that take alerts of {@code kind} too. */
    private void logBayAlert(final ServerLevel level, final int slot, final EventLevel what, final AlertKind kind,
                             final Text message) {
        final ItemStack stack = servers.getStackInSlot(slot);
        final UUID node = stack.getItem() instanceof ServerItem ? ServerItem.nodeUuid(stack) : null;
        if (node != null) {
            final NetworkUuid network = registered.containsKey(node) ? registered.get(node) : cableNetwork;
            NetworkEvents.alert(level, network, what, kind, new NodeUuid(node), machineNameIn(slot), message);
        }
    }

    /**
     * What the network's log calls the machine in {@code slot}: the name it was given, or its kind's mark and its short
     * id ({@code SRV-96174f}); empty for a bay with no server that has joined a network yet.
     */
    public String machineNameIn(final int slot) {
        final ItemStack stack = servers.getStackInSlot(slot);
        final UUID node = stack.getItem() instanceof ServerItem ? ServerItem.nodeUuid(stack) : null;
        if (node == null) {
            return "";
        }
        final RackChassis chassis = ServerItem.chassisOf(stack);
        return NetworkEvents.machineName(ServerItem.customName(stack),
                chassis == null ? HostScope.SERVER : chassis.computer().machine(), new NodeUuid(node));
    }

    /*
     * Each running machine's supply wears for the time it has been on, once a minute and when it stops, twice as fast
     * while the cabinet's heat slows its machines. Degraded or short of a unit, the network's log warns; failed,
     * its system goes down on its red page, the machine goes dark and its switch brings nothing up until the supply is
     * replaced.
     */
    private void wearPsus(final ServerLevel level) {
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            final ComputerBuild build = buildAt(slot);
            final boolean running = build != null && build.isPowered() && bayPowerOn(slot);
            final long ticks = psuClocks[slot].due(level.getGameTime(), running);
            if (ticks <= 0L || build == null) {
                continue;
            }
            if (shelfFed(slot)) {
                continue; // the Power Shelf feeds it: its own supply carries nothing
            }
            final ItemStack server = servers.getStackInSlot(slot);
            final ItemStack psu = ServerItem.psu(server);
            final PsuWearing.Outcome worn = PsuWearing.wear(psu, build.powerDraw(), ticks,
                    heat.reading().slowed(), level.random);
            if (worn == null) {
                continue;
            }
            ServerItem.replacePsu(server, psu);
            energyChanged();
            final String supply = psu.getHoverName().getString();
            if (worn.failedNow()) {
                final boolean writing = unitState(slot).phases.systemMounted();
                bayStopsSuddenly(slot, CrashCause.POWER_SUPPLY, CrashPages.Moment.hardware(supply));
                logBayAlert(level, slot, EventLevel.ERROR, AlertKind.POWER, PsuTexts.LOG_FAILED.with(supply));
                JscEvents.awardOperator(this, JscEvents.PSU_FAILED);
                if (writing) {
                    cutOffMidWrite(level, slot);
                }
            } else if (worn.unitLost()) {
                JscEvents.awardOperator(this, JscEvents.PSU_UNIT_LOST);
                logBayAlert(level, slot, EventLevel.WARN, AlertKind.POWER, PsuTexts.LOG_UNIT_FAILED.with(
                        worn.after().failedUnits(worn.spec()), worn.spec().units(), supply));
            } else if (worn.degradedNow()) {
                logBayAlert(level, slot, EventLevel.WARN, AlertKind.POWER, PsuTexts.LOG_DEGRADED.with(supply,
                        PsuTexts.percent(worn.after().worst(worn.spec()))));
            }
        }
        wearShelf(level);
    }

    /*
     * The Power Shelf wears as a redundant supply of its four units does, for what the AI Servers it feeds draw while
     * any of them runs (computers/docs/design/ai.md): a unit failing leaves the others carrying the load, and when the
     * last fails every AI Server it feeds goes down at once, none coming up until the shelf is replaced.
     */
    private void wearShelf(final ServerLevel level) {
        final int shelfSlot = shelfSlot();
        int watts = 0;
        boolean running = false;
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            final ComputerBuild build = buildAt(slot);
            if (shelfSlot >= 0 && shelfFed(slot) && build != null && build.isPowered() && bayPowerOn(slot)) {
                running = true;
                watts += build.powerDraw();
            }
        }
        final long ticks = shelfClock.due(level.getGameTime(), running);
        if (ticks <= 0L || shelfSlot < 0) {
            return;
        }
        final ItemStack shelf = servers.getStackInSlot(shelfSlot);
        final PsuWearing.Outcome worn = PsuWearing.wear(shelf, SHELF_SUPPLY, watts, ticks, heat.reading().slowed(),
                level.random);
        if (worn == null) {
            return;
        }
        setChanged();
        final String name = shelf.getHoverName().getString();
        for (int slot = 0; slot < CAPACITY_U; slot++) {
            if (!shelfFed(slot) || !bayPowerOn(slot)) {
                continue;
            }
            if (worn.failedNow()) {
                final boolean writing = unitState(slot).phases.systemMounted();
                bayStopsSuddenly(slot, CrashCause.POWER_SUPPLY, CrashPages.Moment.hardware(name));
                logBayAlert(level, slot, EventLevel.ERROR, AlertKind.POWER, PsuTexts.LOG_FAILED.with(name));
                if (writing) {
                    cutOffMidWrite(level, slot);
                }
            } else if (worn.unitLost()) {
                logBayAlert(level, slot, EventLevel.WARN, AlertKind.POWER, PsuTexts.LOG_UNIT_FAILED.with(
                        worn.after().failedUnits(worn.spec()), worn.spec().units(), name));
            } else if (worn.degradedNow()) {
                logBayAlert(level, slot, EventLevel.WARN, AlertKind.POWER, PsuTexts.LOG_DEGRADED.with(name,
                        PsuTexts.percent(worn.after().worst(worn.spec()))));
            }
        }
        if (worn.failedNow()) {
            JscEvents.awardOperator(this, JscEvents.PSU_FAILED);
        } else if (worn.unitLost()) {
            JscEvents.awardOperator(this, JscEvents.PSU_UNIT_LOST);
        }
        energyChanged();
    }

    /* The bay the Power Shelf is seated in, or -1 for none. */
    private int shelfSlot() {
        if (rackType() != RackChassis.RackType.AI) {
            return -1;
        }
        for (int i = 0; i < CAPACITY_U; i++) {
            if (servers.getStackInSlot(i).getItem() instanceof RackUnitItem unit
                    && unit.kind() == RackUnitItem.Kind.POWER_SHELF) {
                return i;
            }
        }
        return -1;
    }

    /** Whether this rack's Power Shelf has lost every unit, so it feeds its AI Servers nothing. */
    public boolean shelfFailed() {
        final int slot = shelfSlot();
        return slot >= 0 && PsuConditions.of(servers.getStackInSlot(slot)).failed(SHELF_SUPPLY);
    }

    /** How worn the Power Shelf is, for its tooltip and the rack's screen; new without a shelf. */
    public PsuCondition shelfCondition() {
        final int slot = shelfSlot();
        return slot < 0 ? PsuCondition.NEW : PsuConditions.of(servers.getStackInSlot(slot));
    }

    /*
     * The cabinet's heat for the tick: one temperature for every machine in it, from what they draw against what it
     * takes away. When not even a quarter of their clock holds it, the cabinet trips: every running bay goes down on
     * its red page at once, and no switch brings one up until it has cooled.
     */
    private void tickHeat(final ServerLevel level) {
        waferWorked = waferWorking;
        waferWorking = false;
        final int load = thermalLoadWatts();
        if (liquidCooled()) {
            // As much as holds its machines at their full clock where it stands, which a warm place takes more of.
            coolant.tick((int) Math.min(Integer.MAX_VALUE / 2, ThermalModel.fullClockBudget(heat.ambient(), load))
                    - airBudgetWatts(), waterPerSecond());
        }
        if (!heat.tick(level, worldPosition, level.getGameTime(), load > 0, load, thermalBudgetWatts())) {
            return;
        }
        JscEvents.awardOperator(this, JscEvents.THERMAL_TRIP);
        forEachRunningBay(slot -> {
            bayStopsSuddenly(slot, CrashCause.THERMAL_TRIP, CrashPages.Moment.none());
            logBay(level, slot, EventLevel.ERROR, NetworkEvents.THERMAL_TRIP.with(heat.lastTrip(),
                    heat.restartBelow()));
            // Each drive it had in use may be corrupted by the trip.
            final int hit = corruptBay(slot, Corruption.TRIP_SHARE, Corruption.TRIP_CHANCE, level.random);
            if (hit > 0) {
                logBay(level, slot, EventLevel.ERROR, NetworkEvents.DISKS_CORRUPTED.with(hit));
            }
        });
    }

    /** Whether the server in {@code slot} has a power supply whose every unit has failed. */
    public boolean supplyFailed(final int slot) {
        // An AI Server the Power Shelf feeds runs on the shelf, failed or not, never on its own supply.
        if (shelfFed(slot)) {
            return shelfFailed();
        }
        return PsuConditions.failed(ServerItem.psu(servers.getStackInSlot(slot)));
    }

    /* The bay's switch went on or off: the server seated there is a machine, and its network writes that down. */
    private void bayPowerSwitched(final int slot) {
        final ItemStack stack = servers.getStackInSlot(slot);
        final UUID node = stack.getItem() instanceof ServerItem ? ServerItem.nodeUuid(stack) : null;
        if (!(level instanceof ServerLevel server) || node == null) {
            return;
        }
        final RackChassis chassis = ServerItem.chassisOf(stack);
        final NodeUuid machine = new NodeUuid(node);
        NetworkEvents.switched(server, networkUuid(), machine, NetworkEvents.machineName(ServerItem.customName(stack),
                chassis == null ? HostScope.SERVER : chassis.computer().machine(), machine), bayPowerOn(slot));
        ComputerEvents.switched(unitHost(slot), bayPowerOn(slot));
    }

    /**
     * What the players who see the cabinet are sent to draw it and dress its screens; none of it is saved, since the
     * server works all of it out from what the rack holds.
     */
    private final class CabinetPart implements IFieldPart {

        @Override
        public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
        }

        @Override
        public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
        }

        @Override
        public void writeClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            /*
             * Only the active channel's era travels. Sending the mounted stacks would put every server's
             * full build on the wire on every block update, for one era the screens need.
             */
            final Era era = displayEra();
            tag.putString("DisplayEra", era == null ? "" : era.id());
            final ResourceLocation os = installedOsId();
            tag.putString("ClientOs", os == null ? "" : os.toString());
            /*
             * The cabinet model: one byte per row says what is seated there, the mask says which bays are
             * off, and the panel flag whether the supercomputer's livery is on. Enough to draw it all.
             */
            final byte[] units = new byte[CAPACITY_U];
            for (int slot = 0; slot < CAPACITY_U; slot++) {
                units[slot] = (byte) unitCodeAt(slot);
            }
            tag.putByteArray("Units", units);
            // The names the servers' own prompts go by, where one was set: the screen shows it beside the given one.
            for (int slot = 0; slot < CAPACITY_U; slot++) {
                final String chosen = chosenHostnameAt(slot);
                if (!chosen.isEmpty()) {
                    tag.putString(HOSTNAME + slot, chosen);
                }
            }
            tag.putInt("BayPowerOff", bayPowerOff);
            tag.putBoolean("ServicePanelOff", servicePanelOff);
            // Whether the rack is on a data network, for the notification area of a mounted server's desktop.
            tag.putBoolean("Networked", !registered.isEmpty());
            // And how its UPS stands, for the same area and the rack's screen.
            UpsBattery.writeShown(tag, upsReading());
            sounds.saveForClient(tag);
        }

        @Override
        public void readClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            clientEra = EraCodecs.find(tag.getString("DisplayEra"));
            final String os = tag.getString("ClientOs");
            clientOs = os.isEmpty() ? null : ResourceLocation.tryParse(os);
            final byte[] units = tag.getByteArray("Units");
            Arrays.fill(clientUnits, (byte) UNIT_NONE);
            System.arraycopy(units, 0, clientUnits, 0, Math.min(units.length, clientUnits.length));
            for (int slot = 0; slot < CAPACITY_U; slot++) {
                clientHostnames[slot] = tag.getString(HOSTNAME + slot);
            }
            clientBayPowerOff = tag.getInt("BayPowerOff");
            clientServicePanelOff = tag.getBoolean("ServicePanelOff");
            clientNetworked = tag.getBoolean("Networked");
            ups.readShown(tag);
            sounds.loadFromClient(tag);
        }
    }
}
