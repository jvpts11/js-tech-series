/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Linux's firewall as nftables writes it (computers/docs/design/internet.md): one table, {@code inet filter}, its
 * {@code input} chain the packets coming in and its {@code output} chain those going out, each with a policy and its
 * rules in order, the first that matches deciding. A command of {@code nft} is applied to a {@link Firewall}, and the
 * firewall is listed back as {@code nft list ruleset} shows it.
 */
public final class NftRules {

    private static final String TABLE = "inet";
    private static final String FILTER = "filter";
    private static final String INPUT = "input";
    private static final String OUTPUT = "output";
    /** The handles nft gives the table and its two chains, which the rules' come after. */
    private static final int FIRST_HANDLE = 4;
    /* Every address there is, as a rule for everyone writes it. */
    private static final Set<String> EVERY_ADDRESS = Set.of("0.0.0.0/0", "::/0");

    private NftRules() {
    }

    /** What a command of nft did: the firewall after it, or why it was refused, and anything it lists. */
    public record Applied(Firewall firewall, String error, List<String> listed) {

        public Applied {
            listed = List.copyOf(listed);
        }

        static Applied done(final Firewall firewall) {
            return new Applied(firewall, "", List.of());
        }

        static Applied refused(final Firewall firewall, final String why) {
            return new Applied(firewall, why, List.of());
        }
    }

    /**
     * Applies the command {@code words} (as typed after {@code nft}) to {@code firewall}, {@code ownRange} being this
     * network's range, as {@code 10.24.0.0/16}.
     */
    public static Applied apply(final Firewall firewall, final List<String> words, final String ownRange) {
        final List<String> args = new ArrayList<>();
        boolean handles = false;
        for (final String word : words) {
            if (word.equals("-a") || word.equals("--handle")) {
                handles = true;
            } else {
                args.addAll(List.of(word.replace("{", " { ").replace("}", " } ").replace(";", " ; ").replace(",", " ")
                        .strip().split("\\s+")));
            }
        }
        args.removeIf(String::isEmpty);
        if (args.isEmpty()) {
            return Applied.refused(firewall, "Error: no command specified");
        }
        final String verb = args.getFirst().toLowerCase(Locale.ROOT);
        if (verb.equals("list") && args.size() > 1 && args.get(1).equals("ruleset")) {
            return new Applied(firewall, "", list(firewall, ownRange, handles));
        }
        if (verb.equals("flush") && args.size() > 1 && args.get(1).equals("ruleset")) {
            return Applied.done(Firewall.OPEN.turned(firewall.on()));
        }
        /*
         * add table inet filter is the first line of every guide to nftables. The machine keeps the one table, which
         * is there already, so adding it changes nothing and says nothing, as adding a table that exists does; a
         * table of another name or family is one it cannot keep, and is refused in nft's words for that.
         */
        if ((verb.equals("add") || verb.equals("create")) && args.size() > 1 && args.get(1).equals("table")) {
            final boolean own = args.size() == 4 && args.get(2).equals(TABLE) && args.get(3).equals(FILTER);
            return own ? Applied.done(firewall) : Applied.refused(firewall,
                    "Error: Could not process rule: Operation not supported (the one table is " + TABLE + " "
                            + FILTER + ")");
        }
        if (verb.equals("list") && args.size() > 1 && args.get(1).equals("tables")) {
            return new Applied(firewall, "", List.of("table " + TABLE + " " + FILTER));
        }
        if (verb.equals("list") && args.size() == 4 && args.get(1).equals("table") && args.get(2).equals(TABLE)
                && args.get(3).equals(FILTER)) {
            return new Applied(firewall, "", list(firewall, ownRange, handles));
        }
        // flush chain inet filter input, the chain named after the table and its family.
        if (verb.equals("flush") && args.size() > 4 && args.get(1).equals("chain")) {
            final Firewall.Direction way = chain(args, 2);
            return way == null ? noSuchChain(firewall, args) : Applied.done(firewall.flushed(way));
        }
        // chain inet filter input { policy drop ; }, and add chain with the same braces.
        if (verb.equals("chain") || verb.equals("add") && args.size() > 1 && args.get(1).equals("chain")) {
            final int at = verb.equals("chain") ? 1 : 2;
            final Firewall.Direction way = chain(args, at);
            if (way == null) {
                return noSuchChain(firewall, args);
            }
            final int policy = args.indexOf("policy");
            if (policy < 0 || policy + 1 >= args.size()) {
                return Applied.done(firewall);
            }
            return switch (args.get(policy + 1)) {
                case "drop" -> Applied.done(firewall.withPolicy(way, Firewall.Action.BLOCK));
                case "accept" -> Applied.done(firewall.withPolicy(way, Firewall.Action.ALLOW));
                default -> Applied.refused(firewall, "Error: syntax error, unexpected " + args.get(policy + 1));
            };
        }
        if ((verb.equals("add") || verb.equals("insert")) && args.size() > 1 && args.get(1).equals("rule")) {
            final Firewall.Direction way = chain(args, 2);
            if (way == null) {
                return noSuchChain(firewall, args);
            }
            final String address = strangeAddress(args.subList(5, args.size()), ownRange);
            if (!address.isEmpty()) {
                return Applied.refused(firewall, "Error: Could not process rule: " + address + " cannot be matched, "
                        + "only this network" + (ownRange.isEmpty() ? "" : " (" + ownRange + ")")
                        + ", every other (!=) or any address");
            }
            final List<Firewall.Rule> rules = rules(args.subList(5, args.size()), way, ownRange);
            if (rules == null) {
                return Applied.refused(firewall, "Error: syntax error in rule: " + String.join(" ",
                        args.subList(5, args.size())));
            }
            if (!firewall.hasRoomFor(rules.size())) {
                return Applied.refused(firewall, "Error: Could not process rule: No space left on device (a firewall "
                        + "holds at most " + Firewall.MOST_RULES + " rules)");
            }
            Firewall out = firewall;
            for (int i = rules.size() - 1; verb.equals("insert") && i >= 0; i--) {
                out = out.withFirst(rules.get(i));
            }
            for (int i = 0; verb.equals("add") && i < rules.size(); i++) {
                out = out.with(-1, rules.get(i));
            }
            return Applied.done(out);
        }
        // delete rule inet filter input handle 5
        if (verb.equals("delete") && args.size() > 6 && args.get(1).equals("rule") && args.get(5).equals("handle")) {
            try {
                final int index = Integer.parseInt(args.get(6)) - FIRST_HANDLE;
                if (index < 0 || index >= firewall.rules().size()) {
                    return Applied.refused(firewall, "Error: Could not process rule: No such file or directory");
                }
                return Applied.done(firewall.without(index));
            } catch (final NumberFormatException notANumber) {
                return Applied.refused(firewall, "Error: syntax error, unexpected " + args.get(6));
            }
        }
        return Applied.refused(firewall, "Error: syntax error, unexpected " + args.getFirst());
    }

