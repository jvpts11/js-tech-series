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

/** The Staking Panel's words. */
@TextHolder
final class StakingPanelTexts {

    static final TextKey TITLE = TextKey.of("jsc.staking_panel.title", "Staking Panel");
    static final TextKey POOL = TextKey.of("jsc.staking_panel.tab.pool", "Pool");
    static final TextKey STAKERS = TextKey.of("jsc.staking_panel.tab.stakers", "Stakers");
    static final TextKey VALIDATORS = TextKey.of("jsc.staking_panel.tab.validators", "Validators");
    static final TextKey SETTINGS = TextKey.of("jsc.staking_panel.tab.settings", "Settings");
    static final TextKey NO_POOL = TextKey.of("jsc.staking_panel.no_pool", "No staking pool on this network");
    static final TextKey NO_POOL_HINT = TextKey.of("jsc.staking_panel.no_pool_hint",
            "A rack server runs one with the Staking Pool installed and switched on.");
    static final TextKey HEADER = TextKey.of("jsc.staking_panel.header", "%s, on %s (%s), fee %s");
    static final TextKey STAKED = TextKey.of("jsc.staking_panel.staked", "Staked");
    static final TextKey POOLED = TextKey.of("jsc.staking_panel.pooled", "Not yet staked");
    static final TextKey VALIDATORS_TILE = TextKey.of("jsc.staking_panel.validators_tile", "Validators");
    static final TextKey FEES = TextKey.of("jsc.staking_panel.fees", "Fees earned");
    static final TextKey RATE = TextKey.of("jsc.staking_panel.rate", "A year");
    static final TextKey AMOUNT = TextKey.of("jsc.staking_panel.amount", "%s ETA");
    static final TextKey OF_KEYS = TextKey.of("jsc.staking_panel.of_keys", "%s of %s");
    static final TextKey COLUMN_STAKER = TextKey.of("jsc.staking_panel.column.staker", "Staker");
    static final TextKey COLUMN_STAKED = TextKey.of("jsc.staking_panel.column.staked", "Staked");
    static final TextKey COLUMN_SHARE = TextKey.of("jsc.staking_panel.column.share", "Share");
    static final TextKey COLUMN_EARNED = TextKey.of("jsc.staking_panel.column.earned", "Earned");
    static final TextKey COLUMN_NUMBER = TextKey.of("jsc.staking_panel.column.number", "No.");
    static final TextKey COLUMN_INDEX = TextKey.of("jsc.staking_panel.column.index", "On the chain");
    static final TextKey COLUMN_BALANCE = TextKey.of("jsc.staking_panel.column.balance", "Balance");
    static final TextKey COLUMN_STATUS = TextKey.of("jsc.staking_panel.column.status", "Status");
    static final TextKey COLUMN_UPTIME = TextKey.of("jsc.staking_panel.column.uptime", "Uptime");
    static final TextKey COLUMN_LAST = TextKey.of("jsc.staking_panel.column.last", "Last epoch");
    static final TextKey WHO = TextKey.of("jsc.staking_panel.who", "%s  (%s)");
    static final TextKey LEAVING = TextKey.of("jsc.staking_panel.leaving", "%s, leaving");
    static final TextKey NO_STAKERS = TextKey.of("jsc.staking_panel.no_stakers",
            "Nobody has staked here yet: stakers join from their Crypto Wallet's Staking tab.");
    static final TextKey NO_VALIDATORS = TextKey.of("jsc.staking_panel.no_validators",
            "No validator yet: every 32 ETA pooled becomes one.");
    static final TextKey YOURS = TextKey.of("jsc.staking_panel.yours",
            "%s, on %s. You own it: these settings are yours alone.");
    static final TextKey NAME = TextKey.of("jsc.staking_panel.name", "Name");
    static final TextKey FEE = TextKey.of("jsc.staking_panel.fee", "Fee");
    static final TextKey FEE_TO = TextKey.of("jsc.staking_panel.fee_to", "Fee paid to");
    static final TextKey RUN_ON = TextKey.of("jsc.staking_panel.run_on", "Validators run on");
    static final TextKey RUN_ON_VALUE = TextKey.of("jsc.staking_panel.run_on_value",
            "%s (%s), %s of %s keys in use");
    static final TextKey POOLED_HEADING = TextKey.of("jsc.staking_panel.pooled_heading", "Pooled");
    static final TextKey EVERY_32 = TextKey.of("jsc.staking_panel.every_32",
            "Every 32 ETA pooled becomes a validator on the pool's server; rewards are shared by stake.");
    static final TextKey LINE = TextKey.of("jsc.staking_panel.line", "Epoch %s, slot %s, %s validators");
    static final TextKey A_YEAR = TextKey.of("jsc.staking_panel.a_year", "About %s a year before the fee");
    static final TextKey PERCENT = TextKey.of("jsc.staking_panel.percent", "%s%%");
    static final TextKey ACTIVE = TextKey.of("jsc.staking_panel.status.active", "Active");
    static final TextKey PENDING = TextKey.of("jsc.staking_panel.status.pending", "Waiting");
    static final TextKey EXITING = TextKey.of("jsc.staking_panel.status.exiting", "Leaving");
    static final TextKey SLASHED = TextKey.of("jsc.staking_panel.status.slashed", "Slashed");
    static final TextKey WITHDRAWN = TextKey.of("jsc.staking_panel.status.withdrawn", "Withdrawn");

    private StakingPanelTexts() {
    }
}
