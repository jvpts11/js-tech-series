/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.mirror.MirrorChange;
import dev.jstech.computers.mirror.MirrorDisk;
import dev.jstech.computers.mirror.MirrorIndex;
import dev.jstech.computers.mirror.MirrorReach;
import dev.jstech.computers.mirror.MirrorRepository;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliPackages;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.program.install.voice.FetchVoice;
import dev.jstech.computers.sigma.pack.Manifest;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The network's Mirror, as a machine on that network reaches it.
 *
 * <p>The Mirror is the network's, not the machine's: its Mirror Servers serve every computer of the network what was
 * brought to each (computers/docs/design/internet.md). Besides that, they keep the packages players have published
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
    /* The system it was read for while one was being installed by hand, null for the one that is installed. */
    @Nullable
    private OsDef reachedFor;

    /** What every way of installing from the Mirror says when there is none in reach, and what to do about it. */
    public static final TextKey NO_MIRROR_SERVICE = TextKey.of("jsc.service.mirror.no_mirror_service",
            "could not resolve mirror:// - connect this computer to a network with a Mirror");

    private static final TextKey NOT_INSTALLED = TextKey.of("jsc.service.mirror.not_installed", "not installed");
    private static final TextKey SERVING = TextKey.of("jsc.service.mirror.serving", "serving");
    private static final TextKey NOT_A_PACKAGE =
            TextKey.of("jsc.service.mirror.not_a_package", "this is not a package (build one with '%s')");
    private static final TextKey NOT_SERVING =
            TextKey.of("jsc.service.mirror.not_serving", "the Mirror is not serving %s");
    private static final TextKey TOOK = TextKey.of("jsc.service.mirror.took", "took %s off the Mirror");
    private static final TextKey PUBLISHED_IN = TextKey.of("jsc.service.mirror.published_in", "published %s in %s");
    private static final TextKey REPLACED_IN = TextKey.of("jsc.service.mirror.replaced_in", "replaced %s in %s");
    static final TextKey NO_REPOSITORY = TextKey.of("jsc.service.mirror.no_repository",
            "no Mirror Server of this network keeps a player's repository %s may publish to: make one there with New"
                    + " repository, or mirror new at its prompt");
    private static final String SIGMA_SECTION = "sigma";
    private static final int MB_SHIFT = 20;

    public MirrorService(final IComputerTerminalHost terminal, final ServerLevel level, final FileService files,
                         final IqlService iql) {
        this.terminal = terminal;
        this.level = level;
        this.files = files;
        this.iql = iql;
    }

    /**
     * Whether a Mirror is serving this machine right now: a Mirror Server its sources list reaches
     * (computers/docs/design/internet.md). Every way of installing asks this first, so it looks afresh, and what the
     * rest of the command asks is read from what it found.
     */
    public boolean reachable() {
        this.reach = null;
        return this.reach().answers();
    }

    /**
     * What this machine's package manager reaches through its sources list, read once a tick at most: a manager asks
     * over and over in one command, and the mirrors cannot change in between. A machine whose system is still being
     * installed by hand has no list yet, and reaches what its network has for the system it is to be.
     */
    public MirrorReach.Reach reach() {
        final long now = this.level.getGameTime();
        final OsDef coming = this.beingInstalled();
        if (this.reach == null || this.reachAt != now || this.reachedFor != coming) {
            this.reach = coming != null ? MirrorReach.ofNetwork(this.level, this.terminal.networkUuid(), coming)
                    : MirrorReach.of(this.level, this.terminal.networkUuid(),
                            new ServerCliComputer(this.terminal, this.level),
                            this.terminal instanceof IOsHost host ? host.installedOs() : null);
            this.reachAt = now;
            this.reachedFor = coming;
        }
        return this.reach;
    }

    /**
     * The name the Mirror goes by in a package line: that of the first Mirror Server that answers, or the plain word
     * when none does.
     */
    public String hostname() {
        for (final MirrorReach.Answered source : this.reach().sources()) {
            if (source.up()) {
                return source.host();
            }
        }
        return FetchVoice.ANY_MIRROR;
    }

    /** The address a package manager reads its lists from, the way it writes one. */
    public String address() {
        return FetchVoice.mirrorAddress(this.hostname());
    }

    /**
     * Puts the built package at {@code path} in the first player's repository of the network's Mirror Servers that
     * admits its author, for anyone on the network to install (computers/docs/design/internet.md).
     */
    public ICliComputer.OpResult publish(final String path) {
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
        if (!servingOn(this.level, this.terminal.networkUuid())) {
            return ICliComputer.OpResult.fail(NO_MIRROR_SERVICE);
        }
        final Manifest manifest = packed.manifest();
        final Optional<Kept> kept = keepInRepository(this.level, this.terminal.networkUuid(), manifest, text);
        this.reach = null;
        return kept.map(one -> ICliComputer.OpResult.ok((one.replaced() ? REPLACED_IN : PUBLISHED_IN).with(
                        manifest.label(), one.where())))
                .orElseGet(() -> ICliComputer.OpResult.fail(NO_REPOSITORY.with(manifest.house())));
    }

    /** Takes one back off the Mirror, out of the repository that keeps it. */
    public ICliComputer.OpResult unpublish(final String name) {
        final String wanted = name == null ? "" : name.trim();
        final List<MirrorServers.Served> servers = MirrorServers.on(this.level, this.terminal.networkUuid());
        if (servers.isEmpty()) {
            return ICliComputer.OpResult.fail(ICliPackages.NO_MIRROR);
        }
        boolean taken = false;
        for (int i = 0; i < servers.size() && !taken; i++) {
            taken = servers.get(i).onIt(this.level, shell -> takenOff(shell, wanted));
        }
        this.reach = null;
        return taken ? ICliComputer.OpResult.ok(TOOK.with(wanted))
                : ICliComputer.OpResult.fail(NOT_SERVING.with(wanted));
    }

    /**
     * What players on this network have published, each marked as theirs. A published package the machine cannot
     * read is left out rather than shown broken.
     */
    public List<ICliComputer.PackageInfo> shelved() {
        final List<ICliComputer.PackageInfo> out = new ArrayList<>();
        for (final Map.Entry<String, String> shelved : this.playerPackages().entrySet()) {
            final Packed packed = Packed.read(shelved.getValue());
            // A system is the firmware's to install from the Mirror and an app a telephone's, not a package manager's.
            if (packed == null || !packed.manifest().forComputers()) {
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
     * Every player's package this machine reaches, by name, as its package file: those of the players' repositories
     * its sources list reaches, the first that holds a name winning.
     */
    public Map<String, String> playerPackages() {
        final Map<String, String> out = new LinkedHashMap<>();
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
                new ICliComputer.ServiceStatus(Text.literal("Mirror Server").english(),
                        (servingOn(this.level, this.terminal.networkUuid()) ? SERVING : NOT_INSTALLED).text()
                                .english()));
    }

    /**
     * Whether {@code network} has a Mirror: what a portable's store asks before it lists anything to install, as a
     * computer's ways of installing ask {@link #reachable}.
     */
    public static boolean servingOn(final ServerLevel level, @Nullable final NetworkUuid network) {
        return !MirrorServers.on(level, network).isEmpty();
    }

    /** Puts {@code packed} on {@code network}'s Mirror, as {@code sgpack publish} does; whether one took it. */
    public static boolean keeps(final ServerLevel level, final NetworkUuid network, final Packed packed) {
        return keepInRepository(level, network, packed.manifest(), packed.write()).isPresent();
    }

    /**
     * Keeps the package {@code text}, whose manifest is {@code manifest}, in the first player's repository of
     * {@code network}'s Mirror Servers that admits its author.
     */
    static Optional<Kept> keepInRepository(final ServerLevel level, @Nullable final NetworkUuid network,
                                           final Manifest manifest, final String text) {
        for (final MirrorServers.Served served : MirrorServers.on(level, network)) {
            final Optional<Kept> kept = served.onIt(level, shell -> keepOn(level, shell, served, manifest, text));
            if (kept.isPresent()) {
                return kept;
            }
        }
        return Optional.empty();
    }

    /* The system a machine in a live session is having installed by hand, or null when it is in none. */
    @Nullable
    private OsDef beingInstalled() {
        final ComputerConsoleState console = this.terminal.console();
        final LiveInstallState live = console == null ? null : console.liveInstall();
        return live == null ? null : OsRegistry.getOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                live.distro().serializedName()));
    }

    /* Keeps the package in the first player's repository of {@code served}'s mirror admitting its author. */
    private static Optional<Kept> keepOn(final ServerLevel level, final ServerCliComputer shell,
                                         final MirrorServers.Served served, final Manifest manifest,
                                         final String text) {
        for (final MirrorRepository player : MirrorDisk.players(shell)) {
            if (!MirrorDisk.release(shell, player).admits(manifest.house())) {
                continue;
            }
            final boolean replacing = MirrorDisk.held(shell, player).containsKey(manifest.name());
            final MirrorIndex.Entry entry = new MirrorIndex.Entry(manifest.name(), manifest.version(),
                    Math.max(1, text.length() >> MB_SHIFT), SIGMA_SECTION);
            if (MirrorDisk.publish(shell, player, entry, text, new MirrorChange(GameCalendar.day(level.getDayTime()),
                    0, 1, MirrorChange.How.PUBLISHED, manifest.house()))) {
                return Optional.of(new Kept(served.hostname() + player.path(), replacing));
            }
        }
        return Optional.empty();
    }

    /* Takes the package out of the first player's repository on {@code shell}'s mirror that has it. */
    private static boolean takenOff(final ServerCliComputer shell, final String name) {
        for (final MirrorRepository player : MirrorDisk.players(shell)) {
            if (MirrorDisk.unpublish(shell, player, name)) {
                return true;
            }
        }
        return false;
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

    /**
     * A package kept in a player's repository.
     *
     * @param where    the mirror and the repository on it
     * @param replaced whether it took the place of one of its name
     */
    record Kept(String where, boolean replaced) {
    }
}
