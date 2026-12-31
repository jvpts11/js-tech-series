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
import java.util.EnumMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Where a machine is on its way up: owing a self-test, in the middle of one, stopped at a boot manager, or
 * bringing its system up.
 *
 * <p>A machine is only ever in one of these, which is why they are one object and not four. It holds the
 * clocks and answers questions about them and nothing else: who runs them, what decides how long each takes
 * and who is shown them are the machine's business.
 *
 * <p>Deliberately transient, all of it. A machine that stayed on across a reload is already up and does not
 * test itself again, exactly like a real one that was never switched off. The one bit worth keeping, whether
 * the next look at the machine owes a self-test, is saved by whoever owns these phases.
 */
public final class BootPhases {

    /*
     * The power-on self-test runs once per power-up (and once per requested restart), and then the machine
     * boots. When it ends is worked out on the first tick after the power goes on, because how long it takes
     * depends on what is seated in the machine and these phases know nothing of that; zero means not yet.
     */
    private boolean needsPost;
    private long postEndsAt;
    /*
     * F12 opened the one-time boot menu over the self-test: the test does not end into the saved order while it is
     * open, but waits at its end for the choice, as a real machine's does.
     */
    private boolean postHeld;

    /*
     * The self-test ended and there was nothing to boot. The machine stands at its own failure with no clock
     * running, exactly as one does, until somebody presses a key. It is a phase and not a passing moment
     * because a monitor opened later has to find the machine still standing there: without it, the machine
     * looked like one that had simply finished booting, and looking at it dropped the player into the setup
     * without a word about what had happened.
     */
    private boolean halted;
    /*
     * Standing at its firmware's own setup, a maker's prompt it was told to stop at or taken to by a key. It waits
     * there as it does at a failure, but nothing that turns up takes it on: only the player does.
     */
    private boolean atFirmware;
    /* The setup was told what to start: the self-test that follows ends by starting it, without stopping again. */
    private boolean bootAsked;

    /*
     * Stopped at the boot manager's menu. Its clock is separate because a key stops it and the machine then
     * waits for a choice with no end in sight, which is a thing a deadline cannot say.
     */
    private boolean atMenu;
    private long menuEndsAt;
    /* Whose menu it is, GRUB's or the Frames manager's, since GRUB's Frames entry hands over to the other. */
    @Nullable
    private BootManager menuOf;

    /*
     * The machine closing its programs on its way to starting over or to switching off. Neither is a power cut:
     * the system that is running gets to say goodbye first, and only when it has finished does the self-test
     * begin or the power go. The clock is its own because nothing else about the machine is happening while it
     * runs.
     */
    private boolean goingDown;
    private long downEndsAt;
    private int downTicksTotal;
    /** Whether the closing-down ends with the machine switched off rather than testing itself again. */
    private boolean poweringOff;
    /**
     * Whether a key has stopped the closing-down's clock: a kernel that offers to keep its panic on the console waits
     * there, with no end in sight, until another key lets it go.
     */
    private boolean downHeld;

    /* The system coming up, after the self-test and before the desktop or the prompt. */
    private boolean booting;
    private long bootEndsAt;
    /** How long this coming-up takes in all, so a bar drawn half way through knows how far along it is. */
    private int bootTicksTotal;
    /** The check of disks left unclean that this coming-up starts with, which its length includes. */
    private DiskCheck diskCheck = DiskCheck.NONE;
    /** The game time the system finished coming up, for how long it has been up; zero until it has. */
    private long upSince;
    /* What was typed and chosen on the screens it has stood at since it was switched on or started over. */
    private final Map<MonitorSessionMenu.Phase, SharedGlass> glasses = new EnumMap<>(MonitorSessionMenu.Phase.class);

    /** What is typed and chosen on {@code screen} of the machine, a new start leaving nothing of it. */
    public SharedGlass glass(final MonitorSessionMenu.Phase screen) {
        return this.glasses.computeIfAbsent(screen, at -> new SharedGlass());
    }

    /** Forgets what was typed and chosen on {@code screen}: what comes up there next is another. */
    public void wipeGlass(final MonitorSessionMenu.Phase screen) {
        this.glasses.remove(screen);
    }

    /** Whether the machine owes a power-on self-test or is in the middle of one. */
    public boolean needsPost() {
        return this.needsPost;
    }

    /**
     * Says whether the machine owes a self-test, which is also what a restart amounts to.
     *
     * <p>A restart takes the machine back to the beginning, so whatever it was standing at or bringing up is
     * not any more. What that does to the session, which is not these phases' business, belongs to the caller.
     */
    public void setNeedsPost(final boolean value) {
        this.needsPost = value;
        this.postEndsAt = 0L;
        this.postHeld = false;
        if (value) {
            this.halted = false;
            this.atFirmware = false;
            this.bootAsked = false;
            this.upSince = 0L;
            this.glasses.clear();
            endDown();
            endMenu();
            endBoot();
        }
    }

