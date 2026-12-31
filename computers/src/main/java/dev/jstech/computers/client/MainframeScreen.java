/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.MainframeLayout;
import dev.jstech.computers.menu.MainframeMenu;
import dev.jstech.core.jstechseries.network.FailoverRole;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/**
 * The Mainframe's assembly screen: its cabinet with its cards in two I/O cages and its disks at the front, the
 * operations it has queued, running and done under the case, and on its front panel what it moves a tick, its parallel
 * queues (each queue's speed in the tooltip), its RAM buffer and its network; its switches are auto start and failover.
 */
public class MainframeScreen extends AbstractCabinetScreen<MainframeMenu> {

    private static final int PARTITIONS = 2;
    /* Where the processors' seats begin among the menu's, after the board's and the supply's. */
    private static final int FIRST_CPU_SLOT = 2;
    private static final int FIRST_RAM_SLOT = FIRST_CPU_SLOT + MainframeBlockEntity.CPU_SLOTS;
    private static final int LEGEND_PAD = 4;
    private static final int LEGEND_LAMP = 3;
    private static final int LEGEND_LAMP_Y = 6;
    private static final int LEGEND_TEXT_Y = 5;
    private static final int LEGEND_GAP = 3;
    private static final int LEGEND_SPACE = 10;

    public MainframeScreen(final MainframeMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
    }

    /** Window-relative centre of the power button (client tests press it the way the player does). */
    public static int powerButtonX() {
        final Box power = MainframeLayout.geometry().power();
        return power.x() + power.w() / 2;
    }

    public static int powerButtonY() {
        final Box power = MainframeLayout.geometry().power();
        return power.y() + power.h() / 2;
    }

    /** A maker's own Mainframe draws its case and board with its cabinet's pictures; every seat stands alike. */
    @Override
    protected AssemblyGeometry makeGeometry() {
        final String picture = menu.cabinetPicture();
        return picture == null ? MainframeLayout.geometry() : MainframeLayout.geometry(picture);
    }

    /**
     * A Pakard Hyperdome says its cabinet's two partitions, the Mainframe and its standby, which takes over by itself
     * when the Mainframe falls; every other Mainframe is a Mainframe.
     */
    @Override
    protected String machineTitle() {
        return GameText.resolve(hyperdome() ? AssemblyTexts.TITLE_HYPERDOME : AssemblyTexts.TITLE_MAINFRAME);
    }

    /**
     * A Hyperdome's partitions: a frame round each one's sockets and banks on the board, partition 0 in the accent and
     * partition 1, the standby, in amber (computers/docs/design/computers.md).
     */
    @Override
    protected void drawOnCase(final GuiGraphics g, final int x, final int y) {
        if (!hyperdome()) {
            return;
        }
        for (int partition = 0; partition < PARTITIONS; partition++) {
            if (!shown(partition)) {
                continue;
            }
            final int colour = partitionColour(partition);
            for (final Box frame : MainframeLayout.partitionFrames(geometry(), partition)) {
                final int x0 = x + frame.x();
                final int y0 = y + frame.y();
                final int x1 = x0 + frame.w();
                final int y1 = y0 + frame.h();
                g.fill(x0, y0, x1, y0 + 1, colour);
                g.fill(x0, y1 - 1, x1, y1, colour);
                g.fill(x0, y0, x0 + 1, y1, colour);
                g.fill(x1 - 1, y0, x1, y1, colour);
            }
        }
    }

