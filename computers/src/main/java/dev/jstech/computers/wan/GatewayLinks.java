/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.block.WanGatewayStructure;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.engine.EngineRole;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.hardware.WanCardSpec;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.FailoverRole;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.persistence.Identity;
import dev.jstech.core.persistence.IdentityLedger;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import org.jetbrains.annotations.Nullable;

/**
 * What a WAN Gateway Computer's ports are doing, worked out once a tick (computers/docs/design/network.md).
 *
 * <p>A port's line is up while both gateways run BorderLink, both ports are on and both cards take the line laid
 * between them, and the run is no longer than the line reaches. A line that is up extends one network over the other
 * place when only one of the two places has a Mainframe of its own, and federates the two networks when both have one;
 * which, each gateway reads off its own place alone, never across a long-distance line, so the answer does not change
 * with the link it decides. A Mainframe switched off, or fallen with another standing by for it, still has its
 * network: the line goes on federating the two, and the other place's rights stay what its owner set.
 *
 * <p>Extending, each gateway joins its own place's cables to the line on the grid, so the two places are one network.
 * Federating, each publishes its side of the link for the world's federations, and the two stay two.
 */
@TextHolder
public final class GatewayLinks {

    private final WanGatewayBlockEntity gateway;
    private final Port[] ports = new Port[WanGatewayStructure.PORTS];
    /* The grid the links were last found on, and the docks of interfaces they were found across. */
    private long linksVersion = Long.MIN_VALUE;
    private long docksVersion = Long.MIN_VALUE;
    /* The Mainframes of this gateway's own place, and the grid they were read off. */
    private List<BlockPos> mainframesHere = List.of();
    private long mainframesVersion = Long.MIN_VALUE;
    /* Whether a Mainframe of this place runs its network, or is about to take it over from one that fell. */
    private boolean ownerHere;
    /* Whether the one that runs it is its owner proper, neither on standby nor a Subframe. */
    private boolean ownerRuns;
    /* The network a Mainframe of this place has, running it or switched off; null for a place with none of its own. */
    @Nullable
    private NetworkUuid ownNetwork;
    /* Ticks in a row nobody has run this place's network while one in line to take it over stands here. */
    private int handingOverFor;
    private boolean bridged;
    /* The gateway's own cables as the last tick found them: what letting go undoes, with no look at the world. */
    private Set<Long> local = Set.of();

    /** How long the far end may stay silent, or the mode read otherwise, before an up line changes: two seconds. */
    private static final int GRACE_TICKS = 40;
    /*
     * How long a place whose Mainframe fell keeps its network while another stands in line for it, in ticks: longer
     * than a standby or a Subframe waits before it takes a network over, which is three seconds.
     */
    private static final int HANDOVER_TICKS = 100;
    private static final TextKey LINE_UP = TextKey.of("jsc.event_log.wan_line_up", "Port %s: line up to %s, %s");
    private static final TextKey LINE_DOWN = TextKey.of("jsc.event_log.wan_line_down", "Port %s: line down");
    private static final TextKey KEEPS_FALLING = TextKey.of("jsc.event_log.wan_keeps_falling",
            "Port %s: the line fell %s times in a row and keeps coming back. Look at the energy at both its ends.");
    private static final TextKey EXTENSION = TextKey.of("jsc.wan.mode.extension", "Extension");
    private static final TextKey FEDERATION = TextKey.of("jsc.wan.mode.federation", "Federation");
    private static final TextKey ICI_OFF = TextKey.of("jsc.ici.off",
            "The port is off, or BorderLink is not running: it links nothing.");
    private static final TextKey ICI_NO_OWNER = TextKey.of("jsc.ici.no_owner",
            "A link between dimensions federates two networks: both places need a Mainframe of their own.");
    private static final TextKey ICI_DOWN = TextKey.of("jsc.event_log.ici_down", "Port %s: link down. %s");
    /* The line a link between dimensions passes as: the Exa's long-distance line, capped at the link's speed. */
    private static final DataLink INTERDIMENSIONAL = new DataLink(DataLine.LONG_DISTANCE, HardwareEra.EXA);
    /* A link between dimensions carries an item a tick, and a call across waits the link's lag. */
    private static final FederationEdge.Pace ICI_PACE = new FederationEdge.Pace(1, IciLinks.LAG_TICKS);
    /* How often, in ticks, a gateway with an interdimensional card writes where it stands, for far ones to dial. */
    private static final int STAND_EVERY = 20;

