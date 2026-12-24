/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The BSDs' firewall rules as their files write them (computers/docs/design/internet.md): pf's {@code /etc/pf.conf} on
 * OpenBSD and FreeBSD, ipf's {@code /etc/ipf.conf} on NetBSD, read into a {@link Firewall} and written back the way
 * {@code pfctl -sr} and {@code ipfstat -io} show them. Both read the same few words: pass or block, in or out, a
 * protocol, from where and to which port. In both the last rule that matches a packet decides it, so the rules are kept
 * in the other order, the first deciding; a rule for {@code all} with no port is the policy for its way.
 */
public final class PfRules {

    private static final String ANY = "any";
    /* The addresses that are every one there is. */
    private static final Set<String> EVERYONE = Set.of(ANY, "0.0.0.0/0", "::/0");
    /** The most ports one range of a rule names, as a firewall keeps a rule a port. */
    private static final int MOST_RANGE = 32;
    /** The first words of lines pf and ipf read that neither let packets through nor stop them. */
    private static final Set<String> UNFILTERING = Set.of("set", "match", "table", "antispoof", "anchor", "queue",
            "scrub", "load");

    private PfRules() {
    }

    /**
     * What reading a file of rules came to: the firewall, the lines it could not read, by their number, and how many
     * rules past the most a firewall holds were left out of it.
     */
    public record Read(Firewall firewall, List<Integer> unread, int left) {

        public Read {
            unread = List.copyOf(unread);
        }
    }

    /**
     * Reads the rules in {@code text} into a firewall turned on, {@code ownRange} (as {@code 10.24.0.0/16}) being this
     * network: a rule from it is for this network alone, one from anywhere else for the federated ones.
     */
    public static Read read(final String text, final String ownRange) {
        Firewall.Action inbound = Firewall.Action.ALLOW;
        Firewall.Action outbound = Firewall.Action.ALLOW;
        final List<Firewall.Rule> lastFirst = new ArrayList<>();
        final List<Integer> unread = new ArrayList<>();
        final String[] lines = text.split("\n", -1);
        for (int number = 1; number <= lines.length; number++) {
            final String line = lines[number - 1].replaceAll("#.*", "").strip();
            if (line.isEmpty()) {
                continue;
            }
            final Parsed parsed = parse(line, ownRange, "line " + number);
            if (parsed == null) {
                unread.add(number);
                continue;
            }
            if (parsed.policy()) {
                if (parsed.direction() != Firewall.Direction.OUT) {
                    inbound = parsed.action();
                }
                if (parsed.direction() != Firewall.Direction.IN) {
                    outbound = parsed.action();
                }
                continue;
            }
            lastFirst.addAll(parsed.rules());
        }
        final List<Firewall.Rule> firstFirst = new ArrayList<>();
        for (int i = lastFirst.size() - 1; i >= 0; i--) {
            firstFirst.add(lastFirst.get(i));
        }
        return new Read(new Firewall(true, inbound, outbound, firstFirst), unread,
                Math.max(0, firstFirst.size() - Firewall.MOST_RULES));
    }

    /**
     * The rules of {@code firewall} as {@code pfctl -sr} shows them, or with {@code ipf} as {@code ipfstat -io} does:
     * the policies first, then the rules in the order the file holds them, the last deciding.
     */
    public static List<String> lines(final Firewall firewall, final String ownRange, final boolean ipf) {
        final List<String> out = new ArrayList<>();
        out.add(policy(firewall.inbound(), "in", ipf));
        out.add(policy(firewall.outbound(), "out", ipf));
        for (int i = firewall.rules().size() - 1; i >= 0; i--) {
            final Firewall.Rule rule = firewall.rules().get(i);
            final String from = rule.profile() == Firewall.Profile.ALL ? ANY
                    : rule.profile() == Firewall.Profile.PRIVATE ? ownRange : "! " + ownRange;
            final String proto = rule.protocol() == null ? "" : "proto " + rule.protocol().id() + " ";
            final String port = rule.port() == 0 ? "" : " port = " + rule.port();
            final String verb = rule.action() == Firewall.Action.ALLOW ? "pass" : ipf ? "block" : "block drop";
            final String tail = rule.action() == Firewall.Action.ALLOW && rule.protocol() != PortProtocol.UDP
                    ? ipf ? " keep state" : " flags S/SA" : "";
            out.add(verb + " " + rule.direction().id() + " " + proto + "from " + from + " to any" + port + tail);
        }
        return out;
    }

