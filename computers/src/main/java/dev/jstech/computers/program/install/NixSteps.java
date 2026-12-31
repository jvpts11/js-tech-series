/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import dev.jstech.computers.os.nix.INixDisc;
import dev.jstech.computers.os.nix.INixShelf;
import dev.jstech.computers.os.nix.NixConfig;
import dev.jstech.computers.os.nix.NixEvaluator;
import dev.jstech.computers.os.nix.NixGeneration;
import dev.jstech.computers.os.nix.NixVoices;
import dev.jstech.computers.os.nix.NixWork;
import dev.jstech.computers.os.nix.NixWriter;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.tty.TtyScript;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The steps that are NixOS's own (computers/docs/design/nixos.md): its two files written for the disk that is mounted,
 * and the whole machine made of them at once. There is no going into the new system to finish it by hand, since what
 * it is to be is all in the file; the file is changed and nixos-install run again until it is right.
 *
 * <p>The medium carries the system itself, so a machine alone installs it; the desktop, the services and the programs
 * its configuration asks for come from a Mirror.
 */
@TextHolder
final class NixSteps {

    private final LiveFiles files;
    private final LiveDisks disks;
    private final LiveProgress progress;

    /** Where the configuration is kept in a system, and where its first generation is. */
    static final String FOLDER = "/etc/nixos";
    static final String GENERATION = "/nix/var/nix/profiles/system-1-link";
    /** The machine's one account. */
    static final String ACCOUNT = "player";
    static final String RELEASE = "25.11";
    private static final String NAMELESS = "nixos";
    private static final int TICKS_PER_DAY = 24_000;
    private static final int MINUTES_PER_DAY = 1_440;
    private static final int MORNING = 360;
    /* What making the machine's own files costs whatever it is to be, in ticks. */
    private static final int LEAST_TICKS = 120;

    private static final TextKey NOT_MOUNTED = TextKey.of("jsc.install.nix.not_mounted",
            "error: %s is not mounted: mount the new root there first (mount /dev/<partition> %s)");
    private static final TextKey NO_BOOT = TextKey.of("jsc.install.nix.no_boot",
            "error: %s is not mounted: the boot menu goes on the partition the firmware reads");
    private static final TextKey NO_BOOT_HINT =
            TextKey.of("jsc.install.nix.no_boot_hint", "       (mount --mkdir /dev/<partition> %s)");
    private static final TextKey NO_CONFIGURATION = TextKey.of("jsc.install.nix.no_configuration",
            "error: %s doesn't exist (nixos-generate-config --root %s writes it)");
    private static final TextKey WRITING = TextKey.of("jsc.install.nix.writing", "writing");
    private static final TextKey MADE_OF = TextKey.of("jsc.install.nix.made_of", "what this machine is made of");
    private static final TextKey WANTED = TextKey.of("jsc.install.nix.wanted", "what you want it to be");
    private static final TextKey KEPT = TextKey.of("jsc.install.nix.kept",
            "warning: not overwriting existing %s");
    private static final TextKey FOUND = TextKey.of("jsc.install.nix.found", "Found:");
    private static final TextKey ONE_CARD = TextKey.of("jsc.install.nix.one_card", ", and 1 network card.");
    private static final TextKey CARDS = TextKey.of("jsc.install.nix.cards", ", and %s network cards.");
    private static final TextKey BUILDING =
            TextKey.of("jsc.install.nix.building", "building the configuration in %s...");
    private static final TextKey EVALUATING = TextKey.of("jsc.install.nix.evaluating", "evaluating");
    private static final TextKey OPTIONS =
            TextKey.of("jsc.install.nix.options", "%s options, %s of them yours");
    private static final TextKey NO_ROOM = TextKey.of("jsc.install.nix.no_room",
            "error: writing to file: No space left on device (%s needed, %s there)");
    private static final TextKey ALL_OR_NOTHING = TextKey.of("jsc.install.nix.all_or_nothing",
            "Nothing is put in place until all of it is ready. If it stops here, run it again.");
    private static final TextKey FINISHED = TextKey.of("jsc.install.nix.finished", "installation finished!");
    private static final TextKey THEN_REBOOT =
            TextKey.of("jsc.install.nix.then_reboot", "reboot starts the new system.");

    NixSteps(final LiveFiles files, final LiveDisks disks, final LiveProgress progress) {
        this.files = files;
        this.disks = disks;
        this.progress = progress;
    }

