/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.api.machine.ITypedLine;
import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.blockentity.IMainframeService;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.WindowKills;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.CommandPromptMenu;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.NetworkFlows;
import dev.jstech.computers.operation.payload.CommandOutputPayload;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.SetupProgressPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.os.QuinceFamily;
import dev.jstech.computers.os.SoftwareHouse;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.parts.SetupChoice;
import dev.jstech.computers.os.work.MachineActivity;
import dev.jstech.computers.os.work.MachineMeter;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Installing a program as something a machine does over time, rather than a flag that flips.
 *
 * <p>Every way of starting an install ends up here: the disc's setup program, This PC's button, the
 * prompt's {@code install}, the package manager. The job is held by the machine's console, ticked by
 * the machine, and told to every window looking at it. On Frames that is a Setup window on the desktop
 * and a bar at the prompt; on Linux it is the terminal alone, drawn the way the package manager that
 * was asked draws it, since no Linux ever put up a Setup window for {@code apt}.
 */
@TextHolder
public final class SetupRunner {

    /** How often a running job is told to the windows and the prompt, in ticks. */
    private static final int PUSH_EVERY = 10;

    /** Where a program comes from, as the Setup window words it. */
    private static final TextKey FROM_MIRROR = TextKey.of("jsc.install.setup_runner.from_mirror", "the Mirror");
    private static final TextKey FROM_FLOPPY = TextKey.of("jsc.install.setup_runner.from_floppy", "floppy");
    private static final TextKey FROM_CD = TextKey.of("jsc.install.setup_runner.from_cd", "CD");
    private static final TextKey FROM_DVD = TextKey.of("jsc.install.setup_runner.from_dvd", "DVD");
    private static final TextKey FROM_USB = TextKey.of("jsc.install.setup_runner.from_usb", "USB drive");
    private static final TextKey FROM_BLU_RAY = TextKey.of("jsc.install.setup_runner.from_blu_ray", "Blu-ray disc");

    private static final TextKey STILL_SETTING_UP = TextKey.of("jsc.install.setup_runner.still_setting_up",
            "This computer is still setting up %s.");
    private static final TextKey WAS_CANCELLED = TextKey.of("jsc.install.setup_runner.was_cancelled",
            "Setup was cancelled.");
    private static final TextKey CANCELLED_NOTHING_REMOVED =
            TextKey.of("jsc.install.setup_runner.cancelled_nothing_removed", "Setup cancelled. Nothing was removed.");
    private static final TextKey CANCELLED_NOTHING_INSTALLED = TextKey.of(
            "jsc.install.setup_runner.cancelled_nothing_installed", "Setup cancelled. Nothing was installed.");

