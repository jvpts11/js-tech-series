/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.os.StartupSecurity;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The setup of a Quince with its own chip, which is its recovery's two utilities (computers/docs/design/quince.md): how
 * strictly it starts, and which of its disks it starts from. The menu bar's Utilities goes from one to the other.
 */
@PaletteHolder
public final class StartupSecurityFace extends AbstractHouseFace {

    private boolean onDisks = !securityNext;
    /* How strictly the player is setting it to start, kept until OK; null until they touch it. */
    @Nullable
    private StartupSecurity wanted;
    private int at = -1;

    private static final Palette<Dark> DARK = Palettes.declare(JsComputers.MODID, "firmware/startup_security",
            new Dark(0xFF20222A, 0xFF0C0D11, 0x60000000, 0xFFF2F2F4, 0x70000000, 0xFFF2F2F5, 0xFF5A5A62, 0xFFFF5F56,
                    0xFFD0D0D6, 0xFF2A2A2E, 0xFF1C1C20, 0xFF6A6A70, 0xFFFFFFFF, 0xFFD8D8DE, 0xFF2A7AF0, 0xFFA0A0A8,
                    0xFFC4C4CC));

    private static final ResourceLocation DISK = picture("disk_flat");
    private static final ResourceLocation FRUIT = picture("fruit_white");
    private static final int DISK_SIZE = 40;
    private static final int FRUIT_SIZE = 16;
    private static final int X = 84;
    private static final int Y = 44;
    private static final int WIDE = 344;
    private static final int TALL = 248;
    private static final int CARD_H = 39;
    private static final int CARD_PITCH = 44;
    private static final int MOST_DISKS = 5;
    private static final int DISK_PITCH = 25;
    private static final List<Level> LEVELS = List.of(
            new Level(StartupSecurity.FULL, HouseTexts.CHIP_FULL, HouseTexts.CHIP_FULL_1, HouseTexts.CHIP_FULL_2),
            new Level(StartupSecurity.REDUCED, HouseTexts.CHIP_REDUCED, HouseTexts.CHIP_REDUCED_1,
                    HouseTexts.CHIP_REDUCED_2),
            new Level(StartupSecurity.NONE, HouseTexts.CHIP_NONE, HouseTexts.CHIP_NONE_1, HouseTexts.CHIP_NONE_2));
    private static final String[] RING = {"..XXXX..", ".X....X.", "X......X", "X......X", "X......X", "X......X",
        ".X....X.", "..XXXX.."};

    /* Which utility the recovery asked for, for the next one of these that opens. */
    private static boolean securityNext;

