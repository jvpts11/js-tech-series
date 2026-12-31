/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.blockentity.PrinterBlockEntity;
import dev.jstech.computers.operation.payload.files.FileAccess;
import dev.jstech.computers.os.ConsoleIdentity;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.nix.INixTools;
import dev.jstech.computers.os.nix.NixMachine;
import dev.jstech.computers.printer.Printers;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.program.cli.NetPath;
import dev.jstech.computers.program.cli.PosixPath;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * A shell's files: where it stands, the prompt that says so, and the drives it reads and writes. The layer of
 * {@link ServerCliComputer} over the machine itself.
 */
abstract class ServerCliFiles extends ServerCliShell {

    /** The commands a file is printed with, which its printout says it came from. */
    private static final String POSIX_PRINT = "lp";
    private static final String DOS_PRINT = "PRINT";
    /** What Megashell's prompt says before the place it stands. */
    private static final String MEGASHELL_PROMPT = "PS ";

    protected ServerCliFiles(final IComputerTerminalHost host, final ServerLevel level,
                             @Nullable final ServerPlayer typist) {
        super(host, level, typist);
    }

    @Override
    public String prompt() {
        final LiveInstallState live = liveInstall();
        if (live != null) {
            return live.prompt();
        }
        /*
         * A flat disk has no path to put in a prompt, so MC-NET's names the machine instead of a place. It
         * is also why it carries no drive letter: there is one store and nowhere in it to stand.
         */
        if (shellFamily() == ShellFamily.NET) {
            return "SYSTEM:>";
        }
        if (shellFamily() != ShellFamily.POSIX) {
            // Megashell stands at the same place and says so before it: PS C:\Users>.
            return (megashell() ? MEGASHELL_PROMPT : "") + currentLocation().dosPath() + ">";
        }
        final CliLine nix = nixPrompt();
        if (nix != null) {
            return nix.text();
        }
        final OsDef os = hostBlock instanceof IOsHost c ? c.installedOs() : null;
        return ConsoleIdentity.promptOf(os == null ? null : os.platform(), os == null ? null : os.shell(),
                hostname(), PosixPath.renderForPrompt(tree(), currentLocation()));
    }

    /** A live medium's prompt is in its shell's own colours, and so is FreeBSD's; every other one is in one. */
    @Override
    public CliLine promptLine() {
        final LiveInstallState live = liveInstall();
        if (live != null) {
            return live.promptLine();
        }
        final CliLine nix = nixPrompt();
        if (nix != null) {
            return nix;
        }
        final OsDef os = hostBlock instanceof IOsHost c ? c.installedOs() : null;
        if (shellFamily() == ShellFamily.POSIX && os != null) {
            return ConsoleIdentity.promptLineOf(os.platform(), os.shell(), hostname(),
                    PosixPath.renderForPrompt(tree(), currentLocation()));
        }
        return new CliLine(prompt(), CliStyle.ACCENT);
    }

    /* NixOS's prompt, in brackets and green; in a shell of nix-shell's, that one's. Null on any other machine. */
    @Nullable
    private CliLine nixPrompt() {
        final INixTools nix = shellFamily() == ShellFamily.POSIX ? nix() : null;
        if (nix == null) {
            return null;
        }
        final String where = PosixPath.renderForPrompt(tree(), currentLocation());
        return nix.inShell() ? new CliLine("[nix-shell:" + where + "]$", CliStyle.PURPLE)
                : new CliLine("[" + NixMachine.ACCOUNT + "@" + hostname() + ":" + where + "]$", CliStyle.OK);
    }

    @Override
    public boolean megashell() {
        final ComputerConsoleState console = host.console();
        return console != null && console.locations().megashell(session);
    }

    @Override
    public boolean megashellWindow() {
        final ComputerConsoleState console = host.console();
        return console != null && console.locations().megashellWindow(session);
    }

    @Override
    public void enterMegashell(final boolean window) {
        final ComputerConsoleState console = host.console();
        if (console != null) {
            console.locations().enterMegashell(session, window);
        }
    }

    @Override
    public void leaveMegashell() {
        final ComputerConsoleState console = host.console();
        if (console != null) {
            console.locations().leaveMegashell(session);
        }
    }

    @Override
    public void cmdInMegashell() {
        final ComputerConsoleState console = host.console();
        if (console != null) {
            console.locations().cmdInMegashell(session);
        }
    }

    @Override
    public boolean returnsToMegashell() {
        final ComputerConsoleState console = host.console();
        return console != null && console.locations().returnsToMegashell(session);
    }

    @Override
    public void backToMegashell() {
        final ComputerConsoleState console = host.console();
        if (console != null) {
            console.locations().backToMegashell(session);
        }
    }

    @Override
    public DosPath.Location currentLocation() {
        if (this.jobAt != null) {
            return this.jobAt;
        }
        final ComputerConsoleState console = host.console();
        if (console == null) {
            return DosPath.Location.root('C');
        }
        // A fresh POSIX session starts in the home directory, a DOS one at the drive root.
        return console.locations().where(session,
                shellFamily() == ShellFamily.POSIX ? PosixPath.home(tree()) : null);
    }

    @Override
    public void setCurrentLocation(final DosPath.Location location) {
        if (this.jobAt != null) {
            this.jobAt = location;
            return;
        }
        final ComputerConsoleState console = host.console();
        if (console != null) {
            console.locations().moveTo(session, location);
        }
    }

