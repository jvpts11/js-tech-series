/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.LinuxDisks;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.install.SetupTiming;
import dev.jstech.computers.os.nix.NixDisc;
import dev.jstech.computers.os.nix.NixGenerations;
import dev.jstech.computers.os.nix.NixInstall;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.os.parts.SetupChoice;
import dev.jstech.computers.os.parts.SetupSwitches;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.desktop.SetupOffers;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.program.install.LiveTurn;
import dev.jstech.computers.program.install.MakeOpts;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliInstallation;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * What is installed on a machine, and the installing itself.
 *
 * <p>A program arrives one of three ways: it comes with the system, it is installed from a disc in a linked drive,
 * or a live medium walks the player through installing the system by hand. What a machine has is read the same way
 * whichever way it got there.
 */
@TextHolder
public final class InstallService {

    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    /** The packages the machine installs over the network, which is what says whether it already has one. */
    private final PackageService packages;

    private static final TextKey NO_SUCH = TextKey.of("jsc.service.install.no_such", "no such program: %s");
    private static final TextKey NEEDS_DISC =
            TextKey.of("jsc.service.install.needs_disc", "%s needs its install disc in a linked drive");
    private static final TextKey SETTING_UP = TextKey.of("jsc.service.install.setting_up", "Setting up %s from %s ...");
    private static final TextKey ASKING = TextKey.of("jsc.service.install.asking",
            "The setup of %s is asking what to install, in its window on the desktop.");
    private static final TextKey SWITCHES = TextKey.of("jsc.service.install.switches",
            "%s comes in these parts: %s. Say /S for the usual ones, /ALL for every one, /ADD:part or /REMOVE:part.");
    private static final TextKey UNKNOWN_SWITCH = TextKey.of("jsc.service.install.unknown_switch",
            "Setup does not know the switch %s. It takes /S, /ALL, /ADD:part, /REMOVE:part and /?.");
    private static final TextKey NOTHING_TO_CHANGE = TextKey.of("jsc.service.install.nothing_to_change",
            "Nothing to change: %s is installed with %s.");
    private static final TextKey PARTS_ADDED = TextKey.of("jsc.service.install.parts_added", "%s: added %s.");
    private static final TextKey PARTS_TAKEN = TextKey.of("jsc.service.install.parts_taken", "%s: removed %s.");
    private static final TextKey PARTS_CHANGED = TextKey.of("jsc.service.install.parts_changed",
            "%s: added %s and removed %s.");
    private static final TextKey FLOPPY = TextKey.of("jsc.service.install.floppy", "the floppy");
    private static final TextKey CD = TextKey.of("jsc.service.install.cd", "the CD");
    private static final TextKey DVD = TextKey.of("jsc.service.install.dvd", "the DVD");
    private static final TextKey USB = TextKey.of("jsc.service.install.usb", "the USB drive");
    private static final TextKey BLU_RAY = TextKey.of("jsc.service.install.blu_ray", "the Blu-ray disc");
    private static final TextKey NOT_WRITTEN = TextKey.of("jsc.service.install.not_written",
            "The installation could not be written to the disk (no space or no disk).");
    private static final TextKey REBOOTING =
            TextKey.of("jsc.service.install.rebooting", "Installation complete. Rebooting into the new system ...");

    public InstallService(final IComputerTerminalHost terminal, final ServerLevel level,
                          final PackageService packages) {
        this.terminal = terminal;
        this.level = level;
        this.packages = packages;
    }

    /**
     * The programs on this machine: the ones its system came with ({@link Programs#shippedWith}), and the ones
     * installed onto it.
     */
    public List<ICliComputer.ProgramInfo> programs() {
        final List<ICliComputer.ProgramInfo> out = new ArrayList<>();
        if (this.terminal instanceof IOsHost host) {
            for (final ProgramSpec spec : Programs.shippedWith(host)) {
                out.add(new ICliComputer.ProgramInfo(spec.commandName(), spec.id().toString()));
            }
        }
        final ComputerConsoleState console = this.terminal.console();
        if (console != null) {
            for (final String id : console.installed()) {
                final ProgramSpec program = Programs.get(ResourceLocation.tryParse(id));
                if (program != null && !program.preinstalled()) {
                    out.add(new ICliComputer.ProgramInfo(program.commandName(), program.id().toString()));
                }
            }
        }
        return out;
    }

