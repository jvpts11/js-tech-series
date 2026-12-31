/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;


import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.internet.FormerDomains;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.wan.FederatedNetwork;
import dev.jstech.core.persistence.NetworkNameKey;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import net.minecraft.server.level.ServerLevel;

/**
 * The commands that reach the data network: what it holds, what it is doing and the statements sent to it.
 *
 * <p>Moved here from BuiltinCommands, which keeps the lists that say which system gets which command.
 */
@TextHolder
final class NetworkCommands {

    /** What every one of these needs: a data network under the machine, on any system. */
    private static final CommandScope ON_THE_NETWORK =
            CommandScope.everywhere().needing(CommandScope.Need.NETWORK);

    /** Said alike by every command here that finds the machine on no network at all. */
    private static final TextKey NOT_ON_NETWORK = TextKey.of("jsc.cli.network.not_on_network", "not on a network");

    private NetworkCommands() {
    }

    /* {@code typed} with the quotes round the whole of it taken off, as a name or a statement in quotes is typed. */
    private static String unquoted(final String typed) {
        final String plain = typed.strip();
        if (plain.length() >= 2 && (plain.charAt(0) == '"' || plain.charAt(0) == '\'')
                && plain.charAt(plain.length() - 1) == plain.charAt(0)) {
            return plain.substring(1, plain.length() - 1);
        }
        return plain;
    }

    @TextHolder
    static final class Net implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.network.net.summary", "summarise the network");
        private static final TextKey NETWORK = TextKey.of("jsc.cli.network.net.network", "network");
        private static final TextKey MAINFRAME = TextKey.of("jsc.cli.network.net.mainframe", "mainframe");
        private static final TextKey PRESENT = TextKey.of("jsc.cli.network.net.present", "present");
        private static final TextKey MISSING = TextKey.of("jsc.cli.network.net.missing", "MISSING");
        private static final TextKey SERVERS = TextKey.of("jsc.cli.network.net.servers", "servers");
        private static final TextKey COMPUTERS = TextKey.of("jsc.cli.network.net.computers", "computers");
        private static final TextKey SUBFRAMES = TextKey.of("jsc.cli.network.net.subframes", "subframes");
        private static final TextKey INDEXED_TYPES =
                TextKey.of("jsc.cli.network.net.indexed_types", "indexed types");
        private static final TextKey NAME = TextKey.of("jsc.cli.network.net.name", "name");
        private static final TextKey NO_NAME = TextKey.of("jsc.cli.network.net.no_name", "(none)");
        private static final TextKey USAGE = TextKey.of("jsc.cli.network.net.usage",
                "[name [\"<new name>\"] | list | show \"<network>\" | view [\\\\<computer>]]");
        private static final TextKey VIEW_SERVER = TextKey.of("jsc.cli.network.net.view.server", "Server Name");
        private static final TextKey VIEW_REMARK = TextKey.of("jsc.cli.network.net.view.remark", "Remark");
        private static final TextKey VIEW_DONE = TextKey.of("jsc.cli.network.net.view.done",
                "The command completed successfully.");
        private static final TextKey VIEW_EMPTY = TextKey.of("jsc.cli.network.net.view.empty",
                "There are no entries in the list.");
        private static final TextKey VIEW_SHARES = TextKey.of("jsc.cli.network.net.view.shares",
                "Shared resources at \\\\%s");
        private static final TextKey VIEW_NO_PATH = TextKey.of("jsc.cli.network.net.view.no_path",
                "System error 53 has occurred. The network path was not found.");
        private static final int SHARE_W = 20;
        private static final TextKey ABOUT = TextKey.of("jsc.cli.network.net.about", "With no words, this network at"
                + " a glance. net list names the networks federated with it, the nearest first, and net show one of"
                + " them: its domain and address, how fast the way to it is and what this network may do there. What it"
                + " holds is read with IQL: iql QUERY items ON NETWORK 'Old Iron'. net view lists the computers of this"
                + " network that are on, and with one of them named the folders it shares.");
        private static final TextKey NONE_FEDERATED = TextKey.of("jsc.cli.network.net.none_federated",
                "this network is federated with no other");
        private static final TextKey NOT_FEDERATED = TextKey.of("jsc.cli.network.net.not_federated",
                "no network called %s is federated with this one: net list says which are");
        private static final TextKey WHICH = TextKey.of("jsc.cli.network.net.which", "usage: net show \"<network>\"");
        private static final TextKey DOMAIN = TextKey.of("jsc.cli.network.net.domain", "domain");
        private static final TextKey ADDRESS = TextKey.of("jsc.cli.network.net.address", "address");
        private static final TextKey HOPS = TextKey.of("jsc.cli.network.net.hops", "networks away");
        private static final TextKey SPEED = TextKey.of("jsc.cli.network.net.speed", "items a tick");
        private static final TextKey LAG = TextKey.of("jsc.cli.network.net.lag", "wait a call");
        private static final TextKey MILLISECONDS = TextKey.of("jsc.cli.network.net.milliseconds", "%s ms");
        private static final TextKey MAY = TextKey.of("jsc.cli.network.net.may", "allowed there");
        private static final TextKey NOTHING = TextKey.of("jsc.cli.network.net.nothing", "nothing");
        private static final TextKey UNSEEN = TextKey.of("jsc.cli.network.net.unseen", "not shown to this network");
        private static final TextKey ONLY_MAINFRAME = TextKey.of("jsc.cli.network.net.only_mainframe",
                "only the network's Mainframe names it");
        private static final TextKey NAMED = TextKey.of("jsc.cli.network.net.named", "the network is named %s");
        private static final TextKey UNNAMED = TextKey.of("jsc.cli.network.net.unnamed",
                "the network has no name now");
        private static final TextKey DOMAIN_NOW = TextKey.of("jsc.cli.network.net.domain_now",
                "its domain is %s now; names in %s go on answering while no other network takes it");
        private static final TextKey TAKEN = TextKey.of("jsc.cli.network.net.taken",
                "a network on this server is already called %s: names, and so domains (%s.com), are unique");