    public GatewayLinks(final WanGatewayBlockEntity gateway) {
        this.gateway = gateway;
        for (int i = 0; i < ports.length; i++) {
            ports[i] = new Port();
        }
    }

    /** What port {@code port}'s line does: {@link WanGatewayBlockEntity#LINE_NONE}, LINE_UP or LINE_DOWN. */
    public int state(final int port) {
        return ports[port - 1].state;
    }

    /** What port {@code port}'s line, when up, does between the two places. */
    public WanMode mode(final int port) {
        return ports[port - 1].mode;
    }

    /** What BorderLink shows of port {@code port}'s mode: the mode while up, and what it last did while down. */
    public WanMode shownMode(final int port) {
        final Port p = ports[port - 1];
        return p.state == WanGatewayBlockEntity.LINE_UP ? p.mode : p.lastMode;
    }

    /** The link plugged into port {@code port}, up or not, or null when none ends in another gateway. */
    @Nullable
    public WanLink link(final int port) {
        return ports[port - 1].link;
    }

    /**
     * What the gateway at the far end of port {@code port}'s line is called: the one there now, or the one last seen
     * there while its chunk is not loaded; empty when the line ends in no gateway.
     */
    public String farName(final int port) {
        return ports[port - 1].farName;
    }

    /** The network at the far end of port {@code port}'s line, when it federates one with this gateway's. */
    @Nullable
    public NetworkUuid farNetwork(final int port) {
        return ports[port - 1].farNetwork;
    }

    /**
     * Whether a Mainframe runs this gateway's own place's network, on this side of every long-distance line, or takes
     * it over within seconds of the fall of the one that did.
     */
    public boolean ownerHere() {
        return ownerHere;
    }

    /** The name of what a mode does, as BorderLink shows it. */
    public static TextKey modeName(final WanMode mode) {
        return mode == WanMode.FEDERATION ? FEDERATION : EXTENSION;
    }

    /**
     * Whether this gateway answers a line of {@code line} on port {@code port}: BorderLink runs, the port is on, and
     * the port's card takes that line.
     */
    public boolean answers(final int port, final DataLink line) {
        final List<WanCardSpec> cards = gateway.wanCards();
        return BorderLink.running(gateway) && gateway.portSettings(port).on() && port <= cards.size()
                && cards.get(port - 1).takes(line);
    }

    /** Works every port out for this tick, and joins, federates or lets go of what the lines say. */
    public void tick(final ServerLevel level) {
        final ConnectivityIndex index = NetworkSystem.get(level).connectivity();
        final long version = index.grid().version();
        local = Set.copyOf(gateway.networkCables(level));
        readPlace(level, index, version);
        final Direction facing = gateway.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        // A line across two docked interfaces joins and breaks with their dock, which changes no cable.
        final long docks = WanLinks.docks(level);
        if (version != linksVersion || docks != docksVersion) {
            for (int port = 1; port <= ports.length; port++) {
                ports[port - 1].link = WanLinks.find(level, gateway.getBlockPos(), facing, port);
            }
            linksVersion = version;
            docksVersion = docks;
        }
        // The cards are read once a tick: each read looks every one of them up again.
        final List<WanCardSpec> cards = gateway.wanCards();
        // A gateway with a link between dimensions is written down where it stands, for far gateways to dial.
        if (level.getGameTime() % STAND_EVERY == 0 && cards.stream().anyMatch(WanCardSpec::interdimensional)) {
            IciLinks.stand(level, gateway);
        }
        final Set<Long> extend = new HashSet<>();
        for (int port = 1; port <= ports.length; port++) {
            final Port p = ports[port - 1];
            final int before = p.state;
            final WanMode modeBefore = p.mode;
            settle(level, index, port, p, cards);
            if (p.state == WanGatewayBlockEntity.LINE_UP && p.mode == WanMode.EXTENSION) {
                extend.addAll(p.link.legs());
            }
            publish(level, port, p);
            tell(level, port, p, before, modeBefore);
        }
        bridge(level, index, local, extend);
    }

