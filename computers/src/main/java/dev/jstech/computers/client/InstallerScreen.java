/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import static dev.jstech.computers.client.FirmwareScreenTexts.of;
import static dev.jstech.computers.client.InstallerScreenTexts.AND_EVERY_FILE;
import static dev.jstech.computers.client.InstallerScreenTexts.ANSWER;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_COMPONENTS_INTRO_1;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_COMPONENTS_INTRO_2;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_COMPONENT_BASE;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_COMPONENT_KERNEL;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_COMPONENT_PORTS;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DESKTOP_INTRO_1;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DESKTOP_INTRO_2;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DESKTOP_NONE;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DISK_AUTO;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DISK_AUTO_ERASE;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DISK_AUTO_ERASE_FILES;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DISK_BESIDE;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DISK_EMPTY;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DISK_INTRO;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DISK_TABLE_ROW;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DONE_LINE_1;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_DONE_LINE_2;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_EXTRACTING;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_EXTRACT_DONE;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_EXTRACT_IN_PROGRESS;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_EXTRACT_WAITING;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_MIRROR_INTRO;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_OVERALL_PROGRESS;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_MIRROR_NONE;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_MIRROR_OPTION;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_NAME_BODY_1;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_NAME_BODY_2;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_SERVICES_INTRO_1;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_SERVICES_INTRO_2;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_SERVICE_CRON;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_SERVICE_SSHD;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_WELCOME_BODY_1;
import static dev.jstech.computers.client.InstallerScreenTexts.BSD_WELCOME_BODY_2;
import static dev.jstech.computers.client.InstallerScreenTexts.CANNOT_UNDO;
import static dev.jstech.computers.client.InstallerScreenTexts.COLUMN_DISK;
import static dev.jstech.computers.client.InstallerScreenTexts.COLUMN_FREE;
import static dev.jstech.computers.client.InstallerScreenTexts.COLUMN_HOLDS;
import static dev.jstech.computers.client.InstallerScreenTexts.COLUMN_SIZE;
import static dev.jstech.computers.client.InstallerScreenTexts.COMPLETE;
import static dev.jstech.computers.client.InstallerScreenTexts.COMPUTER_NAME;
import static dev.jstech.computers.client.InstallerScreenTexts.COPYING;
import static dev.jstech.computers.client.InstallerScreenTexts.DISK;
import static dev.jstech.computers.client.InstallerScreenTexts.DISK_ANSWER;
import static dev.jstech.computers.client.InstallerScreenTexts.DISK_NARROW;
import static dev.jstech.computers.client.InstallerScreenTexts.DISK_WIDE;
import static dev.jstech.computers.client.InstallerScreenTexts.DONE;
import static dev.jstech.computers.client.InstallerScreenTexts.ERASE_ASK;
import static dev.jstech.computers.client.InstallerScreenTexts.ERASE_ASK_NAMED;
import static dev.jstech.computers.client.InstallerScreenTexts.ERASE_KEYS;
import static dev.jstech.computers.client.InstallerScreenTexts.EVERY_FILE;
import static dev.jstech.computers.client.InstallerScreenTexts.FOUND_DISK;
import static dev.jstech.computers.client.InstallerScreenTexts.FRAME_RESTARTS_SEVERAL;
import static dev.jstech.computers.client.InstallerScreenTexts.FREE;
import static dev.jstech.computers.client.InstallerScreenTexts.GENERATION;
import static dev.jstech.computers.client.InstallerScreenTexts.HOLDS_FREE;
import static dev.jstech.computers.client.InstallerScreenTexts.HUB_FOOT;
import static dev.jstech.computers.client.InstallerScreenTexts.INSTALLATION_MEDIUM;
import static dev.jstech.computers.client.InstallerScreenTexts.INSTALLED;
import static dev.jstech.computers.client.InstallerScreenTexts.INSTALLING_ON;
import static dev.jstech.computers.client.InstallerScreenTexts.MEMORY;
import static dev.jstech.computers.client.InstallerScreenTexts.MIRROR_FIRST;
import static dev.jstech.computers.client.InstallerScreenTexts.MIRROR_SECOND;
import static dev.jstech.computers.client.InstallerScreenTexts.NAME_HELP_FIRST;
import static dev.jstech.computers.client.InstallerScreenTexts.NAME_HELP_SECOND;
import static dev.jstech.computers.client.InstallerScreenTexts.NEEDS;
import static dev.jstech.computers.client.InstallerScreenTexts.NEEDS_ON_DISK;
import static dev.jstech.computers.client.InstallerScreenTexts.NOTHING;
import static dev.jstech.computers.client.InstallerScreenTexts.NOT_SET;
import static dev.jstech.computers.client.InstallerScreenTexts.NO_DISK_SELECTED;
import static dev.jstech.computers.client.InstallerScreenTexts.NO_DISK_WITH_ROOM;
import static dev.jstech.computers.client.InstallerScreenTexts.MEDIUM_DESKTOPS;
import static dev.jstech.computers.client.InstallerScreenTexts.NO_MIRROR;
import static dev.jstech.computers.client.InstallerScreenTexts.NO_ROOM_ANYWHERE;
import static dev.jstech.computers.client.InstallerScreenTexts.NO_ROOM_HERE;
import static dev.jstech.computers.client.InstallerScreenTexts.NO_SYSTEM;
import static dev.jstech.computers.client.InstallerScreenTexts.OK;
import static dev.jstech.computers.client.InstallerScreenTexts.PREPARES;
import static dev.jstech.computers.client.InstallerScreenTexts.PROCESSOR;
import static dev.jstech.computers.client.InstallerScreenTexts.READING;
import static dev.jstech.computers.client.InstallerScreenTexts.READING_MEDIUM;
import static dev.jstech.computers.client.InstallerScreenTexts.READING_NETWORK;
import static dev.jstech.computers.client.InstallerScreenTexts.RESTARTS_WHEN_FINISHED;
import static dev.jstech.computers.client.InstallerScreenTexts.RESTART_TO_START;
import static dev.jstech.computers.client.InstallerScreenTexts.SECOND_LEFT;
import static dev.jstech.computers.client.InstallerScreenTexts.SECOND_LEFT_MEDIUM;
import static dev.jstech.computers.client.InstallerScreenTexts.SECOND_LEFT_SENTENCE;
import static dev.jstech.computers.client.InstallerScreenTexts.SECONDS_LEFT;
import static dev.jstech.computers.client.InstallerScreenTexts.SECONDS_LEFT_MEDIUM;
import static dev.jstech.computers.client.InstallerScreenTexts.SECONDS_LEFT_SENTENCE;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_AGAIN_OPTION;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_BESIDE_OPTION;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_CHOOSE_DISK;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_DONE_BOOT_ORDER;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_DONE_LINE_1;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_DONE_NAME;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_DONE_SPACE;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_ERASE_OPTION;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_HOLDS_QUESTION;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_INSTALLING;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_INSTALLING_BESIDE;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_MONITOR_NOTE;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_STATUS_COPYING;
import static dev.jstech.computers.client.InstallerScreenTexts.SYSV_STATUS_WAITING;
import static dev.jstech.computers.client.InstallerScreenTexts.TAKE_OUT_FIRST;
import static dev.jstech.computers.client.InstallerScreenTexts.TAKE_OUT_SECOND;
import static dev.jstech.computers.client.InstallerScreenTexts.TERMINAL_ONLY_ANSWER;
import static dev.jstech.computers.client.InstallerScreenTexts.TERMINAL_ONLY_CHOICE;
import static dev.jstech.computers.client.InstallerScreenTexts.THE_DRIVE;
import static dev.jstech.computers.client.InstallerScreenTexts.THE_INSTALLATION_MEDIUM;
import static dev.jstech.computers.client.InstallerScreenTexts.TO_QUIT;
import static dev.jstech.computers.client.InstallerScreenTexts.TO_SET_UP;
import static dev.jstech.computers.client.InstallerScreenTexts.WILL_BE_DELETED;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.AutopilotSetupPage;
import dev.jstech.computers.client.os.DroidixSetupPage;
import dev.jstech.computers.client.os.ServerSetupFrame;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.client.term.TermFace;
import dev.jstech.computers.client.term.TermText;
import dev.jstech.computers.gui.layout.InstallerLayout;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.InstallerActionPayload;
import dev.jstech.computers.operation.payload.OpenInstallerPayload;
import dev.jstech.computers.operation.payload.RequestFirmwareStatePayload;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.install.DiskChoices;
import dev.jstech.computers.os.install.DiskSpot;
import dev.jstech.computers.os.install.InstallPlan;
import dev.jstech.computers.os.install.InstallerChrome;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.computers.os.install.InstallerStyle;
import dev.jstech.computers.os.install.Placement;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.program.install.voice.FetchVoice;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * A system being installed, in its own installer's words and its own shape.
 *
 * <p>The installer is the machine's: this screen holds the same one the machine does, built from what the machine
 * sent, and walks the same clock. It decides nothing. Every answer goes to the machine and comes back as the page
 * the machine is now on, so two players at two monitors are looking at one installation.
 *
 * <p>Leaving does not cancel: the copy carries on and the answers stay where they were. Quitting outright is only
 * offered while nothing has been written, which is the promise the pages that ask come before the pages that work
 * in order to keep.
 *
 * <p>What the page looks like belongs to {@link InstallerFrames}; what it says belongs here.
 */
@PaletteHolder
public final class InstallerScreen extends AbstractComputerScreen<MonitorSessionMenu> implements IInstallerPen {

    /** The colours the pages draw inside their frame, {@code jsc:installer/page}. */
    private static final Palette<PageColours> PAGE = Palettes.declare(JsComputers.MODID, "installer/page",
            new PageColours(0x30FFFFFF, 0xFFE3E5EE, 0xFFFFFFFF, 0xFF202434, 0xFF000000, 0xFFE3E5EE,
                    0x99000000, 0xFFFAFAFE, 0xFFC42B1C, 0xFFC0C4D2, 0xFF202434, 0xFF6B7488, 0xFF2E8B2E));

    /** How long the caret in a name field spends showing, and then hidden, in ticks. */
    private static final int CARET_TICKS = 10;
    /* How far under the top of a line the caret of a page in the game's letters goes. */
    private static final int CARET_H = 8;
    /** The most digits a new partition's size takes: more megabytes than any disk here holds. */
    private static final int SIZE_DIGITS = 9;
    /* The partition question's buttons: their height, the room either side of a word, and the gap between two. */
    private static final int ASK_BUTTON_H = 12;
    private static final int ASK_BUTTON_PAD = 8;
    private static final int ASK_BUTTON_GAP = 6;

    /** A gigabyte, which is what LEFT and RIGHT move Ubuntu's size beside another system by. */
    private static final long MB_PER_GB = 1_024L;

    private final IHostAddress computerPos;
    private final IHostAddress monitorPos;

    private InstallerFlow flow;
    /** What the machine is made of, which one of these installers checks before it will start. */
    @Nullable
    private FirmwareStatePayload state;
    private int ticksDone;
    /** Which row of the page's list is under the cursor. */
    private int selection;
    /** The disk an erase has been offered for, kept here because the offer is the screen's and not the machine's. */
    private int erasePrompt = InstallerFlow.NO_DISK;
    /** A partition the disk step has offered to delete or format, waiting for a yes, or null. */
    @Nullable
    private PartitionAsk partitionAsk;
    /** The size New is giving a partition, with the size row open under the links, or null. */
    @Nullable
    private InstallerDiskPages.Sizing sizing;
    /** The size Apply asked the machine for, until the partition it makes is on the table and chosen, or null. */
    @Nullable
    private InstallerDiskPages.Sizing made;
    /** Where the partition question's OK and Cancel were drawn, {x, y, w, h} each, or null when it asks for keys. */
    @Nullable
    private int[][] askButtons;
    /** What the disk step's own pages drew last, so a click finds the row or the link under it; null on the rest. */
    @Nullable
    private InstallerDiskPages.Drawn drawn;
    /** The name being typed, which is the machine's only once the page is left. */
    private final TypedText typed = new TypedText(InstallerFlow.MOST_NAME_LETTERS);
    /** Ticks since this screen opened, which is what turns the caret on and off. */
    private int blink;
    /** The button the mouse is down on, which is drawn pressed until it is let go of. */
    private InstallerFrames.Held held = InstallerFrames.Held.NONE;
    /** The installer that draws its whole page itself (OpenBSD's terminal, Mint's window), or null for the rest. */
    @Nullable
    private IOwnInstallerPage own;

    private int listTop;
    private int listLeft;
    private int listWidth;
    private int listRows;
    /** How tall a row of the list drawn last was, so a click lands on the one the player is looking at. */
    private int listRowHeight = InstallerLayout.ROW;
    private int[] nextButton;
    private int[] backButton;
    private int[] cancelButton;
    private int[] eraseButton;

    /** The page the machine last sent, kept until the session that shows it is built. */
    @Nullable
    private static OpenInstallerPayload pending;
    /** What a screen being built to draw a monitor's face shows, with the parts it reads, taken at once. */
    @Nullable
    private static OpenInstallerPayload forFace;
    @Nullable
    private static FirmwareStatePayload forFaceState;

    /** The screen currently open, so the machine's own description of itself finds it. */
    private static InstallerScreen active;

    public InstallerScreen(final MonitorSessionMenu session, final Inventory inventory, final Component title) {
        super(session, inventory, title);
        this.imageWidth = InstallerLayout.WIDTH;
        this.imageHeight = InstallerLayout.HEIGHT;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
        this.computerPos = session.hostAddress();
        this.monitorPos = session.screenAddress();
        if (forFace != null) {
            // A face is handed the page and the parts the machine reads, since it asks the machine nothing itself.
            this.accept(forFace);
            this.state = forFaceState;
            forFace = null;
            forFaceState = null;
        } else if (pending != null) {
            this.accept(pending);
        }
        share(this.computerPos, MonitorSessionMenu.Phase.INSTALLER, this::shares);
    }

    /** The page the machine has reached, said before the session that shows it is opened. */
    public static void expect(final OpenInstallerPayload payload) {
        pending = payload;
    }

    /** The same, for the next screen built to draw a monitor's face, with the parts the machine reads. */
    public static void faceWith(final OpenInstallerPayload payload, @Nullable final FirmwareStatePayload state) {
        forFace = payload;
        forFaceState = state;
    }

    /**
     * Routes the machine's own description of itself to the installer, which one of these reads out.
     *
     * <p>The same answer the self-test and the setup are sent: an installer that checks a machine before it
     * starts is asking the same questions the firmware asked a moment earlier, so it asks the same way.
     */
    public static void accept(final FirmwareStatePayload payload) {
        if (active != null && active.computerPos.equals(payload.hostPos())) {
            active.state = payload;
        }
    }

