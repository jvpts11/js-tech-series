/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliSpan;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A computer's miner as its prompt reaches it (computers/docs/design/teracoin.md, "Mining"): its settings, the
 * processors and cards it hashes with, the chain's line, and how it is doing, alone or for its pool. A miner without
 * a pool shows its own figures, like a real miner's console.
 */
public final class MinerConsole {

    private final IOsHost host;
    private final ServerLevel level;
    /** Where the machine stands, which is what tells two machines off any network apart. */
    private final BlockPos at;

    /* The column a status line's value starts at, and a device line's hashrate. */
    private static final int LABEL = 9;
    private static final int ROW_VALUE = 38;
    private static final long SECONDS_PER_HOUR = 3_600L;
    /* An Ethera card's line is longer, its name and memory before its hashrate. */
    private static final int ETA_ROW_VALUE = 56;
    /* A card the DAG outgrows within this many epochs is warned of. */
    private static final int OUTGROWS_WARNED = 100;
    private static final String OUTGROWS_INDENT = "        ";

    public MinerConsole(final IOsHost host, final ServerLevel level, final BlockPos at) {
        this.host = host;
        this.level = level;
        this.at = at;
    }

    /** The miner's settings, kept with the machine. */
    public MinerSettings settings() {
        return host.console().miner();
    }

    /** The settings changed: the machine is saved with them. */
    public void changed() {
        host.markChanged();
    }

    /** Whether the machine has the miner installed. */
    public boolean installed() {
        return host.console() != null && host.console().isInstalled(Programs.MINER.toString());
    }

    /** Whether the chain of {@code chosen} pays to {@code address}: false with a letter of it mistyped. */
    public boolean pays(final Coin chosen, final String address) {
        return TeracoinState.of(level.getServer()).chain(chosen).pays(address);
    }

    /** The machine, as the miners tell each other apart. */
    public String machine() {
        return MinerRunner.machineKey(host, level, at);
    }

    /** How the miner and the chain it mines stand now. */
    public Snapshot snapshot() {
        final MinerSettings miner = settings();
        final TeracoinChain chain = TeracoinState.of(level.getServer()).chain(miner.coin());
        final ComputerBuild build = host.currentBuild();
        long hashes = 0L;
        if (build != null) {
            hashes = miner.coin() == Coin.ETA ? EtheraHashrate.of(build, onRisers(), chain.height())
                    : TeracoinHashrate.of(build, onRisers());
        }
        return new Snapshot(miner.status(), hashes, build == null ? 0 : build.powerDraw(), chain.height(),
                chain.difficulty(worldDays()), chain.nextReward(), miner.poolShown(), miner.poolHost(),
                miner.feePermille(), miner.paying(), chain.latestBlocks(1));
    }

    /** Whether Ethera has merged to proof of stake, leaving nothing to mine on it. */
    public boolean etheraMerged() {
        return EtheraMining.merged(level.getServer());
    }

    /** The lines a miner asked for Ethera after its Merge writes, and nothing more. */
    public List<CliLine> mergedLines() {
        final Staking staking = TeracoinState.of(level.getServer()).staking();
        final List<CliLine> out = new ArrayList<>();
        out.add(new CliLine(MinerTexts.ETA_BANNER_MERGED.with(ProgramVersions.of(Programs.MINER)), CliStyle.WARN));
        out.add(new CliLine(MinerTexts.MERGED_AT.with(grouped(staking.mergedHeight()),
                GameCalendar.day(staking.mergedDayTime())), CliStyle.OK));
        out.add(new CliLine(MinerTexts.MERGED_NOTHING.text(), CliStyle.OK));
        out.add(new CliLine(MinerTexts.MERGED_STAKE.text(), CliStyle.PLAIN));
        out.add(new CliLine(Text.EMPTY, CliStyle.PLAIN));
        out.add(new CliLine(MinerTexts.MERGED_TRC.text(), CliStyle.PLAIN));
        return out;
    }

