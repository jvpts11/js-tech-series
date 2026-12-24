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
import java.util.List;

/**
 * Pakard's Serviceward at the prompt (computers/docs/design/operating-systems.md): cmapplyconf names a cluster and its
 * nodes in their order, cmmakepkg adds a package, a service the cluster keeps running on the first node that answers,
 * cmdeleteconf forgets the cluster, and cmviewcl shows how its nodes and packages stand.
 */
@TextHolder
final class ServicewardCommands {

    private static final TextKey APPLY_SUMMARY = TextKey.of("jsc.cli.serviceward.apply.summary",
            "name a Serviceward cluster and its nodes");
    private static final TextKey APPLY_USAGE = TextKey.of("jsc.cli.serviceward.apply.usage",
            "<cluster> <node> <node>...");
    private static final TextKey PKG_SUMMARY = TextKey.of("jsc.cli.serviceward.pkg.summary",
            "add a package: a service the cluster keeps running");
    private static final TextKey PKG_USAGE = TextKey.of("jsc.cli.serviceward.pkg.usage", "<service>");
    private static final TextKey DELETE_SUMMARY = TextKey.of("jsc.cli.serviceward.delete.summary",
            "forget the cluster");
    private static final TextKey VIEW_SUMMARY = TextKey.of("jsc.cli.serviceward.view.summary",
            "how the cluster's nodes and packages stand");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.serviceward.about",
            "A package runs on the first node of the cluster's order that answers and has its service installed;"
                    + " when that node falls, the next node with it takes it, and the network reaches it there, its"
                    + " Operations going on from where they were.");
    private static final TextKey APPLIED = TextKey.of("jsc.cli.serviceward.applied",
            "Cluster %s applied: %s nodes.");
    private static final TextKey PACKAGED = TextKey.of("jsc.cli.serviceward.packaged", "Package %s added.");
    private static final TextKey DELETED = TextKey.of("jsc.cli.serviceward.deleted", "Cluster deleted.");
    private static final TextKey NO_CLUSTER = TextKey.of("jsc.cli.serviceward.no_cluster",
            "cmviewcl: no cluster on this node; cmapplyconf makes one.");
    private static final TextKey USAGE = TextKey.of("jsc.cli.serviceward.usage", "usage: %s %s");

    private ServicewardCommands() {
    }

    /** The commands. */
    static List<ICliCommand> all() {
        return List.of(new Apply(), new MakePkg(), new Delete(), new View());
    }

    /* The base: PK-UX's, in the machine group, with the words about Serviceward. */
    private abstract static class ServicewardCommand implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.PK_UX);
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }
    }

    /** cmapplyconf: the cluster's name and nodes. */
    static final class Apply extends ServicewardCommand {

        @Override public String name() {
            return "cmapplyconf";
        }

        @Override public Text summary() {
            return APPLY_SUMMARY.text();
        }

        @Override public Text usage() {
            return APPLY_USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("<cluster> <host>...");
        }

        @Override public void run(final CliContext ctx) {
            final List<String> words = ctx.args().stream().filter(w -> !w.startsWith("-")).toList();
            if (words.size() < 2) {
                ctx.out().error(USAGE.with(name(), APPLY_USAGE.text()));
                return;
            }
            final ICliComputer.OpResult done = ctx.computer().cluster("apply", words);
            if (!done.ok()) {
                ctx.out().error(done.message());
                return;
            }
            ctx.out().line(APPLIED.with(words.getFirst(), words.size() - 1));
        }
    }

    /** cmmakepkg: a package. */
    static final class MakePkg extends ServicewardCommand {

        @Override public String name() {
            return "cmmakepkg";
        }

        @Override public Text summary() {
            return PKG_SUMMARY.text();
        }

        @Override public Text usage() {
            return PKG_USAGE.text();
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(USAGE.with(name(), PKG_USAGE.text()));
                return;
            }
            final ICliComputer.OpResult done = ctx.computer().cluster("package",
                    List.of(ctx.arg(ctx.argCount() - 1)));
            if (!done.ok()) {
                ctx.out().error(done.message());
                return;
            }
            ctx.out().line(PACKAGED.with(ctx.arg(ctx.argCount() - 1)));
        }
    }

    /** cmdeleteconf: the cluster forgotten. */
    static final class Delete extends ServicewardCommand {

        @Override public String name() {
            return "cmdeleteconf";
        }

        @Override public Text summary() {
            return DELETE_SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            ctx.computer().cluster("delete", List.of());
            ctx.out().line(DELETED);
        }
    }

    /** cmviewcl: how the cluster stands. */
    static final class View extends ServicewardCommand {

        @Override public String name() {
            return "cmviewcl";
        }

        @Override public Text summary() {
            return VIEW_SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            final List<String> lines = ctx.computer().clusterLines();
            if (lines.isEmpty()) {
                ctx.out().error(NO_CLUSTER.text());
                return;
            }
            for (final String line : lines) {
                ctx.out().line(line);
            }
        }
    }
}
