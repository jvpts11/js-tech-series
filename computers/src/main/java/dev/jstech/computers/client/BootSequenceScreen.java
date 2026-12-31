/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import static dev.jstech.computers.client.FirmwareScreenTexts.CORE_COUNT_MANY;
import static dev.jstech.computers.client.FirmwareScreenTexts.CORE_COUNT_ONE;
import static dev.jstech.computers.client.FirmwareScreenTexts.DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.DISK_BOOT_FAILURE;
import static dev.jstech.computers.client.FirmwareScreenTexts.DISK_NAMED;
import static dev.jstech.computers.client.FirmwareScreenTexts.ENTERING_SETUP_NOW;
import static dev.jstech.computers.client.FirmwareScreenTexts.ENTRY;
import static dev.jstech.computers.client.FirmwareScreenTexts.INSERT_MEDIA;
import static dev.jstech.computers.client.FirmwareScreenTexts.KEY_BOOT_MENU;
import static dev.jstech.computers.client.FirmwareScreenTexts.KEY_SETUP;
import static dev.jstech.computers.client.FirmwareScreenTexts.NON_SYSTEM_DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.NOTHING_ATTACHED;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_BOOTABLE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_BOOTABLE_FOUND;
import static dev.jstech.computers.client.FirmwareScreenTexts.PRESS_ANY_KEY_SETUP;
import static dev.jstech.computers.client.FirmwareScreenTexts.REPAIR;
import static dev.jstech.computers.client.FirmwareScreenTexts.REPLACE_DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.SUMMARY;
import static dev.jstech.computers.client.FirmwareScreenTexts.THE_MEDIUM;
import static dev.jstech.computers.client.FirmwareScreenTexts.of;

import com.mojang.blaze3d.platform.InputConstants;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.firmware.IdleLink;
import dev.jstech.computers.client.firmware.Setup;
import dev.jstech.computers.client.firmware.SetupCanvas;
import dev.jstech.computers.client.firmware.SetupFaces;
import dev.jstech.computers.client.firmware.StartupSecurityFace;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.gui.layout.BootSequenceLayout;
import dev.jstech.computers.gui.layout.QuinceStartLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.client.os.QuinceRecovery;
import dev.jstech.computers.operation.payload.PostCompletePayload;
import dev.jstech.computers.operation.payload.firmware.RecoveryAnswerPayload;
import dev.jstech.computers.operation.payload.firmware.RecoveryPayload;
import dev.jstech.computers.operation.payload.RequestFirmwareStatePayload;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.os.QuincePost;
import dev.jstech.computers.os.QuinceStart;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The power-on self-test: what the monitor shows between switching the computer on (or a reboot) and the
 * boot target opening.
 *
 * <p>This holds the machine's place in its own self-test and the keys a player can press during one; what is
 * drawn belongs elsewhere. The wall of text the first two ages printed is {@link PostWall}, the one-time boot
 * menu in each firmware's own shape is {@link FirmwareBootMenus}, and the modern machines' picture is here
 * because it is a picture and not a page.
 *
 * <p>DEL at any point enters the firmware setup instead. When the sequence ends the client reports
 * {@link PostCompletePayload} and the server swaps this screen for whatever boots.
 */
@PaletteHolder
public final class BootSequenceScreen extends AbstractComputerScreen<MonitorSessionMenu> {

    private static final int W = MonitorGlass.WIDTH;
    private static final int H = MonitorGlass.HEIGHT;

    /** How long a self-test is drawn for when the machine did not say, which only a stale packet leaves. */
    private static final int FALLBACK_TICKS = 70;
    /** How often a machine that has not said what it is made of is asked again. */
    private static final int ASK_AGAIN_TICKS = 10;

    /*
     * The self-test in each firmware's look: {@code jsc:firmware/post_cli} (written in greys the Vintage tube's
     * phosphor lights), {@code jsc:firmware/post_bios} and {@code jsc:firmware/post_uefi}. A Legacy machine posts on
     * black with the maker's badge, the way the boards of that time did; only its setup was ever blue.
     */
    private static final Palette<Post> POST_CLI = Palettes.declare(JsComputers.MODID, "firmware/post_cli",
            new Post(0xFF000000, 0xFFB8B8B8, 0xFF707070, 0xFFE8E8E8, 0xFFA8B2C6, 0xFF2A2D3E, 0xFF2A2D3E,
                    0xFF3A4060, 0xFFF0B23A));
    private static final Palette<Post> POST_BIOS = Palettes.declare(JsComputers.MODID, "firmware/post_bios",
            new Post(0xFF000000, 0xFFBDBDBD, 0xFF8A8A8A, 0xFFFFFFFF, 0xFFA8B2C6, 0xFF2A2D3E, 0xFF2A2D3E,
                    0xFF3A4060, 0xFFF0B23A));
    private static final Palette<Post> POST_UEFI = Palettes.declare(JsComputers.MODID, "firmware/post_uefi",
            new Post(0xFF10121C, 0xFFE6ECF6, 0xFF8090A8, 0xFF5FA8D3, 0xFFA8B2C6, 0xFF2A2D3E, 0xFF2A2D3E,
                    0xFF3A4060, 0xFFF0B23A));

