/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * {@code passwd --admin}: the password a server's admin gives, which a Cluster Manager must type to take the server
 * into its groups (computers/docs/design/servers-and-racks.md); with none given, the server takes anyone's management
 * again.
 */
@TextHolder
public final class PasswdCommand implements ICliCommand {

    private static final String NAME = "passwd";
    private static final TextKey SUMMARY = TextKey.of("jsc.cli.passwd.summary",
            "set the admin password a Cluster Manager must give to manage this server");
    private static final TextKey USAGE = TextKey.of("jsc.cli.passwd.usage", "--admin [password]");

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.NETWORK;
    }

    @Override
    public Text summary() {
        return SUMMARY.text();
    }

    @Override
    public Text usage() {
        return USAGE.text();
    }

    @Override
    public Offered next(final WordAt at) {
        return at.following("--admin [<password>]");
    }

    @Override
    public CommandScope scope() {
        return CommandScope.on(CommandScope.UNIX_SYSTEMS);
    }

    @Override
    public void run(final CliContext ctx) {
        SupercomputerShell.passwd(ctx, NAME, USAGE.text());
    }
}