    /** {@code nixos-generate-config --root /mnt}: writes down the machine, and a configuration to begin from. */
    LiveTurn generateConfig(final String[] parts, final LiveInstallState.Env env) {
        final String root = this.root(parts);
        if (root == null) {
            return this.notMounted();
        }
        final INixDisc disc = env.nix();
        final NixWriter.Hardware hardware = disc.hardware(this.mounts());
        final String folder = root + FOLDER;
        final List<CliLine> said = new ArrayList<>();
        this.files.write(folder + "/" + NixWriter.HARDWARE, NixWriter.hardware(hardware));
        said.add(written(folder + "/" + NixWriter.HARDWARE, MADE_OF));
        final String configuration = folder + "/" + NixEvaluator.MAIN;
        if (this.files.isFile(configuration)) {
            said.add(new CliLine(KEPT.with(configuration), CliStyle.WARN));
        } else {
            this.files.write(configuration, NixWriter.configuration(new NixWriter.Start(NAMELESS, "", true, false,
                    List.of(), ACCOUNT, List.of()), disc.usual(), RELEASE));
            said.add(written(configuration, WANTED));
        }
        final CliLine.Builder found = CliLine.build().add(FOUND, CliStyle.DIM).plain(" ");
        final List<String> modules = new ArrayList<>(hardware.early());
        modules.addAll(hardware.modules());
        said.add(found.plain(String.join("  ", modules)).add(disc.networkCards() == 1 ? ONE_CARD.text()
                : CARDS.with(disc.networkCards()), CliStyle.DIM).done());
        return LiveTurn.said(said);
    }

    /** {@code nixos-install}: reads the configuration whole, and makes the machine of it on the disk that is mounted. */
    LiveTurn install(final String[] parts, final LiveInstallState.Env env) {
        final String root = this.root(parts);
        if (root == null || !root.equals(this.files.root())) {
            return this.notMounted();
        }
        final String boot = root + "/boot";
        if (env.uefi() && !this.disks.espMount().equals(boot)) {
            return LiveTurn.refused(NO_BOOT.with(boot), NO_BOOT_HINT.with(boot));
        }
        final String folder = root + FOLDER + "/";
        if (!this.files.isFile(folder + NixEvaluator.MAIN)) {
            return LiveTurn.refused(NO_CONFIGURATION.with(folder + NixEvaluator.MAIN, root));
        }
        final List<CliLine> said = new ArrayList<>();
        said.add(CliLine.plain(BUILDING.with(folder + NixEvaluator.MAIN)));
        final NixEvaluator.Result read = NixEvaluator.evaluate(env.nix().options(),
                name -> this.files.read(folder + name), ACCOUNT);
        if (read.fault() != null) {
            said.add(CliLine.plain(""));
            said.addAll(NixVoices.wrong(read.fault(), name -> this.files.read(folder + name)));
            return LiveTurn.refused(said);
        }
        final NixConfig config = read.config();
        said.add(CliLine.build().add(EVALUATING, CliStyle.CYAN).plain(" ")
                .plain(OPTIONS.with(String.format(Locale.ROOT, "%,d", env.nix().options().count()),
                        config.settings())).done());
        final NixGeneration made = NixGeneration.of(config, 1, env.dayTime() / TICKS_PER_DAY,
                (int) ((env.dayTime() % TICKS_PER_DAY * MINUTES_PER_DAY / TICKS_PER_DAY + MORNING) % MINUTES_PER_DAY));
        final Text refused = made.packages().isEmpty() ? null : env.nix().refuses(made.ids());
        if (refused != null) {
            said.add(CliLine.plain(""));
            said.add(CliLine.build().add("error: ", CliStyle.ERROR).plain(refused).done());
            return LiveTurn.refused(said);
        }
        final int programs = made.ids().stream().mapToInt(env.nix()::sizeMb).sum();
        final long needed = (long) env.nix().systemMb() + programs;
        final long room = this.disks.sizeOf(this.disks.rootDevice(), env);
        if (needed > room) {
            return LiveTurn.refused(NO_ROOM.with(NixVoices.size(needed), NixVoices.size(room)));
        }
        said.addAll(NixVoices.idle(config.idle()));
        return LiveTurn.running(this.making(said, config, made, env));
    }

    /** The generation the installation made, as the file it is kept as; empty while there is none. */
    String generation() {
        final String kept = this.files.read(this.files.inNewSystem(GENERATION));
        return kept == null ? "" : kept;
    }

    /** The name the machine was made with, empty while it is not made. */
    String hostName() {
        final String kept = this.generation();
        return kept.isEmpty() ? "" : NixGeneration.read(1, kept).hostName();
    }

    /** What is wrong in that file of the machine's, or null: what the editor says as it is written. */
    @Nullable
    static String nameIn(final String path) {
        final int folder = path.indexOf(FOLDER + "/");
        return folder < 0 || !path.endsWith(".nix") ? null : path.substring(folder + FOLDER.length() + 1);
    }

    private TtyScript making(final List<CliLine> said, final NixConfig config, final NixGeneration made,
                             final LiveInstallState.Env env) {
        final NixWork work = new NixWork(this.things(made, env));
        final LiveInstallState.Device disk = env.find(LiveDisks.diskOf(this.disks.rootDevice()));
        final int ticks = LEAST_TICKS + LiveTimes.read(work.sizeMb(NixWork.Source.DISC), env)
                + (work.sizeMb(NixWork.Source.MIRROR) > 0 ? LiveTimes.fetch(work.sizeMb(NixWork.Source.MIRROR), env) : 0)
                + LiveTimes.write(env.nix().systemMb(), disk == null ? 1 : disk.speed());
        final String name = made.hostName().isEmpty() ? NAMELESS : made.hostName();
        final List<CliLine> under = new ArrayList<>(List.of(CliLine.plain(""), CliLine.plain("")));
        under.addAll(NixVoices.willBe(config, name, config.desktops().stream().map(INixShelf.Entry::name).toList()));
        under.add(CliLine.plain(""));
        under.add(new CliLine(ALL_OR_NOTHING.text(), CliStyle.DIM));
        return TtyScript.script().sayAll(said).say("").say(NixVoices.toGet(work)).say("").board(ticks, done -> {
            final List<CliLine> lines = new ArrayList<>(NixVoices.getting(work, "nixos-system-" + name + "-" + RELEASE,
                    ticks, done));
            lines.addAll(under);
            return lines;
        }).effect(() -> this.laidOut(made)).say("")
                .say(CliLine.build().add(FINISHED, CliStyle.OK).plain(" ").plain(THEN_REBOOT.text()).done()).done();
    }

