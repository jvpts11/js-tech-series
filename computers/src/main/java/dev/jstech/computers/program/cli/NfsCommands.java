/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Solarix's NFS at the prompt (computers/docs/design/operating-systems.md): share puts a folder on the network for
 * the other computers to mount as their own, read and write or read only; unshare takes it off; dfshares lists what a
 * machine shares; showmount -a who has it mounted. The other machines reach a share at /net/host/share, as Solarix's
 * automounter mounts it on the first use; the shares are the computer's own, the same the other systems offer.
 */
@TextHolder
final class NfsCommands {

    private static final TextKey SHARE_SUMMARY = TextKey.of("jsc.cli.nfs.share.summary",
            "share a folder over NFS, or list what is shared");
    private static final TextKey SHARE_USAGE = TextKey.of("jsc.cli.nfs.share.usage", "[-F nfs] [-o rw|ro] <folder>");
    private static final TextKey UNSHARE_SUMMARY = TextKey.of("jsc.cli.nfs.unshare.summary",
            "stop sharing a folder");
    private static final TextKey UNSHARE_USAGE = TextKey.of("jsc.cli.nfs.unshare.usage", "<folder>");
    private static final TextKey DFSHARES_SUMMARY = TextKey.of("jsc.cli.nfs.dfshares.summary",
            "what a machine shares over NFS");
    private static final TextKey SHOWMOUNT_SUMMARY = TextKey.of("jsc.cli.nfs.showmount.summary",
            "who has this machine's shares mounted");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.nfs.about",
            "A shared folder is reached from the other computers of the network at /net/<this host>/<share>, as their"
                    + " own folder, and mounted on its first use. A share stays when the machine restarts; who has it"
                    + " mounted is kept until then.");
    private static final TextKey USAGE = TextKey.of("jsc.cli.nfs.usage", "usage: %s %s");

    private NfsCommands() {
    }

    /** The commands. */
    static List<ICliCommand> all() {
        return List.of(new Share(), new Unshare(), new Dfshares(), new Showmount());
    }

    /* The base of the commands: Solarix's, in the machine group, with the shared words about NFS. */
    private abstract static class NfsCommand implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.SOLARIX);
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        /* A shared folder as this Unix writes a path; it is kept the way the drives have it. */
        protected static String pathOf(final CliContext ctx, final ICliComputer.ShareInfo share) {
            return PosixPath.render(ctx.computer().tree(),
                    DosPath.resolve(DosPath.Location.root(PosixPath.SYSTEM_DRIVE), share.path()));
        }
    }

    /** share: one folder on the network, or the list with no folder named. */
    static final class Share extends NfsCommand {

        @Override public String name() {
            return "share";
        }

        @Override public Text summary() {
            return SHARE_SUMMARY.text();
        }

        @Override public Text usage() {
            return SHARE_USAGE.text();
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = new ArrayList<>(ctx.args());
            final boolean readOnly = args.contains("ro");
            args.removeAll(List.of("-F", "nfs", "-o", "rw", "ro"));
            if (args.isEmpty()) {
                for (final ICliComputer.ShareInfo share : ctx.computer().shares()) {
                    ctx.out().line(String.format(Locale.ROOT, "-  %-24s %s   \"\"", pathOf(ctx, share),
                            share.writable() ? "rw" : "ro"));
                }
                return;
            }
            final ICliComputer.OpResult done = ctx.computer().setConfig("share",
                    args.getLast() + (readOnly ? " read" : " write"));
            if (!done.ok()) {
                ctx.out().error(done.message());
            }
        }
    }

    /** unshare: takes a folder off the network. */
    static final class Unshare extends NfsCommand {

        @Override public String name() {
            return "unshare";
        }

        @Override public Text summary() {
            return UNSHARE_SUMMARY.text();
        }

        @Override public Text usage() {
            return UNSHARE_USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("<share>", Map.of("share", MachineNames::shares));
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(USAGE.with(name(), UNSHARE_USAGE.text()));
                return;
            }
            final ICliComputer.OpResult done = ctx.computer().setConfig("unshare", ctx.arg(ctx.argCount() - 1));
            if (!done.ok()) {
                ctx.out().error(done.message());
            }
        }
    }

    /** dfshares: what this machine, or another named, shares. */
    static final class Dfshares extends NfsCommand {

        @Override public String name() {
            return "dfshares";
        }

        @Override public Text summary() {
            return DFSHARES_SUMMARY.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[<host>]");
        }

        @Override public void run(final CliContext ctx) {
            final String host = ctx.hasArgs() ? ctx.arg(0) : ctx.computer().hostname();
            ctx.out().line("RESOURCE                       SERVER     ACCESS     TRANSPORT");
            final List<ICliComputer.ShareInfo> shares = new ArrayList<>();
            if (host.equalsIgnoreCase(ctx.computer().hostname())) {
                shares.addAll(ctx.computer().shares());
            } else {
                for (final ICliComputer.NetworkShare remote : ctx.computer().networkShares()) {
                    if (remote.hostname().equalsIgnoreCase(host)) {
                        shares.add(remote.share());
                    }
                }
            }
            for (final ICliComputer.ShareInfo share : shares) {
                ctx.out().line(String.format(Locale.ROOT, "%-30s %-10s %-10s %s", host + ":" + pathOf(ctx, share),
                        host, "-", "-"));
            }
        }
    }

    /** showmount -a: who has this machine's shares mounted. */
    static final class Showmount extends NfsCommand {

        @Override public String name() {
            return "showmount";
        }

        @Override public Text summary() {
            return SHOWMOUNT_SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            for (final ICliComputer.ShareInfo share : ctx.computer().shares()) {
                for (final String host : ctx.computer().mountedBy(share.path())) {
                    ctx.out().line(host + ":" + pathOf(ctx, share));
                }
            }
        }
    }
}
