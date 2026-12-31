/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.block.IComputerCase;
import dev.jstech.computers.block.MainframeBlock;
import dev.jstech.computers.block.PrinterBlock;
import dev.jstech.computers.block.ScannerBlock;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.blockentity.AsicBlockEntity;
import dev.jstech.computers.blockentity.ChargingDockBlockEntity;
import dev.jstech.computers.blockentity.CryptoShopTerminalBlockEntity;
import dev.jstech.computers.blockentity.WorkbenchBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.blockentity.NotebookDockBlockEntity;
import dev.jstech.computers.blockentity.PatternEncoderBlockEntity;
import dev.jstech.computers.blockentity.Printer3DBlockEntity;
import dev.jstech.computers.blockentity.PrinterBlockEntity;
import dev.jstech.computers.blockentity.RedstoneInterfaceBlockEntity;
import dev.jstech.computers.blockentity.ExtendedCdDriveBlockEntity;
import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.blockentity.ScannerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.SubframeBlockEntity;
import dev.jstech.computers.blockentity.UpsBlockEntity;
import dev.jstech.computers.blockentity.VinylDriveBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.item.CabinetBlockItem;
import dev.jstech.computers.os.media.DockStationBlockEntity;
import dev.jstech.computers.mainframe.IMainframeModule;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.teracoin.AsicModel;
import dev.jstech.computers.teracoin.Printer3DModel;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.computers.wireless.WirelessStandard;
import dev.jstech.core.content.GeoLook;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The machines drawn with GeckoLib, family by family: which model each is drawn with, the folder its atlas is in,
 * and the animation the family shares. Each era is a different shape of machine and not a repaint, so a family has a
 * model per era (or, for drives, per drive).
 */
public final class ComputingLooks {