    /** Whether the machine is closing down before starting over or switching off. */
    public boolean goingDown() {
        return this.goingDown;
    }

    /** Whether the closing-down under way ends with the machine switched off. */
    public boolean poweringOff() {
        return this.goingDown && this.poweringOff;
    }

    /**
     * Starts the machine closing down, with that long before the self-test begins.
     *
     * <p>Whatever it was standing at or bringing up is over: a machine on its way down is not on its way up.
     */
    public void beginDown(final long now, final int ticks) {
        beginDown(now, ticks, false);
    }

    /** The same, ending with the machine switched off when {@code off}, and in a self-test otherwise. */
    public void beginDown(final long now, final int ticks, final boolean off) {
        this.halted = false;
        endMenu();
        endBoot();
        this.goingDown = true;
        this.poweringOff = off;
        this.downTicksTotal = Math.max(1, ticks);
        this.downEndsAt = now + this.downTicksTotal;
    }

    /** Whether the machine has finished closing down and it is time to test itself again or to switch off. */
    public boolean downDone(final long now) {
        return this.goingDown && !this.downHeld && now >= this.downEndsAt;
    }

    /** Stops the closing-down's clock where it stands, until {@link #releaseDown} lets it go. */
    public void holdDown() {
        this.downHeld = this.goingDown;
    }

    /** Lets a held closing-down go, ending it at once. */
    public void releaseDown(final long now) {
        this.downHeld = false;
        this.downEndsAt = now;
    }

    /** Whether a key has stopped the closing-down's clock. */
    public boolean downHeld() {
        return this.downHeld;
    }

    /** The system has finished coming up, now. */
    public void systemUp(final long now) {
        this.upSince = now;
    }

    /**
     * Whether the machine's system has its disks in use: past its self-test and its boot menu, coming up, up or on its
     * way down. Asked rather than {@link #upFor}, which a machine loaded already running never started counting.
     */
    public boolean systemMounted() {
        return !this.needsPost && !this.halted && !this.atMenu;
    }

    /** How long the system has been up, in ticks; zero for one that has not come up since the power came on. */
    public long upFor(final long now) {
        return this.upSince == 0L ? 0L : Math.max(0L, now - this.upSince);
    }

    /** The tick the system came up on, zero while it is not up: what a save keeps of it. */
    public long upSince() {
        return this.upSince;
    }

    /** Takes back the tick the system came up on, as a save kept it, so a machine loaded running keeps counting. */
    public void restoreUpSince(final long tick) {
        this.upSince = Math.max(0L, tick);
    }

    /** How long this closing-down takes in all, so a screen joining it knows how far along it is. */
    public int downTotal() {
        return this.goingDown ? this.downTicksTotal : 0;
    }

    /** The ticks it still has to run, so a monitor opened part way through joins it where it is. */
    public int downRemaining(final long now) {
        return this.goingDown ? (int) Math.max(0L, this.downEndsAt - now) : 0;
    }

    /** Leaves the closing-down, whichever way it was left. */
    public void endDown() {
        this.goingDown = false;
        this.poweringOff = false;
        this.downHeld = false;
        this.downEndsAt = 0L;
        this.downTicksTotal = 0;
    }

    /**
     * Whether the machine is standing at the end of its self-test with no system coming up: it found nothing to boot,
     * or it stands at its firmware's setup.
     */
    public boolean halted() {
        return this.halted || this.atFirmware;
    }

    /** Leaves the machine at its firmware's setup, where it waits to be told what to start. */
    public void standAtFirmware() {
        this.halted = false;
        this.atFirmware = true;
    }

    /** Whether it stands at its firmware's setup. */
    public boolean atFirmware() {
        return this.atFirmware;
    }

    /** The setup was told what to start: the self-test the machine is in goes on to it. */
    public void bootPastFirmware() {
        this.bootAsked = true;
    }

    /** Whether it was, asked once as the self-test ends. */
    public boolean takeBootAsked() {
        final boolean asked = this.bootAsked;
        this.bootAsked = false;
        return asked;
    }

    /** Leaves the machine at its own failure, where it waits for a key rather than for a clock. */
    public void halt() {
        this.halted = true;
    }

    /** A key was pressed at the failure: the machine goes on to whatever it can still be asked for. */
    public void resume() {
        this.halted = false;
        this.atFirmware = false;
    }

    /** Whether the machine has yet to work out how long its self-test will take. */
    public boolean postUntimed() {
        return this.needsPost && this.postEndsAt == 0L;
    }

    /** Says when the self-test this machine is in will end. */
    public void timePost(final long endsAt) {
        this.postEndsAt = endsAt;
    }

    /** Whether the self-test has run its course and it is time to boot: never while its one-time menu is open. */
    public boolean postDone(final long now) {
        return this.needsPost && this.postEndsAt != 0L && now >= this.postEndsAt && !this.postHeld;
    }

    /** F12 opened the one-time boot menu: the self-test waits at its end for a choice. */
    public void holdPost() {
        this.postHeld = this.needsPost;
    }

