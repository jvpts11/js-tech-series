/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.media.IDriveFront;
import dev.jstech.computers.registry.ComputingComponents;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.random.RandomGenerator;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/**
 * The Vaultis Coldkeys plugged into a computer (computers/docs/design/teracoin.md, "The cold wallet"): each one a
 * wallet the Crypto Wallet lists beside the files, by the port it is in, {@code coldkey:2} for USB 2. The first
 * computer that sees one gives it its Teracoin address; its key stays on the device, and a payment from it is signed
 * by pressing its buttons.
 */
public final class Coldkeys {

    /** What the path of a Coldkey's wallet starts with. */
    public static final String SCHEME = "coldkey:";
    /** The name a Coldkey goes by, unless it was given one at an anvil. */
    public static final String DEFAULT_NAME = "cold";

    private Coldkeys() {
    }

    /** Whether {@code path} names a Coldkey rather than a wallet's file. */
    public static boolean names(final String path) {
        return path.startsWith(SCHEME);
    }

    /** The path of the Coldkey in USB port {@code port}, from 1. */
    public static String pathOf(final int port) {
        return SCHEME + port;
    }

    /**
     * The Coldkeys plugged into {@code host}, each a wallet, the device given its address on Teracoin's chain the first
     * time a computer sees it, the chain saved with it from then on.
     */
    public static List<WalletFiles.Wallet> on(final IOsHost host, final TeracoinState state,
                                              final RandomGenerator random) {
        final List<WalletFiles.Wallet> out = new ArrayList<>();
        final List<Port> ports = portsOf(host);
        for (int port = 1; port <= ports.size(); port++) {
            if (ports.get(port - 1).stack().getItem() instanceof ColdkeyItem) {
                out.add(wallet(ports.get(port - 1), port, state, random));
            }
        }
        return out;
    }

    /** The Coldkey at {@code path} on {@code host}, or none when that port holds none. */
    public static Optional<WalletFiles.Wallet> read(final IOsHost host, final String path, final TeracoinState state,
                                                    final RandomGenerator random) {
        for (final WalletFiles.Wallet wallet : on(host, state, random)) {
            if (wallet.path().equals(path)) {
                return Optional.of(wallet);
            }
        }
        return Optional.empty();
    }

    /** The port a Coldkey's path names, or -1 for any other path. */
    public static int portOf(final String path) {
        if (!names(path)) {
            return -1;
        }
        try {
            return Integer.parseInt(path.substring(SCHEME.length()));
        } catch (final NumberFormatException wrong) {
            return -1;
        }
    }

    /** Notes the balance the Coldkey at {@code path} on {@code host} sees now, for its screen in the hand. */
    public static void saw(final IOsHost host, final String path, final long balance) {
        final int port = portOf(path);
        final List<Port> ports = portsOf(host);
        if (port >= 1 && port <= ports.size() && ports.get(port - 1).stack().getItem() instanceof ColdkeyItem
                && saw(ports.get(port - 1).stack(), balance)) {
            ports.get(port - 1).changed().run();
        }
    }

    /** Notes the balance a Coldkey sees now wherever it is plugged in, a shop's terminal too; whether it is news. */
    public static boolean saw(final ItemStack stack, final long balance) {
        final ColdkeyData data = stack.get(ComputingComponents.COLDKEY.get());
        if (data == null || data.lastSeen() == balance) {
            return false;
        }
        stack.set(ComputingComponents.COLDKEY.get(), data.seeing(balance));
        return true;
    }

    /**
     * The wallet a Coldkey keeps, where it is plugged in by {@code path}: it gets its address the first time it is
     * asked, wherever that is, a computer's port or a terminal's stick slot.
     */
    public static WalletFiles.Wallet walletOf(final ItemStack stack, final String path, final TeracoinChain chain,
                                              final RandomGenerator random) {
        ColdkeyData data = stack.get(ComputingComponents.COLDKEY.get());
        if (data == null) {
            final TeracoinChain.Keys keys = chain.createWallet(random);
            data = new ColdkeyData(keys.address(), keys.key(), 0L);
            stack.set(ComputingComponents.COLDKEY.get(), data);
        }
        return new WalletFiles.Wallet(path, name(stack), data.address(), data.key());
    }

    /* The USB ports of a computer's case, or of a Mainframe's I/O Modules one after another, as they are numbered. */
    private static List<Port> portsOf(final IOsHost host) {
        final List<Port> out = new ArrayList<>();
        if (host instanceof AbstractSmallComputerBlockEntity computer) {
            addPorts(out, computer.front(), host::markChanged);
        } else if (host instanceof AbstractModularCabinetBlockEntity cabinet) {
            for (final IoModuleBlockEntity module : cabinet.modules().of(IoModuleBlockEntity.class)) {
                addPorts(out, module, module::setChanged);
            }
        }
        return out;
    }

    private static void addPorts(final List<Port> out, final IDriveFront front, final Runnable changed) {
        for (int port = 0; port < front.ports(); port++) {
            out.add(new Port(front.stick(port), changed));
        }
    }

    private static WalletFiles.Wallet wallet(final Port at, final int port, final TeracoinState state,
                                             final RandomGenerator random) {
        final boolean fresh = !at.stack().has(ComputingComponents.COLDKEY.get());
        final WalletFiles.Wallet wallet = walletOf(at.stack(), pathOf(port), state.chain(), random);
        if (fresh) {
            // The chain keeps its key too: saved with the device alone, a wallet nobody could spend from would be left.
            state.setDirty();
            at.changed().run();
        }
        return wallet;
    }

    /* The name it goes by: the one an anvil gave it, cut to what a wallet may be called, or "cold". */
    private static String name(final ItemStack stack) {
        if (stack.has(DataComponents.CUSTOM_NAME)) {
            final String given = WalletFiles.cleanName(stack.getHoverName().getString());
            if (!given.isEmpty()) {
                return given.toLowerCase(Locale.ROOT);
            }
        }
        return DEFAULT_NAME;
    }

    /**
     * One USB port.
     *
     * @param stack   what is in it
     * @param changed tells the block the port is on that what is in it was written to
     */
    private record Port(ItemStack stack, Runnable changed) {
    }
}
