/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The Crypto Wallet's words for Ethera: its coin, its staking and its pools. */
@TextHolder
final class CryptoWalletEtheraTexts {

    static final TextKey TRC = TextKey.of("jsc.crypto_wallet.ethera.trc", "TRC");
    static final TextKey ETA = TextKey.of("jsc.crypto_wallet.ethera.eta", "ETA");
    static final TextKey AMOUNT_ETA = TextKey.of("jsc.crypto_wallet.ethera.amount_eta", "%s ETA");
    static final TextKey STAKING = TextKey.of("jsc.crypto_wallet.tab.staking", "Staking");
    static final TextKey STAKED_LINE = TextKey.of("jsc.crypto_wallet.ethera.staked_line",
            "Staked  %s ETA in %s, earning about %s ETA an hour");
    static final TextKey STAKED_VALIDATORS = TextKey.of("jsc.crypto_wallet.ethera.staked_validators",
            "%s validators");
    static final TextKey STAKED_ONE = TextKey.of("jsc.crypto_wallet.ethera.staked_one", "validator %s, %s");
    static final TextKey VALIDATORS = TextKey.of("jsc.crypto_wallet.ethera.validators", "Validators");
    static final TextKey EACH_HOLDS = TextKey.of("jsc.crypto_wallet.ethera.each_holds",
            "Each holds 32 ETA; its client signs every epoch on a computer that stays on.");
    static final TextKey COLUMN_NUMBER = TextKey.of("jsc.crypto_wallet.ethera.column.number", "No.");
    static final TextKey COLUMN_KEY = TextKey.of("jsc.crypto_wallet.ethera.column.key", "Key file");
    static final TextKey COLUMN_RUNS_ON = TextKey.of("jsc.crypto_wallet.ethera.column.runs_on", "Runs on");
    static final TextKey COLUMN_BALANCE = TextKey.of("jsc.crypto_wallet.ethera.column.balance", "Balance");
    static final TextKey COLUMN_STATUS = TextKey.of("jsc.crypto_wallet.ethera.column.status", "Status");
    static final TextKey COLUMN_UPTIME = TextKey.of("jsc.crypto_wallet.ethera.column.uptime", "Uptime");
    static final TextKey RUNS_ON = TextKey.of("jsc.crypto_wallet.ethera.runs_on", "%s (%s)");
    static final TextKey NOT_SIGNED = TextKey.of("jsc.crypto_wallet.ethera.not_signed", "no client yet");
    static final TextKey STATUS_PENDING = TextKey.of("jsc.crypto_wallet.ethera.status.pending",
            "Waiting, %s ahead");
    static final TextKey STATUS_ACTIVE = TextKey.of("jsc.crypto_wallet.ethera.status.active", "Active");
    static final TextKey STATUS_EXITING = TextKey.of("jsc.crypto_wallet.ethera.status.exiting", "Leaving, queued");
    static final TextKey STATUS_EXITED = TextKey.of("jsc.crypto_wallet.ethera.status.exited", "Out, back in %s");
    static final TextKey STATUS_SLASHED = TextKey.of("jsc.crypto_wallet.ethera.status.slashed", "Slashed, leaving");
    static final TextKey STATUS_WITHDRAWN = TextKey.of("jsc.crypto_wallet.ethera.status.withdrawn", "Withdrawn");
    static final TextKey SLASHED_NOTICE = TextKey.of("jsc.crypto_wallet.ethera.slashed_notice",
            "Validator %s was slashed: its key signed two blocks for slot %s, from %s and from %s at once. 1 ETA was"
                    + " burnt and it leaves the chain in %s with what is left.");
    static final TextKey NEVER_TWO = TextKey.of("jsc.crypto_wallet.ethera.never_two",
            "Never run one key on two machines: a copy of the key file is a second signer.");
    static final TextKey NEW_VALIDATOR = TextKey.of("jsc.crypto_wallet.ethera.new_validator", "New validator (32 ETA)");
    static final TextKey JOIN_POOL = TextKey.of("jsc.crypto_wallet.ethera.join_pool", "Join a staking pool");
    static final TextKey EXIT_VALIDATOR = TextKey.of("jsc.crypto_wallet.ethera.exit_validator", "Exit validator");
    static final TextKey UNDER_32 = TextKey.of("jsc.crypto_wallet.ethera.under_32",
            "Under 32 ETA, a staking pool stakes yours with others' and pays its share less its fee.");
    static final TextKey EVERY_EPOCH = TextKey.of("jsc.crypto_wallet.ethera.every_epoch",
            "Rewards come every epoch, about 6 minutes.");
    static final TextKey ON_CHAIN = TextKey.of("jsc.crypto_wallet.ethera.on_chain", "%s validators on the chain");
    static final TextKey MERGED_LINE = TextKey.of("jsc.crypto_wallet.ethera.merged_line",
            "Ethera is proof of stake since block %s, the Merge.");
    static final TextKey MINED_LINE = TextKey.of("jsc.crypto_wallet.ethera.mined_line",
            "Block %s, difficulty %s, reward %s ETA");
    static final TextKey EPOCH_SLOT = TextKey.of("jsc.crypto_wallet.ethera.epoch_slot", "Epoch %s, slot %s");
    static final TextKey STAKING_IS_ETHERA = TextKey.of("jsc.crypto_wallet.ethera.staking_is_ethera",
            "Staking is Ethera's: switch the wallet to ETA to stake.");
    static final TextKey PRINT_IS_TRC = TextKey.of("jsc.crypto_wallet.ethera.print_is_trc",
            "The 3D printers take TRC: switch the wallet to TRC to print.");
    static final TextKey NO_VALIDATORS = TextKey.of("jsc.crypto_wallet.ethera.no_validators",
            "No validators yet: 32 ETA makes one, signed for by Lightkeep on a computer that stays on.");
    static final TextKey DEPOSIT = TextKey.of("jsc.crypto_wallet.ethera.move.deposit", "Deposit, validator %s");
    static final TextKey STAKED_IN = TextKey.of("jsc.crypto_wallet.ethera.move.staked_in", "Staked in %s");
    static final TextKey STAKING_REWARD = TextKey.of("jsc.crypto_wallet.ethera.move.staking_reward",
            "Staking reward, validator %s");
    static final TextKey POOL_REWARD = TextKey.of("jsc.crypto_wallet.ethera.move.pool_reward",
            "Staking reward, %s");
    static final TextKey WITHDRAWAL = TextKey.of("jsc.crypto_wallet.ethera.move.withdrawal",
            "Stake back, validator %s");
    static final TextKey POOL_WITHDRAWAL = TextKey.of("jsc.crypto_wallet.ethera.move.pool_withdrawal",
            "Stake back from %s");
    static final TextKey POOL_FEE = TextKey.of("jsc.crypto_wallet.ethera.move.pool_fee", "Staking pool fee, %s");
    static final TextKey MINED = TextKey.of("jsc.crypto_wallet.ethera.move.mined", "Mined, block %s");
    static final TextKey POOLS_TITLE = TextKey.of("jsc.crypto_wallet.ethera.pools_title", "Staking pools");
    static final TextKey COLUMN_POOL = TextKey.of("jsc.crypto_wallet.ethera.column.pool", "Pool");
    static final TextKey COLUMN_SERVER = TextKey.of("jsc.crypto_wallet.ethera.column.server", "Server");
    static final TextKey COLUMN_FEE = TextKey.of("jsc.crypto_wallet.ethera.column.fee", "Fee");
    static final TextKey COLUMN_YOURS = TextKey.of("jsc.crypto_wallet.ethera.column.yours", "Yours");
    static final TextKey NO_POOLS = TextKey.of("jsc.crypto_wallet.ethera.no_pools",
            "No staking pool on this network: a rack server runs one with the Staking Pool installed.");
    static final TextKey STAKE_AMOUNT = TextKey.of("jsc.crypto_wallet.ethera.stake_amount", "Stake");
    static final TextKey STAKE = TextKey.of("jsc.crypto_wallet.ethera.stake", "Stake");
    static final TextKey LEAVE = TextKey.of("jsc.crypto_wallet.ethera.leave", "Leave");
    static final TextKey CLOSE = TextKey.of("jsc.crypto_wallet.ethera.close", "Close");
    static final TextKey LEAVING = TextKey.of("jsc.crypto_wallet.ethera.leaving", "%s, leaving");
    static final TextKey NOTE_DEPOSITED = TextKey.of("jsc.crypto_wallet.note.deposited",
            "Staked 32 ETA: its key file is beside the wallet. Run it with Lightkeep on a computer that stays on.");
    static final TextKey NOTE_CANNOT_STAKE = TextKey.of("jsc.crypto_wallet.note.cannot_stake",
            "The wallet does not hold that much ETA.");
    static final TextKey NOTE_JOINED = TextKey.of("jsc.crypto_wallet.note.joined", "Staked in the pool.");
    static final TextKey NOTE_LEAVING = TextKey.of("jsc.crypto_wallet.note.leaving",
            "Asked for the stake back: it comes once the pool has it.");
    static final TextKey NOTE_EXITING = TextKey.of("jsc.crypto_wallet.note.exiting",
            "The validator joined the exit queue; its stake comes back a day after it is out.");
    static final TextKey NOTE_CANNOT_EXIT = TextKey.of("jsc.crypto_wallet.note.cannot_exit",
            "Only an active validator of this wallet can leave.");
    static final TextKey NOTE_NO_POOL = TextKey.of("jsc.crypto_wallet.note.no_pool",
            "That staking pool is not on this network.");
    static final TextKey WAITING_WORD = TextKey.of("jsc.crypto_wallet.ethera.waiting_word", "Waiting");
    static final TextKey DAYS = TextKey.of("jsc.crypto_wallet.ethera.days", "%s days");
    static final TextKey MINUTES = TextKey.of("jsc.crypto_wallet.ethera.minutes", "%s minutes");

    private CryptoWalletEtheraTexts() {
    }
}
