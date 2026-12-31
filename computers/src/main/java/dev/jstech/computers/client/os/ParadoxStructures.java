/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.autodeck.AdkDrawing;
import dev.jstech.core.multiblock.Projectables;
import dev.jstech.core.multiblock.ShapePreview;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/** What the machines of a plan are built of: a multiblock's blocks, or the machine itself when it is one block. */
final class ParadoxStructures {

    /* What stands between two structures drawn side by side, so there is room to reach each. */
    private static final int BETWEEN = 2;
    private static final String TAG = "#";

    private ParadoxStructures() {
    }

    /** Every block so many of each machine take, by its item, in the order the machines are. */
    static Map<String, Integer> blocks(final Map<String, Integer> machines) {
        final Map<String, Integer> out = new LinkedHashMap<>();
        machines.forEach((machine, many) -> {
            final Optional<ShapePreview> built = structure(machine);
            if (built.isEmpty()) {
                out.merge(machine, many, Integer::sum);
                return;
            }
            built.get().materials().forEach((block, each) -> out.merge(blockOf(block), each * many, Integer::sum));
            out.merge(machine, many, Integer::sum);
        });
        return out;
    }

    /** The multiblock whose terminal is that item's block, or none for a machine of one block. */
    static Optional<ShapePreview> structure(final String terminal) {
        for (final ResourceLocation id : Projectables.all().keySet()) {
            if (Projectables.terminalOf(id).filter(terminal::equals).isPresent()) {
                return Projectables.preview(id, 0);
            }
        }
        return Optional.empty();
    }

    /* The first block of a tag, for a place that takes any of them. */
    private static String blockOf(final String block) {
        if (!block.startsWith(TAG)) {
            return block;
        }
        final ResourceLocation id = ResourceLocation.tryParse(block.substring(1));
        return id == null ? block : BuiltInRegistries.BLOCK.getTag(TagKey.create(Registries.BLOCK, id))
                .flatMap(all -> all.stream().findFirst()).map(one -> BuiltInRegistries.BLOCK.getKey(one.value())
                        .toString()).orElse(block);
    }

    /** All of them side by side, as a drawing AutodeckCAD opens and a projector is sent. */
    static AdkDrawing drawn(final String name, final Map<String, Integer> machines) {
        final AdkDrawing out = new AdkDrawing(name);
        out.begin();
        int x = 0;
        int z = 0;
        int deep = 0;
        for (final Map.Entry<String, Integer> one : machines.entrySet()) {
            final ShapePreview built = structure(one.getKey()).orElse(null);
            final int wide = built == null ? 1 : built.sizeX();
            final int far = built == null ? 1 : built.sizeZ();
            for (int i = 0; i < one.getValue(); i++) {
                if (x + wide > AdkDrawing.SIDE) {
                    x = 0;
                    z += deep + BETWEEN;
                    deep = 0;
                }
                if (built == null) {
                    out.put(x, 0, z, one.getKey());
                } else {
                    put(out, built, one.getKey(), x, z);
                }
                x += wide + BETWEEN;
                deep = Math.max(deep, far);
            }
        }
        out.end();
        return out;
    }

    private static void put(final AdkDrawing out, final ShapePreview built, final String terminal, final int x,
                            final int z) {
        for (final ShapePreview.Ghost ghost : built.ghosts()) {
            final String block = ghost.terminal() ? terminal : ghost.first();
            if (block != null && !block.equals("minecraft:air")) {
                out.put(x + ghost.x() - built.minX(), ghost.y() - built.minY(), z + ghost.z() - built.minZ(),
                        blockOf(block));
            }
        }
    }
}
