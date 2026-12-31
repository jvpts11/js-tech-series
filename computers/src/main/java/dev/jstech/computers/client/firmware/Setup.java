/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import static dev.jstech.computers.client.FirmwareScreenTexts.NEEDS_HARDWARE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_INSTALLABLE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_INSTALLER_ON_MEDIUM;

import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.hardware.AutoTune;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareHouseState;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.FirmwareListingPayload;
import dev.jstech.computers.os.InstallMode;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A firmware setup, whichever age's face it wears: what the machine said of itself, the page and the line the player
 * is on, what they have changed and not saved, and what each key does. The faces ({@link ISetupFace}) only paint it,
 * so every firmware boots, orders, installs, formats and tunes the same way.
 *
 * <p>What the player changes on the tuning and the storage pages is kept here until it is saved, as in a real setup;
 * booting, installing, formatting and putting a disk first are done at once.
 */
public final class Setup {

    private final ISetupFace face;
    private final Era era;
    private final ISetupLink link;
    private @Nullable FirmwareStatePayload state;
    private List<FirmwareStatePayload.Entry> rows = List.of();
    private SetupPage page;
    /* The boot device chosen, the line of the home menu, of the tuning page and of the way out. */
    private int selected;
    private int menuLine;
    private int tuningLine;
    private int exitLine;
    private int clock;
    private int millivolts;
    /* The settings the tuning page was filled from, so an answer does not write over what is being changed. */
    private @Nullable Overclock filledFrom;
    private RaidMode raid = RaidMode.NONE;
    /* Whether a change to a working array was asked for once: the second time does it, as formatting does. */
    private boolean raidArmed;
    private @Nullable FirmwareStatePayload.Entry formatArmed;
    private String notice = "";
    private long noticeUntil;
    private int held;
    /* Whether what is being changed was told by the machine before what it runs at. */
    private boolean told;

    private static final long NOTICE_LASTS = 5_000L;
    /** The ways out, as the exit page lists them. */
    static final List<SetupCommand> WAYS_OUT = List.of(SetupCommand.SAVE, SetupCommand.LEAVE, SetupCommand.DEFAULTS);

    /**
     * @param face how it looks
     * @param era  the machine's age, which its buses and what its processor holds go by
     * @param link what it asks of the machine
     */
    public Setup(final ISetupFace face, final Era era, final ISetupLink link) {
        this.face = face;
        this.era = era;
        this.link = link;
        this.page = face.pages().getFirst();
    }

    /** Takes what the machine says of itself, keeping the player where they were. */
    public void accept(@Nullable final FirmwareStatePayload said) {
        final boolean first = this.state == null;
        final FirmwareStatePayload.Entry on = chosen();
        this.state = said;
        this.rows = said == null ? List.of() : BootOrder.of(said);
        if (first && !this.told) {
            this.raid = currentRaid();
        }
        final int again = on == null ? -1 : BootOrder.indexOf(this.rows, on);
        this.selected = Math.clamp(again >= 0 ? again : this.selected, 0, Math.max(0, this.rows.size() - 1));
        final FirmwareStatePayload.Tuning tuning = tuning();
        final Overclock set = tuning == null ? null : new Overclock(tuning.clock(), tuning.millivolts());
        if (set != null && !set.equals(this.filledFrom)) {
            this.filledFrom = set;
            // What somebody at it was changing already stands over what the machine runs at.
            if (!first || !this.told) {
                this.clock = set.clock();
                this.millivolts = set.millivolts();
            }
        }
        if (said != null) {
            this.face.told(this);
        }
    }

