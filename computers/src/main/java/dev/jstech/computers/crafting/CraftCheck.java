/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;

/**
 * What a craft would use, crafting nothing (computers/docs/design/operations.md, "Composed Operations"): the bill of
 * materials the network's patterns and machines make of a request against what it holds now, and, for what it lacks
 * and nothing makes, the federated networks that hold it and let this one take. CHECK CRAFT answers with it, and a
 * composed Operation's LOCK and FETCH read it before they hold or bring anything.
 */
public final class CraftCheck {

    private CraftCheck() {
    }

    /** What {@code demand} of {@code key} would use on the network of {@code mainframe}, as its plan reads it now. */
    public static Reading of(final MainframeBlockEntity mainframe, final StorageKey key, final long demand) {
        return of(mainframe, key, demand, Map.of());
    }

    /**
     * The same for an Operation that already holds {@code own} for itself: what it holds is stock to it, and to nobody
     * else. Read without it, an Operation that held its ingredients found them all lacking and brought them again.
     */
    public static Reading of(final MainframeBlockEntity mainframe, final StorageKey key, final long demand,
                             final Map<StorageKey, Long> own) {
        final Map<StorageKey, Long> stock = mainframe.networkIndex().snapshot();
        own.forEach((item, held) -> stock.merge(item, held, Long::sum));
        final List<CraftingPattern> patterns =
                BenchRecipes.resolveAll(mainframe.getLevel(), mainframe.networkPatterns(), stock);
        final CraftPlanner.Plan plan = CraftPlanner.plan(key, Math.max(1L, demand), patterns,
                mainframe.networkProcessingPatterns(), stock);
        // Recipes that only make one another lack nothing raw: what they were short of is what there is to tell.
        final Map<StorageKey, Long> lacks = plan.unmakeable().isEmpty() ? plan.missing() : plan.unmakeable();
        final Map<StorageKey, Map<String, Long>> sources = new LinkedHashMap<>();
        final NetworkUuid home = mainframe.networkUuid();
        if (home != null && mainframe.getLevel() instanceof ServerLevel level) {
            for (final Map.Entry<StorageKey, Long> lack : lacks.entrySet()) {
                sources.put(lack.getKey(), holders(level, home, lack.getKey()));
            }
        }
        /*
         * With no ingredient in stock a plan has no step at all, though the network knows the recipe: what tells a
         * thing nothing makes is that the plan names the thing itself among what nobody makes.
         */
        return new Reading(key, Math.max(1L, demand), !plan.steps().isEmpty()
                || !plan.unmakeable().containsKey(key), plan.rawConsumption(), lacks, sources);
    }

    /* The federated networks that let {@code home} take and hold some of {@code key}, by name, with how much. */
    private static Map<String, Long> holders(final ServerLevel level, final NetworkUuid home, final StorageKey key) {
        final Map<String, Long> out = new LinkedHashMap<>();
        for (final FederationPath path : WanFederation.of(level).inPortOrder(home, level.getGameTime())) {
            if (!path.allows(WanRight.TAKE) && !path.allows(WanRight.FILL)) {
                continue;
            }
            final long there = NetworkStorage.of(level, path.target()).count(key);
            if (there > 0L) {
                out.put(NetworkNames.of(level.getServer(), path.target())
                        .orElse(ShortId.of(path.target().asString())), there);
            }
        }
        return out;
    }

    /**
     * What a craft would use.
     *
     * @param key       what would be made
     * @param demand    how many
     * @param makeable  whether any pattern or machine of the network makes it
     * @param uses      what it would take from the network's stock, by item
     * @param lacks     what the stock lacks and nothing on the network makes, by item
     * @param elsewhere for each item it lacks, the federated networks that hold some and let this one take, with how
     *                  much each holds
     */
    public record Reading(StorageKey key, long demand, boolean makeable, Map<StorageKey, Long> uses,
                          Map<StorageKey, Long> lacks, Map<StorageKey, Map<String, Long>> elsewhere) {

        /** Whether it could be made in full now, with nothing brought from elsewhere. */
        public boolean complete() {
            return makeable && lacks.isEmpty();
        }
    }
}
