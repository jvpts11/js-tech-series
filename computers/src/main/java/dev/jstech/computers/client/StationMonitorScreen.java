/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.integration.create.StationMonitorBlockEntity;
import dev.jstech.computers.integration.create.StationMonitorMenu;
import dev.jstech.computers.integration.create.StationReport;
import dev.jstech.core.client.gui.screen.CoreContainerScreen;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

import static dev.jstech.computers.gui.layout.StationMonitorLayout.BOARD_CHARS;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.BOARD_X;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.BOARD_Y;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.CARDS;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.CARD_PITCH;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.CARD_W;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.CARD_X;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.CARD_Y;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.EDIT_H;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.EDIT_W;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.EDIT_X;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.EDIT_Y;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.FACE_H;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.FACE_W;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.FACE_X;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.FACE_Y;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.HEIGHT;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.HOLD_X;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.LEVER_Y;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.SEND_X;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.TITLE_X;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.TRAIN_X;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.TRAIN_Y;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.WIDTH;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.onEdit;
import static dev.jstech.computers.gui.layout.StationMonitorLayout.onLever;

/**
 * A Station Monitor's screen (computers/docs/design/implementation.md, "Create"): its station's planked board as
 * designed. The departure board shows the station's name and the next two trains, where each goes and when it comes;
 * the train standing at the platform is drawn there; under it, the schedule of the train shown (the one at the
 * platform, or the next) as Create's cards, the current one marked. The HOLD lever holds that train at the platform or
 * lets it go, SEND sends the train at the platform on, Edit opens its schedule in Create's editor. The monitor's name
 * is typed straight into the window's title.
 */
public final class StationMonitorScreen extends CoreContainerScreen<StationMonitorMenu> {

    private DeviceNamePlate name;

    /* The board's columns: a train's name, where it goes, when it comes; a tick's share of a second. */
    private static final int NAME_CHARS = 12;
    private static final int DESTINATION_CHARS = 10;
    private static final int ETA_CHARS = 5;
    private static final int TICKS_A_SECOND = 20;
    private static final int SECONDS_A_MINUTE = 60;
    /* How wide the title's name may run. */
    private static final int TITLE_ROOM = 200;