    /*
     * What the package managers print as the bar fills and once it is full. Their own words are translated, as
     * those tools translate them; package names, versions, sizes, rates and times are data.
     */
    private static final TextKey APT_PROGRESS = TextKey.of("jsc.install.setup_runner.apt_progress",
            "Progress: [%s%%] [%s]");
    private static final TextKey PCKMGR_REMOVING = TextKey.of("jsc.install.setup_runner.pckmgr_removing",
            "Removing %s %s  [%s]  %s%%");
    private static final TextKey PCKMGR_DOWNLOADING = TextKey.of("jsc.install.setup_runner.pckmgr_downloading",
            "Downloading %s %s  [%s]  %s%%");
    private static final TextKey APT_REMOVING = TextKey.of("jsc.install.setup_runner.apt_removing",
            "Removing %s (%s) ...");
    private static final TextKey APT_TRIGGERS = TextKey.of("jsc.install.setup_runner.apt_triggers",
            "Processing triggers for %s ...");
    private static final TextKey APT_FETCHED = TextKey.of("jsc.install.setup_runner.apt_fetched",
            "Fetched %s MB in %ss (%s MB/s)");
    private static final TextKey APT_SELECTING = TextKey.of("jsc.install.setup_runner.apt_selecting",
            "Selecting previously unselected package %s.");
    private static final TextKey APT_UNPACKING = TextKey.of("jsc.install.setup_runner.apt_unpacking",
            "Unpacking %s (%s) ...");
    private static final TextKey APT_SETTING_UP = TextKey.of("jsc.install.setup_runner.apt_setting_up",
            "Setting up %s (%s) ...");
    private static final TextKey DNF_RUNNING = TextKey.of("jsc.install.setup_runner.dnf_running",
            "Running transaction");
    private static final TextKey DNF_ERASING = TextKey.of("jsc.install.setup_runner.dnf_erasing",
            "  Erasing          : %s   1/1");
    private static final TextKey DNF_INSTALLING = TextKey.of("jsc.install.setup_runner.dnf_installing",
            "  Installing       : %s   1/1");
    private static final TextKey DNF_REMOVED = TextKey.of("jsc.install.setup_runner.dnf_removed", "Removed:");
    private static final TextKey DNF_INSTALLED = TextKey.of("jsc.install.setup_runner.dnf_installed", "Installed:");
    private static final TextKey DNF_COMPLETE = TextKey.of("jsc.install.setup_runner.dnf_complete", "Complete!");
    private static final TextKey PACMAN_REMOVING = TextKey.of("jsc.install.setup_runner.pacman_removing",
            "(1/1) removing %s");
    private static final TextKey PACMAN_KEYS = TextKey.of("jsc.install.setup_runner.pacman_keys",
            "(1/1) checking keys in keyring");
    private static final TextKey PACMAN_INTEGRITY = TextKey.of("jsc.install.setup_runner.pacman_integrity",
            "(1/1) checking package integrity");
    private static final TextKey PACMAN_INSTALLING = TextKey.of("jsc.install.setup_runner.pacman_installing",
            "(1/1) installing %s");
    private static final TextKey VERSION_REMOVED = TextKey.of("jsc.install.setup_runner.version_removed",
            "%s %s removed.");
    private static final TextKey VERSION_INSTALLED = TextKey.of("jsc.install.setup_runner.version_installed",
            "%s %s installed.");
    private static final TextKey REMOVED = TextKey.of("jsc.install.setup_runner.removed", "%s removed.");
    private static final TextKey INSTALLED = TextKey.of("jsc.install.setup_runner.installed", "%s installed.");
    private static final TextKey ENGINE_LEFT_IDLE = TextKey.of("jsc.install.setup_runner.engine_left_idle",
            "The network goes on with %s. To change, press Replace... on the Services tab of the Network Manager.");

    private SetupRunner() {
    }

    /**
     * Starts installing (or removing) {@code spec} on {@code host}, asked for the plain way: a disc's
     * setup program, or the Frames package manager when there is no disc.
     */
    public static Optional<Text> begin(final IOsHost host, final ServerLevel level, final IHostAddress pos,
                                       final ProgramSpec spec, @Nullable final MediaFormat medium,
                                       final boolean removing) {
        return begin(host, level, pos, spec, medium, removing,
                medium == null ? PackageManagerKind.PCKMGR : PackageManagerKind.NONE);
    }

    /**
     * Starts installing (or removing) {@code spec} on {@code host}, or says why it cannot.
     *
     * @param medium  the disc it comes from, or null for the network
     * @param manager the package manager that was asked, or {@link PackageManagerKind#NONE} for a setup
     *                program or the install verb
     * @return the refusal, which was also shown at the machine's windows, or empty when the job began
     */
    public static Optional<Text> begin(final IOsHost host, final ServerLevel level, final IHostAddress pos,
                                       final ProgramSpec spec, @Nullable final MediaFormat medium,
                                       final boolean removing, final PackageManagerKind manager) {
        // Nobody was asked what to put in: the usual parts of a program that comes in parts.
        return begin(host, level, pos, spec, medium, removing, manager, !removing && PartSetup.asks(host, spec)
                ? SetupChoice.usual(spec.id().toString()) : null, false, false, null);
    }

    /**
     * Starts putting in the parts of {@code choice} from the disc, or says why it cannot.
     *
     * @param mayChange whether a machine that has the program already has its parts added to and taken from; otherwise
     *                  it is refused, as any other install of it is
     */
    public static Optional<Text> begin(final IOsHost host, final ServerLevel level, final IHostAddress pos,
                                       final ProgramSpec spec, final MediaFormat medium, final SetupChoice choice,
                                       final boolean mayChange) {
        return begin(host, level, pos, spec, medium, choice, mayChange, false, null);
    }

