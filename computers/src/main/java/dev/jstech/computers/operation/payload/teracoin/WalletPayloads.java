/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.teracoin;

import dev.jstech.computers.client.os.CryptoWalletApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.souk.SoukPayments;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.Coldkeys;
import dev.jstech.computers.teracoin.LedgerEntry;
import dev.jstech.computers.teracoin.Staking;
import dev.jstech.computers.teracoin.StakingPool;
import dev.jstech.computers.teracoin.StakingPools;
import dev.jstech.computers.teracoin.TeracoinAddress;
import dev.jstech.computers.teracoin.TeracoinAwards;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Validator;
import dev.jstech.computers.teracoin.ValidatorKeys;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.computers.teracoin.WalletKey;
import dev.jstech.computers.teracoin.WalletPrinting;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.time.GameCalendar;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * The Crypto Wallet's requests, answered by the computer it runs on (computers/docs/design/teracoin.md): the wallets
 * the computer sees, a new wallet written to its disk, a send, printing paid from a wallet, and on Ethera its staking:
 * a new validator with its key file, a staking pool joined or left, a validator sent out. The computer reads the
 * wallet's keys from its file for every request; no key leaves the server.
 */
public final class WalletPayloads {

    /*
     * What a new wallet's key is drawn from. A generator of java.base: the default one lives in the jdk.random module,
     * which not every Java runtime brings, and the mod failed to load where it was missing.
     */
    private static final RandomGenerator RANDOM = new SecureRandom();
    /* The movements a wallet's history lists at most. */
    private static final int HISTORY = WalletStatePayload.MOST_MOVES;
    private static final StableIds<Coin> COINS = StableIds.of(Coin.class);
    /** A send's count when the Coldkey it comes from was signed on its buttons. */
    public static final int SIGNED = 1;
    /** A send's count when the Coldkey's left button rejected it. */
    public static final int REJECTED = 2;
    /** A new wallet's count when it is to sign with ML-DSA. */
    public static final int QUANTUM_SAFE = 1;

