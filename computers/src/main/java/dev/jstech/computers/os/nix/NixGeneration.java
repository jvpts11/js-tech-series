/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;

/**
 * One generation of a NixOS machine (computers/docs/design/nixos.md): everything its configuration made it when it was
 * built, so that starting it again makes the machine that once more. It is kept as a small file of its own on the
 * machine's disk, one thing on a line; one written before generations kept more than their programs reads as those.
 *
 * @param number   which one it is, from 1
 * @param day      the world day it was built on
 * @param minute   and the minute of that day
 * @param hostName the machine's name, empty when it says nothing of it
 * @param packages the programs of it, each with its version
 * @param services what runs in the background of them, by the names the configuration has for them
 * @param desktops its desktops, by theirs
 * @param ssh      whether others may sign in
 * @param cron     whether the crontab runs
 * @param firewall whether the firewall is on, or null when it says nothing of it
 * @param tcp      the TCP ports open in it
 * @param udp      the UDP ones
 * @param groups   the groups the machine's account is in, or null when it says nothing of them
 * @param containers what harborer runs
 * @param whole    whether it was built from a configuration, so what it does not name is not there
 */
public record NixGeneration(int number, long day, int minute, String hostName, List<Held> packages,
                            List<String> services, List<String> desktops, boolean ssh, boolean cron,
                            @Nullable Boolean firewall, List<Integer> tcp, List<Integer> udp,
                            @Nullable List<String> groups, List<NixConfig.Container> containers, boolean whole) {

    private static final String BUILT = "built";
    private static final String TIME = "time";
    private static final String HOST = "host";
    private static final String PACKAGES = "packages";
    private static final String VERSIONS = "versions";
    private static final String SERVICES = "services";
    private static final String DESKTOPS = "desktops";
    private static final String SSH = "sshd";
    private static final String CRON = "cron";
    private static final String FIREWALL = "firewall";
    private static final String TCP = "tcp";
    private static final String UDP = "udp";
    private static final String GROUPS = "groups";
    private static final String CONTAINER = "container.";
    private static final String ON = "on";
    private static final String OFF = "off";
    /* What a generation written before versions were kept has for one. */
    private static final String NO_VERSION = "-";
    private static final int MINUTES = 60;

    public NixGeneration {
        packages = List.copyOf(packages);
        services = List.copyOf(services);
        desktops = List.copyOf(desktops);
        tcp = List.copyOf(tcp);
        udp = List.copyOf(udp);
        groups = groups == null ? null : List.copyOf(groups);
        containers = List.copyOf(containers);
    }

    /** A program of a generation: its id and the version it was built with, empty when that was not kept. */
    public record Held(String id, String version) {

        /** What a package is called: its id without whose it is. */
        public String name() {
            return id.substring(id.indexOf(':') + 1);
        }
    }

    /** What the machine would be, built from that configuration now. */
    public static NixGeneration of(final NixConfig config, final int number, final long day, final int minute) {
        final Map<String, Held> packages = new LinkedHashMap<>();
        config.desktops().forEach(entry -> packages.put(entry.id(), new Held(entry.id(), entry.version())));
        config.services().forEach(service -> packages.put(service.entry().id(),
                new Held(service.entry().id(), service.entry().version())));
        config.programs().forEach(entry -> packages.putIfAbsent(entry.id(), new Held(entry.id(), entry.version())));
        final List<NixConfig.Container> containers = new ArrayList<>();
        config.services().forEach(service -> containers.addAll(service.containers()));
        return new NixGeneration(number, day, minute, config.hostName(), List.copyOf(packages.values()),
                config.services().stream().map(service -> service.entry().name()).toList(),
                config.desktops().stream().map(INixShelf.Entry::name).toList(), config.ssh(), config.cron(),
                config.firewall(), config.tcp(), config.udp(),
                config.people().isEmpty() ? null : config.people().getFirst().groups(), containers, true);
    }

    /** A generation read back from its file and the number the file's name gives it. */
    public static NixGeneration read(final int number, final String text) {
        final Map<String, String> lines = new LinkedHashMap<>();
        for (final String line : text.split("\n")) {
            final int equals = line.indexOf('=');
            if (equals > 0) {
                lines.put(line.substring(0, equals), line.substring(equals + 1).strip());
            }
        }
        final List<String> ids = words(lines.get(PACKAGES));
        final List<String> versions = words(lines.get(VERSIONS));
        final List<Held> packages = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            packages.add(new Held(ids.get(i),
                    i < versions.size() && !versions.get(i).equals(NO_VERSION) ? versions.get(i) : ""));
        }
        final List<NixConfig.Container> containers = new ArrayList<>();
        lines.forEach((key, says) -> {
            final List<String> parts = words(says);
            if (key.startsWith(CONTAINER) && !parts.isEmpty()) {
                containers.add(new NixConfig.Container(key.substring(CONTAINER.length()), parts.getFirst(),
                        parts.subList(1, parts.size())));
            }
        });
        final String firewall = lines.get(FIREWALL);
        return new NixGeneration(number, whole(lines.get(BUILT)), (int) whole(lines.get(TIME)),
                lines.getOrDefault(HOST, ""), packages, words(lines.get(SERVICES)), words(lines.get(DESKTOPS)),
                ON.equals(lines.get(SSH)), ON.equals(lines.get(CRON)),
                firewall == null ? null : Boolean.valueOf(ON.equals(firewall)), numbers(lines.get(TCP)),
                numbers(lines.get(UDP)), lines.containsKey(GROUPS) ? words(lines.get(GROUPS)) : null, containers,
                lines.containsKey(SSH));
    }

    /** The file it is kept as. */
    public String text() {
        final StringBuilder out = new StringBuilder();
        line(out, BUILT, Long.toString(day));
        line(out, TIME, Integer.toString(minute));
        line(out, PACKAGES, packages.stream().map(Held::id).collect(Collectors.joining(" ")));
        line(out, VERSIONS, packages.stream().map(one -> one.version().isEmpty() ? NO_VERSION : one.version())
                .collect(Collectors.joining(" ")));
        if (whole) {
            line(out, HOST, hostName);
            line(out, SERVICES, String.join(" ", services));
            line(out, DESKTOPS, String.join(" ", desktops));
            line(out, SSH, ssh ? ON : OFF);
            line(out, CRON, cron ? ON : OFF);
            if (firewall != null) {
                line(out, FIREWALL, firewall ? ON : OFF);
                line(out, TCP, joined(tcp));
                line(out, UDP, joined(udp));
            }
            if (groups != null) {
                line(out, GROUPS, String.join(" ", groups));
            }
            containers.forEach(one -> line(out, CONTAINER + one.name(),
                    (one.image() + " " + String.join(" ", one.ports())).strip()));
        }
        return out.toString();
    }

    /** The programs of it, by id. */
    public List<String> ids() {
        return packages.stream().map(Held::id).toList();
    }

    /** The version of that program it was built with, or null when it is none of its. */
    @Nullable
    String versionOf(final String id) {
        for (final Held one : packages) {
            if (one.id().equals(id)) {
                return one.version();
            }
        }
        return null;
    }

    /** When it was built, as the list of generations writes it: {@code Day 291, 14:20}. */
    public String when() {
        return "Day " + day + ", " + two(minute / MINUTES) + ":" + two(minute % MINUTES);
    }

    private static String two(final int number) {
        return number < 10 ? "0" + number : Integer.toString(number);
    }

    private static void line(final StringBuilder out, final String key, final String says) {
        out.append(key).append('=').append(says).append('\n');
    }

    private static String joined(final List<Integer> numbers) {
        return numbers.stream().map(String::valueOf).collect(Collectors.joining(" "));
    }

    private static List<String> words(@Nullable final String says) {
        return says == null || says.isBlank() ? List.of() : List.of(says.strip().split(" +"));
    }

    private static List<Integer> numbers(@Nullable final String says) {
        return words(says).stream().filter(word -> word.matches("[0-9]{1,5}")).map(Integer::valueOf).toList();
    }

    private static long whole(@Nullable final String says) {
        return says != null && says.matches("[0-9]{1,18}") ? Long.parseLong(says) : 0L;
    }
}
