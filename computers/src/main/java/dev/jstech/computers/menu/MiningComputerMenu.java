/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.gui.layout.MiningComputerLayout;
import dev.jstech.computers.hardware.RigPower;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.menu.MenuOpening;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Menu for the Mining Computer (computers/docs/design/teracoin.md): its board, processor, memory, supply and disk, as
 * every computer's assembly is, its three more supplies, and its risers, one for each of the board's x1 slots; its
 * cards are seated in the world, so none of them is a slot here. A riser a card stands on stays until its card is
 * taken off.
 */
public class MiningComputerMenu extends AbstractAssemblyComputerMenu {

    private final MiningComputerBlockEntity rig;

    /** The MINE AT START switch. */
    public static final int BUTTON_MINE_AT_START = 5;

    public MiningComputerMenu(final int containerId, final Inventory playerInventory,
                              final MiningComputerBlockEntity rig) {
        super(ComputingMenus.MINING_COMPUTER_MENU.get(), containerId, playerInventory, rig,
                MiningComputerLayout.geometry(rig.rigEra()), "gpu", (into, layout, onBoard) -> {
                    for (int i = 0; i < rig.riserCount() && layout.hasSlot("riser_" + i); i++) {
                        final GuiLayout.SlotPosition at = layout.slotAt("riser_" + i);
                        into.add(new RiserSlot(rig.risers(), i, at.x(), at.y(), onBoard,
                                index -> rig.cardPart(index) != null));
                    }
                    for (int place = 1; place < RigPower.PLACES; place++) {
                        final GuiLayout.SlotPosition at = layout.slotAt("psu_" + place);
                        into.add(new SupplySlot(rig.supplies(), place - 1, at.x(), at.y(), onBoard));
                    }
                });
        this.rig = rig;
        button(BUTTON_MINE_AT_START, p -> rig.toggleMineAtStart());
    }

    public static MiningComputerMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                                 final RegistryFriendlyByteBuf buf) {
        return new MiningComputerMenu(containerId, playerInventory,
                MenuOpening.blockEntity(playerInventory, buf, MiningComputerBlockEntity.class));
    }

    /** The rig the menu assembles, for its screen. */
    public MiningComputerBlockEntity rig() {
        return rig;
    }

    /** How many risers the rig's frame carries. */
    public int riserCount() {
        return rig.riserCount();
    }

    /** The card on riser {@code index}, as the rig's part list tells every player who sees it; null if none. */
    @Nullable
    public ResourceLocation cardOn(final int index) {
        return rig.cardPart(index);
    }

    /** How the rig's supplies share its work. */
    public RigPower power() {
        return rig.sharing();
    }

    /** Whether a supply is in {@code place}, from 0. */
    public boolean hasSupply(final int place) {
        return !rig.supply(place).isEmpty();
    }

    /** How many of its supplies give the watts asked of them. */
    public int suppliesGiving() {
        int giving = 0;
        for (int place = 0; place < RigPower.PLACES; place++) {
            giving += hasSupply(place) && rig.sharing().works(place) ? 1 : 0;
        }
        return giving;
    }

    /** The place of the first supply that leaves a card without its watts, or -1 when every card has them. */
    public int silentSupply() {
        for (int riser = 0; riser < riserCount(); riser++) {
            final int feeder = rig.sharing().feeder(riser);
            if (cardOn(riser) != null && feeder >= 0 && !rig.sharing().works(feeder)) {
                return feeder;
            }
        }
        return -1;
    }

    /** How many cards stand on the risers with their watts. */
    public int cardsFed() {
        int fed = 0;
        for (int riser = 0; riser < riserCount(); riser++) {
            fed += cardOn(riser) != null && rig.sharing().feeds(riser) ? 1 : 0;
        }
        return fed;
    }

    /* A supply kept out of the places beside the first is told why as it is at the first. */
    @Override
    public List<Component> refusal(final Slot slot, final ItemStack stack) {
        if (slot instanceof SupplySlot && !stack.isEmpty() && !slot.mayPlace(stack)) {
            final TextKey why = rig.refusal(MiningComputerBlockEntity.PSU_SLOT, stack);
            return why == null ? List.of() : rig.refusalLines(why, stack);
        }
        return super.refusal(slot, stack);
    }

    /** Whether riser {@code index} is in. */
    public boolean hasRiser(final int index) {
        return rig.hasRiser(index);
    }

    public long hashrate() {
        return rig.assemblyHashrate();
    }

    public boolean mining() {
        return rig.assemblyMining();
    }

    public boolean mineAtStart() {
        return rig.mineAtStart();
    }
}