    /**
     * The lines a miner set to Ethera opens with: its banner and the DAG of the epoch the next block is in, then each
     * card, whether its memory holds the DAG and what it hashes, the card the DAG soon outgrows, and its processors,
     * which Ethera has no use for.
     */
    public List<CliLine> etheraOpening() {
        final List<CliLine> out = new ArrayList<>();
        final int height = TeracoinState.of(level.getServer()).ethera().height();
        final int epoch = EtheraDag.epochOf(height);
        out.add(new CliLine(MinerTexts.ETA_BANNER.with(ProgramVersions.of(Programs.MINER),
                grouped(EtheraSettings.mergeHeight())), CliStyle.WARN));
        out.add(new CliLine(MinerTexts.DAG_LINE.with(epoch, gigabytes(EtheraDag.sizeMb(epoch))), CliStyle.WARN));
        final ComputerBuild build = host.currentBuild();
        if (build == null) {
            return out;
        }
        final List<EtheraHashrate.Card> cards = EtheraHashrate.cards(build, onRisers(), height);
        final List<String> names = cardNames();
        for (int i = 0; i < cards.size(); i++) {
            final EtheraHashrate.Card card = cards.get(i);
            final String name = i < names.size() ? names.get(i) : "";
            final Text where = (onRisers() ? MinerTexts.GPU_RISER_ROW : MinerTexts.GPU_ROW).with(i, i + 1);
            out.add(CliLine.of(CliSpan.plain("  "), CliSpan.plain(where), CliSpan.plain("  "),
                    CliSpan.plain(MinerTexts.CARD.with(name, card.vramMb() / 1024)), CliSpan.plain("  "),
                    CliSpan.plain(card.fits() ? MinerTexts.DAG_FITS.text() : MinerTexts.DAG_TOO_BIG.text()),
                    CliSpan.pad(ETA_ROW_VALUE), CliSpan.plain(EtheraHashrate.format(card.hashes()))));
        }
        for (int i = 0; i < cards.size(); i++) {
            final EtheraHashrate.Card card = cards.get(i);
            if (card.fits() && card.outgrowsAt() - epoch <= OUTGROWS_WARNED) {
                out.add(CliLine.of(CliSpan.plain(OUTGROWS_INDENT), new CliSpan(MinerTexts.DAG_OUTGROWS.with(
                        card.vramMb() / 1024, card.outgrowsAt(), i), CliStyle.ERROR)));
            }
        }
        final List<String> processors = processorNames();
        for (int i = 0; i < build.cpus().size(); i++) {
            out.add(CliLine.of(CliSpan.plain("  "), CliSpan.plain(MinerTexts.ETA_CPU.with(
                    i < processors.size() ? processors.get(i) : ""))));
        }
        return out;
    }

    /** The pool the miner would mine for now, or null for one mining alone. */
    @Nullable
    public ServerServices.Host pool() {
        final MinerSettings miner = settings();
        return miner.alone() ? null : MiningPools.chosen(level, host.networkUuid(), miner.pool());
    }

    /** The line that says whom it mines for and whom it pays. */
    public CliLine whom() {
        final MinerSettings miner = settings();
        if (miner.coin() == Coin.ETA) {
            return new CliLine(MinerTexts.ETA_ALONE.with(TeracoinAddress.shortForm(miner.etaAddress())),
                    CliStyle.PLAIN);
        }
        final String pays = TeracoinAddress.shortForm(miner.address());
        if (miner.alone()) {
            return new CliLine(MinerTexts.ALONE_CHOSEN.with(pays), CliStyle.PLAIN);
        }
        final ServerServices.Host pool = pool();
        if (pool == null && miner.pool().isEmpty()) {
            /*
             * On no network at all it says so, and warns: a machine cut off by a cable run too long said there was no
             * pool on its network and mined alone, and nothing told its player it had left the network.
             */
            return host.networkUuid() == null ? new CliLine(MinerTexts.ALONE_NO_NETWORK.with(pays), CliStyle.WARN)
                    : new CliLine(MinerTexts.ALONE_NO_POOL.with(pays), CliStyle.PLAIN);
        }
        if (pool == null) {
            return new CliLine(MinerTexts.NO_POOL.with(miner.pool()), CliStyle.ERROR);
        }
        return new CliLine(MinerTexts.FOR_POOL.with(MiningPools.name(pool), MiningPools.server(pool),
                percent(MiningPools.state(pool).feeTaken()), pays), CliStyle.PLAIN);
    }

