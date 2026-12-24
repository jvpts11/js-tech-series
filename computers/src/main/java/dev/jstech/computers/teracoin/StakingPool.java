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
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * A staking pool on Ethera (computers/docs/design/teracoin.md), kept on the chain as a contract is: stakers with less
 * than 32 ETA pool theirs, every 32 ETA pooled becomes a validator signed for by the pool's server, and the rewards
 * those validators sweep are shared by stake, less the owner's fee, from 0 to 100%. Leaving pays back from what is
 * pooled and not yet staked, or waits for one of the pool's validators to leave. Pure.
 */
public final class StakingPool {

    private final String id;
    private final Map<String, Long> stakes = new LinkedHashMap<>();
    private final Map<String, Long> earned = new LinkedHashMap<>();
    private final List<Integer> validators = new ArrayList<>();
    private final Deque<Leaving> leaving = new ArrayDeque<>();
    private String name = "";
    private String server = "";
    private int feePermille = DEFAULT_FEE;
    private String feeAddress = "";
    private long pooled;
    private long feesEarned;

    /** The fee a new pool takes, in thousandths: 10%. */
    public static final int DEFAULT_FEE = 100;
    /** The most a fee may be, in thousandths: all of it. */
    public static final int MOST_FEE = 1000;
    /** The letters of a pool's name at most. */
    public static final int NAME_MOST = 24;

    /** A pool on the server whose machine is {@code id}. */
    public StakingPool(final String id) {
        this.id = id;
    }

    /** The machine of the server running it, which is the pool on the chain. */
    public String id() {
        return id;
    }

    /** The name its owner gave it, or empty. */
    public String name() {
        return name;
    }

    /** Its name, or its server's until its owner names it. */
    public String shownName() {
        return name.isEmpty() ? server : name;
    }

    public void rename(final String chosen) {
        final String trimmed = chosen.trim();
        name = trimmed.length() > NAME_MOST ? trimmed.substring(0, NAME_MOST) : trimmed;
    }

    /** Its server as the network lists it, kept as the server last said. */
    public String server() {
        return server;
    }

    public void setServer(final String shown) {
        server = shown;
    }

    public int feePermille() {
        return feePermille;
    }

    public void setFee(final int permille) {
        feePermille = Math.max(0, Math.min(MOST_FEE, permille));
    }

    /** The address its fee goes to; with none, no fee is taken. */
    public String feeAddress() {
        return feeAddress;
    }

    public void setFeeAddress(final String address) {
        feeAddress = address.trim();
    }

    /** What is pooled and not yet a validator's. */
    public long pooled() {
        return pooled;
    }