    @Override
    protected void init() {
        super.init();
        if (!onFace()) {
            active = this;
        }
        send(new RequestFirmwareStatePayload(this.computerPos));
    }

    @Override
    public void removed() {
        if (active == this) {
            active = null;
        }
        super.removed();
    }

    /** The machine's own generation, so the bezel is the monitor that machine would really have. */
    @Override
    @Nullable
    protected Era screenEra() {
        return this.getMenu().hardwareEra();
    }

    /** Whether this screen is showing that machine, so a page for it updates instead of opening a second screen. */
    public boolean isFor(final IHostAddress pos) {
        return this.computerPos.equals(pos);
    }

    /**
     * The page the installer is showing, by name, for a test that has to answer what it asks.
     *
     * <p>An installer does not ask everything up front: the questions come while the copy runs, at the
     * points the system reaches them, so anything driving one has to wait for a page rather than guess when
     * it will appear. Without this there is no way to tell from outside whether the installer is copying or
     * standing still waiting for somebody.
     */
    public String pageName() {
        return this.flow == null ? "" : this.flow.page().name();
    }

    /** Where to press the thing that goes by that name, on an installer that draws its own page; or null. */
    @Nullable
    public int[] point(final String named) {
        return this.own == null ? null : this.own.point(named);
    }

