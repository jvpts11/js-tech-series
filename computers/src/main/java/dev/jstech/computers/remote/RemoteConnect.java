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
import dev.jstech.computers.cluster.ClusterAlerts;
import dev.jstech.computers.dialup.DialUpCall;
import dev.jstech.computers.dialup.DialUpCalls;
import dev.jstech.computers.dialup.TelephoneNumbers;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.boot.BootController;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.BlockPos;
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
    /*
     * A rack answers for one of its servers at a time, at one place: brought up, the far server would take the screen
     * the near one is on, which then has nothing to show the session in.
     */
    static final TextKey SAME_RACK = TextKey.of("jsc.remote.same_rack",
            "%s is in this computer's own rack, whose screen shows one server at a time: turn the KVM Switch to it.");
    static final TextKey OTHER_DIMENSION = TextKey.of("jsc.remote.other_dimension",
            "%s stands in another dimension, and its screen reaches no further than its own.");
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
    static final TextKey DIALLING = TextKey.of("jsc.remote.dialling",
            "Dialling %s. Call it again once the two modems have agreed.");
    static final TextKey NO_CALLS_IN = TextKey.of("jsc.remote.no_calls_in",
            "The computer at %s answers, but its Dial-Up Server lets callers reach none of its computers.");
    static final TextKey NOBODY_AT = TextKey.of("jsc.remote.nobody_at", "No computer answers at %s any more.");

    /* The program whose host side waits for PC Elsewhere's calls. */
    static final String PC_ELSEWHERE = JsComputers.MODID + ":pc_elsewhere";
    /* A computer that is no rack's server. */
    private static final int NO_SLOT = -1;

    private RemoteConnect() {
    }

    /**
     * Connects {@code player}, at the screen {@code screen} of {@code local}, to {@code target} over {@code protocol}:
     * once their screen shows it, the far computer and the session's quality; else why not. The near computer is any
     * with a system of its own: a machine that is its own block, or the server its rack shows.
     */
    public static Outcome connect(final ServerLevel level, final ServerPlayer player,
                                  final IOsHost local, final IHostAddress screen,
                                  final String target, final RemoteProtocol protocol) {
        return connect(level, player, local, screen, target, protocol, false, false);
    }

    /**
     * The same, the far desktop drawn in a window of the near one when {@code windowed}: the player's screen stays on
     * the near desktop, and the outcome carries what the window needs to draw the far one.
     */
    public static Outcome connect(final ServerLevel level, final ServerPlayer player,
                                  final IOsHost local, final IHostAddress screen,
                                  final String target, final RemoteProtocol protocol, final boolean windowed) {
        return connect(level, player, local, screen, target, protocol, windowed, false);
    }

    /**
     * The same, the near computer's disk seen on the far one as a share for as long as the session lasts when
     * {@code drives}, as Remote Desktop Connection's Local Resources offer.
     */
    public static Outcome connect(final ServerLevel level, final ServerPlayer player,
                                  final IOsHost local, final IHostAddress screen,
                                  final String target, final RemoteProtocol protocol, final boolean windowed,
                                  final boolean drives) {
        final NetworkUuid network = local.networkUuid();
        final Optional<NetworkHosts.Host> self = network == null ? Optional.empty()
                : HostIndex.nodeOf(level, network, local.nodeUuid());
        if (self.isEmpty()) {
            return Outcome.refused(NO_NETWORK.text());
        }
        final Found found = find(level, local, self.get(), network, target.trim(), protocol);
        if (found.host() == null) {
            return Outcome.refused(found.refusal());
        }
        final NetworkHosts.Host reached = found.host();
        final Text refusal = refusal(level, player, reached, local.nodeUuid(), target, protocol);
        if (refusal != null) {
            return Outcome.refused(refusal);
        }
        final IOsHost far = reached.machineHost().orElseThrow();
        if (far.block() == local.block()) {
            return Outcome.refused(SAME_RACK.with(target));
        }
        final IHostAddress farAddress = Hosts.addressOf(far.block());
        final int slot = bringUp(reached, far);
        final NetworkHosts.Host near = self.get();
        begin(level, new RemoteSessions.Session(player.getUUID(), player.getGameProfile().getName(),
                farAddress, slot, local.hostAddress(),
                near.description().isBlank() ? near.hostname() : near.description(),
                fullNameOf(level, near, network), protocol, level.getDayTime(), windowed, drives, false));
        if (!found.dialled() && !found.network().equals(network)) {
            ClusterAlerts.calledIn(level, found.network(), reached, protocol.port(), fullNameOf(level, near, network));
        }
        final String fullName = fullNameOf(level, reached, found.network());
        // One reached by its telephone number is kept by its name, as the list the next time is of names.
        RemoteTargets.remember(level, local, found.dialled() ? fullName : target);
        final RemoteLine line = RemoteWays.between(level, near, network, reached, found.network());
        if (!windowed) {
            MonitorBlock.openBootTarget(player, level, screen, farAddress);
            return new Outcome(null, farAddress, reached.description(), fullName, line, null);
        }
        final ResourceLocation osId = far.installedOsId();
        final ResourceLocation desktopId = far.bootedDesktopId() != null ? far.bootedDesktopId() : osId;
        return new Outcome(null, farAddress, reached.description(), fullName, line, new Opening(osId, desktopId,
                far.ramLedger().promisableMb(), far.ramReservedMb(), far.displayEra()));
    }

    /**
     * Peeks with TeamPeeker from {@code local} at the partner called {@code partner}, by the one-time code its
     * TeamPeeker shows (computers/docs/design/programs.md): found on this network or any federated with it, no port
     * forwarded, since TeamPeeker goes round by its own way. A File transfer, when {@code transfer}, sees the partner's
     * disk from here; else the partner's desktop comes in a window. Its picture is that of the line between.
     */
    public static Outcome peek(final ServerLevel level, final ServerPlayer player, final IOsHost local,
                               final String partner, final String code, final boolean transfer) {
        if (!TeamPeeker.installedOn(local)) {
            return Outcome.refused(TeamPeeker.NO_TEAMPEEKER.text());
        }
        // Before the networks are looked through, so trying codes one after another costs the server nothing.
        final Text wait = TeamPeeker.waitFor(player.getUUID(), level.getGameTime());
        if (wait != null) {
            return Outcome.refused(wait);
        }
        final NetworkUuid network = local.networkUuid();
        final Optional<NetworkHosts.Host> self = network == null ? Optional.empty()
                : HostIndex.nodeOf(level, network, local.nodeUuid());
        if (self.isEmpty()) {
            return Outcome.refused(NO_NETWORK.text());
        }
        final Partner found = partnerOf(level, network, partner.trim());
        // A machine that is its own block or a server in its rack; a guest of one shows no screen to peek at.
        final IOsHost far = found == null || found.host().guest() != null ? null
                : found.host().machineHost().orElse(null);
        if (far == null || far.block() == null) {
            return Outcome.refused(TeamPeeker.NOT_FOUND.with(partner.trim()));
        }
        if (found.host().node().equals(local.nodeUuid())) {
            return Outcome.refused(SELF.text());
        }
        if (far.block().getLevel() != level) {
            return Outcome.refused(OTHER_DIMENSION.with(partner.trim()));
        }
        if (far.block() == local.block()) {
            return Outcome.refused(SAME_RACK.with(partner.trim()));
        }
        if (!far.isRunning()) {
            return Outcome.refused(OFF.with(partner.trim()));
        }
        final IHostAddress farAddress = Hosts.addressOf(far.block());
        if (!TeamPeeker.installedOn(far)) {
            return Outcome.refused(TeamPeeker.NOT_RUNNING.with(partner.trim()));
        }
        if (!TeamPeeker.tried(player.getUUID(), farAddress, found.host().slot(), code, level.getGameTime())) {
            return Outcome.refused(TeamPeeker.WRONG_CODE.with(partner.trim()));
        }
        final int slot = bringUp(found.host(), far);
        final NetworkHosts.Host near = self.get();
        begin(level, new RemoteSessions.Session(player.getUUID(), player.getGameProfile().getName(),
                farAddress, slot, local.hostAddress(),
                near.description().isBlank() ? near.hostname() : near.description(),
                fullNameOf(level, near, network), RemoteProtocol.TEAMPEEKER, level.getDayTime(), true, false,
                transfer));
        TeamPeekerNags.started(player, level.getGameTime(), TeamPeeker.licenceOf(level, local).isEmpty());
        final String fullName = fullNameOf(level, found.host(), found.network());
        final RemoteLine line = RemoteWays.between(level, near, network, found.host(), found.network());
        if (transfer) {
            return new Outcome(null, farAddress, found.host().description(), fullName, line, null);
        }
        final ResourceLocation osId = far.installedOsId();
        final ResourceLocation desktopId = far.bootedDesktopId() != null ? far.bootedDesktopId() : osId;
        return new Outcome(null, farAddress, found.host().description(), fullName, line, new Opening(osId,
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
        final int slot = bringUp(reached, far);
        final String glasses = GLASSES.text().english();
        begin(level, new RemoteSessions.Session(player.getUUID(), player.getGameProfile().getName(),
                farAddress, slot, farAddress, glasses, glasses, RemoteProtocol.RDP, level.getDayTime(), false, false,
                false));
        // The glasses are on the network by its Wi-Fi, which carries what an Ethernet cable does.
        return new Outcome(null, farAddress, reached.description(), fullNameOf(level, reached, network),
                RemoteLine.ETHERNET, null);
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
        // A screen names its computer by where it stands, which in another dimension is some other computer's place.
        if (machine.get().block().getLevel() != level) {
            return OTHER_DIMENSION.with(target);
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
     * How a connection went: why it did not, or the far computer, its name and the line between.
     *
     * @param refusal  why it did not start, null when it did
     * @param far      the computer reached
     * @param given    the name its owner gave it, empty for none
     * @param fullName its full name, its hostname in its network's zone
     * @param line     the line the session runs over, which decides its picture
     * @param opening  what a window needs to draw it, for a session in one; null over the whole screen
     */
    public record Outcome(@Nullable Text refusal, @Nullable IHostAddress far, String given, String fullName,
                          RemoteLine line, @Nullable Opening opening) {

        static Outcome refused(final Text why) {
            return new Outcome(why, null, "", "", RemoteLine.ETHERNET, null);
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
        final RemoteAccess fallback = RemoteAccess.byDefault(!(machine instanceof PersonalComputerBlockEntity
                || machine.block() instanceof PersonalComputerBlockEntity));
        final IComputerTerminalHost terminal = terminalOf(machine);
        if (terminal == null) {
            return fallback;
        }
        return machine.asItself(() -> {
            final ServerCliComputer shell = new ServerCliComputer(terminal, level);
            final ICliComputer.FsResult read = shell.readFile(fileOf(shell));
            return read.ok() ? RemoteAccess.read(read.message().english(), fallback) : fallback;
        });
    }

    /** Writes how {@code machine}, any computer with a screen, lets others reach it; whether it was written. */
    public static boolean setAccess(final ServerLevel level, final IOsHost machine, final RemoteAccess access) {
        final IComputerTerminalHost terminal = terminalOf(machine);
        return terminal != null && machine.asItself(() -> {
            final ServerCliComputer shell = new ServerCliComputer(terminal, level);
            makeFolder(shell);
            // A system's own settings file, of a kind a player does not edit as a document, is written as made.
            return shell.writeMade(fileOf(shell), access.write()).ok();
        });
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

    /*
     * The computer {@code target} names, found as any address is, over the protocol's port; for PC Elsewhere, a
     * telephone number that names no computer reaches the one whose modem answers at it.
     */
    private static Found find(final ServerLevel level, final IOsHost local,
                              final NetworkHosts.Host self, final NetworkUuid network, final String target,
                              final RemoteProtocol protocol) {
        final PortRoutes.Found found = PortRoutes.route(level, network, self, false, target, protocol.port(),
                PortProtocol.TCP);
        if (found.found()) {
            return new Found(null, found.route().host(), found.route().network(), false);
        }
        // Only a machine that is its own block holds a modem to call a number with; a rack's server has none.
        if (protocol == RemoteProtocol.PC_ELSEWHERE && found.unknown() && TelephoneNumbers.valid(target)
                && local.block() instanceof AbstractComputerBlockEntity caller) {
            return byTelephone(level, caller, target);
        }
        // A federated computer whose gateway forwards nothing to it: what its owner can do about it.
        return Found.refused(found.unforwarded() ? FORWARD_HINT.with(found.refusal()) : found.refusal());
    }

    /*
     * The computer whose modem answers at {@code number}, over the call this one's modem is in with it: the line ends
     * in that computer, so no port of any gateway is asked, only that its Dial-Up Server lets callers reach its
     * computers. With no call up the number is dialled, and the modems take a while to agree.
     */
    private static Found byTelephone(final ServerLevel level, final AbstractComputerBlockEntity local,
                                     final String number) {
        final DialUpCalls calls = DialUpCalls.of(level);
        final BlockPos here = local.getBlockPos();
        final String shown = DialUpCalls.shown(number);
        final DialUpCall call = calls.callOf(here).orElse(null);
        if (call == null || !TelephoneNumbers.same(DialUpCalls.farNumber(call, here), number)) {
            // Tried again after the far end asked for a password: that is what there is to say, not another call.
            final Text turnedDown = local.console().dialUp().takeRefusal(level.getGameTime());
            if (!turnedDown.isEmpty()) {
                return Found.refused(turnedDown);
            }
            return Found.refused(calls.dial(level, local, number, "").orElseGet(() -> DIALLING.with(shown)));
        }
        if (!call.up()) {
            return Found.refused(DIALLING.with(shown));
        }
        final boolean dialled = call.caller().equals(here);
        final NetworkUuid far = dialled ? call.answerNetwork() : call.callerNetwork();
        if (WanFederation.of(level).path(dialled ? call.callerNetwork() : call.answerNetwork(), far,
                level.getGameTime()).filter(path -> path.allows(WanRight.CALL)).isEmpty()) {
            return Found.refused(NO_CALLS_IN.with(shown));
        }
        final Optional<NetworkHosts.Host> answering = Loaded.blockEntity(level, dialled ? call.answerer()
                : call.caller()) instanceof AbstractComputerBlockEntity machine
                ? HostIndex.nodeOf(level, far, machine.nodeUuid()) : Optional.empty();
        return answering.map(host -> new Found(null, host, far, true))
                .orElseGet(() -> Found.refused(NOBODY_AT.with(shown)));
    }

    /*
     * Brings the server {@code reached} up on its rack, which shows one at a time, as its KVM does; answers which it
     * is, or {@link #NO_SLOT} for a computer that is no rack.
     */
    private static int bringUp(final NetworkHosts.Host reached, final IOsHost far) {
        if (reached.slot() < 0 || !(far.block() instanceof AbstractServerHostBlockEntity cabinet)) {
            return NO_SLOT;
        }
        // Whoever is at the rack's monitors is on the server shown until now: their desktops close with it.
        if (cabinet.shownRow() != reached.slot() && cabinet.getLevel() instanceof ServerLevel level) {
            ScreenSessions.closeOthers(level, Hosts.addressOf(cabinet), null);
        }
        cabinet.setActiveChannel(reached.slot());
        return reached.slot();
    }

    /*
     * Starts {@code session}: the monitor it reaches says so, the one its player reached until now comes free, and
     * whoever was on another server of the same rack is no more, their desktop having become this one's.
     */
    private static void begin(final ServerLevel level, final RemoteSessions.Session session) {
        final Optional<RemoteSessions.Session> before = RemoteSessions.start(session);
        if (session.slot() >= 0) {
            RemoteLocks.channelMoved(level, session.far(), session.slot());
        }
        RemoteLocks.tellWatchers(level, session.far());
        before.filter(old -> !old.far().equals(session.far()))
                .ifPresent(old -> RemoteLocks.tellWatchers(level, old.far()));
    }

    /* What a shell of {@code machine} is opened on: the machine itself, or, for a server in a rack, its rack. */
    @Nullable
    private static IComputerTerminalHost terminalOf(final IOsHost machine) {
        if (machine instanceof IComputerTerminalHost own) {
            return own;
        }
        return machine.block() instanceof IComputerTerminalHost cabinet ? cabinet : null;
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

    /**
     * What came of looking for a computer to connect to: the computer and the network it is on, or why there is none.
     *
     * @param refusal why none was found, null when one was
     * @param host    the computer, null for none
     * @param network the network it is on, null for none
     * @param dialled whether it was reached by its telephone number
     */
    private record Found(@Nullable Text refusal, @Nullable NetworkHosts.Host host, @Nullable NetworkUuid network,
                         boolean dialled) {

        static Found refused(final Text why) {
            return new Found(why, null, null, false);
        }
    }

    /** A TeamPeeker partner found: the computer, and the network it is on. */
    private record Partner(NetworkHosts.Host host, NetworkUuid network) {
    }
}
