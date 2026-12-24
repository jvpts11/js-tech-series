/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.RepeaterBlock;
import dev.jstech.computers.block.part.CraftingInterfacePart;
import dev.jstech.computers.block.part.CraftingRouterPart;
import dev.jstech.computers.block.part.ReceivingBusPart;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.storage.ExternalDataPort;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.CableType;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.multiblock.FormedPartBlockEntity;
import dev.jstech.core.multiblock.MultiblockPartBlockEntity;
import dev.jstech.core.multipart.IFacePart;
import dev.jstech.core.util.Loaded;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A crafting network as it stands: the crafting cable that runs from the Crafting Computers to the machines, and the
 * parts on it. Its Crafting Interfaces, in the order the cable reaches them from the computers, each with what it
 * feeds (a machine it sits against, or the routers on a cable of its own); its Crafting Receiving Buses, each tied
 * to the interfaces whose machine it takes the outputs of; and the routers that sit on it rather than on an
 * interface's own cable, which nothing uses. The cable is followed only where its wire really runs: a part on a face
 * cuts it there, and a colour keeps two runs apart, which is how an interface's own cable stays off this one.
 *
 * <p>The computers on it drive its interfaces in that order, as many as their cards drive between them; the rest wait,
 * driven by none, until another card goes in.
 */
public final class CraftingFloor {

    private final ServerLevel level;
    private final Set<BlockPos> cables;
    private final List<BlockPos> computers;
    private final boolean cut;
    /* Whether all of its cable could be followed: not cut, and no wire running into a part that is not loaded. */
    private final boolean whole;
    private final List<Site> interfaces = new ArrayList<>();
    private final List<Site> receivers = new ArrayList<>();
    private final List<Site> looseRouters = new ArrayList<>();
    private final Map<Site, Reach> reaches = new HashMap<>();
    private final Map<Site, BlockPos> drivenBy = new HashMap<>();
    /*
     * Each bus's interfaces and each block's machine, as first worked out: the Mainframe asks for them every tick its
     * jobs run, and a network is read again often enough (and at once when a part changes) for them to stand.
     */
    private final Map<Site, List<Site>> ties = new HashMap<>();
    private final Map<BlockPos, BlockPos> machines = new HashMap<>();

    /** The most cable blocks one crafting network is followed through, so a huge or looping run stays bounded. */
    public static final int MOST_BLOCKS = 1024;
    /** The most cable blocks an interface's own cable is followed through. */
    public static final int MOST_OWN_BLOCKS = 128;

    private CraftingFloor(final ServerLevel level, final Set<BlockPos> cables, final List<BlockPos> computers,
                          final boolean cut, final boolean whole) {
        this.level = level;
        this.cables = cables;
        this.computers = computers;
        this.cut = cut;
        this.whole = whole;
    }

    /** The crafting network the crafting cable beside {@code device} (a Crafting Computer) belongs to. */
    public static CraftingFloor around(final ServerLevel level, final BlockPos device) {
        return scan(level, cablesBeside(level, List.of(device)));
    }

    /** The crafting network the crafting cable at {@code cable} belongs to. */
    public static CraftingFloor through(final ServerLevel level, final BlockPos cable) {
        return scan(level, holdsCrafting(level, cable) ? List.of(cable) : List.of());
    }

    /** Every cable block of the network. */
    public Set<BlockPos> cables() {
        return cables;
    }

    /** The Crafting Computers touching the network, by position. */
    public List<BlockPos> computers() {
        return computers;
    }

    /**
     * Whether the cable runs on past the {@link #MOST_BLOCKS} it is followed through, so whatever stands beyond is out
     * of every computer's reach: what the Crafting Manager warns of, since those machines drop out without a word.
     */
    public boolean cut() {
        return cut;
    }

    /** Every Crafting Interface on the network, in the order the cable reaches them. */
    public List<Site> interfaces() {
        return interfaces;
    }

    /** Every Crafting Receiving Bus on the network. */
    public List<Site> receivers() {
        return receivers;
    }

    /** The routers on the network itself rather than on an interface's own cable: nothing uses them. */
    public List<Site> looseRouters() {
        return looseRouters;
    }

    /** What the interface at {@code site} feeds. */
    public Reach reach(final Site site) {
        return reaches.getOrDefault(site, Reach.NONE);
    }

    /** The Crafting Computer that drives the interface at {@code site}, or null when none does. */
    @Nullable
    public BlockPos drivenBy(final Site site) {
        return drivenBy.get(site);
    }

