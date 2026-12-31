/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.client.model.kit.KitModel;
import dev.jstech.core.client.model.kit.KitModels;
import dev.jstech.core.model.BakedGeometry;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The disks as they stand on end in a Dock Station. A disk's label is painted to be read with its plugs at the back,
 * lying in a case; stood on its plugs it would be read upside down, so what is painted on its top is turned half
 * round here, and the rest of the disk stays as it is.
 */
final class StandingDisks {

    private static final Map<KitModel, KitModel> TURNED = new IdentityHashMap<>();
    /* Where a corner keeps its point on the texture and how far up it faces, among its numbers. */
    private static final int U = 3;
    private static final int UP = 6;
    private static final int CORNERS = 4;
    private static final float FACES_UP = 0.99F;
    private static long readAt = Long.MIN_VALUE;

    private StandingDisks() {
    }

    /** The disk {@code item} as it stands, or null for an item with no model of its own. */
    static @Nullable PartModels.Part of(final ResourceLocation item) {
        final PartModels.Part lying = PartModels.part(item);
        if (lying == null) {
            return null;
        }
        if (readAt != KitModels.reloadedAt()) {
            TURNED.clear();
            readAt = KitModels.reloadedAt();
        }
        return new PartModels.Part(TURNED.computeIfAbsent(lying.model(), StandingDisks::turned), lying.shape());
    }

    private static KitModel turned(final KitModel model) {
        final List<List<BakedGeometry.Part>> bones = new ArrayList<>();
        for (final List<BakedGeometry.Part> parts : model.geometry().bones()) {
            bones.add(parts.stream().map(StandingDisks::turned).toList());
        }
        return new KitModel(model.id(), model.definition(), model.data(),
                new BakedGeometry(bones, model.geometry().deformed()), model.animations(), model.textures(),
                model.variants(), model.file(), model.bounds(), null);
    }

    /* Each face looking up takes at a corner what it had at the one across from it. */
    private static BakedGeometry.Part turned(final BakedGeometry.Part part) {
        final float[] was = part.vertices();
        final float[] now = was.clone();
        final int face = BakedGeometry.STRIDE * CORNERS;
        for (int at = 0; at < was.length; at += face) {
            if (was[at + UP] < FACES_UP) {
                continue;
            }
            for (int corner = 0; corner < CORNERS; corner++) {
                final int across = at + (corner + CORNERS / 2) % CORNERS * BakedGeometry.STRIDE;
                now[at + corner * BakedGeometry.STRIDE + U] = was[across + U];
                now[at + corner * BakedGeometry.STRIDE + U + 1] = was[across + U + 1];
            }
        }
        return new BakedGeometry.Part(part.texture(), part.glow(), now, part.seeThrough());
    }
}
