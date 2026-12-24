/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.RemoteBar;
import dev.jstech.computers.client.os.SettingsApp;
import dev.jstech.computers.client.os.SystemPropertiesApp;
import dev.jstech.computers.client.os.TeamPeekerApp;
import dev.jstech.computers.client.os.web.ControllerPage;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.remote.RemoteAccess;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteLocks;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.remote.RemoteTargets;
import dev.jstech.computers.remote.ServerControllers;
import dev.jstech.computers.remote.TeamPeeker;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** A remote session on the server (computers/docs/design/programs.md): connecting, and disconnecting. */
public final class RemotePayloads {

    private RemotePayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RemotePayload.Connect.TYPE, RemotePayload.Connect.STREAM_CODEC,
                ComputerAccess.machine(RemotePayload.Connect::hostPos), RemotePayloads::connect);
        ComputerAccess.accept(registrar, RemotePayload.Disconnect.TYPE, RemotePayload.Disconnect.STREAM_CODEC,
                ComputerAccess.remoteSession(RemotePayload.Disconnect::hostPos), RemotePayloads::disconnect);
        registrar.playToClient(RemotePayload.Started.TYPE, RemotePayload.Started.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> RemoteBar.started(payload)));
        registrar.playToClient(RemotePayload.Refused.TYPE, RemotePayload.Refused.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> RemoteBar.refused(payload)));
        ComputerAccess.accept(registrar, RemotePayload.TargetsAsk.TYPE, RemotePayload.TargetsAsk.STREAM_CODEC,
                ComputerAccess.machine(RemotePayload.TargetsAsk::hostPos), RemotePayloads::targets);
        registrar.playToClient(RemotePayload.Targets.TYPE, RemotePayload.Targets.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> RemoteBar.targets(payload)));
        registrar.playToClient(RemotePayload.Listing.TYPE, RemotePayload.Listing.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ActiveDesktop.acceptRemoteListing(payload)));
        registrar.playToClient(RemotePayload.Lock.TYPE, RemotePayload.Lock.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> RemoteBar.lock(payload)));
        ComputerAccess.accept(registrar, RemotePayload.SignIn.TYPE, RemotePayload.SignIn.STREAM_CODEC,
                ComputerAccess.machine(RemotePayload.SignIn::far),
                (payload, player, level) -> RemoteLocks.signIn(level, payload.far()));
        registrar.playToClient(RemotePayload.Ended.TYPE, RemotePayload.Ended.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> RemoteBar.endedThere(payload)));
        ComputerAccess.accept(registrar, RemotePayload.AccessAsk.TYPE, RemotePayload.AccessAsk.STREAM_CODEC,
                ComputerAccess.machine(RemotePayload.AccessAsk::host), RemotePayloads::access);
        registrar.playToClient(RemotePayload.Access.TYPE, RemotePayload.Access.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(RemotePayloads::accessTold));
        ComputerAccess.accept(registrar, RemotePayload.SetAccess.TYPE, RemotePayload.SetAccess.STREAM_CODEC,
                ComputerAccess.machine(RemotePayload.SetAccess::host), RemotePayloads::setAccess);
        // TeamPeeker: its name and code, a peek at a partner, its nag, and its licence.
        ComputerAccess.accept(registrar, RemotePayload.PeekCodeAsk.TYPE, RemotePayload.PeekCodeAsk.STREAM_CODEC,
                ComputerAccess.machine(RemotePayload.PeekCodeAsk::host), RemotePayloads::peekCode);
        registrar.playToClient(RemotePayload.PeekCode.TYPE, RemotePayload.PeekCode.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> TeamPeekerApp.acceptCode(payload)));
        ComputerAccess.accept(registrar, RemotePayload.Peek.TYPE, RemotePayload.Peek.STREAM_CODEC,
                ComputerAccess.machine(RemotePayload.Peek::host), RemotePayloads::peek);
        registrar.playToClient(RemotePayload.PeekFiles.TYPE, RemotePayload.PeekFiles.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> TeamPeekerApp.filesStarted(payload)));
        registrar.playToClient(RemotePayload.Nag.TYPE, RemotePayload.Nag.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> TeamPeekerApp.nag(payload)));
        ComputerAccess.accept(registrar, RemotePayload.LoadLicence.TYPE, RemotePayload.LoadLicence.STREAM_CODEC,
                ComputerAccess.machine(RemotePayload.LoadLicence::host), RemotePayloads::loadLicence);
        registrar.playToClient(RemotePayload.LicenceLoaded.TYPE, RemotePayload.LicenceLoaded.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> TeamPeekerApp.licenceLoaded(payload)));
        // A server's management controller, as a browser shows it.
        ComputerAccess.accept(registrar, RemotePayload.ControllerAsk.TYPE, RemotePayload.ControllerAsk.STREAM_CODEC,
                ComputerAccess.machine(RemotePayload.ControllerAsk::host),
                (payload, player, level) -> controller(payload.host(), payload.name(), player, level));
        ComputerAccess.accept(registrar, RemotePayload.ControllerAct.TYPE, RemotePayload.ControllerAct.STREAM_CODEC,
                ComputerAccess.machine(RemotePayload.ControllerAct::host), RemotePayloads::controllerAct);
        registrar.playToClient(RemotePayload.ControllerState.TYPE, RemotePayload.ControllerState.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ControllerPage.accept(payload)));
    }

    /* How the server behind a controller stands, for the browser that asked. */
    private static void controller(final IHostAddress host, final String name, final ServerPlayer player,
                                   final ServerLevel level) {
        if (!(Hosts.at(level, host) instanceof AbstractComputerBlockEntity from)) {
            return;
        }
        final Optional<ServerControllers.Found> found = ServerControllers.find(level, from, name);
        if (found.isEmpty()) {
            PacketDistributor.sendToPlayer(player, RemotePayload.ControllerState.none(host, name));
            return;
        }
        final ServerControllers.State state = ServerControllers.stateOf(level, found.get());
        PacketDistributor.sendToPlayer(player, new RemotePayload.ControllerState(host, name, true, state.name(),
                state.hostname(), state.mgmt(), state.address(), state.powered(), state.running(), state.os(),
                state.cpus(), state.cpuMhz(), state.ramMb(), state.disks()));
    }

    /* A controller's button: the server powered on, off or reset, and how it stands then. */
    private static void controllerAct(final RemotePayload.ControllerAct payload, final ServerPlayer player,
                                      final ServerLevel level) {
        if (Hosts.at(level, payload.host()) instanceof AbstractComputerBlockEntity from) {
            ServerControllers.find(level, from, payload.name()).ifPresent(found -> ServerControllers.act(found,
                    ServerControllers.Action.byId(payload.action())));
        }
        controller(payload.host(), payload.name(), player, level);
    }

    /* TeamPeeker's own view of its computer: the names partners pick it by, its code, its licence, its network. */
    private static void peekCode(final RemotePayload.PeekCodeAsk payload, final ServerPlayer player,
                                 final ServerLevel level) {
        if (!(Hosts.at(level, payload.host()) instanceof AbstractComputerBlockEntity machine)
                || !(machine instanceof IComputerTerminalHost terminal) || machine.networkUuid() == null) {
            return;
        }
        final String code = payload.fresh() ? TeamPeeker.newCode(level, payload.host())
                : TeamPeeker.codeOf(level, payload.host());
        final String zone = NetworkDns.zone(level.getServer(), machine.networkUuid());
        final String given = HostIndex.nodeOf(level, machine.networkUuid(), machine.nodeUuid())
                .map(NetworkHosts.Host::description).orElse("");
        PacketDistributor.sendToPlayer(player, new RemotePayload.PeekCode(payload.host(), given,
                terminal.hostname().toLowerCase(Locale.ROOT) + "." + zone, code,
                TeamPeeker.licenceOf(level, machine).map(TeamPeeker.Licence::licensee).orElse(""),
                NetworkNames.of(level.getServer(), machine.networkUuid()).orElse("")));
    }

    /* A peek at a partner: refused, a File transfer to show, or the partner's desktop for a window. */
    private static void peek(final RemotePayload.Peek payload, final ServerPlayer player, final ServerLevel level) {
        if (!(Hosts.at(level, payload.host()) instanceof AbstractComputerBlockEntity local)) {
            return;
        }
        final RemoteConnect.Outcome outcome = RemoteConnect.peek(level, player, local, payload.partner(),
                payload.code(), payload.transfer());
        if (outcome.refusal() != null || outcome.far() == null) {
            PacketDistributor.sendToPlayer(player, new RemotePayload.Refused(payload.host(), outcome.refusal()));
            return;
        }
        final String named = outcome.given().isBlank() ? outcome.fullName() : outcome.given();
        if (payload.transfer()) {
            if (Hosts.at(level, outcome.far()) instanceof IComputerTerminalHost far) {
                final boolean dos = new ServerCliComputer(far, level).shellFamily() == ShellFamily.DOS;
                PacketDistributor.sendToPlayer(player, new RemotePayload.PeekFiles(outcome.far(), payload.host(),
                        named, far.hostname(), dos ? RemoteComputerService.SESSION_DRIVE_DOS
                        : RemoteComputerService.SESSION_DRIVE_UNIX));
            }
            return;
        }
        final RemoteConnect.Opening opening = outcome.opening();
        PacketDistributor.sendToPlayer(player, new RemotePayload.Started(outcome.far(), outcome.given(),
                outcome.fullName(), RemoteProtocol.TEAMPEEKER.id(), outcome.line(), payload.host(), true,
                opening == null ? "" : opening.osId().toString(), opening == null ? "" : opening.desktopId().toString(),
                opening == null ? 0 : opening.ramTotalMb(), opening == null ? 0 : opening.ramReservedMb(),
                opening == null ? null : opening.era()));
    }

    /* A licence file loaded into TeamPeeker: what it says, or why it did not load. */
    private static void loadLicence(final RemotePayload.LoadLicence payload, final ServerPlayer player,
                                    final ServerLevel level) {
        if (!(Hosts.at(level, payload.host()) instanceof AbstractComputerBlockEntity machine)) {
            return;
        }
        final TeamPeeker.Loaded loaded = TeamPeeker.load(level, machine, payload.path());
        final TeamPeeker.Licence licence = loaded.licence();
        PacketDistributor.sendToPlayer(player, licence == null
                ? new RemotePayload.LicenceLoaded(payload.host(), "", "", "", loaded.refusal())
                : new RemotePayload.LicenceLoaded(payload.host(), licence.licensee(), licence.kind(),
                        licence.valid(), Text.EMPTY));
    }

    /* On the client: the Remote tab and Settings' Users page both show it. */
    private static void accessTold(final RemotePayload.Access payload, final Player player) {
        SystemPropertiesApp.acceptRemote(payload);
        SettingsApp.acceptAccess(payload);
    }

    /*
     * The Remote tab's and the Users page's view of a computer, a machine or the server its rack shows: how it lets
     * others in, its network, and who is on it now.
     */
    private static void access(final RemotePayload.AccessAsk payload, final ServerPlayer player,
                               final ServerLevel level) {
        if (!(Hosts.at(level, payload.host()) instanceof IOsHost machine)) {
            return;
        }
        final RemoteAccess access = RemoteConnect.accessTo(level, machine);
        final List<RemotePayload.SessionLine> on = new ArrayList<>();
        for (final RemoteSessions.Session session : RemoteSessions.on(payload.host())) {
            on.add(new RemotePayload.SessionLine(session.playerName(), session.fromGiven(), session.since()));
        }
        final String network = machine.networkUuid() == null ? ""
                : NetworkNames.of(level.getServer(), machine.networkUuid()).orElse("");
        PacketDistributor.sendToPlayer(player, new RemotePayload.Access(payload.host(), access.allow(),
                access.users(), access.vncSharing(), network, on));
    }

    /* The Remote tab's OK: written to the computer's own settings file, then shown again as it now stands. */
    private static void setAccess(final RemotePayload.SetAccess payload, final ServerPlayer player,
                                  final ServerLevel level) {
        if (Hosts.at(level, payload.host()) instanceof IOsHost machine) {
            RemoteConnect.setAccess(level, machine, new RemoteAccess(payload.allow(), payload.users(), payload.vnc()));
            RemoteSessionWatch.accessChanged(level, payload.host());
            access(new RemotePayload.AccessAsk(payload.host()), player, level);
        }
    }

    private static void targets(final RemotePayload.TargetsAsk payload, final ServerPlayer player,
                                final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity local)) {
            return;
        }
        final List<RemotePayload.Target> out = new ArrayList<>();
        for (final RemoteTargets.Target target : RemoteTargets.of(level, local)) {
            out.add(new RemotePayload.Target(target.name(), target.fullName(), target.address(), target.federated(),
                    target.recent(), target.number()));
        }
        PacketDistributor.sendToPlayer(player, new RemotePayload.Targets(payload.hostPos(),
                local instanceof IComputerTerminalHost terminal ? terminal.hostname() : "", out));
    }

    private static void connect(final RemotePayload.Connect payload, final ServerPlayer player,
                                final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity local)
                || !(player.containerMenu instanceof DesktopMenu menu)) {
            return;
        }
        final RemoteProtocol protocol = RemoteProtocol.byId(payload.protocol());
        final RemoteConnect.Outcome outcome = RemoteConnect.connect(level, player, local, menu.screenAddress(),
                payload.target(), protocol, payload.windowed(), payload.drives());
        if (outcome.refusal() != null || outcome.far() == null) {
            PacketDistributor.sendToPlayer(player, new RemotePayload.Refused(payload.hostPos(), outcome.refusal()));
            return;
        }
        final RemoteConnect.Opening opening = outcome.opening();
        PacketDistributor.sendToPlayer(player, new RemotePayload.Started(outcome.far(), outcome.given(),
                outcome.fullName(), protocol.id(), outcome.line(), payload.hostPos(), opening != null,
                opening == null ? "" : opening.osId().toString(), opening == null ? "" : opening.desktopId().toString(),
                opening == null ? 0 : opening.ramTotalMb(), opening == null ? 0 : opening.ramReservedMb(),
                opening == null ? null : opening.era()));
    }

    private static void disconnect(final RemotePayload.Disconnect payload, final ServerPlayer player,
                                   final ServerLevel level) {
        if (player.containerMenu instanceof DesktopMenu menu) {
            RemoteConnect.disconnect(level, player, menu.screenAddress());
        } else {
            RemoteSessions.end(player.getUUID());
        }
    }
}
