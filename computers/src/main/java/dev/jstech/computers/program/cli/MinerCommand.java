/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.MinerConsole;
import dev.jstech.computers.teracoin.MinerSettings;
import dev.jstech.computers.teracoin.MinerTexts;
import dev.jstech.computers.teracoin.MinerTool;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;

/**
 * {@code miner}: Blockwright's miner at the prompt (computers/docs/design/teracoin.md, "Mining"). Alone it mines in
 * front of the terminal until Q; {@code start} keeps it mining in the background, {@code status} says how it does,
 * {@code stop} stops it; {@code --address}, {@code --pool} and {@code --alone} set whom it pays and mines for, and
 * {@code --coin} the coin it mines: Teracoin, or Ethera on its graphics cards until Ethera's Merge.
 */
public final class MinerCommand implements ICliCommand {

    /* The miner's package, by its id as text: a command's scope is read where no game is loaded. */
    private static final String PACKAGE = "jsc:miner";

    @Override
    public String name() {
        return "miner";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.NETWORK;
    }

    @Override
    public Text summary() {
        return MinerTexts.SUMMARY.text();
    }

    @Override
    public Text usage() {
        return MinerTexts.USAGE.text();
    }

    @Override
    public Offered next(final WordAt at) {
        return at.following("[--coin trc|eta] [--address <address>] [--pool <pool>] [--alone] [status|start|stop]");
    }

    @Override
    public List<Text> description() {
        return List.of(MinerTexts.DESCRIPTION.text(), MinerTexts.DESCRIPTION_BACKGROUND.text());
    }

