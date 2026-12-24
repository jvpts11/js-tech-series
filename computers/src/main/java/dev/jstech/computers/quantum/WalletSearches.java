/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinSettings;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.core.uuid.NodeUuid;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The searches for a wallet's key (computers/docs/design/quantum.md): which wallets one can be made for, and asking a
 * network for it. An address is a hash of its wallet's public key, which stays unknown until the wallet signs
 * something; from then on a processor of enough logical qubits finds the key behind it. One that signs with ML-DSA is
 * never found, and the server's settings may keep every wallet safe.
 */
public final class WalletSearches {

    /** What stands in a search's way. */
    public enum Bar {
        /** Nothing. */
        NONE,
        /** The server's settings keep every wallet safe. */
        SWITCHED_OFF,
        /** The computer is on no network with a Mainframe running. */
        NO_NETWORK,
        /** It is written as no coin's address is, or no wallet was ever made with it. */
        NO_WALLET,
        /** Its wallet signs with ML-DSA. */
        QUANTUM_SAFE,
        /** Its wallet never signed anything, so its public key is not on the chain. */
        NOT_EXPOSED,
        /** No quantum computer of the network has a processor big enough, ready or not. */
        TOO_SMALL,
        /** The network searches for its key already. */
        SEARCHED
    }

    private WalletSearches() {
    }

    /** What stands in the way of a search for the key of {@code address} on {@code mainframe}'s network. */
    public static Bar bar(final ServerLevel level, final @Nullable MainframeBlockEntity mainframe,
                          final String address) {
        if (!TeracoinSettings.quantumAttacks()) {
            return Bar.SWITCHED_OFF;
        }
        if (mainframe == null || !mainframe.isRunning() || mainframe.networkUuid() == null) {
            return Bar.NO_NETWORK;
        }
        final Coin coin = Coin.of(address);
        final TeracoinChain chain = coin == null ? null : TeracoinState.of(level.getServer()).chain(coin);
        if (chain == null || !chain.knows(address)) {
            return Bar.NO_WALLET;
        }
        if (coin.quantumSafe(address)) {
            return Bar.QUANTUM_SAFE;
        }
        if (!chain.crackable(address)) {
            return Bar.NOT_EXPOSED;
        }
        if (!QuantumNetwork.of(level).couldTake(mainframe.networkUuid(), QuantumProblem.walletKey())) {
            return Bar.TOO_SMALL;
        }
        final QuantumTarget target = new QuantumTarget(coin, address);
        return mainframe.liveOperations().stream().anyMatch(each -> each instanceof CrackOperation crack
                && crack.target().equals(target)) ? Bar.SEARCHED : Bar.NONE;
    }

    /**
     * Sends the search for the key of {@code target} out on {@code mainframe}'s network, held for as long as it is
     * {@code wanted}; null when something stands in its way.
     *
     * @param label who asked for it
     * @param found hears the key as the search settles, or nothing when it found none
     */
    public static @Nullable CrackOperation search(final MainframeBlockEntity mainframe, final QuantumTarget target,
                                                  final String label, final BooleanSupplier wanted,
                                                  final Consumer<String> found) {
        if (!(mainframe.getLevel() instanceof ServerLevel server)
                || bar(server, mainframe, target.address()) != Bar.NONE) {
            return null;
        }
        return mainframe.submitNeural((level, network) -> new CrackOperation(level, network, target, label, wanted,
                found));
    }

    /**
     * Sends the search for the key of {@code target} out for the computer {@code node} of {@code mainframe}'s network,
     * which gets it as a wallet's file, saved with the world until then; null when something stands in its way.
     *
     * @param label the name the network's log has for the computer
     */
    static @Nullable CrackOperation searchFor(final MainframeBlockEntity mainframe, final QuantumTarget target,
                                              final String label, final NodeUuid node) {
        if (!(mainframe.getLevel() instanceof ServerLevel server)
                || bar(server, mainframe, target.address()) != Bar.NONE) {
            return null;
        }
        return mainframe.submitNeural((level, network) -> CrackOperation.forComputer(level, network, target, label,
                node));
    }
}