    /** The Mainframe's cabinets, by era; they share the roof fans' and the tape reels' animation. */
    public static final GeoLook<MainframeBlockEntity> MAINFRAME = GeoLook.of(JsComputers.MODID, "mainframe",
            "mainframe", mainframe -> mainframe.getBlockState().getBlock() instanceof MainframeBlock block
                    ? block.cabinetModel() : mainframe(mainframe.cabinetEra()));
    /** The Subframes' cabinets, by era, beside the Mainframe's; they share the roof fans' animation. */
    public static final GeoLook<SubframeBlockEntity> SUBFRAME = GeoLook.of(JsComputers.MODID, "mainframe",
            "subframe", subframe -> subframe(subframe.cabinetEra()));
    /** The WAN Gateway Computer's cabinets, by era, beside the Mainframe's; they share the roof fans' animation. */
    public static final GeoLook<WanGatewayBlockEntity> WAN_GATEWAY = GeoLook.of(JsComputers.MODID, "mainframe",
            "wan_gateway", gateway -> gateway.getBlockState().getBlock() instanceof WanGatewayBlock block
                    ? block.cabinetModel() : wanGateway(gateway.cabinetEra()));
    /**
     * The Mainframe's modules, one model each kind in each style, named as its block; a Card Expansion Module in a row
     * along a Mainframe's left is drawn as its own left-hand model, its cards' brackets out at its outer side.
     */
    public static final GeoLook<BlockEntity> MAINFRAME_MODULE = GeoLook.of(JsComputers.MODID, "mainframe",
            "mainframe_module", ComputingLooks::mainframeModule);
    /** The notebooks, one model each, named as its notebook; they share the lid's opening and closing. */
    public static final GeoLook<NotebookBlockEntity> NOTEBOOK = GeoLook.of(JsComputers.MODID, "notebook",
            "notebook", notebook -> notebook.model().id());
    /** The notebook docks, one model each, named as its dock; a notebook on one draws the same model under it. */
    public static final GeoLook<NotebookDockBlockEntity> NOTEBOOK_DOCK = GeoLook.of(JsComputers.MODID,
            "notebook_dock", "notebook_dock", dock -> dock.dock().path());
    /** The notebook chargers, one model each, named as its block. */
    public static final GeoLook<NotebookChargerBlockEntity> NOTEBOOK_CHARGER = GeoLook.of(JsComputers.MODID,
            "notebook_charger", "notebook_charger", charger -> charger.era().path() + "_notebook_charger");
    /** The Floor Servers, one model each, named as its block; they share the fans' turning. */
    public static final GeoLook<FloorServerBlockEntity> FLOOR_SERVER = GeoLook.of(JsComputers.MODID,
            "floor_server", "floor_server", floor -> floor.model().model());
    /** The Mining Computer's open frames, by era: the Transition's, the Standard's and the Advanced's. */
    public static final GeoLook<MiningComputerBlockEntity> MINING_COMPUTER = GeoLook.of(JsComputers.MODID,
            "mining_computer", "mining_computer", rig -> miningComputer(rig.rigEra()));
    /** The 3D printers, by model: the Prosa i3 MK3 and the Rattan Lab X1. */
    public static final GeoLook<Printer3DBlockEntity> PRINTER_3D = GeoLook.of(JsComputers.MODID, "printer_3d",
            "printer_3d", printer -> printer3d(printer.model()));
    /** Blockwright's ASICs, by model: the Forge S1 and the Forge A2. */
    public static final GeoLook<AsicBlockEntity> ASIC = GeoLook.of(JsComputers.MODID, "asic", "asic",
            asic -> asic(asic.model()));
    /** The racks: the Supercomputer Rack's own, the Server Rack's by era; they share the roof fans. */
    public static final GeoLook<ServerRackBlockEntity> RACK = GeoLook.of(JsComputers.MODID, "rack", "rack",
            ComputingLooks::rack);
    /** The immersion tank, one model in the racks' family: its seats, its two fluids, its bubbles. */
    public static final GeoLook<ImmersionTankBlockEntity> IMMERSION_TANK = GeoLook.of(JsComputers.MODID, "rack",
            "rack", tank -> "immersion_tank");
    /** The quantum computer, one model: its glass case, its chandelier, the module set in it and its lamps. */
    public static final GeoLook<QuantumComputerBlockEntity> QUANTUM_COMPUTER = GeoLook.of(JsComputers.MODID,
            "quantum", "quantum_computer", computer -> "quantum_computer");
    /** The quantum computer's item, its machine shrunk whole: 4 tall, its middle a block behind its console. */
    public static final CabinetBlockItem.Fit QUANTUM_FIT = new CabinetBlockItem.Fit(64.0F, 0.0F, -2.0F, -1.0F);
    /** What the quantum computer shows only in use: its processor's module, that at work, and its two lamps. */
    public static final List<String> QUANTUM_AT_REST = List.of("module", "qpu_glow", "lamp_");
    /** The Pattern Encoder's bodies, by era; they share the medium going in and out. */
    public static final GeoLook<PatternEncoderBlockEntity> PATTERN_ENCODER = GeoLook.of(JsComputers.MODID,
            "pattern_encoder", "pattern_encoder", encoder -> patternEncoder(encoder.era()));
    /** The printers, one model each era; they share one animation file, a clip of the page coming out for each. */
    public static final GeoLook<PrinterBlockEntity> PRINTER = GeoLook.of(JsComputers.MODID, "printer", "printer",
            printer -> printer.getBlockState().getBlock() instanceof PrinterBlock block ? block.drawnAs()
                    : printer(printer.model().era()));
    /** A printer's lamps: its power, lit while linked, and its busy lamp; and the sheet coming out. */
    public static final String PRINTER_POWER_LAMP = "lamp_power";
    public static final String PRINTER_BUSY_LAMP = "lamp_busy";
    public static final String PRINTER_PAPER = "paper";
    /**
     * The flatbed scanners, one model each era; they share one animation file, the lid lying closed at rest and, while
     * a page is read, standing open with the light bar running under the glass, a clip of each for each era.
     */
    public static final GeoLook<ScannerBlockEntity> SCANNER = GeoLook.of(JsComputers.MODID, "scanner", "scanner",
            scanner -> scanner.getBlockState().getBlock() instanceof ScannerBlock block ? block.drawnAs()
                    : scanner(scanner.model().era()));
    /** A scanner's light bar, lit while it reads, its busy lamp, and the stand-in for what lies on the glass. */
    public static final String SCANNER_BAR_LAMP = "lamp_bar";
    public static final String SCANNER_BUSY_LAMP = "lamp_busy";
    public static final String SCANNER_ITEM = "item";
    /** What a scanner's item does not show: its lamps and anything on its glass. */
    public static final List<String> SCANNER_AT_REST = List.of(SCANNER_BAR_LAMP, SCANNER_BUSY_LAMP, SCANNER_ITEM);
    /**
     * The Vinyl RW Drives, one model each era; they share one animation file, the record and the platter turning at
     * thirty-three and a third while the drive records or cuts, a clip for each era.
     */
    public static final GeoLook<VinylDriveBlockEntity> VINYL_DRIVE = GeoLook.of(JsComputers.MODID, "vinyl",
            "vinyl_rw_drive", drive -> vinylDrive(drive.era()));
    /** A drive's record, shown while one lies on its platter, its lamp lit while it works, and its ring of light. */
    public static final String VINYL_RECORD = "record";
    public static final String VINYL_REC_LAMP = "lamp_rec";
    public static final String VINYL_RING_LAMP = "lamp_ring";
    /** What a drive's item does not show: a record, and its lamps. */
    public static final List<String> VINYL_DRIVE_AT_REST = List.of(VINYL_RECORD, VINYL_REC_LAMP, VINYL_RING_LAMP);
    /** The Extended CD Drives, a tower two blocks tall each era; a lamp for the reading tray and each writing tray. */
    public static final GeoLook<ExtendedCdDriveBlockEntity> EXTENDED_CD_DRIVE = GeoLook.of(JsComputers.MODID,
            "disc_tower", "extended_cd_drive", tower -> extendedCdDrive(tower.era()));
    /** A tower's lamps: the reading tray's, then the seven writing trays'. */
    public static final List<String> EXTENDED_CD_DRIVE_LAMPS = List.of("lamp_0", "lamp_1", "lamp_2", "lamp_3",
            "lamp_4", "lamp_5", "lamp_6", "lamp_7");
    /** What a tower's item does not show: its lamps. */
    public static final List<String> EXTENDED_CD_DRIVE_AT_REST = EXTENDED_CD_DRIVE_LAMPS;
    /** The Seismic Survey Station: one model, the rig two blocks long, its mass and beacon moving while it records. */
    public static final GeoLook<SeismicStationBlockEntity> SEISMIC_STATION = GeoLook.of(JsComputers.MODID,
            "seismic", "seismic_survey_station", station -> "seismic_survey_station");
    /** Nothing of the station hides at rest: its item shows the whole rig. */
    public static final List<String> SEISMIC_STATION_AT_REST = List.of();
    /** The Dock Station: one model, its steps marking where each disk is drawn, no clips. */
    public static final GeoLook<DockStationBlockEntity> DOCK_STATION = GeoLook.of(JsComputers.MODID, "dock",
            "dock_station", dock -> "dock_station");
    /**
     * The Dock Station's power lamp; and for each tray, the lamps of a disk at rest and of one being read, the size
     * lit on the front while it holds one, where its letter goes over that, and where the disk stands.
     */
    public static final String DOCK_POWER_LAMP = "lamp_power_glow";
    public static final List<String> DOCK_IDLE_LAMPS = List.of("hdd_idle_glow", "ssd_idle_glow", "nvme_idle_glow");
    public static final List<String> DOCK_BUSY_LAMPS = List.of("hdd_busy_glow", "ssd_busy_glow", "nvme_busy_glow");
    public static final List<String> DOCK_SIZES = List.of("hdd_size", "ssd_size", "nvme_size");
    public static final List<String> DOCK_LETTERS = List.of("letter_hdd", "letter_ssd", "letter_nvme");
    public static final List<String> DOCK_BAYS = List.of("bay_hdd", "bay_ssd", "bay_nvme");
    /** What the Dock's item does not show: its lamps, and the sizes lit for a disk. */
    public static final List<String> DOCK_AT_REST = List.of(DOCK_POWER_LAMP, "hdd_idle_glow", "ssd_idle_glow",
            "nvme_idle_glow", "hdd_busy_glow", "ssd_busy_glow", "nvme_busy_glow", "hdd_size", "ssd_size", "nvme_size");
    /** The drives, one model each: a floppy drive, a CD drive and a DVD drive are different machines. */
    /** The Crypto Shop Terminal: the payment kiosk as approved, two blocks tall, its front to the north. */
    public static final GeoLook<CryptoShopTerminalBlockEntity> CRYPTO_SHOP_TERMINAL = GeoLook.of(JsComputers.MODID,
            "crypto_shop_terminal", "crypto_shop_terminal", terminal -> "crypto_shop_terminal");
    public static final GeoLook<MediaReaderBlockEntity> MEDIA_DRIVE = GeoLook.of(JsComputers.MODID, "media_drive",
            "media_drive", drive -> drive.driveType().serializedName());
    /** The Redstone Interfaces, one model each era: the sensor of its day, its housing and the bezel of its lens. */
    public static final GeoLook<RedstoneInterfaceBlockEntity> REDSTONE_INTERFACE = GeoLook.of(JsComputers.MODID,
            "redstone", "redstone_interface", sensor -> redstoneInterface(sensor.era()));
    /** A Redstone Interface's lens at each of the three brightnesses it is drawn in, and its two mode lamps. */
    public static final String REDSTONE_LENS_DARK = "lens_0";
    public static final String REDSTONE_LENS_HALF = "lens_8";
    public static final String REDSTONE_LENS_FULL = "lens_15";
    public static final String REDSTONE_LAMP_IN = "mode_in";
    public static final String REDSTONE_LAMP_OUT = "mode_out";
    /** The two runners a Redstone Interface stands on, drawn only while it faces one of the four sides. */
    public static final String REDSTONE_FEET = "feet";
    /** The MF PowerGuards, one model each era: the UPS of its day, its screen, button and lamps on its front. */
    public static final GeoLook<UpsBlockEntity> UPS = GeoLook.of(JsComputers.MODID, "ups", "ups",
            ups -> ups(ups.era()));
    /** A UPS's three lamps: the line, the battery, and the battery to be replaced. */
    public static final String UPS_LINE_LAMP = "lamp_line";
    public static final String UPS_BATTERY_LAMP = "lamp_battery";
    public static final String UPS_REPLACE_LAMP = "lamp_replace";
    /**
     * The Wireless Access Points, one model each era and, for the Standard's and the Advanced's, each place they are
     * fixed: on a ceiling or on a wall. They share no clip.
     */
    public static final GeoLook<AccessPointBlockEntity> ACCESS_POINT = GeoLook.of(JsComputers.MODID, "wireless",
            "access_point", point -> accessPoint(point.getBlockState()));
    /** A desk access point's three lamps: its power, its Wi-Fi and its network. */
    public static final String ACCESS_POINT_POWER_LAMP = "lamp_power";
    public static final String ACCESS_POINT_WLAN_LAMP = "lamp_wlan";
    public static final String ACCESS_POINT_LAN_LAMP = "lamp_lan";
    /**
     * What a desk access point's data hookups are named from, {@code hookup_data_<column>_<row>}, its data cord in its
     * era's access cable's colour; its energy's are named as a computer's ({@link #COMPUTER_HOOKUP}).
     */
    public static final String ACCESS_POINT_DATA_HOOKUP = "hookup_data_";
    /**
     * The Electronics Workbenches, one model each era: the bench of an electronics workshop of its day, its top, its
     * drawers, its legs and its era's tools on it. Their energy hookups are named as a computer's
     * ({@link #COMPUTER_HOOKUP}); they share no clip.
     */
    public static final GeoLook<WorkbenchBlockEntity> WORKBENCH = GeoLook.of(JsComputers.MODID, "chain",
            "workbench", bench -> workbench(bench.era()));
    /**
     * The Mobile Device Charging Docks, one model each era: the PDA's cradle, the white base, the aluminium stand, the
     * wireless stand. Their energy hookups are named as a computer's ({@link #COMPUTER_HOOKUP}); they share no clip.
     */
    public static final GeoLook<ChargingDockBlockEntity> CHARGING_DOCK = GeoLook.of(JsComputers.MODID, "wireless",
            "charging_dock", dock -> chargingDock(dock.era()));
    /** A dock's lamp while it charges, and the Legacy cradle's second, lit when the battery is full. */
    public static final String CHARGING_DOCK_LAMP = "lamp_charge";
    public static final String CHARGING_DOCK_FULL_LAMP = "lamp_full";
    /** The twelve portables, a model each, drawn in a hand and standing in a dock; they play no clip. */
    public static final GeoLook<PortableModel> PORTABLE = GeoLook.of(JsComputers.MODID, "portable", "portable",
            PortableModel::serializedName);
    /**
     * The small computers' cases, a model for each machine in each case: the tower of each age, and from the Standard
     * age on the three cases a machine comes in. They share the fans' turning.
     */
    public static final GeoLook<BlockEntity> COMPUTER = GeoLook.of(JsComputers.MODID, "computer", "computer",
            computer -> computer(computer.getBlockState()));
    /** The lamps on a small computer's front: its power and its disk. */
    public static final String COMPUTER_POWER_LAMP = "led_power";
    public static final String COMPUTER_DISK_LAMP = "led_disk";
    /** A small computer's left side, the panel that comes off. */
    public static final String COMPUTER_SIDE_PANEL = "side_panel";
    /**
     * What every hookup on the back of a computer that takes its cables only from behind is named from:
     * {@code hookup_<column>_<row>}, the socket and the cord shown for a line plugged in at that lane of the cable
     * block.
     */
    public static final String COMPUTER_HOOKUP = "hookup_";
    /**
     * What every part a small computer's bay can hold is named from: {@code drive_<bay>_<part>}, with its tray, its
     * disc and its lamp under it. The case as it comes holds none, and shows each bay's cover.
     */
    public static final String COMPUTER_BAY_PARTS = "drive_";