    /* A policy as the tools show it: what happens to a packet going that way that no rule matches. */
    private static String policy(final Firewall.Action action, final String way, final boolean ipf) {
        if (action == Firewall.Action.ALLOW) {
            return ipf ? "pass " + way + " all" : "pass " + way + " all flags S/SA";
        }
        return (ipf ? "block " : "block drop ") + way + " all";
    }

    /* What one line of rules said. */
    private record Parsed(boolean policy, Firewall.Action action, Firewall.Direction direction,
                          List<Firewall.Rule> rules) {
    }

    /* One line of rules, or null when it is not one this reader knows. */
    private static Parsed parse(final String line, final String ownRange, final String name) {
        final List<String> words = new ArrayList<>(List.of(line.replace("{", " { ").replace("}", " } ")
                .replace("!", " ! ").replace(",", " ").toLowerCase(Locale.ROOT).split("\\s+")));
        // Options, tables and the like are lines pf reads that let nothing through nor stop it here.
        if (UNFILTERING.contains(words.getFirst())) {
            return new Parsed(false, Firewall.Action.ALLOW, null, List.of());
        }
        final Firewall.Action action = switch (words.getFirst()) {
            case "pass" -> Firewall.Action.ALLOW;
            case "block" -> Firewall.Action.BLOCK;
            default -> null;
        };
        if (action == null) {
            return null;
        }
        // A rule for one user's or group's packets: there are no such users here, so it is for nobody.
        if (words.contains("user") || words.contains("group")) {
            return new Parsed(false, action, null, List.of());
        }
        Firewall.Direction direction = null;
        PortProtocol protocol = null;
        boolean anyProtocol = true;
        Firewall.Profile profile = Firewall.Profile.ALL;
        final List<Integer> ports = new ArrayList<>();
        boolean toPart = false;
        int i = 1;
        while (i < words.size()) {
            switch (words.get(i)) {
                case "in" -> {
                    direction = Firewall.Direction.IN;
                    i++;
                }
                case "out" -> {
                    direction = Firewall.Direction.OUT;
                    i++;
                }
                case "proto" -> {
                    final Taken named = take(words, i + 1);
                    final Set<PortProtocol> known = EnumSet.noneOf(PortProtocol.class);
                    for (final String one : named.items()) {
                        // ipf writes both in one word, tcp/udp.
                        for (final String each : one.split("/")) {
                            PortProtocol.byId(each).ifPresent(known::add);
                        }
                    }
                    if (known.isEmpty()) {
                        // A rule for icmp or the like alone: no such packet crosses a network here.
                        return new Parsed(false, action, null, List.of());
                    }
                    protocol = known.size() == 1 ? known.iterator().next() : null;
                    anyProtocol = protocol == null;
                    i = named.next();
                }
                case "from" -> {
                    profile = whom(words, i + 1, ownRange);
                    if (profile == null) {
                        return null;
                    }
                    i = afterAddress(words, i + 1);
                }
                case "to" -> {
                    toPart = true;
                    i++;
                    final boolean named = i < words.size() && !words.get(i).equals("port");
                    // What comes in comes to this computer; what goes out goes to whom the rule names.
                    if (named && direction != Firewall.Direction.IN) {
                        final Firewall.Profile whom = whom(words, i, ownRange);
                        if (whom == null) {
                            return null;
                        }
                        profile = whom == Firewall.Profile.ALL ? profile : whom;
                    }
                    i = named ? afterAddress(words, i) : i;
                }
                case "port" -> {
                    final int at = i + 1 < words.size() && words.get(i + 1).equals("=") ? i + 2 : i + 1;
                    final Taken named = take(words, at);
                    /*
                     * A port on the from part is where packets come from, which these rules do not keep: left out of
                     * the rule, the rest of it would be for far more than the line says, so the line is not read.
                     */
                    if (!toPart || named.items().isEmpty()) {
                        return null;
                    }
                    for (final String one : named.items()) {
                        final List<Integer> range = portsOf(one);
                        if (range.isEmpty()) {
                            return null;
                        }
                        ports.addAll(range);
                    }
                    i = named.next();
                }
                case "on" -> i += 2;
                default -> i++;
            }
        }
        if (ports.isEmpty() && anyProtocol && profile == Firewall.Profile.ALL) {
            return new Parsed(true, action, direction, List.of());
        }
        final List<Firewall.Rule> rules = new ArrayList<>();
        final List<Firewall.Direction> ways = direction == null
                ? List.of(Firewall.Direction.IN, Firewall.Direction.OUT) : List.of(direction);
        for (final Firewall.Direction way : ways) {
            if (ports.isEmpty()) {
                rules.add(new Firewall.Rule(name, way, protocol, 0, action, profile, true));
            }
            for (final int port : ports) {
                rules.add(new Firewall.Rule(name, way, protocol, port, action, profile, true));
            }
        }
        return new Parsed(false, action, direction, rules);
    }

