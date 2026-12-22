/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.boot.BootController;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Connecting to another computer's screen (computers/docs/design/programs.md): the far computer is found as any
 * address is, by name, DNS or address, over its protocol's port, so firewalls and port forwarding decide whether it
 * answers; it has to be up with a desktop, and let the player in by its Remote settings. Then the player's screen shows
 * the far desktop, under the connection bar, until they disconnect, and an RDP session locks the far monitor.
 */
@TextHolder
public final class RemoteConnect {

    static final TextKey NO_NETWORK = TextKey.of("jsc.remote.no_network",
            "This computer is on no network, so it reaches no other.");
    static final TextKey NO_SCREEN = TextKey.of("jsc.remote.no_screen", "%s has no screen of its own to reach.");
    /* What the far monitor says a session opened by a pair of glasses is from. */
    static final TextKey GLASSES = TextKey.of("jsc.remote.glasses", "AR glasses");
    static final TextKey SELF = TextKey.of("jsc.remote.self", "That is this computer.");
    static final TextKey OFF = TextKey.of("jsc.remote.off", "%s is switched off.");
    static final TextKey NO_DESKTOP = TextKey.of("jsc.remote.no_desktop", "%s shows no desktop to reach.");
    static final TextKey NOT_ALLOWED = TextKey.of("jsc.remote.not_allowed",
            "%s does not let you connect: its owner allows it in System Properties, Remote.");
    static final TextKey IN_USE = TextKey.of("jsc.remote.in_use", "%s is in use remotely by %s.");
    static final TextKey SERVICE_OFF = TextKey.of("jsc.remote.service_off",
            "%s answers nothing on port %s: its remote services are switched off.");
    static final TextKey FORWARD_HINT = TextKey.of("jsc.remote.forward_hint",
            "%s. Its owner can forward the port in the Network Manager, or allow you in its Remote tab once it is"
                    + " forwarded.");
    static final TextKey NOT_WAITING = TextKey.of("jsc.remote.not_waiting",
            "%s is not waiting for calls: PC Elsewhere is not on it.");

    /* The program whose host side waits for PC Elsewhere's calls. */
    private static final String PC_ELSEWHERE = JsComputers.MODID + ":pc_elsewhere";

    private RemoteConnect() {
    }

    /**
     * Connects {@code player}, at the screen {@code screen} of {@code local}, to {@code target} over {@code protocol}:
     * once their screen shows it, the far computer and the session's quality; else why not.
     */
    public static Outcome connect(final ServerLevel level, final ServerPlayer player,
                                  final AbstractComputerBlockEntity local, final IHostAddress screen,
                                  final String target, final RemoteProtocol protocol) {
        return connect(level, player, local, screen, target, protocol, false, false);
    }

    /**
     * The same, the far desktop drawn in a window of the near one when {@code windowed}: the player's screen stays on
     * the near desktop, and the outcome carries what the window needs to draw the far one.
     */
    public static Outcome connect(final ServerLevel level, final ServerPlayer player,
                                  final AbstractComputerBlockEntity local, final IHostAddress screen,
                                  final String target, final RemoteProtocol protocol, final boolean windowed) {
        return connect(level, player, local, screen, target, protocol, windowed, false);
    }

    /**
     * The same, the near computer's disk seen on the far one as a share for as long as the session lasts when
     * {@code drives}, as Remote Desktop Connection's Local Resources offer.
     */
    public static Outcome connect(final ServerLevel level, final ServerPlayer player,
                                  final AbstractComputerBlockEntity local, final IHostAddress screen,
                                  final String target, final RemoteProtocol protocol, final boolean windowed,
                                  final boolean drives) {
        final NetworkUuid network = local.networkUuid();
        final Optional<NetworkHosts.Host> self = network == null ? Optional.empty()
                : HostIndex.nodeOf(level, network, local.nodeUuid());
        if (self.isEmpty()) {
            return Outcome.refused(NO_NETWORK.text());
        }
        final PortRoutes.Found found = PortRoutes.route(level, network, self.get(), false, target.trim(),
                protocol.port(), PortProtocol.TCP);
        if (!found.found()) {
            // A federated computer whose gateway forwards nothing to it: what its owner can do about it.
            return Outcome.refused(found.unforwarded() ? FORWARD_HINT.with(found.refusal()) : found.refusal());
        }
        final NetworkHosts.Host reached = found.route().host();
        final Text refusal = refusal(level, player, reached, local.nodeUuid(), target, protocol);
        if (refusal != null) {
            return Outcome.refused(refusal);
        }
        final IOsHost far = reached.machineHost().orElseThrow();
        final IHostAddress farAddress = Hosts.addressOf(far.block());
        // A rack shows one server at a time, as its KVM does: reaching one of its servers brings that one up.
        if (reached.slot() >= 0 && far.block() instanceof AbstractServerHostBlockEntity cabinet) {
            cabinet.setActiveChannel(reached.slot());
        }
        final NetworkHosts.Host near = self.get();
        RemoteSessions.start(new RemoteSessions.Session(player.getUUID(), player.getGameProfile().getName(),
                farAddress, Hosts.addressOf(local), near.description().isBlank() ? near.hostname() : near.description(),
                fullNameOf(level, near, network), protocol, level.getDayTime(), windowed, drives, false));
        RemoteTargets.remember(level, local, target);
        RemoteLocks.tellWatchers(level, farAddress);
        final String fullName = fullNameOf(level, reached, found.route().network());
        final int quality = qualityOf(found.ticks());
        if (!windowed) {
            MonitorBlock.openBootTarget(player, level, screen, farAddress);
            return new Outcome(null, farAddress, reached.description(), fullName, quality, null);
        }
        final ResourceLocation osId = far.installedOsId();
        final ResourceLocation desktopId = far.bootedDesktopId() != null ? far.bootedDesktopId() : osId;
        return new Outcome(null, farAddress, reached.description(), fullName, quality, new Opening(osId, desktopId,
                far.ramLedger().promisableMb(), far.ramReservedMb(), far.displayEra()));
    }