        /** On every machine, since saying "not on a network" is half of what it is for. */
        @Override public CommandScope scope() {
            return CommandScope.everywhere();
        }

        @Override public String name() {
            return "net";
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public List<String> aliases() {
            return List.of("network");
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[name <name> | list | show <network> | view [<host>]]",
                    Map.of("network", Net::federated));
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer.NetSummary n = ctx.computer().network();
            if (!n.linked()) {
                ctx.out().error(NOT_ON_NETWORK);
                return;
            }
            if (ctx.hasArgs()) {
                switch (ctx.arg(0).toLowerCase(Locale.ROOT)) {
                    case "name" -> name(ctx);
                    case "list" -> list(ctx);
                    case "show" -> show(ctx, unquoted(ctx.typedAfter(1)));
                    case "view" -> view(ctx, ctx.arg(1));
                    // Another network named alone is the one asked about, never this one answering in its place.
                    default -> show(ctx, unquoted(ctx.typed()));
                }
                return;
            }
            ctx.out().row(NETWORK, ctx.computer().networkId());
            nameOf(ctx).ifPresent(name -> ctx.out().row(NAME, name));
            ctx.out().row(MAINFRAME.text(), n.mainframePresent() ? PRESENT.text() : MISSING.text());
            ctx.out().row(SERVERS, CliText.group(n.servers()));
            ctx.out().row(COMPUTERS, CliText.group(n.personalComputers()));
            ctx.out().row(SUBFRAMES, CliText.group(n.subframes()));
            ctx.out().row(INDEXED_TYPES, CliText.group(n.indexedTypes()));
        }