    /** The platform of the system installed on the machine, or null when it cannot be told. */
    @Nullable
    public Platform platform() {
        if (this.terminal instanceof IOsHost host) {
            final OsDef os = OsRegistry.getOs(host.installedOsId());
            return os == null ? null : os.platform();
        }
        return null;
    }

    /**
     * Whether the program with that id is on this machine: one that comes with its system, one installed, or a service
     * the Mainframe keeps.
     */
    public boolean has(@Nullable final ResourceLocation id) {
        final ProgramSpec spec = id == null ? null : OsRegistry.getProgram(id);
        if (spec == null) {
            return false;
        }
        // What comes with the system is written down as installed nowhere.
        final OsDef system = this.terminal instanceof IOsHost host ? OsRegistry.getOs(host.installedOsId()) : null;
        return system != null && OsRegistry.comesWith(system, spec) || this.packages.has(spec);
    }

    /**
     * Installs a program from the disc in a linked drive.
     *
     * <p>Installing is something the machine does over time, from that disc. Whether it can, and why not, is decided
     * in one place for every way of asking, so the prompt says exactly what the Setup window on a desktop would. The
     * program is named as a package manager takes it: by the package name its disc shows, or by its id.
     */
    public ICliComputer.OpResult install(final String programId) {
        final ProgramSpec program = Programs.named(programId);
        if (program == null) {
            return ICliComputer.OpResult.fail(NO_SUCH.with(programId));
        }
        /*
         * An engine installs the way every program does: from its disc, at the machine it lives on, written down
         * with the system so the memory it holds is counted. It used to be switched on from anywhere with no disc.
         */
        final MediaFormat medium = this.installMediumFor(program.id());
        if (medium == null) {
            return ICliComputer.OpResult.fail(NEEDS_DISC.with(program.commandName()));
        }
        final IOsHost machine = this.osHost();
        if (machine == null) {
            return ICliComputer.OpResult.fail(PackageService.NO_STORE);
        }
        final Optional<Text> refusal = SetupRunner.begin(machine, this.level, machine.hostAddress(), program, medium,
                false);
        return refusal.map(ICliComputer.OpResult::fail)
                .orElseGet(() -> ICliComputer.OpResult.ok(SETTING_UP.with(program.name(), driveName(medium))));
    }

    /**
     * Runs the setup on that program's disc with the words typed after its name ({@link SetupSwitches}). A program that
     * comes in parts asks for them in its window when nothing was said and {@code typist} is at the machine's desktop;
     * anywhere else it goes in with the usual ones, as any other does.
     */
    public ICliComputer.OpResult setup(final String programId, final List<String> words,
                                       @Nullable final ServerPlayer typist) {
        final ProgramSpec program = Programs.named(programId);
        final IOsHost machine = this.osHost();
        final SetupSwitches said = SetupSwitches.read(words);
        if (program == null || machine == null || machine.console() == null || !PartSetup.asks(machine, program)) {
            return said.unknown().isEmpty() ? this.install(programId)
                    : ICliComputer.OpResult.fail(UNKNOWN_SWITCH.with(said.unknown()));
        }
        final String id = program.id().toString();
        final IMediaDrive drive = this.driveWith(program.id());
        if (drive == null) {
            return ICliComputer.OpResult.fail(NEEDS_DISC.with(program.commandName()));
        }
        final String stranger = said.stranger(id);
        if (said.list() || !stranger.isEmpty() || !said.unknown().isEmpty()) {
            final Text parts = SWITCHES.with(program.displayName(), String.join(", ", ProgramParts.whole(id)));
            return said.list() ? ICliComputer.OpResult.ok(parts)
                    : ICliComputer.OpResult.fail(stranger.isEmpty() ? UNKNOWN_SWITCH.with(said.unknown()) : parts);
        }
        if (said.asks() && typist != null && typist.containerMenu instanceof DesktopMenu
                && machine.console().setup() == null) {
            SetupOffers.offer(machine, this.level, typist, machine.hostAddress(), drive.volume(), program,
                    drive.format());
            return ICliComputer.OpResult.ok(ASKING.with(program.displayName()));
        }
        final Set<String> there = PartSetup.present(machine.console(), id);
        final Set<String> parts = said.parts(id, there);
        if (!said.asks() && parts.equals(there)) {
            // Asked for what is there already, or to take out what is not: nothing is copied to say so.
            return ICliComputer.OpResult.ok(NOTHING_TO_CHANGE.with(program.displayName(), String.join(", ", there)));
        }
        final SetupChoice choice = new SetupChoice(parts, machine.console().copyOf(id).folder());
        // Run again with nothing said, a program that is there is refused as one already installed.
        final Optional<Text> refusal = SetupRunner.begin(machine, this.level, machine.hostAddress(), program,
                drive.format(), choice, !there.isEmpty() && !said.asks(), said.quiet(),
                there.isEmpty() ? null : changed(program.displayName(), there, parts));
        return refusal.map(ICliComputer.OpResult::fail).orElseGet(() -> ICliComputer.OpResult.ok(
                SETTING_UP.with(program.name(), driveName(drive.format()))));
    }