    /** The interfaces a computer drives, in the order they are driven. */
    public List<Site> driven() {
        final List<Site> out = new ArrayList<>();
        for (final Site site : interfaces) {
            if (drivenBy.containsKey(site)) {
                out.add(site);
            }
        }
        return out;
    }

    /**
     * The interface on the network with {@code id}, or null: of the ones a copied crafting line shares an id with, the
     * nearest to {@code near}, the part of the same line that asks.
     */
    @Nullable
    public Site interfaceById(final UUID id, final Site near) {
        Site found = null;
        for (final Site site : interfaces) {
            final CraftingInterfacePart part = site.part(level, CraftingInterfacePart.class);
            if (part != null && part.id().equals(id)
                    && (found == null || site.cable().distSqr(near.cable()) < found.cable().distSqr(near.cable()))) {
                found = site;
            }
        }
        return found;
    }

    /**
     * The interfaces the Receiving Bus at {@code site} credits: those it was tied to by hand, or, tied by none, those
     * that feed the machine it faces, which for a formed machine is any of its blocks: the bus on its outlet, the
     * interface or the routers on its inlets.
     */
    public List<Site> tiedTo(final Site site) {
        final List<Site> known = ties.get(site);
        if (known != null) {
            return known;
        }
        final List<Site> found = List.copyOf(readTies(site));
        ties.put(site, found);
        return found;
    }

    /**
     * The interfaces the Receiving Bus at {@code site} is tied to by hand, by id, without those taken down since: with
     * all of the cable there to read, one that is not on it is gone, and one put in its place is another. A bus none
     * of whose ties is left is tied by none, so it ties itself again to those of the machine it faces.
     */
    public List<UUID> handTies(final Site site) {
        final ReceivingBusPart bus = site.part(level, ReceivingBusPart.class);
        if (bus == null) {
            return List.of();
        }
        return whole ? bus.tiedByHand().stream().filter(id -> interfaceById(id, site) != null).toList()
                : bus.tiedByHand();
    }

    /** The Receiving Buses that credit the interface at {@code site}. */
    public List<Site> receiversOf(final Site site) {
        final List<Site> out = new ArrayList<>();
        for (final Site bus : receivers) {
            if (tiedTo(bus).contains(site)) {
                out.add(bus);
            }
        }
        return out;
    }

    /**
     * Whether the blocks at {@code a} and {@code b} are one machine: the same block, or two blocks of one formed
     * machine, such as its item inlet and its item outlet.
     */
    public boolean sameMachine(@Nullable final BlockPos a, @Nullable final BlockPos b) {
        return a != null && b != null && machineOf(a).equals(machineOf(b));
    }

    /**
     * The machine the part at {@code site} reaches: a formed machine's terminal, whichever of its ports the part faces,
     * or the block itself; null when it reaches none.
     */
    @Nullable
    public BlockPos machineFed(final Site site) {
        final BlockPos faced = reach(site).machine();
        return faced == null ? null : machineOf(faced);
    }

    /*
     * Follows the crafting wire from {@code starts}, gathering the cable blocks, the computers and the parts. Every
     * computer on one cable has to see its interfaces in one order, or each drives a share of them counted from its
     * own side of the cable and two computers disagree about whose each one is: so once the computers are known, the
     * cable is followed again from all of them at once, in the order of their places, and its order is that one.
     */
    private static CraftingFloor scan(final ServerLevel level, final List<BlockPos> starts) {
        final Followed found = follow(level, starts);
        final List<BlockPos> computers = new ArrayList<>(found.computers());
        computers.sort(Comparator.comparingLong(BlockPos::asLong));
        final Followed ordered = computers.isEmpty() ? found : follow(level, cablesBeside(level, computers));
        final CraftingFloor floor = new CraftingFloor(level, ordered.cables(), computers, ordered.cut(),
                ordered.whole());
        floor.gatherParts();
        floor.drive();
        return floor;
    }