    public StationMonitorScreen(final StationMonitorMenu menu, final Inventory inventory, final Component title) {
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
            if (onLever(HOLD_X, x, y)) {
                sendButton(StationMonitorMenu.BUTTON_HOLD);
                return true;
            }
            if (onLever(SEND_X, x, y)) {
                sendButton(StationMonitorMenu.BUTTON_SEND);
                return true;
            }
            if (onEdit(x, y)) {
                sendButton(StationMonitorMenu.BUTTON_EDIT);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** The middle of the HOLD lever, or of the SEND lever, on the screen, for a test to click. */
    public int[] leverCentre(final boolean hold) {
        return new int[] {leftPos + (hold ? HOLD_X : SEND_X) + 7, topPos + LEVER_Y + 14};
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
        name = new DeviceNamePlate(font, leftPos + TITLE_X, topPos + TITLE_Y, TITLE_ROOM, 9, menu,
                GameText.resolve(StationMonitorBlockEntity.DEFAULT_NAME), name);
        addWidget(name.widget());
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        final StationReport report = menu.report();
        final StationReport.Train shown = StationMonitorMenu.shown(report);
        MachineArt.window(g, x, y, x + WIDTH, y + HEIGHT, 0, 0);
        name.title(g, font, x + TITLE_X, y + TITLE_Y, TITLE_ROOM, MachineArt.PALETTE.get().title());
        IntegrationPanels.face(g, IntegrationPanels.STATION_FACE, x + FACE_X, y + FACE_Y, FACE_W, FACE_H);
        board(g, x, y, report);
        final StationReport.Train standing = report.atPlatform();
        if (standing != null) {
            IntegrationPanels.train(g, x + TRAIN_X, y + TRAIN_Y, standing.carriages());
        }
        schedule(g, x, y, shown);
        IntegrationPanels.lever(g, font, x + HOLD_X, y + LEVER_Y, shown != null && shown.held(),
                GameText.resolve(IntegrationScreenTexts.HOLD));
        IntegrationPanels.lever(g, font, x + SEND_X, y + LEVER_Y, false,
                GameText.resolve(IntegrationScreenTexts.SEND));
        IntegrationPanels.steelButton(g, font, x + EDIT_X, y + EDIT_Y, EDIT_W, EDIT_H,
                GameText.resolve(IntegrationScreenTexts.EDIT), hover(mouseX, mouseY, EDIT_X, EDIT_Y, EDIT_W, EDIT_H));
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
        /* Every word is on the board as it is drawn. */
    }

    /* The departure board: the station's name, then a line for each of the next two trains. */
    private void board(final GuiGraphics g, final int x, final int y, final StationReport report) {
        final IntegrationPanels.Station c = IntegrationPanels.STATION.get();
        IntegrationPanels.flaps(g, font, x + BOARD_X, y + BOARD_Y[0], fit(report.station(), BOARD_CHARS),
                c.flapWhite());
        final List<StationReport.Train> trains = report.trains();
        if (trains.isEmpty()) {
            IntegrationPanels.flaps(g, font, x + BOARD_X, y + BOARD_Y[1],
                    fit(GameText.resolve(IntegrationScreenTexts.NO_TRAINS), BOARD_CHARS), c.flapInk());
            return;
        }
        for (int i = 0; i < Math.min(2, trains.size()); i++) {
            final int colour = i == 0 ? c.flapInk() : MachineArt.mix(c.flapInk(), c.flap(), 0.4);
            IntegrationPanels.flaps(g, font, x + BOARD_X, y + BOARD_Y[i + 1], line(trains.get(i)), colour);
        }
    }

    /* A train's line on the board: its name, where it goes, when it comes. */
    private static String line(final StationReport.Train train) {
        final String eta = train.atPlatform() ? GameText.resolve(IntegrationScreenTexts.NOW) : clock(train.etaTicks());
        final String text = pad(train.name(), NAME_CHARS) + " " + pad(train.destination(), DESTINATION_CHARS) + " "
                + " ".repeat(Math.max(0, ETA_CHARS - eta.length())) + eta;
        return fit(text, BOARD_CHARS);
    }

    /* The shown train's schedule as Create's cards, from the one before the current, or a word when there is none. */
    private void schedule(final GuiGraphics g, final int x, final int y, final StationReport.Train shown) {
        if (shown == null || shown.steps().isEmpty()) {
            IntegrationPanels.card(g, font, x + CARD_X, y + CARD_Y, CARD_W, false,
                    GameText.resolve(IntegrationScreenTexts.NO_SCHEDULE), false, true);
            return;
        }
        final List<StationReport.Step> steps = shown.steps();
        int current = 0;
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).current()) {
                current = i;
            }
        }
        final int first = Math.max(0, Math.min(current - 1, steps.size() - CARDS));
        for (int i = 0; i < CARDS && first + i < steps.size(); i++) {
            final StationReport.Step step = steps.get(first + i);
            IntegrationPanels.card(g, font, x + CARD_X, y + CARD_Y + i * CARD_PITCH, CARD_W, step.travel(),
                    step.what(), step.current(), step.done());
        }
    }

    /* Ticks as the board writes a wait: minutes and seconds. */
    private static String clock(final int ticks) {
        final int seconds = Math.max(0, ticks) / TICKS_A_SECOND;
        return String.format(Locale.ROOT, "%d:%02d", seconds / SECONDS_A_MINUTE, seconds % SECONDS_A_MINUTE);
    }

    private static String pad(final String text, final int chars) {
        final String cut = fit(text, chars);
        return cut + " ".repeat(chars - cut.length());
    }

    /* As much of {@code text} in capitals as fits {@code chars} flaps. */
    private static String fit(final String text, final int chars) {
        final String upper = text.toUpperCase(Locale.ROOT);
        return upper.length() <= chars ? upper : upper.substring(0, chars);
    }
}
