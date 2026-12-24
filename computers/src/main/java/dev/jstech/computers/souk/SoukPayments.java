/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.teracoin.Coldkeys;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.WalletFiles;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Paying OpenSouk (computers/docs/design/teracoin.md, "OpenSouk"): a check-out asks, and the computer's own Crypto
 * Wallet opens on the payment; nothing is paid until the player confirms there, with the wallet's PIN or on a
 * Coldkey's button. The TRC go at once to the site's escrow, and the order is made: a file's copy written into the
 * buyer's Downloads, items sent or waiting at a terminal, anything else held until the buyer confirms.
 */
public final class SoukPayments {

    private static final Map<Long, Request> REQUESTS = new HashMap<>();
    private static final SecureRandom RANDOM = new SecureRandom();
    /** How long a payment asked for waits for the wallet: five minutes. */
    public static final long WAIT_TICKS = 5L * 60L * 20L;
    /** The shortest PIN a wallet takes. */
    public static final int PIN_LEAST = 4;
    /** A Coldkey's answer: its right button signed, its left rejected (as the wallet's request counts them). */
    public static final int SIGNED = 1;
    public static final int REJECTED = 2;
    private static long nextId = 1L;

    private SoukPayments() {
    }

    /** Asks the computer at {@code host} to pay: the number the Crypto Wallet confirms it under. */
    public static long open(final Request request) {
        final long id = nextId++;
        REQUESTS.put(id, request.numbered(id));
        return id;
    }

    /** The payment numbered {@code id}, while it waits. */
    public static Optional<Request> waiting(final long id) {
        return Optional.ofNullable(REQUESTS.get(id));
    }

    /** The payment waiting on {@code host}, or null: what a Crypto Wallet opening on its own finds. */
    @Nullable
    public static Request on(final IHostAddress host) {
        for (final Request request : REQUESTS.values()) {
            if (request.host().equals(host)) {
                return request;
            }
        }
        return null;
    }

    /** Forgets the payments that waited too long, and every one as the world closes when {@code all}. */
    public static void forget(final long now, final boolean all) {
        REQUESTS.values().removeIf(request -> all || now - request.madeAt() > WAIT_TICKS);
    }

    /**
     * The Crypto Wallet confirms the payment numbered {@code id} from its wallet at {@code path} on {@code host}: with
     * {@code pin}, or a Coldkey's {@code answer} ({@link #SIGNED} or {@link #REJECTED}). What came of it.
     */
    public static Paid pay(final ServerLevel level, final IHostAddress hostPos, final IOsHost host,
                           final FileService files, final long id, final String path, final String pin,
                           final int answer) {
        final MinecraftServer server = level.getServer();
        final Request request = REQUESTS.get(id);
        if (request == null || !request.host().equals(hostPos)) {
            return Paid.GONE;
        }
        final TeracoinState chainState = TeracoinState.of(server);
        final Optional<WalletFiles.Wallet> wallet = Coldkeys.names(path)
                ? Coldkeys.read(host, path, chainState, RANDOM) : WalletFiles.read(files, path);
        if (wallet.isEmpty() || !wallet.get().address().equals(request.from())) {
            return Paid.NOT_YOURS;
        }
        if (Coldkeys.names(path)) {
            if (answer == REJECTED) {
                REQUESTS.remove(id);
                return Paid.REJECTED;
            }
            if (answer != SIGNED) {
                return Paid.SIGN_ON_COLDKEY;
            }
        } else {
            final Paid checked = checkPin(files, wallet.get(), pin);
            if (checked != Paid.PAID) {
                return checked;
            }
        }
        final Optional<SoukService.Site> site = SoukService.byId(server, request.site());
        final SoukSite state = site.map(found -> SoukService.state(server, found)).orElse(null);
        final SoukSite.Listing listing = state == null ? null : state.listing(request.listing());
        if (listing == null || !listing.open() || listing.kind() == SoukSite.Kind.ITEM
                && !SoukDelivery.inStock(level, site.get(), state, listing)) {
            REQUESTS.remove(id);
            return Paid.GONE;
        }
        final long now = server.overworld().getGameTime();
        final long dayTime = server.overworld().getDayTime();
        final TeracoinChain.SendResult sent = chainState.chain().send(request.from(), wallet.get().key(),
                state.escrow(), request.amount(), "OpenSouk: " + listing.title(), now, dayTime);
        chainState.setDirty();
        if (sent != TeracoinChain.SendResult.SENT) {
            return sent == TeracoinChain.SendResult.TOO_MUCH ? Paid.TOO_MUCH : Paid.NOT_YOURS;
        }
        REQUESTS.remove(id);
        final SoukSite.Order order = state.buy(listing.id(), request.buyer(), request.deliverTo(), request.from(),
                now, dayTime / SoukTicks.DAY_TICKS);
        if (order != null) {
            settle(level, site.get(), state, listing, order, host, files);
        }
        SoukState.of(server).noteChanges();
        return Paid.PAID;
    }

    /* What an order paid brings at once: a file's copy, items on their way, anything else held. */
    private static void settle(final ServerLevel level, final SoukService.Site site, final SoukSite state,
                               final SoukSite.Listing listing, final SoukSite.Order order, final IOsHost host,
                               final FileService files) {
        switch (order.kind()) {
            case FILE -> {
                state.filePaid(order.id());
                SoukFiles.save(host, files, listing.fileName(), listing.file());
            }
            case ITEM -> {
                final String terminal = SoukDelivery.terminalOf(order.deliverTo());
                if (!terminal.isEmpty()) {
                    state.atTerminal(order.id(), terminal);
                } else {
                    // A network not reached now is sent to again, every few seconds, until it is.
                    SoukDelivery.toBuyer(level, site, state, order);
                }
            }
            case OTHER -> {
            }
        }
    }

    /*
     * Checks {@code pin} against the wallet's, or makes it the wallet's PIN when it has none: none when it holds, else
     * the note to show.
     */
    private static Paid checkPin(final FileService files, final WalletFiles.Wallet wallet, final String pin) {
        if (pin.length() < PIN_LEAST) {
            return Paid.NO_PIN;
        }
        final String hash = SoukSessions.pinHash(wallet.address(), pin);
        final String kept = WalletFiles.pinOf(files, wallet.path());
        if (kept.isEmpty()) {
            return WalletFiles.setPin(files, wallet.path(), hash) ? Paid.PAID : Paid.NOT_WRITTEN;
        }
        return kept.equals(hash) ? Paid.PAID : Paid.WRONG_PIN;
    }

    /** What came of confirming a payment. */
    public enum Paid {
        PAID,
        /** It waited too long, or what it was for was sold or is in the site's storage no more. */
        GONE,
        NOT_YOURS,
        /** A Coldkey's payment waits for its button. */
        SIGN_ON_COLDKEY,
        REJECTED,
        /** No PIN typed, or one too short. */
        NO_PIN,
        WRONG_PIN,
        /** The wallet's file could not take its new PIN. */
        NOT_WRITTEN,
        TOO_MUCH
    }

    /**
     * A payment waiting for the wallet: the site, the name it was reached at, the listing, the account buying, the
     * wallet paying (its path on the computer and its address), what it pays, where the items go, the computer, and
     * the tick it was asked at.
     */
    public record Request(long id, String site, String urlHost, int listing, String buyer, String walletPath,
                          String from, long amount, String deliverTo, IHostAddress host, long madeAt) {

        Request numbered(final long number) {
            return new Request(number, site, urlHost, listing, buyer, walletPath, from, amount, deliverTo, host,
                    madeAt);
        }
    }
}
