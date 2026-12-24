/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.blockentity.PartRefusals;
import dev.jstech.computers.hardware.AnchorCardSpec;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.NpuCardSpec;
import dev.jstech.computers.hardware.PartFitting;
import dev.jstech.computers.neural.Hx1Cards;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.hardware.PhiCoprocessorSpec;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.hardware.StorageCardSpec;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.rack.ServerSeats;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.TextKey;
import java.util.function.Supplier;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.Nullable;

/**
 * An item-handler view over the hardware of a Server item: the one held in a player's hand, for the Server assembly
 * GUI, or one a machine is building, as the Prebuilder does, by the same rules.
 */
public final class ServerHardwareHandler implements IItemHandlerModifiable {

    /*
     * Since the racks rework a server carries NO drives: its disks live in the rack's front-panel
     * hotswap slots (the chassis decides how many it cables).
     */
    public static final int MOBO = 0;
    public static final int CPU_START = 1;
    public static final int CPU = ServerSeats.MOST_PROCESSORS;
    public static final int RAM_START = 5;
    public static final int RAM = ServerSeats.MOST_MEMORY;
    public static final int GPU_START = 13;
    public static final int GPU = ServerSeats.MOST_CARDS;
    public static final int PSU = 19;
    /*
     * The two more seats of an AI Server's GPU baseboard, after the supply so every other server's slots keep their
     * places: its eight cards are the six expansion slots and these two (computers/docs/design/ai.md).
     */
    public static final int BASEBOARD_START = 20;
    public static final int BASEBOARD = 2;
    public static final int SLOTS = 22;

    private final Supplier<ItemStack> server;
    /* Told after every write, so whatever holds the server reads it afresh. */
    private final Runnable changed;

    public ServerHardwareHandler(final Player player, final InteractionHand hand) {
        this(() -> player.getItemInHand(hand), () -> { });
    }

    /** A view over {@code server} itself, a stack no player holds, which its writes change. */
    public ServerHardwareHandler(final ItemStack server) {
        this(() -> server, () -> { });
    }

    /**
     * A view over the server {@code server} gives, wherever it is held, such as a Floor Server's own; {@code changed}
     * is told after every write.
     */
    public ServerHardwareHandler(final Supplier<ItemStack> server, final Runnable changed) {
        this.server = server;
        this.changed = changed;
    }

    private ItemStack held() {
        return server.get();
    }

    private boolean writable() {
        return held().getItem() instanceof ServerItem;
    }

    private ItemContainerContents contents() {
        return ServerItem.hardware(held());
    }

    private void write(final NonNullList<ItemStack> items) {
        if (!writable()) {
            return; // the Server left the hand (picked up); ignore the write
        }
        held().set(ComputingComponents.SERVER_HARDWARE.get(), ItemContainerContents.fromItems(items));
        changed.run();
    }

    private NonNullList<ItemStack> snapshot() {
        final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        final ItemContainerContents current = contents();
        for (int i = 0; i < SLOTS && i < current.getSlots(); i++) {
            items.set(i, current.getStackInSlot(i).copy());
        }
        return items;
    }

    @Override
    public int getSlots() {
        return SLOTS;
    }

    @Override
    public ItemStack getStackInSlot(final int slot) {
        if (slot < 0) {
            return ItemStack.EMPTY;
        }
        final ItemContainerContents current = contents();
        return slot < current.getSlots() ? current.getStackInSlot(slot) : ItemStack.EMPTY;
    }

    @Override
    public void setStackInSlot(final int slot, final ItemStack stack) {
        if (slot < 0 || slot >= SLOTS) {
            return; // out-of-range write; ignore rather than throw on the backing list
        }
        final NonNullList<ItemStack> items = snapshot();
        items.set(slot, stack.copyWithCount(Math.min(stack.getCount(), 1)));
        write(items);
    }

    @Override
    public int getSlotLimit(final int slot) {
        return 1; // one component per slot
    }