    /** One line for each processor and card it hashes with, and its hashrate. */
    public List<CliLine> devices() {
        final List<CliLine> out = new ArrayList<>();
        final ComputerBuild build = host.currentBuild();
        if (build == null) {
            return out;
        }
        final List<String> names = processorNames();
        for (int i = 0; i < build.cpus().size(); i++) {
            final CpuSpec cpu = build.cpus().get(i);
            final String name = i < names.size() ? names.get(i) : "";
            out.add(row(MinerTexts.CPU_ROW.with(MinerTexts.CORES.with(name, cpu.cores())),
                    TeracoinHashrate.format(cpu.orchestrationCapacity())));
        }
        final List<Long> cards = TeracoinHashrate.cards(build, onRisers());
        final List<String> cardNames = cardNames();
        for (int i = 0; i < cards.size(); i++) {
            final TextKey row = onRisers() ? MinerTexts.GPU_RISER_ROW : MinerTexts.GPU_ROW;
            final ComputerBuild.Graphics unit = build.graphics().get(i);
            out.add(CliLine.of(CliSpan.plain("  "), CliSpan.plain(row.with(i, i + 1)), CliSpan.plain("  "),
                    CliSpan.plain(MinerTexts.CARD.with(i < cardNames.size() ? cardNames.get(i) : "",
                            unit.card().vramMb() / 1024)), CliSpan.pad(ETA_ROW_VALUE),
                    CliSpan.plain(TeracoinHashrate.format(cards.get(i)))));
        }
        return out;
    }

    /** The miner's status, as {@code miner status} prints it. */
    public List<CliLine> status() {
        final List<CliLine> out = new ArrayList<>();
        final MinerSettings miner = settings();
        final Snapshot now = snapshot();
        final ComputerBuild build = host.currentBuild();
        switch (miner.status()) {
            case POOL -> out.add(labelled(MinerTexts.LABEL_POOL, MinerTexts.STATUS_POOL.with(now.pool(),
                    now.poolHost(), percent(now.feePermille())), CliStyle.INFO));
            case ALONE -> out.add(host.networkUuid() == null && !miner.alone()
                    ? labelled(MinerTexts.LABEL_POOL, MinerTexts.STATUS_NO_NETWORK.text(), CliStyle.WARN)
                    : labelled(MinerTexts.LABEL_POOL, MinerTexts.STATUS_ALONE.text(), CliStyle.INFO));
            default -> out.add(stall(miner.status(), now.pool()));
        }
        out.add(labelled(MinerTexts.LABEL_PAYS, Text.literal(TeracoinAddress.shortForm(miner.paying())),
                CliStyle.PLAIN));
        final boolean ethera = miner.coin() == Coin.ETA;
        if (build != null) {
            final List<Long> cards = new ArrayList<>();
            if (ethera) {
                for (final EtheraHashrate.Card card : EtheraHashrate.cards(build, onRisers(), now.height())) {
                    cards.add(card.hashes());
                }
            } else {
                cards.addAll(TeracoinHashrate.cards(build, onRisers()));
            }
            long cardsTotal = 0L;
            boolean same = true;
            for (final long card : cards) {
                cardsTotal += card;
                same &= card == cards.get(0);
            }
            if (cards.size() > 1 && same) {
                out.add(labelled(MinerTexts.LABEL_GPUS.with(cards.size() - 1), MinerTexts.STATUS_EACH.with(
                        rate(cards.get(0), ethera), rate(cardsTotal, ethera)), CliStyle.PLAIN));
            } else {
                for (int i = 0; i < cards.size(); i++) {
                    out.add(labelled(MinerTexts.LABEL_GPU.with(i), Text.literal(rate(cards.get(i), ethera)),
                            CliStyle.PLAIN));
                }
            }
            if (!ethera) {
                out.add(labelled(MinerTexts.LABEL_CPU, Text.literal(TeracoinHashrate.format(
                        TeracoinHashrate.processors(build))), CliStyle.PLAIN));
            }
        }
        out.add(labelled(MinerTexts.LABEL_TOTAL, MinerTexts.STATUS_TOTAL.with(rate(now.hashrate(), ethera),
                String.format(Locale.ROOT, "%,d", now.watts())), CliStyle.OK));
        if (miner.status() == MinerSettings.Status.POOL) {
            poolLines(out, miner.address());
        } else if (now.hashrate() > 0L) {
            out.add(labelled(MinerTexts.LABEL_EXPECTED, MinerTexts.STATUS_EXPECTED.with(duration(
                    now.difficulty() / Math.max(1L, now.hashrate()))), CliStyle.PLAIN));
        }
        return out;
    }

