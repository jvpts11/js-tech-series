/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import dev.jstech.computers.QuantumDevices;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.chain.machine.ChainFormedBlock;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.chain.machine.FormedEntries;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.hardware.QpuSpec;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.plant.ColdInlet;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.computers.quantum.Cryostat;
import dev.jstech.computers.quantum.IQuantumWork;
import dev.jstech.computers.quantum.QuantumJob;
import dev.jstech.computers.quantum.QuantumNetwork;
import dev.jstech.computers.quantum.QuantumProblem;
import dev.jstech.computers.quantum.QuantumQueue;
import dev.jstech.computers.quantum.QuantumStatus;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.JsCore;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.inventory.FaceFluidHandler;
import dev.jstech.core.inventory.FaceMode;
import dev.jstech.core.inventory.ItemFilter;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.jstechseries.network.INetworkMember;
import dev.jstech.core.jstechseries.network.NetworkCategory;
import dev.jstech.core.jstechseries.network.NetworkMembers;
import dev.jstech.core.jstechseries.network.NetworkMembership;
import dev.jstech.core.jstechseries.operation.OperationType;
import dev.jstech.core.machine.MachineBlockEntity;
import dev.jstech.core.machine.MachineEnergy;
import dev.jstech.core.machine.MachineResource;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.core.machine.MachineStructure;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.FaceMatterHandler;
import dev.jstech.core.matter.IMatterHandler;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.matter.MatterTank;
import dev.jstech.core.matter.ProductMatterHandler;
import dev.jstech.core.multiblock.PatternById;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.core.multiblock.ShapeMatch;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * IMB's quantum computer at work (computers/docs/design/quantum.md), its console once its structure stands whole round
 * it: the processor set in its chandelier, the dilution refrigerator that keeps it at about 10 mK ({@link Cryostat}),
 * and the problems its network hands it, one at a time. It cools on its energy and on cold water, which leaves it hot
 * at {@link CoolingWater#KILOWATT_A_MILLIBUCKET} kW for each millibucket a second, round a mixture its gas inlet fills
 * with helium once. Without any of them it warms, and has to cool down and be calibrated again; what it was handed
 * waits meanwhile.
 */
public class QuantumComputerBlockEntity extends MachineBlockEntity implements INetworkMember {

    private final FluidTank cold = new FluidTank(WATER_TANK, stack -> stack.is(CoolingWater.COLD.get()));
    private final FluidTank hot = new FluidTank(WATER_TANK, stack -> stack.is(CoolingWater.HOT.get()));
    private final MatterTank mixture = new MatterTank(MatterState.GAS, MIXTURE, 1L, this::setChanged);
    private final IFluidHandler inlet = new ColdInlet(cold);
    private final IFluidHandler outlet = new FaceFluidHandler(hot, FaceMode.OUT, ItemFilter.EVERYTHING);
    private final IMatterHandler heliumInlet = new ProductMatterHandler(new FaceMatterHandler(mixture, FaceMode.IN,
            ItemFilter.EVERYTHING), Set.of(Elements.of(Element.HELIUM).id()));
    private final Cryostat cryostat = new Cryostat();
    private final FormedEntries entries;
    private final NetworkMembership membership;
    /* The problems it was handed, the one it is on first. */
    private final QuantumQueue<IQuantumWork> work = new QuantumQueue<>();
    /* Where its data port stands, while its structure does. */
    private List<BlockPos> dataPorts = List.of();
    /* Whether the Core let it work this tick: built whole, switched on, nothing wrong with it or its energy. */
    private boolean let;
    /* Whether the last second had everything it needs, and whether a tick since then went without. */
    private boolean running;
    private boolean unfed;
    /* The part of a joule the last tick's draw left over. */
    private double owed;
    private int ticks;
    /* When it last ticked, in the level's time. */
    private long tickedAt = Long.MIN_VALUE / 2;
    /* What its model and its console show. */
    private final IntField shown = fields().integer("Shown", 0).toClient();
    private final BoolField solving = fields().flag("Solving", false).toClient();
    private final ValueField<String> name = fields().value("Hostname", Codec.STRING, "").toClient();
    private final ValueField<String> jobs = fields().value("Jobs", Codec.STRING, "").toClient();
    private final BoolField linked = fields().flag("Linked", false).toClient();
    private final IntField watts = fields().integer("Watts", 0).toClient();
    /* The id of what cost it its calibration, kept until it is calibrated again; 0 for nothing. */
    private final IntField lostTo = fields().integer("LostTo", 0).save().toClient();
    private final DerivedInt coldShown = fields().derived("Cold",
            () -> (int) Math.floor(cryostat.cold() * WHOLE)).toMenu();
    private final DerivedInt calibratedShown = fields().derived("Calibrated",
            () -> (int) Math.floor(cryostat.calibrated() * WHOLE)).toMenu();
    private final DerivedInt mixtureShown = fields().derived("Mixture", () -> (int) heldMixture()).toMenu();

    /** How much helium its refrigerator's mixture is, in millibuckets: filled once, and kept. */
    public static final int MIXTURE = 60;
    /* How long without a tick of its own it is taken as standing still, in ticks. */
    private static final int STILL = 40;
    /** A thousand, which the shares its console reads are out of. */
    public static final int WHOLE = 1_000;
    /* What its store holds, in joules, some ticks of the biggest processor's draw, and the most it takes in a tick. */
    private static final long STORE = 80_000L;
    private static final long TAKES_A_TICK = 32_000L;
    /* What its water ports hold, in millibuckets: some seconds of the biggest processor's water either way. */
    private static final int WATER_TANK = 4_000;
    private static final int WATTS_A_MILLIBUCKET = CoolingWater.KILOWATT_A_MILLIBUCKET * 1_000;
    /* What it draws while its mixture is missing: its console and its valves. */
    private static final double STANDBY_SHARE = 0.02;
    private static final int SECOND = 20;
    private static final String MODULE_PREFIX = "qpu_";
    private static final String NO_MODULE_NAME = "QUANTUM";
    private static final String COLD = "ColdWater";
    private static final String HOT = "HotWater";
    private static final String HELIUM = "Helium";
    private static final String DOWN = "Down";
    private static final String CALIBRATED = "Calibrated";

    public QuantumComputerBlockEntity(final BlockPos pos, final BlockState state) {
        super(QuantumDevices.COMPUTER_BE.get(), pos, state, 1, MachineEnergy.of(JsEnergy.ENERGY, JsEnergy.LOW,
                STORE, TAKES_A_TICK));
        // A machine is on from the moment it stands; a computer waits for its POWER button.
        control().setOn(false);
        getInventory().toClient().slotLimit(1)
                .accepts((slot, stack) -> HardwareRegistry.quantumModule(stack) != null)
                .lockedWhile(this::switchedOn).onChange(slot -> opened());
        fields().part("Cryostat", IFieldPart.of((tag, registries) -> {
            tag.put(COLD, cold.writeToNBT(registries, new CompoundTag()));
            tag.put(HOT, hot.writeToNBT(registries, new CompoundTag()));
            final CompoundTag held = new CompoundTag();
            mixture.save(held);
            tag.put(HELIUM, held);
            tag.putDouble(DOWN, cryostat.cold());
            tag.putDouble(CALIBRATED, cryostat.calibrated());
        }, (tag, registries) -> {
            cold.readFromNBT(registries, tag.getCompound(COLD));
            hot.readFromNBT(registries, tag.getCompound(HOT));
            mixture.load(tag.getCompound(HELIUM));
            cryostat.restore(tag.getDouble(DOWN), tag.getDouble(CALIBRATED));
        })).save();
        this.entries = new FormedEntries(this);
        this.membership = NetworkMembers.keep(this);
        fields().whenLoaded(level -> QuantumNetwork.of(level).add(this));
        fields().mirror(ChainFormedBlock.FORMED, this::formed);
        formsWith(MachineStructure.of(new PatternById(QuantumDevices.STRUCTURE)).merges());
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final QuantumComputerBlockEntity computer) {
        computer.let = false;
        MachineBlockEntity.serverTick(level, pos, state, computer);
        if (level instanceof ServerLevel server) {
            computer.tick(server);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level instanceof ServerLevel server) {
            QuantumNetwork.of(server).remove(this);
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level instanceof ServerLevel server) {
            QuantumNetwork.of(server).remove(this);
        }
    }

    @Override
    public NetworkCategory category() {
        return NetworkCategory.C;
    }

    @Override
    public List<OperationType<?>> carriesOut() {
        final List<OperationType<?>> out = new ArrayList<>();
        for (final String kind : List.of(ComputingOperations.OPTIMIZE, ComputingOperations.CRACK)) {
            JsCore.operations().get(kind).ifPresent(out::add);
        }
        return out;
    }

    /* A data cable reaches it by its data port, a block of its structure's back. */
    @Override
    public List<BlockPos> reachedBy(final BlockPos own) {
        return dataPorts;
    }

    /** The network it is on, or null. */
    @Nullable
    public NetworkUuid network() {
        return membership.network().orElse(null);
    }

    /** Whether its structure stands whole round it. */
    public boolean formed() {
        final MachineStructure structure = structure();
        return structure != null && structure.formed();
    }

    /** The space it takes up once built, which its model is drawn within. */
    public AABB renderBox() {
        final Direction facing = facing();
        final Direction clockwise = facing.getClockWise();
        return AABB.encapsulatingFullBlocks(worldPosition.relative(clockwise, -1),
                worldPosition.relative(clockwise, 1).above(QuantumDevices.HEIGHT - 1)
                        .relative(facing.getOpposite(), QuantumDevices.DEPTH - 1));
    }

    // Its ports, met on the back it stands them in alone.

    @Override
    public boolean portMeets(final BlockPos part, final @Nullable Direction side) {
        return side == null || side == facing().getOpposite();
    }

    @Override
    public @Nullable IFluidHandler fluidPort(final PortKind kind, final BlockPos part,
                                             final @Nullable Direction side) {
        return !portMeets(part, side) ? null : kind.input() ? inlet : outlet;
    }

    @Override
    public @Nullable IMatterHandler matterPort(final PortKind kind, final BlockPos part,
                                               final @Nullable Direction side) {
        return kind == PortKind.GAS_INPUT && portMeets(part, side) ? heliumInlet : null;
    }

    /*
     * Energy alone crosses its faces of what a machine's do: its processor is set and taken by hand, never by a pipe or
     * a hopper beside its console, which would warm it and lose every problem it holds.
     */
    @Override
    protected Set<MachineResource> resources() {
        return Set.of(MachineResource.ENERGY);
    }

    /* It draws energy unless the server lets the computers run free, as every one does. */
    @Override
    public boolean takesEnergy() {
        return ComputersServerConfig.drawEnergy();
    }

    // Its processor and its switches.

    /** The processor's module in its chandelier, or an empty stack. */
    public ItemStack moduleStack() {
        return getInventory().getStackInSlot(0);
    }

    /** What its processor is, or null with none. */
    public @Nullable QpuSpec spec() {
        return HardwareRegistry.quantumModule(moduleStack());
    }

    /** Sets one of {@code stack} in its empty chandelier; whether it went in. */
    public boolean setModule(final ItemStack stack) {
        if (!moduleStack().isEmpty() || !getInventory().isItemValid(0, stack)) {
            return false;
        }
        getInventory().setStackInSlot(0, stack.split(1));
        return true;
    }

    /** Takes its module out, or nothing while it is switched on. */
    public ItemStack takeModule() {
        if (switchedOn()) {
            return ItemStack.EMPTY;
        }
        final ItemStack taken = moduleStack().copy();
        getInventory().setStackInSlot(0, ItemStack.EMPTY);
        return taken;
    }

    /** Whether it is switched on. */
    public boolean switchedOn() {
        return control().on();
    }

    /** The POWER button. */
    public void togglePower() {
        control().setOn(!control().on());
        wake();
        setChanged();
    }

    /** The CALIBRATE switch: its processor's calibration started over. */
    public void recalibrate() {
        cryostat.recalibrate();
        lostTo.set(0);
        setChanged();
    }

    /** Its refrigerator, for whoever reads it on the server. */
    public Cryostat cryostat() {
        return cryostat;
    }

    /** The helium of its mixture, in millibuckets. */
    public long heldMixture() {
        return mixture.held().map(MatterStack::amount).orElse(0L);
    }

    // The problems it is handed.

    /**
     * Whether it takes problems now: cold, calibrated, with everything it needs, and at work. One in a chunk that is
     * loaded and no longer ticks stands as it last stood, and would keep whoever asked it waiting for ever.
     */
    public boolean ready() {
        return running && spec() != null && cryostat.phase(true) == Cryostat.Phase.READY && level != null
                && level.getGameTime() - tickedAt <= STILL;
    }

    /** How many problems it holds. */
    public int queued() {
        return work.size();
    }

    /** Hands it {@code problem}, to wait its turn, and to go on from where it was left if it was begun elsewhere. */
    public void hand(final IQuantumWork problem) {
        final int worked = (int) Math.floor(problem.begun() * problem.problem().ticks(gateBudget()));
        if (work.add(problem, problem.problem(), worked)) {
            showJobs();
        }
    }

    /** Whether it still holds {@code problem}: its processor changed, it lets go of all it had. */
    public boolean holds(final IQuantumWork problem) {
        return work.holds(problem);
    }

    /** Takes {@code problem} back, wherever it stands in its queue. */
    public void takeBack(final IQuantumWork problem) {
        if (work.remove(problem)) {
            showJobs();
        }
    }

    /** How far on it is with {@code problem}, from 0 to 1. */
    public double progress(final IQuantumWork problem) {
        return work.progress(problem, gateBudget());
    }

    // What its model and its console show, on either side.

    public QuantumStatus shown() {
        return QuantumStatus.byId(shown.get());
    }

    /** Whether a problem is on its processor now. */
    public boolean solving() {
        return solving.get();
    }

    /** The name it goes by on its network, after its processor: {@code STARLING-01}. */
    public String hostname() {
        return name.get() == null ? "" : name.get();
    }

    /** The first problems of its queue. */
    public List<QuantumJob> jobs() {
        return QuantumJob.read(jobs.get() == null ? "" : jobs.get());
    }

    /** Whether it is on a network. */
    public boolean linked() {
        return linked.get();
    }

    /** What it draws, in watts. */
    public int wattsShown() {
        return watts.get();
    }

    /** What cost it the calibration it is short of, or off when nothing did. */
    public QuantumStatus lostTo() {
        return QuantumStatus.byId(lostTo.get());
    }

    /** How far down it is, in thousandths, as its console last read it. */
    public int coldShown() {
        return coldShown.getAsInt();
    }

    /** How far its processor is calibrated, in thousandths, as its console last read it. */
    public int calibratedShown() {
        return calibratedShown.getAsInt();
    }

    /** The helium of its mixture, in millibuckets, as its console last read it. */
    public int mixtureShown() {
        return mixtureShown.getAsInt();
    }

    /* Reached only while the Core lets it work: its own tick, next, sees it was. */
    @Override
    protected MachineStatus work(final ServerLevel level) {
        let = true;
        return MachineStatus.WORKING;
    }

    /* Its structure was checked again: its entries draw nothing while it stands, and its data port is found. */
    @Override
    protected void structureChecked(final ServerLevel level) {
        final Optional<ShapeMatch.Formed> formed = formed() ? structure().structure() : Optional.empty();
        if (formed.isEmpty()) {
            entries.letGo(level);
            dataPorts = List.of();
            return;
        }
        final List<BlockPos> ports = new ArrayList<>();
        for (final long at : formed.get().parts()) {
            final BlockPos pos = BlockPos.of(at);
            if (level.getBlockState(pos).is(ChainMachineBlocks.DATA_PORT.get())) {
                ports.add(pos);
            }
        }
        dataPorts = List.copyOf(ports);
        entries.hide(level, formed.get());
    }

    private void tick(final ServerLevel level) {
        tickedAt = level.getGameTime();
        final QpuSpec spec = let ? spec() : null;
        final int drawn = spec == null ? 0 : drawNow(spec);
        if (spec != null && !feed(drawn)) {
            unfed = true;
        }
        solve(spec != null && !unfed);
        if (++ticks >= SECOND) {
            ticks = 0;
            second(level, spec, drawn);
        }
    }

    /* Spends a tick of {@code drawn} watts, the part of a joule left over paid with the next; whether it had them. */
    private boolean feed(final int drawn) {
        if (!takesEnergy()) {
            return true;
        }
        final double need = (double) drawn / SECOND + owed;
        final long whole = (long) need;
        if (power().stored() < (long) Math.ceil(need)) {
            owed = 0.0;
            return false;
        }
        power().spend(whole);
        drew(whole);
        owed = need - whole;
        return true;
    }

    /* A tick on the problem at the head of its queue, while it is {@code fed}, cold and calibrated. */
    private void solve(final boolean fed) {
        final boolean on = fed && ready() && work.size() > 0;
        solving.set(on);
        final IQuantumWork solved = on ? work.work(gateBudget()) : null;
        if (solved != null) {
            solved.solved(this);
            showJobs();
            if (solved.problem().kind() != QuantumProblem.Kind.WALLET_KEY) {
                JscEvents.awardOperator(this, JscEvents.QUANTUM_ANSWERED);
            }
        }
    }

    /* The gates its processor runs for one problem, none with no processor. */
    private long gateBudget() {
        final QpuSpec spec = spec();
        return spec == null ? 0L : spec.gateBudget();
    }

    /* Once a second: the water through it, its mixture and its energy looked at, and the refrigerator's own second. */
    private void second(final ServerLevel level, final @Nullable QpuSpec spec, final int drawn) {
        final boolean fed = spec != null && !unfed;
        final boolean mixed = heldMixture() >= MIXTURE;
        running = fed && mixed && water(drawn);
        unfed = false;
        final double calibrated = cryostat.calibrated();
        final double before = cryostat.cold() + calibrated;
        cryostat.second(running);
        final QuantumStatus status = statusNow(fed, mixed);
        if (calibrated > 0.0 && cryostat.calibrated() <= 0.0) {
            lostTo.set(status.lacking() ? status.id() : 0);
        }
        if (status == QuantumStatus.ONLINE) {
            lostTo.set(0);
        }
        if (status == QuantumStatus.ONLINE && shown() != QuantumStatus.ONLINE) {
            JscEvents.awardOperator(this, JscEvents.QUANTUM_READY);
        }
        shown.set(status.id());
        watts.set(fed ? drawn : 0);
        linked.set(network() != null);
        name.set(nameNow(level));
        showJobs();
        if (running || before != cryostat.cold() + cryostat.calibrated()) {
            setChanged();
        }
    }

    /* The second's water for {@code drawn} watts: moved cold to hot whole, or not at all when either end is short. */
    private boolean water(final int drawn) {
        final int needed = (drawn + WATTS_A_MILLIBUCKET - 1) / WATTS_A_MILLIBUCKET;
        if (cold.getFluidAmount() < needed || hot.getSpace() < needed) {
            return false;
        }
        cold.drain(needed, IFluidHandler.FluidAction.EXECUTE);
        hot.fill(new FluidStack(CoolingWater.HOT.get(), needed), IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    /* What it draws this tick: all its machine asks at its phase, or a standby's trickle while its mixture is short. */
    private int drawNow(final QpuSpec spec) {
        return heldMixture() < MIXTURE ? (int) Math.round(spec.watts() * STANDBY_SHARE)
                : Cryostat.draw(spec.watts(), cryostat.phase(true), solving.get());
    }

    private QuantumStatus statusNow(final boolean fed, final boolean mixed) {
        if (!formed()) {
            return QuantumStatus.NOT_BUILT;
        }
        if (!switchedOn()) {
            return QuantumStatus.OFF;
        }
        if (spec() == null) {
            return QuantumStatus.NO_MODULE;
        }
        if (!let) {
            // Its line may be live and well: what holds it is said, and not that it has no energy.
            return switch (status()) {
                case DAMAGED -> QuantumStatus.DAMAGED;
                case OVERVOLTAGE, UNDERVOLTAGE -> QuantumStatus.BAD_VOLTAGE;
                case FUSE_BLOWN -> QuantumStatus.BLOWN_FUSE;
                case OFF_BY_REDSTONE -> QuantumStatus.HELD_BY_REDSTONE;
                default -> QuantumStatus.NO_POWER;
            };
        }
        if (!fed) {
            return QuantumStatus.NO_POWER;
        }
        if (!mixed) {
            return QuantumStatus.NO_HELIUM;
        }
        if (!running) {
            return QuantumStatus.NO_WATER;
        }
        return switch (cryostat.phase(true)) {
            case WARM, COOLING -> QuantumStatus.COOLING;
            case CALIBRATING -> QuantumStatus.CALIBRATING;
            case READY -> QuantumStatus.ONLINE;
        };
    }

    /* Its processor's name and its number among its network's, as a data centre names its machines. */
    private String nameNow(final ServerLevel level) {
        String word = NO_MODULE_NAME;
        if (!moduleStack().isEmpty()) {
            final String path = BuiltInRegistries.ITEM.getKey(moduleStack().getItem()).getPath();
            word = (path.startsWith(MODULE_PREFIX) ? path.substring(MODULE_PREFIX.length()) : path).replace('_', '-')
                    .toUpperCase(Locale.ROOT);
        }
        return String.format(Locale.ROOT, "%s-%02d", word, QuantumNetwork.of(level).numberOf(this));
    }

    /* The head of its queue as its console shows it, sent only when it changed. */
    private void showJobs() {
        jobs.set(QuantumJob.written(work.shown(QuantumJob.SHOWN, ready(), gateBudget())));
    }

    /*
     * Its cryostat was opened to change its module: it is warm again, and what it was handed goes back, for a
     * processor it was reckoned for that may be gone.
     */
    private void opened() {
        if (level != null && !level.isClientSide()) {
            cryostat.restore(0.0, 0.0);
            work.clear();
            showJobs();
            setChanged();
        }
    }

    private Direction facing() {
        return getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)
                ? getBlockState().getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
    }
}