    /*
     * The crafting cable from {@code starts} out, in the order it is reached, and the computers beside it. A Repeater
     * the wire runs into carries it on to every cable whose crafting wire meets it on another face, as it carries the
     * data lines: the cable goes on after it as one network.
     */
    private static Followed follow(final ServerLevel level, final List<BlockPos> starts) {
        final CableType crafting = ComputingModule.CRAFTING_CABLE.get();
        final Set<BlockPos> visited = new LinkedHashSet<>();
        final Deque<BlockPos> queue = new ArrayDeque<>();
        for (final BlockPos start : starts) {
            if (visited.add(start)) {
                queue.add(start);
            }
        }
        final Set<BlockPos> computers = new LinkedHashSet<>();
        boolean unread = false;
        while (!queue.isEmpty() && visited.size() <= MOST_BLOCKS) {
            final BlockPos current = queue.poll();
            final CableBlockEntity cable = Cables.at(level, current);
            if (cable == null) {
                for (final Direction d : Direction.values()) {
                    final BlockPos next = current.relative(d);
                    if (!level.isLoaded(next)) {
                        unread = true;
                        continue;
                    }
                    final CableBlockEntity beyond = Cables.at(level, next);
                    if (beyond != null && beyond.crosses(crafting, d.getOpposite()) && visited.add(next)) {
                        queue.add(next);
                    }
                }
                continue;
            }
            for (final Direction d : Direction.values()) {
                final BlockPos next = current.relative(d);
                unread |= cable.crosses(crafting, d) && !level.isLoaded(next);
                if (cable.crosses(crafting, d) && (holdsCrafting(level, next) || repeats(level, next))
                        && visited.add(next)) {
                    queue.add(next);
                }
                if (!cable.hasPart(d) && level.isLoaded(next)
                        && Loaded.blockEntity(level, next) instanceof CraftingComputerBlockEntity) {
                    computers.add(next);
                }
            }
        }
        return new Followed(visited, computers, !queue.isEmpty(), queue.isEmpty() && !unread);
    }

    /* The crafting cable blocks beside each of {@code devices}, in their order and then the game's order of faces. */
    private static List<BlockPos> cablesBeside(final ServerLevel level, final List<BlockPos> devices) {
        final List<BlockPos> out = new ArrayList<>();
        for (final BlockPos device : devices) {
            for (final Direction d : Direction.values()) {
                final BlockPos next = device.relative(d);
                if (holdsCrafting(level, next) && !out.contains(next)) {
                    out.add(next);
                }
            }
        }
        return out;
    }

    /* Whether the block at {@code pos} is a Repeater, which the crafting wire runs through when it takes it. */
    private static boolean repeats(final ServerLevel level, final BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof RepeaterBlock;
    }

    /*
     * The cable blocks followed, in the order reached (a Repeater passed through among them), the computers, whether
     * the cable ran on past the most blocks followed, and whether all of it was there to follow.
     */
    private record Followed(Set<BlockPos> cables, Set<BlockPos> computers, boolean cut, boolean whole) {
    }

    private void gatherParts() {
        final Set<Site> onOwnCables = new LinkedHashSet<>();
        for (final BlockPos pos : cables) {
            final CableBlockEntity cable = Cables.at(level, pos);
            if (cable == null) {
                continue;
            }
            for (final Direction d : Direction.values()) {
                final IFacePart part = cable.getPart(d);
                final Site site = new Site(pos, d);
                if (part instanceof CraftingInterfacePart) {
                    interfaces.add(site);
                } else if (part instanceof ReceivingBusPart) {
                    receivers.add(site);
                } else if (part instanceof CraftingRouterPart) {
                    looseRouters.add(site);
                }
            }
        }
        for (final Site site : interfaces) {
            final Reach reach = reachOf(site);
            reaches.put(site, reach);
            onOwnCables.addAll(reach.routers());
        }
        looseRouters.removeAll(onOwnCables);
    }

    /* The computers drive the interfaces in order, each as many as its cards drive. */
    private void drive() {
        int at = 0;
        for (final BlockPos pos : computers) {
            if (!(Loaded.blockEntity(level, pos) instanceof CraftingComputerBlockEntity computer)) {
                continue;
            }
            final int budget = computer.interfaceBudget();
            for (int i = 0; i < budget && at < interfaces.size(); i++) {
                drivenBy.put(interfaces.get(at++), pos);
            }
        }
    }