        /* The federated networks, a line each: the name a statement takes, its domain, and the way's speed. */
        private static void list(final CliContext ctx) {
            final List<FederatedNetwork> networks = ctx.computer().federatedNetworks();
            if (networks.isEmpty()) {
                ctx.out().line(NONE_FEDERATED);
                return;
            }
            final int names = networks.stream().mapToInt(far -> far.name().length()).max().orElse(0);
            final int domains = networks.stream().mapToInt(far -> far.domain().length()).max().orElse(0);
            for (final FederatedNetwork far : networks) {
                ctx.out().line(String.format(Locale.ROOT, "%-" + (names + 2) + "s%-" + (domains + 2) + "s%s it/t",
                        far.name(), far.domain(), far.speed()));
            }
        }

        /* The computers of this network that are on, or, with one of them named, the folders it shares. */
        private static void view(final CliContext ctx, final String typed) {
            final String host = typed.replace("\\", "");
            if (host.isEmpty()) {
                final CliTable table = CliTable.of(false, false);
                table.row(VIEW_SERVER.text().english(), VIEW_REMARK.text().english());
                for (final ICliComputer.RemoteHost each : ctx.computer().reachableHosts()) {
                    if (each.running()) {
                        table.row("\\\\" + each.hostname(), each.name().isEmpty() ? each.type() : each.name());
                    }
                }
                table.lines(ctx.out().width()).forEach(line -> ctx.out().line(Text.literal(line)));
                ctx.out().line(VIEW_DONE);
                return;
            }
            final List<ICliComputer.NetworkShare> shares = ctx.computer().networkShares().stream()
                    .filter(each -> each.hostname().equalsIgnoreCase(host)).toList();
            if (shares.isEmpty()) {
                final boolean there = ctx.computer().reachableHosts().stream()
                        .anyMatch(each -> each.hostname().equalsIgnoreCase(host));
                if (there) {
                    ctx.out().line(VIEW_EMPTY);
                } else {
                    ctx.out().error(VIEW_NO_PATH);
                }
                return;
            }
            ctx.out().line(VIEW_SHARES.with(host));
            ctx.out().blank();
            for (final ICliComputer.NetworkShare each : shares) {
                ctx.out().line(Text.literal(CliText.pad(each.share().name(), SHARE_W) + "Disk"));
            }
            ctx.out().line(VIEW_DONE);
        }

        /* What is known here of the federated network {@code typed} names, by its name or its domain. */
        private static void show(final CliContext ctx, final String typed) {
            if (typed.isBlank()) {
                ctx.out().error(WHICH);
                return;
            }
            final FederatedNetwork far = ctx.computer().federatedNetworks().stream()
                    .filter(each -> each.goesBy(typed)).findFirst().orElse(null);
            if (far == null) {
                ctx.out().error(NOT_FEDERATED.with(typed));
                return;
            }
            ctx.out().row(NAME, far.name());
            ctx.out().row(DOMAIN, far.domain());
            if (!far.address().isEmpty()) {
                ctx.out().row(ADDRESS, far.address());
            }
            ctx.out().row(HOPS, CliText.group(far.hops()));
            ctx.out().row(SPEED, far.speed());
            if (far.lagMs() > 0) {
                ctx.out().row(LAG.text(), MILLISECONDS.with(CliText.group(far.lagMs())));
            }
            ctx.out().row(COMPUTERS.text(), far.computers() == FederatedNetwork.UNSEEN ? UNSEEN.text()
                    : Text.literal(CliText.group(far.computers())));
            ctx.out().row(MAY.text(), far.may().isEmpty() ? NOTHING.text() : Text.literal(String.join(", ",
                    far.may())));
        }

        /* The names Tab offers for a federated network. */
        private static Offered federated(final WordAt at) {
            return Offered.words(at.computer().federatedNetworks().stream().map(FederatedNetwork::name).toList());
        }

