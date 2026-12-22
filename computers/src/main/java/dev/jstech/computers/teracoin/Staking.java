/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;
import org.jetbrains.annotations.Nullable;

/**
 * Ethera's proof of stake (computers/docs/design/teracoin.md): its validators and its staking pools, kept on the chain.
 * Time runs in slots of twelve seconds and epochs of 32 slots, about six minutes. A deposit of 32 ETA waits in the
 * activation queue, four validators an epoch; every epoch an active validator whose client signed earns by its stake,
 * one that did not loses as much; after the Merge each slot's proposer, drawn from the active validators, makes the
 * block and earns a little more. The same key signing on two machines in one epoch is slashed: one ETA burnt, and it
 * leaves the chain 36 days later. Leaving on purpose goes through the exit queue, four an epoch, and the stake comes
 * back a day later. Every four epochs what a validator holds above 32 ETA is swept to its withdrawal address. Pure.
 */
public final class Staking {

    private final List<Validator> validators = new ArrayList<>();
    private final Map<String, StakingPool> pools = new LinkedHashMap<>();
    private long epochDone = -1L;
    private long slotDone = -1L;
    private long mergedAt = -1L;
    private long mergedDayTime;
    private int mergedHeight;
    private long version;

    /** The ticks of a slot: twelve seconds. */
    public static final long SLOT_TICKS = 240L;
    /** The slots of an epoch. */
    public static final int SLOTS = 32;
    /** The ticks of an epoch: 32 slots, about six minutes. */
    public static final long EPOCH_TICKS = SLOT_TICKS * SLOTS;
    /** What a validator stakes: 32 ETA. */
    public static final long STAKE = Trc.of(32);
    /** How many validators the queues let in, or out, every epoch. */
    public static final int CHURN = 4;
    /** What a slashing burns: a thirty-second of the stake, one ETA. */
    public static final long SLASH_PENALTY = STAKE / 32L;
    /** How long a slashed validator waits before it leaves the chain: 36 world days. */
    public static final long SLASH_EXIT_TICKS = 36L * 24_000L;
    /** How long an exited validator's stake takes to come back: a world day. */
    public static final long WITHDRAW_TICKS = 24_000L;
    /** Every how many epochs balances above the stake are swept to their withdrawal addresses. */
    public static final int SWEEP_EPOCHS = 4;
    /** A year, for the yearly rate: 365 world days. */
    public static final long YEAR_TICKS = 365L * 24_000L;
    /** How long a proposer's client may have been quiet and still make its slot's block: two seconds. */
    public static final long ONLINE_TICKS = 40L;

    /* The yearly rate falls with the square root of what is staked, as the real one: 470 / sqrt(ETA staked) percent. */
    private static final double RATE_SCALE = 4.70;
    private static final double RATE_MOST = 0.20;
    private static final double RATE_LEAST = 0.01;
    /* A proposer earns an eighth of what the epoch's validators earn together, shared over its slots. */
    private static final int PROPOSER_SHARE = 8;
    /* The slots looked ahead for a validator's next proposal: three epochs. */
    private static final int LOOK_AHEAD = SLOTS * 3;
    private static final String VALIDATOR_LABEL = "validator:";
    private static final String POOL_LABEL = "pool:";

    /** A number that grows with every change, so whoever keeps it knows when it has something to save. */
    public long version() {
        return version;
    }

    /** The epoch the tick {@code now} is in. */
    public static long epochOf(final long now) {
        return Math.max(0L, now) / EPOCH_TICKS;
    }

    /** The slot of its epoch the tick {@code now} is in, from 0. */
    public static int slotOf(final long now) {
        return (int) (Math.floorMod(now, EPOCH_TICKS) / SLOT_TICKS);
    }

    /** The slot the tick {@code now} is in, counted from the world's start. */
    public static long slotNumber(final long now) {
        return Math.max(0L, now) / SLOT_TICKS;
    }

    /** The ledger label of a deposit or a reward of the wallet's validator {@code number}. */
    public static String validatorLabel(final int number) {
        return VALIDATOR_LABEL + number;
    }

    /** The ledger label of a stake, a share or a withdrawal of the pool {@code name}. */
    public static String poolLabel(final String name) {
        return POOL_LABEL + name;
    }

    /** The validator number a ledger label names, or 0 when it names none. */
    public static int labelledValidator(final String label) {
        if (!label.startsWith(VALIDATOR_LABEL)) {
            return 0;
        }
        try {
            return Integer.parseInt(label.substring(VALIDATOR_LABEL.length()));
        } catch (final NumberFormatException wrong) {
            return 0;
        }
    }

