/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.glasses;

import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.worn.WornItems;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * The augmented reality glasses (computers/docs/design/peripherals.md), Metta's: worn on the head, or in a face slot of
 * the mods that have one, they show the wearer's network over the world while their battery holds. They stop no blow.
 */
@TextHolder
public final class ArGlassesItem extends ArmorItem {

    /** How much their battery holds, in millijoules: two game days of wear at a watt, as a telephone's. */
    public static final int CAPACITY = 2_400_000;
    /** What they draw a tick while worn, in millijoules. */
    public static final int DRAWN_A_TICK = 50;
    static final TextKey WHAT = TextKey.of("jsc.glasses.what",
            "Worn, they show your network over the world: machines, cables, alerts, the way to a machine");
    static final TextKey LINKS = TextKey.of("jsc.glasses.links",
            "They link through a Wi-Fi your telephone knows, or through the telephone itself");
    static final TextKey CHARGE = TextKey.of("jsc.glasses.charge", "Battery: %s%%");
    static final TextKey LEADS = TextKey.of("jsc.glasses.leads", "Leads to %s");
    /* The width of an item's bar, in pixels, and the colours of a full battery and of one nearly flat. */
    private static final int BAR = 13;
    private static final int GOOD = 0x5EE0FF;
    private static final int LOW = 0xFFB347;
    private static final int LOW_AT = 20;

    public ArGlassesItem(final Holder<ArmorMaterial> material, final Properties properties) {
        super(material, Type.HELMET, properties.stacksTo(1));
    }

    /** The pair {@code wearer} has on, on their head or in a face slot, or none. */
    public static Optional<ItemStack> worn(final LivingEntity wearer) {
        return WornItems.firstWorn(wearer, stack -> stack.getItem() instanceof ArGlassesItem);
    }

    /** What the battery of {@code stack} holds, in millijoules; a pair never worn is full. */
    public static int battery(final ItemStack stack) {
        return stack.getOrDefault(ComputingComponents.PORTABLE_BATTERY.get(), CAPACITY);
    }

    public static void setBattery(final ItemStack stack, final int millijoules) {
        stack.set(ComputingComponents.PORTABLE_BATTERY.get(), Math.clamp(millijoules, 0, CAPACITY));
    }

    /** How full it is, in hundredths: one not quite empty shows one. */
    public static int percent(final ItemStack stack) {
        final int stored = battery(stack);
        return stored <= 0 ? 0 : Math.max(1, Math.round(100.0F * stored / CAPACITY));
    }

    /** Its battery is always in view, as a telephone's is. */
    @Override
    public boolean isBarVisible(final ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(final ItemStack stack) {
        return Math.round((float) BAR * battery(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(final ItemStack stack) {
        return percent(stack) > LOW_AT ? GOOD : LOW;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        tooltip.add(GameText.component(WHAT).withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(LINKS).withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(CHARGE.with(percent(stack))).withStyle(ChatFormatting.DARK_AQUA));
        final GlassesMark mark = stack.get(ComputingComponents.GLASSES_MARK.get());
        if (mark != null) {
            tooltip.add(GameText.component(LEADS.with(mark.name())).withStyle(ChatFormatting.GOLD));
        }
    }
}
