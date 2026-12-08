/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.unify;

import dev.jstech.core.material.CommonNames;
import dev.jstech.core.material.Form;
import dev.jstech.core.material.Forms;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.MaterialThing;
import dev.jstech.core.material.Materials;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

/**
 * What material, and in what form, another mod's thing is, by the common tag it is filed under: Mekanism's tin ore is
 * in {@code c:ores/tin}, so it is tin's ore, and shows tin's symbol as the Core's own does. Under any name the material
 * goes by ({@link CommonNames}). Worked out once an item, and again when the tags change.
 */
public final class TaggedMaterials {

    private static final String COMMON = "c";
    private static final Map<Item, Optional<MaterialThing>> KNOWN = new ConcurrentHashMap<>();

    private TaggedMaterials() {
    }

    /** Forgets what it worked out whenever the tags are loaded again, from the Core's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, event -> KNOWN.clear());
    }

    /** The material and form {@code item} is filed under in a common tag, the first by the tag's id; or none. */
    public static Optional<MaterialThing> of(final Item item) {
        return KNOWN.computeIfAbsent(item, TaggedMaterials::find);
    }

    private static Optional<MaterialThing> find(final Item item) {
        final Map<String, Form> forms = new HashMap<>();
        for (final Form form : Forms.all()) {
            forms.putIfAbsent(form.tagFolder(), form);
        }
        final Map<String, Material> names = new HashMap<>();
        for (final Material material : Materials.all()) {
            for (final String name : CommonNames.of(material)) {
                names.putIfAbsent(name, material);
            }
        }
        return item.builtInRegistryHolder().tags().map(TagKey::location)
                .filter(tag -> COMMON.equals(tag.getNamespace()))
                .sorted(Comparator.comparing(ResourceLocation::toString))
                .map(tag -> thing(tag.getPath(), forms, names))
                .flatMap(Optional::stream)
                .findFirst();
    }

    /* The thing a tag's path names, folder and material: ingots/tin; none for a path of anything else. */
    private static Optional<MaterialThing> thing(final String path, final Map<String, Form> forms,
                                                 final Map<String, Material> names) {
        final int slash = path.lastIndexOf('/');
        if (slash <= 0) {
            return Optional.empty();
        }
        final Form form = forms.get(path.substring(0, slash));
        final Material material = names.get(path.substring(slash + 1));
        return form == null || material == null ? Optional.empty() : Optional.of(new MaterialThing(material, form));
    }
}
