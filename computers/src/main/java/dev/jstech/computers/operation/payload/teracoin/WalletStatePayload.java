/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.teracoin;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.teracoin.WalletKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A Crypto Wallet's whole state, as its computer answers every request: the chain's line, the wallet shown, the
 * computer's wallets, the wallet's movements, and its printing (the printers linked to the computer, the server's
 * prices and the wallet's Auto print). The key never travels: only the computer reads it from the file.
 *
 * @param hostPos the computer the wallet runs on
 * @param chain   the chain's line: its height, difficulty, reward and next halving
 * @param current the wallet shown and what the last request did
 * @param wallets the computer's wallets
 * @param moves   the wallet's movements, the newest first
 * @param print   what the wallet's Print tab shows
 * @param coin    the coin shown, the id of its {@code Coin}: 0 Teracoin, 1 Ethera
 * @param staking what the wallet's Staking tab shows, on Ethera
 */
public record WalletStatePayload(IHostAddress hostPos, Chain chain, Current current, List<Wallet> wallets,
                                 List<Move> moves, Print print, int coin, Staking staking)
        implements CustomPacketPayload {

    /** Nothing to say. */
    public static final int NOTE_NONE = 0;
    public static final int NOTE_SENT = 1;
    public static final int NOTE_NOT_YOURS = 2;
    public static final int NOTE_BAD_ADDRESS = 3;
    public static final int NOTE_NOTHING = 4;
    public static final int NOTE_TOO_MUCH = 5;
    public static final int NOTE_CREATED = 6;
    public static final int NOTE_NAME_TAKEN = 7;
    public static final int NOTE_NOT_WRITTEN = 8;
    public static final int NOTE_NO_NAME = 9;
    public static final int NOTE_PRINTING = 10;
    public static final int NOTE_NOT_PRINTABLE = 11;
    public static final int NOTE_NO_PRINTER = 12;
    public static final int NOTE_AUTO_SET = 13;
    public static final int NOTE_AUTO_OFF = 14;
    public static final int NOTE_QUEUE_FULL = 15;
    public static final int NOTE_DEPOSITED = 16;
    public static final int NOTE_CANNOT_STAKE = 17;
    public static final int NOTE_JOINED = 18;
    public static final int NOTE_LEAVING = 19;
    public static final int NOTE_EXITING = 20;
    public static final int NOTE_CANNOT_EXIT = 21;
    public static final int NOTE_NO_POOL = 22;
    /** A payment from a Coldkey waits for its buttons. */
    public static final int NOTE_SIGN_ON_COLDKEY = 23;
    /** The Coldkey's left button rejected the payment. */
    public static final int NOTE_REJECTED = 24;
    /** A website's payment was paid. */
    public static final int NOTE_PAID = 25;
    /** The PIN typed is not the wallet's. */
    public static final int NOTE_WRONG_PIN = 26;
    /** The payment asked for is gone: it waited too long, or what it was for was sold. */
    public static final int NOTE_PAY_GONE = 27;
    /** A payment needs the wallet's PIN, or a new one for a wallet that has none. */
    public static final int NOTE_NO_PIN = 28;
    /** The wallet was made, and its copy could not be written on the drive it was to go to. */
    public static final int NOTE_NOT_COPIED = 29;
    /** A Coldkey signs each payment on its buttons, so it pays for no print. */
    public static final int NOTE_COLDKEY_NO_PRINTS = 30;
    /** The address typed has a letter of it wrong. */
    public static final int NOTE_MISTYPED = 31;
    /** The most validators and pools sent. */
    public static final int MOST_VALIDATORS = 32;
    public static final int MOST_POOLS = 16;
    /** The most of each list sent. */
    public static final int MOST_WALLETS = 16;
    public static final int MOST_MOVES = 64;
    public static final int MOST_PRINTERS = 16;
    public static final int MOST_PRICES = 64;
    /* The letters of a path, a name and an address at most. */
    private static final int MOST_PATH = WalletRequestPayload.MOST_PATH;
    private static final int MOST_TEXT = WalletRequestPayload.MOST_TEXT;

    public static final CustomPacketPayload.Type<WalletStatePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "wallet_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WalletStatePayload> STREAM_CODEC = StreamCodec.of(
            WalletStatePayload::write, WalletStatePayload::read);

    public WalletStatePayload {
        wallets = List.copyOf(wallets.size() > MOST_WALLETS ? wallets.subList(0, MOST_WALLETS) : wallets);
        moves = List.copyOf(moves.size() > MOST_MOVES ? moves.subList(0, MOST_MOVES) : moves);
    }

    /** A state on Teracoin, with nothing staked. */
    public WalletStatePayload(final IHostAddress hostPos, final Chain chain, final Current current,
                              final List<Wallet> wallets, final List<Move> moves, final Print print) {
        this(hostPos, chain, current, wallets, moves, print, 0, Staking.NONE);
    }

    @Override
    public CustomPacketPayload.Type<WalletStatePayload> type() {
        return TYPE;
    }

    private static String clip(final String text, final int most) {
        return text.length() > most ? text.substring(0, most) : text;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final WalletStatePayload payload) {
        IHostAddress.write(buf, payload.hostPos);
        final Chain chain = payload.chain;
        buf.writeVarInt(chain.height());
        buf.writeVarLong(chain.difficulty());
        buf.writeVarLong(chain.reward());
        buf.writeVarInt(chain.toHalving());
        final Current current = payload.current;
        buf.writeUtf(clip(current.path(), MOST_PATH), MOST_PATH);
        buf.writeUtf(clip(current.file(), MOST_TEXT), MOST_TEXT);
        buf.writeUtf(clip(current.folder(), MOST_PATH), MOST_PATH);
        buf.writeUtf(clip(current.address(), MOST_TEXT), MOST_TEXT);
        buf.writeVarLong(current.balance());
        buf.writeVarLong(current.pending());
        buf.writeUtf(clip(current.newFolder(), MOST_PATH), MOST_PATH);
        buf.writeChar(current.copyDrive());
        buf.writeVarInt(current.note());
        buf.writeVarInt(current.coldPort() + 1);
        buf.writeBoolean(current.offersQuantumSafe());
        buf.writeVarInt(payload.wallets.size());
        for (final Wallet wallet : payload.wallets) {
            buf.writeUtf(clip(wallet.path(), MOST_PATH), MOST_PATH);
            buf.writeUtf(clip(wallet.file(), MOST_TEXT), MOST_TEXT);
            buf.writeUtf(clip(wallet.address(), MOST_TEXT), MOST_TEXT);
            buf.writeVarLong(wallet.balance());
            buf.writeVarInt(wallet.key().id());
        }
        buf.writeVarInt(payload.moves.size());
        for (final Move move : payload.moves) {
            buf.writeVarInt(move.kind());
            buf.writeVarLong(move.dayTime());
            buf.writeLong(move.amount());
            buf.writeUtf(clip(move.other(), MOST_TEXT), MOST_TEXT);
            buf.writeUtf(clip(move.label(), MOST_TEXT), MOST_TEXT);
            buf.writeVarInt(move.block());
            buf.writeVarInt(move.blocks() + 1);
        }
        final Print print = payload.print;
        final List<Printer> printers = print.printers().subList(0, Math.min(MOST_PRINTERS, print.printers().size()));
        buf.writeVarInt(printers.size());
        for (final Printer printer : printers) {
            buf.writeLong(printer.pos());
            buf.writeUtf(clip(printer.model(), MOST_TEXT), MOST_TEXT);
            buf.writeVarInt(printer.queued());
        }
        final List<Price> prices = print.prices().subList(0, Math.min(MOST_PRICES, print.prices().size()));
        buf.writeVarInt(prices.size());
        for (final Price price : prices) {
            buf.writeUtf(clip(price.item(), MOST_TEXT), MOST_TEXT);
            buf.writeVarLong(price.units());
        }
        final Auto auto = print.auto();
        buf.writeUtf(clip(auto.item(), MOST_TEXT), MOST_TEXT);
        buf.writeLong(auto.printer());
        buf.writeVarLong(auto.keep());
        buf.writeVarLong(auto.lastDayTime());
        buf.writeVarInt(auto.lastCount());
        buf.writeVarInt(auto.lastBlock());
        buf.writeVarInt(payload.coin);
        writeStaking(buf, payload.staking);
    }

    private static void writeStaking(final RegistryFriendlyByteBuf buf, final Staking staking) {
        buf.writeBoolean(staking.merged());
        buf.writeVarInt(staking.mergedHeight());
        buf.writeVarLong(staking.epoch());
        buf.writeVarInt(staking.slot());
        buf.writeVarInt(staking.onChain());
        buf.writeVarInt(staking.rateBasis());
        final List<ValidatorRow> rows = staking.validators().subList(0, Math.min(MOST_VALIDATORS,
                staking.validators().size()));
        buf.writeVarInt(rows.size());
        for (final ValidatorRow row : rows) {
            buf.writeVarInt(row.number());
            buf.writeVarInt(row.index());
            buf.writeUtf(clip(row.runsOn(), MOST_TEXT), MOST_TEXT);
            buf.writeUtf(clip(row.runsAt(), MOST_TEXT), MOST_TEXT);
            buf.writeVarLong(row.balance());
            buf.writeVarInt(row.status());
            buf.writeVarInt(row.ahead());
            buf.writeVarInt(row.uptimePermille());
            buf.writeLong(row.leavesInTicks());
            buf.writeLong(row.slashedSlot());
            buf.writeUtf(clip(row.slashedBy(), MOST_TEXT), MOST_TEXT);
            buf.writeVarLong(row.epochReward());
        }
        final List<PoolRow> pools = staking.pools().subList(0, Math.min(MOST_POOLS, staking.pools().size()));
        buf.writeVarInt(pools.size());
        for (final PoolRow pool : pools) {
            buf.writeUtf(clip(pool.id(), MOST_TEXT), MOST_TEXT);
            buf.writeUtf(clip(pool.name(), MOST_TEXT), MOST_TEXT);
            buf.writeUtf(clip(pool.server(), MOST_TEXT), MOST_TEXT);
            buf.writeVarInt(pool.feePermille());
            buf.writeVarLong(pool.staked());
            buf.writeVarLong(pool.mine());
            buf.writeVarLong(pool.earned());
            buf.writeBoolean(pool.leaving());
        }
    }

    private static Staking readStaking(final RegistryFriendlyByteBuf buf) {
        final boolean merged = buf.readBoolean();
        final int mergedHeight = buf.readVarInt();
        final long epoch = buf.readVarLong();
        final int slot = buf.readVarInt();
        final int onChain = buf.readVarInt();
        final int rate = buf.readVarInt();
        final int rowCount = Math.min(MOST_VALIDATORS, buf.readVarInt());
        final List<ValidatorRow> rows = new ArrayList<>(rowCount);
        for (int i = 0; i < rowCount; i++) {
            rows.add(new ValidatorRow(buf.readVarInt(), buf.readVarInt(), buf.readUtf(MOST_TEXT),
                    buf.readUtf(MOST_TEXT), buf.readVarLong(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readLong(), buf.readLong(), buf.readUtf(MOST_TEXT), buf.readVarLong()));
        }
        final int poolCount = Math.min(MOST_POOLS, buf.readVarInt());
        final List<PoolRow> pools = new ArrayList<>(poolCount);
        for (int i = 0; i < poolCount; i++) {
            pools.add(new PoolRow(buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                    buf.readVarInt(), buf.readVarLong(), buf.readVarLong(), buf.readVarLong(), buf.readBoolean()));
        }
        return new Staking(merged, mergedHeight, epoch, slot, onChain, rate, rows, pools);
    }

    private static WalletStatePayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.read(buf);
        final Chain chain = new Chain(buf.readVarInt(), buf.readVarLong(), buf.readVarLong(), buf.readVarInt());
        final Current current = new Current(buf.readUtf(MOST_PATH), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_PATH),
                buf.readUtf(MOST_TEXT), buf.readVarLong(), buf.readVarLong(), buf.readUtf(MOST_PATH), buf.readChar(),
                buf.readVarInt(), buf.readVarInt() - 1, buf.readBoolean());
        final int walletCount = Math.min(MOST_WALLETS, buf.readVarInt());
        final List<Wallet> wallets = new ArrayList<>(walletCount);
        for (int i = 0; i < walletCount; i++) {
            wallets.add(new Wallet(buf.readUtf(MOST_PATH), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                    buf.readVarLong(), WalletKey.byId(buf.readVarInt())));
        }
        final int moveCount = Math.min(MOST_MOVES, buf.readVarInt());
        final List<Move> moves = new ArrayList<>(moveCount);
        for (int i = 0; i < moveCount; i++) {
            moves.add(new Move(buf.readVarInt(), buf.readVarLong(), buf.readLong(), buf.readUtf(MOST_TEXT),
                    buf.readUtf(MOST_TEXT), buf.readVarInt(), buf.readVarInt() - 1));
        }
        final int printerCount = Math.min(MOST_PRINTERS, buf.readVarInt());
        final List<Printer> printers = new ArrayList<>(printerCount);
        for (int i = 0; i < printerCount; i++) {
            printers.add(new Printer(buf.readLong(), buf.readUtf(MOST_TEXT), buf.readVarInt()));
        }
        final int priceCount = Math.min(MOST_PRICES, buf.readVarInt());
        final List<Price> prices = new ArrayList<>(priceCount);
        for (int i = 0; i < priceCount; i++) {
            prices.add(new Price(buf.readUtf(MOST_TEXT), buf.readVarLong()));
        }
        final Auto auto = new Auto(buf.readUtf(MOST_TEXT), buf.readLong(), buf.readVarLong(), buf.readVarLong(),
                buf.readVarInt(), buf.readVarInt());
        final int coin = buf.readVarInt();
        return new WalletStatePayload(hostPos, chain, current, wallets, moves, new Print(printers, prices, auto), coin,
                readStaking(buf));
    }

    /**
     * What the Staking tab shows: whether Ethera has merged and at which block, the epoch and slot now, the validators
     * on the chain, the yearly rate in hundredths of a percent, the wallet's validators and the network's pools.
     */
    public record Staking(boolean merged, int mergedHeight, long epoch, int slot, int onChain, int rateBasis,
                          List<ValidatorRow> validators, List<PoolRow> pools) {

        /** Nothing staked, on Teracoin. */
        public static final Staking NONE = new Staking(false, 0, 0L, 0, 0, 0, List.of(), List.of());

        public Staking {
            validators = List.copyOf(validators);
            pools = List.copyOf(pools);
        }
    }

    /**
     * One of the wallet's validators.
     *
     * @param number         its number among the wallet's, its key file validator_N.key
     * @param index          its number on the chain
     * @param runsOn         the machine whose client last signed for it, or empty
     * @param runsAt         that machine's address on its network
     * @param balance        what it holds
     * @param status         how it stands, the id of its status
     * @param ahead          the validators ahead of it in the activation queue
     * @param uptimePermille its uptime in thousandths
     * @param leavesInTicks  how long until its stake goes back, or -1
     * @param slashedSlot    the slot it was slashed in, or -1
     * @param slashedBy      the two machines' addresses that signed for it at once
     * @param epochReward    what an epoch signed brings it now
     */
    public record ValidatorRow(int number, int index, String runsOn, String runsAt, long balance, int status,
                               int ahead, int uptimePermille, long leavesInTicks, long slashedSlot, String slashedBy,
                               long epochReward) {
    }

    /**
     * A staking pool of the network: its server's machine, its name, its server, its fee in thousandths, what is
     * staked in it, what the wallet staked and earned in it, and whether the wallet waits to be paid back.
     */
    public record PoolRow(String id, String name, String server, int feePermille, long staked, long mine,
                          long earned, boolean leaving) {
    }

    /** The chain's line at the window's foot. */
    public record Chain(int height, long difficulty, long reward, int toHalving) {
    }

    /**
     * The wallet shown, or none: its file's path, name and folder as the system writes it, its address, its balance
     * and what waits to reach it; where a new wallet goes, the drive a copy may go to (0 for none), what the last
     * request did, the USB port of the Vaultis Coldkey it is, or -1 for a wallet's file, and whether this computer
     * makes wallets that sign with ML-DSA.
     */
    public record Current(String path, String file, String folder, String address, long balance, long pending,
                          String newFolder, char copyDrive, int note, int coldPort, boolean offersQuantumSafe) {

        /** No wallet: a computer that has none yet. */
        public static Current none(final String newFolder, final char copyDrive, final int note,
                                   final boolean offersQuantumSafe) {
            return new Current("", "", "", "", 0L, 0L, newFolder, copyDrive, note, -1, offersQuantumSafe);
        }

        /** Whether a wallet is shown. */
        public boolean any() {
            return !address.isEmpty();
        }

        /** Whether it is a Vaultis Coldkey, which signs on the device. */
        public boolean cold() {
            return coldPort >= 0;
        }
    }

    /** One of the computer's wallets, and how its key stands against a quantum computer. */
    public record Wallet(String path, String file, String address, long balance, WalletKey key) {
    }

    /**
     * One movement of the wallet shown, as its history lists it.
     *
     * @param kind    what moved the TRC, the id of the ledger's kind of entry
     * @param dayTime the world's time of day it was made
     * @param amount  what it did to the wallet: plus what came in, minus what went out
     * @param other   the address on its other side, or the pool that paid it
     * @param label   what the sender called it, or the item printed
     * @param block   the block it came from, or 0
     * @param blocks  the blocks since it was confirmed, from 1, or -1 while it waits
     */
    public record Move(int kind, long dayTime, long amount, String other, String label, int block, int blocks) {

        /** Whether it waits for a block. */
        public boolean waiting() {
            return blocks < 0;
        }
    }

    /** What the Print tab shows: the printers, the prices and the wallet's Auto print. */
    public record Print(List<Printer> printers, List<Price> prices, Auto auto) {

        /** Nothing to print with. */
        public static final Print NONE = new Print(List.of(), List.of(), Auto.OFF);

        public Print {
            printers = List.copyOf(printers);
            prices = List.copyOf(prices);
        }
    }

    /** A 3D printer linked to the computer: where it is, its model and the jobs waiting in it. */
    public record Printer(long pos, String model, int queued) {
    }

    /** An item the printers print, by its id, and its price. */
    public record Price(String item, long units) {
    }

    /**
     * A wallet's Auto print: the item, the printer and the balance kept, in units, and when it last printed, how many
     * and at which block of the chain (0 before it ever did); an empty item for none.
     */
    public record Auto(String item, long printer, long keep, long lastDayTime, int lastCount, int lastBlock) {

        public static final Auto OFF = new Auto("", 0L, 0L, 0L, 0, 0);

        /** Whether it is set. */
        public boolean on() {
            return !item.isEmpty();
        }
    }
}
