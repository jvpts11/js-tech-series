/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.interactor;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.NetworkInteractorApp;
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.DbTable;
import dev.jstech.computers.database.TableHolds;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.DataHandoff;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.CraftCatalogPayload;
import dev.jstech.computers.operation.payload.NetworkInteractorPayload;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.operation.payload.NiCraftPayload;
import dev.jstech.computers.operation.payload.NiDepositPayload;
import dev.jstech.computers.operation.payload.NiGridClickPayload;
import dev.jstech.computers.operation.payload.NiSelectPayload;
import dev.jstech.computers.operation.payload.NiShiftInsertPayload;
import dev.jstech.computers.operation.payload.RequestNetworkInteractorPayload;
import dev.jstech.computers.operation.payload.RequestNiServersPayload;
import dev.jstech.computers.operation.payload.TerminalSelectPayload;
import dev.jstech.computers.operation.payload.terminal.MoveDestinations.Dest;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.iql.query.IqlValue;
import dev.jstech.computers.storage.DataContainers;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static dev.jstech.computers.operation.payload.crafting.CraftingPayloads.buildCraftCatalog;
import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;
import static dev.jstech.computers.operation.payload.network.NetworkPayloads.collectComputers;
import static dev.jstech.computers.operation.payload.terminal.MoveDestinations.gone;
import static dev.jstech.computers.operation.payload.terminal.MoveDestinations.resolveDest;
import static dev.jstech.computers.operation.payload.terminal.MoveDestinations.sourcesWithout;
import static dev.jstech.computers.operation.payload.terminal.MoveDestinations.toNodes;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.inventoryRoomFor;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.niHost;

/**
 * The Network Interactor's payloads: its grid of items, depositing, inserting and crafting through it, and the
 * servers it moves items to.
 */
public final class NetworkInteractorPayloads {