    /** The self-test the machine last reported, kept until the session that shows it is built. */
    @Nullable
    private static Testing pending;
    /** What a screen being built to draw a monitor's face shows, with the parts it lists, taken at once. */
    @Nullable
    private static Testing forFace;
    @Nullable
    private static FirmwareStatePayload forFaceState;

    private final IHostAddress computerPos;
    private final IHostAddress monitorPos;
    private final FirmwareKind kind;
    private final String machineName;

    /** What the machine found wrong with the system on its disk, in that system's words; empty when nothing. */
    private final String complaint;
    /** What the machine said was left of its self-test when this screen opened. */
    private final int postTicks;

    /** Whether the machine is standing at the end of a self-test that refused to go on. */
    private final boolean halted;
    /** What a machine of Quince's puts on the glass instead: its start, its start-up choices, its Sad Quince. */
    private final QuincePost quince;
    /** The id of the system found damaged, for the one that says so on a page of its own; empty for none. */
    private final String damaged;
    /* The setup of a maker's own firmware, only looked at here: its self-test is that same screen coming up. */
    @Nullable
    private final Setup maker;
    private final SetupCanvas canvas = new SetupCanvas();

    private static BootSequenceScreen active;

    private FirmwareStatePayload state;
    private int ticks;
    private boolean completed;
    private boolean setupRequested;
    /** Whether F12 opened the one-time boot menu over the self-test. */
    private boolean bootMenu;
    /** Whether F12 was pressed before the machine had said what it can boot, so the menu opens once it does. */
    private boolean menuWanted;
    /** Which entry the menu is on. */
    private int menuAt;
    /** Whether quinceOS's recovery is up, which the Quince chip's start-up options open. */
    private boolean recovery;
    /** The choice picked in the recovery. */
    private int recoveryAt;
    /** What the recovery says under its choices: that First Aid works, or why a choice did not go on. */
    private String recoveryNote = "";

    public BootSequenceScreen(final MonitorSessionMenu session, final Inventory inventory,
                              final Component title) {
        super(session, inventory, title);
        this.imageWidth = W;
        this.imageHeight = H;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
        this.computerPos = session.hostAddress();
        this.monitorPos = session.screenAddress();
        final Testing testing = forFace != null ? forFace : pending != null ? pending
                : new Testing(FirmwareKind.forEra(HardwareEra.STANDARD), "", FALLBACK_TICKS, false, "",
                        QuincePost.NONE, "");
        // A face is handed the parts the machine reads, since it asks the machine nothing itself.
        this.state = forFace != null ? forFaceState : null;
        forFace = null;
        forFaceState = null;
        this.kind = testing.kind();
        this.machineName = testing.machineName();
        this.complaint = testing.complaint();
        this.halted = testing.halted();
        this.quince = testing.quince();
        this.damaged = testing.damaged();
        this.maker = this.quince.otherHouse()
                ? new Setup(SetupFaces.of(this.quince.house(), bezelEra()), bezelEra(), new IdleLink()) : null;
        if (this.maker != null && this.state != null) {
            this.maker.accept(this.state);
        }
        this.postTicks = testing.remainingTicks() > 0 ? testing.remainingTicks() : FALLBACK_TICKS;
        /*
         * A machine standing at a self-test that found nothing to boot opens at the end of that test rather
         * than playing one through: the test is over, and what is on the glass is the failure it ended on.
         */
        if (testing.halted()) {
            this.ticks = this.postTicks;
            this.completed = true;
        }
    }

    /** The self-test the machine is in, said before the session that shows it is opened. */
    public static void expect(final FirmwareKind kind, final String machineName, final int remainingTicks,
                              final boolean halted, final String complaint, final QuincePost quince,
                              final String damaged) {
        pending = new Testing(kind, machineName, remainingTicks, halted, complaint, quince, damaged);
    }

    /** The same, for the next screen built to draw a monitor's face, with the parts the machine reads. */
    public static void faceWith(final FirmwareKind kind, final String machineName, final int remainingTicks,
                                final boolean halted, final String complaint, final QuincePost quince,
                                final String damaged, @Nullable final FirmwareStatePayload state) {
        forFace = new Testing(kind, machineName, remainingTicks, halted, complaint, quince, damaged);
        forFaceState = state;
    }

