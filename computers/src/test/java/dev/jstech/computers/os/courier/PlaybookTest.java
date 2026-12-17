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
import java.util.Map;
import org.junit.jupiter.api.Test;

class PlaybookTest {

    private static final String SITE = String.join("\n",
            "# the web servers",
            "- name: web servers",
            "  hosts: web",
            "  tasks:",
            "    - name: install webshop 2.1",
            "      install: harborer",
            "    - name: write the settings",
            "      file: /etc/shop.conf",
            "      content: \"port=80\"",
            "      notify: restart the shop",
            "  handlers:",
            "    - name: restart the shop",
            "- name: the rest",
            "  hosts: all",
            "  tasks:",
            "    - name: nothing");

    private static final String MACHINES = String.join("\n",
            "[web]", "web-1", "web-2", "", "[db]", "db-1 ; the database");

    @Test
    void parse_readsPlaysTasksAndHandlers() {
        final List<Playbook.Play> plays = Playbook.parse(SITE);
        assertEquals(2, plays.size());
        final Playbook.Play web = plays.getFirst();
        assertEquals("web servers", web.name());
        assertEquals("web", web.hosts());
        assertEquals(List.of("restart the shop"), web.handlers());
        assertEquals(new Playbook.Task("install webshop 2.1", Playbook.Action.INSTALL, "harborer", "", ""),
                web.tasks().get(0));
        assertEquals(new Playbook.Task("write the settings", Playbook.Action.FILE, "/etc/shop.conf", "port=80",
                "restart the shop"), web.tasks().get(1));
    }

    @Test
    void inventory_readsGroupsAndTheirMachines() {
        final Map<String, List<String>> groups = Playbook.inventory(MACHINES);
        assertEquals(List.of("web-1", "web-2"), groups.get("web"));
        assertEquals(List.of("db-1"), groups.get("db"));
    }

    @Test
    void hostsOf_namesAGroupAllOrOneMachine() {
        final Map<String, List<String>> groups = Playbook.inventory(MACHINES);
        assertEquals(List.of("web-1", "web-2"), Playbook.hostsOf("web", groups));
        assertEquals(List.of("web-1", "web-2", "db-1"), Playbook.hostsOf("all", groups));
        assertEquals(List.of("quarry-pc"), Playbook.hostsOf("quarry-pc", groups));
    }

    @Test
    void parse_leavesOutWhatItDoesNotKnow() {
        assertEquals(List.of(), Playbook.parse("just: words\nmore words"));
    }
}
