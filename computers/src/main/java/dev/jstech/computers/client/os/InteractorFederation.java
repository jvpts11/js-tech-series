/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.block.DataLinkNames;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.operation.payload.wan.FederationRequestPayload;
import dev.jstech.computers.operation.payload.wan.FederationStatePayload;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.Util;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Network Interactor's Federated tab (computers/docs/design/network.md): a network this one is federated with, in a
 * view of its own that is never mixed with this network's. It keeps what the server last said of the federation, lists
 * what the network shown holds (and what it can craft and holds none of, to craft there), and takes from it, sends to
 * it and has it craft through Operations that cross. The window draws it; this says what to draw and does what is
 * asked.
 */
@TextHolder
public final class InteractorFederation {

    private final IHostAddress host;
    private final IHostAddress monitorPos;
    @Nullable
    private FederationStatePayload state;
    /* The network shown, by its id; empty for the nearest. */
    private String shown = "";
    /* What the grid lists: the network's items, then what it can craft and holds none of. A new list on each answer. */
    private List<NetworkItemEntry> entries = List.of();
    private final Set<StorageKey> craftable = new HashSet<>();
    /* Never asked: half the least a long holds, so the time since it never runs past what a long holds. */
    private long askedAt = Long.MIN_VALUE / 2;

    public static final TextKey CAPTION = TextKey.of("jsc.interactor.federated.caption", "%s (FEDERATED)");
    public static final TextKey CAPTION_NONE = TextKey.of("jsc.interactor.federated.caption_none",
            "FEDERATED NETWORKS");
    public static final TextKey COUNT = TextKey.of("jsc.interactor.federated.count", "%s types · %s");
    public static final TextKey NONE = TextKey.of("jsc.interactor.federated.none",
            "No network is federated with this one. Link it to another through a WAN Gateway Computer: with a"
                    + " Mainframe on each side, the two federate.");
    public static final TextKey NOT_SEEN = TextKey.of("jsc.interactor.federated.not_seen",
            "%s does not let this network see its items.");
    public static final TextKey HOLDS_NOTHING = TextKey.of("jsc.interactor.federated.holds_nothing",
            "%s holds nothing.");
    public static final TextKey OVER_PORT = TextKey.of("jsc.interactor.federated.over_port",
            "+ federated over port %s");
    public static final TextKey THROUGH = TextKey.of("jsc.interactor.federated.through",
            "+ reached over port %s, %s lines away");
    public static final TextKey LINE = TextKey.of("jsc.interactor.federated.line", "network %s · %s, %s it/t");
    public static final TextKey OUR_GATEWAY = TextKey.of("jsc.interactor.federated.our_gateway", "Our gateway");
    public static final TextKey THEIR_GATEWAY = TextKey.of("jsc.interactor.federated.their_gateway",
            "Their gateway");
    public static final TextKey FEDERATED_VIA = TextKey.of("jsc.interactor.federated.status_via",
            "%s federated via %s");
    public static final TextKey GATEWAYS = TextKey.of("jsc.interactor.federated.gateways", "via %s to %s");
    public static final TextKey MAY = TextKey.of("jsc.interactor.federated.may", "THIS NETWORK MAY");
    public static final TextKey SEE = TextKey.of("jsc.interactor.federated.see", "See items");
    public static final TextKey TAKE = TextKey.of("jsc.interactor.federated.take", "Take items");
    public static final TextKey SEND = TextKey.of("jsc.interactor.federated.send", "Send items");
    public static final TextKey CRAFT = TextKey.of("jsc.interactor.federated.craft", "Craft there");
    public static final TextKey FILL = TextKey.of("jsc.interactor.federated.fill", "Fill our orders");
    public static final TextKey CRAFT_FOR = TextKey.of("jsc.interactor.federated.craft_for", "Craft for our orders");
    public static final TextKey STORE = TextKey.of("jsc.interactor.federated.store", "Store our overflow");
    public static final TextKey CALL = TextKey.of("jsc.interactor.federated.call", "Call its servers");
    /* The three for orders and overflow as one word each, where a terminal's pane has room for one line of them. */
    private static final TextKey FILL_WORD = TextKey.of("jsc.interactor.federated.fill_word", "Fill");
    private static final TextKey CRAFT_FOR_WORD = TextKey.of("jsc.interactor.federated.craft_for_word", "Craft for");
    private static final TextKey STORE_WORD = TextKey.of("jsc.interactor.federated.store_word", "Store");
    public static final TextKey YES = TextKey.of("jsc.interactor.federated.yes", "yes");
    public static final TextKey NO = TextKey.of("jsc.interactor.federated.no", "no");
    public static final TextKey ON_THAT = TextKey.of("jsc.interactor.federated.on_that", "ON THAT NETWORK");
    public static final TextKey CROSSING = TextKey.of("jsc.interactor.federated.crossing", "CROSSING");
    public static final TextKey HINT = TextKey.of("jsc.interactor.federated.hint", "Select an item to ask for it");
    public static final TextKey FEDERATED = TextKey.of("jsc.interactor.federated.status", "%s federated");
    /* Every federated network together: the picker's first choice, the grid's caption and the card's words. */
    public static final TextKey ALL_NETWORKS = TextKey.of("jsc.interactor.federated.all_networks", "All networks");
    public static final TextKey CAPTION_ALL = TextKey.of("jsc.interactor.federated.caption_all",
            "ALL FEDERATED NETWORKS");
    public static final TextKey HOW_MANY = TextKey.of("jsc.interactor.federated.how_many", "+ %s networks federated");
    public static final TextKey STATUS_ALL = TextKey.of("jsc.interactor.federated.status_all", "%s networks federated");
    public static final TextKey NETWORKS = TextKey.of("jsc.interactor.federated.networks", "NETWORKS");
    public static final TextKey PEER_ROW = TextKey.of("jsc.interactor.federated.peer_row", "port %s · %s types");
    public static final TextKey TOGETHER = TextKey.of("jsc.interactor.federated.together", "TOGETHER");
    public static final TextKey WHERE_IT_IS = TextKey.of("jsc.interactor.federated.where_it_is", "WHERE IT IS");
    public static final TextKey IN_PORT_ORDER = TextKey.of("jsc.interactor.federated.in_port_order",
            "Taken in port order, port 1 first");
    public static final TextKey HINT_ALL = TextKey.of("jsc.interactor.federated.hint_all",
            "Select an item to see where it is");
    /* How often the tab asks again: a federation's numbers change no faster than its lines do. */
    private static final long ASK_MS = 1_000L;