    /**
     * The gateway is gone, broken or unloaded with its chunk: it joins nothing and federates nothing any more. Nothing
     * here reads the world, which may be taking the chunk down: the cables let go of are the ones the last tick saw.
     */
    public void leave(final ServerLevel level) {
        final ConnectivityIndex index = NetworkSystem.get(level).connectivity();
        bridge(level, index, local, Set.of());
        for (int port = 1; port <= ports.length; port++) {
            endIci(level, port, ports[port - 1]);
            WanFederation.of(level).withdraw(gateway.getBlockPos().asLong(), port);
            ports[port - 1].clear(WanGatewayBlockEntity.LINE_NONE);
        }
    }

    /** Whether port {@code port}'s line ends on another network and a BorderLink without Federation keeps it down. */
    public boolean unfederated(final int port) {
        return ports[port - 1].unfederated;
    }

    /** What BorderLink says of port {@code port}'s link between dimensions: two lines, empty for a line card. */
    public List<Text> iciLines(final int port) {
        final Port p = ports[port - 1];
        return p.interdimensional ? List.of(p.first, p.second) : List.of();
    }

    /* Port {@code port}'s state and mode this tick, by the card in it: none, a link between dimensions, or a line's. */
    private void settle(final ServerLevel level, final ConnectivityIndex index, final int port, final Port p,
                        final List<WanCardSpec> cards) {
        if (port <= cards.size() && cards.get(port - 1).interdimensional()) {
            settleIci(level, port, p);
            return;
        }
        endIci(level, port, p);
        p.interdimensional = false;
        if (port > cards.size()) {
            p.clear(WanGatewayBlockEntity.LINE_NONE);
            return;
        }
        settleLine(level, index, port, p);
    }

    /* A line card's port this tick: up while both ends answer, held through the far end's moments of silence. */
    private void settleLine(final ServerLevel level, final ConnectivityIndex index, final int port, final Port p) {
        p.unfederated = false;
        final WanLink link = p.link;
        final WanGatewayBlockEntity far = link == null ? null
                : Loaded.blockEntity(level, link.far()) instanceof WanGatewayBlockEntity found ? found : null;
        if (link == null) {
            p.farName = "";
            p.lastMode = WanMode.NONE;
        } else if (far != null) {
            p.farName = far.displayName();
        }
        // A cable cut or this end switched off takes the line down at once: that is this side's own doing.
        if (link == null || !answers(port, link.line())) {
            p.clear(WanGatewayBlockEntity.LINE_DOWN);
            return;
        }
        /*
         * The far end not answering for a moment (its chunk between loads, its machine between two states) leaves an
         * up line as it was; only a far end silent for longer takes it down. Taken down on the first silent tick, a
         * line flickered down and up in the log for as long as the far place was busy.
         */
        if (far == null || link.tooLong(index) || !far.links().answers(link.farPort(), link.line())) {
            if (p.state != WanGatewayBlockEntity.LINE_UP || ++p.unansweredFor >= GRACE_TICKS) {
                p.clear(WanGatewayBlockEntity.LINE_DOWN);
            }
            return;
        }
        p.unansweredFor = 0;
        final WanMode now = twoNetworks(this, far.links()) ? WanMode.FEDERATION : WanMode.EXTENSION;
        // Two networks are joined only by a BorderLink with its Federation part at each end of the line.
        p.unfederated = now == WanMode.FEDERATION && !(BorderLink.federates(gateway) && BorderLink.federates(far));
        if (p.unfederated) {
            p.clear(WanGatewayBlockEntity.LINE_DOWN);
            return;
        }
        // The same for the mode: a Mainframe's moment between two states does not turn a federation into an extension.
        if (p.state == WanGatewayBlockEntity.LINE_UP && now != p.mode && ++p.otherModeFor < GRACE_TICKS) {
            return;
        }
        p.otherModeFor = 0;
        p.state = WanGatewayBlockEntity.LINE_UP;
        p.mode = now;
        p.lastMode = p.mode;
        p.farNetwork = p.mode == WanMode.FEDERATION ? far.networkUuid() : null;
    }

