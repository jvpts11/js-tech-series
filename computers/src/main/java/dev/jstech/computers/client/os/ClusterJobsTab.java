/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BUTTON_STEP;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BUTTON_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.FACTS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.FACT_VALUE_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.HINT_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_BAR_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_COLUMNS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_HEADER;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_HINT_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_ROW0;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_ROWS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.LEFT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ROW_PITCH;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.bottomButtons;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.len;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.right;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.row;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.under;

import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.ClusterAnswers;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.JobState;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.supercomputer.SupercomputerTexts;
import dev.jstech.computers.weather.WeatherReach;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.GameText;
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
    private boolean refused;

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
    public void opened() {
        refused = false;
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
        if (answer.action() == ClusterAnswers.SUBMIT) {
            refused = !answer.ok();
        }
    }

    @Override
    public void render(final ClusterKit kit, final int width, final int height) {
        final ClusterKit.Colours c = kit.c();
        final int r = right(width);
        final String title = GameText.resolve(ClusterSectionTexts.QUEUE);
        kit.title(title, LEFT, TITLE_Y);
        kit.text(ClusterSectionTexts.QUEUE_HINT, Math.max(JOBS_HINT_X, LEFT + kit.titleWidth(title) + len(12)), HINT_Y,
                c.dim());
        kit.header(LEFT, r, JOBS_HEADER, JOBS_COLUMNS, HEADERS);
        final List<String[]> jobs = ClusterRows.of(reply, "J");
        final long now = time();
        if (chosen < 0 && !jobs.isEmpty()) {
            chosen = ClusterRows.number(jobs.getFirst(), ID);
        }
        scroll = Math.max(0, Math.min(scroll, jobs.size() - JOBS_ROWS));
        final int shown = Math.min(JOBS_ROWS, jobs.size() - scroll);
        if (jobs.isEmpty()) {
            kit.text(ClusterSectionTexts.NO_JOBS, JOBS_COLUMNS[0], row(JOBS_ROW0, ROW_PITCH, 0), c.dim());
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
            kit.row(LEFT, r, y, () -> {
                chosen = id;
                refused = false;
            });
            final JobState state = state(ClusterRows.word(job, STATE));
            kit.text(Integer.toString(id), JOBS_COLUMNS[0], y, c.ink());
            kit.text(ClusterRows.word(job, KIND), JOBS_COLUMNS[1], y, c.ink());
            kit.text(kit.clip(GameText.resolve(SupercomputerTexts.what(job(job))),
                    JOBS_COLUMNS[3] - JOBS_COLUMNS[2] - len(8)), JOBS_COLUMNS[2], y, c.ink());
            kit.text(ClusterRows.word(job, NODES), JOBS_COLUMNS[3], y, c.ink());
            kit.text(GameText.resolve(SupercomputerTexts.state(state)), JOBS_COLUMNS[4], y, stateColor(c, state));
            kit.text(time(job, state, now), JOBS_COLUMNS[5], y, c.ink());
            if (state == JobState.RUNNING || state == JobState.HELD) {
                kit.bar(JOBS_COLUMNS[6], y + len(2), JOBS_BAR_W, ClusterRows.number(job, PERMILLE), c.blue());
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
        if (refused) {
            return GameText.resolve(ClusterSectionTexts.REFUSED_JOB);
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
                ClusterRows.word(job, KIND), GameText.resolve(SupercomputerTexts.what(as)))), r - LEFT), LEFT, top);
        final int cards = ClusterRows.number(job, CARDS);
        final String nodes = GameText.resolve(cards > 0
                ? ClusterSectionTexts.NODES_CARDS.with(ClusterRows.word(job, NODES), ClusterRows.word(job, MACHINE),
                        cards)
                : ClusterSectionTexts.NODES_OF.with(ClusterRows.word(job, NODES), ClusterRows.word(job, MACHINE)));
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
            kit.text(facts[i][0], LEFT, y, c.dim());
            kit.text(kit.clip(facts[i][1], r - FACT_VALUE_X), FACT_VALUE_X, y, c.ink());
        }
    }

    /* Hold or Release, Cancel, and Submit job... along the bottom. */
    private void buttons(final ClusterKit kit, @Nullable final String[] job, final int height) {
        final int y = bottomButtons(height);
        final JobState state = job == null ? JobState.DONE : state(ClusterRows.word(job, STATE));
        final String id = job == null ? "" : ClusterRows.word(job, ID);
        final boolean held = state == JobState.HELD;
        kit.button(LEFT, y, BUTTON_W, GameText.resolve(held ? ClusterSectionTexts.RELEASE : ClusterSectionTexts.HOLD),
                false, job != null && !state.over(), () -> window.ask(held ? ClusterAnswers.RELEASE
                        : ClusterAnswers.HOLD, id));
        kit.button(LEFT + BUTTON_STEP, y, BUTTON_W, GameText.resolve(ClusterSectionTexts.CANCEL), false,
                job != null && !state.over(), () -> window.ask(ClusterAnswers.CANCEL, id));
        kit.button(LEFT + 2 * BUTTON_STEP, y, BUTTON_W, GameText.resolve(ClusterSectionTexts.SUBMIT), true, true,
                this::openSubmit);
    }

    private void openSubmit() {
        refused = false;
        machine.set("");
        amount.set("");
        machine.setPlaceholder(firstMachine());
        showSubmit();
    }

    /* The dialog again with the kind chosen, its second field named for that kind. */
    private void showSubmit() {
        // What an empty field sends: a forecast's usual days; the other kinds have no usual one.
        amount.setPlaceholder(SENT.get(submitKind) == JobKind.WEATHER ? USUAL_DAYS : "");
        window.open(new ClusterDialog(GameText.resolve(ClusterSectionTexts.SUBMIT_TITLE), window::closeDialog)
                .choices(SENT_WORDS.stream().map(GameText::resolve).toList(), i -> i == submitKind, i -> {
                    submitKind = i;
                    showSubmit();
                })
                .field(GameText.resolve(ClusterSectionTexts.ON_MACHINE), machine)
                .field(GameText.resolve(submitKind == 2 ? ClusterSectionTexts.SURVEY_NUMBER
                        : ClusterSectionTexts.DAYS_AHEAD), amount)
                .ok(GameText.resolve(ClusterSectionTexts.OK), () -> window.ask(ClusterAnswers.SUBMIT,
                        String.join("|", SENT.get(submitKind).name(), machine.value().trim(),
                                amount.value().trim()))));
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
                ClusterRows.number(row, CARDS), state(ClusterRows.word(row, STATE)), 1.0, 0.0, 0L, 0L, 0L,
                ClusterRows.word(row, DETAIL), Optional.empty());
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