    /**
     * Peeks with TeamPeeker from {@code local} at the partner called {@code partner}, by the one-time code its
     * TeamPeeker shows (computers/docs/design/programs.md): found on this network or any federated with it, no port
     * forwarded, since TeamPeeker goes round by its own way. A File transfer, when {@code transfer}, sees the partner's
     * disk from here; else the partner's desktop comes in a window. Its quality is that of the networks between.
     */
    public static Outcome peek(final ServerLevel level, final ServerPlayer player,
                               final AbstractComputerBlockEntity local, final String partner, final String code,
                               final boolean transfer) {
        if (!TeamPeeker.installedOn(local)) {
            return Outcome.refused(TeamPeeker.NO_TEAMPEEKER.text());
        }
        final NetworkUuid network = local.networkUuid();
        final Optional<NetworkHosts.Host> self = network == null ? Optional.empty()
                : HostIndex.nodeOf(level, network, local.nodeUuid());
        if (self.isEmpty()) {
            return Outcome.refused(NO_NETWORK.text());
        }
        final Partner found = partnerOf(level, network, partner.trim());
        if (found == null || found.host().machine().isEmpty()) {
            return Outcome.refused(TeamPeeker.NOT_FOUND.with(partner.trim()));
        }
        final AbstractComputerBlockEntity far = found.host().machine().get();
        if (far == local) {
            return Outcome.refused(SELF.text());
        }
        if (!far.isRunning()) {
            return Outcome.refused(OFF.with(partner.trim()));
        }
        final IHostAddress farAddress = Hosts.addressOf(far);
        if (!TeamPeeker.installedOn(far)) {
            return Outcome.refused(TeamPeeker.NOT_RUNNING.with(partner.trim()));
        }
        if (!TeamPeeker.codeMatches(farAddress, code)) {
            return Outcome.refused(TeamPeeker.WRONG_CODE.with(partner.trim()));
        }
        final NetworkHosts.Host near = self.get();
        RemoteSessions.start(new RemoteSessions.Session(player.getUUID(), player.getGameProfile().getName(),
                farAddress, Hosts.addressOf(local), near.description().isBlank() ? near.hostname() : near.description(),
                fullNameOf(level, near, network), RemoteProtocol.TEAMPEEKER, level.getDayTime(), true, false,
                transfer));
        TeamPeekerNags.started(player, level.getGameTime(), TeamPeeker.licenceOf(level, local).isEmpty());
        final String fullName = fullNameOf(level, found.host(), found.network());
        final int quality = found.network().equals(network) ? 1 : 2;
        if (transfer) {
            return new Outcome(null, farAddress, found.host().description(), fullName, quality, null);
        }
        final ResourceLocation osId = far.installedOsId();
        final ResourceLocation desktopId = far.bootedDesktopId() != null ? far.bootedDesktopId() : osId;
        return new Outcome(null, farAddress, found.host().description(), fullName, quality, new Opening(osId,
                desktopId, far.ramLedger().promisableMb(), far.ramReservedMb(), far.displayEra()));
    }