    /*
     * An interdimensional port this tick. Dialling, it reaches the far gateway it names, in another dimension; left
     * empty, it answers whoever dialled it. Either end of a link that is up draws its power.
     */
    private void settleIci(final ServerLevel level, final int port, final Port p) {
        p.interdimensional = true;
        if (!BorderLink.running(gateway) || !gateway.portSettings(port).on()) {
            endIci(level, port, p);
            down(p, WanGatewayBlockEntity.LINE_DOWN, ICI_OFF.text());
            return;
        }
        if (!BorderLink.federates(gateway)) {
            // A link between dimensions only ever joins two networks.
            endIci(level, port, p);
            down(p, WanGatewayBlockEntity.LINE_DOWN, PartSetup.leftOut(ProgramParts.BORDERLINK,
                    ProgramParts.FEDERATION));
            return;
        }
        final String target = gateway.iciTarget(port);
        if (target.isEmpty()) {
            p.dialled = "";
            p.reached = null;
            endIci(level, port, p);
            settleAnswering(level, port, p);
            return;
        }
        settleDialling(level, port, p, target);
    }

    /* An interdimensional port with no address set: up while a far gateway dials it, which keeps both sides. */
    private void settleAnswering(final ServerLevel level, final int port, final Port p) {
        final Optional<IciLinks.Dial> dial = IciLinks.dialOf(level, gateway, port);
        if (dial.isEmpty()) {
            down(p, WanGatewayBlockEntity.LINE_NO_LINK, IciLinks.resolve(level, gateway, port, "", null).first());
            return;
        }
        if (!ownerHere) {
            // Dialled, but a link between dimensions federates two networks, and this place has no Mainframe.
            down(p, WanGatewayBlockEntity.LINE_NO_LINK, ICI_NO_OWNER.text());
            return;
        }
        up(p, farLabel(level, dial.get().network(), dial.get().gateway()), dial.get().network());
        p.first = IciLinks.dialledLine(dial.get());
        p.second = IciLinks.figures(gateway);
        gateway.oweEnergy(IciLinks.JOULES_PER_TICK);
    }

    /* An interdimensional port dialling {@code target}: up while the far gateway answers and both own networks. */
    private void settleDialling(final ServerLevel level, final int port, final Port p, final String target) {
        final IciLinks.Outcome outcome = IciLinks.resolve(level, gateway, port, target,
                target.equals(p.dialled) ? p.reached : null);
        if (!outcome.linked()) {
            endIci(level, port, p);
            down(p, outcome.down() ? WanGatewayBlockEntity.LINE_DOWN : WanGatewayBlockEntity.LINE_NO_LINK,
                    outcome.first());
            p.second = outcome.second();
            return;
        }
        if (!ownerHere || !outcome.far().links().ownerHere()) {
            // A link between dimensions federates two networks: a place with no Mainframe of its own has none.
            endIci(level, port, p);
            down(p, WanGatewayBlockEntity.LINE_DOWN, ICI_NO_OWNER.text());
            return;
        }
        if (!BorderLink.federates(outcome.far())) {
            endIci(level, port, p);
            down(p, WanGatewayBlockEntity.LINE_DOWN, PartSetup.leftOut(ProgramParts.BORDERLINK,
                    ProgramParts.FEDERATION));
            return;
        }
        IciLinks.dialled(level, gateway, port, outcome.farLevel(), outcome.far(), outcome.farPort());
        // The far end is named by its network, which BorderLink keeps showing while the link is down.
        final NetworkUuid farNetwork = outcome.far().networkUuid();
        up(p, farLabel(level, farNetwork, outcome.far().displayName()), farNetwork);
        p.dialled = target;
        p.reached = farNetwork;
        p.first = outcome.first();
        p.second = outcome.second();
        p.dialler = true;
        p.farLevel = outcome.farLevel();
        p.farPos = outcome.far().getBlockPos().asLong();
        p.farPort = outcome.farPort();
        p.farSettings = outcome.far().portSettings(outcome.farPort());
        gateway.oweEnergy(IciLinks.JOULES_PER_TICK);
    }

    /* What the far end of a link between dimensions is shown as: its network's name, else what it is called. */
    private static String farLabel(final ServerLevel level, @Nullable final NetworkUuid network,
                                   final String otherwise) {
        return network == null ? otherwise : NetworkNames.of(level.getServer(), network).orElse(otherwise);
    }

    /* Port {@code p} taken to {@code state}, BorderLink's first line saying why and its second empty. */
    private static void down(final Port p, final int state, final Text why) {
        p.clear(state);
        p.first = why;
        p.second = Text.EMPTY;
    }