    /** Declares what is chosen and changed on it, and what its face keeps: everybody at the machine sees it alike. */
    public void shares(final SharedFields fields) {
        fields.one("setup_page", () -> this.page, to -> {
            if (to != null && this.face.pages().contains(to)) {
                this.page = to;
            }
        }, SetupPage.values())
                .number("setup_row", () -> this.selected, to -> this.selected = Math.max(0, to))
                .number("setup_menu", () -> this.menuLine, to -> this.menuLine = Math.max(0, to))
                .number("setup_tuning", () -> this.tuningLine, to -> this.tuningLine = Math.max(0, to))
                .number("setup_exit", () -> this.exitLine,
                        to -> this.exitLine = Math.clamp(to, 0, WAYS_OUT.size() - 1))
                .number("setup_clock", () -> this.clock, to -> {
                    this.clock = to;
                    this.told |= this.state == null;
                })
                .number("setup_millivolts", () -> this.millivolts, to -> this.millivolts = to)
                .one("setup_raid", () -> this.raid, to -> this.raid = to == null ? RaidMode.NONE : to,
                        RaidMode.values());
        this.face.shares(fields);
    }

    /** What the machine last said of itself; null until it has answered. */
    public @Nullable FirmwareStatePayload state() {
        return this.state;
    }

    public Era era() {
        return this.era;
    }

    public ISetupFace face() {
        return this.face;
    }

    public SetupPage page() {
        return this.page;
    }

    /** Turns to a page, with nothing armed on it. */
    public void open(final SetupPage to) {
        this.page = to;
        this.formatArmed = null;
        this.raidArmed = false;
        this.raid = currentRaid();
        this.exitLine = 0;
    }

    /** Whether the home page is a menu of lines, rather than the boot devices themselves. */
    boolean homeIsMenu() {
        return !this.face.menu().isEmpty();
    }

    /** Whether the page the player is on lists the boot devices, so the keys that work on them answer. */
    public boolean onDevices() {
        return this.page == SetupPage.BOOT || this.page == SetupPage.HOME && !homeIsMenu();
    }

    // The boot devices

    /** What the machine can start from, in the order it goes through them, the network last. */
    public List<FirmwareStatePayload.Entry> rows() {
        return this.rows;
    }

    public int selected() {
        return this.selected;
    }

    /** Puts the choice on a boot device. */
    public void select(final int row) {
        if (row >= 0 && row < this.rows.size() && row != this.selected) {
            this.selected = row;
            this.formatArmed = null;
        }
    }

    /** Puts the choice on a boot device, or starts it when it was there already: what a click on one does. */
    void clicked(final int row) {
        if (row == this.selected) {
            start();
        } else {
            select(row);
        }
    }

    public @Nullable FirmwareStatePayload.Entry chosen() {
        return this.selected >= 0 && this.selected < this.rows.size() ? this.rows.get(this.selected) : null;
    }

    /** Whether the machine has an installer it can start. */
    boolean hasInstaller() {
        return this.rows.stream().anyMatch(e -> e.kind() == FirmwareStatePayload.KIND_MEDIA && e.bootable());
    }

    /** Starts the machine from the chosen device. */
    public void start() {
        final FirmwareStatePayload.Entry e = chosen();
        if (e == null) {
            return;
        }
        if (e.kind() == FirmwareStatePayload.KIND_NETWORK) {
            // The firmware asks the Mirror first, and its menu comes up when it answers.
            this.link.askNetwork();
            return;
        }
        if (!e.bootable()) {
            refuse(e);
            return;
        }
        /*
         * Starting a guided installer is installing it, one act, through the installation's own sequence; a live medium
         * (Arch, Gentoo) really is only started, and its system is put on the disk by hand afterwards.
         *
         * Nothing is closed here in any of these: the machine puts the next screen up and this one goes when that one
         * arrives. A close sent right behind the request is handled after it, and closes the screen it opened.
         */
        if (e.kind() == FirmwareStatePayload.KIND_MEDIA && e.installMode() == InstallMode.GUIDED.id()) {
            this.link.onMedium(FirmwareActionPayload.ACTION_INSTALL, e, installTarget());
        } else if (e.kind() == FirmwareStatePayload.KIND_MEDIA) {
            this.link.onMedium(FirmwareActionPayload.ACTION_BOOT_MEDIA, e, -1);
        } else {
            this.link.act(FirmwareActionPayload.ACTION_BOOT_DISK, e.ref(), -1);
        }
    }

