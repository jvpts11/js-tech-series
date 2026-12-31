/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.FACTS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.FACT_VALUE_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.HINT_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_BAR_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_COLUMNS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_HEADER;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_HINT_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_ROW0;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.LEFT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ROW_PITCH;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_SCALE;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.bottomButtons;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.columns;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.jobsRows;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.len;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.right;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.row;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.under;

import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.AnswerText;
import dev.jstech.computers.operation.payload.supercomputer.ClusterAnswers;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.JobState;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.supercomputer.SupercomputerTexts;
import dev.jstech.computers.weather.WeatherReach;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * The Jobs tab: Slurry's queue on the network's supercomputers, the chosen job's facts, a job held, released or
 * cancelled, and a job sent.
 */
final class ClusterJobsTab implements IClusterTab {

    private final ClusterSections window;
    private final TextField machine;
    private final TextField amount;
    @Nullable
    private SupercomputerAppReplyPayload reply;
    private int chosen = -1;
    private int scroll;
    private int submitKind;

    private static final List<TextKey> HEADERS = List.of(ClusterSectionTexts.JOB, ClusterSectionTexts.KIND,
            ClusterSectionTexts.WHAT, ClusterSectionTexts.NODES, ClusterSectionTexts.STATE, ClusterSectionTexts.TIME,
            ClusterSectionTexts.DONE);
    private static final List<JobKind> SENT = List.of(JobKind.WEATHER, JobKind.HPL, JobKind.SEISMIC);
    private static final List<TextKey> SENT_WORDS = List.of(ClusterSectionTexts.WEATHER_JOB,
            ClusterSectionTexts.HPL_JOB, ClusterSectionTexts.SEISMIC_JOB);
    /* The days a forecast sees ahead when the field says none. */
    private static final String USUAL_DAYS = Integer.toString(WeatherReach.EIGHT_NODES / WeatherReach.DAY);
    private static final int TICKS_PER_SECOND = 20;
    private static final int FACT_PITCH = 20;
    /* The job row's words, as the computer writes them. */
    private static final int ID = 1;
    private static final int KIND = 2;
    private static final int WHAT = 3;
    private static final int NODES = 4;
    private static final int CARDS = 5;
    private static final int STATE = 6;
    private static final int STARTED = 8;
    private static final int ENDED = 9;
    private static final int PERMILLE = 10;
    private static final int MACHINE = 11;
    private static final int LEFT_SECONDS = 12;
    private static final int DETAIL = 13;
    private static final int ALONE = 14;
    private static final int WHOLE = 15;
    private static final int PHIS = 16;

    ClusterJobsTab(final ClusterSections window) {
        this.window = window;
        this.machine = window.nameField(32);
        this.amount = window.nameField(8);
    }

    @Override
    public TextKey name() {
        return ClusterSectionTexts.JOBS;
    }

    @Override
    public void ask() {
        window.ask(ClusterAnswers.JOBS, "");
    }

    @Override
    public boolean takes(final int action) {
        return action >= ClusterAnswers.JOBS && action <= ClusterAnswers.SUBMIT;
    }

    @Override
    public void accept(final SupercomputerAppReplyPayload answer) {
        this.reply = answer;
        if (answer.action() != ClusterAnswers.SUBMIT) {
            return;
        }
        if (answer.ok()) {
            // The job just sent is the one to look at, and the first of the list.
            chosen = newest(ClusterRows.of(answer, "J"));
            scroll = 0;
        } else if (window.shows(this)) {
            // The dialog is there again as it was filled in, with why it was not taken.
            final String[] why = ClusterRows.first(answer, "N");
            showSubmit(GameText.resolve(why == null ? ClusterSectionTexts.REFUSED_JOB.text()
                    : AnswerText.read(ClusterRows.word(why, 1))));
        }
    }

