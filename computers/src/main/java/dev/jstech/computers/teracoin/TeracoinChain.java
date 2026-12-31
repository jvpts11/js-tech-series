/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.random.RandomGenerator;
import org.jetbrains.annotations.Nullable;

/**
 * Teracoin's one chain of blocks for the whole world, owned by nobody (computers/docs/design/teracoin.md): what every
 * address holds, the keys that spend from them, the movements of TRC, the blocks found, the difficulty and the
 * reward. Once a second the miners that hashed are weighed together: each one's chance of finding the block is its
 * hashrate over the difficulty. A block confirms the sends waiting for it; the difficulty is adjusted every ten blocks
 * to keep the target time, by four times at most either way and never below a floor that grows with the world's days;
 * the reward halves every so many blocks, for the whole server. Pure.
 */
public final class TeracoinChain {

    private final Coin coin;
    private final Map<String, Long> balances = new HashMap<>();
    private final Map<String, String> keys = new HashMap<>();
    /* The addresses that signed something, so their public keys are on the chain for anybody to read. */
    private final Set<String> exposed = new HashSet<>();
    private final List<LedgerEntry> ledger = new ArrayList<>();
    private final ArrayDeque<FoundBlock> blocks = new ArrayDeque<>();
    private TeracoinRules rules;
    private int height;
    private long difficulty;
    private long windowStart = -1L;
    /* The height the window of blocks the difficulty is next adjusted on began at. */
    private int windowHeight;
    private int halvingFrom;
    private long issued;
    private long burned;
    private long nextId = 1L;
    private long version;

    /** The movements of TRC kept, the oldest confirmed ones forgotten first. */
    public static final int LEDGER_KEPT = 4_096;
    /** The blocks kept for the windows that list them. */
    public static final int BLOCKS_KEPT = 256;

    /** Teracoin's chain, on its default settings. */
    public TeracoinChain() {
        this(Coin.TRC, TeracoinRules.DEFAULT);
    }

    /** The chain of {@code coin}, starting at the difficulty {@code rules} give it. */
    public TeracoinChain(final Coin coin, final TeracoinRules rules) {
        this.coin = coin;
        this.rules = rules;
        this.difficulty = rules.start();
    }

    /** The coin this chain counts. */
    public Coin coin() {
        return coin;
    }

    /** The settings the chain follows from now on. */
    public void useRules(final TeracoinRules chosen) {
        rules = chosen;
    }

    public TeracoinRules rules() {
        return rules;
    }

    /** A number that grows with every change, so whoever keeps the chain knows when it has something to save. */
    public long version() {
        return version;
    }

    /** The blocks found so far. */
    public int height() {
        return height;
    }

    /**
     * The difficulty a miner faces after {@code worldDays} days of the world: the chain's, or its floor; with the
     * adjustment off, the one the settings fix, floor and all left aside.
     */
    public long difficulty(final long worldDays) {
        if (!rules.adjusting()) {
            return rules.fixedDifficulty();
        }
        return Math.max(difficulty, rules.floor(worldDays));
    }

    /**
     * Lowers the difficulty without waiting for its blocks when a window has run four times its expected time: by the
     * time gone against the time expected, four times at most, and the window starts again (computers/docs/design/
     * teracoin.md). The difficulty follows a hashrate that fell, so a server that lost its big miners does not wait
     * hours for its next block.
     *
     * @return whether it was lowered
     */
    public boolean catchUp(final long now, final long worldDays) {
        if (!rules.adjusting() || windowStart < 0L) {
            return false;
        }
        final double expected = (double) rules.adjustEvery() * rules.targetTicks();
        final double gone = now - windowStart;
        if (gone < expected * TeracoinRules.STALE_WINDOWS) {
            return false;
        }
        final double step = Math.max(1.0 / rules.mostStep(), expected / gone);
        difficulty = Math.max(rules.floor(worldDays), Math.round(difficulty(worldDays) * step));
        // A new window, its blocks counted from here, so the next adjustment weighs only what came after.
        windowStart = now;
        windowHeight = height;
        version++;
        return true;
    }

