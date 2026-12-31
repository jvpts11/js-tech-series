/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.teracoin.MiningPool;
import dev.jstech.computers.teracoin.PoolDesk;
import dev.jstech.computers.teracoin.StakingPool;
import dev.jstech.computers.teracoin.TeracoinHashrate;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;

/**
 * miningpool and stakingpool: a pool kept from its own server's prompt, for a server with no desktop to open the Mining
 * Panel or the Staking Panel on (computers/docs/design/teracoin.md). Each says how the pool stands and changes its
 * name, its fee and where the fee goes, and a Mining Pool who may mine for it.
 */
final class PoolCommands {

    private PoolCommands() {
    }

    static List<ICliCommand> all() {
        return List.of(new Mining(), new Staking());
    }

    /* A fee typed as a percentage, with or without its sign, in thousandths; -1 for what is none. */
    private static int permille(final String typed) {
        try {
            final double percent = Double.parseDouble(typed.replace("%", "").replace(',', '.').trim());
            return percent < 0.0 || percent > 100.0 ? -1 : (int) Math.round(percent * 10.0);
        } catch (final NumberFormatException notANumber) {
            return -1;
        }
    }

    private static String percent(final int permille) {
        return String.format(Locale.ROOT, "%.1f%%", permille / 10.0);
    }

    /** What both commands say. */
    @TextHolder
    static final class Texts {

        static final TextKey NOT_HERE = TextKey.of("jsc.cli.pool.not_here", "%s: this server runs no such pool");
        static final TextKey BAD_FEE = TextKey.of("jsc.cli.pool.bad_fee",
                "%s: '%s' is no fee: give a percentage, from 0 to 100");
        static final TextKey FEE_SET = TextKey.of("jsc.cli.pool.fee_set", "The fee is %s now.");
        static final TextKey NAMED = TextKey.of("jsc.cli.pool.named", "The pool is called %s now.");
        static final TextKey FEE_GOES = TextKey.of("jsc.cli.pool.fee_goes", "The fee goes to %s now.");
        static final TextKey NO_FEE_ADDRESS = TextKey.of("jsc.cli.pool.no_fee_address",
                "The fee goes nowhere, so none is taken.");
        static final TextKey BAD_ADDRESS = TextKey.of("jsc.cli.pool.bad_address", "%s: '%s' is no address");
        static final TextKey POOL = TextKey.of("jsc.cli.pool.row.pool", "Pool");
        static final TextKey SERVER = TextKey.of("jsc.cli.pool.row.server", "Server");
        static final TextKey FEE = TextKey.of("jsc.cli.pool.row.fee", "Fee");
        static final TextKey FEE_TO = TextKey.of("jsc.cli.pool.row.fee_to", "Fee paid to");
        static final TextKey NOBODY = TextKey.of("jsc.cli.pool.row.nobody", "nobody");

        private Texts() {
        }
    }