    @Override
    public boolean isItemValid(final int slot, final ItemStack stack) {
        if (slot == MOBO) {
            /*
             * A server takes the boards its chassis' entry names, of the case's own era, like every other
             * computer's chassis: a server-class board for this mod's own. A server never declared takes none.
             */
            final MotherboardSpec board = HardwareRegistry.board(stack);
            final RackChassis chassis = ServerItem.chassisOf(held());
            return board != null && chassis != null && chassis.computer().takesBoard(board);
        }
        if (slot == PSU) {
            return HardwareRegistry.psu(stack) != null;
        }
        /*
         * A processor, memory or a card takes the board's socket, memory and bus, as in every other computer: a part
         * that cannot go in the board stays out of its slot rather than going in only to keep the server from
         * starting. With no board yet, anything of the kind is staged.
         */
        final MotherboardSpec board = HardwareRegistry.board(getStackInSlot(MOBO));
        if (offTheBoard(slot, board)) {
            return false;
        }
        if (slot >= CPU_START && slot < CPU_START + CPU) {
            final CpuSpec cpu = HardwareRegistry.cpu(stack);
            return cpu != null && PartFitting.cpuFits(cpu, board);
        }
        if (slot >= RAM_START && slot < RAM_START + RAM) {
            final RamSpec ram = HardwareRegistry.ram(stack);
            return ram != null && PartFitting.ramFits(ram, board);
        }
        if (slot >= GPU_START && slot < GPU_START + GPU) {
            /*
             * The expansion slots take a GPU, a storage card or a Network Anchor Card in any server; the fibre comes
             * into a rack through a Fibre Optic Interface, never a server's network card. The crafting co-processor
             * is the one card reserved to a chassis: it goes only in a Supercomputer Node, whose single expansion
             * slot exists for it, and accepting GPUs alone here left that slot unable to seat anything.
             */
            final IExpansionCardSpec card = HardwareRegistry.card(stack);
            if (card instanceof PhiCoprocessorSpec) {
                final RackChassis chassis = ServerItem.chassisOf(held());
                return chassis != null && chassis.isSupercomputerNode() && !holdsCoprocessorOutside(slot);
            }
            if (aiServer()) {
                return isBaseboardCard(card) && PartFitting.cardFits(card, board, HostScope.SERVER);
            }
            return isServerCard(card) && PartFitting.cardFits(card, board, HostScope.SERVER);
        }
        if (slot >= BASEBOARD_START && slot < BASEBOARD_START + BASEBOARD) {
            // Only an AI Server has the baseboard's last two seats, and they take its accelerator cards.
            final IExpansionCardSpec card = HardwareRegistry.card(stack);
            return aiServer() && isBaseboardCard(card) && PartFitting.cardFits(card, board, HostScope.SERVER);
        }
        return false;
    }

    /** The slots a server of {@code chassis} seats its cards in: an AI Server's baseboard holds two more. */
    public static int[] cardSlots(@Nullable final RackChassis chassis) {
        final boolean ai = chassis != null && chassis.isAiServer();
        final int[] slots = new int[GPU + (ai ? BASEBOARD : 0)];
        for (int i = 0; i < GPU; i++) {
            slots[i] = GPU_START + i;
        }
        for (int i = 0; ai && i < BASEBOARD; i++) {
            slots[GPU + i] = BASEBOARD_START + i;
        }
        return slots;
    }

    /**
     * Why {@code stack} stays out of {@code slot}, for the player holding it there: the rule of {@link #isItemValid}
     * it breaks, read in the order that method reads them; null when it goes in.
     */
    @Nullable
    public TextKey refusal(final int slot, final ItemStack stack) {
        if (stack.isEmpty() || isItemValid(slot, stack)) {
            return null;
        }
        if (slot == MOBO) {
            return HardwareRegistry.board(stack) != null ? PartRefusals.BOARD : PartRefusals.NOT_THIS_SLOT;
        }
        // A part of another kind is told only that: what a seat asks of its own kind says nothing of a fan or a supply.
        if (!ofTheSeatsKind(slot, stack)) {
            return PartRefusals.NOT_THIS_SLOT;
        }
        if (offTheBoard(slot, HardwareRegistry.board(getStackInSlot(MOBO)))) {
            return PartRefusals.NOT_ON_THE_BOARD;
        }
        if (slot >= CPU_START && slot < CPU_START + CPU) {
            return PartRefusals.CPU;
        }
        if (slot >= RAM_START && slot < RAM_START + RAM) {
            return PartRefusals.RAM;
        }
        if (slot >= GPU_START && slot < GPU_START + GPU) {
            final IExpansionCardSpec card = HardwareRegistry.card(stack);
            if (card instanceof PhiCoprocessorSpec) {
                final RackChassis chassis = ServerItem.chassisOf(held());
                return chassis != null && chassis.isSupercomputerNode() ? PartRefusals.ONE_PHI : PartRefusals.PHI;
            }
            if (aiServer()) {
                return isBaseboardCard(card) ? PartRefusals.CARD_BUS : PartRefusals.BASEBOARD_CARD;
            }
            return isServerCard(card) ? PartRefusals.CARD_BUS : PartRefusals.SERVER_CARD;
        }
        if (slot >= BASEBOARD_START && slot < BASEBOARD_START + BASEBOARD && aiServer()) {
            return isBaseboardCard(HardwareRegistry.card(stack)) ? PartRefusals.CARD_BUS
                    : PartRefusals.BASEBOARD_CARD;
        }
        return PartRefusals.NOT_THIS_SLOT;
    }

