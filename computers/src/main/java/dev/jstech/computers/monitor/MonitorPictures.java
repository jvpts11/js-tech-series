/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.monitor;

import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.OpenBootMenuPayload;
import dev.jstech.computers.operation.payload.OpenPostPayload;
import dev.jstech.computers.operation.payload.firmware.RescuePayloads;
import dev.jstech.computers.operation.payload.OpenSystemBootPayload;
import dev.jstech.computers.operation.payload.OsInstallProgressPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.crash.OpenCrashPayload;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SharedGlass;
import dev.jstech.computers.os.boot.BootController;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.MachineTerminal;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Works out what a monitor's face shows, from what its machine holds: the server's half of the screen in the world.
 *
 * <p>It asks the same question a player opening the monitor is answered by ({@link MonitorBlock#entryFor}) and sends
 * the same opening that player would be sent ({@link SessionOpenings}), so the face is drawn by the very screen the
 * session opens and the two can never show different things. Only reads: unlike opening a session on the monitor,
 * describing it never settles anything about the machine, so a monitor looked at from across the room cannot change
 * what happens when somebody sits down at it.
 */
public final class MonitorPictures {

    /* How often the windows of the players' programs are looked at, and for how many machines the last look is kept. */
    private static final long LOOK_EVERY = 10L;
    private static final int MOST_LOOKED = 256;
    private static final Map<IHostAddress, Looked> LOOKED = new HashMap<>();

    private MonitorPictures() {
    }

    /* The windows of a machine's programs as they were at tick {@code at}. */
    private record Looked(long at, List<UiWindowPayload> windows) {
    }

    /** What the face of {@code monitor}, a monitor or a computer's own glass, shows right now. */
    public static IMonitorPicture describe(final ServerLevel level, final IScreen monitor) {
        final IHostAddress owner = monitor.shownMachine();
        if (!monitor.lit() || owner == null) {
            return IMonitorPicture.DARK;
        }
        final BlockEntity be = Hosts.loaded(level, owner);
        /*
         * A system that crashed off its own parts has no power left, and its page still stands its time; a machine of
         * Quince's whose parts make no computer has none either, and its Sad Quince stands while it is switched on.
         */
        if (!(be instanceof IOsHost host)
                || !host.isRunning() && host.crashPage() == null && !MonitorBlock.standsAtFault(host)) {
            return IMonitorPicture.DARK;
        }
        final IHostAddress at = IHostAddress.of(monitor.getBlockPos());
        final long now = level.getGameTime();
        final Era era = host.displayEra();
        return switch (MonitorBlock.entryFor(host, false)) {
            case NO_POWER -> IMonitorPicture.DARK;
            case POST -> {
                final OpenPostPayload post = SessionOpenings.post(level, at, owner, host);
                // A machine standing at a failed self-test shows the end of it, which no clock runs out. The self-test
                // shows no temperature, so its picture holds still while the machine warms.
                yield new IMonitorPicture.Session(era, new OpenPostPayload(post.host(), post.monitorPos(),
                        post.firmwareKind(), post.name(), 0, post.halted(), post.complaint(), post.quince(),
                        post.damaged()),
                        state(level, host, owner).withoutTemperature(),
                        post.halted() ? 0L : now + post.remainingTicks());
            }
            case FIRMWARE -> firmware(level, host, owner, at);
            case GOING_DOWN -> booting(era, SessionOpenings.systemDown(at, owner, host), now);
            case CRASHED -> crashed(era, SessionOpenings.crash(at, owner, host), now);
            case BOOTING -> booting(era, SessionOpenings.systemBoot(at, owner, host), now);
            case BOOT_MENU -> {
                final OpenBootMenuPayload menu = SessionOpenings.bootMenu(at, owner, host);
                yield shown(host, MonitorSessionMenu.Phase.BOOT_MENU, new IMonitorPicture.Session(era,
                        new OpenBootMenuPayload(menu.hostPos(), menu.monitorPos(), menu.menu(), 0), null,
                        menu.remainingTicks() > 0 ? now + menu.remainingTicks() : 0L));
            }
            case INSTALLING -> installing(level, host, owner, at, now);
            case INSTALLER -> new IMonitorPicture.Session(era,SessionOpenings.installDone(at, owner, host), null, 0L);
            case BOOT -> switch (BootController.targetForComputer(be)) {
                case FIRMWARE -> firmware(level, host, owner, at);
                case FULL_DESKTOP -> desktop(level, owner, host, be);
                case TERMINAL_ONLY, NETWORK_GUI -> console(level, host, be);
                case SYSTEM_SCREEN -> playerScreen(host);
                case RESCUE -> shown(host, MonitorSessionMenu.Phase.RESCUE,
                        new IMonitorPicture.Session(era, RescuePayloads.stateOf(owner, host), null, 0L));
            };
        };
    }

    /* The firmware's setup, with what somebody at it chose and changed. */
    private static IMonitorPicture firmware(final ServerLevel level, final IOsHost host, final IHostAddress owner,
                                            final IHostAddress at) {
        return shown(host, MonitorSessionMenu.Phase.FIRMWARE, new IMonitorPicture.Session(host.displayEra(),
                SessionOpenings.firmware(level, at, owner, host), state(level, host, owner), 0L));
    }

    /* That screen of the machine as somebody at it has it: what they typed and chose. */
    private static IMonitorPicture shown(final IOsHost host, final MonitorSessionMenu.Phase screen,
                                         final IMonitorPicture.Session session) {
        final SharedGlass glass = host.glass(screen);
        return glass == null ? session : session.showing(glass.state());
    }

    /* A system coming up or going down, its clock stopped at nought and the time it ends beside it. */
    private static IMonitorPicture booting(@Nullable final Era era, final OpenSystemBootPayload boot,
                                           final long now) {
        return new IMonitorPicture.Session(era,new OpenSystemBootPayload(boot.hostPos(), boot.monitorPos(), 0,
                boot.totalTicks(), boot.sequence(), boot.endsDark(), boot.splash(), boot.who(), boot.check()), null,
                now + boot.remainingTicks());
    }

    /* A crashed system's page, its clock stopped at nought and the time it ends beside it; dark when it stands none. */
    private static IMonitorPicture crashed(@Nullable final Era era, @Nullable final OpenCrashPayload crash,
                                           final long now) {
        if (crash == null) {
            return IMonitorPicture.DARK;
        }
        return new IMonitorPicture.Session(era, new OpenCrashPayload(crash.hostPos(), crash.monitorPos(), crash.page(),
                0, crash.held(), crash.endsDark()), null, crash.held() ? 0L : now + crash.remainingTicks());
    }

    /* An install: an installer's page, as it is and with the parts it reads, or a copy with its clock stopped. */
    private static IMonitorPicture installing(final ServerLevel level, final IOsHost host, final IHostAddress owner,
                                              final IHostAddress at, final long now) {
        final Era era = host.displayEra();
        final CustomPacketPayload opening = SessionOpenings.installProgress(at, owner, host);
        if (opening instanceof OsInstallProgressPayload copy) {
            return new IMonitorPicture.Session(era,new OsInstallProgressPayload(copy.hostPos(), copy.monitorPos(),
                    copy.firmwareKind(), copy.osName(), copy.targetLabel(), 0, copy.ticksTotal()), null,
                    now + copy.ticksLeft());
        }
        // The installer shows no temperature either.
        return opening == null ? IMonitorPicture.DARK
                : shown(host, MonitorSessionMenu.Phase.INSTALLER, new IMonitorPicture.Session(era, opening,
                        state(level, host, owner).withoutTemperature(), 0L));
    }

    /* What the machine's firmware reads of its parts, which the self-test, the setup and the installer list. */
    private static FirmwareStatePayload state(final ServerLevel level, final IOsHost host, final IHostAddress owner) {
        return FirmwarePayloads.buildFirmwareState(level, host, owner);
    }

    private static IMonitorPicture desktop(final ServerLevel level, final IHostAddress owner, final IOsHost host,
                                           final BlockEntity be) {
        final ResourceLocation system = host.installedOsId();
        if (system == null) {
            return IMonitorPicture.DARK;
        }
        final ResourceLocation desktop = host.bootedDesktopId() != null ? host.bootedDesktopId() : system;
        final List<DesktopWindowsPayload.WireWindow> windows = new ArrayList<>();
        for (final OpenWindow window : host.openWindows()) {
            windows.add(DesktopWindowsPayload.WireWindow.of(window, 0));
        }
        return new IMonitorPicture.Desktop(owner, system, desktop, host.ramTotalMb(), host.ramReservedMb(), windows,
                host.desktopWorkspace(), terminals(level, host, be), programs(level, owner, host));
    }

    /* What is on the terminals the machine's windows show. */
    private static List<IMonitorPicture.Terminal> terminals(final ServerLevel level, final IOsHost host,
                                                            final BlockEntity be) {
        final Set<Integer> shown = OpenWindow.terminals(host.openWindows());
        if (shown.isEmpty() || !(be instanceof IComputerTerminalHost terminal) || terminal.console() == null) {
            return List.of();
        }
        final ComputerConsoleState console = terminal.console();
        final List<IMonitorPicture.Terminal> out = new ArrayList<>();
        for (final int number : shown) {
            if (console.terminals().has(number)) {
                out.add(AtTerminal.of(number, () -> {
                    final MachineTerminal one = console.terminals().now();
                    final ServerCliComputer here = new ServerCliComputer(terminal, level);
                    final boolean held = one.foreground().running() || here.foreground() != null;
                    return new IMonitorPicture.Terminal(number, one.wiped(), one.glass(),
                            held ? "" : SshTerminal.standing(terminal, level, here).text());
                }));
            }
        }
        return out;
    }

    /*
     * The windows the players' own programs have open on the machine. One that draws all the time is another every
     * tick, so they are looked at a couple of times a second, which is what a face across a room is seen at.
     */
    private static List<UiWindowPayload> programs(final ServerLevel level, final IHostAddress owner,
                                                  final IOsHost host) {
        final MachinePrograms programs = host.programs();
        if (programs == null || programs.isEmpty()) {
            LOOKED.remove(owner);
            return List.of();
        }
        final long now = level.getGameTime();
        final Looked before = LOOKED.get(owner);
        if (before != null && before.at() <= now && now - before.at() < LOOK_EVERY) {
            return before.windows();
        }
        final List<UiWindowPayload> out = new ArrayList<>();
        programs.eachWindow((window, program) -> {
            final UiWindowPayload made = UiWindowPayload.of(owner, program, window);
            if (made != null && made.open() && !made.phone()) {
                out.add(made);
            }
        });
        if (LOOKED.size() >= MOST_LOOKED) {
            LOOKED.clear();
        }
        LOOKED.put(owner, new Looked(now, List.copyOf(out)));
        return out;
    }

    /*
     * A player's system's own screen, as its rows of text, on the monitor's face: a console with no prompt, since what
     * stands on the glass is the system's own writing (computers/docs/design/player-systems.md).
     */
    private static IMonitorPicture playerScreen(final IOsHost host) {
        if (host.systemRun() == null) {
            return IMonitorPicture.DARK;
        }
        final Era era = host.displayEra() == null ? HardwareEra.STANDARD : host.displayEra();
        final List<WireLine> lines = new ArrayList<>();
        for (final String row : host.systemRun().screen().rows()) {
            lines.add(WireLine.of(CliLine.plain(row.stripTrailing())));
        }
        return new IMonitorPicture.Console(era, lines, "", null, 100);
    }

    private static IMonitorPicture console(final ServerLevel level, final IOsHost host, final BlockEntity be) {
        if (!(be instanceof IComputerTerminalHost terminal) || terminal.console() == null) {
            return IMonitorPicture.DARK;
        }
        final Era era = host.displayEra() == null ? HardwareEra.STANDARD : host.displayEra();
        final ServerCliComputer here = new ServerCliComputer(terminal, level);
        // A booted live medium is a Linux console, whatever is or is not installed under it.
        final Platform platform = terminal.console().liveInstall() != null ? Platform.LINUX
                : host.installedOs() == null ? null : host.installedOs().platform();
        return new IMonitorPicture.Console(era, terminal.console().glass(),
                SshTerminal.standing(terminal, level, here).text(), platform,
                terminal.console().settings().guiScale());
    }
}
