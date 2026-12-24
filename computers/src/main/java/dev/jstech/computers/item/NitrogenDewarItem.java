/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.chain.machine.AirSeparationBlockEntity;
import dev.jstech.computers.hardware.LiquidNitrogen;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A Dewar of liquid nitrogen (computers/docs/design/temperature.md, "Overclocking"): the steel flask a laboratory
 * carries it in. Used on an Air Separation Unit it fills from the nitrogen the unit has made; used on a computer with
 * its side off, it is poured into the pot over the processor.
 */
@TextHolder
public final class NitrogenDewarItem extends Item {

    private static final TextKey HOLDS = TextKey.of("jsc.item.dewar.holds", "%s of %s mB of liquid nitrogen");
    private static final TextKey HOW = TextKey.of("jsc.item.dewar.how",
            "Fill it at an Air Separation Unit, then pour it into the pot of a computer with its side off");
    private static final TextKey NONE_MADE = TextKey.of("jsc.item.dewar.none_made",
            "The Air Separation Unit has no nitrogen to give");
    private static final TextKey SIDE_ON = TextKey.of("jsc.item.dewar.side_on", "Take the computer's side off first");
    private static final TextKey NO_POT = TextKey.of("jsc.item.dewar.no_pot",
            "There is no Nitrogen Pot over this computer's processor");
    private static final TextKey POT_FULL = TextKey.of("jsc.item.dewar.pot_full", "The pot is full");
    private static final TextKey POT_HOLDS = TextKey.of("jsc.item.dewar.pot_holds", "The pot holds %s mB");
    private static final TextKey EMPTY = TextKey.of("jsc.item.dewar.empty", "The Dewar is empty");
    /* The colour of its bar, the pale blue of the liquid. */
    private static final int BAR = 0x9FD8F5;
    private static final int BAR_WIDE = 13;

    public NitrogenDewarItem(final Properties properties) {
        super(properties.stacksTo(1));
    }

    /** What {@code dewar} holds, in millibuckets. */
    public static int held(final ItemStack dewar) {
        return dewar.getOrDefault(ComputingComponents.NITROGEN_HELD.get(), 0);
    }

    /** {@code dewar} holding {@code millibuckets}. */
    public static void hold(final ItemStack dewar, final int millibuckets) {
        dewar.set(ComputingComponents.NITROGEN_HELD.get(), Math.clamp(millibuckets, 0, LiquidNitrogen.DEWAR));
    }

    /* Before the block opens its window, as filling or pouring is what the player holds the flask out for. */
    @Override
    public InteractionResult onItemUseFirst(final ItemStack stack, final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockEntity at = level.getBlockEntity(context.getClickedPos());
        if (at instanceof AirSeparationBlockEntity unit) {
            if (!level.isClientSide) {
                fill(stack, unit, context.getPlayer());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (at instanceof AbstractSmallComputerBlockEntity computer) {
            if (!level.isClientSide) {
                pour(stack, computer, context.getPlayer());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        tooltip.add(GameText.component(HOLDS.with(held(stack), LiquidNitrogen.DEWAR)).withStyle(ChatFormatting.AQUA));
        tooltip.add(GameText.component(HOW).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(final ItemStack stack) {
        return held(stack) > 0;
    }

    @Override
    public int getBarWidth(final ItemStack stack) {
        return Math.round((float) BAR_WIDE * held(stack) / LiquidNitrogen.DEWAR);
    }

    @Override
    public int getBarColor(final ItemStack stack) {
        return BAR;
    }

    private static void fill(final ItemStack stack, final AirSeparationBlockEntity unit, final Player player) {
        final int room = LiquidNitrogen.DEWAR - held(stack);
        final int taken = room == 0 ? 0 : unit.liquefied(room);
        if (taken > 0) {
            hold(stack, held(stack) + taken);
            sound(unit);
        }
        say(player, taken == 0 && room > 0 ? NONE_MADE.text() : HOLDS.with(held(stack), LiquidNitrogen.DEWAR));
    }

    private static void pour(final ItemStack stack, final AbstractSmallComputerBlockEntity computer,
                             final Player player) {
        if (computer.nitrogen() < 0) {
            say(player, NO_POT.text());
        } else if (!computer.sidePanelOff()) {
            say(player, SIDE_ON.text());
        } else if (held(stack) == 0) {
            say(player, EMPTY.text());
        } else {
            final int poured = computer.pourNitrogen(held(stack));
            hold(stack, held(stack) - poured);
            say(player, poured == 0 ? POT_FULL.text() : POT_HOLDS.with(computer.nitrogen()));
            if (poured > 0) {
                sound(computer);
            }
        }
    }

    /* The hiss of it boiling on whatever is warmer than it is. */
    private static void sound(final BlockEntity at) {
        final BlockPos pos = at.getBlockPos();
        at.getLevel().playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.35F, 1.7F);
    }

    private static void say(final Player player, final Text text) {
        if (player != null) {
            player.displayClientMessage(GameText.component(text), true);
        }
    }
}
