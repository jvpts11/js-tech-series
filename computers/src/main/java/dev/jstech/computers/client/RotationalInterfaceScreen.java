/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.NamedPeripheral;
import dev.jstech.computers.integration.create.RotationalInterface;
import dev.jstech.computers.integration.create.RotationalInterfaceMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.screen.CoreContainerScreen;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.COG_R;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.COG_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.COG_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.COMPUTER_LAMP_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.COMPUTER_LAMP_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.COMPUTER_W;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.COMPUTER_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.COMPUTER_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.DIAL_R;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.DIAL_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.DIAL_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.DRIVE_LABEL_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.FACE_H;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.FACE_W;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.FACE_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.FACE_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.GEARBOX_LABEL_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.GEARBOX_X1;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.HEIGHT;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.KNOB_LABEL_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.KNOB_R;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.KNOB_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.KNOB_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.LAMP_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.LAMP_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.LCD_H;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.LCD_W;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.LCD_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.LCD_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.METER_H;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.METER_LABEL_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.METER_LABEL_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.METER_W;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.METER_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.METER_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.MINUS_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.PLATE_H;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.PLATE_MOST;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.PLATE_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.PLATE_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.PLUS_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.READ_LABEL_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.ROCKER_H;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.ROCKER_LABEL_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.ROCKER_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.ROCKER_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.SCALE_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.SHAFT_X1;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.SHAFT_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.SIGN_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.TITLE_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.WHEELS;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.WHEELS_LABEL_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.WHEELS_LABEL_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.WHEELS_X;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.WHEELS_Y;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.WIDTH;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.onKnob;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.onRocker;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.upperHalf;
import static dev.jstech.computers.gui.layout.RotationalInterfaceLayout.wheelAt;

/**
 * A Rotational Interface's screen (computers/docs/design/implementation.md, "Create"): its steel face as designed.
 * The tachometer and the LCD show the speed its shaft turns at, the cog in the gearbox and the shaft out of it turn
 * with it, the meter shows the stress its network carries against its capacity, and the lamps say whether it drives,
 * reads, or the network is overstressed. Along the foot, its controls: the rocker between DRIVE and READ; the knob of
 * the speed it drives at, a click a notch, the wheel a single RPM; and the thumbwheels of the capacity it gives, a
 * click on a drum's upper half turning it up, on its lower half down. Its name is typed straight onto its plate.
 */
public final class RotationalInterfaceScreen extends CoreContainerScreen<RotationalInterfaceMenu> {

    private DeviceNamePlate name;

    /* The fastest the dial shows, either way, in RPM; a tick's share of a minute. */
    private static final double DIAL_MOST = RotationalInterface.MAX_SPEED;
    private static final double TICKS_A_MINUTE = 1200.0;
    /* The knob's travel either side of upright, in degrees, at the fastest. */
    private static final double KNOB_TRAVEL = 135.0;
    private static final List<IntegrationPanels.Mark> DIAL_MARKS = List.of(new IntegrationPanels.Mark(-256, "-2"),
            new IntegrationPanels.Mark(-128, "-1"), new IntegrationPanels.Mark(0, "0"),
            new IntegrationPanels.Mark(128, "1"), new IntegrationPanels.Mark(256, "2"));

    public RotationalInterfaceScreen(final RotationalInterfaceMenu menu, final Inventory inventory,
                                     final Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = HEIGHT;
    }

