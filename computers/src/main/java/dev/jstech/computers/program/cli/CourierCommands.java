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
import dev.jstech.computers.os.courier.Courier;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;

/**
 * Courier's command on Linux (computers/docs/design/programs.md): {@code courier-play PLAYBOOK -i INVENTORY} reads the
 * playbook and the inventory from this machine's files and runs the plays over the machines of the network the
 * inventory names, all at once, printing each task's result and the recap.
 */
@TextHolder
final class CourierCommands {

    /** The program the command comes with, by its id's path. */
    static final String PROGRAM = "courier";

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.courier.summary",
            "run a playbook over the machines of an inventory");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.courier.about",
            "courier-play site.yml -i machines runs each play over its group of the inventory: install: NAME puts a"
                    + " program on the machines that lack it, file: PATH with content: TEXT writes a file, notify: runs"
                    + " a handler once where something changed. The job is kept for Courier Tower.");
    private static final TextKey USAGE = TextKey.of("jsc.cli.courier.usage",
            "Usage: courier-play PLAYBOOK -i INVENTORY");
    private static final TextKey NO_FILE = TextKey.of("jsc.cli.courier.no_file",
            "ERROR! the file %s could not be read");
    private static final TextKey CANNOT = TextKey.of("jsc.cli.courier.cannot", "ERROR! Courier cannot run here");
    private static final TextKey RAN = TextKey.of("jsc.cli.courier.ran", "Ran in %s min %s s on %s machines at once");
    /* How each kind of output line is printed. */
    private static final Map<Courier.Kind, BiConsumer<CliContext, String>> PRINT = Map.of(
            Courier.Kind.HEAD, (ctx, s) -> ctx.out().line(s + " " + "*".repeat(Math.max(3, 58 - s.length()))),
            Courier.Kind.OK, (ctx, s) -> ctx.out().ok(s),
            Courier.Kind.CHANGED, (ctx, s) -> ctx.out().warn(s),
            Courier.Kind.UNREACHABLE, (ctx, s) -> ctx.out().error(s),
            Courier.Kind.FAILED, (ctx, s) -> ctx.out().error(s),
            Courier.Kind.NOTE, (ctx, s) -> ctx.out().dim(s));

    private CourierCommands() {
    }

    /** The commands. */
    static List<ICliCommand> all() {
        return List.of(new CourierPlay());
    }

    /* A path typed from {@code here} as it reads from the root. */
    private static String absolute(final String here, final String typed) {
        if (typed.startsWith("/") || typed.startsWith("~")) {
            return typed;
        }
        return (here.endsWith("/") ? here : here + "/") + typed;
    }

    /** courier-play: the playbook, then its inventory after -i. */
    static final class CourierPlay implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        /* On Linux only, and only where Courier is installed; the id is made past the platform's check. */
        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer)
                    && computer.hasProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, PROGRAM));
        }

        @Override public String name() {
            return "courier-play";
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
            return at.following("<file> -i <file>");
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            String playbook = "";
            String inventory = "";
            for (int i = 0; i < args.size(); i++) {
                if ((args.get(i).equals("-i") || args.get(i).equals("--inventory")) && i + 1 < args.size()) {
                    inventory = args.get(++i);
                } else if (!args.get(i).startsWith("-")) {
                    playbook = args.get(i);
                }
            }
            if (playbook.isEmpty() || inventory.isEmpty()) {
                ctx.out().line(USAGE);
                return;
            }
            final ICliComputer.FsResult book = ctx.computer().readFile(PosixPath.typed(ctx.computer(), playbook));
            if (!book.ok()) {
                ctx.out().error(GameText.resolve(NO_FILE.with(playbook)));
                return;
            }
            final ICliComputer.FsResult machines = ctx.computer().readFile(
                    PosixPath.typed(ctx.computer(), inventory));
            if (!machines.ok()) {
                ctx.out().error(GameText.resolve(NO_FILE.with(inventory)));
                return;
            }
            // The job keeps where its files are from the root, so Courier Tower can run it again from anywhere.
            final String here = PosixPath.render(ctx.computer().tree(), ctx.computer().currentLocation());
            final Courier.Run run = ctx.computer().courier(absolute(here, playbook), GameText.resolve(book.message()),
                    absolute(here, inventory), GameText.resolve(machines.message()));
            if (run == null) {
                ctx.out().error(CANNOT);
                return;
            }
            for (final Courier.Line line : run.output()) {
                PRINT.get(line.kind()).accept(ctx, line.text());
            }
            final int seconds = run.job().seconds();
            ctx.out().dim(RAN.with(seconds / 60, seconds % 60, run.job().hosts().size()));
        }
    }
}