    /** Says which utility the next setup opens on: how strictly it starts, or the startup disk. */
    public static void openNextOn(final boolean security) {
        securityNext = security;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.on("disks", () -> onDisks, to -> onDisks = to)
                .one("wanted", () -> wanted, to -> wanted = to, StartupSecurity.values())
                .number("at", () -> at, to -> at = to);
    }

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        final Dark d = DARK.get();
        c.down(0, 0, W, H, d.top(), d.foot());
        bar(c);
        c.fill(X + 3, Y + 5, WIDE, TALL, d.shade());
        c.box(X, Y, WIDE, TALL, d.window(), d.edge());
        c.fill(X + 8, Y + 7, 6, 6, d.close());
        c.fill(X + 18, Y + 7, 6, 6, d.line());
        c.fill(X + 28, Y + 7, 6, 6, d.line());
        c.answers(X + 6, Y + 5, 10, 10, setup::escape);
        final String title = words(onDisks ? HouseTexts.CHIP_DISK : HouseTexts.CHIP_SECURITY);
        HousePen.bold(c, title, X + (WIDE - HousePen.boldWidth(c, title, HousePen.SIZE)) / 2, Y + 7, d.title(),
                HousePen.SIZE);
        c.fill(X + 1, Y + 20, WIDE - 2, 1, d.line());
        final HousePen.Look plain = new HousePen.Look(d.card(), d.button(), d.ink());
        final HousePen.Look main = new HousePen.Look(d.accent(), d.accent(), d.card());
        if (onDisks) {
            disks(c, setup, plain, main);
        } else {
            security(c, setup, plain, main);
        }
    }

    @Override
    void pressed(final int key, final Setup setup) {
        final int way = key == GLFW.GLFW_KEY_DOWN ? 1 : key == GLFW.GLFW_KEY_UP ? -1 : 0;
        if (key == GLFW.GLFW_KEY_TAB) {
            onDisks = !onDisks;
        } else if (onDisks) {
            final int count = started(setup).size();
            if (way != 0 && count > 0) {
                at = Math.clamp(Math.max(0, at) + way, 0, count - 1);
            } else if (enter(key)) {
                restart(setup);
            }
        } else if (way != 0) {
            final StartupSecurity now = wanted == null ? setup.house().security() : wanted;
            wanted = StartupSecurity.byId(Math.clamp(now.id() + way, StartupSecurity.FULL.id(),
                    StartupSecurity.NONE.id()));
        } else if (enter(key)) {
            keep(setup);
        }
    }

    @Override
    public NetColours network() {
        final Dark d = DARK.get();
        return new NetColours(d.window(), d.card(), d.line(), d.accent(), d.card(), d.ink(), d.dim());
    }

    /* The bar along the top: the fruit, the recovery's menus and the clock. Utilities opens the other of the two. */
    private void bar(final SetupCanvas c) {
        final Dark d = DARK.get();
        c.fill(0, 0, W, 14, d.bar());
        HousePen.picture(c, FRUIT, FRUIT_SIZE, FRUIT_SIZE, 7.0f, 2.0f, 0.6f);
        HousePen.bold(c, words(HouseTexts.CHIP_RECOVERY), 26, 4, d.barInk(), HousePen.SIZE);
        int x = 80;
        final String other = words(onDisks ? HouseTexts.CHIP_SECURITY : HouseTexts.CHIP_DISK);
        HousePen.text(c, other, x, 4, 160, d.barInk());
        c.answers(x - 4, 0, HousePen.width(c, other) + 8, 14, () -> onDisks = !onDisks);
        HousePen.right(c, SetupPaint.time(), W - 8, 4, 60, d.barInk());
    }

    private void security(final SetupCanvas c, final Setup setup, final HousePen.Look plain,
                          final HousePen.Look main) {
        final Dark d = DARK.get();
        HousePen.picture(c, DISK, DISK_SIZE, DISK_SIZE, X + 16.0f, Y + 30.0f, 0.8f);
        final FirmwareStatePayload.Entry first = new HouseMachine(setup).first();
        HousePen.bold(c, c.cut(first == null ? words(HouseTexts.CHIP_NO_DISK) : HouseMachine.device(first), 270),
                X + 58, Y + 34, d.ink(), 1.0f);
        if (first != null) {
            HousePen.text(c, words(HouseTexts.CHIP_HOLDS.with(HouseMachine.holds(first), first.size())), X + 58,
                    Y + 46, 270, d.dim());
        }
        final StartupSecurity now = wanted == null ? setup.house().security() : wanted;
        for (int i = 0; i < LEVELS.size(); i++) {
            final Level level = LEVELS.get(i);
            final int y = Y + 70 + i * CARD_PITCH;
            final boolean on = level.security() == now;
            card(c, y, CARD_H, on, () -> wanted = level.security());
            HousePen.bold(c, words(level.name()), X + 40, y + 7, d.ink(), HousePen.SIZE);
            HousePen.text(c, words(level.about()), X + 40, y + 17, WIDE - 76, d.dim());
            HousePen.text(c, words(level.more()), X + 40, y + 26, WIDE - 76, d.dim());
        }
        HousePen.text(c, words(HouseTexts.CHIP_ABOUT), X + 16, Y + TALL - 31, WIDE - 32, d.dim());
        HousePen.button(c, words(HouseTexts.CHIP_CANCEL), X + WIDE - 122, Y + TALL - 24, 50, 15, plain, () -> {
            wanted = null;
            back(setup);
        });
        HousePen.button(c, words(HouseTexts.CHIP_OK), X + WIDE - 66, Y + TALL - 24, 50, 15, main, () -> keep(setup));
    }

    private void disks(final SetupCanvas c, final Setup setup, final HousePen.Look plain, final HousePen.Look main) {
        final Dark d = DARK.get();
        final List<FirmwareStatePayload.Entry> all = started(setup);
        final int chosen = Math.clamp(at, 0, Math.max(0, all.size() - 1));
        final int from = Math.clamp(chosen - MOST_DISKS + 1, 0, Math.max(0, all.size() - MOST_DISKS));
        for (int i = 0; i < Math.min(MOST_DISKS, all.size() - from); i++) {
            final int place = from + i;
            final FirmwareStatePayload.Entry e = all.get(place);
            final int y = Y + 30 + i * DISK_PITCH;
            card(c, y, DISK_PITCH - 3, place == chosen, () -> at = place);
            HousePen.picture(c, DISK, DISK_SIZE, DISK_SIZE, X + 38.0f, y + 2.0f, 0.45f);
            HousePen.bold(c, c.cut(HouseMachine.holds(e), 200), X + 62, y + 4, d.ink(), HousePen.SIZE);
            HousePen.text(c, HouseMachine.device(e) + (e.size().isEmpty() ? "" : ", " + e.size()), X + 62, y + 13,
                    WIDE - 90, d.dim());
        }
        if (all.isEmpty()) {
            HousePen.text(c, words(HouseTexts.CHIP_NO_DISK), X + 16, Y + 34, WIDE - 32, d.dim());
        }
        final boolean auto = setup.house().autoBoot();
        final int ty = Y + 166;
        c.box(X + 16, ty, 8, 8, auto ? d.accent() : d.card(), auto ? d.accent() : d.ring());
        HousePen.text(c, words(HouseTexts.CHIP_AUTO), X + 29, ty + 1, WIDE - 50, d.ink());
        c.answers(X + 16, ty, WIDE - 32, 9, () -> setup.autoBoot(!auto));
        HousePen.text(c, words(HouseTexts.CHIP_DISK_ABOUT), X + 16, Y + TALL - 31, WIDE - 32, d.dim());
        HousePen.button(c, words(HouseTexts.CHIP_CANCEL), X + WIDE - 122, Y + TALL - 24, 50, 15, plain,
                () -> back(setup));
        HousePen.button(c, words(HouseTexts.CHIP_RESTART), X + WIDE - 66, Y + TALL - 24, 50, 15, main,
                () -> restart(setup));
    }

    /* A choice's card, with its ring lit when it is the one made. */
    private static void card(final SetupCanvas c, final int y, final int h, final boolean on, final Runnable pressed) {
        final Dark d = DARK.get();
        c.box(X + 16, y, WIDE - 32, h, d.card(), on ? d.accent() : d.cardEdge());
        final int ring = on ? d.accent() : d.ring();
        final int top = y + 7;
        for (int row = 0; row < RING.length; row++) {
            for (int col = 0; col < RING[row].length(); col++) {
                if (RING[row].charAt(col) == 'X') {
                    c.fill(X + 24 + col, top + row, 1, 1, ring);
                }
            }
        }
        if (on) {
            c.fill(X + 26, top + 2, 4, 4, d.accent());
        }
        c.answers(X + 16, y, WIDE - 32, h, pressed);
    }

    private void keep(final Setup setup) {
        if (wanted != null) {
            setup.act(FirmwareActionPayload.ACTION_SECURITY, wanted.id());
            wanted = null;
        }
        onDisks = true;
    }

    /*
     * Leaves the utility, changing nothing: the machine starts as it would have, which with nothing on its disks is
     * the recovery the utility was opened from. It is no way out of the monitor.
     */
    private static void back(final Setup setup) {
        setup.act(FirmwareActionPayload.ACTION_RESET, 0L);
    }

    /* Starts from the one picked, and from then on when it is a disk, as the utility of that name does. */
    private void restart(final Setup setup) {
        final List<FirmwareStatePayload.Entry> all = started(setup);
        if (all.isEmpty()) {
            return;
        }
        final FirmwareStatePayload.Entry e = all.get(Math.clamp(at, 0, all.size() - 1));
        if (e.kind() == FirmwareStatePayload.KIND_DISK) {
            setup.act(FirmwareActionPayload.ACTION_SET_BOOT, e.ref());
        }
        setup.startNow(e, true);
    }

    private static List<FirmwareStatePayload.Entry> started(final Setup setup) {
        return setup.rows().stream().filter(FirmwareStatePayload.Entry::bootable).toList();
    }

    private static ResourceLocation picture(final String name) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/quince/" + name + ".png");
    }

    /** One of the ways it can start, and the two lines that say what it means. */
    private record Level(StartupSecurity security, TextKey name, TextKey about, TextKey more) {
    }

    /**
     * The recovery's colours: its ground at the top and at the foot, the bar over it and what is written there, the
     * window's shade, the window, its edge, its close button, its lines, its title, the ink, what matters less, a card,
     * its edge, the accent, a ring that is not lit, and a plain button's edge.
     */
    private record Dark(int top, int foot, int bar, int barInk, int shade, int window, int edge, int close, int line,
                        int title, int ink, int dim, int card, int cardEdge, int accent, int ring, int button) {
    }
}
