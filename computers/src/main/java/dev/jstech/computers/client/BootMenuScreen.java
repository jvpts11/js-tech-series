/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.os.boot.BootManager;
import dev.jstech.computers.os.boot.BootMenu;
import dev.jstech.computers.os.nix.NixGenerations;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/**
 * The boot manager's menu: which system this machine will start, chosen before it starts one.
 *
 * <p>The machine is standing at the menu, not this screen: the count runs on the server, so walking away lets the
 * machine go on by itself exactly as it would if nobody had opened a monitor at all. A key stops that count, and
 * then the machine waits there for as long as it takes.
 */
@PaletteHolder
public final class BootMenuScreen extends AbstractComputerScreen<MonitorSessionMenu> {

    private static final int W = MonitorGlass.WIDTH;
    private static final int H = MonitorGlass.HEIGHT;

    /** How far the ruled box and the help under it stand from the edges of the glass. */
    private static final int MARGIN = 14;

    /** How many entries fit inside that box, and how tall it is to hold them. */
    private static final int BOX_ROWS = 8;
    private static final int BOX_H = 92;

    /** Where OpenBSD's boot writes from the corner of the glass, and the longest line its prompt takes. */
    private static final int PROMPT_MARGIN = 4;
    private static final int PROMPT_MOST = 64;
    private static final String BOOT_PROMPT = "boot> ";

    /** The one grey these managers drew everything in, and the ground they drew it on: {@code jsc:screen/boot_menu}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "screen/boot_menu",
            new Colours(0xFFBDBDBD, 0xFFBDBDBD, 0xFF000000, 0xFF000000));
    /** systemd-boot's light grey on black, and the darker grey of what it says under its list. */
    private static final Palette<SystemdColours> SYSTEMD = Palettes.declare(JsComputers.MODID,
            "screen/boot_menu/systemd", new SystemdColours(0xFFD0D0D0, 0xFFD0D0D0, 0xFF000000, 0xFF000000, 0xFF808080,
                    0xFF7AB8E8, 0xFF9FDC72, 0xFFFFC66D, 0xFFFF6B6B));
    /* Where systemd-boot's list starts on the glass, as the approved picture places it, and where its foot sits. */
    private static final int SYSTEMD_LEFT = 32;
    private static final int SYSTEMD_TOP = 78;
    private static final int SYSTEMD_FOOT = 22;
    /* How far in a sign stands, and the words after it. */
    private static final int SIGN_IN = 12;
    private static final int WORDS_IN = 24;

    /** The list the machine last sent, kept until the session that shows it is built. */
    @Nullable
    private static Standing pending;
    /** What a screen being built to draw a monitor's face shows, handed to it alone and taken at once. */
    @Nullable
    private static Standing forFace;

    private final IHostAddress computerPos;
    private final IHostAddress monitorPos;
    private final BootMenu menu;

    private int remaining;
    private int at;
    /** The entry the machine starts by itself, which a key at systemd-boot changes. */
    private int kept;
    /** Whether a key has already told the machine to stop counting. */
    private boolean held;
    /** What is typed at OpenBSD's {@code boot>}. */
    private final TypedText typed = new TypedText(PROMPT_MOST);
    /** Ticks since the screen opened, which blinks the cursor at {@code boot>}. */
    private int blink;

    public BootMenuScreen(final MonitorSessionMenu session, final Inventory inventory, final Component title) {
        super(session, inventory, title);
        this.imageWidth = W;
        this.imageHeight = H;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
        this.computerPos = session.hostAddress();
        this.monitorPos = session.screenAddress();
        final Standing standing = forFace != null ? forFace : pending != null ? pending
                : new Standing(BootMenu.NONE, 0);
        forFace = null;
        this.menu = standing.menu();
        this.remaining = Math.max(0, standing.remaining());
        this.at = this.menu.defaultIndex();
        this.kept = this.at;
        this.held = standing.remaining() <= 0;
        share(this.computerPos, MonitorSessionMenu.Phase.BOOT_MENU, this::shares);
    }

    /** The list the machine is standing at, said before the session that shows it is opened. */
    public static void expect(final BootMenu menu, final int remaining) {
        pending = new Standing(menu, remaining);
    }

    /** The same, for the next screen built to draw a monitor's face, leaving what a session expects alone. */
    public static void faceWith(final BootMenu menu, final int remaining) {
        forFace = new Standing(menu, remaining);
    }

    /** One machine standing at its boot manager: what it lists, and how long before it goes on by itself. */
    private record Standing(BootMenu menu, int remaining) {
    }

