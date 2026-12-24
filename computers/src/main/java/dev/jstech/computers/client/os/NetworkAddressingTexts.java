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

/** The words of the Network Manager's Addressing tab, kept apart from its drawing so a server can read them. */
@TextHolder
final class NetworkAddressingTexts {

    static final TextKey TAB = TextKey.of("jsc.addressing.tab", "Addressing");
    static final TextKey ADDRESSES = TextKey.of("jsc.addressing.addresses", "Addresses");
    static final TextKey DNS = TextKey.of("jsc.addressing.dns", "DNS");
    static final TextKey THIS_NETWORK = TextKey.of("jsc.addressing.this_network", "This network");
    static final TextKey DOMAINS = TextKey.of("jsc.addressing.domains", "Domains");
    static final TextKey PUBLIC = TextKey.of("jsc.addressing.public", "Public IPv4");
    static final TextKey PUBLIC_NONE = TextKey.of("jsc.addressing.public_none", "none: no WAN Gateway yet");
    static final TextKey GATEWAYS = TextKey.of("jsc.addressing.gateways", "%s, shared by %s gateways (CARP)");
    static final TextKey IPV6 = TextKey.of("jsc.addressing.ipv6", "IPv6");
    static final TextKey INSIDE = TextKey.of("jsc.addressing.inside", "Inside");
    static final TextKey COMPUTERS = TextKey.of("jsc.addressing.computers", "Computers on this network");
    static final TextKey COMPUTERS_FIRST = TextKey.of("jsc.addressing.computers_first",
            "Computers on this network: the first %s of %s");
    static final TextKey NAME = TextKey.of("jsc.addressing.name", "NAME");
    static final TextKey HOSTNAME = TextKey.of("jsc.addressing.hostname", "HOSTNAME");
    static final TextKey IPV4 = TextKey.of("jsc.addressing.ipv4", "IPV4");
    static final TextKey IPV6_COLUMN = TextKey.of("jsc.addressing.ipv6_column", "IPV6");
    static final TextKey HOW = TextKey.of("jsc.addressing.how", "HOW");
    static final TextKey FIXED = TextKey.of("jsc.addressing.fixed", "fixed");
    static final TextKey DHCP = TextKey.of("jsc.addressing.dhcp", "DHCP");
    static final TextKey FIX = TextKey.of("jsc.addressing.fix", "Fix address");
    static final TextKey RELEASE = TextKey.of("jsc.addressing.release", "Release");
    static final TextKey RENAME = TextKey.of("jsc.addressing.rename", "Rename...");
    static final TextKey OK = TextKey.of("jsc.addressing.ok", "OK");
    static final TextKey CANCEL = TextKey.of("jsc.addressing.cancel", "Cancel");
    static final TextKey HINT = TextKey.of("jsc.addressing.hint",
            "The name is the one the player gave, for people, and may repeat; the hostname is the computer's name on "
                    + "the network, in the DNS by itself, and must be unique here.");
    static final TextKey ZONES = TextKey.of("jsc.addressing.zones", "Zones");
    static final TextKey AUTOMATIC = TextKey.of("jsc.addressing.automatic", "automatic: each computer, by itself");
    static final TextKey OWN = TextKey.of("jsc.addressing.own", "own domain");
    static final TextKey OWN_EVERY = TextKey.of("jsc.addressing.own_every", "own domain, each computer too");
    static final TextKey ADD_DOMAIN = TextKey.of("jsc.addressing.add_domain", "Add domain...");
    static final TextKey REMOVE = TextKey.of("jsc.addressing.remove", "Remove");
    static final TextKey EVERY = TextKey.of("jsc.addressing.every", "Name every computer under this domain too");
    static final TextKey DUPLICATE = TextKey.of("jsc.addressing.duplicate",
            "A duplicate name exists on the network: %s");
    static final TextKey DOMAIN_CONFLICT = TextKey.of("jsc.addressing.domain_conflict",
            "domain conflict with network %s");
    static final TextKey NAME_CONFLICT = TextKey.of("jsc.addressing.name_conflict", "NAME CONFLICT");
    static final TextKey NAMES_IN = TextKey.of("jsc.addressing.names_in", "Names in %s");
    static final TextKey TYPE = TextKey.of("jsc.addressing.type", "TYPE");
    static final TextKey POINTS_TO = TextKey.of("jsc.addressing.points_to", "POINTS TO");
    static final TextKey ADD_NAME = TextKey.of("jsc.addressing.add_name", "Add name...");
    static final TextKey EACH_NAME = TextKey.of("jsc.addressing.each_name", "each computer's name");
    static final TextKey AUTO = TextKey.of("jsc.addressing.auto", "auto");
    static final TextKey ITS_ADDRESS = TextKey.of("jsc.addressing.its_address", "its own address");
    static final TextKey PICK_DOMAIN = TextKey.of("jsc.addressing.pick_domain",
            "Pick one of the network's own domains to see and set the names in it.");
    // The Port forwarding page.
    static final TextKey PORTS = TextKey.of("jsc.addressing.ports", "Port forwarding");
    static final TextKey THE_GATEWAY = TextKey.of("jsc.addressing.the_gateway", "The gateway: %s");
    static final TextKey NO_GATEWAY = TextKey.of("jsc.addressing.no_gateway", "The gateway: none up");
    static final TextKey FEDERATION_ADDRESS = TextKey.of("jsc.addressing.federation_address",
            "Address in the federation");
    static final TextKey IPV6_GLOBAL = TextKey.of("jsc.addressing.ipv6_global", "IPv6 (global, no translation)");
    static final TextKey FEDERATED = TextKey.of("jsc.addressing.federated", "Federated networks");
    static final TextKey NONE_YET = TextKey.of("jsc.addressing.none_yet", "none yet");
    static final TextKey RULES_HEADING = TextKey.of("jsc.addressing.rules_heading",
            "Port forwarding: what the other networks may reach (IPv4)");
    static final TextKey OUTSIDE = TextKey.of("jsc.addressing.outside", "OUTSIDE");
    static final TextKey PROTOCOL = TextKey.of("jsc.addressing.protocol", "PROTOCOL");
    static final TextKey INSIDE_COLUMN = TextKey.of("jsc.addressing.inside_column", "INSIDE");
    static final TextKey ON = TextKey.of("jsc.addressing.on", "ON");
    static final TextKey YES = TextKey.of("jsc.addressing.yes", "yes");
    static final TextKey NO = TextKey.of("jsc.addressing.no", "no");
    static final TextKey NO_RULES = TextKey.of("jsc.addressing.no_rules",
            "No rule yet: the other networks reach none of these computers over IPv4.");
    static final TextKey ADD_RULE = TextKey.of("jsc.addressing.add_rule", "Add rule...");
    static final TextKey EDIT_RULE = TextKey.of("jsc.addressing.edit_rule", "Edit...");
    static final TextKey RULE_NAME = TextKey.of("jsc.addressing.rule_name", "Name");
    static final TextKey OUTSIDE_PORT = TextKey.of("jsc.addressing.outside_port", "Outside port");
    static final TextKey INSIDE_HOST = TextKey.of("jsc.addressing.inside_host", "Inside: hostname");
    static final TextKey INSIDE_PORT = TextKey.of("jsc.addressing.inside_port", "Its port");
    static final TextKey RULE_ON = TextKey.of("jsc.addressing.rule_on", "In force");
    static final TextKey PORTS_NOTE = TextKey.of("jsc.addressing.ports_note",
            "Inside, the network's IPv4 addresses are its own; the gateway translates them on the way out (NAT), so a"
                    + " server is only reached from outside through a rule here. IPv6 addresses are global: the"
                    + " computers' own firewalls decide.");
    // The Certificates page.
    static final TextKey CERTIFICATES = TextKey.of("jsc.addressing.certificates", "Certificates");
    static final TextKey AUTHORITY_HEADING = TextKey.of("jsc.addressing.authority_heading",
            "This network's certificate authority");
    static final TextKey AUTHORITY_NAME = TextKey.of("jsc.addressing.authority_name", "Name");
    static final TextKey RUNS_ON = TextKey.of("jsc.addressing.runs_on", "Runs on");
    static final TextKey TRUSTED_BY = TextKey.of("jsc.addressing.trusted_by", "Trusted by");
    static final TextKey TRUSTED_VALUE = TextKey.of("jsc.addressing.trusted_value",
            "every computer of this network; others add it");
    static final TextKey NO_AUTHORITY = TextKey.of("jsc.addressing.no_authority_yet",
            "This network runs no certificate authority yet.");
    static final TextKey NO_AUTHORITY_HOW = TextKey.of("jsc.addressing.no_authority_how",
            "Set one up on a server, and it issues certificates for the names the network's servers answer to.");
    static final TextKey EXPORT = TextKey.of("jsc.addressing.export", "Export root certificate");
    static final TextKey SET_UP = TextKey.of("jsc.addressing.set_up", "Set up a certificate authority...");
    static final TextKey CERTS_HEADING = TextKey.of("jsc.addressing.certs_heading", "Certificates issued");
    static final TextKey FOR_COLUMN = TextKey.of("jsc.addressing.for_column", "FOR");
    static final TextKey ISSUED = TextKey.of("jsc.addressing.issued", "ISSUED");
    static final TextKey EXPIRES = TextKey.of("jsc.addressing.expires", "EXPIRES");
    static final TextKey STATE = TextKey.of("jsc.addressing.state", "STATE");
    static final TextKey DAY = TextKey.of("jsc.addressing.day", "Day %s");
    static final TextKey NEVER = TextKey.of("jsc.addressing.never", "never");
    static final TextKey VALID = TextKey.of("jsc.addressing.valid", "valid");
    static final TextKey EXPIRED = TextKey.of("jsc.addressing.expired", "expired");
    static final TextKey REVOKED = TextKey.of("jsc.addressing.revoked", "revoked");
    static final TextKey NO_CERTS = TextKey.of("jsc.addressing.no_certs", "No certificate issued yet.");
    static final TextKey ISSUE_MORE = TextKey.of("jsc.addressing.issue_more", "Issue...");
    static final TextKey RENEW = TextKey.of("jsc.addressing.renew", "Renew");
    static final TextKey REVOKE = TextKey.of("jsc.addressing.revoke", "Revoke");
    static final TextKey CERTS_NOTE = TextKey.of("jsc.addressing.certs_note", "A browser shows the padlock for a"
            + " site whose certificate a trusted authority issued and that has not expired; otherwise it warns that"
            + " the connection is not private.");
    static final TextKey ISSUE_TITLE = TextKey.of("jsc.addressing.issue_title", "Issue a certificate");
    static final TextKey FOR_LABEL = TextKey.of("jsc.addressing.for_label", "For");
    static final TextKey ALSO_FOR = TextKey.of("jsc.addressing.also_for", "Also for");
    static final TextKey VALID_FOR = TextKey.of("jsc.addressing.valid_for", "Valid for");
    static final TextKey DAYS_90 = TextKey.of("jsc.addressing.days_90", "90 days");
    static final TextKey DAYS_365 = TextKey.of("jsc.addressing.days_365", "365 days");
    static final TextKey NO_LIMIT = TextKey.of("jsc.addressing.no_limit", "No limit: it never expires");
    static final TextKey ISSUE_NOTE = TextKey.of("jsc.addressing.issue_note",
            "A certificate with no limit never needs renewing; revoking it is the only way to end it.");
    static final TextKey ISSUE = TextKey.of("jsc.addressing.issue", "Issue");
    static final TextKey SETUP_TITLE = TextKey.of("jsc.addressing.setup_title", "Set up a certificate authority");
    static final TextKey SETUP_NOTE = TextKey.of("jsc.addressing.setup_note",
            "The authority runs on the server picked, and every computer of this network trusts it.");
    static final TextKey SET_UP_BUTTON = TextKey.of("jsc.addressing.set_up_button", "Set up");
    static final TextKey CA_LINE = TextKey.of("jsc.addressing.ca_line",
            "   -   network %s   -   certificate authority on %s");
    static final TextKey NO_CA_LINE = TextKey.of("jsc.addressing.no_ca_line",
            "   -   network %s   -   no certificate authority");

    private NetworkAddressingTexts() {
    }
}
