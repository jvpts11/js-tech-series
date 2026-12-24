/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.client.BootSplashes;
import dev.jstech.computers.client.os.PlayerPages;
import dev.jstech.computers.client.os.SceneHandoff;
import dev.jstech.computers.client.splash.BroughtSplashes;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.player.PlayerBoot;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.gui.layout.SystemBootLayout;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.os.boot.BootIdentity;
import dev.jstech.computers.os.boot.BootSequence;
import dev.jstech.computers.os.boot.BootSplash;
import dev.jstech.computers.os.boot.DiskCheck;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/**
 * The system coming up: what the monitor shows between the self-test ending and the desktop or the prompt opening.
 *
 * <p>The machine is the one bringing it up, the one keeping the time, and the one that worked out every line shown
 * here from its own parts and its own network. This screen joins it wherever it has got to and waits: the machine
 * is what puts the system in front of the player when it is ready, so closing this changes nothing.
 */
@PaletteHolder
public final class SystemBootScreen extends AbstractComputerScreen<MonitorSessionMenu> {

    private static final int W = MonitorGlass.WIDTH;
    private static final int H = MonitorGlass.HEIGHT;

    /** Drawn for this long when the machine did not say, which only a stale packet leaves. */
    private static final int FALLBACK_TICKS = 60;

    /**
     * The screen's colours, {@code jsc:boot/system}: its ground; the earliest tube's text, quiet lines and good
     * steps, in greys its phosphor lights; the later machines' white on black, their quiet lines, and the one colour
     * these logs ever wrote a step that went well in; and the bar a silent system fills.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "boot/system",
            new Colours(0xFF05070A, 0xFFB8B8B8, 0xFF707070, 0xFFB8B8B8, 0xFFE6ECF6, 0xFF7D8A9C, 0xFF5FE07A,
                    0xFF1D2530, 0xFF39D6C4));

    /**
     * What the machine last said it was bringing up, kept until the screen showing it is built.
     *
     * <p>The machine sends what is on the glass and then opens the session, in that order, so by the time
     * this screen is made the lines it draws are already here. It is one machine's worth because one monitor
     * is being looked at at a time.
     */
    @Nullable
    private static Starting pending;
    /** What a screen being built to draw a monitor's face shows, handed to it alone and taken at once. */
    @Nullable
    private static Starting forFace;

    static {
        /*
         * The layout keeps the wall's step and scale so it can be tested without the game, while the lines are drawn
         * through TextWall: the two must agree, or the layout would check lines the screen does not draw.
         */
        if (SystemBootLayout.LINE_STEP != TextWall.ROW || SystemBootLayout.TEXT_SCALE != TextWall.SCALE) {
            throw new IllegalStateException("SystemBootLayout's line step and scale must be TextWall's");
        }
    }

    private final BootSequence sequence;
    private final BootSplash splash;
    private final int totalTicks;
    /** Whether a dark monitor follows this rather than a system, which is what a machine going down leaves. */
    private final boolean endsDark;
    /** The desktop coming up behind the system's own lines, the system by name, and the machine's host name. */
    private final BootIdentity who;
    /** The check of disks a sudden shutdown left unclean, at the head of the wait, before the system's own lines. */
    private final DiskCheck check;

    private int ticks;

    public SystemBootScreen(final MonitorSessionMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = W;
        this.imageHeight = H;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
        final Starting starting = forFace != null ? forFace : pending != null ? pending
                : new Starting(BootSequence.NONE, FALLBACK_TICKS, FALLBACK_TICKS, false, BootSplash.PLAIN,
                        BootIdentity.NONE, DiskCheck.NONE);
        forFace = null;
        this.sequence = starting.sequence();
        this.splash = starting.splash();
        this.totalTicks = starting.totalTicks() > 0 ? starting.totalTicks() : FALLBACK_TICKS;
        this.ticks = Math.max(0, this.totalTicks - Math.max(0, starting.remainingTicks()));
        this.endsDark = starting.endsDark();
        this.who = starting.who();
        this.check = starting.check();
    }

    /** How far through its wait the machine is, in hundredths, for a test that pictures one moment of it. */
    public int percentThrough() {
        return this.totalTicks > 0 ? this.ticks * 100 / this.totalTicks : 0;
    }

    /** Whether the desktop's own loading screen has taken the glass from the system's lines, for a test to ask. */
    public boolean desktopSplashUp() {
        return splashFollows() && systemThrough() >= DesktopSplashArt.FROM;
    }

    /* Whether a desktop's loading screen takes the glass part of the way through, which the lines finish before. */
    private boolean splashFollows() {
        return !checking() && !this.endsDark && !this.splash.coversDesktop()
                && DesktopSplashArt.has(this.who.desktopId());
    }

