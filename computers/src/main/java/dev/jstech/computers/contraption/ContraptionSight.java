/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.NamedPeripheral;
import dev.jstech.computers.blockentity.RedstoneInterfaceBlockEntity;
import dev.jstech.computers.integration.create.RotationalInterface;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.core.moving.ForeignMovers;
import dev.jstech.core.moving.LevelMovingStructures;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The contraptions a network reaches: each moving thing with a computer of the network's aboard, or an interface one
 * of its computers works, and what of it can be worked.
 */
public final class ContraptionSight {

    /** The ids of the things aboard begin with what they are. */
    public static final String COMPUTER = "computer/";
    public static final String SIGNAL = "redstone/";
    public static final String ROTATION = "rotation/";
    public static final String HOLD = "hold/";
    /** The most a redstone interface gives. */
    public static final int MOST_SIGNAL = 15;

    private ContraptionSight() {
    }

    /**
     * Something aboard with a name.
     *
     * @param id    what it goes by in rules and on the panel: what it is and its name
     * @param value how it stands now: a signal, a speed in RPM, how many items, or 1 for a computer that is on
     * @param part  which of the contraption's parts it is on, and {@code local} where it stands among its blocks
     */
    public record Thing(String id, String name, int value, int part, Vec3 local, BlockEntity block) {

        /** What sort of thing it is, as its id begins. */
        public String kind() {
            return this.id.substring(0, this.id.indexOf('/') + 1);
        }
    }

    /** One contraption in reach: each of its bodies (a train has one a car) and what is aboard. */
    public record Seen(String key, IContraptionBody body, List<IContraptionBody> parts, List<Thing> things) {

        public Seen {
            parts = List.copyOf(parts);
            things = List.copyOf(things);
        }

        @Nullable
        public Thing thing(final String id) {
            return this.things.stream().filter(one -> one.id().equals(id)).findFirst().orElse(null);
        }
    }

    /* One being put together. */
    private static final class Draft {

        /** Its bodies by where each is: a train's cars are one draft's, each somewhere of its own. */
        private final Map<Vec3, IContraptionBody> parts = new LinkedHashMap<>();
        private final List<Thing> things = new ArrayList<>();
        private final Set<String> ids = new HashSet<>();
        private String key = "";

        /* Two things of one name are told apart by a number, the second on. */
        private void add(final IContraptionBody body, final String kind, final String name, final int value,
                         final BlockEntity block) {
            this.parts.putIfAbsent(body.at(), body);
            final String plain = kind + name.toLowerCase(Locale.ROOT);
            String id = plain;
            for (int n = 2; !this.ids.add(id); n++) {
                id = plain + "#" + n;
            }
            this.things.add(new Thing(id, name, value, List.copyOf(this.parts.keySet()).indexOf(body.at()),
                    body.local(block.getBlockPos()), block));
        }

        private void known(final String by) {
            this.key = this.key.isEmpty() ? by : this.key;
        }
    }

    /** Every contraption {@code network} reaches from {@code level}; none looked for while nothing moves there. */
    public static List<Seen> of(final ServerLevel level, final NetworkUuid network) {
        if (LevelMovingStructures.of(level).isEmpty() && !ForeignMovers.any()) {
            return List.of();
        }
        final Map<Object, Draft> drafts = new LinkedHashMap<>();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            if (host.guest() != null || host.block() == null || host.block().getLevel() != level) {
                continue;
            }
            final String node = host.node().asString();
            final IContraptionBody body = ContraptionBodies.at(level, host.block().getBlockPos());
            if (body != null) {
                final Draft aboard = drafts.computeIfAbsent(body.same(), made -> new Draft());
                aboard.known(COMPUTER + node);
                aboard.add(body, COMPUTER, host.hostname(), host.running() ? 1 : 0, host.block());
            }
            host.machine().ifPresent(machine -> interfaces(level, machine, node, drafts));
        }
        final List<Seen> out = new ArrayList<>();
        for (final Draft draft : drafts.values()) {
            final IContraptionBody body = draft.parts.values().iterator().next();
            out.add(new Seen(body.lasting().isEmpty() ? draft.key : body.lasting(), body,
                    List.copyOf(draft.parts.values()), draft.things));
        }
        return out;
    }

    private static void interfaces(final ServerLevel level, final AbstractComputerBlockEntity machine,
                                   final String node, final Map<Object, Draft> drafts) {
        for (final RedstoneInterfaceBlockEntity one : RedstoneInterfaceBlockEntity.allLinkedTo(level, machine)) {
            aboard(level, one, node, one.answersTo(), SIGNAL, one.shownStrength(), drafts);
        }
        for (final RotationalBlock one : NamedPeripheral.allLinkedTo(level, machine, RotationalBlock::of)) {
            final RotationalInterface rotation = one.rotation();
            aboard(level, one.block(), node, rotation.peripheral().answersTo(), ROTATION, rotation.drives()
                    ? rotation.targetSpeed() : rotation.speed(), drafts);
        }
    }

    private static void aboard(final ServerLevel level, final BlockEntity block, final String node, final String name,
                               final String kind, final int value, final Map<Object, Draft> drafts) {
        final IContraptionBody body = ContraptionBodies.at(level, block.getBlockPos());
        if (body != null) {
            final Draft aboard = drafts.computeIfAbsent(body.same(), made -> new Draft());
            aboard.known(node + "/" + name);
            aboard.add(body, kind, name, value, block);
        }
    }

    /* A Rotational Interface with the block it is of. */
    private record RotationalBlock(BlockEntity block, RotationalInterface rotation) {

        @Nullable
        private static RotationalBlock of(final BlockEntity there) {
            final RotationalInterface rotation = RotationalInterface.of(there);
            return rotation == null ? null : new RotationalBlock(there, rotation);
        }
    }

    /** Sets something aboard to a value, for {@code by}; false for what cannot be set. */
    public static boolean set(final Thing thing, final int value, final String by) {
        if (thing.block() instanceof RedstoneInterfaceBlockEntity signal) {
            signal.emit(Math.max(0, Math.min(MOST_SIGNAL, value)), by);
            return true;
        }
        final RotationalInterface rotation = thing.block() == null ? null : RotationalInterface.of(thing.block());
        if (rotation != null) {
            rotation.drive(Math.max(-RotationalInterface.MAX_SPEED, Math.min(RotationalInterface.MAX_SPEED, value)),
                    rotation.capacity(), by);
            return true;
        }
        return false;
    }

    /** Gives something aboard another name; false for what takes none, or a name another has. */
    public static boolean rename(final Thing thing, final String name) {
        if (thing.block() instanceof RedstoneInterfaceBlockEntity signal) {
            return signal.rename(name);
        }
        final RotationalInterface rotation = thing.block() == null ? null : RotationalInterface.of(thing.block());
        return rotation != null && rotation.peripheral().rename(name);
    }
}