    /**
     * The page the machine has moved to, with the work it has done behind it.
     *
     * <p>A reply for the SAME page the player is already looking at (the services page after a checkbox, the
     * settings page after a keystroke) leaves the cursor and the name being typed where the player put them: it
     * is confirming a change already made, not turning a fresh page whose own defaults ought to take over.
     */
    public void accept(final OpenInstallerPayload payload) {
        final InstallerPage was = this.flow == null ? null : this.flow.page();
        this.flow = payload.flow();
        this.ticksDone = payload.ticksDone();
        this.erasePrompt = InstallerFlow.NO_DISK;
        this.partitionAsk = null;
        this.own = this.ownPage(was == this.flow.page());
        if (was == this.flow.page()) {
            this.selection = Math.max(0, Math.min(this.selection, Math.max(0, this.rowCount() - 1)));
            this.selectPartitionMade();
            return;
        }
        this.typed.set(this.flow.computerName());
        this.selection = switch (this.flow.page()) {
            case DISK -> this.flow.style().listsPartitions()
                    ? DiskChoices.indexOfChosen(this.flow, DiskChoices.picks(this.flow))
                    : this.flow.style() == InstallerStyle.UBUNTU ? this.indexOfUbuntuChoice()
                    : this.flow.style() == InstallerStyle.BSD_INSTALL ? this.indexOfBsdChoice(this.flow.targetSlot())
                    : Math.max(0, this.indexOfSlot(this.flow.targetSlot()));
            case FORMAT -> this.indexOfFormat();
            case SETTINGS -> Math.max(0, this.indexOfSlot(this.flow.targetSlot()));
            case DESKTOP -> this.flow.desktopIndex() + 1;
            case MIRROR -> this.flow.mirrorAnswers() && !this.flow.useMirror() ? 1 : 0;
            default -> 0;
        };
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.blink++;
        /*
         * The clock is the machine's and this only follows it: the work runs to the end of the page it is on and
         * waits there, exactly as the machine does, so the two never disagree about what is happening.
         */
        if (this.ticksDone < this.flow.ticksUnlocked()) {
            this.ticksDone++;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /**
     * The page that draws itself for an installer of that shape, the one already up kept when the shape is the same,
     * or null for an installer drawn in a frame.
     */
    @Nullable
    private IOwnInstallerPage ownPage(final boolean samePage) {
        // A JumpStart server's install shows a Sun's own console booting from the network; Ignis-UX's, PK-UX's pages.
        if (this.flow.handsOff() && this.flow.style() == InstallerStyle.SOLARIX) {
            if (this.own instanceof InstallerOpenBoot) {
                this.own.accept(this.flow, samePage);
                return this.own;
            }
            return new InstallerOpenBoot(this.flow, () -> InstallerMachine.of(this.state == null
                    ? FirmwareStatePayload.Machine.NONE : this.state.machine()));
        }
        final InstallerChrome chrome = this.flow.chrome();
        if (chrome != InstallerChrome.TERMINAL && chrome != InstallerChrome.LIVE_DESKTOP
                && chrome != InstallerChrome.SPLIT_PAGE) {
            return null;
        }
        final InstallerStyle style = this.flow.style();
        final boolean keeps = switch (style) {
            case NETBSD -> this.own instanceof InstallerNetBsd;
            case NONSTOP -> this.own instanceof InstallerNonStop;
            case CALAMARES_NIXOS, CALAMARES_CACHYOS -> this.own instanceof InstallerCalamares;
            case CHROMO -> this.own instanceof InstallerChromo;
            case FRAMES_12 -> this.own instanceof AutopilotSetupPage;
            case DROIDIX -> this.own instanceof DroidixSetupPage;
            default -> chrome == InstallerChrome.TERMINAL ? this.own instanceof InstallerOpenBsd
                    : this.own instanceof InstallerMint;
        };
        if (keeps) {
            this.own.accept(this.flow, samePage);
            return this.own;
        }
        final IntSupplier memory = () -> this.state == null ? 0 : this.state.machine().ramMb();
        // A machine the firmware has not described yet is taken for a 64-bit one until it is.
        final IntSupplier bits = () -> this.state == null ? 64 : this.state.machine().cpuBits();
        final Supplier<InstallerMachine> machine = () -> InstallerMachine.of(this.state == null
                ? FirmwareStatePayload.Machine.NONE : this.state.machine());
        return switch (style) {
            case NETBSD -> new InstallerNetBsd(this.flow, this.computerPos, this.monitorPos, this::send, machine);
            case NONSTOP -> new InstallerNonStop(this.flow, this.computerPos, this.monitorPos, this::send);
            case CALAMARES_NIXOS, CALAMARES_CACHYOS ->
                    new InstallerCalamares(this.flow, this.computerPos, this.monitorPos, this::send, machine);
            case CHROMO -> new InstallerChromo(this.flow, this.computerPos, this.monitorPos, this::send);
            case FRAMES_12 -> new AutopilotSetupPage(this.flow, this.computerPos, this.monitorPos, this::send,
                    () -> this.state == null ? 0 : this.state.machine().npuTops());
            case DROIDIX -> new DroidixSetupPage(this.flow, this.computerPos, this.monitorPos, this::send);
            default -> chrome == InstallerChrome.TERMINAL
                    ? new InstallerOpenBsd(this.flow, this.computerPos, this.monitorPos, this::send, memory, bits)
                    : new InstallerMint(this.flow, this.computerPos, this.monitorPos, this::send, memory);
        };
    }

    @Override
    public boolean keyPressed(final int key, final int scan, final int modifiers) {
        touched();
        if (this.own != null && key != GLFW.GLFW_KEY_ESCAPE) {
            return this.own.key(key, modifiers) || super.keyPressed(key, scan, modifiers);
        }
        // Escape closes a form or a question open over the page first, and only then leaves the monitor.
        if (this.own != null && this.own.escape()) {
            return true;
        }
        if (this.erasePrompt != InstallerFlow.NO_DISK) {
            return this.eraseKey(key);
        }
        if (this.partitionAsk != null) {
            return this.partitionKey(key);
        }
        if (this.sizing != null) {
            return this.sizingKey(key);
        }
        if (this.diskStepKey(key) || this.anacondaKey(key) || this.naming() && this.typed.press(key, modifiers)) {
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE -> {
                // Frames XP's format page goes back to its list of partitions on ESC, as it says it does.
                if (this.flow.page() == InstallerPage.FORMAT) {
                    this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                            InstallerActionPayload.ACTION_BACK));
                    return true;
                }
                // Leaving the monitor is not leaving the installation: the machine keeps both.
                this.onClose();
                return true;
            }
            case GLFW.GLFW_KEY_F3 -> {
                this.quit();
                return true;
            }
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                this.confirm();
                return true;
            }
            case GLFW.GLFW_KEY_UP -> {
                this.move(-1);
                return true;
            }
            case GLFW.GLFW_KEY_DOWN -> {
                this.move(1);
                return true;
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                return true;
            }
            case GLFW.GLFW_KEY_E -> {
                /*
                 * Only where erasing is the thing E does. On a page with a name field E is a letter, and the
                 * one before this was reaching past it to the game's own inventory key, which closed the
                 * installer outright: a player naming a machine could not type an E without losing the page.
                 * bsdinstall's own disk page has no separate E for this: the erase choice is baked into which
                 * of its two rows is picked, confirmed through the OK button rather than a key beside it.
                 */
                if (!this.naming() && this.flow.style() != InstallerStyle.BSD_INSTALL
                        && !this.flow.style().listsPartitions() && this.offerErase()) {
                    return true;
                }
            }
            case GLFW.GLFW_KEY_B -> {
                if (this.flow.page() == InstallerPage.HUB) {
                    // The one letter that starts the work on the installer that gathers its questions first.
                    this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                            InstallerActionPayload.ACTION_NEXT));
                    return true;
                }
            }
            case GLFW.GLFW_KEY_SPACE -> {
                // Ticks one of bsdinstall's checkboxes: the ports component, or one of the two services.
                if (this.toggleCheckbox()) {
                    return true;
                }
            }
            default -> {
            }
        }
        if (this.flow.page() == InstallerPage.HUB && key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_9) {
            final List<Integer> pages = this.hubPages();
            final int row = key - GLFW.GLFW_KEY_1;
            if (row < pages.size()) {
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_GO_TO, pages.get(row)));
            }
            return true;
        }
        /*
         * UNIX System V's settings page draws its erase-or-beside choice inline rather than behind a separate
         * question: 1 erases the disk on the spot (already confirmed by picking it, the way the page shows it as
         * a choice and not a warning), 2 leaves it alone. Neither reaches the name field a few lines under it.
         */
        if (this.asksWhatOfTheSystem()) {
            if (key == GLFW.GLFW_KEY_TAB) {
                this.answerOther();
                return true;
            }
            if (key == GLFW.GLFW_KEY_1) {
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_ERASE, this.chosenDisk().slot()));
                return true;
            }
            if (key == GLFW.GLFW_KEY_2) {
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_CANCEL_ERASE));
                return true;
            }
        }
        /*
         * A page with a name field swallows everything else. The game closes a container screen on its own
         * inventory key, and that key is a letter: whichever letter a player has it bound to was the one
         * letter they could not put in a machine's name.
         */
        if (this.naming()) {
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean charTyped(final char letter, final int modifiers) {
        touched();
        if (this.own != null) {
            return this.own.typed(letter) || super.charTyped(letter, modifiers);
        }
        if (this.erasePrompt != InstallerFlow.NO_DISK || this.partitionAsk != null) {
            return true;
        }
        // The size field takes digits, nine of them at most: more megabytes than any disk here holds.
        if (this.sizing != null) {
            if (letter >= '0' && letter <= '9' && this.sizing.typed().length() < SIZE_DIGITS) {
                final String now = this.sizing.typed().equals("0") ? "" : this.sizing.typed();
                this.sizing = this.sizing.typing(now + letter);
            }
            return true;
        }
        if (this.naming() && !this.isInlineEraseKey(letter) && this.typed.type(letter)) {
            return true;
        }
        return super.charTyped(letter, modifiers);
    }

    /**
     * Whether that character is one of the System V settings page's own erase-or-beside choice, which reaches the
     * disk rather than the name field beneath it even though this page also takes typed letters.
     */
    private boolean isInlineEraseKey(final char letter) {
        return (letter == '1' || letter == '2') && this.asksWhatOfTheSystem();
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        touched();
        if (this.own != null) {
            return this.own.click(mouseX, mouseY) || super.mouseClicked(mouseX, mouseY, button);
        }
        // The graphical Setups' question answers its OK and Cancel; a click anywhere else on it does nothing.
        if (this.partitionAsk != null && this.askButtons != null) {
            if (hit(this.askButtons[0], mouseX, mouseY)) {
                this.partitionKey(GLFW.GLFW_KEY_ENTER);
            } else if (hit(this.askButtons[1], mouseX, mouseY)) {
                this.partitionKey(GLFW.GLFW_KEY_ESCAPE);
            }
            return true;
        }
        if (this.erasePrompt != InstallerFlow.NO_DISK || this.partitionAsk != null) {
            return true;
        }
        if (this.drawn != null && this.diskStepClick(mouseX, mouseY)) {
            return true;
        }
        /*
         * A button is pressed on the way down and acted on when it is let go, which is what a button does and
         * what lets it be drawn pushed in while it is held. Acting on the way down meant the pressed face was
         * never on the glass for a single frame: the page had already changed.
         */
        final InstallerFrames.Held pressed = this.buttonUnder(mouseX, mouseY);
        // Next is greyed while a new partition's size is typed: Apply or Cancel comes first.
        if (pressed == InstallerFrames.Held.NEXT && this.sizing != null) {
            return true;
        }
        if (pressed != InstallerFrames.Held.NONE) {
            this.held = pressed;
            return true;
        }
        if (this.listRows > 0 && mouseX >= this.listLeft && mouseX < this.listLeft + this.listWidth
                && mouseY >= this.listTop) {
            final int row = (int) ((mouseY - this.listTop) / Math.max(1, this.listRowHeight));
            if (row >= 0 && row < this.listRows) {
                this.selection = row;
                this.chose();
                this.toggleCheckbox();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = this.leftPos;
        final int y = this.topPos;
        MonitorFrame.renderBody(g, x, y, InstallerLayout.WIDTH, InstallerLayout.HEIGHT, screenEra(), font,
                screenAddress());
        if (this.own != null) {
            this.own.paint(g, font, x, y, this.ticksDone, this.blink, mouseX, mouseY);
            return;
        }

        this.listRows = 0;
        this.drawn = null;
        final InstallerFrames.Frame frame = InstallerFrames.paint(g, font, this.flow, this.ticksDone, x, y,
                InstallerLayout.WIDTH, InstallerLayout.HEIGHT, this.held, this.bsdChosenNeedsErase(),
                this.sizing != null);
        this.nextButton = frame.next();
        this.backButton = frame.back();
        this.cancelButton = frame.cancel();
        this.eraseButton = frame.erase();

        /*
         * The button under the cursor says so. Marked here, over the rectangles every frame hands back, rather
         * than inside each of the five frames: one mark reaches all of them, and a frame drawn later gets it
         * for nothing. Nothing else about the button moves, because a button of these ages did not move.
         */
        this.markHovered(g, mouseX, mouseY);
        // Quince's installers draw their whole window themselves, the pages in it included.
        if (this.flow.chrome() == InstallerChrome.QUINCE_DESKTOP) {
            return;
        }

        // The size row belongs to the table's own page: off it, nothing is being sized.
        if (this.flow.page() != InstallerPage.DISK || !this.flow.style().listsPartitions()) {
            this.sizing = null;
        }
        switch (this.flow.page()) {
            case DISK, SETTINGS -> this.drawDisks(g, frame);
            case FORMAT -> this.drawn = InstallerDiskPages.xpFormat(g, this, frame, this.flow, this.selection);
            case POOL -> this.drawn = InstallerDiskPages.pool(g, this, frame, this.flow, this.selection);
            case NAME -> this.drawName(g, frame);
            case DESKTOP -> this.drawDesktops(g, frame);
            case HUB -> this.drawHub(g, frame);
            case COPY -> this.drawWork(g, frame);
            case DONE -> this.drawDone(g, frame);
            case COMPONENTS -> this.drawComponents(g, frame);
            case MIRROR -> this.drawMirror(g, frame);
            case SERVICES -> this.drawServices(g, frame);
            default -> this.drawWelcome(g, frame);
        }
        if (this.erasePrompt != InstallerFlow.NO_DISK) {
            this.drawEraseAsk(g, x, y, frame);
        }
        if (this.partitionAsk != null) {
            this.drawPartitionAsk(g, x, y);
        }
    }

    /**
     * Lightens whichever button the cursor is over, so a page answers the mouse before it is clicked.
     *
     * <p>A thin wash rather than a redraw: the frames each draw their own buttons in their own age's style,
     * and this has to read as the same button lit up on all of them rather than as a sixth style.
     */
    private void markHovered(final GuiGraphics g, final int mouseX, final int mouseY) {
        for (final int[] box : new int[][]{this.nextButton, this.backButton, this.cancelButton, this.eraseButton}) {
            if (hit(box, mouseX, mouseY)) {
                g.fill(box[0], box[1], box[0] + box[2], box[1] + box[3], PAGE.get().hoverWash());
                return;
            }
        }
    }

    /** Whether the page under the cursor is one the player types a name on. */
    private boolean naming() {
        return this.flow.page() == InstallerPage.NAME || this.flow.page() == InstallerPage.SETTINGS;
    }

    /** How many rows the page under the cursor has, so the arrows and the mouse agree about them. */
    private int rowCount() {
        return switch (this.flow.page()) {
            case DISK -> this.flow.style().listsPartitions() ? DiskChoices.picks(this.flow).size()
                    : this.flow.style() == InstallerStyle.UBUNTU ? DiskChoices.ubuntuOptions(this.flow).size()
                    : this.flow.style() == InstallerStyle.BSD_INSTALL ? this.bsdDiskChoices().size()
                    : this.flow.disks().size();
            case FORMAT -> DiskChoices.xpFormats(this.flow).size();
            case POOL -> InstallerDiskPages.Pool.CHOICES;
            case SETTINGS -> this.flow.disks().size();
            case DESKTOP -> this.flow.desktops().size() + 1;
            case HUB -> this.hubPages().size();
            case MIRROR -> this.flow.mirrorAnswers() ? 2 : 1;
            case SERVICES -> 2;
            case COMPONENTS -> 1;
            default -> 0;
        };
    }

    private void move(final int by) {
        if (this.asksWhatOfTheSystem() && this.flow.disks().size() == 1) {
            // With one disk there is nothing to walk but the two answers about the system on it.
            this.answerOther();
            return;
        }
        final int rows = this.rowCount();
        if (rows <= 0) {
            return;
        }
        this.selection = Math.floorMod(this.selection + by, rows);
        this.chose();
    }

    /* Whether the page asks inline what to do with the system the chosen disk holds, as UNIX's settings page does. */
    private boolean asksWhatOfTheSystem() {
        return this.flow.page() == InstallerPage.SETTINGS && this.flow.style().consoleSettings()
                && this.chosenDiskHasSystem();
    }

    /* Takes the other of its two answers: to erase the disk, or to go beside what it holds where there is room. */
    private void answerOther() {
        final InstallerFlow.Disk disk = this.chosenDisk();
        final boolean erasing = this.flow.eraseSlot() == disk.slot();
        if (!erasing) {
            this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                    InstallerActionPayload.ACTION_ERASE, disk.slot()));
        } else if (InstallPlan.keeping(this.flow, disk).ok()) {
            this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                    InstallerActionPayload.ACTION_CANCEL_ERASE));
        }
    }

    /** Tells the machine what the cursor has landed on, for the pages where moving it is itself an answer. */
    private void chose() {
        switch (this.flow.page()) {
            case DISK, SETTINGS -> {
                if (this.flow.page() == InstallerPage.DISK && this.flow.style().listsPartitions()) {
                    this.placeOnPick();
                    return;
                }
                // Ubuntu's ways are taken when chosen with ENTER, not as the cursor passes them.
                if (this.flow.page() == InstallerPage.DISK && this.flow.style() == InstallerStyle.UBUNTU) {
                    return;
                }
                final BsdDiskChoice bsd = this.flow.page() == InstallerPage.DISK
                        && this.flow.style() == InstallerStyle.BSD_INSTALL ? this.chosenBsdChoice() : null;
                if (bsd != null) {
                    this.send(InstallerActionPayload.formattedAs(this.computerPos, this.monitorPos,
                            bsd.zfs() ? FileSystemType.ZFS.serializedName() : ""));
                }
                final InstallerFlow.Disk disk = this.chosenDisk();
                if (disk != null) {
                    this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                            InstallerActionPayload.ACTION_SELECT_DISK, disk.slot()));
                }
            }
            case FORMAT -> {
                final List<DiskChoices.Format> formats = DiskChoices.xpFormats(this.flow);
                if (this.selection >= 0 && this.selection < formats.size()) {
                    this.send(InstallerActionPayload.formattedAs(this.computerPos, this.monitorPos,
                            formats.get(this.selection).fileSystem()));
                }
            }
            case DESKTOP -> this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                    InstallerActionPayload.ACTION_DESKTOP, this.selection - 1));
            case MIRROR -> {
                // Row 0 is the Mirror when it answers; the last row is always none.
                final boolean useMirror = this.flow.mirrorAnswers() && this.selection == 0;
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_MIRROR, useMirror ? 1 : 0));
            }
            default -> {
            }
        }
    }

    /** The one action every page has: on to the next, or the restart that ends the last one. */
    private void confirm() {
        if (this.flow.page() == InstallerPage.DONE) {
            this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                    InstallerActionPayload.ACTION_REBOOT));
            return;
        }
        if (this.naming()) {
            this.send(InstallerActionPayload.named(this.computerPos, this.monitorPos, this.typed.text()));
        }
        if (this.flow.page() == InstallerPage.HUB) {
            // On the list, the key opens the question under the cursor; the work is begun with its own letter.
            final List<Integer> pages = this.hubPages();
            if (this.selection >= 0 && this.selection < pages.size()) {
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_GO_TO, pages.get(this.selection)));
            }
            return;
        }
        if (this.bsdChosenNeedsErase()) {
            // The Auto (UFS) row that takes over a whole disk asks the same way any other erase here does.
            this.offerErase();
            return;
        }
        if (this.flow.page() == InstallerPage.DISK && this.flow.style() == InstallerStyle.UBUNTU
                && this.takeUbuntuChoice()) {
            return;
        }
        if (this.flow.page() == InstallerPage.POOL) {
            // The pool's disks are chosen in place; Install erases them, after the last chance to say no.
            if (this.selection == InstallerDiskPages.Pool.TYPE) {
                this.togglePool();
            } else {
                this.offerErase();
            }
            return;
        }
        // The page opens on a line of its own, which ENTER takes as much as one the cursor was moved to.
        if (this.flow.page() == InstallerPage.FORMAT) {
            this.chose();
        }
        this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                InstallerActionPayload.ACTION_NEXT));
    }

    /*
     * Ubuntu's ways are radio buttons: ENTER on one not yet chosen chooses it (an entire disk after the question
     * every erase asks), and ENTER on the one chosen is Done. Answers whether it chose something.
     */
    private boolean takeUbuntuChoice() {
        final List<DiskChoices.Option> options = DiskChoices.ubuntuOptions(this.flow);
        if (this.selection < 0 || this.selection >= options.size()) {
            return false;
        }
        final DiskChoices.Option option = options.get(this.selection);
        final InstallerFlow.Disk disk = option.disk();
        final InstallerFlow.Disk target = this.flow.target();
        final boolean onTarget = disk != null && target != null && disk.slot() == target.slot();
        if (option.kind() == DiskChoices.ubuntuChosen(this.flow)
                && (option.kind() == DiskChoices.Option.Kind.CUSTOM || onTarget)) {
            return false;
        }
        if (disk == null) {
            return true;
        }
        switch (option.kind()) {
            case ALONGSIDE -> {
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_CANCEL_ERASE));
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_SELECT_DISK, disk.slot()));
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_SHRINK, disk.slot(), InstallPlan.shrinkFor(this.flow, disk)));
            }
            case ENTIRE -> this.erasePrompt = disk.slot();
            case CUSTOM -> {
                final DiskSpot free = DiskChoices.largestFree(disk);
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_CANCEL_ERASE));
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_PLACE, disk.slot(),
                        free == null ? Placement.ANYWHERE : free.startMb()));
            }
        }
        return true;
    }

    /** bsdinstall's T: one disk, or a mirror over the next disk big enough for the system. */
    private void togglePool() {
        int other = InstallerFlow.NO_DISK;
        if (this.flow.diskAt(this.flow.placement().mirrorSlot()) == null) {
            for (final InstallerFlow.Disk disk : this.flow.disks()) {
                if (disk.slot() != this.flow.targetSlot() && disk.sizeMb() >= this.flow.footprintMb()) {
                    other = disk.slot();
                    break;
                }
            }
        }
        this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                InstallerActionPayload.ACTION_MIRROR_DISK, other));
    }

    /**
     * Whether OK on bsdinstall's disk page is about to erase a disk rather than simply move on: the row under
     * the cursor is the Auto (UFS) fallback that takes over a disk with a system already on it, and that disk
     * has not been erased yet this session.
     */
    private boolean bsdChosenNeedsErase() {
        if (this.flow.page() != InstallerPage.DISK || this.flow.style() != InstallerStyle.BSD_INSTALL) {
            return false;
        }
        final BsdDiskChoice choice = this.chosenBsdChoice();
        return choice != null && choice.erasesIt() && this.flow.eraseSlot() != choice.disk().slot();
    }

    private void quit() {
        if (this.flow.quittable()) {
            this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                    InstallerActionPayload.ACTION_QUIT));
        }
    }

    /*
     * Anaconda's text mode answers the letters its footers offer: c leaves a page for the list, as Enter does,
     * q quits and r redraws, which here changes nothing since the page is always current. Never on a page
     * taking a name, where they are letters of it.
     */
    private boolean anacondaKey(final int key) {
        if (!this.flow.style().gathersQuestions() || this.naming()) {
            return false;
        }
        return switch (key) {
            case GLFW.GLFW_KEY_C -> {
                if (this.flow.page() != InstallerPage.HUB) {
                    this.confirm();
                }
                yield true;
            }
            case GLFW.GLFW_KEY_Q -> {
                this.quit();
                yield true;
            }
            case GLFW.GLFW_KEY_R -> true;
            default -> false;
        };
    }

    /** Puts the erase question up, if the page is one where a disk can be erased at all. */
    private boolean offerErase() {
        // bsdinstall's last chance before a pool's disks are erased.
        if (this.flow.page() == InstallerPage.POOL && this.flow.target() != null) {
            this.erasePrompt = this.flow.targetSlot();
            return true;
        }
        if (this.flow.page() == InstallerPage.DISK && this.chosenDisk() != null) {
            this.erasePrompt = this.chosenDisk().slot();
            return true;
        }
        return false;
    }

    private boolean eraseKey(final int key) {
        if (key == GLFW.GLFW_KEY_Y || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                    InstallerActionPayload.ACTION_ERASE, this.erasePrompt));
            // Yes to the last chance is Install itself.
            if (this.flow.page() == InstallerPage.POOL) {
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_NEXT));
            }
        }
        this.erasePrompt = InstallerFlow.NO_DISK;
        return true;
    }

    /*
     * The disk step's own keys, on the pages that have them: Frames XP's C and D, the New, Delete, Format and Extend
     * of Frames 7 to 11 (N, D, F, X), Ubuntu's LEFT and RIGHT on the size beside another system, and bsdinstall's T.
     * Answers whether the key was one of them.
     */
    private boolean diskStepKey(final int key) {
        if (this.flow.page() == InstallerPage.POOL && key == GLFW.GLFW_KEY_T) {
            this.togglePool();
            return true;
        }
        if (this.flow.page() != InstallerPage.DISK) {
            return false;
        }
        if (this.flow.style() == InstallerStyle.UBUNTU && (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT)) {
            this.resizeBeside(key == GLFW.GLFW_KEY_RIGHT ? 1 : -1);
            return true;
        }
        if (!this.flow.style().listsPartitions()) {
            return false;
        }
        final boolean xp = this.flow.style() == InstallerStyle.FRAMES_XP;
        return switch (key) {
            case GLFW.GLFW_KEY_D -> this.useLink(InstallerDiskPages.Link.DELETE);
            case GLFW.GLFW_KEY_C -> xp && this.useLink(InstallerDiskPages.Link.NEW);
            case GLFW.GLFW_KEY_R -> !xp && this.useLink(InstallerDiskPages.Link.REFRESH);
            case GLFW.GLFW_KEY_N -> !xp && this.useLink(InstallerDiskPages.Link.NEW);
            case GLFW.GLFW_KEY_F -> !xp && this.useLink(InstallerDiskPages.Link.FORMAT);
            case GLFW.GLFW_KEY_X -> !xp && this.useLink(InstallerDiskPages.Link.EXTEND);
            default -> false;
        };
    }

    /*
     * Does what a link of the disk step says for the row chosen: Refresh and Extend at once, New once its size is
     * given, Delete and Format after the question. Answers whether it did anything.
     */
    private boolean useLink(final int link) {
        if (link == InstallerDiskPages.Link.REFRESH) {
            this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                    InstallerActionPayload.ACTION_REFRESH_DISKS));
            return true;
        }
        final List<DiskChoices.Pick> picks = DiskChoices.picks(this.flow);
        if (this.selection < 0 || this.selection >= picks.size()) {
            return false;
        }
        final DiskChoices.Pick pick = picks.get(this.selection);
        if (!InstallerDiskPages.linkWorks(link, pick)) {
            return false;
        }
        final int slot = pick.disk().slot();
        switch (link) {
            // Setup asks how big the new partition is first, offering half the free space.
            case InstallerDiskPages.Link.NEW -> this.sizing = InstallerDiskPages.Sizing.of(pick);
            case InstallerDiskPages.Link.EXTEND -> this.send(InstallerActionPayload.of(this.computerPos,
                    this.monitorPos, InstallerActionPayload.ACTION_EXTEND_PARTITION, slot, pick.spot().number()));
            case InstallerDiskPages.Link.DELETE -> this.partitionAsk = new PartitionAsk(
                    InstallerActionPayload.ACTION_DELETE_PARTITION, pick.diskIndex(), slot, pick.spot().number());
            default -> this.partitionAsk = new PartitionAsk(InstallerActionPayload.ACTION_FORMAT_PARTITION,
                    pick.diskIndex(), slot, pick.spot().number());
        }
        return true;
    }

    /* The size row's keys: the arrows step it a gigabyte, Backspace takes a digit, Enter applies, Escape cancels. */
    private boolean sizingKey(final int key) {
        final InstallerDiskPages.Sizing now = this.sizing;
        switch (key) {
            case GLFW.GLFW_KEY_UP -> this.sizing = now.stepped(1);
            case GLFW.GLFW_KEY_DOWN -> this.sizing = now.stepped(-1);
            case GLFW.GLFW_KEY_BACKSPACE -> this.sizing = now.typing(now.typed().isEmpty() ? ""
                    : now.typed().substring(0, now.typed().length() - 1));
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> this.applySize();
            case GLFW.GLFW_KEY_ESCAPE -> this.sizing = null;
            default -> {
            }
        }
        return true;
    }

    /* Makes the partition the size row gives, and closes the row; nothing typed makes nothing. */
    private void applySize() {
        final InstallerDiskPages.Sizing given = this.sizing;
        this.sizing = null;
        if (given != null && given.sizeMb() > 0L) {
            this.made = given;
            this.send(InstallerActionPayload.newPartition(this.computerPos, this.monitorPos, given.slot(),
                    given.startMb(), given.sizeMb()));
        }
    }

    /*
     * Once the partition New made is on the table, the row chosen is that partition, as Setup leaves it, and the
     * machine is told so Next installs there: not the system partition Setup put in front of it, nor the space after.
     */
    private void selectPartitionMade() {
        final InstallerDiskPages.Sizing given = this.made;
        if (given == null || this.flow.page() != InstallerPage.DISK || !this.flow.style().listsPartitions()) {
            return;
        }
        final List<DiskChoices.Pick> picks = DiskChoices.picks(this.flow);
        for (int i = 0; i < picks.size(); i++) {
            final DiskChoices.Pick pick = picks.get(i);
            final DiskSpot spot = pick.spot();
            if (pick.disk().slot() == given.slot() && !spot.isFree() && spot.role() != PartitionRole.EFI
                    && spot.startMb() >= given.startMb()) {
                this.made = null;
                this.selection = i;
                this.chose();
                return;
            }
        }
    }

    /* A click on one of the size row's controls. */
    private boolean useSizeControl(final int control) {
        final InstallerDiskPages.Sizing now = this.sizing;
        if (now == null) {
            return false;
        }
        switch (control) {
            case InstallerDiskPages.Control.UP -> this.sizing = now.stepped(1);
            case InstallerDiskPages.Control.DOWN -> this.sizing = now.stepped(-1);
            case InstallerDiskPages.Control.APPLY -> this.applySize();
            default -> this.sizing = null;
        }
        return true;
    }

    private boolean partitionKey(final int key) {
        final PartitionAsk ask = this.partitionAsk;
        // Frames XP's own page is answered with L or with ESC, and with nothing else.
        final boolean xp = this.flow.style() == InstallerStyle.FRAMES_XP;
        if (xp && key != GLFW.GLFW_KEY_L && key != GLFW.GLFW_KEY_ESCAPE) {
            return true;
        }
        if (ask != null && (key == GLFW.GLFW_KEY_L && xp || key == GLFW.GLFW_KEY_Y || key == GLFW.GLFW_KEY_ENTER
                || key == GLFW.GLFW_KEY_KP_ENTER)) {
            this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos, ask.action(), ask.slot(),
                    ask.number()));
        }
        this.partitionAsk = null;
        return true;
    }

    /* Moves the size Ubuntu leaves the system beside it by a gigabyte. */
    private void resizeBeside(final int gigabytes) {
        final InstallerFlow.Disk target = this.flow.target();
        final DiskSpot other = this.flow.besideSpot();
        if (target == null || other == null
                || DiskChoices.ubuntuChosen(this.flow) != DiskChoices.Option.Kind.ALONGSIDE) {
            return;
        }
        final long now = this.flow.placement().shrinkToMb() > 0L ? this.flow.placement().shrinkToMb()
                : InstallPlan.shrinkFor(this.flow, target);
        final long to = Math.max(other.usedMb(), Math.min(other.sizeMb(), now + gigabytes * MB_PER_GB));
        this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos, InstallerActionPayload.ACTION_SHRINK,
                target.slot(), to));
    }

    /* A click on the disk step's own pages: a row chooses, a link of the table does what it says. */
    private boolean diskStepClick(final double mouseX, final double mouseY) {
        final InstallerDiskPages.Drawn page = this.drawn;
        if (page == null) {
            return false;
        }
        final int control = page.controlAt(mouseX, mouseY);
        if (control >= 0) {
            return this.useSizeControl(control);
        }
        final int link = page.linkAt(mouseX, mouseY);
        if (link >= 0) {
            return this.useLink(link);
        }
        // While a size is typed the rest of the page waits for Apply or Cancel.
        if (this.sizing != null) {
            return true;
        }
        if (mouseY < page.top() || mouseX < this.leftPos || mouseX >= this.leftPos + InstallerLayout.WIDTH) {
            return false;
        }
        final int choice = page.choiceAt((int) ((mouseY - page.top()) / Math.max(1, this.row())));
        if (choice < 0) {
            return false;
        }
        this.selection = choice;
        // A click on one of Ubuntu's ways is a click on its radio button: it takes the way, as ENTER on it does.
        if (this.flow.page() == InstallerPage.DISK && this.flow.style() == InstallerStyle.UBUNTU) {
            this.takeUbuntuChoice();
            return true;
        }
        this.chose();
        return true;
    }

    /* Whether the system being installed is on that disk already, and is put back on its own partition. */
    private boolean isOn(final InstallerFlow.Disk disk) {
        return disk.spots().stream().anyMatch(spot -> !spot.isFree() && spot.holds().equals(this.flow.systemName()));
    }

    private InstallerFlow.Disk chosenDisk() {
        if (this.flow.page() == InstallerPage.DISK && this.flow.style() == InstallerStyle.BSD_INSTALL) {
            final BsdDiskChoice choice = this.chosenBsdChoice();
            return choice == null ? null : choice.disk();
        }
        // Ubuntu's rows are its ways to install, several of them on one disk: the disk is the one the row names.
        if (this.flow.page() == InstallerPage.DISK && this.flow.style() == InstallerStyle.UBUNTU) {
            final List<DiskChoices.Option> options = DiskChoices.ubuntuOptions(this.flow);
            return this.selection >= 0 && this.selection < options.size() ? options.get(this.selection).disk() : null;
        }
        final List<InstallerFlow.Disk> pool = this.flow.disks();
        return this.selection >= 0 && this.selection < pool.size() ? pool.get(this.selection) : null;
    }

    /** The row of bsdinstall's own disk choices under the cursor, or null when it has none at all. */
    private BsdDiskChoice chosenBsdChoice() {
        final List<BsdDiskChoice> choices = this.bsdDiskChoices();
        return this.selection >= 0 && this.selection < choices.size() ? choices.get(this.selection) : null;
    }

    /**
     * bsdinstall's own rows: the first disk with nothing on it, offered whole, and the first that already carries
     * a system with room beside it, offered to share. When no empty disk has room, real bsdinstall's Auto (UFS)
     * still names a disk rather than leaving the player without one: the first disk big enough for the system,
     * one that holds a system before one that holds only files, offered whole and erased, exactly as choosing
     * to erase a disk anywhere else in this installer does. That row stands beside the Beside row, so a system
     * can always be given a whole disk.
     */
    private List<BsdDiskChoice> bsdDiskChoices() {
        InstallerFlow.Disk auto = null;
        InstallerFlow.Disk beside = null;
        InstallerFlow.Disk takeOver = null;
        for (final InstallerFlow.Disk disk : this.flow.disks()) {
            if (auto == null && !disk.hasSystem() && this.flow.roomOn(disk)) {
                auto = disk;
            }
            if (beside == null && disk.hasSystem() && disk.freeMb() >= this.flow.footprintMb()) {
                beside = disk;
            }
            final boolean bigEnough = disk.sizeMb() >= this.flow.footprintMb();
            if (bigEnough && (takeOver == null || !takeOver.hasSystem() && disk.hasSystem())) {
                takeOver = disk;
            }
        }
        final List<BsdDiskChoice> choices = new ArrayList<>(3);
        // Auto (ZFS) from the Transition on: its own page chooses the disks, and erases them when it installs.
        if (takeOver != null && this.flow.facts().carriers().contains(FileSystemType.ZFS)) {
            choices.add(new BsdDiskChoice(auto != null ? auto : takeOver, false, true));
        }
        if (auto != null) {
            choices.add(new BsdDiskChoice(auto, false, false));
        } else if (takeOver != null) {
            choices.add(new BsdDiskChoice(takeOver, true, false));
        }
        if (beside != null) {
            choices.add(new BsdDiskChoice(beside, false, false));
        }
        return choices;
    }

    /**
     * Where that disk sits among bsdinstall's own rows, or the first row when it is in none. A disk named by both
     * the erasing Auto row and the Beside row lands on Beside, so the page never opens with the cursor on the one
     * choice that deletes something.
     */
    private int indexOfBsdChoice(final int slot) {
        final List<BsdDiskChoice> choices = this.bsdDiskChoices();
        final boolean zfs = FileSystemType.ZFS.serializedName().equals(this.flow.placement().fileSystem());
        int found = -1;
        for (int i = 0; i < choices.size(); i++) {
            final BsdDiskChoice choice = choices.get(i);
            if (choice.zfs() != zfs) {
                continue;
            }
            if (choice.disk().slot() == slot && (found < 0 || !choice.erasesIt())) {
                found = i;
            }
        }
        return Math.max(0, found);
    }

    /** Where the cursor starts on Ubuntu's ways: on the one the installer is set on. */
    private int indexOfUbuntuChoice() {
        final List<DiskChoices.Option> options = DiskChoices.ubuntuOptions(this.flow);
        final DiskChoices.Option.Kind chosen = DiskChoices.ubuntuChosen(this.flow);
        for (int i = 0; i < options.size(); i++) {
            final DiskChoices.Option option = options.get(i);
            if (option.kind() == chosen && (chosen == DiskChoices.Option.Kind.CUSTOM || option.disk() != null
                    && option.disk().slot() == this.flow.targetSlot())) {
                return i;
            }
        }
        return 0;
    }

    /** Where the cursor starts on Frames XP's format page: on the file system chosen, else the first. */
    private int indexOfFormat() {
        final List<DiskChoices.Format> formats = DiskChoices.xpFormats(this.flow);
        for (int i = 0; i < formats.size(); i++) {
            if (formats.get(i).fileSystem().equals(this.flow.placement().fileSystem())) {
                return i;
            }
        }
        return 0;
    }

    /** Puts the system on the partition or free space under the cursor. */
    private void placeOnPick() {
        final List<DiskChoices.Pick> picks = DiskChoices.picks(this.flow);
        if (this.selection >= 0 && this.selection < picks.size()) {
            final DiskChoices.Pick pick = picks.get(this.selection);
            this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos, InstallerActionPayload.ACTION_PLACE,
                    pick.disk().slot(), pick.spot().startMb()));
        }
    }

    /**
     * One of bsdinstall's own disk rows: which disk, whether choosing it erases what is already on it, and whether it
     * is Auto (ZFS), whose own page erases the disks it is given.
     */
    private record BsdDiskChoice(InstallerFlow.Disk disk, boolean erasesIt, boolean zfs) {
    }

    /**
     * A partition the disk step has offered to delete or format, waiting for a yes.
     *
     * @param action    what yes does, one of the installer's actions
     * @param diskIndex the disk's place among the machine's disks, as the question names it
     * @param slot      the disk's slot
     * @param number    the partition's number
     */
    private record PartitionAsk(int action, int diskIndex, int slot, int number) {
    }

    /** Whether the disk under the cursor already carries a system, which is what offers a choice about it. */
    private boolean chosenDiskHasSystem() {
        final InstallerFlow.Disk disk = this.chosenDisk();
        return disk != null && disk.hasSystem();
    }

    /**
     * Ticks or unticks whichever checkbox the cursor is on, on the one page bsdinstall draws a single one on and
     * the one it draws two on; answers whether there was one there to tick.
     */
    private boolean toggleCheckbox() {
        if (this.flow.page() == InstallerPage.COMPONENTS) {
            this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                    InstallerActionPayload.ACTION_PORTS, this.flow.portsSelected() ? 0 : 1));
            return true;
        }
        if (this.flow.page() == InstallerPage.SERVICES) {
            if (this.selection == 0) {
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_CRON, this.flow.cronEnabled() ? 0 : 1));
                return true;
            }
            if (this.selection == 1) {
                this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                        InstallerActionPayload.ACTION_SSHD, this.flow.sshdEnabled() ? 0 : 1));
                return true;
            }
        }
        return false;
    }

    private int indexOfSlot(final int slot) {
        for (int i = 0; i < this.flow.disks().size(); i++) {
            if (this.flow.disks().get(i).slot() == slot) {
                return i;
            }
        }
        return 0;
    }

    /** The pages the installer that gathers its questions lists, by their place in its order. */
    private List<Integer> hubPages() {
        final List<Integer> pages = new ArrayList<>();
        final List<InstallerStyle.Stage> stages = this.flow.style().stages();
        for (int i = 0; i < stages.size(); i++) {
            if (stages.get(i).asks() && stages.get(i).page() != InstallerPage.HUB) {
                pages.add(i);
            }
        }
        return pages;
    }

    /** The wheel moves the list of an installer that draws its own page, when the page has one longer than it shows. */
    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX,
                                 final double scrollY) {
        return this.own != null && this.own.scrolled(scrollY)
                || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void send(final InstallerActionPayload payload) {
        // A face answers nothing for anybody: nobody is at it.
        if (!onFace()) {
            PacketDistributor.sendToServer(payload);
        }
    }

    /**
     * Letting the button go does what it says, as long as the mouse is still on it.
     *
     * <p>Sliding off a held button and letting go there cancels it, which is how every button anybody has ever
     * used behaves and the one way out of a press somebody did not mean.
     */
    @Override
    public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
        final InstallerFrames.Held pressed = this.held;
        this.held = InstallerFrames.Held.NONE;
        if (pressed == InstallerFrames.Held.NONE) {
            return super.mouseReleased(mouseX, mouseY, button);
        }
        if (this.buttonUnder(mouseX, mouseY) != pressed) {
            return true;
        }
        switch (pressed) {
            case NEXT -> this.confirm();
            case BACK -> this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                    InstallerActionPayload.ACTION_BACK));
            case CANCEL -> this.quit();
            case ERASE -> {
                // Quince's installers have no erase here: the same place is their Switch Disk, the next disk along.
                if (this.flow.chrome() == InstallerChrome.QUINCE_DESKTOP) {
                    this.switchDisk();
                } else {
                    this.offerErase();
                }
            }
            default -> {
            }
        }
        return true;
    }

    /** Puts the installer on the next disk of the machine, round to the first after the last. */
    private void switchDisk() {
        final List<InstallerFlow.Disk> disks = this.flow.disks();
        if (disks.isEmpty()) {
            return;
        }
        final InstallerFlow.Disk now = this.flow.target();
        // With no disk chosen yet, the next is the first.
        int at = -1;
        for (int i = 0; i < disks.size(); i++) {
            if (now != null && disks.get(i).slot() == now.slot()) {
                at = i;
            }
        }
        this.send(InstallerActionPayload.of(this.computerPos, this.monitorPos,
                InstallerActionPayload.ACTION_SELECT_DISK, disks.get((at + 1) % disks.size()).slot()));
    }

    /** Which of the frame's buttons is under that point, or none. */
    private InstallerFrames.Held buttonUnder(final double mouseX, final double mouseY) {
        if (hit(this.nextButton, mouseX, mouseY)) {
            return InstallerFrames.Held.NEXT;
        }
        if (hit(this.backButton, mouseX, mouseY)) {
            return InstallerFrames.Held.BACK;
        }
        if (hit(this.cancelButton, mouseX, mouseY)) {
            return InstallerFrames.Held.CANCEL;
        }
        if (hit(this.eraseButton, mouseX, mouseY)) {
            return InstallerFrames.Held.ERASE;
        }
        return InstallerFrames.Held.NONE;
    }

    /** Remembers where a list was drawn, so a click lands on the row the player is looking at. */
    private void listAt(final int left, final int top, final int width, final int rows) {
        this.listLeft = left;
        this.listTop = top;
        this.listWidth = width;
        this.listRows = rows;
        this.listRowHeight = this.row();
    }

    /**
     * Whether this page is one of the ones drawn as plain text, which are written at the size a machine's own
     * output is written at.
     *
     * <p>The installers that ran in text ran in a terminal and fitted a screenful of it; the ones with a shape
     * of their own drew their words inside boxes they had already sized, so those stay as they are.
     */
    private boolean textMode() {
        return this.flow.chrome() == InstallerChrome.FULL_TEXT
                || this.flow.chrome() == InstallerChrome.BOXED_TEXT;
    }

    /**
     * Writes one line of a page in whichever way that page is written: a text-mode page in the terminal font, one
     * character to a cell, the others in the game's font.
     */
    @Override
    public void say(final GuiGraphics g, final String text, final int x, final int y, final int colour) {
        if (this.textMode()) {
            final TermFace.Fitted wall = InstallerFrames.wall();
            TermText.draw(wall.face(), g, font, text, x, y, wall.scale(), colour);
        } else {
            Draw.text(g, font, text, x, y, colour);
        }
    }

    /** The same, ending at {@code rightEdge}. */
    @Override
    public void sayRight(final GuiGraphics g, final String text, final int rightEdge, final int y,
                         final int colour) {
        this.say(g, text, rightEdge - this.width(text), y, colour);
    }

    /** How wide that line comes out in the size this page is written at. */
    @Override
    public int width(final String text) {
        if (!this.textMode()) {
            return font.width(text);
        }
        final TermFace.Fitted wall = InstallerFrames.wall();
        return TermText.width(wall.face(), text, wall.scale());
    }

    /** How far apart this page's rows sit, which the mouse also has to know to find the one under it. */
    @Override
    public int row() {
        return this.textMode() ? WALL_ROW + InstallerLayout.TEXT_ROW_EXTRA : InstallerLayout.ROW;
    }

    /** A label cut to the room it has, measured in the size this page is written at. */
    @Override
    public String fit(final String text, final int room) {
        if (!this.textMode()) {
            return InstallerFrames.clip(font, text, room);
        }
        final TermFace.Fitted wall = InstallerFrames.wall();
        return TermText.clip(wall.face(), text, room, wall.scale());
    }

    private void drawWelcome(final GuiGraphics g, final InstallerFrames.Frame f) {
        /*
         * One of them opens by checking the machine rather than by greeting it, and every line it checks is a
         * rule the game already keeps. A welcome with that installer's heading over it and no check under it
         * was the heading promising something the page never did.
         */
        if (this.flow.style() == InstallerStyle.FRAMES_95) {
            this.drawCheck(g, f);
            return;
        }
        if (this.flow.style() == InstallerStyle.BSD_INSTALL) {
            final InstallerFrames.Paint bsdPaint = f.paint();
            final int bsdStep = this.row();
            this.say(g, of(BSD_WELCOME_BODY_1.with(this.flow.systemName())), f.x(), f.y(), bsdPaint.text());
            this.say(g, of(BSD_WELCOME_BODY_2.with(this.flow.systemName())), f.x(), f.y() + bsdStep,
                    bsdPaint.text());
            return;
        }
        final InstallerFrames.Paint p = f.paint();
        final InstallerFlow.Disk disk = this.flow.target();
        final int step = this.row();
        int ty = f.y();
        /*
         * The later editions greet with their name and one big Install now, which the frame has drawn: what is left
         * to say is only where it found room.
         */
        if (!InstallerFrames.brandsWelcome(this.flow.chrome())) {
            this.say(g, of(PREPARES.with(this.flow.systemName())), f.x(), ty, p.text());
            ty += step * 2;
            this.say(g, of(TO_SET_UP.with(this.flow.systemName())), f.x(), ty, p.text());
            ty += step;
            this.say(g, of(TO_QUIT), f.x(), ty, p.text());
            ty += step * 2;
        }
        if (disk == null) {
            this.say(g, of(NO_ROOM_ANYWHERE), f.x(), ty, p.accent());
            return;
        }
        this.say(g, of(FOUND_DISK.with(this.flow.systemName())), f.x(), ty, p.dim());
        ty += step;
        // Cut to the page, since a drive names itself at whatever length its maker chose.
        this.say(g, this.fit(of(DISK_WIDE.with(this.numberOf(disk), disk.label())), f.w()), f.x() + 8, ty, p.bright());
        ty += step;
        this.say(g, of(HOLDS_FREE.with(holds(disk), size(this.flow.freeOn(disk)))), f.x() + 8, ty, p.dim());
        // A page that cannot be left says why: the disk has no room for the system beside what it holds.
        if (!this.flow.canContinue()) {
            InstallerDiskPages.paragraph(g, this, InstallerDiskPages.planSays(this.flow), f.x(), ty + step * 2, f.w(),
                    p.accent());
        }
    }

    /*
     * The number a disk goes by on every page and at the self-test, its place among the machine's disks: the bay it
     * sits in counts empty ones and those of a cabinet with none.
     */
    private int numberOf(final InstallerFlow.Disk disk) {
        return Math.max(0, this.flow.disks().indexOf(disk));
    }

    /**
     * The check one installer ran before it would start: the machine, line by line, each one ticked.
     *
     * <p>Every line is a rule the game keeps anyway, which is the point of showing them: the player watches
     * the installer satisfy itself about the generation, the processor, the memory, the room on the disk and
     * the medium in the drive, and knows what the refusal would have been about if one came.
     */
    private void drawCheck(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final FirmwareStatePayload.Machine machine = this.state == null ? null : this.state.machine();
        final InstallerFlow.Disk disk = this.flow.target();
        final String unknown = of(READING);
        final String noRoom = of(NO_DISK_WITH_ROOM);
        final String[][] rows = {
                {of(GENERATION), machine == null || machine.eraLabel().isEmpty() ? unknown : of(machine.eraLabel())},
                {of(PROCESSOR), machine == null || machine.cpuName().isEmpty() ? unknown : of(machine.cpuName())},
                {of(MEMORY), machine == null ? unknown : size(machine.ramMb())},
                {of(DISK.with(disk == null ? "-" : Integer.toString(this.numberOf(disk)))),
                        disk == null ? noRoom : of(FREE.with(size(this.flow.freeOn(disk))))},
                {of(INSTALLATION_MEDIUM), this.flow.systemName()},
        };
        final int step = this.row();
        int ty = f.y();
        for (final String[] line : rows) {
            // A row is ticked when it holds an answer: not the one still being read, not the refusal.
            final boolean good = !unknown.equals(line[1]) && !noRoom.equals(line[1]);
            final String label = line[0] + " ";
            this.say(g, label, f.x(), ty, p.text());
            /*
             * The dots between the question and the answer, which is how a check of that age tied the two
             * together across a screen that had no columns to line them up in.
             */
            final int answerAt = f.x() + f.w() - InstallerLayout.LEADER_RIGHT_MARGIN - this.width(line[1]);
            this.leader(g, f.x() + this.width(label), answerAt - InstallerLayout.LEADER_GAP, ty, p.dim());
            this.say(g, line[1], answerAt, ty, p.text());
            if (good) {
                this.sayRight(g, of(OK), f.x() + f.w(), ty, p.accent());
            }
            ty += step;
        }
        ty += step;
        this.say(g, of(NEEDS_ON_DISK.with(this.flow.systemName(), size(this.flow.footprintMb()))),
                f.x(), ty, p.dim());
    }

    /** The row of dots between a question and its answer, drawn to fill exactly the gap between them. */
    private void leader(final GuiGraphics g, final int from, final int to, final int y, final int colour) {
        final int step = Math.max(1, this.width("."));
        final int dots = (to - from) / step;
        if (dots <= 1) {
            return;
        }
        this.say(g, ".".repeat(dots), from, y, colour);
    }

    private void drawDisks(final GuiGraphics g, final InstallerFrames.Frame f) {
        if (this.flow.style() == InstallerStyle.BSD_INSTALL) {
            this.drawBsdDisks(g, f);
            return;
        }
        if (this.flow.page() == InstallerPage.DISK && this.flow.style() == InstallerStyle.FRAMES_XP) {
            this.drawn = null;
            if (this.partitionAsk != null) {
                XpTextPages.delete(g, this, f, this.flow, this.selection);
            } else if (this.sizing != null) {
                XpTextPages.create(g, this, f, this.flow, this.selection, this.sizing);
            } else {
                this.drawn = XpTextPages.list(g, this, f, this.flow, this.selection);
            }
            return;
        }
        if (this.flow.page() == InstallerPage.DISK && this.flow.style().listsPartitions()) {
            this.drawn = InstallerDiskPages.table(g, this, f, this.flow, this.selection, PAGE.get().columnRule(),
                    this.sizing);
            return;
        }
        if (this.flow.page() == InstallerPage.DISK && this.flow.style() == InstallerStyle.UBUNTU) {
            this.drawn = InstallerDiskPages.ubuntu(g, this, f, this.flow, this.selection);
            return;
        }
        final InstallerFrames.Paint p = f.paint();
        final boolean table = this.flow.chrome() == InstallerChrome.CARD
                || InstallerFrames.brandsWelcome(this.flow.chrome());
        final int step = this.row();
        int ty = f.y();
        if (this.flow.style().consoleSettings()) {
            this.say(g, of(SYSV_CHOOSE_DISK.with(this.flow.systemName())), f.x(), ty, p.text());
            ty += step * 2;
        }
        if (table) {
            Draw.text(g, font, of(COLUMN_DISK), f.x() + InstallerLayout.TABLE_INSET, ty, p.dim());
            right(g, of(COLUMN_SIZE), f.x() + f.w() - InstallerLayout.SIZE_COLUMN, ty, p.dim());
            right(g, of(COLUMN_FREE), f.x() + f.w() - InstallerLayout.FREE_COLUMN, ty, p.dim());
            right(g, of(COLUMN_HOLDS), f.x() + f.w() - InstallerLayout.TABLE_INSET, ty, p.dim());
            g.fill(f.x(), ty + InstallerLayout.TABLE_HEADER_RULE_DY, f.x() + f.w(),
                    ty + InstallerLayout.TABLE_HEADER_RULE_DY + 1, PAGE.get().columnRule());
            ty += InstallerLayout.TABLE_HEADER_GAP;
        }
        // Debian's partitioner and Fedora's destination list each disk's partitions under it.
        final boolean partitionsUnder = this.flow.page() == InstallerPage.DISK
                && (this.flow.style() == InstallerStyle.DEBIAN || this.flow.style() == InstallerStyle.FEDORA);
        final List<Integer> rowMap = new ArrayList<>();
        final int listTopY = ty;
        if (!partitionsUnder) {
            this.listAt(f.x(), ty, f.w(), this.flow.disks().size());
        }
        for (int i = 0; i < this.flow.disks().size(); i++) {
            final InstallerFlow.Disk disk = this.flow.disks().get(i);
            final boolean here = i == this.selection;
            if (here) {
                g.fill(f.x(), ty - 1, f.x() + f.w(), ty + step - 1, p.select());
                if (table) {
                    g.fill(f.x(), ty - 1, f.x() + 2, ty + step - 1, p.accent());
                }
            }
            final int row = here ? p.selectText() : p.text();
            final int faint = here ? p.selectText() : p.dim();
            /*
             * The name is cut to the room actually left beside whatever is written to its right, measured
             * rather than guessed. It used to be cut to a fixed width that took no account of how wide the
             * columns beside it had turned out, so a long drive name ran straight through the figures next
             * to it and the two were drawn on top of each other.
             */
            if (table) {
                final String sizeText = size(disk.sizeMb());
                final int sizeLeft = f.x() + f.w() - InstallerLayout.SIZE_COLUMN - font.width(sizeText);
                Draw.text(g, font, InstallerFrames.clip(font, of(DISK_NARROW.with(i, disk.label())),
                        sizeLeft - InstallerLayout.COLUMN_GAP - (f.x() + InstallerLayout.TABLE_INSET)),
                        f.x() + InstallerLayout.TABLE_INSET, ty, row);
                right(g, sizeText, f.x() + f.w() - InstallerLayout.SIZE_COLUMN, ty, faint);
                right(g, size(this.flow.freeOn(disk)), f.x() + f.w() - InstallerLayout.FREE_COLUMN, ty, faint);
                right(g, disk.hasSystem() ? disk.holds() : of(NOTHING), f.x() + f.w() - InstallerLayout.TABLE_INSET,
                        ty, faint);
            } else {
                final String state = of(HOLDS_FREE.with(holds(disk), size(this.flow.freeOn(disk))));
                this.say(g, this.fit(of(DISK_WIDE.with(i, disk.label())),
                        f.w() - this.width(state) - InstallerLayout.COLUMN_GAP), f.x(), ty, row);
                this.sayRight(g, state, f.x() + f.w(), ty, faint);
            }
            ty += step;
            rowMap.add(i);
            if (partitionsUnder) {
                ty = InstallerDiskPages.partitionsUnder(g, this, f, this.flow, disk, ty, rowMap);
            }
        }
        if (partitionsUnder) {
            this.drawn = new InstallerDiskPages.Drawn(listTopY, rowMap, List.of());
        }
        ty += step;
        final boolean sysV = this.flow.style().consoleSettings();
        if (!sysV) {
            this.say(g, of(NEEDS.with(this.flow.systemName(), size(this.flow.footprintMb()))), f.x(), ty, p.dim());
        }
        if (partitionsUnder || this.flow.style() == InstallerStyle.PLAIN) {
            InstallerDiskPages.paragraph(g, this, InstallerDiskPages.planSays(this.flow), f.x(), ty + step, f.w(),
                    this.flow.plan().ok() ? p.dim() : p.accent());
            return;
        }
        final InstallerFlow.Disk disk = this.chosenDisk();
        int nameY = ty + step * 2;
        if (disk != null && disk.hasSystem() && sysV) {
            /*
             * The choice UNIX asks inline instead of behind a separate warning: which disk holds a system
             * already, and whether to erase it or keep it and dual-boot. `1`/`2` answer it; the name field a
             * few lines under it is deliberately kept clear of the choice's own rows. The erase choice is
             * always the way on, so it is drawn whenever the disk holds a system, whether or not there is
             * room to share it.
             */
            ty += step;
            this.say(g, of(SYSV_HOLDS_QUESTION.with(disk.label(), disk.holds())), f.x(), ty, p.text());
            ty += step * 2;
            final boolean erasing = this.flow.eraseSlot() == disk.slot();
            // Whether there is room beside it is the plan's to say: free megabytes inside a partition are no room.
            final InstallPlan.Plan keeping = InstallPlan.keeping(this.flow, disk);
            final boolean fits = keeping.ok();
            this.say(g, (erasing ? "> " : "  ") + of(SYSV_ERASE_OPTION.with(disk.label(), this.flow.systemName())),
                    f.x(), ty, erasing ? p.bright() : p.text());
            ty += step;
            final int besideInk = !fits ? p.dim() : erasing ? p.text() : p.bright();
            this.say(g, (erasing || !fits ? "  " : "> ")
                            + of(this.isOn(disk) ? SYSV_AGAIN_OPTION.with(this.flow.systemName())
                                    : SYSV_BESIDE_OPTION.with(this.flow.systemName(), disk.holds())),
                    f.x(), ty, besideInk);
            if (!fits) {
                ty += step;
                this.say(g, this.fit("     " + of(InstallPlan.reason(keeping.problem() == null
                        ? InstallPlan.Problem.NO_ROOM : keeping.problem(), this.flow.systemName())), f.w()), f.x(), ty,
                        p.accent());
            }
            nameY = ty + step * 2;
        } else if (disk != null && !this.flow.roomOn(disk)) {
            this.say(g, of(NO_ROOM_HERE), f.x(), ty + step, p.accent());
        } else if (disk != null) {
            // What the installer does with the disk chosen: erased, beside its other partitions, on one of them.
            this.say(g, this.fit(InstallerDiskPages.planSays(this.flow), f.w()), f.x(), ty + step, p.dim());
        }
        if (this.flow.page() == InstallerPage.SETTINGS) {
            final String label = of(COMPUTER_NAME) + "  ";
            final int after = this.width(label);
            this.say(g, label, f.x(), nameY, p.bright());
            this.name(g, f.x() + after, nameY, f.w() - after, p.bright());
        }
    }

    /**
     * bsdinstall's own two-row choice: Auto whole-disk or Beside an existing system, each naming the disk it
     * would use, with the raw table of every disk underneath for reference.
     */
    private void drawBsdDisks(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        int ty = f.y();
        this.say(g, of(BSD_DISK_INTRO.with(this.flow.systemName())), f.x(), ty, p.text());
        ty += step * 2;
        final List<BsdDiskChoice> choices = this.bsdDiskChoices();
        this.listAt(f.x(), ty, f.w(), choices.size());
        for (int i = 0; i < choices.size(); i++) {
            final BsdDiskChoice choice = choices.get(i);
            final InstallerFlow.Disk disk = choice.disk();
            final boolean here = i == this.selection;
            if (here) {
                g.fill(f.x(), ty - 1, f.x() + f.w(), ty + step - 1, p.select());
            }
            final String label = choice.zfs() ? of(InstallerScreenTexts.BSD_DISK_AUTO_ZFS) : choice.erasesIt()
                    ? disk.hasSystem()
                            ? of(BSD_DISK_AUTO_ERASE.with(disk.label(), size(disk.sizeMb()), disk.holds()))
                            : of(BSD_DISK_AUTO_ERASE_FILES.with(disk.label(), size(disk.sizeMb())))
                    : !disk.hasSystem()
                            ? of(BSD_DISK_AUTO.with(disk.label(), size(disk.sizeMb())))
                            : of(BSD_DISK_BESIDE.with(disk.label(), disk.holds(), size(disk.freeMb())));
            this.say(g, this.fit(label, f.w() - 2), f.x() + 2, ty, here ? p.selectText() : p.text());
            ty += step;
        }
        ty += step;
        for (final InstallerFlow.Disk disk : this.flow.disks()) {
            this.say(g, of(BSD_DISK_TABLE_ROW.with(disk.label(), size(disk.sizeMb()),
                    disk.hasSystem() ? disk.holds() : of(BSD_DISK_EMPTY))), f.x(), ty, p.dim());
            ty += step;
        }
    }

    private void drawName(final GuiGraphics g, final InstallerFrames.Frame f) {
        if (this.flow.style() == InstallerStyle.BSD_INSTALL) {
            this.drawBsdName(g, f);
            return;
        }
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        int ty = f.y();
        this.say(g, of(NAME_HELP_FIRST), f.x(), ty, p.dim());
        this.say(g, of(NAME_HELP_SECOND), f.x(), ty + step, p.dim());
        ty += step * 3;
        this.say(g, of(COMPUTER_NAME), f.x(), ty, p.text());
        final int fx = f.x();
        final int fy = ty + step + InstallerLayout.NAME_FIELD_DY;
        final int fw = Math.min(InstallerLayout.NAME_FIELD_W, f.w());
        final int inset = InstallerLayout.NAME_FIELD_TEXT_INSET;
        g.fill(fx, fy, fx + fw, fy + InstallerLayout.NAME_FIELD_H, PAGE.get().field());
        g.fill(fx, fy + InstallerLayout.NAME_FIELD_H - 1, fx + fw, fy + InstallerLayout.NAME_FIELD_H, p.accent());
        this.name(g, fx + inset, fy + inset, fw - 2 * inset, PAGE.get().fieldInk());
    }

    /** bsdinstall's own hostname page: its two lines and the navy field its real dialogs type into. */
    private void drawBsdName(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        int ty = f.y();
        this.say(g, of(BSD_NAME_BODY_1), f.x(), ty, p.text());
        this.say(g, of(BSD_NAME_BODY_2), f.x(), ty + step, p.text());
        ty += step * 3;
        final int fx = f.x();
        final int fy = ty;
        final int fw = Math.min(InstallerLayout.NAME_FIELD_W, f.w());
        final int inset = InstallerLayout.NAME_FIELD_TEXT_INSET;
        g.fill(fx, fy, fx + fw, fy + InstallerLayout.NAME_FIELD_H, InstallerFrames.bsdField());
        this.name(g, fx + inset, fy + inset, fw - 2 * inset, InstallerFrames.bsdFieldText());
    }

    /**
     * The name being typed, in {@code room} pixels from {@code x}: a longer one scrolls under the caret as a text field
     * does, instead of running past the edge of the box and over whatever is drawn beside it. The caret comes and goes,
     * so a field waiting to be typed in looks like one, and is the underscore of a console on a page that is one.
     */
    private void name(final GuiGraphics g, final int x, final int y, final int room, final int ink) {
        this.typed.draw(new TypedText.ILetters() {

            @Override
            public int width(final String words) {
                return InstallerScreen.this.width(words);
            }

            @Override
            public void write(final String words, final int atX, final int atY, final int colour) {
                InstallerScreen.this.say(g, words, atX, atY, colour);
            }

            @Override
            public void light(final int atX, final int atY, final int width, final int colour) {
                g.fill(atX, atY - 1, atX + width, atY + CARET_H, colour);
            }

            @Override
            public void caret(final int atX, final int atY, final int colour) {
                if (InstallerScreen.this.textMode()) {
                    InstallerScreen.this.say(g, "_", atX, atY, colour);
                } else {
                    this.light(atX, atY, 1, colour);
                }
            }
        }, x, y, room, ink, this.blink / CARET_TICKS % 2 == 0);
    }

    /*
     * What is typed and chosen on the page the installer is on, the same for everybody at the machine. The page's name
     * goes with each thing: what was left on another is no part of this one.
     */
    private void shares(final SharedFields fields) {
        if (this.flow == null) {
            return;
        }
        final String page = this.flow.page().name() + ".";
        if (this.own != null) {
            this.own.shares(page, fields);
            return;
        }
        fields.text(page + "name", this.typed::text, this.typed::follow)
                .number(page + "row", () -> this.selection,
                        to -> this.selection = Math.clamp(to, 0, Math.max(0, this.rowCount() - 1)))
                .number(page + "erase", () -> this.erasePrompt, to -> this.erasePrompt = to)
                .numbers(page + "ask", () -> this.partitionAsk == null ? List.of()
                        : List.of(this.partitionAsk.action(), this.partitionAsk.diskIndex(), this.partitionAsk.slot(),
                                this.partitionAsk.number()), to -> this.partitionAsk = to.size() < 4 ? null
                        : new PartitionAsk(to.get(0), to.get(1), to.get(2), to.get(3)))
                .words(page + "size", () -> this.sizing == null ? List.of() : this.sizing.written(),
                        to -> this.sizing = InstallerDiskPages.Sizing.read(to));
    }

    private void drawDesktops(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        final boolean bsd = this.flow.style() == InstallerStyle.BSD_INSTALL;
        int ty = f.y();
        if (bsd) {
            this.say(g, of(BSD_DESKTOP_INTRO_1), f.x(), ty, p.text());
            this.say(g, of(BSD_DESKTOP_INTRO_2), f.x(), ty + step, p.text());
        } else if (this.flow.has(InstallerFlow.OWN_DESKTOPS) && !this.flow.desktops().isEmpty()) {
            this.say(g, of(MEDIUM_DESKTOPS), f.x(), ty, p.dim());
            this.say(g, of(MIRROR_SECOND.with(this.flow.systemName())), f.x(), ty + step, p.dim());
        } else if (this.flow.mirrorAnswers()) {
            this.say(g, of(MIRROR_FIRST.with(this.flow.mirrorHost())), f.x(), ty, p.dim());
            this.say(g, of(MIRROR_SECOND.with(this.flow.systemName())), f.x(), ty + step, p.dim());
        } else {
            this.say(g, of(NO_MIRROR), f.x(), ty, p.dim());
        }
        ty += step * 2 + 4;
        this.listAt(f.x(), ty, f.w(), this.flow.desktops().size() + 1);
        for (int i = 0; i <= this.flow.desktops().size(); i++) {
            final boolean here = i == this.selection;
            if (here) {
                g.fill(f.x(), ty - 1, f.x() + f.w(), ty + step - 1, p.select());
            }
            final int row = here ? p.selectText() : p.text();
            /*
             * The mark of what is chosen, written out rather than drawn: these installers ran in text, and a
             * filled bracket or star was the whole of what a chosen option looked like there.
             */
            final String mark = here ? (bsd ? "(*) " : "(X) ") : "( ) ";
            if (i == 0) {
                this.say(g, mark + (bsd ? of(BSD_DESKTOP_NONE) : of(TERMINAL_ONLY_CHOICE)), f.x() + 2, ty, row);
            } else {
                final InstallerFlow.Desktop desktop = this.flow.desktops().get(i - 1);
                this.say(g, mark + desktop.name(), f.x() + 2, ty, row);
                if (!bsd) {
                    this.sayRight(g, size(desktop.sizeMb()), f.x() + f.w(), ty, here ? p.selectText() : p.dim());
                }
            }
            ty += step;
        }
    }

    /** bsdinstall's one optional component: base and kernel always go, and a single checkbox for the ports tree. */
    private void drawComponents(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        int ty = f.y();
        this.say(g, of(BSD_COMPONENTS_INTRO_1), f.x(), ty, p.text());
        this.say(g, of(BSD_COMPONENTS_INTRO_2), f.x(), ty + step, p.text());
        ty += step * 3;
        this.say(g, "[*] " + of(BSD_COMPONENT_BASE), f.x(), ty, p.text());
        ty += step;
        this.say(g, "[*] " + of(BSD_COMPONENT_KERNEL), f.x(), ty, p.text());
        ty += step;
        this.listAt(f.x(), ty, f.w(), 1);
        final boolean here = this.selection == 0;
        if (here) {
            g.fill(f.x(), ty - 1, f.x() + f.w(), ty + step - 1, p.select());
        }
        final String mark = this.flow.portsSelected() ? "[*] " : "[ ] ";
        this.say(g, mark + of(BSD_COMPONENT_PORTS), f.x(), ty, here ? p.selectText() : p.text());
    }

    /** Where bsdinstall's own packages and ports come from: the network's Mirror, when one answers, or none. */
    private void drawMirror(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        int ty = f.y();
        this.say(g, of(BSD_MIRROR_INTRO), f.x(), ty, p.text());
        ty += step * 2;
        final boolean answers = this.flow.mirrorAnswers();
        final int rows = answers ? 2 : 1;
        this.listAt(f.x(), ty, f.w(), rows);
        for (int i = 0; i < rows; i++) {
            final boolean here = i == this.selection;
            if (here) {
                g.fill(f.x(), ty - 1, f.x() + f.w(), ty + step - 1, p.select());
            }
            // The address stands in the column the other row's word does.
            final String label = answers && i == 0 ? of(BSD_MIRROR_OPTION.with(String.format(Locale.ROOT, "%-18s",
                    FetchVoice.mirrorAddress(this.flow.mirrorHost())))) : of(BSD_MIRROR_NONE);
            this.say(g, label, f.x(), ty, here ? p.selectText() : p.text());
            ty += step;
        }
    }

    /** The two services bsdinstall lets the player start at boot: {@code cron} and {@code sshd}. */
    private void drawServices(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        int ty = f.y();
        this.say(g, of(BSD_SERVICES_INTRO_1), f.x(), ty, p.text());
        this.say(g, of(BSD_SERVICES_INTRO_2), f.x(), ty + step, p.text());
        ty += step * 3;
        this.listAt(f.x(), ty, f.w(), 2);
        final String[] labels = {of(BSD_SERVICE_CRON), of(BSD_SERVICE_SSHD)};
        final boolean[] on = {this.flow.cronEnabled(), this.flow.sshdEnabled()};
        for (int i = 0; i < labels.length; i++) {
            final boolean here = i == this.selection;
            if (here) {
                g.fill(f.x(), ty - 1, f.x() + f.w(), ty + step - 1, p.select());
            }
            final String mark = on[i] ? "[*] " : "[ ] ";
            this.say(g, mark + labels[i], f.x(), ty, here ? p.selectText() : p.text());
            ty += step;
        }
    }

    private void drawHub(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        int ty = f.y();
        final List<Integer> pages = this.hubPages();
        this.listAt(f.x(), ty, f.w(), 0);
        for (int i = 0; i < pages.size(); i++) {
            final InstallerPage page = this.flow.style().stages().get(pages.get(i)).page();
            final boolean wanted = this.flow.wants(page);
            final boolean here = i == this.selection;
            if (here) {
                g.fill(f.x(), ty - 1, f.x() + f.w(), ty + step * 2 - 1, p.select());
            }
            this.say(g, (i + 1) + ") " + (wanted ? "[!]" : "[x]") + " "
                            + GameText.resolve(this.flow.style().heading(page, this.flow.systemName())),
                    f.x() + 2, ty, here ? p.selectText() : wanted ? p.accent() : p.text());
            this.say(g, this.answerFor(page), f.x() + 22, ty + step, here ? p.selectText() : p.dim());
            ty += step * 2 + 2;
        }
        this.say(g, of(HUB_FOOT), f.x(), ty + 4, p.dim());
    }

    /** What each question on the list has been answered with so far, in a few words. */
    private String answerFor(final InstallerPage page) {
        return switch (page) {
            case DISK, SETTINGS -> of(this.flow.target() == null ? NO_DISK_SELECTED.text()
                    : DISK_ANSWER.with(this.flow.target().slot(), this.flow.target().label()));
            case NAME -> of(this.flow.computerName().isBlank() ? NOT_SET.text()
                    : ANSWER.with(this.flow.computerName()));
            case DESKTOP -> of(this.flow.desktop() == null ? TERMINAL_ONLY_ANSWER.text()
                    : ANSWER.with(this.flow.desktop().name()));
            default -> "";
        };
    }

    /**
     * The copy, in the shape the installer doing it reported one.
     *
     * <p>These never looked alike. One put a single bar in a box and named the drive it was reading; another
     * listed every step and dotted its way across to a "done"; another had one gauge and a percentage on it;
     * the graphical ones kept their list down the side and said only what they were doing now. Drawing one
     * list and one bar for all of them made the most-watched minute of every installation the same minute.
     */
    private void drawWork(final GuiGraphics g, final InstallerFrames.Frame f) {
        switch (this.flow.style()) {
            case FRAMES_XP -> {
                if (this.flow.chrome() != InstallerChrome.SIDE_PANEL) {
                    this.drawWorkBar(g, f);
                } else if (!ServerSetupFrame.draws(this.flow)) {
                    // The server's own frame tells of the server there instead.
                    this.drawWorkBeside(g, f);
                }
            }
            case MC_DOS, FRAMES_95, DEBIAN -> this.drawWorkBar(g, f);
            case FRAMES_7, FRAMES_10 -> this.drawWorkChecklist(g, f);
            case FRAMES_11 -> this.drawWorkSteps(g, f);
            case BSD_INSTALL -> this.drawWorkBsd(g, f);
            case SYSTEM_V, SOLARIX, PK_UX -> this.drawWorkSysV(g, f);
            default -> this.drawWorkLog(g, f);
        }
    }

    /**
     * bsdinstall's own archive extraction: each file's status in its own column, then the line naming what is
     * running and the gauge that reads the whole copy's progress rather than one file's.
     */
    private void drawWorkBsd(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        final int running = this.flow.stepAt(this.ticksDone);
        int ty = f.y();
        for (int i = 0; i < this.flow.steps().size(); i++) {
            final InstallerFlow.Step line = this.flow.steps().get(i);
            final String status = i < running ? of(BSD_EXTRACT_DONE)
                    : i == running ? of(BSD_EXTRACT_IN_PROGRESS) : of(BSD_EXTRACT_WAITING);
            final String label = this.fit(GameText.resolve(line.label()),
                    f.w() - this.width(status) - InstallerLayout.COLUMN_GAP);
            this.say(g, label, f.x(), ty, i <= running ? p.text() : p.dim());
            this.sayRight(g, status, f.x() + f.w(), ty, i < running ? p.dim() : i == running ? p.select() : p.dim());
            ty += step;
        }
        ty += step;
        this.say(g, of(BSD_EXTRACTING), f.x(), ty, p.text());
        ty += step * 2;
        this.say(g, of(BSD_OVERALL_PROGRESS), f.x(), ty, p.text());
        ty += step + 2;
        final int barH = InstallerLayout.WORK_BAR_H;
        g.fill(f.x() - 1, ty - 1, f.x() + f.w() + 1, ty + barH + 1, p.dim());
        g.fill(f.x(), ty, f.x() + f.w(), ty + barH, InstallerFrames.bsdGaugeTrough());
        final int fillWidth = f.w() * this.flow.permille(this.ticksDone) / 1000;
        final int fillEdge = f.x() + fillWidth;
        g.fill(f.x(), ty, fillEdge, ty + barH, InstallerFrames.bsdGaugeFill());
        final String percentText = (this.flow.permille(this.ticksDone) / 10) + "%";
        final int textX = f.x() + (f.w() - font.width(percentText)) / 2;
        /*
         * Drawn twice: black over the whole gauge first, so it reads on the white trough, then again clipped
         * to the filled part in white, so the same figure reads on the navy underneath it too.
         */
        Draw.text(g, font, percentText, textX, ty + 1, p.text());
        if (fillEdge > f.x()) {
            g.enableScissor(f.x(), ty, fillEdge, ty + barH);
            Draw.text(g, font, percentText, textX, ty + 1, p.selectText());
            g.disableScissor();
        }
    }

    /**
     * UNIX System V's own copy: the one heading naming the disk, done/copying/waiting beside each part, the
     * hash bar every real installer of that age drew a percentage into, and the note that it keeps going
     * unwatched.
     */
    private void drawWorkSysV(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        final InstallerFlow.Disk disk = this.flow.target();
        final boolean beside = disk != null && disk.hasSystem() && this.flow.eraseSlot() != disk.slot()
                && !this.isOn(disk);
        int ty = f.y();
        if (disk != null) {
            final String heading = beside
                    ? of(SYSV_INSTALLING_BESIDE.with(this.flow.systemName(), disk.label(), disk.holds()))
                    : of(SYSV_INSTALLING.with(this.flow.systemName(), disk.label()));
            this.say(g, this.fit(heading, f.w()), f.x(), ty, p.text());
        }
        ty += step * 2;
        final int running = this.flow.stepAt(this.ticksDone);
        for (int i = 0; i < this.flow.steps().size(); i++) {
            final InstallerFlow.Step line = this.flow.steps().get(i);
            final String status = i < running ? of(DONE) : i == running ? of(SYSV_STATUS_COPYING)
                    : of(SYSV_STATUS_WAITING);
            final int statusInk = i < running ? InstallerFrames.systemVDone() : i == running ? p.bright() : p.dim();
            final String label = this.fit(GameText.resolve(line.label()),
                    f.w() - this.width(status) - InstallerLayout.LEADER_GAP);
            this.say(g, label, f.x(), ty, p.text());
            final int answerAt = f.x() + f.w() - this.width(status);
            this.leader(g, f.x() + this.width(label) + InstallerLayout.LEADER_GAP,
                    answerAt - InstallerLayout.LEADER_GAP, ty, p.dim());
            this.say(g, status, answerAt, ty, statusInk);
            ty += step;
        }
        ty += step;
        /*
         * Each cell drawn at a fixed pitch rather than as one string: '#' and '.' are different widths in the
         * proportional font this console is written in, so a bar built by concatenating them grew wider as it
         * filled and pushed its own closing bracket and percentage across the glass.
         */
        final int cellPitch = Math.max(this.width("#"), this.width("."));
        final String widestSuffix = "]  100%";
        final int cells = Math.max(1, (f.w() - this.width("[") - this.width(widestSuffix)) / cellPitch);
        final int filled = Math.max(0, Math.min(cells, cells * this.flow.permille(this.ticksDone) / 1000));
        this.say(g, "[", f.x(), ty, p.text());
        int cellX = f.x() + this.width("[");
        for (int i = 0; i < cells; i++) {
            this.say(g, i < filled ? "#" : ".", cellX, ty, p.text());
            cellX += cellPitch;
        }
        this.say(g, "]  " + (this.flow.permille(this.ticksDone) / 10) + "%", cellX, ty, p.text());
        ty += step * 2;
        this.say(g, this.secondsLeft(SECOND_LEFT_SENTENCE, SECONDS_LEFT_SENTENCE), f.x(), ty, p.text());
        ty += step * 2;
        this.say(g, of(SYSV_MONITOR_NOTE), f.x(), ty, p.dim());
    }

    /**
     * One bar and the drive being read: what the installers that reported a single figure showed.
     *
     * <p>A player watching one of these learns two things, which is what those screens gave them: how far it
     * has got, and that the medium is still being read, so taking it out now would stop the whole thing.
     */
    private void drawWorkBar(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        final InstallerFlow.Disk disk = this.flow.target();
        final int percent = this.flow.permille(this.ticksDone) / 10;
        int ty = f.y();
        if (disk != null) {
            this.say(g, this.fit(of(COPYING.with(this.flow.systemName(), disk.slot(), disk.label())), f.w()),
                    f.x(), ty, p.text());
            ty += step * 2;
        }
        final InstallerFlow.Step running = this.flow.steps().get(this.flow.stepAt(this.ticksDone));
        this.say(g, GameText.resolve(running.label()), f.x(), ty, p.bright());
        ty += step + 4;
        /* The bar itself, sunk into the page the way those installers drew one. */
        final int barH = InstallerLayout.WORK_BAR_H;
        g.fill(f.x() - 1, ty - 1, f.x() + f.w() + 1, ty + barH + 1, p.dim());
        g.fill(f.x(), ty, f.x() + f.w(), ty + barH, PAGE.get().barTrough());
        g.fill(f.x(), ty, f.x() + f.w() * this.flow.permille(this.ticksDone) / 1000, ty + barH, p.accent());
        ty += barH + InstallerLayout.WORK_BAR_GAP;
        this.say(g, of(COMPLETE.with(percent)), f.x(), ty, p.text());
        this.sayRight(g, this.secondsLeft(SECOND_LEFT, SECONDS_LEFT), f.x() + f.w(), ty, p.dim());
        ty += step;
        this.say(g, of(this.flow.overNetwork() ? READING_NETWORK.text()
                : READING_MEDIUM.with(this.mediumName())), f.x(), ty, p.dim());
    }

    /**
     * Every step with dots running out to what came of it: how the installers that ran in a terminal reported.
     */
    private void drawWorkLog(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        final int running = this.flow.stepAt(this.ticksDone);
        int ty = f.y();
        for (int i = 0; i < this.flow.steps().size(); i++) {
            final InstallerFlow.Step line = this.flow.steps().get(i);
            final boolean done = i < running;
            final String answer = done ? of(DONE) : i == running
                    ? this.flow.stepPermille(this.ticksDone) / 10 + "%" : "";
            final String label = this.fit(GameText.resolve(line.label()), f.w() - 60);
            this.say(g, label, f.x(), ty, done || i == running ? p.text() : p.dim());
            if (!answer.isEmpty()) {
                final int answerAt = f.x() + f.w() - this.width(answer);
                this.leader(g, f.x() + this.width(label) + InstallerLayout.LEADER_GAP,
                        answerAt - InstallerLayout.LEADER_GAP, ty, p.dim());
                this.say(g, answer, answerAt, ty, done ? p.dim() : p.accent());
            }
            ty += step;
        }
        ty += step;
        this.say(g, this.secondsLeft(SECOND_LEFT_MEDIUM, SECONDS_LEFT_MEDIUM), f.x(), ty, p.dim());
    }

    /** The steps with a figure against each and one bar under them, as the newest installer shows them. */
    private void drawWorkSteps(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int running = this.flow.stepAt(this.ticksDone);
        int ty = f.y();
        for (int i = 0; i < this.flow.steps().size(); i++) {
            final InstallerFlow.Step line = this.flow.steps().get(i);
            final boolean done = i < running;
            Draw.text(g, font, InstallerFrames.clip(font, GameText.resolve(line.label()), f.w() - 40), f.x(), ty,
                    done || i == running ? p.text() : p.dim());
            if (done) {
                right(g, "100%", f.x() + f.w(), ty, p.dim());
            } else if (i == running) {
                right(g, this.flow.stepPermille(this.ticksDone) / 10 + "%", f.x() + f.w(), ty, p.accent());
            }
            ty += InstallerLayout.ROW;
        }
        ty += InstallerLayout.CARD_BAR_GAP;
        g.fill(f.x(), ty, f.x() + f.w(), ty + InstallerLayout.CARD_BAR_H, PAGE.get().cardTrack());
        g.fill(f.x(), ty, f.x() + f.w() * this.flow.permille(this.ticksDone) / 1000,
                ty + InstallerLayout.CARD_BAR_H, p.accent());
        /*
         * Two lines rather than one that runs off the card. The sentence is long, the card is not wide, and a
         * time that grows a digit made it longer still.
         */
        Draw.text(g, font, of(RESTARTS_WHEN_FINISHED), f.x(), ty + InstallerLayout.CARD_LINE1_DY, p.dim());
        Draw.text(g, font, this.secondsLeft(SECOND_LEFT_SENTENCE, SECONDS_LEFT_SENTENCE), f.x(),
                ty + InstallerLayout.CARD_LINE2_DY, p.dim());
    }

    /**
     * The checklist of Frames 7 and 10: a tick in green against each step done, the running one in the heading's ink
     * with its share done beside it, the rest greyed, and the warning that the machine restarts on its own.
     */
    private void drawWorkChecklist(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int running = this.flow.stepAt(this.ticksDone);
        int ty = f.y();
        for (int i = 0; i < this.flow.steps().size(); i++) {
            final InstallerFlow.Step line = this.flow.steps().get(i);
            final boolean done = i < running;
            final boolean now = i == running;
            String label = GameText.resolve(line.label());
            if (now) {
                label += "  " + this.flow.stepPermille(this.ticksDone) / 10 + "%";
            }
            if (done) {
                tick(g, f.x(), ty + 1, PAGE.get().stepDone());
            } else if (now) {
                for (int k = 0; k < 3; k++) {
                    g.fill(f.x() + 1 + k, ty + 1 + k, f.x() + 2 + k, ty + 6 - k, p.bright());
                }
            }
            Draw.text(g, font, InstallerFrames.clip(font, label, f.w() - InstallerLayout.CHECK_INDENT),
                    f.x() + InstallerLayout.CHECK_INDENT, ty, done ? PAGE.get().stepDone() : now ? p.bright()
                            : p.dim());
            ty += InstallerLayout.ROW;
        }
        ty += InstallerLayout.ROW / 2;
        // The one warning on the page is folded onto a second row where the panel is narrow, never cut short.
        String row = "";
        for (final String word : of(FRAME_RESTARTS_SEVERAL).split(" ")) {
            final String tried = row.isEmpty() ? word : row + " " + word;
            if (font.width(tried) > f.w() && !row.isEmpty()) {
                Draw.text(g, font, row, f.x(), ty, p.dim());
                ty += InstallerLayout.ROW;
                row = word;
            } else {
                row = tried;
            }
        }
        if (!row.isEmpty()) {
            Draw.text(g, font, row, f.x(), ty, p.dim());
        }
    }

    /** A tick five pixels wide, the mark against a step that is done. */
    private static void tick(final GuiGraphics g, final int x, final int y, final int colour) {
        g.fill(x, y + 2, x + 1, y + 4, colour);
        g.fill(x + 1, y + 3, x + 2, y + 5, colour);
        g.fill(x + 2, y + 2, x + 3, y + 4, colour);
        g.fill(x + 3, y + 1, x + 4, y + 3, colour);
        g.fill(x + 4, y, x + 5, y + 2, colour);
    }

    /** The graphical phase, whose frame has already listed the steps down its own side. */
    private void drawWorkBeside(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final InstallerFlow.Step step = this.flow.steps().get(this.flow.stepAt(this.ticksDone));
        Draw.text(g, font, InstallerFrames.clip(font, GameText.resolve(step.label()), f.w()), f.x(), f.y(), p.text());
        final InstallerFlow.Disk disk = this.flow.target();
        if (disk != null) {
            /*
             * Cut to the panel it is written in. A drive names itself at whatever length its maker chose,
             * and this line was drawn at full length whatever the room: on a long name it ran out past the
             * edge of the glass and off the monitor.
             */
            Draw.text(g, font, InstallerFrames.clip(font, of(INSTALLING_ON.with(disk.slot(), disk.label())), f.w()),
                    f.x(), f.y() + 12, p.dim());
        }
    }

    /** How long the whole installation still has, in the seconds every one of these counts in. */
    private String secondsLeft(final TextKey one, final TextKey many) {
        final int left = (this.flow.ticksTotal() - this.ticksDone + 19) / 20;
        return left <= 1 ? of(one) : of(many.with(left));
    }

    /**
     * The drive the system is being read from, by the name the firmware gave it, or the plain words for it.
     *
     * <p>Asked of the machine rather than assumed, because which drive it is is exactly what those installers
     * were telling the player: the one they must not open until this is over. A machine with a system in two drives
     * reads one of them.
     */
    private String mediumName() {
        final MediaVolume source = this.flow.source();
        if (this.state != null && source != null) {
            for (final FirmwareStatePayload.Entry entry : this.state.entries()) {
                if (entry.kind() == FirmwareStatePayload.KIND_MEDIA && entry.ref() == source.readerPos()
                        && entry.bay() == source.bay()) {
                    return of(THE_DRIVE.with(entry.device()));
                }
            }
        }
        return of(THE_INSTALLATION_MEDIUM);
    }

    private void drawDone(final GuiGraphics g, final InstallerFrames.Frame f) {
        final InstallerFrames.Paint p = f.paint();
        final int step = this.row();
        int ty = f.y();
        if (this.flow.style() == InstallerStyle.BSD_INSTALL) {
            final InstallerFlow.Disk disk = this.flow.target();
            this.say(g, of(BSD_DONE_LINE_1.with(this.flow.systemName(), disk == null ? "" : disk.label())),
                    f.x(), ty, p.bright());
            this.say(g, of(BSD_DONE_LINE_2), f.x(), ty + step, p.text());
            return;
        }
        if (this.flow.style().consoleSettings()) {
            final InstallerFlow.Disk disk = this.flow.target();
            this.say(g, of(SYSV_DONE_LINE_1.with(this.flow.systemName(), disk == null ? "" : disk.label())),
                    f.x(), ty, p.bright());
            ty += step * 2;
            this.say(g, of(SYSV_DONE_NAME.with(this.flow.computerName())), f.x(), ty, p.text());
            ty += step;
            this.say(g, of(SYSV_DONE_SPACE.with(size(this.flow.footprintMb()),
                    size(disk == null ? this.flow.footprintMb() : disk.sizeMb()))), f.x(), ty, p.text());
            if (disk != null && disk.hasSystem() && this.flow.eraseSlot() != disk.slot() && !this.isOn(disk)) {
                ty += step;
                this.say(g, of(SYSV_DONE_BOOT_ORDER.with(this.flow.systemName(), disk.holds())), f.x(), ty, p.text());
            }
            ty += step * 2;
            this.say(g, GameText.resolve(this.flow.style().hint(InstallerPage.DONE)), f.x(), ty, p.dim());
            return;
        }
        this.say(g, of(INSTALLED.with(this.flow.systemName())), f.x(), ty, p.bright());
        ty += step * 2;
        // A system that came over the network left nothing in a drive to take out.
        if (!this.flow.overNetwork()) {
            this.say(g, of(TAKE_OUT_FIRST), f.x(), ty, p.text());
            this.say(g, of(TAKE_OUT_SECOND), f.x(), ty + step, p.text());
            ty += step * 3;
        }
        this.say(g, of(RESTART_TO_START.with(this.flow.systemName())), f.x(), ty, p.accent());
    }

    /** The question before a partition is deleted or formatted, in the same dialog an erase asks in. */
    private void drawPartitionAsk(final GuiGraphics g, final int x, final int y) {
        final PartitionAsk ask = this.partitionAsk;
        // Frames XP's Setup asks on a page of its own.
        if (ask == null || this.flow.style() == InstallerStyle.FRAMES_XP) {
            this.askButtons = null;
            return;
        }
        final boolean deleting = ask.action() == InstallerActionPayload.ACTION_DELETE_PARTITION;
        if (InstallerFrames.asksInItsOwn(this.flow)) {
            g.fill(x, y, x + InstallerLayout.WIDTH, y + InstallerLayout.HEIGHT, PAGE.get().veil());
            this.askButtons = InstallerFrames.question(g, font, this.flow, x, y, InstallerLayout.WIDTH,
                    InstallerLayout.HEIGHT, List.of(of((deleting ? InstallerScreenTexts.DELETE_ASK
                            : InstallerScreenTexts.FORMAT_ASK).with(ask.number(), ask.diskIndex())),
                            of(InstallerScreenTexts.EVERY_FILE_ON_IT) + " " + of(CANNOT_UNDO)),
                    of(InstallerScreenTexts.ASK_OK), of(InstallerScreenTexts.FRAME_CANCEL));
            return;
        }
        final int bx = x + InstallerLayout.eraseDialogX();
        final int by = y + InstallerLayout.eraseDialogY();
        this.dialog(g, x, y, bx, by);
        final PageColours c = PAGE.get();
        Draw.text(g, font, of((deleting ? InstallerScreenTexts.DELETE_ASK : InstallerScreenTexts.FORMAT_ASK)
                .with(ask.number(), ask.diskIndex())), bx + InstallerLayout.ERASE_TEXT_X,
                by + InstallerLayout.ERASE_LINE1_DY, c.dialogInk());
        Draw.text(g, font, of(InstallerScreenTexts.EVERY_FILE_ON_IT), bx + InstallerLayout.ERASE_TEXT_X,
                by + InstallerLayout.ERASE_LINE2_DY, c.dialogInk());
        Draw.text(g, font, of(CANNOT_UNDO), bx + InstallerLayout.ERASE_TEXT_X, by + InstallerLayout.ERASE_LINE4_DY,
                c.dialogDim());
        final String ok = of(InstallerScreenTexts.ASK_OK);
        final String cancel = of(InstallerScreenTexts.FRAME_CANCEL);
        final int okW = font.width(ok) + ASK_BUTTON_PAD * 2;
        final int cancelW = font.width(cancel) + ASK_BUTTON_PAD * 2;
        final int cancelX = bx + InstallerLayout.ERASE_DIALOG_W - InstallerLayout.ERASE_TEXT_X - cancelW;
        final int okX = cancelX - ASK_BUTTON_GAP - okW;
        final int buttonY = by + InstallerLayout.ERASE_LINE5_DY - 2;
        this.askButton(g, okX, buttonY, okW, ok, c.alarm());
        this.askButton(g, cancelX, buttonY, cancelW, cancel, c.dialogDim());
        this.askButtons = new int[][]{{okX, buttonY, okW, ASK_BUTTON_H}, {cancelX, buttonY, cancelW, ASK_BUTTON_H}};
    }

    /* One of the question's buttons: its word on the dialog's paper, in a frame of {@code edge}. */
    private void askButton(final GuiGraphics g, final int x, final int y, final int w, final String word,
                           final int edge) {
        final PageColours c = PAGE.get();
        g.fill(x, y, x + w, y + 1, edge);
        g.fill(x, y + ASK_BUTTON_H - 1, x + w, y + ASK_BUTTON_H, edge);
        g.fill(x, y, x + 1, y + ASK_BUTTON_H, edge);
        g.fill(x + w - 1, y, x + w, y + ASK_BUTTON_H, edge);
        Draw.text(g, font, word, x + ASK_BUTTON_PAD, y + 2, c.dialogInk());
    }

    /* The veil over the page and the paper of a question, with its alarm along the top and its edge. */
    private void dialog(final GuiGraphics g, final int x, final int y, final int bx, final int by) {
        final int bw = InstallerLayout.ERASE_DIALOG_W;
        final int bh = InstallerLayout.ERASE_DIALOG_H;
        final PageColours c = PAGE.get();
        g.fill(x, y, x + InstallerLayout.WIDTH, y + InstallerLayout.HEIGHT, c.veil());
        g.fill(bx, by, bx + bw, by + bh, c.dialog());
        g.fill(bx, by, bx + bw, by + 1, c.alarm());
        g.fill(bx, by + bh - 1, bx + bw, by + bh, c.dialogEdge());
        g.fill(bx, by, bx + 1, by + bh, c.dialogEdge());
        g.fill(bx + bw - 1, by, bx + bw, by + bh, c.dialogEdge());
    }

    private void drawEraseAsk(final GuiGraphics g, final int x, final int y, final InstallerFrames.Frame f) {
        final InstallerFlow.Disk disk = this.flow.diskAt(this.erasePrompt);
        if (disk == null) {
            this.erasePrompt = InstallerFlow.NO_DISK;
            return;
        }
        final int bw = InstallerLayout.ERASE_DIALOG_W;
        final int bx = x + InstallerLayout.eraseDialogX();
        final int by = y + InstallerLayout.eraseDialogY();
        this.dialog(g, x, y, bx, by);
        final PageColours c = PAGE.get();
        // bsdinstall's last chance names every disk a ZFS mirror is about to take.
        final InstallerFlow.Disk mirror = this.flow.page() == InstallerPage.POOL
                ? this.flow.diskAt(this.flow.placement().mirrorSlot()) : null;
        final String named = mirror == null ? disk.label() : disk.label() + " " + mirror.label();
        final String ask = this.flow.style() == InstallerStyle.BSD_INSTALL
                ? of(ERASE_ASK_NAMED.with(named)) : of(ERASE_ASK.with(disk.slot()));
        Draw.text(g, font, ask, bx + InstallerLayout.ERASE_TEXT_X,
                by + InstallerLayout.ERASE_LINE1_DY, c.dialogInk());
        Draw.text(g, font, of(disk.hasSystem() ? AND_EVERY_FILE.with(disk.holds()) : EVERY_FILE.text()),
                bx + InstallerLayout.ERASE_TEXT_X, by + InstallerLayout.ERASE_LINE2_DY, c.dialogInk());
        Draw.text(g, font, of(WILL_BE_DELETED.with(
                InstallerFrames.clip(font, disk.label(), bw - 2 * InstallerLayout.ERASE_TEXT_X))),
                bx + InstallerLayout.ERASE_TEXT_X, by + InstallerLayout.ERASE_LINE3_DY, c.dialogInk());
        Draw.text(g, font, of(CANNOT_UNDO), bx + InstallerLayout.ERASE_TEXT_X, by + InstallerLayout.ERASE_LINE4_DY,
                c.dialogDim());
        Draw.text(g, font, of(ERASE_KEYS), bx + InstallerLayout.ERASE_TEXT_X, by + InstallerLayout.ERASE_LINE5_DY,
                c.alarm());
    }

    /**
     * What the pages draw inside their frame: the wash over a hovered choice, the rule under the disk table's
     * heads, the name field and its ink, the trough of a sunken bar and the track of a flat one, and the question
     * before a disk is erased (the veil behind it, its paper, the alarm along its top and on its keys, its edge,
     * its words and its quieter line), and the green of a step ticked off in a checklist.
     */
    private record PageColours(int hoverWash, int columnRule, int field, int fieldInk, int barTrough, int cardTrack,
                               int veil, int dialog, int alarm, int dialogEdge, int dialogInk, int dialogDim,
                               int stepDone) {
    }

    private void right(final GuiGraphics g, final String text, final int rightEdge, final int y, final int colour) {
        Draw.text(g, font, text, rightEdge - font.width(text), y, colour);
    }

    private static boolean hit(final int[] rect, final double mouseX, final double mouseY) {
        return rect != null && mouseX >= rect[0] && mouseX < rect[0] + rect[2]
                && mouseY >= rect[1] && mouseY < rect[1] + rect[3];
    }

    /** The system on a disk, or the plain words for one that carries none. */
    private static String holds(final InstallerFlow.Disk disk) {
        return disk.hasSystem() ? disk.holds() : of(NO_SYSTEM);
    }

    /** Megabytes as a drive's label writes them, on every page of an installer alike. */
    private static String size(final int mb) {
        return DiskSpec.sizeLabel(mb);
    }
}