    /**
     * The same, as a setup typed at the prompt was told to.
     *
     * @param quiet   whether it shows nothing while it works, no window and no bar
     * @param closing what it says at its end, or null for the usual line
     */
    public static Optional<Text> begin(final IOsHost host, final ServerLevel level, final IHostAddress pos,
                                       final ProgramSpec spec, final MediaFormat medium, final SetupChoice choice,
                                       final boolean mayChange, final boolean quiet, @Nullable final Text closing) {
        return begin(host, level, pos, spec, medium, false, PackageManagerKind.NONE, choice, mayChange, quiet,
                closing);
    }

    private static Optional<Text> begin(final IOsHost host, final ServerLevel level, final IHostAddress pos,
                                        final ProgramSpec spec, @Nullable final MediaFormat medium,
                                        final boolean removing, final PackageManagerKind manager,
                                        @Nullable final SetupChoice choice, final boolean mayChange,
                                        final boolean quiet, @Nullable final Text closing) {
        final ComputerConsoleState console = host.console();
        if (console == null) {
            return Optional.of(SetupGate.CANNOT_HOLD.text());
        }
        if (console.setup() != null) {
            return Optional.of(STILL_SETTING_UP.with(console.setup().name()));
        }
        final String id = spec.id().toString();
        final int size = choice == null ? spec.minDiskMb() : PartSetup.sizeMb(id, choice.parts());
        final Optional<Text> refusal = removing || choice == null ? SetupGate.refusal(host, spec, removing, true)
                : SetupGate.refusal(host, spec, PartSetup.addedMb(console, id, choice), mayChange);
        if (refusal.isPresent()) {
            if (!quiet) {
                pushWindow(host, level, pos, refused(pos, spec, removing, refusal.get()));
            }
            return refusal;
        }
        final Text source = sourceName(medium);
        // A floppy is a floppy, but a newer machine unpacks what it carries that much faster.
        final int factor = SetupTiming.eraFactor(host.displayEra());
        // Only what is not there yet is copied, the parts a setup run again adds.
        final int copied = choice == null ? size : PartSetup.addedMb(console, id, choice);
        final int ticks = medium == null ? SetupTiming.networkTicks(copied, removing, factor)
                : SetupTiming.ticks(copied, medium, removing, factor);
        final SetupJob job = new SetupJob(id, spec.displayName(), spec.houseOr(SoftwareHouse.MIDSOFT).name(), size,
                source, removing, ticks, ticks, manager, spec.commandName(), choice).told(quiet, closing);
        console.beginSetup(job);
        host.setChanged();
        show(host, level, pos, job, SetupProgressPayload.STATE_RUNNING, Text.EMPTY);
        // Whoever asked has already said what began; the bar follows on the next tick.
        return Optional.empty();
    }

    /** Stops the job, leaving the machine as it was. */
    public static void cancel(final IOsHost host, final ServerLevel level, final IHostAddress pos) {
        final ComputerConsoleState console = host.console();
        final SetupJob job = console == null ? null : console.setup();
        if (job == null) {
            return;
        }
        console.clearSetup();
        host.setChanged();
        show(host, level, pos, job, SetupProgressPayload.STATE_CANCELLED, WAS_CANCELLED.text());
        promptLines(level, pos, console, List.of(line((job.removing() ? CANCELLED_NOTHING_REMOVED
                : CANCELLED_NOTHING_INSTALLED).text(), CliStyle.ERROR)), false);
        console.setupOver(ITypedLine.End.STOPPED);
    }