    /** The case a block that is not a small computer's falls back to, so a stray state still draws something. */
    private static final String FALLBACK_CASE = "computer_standard_neutral_personal_computer";
    /* Each era's model of each family; an era after the Advanced is drawn as the Advanced is, until it has its own. */
    private static final EraTable<String> MAINFRAMES = EraTable.ofFive("vintage_mainframe", "legacy_mainframe",
            "transition_mainframe", "mainframe", "advanced_mainframe");
    private static final EraTable<String> SUBFRAMES = EraTable.ofFive("vintage_subframe", "legacy_subframe",
            "transition_subframe", "subframe", "advanced_subframe").from(HardwareEra.EXA, "exa_subframe");
    private static final EraTable<String> WAN_GATEWAYS = EraTable.ofFive("vintage_wan_gateway",
            "legacy_wan_gateway", "transition_wan_gateway", "wan_gateway", "advanced_wan_gateway")
            .from(HardwareEra.EXA, "exa_wan_gateway");
    private static final EraTable<String> MINING_COMPUTERS = EraTable.of("mining_computer_transition")
            .from(HardwareEra.STANDARD, "mining_computer_standard")
            .from(HardwareEra.ADVANCED, "mining_computer_advanced").from(HardwareEra.EXA, "mining_computer_exa");
    private static final EraTable<String> PATTERN_ENCODERS = EraTable.ofFive("vintage_pattern_encoder",
            "legacy_pattern_encoder", "transition_pattern_encoder", "pattern_encoder", "advanced_pattern_encoder")
            .from(HardwareEra.EXA, "exa_pattern_encoder");
    private static final EraTable<String> PRINTERS = EraTable.ofFive("vintage_printer", "legacy_printer",
            "transition_printer", "printer", "advanced_printer").from(HardwareEra.EXA, "exa_printer");
    private static final EraTable<String> SCANNERS = EraTable.ofFive("vintage_scanner", "legacy_scanner",
            "transition_scanner", "scanner", "advanced_scanner").from(HardwareEra.EXA, "exa_scanner");
    private static final EraTable<String> VINYL_DRIVES = EraTable.ofFive("vintage_vinyl_rw_drive",
            "legacy_vinyl_rw_drive", "transition_vinyl_rw_drive", "vinyl_rw_drive", "advanced_vinyl_rw_drive")
            .from(HardwareEra.EXA, "exa_vinyl_rw_drive");
    private static final EraTable<String> EXTENDED_CD_DRIVES = EraTable.of("legacy_extended_cd_drive")
            .from(HardwareEra.TRANSITION, "transition_extended_cd_drive")
            .from(HardwareEra.ADVANCED, "advanced_extended_cd_drive")
            .from(HardwareEra.EXA, "exa_extended_cd_drive");
    private static final EraTable<String> SERVER_RACKS = EraTable.ofFive("vintage_server_rack",
            "legacy_server_rack", "transition_server_rack", "server_rack", "advanced_server_rack")
            .from(HardwareEra.EXA, "exa_server_rack");
    private static final EraTable<String> SUPERCOMPUTER_RACKS = EraTable.of("supercomputer_rack")
            .from(HardwareEra.ADVANCED, "advanced_supercomputer_rack").from(HardwareEra.EXA, "exa_supercomputer_rack");
    private static final EraTable<String> AI_RACKS = EraTable.of("ai_rack")
            .from(HardwareEra.ADVANCED, "advanced_ai_rack").from(HardwareEra.EXA, "exa_ai_rack");

