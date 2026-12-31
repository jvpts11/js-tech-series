/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import static dev.jstech.computers.registry.ComputingContent.CONTENT;
import static dev.jstech.computers.registry.ComputingContent.shelf;

import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.core.content.DeclaredModel;
import dev.jstech.core.content.EntityEntry;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.world.entity.MobCategory;

/**
 * The things of the software catalogue (computers/docs/design/survival.md): the catalogue, the parcel an order is, and
 * the rocket it comes down in.
 */
public final class CatalogueContent {

    /** The catalogue: read, and ordered from. */
    public static final ItemEntry<SoftwareCatalogueItem> CATALOGUE = CONTENT.item("software_catalogue",
                    properties -> new SoftwareCatalogueItem(properties.stacksTo(1))).named("Software Catalogue")
            .tab(shelf(Shelf.PROGRAMS, HardwareEra.VINTAGE)).register();
    /** An order in its box. An order's own is filled as it is sent; the one of the creative tab is empty. */
    public static final ItemEntry<ParcelItem> PARCEL = CONTENT.item("parcel",
                    properties -> new ParcelItem(properties.stacksTo(1))).named("Parcel")
            .tab(shelf(Shelf.PROGRAMS, HardwareEra.VINTAGE)).register();
    /** What an order comes down in, seen from as far as a player sees. */
    public static final EntityEntry<DeliveryRocket> ROCKET = CONTENT.entity("delivery_rocket",
                    DeliveryRocket::new, MobCategory.MISC).size(2.0F, 7.0F).tracking(16, 20).fireImmune().noSummon()
            .named("Delivery Rocket").register();
    /** Its model, whose bay shines by itself. */
    public static final DeclaredModel ROCKET_MODEL = CONTENT.model("delivery_rocket")
            .file("jsmodels/delivery_rocket.gltf").texture("textures/model/delivery_rocket.png").glow("lamp")
            .register();

    private CatalogueContent() {
    }

    public static void init() {
        // Referencing the class runs the declarations above.
        RocketSounds.init();
    }
}
