/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.LinuxDisks;
import dev.jstech.computers.os.nix.INixDisc;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;

/**
 * An installation done by hand from a live medium, as the shell of that medium drives it.
 *
 * <p>The player runs the real steps in the real order and is refused, in the real tool's words, whatever a real
 * machine would refuse at that point. The steps that take time are left running in front of the terminal and
 * do what they are for when they end, so what is recorded here is always what is really on the disk.
 *
 * <p>This is where a line is sent to whatever answers it. The files the session touches, the disks, how far
 * the installation has got, and each distribution's own steps are things of their own beside it. Pure, no
 * Minecraft types, so every sequence is tested without the game; what it needs of the world comes in through
 * {@link Env}.
 */
@TextHolder
public final class LiveInstallState {

    private final Distro distro;
    private final boolean overNetwork;
    private final LiveFiles files;
    private final LiveDisks disks;
    private final LiveProgress progress = new LiveProgress();
    private final GentooSteps gentoo;
    private final ArchSteps arch;
    private final BootloaderSteps bootloader;
    private final NixSteps nixos;
    private final PartedTool parted;
    private final SettingsSteps settings;

    /**
     * Every verb {@link #run} answers to, which is also every verb the shell of a live medium accepts.
     *
     * <p>It lives here, beside the switch that answers them, because a second list in the shell drifted from
     * this one once, and a verb answered here and refused there is a verb nobody can type.
     */
    public static final List<String> VERBS = List.of(
            "ls", "du", "cat", "less", "more", "cd", "echo", "nano", "mkdir", "lsblk", "blkid", "fdisk", "mkfs.ext4",
            "mkfs", "mkfs.fat", "mkfs.vfat", "mount", "umount", "pacstrap", "pacman", "wget", "tar", "genfstab",
            "arch-chroot", "chroot", "source", "export", "env-update", "emerge-webrsync", "emerge", "eselect",
            "genkernel", "make", "hwclock", "hostname", "mkinitcpio", "grub-install", "grub-mkconfig", "exit",
            "reboot", "help", "parted", "nixos-generate-config", "nixos-install", "nixos-help");

    /* The verbs only one of the media answers to; typed at another, its shell has never heard of them. */
    private static final Set<String> OF_ARCH = Set.of("pacstrap", "pacman", "genfstab", "arch-chroot", "mkinitcpio");
    private static final Set<String> OF_GENTOO = Set.of("wget", "tar", "emerge", "emerge-webrsync", "eselect",
            "genkernel", "make");
    private static final Set<String> OF_NIXOS = Set.of("nixos-generate-config", "nixos-install", "nixos-help");
    /* What the two that end with a bootloader installed by hand have, and NixOS does from its file. */
    private static final Set<String> NOT_OF_NIXOS = Set.of("grub-install", "grub-mkconfig", "env-update", "hwclock");

    /**
     * What stands in front of the name of a file of the session wherever a file of the machine is named.
     *
     * <p>An editor asks the machine for a file by name, and these are not on any disk: they are the medium's
     * and the half-built system's, and they go when the session does. The mark is what sends the asking here.
     */
    public static final String FILE_SCHEME = "live:";

    /** The two shells' word for a command they do not have, which the steps that are not there yet say too. */
    static final TextKey BASH_NOT_FOUND = TextKey.of("jsc.install.live_install_state.bash_not_found",
            "bash: %s: command not found");
    static final TextKey ZSH_NOT_FOUND = TextKey.of("jsc.install.live_install_state.zsh_not_found",
            "zsh: command not found: %s");

