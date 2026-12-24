/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.security.SecureRandom;
import java.util.Optional;
import java.util.random.RandomGenerator;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The computer that asked for a wallet's key (computers/docs/design/quantum.md), told by its node: a server in a rack
 * is that server whatever the rack's screen shows by the time the key is found, and a world opened again finds the
 * same one. It waits for the key while it is on, and gets it as a wallet's file.
 */
@TextHolder
final class KeyAsker {

    private final ServerLevel level;
    private final NetworkUuid network;
    private final NodeUuid node;
    /* It as it was last seen on its network, or null before it was. */
    @Nullable
    private NetworkHosts.Host seen;
    private int ticks;
    private boolean off;

    /* How often it is looked for, in ticks. */
    private static final int LOOK_EVERY = 20;
    /* The letters of an address a found wallet's file is named by, its start left out as every one has it. */
    private static final int NAMED_FROM = 5;
    private static final int NAMED_TO = 13;
    /* How many files of one name it numbers before it gives a folder up. */
    private static final int MOST_NAMES = 9;
    static final TextKey OUT_OF_REACH = TextKey.of("jsc.operation.failure.key_asker_out_of_reach",
            "the key is found, and waits for the computer that asked to be in reach");
    static final TextKey NO_ROOM = TextKey.of("jsc.operation.failure.key_no_room",
            "the key is found, and waits for room for its file on %s's disk, or on a USB stick in it");
    private static final RandomGenerator RANDOM = new SecureRandom();

    KeyAsker(final ServerLevel level, final NetworkUuid network, final NodeUuid node) {
        this.level = level;
        this.network = network;
        this.node = node;
    }

    /** The name the wallet's file of {@code target} is given, without its ending. */
    static String fileName(final QuantumTarget target) {
        return target.address().substring(NAMED_FROM, NAMED_TO);
    }

    NodeUuid node() {
        return node;
    }

    /** Whether it still waits for the key, asked each tick: switched off it does not, only out of sight it does. */
    boolean waits() {
        if (ticks++ % LOOK_EVERY == 0) {
            final NetworkHosts.Host now = found().orElse(null);
            off = now != null ? !runs(now) : seen != null && seen.present() && !runs(seen);
            seen = now != null ? now : seen;
        }
        return !off;
    }

    /**
     * Saves the {@code key} found for {@code target} as a wallet's file on it, and says what kept it from that, or
     * nothing: out of reach, or with no room on its system disk nor on a stick in it. A wallet's file always has a
     * Teracoin address: one found on Ethera's chain is kept beside a new one, the two written at once.
     */
    OperationFailure keep(final QuantumTarget target, final String key) {
        final Optional<NetworkHosts.Host> now = found();
        final IOsHost host = now.flatMap(NetworkHosts.Host::osHost).orElse(null);
        if (host == null || host.services() == null || host.services().files() == null) {
            return OperationFailure.of(OUT_OF_REACH);
        }
        return host.asItself(() -> saved(host, target, key)) ? OperationFailure.NONE
                : OperationFailure.of(NO_ROOM, now.get().hostname());
    }

    private boolean saved(final IOsHost host, final QuantumTarget target, final String key) {
        final FileService files = host.services().files();
        for (final WalletFiles.Wallet wallet : WalletFiles.all(files, host)) {
            if (wallet.addressOf(target.coin()).equals(target.address()) && wallet.keyOf(target.coin()).equals(key)) {
                return true;
            }
        }
        final TeracoinChain.Keys found = new TeracoinChain.Keys(target.address(), key);
        final boolean teracoin = target.coin() == Coin.TRC;
        final TeracoinState state = TeracoinState.of(level.getServer());
        final TeracoinChain.Keys kept = teracoin ? found : state.chain().createWallet(RANDOM);
        final String text = WalletFiles.content(kept, teracoin ? null : found);
        final char stick = WalletFiles.copyDrive(files);
        final boolean written = written(files, WalletFiles.folder(host), fileName(target), text)
                || stick != 0 && written(files, stick + ":/", fileName(target), text);
        if (!teracoin) {
            if (!written) {
                state.chain().forget(kept.address());
            }
            state.setDirty();
        }
        if (written) {
            JscEvents.awardHost(host, JscEvents.WALLET_CRACKED, "");
        }
        return written;
    }

    /* Writes {@code text} as a wallet in {@code folder}, under {@code name} or the next free one after it. */
    private static boolean written(final FileService files, final String folder, final String name,
                                   final String text) {
        if (!files.folderExists(folder)) {
            files.makeFolder(folder);
        }
        for (int n = 1; n <= MOST_NAMES; n++) {
            final String path = WalletFiles.pathOf(folder, n == 1 ? name : name + "-" + n);
            if (!files.exists(path)) {
                return files.write(path, text);
            }
        }
        return false;
    }

    private Optional<NetworkHosts.Host> found() {
        return HostIndex.nodeOf(level, network, node);
    }

    private static boolean runs(final NetworkHosts.Host host) {
        return host.osHost().map(IOsHost::isRunning).orElse(false);
    }
}
