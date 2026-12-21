/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.HouseParts;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.registry.ComputingComponents;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.Nullable;

/**
 * Rack computers built and ready to seat, for tests that need a working machine rather than the assembly that makes
 * one: the Standard board, CPU, RAM and supply, and whatever a kind of machine adds; the Advanced node with the
 * Advanced parts.
 */
public final class ServerStacks {

    private ServerStacks() {
    }

    /** A 1U server ready to run. */
    public static ItemStack defaultServer() {
        return built(ComputingModule.SERVER.get(), true, false);
    }

    /** A 2U storage server ready to run: the same board, CPU, RAM and supply as the default server. */
    public static ItemStack defaultStorageServer() {
        return built(ComputingModule.STORAGE_SERVER.get(), true, false);
    }

    /** A Standard AI Server ready to run: the default server's board, CPU, RAM and supply, its baseboard empty. */
    public static ItemStack defaultAiServer() {
        return built(ComputingModule.AI_SERVER.get(), true, false);
    }

    /** The default build of {@code machine} with {@code card} in its first card slot. */
    public static ItemStack withCard(final Item machine, final Item card) {
        return built(machine, true, card);
    }

    /**
     * An AI Server of {@code machine} built as the default one, with {@code cards} of {@code card} seated in its card
     * slots and then on its baseboard, as many as it has seats for.
     */
    public static ItemStack aiServerWithCards(final Item machine, final Item card, final int cards) {
        final ItemStack stack = built(machine, true, null);
        final NonNullList<ItemStack> hardware = NonNullList.withSize(ServerHardwareHandler.SLOTS, ItemStack.EMPTY);
        final ItemContainerContents held = stack.get(ComputingComponents.SERVER_HARDWARE.get());
        if (held != null) {
            held.copyInto(hardware);
        }
        final int[] seats = ServerHardwareHandler.cardSlots(ServerItem.chassisOf(stack));
        for (int i = 0; i < Math.min(cards, seats.length); i++) {
            hardware.set(seats[i], new ItemStack(card));
        }
        stack.set(ComputingComponents.SERVER_HARDWARE.get(), ItemContainerContents.fromItems(hardware));
        return stack;
    }

    /** The default storage server with a Vaultis Array PCI-e 3.0 in its first card slot, so its drives form arrays. */
    public static ItemStack raidStorageServer() {
        return withCard(ComputingModule.STORAGE_SERVER.get(), ComputingModule.VAULTIS_ARRAY_PCIE3.get());
    }

    /** A server with everything but a processor, which cannot pass its self-test. */
    public static ItemStack cpulessServer() {
        return built(ComputingModule.SERVER.get(), false, false);
    }

    /** A node ready to run: board, CPU, RAM, supply, and the entry crafting co-processor in its slot. */
    public static ItemStack defaultSupercomputerNode() {
        return built(ComputingModule.SUPERCOMPUTER_NODE.get(), true, true);
    }

    /**
     * An Advanced node ready to run: the era's server board, an Epic, DDR4, the Phi 9000 and a Tessera H100 in its
     * accelerator sleds, and a supply for them.
     */
    public static ItemStack advancedSupercomputerNode() {
        final ItemStack stack = new ItemStack(ComputingModule.ADVANCED_SUPERCOMPUTER_NODE.get());
        final NonNullList<ItemStack> hardware = NonNullList.withSize(ServerHardwareHandler.SLOTS, ItemStack.EMPTY);
        hardware.set(ServerHardwareHandler.MOBO, new ItemStack(HardwareItems.MOTHERBOARD_EEB_A_SP3.get()));
        hardware.set(ServerHardwareHandler.CPU_START, new ItemStack(HardwareItems.CPU_VELOCION_EPIC_7251.get()));
        hardware.set(ServerHardwareHandler.RAM_START, new ItemStack(HardwareItems.RAM_DDR4_16384.get()));
        hardware.set(ServerHardwareHandler.GPU_START, new ItemStack(ComputingModule.PHI_9000.get()));
        hardware.set(ServerHardwareHandler.GPU_START + 1, new ItemStack(HardwareItems.GPU_TESSERA_H100.get()));
        hardware.set(ServerHardwareHandler.PSU, new ItemStack(HardwareItems.PSU_1200P.get()));
        stack.set(ComputingComponents.SERVER_HARDWARE.get(), ItemContainerContents.fromItems(hardware));
        return stack;
    }

    /**
     * Gives {@code server}, a server already held where it stands, such as a Floor Server's, the default server's
     * parts: the board, a processor, memory and a supply, in place of whatever it had.
     */
    public static void fillDefault(final ItemStack server) {
        server.set(ComputingComponents.SERVER_HARDWARE.get(),
                built(ComputingModule.SERVER.get(), true, (Item) null).get(ComputingComponents.SERVER_HARDWARE.get()));
    }

    /**
     * A Pakard NS16200 built as it runs: Pakard's zx2 board, one Itanium 2 9050, a DDR2 module and a supply of its
     * era, with no drives, so it runs no system.
     */
    public static ItemStack ns16200() {
        final ItemStack stack = new ItemStack(ComputingModule.PAKARD_NS16200.get());
        final NonNullList<ItemStack> hardware = NonNullList.withSize(ServerHardwareHandler.SLOTS, ItemStack.EMPTY);
        hardware.set(ServerHardwareHandler.MOBO, new ItemStack(HouseParts.PAKARD_BOARD_ZX2.get()));
        hardware.set(ServerHardwareHandler.CPU_START, new ItemStack(HouseParts.CPU_INTEGRA_ITANIC_2_9050.get()));
        hardware.set(ServerHardwareHandler.RAM_START, new ItemStack(HardwareItems.RAM_DDR2_2048.get()));
        hardware.set(ServerHardwareHandler.PSU, new ItemStack(HardwareItems.PSU_450B.get()));
        stack.set(ComputingComponents.SERVER_HARDWARE.get(), ItemContainerContents.fromItems(hardware));
        return stack;
    }

    private static ItemStack built(final Item machine, final boolean withCpu, final boolean withPhi) {
        return built(machine, withCpu, withPhi ? ComputingModule.PHI_5100.get() : null);
    }

    private static ItemStack built(final Item machine, final boolean withCpu, @Nullable final Item card) {
        final ItemStack stack = new ItemStack(machine);
        final NonNullList<ItemStack> hardware = NonNullList.withSize(ServerHardwareHandler.SLOTS, ItemStack.EMPTY);
        hardware.set(ServerHardwareHandler.MOBO, new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get()));
        if (withCpu) {
            hardware.set(ServerHardwareHandler.CPU_START, new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
        }
        hardware.set(ServerHardwareHandler.RAM_START, new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        if (card != null) {
            hardware.set(ServerHardwareHandler.GPU_START, new ItemStack(card));
        }
        hardware.set(ServerHardwareHandler.PSU, new ItemStack(ComputingModule.PSU_650G.get()));
        stack.set(ComputingComponents.SERVER_HARDWARE.get(), ItemContainerContents.fromItems(hardware));
        return stack;
    }
}