    /** miningpool: the Mining Pool of this server. */
    @TextHolder
    static final class Mining implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.pool.mining.summary",
                "the Mining Pool this server runs");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.pool.mining.about", "Alone, it says how the pool"
                + " stands: its hashrate, its miners, its blocks and who asks to join. With a word after it, it"
                + " changes the pool, as the Mining Panel does on a server with a desktop.");
        private static final TextKey HASHRATE = TextKey.of("jsc.cli.pool.mining.hashrate", "Hashrate");
        private static final TextKey BLOCKS = TextKey.of("jsc.cli.pool.mining.blocks", "Blocks found");
        private static final TextKey TAKES = TextKey.of("jsc.cli.pool.mining.takes", "Takes");
        private static final TextKey TAKES_ANY = TextKey.of("jsc.cli.pool.mining.takes_any", "any miner");
        private static final TextKey TAKES_ACCEPTED = TextKey.of("jsc.cli.pool.mining.takes_accepted",
                "only the miners it accepted");
        private static final TextKey MINERS = TextKey.of("jsc.cli.pool.mining.miners", "Miners (%s)");
        private static final TextKey ASKING = TextKey.of("jsc.cli.pool.mining.asking", "Asking to join (%s)");
        private static final TextKey OPENED = TextKey.of("jsc.cli.pool.mining.opened", "The pool takes any miner now.");
        private static final TextKey CLOSED = TextKey.of("jsc.cli.pool.mining.closed",
                "The pool takes only the miners it accepts now.");
        private static final TextKey ACCEPTED = TextKey.of("jsc.cli.pool.mining.accepted",
                "%s mines for the pool now.");
        private static final TextKey REFUSED = TextKey.of("jsc.cli.pool.mining.refused", "%s was turned down.");
        private static final TextKey NOT_ASKING = TextKey.of("jsc.cli.pool.mining.not_asking",
                "%s: no miner called '%s' asks to join");

        @Override public CommandScope scope() {
            return CommandScope.everywhere().onHost(HostScope.SERVER).fromPackage("jsc:mining_pool");
        }

        @Override public String name() {
            return "miningpool";
        }

        @Override public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("[status | fee PERCENT | owner ADDRESS | name NAME | open | closed"
                    + " | accept MINER | refuse MINER]");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<String> seeAlso() {
            return List.of("miner", "stakingpool");
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[status | fee <percent> | owner <address> | name <name> | open | closed"
                    + " | accept <miner> | refuse <miner>]");
        }

        @Override public void run(final CliContext ctx) {
            final PoolDesk<MiningPool> desk = ctx.computer().miningPool();
            if (desk == null) {
                ctx.out().error(Texts.NOT_HERE.with(name()));
                return;
            }
            final MiningPool pool = desk.pool();
            final String given = ctx.argCount() > 1 ? String.join(" ", ctx.args().subList(1, ctx.argCount())) : "";
            switch (ctx.arg(0).toLowerCase(Locale.ROOT)) {
                case "", "status" -> status(ctx, desk);
                case "fee" -> {
                    final int fee = permille(given);
                    if (fee < 0) {
                        ctx.out().error(Texts.BAD_FEE.with(name(), given));
                        return;
                    }
                    pool.setFee(fee);
                    changed(ctx, desk, Texts.FEE_SET.with(percent(pool.feePermille())));
                }
                case "owner" -> {
                    if (!given.isEmpty() && !desk.pays().test(given)) {
                        ctx.out().error(Texts.BAD_ADDRESS.with(name(), given));
                        return;
                    }
                    pool.setOwner(given);
                    changed(ctx, desk, pool.owner().isEmpty() ? Texts.NO_FEE_ADDRESS.text()
                            : Texts.FEE_GOES.with(pool.owner()));
                }
                case "name" -> {
                    pool.rename(given);
                    changed(ctx, desk, Texts.NAMED.with(pool.name().isEmpty() ? desk.server() : pool.name()));
                }
                case "open", "closed" -> {
                    pool.setAcceptedOnly(ctx.arg(0).equalsIgnoreCase("closed"));
                    changed(ctx, desk, pool.acceptedOnly() ? CLOSED.text() : OPENED.text());
                }
                case "accept", "refuse" -> decide(ctx, desk, given, ctx.arg(0).equalsIgnoreCase("accept"));
                default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
        }

        private void decide(final CliContext ctx, final PoolDesk<MiningPool> desk, final String asked,
                            final boolean take) {
            for (final MiningPool.Request request : desk.pool().requests()) {
                if (request.name().equalsIgnoreCase(asked)) {
                    if (take) {
                        desk.pool().accept(request.machine());
                    } else {
                        desk.pool().refuse(request.machine());
                    }
                    changed(ctx, desk, (take ? ACCEPTED : REFUSED).with(request.name()));
                    return;
                }
            }
            ctx.out().error(NOT_ASKING.with(name(), asked));
        }

        private static void status(final CliContext ctx, final PoolDesk<MiningPool> desk) {
            final MiningPool pool = desk.pool();
            ctx.out().row(Texts.POOL.text(), Text.literal(pool.name().isEmpty() ? desk.server() : pool.name()));
            ctx.out().row(Texts.SERVER.text(), Text.literal(desk.server()));
            ctx.out().row(HASHRATE.text(), Text.literal(TeracoinHashrate.format(pool.hashrate(desk.now()))));
            ctx.out().row(BLOCKS.text(), Text.literal(String.valueOf(pool.foundCount())));
            ctx.out().row(Texts.FEE.text(), Text.literal(percent(pool.feePermille())));
            ctx.out().row(Texts.FEE_TO.text(), pool.owner().isEmpty() ? Texts.NOBODY.text()
                    : Text.literal(pool.owner()));
            ctx.out().row(TAKES.text(), pool.acceptedOnly() ? TAKES_ACCEPTED.text() : TAKES_ANY.text());
            final List<MiningPool.Member> members = pool.members(desk.now());
            ctx.out().blank();
            ctx.out().line(MINERS.with(members.size()));
            final CliTable mining = CliTable.of(false, false, true);
            members.forEach(one -> mining.row("  " + one.name(), one.kind(), TeracoinHashrate.format(one.hashrate())));
            mining.lines(ctx.out().width()).forEach(ctx.out()::line);
            if (!pool.requests().isEmpty()) {
                ctx.out().blank();
                ctx.out().line(ASKING.with(pool.requests().size()));
                final CliTable asking = CliTable.of(false, false, true);
                pool.requests().forEach(one -> asking.row("  " + one.name(), one.kind(),
                        TeracoinHashrate.format(one.hashrate())));
                asking.lines(ctx.out().width()).forEach(ctx.out()::line);
            }
        }

        private static void changed(final CliContext ctx, final PoolDesk<MiningPool> desk, final Text said) {
            desk.changed().run();
            ctx.out().ok(said);
        }
    }

    /** stakingpool: the Staking Pool of this server. */
    @TextHolder
    static final class Staking implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.pool.staking.summary",
                "the Staking Pool this server runs");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.pool.staking.about", "Alone, it says how the pool"
                + " stands: what is staked in it, its stakers and its validators. With a word after it, it changes the"
                + " pool, as the Staking Panel does on a server with a desktop.");
        private static final TextKey STAKED = TextKey.of("jsc.cli.pool.staking.staked", "Staked");
        private static final TextKey WAITING = TextKey.of("jsc.cli.pool.staking.waiting", "Waiting for a validator");
        private static final TextKey VALIDATORS = TextKey.of("jsc.cli.pool.staking.validators", "Validators");
        private static final TextKey STAKERS = TextKey.of("jsc.cli.pool.staking.stakers", "Stakers");
        private static final TextKey ETA = TextKey.of("jsc.cli.pool.staking.eta", "%s ETA");

        @Override public CommandScope scope() {
            return CommandScope.everywhere().onHost(HostScope.SERVER).fromPackage("jsc:staking_pool");
        }

        @Override public String name() {
            return "stakingpool";
        }

        @Override public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("[status | fee PERCENT | owner ADDRESS | name NAME]");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<String> seeAlso() {
            return List.of("lightkeep", "miningpool");
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[status | fee <percent> | owner <address> | name <name>]");
        }

        @Override public void run(final CliContext ctx) {
            final PoolDesk<StakingPool> desk = ctx.computer().stakingPool();
            if (desk == null) {
                ctx.out().error(Texts.NOT_HERE.with(name()));
                return;
            }
            final StakingPool pool = desk.pool();
            final String given = ctx.argCount() > 1 ? String.join(" ", ctx.args().subList(1, ctx.argCount())) : "";
            switch (ctx.arg(0).toLowerCase(Locale.ROOT)) {
                case "", "status" -> status(ctx, desk);
                case "fee" -> {
                    final int fee = permille(given);
                    if (fee < 0) {
                        ctx.out().error(Texts.BAD_FEE.with(name(), given));
                        return;
                    }
                    pool.setFee(fee);
                    changed(ctx, desk, Texts.FEE_SET.with(percent(pool.feePermille())));
                }
                case "owner" -> {
                    if (!given.isEmpty() && !desk.pays().test(given)) {
                        ctx.out().error(Texts.BAD_ADDRESS.with(name(), given));
                        return;
                    }
                    pool.setFeeAddress(given);
                    changed(ctx, desk, pool.feeAddress().isEmpty() ? Texts.NO_FEE_ADDRESS.text()
                            : Texts.FEE_GOES.with(pool.feeAddress()));
                }
                case "name" -> {
                    pool.rename(given);
                    changed(ctx, desk, Texts.NAMED.with(pool.shownName()));
                }
                default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
        }

        private static void status(final CliContext ctx, final PoolDesk<StakingPool> desk) {
            final StakingPool pool = desk.pool();
            ctx.out().row(Texts.POOL.text(), Text.literal(pool.shownName()));
            ctx.out().row(Texts.SERVER.text(), Text.literal(desk.server()));
            ctx.out().row(STAKED.text(), ETA.with(Trc.format(pool.staked(), 2)));
            ctx.out().row(WAITING.text(), ETA.with(Trc.format(pool.pooled(), 2)));
            ctx.out().row(VALIDATORS.text(), Text.literal(String.valueOf(pool.validators().size())));
            ctx.out().row(STAKERS.text(), Text.literal(String.valueOf(pool.stakes().size())));
            ctx.out().row(Texts.FEE.text(), Text.literal(percent(pool.feePermille())));
            ctx.out().row(Texts.FEE_TO.text(), pool.feeAddress().isEmpty() ? Texts.NOBODY.text()
                    : Text.literal(pool.feeAddress()));
        }

        private static void changed(final CliContext ctx, final PoolDesk<StakingPool> desk, final Text said) {
            desk.changed().run();
            ctx.out().ok(said);
        }
    }
}