    /*
     * Whom the address at {@code at} means, all but it after an exclamation mark: this network, the others, or
     * everyone. Null for any other address: these rules keep none, and one for a single computer, kept without its
     * address, would let in or keep out everybody.
     */
    private static Firewall.Profile whom(final List<String> words, final int at, final String ownRange) {
        final boolean not = at < words.size() && words.get(at).equals("!");
        final int stands = not ? at + 1 : at;
        final String address = stands < words.size() ? words.get(stands) : "";
        if (!address.isEmpty() && address.equals(ownRange)) {
            return not ? Firewall.Profile.PUBLIC : Firewall.Profile.PRIVATE;
        }
        return !not && EVERYONE.contains(address) ? Firewall.Profile.ALL : null;
    }

    /* Where a line goes on after the address at {@code at}, with its exclamation mark or the braces it is in. */
    private static int afterAddress(final List<String> words, final int at) {
        return take(words, at < words.size() && words.get(at).equals("!") ? at + 1 : at).next();
    }

    /* Words taken from a line, and where the line goes on after them. */
    private record Taken(List<String> items, int next) {
    }

    /* The word at {@code at}, or the words of the group in braces that starts there, and the place after them. */
    private static Taken take(final List<String> words, final int at) {
        if (at >= words.size()) {
            return new Taken(List.of(), at);
        }
        if (!words.get(at).equals("{")) {
            return new Taken(List.of(words.get(at)), at + 1);
        }
        final List<String> out = new ArrayList<>();
        int i = at + 1;
        while (i < words.size() && !words.get(i).equals("}")) {
            out.add(words.get(i));
            i++;
        }
        return new Taken(out, i + 1);
    }

    /* The ports a word names: one, or a range written low:high; none when it names none. */
    private static List<Integer> portsOf(final String word) {
        final int colon = word.indexOf(':');
        if (colon < 0) {
            final int port = portOf(word);
            return port > 0 ? List.of(port) : List.of();
        }
        final int low = portOf(word.substring(0, colon));
        final int high = portOf(word.substring(colon + 1));
        if (low <= 0 || high < low || high - low >= MOST_RANGE) {
            return List.of();
        }
        final List<Integer> out = new ArrayList<>();
        for (int port = low; port <= high; port++) {
            out.add(port);
        }
        return out;
    }

    /* A port written as its number, or as the name the services file gives it; 0 for neither. */
    private static int portOf(final String word) {
        return switch (word) {
            case "ssh" -> 22;
            case "telnet" -> 23;
            case "smtp" -> 25;
            case "domain" -> 53;
            case "www", "http" -> 80;
            case "https" -> 443;
            default -> {
                try {
                    final int port = Integer.parseInt(word);
                    yield port >= PortForward.FIRST_PORT && port <= PortForward.LAST_PORT ? port : 0;
                } catch (final NumberFormatException notANumber) {
                    yield 0;
                }
            }
        };
    }
}
