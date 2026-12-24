/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.courier;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Courier runs a playbook over the machines of an inventory (computers/docs/design/programs.md), on every machine at
 * once: it gathers each machine's facts, then does each task where it is still needed, installing a program the
 * machine lacks or writing a file whose words differ, and runs a handler once where a task changed something. The
 * job, with its output, is kept on the machine that ran it, where Courier Tower shows it.
 */
public final class Courier {

    private static final String JOBS = "courier.jobs";
    private static final String LAST = "courier.last";
    private static final char FIELD = '\u001F';
    private static final int MOST_JOBS = 20;
    private static final int MOST_LINES = 60;
    /* How long a job takes: gathering the facts, then each task, on every machine at once. */
    private static final int FACTS_SECONDS = 12;
    private static final int TASK_SECONDS = 20;

    private Courier() {
    }

    /** How an output line reads: a heading, a machine left as it was, changed, unreachable or failed, or a note. */
    public enum Kind {
        HEAD("head"), OK("ok"), CHANGED("changed"), UNREACHABLE("unreachable"), FAILED("failed"), NOTE("note");

        private final String id;

        Kind(final String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }

        static Kind of(final String id) {
            for (final Kind kind : values()) {
                if (kind.id.equals(id)) {
                    return kind;
                }
            }
            return NOTE;
        }
    }

    /** One output line. */
    public record Line(Kind kind, String text) {
    }

    /** What a machine came to: the tasks left as they were, changed and failed, and whether it was reached. */
    public record HostResult(String host, int ok, int changed, int failed, boolean unreachable) {
    }

    /** A job: its number, playbook, inventory and template, when it started, how long it ran, and its machines. */
    public record Job(int number, String playbook, String inventory, String template, long startedAt, int seconds,
                      boolean failed, List<HostResult> hosts) {

        public Job {
            hosts = List.copyOf(hosts);
        }
    }

    /** A job run, and its output. */
    public record Run(Job job, List<Line> output) {
    }

