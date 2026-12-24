/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.rack.NeverstopFacts;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Neverstop pair of a rack (computers/docs/design/servers-and-racks.md): the first two Pakard NS16200 from its
 * top run as one, every process a primary in one and its backup in the other, checkpointed as it works. When one of
 * the two goes down while the other runs, its partner takes every process over as the primary and the failover is
 * written down, its time and which went down, for the rack's card and for the system's own words.
 */
@TextHolder
public final class NeverstopPair {

    private final AbstractServerHostBlockEntity rack;
    /*
     * Each server's processes as its partner holds them, by the pair's order (the upper server first): what the last
     * checkpoint caught, in memory as a backup process's state is; null before the first and for one running none.
     */
    private final CompoundTag[] backups = new CompoundTag[2];
    /* The game tick of the last failover, -1 for none since the pair met. */
    private long failoverTick = -1L;
    /* The top row of the server that went down then, -1 for none. */
    private int downRow = -1;
    /* Whether both ran at the last look, so a fall from that is a failover. */
    private boolean inStep;
    /* The checkpoints taken since the two last came into step. */
    private long checkpoints;
    /* The game tick the next checkpoint is due at while the two go on in step. */
    private long nextCheckpoint;

    private static final TextKey FAILED_OVER = TextKey.of("jsc.event_log.neverstop_failover",
            "Neverstop: the NS16200 at %sU went down; its partner at %sU took its %s processes over from the last"
                    + " checkpoint");
    /* How often the pair is looked at, and the least there is between two checkpoints of it, in ticks. */
    private static final long CHECKPOINT_TICKS = 10L;
    /* The most there is between two checkpoints of a pair whose processes take long to write down, in ticks. */
    private static final long MOST_BETWEEN = 100L;
    /* The next checkpoint waits this many times what the last one took, so they cost a hundredth of the time. */
    private static final long SPARED = 100L;
    private static final long NANOS_A_TICK = 50_000_000L;
    private static final long TICKS_A_DAY = 24_000L;
    private static final long TICKS_AN_HOUR = 1_000L;
    /* The game's day starts at six in the morning. */
    private static final long MORNING = 6L;
    /** The card's figures of a Neverstop server, in their order. */
    public static final int PARTNER_U = 0;
    public static final int STATE = 1;
    public static final int FAILOVER_DAY = 2;
    public static final int FAILOVER_MINUTE = 3;
    public static final int DOWN_U = 4;
    static final int FIGURES = 5;

    NeverstopPair(final AbstractServerHostBlockEntity rack) {
        this.rack = rack;
    }

    /**
     * Looks at the pair twice a second: while the two run in step, each one's processes are checkpointed onto its
     * partner; a server down while the other runs, after the two ran in step, is a failover, and the survivor takes the
     * fallen one's processes over, each from where the last checkpoint caught it.
     *
     * @return whether anything the card shows changed
     */
    boolean tick(final ServerLevel level) {
        if (level.getGameTime() % CHECKPOINT_TICKS != 0L) {
            return false;
        }
        final int[] pair = pair();
        if (pair == null) {
            final boolean changed = inStep;
            inStep = false;
            backups[0] = null;
            backups[1] = null;
            return changed;
        }
        final boolean first = rack.unitRunning(pair[0]);
        final boolean second = rack.unitRunning(pair[1]);
        final boolean both = first && second;
        if (inStep && !both && (first || second)) {
            failoverTick = level.getDayTime();
            final int down = first ? 1 : 0;
            downRow = pair[down];
            final int survivor = pair[1 - down];
            final int taken = takeOver(survivor, backups[down]);
            backups[down] = null;
            rack.logBay(level, survivor, EventLevel.WARN, FAILED_OVER.with(downRow + 1, survivor + 1, taken));
            inStep = false;
            checkpoints = 0L;
            return true;
        }
        final boolean changed = inStep != both;
        inStep = both;
        if (!both) {
            checkpoints = 0L;
        } else if (changed || level.getGameTime() >= nextCheckpoint) {
            checkpoint(pair, level.getGameTime());
        }
        return changed;
    }

