/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.menu.NamedDeviceMenu;
import dev.jstech.computers.operation.payload.RenameDevicePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.text.GameText;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * A named device's name where its screen shows it, typed straight in: on an aluminium plate on a steel face, or in a
 * window's title. A click on it starts typing; what is typed goes to the server as it is typed and is taken as the
 * screen closes, as every named device's name is.
 */
final class DeviceNamePlate {

    private final NameField field;
    private final String defaultName;

    private static final long CARET_BLINK_MILLIS = 500L;
    /* A plate's text starts this far in, past its screw, and leaves as much at its other end. */
    private static final int PLATE_INSET = 8;

    /**
     * A name on a plate or a title at ({@code x}, {@code y}), {@code width} wide, {@code height} tall; {@code before}
     * is the one the screen had until it laid itself out again, whose typed name it goes on with, or null.
     */
    DeviceNamePlate(final Font font, final int x, final int y, final int width, final int height,
                    final NamedDeviceMenu menu, final String defaultName, @Nullable final DeviceNamePlate before) {
        this.defaultName = defaultName;
        this.field = new NameField(font, x, y, width, height, GameText.component(IntegrationScreenTexts.NAME_FIELD),
                NamedDeviceMenu.MAX_NAME,
                NameField.startingWith(before == null ? null : before.field, menu.opening().name()),
                typed -> PacketDistributor.sendToServer(new RenameDevicePayload(menu.devicePos(), typed)));
    }

    /** The widget to hand to the screen, so the click that starts typing reaches it. */
    EditBox widget() {
        return field.widget();
    }

    /** Gives a key to the name while it is typed; false when it is not. */
    boolean keyPressed(final int key, final int scan, final int mods) {
        return field.keyPressed(key, scan, mods);
    }

    /** Gives a typed character to the name while it is typed; false when it is not. */
    boolean charTyped(final char c, final int mods) {
        return field.charTyped(c, mods);
    }

    /** The name as it is now: what is typed, or the device's word for it while nothing is. */
    String shown() {
        final String typed = field.value().strip();
        return typed.isEmpty() ? defaultName : typed;
    }

    /** The name in capitals on an aluminium plate at ({@code x}, {@code y}), at most {@code most} wide. */
    void plate(final GuiGraphics g, final Font font, final int x, final int y, final int most) {
        final MachineArt.Colours c = MachineArt.PALETTE.get();
        final String text = MachineArt.fit(font, shown().toUpperCase(Locale.ROOT), most - 2 * PLATE_INSET);
        MachineArt.plate(g, font, x, y, text, c.aluminium(), c.plateInk());
        if (caretShown()) {
            final String before = field.value().substring(0, Math.min(field.value().length(),
                    field.widget().getCursorPosition())).toUpperCase(Locale.ROOT);
            final int caret = x + PLATE_INSET + Math.min(MachineArt.width(font, before), most - 2 * PLATE_INSET);
            MachineArt.vline(g, caret, y + 2, y + 10, c.plateInk());
        }
    }

    /** The name in the game's font where a window's title goes, in {@code colour}. */
    void title(final GuiGraphics g, final Font font, final int x, final int y, final int room, final int colour) {
        final String text = font.plainSubstrByWidth(shown(), room);
        Draw.text(g, font, text, x, y, colour);
        if (caretShown()) {
            final String before = field.value().substring(0, Math.min(field.value().length(),
                    field.widget().getCursorPosition()));
            final int caret = x + Math.min(font.width(before), room);
            MachineArt.vline(g, caret, y - 1, y + 9, colour);
        }
    }

    private boolean caretShown() {
        return field.widget().isFocused() && Util.getMillis() / CARET_BLINK_MILLIS % 2 == 0;
    }
}
