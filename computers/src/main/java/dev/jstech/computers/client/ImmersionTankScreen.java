/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.gui.layout.ImmersionTankLayout;
import dev.jstech.computers.hardware.ThermalModel;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.menu.ImmersionTankMenu;
import dev.jstech.computers.operation.payload.ImmersionTankPayload;
import dev.jstech.computers.plant.ImmersionFluids;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

/**
 * The immersion tank's screen (computers/docs/design/servers-and-racks.md), in the Exa's skin: its header with its
 * name and state; its moving picture with the eight seats along the top, a server set in from the inventory or taken
 * out; on the right its power button over its heat against its budget, its level, its fluid's temperature and where
 * the heat goes; under them the inventory, the PUMP switch, the HEAT LINE switch (greyed: the HEAT line is J's
 * Industrial's) and the lamps.
 */
public class ImmersionTankScreen extends AbstractComputerScreen<ImmersionTankMenu> {

    /* The state word and its colour by what the tank shows of itself. */
    private static final Map<ImmersionTankBlockEntity.State, TextKey> STATE_WORDS = Map.of(
            ImmersionTankBlockEntity.State.OFF, ImmersionTankTexts.OFF,
            ImmersionTankBlockEntity.State.ONLINE, ImmersionTankTexts.ONLINE,
            ImmersionTankBlockEntity.State.SLOWED, ImmersionTankTexts.SLOWED,
            ImmersionTankBlockEntity.State.TRIPPED, ImmersionTankTexts.TRIPPED);
    /* The state's colour, read from the skin bound for the frame. */
    private static final Map<ImmersionTankBlockEntity.State, IntSupplier> STATE_COLOURS = Map.of(
            ImmersionTankBlockEntity.State.OFF, JsTechTheme::dim,
            ImmersionTankBlockEntity.State.ONLINE, JsTechTheme::green,
            ImmersionTankBlockEntity.State.SLOWED, JsTechTheme::amber,
            ImmersionTankBlockEntity.State.TRIPPED, JsTechTheme::red);
    /* Where the heat goes, by how the water stands. */
    private static final Map<ImmersionTankBlockEntity.Water, TextKey> WATER_WORDS = Map.of(
            ImmersionTankBlockEntity.Water.FLOWING, ImmersionTankTexts.OUT_WATER,
            ImmersionTankBlockEntity.Water.SHORT, ImmersionTankTexts.OUT_SHORT,
            ImmersionTankBlockEntity.Water.NONE, ImmersionTankTexts.OUT_NONE);
    /* The loops of the picture: one turn about every 1.3 seconds. */
    private static final double LOOP_TICKS = 26.0;
    private static final int TIP_WIDTH = 200;
    private static final Box POWER = new Box(ImmersionTankLayout.RIGHT_X, ImmersionTankLayout.POWER_Y,
            ImmersionTankLayout.RIGHT_W, ImmersionTankLayout.POWER_H);
    private static final Box PUMP = new Box(ImmersionTankLayout.SERVICE_X, ImmersionTankLayout.PUMP_Y,
            ImmersionTankLayout.SERVICE_W, ImmersionTankLayout.SWITCH_H);
    private static final Box HEAT_LINE = new Box(ImmersionTankLayout.SERVICE_X, ImmersionTankLayout.HEAT_LINE_Y,
            ImmersionTankLayout.SERVICE_W, ImmersionTankLayout.SWITCH_H);
    private static final Box LAMPS = new Box(ImmersionTankLayout.SERVICE_X, ImmersionTankLayout.LAMPS_Y,
            ImmersionTankLayout.SERVICE_W, ImmersionTankLayout.LAMPS_H);

    public ImmersionTankScreen(final ImmersionTankMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = ImmersionTankLayout.WIDTH;
        this.imageHeight = ImmersionTankLayout.HEIGHT;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
    }