    private NetworkInteractorPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RequestNetworkInteractorPayload.TYPE,
                RequestNetworkInteractorPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestNetworkInteractorPayload::host),
                NetworkInteractorPayloads::handleRequestNetworkInteractor);
        registrar.playToClient(NetworkInteractorPayload.TYPE, NetworkInteractorPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(NetworkInteractorPayloads::handleNetworkInteractor));
        ComputerAccess.accept(registrar, NiGridClickPayload.TYPE, NiGridClickPayload.STREAM_CODEC,
                ComputerAccess.machine(NiGridClickPayload::host), NetworkInteractorPayloads::handleNiGridClick);
        ComputerAccess.accept(registrar, NiDepositPayload.TYPE, NiDepositPayload.STREAM_CODEC,
                ComputerAccess.machine(NiDepositPayload::host), NetworkInteractorPayloads::handleNiDeposit);
        ComputerAccess.accept(registrar, NiShiftInsertPayload.TYPE, NiShiftInsertPayload.STREAM_CODEC,
                ComputerAccess.machine(NiShiftInsertPayload::host), NetworkInteractorPayloads::handleNiShiftInsert);
        ComputerAccess.accept(registrar, RequestNiServersPayload.TYPE, RequestNiServersPayload.STREAM_CODEC,
                ComputerAccess.machine(RequestNiServersPayload::host), NetworkInteractorPayloads::handleRequestNiServers);
        ComputerAccess.accept(registrar, NiSelectPayload.TYPE, NiSelectPayload.STREAM_CODEC,
                ComputerAccess.machine(NiSelectPayload::host), NetworkInteractorPayloads::handleNiSelect);
        ComputerAccess.accept(registrar, NiCraftPayload.TYPE, NiCraftPayload.STREAM_CODEC,
                ComputerAccess.machine(NiCraftPayload::host), NetworkInteractorPayloads::handleNiCraft);
    }

    /** Sends the network's computers (Mainframe/Servers/PCs) to the open Network Interactor's advanced popup. */
    private static void handleRequestNiServers(final RequestNiServersPayload payload, final ServerPlayer player,
                                               final ServerLevel level) {
        final var host = niHost(player, level, payload.host(), payload.monitorPos());
        if (host == null || host.networkUuid() == null) {
            return;
        }
        PacketDistributor.sendToPlayer(player, collectComputers(level, payload.host(), host.networkUuid()));
    }

    /**
     * The Network Interactor's advanced request: pull from chosen source Servers into a chosen destination.
     * Reuses the same dispatch as the MC-NET terminal SELECT, and only the host resolution (niHost) differs.
     */
    private static void handleNiSelect(final NiSelectPayload payload, final ServerPlayer player,
                                       final ServerLevel level) {
        if (payload.quantity() <= 0L) {
            return;
        }
        final var host = niHost(player, level, payload.host(), payload.monitorPos());
        if (host == null || host.networkUuid() == null) {
            return;
        }
        final NetworkUuid net = host.networkUuid();
        final MainframeBlockEntity mainframe = resolveMainframe(level, net);
        if (mainframe == null) {
            return;
        }
        // Empty destKey lands in this computer's own storage (a plain SELECT); a key targets a Server/PC (a MOVE).
        final boolean toComputer = !payload.destKey().isEmpty();
        final Dest dest = resolveDest(host, level, net,
                toComputer ? TerminalSelectPayload.DEST_SERVER : TerminalSelectPayload.DEST_LOCAL,
                payload.destKey());
        if (dest == null) {
            return;
        }
        // Nothing comes from the server the items go to, so no table there has to let any go.
        final NodeUuid into = dest.move() ? dest.target() : null;
        final List<Released> released = new ArrayList<>();
        Set<NodeUuid> sources = payload.serverKeys().isEmpty() ? null
                : sourcesOf(level, mainframe, payload, into, released);
        if (into != null) {
            sources = sourcesWithout(level, net, sources, into);
            if (sources.isEmpty()) {
                return; // the only chosen source was the destination, nothing to move
            }
        }
        // The tables let their items go only for a request that is really made, and hold them again when none is.
        final DatabaseStore store = DatabaseStore.of(level.getServer());
        released.forEach(each -> each.letGo(mainframe, payload.key()));
        final long qty = Math.min(payload.quantity(), Integer.MAX_VALUE);
        final var op = dest.move()
                ? mainframe.networkOperations().move(payload.key(), qty, dest.handler(), dest.label(), sources)
                : mainframe.networkOperations().pull(payload.key(), qty, dest.handler(), dest.label(), sources);
        if (op == null) {
            released.forEach(each -> each.takeBack(mainframe, payload.key()));
        } else {
            op.setPriority(payload.priority());
            op.abortWhen(dest.gone()); // nothing more is taken out once the machine it lands in is gone
            op.onSettle(refresher(player, level, host));
        }
        if (!released.isEmpty()) {
            store.changed();
        }
    }

    /*
     * The servers an advanced request pulls from (computers/docs/design/databases.md): a server's key as it is; a
     * table on a server ({@code shop.ores|srv-3}) that server, with what the request takes of the item written into
     * {@code released}, which the table's hold has to let go before it is free to come; master's free stock on a
     * server just the server. The tables are taken in the order picked until the request has what it asked for, but
     * for those on {@code into}, the server the items go to.
     */
    private static Set<NodeUuid> sourcesOf(final ServerLevel level, final MainframeBlockEntity mainframe,
                                           final NiSelectPayload payload, @Nullable final NodeUuid into,
                                           final List<Released> released) {
        final NetworkUuid net = mainframe.networkUuid();
        final List<String> servers = new ArrayList<>();
        final Set<NodeUuid> nodes = new HashSet<>();
        final DatabaseStore store = DatabaseStore.of(level.getServer());
        final String kind = TableHolds.keyOf(payload.key(), level.registryAccess());
        long wanted = payload.quantity();
        for (final String source : payload.serverKeys()) {
            final int mark = source.indexOf(NiSelectPayload.TABLE_MARK);
            if (mark < 0) {
                servers.add(source);
                continue;
            }
            final String table = source.substring(0, mark);
            final NodeUuid server = nodeNamed(level, net, source.substring(mark + 1));
            if (server == null || server.equals(into)) {
                continue;
            }
            nodes.add(server);
            final int dot = table.indexOf('.');
            final Database database = dot < 0 ? null : store.named(net.value(), table.substring(0, dot));
            final DbTable held = database == null ? null : database.table(table.substring(dot + 1));
            if (held == null || !held.items() || wanted <= 0) {
                continue;
            }
            // A table picked on two of its servers has one hold, of which the first pick may have taken a part.
            final long already = released.stream().filter(each -> each.table() == held)
                    .mapToLong(Released::amount).sum();
            final long letGo = Math.min(wanted, TableHolds.heldOf(mainframe, database, held, kind) - already);
            if (letGo > 0) {
                released.add(new Released(database, held, letGo, kind, held.extras().get(kind)));
                wanted -= letGo;
            }
        }
        nodes.addAll(toNodes(servers));
        return nodes;
    }

    /* The node of the host named {@code hostname} on {@code net}, or null. */
    @Nullable
    private static NodeUuid nodeNamed(final ServerLevel level, final NetworkUuid net, final String hostname) {
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, net)) {
            if (host.hostname().equalsIgnoreCase(hostname)) {
                return host.node();
            }
        }
        return null;
    }

    private static void handleRequestNetworkInteractor(final RequestNetworkInteractorPayload payload,
                                                       final ServerPlayer player, final ServerLevel level) {
        if (!(Hosts.at(level, payload.host()) instanceof IOsHost computer)) {
            return;
        }
        /*
         * The whole snapshot holds the whole network's contents, so only a player at a monitor actually linked to
         * this host is sent it; anybody else the gate let through only sees the window on a monitor's face in the
         * world, and is sent what its glass shows.
         */
        if (niHost(player, level, payload.host(), payload.monitorPos()) != null) {
            sendNetworkInteractor(player, level, computer);
        } else {
            PacketDistributor.sendToPlayer(player, faceSnapshot(level, payload.host(), computer));
        }
    }

    /** What a monitor's face showing the Network Interactor is sent: the network's most held items and its status. */
    private static NetworkInteractorPayload faceSnapshot(final ServerLevel level, final IHostAddress host,
                                                         final IOsHost computer) {
        final NetworkUuid network = computer.networkUuid();
        final NetworkStorage room = network == null ? null : NetworkStorage.of(level, network);
        final List<NetworkItemEntry> most = room == null ? List.of() : room.query().entrySet().stream()
                .sorted(Map.Entry.<StorageKey, Long>comparingByValue().reversed())
                .limit(NetworkInteractorPayload.FACE_ENTRIES)
                .map(entry -> new NetworkItemEntry(entry.getKey(), entry.getValue())).toList();
        final int servers = computer instanceof IComputerTerminalHost terminal ? terminal.networkServerCount() : 0;
        final boolean online = network != null && resolveMainframe(level, network) != null;
        return new NetworkInteractorPayload(host, most, List.of(), online, room == null ? 0L : room.used(), servers,
                List.of(), List.of(), room == null ? 0L : room.capacity(), room == null ? 0L : room.usedMb(),
                room == null ? 0L : room.capacityMb());
    }

    /** Builds and sends a fresh Network Interactor snapshot (network grid, local grid, status, craft catalog). */
    public static void sendNetworkInteractor(final ServerPlayer player, final ServerLevel level,
            final IOsHost computer) {
        final NetworkUuid network = computer.networkUuid();
        // The whole network's items (Network Storage tab).
        List<NetworkItemEntry> networkItems = List.of();
        // Built once: it serves both the item grid and the room figures below.
        final NetworkStorage room = network == null ? null : NetworkStorage.of(level, network);
        /*
         * The gauge's used share, counted as the capacity is: a sum of every amount held counted a liquid's or a gas's
         * millibuckets as items, so a network holding a few tanks read as fuller than full.
         */
        final long usedItems = room == null ? 0L : room.used();
        if (room != null) {
            final NetworkSystem system = NetworkSystem.get(level);
            final Map<NodeUuid, Text> labels = new HashMap<>();
            // Every storage is read once, for the totals and for where each kind lives, which the details panel shows.
            final Map<StorageKey, Map<NodeUuid, Long>> held = room.heldWhere();
            final Map<StorageKey, Long> totals = new HashMap<>();
            held.forEach((key, on) -> totals.put(key, on.values().stream().mapToLong(Long::longValue).sum()));
            networkItems = NetworkItemEntry.ranked(totals, key -> held.get(key).entrySet().stream()
                    .limit(NetworkItemEntry.MAX_SHARES)
                    .map(share -> new NetworkItemEntry.StorageShare(labels.computeIfAbsent(share.getKey(),
                            node -> serverLabel(system, node)), share.getValue())).toList());
        }
        // This computer's own disks (Local Storage tab).
        List<NetworkItemEntry> localItems = List.of();
        int serverCount = 0;
        if (computer instanceof IComputerTerminalHost host) {
            localItems = NetworkItemEntry.ranked(host.localStore().view(), key -> List.of());
            serverCount = host.networkServerCount();
        }
        final boolean online = network != null && resolveMainframe(level, network) != null;
        final List<CraftCatalogPayload.Entry> crafts = buildCraftCatalog(level, network);
        final List<String> favourites = computer.console() == null ? List.of()
                : computer.console().settings().favourites();
        final IHostAddress at = computer instanceof BlockEntity machine ? Hosts.addressOf(machine)
                : IHostAddress.NOWHERE;
        PacketDistributor.sendToPlayer(player, new NetworkInteractorPayload(at,
                networkItems, localItems, online, usedItems, serverCount, crafts, favourites,
                room == null ? 0L : room.capacity(),
                room == null ? 0L : room.usedMb(), room == null ? 0L : room.capacityMb()));
    }

    /** A task that resends the snapshot, or does nothing when the host is not an operating-system host. */
    private static Runnable refresher(final ServerPlayer player, final ServerLevel level, final Object host) {
        if (host instanceof IOsHost computer) {
            return () -> sendNetworkInteractor(player, level, computer);
        }
        return () -> { };
    }

    /** A human label for a storage node in the details panel's per-server breakdown, such as where the block holding a
     *  server stands and its place there, or a generic label for a published Personal Computer (which has neither). */
    static Text serverLabel(final NetworkSystem system, final NodeUuid node) {
        return system.locationOf(node)
                .map(loc -> {
                    final BlockPos p = BlockPos.of(loc.rackPos());
                    return InteractorTexts.SERVER_AT.with(p.getX(), p.getY(), p.getZ(), loc.slot() + 1);
                })
                .orElse(InteractorTexts.PUBLISHED_PC.text());
    }

    private static void handleNiShiftInsert(final NiShiftInsertPayload payload, final ServerPlayer player,
                                            final ServerLevel level) {
        final var host = niHost(player, level, payload.host(), payload.monitorPos());
        if (host == null) {
            return;
        }
        worked(host);
        final int slot = payload.slot();
        if (slot < 0 || slot >= player.getInventory().getContainerSize()) {
            return;
        }
        // The whole stack as items, the way a chest takes a shift-click; a bucket goes in as a bucket.
        final DataHandoff.ISource source = DataHandoff.inventory(player, slot);
        final int amount = source.get().getCount();
        final Runnable refresh = refresher(player, level, host);
        if (payload.target() == NiShiftInsertPayload.TARGET_STORAGE) {
            if (DataHandoff.intoLocalStore(host.localStore(), player, source, amount, false)
                    == DataHandoff.Outcome.DEPOSITED) {
                refresh.run();
            }
            return;
        }
        // Network: push the stack into the network over ticks, returning any overflow to the player.
        if (host.networkUuid() == null) {
            return;
        }
        final MainframeBlockEntity mainframe = resolveMainframe(level, host.networkUuid());
        if (mainframe == null) {
            return;
        }
        DataHandoff.intoNetwork(mainframe, level, host.networkUuid(), player, source, amount, false,
                host.originLabel(MoveLabels.INTERACTOR), refresh);
    }

    private static void handleNiGridClick(final NiGridClickPayload payload, final ServerPlayer player,
                                          final ServerLevel level) {
        final var host = niHost(player, level, payload.host(), payload.monitorPos());
        if (host == null || payload.amount() <= 0L) {
            return;
        }
        worked(host);
        // Clamp the client-supplied amount so a spoofed packet cannot ask the dispatcher for Long.MAX.
        final long safeAmount = Math.min(payload.amount(), Integer.MAX_VALUE);
        final StorageKey key = payload.key();
        // Only the moves to and from the network need one; what a computer holds itself comes out without it.
        final boolean toOrFromNetwork = payload.mode() == NiGridClickPayload.MODE_NET_TO_LOCAL
                || payload.mode() == NiGridClickPayload.MODE_LOCAL_TO_NET;
        if (toOrFromNetwork && host.networkUuid() == null) {
            return;
        }
        if (payload.mode() == NiGridClickPayload.MODE_NET_TO_LOCAL) {
            // Pull from the network into this computer's local storage, exactly like the terminal SELECT.
            final MainframeBlockEntity mainframe = resolveMainframe(level, host.networkUuid());
            if (mainframe == null) {
                return;
            }
            final var op = mainframe.networkOperations().pull(key, safeAmount, host.localStorage(),
                    host.originLabel(MoveLabels.INTERACTOR));
            if (op != null) {
                op.setPriority(payload.priority());
                op.abortWhen(gone(host));
            }
            if (op != null) {
                op.onSettle(refresher(player, level, host));
            }
        } else if (payload.mode() == NiGridClickPayload.MODE_LOCAL_TO_NET) {
            // Upload from this computer's local storage into the network (Storage popup "TO NETWORK").
            final MainframeBlockEntity mainframe = resolveMainframe(level, host.networkUuid());
            if (mainframe == null) {
                return;
            }
            final long taken = host.localStore().extract(key,
                    Math.min(safeAmount, host.localStore().count(key)));
            if (taken <= 0L) {
                return;
            }
            final var op = mainframe.networkOperations().push(key, taken, host.originLabel(MoveLabels.INTERACTOR));
            if (op == null) {
                host.localStore().insert(key, taken); // no live dispatcher: put it straight back
                return;
            }
            op.setPriority(payload.priority());
            final NetworkUuid net = host.networkUuid();
            op.onSettle(() -> {
                // A machine broken or filled up meanwhile takes back none of it, or less: the network keeps the rest.
                final long leftover = op.leftover();
                final long back = leftover <= 0L || gone(host).getAsBoolean() ? 0L
                        : host.localStore().insert(key, leftover);
                InTransit.giveBack(level, net, key, leftover - back);
                refresher(player, level, host).run();
            });
        } else if (!key.isItem()) {
            return; // a fluid or chemical cannot be held in the inventory
        } else {
            // Withdraw from local storage into the player's inventory (terminal Storage-tab withdraw).
            final int maxStack = Math.max(1, key.stack(1).getMaxStackSize());
            final long want = Math.min(safeAmount, host.localStore().count(key));
            final long toWithdraw = Math.min(want, inventoryRoomFor(player, key, maxStack));
            if (toWithdraw > 0L) {
                long remaining = host.localStore().extract(key, toWithdraw);
                while (remaining > 0L) {
                    final int batch = (int) Math.min(remaining, maxStack);
                    final ItemStack out = key.stack(batch);
                    player.getInventory().add(out);
                    final int placed = batch - out.getCount();
                    remaining -= placed;
                    if (placed <= 0) {
                        break;
                    }
                }
                if (remaining > 0L) {
                    host.localStore().insert(key, remaining);
                }
            }
            refresher(player, level, host).run();
        }
    }

    /**
     * Deposits the player's held cursor stack into the network (Network tab) or the host's local
     * storage (Storage tab), the desktop equivalent of the MC-NET terminal's deposit. A left-click
     * pushes the whole stack; a right-click pushes one. Whatever does not fit is returned.
     */
    private static void handleNiDeposit(final NiDepositPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        final var host = niHost(player, level, payload.host(), payload.monitorPos());
        if (host == null) {
            return;
        }
        worked(host);
        /*
         * Left click deposits the whole stack as items; a right-click hands over ONE: one item, or what a
         * held container holds, and a held empty container over a fluid or chemical entry fills from it. A held
         * container of a liquid or a gas hands over what it holds on either click: a left click stored the bucket
         * itself, with its water in it, as an item.
         */
        final DataHandoff.ISource source = DataHandoff.cursor(player);
        final boolean one = !payload.whole() || DataContainers.holdsData(source.get());
        final int amount = one ? 1 : source.get().getCount();
        final boolean fill = one && payload.entry().isPresent()
                && DataContainers.canTake(source.get(), payload.entry().get());
        final Runnable refresh = refresher(player, level, host);
        if (payload.target() == NiDepositPayload.TARGET_STORAGE) {
            final DataHandoff.Outcome outcome = fill
                    ? DataHandoff.fillFromLocalStore(host.localStore(), player, source, payload.entry().get())
                    : DataHandoff.intoLocalStore(host.localStore(), player, source, amount, one);
            if (outcome == DataHandoff.Outcome.DEPOSITED || outcome == DataHandoff.Outcome.FILLED) {
                refresh.run();
            }
            return;
        }
        // Network: the handoff runs over ticks and the view refreshes when it settles.
        if (host.networkUuid() == null) {
            return;
        }
        final MainframeBlockEntity mainframe = resolveMainframe(level, host.networkUuid());
        if (mainframe == null) {
            return;
        }
        if (fill) {
            DataHandoff.fillFromNetwork(mainframe, level, host.networkUuid(), player, source,
                    payload.entry().get(), host.originLabel(MoveLabels.INTERACTOR), refresh);
        } else {
            DataHandoff.intoNetwork(mainframe, level, host.networkUuid(), player, source, amount, one,
                    host.originLabel(MoveLabels.INTERACTOR), refresh);
        }
    }

    private static void handleNiCraft(final NiCraftPayload payload, final ServerPlayer player,
                                      final ServerLevel level) {
        final var host = niHost(player, level, payload.host(), payload.monitorPos());
        if (host == null || host.networkUuid() == null || payload.amount() <= 0L) {
            return;
        }
        final MainframeBlockEntity mainframe = resolveMainframe(level, host.networkUuid());
        if (mainframe == null) {
            return;
        }
        // Clamp the client-supplied quantity so a spoofed packet cannot ask the dispatcher for Long.MAX.
        final long safeAmount = Math.max(1L, Math.min(payload.amount(), Integer.MAX_VALUE));
        final Runnable refreshNi = refresher(player, level, host);
        /*
         * The shared entry point runs a machine or multi-stage recipe directly, else plans a recursive
         * craft; refreshNi resends the Network Interactor now and again when the operation settles.
         */
        final var op = mainframe.networkOperations().craft(CraftRequest.of(payload.result(), safeAmount, true,
                host.originLabel(MoveLabels.INTERACTOR), refreshNi));
        // Nothing here makes it: a federated network that crafts for its orders does, or another mod's joined here.
        if (op == null && FederatedSupply.craftThere(mainframe, payload.result(), safeAmount) == null) {
            FederatedSupply.craftForeign(mainframe, payload.result(), safeAmount);
        }
        worked(host);
        refreshNi.run();
    }

    /*
     * The computer the player works at does its share of what it asks of the network, as a network's client does: it
     * sends the order and reads the items in or writes them out, which its processors show for the moment it takes.
     * The moving itself is the Mainframe's queues' work, which its own load shows.
     */
    private static void worked(final Object host) {
        if (host instanceof AbstractComputerBlockEntity machine) {
            machine.reportLoad(1.0);
        }
    }

    private static void handleNetworkInteractor(final NetworkInteractorPayload payload, final Player player) {
        NetworkInteractorApp.accept(payload);
    }

    /*
     * What an item table lets go of its hold for a request: how many of the kind {@code kind}, and what the table's own
     * columns say of it, which go with the last of a hold and come back with it.
     */
    private record Released(Database database, DbTable table, long amount, String kind,
                            @Nullable List<IqlValue> own) {

        void letGo(final MainframeBlockEntity mainframe, final StorageKey key) {
            TableHolds.give(mainframe, database, table, key, amount);
        }

        void takeBack(final MainframeBlockEntity mainframe, final StorageKey key) {
            if (TableHolds.take(mainframe, database, table, key, amount) > 0L && own != null) {
                table.extras().put(kind, own);
            }
        }
    }
}
