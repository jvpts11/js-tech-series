/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import dev.jstech.computers.integration.create.RotationalInterface;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * A network's Mainframe keeping an eye on its contraptions: once a second it reads each, has its rules do what they
 * say, and remembers how high it went and where it was last.
 */
@TextHolder
public final class ContraptionWatch {

    private final Map<String, RuleMemory> memories = new HashMap<>();
    private final Map<String, Deque<Integer>> heights = new HashMap<>();
    /** What is stowed aboard and how many blocks there are, counted again only now and then. */
    private final Map<String, Stowed> stowed = new HashMap<>();
    private int seconds;
    /** Who a rule says it is, on the interface it sets. */
    public static final TextKey BY_RULE = TextKey.of("jsc.contraption.by_rule", "Contraption rule");
    /** How often a height is kept, in seconds, and how many: ten minutes of them. */
    private static final int HEIGHT_EVERY = 5;
    public static final int HEIGHTS = 120;
    private static final int COUNT_EVERY = 10;
    private static final int REMEMBER_EVERY = 10;
    private static final int WHOLE = 100;

    /** What was counted aboard. */
    public record Stowed(IContraptionBody.Cargo cargo, int blocks) {
    }

    /**
     * How a kinetic network aboard stands, as a Rotational Interface of it reads.
     *
     * @param stress what its machines take, and {@code capacity} what it has, in su; both 0 with no interface aboard
     */
    public record Kinetics(long stress, long capacity) {

        public int percent() {
            return this.capacity <= 0L ? 0 : (int) Math.min(WHOLE * 10L, this.stress * WHOLE / this.capacity);
        }
    }

    /** A second gone by, on a network whose Mainframe runs. */
    public void tick(final ServerLevel level, final NetworkUuid network) {
        this.seconds++;
        for (final ContraptionSight.Seen seen : ContraptionSight.of(level, network)) {
            final ContraptionBook.Entry kept = ContraptionBook.of(level.getServer(), network, seen.key())
                    .orElse(ContraptionBook.Entry.NEW);
            if (kept.seen() == 0L || this.seconds % REMEMBER_EVERY == 0) {
                ContraptionBook.change(level.getServer(), network, seen.key(), one -> one.seen(nameOf(seen),
                        seen.body().shape().serializedName(), level.getDayTime()));
            }
            if (this.seconds % HEIGHT_EVERY == 0) {
                final Deque<Integer> mine = this.heights.computeIfAbsent(seen.key(), made -> new ArrayDeque<>());
                mine.addLast((int) Math.round(seen.body().at().y));
                while (mine.size() > HEIGHTS) {
                    mine.removeFirst();
                }
            }
            if (!kept.rules().isEmpty()) {
                final List<ContraptionRule.Act> due = this.memories.computeIfAbsent(seen.key(), made -> new RuleMemory())
                        .due(kept.rules(), this.readings(seen));
                for (final ContraptionRule.Act act : due) {
                    final ContraptionSight.Thing thing = seen.thing(act.thing());
                    if (thing != null) {
                        ContraptionSight.set(thing, act.value(), BY_RULE.english());
                    }
                }
            }
        }
    }

    /** What rules and gauges read of a contraption: its height, its speed, its load and each thing aboard. */
    public Map<String, Integer> readings(final ContraptionSight.Seen seen) {
        final Map<String, Integer> out = new HashMap<>();
        final Vec3 speed = seen.body().speed();
        out.put(ContraptionRule.HEIGHT, (int) Math.round(seen.body().at().y));
        out.put(ContraptionRule.SPEED, (int) Math.round(speed.length()));
        out.put(ContraptionRule.STRESS, kinetics(seen).percent());
        final IContraptionBody.Cargo cargo = this.stowed(seen).cargo();
        out.put(ContraptionRule.LOAD, cargo.room() <= 0L ? 0 : (int) (cargo.items() * WHOLE / cargo.room()));
        seen.things().forEach(thing -> out.put(thing.id(), thing.value()));
        return out;
    }

    /** The kinetic network aboard with the most to give, as the interfaces aboard read theirs. */
    public static Kinetics kinetics(final ContraptionSight.Seen seen) {
        Kinetics best = new Kinetics(0L, 0L);
        for (final ContraptionSight.Thing thing : seen.things()) {
            final RotationalInterface rotation = thing.block() == null ? null : RotationalInterface.of(thing.block());
            if (rotation != null && rotation.networkCapacity() > best.capacity()) {
                best = new Kinetics(rotation.stress(), rotation.networkCapacity());
            }
        }
        return best;
    }

    /** What is stowed aboard and how many blocks it is made of, as counted a few seconds ago at most. */
    public Stowed stowed(final ContraptionSight.Seen seen) {
        final Stowed known = this.stowed.get(seen.key());
        if (known != null && this.seconds % COUNT_EVERY != 0) {
            return known;
        }
        IContraptionBody.Cargo cargo = IContraptionBody.Cargo.NONE;
        final int[] blocks = {0};
        for (final IContraptionBody part : seen.parts()) {
            cargo = cargo.and(part.cargo());
            part.hull((x, y, z, state) -> blocks[0]++);
        }
        final Stowed counted = new Stowed(cargo, blocks[0]);
        this.stowed.put(seen.key(), counted);
        return counted;
    }

    /** The heights kept of a contraption, the oldest first. */
    public List<Integer> heights(final String key) {
        return List.copyOf(this.heights.getOrDefault(key, new ArrayDeque<>()));
    }

    /** What it is called with no name of a player's: its own mod's, or what it is. */
    public static String nameOf(final ContraptionSight.Seen seen) {
        return seen.body().name().isEmpty() ? GameText.resolve(seen.body().shape().word()) : seen.body().name();
    }
}