    /* Port {@code p} up, federating with {@code network} at the gateway called {@code name}. */
    private static void up(final Port p, final String name, @Nullable final NetworkUuid network) {
        p.state = WanGatewayBlockEntity.LINE_UP;
        p.mode = WanMode.FEDERATION;
        p.lastMode = WanMode.FEDERATION;
        p.farName = name;
        p.farNetwork = network;
        p.unansweredFor = 0;
        p.otherModeFor = 0;
    }

    /*
     * Both sides of a link between dimensions this gateway dials, said again in both dimensions' federations: the far
     * gateway says nothing of its own, so the two sides stand together and fall together.
     */
    private void publishIci(final ServerLevel level, final int port, final Port p) {
        final NetworkUuid here = gateway.networkUuid();
        if (!p.dialler || p.state != WanGatewayBlockEntity.LINE_UP || here == null || p.farNetwork == null
                || p.farLevel == null) {
            return;
        }
        final long capacity = Math.min(gateway.capacity(), WanCardSpec.INTERDIMENSIONAL_ITEMS_PER_TICK);
        final long mine = gateway.getBlockPos().asLong();
        final FederationEdge out = new FederationEdge(here, p.farNetwork, mine, port, p.farPos, p.farPort,
                INTERDIMENSIONAL, capacity, gateway.portSettings(port), ICI_PACE);
        final FederationEdge in = new FederationEdge(p.farNetwork, here, p.farPos, p.farPort, mine, port,
                INTERDIMENSIONAL, capacity, p.farSettings, ICI_PACE);
        // Each side is keyed by the world its gateway stands in: the far one may stand where one of this world does.
        for (final ServerLevel side : List.of(level, p.farLevel)) {
            WanFederation.of(side).publish(out, level.dimension(), side.getGameTime());
            WanFederation.of(side).publish(in, p.farLevel.dimension(), side.getGameTime());
        }
    }

    /* Takes down both sides of the link between dimensions this port dialled, if it dialled one. */
    private void endIci(final ServerLevel level, final int port, final Port p) {
        if (p.dialler && p.farLevel != null) {
            final long mine = gateway.getBlockPos().asLong();
            for (final ServerLevel side : List.of(level, p.farLevel)) {
                WanFederation.of(side).withdraw(level.dimension(), mine, port);
                WanFederation.of(side).withdraw(p.farLevel.dimension(), p.farPos, p.farPort);
            }
        }
        p.dialler = false;
        p.farLevel = null;
    }

    /* The side of a federation this port is, published while it stands and withdrawn when it does not. */
    private void publish(final ServerLevel level, final int port, final Port p) {
        if (p.interdimensional) {
            publishIci(level, port, p);
            return;
        }
        final WanFederation federation = WanFederation.of(level);
        final NetworkUuid here = gateway.networkUuid();
        if (p.mode != WanMode.FEDERATION || here == null || p.farNetwork == null || here.equals(p.farNetwork)) {
            federation.withdraw(gateway.getBlockPos().asLong(), port);
            return;
        }
        federation.publish(new FederationEdge(here, p.farNetwork, gateway.getBlockPos().asLong(), port,
                p.link.far().asLong(), p.link.farPort(), p.link.line(), gateway.capacity(),
                gateway.portSettings(port)), level.getGameTime());
    }

