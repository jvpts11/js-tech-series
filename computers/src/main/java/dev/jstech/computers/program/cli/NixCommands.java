/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.gui.help.HelpViews;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.nix.INixTools;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The tools of a NixOS machine (computers/docs/design/nixos.md): {@code nixos-rebuild}, which makes the machine what
 * its configuration says, {@code nixos-generate-config}, which writes that configuration down, {@code nix-shell}, which
 * has a program for a moment, {@code nix-collect-garbage}, which lets go of old generations, and {@code nixos-help}.
 */
public final class NixCommands {

    private NixCommands() {
    }

    /** All of them, for the shells of the Unix family. */
    public static List<ICliCommand> all() {
        return List.of(new Rebuild(), new GenerateConfig(), new Shell(), new CollectGarbage(), new Help());
    }

    /** What each of them has in common: it is NixOS's alone, and answers through the machine. */
    private abstract static class Tool implements ICliCommand {

        @Override
        public CommandScope scope() {
            return CommandScope.on(Platform.LINUX).forManager(PackageManagerKind.NIX);
        }

        @Override
        public boolean available(final ICliComputer computer) {
            return computer.nix() != null;
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.SOFTWARE;
        }

        /** Prints what came of it, and leaves in front of the prompt what goes on working. */
        static void answer(final CliContext ctx, final INixTools.Answer answer) {
            answer.lines().forEach(ctx.out()::line);
            if (answer.tool() != null) {
                ctx.out().start(answer.tool());
            }
        }
    }

    /** {@code nixos-rebuild}. */
    @TextHolder
    static final class Rebuild extends Tool {

        private static final String GENERATIONS = "list-generations";
        private static final String ROLLBACK = "--rollback";
        private static final TextKey SUMMARY = TextKey.of("jsc.cli.nixos_rebuild.summary",
                "make the machine what its configuration says");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.nixos_rebuild.about", "Reads"
                + " /etc/nixos/configuration.nix whole, brings what it asks for from the Mirror and makes the machine"
                + " that. Each build is kept as a generation, which the boot menu lists. If anything in the file is"
                + " wrong it says where, and the machine stays as it was.");
        private static final TextKey SWITCH =
                TextKey.of("jsc.cli.nixos_rebuild.switch", "builds it, keeps it and makes it the machine now");
        private static final TextKey BOOT =
                TextKey.of("jsc.cli.nixos_rebuild.boot", "keeps it for the next time the machine starts");
        private static final TextKey TEST =
                TextKey.of("jsc.cli.nixos_rebuild.test", "makes it the machine now, and forgets it when it restarts");
        private static final TextKey BUILD = TextKey.of("jsc.cli.nixos_rebuild.build", "only builds it");
        private static final TextKey DRY =
                TextKey.of("jsc.cli.nixos_rebuild.dry", "says what would change, and changes nothing");
        private static final TextKey BACK =
                TextKey.of("jsc.cli.nixos_rebuild.back", "goes back to the generation before");
        private static final TextKey LIST =
                TextKey.of("jsc.cli.nixos_rebuild.list", "lists the generations, and what changed in each");

        @Override
        public String name() {
            return "nixos-rebuild";
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        /** Its words, typed as they are in every language. */
        @Override
        public Text usage() {
            return Text.literal("switch | boot | test | build | dry-activate [--rollback] | list-generations");
        }

        @Override
        public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override
        public List<Option> options() {
            return List.of(new Option("switch", SWITCH), new Option("boot", BOOT), new Option("test", TEST),
                    new Option("build", BUILD), new Option("dry-activate", DRY), new Option(ROLLBACK, BACK),
                    new Option(GENERATIONS, LIST));
        }

        @Override
        public List<String> seeAlso() {
            return List.of("nixos-generate-config", "nix-shell", "nix-collect-garbage", "nixos-help");
        }

        @Override
        public void run(final CliContext ctx) {
            final INixTools nix = ctx.computer().nix();
            final boolean back = ctx.args().contains(ROLLBACK);
            final String action = ctx.args().stream().filter(word -> !word.startsWith("-")).findFirst().orElse("");
            if (nix != null && action.equals(GENERATIONS)) {
                answer(ctx, nix.generations());
            } else if (nix != null && INixTools.ACTIONS.contains(action)) {
                answer(ctx, nix.rebuild(action, back));
            } else {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
        }
    }

    /** {@code nixos-generate-config}. */
    @TextHolder
    static final class GenerateConfig extends Tool {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.nixos_generate_config.summary",
                "write down what the machine is made of");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.nixos_generate_config.about", "Writes"
                + " /etc/nixos/hardware-configuration.nix again from the machine's own hardware, and a"
                + " configuration.nix of what the machine is now when there is none. One that is there is left alone.");