    /** The pool a ledger label names, or empty when it names none. */
    public static String labelledPool(final String label) {
        return label.startsWith(POOL_LABEL) ? label.substring(POOL_LABEL.length()) : "";
    }

    /** Whether the Merge has come: blocks are made by validators. */
    public boolean merged() {
        return mergedAt >= 0L;
    }

    /** The tick of the Merge, or -1. */
    public long mergedAt() {
        return mergedAt;
    }

    /** The world's time of day at the Merge, for its day. */
    public long mergedDayTime() {
        return mergedDayTime;
    }

    /** The block the Merge came at. */
    public int mergedHeight() {
        return mergedHeight;
    }

    /** The Merge came at block {@code height}, at {@code now}: once, later calls change nothing. */
    public void merge(final long now, final long dayTime, final int height) {
        if (mergedAt >= 0L) {
            return;
        }
        mergedAt = now;
        mergedDayTime = dayTime;
        mergedHeight = height;
        version++;
    }

    /** The validator {@code index} on the chain, or null. */
    @Nullable
    public Validator validator(final int index) {
        return index >= 1 && index <= validators.size() ? validators.get(index - 1) : null;
    }

    /** Every validator ever deposited, by its number on the chain. */
    public List<Validator> validators() {
        return List.copyOf(validators);
    }

    /** The validators of its own that pay {@code withdrawal}, by their wallet's numbers. */
    public List<Validator> of(final String withdrawal) {
        final List<Validator> out = new ArrayList<>();
        for (final Validator one : validators) {
            if (one.pool().isEmpty() && one.withdrawal().equals(withdrawal)) {
                out.add(one);
            }
        }
        return out;
    }

    /** The number the wallet of {@code withdrawal} gives its next validator. */
    public int nextNumber(final String withdrawal) {
        return of(withdrawal).size() + 1;
    }

    /** The validators signing now. */
    public int activeCount() {
        int count = 0;
        for (final Validator one : validators) {
            if (signs(one)) {
                count++;
            }
        }
        return count;
    }

    /** The validators on the chain: waiting, active or on their way out. */
    public int onChainCount() {
        int count = 0;
        for (final Validator one : validators) {
            if (one.onChain()) {
                count++;
            }
        }
        return count;
    }

    /** How many validators wait in the activation queue before {@code index}. */
    public int queueAhead(final int index) {
        int ahead = 0;
        for (final Validator one : validators) {
            if (one.index() >= index) {
                break;
            }
            if (one.status() == Validator.Status.PENDING) {
                ahead++;
            }
        }
        return ahead;
    }

    /** What the active validators stake together, counting 32 ETA at most each. */
    public long activeStake() {
        long total = 0L;
        for (final Validator one : validators) {
            if (signs(one)) {
                total += Math.min(STAKE, one.balance());
            }
        }
        return total;
    }

    /** The yearly rate an active validator earns at, from 0 to 1: higher the less is staked. */
    public double rate() {
        final double eta = Math.max(1.0, (double) activeStake() / Trc.UNITS);
        return Math.max(RATE_LEAST, Math.min(RATE_MOST, RATE_SCALE / Math.sqrt(eta)));
    }

    /** The yearly rate with the proposals counted, as the panels show it. */
    public double rateWithProposals() {
        return rate() * (PROPOSER_SHARE + 1) / PROPOSER_SHARE;
    }

    /** What a validator holding {@code balance} earns in an epoch its client signed. */
    public long epochReward(final long balance) {
        final double effective = Math.min(STAKE, Math.max(0L, balance));
        return Math.round(effective * rate() * EPOCH_TICKS / YEAR_TICKS);
    }

    /** The validator that proposes the slot {@code slotNumber}, or null when none is active. */
    @Nullable
    public Validator proposerOf(final long slotNumber) {
        final List<Validator> active = new ArrayList<>();
        for (final Validator one : validators) {
            if (signs(one)) {
                active.add(one);
            }
        }
        if (active.isEmpty()) {
            return null;
        }
        return active.get((int) Math.floorMod(mix(slotNumber), (long) active.size()));
    }

    /** The next slot from {@code now} that {@code index} proposes, within three epochs, or -1. */
    public long nextProposal(final int index, final long now) {
        final long first = slotNumber(now) + 1L;
        for (long slot = first; slot < first + LOOK_AHEAD; slot++) {
            final Validator proposer = proposerOf(slot);
            if (proposer != null && proposer.index() == index) {
                return slot;
            }
        }
        return -1L;
    }

