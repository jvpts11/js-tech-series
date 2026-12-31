/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.DataLinkNames;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.core.cable.CableItem;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.network.DataLink;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** The machines and the cables a drawing of a network may have added to it: which items they are, of which age. */
final class ParadoxMachines {

    static final String SERVER = "server";
    static final String COMPUTE_SERVER = "compute_server";
    static final String STORAGE_SERVER = "storage_server";
    static final String AI_SERVER = "ai_server";
    static final String SERVER_RACK = "server_rack";
    static final String AI_RACK = "ai_rack";
    static final String COOLING_UNIT = "cooling_unit";
    static final String FIBRE_INTERFACE = "fibre_interface";
    /** What stands on a network by itself, and the kind it is there. */
    static final List<Kind> COMPUTERS = List.of(new Kind("personal_computer", NetworkNodeInfo.KIND_PC),
            new Kind("workstation_computer", NetworkNodeInfo.KIND_PC), new Kind(SERVER, NetworkNodeInfo.KIND_SERVER),
            new Kind("crafting_computer", NetworkNodeInfo.KIND_CRAFTING),
            new Kind("subframe", NetworkNodeInfo.KIND_SUBFRAME),
            new Kind("mainframe", NetworkNodeInfo.KIND_MAINFRAME),
            new Kind("wan_gateway", NetworkNodeInfo.KIND_WAN_GATEWAY),
            new Kind("access_point", NetworkNodeInfo.KIND_ACCESS_POINT));
    private static final String MOST_COMMON = "standard";
    private static final List<String> OTHER_AGES = List.of("vintage", "legacy", "transition", "advanced", "exa");
    /* What a server draws at work, of those the network has none of to go by. */
    private static final Map<String, Integer> ABOUT = Map.of(SERVER, 240, COMPUTE_SERVER, 620, STORAGE_SERVER, 320,
            AI_SERVER, 1_400);
    private static final int ABOUT_ANY = 60;
    private static final Map<DataLink, String> CABLES = new HashMap<>();

    /**
     * @param base what its item is called in the most common age
     * @param kind what the network tells it as
     */
    record Kind(String base, int kind) {
    }

    private ParadoxMachines() {
    }

    /** The age an item, or an era as the network writes it, is of. */
    static String ageOf(final String id) {
        final String path = id.substring(id.indexOf(':') + 1);
        return OTHER_AGES.stream().filter(one -> path.equals(one) || path.startsWith(one + "_")).findFirst()
                .orElse(MOST_COMMON);
    }

    /** That machine's item in an age, or the most common one's where the age has none. */
    static String item(final String base, final String age) {
        final String id = JsComputers.MODID + ":" + (age.equals(MOST_COMMON) ? "" : age + "_") + base;
        return ParadoxThings.stack(id).isEmpty() ? JsComputers.MODID + ":" + base : id;
    }

    static boolean isBase(final String item, final String base) {
        final String age = ageOf(item);
        return item.equals(JsComputers.MODID + ":" + (age.equals(MOST_COMMON) ? "" : age + "_") + base);
    }

    /** What something drawn into a rack would draw, in watts. */
    static int watts(final String item) {
        final ItemStack stack = ParadoxThings.stack(item);
        if (stack.getItem() instanceof RackUnitItem unit) {
            return unit.watts();
        }
        return ABOUT.entrySet().stream().filter(one -> isBase(item, one.getKey())).map(Map.Entry::getValue)
                .findFirst().orElse(ABOUT_ANY);
    }

    // cables

    static String name(final DataLink link) {
        return PagePen.say(DataLinkNames.of(link));
    }

    /** The colour its line is drawn in. */
    static int colour(@Nullable final DataLink link) {
        final ParadoxPalette.Wires wires = ParadoxPalette.wires();
        if (link == null) {
            return wires.access();
        }
        return switch (link.line()) {
            case ACCESS -> wires.access();
            case BACKBONE -> link.straight() ? wires.fibre() : wires.backbone();
            case HPC -> wires.hpc();
            case LONG_DISTANCE -> wires.far();
            case CRAFTING -> wires.crafting();
        };
    }

    static float thick(@Nullable final DataLink link) {
        return link == null || link.line() == DataLine.ACCESS || link.line() == DataLine.CRAFTING ? 1.33F : 2.0F;
    }

    /** The item that cable is laid with, or empty for one there is none of. */
    static String item(final DataLink link) {
        return CABLES.computeIfAbsent(link, asked -> {
            for (final Item item : BuiltInRegistries.ITEM) {
                if (item instanceof CableItem cable && asked.equals(DataLines.linkOf(cable.type().line()))) {
                    return BuiltInRegistries.ITEM.getKey(item).toString();
                }
            }
            return "";
        });
    }
}
