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
import dev.jstech.computers.program.iql.IqlParseResult;
import dev.jstech.computers.program.iql.IqlParser;
import dev.jstech.core.persistence.NetworkNameKey;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.text.TextLists;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
        private static final TextKey USAGE = TextKey.of("jsc.cli.network.net.usage", "[name [\"<new name>\"]]");
        private static final TextKey ONLY_MAINFRAME = TextKey.of("jsc.cli.network.net.only_mainframe",
                "only the network's Mainframe names it");
        private static final TextKey NAMED = TextKey.of("jsc.cli.network.net.named", "the network is named %s");
        private static final TextKey UNNAMED = TextKey.of("jsc.cli.network.net.unnamed",
                "the network has no name now");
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

        @Override public void run(final CliContext ctx) {
            final ICliComputer.NetSummary n = ctx.computer().network();
            if (!n.linked()) {
                ctx.out().error(NOT_ON_NETWORK);
                return;
            }
            if (ctx.hasArgs() && "name".equalsIgnoreCase(ctx.arg(0))) {
                name(ctx);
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
            final NetworkNames.Naming naming = NetworkNames.name(level.getServer(), mainframe.networkUuid(), asked);
            if (naming.refused()) {
                ctx.out().error(TAKEN.with(NetworkNames.clean(asked), NetworkNameKey.of(asked)));
                return;
            }
            ctx.out().line(naming.name().isEmpty() ? UNNAMED.text() : NAMED.with(naming.name()));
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

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.network.iql.summary", "run an IQL statement on the network");
        private static final TextKey USAGE = TextKey.of("jsc.cli.network.iql.usage", "<statement>");
        private static final TextKey USAGE_HINT = TextKey.of("jsc.cli.network.iql.usage_hint",
                "usage: iql <statement>   e.g. iql SELECT 64 Cobblestone");
        private static final TextKey SYNTAX = TextKey.of("jsc.cli.network.iql.syntax", "syntax: %s");
        private static final TextKey NO_ROWS = TextKey.of("jsc.cli.network.iql.no_rows", "no rows");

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
            final String statement = unquoted(ctx.typed());
            final IqlParseResult parsed = IqlParser.tryParse(statement);
            if (!parsed.ok()) {
                ctx.out().error(SYNTAX.with(parsed.error()));
                return;
            }
            final boolean read = parsed.isRead();
            if (read && !ctx.computer().onNetwork()) {
                ctx.out().error(NOT_ON_NETWORK);
                return;
            }
            /*
             * The whole statement goes to the network's engine, so a definition (a view, a procedure, a job) is
             * answered here exactly as in the studio, instead of being parsed as an action it is not.
             */
            final ICliComputer.StatementResult outcome = ctx.computer().runStatement(statement, QUERY_LIMIT);
            if (!outcome.ok()) {
                ctx.out().error(outcome.said());
                return;
            }
            if (!read) {
                ctx.out().styled(outcome.said(), CliStyle.OK);
                return;
            }
            if (outcome.waitTicks() > 0) {
                // A big query holds the prompt for its time, then answers: the rows are laid out now, shown then.
                final CliOutput held = new CliOutput(ctx.out().width());
                rows(held, outcome);
                ctx.out().start(new WaitedAnswer(outcome.running(), outcome.said(), held.lines(),
                        outcome.waitTicks()));
                return;
            }
            rows(ctx.out(), outcome);
        }

        /* The rows of a read as the prompt lists them, or that there were none. */
        private static void rows(final CliOutput out, final ICliComputer.StatementResult outcome) {
            if (outcome.rows().isEmpty()) {
                out.dim(NO_ROWS);
                return;
            }
            for (final ICliComputer.StoredItem item : outcome.rows()) {
                out.row(item.detail().isEmpty() ? item.name()
                                : TextLists.join(" · ", List.of(item.name(), item.detail())),
                        Text.literal(CliText.group(item.quantity())));
            }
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
        private static final TextKey USAGE = TextKey.of("jsc.cli.network.ssh.usage", "[hostname]");
        private static final TextKey NO_HOSTS =
                TextKey.of("jsc.cli.network.ssh.no_hosts", "no other computers reachable on this network");
        private static final TextKey REACHABLE = TextKey.of("jsc.cli.network.ssh.reachable", "Reachable hosts:");
        private static final TextKey NODE = TextKey.of("jsc.cli.network.ssh.node", "node %s");
        private static final TextKey OFFLINE = TextKey.of("jsc.cli.network.ssh.offline", "(offline)");
        private static final TextKey HOW = TextKey.of("jsc.cli.network.ssh.how",
                "ssh <host name | machine name | node | os> to connect; exit to come back.");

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

        @Override public void run(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            if (!ctx.hasArgs()) {
                final List<ICliComputer.RemoteHost> hosts = computer.reachableHosts();
                if (hosts.isEmpty()) {
                    ctx.out().error(CliTexts.SAID_BY.with(name(), NO_HOSTS));
                    return;
                }
                ctx.out().line(REACHABLE);
                for (final ICliComputer.RemoteHost host : hosts) {
                    ctx.out().line(hostRow(host, ctx.out().width()));
                }
                ctx.out().blank();
                ctx.out().line(HOW);
                return;
            }
            final ICliComputer.OpResult result = computer.sshConnect(ctx.arg(0));
            if (result.ok()) {
                ctx.out().ok(result.message());
            } else {
                ctx.out().error(result.message());
            }
        }

        /**
         * One reachable machine, the name a player gave it on the left (its host name when it has none) and the rest
         * pushed to the right edge: its host name, its address, its node id, what it is.
         *
         * <p>It names what the player can actually type: the host name, the machine's own name, its address and its
         * node id all address it. Put together a run at a time rather than as one sentence, because only two of its
         * words are words to translate and the rest are the machine's own names.
         */
        private static CliLine hostRow(final ICliComputer.RemoteHost host, final int width) {
            final List<CliSpan> spans = new ArrayList<>();
            final boolean named = !host.name().isEmpty() && !host.name().equalsIgnoreCase(host.hostname());
            spans.add(CliSpan.plain(named ? "  \"" + host.name() + "\"" : "  " + host.hostname()));
            spans.add(CliSpan.fill(width, true));
            if (named) {
                spans.add(CliSpan.plain(host.hostname() + "  "));
            }
            if (!host.address().isEmpty()) {
                spans.add(CliSpan.plain(host.address() + "  "));
            }
            spans.add(CliSpan.plain(NODE.with(host.nodeId())));
            spans.add(CliSpan.plain("  " + host.type()));
            if (!host.os().isEmpty()) {
                spans.add(CliSpan.plain("  " + host.os()));
            }
            if (!host.running()) {
                spans.add(CliSpan.plain("  "));
                spans.add(CliSpan.plain(OFFLINE.text()));
            }
            return new CliLine(spans);
        }
    }
}
