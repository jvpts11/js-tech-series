/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.registry.ComputingContent.CONTENT;
import static dev.jstech.computers.registry.ComputingContent.shelf;

import dev.jstech.computers.api.machine.OwnMainframeModule;
import dev.jstech.computers.blockentity.PowerModuleBlockEntity;
import dev.jstech.computers.item.CabinetBlockItem;
import dev.jstech.computers.mainframe.BroughtModuleBlockEntity;
import dev.jstech.computers.mainframe.ConsoleModuleBlockEntity;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModulePartBlock;
import dev.jstech.computers.mainframe.MainframeModulePartBlockEntity;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.mainframe.TapeModuleBlockEntity;
import dev.jstech.computers.plant.CoolingModuleBlockEntity;
import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.core.content.BlockBuilder;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.Drops;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.content.ModContent;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.MachineBlockEntity;
import dev.jstech.core.util.BlockEntityTickers;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * The Mainframe's modules (computers/docs/design/computers.md): each of the eight kinds in each Mainframe style its
 * own block, drawn by its block entity as the module of its style, set against a Mainframe's side or the module before
 * it; the cabinet each style's modules are built on, the module port's connector and the Console Module's keyboard.
 */
public final class MainframeModules {

    /* A body its block entity draws: its blocks show only the particles a break scatters, as the cabinet's do. */
    private static final IBlockLook BODY =
            IBlockLook.fixed(new IBlockModel.ParticleOnly("mainframe_module", "block/mainframe_particle"));
    /*
     * How a module sits in an item slot: two blocks tall and deep, its model x -0.5..0.5, y 0..2, z -0.5..1.5 round its
     * origin, so its middle moves by this much.
     */
    private static final CabinetBlockItem.Fit FIT = new CabinetBlockItem.Fit(32.0F, 0.0F, -1.0F, -0.5F);
    /* What a module shows in the world only when it holds it or lights it: its slot shows the module as it comes. */
    private static final List<String> FITTED = List.of("disk_", "slot_lamp_", "jumper_", "lamps", "usb_stick",
            "bay1_disc", "bay2_disc");
    /** The three blocks of every module round its origin. */
    public static final BlockEntry<MainframeModulePartBlock> PART = CONTENT.block("mainframe_module_part",
                    MainframeModulePartBlock::new).properties(MainframeModules::properties).named("Mainframe Module")
            .look(BODY).tag(BlockTags.MINEABLE_WITH_PICKAXE).register();
    /** What every module's part has: the origin it belongs to. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MainframeModulePartBlockEntity>> PART_BE =
            CONTENT.blockEntity("mainframe_module_part", MainframeModulePartBlockEntity::new, PART);
    /** Every module's block, by kind, in the order of the styles. */
    public static final Map<MainframeModuleKind, List<BlockEntry<MainframeModuleBlock>>> BLOCKS = blocks();
    /** The modules that hold parts the player puts in: the Storage, Card Expansion and Memory Expansion Modules. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PartsModuleBlockEntity>> PARTS_BE =
            CONTENT.blockEntity("mainframe_parts_module", PartsModuleBlockEntity::new,
                    of(kind -> kind == MainframeModuleKind.STORAGE || kind == MainframeModuleKind.CARD_EXPANSION
                            || kind == MainframeModuleKind.MEMORY_EXPANSION));
    /** The Tape Library Modules. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TapeModuleBlockEntity>> TAPE_BE =
            CONTENT.blockEntity("mainframe_tape_module", TapeModuleBlockEntity::new,
                    of(kind -> kind == MainframeModuleKind.TAPE_LIBRARY));
    /** The Power Modules, each a UPS for its Mainframe. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerModuleBlockEntity>> POWER_BE =
            CONTENT.blockEntity("mainframe_power_module", PowerModuleBlockEntity::new,
                    of(kind -> kind == MainframeModuleKind.POWER));
    /** The I/O Modules. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IoModuleBlockEntity>> IO_BE =
            CONTENT.blockEntity("mainframe_io_module", IoModuleBlockEntity::new,
                    of(kind -> kind == MainframeModuleKind.IO));
    /** The Console Modules. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConsoleModuleBlockEntity>> CONSOLE_BE =
            CONTENT.blockEntity("mainframe_console_module", ConsoleModuleBlockEntity::new,
                    of(kind -> kind == MainframeModuleKind.CONSOLE));
    /** The Cooling Modules, coolant distribution units of the Advanced and the Exa. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolingModuleBlockEntity>> COOLING_BE =
            CONTENT.blockEntity("mainframe_cooling_module", CoolingModuleBlockEntity::new,
                    of(kind -> kind == MainframeModuleKind.COOLING));
    /** The modules other mods bring, whose blocks join it once they are registered. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BroughtModuleBlockEntity>> BROUGHT_BE =
            CONTENT.blockEntity("mainframe_brought_module", BroughtModuleBlockEntity::new);
    /** The connector behind every module port, which a Module Cabinet is built round. */
    public static final ItemEntry<Item> CONNECTOR = CONTENT.item("mainframe_module_connector", Item::new)
            .tab(shelf(Shelf.MAINFRAMES, HardwareEra.VINTAGE)).named("Mainframe Module Connector").register();
    /** The keyboard in a Console Module's drawer. */
    public static final ItemEntry<Item> CONSOLE_KEYBOARD = CONTENT.item("console_keyboard", Item::new)
            .tab(shelf(Shelf.MAINFRAMES, HardwareEra.VINTAGE)).named("Console Keyboard").register();
    /** Each style's Module Cabinet, the frame its modules are built on, its front the Mainframe's own bezel. */
    public static final Map<MainframeStyle, ItemEntry<Item>> CABINETS = cabinets();
    /* The block entity each kind of module has. */
    private static final Map<MainframeModuleKind, BlockEntityType.BlockEntitySupplier<BlockEntity>> ENTITIES =
            new EnumMap<>(Map.<MainframeModuleKind, BlockEntityType.BlockEntitySupplier<BlockEntity>>of(
                    MainframeModuleKind.BROUGHT, BroughtModuleBlockEntity::new,
                    MainframeModuleKind.STORAGE, PartsModuleBlockEntity::new,
                    MainframeModuleKind.CARD_EXPANSION, PartsModuleBlockEntity::new,
                    MainframeModuleKind.MEMORY_EXPANSION, PartsModuleBlockEntity::new,
                    MainframeModuleKind.TAPE_LIBRARY, TapeModuleBlockEntity::new,
                    MainframeModuleKind.POWER, PowerModuleBlockEntity::new,
                    MainframeModuleKind.IO, IoModuleBlockEntity::new,
                    MainframeModuleKind.CONSOLE, ConsoleModuleBlockEntity::new,
                    MainframeModuleKind.COOLING, CoolingModuleBlockEntity::new));
    /* What ticks each kind of module on the server, for the type asked; one that only holds parts has none. */
    private static final Map<MainframeModuleKind, Function<BlockEntityType<?>, BlockEntityTicker<?>>> TICKERS =
            new EnumMap<>(Map.<MainframeModuleKind, Function<BlockEntityType<?>, BlockEntityTicker<?>>>of(
                    MainframeModuleKind.BROUGHT,
                    type -> BlockEntityTickers.create(type, BROUGHT_BE.get(), BroughtModuleBlockEntity::serverTick),
                    MainframeModuleKind.TAPE_LIBRARY,
                    type -> BlockEntityTickers.create(type, TAPE_BE.get(), TapeModuleBlockEntity::serverTick),
                    MainframeModuleKind.POWER,
                    type -> BlockEntityTickers.create(type, POWER_BE.get(), PowerModuleBlockEntity::serverTick),
                    MainframeModuleKind.CONSOLE,
                    type -> BlockEntityTickers.create(type, CONSOLE_BE.get(), ConsoleModuleBlockEntity::serverTick),
                    MainframeModuleKind.COOLING,
                    type -> BlockEntityTickers.create(type, COOLING_BE.get(), MachineBlockEntity::serverTick)));