    /**
     * How the setup of {@code programId} stands on the machine now, for a window somebody has come back to: how far the
     * one under way is, or how the last one ended. A machine that no longer remembers its end, started again since,
     * says it by whether the program is there. Empty for a program there is not.
     */
    public static Optional<SetupProgressPayload> stands(final IOsHost host, final IHostAddress pos,
                                                        final String programId) {
        final ComputerConsoleState console = host.console();
        if (console == null) {
            return Optional.empty();
        }
        final SetupJob job = console.setup();
        if (job != null && job.programId().equals(programId)) {
            return Optional.of(progress(pos, job, SetupProgressPayload.STATE_RUNNING, Text.EMPTY));
        }
        final SetupProgressPayload told = console.setupTold();
        if (told != null && told.programId().equals(programId)) {
            return Optional.of(told);
        }
        final ResourceLocation id = ResourceLocation.tryParse(programId);
        final ProgramSpec spec = id == null ? null : OsRegistry.getProgram(id);
        if (spec == null) {
            return Optional.empty();
        }
        final boolean there = SetupGate.installed(host, console, spec);
        return Optional.of(new SetupProgressPayload(pos, programId, spec.displayName(),
                spec.houseOr(SoftwareHouse.MIDSOFT).name(), spec.minDiskMb(), Text.EMPTY, there ? 1000 : 0, Text.EMPTY,
                there ? SetupProgressPayload.STATE_DONE : SetupProgressPayload.STATE_CANCELLED,
                there ? Text.EMPTY : WAS_CANCELLED.text(), false));
    }

    /** One tick of whatever the machine is setting up, if anything. */
    public static void tick(final IOsHost host, final ServerLevel level, final IHostAddress pos) {
        final ComputerConsoleState console = host.console();
        final SetupJob job = console == null ? null : console.setup();
        if (job == null) {
            return;
        }
        final boolean last = job.tick();
        if (last) {
            console.clearSetup();
            finish(host, level, console, job);
            if (job.removing()) {
                // A program taken off the machine has no window left on it, for whoever is there or comes next.
                WindowKills.endProgram(host, level, ResourceLocation.parse(job.programId()));
            }
            host.setChanged();
            // A setup program says it is done the way its system says anything, with a notice; a package manager at
            // the prompt finishes as quietly as the real ones do.
            if (job.manager() == PackageManagerKind.NONE && !job.quiet()) {
                host.systemSound(level, SystemSound.NOTIFY);
            }
            final Text idle = engineLeftIdle(host, job);
            show(host, level, pos, job, SetupProgressPayload.STATE_DONE, idle);
            // The bar reaches its end where it stands, then the lines that say what was done follow it.
            if (!job.quiet()) {
                promptLines(level, pos, console, List.of(line(bar(job), CliStyle.PLAIN)), !job.drawBar());
            }
            final List<WireLine> closing = new ArrayList<>(job.closing() == null ? finished(job)
                    : List.of(line(job.closing(), CliStyle.OK)));
            if (!idle.isEmpty()) {
                closing.add(line(idle, CliStyle.DIM));
            }
            promptLines(level, pos, console, closing, false);
            console.setupOver(ITypedLine.End.DONE);
            return;
        }
        if (job.ticksLeft() % PUSH_EVERY == 0) {
            // Progress reaches the next save of the block, so a world closed mid-setup carries on near here.
            host.markUnsaved();
            final double megabytes = (double) job.sizeMb() * PUSH_EVERY / Math.max(1, job.ticksTotal());
            MachineActivity.did(host, MachineMeter.Work.DISK_WRITE, megabytes);
            if (fromMirror(job) && !job.removing()) {
                NetworkFlows.files(level, host.networkUuid(), megabytes);
                MachineActivity.did(host, MachineMeter.Work.RECEIVED, megabytes);
            }
            show(host, level, pos, job, SetupProgressPayload.STATE_RUNNING, Text.EMPTY);
            // The first drawing takes a line of its own; every one after it grows over that line.
            if (!job.quiet()) {
                final boolean first = job.drawBar();
                promptLines(level, pos, console, List.of(line(bar(job), CliStyle.PLAIN)), !first);
            }
        }
    }

    /* Tells the windows looking at the machine how the job stands, unless it was told to show nothing. */
    private static void show(final IOsHost host, final ServerLevel level, final IHostAddress pos, final SetupJob job,
                             final int state, final Text said) {
        if (!job.quiet()) {
            pushWindow(host, level, pos, progress(pos, job, state, said));
        }
    }