    /**
     * A session to the computer {@code reached}, on the network {@code player}'s augmented reality glasses are on,
     * whose desktop they show in the air (computers/docs/design/peripherals.md): reached as Remote Desktop Connection
     * reaches one, and let in by the same settings. It is a session from nowhere: there is no computer behind it.
     */
    public static Outcome fromGlasses(final ServerLevel level, final ServerPlayer player, final NetworkUuid network,
                                      final NetworkHosts.Host reached) {
        final String target = reached.description().isBlank() ? reached.hostname() : reached.description();
        final Text refusal = refusal(level, player, reached, null, target, RemoteProtocol.RDP);
        if (refusal != null) {
            return Outcome.refused(refusal);
        }
        final IOsHost far = reached.machineHost().orElseThrow();
        final IHostAddress farAddress = Hosts.addressOf(far.block());
        if (reached.slot() >= 0 && far.block() instanceof AbstractServerHostBlockEntity cabinet) {
            cabinet.setActiveChannel(reached.slot());
        }
        final String glasses = GLASSES.text().english();
        RemoteSessions.start(new RemoteSessions.Session(player.getUUID(), player.getGameProfile().getName(),
                farAddress, farAddress, glasses, glasses, RemoteProtocol.RDP, level.getDayTime(), false, false,
                false));
        RemoteLocks.tellWatchers(level, farAddress);
        return new Outcome(null, farAddress, reached.description(), fullNameOf(level, reached, network), 0, null);
    }

    /* Why {@code player} cannot reach the screen of {@code reached} by {@code protocol}, or null when they can. */
    @Nullable
    private static Text refusal(final ServerLevel level, final ServerPlayer player, final NetworkHosts.Host reached,
                                @Nullable final NodeUuid from, final String target, final RemoteProtocol protocol) {
        // A machine or a server in a rack has a screen to reach; a guest shows only its console.
        final Optional<IOsHost> machine = reached.guest() == null ? reached.machineHost() : Optional.empty();
        if (machine.isEmpty() || machine.get().block() == null) {
            return NO_SCREEN.with(target);
        }
        final IOsHost far = machine.get();
        if (reached.node().equals(from)) {
            return SELF.text();
        }
        if (!far.isRunning()) {
            return OFF.with(target);
        }
        if (far.asItself(() -> BootController.targetForComputer(far.block()))
                != BootController.BootTarget.FULL_DESKTOP) {
            return NO_DESKTOP.with(target);
        }
        // The same switch that stops the Frames' TermService and a BSD's sshd: nothing listens for a session.
        if (far.console() != null && !far.console().settings().remoteAllowed()) {
            return SERVICE_OFF.with(target, protocol.port());
        }
        // A PC Elsewhere host is one that waits for calls, which is what having PC Elsewhere on it does.
        if (protocol == RemoteProtocol.PC_ELSEWHERE) {
            if (far.console() == null || !far.console().isInstalled(PC_ELSEWHERE)) {
                return NOT_WAITING.with(target);
            }
        } else if (!accessTo(level, far).admits(player.getGameProfile().getName(), protocol)) {
            return NOT_ALLOWED.with(target);
        }
        final Optional<RemoteSessions.Session> locking = RemoteSessions.locking(Hosts.addressOf(far.block()));
        return protocol.locksTheFarMonitor() && locking.isPresent()
                && !locking.get().player().equals(player.getUUID())
                ? IN_USE.with(target, locking.get().playerName()) : null;
    }

    /**
     * The quality a session keeps over a way of {@code ticks}: the best on its own network, fewer frames across a
     * network or two, fewer colours further, and a grey picture a few times a second at the far end of many.
     */
    public static int qualityOf(final int ticks) {
        if (ticks <= 1) {
            return 0;
        }
        return ticks <= 3 ? 1 : ticks <= 6 ? 2 : 3;
    }

    /**
     * How a connection went: why it did not, or the far computer, its name and the session's quality.
     *
     * @param refusal  why it did not start, null when it did
     * @param far      the computer reached
     * @param given    the name its owner gave it, empty for none
     * @param fullName its full name, its hostname in its network's zone
     * @param quality  0 the best to 3 the worst
     * @param opening  what a window needs to draw it, for a session in one; null over the whole screen
     */
    public record Outcome(@Nullable Text refusal, @Nullable IHostAddress far, String given, String fullName,
                          int quality, @Nullable Opening opening) {

        static Outcome refused(final Text why) {
            return new Outcome(why, null, "", "", 0, null);
        }
    }

    /**
     * What a window needs to draw a far desktop, as the monitor's own opening of it says.
     *
     * @param osId          the far machine's system
     * @param desktopId     the desktop it booted
     * @param ramTotalMb    the memory it may promise
     * @param ramReservedMb what its system and services already hold
     * @param era           its era, which says what each window holds
     */
    public record Opening(ResourceLocation osId, ResourceLocation desktopId, int ramTotalMb, int ramReservedMb,
                          Era era) {
    }