    /** What block {@code number} pays, in hundred-millionths of a TRC. */
    public long rewardAt(final int number) {
        if (!rules.halving()) {
            return rules.reward();
        }
        final int halvings = Math.max(0, number - 1 - halvingFrom) / rules.halvingBlocks();
        return halvings >= Long.SIZE - 1 ? 0L : rules.reward() >> halvings;
    }

    /** What the next block pays. */
    public long nextReward() {
        return rewardAt(height + 1);
    }

    /** The blocks until the first one that pays half, or -1 when the reward does not halve. */
    public int blocksToHalving() {
        if (!rules.halving()) {
            return -1;
        }
        return rules.halvingBlocks() - Math.floorMod(height - halvingFrom, rules.halvingBlocks()) + 1;
    }

    /** Puts the reward back to its first value: the halvings count again from this block. */
    public void resetHalving() {
        halvingFrom = height;
        version++;
    }

    /** The TRC every block has paid so far. */
    public long issued() {
        return issued;
    }

    /** The TRC paid to 3D printers, which left circulation. */
    public long burned() {
        return burned;
    }

    /** A new wallet: an address the chain has not seen, and the key that spends from it. */
    public Keys createWallet(final RandomGenerator random) {
        return createWallet(random, false);
    }

    /** The same, one that signs with ML-DSA when {@code quantumSafe}, whose signatures no quantum computer forges. */
    public Keys createWallet(final RandomGenerator random, final boolean quantumSafe) {
        String address = coin.create(random, quantumSafe);
        while (keys.containsKey(address)) {
            address = coin.create(random, quantumSafe);
        }
        final String key = TeracoinAddress.key(random);
        keys.put(address, key);
        version++;
        return new Keys(address, key);
    }

    /**
     * Takes back a wallet just made whose file could not be written, so a failed attempt leaves nothing behind; one
     * that anything has reached already is kept.
     */
    public void forget(final String address) {
        if (!balances.containsKey(address) && keys.remove(address) != null) {
            version++;
        }
    }

    /** Whether {@code key} spends from {@code address}. */
    public boolean owns(final String address, final String key) {
        return !key.isEmpty() && key.equals(keys.get(address));
    }

    /** Whether the chain made {@code address}. */
    public boolean knows(final String address) {
        return keys.containsKey(address);
    }

    /**
     * Whether anything may be paid to {@code address}: written as one of this coin's, and with no letter mistyped. One
     * made before addresses checked themselves is known by the chain that made it.
     */
    public boolean pays(final String address) {
        return coin.valid(address) && (TeracoinAddress.checks(address) || knows(address));
    }

    /**
     * Whether the public key of {@code address} is on the chain. An address is a hash of it, so it stays unknown until
     * the first thing the wallet signs, a send, a payment or a deposit, which has to show it.
     */
    public boolean exposed(final String address) {
        return exposed.contains(address);
    }

    /** Marks the public key of {@code address} as on the chain. */
    public void expose(final String address) {
        if (!address.isEmpty() && exposed.add(address)) {
            version++;
        }
    }

    /**
     * Whether a quantum computer big enough finds the key of {@code address}: a wallet the chain made, its public key
     * on the chain, that does not sign with ML-DSA.
     */
    public boolean crackable(final String address) {
        return exposed(address) && knows(address) && !coin.quantumSafe(address);
    }

    /** The key Shor's algorithm finds from the public key of {@code address}, or empty when it cannot. */
    public String cracked(final String address) {
        return crackable(address) ? keys.get(address) : "";
    }

    /** What {@code address} holds, confirmed, less what it sent that waits for a block. */
    public long balance(final String address) {
        return balances.getOrDefault(address, 0L);
    }

    /** What is on its way to {@code address}, waiting for a block. */
    public long pendingIn(final String address) {
        long sum = 0L;
        for (int i = ledger.size() - 1; i >= 0; i--) {
            final LedgerEntry entry = ledger.get(i);
            if (entry.pending() && entry.to().equals(address) && !entry.from().equals(address)) {
                sum += entry.amount();
            }
        }
        return sum;
    }

