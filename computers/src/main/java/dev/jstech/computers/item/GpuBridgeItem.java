/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.hardware.GpuBridgeSpec;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

/**
 * A bridge that links graphics cards into one (computers/docs/design/hardware.md), clipped across their far edges in
 * a machine's case: the link it carries and how many cards it reaches.
 */
public class GpuBridgeItem extends Item {

    private final GpuBridgeSpec spec;

    public GpuBridgeItem(final Properties properties, final GpuBridgeSpec spec) {
        super(properties.stacksTo(1));
        this.spec = Objects.requireNonNull(spec, "spec");
    }

    /** What the bridge carries and how far it reaches. */
    public GpuBridgeSpec spec() {
        return spec;
    }

    /** The bridge in {@code stack}, or null when it holds none. */
    @Nullable
    public static GpuBridgeSpec of(final ItemStack stack) {
        return stack.getItem() instanceof GpuBridgeItem bridge ? bridge.spec() : null;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        tooltip.add(HardwareTooltip.bridgeLine(spec).copy().withStyle(ChatFormatting.GRAY));
    }
}
