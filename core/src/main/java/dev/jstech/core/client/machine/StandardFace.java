/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.machine;

import static dev.jstech.core.machine.MachineScreenLayout.GLASS_HEIGHT;
import static dev.jstech.core.machine.MachineScreenLayout.GLASS_WIDTH;
import static dev.jstech.core.machine.MachineScreenLayout.GLASS_X;
import static dev.jstech.core.machine.MachineScreenLayout.GLASS_Y;
import static dev.jstech.core.machine.MachineScreenLayout.LANE_PITCH;
import static dev.jstech.core.machine.MachineScreenLayout.LCD_HEIGHT;
import static dev.jstech.core.machine.MachineScreenLayout.LCD_WIDTH;
import static dev.jstech.core.machine.MachineScreenLayout.LCD_X;
import static dev.jstech.core.machine.MachineScreenLayout.LCD_Y;
import static dev.jstech.core.machine.MachineScreenLayout.METER_HEIGHT;
import static dev.jstech.core.machine.MachineScreenLayout.METER_WIDTH;
import static dev.jstech.core.machine.MachineScreenLayout.METER_X;
import static dev.jstech.core.machine.MachineScreenLayout.METER_Y;
import static dev.jstech.core.machine.MachineScreenLayout.PLATE_X;
import static dev.jstech.core.machine.MachineScreenLayout.PROCESS_BOTTOM;
import static dev.jstech.core.machine.MachineScreenLayout.PROCESS_RIGHT;
import static dev.jstech.core.machine.MachineScreenLayout.PROCESS_X;
import static dev.jstech.core.machine.MachineScreenLayout.PROCESS_Y;
import static dev.jstech.core.machine.MachineScreenLayout.SWITCH_HEIGHT;
import static dev.jstech.core.machine.MachineScreenLayout.SWITCH_WIDTH;
import static dev.jstech.core.machine.MachineScreenLayout.SWITCH_X;
import static dev.jstech.core.machine.MachineScreenLayout.SWITCH_Y;

import com.mojang.blaze3d.platform.InputConstants;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.material.ThingColours;
import dev.jstech.core.client.recipeview.RecipeViewers;
import dev.jstech.core.energy.Energy;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.machine.MachineBlockEntity;
import dev.jstech.core.machine.MachineHistory;
import dev.jstech.core.machine.MachineMenu;
import dev.jstech.core.machine.MachineScreenLayout;
import dev.jstech.core.machine.MachineScreenTexts;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.MaterialLiquids;
import dev.jstech.core.material.MaterialProperties;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.matter.MatterTank;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The face every machine shows on its Main tab unless its mod gave it one of its own, as the approved design draws
 * its parts: a panel meter of the energy it draws, ranging itself to the most it has drawn; an LCD of what it made the
 * last minute, how far through its work it is and what it draws, or what keeps it waiting; the process window with
 * its slots, each lane's inputs, an arrow lit as far as its work has gone, and its outputs; its switch; and a sight
 * glass of its first tank, or of its stored energy.
 *
 * <p>A click on the LCD turns it to its page of statistics and back: how much of the last minute the machine worked,
 * and a chart of its last ten minutes, what it made a minute as green columns and what it drew as amber dots, told in
 * full, with the last thing that jammed it, in the LCD's tooltip.
 *
 * <p>An input slot locked to an item shows the item faded while it is empty; Ctrl and a click locks it to what it
 * holds, or unlocks it.
 */
public final class StandardFace implements IMachineFace {

    private long peak;
    /* Whether the LCD shows its page of statistics, the last ten minutes, rather than its readings. */
    private boolean statistics;

