/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.SunRayBlockEntity;
import dev.jstech.computers.blockentity.WindowKills;
import dev.jstech.computers.client.MachineAt;
import dev.jstech.computers.client.SunRayWaitingScreen;
import dev.jstech.computers.client.monitor.MonitorPainter;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.ChimeApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.FramesAutopilot;
import dev.jstech.computers.client.os.Greeters;
import dev.jstech.computers.client.os.MachineReadingsView;
import dev.jstech.computers.client.os.SettingsApp;
import dev.jstech.computers.client.os.SystemMonitorApp;
import dev.jstech.computers.client.os.QuinceAboutApp;
import dev.jstech.computers.client.os.QuincePreferencesApp;
import dev.jstech.computers.client.os.QuinceSystemProfilerApp;
import dev.jstech.computers.client.os.TaskManagerApp;
import dev.jstech.computers.client.os.GlancePlusApp;
import dev.jstech.computers.client.os.BeaconApp;
import dev.jstech.computers.client.os.CourierTowerApp;
import dev.jstech.computers.client.os.FramerConfigApp;
import dev.jstech.computers.client.os.GnomeDisksApp;
import dev.jstech.computers.client.os.HarborerDesktopApp;
import dev.jstech.computers.client.os.HelmsmanDashboardApp;
import dev.jstech.computers.client.os.HyperDeckApp;
import dev.jstech.computers.client.os.IgnisUxApp;
import dev.jstech.computers.client.os.NetworkViews;
import dev.jstech.computers.client.os.YourPhoneApp;
import dev.jstech.computers.client.os.SmcSharesApp;
import dev.jstech.computers.client.os.SunRayAdminApp;
import dev.jstech.computers.client.os.VmTables;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.DesktopBalloonPayload;
import dev.jstech.computers.operation.payload.DesktopFilesPayload;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.EndProcessPayload;
import dev.jstech.computers.operation.payload.FaceListingPayload;
import dev.jstech.computers.operation.payload.RequestDesktopFilesPayload;
import dev.jstech.computers.operation.payload.RequestFaceListingPayload;
import dev.jstech.computers.operation.payload.MachineAtPayload;
import dev.jstech.computers.operation.payload.MachineReadingsPayload;
import dev.jstech.computers.operation.payload.RequestMachineReadingsPayload;
import dev.jstech.computers.operation.payload.RequestSettingsPayload;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.operation.payload.SetDesktopPrefsPayload;
import dev.jstech.computers.operation.payload.SetIconPositionPayload;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.TouchMonitorPayload;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.monitor.IScreen;
import dev.jstech.computers.os.GreeterSessions;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.SharedWindows;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.autopilot.Autopilot;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.boot.NetworkAddresses;
import dev.jstech.computers.os.proc.ProcessActions;
import dev.jstech.computers.os.cluster.Serviceward;
import dev.jstech.computers.os.beacon.Beacon;
import dev.jstech.computers.os.courier.Courier;
import dev.jstech.computers.os.framer.Framer;
import dev.jstech.computers.os.framer.FramerPrograms;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.harbor.HarborImages;
import dev.jstech.computers.os.helm.HelmClock;
import dev.jstech.computers.os.helm.HelmPlan;
import dev.jstech.computers.os.helm.Helmsman;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.os.sunray.SunRayRegistry;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.computers.machine.MachineConfigService;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableBattery;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.remote.RemoteLocks;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.VirtualOps;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliVirtual;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The desktop's payloads: its files and icons, its preferences and settings, and the windows it leaves open. What
 * a desktop is handed when it opens is put together by {@link DesktopListings}, and what the Settings windows read
 * by {@link SettingsSnapshots}.
 */
@TextHolder
public final class DesktopPayloads {

    /* What OverView says of a node, and below what free space a disk raises a warning. */
    private static final TextKey NODE_DOWN = TextKey.of("jsc.overview.node_down",
            "Node down: no answer on the backbone");
    private static final TextKey NODE_UP = TextKey.of("jsc.overview.node_up", "Node up");
    private static final TextKey PACKAGE_MOVED = TextKey.of("jsc.overview.package_moved",
            "Package %s moved here from %s");
    private static final TextKey DISK_LOW = TextKey.of("jsc.overview.disk_low", "System disk almost full: %s MB free");
    /* What a computer that cannot be powerwashed as it stands says in the corner of its desktop. */
    private static final TextKey POWERWASH = TextKey.of("jsc.powerwash.title", "Powerwash");
    private static final TextKey POWERWASH_REFUSED = TextKey.of("jsc.powerwash.refused",
            "This computer cannot be reset from here.");
    private static final int LOW_DISK_MB = 512;
    /* The most items a HyperDeck catalog reads of the network. */
    private static final int HYPERDECK_ITEMS = 64;
    /* How much of a smart card's id the Sun Ray windows show, and name a session by. */
    private static final int SHORT_CARD = 8;
    /* Harborer Desktop's verbs by the word its buttons send, and the lines of a log it shows. */
    private static final Map<String, ICliVirtual.HarborVerb> HARBOR_VERBS = Map.of(
            "stop", ICliVirtual.HarborVerb.STOP, "start", ICliVirtual.HarborVerb.START,
            "rm", ICliVirtual.HarborVerb.REMOVE, "run", ICliVirtual.HarborVerb.RUN);
    private static final int HARBOR_LOG_LINES = 8;

