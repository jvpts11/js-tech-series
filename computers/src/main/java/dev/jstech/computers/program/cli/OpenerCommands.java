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
 * Folders and files opened on the desktop from the prompt (computers/docs/design/programs.md): {@code xdg-open}
 * and {@code open}, which open a file in the program of its kind and a folder in the file manager; each desktop's own
 * file manager by its name, {@code nautilus}, {@code dolphin}, {@code nemo}, {@code dtfile}; and the Frames'
 * {@code explorer}, with a folder after it or without one.
 */
@TextHolder
final class OpenerCommands {

    /* The file manager, by the path of its program's id. */
    private static final String FILES = "files";
    private static final TextKey FILE_OR_FOLDER = TextKey.of("jsc.cli.opener.usage", "<file>");
    private static final TextKey FOLDER = TextKey.of("jsc.cli.opener.folder", "[folder]");
    private static final TextKey OPEN_SUMMARY = TextKey.of("jsc.cli.opener.open.summary",
            "open a file or a folder on the desktop, as a double click does");
    private static final TextKey OPEN_ABOUT = TextKey.of("jsc.cli.opener.open.about",
            "Opens a file in the program that opens its kind, and a folder in the file manager.");
    private static final TextKey MANAGER_SUMMARY = TextKey.of("jsc.cli.opener.manager.summary",
            "open the file manager, at a folder when one is named");
    private static final TextKey MANAGER_ABOUT = TextKey.of("jsc.cli.opener.manager.about",
            "Opens this desktop's file manager in a window. With a folder after it, the window opens there.");
    private static final TextKey MISSING_XDG = TextKey.of("jsc.cli.opener.missing_xdg",
            "xdg-open: file '%s' does not exist");
    private static final TextKey MISSING_OPEN = TextKey.of("jsc.cli.opener.missing_open",
            "The file %s does not exist.");
    private static final TextKey MISSING_FOLDER = TextKey.of("jsc.cli.opener.missing_folder",
            "%s: could not open '%s': no such folder");

    private OpenerCommands() {
    }

    /** The Unix family's. */
    static List<ICliCommand> posix() {
        return List.of(new Opener("xdg-open", CommandScope.on(Platform.LINUX, Platform.FREEBSD, Platform.OPENBSD,
                        Platform.NETBSD, Platform.SOLARIX), MISSING_XDG),
                new Opener("open", CommandScope.on(CommandScope.UNIX_SYSTEMS), MISSING_OPEN),
                new FileManager("nautilus"), new FileManager("dolphin"), new FileManager("konqueror"),
                new FileManager("nemo"), new FileManager("dtfile"), new FileManager("filemgr"));
    }

    /** The Frames'. */
    static ICliCommand explorer() {
        return new FileManager("explorer");
    }

    /* Opens what is at {@code typed} on the desktop in front of the prompt, or says {@code missing}. */
    private static void open(final CliContext ctx, final String typed, final boolean folderOnly, final Text missing) {
        final ICliComputer computer = ctx.computer();
        final String path = PosixPath.typed(computer, typed);
        final boolean folder = DosCarrying.isFolder(computer, path);
        final String named = folder || !folderOnly && computer.readFile(path).ok() ? computer.openedAs(path) : null;
        if (named == null) {
            ctx.out().error(missing);
            return;
        }
        ctx.shell().giveTerminal(new CliShell.HandOver(folder ? DosStartCommand.FOLDER : DosStartCommand.OPEN, named));
    }

    /** {@code xdg-open} and {@code open}: a file or a folder, opened as a double click opens it. */
    private static final class Opener implements ICliCommand {

        private final String name;
        private final CommandScope scope;
        private final TextKey missing;

        Opener(final String name, final CommandScope scope, final TextKey missing) {
            this.name = name;
            this.scope = scope;
            this.missing = missing;
        }

        @Override public CommandScope scope() {
            return scope;
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && computer.hasDesktop();
        }

        @Override public String name() {
            return name;
        }

        @Override public CommandGroup group() {
            return CommandGroup.FILES;
        }

        @Override public Text summary() {
            return OPEN_SUMMARY.text();
        }

        @Override public Text usage() {
            return FILE_OR_FOLDER.text();
        }

        @Override public List<Text> description() {
            return List.of(OPEN_ABOUT.text());
        }

        @Override public Offered next(final WordAt at) {
            return Offered.anyFile();
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.usageOf(name, usage()));
                return;
            }
            final String typed = String.join(" ", ctx.args());
            open(ctx, typed, false, missing.with(typed));
        }
    }

    /** A desktop's file manager, by the name it is started by. */
    private static final class FileManager implements ICliCommand, CliShell.IOpensWindow {

        private final String name;

        FileManager(final String name) {
            this.name = name;
        }

        @Override public CommandScope scope() {
            return name.equals("explorer") ? CommandScope.on(Platform.FRAMES)
                    : CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && computer.fileManagers().contains(name);
        }

        @Override public String name() {
            return name;
        }

        @Override public CommandGroup group() {
            return CommandGroup.FILES;
        }

        @Override public Text summary() {
            return MANAGER_SUMMARY.text();
        }

        @Override public Text usage() {
            return FOLDER.text();
        }

        @Override public List<Text> description() {
            return List.of(MANAGER_ABOUT.text());
        }

        @Override public Offered next(final WordAt at) {
            return Offered.folders();
        }

        @Override public void run(final CliContext ctx) {
            if (ctx.hasArgs()) {
                final String typed = String.join(" ", ctx.args());
                open(ctx, typed, true, MISSING_FOLDER.with(name, typed));
            }
        }

        @Override public String programOf(final ICliComputer computer) {
            return FILES;
        }

        /* At a folder it is given to the desktop as that folder, which the line has done by now. */
        @Override public String programOf(final ICliComputer computer, final List<String> args) {
            return args.isEmpty() ? FILES : null;
        }
    }
}