    /** Every staker's stake, by address, in the order they joined. */
    public Map<String, Long> stakes() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(stakes));
    }

    /** What {@code address} has staked in it. */
    public long stakeOf(final String address) {
        return stakes.getOrDefault(address, 0L);
    }

    /** Everything staked in it together. */
    public long staked() {
        long total = 0L;
        for (final long one : stakes.values()) {
            total += one;
        }
        return total;
    }

    /** What {@code address} has earned from it so far. */
    public long earnedBy(final String address) {
        return earned.getOrDefault(address, 0L);
    }

    /** What its fee has paid its owner so far. */
    public long feesEarned() {
        return feesEarned;
    }

    /** Its validators, by their numbers on the chain. */
    public List<Integer> validators() {
        return List.copyOf(validators);
    }

    /** The stakers waiting to be paid back, the first in line first. */
    public List<Leaving> leaving() {
        return List.copyOf(leaving);
    }

    /** {@code address} staked {@code amount} more. */
    public void join(final String address, final long amount) {
        if (amount <= 0L) {
            return;
        }
        stakes.merge(address, amount, Long::sum);
        pooled += amount;
    }

    /** Whether enough is pooled for one more validator. */
    public boolean fillsValidator() {
        return pooled >= Staking.STAKE;
    }

    /** One more validator, {@code index} on the chain, took 32 ETA of what is pooled. */
    public void staked(final int index) {
        validators.add(index);
        pooled -= Staking.STAKE;
    }

    /** {@code address} asks for its whole stake back; it waits in line. Whether it had anything staked. */
    public boolean leave(final String address) {
        final long stake = stakes.getOrDefault(address, 0L);
        if (stake <= 0L) {
            return false;
        }
        if (leaving.stream().anyMatch(one -> one.address().equals(address))) {
            // In line already: what it staked since it asked leaves with the rest, at the place it has.
            replaceLeaving(one -> one.address().equals(address) ? new Leaving(address, stake) : one);
            return true;
        }
        leaving.addLast(new Leaving(address, stake));
        return true;
    }

    /** What the line still needs beyond what is pooled; above 0, one of its validators has to leave. */
    public long shortfall() {
        long wanted = 0L;
        for (final Leaving one : leaving) {
            wanted += one.amount();
        }
        return Math.max(0L, wanted - pooled);
    }

    /**
     * Pays back the stakers in line while what is pooled covers them, the first first: what each takes, so the chain
     * pays it. What they asked for leaves the pool, and what they staked since stays in it. What its validators lost
     * is taken off every stake first, so the line never waits for ETA the pool does not have.
     */
    public List<Leaving> payLeaving() {
        shareLosses();
        final List<Leaving> paid = new ArrayList<>();
        while (!leaving.isEmpty() && leaving.peekFirst().amount() <= pooled) {
            final Leaving one = leaving.removeFirst();
            pooled -= one.amount();
            final long left = stakeOf(one.address()) - one.amount();
            if (left > 0L) {
                stakes.put(one.address(), left);
            } else {
                stakes.remove(one.address());
            }
            if (one.amount() > 0L) {
                paid.add(one);
            }
        }
        return paid;
    }

    /** A validator of the pool left with {@code amount}: it is pooled again, and no longer the pool's. */
    public void validatorBack(final int index, final long amount) {
        validators.remove(Integer.valueOf(index));
        pooled += amount;
    }

    /**
     * Shares {@code reward} swept from its validators by stake, the owner's fee taken first when it named an address:
     * what each address gets, the fee marked.
     */
    public List<TeracoinChain.PoolShare> share(final long reward) {
        final List<TeracoinChain.PoolShare> out = new ArrayList<>();
        final long total = staked();
        if (reward <= 0L || total <= 0L) {
            return out;
        }
        long fee = 0L;
        if (!feeAddress.isEmpty() && Coin.ETA.valid(feeAddress)) {
            fee = reward * feePermille / MOST_FEE;
        }
        final long shared = reward - fee;
        long given = 0L;
        final List<Map.Entry<String, Long>> each = new ArrayList<>(stakes.entrySet());
        for (int i = 0; i < each.size(); i++) {
            final Map.Entry<String, Long> staker = each.get(i);
            // The last staker takes what rounding left, so the whole reward is paid and none is made.
            final long part = i == each.size() - 1 ? shared - given
                    : (long) ((double) shared * staker.getValue() / total);
            given += part;
            if (part > 0L) {
                out.add(new TeracoinChain.PoolShare(staker.getKey(), part, false));
                earned.merge(staker.getKey(), part, Long::sum);
            }
        }
        if (fee > 0L) {
            out.add(new TeracoinChain.PoolShare(feeAddress, fee, true));
            feesEarned += fee;
        }
        return out;
    }

    /** The pool as it is saved. */
    public Saved saved() {
        return new Saved(id, name, server, feePermille, feeAddress, pooled, feesEarned, stakes, earned, validators,
                List.copyOf(leaving));
    }

    /** The pool as it was saved. */
    public static StakingPool restore(final Saved saved) {
        final StakingPool out = new StakingPool(saved.id());
        out.name = saved.name();
        out.server = saved.server();
        out.setFee(saved.feePermille());
        out.feeAddress = saved.feeAddress();
        out.pooled = Math.max(0L, saved.pooled());
        out.feesEarned = Math.max(0L, saved.feesEarned());
        out.stakes.putAll(saved.stakes());
        out.earned.putAll(saved.earned());
        out.validators.addAll(saved.validators());
        out.leaving.addAll(saved.leaving());
        return out;
    }

    /*
     * Takes what validators that came back lost, to going offline or being slashed, off every stake by its size: what
     * is staked is then what the pool has, pooled and in the validators it still runs.
     */
    private void shareLosses() {
        final long total = staked();
        final long lost = total - pooled - Staking.STAKE * validators.size();
        if (lost <= 0L || total <= 0L) {
            return;
        }
        final List<Map.Entry<String, Long>> each = new ArrayList<>(stakes.entrySet());
        long taken = 0L;
        for (int i = 0; i < each.size(); i++) {
            final long stake = each.get(i).getValue();
            final long share = i == each.size() - 1 ? lost - taken : (long) ((double) lost * stake / total);
            final long off = Math.min(stake, Math.max(0L, share));
            taken += off;
            stakes.put(each.get(i).getKey(), stake - off);
        }
        replaceLeaving(one -> new Leaving(one.address(), Math.min(one.amount(), stakeOf(one.address()))));
        stakes.values().removeIf(left -> left <= 0L);
    }

    /* Puts what {@code change} makes of each staker in line in its place. */
    private void replaceLeaving(final UnaryOperator<Leaving> change) {
        final List<Leaving> changed = leaving.stream().map(change).toList();
        leaving.clear();
        leaving.addAll(changed);
    }

    /** A staker waiting to be paid back {@code amount}. */
    public record Leaving(String address, long amount) {
    }

    /** A pool as it is saved. */
    public record Saved(String id, String name, String server, int feePermille, String feeAddress, long pooled,
                        long feesEarned, Map<String, Long> stakes, Map<String, Long> earned, List<Integer> validators,
                        List<Leaving> leaving) {

        public Saved {
            stakes = Collections.unmodifiableMap(new LinkedHashMap<>(stakes));
            earned = Collections.unmodifiableMap(new LinkedHashMap<>(earned));
            validators = List.copyOf(validators);
            leaving = List.copyOf(leaving);
        }
    }
}
