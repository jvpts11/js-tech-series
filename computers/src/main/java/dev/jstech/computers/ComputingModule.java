/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.registry.ComputingContent.shelf;

import dev.jstech.computers.abandoned.AbandonedBuildings;
import dev.jstech.computers.abandoned.BroughtSoftwareLoot;
import dev.jstech.computers.advancement.JscTriggers;
import dev.jstech.computers.neural.PretrainedModelFunction;
import dev.jstech.computers.audio.ChainSounds;
import dev.jstech.computers.catalogue.CatalogueContent;
import dev.jstech.computers.audio.ComputingAudioDevices;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.backup.TapeFormat;
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.block.AsicBlock;
import dev.jstech.computers.block.CableRunTexts;
import dev.jstech.computers.block.CaseStyle;
import dev.jstech.computers.block.ClusterManagementComputerBlock;
import dev.jstech.computers.block.CraftingComputerBlock;
import dev.jstech.computers.block.CryptoShopTerminalBlock;
import dev.jstech.computers.block.HbwInterfaceBlock;
import dev.jstech.computers.block.HubBlock;
import dev.jstech.computers.block.IComputerCase;
import dev.jstech.computers.block.MainframeBlock;
import dev.jstech.computers.block.MainframePartBlock;
import dev.jstech.computers.block.MiningComputerBlock;
import dev.jstech.computers.block.MiningComputerPartBlock;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.block.MonitorKind;
import dev.jstech.computers.block.NetworkGatewayBlock;
import dev.jstech.computers.block.PatternEncoderBlock;
import dev.jstech.computers.block.PersonalComputerBlock;
import dev.jstech.computers.block.HouseWanGatewayBlock;
import dev.jstech.computers.block.HouseWorkstationBlock;
import dev.jstech.computers.block.HouseMainframeBlock;
import dev.jstech.computers.block.WorkstationComputerBlock;
import dev.jstech.computers.block.QuinceComputerBlock;
import dev.jstech.computers.block.QuinceCraftingComputerBlock;
import dev.jstech.computers.block.QuinceMainframeBlock;
import dev.jstech.computers.block.SubframeBlock;
import dev.jstech.computers.block.QuinceWanGatewayBlock;
import dev.jstech.computers.block.Printer3DBlock;
import dev.jstech.computers.block.PrinterBlock;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.block.RedstoneInterfaceBlock;
import dev.jstech.computers.block.RepeaterBlock;
import dev.jstech.computers.block.RouterBlock;
import dev.jstech.computers.block.ImmersionTankBlock;
import dev.jstech.computers.block.AiRackBlock;
import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.block.ServerRackPartBlock;
import dev.jstech.computers.block.ServerRouterBlock;
import dev.jstech.computers.block.SpeakerBlock;
import dev.jstech.computers.block.SubwooferBlock;
import dev.jstech.computers.block.SunRayBlock;
import dev.jstech.computers.block.SupercomputerRackBlock;
import dev.jstech.computers.block.UpsBlock;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.computers.block.WanGatewayPartBlock;
import dev.jstech.computers.block.part.CablePartItem;
import dev.jstech.computers.block.part.ComputingParts;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.blockentity.AsicBlockEntity;
import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.CryptoShopTerminalBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.HubBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.MainframePartBlockEntity;
import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.blockentity.MiningComputerPartBlockEntity;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.blockentity.NetworkGatewayBlockEntity;
import dev.jstech.computers.blockentity.PatternEncoderBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.Printer3DBlockEntity;
import dev.jstech.computers.blockentity.PrinterBlockEntity;
import dev.jstech.computers.blockentity.RedstoneInterfaceBlockEntity;
import dev.jstech.computers.blockentity.RepeaterBlockEntity;
import dev.jstech.computers.blockentity.RouterBlockEntity;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.ServerRackPartBlockEntity;
import dev.jstech.computers.blockentity.ServerRouterBlockEntity;
import dev.jstech.computers.blockentity.SmallComputerBlockEntity;
import dev.jstech.computers.blockentity.SpeakerBlockEntity;
import dev.jstech.computers.blockentity.SubframeBlockEntity;
import dev.jstech.computers.blockentity.SunRayBlockEntity;
import dev.jstech.computers.blockentity.UpsBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayPartBlockEntity;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.blockentity.FloorServerPartBlockEntity;
import dev.jstech.computers.block.FloorServerBlock;
import dev.jstech.computers.block.FloorServerPartBlock;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.hardware.QuinceBoards;
import dev.jstech.computers.hardware.HouseBoards;
import dev.jstech.computers.hardware.ComputerDef;
import dev.jstech.computers.hardware.HouseWorkstation;
import dev.jstech.computers.hardware.HouseWorkstations;
import dev.jstech.computers.hardware.QuinceCase;
import dev.jstech.computers.hardware.QuinceMachines;
import dev.jstech.computers.hardware.AnchorCardSpec;
import dev.jstech.computers.hardware.ChipsetSlots;
import dev.jstech.computers.hardware.ClusterInterfaceCardSpec;
import dev.jstech.computers.hardware.CpuSocketId;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.CraftingCardSpec;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.FloorServer;
import dev.jstech.computers.hardware.FloorServers;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.GpuLink;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.Microarchitectures;
import dev.jstech.computers.hardware.ModemCardSpec;
import dev.jstech.computers.hardware.ModemModel;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.NetworkCardSpec;
import dev.jstech.computers.hardware.PcieGeneration;
import dev.jstech.computers.hardware.PhiCoprocessorSpec;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.hardware.StorageCardSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.hardware.WanCardSpec;
import dev.jstech.computers.hardware.WifiCardSpec;
import dev.jstech.computers.hardware.WorkshopCardSpec;
import dev.jstech.computers.item.CabinetBlockItem;
import dev.jstech.computers.item.MainframeBlockItem;
import dev.jstech.computers.item.SubframeBlockItem;
import dev.jstech.computers.item.MiningComputerBlockItem;
import dev.jstech.computers.item.PrintedPaperItem;
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.item.SmartCardItem;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.item.ServerCaseItem;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.item.TapeItem;
import dev.jstech.computers.item.WanGatewayBlockItem;
import dev.jstech.computers.os.media.DockStationBlock;
import dev.jstech.computers.os.media.DockStationBlockEntity;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.MediaBay;
import dev.jstech.computers.os.media.MediaDriveType;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.media.MediaReaderBlock;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.os.media.UsbStick;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.villager.ComputerVillagers;
import dev.jstech.computers.workshop.WorkshopCard;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.ComputingIngredients;
import dev.jstech.computers.registry.ComputingContent;
import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.computers.registry.OwnComputers;
import dev.jstech.computers.teracoin.AsicModel;
import dev.jstech.computers.teracoin.Printer3DModel;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.core.cable.CableEntry;
import dev.jstech.core.cable.CableType;
import dev.jstech.core.cable.Lane;
import dev.jstech.core.grid.GridKind;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.content.BlockBuilder;
import dev.jstech.core.content.CableBuilder;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.ContentTab;
import dev.jstech.core.content.Drops;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ItemBuilder;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.content.ModContent;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.multipart.PartType;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.jstechseries.tier.IndustrialTier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

/**
 * The catalogue of J's Computers: every block and item it adds, each declared once with everything said about it,
 * onto the shelf of its era's tab, and the block entities its blocks make, beside the blocks that make them. The
 * data the items carry is in {@link ComputingComponents}, the menus in {@link ComputingMenus}, the tabs and their
 * shelves in {@link ComputingContent}, and the hardware of every era in {@link HardwareItems}.
 *
 * <p>A family of alike things (the cables, the computers of each era) shares a helper that says what they have in
 * common; each declaration then names its own.
 */
public final class ComputingModule {

    private static final ModContent CONTENT = ComputingContent.CONTENT;

    /** A body its block entity draws: the blocks show nothing but the particles a break scatters. */
    private static final IBlockLook MAINFRAME_BODY =
            IBlockLook.fixed(new IBlockModel.ParticleOnly("mainframe_cabinet", "block/mainframe_particle"));
    private static final IBlockLook RACK_BODY =
            IBlockLook.fixed(new IBlockModel.ParticleOnly("rack", "block/rack_particle"));
    private static final IBlockLook ENCODER_BODY =
            IBlockLook.fixed(new IBlockModel.ParticleOnly("pattern_encoder_body", "block/pattern_encoder_particle"));
    private static final IBlockLook RIG_BODY =
            IBlockLook.fixed(new IBlockModel.ParticleOnly("mining_computer", "block/mining_computer_particle"));
    private static final IBlockLook FLOOR_SERVER_BODY =
            IBlockLook.fixed(new IBlockModel.ParticleOnly("floor_server", "block/floor_server_particle"));
    private static final IBlockLook ASIC_BODY =
            IBlockLook.fixed(new IBlockModel.ParticleOnly("asic", "block/asic_particle"));

    /**
     * How a rack cabinet sits in an item slot: 3 blocks tall is its longest side, and its model spans
     * x -0.5..1.5, y 0..3, z -0.5..1.5 blocks around the origin as it is drawn (its file has x the other way), so its
     * middle moves by this much.
     */
    private static final CabinetBlockItem.Fit RACK_FIT = new CabinetBlockItem.Fit(48.0F, -0.5F, -1.5F, -0.5F);
    /** A rack's parts shown only when fitted or lit: the units seated in its rows and its light bars. */
    private static final List<String> RACK_FITTED = List.of("row_", "lightbar_");
    /**
     * How the immersion tank sits in an item slot: 3 blocks long is its longest side, and its model spans x -1.5..1.5,
     * y 0..2, z -0.5..1.5 blocks around the origin, so its middle moves by this much.
     */
    private static final CabinetBlockItem.Fit TANK_FIT = new CabinetBlockItem.Fit(48.0F, 0.0F, -1.0F, -0.5F);
    /** The tank's parts shown only when in use: its seated servers. */
    private static final List<String> TANK_FITTED = List.of("seat_");
    /**
     * How a Floor Server sits in an item slot: 2 blocks wide and deep is its longest side, and its model spans
     * x -0.5..1.5, y 0..1, z -0.5..1.5 blocks around the origin as it is drawn, so its middle moves by this much.
     */
    private static final CabinetBlockItem.Fit FLOOR_SERVER_FIT = new CabinetBlockItem.Fit(32.0F, -0.5F, -0.5F, -0.5F);

    /**
     * How a device's body (an encoder, a drive) sits in an item slot: the body is one full block (x -0.5..0.5,
     * y 0..1, z -0.5..0.5 around its origin), so only the height needs re-centring.
     */
    public static final CabinetBlockItem.Fit DEVICE_FIT = new CabinetBlockItem.Fit(16.0F, 0.0F, -0.5F, 0.0F);
    /** A kiosk two blocks tall, shrunk on its item to stand whole in a slot. */
    public static final CabinetBlockItem.Fit KIOSK_FIT = new CabinetBlockItem.Fit(32.0F, 0.0F, -0.5F, 0.0F);
    /** A device's lamps, dark on its item, whatever the devices in the world show. */
    private static final List<String> DEVICE_LAMPS = List.of(MediaBay.POWER_LAMP, MediaBay.BUSY_LAMP);
    /** A printer's lamps and the sheet that comes out of it, none of them on its item. */
    private static final List<String> PRINTER_AT_REST = List.of(ComputingLooks.PRINTER_POWER_LAMP,
            ComputingLooks.PRINTER_BUSY_LAMP, ComputingLooks.PRINTER_PAPER);
    /** A Redstone Interface's lit lens and mode lamps, dark on its item: the item shows the lens at rest. */
    private static final List<String> REDSTONE_INTERFACE_LIT = List.of(ComputingLooks.REDSTONE_LENS_HALF,
            ComputingLooks.REDSTONE_LENS_FULL, ComputingLooks.REDSTONE_LAMP_IN, ComputingLooks.REDSTONE_LAMP_OUT);
    /** A UPS's lamps, dark on its item. */
    private static final List<String> UPS_LAMPS = List.of(ComputingLooks.UPS_LINE_LAMP, ComputingLooks.UPS_BATTERY_LAMP,
            ComputingLooks.UPS_REPLACE_LAMP);
    /** How thick the long distance line is, in pixels; every other data cable is four. */
    private static final int LONG_DISTANCE_PIXELS = 6;
    /** What a personal-use card draws, in watts. */
    private static final int WORKSHOP_CARD_WATTS = 15;
    /* How many cluster interface cards and co-processors stack together. */
    private static final int CARD_STACK = 16;
    /** A small computer's lamps, dark on its item, and the parts of its bays, which the case as it comes has none of. */
    private static final List<String> COMPUTER_LAMPS = List.of(ComputingLooks.COMPUTER_POWER_LAMP,
            ComputingLooks.COMPUTER_DISK_LAMP, ComputingLooks.COMPUTER_BAY_PARTS, ComputingLooks.COMPUTER_HOOKUP);

    /*
     * Cables. Each data line has a cable of its own in each era, laid in the Core's cable block in the lane of its
     * line: access top left, backbone top middle, compute in the middle, crafting middle right. The long distance
     * line is thicker and never shares a block. The Crafting cable links a Crafting Computer to its interfaces, and an
     * interface to its routers, one cable for every era.
     */

    public static final CableEntry THIN_COAX_CABLE = dataCable("thin_coax_cable", DataLine.ACCESS,
            HardwareEra.VINTAGE, "thin_coax", "bnc").named("Thin Coaxial Cable").register();
    public static final CableEntry ETHERNET_CABLE = dataCable("ethernet_cable", DataLine.ACCESS, HardwareEra.LEGACY,
            "ethernet", "rj45").named("Ethernet Cable").register();
    public static final CableEntry CAT5E_CABLE = dataCable("cat5e_cable", DataLine.ACCESS, HardwareEra.TRANSITION,
            "cat5e", "rj45_boot").named("Cat 5e Cable").register();
    public static final CableEntry GIGABIT_CABLE = dataCable("gigabit_cable", DataLine.ACCESS, HardwareEra.STANDARD,
            "gigabit", "rj45_snagless").named("Gigabit Ethernet Cable").register();
    public static final CableEntry CAT6A_CABLE = dataCable("cat6a_cable", DataLine.ACCESS, HardwareEra.ADVANCED,
            "cat6a", "rj45_shielded").named("Cat 6a Cable").register();
    public static final CableEntry THICK_COAX_CABLE = dataCable("thick_coax_cable", DataLine.BACKBONE,
            HardwareEra.VINTAGE, "thick_coax", "tap").named("Thick Coaxial Cable").register();
    public static final CableEntry HBW_CABLE = dataCable("hbw_cable", DataLine.BACKBONE, HardwareEra.LEGACY, "hbw",
            "hbw").named("HBW Cable").register();
    public static final CableEntry CX4_CABLE = dataCable("cx4_cable", DataLine.BACKBONE, HardwareEra.TRANSITION,
            "cx4", "cx4").named("10GBASE-CX4 Cable").register();
    public static final CableEntry FIBRE_CABLE = dataCable("fibre_cable", DataLine.BACKBONE, HardwareEra.STANDARD,
            "fibre", "lc").named("Fibre Optic Cable").register();
    public static final CableEntry OM5_CABLE = dataCable("om5_cable", DataLine.BACKBONE, HardwareEra.ADVANCED, "om5",
            "mpo").named("OM5 Fibre Cable").register();
    public static final CableEntry TELEPHONE_LINE = dataCable("telephone_line", DataLine.LONG_DISTANCE,
            HardwareEra.VINTAGE, "telephone", "rj11").named("Telephone Line").register();
    public static final CableEntry LEASED_LINE = dataCable("leased_line", DataLine.LONG_DISTANCE, HardwareEra.LEGACY,
            "leased", "rj48").named("Leased Line").register();
    public static final CableEntry T3_LINE = dataCable("t3_line", DataLine.LONG_DISTANCE, HardwareEra.TRANSITION,
            "t3", "bnc_pair").named("T3 Line").register();
    public static final CableEntry VLDC_CABLE = dataCable("vldc_cable", DataLine.LONG_DISTANCE, HardwareEra.STANDARD,
            "vldc", "vldc").named("VLDC Cable").register();
    public static final CableEntry DARK_FIBRE_CABLE = dataCable("dark_fibre_cable", DataLine.LONG_DISTANCE,
            HardwareEra.ADVANCED, "dark_fibre", "sc_duplex").named("Dark Fibre Cable").register();
    public static final CableEntry INFINIBAND_CABLE = dataCable("infiniband_cable", DataLine.HPC,
            HardwareEra.TRANSITION, "ib_qdr", "qsfp_bail").named("InfiniBand Cable").register();
    public static final CableEntry HPC_CABLE = dataCable("hpc_cable", DataLine.HPC, HardwareEra.STANDARD, "hpc",
            "qsfp").named("High Compute Cable").register();
    public static final CableEntry OSFP_CABLE = dataCable("osfp_cable", DataLine.HPC, HardwareEra.ADVANCED,
            "osfp_dac", "osfp").named("OSFP Cable").register();
    /*
     * The Exa's generation of every line (computers/docs/design/network.md): Cat 8 copper, shorter in reach than the
     * Cat 6a; the co-packaged optics' fibre; the hollow-core fibre for the long distance; the photonic link to the
     * graphics cards.
     */
    public static final CableEntry CAT8_CABLE = dataCable("cat8_cable", DataLine.ACCESS, HardwareEra.EXA, "cat8",
            "rj45_cat8").named("Cat 8 Cable").register();
    public static final CableEntry CPO_FIBRE_CABLE = dataCable("cpo_fibre_cable", DataLine.BACKBONE, HardwareEra.EXA,
            "cpo_fibre", "mmc").named("CPO Fibre Cable").register();
    public static final CableEntry HOLLOW_CORE_FIBRE_CABLE = dataCable("hollow_core_fibre_cable",
            DataLine.LONG_DISTANCE, HardwareEra.EXA, "hollow_core", "sn_duplex").named("Hollow-Core Fibre Cable")
            .register();
    public static final CableEntry PHOTONIC_LINK_CABLE = dataCable("photonic_link_cable", DataLine.HPC,
            HardwareEra.EXA, "photonic", "osfp_xd").named("Photonic Link Cable").register();
    public static final CableEntry CRAFTING_CABLE = dataCable("crafting_cable", DataLine.CRAFTING,
            HardwareEra.VINTAGE, "crafting", "crafting").named("Crafting Cable").register();
    /*
     * The peripheral cables, one for each era, in the lane at the middle left: what a computer's screens, speakers and
     * devices hang from. Each ends in the plug of the port it enters, the video plug at a screen and the device plug
     * anywhere else; the Standard's keeps the id the one peripheral cable had.
     */
    public static final CableEntry VINTAGE_PERIPHERAL_CABLE = peripheralCable("vintage_peripheral_cable",
            HardwareEra.VINTAGE, "periph_vintage", "db25", "de9").named("Vintage Peripheral Cable").register();
    public static final CableEntry LEGACY_PERIPHERAL_CABLE = peripheralCable("legacy_peripheral_cable",
            HardwareEra.LEGACY, "periph_legacy", "usb", "vga").named("Legacy Peripheral Cable").register();
    public static final CableEntry TRANSITION_PERIPHERAL_CABLE = peripheralCable("transition_peripheral_cable",
            HardwareEra.TRANSITION, "periph_transition", "usb_white", "dvi").named("Transition Peripheral Cable")
            .register();
    public static final CableEntry PERIPHERAL_CABLE = peripheralCable("peripheral_cable", HardwareEra.STANDARD,
            "periph_standard", "usb3", "hdmi").named("Peripheral Cable").register();
    public static final CableEntry ADVANCED_PERIPHERAL_CABLE = peripheralCable("advanced_peripheral_cable",
            HardwareEra.ADVANCED, "periph_advanced", "usbc", "dp").named("Advanced Peripheral Cable").register();
    // The Exa's titanium braid: USB-C at both ends, its video plug the Thunderbolt-class one the Exa's screens take.
    public static final CableEntry EXA_PERIPHERAL_CABLE = peripheralCable("exa_peripheral_cable", HardwareEra.EXA,
            "periph_exa", "usbc_ti", "usbc_ti").named("Exa Peripheral Cable").register();

    /*
     * Routers and repeaters: plain blocks with six equal faces, each a plate with its era's connector, framed in the
     * kind's colour, with two lamps. A router per era joins its access line to its backbone (the Personal Router is the
     * Legacy one); the optical routers turn and branch the fibre; a repeater per era renews a run's range. The Server
     * Router's back is its Mainframe uplink.
     */

    public static final BlockEntry<RouterBlock> VINTAGE_ROUTER =
            router("vintage_router", HardwareEra.VINTAGE, false, "router_vintage").named("Vintage Router").register();
    public static final BlockEntry<RouterBlock> PERSONAL_ROUTER =
            router("personal_router", HardwareEra.LEGACY, false, "router_legacy").named("Personal Router").register();
    public static final BlockEntry<RouterBlock> TRANSITION_ROUTER = router("transition_router",
            HardwareEra.TRANSITION, false, "router_transition").named("Transition Router").register();
    public static final BlockEntry<RouterBlock> STANDARD_ROUTER = router("standard_router", HardwareEra.STANDARD,
            false, "router_standard").named("Standard Router").register();
    public static final BlockEntry<RouterBlock> ADVANCED_ROUTER = router("advanced_router", HardwareEra.ADVANCED,
            false, "router_advanced").named("Advanced Router").register();
    public static final BlockEntry<RouterBlock> OPTICAL_ROUTER = router("optical_router", HardwareEra.STANDARD,
            true, "optical_standard").named("Optical Router").register();
    public static final BlockEntry<RouterBlock> ADVANCED_OPTICAL_ROUTER = router("advanced_optical_router",
            HardwareEra.ADVANCED, true, "optical_advanced").named("Advanced Optical Router").register();
    public static final BlockEntry<RouterBlock> EXA_ROUTER = router("exa_router", HardwareEra.EXA, false,
            "router_exa").named("Exa Router").register();
    public static final BlockEntry<RouterBlock> EXA_OPTICAL_ROUTER = router("exa_optical_router", HardwareEra.EXA,
            true, "optical_exa").named("Exa Optical Router").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RouterBlockEntity>> ROUTER_BE =
            CONTENT.blockEntity("personal_router", RouterBlockEntity::new, VINTAGE_ROUTER, PERSONAL_ROUTER,
                    TRANSITION_ROUTER, STANDARD_ROUTER, ADVANCED_ROUTER, OPTICAL_ROUTER, ADVANCED_OPTICAL_ROUTER,
                    EXA_ROUTER, EXA_OPTICAL_ROUTER);

    public static final BlockEntry<RepeaterBlock> VINTAGE_REPEATER =
            repeater("vintage_repeater", HardwareEra.VINTAGE).named("Vintage Repeater").register();
    public static final BlockEntry<RepeaterBlock> LEGACY_REPEATER =
            repeater("legacy_repeater", HardwareEra.LEGACY).named("Legacy Repeater").register();
    public static final BlockEntry<RepeaterBlock> TRANSITION_REPEATER =
            repeater("transition_repeater", HardwareEra.TRANSITION).named("Transition Repeater").register();
    public static final BlockEntry<RepeaterBlock> STANDARD_REPEATER =
            repeater("standard_repeater", HardwareEra.STANDARD).named("Standard Repeater").register();
    public static final BlockEntry<RepeaterBlock> ADVANCED_REPEATER =
            repeater("advanced_repeater", HardwareEra.ADVANCED).named("Advanced Repeater").register();
    public static final BlockEntry<RepeaterBlock> EXA_REPEATER =
            repeater("exa_repeater", HardwareEra.EXA).named("Exa Repeater").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RepeaterBlockEntity>> REPEATER_BE =
            CONTENT.blockEntity("repeater", RepeaterBlockEntity::new, VINTAGE_REPEATER, LEGACY_REPEATER,
                    TRANSITION_REPEATER, STANDARD_REPEATER, ADVANCED_REPEATER, EXA_REPEATER);