    /** Whether the self-test waits at its end for a choice from its one-time boot menu. */
    public boolean postHeld() {
        return this.postHeld;
    }

    /** The one-time boot menu was put away, or a choice made from it: the self-test ends as it would have. */
    public void releasePost() {
        this.postHeld = false;
    }

    /**
     * The ticks the self-test still has to run, so a monitor opened halfway through shows the rest of it
     * rather than starting over. A machine that has not worked its length out yet answers nothing.
     */
    public int postRemaining(final long now) {
        return this.needsPost && this.postEndsAt != 0L ? (int) Math.max(0L, this.postEndsAt - now) : 0;
    }

    /** Whether the machine is stopped at its boot menu. */
    public boolean atMenu() {
        return this.atMenu;
    }

    /** Stops the machine at its boot menu, with that long before it goes on by itself. */
    public void beginMenu(final long now, final int ticks) {
        beginMenu(now, ticks, null);
    }

    /** The same, at the menu of {@code manager}, which decides whether a choice hands over to another's. */
    public void beginMenu(final long now, final int ticks, @Nullable final BootManager manager) {
        this.halted = false;
        this.atMenu = true;
        this.menuEndsAt = ticks > 0 ? now + ticks : 0L;
        this.menuOf = manager;
    }

    /** Whose boot menu the machine stands at, or null when it is not known. */
    @Nullable
    public BootManager menuOf() {
        return this.menuOf;
    }

    /** The ticks left on the menu's clock, or zero once a key has stopped it. */
    public int menuRemaining(final long now) {
        return this.atMenu && this.menuEndsAt != 0L ? (int) Math.max(0L, this.menuEndsAt - now) : 0;
    }

    /** A key was pressed: the machine waits at the menu for as long as it takes. */
    public void holdMenu() {
        this.menuEndsAt = 0L;
    }

    /** Whether the menu's clock has run out and the machine should go on by itself. */
    public boolean menuDone(final long now) {
        return this.atMenu && this.menuEndsAt != 0L && now >= this.menuEndsAt;
    }

    /** Leaves the menu, whichever way it was left. */
    public void endMenu() {
        this.atMenu = false;
        this.menuEndsAt = 0L;
    }

    /** Whether the system is coming up right now. */
    public boolean booting() {
        return this.booting;
    }

    /** Whether the machine has yet to work out how long its system takes to come up. */
    public boolean bootUntimed() {
        return this.booting && this.bootEndsAt == 0L;
    }

    /** Starts the system coming up; how long it takes is worked out on the next tick. */
    public void beginBoot() {
        this.halted = false;
        this.booting = true;
        this.bootEndsAt = 0L;
    }

    /** Says how long this coming-up takes, and so when it ends. */
    public void timeBoot(final long now, final int ticks) {
        timeBoot(now, ticks, DiskCheck.NONE);
    }

    /**
     * Says how long this coming-up takes, the check of disks left unclean at its head included, and so when it ends.
     */
    public void timeBoot(final long now, final int ticks, final DiskCheck check) {
        this.diskCheck = check;
        this.bootTicksTotal = Math.max(1, ticks + check.ticks());
        this.bootEndsAt = now + this.bootTicksTotal;
    }

    /** The check of disks at the head of the coming-up under way, or {@link DiskCheck#NONE}. */
    public DiskCheck diskCheck() {
        return this.booting ? this.diskCheck : DiskCheck.NONE;
    }

    /** How long the coming-up under way takes in all. */
    public int bootTotal() {
        return this.booting ? this.bootTicksTotal : 0;
    }

    /** Whether the system has finished coming up and it is time to hand over to it. */
    public boolean bootDone(final long now) {
        return this.booting && this.bootEndsAt != 0L && now >= this.bootEndsAt;
    }

    /** The ticks the system still needs, so a monitor opened part way through joins it where it is. */
    public int bootRemaining(final long now) {
        return this.booting && this.bootEndsAt != 0L ? (int) Math.max(0L, this.bootEndsAt - now) : 0;
    }

    /** The system is up, or the machine is going down: either way it is no longer coming up. */
    public void endBoot() {
        this.booting = false;
        this.bootEndsAt = 0L;
        this.bootTicksTotal = 0;
        this.diskCheck = DiskCheck.NONE;
    }

    /**
     * What the power going one way or the other does to the phases: whatever was under way is not any more,
     * and a machine coming on owes a self-test before anything else.
     */
    public void powered(final boolean on) {
        /*
         * Standing at a failure is part of what was under way too. Kept across a power cycle, it outlived the
         * self-test that found it and could send a machine that was just switched on past its new one.
         */
        this.halted = false;
        this.atFirmware = false;
        this.bootAsked = false;
        this.upSince = 0L;
        this.postHeld = false;
        this.glasses.clear();
        endDown();
        endMenu();
        endBoot();
        if (on) {
            this.needsPost = true;
            this.postEndsAt = 0L;
        }
    }
}
