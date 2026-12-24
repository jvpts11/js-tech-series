/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.internet.AddressPlan;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.NetTools;
import dev.jstech.computers.internet.NftRules;
import dev.jstech.computers.internet.PfRules;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Every system's firewall in its own tools (computers/docs/design/internet.md): Linux's {@code nft}, Frames'
 * {@code netsh advfirewall}, NetBSD's {@code ipf} and {@code ipfstat}, and pf's rules for {@code pfctl}, which
 * OpenBSD's own command reads through here. All of them set and show the one firewall the computer's system keeps.
 */
@TextHolder
final class FirewallCommands {

    private static final TextKey NFT = TextKey.of("jsc.cli.firewall.nft", "list and set the firewall's rules");
    private static final TextKey IPF = TextKey.of("jsc.cli.firewall.ipf", "load the firewall's rules");
    private static final TextKey IPFSTAT = TextKey.of("jsc.cli.firewall.ipfstat", "show the firewall's rules");
    private static final TextKey NFT_EXAMPLE = TextKey.of("jsc.cli.firewall.nft.example",
            "lets the web in, whatever the policy");
    private static final TextKey NETSH_EXAMPLE = TextKey.of("jsc.cli.firewall.netsh.example",
            "lets the shop site in");
    private static final String NO_FILE = "%s: %s: No such file or directory";
    private static final String NETSH_ROW = "%-38s%s";

    private FirewallCommands() {
    }

    /** The commands; netsh's advfirewall is the context Frames' own netsh hands here. */
    static List<ICliCommand> all() {
        return List.of(new Nft(), new Ipf(), new Ipfstat());
    }

    /** This machine's private range, as {@code 10.24.0.0/16}; empty off a network. */
    static String ownRange(final ICliComputer computer) {
        final Optional<NetTools.Self> self = NetTools.self(computer.hostBlock());
        return self.map(s -> AddressPlan.privateBase(s.network().value()) + "/" + AddressPlan.PREFIX_LENGTH)
                .orElse("");
    }

    /**
     * Loads the pf or ipf rules of {@code file} into the machine's firewall, saying which lines it could not read;
     * false when there is no such file.
     */
    static boolean load(final CliContext ctx, final String tool, final String file) {
        final ICliComputer.FsResult read = ctx.computer().readFile(PosixPath.typed(ctx.computer(), file));
        if (!read.ok()) {
            ctx.out().error(String.format(Locale.ROOT, NO_FILE, tool, file));
            return false;
        }
        final PfRules.Read rules = PfRules.read(read.message().english(), ownRange(ctx.computer()));
        for (final int line : rules.unread()) {
            ctx.out().error(file + ":" + line + ": syntax error");
        }
        if (rules.left() > 0) {
            ctx.out().error(file + ": " + rules.left() + " rules were left out: a firewall holds at most "
                    + Firewall.MOST_RULES);
        }
        ctx.computer().setFirewall(rules.firewall().turned(ctx.computer().firewall().on()));
        return true;
    }

    /** nft: the table inet filter, listed, its chains' policies set, and its rules added, inserted and deleted. */
    static final class Nft implements ICliCommand {

        @Override public String name() { return "nft"; }

        @Override public Text summary() { return NFT.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() { return CommandScope.on(Platform.LINUX); }

        @Override public Text usage() {
            return Text.literal("[-a] list ruleset | add|insert rule inet filter input|output <rule> | delete rule "
                    + "inet filter input handle <n> | chain inet filter input { policy drop ; } | flush ruleset");
        }

        @Override public List<Example> examples() {
            return List.of(new Example("nft list ruleset"),
                    new Example("nft add rule inet filter input tcp dport { 80, 443 } accept", NFT_EXAMPLE.text()));
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            final NftRules.Applied applied = NftRules.apply(computer.firewall(), ctx.args(), ownRange(computer));
            if (!applied.error().isEmpty()) {
                ctx.out().error(applied.error());
                return;
            }
            applied.listed().forEach(ctx.out()::line);
            if (!applied.firewall().equals(computer.firewall())) {
                computer.setFirewall(applied.firewall());
            }
        }
    }

    /**
     * netsh's advfirewall context: the Frames Firewall's rules added, shown and deleted by name, and the firewall
     * turned on or off and its policies set for every profile at once, as the real one is at a prompt.
     */
    static final class Advfirewall {

        private Advfirewall() {
        }

        /** The example netsh's help gives of it. */
        static ICliCommand.Example example() {
            return new ICliCommand.Example("netsh advfirewall firewall add rule name=\"Shop site\" dir=in "
                    + "action=allow protocol=TCP localport=80", NETSH_EXAMPLE.text());
        }