    private static final TextKey NO_PIPES = TextKey.of("jsc.install.live_install_state.no_pipes",
            "The live medium's shell has no pipes: type one command on a line.");
    private static final TextKey SYNTAX_ERROR = TextKey.of("jsc.install.live_install_state.syntax_error",
            "bash: syntax error near unexpected token `%s'");
    private static final TextKey ON_ITS_OWN = TextKey.of("jsc.install.live_install_state.on_its_own",
            "%s: type it on a line of its own.");
    private static final TextKey FDISK_BAD_USAGE = TextKey.of("jsc.install.live_install_state.fdisk_bad_usage",
            "fdisk: bad usage");
    private static final TextKey FDISK_TRY_HELP = TextKey.of("jsc.install.live_install_state.fdisk_try_help",
            "Try 'fdisk --help' for more information.");
    private static final TextKey FDISK_CANNOT_OPEN = TextKey.of("jsc.install.live_install_state.fdisk_cannot_open",
            "fdisk: cannot open /dev/%s: No such file or directory");
    private static final TextKey NANO_DIRECTORY = TextKey.of("jsc.install.live_install_state.nano_directory",
            "nano: %s is a directory");
    private static final TextKey NANO_USAGE = TextKey.of("jsc.install.live_install_state.nano_usage",
            "Usage: nano [OPTIONS] [[+LINE[,COLUMN]] FILE]...");
    private static final TextKey CHROOT_NO_ROOT = TextKey.of("jsc.install.live_install_state.chroot_no_root",
            "chroot: cannot change root directory to '%s': No such file or directory");
    private static final TextKey CHROOT_NO_SHELL = TextKey.of("jsc.install.live_install_state.chroot_no_shell",
            "chroot: failed to run command '/bin/bash': No such file or directory");
    private static final TextKey LOGOUT = TextKey.of("jsc.install.live_install_state.logout", "logout");
    private static final TextKey REBOOT_INSIDE = TextKey.of("jsc.install.live_install_state.reboot_inside",
            "reboot: you are inside the new system. exit first.");
    private static final TextKey WILL_NOT_BOOT = TextKey.of("jsc.install.live_install_state.will_not_boot",
            "The new system will not boot:");
    private static final TextKey REBOOTING = TextKey.of("jsc.install.live_install_state.rebooting",
            "Rebooting into the new system ...");

    public LiveInstallState(final Distro distro) {
        this(distro, false);
    }

    /**
     * A live session of that distribution, started from its medium or, with {@code overNetwork}, brought over the
     * network from the Mirror: then no drive holds it, and taking a disc out ends nothing.
     */
    public LiveInstallState(final Distro distro, final boolean overNetwork) {
        this.distro = distro;
        this.overNetwork = overNetwork;
        this.files = new LiveFiles(distro == Distro.GENTOO ? "/mnt/gentoo" : "/mnt", LiveGuide.of(distro));
        this.disks = new LiveDisks(this.files.root(), new OnTheDisks());
        this.gentoo = new GentooSteps(this.files, this.disks, this.progress);
        this.arch = new ArchSteps(this.files, this.disks, this.progress);
        this.bootloader = new BootloaderSteps(distro, this.files, this.disks, this.progress);
        this.settings = new SettingsSteps(distro, this.files, this.progress);
        this.nixos = new NixSteps(this.files, this.disks, this.progress);
        this.parted = new PartedTool(this.disks);
        if (distro == Distro.GENTOO) {
            this.gentoo.mountDisc();
        }
    }

    /** The distributions that are installed by hand: two that are never installed otherwise, and NixOS's own disc for it. */
    public enum Distro implements IStableName {
        ARCH("arch", "Arch Linux"),
        GENTOO("gentoo", "Gentoo"),
        NIXOS("nixos", "NixOS");

        private static final StableNames<Distro> NAMES = StableNames.of(Distro.class);

        private final String serializedName;
        private final String shown;

        Distro(final String serializedName, final String shown) {
            this.serializedName = serializedName;
            this.shown = shown;
        }

        @Override
        public String serializedName() {
            return this.serializedName;
        }

        /** What it calls itself. */
        public String shown() {
            return this.shown;
        }

        /** The distribution a saved state names, or null for a name none declares. */
        static Distro find(final String name) {
            return NAMES.find(name);
        }
    }

    /**
     * A disk the machine really has, as the live shell sees it.
     *
     * @param name   the device name the shell gives it, {@code sda} for the first
     * @param sizeMb how big it is, so the tools print the disk the player actually put in
     * @param speed  how many times faster than a mechanical disk it is, which is how long writing to it takes
     * @param held   what is on it already, or null for a disk nothing was ever put on
     */
    public record Device(String name, int sizeMb, int speed, @Nullable DiskReport.Disk held) {