    /** How the server topped at {@code row} stands with its partner, when it is a Neverstop server. */
    Optional<NeverstopFacts> factsOf(final int row, final long now) {
        if (!neverstopAt(row)) {
            return Optional.empty();
        }
        final int[] pair = pair();
        if (pair == null || pair[0] != row && pair[1] != row) {
            return Optional.of(new NeverstopFacts(row + 1, 0, NeverstopFacts.State.ALONE, -1L, 0, 0, 0L));
        }
        final int partner = pair[0] == row ? pair[1] : pair[0];
        final boolean self = rack.unitRunning(row);
        final boolean other = rack.unitRunning(partner);
        final NeverstopFacts.State state = self && other ? NeverstopFacts.State.IN_STEP
                : NeverstopFacts.State.RUNNING_ALONE;
        return Optional.of(new NeverstopFacts(row + 1, partner + 1, state,
                failoverTick < 0L ? -1L : failoverTick / TICKS_A_DAY + 1, minuteOf(failoverTick), downRow + 1,
                state == NeverstopFacts.State.IN_STEP ? checkpoints : 0L));
    }

    /** One of the card's figures of the server topped at {@code row}; 0 for every one of any other server. */
    int figure(final int row, final int which, final long now) {
        final NeverstopFacts facts = factsOf(row, now).orElse(null);
        if (facts == null) {
            return 0;
        }
        return switch (which) {
            case PARTNER_U -> facts.partnerU();
            case STATE -> facts.state().id();
            case FAILOVER_DAY -> (int) Math.min(Integer.MAX_VALUE, facts.failoverDay() + 1);
            case FAILOVER_MINUTE -> facts.failoverMinute();
            case DOWN_U -> facts.downU();
            default -> 0;
        };
    }

    void save(final CompoundTag tag) {
        tag.putLong("FailoverTick", failoverTick);
        tag.putInt("DownRow", downRow);
        tag.putBoolean("InStep", inStep);
    }

    void load(final CompoundTag tag) {
        failoverTick = tag.contains("FailoverTick") ? tag.getLong("FailoverTick") : -1L;
        downRow = tag.contains("DownRow") ? tag.getInt("DownRow") : -1;
        inStep = tag.getBoolean("InStep");
    }

    /* The top rows of the rack's first two Neverstop servers from the top, or null with fewer than two. */
    private int[] pair() {
        int first = -1;
        for (int row = 0; row < AbstractServerHostBlockEntity.CAPACITY_U; row++) {
            if (neverstopAt(row)) {
                if (first < 0) {
                    first = row;
                } else {
                    return new int[] {first, row};
                }
            }
        }
        return null;
    }

    private boolean neverstopAt(final int row) {
        final RackChassis chassis = ServerItem.chassisOf(rack.getServers().getStackInSlot(row));
        return chassis != null && chassis.neverstop();
    }

    /*
     * Checkpoints each server's processes onto its partner. Writing down many or large ones takes the server a while,
     * so the longer it took the later the next one comes, and a pair full of them never holds the game's tick up.
     */
    private void checkpoint(final int[] pair, final long now) {
        final long before = System.nanoTime();
        backups[0] = checkpointOf(pair[0]);
        backups[1] = checkpointOf(pair[1]);
        checkpoints++;
        final long spent = System.nanoTime() - before;
        nextCheckpoint = now + Math.clamp(spent * SPARED / NANOS_A_TICK, CHECKPOINT_TICKS, MOST_BETWEEN);
    }

    /*
     * The processes of the server topped at {@code row} as a checkpoint catches them, each one's state now; null for a
     * server running none, which is nothing to write down.
     */
    @Nullable
    private CompoundTag checkpointOf(final int row) {
        return rack.asUnit(row, () -> {
            final MachinePrograms programs = rack.programs();
            if (programs == null || programs.isEmpty()) {
                return null;
            }
            final CompoundTag caught = new CompoundTag();
            programs.save(caught);
            return caught;
        });
    }

    /* The server topped at {@code row} takes over the processes {@code backup} holds; how many it took. */
    private int takeOver(final int row, @Nullable final CompoundTag backup) {
        if (backup == null) {
            return 0;
        }
        return rack.asUnit(row, () -> {
            final MachinePrograms programs = rack.programs();
            return programs == null ? 0 : programs.absorb(backup, rack);
        });
    }

    /* The minute of its day the game tick {@code tick} fell at, by the game's clock; 0 for none. */
    private static int minuteOf(final long tick) {
        if (tick < 0L) {
            return 0;
        }
        final long inDay = Math.floorMod(tick, TICKS_A_DAY);
        final long hours = (inDay / TICKS_AN_HOUR + MORNING) % 24L;
        return (int) (hours * 60L + inDay % TICKS_AN_HOUR * 60L / TICKS_AN_HOUR);
    }
}
