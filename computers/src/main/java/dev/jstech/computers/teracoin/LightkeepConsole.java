/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliSpan;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;

/**
 * A computer's Lightkeep as its prompt reaches it (computers/docs/design/teracoin.md, "Ethera"): starting and
 * stopping it, and its status: the chain's epoch and slot, each validator key it holds with its balance, how it
 * stands, its last duty and its uptime, the next proposal, the last epoch's rewards, and the warning every real
 * validator client gives about slashing.
 */
public final class LightkeepConsole {

    private final IOsHost host;
    private final ServerLevel level;

    /* The columns of a validator's line, as the status prints them: key, balance, status, last duty, uptime. */
    private static final int[] COLUMNS = {0, 20, 35, 47, 68};
    /* The epochs before the head that are finalised, as the real beacon chain finalises them. */
    private static final int FINALITY = 2;

    public LightkeepConsole(final IOsHost host, final ServerLevel level) {
        this.host = host;
        this.level = level;
    }

    /** The machine's client. */
    public LightkeepClient client() {
        return host.console().lightkeep();
    }

    /** Whether the machine has Lightkeep installed. */
    public boolean installed() {
        return host.console() != null && host.console().isInstalled(Programs.LIGHTKEEP.toString());
    }

    /** The client's settings changed: the machine is saved with them. */
    public void changed() {
        host.markChanged();
    }

    /** The validator key files the machine holds now, looked for at once. */
    public List<ValidatorKeys.KeyFile> keys() {
        final FileService files = host.services() == null ? null : host.services().files();
        if (files == null) {
            return List.of();
        }
        final List<ValidatorKeys.KeyFile> found = ValidatorKeys.all(files, host);
        client().found(found, level.getGameTime());
        return found;
    }

    /** The status, as {@code lightkeep validator status} prints it. */
    public List<CliLine> status() {
        final TeracoinState state = TeracoinState.of(level.getServer());
        final Staking staking = state.staking();
        final long now = level.getGameTime();
        final long epoch = Staking.epochOf(now);
        final List<CliLine> out = new ArrayList<>();
        out.add(new CliLine(LightkeepTexts.BANNER.with(ProgramVersions.of(Programs.LIGHTKEEP)), CliStyle.CYAN));
        out.add(CliLine.plain(LightkeepTexts.CHAIN.with(grouped(epoch), Staking.slotOf(now),
                grouped(Math.max(0L, epoch - FINALITY)), peers(staking, now))));
        out.add(CliLine.plain(""));
        out.add(cells(CliStyle.WARN, LightkeepTexts.KEY.text(), LightkeepTexts.BALANCE.text(),
                LightkeepTexts.STATUS.text(), LightkeepTexts.LAST_DUTY.text(), LightkeepTexts.UPTIME.text()));
        final List<ValidatorKeys.KeyFile> keys = keys();
        Validator firstActive = null;
        for (final ValidatorKeys.KeyFile key : keys) {
            final Validator one = staking.validator(key.index());
            final Staking.SignResult result = client().result(key.index());
            out.add(row(key, one, result, staking, now));
            if (firstActive == null && one != null && one.status() == Validator.Status.ACTIVE) {
                firstActive = one;
            }
        }
        out.add(CliLine.plain(""));
        if (firstActive != null) {
            final String name = keyName(keys, firstActive.index());
            final long slot = staking.nextProposal(firstActive.index(), now);
            if (slot < 0L) {
                out.add(CliLine.plain(LightkeepTexts.NO_PROPOSAL.with(name)));
            } else {
                final long minutes = Math.max(1L, (slot * Staking.SLOT_TICKS - now) / 1_200L);
                out.add(CliLine.plain(LightkeepTexts.NEXT_PROPOSAL.with(name, slot % Staking.SLOTS,
                        grouped(slot / Staking.SLOTS), minutes)));
            }
            final long last = firstActive.lastReward();
            out.add(CliLine.plain(LightkeepTexts.REWARDS.with(last >= 0L ? "+" + Trc.format(Math.max(0L, last), 6)
                    : "0", last < 0L ? Trc.format(-last, 6) : "0")));
            out.add(CliLine.plain(""));
        }
        if (!staking.merged()) {
            out.add(new CliLine(LightkeepTexts.PRE_MERGE.with(grouped(EtheraSettings.mergeHeight())), CliStyle.DIM));
        }
        out.add(CliLine.plain(LightkeepTexts.KEEP_ON.text()));
        out.add(new CliLine(LightkeepTexts.KEEP_ON_SLASHING.text(), CliStyle.ERROR));
        return out;
    }