    private WalletPayloads() {
    }

    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, WalletRequestPayload.TYPE, WalletRequestPayload.STREAM_CODEC,
                ComputerAccess.machine(WalletRequestPayload::hostPos), WalletPayloads::handle);
        registrar.playToClient(WalletStatePayload.TYPE, WalletStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> CryptoWalletApp.accept(payload)));
    }

    /**
     * The wallet at {@code path} on {@code host}, the computer at {@code hostPos}, or its first when the path holds
     * none, on {@code coin}, as its window shows it. A wallet first shown on Ethera gets its Ethera address then,
     * written into its file.
     */
    public static WalletStatePayload state(final ServerLevel level, final IHostAddress hostPos, final IOsHost host,
                                           final FileService files, final String path, final int note,
                                           final Coin coin) {
        final TeracoinState state = TeracoinState.of(level.getServer());
        final TeracoinChain chain = state.chain(coin);
        List<WalletFiles.Wallet> found = all(files, host, state);
        Optional<WalletFiles.Wallet> shown = path.isEmpty() ? Optional.empty() : read(host, files, path, state);
        if (shown.isEmpty() && !found.isEmpty()) {
            shown = Optional.of(found.get(0));
        }
        // A Coldkey keeps a Teracoin key alone: on Ethera it is not a wallet at all.
        if (coin == Coin.ETA && shown.isPresent() && !shown.get().hasEthera()
                && !Coldkeys.names(shown.get().path())) {
            final WalletFiles.Wallet wallet = shown.get();
            final Optional<TeracoinChain.Keys> had = etheraOf(state, wallet, found);
            // Its Ethera key signs as its Teracoin one does.
            final TeracoinChain.Keys keys = had.isPresent() ? had.get()
                    : state.ethera().createWallet(drawnFrom(wallet.key()), Coin.TRC.quantumSafe(wallet.address()));
            final Optional<WalletFiles.Wallet> written = WalletFiles.addEthera(files, wallet, keys);
            if (written.isPresent()) {
                shown = written;
                writeToCopies(files, wallet, keys, found);
                found = all(files, host, state);
            } else if (had.isEmpty()) {
                state.ethera().forget(keys.address());
            }
            state.setDirty();
        }
        if (shown.isPresent() && Coldkeys.names(shown.get().path())) {
            Coldkeys.saw(host, shown.get().path(), state.chain().balance(shown.get().address()));
        }
        final List<WalletStatePayload.Wallet> wallets = new ArrayList<>();
        for (final WalletFiles.Wallet wallet : found) {
            final String address = wallet.addressOf(coin);
            wallets.add(new WalletStatePayload.Wallet(wallet.path(), wallet.file(), address,
                    address.isEmpty() ? 0L : chain.balance(address), WalletKey.of(chain, address)));
        }
        final boolean offers = offersQuantumSafe(host);
        final String newFolder = FileService.shown(host, WalletFiles.folder(host));
        final WalletStatePayload.Current current = shown.filter(wallet -> !wallet.addressOf(coin).isEmpty())
                .map(wallet -> new WalletStatePayload.Current(wallet.path(), wallet.file(),
                        Coldkeys.names(wallet.path()) ? "USB " + Coldkeys.portOf(wallet.path())
                                : FileService.shown(host, WalletFiles.folderOf(wallet.path())), wallet.addressOf(coin),
                        chain.balance(wallet.addressOf(coin)), chain.pendingIn(wallet.addressOf(coin)), newFolder,
                        WalletFiles.copyDrive(files), note, Coldkeys.portOf(wallet.path()), offers))
                .orElse(WalletStatePayload.Current.none(newFolder, WalletFiles.copyDrive(files), note, offers));
        final List<WalletStatePayload.Move> moves = new ArrayList<>();
        if (current.any()) {
            for (final LedgerEntry entry : chain.history(current.address(), HISTORY)) {
                moves.add(move(chain, entry, current.address()));
            }
        }
        final long worldDays = level.getServer().overworld().getDayTime() / GameCalendar.DAY_TICKS;
        final WalletStatePayload.Staking staking = coin == Coin.ETA && current.any()
                ? staking(level, host, state.staking(), current.address()) : WalletStatePayload.Staking.NONE;
        return new WalletStatePayload(hostPos,
                new WalletStatePayload.Chain(chain.height(), chain.difficulty(worldDays), chain.nextReward(),
                        chain.blocksToHalving()), current, wallets, moves,
                shown.map(wallet -> WalletPrinting.state(level, host, wallet)).orElse(WalletStatePayload.Print.NONE),
                coin.id(), staking);
    }

    /**
     * Does what {@code payload} asks of the computer it names, for {@code player}, and the wallet's state after; null
     * when the computer is gone or has no files.
     */
    @Nullable
    public static WalletStatePayload answer(final WalletRequestPayload payload, final ServerPlayer player,
                                            final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost host) || host.services() == null
                || host.services().files() == null) {
            return null;
        }
        final FileService files = host.services().files();
        final TeracoinState state = TeracoinState.of(level.getServer());
        final Coin coin = COINS.byId(payload.coin(), Coin.TRC);
        String path = payload.wallet();
        int note = WalletStatePayload.NOTE_NONE;
        switch (payload.action()) {
            case WalletRequestPayload.CREATE -> {
                final String name = WalletFiles.cleanName(payload.text());
                if (name.isEmpty()) {
                    note = WalletStatePayload.NOTE_NO_NAME;
                    break;
                }
                final String folder = payload.other().isBlank() ? WalletFiles.folder(host) : payload.other();
                final char copyTo = payload.amount() == 1L ? WalletFiles.copyDrive(files) : 0;
                // The drive's file of that name may be the only copy of another wallet: it is never written over.
                if (files.exists(WalletFiles.pathOf(folder.replace('\\', '/'), name))
                        || copyTo != 0 && files.exists(WalletFiles.copyPath(copyTo, name))) {
                    note = WalletStatePayload.NOTE_NAME_TAKEN;
                    break;
                }
                final TeracoinChain.Keys keys = state.chain().createWallet(RANDOM,
                        payload.count() == QUANTUM_SAFE && offersQuantumSafe(host));
                state.setDirty();
                final String written = WalletFiles.write(files, folder.replace('\\', '/'), name, keys, copyTo);
                if (written == null) {
                    state.chain().forget(keys.address());
                    note = WalletStatePayload.NOTE_NOT_WRITTEN;
                } else {
                    path = written;
                    note = copyTo != 0 && !files.exists(WalletFiles.copyPath(copyTo, name))
                            ? WalletStatePayload.NOTE_NOT_COPIED : WalletStatePayload.NOTE_CREATED;
                    TeracoinAwards.walletMade(player, keys.address());
                }
            }
            case WalletRequestPayload.SEND -> note = send(level, player, host, files, state, payload, coin);
            case WalletRequestPayload.PRINT, WalletRequestPayload.AUTO_PRINT ->
                    note = WalletPrinting.act(level, host, files, payload);
            case WalletRequestPayload.DEPOSIT -> note = deposit(level, files, state, payload);
            case WalletRequestPayload.JOIN_POOL -> note = joinPool(level, player, host, files, state, payload);
            case WalletRequestPayload.LEAVE_POOL -> note = leavePool(level, files, state, payload);
            case WalletRequestPayload.EXIT -> note = exit(level, files, state, payload);
            case WalletRequestPayload.PAY -> note = switch (SoukPayments.pay(level, payload.hostPos(), host, files,
                    payload.amount(), payload.wallet(), payload.text(), payload.count())) {
                case PAID -> WalletStatePayload.NOTE_PAID;
                case GONE -> WalletStatePayload.NOTE_PAY_GONE;
                case NOT_YOURS -> WalletStatePayload.NOTE_NOT_YOURS;
                case SIGN_ON_COLDKEY -> WalletStatePayload.NOTE_SIGN_ON_COLDKEY;
                case REJECTED -> WalletStatePayload.NOTE_REJECTED;
                case NO_PIN -> WalletStatePayload.NOTE_NO_PIN;
                case WRONG_PIN -> WalletStatePayload.NOTE_WRONG_PIN;
                case NOT_WRITTEN -> WalletStatePayload.NOTE_NOT_WRITTEN;
                case TOO_MUCH -> WalletStatePayload.NOTE_TOO_MUCH;
            };
            default -> {
            }
        }
        return state(level, payload.hostPos(), host, files, path, note, coin);
    }

    /*
     * The Ethera address and key {@code wallet} has already: those of another copy of it among {@code found}, or those
     * its Teracoin key gives, once the chain has made them for a copy that is not here now.
     */
    private static Optional<TeracoinChain.Keys> etheraOf(final TeracoinState state, final WalletFiles.Wallet wallet,
                                                         final List<WalletFiles.Wallet> found) {
        for (final WalletFiles.Wallet copy : found) {
            if (copy.hasEthera() && sameWallet(copy, wallet) && owns(state, copy)) {
                return Optional.of(new TeracoinChain.Keys(copy.etaAddress(), copy.etaKey()));
            }
        }
        // Drawn in the order the chain draws a new wallet: its address, then its key.
        final RandomGenerator drawn = drawnFrom(wallet.key());
        final String address = Coin.ETA.create(drawn, Coin.TRC.quantumSafe(wallet.address()));
        final String key = TeracoinAddress.key(drawn);
        return state.ethera().owns(address, key) ? Optional.of(new TeracoinChain.Keys(address, key))
                : Optional.empty();
    }

    /* Writes Ethera's {@code keys} into every other copy of {@code wallet} in sight that has none, a stick's too. */
    private static void writeToCopies(final FileService files, final WalletFiles.Wallet wallet,
                                      final TeracoinChain.Keys keys, final List<WalletFiles.Wallet> found) {
        for (final WalletFiles.Wallet copy : found) {
            if (!copy.hasEthera() && sameWallet(copy, wallet) && !copy.path().equals(wallet.path())
                    && !Coldkeys.names(copy.path())) {
                WalletFiles.addEthera(files, copy, keys);
            }
        }
    }

    /* Whether two files hold one Teracoin wallet, key and all: an address alone is text anybody may write. */
    private static boolean sameWallet(final WalletFiles.Wallet one, final WalletFiles.Wallet other) {
        return one.address().equals(other.address()) && one.key().equals(other.key());
    }

    /*
     * The draws a wallet's Ethera address and key are made of: from its Teracoin key and nothing else, so a copy of the
     * wallet made before it was ever switched to Ethera comes to the same address, and what is on it is not lost with
     * the file it was first switched in.
     */
    private static RandomGenerator drawnFrom(final String key) {
        final long[] draws = {0L};
        return () -> {
            try {
                return ByteBuffer.wrap(MessageDigest.getInstance("SHA-256")
                        .digest(("ethera/" + key + "/" + draws[0]++).getBytes(StandardCharsets.UTF_8))).getLong();
            } catch (final NoSuchAlgorithmException impossible) {
                throw new IllegalStateException("every Java runtime has SHA-256", impossible);
            }
        };
    }

    /* Whether {@code host} makes wallets that sign with ML-DSA: a computer of the Exa or later. */
    private static boolean offersQuantumSafe(final IOsHost host) {
        final Era era = host.displayEra();
        return era != null && era.isAtLeast(HardwareEra.EXA);
    }

    private static void handle(final WalletRequestPayload payload, final ServerPlayer player, final ServerLevel level) {
        final WalletStatePayload answered = answer(payload, player, level);
        if (answered != null) {
            PacketDistributor.sendToPlayer(player, answered);
        }
    }

    private static int send(final ServerLevel level, final ServerPlayer player, final IOsHost host,
                            final FileService files, final TeracoinState state, final WalletRequestPayload payload,
                            final Coin coin) {
        final Optional<WalletFiles.Wallet> wallet = read(host, files, payload.wallet(), state);
        if (wallet.isEmpty() || wallet.get().addressOf(coin).isEmpty()) {
            return WalletStatePayload.NOTE_NOT_YOURS;
        }
        // A Coldkey signs on the device: a send not yet signed on its buttons waits for them.
        if (Coldkeys.names(wallet.get().path()) && payload.count() != SIGNED) {
            return payload.count() == REJECTED ? WalletStatePayload.NOTE_REJECTED
                    : WalletStatePayload.NOTE_SIGN_ON_COLDKEY;
        }
        final String to = payload.text().trim();
        if (!coin.valid(to)) {
            return WalletStatePayload.NOTE_BAD_ADDRESS;
        }
        final String from = wallet.get().addressOf(coin);
        final TeracoinChain.SendResult sent = state.chain(coin).send(from, wallet.get().keyOf(coin), to,
                payload.amount(), payload.other().trim(), level.getServer().overworld().getGameTime(),
                level.getServer().overworld().getDayTime());
        state.setDirty();
        if (sent == TeracoinChain.SendResult.SENT && coin == Coin.TRC) {
            TeracoinAwards.sent(player, from, to);
        }
        return switch (sent) {
            case SENT -> WalletStatePayload.NOTE_SENT;
            case NOT_YOURS -> WalletStatePayload.NOTE_NOT_YOURS;
            case BAD_ADDRESS -> WalletStatePayload.NOTE_BAD_ADDRESS;
            case MISTYPED -> WalletStatePayload.NOTE_MISTYPED;
            case NOTHING -> WalletStatePayload.NOTE_NOTHING;
            case TOO_MUCH -> WalletStatePayload.NOTE_TOO_MUCH;
        };
    }

    /* Stakes 32 ETA from the wallet as a new validator and writes its key file beside the wallet. */
    private static int deposit(final ServerLevel level, final FileService files, final TeracoinState state,
                               final WalletRequestPayload payload) {
        final Optional<WalletFiles.Wallet> wallet = WalletFiles.read(files, payload.wallet());
        if (wallet.isEmpty() || !wallet.get().hasEthera()) {
            return WalletStatePayload.NOTE_NOT_YOURS;
        }
        final String address = wallet.get().etaAddress();
        final int number = state.staking().nextNumber(address);
        final String keyFile = ValidatorKeys.reserve(files, WalletFiles.folderOf(wallet.get().path()), number);
        if (keyFile == null) {
            return WalletStatePayload.NOTE_NOT_WRITTEN;
        }
        final Validator made = state.staking().deposit(state.ethera(), address, wallet.get().etaKey(), number,
                level.getServer().overworld().getGameTime(), level.getServer().overworld().getDayTime(), RANDOM);
        if (made == null) {
            files.delete(keyFile);
            return WalletStatePayload.NOTE_CANNOT_STAKE;
        }
        state.setDirty();
        ValidatorKeys.fill(files, keyFile, made.index(), made.secret());
        return WalletStatePayload.NOTE_DEPOSITED;
    }

    private static int joinPool(final ServerLevel level, final ServerPlayer player, final IOsHost host,
                                final FileService files, final TeracoinState state,
                                final WalletRequestPayload payload) {
        final Optional<WalletFiles.Wallet> wallet = WalletFiles.read(files, payload.wallet());
        if (wallet.isEmpty() || !wallet.get().hasEthera()) {
            return WalletStatePayload.NOTE_NOT_YOURS;
        }
        if (!owns(state, wallet.get())) {
            return WalletStatePayload.NOTE_NOT_YOURS;
        }
        if (!poolOnNetwork(level, host, payload.text())) {
            return WalletStatePayload.NOTE_NO_POOL;
        }
        // The pool's panel names its stakers by the player who staked, as its owner knows them.
        state.own(wallet.get().etaAddress(), player.getUUID());
        final boolean joined = state.staking().join(state.ethera(), payload.text(), wallet.get().etaAddress(),
                wallet.get().etaKey(), payload.amount(), level.getServer().overworld().getGameTime(),
                level.getServer().overworld().getDayTime(), RANDOM);
        state.setDirty();
        return joined ? WalletStatePayload.NOTE_JOINED : WalletStatePayload.NOTE_CANNOT_STAKE;
    }

    private static int leavePool(final ServerLevel level, final FileService files, final TeracoinState state,
                                 final WalletRequestPayload payload) {
        final Optional<WalletFiles.Wallet> wallet = WalletFiles.read(files, payload.wallet());
        if (wallet.isEmpty() || !wallet.get().hasEthera() || !owns(state, wallet.get())) {
            return WalletStatePayload.NOTE_NOT_YOURS;
        }
        final boolean leaving = state.staking().leave(state.ethera(), payload.text(), wallet.get().etaAddress(),
                level.getServer().overworld().getGameTime(), level.getServer().overworld().getDayTime());
        state.setDirty();
        return leaving ? WalletStatePayload.NOTE_LEAVING : WalletStatePayload.NOTE_NO_POOL;
    }

    private static int exit(final ServerLevel level, final FileService files, final TeracoinState state,
                            final WalletRequestPayload payload) {
        final Optional<WalletFiles.Wallet> wallet = WalletFiles.read(files, payload.wallet());
        if (wallet.isEmpty() || !wallet.get().hasEthera() || !owns(state, wallet.get())) {
            return WalletStatePayload.NOTE_NOT_YOURS;
        }
        final boolean out = state.staking().exit(payload.count(), wallet.get().etaAddress(),
                level.getServer().overworld().getGameTime());
        state.setDirty();
        return out ? WalletStatePayload.NOTE_EXITING : WalletStatePayload.NOTE_CANNOT_EXIT;
    }

    /* Whether the wallet's Ethera key is that address': a wallet's file is text, and anybody may write another's in. */
    private static boolean owns(final TeracoinState state, final WalletFiles.Wallet wallet) {
        return state.ethera().owns(wallet.etaAddress(), wallet.etaKey());
    }

    /** The computer's wallets: its wallets' files, then the Coldkeys in its USB ports. */
    public static List<WalletFiles.Wallet> all(final FileService files, final IOsHost host,
                                               final TeracoinState state) {
        final List<WalletFiles.Wallet> out = new ArrayList<>(WalletFiles.all(files, host));
        out.addAll(Coldkeys.on(host, state, RANDOM));
        return out;
    }

    /** The wallet at {@code path}: a Coldkey in a USB port, or a wallet's file. */
    public static Optional<WalletFiles.Wallet> read(final IOsHost host, final FileService files, final String path,
                                                    final TeracoinState state) {
        return Coldkeys.names(path) ? Coldkeys.read(host, path, state, RANDOM) : WalletFiles.read(files, path);
    }

    /* Whether the pool {@code id} runs on a server of the computer's network. */
    private static boolean poolOnNetwork(final ServerLevel level, final IOsHost host, final String id) {
        for (final StakingPool pool : StakingPools.of(level, host.networkUuid())) {
            if (pool.id().equals(id)) {
                return true;
            }
        }
        return false;
    }

    /* What the Staking tab shows for the wallet of {@code address}. */
    private static WalletStatePayload.Staking staking(final ServerLevel level, final IOsHost host,
                                                      final Staking staking, final String address) {
        final long now = level.getServer().overworld().getGameTime();
        final List<WalletStatePayload.ValidatorRow> rows = new ArrayList<>();
        for (final Validator one : staking.of(address)) {
            rows.add(new WalletStatePayload.ValidatorRow(one.number(), one.index(), one.signer(),
                    one.signerAddress(), one.balance(), one.status().id(), staking.queueAhead(one.index()),
                    one.uptimePermille(), one.leavesAt() < 0L ? -1L : Math.max(0L, one.leavesAt() - now),
                    one.slashedSlot(), one.slashedBy(), staking.epochReward(one.balance())));
        }
        final List<WalletStatePayload.PoolRow> pools = new ArrayList<>();
        for (final StakingPool pool : StakingPools.of(level, host.networkUuid())) {
            boolean leaving = false;
            for (final StakingPool.Leaving one : pool.leaving()) {
                leaving |= one.address().equals(address);
            }
            pools.add(new WalletStatePayload.PoolRow(pool.id(), pool.shownName(), pool.server(), pool.feePermille(),
                    pool.staked(), pool.stakeOf(address), pool.earnedBy(address), leaving));
        }
        return new WalletStatePayload.Staking(staking.merged(), staking.mergedHeight(), Staking.epochOf(now),
                Staking.slotOf(now), staking.onChainCount(), (int) Math.round(staking.rateWithProposals() * 10_000),
                rows, pools);
    }

    /* One movement as the wallet at {@code address} lists it. */
    private static WalletStatePayload.Move move(final TeracoinChain chain, final LedgerEntry entry,
                                                final String address) {
        final String other = switch (entry.kind()) {
            case SEND -> entry.from().equals(address) ? entry.to() : entry.from();
            case PAYOUT, FEE -> entry.label();
            case REWARD, PRINT, DEPOSIT, STAKING_REWARD, WITHDRAWAL -> "";
        };
        final String label = entry.kind() == LedgerEntry.Kind.PAYOUT || entry.kind() == LedgerEntry.Kind.FEE ? ""
                : entry.label();
        final int blocks = entry.pending() ? -1 : Math.max(1, chain.height() - entry.confirmedAt() + 1);
        return new WalletStatePayload.Move(entry.kind().id(), entry.dayTime(), entry.signedFor(address), other,
                label, entry.block(), blocks);
    }
}
