/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.database.TableHolds;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliRemote;
import dev.jstech.computers.program.iql.IIqlCondition;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.text.TextLists;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The data network a machine is on, as what runs on the machine reads it.
 *
 * <p>Every read comes from the index the network already keeps, so none of it submits an Operation or waits on
 * anything: whoever asks what the network holds is told in the same tick. A machine with no cable is not on a
 * network, and says so rather than pretending.
 */
@TextHolder
public final class NetworkReadService {

    /**
     * How many rows one read may gather. It is not a cap on the answer, which is why it is set far past any real
     * network: whoever asks for every kind of thing there is is handed all of them, and pays for all of them.
     */
    private static final int EVERYTHING = 1_000_000;

    /** How many ways of making a thing, and things it goes into, one answer names before it stops. */
    private static final int MOST_RECIPE_LINES = 12;
    /* The column of the operations table that names each Operation. */
    private static final String ID_COLUMN = "id";
    /* The class of device a network is reached through, as a system's drivers name it. */
    private static final String NETWORK = "network";

    /* The rows a query of the network's machines and Operations reads back; names and keywords are data. */
    private static final TextKey ON_SERVERS = TextKey.of("jsc.network.read.on_servers", "%s servers");

    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    /** The other machines of the network as the machine's shell reaches them. */
    private final ICliRemote remote;
    /** The network's work, for the rows a query asks of it: they belong to whoever owns the Operations. */
    private final OperationsService operations;

    public NetworkReadService(final IComputerTerminalHost terminal, final ServerLevel level,
                              final ICliRemote remote, final OperationsService operations) {
        this.terminal = terminal;
        this.level = level;
        this.remote = remote;
        this.operations = operations;
    }

    /** Whether the machine is on a network at all. */
    public boolean online() {
        // A player's system with no network driver has no network, whatever the cable says.
        return this.terminal.networkUuid() != null
                && (!(this.terminal instanceof IOsHost machine) || PlayerSystemService.drives(machine, NETWORK));
    }

    /** The short id of the network the machine is on, or {@code ""} when it is on none. */
    public String id() {
        final NetworkUuid net = this.terminal.networkUuid();
        return net == null ? "" : ShortId.of(net.asString());
    }

    /** The network the machine is on, by its short id, or null when it is on none. */
    @Nullable
    public String current() {
        final NetworkUuid net = this.terminal.networkUuid();
        return net == null ? null : ShortId.of(net.asString());
    }

    /** Whether the machine is itself the network's Mainframe, which is what gates the maintenance commands. */
    public boolean isMainframe() {
        return this.terminal.isMainframeHost();
    }

    /** The counts that describe the network at a glance: its servers, computers, kinds of thing and Mainframe. */
    public ICliComputer.NetSummary summary() {
        final NetworkUuid net = this.terminal.networkUuid();
        if (net == null) {
            return new ICliComputer.NetSummary(false, 0, 0, 0, 0, false);
        }
        final NetworkSystem system = NetworkSystem.get(this.level);
        final MainframeBlockEntity mainframe = this.mainframe(net);
        final int types = mainframe == null ? 0 : mainframe.networkIndex().catalogSize();
        return new ICliComputer.NetSummary(true, system.serversOf(net).size(),
                system.personalComputersOf(net).size(), system.subframesOf(net).size(), types, mainframe != null);
    }

    /** What the whole network holds and could hold, under the network's own short id. */
    public ICliComputer.ServerUse use() {
        final NetworkUuid net = this.terminal.networkUuid();
        if (net == null) {
            return new ICliComputer.ServerUse("", 0L, 0L);
        }
        final NetworkStorage storage = NetworkStorage.of(this.level, net);
        return new ICliComputer.ServerUse(this.id(), storage.used(), storage.capacity());
    }

    /** How much the network's servers can hold in all. */
    public long capacity() {
        return this.use().capacity();
    }

    /** How much the network's servers hold. */
    public long used() {
        return this.use().stored();
    }

    /** How much of an item the whole network holds, counting every server that has any. */
    public long total(final String item) {
        long sum = 0;
        for (final ICliComputer.Holding holding : this.find(item)) {
            sum += holding.quantity();
        }
        return sum;
    }