    /**
     * The firewall as {@code nft list ruleset} shows it: nothing at all for one as a system comes, else the table, its
     * two chains with their policies, and their rules, with {@code handles} each rule's handle after it.
     */
    public static List<String> list(final Firewall firewall, final String ownRange, final boolean handles) {
        final List<String> out = new ArrayList<>();
        if (firewall.rules().isEmpty() && firewall.inbound() == Firewall.Action.ALLOW
                && firewall.outbound() == Firewall.Action.ALLOW) {
            return out;
        }
        out.add("table " + TABLE + " " + FILTER + " {");
        for (final Firewall.Direction way : Firewall.Direction.values()) {
            final String hook = way == Firewall.Direction.IN ? INPUT : OUTPUT;
            final Firewall.Action policy = way == Firewall.Direction.IN ? firewall.inbound() : firewall.outbound();
            out.add("\tchain " + hook + " {");
            out.add("\t\ttype filter hook " + hook + " priority 0; policy "
                    + (policy == Firewall.Action.ALLOW ? "accept" : "drop") + ";");
            if (way == Firewall.Direction.IN) {
                out.add("\t\tct state established,related accept");
                out.add("\t\tiif \"lo\" accept");
            }
            out.addAll(rulesOf(firewall, way, ownRange, handles));
            out.add("\t}");
        }
        out.add("}");
        return out;
    }

    /* The rule lines of one chain: with handles one a rule, else a run of like rules joined into one set. */
    private static List<String> rulesOf(final Firewall firewall, final Firewall.Direction way, final String ownRange,
                                        final boolean handles) {
        final List<String> out = new ArrayList<>();
        final List<Firewall.Rule> rules = firewall.rules();
        int i = 0;
        while (i < rules.size()) {
            final Firewall.Rule first = rules.get(i);
            if (first.direction() != way || !first.on()) {
                i++;
                continue;
            }
            final List<Integer> ports = new ArrayList<>();
            ports.add(first.port());
            int next = i + 1;
            while (!handles && first.port() != 0 && next < rules.size() && alike(first, rules.get(next))) {
                ports.add(rules.get(next).port());
                next++;
            }
            final String match = (first.profile() == Firewall.Profile.ALL ? ""
                    : "ip saddr " + (first.profile() == Firewall.Profile.PUBLIC ? "!= " : "") + ownRange + " ")
                    + (first.protocol() == null ? "" : first.protocol().id()
                    + (first.port() == 0 ? " " : " dport " + set(ports) + " "));
            out.add("\t\t" + match + (first.action() == Firewall.Action.ALLOW ? "accept" : "drop")
                    + (handles ? " # handle " + (i + FIRST_HANDLE) : ""));
            i = next;
        }
        return out;
    }

    /* Whether two rules differ in their port alone, so a listing joins them in one set. */
    private static boolean alike(final Firewall.Rule a, final Firewall.Rule b) {
        return b.on() && b.port() != 0 && a.direction() == b.direction() && a.protocol() == b.protocol()
                && a.action() == b.action() && a.profile() == b.profile();
    }