    /** The line of a miner that cannot mine, for {@code why}. */
    public CliLine stall(final MinerSettings.Status why, final String poolName) {
        final boolean ethera = settings().coin() == Coin.ETA;
        return switch (why) {
            case NO_ADDRESS -> new CliLine(ethera ? MinerTexts.NO_ETA_ADDRESS.text() : MinerTexts.NO_ADDRESS.text(),
                    CliStyle.ERROR);
            case NO_POOL -> new CliLine(MinerTexts.NO_POOL.with(poolName), CliStyle.ERROR);
            case WAITING_FOR_OWNER -> new CliLine(MinerTexts.WAITING.with(poolName), CliStyle.WARN);
            case NOTHING_HASHES -> new CliLine(ethera ? MinerTexts.NO_CARD.text() : MinerTexts.NOTHING_HASHES.text(),
                    CliStyle.ERROR);
            case MERGED -> new CliLine(MinerTexts.MERGED_NOTHING.text(), CliStyle.OK);
            case DAG_TOO_BIG -> new CliLine(MinerTexts.NO_CARD_FITS.with(gigabytes(EtheraDag.sizeMb(EtheraDag.epochOf(
                    TeracoinState.of(level.getServer()).ethera().height())))), CliStyle.ERROR);
            default -> new CliLine(MinerTexts.NOT_RUNNING.text(), CliStyle.DIM);
        };
    }

    /** The world's clock now, as the miner stamps its lines: 11:58:02. */
    public String clock() {
        final long dayTime = level.getServer().overworld().getDayTime();
        final long seconds = Math.floorMod(dayTime, GameCalendar.HOUR_TICKS) * 60L * 60L / GameCalendar.HOUR_TICKS;
        return String.format(Locale.ROOT, "%02d:%02d:%02d", GameCalendar.hourOf(dayTime),
                GameCalendar.minuteOf(dayTime), seconds % 60L);
    }

    /** How long {@code seconds} is, in the largest unit that reads well. */
    public static Text duration(final long seconds) {
        if (seconds < 2L * SECONDS_PER_HOUR) {
            final long minutes = Math.max(1L, seconds / 60L);
            return minutes == 1L ? MinerTexts.MINUTE.text() : MinerTexts.MINUTES.with(minutes);
        }
        if (seconds < 3L * 24L * SECONDS_PER_HOUR) {
            return MinerTexts.HOURS.with(seconds / SECONDS_PER_HOUR);
        }
        return MinerTexts.DAYS.with(seconds / (24L * SECONDS_PER_HOUR));
    }

    /** A fee in thousandths, as a percentage: 1%, 2.5%. */
    public static String percent(final int permille) {
        return permille % 10 == 0 ? permille / 10 + "%" : String.format(Locale.ROOT, "%.1f%%", permille / 10.0);
    }