    /** Every kind of thing the network holds, by its English name, which is what a program is handed. */
    public List<String> types() {
        final List<String> names = new ArrayList<>();
        for (final ICliComputer.StoredItem item : this.everything()) {
            names.add(item.name().english());
        }
        return names;
    }

    /** Every kind of thing the network holds and how much of it, the most first. */
    public List<ICliComputer.StoredItem> everything() {
        return this.listed(null, "", EVERYTHING, false);
    }

    /*
     * The key a program's word stands for: an id as a player types one, or the English name the reads above hand a
     * program, which has spaces no id has; null when neither names anything held here.
     */
    @Nullable
    private StorageKey named(final String item) {
        final StorageKey key = StorageKey.byName(item);
        if (key != null || item == null) {
            return key;
        }
        for (final ICliComputer.StoredItem held : this.everything()) {
            if (held.name().english().equalsIgnoreCase(item)) {
                return StorageKey.byName(held.id());
            }
        }
        return null;
    }

    /**
     * The items table, item by item, filtered by a condition and scoped to one server by name: what the network holds,
     * but for what its tables of items hold apart.
     *
     * @param where  the condition an item has to meet, or null for every item
     * @param server a server name to scope the read to, or {@code ""} for the whole network
     * @param limit  the largest number of rows to hand back
     */
    public List<ICliComputer.StoredItem> query(@Nullable final IIqlCondition where, final String server,
                                               final int limit) {
        return this.listed(where, server, limit, true);
    }

    /* What the network holds, {@code masters} leaving out what its tables of items hold apart. */
    private List<ICliComputer.StoredItem> listed(@Nullable final IIqlCondition where, final String server,
                                                 final int limit, final boolean masters) {
        final NetworkUuid net = this.terminal.networkUuid();
        if (net == null) {
            return List.of();
        }
        /*
         * WHERE server=X scopes the read to that server; every other field is evaluated per item, so the
         * full condition (qty < 100, name contains "ore", damaged = true, ...) really filters now.
         */
        final String serverName = (server == null || server.isBlank())
                ? IIqlCondition.firstValue(where, "server")
                : server;
        final NetworkStorage storage;
        final String scopedServer;
        final NodeUuid scoped;
        if (serverName == null || serverName.isBlank()) {
            storage = NetworkStorage.of(this.level, net);
            scopedServer = "";
            scoped = null;
        } else {
            scoped = this.serverNamed(net, serverName);
            if (scoped == null) {
                return List.of(); // a WHERE server that names no server yields nothing
            }
            storage = NetworkStorage.ofServers(this.level, List.of(scoped));
            scopedServer = serverName;
        }
        /*
         * Filter by the condition, then sort by quantity and take the top rows: the limit applies after the
         * sort so the result is the largest holdings, not an arbitrary slice.
         */
        final Map<StorageKey, Long> stock = masters ? TableHolds.ofMaster(this.level, net, storage.query(), scoped)
                : storage.query();
        return stock.entrySet().stream()
                .filter(entry -> where == null
                        || where.matches(rowOf(entry.getKey(), entry.getValue(), scopedServer)))
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(Math.max(limit, 0))
                .map(entry -> new ICliComputer.StoredItem(GameText.of(entry.getKey().displayName()), entry.getValue(),
                        this.location(net, entry.getKey(), scopedServer), entry.getKey().registryId().toString()))
                .toList();
    }

    /** Where an item lives: the scoped server, the single server holding it, or "N servers" across the net. */
    private Text location(final NetworkUuid net, final StorageKey key, final String scopedServer) {
        if (!scopedServer.isEmpty()) {
            return Text.literal(scopedServer);
        }
        final Map<NodeUuid, Long> breakdown = NetworkStorage.of(this.level, net).breakdown(key);
        if (breakdown.size() == 1) {
            return Text.literal(NetworkLookup.serverLabel(this.level, breakdown.keySet().iterator().next()));
        }
        return ON_SERVERS.with(breakdown.size());
    }

    /** The server of this network that a name picks out, or null when no server carries that label. */
    @Nullable
    public NodeUuid serverNamed(final NetworkUuid net, final String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        for (final ServerNode server : NetworkSystem.get(this.level).serversOf(net)) {
            if (NetworkLookup.serverLabel(this.level, server.nodeUuid()).equalsIgnoreCase(name)) {
                return server.nodeUuid();
            }
        }
        return null;
    }

