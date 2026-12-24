/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.abandoned;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/**
 * The loot tables of the abandoned buildings (computers/docs/design/survival.md, "Abandoned buildings"): each
 * building's chests of each era under {@code jsc:chests/abandoned/<building>/<era>}, its main chest, which also holds
 * the way to a graphical system, under {@code .../<era>_main}, the vault of a Hyperscale Datacenter under
 * {@code .../<era>_vault}, and the hardware boxes of each era and kind under
 * {@code jsc:chests/abandoned/hardware_box/<era>_<kind>}. A library's, a university lab's and an office's chests
 * may also hold the books of the systems and the languages (computers/docs/design/manuals.md).
 */
public final class AbandonedLoot {

    private static final String ROOT = "chests/abandoned/";
    /**
     * The books of the systems and the languages, by item id: the ones a computer's help prints, which also turn up
     * in libraries, offices and universities.
     */
    private static final List<String> BOOKS = List.of("frames_resource_kit", "linux_desk_reference", "linux_by_hand",
            "daemon_handbook", "secure_by_default", "learning_iql", "book_of_sigma", "wireless_handbook",
            "borderlink_guide", "embarrassingly_parallel", "teach_your_graphics_card", "paying_more_for_less",
            "doomscrolling_for_beginners", "spooky_action_at_a_premium", "it_works_on_my_machine",
            "ship_it_on_friday");
    /** The buildings whose chests hold those books: a library, a university's lab and the two kinds of office. */
    private static final Set<AbandonedBuilding> WITH_BOOKS = Set.of(AbandonedBuilding.LIBRARY,
            AbandonedBuilding.UNIVERSITY_LAB, AbandonedBuilding.MIDSOFT_OFFICE, AbandonedBuilding.SOFTWARE_HOUSE);

    private AbandonedLoot() {
    }

    /** The books of the systems and the languages {@code building}'s chests may hold, by item id; none in most. */
    public static List<ResourceLocation> books(final AbandonedBuilding building) {
        return WITH_BOOKS.contains(building) ? BOOKS.stream().map(AbandonedLoot::id).toList() : List.of();
    }

    /** The table {@code building}'s chests of {@code era} draw from. */
    public static ResourceLocation table(final AbandonedBuilding building, final Era era) {
        return id(ROOT + building.serializedName() + "/" + era.path());
    }

    /** The table {@code building}'s main chest of {@code era} draws from: its chests' and a graphical system. */
    public static ResourceLocation main(final AbandonedBuilding building, final Era era) {
        return id(ROOT + building.serializedName() + "/" + era.path() + "_main");
    }

    /**
     * The table the caged vault of a Hyperscale Datacenter of {@code era} draws from, the only place the largest
     * models are kept.
     */
    public static ResourceLocation vault(final Era era) {
        return id(ROOT + AbandonedBuilding.HYPERSCALE_DATACENTER.serializedName() + "/" + era.path() + "_vault");
    }

    /** The table a hardware box of {@code era} printed with {@code kind} draws from. */
    public static ResourceLocation box(final Era era, final HardwareBoxKind kind) {
        return id(ROOT + "hardware_box/" + era.path() + "_" + kind.getSerializedName());
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
