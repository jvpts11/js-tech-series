/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the two windows a Frames server opens on say: Manage Your Server, and Initial Configuration Tasks. */
@TextHolder
final class ServerTasksTexts {

    static final TextKey WAITING = TextKey.of("jsc.server_tasks.waiting", "Reading how this server is set...");

    // Manage Your Server.
    static final TextKey MANAGE = TextKey.of("jsc.server_tasks.manage", "Manage Your Server");
    static final TextKey SERVER = TextKey.of("jsc.server_tasks.server", "Server:  %s");
    static final TextKey ROLES = TextKey.of("jsc.server_tasks.roles", "Managing Your Server Roles");
    static final TextKey ROLES_ABOUT = TextKey.of("jsc.server_tasks.roles_about",
            "Use these tools to add or take away roles and to look after what this server does each day.");
    static final TextKey ADD_ROLE = TextKey.of("jsc.server_tasks.add_role", "Add or remove a role");
    static final TextKey HAS_ROLES = TextKey.of("jsc.server_tasks.has_roles",
            "This server has been given these roles:");
    static final TextKey NO_ROLES = TextKey.of("jsc.server_tasks.no_roles",
            "This server has been given no role yet. Install a program that serves others, share a folder, or put a"
                    + " program of yours in as a service with sc, and it is listed here.");
    static final TextKey MANAGE_SERVER = TextKey.of("jsc.server_tasks.manage_server", "Manage this server");
    static final TextKey MANAGE_MIRROR = TextKey.of("jsc.server_tasks.manage_mirror", "Manage this mirror");
    static final TextKey MANAGE_SITE = TextKey.of("jsc.server_tasks.manage_site", "Manage this site");
    static final TextKey NEXT_STEPS = TextKey.of("jsc.server_tasks.next_steps", "Next steps");
    static final TextKey TOOLS = TextKey.of("jsc.server_tasks.tools", "Tools and Updates");
    static final TextKey ADMINISTRATIVE = TextKey.of("jsc.server_tasks.administrative", "Administrative Tools");
    static final TextKey MORE_TOOLS = TextKey.of("jsc.server_tasks.more_tools", "More Tools");
    static final TextKey FRAMES_UPDATE = TextKey.of("jsc.server_tasks.frames_update", "Frames Update");
    static final TextKey NAME_AND_DOMAIN = TextKey.of("jsc.server_tasks.name_and_domain", "Name and Domain");
    static final TextKey SECURITY = TextKey.of("jsc.server_tasks.security", "Security");
    static final TextKey SEE_ALSO = TextKey.of("jsc.server_tasks.see_also", "See Also");
    static final TextKey HELP = TextKey.of("jsc.server_tasks.help", "Help and Support");
    static final TextKey DEPLOYMENT = TextKey.of("jsc.server_tasks.deployment", "Deployment Kit");
    static final TextKey COMMON = TextKey.of("jsc.server_tasks.common", "Common Tasks");
    static final TextKey NOT_AGAIN = TextKey.of("jsc.server_tasks.not_again", "Don't show this page when I log on");

    // Initial Configuration Tasks.
    static final TextKey INITIAL = TextKey.of("jsc.server_tasks.initial", "Initial Configuration Tasks");
    static final TextKey GET_READY = TextKey.of("jsc.server_tasks.get_ready", "Do these to get the server ready");
    static final TextKey WHAT_IT_IS = TextKey.of("jsc.server_tasks.what_it_is", "Say what this computer is");
    static final TextKey SET_TIME = TextKey.of("jsc.server_tasks.set_time", "Set the time zone");
    static final TextKey TIME = TextKey.of("jsc.server_tasks.time", "%s, %s");
    static final TextKey SET_NETWORK = TextKey.of("jsc.server_tasks.set_network", "Configure networking");
    static final TextKey GIVEN = TextKey.of("jsc.server_tasks.given", "%s, given by DHCP");
    static final TextKey FIXED = TextKey.of("jsc.server_tasks.fixed", "%s, set by hand");
    static final TextKey NO_NETWORK = TextKey.of("jsc.server_tasks.no_network", "On no network");
    static final TextKey SET_NAME = TextKey.of("jsc.server_tasks.set_name", "Provide computer name");
    static final TextKey IN_DOMAIN = TextKey.of("jsc.server_tasks.in_domain", "%s, in %s");
    static final TextKey UP_TO_DATE = TextKey.of("jsc.server_tasks.up_to_date", "Keep it up to date");
    static final TextKey SET_UPDATES = TextKey.of("jsc.server_tasks.set_updates", "Turn on updates");
    static final TextKey FROM = TextKey.of("jsc.server_tasks.from", "From %s");
    static final TextKey NO_MIRROR = TextKey.of("jsc.server_tasks.no_mirror", "No Mirror answers");
    static final TextKey DO_SOMETHING = TextKey.of("jsc.server_tasks.do_something", "Make it do something");
    static final TextKey SET_ROLES = TextKey.of("jsc.server_tasks.set_roles", "Add roles");
    static final TextKey NONE = TextKey.of("jsc.server_tasks.none", "None");
    static final TextKey SET_REMOTE = TextKey.of("jsc.server_tasks.set_remote", "Enable Remote Desktop");
    static final TextKey ON = TextKey.of("jsc.server_tasks.on", "On");
    static final TextKey OFF = TextKey.of("jsc.server_tasks.off", "Off");
    static final TextKey SET_FIREWALL = TextKey.of("jsc.server_tasks.set_firewall", "Configure the firewall");
    static final CountText ON_WITH_RULES = new CountText(
            TextKey.of("jsc.server_tasks.on_with_rule", "On, one rule"),
            TextKey.of("jsc.server_tasks.on_with_rules", "On, %s rules"));
    static final TextKey NOT_AT_LOGON = TextKey.of("jsc.server_tasks.not_at_logon",
            "Do not show this window at logon");
    static final TextKey CLOSE = TextKey.of("jsc.server_tasks.close", "Close");

    private ServerTasksTexts() {
    }
}
