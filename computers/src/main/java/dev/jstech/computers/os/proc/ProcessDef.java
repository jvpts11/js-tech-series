/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;

/**
 * One of the background processes a system runs of its own: its init, its services and daemons, its kernel's threads
 * (computers/docs/design/operating-systems.md). What a task manager and a process list show of it, what it holds at
 * rest, and what ending it does.
 *
 * @param name        the name a task manager lists it by ({@code Desktop Window Manager}, {@code NetworkManager})
 * @param image       the file it runs from, as Details, {@code ps} and {@code top} list it ({@code dwm.exe})
 * @param user        the account it runs as ({@code SYSTEM}, {@code root}, or {@link #PLAYER} for the player's own)
 * @param description what it is, as Details describes it
 * @param group       where Frames' Processes page lists it
 * @param parent      the image of the process it runs under, empty for one under the first process
 * @param memMb       what it holds at rest, in megabytes
 * @param cpuPermille its share of one processor at rest, in thousandths
 * @param nice        its scheduling priority as a Unix shows it, 0 for the usual, below for more favoured
 * @param role        what ending it does to the system
 */
public record ProcessDef(String name, String image, String user, String description, Group group, String parent,
                         int memMb, int cpuPermille, int nice, Role role) {

    /** The account that stands for whoever sits at the machine. */
    public static final String PLAYER = "player";

    public ProcessDef {
        name = name == null ? "" : name;
        image = image == null ? "" : image;
        user = user == null ? "" : user;
        description = description == null ? "" : description;
        parent = parent == null ? "" : parent;
        memMb = Math.max(0, memMb);
        cpuPermille = Math.max(0, Math.min(1_000, cpuPermille));
    }

    /** Where Frames' Processes page groups a process. */
    public enum Group implements IStableId {
        /** A program the player opened, with a window. */
        APPS(0),
        /** A program or service running behind the windows. */
        BACKGROUND(1),
        /** The system's own: what it is made of. */
        SYSTEM(2);

        private static final StableIds<Group> IDS = StableIds.of(Group.class);

        private final int id;

        Group(final int id) {
            this.id = id;
        }

        /** The group that declares {@code id}; one none declares reads as background. */
        public static Group byId(final int id) {
            return IDS.byId(id, BACKGROUND);
        }

        @Override
        public int id() {
            return id;
        }
    }

    /** What ending a process does. */
    public enum Role implements IStableId {
        /** Nothing beyond the process ending. */
        NONE(0),
        /** The system cannot go on without it: Frames asks first and then falls on its crash page, a Unix panics. */
        CRITICAL(1),
        /** The desktop's shell: the taskbar and the icons go with it until it is run again. */
        SHELL(2),
        /** It keeps the network up: the network goes down with it, until it is started again or its init does. */
        NETWORK(3);

        private static final StableIds<Role> IDS = StableIds.of(Role.class);

        private final int id;

        Role(final int id) {
            this.id = id;
        }

        /** The role that declares {@code id}; one none declares reads as none. */
        public static Role byId(final int id) {
            return IDS.byId(id, NONE);
        }

        @Override
        public int id() {
            return id;
        }
    }
}