    /**
     * The install itself, on the last tick.
     *
     * <p>The Mainframe's services live on the Mainframe as well as in its console; they used to be
     * switched on by each install path separately, which is how a Mirror installed from its disc once
     * ended up listed but not serving.
     */
    private static void finish(final IOsHost host, final ServerLevel level, final ComputerConsoleState console,
                               final SetupJob job) {
        final String id = job.programId();
        final ResourceLocation program = ResourceLocation.parse(id);
        final ProgramSpec spec = OsRegistry.getProgram(program);
        final Set<String> before = PartSetup.present(console, id);
        if (job.removing()) {
            if (spec != null) {
                // Its parts' files go while the machine still knows which folder it is in.
                PartFiles.settle(host, level, spec, before, Set.of());
            }
            take(host, console, program);
            PartSetup.weigh(host);
            return;
        }
        if (spec == null) {
            console.installNew(id);
            return;
        }
        put(host, console, spec);
        PartSetup.done(host, level, spec, before, job.choice());
        JscEvents.awardHost(host, JscEvents.PROGRAM_INSTALLED, program.getPath());
        if (fromMirror(job)) {
            JscEvents.awardHost(host, JscEvents.MIRROR_INSTALL, program.getPath());
        }
    }

    /** Puts a program on the machine now, with the service it is on a Mainframe. */
    public static void put(final IOsHost host, final ComputerConsoleState console, final ProgramSpec spec) {
        final String id = spec.id().toString();
        final IMainframeService service = serviceOf(host, spec.id());
        if (service != null) {
            service.install();
        }
        console.installNew(id);
        console.setInstalledVersion(id, ProgramVersions.of(id));
        // Installing it again puts back the executable a player deleted.
        ProgramFilesProjection.restoreProgram(host, spec);
        OpenBsdServices.installed(host, spec);
    }

    /** Takes a program off the machine now, with the service it was on a Mainframe. */
    public static void take(final IOsHost host, final ComputerConsoleState console, final ResourceLocation program) {
        console.uninstall(program.toString());
        final IMainframeService service = serviceOf(host, program);
        if (service != null) {
            service.uninstall();
        }
        /*
         * Whatever the service was keeping goes with it. A machine that kept a conversation nobody can
         * reach any more, and went on paying for it in disk space, would be keeping a ghost.
         */
        host.serviceUninstalled(program);
    }

    @Nullable
    private static IMainframeService serviceOf(final IOsHost host, final ResourceLocation program) {
        return host instanceof MainframeBlockEntity mainframe ? mainframe.service(program) : null;
    }

    /*
     * What is said of an engine installed on a network that has one: the old one goes on planning until the player
     * replaces it, which nothing else would tell them. Empty for anything else.
     */
    private static Text engineLeftIdle(final IOsHost host, final SetupJob job) {
        final ResourceLocation program = ResourceLocation.parse(job.programId());
        final ResourceLocation active = host instanceof MainframeBlockEntity mainframe ? mainframe.activeEngine()
                : null;
        final ProgramSpec planning = active == null ? null : OsRegistry.getProgram(active);
        if (job.removing() || planning == null || active.equals(program) || NetworkEngines.def(program) == null) {
            return Text.EMPTY;
        }
        return ENGINE_LEFT_IDLE.with(planning.displayName());
    }

    /**
     * Whether the job came over the network. Asked of the sentence's key rather than of its words, so a job saved
     * by a build that worded it differently is still recognised.
     */
    private static boolean fromMirror(final SetupJob job) {
        return isMirror(job.source());
    }

    /** Whether what {@link #sourceName} answered is the Mirror, and no medium in a drive. */
    public static boolean isMirror(final Text source) {
        return source instanceof Text.Translated said && said.key().key().equals(FROM_MIRROR.key());
    }

    /** What a medium of that format is called where a setup says what it copies from; the Mirror when there is none. */
    public static Text sourceName(@Nullable final MediaFormat medium) {
        if (medium == null) {
            return FROM_MIRROR.text();
        }
        return switch (medium) {
            case FLOPPY -> FROM_FLOPPY.text();
            case CD -> FROM_CD.text();
            case DVD -> FROM_DVD.text();
            case USB -> FROM_USB.text();
            case BLU_RAY -> FROM_BLU_RAY.text();
        };
    }

    /* What the prompt prints, in the dialect of whatever was asked */

