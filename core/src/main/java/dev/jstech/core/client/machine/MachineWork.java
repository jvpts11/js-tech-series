/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.machine;

import dev.jstech.core.client.effect.ModelEffects;
import dev.jstech.core.client.effect.StagedEffects;
import dev.jstech.core.client.model.kit.KitClock;
import dev.jstech.core.machine.MachineBlockEntity;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;
import dev.jstech.core.machine.WorkChannels;
import dev.jstech.core.model.WorkStages;
import dev.jstech.core.model.WorkStages.Lengths;
import dev.jstech.core.model.WorkStages.Stage;
import dev.jstech.core.multiblock.Orientation;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Where a machine is in its work on a player's game: the one clock its model, what it gives off and its screen go by,
 * and what goes through it, kept after the work is over for as long as its finish still shows it leaving. Made the
 * first time it is asked for, by whichever of the three comes first, and let go with the machine.
 */
@ApiStatus.Experimental
public final class MachineWork {

    private final MachineBlockEntity machine;
    private final Plan plan;
    private final WorkStages stages;
    private WorkChannels channels = WorkChannels.NONE;
    private long readIn = -1;
    @Nullable
    private StagedEffects given;
    private boolean drawn;

    private static final Map<MachineBlockEntity, MachineWork> WORKS = new WeakHashMap<>();

    private MachineWork(final MachineBlockEntity machine, final Plan plan) {
        this.machine = machine;
        this.plan = plan;
        this.stages = new WorkStages(new Lengths(plan.lengths().start(), plan.lengths().working(),
                plan.lengths().finish(), plan.effects().leaves()));
    }

    /** The work of {@code machine}, brought up to now; {@code plan} says how it works, the first time. */
    public static MachineWork of(final MachineBlockEntity machine, final Supplier<Plan> plan) {
        MachineWork work = WORKS.get(machine);
        if (work == null) {
            work = new MachineWork(machine, plan.get());
            WORKS.put(machine, work);
        }
        work.update();
        return work;
    }

    /** Has the machines drawn give off what they do, each tick of the game, and let go as they leave it. */
    @ApiStatus.Internal
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> tick(Minecraft.getInstance().level));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> tick(null));
    }

    /** Where it is in its stages. */
    public WorkStages stages() {
        return this.stages;
    }

    /** What goes through it. */
    public WorkChannels channels() {
        return this.channels;
    }

    /** What its screen shows of it. */
    public FaceWork face() {
        return FaceWork.of(this.stages.stage(), this.stages.time(), done(), this.channels);
    }

    /** Has it give off what its model does from now on, as its model is drawn. */
    public void drawn() {
        this.drawn = true;
    }

    /* How much of the piece of work it is on is done, from 0 to 1. */
    private double done() {
        return this.machine instanceof ProcessingMachineBlockEntity processing && processing.getMaxProgress() > 0
                ? Math.clamp(processing.getProgress() / (double) processing.getMaxProgress(), 0.0, 1.0) : 0;
    }

    /* Moves it on to now, once a frame, and reads what goes through it while it works. */
    private void update() {
        if (this.readIn == KitClock.frame()) {
            return;
        }
        this.readIn = KitClock.frame();
        final boolean working = this.plan.working().getAsBoolean();
        this.stages.advance(working, KitClock.now());
        if (working || this.stages.stage() == Stage.REST) {
            this.channels = this.plan.channels().apply(working);
        }
    }

    private static void tick(@Nullable final ClientLevel here) {
        WORKS.values().removeIf(work -> !work.goesOn(here));
    }

    /*
     * Gives off what its work does now; whether it is still to be kept. A machine removed, or of a world the player
     * left, lets go of all it gave off: held on to, it would go on where the machine stood, and keep that whole world
     * in memory.
     */
    private boolean goesOn(@Nullable final ClientLevel here) {
        if (here == null || this.machine.isRemoved() || this.machine.getLevel() != here) {
            letGo();
            return false;
        }
        if (!this.drawn || !this.plan.stands().getAsBoolean()) {
            letGo();
            return true;
        }
        update();
        if (this.stages.stage() == Stage.REST) {
            letGo();
            return true;
        }
        if (this.given == null) {
            this.given = new StagedEffects(this.plan.effects(), Vec3.atBottomCenterOf(this.machine.getBlockPos()),
                    this.plan.standing().get());
        }
        this.given.play(this.stages.stage().serializedName(), this.stages.time(), this.stages.turn(), this.channels);
        return true;
    }

    private void letGo() {
        if (this.given != null) {
            this.given.release();
            this.given = null;
        }
    }

    /**
     * How a machine works, as its player sees it.
     *
     * @param lengths  how long its stages are, as its model and its screen have them
     * @param effects  what its model gives off, and when its loop may be left
     * @param stands   whether its model is drawn at all: a structure's once it has formed
     * @param working  whether it works now
     * @param channels what goes through it now, working or, asked with false, at rest
     * @param standing how it stands, its model facing north
     */
    public record Plan(Lengths lengths, ModelEffects effects, BooleanSupplier stands, BooleanSupplier working,
                       Function<Boolean, WorkChannels> channels, Supplier<Orientation> standing) {

        /** The stages of every machine of the series: five seconds, a loop of eight, and five. */
        public static final Lengths STAGES = new Lengths(5, 8, 5, List.of());

        public Plan {
            Objects.requireNonNull(lengths, "lengths");
            Objects.requireNonNull(effects, "effects");
            Objects.requireNonNull(stands, "stands");
            Objects.requireNonNull(working, "working");
            Objects.requireNonNull(channels, "channels");
            Objects.requireNonNull(standing, "standing");
        }

        /** One whose model is the declared {@code model}, with what the file beside it gives off. */
        public static Plan of(final ResourceLocation model, final BooleanSupplier stands,
                              final BooleanSupplier working, final Function<Boolean, WorkChannels> channels,
                              final Supplier<Orientation> standing) {
            return new Plan(STAGES, ModelEffects.of(model), stands, working, channels, standing);
        }
    }
}