    @Override
    public void render(final ClusterKit kit, final int width, final int height) {
        final ClusterKit.Colours c = kit.c();
        final int r = right(width);
        final String title = GameText.resolve(ClusterSectionTexts.QUEUE);
        kit.title(title, LEFT, TITLE_Y);
        final int hintX = Math.max(JOBS_HINT_X, LEFT + kit.titleWidth(title) + len(12));
        kit.words(GameText.resolve(ClusterSectionTexts.QUEUE_HINT), hintX, HINT_Y, r - hintX, c.dim());
        final int[] col = columns(JOBS_COLUMNS, LEFT, width);
        kit.header(LEFT, r, JOBS_HEADER, col, HEADERS);
        // The last sent first: what was just sent and what runs is what one looks for, not a job of days ago.
        final List<String[]> jobs = ClusterRows.of(reply, "J").reversed();
        final long now = time();
        if (chosen < 0 && !jobs.isEmpty()) {
            chosen = first(jobs);
        }
        final int fits = jobsRows(height);
        scroll = Math.max(0, Math.min(scroll, jobs.size() - fits));
        final int shown = Math.min(fits, jobs.size() - scroll);
        kit.grip(r, row(JOBS_ROW0, ROW_PITCH, 0) - 4, fits * ROW_PITCH, scroll, shown, jobs.size(),
                to -> scroll = to);
        if (jobs.isEmpty()) {
            kit.text(ClusterSectionTexts.NO_JOBS, col[0], row(JOBS_ROW0, ROW_PITCH, 0), c.dim());
        }
        String[] picked = null;
        for (int i = 0; i < shown; i++) {
            final String[] job = jobs.get(scroll + i);
            final int y = row(JOBS_ROW0, ROW_PITCH, i);
            final int id = ClusterRows.number(job, ID);
            if (id == chosen) {
                kit.chosen(LEFT, r, y);
                picked = job;
            }
            kit.row(LEFT, r, y, () -> chosen = id);
            final JobState state = state(ClusterRows.word(job, STATE));
            kit.text(Integer.toString(id), col[0], y, c.ink());
            kit.text(ClusterRows.word(job, KIND), col[1], y, c.ink());
            kit.words(GameText.resolve(SupercomputerTexts.what(job(job))), col[2], y, col[3] - col[2] - len(8),
                    c.ink());
            kit.text(ClusterRows.word(job, NODES), col[3], y, c.ink());
            kit.words(GameText.resolve(SupercomputerTexts.state(state)), col[4], y, col[5] - col[4] - len(6),
                    stateColor(c, state));
            kit.words(time(job, state, now), col[5], y, col[6] - col[5] - len(4), c.ink());
            if (state == JobState.RUNNING || state == JobState.HELD) {
                kit.bar(col[6], y + len(2), JOBS_BAR_W, ClusterRows.number(job, PERMILLE), c.blue());
            }
        }
        if (picked == null) {
            for (final String[] job : jobs) {
                if (ClusterRows.number(job, ID) == chosen) {
                    picked = job;
                }
            }
        }
        final int rows = Math.max(shown, 1);
        kit.hline(LEFT, r, under(JOBS_ROW0, ROW_PITCH, rows, 4), c.line());
        if (picked != null) {
            facts(kit, picked, rows, r);
        }
        buttons(kit, picked, height);
    }

    @Override
    public String statusLeft() {
        if (reply == null) {
            return GameText.resolve(ClusterManagerTexts.REACHING);
        }
        final String[] m = ClusterRows.first(reply, "M");
        if (m == null) {
            return GameText.resolve(ClusterSectionTexts.NO_MACHINE);
        }
        final int ready = ClusterRows.number(m, 2);
        final int busy = Math.min(ready, ClusterRows.number(m, 4));
        return GameText.resolve(ClusterSectionTexts.SLURRY_ON.with(ClusterRows.word(m, 6), ClusterRows.word(m, 1),
                ready, busy, ready - busy));
    }

    @Override
    public String statusRight() {
        final String[] m = ClusterRows.first(reply, "M");
        return m == null ? "" : GameText.resolve(SupercomputerTexts.speed(ClusterRows.decimal(m, 5)));
    }

    @Override
    public boolean scroll(final double delta) {
        scroll = Math.max(0, scroll + (delta > 0 ? -1 : 1));
        return true;
    }

    /* The chosen job's title and its four facts: its nodes, what it works on, how far along, and on one node. */
    private void facts(final ClusterKit kit, final String[] job, final int rows, final int r) {
        final ClusterKit.Colours c = kit.c();
        final JobState state = state(ClusterRows.word(job, STATE));
        final SlurryJob as = job(job);
        final int top = under(JOBS_ROW0, ROW_PITCH, rows, 14);
        kit.title(kit.clip(GameText.resolve(ClusterSectionTexts.JOB_TITLE.with(ClusterRows.word(job, ID),
                ClusterRows.word(job, KIND), GameText.resolve(SupercomputerTexts.what(as)))),
                Math.round((r - LEFT) / TITLE_SCALE)), LEFT, top);
        final String nodes = GameText.resolve(nodesOf(job));
        final String detail = ClusterRows.word(job, DETAIL);
        final String[][] facts = {
            {GameText.resolve(ClusterSectionTexts.NODES), nodes},
            {GameText.resolve(factOf(as.kind())), detail.isEmpty() ? GameText.resolve(SupercomputerTexts.what(as))
                : detail},
            {GameText.resolve(ClusterSectionTexts.PROGRESS), progress(job, state)},
            {GameText.resolve(ClusterSectionTexts.INSTEAD), instead(job)}};
        for (int i = 0; i < FACTS; i++) {
            if (facts[i][1].isEmpty()) {
                continue;
            }
            final int y = top + len(30 + i * FACT_PITCH);
            kit.words(facts[i][0], LEFT, y, FACT_VALUE_X - LEFT - len(6), c.dim());
            kit.words(facts[i][1], FACT_VALUE_X, y, r - FACT_VALUE_X, c.ink());
        }
    }