    /** Installs a system: from the chosen medium, or from whatever installer the machine has. */
    public void install() {
        final FirmwareStatePayload.Entry e = onDevices() ? chosen() : null;
        if (e != null && e.kind() != FirmwareStatePayload.KIND_DISK) {
            start();
            return;
        }
        if (!hasInstaller()) {
            /*
             * An installer the machine holds and cannot start is refused for its own reason, the one its row gives
             * when it is chosen: "no installable system" was said with one listed right above it.
             */
            for (final FirmwareStatePayload.Entry row : this.rows) {
                if (row.kind() == FirmwareStatePayload.KIND_MEDIA && row.installMode() >= 0 && !row.bootable()) {
                    refuse(row);
                    return;
                }
            }
            notice(NO_INSTALLABLE.text());
            return;
        }
        // A reference of -1 asks for any installer the machine has.
        this.link.act(FirmwareActionPayload.ACTION_INSTALL, -1L, installTarget());
    }

    private int installTarget() {
        return this.state == null ? -1 : this.state.installTargetSlot();
    }

    // A maker's own firmware

    /** What a maker's firmware reads of the machine besides; a PC's nothing before it has said. */
    public FirmwareHouseState house() {
        return this.state == null ? FirmwareHouseState.NONE : this.state.house();
    }

    /**
     * Starts the machine from a device this once, going on from where it stands, or with its memory cleared first,
     * which is through its self-test. A medium with an installer on it is installed from, and the network's systems are
     * asked for, as {@link #start} does.
     */
    void startNow(final FirmwareStatePayload.Entry e, final boolean clear) {
        if (e.kind() == FirmwareStatePayload.KIND_DISK && e.bootable()) {
            this.link.onSystem(clear ? FirmwareActionPayload.ACTION_CLEAR_START
                    : FirmwareActionPayload.ACTION_START_NOW, e);
            return;
        }
        this.selected = Math.max(0, BootOrder.indexOf(this.rows, e));
        start();
    }

    /** Why a device cannot be started, or empty when it can. */
    String refusal(final FirmwareStatePayload.Entry e) {
        if (e.bootable()) {
            return "";
        }
        if (e.kind() == FirmwareStatePayload.KIND_MEDIA) {
            return GameText.resolve(e.installMode() < 0 ? NO_INSTALLER_ON_MEDIUM.text()
                    : NEEDS_HARDWARE.with(systemNameOf(e), e.note()));
        }
        return GameText.resolve(e.note().isEmpty() ? SetupTexts.NOTHING_ON_IT.text() : e.note());
    }

    /** Asks the machine for one of the firmware's actions about {@code ref}. */
    void act(final int action, final long ref) {
        this.link.act(action, ref, -1);
    }

    /** Asks for a folder of a disk, which the face is handed when it comes. */
    void list(final int slot, final String folder) {
        this.link.list(slot, folder);
    }

    /** Hands the face the folder it asked for. */
    public void listed(final List<FirmwareListingPayload.Line> files) {
        this.face.listed(files, this);
    }

    /** Has the machine start by itself, or stop at its own firmware every time. */
    void autoBoot(final boolean on) {
        act(FirmwareActionPayload.ACTION_AUTO_BOOT, on ? 1L : 0L);
    }

    void switchOff() {
        this.link.switchOff();
    }

    /** Sets the array to a mode; whether it was, since a working one is only armed the first time it is asked for. */
    boolean array(final RaidMode mode) {
        if (mode != this.raid) {
            this.raid = mode;
            this.raidArmed = false;
        }
        final boolean changes = mode != currentRaid();
        applyRaid();
        return changes && !this.raidArmed;
    }