    private ComputingLooks() {
    }

    /** The model of the small computer whose block is in {@code state}. */
    public static String computer(final BlockState state) {
        return state.getBlock() instanceof IComputerCase computer ? computer.caseModel() : FALLBACK_CASE;
    }

    /**
     * The era a device of {@code era} is drawn in: its own of the six that have their devices, the Vintage to the Exa;
     * an era after the Exa wears the Exa's until it has its own.
     */
    public static Era drawnAs(final Era era) {
        return era.isAtLeast(HardwareEra.EXA) ? HardwareEra.EXA : HardwareEra.withParts(era);
    }

    /** The model of a Redstone Interface of {@code era}. */
    public static String redstoneInterface(final Era era) {
        return drawnAs(era).path() + "_redstone_interface";
    }

    /** The model of an MF PowerGuard of {@code era}. */
    public static String ups(final Era era) {
        return drawnAs(era).path() + "_ups";
    }

    /** The model of the access point in {@code state}: its era's, and where a fixed one is fixed. */
    public static String accessPoint(final BlockState state) {
        if (!(state.getBlock() instanceof AccessPointBlock block)) {
            return accessPoint(HardwareEra.LEGACY, AccessPointMount.DESK);
        }
        return accessPoint(block.era(), state.getValue(AccessPointBlock.MOUNT));
    }