    private CliLine row(final ValidatorKeys.KeyFile key, final Validator one, final Staking.SignResult result,
                        final Staking staking, final long now) {
        if (one == null || result == Staking.SignResult.WRONG_KEY) {
            final TextKey why = one == null ? LightkeepTexts.UNKNOWN : LightkeepTexts.WRONG_KEY;
            return cells(CliStyle.ERROR, Text.literal(key.file()), Text.EMPTY, why.text());
        }
        final CliStyle style = switch (one.status()) {
            case ACTIVE -> CliStyle.OK;
            case SLASHED -> CliStyle.ERROR;
            case PENDING, EXITING, EXITED -> CliStyle.PLAIN;
            case WITHDRAWN -> CliStyle.DIM;
        };
        final TextKey status = switch (one.status()) {
            case PENDING -> LightkeepTexts.PENDING;
            case ACTIVE -> LightkeepTexts.ACTIVE;
            case EXITING -> LightkeepTexts.EXITING;
            case EXITED -> LightkeepTexts.EXITED;
            case SLASHED -> LightkeepTexts.SLASHED;
            case WITHDRAWN -> LightkeepTexts.WITHDRAWN;
        };
        final Text duty;
        if (one.status() == Validator.Status.PENDING) {
            duty = LightkeepTexts.IN_QUEUE.with(staking.queueAhead(one.index()));
        } else if (one.status() == Validator.Status.ACTIVE || one.status() == Validator.Status.EXITING) {
            duty = result == Staking.SignResult.SIGNED && one.seen() >= 0L
                    ? LightkeepTexts.ATTESTED.with(Staking.slotOf(one.seen())) : LightkeepTexts.NOT_YET.text();
        } else {
            duty = LightkeepTexts.NONE.text();
        }
        final String uptime = one.status() == Validator.Status.PENDING ? "-"
                : String.format(Locale.ROOT, "%.1f%%", one.uptimePermille() / 10.0);
        return cells(style, Text.literal(key.file()), LightkeepTexts.AMOUNT.with(Trc.format(one.balance(), 4)),
                status.text(), duty, Text.literal(uptime));
    }

    /* The machines that signed for a validator in the last two epochs, as the peers its client sees. */
    private static int peers(final Staking staking, final long now) {
        final Set<String> machines = new HashSet<>();
        for (final Validator one : staking.validators()) {
            if (one.seen() >= now - 2L * Staking.EPOCH_TICKS && !one.signer().isEmpty()) {
                machines.add(one.signer());
            }
        }
        return machines.size();
    }

    private static String keyName(final List<ValidatorKeys.KeyFile> keys, final int index) {
        for (final ValidatorKeys.KeyFile key : keys) {
            if (key.index() == index) {
                return key.file().endsWith(ValidatorKeys.EXTENSION)
                        ? key.file().substring(0, key.file().length() - ValidatorKeys.EXTENSION.length()) : key.file();
            }
        }
        return "";
    }

    /* A line of the validators' table: each text at its column, all in {@code style}. */
    private static CliLine cells(final CliStyle style, final Text... texts) {
        final List<CliSpan> spans = new ArrayList<>();
        for (int i = 0; i < texts.length && i < COLUMNS.length; i++) {
            if (COLUMNS[i] > 0) {
                spans.add(CliSpan.pad(COLUMNS[i]));
            }
            spans.add(new CliSpan(texts[i], style));
        }
        return CliLine.of(spans.toArray(new CliSpan[0]));
    }

    private static String grouped(final long number) {
        return String.format(Locale.ROOT, "%,d", number);
    }
}