    /** Erases the chosen disk; asked twice, the first time only arms it. */
    public void format() {
        final FirmwareStatePayload.Entry e = onDevices() ? chosen() : null;
        if (e == null || e.kind() != FirmwareStatePayload.KIND_DISK) {
            if (onDevices()) {
                notice(SetupTexts.CHOOSE_A_DISK.text());
            }
            return;
        }
        if (this.formatArmed == null || this.formatArmed.ref() != e.ref()) {
            this.formatArmed = e;
            return;
        }
        this.formatArmed = null;
        this.link.act(FirmwareActionPayload.ACTION_FORMAT, e.ref(), -1);
    }

    /** Whether formatting the chosen disk was asked for once. */
    boolean formatArmed() {
        return this.formatArmed != null;
    }

    /** Puts a disk first in the order the machine starts from. */
    public void putFirst(final int row) {
        final FirmwareStatePayload.Entry e = row >= 0 && row < this.rows.size() ? this.rows.get(row) : null;
        if (e != null && e.kind() == FirmwareStatePayload.KIND_DISK && this.state != null
                && this.state.bootSlot() != e.ref()) {
            this.link.act(FirmwareActionPayload.ACTION_SET_BOOT, e.ref(), -1);
        }
    }

    /* Hands the first place on to the next disk, when the first one is chosen. */
    private void putBack() {
        final FirmwareStatePayload.Entry first = chosen();
        if (this.selected != 0 || first == null) {
            return;
        }
        for (int row = 1; row < this.rows.size(); row++) {
            final FirmwareStatePayload.Entry e = this.rows.get(row);
            if (e.kind() == FirmwareStatePayload.KIND_DISK && e.ref() != first.ref()) {
                putFirst(row);
                return;
            }
        }
    }

    /* Says in the footer why a device cannot be started. */
    private void refuse(final FirmwareStatePayload.Entry e) {
        notice(Text.literal(refusal(e)));
    }

    /* The system a medium carries, by its own name, asked of the registry rather than read out of the row. */
    private static String systemNameOf(final FirmwareStatePayload.Entry e) {
        final ResourceLocation id = ResourceLocation.tryParse(e.osId());
        final OsDef os = id == null ? null : OsRegistry.getOs(id);
        return os != null ? os.displayName() : e.osId();
    }

    // The processor's clock

    /** What the processors are set to and may be set to; null for a machine that is not tuned. */
    public @Nullable FirmwareStatePayload.Tuning tuning() {
        return this.state == null ? null : this.state.tuning();
    }

    /** What the player is setting the processors to. */
    public Overclock draft() {
        return new Overclock(this.clock, this.millivolts);
    }

    /** The lines of the tuning page, in order. */
    List<TuningLine> tuningLines() {
        final List<TuningLine> lines = new ArrayList<>(List.of(TuningLine.CLOCK, TuningLine.VOLTAGE));
        if (this.face.keepsProfile()) {
            lines.add(TuningLine.PROFILE);
        }
        lines.add(TuningLine.SAVE);
        lines.add(TuningLine.DEFAULTS);
        if (this.face.extra() != ISetupFace.Extra.NONE) {
            lines.add(TuningLine.EXTRA);
        }
        return lines;
    }

    boolean onTuningLine(final TuningLine line) {
        final List<TuningLine> lines = tuningLines();
        return lines.get(Math.min(this.tuningLine, lines.size() - 1)) == line;
    }

    /** Puts the player on a line of the tuning page. */
    void pickTuning(final TuningLine line) {
        this.tuningLine = Math.max(0, tuningLines().indexOf(line));
    }

    /** Moves a line's value a step up or down. */
    void change(final TuningLine line, final int way) {
        final FirmwareStatePayload.Tuning tuning = tuning();
        if (tuning == null) {
            return;
        }
        pickTuning(line);
        final Overclock next = switch (line) {
            case CLOCK -> new Overclock(this.clock + way * Overclock.CLOCK_STEP, this.millivolts);
            case VOLTAGE -> new Overclock(this.clock, this.millivolts + way * Overclock.VOLT_STEP);
            case PROFILE -> draft().equals(tuning.kept()) ? Overclock.STOCK : tuning.kept();
            default -> draft();
        };
        draft(next.within(tuning.unlocked()));
    }