    /*
     * Writes a line's coming up and going down into the network's log, and credits a first federation. The gateway
     * keeps what the log last said of each port, so a line only asleep, one of its ends out of the world with its
     * chunk, goes on where it was without a word: the log would fill with every player who walks away and back. Nor
     * does one that keeps falling and coming back fill it ({@link LineFlaps}).
     */
    private void tell(final ServerLevel level, final int port, final Port p, final int before,
                      final WanMode modeBefore) {
        final boolean wasUp = before == WanGatewayBlockEntity.LINE_UP;
        if (p.state == WanGatewayBlockEntity.LINE_UP) {
            p.downFor = 0;
            if (!gateway.toldUp(port) || wasUp && modeBefore != p.mode) {
                if (p.flaps.changed(true, level.getGameTime()) == LineFlaps.Say.THE_CHANGE) {
                    tellItStands(level, port, p);
                }
                gateway.tellUp(port, true);
            }
            if (p.mode == WanMode.FEDERATION && (!wasUp || modeBefore != p.mode)) {
                JscEvents.awardOperator(gateway, JscEvents.WAN_JOINED);
            }
        } else if (gateway.toldUp(port) && !asleep(level, p) && (wasUp || ++p.downFor >= GRACE_TICKS)) {
            // One found down as the world comes back is given a moment: its far end may only be a tick behind.
            p.downFor = 0;
            switch (p.flaps.changed(false, level.getGameTime())) {
                case THE_CHANGE -> tellItStands(level, port, p);
                case KEEPS_FALLING -> gateway.log(level, EventLevel.WARN, KEEPS_FALLING.with(port, LineFlaps.MOST));
                case NOTHING -> { }
            }
            gateway.tellUp(port, false);
        }
        if (p.flaps.settled(level.getGameTime())) {
            tellItStands(level, port, p);
        }
    }

    /* Writes down how port {@code port}'s line stands: up to whom, or down. */
    private void tellItStands(final ServerLevel level, final int port, final Port p) {
        if (p.state == WanGatewayBlockEntity.LINE_UP) {
            gateway.log(level, EventLevel.INFO, LINE_UP.with(port, p.farName, modeName(p.mode)));
        } else {
            gateway.log(level, EventLevel.WARN, p.interdimensional ? ICI_DOWN.with(port, p.first)
                    : LINE_DOWN.with(port));
        }
    }

    /* Whether a line is only asleep: laid whole, the place at its far end out of the world with its chunk. */
    private static boolean asleep(final ServerLevel level, final Port p) {
        return !p.interdimensional && p.link != null && !Loaded.at(level, p.link.far());
    }

    /*
     * Joins this gateway's own cables to the lines it extends over, or lets go of them. A place the link extended a
     * network over keeps that network's id by position once let go of, as a part cut off does; it is cleared here when
     * the network's Mainframe is not in this place, so a Mainframe put here later makes a network of its own.
     */
    private void bridge(final ServerLevel level, final ConnectivityIndex index, final Set<Long> local,
                        final Set<Long> extend) {
        final long key = gateway.getBlockPos().asLong();
        if (!extend.isEmpty() && !local.isEmpty()) {
            final Set<Long> joined = new HashSet<>(local);
            joined.addAll(extend);
            index.bridge(key, joined);
            bridged = true;
            return;
        }
        if (!bridged) {
            return;
        }
        index.forgetBridge(key);
        bridged = false;
        final NetworkSystem system = NetworkSystem.get(level);
        final List<BlockPos> here = mainframesHere(level, index, local, index.grid().version());
        for (final long cable : local) {
            final NetworkUuid network = index.joinedNetwork(cable).orElse(null);
            final BlockPos owner = network == null ? null
                    : system.mainframePositionOf(network).map(BlockPos::of).orElse(null);
            if (network != null && (owner == null || !here.contains(owner))) {
                index.forgetNetworkOf(cable);
            }
        }
    }

    /*
     * Whether the places of two gateways a line joins have a network each: a Mainframe running as its owner in both,
     * or networks of two Mainframes, run by a standby that took one over or by nobody while its Mainframe is off. One
     * network at both ends, its standby in one place and its Mainframe in the other, is one.
     */
    private static boolean twoNetworks(final GatewayLinks here, final GatewayLinks there) {
        return here.ownerRuns && there.ownerRuns
                || here.ownNetwork != null && there.ownNetwork != null && !here.ownNetwork.equals(there.ownNetwork);
    }

    /*
     * Reads which network this gateway's own place has and whether anybody here runs it. A Mainframe off still has
     * its network, and one that is gone leaves it for as long as whoever is in line to take it over may need: read as
     * no network at all, the line would extend the other place's over this one, past every right its ports refuse.
     */
    private void readPlace(final ServerLevel level, final ConnectivityIndex index, final long version) {
        NetworkUuid running = null;
        boolean owner = false;
        boolean heir = false;
        for (final BlockPos at : mainframesHere(level, index, local, version)) {
            if (!(Loaded.blockEntity(level, at) instanceof MainframeBlockEntity mainframe) || !mainframe.isRunning()) {
                continue;
            }
            final boolean owns = !mainframe.failoverEnabled() && mainframe.engineRole() == EngineRole.ORCHESTRATOR;
            if (owns || mainframe.failoverRole() == FailoverRole.ACTIVE) {
                owner |= owns;
                final NetworkUuid on = mainframe.networkUuid();
                running = on == null ? mainframe.nativeNetworkUuid() : on;
            } else {
                heir = true;
            }
        }
        ownerRuns = owner;
        if (running != null) {
            ownerHere = true;
            handingOverFor = 0;
            ownNetwork = running;
            return;
        }
        ownerHere = heir && ownerHere && ++handingOverFor <= HANDOVER_TICKS;
        final NetworkUuid kept = networkOfOneOff(level, index);
        if (kept != null || !ownerHere) {
            ownNetwork = kept;
        }
    }