        /** Runs {@code netsh advfirewall ...}, the words after netsh being {@code ctx}'s. */
        static void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            if (args.size() >= 4 && args.get(0).equalsIgnoreCase("advfirewall") && args.get(1)
                    .equalsIgnoreCase("set") && args.get(2).equalsIgnoreCase("allprofiles")) {
                set(ctx, args.subList(3, args.size()));
                return;
            }
            if (args.size() < 4 || !args.get(0).equalsIgnoreCase("advfirewall")
                    || !args.get(1).equalsIgnoreCase("firewall") || !args.get(3).equalsIgnoreCase("rule")) {
                notFound(ctx, args);
                return;
            }
            final Map<String, String> pairs = pairs(args.subList(4, args.size()));
            switch (args.get(2).toLowerCase(Locale.ROOT)) {
                case "add" -> add(ctx, pairs);
                case "delete" -> delete(ctx, pairs);
                case "show" -> show(ctx, pairs);
                default -> notFound(ctx, args);
            }
        }

        private static void notFound(final CliContext ctx, final List<String> args) {
            ctx.out().error("The following command was not found: " + String.join(" ", args) + ".");
        }

        private static void add(final CliContext ctx, final Map<String, String> pairs) {
            final String name = pairs.getOrDefault("name", "");
            final Optional<Firewall.Direction> way = Firewall.Direction.byId(pairs.getOrDefault("dir", "in"));
            final Optional<Firewall.Action> action = Firewall.Action.byId(pairs.getOrDefault("action", ""));
            final String protocolWord = pairs.getOrDefault("protocol", "any");
            final PortProtocol protocol = PortProtocol.byId(protocolWord).orElse(null);
            final int port = number(pairs.getOrDefault("localport", pairs.getOrDefault("remoteport", "any")));
            if (name.isBlank() || way.isEmpty() || action.isEmpty() || port < 0
                    || protocol == null && !protocolWord.equalsIgnoreCase("any")) {
                ctx.out().error("A specified value is not valid.");
                return;
            }
            if (!ctx.computer().firewall().hasRoomFor(1)) {
                ctx.out().error("The rule was not added: a firewall holds at most " + Firewall.MOST_RULES
                        + " rules.");
                return;
            }
            final Firewall.Profile profile = Firewall.Profile.byId(pairs.getOrDefault("profile", "any"))
                    .orElse(Firewall.Profile.ALL);
            ctx.computer().setFirewall(ctx.computer().firewall().with(-1, new Firewall.Rule(Firewall.name(name),
                    way.get(), protocol, port, action.get(), profile, true)));
            ctx.out().ok("Ok.");
        }

        private static void delete(final CliContext ctx, final Map<String, String> pairs) {
            final String name = pairs.getOrDefault("name", "");
            Firewall firewall = ctx.computer().firewall();
            int deleted = 0;
            for (int i = firewall.rules().size() - 1; i >= 0; i--) {
                if (firewall.rules().get(i).name().equalsIgnoreCase(name)) {
                    firewall = firewall.without(i);
                    deleted++;
                }
            }
            if (deleted == 0) {
                ctx.out().error("No rules match the specified criteria.");
                return;
            }
            ctx.computer().setFirewall(firewall);
            ctx.out().blank();
            ctx.out().line("Deleted " + deleted + " rule(s).");
            ctx.out().ok("Ok.");
        }

        private static void show(final CliContext ctx, final Map<String, String> pairs) {
            final String name = pairs.getOrDefault("name", "all");
            final Optional<Firewall.Direction> only = Firewall.Direction.byId(pairs.getOrDefault("dir", ""));
            boolean any = false;
            for (final Firewall.Rule rule : ctx.computer().firewall().rules()) {
                final boolean named = name.equalsIgnoreCase("all") || rule.name().equalsIgnoreCase(name);
                if (named && (only.isEmpty() || only.get() == rule.direction())) {
                    showRule(ctx, rule);
                    any = true;
                }
            }
            if (!any) {
                ctx.out().error("No rules match the specified criteria.");
                return;
            }
            ctx.out().ok("Ok.");
        }

        /* One rule as netsh shows it: a heading with its name, then a line for each of its parts. */
        private static void showRule(final CliContext ctx, final Firewall.Rule rule) {
            ctx.out().blank();
            row(ctx, "Rule Name:", rule.name());
            ctx.out().line("-".repeat(70));
            row(ctx, "Enabled:", rule.on() ? "Yes" : "No");
            row(ctx, "Direction:", rule.direction() == Firewall.Direction.IN ? "In" : "Out");
            row(ctx, "Profiles:", rule.profile() == Firewall.Profile.ALL ? "Domain,Private,Public"
                    : rule.profile() == Firewall.Profile.PRIVATE ? "Private" : "Public");
            row(ctx, "Protocol:", rule.protocol() == null ? "Any" : rule.protocol().shown());
            row(ctx, "LocalPort:", rule.port() == 0 ? "Any" : String.valueOf(rule.port()));
            row(ctx, "Action:", rule.action() == Firewall.Action.ALLOW ? "Allow" : "Block");
        }