    /** Puts a line on a value, as a slider does, saving nothing. */
    void slide(final TuningLine line, final int value) {
        final FirmwareStatePayload.Tuning tuning = tuning();
        if (tuning == null) {
            return;
        }
        pickTuning(line);
        draft((line == TuningLine.CLOCK ? new Overclock(value, this.millivolts) : new Overclock(this.clock,
                Math.round(value / (float) Overclock.VOLT_STEP) * Overclock.VOLT_STEP)).within(tuning.unlocked()));
    }

    /** Puts the page on those settings, saving nothing. */
    void draft(final Overclock settings) {
        this.clock = settings.clock();
        this.millivolts = settings.millivolts();
    }

    /** Does what a button of the tuning page is for. */
    void press(final TuningLine line) {
        final FirmwareStatePayload.Tuning tuning = tuning();
        if (tuning == null) {
            return;
        }
        pickTuning(line);
        switch (line) {
            case SAVE -> saveTuning();
            case DEFAULTS -> draft(Overclock.STOCK);
            case EXTRA -> {
                switch (this.face.extra()) {
                    case UNDO -> draft(new Overclock(tuning.clock(), tuning.millivolts()));
                    case KEEP -> {
                        this.link.act(FirmwareActionPayload.ACTION_KEEP_PROFILE, this.clock, this.millivolts);
                        notice(SetupTexts.PROFILE_KEPT.text());
                    }
                    case BEST -> draft(best(tuning));
                    case NONE -> {
                    }
                }
            }
            default -> {
            }
        }
    }

    /** The settings the board would choose by itself for the processor as warm as it is now. */
    Overclock best(final FirmwareStatePayload.Tuning tuning) {
        return AutoTune.best(made(tuning), tuning.cheapest(), tuning.unlocked(), celsius(), tuning.stockWatts(),
                tuning.coolerWatts());
    }

    /** How hot the processor is, in °C; a room's warmth over nothing when the machine does not say. */
    int celsius() {
        return this.state == null || this.state.thermal() == null ? 40 : this.state.thermal().celsius();
    }

    /** Whether the clock on the page would hold, as warm as the processor is now. */
    Overclock.Verdict verdict(final FirmwareStatePayload.Tuning tuning) {
        return draft().verdict(made(tuning), tuning.cheapest(), celsius());
    }

    /** The age of the processors themselves, which what they hold goes by; the board's when they do not say. */
    Era made(final FirmwareStatePayload.Tuning tuning) {
        final Era said = EraCodecs.orNone(tuning.cpuEra());
        return said == null ? this.era : said;
    }

    /* The machine takes the settings and starts over with them. */
    private void saveTuning() {
        this.link.act(FirmwareActionPayload.ACTION_OVERCLOCK, this.clock, this.millivolts);
    }

    // The storage controller

    /** The mode the machine's array is in; independent volumes before the machine has said. */
    public RaidMode currentRaid() {
        return this.state == null ? RaidMode.NONE : RaidMode.find(this.state.raid().mode());
    }

    /** The mode the player is on. */
    public RaidMode raid() {
        return this.raid;
    }

    boolean raidArmed() {
        return this.raidArmed;
    }

    /** Whether the controller has the drives a mode needs. */
    boolean usable(final RaidMode mode) {
        return this.state != null && this.state.raid().present()
                && (mode == RaidMode.NONE || this.state.raid().drives() >= mode.minDrives());
    }

    /** Puts the player on a mode, or applies it when they were on it already: what a click on one does. */
    void clicked(final RaidMode mode) {
        if (mode == this.raid) {
            applyRaid();
        } else {
            this.raid = mode;
            this.raidArmed = false;
        }
    }

