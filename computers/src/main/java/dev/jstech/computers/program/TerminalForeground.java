/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.machine.ITypedLine.End;
import dev.jstech.computers.program.tty.IPlayedOnce;
import dev.jstech.computers.program.tty.IRestOfALine;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * The tool running in front of a machine's terminal, and enough written down about it to find it again.
 *
 * <p>A machine has one prompt, so it has at most one of these. While there is one the prompt stays away,
 * what is typed goes to the tool, and the machine moves the tool along on its own clock whether or not anybody
 * is watching it.
 *
 * <p>A tool is a thing in memory and a world is a thing on disk, and a compile that takes five minutes has to
 * outlast the player walking out of the chunk. So what is written down is not the tool but how it was made:
 * the line that started it, the tick it started on, and what it was told when it asked. A tool does what it
 * was run for only at its end, so until then the machine is exactly as it was when the line was typed, and
 * typing the line again in the same place makes the same tool, which is then told the same answers at the
 * same ticks and moved along to now without printing any of it. A line of several commands is written down
 * from the one in front on, since the ones before it have done what they were run for.
 */
public final class TerminalForeground {

    private final List<Answer> answers = new ArrayList<>();
    @Nullable
    private ITtyProcess tool;
    private String line = "";
    private long startedAt;
    /*
     * The shell window it was started from, 0 for the machine's own prompt: the folder that window stands in is where
     * the line is typed again after a load, and where the prompt it gives back stands.
     */
    private int session;
    /* The line of a program that follows the tool in front, or null when nobody does; a load forgets it. */
    @Nullable
    private LineRun run;

    private static final String LINE = "Line";
    private static final String STARTED = "Started";
    private static final String SESSION = "Session";
    private static final String ANSWERS = "Answers";
    private static final String TICK = "Tick";
    private static final String TEXT = "Text";
    private static final String UNSEEN = "Unseen";

    /** The tool in front, or null when the prompt is there instead. */
    @Nullable
    public ITtyProcess tool() {
        return this.tool;
    }

    /** Whether something is written down as running, found again yet or not. */
    public boolean running() {
        return this.tool != null || !this.line.isEmpty();
    }

    /** The shell window the tool was started from, 0 for the machine's own prompt. */
    public int session() {
        return this.session;
    }

    /**
     * Puts a tool in front of the terminal.
     *
     * @param line    what was typed to start it, which is what it is found again by
     * @param session the shell window it was typed in, 0 for the machine's own prompt
     */
    public void begin(final ITtyProcess tool, final String line, final long now, final int session) {
        this.tool = tool;
        // Kept without its line, one that may not be played twice is not written down, nor made again after a load.
        this.line = tool instanceof IPlayedOnce ? "" : tool instanceof IRestOfALine rest ? rest.lineLeft() : line;
        this.startedAt = now;
        this.session = session;
        this.answers.clear();
        tool.begin(now);
    }

    /**
     * Moves the tool along, and lets it go if that was the end of it.
     *
     * @return whether the tool ended on this turn, which is when the prompt comes back
     */
    public boolean advance(final long now, @Nullable final ITtySink out) {
        if (this.tool == null) {
            return false;
        }
        try {
            this.tool.advance(now, heard(out));
        } catch (final RuntimeException broken) {
            // As with an answer: a tool that fails as it goes lets go of the terminal, not the machine's every tick.
            JsComputers.LOGGER.warn("A terminal tool failed as it ran and was stopped: {}", broken.toString());
            this.over(End.FAILED);
            this.clear();
            return true;
        }
        this.keepUp();
        return this.settle();
    }

    /**
     * Hands the tool what was typed at it.
     *
     * @param unseen whether what was typed was not for showing, in which case it is not for keeping either
     * @return whether the tool ended on it
     */
    public boolean answer(final String typed, final boolean unseen, final long now,
                          @Nullable final ITtySink out) {
        if (this.tool == null || this.tool.asking() == null) {
            return false;
        }
        try {
            this.tool.answer(typed, now, heard(out));
        } catch (final RuntimeException broken) {
            // A tool that cannot take an answer lets go of the terminal rather than take the machine's tick with it,
            // and the answer is not kept, so it is not played to the tool again when the world is loaded.
            JsComputers.LOGGER.warn("A terminal tool failed on an answer and was stopped: {}", broken.toString());
            this.clear();
            return true;
        }
        this.answers.add(new Answer(now, unseen ? "" : typed, unseen));
        this.keepUp();
        return this.settle();
    }