    static final List<String> MARKS = List.of("0", "1", "2", "3", "4");
    private static final int TILE = 8;
    private static final int OVER_ITEMS = 200;
    private static final int GHOST = 0x90 << 24 | 0x8B8B8B;
    private static final int DEEP = 0;
    private static final int DEEPEST = 64;
    private static final int PERCENT = 100;
    private static final int LABEL_ROOM = 22;
    /* What a panel writes under a glass with nothing in it. */
    private static final String EMPTY_TANK = "-";
    private static final int METER_LABEL_ROOM = 36;
    /* How wide its name's plate may be: up to the LCD's bezel, a gap between them. */
    private static final int NAME_MOST = LCD_X - PLATE_X - 6;
    private static final int SECONDS_A_MINUTE = 60;
    static final int MINUTES = MachineHistory.READINGS * MachineHistory.READING_SECONDS / SECONDS_A_MINUTE;
    private static final int TICKS_A_SECOND = 20;
    /* What the LCD leaves free at its two sides, together. */
    private static final int LCD_MARGINS = 6;
    /* A line running along the LCD: a letter every so many ticks, the steps it rests, and what parts it from itself. */
    private static final int TICKS_A_LETTER = 3;
    private static final int LCD_REST = 8;
    private static final String LCD_GAP = "    ";
    private static final int RGB = 0xFFFFFF;

    @Override
    public void draw(final MachineView v) {
        final GuiGraphics g = v.g();
        final MachineBlockEntity machine = v.machine();
        MachineChrome.plates(v, MachineWords.upper(GameText.of(machine.getBlockState().getBlock().getName())),
                NAME_MOST);
        this.peak = meter(v, this.peak, METER_X, METER_Y, METER_WIDTH, METER_HEIGHT, METER_X + METER_WIDTH / 2,
                METER_Y + METER_HEIGHT + 8);
        lcd(v, this.statistics, LCD_X, LCD_Y, LCD_WIDTH, LCD_HEIGHT);
        processWindow(v);
        MachineArt.rocker(g, v.x(SWITCH_X), v.y(SWITCH_Y), machine.control().on());
        MachineArt.engrave(g, v.font(), GameText.resolve(MachineScreenTexts.ON), v.x(SWITCH_X + SWITCH_WIDTH + 4),
                v.y(SWITCH_Y + 4), false);
        MachineArt.engrave(g, v.font(), GameText.resolve(MachineScreenTexts.OFF), v.x(SWITCH_X + SWITCH_WIDTH + 4),
                v.y(SWITCH_Y + SWITCH_HEIGHT - 4), false);
        // A machine whose tanks are in its window shows its stored energy here.
        final String held = glass(v, GLASS_X, GLASS_Y, GLASS_HEIGHT, TankWindow.of(machine) ? Integer.MAX_VALUE : 0);
        if (!held.isEmpty()) {
            MachineArt.engrave(g, v.font(), MachineArt.fitWords(v.font(), held.toUpperCase(Locale.ROOT), LABEL_ROOM),
                    v.x(GLASS_X + GLASS_WIDTH / 2), v.y(GLASS_Y + GLASS_HEIGHT + 11), true);
        }
    }

    /*
     * The panel meter of the energy it draws at the face's ({@code x}, {@code y}), ranging itself to {@code peak}, the
     * most it has drawn, its range engraved with its middle at ({@code labelX}, {@code labelY}); the peak it ranges to
     * now.
     */
    static long meter(final MachineView v, final long peak, final int x, final int y, final int width,
                      final int height, final int labelX, final int labelY) {
        final MachineBlockEntity machine = v.machine();
        final Energy energy = machine.power().energy();
        final long drawn = machine.drawn();
        final long most = Math.max(peak, drawn);
        final long mark = MachineScreenLayout.meterMark(most);
        MachineArt.panelMeter(v.g(), v.font(), v.x(x), v.y(y), width, height,
                drawn / (double) (MachineScreenLayout.METER_MARKS * mark), MARKS, true);
        MachineArt.engrave(v.g(), v.font(), MachineArt.fit(v.font(), GameText.resolve(MachineScreenTexts.METER_RANGE
                .with(energy.rate(mark))), METER_LABEL_ROOM), v.x(labelX), v.y(labelY), true);
        return most;
    }

    /* The LCD at the face's ({@code x}, {@code y}): its readings, or its page of statistics. */
    static void lcd(final MachineView v, final boolean statistics, final int x, final int y, final int width,
                    final int height) {
        final MachineBlockEntity machine = v.machine();
        if (statistics) {
            final MachineHistory history = v.menu().history();
            MachineArt.lcdChart(v.g(), v.font(), v.x(x), v.y(y), width, height,
                    GameText.resolve(MachineScreenTexts.LCD_EFFICIENCY.with(history.efficiency())),
                    GameText.resolve(MachineScreenTexts.LCD_SPAN.with(MINUTES)), history.made(), history.power());
        } else {
            MachineArt.lcd(v.g(), v.font(), v.x(x), v.y(y), width, height, lcdLines(v, width - LCD_MARGINS),
                    machine.status() == MachineStatus.WORKING, true);
        }
    }

