/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.chain;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.IJobMachine;
import dev.jstech.core.client.effect.ModelEffects;
import dev.jstech.core.client.effect.StagedEffects;
import dev.jstech.core.client.machine.FaceWork;
import dev.jstech.core.client.model.kit.KitClock;
import dev.jstech.core.machine.WorkChannels;
import dev.jstech.core.model.AnimationController;
import dev.jstech.core.model.JobClock;
import dev.jstech.core.model.JobClock.Moment;
import dev.jstech.core.model.ModelAnimation;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.WorkStages;
import dev.jstech.core.model.WorkStages.Stage;
import dev.jstech.core.multiblock.Orientation;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

/**
 * Where a machine that puts a computer together or writes one is in its job, on a player's game: the clock its model,
 * its arms, what it gives off and its screen go by, from the computer brought in to the computer taken away. How far
 * it is comes from the server; between what it says, it goes on as fast as the job does, so nothing is seen to step.
 */
public final class JobWork {

    private final ChainMachineBlockEntity terminal;
    private final IJobMachine job;
    private final ModelEffects effects;
    private double shown;
    private double lastAt = Double.NaN;
    private Moment moment = REST;
    private int turn;
    @Nullable
    private StagedEffects given;
    private boolean drawn;

    private static final Map<ChainMachineBlockEntity, JobWork> WORKS = new WeakHashMap<>();
    /* The two halves of an animation, by it: what goes round, and what goes by once as the job does. */
    private static final Map<ModelAnimation, Halves> HALVES = new IdentityHashMap<>();
    private static final Moment REST = new Moment(Stage.REST, 0, 0, 0, 0);
    private static final WorkStages.Lengths LENGTHS = new WorkStages.Lengths(5, 8, 5, List.of());
    private static final double TICKS_A_SECOND = 20;
    /* Farther than this from what the server says, as a share of the job, it is put there; nearer, it drifts there. */
    private static final double ASTRAY = 0.04;
    private static final double DRIFT = 0.1;
    private static final String ROUND = "round";
    private static final String ONCE = "once";
    private static final String WITH_SYSTEM = "with_system";

    private JobWork(final ChainMachineBlockEntity terminal, final IJobMachine job) {
        this.terminal = terminal;
        this.job = job;
        this.effects = ModelEffects.of(ChainWork.model(terminal.machine().id()));
    }

    /** The job of {@code terminal}, one of the machines that have one, brought up to now. */
    public static JobWork of(final ChainMachineBlockEntity terminal) {
        final JobWork work = WORKS.computeIfAbsent(terminal, each -> new JobWork(each, (IJobMachine) each));
        work.update();
        return work;
    }

    /** Has the machines drawn give off what they do, each tick of the game, and let go as they leave it. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> tick(Minecraft.getInstance().level));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> tick(null));
    }

    /** Where it is in its job. */
    public Moment moment() {
        return this.moment;
    }

    /** How much of the whole job is done, from 0 to 1. */
    public double done() {
        return this.shown;
    }

    /** What its screen shows of it. */
    public FaceWork face() {
        return new FaceWork(this.moment.stage(), this.moment.within(), this.moment.once(), this.shown,
                new WorkChannels(Map.of(), Map.of(), this.job.service().isEmpty() ? "pc" : this.job.service()));
    }

    /** What it gives off at moments its arms come to. */
    public ModelEffects effects() {
        return this.effects;
    }

    /** What gives it off, while the machine is drawn at work. */
    public Optional<StagedEffects> given() {
        return Optional.ofNullable(this.given);
    }

    /**
     * Plays on {@code animator} the animations of where the job is: what goes round in them round, and what
     * {@code rig} says counts how far the job has come once over it all; what reads a system at rest in a job that
     * writes none.
     */
    public void animate(final ModelAnimator animator, final JsonObject rig, final double now) {
        this.drawn = true;
        final AnimationController round = animator.controller(ROUND);
        final AnimationController once = animator.controller(ONCE);
        if (this.moment.stage() == Stage.REST) {
            round.stop(now, 0);
            once.stop(now, 0);
            return;
        }
        final String service = this.job.service().isEmpty() ? "" : "@" + this.job.service();
        final Optional<ModelAnimation> whole = animator.animation(this.moment.stage().serializedName() + service);
        if (whole.isEmpty()) {
            return;
        }
        final Halves halves = HALVES.computeIfAbsent(whole.get(), each -> Halves.of(each, rig));
        final boolean system = this.job.writesSystem();
        hold(round, system ? halves.round() : halves.roundUnread(), this.moment.time(), now);
        hold(once, system ? halves.once() : halves.onceUnread(), this.moment.once(), now);
    }

