/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * A command of the network's on a Frames that is on no network.
 *
 * <p>The commands themselves are there only on a machine with a network under it, so without one their names fell
 * through to "is not recognized", as if the system had never heard of them. A real one has them all the same, and
 * each says what it finds: the adapter with its cable out, a packet that cannot leave. These answer for the names
 * while the network is gone and step aside the moment it is back.
 *
 * <p>Each is the same command by the same name, so it has no page and no scope of its own: it is only ever found on
 * the machine that is off its network.
 */
@TextHolder
final class DosOfflineCommand implements ICliCommand {

    private final String name;
    private final Consumer<CliContext> answer;

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.offline.summary",
            "needs the network, and this computer is on none");
    /* What the system says of anything that has to go out over a wire that leads nowhere. */
    private static final TextKey UNREACHABLE = TextKey.of("jsc.cli.dos.offline.unreachable",
            "System error 1231 has occurred.");
    private static final TextKey LOCATION = TextKey.of("jsc.cli.dos.offline.location",
            "The network location cannot be reached: this computer's network cable is unplugged.");
    private static final TextKey PING_USAGE = TextKey.of("jsc.cli.dos.offline.ping_usage", "Usage: ping target_name");
    private static final TextKey NO_NAME = TextKey.of("jsc.cli.dos.offline.no_name",
            "Unable to resolve target system name %s.");
    private static final TextKey NO_SERVER = TextKey.of("jsc.cli.dos.offline.no_server",
            "*** Default servers are not available");
    private static final int PINGS = 4;
    private static final String STATEMENTS = "iql";

    private DosOfflineCommand(final String name, final Consumer<CliContext> answer) {
        this.name = name;
        this.answer = answer;
    }

    /** One for each command of a Frames that is there only on a network. */
    static List<ICliCommand> all() {
        return List.of(new DosOfflineCommand("ipconfig", DosOfflineCommand::ipconfig),
                new DosOfflineCommand("ping", DosOfflineCommand::ping),
                new DosOfflineCommand("tracert", DosOfflineCommand::tracert),
                new DosOfflineCommand("nslookup", ctx -> ctx.out().error(NO_SERVER)),
                new DosOfflineCommand("netstat", DosOfflineCommand::netstat),
                new DosOfflineCommand("interac", DosOfflineCommand::unreachable),
                new DosOfflineCommand(STATEMENTS, DosOfflineCommand::unreachable),
                new DosOfflineCommand("ssh", DosOfflineCommand::unreachable));
    }

    @Override
    public CommandScope scope() {
        return CommandScope.NOWHERE;
    }

    @Override
    public boolean available(final ICliComputer computer) {
        return computer.platform() == Platform.FRAMES && !computer.onNetwork();
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.NETWORK;
    }

    @Override
    public Text summary() {
        return SUMMARY.text();
    }

    /* A statement typed after iql is still a statement: its > compares, and must not write over a file on the way. */
    @Override
    public boolean takesLineAsStatement() {
        return this.name.equals(STATEMENTS);
    }

    @Override
    public void run(final CliContext ctx) {
        this.answer.accept(ctx);
    }

    /* The adapter with nothing at the other end of its wire. What these print is the tool's own table. */
    private static void ipconfig(final CliContext ctx) {
        ctx.out().blank();
        ctx.out().line("Frames IP Configuration");
        ctx.out().blank();
        if (ctx.hasArgs() && ctx.arg(0).toLowerCase(Locale.ROOT).equals("/all")) {
            ctx.out().line("   Host Name . . . . . . . . . . . . : " + ctx.computer().hostname());
            ctx.out().blank();
        }
        ctx.out().line("Ethernet adapter Ethernet:");
        ctx.out().blank();
        ctx.out().line("   Media State . . . . . . . . . . . : Media disconnected");
        ctx.out().line("   Connection-specific DNS Suffix  . :");
    }

    private static void ping(final CliContext ctx) {
        if (!ctx.hasArgs()) {
            ctx.out().error(PING_USAGE);
            return;
        }
        final String asked = ctx.arg(ctx.argCount() - 1);
        // Only an address can be asked at all with no name server to tell what a name is.
        if (!asked.chars().allMatch(c -> c == '.' || c == ':' || Character.digit(c, 16) >= 0)) {
            ctx.out().error("Ping request could not find host " + asked + ". Please check the name and try again.");
            return;
        }
        ctx.out().blank();
        ctx.out().line("Pinging " + asked + " with 32 bytes of data:");
        for (int i = 0; i < PINGS; i++) {
            ctx.out().error("PING: transmit failed. General failure.");
        }
        ctx.out().blank();
        ctx.out().line("Ping statistics for " + asked + ":");
        ctx.out().line("    Packets: Sent = " + PINGS + ", Received = 0, Lost = " + PINGS + " (100% loss),");
    }

    private static void tracert(final CliContext ctx) {
        if (!ctx.hasArgs()) {
            ctx.out().error(CliTexts.USAGE.with("tracert", "target_name"));
            return;
        }
        ctx.out().error(NO_NAME.with(ctx.arg(ctx.argCount() - 1)));
    }

    private static void netstat(final CliContext ctx) {
        ctx.out().blank();
        ctx.out().line("Active Connections");
        ctx.out().blank();
        ctx.out().line("  Proto  Local Address          Foreign Address        State");
    }

    private static void unreachable(final CliContext ctx) {
        ctx.out().error(UNREACHABLE);
        ctx.out().blank();
        ctx.out().error(LOCATION);
    }
}