    /**
     * A Hyperdome's strip under its case says its partitions, each beside its colour, and its service panel says the
     * partition that takes over in place of a failover switch: the standby is built into its cabinet.
     */
    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        if (!hyperdome()) {
            return;
        }
        final Box strip = geometry().operations();
        if (strip != null) {
            final int left = leftPos + strip.x();
            final int top = topPos + strip.y();
            JsTechTheme.panel(g, left, top, strip.w(), strip.h());
            // The one with a processor is the Mainframe: pulled out of partition 0, the other has the work by itself.
            final int main = mainPartition();
            final String mainframe = GameText.resolve(AssemblyTexts.PARTITION_MAINFRAME);
            final String standby = GameText.resolve(AssemblyTexts.STANDBY);
            final String[] roles = main == 0 ? new String[] {mainframe, standby} : new String[] {standby, mainframe};
            int cx = left + LEGEND_PAD;
            for (int partition = 0; partition < PARTITIONS; partition++) {
                if (!shown(partition)) {
                    continue;
                }
                final int colour = partitionColour(partition);
                g.fill(cx, top + LEGEND_LAMP_Y, cx + LEGEND_LAMP, top + LEGEND_LAMP_Y + LEGEND_LAMP, colour);
                cx += LEGEND_LAMP + LEGEND_GAP;
                final String name = GameText.resolve(AssemblyTexts.PARTITION.with(partition));
                JsTechTheme.textS(g, font, name, cx, top + LEGEND_TEXT_Y, colour);
                cx += JsTechTheme.widthS(font, name) + LEGEND_GAP;
                JsTechTheme.textS(g, font, roles[partition], cx, top + LEGEND_TEXT_Y, JsTechTheme.text());
                cx += JsTechTheme.widthS(font, roles[partition]) + LEGEND_SPACE;
            }
        }
        final Box row = geometry().serviceSwitch(1);
        final int rx = leftPos + row.x();
        final int ry = topPos + row.y();
        JsTechTheme.panel(g, rx, ry, row.w(), row.h());
        JsTechTheme.textS(g, font, GameText.resolve(AssemblyTexts.FAILOVER), rx + 3, ry + 3, JsTechTheme.dim());
        final int other = 1 - mainPartition();
        JsTechTheme.textSRight(g, font, GameText.resolve(standsBy() ? AssemblyTexts.NPAR.with(other)
                : AssemblyTexts.NONE.text()), rx + row.w() - 3, ry + 3,
                standsBy() ? partitionColour(other) : JsTechTheme.dim());
    }

    @Override
    protected String stateWord() {
        if (menu.networkState() == MainframeBlockEntity.NET_STATE_CONFLICT) {
            return GameText.resolve(AssemblyTexts.CONFLICT);
        }
        if (!menu.buildValid()) {
            return GameText.resolve(AssemblyTexts.OFFLINE);
        }
        if (menu.isRunning() && menu.thermal().throttled()) {
            return GameText.resolve(AssemblyTexts.THROTTLED);
        }
        if (menu.isRunning()) {
            // A Passive Failover member is powered and synced, not orchestrating.
            return GameText.resolve(menu.failoverRole() == FailoverRole.PASSIVE ? AssemblyTexts.STANDBY
                    : AssemblyTexts.ONLINE);
        }
        return GameText.resolve(AssemblyTexts.READY);
    }

    @Override
    protected int stateColour() {
        if (menu.networkState() == MainframeBlockEntity.NET_STATE_CONFLICT || !menu.buildValid()) {
            return JsTechTheme.red();
        }
        if (menu.isRunning() && !menu.thermal().throttled()) {
            return menu.failoverRole() == FailoverRole.PASSIVE ? JsTechTheme.amber() : JsTechTheme.green();
        }
        return JsTechTheme.amber();
    }

    @Override
    protected List<Readout> readouts() {
        return List.of(
                new Readout(GameText.resolve(AssemblyTexts.CAPACITY),
                        JsTechTheme.fmt(menu.capacity()) + " " + GameText.resolve(AssemblyTexts.ITEMS_PER_TICK),
                        menu.isRunning() ? JsTechTheme.accent() : JsTechTheme.text()),
                // In amber while a weak card holds its queue below the processor's speed; the tooltip says which.
                new Readout(GameText.resolve(AssemblyTexts.QUEUES), String.valueOf(menu.parallelQueues()),
                        anyQueueHeld() ? JsTechTheme.amber() : JsTechTheme.text(), queueLines()),
                new Readout(GameText.resolve(AssemblyTexts.RAM_BUFFER),
                        JsTechTheme.fmt(menu.ramBuffer()) + " " + GameText.resolve(AssemblyTexts.ITEMS),
                        JsTechTheme.text()),
                networkReadout(), drawReadout(menu.powerShown(), menu.psu()), tempReadout(menu.thermal()));
    }

    /** Whether it is on a network, and whether that one is contested. */
    protected final Readout networkReadout() {
        final int net = menu.networkState();
        final String network = net == MainframeBlockEntity.NET_STATE_CONFLICT ? GameText.resolve(AssemblyTexts.CONFLICT)
                : net == MainframeBlockEntity.NET_STATE_LINKED ? GameText.resolve(AssemblyTexts.LINKED) : "--";
        return new Readout(GameText.resolve(AssemblyTexts.NETWORK), network,
                net == MainframeBlockEntity.NET_STATE_CONFLICT ? JsTechTheme.red()
                        : net == MainframeBlockEntity.NET_STATE_LINKED ? JsTechTheme.accent() : JsTechTheme.dim());
    }

    /* A Hyperdome's strip says its partitions instead; its operations read in the Operations log. */
    @Override
    @Nullable
    protected Operations operations() {
        return hyperdome() ? null : new Operations(String.valueOf(menu.pendingOps()), String.valueOf(menu.runningOps()),
                JsTechTheme.fmt(menu.completedOps()));
    }

    @Override
    protected List<ServiceSwitch> serviceSwitches() {
        if (hyperdome()) {
            return List.of(autoStartSwitch());
        }
        return List.of(autoStartSwitch(),
                new ServiceSwitch(GameText.resolve(AssemblyTexts.FAILOVER), menu.failoverEnabled(),
                        MainframeMenu.BUTTON_FAILOVER));
    }

    @Override
    protected boolean[] lampsLit() {
        // The disk lamp shows the Mainframe working its disks, which it does while operations run.
        return new boolean[] {menu.isRunning(), menu.runningOps() > 0,
                menu.networkState() == MainframeBlockEntity.NET_STATE_LINKED};
    }

    /*
     * Each queue's speed: the processor's, then each graphics card's or linked pair's in its cage, one that holds its
     * queue in amber.
     */
    protected final List<Component> queueLines() {
        if (menu.parallelQueues() <= 0) {
            return List.of();
        }
        final List<Component> lines = new ArrayList<>();
        final int cpu = menu.queueSpeed(0);
        lines.add(GameText.component(AssemblyTexts.QUEUE_CPU.with(JsTechTheme.fmt(cpu))));
        int queue = 1;
        for (final Component card : graphicsQueues()) {
            final int speed = menu.queueSpeed(queue);
            lines.add(GameText.component(AssemblyTexts.QUEUE_GPU.with(queue, GameText.of(card),
                            JsTechTheme.fmt(speed)))
                    .withStyle(style -> style.withColor(speed < cpu ? JsTechTheme.amber() : JsTechTheme.text())));
            queue++;
        }
        if (anyQueueHeld()) {
            lines.add(GameText.component(AssemblyTexts.QUEUE_HELD).withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    /* Whether this is a Pakard Hyperdome, whose cabinet's pictures say so. */
    private boolean hyperdome() {
        final String picture = menu.cabinetPicture();
        return picture != null && picture.contains("hyperdome");
    }

    /* Whether a Hyperdome says the partition {@code partition}: the Mainframe's always, the other once it is set up. */
    private boolean shown(final int partition) {
        return partition == mainPartition() || standsBy();
    }

    private int mainPartition() {
        return MainframeLayout.mainPartition(geometry(), this::processorIn);
    }

    private boolean standsBy() {
        return MainframeLayout.standsBy(geometry(), this::processorIn,
                seat -> menu.getSlot(FIRST_RAM_SLOT + seat).hasItem());
    }

    private boolean processorIn(final int seat) {
        return menu.getSlot(FIRST_CPU_SLOT + seat).hasItem();
    }

    private static int partitionColour(final int partition) {
        return partition == 0 ? JsTechTheme.accent() : JsTechTheme.amber();
    }

    /* Whether a card holds any queue below the processor's speed. */
    private boolean anyQueueHeld() {
        final int cpu = menu.queueSpeed(0);
        for (int i = 1; i < menu.parallelQueues(); i++) {
            final int speed = menu.queueSpeed(i);
            if (speed > 0 && speed < cpu) {
                return true;
            }
        }
        return false;
    }
}