    /**
     * The bar as the thing that was asked draws it.
     *
     * <p>{@code apt} keeps a percentage in front of a long bar, {@code dnf} counts megabytes against a
     * rate, {@code pacman} does both on one line, and a setup program from a disc draws a plain bar.
     * Whichever it is, the line is the one line, redrawn.
     */
    static Text bar(final SetupJob job) {
        final int pct = job.permille() / 10;
        final String pkg = job.packageName();
        final String ver = ProgramVersions.of(job.programId());
        return switch (job.manager()) {
            case APT -> APT_PROGRESS.with(pad3(pct), cells(job.permille(), 40, '#', '.'));
            // Nothing but names and figures, which those tools print the same in every language.
            case DNF -> Text.literal(pkg + "-" + ver + "  " + rate(job) + " MB/s | " + doneMb(job) + " MB  "
                    + clock(job));
            case PACMAN -> Text.literal(" " + pkg + "-" + ver + "  " + job.sizeMb() + ".0 MiB  " + rate(job)
                    + " MiB/s " + clock(job) + " [" + cells(job.permille(), 20, '#', '-') + "] " + pad3(pct) + "%");
            case PCKMGR -> (job.removing() ? PCKMGR_REMOVING : PCKMGR_DOWNLOADING)
                    .with(pkg, ver, cells(job.permille(), 20, '#', '.'), pct);
            default -> Text.literal("[" + cells(job.permille(), 20, '#', '.') + "]  " + pct + "%");
        };
    }

    /** What follows the bar once it is full: the manager's own closing lines. */
    static List<WireLine> finished(final SetupJob job) {
        final String pkg = job.packageName();
        final String ver = ProgramVersions.of(job.programId());
        final List<WireLine> out = new ArrayList<>();
        switch (job.manager()) {
            case APT -> {
                if (job.removing()) {
                    out.add(line(APT_REMOVING.with(pkg, ver), CliStyle.PLAIN));
                    out.add(line(APT_TRIGGERS.with(pkg), CliStyle.OK));
                } else {
                    out.add(line(APT_FETCHED.with(job.sizeMb(), seconds(job), rate(job)), CliStyle.PLAIN));
                    out.add(line(APT_SELECTING.with(pkg), CliStyle.PLAIN));
                    out.add(line(APT_UNPACKING.with(pkg, ver), CliStyle.PLAIN));
                    out.add(line(APT_SETTING_UP.with(pkg, ver), CliStyle.OK));
                }
            }
            case DNF -> {
                out.add(line(DNF_RUNNING.text(), CliStyle.PLAIN));
                out.add(line((job.removing() ? DNF_ERASING : DNF_INSTALLING).with(pkg + "-" + ver), CliStyle.PLAIN));
                out.add(line((job.removing() ? DNF_REMOVED : DNF_INSTALLED).text(), CliStyle.PLAIN));
                out.add(line(Text.literal("  " + pkg + "-" + ver), CliStyle.PLAIN));
                out.add(line(DNF_COMPLETE.text(), CliStyle.OK));
            }
            case PACMAN -> {
                if (job.removing()) {
                    out.add(line(PACMAN_REMOVING.with(pkg), CliStyle.OK));
                } else {
                    out.add(line(PACMAN_KEYS.text(), CliStyle.PLAIN));
                    out.add(line(PACMAN_INTEGRITY.text(), CliStyle.PLAIN));
                    out.add(line(PACMAN_INSTALLING.with(pkg), CliStyle.OK));
                }
            }
            case PCKMGR -> out.add(line((job.removing() ? VERSION_REMOVED : VERSION_INSTALLED).with(job.name(), ver),
                    CliStyle.OK));
            default -> out.add(line((job.removing() ? REMOVED : INSTALLED).with(job.name()), CliStyle.OK));
        }
        return out;
    }

    private static String cells(final int permille, final int width, final char full, final char empty) {
        final int filled = permille * width / 1000;
        return String.valueOf(full).repeat(filled) + String.valueOf(empty).repeat(width - filled);
    }

    private static String pad3(final int pct) {
        return pct < 10 ? "  " + pct : pct < 100 ? " " + pct : String.valueOf(pct);
    }

    /** Megabytes a second, from the job's own length: what it carries over how long it takes. */
    private static String rate(final SetupJob job) {
        final double seconds = job.ticksTotal() / (double) SetupTiming.TICKS_PER_SECOND;
        return String.format(Locale.ROOT, "%.1f", Math.max(0.1, job.sizeMb() / Math.max(0.05, seconds)));
    }

