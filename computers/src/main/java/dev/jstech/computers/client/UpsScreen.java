/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.UpsLayout;
import dev.jstech.computers.menu.UpsMenu;
import dev.jstech.computers.power.UpsPanel;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.power.UpsSelfTest;
import dev.jstech.computers.power.UpsTexts;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * An MF PowerGuard's window (computers/docs/design/power.md), in the skin of its era: how it stands in its header; its
 * battery filling up as it charges; the power on its way from the line through it to the computers it carries, the
 * wires it runs through moving, amber when they run on the battery or past it; what comes in, what they draw against
 * the most it carries, how long the battery lasts and what charges it; the computers themselves with what each draws;
 * and its alarm's switch and its battery's test.
 */
public final class UpsScreen extends AbstractComputerScreen<UpsMenu> {

    /* The state's colour, read from the skin bound for the frame. */
    private static final Map<UpsReading.Mode, IntSupplier> MODE_COLOURS = Map.of(
            UpsReading.Mode.NONE, JsTechTheme::dim,
            UpsReading.Mode.ON_LINE, JsTechTheme::green,
            UpsReading.Mode.ON_BATTERY, JsTechTheme::amber,
            UpsReading.Mode.BYPASS, JsTechTheme::red);
    private static final Map<UpsSelfTest.State, TextKey> TEST_WORDS = Map.of(
            UpsSelfTest.State.NEVER, UpsTexts.TEST,
            UpsSelfTest.State.RUNNING, UpsTexts.TESTING,
            UpsSelfTest.State.PASSED, UpsTexts.TEST_PASSED,
            UpsSelfTest.State.FAILED, UpsTexts.TEST_FAILED);
    private static final Map<UpsSelfTest.State, IntSupplier> TEST_COLOURS = Map.of(
            UpsSelfTest.State.NEVER, JsTechTheme::dim,
            UpsSelfTest.State.RUNNING, JsTechTheme::amber,
            UpsSelfTest.State.PASSED, JsTechTheme::green,
            UpsSelfTest.State.FAILED, JsTechTheme::red);
    private static final Box ALARM = new Box(UpsLayout.LOADS_X, UpsLayout.FOOT_Y, UpsLayout.FOOT_W,
            UpsLayout.SWITCH_H);
    private static final Box TEST = new Box(UpsLayout.BUTTON_X, UpsLayout.FOOT_Y, UpsLayout.FOOT_W,
            UpsLayout.BUTTON_H);
    private static final int TIP_WIDTH = 190;
    /* The battery reads red up to where its loads shut down twice over, and amber up to half. */
    private static final int LOW_PERCENT = 20;
    private static final int HALF_PERCENT = 50;
    /* A dash of a wire carrying power, the gap after it, and how many ticks it takes to move a pixel. */
    private static final int DASH = 4;
    private static final int DASH_STEP = 7;
    private static final double TICKS_A_PIXEL = 2.0;
    private static final int BLINK_TICKS = 10;
    /* How near full its load may be before its gauge warns. */
    private static final double HEAVY = 0.8;

    public UpsScreen(final UpsMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = UpsLayout.WIDTH;
        this.imageHeight = UpsLayout.HEIGHT;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
    }