    /** The plain panel: the tank's screen is a machine's own panel, not a monitor. */
    @Override
    public MonitorFrameStyle.Geometry frameBounds() {
        return new MonitorFrameStyle.Geometry(leftPos, topPos, imageWidth, imageHeight, topPos + imageHeight);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (button == 0 && over(mouseX, mouseY, POWER)) {
            send(new ImmersionTankPayload(menu.tankPos(), ImmersionTankPayload.POWER));
            return true;
        }
        if (button == 0 && over(mouseX, mouseY, PUMP)) {
            send(new ImmersionTankPayload(menu.tankPos(), ImmersionTankPayload.PUMP));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** The tank is the Exa's, so its screen wears the Exa's skin. */
    @Override
    protected Era screenEra() {
        return HardwareEra.EXA;
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final ImmersionTankBlockEntity tank = menu.tank();
        final int x = leftPos;
        final int y = topPos;
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        header(g, tank, x, y);
        final ImmersionFluids.Kind kind = kindShown(tank);
        final double level = tank.amountShown() / (double) ImmersionTankBlockEntity.CAPACITY;
        JsTechTheme.panel(g, x + ImmersionTankLayout.PICTURE_X, y + ImmersionTankLayout.PICTURE_Y,
                ImmersionTankLayout.PICTURE_W, ImmersionTankLayout.PICTURE_H);
        final TextKey phase = kind == null ? ImmersionTankTexts.NO_FLUID
                : kind == ImmersionFluids.Kind.TWO_PHASE ? ImmersionTankTexts.TWO_PHASE
                : ImmersionTankTexts.SINGLE_PHASE;
        JsTechTheme.textS(g, font, GameText.resolve(phase), x + ImmersionTankLayout.PICTURE_X + 4,
                y + ImmersionTankLayout.PICTURE_Y + 3, kind == null ? JsTechTheme.amber() : JsTechTheme.dim());
        if (kind != null && level < ImmersionTankBlockEntity.TOP_UP_BELOW) {
            JsTechTheme.textS(g, font, GameText.resolve(ImmersionTankTexts.TOP_UP.with((int) Math.round(level * 100))),
                    x + ImmersionTankLayout.PICTURE_X + 70, y + ImmersionTankLayout.PICTURE_Y + 3,
                    JsTechTheme.amber());
        }
        seats(g, x, y);
        ImmersionTankPicture.draw(g, x, y, scene(tank, kind, level, partialTick));
        readouts(g, tank, kind, level, x, y, mouseX, mouseY);
        service(g, tank, kind, level, x, y);
        inventory(g, x, y);
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
        // Every word is drawn with the panel in renderBg; the game's own title and inventory caption are not shown.
    }

    /* A seated server's tooltip says how many of its bays hold drives; the switches and the power button say theirs. */
    @Override
    protected void renderTooltip(final GuiGraphics g, final int mouseX, final int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem() && hoveredSlot.index < ImmersionTankLayout.SEATS
                && menu.getCarried().isEmpty()) {
            final ItemStack stack = hoveredSlot.getItem();
            final List<Component> lines = new ArrayList<>(getTooltipFromContainerItem(stack));
            final RackChassis chassis = ServerItem.chassisOf(stack);
            if (chassis != null) {
                lines.add(GameText.component(ImmersionTankTexts.SEAT_DRIVES.with(
                        menu.tank().drivesShown(hoveredSlot.index), ServerItem.ownBays(chassis)))
                        .withStyle(ChatFormatting.GRAY));
            }
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
            return;
        }
        final TextKey tip = over(mouseX, mouseY, HEAT_LINE) ? ImmersionTankTexts.HEAT_LINE_TIP
                : over(mouseX, mouseY, POWER) ? ImmersionTankTexts.POWER_TIP
                : overReadout(mouseX, mouseY, 0) ? ImmersionTankTexts.HEAT_TIP : null;
        if (tip != null) {
            g.renderTooltip(font, font.split(GameText.component(tip), TIP_WIDTH), mouseX, mouseY);
            return;
        }
        super.renderTooltip(g, mouseX, mouseY);
    }

    /* The header: the title, the tank's name in its well, its state with its lamp. */
    private void header(final GuiGraphics g, final ImmersionTankBlockEntity tank, final int x, final int y) {
        JsTechTheme.headerBar(g, x + ImmersionTankLayout.HEADER_X, y + ImmersionTankLayout.HEADER_Y,
                ImmersionTankLayout.HEADER_W);
        final String title = GameText.resolve(ImmersionTankTexts.TITLE);
        JsTechTheme.text(g, font, title, x + AssemblyGeometry.TITLE_X, y + AssemblyGeometry.TITLE_Y,
                JsTechTheme.accent());
        final int wellLeft = x + AssemblyGeometry.TITLE_X + font.width(title) + 6;
        final int wellRight = x + ImmersionTankLayout.WELL_RIGHT;
        g.fill(wellLeft, y + AssemblyGeometry.WELL_TOP, wellRight, y + AssemblyGeometry.WELL_BOTTOM,
                JsTechTheme.track());
        AssemblyPainter.frame(g, wellLeft, y + AssemblyGeometry.WELL_TOP, wellRight, y + AssemblyGeometry.WELL_BOTTOM,
                JsTechTheme.line());
        JsTechTheme.text(g, font, tank.hostname(), wellLeft + 3, y + AssemblyGeometry.TITLE_Y, JsTechTheme.text());
        final ImmersionTankBlockEntity.State state = tank.stateShown();
        final String word = GameText.resolve(STATE_WORDS.get(state));
        final int colour = stateColour(state);
        final int stateX = x + imageWidth - AssemblyGeometry.TITLE_X - font.width(word);
        JsTechTheme.text(g, font, word, stateX, y + AssemblyGeometry.TITLE_Y, colour);
        AssemblyPainter.drawLamp(g, stateX - 7, y + AssemblyGeometry.TITLE_Y + 3, colour, true);
    }

    /* The seats along the top: a slot each, a seat a 2U server covers shut, an empty one with its ghost. */
    private void seats(final GuiGraphics g, final int x, final int y) {
        for (int i = 0; i < ImmersionTankLayout.SEATS; i++) {
            final int sx = x + ImmersionTankLayout.SEAT_X + i * ImmersionTankLayout.SEAT_PITCH - 1;
            final int sy = y + ImmersionTankLayout.SEAT_Y - 1;
            JsTechTheme.slot(g, sx, sy);
            if (menu.covered(i)) {
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, AssemblyPainter.mix(JsTechTheme.panel(),
                        JsTechTheme.screen(), 0.3f));
                g.fill(sx + 3, sy + 8, sx + 15, sy + 9, JsTechTheme.line());
            } else if (menu.seated(i).isEmpty()) {
                AssemblyPainter.drawGhost(g, sx, sy, SeatKind.CARD, JsTechTheme.dim(), 110);
            }
        }
    }