    /*
     * The ticks the wall's lines share out: the whole wait, or only the part before a desktop's loading screen
     * takes the glass, so the system's last lines are read before it does.
     */
    private int wallTotal() {
        return splashFollows() ? Math.max(1, systemTotal() * DesktopSplashArt.FROM / 100) : systemTotal();
    }

    /** Whether the glass shows the check of the disks, which comes before the system's own lines, for a test to ask. */
    public boolean checking() {
        return !this.check.isEmpty() && this.ticks < this.check.ticks();
    }

    /** What the machine is bringing up, said before the session that shows it is opened. */
    public static void expect(final BootSequence sequence, final int remainingTicks, final int totalTicks,
                              final boolean endsDark, final BootSplash splash, final BootIdentity who,
                              final DiskCheck check) {
        pending = new Starting(sequence, remainingTicks, totalTicks, endsDark, splash, who, check);
    }

    /** The same, for the next screen built to draw a monitor's face, leaving what a session expects alone. */
    public static void faceWith(final BootSequence sequence, final int remainingTicks, final int totalTicks,
                                final boolean endsDark, final BootSplash splash, final BootIdentity who,
                                final DiskCheck check) {
        forFace = new Starting(sequence, remainingTicks, totalTicks, endsDark, splash, who, check);
    }

    /** One machine coming up: what it prints, how far along it is, what it comes up behind and what it checks first. */
    private record Starting(BootSequence sequence, int remainingTicks, int totalTicks, boolean endsDark,
                            BootSplash splash, BootIdentity who, DiskCheck check) {
    }

    /* How far the system's own coming-up is, after the check of the disks, and how long it takes after it. */
    private int systemTicks() {
        return Math.max(0, this.ticks - this.check.ticks());
    }

    private int systemTotal() {
        return Math.max(1, this.totalTicks - this.check.ticks());
    }