    /* Whether {@code stack} is the kind of part a socket or a slot of the board seats: a processor, memory, a card. */
    private static boolean ofTheSeatsKind(final int slot, final ItemStack stack) {
        if (slot >= CPU_START && slot < CPU_START + CPU) {
            return HardwareRegistry.cpu(stack) != null;
        }
        if (slot >= RAM_START && slot < RAM_START + RAM) {
            return HardwareRegistry.ram(stack) != null;
        }
        final boolean cardSeat = slot >= GPU_START && slot < GPU_START + GPU
                || slot >= BASEBOARD_START && slot < BASEBOARD_START + BASEBOARD;
        return cardSeat && HardwareRegistry.card(stack) != null;
    }

    /*
     * Whether {@code slot} is a processor's, a memory module's or a card's seat past the ones {@code board} and the
     * chassis have ({@link ServerSeats}), wired to nothing. With no board yet every seat is open, to stage parts in.
     */
    private boolean offTheBoard(final int slot, final @Nullable MotherboardSpec board) {
        final RackChassis chassis = ServerItem.chassisOf(held());
        if (board == null || chassis == null) {
            return false;
        }
        final ServerSeats seats = ServerSeats.of(chassis, board);
        if (slot >= CPU_START && slot < CPU_START + CPU) {
            return slot - CPU_START >= seats.processors();
        }
        if (slot >= RAM_START && slot < RAM_START + RAM) {
            return slot - RAM_START >= seats.memory();
        }
        return slot >= GPU_START && slot < GPU_START + GPU && slot - GPU_START >= seats.cards();
    }

    /* Whether the server being built is an AI Server, whose cards sit on a GPU baseboard. */
    private boolean aiServer() {
        final RackChassis chassis = ServerItem.chassisOf(held());
        return chassis != null && chassis.isAiServer();
    }

    /*
     * The kinds of card a server's expansion slots take, a bus that fits the board aside. A Network Anchor Card in
     * one keeps the chunks round its rack loaded (computers/docs/design/network.md).
     */
    private static boolean isServerCard(final @Nullable IExpansionCardSpec card) {
        return card instanceof GpuSpec || card instanceof StorageCardSpec || card instanceof AnchorCardSpec;
    }

    /*
     * The cards an AI Server's baseboard takes (computers/docs/design/ai.md): graphics and compute cards, and the
     * neural processor cards made for it; a Tallas HX1 serves its one model in a computer, not on a baseboard.
     */
    private static boolean isBaseboardCard(final @Nullable IExpansionCardSpec card) {
        return card instanceof GpuSpec || card instanceof NpuCardSpec npu && !Hx1Cards.isHx1(npu);
    }

    /**
     * Whether another expansion slot already carries a co-processor. A node seats exactly one: the
     * cluster counts nodes, not cards, and a second card would sit there contributing nothing.
     */
    private boolean holdsCoprocessorOutside(final int slot) {
        final ItemContainerContents current = contents();
        final int end = Math.min(current.getSlots(), GPU_START + GPU);
        for (int i = GPU_START; i < end; i++) {
            if (i != slot && HardwareRegistry.card(current.getStackInSlot(i)) instanceof PhiCoprocessorSpec) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack insertItem(final int slot, final ItemStack stack, final boolean simulate) {
        // A Server gone from the hand keeps nothing, so nothing is taken to be kept.
        if (!writable() || stack.isEmpty() || !isItemValid(slot, stack) || !getStackInSlot(slot).isEmpty()) {
            return stack;
        }
        if (!simulate) {
            setStackInSlot(slot, stack.copyWithCount(1));
        }
        return stack.getCount() > 1 ? stack.copyWithCount(stack.getCount() - 1) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
        final ItemStack existing = getStackInSlot(slot);
        // Nor is a part handed out of one, as it could not be taken off it.
        if (!writable() || existing.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        if (!simulate) {
            setStackInSlot(slot, ItemStack.EMPTY);
        }
        return existing.copyWithCount(1);
    }
}