        /** A disk of that size with nothing on it. */
        public Device(final String name, final int sizeMb, final int speed) {
            this(name, sizeMb, speed, null);
        }

        /** A mechanical disk of that size with nothing on it. */
        public Device(final String name, final int sizeMb) {
            this(name, sizeMb, 1);
        }
    }

    /**
     * What the shell needs from the world for one command.
     *
     * @param mirror    whether a Mirror answers this machine, for what the disc does not have
     * @param cores     how many the processor has, which caps how much of a compile can happen at once
     * @param mhz       how fast it runs, which is the other half of how long a compile takes
     * @param eraFactor how much faster than the earliest machines this one's connection is
     * @param uefi      whether this machine's firmware boots the modern way, which decides whether the disk
     *                  needs a partition of its own for the bootloader and which target it is installed for
     * @param dayTime   the world's count of ticks across all its days, which is what a tool stamps a date from
     * @param everyStep whether this world asks for every step of the handbook rather than only the ones a
     *                  system cannot boot without
     * @param shelf     what the Mirror has, to be asked for a package by the name somebody typed
     * @param arch      what a Linux calls the processor, which the tools name in what they print
     * @param nix       what NixOS's medium finds of this machine, or null where no configuration is made
     */
    public record Env(List<Device> devices, boolean mirror, long now, int cores, int mhz, int eraFactor,
                      boolean uefi, long dayTime, boolean everyStep, MirrorPackage.IShelf shelf, String arch,
                      @Nullable INixDisc nix) {

        /** A machine no NixOS is being put on. */
        public Env(final List<Device> devices, final boolean mirror, final long now, final int cores, final int mhz,
                   final int eraFactor, final boolean uefi, final long dayTime, final boolean everyStep,
                   final MirrorPackage.IShelf shelf, final String arch) {
            this(devices, mirror, now, cores, mhz, eraFactor, uefi, dayTime, everyStep, shelf, arch, null);
        }

        /** A machine of the x86-64. */
        public Env(final List<Device> devices, final boolean mirror, final long now, final int cores, final int mhz,
                   final int eraFactor, final boolean uefi, final long dayTime, final boolean everyStep,
                   final MirrorPackage.IShelf shelf) {
            this(devices, mirror, now, cores, mhz, eraFactor, uefi, dayTime, everyStep, shelf, "x86_64");
        }

        /** Whether a device of that name is in the machine. */
        public boolean has(final String name) {
            return this.find(name) != null;
        }

        /** The device of that name, or null when the machine has none. */
        public Device find(final String name) {
            for (final Device device : this.devices) {
                if (device.name().equals(name)) {
                    return device;
                }
            }
            return null;
        }
    }

    /**
     * How the disk the new system goes on is to be left: the table the session wrote on it, or the one that was there,
     * what of it was made anew, where the system goes and which of its folders have a partition of their own.
     *
     * @param written whether the session wrote the table
     * @param gpt     whether it is a GPT one
     * @param parts   its partitions, in the order they lie
     * @param root    the partition the system goes on, or 0 for the whole disk
     * @param folders the folders on partitions of their own, each with the partition's number
     */
    public record Layout(boolean written, boolean gpt, List<Part> parts, int root, Map<String, Integer> folders) {

        public Layout {
            parts = List.copyOf(parts);
            folders = Map.copyOf(folders);
        }

        /** One of its partitions; {@code made} for one a filesystem was made on in the session. */
        public record Part(int number, long startMb, long sizeMb, boolean esp, boolean made, String label) {
        }
    }

    /** The system being put together, as what is done to the disks tells it. */
    private final class OnTheDisks implements LiveDisks.INewSystem {

        @Override
        public boolean laidOut() {
            return LiveInstallState.this.progress.base;
        }

        @Override
        public void rootGone() {
            LiveInstallState.this.progress.startOver();
            LiveInstallState.this.files.emptyNewSystem();
        }

