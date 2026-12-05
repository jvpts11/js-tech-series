/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SystemdUnits;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/** systemd's tool on the Linux distributions: what services the machine has, and starting and stopping them. */
final class SystemdCommands {

    private SystemdCommands() {
    }

    static List<ICliCommand> all() {
        return List.of(new Systemctl());
    }

    /** {@code systemctl}: the units the machine runs, one of them in full, and starting and stopping one now. */
    @TextHolder
    static final class Systemctl implements ICliCommand {

        private static final String ROW = "%-28s %-6s %-8s %-7s %s";
        private static final TextKey SUMMARY = TextKey.of("jsc.cli.systemd.systemctl.summary",
                "list the system's services, and start and stop them");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.systemd.systemctl.about", "Lists the services"
                + " this system runs: cron, ssh and every service a package installed, which starts with the system"
                + " from the moment it is installed. status shows one of them, start and stop act on it now, until"
                + " the machine starts over.");
        private static final TextKey LISTED = TextKey.of("jsc.cli.systemd.systemctl.listed", "%s loaded units listed.");
        private static final TextKey NOT_FOUND = TextKey.of("jsc.cli.systemd.systemctl.not_found",
                "Unit %s could not be found.");
        private static final TextKey FAILED = TextKey.of("jsc.cli.systemd.systemctl.failed",
                "Failed to %s %s: Unit %s not found.");
        private static final TextKey LOADED = TextKey.of("jsc.cli.systemd.systemctl.loaded",
                "     Loaded: loaded (/lib/systemd/system/%s; enabled; preset: enabled)");
        private static final TextKey ACTIVE = TextKey.of("jsc.cli.systemd.systemctl.active",
                "     Active: active (running)");
        private static final TextKey INACTIVE = TextKey.of("jsc.cli.systemd.systemctl.inactive",
                "     Active: inactive (dead)");

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public String name() {
            return "systemctl";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("[list-units] | status|start|stop|restart|is-active unit");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final String verb = ctx.hasArgs() ? ctx.arg(0) : "list-units";
            if (verb.equals("list-units")) {
                list(ctx);
                return;
            }
            if (ctx.argCount() != 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final String typed = ctx.arg(1);
            final SystemdUnits.Unit unit = find(ctx, typed);
            final String full = unitName(typed);
            switch (verb) {
                case "status" -> {
                    if (unit == null) {
                        ctx.out().error(NOT_FOUND.with(full));
                        return;
                    }
                    ctx.out().line((unit.active() ? "* " : "o ") + full + " - " + unit.description());
                    ctx.out().line(LOADED.with(full));
                    ctx.out().line(unit.active() ? ACTIVE : INACTIVE);
                }
                case "is-active" -> ctx.out().line(unit != null && unit.active() ? "active" : "inactive");
                case "start", "stop" -> act(ctx, verb, typed, verb.equals("start"));
                case "restart" -> {
                    if (act(ctx, verb, typed, false)) {
                        ctx.computer().startUnit(typed, true);
                    }
                }
                default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
        }

        /* Every unit, a line each, as list-units shows the services. */
        private static void list(final CliContext ctx) {
            final List<SystemdUnits.Unit> units = ctx.computer().units();
            ctx.out().line(String.format(Locale.ROOT, ROW, "UNIT", "LOAD", "ACTIVE", "SUB", "DESCRIPTION"));
            for (final SystemdUnits.Unit unit : units) {
                // Cut to the terminal's width, as systemctl cuts its lines, so a description never folds under UNIT.
                final String row = String.format(Locale.ROOT, ROW, unit.name() + SystemdUnits.SUFFIX, "loaded",
                        unit.active() ? "active" : "inactive", unit.active() ? "running" : "dead", unit.description());
                final int width = ctx.out().width();
                ctx.out().line(width > 0 && row.length() > width ? row.substring(0, Math.max(0, width - 1)) : row);
            }
            ctx.out().line("");
            ctx.out().line(LISTED.with(units.size()));
        }

        /* Starts or stops the unit, saying so only when the machine has none of that name, as systemctl does. */
        private static boolean act(final CliContext ctx, final String verb, final String typed, final boolean on) {
            if (!ctx.computer().startUnit(typed, on)) {
                final String full = unitName(typed);
                ctx.out().error(FAILED.with(verb, full, full));
                return false;
            }
            return true;
        }

        @Nullable
        private static SystemdUnits.Unit find(final CliContext ctx, final String typed) {
            final String full = unitName(typed);
            for (final SystemdUnits.Unit unit : ctx.computer().units()) {
                if ((unit.name() + SystemdUnits.SUFFIX).equals(full)) {
                    return unit;
                }
            }
            return null;
        }

        private static String unitName(final String typed) {
            return typed.endsWith(SystemdUnits.SUFFIX) ? typed : typed + SystemdUnits.SUFFIX;
        }
    }
}
