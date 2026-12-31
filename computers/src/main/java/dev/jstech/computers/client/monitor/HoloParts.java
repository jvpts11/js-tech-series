/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.core.client.gui.viewport.KeptScenePaint;
import dev.jstech.core.client.gui.viewport.ViewportLook;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * One machine part by part as a volume: the machine itself in the middle, and its parts at its sides in groups, each
 * drawn out of it to a place of its own, as many of it as the machine holds, with its name under it and a line of
 * light to where it came from. What the network does not know, a machine that is off or stands out of reach, is said
 * in the air over it, so the plinth never stands empty with nothing to say why.
 */
final class HoloParts implements AutoCloseable {

    private final ViewportScene light = new ViewportScene();
    private final KeptScenePaint lightPaint = new KeptScenePaint();
    private final List<HoloLabel> labels = new ArrayList<>();
    private @Nullable HoloMachine machine;
    private double larger = 1.0;
    private @Nullable NetworkMapPayload.Node madeOf;
    private boolean made;

    /** The room the volume takes, its low corner and its high one: whoever looks stands at its low side in depth. */
    static final double[] BOX = {-4.1, 0.0, -1.6, 4.1, 5.4, 1.6};
    /* How large the machine is at its largest, and how high its foot stands. */
    private static final double MACHINE = 2.9;
    private static final double MACHINE_FOOT = 1.2;
    /* The places of the groups at either side: how far out, the lowest one's foot and how far over it the next is. */
    private static final double SIDE = 3.0;
    private static final double LOWEST = 0.55;
    private static final double RISE = 1.75;
    private static final int AT_A_SIDE = 3;
    /* The room a group has, across and in height. */
    private static final double WIDE = 1.7;
    private static final double TALL = 1.05;
    private static final double UNDER = 0.08;
    /* The most of a part drawn one by one: past it, the name says how many there are. */
    private static final int MOST_DRAWN = 8;

    /** Takes in the machine to show, null for one the Map says nothing of, making the volume anew when it changed. */
    void take(@Nullable final NetworkMapPayload.Node node) {
        if (this.made && (node == null ? this.madeOf == null : node.equals(this.madeOf))) {
            return;
        }
        this.made = true;
        this.madeOf = node;
        this.letGo();
        this.light.clear();
        this.labels.clear();
        this.make(node == null ? 0 : node.block(), node == null ? NetworkMapPayload.Parts.NONE : node.parts());
        this.light.touched();
    }

    ViewportScene light() {
        return this.light;
    }

    KeptScenePaint lightPaint() {
        return this.lightPaint;
    }

    List<HoloLabel> labels() {
        return this.labels;
    }

    /** Draws the machine in the middle of its parts. */
    void draw(final PoseStack pose, final MultiBufferSource.BufferSource buffers, final ViewportLook look,
              final double seconds) {
        if (this.machine != null) {
            this.machine.draw(pose, buffers, look, 0.0, MACHINE_FOOT, 0.0, this.larger, seconds);
        }
    }

    @Override
    public void close() {
        this.letGo();
        this.lightPaint.close();
    }

    private void letGo() {
        if (this.machine != null) {
            this.machine.close();
            this.machine = null;
        }
    }

    private void make(final int block, final NetworkMapPayload.Parts parts) {
        final BlockState state = block == 0 ? null : Block.stateById(block);
        double wide = MACHINE / 2.0;
        double tall = MACHINE / 2.0;
        if (state != null && !state.isAir()) {
            this.machine = new HoloMachine(state, false);
            this.larger = MACHINE / Math.max(this.machine.wide(), Math.max(this.machine.tall(), this.machine.deep()));
            wide = this.machine.wide() * this.larger;
            tall = this.machine.tall() * this.larger;
        } else {
            this.light.box(new ViewportScene.Box(-wide / 2.0, MACHINE_FOOT, -wide / 2.0, wide / 2.0,
                    MACHINE_FOOT + tall, wide / 2.0, HoloColours.faint(), false, null));
        }
        final List<PartGroup> held = new ArrayList<>();
        for (final PartGroup group : PartGroup.values()) {
            if (group.installed(parts) > 0) {
                held.add(group);
            }
        }
        for (int i = 0; i < held.size(); i++) {
            // Down one side and then the other, the first at the top on the left as the front is seen.
            final double x = i < AT_A_SIDE ? SIDE : -SIDE;
            final double foot = LOWEST + (AT_A_SIDE - 1 - i % AT_A_SIDE) * RISE;
            this.group(held.get(i), held.get(i).installed(parts), x, foot);
            this.light.line(new ViewportScene.Line(x - Math.signum(x) * WIDE / 2.0, foot + TALL / 2.0, 0.0,
                    Math.signum(x) * wide / 2.0, Math.clamp(foot + TALL / 2.0, MACHINE_FOOT, MACHINE_FOOT + tall), 0.0,
                    HoloColours.cast()));
        }
        if (held.isEmpty()) {
            this.labels.add(new HoloLabel(0.0, MACHINE_FOOT + tall + 0.6, 0.0,
                    GameText.resolve(PartsTexts.NOT_KNOWN), HoloColours.ink(), 0));
        }
        this.light.floor(new ViewportScene.Floor(-4, -2, 4, 2, 0));
    }

    /* A group in its place: its parts one by one, side by side or on one another as they sit in a machine. */
    private void group(final PartGroup group, final int count, final double x, final double foot) {
        final int drawn = Math.min(count, MOST_DRAWN);
        switch (group) {
            case BOARD -> this.box(x, foot, WIDE * 0.75, TALL, 0.08);
            case MEMORY -> this.beside(x, foot, drawn, 0.1, TALL * 0.55, 1.0);
            case PROCESSORS -> this.beside(x, foot, Math.min(drawn, 4), 0.36, 0.16, 0.36);
            case CARDS -> this.over(x, foot, Math.min(drawn, 4), WIDE * 0.8, 0.12, 0.6);
            case DISKS -> this.over(x, foot, Math.min(drawn, 5), 0.8, 0.14, 1.0);
            case POWER -> this.beside(x, foot, Math.min(drawn, 3), 0.5, 0.55, 0.9);
        }
        this.labels.add(new HoloLabel(x, foot - UNDER, -0.5, GameText.resolve(PartsTexts.COUNTED.with(
                GameText.resolve(group.words()), count)), HoloColours.ink(), 1));
    }

    private void beside(final double x, final double foot, final int count, final double wide, final double tall,
                        final double deep) {
        final double step = Math.min(wide * 1.6, WIDE / count);
        for (int i = 0; i < count; i++) {
            this.box(x + (i - (count - 1) / 2.0) * step, foot, wide, tall, deep);
        }
    }

    private void over(final double x, final double foot, final int count, final double wide, final double tall,
                      final double deep) {
        for (int i = 0; i < count; i++) {
            this.box(x, foot + i * tall * 1.6, wide, tall, deep);
        }
    }

    private void box(final double x, final double foot, final double wide, final double tall, final double deep) {
        this.light.box(new ViewportScene.Box(x - wide / 2.0, foot, -deep / 2.0, x + wide / 2.0, foot + tall,
                deep / 2.0, HoloColours.cast(), true, null));
    }
}