    /**
     * Sends {@code amount} from {@code from}, whose key is {@code key}, to {@code to}, with no fee: it leaves the
     * sender at once and reaches the receiver with the next block, or ten minutes later when no block comes.
     */
    public SendResult send(final String from, final String key, final String to, final long amount, final String label,
                           final long now, final long dayTime) {
        if (!owns(from, key)) {
            return SendResult.NOT_YOURS;
        }
        if (!coin.valid(to)) {
            return SendResult.BAD_ADDRESS;
        }
        if (!pays(to)) {
            return SendResult.MISTYPED;
        }
        if (amount <= 0L) {
            return SendResult.NOTHING;
        }
        if (amount > balance(from)) {
            return SendResult.TOO_MUCH;
        }
        balances.merge(from, -amount, Long::sum);
        expose(from);
        record(new LedgerEntry(nextId++, LedgerEntry.Kind.SEND, from, to, amount, label, 0, now, dayTime,
                LedgerEntry.PENDING));
        return SendResult.SENT;
    }

    /**
     * Pays a 3D printer {@code amount} for {@code label} from {@code from}, whose key is {@code key}: at once, without
     * waiting for a block, and the TRC leave circulation. Whether it was paid.
     */
    public boolean pay(final String from, final String key, final long amount, final String label, final long now,
                       final long dayTime) {
        if (!owns(from, key) || amount <= 0L || amount > balance(from)) {
            return false;
        }
        balances.merge(from, -amount, Long::sum);
        expose(from);
        burned += amount;
        record(new LedgerEntry(nextId++, LedgerEntry.Kind.PRINT, from, "", amount, label, 0, now, dayTime, height));
        return true;
    }

    /**
     * Takes {@code amount} from {@code from}, whose key is {@code key}, into the staking deposit for {@code label}: at
     * once, as a validator's deposit leaves its wallet when it is signed. The ETA are not burnt: they come back when
     * the validator leaves. Whether it was taken.
     */
    public boolean stake(final String from, final String key, final long amount, final String label, final long now,
                         final long dayTime) {
        if (!owns(from, key) || amount <= 0L || amount > balance(from)) {
            return false;
        }
        balances.merge(from, -amount, Long::sum);
        expose(from);
        record(new LedgerEntry(nextId++, LedgerEntry.Kind.DEPOSIT, from, "", amount, label, 0, now, dayTime, height));
        return true;
    }

    /**
     * Pays {@code to} {@code amount} from staking, confirmed at once: a reward swept from a validator's balance, a
     * pool's share of one or its fee, or a stake coming back. The coin was issued when the validator earned it.
     */
    public void creditStaking(final String to, final long amount, final LedgerEntry.Kind kind, final String label,
                              final long now, final long dayTime) {
        if (amount <= 0L || !coin.valid(to)) {
            return;
        }
        balances.merge(to, amount, Long::sum);
        record(new LedgerEntry(nextId++, kind, "", to, amount, label, height, now, dayTime, height));
    }

    /** New coin a validator earned, issued into its own balance rather than an address's. */
    public void issue(final long amount) {
        if (amount > 0L) {
            issued += amount;
            version++;
        }
    }

    /** Coin taken from a slashed validator, which leaves circulation. */
    public void burn(final long amount) {
        if (amount > 0L) {
            burned += amount;
            version++;
        }
    }

    /**
     * A block made by a validator after the Merge, in its slot: the chain grows by one and what waited for a block is
     * confirmed. The validator is paid from staking, not by the block.
     */
    public FoundBlock propose(final long now, final long dayTime, final String machine, final String name,
                              final String address) {
        height++;
        version++;
        confirmWaiting();
        final FoundBlock made = new FoundBlock(height, now, dayTime, 0L, 0L, machine, name, address, "", false);
        blocks.addLast(made);
        while (blocks.size() > BLOCKS_KEPT) {
            blocks.removeFirst();
        }
        return made;
    }

    /** Confirms the movements that waited ten minutes for a block that did not come, as a block would. */
    public void confirmLate(final long now) {
        confirmDue(now);
    }

