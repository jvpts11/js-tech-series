/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * One thing that is not the same in two generations of a machine, as nixos-rebuild lists what it changed.
 *
 * @param how  whether it came, went, or is another than it was
 * @param what the program with its version, or the option
 * @param note what became of it, empty for nothing to say
 */
public record NixChange(How how, String what, Text note) {

    /* What a line of the list says a program came to; the names stay as they are written. */
    private static final int MOST_SHORT = 4;

    /** What happened to it. */
    public enum How {
        CAME("+"), CHANGED("~"), WENT("-");

        private final String mark;

        How(final String mark) {
            this.mark = mark;
        }

        /** The sign before it. */
        public String mark() {
            return this.mark;
        }
    }

    /** What is not the same in {@code now} as it was in {@code before}: the services first, then the programs. */
    public static List<NixChange> between(final NixGeneration before, final NixGeneration now) {
        final List<NixChange> out = new ArrayList<>();
        services(before, now, out);
        programs(before, now, out);
        settings(before, now, out);
        gone(before, now, out);
        return out;
    }

    /**
     * The same in a few words, for a list with a line for each generation: "+harborer +framer, nextgreiql 16", or
     * "plasma6 in place of gnome".
     *
     * @param before the generation before it, or null for the first there is
     */
    public static Text shortly(@Nullable final NixGeneration before, final NixGeneration now) {
        if (before == null) {
            return Notes.FIRST.text();
        }
        final List<String> came = missing(now.desktops(), before.desktops());
        final List<String> went = missing(before.desktops(), now.desktops());
        if (came.size() == 1 && went.size() == 1) {
            return Notes.IN_PLACE_OF.with(came.getFirst(), went.getFirst());
        }
        final List<NixChange> all = between(before, now);
        if (all.isEmpty()) {
            return Notes.NOTHING.text();
        }
        final StringBuilder out = new StringBuilder();
        for (final NixChange one : all.subList(0, Math.min(MOST_SHORT, all.size()))) {
            final String name = name(one.what());
            if (one.how() == How.CHANGED) {
                out.append(out.isEmpty() ? "" : ", ").append(name);
            } else {
                out.append(out.isEmpty() ? "" : " ").append(one.how().mark()).append(name);
            }
        }
        return Text.literal(all.size() > MOST_SHORT ? out + " ..." : out.toString());
    }

    /* What a change is of, without the option it stands under and with only the version it has now. */
    private static String name(final String what) {
        final int arrow = what.indexOf(" -> ");
        final String now = arrow < 0 ? what : what.substring(0, what.indexOf(' ')) + " " + what.substring(arrow + 4);
        final String bare = now.contains(" ") && arrow < 0 ? now.substring(0, now.indexOf(' ')) : now;
        return bare.startsWith(NixOptions.DESKTOP) ? bare.substring(NixOptions.DESKTOP.length())
                : bare.startsWith(NixOptions.SERVICES) ? bare.substring(NixOptions.SERVICES.length()) : bare;
    }

    private static void services(final NixGeneration before, final NixGeneration now, final List<NixChange> out) {
        for (final String desktop : missing(now.desktops(), before.desktops())) {
            out.add(new NixChange(How.CAME, NixOptions.DESKTOP + desktop, Text.EMPTY));
        }
        for (final String service : missing(now.services(), before.services())) {
            out.add(new NixChange(How.CAME, NixOptions.SERVICES + service, Notes.STARTED.text()));
        }
        if (now.whole() && now.ssh() && !before.ssh()) {
            out.add(new NixChange(How.CAME, "services.openssh", Notes.STARTED.text()));
        }
        if (now.whole() && now.cron() && !before.cron()) {
            out.add(new NixChange(How.CAME, "services.cron", Notes.STARTED.text()));
        }
    }

    private static void programs(final NixGeneration before, final NixGeneration now, final List<NixChange> out) {
        for (final NixGeneration.Held one : now.packages()) {
            final String was = before.versionOf(one.id());
            if (was == null && !named(now, one)) {
                out.add(new NixChange(How.CAME, (one.name() + " " + one.version()).strip(), Text.EMPTY));
            } else if (was != null && !was.isEmpty() && !one.version().isEmpty() && !was.equals(one.version())) {
                out.add(new NixChange(How.CHANGED, one.name() + " " + was + " -> " + one.version(),
                        service(now, one) ? Notes.RESTARTED.text() : Text.EMPTY));
            }
        }
    }