    @Override
    public FsResult changeDir(final String input) {
        return files().changeDir(input, this::setCurrentLocation);
    }

    @Override
    public FsResult changeDrive(final char drive) {
        return files().changeDrive(drive, letter -> {
            if (this.jobAt != null) {
                this.jobAt = DosPath.Location.root(letter);
                return;
            }
            final ComputerConsoleState console = host.console();
            if (console != null) {
                console.locations().switchDrive(session, letter);
            }
        });
    }

    @Override
    @Nullable
    public String openedAs(final String path) {
        final NetPath net = NetPath.parse(path);
        if (net != null) {
            return FileAccess.netName(net);
        }
        final DosPath.Location at = DosPath.resolve(currentLocation(), path);
        return hostBlock instanceof IOsHost computer ? FileAccess.nameOf(level, computer, at) : at.storagePath();
    }

    @Override
    public List<MountInfo> mounts() {
        return files().mounts();
    }

    @Override
    public List<PrinterInfo> printers() {
        if (!(hostBlock instanceof IOsHost computer)) {
            return List.of();
        }
        // The default printer comes first: its queue is the one MC-DOS's PRINT prints on and lists.
        final PrinterBlockEntity byDefault = Printers.defaultOf(level, computer);
        final List<PrinterInfo> out = new ArrayList<>();
        for (final PrinterBlockEntity printer : Printers.of(level, computer)) {
            final List<PrintJobInfo> jobs = new ArrayList<>();
            for (final PrinterBlockEntity.PrintJob job : printer.jobs()) {
                jobs.add(new PrintJobInfo(Printers.requestId(printer, job), job.user(),
                        job.document().bytes() * job.copies(), job.submitted(), job.document().title()));
            }
            out.add(printer == byDefault ? 0 : out.size(), new PrinterInfo(printer.model().queueName(),
                    printer.model().displayName().english(), printer.printing(), jobs));
        }
        return out;
    }

    @Override
    public boolean installPrint() {
        final ComputerConsoleState console = host.console();
        return console != null && console.installPrint();
    }

    @Override
    public PrintAnswer printFile(final String path, final String printer, final int copies) {
        if (!(hostBlock instanceof IOsHost computer)) {
            return PrintAnswer.NONE;
        }
        final FsResult read = readFile(path);
        if (!read.ok()) {
            return new PrintAnswer(false, "", "", read.message());
        }
        final PrinterBlockEntity target = printer.isEmpty() ? Printers.at(level, computer, -1L)
                : Printers.named(level, computer, printer);
        final String name = path.substring(Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\')) + 1);
        final String program = shellFamily() == ShellFamily.POSIX ? POSIX_PRINT : DOS_PRINT;
        final String user = typist == null ? "root" : typist.getGameProfile().getName();
        final Printers.Result result;
        // A scanned map prints as the map itself, onto an empty map in the tray; anything else prints as its text.
        if (FileType.ofPath(name) == FileType.MAP) {
            result = Printers.printMap(level, target, name, Printers.machineName(computer), program,
                    read.message().english(), copies, user);
        } else {
            result = Printers.print(level, target, Printers.text(name, Printers.machineName(computer), program,
                    read.message().english(), false, 0, 0), copies, user);
        }
        if (!result.ok() || result.printer() == null || result.job() == null) {
            return new PrintAnswer(false, "", "", result.message());
        }
        return new PrintAnswer(true, Printers.requestId(result.printer(), result.job()),
                result.printer().model().queueName(), Text.EMPTY);
    }

    @Override
    public List<String> fileNames() {
        // Named the way a listing names the folder the prompt stands in: with nothing, which is "here".
        return files().list("");
    }

    @Override
    public List<String> fileNames(final String folder) {
        return files().list(folder);
    }

    @Override
    public FsResult listDisk(final String dir) {
        return files().listDisk(dir);
    }

    @Override
    public FsResult readFile(final String path) {
        return files().readFile(path);
    }

    @Override
    public long fileSize(final String path) {
        return files().sizeOf(path);
    }

    @Override
    public FsResult deleteFile(final String path) {
        return files().deleteFile(path);
    }

    @Override
    public FsResult runScript(final String path) {
        return iql().runFile(path, typist == null ? null : typist.getUUID());
    }

    @Override
    public FsResult writeFile(final String path, final String content) {
        return files().writeFile(path, content);
    }

    @Override
    public FsResult writeMade(final String path, final String content) {
        return files().installFile(path, content);
    }

    @Override
    public FsResult appendFile(final String path, final String content) {
        return files().appendFile(path, content);
    }

    @Override
    public FsResult makeDir(final String path) {
        return files().makeDir(path);
    }

    @Override
    public FsResult removeDir(final String path) {
        return files().removeDir(path);
    }

    @Override
    public FsResult copyPath(final String src, final String dest) {
        return files().copyPath(src, dest);
    }

    @Override
    public FsResult movePath(final String src, final String destDir) {
        return files().movePath(src, destDir);
    }

    @Override
    public FsResult moveTo(final String src, final String dest) {
        return files().moveTo(src, dest);
    }

    @Override
    public FsResult renamePath(final String src, final String newName) {
        return files().renamePath(src, newName);
    }

    @Override
    public OpResult formatDrive(final char letterRaw) {
        final boolean heldSystem = files().holdsSystem(letterRaw);
        final OpResult result = files().formatDrive(letterRaw);
        if (heldSystem && result.ok()) {
            report(JscEvents.SYSTEM_ERASED, "");
        }
        return result;
    }
}
