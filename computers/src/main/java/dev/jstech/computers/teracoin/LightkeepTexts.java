/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** Lightkeep's words at the prompt. */
@TextHolder
public final class LightkeepTexts {

    public static final TextKey SUMMARY = TextKey.of("jsc.lightkeep.summary",
            "Ethera's validator client: signs for this computer's validator keys");
    public static final TextKey USAGE = TextKey.of("jsc.lightkeep.usage", "lightkeep validator start | stop | status");
    public static final TextKey DESCRIPTION = TextKey.of("jsc.lightkeep.description",
            "lightkeep validator start keeps it signing in the background while the computer is on, for every"
                    + " validator key file the computer holds, where it keeps its wallets or on a USB stick.");
    public static final TextKey DESCRIPTION_SLASHING = TextKey.of("jsc.lightkeep.description_slashing",
            "An epoch it misses costs its validators a little. The same key signing on two machines in one epoch"
                    + " is slashed: one ETA burnt, and the validator leaves the chain.");
    public static final TextKey EXAMPLE_START = TextKey.of("jsc.lightkeep.example.start",
            "sign in the background for the validator keys this computer holds");
    public static final TextKey EXAMPLE_STATUS = TextKey.of("jsc.lightkeep.example.status",
            "each validator's balance, status, last duty and uptime");
    public static final TextKey CANNOT = TextKey.of("jsc.lightkeep.cannot", "This machine cannot run a validator.");
    public static final TextKey BANNER = TextKey.of("jsc.lightkeep.banner", "Lightkeep %s, Ethera validator client");
    public static final TextKey CHAIN = TextKey.of("jsc.lightkeep.chain",
            "chain  epoch %s  slot %s of 32  finalised %s  peers %s");
    public static final TextKey KEY = TextKey.of("jsc.lightkeep.column.key", "KEY");
    public static final TextKey BALANCE = TextKey.of("jsc.lightkeep.column.balance", "BALANCE");
    public static final TextKey STATUS = TextKey.of("jsc.lightkeep.column.status", "STATUS");
    public static final TextKey LAST_DUTY = TextKey.of("jsc.lightkeep.column.last_duty", "LAST DUTY");
    public static final TextKey UPTIME = TextKey.of("jsc.lightkeep.column.uptime", "UPTIME");
    public static final TextKey AMOUNT = TextKey.of("jsc.lightkeep.amount", "%s ETA");
    public static final TextKey PENDING = TextKey.of("jsc.lightkeep.status.pending", "pending");
    public static final TextKey ACTIVE = TextKey.of("jsc.lightkeep.status.active", "active");
    public static final TextKey EXITING = TextKey.of("jsc.lightkeep.status.exiting", "exiting");
    public static final TextKey EXITED = TextKey.of("jsc.lightkeep.status.exited", "exited");
    public static final TextKey SLASHED = TextKey.of("jsc.lightkeep.status.slashed", "slashed");
    public static final TextKey WITHDRAWN = TextKey.of("jsc.lightkeep.status.withdrawn", "withdrawn");
    public static final TextKey UNKNOWN = TextKey.of("jsc.lightkeep.status.unknown", "unknown key");
    public static final TextKey WRONG_KEY = TextKey.of("jsc.lightkeep.status.wrong_key", "wrong key");
    public static final TextKey ATTESTED = TextKey.of("jsc.lightkeep.duty.attested", "attested  slot %s");
    public static final TextKey IN_QUEUE = TextKey.of("jsc.lightkeep.duty.in_queue", "%s in the queue");
    public static final TextKey NOT_YET = TextKey.of("jsc.lightkeep.duty.not_yet", "not signed yet");
    public static final TextKey NONE = TextKey.of("jsc.lightkeep.duty.none", "-");
    public static final TextKey NEXT_PROPOSAL = TextKey.of("jsc.lightkeep.next_proposal",
            "next proposal for %s: slot %s of epoch %s (in %s min)");
    public static final TextKey NO_PROPOSAL = TextKey.of("jsc.lightkeep.no_proposal",
            "no proposal for %s within three epochs");
    public static final TextKey REWARDS = TextKey.of("jsc.lightkeep.rewards",
            "rewards last epoch  %s ETA   penalties  %s");
    public static final TextKey KEEP_ON = TextKey.of("jsc.lightkeep.keep_on",
            "Keep this server on: an epoch missed costs a little, two signers");
    public static final TextKey KEEP_ON_SLASHING = TextKey.of("jsc.lightkeep.keep_on_slashing",
            "for one key cost the stake (slashing).");
    public static final TextKey NOT_RUNNING = TextKey.of("jsc.lightkeep.not_running",
            "Lightkeep is not running: lightkeep validator start");
    public static final TextKey NO_KEYS = TextKey.of("jsc.lightkeep.no_keys",
            "No validator key files here: the Crypto Wallet writes one beside the wallet that staked 32 ETA.");
    public static final CountText STARTED = new CountText(TextKey.of("jsc.lightkeep.started.one",
            "Lightkeep signs in the background while this computer is on, for %s validator key."),
            TextKey.of("jsc.lightkeep.started.many",
                    "Lightkeep signs in the background while this computer is on, for %s validator keys."));
    public static final TextKey STOPPED = TextKey.of("jsc.lightkeep.stopped",
            "Lightkeep stopped: its validators miss their epochs until it runs again.");
    public static final TextKey PRE_MERGE = TextKey.of("jsc.lightkeep.pre_merge",
            "Ethera is still mined: validators earn every epoch, and make its blocks from the Merge at block %s.");

    private LightkeepTexts() {
    }
}