    private static String set(final List<Integer> ports) {
        if (ports.size() == 1) {
            return String.valueOf(ports.getFirst());
        }
        final List<String> words = new ArrayList<>();
        for (final int port : ports) {
            words.add(String.valueOf(port));
        }
        return "{ " + String.join(", ", words) + " }";
    }

    /* The chain {@code inet filter input|output} named from {@code at} on, or null when it is no chain of ours. */
    private static Firewall.Direction chain(final List<String> args, final int at) {
        if (args.size() < at + 3 || !args.get(at).equals(TABLE) || !args.get(at + 1).equals(FILTER)) {
            return null;
        }
        return switch (args.get(at + 2)) {
            case INPUT -> Firewall.Direction.IN;
            case OUTPUT -> Firewall.Direction.OUT;
            default -> null;
        };
    }

    private static Applied noSuchChain(final Firewall firewall, final List<String> args) {
        return Applied.refused(firewall, "Error: No such file or directory; did you mean table 'filter' in family "
                + "inet? (" + String.join(" ", args) + ")");
    }

    /* The address of a rule of nft that these rules cannot keep, neither this network's range nor any; else empty. */
    private static String strangeAddress(final List<String> words, final String ownRange) {
        for (int i = 0; i + 2 < words.size(); i++) {
            final boolean addressed = words.get(i + 1).equals("saddr") || words.get(i + 1).equals("daddr");
            if (!addressed || !words.get(i).equals("ip") && !words.get(i).equals("ip6")) {
                continue;
            }
            final boolean not = words.get(i + 2).equals("!=");
            final int at = not ? i + 3 : i + 2;
            if (at < words.size() && !words.get(at).equals(ownRange)
                    && (not || !EVERY_ADDRESS.contains(words.get(at)))) {
                return words.get(at).equals("{") ? "a set of addresses" : words.get(at);
            }
        }
        return "";
    }

    /* The rules one rule of nft makes, one a port of its set; null when it is not one this reader knows. */
    private static List<Firewall.Rule> rules(final List<String> words, final Firewall.Direction way,
                                             final String ownRange) {
        PortProtocol protocol = null;
        Firewall.Profile profile = Firewall.Profile.ALL;
        Firewall.Action action = null;
        String name = "nft";
        final List<Integer> ports = new ArrayList<>();
        int i = 0;
        while (i < words.size()) {
            final String word = words.get(i);
            switch (word) {
                case "ip", "ip6" -> {
                    // ip saddr [!=] range: for this network alone, or for every network but this one.
                    final boolean not = i + 2 < words.size() && words.get(i + 2).equals("!=");
                    final int at = not ? i + 3 : i + 2;
                    if (at >= words.size()) {
                        return null;
                    }
                    if (words.get(at).equals(ownRange)) {
                        profile = not ? Firewall.Profile.PUBLIC : Firewall.Profile.PRIVATE;
                    } else if (not || !EVERY_ADDRESS.contains(words.get(at))) {
                        // Kept without its address, a rule for one computer would be a rule for everybody.
                        return null;
                    }
                    i = at + 1;
                }
                case "tcp", "udp" -> {
                    protocol = PortProtocol.byId(word).orElse(null);
                    i++;
                }
                case "dport" -> {
                    i++;
                    if (i < words.size() && words.get(i).equals("{")) {
                        i++;
                        while (i < words.size() && !words.get(i).equals("}")) {
                            if (!addPort(ports, words.get(i))) {
                                return null;
                            }
                            i++;
                        }
                        i++;
                    } else if (i < words.size() && addPort(ports, words.get(i))) {
                        i++;
                    } else {
                        return null;
                    }
                }
                case "accept" -> {
                    action = Firewall.Action.ALLOW;
                    i++;
                }
                case "drop", "reject" -> {
                    action = Firewall.Action.BLOCK;
                    i++;
                }
                case "comment" -> {
                    if (i + 1 < words.size()) {
                        name = Firewall.name(words.get(i + 1).replace("\"", ""));
                    }
                    i += 2;
                }
                default -> {
                    return null;
                }
            }
        }
        if (action == null) {
            return null;
        }
        final List<Firewall.Rule> out = new ArrayList<>();
        if (ports.isEmpty()) {
            out.add(new Firewall.Rule(name, way, protocol, 0, action, profile, true));
        }
        for (final int port : ports) {
            out.add(new Firewall.Rule(name, way, protocol, port, action, profile, true));
        }
        return out;
    }

    private static boolean addPort(final List<Integer> ports, final String word) {
        try {
            final int port = Integer.parseInt(word);
            if (port < PortForward.FIRST_PORT || port > PortForward.LAST_PORT) {
                return false;
            }
            ports.add(port);
            return true;
        } catch (final NumberFormatException notANumber) {
            return false;
        }
    }
}
