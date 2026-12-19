/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.mirror.MirrorChange;
import dev.jstech.computers.mirror.MirrorDisk;
import dev.jstech.computers.mirror.MirrorIndex;
import dev.jstech.computers.mirror.MirrorReach;
import dev.jstech.computers.mirror.MirrorRepository;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliPackages;
import dev.jstech.computers.sigma.pack.Manifest;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The network's Mirror, as a machine on that network reaches it.
 *
 * <p>The Mirror is the network's, not the machine's: it is installed on the Mainframe, and every computer of the
 * network installs from that one. Besides what it serves, it keeps a shelf of the packages players have published
 * for anyone on the network to install.
 */
@TextHolder
public final class MirrorService {

    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    /** The machine's drives, for the package file a player publishes. */
    private final FileService files;
    /** The network's own language, for the row its engine fills in the list of services. */
    private final IqlService iql;
    @Nullable
    private MirrorReach.Reach reach;
    private long reachAt;

    /** What every way of installing from the Mirror says when there is none in reach, and what to do about it. */
    static final TextKey NO_MIRROR_SERVICE = TextKey.of("jsc.service.mirror.no_mirror_service",
            "could not resolve mirror:// - connect this computer to a network whose Mainframe runs the Mirror service");

    private static final TextKey NO_MAINFRAME =
            TextKey.of("jsc.service.mirror.no_mainframe", "the network has no running Mainframe to host the Mirror");
    private static final TextKey INSTALLED =
            TextKey.of("jsc.service.mirror.installed", "Mirror installed on the Mainframe and serving packages");
    private static final TextKey ALREADY = TextKey.of("jsc.service.mirror.already", "the Mirror is already installed");
    private static final TextKey STATUS = TextKey.of("jsc.service.mirror.status", "Mirror: %s");
    private static final TextKey NOT_INSTALLED = TextKey.of("jsc.service.mirror.not_installed", "not installed");
    private static final TextKey SERVING = TextKey.of("jsc.service.mirror.serving", "serving");
    private static final TextKey OFF = TextKey.of("jsc.service.mirror.off", "installed (Mainframe off)");
    private static final TextKey NOT_A_PACKAGE =
            TextKey.of("jsc.service.mirror.not_a_package", "this is not a package (build one with '%s')");
    private static final TextKey FULL = TextKey.of("jsc.service.mirror.full", "the Mirror is full (%s packages)");
    private static final TextKey PUBLISHED = TextKey.of("jsc.service.mirror.published", "published %s on the Mirror");
    private static final TextKey REPLACED = TextKey.of("jsc.service.mirror.replaced", "replaced %s on the Mirror");
    private static final TextKey NOT_SERVING =
            TextKey.of("jsc.service.mirror.not_serving", "the Mirror is not serving %s");
    private static final TextKey TOOK = TextKey.of("jsc.service.mirror.took", "took %s off the Mirror");
    private static final TextKey PUBLISHED_IN = TextKey.of("jsc.service.mirror.published_in", "published %s in %s");
    private static final TextKey REPLACED_IN = TextKey.of("jsc.service.mirror.replaced_in", "replaced %s in %s");
    private static final TextKey NO_REPOSITORY = TextKey.of("jsc.service.mirror.no_repository",
            "no Mirror Server of this network keeps a player's repository %s may publish to (New repository)");
    private static final String SIGMA_SECTION = "sigma";
    private static final int MB_SHIFT = 20;
    private static final long DAY_TICKS = 24_000;

    public MirrorService(final IComputerTerminalHost terminal, final ServerLevel level, final FileService files,
                         final IqlService iql) {
        this.terminal = terminal;
        this.level = level;
        this.files = files;
        this.iql = iql;
    }

