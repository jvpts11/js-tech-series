/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.core.client.gui.viewport.CellLook;
import dev.jstech.core.client.gui.viewport.KeptScenePaint;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * One machine part by part as a volume: the machine itself, and beside it its parts in groups, each drawn out of its
 * seat and named: the board, the processors and their coolers, the memory, the cards, the disks, the power. What the
 * network does not know, a machine that is off or stands out of reach, is said in the air over it, so the plinth never
 * stands empty with nothing to say why.
 */
final class HoloParts implements AutoCloseable {

    private final ViewportScene machine = new ViewportScene();
    private final ViewportScene light = new ViewportScene();
    private final KeptScenePaint machinePaint = new KeptScenePaint();
    private final KeptScenePaint lightPaint = new KeptScenePaint();
    private final List<HoloLabel> labels = new ArrayList<>();
    private double[] box = new double[6];
    private @Nullable NetworkMapPayload.Node madeOf;
    private boolean made;

    /*
     * How far left of the machine its first group stands and each next one further, the machine's top, and the rows
     * the names rise by.
     */
    private static final double PART_GAP = 0.6;
    private static final double PART_STEP = 0.75;
    private static final double TOP = 2.0;
    private static final double LABEL_ROW = 0.42;

    /** Takes in the machine to show, null for one the Map says nothing of, making the volume anew when it changed. */
    void take(@Nullable final NetworkMapPayload.Node node) {
        if (this.made && (node == null ? this.madeOf == null : node.equals(this.madeOf))) {
            return;
        }
        this.made = true;
        this.madeOf = node;
        this.machine.clear();
        this.light.clear();
        this.labels.clear();
        this.make(node == null ? 0 : node.block(), node == null ? NetworkMapPayload.Parts.NONE : node.parts());
        this.machine.touched();
        this.light.touched();
    }

    ViewportScene machine() {
        return this.machine;
    }

    ViewportScene light() {
        return this.light;
    }

    KeptScenePaint machinePaint() {
        return this.machinePaint;
    }

    KeptScenePaint lightPaint() {
        return this.lightPaint;
    }

    List<HoloLabel> labels() {
        return this.labels;
    }

    double[] box() {
        return this.box;
    }

    @Override
    public void close() {
        this.machinePaint.close();
        this.lightPaint.close();
    }

    private void make(final int block, final NetworkMapPayload.Parts parts) {
        final BlockState state = block == 0 ? null : Block.stateById(block);
        if (state != null && !state.isAir()) {
            this.machine.put(0, 0, 0, state, CellLook.NORMAL);
        } else {
            this.light.box(new ViewportScene.Box(0.0, 0.0, 0.0, TOP, TOP, 1.4, HoloColours.faint(), false, null));
        }
        final Group[] groups = {
            new Group(PartGroup.BOARD, new double[] {1.85, 0.2, 0.1, 1.95, 1.8, 1.3}),
            new Group(PartGroup.PROCESSORS, new double[] {1.55, 1.1, 0.3, 1.85, 1.5, 1.1}),
            new Group(PartGroup.MEMORY, new double[] {1.6, 0.6, 0.25, 1.85, 1.0, 1.15}),
            new Group(PartGroup.CARDS, new double[] {1.2, 0.3, 0.2, 1.55, 0.6, 1.2}),
            new Group(PartGroup.DISKS, new double[] {0.2, 0.1, 0.2, 0.8, 0.5, 1.2}),
            new Group(PartGroup.POWER, new double[] {0.2, 1.4, 0.3, 0.8, 1.8, 1.1})};
        int out = 0;
        for (final Group group : groups) {
            final int count = group.part().installed(parts);
            if (count == 0) {
                continue;
            }
            final double[] b = group.box();
            final String name = group.part().name();
            this.light.box(new ViewportScene.Box(b[0], b[1], b[2], b[3], b[4], b[5], HoloColours.cast(), true, name));
            /*
             * Each group drawn out of the machine's open side to its left, the next one further out, so none stands in
             * front of another; its name on a row of its own over it, the rows rising one per group.
             */
            final double left = -PART_GAP - out * PART_STEP;
            this.light.offset(name, left - b[0], 0.0, 0.0);
            this.labels.add(new HoloLabel(left + (b[3] - b[0]) / 2.0, TOP + LABEL_ROW * (out + 1), (b[2] + b[5]) / 2.0,
                    GameText.resolve(PartsTexts.COUNTED.with(GameText.resolve(group.part().words()), count)),
                    HoloColours.ink(), out));
            out++;
        }
        if (out == 0) {
            this.labels.add(new HoloLabel(TOP / 2.0, TOP + LABEL_ROW, 0.7, GameText.resolve(PartsTexts.NOT_KNOWN),
                    HoloColours.ink(), 0));
        }
        this.light.floor(new ViewportScene.Floor(-1 - out, -1, 2, 2, 0));
        this.box = new double[] {-PART_GAP - out * PART_STEP - 0.4, 0.0, -0.2, 2.2, TOP + LABEL_ROW * (out + 1.5), 1.6};
    }

    /* A group of parts and where it sits in the machine. */
    private record Group(PartGroup part, double[] box) {
    }
}