    /** The model of the access point of {@code era} fixed as {@code mount}. */
    public static String accessPoint(final Era era, final AccessPointMount mount) {
        final WirelessStandard standard = WirelessStandard.of(era);
        final String name = "access_point_" + (standard == null ? WirelessStandard.LEGACY : standard).serializedName();
        return mount == AccessPointMount.DESK ? name : name + "_" + mount.getSerializedName();
    }

    /** What a desk access point's item does not show: its lamps and its hookups. */
    public static List<String> accessPointAtRest() {
        final List<String> out = new ArrayList<>(List.of(ACCESS_POINT_POWER_LAMP, ACCESS_POINT_WLAN_LAMP,
                ACCESS_POINT_LAN_LAMP));
        for (final String prefix : List.of(COMPUTER_HOOKUP, ACCESS_POINT_DATA_HOOKUP)) {
            hookups(prefix, out);
        }
        return List.copyOf(out);
    }

    /** The model of the Electronics Workbench of {@code era}. */
    public static String workbench(final Era era) {
        return "workbench_" + era.path();
    }

    /** What a bench's item does not show: its hookups. */
    public static List<String> workbenchAtRest() {
        final List<String> out = new ArrayList<>();
        hookups(COMPUTER_HOOKUP, out);
        return List.copyOf(out);
    }

