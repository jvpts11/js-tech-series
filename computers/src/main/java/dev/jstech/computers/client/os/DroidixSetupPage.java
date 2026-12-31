/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.IOwnInstallerPage;
import dev.jstech.computers.gui.layout.InstallerLayout;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.InstallerActionPayload;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.disk.DiskSizes;
import dev.jstech.computers.os.install.DiskSpot;
import dev.jstech.computers.os.install.InstallPlan;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Droidix's installer on a PC (computers/docs/design/operating-systems.md): its own desk behind a pane of glass that
 * asks what the computer is called and which disk it goes on, and then fills a ring while it lays itself down. Nothing
 * is written before Install, and a disk that holds something is asked about on the page itself.
 */
@TextHolder
public final class DroidixSetupPage implements IOwnInstallerPage {

    private final Consumer<InstallerActionPayload> send;
    private final IHostAddress host;
    private final IHostAddress monitor;
    private final List<ShellPen.Hit> hits = new ArrayList<>();
    private InstallerFlow flow;
    private final TypedText typing = new TypedText(InstallerFlow.MOST_NAME_LETTERS);
    /* The chosen disk, by its place in the installer's list, and the first one shown of a list longer than the pane. */
    private int chosen;
    private int first;
    /* Whether the system already on the chosen disk stays there. */
    private boolean keeping;
    /* Whether Install was pressed once on a disk that holds something, which says what goes and waits for the second. */
    private boolean warned;
    private int glassX;
    private int glassY;

    private static final TextKey NAME_SAYS = TextKey.of("jsc.installer.droidix.name_says",
            "It is called this on your network, and on the phone you use with it.");
    private static final TextKey DISK_SAYS = TextKey.of("jsc.installer.droidix.disk_says",
            "%s goes on the one you pick. Nothing is written until you press Install.");
    private static final TextKey COPY_SAYS = TextKey.of("jsc.installer.droidix.copy_says",
            "It starts by itself when it is done. You can take the disc out now.");
    private static final TextKey DONE_SAYS = TextKey.of("jsc.installer.droidix.done_says",
            "It starts by itself in a moment.");
    private static final TextKey NAME = TextKey.of("jsc.installer.droidix.name", "Name");
    private static final TextKey LEAVE = TextKey.of("jsc.installer.droidix.leave", "Leave");
    private static final TextKey NEXT = TextKey.of("jsc.installer.droidix.next", "Next");
    private static final TextKey BACK = TextKey.of("jsc.installer.droidix.back", "Back");
    private static final TextKey INSTALL = TextKey.of("jsc.installer.droidix.install", "Install");
    private static final TextKey ERASE_AND_INSTALL = TextKey.of("jsc.installer.droidix.erase_and_install",
            "Erase and install");
    private static final TextKey START_NOW = TextKey.of("jsc.installer.droidix.start_now", "Start now");
    private static final TextKey NVME = TextKey.of("jsc.installer.droidix.solid_state", "Solid state drive, %s");
    private static final TextKey HARD_DISK = TextKey.of("jsc.installer.droidix.hard_disk", "Hard disk, %s");
    private static final TextKey NVME_SLOT = TextKey.of("jsc.installer.droidix.nvme_slot", "NVMe, slot %s");
    private static final TextKey SATA_SLOT = TextKey.of("jsc.installer.droidix.sata_slot", "SATA %s");
    private static final TextKey EMPTY = TextKey.of("jsc.installer.droidix.empty", "Empty");
    private static final TextKey HOLDS_BOTH = TextKey.of("jsc.installer.droidix.holds_both", "%s, %s used");
    private static final TextKey HOLDS_FILES = TextKey.of("jsc.installer.droidix.holds_files", "%s of files");
    private static final TextKey TOO_SMALL = TextKey.of("jsc.installer.droidix.too_small", "Too small, %s needs %s");
    private static final TextKey NO_DISK = TextKey.of("jsc.installer.droidix.no_disk",
            "This PC has no disk to put it on.");
    private static final TextKey KEEP = TextKey.of("jsc.installer.droidix.keep", "Keep the system that is there");
    private static final TextKey KEEP_NOTE = TextKey.of("jsc.installer.droidix.keep_note",
            "For a disk with one. The firmware asks which to start.");
    private static final TextKey KEEP_NO_ROOM = TextKey.of("jsc.installer.droidix.keep_no_room",
            "There is no room beside it on that disk.");
    private static final TextKey GOES = TextKey.of("jsc.installer.droidix.goes",
            "Everything on it goes for good: %s.");
    private static final TextKey GOES_NOTE = TextKey.of("jsc.installer.droidix.goes_note",
            "Press the button again to erase that disk.");
    private static final TextKey PERCENT = TextKey.of("jsc.installer.droidix.percent", "%s%%");
    private static final TextKey COPYING = TextKey.of("jsc.installer.droidix.copying", "Copying the system, %s");
    private static final TextKey APPS = TextKey.of("jsc.installer.droidix.apps", "Installing apps, %s of %s");
    private static final TextKey MINUTES = TextKey.of("jsc.installer.droidix.minutes", "About %s minutes left");
    private static final TextKey A_MINUTE = TextKey.of("jsc.installer.droidix.a_minute", "Less than a minute left");