    /* What a setup run again did to the parts of a program, by the names its switches give them. */
    private static Text changed(final String program, final Set<String> had, final Set<String> has) {
        final String added = has.stream().filter(part -> !had.contains(part)).sorted()
                .collect(Collectors.joining(", "));
        final String taken = had.stream().filter(part -> !has.contains(part)).sorted()
                .collect(Collectors.joining(", "));
        return taken.isEmpty() ? PARTS_ADDED.with(program, added)
                : added.isEmpty() ? PARTS_TAKEN.with(program, taken) : PARTS_CHANGED.with(program, added, taken);
    }

    /** The machine as the thing that installs programs, whichever of the two the prompt is held by. */
    @Nullable
    private IOsHost osHost() {
        if (this.terminal instanceof IOsHost fromHost) {
            return fromHost;
        }
        return (BlockEntity) this.terminal instanceof IOsHost fromBlock ? fromBlock : null;
    }

    /** What the disc a program comes from is called at a prompt. */
    private static TextKey driveName(final MediaFormat medium) {
        return switch (medium) {
            case FLOPPY -> FLOPPY;
            case CD -> CD;
            case DVD -> DVD;
            case USB -> USB;
            case BLU_RAY -> BLU_RAY;
        };
    }

    /** The live installation this machine booted into, or null when it booted a system of its own. */
    @Nullable
    public LiveInstallState live() {
        final ComputerConsoleState console = this.terminal.console();
        return console == null ? null : console.liveInstall();
    }

    /**
     * Runs one line of a live installer against the installation in progress.
     *
     * <p>When the sequence finishes, the system it was building lands on the chosen disk, that disk becomes the one
     * the machine boots, and the machine reboots for real: the prompt closes, the POST replays, and the new system
     * comes up. The reboot is asked for rather than done here, because who is at the terminal is the shell's to know.
     *
     * @param reboot what to call once the new system is written and the machine should come up on it
     */
    public LiveTurn liveRun(final String line, final Runnable reboot) {
        final ComputerConsoleState console = this.terminal.console();
        final LiveInstallState state = console == null ? null : console.liveInstall();
        final BlockEntity machine = (BlockEntity) this.terminal;
        if (state == null || !(machine instanceof IOsHost computer)) {
            return new LiveTurn(false, List.of(new CliLine(ICliInstallation.NO_LIVE_MEDIUM.text(), CliStyle.ERROR)),
                    null, false);
        }
        // Asked for again for each command of a line, since a long one may leave the next a machine that has changed.
        final LiveTurn result = state.run(line, () -> this.worldOf(computer, state.distro()));
        machine.setChanged();
        if (!result.complete()) {
            return result;
        }
        // The sequence completed: the hand-installed system lands on the chosen disk and boots first.
        final ResourceLocation osId = ResourceLocation.fromNamespaceAndPath("jsc", state.distro().serializedName());
        final int target = slotOf(DiskTools.report(computer, null), state.targetDisk());
        /*
         * The session's own last word is that it reboots; whether it does is decided here, so the line the player
         * reads is this service's: the error when the system could not be written, the one reboot line when it was.
         */
        final int slot = target >= 0 ? target : computer.defaultInstallSlot();
        if (slot >= 0) {
            Installers.layOut(computer, slot, state.layout(DiskPartitions.layout(computer.diskInSlot(slot)).diskMb()));
        }
        if (!computer.installOs(osId, target)) {
            return new LiveTurn(false, List.of(new CliLine(NOT_WRITTEN.text(), CliStyle.ERROR)), null, false);
        }
        computer.setBootDiskSlot(target);
        carryOver(computer, state, target);
        /*
         * Ask the host for the console again rather than reusing the reference taken at the top of this
         * method: writing the system may have replaced the disk stack, and the console is bound to the
         * drive it was read from. Clearing the stale binding would leave the finished live session on
         * the newly written disk, so the machine would boot straight back into the installer.
         */
        this.terminal.console().clearLiveInstall();
        machine.setChanged();
        reboot.run();
        return LiveTurn.said(List.of(CliLine.plain(REBOOTING.text())));
    }