    /* The nodes a job holds, of which machine, and what works in them beside their processors: cards, and Phis. */
    private static Text nodesOf(final String[] job) {
        final String nodes = ClusterRows.word(job, NODES);
        final String machine = ClusterRows.word(job, MACHINE);
        final int cards = ClusterRows.number(job, CARDS);
        final int phis = ClusterRows.number(job, PHIS);
        if (cards > 0 && phis > 0) {
            return ClusterSectionTexts.NODES_CARDS_PHIS.with(nodes, machine, cards, phis);
        }
        return cards > 0 ? ClusterSectionTexts.NODES_CARDS.with(nodes, machine, cards)
                : phis > 0 ? ClusterSectionTexts.NODES_PHIS.with(nodes, machine, phis)
                : ClusterSectionTexts.NODES_OF.with(nodes, machine);
    }

    /* Hold or Release, Cancel, and Submit job... along the bottom. */
    private void buttons(final ClusterKit kit, @Nullable final String[] job, final int height) {
        final int y = bottomButtons(height);
        final JobState state = job == null ? JobState.DONE : state(ClusterRows.word(job, STATE));
        final String id = job == null ? "" : ClusterRows.word(job, ID);
        final boolean held = state == JobState.HELD;
        int next = kit.button(LEFT, y, GameText.resolve(held ? ClusterSectionTexts.RELEASE : ClusterSectionTexts.HOLD),
                false, job != null && !state.over(), () -> window.ask(held ? ClusterAnswers.RELEASE
                        : ClusterAnswers.HOLD, id));
        next = kit.button(next, y, GameText.resolve(ClusterSectionTexts.CANCEL), false, job != null && !state.over(),
                () -> window.ask(ClusterAnswers.CANCEL, id));
        kit.button(next, y, GameText.resolve(ClusterSectionTexts.SUBMIT), true, true, this::openSubmit);
    }

    private void openSubmit() {
        machine.set("");
        amount.set("");
        machine.setPlaceholder(firstMachine());
        showSubmit("");
    }

    /*
     * The dialog with the kind chosen: the machine, and what that kind is told, a forecast's days or a survey's
     * number; LINPACK takes the machine whole and is told nothing. {@code refusal} is why the last try was not taken.
     */
    private void showSubmit(final String refusal) {
        final JobKind kind = SENT.get(submitKind);
        // What an empty field sends: a forecast's usual days; the other kinds have no usual one.
        amount.setPlaceholder(kind == JobKind.WEATHER ? USUAL_DAYS : "");
        final ClusterDialog dialog = new ClusterDialog(GameText.resolve(ClusterSectionTexts.SUBMIT_TITLE),
                window::closeDialog)
                .choices(SENT_WORDS.stream().map(GameText::resolve).toList(), i -> i == submitKind, i -> {
                    if (i != submitKind) {
                        // Days ahead are no survey's number.
                        amount.set("");
                    }
                    submitKind = i;
                    showSubmit("");
                })
                .field(GameText.resolve(ClusterSectionTexts.ON_MACHINE), machine);
        if (kind != JobKind.HPL) {
            dialog.field(GameText.resolve(kind == JobKind.SEISMIC ? ClusterSectionTexts.SURVEY_NUMBER
                    : ClusterSectionTexts.DAYS_AHEAD), amount);
        }
        window.open(dialog.refused(refusal)
                .ok(GameText.resolve(ClusterSectionTexts.OK), () -> window.ask(ClusterAnswers.SUBMIT,
                        String.join("|", kind.name(), machine.value().trim(),
                                kind == JobKind.HPL ? "" : amount.value().trim()))));
    }

    /* The number of the job sent last, or -1 for none: the queue numbers them as they come. */
    private static int newest(final List<String[]> jobs) {
        int newest = -1;
        for (final String[] job : jobs) {
            newest = Math.max(newest, ClusterRows.number(job, ID));
        }
        return newest;
    }

