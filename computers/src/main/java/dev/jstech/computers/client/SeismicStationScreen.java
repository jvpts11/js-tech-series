/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import static dev.jstech.computers.gui.layout.SeismicStationLayout.BUTTON_H;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.BUTTON_W;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.BUTTON_X;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.BUTTON_Y;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.CAPTION_DY;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.COLUMN_W;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.HEADER_Y;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.LEFT_X;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.MARGIN;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.MIDDLE_H;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.MIDDLE_Y;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.RIGHT_X;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.ROW_PITCH;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.STRIP_H;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.STRIP_W;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.STRIP_Y;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.TOP_H;
import static dev.jstech.computers.gui.layout.SeismicStationLayout.TOP_Y;

import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.gui.layout.SeismicStationLayout;
import dev.jstech.computers.menu.SeismicStationMenu;
import dev.jstech.computers.seismic.SeismicReach;
import dev.jstech.computers.supercomputer.SupercomputerTexts;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/**
 * A Seismic Survey Station's window, as approved: its title and the name it is shown by; its name, shown name,
 * address and place; the squares it may survey, each with what it needs, the chosen one picked; the supercomputers it
 * may image on, each with its nodes, its speed and whether it is enough, the chosen one picked; the survey under way
 * and START or STOP; and below, its network, its last survey and its geophones. In the series' dark machine look.
 */
public class SeismicStationScreen extends AbstractComputerScreen<SeismicStationMenu> {

    /* How far apart the two lines a value of the strip may take are. */
    private static final int STRIP_PITCH = 8;

