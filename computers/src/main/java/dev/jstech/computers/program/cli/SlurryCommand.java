/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;

/**
 * Slurry at the prompt (computers/docs/design/servers-and-racks.md), as its namesake is typed: {@code sbatch} sends a
 * job to the network's supercomputers (a weather forecast, LINPACK for the TOP500, a seismic survey's imaging),
 * {@code squeue} lists the queue and {@code scancel} cancels a job. Linux, once the slurry package is installed.
 */
@TextHolder
public final class SlurryCommand implements ICliCommand {

    private final Kind kind;

    private static final String PACKAGE = "jsc:slurry";
    private static final TextKey SBATCH_SUMMARY = TextKey.of("jsc.cli.sbatch.summary",
            "send a job to the network's supercomputers (Slurry)");
    private static final TextKey SBATCH_USAGE = TextKey.of("jsc.cli.sbatch.usage",
            "weather [days] | hpl | seismic <survey> | train <model> <dataset file> [nodes]  [--on <supercomputer>]");
    private static final TextKey SQUEUE_SUMMARY = TextKey.of("jsc.cli.squeue.summary",
            "list the jobs in the Slurry queue");
    private static final TextKey SCANCEL_SUMMARY = TextKey.of("jsc.cli.scancel.summary", "cancel a Slurry job");
    private static final TextKey SCANCEL_USAGE = TextKey.of("jsc.cli.scancel.usage", "<job>");

    public SlurryCommand(final Kind kind) {
        this.kind = kind;
    }

    @Override
    public String name() {
        return kind.word;
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.NETWORK;
    }

    @Override
    public Text summary() {
        return switch (kind) {
            case SBATCH -> SBATCH_SUMMARY.text();
            case SQUEUE -> SQUEUE_SUMMARY.text();
            case SCANCEL -> SCANCEL_SUMMARY.text();
        };
    }

    @Override
    public Text usage() {
        return switch (kind) {
            case SBATCH -> SBATCH_USAGE.text();
            case SQUEUE -> Text.EMPTY;
            case SCANCEL -> SCANCEL_USAGE.text();
        };
    }

    @Override
    public Offered next(final WordAt at) {
        return switch (kind) {
            // A model goes by its name, wherever on the network it is; a dataset by its path on this computer.
            case SBATCH -> at.following("weather [<days>] [--on <supercomputer>] | hpl [--on <supercomputer>] | seismic"
                    + " <survey> [--on <supercomputer>] | train <model> <dataset> [<nodes>] [--on <supercomputer>]",
                    Map.of("model", SupercomputerShell::models, "dataset",
                            there -> Offered.filesEnding(List.of("." + DatasetFile.EXTENSION))));
            case SQUEUE -> Offered.NOTHING;
            case SCANCEL -> at.following("<job>", Map.of("job", SupercomputerShell::queued));
        };
    }

    @Override
    public CommandScope scope() {
        return CommandScope.on(Platform.LINUX).fromPackage(PACKAGE);
    }

    @Override
    public void run(final CliContext ctx) {
        SupercomputerShell.slurry(ctx, kind, name(), usage());
    }

    /** Which of the three it is. */
    public enum Kind {
        SBATCH("sbatch"),
        SQUEUE("squeue"),
        SCANCEL("scancel");

        private final String word;

        Kind(final String word) {
            this.word = word;
        }
    }
}