    /** Runs the playbook {@code playbookText} over {@code inventoryText} from {@code machine}, and keeps the job. */
    public static Run run(final ServerLevel level, final IOsHost machine, final IComputerTerminalHost terminal,
                          final String playbookName, final String playbookText, final String inventoryName,
                          final String inventoryText) {
        final List<Playbook.Play> plays = Playbook.parse(playbookText);
        final Map<String, List<String>> inventory = Playbook.inventory(inventoryText);
        final RemoteComputerService remotes = new RemoteComputerService(terminal, level);
        final Map<String, NetworkHosts.Host> network = remotes.computers();
        final Map<String, int[]> tally = new LinkedHashMap<>();
        final Set<String> unreachable = new LinkedHashSet<>();
        final List<Line> out = new ArrayList<>();
        int tasks = 0;
        for (final Playbook.Play play : plays) {
            out.add(new Line(Kind.HEAD, "PLAY [" + play.name() + "]"));
            final List<String> hosts = Playbook.hostsOf(play.hosts(), inventory);
            out.add(new Line(Kind.HEAD, "TASK [Gathering facts]"));
            // Over a remote shell, as Ansible works: a machine that lets nobody in is unreachable to it too.
            final Map<String, SshTerminal.Session> reached = new LinkedHashMap<>();
            for (final String host : hosts) {
                tally.computeIfAbsent(host, key -> new int[3]);
                final NetworkHosts.Host found = network.get(host);
                final SshTerminal.Session target = terminal.hostname().equals(host)
                        ? machine.isRunning() ? new SshTerminal.Session(terminal, -1, null) : null
                        : found == null ? null : remotes.reach(found);
                if (target != null) {
                    reached.put(host, target);
                    tally.get(host)[0]++;
                    out.add(new Line(Kind.OK, "ok: [" + host + "]"));
                } else {
                    unreachable.add(host);
                    out.add(new Line(Kind.UNREACHABLE, "unreachable: [" + host + "]"));
                }
            }
            final Map<String, Set<String>> notified = new LinkedHashMap<>();
            for (final Playbook.Task task : play.tasks()) {
                tasks++;
                out.add(new Line(Kind.HEAD, "TASK [" + task.name() + "]"));
                for (final Map.Entry<String, SshTerminal.Session> entry : reached.entrySet()) {
                    final SshTerminal.Session on = entry.getValue();
                    final Kind result = on.run(() -> apply(level, on.terminal(), task));
                    final int[] counts = tally.get(entry.getKey());
                    counts[result == Kind.OK ? 0 : result == Kind.CHANGED ? 1 : 2]++;
                    out.add(new Line(result, result.id() + ": [" + entry.getKey() + "]"));
                    if (result == Kind.CHANGED && !task.handler().isEmpty()) {
                        notified.computeIfAbsent(task.handler(), key -> new LinkedHashSet<>()).add(entry.getKey());
                    }
                }
            }
            for (final String handler : play.handlers()) {
                final Set<String> on = notified.get(handler);
                if (on == null || on.isEmpty()) {
                    continue;
                }
                out.add(new Line(Kind.HEAD, "RUNNING HANDLER [" + handler + "]"));
                for (final String host : on) {
                    tally.get(host)[1]++;
                    out.add(new Line(Kind.CHANGED, "changed: [" + host + "]"));
                }
            }
        }
        out.add(new Line(Kind.HEAD, "PLAY RECAP"));
        final List<HostResult> results = new ArrayList<>();
        boolean failed = false;
        for (final Map.Entry<String, int[]> entry : tally.entrySet()) {
            final int[] c = entry.getValue();
            final boolean gone = unreachable.contains(entry.getKey());
            results.add(new HostResult(entry.getKey(), c[0], c[1], c[2], gone));
            failed |= gone || c[2] > 0;
            out.add(new Line(gone || c[2] > 0 ? Kind.FAILED : c[1] > 0 ? Kind.CHANGED : Kind.OK, String.format(
                    Locale.ROOT, "%-10s : ok=%d  changed=%d  unreachable=%d  failed=%d", entry.getKey(), c[0], c[1],
                    gone ? 1 : 0, c[2])));
        }
        final int seconds = FACTS_SECONDS + tasks * TASK_SECONDS;
        // Numbered after the newest kept, so a number stays one job's once the oldest are let go.
        int number = 1;
        for (final Job kept : jobs(machine)) {
            number = Math.max(number, kept.number() + 1);
        }
        final Job job = new Job(number, playbookName, inventoryName,
                plays.isEmpty() ? playbookName : plays.getFirst().name(), level.getGameTime(), seconds, failed,
                results);
        keep(machine, job, out);
        return new Run(job, out);
    }

    /** The jobs the machine ran, oldest first, without their output. */
    public static List<Job> jobs(final IOsHost machine) {
        final ComputerSettings settings = settings(machine);
        final List<Job> out = new ArrayList<>();
        if (settings == null) {
            return out;
        }
        for (final String line : settings.lines(JOBS)) {
            final Job job = parseJob(line);
            if (job != null) {
                out.add(job);
            }
        }
        return out;
    }

    /** The last job's output. */
    public static List<Line> lastOutput(final IOsHost machine) {
        final ComputerSettings settings = settings(machine);
        final List<Line> out = new ArrayList<>();
        if (settings != null) {
            for (final String line : settings.lines(LAST)) {
                final int at = line.indexOf(FIELD);
                if (at > 0) {
                    out.add(new Line(Kind.of(line.substring(0, at)), line.substring(at + 1)));
                }
            }
        }
        return out;
    }