    /*
     * Hubs of the peripheral line, the same plain blocks as the routers: each takes one of its computer's device ports
     * and offers its own, two on the Vintage's switch box, four on the Legacy and Transition USB hubs, seven on the
     * Standard and Advanced ones, ten on the Exa's.
     */

    public static final BlockEntry<HubBlock> VINTAGE_HUB = hub("vintage_hub", HardwareEra.VINTAGE)
            .named("Vintage Hub").register();
    public static final BlockEntry<HubBlock> LEGACY_HUB = hub("legacy_hub", HardwareEra.LEGACY)
            .named("Legacy Hub").register();
    public static final BlockEntry<HubBlock> TRANSITION_HUB = hub("transition_hub", HardwareEra.TRANSITION)
            .named("Transition Hub").register();
    public static final BlockEntry<HubBlock> STANDARD_HUB = hub("standard_hub", HardwareEra.STANDARD)
            .named("Standard Hub").register();
    public static final BlockEntry<HubBlock> ADVANCED_HUB = hub("advanced_hub", HardwareEra.ADVANCED)
            .named("Advanced Hub").register();
    public static final BlockEntry<HubBlock> EXA_HUB = hub("exa_hub", HardwareEra.EXA).named("Exa Hub").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HubBlockEntity>> HUB_BE =
            CONTENT.blockEntity("hub", HubBlockEntity::new, VINTAGE_HUB, LEGACY_HUB, TRANSITION_HUB, STANDARD_HUB,
                    ADVANCED_HUB, EXA_HUB);

    /*
     * The Server Routers, one per era from the Legacy on (the Vintage's racks join the backbone directly): each face a
     * bank of copper jacks over its era's backbone ports, and a rack budget that doubles with every era. The Standard
     * one keeps the name the router had before it had eras.
     */

    public static final BlockEntry<ServerRouterBlock> LEGACY_SERVER_ROUTER = serverRouter("legacy_server_router",
            HardwareEra.LEGACY, "server_router_legacy").named("Legacy Server Router").register();
    public static final BlockEntry<ServerRouterBlock> TRANSITION_SERVER_ROUTER = serverRouter(
            "transition_server_router", HardwareEra.TRANSITION, "server_router_transition")
            .named("Transition Server Router").register();
    public static final BlockEntry<ServerRouterBlock> SERVER_ROUTER =
            serverRouter("server_router", HardwareEra.STANDARD, "server_router").named("Server Router").register();
    public static final BlockEntry<ServerRouterBlock> ADVANCED_SERVER_ROUTER = serverRouter("advanced_server_router",
            HardwareEra.ADVANCED, "server_router_advanced").named("Advanced Server Router").register();
    public static final BlockEntry<ServerRouterBlock> EXA_SERVER_ROUTER = serverRouter("exa_server_router",
            HardwareEra.EXA, "server_router_exa").named("Exa Server Router").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ServerRouterBlockEntity>> SERVER_ROUTER_BE =
            CONTENT.blockEntity("server_router", ServerRouterBlockEntity::new, LEGACY_SERVER_ROUTER,
                    TRANSITION_SERVER_ROUTER, SERVER_ROUTER, ADVANCED_SERVER_ROUTER, EXA_SERVER_ROUTER);

    /*
     * Mainframes: the same orchestrator and block entity in every era, differing by era, accepted board, cabinet and
     * skin. A 3x2x2 cabinet drawn as one model by the origin; the origin hands its item over itself when
     * broken, and the part blocks of the structure are taken down without drops.
     */

    public static final BlockEntry<MainframeBlock> MAINFRAME =
            mainframe("mainframe", HardwareEra.STANDARD).named("Mainframe").register();
    public static final BlockEntry<MainframeBlock> VINTAGE_MAINFRAME =
            mainframe("vintage_mainframe", HardwareEra.VINTAGE).named("Vintage Mainframe").register();
    public static final BlockEntry<MainframeBlock> LEGACY_MAINFRAME =
            mainframe("legacy_mainframe", HardwareEra.LEGACY).named("Legacy Mainframe").register();
    public static final BlockEntry<MainframeBlock> TRANSITION_MAINFRAME =
            mainframe("transition_mainframe", HardwareEra.TRANSITION).named("Transition Mainframe").register();
    public static final BlockEntry<MainframeBlock> ADVANCED_MAINFRAME =
            mainframe("advanced_mainframe", HardwareEra.ADVANCED).named("Advanced Mainframe").register();
    public static final BlockEntry<MainframePartBlock> MAINFRAME_PART =
            CONTENT.block("mainframe_part", MainframePartBlock::new).properties(ComputingModule::mainframeProperties)
                    .named("Mainframe").look(MAINFRAME_BODY).tag(BlockTags.MINEABLE_WITH_PICKAXE).register();

    /** Quince's Mainframe of each era from the Transition, which takes Quince's logic board alone. */
    public static final BlockEntry<QuinceMainframeBlock> QUINCE_MAINFRAME_TRANSITION = quinceMainframe(
            HardwareEra.TRANSITION, QuinceBoards.MAINFRAME_TRANSITION).named("Quince Mainframe (Transition)")
            .register();
    public static final BlockEntry<QuinceMainframeBlock> QUINCE_MAINFRAME_STANDARD = quinceMainframe(
            HardwareEra.STANDARD, QuinceBoards.MAINFRAME_STANDARD).named("Quince Mainframe (Standard)").register();
    public static final BlockEntry<QuinceMainframeBlock> QUINCE_MAINFRAME_ADVANCED = quinceMainframe(
            HardwareEra.ADVANCED, QuinceBoards.MAINFRAME_ADVANCED).named("Quince Mainframe (Advanced)").register();

    /*
     * The makers' own Mainframes (computers/docs/design/computers.md): Sun's Starflare and Pakard's Hyperdomes take the
     * boards of their own line alone, from their era on; IMB's Exa Mainframe is the Exa's, on the Exa's MTX boards.
     */
    public static final BlockEntry<HouseMainframeBlock> STARFLARE_MAINFRAME = houseMainframe("starflare_mainframe",
            MainframeBlockEntity.house(HardwareEra.VINTAGE, HouseBoards.SUN_STARFLARE)).named("Sun Starflare")
            .register();
    public static final BlockEntry<HouseMainframeBlock> HYPERDOME_MAINFRAME = houseMainframe("hyperdome_mainframe",
            MainframeBlockEntity.house(HardwareEra.LEGACY, HouseBoards.PAKARD_HYPERDOME)).named("Pakard Hyperdome")
            .register();
    public static final BlockEntry<HouseMainframeBlock> HYPERDOME_2_MAINFRAME = houseMainframe(
            "hyperdome_2_mainframe", MainframeBlockEntity.house(HardwareEra.TRANSITION, HouseBoards.PAKARD_HYPERDOME_2))
            .named("Pakard Hyperdome 2").register();
    public static final BlockEntry<HouseMainframeBlock> EXA_MAINFRAME = houseMainframe("exa_mainframe",
            MainframeBlockEntity.computer(HardwareEra.EXA)).named("IMB Exa Mainframe").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MainframeBlockEntity>> MAINFRAME_BE =
            CONTENT.blockEntity("mainframe", MainframeBlockEntity::new, MAINFRAME, VINTAGE_MAINFRAME, LEGACY_MAINFRAME,
                    TRANSITION_MAINFRAME, ADVANCED_MAINFRAME, QUINCE_MAINFRAME_TRANSITION, QUINCE_MAINFRAME_STANDARD,
                    QUINCE_MAINFRAME_ADVANCED, STARFLARE_MAINFRAME, HYPERDOME_MAINFRAME, HYPERDOME_2_MAINFRAME,
                    EXA_MAINFRAME);

    /*
     * Subframes (computers/docs/design/computers.md): the computers made to lend to the Mainframe, one for each era, a
     * 1x2x2 cabinet drawn as one model by the origin; their other blocks are the Mainframe's part block.
     */
    public static final BlockEntry<SubframeBlock> SUBFRAME =
            subframe("subframe", HardwareEra.STANDARD).named("Subframe").register();
    public static final BlockEntry<SubframeBlock> VINTAGE_SUBFRAME =
            subframe("vintage_subframe", HardwareEra.VINTAGE).named("Vintage Subframe").register();
    public static final BlockEntry<SubframeBlock> LEGACY_SUBFRAME =
            subframe("legacy_subframe", HardwareEra.LEGACY).named("Legacy Subframe").register();
    public static final BlockEntry<SubframeBlock> TRANSITION_SUBFRAME =
            subframe("transition_subframe", HardwareEra.TRANSITION).named("Transition Subframe").register();
    public static final BlockEntry<SubframeBlock> ADVANCED_SUBFRAME =
            subframe("advanced_subframe", HardwareEra.ADVANCED).named("Advanced Subframe").register();
    public static final BlockEntry<SubframeBlock> EXA_SUBFRAME =
            subframe("exa_subframe", HardwareEra.EXA).named("Exa Subframe").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SubframeBlockEntity>> SUBFRAME_BE =
            CONTENT.blockEntity("subframe", SubframeBlockEntity::new, SUBFRAME, VINTAGE_SUBFRAME, LEGACY_SUBFRAME,
                    TRANSITION_SUBFRAME, ADVANCED_SUBFRAME, EXA_SUBFRAME);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MainframePartBlockEntity>>
            MAINFRAME_PART_BE = CONTENT.blockEntity("mainframe_part", MainframePartBlockEntity::new, MAINFRAME_PART);

    /*
     * WAN Gateway Computers, a computer at either end of a long-distance line, one for each era as the line is: a
     * 4x2x2 cabinet a block wider than the Mainframe's, drawn as one model by the origin, which hands its item over
     * itself when broken; the part blocks are taken down without drops.
     */
    public static final BlockEntry<WanGatewayBlock> WAN_GATEWAY =
            wanGateway("wan_gateway", HardwareEra.STANDARD).named("WAN Gateway Computer").register();
    public static final BlockEntry<WanGatewayBlock> VINTAGE_WAN_GATEWAY =
            wanGateway("vintage_wan_gateway", HardwareEra.VINTAGE).named("Vintage WAN Gateway Computer").register();
    public static final BlockEntry<WanGatewayBlock> LEGACY_WAN_GATEWAY =
            wanGateway("legacy_wan_gateway", HardwareEra.LEGACY).named("Legacy WAN Gateway Computer").register();
    public static final BlockEntry<WanGatewayBlock> TRANSITION_WAN_GATEWAY =
            wanGateway("transition_wan_gateway", HardwareEra.TRANSITION).named("Transition WAN Gateway Computer")
                    .register();
    public static final BlockEntry<WanGatewayBlock> ADVANCED_WAN_GATEWAY =
            wanGateway("advanced_wan_gateway", HardwareEra.ADVANCED).named("Advanced WAN Gateway Computer")
                    .register();
    public static final BlockEntry<WanGatewayPartBlock> WAN_GATEWAY_PART =
            CONTENT.block("wan_gateway_part", WanGatewayPartBlock::new).properties(ComputingModule::mainframeProperties)
                    .named("WAN Gateway Computer").look(MAINFRAME_BODY).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                    .register();

    // Quince's, from the Transition on, taking Quince's logic board for the Mainframe of its era.
    public static final BlockEntry<QuinceWanGatewayBlock> QUINCE_WAN_GATEWAY_TRANSITION = quinceWanGateway(
            HardwareEra.TRANSITION, QuinceBoards.MAINFRAME_TRANSITION).named("Quince WAN Gateway Computer (Transition)")
            .register();
    public static final BlockEntry<QuinceWanGatewayBlock> QUINCE_WAN_GATEWAY_STANDARD = quinceWanGateway(
            HardwareEra.STANDARD, QuinceBoards.MAINFRAME_STANDARD).named("Quince WAN Gateway Computer (Standard)")
            .register();
    public static final BlockEntry<QuinceWanGatewayBlock> QUINCE_WAN_GATEWAY_ADVANCED = quinceWanGateway(
            HardwareEra.ADVANCED, QuinceBoards.MAINFRAME_ADVANCED).named("Quince WAN Gateway Computer (Advanced)")
            .register();
    // The Exa's, on the Exa Mainframe's cabinet, its ports the Hollow-Core Fibre's (computers/docs/design/network.md).
    public static final BlockEntry<WanGatewayBlock> EXA_WAN_GATEWAY =
            wanGateway("exa_wan_gateway", HardwareEra.EXA).named("Exa WAN Gateway Computer").register();
    // Sun's carrier-grade Netra line, one an era of SPARC, each on Sun's server board of its era.
    public static final BlockEntry<HouseWanGatewayBlock> SUN_NETRA_T1 = houseWanGateway("sun_netra_t1",
            HardwareEra.VINTAGE, HouseBoards.SUN_ULTRA_60).named("Sun Netra T1").register();
    public static final BlockEntry<HouseWanGatewayBlock> SUN_NETRA_240 = houseWanGateway("sun_netra_240",
            HardwareEra.LEGACY, FormFactor.EEB).named("Sun Netra 240").register();
    public static final BlockEntry<HouseWanGatewayBlock> SUN_NETRA_T2000 = houseWanGateway("sun_netra_t2000",
            HardwareEra.TRANSITION, FormFactor.EEB).named("Sun Netra T2000").register();
    public static final BlockEntry<HouseWanGatewayBlock> PROPHET_NETRA_SPARC_T4_1 = houseWanGateway(
            "prophet_netra_sparc_t4_1", HardwareEra.STANDARD, FormFactor.EEB).named("Prophet Netra SPARC T4-1")
            .register();
    public static final BlockEntry<HouseWanGatewayBlock> PROPHET_NETRA_SPARC_S7_2 = houseWanGateway(
            "prophet_netra_sparc_s7_2", HardwareEra.ADVANCED, FormFactor.EEB).named("Prophet Netra SPARC S7-2")
            .register();
    // Pakard's Integrum cx line, one an era of the Itanic, each on Pakard's server board of its era.
    public static final BlockEntry<HouseWanGatewayBlock> PAKARD_INTEGRUM_CX2600 = houseWanGateway(
            "pakard_integrum_cx2600", HardwareEra.LEGACY, HouseBoards.PAKARD_ZX1).named("Pakard Integrum cx2600")
            .register();
    public static final BlockEntry<HouseWanGatewayBlock> PAKARD_INTEGRUM_CX2620 = houseWanGateway(
            "pakard_integrum_cx2620", HardwareEra.TRANSITION, HouseBoards.PAKARD_ZX2).named("Pakard Integrum cx2620")
            .register();
    public static final BlockEntry<HouseWanGatewayBlock> PAKARD_INTEGRUM_CX2800_I2 = houseWanGateway(
            "pakard_integrum_cx2800_i2", HardwareEra.STANDARD, FormFactor.EEB).named("Pakard Integrum cx2800 i2")
            .register();
    public static final BlockEntry<HouseWanGatewayBlock> PAKARD_INTEGRUM_CX2800_I6 = houseWanGateway(
            "pakard_integrum_cx2800_i6", HardwareEra.ADVANCED, FormFactor.EEB).named("Pakard Integrum cx2800 i6")
            .register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WanGatewayBlockEntity>> WAN_GATEWAY_BE =
            CONTENT.blockEntity("wan_gateway", WanGatewayBlockEntity::new, WAN_GATEWAY, VINTAGE_WAN_GATEWAY,
                    LEGACY_WAN_GATEWAY, TRANSITION_WAN_GATEWAY, ADVANCED_WAN_GATEWAY, QUINCE_WAN_GATEWAY_TRANSITION,
                    QUINCE_WAN_GATEWAY_STANDARD, QUINCE_WAN_GATEWAY_ADVANCED, EXA_WAN_GATEWAY, SUN_NETRA_T1,
                    SUN_NETRA_240, SUN_NETRA_T2000, PROPHET_NETRA_SPARC_T4_1, PROPHET_NETRA_SPARC_S7_2,
                    PAKARD_INTEGRUM_CX2600, PAKARD_INTEGRUM_CX2620, PAKARD_INTEGRUM_CX2800_I2,
                    PAKARD_INTEGRUM_CX2800_I6);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WanGatewayPartBlockEntity>>
            WAN_GATEWAY_PART_BE = CONTENT.blockEntity("wan_gateway_part", WanGatewayPartBlockEntity::new,
                    WAN_GATEWAY_PART);

    /*
     * Mining Computers, the rigs that mine Teracoin, from the Transition on: an open frame, the Transition's in one
     * block, the Standard's and the Advanced's two blocks wide, drawn as one model by the origin, which hands its item
     * over itself when broken; the second block is taken down without drops.
     */
    public static final BlockEntry<MiningComputerBlock> MINING_COMPUTER_TRANSITION =
            miningComputer("mining_computer_transition", HardwareEra.TRANSITION)
                    .named("Mining Computer (Transition)").register();
    public static final BlockEntry<MiningComputerBlock> MINING_COMPUTER_STANDARD =
            miningComputer("mining_computer_standard", HardwareEra.STANDARD)
                    .named("Mining Computer (Standard)").register();
    public static final BlockEntry<MiningComputerBlock> MINING_COMPUTER_ADVANCED =
            miningComputer("mining_computer_advanced", HardwareEra.ADVANCED)
                    .named("Mining Computer (Advanced)").register();
    public static final BlockEntry<MiningComputerBlock> MINING_COMPUTER_EXA =
            miningComputer("mining_computer_exa", HardwareEra.EXA).named("Mining Computer (Exa)").register();
    public static final BlockEntry<MiningComputerPartBlock> MINING_COMPUTER_PART =
            CONTENT.block("mining_computer_part", MiningComputerPartBlock::new)
                    .properties(ComputingModule::rigProperties).named("Mining Computer").look(RIG_BODY)
                    .tag(BlockTags.MINEABLE_WITH_PICKAXE).register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MiningComputerBlockEntity>>
            MINING_COMPUTER_BE = CONTENT.blockEntity("mining_computer", MiningComputerBlockEntity::new,
                    MINING_COMPUTER_TRANSITION, MINING_COMPUTER_STANDARD, MINING_COMPUTER_ADVANCED,
                    MINING_COMPUTER_EXA);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MiningComputerPartBlockEntity>>
            MINING_COMPUTER_PART_BE = CONTENT.blockEntity("mining_computer_part",
                    MiningComputerPartBlockEntity::new, MINING_COMPUTER_PART);

    /* Blockwright's ASICs, a block each, made only to mine: the Standard's Forge S1 and the Advanced's Forge A2. */
    public static final BlockEntry<AsicBlock> ASIC_FORGE_S1 = asic(AsicModel.FORGE_S1)
            .named("Blockwright Forge S1").register();
    public static final BlockEntry<AsicBlock> ASIC_FORGE_A2 = asic(AsicModel.FORGE_A2)
            .named("Blockwright Forge A2").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AsicBlockEntity>> ASIC_BE =
            CONTENT.blockEntity("asic", AsicBlockEntity::new, ASIC_FORGE_S1, ASIC_FORGE_A2);

    /*
     * Monitors, era by era: the Vintage terminal tubes (paper-white, green, amber, and the sixteen-colour CGA), the
     * Legacy colour tube, and the flat panels from the Transition on. A screen is meant to be looked at, so its front
     * faces the player who placed it.
     */

    public static final BlockEntry<MonitorBlock> MONO_I_MONITOR =
            monitor("mono_i_monitor", MonitorKind.MONO_I).named("Mono I Monitor").register();
    public static final BlockEntry<MonitorBlock> VINTAGE_MONITOR =
            monitor("vintage_monitor", MonitorKind.MONO_II).named("Mono II Monitor").register();
    public static final BlockEntry<MonitorBlock> AMBER_MONITOR =
            monitor("amber_monitor", MonitorKind.AMBER).named("Amber Monitor").register();
    public static final BlockEntry<MonitorBlock> CGA_MONITOR =
            monitor("cga_monitor", MonitorKind.CGA).named("CGA Monitor").register();
    public static final BlockEntry<MonitorBlock> LEGACY_MONITOR =
            monitor("legacy_monitor", MonitorKind.LEGACY).named("Legacy Monitor").register();
    public static final BlockEntry<MonitorBlock> TRANSITION_MONITOR =
            monitor("transition_monitor", MonitorKind.TRANSITION).named("Transition Monitor").register();
    public static final BlockEntry<MonitorBlock> MONITOR =
            monitor("monitor", MonitorKind.STANDARD).named("Monitor").register();
    public static final BlockEntry<MonitorBlock> COLOR_MONITOR =
            monitor("color_monitor", MonitorKind.COLOR).named("Color Monitor").register();
    // The touch versions of the two flat panels of the Standard and the Advanced, used by touching their glass.
    public static final BlockEntry<MonitorBlock> TOUCH_MONITOR =
            monitor("touch_monitor", MonitorKind.TOUCH_STANDARD).named("Touch Monitor").register();
    public static final BlockEntry<MonitorBlock> ADVANCED_TOUCH_MONITOR =
            monitor("advanced_touch_monitor", MonitorKind.TOUCH_ADVANCED).named("Advanced Touch Monitor").register();
    // The Exa's displays: the Exa Monitor, its touch version, and the Holographic Monitor projecting over its plinth.
    public static final BlockEntry<MonitorBlock> EXA_MONITOR =
            monitor("exa_monitor", MonitorKind.EXA).named("Exa Monitor").register();
    public static final BlockEntry<MonitorBlock> EXA_TOUCH_MONITOR =
            monitor("exa_touch_monitor", MonitorKind.TOUCH_EXA).named("Exa Touch Monitor").register();
    public static final BlockEntry<MonitorBlock> HOLOGRAPHIC_MONITOR =
            monitor("holographic_monitor", MonitorKind.HOLOGRAPHIC).named("Holographic Monitor").register();
    // Quince's displays, for its towers, which have no screen of their own.
    public static final BlockEntry<MonitorBlock> QUINCE_LEGACY_MONITOR =
            monitor("quince_legacy_monitor", MonitorKind.QUINCE_LEGACY).named("Quince Display (Legacy)").register();
    public static final BlockEntry<MonitorBlock> QUINCE_TRANSITION_MONITOR =
            monitor("quince_transition_monitor", MonitorKind.QUINCE_TRANSITION).named("Quince Display (Transition)")
                    .register();
    public static final BlockEntry<MonitorBlock> QUINCE_STANDARD_MONITOR =
            monitor("quince_standard_monitor", MonitorKind.QUINCE_STANDARD).named("Quince Display (Standard)")
                    .register();
    public static final BlockEntry<MonitorBlock> QUINCE_ADVANCED_MONITOR =
            monitor("quince_advanced_monitor", MonitorKind.QUINCE_ADVANCED).named("Quince Display (Advanced)")
                    .register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MonitorBlockEntity>> MONITOR_BE =
            CONTENT.blockEntity("monitor", MonitorBlockEntity::new, MONO_I_MONITOR, VINTAGE_MONITOR, AMBER_MONITOR,
                    CGA_MONITOR, LEGACY_MONITOR, TRANSITION_MONITOR, MONITOR, COLOR_MONITOR, TOUCH_MONITOR,
                    ADVANCED_TOUCH_MONITOR, EXA_MONITOR, EXA_TOUCH_MONITOR, HOLOGRAPHIC_MONITOR,
                    QUINCE_LEGACY_MONITOR, QUINCE_TRANSITION_MONITOR,
                    QUINCE_STANDARD_MONITOR, QUINCE_ADVANCED_MONITOR);

    /*
     * The small computers. Each machine comes in the tower of each age up to the Transition, and from the Standard
     * age on in three cases, a block each: Neutral (plain id, as the case of the age with nothing added), High
     * Performance and Aesthetic. The case is its look alone; the machine, its block entity and what it takes are
     * the same in all of them.
     */