    /**
     * The fields a WHERE can test on an item row: item id, name, qty, server (scoped), damaged, durability, its first
     * tag and its enchantments. A read and an action read the same row, so a filter means the same thing in both.
     */
    static Function<String, String> rowOf(final StorageKey key, final long qty, final String scopedServer) {
        return field -> switch (field.toLowerCase(Locale.ROOT)) {
            case "item" -> itemPath(key);
            case "name" -> key.displayName().getString();
            case "qty", "count", "amount" -> Long.toString(qty);
            case "server" -> scopedServer;
            case "damaged" -> Boolean.toString(key.stack(1).isDamaged());
            case "durability" -> durabilityPercent(key);
            case "tag" -> IqlTables.firstTag(key.stack(1));
            case "enchant" -> IqlTables.enchantments(key.stack(1)).english();
            default -> null; // an unknown field makes its comparison false, so the row is excluded
        };
    }

    private static String itemPath(final StorageKey key) {
        return BuiltInRegistries.ITEM.getKey(key.item()).getPath();
    }

    private static String durabilityPercent(final StorageKey key) {
        final ItemStack stack = key.stack(1);
        if (!stack.isDamageableItem() || stack.getMaxDamage() == 0) {
            return "100";
        }
        return Long.toString(Math.round(
                100.0 * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage()));
    }

    /**
     * The rows of {@code object} with every column of the table, the WHERE kept to on any of them, sorted by
     * {@code orderBy} when there is one and at most {@code limit}: what a studio's grid shows.
     */
    public IqlTable queryTable(final String object, @Nullable final IIqlCondition where, final String server,
                               final int limit, final String orderBy, final boolean descending) {
        return IqlTables.read(this.level, this.terminal.networkUuid(), this.operations, object, where, server, limit,
                orderBy, descending);
    }

    /** Why a {@code QUERY} of {@code object} has nothing to answer; null when a table has that name. */
    @Nullable
    public Text tableProblem(final String object) {
        return IqlTables.problem(object);
    }

    /**
     * The rows a {@code QUERY <object>} asks of the network: {@code items} (what it holds), {@code servers},
     * {@code disks}, {@code operations}, {@code computers} and {@code recipes}. An object nothing answers reads as no
     * rows.
     *
     * @param object the name of what is being asked about
     * @param where  the condition a row has to meet, or null for every row
     * @param server a server name to scope the read to, or {@code ""} for the whole network
     * @param limit  the largest number of rows to hand back
     */
    public List<ICliComputer.StoredItem> queryObject(final String object, @Nullable final IIqlCondition where,
                                                     final String server, final int limit) {
        return switch (object.toLowerCase(Locale.ROOT)) {
            case "items", "*" -> this.query(where, server, limit); // '*' means every item, like SELECT *
            case IqlTables.STOCK -> this.listed(where, server, limit, false);
            case "servers" -> this.queryRows("servers", where, limit, "name", "used", "era");
            case "operations" -> this.queryRows("operations", where, limit, "item", "moved", "state");
            case "computers" -> this.queryRows("computers", where, limit, "name", null, "kind");
            case "recipes" -> this.queryRows("recipes", where, limit, "recipe", null, "where");
            case "disks" -> this.queryRows("disks", where, limit, "disk", "used", "server");
            case IqlTables.LOCAL_TABLE -> this.held(this.operations.heldHere(), where, limit);
            case "locks" -> this.held(this.locked(), where, limit);
            default -> this.listRows(object, where, limit);
        };
    }

    /*
     * A store's kinds as a listing, the largest first, named as the game shows them: what this computer holds, or what
     * is locked on the network. A WHERE reads them by the items table's columns.
     */
    private List<ICliComputer.StoredItem> held(final Map<StorageKey, Long> held, @Nullable final IIqlCondition where,
                                               final int limit) {
        return held.entrySet().stream()
                .filter(entry -> IqlTables.keeps(where, IqlTables.storedRow(entry.getKey(), entry.getValue())))
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(Math.max(limit, 0))
                .map(entry -> new ICliComputer.StoredItem(GameText.of(entry.getKey().displayName()), entry.getValue(),
                        Text.EMPTY, entry.getKey().registryId().toString()))
                .toList();
    }

