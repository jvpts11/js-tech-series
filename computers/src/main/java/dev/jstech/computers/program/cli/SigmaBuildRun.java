/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.program.tty.TtyQuestion;
import dev.jstech.computers.sigma.BuildTime;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;

/**
 * A build at a prompt, for as long as the computer's processors take over it ({@link BuildTime}): the terminal is held
 * while it lasts, a line to each source as the compiler comes to it, with when it was done, over a bar of how far it
 * has come, and what it made, or what is wrong with it, is said and written once it is over. Ctrl+C leaves everything
 * as it was.
 *
 * <p>The sources are compiled on a thread of their own, so a big program costs the world's tick nothing, and what they
 * came to is only looked at when the build's time is up. It is found again after a load as any tool is, by its line.
 *
 * @param <T> what compiling came to
 */
@TextHolder
public final class SigmaBuildRun<T> implements ITtyProcess {

    private final String compiler;
    private final List<String> files;
    private final int memoryMb;
    private final int ticks;
    private final int width;
    private final int cores;
    private final String clock;
    private final CompletableFuture<T> compiled;
    private final BiConsumer<T, CliOutput> finish;
    private long startedAt;
    /* How many of the sources have their line on the screen, and how much of it the bar under them shows. */
    private int named;
    private long shown;
    private boolean over;

    /* What it is worked over by, over the sources: how many cores, and their clock. */
    private static final CountText ON_CORES = new CountText(
            TextKey.of("jsc.cli.build_run.on_core", "Building on one core at %s"),
            TextKey.of("jsc.cli.build_run.on_cores", "Building on %s cores at %s"));
    private static final TextKey SECONDS = TextKey.of("jsc.cli.build_run.seconds", "%s s");
    private static final TextKey STOPS = TextKey.of("jsc.cli.build_run.stops", "Ctrl+C stops it.");
    private static final CliLine HOW_TO_STOP = new CliLine(STOPS.text(), CliStyle.DIM);
    private static final CliLine EMPTY = CliLine.plain("");
    /* Under the bar are an empty line and how to stop it: which line it is from the last. */
    private static final int BAR_FROM_LAST = 3;
    private static final int WHOLE = 100;
    /* How wide the bar is, and the room its sources' names are given before the times, in letters. */
    private static final int BAR = 20;
    private static final int NAME_ROOM = 24;
    /* How long a compile still going when its time is up is given before it is waited for, in ticks. */
    private static final int MOST_LATE = 200;
    private static final CliLine INTERRUPTED = new CliLine("^C", CliStyle.DIM);

    private SigmaBuildRun(final CliContext ctx, final String compiler, final List<String> files, final long chars,
                          final boolean release, final Supplier<T> work, final BiConsumer<T, CliOutput> finish) {
        this.compiler = compiler;
        this.files = List.copyOf(files);
        this.memoryMb = BuildTime.memoryMb(chars, ctx.computer().memory().totalMb());
        this.ticks = BuildTime.ticks(chars, ctx.computer().cpuCapacity(), release);
        this.width = ctx.out().width();
        this.cores = ctx.computer().cores();
        final ICliComputer.SystemInfo told = ctx.computer().systemInfo();
        this.clock = told == null ? "" : ClockWords.of(told.cpu(), " ");
        this.compiled = CompletableFuture.supplyAsync(work);
        this.finish = finish;
    }

    /**
     * Leaves a build of {@code files} running in front of the terminal the command was typed at.
     *
     * @param compiler the compiler, by the name it goes by among the computer's processes
     * @param chars    the characters of source in all of them
     * @param release  whether it is a release build
     * @param work     compiles them, touching nothing of the computer: it runs on another thread
     * @param finish   writes what they came to and says so, on the computer's own turn, once the time is up
     */
    static <T> void start(final CliContext ctx, final String compiler, final List<String> files, final long chars,
                          final boolean release, final Supplier<T> work, final BiConsumer<T, CliOutput> finish) {
        ctx.out().start(new SigmaBuildRun<>(ctx, compiler, files, chars, release, work, finish));
    }

    /** The compiler, by the name it goes by among the computer's processes. */
    public String process() {
        return this.compiler;
    }

    /** What the compiler holds of the computer's memory while it works, in megabytes. */
    public int memoryMb() {
        return this.memoryMb;
    }

