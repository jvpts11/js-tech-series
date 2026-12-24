/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.integration.create.RotationalScanner;
import dev.jstech.computers.integration.create.RotationalScannerMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.screen.CoreContainerScreen;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static dev.jstech.computers.gui.layout.RotationalScannerLayout.BAR_W;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.BAR_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.BAR_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.BUTTON_H;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.BUTTON_W;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.COUNT_GAP;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.COUNT_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.FACE_H;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.FACE_W;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.FACE_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.FACE_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.HEIGHT;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.LAMP_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.LAMP_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.LCD_H;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.LCD_W;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.LCD_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.LCD_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.NEXT_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.PICK_LABEL_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.PICK_LABEL_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.PICK_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.PLATE_H;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.PLATE_MOST;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.PLATE_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.PLATE_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.PREV_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.SCOPE_R;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.SCOPE_ROOM;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.SCOPE_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.SCOPE_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.STRESS_LABEL_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.STRESS_LABEL_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.TITLE_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.TOTAL_X;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.TOTAL_Y;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.WIDTH;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.onButton;
import static dev.jstech.computers.gui.layout.RotationalScannerLayout.onScope;

/**
 * A Rotational Scanner's screen (computers/docs/design/implementation.md, "Create"): its steel face as designed. The
 * scope draws the kinetic network it reads as it stands, seen from above round the scanner, each block a letter in a
 * box and each two blocks joined a line, the sweep turning over them; the block picked is bracketed and read out on the
 * LCD. The buttons, or a click on the scope, pick another; the meter shows the network's stress against its capacity
 * and the lamps say whether it reads a network and whether that network is overstressed. Its name is typed straight
 * onto its plate.
 */
public final class RotationalScannerScreen extends CoreContainerScreen<RotationalScannerMenu> {

    private DeviceNamePlate name;
    private int picked;
    /* The scan the scope was last drawn for, and where each of its blocks stands on the scope and what joins them. */
    private RotationalScanner.Scan drawnFor;
    private int[][] spots = new int[0][];
    private List<int[]> links = List.of();

    /* How long the sweep takes to turn once, in ticks; where it starts; the most a block is apart on the scope. */
    private static final double SWEEP_TICKS = 34.0;
    private static final double SWEEP_START = Math.toRadians(70);
    private static final double MOST_SPACING = 14.0;
    /* How near a click must land to a block on the scope to pick it. */
    private static final int PICK_REACH = 6;

