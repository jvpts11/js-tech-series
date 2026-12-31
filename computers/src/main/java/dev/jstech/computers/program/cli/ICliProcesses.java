/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.machine.DebugSession;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What a command reaches of the Σ# programs a computer runs: which are running, starting one from a file and stopping
 * one.
 *
 * <p>Every member answers as a computer with no Σ# runtime installed would.
 */
public interface ICliProcesses {

    /** The Σ# programs running here, oldest first. */
    default List<ICliComputer.SigmaProcess> sigmaProcesses() {
        return List.of();
    }

    /**
     * Starts a compiled Σ# program from a file on this computer's disk.
     *
     * @param path   the assembly file to run
     * @param heapMb how much room to give it, or 0 for what the computer decides
     */
    default ICliComputer.OpResult startSigma(final String path, final int heapMb) {
        return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with("sigma", ProcessWords.NOT_INSTALLED));
    }

    /** The same, with what the program is started with, as its {@code Program.Args} will read them. */
    default ICliComputer.OpResult startSigma(final String path, final int heapMb, final List<String> arguments) {
        return this.startSigma(path, heapMb);
    }

    /**
     * Starts one of the system's own tools that are programs of their own, curl or wget, in front of the terminal with
     * what it was typed with (computers/docs/design/internet.md).
     */
    default ICliComputer.OpResult startTool(final String name, final List<String> arguments) {
        return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(name, ProcessWords.NOT_INSTALLED));
    }

    /**
     * Starts a compiled Σ# program from a file on this computer's disk under a debugger, which holds it from its first
     * instruction; null on a computer with no Σ# runtime.
     */
    default DebugSession.Started debugSigma(final String path, final List<String> arguments) {
        return null;
    }

    /** Stops one of the Σ# programs running here. */
    default ICliComputer.OpResult stopSigma(final int id) {
        return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with("sigma", ProcessWords.NOT_INSTALLED));
    }

    /**
     * The last lines the program of that number printed, oldest first, whether or not anybody was at the terminal to
     * see them; null when no program runs here under it.
     */
    @Nullable
    default List<Text> sigmaLog(final int id) {
        return null;
    }

    /**
     * What the system runs of its own, as a Unix process list shows it before the programs: its first process and the
     * services it is running, with their numbers. Nothing for a system that lists only the programs.
     */
    default List<ICliComputer.SigmaProcess> systemProcesses() {
        return List.of();
    }

    /**
     * Every process the machine runs now with its figures and its parent, as htop, pstree and FreeBSD's top show
     * them: the system's crowd, its desktop's shell, the windows' programs and the miner. Nothing where none is kept.
     */
    default List<LiveProcess> liveProcesses() {
        return List.of();
    }

    /** Gives the process numbered {@code pid} the nice value {@code nice}, as renice does. */
    default ICliComputer.OpResult renice(final int pid, final int nice) {
        return ICliComputer.OpResult.fail(ProcessWords.NO_SUCH_PROCESS.with(pid));
    }

    /**
     * Sends {@code signal} to the process numbered {@code pid}, as {@code typed} asked: a program stops, a service
     * stops until the machine starts over, and the first process, ended, takes the whole system down with it.
     */
    default ICliComputer.OpResult signal(final int pid, final int signal, final String typed) {
        return stopSigma(pid);
    }

    /** What a computer with no Σ# runtime answers. */
    @TextHolder
    final class ProcessWords {

        /** What asking after a number no program runs under is answered with. */
        public static final TextKey NOTHING_RUNNING_AS =
                TextKey.of("jsc.service.programs.nothing_running_as", "nothing is running as %s");
        static final TextKey NOT_INSTALLED = TextKey.of("jsc.cli.processes.not_installed", "not installed");
        /** renice's own words for a number no process runs under. */
        public static final TextKey NO_SUCH_PROCESS = TextKey.of("jsc.cli.processes.no_such_process",
                "renice: failed to set priority for %s (process ID): No such process");

        private ProcessWords() {
        }
    }
}