    /* What one interface feeds: the machine it sits against, or the routers on its own cable and their machine. */
    private Reach reachOf(final Site site) {
        final BlockPos faced = site.faced();
        if (!holdsCrafting(level, faced)) {
            final ExternalDataPort port = ExternalDataPort.at(level, faced, site.face().getOpposite());
            return port.isEmpty() ? Reach.NONE : new Reach(Mode.DIRECT, faced, List.of(), null, false, false);
        }
        final CableType crafting = ComputingModule.CRAFTING_CABLE.get();
        final Set<BlockPos> own = new LinkedHashSet<>();
        final Deque<BlockPos> queue = new ArrayDeque<>();
        own.add(faced);
        queue.add(faced);
        BlockPos reachesAt = null;
        while (!queue.isEmpty() && own.size() <= MOST_OWN_BLOCKS) {
            final BlockPos current = queue.poll();
            if (reachesAt == null && cables.contains(current)) {
                reachesAt = current;
            }
            final CableBlockEntity cable = Cables.at(level, current);
            if (cable == null) {
                continue;
            }
            for (final Direction d : Direction.values()) {
                final BlockPos next = current.relative(d);
                if (cable.crosses(crafting, d) && holdsCrafting(level, next) && own.add(next)) {
                    queue.add(next);
                }
            }
        }
        final List<Site> routers = new ArrayList<>();
        boolean shared = false;
        for (final BlockPos pos : own) {
            final CableBlockEntity cable = Cables.at(level, pos);
            if (cable == null || cables.contains(pos)) {
                continue;
            }
            for (final Direction d : Direction.values()) {
                final IFacePart part = cable.getPart(d);
                if (part instanceof CraftingRouterPart) {
                    routers.add(new Site(pos, d));
                } else if (part instanceof CraftingInterfacePart) {
                    shared = true;
                }
            }
        }
        BlockPos machine = null;
        boolean several = false;
        for (final Site router : routers) {
            final BlockPos target = router.faced();
            if (machine == null) {
                machine = target;
            } else if (!sameMachine(machine, target)) {
                several = true;
            }
        }
        return new Reach(Mode.CABLE, machine, List.copyOf(routers), reachesAt, shared, several);
    }

    /* The interfaces the bus at {@code site} credits, read from the world (see tiedTo). */
    private List<Site> readTies(final Site site) {
        final ReceivingBusPart bus = site.part(level, ReceivingBusPart.class);
        if (bus == null) {
            return List.of();
        }
        final List<Site> out = new ArrayList<>();
        final List<UUID> byHand = handTies(site);
        if (!byHand.isEmpty()) {
            for (final UUID id : byHand) {
                final Site tied = interfaceById(id, site);
                if (tied != null) {
                    out.add(tied);
                }
            }
            return out;
        }
        final BlockPos faced = site.faced();
        for (final Site candidate : interfaces) {
            if (sameMachine(faced, reach(candidate).machine())) {
                out.add(candidate);
            }
        }
        return out;
    }

    /*
     * The machine the block at {@code pos} is part of: a formed multiblock's terminal for any of its blocks (each port
     * keeps the terminal it belongs to), or the block itself. Read from the world once for this network.
     */
    private BlockPos machineOf(final BlockPos pos) {
        final BlockPos known = machines.get(pos);
        if (known != null) {
            return known;
        }
        final BlockEntity entity = Loaded.blockEntity(level, pos);
        final BlockPos terminal = entity instanceof MultiblockPartBlockEntity part ? part.terminalPos()
                : entity instanceof FormedPartBlockEntity formed ? formed.terminal() : null;
        final BlockPos machine = terminal != null ? terminal : pos.immutable();
        machines.put(pos.immutable(), machine);
        return machine;
    }

    private static boolean holdsCrafting(final ServerLevel level, final BlockPos pos) {
        return level.isLoaded(pos) && Cables.holds(level, pos, ComputingModule.CRAFTING_CABLE.get());
    }

    /** A part's place: the cable block it is on and the face it is on, which is the way it faces. */
    public record Site(BlockPos cable, Direction face) {

        /** The block the part faces. */
        public BlockPos faced() {
            return cable.relative(face);
        }

        /** The part there when it is of {@code kind}, else null. */
        @Nullable
        public <P extends IFacePart> P part(final ServerLevel level, final Class<P> kind) {
            final CableBlockEntity host = level.isLoaded(cable) ? Cables.at(level, cable) : null;
            final IFacePart part = host == null ? null : host.getPart(face);
            return kind.isInstance(part) ? kind.cast(part) : null;
        }
    }

    /** How an interface feeds its machine. */
    public enum Mode {
        /** It faces nothing it can feed. */
        NONE,
        /** It sits against its machine and feeds it there. */
        DIRECT,
        /** A crafting cable of its own leaves it, with routers on it that feed the machine's faces. */
        CABLE
    }

    /**
     * What an interface feeds.
     *
     * @param mode          how
     * @param machine       the machine, or null when it feeds none
     * @param routers       the routers on its own cable
     * @param reachesAt     where its own cable runs into the crafting network, or null when it is kept apart
     * @param sharedCable   whether another interface sits on its own cable too
     * @param severalMachines whether its routers face more than one machine
     */
    public record Reach(Mode mode, @Nullable BlockPos machine, List<Site> routers, @Nullable BlockPos reachesAt,
                        boolean sharedCable, boolean severalMachines) {

        public static final Reach NONE = new Reach(Mode.NONE, null, List.of(), null, false, false);
    }
}