    /* The tab the server's answers are handed to: the open Interactor's. */
    @Nullable
    private static InteractorFederation active;

    InteractorFederation(final IHostAddress host, final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;
    }

    /** Hands the server's answer to the open Interactor's Federated tab. */
    public static void accept(final FederationStatePayload payload) {
        final InteractorFederation tab = active;
        if (tab == null || !tab.host.equals(payload.hostPos())) {
            return;
        }
        tab.state = payload;
        tab.shown = payload.shown();
        tab.craftable.clear();
        tab.craftable.addAll(payload.craftable());
        tab.entries = payload.entries();
    }

    /** The line out to a federated network, as its card says it: by its name and how fast the way is. */
    public static String lineOf(final FederationStatePayload.Peer peer) {
        final DataLink link = DataLink.byName(peer.line());
        final String name = link == null ? peer.line() : GameText.resolve(DataLinkNames.of(link));
        return GameText.resolve(LINE.with(ShortId.of(peer.network()), name, peer.speed()));
    }

    /**
     * What the status bar says of a federated network: its name, and our gateway its federation goes through when
     * that gateway is known.
     */
    public static String statusOf(final FederationStatePayload.Peer peer) {
        return GameText.resolve(peer.ourGateway().isEmpty() ? FEDERATED.with(peer.shownName())
                : FEDERATED_VIA.with(peer.shownName(), peer.ourGateway()));
    }

    /** A gateway's name as the card shows it: a dash while it is not loaded, and so goes unnamed. */
    public static String gatewayOf(final String name) {
        return name.isEmpty() ? "--" : name;
    }

    /** The two gateways a federation goes through, ours then theirs, on one line. */
    public static String gatewaysOf(final FederationStatePayload.Peer peer) {
        return GameText.resolve(GATEWAYS.with(gatewayOf(peer.ourGateway()), gatewayOf(peer.name())));
    }

    /** How a federated network is reached, as its card's green line says it. */
    public static String reachOf(final FederationStatePayload.Peer peer) {
        return GameText.resolve(peer.hops() > 1 ? THROUGH.with(peer.port(), peer.hops()) : OVER_PORT.with(peer.port()));
    }

    /** What the card calls doing {@code right} on a federated network. */
    public static TextKey rightLabel(final WanRight right) {
        return switch (right) {
            case SEE -> SEE;
            case TAKE -> TAKE;
            case SEND -> SEND;
            case CRAFT -> CRAFT;
            case FILL -> FILL;
            case CRAFT_FOR -> CRAFT_FOR;
            case STORE -> STORE;
            case CALL -> CALL;
        };
    }

    /** What a right is called in one or two words, where its full name has no room. */
    public static TextKey shortLabel(final WanRight right) {
        return switch (right) {
            case FILL -> FILL_WORD;
            case CRAFT_FOR -> CRAFT_FOR_WORD;
            case STORE -> STORE_WORD;
            default -> rightLabel(right);
        };
    }

    /** This tab takes the answers: its window is the open one. */
    void markActive() {
        active = this;
    }

    /** Asks the server how the federation stands, at most once a second unless {@code now}. */
    void ask(final boolean now) {
        final long at = Util.getMillis();
        if (now || at - askedAt >= ASK_MS) {
            askedAt = at;
            PacketDistributor.sendToServer(FederationRequestPayload.ask(host, monitorPos, shown));
        }
    }

    /** What the grid lists. */
    List<NetworkItemEntry> entries() {
        return entries;
    }