    /** Sets the array to the chosen mode; a working array may lose what it holds, so that is asked twice. */
    void applyRaid() {
        final RaidMode now = currentRaid();
        if (this.raid == now || !usable(this.raid)) {
            this.raidArmed = false;
            return;
        }
        if (now != RaidMode.NONE && !this.raidArmed) {
            this.raidArmed = true;
            return;
        }
        this.raidArmed = false;
        this.link.act(FirmwareActionPayload.ACTION_RAID_MODE, this.raid.id(), -1);
    }

    // The home menu, the way out and the footer

    int menuLine() {
        return this.menuLine;
    }

    void pickMenu(final int line) {
        this.menuLine = line;
    }

    int exitLine() {
        return this.exitLine;
    }

    /** Does what a line of a menu is for. */
    public void run(final SetupCommand command) {
        switch (command) {
            case BOOT -> open(SetupPage.BOOT);
            case TUNING -> open(SetupPage.TUNING);
            case STORAGE -> open(SetupPage.STORAGE);
            case SYSTEM -> open(SetupPage.SYSTEM);
            case CARDS -> open(SetupPage.CARDS);
            case HEALTH -> open(SetupPage.HEALTH);
            case DEFAULTS -> {
                draft(Overclock.STOCK);
                this.raid = currentRaid();
                notice(SetupTexts.DEFAULTS_LOADED.text());
            }
            case INSTALL -> install();
            case FORMAT -> {
                open(this.face.pages().contains(SetupPage.BOOT) ? SetupPage.BOOT : this.face.pages().getFirst());
                notice(SetupTexts.CHOOSE_A_DISK.text());
            }
            case NETWORK -> {
                if (this.state != null && this.state.network() != null) {
                    this.link.askNetwork();
                } else {
                    notice(SetupTexts.NO_NETWORK_BOOT.text());
                }
            }
            case SAVE -> saveAndLeave();
            case LEAVE -> this.link.leave();
        }
    }

    /** Whether the player changed something that is not saved. */
    boolean changed() {
        final FirmwareStatePayload.Tuning tuning = tuning();
        return tuning != null && !draft().equals(new Overclock(tuning.clock(), tuning.millivolts()));
    }

    /** Keeps what was changed and leaves: new settings of the processor start the machine over. */
    void saveAndLeave() {
        if (changed()) {
            saveTuning();
        } else {
            this.link.leave();
        }
    }

    /** Says something in the footer for a few seconds. */
    public void notice(final Text text) {
        this.notice = GameText.resolve(text);
        this.noticeUntil = System.currentTimeMillis() + NOTICE_LASTS;
    }

    /** What the footer has to say instead of its keys: a refusal, or what a second press will do; or empty. */
    String warning() {
        if (System.currentTimeMillis() < this.noticeUntil) {
            return this.notice;
        }
        if (this.raidArmed) {
            return GameText.resolve(SetupTexts.RAID_AGAIN.text());
        }
        return this.formatArmed == null ? "" : GameText.resolve(SetupTexts.FORMAT_AGAIN.with(
                this.formatArmed.label()));
    }

    // The keys

    /** The modifiers held with the key being taken, for a face with a line typed on it. */
    int held() {
        return this.held;
    }

    /** Takes a key pressed alone; whether the setup had a use for it. */
    public boolean key(final int key) {
        return this.key(key, 0);
    }

    /** Takes a key pressed with {@code modifiers} held; whether the setup had a use for it. */
    public boolean key(final int key, final int modifiers) {
        this.held = modifiers;
        if (this.face.key(key, this)) {
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE -> escape();
            case GLFW.GLFW_KEY_TAB -> next(1);
            case GLFW.GLFW_KEY_F10 -> saveAndLeave();
            case GLFW.GLFW_KEY_UP -> vertical(-1);
            case GLFW.GLFW_KEY_DOWN -> vertical(1);
            case GLFW.GLFW_KEY_LEFT -> horizontal(-1);
            case GLFW.GLFW_KEY_RIGHT -> horizontal(1);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> enter();
            case GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_KP_ADD, GLFW.GLFW_KEY_PAGE_UP -> more(1);
            case GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_KP_SUBTRACT, GLFW.GLFW_KEY_PAGE_DOWN -> more(-1);
            case GLFW.GLFW_KEY_F -> format();
            case GLFW.GLFW_KEY_I -> install();
            default -> {
                return digit(key - GLFW.GLFW_KEY_1);
            }
        }
        return true;
    }

