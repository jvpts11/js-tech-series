/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.IStableName;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * One of Ethera's validators (computers/docs/design/teracoin.md): 32 ETA staked from a wallet, or pooled by a staking
 * pool, signed for by a validator client running its key on a computer. It waits in the activation queue, then earns
 * every epoch its client was on and loses a little every epoch it was off; the same key running on two machines at
 * once is slashed, loses one ETA and leaves. Its balance above 32 ETA is swept to its withdrawal address. Pure.
 */
public final class Validator {

    private final int index;
    private final String secret;
    private final String withdrawal;
    private final int number;
    private final String pool;
    private long balance;
    private Status status;
    private long statusSince;
    private long leavesAt = -1L;
    private int epochsOnline;
    private int epochsActive;
    private long lastReward;
    private long seen = -1L;
    private String signer = "";
    private String signerAddress = "";
    private long slashedSlot = -1L;
    private String slashedBy = "";
    /* The machines that signed for it this epoch; not saved, as an epoch is short and its end judges it. */
    private final Set<String> signersThisEpoch = new LinkedHashSet<>();

    /**
     * A validator just deposited.
     *
     * @param index      its number on the chain, from 1
     * @param secret     the key its client signs with
     * @param withdrawal the address its stake and rewards go to
     * @param number     its number among its wallet's or its pool's validators, from 1
     * @param pool       the staking pool it belongs to, or empty for a validator of its own
     * @param balance    what it holds, in hundred-millionths of an ETA
     * @param now        when it was deposited, in game ticks
     */
    public Validator(final int index, final String secret, final String withdrawal, final int number,
                     final String pool, final long balance, final long now) {
        this.index = index;
        this.secret = secret;
        this.withdrawal = withdrawal;
        this.number = number;
        this.pool = pool;
        this.balance = balance;
        this.status = Status.PENDING;
        this.statusSince = now;
    }

    public int index() {
        return index;
    }

    public String secret() {
        return secret;
    }

    public String withdrawal() {
        return withdrawal;
    }

    public int number() {
        return number;
    }

    public String pool() {
        return pool;
    }

    public long balance() {
        return balance;
    }

    public Status status() {
        return status;
    }

    /** When it came to its status, in game ticks. */
    public long statusSince() {
        return statusSince;
    }

    /** When a slashed or exited validator's balance goes back to its withdrawal address, or -1. */
    public long leavesAt() {
        return leavesAt;
    }

    /** Its uptime since it became active, in thousandths; 0 before its first epoch. */
    public int uptimePermille() {
        return epochsActive == 0 ? 0 : (int) (epochsOnline * 1000L / epochsActive);
    }

    public int epochsActive() {
        return epochsActive;
    }

    /** What its last epoch brought it, or minus what it cost it. */
    public long lastReward() {
        return lastReward;
    }

    /** When a client last signed for it, in game ticks, or -1. */
    public long seen() {
        return seen;
    }

    /** The machine whose client last signed for it, by its name. */
    public String signer() {
        return signer;
    }

    /** That machine's address on its network. */
    public String signerAddress() {
        return signerAddress;
    }

    /** The slot it was slashed for signing twice in, or -1. */
    public long slashedSlot() {
        return slashedSlot;
    }

    /** The two machines that signed for it at once, as its slashing says them. */
    public String slashedBy() {
        return slashedBy;
    }

    /** Whether it still counts on the chain: waiting, active or on its way out, not yet paid back. */
    public boolean onChain() {
        return status != Status.WITHDRAWN;
    }

    /** The machines that signed for it this epoch. */
    public Set<String> signersThisEpoch() {
        return Set.copyOf(signersThisEpoch);
    }

    /** The validator as it is saved. */
    public Saved saved() {
        return new Saved(index, secret, withdrawal, number, pool, balance, status, statusSince, leavesAt,
                epochsOnline, epochsActive, lastReward, seen, signer, signerAddress, slashedSlot, slashedBy);
    }

    /** The validator as it was saved. */
    public static Validator restore(final Saved saved) {
        final Validator out = new Validator(saved.index(), saved.secret(), saved.withdrawal(), saved.number(),
                saved.pool(), saved.balance(), saved.statusSince());
        out.status = saved.status();
        out.leavesAt = saved.leavesAt();
        out.epochsOnline = Math.max(0, saved.epochsOnline());
        out.epochsActive = Math.max(0, saved.epochsActive());
        out.lastReward = saved.lastReward();
        out.seen = saved.seen();
        out.signer = saved.signer();
        out.signerAddress = saved.signerAddress();
        out.slashedSlot = saved.slashedSlot();
        out.slashedBy = saved.slashedBy();
        return out;
    }

    /* A client on {@code machine} signed for it; whether another machine had signed this epoch already. */
    boolean signedBy(final String machine, final String name, final String address, final long now) {
        seen = now;
        signer = name;
        signerAddress = address;
        signersThisEpoch.add(machine);
        return signersThisEpoch.size() > 1;
    }

    void become(final Status next, final long now) {
        status = next;
        statusSince = now;
    }

    void leaveAt(final long tick) {
        leavesAt = tick;
    }

    void slashed(final long slot, final String by, final long penalty, final long now, final long exitAt) {
        balance = Math.max(0L, balance - penalty);
        slashedSlot = slot;
        slashedBy = by;
        lastReward = -penalty;
        become(Status.SLASHED, now);
        leavesAt = exitAt;
    }

    /* Its epoch judged: online or not, and what that brought or cost it. */
    void judged(final boolean online, final long change) {
        epochsActive++;
        if (online) {
            epochsOnline++;
        }
        lastReward = change;
        balance = Math.max(0L, balance + change);
    }

    void addBalance(final long amount) {
        balance = Math.max(0L, balance + amount);
    }

    /* Takes everything it holds, for its withdrawal. */
    long empty() {
        final long all = balance;
        balance = 0L;
        return all;
    }

    void newEpoch() {
        signersThisEpoch.clear();
    }

    /** How a validator stands, each with the number and the name it travels and is saved by. */
    public enum Status implements IStableId, IStableName {
        /** Deposited, waiting in the activation queue. */
        PENDING(0, "pending"),
        /** Signing and earning. */
        ACTIVE(1, "active"),
        /** Asked to leave, waiting in the exit queue, still signing. */
        EXITING(2, "exiting"),
        /** Out of the exit queue; its balance goes back after the withdrawal delay. */
        EXITED(3, "exited"),
        /** Its key signed on two machines at once; it lost one ETA and leaves. */
        SLASHED(4, "slashed"),
        /** Its balance went back to its withdrawal address. */
        WITHDRAWN(5, "withdrawn");

        private final int id;
        private final String serializedName;

        Status(final int id, final String serializedName) {
            this.id = id;
            this.serializedName = serializedName;
        }

        @Override
        public int id() {
            return id;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }

    /** A validator as it is saved. */
    public record Saved(int index, String secret, String withdrawal, int number, String pool, long balance,
                        Status status, long statusSince, long leavesAt, int epochsOnline, int epochsActive,
                        long lastReward, long seen, String signer, String signerAddress, long slashedSlot,
                        String slashedBy) {
    }
}
