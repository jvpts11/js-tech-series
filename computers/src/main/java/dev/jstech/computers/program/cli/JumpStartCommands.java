/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Solaris JumpStart's server side (computers/docs/design/operating-systems.md): setup_install_server makes this
 * Solarix an install server for its own system, add_install_client names a machine it installs and rm_install_client
 * forgets one, check says whether the rules hold. A machine named boots from the network and is installed with nobody
 * at its keyboard.
 */
@TextHolder
final class JumpStartCommands {

    private static final TextKey SETUP_SUMMARY = TextKey.of("jsc.cli.jumpstart.setup.summary",
            "make this Solarix a JumpStart install server");
    private static final TextKey ADD_SUMMARY = TextKey.of("jsc.cli.jumpstart.add.summary",
            "name a machine for JumpStart to install");
    private static final TextKey ADD_USAGE = TextKey.of("jsc.cli.jumpstart.add.usage",
            "[-c <server>:<dir>] [-p <server>:<dir>] <client> <arch>");
    private static final TextKey RM_SUMMARY = TextKey.of("jsc.cli.jumpstart.rm.summary",
            "stop JumpStart installing a machine");
    private static final TextKey CHECK_SUMMARY = TextKey.of("jsc.cli.jumpstart.check.summary",
            "check the JumpStart rules and write rules.ok");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.jumpstart.about",
            "JumpStart installs this server's own Solarix over the network on each machine named with"
                    + " add_install_client. The machine boots from the network in its firmware, finds this server, and"
                    + " is installed with nobody at its keyboard, as a datacenter of Sun machines was.");
    private static final TextKey COPYING = TextKey.of("jsc.cli.jumpstart.copying",
            "Copying %s Software... Install Server setup complete");
    private static final TextKey ETHERS = TextKey.of("jsc.cli.jumpstart.ethers",
            "Adding Ethernet number for %s to /etc/ethers");
    private static final TextKey BOOTPARAMS = TextKey.of("jsc.cli.jumpstart.bootparams", "updating /etc/bootparams");
    private static final TextKey REMOVED = TextKey.of("jsc.cli.jumpstart.removed", "removing %s from bootparams");
    private static final TextKey NO_SUCH_CLIENT = TextKey.of("jsc.cli.jumpstart.no_such_client",
            "%s: %s is not a client of this install server.");
    private static final TextKey RULES_OK = TextKey.of("jsc.cli.jumpstart.rules_ok",
            "Checking validity of rules... The custom JumpStart configuration is ok.");
    private static final TextKey NOT_SERVER = TextKey.of("jsc.cli.jumpstart.not_server",
            "ERROR: this machine is not an install server; run setup_install_server first.");
    private static final TextKey CLIENTS = TextKey.of("jsc.cli.jumpstart.clients", "Clients: %s");
    private static final TextKey USAGE = TextKey.of("jsc.cli.jumpstart.usage", "usage: %s %s");

    private JumpStartCommands() {
    }

    /** The commands: JumpStart's on Solarix, and Ignis-UX's, the same work under PK-UX's names. */
    static List<ICliCommand> all() {
        return List.of(new Setup("setup_install_server", Platform.SOLARIX),
                new AddClient("add_install_client", Platform.SOLARIX),
                new RemoveClient("rm_install_client", Platform.SOLARIX), new Check(),
                new Setup("make_depots", Platform.PK_UX), new AddClient("add_new_client", Platform.PK_UX),
                new RemoveClient("remove_client", Platform.PK_UX));
    }

    /* The base of the commands: one system's, in the machine group, under one name. */
    private abstract static class JumpStartCommand implements ICliCommand {

        private final String name;
        private final Platform platform;

        JumpStartCommand(final String name, final Platform platform) {
            this.name = name;
            this.platform = platform;
        }

        @Override public CommandScope scope() {
            return CommandScope.on(platform);
        }

        @Override public String name() {
            return name;
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }
    }

    /** setup_install_server: this machine installs its own system on others. */
    static final class Setup extends JumpStartCommand {

        Setup(final String name, final Platform platform) {
            super(name, platform);
        }

        @Override public Text summary() {
            return SETUP_SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer.OpResult done = ctx.computer().jumpStart("setup", "");
            if (done.ok()) {
                ctx.out().line(COPYING.with(ctx.computer().jumpStartSystem()));
            } else {
                ctx.out().error(done.message());
            }
        }
    }

    /** add_install_client: names a machine to install. */
    static final class AddClient extends JumpStartCommand {

        AddClient(final String name, final Platform platform) {
            super(name, platform);
        }

        @Override public Text summary() {
            return ADD_SUMMARY.text();
        }

        @Override public Text usage() {
            return ADD_USAGE.text();
        }

        @Override public void run(final CliContext ctx) {
            if (ctx.computer().jumpStartSystem().isEmpty()) {
                ctx.out().error(NOT_SERVER.text());
                return;
            }
            final List<String> words = new ArrayList<>();
            final List<String> args = ctx.args();
            for (int i = 0; i < args.size(); i++) {
                if (args.get(i).equals("-c") || args.get(i).equals("-p") || args.get(i).equals("-s")) {
                    i++;
                } else if (!args.get(i).equals("\\")) {
                    words.add(args.get(i));
                }
            }
            if (words.isEmpty()) {
                ctx.out().error(USAGE.with(name(), ADD_USAGE.text()));
                return;
            }
            final ICliComputer.OpResult done = ctx.computer().jumpStart("add", words.getFirst());
            if (!done.ok()) {
                ctx.out().error(done.message());
                return;
            }
            ctx.out().line(ETHERS.with(words.getFirst()));
            ctx.out().line(BOOTPARAMS);
        }
    }

    /** rm_install_client: forgets a machine. */
    static final class RemoveClient extends JumpStartCommand {

        RemoveClient(final String name, final Platform platform) {
            super(name, platform);
        }

        @Override public Text summary() {
            return RM_SUMMARY.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("<client>", Map.of("client",
                    there -> Offered.words(there.computer().jumpStartClients())));
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(USAGE.with(name(), "<client>"));
                return;
            }
            final String client = ctx.arg(ctx.argCount() - 1);
            final int named = ctx.computer().jumpStartClients().size();
            final ICliComputer.OpResult done = ctx.computer().jumpStart("remove", client);
            if (!done.ok()) {
                ctx.out().error(done.message());
                return;
            }
            // Taking off a name that was never added leaves the clients as they were.
            if (ctx.computer().jumpStartClients().size() == named) {
                ctx.out().error(NO_SUCH_CLIENT.with(name(), client));
                return;
            }
            ctx.out().line(REMOVED.with(client));
        }
    }

    /** check: the rules hold, and the clients named. */
    static final class Check extends JumpStartCommand {

        Check() {
            super("check", Platform.SOLARIX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return super.available(computer) && !computer.jumpStartSystem().isEmpty();
        }

        @Override public Text summary() {
            return CHECK_SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            ctx.out().line(RULES_OK);
            ctx.out().line(CLIENTS.with(String.join(", ", ctx.computer().jumpStartClients())));
        }
    }
}