    @Override
    public List<Option> options() {
        return List.of(new Option("--coin trc|eta", MinerTexts.OPTION_COIN),
                new Option("--address ADDRESS", MinerTexts.OPTION_ADDRESS),
                new Option("--pool NAME", MinerTexts.OPTION_POOL), new Option("--alone", MinerTexts.OPTION_ALONE));
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("miner start", MinerTexts.EXAMPLE_FIRST),
                new Example("miner status", MinerTexts.EXAMPLE_STATUS),
                new Example("miner --coin eta", MinerTexts.EXAMPLE_ETHERA));
    }

    @Override
    public CommandScope scope() {
        return CommandScope.everywhere().fromPackage(PACKAGE);
    }

    @Override
    public void run(final CliContext ctx) {
        final MinerConsole console = ctx.computer().miner();
        if (console == null) {
            ctx.out().error(CliTexts.SAID_BY.with(name(), MinerTexts.CANNOT.text()));
            return;
        }
        final MinerSettings miner = console.settings();
        String verb = "";
        boolean changed = false;
        boolean addressGiven = false;
        boolean mergedAsked = false;
        Text told = Text.EMPTY;
        for (int i = 0; i < ctx.argCount(); i++) {
            final String arg = ctx.arg(i);
            switch (arg.toLowerCase(Locale.ROOT)) {
                case "--coin" -> {
                    final Coin coin = Coin.named(ctx.arg(++i));
                    if (coin == null) {
                        ctx.out().error(CliTexts.SAID_BY.with(name(), MinerTexts.BAD_COIN.with(ctx.arg(i))));
                        if (changed) {
                            console.changed();
                        }
                        return;
                    }
                    if (coin == Coin.ETA && console.etheraMerged()) {
                        // Ethera has nothing left to mine: the miner keeps mining what it mined, and says so.
                        mergedAsked = true;
                        continue;
                    }
                    miner.setCoin(coin);
                    changed = true;
                    told = MinerTexts.COIN_SET.with(coin == Coin.ETA ? "Ethera" : "Teracoin");
                }
                case "--address" -> {
                    final String address = ctx.arg(++i).toLowerCase(Locale.ROOT);
                    final Coin paid = Coin.of(address);
                    if (paid == null || !console.pays(paid, address)) {
                        ctx.out().error(CliTexts.SAID_BY.with(name(), (paid == null ? MinerTexts.BAD_ANY_ADDRESS
                                : MinerTexts.MISTYPED_ADDRESS).with(address)));
                        // What was set before the wrong word stays set, and is kept so.
                        if (changed) {
                            console.changed();
                        }
                        return;
                    }
                    miner.setPaying(address);
                    changed = true;
                    addressGiven = true;
                    told = MinerTexts.ADDRESS_SET.text();
                }
                case "--pool" -> {
                    final String pool = ctx.arg(++i);
                    miner.setPool(pool);
                    changed = true;
                    told = pool.isEmpty() ? MinerTexts.FIRST_POOL_SET.text() : MinerTexts.POOL_SET.with(pool);
                }
                case "--alone" -> {
                    miner.setAlone();
                    changed = true;
                    told = MinerTexts.ALONE_SET.text();
                }
                case "status", "start", "stop" -> verb = arg.toLowerCase(Locale.ROOT);
                default -> {
                    ctx.out().error(CliTexts.usageOf(name(), usage()));
                    if (changed) {
                        console.changed();
                    }
                    return;
                }
            }
        }
        if (changed) {
            console.changed();
        }
        if (mergedAsked && verb.isEmpty()) {
            for (final CliLine line : console.mergedLines()) {
                ctx.out().line(line);
            }
            return;
        }
        switch (verb) {
            case "status" -> status(ctx, console);
            case "start" -> {
                if (!miner.coin().valid(miner.paying())) {
                    ctx.out().line(console.stall(MinerSettings.Status.NO_ADDRESS, ""));
                    return;
                }
                miner.setBackground(true);
                console.changed();
                ctx.out().ok(MinerTexts.STARTED);
                keptAddress(ctx, miner, addressGiven);
            }
            case "stop" -> {
                miner.setBackground(false);
                miner.toolStopped();
                console.changed();
                ctx.out().ok(MinerTexts.BACKGROUND_STOPPED);
            }
            default -> {
                if (miner.background()) {
                    if (changed) {
                        ctx.out().ok(told);
                    } else {
                        status(ctx, console);
                    }
                    return;
                }
                foreground(ctx, console, addressGiven);
            }
        }
    }

    /*
     * A miner run with no address pays the one given before, kept with the machine as a real miner's settings are; it
     * says so in full, since a run that named none read as one mining for no address at all.
     */
    private static void keptAddress(final CliContext ctx, final MinerSettings miner, final boolean addressGiven) {
        if (!addressGiven && miner.coin().valid(miner.paying())) {
            ctx.out().dim(MinerTexts.ADDRESS_KEPT.with(miner.paying()));
        }
    }

    private static void status(final CliContext ctx, final MinerConsole console) {
        if (!console.settings().background() && console.settings().status() == MinerSettings.Status.OFF) {
            ctx.out().dim(MinerTexts.NOT_RUNNING);
            return;
        }
        for (final CliLine line : console.status()) {
            ctx.out().line(line);
        }
    }

    private static void foreground(final CliContext ctx, final MinerConsole console, final boolean addressGiven) {
        final MinerSettings miner = console.settings();
        if (miner.coin() == Coin.ETA && console.etheraMerged()) {
            for (final CliLine line : console.mergedLines()) {
                ctx.out().line(line);
            }
            return;
        }
        if (!miner.coin().valid(miner.paying())) {
            ctx.out().line(console.stall(MinerSettings.Status.NO_ADDRESS, ""));
            return;
        }
        if (miner.coin() == Coin.ETA) {
            final List<CliLine> opening = console.etheraOpening();
            ctx.out().line(opening.get(0));
            ctx.out().line(console.whom());
            keptAddress(ctx, miner, addressGiven);
            for (final CliLine line : opening.subList(1, opening.size())) {
                ctx.out().line(line);
            }
            ctx.out().start(new MinerTool(console));
            return;
        }
        // Blockwright's gold, which on a terminal is its amber; the extended orange reads as a red there.
        ctx.out().line(new CliLine(MinerTexts.BANNER.with(ProgramVersions.of(Programs.MINER)), CliStyle.WARN));
        ctx.out().line(console.whom());
        keptAddress(ctx, miner, addressGiven);
        for (final CliLine line : console.devices()) {
            ctx.out().line(line);
        }
        ctx.out().start(new MinerTool(console));
    }
}
