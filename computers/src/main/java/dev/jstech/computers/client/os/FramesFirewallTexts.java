/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of the Frames Firewall with Advanced Security window. */
@TextHolder
final class FramesFirewallTexts {

    static final TextKey TITLE = TextKey.of("jsc.firewall.title", "Frames Firewall with Advanced Security");
    static final TextKey FILE = TextKey.of("jsc.firewall.menu.file", "File");
    static final TextKey ACTION = TextKey.of("jsc.firewall.menu.action", "Action");
    static final TextKey VIEW = TextKey.of("jsc.firewall.menu.view", "View");
    static final TextKey HELP = TextKey.of("jsc.firewall.menu.help", "Help");
    static final TextKey LOCAL = TextKey.of("jsc.firewall.local", "Local Computer");
    static final TextKey INBOUND = TextKey.of("jsc.firewall.inbound", "Inbound Rules");
    static final TextKey OUTBOUND = TextKey.of("jsc.firewall.outbound", "Outbound Rules");
    static final TextKey MONITORING = TextKey.of("jsc.firewall.monitoring", "Monitoring");
    static final TextKey NAME = TextKey.of("jsc.firewall.name", "NAME");
    static final TextKey PROFILE = TextKey.of("jsc.firewall.profile", "PROFILE");
    static final TextKey ON = TextKey.of("jsc.firewall.on", "ON");
    static final TextKey ACTION_COLUMN = TextKey.of("jsc.firewall.action_column", "ACTION");
    static final TextKey PORT = TextKey.of("jsc.firewall.port", "PORT");
    static final TextKey ACTIONS = TextKey.of("jsc.firewall.actions", "Actions");
    static final TextKey NEW_RULE = TextKey.of("jsc.firewall.new_rule", "New Rule...");
    static final TextKey FILTER_PROFILE = TextKey.of("jsc.firewall.filter_profile", "Filter by Profile");
    static final TextKey FILTER_PROFILE_ON = TextKey.of("jsc.firewall.filter_profile_on", "Profile: %s");
    static final TextKey FILTER_STATE = TextKey.of("jsc.firewall.filter_state", "Filter by State");
    static final TextKey FILTER_STATE_ON = TextKey.of("jsc.firewall.filter_state_on", "State: %s");
    static final TextKey ENABLED_ONLY = TextKey.of("jsc.firewall.enabled_only", "Enabled");
    static final TextKey DISABLED_ONLY = TextKey.of("jsc.firewall.disabled_only", "Disabled");
    static final TextKey REFRESH = TextKey.of("jsc.firewall.refresh", "Refresh");
    static final TextKey HELP_LINK = TextKey.of("jsc.firewall.help", "Help");
    static final TextKey DISABLE = TextKey.of("jsc.firewall.disable", "Disable Rule");
    static final TextKey ENABLE = TextKey.of("jsc.firewall.enable", "Enable Rule");
    static final TextKey DELETE = TextKey.of("jsc.firewall.delete", "Delete");
    static final TextKey PROPERTIES = TextKey.of("jsc.firewall.properties", "Properties");
    static final TextKey ALL = TextKey.of("jsc.firewall.all", "All");
    static final TextKey PRIVATE = TextKey.of("jsc.firewall.private", "Private");
    static final TextKey PUBLIC = TextKey.of("jsc.firewall.public", "Public");
    static final TextKey YES = TextKey.of("jsc.firewall.yes", "Yes");
    static final TextKey NO = TextKey.of("jsc.firewall.no", "No");
    static final TextKey ALLOW = TextKey.of("jsc.firewall.allow", "Allow");
    static final TextKey BLOCK = TextKey.of("jsc.firewall.block", "Block");
    static final TextKey ANY = TextKey.of("jsc.firewall.any", "Any");
    static final TextKey NO_RULES = TextKey.of("jsc.firewall.no_rules", "There are no rules here yet.");
    static final TextKey STATE = TextKey.of("jsc.firewall.state", "Firewall state: %s");
    static final TextKey STATE_ON = TextKey.of("jsc.firewall.state_on", "On");
    static final TextKey STATE_OFF = TextKey.of("jsc.firewall.state_off", "Off");
    static final TextKey IN_POLICY = TextKey.of("jsc.firewall.in_policy",
            "Inbound connections that do not match a rule: %s");
    static final TextKey OUT_POLICY = TextKey.of("jsc.firewall.out_policy",
            "Outbound connections that do not match a rule: %s");
    static final TextKey ALLOWED = TextKey.of("jsc.firewall.allowed", "Allowed");
    static final TextKey BLOCKED = TextKey.of("jsc.firewall.blocked", "Blocked");
    static final TextKey ACTIVE = TextKey.of("jsc.firewall.active", "Active rules: %s inbound, %s outbound");
    static final TextKey TURN_OFF = TextKey.of("jsc.firewall.turn_off", "Turn Firewall Off");
    static final TextKey TURN_ON = TextKey.of("jsc.firewall.turn_on", "Turn Firewall On");
    static final TextKey BLOCK_INBOUND = TextKey.of("jsc.firewall.block_inbound", "Block Inbound");
    static final TextKey ALLOW_INBOUND = TextKey.of("jsc.firewall.allow_inbound", "Allow Inbound");
    static final TextKey NEW_INBOUND = TextKey.of("jsc.firewall.new_inbound", "New Inbound Rule");
    static final TextKey NEW_OUTBOUND = TextKey.of("jsc.firewall.new_outbound", "New Outbound Rule");
    static final TextKey RULE_PROPERTIES = TextKey.of("jsc.firewall.rule_properties", "%s Properties");
    static final TextKey RULE_NAME = TextKey.of("jsc.firewall.rule_name", "Name:");
    static final TextKey RULE_PORT = TextKey.of("jsc.firewall.rule_port", "Port:");
    static final TextKey RULE_PROTOCOL = TextKey.of("jsc.firewall.rule_protocol", "Protocol:");
    static final TextKey RULE_ACTION = TextKey.of("jsc.firewall.rule_action", "Action:");
    static final TextKey RULE_PROFILE = TextKey.of("jsc.firewall.rule_profile", "Profile:");
    static final TextKey ANY_PORT = TextKey.of("jsc.firewall.any_port", "Any port");
    static final TextKey ENABLED = TextKey.of("jsc.firewall.enabled", "Enabled");
    static final TextKey OK = TextKey.of("jsc.firewall.ok", "OK");
    static final TextKey CANCEL = TextKey.of("jsc.firewall.cancel", "Cancel");

    private FramesFirewallTexts() {
    }
}
