/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import dev.jstech.computers.integration.ae2.Ae2Computers;
import dev.jstech.computers.integration.create.CreateComputers;
import dev.jstech.computers.integration.create.LogisticsUplinkBlock;
import dev.jstech.computers.integration.create.LogisticsUplinkBlockEntity;
import dev.jstech.computers.integration.create.PortableComputationalInterfaceBlock;
import dev.jstech.computers.integration.create.PortableComputationalInterfaceBlockEntity;
import dev.jstech.computers.integration.create.StationMonitorBlock;
import dev.jstech.computers.integration.create.StationMonitorBlockEntity;
import dev.jstech.computers.integration.refined.RefinedComputers;
import dev.jstech.computers.registry.ComputingContent;
import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.core.content.BlockBuilder;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ModContent;
import dev.jstech.core.integration.create.CreateIntegration;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.optional.OptionalMod;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.data.loading.DatagenModLoader;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * J's Computers' blocks for other mods (computers/docs/design/implementation.md, "Create", "AE2", "Refined
 * Storage"): each exists only with its mod installed, as a block of that mod would, and is shown in the creative tab
 * and in JEI, made and working only then. A world that had them and is opened without their mod loses them, as it
 * loses the mod's own blocks. The data generator declares them all, with their mods or without, so their models,
 * names and recipes are written once for every game. All of them are made from the Vintage era on, one block each,
 * with no era of their own.
 *
 * <p>Each holder below is null where its block is not registered, and everything that reaches one asks first.
 */
public final class IntegrationBlocks {

    private static final ModContent CONTENT = ComputingContent.CONTENT;
    /* The faces every integration block's model shares. */
    private static final String CASING = "block/chain/machine/machine_casing";
    private static final String TEXTURES = "block/integration/";
    /* Which of the mods these blocks are for are here, or the data generator declaring every block. */
    private static final boolean CREATE = present(CreateIntegration.MOD);
    private static final boolean AE2 = present(Ae2Computers.MOD);
    private static final boolean REFINED = present(RefinedComputers.MOD);

    @Nullable
    public static final BlockEntry<Block> ROTATIONAL_INTERFACE = !CREATE ? null : kinetic("rotational_interface",
            CreateComputers::rotationalInterfaceBlock, "rotational_interface_front").named("Rotational Interface")
            .register();
    @Nullable
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockEntity>> ROTATIONAL_INTERFACE_BE =
            !CREATE ? null : CONTENT.blockEntity("rotational_interface", CreateComputers::rotationalInterface,
                    ROTATIONAL_INTERFACE);

    @Nullable
    public static final BlockEntry<Block> ROTATIONAL_SCANNER = !CREATE ? null : kinetic("rotational_scanner",
            CreateComputers::rotationalScannerBlock, "rotational_scanner_front").named("Rotational Scanner")
            .register();
    @Nullable
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockEntity>> ROTATIONAL_SCANNER_BE =
            !CREATE ? null : CONTENT.blockEntity("rotational_scanner", CreateComputers::rotationalScanner,
                    ROTATIONAL_SCANNER);

    /*
     * The Station Monitor: Create's Train Station's shape, a planked base under a narrower body of its railway casing,
     * its model drawing Create's own textures with J's Computers' parts laid over them.
     */
    @Nullable
    public static final BlockEntry<StationMonitorBlock> STATION_MONITOR = !CREATE ? null : CONTENT.block(
                    "station_monitor", StationMonitorBlock::new)
            .properties(properties -> properties.mapColor(MapColor.WOOD).strength(1.5F).sound(SoundType.WOOD)
                    .noOcclusion())
            .named("Station Monitor")
            .look(IBlockLook.facing(new IBlockModel.Handmade("station_monitor")))
            .item()
            .tab(ComputingContent.shelf(Shelf.INTEGRATIONS, HardwareEra.VINTAGE))
            .withMod(CreateIntegration.MOD.modid())
            .register();
    @Nullable
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StationMonitorBlockEntity>>
            STATION_MONITOR_BE = !CREATE ? null : CONTENT.blockEntity("station_monitor",
                    StationMonitorBlockEntity::new, STATION_MONITOR);

    /*
     * The Portable Computational Interface: Create's andesite casing, J's Computers' mouth on its face and port on its
     * back laid over it; a model a way it faces, its connector drawn by its renderer.
     */
    @Nullable
    public static final BlockEntry<PortableComputationalInterfaceBlock> PCI = !CREATE ? null : CONTENT.block(
                    "portable_computational_interface", PortableComputationalInterfaceBlock::new)
            .properties(properties -> properties.mapColor(MapColor.STONE).strength(1.5F).sound(SoundType.WOOD))
            .named("Portable Computational Interface")
            .look(IBlockLook.byState(state -> new IBlockModel.Handmade("portable_computational_interface_"
                    + state.getValue(BlockStateProperties.FACING).getSerializedName())))
            .item()
            .itemLook(facingNorth("portable_computational_interface"))
            .tab(ComputingContent.shelf(Shelf.INTEGRATIONS, HardwareEra.VINTAGE))
            .withMod(CreateIntegration.MOD.modid())
            .register();
    @Nullable
    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<PortableComputationalInterfaceBlockEntity>> PCI_BE = !CREATE ? null : CONTENT.blockEntity(
                    "portable_computational_interface", PortableComputationalInterfaceBlockEntity::new, PCI);

    /* The Logistics Uplink: J's Computers' casing, its item face for a Create Packager, its data port behind. */
    @Nullable
    public static final BlockEntry<LogisticsUplinkBlock> LOGISTICS_UPLINK = !CREATE ? null : CONTENT.block(
                    "logistics_uplink", LogisticsUplinkBlock::new)
            .properties(properties -> properties.mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.METAL))
            .named("Logistics Uplink")
            .look(IBlockLook.byState(state -> facing("logistics_uplink", state, TEXTURES + "logistics_uplink_front",
                    TEXTURES + "logistics_uplink_side", TEXTURES + "logistics_uplink_back")))
            .item()
            .itemLook(facingNorth("logistics_uplink"))
            .tab(ComputingContent.shelf(Shelf.INTEGRATIONS, HardwareEra.VINTAGE))
            .withMod(CreateIntegration.MOD.modid())
            .register();
    @Nullable
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LogisticsUplinkBlockEntity>>
            LOGISTICS_UPLINK_BE = !CREATE ? null : CONTENT.blockEntity("logistics_uplink",
                    LogisticsUplinkBlockEntity::new, LOGISTICS_UPLINK);

    /* The ME and Refined Computational Interfaces: one block entity for both, its adapter chosen by the block. */
    @Nullable
    public static final BlockEntry<NetworkBridgeBlock> ME_INTERFACE = !AE2 ? null : bridge(
            "me_computational_interface", NetworkBridgeBlockEntity.Kind.ME, "me_interface_front")
            .named("ME Computational Interface").withMod(Ae2Computers.MOD.modid()).register();
    @Nullable
    public static final BlockEntry<NetworkBridgeBlock> REFINED_INTERFACE = !REFINED ? null : bridge(
            "refined_computational_interface", NetworkBridgeBlockEntity.Kind.REFINED, "refined_interface_front")
            .named("Refined Computational Interface").withMod(RefinedComputers.MOD.modid()).register();
    @Nullable
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NetworkBridgeBlockEntity>> BRIDGE_BE =
            !AE2 && !REFINED ? null : bridges();

    /* What each block there is needs to be shown and to work: Create for Create's blocks, AE2, Refined Storage. */
    private static final List<Needs> NEEDS = Stream.of(
                    new Needs(ROTATIONAL_INTERFACE, CreateComputers::on),
                    new Needs(ROTATIONAL_SCANNER, CreateComputers::on),
                    new Needs(STATION_MONITOR, CreateComputers::on),
                    new Needs(PCI, CreateComputers::on),
                    new Needs(LOGISTICS_UPLINK, CreateComputers::on),
                    new Needs(ME_INTERFACE, Ae2Computers::on),
                    new Needs(REFINED_INTERFACE, RefinedComputers::on))
            .filter(needs -> needs.block() != null).toList();

    private IntegrationBlocks() {
    }

    /* Whether a block for {@code mod} is declared: with the mod installed, or by the data generator for every game. */
    private static boolean present(final OptionalMod mod) {
        return mod.isLoaded() || DatagenModLoader.isRunningDataGen();
    }

    /* The one block entity of the computational interfaces there are. */
    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<NetworkBridgeBlockEntity>> bridges() {
        return CONTENT.blockEntity("computational_interface", NetworkBridgeBlockEntity::new,
                Stream.of(ME_INTERFACE, REFINED_INTERFACE).filter(Objects::nonNull).toArray(DeferredBlock[]::new));
    }

    /** Declares the blocks, from the mod's constructor, before its content is handed to the game. */
    public static void declare() {
        // Loading the class declares them; this names the moment it happens.
    }

    /**
     * Whether {@code item} is shown in the creative tab and in JEI: anything but an integration block whose mod is
     * not installed.
     */
    public static boolean shown(final Item item) {
        for (final Needs needs : NEEDS) {
            if (needs.block().get().asItem() == item) {
                return needs.mod().getAsBoolean();
            }
        }
        return true;
    }

    /** The items of the integration blocks whose mod is not installed: what JEI is told to hide. */
    public static List<Item> hidden() {
        return NEEDS.stream().filter(needs -> !needs.mod().getAsBoolean())
                .map(needs -> needs.block().get().asItem()).toList();
    }

    /*
     * A block that is Create's kinetic kind with Create, made by {@code make}: its shaft out of the face it faces, its
     * peripheral port on the face opposite, its front on the face clockwise of the shaft's, or on the north for a
     * shaft up or down; a model for each way it faces. Named and registered where it is declared.
     */
    private static BlockBuilder<Block> kinetic(final String id, final Function<BlockBehaviour.Properties, Block> make,
                                               final String front) {
        return CONTENT.block(id, make)
                .properties(properties -> properties.mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.METAL))
                .look(IBlockLook.byState(state -> facing(id, state, TEXTURES + "shaft_face", TEXTURES + front,
                        TEXTURES + "peripheral_port")))
                .item()
                // Its shaft to the west, so its front, clockwise of the shaft, is the face an item shows.
                .itemLook(IItemLook.parent(CONTENT.modid() + ":block/" + id + "_west"))
                .tab(ComputingContent.shelf(Shelf.INTEGRATIONS, HardwareEra.VINTAGE))
                .withMod(CreateIntegration.MOD.modid());
    }

    /*
     * A network bridge joining {@code kind}'s network: {@code face} where that network's cable meets it, our data port
     * on the face opposite, the casing with its lamps on the four others; a model for each way it faces. Named and
     * registered where it is declared.
     */
    private static BlockBuilder<NetworkBridgeBlock> bridge(final String id, final NetworkBridgeBlockEntity.Kind kind,
                                                           final String face) {
        return CONTENT.block(id, properties -> new NetworkBridgeBlock(properties, kind))
                .properties(properties -> properties.mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.METAL))
                .look(IBlockLook.byState(state -> sides(id, state, TEXTURES + face, TEXTURES + "data_port",
                        TEXTURES + "interface_side")))
                .item()
                .itemLook(facingNorth(id))
                .tab(ComputingContent.shelf(Shelf.INTEGRATIONS, HardwareEra.VINTAGE));
    }

    /* An item drawn as its block facing north, the face an item shows. */
    private static IItemLook facingNorth(final String id) {
        return IItemLook.parent(CONTENT.modid() + ":block/" + id + "_north");
    }

    /*
     * The model of a block facing {@code state}'s way: {@code facing} on the face it faces, {@code back} on the face
     * opposite, {@code side} on the four others.
     */
    private static IBlockModel sides(final String id, final BlockState state, final String facing, final String back,
                                     final String side) {
        final Direction way = state.getValue(BlockStateProperties.FACING);
        final String[] faces = new String[Direction.values().length];
        for (final Direction face : Direction.values()) {
            faces[face.get3DDataValue()] = face == way ? facing : face == way.getOpposite() ? back : side;
        }
        return new IBlockModel.SixFaces(id + "_" + way.getSerializedName(), faces[Direction.DOWN.get3DDataValue()],
                faces[Direction.UP.get3DDataValue()], faces[Direction.NORTH.get3DDataValue()],
                faces[Direction.SOUTH.get3DDataValue()], faces[Direction.EAST.get3DDataValue()],
                faces[Direction.WEST.get3DDataValue()], side);
    }

    /*
     * The model of a block facing {@code state}'s way: {@code facing} on the face it faces, {@code back} on the face
     * opposite, {@code front} on the face clockwise of it (the north for up and down), the casing elsewhere.
     */
    static IBlockModel facing(final String id, final BlockState state, final String facing, final String front,
                              final String back) {
        final Direction way = state.getValue(BlockStateProperties.FACING);
        final Direction shown = way.getAxis() == Direction.Axis.Y ? Direction.NORTH : way.getClockWise();
        final String[] faces = new String[Direction.values().length];
        for (final Direction face : Direction.values()) {
            faces[face.get3DDataValue()] = face == way ? facing : face == way.getOpposite() ? back
                    : face == shown ? front : CASING;
        }
        return new IBlockModel.SixFaces(id + "_" + way.getSerializedName(), faces[Direction.DOWN.get3DDataValue()],
                faces[Direction.UP.get3DDataValue()], faces[Direction.NORTH.get3DDataValue()],
                faces[Direction.SOUTH.get3DDataValue()], faces[Direction.EAST.get3DDataValue()],
                faces[Direction.WEST.get3DDataValue()], CASING);
    }

    /** A block, and whether the mod it needs is there. */
    private record Needs(BlockEntry<? extends Block> block, BooleanSupplier mod) {
    }
}