    /** Ends {@code player}'s session and brings their screen back to the computer they connected from. */
    public static void disconnect(final ServerLevel level, final ServerPlayer player, final IHostAddress screen) {
        final Optional<RemoteSessions.Session> session = RemoteSessions.of(player.getUUID());
        RemoteSessions.end(player.getUUID());
        session.ifPresent(ended -> RemoteLocks.tellWatchers(level, ended.far()));
        /*
         * A session in a window leaves the near desktop where it was; one over the whole screen brings it back. One
         * from a pair of glasses has no desktop to come back to.
         */
        if (session.isPresent() && !session.get().windowed() && !session.get().fromGlasses()) {
            MonitorBlock.openBootTarget(player, level, screen, session.get().via());
        }
    }

    /**
     * How {@code machine}, any computer with a screen (a machine, or a server in its rack), lets others reach its
     * screen, read off its own disks.
     */
    public static RemoteAccess accessTo(final ServerLevel level, final IOsHost machine) {
        final RemoteAccess fallback = RemoteAccess.byDefault(!(machine.block() instanceof PersonalComputerBlockEntity));
        if (!(machine.block() instanceof IComputerTerminalHost terminal)) {
            return fallback;
        }
        return machine.asItself(() -> {
            final ServerCliComputer shell = new ServerCliComputer(terminal, level);
            final ICliComputer.FsResult read = shell.readFile(fileOf(shell));
            return read.ok() ? RemoteAccess.read(read.message().english(), fallback) : fallback;
        });
    }

    /** How {@code machine} lets others reach its screen, as its system keeps it. */
    public static RemoteAccess accessOf(final ServerLevel level, final AbstractComputerBlockEntity machine) {
        final RemoteAccess fallback = RemoteAccess.byDefault(!(machine instanceof PersonalComputerBlockEntity));
        if (!(machine instanceof IComputerTerminalHost terminal)) {
            return fallback;
        }
        final ServerCliComputer shell = new ServerCliComputer(terminal, level);
        final ICliComputer.FsResult read = shell.readFile(fileOf(shell));
        return read.ok() ? RemoteAccess.read(read.message().english(), fallback) : fallback;
    }

    /** Writes how {@code machine} lets others reach its screen; whether it was written. */
    public static boolean setAccess(final ServerLevel level, final AbstractComputerBlockEntity machine,
                                    final RemoteAccess access) {
        if (!(machine instanceof IComputerTerminalHost terminal)) {
            return false;
        }
        final ServerCliComputer shell = new ServerCliComputer(terminal, level);
        makeFolder(shell);
        // A system's own settings file, of a kind a player does not edit as a document, is written as made.
        return shell.writeMade(fileOf(shell), access.write()).ok();
    }

    /** Makes the folder the remote desktop's files are kept in, on a system whose folder may not be there yet. */
    static void makeFolder(final ServerCliComputer shell) {
        if (shell.shellFamily() == ShellFamily.DOS) {
            shell.makeDir("C:\\ProgramData");
            shell.makeDir(RemoteAccess.FRAMES_FOLDER);
        } else {
            shell.makeDir("/etc");
        }
    }

    private static String fileOf(final ServerCliComputer shell) {
        return shell.shellFamily() == ShellFamily.DOS ? RemoteAccess.FRAMES_FILE : RemoteAccess.UNIX_FILE;
    }

    /*
     * The computer called {@code name} on {@code network} or a network federated with it: by the name its owner gave
     * it, its hostname, or its full name, TeamPeeker reaching every one of them by its own way.
     */
    @Nullable
    private static Partner partnerOf(final ServerLevel level, final NetworkUuid network, final String name) {
        final List<NetworkUuid> networks = new ArrayList<>();
        networks.add(network);
        networks.addAll(NetworkDns.reached(level, network));
        for (final NetworkUuid each : networks) {
            for (final NetworkHosts.Host host : HostIndex.hostsOf(level, each)) {
                if (host.description().equalsIgnoreCase(name) || host.hostname().equalsIgnoreCase(name)
                        || fullNameOf(level, host, each).equalsIgnoreCase(name)) {
                    return new Partner(host, each);
                }
            }
        }
        return null;
    }

    /* A computer's full name: its hostname in its network's zone, as the network's names list it. */
    private static String fullNameOf(final ServerLevel level, final NetworkHosts.Host host, final NetworkUuid network) {
        return host.hostname().toLowerCase(Locale.ROOT) + "." + NetworkDns.zone(level.getServer(), network);
    }

    /** A TeamPeeker partner found: the computer, and the network it is on. */
    private record Partner(NetworkHosts.Host host, NetworkUuid network) {
    }
}
