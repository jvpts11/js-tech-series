/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.CaseFront;
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.registry.ComputingComponents;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.random.RandomGenerator;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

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
        if (!(host instanceof AbstractSmallComputerBlockEntity computer)) {
            return out;
        }
        final CaseFront front = computer.front();
        for (int port = 1; port <= front.ports(); port++) {
            final ItemStack stack = front.held(CaseFront.BAYS + port - 1);
            if (stack.getItem() instanceof ColdkeyItem) {
                out.add(wallet(stack, port, state, random, computer));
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
        final ItemStack stack = stackAt(host, portOf(path));
        if (stack == null) {
            return;
        }
        final ColdkeyData data = stack.get(ComputingComponents.COLDKEY.get());
        if (data != null && data.lastSeen() != balance) {
            stack.set(ComputingComponents.COLDKEY.get(), data.seeing(balance));
            host.markChanged();
        }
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

    @Nullable
    private static ItemStack stackAt(final IOsHost host, final int port) {
        if (!(host instanceof AbstractSmallComputerBlockEntity computer) || port < 1
                || port > computer.front().ports()) {
            return null;
        }
        final ItemStack stack = computer.front().held(CaseFront.BAYS + port - 1);
        return stack.getItem() instanceof ColdkeyItem ? stack : null;
    }

    private static WalletFiles.Wallet wallet(final ItemStack stack, final int port, final TeracoinState state,
                                             final RandomGenerator random, final IOsHost host) {
        final boolean fresh = !stack.has(ComputingComponents.COLDKEY.get());
        final WalletFiles.Wallet wallet = walletOf(stack, pathOf(port), state.chain(), random);
        if (fresh) {
            // The chain keeps its key too: saved with the device alone, a wallet nobody could spend from would be left.
            state.setDirty();
            host.markChanged();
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
}
