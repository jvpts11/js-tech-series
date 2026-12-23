/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.abandoned;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.worldgen.structure.ITemplateChooser;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;

/**
 * Picks an abandoned building's template as it is placed (computers/docs/design/survival.md, "Abandoned buildings"):
 * of any of the eras it may be of, each as likely as the others wherever it stands, and working as often as the
 * server says, a ruin otherwise; and the house a Hyperscale Datacenter belongs to.
 */
final class AbandonedChooser implements ITemplateChooser {

    @Override
    public Choice choose(final WorldGenLevel level, final BlockPos at, final RandomSource random,
                         final List<ResourceLocation> templates) {
        final AbandonedBuilding building = AbandonedBuildings.ofTemplate(templates.getFirst());
        /*
         * The era owes nothing to where the building stands, so a player finds every era's machines near the spawn
         * and far from it alike. The random is the piece's own, so every chunk of the building draws the same.
         */
        final List<Era> eras = AbandonedSettings.eras(building);
        final Era era = eras.get(random.nextInt(eras.size()));
        final boolean working = random.nextDouble() < AbandonedSettings.workingChance();
        return new Choice(AbandonedBuildings.template(building, era, working),
                List.of(new AbandonedMachines(building, era, working, house(building, era, random))));
    }

    /* The house a campus belongs to, any of those its era has; none for the other buildings. */
    private static Optional<HyperscaleHouse> house(final AbandonedBuilding building, final Era era,
                                                   final RandomSource random) {
        if (building != AbandonedBuilding.HYPERSCALE_DATACENTER) {
            return Optional.empty();
        }
        final List<HyperscaleHouse> houses = HyperscaleHouse.of(era);
        return Optional.of(houses.get(random.nextInt(houses.size())));
    }
}