    /**
     * Stakes 32 ETA from {@code from}, whose key is {@code key}, as a new validator numbered {@code number} among its
     * wallet's: it joins the activation queue. The validator, or null when the wallet cannot pay.
     */
    @Nullable
    public Validator deposit(final TeracoinChain chain, final String from, final String key, final int number,
                             final long now, final long dayTime, final RandomGenerator random) {
        if (!chain.stake(from, key, STAKE, validatorLabel(number), now, dayTime)) {
            return null;
        }
        final Validator made = new Validator(validators.size() + 1, TeracoinAddress.key(random), from, number, "",
                STAKE, now);
        validators.add(made);
        version++;
        return made;
    }

    /** The staking pool on the machine {@code id}, or null when it has none. */
    @Nullable
    public StakingPool pool(final String id) {
        return pools.get(id);
    }

    /** The staking pool on the machine {@code id}, made when it has none, its server named {@code server}. */
    public StakingPool poolOn(final String id, final String server) {
        final StakingPool pool = pools.computeIfAbsent(id, StakingPool::new);
        if (!pool.server().equals(server)) {
            pool.setServer(server);
            version++;
        }
        return pool;
    }

    /** Every staking pool, in the order they were made. */
    public Collection<StakingPool> pools() {
        return List.copyOf(pools.values());
    }

    /** A pool's settings changed: it is saved with them. */
    public void touched() {
        version++;
    }

    /**
     * Stakes {@code amount} from {@code from}, whose key is {@code key}, in the pool {@code id}: stakers waiting to
     * leave are paid from it first, then every 32 ETA pooled becomes a validator. Whether it was taken.
     */
    public boolean join(final TeracoinChain chain, final String id, final String from, final String key,
                        final long amount, final long now, final long dayTime, final RandomGenerator random) {
        final StakingPool pool = pools.get(id);
        if (pool == null || !chain.stake(from, key, amount, poolLabel(pool.shownName()), now, dayTime)) {
            return false;
        }
        pool.join(from, amount);
        payLeaving(chain, pool, now, dayTime);
        while (pool.fillsValidator()) {
            final Validator made = new Validator(validators.size() + 1, TeracoinAddress.key(random), "",
                    pool.validators().size() + 1, id, STAKE, now);
            validators.add(made);
            pool.staked(made.index());
        }
        version++;
        return true;
    }

    /** {@code address} asks the pool {@code id} for its stake back. Whether it had anything staked there. */
    public boolean leave(final TeracoinChain chain, final String id, final String address, final long now,
                         final long dayTime) {
        final StakingPool pool = pools.get(id);
        if (pool == null || !pool.leave(address)) {
            return false;
        }
        payLeaving(chain, pool, now, dayTime);
        version++;
        return true;
    }

    /**
     * The wallet of {@code withdrawal} asks its validator {@code index} to leave: it joins the exit queue. Whether it
     * could; only an active validator of its own can.
     */
    public boolean exit(final int index, final String withdrawal, final long now) {
        final Validator one = validator(index);
        if (one == null || !one.pool().isEmpty() || !one.withdrawal().equals(withdrawal)
                || one.status() != Validator.Status.ACTIVE) {
            return false;
        }
        one.become(Validator.Status.EXITING, now);
        version++;
        return true;
    }

    /**
     * A validator client on the machine {@code machine}, named {@code name} at {@code address}, signed for the
     * validator {@code index} with {@code secret}. A second machine signing for the same key in one epoch slashes it.
     */
    public SignResult sign(final TeracoinChain chain, final int index, final String secret, final String machine,
                           final String name, final String address, final long now) {
        final Validator one = validator(index);
        if (one == null) {
            return SignResult.UNKNOWN;
        }
        if (!one.secret().equals(secret)) {
            return SignResult.WRONG_KEY;
        }
        return signFor(chain, one, machine, name, address, now);
    }

    /** The server {@code machine} running the pool {@code id} is up: it signs for every validator of the pool. */
    public void poolAlive(final TeracoinChain chain, final String id, final String machine, final String name,
                          final String address, final long now) {
        final StakingPool pool = pools.get(id);
        if (pool == null) {
            return;
        }
        for (final int index : pool.validators()) {
            final Validator one = validator(index);
            if (one != null) {
                signFor(chain, one, machine, name, address, now);
            }
        }
    }

