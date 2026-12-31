/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.os.SharedGlass;
import dev.jstech.computers.os.crash.CrashPage;
import org.jetbrains.annotations.Nullable;

/**
 * A machine on its way up or down: the self-test, the boot manager, the system coming up, and the closing down
 * before a restart.
 *
 * <p>The phases a monitor has to find the machine in whenever it is opened, which is why each one also says how far
 * along it is. A host that runs no phases of its own answers that it is past all of them, which is what a machine
 * reached through something other than its own power amounts to: whoever asks is told there is nothing to watch
 * rather than being shown a self-test that will never end.
 */
public interface IBootingMachine {

    /** Whether the next session must run POST before handing over to the boot manager. */
    boolean needsPost();

    void setNeedsPost(boolean value);

    /**
     * Starts the machine over, letting whatever is running say goodbye first.
     *
     * <p>Different from asking for a self-test outright: a running system closes its programs and shows what
     * it shows while it does, and the self-test begins when it has finished. A host with nothing to show, or
     * nothing running, starts over at once, which is what the plain form does.
     */
    default void restart() {
        setNeedsPost(true);
    }

    /**
     * Whether the machine is closing its system down on its way to starting over or to switching off.
     *
     * <p>A phase of its own, and a monitor opened during it has to find the machine in it: without this, a
     * player who looked away mid-restart came back to the desktop of a system that was being closed.
     */
    default boolean goingDown() {
        return false;
    }

    /** Whether the closing-down under way ends with the machine switched off rather than starting over. */
    default boolean poweringOff() {
        return false;
    }

    /** The system has said goodbye on its way off: the power goes now, with nothing more to show. */
    default void finishShutdown() {
    }

    /** How long that closing-down takes in all, so a screen joining it knows how far along it is. */
    default int downTotal() {
        return 0;
    }

    /** The ticks it still has to run, so a monitor opened part way through joins it where it is. */
    default int downRemaining() {
        return 0;
    }

    /**
     * The page the system crashed onto, while it stands on the glass; null when it has not crashed.
     *
     * <p>Asked before whether the machine has power: a part taken out from under a running system leaves it without
     * a computer at once, and the red page it went down on still stands its time before the monitor goes dark.
     */
    @Nullable
    default CrashPage crashPage() {
        return null;
    }

    /** The system has finished coming up: what is running now is what the disk booted. */
    default void systemCameUp() {
    }

    /** The ticks the crash page still stands, so a monitor opened part way through joins it where it is. */
    default int crashRemaining() {
        return 0;
    }

    /** Whether a key on the console has stopped the automatic reboot of a kernel that offers to. */
    default boolean crashHeld() {
        return false;
    }

    /** Whether the monitor goes dark after the crash page rather than the machine starting over. */
    default boolean crashEndsDark() {
        return false;
    }

    /**
     * A key was pressed on the console of a crashed system: a kernel that offers to stop its automatic reboot stops
     * it, and once stopped the next key reboots.
     */
    default void crashKey() {
    }

    /**
     * Whether this machine is standing at the end of a self-test that found nothing to boot.
     *
     * <p>A machine that answers yes is waiting for a key at its own failure, and a monitor opened on it shows
     * that rather than its setup. A host with no self-test to stand at answers no.
     */
    default boolean haltedAtPost() {
        return false;
    }

    /** A key was pressed at that failure: the machine stops standing there. */
    default void resumeFromHalt() {
    }

    /**
     * Whether the machine stands at its firmware's own setup, told to stop there or taken there by a key: it starts
     * nothing by itself until it is told what. It counts as standing at the end of its self-test too.
     */
    default boolean atFirmware() {
        return false;
    }

    /** Leaves the machine at its firmware's setup. */
    default void standAtFirmware() {
    }

    /** The self-test it is in ends by starting its system, whatever its firmware says of stopping: it was asked to. */
    default void bootPastFirmware() {
    }

    /**
     * What is typed and chosen on {@code screen} of the machine, one it stands at before its desktop; null for a
     * machine with no such screens.
     */
    @Nullable
    default SharedGlass glass(final MonitorSessionMenu.Phase screen) {
        return null;
    }

    /** The ticks the self-test still has to run, for a monitor opened while it is under way. */
    default int postRemaining() {
        return 0;
    }

    /**
     * Whether the machine stands in its self-test at the start-up choices a power-on while sneaking opened, as one of
     * Quince's does: the test waits there until a choice is made. A host with no such choices answers no.
     */
    default boolean atStartupChoices() {
        return false;
    }

    /** A choice was made at the start-up choices, or the player went past them: the self-test goes on. */
    default void leaveStartupChoices() {
    }

    /** Whether the machine is stopped at its boot manager, waiting to be told what to start. */
    default boolean atBootMenu() {
        return false;
    }

    /** The ticks left before the menu boots its first entry by itself, or zero once a key has stopped it. */
    default int menuRemaining() {
        return 0;
    }

    /** A key was pressed at the menu: the machine waits there for a choice. */
    default void holdBootMenu() {
    }

    /** Leaves the menu and brings the chosen system up. */
    default void leaveBootMenu() {
    }

    /**
     * Leaves the menu to start the machine over from its self-test, which is what a boot manager's own Reboot
     * is for. No system is up yet to say goodbye, so nothing is shown closing: the machine simply starts again.
     */
    default void restartFromBootMenu() {
    }

    /** Whether the system is coming up on this machine right now. */
    default boolean booting() {
        return false;
    }

    /** The ticks the system still needs, for a monitor opened while it comes up. */
    default int bootRemaining() {
        return 0;
    }

    /** How long the coming-up under way takes in all, for the bar on the screen watching it. */
    default int bootTotal() {
        return 0;
    }

    /** What this machine's system shows while it comes up, which is nothing at all for a machine with none. */
    default BootSequence bootSequence() {
        return BootSequence.NONE;
    }

    /**
     * The check of disks a sudden shutdown left unclean that the coming-up under way starts with, or
     * {@link DiskCheck#NONE}.
     */
    default DiskCheck diskCheck() {
        return DiskCheck.NONE;
    }

    /**
     * What the system this machine boots remembers about being greeted, and whether its welcome comes back.
     *
     * <p>A host that does not keep it answers that nobody has met its system, which is what a machine with no
     * disk of its own means anyway.
     */
    default SystemWelcome systemWelcome() {
        return SystemWelcome.UNSEEN;
    }

    /** Writes the greeting back onto the disk the system is on; a host that cannot keep it does nothing. */
    default void setSystemWelcome(final SystemWelcome welcome) {
    }

    /** Whether a drive this machine reaches holds something it could boot instead of one of its own disks. */
    default boolean hasBootableMedium() {
        return false;
    }
}
