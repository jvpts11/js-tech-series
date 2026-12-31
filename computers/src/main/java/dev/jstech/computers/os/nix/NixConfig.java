/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What a machine is to be, as its configuration says once it is read whole and nothing in it is wrong
 * (computers/docs/design/nixos.md).
 *
 * @param hostName its name, empty when the configuration gives it none
 * @param desktops its desktops
 * @param services what runs in the background of its own programs
 * @param ssh      whether others of its network may sign in
 * @param cron     whether its crontab runs
 * @param firewall whether its firewall is on, or null when the configuration says nothing of it
 * @param tcp      the TCP ports open in it, in order
 * @param udp      the UDP ones
 * @param people   who uses it
 * @param programs its programs, besides what a desktop or a service brings
 * @param idle     the options it sets that set nothing here
 * @param settings how many options it sets
 */
public record NixConfig(String hostName, List<INixShelf.Entry> desktops, List<Service> services, boolean ssh,
                        boolean cron, @Nullable Boolean firewall, List<Integer> tcp, List<Integer> udp,
                        List<Person> people, List<INixShelf.Entry> programs, List<String> idle, int settings) {

    public NixConfig {
        desktops = List.copyOf(desktops);
        services = List.copyOf(services);
        tcp = List.copyOf(tcp);
        udp = List.copyOf(udp);
        people = List.copyOf(people);
        programs = List.copyOf(programs);
        idle = List.copyOf(idle);
    }

    /**
     * Something running in the background.
     *
     * @param databases  the databases it is to have, for one that keeps them
     * @param containers the containers it is to run, for harborer
     */
    public record Service(INixShelf.Entry entry, List<String> databases, List<Container> containers) {

        public Service {
            databases = List.copyOf(databases);
            containers = List.copyOf(containers);
        }
    }

    /** A container: its name, the image it is made of and the ports it answers at ({@code 80:8080}). */
    public record Container(String name, String image, List<String> ports) {

        public Container {
            ports = List.copyOf(ports);
        }
    }

    /** Somebody who uses the machine, and the groups they are in. */
    public record Person(String name, List<String> groups) {

        public Person {
            groups = List.copyOf(groups);
        }
    }
}