    /* What the picture shows now: the servers standing in it, each glowing as it runs. */
    private ImmersionTankPicture.Scene scene(final ImmersionTankBlockEntity tank, final ImmersionFluids.Kind kind,
                                             final double level, final float partialTick) {
        final List<ImmersionTankPicture.Blade> blades = new ArrayList<>();
        final double load = tank.budgetShown() <= 0 ? 1.0
                : Math.min(1.0, tank.loadShown() / (double) tank.budgetShown());
        for (int i = 0; i < ImmersionTankLayout.SEATS; i++) {
            final RackChassis chassis = ServerItem.chassisOf(menu.seated(i));
            if (chassis != null) {
                final boolean on = (tank.bayPowerShown() & (1 << i)) != 0;
                blades.add(new ImmersionTankPicture.Blade(i, Math.min(chassis.heightU(),
                        ImmersionTankLayout.SEATS - i), on ? 0.6 + 0.4 * load : 0.0));
            }
        }
        final double ticks = (minecraft != null && minecraft.level != null ? minecraft.level.getGameTime() : 0)
                + partialTick;
        final double hot = Math.clamp((tank.celsiusShown() - ThermalModel.FULL_UP_TO) / 20.0, 0.0, 1.0);
        final boolean flowing = tank.pumpOn() && tank.waterShown() != ImmersionTankBlockEntity.Water.NONE
                && tank.loadShown() > 0;
        return new ImmersionTankPicture.Scene(kind, level, (ticks % LOOP_TICKS) / LOOP_TICKS, hot, flowing, blades);
    }

    /* The right column: the power button, then heat against budget, level, the fluid's temperature, the heat out. */
    private void readouts(final GuiGraphics g, final ImmersionTankBlockEntity tank, final ImmersionFluids.Kind kind,
                          final double level, final int x, final int y, final int mouseX, final int mouseY) {
        final boolean anyOn = (tank.bayPowerShown() & 0xFF) != 0;
        AssemblyPainter.drawPower(g, font, x, y, POWER, GameText.resolve(ImmersionTankTexts.POWER),
                over(mouseX, mouseY, POWER), true, anyOn ? JsTechTheme.green() : JsTechTheme.dim());
        final int loadKw = (int) Math.round(tank.loadShown() / 1000.0);
        final int budgetKw = (int) Math.round(tank.budgetShown() / 1000.0);
        final double share = tank.budgetShown() <= 0 ? (tank.loadShown() > 0 ? 1.0 : 0.0)
                : tank.loadShown() / (double) tank.budgetShown();
        final Box heat = readout(0);
        final String heatLabel = GameText.resolve(ImmersionTankTexts.HEAT);
        AssemblyPainter.drawReadout(g, font, x, y, heat, heatLabel,
                GameText.resolve(ImmersionTankTexts.HEAT_VALUE.with(loadKw, budgetKw)), JsTechTheme.text());
        AssemblyPainter.drawGauge(g, font, x, y, heat, heatLabel, share,
                share > 0.95 ? JsTechTheme.red() : JsTechTheme.green(), 0.8, 0.95);
        final int percent = (int) Math.round(level * 100);
        AssemblyPainter.drawReadout(g, font, x, y, readout(1), GameText.resolve(ImmersionTankTexts.LEVEL),
                GameText.resolve(ImmersionTankTexts.PERCENT.with(percent)), kind == null ? JsTechTheme.red()
                        : level < ImmersionTankBlockEntity.TOP_UP_BELOW ? JsTechTheme.amber() : JsTechTheme.green());
        final int celsius = tank.celsiusShown();
        AssemblyPainter.drawReadout(g, font, x, y, readout(2), GameText.resolve(ImmersionTankTexts.FLUID),
                GameText.resolve(ImmersionTankTexts.DEGREES.with(celsius)), celsius >= ThermalModel.THROTTLE_AT
                        ? JsTechTheme.red() : celsius >= ThermalModel.FULL_UP_TO ? JsTechTheme.amber()
                        : JsTechTheme.green());
        final ImmersionTankBlockEntity.Water water = tank.waterShown();
        final TextKey out = !tank.pumpOn() ? ImmersionTankTexts.OUT_PUMP_OFF : WATER_WORDS.get(water);
        final int outColour = !tank.pumpOn() ? JsTechTheme.dim() : water == ImmersionTankBlockEntity.Water.NONE
                ? JsTechTheme.red() : water == ImmersionTankBlockEntity.Water.SHORT ? JsTechTheme.amber()
                : JsTechTheme.accent();
        AssemblyPainter.drawReadout(g, font, x, y, readout(3), GameText.resolve(ImmersionTankTexts.HEAT_OUT),
                GameText.resolve(out), outColour);
    }

