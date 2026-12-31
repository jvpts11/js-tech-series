/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.wireless.KnownWifi;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.computers.wireless.WifiJoin;
import dev.jstech.computers.wireless.WifiReach;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.connect.Neighbours;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Where one computer stands on the data network: the node it is known by, the network it is on, and the
 * network it is registered with.
 *
 * <p>An ordinary computer is passive and reads its network off the cable at its side, which is what
 * {@link #tick} does. A Mainframe owns a network instead and never comes through there; it says where it
 * stands through {@link #attachTo} and {@link #registeredAs}.
 */
final class NetworkAttachment {

    private final AbstractComputerBlockEntity machine;
    @Nullable
    private NodeUuid node;
    @Nullable
    private NetworkUuid network;
    @Nullable
    private NetworkUuid registered;
    /** The client's copy of whether this machine is on a network; the server answers from the network itself. */
    private boolean clientAttached;
    /*
     * The cable this machine read its network off last time. Held from tick to tick so an attached machine
     * asks after that one block instead of looking round all six of its faces again; a tick that finds it
     * gone falls back to the full look. Never saved: a machine that has just loaded looks properly once.
     */
    private long cable;
    /*
     * The access point this machine joined its network through, with no cable to read one off and a Wi-Fi card in it,
     * or null. Held from tick to tick while that one still gives it the network; once a second the machine looks for
     * the nearest again, which is the one a device joins. Never saved, as the cable is not.
     */
    @Nullable
    private BlockPos accessPoint;
    /* Ticks until this machine looks again for the nearest access point. */
    private int lookForPointIn;
    /*
     * The Wi-Fi networks its system was joined to, the one picked last first, each with the password it was given:
     * the machine joins only these, by itself whenever one is in reach (computers/docs/design/wireless.md).
     */
    private List<KnownWifi> knownWifi = List.of();
    /*
     * The Wi-Fi networks joined for this run alone, with "Connect automatically" or "Remember this network" left
     * unticked: joined like the others while the machine stays loaded, and never saved.
     */
    private List<KnownWifi> sessionWifi = List.of();
    /* Whether its system switched its Wi-Fi radio off, which keeps it off every Wi-Fi until switched on again. */
    private boolean wifiOff;
    /** The client's copy of how strong its Wi-Fi is, in whole percent; -1 when it is not on Wi-Fi. */
    private int clientWifiSignal = -1;
    /** The client's copy of whether it has a Wi-Fi card. */
    private boolean clientWifiCard;
    /** The client's copy of whether its Wi-Fi radio is off. */
    private boolean clientWifiOff;

    /** No cable on any face this computer would take one on. */
    static final long NO_CABLE = Long.MIN_VALUE;
    private static final String KNOWN_WIFI = "KnownWifi";
    private static final String WIFI_OFF = "WifiOff";
    private static final String WIFI_NETWORK = "Network";
    private static final String WIFI_PASSWORD = "Password";
    /* How often a machine on Wi-Fi looks for a nearer access point: once a second. */
    private static final int LOOK_FOR_POINT_TICKS = 20;

    /* Every face, held once: Direction.values() hands back a fresh copy of the array on every call. */
    /*
     * Every side, held once, because asking the enum hands back a fresh array on every call. Kept as a
     * list rather than as that array, which nothing here wants to do more than walk.
     */
    private static final List<Direction> FACES = List.of(Direction.values());

    NetworkAttachment(final AbstractComputerBlockEntity machine) {
        this.machine = machine;
        this.cable = NO_CABLE;
    }

    /** The node this computer is known by on a network, drawn the first time anyone asks. */
    NodeUuid node() {
        if (this.node == null) {
            this.node = NodeUuid.random();
            // Written down at once: a copy made before it was would pass for the first, and the first for the copy.
            this.machine.identitiesChanged();
            this.machine.setChanged();
        }
        return this.node;
    }

    /** The node this computer is known by, or null when nothing has asked for one yet. */
    @Nullable
    NodeUuid knownNode() {
        return this.node;
    }

    /** Leaves the network it is registered with and takes another node, the one it had being another computer's. */
    void separate(final ServerLevel level) {
        leave(level);
        this.node = NodeUuid.random();
    }

    @Nullable
    NetworkUuid network() {
        return this.network;
    }

    @Nullable
    NetworkUuid registered() {
        return this.registered;
    }

    /**
     * Whether this machine is attached to a data network. On the server that is simply whether it resolved
     * one; on the client the network's identity never travels, only this answer does.
     */
    boolean attached() {
        final Level level = this.machine.getLevel();
        return level != null && level.isClientSide ? this.clientAttached : this.network != null;
    }

    /** Puts this machine on that network, or on none when null. */
    void attachTo(@Nullable final NetworkUuid network) {
        this.network = network;
    }

    /** Writes down the network this machine is registered with, or none when null. */
    void registeredAs(@Nullable final NetworkUuid network) {
        this.registered = network;
    }

    /**
     * The passive path, once a tick: the machine reads its network off the cable at its side, registers with
     * what it finds and lets go of what it no longer reaches.
     */
    void tick(final ServerLevel level) {
        final NetworkSystem system = NetworkSystem.get(level);
        NetworkUuid resolved = null;
        // Without its network driver the system has no use of its card: off the network, cable or Wi-Fi.
        final boolean linked = this.machine.isRunning() && !this.machine.lacks(SystemTree.Role.NETWORK);
        if (linked) {
            final long found = cable(level);
            resolved = found == NO_CABLE ? null : system.connectivity().networkOf(found).orElse(null);
        }
        // A cable is the machine's link when it has one; with none, a Wi-Fi card joins it through an access point.
        final AccessPointBlockEntity point = resolved == null && linked ? accessPoint(level) : null;
        final BlockPos before = this.accessPoint;
        this.accessPoint = point == null ? null : point.getBlockPos();
        if (point != null) {
            resolved = point.serving();
        }
        if (this.registered != null && !this.registered.equals(resolved)) {
            this.machine.unregisterNode(system, this.registered);
            this.registered = null;
        }
        final boolean wasAttached = this.network != null;
        this.network = resolved;
        if (resolved != null) {
            this.machine.registerNode(system, resolved);
            this.registered = resolved;
        }
        if (!wasAttached && resolved != null) {
            this.machine.joinedNetwork();
        }
        if (!wasAttached && resolved != null && point != null) {
            JscEvents.awardOperator(this.machine, JscEvents.ACCESS_POINT_JOINED);
        }
        if (!wasAttached && resolved != null && system.mainframeOf(resolved).isPresent()) {
            JscEvents.awardOperator(this.machine, JscEvents.COMPUTER_JOINED);
        } else if (wasAttached && resolved == null && this.machine.isRunning()) {
            // A running machine that just lost its last way to the Mainframe: somebody pulled the cable.
            JscEvents.awardOperator(this.machine, JscEvents.MAINFRAME_CUT);
        }
        if (wasAttached != (resolved != null)) {
            /*
             * The desktop's notification area shows whether this machine is on a network, so a cable cut or
             * laid has to reach the client rather than wait for the next time the monitor is opened.
             */
            this.machine.setChanged();
            this.machine.fields().syncToClients();
            /*
             * A system up at its desktop hears its network come and go as it hears a device, which is the sound the
             * desktops that had one gave it. A machine coming on joins before its system is up, so that is silent.
             */
            if (this.machine.isRunning() && this.machine.bootedDesktopId() != null) {
                this.machine.systemSound(level,
                        resolved != null ? SystemSound.DEVICE_CONNECT : SystemSound.DEVICE_DISCONNECT);
            }
        } else if (!Objects.equals(before, this.accessPoint)) {
            // Another access point carries it now, at another strength, which its network icon shows.
            this.machine.fields().syncToClients();
        }
    }

    /**
     * Joins the machine's Wi-Fi card to the Wi-Fi of {@code network}, in reach, with {@code password}, at once. When
     * {@code remember} it is remembered with that password, so the machine joins it by itself from then on; otherwise
     * for as long as the machine stays loaded. A known network is joined with the password kept when none is given.
     */
    WifiJoin joinWifi(final ServerLevel level, final NetworkUuid network, final String password,
                      final boolean remember) {
        if (this.machine.wifiCard() == null || !WifiReach.reachable(level, this.machine.getBlockPos(), network)) {
            return WifiJoin.OUT_OF_REACH;
        }
        final String opening = WifiReach.opening(level.getServer(), joinable(), network, password);
        if (opening == null) {
            return WifiJoin.REFUSED;
        }
        final String id = network.asString();
        if (remember) {
            this.knownWifi = WifiReach.remembered(this.knownWifi, id, opening);
            this.sessionWifi = this.sessionWifi.stream().filter(one -> !one.network().equals(id)).toList();
        } else {
            this.sessionWifi = WifiReach.remembered(this.sessionWifi, id, opening);
        }
        // Joining switches the radio on, as every system's picker did; and it looks for the access point at once.
        this.wifiOff = false;
        this.accessPoint = null;
        this.lookForPointIn = 0;
        this.machine.setChanged();
        this.machine.fields().syncToClients();
        return WifiJoin.JOINED;
    }

    /** Switches the machine's Wi-Fi radio on or off; off, it leaves its Wi-Fi at once and joins none. */
    void setWifiRadio(final boolean on) {
        if (this.wifiOff == !on) {
            return;
        }
        this.wifiOff = !on;
        this.lookForPointIn = 0;
        this.machine.setChanged();
        this.machine.fields().syncToClients();
    }

    /** Whether the machine's Wi-Fi radio is on. */
    boolean wifiRadio() {
        return !this.wifiOff;
    }

    /** Every Wi-Fi network in reach of the machine, the strongest first, with the one it is on marked. */
    List<WifiInReach> wifiInReach(final ServerLevel level) {
        if (this.wifiOff) {
            return List.of();
        }
        final NetworkUuid on = this.accessPoint == null ? null : this.network;
        return WifiReach.inReach(level, this.machine.getBlockPos(), joinable(), network -> network.equals(on));
    }

    /** The Wi-Fi networks the machine was joined to and remembers, the one picked last first. */
    List<KnownWifi> knownWifi() {
        return this.knownWifi;
    }

    /** The Wi-Fi network the machine is on, by its id, or null when it is on none or on a cable. */
    @Nullable
    NetworkUuid wifiNetwork() {
        return this.accessPoint == null ? null : this.network;
    }

    /**
     * The access point this machine joins its network through: with a Wi-Fi card in it and its radio on, the one it
     * joined last while that one still gives it a Wi-Fi it knows, and once a second the nearest of a Wi-Fi it knows;
     * null otherwise. It never joins a Wi-Fi its system was not joined to, open or not.
     */
    @Nullable
    AccessPointBlockEntity accessPoint(final ServerLevel level) {
        final List<KnownWifi> joinable = joinable();
        if (this.wifiOff || this.machine.wifiCard() == null || joinable.isEmpty()) {
            return null;
        }
        final BlockPos pos = this.machine.getBlockPos();
        if (--this.lookForPointIn <= 0 || this.accessPoint == null) {
            this.lookForPointIn = LOOK_FOR_POINT_TICKS;
            return WifiReach.knownInReach(level, pos, joinable);
        }
        if (Loaded.blockEntity(level, this.accessPoint) instanceof AccessPointBlockEntity point && point.reaches(pos)
                && WifiReach.knows(level.getServer(), joinable, point.serving())) {
            return point;
        }
        return WifiReach.knownInReach(level, pos, joinable);
    }

    /* The Wi-Fi networks it joins: the ones joined for this run first, then the remembered ones. */
    private List<KnownWifi> joinable() {
        if (this.sessionWifi.isEmpty()) {
            return this.knownWifi;
        }
        final List<KnownWifi> out = new ArrayList<>(this.sessionWifi);
        out.addAll(this.knownWifi);
        return out;
    }

    /** The access point this machine joined its network through last, or null when it is on a cable or on none. */
    @Nullable
    BlockPos joinedThrough() {
        return this.accessPoint;
    }

    /** Lets go of the network this machine was registered with, if any. Safe to run twice. */
    void leave(final ServerLevel level) {
        if (this.registered != null) {
            this.machine.unregisterNode(NetworkSystem.get(level), this.registered);
            this.registered = null;
        }
    }

    void save(final CompoundTag tag) {
        if (this.node != null) {
            tag.putString("NodeUuid", this.node.asString());
        }
        final ListTag known = new ListTag();
        for (final KnownWifi one : this.knownWifi) {
            final CompoundTag entry = new CompoundTag();
            entry.putString(WIFI_NETWORK, one.network());
            entry.putString(WIFI_PASSWORD, one.password());
            known.add(entry);
        }
        tag.put(KNOWN_WIFI, known);
        tag.putBoolean(WIFI_OFF, this.wifiOff);
    }

    void load(final CompoundTag tag) {
        if (tag.contains("NodeUuid")) {
            this.node = NodeUuid.fromString(tag.getString("NodeUuid"));
        }
        final List<KnownWifi> known = new ArrayList<>();
        for (final Tag element : tag.getList(KNOWN_WIFI, Tag.TAG_COMPOUND)) {
            final CompoundTag entry = (CompoundTag) element;
            known.add(new KnownWifi(entry.getString(WIFI_NETWORK), entry.getString(WIFI_PASSWORD)));
        }
        this.knownWifi = List.copyOf(known);
        this.wifiOff = tag.getBoolean(WIFI_OFF);
    }

    /**
     * Whether this machine is on a data network, for the client: the desktop's notification area reads it, so
     * it has to travel and be refreshed when a cable comes or goes; with it, whether it has a Wi-Fi card and how strong
     * its Wi-Fi is, which its network icon shows. The network's identity never travels.
     */
    void saveForClient(final CompoundTag tag) {
        tag.putBoolean("Networked", this.network != null);
        tag.putBoolean("WifiCard", this.machine.wifiCard() != null);
        int signal = -1;
        if (this.accessPoint != null && this.machine.getLevel() instanceof ServerLevel level
                && Loaded.blockEntity(level, this.accessPoint) instanceof AccessPointBlockEntity point) {
            signal = point.signalPercent(this.machine.getBlockPos());
        }
        tag.putInt("WifiSignal", signal);
        tag.putBoolean(WIFI_OFF, this.wifiOff);
    }

    void loadFromClient(@Nullable final CompoundTag tag) {
        this.clientAttached = tag != null && tag.getBoolean("Networked");
        this.clientWifiCard = tag != null && tag.getBoolean("WifiCard");
        this.clientWifiSignal = tag == null || !tag.contains("WifiSignal") ? -1 : tag.getInt("WifiSignal");
        this.clientWifiOff = tag != null && tag.getBoolean(WIFI_OFF);
    }

    /** On the client: whether the machine's Wi-Fi radio is on. */
    boolean clientWifiRadio() {
        return !this.clientWifiOff;
    }

    /** On the client: how strong the machine's Wi-Fi is, in whole percent; -1 when it is not on Wi-Fi. */
    int clientWifiSignal() {
        return this.clientWifiSignal;
    }

    /** On the client: whether the machine has a Wi-Fi card. */
    boolean clientWifiCard() {
        return this.clientWifiCard;
    }

    /**
     * Whether the machine is a notebook in somebody's hands: it is where they are and in no block, so a cable they
     * walk over is no cable of its own, and only its Wi-Fi joins it to a network.
     */
    boolean carried() {
        return this.machine instanceof NotebookBlockEntity notebook && notebook.isCarried();
    }

    /**
     * The data wire this computer reads its network off, as the number its grid knows it by, or {@link #NO_CABLE}
     * when it touches none.
     *
     * <p>The one it found last time is asked after first, which is a single block to look at rather than six;
     * only when that one has gone, or when there was none, is every face looked at again.
     */
    long cable(final ServerLevel level) {
        if (carried()) {
            this.cable = NO_CABLE;
            return NO_CABLE;
        }
        if (this.cable != NO_CABLE && stillReaches(level, this.cable)) {
            return this.cable;
        }
        this.cable = adjacentCable(level);
        return this.cable;
    }

    /**
     * Looks round every outer face of the computer's body for a data wire that crosses into it, which the cable
     * decides from what the block's {@link IFaceConnector#accepts} takes on that face, so the device's attachment and
     * the cable's drawn connection always agree. A standalone computer takes its network cable on its rear only; the
     * cluster nodes on every face; a computer of several blocks on the faces of all of them. The crafting cable is
     * never the machine's network link, and the computer says which other lines are not ({@code readsNetworkOff}).
     */
    private long adjacentCable(final ServerLevel level) {
        final List<BlockPos> body = this.machine.bodyBlocks();
        for (final BlockPos pos : body) {
            for (final Direction direction : FACES) {
                if (body.size() > 1 && body.contains(pos.relative(direction))) {
                    continue;
                }
                final List<Long> numbers = DataWires.numbersReaching(level, pos, direction,
                        this.machine::readsNetworkOff);
                if (!numbers.isEmpty()) {
                    return numbers.getFirst();
                }
            }
        }
        return NO_CABLE;
    }

    /* Whether the wire {@code number} stands for still lies beside this computer's body and still crosses into it. */
    private boolean stillReaches(final ServerLevel level, final long number) {
        final BlockPos at = Cables.blockOf(level, number);
        if (at == null) {
            return false;
        }
        for (final BlockPos pos : this.machine.bodyBlocks()) {
            final Direction face = Neighbours.faceTowards(pos, at);
            if (face != null && DataWires.numbersReaching(level, pos, face, this.machine::readsNetworkOff)
                    .contains(number)) {
                return true;
            }
        }
        return false;
    }
}