    public RotationalScannerScreen(final RotationalScannerMenu menu, final Inventory inventory,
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
            final int count = menu.scan().members().size();
            if (count > 0 && onButton(PREV_X, x, y)) {
                picked = Math.floorMod(picked - 1, count);
                return true;
            }
            if (count > 0 && onButton(NEXT_X, x, y)) {
                picked = Math.floorMod(picked + 1, count);
                return true;
            }
            if (onScope(x, y)) {
                final int hit = blockAt(x, y);
                if (hit >= 0) {
                    picked = hit;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Which block of the scan is picked, from 0. */
    public int picked() {
        return picked;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
        name = new DeviceNamePlate(font, leftPos + PLATE_X + 8, topPos + PLATE_Y + 2, PLATE_MOST - 16, PLATE_H - 3,
                menu, GameText.resolve(RotationalScanner.DEFAULT_NAME), name);
        addWidget(name.widget());
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        final MachineArt.Colours art = MachineArt.PALETTE.get();
        final RotationalScanner.Scan scan = menu.scan();
        final List<RotationalScanner.Member> members = scan.members();
        picked = members.isEmpty() ? 0 : Math.min(picked, members.size() - 1);
        MachineArt.window(g, x, y, x + WIDTH, y + HEIGHT, 0, 0);
        Draw.text(g, font, title, x + TITLE_X, y + TITLE_Y, art.title());
        IntegrationPanels.face(g, IntegrationPanels.SCANNER_FACE, x + FACE_X, y + FACE_Y, FACE_W, FACE_H);
        scope(g, x, y, scan, partialTick);
        name.plate(g, font, x + PLATE_X, y + PLATE_Y, PLATE_MOST);
        final int plateEnd = x + PLATE_X + Math.min(PLATE_MOST, MachineArt.width(font,
                name.shown().toUpperCase(Locale.ROOT)) + 16);
        MachineArt.engrave(g, font, GameText.resolve(IntegrationScreenTexts.BLOCKS.with(members.size())),
                plateEnd + COUNT_GAP, y + COUNT_Y, false);
        MachineArt.lcd(g, font, x + LCD_X, y + LCD_Y, LCD_W, LCD_H, lcdLines(members), !members.isEmpty(), false);
        IntegrationPanels.steelButton(g, font, x + PREV_X, y + PICK_Y, BUTTON_W, BUTTON_H, "<",
                hover(mouseX, mouseY, PREV_X, PICK_Y, BUTTON_W, BUTTON_H));
        IntegrationPanels.steelButton(g, font, x + NEXT_X, y + PICK_Y, BUTTON_W, BUTTON_H, ">",
                hover(mouseX, mouseY, NEXT_X, PICK_Y, BUTTON_W, BUTTON_H));
        MachineArt.engrave(g, font, GameText.resolve(IntegrationScreenTexts.BLOCK_OF.with(members.isEmpty() ? 0
                : picked + 1, members.size())), x + PICK_LABEL_X, y + PICK_LABEL_Y, true);
        stress(g, x, y, scan);
        IntegrationPanels.lampLabel(g, font, x + LAMP_X[0], y + LAMP_Y, art.lampRun(), !members.isEmpty(),
                GameText.resolve(IntegrationScreenTexts.SCAN));
        IntegrationPanels.lampLabel(g, font, x + LAMP_X[1], y + LAMP_Y, art.lampFault(), scan.overstressed(),
                GameText.resolve(IntegrationScreenTexts.OVER));
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
        /* Every word is engraved on the face as it is drawn. */
    }

    /* The scope: the sweep, then the network over it, the light on its glass last. */
    private void scope(final GuiGraphics g, final int x, final int y, final RotationalScanner.Scan scan,
                       final float partialTick) {
        final double ticks = minecraft == null || minecraft.level == null ? 0.0
                : minecraft.level.getGameTime() + partialTick;
        IntegrationPanels.sweep(g, x + SCOPE_X, y + SCOPE_Y, SCOPE_R, SWEEP_START - ticks / SWEEP_TICKS * 2 * Math.PI);
        place(scan);
        for (final int[] link : links) {
            IntegrationPanels.scopeLink(g, x + spots[link[0]][0], y + spots[link[0]][1], x + spots[link[1]][0],
                    y + spots[link[1]][1]);
        }
        final List<RotationalScanner.Member> members = scan.members();
        for (int i = 0; i < members.size(); i++) {
            if (i != picked) {
                IntegrationPanels.scopeBlock(g, font, x + spots[i][0], y + spots[i][1], members.get(i).mark(), false);
            }
        }
        if (!members.isEmpty()) {
            IntegrationPanels.scopeBlock(g, font, x + spots[picked][0], y + spots[picked][1],
                    members.get(picked).mark(), true);
        }
        IntegrationPanels.roundShine(g, x + SCOPE_X, y + SCOPE_Y, SCOPE_R - 4);
    }

    /*
     * Where each block of {@code scan} stands on the scope, seen from above with the scanner in the middle, spread to
     * fill it; and which blocks touch, a line each: worked out once a scan.
     */
    private void place(final RotationalScanner.Scan scan) {
        if (scan == drawnFor) {
            return;
        }
        drawnFor = scan;
        final List<RotationalScanner.Member> members = scan.members();
        final BlockPos centre = menu.devicePos();
        int extent = 1;
        for (final RotationalScanner.Member member : members) {
            extent = Math.max(extent, Math.max(Math.abs(member.pos().getX() - centre.getX()),
                    Math.abs(member.pos().getZ() - centre.getZ())));
        }
        final double spacing = Math.min(MOST_SPACING, (double) SCOPE_ROOM / extent);
        spots = new int[members.size()][];
        final Map<BlockPos, Integer> at = new HashMap<>();
        for (int i = 0; i < members.size(); i++) {
            final BlockPos pos = members.get(i).pos();
            spots[i] = new int[] {SCOPE_X + (int) Math.round((pos.getX() - centre.getX()) * spacing),
                    SCOPE_Y + (int) Math.round((pos.getZ() - centre.getZ()) * spacing)};
            at.put(pos, i);
        }
        final List<int[]> found = new ArrayList<>();
        for (int i = 0; i < members.size(); i++) {
            final BlockPos pos = members.get(i).pos();
            for (final BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                final Integer other = at.get(near);
                if (other != null && other > i) {
                    found.add(new int[] {i, other});
                }
            }
        }
        links = List.copyOf(found);
    }

    /* The block of the scope at ({@code x}, {@code y}) in the screen's space, the nearest within reach; -1 for none. */
    private int blockAt(final int x, final int y) {
        int best = -1;
        double nearest = PICK_REACH + 0.5;
        for (int i = 0; i < spots.length; i++) {
            final double d = Math.hypot(spots[i][0] - x, spots[i][1] - y);
            if (d < nearest) {
                nearest = d;
                best = i;
            }
        }
        return best;
    }

    /* What the LCD reads of the block picked: its name, its speed and load, where it stands. */
    private List<String> lcdLines(final List<RotationalScanner.Member> members) {
        if (members.isEmpty()) {
            return List.of(GameText.resolve(IntegrationScreenTexts.NO_NETWORK));
        }
        final RotationalScanner.Member member = members.get(picked);
        final long load = member.source() ? member.capacity() : member.stress();
        return List.of(member.block().toUpperCase(Locale.ROOT),
                GameText.resolve(IntegrationScreenTexts.SPEED_AND_LOAD.with(member.speed(), grouped(load))),
                GameText.resolve(IntegrationScreenTexts.AT.with(member.pos().getX(), member.pos().getY(),
                        member.pos().getZ())));
    }

    /* The network's stress: its word, the meter across, and the numbers under it. */
    private void stress(final GuiGraphics g, final int x, final int y, final RotationalScanner.Scan scan) {
        final long top = Math.max(1L, Math.max(scan.capacity(), scan.stress()));
        final List<String> marks = new ArrayList<>();
        for (int i = 0; i <= 4; i++) {
            marks.add(kilo(top * i / 4));
        }
        MachineArt.engrave(g, font, GameText.resolve(IntegrationScreenTexts.NETWORK_STRESS), x + STRESS_LABEL_X,
                y + STRESS_LABEL_Y, false);
        IntegrationPanels.barMeter(g, font, x + BAR_X, y + BAR_Y, BAR_W, (double) scan.stress() / top, marks);
        MachineArt.engrave(g, font, GameText.resolve(IntegrationScreenTexts.TOTAL.with(grouped(scan.stress()),
                grouped(scan.capacity()))), x + TOTAL_X, y + TOTAL_Y, true);
    }

    /* An amount with its thousands grouped: 3,904. */
    private static String grouped(final long amount) {
        return String.format(Locale.ROOT, "%,d", amount);
    }

    /* An amount as the meter's scale writes it: 0, 2K, 4K, 6.5K. */
    private static String kilo(final long amount) {
        if (amount < 1000L) {
            return Long.toString(amount);
        }
        final String written = String.format(Locale.ROOT, "%.1f", amount / 1000.0);
        return (written.endsWith(".0") ? written.substring(0, written.length() - 2) : written) + "K";
    }
}
