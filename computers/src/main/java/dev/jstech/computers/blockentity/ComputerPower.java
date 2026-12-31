/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.os.boot.BootPhases;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;

/**
 * Whether a computer is on and whether it comes up by itself when its build stands.
 *
 * <p>Where it is on its way up is {@link BootPhases} beside this, because every machine has those phases
 * and not every machine has this switch: a machine in a rack is switched on by its bay, and it still
 * tests itself, still stops at its boot manager and still takes time to come up.
 *
 * <p>Three things are handed in because they belong to the machine and not to its power: {@code changed}
 * marks the machine to be saved, {@code endSession} is what a cold start or a power cut does to the
 * desktop and to an installer left waiting for a restart, and {@code switched} hears the switch go on or
 * off, which the network's event log writes down.
 */
final class ComputerPower {

    private final Runnable changed;
    private final Runnable endSession;
    private final Consumer<Boolean> switched;
    /** Where the machine is on its way up: the self-test, the boot manager and the system coming up. */
    private final BootPhases phases = new BootPhases();

    private boolean manualOn;
    private boolean autoStart;
    /*
     * Whether the machine's last stop was sudden, its power lost rather than switched off, until it is on again: what
     * its Operations were carrying is lost rather than handed back. Transient, as the moment it answers for is.
     */
    private boolean stoppedSuddenly;

    ComputerPower(final Runnable changed, final Runnable endSession, final Consumer<Boolean> switched) {
        this.changed = changed;
        this.endSession = endSession;
        this.switched = switched;
    }

    boolean on() {
        return this.manualOn;
    }

    boolean autoStart() {
        return this.autoStart;
    }

    /** Where the machine is on its way up, for whoever carries those phases along. */
    BootPhases phases() {
        return this.phases;
    }

    /** Whether the machine owes a power-on self-test or is in the middle of one. */
    boolean needsPost() {
        return this.phases.needsPost();
    }

    /** Whether the machine is standing at the end of a self-test that found nothing to boot. */
    boolean halted() {
        return this.phases.halted();
    }

    /** A key was pressed at that failure, so the machine stops standing there. */
    void resume() {
        this.phases.resume();
    }

    /**
     * The machine closes its programs for that long, and then starts over.
     *
     * <p>The session goes with it, exactly as a cold start takes it: a restart closes everything, and the
     * desktop the player was in is not there to come back to on the other side of the self-test.
     */
    void beginDown(final long now, final int ticks) {
        beginDown(now, ticks, false);
    }

    /** The same, ending with the machine switched off when {@code off}, and starting over otherwise. */
    void beginDown(final long now, final int ticks, final boolean off) {
        this.phases.beginDown(now, ticks, off);
        this.endSession.run();
    }

    /** Whether the machine is closing down before starting over or switching off. */
    boolean goingDown() {
        return this.phases.goingDown();
    }

    /** Whether the closing-down under way ends with the machine switched off. */
    boolean poweringOff() {
        return this.phases.poweringOff();
    }

    /** How long that closing-down takes in all, and how much of it is left. */
    int downTotal() {
        return this.phases.downTotal();
    }

    int downRemaining(final long now) {
        return this.phases.downRemaining(now);
    }

    /** Stops the closing-down's clock where it stands, until it is let go. */
    void holdDown() {
        this.phases.holdDown();
    }

    /** Lets a held closing-down go, ending it at once. */
    void releaseDown(final long now) {
        this.phases.releaseDown(now);
    }

    boolean downHeld() {
        return this.phases.downHeld();
    }

    /** How long the system has been up, in ticks. */
    long upFor(final long now) {
        return this.phases.upFor(now);
    }

    /**
     * The ticks the self-test still has to run, so a monitor opened halfway through shows the rest of it
     * rather than starting over. A machine that has not worked its length out yet answers nothing.
     */
    int postRemaining(final long now) {
        return this.phases.postRemaining(now);
    }

    /** Whether the machine is stopped at its boot menu. */
    boolean atMenu() {
        return this.phases.atMenu();
    }

    /** The ticks left on the menu's clock, or zero once a key has stopped it. */
    int menuRemaining(final long now) {
        return this.phases.menuRemaining(now);
    }

