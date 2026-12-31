/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.block.IEraChassisBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.database.SystemTables;
import dev.jstech.computers.database.TableHolds;
import dev.jstech.computers.eventlog.NetworkWorldEvents;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.crafting.CraftPlaces;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IIqlCondition;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.rack.SeatedComputers;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.jstechseries.network.StateTable;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.text.TextLists;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.core.world.event.WorldEvent;
import dev.jstech.core.world.event.WorldEvents;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The tables of the network's language with every column they have: what the network holds, its servers, their
 * disks, its Operations, its recipes, its computers and the world events it sees, and after them the state tables of
 * other mods' machines on it ({@link IqlStateTables}). A read filters on any column, and on the few fields a table
 * keeps without showing them, sorts by any column and stops at its limit, so a WHERE, an ORDER BY and a LIMIT mean
 * the same thing on every table.
 */
@TextHolder
public final class IqlTables {

    /** What the network holds: the item, how many, where, its first tag and its enchantments. */
    public static final List<String> ITEMS = List.of("item", "qty", "server", "tag", "enchant");
    /** The servers: the name, what they hold, the room they have left and their age. */
    public static final List<String> SERVERS = List.of("name", "used", "free", "era");
    /**
     * The servers' disks: the disk, its server, its kind, how many items it holds and how many it has, and how many
     * more there is room for, which is less than the two leave where the server's system and files are on it too.
     */
    public static final List<String> DISKS = List.of("disk", "server", "tier", "size", "used", "free");
    /**
     * The Operations in flight, then the log: the id, the verb, the state, the item, how far it went, and the
     * statement it came from, typed or built.
     */
    public static final List<String> OPERATIONS = List.of("id", "verb", "state", "item", "moved", "requested",
            "priority", "by", "day", "query");
    /** The recipes the network's Crafting Computers hold: what they make, where, how, and the chance. */
    public static final List<String> RECIPES = List.of("recipe", "where", "machine", "chance");
    /** The computers on the network: the name, the kind, the age, whether it runs and its system. */
    public static final List<String> COMPUTERS = List.of("name", "kind", "era", "state", "os");
    /**
     * The world events the network sees: the kind, its name, whether it is coming or under way, and the minutes of the
     * world's clock until it begins and until it ends.
     */
    public static final List<String> EVENTS = List.of("event", "name", "state", "starts", "ends");
    /**
     * The power of the bays of the racks with a PDU (computers/docs/design/servers-and-racks.md): the server, the rack
     * unit it tops, what it draws from the line in watts, and whether its bay is switched on, which an UPDATE changes.
     */
    public static final List<String> POWER = List.of("server", "row", "watts", "on");
    /**
     * What the computer running the statement holds in its own storage, where a SELECT brings things and from where a
     * MOVE TO INVENTORY hands them over: the item, how many, its first tag and its enchantments.
     */
    public static final List<String> LOCAL = List.of("item", "qty", "tag", "enchant");
    /** What is locked on the network, which no Operation takes until it is unlocked: the item and how many. */
    public static final List<String> LOCKS = List.of("item", "qty", "tag", "enchant", "name", "owner", "left", "warm",
            "network");
    /**
     * The models the network knows (computers/docs/design/ai.md), a row a model file: its name, its architecture, how
     * many parameters it has and what it weighs on a disk in bytes, the window it reads at once in tokens, the file it
     * is, the machine whose disk keeps that file, and the machines that have it loaded in memory.
     */
    public static final List<String> MODELS = List.of("name", "kind", "parameters", "bytes", "window", "file", "host",
            "loaded");
    /** The table of the network's models. */
    public static final String MODELS_TABLE = "models";
    /** The table of what the computer asking holds, which a studio counts on the computer it runs on. */
    public static final String LOCAL_TABLE = "local";
    /**
     * What the engine reads to count an item by its name, no table a statement can write: everything the network holds,
     * the items table's rows with what the tables of items hold apart among them.
     */
    public static final String STOCK = "stock*";
    /**
     * The network's own tables, in the order a studio lists them, the ones describing it as an IQL server last; the
     * other mods' come after.
     */
    public static final List<String> TABLES = Stream.concat(Stream.of("items", "servers", "disks", "operations",
            "recipes", "computers", "events", "power", LOCAL_TABLE, "locks", MODELS_TABLE),
            SystemTables.NAMES.stream()).toList();
    /** The table of what the player typing at a prompt carries, which no network keeps: its columns. */
    public static final String INVENTORY_TABLE = "inventory";
    public static final List<String> INVENTORY_COLUMNS = List.of("item", "qty", "slot", "tag", "enchant");