    /**
     * Weighs this second's miners: confirms the sends that waited ten minutes, then rolls each one's chance of the
     * block together; the block found, or null. A block found confirms what waited for it, may move the difficulty,
     * and still has to pay its finder ({@link #creditAlone}) or its pool ({@link #creditPool}).
     */
    @Nullable
    public FoundBlock resolve(final long now, final long dayTime, final long worldDays, final List<MinerOffer> offers,
                              final RandomGenerator random) {
        confirmDue(now);
        // A window gone four times its time without its blocks lowers the difficulty now, not at its last block.
        catchUp(now, worldDays);
        long total = 0L;
        for (final MinerOffer offer : offers) {
            total = saturatedAdd(total, Math.max(0L, offer.hashrate()));
        }
        if (total <= 0L) {
            return null;
        }
        final long faced = difficulty(worldDays);
        final double chance = Math.min(1.0, (double) total / (double) faced);
        if (random.nextDouble() >= chance) {
            return null;
        }
        final MinerOffer finder = pick(offers, total, random);
        height++;
        version++;
        // The first window of blocks is timed from the first block found, not from when the world began.
        if (windowStart < 0L) {
            windowStart = now;
        }
        confirmWaiting();
        final long reward = rewardAt(height);
        issued += reward;
        final FoundBlock found = new FoundBlock(height, now, dayTime, reward, faced, finder.machine(), finder.name(),
                finder.address(), finder.pool(), random.nextDouble() < rules.rareChance());
        blocks.addLast(found);
        while (blocks.size() > BLOCKS_KEPT) {
            blocks.removeFirst();
        }
        if (rules.adjusting() && height - windowHeight >= rules.adjustEvery()) {
            adjust(now, worldDays);
        }
        return found;
    }

    /** Pays a block found by a miner alone to its address, confirmed with it. */
    public void creditAlone(final FoundBlock found) {
        balances.merge(found.address(), found.reward(), Long::sum);
        record(new LedgerEntry(nextId++, LedgerEntry.Kind.REWARD, "", found.address(), found.reward(), "",
                found.height(), found.tick(), found.dayTime(), found.height()));
    }

    /** Pays a block found for the pool {@code poolName} as its shares, each waiting for the next block. */
    public void creditPool(final FoundBlock found, final String poolName, final List<PoolShare> shares) {
        for (final PoolShare share : shares) {
            if (share.amount() <= 0L || !coin.valid(share.address())) {
                continue;
            }
            record(new LedgerEntry(nextId++, share.fee() ? LedgerEntry.Kind.FEE : LedgerEntry.Kind.PAYOUT, "",
                    share.address(), share.amount(), poolName, found.height(), found.tick(), found.dayTime(),
                    LedgerEntry.PENDING));
        }
    }

    /** The movements touching {@code address}, the newest first, at most {@code most}. */
    public List<LedgerEntry> history(final String address, final int most) {
        final List<LedgerEntry> out = new ArrayList<>();
        for (int i = ledger.size() - 1; i >= 0 && out.size() < most; i--) {
            if (ledger.get(i).touches(address)) {
                out.add(ledger.get(i));
            }
        }
        return out;
    }

    /** The blocks kept, the newest first, at most {@code most}. */
    public List<FoundBlock> latestBlocks(final int most) {
        final List<FoundBlock> out = new ArrayList<>();
        final Iterator<FoundBlock> newest = blocks.descendingIterator();
        while (newest.hasNext() && out.size() < most) {
            out.add(newest.next());
        }
        return out;
    }

    /** The chain as it is saved. */
    public Saved saved() {
        return new Saved(height, difficulty, windowStart, halvingFrom, issued, burned, nextId, balances, keys, ledger,
                List.copyOf(blocks), windowHeight);
    }

    /** Takes up the chain as it was saved. */
    public void restore(final Saved saved) {
        balances.clear();
        balances.putAll(saved.balances());
        keys.clear();
        keys.putAll(saved.keys());
        ledger.clear();
        ledger.addAll(saved.ledger());
        // Whoever is seen sending in the ledger showed its key, in a chain saved before that was kept too.
        exposed.clear();
        for (final LedgerEntry entry : ledger) {
            expose(entry.from());
        }
        blocks.clear();
        blocks.addAll(saved.blocks());
        height = Math.max(0, saved.height());
        difficulty = Math.max(1L, saved.difficulty());
        windowStart = saved.windowStart();
        windowHeight = Math.max(0, Math.min(height, saved.windowHeight()));
        halvingFrom = Math.max(0, Math.min(height, saved.halvingFrom()));
        issued = Math.max(0L, saved.issued());
        burned = Math.max(0L, saved.burned());
        nextId = Math.max(1L, saved.nextId());
    }

