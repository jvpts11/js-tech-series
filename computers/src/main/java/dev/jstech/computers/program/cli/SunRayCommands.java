/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.sunray.SunRayRegistry;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;

/**
 * Sun Ray Server Software's own commands on Solarix (computers/docs/design/operating-systems.md): utwho lists the
 * sessions the server keeps, each with its card, its user and the unit showing it now.
 */
@TextHolder
final class SunRayCommands {

    private static final TextKey UTWHO_SUMMARY = TextKey.of("jsc.cli.sunray.utwho.summary",
            "the Sun Ray sessions this server keeps");
    private static final TextKey UTWHO_ABOUT = TextKey.of("jsc.cli.sunray.utwho.about",
            "Each smart card has its session on the server: the card put into any unit on the network shows it, and"
                    + " taken out the session waits for it. -c lists every unit that spoke to the server.");
    private static final TextKey NO_SESSIONS = TextKey.of("jsc.cli.sunray.no_sessions",
            "No Sun Ray sessions on this server.");
    private static final TextKey WAITING = TextKey.of("jsc.cli.sunray.waiting", "(card out)");

    private SunRayCommands() {
    }

    /** The commands. */
    static List<ICliCommand> all() {
        return List.of(new Utwho());
    }

    /** utwho: the sessions, or with -c the units. */
    static final class Utwho implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.SOLARIX);
        }

        @Override public String name() {
            return "utwho";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return UTWHO_SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(UTWHO_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            if (ctx.args().contains("-c")) {
                for (final SunRayRegistry.Unit unit : ctx.computer().sunRayUnits()) {
                    ctx.out().line(String.format(Locale.ROOT, "%-14s %-14s %s", unit.name(), unit.ethernet(),
                            unit.card() == null ? "-" : "Payflex." + shortId(unit.card().toString())));
                }
                return;
            }
            final List<SunRayRegistry.Session> sessions = ctx.computer().sunRaySessions();
            if (sessions.isEmpty()) {
                ctx.out().line(NO_SESSIONS);
                return;
            }
            int display = 2;
            for (final SunRayRegistry.Session session : sessions) {
                ctx.out().line(String.format(Locale.ROOT, "%3d.%-8s Payflex.%s  %-12s %s", display++, "0",
                        shortId(session.card().toString()), session.user(),
                        session.unit().isEmpty() ? WAITING.text().english() : session.unit()));
            }
        }

        private static String shortId(final String uuid) {
            return uuid.substring(0, Math.min(8, uuid.length()));
        }
    }
}