    /*
     * The network this place's cables still belong to while nobody here runs it, when the Mainframe it is stands on
     * these cables, switched off; null for cables with no network, or with one its Mainframe no longer reaches.
     */
    @Nullable
    private NetworkUuid networkOfOneOff(final ServerLevel level, final ConnectivityIndex index) {
        for (final long cable : local) {
            final NetworkUuid network = index.joinedNetwork(cable).orElse(null);
            if (network == null) {
                continue;
            }
            final IdentityLedger.Holder holder = IdentityLedger.get(level.getServer())
                    .holderOf(new Identity(MachineIdentities.NETWORK, network.value()));
            return holder != null && holder.block().dimension().equals(level.dimension())
                    && Loaded.blockEntity(level, holder.block().pos()) instanceof MainframeBlockEntity mainframe
                    && mainframe.networkCables(level).stream().anyMatch(at -> index.grid().connected(at, cable))
                    ? network : null;
        }
        return null;
    }

    /* The Mainframes of this gateway's own place, read off the grid again only when it has changed. */
    private List<BlockPos> mainframesHere(final ServerLevel level, final ConnectivityIndex index,
                                          final Set<Long> local, final long version) {
        if (version != mainframesVersion) {
            final List<BlockPos> found = new ArrayList<>();
            for (final long device : index.devicesThisSide(local)) {
                final BlockPos at = BlockPos.of(device);
                if (Loaded.blockEntity(level, at) instanceof MainframeBlockEntity) {
                    found.add(at);
                }
            }
            mainframesHere = List.copyOf(found);
            mainframesVersion = version;
        }
        return mainframesHere;
    }

    /* One port's line, as this tick left it. */
    private static final class Port {

        @Nullable
        private WanLink link;
        private int state = WanGatewayBlockEntity.LINE_NONE;
        private WanMode mode = WanMode.NONE;
        /* What the line last did while up, which BorderLink still shows while it is down. */
        private WanMode lastMode = WanMode.NONE;
        private String farName = "";
        @Nullable
        private NetworkUuid farNetwork;
        /* Ticks in a row the far end has not answered, and that the mode has read otherwise, while the line was up. */
        private int unansweredFor;
        private int otherModeFor;
        /* What the log was told of its falls. */
        private final LineFlaps flaps = new LineFlaps();
        /* Whether its line would join two networks and one of its ends was set up without what does that. */
        private boolean unfederated;
        /* Ticks in a row a line the log has as up has been found down, before the log says it fell. */
        private int downFor;
        /* Whether its card is the Interdimensional Communication Interface, and what BorderLink says of the link. */
        private boolean interdimensional;
        private Text first = Text.EMPTY;
        private Text second = Text.EMPTY;
        /* The address that last reached a network, and that network: it goes on meaning that one and no other. */
        private String dialled = "";
        @Nullable
        private NetworkUuid reached;
        /* Whether this end dialled the link, and where its far end is: its dimension, gateway, port and switches. */
        private boolean dialler;
        @Nullable
        private ServerLevel farLevel;
        private long farPos;
        private int farPort;
        private PortSettings farSettings = PortSettings.NEW;

        /* The line is down, or the port has no card: it does nothing now, and with no card nothing is remembered. */
        private void clear(final int to) {
            state = to;
            mode = WanMode.NONE;
            farNetwork = null;
            unansweredFor = 0;
            otherModeFor = 0;
            if (to == WanGatewayBlockEntity.LINE_NONE) {
                farName = "";
                lastMode = WanMode.NONE;
            }
        }
    }
}