    private static final TextKey ON_SERVERS = TextKey.of("jsc.iql.table.on_servers", "%s servers");
    private static final TextKey MAINFRAME = TextKey.of("jsc.iql.table.mainframe", "Mainframe");
    private static final TextKey SERVER = TextKey.of("jsc.iql.table.server", "Server");
    private static final TextKey SUPERCOMPUTER_NODE = TextKey.of("jsc.iql.table.supercomputer_node",
            "Supercomputer Node");
    private static final TextKey PERSONAL_COMPUTER = TextKey.of("jsc.iql.table.personal_computer",
            "Personal Computer");
    private static final TextKey CRAFTING_COMPUTER = TextKey.of("jsc.iql.table.crafting_computer",
            "Crafting Computer");
    private static final TextKey WAN_GATEWAY = TextKey.of("jsc.iql.table.wan_gateway", "WAN Gateway Computer");
    private static final TextKey MINING_COMPUTER = TextKey.of("jsc.iql.table.mining_computer", "Mining Computer");
    private static final TextKey RUNNING = TextKey.of("jsc.iql.table.running", "running");
    private static final TextKey OFF = TextKey.of("jsc.iql.table.off", "off");
    private static final TextKey BENCH = TextKey.of("jsc.iql.table.bench", "bench");
    private static final TextKey MACHINE = TextKey.of("jsc.iql.table.machine", "machine");
    private static final TextKey STAGES = TextKey.of("jsc.iql.table.stages", "stages");
    private static final TextKey COMING = TextKey.of("jsc.iql.table.coming", "coming");
    private static final TextKey UNDER_WAY = TextKey.of("jsc.iql.table.under_way", "under way");
    private static final TextKey NO_SUCH_TABLE = TextKey.of("jsc.iql.table.no_such_table", "No table is named %s");
    private static final TextKey INVENTORY_AT_PROMPT = TextKey.of("jsc.iql.table.inventory_at_prompt",
            "inventory is what the player typing at a prompt carries: QUERY it there");
    private static final TextKey SHARED_NAME = TextKey.of("jsc.iql.table.shared_name",
            "More than one table is named %s: write its id, one of %s");
    private static final TextKey NO_SUCH_STATE = TextKey.of("jsc.iql.table.no_such_state",
            "no Operation is ever %s: its state is one of %s");
    /* Every state the operations table writes of one, in the order an Operation may go through them. */
    private static final List<String> OPERATION_STATES = Stream.of(OperationRecord.STATUS_PENDING,
            OperationRecord.STATUS_PROCESSING, OperationRecord.STATUS_WAITING, OperationRecord.STATUS_RESOURCE_LOCKED,
            OperationRecord.STATUS_COMPLETED, OperationRecord.STATUS_PARTIAL, OperationRecord.STATUS_FAILED,
            OperationRecord.STATUS_DISCARDED).map(OperationRecord::statusName).toList();
    /** Ticks of the world's clock in one of its minutes. */
    private static final double TICKS_PER_MINUTE = 1_000.0 / 60.0;
    /* Ticks in one of the world's days, which the operations table's day counts. */
    private static final long TICKS_PER_DAY = 24_000L;
    /** The number a row is limited to when the caller asks for none. */
    private static final int MOST_ROWS = 4096;

    private IqlTables() {
    }

    /**
     * The rows of {@code object} on {@code network} with all its columns, the ones {@code where} keeps, sorted by
     * {@code orderBy} when there is one and at most {@code limit}; {@link IqlTable#NONE} for a name no table has.
     *
     * @param server a server's name to scope what is held to, or empty for the whole network
     */
    public static IqlTable read(final ServerLevel level, @Nullable final NetworkUuid network,
                                final OperationsService operations, final String object,
                                @Nullable final IIqlCondition where, final String server, final int limit,
                                final String orderBy, final boolean descending) {
        final String table = object.toLowerCase(Locale.ROOT);
        final List<String> columns = columnsOf(table);
        if (columns == null) {
            return IqlTable.NONE;
        }
        // Another mod's table heads its columns with their units; a WHERE and an ORDER BY name them without.
        final StateTable state = ownColumnsOf(table) == null ? IqlStateTables.find(table) : null;
        final List<String> headings = state == null ? columns : IqlStateTables.headingsOf(state);
        if (network == null) {
            return new IqlTable(headings, List.of());
        }
        final List<Map<String, Text>> rows = switch (table) {
            case "items", "*" -> items(level, network, server);
            case "servers" -> servers(level, network);
            case "disks" -> disks(level, network);
            case "operations" -> operations(level, network, operations);
            case "recipes" -> recipes(level, network);
            case "computers" -> computers(level, network);
            case "events" -> events(level, network);
            case "power" -> powerRows(level, network);
            case LOCAL_TABLE -> held(operations.heldHere());
            case "locks" -> locks(level, network);
            case MODELS_TABLE -> models(level, network);
            default -> SystemTables.columnsOf(table) != null ? SystemTables.rows(level, network, table)
                    : IqlStateTables.rows(level, network, state);
        };
        return shaped(columns, headings, rows, where, orderBy, descending, limit);
    }