    /** Ctrl+C. The tool stops and the prompt comes back; whatever it had not finished stays not done. */
    public void interrupt(final long now, @Nullable final ITtySink out) {
        if (this.tool != null) {
            this.tool.interrupt(now, heard(out));
        }
        this.clear();
    }

    /** Has {@code typed} write down what the tool in front prints from here on, and how it ends. */
    public void follow(final LineRun typed) {
        this.run = typed;
    }

    /** Whether the tool in front is the one {@code typed} follows. */
    public boolean followedBy(final LineRun typed) {
        return this.run == typed;
    }

    /** Lets go of whatever was in front, as a machine switched off does. */
    public void clear() {
        // What had not said it was over by now was stopped before it was.
        this.over(End.STOPPED);
        this.tool = null;
        this.line = "";
        this.session = 0;
        this.answers.clear();
    }

    /**
     * Finds again a tool that was running when the world was saved.
     *
     * @param remake makes a tool from the line that was typed, or nothing when that line no longer starts one
     */
    public void findAgain(final Function<String, ITtyProcess> remake, final long now) {
        if (this.tool != null || this.line.isEmpty()) {
            return;
        }
        final ITtyProcess again = remake.apply(this.line);
        // A tool told something not kept, a password, cannot be told it again: it is let go of, not told a blank.
        if (again == null || this.answers.stream().anyMatch(Answer::unseen)) {
            this.clear();
            return;
        }
        try {
            again.begin(this.startedAt);
            for (final Answer answer : this.answers) {
                again.advance(answer.tick(), null);
                again.answer(answer.text(), answer.tick(), null);
            }
            again.advance(now, null);
        } catch (final RuntimeException broken) {
            // Played again on every load, a failure would fail every load; the tool is let go of instead.
            JsComputers.LOGGER.warn("A terminal tool could not be found again and was stopped: {}", broken.toString());
            this.clear();
            return;
        }
        this.tool = again;
        this.keepUp();
        this.settle();
    }

    public void save(final CompoundTag tag) {
        if (this.line.isEmpty()) {
            return;
        }
        tag.putString(LINE, this.line);
        tag.putLong(STARTED, this.startedAt);
        if (this.session != 0) {
            tag.putInt(SESSION, this.session);
        }
        final ListTag told = new ListTag();
        for (final Answer answer : this.answers) {
            final CompoundTag one = new CompoundTag();
            one.putLong(TICK, answer.tick());
            one.putString(TEXT, answer.text());
            if (answer.unseen()) {
                one.putBoolean(UNSEEN, true);
            }
            told.add(one);
        }
        tag.put(ANSWERS, told);
    }

    public void load(final CompoundTag tag) {
        this.clear();
        this.line = tag.getString(LINE);
        this.startedAt = tag.getLong(STARTED);
        this.session = tag.getInt(SESSION);
        for (final Tag each : tag.getList(ANSWERS, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) each;
            this.answers.add(new Answer(one.getLong(TICK), one.getString(TEXT), one.getBoolean(UNSEEN)));
        }
    }

    /*
     * Writes down what is still to be run once a line of several commands has gone on to another of them: what the
     * ones before it did is done, and what they were told was theirs.
     */
    private void keepUp() {
        if (this.tool instanceof IRestOfALine rest && !rest.lineLeft().equals(this.line)) {
            this.line = rest.lineLeft();
            this.startedAt = rest.frontSince();
            this.answers.clear();
        }
    }

    private boolean settle() {
        if (this.tool != null && this.tool.over()) {
            this.over(End.DONE);
            this.clear();
            return true;
        }
        return false;
    }

    /* What a tool prints to: whoever follows it hears it too, also when nobody is there to see it. */
    @Nullable
    private ITtySink heard(@Nullable final ITtySink out) {
        return this.run == null ? out : this.run.hearing(out);
    }

    private void over(final End how) {
        if (this.run != null) {
            this.run.ended(how);
            this.run = null;
        }
    }

    /** What a tool was told, and when, so it can be told again; an answer not for showing is not kept, only marked. */
    private record Answer(long tick, String text, boolean unseen) {
    }
}