    private MainframeModules() {
    }

    public static void init() {
        // Referencing the class runs the declarations above.
    }

    /** The parts the modules are built of: the connector, the console's keyboard and every style's Module Cabinet. */
    public static List<ItemLike> parts() {
        final List<ItemLike> parts = new ArrayList<>(List.of(CONNECTOR.get(), CONSOLE_KEYBOARD.get()));
        for (final ItemEntry<Item> cabinet : CABINETS.values()) {
            parts.add(cabinet.get());
        }
        return parts;
    }

    /** The block entity a module of {@code kind} has. */
    @Nullable
    public static BlockEntity newEntity(final MainframeModuleKind kind, final BlockPos pos, final BlockState state) {
        final BlockEntityType.BlockEntitySupplier<BlockEntity> entity = ENTITIES.get(kind);
        return entity == null ? null : entity.create(pos, state);
    }

    /** What ticks a module of {@code kind} on the server, or none for one that only holds what it is given. */
    @Nullable
    @SuppressWarnings("unchecked")
    public static <T extends BlockEntity> BlockEntityTicker<T> ticker(final MainframeModuleKind kind,
                                                                      final BlockEntityType<T> type) {
        final Function<BlockEntityType<?>, BlockEntityTicker<?>> ticker = TICKERS.get(kind);
        // The ticker is made for the very type asked, so it ticks that type's entities.
        return ticker == null ? null : (BlockEntityTicker<T>) ticker.apply(type);
    }