    /* Its plates are its own, the name on them as wide as its LCD leaves room. */
    @Override
    public boolean drawsPlates() {
        return true;
    }

    @Override
    public void drawOver(final MachineView v) {
        if (!(v.machine() instanceof ProcessingMachineBlockEntity processing)) {
            return;
        }
        for (final Slot slot : v.menu().faceSlots()) {
            final ItemStack locked = slot.getContainerSlot() < processing.locks().size()
                    ? processing.locks().locked(slot.getContainerSlot()) : ItemStack.EMPTY;
            if (locked.isEmpty() || slot.hasItem()) {
                continue;
            }
            final int x = v.left() + slot.x;
            final int y = v.top() + slot.y;
            v.g().renderItem(locked, x, y);
            v.g().pose().pushPose();
            v.g().pose().translate(0, 0, OVER_ITEMS);
            v.g().fill(x, y, x + MachineScreenLayout.SLOT - 2, y + MachineScreenLayout.SLOT - 2, GHOST);
            v.g().pose().popPose();
        }
    }

    @Override
    public boolean clicked(final MachineView v, final double x, final double y, final int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT
                && MachineScreenLayout.on(x, y, SWITCH_X, SWITCH_Y, SWITCH_WIDTH, SWITCH_HEIGHT)) {
            v.press().accept(MachineMenu.SWITCH);
            return true;
        }
        if (button == InputConstants.MOUSE_BUTTON_LEFT && onLcd(x, y)) {
            this.statistics = !this.statistics;
            return true;
        }
        if (button == InputConstants.MOUSE_BUTTON_LEFT && onProgress(v, x, y)) {
            return RecipeViewers.showRecipesMadeIn(new ItemStack(v.machine().getBlockState().getBlock()));
        }
        return false;
    }

    @Override
    public List<Component> tooltip(final MachineView v, final double x, final double y) {
        final MachineBlockEntity machine = v.machine();
        final Energy energy = machine.power().energy();
        if (MachineScreenLayout.on(x, y, METER_X - 4, METER_Y - 4, METER_WIDTH + 8, METER_HEIGHT + 8)) {
            return List.of(GameText.component(MachineScreenTexts.TIP_METER.with(energy.rate(machine.drawn()),
                    energy.rate(MachineScreenLayout.meterMark(this.peak)))));
        }
        if (onLcd(x, y)) {
            return this.statistics ? statisticsTooltip(v.menu().history(), machine) : readingsTooltip(machine);
        }
        if (MachineScreenLayout.on(x, y, SWITCH_X, SWITCH_Y, SWITCH_WIDTH, SWITCH_HEIGHT)) {
            return List.of(GameText.component(MachineScreenTexts.TIP_SWITCH.with(
                    (machine.control().on() ? MachineScreenTexts.ON : MachineScreenTexts.OFF).text())));
        }
        final boolean tanks = TankWindow.of(machine);
        if (MachineScreenLayout.on(x, y, GLASS_X - 3, GLASS_Y - 4, GLASS_WIDTH + 6, GLASS_HEIGHT + 8)) {
            return tanks ? List.of(stored(machine)) : glassTooltip(machine);
        }
        if (tanks && TankWindow.onGlasses(x, y)) {
            return glassTooltip(machine);
        }
        if (RecipeViewers.any() && onProgress(v, x, y)) {
            return List.of(GameText.component(MachineScreenTexts.TIP_RECIPES));
        }
        return List.of();
    }

    /* The LCD's readings told in full: its state, what the machine says of it, and what a click turns to. */
    static List<Component> readingsTooltip(final MachineBlockEntity machine) {
        final List<Component> lines = new ArrayList<>();
        lines.add(GameText.component(MachineBlockEntity.STATUS_LINE.with(machine.status().text())));
        if (!machine.note().isEmpty()) {
            lines.add(GameText.component(machine.note()));
        }
        lines.add(GameText.component(MachineScreenTexts.TIP_LCD_STATISTICS.with(MINUTES))
                .withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    /*
     * The page of statistics told in full: what it makes a minute and the most it made, what it draws now and on the
     * whole, how much of the last minute it worked, and what last jammed it, amber.
     */
    static List<Component> statisticsTooltip(final MachineHistory history, final MachineBlockEntity machine) {
        final Energy energy = machine.power().energy();
        final UnitFormatter format = UnitFormatter.forCurrentLocale();
        final List<Component> lines = new ArrayList<>();
        lines.add(GameText.component(MachineScreenTexts.TIP_STATISTICS.with(MINUTES)));
        if (history.made().isEmpty()) {
            lines.add(GameText.component(MachineScreenTexts.TIP_NO_READING.with(MachineHistory.READING_SECONDS))
                    .withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(GameText.component(MachineScreenTexts.TIP_MADE.with(format.compact(machine.perMinute()),
                    format.compact(Math.max(machine.perMinute(), history.mostMade()))))
                    .withStyle(ChatFormatting.GRAY));
            lines.add(GameText.component(MachineScreenTexts.TIP_POWER.with(energy.rate(history.lastPower()),
                    energy.rate(history.averagePower()))).withStyle(ChatFormatting.GRAY));
        }
        lines.add(GameText.component(MachineScreenTexts.TIP_EFFICIENCY.with(history.efficiency(),
                history.workedTicks() / TICKS_A_SECOND)).withStyle(ChatFormatting.GRAY));
        history.stop().ifPresent(stop -> lines.add(GameText.component(jam(history.stoppedSecondsAgo(), stop))
                .withColor(MachineArt.PALETTE.get().lampWait() & RGB)));
        lines.add(GameText.component(MachineScreenTexts.TIP_LCD_READINGS).withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    /* What last jammed it, {@code seconds} ago, in seconds under a minute and in minutes after. */
    private static Text jam(final int seconds, final MachineStatus stop) {
        if (seconds < SECONDS_A_MINUTE) {
            return MachineScreenTexts.TIP_JAM_SECONDS.with(seconds, stop.text());
        }
        final int minutes = seconds / SECONDS_A_MINUTE;
        return minutes == 1 ? MachineScreenTexts.TIP_JAM_MINUTE.with(stop.text())
                : MachineScreenTexts.TIP_JAM_MINUTES.with(minutes, stop.text());
    }

    /* Whether ({@code x}, {@code y}) is on the LCD or its bezel. */
    private static boolean onLcd(final double x, final double y) {
        return MachineScreenLayout.on(x, y, LCD_X - 3, LCD_Y - 3, LCD_WIDTH + 6, LCD_HEIGHT + 6);
    }

    /* Whether the pointer is on a processing machine's progress, its lanes' arrows or its bar. */
    private static boolean onProgress(final MachineView v, final double x, final double y) {
        if (!(v.machine() instanceof ProcessingMachineBlockEntity processing)) {
            return false;
        }
        if (TankWindow.of(processing)) {
            return TankWindow.onArrow(x, y);
        }
        final ProcessingMachineBlockEntity.Layout layout = processing.layout();
        return MachineScreenLayout.onProgress(x, y, layout.lanes(), layout.inputs(), layout.outputs());
    }

    /*
     * The LCD's two lines, {@code room} wide: what it made the last minute, then how far its work is and what it draws,
     * or its state.
     */
    private static List<String> lcdLines(final MachineView v, final int room) {
        final MachineBlockEntity machine = v.machine();
        if (!machine.note().isEmpty()) {
            // A machine that says why it waits, or what it does, shows that under the word, in place of its count.
            return List.of(GameText.resolve(lcdWord(machine.status())),
                    along(v, GameText.resolve(machine.note()), room));
        }
        final String count = machine.perMinute() > 0 || machine.running()
                ? GameText.resolve(MachineScreenTexts.PER_MINUTE.with(UnitFormatter.forCurrentLocale()
                        .compact(machine.perMinute())))
                : GameText.resolve(MachineScreenTexts.NO_COUNT);
        if (machine.status() != MachineStatus.WORKING) {
            return List.of(count, GameText.resolve(lcdWord(machine.status())));
        }
        final int percent = machine instanceof ProcessingMachineBlockEntity processing
                && processing.getMaxProgress() > 0
                ? processing.getProgress() * PERCENT / processing.getMaxProgress() : 0;
        return List.of(count, GameText.resolve(MachineScreenTexts.PROGRESS.with(percent)) + "  "
                + GameText.resolve(machine.power().energy().rate(machine.drawn())));
    }

    /*
     * What the LCD shows of a line now: all of it when {@code room} takes it; a longer one runs along the screen a
     * letter at a time, resting at its start, so it is read whole there and not only in a tooltip.
     */
    private static String along(final MachineView v, final String line, final int room) {
        if (MachineArt.width(v.font(), line) <= room) {
            return line;
        }
        final String loop = line + LCD_GAP;
        final int step = (int) (v.tick() / TICKS_A_LETTER) % (loop.length() + LCD_REST);
        return loop.substring(Math.max(0, step - LCD_REST)) + loop;
    }

    /* The LCD's short word for what keeps a machine from working. */
    private static TextKey lcdWord(final MachineStatus status) {
        return switch (status) {
            case WORKING -> MachineScreenTexts.LCD_WORKING;
            case NOT_FORMED -> MachineScreenTexts.LCD_NOT_FORMED;
            case WAITING -> MachineScreenTexts.LCD_WAITING;
            case LOCKED -> MachineScreenTexts.LCD_LOCKED;
            case OUTPUT_FULL -> MachineScreenTexts.LCD_OUTPUT_FULL;
            case NO_ENERGY -> MachineScreenTexts.LCD_NO_ENERGY;
            case UNDERVOLTAGE -> MachineScreenTexts.LCD_UNDERVOLTAGE;
            case OVERVOLTAGE -> MachineScreenTexts.LCD_OVERVOLTAGE;
            case FUSE_BLOWN -> MachineScreenTexts.LCD_FUSE_BLOWN;
            case TOO_SLOW -> MachineScreenTexts.LCD_TOO_SLOW;
            case OVERHEATED -> MachineScreenTexts.LCD_OVERHEATED;
            case DAMAGED -> MachineScreenTexts.LCD_DAMAGED;
            case OFF_BY_REDSTONE -> MachineScreenTexts.LCD_OFF_BY_REDSTONE;
            case SWITCHED_OFF -> MachineScreenTexts.LCD_SWITCHED_OFF;
        };
    }

    /* The process window: its bolted bezel, the dark behind it, its slots, and each lane's arrow. */
    private static void processWindow(final MachineView v) {
        final GuiGraphics g = v.g();
        final int x0 = v.x(PROCESS_X);
        final int y0 = v.y(PROCESS_Y);
        final int x1 = v.x(PROCESS_RIGHT);
        final int y1 = v.y(PROCESS_BOTTOM);
        MachineArt.bezel(g, x0, y0, x1, y1, true);
        for (int y = y0 + 3; y < y1 - 3; y++) {
            MachineArt.hline(g, x0 + 3, x1 - 3, y, MachineArt.mix(MachineArt.rgb(34, 38, 44),
                    MachineArt.rgb(16, 18, 22), (y - y0 - 3) / (double) (y1 - y0 - 6)));
        }
        for (final Slot slot : v.menu().faceSlots()) {
            MachineArt.slot(g, v.left() + slot.x - 1, v.top() + slot.y - 1);
        }
        if (!(v.machine() instanceof ProcessingMachineBlockEntity processing)) {
            return;
        }
        final ProcessingMachineBlockEntity.Layout layout = processing.layout();
        if (TankWindow.of(processing)) {
            TankWindow.draw(v, layout, share(processing.getProgress(), processing.getMaxProgress()));
            return;
        }
        final int lit = MachineArt.PALETTE.get().lampRun();
        if (MachineScreenLayout.fits(layout.lanes(), layout.inputs(), layout.outputs())) {
            for (int lane = 0; lane < layout.lanes(); lane++) {
                MachineArt.arrow(g, v.x(MachineScreenLayout.arrowX(layout.inputs())),
                        v.y(MachineScreenLayout.laneY(lane, layout.lanes()) + LANE_PITCH / 2 - 1),
                        share(processing.progress(lane), processing.maxProgress(lane)), lit);
            }
            return;
        }
        final int barTop = y1 - 3 - 4;
        MachineArt.fill(g, x0 + 6, barTop, x1 - 6, barTop + 2, MachineArt.rgb(46, 50, 56));
        MachineArt.fill(g, x0 + 6, barTop, x0 + 6 + (int) Math.round((x1 - x0 - 12)
                * share(processing.getProgress(), processing.getMaxProgress())), barTop + 2, lit);
    }

    /*
     * A sight glass at the face's ({@code faceX}, {@code faceY}), {@code height} tall, of the machine's tank
     * {@code index} (its liquids in and out first, then each state of matter's), or of its stored energy for a
     * machine with no such tank; what it holds, in words, or nothing when it holds nothing.
     */
    static String glass(final MachineView v, final int faceX, final int faceY, final int height, final int index) {
        final GuiGraphics g = v.g();
        final MachineBlockEntity machine = v.machine();
        final int x = v.x(faceX);
        final int y = v.y(faceY);
        final List<FluidTank> fluids = fluidTanks(machine);
        final List<MatterTank> matters = matterTanks(machine);
        final String label;
        if (index < fluids.size()) {
            final FluidTank tank = fluids.get(index);
            final FluidStack held = tank.getFluid();
            MachineArt.glassBrackets(g, x, y, height);
            final int top = MachineArt.glassTop(y, height, share(held.getAmount(), tank.getCapacity()));
            final int tint = held.isEmpty() ? MachineArt.PALETTE.get().water() : fluidTiles(g, held, x, top,
                    y + height);
            MachineArt.glassFront(g, x, y, height, top, tint, v.tick(), v.working());
            label = held.isEmpty() ? "" : held.getHoverName().getString();
        } else if (index - fluids.size() < matters.size()) {
            final MatterTank matter = matters.get(index - fluids.size());
            final Optional<MatterStack> held = matter.held();
            final int colour = held.map(stack -> 0xFF << 24 | stack.material().colour())
                    .orElse(MachineArt.PALETTE.get().water());
            MachineArt.sightGlass(g, x, y, height, share(held.map(MatterStack::amount).orElse(0L),
                    matter.capacity()), colour, v.tick(), v.working());
            label = held.map(stack -> GameText.resolve(stack.material().name())).orElse("");
        } else {
            MachineArt.sightGlass(g, x, y, height, share(machine.power().stored(),
                    machine.capacityShown()), MachineArt.PALETTE.get().lampWait(), v.tick(), v.working());
            label = GameText.resolve(machine.power().energy().unit().symbol());
        }
        return label;
    }

    /*
     * The glass of the machine's tank {@code index}, lying at the face's ({@code faceX}, {@code faceY}), what it holds
     * named over it, or {@code empty} while it holds nothing or there is no such tank.
     */
    static void feed(final MachineView v, final int faceX, final int faceY, final int width, final int index,
                     final String empty) {
        final MachineBlockEntity machine = v.machine();
        final List<FluidTank> fluids = fluidTanks(machine);
        final List<MatterTank> matters = matterTanks(machine);
        double share = 0.0;
        int colour = MachineArt.PALETTE.get().water();
        boolean held = false;
        if (index >= 0 && index < fluids.size()) {
            final FluidStack fluid = fluids.get(index).getFluid();
            share = share(fluid.getAmount(), fluids.get(index).getCapacity());
            held = !fluid.isEmpty();
            colour = held ? 0xFF << 24 | ThingColours.of(fluid.getFluid()) : colour;
        } else if (index >= 0 && index - fluids.size() < matters.size()) {
            final MatterTank matter = matters.get(index - fluids.size());
            share = share(matter.held().map(MatterStack::amount).orElse(0L), matter.capacity());
            held = matter.held().isPresent();
            colour = matter.held().map(stack -> 0xFF << 24 | stack.material().colour()).orElse(colour);
        }
        MachineArt.feed(v.g(), v.font(), v.x(faceX), v.y(faceY), width, share, colour, held ? symbol(machine, index)
                : empty, held, v.tick(), v.working());
    }

    /*
     * The machine's liquid tank a glass of {@code fluids} shows, among its tanks in when {@code side} is one of them,
     * among its tanks out otherwise: the one holding one of them, else the first empty one, which is where it would
     * go; -1 when every one holds another.
     */
    static int tankFor(final MachineBlockEntity machine, final Set<ResourceLocation> fluids, final int side) {
        final List<FluidTank> tanks = fluidTanks(machine);
        final int inputs = machine instanceof ProcessingMachineBlockEntity processing
                ? processing.layout().inputTanks() : 0;
        final int from = side < inputs ? 0 : inputs;
        final int to = side < inputs ? inputs : tanks.size();
        int empty = -1;
        for (int index = from; index < to; index++) {
            final FluidStack held = tanks.get(index).getFluid();
            if (!held.isEmpty() && fluids.contains(BuiltInRegistries.FLUID.getKey(held.getFluid()))) {
                return index;
            }
            empty = empty < 0 && held.isEmpty() ? index : empty;
        }
        return empty;
    }

    /*
     * What the machine's tank {@code index} holds, as short as a panel writes it: its formula or its symbol when the
     * material has one, else its name; a dash when it holds nothing or the machine has no such tank.
     */
    static String symbol(final MachineBlockEntity machine, final int index) {
        final List<FluidTank> fluids = fluidTanks(machine);
        final List<MatterTank> matters = matterTanks(machine);
        if (index < fluids.size()) {
            final FluidStack held = fluids.get(index).getFluid();
            return held.isEmpty() ? EMPTY_TANK : written(held);
        }
        if (index - fluids.size() < matters.size()) {
            return matters.get(index - fluids.size()).held().map(stack -> written(stack.material()))
                    .orElse(EMPTY_TANK);
        }
        return EMPTY_TANK;
    }

    /** {@code fluid} as short as a panel writes it: its material's formula or symbol when it has one, else its name. */
    public static String written(final FluidStack fluid) {
        return MaterialLiquids.materialOf(fluid.getFluid()).flatMap(StandardFace::symbol)
                .orElse(fluid.getHoverName().getString().toUpperCase(Locale.ROOT));
    }

    /** {@code material} as short as a panel writes it: its formula or its symbol when it has one, else its name. */
    public static String written(final Material material) {
        return symbol(material).orElse(GameText.resolve(material.name()).toUpperCase(Locale.ROOT));
    }

    /* The fluid's own texture tiled in the glass from {@code top} down, shaded deeper below; its tint. */
    private static int fluidTiles(final GuiGraphics g, final FluidStack held, final int x, final int top,
                                  final int bottom) {
        final IClientFluidTypeExtensions client = IClientFluidTypeExtensions.of(held.getFluid());
        final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(client.getStillTexture(held));
        final int tint = client.getTintColor(held);
        Draw.pushScissor(g, x, top, x + TILE, bottom);
        for (int ty = bottom - TILE; ty > top - TILE; ty -= TILE) {
            g.blit(x, ty, 0, TILE, TILE, sprite, (tint >> 16 & 0xFF) / 255F, (tint >> 8 & 0xFF) / 255F,
                    (tint & 0xFF) / 255F, 1F);
        }
        Draw.popScissor(g);
        for (int yy = top; yy < bottom; yy++) {
            MachineArt.hline(g, x, x + TILE, yy, MachineArt.alpha(DEEP, (int) (DEEPEST * (yy - top)
                    / (double) Math.max(1, bottom - top))));
        }
        return 0xFF << 24 | tint;
    }

    /* Every tank's contents, or the stored energy for a machine with none. */
    static List<Component> glassTooltip(final MachineBlockEntity machine) {
        final List<Component> lines = new ArrayList<>();
        if (machine instanceof ProcessingMachineBlockEntity processing) {
            final ProcessingMachineBlockEntity.Layout layout = processing.layout();
            for (int i = 0; i < layout.inputTanks(); i++) {
                lines.add(tankLine(processing.inputTank(i)));
            }
            for (int i = 0; i < layout.outputTanks(); i++) {
                lines.add(tankLine(processing.outputTank(i)));
            }
            for (final MatterState state : MatterState.values()) {
                for (final MatterTank tank : processing.matter().inputs(state)) {
                    lines.add(matterLine(tank));
                }
                for (final MatterTank tank : processing.matter().outputs(state)) {
                    lines.add(matterLine(tank));
                }
            }
        }
        return lines.isEmpty() ? List.of(stored(machine)) : lines;
    }

    /*
     * What a sight glass of {@code fluids}, on the side of the machine's tank {@code side}, tells: the line its liquid
     * comes by or goes to and what is there now, for a machine that names it; else every tank.
     */
    static List<Component> glassTooltip(final MachineBlockEntity machine, final Set<ResourceLocation> fluids,
                                        final int side) {
        final List<FluidTank> tanks = fluidTanks(machine);
        if (machine instanceof ProcessingMachineBlockEntity processing && side < tanks.size()) {
            for (final ResourceLocation fluid : fluids) {
                final Optional<Text> name = processing.tankName(fluid, side < processing.layout().inputTanks());
                if (name.isPresent()) {
                    final int shown = tankFor(machine, fluids, side);
                    return List.of(GameText.component(name.get()), tankLine(shown < 0
                            ? new FluidTank(tanks.get(side).getCapacity()) : tanks.get(shown)));
                }
            }
        }
        return glassTooltip(machine);
    }

    private static Component stored(final MachineBlockEntity machine) {
        final Energy energy = machine.power().energy();
        return GameText.component(MachineScreenTexts.TIP_STORED.with(energy.amount(machine.power().stored()),
                energy.amount(machine.capacityShown())));
    }

    private static Component tankLine(final FluidTank tank) {
        final UnitFormatter format = UnitFormatter.forCurrentLocale();
        final FluidStack held = tank.getFluid();
        return held.isEmpty()
                ? GameText.component(MachineScreenTexts.TIP_EMPTY_TANK.with(format.compact(tank.getCapacity())))
                : GameText.component(MachineScreenTexts.TIP_TANK.with(GameText.of(held.getHoverName()),
                        format.compact(held.getAmount()), format.compact(tank.getCapacity())));
    }

    private static Component matterLine(final MatterTank tank) {
        final UnitFormatter format = UnitFormatter.forCurrentLocale();
        final Optional<MatterStack> held = tank.held();
        return held.isEmpty()
                ? GameText.component(MachineScreenTexts.TIP_EMPTY_TANK.with(format.compact(tank.capacity())))
                : GameText.component(MachineScreenTexts.TIP_TANK.with(held.get().material().name(),
                        format.compact(held.get().amount()), format.compact(tank.capacity())));
    }

    /* A material's formula, or its symbol, when it has either. */
    private static Optional<String> symbol(final Material material) {
        return material.value(MaterialProperties.FORMULA).or(() -> material.value(MaterialProperties.SYMBOL));
    }

    /* Its liquid tanks, those in, then those out. */
    private static List<FluidTank> fluidTanks(final MachineBlockEntity machine) {
        final List<FluidTank> out = new ArrayList<>();
        if (machine instanceof ProcessingMachineBlockEntity processing) {
            for (int i = 0; i < processing.layout().inputTanks(); i++) {
                out.add(processing.inputTank(i));
            }
            for (int i = 0; i < processing.layout().outputTanks(); i++) {
                out.add(processing.outputTank(i));
            }
        }
        return out;
    }

    /* Its tanks of matter, each state's in turn, those in, then those out. */
    private static List<MatterTank> matterTanks(final MachineBlockEntity machine) {
        final List<MatterTank> out = new ArrayList<>();
        if (machine instanceof ProcessingMachineBlockEntity processing) {
            for (final MatterState state : MatterState.values()) {
                out.addAll(processing.matter().inputs(state));
                out.addAll(processing.matter().outputs(state));
            }
        }
        return out;
    }

    private static double share(final long part, final long whole) {
        return whole <= 0 ? 0.0 : Math.max(0.0, Math.min(1.0, part / (double) whole));
    }
}
