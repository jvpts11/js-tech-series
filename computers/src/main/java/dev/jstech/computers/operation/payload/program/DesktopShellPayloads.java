/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.ShellViews;
import dev.jstech.computers.client.term.ProgramGlasses;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.DesktopShellRunPayload;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The payloads of a shell window on the desktop: a command line run on the machine and the output that comes back.
 */
public final class DesktopShellPayloads {

    /**
     * What the shell sends when the player asks the program in front to stop.
     *
     * <p>The value is the single character U+0003, the one a terminal has always sent for this and one no
     * keyboard puts into a line of text, so nothing a player writes can be mistaken for it. An empty
     * line means something else entirely: the shell asking whether there is more output to show.
     */
    public static final String INTERRUPT = String.valueOf((char) 0x03);

    /**
     * What a shell sends when the player clears the terminal by its key: U+000C, the page feed a terminal has always
     * taken for that. It is no line of the shell's, so it runs nothing, enters no history and works over ssh too.
     */
    public static final String CLEAR = String.valueOf((char) 0x0C);

    /*
     * What a key goes as while the program in front reads them one at a time: U+001B, which a terminal has always
     * begun its keys with, and then the key's number.
     */
    private static final String KEY = String.valueOf((char) 0x1B);

    /**
     * What a Megashell window sends as it opens, so its session stands in Megashell rather than the Command Prompt:
     * U+000E, another character no keyboard puts in a line.
     */
    public static final String MEGASHELL_WINDOW = String.valueOf((char) 0x0E);

    /**
     * What a window sends as it opens: U+0005, a terminal's own "who is there". It asks for the prompt as an empty line
     * does, and for everything on the terminal's glass when the terminal was there before the window.
     */
    public static final String WINDOW_OPENED = String.valueOf((char) 0x05);

    /* The prompt a window is told of where no computer answers any more. */
    private static final String NOWHERE = "C:\\>";