    private void poolLines(final List<CliLine> out, final String address) {
        final ServerServices.Host host = pool();
        if (host == null) {
            return;
        }
        final MiningPool pool = MiningPools.state(host);
        final long now = level.getServer().overworld().getGameTime();
        if (pool.roundStart() >= 0L) {
            out.add(labelled(MinerTexts.LABEL_ROUND, MinerTexts.STATUS_ROUND.with(duration(
                    (now - pool.roundStart()) / 20L)), CliStyle.PLAIN));
        }
        for (final MiningPool.RoundShare share : pool.roundShares()) {
            if (share.address().equals(address)) {
                out.add(labelled(MinerTexts.LABEL_SHARE, MinerTexts.STATUS_SHARE.with(
                        String.format(Locale.ROOT, "%.1f%%", share.permille() / 10.0)), CliStyle.PLAIN));
            }
        }
        final TeracoinChain chain = TeracoinState.of(level.getServer()).chain();
        final String name = MiningPools.name(host);
        for (final LedgerEntry entry : chain.history(address, 32)) {
            if (entry.kind() == LedgerEntry.Kind.PAYOUT && entry.label().equals(name)) {
                final TextKey paid = entry.pending() ? MinerTexts.STATUS_PAID_WAITING : MinerTexts.STATUS_PAID;
                out.add(labelled(MinerTexts.LABEL_PAID, paid.with(Trc.format(entry.amount(), 2),
                        String.format(Locale.ROOT, "%,d", entry.block())), CliStyle.WARN));
                break;
            }
        }
    }

    private boolean onRisers() {
        return host instanceof AbstractComputerBlockEntity computer && computer.cardsOnRisers();
    }

    private long worldDays() {
        return level.getServer().overworld().getDayTime() / GameCalendar.DAY_TICKS;
    }

    /*
     * The graphics cards' names, as their items call them less their house, in the order they sit: Vertex GTX 1060.
     * A miner's line has room for the model, and the house is in the item's tooltip.
     */
    private List<String> cardNames() {
        final List<String> out = new ArrayList<>();
        for (final ItemStack stack : host.hardwareStacks()) {
            if (HardwareRegistry.gpu(stack) != null) {
                final String name = stack.getHoverName().getString();
                final int space = name.indexOf(' ');
                out.add(space > 0 && name.indexOf(' ', space + 1) > 0 ? name.substring(space + 1) : name);
            }
        }
        return out;
    }

    /* A hashrate as the coin's miner writes it. */
    private static String rate(final long hashes, final boolean ethera) {
        return ethera ? EtheraHashrate.format(hashes) : TeracoinHashrate.format(hashes);
    }

    /* Megabytes as gigabytes, to two places: 3.41. */
    private static String gigabytes(final long megabytes) {
        return String.format(Locale.ROOT, "%.2f", megabytes / 1024.0);
    }

    private static String grouped(final long number) {
        return String.format(Locale.ROOT, "%,d", number);
    }

    /* The processors' names, as their items call them, in the order they sit. */
    private List<String> processorNames() {
        final List<String> out = new ArrayList<>();
        for (final ItemStack stack : host.hardwareStacks()) {
            if (HardwareRegistry.cpu(stack) != null) {
                out.add(stack.getHoverName().getString());
            }
        }
        return out;
    }

    private static CliLine row(final Text left, final String right) {
        return CliLine.of(CliSpan.plain("  "), CliSpan.plain(left), CliSpan.pad(ROW_VALUE), CliSpan.plain(right));
    }

    private static CliLine labelled(final TextKey label, final Text value, final CliStyle style) {
        return labelled(label.text(), value, style);
    }

    private static CliLine labelled(final Text label, final Text value, final CliStyle style) {
        return CliLine.of(new CliSpan(label, CliStyle.INFO), CliSpan.pad(LABEL), new CliSpan(value, style));
    }

    /**
     * How the miner and the chain stand: its status and hashrate, what the machine draws, the chain's height,
     * difficulty and reward, the pool it mines for, the address it pays, and the newest block.
     */
    public record Snapshot(MinerSettings.Status status, long hashrate, int watts, int height, long difficulty,
                           long reward, String pool, String poolHost, int feePermille, String address,
                           List<FoundBlock> newest) {

        public Snapshot {
            newest = List.copyOf(newest);
        }
    }
}