    /* The PUMP switch, the HEAT LINE switch greyed, and the lamps: power, fluid, network. */
    private void service(final GuiGraphics g, final ImmersionTankBlockEntity tank, final ImmersionFluids.Kind kind,
                         final double level, final int x, final int y) {
        AssemblyPainter.drawSwitch(g, font, x, y, PUMP, GameText.resolve(ImmersionTankTexts.PUMP), tank.pumpOn());
        AssemblyPainter.drawSwitch(g, font, x, y, HEAT_LINE, GameText.resolve(ImmersionTankTexts.HEAT_LINE), false);
        // The HEAT line is J's Industrial's: the switch is there but cannot be thrown, drawn faded under a hatch.
        final int hx = x + HEAT_LINE.x();
        final int hy = y + HEAT_LINE.y();
        g.fill(hx, hy, hx + HEAT_LINE.w(), hy + HEAT_LINE.h(), AssemblyPainter.withAlpha(JsTechTheme.screen(), 150));
        final String[] captions = {GameText.resolve(ImmersionTankTexts.LAMP_POWER),
            GameText.resolve(ImmersionTankTexts.LAMP_FLUID), GameText.resolve(ImmersionTankTexts.LAMP_NET)};
        final boolean[] lit = {(tank.bayPowerShown() & 0xFF) != 0, kind != null, tank.linkedShown()};
        final int[] colours = {JsTechTheme.green(), level < ImmersionTankBlockEntity.TOP_UP_BELOW
                ? JsTechTheme.amber() : JsTechTheme.green(), JsTechTheme.accent()};
        AssemblyPainter.drawLamps(g, font, x, y, LAMPS, captions, lit, colours);
    }

    /* The player's inventory under the picture: its three rows and the hotbar under them. */
    private static void inventory(final GuiGraphics g, final int x, final int y) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                JsTechTheme.slot(g, x + ImmersionTankLayout.INVENTORY_X + col * 18,
                        y + ImmersionTankLayout.INVENTORY_Y + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            JsTechTheme.slot(g, x + ImmersionTankLayout.INVENTORY_X + col * 18,
                    y + ImmersionTankLayout.INVENTORY_Y + 58);
        }
    }

    private static Box readout(final int index) {
        return new Box(ImmersionTankLayout.RIGHT_X, ImmersionTankLayout.readoutY(index), ImmersionTankLayout.RIGHT_W,
                ImmersionTankLayout.READOUT_H);
    }

    private boolean overReadout(final int mouseX, final int mouseY, final int index) {
        return over(mouseX, mouseY, readout(index));
    }

    private boolean over(final double mouseX, final double mouseY, final Box box) {
        return hover((int) Math.floor(mouseX), (int) Math.floor(mouseY), box.x(), box.y(), box.w(), box.h());
    }

    private static ImmersionFluids.Kind kindShown(final ImmersionTankBlockEntity tank) {
        return ImmersionFluids.Kind.byId(tank.fluidShown());
    }

    private static int stateColour(final ImmersionTankBlockEntity.State state) {
        return STATE_COLOURS.get(state).getAsInt();
    }
}
