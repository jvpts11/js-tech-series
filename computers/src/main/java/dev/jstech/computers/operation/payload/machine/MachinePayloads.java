/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.machine;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.advancement.MachineOperators;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.audio.IMachineCue;
import dev.jstech.computers.audio.ProgramCue;
import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.block.IKvmScreenOpener;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.blockentity.RedstoneInterfaceBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.SpeakerBlockEntity;
import dev.jstech.computers.client.os.RemoteControlApp;
import dev.jstech.computers.integration.create.LogisticsUplinkMenu;
import dev.jstech.computers.integration.create.UplinkPayload;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.machine.StartRefusal;
import dev.jstech.computers.menu.AbstractAssemblyComputerMenu;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.menu.ImmersionTankMenu;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.menu.NamedDeviceMenu;
import dev.jstech.computers.menu.QuantumComputerMenu;
import dev.jstech.computers.menu.RedstoneInterfaceMenu;
import dev.jstech.computers.menu.ServerAssemblyMenu;
import dev.jstech.computers.menu.ServerRackMenu;
import dev.jstech.computers.menu.SpeakerMenu;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.GameMusicPayload;
import dev.jstech.computers.operation.payload.KvmPowerPayload;
import dev.jstech.computers.operation.payload.KvmSelectPayload;
import dev.jstech.computers.monitor.IMonitorPictureSink;
import dev.jstech.computers.monitor.IScreen;
import dev.jstech.computers.monitor.MonitorPicturePayload;
import dev.jstech.computers.operation.payload.MachinePowerPayload;
import dev.jstech.computers.operation.payload.OpenKvmPayload;
import dev.jstech.computers.operation.payload.ImmersionTankPayload;
import dev.jstech.computers.operation.payload.QuantumComputerPayload;
import dev.jstech.computers.operation.payload.RackBayPowerPayload;
import dev.jstech.computers.operation.payload.RackCxlReservePayload;
import dev.jstech.computers.operation.payload.RemoteControlPayload;
import dev.jstech.computers.operation.payload.RemoteHostsPayload;
import dev.jstech.computers.operation.payload.RenameDevicePayload;
import dev.jstech.computers.operation.payload.RenamePcPayload;
import dev.jstech.computers.operation.payload.RenameRedstoneInterfacePayload;
import dev.jstech.computers.operation.payload.RenameServerPayload;
import dev.jstech.computers.operation.payload.RenameSpeakerPayload;
import dev.jstech.computers.operation.payload.MachineSoundPayload;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.operation.payload.TestSoundPayload;
import dev.jstech.computers.operation.payload.desktop.SharedDesktops;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.remote.RemoteLocks;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The payloads that act on a machine itself: its power, remote control, the KVM switch, the power of a rack bay,
 * renaming a computer, a server or a speaker, the sounds its desktop and programs raise, and trying its sound.
 */
public final class MachinePayloads {

