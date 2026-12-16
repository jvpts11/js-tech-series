/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.notebook.NotebookBatteryWear;
import dev.jstech.computers.notebook.NotebookTexts;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * A notebook's battery of one era (computers/docs/design/power.md): it fits every notebook of its era and holds the
 * watt-hours of the notebook it is in, less what its charges have worn away. Its bar is its wear, its charge a
 * second bar over it.
 */
public class NotebookBatteryItem extends Item {

    private final Era era;

    /* A bar's width, and the hue it runs from red to green over. */
    private static final int BAR = 13;
    private static final float GREEN_HUE = 1.0F / 3.0F;
    private static final int PERCENT = 100;

    public NotebookBatteryItem(final Properties properties, final Era era) {
        super(properties.stacksTo(1));
        this.era = era;
    }

    /** The era whose notebooks it fits. */
    public Era era() {
        return era;
    }

    /** How full the battery in {@code stack} is, from nothing to all: its second bar, over its wear's. */
    public static double charge(final ItemStack stack) {
        return stack.getOrDefault(ComputingComponents.NOTEBOOK_BATTERY_CHARGE.get(), NotebookBatteryWear.FULL)
                / (double) NotebookBatteryWear.FULL;
    }

    /* Its bar is its wear, as a power supply's is: what it holds of new; its charge is a second bar over it. */
    @Override
    public boolean isBarVisible(final ItemStack stack) {
        return health(stack) < 1.0F;
    }

    @Override
    public int getBarWidth(final ItemStack stack) {
        return Math.round(BAR * health(stack));
    }

    @Override
    public int getBarColor(final ItemStack stack) {
        return Mth.hsvToRgb(health(stack) * GREEN_HUE, 1.0F, 1.0F);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        tooltip.add(grey(NotebookTexts.BATTERY_WHAT.with(era.name())));
        tooltip.add(grey(NotebookTexts.BATTERY_CHARGE.with(Math.round(charge(stack) * PERCENT))));
        final int cycles = stack.getOrDefault(ComputingComponents.NOTEBOOK_BATTERY_CYCLES.get(), 0);
        tooltip.add(grey(NotebookTexts.BATTERY_HEALTH.with(Math.round(NotebookBatteryWear.health(cycles) * PERCENT),
                NotebookBatteryWear.fullCycles(cycles))));
        tooltip.add(GameText.component(NotebookTexts.BATTERY_CHARGED_BY).copy().withStyle(ChatFormatting.DARK_GRAY));
    }

    /* What it holds of new after its charges, from its floor to all. */
    private static float health(final ItemStack stack) {
        return (float) NotebookBatteryWear.health(stack.getOrDefault(ComputingComponents.NOTEBOOK_BATTERY_CYCLES.get(),
                0));
    }

    private static Component grey(final Text text) {
        return GameText.component(text).copy().withStyle(ChatFormatting.GRAY);
    }
}
