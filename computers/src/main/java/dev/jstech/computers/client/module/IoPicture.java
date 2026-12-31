/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.module;

import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.gui.layout.ModuleWindowLayout;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.window.IoReadings;
import dev.jstech.computers.mainframe.window.ModuleWindowTexts;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

/** The I/O Module's front: its two bays, the first one's tray toward the player when it is out, and its ports. */
final class IoPicture {

    /* What each part in a bay is called on its plate. */
    private static final Map<BayDriveSpec.Kind, TextKey> NAMES = Map.of(BayDriveSpec.Kind.CD, ModuleWindowTexts.CD,
            BayDriveSpec.Kind.DVD, ModuleWindowTexts.DVD, BayDriveSpec.Kind.BLU_RAY, ModuleWindowTexts.BLU_RAY,
            BayDriveSpec.Kind.HOT_SWAP, ModuleWindowTexts.HOT_SWAP);
    private static final Box FIRST_EJECT = new Box(134, 19, 10, 6);
    private static final Box SECOND_EJECT = new Box(138, 88, 10, 6);
    private static final int FRONT_RIGHT = 150;
    private static final int SECOND_Y = 85;

    private IoPicture() {
    }

    static void draw(final ModuleCanvas c) {
        if (!(c.menu().module() instanceof IoModuleBlockEntity module)) {
            return;
        }
        first(c, module);
        second(c, module);
        ports(c, module);
        c.plate(160, 82, 54, c.say(ModuleWindowTexts.PERIPHERALS));
        final boolean wired = module.jumper() != null;
        c.small(c.cut(c.say(wired ? ModuleWindowTexts.TO_THE_CONSOLE : ModuleWindowTexts.PORT_FREE), 76), 161, 93,
                wired ? c.words() : c.faint());
    }

    /* The eject button of the drive in bay {@code bay}: where the screen looks for a press. */
    static Box eject(final int bay) {
        return bay == 0 ? FIRST_EJECT : SECOND_EJECT;
    }

    private static void first(final ModuleCanvas c, final IoModuleBlockEntity module) {
        final ModuleInk.Shared ink = ModuleInk.shared();
        final BayDriveSpec.Kind kind = module.kind(0);
        c.fill(8, 8, FRONT_RIGHT, 30, c.vintage() ? JsTechTheme.track() : ink.front());
        c.frame(8, 8, FRONT_RIGHT, 30, c.steel(0.3));
        c.fill(14, 17, 118, 19, ink.foot());
        c.plate(12, 10, 52, name(kind, 0));
        if (kind == null) {
            return;
        }
        c.lamp(126, 20, module.works(0) ? JsTechTheme.amber() : JsTechTheme.green(), !module.works(0) || c.blink());
        if (kind.reads() == null) {
            // A disk's caddy, always at hand.
            c.seat(ModuleWindowLayout.TRAY_X, ModuleWindowLayout.TRAY_Y, SeatKind.DISK, module.held(0).isEmpty());
            what(c, module.held(0), ModuleWindowLayout.TRAY_X + 22, ModuleWindowLayout.TRAY_Y + 6, 60);
            return;
        }
        button(c, 0);
        if (!module.tray(0).isOpen()) {
            what(c, module.held(0), 14, 22, 104);
            return;
        }
        c.fill(24, 30, 124, 58, c.vintage() ? c.metal().board() : ink.tray());
        c.frame(24, 30, 124, 58, c.or(ink.trayEdge()));
        c.fill(24, 56, 124, 60, c.vintage() ? c.steel(0.1) : ink.front());
        c.seat(ModuleWindowLayout.TRAY_X, ModuleWindowLayout.TRAY_Y, SeatKind.BAY, module.held(0).isEmpty());
        what(c, module.held(0), ModuleWindowLayout.TRAY_X + 20, ModuleWindowLayout.TRAY_Y + 6, 36);
    }

    private static void second(final ModuleCanvas c, final IoModuleBlockEntity module) {
        final BayDriveSpec.Kind kind = module.kind(1);
        c.plate(12, SECOND_Y, 62, name(kind, 1));
        if (kind == null) {
            return;
        }
        final boolean shut = kind.reads() != null && !module.tray(1).isOpen();
        if (kind.reads() != null) {
            button(c, 1);
            c.lamp(150, 89, module.works(1) ? JsTechTheme.amber() : JsTechTheme.green(),
                    !module.works(1) || c.blink());
        }
        if (shut) {
            what(c, module.held(1), 78, SECOND_Y + 2, 56);
            return;
        }
        c.seat(ModuleWindowLayout.SECOND_BAY_X, ModuleWindowLayout.SECOND_BAY_Y, kind.reads() == null ? SeatKind.DISK
                : SeatKind.BAY, module.held(1).isEmpty());
        what(c, module.held(1), 78, SECOND_Y + 2, 38);
    }

    private static void ports(final ModuleCanvas c, final IoModuleBlockEntity module) {
        c.plate(160, 8, 20, c.say(ModuleWindowTexts.USB));
        for (int port = 0; port < module.ports(); port++) {
            final int x = ModuleWindowLayout.PORT_X + port % 2 * ModuleWindowLayout.PORT_PITCH_X;
            final int y = ModuleWindowLayout.PORT_Y + port / 2 * ModuleWindowLayout.PORT_PITCH_Y;
            final ItemStack stick = module.stick(port);
            c.seat(x, y, SeatKind.BAY, stick.isEmpty());
            final TextKey says = stick.isEmpty() ? ModuleWindowTexts.PORT_FREE
                    : stick.getItem() instanceof ColdkeyItem ? ModuleWindowTexts.PORT_KEY
                    : IoReadings.holdsSystem(stick) ? ModuleWindowTexts.PORT_SYSTEM
                    : ModuleWindowTexts.PORT_FILES;
            c.small(c.cut(c.say(says), 36), x, y + 19, stick.isEmpty() ? c.faint() : c.words());
        }
        if (module.ports() == 0) {
            c.small(c.say(ModuleWindowTexts.NONE), 184, 10, c.faint());
        }
    }

    private static void button(final ModuleCanvas c, final int bay) {
        final Box at = eject(bay);
        c.fill(at.x(), at.y(), at.x() + at.w(), at.y() + at.h(), c.or(ModuleInk.shared().button()));
    }

    /* What a bay holds, by the system on it or by its own name, or that it is empty. */
    private static void what(final ModuleCanvas c, final ItemStack held, final int x, final int y, final int w) {
        final OsDef system = IoReadings.holdsSystem(held) ? OsRegistry.getOs(MediaItem.payload(held)) : null;
        final String words = held.isEmpty() ? c.say(ModuleWindowTexts.EMPTY)
                : system != null ? system.displayName() : held.getHoverName().getString();
        c.small(c.cut(words, w), x, y, held.isEmpty() ? c.faint() : c.words());
    }

    private static String name(final BayDriveSpec.Kind kind, final int bay) {
        return GameText.resolve(ModuleWindowTexts.BAY_KIND.with(bay + 1,
                (kind == null ? ModuleWindowTexts.BLANK_BAY : NAMES.get(kind)).text()));
    }
}