    /* The job to look at first: the one running, else the last sent. */
    private static int first(final List<String[]> jobs) {
        for (final String[] job : jobs) {
            if (state(ClusterRows.word(job, STATE)) == JobState.RUNNING) {
                return ClusterRows.number(job, ID);
            }
        }
        return ClusterRows.number(jobs.getFirst(), ID);
    }

    private String firstMachine() {
        final String[] m = ClusterRows.first(reply, "M");
        return m == null ? "" : ClusterRows.word(m, 1);
    }

    private long time() {
        final String[] t = ClusterRows.first(reply, "T");
        return t == null ? 0L : ClusterRows.longNumber(t, 1);
    }

    /* How long a job has run, or ran; "-" for one not started. */
    private static String time(final String[] job, final JobState state, final long now) {
        final long started = ClusterRows.longNumber(job, STARTED);
        if (started <= 0L) {
            return "-";
        }
        final long ended = ClusterRows.longNumber(job, ENDED);
        final long until = state.over() && ended > 0L ? ended : now;
        return GameText.resolve(SupercomputerTexts.duration(Math.max(0L, until - started) / TICKS_PER_SECOND));
    }

    private static String progress(final String[] job, final JobState state) {
        final int percent = ClusterRows.number(job, PERMILLE) / 10;
        return switch (state) {
            case WAITING -> GameText.resolve(ClusterSectionTexts.PROGRESS_WAITING.with(ClusterRows.word(job, NODES)));
            case HELD -> GameText.resolve(ClusterSectionTexts.PROGRESS_HELD.with(percent));
            case RUNNING -> {
                final long left = ClusterRows.longNumber(job, LEFT_SECONDS);
                yield left < 0 ? percent + "%" : GameText.resolve(ClusterSectionTexts.PROGRESS_LEFT.with(percent,
                        GameText.resolve(SupercomputerTexts.duration(left))));
            }
            default -> {
                final long started = ClusterRows.longNumber(job, STARTED);
                final long ended = ClusterRows.longNumber(job, ENDED);
                yield started <= 0L || ended <= 0L ? GameText.resolve(SupercomputerTexts.state(state))
                        : GameText.resolve(ClusterSectionTexts.PROGRESS_OVER.with(
                                GameText.resolve(SupercomputerTexts.state(state)),
                                GameText.resolve(SupercomputerTexts.duration((ended - started) / TICKS_PER_SECOND))));
            }
        };
    }

    /* What the work would take on one node, next to what it takes on the job's nodes; nothing for one node. */
    private static String instead(final String[] job) {
        final long alone = ClusterRows.longNumber(job, ALONE);
        final long whole = ClusterRows.longNumber(job, WHOLE);
        if (alone <= 0L || whole <= 0L || ClusterRows.number(job, NODES) <= 1) {
            return "";
        }
        return GameText.resolve(ClusterSectionTexts.INSTEAD_LINE.with(
                GameText.resolve(SupercomputerTexts.duration(alone)),
                GameText.resolve(SupercomputerTexts.duration(whole))));
    }

    private static TextKey factOf(final JobKind kind) {
        return switch (kind) {
            case WEATHER -> ClusterSectionTexts.FORECAST;
            case SEISMIC -> ClusterSectionTexts.SURVEY;
            case HPL -> ClusterSectionTexts.BENCHMARK;
            case IQL -> ClusterSectionTexts.QUERY;
            case TRAIN -> ClusterSectionTexts.MODEL;
            case RESEARCH -> ClusterSectionTexts.DISCOVERY;
        };
    }

    private static int stateColor(final ClusterKit.Colours c, final JobState state) {
        return switch (state) {
            case RUNNING -> c.green();
            case WAITING, HELD -> c.amber();
            case FAILED -> c.red();
            case CANCELLED -> c.dim();
            case DONE -> c.ink();
        };
    }

    /* A job row as a job, for its words. */
    private static SlurryJob job(final String[] row) {
        return new SlurryJob(ClusterRows.number(row, ID), kind(ClusterRows.word(row, KIND)),
                ClusterRows.word(row, WHAT), new NodeUuid(new UUID(0L, 0L)), ClusterRows.number(row, NODES),
                ClusterRows.number(row, CARDS), ClusterRows.number(row, PHIS), state(ClusterRows.word(row, STATE)), 1.0,
                0.0, 0L, 0L, 0L, ClusterRows.word(row, DETAIL), Optional.empty());
    }

    private static JobKind kind(final String name) {
        for (final JobKind kind : JobKind.values()) {
            if (kind.name().equals(name)) {
                return kind;
            }
        }
        return JobKind.HPL;
    }

    private static JobState state(final String name) {
        for (final JobState state : JobState.values()) {
            if (state.name().equals(name)) {
                return state;
            }
        }
        return JobState.WAITING;
    }
}
