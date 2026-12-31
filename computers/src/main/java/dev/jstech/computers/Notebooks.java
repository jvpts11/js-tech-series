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

import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.block.NotebookChargerBlock;
import dev.jstech.computers.block.NotebookDock;
import dev.jstech.computers.block.NotebookDockBlock;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.blockentity.NotebookDockBlockEntity;
import dev.jstech.computers.item.CabinetBlockItem;
import dev.jstech.computers.item.FormworkCardItem;
import dev.jstech.computers.item.NotebookBatteryItem;
import dev.jstech.computers.item.NotebookItem;
import dev.jstech.computers.notebook.ChargerBrick;
import dev.jstech.computers.notebook.FormworkPort;
import dev.jstech.computers.notebook.NotebookCatalogue;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.computers.notebook.NotebookParts;
import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.computers.registry.OwnComputers;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.Drops;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The notebooks (computers/docs/design/computers.md), one block and its item for each of the catalogue's, all served by
 * one machine, and their batteries, one an era from the Vintage to the Exa.
 */
public final class Notebooks {

    /** Every notebook's block, in the catalogue's order; its item is the notebook. */
    public static final List<BlockEntry<NotebookBlock>> ALL = NotebookCatalogue.ALL.stream()
            .map(Notebooks::notebook).toList();
    /** The machine every notebook's block has. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NotebookBlockEntity>> NOTEBOOK_BE =
            CONTENT.blockEntity("notebook", NotebookBlockEntity::new, ALL.toArray(BlockEntry[]::new));
    /** The batteries, Vintage to Exa: one fits every notebook of its era. */
    public static final List<ItemEntry<NotebookBatteryItem>> BATTERIES = HardwareEra.SERIES.stream()
            .filter(era -> era.isAtMost(HardwareEra.EXA)).map(Notebooks::batteryOf).toList();
    /** The docks, one an era (the Port Replicator two), standing empty on a desk until a notebook is set on one. */
    public static final Map<NotebookDock, BlockEntry<NotebookDockBlock>> DOCKS = Arrays.stream(NotebookDock.values())
            .filter(dock -> dock != NotebookDock.NONE).collect(Collectors.toMap(dock -> dock, Notebooks::dockOf,
                    (a, b) -> a, () -> new EnumMap<>(NotebookDock.class)));
    /** What an empty dock has, to be drawn by. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NotebookDockBlockEntity>> DOCK_BE =
            CONTENT.blockEntity("notebook_dock", NotebookDockBlockEntity::new,
                    DOCKS.values().toArray(BlockEntry[]::new));
    /** The chargers, Vintage to Exa: a brick on the desk, a power line into its back, its cord to one notebook. */
    public static final List<BlockEntry<NotebookChargerBlock>> CHARGERS = HardwareEra.SERIES.stream()
            .filter(era -> era.isAtMost(HardwareEra.EXA)).map(Notebooks::chargerOf).toList();
    /** What every charger has: its store from the line and its cord. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NotebookChargerBlockEntity>> CHARGER_BE =
            CONTENT.blockEntity("notebook_charger", NotebookChargerBlockEntity::new,
                    CHARGERS.toArray(BlockEntry[]::new));
    /** The thin keyboard of a notebook's deck, a tablet's type cover too: a part every notebook is made with. */
    public static final ItemEntry<Item> KEYBOARD = CONTENT.item("notebook_keyboard", Item::new)
            .tab(shelf(Shelf.NOTEBOOKS, HardwareEra.VINTAGE))
            .named("Notebook Keyboard")
            .register();
    /** The Formwork's expansion cards, one for each port its bays take. */
    public static final Map<FormworkPort, ItemEntry<FormworkCardItem>> FORMWORK_CARDS = Arrays.stream(
            FormworkPort.values()).collect(Collectors.toMap(port -> port, Notebooks::formworkCardOf, (a, b) -> a,
                    () -> new EnumMap<>(FormworkPort.class)));
    /*
     * By era, Vintage to Exa, the Wi-Fi card a notebook whose Wi-Fi is a card comes with: its era's; the Vintage's
     * notebooks had none, and the Exa's Formwork takes the Advanced's.
     */
    private static final List<ItemEntry<Item>> WIFI_CARDS = List.of(ComputingModule.WIFI_CARD_LEGACY,
            ComputingModule.WIFI_CARD_LEGACY, ComputingModule.WIFI_CARD_TRANSITION, ComputingModule.WIFI_CARD_STANDARD,
            ComputingModule.WIFI_CARD_ADVANCED, ComputingModule.WIFI_CARD_ADVANCED);
    /* Each notebook's block by its notebook's id, paired by the catalogue's order, which ALL keeps. */
    private static final Map<String, BlockEntry<NotebookBlock>> BY_ID = IntStream.range(0, ALL.size()).boxed()
            .collect(Collectors.toUnmodifiableMap(i -> NotebookCatalogue.ALL.get(i).id(), ALL::get));

    private Notebooks() {
    }

    public static void init() {
        // Referencing the class runs the declarations above.
    }

    /** The block of {@code model}'s notebook. */
    public static NotebookBlock block(final NotebookModel model) {
        return BY_ID.get(model.id()).get();
    }