    /** The machine's own generation, so the bezel is the monitor that machine would really have. */
    @Override
    @Nullable
    protected Era screenEra() {
        return this.getMenu().hardwareEra();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.blink++;
        if (!this.held && this.remaining > 0) {
            this.remaining--;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(final int keyCode, final int scanCode, final int modifiers) {
        /*
         * Escape leaves the monitor, the way it leaves every other screen. The machine is the one standing at
         * the boot manager, not this screen, so walking away from the keyboard changes nothing about where it
         * has got to: opening the monitor again comes back to the same list. Without this the only way out of
         * the menu was to boot something, which made looking at it a decision a player could not take back.
         */
        if (keyCode == InputConstants.KEY_ESCAPE) {
            this.onClose();
            return true;
        }
        touched();
        // Any key at all stops the count, which is what a boot manager has always done.
        if (!this.held) {
            this.held = true;
            this.remaining = 0;
            send(FirmwareActionPayload.of(this.computerPos, this.monitorPos,
                    FirmwareActionPayload.ACTION_HOLD_BOOT_MENU, 0L, -1));
        }
        if (this.menu.entries().isEmpty()) {
            return true;
        }
        if (this.menu.manager() == BootManager.BOOT_PROMPT) {
            promptKey(keyCode, modifiers);
            return true;
        }
        if (!this.menu.manager().listsSystems()) {
            loaderKey(keyCode);
            return true;
        }
        // The bar stops at the first entry and at the last, as GRUB's and the systems' own managers do: it never wraps.
        switch (keyCode) {
            case InputConstants.KEY_UP -> this.at = Math.max(0, this.at - 1);
            case InputConstants.KEY_DOWN -> this.at = Math.min(this.menu.entries().size() - 1, this.at + 1);
            case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> choose();
            case InputConstants.KEY_D -> keep();
            default -> { }
        }
        return true;
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = this.leftPos;
        final int y = this.topPos;
        MonitorFrame.renderBody(g, x, y, W, H, screenEra(), font, screenAddress());
        if (this.menu.manager() == BootManager.BOOT_PROMPT) {
            prompt(g, x, y);
            return;
        }
        if (this.menu.manager() == BootManager.SYSTEMD_BOOT) {
            systemdBoot(g, x, y);
            return;
        }
        if (!this.menu.manager().listsSystems()) {
            LoaderMenuPainter.draw(g, font, x, y, this.menu, this.remaining, this.held);
            return;
        }
        g.fill(x, y, x + W, y + H, PALETTE.get().ground());

        /*
         * A boot manager of this kind drew a ruled box with the systems inside it and put its help underneath,
         * which is what tells a player at a glance that the list is the thing to act on and the rest is not.
         */
        wallCentered(g, GameText.resolve(this.menu.title()), x + W / 2, y + 12, PALETTE.get().text());
        final int boxTop = y + 30;
        final int boxBottom = boxTop + BOX_H;
        rule(g, x + MARGIN, boxTop, W - 2 * MARGIN, BOX_H);
        /*
         * A machine with more systems than the box has rows walks its list through the window rather than
         * drawing entries past the rule and over the help underneath, and the window follows the cursor so
         * every entry can still be reached and booted.
         */
        final int count = this.menu.entries().size();
        final int rows = Math.min(count, BOX_ROWS);
        final int from = count <= BOX_ROWS ? 0
                : Math.max(0, Math.min(count - BOX_ROWS, this.at - BOX_ROWS / 2));
        int ty = boxTop + 5;
        for (int i = from; i < from + rows; i++) {
            final BootMenu.Entry entry = this.menu.entries().get(i);
            final boolean on = i == this.at;
            if (on) {
                g.fill(x + MARGIN + 2, ty - 1, x + W - MARGIN - 2, ty + WALL_ROW, PALETTE.get().frame());
            }
            /* The star marks the entry the machine boots on its own, which is not always the one highlighted. */
            final String mark = i == this.menu.defaultIndex() ? "*" : " ";
            wall(g, wallClip(mark + GameText.resolve(entry.label()), W - 2 * MARGIN - 14), x + MARGIN + 6, ty,
                    on ? PALETTE.get().onText() : PALETTE.get().text());
            ty += WALL_ROW + 2;
        }
        int hy = boxBottom + 8;
        wall(g, GameText.resolve(FirmwareScreenTexts.LOADER_HELP_FIRST), x + MARGIN, hy, PALETTE.get().text());
        hy += WALL_ROW;
        wall(g, GameText.resolve(FirmwareScreenTexts.LOADER_HELP_SECOND), x + MARGIN, hy, PALETTE.get().text());
        hy += WALL_ROW;
        wall(g, GameText.resolve(this.held ? FirmwareScreenTexts.LOADER_HELD.text()
                        : FirmwareScreenTexts.LOADER_COUNTDOWN.with(this.menu.secondsLeft(this.remaining))),
                x + MARGIN, hy, PALETTE.get().text());
    }

    @Override
    public boolean charTyped(final char letter, final int modifiers) {
        touched();
        if (this.menu.manager() == BootManager.BOOT_PROMPT && this.typed.type(letter)) {
            return true;
        }
        return super.charTyped(letter, modifiers);
    }

    /*
     * OpenBSD's boot: what it found of the machine, its own name, and boot> with what is typed after it. The count it
     * waits is never shown; any key has already stopped it by the time anything is typed.
     */
    private void prompt(final GuiGraphics g, final int x, final int y) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + W, y + H, c.ground());
        /*
         * Its own lines, which are a log in every language; the probe, the disks and the boot's own name for the
         * machine are the lines the machine wrote for itself, one to a line of the title.
         */
        final List<String> lines = new ArrayList<>(List.of("Using drive 0, partition 3.", "Loading....."));
        lines.addAll(List.of(GameText.resolve(this.menu.title()).split("\n")));
        int ty = y + PROMPT_MARGIN;
        for (final String line : lines) {
            wall(g, line, x + PROMPT_MARGIN, ty, c.text());
            ty += WALL_ROW;
        }
        final int after = x + PROMPT_MARGIN + wallWidth(BOOT_PROMPT);
        wall(g, BOOT_PROMPT, x + PROMPT_MARGIN, ty, c.text());
        this.typed.draw(g, this.font, after, ty, x + W - PROMPT_MARGIN - after, WALL_SCALE, c.text(),
                this.blink / 10 % 2 == 0);
    }

