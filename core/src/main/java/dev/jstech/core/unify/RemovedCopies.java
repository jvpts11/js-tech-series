/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.unify;

import dev.jstech.core.log.CoreLogs;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;

/**
 * The copies a modpack takes out of the game altogether: an item on the list ({@link RemovalList}) is never made as its
 * mod registers it, and its id leads to the item that stands for it, so worlds, chests, recipes and the mod's own code
 * all find that one. It is the modpack's choice, off until the list is written, and read once as the game starts,
 * since what is in the game is settled by then.
 *
 * <p>Only an item its mod hands to the loader to be made can be left unmade. One a mod makes and registers by itself is
 * in the game before anybody can say no, and stays, hidden and turned into the other as every copy is
 * ({@link UnifiedCopies}); {@link #stayed} says which those are.
 */
public final class RemovedCopies {

    private static final Logger LOGGER = CoreLogs.CONTENT.logger();
    private static final String FILE = "jstech-removed-copies.json";
    /** The copies that were left unmade, by id. */
    private static final Set<String> TAKEN = ConcurrentHashMap.newKeySet();

    /* The list as the game started, read the first time it is asked for. */
    private static volatile RemovalList list;

    private RemovedCopies() {
    }

    /** Hands the mod's bus what this answers, once, from the Core's constructor. */
    @ApiStatus.Internal
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterEvent.class, RemovedCopies::onRegister);
        modBus.addListener(FMLCommonSetupEvent.class, event -> tell());
    }

    /** The list this game started with. */
    public static RemovalList list() {
        RemovalList read = list;
        if (read == null) {
            read = fromFile();
            list = read;
        }
        return read;
    }

    /**
     * Whether the item its mod is about to register under {@code id} is to be left unmade. Asked by the loader's own
     * registering, before the item is made.
     */
    @ApiStatus.Internal
    public static boolean leavesUnmade(final ResourceLocation id) {
        final boolean leaves = list().removed().containsKey(id.toString());
        if (leaves) {
            TAKEN.add(id.toString());
        }
        return leaves;
    }

    /** The copies on the list that are in the game all the same, since their mod registers them by itself. */
    public static Set<String> stayed() {
        final Set<String> out = new TreeSet<>();
        for (final String id : list().removed().keySet()) {
            final ResourceLocation at = ResourceLocation.tryParse(id);
            if (at != null && !TAKEN.contains(id) && BuiltInRegistries.ITEM.containsKey(at)) {
                out.add(id);
            }
        }
        return out;
    }

    /**
     * The copies of {@code plan} that can be taken out: plain items, which their mods gave nothing of their own to do,
     * led to an item of the game's or the Core's. A block's item stays, since its block would have none.
     */
    public static Map<String, String> removable(final UnifyPlan plan) {
        final Map<String, String> out = new HashMap<>();
        plan.replace().forEach((from, to) -> {
            final Item copy = itemOf(from);
            if (copy != Items.AIR && copy.getClass() == Item.class && RemovalList.mayStand(to)
                    && !RemovalList.mayStand(from) && itemOf(to) != Items.AIR) {
                out.put(from, to);
            }
        });
        return out;
    }

    /**
     * Writes those copies on the list, beside the ones there already, for the next time the game starts.
     *
     * @throws IOException when the file cannot be written
     */
    public static void write(final Map<String, String> copies) throws IOException {
        final RemovalList now = fromFile().with(copies);
        Files.writeString(file(), now.write(), StandardCharsets.UTF_8);
    }

    /** How many copies the list holds as it is on disk now, which the game takes out the next time it starts. */
    public static int written() {
        return fromFile().removed().size();
    }

    /* Each copy's id leads to the item that stands for it; the registry only follows it while the copy is not there. */
    private static void onRegister(final RegisterEvent event) {
        final Registry<Item> items = event.getRegistry(Registries.ITEM);
        if (items != null) {
            list().removed().forEach((from, to) -> items.addAlias(ResourceLocation.parse(from),
                    ResourceLocation.parse(to)));
        }
    }

    /* Said once everything is registered: what was taken out, and what could not be. */
    private static void tell() {
        final RemovalList asked = list();
        asked.faults().forEach(fault -> LOGGER.warn("The list of copies to take out, {}: {}", FILE, fault));
        if (asked.removed().isEmpty()) {
            return;
        }
        for (final Map.Entry<String, String> line : asked.removed().entrySet()) {
            if (TAKEN.contains(line.getKey()) && itemOf(line.getValue()) == Items.AIR) {
                throw new IllegalStateException("config/" + FILE + " takes out " + line.getKey() + " and leads it to "
                        + line.getValue() + ", which is no item of this game: take that line out, or every "
                        + line.getKey() + " in a world would be lost");
            }
        }
        LOGGER.info("Unification: {} copies taken out of the game, their ids led to the items kept", TAKEN.size());
        for (final String id : stayed()) {
            LOGGER.warn("Unification: {} is still in the game, as its mod registers it by itself; it is hidden and "
                    + "turned into the item kept instead", id);
        }
    }

    private static RemovalList fromFile() {
        final Path file = file();
        if (!Files.isRegularFile(file)) {
            return RemovalList.NONE;
        }
        try {
            return RemovalList.read(Files.readString(file, StandardCharsets.UTF_8));
        } catch (final IOException unreadable) {
            LOGGER.error("The list of copies to take out, {}, could not be read, so none is", file, unreadable);
            return RemovalList.NONE;
        }
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(FILE);
    }

    private static Item itemOf(final String id) {
        final ResourceLocation parsed = ResourceLocation.tryParse(id);
        return parsed == null ? Items.AIR : BuiltInRegistries.ITEM.get(parsed);
    }
}
