/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.wan;

import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.niHost;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.shown;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.InteractorFederation;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.operation.DataHandoff;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.crafting.CraftingPayloads;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.TerminalSelectPayload;
import dev.jstech.computers.operation.payload.terminal.MoveDestinations;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.computers.wan.WanTexts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * The Federated tab's payloads (computers/docs/design/network.md): what the networks a computer's network is federated
 * with hold, and taking from, sending to and crafting on one of them. Every action is an Operation that crosses, which
 * the far network's own switches allow or refuse; this only starts it.
 */
public final class FederationPayloads {

    /* The most a single request takes or crafts, so a spoofed packet cannot ask for more than an int's worth. */
    private static final long MOST = Integer.MAX_VALUE;

    private FederationPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, FederationRequestPayload.TYPE, FederationRequestPayload.STREAM_CODEC,
                ComputerAccess.machineOrFaceWhen(FederationRequestPayload::hostPos,
                        asked -> asked.action() == FederationRequestPayload.ASK), FederationPayloads::handleRequest);
        registrar.playToClient(FederationStatePayload.TYPE, FederationStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(FederationPayloads::handleState));
    }

    /**
     * What the Federated tab shows to the computer at {@code hostPos}: every network its network reaches, and what
     * {@code shown} holds and can craft, or the nearest's when {@code shown} names none of them.
     */
    public static FederationStatePayload state(final ServerLevel level, final IComputerTerminalHost host,
                                               final IHostAddress hostPos, final String shown) {
        final NetworkUuid home = host.networkUuid();
        if (home == null) {
            return FederationStatePayload.none(hostPos);
        }
        final MainframeBlockEntity mainframe = resolveMainframe(level, home);
        final List<OperationRecord> live = mainframe == null ? List.of() : mainframe.activeOperationRecords();
        final List<FederationStatePayload.Peer> peers = new ArrayList<>();
        for (final FederationPath path : WanFederation.of(level).reachable(home, level.getGameTime())) {
            if (peers.size() >= FederationStatePayload.MOST_PEERS) {
                break;
            }
            peers.add(peer(level, path, live));
        }
        if (FederationStatePayload.ALL.equals(shown)) {
            // Every network together, in the order of this one's ports: what each lets be seen, and crafted.
            final List<FederationPath> ways = WanFederation.of(level).inPortOrder(home, level.getGameTime());
            return new FederationStatePayload(hostPos, peers, FederationStatePayload.ALL, together(level, ways),
                    craftableTogether(level, ways));
        }
        final FederationPath picked = pathTo(level, home, shown);
        if (picked == null) {
            return new FederationStatePayload(hostPos, peers, "", List.of(), List.of());
        }
        return new FederationStatePayload(hostPos, peers, picked.target().asString(),
                picked.allows(WanRight.SEE) ? items(level, picked.target()) : List.of(),
                picked.allows(WanRight.CRAFT) ? craftable(level, picked.target()) : List.of());
    }

    /* Acts when asked to, then answers with the tab's state, the network acted on shown. */
    private static void handleRequest(final FederationRequestPayload payload, final ServerPlayer player,
                                      final ServerLevel level) {
        final IComputerTerminalHost host = payload.action() == FederationRequestPayload.ASK
                ? shown(level, payload.hostPos()) : niHost(player, level, payload.hostPos(), payload.monitorPos());
        if (host == null) {
            return;
        }
        if (payload.action() != FederationRequestPayload.ASK) {
            act(payload, player, level, host);
        }
        PacketDistributor.sendToPlayer(player, state(level, host, payload.hostPos(), payload.network()));
    }

    /* Starts the Operation the request asks for, on the asking network's Mainframe. */
    private static void act(final FederationRequestPayload payload, final ServerPlayer player, final ServerLevel level,
                            final IComputerTerminalHost host) {
        final NetworkUuid home = host.networkUuid();
        final MainframeBlockEntity mainframe = home == null ? null : resolveMainframe(level, home);
        if (mainframe == null) {
            return;
        }
        final long amount = Math.max(1L, Math.min(payload.amount(), MOST));
        if (FederationStatePayload.ALL.equals(payload.network())) {
            actOnAll(payload, player, level, host, mainframe, amount);
            return;
        }
        // Only the network asked for: one no longer reached is acted on nowhere, never on another.
        final FederationPath path = NetworkUuid.parse(payload.network())
                .flatMap(target -> WanFederation.of(level).path(home, target, level.getGameTime())).orElse(null);
        if (path == null) {
            return;
        }
        switch (payload.action()) {
            case FederationRequestPayload.TAKE -> {
                final MoveDestinations.Dest dest = destOf(payload, host, level, home);
                if (dest != null && payload.key().isPresent()) {
                    mainframe.submitFederated(FederatedOperation.take(level, path, payload.key().get(), amount,
                            dest.handler()).takingFrom(serversNamed(level, path.target(), payload.how().sources())),
                            payload.how().priority());
                }
            }
            case FederationRequestPayload.SEND -> send(player, level, mainframe, path);
            case FederationRequestPayload.SEND_STORED -> payload.key().filter(key -> path.allows(WanRight.SEND))
                    .ifPresent(key -> mainframe.submitFederated(FederatedOperation.sendStored(level, path, key, amount),
                            payload.how().priority()));
            case FederationRequestPayload.CRAFT -> payload.key().ifPresent(key -> mainframe.submitFederated(
                    FederatedOperation.craft(level, path, key, amount), payload.how().priority()));
            default -> { }
        }
    }

    /* Where a take puts what it brings: the computer here the request names, or the one it is made at. */
    @Nullable
    private static MoveDestinations.Dest destOf(final FederationRequestPayload payload,
                                                final IComputerTerminalHost host, final ServerLevel level,
                                                final NetworkUuid home) {
        final String dest = payload.how().dest();
        return MoveDestinations.resolveDest(host, level, home, dest.isEmpty() ? TerminalSelectPayload.DEST_LOCAL
                : TerminalSelectPayload.DEST_SERVER, dest);
    }

    /* The servers of {@code network} called by {@code names}; none for no names, which is any of them. */
    private static Set<NodeUuid> serversNamed(final ServerLevel level, final NetworkUuid network,
                                              final List<String> names) {
        final Set<NodeUuid> out = new HashSet<>();
        if (!names.isEmpty()) {
            for (final NetworkHosts.Host host : HostIndex.hostsOf(DataWires.homeOf(level, network), network)) {
                if (names.contains(host.hostname())) {
                    out.add(host.node());
                }
            }
        }
        return out;
    }

    /*
     * Acts on every network together: a take draws on those that let it, in the order of the ports, each for what it
     * holds; a craft goes to the first that lets it and can make it, a send to the first that lets it.
     */
    private static void actOnAll(final FederationRequestPayload payload, final ServerPlayer player,
                                 final ServerLevel level, final IComputerTerminalHost host,
                                 final MainframeBlockEntity mainframe, final long amount) {
        final NetworkUuid home = host.networkUuid();
        final List<FederationPath> ways = WanFederation.of(level).inPortOrder(home, level.getGameTime());
        switch (payload.action()) {
            case FederationRequestPayload.TAKE -> {
                final MoveDestinations.Dest dest = destOf(payload, host, level, home);
                final List<String> chosen = payload.how().sources();
                if (dest == null || payload.key().isEmpty()) {
                    return;
                }
                final StorageKey key = payload.key().get();
                long left = amount;
                for (final FederationPath path : ways) {
                    final boolean asked = chosen.isEmpty() || chosen.contains(path.target().asString());
                    final long there = asked && path.allows(WanRight.TAKE)
                            ? Math.min(left, NetworkStorage.of(level, path.target()).count(key)) : 0L;
                    if (there > 0L) {
                        mainframe.submitFederated(FederatedOperation.take(level, path, key, there, dest.handler()),
                                payload.how().priority());
                        left -= there;
                    }
                    if (left <= 0L) {
                        break;
                    }
                }
            }
            case FederationRequestPayload.SEND -> ways.stream().filter(path -> path.allows(WanRight.SEND)).findFirst()
                    .ifPresent(path -> send(player, level, mainframe, path));
            case FederationRequestPayload.SEND_STORED -> payload.key().ifPresent(key -> ways.stream()
                    .filter(path -> path.allows(WanRight.SEND)).findFirst().ifPresent(path -> mainframe.submitFederated(
                            FederatedOperation.sendStored(level, path, key, amount), payload.how().priority())));
            case FederationRequestPayload.CRAFT -> payload.key().flatMap(key -> ways.stream()
                    .filter(path -> path.allows(WanRight.CRAFT) && craftable(level, path.target()).contains(key))
                    .findFirst().map(path -> FederatedOperation.craft(level, path, key, amount)))
                    .ifPresent(op -> mainframe.submitFederated(op, OperationPriority.DEFAULT));
            default -> { }
        }
    }

    /*
     * Sends the stack on the player's cursor, which leaves the cursor at once; what the far network does not take
     * comes back to the player. Nothing leaves the cursor when the far network does not let this one send.
     */
    private static void send(final ServerPlayer player, final ServerLevel level, final MainframeBlockEntity mainframe,
                             final FederationPath path) {
        final DataHandoff.ISource cursor = DataHandoff.cursor(player);
        final ItemStack stack = cursor.get();
        if (stack.isEmpty() || !path.allows(WanRight.SEND)) {
            return;
        }
        final StorageKey key = StorageKey.of(stack);
        final int count = stack.getCount();
        cursor.set(ItemStack.EMPTY);
        player.containerMenu.broadcastChanges();
        if (mainframe.submitFederated(FederatedOperation.send(level, path, key, count, player),
                OperationPriority.DEFAULT) == null) {
            DataHandoff.returnToPlayer(player, key.stack(count));
        }
    }

    /* The way to the network named {@code network}, or to the nearest when it names none this one reaches. */
    @Nullable
    private static FederationPath pathTo(final ServerLevel level, final NetworkUuid home, final String network) {
        final List<FederationPath> paths = WanFederation.of(level).reachable(home, level.getGameTime());
        for (final FederationPath path : paths) {
            if (path.target().asString().equals(network)) {
                return path;
            }
        }
        return paths.isEmpty() ? null : paths.getFirst();
    }

    private static FederationStatePayload.Peer peer(final ServerLevel level, final FederationPath path,
                                                    final List<OperationRecord> live) {
        final NetworkUuid target = path.target();
        // The dimension it stands in, which is another one across an interdimensional link.
        final ServerLevel there = DataWires.homeOf(level, target);
        final String name = WanFederation.farName(level, path);
        final String spokenOf = WanFederation.farNetworkName(level, path);
        final NetworkStorage storage = NetworkStorage.of(level, target);
        int crossing = 0;
        for (final OperationRecord record : live) {
            if (FederatedOperation.KIND.equals(record.kind()) && record.machine().equals(spokenOf)) {
                crossing++;
            }
        }
        // The network by the name its players gave it, and the two gateways its federation goes through.
        final String networkName = NetworkNames.of(level.getServer(), target).orElse("");
        final String ourGateway = WanFederation.gatewayName(level, path.out().getFirst().gateway());
        return new FederationStatePayload.Peer(target.asString(), name, networkName, ourGateway,
                path.out().getFirst().port(),
                path.out().getFirst().line().serializedName(), path.speed(), path.grant().bits(), path.hops(),
                storage.query().size(), NetworkSystem.get(there).serversOf(target).size(),
                CraftingPayloads.buildCraftCatalog(there, target).size(), crossing, storage.usedMb(),
                storage.capacityMb());
    }

    /* What {@code network} holds, as the grid lists it. */
    private static List<NetworkItemEntry> items(final ServerLevel level, final NetworkUuid network) {
        return NetworkItemEntry.ranked(NetworkStorage.of(level, network).query(), key -> List.of());
    }

    /*
     * What every network in {@code ways} that lets this one see its items holds, summed, each entry's shares saying
     * which network holds how much, in the order of the ports.
     */
    private static List<NetworkItemEntry> together(final ServerLevel level, final List<FederationPath> ways) {
        final Map<StorageKey, Long> totals = new LinkedHashMap<>();
        final Map<StorageKey, List<NetworkItemEntry.StorageShare>> shares = new HashMap<>();
        for (final FederationPath path : ways) {
            if (!path.allows(WanRight.SEE)) {
                continue;
            }
            // Called as the picker and the card call it: the name its players gave it, else its id.
            final String name = NetworkNames.of(level.getServer(), path.target()).orElse(path.target().asString());
            final Text where = WanTexts.ON_PORT.with(name, path.out().getFirst().port());
            for (final Map.Entry<StorageKey, Long> held : NetworkStorage.of(level, path.target()).query().entrySet()) {
                totals.merge(held.getKey(), held.getValue(), Long::sum);
                final List<NetworkItemEntry.StorageShare> on = shares.computeIfAbsent(held.getKey(),
                        key -> new ArrayList<>());
                if (on.size() < NetworkItemEntry.MAX_SHARES) {
                    on.add(new NetworkItemEntry.StorageShare(where, held.getValue()));
                }
            }
        }
        return NetworkItemEntry.ranked(totals, shares::get);
    }

    /* What the networks in {@code ways} that let this one craft there can make, each once. */
    private static List<StorageKey> craftableTogether(final ServerLevel level, final List<FederationPath> ways) {
        final Set<StorageKey> out = new LinkedHashSet<>();
        for (final FederationPath path : ways) {
            if (path.allows(WanRight.CRAFT)) {
                for (final StorageKey key : craftable(level, path.target())) {
                    if (out.size() < FederationStatePayload.MOST_CRAFTABLE) {
                        out.add(key);
                    }
                }
            }
        }
        return List.copyOf(out);
    }

    /* What {@code network} can craft, by the data each recipe gives. */
    private static List<StorageKey> craftable(final ServerLevel level, final NetworkUuid network) {
        final List<StorageKey> out = new ArrayList<>();
        for (final var entry : CraftingPayloads.buildCraftCatalog(DataWires.homeOf(level, network), network)) {
            if (out.size() >= FederationStatePayload.MOST_CRAFTABLE) {
                break;
            }
            out.add(entry.result());
        }
        return out;
    }

    /* Hands the state to the Federated tab of the Network Interactor, and to the terminal's when that is open. */
    private static void handleState(final FederationStatePayload payload, final Player player) {
        InteractorFederation.accept(payload);
        if (player.containerMenu instanceof ComputerTerminalMenu menu
                && menu.hostAddress().equals(payload.hostPos())) {
            menu.setFederation(payload);
        }
    }
}
