/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliSpan;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;

/**
 * A computer's Mirror Server as its prompt reaches it (computers/docs/design/internet.md): what it holds and what it is
 * filling, what can be brought to it and from where, and bringing it. What its window does, for a server with no
 * desktop to open one on.
 */
public final class MirrorConsole {

    private final IOsHost host;
    private final ServerLevel level;

    /* The columns of the repositories' table: its id, how much it holds, its name. */
    private static final int[] HELD_COLUMNS = {0, 14, 28};
    /* The columns of what can be uploaded: the repository, how many packages are new to it, from what. */
    private static final int[] OFFER_COLUMNS = {0, 14, 20};
    /* The columns of what a repository lacks: the package, its version, where to get it. */
    private static final int[] MISSING_COLUMNS = {0, 26, 38};

    public MirrorConsole(final IOsHost host, final ServerLevel level) {
        this.host = host;
        this.level = level;
    }

    /** The mirror as {@code mirror status} prints it: each repository it holds, what it is filling, its upstream. */
    public List<CliLine> status() {
        final Optional<MirrorServers.Served> served = served();
        if (served.isEmpty()) {
            return notRunning();
        }
        final MirrorAdmin.View view = MirrorAdmin.view(level, served.get());
        final List<CliLine> out = new ArrayList<>();
        out.add(new CliLine(MirrorConsoleTexts.BANNER.with(ProgramVersions.of(MirrorServers.PROGRAM), view.address(),
                view.ipv4()), CliStyle.CYAN));
        if (view.repositories().isEmpty()) {
            out.add(new CliLine(MirrorConsoleTexts.EMPTY.text(), CliStyle.DIM));
        } else {
            out.add(cells(HELD_COLUMNS, CliStyle.WARN, MirrorConsoleTexts.REPOSITORY.text(),
                    MirrorConsoleTexts.HOLDS.text(), MirrorConsoleTexts.NAME.text()));
            for (final MirrorAdmin.RepoRow row : view.repositories()) {
                out.add(cells(HELD_COLUMNS, row.held() >= row.total() ? CliStyle.OK : CliStyle.PLAIN,
                        Text.literal(row.repository().id()), MirrorConsoleTexts.HELD_OF.with(row.held(), row.total()),
                        Text.literal(row.repository().name())));
            }
        }
        final MirrorJobs.Progress job = view.job();
        if (job != null) {
            out.add(job.stopped()
                    ? new CliLine(MirrorConsoleTexts.STOPPED.with(job.repository().id(), job.done(), job.total()),
                            CliStyle.ERROR)
                    : new CliLine(MirrorConsoleTexts.FILLING.with(job.repository().id(), job.from(), job.done(),
                            job.total()), CliStyle.OK));
        }
        if (!view.upstream().isEmpty()) {
            out.add(new CliLine(MirrorConsoleTexts.UPSTREAM.with(view.upstream()), CliStyle.DIM));
        }
        return out;
    }

    /** What the disc in the drive and each computer of the network can bring that the mirror lacks. */
    public List<CliLine> offers() {
        final Optional<MirrorServers.Served> served = served();
        if (served.isEmpty()) {
            return notRunning();
        }
        final List<CliLine> out = new ArrayList<>();
        out.add(cells(OFFER_COLUMNS, CliStyle.WARN, MirrorConsoleTexts.REPOSITORY.text(),
                MirrorConsoleTexts.NEW.text(), MirrorConsoleTexts.FROM.text()));
        for (final MirrorRepository repository : MirrorRepositories.ALL) {
            final MirrorAdmin.Offers offers = MirrorAdmin.offers(level, served.get(), repository);
            final List<MirrorAdmin.Counted> all = new ArrayList<>(offers.computers());
            if (offers.drive() != null) {
                all.addFirst(offers.drive());
            }
            for (final MirrorAdmin.Counted one : all) {
                if (one.fresh() > 0) {
                    out.add(cells(OFFER_COLUMNS, CliStyle.PLAIN, Text.literal(repository.id()),
                            Text.literal(String.valueOf(one.fresh())), Text.literal(one.label())));
                }
            }
        }
        return out.size() > 1 ? out
                : List.of(new CliLine(MirrorConsoleTexts.NOTHING_TO_UPLOAD.text(), CliStyle.DIM));
    }

    /**
     * Uploads into {@code repository} what the disc in the drive carries, or, when {@code computer} is named, what that
     * computer installed.
     */
    public ICliComputer.OpResult upload(final String repository, final String computer) {
        final Optional<MirrorServers.Served> served = served();
        if (served.isEmpty()) {
            return ICliComputer.OpResult.fail(MirrorConsoleTexts.NOT_RUNNING);
        }
        final Optional<MirrorRepository> into = MirrorRepositories.byId(repository);
        if (into.isEmpty()) {
            return noRepository(repository);
        }
        final MirrorAdmin.Offers offers = MirrorAdmin.offers(level, served.get(), into.get());
        final MirrorAdmin.Counted offer = computer.isEmpty() ? offers.drive() : offers.computers().stream()
                .filter(one -> one.label().equalsIgnoreCase(computer)).findFirst().orElse(null);
        if (offer == null) {
            return ICliComputer.OpResult.fail(computer.isEmpty()
                    ? MirrorConsoleTexts.NOT_CARRIED.with(into.get().id())
                    : MirrorConsoleTexts.NOT_INSTALLED.with(computer, into.get().id()));
        }
        final boolean started = computer.isEmpty() ? MirrorAdmin.uploadMedium(level, served.get(), into.get())
                : MirrorAdmin.uploadComputer(level, served.get(), into.get(), computer);
        return ICliComputer.OpResult.ok(started
                ? MirrorConsoleTexts.UPLOADING.with(MirrorConsoleTexts.packages(offer.fresh()), into.get().id(),
                offer.label())
                : MirrorConsoleTexts.HAS_ALL.with(into.get().id(), offer.label()));
    }