    /**
     * One machine testing itself: which firmware it wears, what it is called, where it has got to, what it found
     * wrong with the system on its disk, if the disk had one at all, what a machine of Quince's shows instead, and
     * which system the fault is with.
     */
    private record Testing(FirmwareKind kind, String machineName, int remainingTicks, boolean halted,
                           String complaint, QuincePost quince, String damaged) {
    }

    /** The machine's own generation, so the bezel is the monitor that machine would really have. */
    @Override
    @Nullable
    protected Era screenEra() {
        return this.getMenu().hardwareEra();
    }

    /** The same, never null, for the wording a firmware of that age would really have put up. */
    private Era bezelEra() {
        final Era era = this.screenEra();
        return era == null ? HardwareEra.STANDARD : era;
    }

    @Override
    protected void init() {
        super.init();
        if (!onFace()) {
            active = this;
        }
        send(new RequestFirmwareStatePayload(computerPos));
    }

    @Override
    public void removed() {
        if (active == this) {
            active = null;
        }
        super.removed();
    }

    /** Routes the server's hardware state to the running POST, which lists it as detected devices. */
    public static void accept(final FirmwareStatePayload payload) {
        if (active != null && active.computerPos.equals(payload.hostPos())) {
            active.state = payload;
            if (active.maker != null) {
                active.maker.accept(payload);
            }
        }
    }