    /*
     * A key at boot>: Enter with nothing typed or with boot starts the system, reboot starts the machine over, and
     * anything else is cleared for another go, as the real one answers what it does not know.
     */
    private void promptKey(final int keyCode, final int modifiers) {
        if (this.typed.press(keyCode, modifiers)
                || keyCode != InputConstants.KEY_RETURN && keyCode != InputConstants.KEY_NUMPADENTER) {
            return;
        }
        final String word = this.typed.text().strip();
        this.typed.clear();
        if (word.isEmpty() || word.equals("boot")) {
            this.at = this.menu.defaultIndex();
            choose();
            return;
        }
        if (word.equals("reboot")) {
            for (int i = 0; i < this.menu.entries().size(); i++) {
                if (this.menu.entries().get(i).isRestart()) {
                    this.at = i;
                    choose();
                    return;
                }
            }
        }
    }

    /*
     * systemd-boot on a NixOS machine: the generations in a plain list on black, the chosen one on a light bar, under
     * them how the chosen one is not as the newest, and at the foot the count and the key that keeps it.
     */
    private void systemdBoot(final GuiGraphics g, final int x, final int y) {
        final SystemdColours c = SYSTEMD.get();
        g.fill(x, y, x + W, y + H, c.ground());
        int ty = y + SYSTEMD_TOP;
        for (int i = 0; i < this.menu.entries().size(); i++) {
            final boolean on = i == this.at;
            if (on) {
                g.fill(x + SYSTEMD_LEFT - 5, ty - 2, x + W - SYSTEMD_LEFT + 3, ty + WALL_ROW, c.bar());
            }
            wall(g, wallClip(GameText.resolve(this.menu.entries().get(i).label()), W - 2 * SYSTEMD_LEFT),
                    x + SYSTEMD_LEFT, ty, on ? c.onText() : c.text());
            ty += WALL_ROW + 1;
        }
        against(g, x, ty + 2 * WALL_ROW, this.menu.entries().get(this.at));
        final String keeps = GameText.resolve(this.at == this.kept ? FirmwareScreenTexts.SYSTEMD_KEPT
                : FirmwareScreenTexts.SYSTEMD_KEEPS);
        final String foot = this.held ? keeps : GameText.resolve(FirmwareScreenTexts.SYSTEMD_BOOT_IN.with(
                this.menu.secondsLeft(this.remaining))) + "  " + keeps;
        wall(g, foot, x + W / 2 - wallWidth(foot) / 2, y + H - SYSTEMD_FOOT, c.hint());
    }

