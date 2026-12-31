/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.FibreReach;
import dev.jstech.computers.block.ImmersionTankStructure;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.plant.ColdInlet;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.computers.plant.ImmersionFluids;
import dev.jstech.core.bigblock.BigBlockFootprint;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.inventory.FaceFluidHandler;
import dev.jstech.core.inventory.FaceMode;
import dev.jstech.core.inventory.ItemFilter;
import dev.jstech.core.item.ItemStates;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The immersion tank (computers/docs/design/servers-and-racks.md, computers/docs/design/temperature.md): a rack lying
 * on the floor whose eight seats are its eight rows, its servers standing in a dielectric fluid with their fans
 * stopped. The fluid takes their heat to the tank's heat exchanger, and the facility's water takes it away: Cold
 * Water in at the low port of its end, Hot Water out at the high one, {@link CoolingWater#KILOWATT_A_MILLIBUCKET} kW
 * for each millibucket a second, up to what its fluid carries at most (about 100 kW for the oil, 200 kW for the
 * two-phase fluid). That is its whole thermal budget: with the pump off, no water or no fluid, nothing takes the heat
 * away, the fluid heats and the servers slow down and trip, as in any rack. The two-phase fluid boils off slowly as it
 * works and must be topped up.
 */
public class ImmersionTankBlockEntity extends ServerRackBlockEntity {

    private final FluidTank fluid = new FluidTank(CAPACITY, this::takesFluid) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final FluidTank cold = new FluidTank(WATER_TANK, stack -> stack.is(CoolingWater.COLD.get()));
    private final FluidTank hot = new FluidTank(WATER_TANK, stack -> stack.is(CoolingWater.HOT.get()));
    private final IFluidHandler inlet = new ColdInlet(cold);
    private final IFluidHandler outlet = new FaceFluidHandler(hot, FaceMode.OUT, ItemFilter.EVERYTHING);
    private final BoolField pump = fields().flag("Pump", true).save().toClient();
    /* What the water could carry in the last second, in watts: the tank's thermal budget. */
    private int budgetWatts;
    /* Whether the last second's heat wanted more water than came in. */
    private boolean waterShort;
    /* The two-phase fluid boiled off and not yet a whole millibucket. */
    private double boiledOff;
    private int ticks;
    /* The fluid held goes to every player who sees the tank, whose model shows it; the rest only to its screen. */
    private final DerivedInt fluidShown = fields().derived("TankFluid", this::fluidCode).toClient();
    /* How high its fluid stands, in pixels, told to who sees it only as it rises or falls by one. */
    private final DerivedInt levelShown = fields().derived("TankLevel", this::levelPixels).toClient();
    private final DerivedInt amountShown = fields().derived("TankAmount", fluid::getFluidAmount).toMenu();
    private final DerivedInt budgetShown = fields().derived("TankBudget", () -> budgetWatts).toMenu();
    private final DerivedInt loadShown = fields().derived("TankLoad", this::thermalLoadWatts).toMenu();
    private final DerivedInt celsiusShown = fields().derived("TankCelsius",
            () -> thermal().celsius()).toMenu();
    private final DerivedInt stateShown = fields().derived("TankState", () -> state().id()).toMenu();
    private final DerivedInt waterShown = fields().derived("TankWater", () -> water().id()).toMenu();
    /* How many of each seated server's own bays hold a drive, for its seat's tooltip; the bays are not shown. */
    private final DerivedInt[] drivesShown = new DerivedInt[CAPACITY_U];

    /** How much fluid the tank holds, in millibuckets: sixteen buckets. */
    public static final int CAPACITY = 16_000;
    /* The pixels a full tank stands high: to its brim, or as far as the two-phase fluid's coil. */
    private static final double FULL = 25;
    private static final double FULL_UNDER_THE_COIL = 21.5;
    /* Below this share of its fluid a server's top stands out of it, and the tank takes less heat away. */
    public static final double FULL_DEPTH = 0.75;
    /* Below this share the FLUID lamp asks for topping up. */
    public static final double TOP_UP_BELOW = 0.9;
    /* The two-phase fluid boils off a millibucket a minute for every 20 kW it takes away. */
    private static final double BOILED_MB_A_WATT_SECOND = 1.0 / (20_000.0 * 60.0);
    /* What each water port holds, in millibuckets: some seconds of a full tank's water either way. */
    private static final int WATER_TANK = 1_000;
    private static final int WATTS_A_MILLIBUCKET = CoolingWater.KILOWATT_A_MILLIBUCKET * 1_000;
    private static final int SECOND = 20;
    private static final String FLUID = "Fluid";
    private static final String COLD = "Cold";
    private static final String HOT = "Hot";
    private static final String BUDGET = "Budget";
    private static final String BOILED = "Boiled";

    public ImmersionTankBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.IMMERSION_TANK_BE.get(), pos, state);
        fields().part("Tank", IFieldPart.of((tag, registries) -> {
            tag.put(FLUID, fluid.writeToNBT(registries, new CompoundTag()));
            tag.put(COLD, cold.writeToNBT(registries, new CompoundTag()));
            tag.put(HOT, hot.writeToNBT(registries, new CompoundTag()));
            tag.putInt(BUDGET, budgetWatts);
            tag.putDouble(BOILED, boiledOff);
        }, (tag, registries) -> {
            fluid.readFromNBT(registries, tag.getCompound(FLUID));
            cold.readFromNBT(registries, tag.getCompound(COLD));
            hot.readFromNBT(registries, tag.getCompound(HOT));
            budgetWatts = tag.getInt(BUDGET);
            boiledOff = tag.getDouble(BOILED);
        })).save();
        for (int seat = 0; seat < CAPACITY_U; seat++) {
            final int which = seat;
            drivesShown[seat] = fields().derived("TankDrives" + seat, () -> drivesIn(which)).toMenu();
        }
    }

    /** What the tank shows of itself: off with nothing running, at work, slowed by its heat, or tripped. */
    public enum State implements IStableId {
        OFF(0),
        ONLINE(1),
        SLOWED(2),
        TRIPPED(3);

        private final int id;

        private static final StableIds<State> IDS = StableIds.of(State.class);

        State(final int id) {
            this.id = id;
        }

        /** The state whose id is {@code id}; off for a number none has. */
        public static State byId(final int id) {
            return IDS.byId(id, OFF);
        }

        @Override
        public int id() {
            return id;
        }
    }

    /** How the facility's water stands: coming in as fast as the heat asks, short of it, or none at all. */
    public enum Water implements IStableId {
        FLOWING(0),
        SHORT(1),
        NONE(2);

        private final int id;

        private static final StableIds<Water> IDS = StableIds.of(Water.class);

        Water(final int id) {
            this.id = id;
        }

        /** The water's state whose id is {@code id}; flowing for a number none has. */
        public static Water byId(final int id) {
            return IDS.byId(id, FLOWING);
        }

        @Override
        public int id() {
            return id;
        }
    }

    /** The tank seats servers alone: the 1U, storage and compute servers and the qServes of every era, no unit. */
    @Override
    public boolean acceptsChassis(final ItemStack stack) {
        return !(stack.getItem() instanceof RackUnitItem) && super.acceptsChassis(stack);
    }

    /** The tank has the optical port every Exa machine has, as no Fibre Optic Interface goes in it. */
    @Override
    protected FibreReach ownFibre() {
        return FibreReach.EXA;
    }

    /** Its budget is what its water carries away, as far as its fluid takes the heat to it. */
    @Override
    public int thermalBudgetWatts() {
        return budgetWatts;
    }

    /**
     * The tank's ports: the cold water's inlet and the hot water's outlet on its end clockwise of the front, and its
     * roof, through which its fluid is poured in or drawn off, on any of its top blocks.
     */
    @Override
    public @Nullable IFluidHandler coolantPort(final BlockPos part, final @Nullable Direction side) {
        if (!getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)) {
            return null;
        }
        final Direction facing = getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        final boolean endFace = side == null || side == ImmersionTankStructure.portFace(facing);
        if (endFace && part.equals(ImmersionTankStructure.coldInlet(worldPosition, facing))) {
            return inlet;
        }
        if (endFace && part.equals(ImmersionTankStructure.hotOutlet(worldPosition, facing))) {
            return outlet;
        }
        return side == Direction.UP && ImmersionTankStructure.isTopLayer(worldPosition, part) ? fluid : null;
    }

    /** Its COLD inlet, on its end, which a bucket of water used on any of its blocks fills. */
    @Override
    public IFluidHandler waterInlet() {
        return inlet;
    }

    /** The fluid the servers stand in, for a bucket poured in or drawn off. */
    public FluidTank immersionFluid() {
        return fluid;
    }

    /** Which fluid it holds, or none while it is empty. */
    public @Nullable ImmersionFluids.Kind kind() {
        return ImmersionFluids.kindOf(fluid.getFluid());
    }

    /** How full it is, from 0 to 1. */
    public double level() {
        return fluid.getFluidAmount() / (double) CAPACITY;
    }

    /** Whether its FLUID lamp asks for topping up: some fluid, less than nine tenths of it. */
    public boolean wantsTopUp() {
        return fluid.getFluidAmount() > 0 && level() < TOP_UP_BELOW;
    }

    /** Whether its pump runs, which moves the fluid through its heat exchanger. */
    public boolean pumpOn() {
        return pump.get();
    }

    /** Throws the PUMP switch. */
    public void togglePump() {
        pump.set(!pump.get());
        setChanged();
    }

    /**
     * The POWER button: with any of its servers running, it switches them all off; with none, it switches on every
     * one seated, as their bay switches would.
     */
    public void powerAll() {
        final List<Integer> seats = computerSlots();
        final boolean anyOn = seats.stream().anyMatch(this::bayPowerOn);
        for (final int seat : seats) {
            if (bayPowerOn(seat) == anyOn) {
                toggleBayPower(seat);
            }
        }
    }

    /** What the tank shows of itself now. */
    public State state() {
        if (thermal().cooling()) {
            return State.TRIPPED;
        }
        if (computerSlots().stream().noneMatch(this::bayPowerOn)) {
            return State.OFF;
        }
        return thermalThrottled() ? State.SLOWED : State.ONLINE;
    }

    /** How the water stands now. */
    public Water water() {
        if (cold.getFluidAmount() == 0 && thermalLoadWatts() > 0) {
            return Water.NONE;
        }
        return waterShort ? Water.SHORT : Water.FLOWING;
    }

    /** The fluid shown on its screen: 0 for none, 1 for the oil, 2 for the two-phase fluid. */
    public int fluidShown() {
        return fluidShown.getAsInt();
    }

    /**
     * How high the fluid stands over the tank's floor, in pixels, as who sees the tank knows it: none for an empty
     * one, and at least one for any fluid at all. The two-phase fluid stops short of the brim, under its cold coil.
     */
    public int levelShown() {
        return levelShown.getAsInt();
    }

    public int amountShown() {
        return amountShown.getAsInt();
    }

    public int budgetShown() {
        return budgetShown.getAsInt();
    }

    public int loadShown() {
        return loadShown.getAsInt();
    }

    public int celsiusShown() {
        return celsiusShown.getAsInt();
    }

    public State stateShown() {
        return State.byId(stateShown.getAsInt());
    }

    public Water waterShown() {
        return Water.byId(waterShown.getAsInt());
    }

    /** How many of the own bays of the server seated at {@code seat} hold a drive, as the menu last had it. */
    public int drivesShown(final int seat) {
        return seat >= 0 && seat < CAPACITY_U ? drivesShown[seat].getAsInt() : 0;
    }

    private int levelPixels() {
        if (fluid.getFluidAmount() == 0) {
            return 0;
        }
        final double most = kind() == ImmersionFluids.Kind.TWO_PHASE ? FULL_UNDER_THE_COIL : FULL;
        return Math.max(1, (int) Math.round(most * level()));
    }

    @Override
    protected List<BlockPos> footprint(final BlockPos origin, final Direction facing) {
        return new BigBlockFootprint(ImmersionTankStructure.PATTERN).allPositions(origin, facing);
    }

    /* A tank holds no Tape Library: no tape work. */
    @Override
    protected void tickTapeWork(final ServerLevel level) {
    }

    /*
     * Once a second, before the servers run: the water through the heat exchanger, as much as the heat asks, as far as
     * the fluid takes it there; what could have gone through is the budget the heat is weighed against. The two-phase
     * fluid boils off with what it takes away.
     */
    @Override
    protected void tickHost(final ServerLevel level) {
        super.tickHost(level);
        if (++ticks < SECOND) {
            return;
        }
        ticks = 0;
        final ImmersionFluids.Kind kind = kind();
        final int load = thermalLoadWatts();
        if (kind == null || !pump.get()) {
            budgetWatts = 0;
            waterShort = false;
            return;
        }
        final int canMb = Math.min(kind.mostWatts() / WATTS_A_MILLIBUCKET,
                Math.min(cold.getFluidAmount(), hot.getSpace()));
        final int askedMb = (load + WATTS_A_MILLIBUCKET - 1) / WATTS_A_MILLIBUCKET;
        final int moved = Math.min(canMb, askedMb);
        if (moved > 0) {
            cold.drain(moved, IFluidHandler.FluidAction.EXECUTE);
            hot.fill(new FluidStack(CoolingWater.HOT.get(), moved), IFluidHandler.FluidAction.EXECUTE);
        }
        waterShort = askedMb > canMb;
        budgetWatts = (int) Math.round(canMb * WATTS_A_MILLIBUCKET * Math.min(1.0, level() / FULL_DEPTH));
        if (kind == ImmersionFluids.Kind.TWO_PHASE && moved > 0) {
            // What it took away this second, in watts for one second, boils that share of a millibucket off.
            boiledOff += moved * WATTS_A_MILLIBUCKET * BOILED_MB_A_WATT_SECOND;
            final int whole = (int) boiledOff;
            if (whole > 0) {
                fluid.drain(whole, IFluidHandler.FluidAction.EXECUTE);
                boiledOff -= whole;
            }
        }
        setChanged();
    }

    /* Broken, it keeps its fluid in its item; placed from one that holds some, it starts with it. */
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!fluid.isEmpty()) {
            components.set(ItemStates.FLUID.get(), SimpleFluidContent.copyOf(fluid.getFluid()));
        }
    }

    @Override
    protected void applyImplicitComponents(final DataComponentInput input) {
        super.applyImplicitComponents(input);
        final SimpleFluidContent kept = input.getOrDefault(ItemStates.FLUID.get(), SimpleFluidContent.EMPTY);
        if (ImmersionFluids.kindOf(kept.copy()) != null) {
            fluid.setFluid(kept.copy());
            setChanged();
        }
    }

    /* One fluid at a time: the oil and the two-phase fluid never mix, and nothing else goes in. */
    private boolean takesFluid(final FluidStack stack) {
        final ImmersionFluids.Kind offered = ImmersionFluids.kindOf(stack);
        final ImmersionFluids.Kind held = kind();
        return offered != null && (held == null || held == offered);
    }

    private int drivesIn(final int seat) {
        int count = 0;
        for (final int bay : ownBays(seat, getServers().getStackInSlot(seat))) {
            if (!getFrontSlots().getStackInSlot(bay).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private int fluidCode() {
        final ImmersionFluids.Kind held = kind();
        return held == null ? 0 : held.id();
    }
}