    /**
     * Moves time on to {@code now}: after the Merge each slot passed makes its block when its proposer was signing, and
     * each epoch passed is judged. The blocks made.
     */
    public List<FoundBlock> advance(final TeracoinChain chain, final long now, final long dayTime) {
        final List<FoundBlock> made = new ArrayList<>();
        final long slot = slotNumber(now);
        if (slotDone < 0L) {
            slotDone = slot;
        }
        if (slot > slotDone) {
            // A long gap makes the block of its last slot only, as the slots before it found nobody signing.
            slotDone = slot - 1L;
            final FoundBlock block = slot(chain, slotDone, now, dayTime);
            if (block != null) {
                made.add(block);
            }
            slotDone = slot;
        }
        final long epoch = epochOf(now);
        if (epochDone < 0L) {
            epochDone = epoch;
        }
        if (epoch > epochDone) {
            epochDone = epoch;
            endEpoch(chain, epoch, now, dayTime);
        }
        return made;
    }

    /** Staking as it is saved. */
    public Saved saved() {
        final List<Validator.Saved> savedValidators = new ArrayList<>(validators.size());
        for (final Validator one : validators) {
            savedValidators.add(one.saved());
        }
        final List<StakingPool.Saved> savedPools = new ArrayList<>(pools.size());
        for (final StakingPool pool : pools.values()) {
            savedPools.add(pool.saved());
        }
        return new Saved(savedValidators, savedPools, epochDone, slotDone, mergedAt, mergedDayTime, mergedHeight);
    }

    /** Takes up staking as it was saved. */
    public void restore(final Saved saved) {
        validators.clear();
        for (final Validator.Saved one : saved.validators()) {
            validators.add(Validator.restore(one));
        }
        pools.clear();
        for (final StakingPool.Saved pool : saved.pools()) {
            pools.put(pool.id(), StakingPool.restore(pool));
        }
        epochDone = saved.epochDone();
        slotDone = saved.slotDone();
        mergedAt = saved.mergedAt();
        mergedDayTime = saved.mergedDayTime();
        mergedHeight = Math.max(0, saved.mergedHeight());
    }

    private SignResult signFor(final TeracoinChain chain, final Validator one, final String machine,
                               final String name, final String address, final long now) {
        switch (one.status()) {
            case SLASHED -> {
                return SignResult.SLASHED;
            }
            case EXITED, WITHDRAWN -> {
                return SignResult.LEFT;
            }
            default -> {
            }
        }
        final String before = one.signerAddress();
        final boolean twice = one.signedBy(machine, name, address, now);
        version++;
        if (twice && signs(one)) {
            final long penalty = Math.min(one.balance(), SLASH_PENALTY);
            one.slashed(slotNumber(now), before + " " + address, penalty, now, now + SLASH_EXIT_TICKS);
            chain.burn(penalty);
            return SignResult.SLASHED;
        }
        return SignResult.SIGNED;
    }

    /* The block of the slot {@code slot}, made by its proposer when the Merge has come and its client is signing. */
    @Nullable
    private FoundBlock slot(final TeracoinChain chain, final long slot, final long now, final long dayTime) {
        if (!merged()) {
            return null;
        }
        final Validator proposer = proposerOf(slot);
        if (proposer == null || proposer.seen() < 0L || now - proposer.seen() > ONLINE_TICKS + SLOT_TICKS) {
            return null;
        }
        final long reward = networkEpochReward() / ((long) PROPOSER_SHARE * SLOTS);
        proposer.addBalance(reward);
        chain.issue(reward);
        version++;
        return chain.propose(now, dayTime, proposer.signer(), "validator " + proposer.index(),
                proposer.withdrawal());
    }

    /* The epoch before {@code epoch} judged: rewards and penalties, the queues, the withdrawals, the sweep. */
    private void endEpoch(final TeracoinChain chain, final long epoch, final long now, final long dayTime) {
        final long start = (epoch - 1L) * EPOCH_TICKS;
        for (final Validator one : validators) {
            if (signs(one)) {
                final boolean online = one.seen() >= start;
                final long change = online ? epochReward(one.balance()) : -epochReward(one.balance());
                one.judged(online, change);
                if (change > 0L) {
                    chain.issue(change);
                } else {
                    chain.burn(-change);
                }
            }
            one.newEpoch();
        }
        int activated = 0;
        int exited = 0;
        for (final Validator one : validators) {
            if (one.status() == Validator.Status.PENDING && activated < CHURN) {
                one.become(Validator.Status.ACTIVE, now);
                activated++;
            } else if (one.status() == Validator.Status.EXITING && exited < CHURN) {
                one.become(Validator.Status.EXITED, now);
                one.leaveAt(now + WITHDRAW_TICKS);
                exited++;
            }
        }
        withdrawDue(chain, now, dayTime);
        if (epoch % SWEEP_EPOCHS == 0L) {
            sweep(chain, now, dayTime);
        }
        for (final StakingPool pool : pools.values()) {
            coverShortfall(pool, now);
        }
        chain.confirmLate(now);
        version++;
    }

