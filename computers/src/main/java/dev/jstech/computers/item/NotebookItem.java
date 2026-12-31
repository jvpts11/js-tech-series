/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.notebook.NotebookMachines;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.computers.notebook.NotebookTexts;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * A notebook in the hand (computers/docs/design/computers.md): used, it opens its lid and is held up, its desktop at a
 * monitor glass's size; used while sneaking, its lid closes and it sleeps, every window kept. Set on a block it stands
 * there, the same machine. In a player's inventory it runs, carried.
 */
public class NotebookItem extends CabinetBlockItem {

    /* In a slot its picture is its icon; in a hand its model, its glass dark. */
    private static final List<String> HIDDEN_IN_HAND = List.of("live");
    /* How far under the world's floor an item has fallen into the void, where the game ends it. */
    private static final int BELOW_THE_WORLD = 64;

    public NotebookItem(final NotebookBlock block, final Properties properties) {
        super(block, properties.stacksTo(1), ComputingLooks.NOTEBOOK, block.model().id(), ComputingModule.DEVICE_FIT,
                HIDDEN_IN_HAND);
    }

    /** Which notebook it is. */
    public NotebookModel model() {
        return ((NotebookBlock) getBlock()).model();
    }

    /*
     * Used pointing at no block: its lid opens, and it is held up; sneaking, the lid closes. A click on a block, sneaking
     * or not, sets it down there as any block is set down, so a player who sneaks to place blocks places it too.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            final NotebookBlockEntity machine = NotebookMachines.carried(serverPlayer, stack,
                    (NotebookBlock) getBlock());
            machine.setLidOpen(!player.isShiftKeyDown());
            if (machine.lidOpen()) {
                machine.wakeAtItsKeyboard();
                MonitorBlock.sitDown(serverPlayer, level, machine, machine.hostAddress());
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void inventoryTick(final ItemStack stack, final Level level, final Entity entity, final int slot,
                              final boolean selected) {
        if (!level.isClientSide() && entity instanceof ServerPlayer player) {
            NotebookMachines.carried(player, stack, (NotebookBlock) getBlock());
        }
    }

    /** Burned, blown up or cut down where it lay: its machine goes with it. */
    @Override
    public void onDestroyed(final ItemEntity entity) {
        NotebookMachines.lost(entity);
    }

    /** Fallen into the void, it is gone with the next tick: its machine goes with it. */
    @Override
    public boolean onEntityItemUpdate(final ItemStack stack, final ItemEntity entity) {
        if (entity.getY() < entity.level().getMinBuildHeight() - BELOW_THE_WORLD) {
            NotebookMachines.lost(entity);
        }
        return false;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        final NotebookModel model = model();
        tooltip.add(grey(NotebookTexts.WHAT_IT_IS.with(model.era().name(), model.screenInches())));
        tooltip.add(grey(NotebookTexts.PROCESSOR.with(model.processor().name())));
        tooltip.add(grey(NotebookTexts.GRAPHICS.with(model.graphics().name())));
        final Text memory = PortableModel.size(model.memory().shippedMb());
        tooltip.add(grey(model.memory().soldered() ? NotebookTexts.MEMORY_SOLDERED.with(memory)
                : NotebookTexts.MEMORY_SEATS.with(memory, model.memory().seats())));
        tooltip.add(grey(model.mainsOnly() ? NotebookTexts.MAINS_ONLY.with()
                : NotebookTexts.BATTERY.with(model.batteryWh(), model.lifeHours())));
        tooltip.add(grey(NotebookTexts.WEIGHT.with(model.weightKg())));
        if (model.touch()) {
            tooltip.add(grey(NotebookTexts.TOUCH.with()));
        }
        if (model.modular()) {
            tooltip.add(grey(NotebookTexts.MODULAR.with()));
        }
        tooltip.add(GameText.component(NotebookTexts.HOW_TO_USE).copy().withStyle(ChatFormatting.DARK_GRAY));
    }

    private static Component grey(final Text text) {
        return GameText.component(text).copy().withStyle(ChatFormatting.GRAY);
    }
}