    public SeismicStationScreen(final SeismicStationMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = SeismicStationLayout.WIDTH;
        this.imageHeight = SeismicStationLayout.HEIGHT;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (button == 0) {
            final int mx = (int) mouseX;
            final int my = (int) mouseY;
            for (int i = 0; i < SeismicStationLayout.SIDES; i++) {
                if (hover(mx, my, RIGHT_X, SeismicStationLayout.rowY(TOP_Y, i), COLUMN_W, ROW_PITCH)) {
                    sendButton(SeismicStationMenu.BUTTON_SIDE + i);
                    return true;
                }
            }
            for (int i = 0; i < SeismicStationLayout.MACHINES; i++) {
                if (hover(mx, my, LEFT_X, SeismicStationLayout.rowY(MIDDLE_Y, i), COLUMN_W, ROW_PITCH)) {
                    sendButton(SeismicStationMenu.BUTTON_MACHINE + i);
                    return true;
                }
            }
            if (hover(mx, my, BUTTON_X, BUTTON_Y, BUTTON_W, BUTTON_H)) {
                sendButton(SeismicStationMenu.BUTTON_START);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    /** The station's own era, whose skin its window wears. */
    @Override
    @Nullable
    protected Era screenEra() {
        return HardwareEra.STANDARD;
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        final SeismicStationBlockEntity station = menu.station();
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        JsTechTheme.headerBar(g, x + MARGIN, y + HEADER_Y, imageWidth - 2 * MARGIN);
        JsTechTheme.text(g, font, GameText.resolve(SeismicTexts.TITLE), x + MARGIN + 4, y + HEADER_Y + 4,
                JsTechTheme.accent());
        final String shownName = station.shown().isBlank() ? station.hostname() : station.shown();
        final String header = font.plainSubstrByWidth(shownName.toUpperCase(Locale.ROOT), 120);
        JsTechTheme.text(g, font, header, x + imageWidth - MARGIN - 4 - font.width(header), y + HEADER_Y + 4,
                JsTechTheme.amber());
        stationBox(g, x, y, station);
        reachBox(g, x, y, station, mouseX, mouseY);
        machinesBox(g, x, y, station, mouseX, mouseY);
        surveyBox(g, x, y, station, mouseX, mouseY);
        strip(g, x, y, station);
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
    }

    private void stationBox(final GuiGraphics g, final int x, final int y, final SeismicStationBlockEntity station) {
        caption(g, x + LEFT_X, y + TOP_Y, COLUMN_W, TOP_H, SeismicTexts.THIS_STATION.text());
        int line = 0;
        row(g, x, y, LEFT_X, SeismicStationLayout.rowY(TOP_Y, line++), SeismicTexts.NAME.text(), station.hostname());
        // One nobody gave a name is shown by its own, which the row above says already.
        if (!station.shown().isBlank()) {
            row(g, x, y, LEFT_X, SeismicStationLayout.rowY(TOP_Y, line++), SeismicTexts.SHOWN_AS.text(),
                    station.shown());
        }
        // Its address is its hostname and its network's zone, too long to share a row with its caption.
        row(g, x, y, LEFT_X, SeismicStationLayout.rowY(TOP_Y, line++), SeismicTexts.ADDRESS.text(), "");
        JsTechTheme.textS(g, font, font.plainSubstrByWidth(station.address(), (COLUMN_W - 12) * 4 / 3),
                x + LEFT_X + 6, y + SeismicStationLayout.rowY(TOP_Y, line++), JsTechTheme.text());
        row(g, x, y, LEFT_X, SeismicStationLayout.rowY(TOP_Y, line), SeismicTexts.AT.text(),
                station.getBlockPos().getX() + " " + station.getBlockPos().getY() + " "
                        + station.getBlockPos().getZ());
    }

    private void reachBox(final GuiGraphics g, final int x, final int y, final SeismicStationBlockEntity station,
                          final int mouseX, final int mouseY) {
        caption(g, x + RIGHT_X, y + TOP_Y, COLUMN_W, TOP_H, SeismicTexts.REACH.text());
        final boolean exa = station.machines().stream().anyMatch(row -> row.length > 4 && "1".equals(row[4]));
        for (int i = 0; i < SeismicReach.SIDES.size(); i++) {
            final int side = SeismicReach.SIDES.get(i);
            final int rowY = SeismicStationLayout.rowY(TOP_Y, i);
            picked(g, x + RIGHT_X + 2, y + rowY - 2, COLUMN_W - 4, ROW_PITCH, i == station.sideIndex(),
                    hover(mouseX, mouseY, RIGHT_X, rowY, COLUMN_W, ROW_PITCH));
            final Text needs = SeismicReach.needsExa(side) ? SeismicTexts.NEEDS_EXA.text()
                    : SeismicTexts.NEEDS.with(SeismicReach.nodesFor(side));
            final int colour = SeismicReach.needsExa(side) && !exa ? JsTechTheme.red() : JsTechTheme.text();
            JsTechTheme.textS(g, font, GameText.resolve(SeismicTexts.SIDE.with(side, side)), x + RIGHT_X + 6, y + rowY,
                    colour);
            JsTechTheme.textS(g, font, GameText.resolve(needs), x + RIGHT_X + 48, y + rowY, JsTechTheme.dim());
        }
    }

    private void machinesBox(final GuiGraphics g, final int x, final int y, final SeismicStationBlockEntity station,
                             final int mouseX, final int mouseY) {
        caption(g, x + LEFT_X, y + MIDDLE_Y, COLUMN_W, MIDDLE_H, SeismicTexts.IMAGED_ON.text());
        final List<String[]> rows = station.machines();
        if (rows.isEmpty()) {
            JsTechTheme.textS(g, font, GameText.resolve(SeismicTexts.NO_MACHINE), x + LEFT_X + 6,
                    y + SeismicStationLayout.rowY(MIDDLE_Y, 0), JsTechTheme.dim());
            return;
        }
        final int goesTo = goesTo(station.machine(), rows);
        for (int i = 0; i < Math.min(rows.size(), SeismicStationLayout.MACHINES); i++) {
            final String[] row = rows.get(i);
            final int rowY = SeismicStationLayout.rowY(MIDDLE_Y, i);
            picked(g, x + LEFT_X + 2, y + rowY - 2, COLUMN_W - 4, ROW_PITCH, i == goesTo,
                    hover(mouseX, mouseY, LEFT_X, rowY, COLUMN_W, ROW_PITCH));
            final boolean enough = enough(row);
            final double flops = row.length > 3 ? parse(row[3]) : 0.0;
            final String line = GameText.resolve(SeismicTexts.MACHINE_ROW.with(row[0], row.length > 2 ? row[2] : "0",
                    SupercomputerTexts.speed(flops)));
            JsTechTheme.textS(g, font, font.plainSubstrByWidth(line, (COLUMN_W - 60) * 4 / 3), x + LEFT_X + 6,
                    y + rowY, JsTechTheme.text());
            final String verdict = GameText.resolve(enough ? SeismicTexts.ENOUGH : SeismicTexts.TOO_SMALL);
            JsTechTheme.textS(g, font, verdict, x + LEFT_X + COLUMN_W - 6 - font.width(verdict) * 3 / 4, y + rowY,
                    enough ? JsTechTheme.green() : JsTechTheme.red());
        }
    }

    /*
     * The row of the supercomputer the survey goes to: the one chosen or, with none chosen or the chosen one gone from
     * the network, the first that is enough, as the station sends it; -1 while there is none.
     */
    private static int goesTo(final String chosen, final List<String[]> rows) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i)[0].equalsIgnoreCase(chosen)) {
                return i;
            }
        }
        for (int i = 0; i < rows.size(); i++) {
            if (enough(rows.get(i))) {
                return i;
            }
        }
        return -1;
    }

    /* Whether the supercomputer of {@code row} is enough for the square picked, as the station said. */
    private static boolean enough(final String[] row) {
        return row.length > 4 && "1".equals(row[4]);
    }

    private void surveyBox(final GuiGraphics g, final int x, final int y, final SeismicStationBlockEntity station,
                           final int mouseX, final int mouseY) {
        caption(g, x + RIGHT_X, y + MIDDLE_Y, COLUMN_W, MIDDLE_H, SeismicTexts.SURVEY.text());
        final int side = station.side();
        // A survey nobody here can image is still recorded, and waits: worth knowing before the four minutes it takes.
        final List<String[]> rows = station.machines();
        final int goesTo = goesTo(station.machine(), rows);
        final boolean unimaged = station.stage() == SeismicStationBlockEntity.IDLE && !station.networkName().isEmpty()
                && (goesTo < 0 || !enough(rows.get(goesTo)));
        final Text said = station.networkName().isEmpty() ? SeismicTexts.NO_NETWORK.text() : switch (station.stage()) {
                    case SeismicStationBlockEntity.RECORDING -> SeismicTexts.RECORDING.with(station.strikes(),
                            SeismicReach.STRIKES);
                    case SeismicStationBlockEntity.WAITING -> SeismicTexts.WAITING.text();
                    case SeismicStationBlockEntity.IMAGING -> SeismicTexts.IMAGING.with(station.job(),
                            station.imaged() / 10);
                    case SeismicStationBlockEntity.DONE -> SeismicTexts.DONE.text();
                    default -> unimaged ? SeismicTexts.NONE_ENOUGH.with(side, side)
                            : SeismicTexts.IDLE.with(side, side);
                };
        final String line = GameText.resolve(said);
        twoLines(g, line, x + RIGHT_X + 6, y + SeismicStationLayout.rowY(MIDDLE_Y, 0), COLUMN_W - 12, ROW_PITCH,
                unimaged ? JsTechTheme.amber() : JsTechTheme.text());
        final boolean over = hover(mouseX, mouseY, BUTTON_X, BUTTON_Y, BUTTON_W, BUTTON_H);
        JsTechTheme.button(g, x + BUTTON_X, y + BUTTON_Y, BUTTON_W, BUTTON_H, over);
        final String word = GameText.resolve(station.surveying() ? SeismicTexts.STOP : SeismicTexts.START);
        JsTechTheme.text(g, font, word, x + BUTTON_X + (BUTTON_W - font.width(word)) / 2, y + BUTTON_Y + 3,
                station.surveying() ? JsTechTheme.red() : JsTechTheme.accent());
    }

    private void strip(final GuiGraphics g, final int x, final int y, final SeismicStationBlockEntity station) {
        final String network = station.networkName().isEmpty() ? "-"
                : GameText.resolve(SeismicTexts.BY_PORT.with(station.networkName()));
        final String[] last = station.lastSurvey().split(" ");
        final String lastWord = last.length < 2 ? GameText.resolve(SeismicTexts.NONE_YET)
                : GameText.resolve(SeismicTexts.LAST_ROW.with(last[0], last[1], last[1]));
        final Text[] captions = {SeismicTexts.NETWORK.text(), SeismicTexts.LAST_SURVEY.text(),
            SeismicTexts.GEOPHONES.text()};
        final String[] values = {network, lastWord,
            GameText.resolve(SeismicTexts.ON_LINE.with(SeismicReach.GEOPHONES))};
        for (int i = 0; i < 3; i++) {
            final int bx = x + SeismicStationLayout.stripX(i);
            caption(g, bx, y + STRIP_Y, STRIP_W, STRIP_H, captions[i]);
            twoLines(g, values[i], bx + 4, y + STRIP_Y + CAPTION_DY + 9, STRIP_W - 8, STRIP_PITCH,
                    JsTechTheme.text());
        }
    }

    /* Writes {@code words} small in {@code w} pixels, over two lines when they do not fit on one. */
    private void twoLines(final GuiGraphics g, final String words, final int x, final int y, final int w,
                          final int pitch, final int ink) {
        final List<FormattedCharSequence> lines = font.split(Component.literal(words), w * 4 / 3);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            g.pose().pushPose();
            g.pose().translate(x, y + i * pitch, 0);
            g.pose().scale(0.75F, 0.75F, 1.0F);
            Draw.text(g, font, lines.get(i), 0, 0, ink);
            g.pose().popPose();
        }
    }

    /* A box with its caption in the accent, small, at its top. */
    private void caption(final GuiGraphics g, final int bx, final int by, final int w, final int h, final Text title) {
        JsTechTheme.panel(g, bx, by, w, h);
        JsTechTheme.textS(g, font, GameText.resolve(title), bx + 4, by + CAPTION_DY, JsTechTheme.accent());
    }

    /* A caption and its value on one row of a box. */
    private void row(final GuiGraphics g, final int x, final int y, final int bx, final int rowY, final Text label,
                     final String value) {
        JsTechTheme.textS(g, font, GameText.resolve(label), x + bx + 6, y + rowY, JsTechTheme.dim());
        JsTechTheme.textS(g, font, font.plainSubstrByWidth(value, (COLUMN_W - 56) * 4 / 3), x + bx + 48, y + rowY,
                JsTechTheme.text());
    }

    /* A row picked, or hovered, in a list. */
    private static void picked(final GuiGraphics g, final int px, final int py, final int w, final int h,
                               final boolean chosen, final boolean over) {
        if (chosen) {
            JsTechTheme.selectedTab(g, px, py, w, h);
        } else if (over) {
            g.fill(px, py, px + w, py + h, JsTechTheme.track());
        }
    }

    private static double parse(final String number) {
        try {
            return Double.parseDouble(number);
        } catch (final NumberFormatException e) {
            return 0.0;
        }
    }
}
