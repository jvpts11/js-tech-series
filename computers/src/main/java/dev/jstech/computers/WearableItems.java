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

import dev.jstech.computers.glasses.ArGlassesItem;
import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.core.content.DeclaredModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.input.KeyAction;
import dev.jstech.core.input.KeyActions;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.lwjgl.glfw.GLFW;

/**
 * What the Exa wears (computers/docs/design/peripherals.md): Metta's augmented reality glasses, with the model they
 * are drawn as on a head, and the keys that light the cables through them and open a computer's desktop in the air.
 */
@TextHolder
public final class WearableItems {

    static final TextKey CABLES_KEY = TextKey.of("key.jsc.glasses_cables", "AR glasses: light the cables");
    static final TextKey DESKTOP_KEY = TextKey.of("key.jsc.glasses_desktop", "AR glasses: open a desktop in the air");
    /** Lights the cables round the wearer by kind, and puts them out again; the player's game does it alone. */
    public static final KeyAction GLASSES_CABLES = KeyActions.declare(KeyAction.builder(id("glasses_cables"),
            CABLES_KEY).key(GLFW.GLFW_KEY_V));
    /**
     * Opens the desktop of the computer looked at, or of the one the glasses lead to, in the air. Y, until the player
     * changes it: B, beside the key that lights the cables, opens the body's screen in every mod of the series.
     */
    public static final KeyAction GLASSES_DESKTOP = KeyActions.declare(KeyAction.builder(id("glasses_desktop"),
            DESKTOP_KEY).key(GLFW.GLFW_KEY_Y));

    /* Glasses stop no blow: what they are made of only says how they are put on. */
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL,
            JsComputers.MODID);
    private static final DeferredHolder<ArmorMaterial, ArmorMaterial> WORN = MATERIALS.register("ar_glasses",
            () -> new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 0), 0, SoundEvents.ARMOR_EQUIP_GENERIC,
                    () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(id("ar_glasses"))), 0, 0));

    public static final ItemEntry<ArGlassesItem> AR_GLASSES = CONTENT.item("ar_glasses",
                    properties -> new ArGlassesItem(WORN, properties))
            .named("Metta AR Glasses").look(IItemLook.FLAT).tab(shelf(Shelf.NETWORK, HardwareEra.EXA))
            .tag(face("curios")).tag(face("accessories")).register();
    /** The glasses as they are drawn on a head: one bone, following it. */
    public static final DeclaredModel AR_GLASSES_MODEL = CONTENT.model("ar_glasses").file("geo/ar_glasses.geo.json")
            .texture("textures/model/ar_glasses.png").register();

    private WearableItems() {
    }

    public static void init(final IEventBus modEventBus) {
        MATERIALS.register(modEventBus);
    }

    /* The tag of what goes in the face slot of {@code mod}, a mod of worn things, which reads it when installed. */
    private static TagKey<Item> face(final String mod) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath(mod, "face"));
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
