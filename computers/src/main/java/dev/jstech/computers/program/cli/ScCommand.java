/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.service.ServiceFiles;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceRun;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Frames' {@code sc}: installs a program as a service (computers/docs/design/internet.md), which Frames keeps in its
 * own list rather than in a file, and starts, stops, shows and sets it. A service sc makes is started again a second
 * after it falls, as its recovery is set; {@code sc failure} changes that.
 */
@TextHolder
final class ScCommand implements ICliCommand {

    private static final String FIELD = "        %-19s: %s";
    private static final TextKey SUMMARY = TextKey.of("jsc.cli.sc.summary",
            "install a program as a service, and start, stop and set it");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.sc.about", "Installs a program as a service with"
            + " create (binPath= the program, start= auto, demand or disabled, DisplayName= its name), and starts,"
            + " stops, shows (query, qc) and takes it out (delete). config start= sets whether it starts with the"
            + " system; failure actions= restart/1000 starts it again a second after it falls, actions= none never."
            + " The Services window shows the same services.");
    private static final TextKey CREATE_EXAMPLE = TextKey.of("jsc.cli.sc.create_example",
            "install the shop's program as a service that starts with the system");
    private static final TextKey SUCCESS = TextKey.of("jsc.cli.sc.success", "[SC] %s SUCCESS");
    private static final TextKey NO_SUCH = TextKey.of("jsc.cli.sc.no_such",
            "[SC] OpenService FAILED 1060: The specified service does not exist as an installed service.");
    private static final TextKey EXISTS = TextKey.of("jsc.cli.sc.exists",
            "[SC] CreateService FAILED 1073: The specified service already exists.");
    private static final TextKey FULL = TextKey.of("jsc.cli.sc.full",
            "[SC] CreateService FAILED 1072: No more services can be installed on this system.");
    private static final TextKey BAD_PATH = TextKey.of("jsc.cli.sc.bad_path",
            "[SC] CreateService FAILED 87: The parameter is incorrect. binPath= needs the program's full path.");
    private static final TextKey BAD_NAME = TextKey.of("jsc.cli.sc.bad_name",
            "[SC] CreateService FAILED 123: The service name is invalid.");
    private static final TextKey DISABLED = TextKey.of("jsc.cli.sc.disabled", "[SC] StartService FAILED 1058: The"
            + " service cannot be started, either because it is disabled or because it has no enabled devices"
            + " associated with it.");
    private static final TextKey NOT_STARTED = TextKey.of("jsc.cli.sc.not_started",
            "[SC] StartService FAILED 1053: The service did not respond to the start or control request in a timely"
                    + " fashion.");
    private static final TextKey RUNNING_ALREADY = TextKey.of("jsc.cli.sc.running_already",
            "[SC] StartService FAILED 1056: An instance of the service is already running.");
    private static final TextKey NOT_RUNNING = TextKey.of("jsc.cli.sc.not_running",
            "[SC] ControlService FAILED 1062: The service has not been started.");
    /* The state numbers and words sc shows, by where a service stands. */
    private static final Map<ServiceRun.State, String> STATES = Map.of(ServiceRun.State.ACTIVE, "4  RUNNING",
            ServiceRun.State.WAITING, "2  START_PENDING", ServiceRun.State.INACTIVE, "1  STOPPED",
            ServiceRun.State.FAILED, "1  STOPPED");
    /* The start types sc shows, by whether a service starts with the system. */
    private static final Map<ServiceUnit.Startup, String> START_TYPES = Map.of(ServiceUnit.Startup.AUTOMATIC,
            "2   AUTO_START", ServiceUnit.Startup.MANUAL, "3   DEMAND_START", ServiceUnit.Startup.DISABLED,
            "4   DISABLED");

    @Override public String name() {
        return "sc";
    }

    @Override public CommandScope scope() {
        return CommandScope.on(Platform.FRAMES);
    }

    @Override public CommandGroup group() {
        return CommandGroup.MACHINE;
    }

    @Override public Text summary() {
        return SUMMARY.text();
    }

    @Override public Text usage() {
        return Text.literal("create|delete|start|stop|query|qc|config|failure [name] [option= value ...]");
    }

    @Override public List<Text> description() {
        return List.of(ABOUT.text());
    }

    @Override public List<Example> examples() {
        return List.of(new Example("sc create shop binPath= C:\\Services\\shop.exe start= auto", CREATE_EXAMPLE));
    }

    @Override public List<String> seeAlso() {
        return List.of("services.msc");
    }

    /* Its services are those installed on the computer: the system's own are none of sc's. */
    @Override public Offered next(final WordAt at) {
        return at.following("create <name> binPath= <file> [start= auto|demand|disabled] | query [<installed>]"
                + " | delete|start|stop|qc <installed> | config <installed> start= auto|demand|disabled"
                + " | failure <installed> actions= <actions>", Map.of("installed",
                there -> Offered.words(MachineNames.installedServices(there))));
    }

    @Override public void run(final CliContext ctx) {
        final String verb = ctx.hasArgs() ? ctx.arg(0).toLowerCase(Locale.ROOT) : "";
        final ICliComputer c = ctx.computer();
        if (verb.equals("query") && ctx.argCount() == 1) {
            for (final ServiceReport one : c.serviceReports()) {
                if (one.run().active()) {
                    query(ctx, one);
                }
            }
            return;
        }
        if (ctx.argCount() < 2) {
            ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            return;
        }
        final String name = ctx.arg(1);
        final List<String> options = ctx.args().subList(2, ctx.argCount());
        if (verb.equals("create")) {
            create(ctx, name, options);
            return;
        }
        final ServiceReport one = ServiceShows.find(c, name, "");
        if (one == null) {
            ctx.out().error(NO_SUCH);
            return;
        }
        switch (verb) {
            case "delete" -> {
                c.serviceCommand(name, ServiceReport.Verb.REMOVE);
                ctx.out().line(SUCCESS.with("DeleteService"));
            }
            case "start" -> start(ctx, one);
            case "stop" -> stop(ctx, one);
            case "query" -> query(ctx, one);
            case "qc" -> config(ctx, one);
            case "config" -> setStartup(ctx, name, ServiceFiles.scOptions(options));
            case "failure" -> setRecovery(ctx, name, ServiceFiles.scOptions(options));
            default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
        }
    }

    private static void stop(final CliContext ctx, final ServiceReport one) {
        if (!one.run().active()) {
            ctx.out().error(NOT_RUNNING);
            return;
        }
        ctx.computer().serviceCommand(one.unit().name(), ServiceReport.Verb.STOP);
        ctx.out().line("SERVICE_NAME: " + one.unit().name());
        ctx.out().line(String.format(Locale.ROOT, FIELD, "STATE", STATES.get(ServiceRun.State.INACTIVE)));
    }

    /* sc config <name> start= auto|demand|disabled. */
    private void setStartup(final CliContext ctx, final String name, final Map<String, String> options) {
        final String start = options.get("start");
        final ServiceUnit.Startup startup = start == null ? null : ServiceUnit.Startup.byId(start).orElse(null);
        if (startup == null) {
            ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            return;
        }
        ctx.computer().setServiceStartup(name, startup);
        ctx.out().line(SUCCESS.with("ChangeServiceConfig"));
    }

    /* sc failure <name> actions= restart/<ms>: started again after a fall, or with none, left down. */
    private static void setRecovery(final CliContext ctx, final String name, final Map<String, String> options) {
        final int ticks = ServiceFiles.scRestartTicks(options.getOrDefault("actions", ""));
        ctx.computer().setServiceRestart(name, ticks < 0 ? ServiceUnit.Restart.NO : ServiceUnit.Restart.ON_FAILURE,
                Math.max(ticks, 0));
        ctx.out().line(SUCCESS.with("ChangeServiceConfig2"));
    }

    private void create(final CliContext ctx, final String name, final List<String> options) {
        final ICliComputer c = ctx.computer();
        if (ServiceShows.find(c, name, "") != null) {
            ctx.out().error(EXISTS);
            return;
        }
        final ServiceFiles.Read read = ServiceFiles.scCreate(name, options);
        if (!read.ok()) {
            ctx.out().error(read.problem() == ServiceFiles.Problem.BAD_NAME ? BAD_NAME : BAD_PATH);
            return;
        }
        final ServiceReport.Outcome outcome = c.defineService(read.unit());
        if (outcome != ServiceReport.Outcome.DONE) {
            ctx.out().error(outcome == ServiceReport.Outcome.TAKEN ? EXISTS : FULL);
            return;
        }
        ctx.out().line(SUCCESS.with("CreateService"));
    }

    private static void start(final CliContext ctx, final ServiceReport one) {
        if (one.run().active()) {
            ctx.out().error(RUNNING_ALREADY);
            return;
        }
        final ServiceReport.Outcome outcome = ctx.computer().serviceCommand(one.unit().name(),
                ServiceReport.Verb.START);
        switch (outcome) {
            case DONE -> {
                final ServiceReport now = ServiceShows.find(ctx.computer(), one.unit().name(), "");
                query(ctx, now == null ? one : now);
            }
            case DISABLED -> ctx.out().error(DISABLED);
            default -> ctx.out().error(NOT_STARTED);
        }
    }

    private static void query(final CliContext ctx, final ServiceReport one) {
        ctx.out().line("SERVICE_NAME: " + one.unit().name());
        ctx.out().line(String.format(Locale.ROOT, FIELD, "TYPE", "10  WIN32_OWN_PROCESS"));
        ctx.out().line(String.format(Locale.ROOT, FIELD, "STATE", STATES.get(one.run().state())));
        if (one.run().active()) {
            ctx.out().line(String.format(Locale.ROOT, FIELD, "PID", one.run().pid()));
        }
    }

    private static void config(final CliContext ctx, final ServiceReport one) {
        final ServiceUnit unit = one.unit();
        ctx.out().line(SUCCESS.with("QueryServiceConfig"));
        ctx.out().line("");
        ctx.out().line("SERVICE_NAME: " + unit.name());
        ctx.out().line(String.format(Locale.ROOT, FIELD, "TYPE", "10  WIN32_OWN_PROCESS"));
        ctx.out().line(String.format(Locale.ROOT, FIELD, "START_TYPE", START_TYPES.get(unit.startup())));
        ctx.out().line(String.format(Locale.ROOT, FIELD, "BINARY_PATH_NAME", unit.commandLine()));
        ctx.out().line(String.format(Locale.ROOT, FIELD, "DISPLAY_NAME", unit.description()));
    }
}