    private DesktopPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        // Which machine stands at an address, said before a screen of it opens: a rack's may be another server now.
        registrar.playToClient(MachineAtPayload.TYPE, MachineAtPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> MachineAt.accept(payload)));
        registrar.playBidirectional(DesktopWindowsPayload.TYPE, DesktopWindowsPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread(DesktopPayloads::handleDesktopWindowsOnClient),
                        ComputerAccess.guarded(DesktopWindowsPayload.TYPE,
                                ComputerAccess.machineOrClosingDesktop(DesktopWindowsPayload::host),
                                DesktopPayloads::handleDesktopWindowsOnServer)));
        ComputerAccess.accept(registrar, RequestDesktopFilesPayload.TYPE, RequestDesktopFilesPayload.STREAM_CODEC,
                ComputerAccess.machine(RequestDesktopFilesPayload::hostPos), DesktopPayloads::handleRequestDesktopFiles);
        registrar.playToClient(DesktopFilesPayload.TYPE, DesktopFilesPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(DesktopPayloads::handleDesktopFiles));
        // A face in the world asks for what its desktop holds; anybody near enough to see the face may.
        ComputerAccess.accept(registrar, RequestFaceListingPayload.TYPE, RequestFaceListingPayload.STREAM_CODEC,
                ComputerAccess.inSightOf(RequestFaceListingPayload::monitor, ComputerAccess.GLASS_REACH),
                DesktopPayloads::handleRequestFaceListing);
        registrar.playToClient(FaceListingPayload.TYPE, FaceListingPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(DesktopPayloads::handleFaceListing));
        // A touch on a touch monitor's glass, from a player near enough to reach it, sits them down at it there.
        ComputerAccess.accept(registrar, TouchMonitorPayload.TYPE, TouchMonitorPayload.STREAM_CODEC,
                ComputerAccess.inSightOf(TouchMonitorPayload::monitor, TouchMonitorPayload.REACH),
                (payload, player, level) -> MonitorBlock.touched(player, level, payload.monitor()));
        ComputerAccess.accept(registrar, SetDesktopPrefsPayload.TYPE, SetDesktopPrefsPayload.STREAM_CODEC,
                ComputerAccess.machine(SetDesktopPrefsPayload::hostPos), DesktopPayloads::handleSetDesktopPrefs);
        // Reading the settings or the machine's readings only reads what a window shows: a face in sight may ask.
        ComputerAccess.accept(registrar, RequestSettingsPayload.TYPE, RequestSettingsPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestSettingsPayload::hostPos), DesktopPayloads::handleRequestSettings);
        ComputerAccess.accept(registrar, SetSettingPayload.TYPE, SetSettingPayload.STREAM_CODEC,
                ComputerAccess.machine(SetSettingPayload::hostPos), DesktopPayloads::handleSetSetting);
        // ChromoOS's Powerwash, from its page of Settings.
        ComputerAccess.accept(registrar, PowerwashPayload.TYPE, PowerwashPayload.STREAM_CODEC,
                ComputerAccess.machine(PowerwashPayload::hostPos), DesktopPayloads::handlePowerwash);
        // Frames 12's Autopilot: a request from the machine's own desktop, and what it answered.
        ComputerAccess.accept(registrar, AskAutopilotPayload.TYPE, AskAutopilotPayload.STREAM_CODEC,
                ComputerAccess.machine(AskAutopilotPayload::hostPos), DesktopPayloads::handleAskAutopilot);
        registrar.playToClient(AutopilotReplyPayload.TYPE, AutopilotReplyPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(DesktopPayloads::handleAutopilotReply));
        // A Linux greeter: what it offers, as the desktop opens, and the session logged into through it.
        registrar.playToClient(GreeterPayload.TYPE, GreeterPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(DesktopPayloads::handleGreeter));
        ComputerAccess.accept(registrar, GreeterLoginPayload.TYPE, GreeterLoginPayload.STREAM_CODEC,
                ComputerAccess.machine(GreeterLoginPayload::hostPos), DesktopPayloads::handleGreeterLogin);
        // A task manager's pages of processes, worked out only while it asks, and its commands on one.
        ComputerAccess.accept(registrar, RequestProcessTablePayload.TYPE, RequestProcessTablePayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestProcessTablePayload::hostPos),
                DesktopPayloads::handleRequestProcessTable);
        ComputerAccess.accept(registrar, ProcessCommandPayload.TYPE, ProcessCommandPayload.STREAM_CODEC,
                ComputerAccess.machine(ProcessCommandPayload::hostPos), DesktopPayloads::handleProcessCommand);
        registrar.playToClient(ProcessTablePayload.TYPE, ProcessTablePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(DesktopPayloads::handleProcessTable));
        // The Solaris Management Console's shares: asked by the window, answered by the machine.
        registrar.playBidirectional(NfsSharesPayload.TYPE, NfsSharesPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread(DesktopPayloads::handleNfsSharesOnClient),
                        ComputerAccess.guarded(NfsSharesPayload.TYPE,
                                ComputerAccess.machineOrFace(NfsSharesPayload::hostPos),
                                DesktopPayloads::handleNfsSharesOnServer)));
        // The Sun Ray administration: asked by the window, answered by the server.
        registrar.playBidirectional(SunRayAdminPayload.TYPE, SunRayAdminPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> SunRayAdminApp.accept(payload)),
                        ComputerAccess.guarded(SunRayAdminPayload.TYPE,
                                ComputerAccess.machineOrFaceWhen(SunRayAdminPayload::hostPos,
                                        payload -> payload.action().isEmpty()),
                                DesktopPayloads::handleSunRayAdminOnServer)));
        // OverView's map and Serviceward's cluster: the network's nodes, asked and answered.
        registrar.playBidirectional(NetworkViewPayload.TYPE, NetworkViewPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> NetworkViews.accept(payload)),
                        ComputerAccess.guarded(NetworkViewPayload.TYPE,
                                ComputerAccess.machineOrFace(NetworkViewPayload::hostPos),
                                DesktopPayloads::handleNetworkViewOnServer)));
        // Droidix for PCs' Your Phone: the player's Droidix phones, asked and answered.
        registrar.playBidirectional(YourPhonePayload.TYPE, YourPhonePayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> YourPhoneApp.accept(payload)),
                        ComputerAccess.guarded(YourPhonePayload.TYPE,
                                ComputerAccess.machineOrFace(YourPhonePayload::hostPos),
                                DesktopPayloads::handleYourPhoneOnServer)));
        // Harborer Desktop: the machine's containers, changed and shown.
        registrar.playBidirectional(HarborPayload.TYPE, HarborPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> HarborerDesktopApp.accept(payload)),
                        ComputerAccess.guarded(HarborPayload.TYPE, ComputerAccess.machineOrFaceWhen(
                                HarborPayload::hostPos, payload -> payload.action().isEmpty()),
                                DesktopPayloads::handleHarborOnServer)));
        // The Helmsman Dashboard: its control plane's cluster.
        registrar.playBidirectional(HelmViewPayload.TYPE, HelmViewPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> HelmsmanDashboardApp.accept(payload)),
                        ComputerAccess.guarded(HelmViewPayload.TYPE,
                                ComputerAccess.machineOrFace(HelmViewPayload::hostPos),
                                DesktopPayloads::handleHelmViewOnServer)));
        // Framer's configuration: the Frames programs a Linux machine runs and the Frames each sees.
        registrar.playBidirectional(FramerPayload.TYPE, FramerPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> FramerConfigApp.accept(payload)),
                        ComputerAccess.guarded(FramerPayload.TYPE, ComputerAccess.machineOrFaceWhen(
                                FramerPayload::hostPos, payload -> !payload.save()),
                                DesktopPayloads::handleFramerOnServer)));
        // Disks and the md arrays: shown, and stopped.
        registrar.playBidirectional(MdPayload.TYPE, MdPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> GnomeDisksApp.acceptArrays(payload)),
                        ComputerAccess.guarded(MdPayload.TYPE, ComputerAccess.machineOrFaceWhen(MdPayload::hostPos,
                                payload -> payload.action().isEmpty()), DesktopPayloads::handleMdOnServer)));
        // Courier Tower: the jobs run from this machine, and a job run again.
        registrar.playBidirectional(TowerPayload.TYPE, TowerPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> CourierTowerApp.accept(payload)),
                        ComputerAccess.guarded(TowerPayload.TYPE, ComputerAccess.machineOrFaceWhen(
                                TowerPayload::hostPos, payload -> payload.action().isEmpty()),
                                DesktopPayloads::handleTowerOnServer)));
        // Beacon's dashboard: the network scraped.
        registrar.playBidirectional(BeaconPayload.TYPE, BeaconPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> BeaconApp.accept(payload)),
                        ComputerAccess.guarded(BeaconPayload.TYPE, ComputerAccess.machineOrFace(BeaconPayload::hostPos),
                                DesktopPayloads::handleBeaconOnServer)));
        // HyperDeck's stacks: the network's stock and the crafts a script asks.
        registrar.playBidirectional(HyperDeckPayload.TYPE, HyperDeckPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> HyperDeckApp.accept(payload)),
                        ComputerAccess.guarded(HyperDeckPayload.TYPE,
                                ComputerAccess.machineOrFaceWhen(HyperDeckPayload::hostPos,
                                        payload -> !payload.action().startsWith("craft:")),
                                DesktopPayloads::handleHyperDeckOnServer)));
        // Ignis-UX's window: an install server's clients, asked and answered.
        registrar.playBidirectional(NetInstallPayload.TYPE, NetInstallPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread((payload, player) -> IgnisUxApp.accept(payload)),
                        ComputerAccess.guarded(NetInstallPayload.TYPE,
                                ComputerAccess.machineOrFace(NetInstallPayload::hostPos),
                                DesktopPayloads::handleNetInstallOnServer)));
        // A Sun Ray unit used with no card in it shows its waiting screen.
        registrar.playToClient(SunRayWaitingPayload.TYPE, SunRayWaitingPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> SunRayWaitingScreen.open(payload)));
        // The virtual machine managers: a verb or a read, and the table back.
        ComputerAccess.accept(registrar, VmCommandPayload.TYPE, VmCommandPayload.STREAM_CODEC,
                ComputerAccess.machineOrFaceWhen(VmCommandPayload::hostPos, payload -> payload.verb().isEmpty()),
                DesktopPayloads::handleVmCommand);
        registrar.playToClient(VmTablePayload.TYPE, VmTablePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(DesktopPayloads::handleVmTable));
        ComputerAccess.accept(registrar, EndProcessPayload.TYPE, EndProcessPayload.STREAM_CODEC,
                ComputerAccess.machine(EndProcessPayload::hostPos), DesktopPayloads::handleEndProcess);
        registrar.playToClient(SettingsSnapshotPayload.TYPE, SettingsSnapshotPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(DesktopPayloads::handleSettingsSnapshot));
        // A machine's power and temperature over a period, for its system monitors' graphs.
        ComputerAccess.accept(registrar, RequestMachineReadingsPayload.TYPE, RequestMachineReadingsPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestMachineReadingsPayload::hostPos),
                DesktopPayloads::handleRequestReadings);
        registrar.playToClient(MachineReadingsPayload.TYPE, MachineReadingsPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> MachineReadingsView.accept(payload)));
        ComputerAccess.accept(registrar, SetIconPositionPayload.TYPE, SetIconPositionPayload.STREAM_CODEC,
                ComputerAccess.machine(SetIconPositionPayload::hostPos), DesktopPayloads::handleSetIconPosition);
        // A notice the machine raises from the corner of its own desktop, which takes nothing over.
        registrar.playToClient(DesktopBalloonPayload.TYPE, DesktopBalloonPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) ->
                        ActiveDesktop.raise(payload.hostPos(), GameText.resolve(payload.title()),
                                GameText.resolve(payload.body()), payload.opens(), payload.batteryPercent(),
                                payload.batteryMinutes(), GameText.resolve(payload.from()),
                                GameText.resolve(payload.action()))));
    }

    private static void handleRequestDesktopFiles(final RequestDesktopFilesPayload payload, final ServerPlayer player,
                                                  final ServerLevel level) {
        final IOsHost shown = Hosts.at(level, payload.hostPos()) instanceof IOsHost machine ? machine : null;
        /*
         * The machine's open windows travel with the desktop listing, so the desktop that is opening
         * restores them from the machine and not from a cache in this client.
         */
        PacketDistributor.sendToPlayer(player, DesktopWindowsPayload.of(payload.hostPos(),
                shown == null ? List.of() : shown.openWindows(), shown == null ? 0 : shown.desktopWorkspace()));
        final IComputerTerminalHost terminal =
                Hosts.at(level, payload.hostPos()) instanceof IComputerTerminalHost host ? host : null;
        sendListing(player, payload.hostPos(), shown, terminal);
        // A desktop opening at a monitor an RDP session holds comes up behind Frames' lock screen.
        RemoteLocks.tell(player, payload.hostPos());
    }

    /*
     * The desktop listing of the machine at {@code host} to {@code player}, carrying its machine when it is for a
     * remote session's desktop in a window (computers/docs/design/programs.md), which the desktop around it must not
     * take for its own.
     */
    private static void sendListing(final ServerPlayer player, final IHostAddress host, @Nullable final IOsHost shown,
                                    @Nullable final IComputerTerminalHost terminal) {
        final DesktopFilesPayload listing = DesktopListings.of(shown, terminal);
        if (RemoteSessions.windowedTo(player, host)) {
            PacketDistributor.sendToPlayer(player, new RemotePayload.Listing(host, listing));
        } else {
            PacketDistributor.sendToPlayer(player, listing);
        }
    }

    /*
     * The listing of the desktop a monitor's face shows: the machine the monitor shows, running, as the face's own
     * description finds it. Only reads, like the description, besides forgetting where a deleted file's icon stood.
     */
    private static void handleRequestFaceListing(final RequestFaceListingPayload payload, final ServerPlayer player,
                                                 final ServerLevel level) {
        if (!(Loaded.blockEntity(level, payload.monitor()) instanceof IScreen monitor) || !monitor.lit()) {
            return;
        }
        final IHostAddress owner = monitor.shownMachine();
        if (owner == null || !(Hosts.loaded(level, owner) instanceof IOsHost shown) || !shown.isRunning()) {
            return;
        }
        final IComputerTerminalHost terminal = shown instanceof IComputerTerminalHost host ? host : null;
        MachineAtPayload.tell(player, owner);
        PacketDistributor.sendToPlayer(player,
                new FaceListingPayload(payload.monitor(), DesktopListings.of(shown, terminal)));
        RemoteLocks.tell(player, owner);
    }

    private static void handleFaceListing(final FaceListingPayload payload, final Player player) {
        MonitorPainter.takeListing(payload.monitor(), payload.listing());
    }

    private static void handleSetDesktopPrefs(final SetDesktopPrefsPayload payload, final ServerPlayer player,
                                              final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer && computer.console() != null) {
            computer.console().desktop().setWallpaper(payload.wallpaper());
            computer.setCustomName(payload.computerName());
            computer.setChanged();
        }
    }

    private static void handleRequestSettings(final RequestSettingsPayload payload, final ServerPlayer player,
                                              final ServerLevel level) {
        // A rack that shows no one server, its only one pulled out under an open desktop, has no settings to send.
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer && computer.console() != null) {
            PacketDistributor.sendToPlayer(player, SettingsSnapshots.of(computer, payload.hostPos()));
        }
    }

    private static void handleRequestReadings(final RequestMachineReadingsPayload payload, final ServerPlayer player,
                                              final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity computer) {
            PacketDistributor.sendToPlayer(player, computer.readingsOver(payload.hours()));
        }
    }

    private static void handleEndProcess(final EndProcessPayload payload, final ServerPlayer player,
                                         final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos())
                instanceof AbstractComputerBlockEntity computer
                && computer.programs().stop(payload.id())) {
            JscEvents.award(player, JscEvents.TASK_ENDED);
            computer.setChanged();
            PacketDistributor.sendToPlayer(player, SettingsSnapshots.of((IOsHost) computer, payload.hostPos()));
        }
    }

    private static void handleSetSetting(final SetSettingPayload payload, final ServerPlayer player,
                                         final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer && computer.console() != null
                && computer instanceof IComputerTerminalHost host) {
            /*
             * Route through the same setConfig the MC-DOS 'config' command uses, so both front-ends
             * clamp and persist identically.
             */
            new ServerCliComputer(host, level)
                    .setConfig(payload.key(), payload.value());
            PacketDistributor.sendToPlayer(player, SettingsSnapshots.of(computer, payload.hostPos()));
        }
    }

    /*
     * The system laid down as new, and the machine started over into it. One that may not, a live session or an install
     * under way, says so on its desktop rather than doing nothing.
     */
    private static void handlePowerwash(final PowerwashPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) || !machine.isRunning()) {
            return;
        }
        if (machine.powerwash()) {
            machine.restart();
            return;
        }
        PacketDistributor.sendToPlayer(player, new DesktopBalloonPayload(payload.hostPos(), POWERWASH.text(),
                POWERWASH_REFUSED.text(), ""));
    }

    private static void handleAskAutopilot(final AskAutopilotPayload payload, final ServerPlayer player,
                                           final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) || machine.console() == null
                || !(machine instanceof IComputerTerminalHost terminal)) {
            return;
        }
        // The empty request a desktop opens with asks only whether Autopilot runs here, and does nothing.
        final boolean asking = !payload.request().isBlank();
        final Autopilot.Reply reply = asking
                ? Autopilot.ask(machine, terminal, level, payload.request(), payload.confirmed())
                : new Autopilot.Reply(List.of(), List.of(), false, "");
        PacketDistributor.sendToPlayer(player, AutopilotReplyPayload.of(payload.hostPos(), payload.request(), reply,
                Autopilot.runsOn(machine), Autopilot.tops(machine)));
        // What it changed reaches the desktop: the settings it switched, and the files it moved once told yes.
        if (asking) {
            PacketDistributor.sendToPlayer(player, SettingsSnapshots.of(machine, payload.hostPos()));
        }
        if (asking && payload.confirmed()) {
            sendListing(player, payload.hostPos(), machine, terminal);
        }
    }

    private static void handleAutopilotReply(final AutopilotReplyPayload payload, final Player player) {
        FramesAutopilot.accept(payload);
    }

    private static void handleGreeter(final GreeterPayload payload, final Player player) {
        Greeters.accept(payload);
    }

    private static void handleProcessTable(final ProcessTablePayload payload, final Player player) {
        TaskManagerApp.acceptProcesses(payload);
        ChimeApp.acceptProcesses(payload);
        GlancePlusApp.acceptProcesses(payload);
    }

    private static void handleVmTable(final VmTablePayload payload, final Player player) {
        VmTables.accept(payload);
    }

    /*
     * The asking machine's network as OverView and Serviceward show it: each machine with how it stands (down, its
     * disk nearly full, a cluster's package moved onto it, or up), and the cluster's packages where it defines one.
     */
    private static void handleNetworkViewOnServer(final NetworkViewPayload payload, final ServerPlayer player,
                                                  final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)
                || !(machine instanceof IComputerTerminalHost terminal)) {
            return;
        }
        final Serviceward.View cluster = Serviceward.view(level, machine);
        final List<NetworkViewPayload.Node> nodes = new ArrayList<>();
        new RemoteComputerService(terminal, level).computers().forEach((name, found) -> found.osHost().ifPresent(
                node -> nodes.add(nodeOf(name, node, found.block() instanceof MainframeBlockEntity, cluster))));
        final List<NetworkViewPayload.Package> packages = new ArrayList<>();
        for (final Serviceward.Package pkg : cluster.packages()) {
            packages.add(new NetworkViewPayload.Package(pkg.service(), pkg.on(), pkg.first()));
        }
        PacketDistributor.sendToPlayer(player, new NetworkViewPayload(payload.hostPos(), false,
                cluster.name().isEmpty() ? terminal.hostname() : cluster.name(), nodes, packages, nodes.size()));
    }

    /* How one machine stands, as OverView colours it, and what its alarm says. */
    private static NetworkViewPayload.Node nodeOf(final String name, final IOsHost node, final boolean core,
                                                  final Serviceward.View cluster) {
        if (!node.isRunning()) {
            return new NetworkViewPayload.Node(name, core, NetworkViewPayload.Status.CRITICAL,
                    GameText.resolve(NODE_DOWN));
        }
        for (final Serviceward.Package pkg : cluster.packages()) {
            if (pkg.moved() && pkg.on().equals(name)) {
                return new NetworkViewPayload.Node(name, core, NetworkViewPayload.Status.MAJOR,
                        GameText.resolve(PACKAGE_MOVED.with(pkg.service(), pkg.first())));
            }
        }
        if (node.installedOs() != null && node.systemDiskFreeMb() < LOW_DISK_MB) {
            return new NetworkViewPayload.Node(name, core, NetworkViewPayload.Status.WARNING,
                    GameText.resolve(DISK_LOW.with(node.systemDiskFreeMb())));
        }
        return new NetworkViewPayload.Node(name, core, NetworkViewPayload.Status.NORMAL, GameText.resolve(NODE_UP));
    }

    /*
     * A HyperDeck stack's ask: a craft first when it asks one, through the computer's own shell as the craft command
     * would, then the network's stock, which the stack's cards and its scripts read.
     */
    private static void handleHyperDeckOnServer(final HyperDeckPayload payload, final ServerPlayer player,
                                                final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IComputerTerminalHost terminal)) {
            return;
        }
        final ServerCliComputer computer = new ServerCliComputer(terminal, level);
        String said = "";
        if (payload.action().startsWith("craft:")) {
            final String[] parts = payload.action().split(":", 3);
            long count = 0L;
            try {
                count = parts.length == 3 ? Long.parseLong(parts[1]) : 0L;
            } catch (final NumberFormatException e) {
                count = 0L;
            }
            if (count > 0L) {
                said = GameText.resolve(computer.craft(parts[2], count, "HyperDeck").message());
            }
        }
        final List<HyperDeckPayload.Item> items = new ArrayList<>();
        for (final ICliComputer.StoredItem stored : computer.query(null, "", HYPERDECK_ITEMS)) {
            items.add(new HyperDeckPayload.Item(GameText.resolve(stored.name()), stored.quantity(), stored.id()));
        }
        PacketDistributor.sendToPlayer(player, new HyperDeckPayload(payload.hostPos(), false, "", items, said));
    }

    /*
     * Harborer Desktop's ask: the change first, through the same table the command line asks, then the containers
     * with their shares and holdings, the images pulled and the chosen one's log.
     */
    private static void handleHarborOnServer(final HarborPayload payload, final ServerPlayer player,
                                             final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)) {
            return;
        }
        final long now = level.getGameTime();
        String said = "";
        final int colon = payload.action().indexOf(':');
        if (colon > 0) {
            final ICliVirtual.HarborVerb verb = HARBOR_VERBS.get(payload.action().substring(0, colon));
            if (verb != null) {
                // A run from the Registry names its image, and the engine names the container; the rest a container.
                final String what = payload.action().substring(colon + 1);
                final boolean run = verb == ICliVirtual.HarborVerb.RUN;
                final Harbor.Result result = VirtualOps.HARBOR.get(verb).apply(machine,
                        new VirtualOps.HarborAsk(run ? "" : what, run ? what : "", 0, "", now));
                said = GameText.resolve(result.message());
            }
        }
        final List<HarborPayload.Row> rows = new ArrayList<>();
        final Set<String> pulled = new LinkedHashSet<>();
        List<String> logs = List.of();
        for (final Container c : Harbor.containers(machine)) {
            final HarborImages.Image image = HarborImages.find(c.image()).orElse(null);
            final int permille = c.running() && image != null ? image.cpuPermille() : 0;
            final int tenths = c.running() ? Math.max(1, permille + (int) Math.floorMod(now / 20L + c.name().hashCode(),
                    7L) - 3) : 0;
            rows.add(new HarborPayload.Row(c.name(), c.image(), c.running(), c.exitCode(), c.ports(), tenths,
                    Harbor.heldMb(c), c.memoryMb()));
            pulled.add(c.image());
            if (image != null && c.name().equals(payload.selected())) {
                logs = image.logLines(c.name(), c.running() ? (now - c.since()) / 20L : 0L,
                        Harbor.containers(machine).size(), HARBOR_LOG_LINES);
            }
        }
        final List<HarborPayload.ImageRow> images = new ArrayList<>();
        for (final String ref : pulled) {
            HarborImages.find(ref).ifPresent(i -> images.add(new HarborPayload.ImageRow(i.ref(), i.sizeMb(),
                    i.madeDays())));
        }
        machine.setChanged();
        PacketDistributor.sendToPlayer(player, new HarborPayload(payload.hostPos(), false, "", payload.selected(), rows,
                images, machine.ramTotalMb(), logs, said));
    }

    /*
     * Courier Tower's ask: a job run again when asked, its playbook and inventory read again from the machine's files
     * as the command would, then the jobs and the last output.
     */
    private static void handleTowerOnServer(final TowerPayload payload, final ServerPlayer player,
                                            final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)) {
            return;
        }
        if (payload.action().startsWith("launch:") && machine instanceof IComputerTerminalHost terminal) {
            final String number = payload.action().substring(7);
            for (final Courier.Job job : Courier.jobs(machine)) {
                if (String.valueOf(job.number()).equals(number)) {
                    final ServerCliComputer computer = new ServerCliComputer(terminal, level);
                    final ICliComputer.FsResult book = computer.readFile(job.playbook());
                    final ICliComputer.FsResult machines = computer.readFile(job.inventory());
                    if (book.ok() && machines.ok()) {
                        Courier.run(level, machine, terminal, job.playbook(), GameText.resolve(book.message()),
                                job.inventory(), GameText.resolve(machines.message()));
                    }
                    break;
                }
            }
        }
        final List<TowerPayload.Job> jobs = new ArrayList<>();
        for (final Courier.Job job : Courier.jobs(machine)) {
            final List<TowerPayload.Host> hosts = new ArrayList<>();
            for (final Courier.HostResult r : job.hosts()) {
                hosts.add(new TowerPayload.Host(r.host(), r.unreachable() ? "unreachable" : r.failed() > 0 ? "failed"
                        : r.changed() > 0 ? "changed" : "ok"));
            }
            jobs.add(new TowerPayload.Job(job.number(), job.template(), job.playbook(), job.inventory(),
                    HelmClock.clock(job.startedAt()), job.seconds(), job.failed(), hosts));
        }
        final List<TowerPayload.Line> output = new ArrayList<>();
        for (final Courier.Line line : Courier.lastOutput(machine)) {
            output.add(new TowerPayload.Line(line.kind().id(), line.text()));
        }
        PacketDistributor.sendToPlayer(player, new TowerPayload(payload.hostPos(), false, "", jobs, output));
    }

    /* Beacon's ask: the network scraped from the machine it runs on. */
    private static void handleBeaconOnServer(final BeaconPayload payload, final ServerPlayer player,
                                             final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)
                || !(machine instanceof IComputerTerminalHost terminal)) {
            return;
        }
        final Beacon.Snapshot s = Beacon.scrape(level, machine, terminal);
        final List<BeaconPayload.Machine> machines = new ArrayList<>();
        for (final Beacon.MachineRow m : s.machines()) {
            machines.add(new BeaconPayload.Machine(m.name(), m.up(), m.warn(), m.cpuPercent()));
        }
        final List<BeaconPayload.Alert> alerts = new ArrayList<>();
        for (final Beacon.Alert a : s.alerts()) {
            alerts.add(new BeaconPayload.Alert(a.machine(), a.down(), a.celsius()));
        }
        PacketDistributor.sendToPlayer(player, new BeaconPayload(payload.hostPos(), false, s.up(), s.total(),
                s.itemsStored(), s.watts(), machines, alerts, s.storageUsedMb(), s.storageTotalMb(), s.inKbps(),
                s.outKbps()));
    }

    /* Disks' ask about the md arrays: an array stopped when asked, then each as it stands. */
    private static void handleMdOnServer(final MdPayload payload, final ServerPlayer player, final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)) {
            return;
        }
        if (payload.action().startsWith("stop:")) {
            MdArrays.stop(machine, payload.action().substring(5));
        }
        final List<MdPayload.Array> arrays = new ArrayList<>();
        for (final MdArrays.View view : MdArrays.views(machine, level.getGameTime())) {
            final List<MdPayload.Member> members = new ArrayList<>();
            for (final MdArrays.MemberView m : view.members()) {
                members.add(new MdPayload.Member(m.device(), m.model(), m.sizeMb(), m.status()));
            }
            arrays.add(new MdPayload.Array(view.name(), view.sizeMb(), view.state().id(),
                    view.progress(), view.minutesLeft(), members));
        }
        PacketDistributor.sendToPlayer(player, new MdPayload(payload.hostPos(), false, "", arrays));
    }

    /*
     * Framer's ask: the programs it set kept when it sends them, then what the machine keeps sent back, and which
     * Frames programs are on it for Framer to run.
     */
    private static void handleFramerOnServer(final FramerPayload payload, final ServerPlayer player,
                                             final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)
                || machine.console() == null) {
            return;
        }
        final ComputerSettings settings = machine.console().settings();
        if (payload.save()) {
            // Read and written again, so only programs and Frames the configuration knows are kept.
            settings.setLines(FramerPrograms.KEY, FramerPrograms.write(FramerPrograms.read(payload.lines())));
            machine.setChanged();
        }
        PacketDistributor.sendToPlayer(player, new FramerPayload(payload.hostPos(), false, false,
                settings.lines(FramerPrograms.KEY), Framer.runsOn(machine)));
    }

    /* The Helmsman Dashboard's ask: the cluster its control plane keeps, its events at their time of day. */
    private static void handleHelmViewOnServer(final HelmViewPayload payload, final ServerPlayer player,
                                               final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)) {
            return;
        }
        final Helmsman.View view = Helmsman.view(level, machine);
        final long now = level.getGameTime();
        final List<HelmViewPayload.Node> nodes = new ArrayList<>();
        for (final Helmsman.NodeRow n : view.nodes()) {
            nodes.add(new HelmViewPayload.Node(n.name(), n.ready(), n.controlPlane(), n.cpuPercent(), n.memPercent(),
                    n.silentSince() < 0 ? 0 : (int) ((now - n.silentSince()) / 1_200L)));
        }
        final List<HelmViewPayload.Deployment> deployments = new ArrayList<>();
        for (final HelmPlan.Deployment d : view.deployments()) {
            final int ready = (int) view.pods().stream().filter(p -> p.deployment().equals(d.name()) && p.ready())
                    .count();
            deployments.add(new HelmViewPayload.Deployment(d.name(), d.image(), d.replicas(), ready,
                    HelmClock.age(d.createdAt(), now)));
        }
        final List<HelmViewPayload.Pod> pods = new ArrayList<>();
        for (final HelmPlan.Pod p : view.pods()) {
            pods.add(new HelmViewPayload.Pod(p.name(), p.deployment(), p.node(), p.movedFrom(), p.ready()));
        }
        final List<HelmViewPayload.Event> events = new ArrayList<>();
        for (final Helmsman.Event e : view.events()) {
            events.add(new HelmViewPayload.Event(HelmClock.clock(e.at()), e.kind().id(), e.words()));
        }
        PacketDistributor.sendToPlayer(player, new HelmViewPayload(payload.hostPos(), false, nodes, deployments, pods,
                events, view.cpuPercent()));
    }

    /* The Droidix phones the asking player carries: each its name, battery and whether it is on a network. */
    private static void handleYourPhoneOnServer(final YourPhonePayload payload, final ServerPlayer player,
                                                final ServerLevel level) {
        if (!payload.ask()) {
            return;
        }
        final List<YourPhonePayload.Phone> phones = new ArrayList<>();
        for (final ItemStack stack : player.getInventory().items) {
            if (!(stack.getItem() instanceof PortableItem portable)
                    || portable.model().system().family() != MobileFamily.DROIDIX) {
                continue;
            }
            final int stored = stack.getOrDefault(ComputingComponents.PORTABLE_BATTERY.get(), 0);
            final UUID device = stack.get(ComputingComponents.PORTABLE_ID.get());
            phones.add(new YourPhonePayload.Phone(stack.getHoverName().getString(),
                    PortableBattery.percent(stored, PortableBattery.capacity(portable.model())),
                    device != null && PortableLinks.of(level, device) != null));
        }
        PacketDistributor.sendToPlayer(player, new YourPhonePayload(payload.hostPos(), false, phones));
    }

    /* An install server's clients: each found on its network by name, with how far its install has got. */
    private static void handleNetInstallOnServer(final NetInstallPayload payload, final ServerPlayer player,
                                                 final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)
                || machine.console() == null || !(machine instanceof IComputerTerminalHost terminal)) {
            return;
        }
        final String served = machine.console().settings().jumpStartSystem();
        final OsDef system = served.isEmpty() ? null : OsRegistry.getOs(ResourceLocation.tryParse(served));
        final Map<String, NetworkHosts.Host> network = new RemoteComputerService(terminal, level).computers();
        final List<NetInstallPayload.Client> clients = new ArrayList<>();
        for (final String name : machine.console().settings().jumpStartClients()) {
            // Named by an earlier version as it was typed, a client is still the machine of that hostname.
            final NetworkHosts.Host found = network.get(Hostnames.normalize(name));
            clients.add(clientState(name, found == null ? null : found.osHost().orElse(null), system));
        }
        PacketDistributor.sendToPlayer(player, new NetInstallPayload(payload.hostPos(), false,
                system == null ? "" : system.displayName(), clients));
    }

    /* How far a client of an install server has got: waiting, booting, copying, or done with the system. */
    private static NetInstallPayload.Client clientState(final String name, @Nullable final IOsHost client,
                                                        @Nullable final OsDef system) {
        if (client == null) {
            return new NetInstallPayload.Client(name, NetInstallPayload.Stage.WAITING, 0);
        }
        final OsInstallJob job = client.installing();
        if (job != null && job.ticksTotal() > 0) {
            final int done = 100 - job.ticksLeft() * 100 / job.ticksTotal();
            return new NetInstallPayload.Client(name, NetInstallPayload.Stage.INSTALLING, Math.max(0, done));
        }
        if (system != null && client.installedOs() != null && client.installedOs().id().equals(system.id())) {
            return new NetInstallPayload.Client(name, NetInstallPayload.Stage.DONE, 100);
        }
        return new NetInstallPayload.Client(name, client.isRunning() ? NetInstallPayload.Stage.BOOTING
                : NetInstallPayload.Stage.WAITING, client.isRunning() ? 5 : 0);
    }

    /* Does what the Sun Ray administration asks, then answers with the server's units and sessions. */
    private static void handleSunRayAdminOnServer(final SunRayAdminPayload payload, final ServerPlayer player,
                                                  final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)
                || machine.console() == null) {
            return;
        }
        final SunRayRegistry registry = machine.console().sunRays();
        // A session is named by its card's short id, as the window shows it: one card, and never every session.
        final String card = payload.action().startsWith("end:") ? payload.action().substring(4) : "";
        if (card.length() == SHORT_CARD) {
            SunRayRegistry.Session ended = null;
            for (final SunRayRegistry.Session session : registry.sessions()) {
                if (ended == null && session.card().toString().startsWith(card)) {
                    ended = session;
                }
            }
            if (ended != null) {
                registry.end(ended.card());
                machine.setChanged();
            }
        }
        // What came of a restart goes back with the answer, so the window says it was done only when it was.
        String outcome = "";
        if (payload.action().startsWith(SunRayAdminPayload.RESTART)) {
            final String unit = payload.action().substring(SunRayAdminPayload.RESTART.length());
            outcome = (restartUnit(level, machine, registry, unit) ? SunRayAdminPayload.RESTARTED
                    : SunRayAdminPayload.UNANSWERED) + unit;
        }
        final List<SunRayRegistry.Unit> desks = registry.units();
        final List<String> addresses = NetworkAddresses.hosts(desks.stream().map(SunRayRegistry.Unit::pos).toList());
        final List<SunRayAdminPayload.Desk> units = new ArrayList<>();
        for (int i = 0; i < desks.size(); i++) {
            final SunRayRegistry.Unit unit = desks.get(i);
            final SunRayRegistry.Session session = unit.card() == null ? null : registry.sessionOf(unit.card());
            units.add(new SunRayAdminPayload.Desk(unit.name(), unit.ethernet(),
                    unit.card() == null ? "" : unit.card().toString().substring(0, SHORT_CARD),
                    session == null ? "" : session.user(), addresses.get(i)));
        }
        final List<SunRayAdminPayload.Session> sessions = new ArrayList<>();
        for (final SunRayRegistry.Session session : registry.sessions()) {
            sessions.add(new SunRayAdminPayload.Session(session.card().toString().substring(0, SHORT_CARD),
                    session.user(), session.startedAt(), session.startedOn(), session.movedAt(), session.unit()));
        }
        final String server = machine instanceof IComputerTerminalHost terminal ? terminal.hostname() : "";
        PacketDistributor.sendToPlayer(player, new SunRayAdminPayload(payload.hostPos(), false, outcome, server, units,
                sessions, machine.openWindows().size(), machine.ramLedger().usedMb(RamLedger.Kind.WINDOW)));
    }

    /*
     * Starts the desktop unit {@code name} of {@code machine} over: whoever is at its glass is put off it, and it
     * speaks to its server again, with the card in it taking up its session where it was. False when it does not
     * answer: a unit taken away, off the server's network, or where nothing is loaded.
     */
    private static boolean restartUnit(final ServerLevel level, final IOsHost machine, final SunRayRegistry registry,
                                       final String name) {
        for (final SunRayRegistry.Unit listed : registry.units()) {
            final BlockPos pos = BlockPos.of(listed.pos());
            if (!listed.name().equals(name)) {
                continue;
            }
            if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof SunRayBlockEntity unit)
                    || unit.findServer() != machine) {
                return false;
            }
            final IHostAddress glass = IHostAddress.of(pos);
            for (final ServerPlayer at : List.copyOf(level.players())) {
                if (at.containerMenu instanceof IMonitorMenu menu && glass.equals(menu.screenAddress())) {
                    at.closeContainer();
                }
            }
            final UUID card = unit.cardId();
            if (card == null) {
                registry.eject(name, listed.pos(), unit.ethernet());
            } else {
                registry.insert(name, listed.pos(), unit.ethernet(), card, unit.card().getOrDefault(
                        ComputingComponents.SMART_CARD_OWNER.get(), ""), level.getGameTime());
            }
            machine.setChanged();
            return true;
        }
        return false;
    }

    private static void handleNfsSharesOnClient(final NfsSharesPayload payload, final Player player) {
        SmcSharesApp.accept(payload);
    }

    /* The machine's shares with who has each mounted, and the other machines' shares it reaches at /net. */
    private static void handleNfsSharesOnServer(final NfsSharesPayload payload, final ServerPlayer player,
                                                final ServerLevel level) {
        if (!payload.ask() || !(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)
                || !(machine instanceof IComputerTerminalHost terminal)) {
            return;
        }
        final List<NfsSharesPayload.Row> rows = new ArrayList<>();
        for (final ICliComputer.ShareInfo share : MachineConfigService.sharesOf(terminal)) {
            final List<NfsSharesPayload.Mount> mounts = new ArrayList<>();
            if (machine.console() != null) {
                machine.console().mountsOf(share.path()).forEach((host, since) ->
                        mounts.add(new NfsSharesPayload.Mount(host, since)));
            }
            rows.add(new NfsSharesPayload.Row(share.path(), share.writable(), mounts));
        }
        final List<String> reachable = new ArrayList<>();
        for (final ICliComputer.NetworkShare remote : new RemoteComputerService(terminal, level).networkShares()) {
            reachable.add(remote.hostname() + ":" + remote.share().path());
        }
        PacketDistributor.sendToPlayer(player, new NfsSharesPayload(payload.hostPos(), false, terminal.hostname(),
                rows, reachable));
    }

    private static void handleVmCommand(final VmCommandPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) {
            final VmTablePayload table = VmPages.answer(machine, payload, level.getGameTime());
            machine.setChanged();
            PacketDistributor.sendToPlayer(player, table);
        }
    }

    private static void handleRequestProcessTable(final RequestProcessTablePayload payload, final ServerPlayer player,
                                                  final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) {
            PacketDistributor.sendToPlayer(player, ProcessPages.page(machine, payload.hostPos(), level.getGameTime(),
                    payload.offset(), 0));
        }
    }

    /*
     * A task manager's command: a window's program closes, a critical process is asked about first and then brings
     * the system down, the rest end with what they did; a priority changes the scheduler's share.
     */
    private static void handleProcessCommand(final ProcessCommandPayload payload, final ServerPlayer player,
                                             final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine)) {
            return;
        }
        final long now = level.getGameTime();
        int ask = 0;
        if (payload.action() == ProcessCommandPayload.ACTION_PRIORITY) {
            ProcessActions.prioritise(machine, now, payload.pid(), ProcessFigures.Priority.named(payload.value()));
        } else {
            final ProcessActions.Ending result = ProcessActions.end(machine, now, payload.pid(),
                    payload.action() == ProcessCommandPayload.ACTION_END_TREE,
                    payload.action() == ProcessCommandPayload.ACTION_END_CONFIRMED,
                    window -> machine instanceof AbstractComputerBlockEntity computer
                            && WindowKills.end(computer, level, window));
            if (result == ProcessActions.Ending.ASK) {
                ask = payload.pid();
            } else if (result == ProcessActions.Ending.SYSTEM_DOWN) {
                return;
            } else if (result == ProcessActions.Ending.ENDED) {
                JscEvents.award(player, JscEvents.TASK_ENDED);
            }
        }
        machine.setChanged();
        PacketDistributor.sendToPlayer(player, ProcessPages.page(machine, payload.hostPos(), now, payload.page(),
                ask));
    }

    /*
     * Logged in through the greeter: the session is remembered, and a session of another desktop than the one the
     * machine started comes up now, the desktop opened again in it.
     */
    private static void handleGreeterLogin(final GreeterLoginPayload payload, final ServerPlayer player,
                                           final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) || machine.console() == null) {
            return;
        }
        final OsDef system = machine.installedOs();
        final ResourceLocation desktop = ResourceLocation.tryParse(GreeterSessions.desktopIdOf(payload.session()));
        if (system == null || desktop == null
                || !OsDisks.installedDesktopIds(system, machine.console()).contains(desktop)) {
            return;
        }
        machine.console().settings().setSession(payload.session());
        machine.console().setGreeted(true);
        machine.setChanged();
        if (!desktop.equals(machine.bootedDesktopId())) {
            machine.setBootedDesktopId(desktop);
            player.closeContainer();
            MonitorBlock.openSession(player, level, payload.monitorPos(), payload.hostPos());
        }
    }

    private static void handleSettingsSnapshot(final SettingsSnapshotPayload payload, final Player player) {
        ActiveDesktop.acceptSettings(payload);
        SettingsApp.accept(payload);
        SystemMonitorApp.accept(payload);
        TaskManagerApp.accept(payload);
        QuinceAboutApp.accept(payload);
        QuincePreferencesApp.accept(payload);
        QuinceSystemProfilerApp.accept(payload);
    }

    private static void handleSetIconPosition(final SetIconPositionPayload payload, final ServerPlayer player,
                                              final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer && computer.console() != null) {
            computer.console().desktop().setIconCell(payload.iconKey(), payload.cell());
            computer.setChanged();
        }
    }

    private static void handleDesktopFiles(final DesktopFilesPayload payload, final Player player) {
        DesktopScreen.acceptDesktop(payload);
    }

    /** A player left the monitor: the layout they left behind becomes the machine's. */
    private static void handleDesktopWindowsOnServer(final DesktopWindowsPayload payload, final ServerPlayer player,
                                                     final ServerLevel level) {
        if (!(Hosts.at(level, payload.host()) instanceof IOsHost computer)) {
            return;
        }
        final int row = ScreenSessions.closedRow(player, payload.host());
        if (row >= 0 && computer instanceof IServerHost rack) {
            // The windows are those of the server whose desktop it was, whichever the rack's monitor shows by now.
            rack.asUnit(row, () -> {
                keepWindows(computer, payload, player);
                return row;
            });
        } else {
            keepWindows(computer, payload, player);
        }
    }

    /* The windows {@code player}'s desktop has open, or leaves open as it closes, kept by its machine. */
    private static void keepWindows(final IOsHost computer, final DesktopWindowsPayload payload,
                                    final ServerPlayer player) {
        if (computer.isRunning()) {
            /*
             * A machine that has since been switched off or restarted keeps its empty desktop: the
             * layout in flight belongs to a session that no longer exists. The machine keeps only the
             * windows its RAM holds: a client that claims more than fits is trimmed to what does.
             */
            // Nor does a system that has crashed: its session went down with it.
            if (!computer.needsPost() && computer.crashPage() == null && !OpenBsdServices.desktopStopped(computer)) {
                // What another player at this computer opened meanwhile stays open beside what this desktop has.
                final List<OpenWindow> now = payload.toOpenWindows();
                final List<OpenWindow> all = SharedWindows.merged(player.getUUID(), payload.host(),
                        computer.openWindows(), now);
                if (player.containerMenu instanceof DesktopMenu menu && menu.hostAddress().equals(payload.host())) {
                    SharedWindows.told(player.getUUID(), payload.host(), now);
                } else {
                    // The desktop is closed, or is a remote session's: nothing tells when it comes back.
                    SharedWindows.left(player.getUUID(), payload.host());
                }
                if (computer.killsForMemory()) {
                    // A kernel that ends programs for their memory lets every window open and makes the room after.
                    computer.setOpenWindows(all);
                    computer.weighMemory();
                } else {
                    computer.setOpenWindows(computer.windowsWithinBudget(all));
                }
                // Which workspace was up is part of the layout left behind, so it is kept with the windows.
                computer.setDesktopWorkspace(payload.workspace());
            }
        }
    }

    /** The desktop is opening: hand it the windows the machine has. */
    private static void handleDesktopWindowsOnClient(final DesktopWindowsPayload payload, final Player player) {
        ActiveDesktop.applyWindows(payload);
    }
}