    private MachinePayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.onMenu(registrar, RackBayPowerPayload.TYPE, RackBayPowerPayload.STREAM_CODEC,
                ServerRackMenu.class, ServerRackMenu::rackPos, RackBayPowerPayload::rackPos,
                MachinePayloads::handleRackBayPower);
        ComputerAccess.onMenu(registrar, RackCxlReservePayload.TYPE, RackCxlReservePayload.STREAM_CODEC,
                ServerRackMenu.class, ServerRackMenu::rackPos, RackCxlReservePayload::rackPos,
                MachinePayloads::handleRackCxlReserve);
        ComputerAccess.onMenu(registrar, ImmersionTankPayload.TYPE, ImmersionTankPayload.STREAM_CODEC,
                ImmersionTankMenu.class, ImmersionTankMenu::tankPos, ImmersionTankPayload::tankPos,
                MachinePayloads::handleImmersionTank);
        ComputerAccess.onMenu(registrar, QuantumComputerPayload.TYPE, QuantumComputerPayload.STREAM_CODEC,
                QuantumComputerMenu.class, QuantumComputerMenu::computerPos, QuantumComputerPayload::computerPos,
                MachinePayloads::handleQuantumComputer);
        ComputerAccess.accept(registrar, MachinePowerPayload.TYPE, MachinePowerPayload.STREAM_CODEC,
                ComputerAccess.machineOrSession(MachinePowerPayload::hostPos), MachinePayloads::handleMachinePower);
        ComputerAccess.accept(registrar, MachineSoundPayload.TYPE, MachineSoundPayload.STREAM_CODEC,
                ComputerAccess.machine(MachineSoundPayload::hostPos), MachinePayloads::handleMachineSound);
        ComputerAccess.accept(registrar, TestSoundPayload.TYPE, TestSoundPayload.STREAM_CODEC,
                ComputerAccess.machine(TestSoundPayload::hostPos), MachinePayloads::handleTestSound);
        // A game goes on on a monitor's face once its player has left the screen, and asks for its tune from there.
        ComputerAccess.accept(registrar, GameMusicPayload.TYPE, GameMusicPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(GameMusicPayload::hostPos), MachinePayloads::handleGameMusic);
        ComputerAccess.onMenu(registrar, RenameSpeakerPayload.TYPE, RenameSpeakerPayload.STREAM_CODEC,
                SpeakerMenu.class, SpeakerMenu::speakerPos, RenameSpeakerPayload::speakerPos,
                MachinePayloads::handleRenameSpeaker);
        ComputerAccess.onMenu(registrar, RenameRedstoneInterfacePayload.TYPE,
                RenameRedstoneInterfacePayload.STREAM_CODEC, RedstoneInterfaceMenu.class,
                RedstoneInterfaceMenu::sensorPos, RenameRedstoneInterfacePayload::sensorPos,
                MachinePayloads::handleRenameRedstoneInterface);
        ComputerAccess.onMenu(registrar, RenameDevicePayload.TYPE, RenameDevicePayload.STREAM_CODEC,
                NamedDeviceMenu.class, NamedDeviceMenu::devicePos, RenameDevicePayload::pos,
                (payload, menu, player, level) -> menu.peripheral().ask(level, payload.name()));
        ComputerAccess.onMenu(registrar, UplinkPayload.TYPE, UplinkPayload.STREAM_CODEC,
                LogisticsUplinkMenu.class, LogisticsUplinkMenu::uplinkPos, UplinkPayload::pos,
                (payload, menu, player, level) -> UplinkPayload.handle(payload, menu));
        registrar.playToClient(OpenKvmPayload.TYPE, OpenKvmPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(MachinePayloads::handleOpenKvm));
        registrar.playToClient(MonitorPicturePayload.TYPE, MonitorPicturePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> IMonitorPictureSink.Holder.accept(payload)));
        ComputerAccess.accept(registrar, RemoteControlPayload.TYPE, RemoteControlPayload.STREAM_CODEC,
                ComputerAccess.machineAt(RemoteControlPayload::hostPos, RemoteControlPayload::monitorPos),
                MachinePayloads::handleRemoteControl);
        registrar.playToClient(RemoteHostsPayload.TYPE, RemoteHostsPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(MachinePayloads::handleRemoteHosts));
        ComputerAccess.accept(registrar, KvmSelectPayload.TYPE, KvmSelectPayload.STREAM_CODEC,
                ComputerAccess.screenAt(KvmSelectPayload::rackPos, KvmSelectPayload::monitorPos,
                        MonitorSessionMenu.Phase.KVM),
                MachinePayloads::handleKvmSelect);
        ComputerAccess.accept(registrar, KvmPowerPayload.TYPE, KvmPowerPayload.STREAM_CODEC,
                ComputerAccess.screenAt(KvmPowerPayload::rackPos, KvmPowerPayload::monitorPos,
                        MonitorSessionMenu.Phase.KVM),
                MachinePayloads::handleKvmPower);
        ComputerAccess.onMenu(registrar, RenameServerPayload.TYPE, RenameServerPayload.STREAM_CODEC,
                ServerAssemblyMenu.class, MachinePayloads::handleRenameServer);
        ComputerAccess.onMenu(registrar, RenamePcPayload.TYPE, RenamePcPayload.STREAM_CODEC,
                AbstractAssemblyComputerMenu.class, AbstractAssemblyComputerMenu::computerPos,
                RenamePcPayload::pcPos, MachinePayloads::handleRenamePc);
    }

    private static void handleRenameSpeaker(final RenameSpeakerPayload payload, final SpeakerMenu menu,
                                            final ServerPlayer player, final ServerLevel level) {
        if (level.getBlockEntity(menu.speakerPos()) instanceof SpeakerBlockEntity speaker) {
            speaker.ask(level, payload.name());
        }
    }

    private static void handleRenameRedstoneInterface(final RenameRedstoneInterfacePayload payload,
                                                      final RedstoneInterfaceMenu menu, final ServerPlayer player,
                                                      final ServerLevel level) {
        if (level.getBlockEntity(menu.sensorPos()) instanceof RedstoneInterfaceBlockEntity sensor) {
            sensor.ask(level, payload.name());
        }
    }

    /* A sound a screen raised: the bell rings through the system's own or the case's speaker, the rest as they are. */
    private static void handleMachineSound(final MachineSoundPayload payload, final ServerPlayer player,
                                           final ServerLevel level) {
        final IMachineCue cue = payload.cue();
        if (cue == null || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost host)) {
            return;
        }
        switch (cue) {
            case SystemSound system when system == SystemSound.BEEP -> host.bell(level);
            case SystemSound system -> host.systemSound(level, system);
            case ProgramCue program -> host.programSound(level, program);
        }
    }

    /* A game on the machine asks for its music or for it to stop. */
    private static void handleGameMusic(final GameMusicPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity machine) {
            machine.gameMusic(level, payload.on(), payload.playedMs());
        }
    }

    private static void handleTestSound(final TestSoundPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost host) {
            host.systemSound(level, SystemSound.STARTUP);
        }
    }

    private static void handleRackBayPower(final RackBayPowerPayload payload, final ServerRackMenu menu,
                                           final ServerPlayer player, final ServerLevel level) {
        if (level.getBlockEntity(menu.rackPos())
                instanceof ServerRackBlockEntity rack) {
            // The bay switch is the server's power button, pressed by the player.
            Audio.at(level, menu.rackPos(), ComputingSounds.POWER_BUTTON);
            StartRefusal.tell(player, rack.startRefusal(payload.slot()));
            rack.toggleBayPower(payload.slot());
        }
    }

    /* The immersion tank's power button, which is every one of its servers' at once, or its pump's switch. */
    private static void handleImmersionTank(final ImmersionTankPayload payload, final ImmersionTankMenu menu,
                                            final ServerPlayer player, final ServerLevel level) {
        if (!(level.getBlockEntity(menu.tankPos()) instanceof ImmersionTankBlockEntity tank)) {
            return;
        }
        if (payload.action() == ImmersionTankPayload.POWER) {
            Audio.at(level, menu.tankPos(), ComputingSounds.POWER_BUTTON);
            tank.powerAll();
        } else if (payload.action() == ImmersionTankPayload.PUMP) {
            tank.togglePump();
        }
    }

    /* The quantum computer's console's power button, or its calibration started over. */
    private static void handleQuantumComputer(final QuantumComputerPayload payload, final QuantumComputerMenu menu,
                                              final ServerPlayer player, final ServerLevel level) {
        if (!(level.getBlockEntity(menu.computerPos()) instanceof QuantumComputerBlockEntity computer)) {
            return;
        }
        if (payload.action() == QuantumComputerPayload.POWER) {
            Audio.at(level, menu.computerPos(), ComputingSounds.POWER_BUTTON);
            computer.togglePower();
        } else if (payload.action() == QuantumComputerPayload.CALIBRATE) {
            computer.recalibrate();
        }
    }

    /* The reserve a player pinned for a server on the rack screen's card, in a rack that lends over CXL. */
    private static void handleRackCxlReserve(final RackCxlReservePayload payload, final ServerRackMenu menu,
                                             final ServerPlayer player, final ServerLevel level) {
        if (level.getBlockEntity(menu.rackPos()) instanceof ServerRackBlockEntity rack && payload.slot() >= 0
                && payload.slot() < ServerRackBlockEntity.CAPACITY_U) {
            rack.pinCxlReserve(payload.slot(), payload.reserveMb(), payload.reserveCards());
        }
    }

    private static void handleRemoteControl(final RemoteControlPayload payload, final ServerPlayer player,
                                            final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos())
                instanceof IComputerTerminalHost host)) {
            return;
        }
        final var cli = new ServerCliComputer(host, level);
        if (payload.action() == RemoteControlPayload.ACTION_LIST) {
            final List<RemoteHostsPayload.Entry> entries = new ArrayList<>();
            // Each by the name a player gave it, with its full name and address under it (the list picks by name).
            final NetworkUuid network = host.networkUuid();
            final Map<String, NetworkHosts.Host> named = network == null ? Map.of()
                    : HostIndex.of(level, network).byHostname();
            cli.remoteMachines().forEach((hostname, machine) -> {
                if (entries.size() < RemoteHostsPayload.MAX_HOSTS) {
                    entries.add(remoteEntry(level, network, hostname, machine, named.get(hostname)));
                }
            });
            PacketDistributor.sendToPlayer(player, new RemoteHostsPayload(payload.hostPos(), entries));
            return;
        }
        /*
         * Take over: put the chosen machine's own session on this monitor, exactly as walking to
         * it would. Reachability is re-checked here so a stale window cannot reach off-network.
         */
        final BlockPos target = BlockPos.of(payload.targetPos());
        final BlockEntity reached = cli.remoteMachines().values().stream()
                .filter(machine -> machine.getBlockPos().equals(target)).findFirst().orElse(null);
        if (reached == null) {
            return;
        }
        final IHostAddress remote = Hosts.addressOf(reached);
        /*
         * Mark the screen as showing the remote machine BEFORE opening it: every menu validates
         * through the monitor, and without this the new session is torn down on its first tick
         * for showing a computer the cable does not link.
         */
        final BlockPos glass = payload.monitorPos().blockPos();
        if (glass != null && level.getBlockEntity(glass) instanceof IScreen monitor) {
            monitor.setRemoteSession(remote);
        }
        player.closeContainer();
        MachineOperators.note(reached, player);
        JscEvents.award(player, JscEvents.REMOTE_CONTROL);
        MonitorBlock.bootOrPost(
                player, level, payload.monitorPos(), remote);
    }

    /* A machine Remote Control lists: with its name, full name and address when the network knows it as a computer. */
    private static RemoteHostsPayload.Entry remoteEntry(final ServerLevel level, final NetworkUuid network,
                                                        final String hostname, final BlockEntity machine,
                                                        @Nullable final NetworkHosts.Host known) {
        final boolean running = ((IComputerTerminalHost) machine).computerRunning();
        final OsDef os = machine instanceof IOsHost h ? h.installedOs() : null;
        final String system = os == null ? "" : os.displayName();
        final long pos = machine.getBlockPos().asLong();
        if (known == null) {
            return new RemoteHostsPayload.Entry(pos, hostname, RemoteComputerService.typeOf(machine), system, running);
        }
        return new RemoteHostsPayload.Entry(pos, hostname, RemoteComputerService.typeOf(machine), system, running,
                known.description(), known.fqdn(level, network), known.address(level, network).ipv4().toString());
    }

    private static void handleRemoteHosts(final RemoteHostsPayload payload, final Player player) {
        RemoteControlApp.accept(payload);
    }

    private static void handleOpenKvm(final OpenKvmPayload payload, final Player player) {
        IKvmScreenOpener.Holder.open(payload);
    }

    private static void handleKvmSelect(final KvmSelectPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        if (!(Hosts.at(level, payload.rackPos())
                instanceof ServerRackBlockEntity rack)) {
            return;
        }
        // The switch has to be there for the monitor to address a bay at all.
        if (rack.computerSlots().size() > 1 && !rack.hasKvmSwitch()) {
            return;
        }
        /*
         * The rack answers its address as the server it shows, so whoever is on the one shown until now, at a monitor
         * or remotely, is taken off it first: their files, settings and windows would be the new server's.
         */
        if (payload.slot() != rack.shownRow() && rack.computerSlots().contains(payload.slot())) {
            RemoteLocks.channelMoved(level, payload.rackPos(), payload.slot());
            ScreenSessions.closeOthers(level, payload.rackPos(), player);
        }
        rack.setActiveChannel(payload.slot());
        /*
         * A server that is off puts nothing on the glass: the channels stay up with its row marked, where the
         * monitor's own power button switches it on.
         */
        if (MonitorBlock.entryFor(rack, false) == MonitorBlock.Entry.NO_POWER) {
            MonitorBlock.openKvmChannels(player, rack, payload.monitorPos());
            return;
        }
        // With the channel set, the rack answers as that machine: start its session.
        MonitorBlock.openSelectedChannel(
                player, level, payload.monitorPos(), payload.rackPos());
    }

    /* The power button of a machine on the channel bar, which is the one on its faceplate in the rack. */
    private static void handleKvmPower(final KvmPowerPayload payload, final ServerPlayer player,
                                       final ServerLevel level) {
        if (!(Hosts.at(level, payload.rackPos()) instanceof ServerRackBlockEntity rack)
                || rack.computerSlots().size() > 1 && !rack.hasKvmSwitch()) {
            return;
        }
        if (rack.computerSlots().contains(payload.slot())) {
            Audio.at(level, rack.getBlockPos(), ComputingSounds.POWER_BUTTON);
            StartRefusal.tell(player, rack.startRefusal(payload.slot()));
            rack.toggleBayPower(payload.slot());
        }
        MonitorBlock.tellKvmChannels(player, rack, payload.monitorPos());
    }

    private static void handleMachinePower(final MachinePowerPayload payload, final ServerPlayer player,
                                           final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost computer)) {
            return;
        }
        if (computer instanceof ServerRackBlockEntity rack && !rack.isRunning()
                && player.containerMenu instanceof MonitorSessionMenu session
                && session.phase() == MonitorSessionMenu.Phase.KVM) {
            powerAtChannels(rack, payload.action(), player, level, session.screenAddress());
            return;
        }
        /*
         * The desktop closes either way. Shutting down and restarting then put the system's own goodbye in front
         * of the player who asked, since they sat at the desktop rather than at a monitor session the goodbye
         * would reach by itself: the machine goes dark when it ends, or tests itself again.
         */
        player.closeContainer();
        switch (payload.action()) {
            case MachinePowerPayload.ACTION_SHUTDOWN -> {
                computer.shutDown();
                showGoodbye(computer, player, level, payload);
            }
            case MachinePowerPayload.ACTION_RESTART, MachinePowerPayload.ACTION_RESTART_DOS -> {
                if (payload.action() == MachinePowerPayload.ACTION_RESTART_DOS && computer.console() != null) {
                    computer.console().askDosMode();
                }
                computer.restart();
                JscEvents.award(player, JscEvents.POWER_CYCLED);
                if (!showGoodbye(computer, player, level, payload)) {
                    // A system with nothing to show on its way down starts over at once.
                    MonitorBlock.openPost(player, level, payload.monitorPos(), payload.hostPos());
                }
            }
            case MachinePowerPayload.ACTION_STAND_BY -> {
                // Whoever else is at its desktop finds the screen dark too.
                for (final ServerPlayer other : List.copyOf(level.getServer().getPlayerList().getPlayers())) {
                    if (other.containerMenu instanceof DesktopMenu menu
                            && menu.hostAddress().equals(payload.hostPos())) {
                        other.closeContainer();
                    }
                }
                computer.standBy();
            }
            default -> {
                /*
                 * Logging off ends the session, its windows with it, and leaves the machine running; switching to
                 * another person leaves the windows too. The screen is already closed either way, and whoever sits
                 * at it next logs in again, through the greeter where the system has one.
                 */
                if (payload.action() == MachinePowerPayload.ACTION_LOG_OFF) {
                    SharedDesktops.set(computer, level, payload.hostPos(), List.of());
                }
                if (computer.console() != null) {
                    computer.console().setGreeted(false);
                    computer.setChanged();
                }
            }
        }
    }

    /*
     * The monitor's power strip at a KVM Switch's channels, with the server they show switched off: its power button
     * switches it on, and the channels stay up either way, its row saying how it stands.
     */
    private static void powerAtChannels(final ServerRackBlockEntity rack, final int action, final ServerPlayer player,
                                        final ServerLevel level, final IHostAddress monitor) {
        final int row = rack.shownRow();
        if (action == MachinePowerPayload.ACTION_SHUTDOWN && rack.computerSlots().contains(row)) {
            // The bay switch is the server's power button, pressed by the player.
            Audio.at(level, rack.getBlockPos(), ComputingSounds.POWER_BUTTON);
            StartRefusal.tell(player, rack.startRefusal(row));
            rack.setBayPower(row, true);
        }
        MonitorBlock.openKvmChannels(player, rack, monitor);
    }

    /* The system's goodbye on the player's monitor, when it has one to say; true when it did. */
    private static boolean showGoodbye(final IOsHost computer, final ServerPlayer player, final ServerLevel level,
                                       final MachinePowerPayload payload) {
        if (!computer.goingDown()) {
            return false;
        }
        MonitorBlock.openSystemDown(player, level, payload.monitorPos(), payload.hostPos(), computer);
        return true;
    }

    // A supercomputer node is a rack computer: it is renamed through the Server assembly like any other server.
    private static void handleRenamePc(final RenamePcPayload payload, final AbstractAssemblyComputerMenu menu,
                                       final ServerPlayer player, final ServerLevel level) {
        if (level.getBlockEntity(menu.computerPos()) instanceof IOsHost computer) {
            computer.setCustomName(payload.name());
        }
    }

    private static void handleRenameServer(final RenameServerPayload payload, final ServerAssemblyMenu menu,
                                           final ServerPlayer player, final ServerLevel level) {
        menu.setServerName(payload.name());
    }
}