    /** Installs the Mirror on the network's Mainframe, or says how it stands. */
    public ICliComputer.OpResult control(final String action) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        return switch (action == null ? "" : action.toLowerCase(Locale.ROOT)) {
            case "install" -> mainframe.installMirror()
                    ? ICliComputer.OpResult.ok(INSTALLED)
                    : ICliComputer.OpResult.fail(ALREADY);
            case "status", "" -> ICliComputer.OpResult.ok(STATUS.with(this.state()));
            default -> ICliComputer.OpResult.fail(CliTexts.USAGE.with(Text.literal("mirror"),
                    Text.literal("install|status")));
        };
    }

    /** How the Mirror stands on the network's Mainframe, in the words every view shows. */
    public Text state() {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null || !mainframe.isMirrorInstalled()) {
            return NOT_INSTALLED.text();
        }
        return mainframe.isMirrorActive() ? SERVING.text() : OFF.text();
    }

    /**
     * Whether a Mirror is serving this machine right now: a Mirror Server its sources list reaches
     * (computers/docs/design/internet.md), or the Mainframe's complete Mirror of older networks.
     */
    public boolean reachable() {
        return this.serving() != null || this.reach().answers();
    }

    /**
     * What this machine's package manager reaches through its sources list, read once a tick at most: a manager asks
     * over and over in one command, and the mirrors cannot change in between.
     */
    public MirrorReach.Reach reach() {
        final long now = this.level.getGameTime();
        if (this.reach == null || this.reachAt != now) {
            this.reach = MirrorReach.of(this.level, this.terminal.networkUuid(),
                    new ServerCliComputer(this.terminal, this.level), this.terminal instanceof IOsHost host
                            ? host.installedOs() : null);
            this.reachAt = now;
        }
        return this.reach;
    }

    /** The network's Mainframe while its Mirror is serving, else null. */
    @Nullable
    public MainframeBlockEntity serving() {
        final MainframeBlockEntity mainframe = this.mainframe();
        return mainframe != null && mainframe.isMirrorActive() ? mainframe : null;
    }

    /** The name the Mirror's Mainframe goes by in a package line, or the plain word when it has none. */
    public String hostname() {
        final MainframeBlockEntity mirror = this.serving();
        final String name = mirror == null ? "" : mirror.console() == null ? "" : mirror.console().computerName();
        return name == null || name.isBlank() ? "mainframe" : name;
    }

    /**
     * Puts a built package on the network's Mirror, for anyone on the network to install: the Mainframe's shelf of
     * older networks, else a player's repository on a Mirror Server that admits its author
     * (computers/docs/design/internet.md).
     */
    public ICliComputer.OpResult publish(final String path) {
        final MainframeBlockEntity mirror = this.serving();
        if (mirror == null) {
            return this.publishToRepository(path);
        }
        final ICliComputer.FsResult read = this.files.readFile(path);
        if (!read.ok()) {
            return ICliComputer.OpResult.fail(read.message());
        }
        final Packed packed = Packed.read(read.message().english());
        if (packed == null) {
            return ICliComputer.OpResult.fail(
                    CliTexts.SAID_BY.with(path, NOT_A_PACKAGE.with(Text.literal("sgpack build"))));
        }
        final List<Text> wrong = packed.problemTexts();
        if (!wrong.isEmpty()) {
            return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(path, wrong.getFirst()));
        }
        final String name = packed.manifest().name();
        final boolean replacing = mirror.shelvedPackage(name) != null;
        if (!mirror.shelve(name, read.message().english())) {
            return ICliComputer.OpResult.fail(FULL.with(MainframeBlockEntity.SHELF_MAX));
        }
        return ICliComputer.OpResult.ok((replacing ? REPLACED : PUBLISHED).with(packed.manifest().label()));
    }

    /** Takes one back off the Mirror. */
    public ICliComputer.OpResult unpublish(final String name) {
        final MainframeBlockEntity mirror = this.serving();
        if (mirror == null) {
            return ICliComputer.OpResult.fail(ICliPackages.NO_MIRROR);
        }
        if (!mirror.unshelve(name == null ? "" : name.trim())) {
            return ICliComputer.OpResult.fail(NOT_SERVING.with(String.valueOf(name)));
        }
        return ICliComputer.OpResult.ok(TOOK.with(name));
    }

    /**
     * What players on this network have published, each marked as theirs. A published package the machine cannot
     * read is left out rather than shown broken.
     */
    public List<ICliComputer.PackageInfo> shelved() {
        final List<ICliComputer.PackageInfo> out = new ArrayList<>();
        for (final Map.Entry<String, String> shelved : this.playerPackages().entrySet()) {
            final Packed packed = Packed.read(shelved.getValue());
            // A system is not a program: the firmware boots its installer from the Mirror, not a package manager.
            if (packed == null || Manifest.SYSTEM.equals(packed.manifest().kind())) {
                continue;
            }
            final String about = packed.manifest().about();
            out.add(new ICliComputer.PackageInfo(shelved.getKey(),
                    (about.isBlank() ? packed.manifest().label() : about) + " - " + packed.manifest().house(),
                    false, true));
        }
        return out;
    }

    /**
     * Every player's package this machine reaches, by name, as its package file: the Mainframe's shelf of older
     * networks, then the players' repositories its sources list reaches, the first that holds a name winning.
     */
    public Map<String, String> playerPackages() {
        final Map<String, String> out = new LinkedHashMap<>();
        final MainframeBlockEntity mirror = this.serving();
        if (mirror != null) {
            out.putAll(mirror.shelvedPackages());
        }
        for (final MirrorReach.Answered source : this.reach().sources()) {
            if (source.repository().kind() != MirrorRepository.Kind.PLAYER || source.served() == null) {
                continue;
            }
            source.served().onIt(this.level, shell -> {
                for (final String name : source.held().keySet()) {
                    if (!out.containsKey(name)) {
                        final String packed = MirrorDisk.readPackage(shell, source.repository(), name);
                        if (packed != null) {
                            out.put(name, packed);
                        }
                    }
                }
                return out;
            });
        }
        return out;
    }

    /** The package file of the player's package {@code name} this machine reaches, or null. */
    @Nullable
    public String playerPackage(final String name) {
        return this.playerPackages().get(name);
    }

    /**
     * The services the network offers and how each stands, each row answered by whoever keeps that service: the
     * engine's by the language, the Mirror's here. A machine on no network with a Mainframe has none to list.
     */
    public List<ICliComputer.ServiceStatus> services() {
        if (this.mainframe() == null) {
            return List.of();
        }
        // A service's state travels as the English the machine keeps until the listing carries words to translate.
        return List.of(new ICliComputer.ServiceStatus(Text.literal("Midsoft IQL Server").english(), this.iql.state()),
                new ICliComputer.ServiceStatus("Mirror", this.state().english()));
    }

    /**
     * Whether the Mirror of {@code network} is serving: what a portable's store asks before it lists anything to
     * install, as a computer's ways of installing ask {@link #reachable}.
     */
    public static boolean servingOn(final ServerLevel level, @Nullable final NetworkUuid network) {
        final MainframeBlockEntity mainframe = mainframeOf(level, network);
        return mainframe != null && mainframe.isMirrorActive();
    }

    /* Publishes the package at {@code path} into the network's first player's repository that admits its author. */
    private ICliComputer.OpResult publishToRepository(final String path) {
        final ICliComputer.FsResult read = this.files.readFile(path);
        if (!read.ok()) {
            return ICliComputer.OpResult.fail(read.message());
        }
        final String text = read.message().english();
        final Packed packed = Packed.read(text);
        if (packed == null) {
            return ICliComputer.OpResult.fail(
                    CliTexts.SAID_BY.with(path, NOT_A_PACKAGE.with(Text.literal("sgpack build"))));
        }
        final List<Text> wrong = packed.problemTexts();
        if (!wrong.isEmpty()) {
            return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(path, wrong.getFirst()));
        }
        final Manifest manifest = packed.manifest();
        for (final MirrorServers.Served served : MirrorServers.on(this.level, this.terminal.networkUuid())) {
            final Optional<ICliComputer.OpResult> done = served.onIt(this.level,
                    shell -> publishOn(shell, served, manifest, text));
            if (done.isPresent()) {
                this.reach = null;
                return done.get();
            }
        }
        return ICliComputer.OpResult.fail(NO_REPOSITORY.with(manifest.house()));
    }

    /* Publishes the package into the first player's repository of {@code served}'s mirror admitting its author. */
    private Optional<ICliComputer.OpResult> publishOn(final ServerCliComputer shell, final MirrorServers.Served served,
                                                      final Manifest manifest, final String text) {
        for (final MirrorRepository player : MirrorDisk.players(shell)) {
            if (!MirrorDisk.release(shell, player).admits(manifest.house())) {
                continue;
            }
            final boolean replacing = MirrorDisk.held(shell, player).containsKey(manifest.name());
            final MirrorIndex.Entry entry = new MirrorIndex.Entry(manifest.name(), manifest.version(),
                    Math.max(1, text.length() >> MB_SHIFT), SIGMA_SECTION);
            if (MirrorDisk.publish(shell, player, entry, text, new MirrorChange(this.level.getDayTime()
                    / DAY_TICKS + 1, 0, 1, MirrorChange.How.PUBLISHED, manifest.house()))) {
                return Optional.of(ICliComputer.OpResult.ok((replacing ? REPLACED_IN : PUBLISHED_IN).with(
                        manifest.label(), served.hostname() + player.path())));
            }
        }
        return Optional.empty();
    }

    /** The Mainframe of the machine's network, or null when it is on none, or none is running. */
    @Nullable
    private MainframeBlockEntity mainframe() {
        return mainframeOf(this.level, this.terminal.networkUuid());
    }

    /* The Mainframe of {@code network} while it is loaded, or null when the network is none or has none. */
    @Nullable
    private static MainframeBlockEntity mainframeOf(final ServerLevel level, @Nullable final NetworkUuid network) {
        if (network == null) {
            return null;
        }
        return NetworkSystem.get(level).mainframePositionOf(network)
                .map(pos -> Loaded.blockEntity(level, BlockPos.of(pos)) instanceof MainframeBlockEntity mf ? mf : null)
                .orElse(null);
    }
}
