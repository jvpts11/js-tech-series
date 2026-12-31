/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.energy;

import dev.jstech.core.blockentity.PartField;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.energy.Energy;
import dev.jstech.core.energy.EnergyClass;
import dev.jstech.core.energy.EnergyStore;
import dev.jstech.core.energy.FeBridge;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.energy.WrongClass;
import dev.jstech.core.jstechseries.energy.EnergyWay.Role;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * The Portable JE Interface: the one for J's Energy. It is of the voltage class of the cable at its back, whose colour
 * it wears, and docks only with one of the same class: it joins two lines and is no transformer. It carries what a
 * converter of that class does. In a world where the series speaks FE, it speaks FE to its line too.
 */
public final class PortableJeInterfaceBlockEntity extends AbstractPortableEnergyInterfaceBlockEntity {

    private final EnergyStore store;
    private final PartField energyField;
    private final Side side = new Side();

    /* What it holds at most: a few ticks of what it carries. */
    private static final int TICKS_HELD = 4;

    public PortableJeInterfaceBlockEntity(final BlockPos pos, final BlockState state) {
        super(PortableEnergyInterfaces.jeEntity(), pos, state);
        final long most = perTick(VoltageClass.ULTRA_HIGH);
        this.store = new EnergyStore("Energy", JsEnergy.ENERGY, JsEnergy.LOW, perTick(VoltageClass.LOW) * TICKS_HELD,
                perTick(VoltageClass.LOW), most, this::storeChanged);
        this.energyField = fields().part("Energy", this.store).save();
        fields().mirror(EnergyConverterBlock.VOLTAGE, () -> this.voltageClass().rank());
    }

    /** The class of the line at its back, the last there was while there is none. */
    public VoltageClass voltageClass() {
        return JsEnergy.voltageOf(this.store.portClass()).orElse(VoltageClass.LOW);
    }

    /** What waits in it. */
    public EnergyStore store() {
        return this.store;
    }

    /** What the Core's energy capability sees of it on {@code from}: its back, and nothing on the others. */
    public @Nullable IEnergyPort port(final @Nullable Direction from) {
        return this.isBack(from) ? this.side : null;
    }

    @Override
    public @Nullable IEnergyStorage fe(final @Nullable Direction from) {
        return this.isBack(from) && JsEnergy.speaksFe() ? FeBridge.view(this.side) : null;
    }

    @Override
    public void describe(final List<Text> lines, final boolean details) {
        lines.add(this.store.portClass().name().text());
        super.describe(lines, details);
    }

    @Override
    protected void readLine(final ServerLevel level) {
        for (final Wire wire : Cables.reaching(level, this.worldPosition, this.facing().getOpposite())) {
            final Optional<EnergyClass> of = JsEnergy.ENERGY.classOf(wire.type().grid());
            if (of.isPresent()) {
                this.become(of.get());
                return;
            }
        }
    }

    @Override
    protected boolean meets(final AbstractPortableEnergyInterfaceBlockEntity other) {
        return other instanceof PortableJeInterfaceBlockEntity je && je.voltageClass() == this.voltageClass();
    }

    @Override
    protected long handTo(final AbstractPortableEnergyInterfaceBlockEntity other) {
        if (!(other instanceof PortableJeInterfaceBlockEntity je)) {
            return 0L;
        }
        final long went = je.store.receive(this.store.extract(Long.MAX_VALUE, true), false);
        this.store.extract(went, false);
        return went;
    }

    @Override
    protected Text rate(final long perTick) {
        return JsEnergy.ENERGY.rate(perTick);
    }

    /* A tick's worth of what a converter of that class carries. */
    private static long perTick(final VoltageClass of) {
        return ConverterLimit.ceiling(of) / EnergyConverterBlockEntity.TICKS_PER_SECOND;
    }

    /* Made for any class: it takes its line's, and what it holds and passes with it. */
    private void become(final EnergyClass of) {
        if (of == this.store.portClass()) {
            return;
        }
        this.store.setPortClass(of);
        final long rate = perTick(this.voltageClass());
        this.store.setCapacity(rate * TICKS_HELD);
        this.store.setMaxReceive(rate);
        this.sidesChanged();
    }

    private void storeChanged() {
        this.energyField.changed();
    }

    /* Its back: it draws from its line while it gives, and gives its line what the other handed it otherwise. */
    private final class Side implements IEnergyPort {

        @Override
        public Energy energy() {
            return JsEnergy.ENERGY;
        }

        @Override
        public EnergyClass portClass() {
            return store.portClass();
        }

        @Override
        public long stored() {
            return store.stored();
        }

        @Override
        public long capacity() {
            return store.capacity();
        }

        @Override
        public boolean canReceive() {
            return role() == Role.GIVES && store.canReceive();
        }

        @Override
        public boolean canExtract() {
            return role() != Role.GIVES && store.canExtract();
        }

        @Override
        public long receive(final long amount, final boolean simulate) {
            return this.canReceive() ? store.receive(amount, simulate) : 0L;
        }

        @Override
        public long extract(final long amount, final boolean simulate) {
            return this.canExtract() ? store.extract(amount, simulate) : 0L;
        }

        /* No line is of a wrong class for it: it becomes one of the line's. */
        @Override
        public void meetWrongClass(final WrongClass what, final EnergyClass line, final long gameTime) {
            become(line);
        }
    }
}