    public static final BlockEntry<PersonalComputerBlock> PERSONAL_COMPUTER =
            personalComputer("personal_computer", HardwareEra.STANDARD, CaseStyle.NEUTRAL)
                    .named("Personal Computer").register();
    public static final BlockEntry<PersonalComputerBlock> HIGH_PERFORMANCE_PERSONAL_COMPUTER =
            personalComputer("high_performance_personal_computer", HardwareEra.STANDARD, CaseStyle.HIGH_PERFORMANCE)
                    .named("High Performance Personal Computer").register();
    public static final BlockEntry<PersonalComputerBlock> AESTHETIC_PERSONAL_COMPUTER =
            personalComputer("aesthetic_personal_computer", HardwareEra.STANDARD, CaseStyle.AESTHETIC)
                    .named("Aesthetic Personal Computer").register();
    public static final BlockEntry<PersonalComputerBlock> VINTAGE_PERSONAL_COMPUTER =
            personalComputer("vintage_personal_computer", HardwareEra.VINTAGE, CaseStyle.SOLE)
                    .named("Vintage Personal Computer").register();
    public static final BlockEntry<PersonalComputerBlock> LEGACY_PERSONAL_COMPUTER =
            personalComputer("legacy_personal_computer", HardwareEra.LEGACY, CaseStyle.SOLE)
                    .named("Legacy Personal Computer").register();
    public static final BlockEntry<PersonalComputerBlock> TRANSITION_PERSONAL_COMPUTER =
            personalComputer("transition_personal_computer", HardwareEra.TRANSITION, CaseStyle.SOLE)
                    .named("Transition Personal Computer").register();
    public static final BlockEntry<PersonalComputerBlock> ADVANCED_PERSONAL_COMPUTER =
            personalComputer("advanced_personal_computer", HardwareEra.ADVANCED, CaseStyle.NEUTRAL)
                    .named("Advanced Personal Computer").register();
    public static final BlockEntry<PersonalComputerBlock> ADVANCED_HIGH_PERFORMANCE_PERSONAL_COMPUTER =
            personalComputer("advanced_high_performance_personal_computer", HardwareEra.ADVANCED,
                    CaseStyle.HIGH_PERFORMANCE).named("Advanced High Performance Personal Computer").register();
    public static final BlockEntry<PersonalComputerBlock> ADVANCED_AESTHETIC_PERSONAL_COMPUTER =
            personalComputer("advanced_aesthetic_personal_computer", HardwareEra.ADVANCED, CaseStyle.AESTHETIC)
                    .named("Advanced Aesthetic Personal Computer").register();
    /* The Exa's Personal Computers, in the Exa's three cases (titanium and its cyan line). */
    public static final BlockEntry<PersonalComputerBlock> EXA_PERSONAL_COMPUTER =
            personalComputer("exa_personal_computer", HardwareEra.EXA, CaseStyle.NEUTRAL)
                    .named("Exa Personal Computer").register();
    public static final BlockEntry<PersonalComputerBlock> EXA_HIGH_PERFORMANCE_PERSONAL_COMPUTER =
            personalComputer("exa_high_performance_personal_computer", HardwareEra.EXA, CaseStyle.HIGH_PERFORMANCE)
                    .named("Exa High Performance Personal Computer").register();
    public static final BlockEntry<PersonalComputerBlock> EXA_AESTHETIC_PERSONAL_COMPUTER =
            personalComputer("exa_aesthetic_personal_computer", HardwareEra.EXA, CaseStyle.AESTHETIC)
                    .named("Exa Aesthetic Personal Computer").register();
    /*
     * The Workstation Computers (computers/docs/design/computers.md): the Personal Computer's role with a workstation's
     * capacity, one sober case each era, Vintage to Exa, the Standard's under the plain name as the PC's is.
     */
    public static final BlockEntry<WorkstationComputerBlock> VINTAGE_WORKSTATION_COMPUTER =
            workstationComputer("vintage_workstation_computer", HardwareEra.VINTAGE)
                    .named("Vintage Workstation Computer").register();
    public static final BlockEntry<WorkstationComputerBlock> LEGACY_WORKSTATION_COMPUTER =
            workstationComputer("legacy_workstation_computer", HardwareEra.LEGACY)
                    .named("Legacy Workstation Computer").register();
    public static final BlockEntry<WorkstationComputerBlock> TRANSITION_WORKSTATION_COMPUTER =
            workstationComputer("transition_workstation_computer", HardwareEra.TRANSITION)
                    .named("Transition Workstation Computer").register();
    public static final BlockEntry<WorkstationComputerBlock> WORKSTATION_COMPUTER =
            workstationComputer("workstation_computer", HardwareEra.STANDARD)
                    .named("Workstation Computer").register();
    public static final BlockEntry<WorkstationComputerBlock> ADVANCED_WORKSTATION_COMPUTER =
            workstationComputer("advanced_workstation_computer", HardwareEra.ADVANCED)
                    .named("Advanced Workstation Computer").register();
    public static final BlockEntry<WorkstationComputerBlock> EXA_WORKSTATION_COMPUTER =
            workstationComputer("exa_workstation_computer", HardwareEra.EXA)
                    .named("Exa Workstation Computer").register();
    /*
     * Sun's and Pakard's workstations (computers/docs/design/computers.md), Workstation Computers of closed hardware:
     * the SPARKstations and the Ultra 1, pizza boxes of the Vintage, the Ultra 60, the Blade 1000 and the zx6000,
     * towers.
     */
    public static final BlockEntry<HouseWorkstationBlock> SUN_SPARKSTATION_1 =
            houseWorkstation(HouseWorkstations.SPARKSTATION_1).named("Sun SPARKstation 1").register();
    public static final BlockEntry<HouseWorkstationBlock> SUN_SPARKSTATION_5 =
            houseWorkstation(HouseWorkstations.SPARKSTATION_5).named("Sun SPARKstation 5").register();
    public static final BlockEntry<HouseWorkstationBlock> SUN_SPARKSTATION_20 =
            houseWorkstation(HouseWorkstations.SPARKSTATION_20).named("Sun SPARKstation 20").register();
    public static final BlockEntry<HouseWorkstationBlock> SUN_ULTRA_1 =
            houseWorkstation(HouseWorkstations.ULTRA_1).named("Sun Ultra 1").register();
    public static final BlockEntry<HouseWorkstationBlock> SUN_ULTRA_60 =
            houseWorkstation(HouseWorkstations.ULTRA_60).named("Sun Ultra 60").register();
    public static final BlockEntry<HouseWorkstationBlock> SUN_BLADE_1000 =
            houseWorkstation(HouseWorkstations.BLADE_1000).named("Sun Blade 1000").register();
    public static final BlockEntry<HouseWorkstationBlock> PAKARD_ZX6000 =
            houseWorkstation(HouseWorkstations.ZX6000).named("Pakard zx6000").register();
    /*
     * Quince's computers (computers/docs/design/quince.md): Personal Computers in every way but their cases, each
     * taking only its own logic board.
     */
    public static final BlockEntry<QuinceComputerBlock> RUSSET_128K =
            quinceComputer(QuinceMachines.RUSSET_128K).named("Russet 128K").register();
    /** The qRusset G3 in each of its flavours, in QuinceMachines.G3_FLAVOURS' order. */
    public static final List<BlockEntry<QuinceComputerBlock>> QRUSSET_G3 = List.of(
            quinceComputer(QuinceMachines.QRUSSET_G3.get(0)).named("qRusset G3 (Bondi Blue)").register(),
            quinceComputer(QuinceMachines.QRUSSET_G3.get(1)).named("qRusset G3 (Blueberry)").register(),
            quinceComputer(QuinceMachines.QRUSSET_G3.get(2)).named("qRusset G3 (Strawberry)").register(),
            quinceComputer(QuinceMachines.QRUSSET_G3.get(3)).named("qRusset G3 (Lime)").register(),
            quinceComputer(QuinceMachines.QRUSSET_G3.get(4)).named("qRusset G3 (Grape)").register(),
            quinceComputer(QuinceMachines.QRUSSET_G3.get(5)).named("qRusset G3 (Tangerine)").register());
    public static final BlockEntry<QuinceComputerBlock> RUSSET_POWER_G4 =
            quinceWorkstation(QuinceMachines.RUSSET_POWER_G4).named("Russet Power G4").register();
    public static final BlockEntry<QuinceComputerBlock> QRUSSET_WHITE =
            quinceComputer(QuinceMachines.QRUSSET_WHITE).named("qRusset (White)").register();
    public static final BlockEntry<QuinceComputerBlock> TRANSITION_RUSSET_PRO =
            quinceWorkstation(QuinceMachines.RUSSET_PRO_TRANSITION).named("Russet Pro (Transition)").register();
    public static final BlockEntry<QuinceComputerBlock> QRUSSET_SLIM =
            quinceComputer(QuinceMachines.QRUSSET_THIN).named("qRusset (Slim)").register();
    public static final BlockEntry<QuinceComputerBlock> RUSSET_PRO =
            quinceWorkstation(QuinceMachines.RUSSET_PRO_STANDARD).named("Russet Pro (Standard)").register();
    /** The Advanced qRusset in each of its colours, in QuinceMachines.COLOURS' order. */
    public static final List<BlockEntry<QuinceComputerBlock>> QRUSSET_COLOURS = List.of(
            quinceComputer(QuinceMachines.QRUSSET_COLOURS.get(0)).named("qRusset (Blue)").register(),
            quinceComputer(QuinceMachines.QRUSSET_COLOURS.get(1)).named("qRusset (Green)").register(),
            quinceComputer(QuinceMachines.QRUSSET_COLOURS.get(2)).named("qRusset (Pink)").register(),
            quinceComputer(QuinceMachines.QRUSSET_COLOURS.get(3)).named("qRusset (Silver)").register(),
            quinceComputer(QuinceMachines.QRUSSET_COLOURS.get(4)).named("qRusset (Yellow)").register(),
            quinceComputer(QuinceMachines.QRUSSET_COLOURS.get(5)).named("qRusset (Orange)").register(),
            quinceComputer(QuinceMachines.QRUSSET_COLOURS.get(6)).named("qRusset (Purple)").register());
    public static final BlockEntry<QuinceComputerBlock> RUSSET_STUDIO =
            quinceComputer(QuinceMachines.RUSSET_STUDIO).named("Russet Studio").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PersonalComputerBlockEntity>>
            PERSONAL_COMPUTER_BE = CONTENT.blockEntity("personal_computer", PersonalComputerBlockEntity::new,
                    personalComputers());
    /* The small computers other mods bring, which no block of this mod makes: each joins once blocks are in. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmallComputerBlockEntity>>
            SMALL_COMPUTER_BE = CONTENT.blockEntity("small_computer", SmallComputerBlockEntity::of);

    // Crafting Computer: an ATX computer that executes recipes once a Crafting Card is installed.
    public static final BlockEntry<CraftingComputerBlock> CRAFTING_COMPUTER =
            craftingComputer("crafting_computer", HardwareEra.STANDARD, CaseStyle.NEUTRAL)
                    .named("Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> HIGH_PERFORMANCE_CRAFTING_COMPUTER =
            craftingComputer("high_performance_crafting_computer", HardwareEra.STANDARD, CaseStyle.HIGH_PERFORMANCE)
                    .named("High Performance Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> AESTHETIC_CRAFTING_COMPUTER =
            craftingComputer("aesthetic_crafting_computer", HardwareEra.STANDARD, CaseStyle.AESTHETIC)
                    .named("Aesthetic Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> VINTAGE_CRAFTING_COMPUTER =
            craftingComputer("vintage_crafting_computer", HardwareEra.VINTAGE, CaseStyle.SOLE)
                    .named("Vintage Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> LEGACY_CRAFTING_COMPUTER =
            craftingComputer("legacy_crafting_computer", HardwareEra.LEGACY, CaseStyle.SOLE)
                    .named("Legacy Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> TRANSITION_CRAFTING_COMPUTER =
            craftingComputer("transition_crafting_computer", HardwareEra.TRANSITION, CaseStyle.SOLE)
                    .named("Transition Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> ADVANCED_CRAFTING_COMPUTER =
            craftingComputer("advanced_crafting_computer", HardwareEra.ADVANCED, CaseStyle.NEUTRAL)
                    .named("Advanced Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> ADVANCED_HIGH_PERFORMANCE_CRAFTING_COMPUTER =
            craftingComputer("advanced_high_performance_crafting_computer", HardwareEra.ADVANCED,
                    CaseStyle.HIGH_PERFORMANCE).named("Advanced High Performance Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> ADVANCED_AESTHETIC_CRAFTING_COMPUTER =
            craftingComputer("advanced_aesthetic_crafting_computer", HardwareEra.ADVANCED, CaseStyle.AESTHETIC)
                    .named("Advanced Aesthetic Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> EXA_CRAFTING_COMPUTER =
            craftingComputer("exa_crafting_computer", HardwareEra.EXA, CaseStyle.NEUTRAL)
                    .named("Exa Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> EXA_HIGH_PERFORMANCE_CRAFTING_COMPUTER =
            craftingComputer("exa_high_performance_crafting_computer", HardwareEra.EXA, CaseStyle.HIGH_PERFORMANCE)
                    .named("Exa High Performance Crafting Computer").register();
    public static final BlockEntry<CraftingComputerBlock> EXA_AESTHETIC_CRAFTING_COMPUTER =
            craftingComputer("exa_aesthetic_crafting_computer", HardwareEra.EXA, CaseStyle.AESTHETIC)
                    .named("Exa Aesthetic Crafting Computer").register();
    /*
     * Quince's Crafting Computers (computers/docs/design/quince.md): the Russet Pros' and the Studio's cases, each on a
     * board of its own with four slots for the Crafting Cards.
     */
    public static final BlockEntry<QuinceCraftingComputerBlock> TRANSITION_RUSSET_PRO_CRAFTING_COMPUTER =
            quinceCraftingComputer(QuinceMachines.RUSSET_PRO_TRANSITION, QuinceBoards.CRAFTING_PRO_TRANSITION)
                    .named("Russet Pro Crafting Computer (Transition)").register();
    public static final BlockEntry<QuinceCraftingComputerBlock> RUSSET_PRO_CRAFTING_COMPUTER =
            quinceCraftingComputer(QuinceMachines.RUSSET_PRO_STANDARD, QuinceBoards.CRAFTING_PRO_STANDARD)
                    .named("Russet Pro Crafting Computer (Standard)").register();
    public static final BlockEntry<QuinceCraftingComputerBlock> RUSSET_STUDIO_CRAFTING_COMPUTER =
            quinceCraftingComputer(QuinceMachines.RUSSET_STUDIO, QuinceBoards.CRAFTING_STUDIO)
                    .named("Russet Studio Crafting Computer").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CraftingComputerBlockEntity>>
            CRAFTING_COMPUTER_BE = CONTENT.blockEntity("crafting_computer", CraftingComputerBlockEntity::new,
                    CRAFTING_COMPUTER, HIGH_PERFORMANCE_CRAFTING_COMPUTER, AESTHETIC_CRAFTING_COMPUTER,
                    VINTAGE_CRAFTING_COMPUTER, LEGACY_CRAFTING_COMPUTER, TRANSITION_CRAFTING_COMPUTER,
                    ADVANCED_CRAFTING_COMPUTER, ADVANCED_HIGH_PERFORMANCE_CRAFTING_COMPUTER,
                    ADVANCED_AESTHETIC_CRAFTING_COMPUTER, EXA_CRAFTING_COMPUTER, EXA_HIGH_PERFORMANCE_CRAFTING_COMPUTER,
                    EXA_AESTHETIC_CRAFTING_COMPUTER, TRANSITION_RUSSET_PRO_CRAFTING_COMPUTER,
                    RUSSET_PRO_CRAFTING_COMPUTER, RUSSET_STUDIO_CRAFTING_COMPUTER);

    /*
     * Cluster Management Computer: a full computer that, with a Cluster Interface Card, drives every
     * supercomputer fabric and datacenter section on its network as one machine.
     */
    public static final BlockEntry<ClusterManagementComputerBlock> CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("cluster_management_computer", HardwareEra.STANDARD, CaseStyle.NEUTRAL)
                    .named("Cluster Management Computer").register();
    public static final BlockEntry<ClusterManagementComputerBlock> HIGH_PERFORMANCE_CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("high_performance_cluster_management_computer", HardwareEra.STANDARD,
                    CaseStyle.HIGH_PERFORMANCE).named("High Performance Cluster Management Computer").register();
    public static final BlockEntry<ClusterManagementComputerBlock> AESTHETIC_CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("aesthetic_cluster_management_computer", HardwareEra.STANDARD,
                    CaseStyle.AESTHETIC).named("Aesthetic Cluster Management Computer").register();
    public static final BlockEntry<ClusterManagementComputerBlock> VINTAGE_CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("vintage_cluster_management_computer", HardwareEra.VINTAGE, CaseStyle.SOLE)
                    .named("Vintage Cluster Management Computer").register();
    public static final BlockEntry<ClusterManagementComputerBlock> LEGACY_CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("legacy_cluster_management_computer", HardwareEra.LEGACY, CaseStyle.SOLE)
                    .named("Legacy Cluster Management Computer").register();
    public static final BlockEntry<ClusterManagementComputerBlock> TRANSITION_CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("transition_cluster_management_computer", HardwareEra.TRANSITION,
                    CaseStyle.SOLE).named("Transition Cluster Management Computer").register();
    public static final BlockEntry<ClusterManagementComputerBlock> ADVANCED_CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("advanced_cluster_management_computer", HardwareEra.ADVANCED,
                    CaseStyle.NEUTRAL).named("Advanced Cluster Management Computer").register();
    public static final BlockEntry<ClusterManagementComputerBlock>
            ADVANCED_HIGH_PERFORMANCE_CLUSTER_MANAGEMENT_COMPUTER = clusterManagementComputer(
                    "advanced_high_performance_cluster_management_computer", HardwareEra.ADVANCED,
                    CaseStyle.HIGH_PERFORMANCE).named("Advanced High Performance Cluster Management Computer")
                    .register();
    public static final BlockEntry<ClusterManagementComputerBlock> ADVANCED_AESTHETIC_CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("advanced_aesthetic_cluster_management_computer", HardwareEra.ADVANCED,
                    CaseStyle.AESTHETIC).named("Advanced Aesthetic Cluster Management Computer").register();
    public static final BlockEntry<ClusterManagementComputerBlock> EXA_CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("exa_cluster_management_computer", HardwareEra.EXA, CaseStyle.NEUTRAL)
                    .named("Exa Cluster Management Computer").register();
    public static final BlockEntry<ClusterManagementComputerBlock> EXA_HIGH_PERFORMANCE_CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("exa_high_performance_cluster_management_computer", HardwareEra.EXA,
                    CaseStyle.HIGH_PERFORMANCE).named("Exa High Performance Cluster Management Computer").register();
    public static final BlockEntry<ClusterManagementComputerBlock> EXA_AESTHETIC_CLUSTER_MANAGEMENT_COMPUTER =
            clusterManagementComputer("exa_aesthetic_cluster_management_computer", HardwareEra.EXA,
                    CaseStyle.AESTHETIC).named("Exa Aesthetic Cluster Management Computer").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ClusterManagementComputerBlockEntity>>
            CLUSTER_MANAGEMENT_COMPUTER_BE = CONTENT.blockEntity("cluster_management_computer",
                    ClusterManagementComputerBlockEntity::new, CLUSTER_MANAGEMENT_COMPUTER,
                    HIGH_PERFORMANCE_CLUSTER_MANAGEMENT_COMPUTER, AESTHETIC_CLUSTER_MANAGEMENT_COMPUTER,
                    VINTAGE_CLUSTER_MANAGEMENT_COMPUTER, LEGACY_CLUSTER_MANAGEMENT_COMPUTER,
                    TRANSITION_CLUSTER_MANAGEMENT_COMPUTER, ADVANCED_CLUSTER_MANAGEMENT_COMPUTER,
                    ADVANCED_HIGH_PERFORMANCE_CLUSTER_MANAGEMENT_COMPUTER,
                    ADVANCED_AESTHETIC_CLUSTER_MANAGEMENT_COMPUTER, EXA_CLUSTER_MANAGEMENT_COMPUTER,
                    EXA_HIGH_PERFORMANCE_CLUSTER_MANAGEMENT_COMPUTER, EXA_AESTHETIC_CLUSTER_MANAGEMENT_COMPUTER);

