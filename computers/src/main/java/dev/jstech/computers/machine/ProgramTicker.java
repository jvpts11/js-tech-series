/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.vm.program.IProgramParent;
import dev.jstech.computers.vm.program.Process;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.computers.vm.program.ProgramPriority;
import dev.jstech.computers.vm.program.ProgramTable;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.api.language.ILanguageProcess;
import dev.jstech.core.schedule.TickScheduler;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;
import net.minecraft.nbt.CompoundTag;

/**
 * One machine's tick, handed out to its programs.
 *
 * <p>What the programs watch is looked up once a thing, and only on a tick where some program watches something, and
 * handed only to the programs that watch it; what the machine owes for work done outside its programs comes off the
 * top; a terminal program nothing can answer any more and a finished one nobody waits for are cleared away;
 * everything still going is stepped by the Core's {@link TickScheduler}, an instruction being its unit of work.
 */
final class ProgramTicker {

    private static final String OWED = "owed";

    private final ProgramTable<IMachineRuntime> table;
    private final TerminalFocus focus;
    /** How the machine tells whoever waits on a program that it has ended. */
    private final IntConsumer ended;
    private final TickScheduler scheduler = new TickScheduler();
    /** What the machine still owes for work done on its behalf outside its programs. */
    private int owed;
    /** What is left of this tick's farewell budget, shared by the programs stopped in it. */
    private int farewellLeft = MachinePrograms.FAREWELL_PER_TICK;
    /** The program a kernel the player wrote chose for the slice that ran last, which it is told when it ends. */
    private int ranLast;
    /* The instructions each program spent this tick, by its number. */
    private final Map<Integer, Integer> charged = new HashMap<>();
    /*
     * Each program's share of the processors about the last second, by its number, as a task manager shows it: what
     * it spent of what the machine is worth, a twentieth of it replaced every tick.
     */
    private final Map<Integer, Double> shownShare = new HashMap<>();
    /* The shares being worked out for the next tick, kept so that working them out allocates no map. */
    private final Map<Integer, Double> settling = new HashMap<>();
    /* The dots each program that draws laid down a tick about the last second, by its number. */
    private final Map<Integer, Double> shownDots = new HashMap<>();
    /* What the graphics card is worth in a tick, the programs on it this tick, and the share each has been using. */
    private int cardWorth;
    private final List<ProgramEntry<IMachineRuntime>> onCard = new ArrayList<>();
    private final Map<Integer, Double> shownCard = new HashMap<>();

    /* How much of a program's shown share each tick replaces: a twentieth, so a second of work counts in full. */
    private static final double SHOWN_STEP = 1.0 / 20.0;
    /* Under this many dots a tick a program is no longer drawing. */
    private static final double LEAST_DOTS = 0.5;
    /* What a program gets through on the card before the next one's turn, and the clock is looked at again. */
    private static final int CARD_SLICE = 4_000;
    /* Under this share of the card a program is no longer using it. */
    private static final double LEAST_CARD = 0.0005;

    ProgramTicker(final ProgramTable<IMachineRuntime> table, final TerminalFocus focus, final IntConsumer ended) {
        this.table = table;
        this.focus = focus;
        this.ended = ended;
    }

    /** Adds to what the machine owes; see {@link MachinePrograms#owe}. */
    void owe(final int credits) {
        this.owed = (int) Math.min(Integer.MAX_VALUE, this.owed + (long) Math.max(0, credits));
    }

    /** What the machine still owes for work done outside its programs. */
    int owed() {
        return this.owed;
    }

    /** Writes what the machine still owes beside its programs. */
    void save(final CompoundTag tag) {
        tag.putInt(OWED, this.owed);
    }

    /** Reads back what the machine still owes. */
    void load(final CompoundTag tag) {
        this.owed = Math.max(0, tag.getInt(OWED));
    }

    /** Lets one program say goodbye out of what is left of this tick's farewell budget. */
    void farewell(final IMachineRuntime process) {
        this.farewell(process, this.farewellLeft);
    }

    /**
     * Lets one program say goodbye out of at most {@code grant} instructions, and charges what it used to this tick's
     * farewell budget. Nothing is left, nothing runs: the program is stopped without a farewell.
     */
    void farewell(final IMachineRuntime process, final int grant) {
        final int budget = Math.min(grant, this.farewellLeft);
        if (budget <= 0) {
            return;
        }
        this.farewellLeft = Math.max(0, this.farewellLeft - process.farewell(budget));
    }