        @Override
        public void bootloaderGone() {
            LiveInstallState.this.progress.bootloader = false;
        }
    }

    public Distro distro() {
        return this.distro;
    }

    /** Whether this session came over the network rather than from a medium in a drive. */
    public boolean overNetwork() {
        return this.overNetwork;
    }

    public boolean inChroot() {
        return this.files.inside();
    }

    /** The disk the new system goes on, by its name ({@code sda}, {@code nvme0n1}), or empty when none is chosen. */
    public String targetDisk() {
        return this.disks.targetDisk();
    }

    /** How the disk the new system goes on, which is that big, is to be left. */
    public Layout layout(final long diskMb) {
        final String disk = this.disks.targetDisk();
        final List<Layout.Part> parts = new ArrayList<>();
        for (final LiveDisks.Partition part : this.disks.placed(disk, diskMb)) {
            final String dev = part.on(disk);
            parts.add(new Layout.Part(part.number(), part.startMb(), part.sizeMb(), part.esp(), this.disks.made(dev),
                    this.disks.labelOf(dev)));
        }
        final Map<String, Integer> folders = new LinkedHashMap<>();
        this.disks.folders().forEach((folder, dev) -> {
            // A folder is one of the system's own disk; what lies on another is mounted by hand once it runs.
            if (LiveDisks.diskOf(dev).equals(disk)) {
                folders.put(folder.substring(1), LinuxDisks.numberOf(dev));
            }
        });
        final String root = this.disks.rootDevice();
        return new Layout(this.disks.labelled(disk), this.disks.label(disk).equals("gpt"), parts,
                root.equals(disk) ? 0 : LinuxDisks.numberOf(root), folders);
    }

    /** The files of a folder of the new system, by name: what of the session goes with it as it is. */
    public Map<String, String> filesOf(final String folder) {
        final String whole = this.files.inNewSystem(folder);
        final Map<String, String> out = new LinkedHashMap<>();
        for (final String name : this.files.namesIn(whole)) {
            final String text = this.files.read(whole + "/" + name);
            if (text != null) {
                out.put(name, text);
            }
        }
        return out;
    }

    /** The first generation NixOS's installation made of its configuration, as its file; empty for any other. */
    public String generation() {
        return this.nixos.generation();
    }

    /**
     * The live shell's prompt, in the distribution's own style.
     *
     * <p>It names where the session is standing, as those prompts do, with the root user's home written as a
     * tilde. Inside the new system it is that system's own root that is shown, not the mount point it hangs
     * off outside, because from in there that is where you are.
     */
    public String prompt() {
        return this.promptLine().text();
    }

    /** The same prompt in the colours each medium's shell really gives it. */
    public CliLine promptLine() {
        return LivePrompt.of(this.distro, this.files.inside(), this.files.cwdForPrompt());
    }

    /**
     * The name the player gave the machine while installing it, empty when they gave none.
     *
     * <p>Given with the tool for it or written into the file that holds it, which is the same thing done two
     * ways and both are how people do it.
     */
    public String chosenName() {
        final String made = this.nixos.hostName();
        return made.isEmpty() ? this.settings.chosenName() : made;
    }

    /** The packages the player asked for inside the new system, in the order they asked. */
    public List<String> askedFor() {
        return this.progress.askedFor();
    }

    /** The filesystem table the installation wrote, empty when it never wrote one. */
    public String filesystemTable() {
        final String table = this.files.read(this.files.inNewSystem("/etc/fstab"));
        return table == null ? "" : table;
    }

    /** The boot menu grub-mkconfig generated for the new system, empty when it was never generated. */
    public String bootloaderConfig() {
        final String menu = this.files.read(this.files.inNewSystem("/boot/grub/grub.cfg"));
        return menu == null ? "" : menu;
    }

    /** The host name the live medium reports. */
    public String hostname() {
        return this.settings.mediumName();
    }

    /** How many jobs the build options ask for, which is one until somebody writes otherwise. */
    public int makeJobs() {
        return this.gentoo.makeJobs();
    }