    /** The battery the notebooks of {@code era} take: its own era's, the Exa's after it. */
    public static Item battery(final Era era) {
        return BATTERIES.get(Math.min(HardwareEra.seriesLevel(era), BATTERIES.size() - 1)).get();
    }

    /** The Wi-Fi card a notebook of {@code era} whose Wi-Fi is a card comes with. */
    public static Item wifiCard(final Era era) {
        return WIFI_CARDS.get(Math.min(HardwareEra.seriesLevel(era), WIFI_CARDS.size() - 1)).get();
    }

    /** The Formwork's expansion card of {@code port}. */
    public static Item formworkCard(final FormworkPort port) {
        return FORMWORK_CARDS.get(port).get();
    }

    /** The block of {@code dock} standing empty; {@code dock} is one of the docks, not none. */
    public static NotebookDockBlock dockBlock(final NotebookDock dock) {
        return DOCKS.get(dock).get();
    }

    /*
     * A notebook: drawn by its machine, its block showing only its particles; its item the notebook, its icon in a
     * slot and its model in a hand, as its item model says. Broken, it is given back by its machine, never dropped.
     */
    private static BlockEntry<NotebookBlock> notebook(final NotebookModel model) {
        OwnComputers.computer(model.id(), NotebookParts.computer(model));
        return CONTENT.block(model.id(), properties -> new NotebookBlock(properties, model))
                .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(0.5F)
                        .sound(SoundType.METAL).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(model.id() + "_body",
                        "block/notebook/" + model.id() + "_particle")))
                .geo(ComputingLooks.NOTEBOOK)
                .drops(Drops.NONE)
                .item(NotebookItem::new)
                .itemLook(IItemLook.HANDMADE)
                .tab(shelf(Shelf.NOTEBOOKS, model.era()))
                .named(model.name())
                .register();
    }

    /* The battery of {@code era}, named by it: "Legacy Notebook Battery". */
    private static ItemEntry<NotebookBatteryItem> batteryOf(final Era era) {
        return CONTENT.item(era.path() + "_notebook_battery", properties -> new NotebookBatteryItem(properties, era))
                .tab(shelf(Shelf.NOTEBOOKS, era))
                .named(eraName(era) + " Notebook Battery")
                .register();
    }

    /* A dock standing empty, drawn by its block entity as its own model, and its item the same model in a hand. */
    private static BlockEntry<NotebookDockBlock> dockOf(final NotebookDock dock) {
        return CONTENT.block(dock.path(), properties -> new NotebookDockBlock(properties, dock))
                .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(0.5F)
                        .sound(SoundType.METAL).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(dock.path() + "_body",
                        "block/notebook_dock/" + dock.path() + "_particle")))
                .geo(ComputingLooks.NOTEBOOK_DOCK)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.NOTEBOOK_DOCK,
                        dock.path(), ComputingModule.DEVICE_FIT, List.of()))
                .itemLook(IItemLook.DRAWN_BY_ENTITY)
                .tab(shelf(Shelf.NOTEBOOKS, dock.first()))
                .named(dock.label())
                .register();
    }

    /*
     * The charger of {@code era}, named by it and what it gives: "Legacy Notebook Charger (72 W)", the Standard's,
     * the commonest, plainly "Notebook Charger (65 W)".
     */
    private static BlockEntry<NotebookChargerBlock> chargerOf(final Era era) {
        final String id = era.path() + "_notebook_charger";
        return CONTENT.block(id, properties -> new NotebookChargerBlock(properties, era))
                .properties(properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(0.5F)
                        .sound(SoundType.METAL).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body",
                        "block/notebook_charger/" + id + "_particle")))
                .geo(ComputingLooks.NOTEBOOK_CHARGER)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.NOTEBOOK_CHARGER,
                        id, brickFit(era), List.of()))
                .itemLook(IItemLook.DRAWN_BY_ENTITY)
                .tab(shelf(Shelf.NOTEBOOKS, era))
                .named((era == HardwareEra.STANDARD ? "" : eraName(era) + " ") + "Notebook Charger ("
                        + NotebookParts.chargerWatts(era) + " W)")
                .register();
    }

    /* How a charger fills its slot: by its own length, inlet and all, for a brick is a fifth of a block. */
    private static CabinetBlockItem.Fit brickFit(final Era era) {
        final ChargerBrick brick = ChargerBrick.of(era);
        final double whole = 2.0 * brick.halfLong() + ChargerBrick.INLET;
        return new CabinetBlockItem.Fit((float) whole, 0.0F, (float) (-brick.tall() / 32.0),
                (float) (-ChargerBrick.INLET / 32.0));
    }

    /* An era's name as an item's name starts with it: "Legacy". */
    private static String eraName(final Era era) {
        return Character.toUpperCase(era.path().charAt(0)) + era.path().substring(1);
    }

    /* The Formwork's expansion card of {@code port}, shelved with the Advanced's notebooks: "HDMI Expansion Card". */
    private static ItemEntry<FormworkCardItem> formworkCardOf(final FormworkPort port) {
        return CONTENT.item("formwork_" + port.path() + "_card", properties -> new FormworkCardItem(properties, port))
                .tab(shelf(Shelf.NOTEBOOKS, HardwareEra.ADVANCED))
                .named(port.label() + " Expansion Card")
                .register();
    }
}
