/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.SharedScreen;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.operation.payload.WindowChangesPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.SharedGlass;
import dev.jstech.computers.os.SharedWindows;
import dev.jstech.computers.os.WindowChange;
import dev.jstech.computers.os.WindowLog;
import dev.jstech.core.network.payload.IPayloadGate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * One desktop for everybody at a computer. The windows, where they stand and what is in them are the machine's: what
 * a player does to them on their screen is told to the machine, which keeps it and tells everybody else sitting there,
 * as they would see it over a shoulder. The pointer, and which window takes the keys, are each player's own.
 */
public final class SharedDesktops {

    private SharedDesktops() {
    }

    /** Registers the payloads this class handles. */
    static void register(final PayloadRegistrar registrar) {
        registrar.playBidirectional(DesktopWindowsPayload.TYPE, DesktopWindowsPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread(SharedDesktops::windowsOnClient),
                        ComputerAccess.guarded(DesktopWindowsPayload.TYPE,
                                ComputerAccess.machineOrClosingDesktop(DesktopWindowsPayload::host),
                                (payload, player, level) -> onMachine(player, level, payload.host(),
                                        machine -> keepWindows(machine, payload, player, level)))));
        registrar.playBidirectional(WindowChangesPayload.TYPE, WindowChangesPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        ClientPayloadHandlers.onMainThread(SharedDesktops::changesOnClient),
                        ComputerAccess.guarded(WindowChangesPayload.TYPE,
                                IPayloadGate.anyOf(ComputerAccess.machineOrClosingDesktop(WindowChangesPayload::host),
                                        ComputerAccess.screen(WindowChangesPayload::host,
                                                MonitorSessionMenu.Phase.BOOT_MENU, MonitorSessionMenu.Phase.FIRMWARE,
                                                MonitorSessionMenu.Phase.INSTALLER, MonitorSessionMenu.Phase.RESCUE)),
                                (payload, player, level) -> onMachine(player, level, payload.host(),
                                        machine -> takeChanges(machine, payload, player, level)))));
    }

    /**
     * The machine's windows are {@code windows} now, of its own doing: a program ended, a session closed. Everybody at
     * its desktop is told.
     */
    public static void set(final IOsHost machine, final ServerLevel level, final IHostAddress host,
                           final List<OpenWindow> windows) {
        final List<OpenWindow> before = machine.openWindows();
        machine.setOpenWindows(windows);
        tell(machine, level, host, before, null);
    }

    /*
     * Has the machine at {@code host} do {@code work}: for a rack whose desktop was closed a moment ago, as the server
     * whose desktop it was, whichever the rack's monitor shows by now.
     */
    private static void onMachine(final ServerPlayer player, final ServerLevel level, final IHostAddress host,
                                  final Consumer<IOsHost> work) {
        if (!(Hosts.at(level, host) instanceof IOsHost machine)) {
            return;
        }
        final int row = ScreenSessions.closedRow(player, host);
        if (row >= 0 && machine instanceof IServerHost rack) {
            rack.asUnit(row, () -> {
                work.accept(machine);
                return row;
            });
        } else {
            work.accept(machine);
        }
    }

    /*
     * Whether the machine has a desktop for windows to be on. One that has since been switched off or restarted keeps
     * its empty desktop: the layout in flight belongs to a session that no longer exists; and a system that has
     * crashed took its session down with it.
     */
    private static boolean hasDesktop(final IOsHost machine) {
        return machine.isRunning() && !machine.needsPost() && machine.crashPage() == null
                && !OpenBsdServices.desktopStopped(machine);
    }

    /* What {@code player}'s desktop did to the windows, or leaves of them as it closes, kept by its machine. */
    private static void keepWindows(final IOsHost machine, final DesktopWindowsPayload payload,
                                    final ServerPlayer player, final ServerLevel level) {
        if (!hasDesktop(machine)) {
            return;
        }
        final List<OpenWindow> before = machine.openWindows();
        final List<OpenWindow> all = OpenWindow.fitted(SharedWindows.merged(before, payload.toOpenWindows(),
                payload.closed(), payload.fresh()));
        if (machine.killsForMemory()) {
            // A kernel that ends programs for their memory lets every window open and makes the room after.
            machine.setOpenWindows(all);
            machine.weighMemory();
        } else {
            // The machine keeps only the windows its RAM holds: a desktop that claims more is trimmed to what does.
            machine.setOpenWindows(machine.windowsWithinBudget(all));
        }
        // Which workspace is up is part of the layout, so it is kept with the windows.
        machine.setDesktopWorkspace(payload.workspace());
        // Whoever said it has it on their screen already, unless the machine did not have room for all of it.
        tell(machine, level, payload.host(), before, machine.openWindows().size() < all.size() ? null : player);
    }

    /* What {@code player} did in a window, taken by the machine and told to everybody at it. */
    private static void takeChanges(final IOsHost machine, final WindowChangesPayload payload,
                                    final ServerPlayer player, final ServerLevel level) {
        final MonitorSessionMenu.Phase screen = SharedGlass.screenOf(payload.window());
        if (screen != null) {
            takeOnGlass(machine, screen, payload, player, level);
            return;
        }
        if (!hasDesktop(machine)) {
            return;
        }
        final List<OpenWindow> windows = new ArrayList<>(machine.openWindows());
        for (int i = 0; i < windows.size(); i++) {
            final OpenWindow window = windows.get(i);
            if (window.id() != payload.window()) {
                continue;
            }
            final WindowLog log = SharedWindows.logOf(payload.host(), window.id());
            final List<WindowChange> taken = log.take(payload.revision(), payload.changes());
            if (taken == null) {
                // Made on what the machine has no way from: that desktop is told all the window shows, and goes on.
                PacketDistributor.sendToPlayer(player, whole(payload.host(), window, log.revision()));
                return;
            }
            windows.set(i, window.withState(KeptFields.stateOf(WindowChange.applied(KeptFields.of(window.state()),
                    taken))));
            machine.setOpenWindows(windows);
            eachDesktop(machine, level, payload.host(), viewer -> PacketDistributor.sendToPlayer(viewer,
                    new WindowChangesPayload(payload.host(), window.id(), log.revision(), viewer == player, false,
                            taken)));
            return;
        }
    }

    /*
     * What {@code player} did on a screen the machine stands at before its desktop, told to everybody at that screen.
     * One that says it knows of none of the changes, as a screen that has just come up does, is told all there is.
     */
    private static void takeOnGlass(final IOsHost machine, final MonitorSessionMenu.Phase screen,
                                    final WindowChangesPayload payload, final ServerPlayer player,
                                    final ServerLevel level) {
        final SharedGlass glass = isAt(player, payload.host(), screen) ? machine.glass(screen) : null;
        if (glass == null) {
            return;
        }
        final List<WindowChange> taken = glass.take(payload.revision(), payload.changes());
        if (taken == null) {
            PacketDistributor.sendToPlayer(player, new WindowChangesPayload(payload.host(), payload.window(),
                    glass.revision(), false, true, glass.whole()));
            return;
        }
        ScreenSessions.eachWatcher(level, payload.host(), (viewer, monitor) -> {
            if (isAt(viewer, payload.host(), screen)) {
                PacketDistributor.sendToPlayer(viewer, new WindowChangesPayload(payload.host(), payload.window(),
                        glass.revision(), viewer == player, false, taken));
            }
        });
    }

    private static boolean isAt(final ServerPlayer player, final IHostAddress host,
                                final MonitorSessionMenu.Phase screen) {
        return player.containerMenu instanceof MonitorSessionMenu at && at.phase() == screen
                && at.hostAddress().equals(host);
    }

    /* Everything a window shows, for a desktop whose own of it is of no use. */
    private static WindowChangesPayload whole(final IHostAddress host, final OpenWindow window, final int revision) {
        return new WindowChangesPayload(host, window.id(), revision, false, true,
                WindowChange.between(Map.of(), KeptFields.of(window.state())));
    }

    /* Tells everybody at the desktop but {@code but} the windows the machine has now that they are not {@code before}. */
    private static void tell(final IOsHost machine, final ServerLevel level, final IHostAddress host,
                             final List<OpenWindow> before, @Nullable final ServerPlayer but) {
        final List<OpenWindow> now = machine.openWindows();
        final Set<Integer> had = new HashSet<>();
        before.forEach(window -> had.add(window.id()));
        final List<Integer> fresh = new ArrayList<>();
        for (final OpenWindow window : now) {
            if (!had.remove(window.id())) {
                fresh.add(window.id());
            }
        }
        // What is left of what there was is closed.
        SharedWindows.closed(host, had);
        final DesktopWindowsPayload told = DesktopWindowsPayload.since(host, now, machine.desktopWorkspace(), fresh,
                List.copyOf(had));
        eachDesktop(machine, level, host, viewer -> {
            if (viewer != but) {
                PacketDistributor.sendToPlayer(viewer, told);
            }
        });
    }

    /* Every player at the desktop of the machine at {@code host}; at a rack's, only while it shows that server. */
    private static void eachDesktop(final IOsHost machine, final ServerLevel level, final IHostAddress host,
                                    final Consumer<ServerPlayer> work) {
        if (!machine.shownOnItsMonitors()
                || machine instanceof IServerHost rack && rack.shownRow() != rack.soleComputerSlot()) {
            return;
        }
        ScreenSessions.eachAtMachine(level, host, (viewer, monitor) -> {
            if (viewer.containerMenu instanceof DesktopMenu) {
                work.accept(viewer);
            }
        });
    }

    /* The desktop is opening, and is handed the windows the machine has; or somebody else at it did something. */
    private static void windowsOnClient(final DesktopWindowsPayload payload, final Player player) {
        ActiveDesktop.applyWindows(payload);
    }

    private static void changesOnClient(final WindowChangesPayload payload, final Player player) {
        if (payload.window() < 0) {
            SharedScreen.take(payload);
        } else {
            ActiveDesktop.applyChanges(payload);
        }
    }
}
