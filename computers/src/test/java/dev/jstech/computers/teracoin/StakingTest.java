/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StakingTest {

    private TeracoinChain chain;
    private Staking staking;
    private TeracoinChain.Keys wallet;

    private static final long EPOCH = Staking.EPOCH_TICKS;

    @BeforeEach
    void setUp() {
        chain = new TeracoinChain(Coin.ETA, new TeracoinRules(300L, Trc.of(100), false, 1, 100, 0.0, true, 0L, 4.0,
                10, 1L));
        staking = new Staking();
        wallet = chain.createWallet(new Random(1));
        final FoundBlock found = chain.resolve(1L, 0L, 0L, List.of(new MinerOffer("rig", "rig",
                MinerKinds.machine("personal_computer"), wallet.address(), Long.MAX_VALUE / 4, "")), new Random(2));
        assertNotNull(found);
        chain.creditAlone(found);
    }

    @Test
    void deposit_takes32EtaAndWaitsInTheQueue() {
        final Validator made = deposit(1);

        assertNotNull(made);
        assertEquals(Trc.of(68), chain.balance(wallet.address()));
        assertEquals(Validator.Status.PENDING, made.status());
        assertEquals(1, staking.of(wallet.address()).size());
        assertEquals(2, staking.nextNumber(wallet.address()));
    }

    @Test
    void deposit_refusesAWalletThatCannotPay() {
        deposit(1);
        deposit(2);
        deposit(3);

        assertNull(deposit(4));
        assertEquals(3, staking.validators().size());
    }

    @Test
    void endEpoch_activatesFourAValidatorsAtMost() {
        final TeracoinChain.Keys rich = fund(Trc.of(32 * 6), 5);
        for (int i = 1; i <= 6; i++) {
            assertNotNull(staking.deposit(chain, rich.address(), rich.key(), i, 10L, 0L, new Random(i)));
        }

        staking.advance(chain, 10L, 0L);
        staking.advance(chain, EPOCH, 0L);

        assertEquals(4, staking.activeCount());
        assertEquals(1, staking.queueAhead(6));
    }

    @Test
    void endEpoch_paysAValidatorWhoseClientSignedAndChargesOneThatDidNot() {
        final Validator signing = deposit(1);
        final Validator quiet = deposit(2);
        activate();

        staking.sign(chain, signing.index(), signing.secret(), "m1", "srv-vault", "10.24.0.21", EPOCH + 100L);
        staking.advance(chain, 2 * EPOCH, 0L);

        assertTrue(signing.balance() > Staking.STAKE);
        assertTrue(quiet.balance() < Staking.STAKE);
        assertEquals(1000, signing.uptimePermille());
        assertEquals(0, quiet.uptimePermille());
    }

    @Test
    void sign_slashesAKeyRunningOnTwoMachinesInOneEpoch() {
        final Validator one = deposit(1);
        activate();

        assertEquals(Staking.SignResult.SIGNED, staking.sign(chain, one.index(), one.secret(), "m1", "srv-vault",
                "10.24.0.21", EPOCH + 10L));
        final Staking.SignResult second = staking.sign(chain, one.index(), one.secret(), "m2", "node-07",
                "10.24.0.35", EPOCH + 20L);

        assertEquals(Staking.SignResult.SLASHED, second);
        assertEquals(Validator.Status.SLASHED, one.status());
        assertEquals(Staking.STAKE - Staking.SLASH_PENALTY, one.balance());
        assertEquals("10.24.0.21 10.24.0.35", one.slashedBy());
    }

    @Test
    void sign_letsTheSameMachineSignAgain() {
        final Validator one = deposit(1);
        activate();

        staking.sign(chain, one.index(), one.secret(), "m1", "srv-vault", "10.24.0.21", EPOCH + 10L);

        assertEquals(Staking.SignResult.SIGNED, staking.sign(chain, one.index(), one.secret(), "m1", "srv-vault",
                "10.24.0.21", EPOCH + 30L));
    }

    @Test
    void sign_refusesAWrongKey() {
        final Validator one = deposit(1);

        assertEquals(Staking.SignResult.WRONG_KEY, staking.sign(chain, one.index(), "nope", "m1", "a", "b", 5L));
        assertEquals(Staking.SignResult.UNKNOWN, staking.sign(chain, 99, "nope", "m1", "a", "b", 5L));
    }

    @Test
    void slashed_leavesWithWhatIsLeftAfter36Days() {
        final Validator one = deposit(1);
        activate();
        staking.sign(chain, one.index(), one.secret(), "m1", "a", "10.0.0.1", EPOCH + 10L);
        staking.sign(chain, one.index(), one.secret(), "m2", "b", "10.0.0.2", EPOCH + 20L);
        final long before = chain.balance(wallet.address());

        final long later = EPOCH + 20L + Staking.SLASH_EXIT_TICKS;
        staking.advance(chain, (later / EPOCH + 1) * EPOCH, 0L);

        assertEquals(Validator.Status.WITHDRAWN, one.status());
        assertEquals(before + Staking.STAKE - Staking.SLASH_PENALTY, chain.balance(wallet.address()));
    }

    @Test
    void exit_goesThroughTheQueueAndPaysTheStakeBackADayLater() {
        final Validator one = deposit(1);
        activate();
        final long before = chain.balance(wallet.address());

        assertTrue(staking.exit(one.index(), wallet.address(), EPOCH + 5L));
        staking.advance(chain, 2 * EPOCH, 0L);
        assertEquals(Validator.Status.EXITED, one.status());
        final long due = one.leavesAt();
        staking.advance(chain, (due / EPOCH + 1) * EPOCH, 0L);

        assertEquals(Validator.Status.WITHDRAWN, one.status());
        assertTrue(chain.balance(wallet.address()) >= before + Staking.STAKE - Trc.of(1));
    }

    @Test
    void exit_refusesSomeoneElsesValidator() {
        final Validator one = deposit(1);
        activate();

        assertFalse(staking.exit(one.index(), "eta1qsomeoneelse", EPOCH + 5L));
    }

    @Test
    void sweep_paysWhatIsAboveTheStakeToTheWallet() {
        final Validator one = deposit(1);
        activate();
        final long before = chain.balance(wallet.address());

        for (long epoch = 1; epoch < Staking.SWEEP_EPOCHS; epoch++) {
            staking.sign(chain, one.index(), one.secret(), "m1", "a", "10.0.0.1", epoch * EPOCH + 10L);
            staking.advance(chain, (epoch + 1) * EPOCH, 0L);
        }

        assertEquals(Staking.STAKE, one.balance());
        assertTrue(chain.balance(wallet.address()) > before);
        assertEquals(LedgerEntry.Kind.STAKING_REWARD, chain.history(wallet.address(), 1).get(0).kind());
        assertEquals(1, Staking.labelledValidator(chain.history(wallet.address(), 1).get(0).label()));
    }

    @Test
    void rate_fallsAsMoreIsStaked() {
        final Validator one = deposit(1);
        activate();
        final double alone = staking.rate();
        final TeracoinChain.Keys rich = fund(Trc.of(32 * 20), 6);
        for (int i = 1; i <= 20; i++) {
            staking.deposit(chain, rich.address(), rich.key(), i, EPOCH + 1L, 0L, new Random(i));
        }
        for (long epoch = 2; epoch <= 7; epoch++) {
            staking.advance(chain, epoch * EPOCH, 0L);
        }

        assertEquals(21, staking.activeCount());
        assertTrue(staking.rate() < alone);
        assertEquals(Validator.Status.ACTIVE, one.status());
    }

    @Test
    void advance_makesBlocksOnlyAfterTheMerge() {
        final Validator one = deposit(1);
        activate();
        final int height = chain.height();
        staking.sign(chain, one.index(), one.secret(), "m1", "a", "10.0.0.1", EPOCH + Staking.SLOT_TICKS * 2 - 5L);

        assertTrue(staking.advance(chain, EPOCH + Staking.SLOT_TICKS * 2, 0L).isEmpty());
        staking.merge(EPOCH, 0L, height);
        staking.sign(chain, one.index(), one.secret(), "m1", "a", "10.0.0.1", EPOCH + Staking.SLOT_TICKS * 3 - 5L);
        final List<FoundBlock> made = staking.advance(chain, EPOCH + Staking.SLOT_TICKS * 3, 0L);

        assertEquals(1, made.size());
        assertEquals(height + 1, chain.height());
    }

    @Test
    void pool_turnsEvery32EtaPooledIntoAValidatorAndSharesItsRewardLessTheFee() {
        final TeracoinChain.Keys owner = chain.createWallet(new Random(9));
        final TeracoinChain.Keys other = fund(Trc.of(20), 7);
        final StakingPool pool = staking.poolOn("srv", "srv-vault");
        pool.setFeeAddress(owner.address());
        pool.setFee(100);

        assertTrue(staking.join(chain, "srv", wallet.address(), wallet.key(), Trc.of(20), 5L, 0L, new Random(3)));
        assertTrue(pool.validators().isEmpty());
        assertTrue(staking.join(chain, "srv", other.address(), other.key(), Trc.of(20), 6L, 0L, new Random(4)));

        assertEquals(1, pool.validators().size());
        assertEquals(Trc.of(8), pool.pooled());
        final List<TeracoinChain.PoolShare> shares = pool.share(Trc.of(1));
        assertEquals(Trc.of(1) / 10, shares.get(shares.size() - 1).amount());
        long total = 0L;
        for (final TeracoinChain.PoolShare share : shares) {
            total += share.amount();
        }
        assertEquals(Trc.of(1), total);
    }

    @Test
    void pool_paysALeavingStakerFromWhatIsPooled() {
        final StakingPool pool = staking.poolOn("srv", "srv-vault");
        staking.join(chain, "srv", wallet.address(), wallet.key(), Trc.of(10), 5L, 0L, new Random(3));
        final long before = chain.balance(wallet.address());

        assertTrue(staking.leave(chain, "srv", wallet.address(), 6L, 0L));

        assertEquals(before + Trc.of(10), chain.balance(wallet.address()));
        assertEquals(0L, pool.stakeOf(wallet.address()));
    }

    @Test
    void pool_keepsWhatAStakerAddedWhileWaitingToLeave() {
        final StakingPool pool = new StakingPool("srv");
        pool.join("alex", Trc.of(10));
        pool.join("sam", Trc.of(22));
        pool.staked(1);
        assertTrue(pool.leave("alex"));
        pool.join("alex", Trc.of(5));
        assertTrue(pool.payLeaving().isEmpty(), "5 pooled do not cover the 10 asked for");

        pool.join("sam", Trc.of(10));

        assertEquals(List.of(new StakingPool.Leaving("alex", Trc.of(10))), pool.payLeaving());
        assertEquals(Trc.of(5), pool.stakeOf("alex"));
        assertEquals(Trc.of(5), pool.pooled());

        assertTrue(pool.leave("alex"));
        assertEquals(List.of(new StakingPool.Leaving("alex", Trc.of(5))), pool.payLeaving());
        assertEquals(0L, pool.stakeOf("alex"));
    }

    @Test
    void pool_sharesWhatAValidatorLostSoEveryoneCanLeave() {
        final StakingPool pool = new StakingPool("srv");
        pool.join("alex", Trc.of(24));
        pool.join("sam", Trc.of(8));
        pool.staked(1);
        pool.leave("alex");
        pool.leave("sam");

        pool.validatorBack(1, Trc.of(28));

        assertEquals(List.of(new StakingPool.Leaving("alex", Trc.of(21)), new StakingPool.Leaving("sam", Trc.of(7))),
                pool.payLeaving());
        assertEquals(0L, pool.staked());
        assertEquals(0L, pool.pooled());
    }

    @Test
    void pool_sendsAValidatorToTheExitQueueWhenALeavingStakerNeedsMore() {
        final StakingPool pool = staking.poolOn("srv", "srv-vault");
        staking.join(chain, "srv", wallet.address(), wallet.key(), Trc.of(32), 5L, 0L, new Random(3));
        activate();

        staking.leave(chain, "srv", wallet.address(), EPOCH + 1L, 0L);
        staking.advance(chain, 2 * EPOCH, 0L);

        final Validator theirs = staking.validator(pool.validators().get(0));
        assertNotNull(theirs);
        assertEquals(Validator.Status.EXITING, theirs.status());
    }

    @Test
    void nextProposal_findsASlotOfTheOnlyActiveValidator() {
        final Validator one = deposit(1);
        activate();

        assertEquals(Staking.slotNumber(EPOCH) + 1, staking.nextProposal(one.index(), EPOCH));
    }

    @Test
    void labels_readBackWhatTheyWrite() {
        assertEquals(3, Staking.labelledValidator(Staking.validatorLabel(3)));
        assertEquals("ores-stake", Staking.labelledPool(Staking.poolLabel("ores-stake")));
        assertEquals(0, Staking.labelledValidator("Bob"));
        assertEquals("", Staking.labelledPool("Bob"));
    }

    @Test
    void saved_restoresValidatorsAndPools() {
        deposit(1);
        staking.poolOn("srv", "srv-vault").rename("ores-stake");
        staking.merge(5L, 6L, 7);

        final Staking copy = new Staking();
        copy.restore(staking.saved());

        assertEquals(1, copy.validators().size());
        assertEquals("ores-stake", copy.pool("srv").shownName());
        assertTrue(copy.merged());
        assertEquals(7, copy.mergedHeight());
    }

    private Validator deposit(final int number) {
        return staking.deposit(chain, wallet.address(), wallet.key(), number, 10L, 0L, new Random(number));
    }

    /* Starts the epoch clock and judges the first epoch, so every pending validator becomes active. */
    private void activate() {
        staking.advance(chain, 10L, 0L);
        staking.advance(chain, EPOCH, 0L);
    }

    /* A new wallet, mined for until it holds {@code amount}. */
    private TeracoinChain.Keys fund(final long amount, final int seed) {
        final TeracoinChain.Keys keys = chain.createWallet(new Random(seed));
        long tick = 2L;
        while (chain.balance(keys.address()) < amount) {
            final FoundBlock found = chain.resolve(tick++, 0L, 0L, List.of(new MinerOffer("rig2", "rig2",
                    MinerKinds.machine("personal_computer"), keys.address(), Long.MAX_VALUE / 4, "")),
                    new Random(seed + tick));
            assertNotNull(found);
            chain.creditAlone(found);
        }
        return keys;
    }
}