    /* What is locked on this computer's network, as its Mainframe keeps it. */
    private Map<StorageKey, Long> locked() {
        final NetworkUuid net = this.terminal.networkUuid();
        final MainframeBlockEntity mainframe = net == null ? null : NetworkLookup.resolveMainframe(this.level, net);
        return mainframe == null ? Map.of() : mainframe.lockedTypes();
    }

    /*
     * The rows of the world events or of another mod's table as a listing: the first column names each row, and the
     * others follow it as "column value", so a Command Prompt shows every column of them.
     */
    private List<ICliComputer.StoredItem> listRows(final String object, @Nullable final IIqlCondition where,
                                                  final int limit) {
        final IqlTable table = this.queryTable(object, where, "", limit, "", false);
        if (table.isNone() || table.columns().isEmpty()) {
            return List.of();
        }
        final List<ICliComputer.StoredItem> out = new ArrayList<>(table.rows().size());
        for (final List<Text> row : table.rows()) {
            final List<Text> rest = new ArrayList<>();
            for (int column = 1; column < table.columns().size() && column < row.size(); column++) {
                rest.add(Text.literal(table.columns().get(column) + " " + row.get(column).english()));
            }
            out.add(new ICliComputer.StoredItem(row.get(0), 1L, TextLists.join(" · ", rest)));
        }
        return out;
    }

    /**
     * The rows of one of the network's tables as a listing, so a QUERY and a SELECT read an object through the same
     * columns and wording and a WHERE keeps the same rows in both: the name column is the row's name, the count
     * column (when the table has one, else every row counts as one) its quantity, and the detail column its detail.
     */
    private List<ICliComputer.StoredItem> queryRows(final String object, @Nullable final IIqlCondition where,
                                                    final int limit, final String nameColumn,
                                                    @Nullable final String countColumn, final String detailColumn) {
        final IqlTable table = this.queryTable(object, where, "", limit, "", false);
        final List<ICliComputer.StoredItem> out = new ArrayList<>(table.rows().size());
        for (int i = 0; i < table.rows().size(); i++) {
            // The operations table names each row by its id, which CANCEL, PAUSE and RETRY take; the others have none.
            out.add(new ICliComputer.StoredItem(table.cell(i, nameColumn),
                    countColumn == null ? 1L : parseCount(table.cell(i, countColumn).english()),
                    table.cell(i, detailColumn), table.cell(i, ID_COLUMN).english()));
        }
        return out;
    }

    private static long parseCount(final String text) {
        try {
            return Long.parseLong(text);
        } catch (final NumberFormatException notACount) {
            return 0L;
        }
    }

    /** Which servers hold an item, and how much each holds; a server holding none of it is left out. */
    public List<ICliComputer.Holding> find(final String item) {
        final NetworkUuid net = this.terminal.networkUuid();
        final StorageKey key = this.named(item);
        if (net == null || key == null) {
            return List.of();
        }
        final Map<NodeUuid, Long> perServer = NetworkStorage.of(this.level, net).breakdown(key);
        final List<ICliComputer.Holding> rows = new ArrayList<>();
        for (final Map.Entry<NodeUuid, Long> entry : perServer.entrySet()) {
            if (entry.getValue() > 0L) {
                rows.add(new ICliComputer.Holding(NetworkLookup.serverLabel(this.level, entry.getKey()),
                        entry.getValue()));
            }
        }
        return rows;
    }

    /**
     * What a name a player typed could stand for, best first.
     *
     * <p>What the network is holding is what the name is looked for in, so the count comes back with the name
     * and a listing of what fits reads as a listing of the network.
     */
    public List<ICliComputer.ItemMatch> matching(final String text) {
        final NetworkUuid net = this.terminal.networkUuid();
        final Map<StorageKey, Long> stored = net == null
                ? Map.of() : NetworkStorage.of(this.level, net).query();
        final List<ICliComputer.ItemMatch> out = new ArrayList<>();
        for (final StorageKey key : ItemNames.matching(text, stored)) {
            out.add(new ICliComputer.ItemMatch(key.registryId().toString(),
                    key.displayName().getString(), stored.getOrDefault(key, 0L)));
        }
        return out;
    }