    private void record(final LedgerEntry entry) {
        ledger.add(entry);
        version++;
        int drop = 0;
        while (ledger.size() - drop > LEDGER_KEPT && !ledger.get(drop).pending()) {
            drop++;
        }
        if (drop > 0) {
            ledger.subList(0, drop).clear();
        }
    }

    /* Confirms every movement waiting for a block, with the block just found. */
    private void confirmWaiting() {
        for (int i = 0; i < ledger.size(); i++) {
            if (ledger.get(i).pending()) {
                confirm(i);
            }
        }
    }

    /* Confirms the movements that waited ten minutes for a block that did not come. */
    private void confirmDue(final long now) {
        for (int i = ledger.size() - 1; i >= 0; i--) {
            final LedgerEntry entry = ledger.get(i);
            if (entry.pending() && now - entry.tick() >= TeracoinRules.CONFIRM_TICKS) {
                confirm(i);
            }
        }
    }

    private void confirm(final int index) {
        final LedgerEntry entry = ledger.get(index);
        ledger.set(index, entry.confirmed(height));
        version++;
        if (!entry.to().isEmpty()) {
            balances.merge(entry.to(), entry.amount(), Long::sum);
        }
    }

    /* The difficulty times what a window's blocks should have taken over what they took, by the most step at once. */
    private void adjust(final long now, final long worldDays) {
        final double expected = (double) (height - windowHeight) * rules.targetTicks();
        final double took = Math.max(1L, now - windowStart);
        final double step = Math.max(1.0 / rules.mostStep(), Math.min(rules.mostStep(), expected / took));
        final double moved = Math.min((double) Long.MAX_VALUE / 8.0, difficulty(worldDays) * step);
        difficulty = Math.max(rules.floor(worldDays), Math.round(moved));
        windowStart = now;
        windowHeight = height;
    }

    private static MinerOffer pick(final List<MinerOffer> offers, final long total, final RandomGenerator random) {
        final double at = random.nextDouble() * (double) total;
        double reached = 0.0;
        MinerOffer last = offers.get(0);
        for (final MinerOffer offer : offers) {
            if (offer.hashrate() <= 0L) {
                continue;
            }
            last = offer;
            reached += (double) offer.hashrate();
            if (at < reached) {
                return offer;
            }
        }
        return last;
    }

    private static long saturatedAdd(final long a, final long b) {
        final long sum = a + b;
        return sum < a ? Long.MAX_VALUE : sum;
    }

    /** A wallet's address and the key that spends from it. */
    public record Keys(String address, String key) {
    }

    /** One address's part of a block a pool found: its share of the pool's work, or the owner's fee. */
    public record PoolShare(String address, long amount, boolean fee) {
    }

    /** How a send went. */
    public enum SendResult {
        SENT,
        /** The wallet's key does not spend from its address. */
        NOT_YOURS,
        /** The address it was sent to is not written as an address is. */
        BAD_ADDRESS,
        /** It is written as one, with a letter of it wrong. */
        MISTYPED,
        /** Nothing was sent. */
        NOTHING,
        /** The wallet does not hold that much. */
        TOO_MUCH
    }

    /** The chain as it is saved: its numbers, every address's balance and key, its movements and its blocks. */
    public record Saved(int height, long difficulty, long windowStart, int halvingFrom, long issued, long burned,
                        long nextId, Map<String, Long> balances, Map<String, String> keys, List<LedgerEntry> ledger,
                        List<FoundBlock> blocks, int windowHeight) {

        public Saved {
            balances = Map.copyOf(balances);
            keys = Map.copyOf(keys);
            ledger = List.copyOf(ledger);
            blocks = List.copyOf(blocks);
        }

        /** A chain saved before its window's first block was kept: the window began at the last tenth block. */
        public Saved(final int height, final long difficulty, final long windowStart, final int halvingFrom,
                     final long issued, final long burned, final long nextId, final Map<String, Long> balances,
                     final Map<String, String> keys, final List<LedgerEntry> ledger, final List<FoundBlock> blocks) {
            this(height, difficulty, windowStart, halvingFrom, issued, burned, nextId, balances, keys, ledger, blocks,
                    height - Math.floorMod(height, TeracoinRules.ADJUST_EVERY));
        }
    }
}