    private static String doneMb(final SetupJob job) {
        return String.format(Locale.ROOT, "%.1f", job.sizeMb() * job.permille() / 1000.0);
    }

    private static int seconds(final SetupJob job) {
        return Math.max(1, job.ticksTotal() / SetupTiming.TICKS_PER_SECOND);
    }

    private static String clock(final SetupJob job) {
        final int gone = job.ticksDone() / SetupTiming.TICKS_PER_SECOND;
        return String.format(Locale.ROOT, "%02d:%02d", gone / 60, gone % 60);
    }

    private static WireLine line(final Text text, final CliStyle style) {
        return new WireLine(text, style.id());
    }

    /* Who gets told */

    private static SetupProgressPayload progress(final IHostAddress pos, final SetupJob job, final int state,
                                                 final Text message) {
        return new SetupProgressPayload(pos, job.programId(), job.name(), job.house(), job.sizeMb(), job.source(),
                job.permille(), job.phase(), state, message, job.removing());
    }

    private static SetupProgressPayload refused(final IHostAddress pos, final ProgramSpec spec,
                                                final boolean removing, final Text message) {
        return new SetupProgressPayload(pos, spec.id().toString(), spec.displayName(),
                spec.houseOr(SoftwareHouse.MIDSOFT).name(), spec.minDiskMb(), Text.EMPTY, 0, Text.EMPTY,
                SetupProgressPayload.STATE_REFUSED, message, removing);
    }

    /**
     * Every player at a Frames desktop of that machine, or at a Quince OS X one, gets the job's state.
     *
     * <p>Only those: a Linux desktop installs from its terminal and never put up a Setup window for a
     * package manager, so on Linux the terminal is the whole of it.
     */
    private static void pushWindow(final IOsHost host, final ServerLevel level, final IHostAddress pos,
                                   final SetupProgressPayload payload) {
        // Kept whether or not anybody is there to hear it: a window come back to asks for it.
        final ComputerConsoleState console = host.console();
        if (console != null) {
            console.setSetupTold(payload);
        }
        final OsDef os = host.installedOs();
        // Quince OS X shows it in the window the program is dragged from; its older systems put up none.
        final boolean dragged = os != null && os.platform() == Platform.QUINCE
                && !QuinceFamily.classic(os.familyRank());
        if (os == null || os.platform() != Platform.FRAMES && !dragged) {
            return;
        }
        for (final ServerPlayer player : level.players()) {
            if (player.containerMenu instanceof DesktopMenu desk && pos.equals(desk.hostAddress())) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }

    /**
     * The terminal the setup was asked for at gets the lines, whoever has it in front of them, over the last line
     * printed when {@code replaceLast} says so, which is how a bar grows in place.
     */
    private static void promptLines(final ServerLevel level, final IHostAddress pos,
                                    final ComputerConsoleState console, final List<WireLine> lines,
                                    final boolean replaceLast) {
        final int terminal = console.setupTerminal();
        // The glass is what a monitor in the world shows: the bar grows there too, whether or not anybody watches.
        if (!lines.isEmpty()) {
            final List<WireLine> glass = new ArrayList<>(lines);
            if (replaceLast) {
                glass.set(0, new WireLine(glass.get(0).spans(), 1));
            }
            // A window closed over its setup is gone, and the setup goes on without it.
            if (console.terminals().has(terminal)) {
                AtTerminal.run(terminal, () -> console.printed(false, glass));
            }
            console.setupSaid(glass);
        }
        for (final ServerPlayer player : level.players()) {
            if (player.containerMenu instanceof CommandPromptMenu prompt && pos.equals(prompt.hostAddress())) {
                if (terminal == AtTerminal.PROMPT) {
                    PacketDistributor.sendToPlayer(player,
                            new CommandOutputPayload(false, "", lines, "", "", replaceLast));
                }
            } else if ((player.containerMenu instanceof DesktopMenu desk && pos.equals(desk.hostAddress()))
                    || (player.containerMenu instanceof ComputerTerminalMenu shown
                    && pos.equals(shown.hostAddress()))) {
                PacketDistributor.sendToPlayer(player,
                        DesktopShellOutputPayload.informational(terminal, lines, replaceLast));
            }
        }
    }
}