    /** What the shell of a live medium needs from the world: the machine it runs on, as it is now. */
    private LiveInstallState.Env worldOf(final IOsHost computer, final LiveInstallState.Distro distro) {
        final Era era = computer.installedEra() != null ? computer.installedEra() : HardwareEra.STANDARD;
        /*
         * Which firmware this machine has decides whether the disk needs a partition of its own for the
         * bootloader, and which target the bootloader is installed for. It is the machine's generation that
         * says so, exactly as it does for the self-test.
         */
        final boolean uefi = FirmwareKind.forEra(era) == FirmwareKind.UEFI;
        final boolean everyStep = distro == LiveInstallState.Distro.ARCH
                ? ComputersServerConfig.archEveryStep() : ComputersServerConfig.gentooEveryStep();
        return new LiveInstallState.Env(devicesOf(computer), this.packages.mirror().reachable(),
                this.level.getGameTime(), computer.cpuCores(), computer.maxCpuMhz(), SetupTiming.eraFactor(era),
                uefi, this.level.getDayTime(), everyStep, this.packages::whileInstalling,
                KernelNames.architecture(Platform.LINUX, computer.processorBits(), computer.processorIsa()),
                distro == LiveInstallState.Distro.NIXOS ? new NixDisc(computer, this.packages) : null);
    }

    /* What the live system calls the disk in that slot. */
    private static String nameIn(final DiskReport report, final int slot) {
        return report.disks().stream().filter(disk -> disk.slot() == slot).map(DiskReport.Disk::linux).findFirst()
                .orElseGet(() -> LinuxDisks.cabled(slot));
    }

    /*
     * The slot of the disk of that name, or -1. An installation begun before a disk was named by its kind has each
     * by the letter of its slot, so a letter no disk answers to is read as that.
     */
    private static int slotOf(final DiskReport report, final String name) {
        for (final DiskReport.Disk disk : report.disks()) {
            if (disk.linux().equals(name)) {
                return disk.slot();
            }
        }
        return name.length() == 3 && name.startsWith("sd") ? name.charAt(2) - 'a' : -1;
    }

    /**
     * The devices the live system sees: every installed disk, in slot order (sda, sdb, nvme0n1), with the size that is
     * really written on it, so the tools print the disk the player put in rather than a made-up one, and with what is
     * on it already, so nobody writes over a system they did not know was there.
     */
    private static List<LiveInstallState.Device> devicesOf(final IOsHost computer) {
        final DiskReport report = DiskTools.report(computer, null);
        final List<LiveInstallState.Device> devices = new ArrayList<>();
        for (int i = 0; i < computer.diskSlots(); i++) {
            final ItemStack stack = computer.diskInSlot(i);
            if (HardwareRegistry.disk(stack) instanceof DiskSpec disk) {
                final long sizeMb = disk.capacityItems() * EraStorage.mbPerItem(disk.era());
                /* How fast the disk is goes with it, since making a filesystem and unpacking onto it are its work. */
                devices.add(new LiveInstallState.Device(nameIn(report, i),
                        (int) Math.min(Integer.MAX_VALUE, sizeMb), disk.tier().speedMultiplier(),
                        heldOn(stack, i, report)));
            }
        }
        return devices;
    }

    /**
     * What is on the disk in that slot: its partitions once a table was written on it or something was put on it, and
     * null for one fresh from its box, which reads as one empty partition everywhere else and has no table yet.
     */
    @Nullable
    private static DiskReport.Disk heldOn(final ItemStack stack, final int slot, final DiskReport report) {
        for (final DiskReport.Disk disk : report.disks()) {
            if (disk.slot() == slot) {
                final boolean used = disk.parts().stream()
                        .anyMatch(part -> part.usedMb() > 0L || !part.system().isEmpty());
                return used || DiskPartitions.written(stack) ? disk : null;
            }
        }
        return null;
    }

