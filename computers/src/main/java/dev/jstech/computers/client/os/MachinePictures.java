/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The pictures of a network's machines: each kind in the shape its era gave it, a beige box with a green screen or a
 * black tower with a glass side, and each drawn in the hand of the system whose window shows it
 * ({@code textures/gui/node/<kind>_<era>/<look>.png}).
 */
final class MachinePictures {

    /** How large a picture is, drawn 1:1. */
    static final int SIZE = 16;
    /** The picture of a network past a gateway, which has no era of its own. */
    static final String CLOUD = "cloud";
    private static final String SET = "node";
    private static final String MOST_COMMON = "standard";

    private MachinePictures() {
    }

    /** Draws the machine of that kind and era, 16 pixels a side. */
    static void draw(final GuiGraphics g, final int x, final int y, final int kind, final String era,
                     final OsSkin skin) {
        SkinSprites.draw(g, picture(kind, era, skin), x, y, SIZE, SIZE, SIZE);
    }

    /** The same, {@code times} as large. */
    static void large(final GuiGraphics g, final int x, final int y, final int kind, final String era,
                      final OsSkin skin, final float times) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(times, times, 1.0F);
        draw(g, 0, 0, kind, era, skin);
        g.pose().popPose();
    }

    /** Draws a network past a gateway. */
    static void cloud(final GuiGraphics g, final int x, final int y, final OsSkin skin) {
        SkinSprites.draw(g, SkinSprites.find(SET, CLOUD, CLOUD, skin.iconSet()), x, y, SIZE, SIZE, SIZE);
    }

    private static ResourceLocation picture(final int kind, final String era, final OsSkin skin) {
        final String shape = shapeOf(kind);
        final int at = era.indexOf(ResourceLocation.NAMESPACE_SEPARATOR);
        final String age = era.isEmpty() ? MOST_COMMON : era.substring(at + 1);
        return SkinSprites.find(SET, shape + "_" + age, shape + "_" + MOST_COMMON, skin.iconSet());
    }

    private static String shapeOf(final int kind) {
        return switch (kind) {
            case NetworkNodeInfo.KIND_MAINFRAME -> "mainframe";
            case NetworkNodeInfo.KIND_SUBFRAME -> "subframe";
            case NetworkNodeInfo.KIND_SERVER -> "server";
            case NetworkNodeInfo.KIND_SUPERCOMPUTER, NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE -> "super";
            case NetworkNodeInfo.KIND_CRAFTING -> "craft";
            case NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT -> "cluster";
            case NetworkNodeInfo.KIND_ACCESS_POINT -> "ap";
            case NetworkNodeInfo.KIND_PDA, NetworkNodeInfo.KIND_SMARTPHONE, NetworkNodeInfo.KIND_TABLET -> "phone";
            case NetworkNodeInfo.KIND_WAN_GATEWAY -> "gateway";
            default -> "pc";
        };
    }
}
