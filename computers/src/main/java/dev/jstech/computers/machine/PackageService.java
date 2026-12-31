/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.IMainframeService;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.mirror.MirrorIndex;
import dev.jstech.computers.mirror.MirrorReach;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliPackages;
import dev.jstech.computers.program.cli.SigmaCommands;
import dev.jstech.computers.program.install.MirrorPackage;
import dev.jstech.computers.program.install.voice.PackageManagerVoices;
import dev.jstech.computers.program.tty.TtyScriptProcess;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * The packages a machine installs over its network's Mirror, in the words of its own package manager.
 *
 * <p>The Mirror itself, which is the network's and not the machine's, is {@link MirrorService}; the packages players
 * publish on it are installed by {@link CommunityPackages}. A machine that cannot reach a serving Mirror is told so
 * in the words its own package manager would use, because that is what a player reads at the prompt.
 */
@TextHolder
public final class PackageService {

    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    private final MirrorService mirror;
    private final CommunityPackages community;
    private final InstallGates gates;

    /** What every way of installing says on a machine that has nowhere to keep what it installs. */
    static final TextKey NO_STORE =
            TextKey.of("jsc.service.package.no_store", "this computer cannot store installed programs");

    /* What the machine has to say, marked off from what the player typed. */
    private static final TextKey NOTICE = TextKey.of("jsc.service.package.notice", ">>> %s");
    private static final TextKey NO_MANAGER = TextKey.of("jsc.service.package.no_manager",
            "this system installs programs from install media, not a package manager");
    private static final TextKey UP_TO_DATE =
            TextKey.of("jsc.service.package.up_to_date", "All packages are up to date.");
    private static final TextKey SETTING_UP_VERSION =
            TextKey.of("jsc.service.package.setting_up_version", "Setting up %s (%s) ...");
    private static final TextKey UPDATED_ONE = TextKey.of("jsc.service.package.updated_one", "Updated %s package.");
    private static final TextKey UPDATED_MANY =
            TextKey.of("jsc.service.package.updated_many", "Updated %s packages.");
    private static final TextKey ALREADY_NEWEST =
            TextKey.of("jsc.service.package.already_newest", "%s is already the newest version");
    /* pkg's two lines for a package already there, kept apart so the second can be coloured as the outcome. */
    private static final TextKey INTEGRITY_CHECKED = TextKey.of("jsc.service.package.integrity_checked",
            "Checking integrity... done (0 conflicting)");
    private static final TextKey NEWEST_INSTALLED = TextKey.of("jsc.service.package.newest_installed",
            "The most recent versions of packages are already installed");
    private static final TextKey SET_UP = TextKey.of("jsc.service.package.set_up", "Setting up %s ... done");
    private static final TextKey NOT_SET_UP = TextKey.of("jsc.service.package.not_set_up", "%s could not be set up");
    private static final TextKey REMOVED_LEFT_BEHIND = TextKey.of("jsc.service.package.removed_left_behind",
            "removed %s, which nothing here runs any more");
    /* The lock a second apt or pacman finds held while the first is still at work. */
    private static final TextKey APT_LOCKED = TextKey.of("jsc.service.package.apt_locked",
            "Unable to acquire the dpkg frontend lock (/var/lib/dpkg/lock-frontend), is another process using it?");
    private static final TextKey PACMAN_LOCKED = TextKey.of("jsc.service.package.pacman_locked",
            "failed to init transaction (unable to lock database)");
    /* Said only of what no figure tells: a processor, video memory or a disk too small is named, with its figure. */
    private static final TextKey UNMET =
            TextKey.of("jsc.service.package.unmet", "unmet requirements (hardware or free disk space)");

    public PackageService(final IComputerTerminalHost terminal, final ServerLevel level, final FileService files,
                          final IqlService iql) {
        this.terminal = terminal;
        this.level = level;
        this.mirror = new MirrorService(terminal, level, files, iql);
        this.community = new CommunityPackages(terminal, files, this.mirror, this::hasRuntime);
        this.gates = new InstallGates(terminal);
    }

    /** The network's Mirror, as this machine reaches it. */
    public MirrorService mirror() {
        return this.mirror;
    }