    /**
     * Carries into the installed system what the player chose while building it.
     *
     * <p>Without this the whole sequence is theatre: the distribution lands on the disk and every decision made
     * getting it there is thrown away, so a machine somebody spent half an hour naming, laying out and fitting
     * with packages comes up nameless and bare. The name, the filesystem table, the build options and the
     * packages are what a person really decided, and each of them goes where that system keeps it.
     */
    private void carryOver(final IOsHost computer, final LiveInstallState state, final int target) {
        final ComputerConsoleState console = computer.console();
        if (console == null) {
            return;
        }
        if (!state.chosenName().isEmpty()) {
            // The name written into /etc/hostname is the system's hostname, the one its prompt and its network say;
            // the machine is described by it too until it is given another description.
            computer.setCustomName(state.chosenName());
            console.setChosenHostname(Hostnames.normalize(state.chosenName()));
        }
        if (state.distro() == LiveInstallState.Distro.NIXOS) {
            NixInstall.byHand(computer, this.level, state.filesOf("/" + NixGenerations.FOLDER), state.generation());
        }
        for (final String pkg : state.askedFor()) {
            final ProgramSpec program = Programs.get(ResourceLocation.tryParse(
                    pkg.contains(":") ? pkg : "jsc:" + pkg.toLowerCase(Locale.ROOT)));
            if (program != null) {
                console.install(program.id().toString());
            }
        }
        /*
         * The table goes onto the disk it describes, so the installed system can read back the line its own
         * bootloader was pointed at rather than taking it on trust.
         */
        final String table = state.filesystemTable();
        if (!table.isEmpty()) {
            writeSetting(computer, target, "etc/fstab", table);
        }
        /*
         * The build options go with it for the same reason: a system that builds what it installs goes on
         * building by them, so the jobs somebody gave it while installing are the jobs it compiles with.
         */
        final String options = state.buildOptions();
        if (!options.isEmpty()) {
            writeSetting(computer, target, MakeOpts.ON_DISK, options);
        }
        // And the menu grub-mkconfig wrote, so the file the installed system lists is the one it boots by.
        final String menu = state.bootloaderConfig();
        if (!menu.isEmpty()) {
            writeSetting(computer, target, "boot/grub/grub.cfg", menu);
        }
    }

    /**
     * Puts one of the system's own settings files on the disk it was written to, where that system keeps it: from the
     * disk's root and with no leading slash, as every file is kept, so it stands in the folder the system lists rather
     * than in a second one of the same name.
     */
    private static void writeSetting(final IOsHost computer, final int target, final String path,
                                     final String content) {
        final int slot = target >= 0 ? target : computer.defaultInstallSlot();
        if (slot < 0) {
            return;
        }
        final ItemStack disk = computer.diskInSlot(slot);
        if (!DriveVolumes.isDisk(disk)) {
            return;
        }
        FilesystemContents now = DiskFiles.of(disk);
        final String[] parts = path.split("/");
        String dir = "";
        for (int i = 0; i < parts.length - 1; i++) {
            dir = dir.isEmpty() ? parts[i] : dir + "/" + parts[i];
            now = now.withDir(dir);
        }
        DiskFiles.set(disk, now.with(new StoredFile(path, FileType.CFG, content)));
    }

    /**
     * The programs whose install media sit in this machine's drives right now, in the machine's order of its drives.
     * What a tool that installs "whatever is in the drive" has to choose from.
     */
    public List<ProgramSpec> onMedia() {
        final List<ProgramSpec> out = new ArrayList<>();
        if (!(this.terminal instanceof IOsHost computer)) {
            return out;
        }
        for (final IMediaDrive drive : MachineMedia.of(computer, this.level).drives()) {
            final ProgramSpec spec = drive.installs(MediaKind.PROGRAM_INSTALL) ? Programs.get(drive.payload()) : null;
            if (spec != null) {
                out.add(spec);
            }
        }
        return out;
    }

    /** The format of the disc a program's installer sits on in a linked drive, or null when none does. */
    @Nullable
    private MediaFormat installMediumFor(final ResourceLocation programId) {
        final IMediaDrive drive = this.driveWith(programId);
        return drive == null ? null : drive.format();
    }

    /* The linked drive a program's installer is in, or null when none holds it. */
    @Nullable
    private IMediaDrive driveWith(final ResourceLocation programId) {
        if (!(this.terminal instanceof IOsHost computer)) {
            return null;
        }
        for (final IMediaDrive drive : MachineMedia.of(computer, this.level).drives()) {
            if (drive.kind() == MediaKind.PROGRAM_INSTALL && programId.equals(drive.payload())) {
                return drive;
            }
        }
        return null;
    }

}
