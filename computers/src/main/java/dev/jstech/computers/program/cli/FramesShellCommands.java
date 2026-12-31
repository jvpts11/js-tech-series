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
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * The Frames' prompt's own words for the rest of the system: {@code megashell}, which starts the second shell in the
 * same window, and the names that open a program's window from the prompt, as {@code taskmgr} and
 * {@code diskmgmt.msc} always have.
 */
@TextHolder
final class FramesShellCommands {

    /** The first Frames with Megashell beside the prompt, Frames 7 and its server. */
    static final int MEGASHELL_EDITION = 3;

    private static final TextKey MEGASHELL_SUMMARY = TextKey.of("jsc.cli.frames.megashell.summary",
            "start Megashell, the second shell, in this window");
    private static final TextKey MEGASHELL_USAGE = TextKey.of("jsc.cli.frames.megashell.usage",
            "[-File script.ms1 | -Command line]");
    private static final TextKey MEGASHELL_ABOUT = TextKey.of("jsc.cli.frames.megashell.about",
            "Starts Megashell here, with its cmdlets and its own scripts; exit comes back to the Command Prompt."
                    + " -File runs a Megashell script and -Command one line, then the prompt carries on. Megashell"
                    + " runs batch files and programs as the prompt does, and cmd inside it starts the prompt again.");
    private static final TextKey OPENS_ABOUT = TextKey.of("jsc.cli.frames.opens.about",
            "Opens the program in its window on the desktop, beside this one.");
    private static final TextKey TASK_MANAGER = TextKey.of("jsc.cli.frames.taskmgr.summary", "open the Task Manager");
    private static final TextKey DISK_MANAGEMENT = TextKey.of("jsc.cli.frames.diskmgmt.summary",
            "open Disk Management");
    private static final TextKey FIREWALL = TextKey.of("jsc.cli.frames.wf.summary",
            "open Frames Firewall with Advanced Security");
    private static final TextKey SERVICES = TextKey.of("jsc.cli.frames.services.summary", "open Services");
    private static final TextKey EVENTS = TextKey.of("jsc.cli.frames.events.summary",
            "open the Event Viewer: why the computer went down is there");
    private static final TextKey DEVICE_MANAGER = TextKey.of("jsc.cli.frames.devmgmt.summary",
            "open the Device Manager");
    private static final TextKey CONTROL = TextKey.of("jsc.cli.frames.control.summary", "open the settings");
    private static final TextKey CALCULATOR = TextKey.of("jsc.cli.frames.calc.summary", "open the calculator");
    private static final TextKey EDITOR = TextKey.of("jsc.cli.frames.notepad.summary", "open the editor");
    private static final TextKey PAINT = TextKey.of("jsc.cli.frames.mspaint.summary", "open Paint");
    private static final TextKey WIN_SUMMARY = TextKey.of("jsc.cli.frames.win.summary",
            "leave MC-DOS mode and start Frames again");
    private static final TextKey WIN_ABOUT = TextKey.of("jsc.cli.frames.win.about",
            "Frames 95 restarted in MC-DOS mode stays at this prompt; win starts the machine again into Frames.");

    private FramesShellCommands() {
    }

    /** The commands, in the order help lists them. */
    static List<ICliCommand> all() {
        final List<ICliCommand> out = new ArrayList<>(List.of(new DosEchoCommand(), new DosStartCommand(),
                new DosFindstrCommand(), new DosFileCommands.Xcopy("xcopy", 1),
                new DosFileCommands.Xcopy("robocopy", MEGASHELL_EDITION)));
        out.addAll(DosSystemCommands.all());
        out.addAll(DosOfflineCommand.all());
        out.addAll(windows());
        return List.copyOf(out);
    }

    private static List<ICliCommand> windows() {
        return List.of(new Megashell(), new Win(),
                new Opens("taskmgr", "task_manager", 2, TASK_MANAGER),
                new Opens("diskmgmt.msc", "disk_management", 2, DISK_MANAGEMENT),
                new Opens("wf.msc", "frames_firewall", 3, FIREWALL),
                new Opens("services.msc", "frames_services", 2, SERVICES), new ScCommand(),
                new Opens("eventvwr", "event_viewer", 2, EVENTS),
                new Opens("devmgmt.msc", "device_manager", 2, DEVICE_MANAGER),
                new Opens("control", "settings", 1, CONTROL),
                OpenerCommands.explorer(),
                new Opens("calc", "calculator", 1, CALCULATOR),
                new Opens("notepad", "editor", 1, EDITOR),
                new Opens("mspaint", "paint", 1, PAINT));
    }

    /** {@code megashell}: the second shell, in this window, or one script or line of it. */
    static final class Megashell implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES);
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && computer.osEdition() >= MEGASHELL_EDITION;
        }

        @Override public String name() {
            return "megashell";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return MEGASHELL_SUMMARY.text();
        }

        @Override public Text usage() {
            return MEGASHELL_USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.word(0).equalsIgnoreCase("-Command") ? Offered.lineFrom(1)
                    : at.following("[-File <script.ms1> | -Command]");
        }

        @Override public List<Text> description() {
            return List.of(MEGASHELL_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            final String option = ctx.hasArgs() ? ctx.arg(0) : "";
            if (option.equalsIgnoreCase("-File") || option.equalsIgnoreCase("-Command")) {
                // One script or one line in a Megashell of its own, and the shell it was typed at carries on after it.
                final boolean inside = computer.megashell();
                final boolean window = computer.megashellWindow();
                computer.enterMegashell(false);
                final CliShell.Response said = option.equalsIgnoreCase("-File")
                        ? MegashellShell.runScript(ctx.shell(), ctx.rest(1), computer, new CliOutput(
                                ctx.shell().width()))
                        : MegashellShell.run(ctx.shell(), ctx.rest(1), computer);
                if (inside) {
                    computer.enterMegashell(window);
                } else {
                    computer.leaveMegashell();
                }
                for (final CliLine line : said.lines()) {
                    ctx.out().line(line);
                }
                return;
            }
            // Megashell typed in Megashell starts another as Megashell does: it greets again and stays where it was.
            if (!computer.megashell()) {
                computer.enterMegashell(false);
            }
            MegashellShell.greet(ctx.out());
        }
    }

    /** {@code win}: out of MC-DOS mode, back into Frames by starting the machine again. */
    static final class Win implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES);
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && computer.dosMode();
        }

        @Override public String name() {
            return "win";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return WIN_SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(WIN_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            ctx.computer().requestReboot();
        }
    }

    /** A name the prompt opens a program's window by. */
    static final class Opens implements ICliCommand, CliShell.IOpensWindow {

        private final String name;
        private final String program;
        private final int edition;
        private final TextKey summary;

        Opens(final String name, final String program, final int edition, final TextKey summary) {
            this.name = name;
            this.program = program;
            this.edition = edition;
            this.summary = summary;
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES);
        }

        /* Only on the editions that had it, and only where the program is on the machine to open. */
        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && computer.osEdition() >= edition
                    && computer.hasProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, program));
        }

        @Override public String name() {
            return name;
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return summary.text();
        }

        @Override public List<Text> description() {
            return List.of(OPENS_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            // The window opens on the desktop; the prompt has nothing to say.
        }

        @Override public String programOf(final ICliComputer computer) {
            return program;
        }
    }
}