    /** The plain panel: a UPS's window is its own front, not a monitor. */
    @Override
    public MonitorFrameStyle.Geometry frameBounds() {
        return new MonitorFrameStyle.Geometry(leftPos, topPos, imageWidth, imageHeight, topPos + imageHeight);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (button == 0 && over(mouseX, mouseY, ALARM)) {
            sendButton(UpsMenu.BUTTON_ALARM);
            return true;
        }
        if (button == 0 && over(mouseX, mouseY, TEST)) {
            sendButton(UpsMenu.BUTTON_TEST);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected Era screenEra() {
        return menu.ups().era();
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        final UpsReading reading = menu.ups().reading();
        final UpsPanel panel = menu.panel();
        final double ticks = (minecraft != null && minecraft.level != null ? minecraft.level.getGameTime() : 0)
                + partialTick;
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        header(g, reading, x, y);
        battery(g, reading, panel, x, y, ticks);
        flow(g, reading, panel, x, y, ticks);
        readouts(g, reading, panel, x, y);
        loads(g, panel, x, y);
        AssemblyPainter.drawSwitch(g, font, x, y, ALARM, GameText.resolve(UpsTexts.ALARM), menu.ups().alarm());
        AssemblyPainter.drawPower(g, font, x, y, TEST, GameText.resolve(TEST_WORDS.get(panel.test())),
                over(mouseX, mouseY, TEST), reading.mode() == UpsReading.Mode.ON_LINE,
                TEST_COLOURS.get(panel.test()).getAsInt());
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
        // Every word is drawn with the panel in renderBg; the game's own title and inventory caption are not shown.
    }

    @Override
    protected void renderTooltip(final GuiGraphics g, final int mouseX, final int mouseY) {
        final Box flow = new Box(UpsLayout.FLOW_X, UpsLayout.BODY_Y, UpsLayout.FLOW_W, UpsLayout.FLOW_H);
        final TextKey tip = over(mouseX, mouseY, ALARM) ? UpsTexts.ALARM_TIP
                : over(mouseX, mouseY, TEST) ? UpsTexts.TEST_TIP
                : over(mouseX, mouseY, flow) && menu.ups().reading().mode() == UpsReading.Mode.BYPASS
                ? UpsTexts.BYPASS_WHY : null;
        if (tip != null) {
            g.renderTooltip(font, font.split(GameText.component(tip), TIP_WIDTH), mouseX, mouseY);
            return;
        }
        super.renderTooltip(g, mouseX, mouseY);
    }

    /* The model's name, and how it stands with its lamp. */
    private void header(final GuiGraphics g, final UpsReading reading, final int x, final int y) {
        JsTechTheme.headerBar(g, x + UpsLayout.HEADER_X, y + UpsLayout.HEADER_Y, UpsLayout.HEADER_W);
        JsTechTheme.text(g, font, getTitle().getString(), x + AssemblyGeometry.TITLE_X,
                y + AssemblyGeometry.TITLE_Y, JsTechTheme.accent());
        final String word = GameText.resolve(reading.present() ? UpsTexts.mode(reading.mode())
                : UpsTexts.NO_POWER.text());
        final int colour = MODE_COLOURS.get(reading.mode()).getAsInt();
        final int stateX = x + imageWidth - AssemblyGeometry.TITLE_X - font.width(word);
        JsTechTheme.text(g, font, word, stateX, y + AssemblyGeometry.TITLE_Y, colour);
        AssemblyPainter.drawLamp(g, stateX - 7, y + AssemblyGeometry.TITLE_Y + 3, colour, reading.present());
    }

    /* The battery: a cell with its pole, its bars lit from the bottom, the next one blinking while it charges. */
    private void battery(final GuiGraphics g, final UpsReading reading, final UpsPanel panel, final int x, final int y,
                         final double ticks) {
        final int left = x + UpsLayout.BATTERY_X;
        final int top = y + UpsLayout.BODY_Y;
        JsTechTheme.panel(g, left, top, UpsLayout.BATTERY_W, UpsLayout.BATTERY_H);
        final int cx = left + UpsLayout.CELL_X;
        final int cy = top + UpsLayout.CELL_Y;
        g.fill(cx + 6, cy - 3, cx + UpsLayout.CELL_W - 6, cy, JsTechTheme.line());
        g.fill(cx, cy, cx + UpsLayout.CELL_W, cy + UpsLayout.CELL_H, JsTechTheme.track());
        AssemblyPainter.frame(g, cx, cy, cx + UpsLayout.CELL_W, cy + UpsLayout.CELL_H, JsTechTheme.line());
        final int percent = reading.percent();
        final int colour = levelColour(percent);
        final int lit = percent <= 0 ? 0 : Math.max(1, percent * UpsLayout.BARS / 100);
        final int barH = (UpsLayout.CELL_H - 2) / UpsLayout.BARS;
        for (int bar = 0; bar < UpsLayout.BARS; bar++) {
            final boolean next = bar == lit && panel.chargingWatts() > 0 && (long) ticks / BLINK_TICKS % 2 == 0;
            final int by = cy + UpsLayout.CELL_H - 1 - (bar + 1) * barH;
            g.fill(cx + 2, by + 1, cx + UpsLayout.CELL_W - 2, by + barH, bar < lit ? colour
                    : next ? AssemblyPainter.mix(colour, JsTechTheme.track(), 0.4f)
                    : AssemblyPainter.mix(JsTechTheme.line(), JsTechTheme.track(), 0.5f));
        }
        JsTechTheme.textCenter(g, font, GameText.resolve(UpsTexts.PERCENT.with(percent)),
                left + UpsLayout.BATTERY_W / 2, top + UpsLayout.PERCENT_Y, colour);
    }

    /* The line, the UPS and the load, and the power moving along the wires it takes. */
    private void flow(final GuiGraphics g, final UpsReading reading, final UpsPanel panel, final int x, final int y,
                      final double ticks) {
        final int left = x + UpsLayout.FLOW_X;
        final int top = y + UpsLayout.BODY_Y;
        JsTechTheme.panel(g, left, top, UpsLayout.FLOW_W, UpsLayout.FLOW_H);
        final UpsReading.Mode mode = reading.mode();
        final int[] at = UpsLayout.FLOW_ICONS_X;
        final int wire = top + UpsLayout.FLOW_WIRE_Y;
        final boolean carrying = panel.loadWatts() > 0;
        final int in = left + at[0] + UpsLayout.FLOW_ICON + 2;
        final int middle = left + at[1];
        final int out = middle + UpsLayout.FLOW_ICON + 2;
        final int load = left + at[2];
        wire(g, in, middle - 2, wire, JsTechTheme.green(), mode == UpsReading.Mode.ON_LINE && panel.inWatts() > 0,
                ticks);
        wire(g, out, load - 2, wire, mode == UpsReading.Mode.ON_BATTERY ? JsTechTheme.amber() : JsTechTheme.green(),
                carrying && mode != UpsReading.Mode.BYPASS && reading.present(), ticks);
        if (mode == UpsReading.Mode.BYPASS) {
            // Past the UPS: the load runs straight from the line, over it.
            final int over = top + UpsLayout.FLOW_BYPASS_Y;
            wire(g, in, load - 2, over, JsTechTheme.red(), true, ticks);
            g.fill(in, over, in + 2, wire + 2, JsTechTheme.red());
            g.fill(load - 4, over, load - 2, wire + 2, JsTechTheme.red());
        }
        plug(g, left + at[0], top + UpsLayout.FLOW_ICON_Y, mode == UpsReading.Mode.ON_LINE
                || mode == UpsReading.Mode.BYPASS ? JsTechTheme.green() : JsTechTheme.dim());
        g.renderItem(new ItemStack(menu.ups().getBlockState().getBlock()), middle, top + UpsLayout.FLOW_ICON_Y);
        g.renderItem(loadPicture(), load, top + UpsLayout.FLOW_ICON_Y);
        final String[] labels = {GameText.resolve(UpsTexts.LINE), GameText.resolve(UpsTexts.UPS),
            GameText.resolve(UpsTexts.LOAD)};
        final String[] values = {watts(panel.inWatts()), "", watts(panel.loadWatts())};
        for (int i = 0; i < labels.length; i++) {
            final int cx = left + at[i] + UpsLayout.FLOW_ICON / 2;
            JsTechTheme.textSCenter(g, font, labels[i], cx, top + UpsLayout.FLOW_LABEL_Y, JsTechTheme.dim());
            JsTechTheme.textSCenter(g, font, values[i], cx, top + UpsLayout.FLOW_VALUE_Y, JsTechTheme.text());
        }
    }

    /* The first computer standing against the UPS, as its item; nothing when none does. */
    private ItemStack loadPicture() {
        final Level level = menu.ups().getLevel();
        for (final Direction face : Direction.values()) {
            final BlockPos beside = menu.ups().getBlockPos().relative(face);
            if (level != null && level.getBlockEntity(beside) instanceof AbstractComputerBlockEntity computer) {
                return new ItemStack(computer.getBlockState().getBlock());
            }
        }
        return ItemStack.EMPTY;
    }

    /* A plug, its two pins up and its cord down: the line from the grid. */
    private static void plug(final GuiGraphics g, final int x, final int y, final int colour) {
        g.fill(x + 4, y + 1, x + 6, y + 6, JsTechTheme.dim());
        g.fill(x + 10, y + 1, x + 12, y + 6, JsTechTheme.dim());
        g.fill(x + 2, y + 6, x + 14, y + 11, JsTechTheme.text());
        g.fill(x + 3, y + 7, x + 13, y + 10, AssemblyPainter.mix(JsTechTheme.text(), JsTechTheme.track(), 0.45f));
        g.fill(x + 7, y + 8, x + 9, y + 9, colour);
        g.fill(x + 5, y + 11, x + 11, y + 12, JsTechTheme.text());
        g.fill(x + 7, y + 12, x + 9, y + 16, JsTechTheme.dim());
    }

    /* A wire from {@code x0} to {@code x1}, two pixels thick, its dashes moving to the right while it carries power. */
    private static void wire(final GuiGraphics g, final int x0, final int x1, final int y, final int colour,
                             final boolean live, final double ticks) {
        g.fill(x0, y, x1, y + 2, live ? AssemblyPainter.mix(colour, JsTechTheme.panel(), 0.65f) : JsTechTheme.line());
        if (!live) {
            return;
        }
        final int shift = (int) Math.floor(ticks / TICKS_A_PIXEL) % DASH_STEP;
        for (int at = x0 - DASH_STEP + shift; at < x1; at += DASH_STEP) {
            final int from = Math.max(x0, at);
            final int to = Math.min(x1, at + DASH);
            if (to > from) {
                g.fill(from, y, to, y + 2, colour);
            }
        }
    }

    /* The load against the most it carries, how long the battery lasts, what comes in and what charges it. */
    private void readouts(final GuiGraphics g, final UpsReading reading, final UpsPanel panel, final int x,
                          final int y) {
        final int most = menu.ups().rating().carryWatts();
        final double share = panel.loadWatts() / (double) Math.max(1, most);
        final Box load = readout(0);
        final String loadLabel = GameText.resolve(UpsTexts.LOAD);
        AssemblyPainter.drawReadout(g, font, x, y, load, loadLabel,
                GameText.resolve(UpsTexts.LOAD_OF.with(panel.loadWatts(), most)), JsTechTheme.text());
        AssemblyPainter.drawGauge(g, font, x, y, load, loadLabel, share, share > 1.0 ? JsTechTheme.red()
                : share > HEAVY ? JsTechTheme.amber() : JsTechTheme.green(), HEAVY);
        AssemblyPainter.drawReadout(g, font, x, y, readout(1), GameText.resolve(UpsTexts.RUNTIME),
                panel.loadWatts() > 0 ? GameText.resolve(UpsTexts.MINUTES.with(reading.minutesLeft()))
                        : GameText.resolve(UpsTexts.NOTHING), JsTechTheme.text());
        AssemblyPainter.drawReadout(g, font, x, y, readout(2), GameText.resolve(UpsTexts.INPUT),
                watts(panel.inWatts()), panel.inWatts() > 0 ? JsTechTheme.text() : JsTechTheme.dim());
        final boolean full = reading.percent() >= 100;
        AssemblyPainter.drawReadout(g, font, x, y, readout(3), GameText.resolve(UpsTexts.CHARGING),
                full ? GameText.resolve(UpsTexts.FULL) : watts(panel.chargingWatts()),
                full || panel.chargingWatts() > 0 ? JsTechTheme.green() : JsTechTheme.dim());
    }

    /* The computers it carries, a lamp, a name and its watts each; the ones past the last line counted. */
    private void loads(final GuiGraphics g, final UpsPanel panel, final int x, final int y) {
        final int left = x + UpsLayout.LOADS_X;
        final int top = y + UpsLayout.LOADS_Y;
        final int right = left + UpsLayout.LOADS_W - 4;
        JsTechTheme.panel(g, left, top, UpsLayout.LOADS_W, UpsLayout.LOADS_H);
        JsTechTheme.textS(g, font, GameText.resolve(UpsTexts.PROTECTS), left + 4, top + 3, JsTechTheme.dim());
        final List<UpsPanel.Load> carried = panel.loads();
        if (carried.isEmpty()) {
            JsTechTheme.textS(g, font, GameText.resolve(UpsTexts.PROTECTS_NOTHING), left + 4,
                    top + UpsLayout.LOADS_TOP + 2, JsTechTheme.amber());
            return;
        }
        final boolean more = carried.size() > UpsLayout.LOAD_LINES;
        final int shown = more ? UpsLayout.LOAD_LINES - 1 : carried.size();
        for (int i = 0; i < shown; i++) {
            final UpsPanel.Load load = carried.get(i);
            final int ly = top + UpsLayout.LOADS_TOP + i * UpsLayout.LOAD_PITCH;
            AssemblyPainter.drawLamp(g, left + 4, ly + 2, JsTechTheme.green(), load.running());
            final String draws = load.running() ? watts(load.watts()) : GameText.resolve(UpsTexts.LOAD_OFF);
            final int room = right - font.width(draws) - 6 - (left + 13);
            JsTechTheme.text(g, font, font.plainSubstrByWidth(load.name(), room), left + 13, ly,
                    load.running() ? JsTechTheme.text() : JsTechTheme.dim());
            JsTechTheme.textRight(g, font, draws, right, ly, JsTechTheme.dim());
        }
        if (more) {
            JsTechTheme.text(g, font, GameText.resolve(UpsTexts.AND_MORE.with(carried.size() - shown)), left + 13,
                    top + UpsLayout.LOADS_TOP + shown * UpsLayout.LOAD_PITCH, JsTechTheme.dim());
        }
    }

    private static int levelColour(final int percent) {
        return percent <= LOW_PERCENT ? JsTechTheme.red()
                : percent <= HALF_PERCENT ? JsTechTheme.amber() : JsTechTheme.green();
    }

    private static String watts(final int watts) {
        final Text said = UpsTexts.WATTS.with(watts);
        return GameText.resolve(said);
    }

    private static Box readout(final int index) {
        return new Box(UpsLayout.readoutX(index), UpsLayout.readoutY(index), UpsLayout.READOUT_W,
                UpsLayout.READOUT_H);
    }

    private boolean over(final double mouseX, final double mouseY, final Box box) {
        return hover((int) Math.floor(mouseX), (int) Math.floor(mouseY), box.x(), box.y(), box.w(), box.h());
    }
}
