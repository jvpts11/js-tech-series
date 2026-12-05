/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.mojang.serialization.Codec;
import dev.jstech.computers.blockentity.NamedPeripheral;
import dev.jstech.core.blockentity.BlockEntityFields;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.LongField;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A Rotational Interface's own state, which names nothing of Create's (computers/docs/design/implementation.md,
 * "Create"): a peripheral of a computer, joined by the peripheral cable and found by its name, that either drives the
 * shaft out of its face (a speed from -256 to 256 RPM, the sign its way, and the stress capacity it gives, in su,
 * with no ceiling and for free) or reads the kinetic network of that shaft. While its computer does not power it, it
 * neither drives nor reads, as a Redstone Interface neither emits nor reads.
 *
 * <p>Its block entity is Create's kind, a generator of rotation, and holds this: what it reads it writes here, and it
 * turns its shaft at what this asks.
 */
@TextHolder
public final class RotationalInterface {

    private final NamedPeripheral peripheral;
    /** Whether it drives its shaft; it reads otherwise. */
    private final BoolField drives;
    /** The speed it drives at, in RPM, its sign the way it turns. */
    private final IntField targetSpeed;
    /** The stress capacity it gives while it drives, in su. */
    private final LongField capacity;
    /** The program that last set it; empty when a player did, or nothing has. */
    private final ValueField<String> setBy;
    /** The speed its shaft turns at, as last read, in RPM. */
    private final IntField speed;
    /** The stress its kinetic network carries, as last read, in su. */
    private final LongField stress;
    /** The stress capacity its kinetic network has, as last read, in su. */
    private final LongField networkCapacity;
    /** Whether its kinetic network was overstressed when last read. */
    private final BoolField overstressed;
    private final Runnable changed;

    /** The fastest Create turns a shaft, either way. */
    public static final int MAX_SPEED = 256;
    /** The most stress capacity it gives: as much as anyone asks, short of overflowing a number. */
    public static final long MAX_CAPACITY = Integer.MAX_VALUE;
    /** The capacity a new interface gives, the figure its thumbwheels start at. */
    public static final long STARTING_CAPACITY = 2048;

    /** What an interface with no name of its own answers to. */
    public static final TextKey DEFAULT_NAME = TextKey.of("jsc.rotational_interface.default_name",
            "Rotational Interface");

    /**
     * The state of the interface {@code self}, its fields {@code fields}; {@code changed} runs on the server when what
     * it drives changes, so its shaft takes the new speed or capacity at once.
     */
    public RotationalInterface(final BlockEntityFields fields, final BlockEntity self, final Runnable changed) {
        this.peripheral = new NamedPeripheral(fields, self, DEFAULT_NAME, RotationalInterface::peripheralOf);
        this.drives = fields.flag("Drives", false).save().toClient();
        this.targetSpeed = fields.integer("TargetSpeed", 0).save().toClient();
        this.capacity = fields.longInteger("Capacity", STARTING_CAPACITY).save().toClient();
        this.setBy = fields.value("SetBy", Codec.STRING, "").save().toClient();
        this.speed = fields.integer("Speed", 0).toClient();
        this.stress = fields.longInteger("Stress", 0).toClient();
        this.networkCapacity = fields.longInteger("NetworkCapacity", 0).toClient();
        this.overstressed = fields.flag("Overstressed", false).toClient();
        this.changed = changed;
    }

    /** The Rotational Interface whose block entity {@code there} is, or null for any other. */
    public static @Nullable RotationalInterface of(final BlockEntity there) {
        return there instanceof Holder holder ? holder.rotation() : null;
    }

    private static @Nullable NamedPeripheral peripheralOf(final BlockEntity there) {
        final RotationalInterface rotation = of(there);
        return rotation == null ? null : rotation.peripheral();
    }

    /** Its link to its computer and its name. */
    public NamedPeripheral peripheral() {
        return peripheral;
    }

    /** Whether it drives its shaft; it reads otherwise. */
    public boolean drives() {
        return drives.get();
    }

    /** The speed it drives at, in RPM, its sign the way it turns. */
    public int targetSpeed() {
        return targetSpeed.get();
    }

    /** The stress capacity it gives while it drives, in su. */
    public long capacity() {
        return capacity.get();
    }

    /** The program that last set it; empty when a player did, or nothing has. */
    public String setBy() {
        final String by = setBy.get();
        return by == null ? "" : by;
    }

    /**
     * Makes it drive at {@code rpm}, clamped to Create's speeds, giving {@code su} of stress capacity, clamped to none
     * and the most; {@code by} is the program that asked, or empty for a player.
     */
    public void drive(final int rpm, final long su, final String by) {
        drives.set(true);
        targetSpeed.set(Math.max(-MAX_SPEED, Math.min(MAX_SPEED, rpm)));
        capacity.set(Math.max(0, Math.min(MAX_CAPACITY, su)));
        setBy.set(by);
        changed.run();
    }

    /** Makes it read; {@code by} is the program that asked, or empty for a player. */
    public void read(final String by) {
        drives.set(false);
        setBy.set(by);
        changed.run();
    }

    /** Sets the speed it drives at, keeping its mode and capacity: its knob turned. */
    public void setSpeed(final int rpm, final String by) {
        targetSpeed.set(Math.max(-MAX_SPEED, Math.min(MAX_SPEED, rpm)));
        setBy.set(by);
        changed.run();
    }

    /** Sets the capacity it gives, keeping its mode and speed: its thumbwheels turned. */
    public void setCapacity(final long su, final String by) {
        capacity.set(Math.max(0, Math.min(MAX_CAPACITY, su)));
        setBy.set(by);
        changed.run();
    }

    /**
     * The speed its shaft is made to turn at, in RPM, along its face's own way: what it drives at while it drives and
     * its computer powers it, and nothing otherwise, so the network's other sources turn it.
     */
    public int drivenSpeed() {
        return drives() && peripheral.live() ? targetSpeed() : 0;
    }

    /** The stress capacity it gives at the moment, in su: its own while it drives and is powered, else none. */
    public long drivenCapacity() {
        return drivenSpeed() != 0 ? capacity() : 0;
    }

    /**
     * What it read of its network this tick: the speed its shaft turns at, the stress and capacity the network has,
     * and whether it is overstressed. While its computer does not power it, it reads nothing.
     */
    public void sensed(final float rpm, final float networkStress, final float networkCapacitySu,
                       final boolean over) {
        final boolean live = peripheral.live();
        speed.set(live ? Math.round(rpm) : 0);
        stress.set(live ? Math.round(networkStress) : 0);
        networkCapacity.set(live ? Math.round(networkCapacitySu) : 0);
        overstressed.set(live && over);
    }

    /** The speed its shaft turns at, as last read, in RPM. */
    public int speed() {
        return speed.get();
    }

    /** The stress its kinetic network carries, as last read, in su. */
    public long stress() {
        return stress.get();
    }

    /** The stress capacity its kinetic network has, as last read, in su. */
    public long networkCapacity() {
        return networkCapacity.get();
    }

    /** Whether its kinetic network was overstressed when last read. */
    public boolean overstressed() {
        return overstressed.get();
    }

    /** A block entity that is a Rotational Interface. */
    public interface Holder {

        /** Its state. */
        RotationalInterface rotation();
    }
}