        /*
         * {@code net name}: the network's name; {@code net name "Rede C"}, on its Mainframe, names it, and an empty
         * name in quotes takes its name away. Federated networks see the name.
         */
        private static void name(final CliContext ctx) {
            if (ctx.argCount() < 2) {
                ctx.out().row(NAME.text(), nameOf(ctx).map(Text::literal).orElse(NO_NAME.text()));
                return;
            }
            if (!ctx.computer().isMainframe()
                    || !(ctx.computer().hostBlock() instanceof MainframeBlockEntity mainframe)
                    || !(mainframe.getLevel() instanceof ServerLevel level) || mainframe.networkUuid() == null) {
                ctx.out().error(ONLY_MAINFRAME);
                return;
            }
            final String asked = unquoted(ctx.typedAfter(1));
            final String before = NetworkDns.zone(level.getServer(), mainframe.networkUuid());
            final NetworkNames.Naming naming =
                    FormerDomains.rename(level.getServer(), mainframe.networkUuid(), asked);
            if (naming.refused()) {
                ctx.out().error(TAKEN.with(NetworkNames.clean(asked), NetworkNameKey.of(asked)));
                return;
            }
            ctx.out().line(naming.name().isEmpty() ? UNNAMED.text() : NAMED.with(naming.name()));
            final String now = NetworkDns.zone(level.getServer(), mainframe.networkUuid());
            if (!now.equals(before)) {
                ctx.out().dim(DOMAIN_NOW.with(now, before));
            }
        }