    /** The block of the module of {@code kind} in {@code style}, or none when that kind is not made in it. */
    @Nullable
    public static MainframeModuleBlock block(final MainframeModuleKind kind, final MainframeStyle style) {
        for (final BlockEntry<MainframeModuleBlock> entry : BLOCKS.get(kind)) {
            if (entry.get().style() == style) {
                return entry.get();
            }
        }
        return null;
    }

    /* Every kind's blocks, each kind in every style it is made in. */
    private static Map<MainframeModuleKind, List<BlockEntry<MainframeModuleBlock>>> blocks() {
        final Map<MainframeModuleKind, List<BlockEntry<MainframeModuleBlock>>> out =
                new EnumMap<>(MainframeModuleKind.class);
        for (final MainframeModuleKind kind : MainframeModuleKind.values()) {
            final List<BlockEntry<MainframeModuleBlock>> blocks = new ArrayList<>();
            for (final MainframeStyle style : MainframeStyle.values()) {
                if (kind.comesIn(style)) {
                    blocks.add(module(kind, style));
                }
            }
            out.put(kind, List.copyOf(blocks));
        }
        return out;
    }

    /* The module of {@code kind} in {@code style}: "Hyperdome 2 Card Expansion Module". */
    private static BlockEntry<MainframeModuleBlock> module(final MainframeModuleKind kind, final MainframeStyle style) {
        final String id = kind.id(style);
        return CONTENT.block(id, properties -> new MainframeModuleBlock(properties, style, kind))
                .properties(MainframeModules::properties).look(BODY)
                .geo(ComputingLooks.MAINFRAME_MODULE)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.MAINFRAME_MODULE,
                        id, FIT, FITTED))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .tab(shelf(Shelf.MAINFRAMES, style.era()))
                .named(kind.name(style))
                .register();
    }

    /**
     * Starts the block {@code id} of another mod's module in {@code content}, built, drawn and docked as this mod's
     * own; its mod names it and shelves it.
     */
    public static BlockBuilder<MainframeModuleBlock> declared(final ModContent content, final String id,
                                                              final OwnMainframeModule own) {
        return content.block(id, properties -> new MainframeModuleBlock(properties, own))
                .properties(MainframeModules::properties)
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body",
                        ComputingLooks.particleOf("mainframe", ""))))
                .geo(ComputingLooks.MAINFRAME_MODULE)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.MAINFRAME_MODULE,
                        own.model().toString(), FIT, FITTED))
                .itemLook(IItemLook.DRAWN_BY_ENTITY).drops(Drops.NONE).tag(BlockTags.MINEABLE_WITH_PICKAXE);
    }

    /* The blocks of every kind {@code which} picks, for the block entity they share. */
    @SuppressWarnings("unchecked")
    private static BlockEntry<MainframeModuleBlock>[] of(final Predicate<MainframeModuleKind> which) {
        return Arrays.stream(MainframeModuleKind.values()).filter(which).flatMap(kind -> BLOCKS.get(kind).stream())
                .toArray(BlockEntry[]::new);
    }

    /* Each style's Module Cabinet: "Hyperdome 2 Module Cabinet". */
    private static Map<MainframeStyle, ItemEntry<Item>> cabinets() {
        final Map<MainframeStyle, ItemEntry<Item>> out = new EnumMap<>(MainframeStyle.class);
        for (final MainframeStyle style : MainframeStyle.values()) {
            out.put(style, CONTENT.item(style.path() + "_module_cabinet", Item::new)
                    .tab(shelf(Shelf.MAINFRAMES, style.era())).named(style.label() + " Module Cabinet").register());
        }
        return out;
    }

    private static BlockBehaviour.Properties properties(final BlockBehaviour.Properties properties) {
        return properties.mapColor(MapColor.COLOR_GRAY).strength(3.5F).sound(SoundType.METAL).noOcclusion()
                .requiresCorrectToolForDrops();
    }
}