    private List<NixWork.Thing> things(final NixGeneration made, final LiveInstallState.Env env) {
        final List<NixWork.Thing> out = new ArrayList<>(List.of(disc("linux-6.18", 142), disc("systemd-258", 21)));
        for (final NixGeneration.Held one : made.packages()) {
            out.add(new NixWork.Thing(one.name() + "-" + one.version(), env.nix().sizeMb(one.id()),
                    NixWork.Source.MIRROR));
        }
        out.add(new NixWork.Thing("etc-os-release", 1.0, NixWork.Source.HERE));
        out.add(new NixWork.Thing("initrd-linux-6.18", 38.0, NixWork.Source.HERE));
        for (final String word : List.of("linux-firmware:131", "sigmalibc-2.40:7", "scc-libs-14.3:9", "bash-5.3:2",
                "coreutils-9.8:3", "util-linux-2.41:4", "nix-2.31:14", "openssl-3.6:6", "openssh-10.2:3", "sudo-1.9:2",
                "nano-8.6:1", "iproute2-6.17:2", "kmod-34:1", "shadow-4.18:2", "dbus-1.16:1", "zstd-1.5:1",
                "grep-3.12:1", "sed-4.9:1", "gawk-5.3:2", "less-679:1", "findutils-4.10:1", "gnutar-1.35:1")) {
            final int colon = word.indexOf(':');
            out.add(disc(word.substring(0, colon), Integer.parseInt(word.substring(colon + 1))));
        }
        for (final String here : List.of("system-path", "system-units", "users-groups.json", "boot.json")) {
            out.add(new NixWork.Thing(here, 1.0, NixWork.Source.HERE));
        }
        return out;
    }

    /* The whole of the system is on the disk at once, its kernel and what starts it with it. */
    private void laidOut(final NixGeneration made) {
        this.progress.base = true;
        this.progress.fstab = true;
        this.progress.kernelBuilt = true;
        this.progress.initramfs = true;
        this.progress.bootloader = true;
        this.progress.grubConfig = true;
        for (final String dir : new String[]{"/bin", "/boot", "/etc", "/home", "/nix/store", "/root", "/run", "/usr",
            "/var"}) {
            this.files.makeDir(this.files.inNewSystem(dir));
        }
        this.files.write(this.files.inNewSystem(GENERATION), made.text());
        if (!made.hostName().isEmpty()) {
            this.files.write(this.files.inNewSystem("/etc/hostname"), made.hostName());
        }
    }

    /* The place the new system is mounted, as the tools are told it or take it to be; null when nothing is there. */
    @Nullable
    private String root(final String[] parts) {
        String root = this.files.root();
        for (int i = 1; i < parts.length - 1; i++) {
            root = parts[i].equals("--root") ? parts[i + 1] : root;
        }
        final String at = root.length() > 1 && root.endsWith("/") ? root.substring(0, root.length() - 1) : root;
        return at.equals(this.files.root()) && this.disks.mounted() ? at : null;
    }

    private LiveTurn notMounted() {
        return LiveTurn.refused(NOT_MOUNTED.with(this.files.root(), this.files.root()));
    }

    /* The new system's file systems, by the names a person gave them where they gave one. */
    private List<NixWriter.Mounted> mounts() {
        final List<NixWriter.Mounted> out = new ArrayList<>();
        final Set<String> seen = new LinkedHashSet<>();
        out.add(new NixWriter.Mounted("/", this.disks.pathOf(this.disks.rootDevice()), "ext4"));
        seen.add("/");
        if (!this.disks.espMount().isEmpty()) {
            final String point = this.disks.espMount().substring(this.files.root().length());
            out.add(new NixWriter.Mounted(point, this.disks.pathOf(this.disks.espDevice()), "vfat"));
            seen.add(point);
        }
        this.disks.folders().forEach((folder, device) -> {
            if (seen.add(folder)) {
                out.add(new NixWriter.Mounted(folder, this.disks.pathOf(device), "ext4"));
            }
        });
        return out;
    }

    private static NixWork.Thing disc(final String name, final double size) {
        return new NixWork.Thing(name, size, NixWork.Source.DISC);
    }

    private static CliLine written(final String path, final TextKey what) {
        return CliLine.build().add(WRITING, CliStyle.DIM).add(" " + path, CliStyle.CYAN).plain("  ")
                .add(what, CliStyle.DIM).done();
    }
}