    private void withdrawDue(final TeracoinChain chain, final long now, final long dayTime) {
        for (final Validator one : validators) {
            final boolean leaving = one.status() == Validator.Status.EXITED || one.status() == Validator.Status.SLASHED;
            if (!leaving || one.leavesAt() < 0L || now < one.leavesAt()) {
                continue;
            }
            final long amount = one.empty();
            one.become(Validator.Status.WITHDRAWN, now);
            final StakingPool pool = pools.get(one.pool());
            if (pool != null) {
                pool.validatorBack(one.index(), amount);
                payLeaving(chain, pool, now, dayTime);
            } else {
                chain.creditStaking(one.withdrawal(), amount, LedgerEntry.Kind.WITHDRAWAL,
                        validatorLabel(one.number()), now, dayTime);
            }
        }
    }

    private void sweep(final TeracoinChain chain, final long now, final long dayTime) {
        for (final Validator one : validators) {
            if (!signs(one) || one.balance() <= STAKE) {
                continue;
            }
            final long excess = one.balance() - STAKE;
            one.addBalance(-excess);
            final StakingPool pool = pools.get(one.pool());
            if (pool == null) {
                chain.creditStaking(one.withdrawal(), excess, LedgerEntry.Kind.STAKING_REWARD,
                        validatorLabel(one.number()), now, dayTime);
                continue;
            }
            for (final TeracoinChain.PoolShare share : pool.share(excess)) {
                chain.creditStaking(share.address(), share.amount(), share.fee() ? LedgerEntry.Kind.FEE
                        : LedgerEntry.Kind.STAKING_REWARD, poolLabel(pool.shownName()), now, dayTime);
            }
        }
    }

    private void payLeaving(final TeracoinChain chain, final StakingPool pool, final long now, final long dayTime) {
        for (final StakingPool.Leaving paid : pool.payLeaving()) {
            chain.creditStaking(paid.address(), paid.amount(), LedgerEntry.Kind.WITHDRAWAL,
                    poolLabel(pool.shownName()), now, dayTime);
        }
    }

    /* A pool whose leaving stakers need more than it pools sends its newest active validators to the exit queue. */
    private void coverShortfall(final StakingPool pool, final long now) {
        long coming = 0L;
        for (final int index : pool.validators()) {
            final Validator one = validator(index);
            if (one != null && (one.status() == Validator.Status.EXITING || one.status() == Validator.Status.EXITED
                    || one.status() == Validator.Status.SLASHED)) {
                coming += one.balance();
            }
        }
        final List<Integer> own = pool.validators();
        for (int i = own.size() - 1; i >= 0 && coming < pool.shortfall(); i--) {
            final Validator one = validator(own.get(i));
            if (one != null && one.status() == Validator.Status.ACTIVE) {
                one.become(Validator.Status.EXITING, now);
                coming += one.balance();
            }
        }
    }

    private long networkEpochReward() {
        long total = 0L;
        for (final Validator one : validators) {
            if (signs(one)) {
                total += epochReward(one.balance());
            }
        }
        return total;
    }

    private static boolean signs(final Validator one) {
        return one.status() == Validator.Status.ACTIVE || one.status() == Validator.Status.EXITING;
    }

    /* A slot number stirred, so its proposer is drawn evenly and the same on every reading (SplitMix64). */
    private static long mix(final long slot) {
        long z = slot + 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    /** How a client's signature went. */
    public enum SignResult {
        /** It signed. */
        SIGNED,
        /** No validator has that number. */
        UNKNOWN,
        /** The key file's key is not the validator's. */
        WRONG_KEY,
        /** The validator is slashed: just now, or before. */
        SLASHED,
        /** The validator left the chain. */
        LEFT
    }

    /** Staking as it is saved. */
    public record Saved(List<Validator.Saved> validators, List<StakingPool.Saved> pools, long epochDone,
                        long slotDone, long mergedAt, long mergedDayTime, int mergedHeight) {

        public Saved {
            validators = List.copyOf(validators);
            pools = List.copyOf(pools);
        }
    }
}
