/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.shell.IShellCall;
import dev.jstech.computers.api.shell.IShellCommand;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Another mod's command (computers/docs/design/api.md), run by the shell as one of its own. */
public final class AddonShellCommand implements ICliCommand {

    /** What stands between a terminal program's id and what it is told, in the name the terminal is handed over on. */
    public static final char ARGUMENT = '|';

    private final IShellCommand command;

    private static final int MOST_ARGUMENT = 256;

    public AddonShellCommand(final IShellCommand command) {
        this.command = command;
    }

    @Override
    public String name() {
        return command.name();
    }

    @Override
    public List<String> aliases() {
        return command.aliases();
    }

    @Override
    public Text summary() {
        return command.summary();
    }

    @Override
    public Text usage() {
        return command.manual().usage();
    }

    @Override
    public List<Text> description() {
        return command.manual().description();
    }

    @Override
    public List<Option> options() {
        return command.manual().options().stream().map(each -> new Option(each.typed(), each.what())).toList();
    }

    @Override
    public List<Example> examples() {
        return command.manual().examples().stream().map(each -> new Example(each.typed(), each.what())).toList();
    }

    @Override
    public List<String> seeAlso() {
        return command.manual().seeAlso();
    }

    @Override
    public CommandGroup group() {
        return command.group();
    }

    @Override
    public CommandScope scope() {
        return command.scope();
    }

    @Override
    public void run(final CliContext context) {
        final Optional<IComputer> computer = context.computer() instanceof ServerCliComputer shell ? shell.opened()
                : Optional.empty();
        if (computer.isEmpty()) {
            context.out().error(CliTexts.NO_SYSTEM);
            return;
        }
        command.run(new Call(context, computer.get()));
    }

    /* One run, over the shell's own context. */
    private record Call(CliContext context, IComputer computer) implements IShellCall {

        @Override
        public List<String> args() {
            return context.args();
        }

        @Override
        public String arg(final int index) {
            return context.arg(index);
        }

        @Override
        public String typed() {
            return context.typed();
        }

        @Override
        public List<String> input() {
            return context.input();
        }

        @Override
        public CliOutput out() {
            return context.out();
        }

        @Override
        public Optional<ServerPlayer> player() {
            return context.computer() instanceof ServerCliComputer shell ? shell.typist() : Optional.empty();
        }

        @Override
        public void openTerminal(final ResourceLocation program, final String argument) {
            context.shell().giveTerminal(new CliShell.HandOver(program.toString(),
                    program.toString() + ARGUMENT + TextBounds.clip(argument, MOST_ARGUMENT)));
        }
    }
}