    /** The model of the Mobile Device Charging Dock of {@code era}. */
    public static String chargingDock(final Era era) {
        return "charging_dock_" + drawnAs(era).path();
    }

    /** What a dock's item does not show: its lamps and its hookups. */
    public static List<String> chargingDockAtRest() {
        final List<String> out = new ArrayList<>(List.of(CHARGING_DOCK_LAMP, CHARGING_DOCK_FULL_LAMP));
        hookups(COMPUTER_HOOKUP, out);
        return List.copyOf(out);
    }

    /** The model of a Mainframe cabinet of {@code era}. */
    public static String mainframe(final Era era) {
        return MAINFRAMES.get(era);
    }

    /** The model of a Subframe of {@code era}. */
    public static String subframe(final Era era) {
        return SUBFRAMES.get(era);
    }

    /**
     * The model a Mainframe module is drawn with: its block's, {@code hyperdome_2_card_expansion_module}, a Card
     * Expansion Module in a row along a Mainframe's left drawn with its left-hand model.
     */
    public static String mainframeModule(final BlockEntity drawn) {
        if (!(drawn instanceof IMainframeModule module)) {
            return MainframeModuleKind.STORAGE.id(MainframeStyle.STANDARD);
        }
        if (drawn.getBlockState().getBlock() instanceof MainframeModuleBlock block && block.own() != null) {
            return block.own().model().toString();
        }
        final String model = module.kind().id(module.style());
        return module.kind() == MainframeModuleKind.CARD_EXPANSION && module.row() == MainframeSide.LEFT
                ? model + "_left" : model;
    }