    /** Syncs from the mirror at {@code address}, or from the one it last synced from when none is given. */
    public ICliComputer.OpResult sync(final String address) {
        final Optional<MirrorServers.Served> served = served();
        if (served.isEmpty()) {
            return ICliComputer.OpResult.fail(MirrorConsoleTexts.NOT_RUNNING);
        }
        final String from = address.isEmpty() ? served.get().upstream(level) : address;
        if (from.isEmpty()) {
            return ICliComputer.OpResult.fail(MirrorConsoleTexts.NO_UPSTREAM);
        }
        return MirrorAdmin.syncFrom(level, served.get(), from)
                ? ICliComputer.OpResult.ok(MirrorConsoleTexts.SYNCING.with(from))
                : ICliComputer.OpResult.fail(MirrorConsoleTexts.NO_ANSWER.with(from));
    }

    /** Restores a whole repository from the tape of a complete mirror in a tape library of the network. */
    public ICliComputer.OpResult restore() {
        final Optional<MirrorServers.Served> served = served();
        if (served.isEmpty()) {
            return ICliComputer.OpResult.fail(MirrorConsoleTexts.NOT_RUNNING);
        }
        final Optional<MirrorAdmin.TapeFind> tape = MirrorAdmin.tapeIn(level, served.get());
        if (tape.isEmpty()) {
            return ICliComputer.OpResult.fail(MirrorConsoleTexts.NO_TAPE);
        }
        final Object repository = tape.get().everything() ? MirrorConsoleTexts.EVERYTHING.text()
                : tape.get().repository().id();
        return ICliComputer.OpResult.ok((MirrorAdmin.restore(level, served.get()) ? MirrorConsoleTexts.RESTORING
                : MirrorConsoleTexts.HAS_ALL).with(repository, tape.get().label()));
    }

    /** What {@code repository} lacks, each package with where to get it. */
    public List<CliLine> missing(final String repository) {
        final Optional<MirrorServers.Served> served = served();
        if (served.isEmpty()) {
            return notRunning();
        }
        final Optional<MirrorRepository> asked = MirrorRepositories.byId(repository);
        if (asked.isEmpty()) {
            return List.of(new CliLine(noRepository(repository).message(), CliStyle.ERROR));
        }
        final MirrorAdmin.Missing missing = MirrorAdmin.missing(level, served.get(), asked.get());
        if (missing.missing() == 0) {
            return List.of(new CliLine(MirrorConsoleTexts.COMPLETE.with(asked.get().id()), CliStyle.OK));
        }
        final List<CliLine> out = new ArrayList<>();
        out.add(cells(MISSING_COLUMNS, CliStyle.WARN, MirrorConsoleTexts.PACKAGE.text(),
                MirrorConsoleTexts.VERSION.text(), MirrorConsoleTexts.WHERE.text()));
        for (final MirrorAdmin.MissingRow row : missing.rows()) {
            final Text where = !row.where().isEmpty() ? Text.literal(row.where())
                    : (MirrorRepositories.DESKTOPS.equals(row.entry().section()) ? MirrorConsoleTexts.SYSTEMS_DISC
                    : MirrorConsoleTexts.ITS_DISC).text();
            out.add(cells(MISSING_COLUMNS, CliStyle.PLAIN, Text.literal(row.entry().name()),
                    Text.literal(row.entry().version()), where));
        }
        return out;
    }

    /** Makes the player's repository {@code name}, open to anyone of the network. */
    public ICliComputer.OpResult create(final String name) {
        final Optional<MirrorServers.Served> served = served();
        if (served.isEmpty()) {
            return ICliComputer.OpResult.fail(MirrorConsoleTexts.NOT_RUNNING);
        }
        final String made = MirrorRepositories.player(name).id();
        return MirrorAdmin.newRepository(level, served.get(), name, "", true)
                ? ICliComputer.OpResult.ok(MirrorConsoleTexts.MADE.with(made))
                : ICliComputer.OpResult.fail(MirrorConsoleTexts.NOT_MADE.with(made));
    }

    private Optional<MirrorServers.Served> served() {
        return MirrorAdmin.servedBy(level, host);
    }

    private static List<CliLine> notRunning() {
        return List.of(new CliLine(MirrorConsoleTexts.NOT_RUNNING.text(), CliStyle.ERROR));
    }

    /* A repository nobody keeps, with the ids of those there are. */
    private static ICliComputer.OpResult noRepository(final String typed) {
        return ICliComputer.OpResult.fail(MirrorConsoleTexts.NO_REPOSITORY.with(typed,
                String.join(", ", MirrorRepositories.ALL.stream().map(MirrorRepository::id).toList())));
    }

    /* A line of a table: each text at its column, all in {@code style}. */
    private static CliLine cells(final int[] columns, final CliStyle style, final Text... texts) {
        final List<CliSpan> spans = new ArrayList<>();
        for (int i = 0; i < texts.length && i < columns.length; i++) {
            if (columns[i] > 0) {
                spans.add(CliSpan.pad(columns[i]));
            }
            spans.add(new CliSpan(texts[i], style));
        }
        return CliLine.of(spans.toArray(new CliSpan[0]));
    }
}