    /** What the recovery of the machine in front answers a choice made in it. */
    public static void accept(final RecoveryAnswerPayload payload) {
        if (active != null && active.computerPos.equals(payload.host())) {
            active.recoveryNote = of(payload.words());
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        ticks++;
        openRecoveryWhenEmpty();
        if (state == null && ticks % ASK_AGAIN_TICKS == 0) {
            // A machine that has not said yet what it is made of is asked again: its boot menu lists nothing before.
            send(new RequestFirmwareStatePayload(computerPos));
        }
        if (menuWanted && !bootMenu && !setupRequested && knowsWhatToBoot()) {
            openBootMenu();
        }
        /*
         * The machine is the one that ends its self-test and puts whoever is watching in front of what boots,
         * so this waits rather than reporting. All the screen owes is a way out if nothing ever comes: a
         * machine switched off mid-test leaves this here with nothing else to show.
         */
        if (!completed && ticks >= postTicks) {
            completed = true;
        }
        /*
         * This never sees itself out. It used to, as a way out if the machine never swapped the screen, and that
         * became the reason the machine could not: the session a player holds is how the machine knows who is
         * watching, so closing it is leaving, and leaving guarantees that nothing comes. A self-test ends by the
         * machine handing over, a failed one waits for a key, and a machine switched off mid-test is left on the
         * glass until somebody presses Escape, which is the way out of every other screen here.
         */
    }

    @Override
    public boolean keyPressed(final int keyCode, final int scanCode, final int modifiers) {
        /*
         * A machine of Quince's at its Sad Quince waits for its power, and at its start-up choices for a choice: every
         * key but Escape belongs to the glass, so a letter typed at Open Firmware is never the key that shuts a window.
         */
        if (quince.fault() || choosing()) {
            if (keyCode == InputConstants.KEY_ESCAPE) {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
            if (choosing()) {
                if (recovery) {
                    recoveryKey(keyCode);
                } else {
                    chooserKey(keyCode);
                }
            }
            return true;
        }
        if (bootMenu) {
            return bootMenuKey(keyCode);
        }
        if (quince.house().own() && quince.start() != QuinceStart.CHIP) {
            return makerKey(keyCode) || super.keyPressed(keyCode, scanCode, modifiers);
        }
        if (keyCode == InputConstants.KEY_F12 && !setupRequested && (state == null || knowsWhatToBoot())) {
            if (state == null) {
                // Pressed before the machine has said what it can boot: the menu opens as soon as it does.
                menuWanted = true;
            } else {
                openBootMenu();
            }
            return true;
        }
        /*
         * A self-test that ended with nothing to boot waits here, as a machine does. Any key asks the machine
         * to go on, which with nothing on any disk means its setup.
         */
        if (completed && !setupRequested && bootingFrom().isEmpty()) {
            setupRequested = true;
            send(new PostCompletePayload(computerPos, monitorPos, false));
            return true;
        }
        if (keyCode == InputConstants.KEY_DELETE && !completed && !setupRequested) {
            setupRequested = true;
            send(new PostCompletePayload(computerPos, monitorPos, true));
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    /*
     * A key during the self-test of a maker's firmware: any of them stops the machine at its setup, but on one of
     * Quince's, whose picture says nothing of keys, the two that ask for a setup elsewhere. The Russet 128K has none.
     */
    private boolean makerKey(final int keyCode) {
        if (keyCode == InputConstants.KEY_ESCAPE) {
            return false;
        }
        final boolean asks = !quince.quince() || completed || keyCode == InputConstants.KEY_DELETE
                || keyCode == InputConstants.KEY_F12;
        if (asks && !setupRequested && quince.house().hasSetup()) {
            setupRequested = true;
            send(new PostCompletePayload(computerPos, monitorPos, true));
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Whether the one-time boot menu F12 opens is up over the self-test. */
    public boolean bootMenuOpen() {
        return bootMenu;
    }

    /** Whether the machine has said what it can boot from, which F12's menu lists: until then F12 has nothing. */
    public boolean knowsWhatToBoot() {
        return !bootable().isEmpty();
    }

    // Render

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = this.leftPos;
        final int y = this.topPos;
        MonitorFrame.renderBody(g, x, y, W, H, screenEra(), font, screenAddress());
        if (quince.quince()) {
            renderQuince(g, x, y);
            return;
        }
        if (maker != null) {
            canvas.frame(g, font, x, y, mouseX, mouseY, maker.face().scale(),
                    () -> maker.face().paintStart(canvas, maker, Math.min(ticks, postTicks), postTicks));
            return;
        }

        /*
         * A Legacy machine posts on black with the maker's badge, the way the boards of that time did; the
         * setup it opens with DEL is the blue one. The two are different screens and only setup was ever blue.
         */
        final Post look = post();
        final int bg = look.ground();
        /*
         * The Vintage machine's palette is written in greys, and the monitor's tube lights them: green on a green
         * tube, amber on an amber one, the nearest of sixteen on a colour one of its time.
         */
        final int text = look.text();
        final int dim = look.dim();
        final int accent = look.accent();
        g.fill(x, y, x + W, y + H, bg);

        if (this.halted && ChromoRecoveryPage.draws(this.damaged)) {
            // ChromoOS says it on a page of its own; F12's menu still opens over it.
            ChromoRecoveryPage.draw(g, font, x, y, this.complaint, machineTitle());
            if (bootMenu) {
                FirmwareBootMenus.draw(g, font, kind, bootable(), menuAt, x, y, W, H, text, dim, accent);
            }
            return;
        }
        if (kind == FirmwareKind.UEFI) {
            renderUefi(g, x, y, text, dim, accent);
        } else {
            PostWall.draw(g, font, kind, bezelEra(), state, machineName, bootingFrom(), noBootLines(),
                    x, y, W, ticks, completed, text, dim, accent);
            PostWall.hint(g, font, kind, x, y, H, ticks, setupRequested, dim, accent);
        }
        if (kind == FirmwareKind.BLUE_BIOS) {
            /*
             * The badge the boards of that age wore in the corner of their self-test: a framed block, printed
             * on the board and put on the glass, rather than the house's name set in the machine's own font.
             */
            SplashLogos.badge(g, x + W - PostWall.MARGIN, y + 8);
        }
        if (bootMenu) {
            FirmwareBootMenus.draw(g, font, kind, bootable(), menuAt, x, y, W, H, text, dim, accent);
        }
    }

    private void openBootMenu() {
        menuWanted = false;
        bootMenu = true;
        menuAt = 0;
        // The machine is told, so its self-test waits at its end for the choice instead of booting past it.
        send(FirmwareActionPayload.of(computerPos, monitorPos, FirmwareActionPayload.ACTION_HOLD_POST, 0L, -1));
    }

    /** Everything this machine could boot right now, in the order the firmware found it. */
    private List<FirmwareBootMenus.Choice> bootable() {
        if (state == null) {
            return List.of();
        }
        final List<FirmwareBootMenus.Choice> out = new ArrayList<>();
        int slot = 0;
        for (final FirmwareStatePayload.Entry entry : state.entries()) {
            final int here = entry.kind() == FirmwareStatePayload.KIND_DISK ? slot++ : -1;
            if (entry.bootable()) {
                out.add(new FirmwareBootMenus.Choice(entry, here));
            }
        }
        return out;
    }

    /** Up and down walk the menu, Enter boots what is on, and anything else puts the menu away. */
    private boolean bootMenuKey(final int keyCode) {
        final List<FirmwareBootMenus.Choice> choices = bootable();
        if (choices.isEmpty()) {
            putMenuAway();
            return true;
        }
        switch (keyCode) {
            case InputConstants.KEY_UP -> menuAt = (menuAt - 1 + choices.size()) % choices.size();
            case InputConstants.KEY_DOWN -> menuAt = (menuAt + 1) % choices.size();
            case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> {
                final FirmwareBootMenus.Choice chosen = choices.get(Math.min(menuAt, choices.size() - 1));
                bootMenu = false;
                setupRequested = true;
                bootOnce(chosen);
            }
            default -> putMenuAway();
        }
        return true;
    }

    /* The one-time menu put away with no choice: the self-test it held ends into the saved order, as it would have. */
    private void putMenuAway() {
        bootMenu = false;
        send(FirmwareActionPayload.of(computerPos, monitorPos, FirmwareActionPayload.ACTION_RELEASE_POST, 0L, -1));
    }

    /*
     * Boots what was chosen once: a disk this time with the saved order left where it is, a medium the way it boots
     * from the setup, since booting one is already a thing that happens once.
     */
    private void bootOnce(final FirmwareBootMenus.Choice chosen) {
        send(chosen.slot() >= 0
                ? new FirmwareActionPayload(computerPos, monitorPos, FirmwareActionPayload.ACTION_BOOT_ONCE,
                        chosen.slot(), chosen.entry().partition(), chosen.entry().osId())
                : FirmwareActionPayload.onMedium(computerPos, monitorPos, FirmwareActionPayload.ACTION_BOOT_MEDIA,
                        chosen.entry(), -1));
    }

    /*
     * Whether a machine with the Quince chip has its start-up options on the glass: a power-on while sneaking opened
     * them, or F12 did, until one of them is made. On the Quinces before it the choices are the setup itself.
     */
    private boolean choosing() {
        return quince.start() == QuinceStart.CHIP && !quince.fault() && !setupRequested
                && (quince.choices() || bootMenu);
    }

    /* The volumes a start-up chooser offers: what the machine could boot, as many as its row holds with the gear. */
    private List<FirmwareBootMenus.Choice> chooserVolumes() {
        final List<FirmwareBootMenus.Choice> all = bootable();
        return all.subList(0, Math.min(all.size(), QuinceStartLayout.MOST_VOLUMES - 1));
    }

    /* Left and right walk the chooser, Enter starts the volume picked; the Startup Options' gear opens the setup. */
    private void chooserKey(final int keyCode) {
        final List<FirmwareBootMenus.Choice> volumes = chooserVolumes();
        final int count = volumes.size() + 1;
        // A volume taken out while the chooser is open shortens its row, so the pick is kept on it.
        menuAt = Math.min(menuAt, count - 1);
        switch (keyCode) {
            case InputConstants.KEY_LEFT, InputConstants.KEY_UP -> menuAt = Math.floorMod(menuAt - 1, count);
            case InputConstants.KEY_RIGHT, InputConstants.KEY_DOWN -> menuAt = Math.floorMod(menuAt + 1, count);
            case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> {
                if (menuAt >= volumes.size()) {
                    // The Quince chip's Options gear opens quinceOS's recovery, from which the setup is one choice.
                    recovery = true;
                    recoveryAt = 0;
                    return;
                }
                setupRequested = true;
                bootMenu = false;
                bootOnce(volumes.get(menuAt));
            }
            default -> {
            }
        }
    }

    /* A Quince of today with nothing to start opens its recovery, which can bring a system from the network. */
    private void openRecoveryWhenEmpty() {
        if (quince.start() == QuinceStart.CHIP && !quince.fault() && completed && state != null && !setupRequested
                && !recovery && complaint.isEmpty() && bootingFrom().isEmpty()) {
            bootMenu = true;
            recovery = true;
            recoveryAt = QuinceRecovery.REINSTALL;
        }
    }

    /* quinceOS's recovery: up and down pick, Return goes on with the choice picked, Escape is the screen's. */
    private void recoveryKey(final int keyCode) {
        switch (keyCode) {
            case InputConstants.KEY_UP -> recoveryAt = Math.floorMod(recoveryAt - 1, QuinceRecovery.CHOICES);
            case InputConstants.KEY_DOWN -> recoveryAt = Math.floorMod(recoveryAt + 1, QuinceRecovery.CHOICES);
            case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> recoveryGo();
            default -> {
            }
        }
    }

    /*
     * Goes on with the choice picked: Startup Disk and Startup Security Utility are the firmware's setup, where the
     * disk the machine starts from is chosen and how strictly it starts; Reinstall puts a fresh copy of quinceOS on its
     * disk from the network; Disk Utility runs First Aid on it.
     */
    private void recoveryGo() {
        switch (recoveryAt) {
            case QuinceRecovery.STARTUP_DISK, QuinceRecovery.SECURITY -> {
                StartupSecurityFace.openNextOn(recoveryAt == QuinceRecovery.SECURITY);
                setupRequested = true;
                recovery = false;
                send(new PostCompletePayload(computerPos, monitorPos, true));
            }
            case QuinceRecovery.REINSTALL -> send(new RecoveryPayload(computerPos, monitorPos,
                    RecoveryPayload.REINSTALL));
            default -> {
                recoveryNote = of(QuinceRecovery.CHECKING);
                send(new RecoveryPayload(computerPos, monitorPos, RecoveryPayload.FIRST_AID));
            }
        }
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (recovery && choosing()) {
            final double gx = mouseX - leftPos;
            final double gy = mouseY - topPos;
            final int at = QuinceRecovery.choiceAt(gx, gy);
            if (at >= 0) {
                recoveryAt = at;
                return true;
            }
            final int[] go = QuinceRecovery.continueButton(font);
            if (gx >= go[0] && gx < go[0] + go[2] && gy >= go[1] && gy < go[1] + go[3]) {
                recoveryGo();
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /*
     * A machine of Quince's draws its firmware's own pictures: the Sad Quince at a fault, its start-up options while
     * they are open, a disk that asks or the words under its start picture when it has nothing to boot, and else its
     * start picture.
     */
    private void renderQuince(final GuiGraphics g, final int x, final int y) {
        final QuinceStart start = quince.start();
        // A monitor's face, which no tick reaches, opens it as the screen does.
        openRecoveryWhenEmpty();
        if (quince.fault()) {
            QuinceFirmwarePages.sad(g, font, x, y, start, bezelEra(), complaint);
        } else if (choosing() && recovery) {
            g.pose().pushPose();
            g.pose().translate(x, y, 0.0F);
            QuinceRecovery.draw(g, font, W, H, recoveryAt, recoveryNote);
            g.pose().popPose();
        } else if (choosing()) {
            final List<String> names = new ArrayList<>();
            for (final FirmwareBootMenus.Choice volume : chooserVolumes()) {
                names.add(of(volume.entry().label()));
            }
            names.add(QuinceFirmwareTexts.of(QuinceFirmwareTexts.OPTIONS));
            QuinceFirmwarePages.chooser(g, font, x, y, names, Math.min(menuAt, names.size() - 1));
        } else if (completed && bootingFrom().isEmpty()) {
            if (start == QuinceStart.ROM) {
                QuinceFirmwarePages.asking(g, x, y, ticks);
            } else if (complaint.isEmpty() && start != QuinceStart.CHIP) {
                QuinceFirmwarePages.askingFolder(g, x, y, start, bezelEra(), ticks);
            } else {
                QuinceFirmwarePages.noBoot(g, font, x, y, start, bezelEra(), noBootLines());
            }
        } else {
            QuinceFirmwarePages.start(g, x, y, start, bezelEra(), ticks, postTicks);
        }
    }

    /**
     * What the machine is about to boot, worded as the firmware would say it ("Disk 0: Frames XP"), or nothing
     * when no disk carries a system and no medium in a drive can boot.
     */
    private String bootingFrom() {
        /*
         * A machine standing at a failed self-test is booting from nothing, whatever the firmware made of the
         * drives. The disk it would reach for is the very disk it has just refused: a system whose loader is
         * gone is still a system as far as the firmware's list is concerned, so the list says bootable and
         * the machine says no. Saying "booting from" it here is the machine contradicting itself, and what a
         * player saw was a self-test that announced a boot and then sat there for ever.
         */
        if (this.halted) {
            return "";
        }
        if (state == null) {
            return "";
        }
        FirmwareStatePayload.Entry chosen = null;
        int slot = 0;
        int chosenSlot = 0;
        for (final FirmwareStatePayload.Entry entry : state.entries()) {
            final int here = entry.kind() == FirmwareStatePayload.KIND_DISK ? slot++ : -1;
            if (!entry.bootable()) {
                continue;
            }
            final boolean preferred = here >= 0 && here == state.bootSlot();
            if (chosen == null || preferred) {
                chosen = entry;
                chosenSlot = here;
            }
            if (preferred) {
                break;
            }
        }
        if (chosen == null) {
            return "";
        }
        return of(ENTRY.with(chosenSlot >= 0 ? DISK.with(chosenSlot) : THE_MEDIUM.text(), chosen.label()));
    }

    /**
     * How this machine says it will not start.
     *
     * <p>A disk with a system on it whose loader has been deleted is not a disk with nothing on it: the
     * firmware found a system and handed over, and what failed was the system. So the system's own words are
     * what goes on the glass, with the way back underneath, and the firmware only speaks when there was
     * really nothing to find.
     */
    private List<String> noBootLines() {
        if (!this.complaint.isEmpty()) {
            return List.of(this.complaint, of(REPAIR));
        }
        return switch (kind) {
            case CLI_BIOS -> List.of(of(NON_SYSTEM_DISK), of(REPLACE_DISK));
            case BLUE_BIOS -> List.of(of(DISK_BOOT_FAILURE));
            case UEFI -> List.of(of(NO_BOOTABLE_FOUND), of(PRESS_ANY_KEY_SETUP));
        };
    }

    /** What the machine is called: the name its owner gave it, else the kind of machine it is. */
    private String machineTitle() {
        final String named = state == null ? "" : of(state.machine().name());
        return named.isEmpty() ? machineName : named;
    }

    /** The machine on one line, the way a modern firmware sums a computer up while it comes awake. */
    private String buildSummary() {
        if (state == null || !state.machine().hasCpu()) {
            return "";
        }
        final FirmwareStatePayload.Machine m = state.machine();
        final String memory = m.ramMb() >= 1024 ? m.ramMb() / 1024 + " GB" : m.ramMb() + " MB";
        return of(SUMMARY.with(m.cpuName(), (m.cores() == 1 ? CORE_COUNT_ONE : CORE_COUNT_MANY).with(m.cores()),
                memory, m.cpuArch()));
    }

    /**
     * The modern machines hide the wall of text: the maker's mark, the machine's own name, a bar under it,
     * and along the foot what it is made of on one side and the two keys on the other.
     */
    private void renderUefi(final GuiGraphics g, final int x, final int y, final int text, final int dim,
                            final int accent) {
        /*
         * The mark is a picture rather than the house's name set in the game's font: it is a lockup with its
         * own lettering, and writing the words out in one size was the thing that made this screen read as a
         * placeholder. No screen inside the fiction names the mod, and the machine in front of the player is
         * the one it names.
         */
        if (completed && bootingFrom().isEmpty()) {
            /*
             * With nothing to boot the self-test is over and the mark, the name and the bar have nothing left to say,
             * so they go: under the dialog they would peek out round a short one and hide under a tall one.
             */
            renderUefiNoBoot(g, x, y, text, dim);
            return;
        }
        final int cx = x + W / 2;
        SplashLogos.draw(g, SplashLogos.JSC, cx, y + H / 2 + BootSequenceLayout.LOGO_CENTER_DY);
        wallCentered(g, machineTitle(), cx, y + H / 2 + BootSequenceLayout.TITLE_CENTER_DY, post().subtitle());
        final int barW = BootSequenceLayout.BAR_W;
        final int bx = x + BootSequenceLayout.barX();
        final int by = y + BootSequenceLayout.barY();
        g.fill(bx, by, bx + barW, by + BootSequenceLayout.BAR_H, post().track());
        // In a long, as a screen left open for days counts past what an int times the bar holds.
        final int fill = (int) Math.min(barW, (long) barW * ticks / postTicks);
        g.fill(bx, by, bx + fill, by + BootSequenceLayout.BAR_H, accent);
        final List<PostWarnings.Warning> warnings = state == null ? List.of() : PostWarnings.of(state);
        if (!warnings.isEmpty()) {
            renderUefiWarning(g, x, y, warnings.getFirst(), text, dim);
        }
        /*
         * Along the foot: what the machine is made of where a board of this age prints it, and the two keys
         * at the other end, blinking as they do until one of them is pressed.
         */
        final int fy = y + BootSequenceLayout.footerY();
        wall(g, buildSummary(), x + BootSequenceLayout.FOOTER_X, fy, dim);
        if (setupRequested) {
            wallRight(g, of(ENTERING_SETUP_NOW), x + W - BootSequenceLayout.FOOTER_X, fy, accent);
        } else if ((ticks / 10) % 2 == 0) {
            // The boot menu is offered once there is something to choose in it.
            final boolean menu = knowsWhatToBoot();
            final String setup = of(KEY_SETUP);
            final String bootMenu = of(KEY_BOOT_MENU);
            int tx = x + W - BootSequenceLayout.FOOTER_X - wallWidth("DEL" + setup + (menu ? "F12" + bootMenu : ""));
            tx = PostWall.run(g, font, "DEL", tx, fy, text);
            tx = PostWall.run(g, font, setup, tx, fy, dim);
            if (menu) {
                tx = PostWall.run(g, font, "F12", tx, fy, text);
                PostWall.run(g, font, bootMenu, tx, fy, dim);
            }
        }
    }

    /**
     * A modern machine with nothing to boot says so in a dialog that names every device and what is on it.
     *
     * <p>Two lines saying no device was found tell a player that something is wrong and nothing about what:
     * the disks are there, they are simply empty, and the one thing worth knowing is which of them is.
     */
    private void renderUefiNoBoot(final GuiGraphics g, final int x, final int y, final int text, final int dim) {
        final List<FirmwareStatePayload.Entry> entries = state == null ? List.of() : state.entries();
        final int listed = Math.min(entries.size(), PostWall.MOST_DRIVES);
        final int boxW = BootSequenceLayout.NO_BOOT_BOX_W;
        // What to do now, broken to the box's width: on one row it ran out past the box's edge.
        final List<String> media = wallWrap(of(INSERT_MEDIA), boxW - 2 * BootSequenceLayout.NO_BOOT_LIST_X);
        final int boxH = BootSequenceLayout.noBootBoxH(listed, media.size());
        final int bx = x + BootSequenceLayout.noBootBoxX();
        final int by = y + BootSequenceLayout.noBootBoxY(boxH);
        final Post look = post();
        g.fill(bx, by, bx + boxW, by + boxH, look.box());
        g.fill(bx, by, bx + boxW, by + BootSequenceLayout.NO_BOOT_HEADER_STRIP_H, look.boxHead());
        g.fill(bx, by, bx + 2, by + BootSequenceLayout.NO_BOOT_HEADER_STRIP_H, look.alarm());
        /*
         * What is wrong, when the machine knows: "no bootable device" is true of an empty computer and a lie
         * about a wrecked one, whose device is right there and whose system will not start. A player who
         * deleted a file needs to be told which file, not that their disk has gone.
         */
        wall(g, this.complaint.isEmpty() ? of(NO_BOOTABLE) : this.complaint,
                bx + BootSequenceLayout.NO_BOOT_COMPLAINT_X, by + BootSequenceLayout.NO_BOOT_COMPLAINT_DY,
                look.alarm());
        int ly = by + BootSequenceLayout.NO_BOOT_LIST_TOP;
        if (entries.isEmpty()) {
            wall(g, of(NOTHING_ATTACHED), bx + BootSequenceLayout.NO_BOOT_LIST_X, ly, dim);
            ly += BootSequenceLayout.NO_BOOT_LIST_STEP;
        }
        int slot = 0;
        for (int i = 0; i < listed; i++) {
            final FirmwareStatePayload.Entry entry = entries.get(i);
            final Text where = entry.kind() == FirmwareStatePayload.KIND_DISK
                    ? DISK_NAMED.with(slot++, entry.device()) : entry.device();
            wall(g, wallClip(of(ENTRY.with(where, entry.label())), boxW - 2 * BootSequenceLayout.NO_BOOT_LIST_X),
                    bx + BootSequenceLayout.NO_BOOT_LIST_X, ly, text);
            ly += BootSequenceLayout.NO_BOOT_LIST_STEP;
        }
        for (int i = 0; i < media.size(); i++) {
            wall(g, media.get(i), bx + BootSequenceLayout.NO_BOOT_LIST_X,
                    ly + BootSequenceLayout.NO_BOOT_INSERT_MEDIA_GAP + i * BootSequenceLayout.NO_BOOT_LIST_STEP, dim);
        }
    }

    /*
     * A modern machine that still boots warns in a box under its bar, in the no-boot dialog's own form with the alarm
     * colour along its head: the title, what is wrong, and what to do or where it is booting from.
     */
    private void renderUefiWarning(final GuiGraphics g, final int x, final int y, final PostWarnings.Warning warning,
                                   final int text, final int dim) {
        final Post look = post();
        final int boxW = BootSequenceLayout.NO_BOOT_BOX_W;
        final int bx = x + BootSequenceLayout.noBootBoxX();
        final int by = y + BootSequenceLayout.warningBoxY();
        g.fill(bx, by, bx + boxW, by + BootSequenceLayout.warningBoxH(), look.box());
        g.fill(bx, by, bx + boxW, by + BootSequenceLayout.NO_BOOT_HEADER_STRIP_H, look.boxHead());
        g.fill(bx, by, bx + 2, by + BootSequenceLayout.NO_BOOT_HEADER_STRIP_H, look.alarm());
        final int width = boxW - 2 * BootSequenceLayout.NO_BOOT_LIST_X;
        wall(g, wallClip(of(warning.uefiTitle()), width), bx + BootSequenceLayout.NO_BOOT_COMPLAINT_X,
                by + BootSequenceLayout.NO_BOOT_COMPLAINT_DY, look.alarm());
        final int ly = by + BootSequenceLayout.NO_BOOT_LIST_TOP;
        wall(g, wallClip(of(warning.uefiLine()), width), bx + BootSequenceLayout.NO_BOOT_LIST_X, ly, text);
        final String next = warning.uefiAdvice().isEmpty() ? bootingFrom() : of(warning.uefiAdvice());
        wall(g, wallClip(next, width), bx + BootSequenceLayout.NO_BOOT_LIST_X,
                ly + BootSequenceLayout.NO_BOOT_LIST_STEP, dim);
    }

    /* This machine's self-test colours, by the firmware it posts with. */
    private Post post() {
        return switch (kind) {
            case CLI_BIOS -> POST_CLI.get();
            case BLUE_BIOS -> POST_BIOS.get();
            case UEFI -> POST_UEFI.get();
        };
    }

    /**
     * A self-test's colours: the ground, the text, the quiet lines and the accent (the tube's are greys its phosphor
     * lights), the machine's name under the mark and the bar's track, and the box that says nothing will boot
     * with its head and the alarm along it.
     */
    private record Post(int ground, int text, int dim, int accent, int subtitle, int track, int box, int boxHead,
                        int alarm) {
    }
}