    /* How far through the system's own coming-up it is, in hundredths. */
    private int systemThrough() {
        return systemTicks() * 100 / systemTotal();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (this.ticks < this.totalTicks) {
            this.ticks++;
            return;
        }
        /*
         * A machine coming up is handed over by the machine itself, so this waits. A machine going down has
         * nothing left to hand over, so the screen sees itself out and leaves the monitor dark.
         */
        if (this.endsDark && Minecraft.getInstance().screen == this) {
            onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /**
     * A system coming up leaves its picture's colour on the monitor as this goes, for the desktop that takes the
     * glass straight after to melt out of; a machine going down leaves nothing for anything to melt out of.
     */
    @Override
    public void removed() {
        if (!this.endsDark && !onFace()) {
            SceneHandoff.leave(monitor(), lastGround());
        }
        super.removed();
    }

    /** The colour the glass was mostly drawn in on the last frame: the desktop's picture, the system's, or plain. */
    private int lastGround() {
        final Era era = screenEra() == null ? HardwareEra.STANDARD : screenEra();
        if (checking()) {
            return DiskCheckArt.ground(this.check, era);
        }
        if (desktopSplashUp()) {
            return DesktopSplashArt.ground(this.who, era);
        }
        final BroughtSplashes.Drawn brought = BroughtSplashes.of(this.who.splash());
        if (brought != null) {
            return brought.ground();
        }
        return BootSplashArt.paintsItsOwnGround(this.splash) ? BootSplashArt.ground(this.splash, era)
                : PALETTE.get().ground();
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = this.leftPos;
        final int y = this.topPos;
        final Era era = screenEra() == null ? HardwareEra.STANDARD : screenEra();
        MonitorFrame.renderBody(g, x, y, W, H, era, font, screenAddress());
        final Colours c = PALETTE.get();
        g.fill(x, y, x + W, y + H, c.ground());

        // A sudden shutdown left disks unclean: the system checks them before anything else of its own.
        if (checking()) {
            DiskCheckArt.draw(g, font, this.check, x, y, this.ticks, MotionClock.loopTicks(), era);
            return;
        }

        // A player's system comes up on its own page, as its code draws it (computers/docs/design/player-systems.md).
        final PlayerBoot player = this.endsDark ? null : PlayerPages.booting(this.getMenu().hostAddress());
        if (player != null) {
            PlayerPages.boot(g, font, x, y, player);
            return;
        }

        /*
         * A machine with a desktop hands over to it before the desktop is there to click: the system's own
         * lines stop and that desktop's picture takes the rest of the wait, which is the moment a player
         * finds out which of them this machine runs. A machine going down never reaches it.
         */
        final int through = systemThrough();
        if (desktopSplashUp()) {
            final int within = (through - DesktopSplashArt.FROM) * 100
                    / Math.max(1, 100 - DesktopSplashArt.FROM);
            // A monitor's face in the world asks nothing of the machine: whoever draws it may be nowhere near it.
            DesktopSplashArt.draw(g, font, this.who, era, x, y, W, H, MotionClock.loopTicks(), Math.min(100, within),
                    onFace() ? null : this.getMenu().hostAddress());
            return;
        }

        // Another mod's system comes up behind the picture its mod draws.
        final BroughtSplashes.Drawn brought = BroughtSplashes.of(this.who.splash());
        if (brought != null) {
            brought.splash().draw(g, font, new BootSplashes.Moment(x, y, W, H, systemTicks(), systemTotal(),
                    MotionClock.loopTicks(), this.who.desktopId(), GameText.resolve(this.sequence.title()),
                    GameText.resolve(this.sequence.subtitle()), this.who.systemName(), this.who.hostName(), era));
            return;
        }
        /*
         * A system with a picture of its own comes up behind it and says nothing else. That is what those
         * screens were: no list of what the machine was finding, just the thing itself for as long as it took.
         * The one exception is the newest edition's first start, which greets the machine by name, and the
         * words for that travel in the sequence and are drawn over the picture rather than instead of it.
         */
        if (BootSplashArt.paintsItsOwnGround(this.splash)) {
            BootSplashArt.draw(g, font, this.splash, x, y, W, H, systemTicks(), MotionClock.loopTicks(),
                    systemTotal(), this.endsDark, GameText.resolve(this.sequence.title()),
                    GameText.resolve(this.sequence.subtitle()), this.who, era);
            return;
        }

        /*
         * A machine of the earliest age writes in the greys its monitor's tube lights, as its self-test does; the
         * later ones show the plain white on black their own sequences did.
         */
        final boolean tube = era == HardwareEra.VINTAGE;
        final int text = tube ? c.tubeText() : c.text();
        final int dim = tube ? c.tubeDim() : c.dim();
        final int good = tube ? c.tubeGood() : c.good();

        /*
         * A system that reports nothing puts its name in the middle of the screen over a bar, which is what the
         * machines that tell you nothing while they load have always done; one that reports its steps writes from
         * the top corner, the way a machine reading out its own start does.
         */
        if (this.sequence.lines().isEmpty()) {
            Draw.textCentered(g,font, GameText.resolve(this.sequence.title()), x + W / 2,
                    y + H / 2 + SystemBootLayout.TITLE_CENTER_DY, text);
            Draw.textCentered(g,font, GameText.resolve(this.sequence.subtitle()), x + W / 2,
                    y + H / 2 + SystemBootLayout.SUBTITLE_CENTER_DY, dim);
            drawBar(g, x, y);
            return;
        }

        int ty = y + SystemBootLayout.WALL_TOP;
        if (!this.sequence.title().isEmpty()) {
            wall(g, GameText.resolve(this.sequence.title()), x + SystemBootLayout.MARGIN, ty, text);
            ty += SystemBootLayout.LINE_STEP;
        }
        if (!this.sequence.subtitle().isEmpty()) {
            wall(g, GameText.resolve(this.sequence.subtitle()), x + SystemBootLayout.MARGIN, ty, dim);
            ty += SystemBootLayout.LINE_STEP;
        }
        ty += SystemBootLayout.AFTER_HEADER_GAP;

        final int labelAt = x + SystemBootLayout.MARGIN + markColumn();
        final int valueAt = x + SystemBootLayout.MARGIN + valueColumn();
        // Each step appears once the machine has got that far, so the screen fills as the work is done.
        final int shown = this.sequence.shownAt(systemTicks(), wallTotal());
        /*
         * The rows those steps take: a step with no answer that runs past the glass goes on in the row under it, as
         * a console's log line does, rather than losing its end.
         */
        final List<WallRow> rows = new ArrayList<>();
        for (int i = 0; i < shown; i++) {
            final BootSequence.Line line = this.sequence.lines().get(i);
            final String label = GameText.resolve(line.label());
            if (line.value().isEmpty()) {
                // Only a line too long for the glass is broken, so one that fits keeps its spaces as written.
                final int room = x + W - SystemBootLayout.MARGIN - labelAt;
                final List<String> broken = wallWidth(label) > room ? wallWrap(label, room) : List.of();
                final List<String> wrapped = broken.isEmpty() ? List.of(label) : broken;
                for (int part = 0; part < wrapped.size(); part++) {
                    rows.add(new WallRow(line, wrapped.get(part), part == 0));
                }
            } else {
                rows.add(new WallRow(line, label, true));
            }
        }
        // When they fill the glass the wall scrolls, the oldest going off the top, as a console does.
        final int fit = Math.max(1, (y + H - SystemBootLayout.WALL_TOP - ty) / SystemBootLayout.LINE_STEP);
        for (int r = Math.max(0, rows.size() - fit); r < rows.size(); r++) {
            final WallRow row = rows.get(r);
            final BootSequence.Line line = row.line();
            if (!row.first()) {
                wall(g, wallClip(row.text(), x + W - SystemBootLayout.MARGIN - labelAt), labelAt, ty, text);
                ty += SystemBootLayout.LINE_STEP;
                continue;
            }
            if (!line.mark().isEmpty()) {
                wall(g, line.mark(), x + SystemBootLayout.MARGIN, ty, line.good() ? good : dim);
            }
            /*
             * Cut to whatever is left of the line: a step that names a drive carries a name somebody else
             * chose the length of, and at full length it runs through the column beside it or off the glass.
             */
            final int room = (line.value().isEmpty() ? x + W - SystemBootLayout.MARGIN
                    : valueAt - SystemBootLayout.VALUE_GAP) - labelAt;
            final String label = row.text();
            wall(g, wallClip(label, room), labelAt, ty, text);
            if (!line.value().isEmpty()) {
                /*
                 * A line with nothing at its head is one of the systems that ran dots out to its answer, which
                 * is how a machine of that age tied a question on the left to what came of it on the right.
                 */
                if (line.mark().isEmpty()) {
                    leader(g, labelAt + wallWidth(wallClip(label, room)) + 3, valueAt - 3, ty, dim);
                }
                wall(g, GameText.resolve(line.value()), valueAt, ty, line.good() ? good : dim);
            }
            ty += SystemBootLayout.LINE_STEP;
        }
    }

    /** How far in the labels start: past the widest mark in this sequence, or at the edge when there is none. */
    private int markColumn() {
        int widest = 0;
        for (final BootSequence.Line line : this.sequence.lines()) {
            widest = Math.max(widest, wallWidth(line.mark()));
        }
        return widest == 0 ? 0 : widest + 6;
    }

    /** How far in the answers start: past the longest label, and never so far that the widest answer runs off. */
    private int valueColumn() {
        int widest = 0;
        int widestValue = 0;
        for (final BootSequence.Line line : this.sequence.lines()) {
            if (line.value().isEmpty()) {
                continue;
            }
            widest = Math.max(widest, wallWidth(GameText.resolve(line.label())));
            widestValue = Math.max(widestValue, wallWidth(GameText.resolve(line.value())));
        }
        final int room = W - 2 * SystemBootLayout.MARGIN - widestValue;
        return Math.min(room, markColumn() + widest + SystemBootLayout.LABEL_TO_VALUE_GAP);
    }

    /** The row of dots between a question and its answer, drawn to fill exactly the gap between them. */
    private void leader(final GuiGraphics g, final int from, final int to, final int y, final int color) {
        final int step = Math.max(1, wallWidth("."));
        final int dots = (to - from) / step;
        if (dots <= 1) {
            return;
        }
        wall(g, ".".repeat(dots), from, y, color);
    }

    /** The bar that fills over however long this machine takes: all a system that says nothing ever gave you. */
    private void drawBar(final GuiGraphics g, final int x, final int y) {
        final int bx = x + SystemBootLayout.barX();
        final int by = y + SystemBootLayout.barY();
        final Colours c = PALETTE.get();
        g.fill(bx, by, bx + SystemBootLayout.BAR_W, by + SystemBootLayout.BAR_H, c.barTrack());
        g.fill(bx, by, bx + Math.min(SystemBootLayout.BAR_W, SystemBootLayout.BAR_W * systemTicks() / systemTotal()),
                by + SystemBootLayout.BAR_H, c.barFill());
    }

    /** The monitor this is drawn on, for whatever asks. */
    public IHostAddress monitor() {
        return this.getMenu().screenAddress();
    }

    /** The machine's own generation, so the bezel is the monitor that machine would really have. */
    @Override
    @Nullable
    protected Era screenEra() {
        return this.getMenu().hardwareEra();
    }

    /** The screen's colours, as the palette above names them. */
    private record Colours(int ground, int tubeText, int tubeDim, int tubeGood, int text, int dim, int good,
                           int barTrack, int barFill) {
    }

    /* One row of the wall: the step it belongs to, its words, and whether it is the step's first row. */
    private record WallRow(BootSequence.Line line, String text, boolean first) {
    }
}