        private static void row(final CliContext ctx, final String label, final String value) {
            ctx.out().line(String.format(Locale.ROOT, NETSH_ROW, label, value));
        }

        /* advfirewall set allprofiles state on|off, or firewallpolicy inbound,outbound. */
        private static void set(final CliContext ctx, final List<String> words) {
            final boolean done = words.size() == 2 && switch (words.get(0).toLowerCase(Locale.ROOT)) {
                case "state" -> setState(ctx, words.get(1));
                case "firewallpolicy" -> setPolicy(ctx, words.get(1));
                default -> false;
            };
            if (done) {
                ctx.out().ok("Ok.");
            } else {
                ctx.out().error("A specified value is not valid.");
            }
        }

        /* Turns the firewall on or off; false for a word that is neither. */
        private static boolean setState(final CliContext ctx, final String word) {
            if (!word.equalsIgnoreCase("on") && !word.equalsIgnoreCase("off")) {
                return false;
            }
            ctx.computer().setFirewall(ctx.computer().firewall().turned(word.equalsIgnoreCase("on")));
            return true;
        }

        /* Sets what comes in and goes out with no rule for it, as blockinbound,allowoutbound; false otherwise. */
        private static boolean setPolicy(final CliContext ctx, final String word) {
            final String[] policies = word.toLowerCase(Locale.ROOT).split(",");
            if (policies.length != 2 || !policies[0].endsWith("inbound") || !policies[1].endsWith("outbound")) {
                return false;
            }
            ctx.computer().setFirewall(ctx.computer().firewall().withPolicy(Firewall.Direction.IN, policy(policies[0]))
                    .withPolicy(Firewall.Direction.OUT, policy(policies[1])));
            return true;
        }

        private static Firewall.Action policy(final String word) {
            return word.startsWith("block") ? Firewall.Action.BLOCK : Firewall.Action.ALLOW;
        }

        /* The key=value words of a netsh command, by their key in small letters. */
        private static Map<String, String> pairs(final List<String> words) {
            final Map<String, String> out = new LinkedHashMap<>();
            for (final String word : words) {
                final int equals = word.indexOf('=');
                if (equals > 0) {
                    out.put(word.substring(0, equals).toLowerCase(Locale.ROOT), word.substring(equals + 1));
                }
            }
            return out;
        }

        /* A port as netsh takes it: a number, or any for every port (0); -1 for neither. */
        private static int number(final String word) {
            if (word.equalsIgnoreCase("any")) {
                return 0;
            }
            try {
                final int port = Integer.parseInt(word);
                return port >= 1 && port <= 65535 ? port : -1;
            } catch (final NumberFormatException notANumber) {
                return -1;
            }
        }
    }

    /** ipf: the rules of /etc/ipf.conf, or of a file named, loaded once the old ones are flushed; on or off. */
    static final class Ipf implements ICliCommand {

        @Override public String name() { return "ipf"; }

        @Override public Text summary() { return IPF.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() { return CommandScope.on(Platform.NETBSD); }

        @Override public Text usage() { return Text.literal("-E | -D | [-Fa] -f <file>"); }

        @Override public List<Example> examples() {
            return List.of(new Example("ipf -Fa -f /etc/ipf.conf"));
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            final ICliComputer computer = ctx.computer();
            if (args.contains("-E") || args.contains("-D")) {
                computer.setFirewall(computer.firewall().turned(args.contains("-E")));
                return;
            }
            final int file = args.indexOf("-f");
            if (file >= 0 && file + 1 < args.size()) {
                load(ctx, "ipf", args.get(file + 1));
            } else if (args.contains("-Fa")) {
                // Flushed with no file to load after: the firewall lets everything by, on or off as it was.
                computer.setFirewall(Firewall.OPEN.turned(computer.firewall().on()));
            } else {
                ctx.out().error("usage: ipf " + usage().english());
            }
        }
    }

    /** ipfstat -io: the rules ipf runs by, going out and coming in, as ipf writes them. */
    static final class Ipfstat implements ICliCommand {

        @Override public String name() { return "ipfstat"; }

        @Override public Text summary() { return IPFSTAT.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() { return CommandScope.on(Platform.NETBSD); }

        @Override public Text usage() { return Text.literal("-io"); }

        @Override public void run(final CliContext ctx) {
            final Firewall firewall = ctx.computer().firewall();
            if (!firewall.on()) {
                ctx.out().line("ipf: IP Filter: disabled");
                return;
            }
            final List<String> lines = new ArrayList<>(PfRules.lines(firewall, ownRange(ctx.computer()), true));
            // ipfstat -o lists the rules going out first, then -i those coming in.
            lines.sort((a, b) -> Boolean.compare(!a.contains(" out "), !b.contains(" out ")));
            lines.forEach(ctx.out()::line);
        }
    }
}