    /** Lays a player's desktop on the machine as its package installs, for a system of theirs that starts it. */
    public ICliComputer.OpResult layDesktop(final PlayerDesktop desktop) {
        return this.community.lay(desktop);
    }

    /** The system installed on the machine, or null when it has none, or is not a machine that takes one. */
    @Nullable
    public OsDef installedOs() {
        final BlockEntity machine = (BlockEntity) this.terminal;
        return machine instanceof IOsHost host ? host.installedOs() : null;
    }

    /** The installed system's package manager; {@code NONE} on the platforms that install from media instead. */
    public PackageManagerKind manager() {
        final OsDef os = this.installedOs();
        return os == null ? PackageManagerKind.NONE : os.packageManager();
    }

    /** Whether the named program is on this machine: installed at its console, or a service flag on a Mainframe. */
    public boolean has(final ProgramSpec spec) {
        final BlockEntity machine = (BlockEntity) this.terminal;
        if (machine instanceof MainframeBlockEntity mf && mf.service(spec.id()) != null) {
            return mf.service(spec.id()).installed();
        }
        final ComputerConsoleState console = this.terminal.console();
        return console != null && console.isInstalled(spec.id().toString());
    }

    /**
     * Every package that could be installed on the platform THIS machine runs. Reading the platform (rather than
     * assuming Linux) is what lets the Frames manager see the Frames-only software.
     */
    public List<ProgramSpec> platformPrograms() {
        final OsDef os = this.installedOs();
        final List<ProgramSpec> able = offeredFor(os == null ? Platform.LINUX : os.platform());
        // A system that comes with a desktop of its own starts that one whatever else is on it, so it takes no other.
        if (os != null && os.bundledDesktop().isPresent()) {
            able.removeIf(spec -> spec.kind() == ProgramKind.DESKTOP_ENVIRONMENT);
        }
        return able;
    }

    /**
     * The packages a manager on THIS machine can offer: what the mirrors its sources list reaches hold of its
     * system's repository (computers/docs/design/internet.md).
     */
    public List<ProgramSpec> offered() {
        final Map<String, MirrorIndex.Entry> held = this.reach().held();
        final List<ProgramSpec> out = new ArrayList<>();
        for (final ProgramSpec spec : this.platformPrograms()) {
            if (held.containsKey(spec.commandName())) {
                out.add(spec);
            }
        }
        return out;
    }

    /** What this machine's package manager reaches through its sources list. */
    public MirrorReach.Reach reach() {
        return this.mirror.reach();
    }