    private static void hold(final AnimationController controller, final ModelAnimation animation,
                             final double time, final double now) {
        controller.play(animation, now, 0);
        controller.seek(time, now);
    }

    private void update() {
        final double now = KitClock.now();
        if (now == this.lastAt) {
            return;
        }
        final boolean on = this.terminal.formed() && !this.job.subject().isEmpty() && this.job.ticks() > 0;
        if (!on) {
            this.lastAt = now;
            this.shown = 0;
            go(REST);
            return;
        }
        final double seconds = this.job.ticks() / TICKS_A_SECOND;
        final double said = this.job.done();
        final double gone = Double.isNaN(this.lastAt) || !this.terminal.running() ? 0
                : Math.max(0, now - this.lastAt) / seconds;
        final double reckoned = this.shown + gone;
        this.shown = Double.isNaN(this.lastAt) || Math.abs(reckoned - said) > ASTRAY + 2 / (seconds * TICKS_A_SECOND)
                ? said : Math.clamp(reckoned + (said - reckoned) * DRIFT, 0.0, 1.0);
        this.lastAt = now;
        go(new JobClock(LENGTHS, seconds, this.job.parts(ChainRigs.of(this.terminal.machine().id())))
                .at(this.shown));
    }

    /* Another stage, or another round of its loop, is another turn for what it gives off. */
    private void go(final Moment next) {
        if (next.stage() != this.moment.stage() || next.time() < this.moment.time()) {
            this.turn++;
        }
        this.moment = next;
    }

    private static void tick(@Nullable final ClientLevel here) {
        WORKS.values().removeIf(work -> !work.goesOn(here));
    }

    private boolean goesOn(@Nullable final ClientLevel here) {
        if (here == null || this.terminal.isRemoved() || this.terminal.getLevel() != here) {
            letGo();
            return false;
        }
        update();
        if (!this.drawn || !this.terminal.formed() || this.moment.stage() == Stage.REST) {
            letGo();
            return true;
        }
        if (this.given == null) {
            this.given = new StagedEffects(this.effects, Vec3.atBottomCenterOf(this.terminal.getBlockPos()),
                    this.terminal.structure().orientation().orElse(Orientation.NORTH));
        }
        final String service = this.job.service().isEmpty() ? "" : "@" + this.job.service();
        this.given.play(this.moment.stage().serializedName() + service, this.moment.time(), this.turn,
                WorkChannels.NONE);
        return true;
    }

    private void letGo() {
        if (this.given != null) {
            this.given.release();
            this.given = null;
        }
    }

    /*
     * An animation's two halves, and the same without the bones that only move while a system is read, for a job that
     * writes none.
     */
    private record Halves(ModelAnimation round, ModelAnimation once, ModelAnimation roundUnread,
                          ModelAnimation onceUnread) {

        static Halves of(final ModelAnimation whole, final JsonObject rig) {
            final Set<String> counting = names(rig, ONCE);
            final Set<String> reading = names(rig, WITH_SYSTEM);
            return new Halves(whole.only(bone -> !counting.contains(bone)), whole.only(counting::contains),
                    whole.only(bone -> !counting.contains(bone) && !reading.contains(bone)),
                    whole.only(bone -> counting.contains(bone) && !reading.contains(bone)));
        }

        private static Set<String> names(final JsonObject rig, final String list) {
            final List<String> out = new ArrayList<>();
            if (rig.has(list)) {
                for (final JsonElement bone : rig.getAsJsonArray(list)) {
                    out.add(bone.getAsString());
                }
            }
            return new HashSet<>(out);
        }
    }
}