        @Override
        public String name() {
            return "nixos-generate-config";
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override
        public void run(final CliContext ctx) {
            answer(ctx, ctx.computer().nix().writeConfiguration());
        }
    }

    /** {@code nix-shell -p}. */
    @TextHolder
    static final class Shell extends Tool {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.nix_shell.summary", "have a program until you leave the shell");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.nix_shell.about", "Brings the programs named and"
                + " starts a shell that has them. exit leaves it and takes them off again: the machine and its"
                + " configuration are not changed.");
        private static final TextKey USAGE = TextKey.of("jsc.cli.nix_shell.usage", "-p <program>...");
        private static final TextKey EXAMPLE =
                TextKey.of("jsc.cli.nix_shell.example", "Emacs, for as long as the shell is open");

        @Override
        public String name() {
            return "nix-shell";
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
        public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override
        public List<Example> examples() {
            return List.of(new Example("nix-shell -p emacs", EXAMPLE));
        }

        @Override
        public Offered next(final WordAt at) {
            return Offered.words(at.computer().packagesAvailable().stream()
                    .map(ICliComputer.PackageInfo::name).toList());
        }

        @Override
        public void run(final CliContext ctx) {
            final List<String> programs = ctx.args().stream().filter(word -> !word.startsWith("-")).toList();
            if (programs.isEmpty()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            // What the system has already is in the shell it opens too: only the rest is asked of the store.
            answer(ctx, ctx.computer().nix().shell(programs.stream().filter(name -> !here(ctx, name)).toList()));
        }

        private static boolean here(final CliContext ctx, final String name) {
            final ICliCommand command = ctx.shell().find(name, ctx.computer());
            return command != null && command.available(ctx.computer());
        }
    }

    /** {@code nix-collect-garbage}. */
    @TextHolder
    static final class CollectGarbage extends Tool {

        private static final Pattern DAYS = Pattern.compile("([0-9]{1,6})d");
        private static final String OLDER_THAN = "--delete-older-than";
        private static final TextKey SUMMARY = TextKey.of("jsc.cli.nix_collect_garbage.summary",
                "give back the disk that old generations hold");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.nix_collect_garbage.about", "Every generation keeps"
                + " its programs on the disk, so that it can be started again. This deletes the generations you ask"
                + " it to and what only they needed. The one that runs and the one that starts are always kept.");
        private static final TextKey ALL = TextKey.of("jsc.cli.nix_collect_garbage.all", "every old generation goes");
        private static final TextKey OLDER = TextKey.of("jsc.cli.nix_collect_garbage.older",
                "those built more than that many days ago go, as 7d");

        @Override
        public String name() {
            return "nix-collect-garbage";
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public Text usage() {
            return Text.literal("[-d | --delete-older-than <N>d]");
        }

        @Override
        public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override
        public List<Option> options() {
            return List.of(new Option("-d", ALL), new Option(OLDER_THAN + " <N>d", OLDER));
        }

        @Override
        public void run(final CliContext ctx) {
            int older = -1;
            for (int i = 0; i < ctx.argCount(); i++) {
                final String word = ctx.arg(i);
                final Matcher days = DAYS.matcher(i + 1 < ctx.argCount() ? ctx.arg(i + 1) : "");
                if (word.equals("-d") || word.equals("--delete-old")) {
                    older = 0;
                } else if (word.equals(OLDER_THAN) && days.matches()) {
                    older = Integer.parseInt(days.group(1));
                    i++;
                } else {
                    ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                    return;
                }
            }
            answer(ctx, ctx.computer().nix().collect(older));
        }
    }

    /** {@code nixos-help}: the manual's page on the machine's own file. */
    @TextHolder
    static final class Help extends Tool implements CliShell.IHandOver {

        private static final String PAGE = "jsc:nixos_configuration";
        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.nixos_help.summary", "read about configuration.nix and its options");

        @Override
        public String name() {
            return "nixos-help";
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.HELP;
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public String fileOf(final ICliComputer computer, final List<String> args) {
            return HelpViews.manual(PAGE);
        }

        @Override
        public void run(final CliContext ctx) {
            // The page has the terminal; there is nothing to print.
        }
    }
}