    /** Leaves the page for the home page, or the setup from there. */
    void escape() {
        if (this.face.backHome() && this.page != this.face.pages().getFirst()) {
            open(this.face.pages().getFirst());
        } else {
            this.link.leave();
        }
    }

    /** Turns {@code way} pages on. */
    void next(final int way) {
        final List<SetupPage> pages = this.face.pages();
        open(pages.get(Math.floorMod(pages.indexOf(this.page) + way, pages.size())));
    }

    /* A number picks the device it stands for, from a home menu too, where it opens their page. */
    private boolean digit(final int row) {
        if (row < 0 || row > 8) {
            return false;
        }
        if (row < this.rows.size()) {
            if (this.page == SetupPage.HOME && homeIsMenu()) {
                open(SetupPage.BOOT);
            }
            if (onDevices()) {
                select(row);
            }
        }
        return true;
    }

    private void vertical(final int way) {
        if (onDevices()) {
            select(Math.clamp(this.selected + way, 0, Math.max(0, this.rows.size() - 1)));
            return;
        }
        switch (this.page) {
            case HOME -> this.menuLine = SetupMenus.vertical(this.face.menu(), this.menuLine, way);
            case TUNING -> this.tuningLine = Math.clamp(this.tuningLine + way, 0, tuningLines().size() - 1);
            case STORAGE -> {
                this.raid = way < 0 ? this.raid.previous() : this.raid.next();
                this.raidArmed = false;
            }
            case EXIT -> this.exitLine = Math.clamp(this.exitLine + way, 0, WAYS_OUT.size() - 1);
            default -> {
            }
        }
    }

    private void horizontal(final int way) {
        if (onDevices()) {
            select(Math.clamp(this.selected + way, 0, Math.max(0, this.rows.size() - 1)));
        } else if (this.page == SetupPage.HOME) {
            this.menuLine = SetupMenus.horizontal(this.face.menu(), this.menuLine, way);
        } else if (this.page == SetupPage.TUNING) {
            final TuningLine line = tuningLines().get(Math.min(this.tuningLine, tuningLines().size() - 1));
            if (line.changes()) {
                change(line, way);
            } else {
                this.tuningLine = Math.clamp(this.tuningLine + way, 0, tuningLines().size() - 1);
            }
        }
    }

    /* Plus and minus: a line's value on the tuning page, a disk's place in the order on the boot devices'. */
    private void more(final int way) {
        if (onDevices()) {
            if (way > 0) {
                putFirst(this.selected);
            } else {
                putBack();
            }
        } else if (this.page == SetupPage.TUNING) {
            final TuningLine line = tuningLines().get(Math.min(this.tuningLine, tuningLines().size() - 1));
            if (line.changes()) {
                change(line, way);
            }
        }
    }

    private void enter() {
        if (onDevices()) {
            start();
            return;
        }
        switch (this.page) {
            case HOME -> run(SetupMenus.at(this.face.menu(), this.menuLine).command());
            case TUNING -> {
                final TuningLine line = tuningLines().get(Math.min(this.tuningLine, tuningLines().size() - 1));
                press(line.changes() ? TuningLine.SAVE : line);
            }
            case STORAGE -> applyRaid();
            case EXIT -> run(WAYS_OUT.get(this.exitLine));
            // Nothing on the pages that only read the machine is there to be chosen.
            default -> {
            }
        }
    }

    /** One line of the tuning page: a value to change, or a button. */
    enum TuningLine {
        CLOCK, VOLTAGE, PROFILE, SAVE, DEFAULTS, EXTRA;

        boolean changes() {
            return this == CLOCK || this == VOLTAGE || this == PROFILE;
        }
    }
}
