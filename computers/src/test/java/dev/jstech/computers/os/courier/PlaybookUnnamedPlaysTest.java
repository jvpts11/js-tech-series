/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.courier;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Plays that do not start with a name, as many playbooks are written. */
class PlaybookUnnamedPlaysTest {

    private static final String TWO_PLAYS = String.join("\n",
            "- name: web servers",
            "  hosts: web",
            "  tasks:",
            "    - name: install the shop",
            "      install: harborer",
            "- hosts: db",
            "  tasks:",
            "    - name: write the settings",
            "      file: /etc/db.conf",
            "      content: \"port=5432\"");

    @Test
    void parse_aPlayStartedByItsHostsIsOneOfItsOwn() {
        final List<Playbook.Play> plays = Playbook.parse(TWO_PLAYS);

        assertEquals(2, plays.size());
        assertEquals("web", plays.get(0).hosts());
        assertEquals(1, plays.get(0).tasks().size());
        assertEquals("db", plays.get(1).hosts());
        assertEquals("/etc/db.conf", plays.get(1).tasks().getFirst().target());
    }

    @Test
    void parse_aPlayNamedAfterItsHostsKeepsBoth() {
        final List<Playbook.Play> plays = Playbook.parse("- hosts: all\n  name: everyone\n  tasks:\n"
                + "    - name: install the shop\n      install: harborer");

        assertEquals(1, plays.size());
        assertEquals("everyone", plays.getFirst().name());
        assertEquals("all", plays.getFirst().hosts());
    }
}