    /** The network shown, or null when this one is federated with none. */
    @Nullable
    FederationStatePayload.Peer peer() {
        final FederationStatePayload now = state;
        return now == null ? null : now.shownPeer();
    }

    /** The networks this one is federated with, the nearest first. */
    List<FederationStatePayload.Peer> peers() {
        return state == null ? List.of() : state.peers();
    }

    /** Whether every federated network is shown together. */
    boolean all() {
        return state != null && state.all();
    }

    /** Shows {@code network} by its id, or every one together with {@link FederationStatePayload#ALL}. */
    void show(final String network) {
        shown = network;
        ask(true);
    }

    /** What the picker in the toolbar says is shown. */
    String shownLabel() {
        final FederationStatePayload.Peer peer = peer();
        return all() || peer == null ? GameText.resolve(ALL_NETWORKS) : peer.shownName();
    }

    /** The caption over the grid: whose items these are. */
    String caption() {
        if (all()) {
            return GameText.resolve(CAPTION_ALL);
        }
        final FederationStatePayload.Peer peer = peer();
        return GameText.resolve(peer == null ? CAPTION_NONE.text()
                : CAPTION.with(peer.shownName().toUpperCase(Locale.ROOT)));
    }

    /** The caption with no "(FEDERATED)" after the name, for a window too narrow for both: the tab says as much. */
    String bareCaption() {
        final FederationStatePayload.Peer peer = all() ? null : peer();
        return peer == null ? caption() : peer.shownName().toUpperCase(Locale.ROOT);
    }

    /** How many types the networks shown together hold: what they can only craft, held by none, is not counted. */
    int heldTypes() {
        int held = 0;
        for (final NetworkItemEntry entry : entries) {
            held += entry.total() > 0L ? 1 : 0;
        }
        return held;
    }

    /** The networks this one is federated with in the order of its ports, and on one port the nearest first. */
    List<FederationStatePayload.Peer> inPortOrder() {
        return peers().stream().sorted(Comparator.comparingInt(FederationStatePayload.Peer::port)
                .thenComparingInt(FederationStatePayload.Peer::hops)).toList();
    }

    /** How many things the networks shown can craft for this one, each counted once. */
    int craftableCount() {
        return craftable.size();
    }

    /** The networks that let this one see their items: what they hold is what the grid of all of them sums. */
    List<FederationStatePayload.Peer> seen() {
        return peers().stream().filter(peer -> peer.allows(WanRight.SEE)).toList();
    }

    /** The caption's count: how many types the network shown holds, and how much; all of them together. */
    String count() {
        if (all()) {
            long used = 0L;
            for (final FederationStatePayload.Peer each : seen()) {
                used += each.usedMb();
            }
            return GameText.resolve(COUNT.with(heldTypes(), DiskSpec.sizeLabel(used)));
        }
        final FederationStatePayload.Peer peer = peer();
        return peer == null ? "" : GameText.resolve(COUNT.with(peer.types(), DiskSpec.sizeLabel(peer.usedMb())));
    }

    /** What the empty grid says, or null when it lists something. */
    @Nullable
    String emptyMessage() {
        if (all()) {
            return entries.isEmpty() ? GameText.resolve(NONE) : null;
        }
        final FederationStatePayload.Peer peer = peer();
        if (peer == null) {
            return GameText.resolve(NONE);
        }
        if (!entries.isEmpty()) {
            return null;
        }
        return GameText.resolve((peer.allows(WanRight.SEE) ? HOLDS_NOTHING : NOT_SEEN).with(peer.shownName()));
    }

    /** Whether the network shown lets this one do {@code right}; all together, whether one of them does. */
    boolean allows(final WanRight right) {
        if (all()) {
            for (final FederationStatePayload.Peer each : peers()) {
                if (each.allows(right)) {
                    return true;
                }
            }
            return false;
        }
        final FederationStatePayload.Peer peer = peer();
        return peer != null && peer.allows(right);
    }

    /** Whether the network shown can craft {@code key} for this one. */
    boolean canCraft(final StorageKey key) {
        return allows(WanRight.CRAFT) && craftable.contains(key);
    }

    /** Takes {@code amount} of {@code key} from the network shown into this computer. */
    void take(final StorageKey key, final long amount) {
        act(FederationRequestPayload.TAKE, key, amount);
    }

    /** Has the network shown craft {@code amount} of {@code key}, which stays there. */
    void craft(final StorageKey key, final long amount) {
        act(FederationRequestPayload.CRAFT, key, amount);
    }

    /** Sends the stack on the cursor to the network shown. */
    void sendCursor() {
        if (peer() != null || all()) {
            PacketDistributor.sendToServer(new FederationRequestPayload(host, monitorPos, shown,
                    FederationRequestPayload.SEND, Optional.empty(), 0L));
        }
    }

    private void act(final byte action, final StorageKey key, final long amount) {
        if ((peer() != null || all()) && amount > 0L) {
            PacketDistributor.sendToServer(new FederationRequestPayload(host, monitorPos, shown, action,
                    Optional.of(key), amount));
        }
    }
}