    private static final ResourceLocation DESKTOP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "droidix");
    private static final ResourceLocation HEAD =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/mobile/droid.png");
    private static final int HEAD_TEX_W = 12;
    private static final int HEAD_TEX_H = 9;
    private static final int HEAD_W = 40;
    private static final int HEAD_H = 30;
    /* The glass in the desk's own pixels, and the pane on it. */
    private static final int W = Math.round(InstallerLayout.WIDTH / LiveWindow.TIMES);
    private static final int H = Math.round(InstallerLayout.HEIGHT / LiveWindow.TIMES);
    private static final int PANE_X = 180;
    private static final int PANE_Y = 12;
    private static final int IN_X = 192;
    private static final int IN_W = 296;
    private static final int SIDE_X = 18;
    private static final int SIDE_W = 142;
    private static final float HUGE = 2.0F;
    private static final int DISKS_SHOWN = 3;
    private static final int DISK_STEP = 70;
    private static final int DISK_H = 62;
    private static final int FOOT_Y = 304;
    private static final int BUTTON_H = 18;
    private static final int CARET_TICKS = 10;
    private static final int TICKS_A_MINUTE = 1_200;
    private static final int APPS_STEP = 2;
    private static final int[] BLINKS = {0, 1, 2};
    /* The ring, a texel to a pixel of the desk: how far round each is, from 'A' at the top, going right. */
    private static final int RING = 80;
    private static final double RING_IN = 32.0;
    private static final double RING_OUT = 39.0;
    private static final int TURNS = 64;
    private static final char FIRST_TURN = 'A';
    private static final String[] RING_ROWS = ring();
    private static final String[] ROUND = {"..XXXX..", ".X....X.", "X......X", "X......X", "X......X", "X......X",
        ".X....X.", "..XXXX.."};
    private static final String[] TICK = {"......X", ".....X.", "X...X..", ".X.X...", "..X...."};
    private static final String[] DRIVE = {"XXXXXXXXXXXX", "X..........X", "X.XX.......X", "X.XX....XX.X",
        "X..........X", "XXXXXXXXXXXX"};

    public DroidixSetupPage(final InstallerFlow flow, final IHostAddress host, final IHostAddress monitor,
                            final Consumer<InstallerActionPayload> send) {
        this.send = send;
        this.host = host;
        this.monitor = monitor;
        this.accept(flow, false);
    }

    @Override
    public void accept(final InstallerFlow given, final boolean samePage) {
        this.flow = given;
        this.chosen = Math.max(0, Math.min(this.chosen, given.disks().size() - 1));
        if (samePage) {
            return;
        }
        this.warned = false;
        if (given.page() == InstallerPage.NAME) {
            this.typing.set(given.computerName());
        } else if (given.page() == InstallerPage.DISK) {
            this.chosen = Math.max(0, given.disks().indexOf(given.target()));
            for (int i = 0; i < given.disks().size() && !this.fits(this.chosen); i++) {
                this.chosen = i;
            }
            this.keeping = this.mayKeep();
        }
    }

    @Override
    public void paint(final GuiGraphics g, final Font font, final int x, final int y, final int ticksDone,
                      final int blink, final int mouseX, final int mouseY) {
        this.hits.clear();
        this.glassX = x;
        this.glassY = y;
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(LiveWindow.TIMES, LiveWindow.TIMES, 1.0F);
        DroidixInk.beginNew();
        WallpaperStyle.DROIDIX.paint(g, W, H, DroidixInk.now().dark());
        final DroidixPen pen = new DroidixPen(g, font, this.hits, Math.round((mouseX - x) / LiveWindow.TIMES),
                Math.round((mouseY - y) / LiveWindow.TIMES));
        final InstallerPage page = this.flow.page();
        this.side(pen, font, page);
        pen.panel(PANE_X, PANE_Y, W - PANE_X - PANE_Y, H - 2 * PANE_Y);
        switch (page) {
            case NAME -> this.name(pen, blink);
            case DISK -> this.disks(pen);
            default -> this.copy(pen, page == InstallerPage.DONE ? this.flow.ticksTotal() : ticksDone, blink,
                    page == InstallerPage.DONE);
        }
        g.pose().popPose();
    }

    @Override
    public boolean key(final int key, final int modifiers) {
        final InstallerPage page = this.flow.page();
        final boolean enter = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (page == InstallerPage.NAME) {
            if (enter) {
                this.named();
            } else {
                this.typing.press(key, modifiers);
            }
            // The page has a name to type, so no key of it is ever the game's: the inventory's is a letter.
            return true;
        }
        if (page == InstallerPage.DISK) {
            switch (key) {
                case GLFW.GLFW_KEY_UP -> this.step(-1);
                case GLFW.GLFW_KEY_DOWN -> this.step(1);
                case GLFW.GLFW_KEY_SPACE -> this.toggleKeeping();
                case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> this.install();
                default -> {
                    return false;
                }
            }
            return true;
        }
        if (enter && page == InstallerPage.DONE) {
            this.act(InstallerActionPayload.ACTION_REBOOT, 0);
            return true;
        }
        return false;
    }

    @Override
    public boolean typed(final char letter) {
        return this.flow.page() == InstallerPage.NAME && this.typing.type(letter);
    }

    @Override
    public void shares(final String page, final SharedFields fields) {
        fields.text(page + "name", this.typing::text, this.typing::follow)
                .number(page + "row", () -> this.first, to -> this.first = Math.max(0, to))
                .number(page + "disk", () -> this.chosen,
                        to -> this.chosen = Math.clamp(to, 0, Math.max(0, this.flow.disks().size() - 1)))
                .on(page + "keeping", () -> this.keeping, to -> this.keeping = to)
                .on(page + "warned", () -> this.warned, to -> this.warned = to);
    }

    @Override
    public boolean click(final double mouseX, final double mouseY) {
        return ShellPen.press(this.hits, (mouseX - this.glassX) / LiveWindow.TIMES,
                (mouseY - this.glassY) / LiveWindow.TIMES);
    }

    /** Escape takes back the first press of the button that erases a disk. */
    @Override
    public boolean escape() {
        final boolean was = this.warned;
        this.warned = false;
        return was;
    }

    @Override
    public boolean scrolled(final double delta) {
        if (this.flow.page() != InstallerPage.DISK || this.flow.disks().size() <= DISKS_SHOWN) {
            return false;
        }
        this.first += delta > 0 ? -1 : 1;
        return true;
    }

    @Override
    @Nullable
    public int[] point(final String named) {
        final int[] at = ShellPen.point(this.hits, named);
        return at == null ? null : new int[] {Math.round(this.glassX + at[0] * LiveWindow.TIMES),
            Math.round(this.glassY + at[1] * LiveWindow.TIMES)};
    }

    /* The droid, what is asked in large letters, a line under it, and how far the installer is. */
    private void side(final DroidixPen pen, final Font font, final InstallerPage page) {
        final GuiGraphics g = pen.graphics();
        Draw.blended(() -> g.blit(HEAD, SIDE_X, 24, HEAD_W, HEAD_H, 0.0F, 0.0F, HEAD_TEX_W, HEAD_TEX_H, HEAD_TEX_W,
                HEAD_TEX_H));
        final String heading = ShellPen.say(this.flow.style().heading(page, this.flow.systemName()));
        int y = 84;
        for (final String line : folded(font, heading, Math.round(SIDE_W / HUGE))) {
            pen.text(line, SIDE_X, y, pen.colours().bar(), HUGE);
            y += 20;
        }
        final Text says = switch (page) {
            case NAME -> NAME_SAYS.text();
            case DISK -> DISK_SAYS.with(this.flow.systemName());
            case DONE -> DONE_SAYS.text();
            default -> COPY_SAYS.text();
        };
        y += 6;
        for (final String line : folded(font, ShellPen.say(says), Math.round(SIDE_W / ShellPen.SMALL))) {
            pen.text(line, SIDE_X, y, pen.colours().bar(), ShellPen.SMALL);
            y += 9;
        }
        final int at = page == InstallerPage.NAME ? 0 : page == InstallerPage.DISK ? 1 : 2;
        for (int i = 0; i < 3; i++) {
            pen.rect(SIDE_X + i * 16, 314, 12, 2.67F, i <= at ? pen.colours().accent() : pen.colours().high());
        }
    }

    private void name(final DroidixPen pen, final int blink) {
        final DroidixInk.Colours c = pen.colours();
        pen.rect(IN_X, 24, IN_W, DISK_H, c.card());
        pen.text(ShellPen.say(NAME), IN_X + 14, 35, c.dim(), ShellPen.SMALL);
        this.typing.draw(pen.graphics(), pen.font(), IN_X + 14, 52, IN_W - 30, ShellPen.LARGE, c.ink(),
                blink / CARET_TICKS % 2 == 0);
        pen.rect(IN_X + 14, 68, IN_W - 28, ShellPen.EDGE, c.accent());
        this.quiet(pen, "leave", ShellPen.say(LEAVE), () -> this.act(InstallerActionPayload.ACTION_QUIT, 0));
        this.main(pen, "next", ShellPen.say(NEXT), !this.typing.text().isBlank(), this::named);
    }

    private void disks(final DroidixPen pen) {
        final DroidixInk.Colours c = pen.colours();
        final List<InstallerFlow.Disk> disks = this.flow.disks();
        this.first = Math.max(0, Math.min(this.first, disks.size() - DISKS_SHOWN));
        for (int i = 0; i < DISKS_SHOWN && this.first + i < disks.size(); i++) {
            this.disk(pen, disks.get(this.first + i), this.first + i, 24 + i * DISK_STEP);
        }
        if (disks.isEmpty()) {
            pen.text(ShellPen.say(NO_DISK), IN_X + 12, 35, c.bad(), ShellPen.SMALL);
        }
        if (disks.size() > DISKS_SHOWN) {
            final float tall = DISKS_SHOWN * DISK_STEP - 8;
            final float thumb = tall * DISKS_SHOWN / disks.size();
            pen.rect(IN_X + IN_W + 4, 24, 2, tall, c.high());
            final float at = 24 + (tall - thumb) * this.first / (disks.size() - DISKS_SHOWN);
            pen.rect(IN_X + IN_W + 4, at, 2, thumb, c.accent());
            ScrollGrips.upright(pen.graphics(), IN_X + IN_W + 4, 24, 2, tall, at, thumb, disks.size() - DISKS_SHOWN,
                    to -> this.first = to);
        }
        final InstallerFlow.Disk disk = this.disk();
        pen.rect(IN_X, 238, IN_W, 34, c.card());
        if (this.warned && disk != null) {
            pen.text(pen.cut(ShellPen.say(GOES.with(this.holds(disk))), IN_W - 24, ShellPen.SMALL), IN_X + 12, 245,
                    c.bad(), ShellPen.SMALL);
            pen.text(ShellPen.say(GOES_NOTE), IN_X + 12, 256, c.dim(), ShellPen.TINY);
        } else {
            final boolean may = this.mayKeep();
            pen.text(ShellPen.say(KEEP), IN_X + 12, 245, may ? c.ink() : c.dim(), ShellPen.SMALL);
            pen.text(ShellPen.say(disk != null && disk.hasSystem() && !may ? KEEP_NO_ROOM : KEEP_NOTE), IN_X + 12, 256,
                    c.dim(), ShellPen.TINY);
            pen.rect(IN_X + IN_W - 32, 250, 21.33F, 10, this.keeping ? c.accent() : c.high());
            pen.rect(IN_X + IN_W - (this.keeping ? 20.67F : 30.67F), 251.33F, 8.67F, 7.33F,
                    this.keeping ? c.onAccent() : c.dim());
            pen.hit("keep", IN_X, 238, IN_W, 34, this::toggleKeeping);
        }
        this.quiet(pen, "back", ShellPen.say(BACK), () -> this.act(InstallerActionPayload.ACTION_BACK, 0));
        this.main(pen, "install", ShellPen.say(this.warned ? ERASE_AND_INSTALL : INSTALL), this.fits(this.chosen),
                this::install);
    }

    private void disk(final DroidixPen pen, final InstallerFlow.Disk disk, final int index, final int y) {
        final DroidixInk.Colours c = pen.colours();
        final boolean on = index == this.chosen;
        final boolean fits = this.fits(index);
        pen.rect(IN_X, y, IN_W, DISK_H, on ? c.high() : c.card());
        if (on) {
            pen.frame(IN_X, y, IN_W, DISK_H, c.accent(), DroidixPen.LINE);
        }
        final boolean flash = disk.speed() > StorageTier.HDD.speedMultiplier();
        final boolean nvme = disk.speed() >= StorageTier.NVME.speedMultiplier();
        pen.glyph(DRIVE, IN_X + 14, y + 24, on ? c.accent() : c.dim(), HUGE);
        pen.text(ShellPen.say((flash ? NVME : HARD_DISK).with(DiskSizes.said(disk.sizeMb()))), IN_X + 52, y + 11,
                fits ? c.ink() : c.dim(), ShellPen.WORDS);
        pen.text(ShellPen.say((nvme ? NVME_SLOT : SATA_SLOT).with(disk.slot() + 1)), IN_X + 52, y + 23, c.dim(),
                ShellPen.SMALL);
        pen.meter(IN_X + 52, y + 37, 200, fits ? 1.0 - disk.freeMb() / (double) Math.max(1, disk.sizeMb()) : 0.0, 2,
                c.dim());
        pen.text(pen.cut(fits ? ShellPen.say(this.holds(disk)) : ShellPen.say(TOO_SMALL.with(this.flow.systemName(),
                DiskSizes.said(this.flow.footprintMb()))), IN_W - 64, ShellPen.SMALL), IN_X + 52, y + 46, fits ? c.dim()
                : c.bad(), ShellPen.SMALL);
        pen.glyph(ROUND, IN_X + IN_W - 22, y + 11, on ? c.accent() : c.line());
        if (on) {
            pen.rect(IN_X + IN_W - 20, y + 13, 4, 4, c.accent());
        }
        pen.hit("disk." + index, IN_X, y, IN_W, DISK_H, () -> this.pick(index));
    }

    /* The ring and its share, the steps under it with what is being laid down now, and how long it still takes. */
    private void copy(final DroidixPen pen, final int ticksDone, final int blink, final boolean over) {
        final DroidixInk.Colours c = pen.colours();
        final int cx = (IN_X + IN_X + IN_W) / 2 + 2;
        final double share = this.flow.permille(ticksDone) / 1_000.0;
        final double run = blink % 48 / 48.0 * 1.4 - 0.2;
        pen.texels(RING_ROWS, cx - RING / 2.0F, 84 - RING / 2.0F, 1.0F, letter -> {
            if (letter == '.') {
                return 0;
            }
            final double at = (letter - FIRST_TURN) / (double) TURNS;
            if (at >= share) {
                return c.high();
            }
            // A paler stretch goes round it for as long as there is work, and stands still when there is none.
            final double near = over ? 0.0 : Math.max(0.0, 1.0 - Math.abs(at / share - run) / 0.16);
            return PagePen.mix(c.accent(), c.solid(), 0.45 * near);
        });
        pen.textMid(ShellPen.say(PERCENT.with((int) Math.round(share * 100))), cx, 77, c.ink(), HUGE);
        final List<InstallerFlow.Step> steps = this.flow.steps();
        final int now = over ? steps.size() : this.flow.stepAt(ticksDone);
        for (int i = 0; i < steps.size(); i++) {
            final int y = 150 + i * 21;
            pen.rect(214, y, 13.33F, 13.33F, i < now ? c.chosen() : c.card());
            if (i < now) {
                pen.glyph(TICK, 217.33F, y + 4, c.accent());
            } else if (i == now) {
                pen.rect(217 + BLINKS[blink / 4 % BLINKS.length] * 3, y + 5.6F, 2, 2, c.accent());
            }
            final List<String> apps = i == APPS_STEP ? this.apps() : List.of();
            final int app = i < now ? apps.size() : i > now ? 0
                    : Math.min(apps.size(), 1 + apps.size() * this.flow.stepPermille(ticksDone) / 1_000);
            final Text label = i == 1 ? COPYING.with(DiskSizes.said(this.flow.footprintMb()))
                    : i == APPS_STEP && i <= now ? APPS.with(app, apps.size()) : steps.get(i).label();
            pen.text(ShellPen.say(label), 236, y + 3.6F, i <= now ? c.ink() : c.dim(), ShellPen.SMALL);
            if (i == now && app > 0) {
                pen.textTo(pen.cut(apps.get(app - 1), 100, ShellPen.SMALL), 468, y + 3.6F, c.dim(), ShellPen.SMALL);
            }
        }
        if (over) {
            this.main(pen, "start", ShellPen.say(START_NOW), true,
                    () -> this.act(InstallerActionPayload.ACTION_REBOOT, 0));
            return;
        }
        final int left = Math.max(0, this.flow.ticksTotal() - ticksDone);
        pen.text(left < TICKS_A_MINUTE ? ShellPen.say(A_MINUTE)
                : ShellPen.say(MINUTES.with((left + TICKS_A_MINUTE / 2) / TICKS_A_MINUTE)), 214, 266, c.dim(),
                ShellPen.SMALL);
    }

    /* The button at the pane's right foot, filled with the light; pale and taking no press while it cannot be. */
    private void main(final DroidixPen pen, final String id, final String label, final boolean ready,
                      final Runnable pressed) {
        final float wide = Math.max(80, pen.wide(label, ShellPen.SMALL) + 24);
        final float x = IN_X + IN_W - wide;
        if (ready) {
            pen.button(id, label, x, FOOT_Y, wide, BUTTON_H, true, pressed);
            return;
        }
        pen.rect(x, FOOT_Y, wide, BUTTON_H, pen.colours().high());
        pen.textMid(label, x + wide / 2, FOOT_Y + 6, pen.colours().dim(), ShellPen.SMALL);
    }

    /* The button at its left foot, a line round a word. */
    private void quiet(final DroidixPen pen, final String id, final String label, final Runnable pressed) {
        final float wide = Math.max(56, pen.wide(label, ShellPen.SMALL) + 20);
        if (pen.over(IN_X, FOOT_Y, wide, BUTTON_H)) {
            pen.rect(IN_X, FOOT_Y, wide, BUTTON_H, pen.colours().card());
        }
        pen.frame(IN_X, FOOT_Y, wide, BUTTON_H, pen.colours().line(), ShellPen.THIN);
        pen.textMid(label, IN_X + wide / 2, FOOT_Y + 6, pen.colours().accent(), ShellPen.SMALL);
        pen.hit(id, IN_X, FOOT_Y, wide, BUTTON_H, pressed);
    }

    private void pick(final int index) {
        this.chosen = index;
        this.warned = false;
        this.keeping = this.mayKeep();
    }

    private void step(final int by) {
        final int count = this.flow.disks().size();
        if (count == 0) {
            return;
        }
        this.pick(Math.max(0, Math.min(count - 1, this.chosen + by)));
        this.first = Math.max(this.chosen - DISKS_SHOWN + 1, Math.min(this.first, this.chosen));
    }

    private void toggleKeeping() {
        this.keeping = !this.keeping && this.mayKeep();
        this.warned = false;
    }

    private void named() {
        if (!this.typing.text().isBlank()) {
            this.send.accept(InstallerActionPayload.named(this.host, this.monitor, this.typing.text()));
            this.act(InstallerActionPayload.ACTION_NEXT, 0);
        }
    }

    /* Install: at once beside a system that stays and on an empty disk, and at the second press on any other. */
    private void install() {
        final InstallerFlow.Disk disk = this.disk();
        if (disk == null || !this.fits(this.chosen)) {
            return;
        }
        final boolean erases = !this.keeping && !disk.holdsNothing();
        if (erases && !this.warned) {
            this.warned = true;
            return;
        }
        this.act(InstallerActionPayload.ACTION_SELECT_DISK, disk.slot());
        this.act(erases ? InstallerActionPayload.ACTION_ERASE : InstallerActionPayload.ACTION_CANCEL_ERASE,
                disk.slot());
        this.act(InstallerActionPayload.ACTION_NEXT, 0);
    }

    private void act(final int action, final int value) {
        this.send.accept(InstallerActionPayload.of(this.host, this.monitor, action, value));
    }

    @Nullable
    private InstallerFlow.Disk disk() {
        return this.chosen >= 0 && this.chosen < this.flow.disks().size() ? this.flow.disks().get(this.chosen) : null;
    }

    /* Whether the system goes on that disk, erased whole if it must be. */
    private boolean fits(final int index) {
        return index >= 0 && index < this.flow.disks().size()
                && InstallPlan.erasing(this.flow, this.flow.disks().get(index)).ok();
    }

    /* Whether the chosen disk has a system and room beside it. */
    private boolean mayKeep() {
        final InstallerFlow.Disk disk = this.disk();
        return disk != null && disk.hasSystem() && InstallPlan.keeping(this.flow, disk).ok();
    }

    private Text holds(final InstallerFlow.Disk disk) {
        // What its partitions hold, and not how large they are: a new system's fills the disk and is nearly empty.
        long held = 0L;
        for (final DiskSpot spot : disk.spots()) {
            held += spot.isFree() ? 0L : Math.max(0L, spot.sizeMb() - spot.freeMb());
        }
        final String files = DiskSizes.said(Math.max(1L, held));
        return disk.holdsNothing() ? EMPTY.text() : disk.hasSystem() ? HOLDS_BOTH.with(disk.holds(), files)
                : HOLDS_FILES.with(files);
    }

    /* The programs it is laid down with, by the names it has for them. */
    private List<String> apps() {
        final List<String> out = new ArrayList<>();
        final DesktopEnvironmentDef desktop = OsRegistry.getDesktop(DESKTOP);
        if (desktop != null) {
            for (final ResourceLocation id : desktop.bundledPrograms()) {
                final ProgramSpec program = OsRegistry.getProgram(id);
                if (program != null) {
                    out.add(ShellPen.say(desktop.nameOf(program)));
                }
            }
        }
        return out;
    }

    private static List<String> folded(final Font font, final String words, final int width) {
        final List<String> out = new ArrayList<>();
        for (final FormattedCharSequence line : font.split(Component.literal(words), width)) {
            final StringBuilder said = new StringBuilder();
            line.accept((index, style, letter) -> {
                said.appendCodePoint(letter);
                return true;
            });
            out.add(said.toString());
        }
        return out;
    }

    private static String[] ring() {
        final String[] rows = new String[RING];
        for (int y = 0; y < RING; y++) {
            final StringBuilder row = new StringBuilder();
            for (int x = 0; x < RING; x++) {
                final double dx = x - (RING - 1) / 2.0;
                final double dy = (RING - 1) / 2.0 - y;
                final double from = Math.hypot(dx, dy);
                final double turn = Math.atan2(dx, dy) / (2 * Math.PI);
                row.append(from < RING_IN || from >= RING_OUT ? '.'
                        : (char) (FIRST_TURN + (int) (TURNS * (turn < 0 ? turn + 1 : turn))));
            }
            rows[y] = row.toString();
        }
        return rows;
    }
}