    /**
     * The things the network holds whose id begins with {@code typed}, those it holds most of first and {@code most} at
     * most, each written as a command takes it: an item of the game's own by its name alone, everything else by its
     * whole id. It reads what a listing of the network reads, and looks at nothing the network does not hold.
     */
    public List<String> itemsBeginning(final String typed, final int most) {
        final NetworkUuid net = this.terminal.networkUuid();
        if (net == null) {
            return List.of();
        }
        final String wanted = typed.toLowerCase(Locale.ROOT);
        final boolean whole = wanted.indexOf(':') >= 0;
        final Map<String, Long> held = new HashMap<>();
        NetworkStorage.of(this.level, net).query().forEach((key, count) -> {
            final ResourceLocation id = key.registryId();
            final String name = !whole && key.isItem() && ResourceLocation.DEFAULT_NAMESPACE.equals(id.getNamespace())
                    ? id.getPath() : id.toString();
            if (count > 0L && name.startsWith(wanted)) {
                held.merge(name, count, Long::sum);
            }
        });
        return held.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .limit(most).map(Map.Entry::getKey).toList();
    }

    /** Everything known about one thing the network holds: where it is, what makes it, what it goes into. */
    public ICliComputer.ItemDetail itemDetail(final String id) {
        final NetworkUuid net = this.terminal.networkUuid();
        final StorageKey key = StorageKey.byName(id);
        if (net == null || key == null) {
            return new ICliComputer.ItemDetail("", id, 0L, List.of(), List.of(), List.of());
        }
        final NetworkStorage storage = NetworkStorage.of(this.level, net);
        final MainframeBlockEntity mainframe = this.mainframe(net);
        return new ICliComputer.ItemDetail(key.displayName().getString(), key.registryId().toString(),
                storage.count(key), this.find(id),
                ItemRecipes.madeBy(mainframe, key, MOST_RECIPE_LINES),
                ItemRecipes.usedIn(mainframe, key, MOST_RECIPE_LINES));
    }

    /** The network's servers, with what each holds and can hold. */
    public List<ICliComputer.ServerUse> servers() {
        final NetworkUuid net = this.terminal.networkUuid();
        if (net == null) {
            return List.of();
        }
        final NetworkStorage storage = NetworkStorage.of(this.level, net);
        final List<ICliComputer.ServerUse> rows = new ArrayList<>();
        for (final ServerNode server : NetworkSystem.get(this.level).serversOf(net)) {
            rows.add(new ICliComputer.ServerUse(NetworkLookup.serverLabel(this.level, server.nodeUuid()),
                    storage.usedOf(server.nodeUuid()), storage.capacityOf(server.nodeUuid())));
        }
        return rows;
    }

    /** The other computers the machine can reach on its network. */
    public List<ICliComputer.RemoteHost> computers() {
        return this.remote.reachableHosts();
    }

    /** The computer that name picks out, by its host name or by the name its owner gave it, or null. */
    @Nullable
    public ICliComputer.RemoteHost computer(final String name) {
        // No name picks out none, not the first computer its owner left unnamed.
        if (name == null || name.isBlank()) {
            return null;
        }
        for (final ICliComputer.RemoteHost host : this.remote.reachableHosts()) {
            if (host.hostname().equalsIgnoreCase(name) || host.name().equalsIgnoreCase(name)) {
                return host;
            }
        }
        return null;
    }

    /**
     * How much of an item the whole network holds, for the programs watching it: one count across the network's
     * stores, since nothing needs building for a number that is only added up. Off a network everything reads as
     * none, so a watch on a machine with no cable simply never goes off.
     */
    public long stock(final String item) {
        final NetworkUuid net = this.terminal.networkUuid();
        final StorageKey key = this.named(item);
        return net == null || key == null ? 0L : NetworkStorage.of(this.level, net).count(key);
    }

    /** The Mainframe of the network, or null when it has none running. */
    @Nullable
    private MainframeBlockEntity mainframe(@Nullable final NetworkUuid net) {
        if (net == null) {
            return null;
        }
        return NetworkSystem.get(this.level).mainframePositionOf(net)
                .map(pos -> Loaded.blockEntity(this.level, BlockPos.of(pos)) instanceof MainframeBlockEntity mf
                        ? mf : null)
                .orElse(null);
    }
}