    @Override
    public boolean keyPressed(final int key, final int scan, final int mods) {
        return name.keyPressed(key, scan, mods) || super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(final char c, final int mods) {
        return name.charTyped(c, mods) || super.charTyped(c, mods);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            final int x = (int) mouseX - leftPos;
            final int y = (int) mouseY - topPos;
            final boolean fine = Screen.hasShiftDown();
            if (onRocker(x, y)) {
                sendButton(y < ROCKER_Y + ROCKER_H / 2 ? RotationalInterfaceMenu.BUTTON_DRIVE
                        : RotationalInterfaceMenu.BUTTON_READ);
                return true;
            }
            if (onKnob(x, y)) {
                sendButton(x < KNOB_X ? (fine ? RotationalInterfaceMenu.BUTTON_SLOWER_FINE
                        : RotationalInterfaceMenu.BUTTON_SLOWER) : (fine ? RotationalInterfaceMenu.BUTTON_FASTER_FINE
                        : RotationalInterfaceMenu.BUTTON_FASTER));
                return true;
            }
            final int wheel = wheelAt(x, y);
            if (wheel >= 0) {
                sendButton((upperHalf(y) ? RotationalInterfaceMenu.BUTTON_WHEEL_UP
                        : RotationalInterfaceMenu.BUTTON_WHEEL_DOWN) + wheel);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX,
                                 final double scrollY) {
        final int x = (int) mouseX - leftPos;
        final int y = (int) mouseY - topPos;
        if (scrollY != 0 && onKnob(x, y)) {
            sendButton(scrollY > 0 ? RotationalInterfaceMenu.BUTTON_FASTER_FINE
                    : RotationalInterfaceMenu.BUTTON_SLOWER_FINE);
            return true;
        }
        final int wheel = wheelAt(x, y);
        if (scrollY != 0 && wheel >= 0) {
            sendButton((scrollY > 0 ? RotationalInterfaceMenu.BUTTON_WHEEL_UP
                    : RotationalInterfaceMenu.BUTTON_WHEEL_DOWN) + wheel);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    /** The middle of the rocker's half for DRIVE, or for READ, on the screen, for a test to click. */
    public int[] rockerCentre(final boolean drive) {
        return new int[] {leftPos + ROCKER_X + 7, topPos + ROCKER_Y + (drive ? ROCKER_H / 4 : 3 * ROCKER_H / 4)};
    }

    /** The middle of the knob's half that slows it, or speeds it, on the screen, for a test to click. */
    public int[] knobSide(final boolean faster) {
        return new int[] {leftPos + KNOB_X + (faster ? KNOB_R / 2 : -KNOB_R / 2), topPos + KNOB_Y};
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
        name = new DeviceNamePlate(font, leftPos + PLATE_X + 8, topPos + PLATE_Y + 2, PLATE_MOST - 16, PLATE_H - 3,
                menu, GameText.resolve(RotationalInterface.DEFAULT_NAME), name);
        addWidget(name.widget());
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        final MachineArt.Colours art = MachineArt.PALETTE.get();
        final RotationalInterface rotation = menu.rotation();
        MachineArt.window(g, x, y, x + WIDTH, y + HEIGHT, 0, 0);
        Draw.text(g, font, title, x + TITLE_X, y + TITLE_Y, art.title());
        IntegrationPanels.face(g, IntegrationPanels.RI_FACE, x + FACE_X, y + FACE_Y, FACE_W, FACE_H);
        name.plate(g, font, x + PLATE_X, y + PLATE_Y, PLATE_MOST);
        computer(g, x, y);
        IntegrationPanels.lampLabel(g, font, x + LAMP_X[0], y + LAMP_Y, art.lampWait(), rotation.drives(),
                GameText.resolve(IntegrationScreenTexts.DRIVE));
        IntegrationPanels.lampLabel(g, font, x + LAMP_X[1], y + LAMP_Y, art.lampRun(), !rotation.drives(),
                GameText.resolve(IntegrationScreenTexts.READ));
        IntegrationPanels.lampLabel(g, font, x + LAMP_X[2], y + LAMP_Y, art.lampFault(), rotation.overstressed(),
                GameText.resolve(IntegrationScreenTexts.OVER));
        tachometer(g, x, y, rotation.speed());
        gearbox(g, x, y, rotation.speed(), partialTick);
        stress(g, x, y, rotation.stress(), rotation.networkCapacity());
        controls(g, x, y, rotation);
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
        /* Every word is engraved on the face as it is drawn. */
    }

    /* The computer it hangs from: its lamp lit while it is linked, its name engraved beside it. */
    private void computer(final GuiGraphics g, final int x, final int y) {
        final NamedPeripheral peripheral = menu.peripheral();
        final boolean live = peripheral.live();
        MachineArt.lamp(g, x + COMPUTER_LAMP_X, y + COMPUTER_LAMP_Y, MachineArt.PALETTE.get().lampRun(), live);
        final String words = live ? computerName() : GameText.resolve(IntegrationScreenTexts.NO_COMPUTER);
        MachineArt.engrave(g, font, MachineArt.fit(font, words.toUpperCase(Locale.ROOT), COMPUTER_W),
                x + COMPUTER_X, y + COMPUTER_Y, false);
    }

    /* The tachometer: its numbers, its needle on the speed, its hub, the light on its glass; the LCD under it. */
    private void tachometer(final GuiGraphics g, final int x, final int y, final int speed) {
        final int ink = IntegrationPanels.INSTRUMENTS.get().ink();
        IntegrationPanels.dialNumbers(g, font, x + DIAL_X, y + DIAL_Y, DIAL_R, -DIAL_MOST, DIAL_MOST, DIAL_MARKS);
        MachineArt.textCentred(g, font, GameText.resolve(IntegrationScreenTexts.HUNDREDS), x + DIAL_X, y + SCALE_Y,
                ink);
        IntegrationPanels.needle(g, x + DIAL_X, y + DIAL_Y, IntegrationPanels.dialAngle(speed, -DIAL_MOST,
                DIAL_MOST), DIAL_R - 6);
        IntegrationPanels.hub(g, x + DIAL_X, y + DIAL_Y);
        IntegrationPanels.roundShine(g, x + DIAL_X, y + DIAL_Y, DIAL_R - 4);
        final String rpm = (speed > 0 ? "+" : "") + speed;
        MachineArt.lcd(g, font, x + LCD_X, y + LCD_Y, LCD_W, LCD_H,
                List.of(GameText.resolve(IntegrationScreenTexts.RPM.with(rpm))), true, true);
    }

    /* The cog in the gearbox's window and the shaft out of it, turning at the speed, and the collar where it leaves. */
    private void gearbox(final GuiGraphics g, final int x, final int y, final int speed, final float partialTick) {
        final double turns = minecraft == null || minecraft.level == null ? 0.0
                : (minecraft.level.getGameTime() + partialTick) * speed / TICKS_A_MINUTE;
        IntegrationPanels.cog(g, x + COG_X, y + COG_Y, COG_R, turns * 2 * Math.PI, 10);
        MachineArt.engrave(g, font, GameText.resolve(IntegrationScreenTexts.GEARBOX), x + COG_X, y + GEARBOX_LABEL_Y,
                true);
        IntegrationPanels.shaft(g, x + GEARBOX_X1, x + SHAFT_X1, y + SHAFT_Y, (int) Math.floor(turns * 20));
        IntegrationPanels.collar(g, x + GEARBOX_X1, y + SHAFT_Y - 3, y + SHAFT_Y + 9);
    }

    /* The stress meter, scaled to the network's capacity in thousands of su. */
    private void stress(final GuiGraphics g, final int x, final int y, final long stress, final long capacity) {
        final long top = Math.max(1L, Math.max(capacity, stress));
        final List<String> marks = new ArrayList<>();
        for (int i = 0; i <= 4; i++) {
            marks.add(thousands(top * i / 4));
        }
        MachineArt.engrave(g, font, GameText.resolve(IntegrationScreenTexts.STRESS_KSU), x + METER_LABEL_X,
                y + METER_LABEL_Y, true);
        MachineArt.panelMeter(g, font, x + METER_X, y + METER_Y, METER_W, METER_H, (double) stress / top, marks,
                true);
    }

    /* The rocker, the speed's knob and the capacity's thumbwheels, with their words. */
    private void controls(final GuiGraphics g, final int x, final int y, final RotationalInterface rotation) {
        MachineArt.rocker(g, x + ROCKER_X, y + ROCKER_Y, rotation.drives());
        MachineArt.engrave(g, font, GameText.resolve(IntegrationScreenTexts.DRIVE), x + ROCKER_LABEL_X,
                y + DRIVE_LABEL_Y, false);
        MachineArt.engrave(g, font, GameText.resolve(IntegrationScreenTexts.READ), x + ROCKER_LABEL_X,
                y + READ_LABEL_Y, false);
        final double angle = Math.toRadians(90 - rotation.targetSpeed() / DIAL_MOST * KNOB_TRAVEL);
        IntegrationPanels.knob(g, x + KNOB_X, y + KNOB_Y, KNOB_R, angle);
        MachineArt.engrave(g, font, GameText.resolve(IntegrationScreenTexts.SPEED), x + KNOB_X, y + KNOB_LABEL_Y,
                true);
        MachineArt.engrave(g, font, "-", x + MINUS_X, y + SIGN_Y, false);
        MachineArt.engrave(g, font, "+", x + PLUS_X, y + SIGN_Y, false);
        final long shown = Math.min(rotation.capacity(), (long) Math.pow(10, WHEELS) - 1);
        IntegrationPanels.thumbwheels(g, font, x + WHEELS_X, y + WHEELS_Y,
                String.format(Locale.ROOT, "%0" + WHEELS + "d", shown));
        MachineArt.engrave(g, font, GameText.resolve(IntegrationScreenTexts.CAPACITY_SU), x + WHEELS_LABEL_X,
                y + WHEELS_LABEL_Y, true);
    }

    /* The computer it hangs from, by the name a player gave it, or by what it is. */
    private String computerName() {
        if (!menu.opening().computerName().isEmpty()) {
            return menu.opening().computerName();
        }
        if (!menu.opening().computerKind().isEmpty()) {
            return Component.translatable(menu.opening().computerKind()).getString();
        }
        return "";
    }

    /* An amount of su in thousands, as the meter's scale writes it: 0, .5, 1, 1.5, 2. */
    private static String thousands(final long su) {
        final String written = String.format(Locale.ROOT, "%.1f", su / 1000.0);
        final String whole = written.endsWith(".0") ? written.substring(0, written.length() - 2) : written;
        return whole.startsWith("0.") ? whole.substring(1) : whole;
    }
}