    /**
     * The build options the installation wrote, empty for a distribution that has none or a file never written.
     *
     * <p>They belong to the system and not to the install: every package it builds from then on is built by them.
     */
    public String buildOptions() {
        final String written = this.distro == Distro.GENTOO ? this.gentoo.buildOptions() : null;
        return written == null ? "" : written;
    }

    /** How long compiling the kernel takes on this machine, with what the build options ask of it. */
    public long compileTicks(final Env env) {
        return LiveTimes.compile(LiveTimes.KERNEL_WORK, LiveTimes.jobs(this.makeJobs(), env), env);
    }

    /**
     * The file an editor started with those words would open, as it was typed, or null when they name nothing
     * an editor can open: no file at all, or a directory.
     *
     * <p>The words are everything after the editor's name, so its options are among them and are passed over.
     */
    public String editable(final List<String> words) {
        String file = "";
        for (final String word : words) {
            if (!word.startsWith("-") && !word.startsWith("+")) {
                file = word;
            }
        }
        return file.isEmpty() || this.files.isDir(this.files.resolve(file)) ? null : file;
    }

    /** A file of the session as somebody standing in it names it, for an editor; null when there is none. */
    public String fileAt(final String typed) {
        return this.files.read(this.files.resolve(typed));
    }

    /**
     * What a directory of the session holds, named as somebody standing in it names it, each directory in it with a
     * stroke at its end; the one the session stands in when {@code typed} is empty.
     */
    public List<String> namesIn(final String typed) {
        final String whole = this.files.resolve(typed);
        final List<String> out = new ArrayList<>();
        for (final String name : this.files.namesIn(whole)) {
            out.add(this.files.isDir((whole.equals("/") ? "/" : whole + "/") + name) ? name + "/" : name);
        }
        return out;
    }

    /** Whether this distribution's medium has that verb: the two share most of them, and each has a few of its own. */
    public boolean has(final String verb) {
        return switch (this.distro) {
            case ARCH -> !OF_GENTOO.contains(verb) && !OF_NIXOS.contains(verb);
            case GENTOO -> !OF_ARCH.contains(verb) && !OF_NIXOS.contains(verb);
            case NIXOS -> !OF_ARCH.contains(verb) && !OF_GENTOO.contains(verb) && !NOT_OF_NIXOS.contains(verb);
        };
    }

    /**
     * The places a disk is mounted at while installing: the new system's root, and once that is mounted, the ones
     * inside it the bootloader's partition goes to.
     */
    public List<String> mountPoints() {
        final String root = this.files.root();
        return this.disks.mounted() ? List.of(root, root + "/boot", root + "/boot/efi", root + "/efi",
                root + "/home", root + "/var", root + "/srv") : List.of(root);
    }

    /**
     * The disks and partitions there are to name after {@code /dev/}: {@code disks}, each followed by the partitions
     * the session has written onto it.
     */
    public List<String> deviceNames(final List<String> disks) {
        final List<String> out = new ArrayList<>();
        for (final String disk : disks) {
            out.add(disk);
            this.disks.table(disk).forEach(partition -> out.add(partition.on(disk)));
        }
        return out;
    }

    /**
     * Writes a file of the session, which is what an editor closed on it does; false when the session is full, or
     * when a file stands where a folder above it would.
     */
    public boolean writeFileAt(final String typed, final String content) {
        final String whole = this.files.resolve(typed);
        if (this.files.underAFile(whole) || !this.files.roomFor(whole, content)) {
            return false;
        }
        this.files.write(whole, content);
        return true;
    }

    /** Runs one command line against the installation, on a machine that is all the while as {@code env} has it. */
    public LiveTurn run(final String line, final Env env) {
        return this.run(line, () -> env);
    }