    /* How the generation the bar is on is not as the newest, whose own line says nothing of it. */
    private void against(final GuiGraphics g, final int x, final int top, final BootMenu.Entry entry) {
        final SystemdColours c = SYSTEMD.get();
        final int generation = NixGenerations.generationOf(entry.osId());
        int ty = top;
        if (generation > 0 && !entry.against().isEmpty()) {
            wall(g, GameText.resolve(FirmwareScreenTexts.NIX_AGAINST.with(generation)), x + SYSTEMD_LEFT, ty,
                    c.about());
            for (final String line : entry.against()) {
                ty += WALL_ROW;
                final char sign = line.isEmpty() ? ' ' : line.charAt(0);
                wall(g, String.valueOf(sign), x + SYSTEMD_LEFT + SIGN_IN, ty,
                        sign == '+' ? c.more() : sign == '-' ? c.less() : c.other());
                wall(g, wallClip(line.substring(Math.min(line.length(), 2)), W - 2 * SYSTEMD_LEFT - WORDS_IN),
                        x + SYSTEMD_LEFT + WORDS_IN, ty, c.text());
            }
            ty += 2 * WALL_ROW;
        }
        if (this.menu.entries().size() > 1) {
            wall(g, GameText.resolve(FirmwareScreenTexts.NIX_YOUR_FILES), x + SYSTEMD_LEFT, ty, c.hint());
        }
    }

    /* Has the generation the bar is on be the one the machine starts by itself, which the menu then says. */
    private void keep() {
        final BootMenu.Entry entry = this.menu.entries().get(this.at);
        if (NixGenerations.generationOf(entry.osId()) > 0) {
            send(new FirmwareActionPayload(this.computerPos, this.monitorPos,
                    FirmwareActionPayload.ACTION_KEEP_GENERATION, entry.slot(), 0, entry.osId()));
            this.kept = this.at;
        }
    }

    /* The bar, the count somebody's key stopped and what is typed at the prompt, the same for everybody at the menu. */
    private void shares(final SharedFields fields) {
        fields.number("at", () -> this.at,
                to -> this.at = Math.clamp(to, 0, Math.max(0, this.menu.entries().size() - 1)))
                .number("kept", () -> this.kept, to -> this.kept = to)
                .on("held", () -> this.held, to -> {
                    this.held = to;
                    this.remaining = to ? 0 : this.remaining;
                })
                .text("typed", this.typed::text, this.typed::follow);
    }

    /** The single rule around the list, which is the whole of that manager's furniture. */
    private void rule(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final int frame = PALETTE.get().frame();
        g.fill(x, y, x + w, y + 1, frame);
        g.fill(x, y + h - 1, x + w, y + h, frame);
        g.fill(x, y, x + 1, y + h, frame);
        g.fill(x + w - 1, y, x + w, y + h, frame);
    }

    /**
     * A key at a loader, which has no cursor to move: Enter boots what it would have booted by itself, and a
     * number chooses the entry that number is written beside. Anything else has only stopped the count.
     */
    private void loaderKey(final int keyCode) {
        if (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER) {
            this.at = this.menu.defaultIndex();
            choose();
            return;
        }
        final int chosen = keyCode >= InputConstants.KEY_1 && keyCode <= InputConstants.KEY_9
                ? keyCode - InputConstants.KEY_1
                : keyCode >= InputConstants.KEY_NUMPAD1 && keyCode <= InputConstants.KEY_NUMPAD9
                        ? keyCode - InputConstants.KEY_NUMPAD1 : -1;
        if (chosen >= 0 && chosen < this.menu.entries().size()) {
            this.at = chosen;
            choose();
        }
    }

    /**
     * Does what the entry the cursor is on says: boots it, opens the firmware, or starts the machine over.
     *
     * <p>The entry is named by where it sits in the list rather than by the disk it is on, because a disk
     * carries several systems now and two entries of this list can share one. The machine builds the same list
     * from the same disks, so the place in it is the same on both sides.
     */
    private void choose() {
        final BootMenu.Entry entry = this.menu.entries().get(this.at);
        if (entry.isFirmware() || entry.isRestart()) {
            send(FirmwareActionPayload.of(this.computerPos, this.monitorPos,
                    entry.isFirmware() ? FirmwareActionPayload.ACTION_OPEN_SETUP
                            : FirmwareActionPayload.ACTION_RESTART_FROM_MENU, 0L, -1));
            return;
        }
        /*
         * The disk and the system, not the row. A disk carries several systems and two entries can share one,
         * so the choice has to name both; a row number only means anything to a list, and this list is not the
         * only one that offers this action.
         */
        send(new FirmwareActionPayload(this.computerPos, this.monitorPos,
                FirmwareActionPayload.ACTION_BOOT_ONCE, entry.slot(), entry.partition(), entry.osId()));
    }

    /** The manager's ink, the frame around its list, the ground behind it, and the ink on a highlighted row. */
    private record Colours(int text, int frame, int ground, int onText) {
    }

    /**
     * systemd-boot's ink, the bar of the chosen row, its ground, the ink on that bar, and the grey of its count; then
     * what a generation is told against another in: its heading, and what it has more, otherwise and no more.
     */
    private record SystemdColours(int text, int bar, int ground, int onText, int hint, int about, int more,
                                  int other, int less) {
    }
}