    private DesktopShellPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, DesktopShellRunPayload.TYPE, DesktopShellRunPayload.STREAM_CODEC,
                ComputerAccess.machine(DesktopShellRunPayload::hostPos), DesktopShellPayloads::handleDesktopShellRun);
        registrar.playToClient(DesktopShellOutputPayload.TYPE, DesktopShellOutputPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(DesktopShellPayloads::handleDesktopShellOutput));
        registrar.playToClient(ProgramGlassPayload.TYPE, ProgramGlassPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ProgramGlasses.accept(payload, player)));
    }

    /**
     * Carries out a reboot the typed command asked for, from a desktop or a terminal alike: the screen closes
     * and the monitor either enters the firmware setup ({@code reboot --firmware}) or replays the POST after the
     * system has closed down. Returns whether a reboot was carried out, in which case the container is already
     * closed and the caller sends no reply. A reboot with last words is not carried out yet: it returns false, so
     * the reply holding those words goes out, and the machine reboots once they have been read.
     */
    static boolean handleReboot(final ServerPlayer player, final ServerLevel level, final IHostAddress monitorPos,
            final IHostAddress hostPos, final ServerCliComputer computer) {
        if (computer.firmwareRebootRequested()) {
            player.closeContainer();
            MonitorBlock.openFirmware(player, level, monitorPos, hostPos);
            return true;
        }
        if (!computer.rebootRequested()) {
            return false;
        }
        // A reboot with last words, such as an installer's, waits until they have been read on the glass.
        if (computer.rebootAfterWords() && Hosts.at(level, hostPos) instanceof AbstractComputerBlockEntity m) {
            m.rebootAfterWords(player, monitorPos);
            return false;
        }
        rebootNow(player, level, monitorPos, hostPos);
        return true;
    }

    /**
     * Carries out a reboot typed into the ssh session {@code session} open at {@code here}, whose line ran on
     * {@code far}: what the session reaches starts over, and the session closes with a last word in {@code wire}, its
     * other end having gone, as a real one's does. The computer the player is at is left alone. A restart into the
     * firmware setup starts the far machine over all the same; its setup is for whoever sits at its own monitor.
     *
     * @return whether the line asked for a reboot
     */
    public static boolean restartFarEnd(final ServerCliComputer here, final SshTerminal.Session session,
                                        final ServerCliComputer far, final ServerLevel level,
                                        final List<WireLine> wire) {
        if (!far.rebootRequested() && !far.firmwareRebootRequested()) {
            return false;
        }
        startOver(session, level.getGameTime());
        wire.add(new WireLine(here.sshDisconnect().message(), CliStyle.DIM.id()));
        return true;
    }

    /**
     * Restarts the machine at {@code hostPos} and takes {@code player}, who asked for it, to its closing-down, or to
     * the self-test when it has nothing to show on its way down.
     */
    public static void rebootNow(final ServerPlayer player, final ServerLevel level, final IHostAddress monitorPos,
                                 final IHostAddress hostPos) {
        /*
         * The system closes down in front of whoever is watching and the self-test follows when it has
         * finished; one with nothing to show on its way down starts over at once, and then the POST is opened
         * here instead.
         */
        if (Hosts.at(level, hostPos) instanceof IOsHost be) {
            be.restart();
            /*
             * Whoever asked for it is at a desktop or a terminal, not at a monitor session, so the machine's
             * own goodbye never reached them: the closing-down would go on behind the window they were still
             * sitting in, and nothing would move until they left and came back.
             */
            if (be.goingDown()) {
                player.closeContainer();
                MonitorBlock.openSystemDown(player, level, monitorPos, hostPos, be);
                return;
            }
        }
        player.closeContainer();
        MonitorBlock.openPost(player, level, monitorPos, hostPos);
    }

    /** What a key pressed goes to the machine as, a letter by its own code and any other by its number. */
    public static String keyLine(final int key) {
        return KEY + key;
    }

    /** The key {@code typed} says was pressed, or -1 for a line. */
    static int keyIn(final String typed) {
        if (!typed.startsWith(KEY)) {
            return -1;
        }
        try {
            return Math.max(-1, Integer.parseInt(typed.substring(KEY.length())));
        } catch (final NumberFormatException noKey) {
            return -1;
        }
    }

    /**
     * Answers a line typed while a program has the terminal being spoken for, and says whether it still has it.
     *
     * <p>What a program prints reaches the terminal from the machine's own tick, so nothing is
     * collected here: this is only the keyboard. While a program is in front, a line typed is the
     * program's to read, and the interrupt is the one thing that means something to the terminal itself.
     * Nothing at all is a window asking where things stand, which is answered and hands the program nothing;
     * a line typed empty comes as the Enter key alone.
     */
    static boolean drainForeground(final MachinePrograms processes, final String typed, final List<WireLine> wire) {
        if (typed.isEmpty()) {
            return true;
        }
        final int key = keyIn(typed);
        if (key >= 0) {
            processes.offerKey(key);
            return true;
        }
        if (!INTERRUPT.equals(typed)) {
            processes.offerInput(TerminalTools.ENTER.equals(typed) ? "" : typed);
            return true;
        }
        final int id = processes.held();
        processes.release();
        processes.stop(id);
        wire.add(new WireLine("^C", CliStyle.DIM.id()));
        return false;
    }

    private static void handleDesktopShellRun(final DesktopShellRunPayload payload, final ServerPlayer player,
                                              final ServerLevel level) {
        if (payload.guest().isEmpty()) {
            run(payload, player, level, false);
            return;
        }
        /*
         * A virtual machine's console: the server answers as that guest for as long as the line takes, so its shell,
         * its files and what stands in front of its terminal are the guest's. One that has stopped answers nothing,
         * and its window says it is off.
         */
        final GuestKey restarting = GuestConsoles.within(level, payload.hostPos(), payload.guest(), guest -> {
            if (Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) {
                machine.openGuestConsole(guest, player, payload.session(), payload.hostPos());
            }
            return run(payload, player, level, true) ? guest : null;
        }).orElse(null);
        // Started over by its server, not as the guest, which cannot start itself again once it is off.
        if (restarting != null && Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) {
            machine.asItself(() -> {
                restartVirtualMachine(machine, restarting.number(), level.getGameTime());
                return true;
            });
        }
    }

    /*
     * Runs a line typed in a window, as the computer that answers at the window's address now: the machine, or its
     * guest whose console the window is, {@code asGuest}. A guest's console is one terminal, whichever window it is
     * looked at in. Whether it asked that guest to start over.
     */
    private static boolean run(final DesktopShellRunPayload payload, final ServerPlayer player,
                               final ServerLevel level, final boolean asGuest) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IComputerTerminalHost host)) {
            PacketDistributor.sendToPlayer(player, new DesktopShellOutputPayload(false, false, NOWHERE, List.of(), "",
                    "", payload.session(), false, false, TerminalKeyboard.PROMPT));
            return false;
        }
        return AtTerminal.of(asGuest ? AtTerminal.PROMPT : payload.session(),
                () -> new WindowLine(payload, player, level, host, asGuest).run());
    }

    /** Starts over what a session reaches: its machine, its server when that is a rack, or only the guest inside it. */
    public static void startOver(final SshTerminal.Session session, final long now) {
        if (!(session.terminal() instanceof IOsHost machine)) {
            return;
        }
        final GuestKey guest = session.guest();
        // Run as the machine that holds the guest, not as the guest, which cannot start itself again once it is off.
        new SshTerminal.Session(session.terminal(), session.slot(), null).run(() -> {
            if (guest == null) {
                machine.restart();
            } else if (guest.zone()) {
                restartZone(machine, guest.number());
            } else {
                restartVirtualMachine(machine, guest.number(), now);
            }
            return guest;
        });
    }

    private static void restartZone(final IOsHost machine, final int number) {
        for (final ZoneDef zone : List.copyOf(Zones.of(machine))) {
            if (zone.number() == number && Zones.act(machine, Zones.Verb.HALT, zone.name(), 0, -1).ok()) {
                Zones.act(machine, Zones.Verb.BOOT, zone.name(), 0, -1);
                return;
            }
        }
    }

    private static void restartVirtualMachine(final IOsHost machine, final int number, final long now) {
        for (final GuestVm guest : List.copyOf(VirtualHosts.guests(machine))) {
            if (guest.number() == number && VirtualHosts.stop(machine, guest.name()).ok()) {
                VirtualHosts.start(machine, guest.name(), now);
                return;
            }
        }
    }

    // What was printed on a terminal goes to every view of it the player has open, and each knows its own.
    private static void handleDesktopShellOutput(final DesktopShellOutputPayload payload, final Player player) {
        ShellViews.accept(payload);
    }
}