        /* The name of the machine's network, if it has one. */
        private static Optional<String> nameOf(final CliContext ctx) {
            if (!(ctx.computer().hostBlock() instanceof AbstractComputerBlockEntity computer)
                    || !(computer.getLevel() instanceof ServerLevel level) || computer.networkUuid() == null) {
                return Optional.empty();
            }
            return NetworkNames.of(level.getServer(), computer.networkUuid());
        }
    }

    @TextHolder
    static final class Operation implements ICliCommand {

        private static final int QUERY_LIMIT = 64;
        /* What other databases' prompts are told a statement follows with: sqlcmd's -Q, mysql's -e and psql's -c. */
        private static final Pattern AS_ELSEWHERE = Pattern.compile("^-[QqEeCc]\\s+(?=\\S)");

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.network.iql.summary", "run an IQL statement on the network");
        private static final TextKey USAGE = TextKey.of("jsc.cli.network.iql.usage", "<statement>");
        private static final TextKey USAGE_HINT = TextKey.of("jsc.cli.network.iql.usage_hint",
                "usage: iql <statement>   e.g. iql QUERY items ORDER BY qty DESC");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.network.iql.about", "Runs what follows it on the"
                + " network's engine, exactly as its studio does: one statement, or several with semicolons between"
                + " them. The book Learning IQL teaches the language, and tells what each engine adds to it.");
        private static final TextKey LOOKING = TextKey.of("jsc.cli.network.iql.looking", "QUERY looks and changes"
                + " nothing: QUERY and a table, then WHERE, ORDER BY and LIMIT as they are needed. The stock is the"
                + " table items; operations, servers, hosts, power, jobs and locks are others, and QUERY tables lists"
                + " every one.");
        private static final TextKey DOING = TextKey.of("jsc.cli.network.iql.doing", "SELECT takes items out of the"
                + " network and brings them to you, INSERT puts them in, CRAFT has them made, SEND takes them to"
                + " another network and CREATE JOB leaves a statement at work.");
        private static final TextKey QUERY_EXAMPLE = TextKey.of("jsc.cli.network.iql.example.query",
                "what the network holds the most of");
        private static final TextKey CRAFT_EXAMPLE = TextKey.of("jsc.cli.network.iql.example.craft",
                "asks the network's Crafting Computers for it");
        private static final TextKey JOB_EXAMPLE = TextKey.of("jsc.cli.network.iql.example.job",
                "a job: it runs by itself whenever the stock falls that low");

        @Override public CommandScope scope() {
            return ON_THE_NETWORK;
        }

        /** The language's own name. The words it was typed as before still reach it, as a shell's old names do. */
        @Override public String name() {
            return "iql";
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public List<String> aliases() {
            return List.of("operation", "op", "sql");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text(), LOOKING.text(), DOING.text());
        }

        @Override public List<Example> examples() {
            return List.of(new Example("iql QUERY item, qty FROM items ORDER BY qty DESC", QUERY_EXAMPLE),
                    new Example("iql CRAFT 16 chest", CRAFT_EXAMPLE),
                    new Example("iql CREATE JOB bread AS CRAFT 64 bread WHEN qty(bread) < 64", JOB_EXAMPLE));
        }

        // WHERE qty > 100 compares; it is not the shell's redirection to a file named 100.
        @Override public boolean takesLineAsStatement() {
            return true;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(USAGE_HINT);
                return;
            }
            // The statement as typed: the shell's words have lost the quotes around a name of several words. Whole in
            // quotes, as other shells want it, it is the same one: no statement begins with a quote.
            final String typed = unquoted(AS_ELSEWHERE.matcher(ctx.typed().strip()).replaceFirst(""));
            if (!ctx.computer().onNetwork()) {
                ctx.out().error(NOT_ON_NETWORK);
                return;
            }
            /*
             * What is typed goes to the network's engine as it is, one statement or several with semicolons between
             * them, so a word of that engine's own, a definition or a query is read here exactly as in its studio.
             */
            final List<ICliComputer.StatementResult> answers = ctx.computer().runStatements(typed, QUERY_LIMIT);
            if (answers.isEmpty()) {
                // A comment or a semicolon alone holds no statement to answer.
                ctx.out().error(USAGE_HINT);
                return;
            }
            IqlAnswers.print(ctx.out(), answers);
        }
    }

    /**
     * A remote shell on another machine of the same network, the route that makes a headless rack
     * server administrable from any terminal. {@code ssh} with no argument lists what is reachable;
     * {@code exit} on a connected session comes back to the local shell.
     */
    @TextHolder
    static final class Ssh implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.network.ssh.summary", "open a shell on another computer of this network");
        private static final TextKey USAGE =
                TextKey.of("jsc.cli.network.ssh.usage", "[-p port] [user@]hostname [command]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.network.ssh.about", "Opens a shell on another"
                + " computer: what is typed from there on runs on it, until exit. With a command after the host name it"
                + " runs that one there, prints here what it said and stays on this computer; it works or fails as the"
                + " command did, which && and || go by. Quotes around the command keep its own marks for the other"
                + " computer.");
        private static final TextKey ONE_LINE = TextKey.of("jsc.cli.network.ssh.example.one_line",
                "one command there, its answer here");
        private static final TextKey NO_HOSTS =
                TextKey.of("jsc.cli.network.ssh.no_hosts", "no other computers reachable on this network");
        private static final TextKey REACHABLE = TextKey.of("jsc.cli.network.ssh.reachable", "Reachable hosts:");
        private static final TextKey OFFLINE = TextKey.of("jsc.cli.network.ssh.offline", "(offline)");
        private static final TextKey HOW = TextKey.of("jsc.cli.network.ssh.how",
                "ssh <host name | machine name | node | os> to connect; exit to come back.");
        private static final TextKey PORT_REFUSED = TextKey.of("jsc.cli.network.ssh.port_refused",
                "connect to host %s port %s: Connection refused");
        /* The port sshd listens on, and what a line of the list of machines begins with. */
        private static final String SSH_PORT = "22";
        private static final String INDENT = "  ";

        @Override public CommandScope scope() {
            return ON_THE_NETWORK;
        }

        @Override public String name() {
            return "ssh";
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<Example> examples() {
            return List.of(new Example("ssh atlas \"df -h; uptime\"", ONE_LINE));
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[<host>]", Map.of("host", MachineNames::runningHosts));
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            if (!ctx.hasArgs()) {
                final List<ICliComputer.RemoteHost> hosts = computer.reachableHosts();
                if (hosts.isEmpty()) {
                    ctx.out().error(CliTexts.SAID_BY.with(name(), NO_HOSTS));
                    return;
                }
                ctx.out().line(REACHABLE);
                for (final CliLine row : hostRows(hosts, ctx.out().width())) {
                    ctx.out().line(row);
                }
                ctx.out().blank();
                ctx.out().line(HOW);
                return;
            }
            /*
             * As ssh is typed on a real system: the account before an at sign, -l with one, and -p with a port are
             * all read, and the computer is the word left. There is one account and sshd listens on its own port, so
             * the account is passed over and another port is refused as a closed one is.
             */
            String host = "";
            int i = 0;
            for (; i < ctx.argCount() && host.isEmpty(); i++) {
                final String word = ctx.arg(i);
                if (word.equals("-p")) {
                    final String port = ctx.arg(++i);
                    if (!port.equals(SSH_PORT)) {
                        ctx.out().error(CliTexts.SAID_BY.with(name(), PORT_REFUSED.with(ctx.arg(i + 1), port)));
                        return;
                    }
                } else if (word.equals("-l")) {
                    i++;
                } else if (!word.startsWith("-")) {
                    host = word.substring(word.lastIndexOf('@') + 1);
                }
            }
            if (host.isEmpty()) {
                ctx.out().error(CliTexts.SAID_BY.with(name(), USAGE));
                return;
            }
            if (i < ctx.argCount()) {
                // What follows the host is a line for it to run: no session is opened, and what it says comes back.
                final SecureRun ran = computer.sshRun(host, ctx.rest(i), ctx.out().width());
                ran.lines().forEach(ctx.out()::line);
                if (ran.started() != null) {
                    ctx.out().start(ran.started());
                }
                ctx.out().fail(ran.status());
                return;
            }
            final ICliComputer.OpResult result = computer.sshConnect(host);
            if (result.ok()) {
                ctx.out().ok(result.message());
            } else {
                ctx.out().error(result.message());
            }
        }

        /**
         * The reachable machines, a line each, in columns: the name a player gave it (its host name when it has none),
         * its host name, its address, its node id, what it is and what it runs.
         *
         * <p>They name what the player can actually type: the host name, the machine's own name, its address and its
         * node id all address it. The columns are as wide as what they hold, so every line reads down the same way;
         * pushed to the right edge a run at a time, each line began its figures somewhere else and a long one broke.
         */
        private static List<CliLine> hostRows(final List<ICliComputer.RemoteHost> hosts, final int width) {
            final CliTable table = CliTable.of(false, false, false, false, false, false);
            for (final ICliComputer.RemoteHost host : hosts) {
                final boolean named = !host.name().isEmpty() && !host.name().equalsIgnoreCase(host.hostname());
                table.row(named ? "\"" + host.name() + "\"" : host.hostname(), named ? host.hostname() : "",
                        host.address(), host.nodeId(), host.type(), host.os());
            }
            // Room is kept at the end of a line for the word that marks a machine switched off.
            final int marked = INDENT.length() + OFFLINE.text().english().length();
            final List<String> rows = table.lines(Math.max(1, width - INDENT.length() - marked));
            final List<CliLine> lines = new ArrayList<>(rows.size());
            for (int i = 0; i < rows.size(); i++) {
                final CliLine.Builder line = CliLine.build().add(INDENT + rows.get(i), CliStyle.PLAIN);
                if (!hosts.get(i).running()) {
                    line.add(INDENT, CliStyle.PLAIN).add(OFFLINE, CliStyle.PLAIN);
                }
                lines.add(line.done());
            }
            return lines;
        }
    }
}
