/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.plant;

import dev.jstech.core.text.Text;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The fill port of a CDU, which a bucket of water is poured into (computers/docs/design/temperature.md): as a real
 * one's charges its loops, the first bucket goes into the racks' loop, at its COLD outlet's tank, the next into the
 * plant's, and from then on each goes where there is less, the racks' first when both hold the same. So two buckets
 * start both loops, and a loop that lost its water is the one a bucket finds. Only a hand uses it: no pipe meets it.
 */
final class CduFillPort implements IFluidHandler {

    private final CduBlockEntity cdu;
    /* Whether the last water poured went into the racks' loop, for what the player is told. */
    private boolean racks;

    CduFillPort(final CduBlockEntity cdu) {
        this.cdu = cdu;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(final int tank) {
        return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(final int tank) {
        return FluidType.BUCKET_VOLUME;
    }

    @Override
    public boolean isFluidValid(final int tank, final FluidStack stack) {
        return ColdInlet.takes(stack);
    }

    /** A bucket at most each time, all of it in one loop when one has the room. */
    @Override
    public int fill(final FluidStack resource, final FluidAction action) {
        if (!ColdInlet.takes(resource)) {
            return 0;
        }
        final int amount = Math.min(resource.getAmount(), FluidType.BUCKET_VOLUME);
        this.racks = this.cdu.racksTakeNext(amount);
        return this.racks ? this.cdu.fillRacks(amount, action) : this.cdu.fillPlant(amount, action);
    }

    @Override
    public FluidStack drain(final FluidStack resource, final FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(final int maxDrain, final FluidAction action) {
        return FluidStack.EMPTY;
    }

    /** What the last bucket did: the loop it went into, and what each loop holds in the CDU now. */
    Text poured() {
        return (this.racks ? PlantTexts.POURED_RACKS : PlantTexts.POURED_PLANT).with(this.cdu.racksHeld(),
                this.cdu.plantHeld());
    }

    /** What is said when neither loop has room for a whole bucket. */
    Text full() {
        return PlantTexts.CDU_FULL.with(this.cdu.racksHeld(), this.cdu.plantHeld());
    }
}
