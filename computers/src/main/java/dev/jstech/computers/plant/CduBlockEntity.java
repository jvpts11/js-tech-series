/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.plant;

import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.FieldFluidTank;
import dev.jstech.core.energy.EnergyStore;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.inventory.FaceEnergyStorage;
import dev.jstech.core.inventory.FaceFluidHandler;
import dev.jstech.core.inventory.FaceMode;
import dev.jstech.core.inventory.ItemFilter;
import dev.jstech.core.inventory.ProductFluidHandler;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.machine.MachineEnergy;
import dev.jstech.core.machine.MachineSounds;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.core.machine.ProcessingInput;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * The CDU at work (computers/docs/design/temperature.md): the coolant distribution unit between the racks and the
 * plant. Each second its pumps take the racks' Hot Water back and send them Cold Water, up to {@link #MOST_A_SECOND}
 * millibuckets (64 kW, eight racks), its plate exchanger carrying the heat across: for every millibucket it cools, a
 * millibucket of the plant's Cold Water comes out of it hot, for the Chiller. Its pumps draw their full
 * {@link #PUMP_WATTS} only at full load. Its four water ports are in its roof, its energy at its back; a bucket of
 * water used on any of its blocks fills its loops, the racks' first ({@link CduFillPort}). Under its state it says what
 * it is waiting for, or the water it moves.
 */
public class CduBlockEntity extends ProcessingMachineBlockEntity {

    /* Its tanks, the two its waters come in by and the two they leave by: either of each may hold either water. */
    private final List<FieldFluidTank> in;
    private final List<FieldFluidTank> out;
    /*
     * Whether the racks' loop was ever given water here: all of it may be out in the racks and their pipes, and the
     * CDU, whose own tanks are empty then, must not ask for it again.
     */
    private final BoolField racksFilled = fields().flag("RacksFilled", false).save();
    /* What the second's work under way moves, in millibuckets; 0 before the first. */
    private int moving;

    /** The most of the racks' water it cools a second, in millibuckets: 64 kW, eight racks. */
    public static final int MOST_A_SECOND = 64;
    /** What its pumps draw at full load, in watts; an estimate. */
    public static final int PUMP_WATTS = 1_500;
    private static final int TANK = 4_000;
    /* Its pumps' hum, a running loop while they move water. */
    private static final MachineSounds SOUNDS = new MachineSounds(null, ComputingSounds.CDU_PUMPS, null);
    private static final int TICKS = 20;
    private static final int PERCENT = 100;
    private static final int INPUTS = 2;
    private static final int OUTPUTS = 2;
    private static final long STORE_SECONDS = 4;
    private static final Layout LAYOUT = new Layout(0, 0, 0, INPUTS, OUTPUTS, TANK);
    private static final int TOP = ServerRackStructure.HEIGHT - 1;
    private static final Set<ResourceLocation> HOT = Set.of(CoolingWater.HOT_WATER.id());
    private static final Set<ResourceLocation> COLD = Set.of(CoolingWater.COLD_WATER.id());

    public CduBlockEntity(final BlockPos pos, final BlockState state) {
        super(CoolingPlant.CDU_BE.get(), pos, state, LAYOUT, MachineEnergy.of(JsEnergy.ENERGY, JsEnergy.LOW,
                PUMP_WATTS * STORE_SECONDS, 2L * PUMP_WATTS / TICKS), PUMP_WATTS / TICKS);
        this.in = List.of(inputTank(0), inputTank(1));
        this.out = List.of(outputTank(0), outputTank(1));
    }

    /** The CDU {@code part} is a block of, or none while it is bound to none that is loaded. */
    public static @Nullable CduBlockEntity of(final CduPartBlockEntity part) {
        final BlockPos origin = part.originPos();
        return origin == null || part.getLevel() == null ? null
                : Loaded.blockEntity(part.getLevel(), origin) instanceof CduBlockEntity cdu ? cdu : null;
    }

    /** Which way its back looks: the face its energy is taken on. */
    public Direction back() {
        return facing().getOpposite();
    }

    /**
     * The water port at {@code part}, one of its own blocks, from above: in its roof, as one faces its front, the
     * plant's COLD inlet at the front right and its HOT outlet at the back right, the racks' COLD outlet at the front
     * left and their HOT inlet at the back left; none elsewhere.
     */
    public @Nullable IFluidHandler waterPort(final BlockPos part) {
        if (part.equals(at(0, TOP, 0))) {
            // Plain water is taken as Cold Water, as every COLD inlet takes it, into the one tank of Cold Water.
            final IFluidHandler cold = port(fluidsIn(), FaceMode.IN, COLD);
            return cold == null ? null : new ColdInlet(cold);
        }
        if (part.equals(at(0, TOP, 1))) {
            return port(fluidsOut(), FaceMode.OUT, HOT);
        }
        if (part.equals(at(1, TOP, 0))) {
            return port(fluidsOut(), FaceMode.OUT, COLD);
        }
        return part.equals(at(1, TOP, 1)) ? port(fluidsIn(), FaceMode.IN, HOT) : null;
    }

    /** What the water port at {@code part}, one of its own blocks, is to a player who looks at it; null for no port. */
    public @Nullable TextKey portName(final BlockPos part) {
        if (part.equals(at(0, TOP, 0))) {
            return PlantTexts.FROM_PLANT;
        }
        if (part.equals(at(0, TOP, 1))) {
            return PlantTexts.TO_PLANT;
        }
        if (part.equals(at(1, TOP, 0))) {
            return PlantTexts.TO_RACKS;
        }
        return part.equals(at(1, TOP, 1)) ? PlantTexts.FROM_RACKS : null;
    }

    /* No smoke of every machine's: what it gives off as it works is its model's own. */
    @Override
    public void animate(final Level level, final BlockPos pos, final RandomSource random) {
    }

    /** Its four waters by the port each goes through, for the tooltips of its window's feeds. */
    @Override
    public Optional<Text> tankName(final ResourceLocation fluid, final boolean taken) {
        final boolean hot = HOT.contains(fluid);
        if (taken) {
            return Optional.of((hot ? PlantTexts.FROM_RACKS : PlantTexts.FROM_PLANT).text());
        }
        return Optional.of((hot ? PlantTexts.TO_PLANT : PlantTexts.TO_RACKS).text());
    }

    /** How much water of the racks' loop is in the CDU now, cold and hot, in millibuckets. */
    public int racksHeld() {
        return PlantTanks.held(this.out, CoolingWater.COLD.get()) + PlantTanks.held(this.in, CoolingWater.HOT.get());
    }

    /** How much water of the plant's loop is in the CDU now, cold and hot, in millibuckets. */
    public int plantHeld() {
        return PlantTanks.held(this.in, CoolingWater.COLD.get()) + PlantTanks.held(this.out, CoolingWater.HOT.get());
    }

    /** Its energy's port, of J's Energy, at the bottom block at its back left as one faces its front, or none. */
    public @Nullable IEnergyPort energyClassPort(final BlockPos part) {
        return part.equals(powerEntry()) ? power().portStore() : null;
    }

    /** The same port, as FE, for a cable of FE. */
    public @Nullable IEnergyStorage feEnergyPort(final BlockPos part) {
        final EnergyStore store = power().portStore();
        if (!part.equals(powerEntry()) || store == null || !store.energy().acceptsFe()) {
            return null;
        }
        return new FaceEnergyStorage(store.asFe(), FaceMode.IN);
    }

    /* Its pumps draw energy unless the server lets the computers and the machines run free, as the chain's do. */
    @Override
    public boolean takesEnergy() {
        return ComputersServerConfig.drawEnergy();
    }

    /* Its pumps humming while they move the racks' water. */
    @Override
    protected MachineSounds sounds() {
        return SOUNDS;
    }

    /*
     * A second's work, as far as the racks' hot water, the plant's cold water and both outlets' room allow. The second
     * under way goes on as it began while it still can: worked out again with the water that came in meanwhile, it was
     * another piece of work, which starts from nothing, so racks that sent a little at a time waited until a full
     * second's water had piled up.
     */
    @Override
    protected Optional<Processing> process(final Level level, final ProcessingInput held) {
        // One saved with plain water in it has it made Cold Water, so its two waters never take both tanks.
        final ProcessingInput input = PlantTanks.settle(this, held, INPUTS);
        final int racks = PlantTanks.holding(input, CoolingWater.HOT.get());
        if (racks >= 0 && !this.racksFilled.get()) {
            this.racksFilled.set(true);
        }
        final int plant = PlantTanks.holding(input, CoolingWater.COLD.get());
        final int most = Math.min(Math.min(MOST_A_SECOND, PlantTanks.amount(input, racks)),
                Math.min(PlantTanks.amount(input, plant), Math.min(PlantTanks.room(this, OUTPUTS,
                        CoolingWater.COLD.get()), PlantTanks.room(this, OUTPUTS, CoolingWater.HOT.get()))));
        final int moved = getProgress() > 0 && this.moving > 0 && this.moving <= most ? this.moving : most;
        this.moving = Math.max(0, moved);
        if (moved <= 0) {
            return Optional.empty();
        }
        return Optional.of(new Processing(List.of(), List.of(new Take(racks, moved), new Take(plant, moved)),
                List.of(), List.of(new FluidStack(CoolingWater.COLD.get(), moved),
                new FluidStack(CoolingWater.HOT.get(), moved)), TICKS,
                PlantTanks.energyPerTick(PUMP_WATTS, moved, MOST_A_SECOND), List.of(), List.of(), List.of(),
                List.of()));
    }

    /* Under its state, what it waits for or the water it moves; a state that says why itself needs no more. */
    @Override
    protected void settled(final ServerLevel level, final MachineStatus status) {
        super.settled(level, status);
        note(switch (status) {
            case WORKING -> flow();
            case WAITING, OUTPUT_FULL, NO_ENERGY -> waitsFor();
            default -> Text.EMPTY;
        });
    }

    /** Its fill port, for a bucket used on any of its blocks. */
    CduFillPort fillPort() {
        return new CduFillPort(this);
    }

    /**
     * Whether the next {@code amount} poured in goes to the racks' loop: while it was never given any; then, the
     * plant's having some, while the racks' holds no more than it; and whenever only the racks' has the room.
     */
    boolean racksTakeNext(final int amount) {
        final boolean racksRoom = fillRacks(amount, IFluidHandler.FluidAction.SIMULATE) >= amount;
        final boolean plantRoom = fillPlant(amount, IFluidHandler.FluidAction.SIMULATE) >= amount;
        if (!racksRoom || !plantRoom) {
            return racksRoom;
        }
        final int plant = plantHeld();
        return !racksWatered() || plant > 0 && racksHeld() <= plant;
    }

    /** Pours up to {@code amount} of Cold Water into the racks' loop, at its COLD outlet; how much went in. */
    int fillRacks(final int amount, final IFluidHandler.FluidAction action) {
        final int filled = PlantTanks.put(this.out, CoolingWater.COLD.get(), amount, action);
        if (action.execute() && filled > 0) {
            this.racksFilled.set(true);
        }
        return filled;
    }

    /** Pours up to {@code amount} of Cold Water into the plant's loop, at its COLD inlet; how much went in. */
    int fillPlant(final int amount, final IFluidHandler.FluidAction action) {
        return PlantTanks.put(this.in, CoolingWater.COLD.get(), amount, action);
    }

    /* The water it moves a second, at the speed its energy lets it, and the heat that carries. */
    private Text flow() {
        final int flow = this.moving * speed() / PERCENT;
        return PlantTexts.FLOWING.with(flow, flow * CoolingWater.KILOWATT_A_MILLIBUCKET);
    }

    /* What it waits for, the first thing a player has to see to first. */
    private Text waitsFor() {
        if (takesEnergy() && power().stored() <= 0) {
            return PlantTexts.NO_ENERGY.text();
        }
        if (!racksWatered()) {
            return PlantTexts.NO_RACK_WATER.text();
        }
        if (PlantTanks.held(this.in, CoolingWater.COLD.get()) <= 0) {
            return PlantTexts.NO_PLANT_WATER.text();
        }
        return (PlantTanks.held(this.in, CoolingWater.HOT.get()) <= 0 ? PlantTexts.RESTING : PlantTexts.OUTLET_FULL)
                .text();
    }

    /* Whether the racks' loop has water: some of it here, or given here before and out in the racks now. */
    private boolean racksWatered() {
        return this.racksFilled.get() || racksHeld() > 0;
    }

    private BlockPos powerEntry() {
        return at(1, 0, 1);
    }

    private BlockPos at(final int w, final int h, final int d) {
        return ServerRackStructure.at(worldPosition, facing(), w, h, d);
    }

    /** Which way its front looks. */
    public Direction facing() {
        return getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)
                ? getBlockState().getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
    }

    private static @Nullable IFluidHandler port(final @Nullable IFluidHandler tanks, final FaceMode mode,
                                                final Set<ResourceLocation> products) {
        return tanks == null ? null : new ProductFluidHandler(new FaceFluidHandler(tanks, mode, ItemFilter.EVERYTHING),
                products);
    }
}