    /* What a task comes to on one machine: ok where nothing was needed, changed where it did something, failed. */
    private static Kind apply(final ServerLevel level, final IComputerTerminalHost target, final Playbook.Task task) {
        final ServerCliComputer computer = new ServerCliComputer(target, level);
        if (task.action() == Playbook.Action.INSTALL) {
            final ProgramSpec spec = program(task.target());
            if (spec == null) {
                return Kind.FAILED;
            }
            if (computer.hasProgram(spec.id())) {
                return Kind.OK;
            }
            final ICliComputer.OpResult done = computer.install(spec.id().toString());
            return done.ok() ? Kind.CHANGED : Kind.FAILED;
        }
        if (task.action() == Playbook.Action.FILE) {
            final ICliComputer.FsResult read = computer.readFile(task.target());
            if (read.ok() && GameText.resolve(read.message()).equals(task.content())) {
                return Kind.OK;
            }
            return computer.writeFile(task.target(), task.content()).ok() ? Kind.CHANGED : Kind.FAILED;
        }
        return Kind.OK;
    }

    /* The program a task names, by its command or its id. */
    @Nullable
    private static ProgramSpec program(final String named) {
        final ResourceLocation id = ResourceLocation.tryParse(named.contains(":") ? named : "jsc:" + named);
        final ProgramSpec byId = id == null ? null : OsRegistry.getProgram(id);
        if (byId != null) {
            return byId;
        }
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.commandName().equals(named)) {
                return spec;
            }
        }
        return null;
    }

    private static void keep(final IOsHost machine, final Job job, final List<Line> output) {
        final ComputerSettings settings = settings(machine);
        if (settings == null) {
            return;
        }
        final List<String> jobs = new ArrayList<>(settings.lines(JOBS));
        jobs.add(serialise(job));
        while (jobs.size() > MOST_JOBS) {
            jobs.removeFirst();
        }
        settings.setLines(JOBS, jobs);
        // Its end is what is kept, where the recap says how every machine did, and what is left out is said.
        final int leftOut = output.size() <= MOST_LINES ? 0 : output.size() - MOST_LINES + 1;
        final List<String> last = new ArrayList<>();
        if (leftOut > 0) {
            last.add(Kind.NOTE.id() + FIELD + "... " + leftOut + " earlier lines are not kept");
        }
        for (final Line line : output.subList(leftOut, output.size())) {
            last.add(line.kind().id() + FIELD + line.text());
        }
        settings.setLines(LAST, last);
        machine.setChanged();
    }

    private static String serialise(final Job job) {
        final List<String> hosts = new ArrayList<>();
        for (final HostResult r : job.hosts()) {
            hosts.add(r.host() + "=" + r.ok() + "," + r.changed() + "," + r.failed() + "," + r.unreachable());
        }
        return job.number() + "" + FIELD + job.playbook() + FIELD + job.inventory() + FIELD + job.template() + FIELD
                + job.startedAt() + FIELD + job.seconds() + FIELD + job.failed() + FIELD + String.join(";", hosts);
    }

    @Nullable
    private static Job parseJob(final String line) {
        final String[] p = line.split(String.valueOf(FIELD), -1);
        if (p.length != 8) {
            return null;
        }
        try {
            final List<HostResult> hosts = new ArrayList<>();
            for (final String h : p[7].split(";")) {
                final int eq = h.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                final String[] c = h.substring(eq + 1).split(",");
                hosts.add(new HostResult(h.substring(0, eq), Integer.parseInt(c[0]), Integer.parseInt(c[1]),
                        Integer.parseInt(c[2]), Boolean.parseBoolean(c[3])));
            }
            return new Job(Integer.parseInt(p[0]), p[1], p[2], p[3], Long.parseLong(p[4]), Integer.parseInt(p[5]),
                    Boolean.parseBoolean(p[6]), hosts);
        } catch (final NumberFormatException | ArrayIndexOutOfBoundsException e) {
            return null;
        }
    }

    @Nullable
    private static ComputerSettings settings(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        return console == null ? null : console.settings();
    }
}