    /** The model of a WAN Gateway Computer's cabinet of {@code era}. */
    public static String wanGateway(final Era era) {
        return WAN_GATEWAYS.get(era);
    }

    /** The model of a 3D printer of {@code model}: {@code prosa_i3_mk3}. */
    public static String printer3d(final Printer3DModel model) {
        return model.id();
    }

    /** The model of an ASIC of {@code model}: {@code asic_forge_s1}. */
    public static String asic(final AsicModel model) {
        return "asic_" + model.id();
    }

    /** The model of a Mining Computer of {@code era}: the frame of its era, from the Transition on. */
    public static String miningComputer(final Era era) {
        return MINING_COMPUTERS.get(era);
    }

    /** The model of a Pattern Encoder body of {@code era}. */
    public static String patternEncoder(final Era era) {
        return PATTERN_ENCODERS.get(era);
    }

    /**
     * What a break of the device drawn from {@code model} scatters: the texture of that model's particles, in the
     * folder {@code in} of the blocks' textures of the mod the model is of.
     */
    public static String particleOf(final String model, final String in) {
        final int colon = model.indexOf(ResourceLocation.NAMESPACE_SEPARATOR);
        final String mod = colon < 0 ? JsComputers.MODID : model.substring(0, colon);
        return mod + ":block/" + in + model.substring(colon + 1) + "_particle";
    }

    /** The model of the printer of {@code era}: the Standard one has no era in its name, as its block has none. */
    public static String printer(final Era era) {
        return PRINTERS.get(era);
    }

    /** The model of the scanner of {@code era}: the Standard one has no era in its name, as its block has none. */
    public static String scanner(final Era era) {
        return SCANNERS.get(era);
    }

    /** The model of the Vinyl RW Drive of {@code era}: the Standard one has no era in its name. */
    public static String vinylDrive(final Era era) {
        return VINYL_DRIVES.get(era);
    }

    /** The model of the Extended CD Drive of {@code era}: the Legacy's CD tower, the Transition's and on. */
    public static String extendedCdDrive(final Era era) {
        return EXTENDED_CD_DRIVES.get(era);
    }

    /** The model of a rack's cabinet: by kind first, then by era. */
    public static String rack(final ServerRackBlockEntity rack) {
        final EraTable<String> models = switch (rack.rackType()) {
            case SUPERCOMPUTER -> SUPERCOMPUTER_RACKS;
            case AI -> AI_RACKS;
            case SERVER, FLOOR -> SERVER_RACKS;
        };
        return models.get(rack.rackEra());
    }

    /* Adds the nine hookups named from {@code prefix}, one for each lane of the cable block, to {@code out}. */
    private static void hookups(final String prefix, final List<String> out) {
        for (int column = 0; column < 3; column++) {
            for (int row = 0; row < 3; row++) {
                out.add(prefix + column + "_" + row);
            }
        }
    }
}
