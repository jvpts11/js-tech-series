/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.energy;

import dev.jstech.core.JsCore;
import dev.jstech.core.cable.CableParts;
import dev.jstech.core.cable.CableType;
import dev.jstech.core.cable.NarrowestWire;
import dev.jstech.core.diagnostic.Section;
import dev.jstech.core.energy.internal.EnergyNetwork;
import dev.jstech.core.grid.CoreGrids;
import dev.jstech.core.grid.Grid;
import dev.jstech.core.grid.GridKind;
import dev.jstech.core.grid.GridPlace;
import dev.jstech.core.grid.GridPlaces;
import dev.jstech.core.grid.IGridMover;
import dev.jstech.core.grid.LineSurvey;
import dev.jstech.core.log.CoreLogs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * The grid of one class of an energy in one dimension as it moves the energy: each connected part of the grid with the
 * blocks its wires plug into, and what each part moved in the last tick. The parts are worked out again only when the
 * grid's shape changes or a wire comes to meet another block; a tick only shares the energy out. Nothing here is saved:
 * it is worked out from the wires as they load.
 *
 * <p>A block gives energy when it can give and not take (a generator), takes it when it can take and not give, and
 * holds it when it can do both: for FE as the game's energy capability on the face a wire plugs into says, for a mod's
 * own energy as its port does ({@link EnergyPorts#PORT}). Each block of a wire loses its cable's own share and its
 * class's loss by distance. A port of another class takes and gives nothing on the line; each tick the line is live,
 * it is told what befalls it, as its energy's rule says.
 */
public final class LevelEnergy implements IGridMover {

    private final GridKind kind;
    private final Energy energy;
    private final EnergyClass lineClass;
    private final List<EnergyNetwork> parts = new ArrayList<>();
    private final List<List<PortNode>> portsOfParts = new ArrayList<>();
    private final List<Map<Long, Long>> nodesOfParts = new ArrayList<>();
    private final List<Map<Long, Asked>> nodeObjectsOfParts = new ArrayList<>();
    private final List<Integer> cablesOfParts = new ArrayList<>();
    private final List<Optional<LineSurvey.Narrowest>> narrowestOfParts = new ArrayList<>();
    private final Map<Long, Integer> partOfWire = new HashMap<>();
    private final Map<Long, CableType> typeOfWire = new HashMap<>();
    private final Map<Long, Long> watchedUntil = new HashMap<>();
    private List<EnergyDistributionResult> lastTick = List.of();
    private long builtVersion = -1L;
    private long builtTaps = -1L;
    private long taps;

    /** What the debug screen calls the time the energy grid takes to move a tick's energy. */
    public static final ResourceLocation TIMING = ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "energy_grid");
    /** The work of moving a tick's energy, timed, named in profilers and watched for stalls. */
    public static final Section SECTION = Section.builder(TIMING, CoreLogs.ENERGY).declare();

    /** The work that shares FE along the grid of {@code kind}, one for each dimension. */
    public LevelEnergy(final GridKind kind) {
        this(kind, Energies.FE, Energies.FE.lowest());
    }

    /** The work that shares {@code energy} along the grid of {@code kind}, its lines of {@code lineClass}. */
    public LevelEnergy(final GridKind kind, final Energy energy, final EnergyClass lineClass) {
        this.kind = kind;
        this.energy = energy;
        this.lineClass = lineClass;
    }

    /**
     * Whether a line of {@code energy} plugs into the block at {@code pos}, met on its {@code face}: for FE, one that
     * offers the game's energy capability; for a mod's own energy, one with a port of that energy, of whatever class,
     * so a port of another class learns what befalls it.
     */
    public static boolean plugsInto(final Energy energy, final ServerLevel level, final BlockPos pos,
                                    final Direction face) {
        if (energy == Energies.FE) {
            return level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, face) != null;
        }
        // A surge arrester stands on a line as a machine does, to take its surges to earth.
        if (level.getCapability(SurgeArresters.ARRESTER, pos, face) != null) {
            return true;
        }
        final IEnergyPort port = level.getCapability(EnergyPorts.PORT, pos, face);
        if (port != null) {
            return port.energy() == energy;
        }
        return energy.acceptsFe() && level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, face) != null;
    }

    /** The energy it moves. */
    public Energy energy() {
        return this.energy;
    }

    /** What each connected part of the grid moved in the last tick. */
    public List<EnergyDistributionResult> lastTick() {
        return this.lastTick;
    }

    /** How many connected parts the grid is in. */
    public int partCount() {
        return this.parts.size();
    }

    /** What the part of the grid the wire numbered {@code wire} is in moved in the last tick; empty for none. */
    public Optional<EnergyDistributionResult> lastTickOf(final long wire) {
        final Integer part = this.partOfWire.get(wire);
        return part == null || part >= this.lastTick.size() ? Optional.empty()
                : Optional.of(this.lastTick.get(part));
    }

    /**
     * Keeps which way the energy runs through the wire numbered {@code wire} until tick {@code until}, as an instrument
     * clamped on it asks: only watched wires pay for it.
     */
    public void watch(final long wire, final long until) {
        this.watchedUntil.merge(wire, until, Math::max);
    }

    /** Which connected part of the grid the wire numbered {@code wire} is in, counted from 0; none for no wire of it. */
    public OptionalInt partOf(final long wire) {
        final Integer part = this.partOfWire.get(wire);
        return part == null ? OptionalInt.empty() : OptionalInt.of(part);
    }

    /** The cable of the wire numbered {@code wire}, when it is a wire of this grid. */
    public Optional<CableType> typeOf(final long wire) {
        return Optional.ofNullable(this.typeOfWire.get(wire));
    }

    /**
     * Where the energy through the wire numbered {@code wire} went in the last tick: the block of the wire or the
     * machine most of it ran toward. Only for a watched wire through which anything ran.
     */
    public Optional<BlockPos> towardOf(final ServerLevel level, final long wire) {
        final Integer part = this.partOfWire.get(wire);
        final Optional<EnergyDistributionResult> tick = lastTickOf(wire);
        if (part == null || tick.isEmpty()) {
            return Optional.empty();
        }
        final OptionalLong toward = tick.get().towardOf(wire);
        if (toward.isEmpty()) {
            return Optional.empty();
        }
        final long next = toward.getAsLong();
        if (next < 0) {
            for (final Map.Entry<Long, Long> machine : this.nodesOfParts.get(part).entrySet()) {
                if (machine.getValue() == next) {
                    return Optional.of(BlockPos.of(machine.getKey()));
                }
            }
            return Optional.empty();
        }
        final GridPlace place = CoreGrids.places(level).place(next);
        return place == null ? Optional.empty() : Optional.of(BlockPos.of(place.pos()));
    }

    /**
     * What the block at {@code pos} took in and gave out in the last tick, through the part of the grid the wire
     * numbered {@code wire} is in; empty when the wire does not plug into it.
     */
    public Optional<Flow> flowAt(final long wire, final BlockPos pos) {
        final Integer part = this.partOfWire.get(wire);
        if (part == null || part >= this.lastTick.size()) {
            return Optional.empty();
        }
        final Long node = this.nodesOfParts.get(part).get(pos.asLong());
        if (node == null) {
            return Optional.empty();
        }
        final EnergyDistributionResult tick = this.lastTick.get(part);
        return Optional.of(new Flow(tick.perConsumerDelivered().getOrDefault(node, 0L),
                tick.perSupplierSent().getOrDefault(node, 0L)));
    }

    /** A wire came to meet a machine or stopped meeting one: the parts are worked out again before the next tick. */
    @Override
    public void tapsChanged() {
        this.taps++;
    }

    /** Whether the part of the grid the wire numbered {@code wire} is in had energy to give in the last tick. */
    @Override
    public boolean live(final long wire) {
        return lastTickOf(wire).map(tick -> tick.totalSupply() > 0).orElse(false);
    }

    /**
     * A lightning surge along the part of the grid the wire numbered {@code wire} is in: a surge arrester on the part
     * takes it to earth; otherwise it burns every machine on the part, unless the fuse in its protection slot blows
     * first. Whether it reached the machines.
     */
    public boolean surge(final ServerLevel level, final long wire) {
        final Integer part = this.partOfWire.get(wire);
        if (part == null || part >= this.portsOfParts.size()) {
            return false;
        }
        for (final long at : this.nodesOfParts.get(part).keySet()) {
            final BlockPos pos = BlockPos.of(at);
            final SurgeArresters.ISurgeArrester arrester = level.getCapability(SurgeArresters.ARRESTER, pos, null);
            if (arrester != null) {
                arrester.took(level, pos);
                return false;
            }
        }
        for (final PortNode port : this.portsOfParts.get(part)) {
            port.surge(level.getGameTime());
        }
        return true;
    }

    /**
     * What the part of the grid the wire numbered {@code wire} is in did in the last tick: each block it plugs into as
     * a generator, a consumer or a store, with what it gave and took; what the generators sent, what was asked, and what
     * the cables lost.
     */
    @Override
    public Optional<LineSurvey> survey(final long wire) {
        final Integer part = this.partOfWire.get(wire);
        if (part == null || part >= this.lastTick.size()) {
            return Optional.empty();
        }
        final EnergyDistributionResult tick = this.lastTick.get(part);
        final Map<Long, Asked> objects = this.nodeObjectsOfParts.get(part);
        final List<LineSurvey.Member> members = new ArrayList<>();
        long wanted = 0L;
        for (final Map.Entry<Long, Long> machine : this.nodesOfParts.get(part).entrySet()) {
            final long node = machine.getValue();
            final long gave = tick.perSupplierSent().getOrDefault(node, 0L);
            final long took = tick.perConsumerDelivered().getOrDefault(node, 0L);
            final Asked object = objects.get(node);
            final LineSurvey.Role role = object == null ? LineSurvey.Role.of(gave > 0, took > 0)
                    : switch (object.role()) {
                        case GENERATOR -> LineSurvey.Role.SOURCE;
                        case CONSUMER -> LineSurvey.Role.CONSUMER;
                        case STORAGE -> LineSurvey.Role.STORE;
                    };
            // What the consumers asked: a store that wants charging asks for no work to be done.
            if (object != null && role == LineSurvey.Role.CONSUMER) {
                wanted += object.asked();
            }
            members.add(new LineSurvey.Member(machine.getKey(), role, gave, took));
        }
        return Optional.of(new LineSurvey(members, tick.totalDelivered() + tick.totalLost(), wanted,
                tick.totalLost(), this.cablesOfParts.get(part), this.narrowestOfParts.get(part)));
    }

    /** Moves the tick's energy through every part of the grid of {@code level}. */
    @Override
    public void tick(final ServerLevel level) {
        final Grid grid = CoreGrids.of(level, this.kind);
        if (grid.size() == 0) {
            this.parts.clear();
            this.portsOfParts.clear();
            this.nodesOfParts.clear();
            this.nodeObjectsOfParts.clear();
            this.cablesOfParts.clear();
            this.narrowestOfParts.clear();
            this.partOfWire.clear();
            this.typeOfWire.clear();
            this.lastTick = List.of();
            return;
        }
        SECTION.run(() -> move(level, grid));
    }

    /* The parts worked out again when the grid changed, and the tick's energy shared out through each. */
    private void move(final ServerLevel level, final Grid grid) {
        if (grid.version() != this.builtVersion || this.taps != this.builtTaps) {
            build(level, grid);
            this.builtVersion = grid.version();
            this.builtTaps = this.taps;
        }
        final long now = level.getGameTime();
        this.watchedUntil.values().removeIf(until -> until < now);
        final Set<Long> watched = this.watchedUntil.isEmpty() ? Set.of() : Set.copyOf(this.watchedUntil.keySet());
        final List<EnergyDistributionResult> results = new ArrayList<>(this.parts.size());
        for (int i = 0; i < this.parts.size(); i++) {
            final EnergyDistributionResult result = this.parts.get(i).tickDistribute(watched);
            results.add(result);
            if (result.totalSupply() > 0) {
                for (final PortNode port : this.portsOfParts.get(i)) {
                    port.meetIfWrong(level.getGameTime());
                }
            }
        }
        this.lastTick = results;
    }

    /*
     * Each wire of a part is a cable of its network; each block a wire plugs into is a node of it, numbered below zero
     * so it never meets a wire's number.
     */
    private void build(final ServerLevel level, final Grid grid) {
        this.parts.clear();
        this.portsOfParts.clear();
        this.nodesOfParts.clear();
        this.nodeObjectsOfParts.clear();
        this.cablesOfParts.clear();
        this.narrowestOfParts.clear();
        this.partOfWire.clear();
        this.typeOfWire.clear();
        final int classLoss = this.energy.lossPerBlock(this.lineClass);
        final GridPlaces places = CoreGrids.places(level);
        for (final CableParts.Part part : CableParts.of(level, grid)) {
            final EnergyNetwork network = new EnergyNetwork();
            final List<PortNode> ports = new ArrayList<>();
            final NarrowestWire narrowest = new NarrowestWire();
            for (final CableParts.WireAt wire : part.wires()) {
                final long carries = wire.runTooLong() ? 0L : wire.type().throughput();
                // A hung wire loses as many blocks' worth as it is long; the insulator it hangs from loses nothing.
                final long lost = (long) EnergyLoss.along(wire.type().loss(), classLoss) * wire.blocks();
                network.addCable(wire.number(), new WireCable(carries, (int) Math.min(EnergyLoss.WHOLE, lost)));
                this.partOfWire.put(wire.number(), this.parts.size());
                this.typeOfWire.put(wire.number(), wire.type());
                narrowest.consider(places.place(wire.number()), wire);
            }
            for (final CableParts.WireAt wire : part.wires()) {
                for (final long next : grid.neighbours(wire.number())) {
                    if (next > wire.number() && network.contains(next)) {
                        network.connect(wire.number(), next);
                    }
                }
            }
            // One node for a block, whichever faces it is met on: two would each offer what it holds once.
            final Map<Long, Set<Direction>> met = new LinkedHashMap<>();
            for (final CableParts.Plug plug : part.plugs()) {
                met.computeIfAbsent(plug.at().asLong(), key -> new LinkedHashSet<>()).add(plug.face());
            }
            final Map<Long, Long> machines = new HashMap<>();
            final Map<Long, Asked> objects = new HashMap<>();
            for (final Map.Entry<Long, Set<Direction>> block : met.entrySet()) {
                final long node = -(machines.size() + 1L);
                machines.put(block.getKey(), node);
                final Asked made = new Asked(node(level, BlockPos.of(block.getKey()), block.getValue(), ports));
                network.addNode(node, made);
                objects.put(node, made);
            }
            for (final CableParts.Plug plug : part.plugs()) {
                network.connect(plug.wire(), machines.get(plug.at().asLong()));
            }
            this.parts.add(network);
            this.portsOfParts.add(ports);
            this.nodesOfParts.add(machines);
            this.nodeObjectsOfParts.add(objects);
            this.cablesOfParts.add(part.wires().size());
            this.narrowestOfParts.add(narrowest.found());
        }
    }

    /*
     * The block at {@code at}, which wires of a part plug into on {@code faces}, as a node: FE through the game's
     * capability, a mod's energy through its port.
     */
    private IEnergyNode node(final ServerLevel level, final BlockPos at, final Set<Direction> faces,
                             final List<PortNode> ports) {
        final List<BlockCapabilityCache<IEnergyStorage, @Nullable Direction>> fe = new ArrayList<>(faces.size());
        final List<BlockCapabilityCache<IEnergyPort, @Nullable Direction>> own = new ArrayList<>(faces.size());
        for (final Direction face : faces) {
            fe.add(BlockCapabilityCache.create(Capabilities.EnergyStorage.BLOCK, level, at, face));
            own.add(BlockCapabilityCache.create(EnergyPorts.PORT, level, at, face));
        }
        if (this.energy == Energies.FE) {
            return new MachineNode(fe);
        }
        final PortNode port = new PortNode(own, fe, this.energy, this.lineClass);
        ports.add(port);
        return port;
    }

    /* What the first of the faces {@code faces} read that answers at all gives; null when every one is closed. */
    private static <T> @Nullable T firstOpen(final List<BlockCapabilityCache<T, @Nullable Direction>> faces) {
        for (final BlockCapabilityCache<T, @Nullable Direction> face : faces) {
            final T found = face.getCapability();
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    /**
     * What a block took in and gave out in a tick through one part of a grid.
     *
     * @param in  what it took in
     * @param out what it gave out
     */
    public record Flow(long in, long out) {
    }

    /* A wire as a cable of its part: what it carries and what it loses. */
    private record WireCable(long maxThroughput, int loss) implements IEnergyCable {
    }

    /* A block's node as its part shares the energy, keeping what it asked for in the last tick, for an instrument. */
    private static final class Asked implements IEnergyNode {

        private final IEnergyNode node;
        private long asked;

        private Asked(final IEnergyNode node) {
            this.node = node;
        }

        @Override
        public EnergyNodeRole role() {
            return this.node.role();
        }

        @Override
        public long supply() {
            return this.node.supply();
        }

        @Override
        public long demand() {
            this.asked = this.node.demand();
            return this.asked;
        }

        @Override
        public void onSupplied(final long amount) {
            this.node.onSupplied(amount);
        }

        @Override
        public void onConsumed(final long amount) {
            this.node.onConsumed(amount);
        }

        /* What it asked for when its part last shared the energy. */
        private long asked() {
            return this.asked;
        }
    }

    /*
     * A machine wires plug into, seen through the game's energy capability on the faces they meet: it gives through
     * the first that gives and takes through the first that takes, so a face its player closed shuts no other.
     */
    private record MachineNode(List<BlockCapabilityCache<IEnergyStorage, @Nullable Direction>> faces)
            implements IEnergyNode {

        @Override
        public EnergyNodeRole role() {
            if (giving() == null) {
                return EnergyNodeRole.CONSUMER;
            }
            return taking() == null ? EnergyNodeRole.GENERATOR : EnergyNodeRole.STORAGE;
        }

        @Override
        public long supply() {
            final IEnergyStorage storage = giving();
            return storage == null ? 0L : Math.max(0, storage.extractEnergy(Integer.MAX_VALUE, true));
        }

        @Override
        public long demand() {
            final IEnergyStorage storage = taking();
            return storage == null ? 0L : Math.max(0, storage.receiveEnergy(Integer.MAX_VALUE, true));
        }

        @Override
        public void onSupplied(final long amount) {
            final IEnergyStorage storage = giving();
            long left = amount;
            while (storage != null && left > 0) {
                final int given = storage.extractEnergy((int) Math.min(Integer.MAX_VALUE, left), false);
                if (given <= 0) {
                    return;
                }
                left -= given;
            }
        }

        @Override
        public void onConsumed(final long amount) {
            final IEnergyStorage storage = taking();
            long left = amount;
            while (storage != null && left > 0) {
                final int taken = storage.receiveEnergy((int) Math.min(Integer.MAX_VALUE, left), false);
                if (taken <= 0) {
                    return;
                }
                left -= taken;
            }
        }

        private @Nullable IEnergyStorage giving() {
            for (final BlockCapabilityCache<IEnergyStorage, @Nullable Direction> face : this.faces) {
                final IEnergyStorage storage = face.getCapability();
                if (storage != null && storage.canExtract()) {
                    return storage;
                }
            }
            return null;
        }

        private @Nullable IEnergyStorage taking() {
            for (final BlockCapabilityCache<IEnergyStorage, @Nullable Direction> face : this.faces) {
                final IEnergyStorage storage = face.getCapability();
                if (storage != null && storage.canReceive()) {
                    return storage;
                }
            }
            return null;
        }
    }

    /*
     * A block's port of a mod's energy, seen on the first open face of those the wires meet. A port of another class
     * than the line's takes and gives nothing on it, unless the energy's rule lets it, and is told what befalls it
     * while the line is live.
     */
    private static final class PortNode implements IEnergyNode {

        private final List<BlockCapabilityCache<IEnergyPort, @Nullable Direction>> faces;
        private final List<BlockCapabilityCache<IEnergyStorage, @Nullable Direction>> fe;
        private final Energy energy;
        private final EnergyClass lineClass;
        /* Of what a block at its worth in FE was to give and take, the part of an FE not moved yet. */
        private long owedOut;
        private long owedIn;

        private PortNode(final List<BlockCapabilityCache<IEnergyPort, @Nullable Direction>> faces,
                         final List<BlockCapabilityCache<IEnergyStorage, @Nullable Direction>> fe,
                         final Energy energy, final EnergyClass lineClass) {
            this.faces = faces;
            this.fe = fe;
            this.energy = energy;
            this.lineClass = lineClass;
        }

        @Override
        public EnergyNodeRole role() {
            final IEnergyPort port = working();
            if (port == null) {
                return EnergyNodeRole.CONSUMER;
            }
            if (port.canExtract() && port.canReceive()) {
                return EnergyNodeRole.STORAGE;
            }
            return port.canExtract() ? EnergyNodeRole.GENERATOR : EnergyNodeRole.CONSUMER;
        }

        @Override
        public long supply() {
            final IEnergyPort port = working();
            return port == null || !port.canExtract() ? 0L : Math.max(0L, port.extract(Long.MAX_VALUE, true));
        }

        @Override
        public long demand() {
            final IEnergyPort port = working();
            return port == null || !port.canReceive() ? 0L : Math.max(0L, port.receive(Long.MAX_VALUE, true));
        }

        @Override
        public void onSupplied(final long amount) {
            final IEnergyPort port = working();
            if (port == null || amount <= 0) {
                return;
            }
            if (!bridged()) {
                port.extract(amount, false);
                return;
            }
            // A block at its worth in FE moves whole FE: the part of one its share leaves is moved with the next.
            this.owedOut = this.owedOut + amount - port.extract(this.owedOut + amount, false);
            this.owedOut = Math.max(0L, Math.min(this.owedOut, this.energy.fromFe(1)));
        }

        @Override
        public void onConsumed(final long amount) {
            final IEnergyPort port = working();
            if (port == null || amount <= 0) {
                return;
            }
            if (!bridged()) {
                port.receive(amount, false);
                return;
            }
            this.owedIn = this.owedIn + amount - port.receive(this.owedIn + amount, false);
            this.owedIn = Math.max(0L, Math.min(this.owedIn, this.energy.fromFe(1)));
        }

        /* Whether the block is reached through the game's energy, at its worth in FE, having no port of its own. */
        private boolean bridged() {
            return firstOpen(this.faces) == null;
        }

        /* A lightning surge reaches the port: it burns, unless its fuse blows first. */
        private void surge(final long gameTime) {
            final IEnergyPort port = firstOpen(this.faces);
            if (port != null && port.energy() == this.energy) {
                port.meetWrongClass(WrongClass.BURNS, this.lineClass, gameTime);
            }
        }

        /* Tells the port what befalls it, when it is of another class than the live line. */
        private void meetIfWrong(final long gameTime) {
            final IEnergyPort port = firstOpen(this.faces);
            if (port != null && port.energy() == this.energy && port.portClass() != this.lineClass) {
                final WrongClass what = this.energy.meeting(port.portClass(), this.lineClass);
                if (what != WrongClass.NONE) {
                    port.meetWrongClass(what, this.lineClass, gameTime);
                }
            }
        }

        /*
         * The port, when it is of this energy and works on this line: of its class, or let by the rule; or, while the
         * energy takes FE, a block with only the game's energy capability, at its worth in FE.
         */
        private @Nullable IEnergyPort working() {
            final IEnergyPort port = firstOpen(this.faces);
            if (port == null) {
                final IEnergyStorage storage = this.energy.acceptsFe() ? firstOpen(this.fe) : null;
                return storage == null ? null : FeBridge.port(storage, this.energy, this.lineClass);
            }
            if (port.energy() != this.energy) {
                return null;
            }
            return port.portClass() == this.lineClass
                    || this.energy.meeting(port.portClass(), this.lineClass).works() ? port : null;
        }
    }
}