    /**
     * The packages a manager for that platform can offer: everything installable that runs there. Shared so a
     * snapshot laid down whole at install time (before a manager on the machine itself could be asked) and this
     * class's own packages menu never drift apart over which programs a platform is offered.
     */
    static List<ProgramSpec> offeredFor(final Platform platform) {
        final List<ProgramSpec> out = new ArrayList<>();
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.installable() && spec.platforms().contains(platform)) {
                out.add(spec);
            }
        }
        return out;
    }

    /**
     * What the Mirror has under that name for a Linux system that is still being built by hand, or null when it
     * has nothing by it.
     *
     * <p>The machine has no system of its own yet to say what it runs, or has a different one on another disk,
     * so this goes by what a Linux system can run and not by what is installed. A service is left out: those
     * are switched on by the machine that runs them once it is up, not laid onto a disk beforehand.
     *
     * @param hasATree whether the system being built files its packages by category, and so knows them by those
     *                 names as well
     */
    @Nullable
    public MirrorPackage whileInstalling(final String typed, final boolean hasATree) {
        final List<ProgramSpec> able = new ArrayList<>();
        for (final ProgramSpec spec : OsRegistry.programs()) {
            /*
             * The hardware is the one thing that is already true of a machine still being built by hand, so the era
             * rule every other way of installing keeps is kept here too.
             */
            if (spec.installable() && !spec.kind().runsInBackground() && spec.platforms().contains(Platform.LINUX)
                    && this.served(spec) && this.gates.machine(spec) == null && this.gates.era(spec) == null) {
                able.add(spec);
            }
        }
        final ProgramSpec meant = named(typed, able, hasATree);
        return meant == null ? null : SourceChains.packageOf(meant);
    }

    /** Whether a Mirror Server this machine reaches holds the program: a mirror has what was brought to it. */
    public boolean served(final ProgramSpec spec) {
        return this.reach().held().containsKey(spec.commandName());
    }

    /**
     * What the Mirror has for this machine: first what it can serve, each saying whether the machine already has
     * it, then whatever players on this network have published, marked as theirs.
     */
    public List<ICliComputer.PackageInfo> available() {
        if (!this.mirror.reachable()) {
            return List.of();
        }
        final List<ICliComputer.PackageInfo> out = new ArrayList<>();
        for (final ProgramSpec spec : this.offered()) {
            /*
             * A search reads what the package is and does as well as what it is called: looking for a desktop found
             * only the one with the word in its name, and none of the desktop environments.
             */
            out.add(new ICliComputer.PackageInfo(spec.commandName(), spec.displayName()
                    + (spec.kind().runsInBackground() ? " (service)" : ""), this.has(spec), false,
                    spec.description() + " " + spec.kind().serializedName().replace('_', ' ')));
        }
        // A player's package this machine has is marked so, as one of the mod's is.
        final ComputerConsoleState console = this.terminal.console();
        for (final ICliComputer.PackageInfo shelved : this.mirror.shelved()) {
            out.add(new ICliComputer.PackageInfo(shelved.name(), shelved.description(),
                    console != null && console.communityProgram(shelved.name()) != null, true));
        }
        return out;
    }

    /**
     * What this machine has installed, the mod's programs and the players' alike. Read from the machine itself, so it
     * answers off the network as well as on it.
     */
    public List<ICliComputer.PackageInfo> installed() {
        final List<ICliComputer.PackageInfo> out = new ArrayList<>();
        for (final ProgramSpec spec : this.platformPrograms()) {
            if (this.has(spec)) {
                out.add(new ICliComputer.PackageInfo(spec.commandName(), spec.displayName()
                        + (spec.kind().runsInBackground() ? " (service)" : ""), true));
            }
        }
        final ComputerConsoleState console = this.terminal.console();
        if (console != null) {
            for (final ComputerConsoleState.Community program : console.community()) {
                out.add(new ICliComputer.PackageInfo(program.name(), program.house(), true, true));
            }
        }
        return out;
    }

    /** What stands between this machine and a program it is asked to install. */
    InstallGates gates() {
        return this.gates;
    }

    /**
     * What the prompt prints ahead of the next command, each line handed over once: what the machine itself has to
     * say, which happened as the world loaded.
     */
    public List<Text> notices() {
        final List<Text> out = new ArrayList<>();
        if ((BlockEntity) this.terminal instanceof AbstractComputerBlockEntity computer) {
            for (final Text notice : computer.programs().drainNotices()) {
                out.add(NOTICE.with(notice));
            }
        }
        return out;
    }

    /**
     * Installs the named package from the network's Mirror, in the words the machine's package manager uses.
     *
     * <p>A manager that builds what it installs leaves the build running in front of the terminal, and the
     * program is on the machine when that build ends. Every other answer is given at once.
     *
     * @param ask whether the manager was told to list what it would do and ask before doing it
     */
    public ICliPackages.Installing install(final String name, final boolean ask) {
        final String wanted = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        final ICliComputer.OpResult early = this.beforeTheMirror(wanted);
        if (early != null) {
            return ICliPackages.Installing.said(early);
        }
        final ProgramSpec spec = this.offeredAs(wanted);
        if (spec == null) {
            return ICliPackages.Installing.said(ICliComputer.OpResult.fail(ICliPackages.UNABLE_TO_LOCATE.with(wanted)));
        }
        final ICliComputer.OpResult stopped = this.whyNotHere(spec);
        if (stopped != null) {
            return ICliPackages.Installing.said(stopped);
        }
        final BlockEntity machine = (BlockEntity) this.terminal;
        final ComputerConsoleState console = this.terminal.console();
        if (this.manager().compilesFromSource() && machine instanceof IOsHost builder && console != null
                && !(machine instanceof MainframeBlockEntity && spec.kind().runsInBackground())
                && InstallGates.fits(builder, spec, true)) {
            return ICliPackages.Installing.running(new TtyScriptProcess(SourceBuild.of(spec, builder, ask,
                    () -> builtHere(machine, console, spec))));
        }
        return ICliPackages.Installing.said(this.installAtOnce(spec));
    }

    /**
     * The program {@code name} is, when the Mirror serves it, this machine may take it now and it goes in through an
     * installer of its own, the studio's with its workloads; null for any other, which goes in at once.
     */
    @Nullable
    public ProgramSpec withItsOwnInstaller(final String name) {
        final String wanted = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        final ComputerConsoleState console = this.terminal.console();
        if (console == null || console.setup() != null || this.beforeTheMirror(wanted) != null) {
            return null;
        }
        final ProgramSpec spec = this.offeredAs(wanted);
        return spec != null && ProgramParts.VIRTUAL_STUDIO.equals(spec.id().toString())
                && !console.isInstalled(spec.id().toString()) && this.whyNotHere(spec) == null ? spec : null;
    }

    /**
     * Whether {@link #install} would find a package of that name: one the Mirror offers this machine, one a player
     * published there, or a file one was built into.
     */
    public boolean serves(final String name) {
        final String wanted = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        return wanted.endsWith(Packed.EXTENSION) || this.offeredAs(wanted) != null
                || this.mirror.playerPackage(wanted) != null;
    }

    /** Installs the package a player built into the file at {@code path}, which asks no Mirror for anything. */
    public ICliPackages.Installing installFile(final String path) {
        return ICliPackages.Installing.said(this.manager() == PackageManagerKind.NONE
                ? ICliComputer.OpResult.fail(NO_MANAGER) : this.community.installFile(path));
    }

    /** The build every package the Mirror serves is currently at: the mod's own version. */
    public static String modVersion() {
        return ModList.get()
                .getModContainerById(JsComputers.MODID)
                .map(container -> container.getModInfo().getVersion().toString())
                .orElse("0");
    }

    /** Brings every installed package up to the version the Mirror serves, saying what it set up. */
    public ICliComputer.OpResult update() {
        final PackageManagerKind manager = this.manager();
        if (manager == PackageManagerKind.NONE) {
            return ICliComputer.OpResult.fail(NO_MANAGER);
        }
        if (this.terminal.console() == null) {
            return ICliComputer.OpResult.fail(NO_STORE);
        }
        if (!this.mirror.reachable()) {
            return ICliComputer.OpResult.fail(MirrorService.NO_MIRROR_SERVICE);
        }
        final List<ICliPackages.PackageUpdate> waiting = this.updates();
        if (waiting.isEmpty()) {
            return ICliComputer.OpResult.ok(UP_TO_DATE);
        }
        final List<Text> lines = new ArrayList<>(waiting.size() + 1);
        int updated = 0;
        for (final ICliPackages.PackageUpdate update : waiting) {
            final Text refused = this.bringUp(update);
            if (refused == null) {
                lines.add(SETTING_UP_VERSION.with(update.name(), update.available()));
                updated++;
            } else {
                lines.add(refused);
            }
        }
        lines.add((updated == 1 ? UPDATED_ONE : UPDATED_MANY).with(updated));
        return ICliComputer.OpResult.ok(ICliPackages.lines(lines));
    }

    /**
     * What the Mirror holds at another version than the one installed here, each against the version installed: the
     * programs it serves, then the packages players published. Nothing without a Mirror to read. A machine with no
     * package manager has its updates too, which its Settings shows.
     */
    public List<ICliPackages.PackageUpdate> updates() {
        final ComputerConsoleState console = this.terminal.console();
        if (console == null || !this.mirror.reachable()) {
            return List.of();
        }
        final List<ICliPackages.PackageUpdate> out = new ArrayList<>();
        for (final String id : console.outdatedPackages()) {
            final String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
            out.add(new ICliPackages.PackageUpdate(id, path, console.installedVersion(id), ProgramVersions.of(id)));
        }
        out.addAll(this.community.updates());
        return out;
    }

    /**
     * Installs the updates asked for, the Mirror's version of each over the one installed, as every package manager's
     * upgrade does; one the machine could not install is passed over.
     *
     * @param wanted which updates, by their ids
     * @return the updates installed
     */
    public List<ICliPackages.PackageUpdate> upgrade(final Predicate<String> wanted) {
        final List<ICliPackages.PackageUpdate> done = new ArrayList<>();
        for (final ICliPackages.PackageUpdate update : this.updates()) {
            if (wanted.test(update.id()) && this.bringUp(update) == null) {
                done.add(update);
            }
        }
        return done;
    }

    /** Takes a package off this machine, whether it is a player's or one the Mirror serves. */
    public ICliComputer.OpResult remove(final String name) {
        final String wanted = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        final ICliComputer.OpResult theirs = this.community.remove(wanted);
        if (theirs != null) {
            return theirs;
        }
        final ProgramSpec spec = Programs.named(wanted, OsRegistry.programs().stream()
                .filter(ProgramSpec::installable).toList());
        if (spec == null) {
            final String left = this.leftBehind(wanted);
            return left == null ? ICliComputer.OpResult.fail(ICliPackages.UNABLE_TO_LOCATE.with(wanted))
                    : ICliComputer.OpResult.ok(REMOVED_LEFT_BEHIND.with(left));
        }
        /*
         * Removing is the same job as installing, run backwards and quicker; a Mainframe service also
         * turns its agent off when the job ends, so nothing is left running headless.
         */
        final BlockEntity machine = (BlockEntity) this.terminal;
        if (!(machine instanceof IOsHost host)) {
            return ICliComputer.OpResult.fail(NO_STORE);
        }
        final PackageManagerKind manager = this.manager();
        final Text locked = lockHeld(this.terminal.console(), manager);
        if (locked != null) {
            return ICliComputer.OpResult.fail(locked);
        }
        final Optional<Text> refusal = SetupRunner.begin(host, this.level, host.hostAddress(), spec, null,
                true, manager);
        return refusal.map(ICliComputer.OpResult::fail).orElseGet(() -> ICliComputer.OpResult.ok(
                PackageManagerVoices.remove(manager, spec.commandName(), ProgramVersions.of(spec.id()),
                        spec.minDiskMb())));
    }

    /**
     * What a program built on this machine from source means to it once the build ends: installed, at the version
     * it was built at like every other way of installing it (without that it was listed as outdated the moment it
     * finished building), and recorded as built here, which is what lets it ask a little less of the machine.
     */
    static void builtHere(final BlockEntity machine, final ComputerConsoleState console, final ProgramSpec spec) {
        final String id = spec.id().toString();
        console.installNew(id);
        // Installing it again puts back the executable a player deleted.
        if (machine instanceof IOsHost host) {
            ProgramFilesProjection.restoreProgram(host, spec);
        }
        console.setInstalledVersion(id, ProgramVersions.of(id));
        console.markBuiltFromSource(id);
        machine.setChanged();
        reportInstalled(machine, spec);
    }

    /*
     * Installs one update, or says why it could not, in the words of whatever refused it. A program the Mirror serves
     * always runs the code this build ships, so its update moves the record on rather than files; a player's package
     * is unpacked again from the Mirror's copy, over the one installed.
     */
    @Nullable
    private Text bringUp(final ICliPackages.PackageUpdate update) {
        final ComputerConsoleState console = this.terminal.console();
        if (console != null && console.isInstalled(update.id())) {
            console.setInstalledVersion(update.id(), update.available());
            ((BlockEntity) this.terminal).setChanged();
            return null;
        }
        final ICliComputer.OpResult theirs = this.community.install(update.id());
        if (theirs == null) {
            return NOT_SET_UP.with(update.name());
        }
        return theirs.ok() ? null : theirs.message();
    }

    /** What is answered before the Mirror is looked at: a system with no manager, and a player's own package. */
    @Nullable
    private ICliComputer.OpResult beforeTheMirror(final String wanted) {
        if (this.manager() == PackageManagerKind.NONE) {
            return ICliComputer.OpResult.fail(NO_MANAGER);
        }
        final ICliComputer.OpResult theirs = this.community.install(wanted);
        if (theirs != null) {
            return theirs;
        }
        if (!this.mirror.reachable()) {
            return ICliComputer.OpResult.fail(MirrorService.NO_MIRROR_SERVICE);
        }
        return null;
    }

    /**
     * The program the Mirror offers this machine under that name, or null when it offers none.
     *
     * <p>A system with a package tree also knows its programs by their place in it, so a desktop can be asked
     * for there the way it really is, by its category and its name.
     */
    @Nullable
    private ProgramSpec offeredAs(final String wanted) {
        return named(wanted, this.offered(), this.manager().compilesFromSource());
    }

    /** The one of {@code among} that was typed: by its package's name, its id, or its place in a package tree. */
    @Nullable
    private static ProgramSpec named(final String typed, final List<ProgramSpec> among, final boolean hasATree) {
        final ProgramSpec meant = Programs.named(typed, among);
        if (meant != null || !hasATree) {
            return meant;
        }
        return among.stream().filter(spec -> SourceChains.names(typed, spec)).findFirst().orElse(null);
    }

    /*
     * Takes off a program left installed by a mod that is no longer here, by its whole id or the path of it, and
     * answers its id: nothing is known of it any more, so there is no setup to run backwards. Null when none is.
     */
    @Nullable
    private String leftBehind(final String wanted) {
        final ComputerConsoleState console = this.terminal.console();
        if (console == null) {
            return null;
        }
        for (final String id : List.copyOf(console.installed())) {
            final ResourceLocation whole = ResourceLocation.tryParse(id);
            if (whole != null && OsRegistry.getProgram(whole) == null
                    && (id.equalsIgnoreCase(wanted) || whole.getPath().equalsIgnoreCase(wanted))) {
                console.uninstall(id);
                ((BlockEntity) this.terminal).setChanged();
                return id;
            }
        }
        return null;
    }

    /** Every package there is for a Linux system, for one that is still being put together. */
    public static List<ProgramSpec> linuxPrograms() {
        return offeredFor(Platform.LINUX);
    }

    /** Why a machine with no system yet cannot have that program, for its age or its kind; null when it can. */
    @Nullable
    public Text refusesWhileInstalling(final ProgramSpec spec) {
        final ICliComputer.OpResult tooOld = this.gates.era(spec);
        final ICliComputer.OpResult refused = tooOld != null ? tooOld : this.gates.machine(spec);
        return refused == null ? null : refused.message();
    }

    /**
     * Why that program cannot be on this machine, its age, its kind or its hardware, or null when it can: what a whole
     * configuration is held against before any of it is made.
     */
    @Nullable
    public Text refuses(final ProgramSpec spec) {
        final Text refused = this.refusesWhileInstalling(spec);
        if (refused != null) {
            return refused;
        }
        if (!((BlockEntity) this.terminal instanceof IOsHost host) || InstallGates.fits(host, spec, false)) {
            return null;
        }
        final Text missing = InstallGates.missing(host, spec);
        return missing == null ? UNMET.text() : missing;
    }

    /** Why that program is not installed on this machine, or null when nothing stands in its way. */
    @Nullable
    private ICliComputer.OpResult whyNotHere(final ProgramSpec spec) {
        final ICliComputer.OpResult tooOld = this.gates.era(spec);
        if (tooOld != null) {
            return tooOld;
        }
        final ICliComputer.OpResult elsewhere = this.gates.machine(spec);
        if (elsewhere != null) {
            return elsewhere;
        }
        if (this.has(spec)) {
            // Said the way the manager asked says it: pkg checks and finds nothing to do, the others report a version.
            return ICliComputer.OpResult.ok(this.manager() == PackageManagerKind.PKG
                    ? ICliPackages.lines(List.of(INTEGRITY_CHECKED.text(), NEWEST_INSTALLED.text()))
                    : ALREADY_NEWEST.with(spec.commandName()));
        }
        return null;
    }

    /** Whether the Σ# runtime is on this machine, which is what a player's package needs to run. */
    private boolean hasRuntime() {
        final ProgramSpec runtime = OsRegistry.getProgram(ResourceLocation.tryParse(SigmaCommands.RUNTIME));
        return runtime != null && this.has(runtime);
    }

    /* A package the Mirror handed over, installed without the timed setup that reports its own. */
    private static void reportInstalled(final BlockEntity machine, final ProgramSpec spec) {
        JscEvents.awardOperator(machine, JscEvents.PROGRAM_INSTALLED, spec.id().getPath());
        JscEvents.awardOperator(machine, JscEvents.MIRROR_INSTALL, spec.id().getPath());
    }

    /** Installs a program the way a manager that ships built packages does, answering at once. */
    private ICliComputer.OpResult installAtOnce(final ProgramSpec spec) {
        final PackageManagerKind manager = this.manager();
        final BlockEntity machine = (BlockEntity) this.terminal;
        final ComputerConsoleState console = this.terminal.console();
        // A Mainframe service switches its flag on directly (a prebuilt daemon, so no source build either).
        if (machine instanceof MainframeBlockEntity mf && spec.kind().runsInBackground()) {
            final IMainframeService service = mf.service(spec.id());
            final boolean switchedOn = service != null && service.install();
            /*
             * And listed in the console as well as switched on, which is what the disc's setup does. Only
             * the flag was set here, so a service installed from a package manager was serving while the
             * machine still reported nothing installed, and the memory it held was never counted.
             */
            final String id = spec.id().toString();
            final boolean listed = console != null && console.installNew(id);
            if (listed) {
                console.setInstalledVersion(id, ProgramVersions.of(id));
            }
            final boolean done = switchedOn || listed;
            machine.setChanged();
            if (done) {
                reportInstalled(machine, spec);
            }
            // Said in full, as the manager says a package that takes its time: what it fetches, then that it is set up.
            return done ? ICliComputer.OpResult.ok(ICliPackages.lines(List.of(PackageManagerVoices.fetch(manager,
                            spec.commandName(), ProgramVersions.of(spec.id()), spec.minDiskMb(),
                            this.mirror.hostname(), false), SET_UP.with(spec.commandName()))))
                    : ICliComputer.OpResult.fail(NOT_SET_UP.with(spec.commandName()));
        }
        if (machine instanceof IOsHost oc && !InstallGates.fits(oc, spec, false)) {
            final Text missing = InstallGates.missing(oc, spec);
            return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(spec.commandName(),
                    missing == null ? UNMET.text() : missing));
        }
        if (console == null) {
            return ICliComputer.OpResult.fail(NO_STORE);
        }
        /*
         * A package from the Mirror is fetched over the network and set up over time, the way the same
         * program from a disc is; the manager's own gates above have already said it may.
         */
        if (!(machine instanceof IOsHost host)) {
            return ICliComputer.OpResult.fail(NO_STORE);
        }
        final Text locked = lockHeld(console, manager);
        if (locked != null) {
            return ICliComputer.OpResult.fail(locked);
        }
        final Optional<Text> refusal = SetupRunner.begin(host, this.level, host.hostAddress(), spec, null,
                false, manager);
        return refusal.map(ICliComputer.OpResult::fail).orElseGet(() -> ICliComputer.OpResult.ok(
                PackageManagerVoices.fetch(manager, spec.commandName(), ProgramVersions.of(spec.id()),
                        spec.minDiskMb(), this.mirror.hostname(), spec.kind() == ProgramKind.DESKTOP_ENVIRONMENT)));
    }

    /*
     * What a package manager says when another is at work on the machine, as one asked from a second session finds:
     * the real ones keep a lock and name it. Null when nothing is being set up, and for a manager with no such lock,
     * which is told by the setup itself what it is waiting for.
     */
    @Nullable
    private static Text lockHeld(@Nullable final ComputerConsoleState console, final PackageManagerKind manager) {
        if (console == null || console.setup() == null) {
            return null;
        }
        return switch (manager) {
            case APT -> APT_LOCKED.text();
            case PACMAN -> PACMAN_LOCKED.text();
            default -> null;
        };
    }
}