    /** A key was pressed: the machine waits at the menu for as long as it takes. */
    void holdMenu() {
        this.phases.holdMenu();
    }

    /** Leaves the menu, whichever way it was left. */
    void endMenu() {
        this.phases.endMenu();
    }

    /** Starts the system coming up; how long it takes is worked out on the next tick. */
    void beginBoot() {
        this.phases.beginBoot();
    }

    /** Whether the system is coming up right now. */
    boolean booting() {
        return this.phases.booting();
    }

    /** How long the coming-up under way takes in all. */
    int bootTotal() {
        return this.phases.bootTotal();
    }

    /** The ticks the system still needs, so a monitor opened part way through joins it where it is. */
    int bootRemaining(final long now) {
        return this.phases.bootRemaining(now);
    }

    void setPowered(final boolean on) {
        final boolean was = this.manualOn;
        this.manualOn = on;
        if (on) {
            this.stoppedSuddenly = false;
        }
        if (was != on) {
            this.switched.accept(on);
        }
        this.phases.powered(on);
        // Power off or a cold start: neither leaves a desktop or an installer session behind.
        this.endSession.run();
        this.changed.run();
    }

    void toggle() {
        setPowered(!this.manualOn);
    }

    /**
     * The power went: the machine goes dark at once, its session with it, as a computer whose plug is pulled does. No
     * switch was touched, so nothing hears one go off; whoever lost it says why.
     */
    void lose() {
        this.manualOn = false;
        this.stoppedSuddenly = true;
        this.phases.powered(false);
        this.endSession.run();
        this.changed.run();
    }

    /** Whether the machine's last stop was sudden, until it is on again. */
    boolean stoppedSuddenly() {
        return this.stoppedSuddenly;
    }

    void toggleAutoStart(final boolean buildValid) {
        this.autoStart = !this.autoStart;
        if (this.autoStart && buildValid) {
            if (!this.manualOn) {
                /*
                 * Auto-start bringing a machine up from off is a cold start. It writes the POST flag
                 * directly, so it has to close the desktop itself: a machine that went dark through an
                 * invalid build never passed through setPowered, and its old windows would otherwise
                 * resurface on a session that no longer exists.
                 */
                this.phases.setNeedsPost(true);
                this.endSession.run();
                this.switched.accept(true);
            }
            this.manualOn = true;
            this.stoppedSuddenly = false;
        }
        this.changed.run();
    }

    void setNeedsPost(final boolean value) {
        this.phases.setNeedsPost(value);
        if (value) {
            // A restart closes everything, as it does on any machine, and it is what an installer waits for.
            this.endSession.run();
        }
    }

    /**
     * What a change to the hardware does to the power: a machine whose build no longer stands goes dark,
     * and one set to start by itself comes up the moment its build stands again.
     *
     * <p>Going dark leaves the session alone, since a machine that went dark this way never passed through a power
     * cut; coming back up is a cold start, as auto-start's own switch makes it, with its self-test and a fresh
     * session, so the old desktop never resurfaces. The hardware marks the machine to be saved itself, so this does
     * not.
     */
    void hardwareChanged(final boolean buildValid) {
        if (!buildValid) {
            this.manualOn = false;
        } else if (this.autoStart) {
            if (!this.manualOn) {
                this.phases.setNeedsPost(true);
                this.endSession.run();
                this.switched.accept(true);
            }
            this.manualOn = true;
            this.stoppedSuddenly = false;
        }
    }

    void save(final CompoundTag tag) {
        tag.putBoolean("ManualOn", this.manualOn);
        tag.putBoolean("AutoStart", this.autoStart);
        tag.putLong("UpSince", this.phases.upSince());
        tag.putBoolean("AtFirmware", this.phases.atFirmware());
    }

    void load(final CompoundTag tag) {
        this.manualOn = tag.getBoolean("ManualOn");
        this.autoStart = tag.getBoolean("AutoStart");
        this.phases.restoreUpSince(this.manualOn ? tag.getLong("UpSince") : 0L);
        if (this.manualOn && tag.getBoolean("AtFirmware")) {
            // Left at its firmware's setup, it had started nothing: it stands there again.
            this.phases.standAtFirmware();
        }
    }
}
