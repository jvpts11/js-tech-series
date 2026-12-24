/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.harbor.HarborImages;
import dev.jstech.computers.os.helm.HelmClock;
import dev.jstech.computers.os.helm.HelmPlan;
import dev.jstech.computers.os.helm.Helmsman;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;

/**
 * Helmsman's command on Linux (computers/docs/design/virtual-machines.md): {@code init} makes this machine a cluster's
 * control plane and {@code join} takes a machine of the network in as a node; {@code get}, {@code top} show the nodes,
 * pods and deployments; {@code create}, {@code scale} and {@code delete} change the deployments.
 */
@TextHolder
final class HelmsmanCommands {

    /** The program the command comes with, by its id's path. */
    static final String PROGRAM = "helmsman";

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.helmsman.summary",
            "run deployments over a cluster of the network's machines");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.helmsman.about",
            "helmsman init makes this machine the control plane; join NODE takes a machine of the network in. get"
                    + " nodes|pods [-o wide]|deployments and top nodes show the cluster; create deployment NAME"
                    + " --image=IMAGE [--replicas=N], scale deployment NAME --replicas=N and delete deployment|node"
                    + " NAME change it. When a node stops answering, its pods move to the nodes that do.");
    private static final TextKey USAGE = TextKey.of("jsc.cli.helmsman.usage",
            "Usage: helmsman init|join|get|top|create|scale|delete ...");
    private static final TextKey NO_CLUSTER = TextKey.of("jsc.cli.helmsman.no_cluster",
            "The connection to the server was refused: this machine is no control plane (helmsman init).");
    private static final TextKey NO_RESOURCES = TextKey.of("jsc.cli.helmsman.no_resources",
            "No resources found in default namespace.");
    private static final TextKey MOVED = TextKey.of("jsc.cli.helmsman.moved", "moved from %s");
    /* The verbs, each its work. */
    private static final Map<String, BiConsumer<CliContext, List<String>>> VERBS = Map.of(
            "init", (ctx, args) -> say(ctx, ctx.computer().helm(Helmsman.Verb.INIT, "", "", 0)),
            "join", (ctx, args) -> say(ctx, ctx.computer().helm(Helmsman.Verb.JOIN, word(args, 1), "", 0)),
            "get", HelmsmanCommands::get,
            "top", HelmsmanCommands::top,
            "create", (ctx, args) -> say(ctx, ctx.computer().helm(Helmsman.Verb.CREATE, word(args, 2),
                    option(args, "--image"), Math.max(1, number(option(args, "--replicas"), 1)))),
            "scale", HelmsmanCommands::scale,
            "delete", (ctx, args) -> say(ctx, ctx.computer().helm(word(args, 1).startsWith("node")
                    ? Helmsman.Verb.REMOVE_NODE : Helmsman.Verb.DELETE, word(args, 2), "", 0)));

    private HelmsmanCommands() {
    }

    /** The commands. */
    static List<ICliCommand> all() {
        return List.of(new HelmsmanCommand());
    }

    private static String age(final long since, final long now) {
        return HelmClock.age(since, now);
    }

    private static void get(final CliContext ctx, final List<String> args) {
        final Helmsman.View view = ctx.computer().helmView();
        if (view.nodes().isEmpty()) {
            ctx.out().error(NO_CLUSTER);
            return;
        }
        final String what = word(args, 1);
        final long now = ctx.computer().gameTime();
        if (what.startsWith("node")) {
            ctx.out().line(String.format(Locale.ROOT, "%-9s %-11s %-16s %-6s %s", "NAME", "STATUS", "ROLES", "AGE",
                    "VERSION"));
            for (final Helmsman.NodeRow node : view.nodes()) {
                final String row = String.format(Locale.ROOT, "%-9s %-11s %-16s %-6s %s", node.name(),
                        node.ready() ? "Ready" : "NotReady", node.controlPlane() ? "control-plane" : "<none>",
                        age(node.joinedAt(), now), Helmsman.VERSION);
                if (node.ready()) {
                    ctx.out().line(row);
                } else {
                    ctx.out().error(row);
                }
            }
        } else if (what.startsWith("pod")) {
            pods(ctx, view, args.contains("wide"));
        } else if (what.startsWith("deploy")) {
            if (view.deployments().isEmpty()) {
                ctx.out().line(NO_RESOURCES);
                return;
            }
            ctx.out().line(String.format(Locale.ROOT, "%-12s %-7s %-17s %s", "NAME", "READY", "IMAGE", "AGE"));
            for (final HelmPlan.Deployment d : view.deployments()) {
                final long ready = view.pods().stream().filter(p -> p.deployment().equals(d.name()) && p.ready())
                        .count();
                ctx.out().line(String.format(Locale.ROOT, "%-12s %-7s %-17s %s", d.name(), ready + "/" + d.replicas(),
                        d.image(), age(d.createdAt(), now)));
            }
        } else {
            ctx.out().line(USAGE);
        }
    }

    private static void pods(final CliContext ctx, final Helmsman.View view, final boolean wide) {
        if (view.pods().isEmpty()) {
            ctx.out().line(NO_RESOURCES);
            return;
        }
        ctx.out().line(String.format(Locale.ROOT, "%-24s %-6s %-10s %-9s %s", "NAME", "READY", "STATUS", "RESTARTS",
                wide ? "NODE" : ""));
        for (final HelmPlan.Pod pod : view.pods()) {
            final String row = String.format(Locale.ROOT, "%-24s %-6s %-10s %-9s %s", pod.name(),
                    pod.ready() ? "1/1" : "0/1", pod.ready() ? "Running" : "Pending", "0", wide ? pod.node() : "");
            if (!pod.ready()) {
                ctx.out().error(row);
            } else if (wide && !pod.movedFrom().isEmpty()) {
                ctx.out().warn(row + "  " + GameText.resolve(MOVED.with(pod.movedFrom())));
            } else {
                ctx.out().line(row);
            }
        }
    }

    private static void top(final CliContext ctx, final List<String> args) {
        final Helmsman.View view = ctx.computer().helmView();
        if (view.nodes().isEmpty()) {
            ctx.out().error(NO_CLUSTER);
            return;
        }
        ctx.out().line(String.format(Locale.ROOT, "%-9s %-8s %s", "NAME", "CPU%", "MEMORY%"));
        for (final Helmsman.NodeRow node : view.nodes()) {
            if (!node.ready()) {
                ctx.out().error(String.format(Locale.ROOT, "%-9s %s", node.name(), "<unknown>"));
                continue;
            }
            final String row = String.format(Locale.ROOT, "%-9s %-8s %s", node.name(), node.cpuPercent() + " %",
                    node.memPercent() + " %");
            if (node.cpuPercent() >= 60) {
                ctx.out().warn(row);
            } else {
                ctx.out().line(row);
            }
        }
    }

    /* scale: the copies asked for, and nothing done for a count missing or not a number, never a quiet one. */
    private static void scale(final CliContext ctx, final List<String> args) {
        final int replicas = number(option(args, "--replicas"), -1);
        if (replicas < 0) {
            ctx.out().error(USAGE);
            return;
        }
        say(ctx, ctx.computer().helm(Helmsman.Verb.SCALE, word(args, 2), "", replicas));
    }

    private static void say(final CliContext ctx, final ICliComputer.OpResult result) {
        if (result.ok()) {
            ctx.out().ok(result.message());
        } else {
            ctx.out().error(result.message());
        }
    }

    /* The word at {@code at}, past any option, or empty. */
    private static String word(final List<String> args, final int at) {
        final List<String> words = new ArrayList<>();
        for (final String a : args) {
            if (!a.startsWith("-")) {
                words.add(a);
            }
        }
        return at < words.size() ? words.get(at) : "";
    }

    /* The value of {@code --name=value}, or of {@code --name value}; empty when absent. */
    private static String option(final List<String> args, final String name) {
        for (int i = 0; i < args.size(); i++) {
            final String a = args.get(i);
            if (a.startsWith(name + "=")) {
                return a.substring(name.length() + 1);
            }
            if (a.equals(name) && i + 1 < args.size()) {
                return args.get(i + 1);
            }
        }
        return "";
    }

    private static int number(final String text, final int fallback) {
        try {
            return Integer.parseInt(text.strip());
        } catch (final NumberFormatException e) {
            return fallback;
        }
    }

    /** helmsman: the cluster's one command, its first word the verb. */
    static final class HelmsmanCommand implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        /* On Linux only, and only where Helmsman is installed; the id is made past the platform's check. */
        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer)
                    && computer.hasProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, PROGRAM));
        }

        @Override public String name() {
            return "helmsman";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public Offered next(final WordAt at) {
            return at.following("init | join <host> | get nodes|deployments | get pods [-o wide] | top nodes | create"
                    + " deployment <name> --image=<image> [--replicas=<n>] | scale deployment <deployment>"
                    + " --replicas=<n> | delete deployment <deployment> | delete node <node>", Map.of(
                    "image", there -> Offered.words(HarborImages.ALL.stream().map(HarborImages.Image::ref).toList()),
                    "deployment", there -> Offered.words(there.computer().helmView().deployments().stream()
                            .map(HelmPlan.Deployment::name).toList()),
                    "node", there -> Offered.words(there.computer().helmView().nodes().stream()
                            .map(Helmsman.NodeRow::name).toList())));
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            final BiConsumer<CliContext, List<String>> verb = args.isEmpty() ? null : VERBS.get(args.getFirst());
            if (verb == null) {
                ctx.out().line(USAGE);
                return;
            }
            verb.accept(ctx, args);
        }
    }
}