    /**
     * The share of a whole tick's farewell budget each of {@code count} programs stopped at once gets, as when the
     * machine is switched off or broken: the budget starts over for that one stop.
     */
    int farewellShare(final int count) {
        this.farewellLeft = MachinePrograms.FAREWELL_PER_TICK;
        return count <= 0 ? 0 : this.farewellLeft / count;
    }

    /**
     * Runs one tick; see {@link MachinePrograms#tick(int, long, ToLongFunction, Predicate, SchedulePolicy)}. Returns
     * the instructions the tick spent, what the machine owed among them.
     */
    int tick(final int credits, final long deadline, final ToLongFunction<String> stock,
             final Predicate<IProgramParent.Remote> waiting, final SchedulePolicy policy) {
        this.charged.clear();
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            one.process().cardWorth(this.cardWorth);
        }
        final int spent = this.run(credits, deadline, stock, waiting, policy);
        this.runCard(deadline);
        this.settleShares(credits);
        return spent;
    }

    /** Says what the machine's graphics card is worth to its programs in a tick, in instructions; 0 for none. */
    void cardWorth(final int instructions) {
        this.cardWorth = Math.max(0, instructions);
    }

    /** The share of the graphics card a program computed with about the last second, from nothing to all. */
    double cardShare(final int id) {
        return this.shownCard.getOrDefault(id, 0.0);
    }

    /** The share all of them computed with together. */
    double cardShare() {
        double all = 0.0;
        for (final double each : this.shownCard.values()) {
            all += each;
        }
        return Math.min(1.0, all);
    }

    /*
     * What the programs have on the graphics card, after the processor's part: out of the card's own instructions, the
     * same share each, a slice at a time while the server has time for this machine.
     */
    private void runCard(final long deadline) {
        this.onCard.clear();
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            if (one.process().onCard()) {
                this.onCard.add(one);
            }
        }
        if (this.onCard.isEmpty() && this.shownCard.isEmpty()) {
            return;
        }
        final int[] used = new int[this.onCard.size()];
        int left = this.onCard.isEmpty() ? 0 : this.cardWorth;
        while (left > 0 && System.nanoTime() < deadline) {
            final int slice = Math.max(1, Math.min(CARD_SLICE, left / used.length));
            int moved = 0;
            for (int i = 0; i < used.length; i++) {
                final int ran = this.onCard.get(i).process().stepCard(slice);
                used[i] += ran;
                moved += ran;
            }
            if (moved == 0) {
                break;
            }
            left -= moved;
        }
        this.settleCard(used);
    }

    /* Moves the share of the card each program is shown with a twentieth of the way to what it used of it this tick. */
    private void settleCard(final int[] used) {
        this.shownCard.replaceAll((id, was) -> was * (1.0 - SHOWN_STEP));
        for (int i = 0; i < used.length; i++) {
            this.shownCard.merge(this.onCard.get(i).id(),
                    SHOWN_STEP * Math.min(1.0, used[i] / (double) Math.max(1, this.cardWorth)), Double::sum);
        }
        this.shownCard.values().removeIf(share -> share < LEAST_CARD);
        this.onCard.clear();
    }

    /** A program's share of the processors about the last second, from nothing to all; nothing for one not running. */
    double shownShare(final int id) {
        return this.shownShare.getOrDefault(id, 0.0);
    }

    /** The dots a program drew on its canvases about the last second; nothing for one that draws none. */
    double dotsASecond(final int id) {
        return this.shownDots.getOrDefault(id, 0.0) / SHOWN_STEP;
    }

    /** The dots all of them drew together about the last second. */
    double dotsASecond() {
        double all = 0.0;
        for (final double each : this.shownDots.values()) {
            all += each;
        }
        return all / SHOWN_STEP;
    }

    /* The tick itself, as tick describes it. */
    private int run(final int credits, final long deadline, final ToLongFunction<String> stock,
                    final Predicate<IProgramParent.Remote> waiting, final SchedulePolicy policy) {
        this.farewellLeft = MachinePrograms.FAREWELL_PER_TICK;
        if (stock != null && !this.table.isEmpty()) {
            this.deliverWatched(stock);
        }
        // What was spent on the machine's behalf outside its programs comes off the top first.
        final int available = Math.max(0, credits - this.owed);
        final int paid = Math.max(0, credits) - available;
        this.owed = Math.max(0, this.owed - Math.max(0, credits));
        if (this.table.isEmpty() || available <= 0) {
            return paid;
        }
        final List<ProgramEntry<IMachineRuntime>> ready = new ArrayList<>();
        final List<ProgramEntry<IMachineRuntime>> done = new ArrayList<>();
        this.sort(waiting, ready, done);
        this.table.removeAll(done);
        // With no scheduler, only the system itself and the program in front run; the others wait, as on DOS.
        if (policy.kind() == SchedulePolicy.Kind.NONE) {
            ready.removeIf(one -> one.id() != MachinePrograms.SYSTEM_PID && !this.focus.holds(one.id()));
        }
        if (ready.isEmpty()) {
            return paid;
        }
        final List<Slot> slots = new ArrayList<>(ready.size());
        for (final ProgramEntry<IMachineRuntime> one : ready) {
            slots.add(Slot.of(one.process(), one.priority(), policy.highTwice(),
                    used -> this.charged.merge(one.id(), used, Integer::sum)));
        }
        final ProgramEntry<IMachineRuntime> system = this.table.byId(MachinePrograms.SYSTEM_PID);
        final TickScheduler.Outcome ran;
        if (policy.chooses() && system != null && system.process() instanceof SigmaProgram chooser) {
            ran = this.scheduler.runChosen(slots, available, System::nanoTime, deadline, policy.slice(),
                    (running, budget) -> this.choose(chooser, ready, running, budget));
        } else if (policy.kind() == SchedulePolicy.Kind.COOPERATIVE) {
            ran = this.scheduler.runInTurn(slots, available, System::nanoTime, deadline);
        } else {
            ran = this.scheduler.run(slots, available, System::nanoTime, deadline, policy.slice());
        }
        // Cut short by the server's clock, the programs had more to do than the tick let them: all of it was work.
        return paid + (ran.cutShort() ? available : ran.spent());
    }

    /*
     * Asks the system which program has the next slice, handing its OnSchedule the numbers of the programs still
     * running, or telling a kernel the player wrote in the new Σ that a slice ended, which raises its timer's
     * interrupt and has its scheduler choose; an answer that is no number of theirs chooses none, and the slice goes
     * to the next in turn.
     */
    private TickScheduler.Choice choose(final SigmaProgram system, final List<ProgramEntry<IMachineRuntime>> ready,
                                        final List<Integer> running, final int budget) {
        final Process.Answer answer;
        if (system.answers(KernelHooks.ON_SLICE, 1)) {
            answer = system.answer(KernelHooks.ON_SLICE, List.of(this.ranLast), budget);
        } else {
            final Values.ListValue numbers = new Values.ListValue();
            for (final int place : running) {
                numbers.items().add(ready.get(place).id());
            }
            answer = system.answer(SchedulePolicy.ON_SCHEDULE, List.of(numbers), budget);
        }
        if (answer.given() && answer.value() instanceof Number chosen) {
            for (final int place : running) {
                if (ready.get(place).id() == chosen.intValue()) {
                    this.ranLast = chosen.intValue();
                    return new TickScheduler.Choice(place, answer.used());
                }
            }
        }
        return new TickScheduler.Choice(-1, answer.used());
    }

    /**
     * Looks up everything the programs watch, each thing once, and hands the answers to the programs watching. On a
     * machine whose programs watch nothing, nothing is built.
     */
    private void deliverWatched(final ToLongFunction<String> stock) {
        Map<String, Long> totals = null;
        Function<String, Long> look = null;
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            final List<String> items = one.process().watching();
            for (int i = 0; i < items.size(); i++) {
                if (totals == null) {
                    totals = new LinkedHashMap<>();
                    look = stock::applyAsLong;
                }
                totals.computeIfAbsent(items.get(i), look);
            }
        }
        if (totals == null) {
            return;
        }
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            if (!one.process().watching().isEmpty()) {
                one.process().deliver(totals);
            }
        }
    }

    /**
     * Sorts the programs into those that get a share of this tick and those that leave the machine now.
     *
     * <p>It goes through the programs as they stood when it began: a farewell, and a service's tick, run the program's
     * own code, which can start or stop other programs, and the table they are kept in may not change under a walk.
     */
    private void sort(final Predicate<IProgramParent.Remote> waiting, final List<ProgramEntry<IMachineRuntime>> ready,
                      final List<ProgramEntry<IMachineRuntime>> done) {
        for (final ProgramEntry<IMachineRuntime> one : List.copyOf(this.table.running())) {
            if (this.table.byId(one.id()) != one) {
                // Stopped by an earlier program's farewell in this same walk: it is gone already.
                continue;
            }
            final ILanguageProcess.State state = one.process().state();
            if (!one.process().isService() && !this.focus.holds(one.id()) && one.process().waitingForInput()
                    && !one.process().debugged()
                    && !(one.parent() instanceof IProgramParent.Local(final int parent)
                    && parent == MachinePrograms.SYSTEM_PID)) {
                /*
                 * A terminal program stopped on a read with no terminal in front of it: only the program
                 * in front gets what is typed, so nothing can ever reach this one. However it came to be
                 * here, it is stopped rather than kept for ever as something the machine is running. One the
                 * system a player wrote started waits on that system's tty, which puts it in front when it will.
                 * A program under the debugger reads from the debugger's own console, which hands it the line.
                 */
                this.farewell(one.process());
                this.ended.accept(one.id());
                done.add(one);
                continue;
            }
            if (state == ILanguageProcess.State.HALTED || state == ILanguageProcess.State.FINISHED) {
                if (one.process().endedUnannounced()) {
                    // A language other than the machine's own cannot say its program ended, so the tick says so.
                    this.ended.accept(one.id());
                }
                /*
                 * A program that runs at a terminal is done when it returns, and is asked nothing more;
                 * one that stays up is asked again. Either way, a finished terminal program only leaves
                 * once whoever was waiting on it has read it.
                 */
                if (!one.process().isService() && !this.focus.holds(one.id())) {
                    /*
                     * One started by another program, on this machine or on another, keeps its output and
                     * its exit code for that program to read, and goes when it goes.
                     */
                    if (!this.awaited(one, waiting)) {
                        done.add(one);
                    }
                } else if (one.process().isService() && state == ILanguageProcess.State.FINISHED) {
                    one.process().onTick();
                    ready.add(one);
                }
                continue;
            }
            ready.add(one);
        }
    }

    /*
     * Moves each running program's shown share a twentieth of the way to what it spent of the machine's worth this
     * tick, and forgets the programs no longer running.
     */
    private void settleShares(final int credits) {
        // A machine running nothing has nothing to settle, which is most machines on most ticks.
        if (this.table.isEmpty()) {
            if (!this.shownShare.isEmpty()) {
                this.shownShare.clear();
                this.shownDots.clear();
            }
            return;
        }
        this.settleDots();
        // Worked out in a map kept for it, so a tick makes no new one.
        this.settling.clear();
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            final double share = credits <= 0 ? 0.0
                    : Math.min(1.0, this.charged.getOrDefault(one.id(), 0) / (double) credits);
            final double was = this.shownShare.getOrDefault(one.id(), 0.0);
            this.settling.put(one.id(), was + (share - was) * SHOWN_STEP);
        }
        this.shownShare.clear();
        this.shownShare.putAll(this.settling);
    }

    /* The same of the dots each program drew, kept only for the ones that draw, which are few. */
    private void settleDots() {
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            final long drawn = one.process().takeDrawn();
            final double was = this.shownDots.getOrDefault(one.id(), 0.0);
            final double now = was + (drawn - was) * SHOWN_STEP;
            if (now >= LEAST_DOTS) {
                this.shownDots.put(one.id(), now);
            } else {
                this.shownDots.remove(one.id());
            }
        }
        this.shownDots.keySet().removeIf(id -> this.table.byId(id) == null);
    }

    /** Whether the program that started this one is still there to read what it left. */
    private boolean awaited(final ProgramEntry<IMachineRuntime> one, final Predicate<IProgramParent.Remote> waiting) {
        return switch (one.parent()) {
            case IProgramParent.Remote remote -> waiting.test(remote);
            case IProgramParent.Local local -> this.table.byId(local.program()) != null;
            case IProgramParent.None none -> false;
        };
    }

    /**
     * One program as the tick deals it out: what it runs, whether it may be passed over, how many slices it takes a
     * round, and whether it waits for every other program to wait.
     */
    private record Slot(IMachineRuntime process, boolean low, int weight, boolean idle, IntConsumer spent)
            implements TickScheduler.ITask {

        /*
         * A program at its priority; a high one takes two slices a round only where the kernel says so. What it spends
         * is told to {@code spent}, which is how the machine knows each program's share of its processors.
         */
        static Slot of(final IMachineRuntime process, final ProgramPriority priority, final boolean highTwice,
                       final IntConsumer spent) {
            return new Slot(process, priority == ProgramPriority.LOW,
                    highTwice && priority == ProgramPriority.HIGH ? 2 : 1, priority == ProgramPriority.IDLE, spent);
        }

        @Override
        public int step(final int budget) {
            final int used = this.process.step(budget);
            this.spent.accept(used);
            return used;
        }

        @Override
        public boolean yielded() {
            return this.process.gaveUpTurn();
        }
    }
}