    /**
     * Ends the build here and now, whatever time it had left, and gives what it says: for a line that takes what the
     * compiler prints and has no terminal for it to hold, a pipe or a file.
     */
    public List<CliLine> doneNow() {
        return this.over ? List.of() : this.end();
    }

    @Override
    public void begin(final long now) {
        this.startedAt = now;
    }

    @Override
    public void advance(final long now, @Nullable final ITtySink out) {
        if (this.over) {
            return;
        }
        final long into = now - this.startedAt;
        this.show(into, out);
        if (into < this.ticks || !this.compiled.isDone() && into < this.ticks + MOST_LATE) {
            return;
        }
        final List<CliLine> said = this.end();
        if (out == null) {
            return;
        }
        if (this.named == 0) {
            said.forEach(out::line);
            return;
        }
        out.redraw(this.source(this.files.size(), this.ticks), BAR_FROM_LAST + 1);
        out.redraw(bar(WHOLE), BAR_FROM_LAST);
        // What it came to begins where how to stop it was said.
        out.redraw(said.isEmpty() ? EMPTY : said.getFirst());
        said.stream().skip(1).forEach(out::line);
    }

    @Nullable
    @Override
    public TtyQuestion asking() {
        return null;
    }

    @Override
    public void answer(final String line, final long now, @Nullable final ITtySink out) {
        // A compiler reads nothing that is typed at it.
    }

    @Override
    public void interrupt(final long now, @Nullable final ITtySink out) {
        this.over = true;
        this.compiled.cancel(true);
        if (out != null && this.named > 0) {
            out.redraw(INTERRUPTED);
        } else if (out != null) {
            out.line(INTERRUPTED);
        }
    }

    @Override
    public boolean over() {
        return this.over;
    }

    /* Gives each source reached its line, the one before it the time it was done at, and moves the bar under them. */
    private void show(final long into, @Nullable final ITtySink out) {
        if (out == null || this.files.isEmpty()) {
            return;
        }
        final int at = BuildTime.reached(this.files.size(), into, this.ticks);
        final long done = Math.max(0L, Math.min(WHOLE, into * WHOLE / Math.max(1, this.ticks)));
        if (this.named == at && this.shown == done) {
            return;
        }
        if (this.named == 0) {
            out.line(new CliLine(this.cores == 1 ? ON_CORES.one().with(this.clock)
                    : ON_CORES.many().with(this.cores, this.clock), CliStyle.DIM));
            out.line(this.source(1, 0L));
            out.line(bar(done));
            out.line(EMPTY);
            out.line(HOW_TO_STOP);
            this.named = 1;
        } else if (this.named == at) {
            out.redraw(bar(done), BAR_FROM_LAST);
        }
        while (this.named < at) {
            // The next source takes the bar's line, and what is under it goes one line down.
            out.redraw(this.source(this.named, Math.max(1L, into)), BAR_FROM_LAST + 1);
            out.redraw(this.source(++this.named, 0L), BAR_FROM_LAST);
            out.redraw(bar(done), BAR_FROM_LAST - 1);
            out.redraw(EMPTY, 1);
            out.line(HOW_TO_STOP);
        }
        this.shown = done;
    }

    /* The line of a source, counted from one, with when it was done, or without where it is not. */
    private CliLine source(final int which, final long doneAt) {
        final String name = this.files.get(which - 1);
        final CliLine.Builder line = CliLine.build().plain("[" + which + "/" + this.files.size() + "] " + name);
        if (doneAt > 0L) {
            line.plain(" ".repeat(Math.max(1, NAME_ROOM - name.length()))).plain(SECONDS.with(String.format(Locale.ROOT,
                    "%.1f", doneAt / (double) BuildTime.TICKS_PER_SECOND)));
        }
        return line.done();
    }

    private static CliLine bar(final long done) {
        final int full = (int) (done * BAR / WHOLE);
        return new CliLine("[" + "#".repeat(full) + ".".repeat(BAR - full) + "] " + done + "%", CliStyle.OK);
    }

    /* Writes what the sources came to, and gives what is said of it. */
    private List<CliLine> end() {
        this.over = true;
        final CliOutput said = new CliOutput(this.width);
        try {
            this.finish.accept(this.compiled.join(), said);
        } catch (final CompletionException broken) {
            // A compiler that breaks on a source is said to have, as a command that breaks is, and the prompt stands.
            said.error(CliTexts.FAILED.with(this.compiler, String.valueOf(broken.getCause())));
        }
        return said.lines();
    }
}