    /**
     * {@code QUERY inventory}: what {@code player} carries, a row for each stack with the slot it is in, 0 to 8 being
     * the hotbar; only the player typing at a prompt has one, and nobody's is read for a script or a service.
     */
    public static IqlTable inventory(@Nullable final Player player, @Nullable final IIqlCondition where,
                                     final int limit, final String orderBy, final boolean descending) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        if (player != null) {
            final List<ItemStack> carried = player.getInventory().items;
            for (int slot = 0; slot < carried.size(); slot++) {
                final ItemStack stack = carried.get(slot);
                if (!stack.isEmpty()) {
                    final Map<String, Text> row = inventoryRow(stack);
                    row.put("slot", Text.literal(Integer.toString(slot)));
                    rows.add(row);
                }
            }
        }
        return shaped(INVENTORY_COLUMNS, INVENTORY_COLUMNS, rows, where, orderBy, descending, limit);
    }

    /** A stack the player carries as a row of the {@code inventory} table, which a WHERE reads. */
    public static Map<String, Text> inventoryRow(final ItemStack stack) {
        return stackRow(stack, BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath(), stack.getCount());
    }

    /** A row of {@code qty} of {@code key} held in a store, with the columns of the items table, for a WHERE. */
    public static Map<String, Text> storedRow(final StorageKey key, final long qty) {
        return stackRow(key.stack(1), key.registryId().getPath(), qty);
    }

    /**
     * {@code table}'s rows that {@code where} keeps, sorted by {@code orderBy} when there is one and at most
     * {@code limit}, each read by the table's own columns: what a QUERY of a view says after the view's name.
     */
    public static IqlTable narrowed(final IqlTable table, @Nullable final IIqlCondition where, final String orderBy,
                                    final boolean descending, final int limit) {
        final List<String> fields = table.columns().stream().map(column -> column.toLowerCase(Locale.ROOT)).toList();
        final List<Map<String, Text>> rows = new ArrayList<>(table.rows().size());
        for (final List<Text> cells : table.rows()) {
            final Map<String, Text> row = new LinkedHashMap<>();
            for (int column = 0; column < fields.size() && column < cells.size(); column++) {
                row.putIfAbsent(fields.get(column), cells.get(column));
            }
            rows.add(row);
        }
        return shaped(fields, table.columns(), rows, where, orderBy, descending, limit);
    }

    /** An Operation in flight as a row of the operations table, which a CANCEL's WHERE reads. */
    public static Map<String, Text> operationRow(final ICliComputer.ActiveOp op) {
        return operation(op.id(), op.type(), op.status(), Text.literal(op.item()), op.progress(), op.total(),
                op.priority());
    }

    /* The rows {@code where} keeps, sorted by {@code orderBy} when there is one, at most {@code limit}, as cells. */
    private static IqlTable shaped(final List<String> columns, final List<String> headings,
                                   final List<Map<String, Text>> rows, @Nullable final IIqlCondition where,
                                   @Nullable final String orderBy, final boolean descending, final int limit) {
        final List<Map<String, Text>> kept = new ArrayList<>();
        for (final Map<String, Text> row : rows) {
            if (keeps(where, row)) {
                kept.add(row);
            }
        }
        if (orderBy != null && !orderBy.isBlank()) {
            final String field = orderBy.toLowerCase(Locale.ROOT);
            final Comparator<Map<String, Text>> order = Comparator.comparing(row -> fieldOf(row, field),
                    IqlService::compareFields);
            kept.sort(descending ? order.reversed() : order);
        }
        final int most = limit > 0 ? limit : MOST_ROWS;
        final List<List<Text>> cells = new ArrayList<>(Math.min(most, kept.size()));
        for (final Map<String, Text> row : kept) {
            if (cells.size() >= most) {
                break;
            }
            final List<Text> line = new ArrayList<>(columns.size());
            for (final String column : columns) {
                line.add(row.getOrDefault(column, Text.EMPTY));
            }
            cells.add(line);
        }
        return new IqlTable(headings, cells);
    }

    /**
     * Why a {@code QUERY} of {@code object} has nothing to answer: no table has that name, or more than one other mod's
     * table has it; null when one table does.
     */
    @Nullable
    public static Text problem(final String object) {
        if (columnsOf(object) != null) {
            return null;
        }
        // Read where nobody is typing, a script or a studio's grid, the player's own table has nobody to read.
        if (INVENTORY_TABLE.equalsIgnoreCase(object)) {
            return INVENTORY_AT_PROMPT.text();
        }
        final List<ResourceLocation> sharing = IqlStateTables.sharing(object);
        if (!sharing.isEmpty()) {
            final List<Text> ids = new ArrayList<>(sharing.size());
            for (final ResourceLocation id : sharing) {
                ids.add(Text.literal(id.toString()));
            }
            return SHARED_NAME.with(object, TextLists.join(", ", ids));
        }
        return NO_SUCH_TABLE.with(object);
    }

    /**
     * Why {@code where} can keep no row of {@code object}: it asks the operations table for a state no Operation ever
     * has, which was answered as no rows with one running. Null for a WHERE that may keep some.
     */
    @Nullable
    public static Text problem(final String object, @Nullable final IIqlCondition where) {
        final String asked = "operations".equalsIgnoreCase(object) ? unknownState(where) : null;
        return asked == null ? null : NO_SUCH_STATE.with(asked, String.join(", ", OPERATION_STATES));
    }

    /** What {@code host} is, as the tables of the network's machines say it: a guest by the machine it runs in. */
    public static Text kindOf(final ServerLevel level, final NetworkHosts.Host host) {
        if (host.guest() != null) {
            return Text.literal(host.description());
        }
        if (host.block() instanceof AbstractServerHostBlockEntity) {
            return (NetworkSystem.get(level).clusterNode(host.node()).isPresent() ? SUPERCOMPUTER_NODE : SERVER)
                    .text();
        }
        return kindOf(host.block()).text();
    }

    /**
     * How many rows {@code table} holds on {@code network} now: what a studio's Object Explorer shows beside it. The
     * tables that are long and costly to read row by row are counted where they are kept instead.
     */
    public static int count(final ServerLevel level, final NetworkUuid network, final String table) {
        return switch (table.toLowerCase(Locale.ROOT)) {
            case "items" -> TableHolds.ofMaster(level, network, NetworkStorage.of(level, network).query(), null).size();
            case "servers" -> NetworkSystem.get(level).serversOf(network).size();
            case "disks" -> disks(level, network).size();
            case "operations" -> {
                final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
                yield mainframe == null ? 0 : mainframe.liveOperations().size()
                        + mainframe.recentOperations().size();
            }
            case "recipes" -> recipes(level, network).size();
            case "computers" -> computers(level, network).size();
            case "events" -> events(level, network).size();
            case "power" -> powerBays(level, network).size();
            case "locks" -> {
                final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
                yield mainframe == null ? 0 : mainframe.networkIndex().handLocks().all().size();
            }
            case MODELS_TABLE -> NeuralState.of(level.getServer()).models(network).size();
            // What a computer holds is counted on that computer; the network alone has no answer.
            case LOCAL_TABLE -> 0;
            default -> {
                if (SystemTables.columnsOf(table) != null) {
                    yield SystemTables.rows(level, network, table).size();
                }
                final StateTable state = IqlStateTables.find(table);
                yield state == null ? 0 : IqlStateTables.rows(level, network, state).size();
            }
        };
    }

    /**
     * The columns of the table {@code table} names, the network's own or another mod's, or null when no table has that
     * name.
     */
    @Nullable
    public static List<String> columnsOf(final String table) {
        final List<String> own = ownColumnsOf(table);
        return own != null ? own : IqlStateTables.columnsOf(table);
    }

    /* The columns of the network's own table {@code table} names, or null when none of them has that name. */
    @Nullable
    private static List<String> ownColumnsOf(final String table) {
        return switch (table.toLowerCase(Locale.ROOT)) {
            case "items", "*" -> ITEMS;
            case "servers" -> SERVERS;
            case "disks" -> DISKS;
            case "operations" -> OPERATIONS;
            case "recipes" -> RECIPES;
            case "computers" -> COMPUTERS;
            case "events" -> EVENTS;
            case "power" -> POWER;
            case LOCAL_TABLE -> LOCAL;
            case "locks" -> LOCKS;
            case MODELS_TABLE -> MODELS;
            default -> SystemTables.columnsOf(table);
        };
    }

    /** Whether {@code where} keeps {@code row}, as a WHERE reads a table's row: every row with no WHERE. */
    public static boolean keeps(@Nullable final IIqlCondition where, final Map<String, Text> row) {
        return where == null || where.matches(field -> fieldOf(row, field));
    }

    /**
     * Every bay of the network's racks with a PDU that holds one of its servers, or a node of its supercomputers, with
     * its row of the {@code power} table; what an UPDATE of the table switches.
     */
    public static List<PowerBay> powerBays(final ServerLevel level, final NetworkUuid network) {
        final List<PowerBay> bays = new ArrayList<>();
        for (final SeatedComputers.Seat seat : SeatedComputers.on(NetworkSystem.get(level), network)) {
            final IServerHost holder = seat.host(level);
            final int slot = seat.slot();
            if (holder == null || !holder.hasPdu()) {
                continue;
            }
            final boolean on = holder.bayPowerOn(slot);
            final Map<String, Text> row = new LinkedHashMap<>();
            row.put("server", Text.literal(NetworkLookup.serverLabel(level, seat.node())));
            row.put("row", Text.literal(Integer.toString(slot + 1)));
            row.put("watts", Text.literal(Long.toString((long) Math.ceil(
                    ServerRackBlockEntity.bayWatts(holder.buildIn(slot), on)))));
            row.put("on", (on ? IqlStateTables.YES : IqlStateTables.NO).text());
            bays.add(new PowerBay(holder, slot, row));
        }
        return bays;
    }

    /* The rows of the {@code power} table. */
    private static List<Map<String, Text>> powerRows(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final PowerBay bay : powerBays(level, network)) {
            rows.add(bay.row());
        }
        return rows;
    }

    /*
     * The world events the network sees now, those under way and then those coming, with the minutes of the world's
     * clock until each begins and ends.
     */
    private static List<Map<String, Text>> events(final ServerLevel level, final NetworkUuid network) {
        final long now = level.getGameTime();
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final WorldEvent event : WorldEvents.planned(level)) {
            final boolean underWay = NetworkWorldEvents.underWay(level, network, event, now);
            if (!underWay && !NetworkWorldEvents.coming(level, network, event, now)) {
                continue;
            }
            final Map<String, Text> row = new LinkedHashMap<>();
            row.put("event", Text.literal(event.type().toString()));
            row.put("name", WorldEvents.get(level, event.type()).map(type -> type.title().text())
                    .orElse(Text.literal(event.type().toString())));
            row.put("state", (underWay ? UNDER_WAY : COMING).text());
            row.put("starts", Text.literal(Long.toString(minutes(event.startsAt() - now))));
            row.put("ends", Text.literal(Long.toString(minutes(event.endsAt() - now))));
            rows.add(row);
        }
        return rows;
    }

    /* {@code ticks} as whole minutes of the world's clock, none for a time gone by. */
    private static long minutes(final long ticks) {
        return ticks <= 0 ? 0L : (long) Math.ceil(ticks / TICKS_PER_MINUTE);
    }

    /* A field of a row as a WHERE and an ORDER BY compare it: what it says in English, or null when it has none. */
    @Nullable
    private static String fieldOf(final Map<String, Text> row, final String field) {
        final Text value = row.get(field.toLowerCase(Locale.ROOT));
        return value == null ? null : value.english();
    }

    private static List<Map<String, Text>> items(final ServerLevel level, final NetworkUuid network,
                                                 final String server) {
        NodeUuid scope = null;
        if (!server.isEmpty()) {
            for (final ServerNode node : NetworkSystem.get(level).serversOf(network)) {
                if (NetworkLookup.serverLabel(level, node.nodeUuid()).equalsIgnoreCase(server)) {
                    scope = node.nodeUuid();
                }
            }
            if (scope == null) {
                return List.of();
            }
        }
        final NetworkStorage storage = scope == null ? NetworkStorage.of(level, network)
                : NetworkStorage.ofServers(level, List.of(scope));
        final NetworkStorage whole = NetworkStorage.of(level, network);
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> entry : TableHolds.ofMaster(level, network, storage.query(), scope)
                .entrySet()) {
            final StorageKey key = entry.getKey();
            final Map<String, Text> row = stackRow(key.stack(1), key.registryId().getPath(), entry.getValue());
            row.put("server", scope == null ? location(level, whole, key) : Text.literal(server));
            rows.add(row);
        }
        return rows;
    }

    /*
     * A row of what is held, as the items table and the inventory read it: what it is, how many, its first tag, its
     * enchantments, the name it shows, and how worn it is.
     */
    private static Map<String, Text> stackRow(final ItemStack stack, final String item, final long qty) {
        final Map<String, Text> row = new LinkedHashMap<>();
        row.put("item", Text.literal(item));
        row.put("qty", Text.literal(Long.toString(qty)));
        row.put("tag", Text.literal(firstTag(stack)));
        row.put("enchant", enchantments(stack));
        row.put("name", GameText.of(stack.getHoverName()));
        row.put("count", row.get("qty"));
        row.put("amount", row.get("qty"));
        row.put("damaged", Text.literal(Boolean.toString(stack.isDamaged())));
        row.put("durability", Text.literal(durability(stack)));
        return row;
    }

    private static List<Map<String, Text>> servers(final ServerLevel level, final NetworkUuid network) {
        final NetworkStorage storage = NetworkStorage.of(level, network);
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final ServerNode node : NetworkSystem.get(level).serversOf(network)) {
            final long used = storage.usedOf(node.nodeUuid());
            final long capacity = storage.capacityOf(node.nodeUuid());
            final Map<String, Text> row = new LinkedHashMap<>();
            row.put("name", Text.literal(NetworkLookup.serverLabel(level, node.nodeUuid())));
            row.put("used", Text.literal(Long.toString(used)));
            row.put("free", Text.literal(Long.toString(Math.max(0L, capacity - used))));
            final IServerHost holder = holderOf(level, node.nodeUuid());
            row.put("era", holder != null ? holder.hostEra().text() : Text.EMPTY);
            rows.add(row);
        }
        return rows;
    }

    private static List<Map<String, Text>> disks(final ServerLevel level, final NetworkUuid network) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final ServerNode node : NetworkSystem.get(level).serversOf(network)) {
            final IServerHost holder = holderOf(level, node.nodeUuid());
            final int slot = NetworkSystem.get(level).locationOf(node.nodeUuid()).map(at -> at.slot()).orElse(-1);
            if (holder == null || slot < 0) {
                continue;
            }
            final String label = NetworkLookup.serverLabel(level, node.nodeUuid());
            for (final ItemStack disk : holder.claimedDriveStacks(slot)) {
                if (!(HardwareRegistry.disk(disk) instanceof DiskSpec spec)) {
                    continue;
                }
                final Map<String, Text> row = new LinkedHashMap<>();
                row.put("disk", GameText.of(disk.getHoverName()));
                row.put("server", Text.literal(label));
                row.put("tier", Text.literal(spec.tier().name()));
                row.put("size", Text.literal(Long.toString(spec.capacityItems())));
                row.put("used", Text.literal(Long.toString(DriveVolumes.usedWeight(disk)
                        / StorageKey.MB_EQ_PER_ITEM)));
                // As the server's own df says it: its system and its files take room beside the items.
                row.put("free", Text.literal(Long.toString(OsDisks.systemDiskFreeWeight(disk)
                        / StorageKey.MB_EQ_PER_ITEM)));
                rows.add(row);
            }
        }
        return rows;
    }

    /* What a store holds, a row a kind, with the items table's columns but no server. */
    private static List<Map<String, Text>> held(final Map<StorageKey, Long> held) {
        final List<Map<String, Text>> rows = new ArrayList<>(held.size());
        for (final Map.Entry<StorageKey, Long> entry : held.entrySet()) {
            rows.add(storedRow(entry.getKey(), entry.getValue()));
        }
        return rows;
    }

    /*
     * What is locked on the network by hand, read where the Mainframe keeps it: a row for each lock, with its name, who
     * took it, the time it has left and what of it a copy keeps warm in memory.
     */
    private static List<Map<String, Text>> locks(final ServerLevel level, final NetworkUuid network) {
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        if (mainframe == null) {
            return List.of();
        }
        final HandLocks locks = mainframe.networkIndex().handLocks();
        final long now = level.getGameTime();
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final HandLocks.HandLock lock : locks.all()) {
            final Map<String, Text> row = storedRow(lock.key(), lock.amount());
            row.put("name", Text.literal(lock.name()));
            row.put("owner", Text.literal(lock.ownerName()));
            final long left = lock.ticksLeft(now);
            row.put("left", Text.literal(left == HandLocks.FOREVER ? "" : NeuralMachines.duration(left)));
            row.put("warm", Text.literal(Long.toString(locks.copies().warmOf(lock))));
            row.put("network", Text.literal(lock.forNetwork()));
            rows.add(row);
        }
        return rows;
    }

    /*
     * The network's models, a row a model file. Which machines have each in memory is read once for all of them, by
     * the model's id, rather than once a model.
     */
    private static List<Map<String, Text>> models(final ServerLevel level, final NetworkUuid network) {
        final NeuralState state = NeuralState.of(level.getServer());
        final Map<UUID, List<String>> loadedOn = new HashMap<>();
        for (final Map.Entry<NodeUuid, List<NeuralState.Loaded>> machine : state.allLoaded().entrySet()) {
            for (final NeuralState.Loaded loaded : machine.getValue()) {
                if (loaded.network().equals(network)) {
                    loadedOn.computeIfAbsent(loaded.model().id(), id -> new ArrayList<>())
                            .add(hostName(level, network, machine.getKey()));
                }
            }
        }
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final NeuralState.ModelEntry entry : state.models(network)) {
            final ModelFile model = entry.model();
            final Map<String, Text> row = new LinkedHashMap<>();
            row.put("name", Text.literal(model.name()));
            row.put("kind", Text.literal(model.architecture().serializedName()));
            row.put("parameters", Text.literal(Long.toString(model.parameters())));
            row.put("bytes", Text.literal(Long.toString(model.bytes())));
            row.put("window", Text.literal(Long.toString(model.window())));
            row.put("file", Text.literal(entry.path()));
            row.put("host", Text.literal(hostName(level, network, entry.via())));
            row.put("loaded", Text.literal(String.join(", ", loadedOn.getOrDefault(model.id(), List.of()))));
            rows.add(row);
        }
        return rows;
    }

    /* The name the machine {@code node} answers to on {@code network}, or its short id when it is not in reach. */
    private static String hostName(final ServerLevel level, final NetworkUuid network, final NodeUuid node) {
        return HostIndex.nodeOf(level, network, node).map(NetworkHosts.Host::hostname)
                .orElse(ShortId.of(node.asString()));
    }

    private static List<Map<String, Text>> operations(final ServerLevel level, final NetworkUuid network,
                                                      final OperationsService operations) {
        final List<Map<String, Text>> rows = new ArrayList<>();
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        // The statement each live Operation came from, by the id its row shows.
        final Map<String, String> statements = new LinkedHashMap<>();
        if (mainframe != null) {
            for (final OperationRecord live : mainframe.inFlightRecords()) {
                if (live.hasId()) {
                    statements.put(ShortId.of(live.id().toString()), live.statement());
                }
            }
        }
        final long today = level.getGameTime() / TICKS_PER_DAY;
        for (final ICliComputer.ActiveOp op : operations.list()) {
            final Map<String, Text> row = operationRow(op);
            row.put("by", Text.literal(op.by()));
            row.put("day", Text.literal(Long.toString(today)));
            row.put("query", Text.literal(statements.getOrDefault(op.id(), "")));
            rows.add(row);
        }
        if (mainframe != null) {
            for (final OperationRecord record : mainframe.recentOperations()) {
                final Map<String, Text> row = operation(record.hasId() ? ShortId.of(record.id().toString()) : "-",
                        OperationRecord.typeName(record.type()), OperationRecord.statusName(record.status()),
                        GameText.of(record.name()), record.moved(), record.requested(), record.priority().label());
                row.put("by", Text.literal(record.by()));
                row.put("day", Text.literal(Long.toString(record.settledAt() / TICKS_PER_DAY)));
                row.put("query", Text.literal(record.statement()));
                rows.add(row);
            }
        }
        return rows;
    }

    /* The state {@code where} asks an Operation to be in, or not, that is none of theirs; null when there is none. */
    @Nullable
    private static String unknownState(@Nullable final IIqlCondition where) {
        return switch (where) {
            case null -> null;
            case IIqlCondition.Comparison one -> ("state".equalsIgnoreCase(one.field())
                    || "status".equalsIgnoreCase(one.field()))
                    && (one.op() == IIqlCondition.Op.EQ || one.op() == IIqlCondition.Op.NEQ)
                    && !OPERATION_STATES.contains(one.value().toLowerCase(Locale.ROOT)) ? one.value() : null;
            case IIqlCondition.And both -> unknownStateOf(both.left(), both.right());
            case IIqlCondition.Or either -> unknownStateOf(either.left(), either.right());
            case IIqlCondition.Not not -> unknownState(not.inner());
        };
    }

    @Nullable
    private static String unknownStateOf(final IIqlCondition left, final IIqlCondition right) {
        final String first = unknownState(left);
        return first != null ? first : unknownState(right);
    }

    private static Map<String, Text> operation(final String id, final String verb, final String state,
                                               final Text item, final long moved, final long requested,
                                               final String priority) {
        final Map<String, Text> row = new LinkedHashMap<>();
        row.put("id", Text.literal(id));
        row.put("verb", Text.literal(verb));
        row.put("state", Text.literal(state.toLowerCase(Locale.ROOT)));
        // What a WHERE may call it too, as an item's quantity goes by more than one name.
        row.put("status", row.get("state"));
        row.put("item", item);
        row.put("moved", Text.literal(Long.toString(moved)));
        row.put("requested", Text.literal(Long.toString(requested)));
        row.put("priority", Text.literal(priority.toLowerCase(Locale.ROOT)));
        return row;
    }

    private static List<Map<String, Text>> recipes(final ServerLevel level, final NetworkUuid network) {
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        if (mainframe == null) {
            return List.of();
        }
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final BlockPos at : mainframe.craftingComputerPositions()) {
            if (!(Loaded.blockEntity(level, at) instanceof CraftingComputerBlockEntity computer)) {
                continue;
            }
            for (final CraftPlaces.Place place : CraftPlaces.of(computer, level).all()) {
                for (final NetworkRecipe recipe : place.recipes()) {
                    final Map<String, Text> row = new LinkedHashMap<>();
                    row.put("recipe", recipe.displayText());
                    row.put("where", Text.literal(computer.hostname()));
                    row.put("machine", (recipe.bench().isPresent() ? BENCH : recipe.multi().isPresent() ? STAGES
                            : MACHINE).text());
                    row.put("chance", Text.literal(Integer.toString(chanceOf(recipe))));
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    private static List<Map<String, Text>> computers(final ServerLevel level, final NetworkUuid network) {
        final NetworkSystem system = NetworkSystem.get(level);
        final List<Map<String, Text>> rows = new ArrayList<>();
        system.mainframePositionOf(network).ifPresent(pos -> {
            if (Loaded.blockEntity(level, BlockPos.of(pos)) instanceof MainframeBlockEntity mainframe) {
                rows.add(computer(mainframe));
            }
        });
        for (final SeatedComputers.Seat seat : SeatedComputers.on(system, network)) {
            final IServerHost holder = seat.host(level);
            final int slot = seat.slot();
            final Map<String, Text> row = new LinkedHashMap<>();
            row.put("name", Text.literal(NetworkLookup.serverLabel(level, seat.node())));
            row.put("kind", (seat.clusterNode() ? SUPERCOMPUTER_NODE : SERVER).text());
            row.put("era", holder != null ? holder.hostEra().text() : Text.EMPTY);
            row.put("state", (holder != null && holder.unitRunning(slot) ? RUNNING : OFF).text());
            // Each server's own system, not the one of the server its block's screen happens to show.
            final OsDef os = holder != null ? holder.asUnit(slot, holder::installedOs) : null;
            row.put("os", os == null ? Text.EMPTY : Text.literal(os.displayName()));
            rows.add(row);
        }
        for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(pc.pos())) instanceof AbstractComputerBlockEntity computer) {
                rows.add(computer(computer));
            }
        }
        for (final NetworkSystem.CraftingComputerNode cc : system.craftingComputersOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(cc.pos())) instanceof AbstractComputerBlockEntity computer) {
                rows.add(computer(computer));
            }
        }
        return rows;
    }

    /* What a computer that is a block of its own is: one on its network as a Personal Computer is named as it is. */
    private static TextKey kindOf(final BlockEntity computer) {
        return computer instanceof MainframeBlockEntity ? MAINFRAME
                : computer instanceof CraftingComputerBlockEntity ? CRAFTING_COMPUTER
                : computer instanceof WanGatewayBlockEntity ? WAN_GATEWAY
                : computer instanceof MiningComputerBlockEntity ? MINING_COMPUTER : PERSONAL_COMPUTER;
    }

    private static Map<String, Text> computer(final AbstractComputerBlockEntity computer) {
        final Map<String, Text> row = new LinkedHashMap<>();
        row.put("name", Text.literal(computer instanceof IComputerTerminalHost host ? host.hostname() : ""));
        row.put("kind", kindOf(computer).text());
        final Block block = computer.getBlockState().getBlock();
        row.put("era", block instanceof IEraChassisBlock chassis ? chassis.chassisEra().text() : Text.EMPTY);
        row.put("state", (computer.isRunning() ? RUNNING : OFF).text());
        final OsDef os = computer.installedOs();
        row.put("os", os == null ? Text.EMPTY : Text.literal(os.displayName()));
        return row;
    }

    /* Where an item lives: the one server holding it, or how many servers share it. */
    private static Text location(final ServerLevel level, final NetworkStorage storage, final StorageKey key) {
        final Map<NodeUuid, Long> breakdown = storage.breakdown(key);
        if (breakdown.size() == 1) {
            return Text.literal(NetworkLookup.serverLabel(level, breakdown.keySet().iterator().next()));
        }
        return ON_SERVERS.with(breakdown.size());
    }

    /** The item's tag a player most likely means: a common one first, then the rest in order; empty for none. */
    static String firstTag(final ItemStack stack) {
        final List<TagKey<Item>> tags = stack.getTags().sorted(Comparator.comparing(tag -> tag.location()
                .toString())).toList();
        for (final TagKey<Item> tag : tags) {
            if ("c".equals(tag.location().getNamespace())) {
                return tag.location().toString();
            }
        }
        return tags.isEmpty() ? "" : tags.get(0).location().toString();
    }

    /** The item's enchantments with their levels, the stored ones for a book, or empty text for none. */
    static Text enchantments(final ItemStack stack) {
        final ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        if (enchantments.isEmpty()) {
            return Text.EMPTY;
        }
        final List<Text> names = new ArrayList<>();
        for (final Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            names.add(GameText.of(Enchantment.getFullname(entry.getKey(), entry.getIntValue())));
        }
        return TextLists.join(", ", names);
    }

    private static String durability(final ItemStack stack) {
        if (!stack.isDamageableItem() || stack.getMaxDamage() == 0) {
            return "100";
        }
        return Long.toString(Math.round(100.0 * (stack.getMaxDamage() - stack.getDamageValue())
                / stack.getMaxDamage()));
    }

    /* A recipe's chance of its main output, in percent: always for a bench, the first output's for a machine. */
    private static int chanceOf(final NetworkRecipe recipe) {
        return recipe.proc().map(pattern -> pattern.outputs().isEmpty() ? 100
                : pattern.outputs().get(0).chancePercent()).orElse(100);
    }

    /* The block holding the server {@code node}, a rack or a Floor Server, or null when none is loaded. */
    @Nullable
    private static IServerHost holderOf(final ServerLevel level, final NodeUuid node) {
        return NetworkSystem.get(level).locationOf(node)
                .map(at -> Loaded.blockEntity(level, BlockPos.of(at.rackPos())) instanceof IServerHost holder
                        ? holder : null)
                .orElse(null);
    }

    /**
     * A bay of a rack with a PDU, as the {@code power} table shows it.
     *
     * @param holder the rack it is in
     * @param slot   the rack unit its server tops, from 0
     * @param row    its row of the table
     */
    public record PowerBay(IServerHost holder, int slot, Map<String, Text> row) {
    }
}