    /**
     * Runs one command line against the installation.
     *
     * @param world what the shell needs from the world, asked for again for a command of the line that is run once a
     *              long one before it is done
     */
    public LiveTurn run(final String line, final Supplier<Env> world) {
        // Said rather than passed over: the rest of a line with a pipe would be read as words of its first command.
        if (piped(line)) {
            return LiveTurn.refused(NO_PIPES.text());
        }
        final String arch = world.get().arch();
        final List<LiveLine.Command> commands = LiveLine.of(LiveArch.typed(line, arch));
        if (commands == null) {
            return LiveTurn.refused(SYNTAX_ERROR.with("&&"));
        }
        return LiveArch.in(commands.size() == 1 ? this.command(commands.getFirst().text(), world.get())
                : this.commands(commands, true, false, world), arch);
    }

    public String serialize() {
        final LiveSaved out = new LiveSaved();
        out.put("distro", this.distro.serializedName());
        if (this.overNetwork) {
            out.put("network", "yes");
        }
        this.files.save(out);
        this.disks.save(out);
        this.progress.save(out);
        return out.write();
    }

    public static LiveInstallState deserialize(final String written) {
        final LiveSaved saved = LiveSaved.read(written);
        final Distro distro = Distro.find(saved.value("distro", ""));
        if (distro == null) {
            return null;
        }
        final LiveInstallState state = new LiveInstallState(distro, "yes".equals(saved.value("network", "")));
        state.files.load(saved);
        state.disks.load(saved);
        state.progress.load(saved);
        return state;
    }

    /**
     * Runs several commands of a line one after another, each as a shell has it: after {@code &&} only if the one
     * before worked. The first that takes time holds the terminal, and the ones after it wait for it to be done.
     *
     * @param worked whether what was run before the first of them worked
     * @param held   whether the terminal is being held for them, with nobody left to restart the machine or open an
     *               editor
     */
    private LiveTurn commands(final List<LiveLine.Command> commands, final boolean worked, final boolean held,
                              final Supplier<Env> world) {
        final List<CliLine> said = new ArrayList<>();
        boolean good = worked;
        for (int i = 0; i < commands.size(); i++) {
            final LiveLine.Command command = commands.get(i);
            if (command.afterGood() && !good) {
                continue;
            }
            final String verb = LiveLine.words(command.text())[0];
            final LiveTurn turn = verb.equals("nano") || held && verb.equals("reboot")
                    ? LiveTurn.refused(ON_ITS_OWN.with(verb)) : this.command(command.text(), world.get());
            said.addAll(turn.lines());
            if (turn.tool() != null) {
                return new LiveTurn(true, said, new LiveChain(turn.tool(), commands.subList(i, commands.size()),
                        (rest, went) -> this.commands(rest, went, true, world)), false);
            }
            if (turn.complete()) {
                return new LiveTurn(true, said, null, true);
            }
            good = turn.ok();
        }
        return new LiveTurn(good, said, null, false);
    }

    /** Runs one command. */
    private LiveTurn command(final String line, final Env env) {
        this.disks.see(env);
        final String[] parts = LiveLine.words(line);
        final String verb = parts[0].toLowerCase(Locale.ROOT);
        final String first = parts.length > 1 ? parts[1] : "";
        // A verb of another medium's is a word this shell has never heard.
        if (VERBS.contains(verb) && !this.has(verb)) {
            return LiveTurn.refused((this.distro == Distro.ARCH ? ZSH_NOT_FOUND : BASH_NOT_FOUND).with(verb));
        }
        return switch (verb) {
            case "ls" -> this.files.ls(List.of(parts).subList(1, parts.length));
            case "du" -> this.files.du(List.of(parts).subList(1, parts.length));
            case "cat" -> this.files.cat(first, false);
            case "less", "more" -> this.files.cat(first, true);
            case "cd" -> this.files.cd(first);
            case "echo" -> this.files.echo(line.trim());
            case "nano" -> this.nano(parts);
            case "mkdir" -> this.mkdir(parts);
            case "lsblk" -> this.files.redirected(line, this.disks.lsblk(env, mediumMb(this.distro),
                    mediumMount(this.distro)));
            case "blkid" -> this.files.redirected(line, this.disks.blkid(env));
            case "fdisk" -> this.fdisk(List.of(parts).subList(1, parts.length), env);
            case "mkfs.fat", "mkfs.vfat" -> this.disks.mkfsFat(List.of(parts).subList(1, parts.length), env);
            case "mkfs.ext4", "mkfs" -> this.disks.mkfsExt4(List.of(parts).subList(1, parts.length), env);
            case "parted" -> this.parted.run(List.of(parts).subList(1, parts.length), env);
            case "mount" -> this.disks.mount(parts, this.files);
            case "umount" -> this.disks.umount(parts, this.files);
            // The screen is the terminal's to clear; what comes after it on the line is run all the same.
            case "clear", "source", "export", "env-update" -> LiveTurn.silent();
            case "hwclock" -> this.settings.setClock();
            case "arch-chroot", "chroot" -> this.enter(verb, first);
            case "hostname" -> this.settings.hostname(parts);
            case "grub-install" -> this.bootloader.install(parts, env);
            case "grub-mkconfig" -> this.bootloader.config(line, env);
            case "exit" -> this.exit();
            case "reboot" -> this.reboot(env);
            case "help" -> LiveTurn.said(LiveGuide.help(this.distro));
            default -> switch (this.distro) {
                case GENTOO -> this.gentooVerb(verb, parts, line, env);
                case ARCH -> this.archVerb(verb, parts, line, env);
                case NIXOS -> this.nixosVerb(verb, parts, env);
            };
        };
    }