    private static void settings(final NixGeneration before, final NixGeneration now, final List<NixChange> out) {
        if (!now.hostName().isEmpty() && !before.hostName().isEmpty() && !now.hostName().equals(before.hostName())) {
            out.add(new NixChange(How.CHANGED, NixOptions.HOST_NAME,
                    Text.literal(before.hostName() + " -> " + now.hostName())));
        }
        final boolean was = Boolean.TRUE.equals(before.firewall());
        final boolean is = Boolean.TRUE.equals(now.firewall());
        final List<String> opened = missing(ports(now), ports(before));
        final List<String> closed = missing(ports(before), ports(now));
        if (was != is) {
            out.add(new NixChange(How.CHANGED, "networking.firewall",
                    (is ? Notes.TURNED_ON : Notes.TURNED_OFF).text()));
        } else if (is && !opened.isEmpty()) {
            out.add(new NixChange(How.CHANGED, "networking.firewall", Notes.OPENED.with(String.join(" ", opened))));
        } else if (is && !closed.isEmpty()) {
            out.add(new NixChange(How.CHANGED, "networking.firewall", Notes.CLOSED.with(String.join(" ", closed))));
        }
        if (now.groups() != null && !now.groups().equals(before.groups())) {
            out.add(new NixChange(How.CHANGED, "users.users", now.groups().isEmpty() ? Notes.NO_GROUP.text()
                    : Notes.IN_GROUPS.with(String.join(" ", now.groups()))));
        }
        for (final NixConfig.Container one : now.containers()) {
            if (!before.containers().contains(one)) {
                out.add(new NixChange(How.CAME, NixOptions.CONTAINERS + one.name(), Notes.STARTED.text()));
            }
        }
    }

    private static void gone(final NixGeneration before, final NixGeneration now, final List<NixChange> out) {
        for (final String desktop : missing(before.desktops(), now.desktops())) {
            out.add(new NixChange(How.WENT, NixOptions.DESKTOP + desktop, Text.EMPTY));
        }
        for (final String service : missing(before.services(), now.services())) {
            out.add(new NixChange(How.WENT, NixOptions.SERVICES + service, Notes.STOPPED.text()));
        }
        if (now.whole() && before.ssh() && !now.ssh()) {
            out.add(new NixChange(How.WENT, "services.openssh", Notes.STOPPED.text()));
        }
        if (now.whole() && before.cron() && !now.cron()) {
            out.add(new NixChange(How.WENT, "services.cron", Notes.STOPPED.text()));
        }
        for (final NixGeneration.Held one : before.packages()) {
            if (now.versionOf(one.id()) == null && !named(before, one)) {
                out.add(new NixChange(How.WENT, (one.name() + " " + one.version()).strip(), Text.EMPTY));
            }
        }
    }

    /*
     * Whether a program is a generation's desktop or one of its services, which are told by their options: they are
     * the first of its programs, in that order.
     */
    private static boolean named(final NixGeneration in, final NixGeneration.Held one) {
        return in.whole() && in.packages().indexOf(one) < in.desktops().size() + in.services().size();
    }

    private static boolean service(final NixGeneration in, final NixGeneration.Held one) {
        return named(in, one) && in.packages().indexOf(one) >= in.desktops().size();
    }

    private static List<String> ports(final NixGeneration of) {
        final List<String> out = new ArrayList<>();
        of.tcp().forEach(port -> out.add(String.valueOf(port)));
        of.udp().forEach(port -> out.add(port + "/udp"));
        return out;
    }

    private static List<String> missing(final List<String> from, final List<String> in) {
        return from.stream().filter(one -> !in.contains(one)).toList();
    }

    /** What is said of a change. */
    @TextHolder
    static final class Notes {

        static final TextKey STARTED = TextKey.of("jsc.nix.change.started", "started");
        static final TextKey STOPPED = TextKey.of("jsc.nix.change.stopped", "stopped");
        static final TextKey RESTARTED = TextKey.of("jsc.nix.change.restarted", "restarted");
        static final TextKey OPENED = TextKey.of("jsc.nix.change.opened", "%s opened");
        static final TextKey CLOSED = TextKey.of("jsc.nix.change.closed", "%s closed");
        static final TextKey TURNED_ON = TextKey.of("jsc.nix.change.turned_on", "on");
        static final TextKey TURNED_OFF = TextKey.of("jsc.nix.change.turned_off", "off");
        static final TextKey IN_GROUPS = TextKey.of("jsc.nix.change.in_groups", "in %s");
        static final TextKey NO_GROUP = TextKey.of("jsc.nix.change.no_group", "in no group");
        static final TextKey FIRST = TextKey.of("jsc.nix.change.first", "the first one");
        static final TextKey IN_PLACE_OF = TextKey.of("jsc.nix.change.in_place_of", "%s in place of %s");
        static final TextKey NOTHING = TextKey.of("jsc.nix.change.nothing", "nothing");

        private Notes() {
        }
    }
}
