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
import dev.jstech.computers.api.shell.IShellTyping;
import dev.jstech.computers.operation.payload.program.TerminalArgumentPayload;
import dev.jstech.computers.os.WrittenPaths;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Another mod's command (computers/docs/design/api.md), run by the shell as one of its own. */
public final class AddonShellCommand implements ICliCommand {

    private final IShellCommand command;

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

    /** What its manual's usage says fits, and beside it whatever the command names itself. */
    @Override
    public Offered next(final WordAt at) {
        final Offered told = ICliCommand.super.next(at);
        return opened(at.computer()).map(computer -> told.and(Offered.words(
                command.choices(new Typing(at, computer))))).orElse(told);
    }

    @Override
    public void run(final CliContext context) {
        final Optional<IComputer> computer = opened(context.computer());
        if (computer.isEmpty()) {
            context.out().error(CliTexts.NO_SYSTEM);
            return;
        }
        command.run(new Call(context, computer.get()));
    }

    private static Optional<IComputer> opened(final ICliComputer computer) {
        return computer instanceof ServerCliComputer shell ? shell.opened() : Optional.empty();
    }

    /* A word of its line being typed, over what the shell knows of it. */
    private record Typing(WordAt at, IComputer computer) implements IShellTyping {

        @Override
        public List<String> before() {
            return at.before();
        }

        @Override
        public String typed() {
            return at.typed();
        }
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
            // What the program is told goes ahead of it: the terminal is handed over under a path, which holds little.
            player().ifPresent(player -> PacketDistributor.sendToPlayer(player, new TerminalArgumentPayload(
                    computer.address(), program, TextBounds.clip(argument, TerminalArgumentPayload.MOST))));
            context.shell().giveTerminal(new CliShell.HandOver(program.toString(), program.toString()));
        }

        @Override
        public String folder() {
            return WrittenPaths.written(computer.system().orElse(null), context.computer().currentLocation());
        }
    }
}