    /* Whether the line joins commands with a pipe, one in quotes being a letter of what is said. */
    private static boolean piped(final String line) {
        char quote = 0;
        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            if (quote != 0) {
                quote = c == quote ? 0 : quote;
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '|') {
                return true;
            }
        }
        return false;
    }

    /* How big the medium's own file system is, and where it is mounted while it runs. */
    private static int mediumMb(final Distro distro) {
        return switch (distro) {
            case ARCH -> 1_126;
            case GENTOO -> 749;
            case NIXOS -> 1_034;
        };
    }

    private static String mediumMount(final Distro distro) {
        return switch (distro) {
            case ARCH -> "/run/archiso/airootfs";
            case GENTOO -> "/run/initramfs/live";
            case NIXOS -> "/nix/.ro-store";
        };
    }

    private LiveTurn gentooVerb(final String verb, final String[] parts, final String line, final Env env) {
        return switch (verb) {
            case "wget" -> this.gentoo.wget(parts, env);
            case "tar" -> this.gentoo.tar(parts, line, env);
            case "emerge", "emerge-webrsync" -> this.gentoo.emerge(parts, line, env);
            case "eselect" -> this.gentoo.eselect(parts);
            case "genkernel" -> this.gentoo.genkernel(env);
            case "make" -> this.gentoo.make(line.trim(), env);
            default -> LiveTurn.refused(BASH_NOT_FOUND.with(verb));
        };
    }

    private LiveTurn nixosVerb(final String verb, final String[] parts, final Env env) {
        return switch (verb) {
            case "nixos-generate-config" -> this.nixos.generateConfig(parts, env);
            case "nixos-install" -> this.nixos.install(parts, env);
            case "nixos-help" -> this.files.cat(LiveFiles.HOME + "/install.txt", true);
            default -> LiveTurn.refused(BASH_NOT_FOUND.with(verb));
        };
    }

    private LiveTurn archVerb(final String verb, final String[] parts, final String line, final Env env) {
        return switch (verb) {
            case "pacstrap" -> this.arch.pacstrap(parts, env);
            case "genfstab" -> this.arch.genfstab(line, env);
            case "pacman" -> this.arch.pacman(parts, env);
            case "mkinitcpio" -> this.arch.mkinitcpio(env);
            default -> LiveTurn.refused(ZSH_NOT_FOUND.with(verb));
        };
    }

    /**
     * Opens the partition editor on a disk, which takes the terminal over until it is written or left; with -l, prints
     * the table of the disk named, or of every one, and leaves them as they are.
     */
    private LiveTurn fdisk(final List<String> words, final Env env) {
        final boolean lists = words.contains("-l") || words.contains("--list");
        final String arg = words.stream().filter(word -> !word.startsWith("-")).findFirst().orElse("");
        final String dev = LiveDisks.deviceName(arg);
        if (lists && dev.isEmpty()) {
            final List<CliLine> tables = new ArrayList<>();
            for (final Device disk : env.devices()) {
                tables.addAll(new FdiskProcess(this.disks, disk.name(), disk.sizeMb()).printed());
            }
            return LiveTurn.said(tables);
        }
        if (dev.isEmpty()) {
            return LiveTurn.refused(FDISK_BAD_USAGE.text(), FDISK_TRY_HELP.text());
        }
        final Device disk = env.find(dev);
        if (disk == null) {
            return LiveTurn.refused(FDISK_CANNOT_OPEN.with(dev));
        }
        final FdiskProcess editor = new FdiskProcess(this.disks, dev, disk.sizeMb());
        return lists ? LiveTurn.said(editor.printed()) : LiveTurn.running(editor);
    }

    /**
     * The editor, which says nothing when it opens: the shell gives it the terminal, and whatever it has to
     * say from then on it says on its own glass. What is answered here is only why it would not open.
     */
    private LiveTurn nano(final String[] parts) {
        final List<String> words = List.of(parts).subList(1, parts.length);
        if (this.editable(words) != null) {
            return LiveTurn.silent();
        }
        for (final String word : words) {
            if (!word.startsWith("-") && !word.startsWith("+")) {
                return LiveTurn.refused(NANO_DIRECTORY.with(word));
            }
        }
        return LiveTurn.refused(NANO_USAGE.text());
    }

    private LiveTurn mkdir(final String[] parts) {
        for (int i = 1; i < parts.length; i++) {
            if (!parts[i].startsWith("-")) {
                final LiveTurn made = this.files.mkdir(parts[i]);
                if (!made.ok()) {
                    return made;
                }
            }
        }
        return LiveTurn.silent();
    }

    /** Steps into the new system, by whichever of the two tools this distribution uses for it. */
    private LiveTurn enter(final String verb, final String point) {
        if (verb.equals("arch-chroot") && this.distro != Distro.ARCH) {
            return LiveTurn.refused(BASH_NOT_FOUND.with("arch-chroot"));
        }
        if (!point.equals(this.files.root())) {
            return LiveTurn.refused(CHROOT_NO_ROOT.with(point));
        }
        // With its disk not mounted the place is an empty folder of the medium's, with no shell in it to run.
        if (!this.progress.base || !this.disks.mounted()) {
            return LiveTurn.refused(CHROOT_NO_SHELL.text());
        }
        this.files.enter();
        return LiveTurn.silent();
    }

    /**
     * Leaves the shell, which says so: the medium's login shell in its own words, and the new system's by echoing
     * the command, which a shell prints as it is.
     */
    private LiveTurn exit() {
        if (!this.files.inside()) {
            return LiveTurn.said(LOGOUT.text());
        }
        this.files.leave();
        return LiveTurn.said("exit");
    }

    /** Restarts into the new system, or says everything that would stop it coming up. */
    private LiveTurn reboot(final Env env) {
        if (this.files.inside()) {
            return LiveTurn.refused(REBOOT_INSIDE.text());
        }
        // Gentoo's table is written by hand, so its check reads the lines themselves and shows them back.
        final boolean byHand = this.distro == Distro.GENTOO;
        final List<Text> missing = LiveChecklist.missing(this.distro, this.progress,
                byHand && this.gentoo.fstabNamesARoot(), byHand ? this.gentoo.fstabLinesRead() : "", this.disks,
                this.chosenName(), env.everyStep());
        if (!missing.isEmpty()) {
            final List<CliLine> out = new ArrayList<>();
            out.add(new CliLine(WILL_NOT_BOOT.text(), CliStyle.ERROR));
            for (final Text each : missing) {
                // The bullet is the layout of the list; what is missing is the item's own sentence.
                out.add(CliLine.build().add("  - ", CliStyle.ERROR).add(each, CliStyle.ERROR).done());
            }
            return LiveTurn.refused(out);
        }
        return LiveTurn.finished(REBOOTING.text());
    }
}