    /*
     * The HBW Interface: a supercomputer's racks are tied together by the high-compute fabric and uplinked to the
     * data network by one of these. The Standard's, and the Advanced's that takes the OSFP fabric and the OM5 backbone.
     */
    public static final BlockEntry<HbwInterfaceBlock> HBW_INTERFACE =
            CONTENT.block("hbw_interface", properties -> new HbwInterfaceBlock(properties, HardwareEra.STANDARD))
            .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(2.0F).noOcclusion())
            .named("HBW Interface").look(IBlockLook::column).item().tab(shelf(Shelf.NETWORK, HardwareEra.STANDARD))
            .register();
    public static final BlockEntry<HbwInterfaceBlock> ADVANCED_HBW_INTERFACE =
            CONTENT.block("advanced_hbw_interface", properties -> new HbwInterfaceBlock(properties,
                    HardwareEra.ADVANCED))
            .properties(properties -> properties.mapColor(MapColor.SNOW).strength(2.0F).noOcclusion())
            .named("Advanced HBW Interface").look(IBlockLook::column).item()
            .tab(shelf(Shelf.NETWORK, HardwareEra.ADVANCED)).register();
    public static final BlockEntry<HbwInterfaceBlock> EXA_HBW_INTERFACE =
            CONTENT.block("exa_hbw_interface", properties -> new HbwInterfaceBlock(properties, HardwareEra.EXA))
            .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(2.0F).noOcclusion())
            .named("Exa HBW Interface").look(IBlockLook::column).item().tab(shelf(Shelf.NETWORK, HardwareEra.EXA))
            .register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HbwInterfaceBlockEntity>> HBW_INTERFACE_BE =
            CONTENT.blockEntity("hbw_interface", HbwInterfaceBlockEntity::new, HBW_INTERFACE, ADVANCED_HBW_INTERFACE,
                    EXA_HBW_INTERFACE);

    /*
     * Pattern Encoders burn .craft files onto removable media, one per era: the Exa and the Advanced ones write Blu-ray
     * discs and USB sticks, the Standard one DVDs, CDs and USB sticks, the Transition one, a LightScribe burner, DVDs
     * and CDs, the Legacy one CDs, the Vintage one floppies. The body is drawn by the block entity.
     */

    public static final BlockEntry<PatternEncoderBlock> ADVANCED_PATTERN_ENCODER =
            encoder("advanced_pattern_encoder", MapColor.COLOR_GRAY, HardwareEra.ADVANCED)
                    .named("Advanced Pattern Encoder").register();
    public static final BlockEntry<PatternEncoderBlock> TRANSITION_PATTERN_ENCODER =
            encoder("transition_pattern_encoder", MapColor.COLOR_LIGHT_GRAY, HardwareEra.TRANSITION)
                    .named("Transition Pattern Encoder").register();

    public static final BlockEntry<PatternEncoderBlock> PATTERN_ENCODER =
            encoder("pattern_encoder", MapColor.COLOR_GRAY, HardwareEra.STANDARD).named("Pattern Encoder").register();
    public static final BlockEntry<PatternEncoderBlock> LEGACY_PATTERN_ENCODER =
            encoder("legacy_pattern_encoder", MapColor.COLOR_LIGHT_GRAY, HardwareEra.LEGACY)
                    .named("Legacy Pattern Encoder").register();
    public static final BlockEntry<PatternEncoderBlock> VINTAGE_PATTERN_ENCODER =
            encoder("vintage_pattern_encoder", MapColor.TERRACOTTA_WHITE, HardwareEra.VINTAGE)
                    .named("Vintage Pattern Encoder").register();
    public static final BlockEntry<PatternEncoderBlock> EXA_PATTERN_ENCODER =
            encoder("exa_pattern_encoder", MapColor.COLOR_GRAY, HardwareEra.EXA).named("Exa Pattern Encoder")
                    .register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PatternEncoderBlockEntity>>
            PATTERN_ENCODER_BE = CONTENT.blockEntity("pattern_encoder", PatternEncoderBlockEntity::new,
                    PATTERN_ENCODER, LEGACY_PATTERN_ENCODER, VINTAGE_PATTERN_ENCODER, TRANSITION_PATTERN_ENCODER,
                    ADVANCED_PATTERN_ENCODER, EXA_PATTERN_ENCODER);

    /*
     * The printers, one per era, each the printer of its day on a period base, drawn by the block entity: a dot
     * matrix, two inkjets, a laser and two ink tank printers. They print whatever their computer's programs send.
     */

    public static final BlockEntry<PrinterBlock> VINTAGE_PRINTER =
            printer("vintage_printer", MapColor.TERRACOTTA_WHITE, HardwareEra.VINTAGE).named("Epsilon FX-80")
                    .register();
    public static final BlockEntry<PrinterBlock> LEGACY_PRINTER =
            printer("legacy_printer", MapColor.COLOR_LIGHT_GRAY, HardwareEra.LEGACY).named("Pakard DeskJot 940")
                    .register();
    public static final BlockEntry<PrinterBlock> TRANSITION_PRINTER =
            printer("transition_printer", MapColor.COLOR_LIGHT_GRAY, HardwareEra.TRANSITION)
                    .named("Pakard FotoSmart C4280").register();
    public static final BlockEntry<PrinterBlock> PRINTER =
            printer("printer", MapColor.COLOR_BLACK, HardwareEra.STANDARD).named("Pakard LaserJot 1102").register();
    public static final BlockEntry<PrinterBlock> ADVANCED_PRINTER =
            printer("advanced_printer", MapColor.SNOW, HardwareEra.ADVANCED).named("Epsilon EcoTonk ET-2720")
                    .register();
    public static final BlockEntry<PrinterBlock> EXA_PRINTER =
            printer("exa_printer", MapColor.COLOR_GRAY, HardwareEra.EXA).named("Epsilon EcoTonk ET-5880").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PrinterBlockEntity>> PRINTER_BE =
            CONTENT.blockEntity("printer", PrinterBlockEntity::new, VINTAGE_PRINTER, LEGACY_PRINTER,
                    TRANSITION_PRINTER, PRINTER, ADVANCED_PRINTER, EXA_PRINTER);
    /* The 3D printers, named for their models as every printer of the mod is: they print items paid in TRC. */
    public static final BlockEntry<Printer3DBlock> PROSA_I3_MK3 = printer3d(Printer3DModel.PROSA_I3_MK3)
            .named("Prosa i3 MK3").register();
    public static final BlockEntry<Printer3DBlock> RATTAN_LAB_X1 = printer3d(Printer3DModel.RATTAN_LAB_X1)
            .named("Rattan Lab X1").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Printer3DBlockEntity>> PRINTER_3D_BE =
            CONTENT.blockEntity("printer_3d", Printer3DBlockEntity::new, PROSA_I3_MK3, RATTAN_LAB_X1);
    /** The sheet a printer turns out, carrying what it printed. */
    public static final ItemEntry<PrintedPaperItem> PRINTED_PAPER =
            CONTENT.item("printed_paper", PrintedPaperItem::new).named("Printed Paper")
                    .tab(shelf(Shelf.PERIPHERALS, null)).register();

    /*
     * The Sun Ray desktop unit, a thin terminal cabled to the data network that shows a card's session on the
     * network's Sun Ray server, and its smart card, which carries the session from unit to unit.
     */
    public static final BlockEntry<SunRayBlock> SUN_RAY = CONTENT.block("sun_ray", SunRayBlock::new)
            .properties(properties -> properties.mapColor(MapColor.COLOR_LIGHT_GRAY).strength(1.0F)
                    .sound(SoundType.METAL).noOcclusion())
            .look(IBlockLook.facingByState(state -> new IBlockModel.Handmade(
                    "sun_ray/sun_ray" + (state.getValue(SunRayBlock.CARD) ? "_card" : ""))))
            .named("Sun Ray 1")
            .item().itemLook(IItemLook.parent("block/sun_ray/sun_ray")).tab(shelf(Shelf.PERIPHERALS,
                    HardwareEra.LEGACY)).register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SunRayBlockEntity>> SUN_RAY_BE =
            CONTENT.blockEntity("sun_ray", SunRayBlockEntity::new, SUN_RAY);
    public static final ItemEntry<SmartCardItem> SMART_CARD =
            CONTENT.item("smart_card", SmartCardItem::new).named("Payflex Smart Card")
                    .tab(shelf(Shelf.PERIPHERALS, HardwareEra.LEGACY)).register();
    /* The cold wallet: its model is written by hand, as its renderer draws its screen in the hand. */
    public static final ItemEntry<ColdkeyItem> VAULTIS_COLDKEY =
            CONTENT.item("vaultis_coldkey", ColdkeyItem::new).named("Vaultis Coldkey").look(IItemLook.HANDMADE)
                    .tab(shelf(Shelf.PERIPHERALS, HardwareEra.TRANSITION)).register();

    /*
     * The Crypto Shop Terminal: a payment kiosk two blocks tall on its owner's network, which sells the network's
     * items for TRC into its tray and buys at the shop's prices. Its kiosk is drawn by its lower block's entity; the
     * loot table, written by hand, drops it from the lower block alone.
     */
    public static final BlockEntry<CryptoShopTerminalBlock> CRYPTO_SHOP_TERMINAL =
            CONTENT.block("crypto_shop_terminal", CryptoShopTerminalBlock::new)
                    .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(2.0F)
                            .sound(SoundType.METAL).noOcclusion())
                    .look(IBlockLook.fixed(new IBlockModel.ParticleOnly("crypto_shop_terminal_body",
                            "block/crypto_shop_terminal_particle")))
                    .geo(ComputingLooks.CRYPTO_SHOP_TERMINAL)
                    .item((block, properties) -> new CabinetBlockItem(block, properties,
                            ComputingLooks.CRYPTO_SHOP_TERMINAL, "crypto_shop_terminal", KIOSK_FIT, List.of()))
                    .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.HANDMADE)
                    .tab(shelf(Shelf.PERIPHERALS, HardwareEra.STANDARD)).named("Crypto Shop Terminal").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CryptoShopTerminalBlockEntity>>
            CRYPTO_SHOP_TERMINAL_BE = CONTENT.blockEntity("crypto_shop_terminal",
                    CryptoShopTerminalBlockEntity::new, CRYPTO_SHOP_TERMINAL);

    /*
     * Media drives: one block per drive type, each linked to a computer over the Peripheral Cable. A drive is drawn
     * by its block entity as the drive of its day, the medium in it the player's own; the Dock Station is a low hub
     * on the desk, drawn by hand, with the stick standing in it.
     */

    public static final BlockEntry<MediaReaderBlock> FLOPPY_DRIVE =
            drive("floppy_drive", MediaDriveType.FLOPPY_DRIVE, MapColor.TERRACOTTA_WHITE).named("Floppy Drive")
                    .register();
    public static final BlockEntry<MediaReaderBlock> CD_DRIVE =
            drive("cd_drive", MediaDriveType.CD_DRIVE, MapColor.COLOR_LIGHT_GRAY).named("CD Drive").register();
    public static final BlockEntry<MediaReaderBlock> DVD_DRIVE =
            drive("dvd_drive", MediaDriveType.DVD_DRIVE, MapColor.COLOR_BLACK).named("DVD Drive").register();
    public static final BlockEntry<MediaReaderBlock> BLU_RAY_DRIVE =
            drive("blu_ray_drive", MediaDriveType.BLU_RAY_DRIVE, MapColor.SNOW).named("Blu-ray Drive").register();
    /*
     * The Dock Station, a full block drawn by its block entity: three trays for disks of any era, each showing the
     * player's own disk, and the USB port for the flash drive. Its item shows it as it comes, empty and dark.
     */
    public static final BlockEntry<DockStationBlock> DOCK_STATION =
            CONTENT.block("dock_station", DockStationBlock::new)
                    .properties(properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(1.5F)
                            .sound(SoundType.METAL).noOcclusion())
                    .named("Dock Station")
                    .look(IBlockLook.fixed(new IBlockModel.ParticleOnly("dock_station_body",
                            "block/dock_station_particle")))
                    .geo(ComputingLooks.DOCK_STATION)
                    .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.DOCK_STATION,
                            "dock_station", DEVICE_FIT, ComputingLooks.DOCK_AT_REST))
                    .itemLook(IItemLook.DRAWN_BY_ENTITY)
                    .tab(shelf(Shelf.PERIPHERALS, MediaDriveType.DOCK_STATION.era())).register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MediaReaderBlockEntity>> MEDIA_READER_BE =
            CONTENT.blockEntity("media_reader", MediaReaderBlockEntity::new,
                    FLOPPY_DRIVE, CD_DRIVE, DVD_DRIVE, BLU_RAY_DRIVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DockStationBlockEntity>>
            DOCK_STATION_BE = CONTENT.blockEntity("dock_station", DockStationBlockEntity::new, DOCK_STATION);

    /*
     * The Redstone Interfaces, one each era: a sensor on the peripheral cable that reads a redstone signal for its
     * computer, or emits one, through its lens alone.
     */

    public static final BlockEntry<RedstoneInterfaceBlock> VINTAGE_REDSTONE_INTERFACE =
            redstoneInterface("vintage_redstone_interface", HardwareEra.VINTAGE)
                    .named("Vintage Redstone Interface").register();
    public static final BlockEntry<RedstoneInterfaceBlock> LEGACY_REDSTONE_INTERFACE =
            redstoneInterface("legacy_redstone_interface", HardwareEra.LEGACY)
                    .named("Legacy Redstone Interface").register();
    public static final BlockEntry<RedstoneInterfaceBlock> TRANSITION_REDSTONE_INTERFACE =
            redstoneInterface("transition_redstone_interface", HardwareEra.TRANSITION)
                    .named("Transition Redstone Interface").register();
    public static final BlockEntry<RedstoneInterfaceBlock> STANDARD_REDSTONE_INTERFACE =
            redstoneInterface("standard_redstone_interface", HardwareEra.STANDARD)
                    .named("Standard Redstone Interface").register();
    public static final BlockEntry<RedstoneInterfaceBlock> ADVANCED_REDSTONE_INTERFACE =
            redstoneInterface("advanced_redstone_interface", HardwareEra.ADVANCED)
                    .named("Advanced Redstone Interface").register();
    public static final BlockEntry<RedstoneInterfaceBlock> EXA_REDSTONE_INTERFACE =
            redstoneInterface("exa_redstone_interface", HardwareEra.EXA).named("Exa Redstone Interface").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RedstoneInterfaceBlockEntity>>
            REDSTONE_INTERFACE_BE = CONTENT.blockEntity("redstone_interface", RedstoneInterfaceBlockEntity::new,
                    VINTAGE_REDSTONE_INTERFACE, LEGACY_REDSTONE_INTERFACE, TRANSITION_REDSTONE_INTERFACE,
                    STANDARD_REDSTONE_INTERFACE, ADVANCED_REDSTONE_INTERFACE, EXA_REDSTONE_INTERFACE);

    /*
     * The MF PowerGuards, the UPS of each era: a whole block that takes the energy cable on its back or sides and
     * carries the computers standing against it when the power goes. The Vintage and the Legacy sell the same 300.
     */
    public static final BlockEntry<UpsBlock> VINTAGE_UPS =
            ups("vintage_ups", HardwareEra.VINTAGE).named("MF PowerGuard 300").register();
    public static final BlockEntry<UpsBlock> LEGACY_UPS =
            ups("legacy_ups", HardwareEra.LEGACY).named("MF PowerGuard 300").register();
    public static final BlockEntry<UpsBlock> TRANSITION_UPS =
            ups("transition_ups", HardwareEra.TRANSITION).named("MF PowerGuard 500").register();
    public static final BlockEntry<UpsBlock> STANDARD_UPS =
            ups("standard_ups", HardwareEra.STANDARD).named("MF PowerGuard 800").register();
    public static final BlockEntry<UpsBlock> ADVANCED_UPS =
            ups("advanced_ups", HardwareEra.ADVANCED).named("MF PowerGuard 1500").register();
    public static final BlockEntry<UpsBlock> EXA_UPS =
            ups("exa_ups", HardwareEra.EXA).named("MF PowerGuard 1500 Li").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<UpsBlockEntity>> UPS_BE =
            CONTENT.blockEntity("ups", UpsBlockEntity::new, VINTAGE_UPS, LEGACY_UPS, TRANSITION_UPS, STANDARD_UPS,
                    ADVANCED_UPS, EXA_UPS);

    /*
     * The Wireless Access Points, one each era from the Legacy on, when Wi-Fi came (computers/docs/design/wireless.md):
     * the Legacy's and the Transition's stand on a desk, those from the Standard on are fixed to a ceiling or a wall on
     * their mounting plate.
     */
    public static final BlockEntry<AccessPointBlock> LEGACY_ACCESS_POINT =
            accessPoint("legacy_access_point", HardwareEra.LEGACY, false)
                    .named("Legacy Wireless Access Point").register();
    public static final BlockEntry<AccessPointBlock> TRANSITION_ACCESS_POINT =
            accessPoint("transition_access_point", HardwareEra.TRANSITION, false)
                    .named("Transition Wireless Access Point").register();
    public static final BlockEntry<AccessPointBlock> STANDARD_ACCESS_POINT =
            accessPoint("standard_access_point", HardwareEra.STANDARD, true)
                    .named("Standard Wireless Access Point").register();
    public static final BlockEntry<AccessPointBlock> ADVANCED_ACCESS_POINT =
            accessPoint("advanced_access_point", HardwareEra.ADVANCED, true)
                    .named("Advanced Wireless Access Point").register();
    public static final BlockEntry<AccessPointBlock> EXA_ACCESS_POINT =
            accessPoint("exa_access_point", HardwareEra.EXA, true).named("Exa Wireless Access Point").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AccessPointBlockEntity>> ACCESS_POINT_BE =
            CONTENT.blockEntity("access_point", AccessPointBlockEntity::new, LEGACY_ACCESS_POINT,
                    TRANSITION_ACCESS_POINT, STANDARD_ACCESS_POINT, ADVANCED_ACCESS_POINT, EXA_ACCESS_POINT);

    /*
     * The speakers, which carry a computer's sound out beside its monitor, a model each era from the Legacy on; and the
     * subwoofer of the Transition set, which takes no cable: set against a satellite, it plays the bass they leave out.
     */
    public static final BlockEntry<SpeakerBlock> LEGACY_SPEAKER =
            speaker("legacy_speaker", HardwareEra.LEGACY, MapColor.COLOR_LIGHT_GRAY)
                    .named("Artisan ToneWorks").register();
    public static final BlockEntry<SpeakerBlock> TRANSITION_SPEAKER =
            speaker("transition_speaker", HardwareEra.TRANSITION, MapColor.COLOR_BLACK)
                    .named("Artisan Inspira 2.1").register();
    public static final BlockEntry<SubwooferBlock> TRANSITION_SUBWOOFER =
            subwoofer("transition_subwoofer", HardwareEra.TRANSITION, "subwoofer_transition")
                    .named("Artisan Inspira 2.1 Subwoofer").register();
    public static final BlockEntry<SpeakerBlock> SPEAKER =
            speaker("speaker", HardwareEra.STANDARD, MapColor.COLOR_BLACK)
                    .named("Artisan WattWorks T20").register();
    public static final BlockEntry<SpeakerBlock> ADVANCED_SPEAKER =
            speaker("advanced_speaker", HardwareEra.ADVANCED, MapColor.COLOR_BLACK)
                    .named("Artisan Cobble").register();
    public static final BlockEntry<SpeakerBlock> EXA_SPEAKER =
            speaker("exa_speaker", HardwareEra.EXA, MapColor.COLOR_GRAY).named("Artisan Cobble X").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpeakerBlockEntity>> SPEAKER_BE =
            CONTENT.blockEntity("speaker", SpeakerBlockEntity::new, LEGACY_SPEAKER, TRANSITION_SPEAKER, SPEAKER,
                    ADVANCED_SPEAKER, EXA_SPEAKER);

    /*
     * The Network Gateway: a peripheral of one of our computers that is, on its other face, a ComputerCraft
     * peripheral, so the two families of computers reach each other through it. Its front lights for a linked
     * Gateway and for one blinking to be found.
     */
    public static final BlockEntry<NetworkGatewayBlock> NETWORK_GATEWAY =
            CONTENT.block("network_gateway", NetworkGatewayBlock::new)
                    .properties(properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(1.5F)
                            .sound(SoundType.METAL))
                    .named("Network Gateway")
                    .look(IBlockLook.facing(gateway("network_gateway", "block/network_gateway_front"))
                            .whileOn(NetworkGatewayBlock.LIT,
                                    gateway("network_gateway_lit", "block/network_gateway_front_lit")))
                    .item().tab(shelf(Shelf.NETWORK, null)).register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NetworkGatewayBlockEntity>>
            NETWORK_GATEWAY_BE =
            CONTENT.blockEntity("network_gateway", NetworkGatewayBlockEntity::new, NETWORK_GATEWAY);

    // Typed physical media: the format is the item's identity, the content lives in components.

    public static final ItemEntry<FormattedMediaItem> FLOPPY_DISK =
            medium("floppy_disk", MediaFormat.FLOPPY, true).named("Floppy Disk").register();
    public static final ItemEntry<FormattedMediaItem> CD_ROM =
            medium("cd_rom", MediaFormat.CD, false).named("CD-ROM").register();
    public static final ItemEntry<FormattedMediaItem> CD_RW =
            medium("cd_rw", MediaFormat.CD, true).named("CD-RW").register();
    public static final ItemEntry<FormattedMediaItem> DVD_ROM =
            medium("dvd_rom", MediaFormat.DVD, false).named("DVD-ROM").register();
    public static final ItemEntry<FormattedMediaItem> DVD_RW =
            medium("dvd_rw", MediaFormat.DVD, true).named("DVD-RW").register();
    public static final ItemEntry<FormattedMediaItem> BD_ROM =
            medium("bd_rom", MediaFormat.BLU_RAY, false).named("BD-ROM").register();
    public static final ItemEntry<FormattedMediaItem> BD_RE =
            medium("bd_re", MediaFormat.BLU_RAY, true).named("BD-RE").register();
    /*
     * The USB sticks, one item per model: the Vaultis Pocket 8G, 16G and 32G of the Standard and the 64G of the
     * Advanced. The 32G keeps the id of the one stick there used to be.
     */
    public static final ItemEntry<FormattedMediaItem> USB_FLASH_DRIVE_8G =
            stick("usb_flash_drive_8g", UsbStick.POCKET_8G).named("Vaultis Pocket 8G").register();
    public static final ItemEntry<FormattedMediaItem> USB_FLASH_DRIVE_16G =
            stick("usb_flash_drive_16g", UsbStick.POCKET_16G).named("Vaultis Pocket 16G").register();
    public static final ItemEntry<FormattedMediaItem> USB_FLASH_DRIVE =
            stick("usb_flash_drive", UsbStick.POCKET_32G).named("Vaultis Pocket 32G").register();
    public static final ItemEntry<FormattedMediaItem> USB_FLASH_DRIVE_64G =
            stick("usb_flash_drive_64g", UsbStick.POCKET_64G).named("Vaultis Pocket 64G").register();

    /*
     * The Server Racks, one per era, and the Supercomputer Racks of the Standard and the Advanced, which seat only
     * Supercomputer Nodes and whose rear port takes only the high-compute fabric. A cabinet takes servers of its own
     * era or earlier; it is drawn as one model by its origin, which hands its item over itself when broken.
     */

    public static final BlockEntry<ServerRackBlock> VINTAGE_SERVER_RACK =
            serverRack("vintage_server_rack", HardwareEra.VINTAGE).named("Vintage Server Rack").register();
    public static final BlockEntry<ServerRackBlock> LEGACY_SERVER_RACK =
            serverRack("legacy_server_rack", HardwareEra.LEGACY).named("Legacy Server Rack").register();
    public static final BlockEntry<ServerRackBlock> TRANSITION_SERVER_RACK =
            serverRack("transition_server_rack", HardwareEra.TRANSITION).named("Transition Server Rack").register();
    public static final BlockEntry<ServerRackBlock> SERVER_RACK =
            serverRack("server_rack", HardwareEra.STANDARD).named("Server Rack").register();
    public static final BlockEntry<ServerRackBlock> ADVANCED_SERVER_RACK =
            serverRack("advanced_server_rack", HardwareEra.ADVANCED).named("Advanced Server Rack").register();
    public static final BlockEntry<SupercomputerRackBlock> SUPERCOMPUTER_RACK =
            supercomputerRack("supercomputer_rack", HardwareEra.STANDARD).named("Supercomputer Rack").register();
    public static final BlockEntry<SupercomputerRackBlock> ADVANCED_SUPERCOMPUTER_RACK =
            supercomputerRack("advanced_supercomputer_rack", HardwareEra.ADVANCED)
                    .named("Advanced Supercomputer Rack").register();
    // The Exa's titanium cabinets, graphite units, cyan light on the posts and the cornice.
    public static final BlockEntry<ServerRackBlock> EXA_SERVER_RACK =
            serverRack("exa_server_rack", HardwareEra.EXA).named("Exa Server Rack").register();
    public static final BlockEntry<SupercomputerRackBlock> EXA_SUPERCOMPUTER_RACK =
            supercomputerRack("exa_supercomputer_rack", HardwareEra.EXA).named("Exa Supercomputer Rack").register();
    // The AI Racks (computers/docs/design/ai.md): the cabinet with its posts lit, honeycomb sides, water at its roof.
    public static final BlockEntry<AiRackBlock> AI_RACK =
            aiRack("ai_rack", HardwareEra.STANDARD).named("AI Rack").register();
    public static final BlockEntry<AiRackBlock> ADVANCED_AI_RACK =
            aiRack("advanced_ai_rack", HardwareEra.ADVANCED).named("Advanced AI Rack").register();
    public static final BlockEntry<AiRackBlock> EXA_AI_RACK =
            aiRack("exa_ai_rack", HardwareEra.EXA).named("Exa AI Rack").register();
    public static final BlockEntry<ServerRackPartBlock> SERVER_RACK_PART =
            CONTENT.block("server_rack_part", ServerRackPartBlock::new).properties(ComputingModule::rackProperties)
                    .named("Server Rack").look(RACK_BODY).register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ServerRackBlockEntity>> SERVER_RACK_BE =
            CONTENT.blockEntity("server_rack", ServerRackBlockEntity::new,
                    SERVER_RACK, SUPERCOMPUTER_RACK, LEGACY_SERVER_RACK, VINTAGE_SERVER_RACK, TRANSITION_SERVER_RACK,
                    ADVANCED_SERVER_RACK, ADVANCED_SUPERCOMPUTER_RACK, EXA_SERVER_RACK, EXA_SUPERCOMPUTER_RACK,
                    AI_RACK, ADVANCED_AI_RACK, EXA_AI_RACK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ServerRackPartBlockEntity>>
            SERVER_RACK_PART_BE = CONTENT.blockEntity("server_rack_part", ServerRackPartBlockEntity::new,
                    SERVER_RACK_PART);
    /*
     * The immersion tank (computers/docs/design/servers-and-racks.md): the Exa's rack lying on the floor, its servers
     * standing in a dielectric fluid; its parts are the racks' own.
     */
    public static final BlockEntry<ImmersionTankBlock> IMMERSION_TANK =
            CONTENT.block("immersion_tank", ImmersionTankBlock::new).properties(ComputingModule::rackProperties)
                    .look(RACK_BODY).geo(ComputingLooks.IMMERSION_TANK)
                    .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.IMMERSION_TANK,
                            "immersion_tank", TANK_FIT, TANK_FITTED))
                    .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE)
                    .tab(shelf(Shelf.SERVER_RACK, HardwareEra.EXA)).named("Immersion Tank").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ImmersionTankBlockEntity>>
            IMMERSION_TANK_BE = CONTENT.blockEntity("immersion_tank", ImmersionTankBlockEntity::new, IMMERSION_TANK);

    /*
     * The Floor Servers (computers/docs/design/computers.md): a real Server standing on the floor with no rack, one per
     * era and Pakard's two Integrums, each a big block placed whole, two blocks wide, one tall and two deep, drawn as
     * one model by its origin, which hands its item over itself, its server and its drives inside, when broken. The
     * server each holds is an item of its own chassis, made only in it and seated by no rack.
     */
    public static final ItemEntry<ServerItem> SUN_ENTERPRISE_450_MACHINE =
            floorServerMachine(FloorServers.SUN_ENTERPRISE_450, "vintage_storage_server")
                    .named("Server (Sun Enterprise 450)").register();
    public static final ItemEntry<ServerItem> LEGACY_FLOOR_SERVER_MACHINE =
            floorServerMachine(FloorServers.LEGACY, "legacy_storage_server")
                    .named("Server (Legacy Floor Server)").register();
    public static final ItemEntry<ServerItem> TRANSITION_FLOOR_SERVER_MACHINE =
            floorServerMachine(FloorServers.TRANSITION, "transition_storage_server")
                    .named("Server (Transition Floor Server)").register();
    public static final ItemEntry<ServerItem> FLOOR_SERVER_MACHINE =
            floorServerMachine(FloorServers.STANDARD, "storage_server").named("Server (Floor Server)").register();
    public static final ItemEntry<ServerItem> ADVANCED_FLOOR_SERVER_MACHINE =
            floorServerMachine(FloorServers.ADVANCED, "advanced_storage_server")
                    .named("Server (Advanced Floor Server)").register();
    public static final ItemEntry<ServerItem> EXA_FLOOR_SERVER_MACHINE =
            floorServerMachine(FloorServers.EXA, "advanced_storage_server")
                    .named("Server (Exa Floor Server)").register();
    public static final ItemEntry<ServerItem> PAKARD_INTEGRUM_RX4640_MACHINE =
            floorServerMachine(FloorServers.PAKARD_INTEGRUM_RX4640, "legacy_storage_server")
                    .named("Server (Pakard Integrum rx4640)").register();
    public static final ItemEntry<ServerItem> PAKARD_INTEGRUM_RX3600_MACHINE =
            floorServerMachine(FloorServers.PAKARD_INTEGRUM_RX3600, "transition_storage_server")
                    .named("Server (Pakard Integrum rx3600)").register();
    public static final BlockEntry<FloorServerBlock> SUN_ENTERPRISE_450 =
            floorServer(FloorServers.SUN_ENTERPRISE_450, SUN_ENTERPRISE_450_MACHINE).named("Sun Enterprise 450")
                    .register();
    public static final BlockEntry<FloorServerBlock> LEGACY_FLOOR_SERVER =
            floorServer(FloorServers.LEGACY, LEGACY_FLOOR_SERVER_MACHINE).named("Legacy Floor Server").register();
    public static final BlockEntry<FloorServerBlock> TRANSITION_FLOOR_SERVER =
            floorServer(FloorServers.TRANSITION, TRANSITION_FLOOR_SERVER_MACHINE).named("Transition Floor Server")
                    .register();
    public static final BlockEntry<FloorServerBlock> FLOOR_SERVER =
            floorServer(FloorServers.STANDARD, FLOOR_SERVER_MACHINE).named("Floor Server").register();
    public static final BlockEntry<FloorServerBlock> ADVANCED_FLOOR_SERVER =
            floorServer(FloorServers.ADVANCED, ADVANCED_FLOOR_SERVER_MACHINE).named("Advanced Floor Server")
                    .register();
    public static final BlockEntry<FloorServerBlock> EXA_FLOOR_SERVER =
            floorServer(FloorServers.EXA, EXA_FLOOR_SERVER_MACHINE).named("Exa Floor Server").register();
    public static final BlockEntry<FloorServerBlock> PAKARD_INTEGRUM_RX4640 =
            floorServer(FloorServers.PAKARD_INTEGRUM_RX4640, PAKARD_INTEGRUM_RX4640_MACHINE)
                    .named("Pakard Integrum rx4640").register();
    public static final BlockEntry<FloorServerBlock> PAKARD_INTEGRUM_RX3600 =
            floorServer(FloorServers.PAKARD_INTEGRUM_RX3600, PAKARD_INTEGRUM_RX3600_MACHINE)
                    .named("Pakard Integrum rx3600").register();
    public static final BlockEntry<FloorServerPartBlock> FLOOR_SERVER_PART =
            CONTENT.block("floor_server_part", FloorServerPartBlock::new).properties(ComputingModule::rackProperties)
                    .named("Floor Server").look(FLOOR_SERVER_BODY).register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FloorServerBlockEntity>> FLOOR_SERVER_BE =
            CONTENT.blockEntity("floor_server", FloorServerBlockEntity::new, SUN_ENTERPRISE_450, LEGACY_FLOOR_SERVER,
                    TRANSITION_FLOOR_SERVER, FLOOR_SERVER, ADVANCED_FLOOR_SERVER, EXA_FLOOR_SERVER,
                    PAKARD_INTEGRUM_RX4640, PAKARD_INTEGRUM_RX3600);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FloorServerPartBlockEntity>>
            FLOOR_SERVER_PART_BE = CONTENT.blockEntity("floor_server_part", FloorServerPartBlockEntity::new,
                    FLOOR_SERVER_PART);

    // Interaction buses: parts mounted on a cable's face that move items between the network and an inventory.

    public static final ItemEntry<CablePartItem> VINTAGE_IMPORT_BUS_ITEM = bus("vintage_import_bus",
            HardwareEra.VINTAGE, ComputingParts.VINTAGE_IMPORT).named("Vintage Import Bus").register();
    public static final ItemEntry<CablePartItem> LEGACY_IMPORT_BUS_ITEM = bus("legacy_import_bus",
            HardwareEra.LEGACY, ComputingParts.LEGACY_IMPORT).named("Legacy Import Bus").register();
    public static final ItemEntry<CablePartItem> TRANSITION_IMPORT_BUS_ITEM = bus("transition_import_bus",
            HardwareEra.TRANSITION, ComputingParts.TRANSITION_IMPORT).named("Transition Import Bus").register();
    public static final ItemEntry<CablePartItem> IMPORT_BUS_ITEM =
            bus("import_bus", HardwareEra.STANDARD, ComputingParts.IMPORT).named("Import Bus").register();
    public static final ItemEntry<CablePartItem> ADVANCED_IMPORT_BUS_ITEM = bus("advanced_import_bus",
            HardwareEra.ADVANCED, ComputingParts.ADVANCED_IMPORT).named("Advanced Import Bus").register();
    public static final ItemEntry<CablePartItem> VINTAGE_EXPORT_BUS_ITEM = bus("vintage_export_bus",
            HardwareEra.VINTAGE, ComputingParts.VINTAGE_EXPORT).named("Vintage Export Bus").register();
    public static final ItemEntry<CablePartItem> LEGACY_EXPORT_BUS_ITEM = bus("legacy_export_bus",
            HardwareEra.LEGACY, ComputingParts.LEGACY_EXPORT).named("Legacy Export Bus").register();
    public static final ItemEntry<CablePartItem> TRANSITION_EXPORT_BUS_ITEM = bus("transition_export_bus",
            HardwareEra.TRANSITION, ComputingParts.TRANSITION_EXPORT).named("Transition Export Bus").register();
    public static final ItemEntry<CablePartItem> EXPORT_BUS_ITEM =
            bus("export_bus", HardwareEra.STANDARD, ComputingParts.EXPORT).named("Export Bus").register();
    public static final ItemEntry<CablePartItem> ADVANCED_EXPORT_BUS_ITEM = bus("advanced_export_bus",
            HardwareEra.ADVANCED, ComputingParts.ADVANCED_EXPORT).named("Advanced Export Bus").register();
    public static final ItemEntry<CablePartItem> VINTAGE_EXTERNAL_STORAGE_BUS_ITEM = bus(
            "vintage_external_storage_bus", HardwareEra.VINTAGE, ComputingParts.VINTAGE_EXTERNAL)
            .named("Vintage External Storage Bus").register();
    public static final ItemEntry<CablePartItem> LEGACY_EXTERNAL_STORAGE_BUS_ITEM = bus(
            "legacy_external_storage_bus", HardwareEra.LEGACY, ComputingParts.LEGACY_EXTERNAL)
            .named("Legacy External Storage Bus").register();
    public static final ItemEntry<CablePartItem> TRANSITION_EXTERNAL_STORAGE_BUS_ITEM = bus(
            "transition_external_storage_bus", HardwareEra.TRANSITION, ComputingParts.TRANSITION_EXTERNAL)
            .named("Transition External Storage Bus").register();
    public static final ItemEntry<CablePartItem> EXTERNAL_STORAGE_BUS_ITEM = bus("external_storage_bus",
            HardwareEra.STANDARD, ComputingParts.EXTERNAL).named("External Storage Bus").register();
    public static final ItemEntry<CablePartItem> ADVANCED_EXTERNAL_STORAGE_BUS_ITEM = bus(
            "advanced_external_storage_bus", HardwareEra.ADVANCED, ComputingParts.ADVANCED_EXTERNAL)
            .named("Advanced External Storage Bus").register();
    public static final ItemEntry<CablePartItem> EXA_IMPORT_BUS_ITEM = bus("exa_import_bus", HardwareEra.EXA,
            ComputingParts.EXA_IMPORT).named("Exa Import Bus").register();
    public static final ItemEntry<CablePartItem> EXA_EXPORT_BUS_ITEM = bus("exa_export_bus", HardwareEra.EXA,
            ComputingParts.EXA_EXPORT).named("Exa Export Bus").register();
    public static final ItemEntry<CablePartItem> EXA_EXTERNAL_STORAGE_BUS_ITEM = bus("exa_external_storage_bus",
            HardwareEra.EXA, ComputingParts.EXA_EXTERNAL).named("Exa External Storage Bus").register();
    /*
     * The autocrafting parts on the crafting cable: an interface of each era, and the router and the Receiving Bus,
     * which every era shares as it shares the cable.
     */
    public static final ItemEntry<CablePartItem> VINTAGE_CRAFTING_INTERFACE_ITEM = bus("vintage_crafting_interface",
            HardwareEra.VINTAGE, ComputingParts.VINTAGE_INTERFACE).named("Vintage Crafting Interface").register();
    public static final ItemEntry<CablePartItem> LEGACY_CRAFTING_INTERFACE_ITEM = bus("legacy_crafting_interface",
            HardwareEra.LEGACY, ComputingParts.LEGACY_INTERFACE).named("Legacy Crafting Interface").register();
    public static final ItemEntry<CablePartItem> TRANSITION_CRAFTING_INTERFACE_ITEM = bus(
            "transition_crafting_interface", HardwareEra.TRANSITION, ComputingParts.TRANSITION_INTERFACE)
            .named("Transition Crafting Interface").register();
    public static final ItemEntry<CablePartItem> CRAFTING_INTERFACE_ITEM = bus("crafting_interface",
            HardwareEra.STANDARD, ComputingParts.INTERFACE).named("Crafting Interface").register();
    public static final ItemEntry<CablePartItem> ADVANCED_CRAFTING_INTERFACE_ITEM = bus("advanced_crafting_interface",
            HardwareEra.ADVANCED, ComputingParts.ADVANCED_INTERFACE).named("Advanced Crafting Interface").register();
    public static final ItemEntry<CablePartItem> EXA_CRAFTING_INTERFACE_ITEM = bus("exa_crafting_interface",
            HardwareEra.EXA, ComputingParts.EXA_INTERFACE).named("Exa Crafting Interface").register();
    public static final ItemEntry<CablePartItem> CRAFTING_ROUTER_ITEM = bus("crafting_input_router", null,
            ComputingParts.ROUTER).named("Crafting Input Router").register();
    public static final ItemEntry<CablePartItem> RECEIVING_BUS_ITEM =
            bus("receiving_bus", null, ComputingParts.RECEIVING).named("Crafting Receiving Bus").register();

    /*
     * Servers, and the cases they are assembled in. A case of an era takes only boards of that era, and its server
     * seats in a cabinet of its era or later.
     */

    public static final ItemEntry<ServerCaseItem> VINTAGE_SERVER_CASE =
            serverCase("vintage_server_case", RackChassis.VINTAGE_SERVER).named("Vintage Server Case").register();
    public static final ItemEntry<ServerItem> VINTAGE_SERVER =
            server("vintage_server", RackChassis.VINTAGE_SERVER).named("Vintage Server").register();
    public static final ItemEntry<ServerCaseItem> LEGACY_SERVER_CASE =
            serverCase("legacy_server_case", RackChassis.LEGACY_SERVER).named("Legacy Server Case").register();
    public static final ItemEntry<ServerItem> LEGACY_SERVER =
            server("legacy_server", RackChassis.LEGACY_SERVER).named("Legacy Server").register();
    public static final ItemEntry<ServerCaseItem> TRANSITION_SERVER_CASE =
            serverCase("transition_server_case", RackChassis.TRANSITION_SERVER).named("Transition Server Case")
                    .register();
    public static final ItemEntry<ServerItem> TRANSITION_SERVER =
            server("transition_server", RackChassis.TRANSITION_SERVER).named("Transition Server").register();
    public static final ItemEntry<ServerCaseItem> SERVER_CASE =
            serverCase("server_case", RackChassis.SERVER).named("Server Case").register();
    public static final ItemEntry<ServerItem> SERVER =
            server("server", RackChassis.SERVER).named("Server").register();
    public static final ItemEntry<ServerCaseItem> ADVANCED_SERVER_CASE =
            serverCase("advanced_server_case", RackChassis.ADVANCED_SERVER).named("Advanced Server Case").register();
    public static final ItemEntry<ServerItem> ADVANCED_SERVER =
            server("advanced_server", RackChassis.ADVANCED_SERVER).named("Advanced Server").register();
    public static final ItemEntry<ServerCaseItem> EXA_SERVER_CASE =
            serverCase("exa_server_case", RackChassis.EXA_SERVER).named("Exa Server Case").register();
    public static final ItemEntry<ServerItem> EXA_SERVER =
            server("exa_server", RackChassis.EXA_SERVER).named("Exa Server").register();
    // Quince's qServe, a 1U server of each era from the Legacy, with its case.
    public static final ItemEntry<ServerCaseItem> QSERVE_LEGACY_CASE =
            serverCase("qserve_legacy_case", RackChassis.QSERVE_LEGACY).named("qServe Case (Legacy)").register();
    public static final ItemEntry<ServerItem> QSERVE_LEGACY =
            server("qserve_legacy", RackChassis.QSERVE_LEGACY).named("qServe (Legacy)").register();
    public static final ItemEntry<ServerCaseItem> QSERVE_TRANSITION_CASE = serverCase("qserve_transition_case",
            RackChassis.QSERVE_TRANSITION).named("qServe Case (Transition)").register();
    public static final ItemEntry<ServerItem> QSERVE_TRANSITION =
            server("qserve_transition", RackChassis.QSERVE_TRANSITION).named("qServe (Transition)").register();
    public static final ItemEntry<ServerCaseItem> QSERVE_STANDARD_CASE = serverCase("qserve_standard_case",
            RackChassis.QSERVE_STANDARD).named("qServe Case (Standard)").register();
    public static final ItemEntry<ServerItem> QSERVE_STANDARD =
            server("qserve_standard", RackChassis.QSERVE_STANDARD).named("qServe (Standard)").register();
    public static final ItemEntry<ServerCaseItem> QSERVE_ADVANCED_CASE = serverCase("qserve_advanced_case",
            RackChassis.QSERVE_ADVANCED).named("qServe Case (Advanced)").register();
    public static final ItemEntry<ServerItem> QSERVE_ADVANCED =
            server("qserve_advanced", RackChassis.QSERVE_ADVANCED).named("qServe (Advanced)").register();
    // Pakard's Neverstop server, two of which in one rack run as one, with its case.
    public static final ItemEntry<ServerCaseItem> PAKARD_NS16200_CASE = serverCase("pakard_ns16200_case",
            RackChassis.NS16200).named("Pakard NS16200 Case").register();
    public static final ItemEntry<ServerItem> PAKARD_NS16200 =
            server("pakard_ns16200", RackChassis.NS16200).named("Pakard NS16200").register();
    // Every era has a 2U storage server and a 2U compute server, with their cases.
    public static final ItemEntry<ServerCaseItem> VINTAGE_STORAGE_SERVER_CASE = serverCase(
            "vintage_storage_server_case", RackChassis.VINTAGE_STORAGE_SERVER).named("Vintage Storage Server Case")
            .register();
    public static final ItemEntry<ServerItem> VINTAGE_STORAGE_SERVER = server("vintage_storage_server",
            RackChassis.VINTAGE_STORAGE_SERVER).named("Vintage Storage Server").register();
    public static final ItemEntry<ServerCaseItem> LEGACY_STORAGE_SERVER_CASE = serverCase(
            "legacy_storage_server_case", RackChassis.LEGACY_STORAGE_SERVER).named("Legacy Storage Server Case")
            .register();
    public static final ItemEntry<ServerItem> LEGACY_STORAGE_SERVER = server("legacy_storage_server",
            RackChassis.LEGACY_STORAGE_SERVER).named("Legacy Storage Server").register();
    public static final ItemEntry<ServerCaseItem> TRANSITION_STORAGE_SERVER_CASE = serverCase(
            "transition_storage_server_case", RackChassis.TRANSITION_STORAGE_SERVER)
            .named("Transition Storage Server Case").register();
    public static final ItemEntry<ServerItem> TRANSITION_STORAGE_SERVER = server("transition_storage_server",
            RackChassis.TRANSITION_STORAGE_SERVER).named("Transition Storage Server").register();
    public static final ItemEntry<ServerCaseItem> STORAGE_SERVER_CASE =
            serverCase("storage_server_case", RackChassis.STORAGE_SERVER).named("Storage Server Case").register();
    public static final ItemEntry<ServerItem> STORAGE_SERVER =
            server("storage_server", RackChassis.STORAGE_SERVER).named("Storage Server").register();
    public static final ItemEntry<ServerCaseItem> ADVANCED_STORAGE_SERVER_CASE = serverCase(
            "advanced_storage_server_case", RackChassis.ADVANCED_STORAGE_SERVER).named("Advanced Storage Server Case")
            .register();
    public static final ItemEntry<ServerItem> ADVANCED_STORAGE_SERVER = server("advanced_storage_server",
            RackChassis.ADVANCED_STORAGE_SERVER).named("Advanced Storage Server").register();
    public static final ItemEntry<ServerCaseItem> EXA_STORAGE_SERVER_CASE = serverCase("exa_storage_server_case",
            RackChassis.EXA_STORAGE_SERVER).named("Exa Storage Server Case").register();
    public static final ItemEntry<ServerItem> EXA_STORAGE_SERVER = server("exa_storage_server",
            RackChassis.EXA_STORAGE_SERVER).named("Exa Storage Server").register();
    public static final ItemEntry<ServerCaseItem> VINTAGE_COMPUTE_SERVER_CASE = serverCase(
            "vintage_compute_server_case", RackChassis.VINTAGE_COMPUTE_SERVER).named("Vintage Compute Server Case")
            .register();
    public static final ItemEntry<ServerItem> VINTAGE_COMPUTE_SERVER = server("vintage_compute_server",
            RackChassis.VINTAGE_COMPUTE_SERVER).named("Vintage Compute Server").register();
    public static final ItemEntry<ServerCaseItem> LEGACY_COMPUTE_SERVER_CASE = serverCase(
            "legacy_compute_server_case", RackChassis.LEGACY_COMPUTE_SERVER).named("Legacy Compute Server Case")
            .register();
    public static final ItemEntry<ServerItem> LEGACY_COMPUTE_SERVER = server("legacy_compute_server",
            RackChassis.LEGACY_COMPUTE_SERVER).named("Legacy Compute Server").register();
    public static final ItemEntry<ServerCaseItem> TRANSITION_COMPUTE_SERVER_CASE = serverCase(
            "transition_compute_server_case", RackChassis.TRANSITION_COMPUTE_SERVER)
            .named("Transition Compute Server Case").register();
    public static final ItemEntry<ServerItem> TRANSITION_COMPUTE_SERVER = server("transition_compute_server",
            RackChassis.TRANSITION_COMPUTE_SERVER).named("Transition Compute Server").register();
    public static final ItemEntry<ServerCaseItem> COMPUTE_SERVER_CASE =
            serverCase("compute_server_case", RackChassis.COMPUTE_SERVER).named("Compute Server Case").register();
    public static final ItemEntry<ServerItem> COMPUTE_SERVER =
            server("compute_server", RackChassis.COMPUTE_SERVER).named("Compute Server").register();
    public static final ItemEntry<ServerCaseItem> ADVANCED_COMPUTE_SERVER_CASE = serverCase(
            "advanced_compute_server_case", RackChassis.ADVANCED_COMPUTE_SERVER).named("Advanced Compute Server Case")
            .register();
    public static final ItemEntry<ServerItem> ADVANCED_COMPUTE_SERVER = server("advanced_compute_server",
            RackChassis.ADVANCED_COMPUTE_SERVER).named("Advanced Compute Server").register();
    public static final ItemEntry<ServerCaseItem> EXA_COMPUTE_SERVER_CASE = serverCase("exa_compute_server_case",
            RackChassis.EXA_COMPUTE_SERVER).named("Exa Compute Server Case").register();
    public static final ItemEntry<ServerItem> EXA_COMPUTE_SERVER = server("exa_compute_server",
            RackChassis.EXA_COMPUTE_SERVER).named("Exa Compute Server").register();
    // The supercomputer's nodes are rack computers too, shown with the racks that seat them.
    public static final ItemEntry<ServerItem> SUPERCOMPUTER_NODE =
            server("supercomputer_node", RackChassis.SUPERCOMPUTER_NODE).named("Supercomputer Node").register();
    public static final ItemEntry<ServerItem> ADVANCED_SUPERCOMPUTER_NODE =
            server("advanced_supercomputer_node", RackChassis.ADVANCED_SUPERCOMPUTER_NODE)
                    .named("Advanced Supercomputer Node").register();
    public static final ItemEntry<ServerItem> EXA_SUPERCOMPUTER_NODE =
            server("exa_supercomputer_node", RackChassis.EXA_SUPERCOMPUTER_NODE).named("Exa Supercomputer Node")
                    .register();
    // The AI Servers (computers/docs/design/ai.md): seated only in an AI Rack, shown with the racks that seat them.
    public static final ItemEntry<ServerCaseItem> AI_SERVER_CASE =
            serverCase("ai_server_case", RackChassis.AI_SERVER).named("AI Server Case").register();
    public static final ItemEntry<ServerItem> AI_SERVER =
            server("ai_server", RackChassis.AI_SERVER).named("AI Server").register();
    public static final ItemEntry<ServerCaseItem> ADVANCED_AI_SERVER_CASE = serverCase("advanced_ai_server_case",
            RackChassis.ADVANCED_AI_SERVER).named("Advanced AI Server Case").register();
    public static final ItemEntry<ServerItem> ADVANCED_AI_SERVER =
            server("advanced_ai_server", RackChassis.ADVANCED_AI_SERVER).named("Advanced AI Server").register();
    public static final ItemEntry<ServerCaseItem> EXA_AI_SERVER_CASE = serverCase("exa_ai_server_case",
            RackChassis.EXA_AI_SERVER).named("Exa AI Server Case").register();
    public static final ItemEntry<ServerItem> EXA_AI_SERVER =
            server("exa_ai_server", RackChassis.EXA_AI_SERVER).named("Exa AI Server").register();

    // Rack equipment: rack units spend the cabinet's unit budget.

    // Each era has its own KVM Switch, Rack UPS and Cooling Unit, and a rack seats its era's and the earlier ones.
    public static final ItemEntry<RackUnitItem> VINTAGE_KVM_SWITCH = rackUnit("vintage_kvm_switch",
            RackUnitItem.Kind.KVM_SWITCH, HardwareEra.VINTAGE).named("Vintage KVM Switch").register();
    public static final ItemEntry<RackUnitItem> LEGACY_KVM_SWITCH = rackUnit("legacy_kvm_switch",
            RackUnitItem.Kind.KVM_SWITCH, HardwareEra.LEGACY).named("Legacy KVM Switch").register();
    public static final ItemEntry<RackUnitItem> TRANSITION_KVM_SWITCH = rackUnit("transition_kvm_switch",
            RackUnitItem.Kind.KVM_SWITCH, HardwareEra.TRANSITION).named("Transition KVM Switch").register();
    public static final ItemEntry<RackUnitItem> KVM_SWITCH = rackUnit("kvm_switch",
            RackUnitItem.Kind.KVM_SWITCH, HardwareEra.STANDARD).named("KVM Switch").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_KVM_SWITCH = rackUnit("advanced_kvm_switch",
            RackUnitItem.Kind.KVM_SWITCH, HardwareEra.ADVANCED).named("Advanced KVM Switch").register();
    public static final ItemEntry<RackUnitItem> EXA_KVM_SWITCH = rackUnit("exa_kvm_switch",
            RackUnitItem.Kind.KVM_SWITCH, HardwareEra.EXA).named("Exa KVM Switch").register();
    public static final ItemEntry<RackUnitItem> VINTAGE_RACK_UPS = rackUnit("vintage_rack_ups",
            RackUnitItem.Kind.RACK_UPS, HardwareEra.VINTAGE).named("Vintage Rack UPS").register();
    public static final ItemEntry<RackUnitItem> LEGACY_RACK_UPS = rackUnit("legacy_rack_ups",
            RackUnitItem.Kind.RACK_UPS, HardwareEra.LEGACY).named("Legacy Rack UPS").register();
    public static final ItemEntry<RackUnitItem> TRANSITION_RACK_UPS = rackUnit("transition_rack_ups",
            RackUnitItem.Kind.RACK_UPS, HardwareEra.TRANSITION).named("Transition Rack UPS").register();
    public static final ItemEntry<RackUnitItem> RACK_UPS = rackUnit("rack_ups",
            RackUnitItem.Kind.RACK_UPS, HardwareEra.STANDARD).named("Rack UPS").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_RACK_UPS = rackUnit("advanced_rack_ups",
            RackUnitItem.Kind.RACK_UPS, HardwareEra.ADVANCED).named("Advanced Rack UPS").register();
    public static final ItemEntry<RackUnitItem> EXA_RACK_UPS = rackUnit("exa_rack_ups",
            RackUnitItem.Kind.RACK_UPS, HardwareEra.EXA).named("Exa Rack UPS").register();
    public static final ItemEntry<RackUnitItem> VINTAGE_COOLING_UNIT = rackUnit("vintage_cooling_unit",
            RackUnitItem.Kind.COOLING_UNIT, HardwareEra.VINTAGE).named("Vintage Cooling Unit").register();
    public static final ItemEntry<RackUnitItem> LEGACY_COOLING_UNIT = rackUnit("legacy_cooling_unit",
            RackUnitItem.Kind.COOLING_UNIT, HardwareEra.LEGACY).named("Legacy Cooling Unit").register();
    public static final ItemEntry<RackUnitItem> TRANSITION_COOLING_UNIT = rackUnit("transition_cooling_unit",
            RackUnitItem.Kind.COOLING_UNIT, HardwareEra.TRANSITION).named("Transition Cooling Unit").register();
    public static final ItemEntry<RackUnitItem> COOLING_UNIT = rackUnit("cooling_unit",
            RackUnitItem.Kind.COOLING_UNIT, HardwareEra.STANDARD).named("Cooling Unit").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_COOLING_UNIT = rackUnit("advanced_cooling_unit",
            RackUnitItem.Kind.COOLING_UNIT, HardwareEra.ADVANCED).named("Advanced Cooling Unit").register();
    // The Exa's cooling unit is a coolant distribution unit of the rack's own.
    public static final ItemEntry<RackUnitItem> EXA_COOLING_UNIT = rackUnit("exa_cooling_unit",
            RackUnitItem.Kind.COOLING_UNIT, HardwareEra.EXA).named("Exa Cooling Unit").register();
    // The Rack UPS's battery expansions and the PDU, one of each for every era as the Rack UPS has.
    public static final ItemEntry<RackUnitItem> VINTAGE_UPS_BATTERY_EXPANSION = rackUnit(
            "vintage_ups_battery_expansion", RackUnitItem.Kind.UPS_BATTERY, HardwareEra.VINTAGE)
            .named("Vintage UPS Battery Expansion").register();
    public static final ItemEntry<RackUnitItem> LEGACY_UPS_BATTERY_EXPANSION = rackUnit(
            "legacy_ups_battery_expansion", RackUnitItem.Kind.UPS_BATTERY, HardwareEra.LEGACY)
            .named("Legacy UPS Battery Expansion").register();
    public static final ItemEntry<RackUnitItem> TRANSITION_UPS_BATTERY_EXPANSION = rackUnit(
            "transition_ups_battery_expansion", RackUnitItem.Kind.UPS_BATTERY, HardwareEra.TRANSITION)
            .named("Transition UPS Battery Expansion").register();
    public static final ItemEntry<RackUnitItem> UPS_BATTERY_EXPANSION = rackUnit("ups_battery_expansion",
            RackUnitItem.Kind.UPS_BATTERY, HardwareEra.STANDARD).named("UPS Battery Expansion").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_UPS_BATTERY_EXPANSION = rackUnit(
            "advanced_ups_battery_expansion", RackUnitItem.Kind.UPS_BATTERY, HardwareEra.ADVANCED)
            .named("Advanced UPS Battery Expansion").register();
    public static final ItemEntry<RackUnitItem> EXA_UPS_BATTERY_EXPANSION = rackUnit("exa_ups_battery_expansion",
            RackUnitItem.Kind.UPS_BATTERY, HardwareEra.EXA).named("Exa UPS Battery Expansion").register();
    public static final ItemEntry<RackUnitItem> VINTAGE_PDU = rackUnit("vintage_pdu", RackUnitItem.Kind.PDU,
            HardwareEra.VINTAGE).named("Vintage PDU").register();
    public static final ItemEntry<RackUnitItem> LEGACY_PDU = rackUnit("legacy_pdu", RackUnitItem.Kind.PDU,
            HardwareEra.LEGACY).named("Legacy PDU").register();
    public static final ItemEntry<RackUnitItem> TRANSITION_PDU = rackUnit("transition_pdu", RackUnitItem.Kind.PDU,
            HardwareEra.TRANSITION).named("Transition PDU").register();
    public static final ItemEntry<RackUnitItem> PDU = rackUnit("pdu", RackUnitItem.Kind.PDU, HardwareEra.STANDARD)
            .named("PDU").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_PDU = rackUnit("advanced_pdu", RackUnitItem.Kind.PDU,
            HardwareEra.ADVANCED).named("Advanced PDU").register();
    // The Exa's PDU is an ORv3 power shelf.
    public static final ItemEntry<RackUnitItem> EXA_PDU = rackUnit("exa_pdu", RackUnitItem.Kind.PDU,
            HardwareEra.EXA).named("Exa Power Shelf").register();
    // The shelf of drives of the late game, which turns a Storage Server into a great store.
    public static final ItemEntry<RackUnitItem> DRIVE_SHELF = rackUnit("drive_shelf", RackUnitItem.Kind.DRIVE_SHELF,
            HardwareEra.STANDARD).named("Drive Shelf").register();
    // The Backup Service's cold storage: a Tape Library for every era, each taking the tapes of its own.
    public static final ItemEntry<RackUnitItem> VINTAGE_TAPE_LIBRARY = rackUnit("vintage_tape_library",
            RackUnitItem.Kind.TAPE_LIBRARY, HardwareEra.VINTAGE).named("Vintage Tape Library").register();
    public static final ItemEntry<RackUnitItem> LEGACY_TAPE_LIBRARY = rackUnit("legacy_tape_library",
            RackUnitItem.Kind.TAPE_LIBRARY, HardwareEra.LEGACY).named("Legacy Tape Library").register();
    public static final ItemEntry<RackUnitItem> TRANSITION_TAPE_LIBRARY = rackUnit("transition_tape_library",
            RackUnitItem.Kind.TAPE_LIBRARY, HardwareEra.TRANSITION).named("Transition Tape Library").register();
    public static final ItemEntry<RackUnitItem> TAPE_LIBRARY = rackUnit("tape_library",
            RackUnitItem.Kind.TAPE_LIBRARY, HardwareEra.STANDARD).named("Tape Library").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_TAPE_LIBRARY = rackUnit("advanced_tape_library",
            RackUnitItem.Kind.TAPE_LIBRARY, HardwareEra.ADVANCED).named("Advanced Tape Library").register();
    public static final ItemEntry<RackUnitItem> EXA_TAPE_LIBRARY = rackUnit("exa_tape_library",
            RackUnitItem.Kind.TAPE_LIBRARY, HardwareEra.EXA).named("Exa Tape Library").register();
    public static final ItemEntry<TapeItem> TAPE_REEL = tape("tape_reel", TapeFormat.REEL).named("Tape Reel")
            .register();
    public static final ItemEntry<TapeItem> DLT_TAPE = tape("dlt_tape", TapeFormat.DLT).named("DLT Tape").register();
    public static final ItemEntry<TapeItem> LTO3_TAPE = tape("lto3_tape", TapeFormat.LTO_3).named("LTO-3 Tape")
            .register();
    public static final ItemEntry<TapeItem> LTO6_TAPE = tape("lto6_tape", TapeFormat.LTO_6).named("LTO-6 Tape")
            .register();
    public static final ItemEntry<TapeItem> LTO9_TAPE = tape("lto9_tape", TapeFormat.LTO_9).named("LTO-9 Tape")
            .register();
    public static final ItemEntry<TapeItem> LTO10_TAPE = tape("lto10_tape", TapeFormat.LTO_10).named("LTO-10 Tape")
            .register();
    /*
     * The passive partner of the Cooling Unit: one panel for every era, drawn in the colour of the rack it is in, so it
     * is of the Vintage's, which every rack seats, and shown with what every era shares.
     */
    public static final ItemEntry<RackUnitItem> VENT_PANEL = CONTENT.item("vent_panel",
                    properties -> new RackUnitItem(properties, RackUnitItem.Kind.VENT_PANEL, HardwareEra.VINTAGE))
            .tab(shelf(Shelf.RACK_BAYS, null)).named("Vent Panel").register();
    // A server rack takes the fibre backbone through one of these: the Standard's opens it to the Fibre Optic Cable,
    // the Advanced's to the OM5 Fibre Cable as well.
    public static final ItemEntry<RackUnitItem> FIBRE_OPTIC_INTERFACE = rackUnit("fibre_optic_interface",
            RackUnitItem.Kind.FIBRE_INTERFACE, HardwareEra.STANDARD).named("Fibre Optic Interface").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_FIBRE_OPTIC_INTERFACE = rackUnit(
            "advanced_fibre_optic_interface", RackUnitItem.Kind.FIBRE_INTERFACE, HardwareEra.ADVANCED)
            .named("Advanced Fibre Optic Interface").register();
    // The Exa's 800G interface, which takes every fibre, the Exa's links too.
    public static final ItemEntry<RackUnitItem> EXA_FIBRE_OPTIC_INTERFACE = rackUnit("exa_fibre_optic_interface",
            RackUnitItem.Kind.FIBRE_INTERFACE, HardwareEra.EXA).named("Exa 800G Fibre Optic Interface").register();
    // The Exa racks' CXL units: the switch that joins servers and pools, and the two pools it lends from.
    public static final ItemEntry<RackUnitItem> CXL_SWITCH = rackUnit("cxl_switch", RackUnitItem.Kind.CXL_SWITCH,
            HardwareEra.EXA).named("CXL Switch").register();
    public static final ItemEntry<RackUnitItem> CXL_MEMORY_POOL = rackUnit("cxl_memory_pool",
            RackUnitItem.Kind.CXL_MEMORY_POOL, HardwareEra.EXA).named("CXL Memory Pool").register();
    public static final ItemEntry<RackUnitItem> ACCELERATOR_POOL = rackUnit("accelerator_pool",
            RackUnitItem.Kind.ACCELERATOR_POOL, HardwareEra.EXA).named("Accelerator Pool").register();
    // The AI Rack's own units (computers/docs/design/ai.md), each of the Standard, the Advanced and the Exa.
    public static final ItemEntry<RackUnitItem> GPU_INTERCONNECT_SWITCH = rackUnit("gpu_interconnect_switch",
            RackUnitItem.Kind.GPU_SWITCH, HardwareEra.STANDARD).named("GPU Interconnect Switch").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_GPU_INTERCONNECT_SWITCH = rackUnit(
            "advanced_gpu_interconnect_switch", RackUnitItem.Kind.GPU_SWITCH, HardwareEra.ADVANCED)
            .named("Advanced GPU Interconnect Switch").register();
    public static final ItemEntry<RackUnitItem> EXA_GPU_INTERCONNECT_SWITCH = rackUnit("exa_gpu_interconnect_switch",
            RackUnitItem.Kind.GPU_SWITCH, HardwareEra.EXA).named("Exa GPU Interconnect Switch").register();
    public static final ItemEntry<RackUnitItem> AI_POWER_SHELF = rackUnit("ai_power_shelf",
            RackUnitItem.Kind.POWER_SHELF, HardwareEra.STANDARD).named("AI Power Shelf").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_AI_POWER_SHELF = rackUnit("advanced_ai_power_shelf",
            RackUnitItem.Kind.POWER_SHELF, HardwareEra.ADVANCED).named("Advanced AI Power Shelf").register();
    public static final ItemEntry<RackUnitItem> EXA_AI_POWER_SHELF = rackUnit("exa_ai_power_shelf",
            RackUnitItem.Kind.POWER_SHELF, HardwareEra.EXA).named("Exa AI Power Shelf").register();
    public static final ItemEntry<RackUnitItem> HIGH_COMPUTE_SWITCH = rackUnit("high_compute_switch",
            RackUnitItem.Kind.HC_SWITCH, HardwareEra.STANDARD).named("High Compute Switch").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_HIGH_COMPUTE_SWITCH = rackUnit(
            "advanced_high_compute_switch", RackUnitItem.Kind.HC_SWITCH, HardwareEra.ADVANCED)
            .named("Advanced High Compute Switch").register();
    public static final ItemEntry<RackUnitItem> EXA_HIGH_COMPUTE_SWITCH = rackUnit("exa_high_compute_switch",
            RackUnitItem.Kind.HC_SWITCH, HardwareEra.EXA).named("Exa High Compute Switch").register();
    public static final ItemEntry<RackUnitItem> RACK_CDU = rackUnit("rack_cdu", RackUnitItem.Kind.RACK_CDU,
            HardwareEra.STANDARD).named("Rack Coolant Distribution Unit").register();
    public static final ItemEntry<RackUnitItem> ADVANCED_RACK_CDU = rackUnit("advanced_rack_cdu",
            RackUnitItem.Kind.RACK_CDU, HardwareEra.ADVANCED).named("Advanced Rack Coolant Distribution Unit")
            .register();
    public static final ItemEntry<RackUnitItem> EXA_RACK_CDU = rackUnit("exa_rack_cdu", RackUnitItem.Kind.RACK_CDU,
            HardwareEra.EXA).named("Exa Rack Coolant Distribution Unit").register();
    /** The Cerebrum Systems CS-3: a wafer-scale engine, three bays of an AI Rack (computers/docs/design/ai.md). */
    public static final ItemEntry<RackUnitItem> CEREBRUM_CS3 = rackUnit("cerebrum_cs3",
            RackUnitItem.Kind.CEREBRUM_CS3, HardwareEra.ADVANCED).named("Cerebrum Systems CS-3").register();

    /*
     * The parts of the first machines, Standard era; the rest of every era is in HardwareItems. The Mainframe's
     * four-way board and the two-way server board take the Servo on LGA 2011, and their memory slots follow the
     * boards of their kind before them; a machine counts only as many as its own case holds.
     */

    public static final ItemEntry<Item> MOTHERBOARD_MTX_S_2011 = PartItems.board("motherboard_mtx_s_2011",
                    MotherboardSpec.grouped(FormFactor.MTX, HardwareEra.STANDARD, CpuSocketId.LGA_2011, 4,
                            Set.of(RamGeneration.DDR3), 48, 6, ChipsetSlots.server(PcieGeneration.PCIE_3_0, 4, 4, 0)))
            .named("MF MTX-S Motherboard (4x LGA 2011)").register();
    public static final ItemEntry<Item> MOTHERBOARD_EEB_S_2011 = PartItems.board("motherboard_eeb_s_2011",
                    MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.STANDARD, CpuSocketId.LGA_2011, 2,
                            Set.of(RamGeneration.DDR3), 16, 6, ChipsetSlots.server(PcieGeneration.PCIE_3_0, 4, 2, 0)))
            .named("MF EEB-S Server Board (2x LGA 2011)").register();
    public static final ItemEntry<Item> CPU_SERVO_2620 = PartItems.cpu("cpu_integra_servo_2620",
                    new CpuSpec(HardwareEra.STANDARD, CpuSocketId.LGA_2011, 6, 2000, 95, false)
                            .on(Microarchitectures.SANDY_BRIDGE, "").withSmt())
            .named("Integra Servo 2620").register();
    public static final ItemEntry<Item> CPU_SERVO_2690 = PartItems.cpu("cpu_integra_servo_2690",
                    new CpuSpec(HardwareEra.STANDARD, CpuSocketId.LGA_2011, 8, 2900, 135, false)
                            .on(Microarchitectures.SANDY_BRIDGE, "").withSmt())
            .named("Integra Servo 2690").register();
    /* The top of the LGA 2011 Servos on DDR3; the eighteen-core chips came with the next socket and DDR4. */
    public static final ItemEntry<Item> CPU_SERVO_2697_V2 = PartItems.cpu("cpu_integra_servo_2697_v2",
                    new CpuSpec(HardwareEra.STANDARD, CpuSocketId.LGA_2011, 12, 2700, 130, false)
                            .on(Microarchitectures.IVY_BRIDGE, "").withSmt())
            .named("Integra Servo 2697 v2").register();
    public static final ItemEntry<Item> RAM_DDR3_8192 = PartItems.ram("ram_ddr3_8192",
                    new RamSpec(HardwareEra.STANDARD, RamGeneration.DDR3, 2048, 15))
            .named("Stratix Layer DDR3-8192").register();
    public static final ItemEntry<Item> GPU_HD_7970 = PartItems.gpu("gpu_radiance_hd_7970",
                    new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 2048, 3072, 250)
                            .on(Microarchitectures.GCN, "Tahiti", 925).linking(GpuLink.CROSSWIRE))
            .named("Velocion Radiance HD 7970").register();
    /*
     * The Crafting Cards, one or two for each era on that era's slot: the ISA card of the Vintage boards, the PCI card
     * of the Legacy, the T2 and T3 of the Transition, the PCIe 3.0 card of the Standard and the T4 of the Advanced.
     * The newer cards are faster and run more pipelines; their era says how many interfaces each drives and how many
     * bench recipes its ROM keeps. The numbers are estimates.
     */
    public static final ItemEntry<Item> CRAFTING_CARD_ISA = craftingCard("crafting_card_isa",
            new CraftingCardSpec(HardwareEra.VINTAGE, IndustrialTier.T1, PcieGeneration.ISA, 0.02, 1, 10))
            .named("Forge Logic Crafting Card ISA").register();
    public static final ItemEntry<Item> CRAFTING_CARD_PCI = craftingCard("crafting_card_pci",
            new CraftingCardSpec(HardwareEra.LEGACY, IndustrialTier.T2, PcieGeneration.PCI, 0.03, 2, 25))
            .named("Forge Logic Crafting Card PCI").register();
    public static final ItemEntry<Item> CRAFTING_CARD_T2 = craftingCard("crafting_card_t2",
            new CraftingCardSpec(HardwareEra.TRANSITION, IndustrialTier.T2, PcieGeneration.PCIE_1_0, 0.05, 2, 75))
            .named("Forge Logic Crafting Card").register();
    public static final ItemEntry<Item> CRAFTING_CARD_T3 = craftingCard("crafting_card_t3",
            new CraftingCardSpec(HardwareEra.TRANSITION, IndustrialTier.T3, PcieGeneration.PCIE_2_0, 0.1, 4, 100))
            .named("Forge Logic Crafting Card T3").register();
    public static final ItemEntry<Item> CRAFTING_CARD_PCIE3 = craftingCard("crafting_card_pcie3",
            new CraftingCardSpec(HardwareEra.STANDARD, IndustrialTier.T3, PcieGeneration.PCIE_3_0, 0.15, 6, 110))
            .named("Forge Logic Crafting Card PCI-e 3.0").register();
    // The card of the Advanced boards, twice the tier before it again.
    public static final ItemEntry<Item> CRAFTING_CARD_T4 = craftingCard("crafting_card_t4",
            new CraftingCardSpec(HardwareEra.ADVANCED, IndustrialTier.T4, PcieGeneration.PCIE_4_0, 0.2, 8, 125))
            .named("Forge Logic Crafting Card T4").register();
    /*
     * The personal-use cards, one of each kind for every era from the Legacy on, worked by the Workshop program of a
     * Personal Computer. Their draw is an estimate.
     */
    public static final ItemEntry<Item> CRAFTING_TABLE_CARD = workshopCard(WorkshopCard.CRAFTING_TABLE)
            .named("Crafting Table Card").register();
    public static final ItemEntry<Item> FURNACE_CARD = workshopCard(WorkshopCard.FURNACE)
            .named("Furnace Card").register();
    public static final ItemEntry<Item> ENCHANTING_CARD = workshopCard(WorkshopCard.ENCHANTING)
            .named("Enchanting Card").register();
    public static final ItemEntry<Item> ANVIL_CARD = workshopCard(WorkshopCard.ANVIL)
            .named("Anvil Card").register();
    /*
     * The Cluster Interface Cards: exclusive to the Cluster Management Computer, one per era. Each era
     * reaches further and writes more nodes at once. Numbers are estimates.
     */
    public static final ItemEntry<Item> SERIAL_CONSOLE_CARD = clusterCard("serial_console_card",
            new ClusterInterfaceCardSpec(HardwareEra.VINTAGE, IndustrialTier.T2, PcieGeneration.PCI,
                    ClusterInterfaceCardSpec.Reach.DATACENTERS, 1, 10))
            .named("Serial Console Card").register();
    public static final ItemEntry<Item> MANAGEMENT_NIC = clusterCard("management_nic",
            new ClusterInterfaceCardSpec(HardwareEra.LEGACY, IndustrialTier.T3, PcieGeneration.PCIE_1_0,
                    ClusterInterfaceCardSpec.Reach.SUPERCOMPUTERS, 2, 20))
            .named("Management NIC").register();
    public static final ItemEntry<Item> FABRIC_HOST_ADAPTER = clusterCard("fabric_host_adapter",
            new ClusterInterfaceCardSpec(HardwareEra.STANDARD, IndustrialTier.T4, PcieGeneration.PCIE_3_0,
                    ClusterInterfaceCardSpec.Reach.ALL, 4, 35))
            .named("Fabric Host Adapter").register();
    public static final ItemEntry<Item> FABRIC_DPU = clusterCard("fabric_dpu",
            new ClusterInterfaceCardSpec(HardwareEra.ADVANCED, IndustrialTier.T5, PcieGeneration.PCIE_4_0,
                    ClusterInterfaceCardSpec.Reach.ALL, 8, 75))
            .named("Fabric DPU").register();
    /*
     * Vaultis's storage cards, a RAID controller and a read cache for each era's slot: in a server, the Array joins
     * its drives into one volume and the Cache answers their reads faster. Draws and the cache's cut are estimates.
     */
    public static final ItemEntry<Item> VAULTIS_ARRAY_ISA = storageCard("vaultis_array_isa",
            StorageCardSpec.array(HardwareEra.VINTAGE, PcieGeneration.ISA, 8)).named("Vaultis Array ISA").register();
    public static final ItemEntry<Item> VAULTIS_ARRAY_PCI = storageCard("vaultis_array_pci",
            StorageCardSpec.array(HardwareEra.LEGACY, PcieGeneration.PCI, 10)).named("Vaultis Array PCI").register();
    public static final ItemEntry<Item> VAULTIS_ARRAY_PCIE2 = storageCard("vaultis_array_pcie2",
            StorageCardSpec.array(HardwareEra.TRANSITION, PcieGeneration.PCIE_2_0, 15))
            .named("Vaultis Array PCI-e 2.0").register();
    public static final ItemEntry<Item> VAULTIS_ARRAY_PCIE3 = storageCard("vaultis_array_pcie3",
            StorageCardSpec.array(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 13))
            .named("Vaultis Array PCI-e 3.0").register();
    public static final ItemEntry<Item> VAULTIS_ARRAY_PCIE4 = storageCard("vaultis_array_pcie4",
            StorageCardSpec.array(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 18))
            .named("Vaultis Array PCI-e 4.0").register();
    public static final ItemEntry<Item> VAULTIS_CACHE_ISA = storageCard("vaultis_cache_isa",
            StorageCardSpec.cache(HardwareEra.VINTAGE, PcieGeneration.ISA, 6, 10)).named("Vaultis Cache ISA")
            .register();
    public static final ItemEntry<Item> VAULTIS_CACHE_PCI = storageCard("vaultis_cache_pci",
            StorageCardSpec.cache(HardwareEra.LEGACY, PcieGeneration.PCI, 12, 15)).named("Vaultis Cache PCI")
            .register();
    public static final ItemEntry<Item> VAULTIS_CACHE_PCIE2 = storageCard("vaultis_cache_pcie2",
            StorageCardSpec.cache(HardwareEra.TRANSITION, PcieGeneration.PCIE_2_0, 25, 20))
            .named("Vaultis Cache PCI-e 2.0").register();
    public static final ItemEntry<Item> VAULTIS_CACHE_PCIE3 = storageCard("vaultis_cache_pcie3",
            StorageCardSpec.cache(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 25, 25))
            .named("Vaultis Cache PCI-e 3.0").register();
    public static final ItemEntry<Item> VAULTIS_CACHE_PCIE4 = storageCard("vaultis_cache_pcie4",
            StorageCardSpec.cache(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 20, 30))
            .named("Vaultis Cache PCI-e 4.0").register();
    /* The fibre backbone's adapter: a Mainframe, a rack (in any of its servers) or a CMC takes the fibre with one. */
    public static final ItemEntry<Item> OPTICAL_NETWORK_CARD = PartItems.card("optical_network_card",
                    new NetworkCardSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 15), HardwareEra.STANDARD)
            .named("Optical Network Card").register();
    /*
     * The Network Anchor Cards, one for each era's slot: while its computer runs, each keeps the chunks round it
     * loaded within its operator's quota, the computer's own chunk in the Vintage and the Legacy, the 3 by 3 round it
     * in the Transition and the Standard, the 5 by 5 from the Advanced on. Their draws are estimates.
     */
    public static final ItemEntry<Item> NETWORK_ANCHOR_CARD_VINTAGE = anchorCard("network_anchor_card_vintage",
            new AnchorCardSpec(HardwareEra.VINTAGE, PcieGeneration.ISA, 5, 0)).named("Network Anchor Card").register();
    public static final ItemEntry<Item> NETWORK_ANCHOR_CARD_LEGACY = anchorCard("network_anchor_card_legacy",
            new AnchorCardSpec(HardwareEra.LEGACY, PcieGeneration.PCI, 8, 0)).named("Network Anchor Card").register();
    public static final ItemEntry<Item> NETWORK_ANCHOR_CARD_TRANSITION = anchorCard("network_anchor_card_transition",
            new AnchorCardSpec(HardwareEra.TRANSITION, PcieGeneration.PCIE_2_0, 10, 1)).named("Network Anchor Card")
            .register();
    public static final ItemEntry<Item> NETWORK_ANCHOR_CARD_STANDARD = anchorCard("network_anchor_card_standard",
            new AnchorCardSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 12, 1)).named("Network Anchor Card")
            .register();
    public static final ItemEntry<Item> NETWORK_ANCHOR_CARD_ADVANCED = anchorCard("network_anchor_card_advanced",
            new AnchorCardSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 15, 2)).named("Network Anchor Card")
            .register();
    public static final ItemEntry<Item> NETWORK_ANCHOR_CARD_EXA = anchorCard("network_anchor_card_exa",
            new AnchorCardSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 18, 2)).named("Network Anchor Card")
            .register();
    /*
     * The Wi-Fi cards, one each era from the Legacy on (computers/docs/design/wireless.md): PCI on the Legacy, PCI
     * Express later, only in the small computers, each speaking its era's Wi-Fi; they draw nothing.
     */
    public static final ItemEntry<Item> WIFI_CARD_LEGACY = wifiCard("wifi_card_legacy",
            new WifiCardSpec(HardwareEra.LEGACY, PcieGeneration.PCI)).named("Legacy Wi-Fi Card").register();
    public static final ItemEntry<Item> WIFI_CARD_TRANSITION = wifiCard("wifi_card_transition",
            new WifiCardSpec(HardwareEra.TRANSITION, PcieGeneration.PCIE_2_0)).named("Transition Wi-Fi Card")
            .register();
    public static final ItemEntry<Item> WIFI_CARD_STANDARD = wifiCard("wifi_card_standard",
            new WifiCardSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0)).named("Standard Wi-Fi Card").register();
    public static final ItemEntry<Item> WIFI_CARD_ADVANCED = wifiCard("wifi_card_advanced",
            new WifiCardSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0)).named("Advanced Wi-Fi Card").register();
    public static final ItemEntry<Item> WIFI_CARD_EXA = wifiCard("wifi_card_exa",
            new WifiCardSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0)).named("Exa Wi-Fi Card").register();
    /*
     * The PC's modems, by real date (computers/docs/design/peripherals.md): the Smartmodem 2400B on 8-bit ISA, the
     * Accura 56K on 16-bit ISA, the Accura V.92 on PCI for the late Legacy boards with no ISA. Both ISA cards take the
     * one ISA slot the boards have. Their draws are estimates.
     */
    public static final ItemEntry<Item> HAYZES_SMARTMODEM_2400B = modemCard("modem_hayzes_smartmodem_2400b",
            new ModemCardSpec(HardwareEra.VINTAGE, PcieGeneration.ISA, 2, ModemModel.SMARTMODEM_2400B))
            .named("Hayzes Smartmodem 2400B").register();
    public static final ItemEntry<Item> HAYZES_ACCURA_56K = modemCard("modem_hayzes_accura_56k",
            new ModemCardSpec(HardwareEra.LEGACY, PcieGeneration.ISA, 2, ModemModel.ACCURA_56K))
            .named("Hayzes Accura 56K").register();
    public static final ItemEntry<Item> HAYZES_ACCURA_V92 = modemCard("modem_hayzes_accura_v92",
            new ModemCardSpec(HardwareEra.LEGACY, PcieGeneration.PCI, 2, ModemModel.ACCURA_V92))
            .named("Hayzes Accura V.92").register();
    /*
     * The WAN Interface Cards, one for each era's long-distance line, each in its era's slot and only in a WAN Gateway
     * Computer, a port each. Their draws are estimates.
     */
    public static final ItemEntry<Item> MODEM_CARD = wanCard("modem_card",
            new WanCardSpec(HardwareEra.VINTAGE, PcieGeneration.ISA, 3)).named("Modem Card").register();
    public static final ItemEntry<Item> T1_CARD = wanCard("t1_card",
            new WanCardSpec(HardwareEra.LEGACY, PcieGeneration.PCI, 6)).named("T1 Card").register();
    public static final ItemEntry<Item> T3_CARD = wanCard("t3_card",
            new WanCardSpec(HardwareEra.TRANSITION, PcieGeneration.PCIE_2_0, 12)).named("T3 Card").register();
    public static final ItemEntry<Item> VLDC_CARD = wanCard("vldc_card",
            new WanCardSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 18)).named("VLDC Card").register();
    public static final ItemEntry<Item> OPTICAL_TRANSPORT_CARD = wanCard("optical_transport_card",
            new WanCardSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 25)).named("Optical Transport Card")
            .register();
    /*
     * The Interdimensional Communication Interface (computers/docs/design/internet.md): an Exa card in a PCI Express
     * slot, an older gateway taking it with its slot cut; its port links by address to a gateway in another
     * dimension. Its draw at rest is an estimate; the link itself draws more while it is up.
     */
    public static final ItemEntry<Item> ICI_CARD = wanCard("ici_card",
            new WanCardSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 60, true))
            .named("Interdimensional Communication Interface").register();
    // The Supercomputer's co-processors, all on the PCIe 3.0 slot of the Standard's boards.
    public static final ItemEntry<Item> PHI_5100 = PartItems.card("phi_5100",
            new PhiCoprocessorSpec(IndustrialTier.T3, 2, 60, 1050, 225), HardwareEra.STANDARD, CARD_STACK)
            .named("Integra Phi 5100 Co-processor").register();
    public static final ItemEntry<Item> PHI_7120 = PartItems.card("phi_7120",
            new PhiCoprocessorSpec(IndustrialTier.T4, 3, 61, 1240, 250), HardwareEra.STANDARD, CARD_STACK)
            .named("Integra Phi 7120 Co-processor").register();
    public static final ItemEntry<Item> PHI_7290 = PartItems.card("phi_7290",
            new PhiCoprocessorSpec(IndustrialTier.T4, 4, 72, 1500, 270), HardwareEra.STANDARD, CARD_STACK)
            .named("Integra Phi 7290 Co-processor").register();
    public static final ItemEntry<Item> PHI_9000 = PartItems.card("phi_9000",
            new PhiCoprocessorSpec(IndustrialTier.T5, 6, 96, 1800, 300), HardwareEra.STANDARD, CARD_STACK)
            .named("Integra Phi 9000 Co-processor").register();
    public static final ItemEntry<Item> PSU_650G = PartItems.psu("psu_650g", HardwareEra.STANDARD,
            new PsuSpec(650, 90)).named("MF PowerGold 650G").register();

    /** Every disk of every tier and size, in that order. */
    public static final List<DiskEntry> DISKS_BY_SIZE = registerDisks();
    /**
     * The Exa's computational drives, Vaultis NVMe drives with a processor of their own on which a query's filtering
     * and sums run (computers/docs/design/databases.md), apart from the grid of plain disks.
     */
    public static final List<DeferredItem<Item>> COMPUTATIONAL_DRIVES = List.of(
            computationalDrive(DiskSize.TB_16), computationalDrive(DiskSize.TB_64),
            computationalDrive(DiskSize.TB_256));

    private ComputingModule() {
    }

    /** The registered disk of that tier and size. */
    public static Item disk(final StorageTier tier, final DiskSize size) {
        for (final DiskEntry entry : DISKS_BY_SIZE) {
            if (entry.tier() == tier && entry.size() == size) {
                return entry.item().get();
            }
        }
        throw new IllegalArgumentException("no registered disk for " + tier + " " + size);
    }

    public static void register(final IEventBus modEventBus) {
        /*
         * Load the per-era hardware catalogue so its items are declared before the content is handed to the mod
         * event bus below.
         */
        HardwareItems.init();
        CelerProcessors.init();
        ArcoGraphics.init();
        ExaProcessors.init();
        ExaGraphics.init();
        ExaModules.init();
        ExaBoards.init();
        HouseParts.init();
        SoDimms.init();
        QuinceItems.init();
        PortableItems.init();
        WearableItems.init(modEventBus);
        Notebooks.init();
        MainframeModules.init();
        CoolingItems.init();
        MediaDevices.init();
        SeismicDevices.init();
        QuantumDevices.init();
        CatalogueContent.init();
        ComputingSounds.init();
        ChainSounds.init();
        ComputingAudioDevices.init();
        IntegrationBlocks.declare();
        CONTENT.register(modEventBus);
        ComputingComponents.register(modEventBus);
        ComputingIngredients.register(modEventBus);
        // The loot function that puts a pre-trained model on a medium in a chest.
        PretrainedModelFunction.register(modEventBus);
        // What puts other mods' programs in the chests of the abandoned buildings.
        BroughtSoftwareLoot.register(modEventBus);
        ComputingMenus.register(modEventBus);
        JscTriggers.register(modEventBus);
        AbandonedBuildings.register(modEventBus);
        ComputerVillagers.register(modEventBus);
    }

    /** A registered disk with its tier and size. */
    public record DiskEntry(StorageTier tier, DiskSize size, DeferredItem<Item> item) {
    }

    private static List<DiskEntry> registerDisks() {
        final List<DiskEntry> disks = new ArrayList<>();
        for (final StorageTier tier : StorageTier.values()) {
            for (final DiskSize size : DiskSize.values()) {
                if (!size.comesAs(tier)) {
                    continue;
                }
                final String id = "disk_" + tier.name().toLowerCase(Locale.ROOT) + "_" + size.id();
                final Era era = diskEra(tier, size);
                disks.add(new DiskEntry(tier, size, PartItems.disk(id,
                                new DiskSpec(tier, era, size.capacityItems(), tier.tdpWatts()))
                        .named(tier.productName() + " " + size.displayName()).register()));
            }
        }
        return List.copyOf(disks);
    }

    /* A computational drive of {@code size}: an NVMe drive of the Exa, its own processor counted with the databases. */
    private static DeferredItem<Item> computationalDrive(final DiskSize size) {
        return PartItems.disk("disk_nvme_cs_" + size.id(), new DiskSpec(StorageTier.NVME, HardwareEra.EXA,
                size.capacityItems(), StorageTier.NVME.tdpWatts())).named("Vaultis Bolt NVMe CS " + size.displayName())
                .register();
    }

    /*
     * Each disk belongs to the years it sold in: the hard disks up to 2 TB to the Transition and the helium ones above
     * 8 TB to the Advanced, the SATA SSD of 8 TB and the NVMe drives from 4 TB to the Advanced as well, the rest of the
     * grid to the Standard; the hard disks past 24 TB and the flash past 8 TB to the Exa.
     */
    private static Era diskEra(final StorageTier tier, final DiskSize size) {
        final long items = size.capacityItems();
        final long lastAdvanced = (tier == StorageTier.HDD ? DiskSize.TB_24 : DiskSize.TB_8).capacityItems();
        if (items > lastAdvanced) {
            return HardwareEra.EXA;
        }
        final long lastStandard = switch (tier) {
            case HDD -> DiskSize.TB_8.capacityItems();
            case SSD -> DiskSize.TB_4.capacityItems();
            case NVME -> DiskSize.TB_2.capacityItems();
        };
        if (tier == StorageTier.HDD && items <= DiskSize.TB_2.capacityItems()) {
            return HardwareEra.TRANSITION;
        }
        return items <= lastStandard ? HardwareEra.STANDARD : HardwareEra.ADVANCED;
    }

    /*
     * The cabinet is one model drawn by the origin, so the twelve blocks render nothing themselves: without
     * noOcclusion they would still cull their neighbours' faces and block light, leaving a machine-shaped hole in
     * the world around the model.
     */
    private static BlockBehaviour.Properties mainframeProperties(final BlockBehaviour.Properties properties) {
        return properties.mapColor(MapColor.COLOR_GRAY).strength(3.5F).sound(SoundType.METAL).noOcclusion()
                .requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties rackProperties(final BlockBehaviour.Properties properties) {
        return properties.mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.METAL).noOcclusion();
    }

    /*
     * The data cable of {@code line} in {@code era}, carrying what that link carries, in the jacket and with the plug
     * of the same names. Each line has a lane of its own, the same in every era; the long distance line has none and
     * is thicker, since a block that holds it holds nothing else.
     */
    private static CableBuilder dataCable(final String id, final DataLine line, final Era era,
                                          final String jacket, final String plug) {
        final DataLink link = new DataLink(line, era);
        // The crafting line has one cable for every era, so its cable names none.
        final CableType.Builder builder = CableType.builder(DataLines.of(link))
                .describe(line.job(), line == DataLine.CRAFTING ? null : era)
                .carries(link.throughput(), link.range())
                .jacket(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "block/cable/" + jacket))
                .plug(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "block/cable/plug/" + plug));
        if (link.straight()) {
            builder.runsStraight();
        }
        final TextKey renewal = CableRunTexts.forLine(line);
        if (renewal != null) {
            builder.renewedBy(renewal);
        }
        if (link.betweenTwoEnds()) {
            builder.alone().thickness(LONG_DISTANCE_PIXELS).joinsAtMost(DataLink.ENDS);
        } else {
            builder.lane(DataWires.laneOf(line));
        }
        return CONTENT.cable(id, builder).tab(shelf(Shelf.NETWORK, line == DataLine.CRAFTING ? null : era));
    }

    /*
     * The peripheral cable of {@code era}: no network on it, it reaches its era's run, and it ends in {@code
     * devicePlug} at a device or a computer and in {@code videoPlug} at a screen.
     */
    private static CableBuilder peripheralCable(final String id, final Era era, final String jacket,
                                                final String devicePlug, final String videoPlug) {
        final CableType.Builder builder = CableType.builder(PeripheralLine.of(era))
                .describe(PeripheralLine.JOB, era)
                .grid(GridKind.PERIPHERAL)
                .lane(Lane.LEFT)
                .carries(0L, PeripheralLine.range(era))
                .renewedBy(CableRunTexts.HUB)
                .jacket(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "block/cable/" + jacket))
                .plug(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "block/cable/plug/" + devicePlug))
                .plug(PortKind.VIDEO.serializedName(),
                        ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "block/cable/plug/" + videoPlug));
        return CONTENT.cable(id, builder).tab(shelf(Shelf.PERIPHERALS, era));
    }

    /* A router of {@code era}, or its optical router, wearing the network device model of the same name. */
    private static BlockBuilder<RouterBlock> router(final String id, final Era era, final boolean optical,
                                                    final String model) {
        return networkDevice(CONTENT.block(id, properties -> new RouterBlock(properties, era, optical)), model,
                shelf(Shelf.NETWORK, era));
    }

    /*
     * The Server Router of {@code era}, wearing the model of the same name: its input face, the model's north with its
     * IN tag, turned toward the player who placed it, and its five datacenter faces tagged DC1 to DC5.
     */
    private static BlockBuilder<ServerRouterBlock> serverRouter(final String id, final Era era, final String model) {
        return CONTENT.block(id, properties -> new ServerRouterBlock(properties, era))
                .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(0.6F)
                        .sound(SoundType.METAL).noOcclusion())
                .look(IBlockLook.facing(new IBlockModel.Handmade("network/" + model)))
                .item().itemLook(IItemLook.parent("block/network/" + model)).tab(shelf(Shelf.NETWORK, era));
    }

    /* The repeater of {@code era}. */
    private static BlockBuilder<RepeaterBlock> repeater(final String id, final Era era) {
        return networkDevice(CONTENT.block(id, properties -> new RepeaterBlock(properties, era)),
                "repeater_" + era.path(), shelf(Shelf.NETWORK, era));
    }

    /* The hub of {@code era}, which belongs to the peripheral line rather than to the network. */
    private static BlockBuilder<HubBlock> hub(final String id, final Era era) {
        return networkDevice(CONTENT.block(id, properties -> new HubBlock(properties, era)),
                "hub_" + era.path(), shelf(Shelf.PERIPHERALS, era));
    }

    /* A network device: a metal block with six equal faces, the model shipped with its lamps, on that shelf. */
    private static <B extends Block> BlockBuilder<B> networkDevice(final BlockBuilder<B> block, final String model,
                                                                  final ContentTab.Section shelf) {
        return block.properties(properties -> properties.mapColor(MapColor.METAL).strength(0.5F)
                        .sound(SoundType.METAL))
                .look(IBlockLook.fixed(new IBlockModel.Handmade("network/" + model)))
                .item().itemLook(IItemLook.parent("block/network/" + model)).tab(shelf);
    }

    private static BlockBuilder<MainframeBlock> mainframe(final String id, final Era era) {
        OwnComputers.computer(id, MainframeBlockEntity.computer(era));
        return CONTENT.block(id, properties -> new MainframeBlock(properties, era))
                .properties(ComputingModule::mainframeProperties).look(MAINFRAME_BODY)
                .geo(ComputingLooks.MAINFRAME)
                .item((block, properties) -> new MainframeBlockItem(block, properties, id))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.MAINFRAMES, era));
    }

    /* The Subframe of {@code era}, {@code id} as its cabinet's model is named. */
    private static BlockBuilder<SubframeBlock> subframe(final String id, final Era era) {
        OwnComputers.computer(id, MainframeBlockEntity.subframe(era));
        return CONTENT.block(id, properties -> new SubframeBlock(properties, era))
                .properties(ComputingModule::mainframeProperties).look(MAINFRAME_BODY)
                .geo(ComputingLooks.SUBFRAME)
                .item((block, properties) -> new SubframeBlockItem(block, properties, id))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.MAINFRAMES, era));
    }

    /* Quince's Mainframe of {@code era}, named by its cabinet's model: quince_mainframe_transition. */
    private static BlockBuilder<QuinceMainframeBlock> quinceMainframe(final Era era, final FormFactor board) {
        final String id = "quince_mainframe_" + era.path();
        OwnComputers.computer(id, MainframeBlockEntity.quince(era, board));
        return CONTENT.block(id, properties -> new QuinceMainframeBlock(properties, era))
                .properties(ComputingModule::mainframeProperties).look(MAINFRAME_BODY)
                .geo(ComputingLooks.MAINFRAME)
                .item((block, properties) -> new MainframeBlockItem(block, properties, id))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.MAINFRAMES, era));
    }

    /* A maker's own Mainframe, {@code id} as its cabinet's model is named, the computer {@code computer} says. */
    private static BlockBuilder<HouseMainframeBlock> houseMainframe(final String id, final ComputerDef computer) {
        OwnComputers.computer(id, computer);
        return CONTENT.block(id, properties -> new HouseMainframeBlock(properties, computer.era(), id))
                .properties(ComputingModule::mainframeProperties).look(MAINFRAME_BODY)
                .geo(ComputingLooks.MAINFRAME)
                .item((block, properties) -> new MainframeBlockItem(block, properties, id))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.MAINFRAMES, computer.era()));
    }

    /* Quince's WAN Gateway Computer of {@code era}, named by its cabinet's model: quince_wan_gateway_transition. */
    private static BlockBuilder<QuinceWanGatewayBlock> quinceWanGateway(final Era era, final FormFactor board) {
        final String id = "quince_wan_gateway_" + era.path();
        OwnComputers.computer(id, WanGatewayBlockEntity.quince(era, board));
        return CONTENT.block(id, properties -> new QuinceWanGatewayBlock(properties, era))
                .properties(ComputingModule::mainframeProperties).look(MAINFRAME_BODY)
                .geo(ComputingLooks.WAN_GATEWAY)
                .item((block, properties) -> new WanGatewayBlockItem(block, properties, id))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.WAN_GATEWAYS, era));
    }

    private static BlockBuilder<MiningComputerBlock> miningComputer(final String id, final Era era) {
        OwnComputers.computer(id, MiningComputerBlockEntity.computer(era));
        return CONTENT.block(id, properties -> new MiningComputerBlock(properties, era))
                .properties(ComputingModule::rigProperties).look(RIG_BODY)
                .geo(ComputingLooks.MINING_COMPUTER)
                .item((block, properties) -> new MiningComputerBlockItem(block, properties, era))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.MINING, era));
    }

    /* An ASIC of {@code model}, its model's own block, drawn by its block entity; it drops itself. */
    private static BlockBuilder<AsicBlock> asic(final AsicModel model) {
        final String id = "asic_" + model.id();
        return CONTENT.block(id, properties -> new AsicBlock(properties, model))
                .properties(ComputingModule::rigProperties).look(ASIC_BODY)
                .geo(ComputingLooks.ASIC)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.ASIC,
                        ComputingLooks.asic(model), DEVICE_FIT, List.of("lamp_running")))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.MINING, model.era()));
    }

    /* An open frame of metal (the Transition's of oak and steel), light enough to carry off. */
    private static BlockBehaviour.Properties rigProperties(final BlockBehaviour.Properties properties) {
        return properties.mapColor(MapColor.METAL).strength(2.0F).sound(SoundType.METAL).noOcclusion();
    }

    /* A maker's own WAN Gateway Computer of {@code era}, named by its own model, taking its house's {@code board}. */
    private static BlockBuilder<HouseWanGatewayBlock> houseWanGateway(final String id, final Era era,
                                                                      final FormFactor board) {
        OwnComputers.computer(id, WanGatewayBlockEntity.house(era, Set.of(board)));
        return CONTENT.block(id, properties -> new HouseWanGatewayBlock(properties, era, id))
                .properties(ComputingModule::mainframeProperties).look(MAINFRAME_BODY)
                .geo(ComputingLooks.WAN_GATEWAY)
                .item((block, properties) -> new WanGatewayBlockItem(block, properties, id))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.WAN_GATEWAYS, era));
    }

    private static BlockBuilder<WanGatewayBlock> wanGateway(final String id, final Era era) {
        OwnComputers.computer(id, WanGatewayBlockEntity.computer(era));
        return CONTENT.block(id, properties -> new WanGatewayBlock(properties, era))
                .properties(ComputingModule::mainframeProperties).look(MAINFRAME_BODY)
                .geo(ComputingLooks.WAN_GATEWAY)
                .item((block, properties) -> new WanGatewayBlockItem(block, properties, id))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.WAN_GATEWAYS, era));
    }

    /* One of this mod's monitors, shelved with the devices of its era. */
    private static BlockBuilder<MonitorBlock> monitor(final String id, final MonitorKind kind) {
        return MonitorBlock.declared(CONTENT, id, kind, kind.id()).tab(shelf(Shelf.PERIPHERALS, kind.era()));
    }

    private static BlockBuilder<PersonalComputerBlock> personalComputer(final String id, final Era era,
                                                                        final CaseStyle style) {
        OwnComputers.computer(id, PersonalComputerBlockEntity.computer(era, style));
        return computer(id, era, style, Shelf.PERSONAL_COMPUTERS,
                properties -> new PersonalComputerBlock(properties, era, style));
    }

    /*
     * A Workstation Computer of {@code era}, its one case built over the era's tower, the Neutral one from the Standard
     * on, whose particles it scatters.
     */
    private static BlockBuilder<WorkstationComputerBlock> workstationComputer(final String id, final Era era) {
        OwnComputers.computer(id, PersonalComputerBlockEntity.workstation(era));
        final String age = CaseStyle.caseAge(era);
        final String particles = era.isAtLeast(HardwareEra.STANDARD) ? age + "_neutral" : age;
        return computer(id, era, particles, Shelf.WORKSTATION_COMPUTERS,
                properties -> new WorkstationComputerBlock(properties, era));
    }

    /* One of Quince's computers, named by its model without the maker's prefix: russet_128k. */
    private static BlockBuilder<QuinceComputerBlock> quinceComputer(final QuinceCase machine) {
        return quinceComputer(machine, Shelf.PERSONAL_COMPUTERS);
    }

    /*
     * One of Quince's Pro machines, a Workstation Computer in its own case on its own logic board, standing with the
     * Workstation Computers (computers/docs/design/quince.md).
     */
    private static BlockBuilder<QuinceComputerBlock> quinceWorkstation(final QuinceCase machine) {
        return quinceComputer(machine, Shelf.WORKSTATION_COMPUTERS);
    }

    /* One of Quince's computers on {@code shelf}. */
    private static BlockBuilder<QuinceComputerBlock> quinceComputer(final QuinceCase machine, final Shelf shelf) {
        final String id = machine.model().substring("quince_".length());
        OwnComputers.computer(id, PersonalComputerBlockEntity.quince(machine));
        return quinceCase(id, machine, shelf, properties -> new QuinceComputerBlock(properties, machine));
    }

    /*
     * One of Quince's Crafting Computers, in {@code machine}'s case on its own {@code board}, named by the machine:
     * russet_pro_t_crafting_computer.
     */
    private static BlockBuilder<QuinceCraftingComputerBlock> quinceCraftingComputer(final QuinceCase machine,
                                                                                    final FormFactor board) {
        final String id = machine.model().substring("quince_".length()) + "_crafting_computer";
        OwnComputers.computer(id, CraftingComputerBlockEntity.quince(machine, board));
        return quinceCase(id, machine, Shelf.CRAFTING_COMPUTERS,
                properties -> new QuinceCraftingComputerBlock(properties, machine));
    }

    /*
     * One of Sun's workstations, by its model's name, sun_sparkstation_1: as Quince's, the block shows only the case's
     * particles, its block entity draws it, and its item the case, switched off.
     */
    private static BlockBuilder<HouseWorkstationBlock> houseWorkstation(final HouseWorkstation machine) {
        final String id = machine.model();
        OwnComputers.computer(id, PersonalComputerBlockEntity.house(machine));
        return CONTENT.block(id, properties -> new HouseWorkstationBlock(properties, machine))
                .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(2.0F).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body",
                        "block/computer/" + id + "_particle")))
                .geo(ComputingLooks.COMPUTER)
                .drops(Drops.NONE)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.COMPUTER,
                        block.caseModel(), DEVICE_FIT, COMPUTER_LAMPS))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(Shelf.WORKSTATION_COMPUTERS, machine.era()));
    }

    /*
     * A computer in the case of Quince's {@code machine}, which its block entity draws, as a small computer's
     * (computer(...)): the block shows only the case's particles, and its item the case, switched off.
     */

    private static <B extends Block & IComputerCase> BlockBuilder<B> quinceCase(
            final String id, final QuinceCase machine, final Shelf shelf,
            final Function<BlockBehaviour.Properties, B> factory) {
        return CONTENT.block(id, factory)
                .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(2.0F).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body",
                        "block/computer/" + machine.model() + "_particle")))
                .geo(ComputingLooks.COMPUTER)
                .drops(Drops.NONE)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.COMPUTER,
                        block.caseModel(), DEVICE_FIT, COMPUTER_LAMPS))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(shelf, machine.era()));
    }

    /*
     * Every block the Personal Computer's entity serves: the PCs of every era, the Workstation Computers, whose role is
     * the PC's, and Quince's computers.
     */
    private static BlockEntry<?>[] personalComputers() {
        final List<BlockEntry<?>> out = new ArrayList<>(List.of(PERSONAL_COMPUTER, HIGH_PERFORMANCE_PERSONAL_COMPUTER,
                AESTHETIC_PERSONAL_COMPUTER, VINTAGE_PERSONAL_COMPUTER, LEGACY_PERSONAL_COMPUTER,
                TRANSITION_PERSONAL_COMPUTER, ADVANCED_PERSONAL_COMPUTER, ADVANCED_HIGH_PERFORMANCE_PERSONAL_COMPUTER,
                ADVANCED_AESTHETIC_PERSONAL_COMPUTER, EXA_PERSONAL_COMPUTER, EXA_HIGH_PERFORMANCE_PERSONAL_COMPUTER,
                EXA_AESTHETIC_PERSONAL_COMPUTER, VINTAGE_WORKSTATION_COMPUTER, LEGACY_WORKSTATION_COMPUTER,
                TRANSITION_WORKSTATION_COMPUTER, WORKSTATION_COMPUTER, ADVANCED_WORKSTATION_COMPUTER,
                EXA_WORKSTATION_COMPUTER, SUN_SPARKSTATION_1, SUN_SPARKSTATION_5, SUN_SPARKSTATION_20, SUN_ULTRA_1,
                SUN_ULTRA_60, SUN_BLADE_1000, PAKARD_ZX6000, RUSSET_128K, RUSSET_POWER_G4, QRUSSET_WHITE,
                TRANSITION_RUSSET_PRO, QRUSSET_SLIM, RUSSET_PRO, RUSSET_STUDIO));
        out.addAll(QRUSSET_G3);
        out.addAll(QRUSSET_COLOURS);
        return out.toArray(BlockEntry<?>[]::new);
    }

    private static BlockBuilder<CraftingComputerBlock> craftingComputer(final String id, final Era era,
                                                                        final CaseStyle style) {
        OwnComputers.computer(id, CraftingComputerBlockEntity.computer(era, style));
        return computer(id, era, style, Shelf.CRAFTING_COMPUTERS,
                properties -> new CraftingComputerBlock(properties, era, style));
    }

    private static BlockBuilder<ClusterManagementComputerBlock> clusterManagementComputer(
            final String id, final Era era, final CaseStyle style) {
        OwnComputers.computer(id, ClusterManagementComputerBlockEntity.computer(era, style));
        return computer(id, era, style, Shelf.CLUSTER_MANAGEMENT_COMPUTERS,
                properties -> new ClusterManagementComputerBlock(properties, era, style));
    }

    /**
     * A small computer, whose case its block entity draws: the block shows nothing but the particles a break scatters,
     * and without noOcclusion the full cube would block its own light and cull the faces of its neighbours. Its item
     * shows the same case, switched off. Broken, it gives itself back whole with its parts inside, so its block has no
     * loot of its own.
     */
    private static <B extends Block & IComputerCase> BlockBuilder<B> computer(
            final String id, final Era era, final CaseStyle style, final Shelf shelf,
            final Function<BlockBehaviour.Properties, B> factory) {
        return computer(id, era, style.caseName(era), shelf, factory);
    }

    /* A small computer whose break scatters the particles of the case {@code particleCase}. */
    private static <B extends Block & IComputerCase> BlockBuilder<B> computer(
            final String id, final Era era, final String particleCase, final Shelf shelf,
            final Function<BlockBehaviour.Properties, B> factory) {
        return CONTENT.block(id, factory)
                .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(2.0F).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body",
                        "block/computer/" + particleCase + "_particle")))
                .geo(ComputingLooks.COMPUTER)
                .drops(Drops.NONE)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.COMPUTER,
                        block.caseModel(), DEVICE_FIT, COMPUTER_LAMPS))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(shelf, era));
    }

    private static BlockBuilder<PatternEncoderBlock> encoder(final String id, final MapColor color,
                                                             final Era era) {
        /*
         * The body is drawn by the block entity: without noOcclusion a full cube would block its own light and cull
         * the faces of its neighbours.
         */
        return CONTENT.block(id, properties -> new PatternEncoderBlock(properties, era))
                .properties(properties -> properties.mapColor(color).strength(1.5F).sound(SoundType.METAL)
                        .noOcclusion())
                .look(ENCODER_BODY).geo(ComputingLooks.PATTERN_ENCODER)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.PATTERN_ENCODER,
                        id, DEVICE_FIT, DEVICE_LAMPS))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(Shelf.PERIPHERALS, era));
    }

    /**
     * A printer, whose body its block entity draws: the block shows nothing but the particles a break scatters, and
     * without noOcclusion the full cube would block its own light and cull the faces of its neighbours. Its item
     * shows the printer at rest, its lamps dark and no page coming out.
     */
    /* A 3D printer of {@code model}, drawn by its block entity, its item the printer as it comes, at rest. */
    private static BlockBuilder<Printer3DBlock> printer3d(final Printer3DModel model) {
        final String id = model.id();
        return CONTENT.block(id, properties -> new Printer3DBlock(properties, model))
                .properties(properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(1.5F)
                        .sound(SoundType.METAL).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body", "block/" + id + "_particle")))
                .geo(ComputingLooks.PRINTER_3D)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.PRINTER_3D,
                        ComputingLooks.printer3d(model), DEVICE_FIT, List.of("item_", "lamp_")))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(Shelf.PERIPHERALS, model.era()));
    }

    private static BlockBuilder<PrinterBlock> printer(final String id, final MapColor color, final Era era) {
        return CONTENT.block(id, properties -> new PrinterBlock(properties, era))
                .properties(properties -> properties.mapColor(color).strength(1.5F).sound(SoundType.METAL)
                        .noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body", "block/" + id + "_particle")))
                .geo(ComputingLooks.PRINTER)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.PRINTER, id,
                        DEVICE_FIT, PRINTER_AT_REST))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(Shelf.PERIPHERALS, era));
    }

    /**
     * A drive, whose body its block entity draws: the block shows nothing but the particles a break scatters, and
     * without noOcclusion the full cube would block its own light and cull the faces of its neighbours.
     */
    private static BlockBuilder<MediaReaderBlock> drive(final String id, final MediaDriveType type,
                                                        final MapColor color) {
        return CONTENT.block(id, properties -> new MediaReaderBlock(type, properties))
                .properties(properties -> properties.mapColor(color).strength(1.5F).sound(SoundType.METAL)
                        .noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body", "block/" + id + "_particle")))
                .geo(ComputingLooks.MEDIA_DRIVE)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.MEDIA_DRIVE, id,
                        DEVICE_FIT, DEVICE_LAMPS))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(Shelf.PERIPHERALS, type.era()));
    }

    /*
     * A Redstone Interface, whose sensor its block entity draws: the block shows nothing but the particles a break
     * scatters, taken from its atlas. Like an observer it carries no signal through itself, or the wire it powers
     * would power it back and light whatever stands beside it.
     */
    private static BlockBuilder<RedstoneInterfaceBlock> redstoneInterface(final String id, final Era era) {
        final String model = ComputingLooks.redstoneInterface(era);
        return CONTENT.block(id, properties -> new RedstoneInterfaceBlock(properties, era))
                .properties(properties -> properties.mapColor(MapColor.COLOR_RED).strength(1.0F)
                        .sound(SoundType.METAL).noOcclusion().isRedstoneConductor((state, level, pos) -> false))
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body",
                        "block/redstone/" + model + "_particle")))
                .geo(ComputingLooks.REDSTONE_INTERFACE)
                .item((block, properties) -> new CabinetBlockItem(block, properties,
                        ComputingLooks.REDSTONE_INTERFACE, model, DEVICE_FIT, REDSTONE_INTERFACE_LIT))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(Shelf.PERIPHERALS, era));
    }

    /** An MF PowerGuard of {@code era}: one model drawn by its block entity, its lamps dark on its item. */
    private static BlockBuilder<UpsBlock> ups(final String id, final Era era) {
        final String model = ComputingLooks.ups(era);
        return CONTENT.block(id, properties -> new UpsBlock(properties, era))
                .properties(properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(1.5F)
                        .sound(SoundType.METAL).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body", "block/ups/" + model + "_particle")))
                .geo(ComputingLooks.UPS)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.UPS, model,
                        DEVICE_FIT, UPS_LAMPS))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(Shelf.PERIPHERALS, era));
    }

    /**
     * An access point of {@code era}: drawn by its block entity, its item the desk one or, for one that is fixed, the one
     * on a wall, which shows its front; the item's lamps dark and its hookups away.
     */
    private static BlockBuilder<AccessPointBlock> accessPoint(final String id, final Era era, final boolean mounted) {
        final String model = ComputingLooks.accessPoint(era, mounted ? AccessPointMount.WALL : AccessPointMount.DESK);
        final String particle = "block/wireless/" + ComputingLooks.accessPoint(era, AccessPointMount.DESK)
                + "_particle";
        return CONTENT.block(id, properties -> new AccessPointBlock(properties, era, mounted))
                .properties(properties -> properties.mapColor(mounted ? MapColor.SNOW : MapColor.COLOR_BLACK)
                        .strength(0.5F).sound(SoundType.METAL).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body", particle)))
                .geo(ComputingLooks.ACCESS_POINT)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.ACCESS_POINT,
                        model, DEVICE_FIT, mounted ? List.of() : ComputingLooks.accessPointAtRest()))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(Shelf.NETWORK, era));
    }

    /**
     * A speaker: its grille in front, its sockets behind, set down facing whoever places it. Its model, written by
     * hand as {@code block/speaker/<id>}, carries its power light, lit in the {@code _on} model while its computer
     * runs.
     */
    private static BlockBuilder<SpeakerBlock> speaker(final String id, final Era era, final MapColor color) {
        return CONTENT.block(id, properties -> new SpeakerBlock(properties, era))
                .properties(properties -> properties.mapColor(color).strength(1.0F).sound(SoundType.METAL))
                .look(IBlockLook.facingByState(state -> new IBlockModel.Handmade(
                        "speaker/" + id + (state.getValue(SpeakerBlock.LIT) ? "_on" : ""))))
                .item().itemLook(IItemLook.parent("block/speaker/" + id)).tab(shelf(Shelf.PERIPHERALS, era));
    }

    /** A subwoofer: its bass port in front, its driver on the sides, set down facing whoever places it. */
    private static BlockBuilder<SubwooferBlock> subwoofer(final String id, final Era era,
                                                          final String textures) {
        return CONTENT.block(id, SubwooferBlock::new)
                .properties(properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(1.0F)
                        .sound(SoundType.METAL))
                .look(IBlockLook.facing(speakerFaces(id, textures)))
                .item().tab(shelf(Shelf.PERIPHERALS, era));
    }

    /* A speaker cabinet's faces: the front, the back, the top, and one texture for the sides and the bottom. */
    private static IBlockModel speakerFaces(final String id, final String textures) {
        final String face = "block/" + textures + "_";
        return new IBlockModel.SixFaces(id, face + "top", face + "top", face + "front", face + "back", face + "side",
                face + "side", face + "side");
    }

    /** The gateway's box: the modem socket on the front, the cable socket behind, louvres and hatches. */
    private static IBlockModel gateway(final String name, final String front) {
        return new IBlockModel.SixFaces(name, "block/network_gateway_top", "block/network_gateway_top", front,
                "block/network_gateway_back", "block/network_gateway_side", "block/network_gateway_side",
                "block/network_gateway_side");
    }

    private static BlockBuilder<ServerRackBlock> serverRack(final String id, final Era era) {
        return rack(id, era, properties -> new ServerRackBlock(properties, era));
    }

    private static BlockBuilder<SupercomputerRackBlock> supercomputerRack(final String id, final Era era) {
        return rack(id, era, properties -> new SupercomputerRackBlock(properties, era));
    }

    private static BlockBuilder<AiRackBlock> aiRack(final String id, final Era era) {
        return rack(id, era, properties -> new AiRackBlock(properties, era));
    }

    /* A Floor Server: the block shows only its particles, its block entity draws it, its item carries its server. */
    private static BlockBuilder<FloorServerBlock> floorServer(final FloorServer model,
                                                              final ItemEntry<ServerItem> machine) {
        final String id = model.model();
        return CONTENT.block(id, properties -> new FloorServerBlock(properties, model, machine))
                .properties(ComputingModule::rackProperties).look(FLOOR_SERVER_BODY)
                .geo(ComputingLooks.FLOOR_SERVER)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.FLOOR_SERVER, id,
                        FLOOR_SERVER_FIT, List.of()))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.SERVER_RACK, model.era()));
    }

    /*
     * The server a Floor Server holds, of its chassis, with its era's icon: shown beside its Floor Server, as every
     * item is, though it is made only in it.
     */
    private static ItemBuilder<ServerItem> floorServerMachine(final FloorServer model, final String icon) {
        final String id = model.model() + "_machine";
        OwnComputers.server(id, model.chassis());
        return CONTENT.item(id, ServerItem::new).look(IItemLook.parent("item/" + icon))
                .tab(shelf(Shelf.SERVER_RACK, model.era()));
    }

    private static <B extends Block> BlockBuilder<B> rack(final String id, final Era era,
                                                         final Function<BlockBehaviour.Properties, B> factory) {
        return CONTENT.block(id, factory).properties(ComputingModule::rackProperties).look(RACK_BODY)
                .geo(ComputingLooks.RACK)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.RACK, id, RACK_FIT,
                        RACK_FITTED))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tab(shelf(Shelf.SERVER_RACK, era));
    }

    /* A blank medium, shown before the installers of the era its format belongs to. */
    private static ItemBuilder<FormattedMediaItem> medium(final String id, final MediaFormat format,
                                                          final boolean writable) {
        return CONTENT.item(id, properties -> new FormattedMediaItem(properties, format, writable))
                .tab(shelf(Shelf.PROGRAMS, format.era()));
    }

    /*
     * A blank USB stick of {@code model}, shown before the installers of the era it was sold in: its body and plug in
     * three dimensions in a port, in the hand and on the ground, its flat icon in a slot.
     */
    private static ItemBuilder<FormattedMediaItem> stick(final String id, final UsbStick model) {
        return CONTENT.item(id, properties -> new FormattedMediaItem(properties, MediaFormat.USB, true, model))
                .look(IItemLook.HELD).tab(shelf(Shelf.PROGRAMS, model.era()));
    }

    /*
     * A bus's item, wearing the bus's own model, idle, as it sits on a cable; {@code era} is null for the parts of the
     * crafting cable that every era shares.
     */
    private static ItemBuilder<CablePartItem> bus(final String id, @Nullable final Era era,
                                                  final Supplier<? extends PartType<?>> type) {
        return CONTENT.item(id, properties -> new CablePartItem(properties, type))
                .look(IItemLook.parent(ComputingParts.MODELS + id)).tab(shelf(Shelf.NETWORK, era));
    }

    /* A server case, shown with the servers of the chassis assembled in it. */
    private static ItemBuilder<ServerCaseItem> serverCase(final String id, final RackChassis chassis) {
        return CONTENT.item(id, ServerCaseItem::new).tab(shelf(Shelf.SERVER_RACK, chassis.era()));
    }

    private static ItemBuilder<ServerItem> server(final String id, final RackChassis chassis) {
        OwnComputers.server(id, chassis);
        return CONTENT.item(id, ServerItem::new).tab(shelf(Shelf.SERVER_RACK, chassis.era()));
    }

    /* A storage card, one to a stack: a controller carries its array's settings. */
    private static ItemBuilder<Item> storageCard(final String id, final StorageCardSpec spec) {
        return PartItems.card(id, spec, spec.era(), 1);
    }

    private static ItemBuilder<Item> craftingCard(final String id, final CraftingCardSpec spec) {
        return PartItems.card(id, spec, spec.era());
    }

    private static ItemBuilder<Item> clusterCard(final String id, final ClusterInterfaceCardSpec spec) {
        return PartItems.card(id, spec, spec.era(), CARD_STACK);
    }

    private static ItemBuilder<Item> anchorCard(final String id, final AnchorCardSpec spec) {
        return PartItems.card(id, spec, spec.era(), CARD_STACK);
    }

    private static ItemBuilder<Item> wanCard(final String id, final WanCardSpec spec) {
        return PartItems.card(id, spec, spec.era(), CARD_STACK);
    }

    private static ItemBuilder<Item> wifiCard(final String id, final WifiCardSpec spec) {
        return PartItems.card(id, spec, spec.era(), CARD_STACK);
    }

    /* A modem keeps the telephone number it was given, so each is one of its own and they do not stack. */
    private static ItemBuilder<Item> modemCard(final String id, final ModemCardSpec spec) {
        return PartItems.card(id, spec, spec.era(), 1);
    }

    private static ItemBuilder<RackUnitItem> rackUnit(final String id, final RackUnitItem.Kind kind,
                                                      final Era era) {
        return CONTENT.item(id, properties -> new RackUnitItem(properties, kind, era)).tab(shelf(Shelf.RACK_BAYS, era));
    }

    /* A tape, shelved with the rack units of its era beside the Tape Library that takes it. */
    private static ItemBuilder<TapeItem> tape(final String id, final TapeFormat format) {
        return CONTENT.item(id, properties -> new TapeItem(properties, format))
                .tab(shelf(Shelf.RACK_BAYS, format.era()));
    }

    /* A personal-use card, one for every era from the Legacy on, so shown with what every era shares. */
    private static ItemBuilder<Item> workshopCard(final WorkshopCard card) {
        return PartItems.card(card.id(), new WorkshopCardSpec(card, WORKSHOP_CARD_WATTS), null);
    }
}
