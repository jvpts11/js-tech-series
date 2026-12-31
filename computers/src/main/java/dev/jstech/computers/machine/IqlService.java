/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.backup.BackupJob;
import dev.jstech.computers.backup.BackupService;
import dev.jstech.computers.backup.BackupTexts;
import dev.jstech.computers.backup.LossCause;
import dev.jstech.computers.backup.NetworkLosses;
import dev.jstech.computers.block.part.NamedBus;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.DatabaseTexts;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.engine.EngineRole;
import dev.jstech.computers.engine.EngineVerb;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.NetworkOperationsService;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.Ipv4;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.HeldItems;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkInsertOperation;
import dev.jstech.computers.operation.NetworkSelectOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.IqlRedstoneSetter;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.ConnectionString;
import dev.jstech.computers.program.iql.IIqlCondition;
import dev.jstech.computers.program.iql.IIqlRequest;
import dev.jstech.computers.program.iql.IIqlView;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlOptions;
import dev.jstech.computers.program.iql.IqlRedstoneStatement;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.program.iql.IqlUpdate;
import dev.jstech.computers.program.iql.IqlVerb;
import dev.jstech.computers.storage.ExternalDataPort;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.storage.StoreSink;
import dev.jstech.computers.supercomputer.ParallelQueries;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.workshop.UpdateAction;
import dev.jstech.computers.workshop.UpdateDoor;
import dev.jstech.computers.workshop.UpdateRequest;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.text.TextLists;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The network's own language, as what runs on one of its computers speaks it.
 *
 * <p>A statement goes through the network's door to the engine running on its Mainframe, exactly as it would from
 * the prompt or the management studio, and is answered in that engine's dialect. The core of the language, which
 * every engine accepts, is carried out here as the door's verbs: a SELECT is a pull, an INSERT a push, a MOVE a move
 * and a DELETE an export, so it means the same whichever engine runs. A statement of the network's second layer (a
 * view, a procedure) needs an engine that keeps them.
 */
@TextHolder
public final class IqlService {

    /** How many rows one query may bring back, the same as the studio's default page. */
    private static final int ROW_LIMIT = 4096;

    /** Safety cap on how many item types a single {@code *} statement expands to. */
    private static final int MAX_WILDCARD_TYPES = 256;

    /* A number as a person writes one: digits, a sign before them and a point among them, nothing else. */
    private static final Pattern PLAIN_NUMBER = Pattern.compile("-?\\d+(\\.\\d+)?");

    /* What a connection string may call the network's Mainframe, whatever its hostname. */
    private static final String OWN_MAINFRAME = "mainframe";

    private static final TextKey LIMIT_CAPPED =
            TextKey.of("jsc.service.iql.limit_capped", "%s item types were shown");
    private static final TextKey CONNECT_NO_SERVER = TextKey.of("jsc.service.iql.connect_no_server",
            "%s is not this network's Mainframe, which is %s: a connection reaches the engine of the network it is on");
    /** A result and a second line under it. */
    private static final TextKey WITH_NOTE = TextKey.of("jsc.service.iql.with_note", "%s\n%s");
    private static final TextKey TYPES_ONE = TextKey.of("jsc.service.iql.types_one", "%s item type");
    private static final TextKey TYPES_MANY = TextKey.of("jsc.service.iql.types_many", "%s item types");
    /** How much of what: a count, or the word for all, and the item's name. */
    private static final TextKey AMOUNT = TextKey.of("jsc.service.iql.amount", "%s %s");
    private static final TextKey NO_SERVER = TextKey.of("jsc.service.iql.no_server", "no server named '%s'");
    private static final TextKey NOTHING_TO_SELECT =
            TextKey.of("jsc.service.iql.nothing_to_select", "nothing to select");
    private static final TextKey SELECT_QUEUED =
            TextKey.of("jsc.service.iql.select_queued", "SELECT queued: %s -> local storage");
    private static final TextKey SELECT_QUEUED_FROM =
            TextKey.of("jsc.service.iql.select_queued_from", "SELECT queued: %s from %s -> local storage");
    private static final TextKey NO_BUS = TextKey.of("jsc.service.iql.no_bus", "no bus named '%s'");
    /** Nothing for a verb to do, the verb written the way the statement wrote it, in small letters. */
    private static final TextKey NOTHING_TO = TextKey.of("jsc.service.iql.nothing_to", "nothing to %s");
    private static final TextKey QUEUED = TextKey.of("jsc.service.iql.queued", "%s queued: %s");
    private static final TextKey NO_HOST = TextKey.of("jsc.service.iql.no_host",
            "the network has no running Mainframe to host the Midsoft IQL Server");
    private static final TextKey STARTED = TextKey.of("jsc.service.iql.started", "Midsoft IQL Server started");
    private static final TextKey ALREADY_RUNNING =
            TextKey.of("jsc.service.iql.already_running", "the Midsoft IQL Server is already running");
    private static final TextKey NOT_INSTALLED =
            TextKey.of("jsc.service.iql.not_installed", "the Midsoft IQL Server is not installed");
    private static final TextKey STOPPED = TextKey.of("jsc.service.iql.stopped", "Midsoft IQL Server stopped");
    private static final TextKey ALREADY_STOPPED =
            TextKey.of("jsc.service.iql.already_stopped", "the Midsoft IQL Server is already stopped");
    private static final TextKey STATUS = TextKey.of("jsc.service.iql.status", "Midsoft IQL Server: %s");
    private static final TextKey ROLE_NOT_MAINFRAME = TextKey.of("jsc.service.iql.role_not_mainframe",
            "only a Mainframe's engine plays a role on the network");
    private static final TextKey ROLE_IS = TextKey.of("jsc.service.iql.role_is", "this Mainframe's engine plays %s");
    private static final TextKey ROLE_SET = TextKey.of("jsc.service.iql.role_set",
            "this Mainframe's engine now plays %s");
    private static final TextKey ROLE_ALREADY = TextKey.of("jsc.service.iql.role_already",
            "this Mainframe's engine already plays %s");
    private static final TextKey ROLE_MADE_TO_LEND = TextKey.of("jsc.service.iql.role_made_to_lend",
            "a Subframe changes its part by itself: it lends, and runs the network only while its Mainframe is gone");
    private static final TextKey STATE_NOT_INSTALLED =
            TextKey.of("jsc.service.iql.state.not_installed", "not installed");
    private static final TextKey STATE_RUNNING = TextKey.of("jsc.service.iql.state.running", "running");
    private static final TextKey STATE_STOPPED = TextKey.of("jsc.service.iql.state.stopped", "stopped");
    private static final TextKey NO_SERVER_OR_BUS =
            TextKey.of("jsc.service.iql.no_server_or_bus", "no server or bus named '%s'");
    private static final TextKey DESTINATION_UNAVAILABLE =
            TextKey.of("jsc.service.iql.destination_unavailable", "the destination server is unavailable");
    private static final TextKey DESTINATION_OFF =
            TextKey.of("jsc.service.iql.destination_off", "%s is switched off");
    private static final TextKey DESTINATION_BARE = TextKey.of("jsc.service.iql.destination_bare",
            "%s has no system, so it keeps nothing for the network: install one on it first");
    private static final TextKey DESTINATION_NO_DISKS = TextKey.of("jsc.service.iql.destination_no_disks",
            "%s has no disk that keeps items for the network");
    private static final TextKey DESTINATION_FULL =
            TextKey.of("jsc.service.iql.destination_full", "%s is full");
    private static final TextKey MOVE_FAILED = TextKey.of("jsc.service.iql.move_failed", "could not start the MOVE");
    private static final TextKey MOVE_QUEUED = TextKey.of("jsc.service.iql.move_queued", "MOVE queued: %s %s -> %s");
    private static final TextKey BUS_TOUCHES_NOTHING =
            TextKey.of("jsc.service.iql.bus_touches_nothing", "the bus '%s' touches no inventory");
    private static final TextKey NOTHING_TO_MOVE = TextKey.of("jsc.service.iql.nothing_to_move", "nothing to move");
    private static final TextKey NOTHING_TO_IMPORT =
            TextKey.of("jsc.service.iql.nothing_to_import", "nothing to import");
    private static final TextKey NOTHING_TO_MOVE_TO =
            TextKey.of("jsc.service.iql.nothing_to_move_to", "nothing to move to %s");
    private static final TextKey MOVE_TO_BUS_QUEUED =
            TextKey.of("jsc.service.iql.move_to_bus_queued", "MOVE queued: %s -> %s");
    private static final TextKey NOTHING_TO_IMPORT_FROM =
            TextKey.of("jsc.service.iql.nothing_to_import_from", "nothing to import from %s");
    private static final TextKey IMPORT_QUEUED =
            TextKey.of("jsc.service.iql.import_queued", "MOVE queued: import from %s");
    private static final TextKey READ_IS_NO_OPERATION =
            TextKey.of("jsc.service.iql.read_is_no_operation", "a read does not run as an operation");
    private static final TextKey INVENTORY_NEEDS_PLAYER = TextKey.of("jsc.service.iql.inventory_needs_player",
            "only the player typing at a prompt has an inventory to take from or hand to; a script or a job has none");
    /** The verbs whose item may be written as the game shows it. */
    private static final Set<IqlVerb> NAMED_ITEM_VERBS = EnumSet.of(IqlVerb.SELECT, IqlVerb.INSERT, IqlVerb.DELETE,
            IqlVerb.DROP, IqlVerb.MOVE, IqlVerb.CRAFT, IqlVerb.LOCK, IqlVerb.UNLOCK, IqlVerb.UPDATE, IqlVerb.SEND,
            IqlVerb.RECEIVE);
    /* The names a MOVE beside a bus gives the network as a whole: its catalogue's, or the plain word. */
    private static final Set<String> WHOLE_NETWORK = Set.of("items", RowRunner.MASTER, RowRunner.MASTER + ".items",
            "network");
    private static final TextKey NO_SUCH_LOCK = TextKey.of("jsc.service.iql.no_such_lock",
            "no lock called %s holds anything on this network");
    private static final TextKey SEVERAL_NAMED = TextKey.of("jsc.service.iql.several_named",
            "several things go by the name %s: write the id of the one you mean, one of %s");
    private static final TextKey ONLY_IQL =
            TextKey.of("jsc.service.iql.only_iql", "%s: only .iql files can be run (got .%s)");
    private static final TextKey NO_EXTENSION = TextKey.of("jsc.service.iql.no_extension", "<none>");
    private static final TextKey NOTHING_TO_RUN_IN =
            TextKey.of("jsc.service.iql.nothing_to_run_in", "%s: nothing to run");
    private static final TextKey NOTHING_TO_RUN = TextKey.of("jsc.service.iql.nothing_to_run", "nothing to run");
    private static final TextKey NOTHING_TO_UPDATE =
            TextKey.of("jsc.service.iql.nothing_to_update", "the network holds no %s");
    private static final TextKey UPDATE_FAILED =
            TextKey.of("jsc.service.iql.update_failed", "could not start the UPDATE");
    /** How much of what, and the action the card was set to, as the statement wrote it. */
    private static final TextKey UPDATE_QUEUED =
            TextKey.of("jsc.service.iql.update_queued", "UPDATE queued: %s %s, SET %s");
    /** The same, and the second item it is worked with, which is used up. */
    private static final TextKey UPDATE_QUEUED_WITH =
            TextKey.of("jsc.service.iql.update_queued_with", "%s WITH %s");
    private static final TextKey WITH_ENCHANTMENTS =
            TextKey.of("jsc.service.iql.with_enchantments", "%s (%s)");
    private static final TextKey NO_ENCHANTMENT = TextKey.of("jsc.service.iql.no_enchantment", "no enchantment");
    private static final TextKey WHICH_SECOND = TextKey.of("jsc.service.iql.which_second",
            "the network holds more than one kind of %s: %s. Say which in quotes after it, as in WITH %s 'Sharpness'");

    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    /** The machine's drives, for reading a file of statements. */
    private final FileService files;
    /** The work a statement asks of the network, which is the same work the prompt asks for. */
    private final OperationsService operations;
    /** The network a statement reads, for the servers it names and the rows a query brings back. */
    private final NetworkReadService network;
    /** The statements that reach beyond this network, and a LOCK with its name and time. */
    private final IqlReach reach;

    public IqlService(final IComputerTerminalHost terminal, final ServerLevel level, final FileService files,
                      final OperationsService operations, final NetworkReadService network) {
        this.terminal = terminal;
        this.level = level;
        this.files = files;
        this.operations = operations;
        this.network = network;
        this.reach = new IqlReach(terminal, level, network, operations, this::serverSink);
    }

    /**
     * The keys a statement targets: a single resolved item, or every item type in scope (the whole network, or one
     * server) when the item is the {@code *} wildcard, capped at {@link #MAX_WILDCARD_TYPES}.
     */
    public List<StorageKey> keysFor(final String item, @Nullable final NodeUuid scopeServer) {
        if (IqlOperation.ANY_ITEM.equals(item)) {
            final NetworkUuid net = this.terminal.networkUuid();
            if (net == null) {
                return List.of();
            }
            final NetworkStorage storage = scopeServer == null
                    ? NetworkStorage.of(this.level, net)
                    : NetworkStorage.ofServers(this.level, List.of(scopeServer));
            return storage.query().keySet().stream().limit(MAX_WILDCARD_TYPES).toList();
        }
        final StorageKey key = StorageKey.byName(item);
        return key == null ? List.of() : List.of(key);
    }

    /**
     * The keys an action touches, its {@code WHERE}, {@code ORDER BY} and {@code LIMIT} taken into account. Without
     * them it is {@link #keysFor(String, NodeUuid)}. With them, every variant the network holds of the item (every
     * item, for {@code *}) is a row: the {@code WHERE} keeps the ones it matches (a damaged tool, a name), the
     * {@code ORDER BY} sorts them and the {@code LIMIT} takes the first ones, so the action moves exactly those.
     */
    public List<StorageKey> keysFor(final IqlOperation op, @Nullable final NodeUuid scopeServer) {
        final NetworkUuid net = this.terminal.networkUuid();
        if (!narrows(op) || net == null) {
            return this.keysFor(op.item(), scopeServer);
        }
        final StorageKey named = op.isAnyItem() ? null : StorageKey.byName(op.item());
        if (!op.isAnyItem() && named == null) {
            return List.of();
        }
        final NetworkStorage storage = scopeServer == null
                ? NetworkStorage.of(this.level, net)
                : NetworkStorage.ofServers(this.level, List.of(scopeServer));
        return touched(op, storage.query(), named,
                scopeServer == null ? "" : NetworkLookup.serverLabel(this.level, scopeServer));
    }

    /**
     * Whether a hold called {@code name} is one a composed Operation took for itself as it ran. Only the Operation lets
     * it go, and an Operation ends with its Mainframe, so such a hold is never kept past it.
     */
    public static boolean heldByAnOperation(final String name) {
        return ComposedRun.ownHold(name);
    }

    /**
     * Orders two values of a field the way a person reads them: numbers by their size, before every word, and words
     * regardless of case. A field the row does not have sorts after every value it does have. One order for any mix
     * of values, so a column of numbers and words sorts the same way every time.
     */
    public static int compareFields(@Nullable final String a, @Nullable final String b) {
        if (a == null || b == null) {
            return a == null ? (b == null ? 0 : 1) : -1;
        }
        final boolean aNumber = PLAIN_NUMBER.matcher(a).matches();
        final boolean bNumber = PLAIN_NUMBER.matcher(b).matches();
        if (aNumber && bNumber) {
            return Double.compare(Double.parseDouble(a), Double.parseDouble(b));
        }
        if (aNumber != bNumber) {
            return aNumber ? -1 : 1;
        }
        return a.compareToIgnoreCase(b);
    }

    /**
     * Whether an explicit {@code LIMIT} asked for more item types than one statement handles, and the statement was
     * cut at the cap, so the player must be told that fewer rows than asked for were acted on.
     */
    public static boolean isLimitCapped(final int limit, final int keyCount) {
        return limit > MAX_WILDCARD_TYPES && keyCount >= MAX_WILDCARD_TYPES;
    }

    /** How a statement reads back: "N item types" for a {@code *}, else "qty item". */
    public static Text describe(final IqlOperation op, final List<StorageKey> keys) {
        if (op.isAnyItem()) {
            return (keys.size() == 1 ? TYPES_ONE : TYPES_MANY).with(keys.size());
        }
        return AMOUNT.with(OperationsService.qtyLabel(op.quantity()), keys.get(0).displayName().getString());
    }

    /*
     * The kinds among {@code held}, what a place holds, that {@code op} touches: every variant of {@code named}, or
     * every kind for a {@code *} (null), the WHERE keeping the ones it matches, the ORDER BY sorting them and the
     * LIMIT taking the first ones. One rule for whatever the place is: the network, one server, a bus's inventory.
     */
    private static List<StorageKey> touched(final IqlOperation op, final Map<StorageKey, Long> held,
                                            @Nullable final StorageKey named, final String server) {
        final List<Map.Entry<StorageKey, Long>> rows = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> entry : held.entrySet()) {
            final StorageKey key = entry.getKey();
            final boolean sameItem = named == null || (key.isItem() && named.isItem() ? key.item() == named.item()
                    : key.kind() == named.kind() && key.registryId().equals(named.registryId()));
            if (sameItem && (op.where() == null
                    || op.where().matches(NetworkReadService.rowOf(key, entry.getValue(), server)))) {
                rows.add(entry);
            }
        }
        if (!op.orderBy().isEmpty()) {
            sortByField(rows, op, server);
        }
        final int cap = op.limit() > 0 ? Math.min(op.limit(), MAX_WILDCARD_TYPES) : MAX_WILDCARD_TYPES;
        return rows.stream().limit(cap).map(Map.Entry::getKey).toList();
    }

    /* Whether {@code op} says which of what a place holds it touches, beyond the item it names. */
    private static boolean narrows(final IqlOperation op) {
        return op.where() != null || !op.orderBy().isEmpty() || op.limit() > 0;
    }

    /** The result line of a queued statement, with a second line when its LIMIT was cut at the item type cap. */
    private static Text queuedLine(final Text line, final IqlOperation op, final List<StorageKey> keys) {
        return isLimitCapped(op.limit(), keys.size())
                ? WITH_NOTE.with(line, LIMIT_CAPPED.with(MAX_WILDCARD_TYPES)) : line;
    }

    /** Applies the statement's {@code PRIORITY} to a freshly submitted Operation; a null submission passes through. */
    @Nullable
    public static <T extends INetworkOperation> T prioritize(@Nullable final T operation,
                                                             final IqlOperation statement) {
        if (operation != null) {
            operation.setPriority(statement.priority());
        }
        return operation;
    }

    /**
     * Runs a SELECT: it pulls from the whole network, and {@code SELECT ... FROM <server>} is a move scoped to that
     * server, both landing in this machine's own storage.
     */
    public ICliComputer.OpResult select(final IqlOperation op) {
        final NetworkUuid net = this.terminal.networkUuid();
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null || net == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        NodeUuid from = null;
        if (op.hasFrom()) {
            from = this.network.serverNamed(net, op.from());
            if (from == null) {
                return ICliComputer.OpResult.fail(NO_SERVER.with(op.from()));
            }
        }
        final List<StorageKey> keys = this.keysFor(op, from);
        if (keys.isEmpty()) {
            return op.isAnyItem() ? ICliComputer.OpResult.fail(NOTHING_TO_SELECT)
                    : ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(op.item()));
        }
        int queued = 0;
        for (final StorageKey key : keys) {
            final var operation = prioritize(from == null
                    ? mainframe.networkOperations().pull(key, OperationsService.demand(op.quantity()),
                            this.terminal.localStorage(), this.terminal.originLabel(MoveLabels.IQL))
                    : mainframe.networkOperations().move(key, OperationsService.demand(op.quantity()),
                            this.terminal.localStorage(), this.terminal.originLabel(MoveLabels.IQL),
                            Set.of(from)), op);
            if (operation != null) {
                operation.abortWhen(this.operations.hostGone()); // the pull lands here: stop once this machine is gone
                queued++;
            }
        }
        if (queued == 0) {
            return ICliComputer.OpResult.fail(OperationsService.SELECT_FAILED);
        }
        return ICliComputer.OpResult.ok(queuedLine(from == null ? SELECT_QUEUED.with(describe(op, keys))
                : SELECT_QUEUED_FROM.with(describe(op, keys), op.from()), op, keys));
    }

    /**
     * Runs a DELETE or a DROP.
     *
     * <p>A DELETE that names a bus exports to that bus's external inventory, which is the "leaves the network" sense;
     * a DROP, or a DELETE with no target, trashes through a sink that accepts everything and keeps nothing.
     */
    public ICliComputer.OpResult destroy(final IqlOperation op, final String verb) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        IDataSink target = (k, amount, simulate) -> amount;
        if ("DROP".equals(verb)) {
            // What a DROP destroys stops existing, so the network writes it in its book of losses as it goes.
            final NetworkUuid network = this.terminal.networkUuid();
            final String by = this.terminal.hostname();
            target = (k, amount, simulate) -> {
                if (!simulate) {
                    NetworkLosses.lost(this.level, network, Map.of(k, amount), LossCause.DROP, by, -1);
                }
                return amount;
            };
        }
        // The bus a DELETE sends through is where its rows say the items went, not the computer that asked.
        String deliveredTo = "";
        if ("DELETE".equals(verb) && op.to() != null && !op.to().isBlank()) {
            final NamedBus.Located bus = NamedBus.find(this.level, this.terminal.networkUuid(), op.to());
            if (bus == null) {
                return ICliComputer.OpResult.fail(NO_BUS.with(op.to()));
            }
            target = bus;
            deliveredTo = bus.name();
        }
        final List<StorageKey> keys = this.keysFor(op, null);
        if (keys.isEmpty()) {
            return op.isAnyItem()
                    ? ICliComputer.OpResult.ok(NOTHING_TO.with(verb.toLowerCase(Locale.ROOT)))
                    : ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(op.item()));
        }
        /*
         * Only act on items the network actually holds, so a repeating job's DROP/DELETE becomes a quiet
         * no-op once the stock runs out, instead of a stream of failed operations polluting the log.
         */
        final Map<StorageKey, Long> stock = NetworkStorage.of(this.level, this.terminal.networkUuid()).query();
        int queued = 0;
        for (final StorageKey key : keys) {
            if (stock.getOrDefault(key, 0L) <= 0L) {
                continue;
            }
            final long demand = OperationsService.demand(op.quantity());
            final String label = this.terminal.originLabel(MoveLabels.IQL);
            final NetworkSelectOperation export = "DROP".equals(verb)
                    ? mainframe.networkOperations().drop(key, demand, target, label)
                    : mainframe.networkOperations().export(key, demand, target, label);
            if (export != null) {
                export.deliveringTo(deliveredTo);
            }
            if (prioritize(export, op) != null) {
                queued++;
            }
        }
        return queued == 0 ? ICliComputer.OpResult.ok(NOTHING_TO.with(verb.toLowerCase(Locale.ROOT)))
                : ICliComputer.OpResult.ok(queuedLine(QUEUED.with(verb, describe(op, keys)), op, keys));
    }

    /** The Mainframe of the machine's network, or null when it is on none, or none is running. */
    @Nullable
    private MainframeBlockEntity mainframe() {
        final NetworkUuid net = this.terminal.networkUuid();
        if (net == null) {
            return null;
        }
        return NetworkSystem.get(this.level).mainframePositionOf(net)
                .map(pos -> Loaded.blockEntity(this.level, BlockPos.of(pos)) instanceof MainframeBlockEntity mf
                        ? mf : null)
                .orElse(null);
    }

    /**
     * Starts the Midsoft IQL Server on the network's Mainframe, stops it, or says how it stands.
     *
     * <p>The engine is the network's, not this machine's, so it runs where the network is run from and every computer
     * of the network speaks to that one. Starting it makes it the engine that plans the network's work; stopping it
     * leaves the network without one until it, or another, is started. It is installed as every program is, from its
     * disc or a package manager, and never from here.
     */
    public ICliComputer.OpResult control(final String action) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_HOST);
        }
        final ResourceLocation midsoft = NetworkEngines.MIDSOFT_IQL_SERVER.program();
        final boolean installed = mainframe.installedEngines().containsKey(midsoft);
        final boolean serving = serving(mainframe);
        return switch (action.toLowerCase(Locale.ROOT)) {
            case "start" -> !installed ? ICliComputer.OpResult.fail(NOT_INSTALLED)
                    : serving ? ICliComputer.OpResult.fail(ALREADY_RUNNING)
                    : (midsoft.equals(mainframe.activeEngine()) ? mainframe.setEngineRunning(true)
                            : mainframe.activateEngine(midsoft))
                            ? ICliComputer.OpResult.ok(STARTED) : ICliComputer.OpResult.fail(ALREADY_RUNNING);
            case "stop" -> !installed ? ICliComputer.OpResult.fail(NOT_INSTALLED)
                    : !serving ? ICliComputer.OpResult.fail(ALREADY_STOPPED)
                    : mainframe.setEngineRunning(false) ? ICliComputer.OpResult.ok(STOPPED)
                            : ICliComputer.OpResult.fail(ALREADY_STOPPED);
            case "status", "" -> ICliComputer.OpResult.ok(STATUS.with(this.stateText()));
            // The verbs are what is typed, so they are written as typed in every language.
            default -> ICliComputer.OpResult.fail(
                    CliTexts.USAGE.with(Text.literal("iqlengine"), Text.literal(CliTexts.IQLENGINE_TAKES)));
        };
    }

    /**
     * Whether the network's Mainframe has the Midsoft IQL Server installed, or this machine's own when it is a
     * Mainframe whose network runs on no other: a Subframe left without an orchestrator still reaches its own engine's
     * role.
     */
    public boolean installed() {
        final MainframeBlockEntity network = this.mainframe();
        final MainframeBlockEntity mainframe = network != null ? network
                : this.terminal instanceof MainframeBlockEntity self ? self : null;
        return mainframe != null
                && mainframe.installedEngines().containsKey(NetworkEngines.MIDSOFT_IQL_SERVER.program());
    }

    /**
     * Gives this machine's network engine the part it plays, orchestrator or Subframe, or says which it plays when no
     * part is named; only a Mainframe's engine plays one (computers/docs/design/computers.md).
     */
    public ICliComputer.OpResult role(final String word) {
        if (!(this.terminal instanceof MainframeBlockEntity self)) {
            return ICliComputer.OpResult.fail(ROLE_NOT_MAINFRAME);
        }
        if (word.isEmpty()) {
            return ICliComputer.OpResult.ok(ROLE_IS.with(self.engineRole().word()));
        }
        final Optional<EngineRole> role = EngineRole.byWord(word);
        if (role.isEmpty()) {
            // The words are what is typed, so they are written as typed in every language.
            return ICliComputer.OpResult.fail(CliTexts.USAGE.with(Text.literal("iqlengine role"),
                    Text.literal("orchestrator|subframe")));
        }
        if (self.madeToLend()) {
            return ICliComputer.OpResult.fail(ROLE_MADE_TO_LEND.text());
        }
        return self.setEngineRole(role.get()) ? ICliComputer.OpResult.ok(ROLE_SET.with(role.get().word()))
                : ICliComputer.OpResult.fail(ROLE_ALREADY.with(role.get().word()));
    }

    /** How the Midsoft IQL Server stands on the network's Mainframe, in the words every view shows. */
    public Text stateText() {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null
                || !mainframe.installedEngines().containsKey(NetworkEngines.MIDSOFT_IQL_SERVER.program())) {
            return STATE_NOT_INSTALLED.text();
        }
        return (serving(mainframe) ? STATE_RUNNING : STATE_STOPPED).text();
    }

    /** The same in English, for a listing that still carries its states as words. */
    public String state() {
        return this.stateText().english();
    }

    /** Whether the machine is on a network with a Mainframe, which a statement needs to go anywhere. */
    public boolean onNetwork() {
        return this.mainframe() != null;
    }

    /**
     * Runs {@code statement} in {@code database}, as a connection to it does, and leaves the database in use as it
     * was: a program's connection does not change what its player's prompt uses.
     */
    public IqlEngine.Outcome runIn(final String database, final String statement) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null || mainframe.networkUuid() == null) {
            return new IqlEngine.Outcome(false, OperationsService.NO_MAINFRAME.text(), List.of());
        }
        final String before = RowRunner.using(mainframe.networkUuid(), IqlEngine.actorNow());
        if (!before.equalsIgnoreCase(database)) {
            final IqlEngine.Outcome used = this.run("USE " + database);
            if (!used.ok()) {
                return used;
            }
        }
        try {
            return this.run(statement);
        } finally {
            if (!before.equalsIgnoreCase(database)) {
                this.run("USE " + before);
            }
        }
    }

    /**
     * Why {@code connection} cannot be opened from this machine, or null when it can: its server must be this
     * network's Mainframe (by hostname, full name, address or the word "mainframe") and its database one the network
     * has.
     */
    @Nullable
    public Text refusedConnection(final ConnectionString connection) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null || mainframe.networkUuid() == null) {
            return OperationsService.NO_MAINFRAME.text();
        }
        final NetworkUuid net = mainframe.networkUuid();
        if (!this.namesMainframe(net, connection.server().toLowerCase(Locale.ROOT))) {
            return CONNECT_NO_SERVER.with(connection.server(), mainframe.hostname());
        }
        if (!RowRunner.MASTER.equalsIgnoreCase(connection.database())
                && DatabaseStore.of(this.level.getServer()).named(net.value(), connection.database()) == null) {
            return DatabaseTexts.NO_DATABASE.with(connection.database());
        }
        return null;
    }

    /**
     * Runs a statement through the network's door, in the dialect of the engine running on its Mainframe: what it
     * reads comes from this machine's network, and what it asks to be done lands here.
     */
    public IqlEngine.Outcome run(final String statement) {
        return this.run(statement, ROW_LIMIT);
    }

    /** The same, a read bringing back at most {@code rowLimit} rows when the statement sets no limit of its own. */
    public IqlEngine.Outcome run(final String statement, final int rowLimit) {
        return this.run(statement, rowLimit, this.view());
    }

    /**
     * The same, read and done through {@code view}: what a prompt hands it, which knows the player typing and so reads
     * and takes from that player's inventory; this machine's own view otherwise.
     */
    public IqlEngine.Outcome run(final String statement, final int rowLimit, final IIqlView view) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return new IqlEngine.Outcome(false, OperationsService.NO_MAINFRAME.text(), List.of());
        }
        return mainframe.networkOperations().query(view, statement, rowLimit);
    }

    /**
     * Runs an INSERT.
     *
     * <p>An INSERT from a named bus imports through that bus's external inventory; one with no source, or whose source
     * is this machine by its own name, pushes this machine's own storage into the network. A name no bus has is
     * refused, so a bus's name written wrong never takes from the machine instead.
     */
    public ICliComputer.OpResult insert(final IqlOperation op) {
        // Nobody's inventory is taken for a script, a job or a service: only what a player types takes from them.
        if (op.fromInventory()) {
            return ICliComputer.OpResult.fail(INVENTORY_NEEDS_PLAYER);
        }
        final MainframeBlockEntity mainframe = this.mainframe();
        if (!op.from().isBlank() && mainframe != null) {
            final NamedBus.Located bus = NamedBus.find(this.level, this.terminal.networkUuid(), op.from());
            if (bus != null) {
                return this.moveFromBus(op, mainframe, bus, null);
            }
            if (!IqlTables.LOCAL_TABLE.equalsIgnoreCase(op.from())
                    && !this.terminal.hostname().equalsIgnoreCase(op.from())) {
                return ICliComputer.OpResult.fail(NO_BUS.with(op.from()));
            }
        }
        // Everything this machine holds, or what its WHERE keeps of it, as SELECT * brought it.
        if (op.isAnyItem()) {
            return this.operations.insertKinds(touched(op, this.terminal.localStore().view(), null, ""),
                    op.priority(), MoveLabels.IQL);
        }
        return this.operations.insert(op.item(), op.quantity(), op.priority(), MoveLabels.IQL);
    }

    /**
     * Runs a MOVE.
     *
     * <p>A named bus on either side routes through its external inventory: to a bus exports, from a bus imports, and
     * from one bus to another does both, through the network. Otherwise both sides name servers and it is an internal
     * server-to-server move. Beside a bus the other side may be the whole network; a name nothing has is refused.
     */
    public ICliComputer.OpResult move(final IqlOperation op) {
        // As with INSERT FROM INVENTORY, nobody is handed anything by a script, a job or a service.
        if (op.toInventory()) {
            return ICliComputer.OpResult.fail(INVENTORY_NEEDS_PLAYER);
        }
        final NetworkUuid net = this.terminal.networkUuid();
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null || net == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        final NamedBus.Located toBus = NamedBus.find(this.level, net, op.to());
        final NamedBus.Located fromBus = NamedBus.find(this.level, net, op.from());
        final NodeUuid source = this.network.serverNamed(net, op.from());
        final NodeUuid dest = this.network.serverNamed(net, op.to());
        if (fromBus == null && source == null && !(toBus != null && isWholeNetwork(op.from()))) {
            return ICliComputer.OpResult.fail(NO_SERVER_OR_BUS.with(op.from()));
        }
        if (toBus == null && dest == null && !(fromBus != null && isWholeNetwork(op.to()))) {
            return ICliComputer.OpResult.fail(NO_SERVER_OR_BUS.with(op.to()));
        }
        if (fromBus != null) {
            return this.moveFromBus(op, mainframe, fromBus, toBus);
        }
        if (toBus != null) {
            return this.moveToBus(op, mainframe, toBus, source);
        }
        final Text refused = this.keepsNothing(dest);
        if (refused != null) {
            return ICliComputer.OpResult.fail(refused);
        }
        // Found again at every delivery: a server pulled from its rack part way takes nothing more.
        final IDataSink destSink = (key, amount, simulate) -> {
            final IDataSink now = this.serverSink(dest);
            return now == null ? 0L : now.insert(key, amount, simulate);
        };
        final List<StorageKey> keys = this.keysFor(op, source);
        if (keys.isEmpty()) {
            return op.isAnyItem() ? ICliComputer.OpResult.fail(NOTHING_TO_MOVE)
                    : ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(op.item()));
        }
        int queued = 0;
        for (final StorageKey key : keys) {
            if (prioritize(mainframe.networkOperations().move(key, OperationsService.demand(op.quantity()), destSink,
                    this.terminal.originLabel(MoveLabels.IQL), Set.of(source)), op) != null) {
                queued++;
            }
        }
        return queued == 0 ? ICliComputer.OpResult.fail(MOVE_FAILED)
                : ICliComputer.OpResult.ok(queuedLine(MOVE_QUEUED.with(describe(op, keys), op.from(),
                        NetworkLookup.serverLabel(this.level, dest)), op, keys));
    }

    /*
     * Whether {@code server}, in small letters, names {@code net}'s Mainframe: its hostname or full name, its address,
     * or the word "mainframe". A program is written before anybody knows what its reader's Mainframe is called, so that
     * word means the network's own, unless one of its computers truly goes by it.
     */
    private boolean namesMainframe(final NetworkUuid net, final String server) {
        final int dot = server.indexOf('.');
        final Optional<NetworkHosts.Host> named = HostIndex.hostnameOf(this.level, net,
                dot < 0 ? server : server.substring(0, dot));
        if (named.isEmpty() ? OWN_MAINFRAME.equals(server) || dot > 0 && OWN_MAINFRAME.equals(server.substring(0, dot))
                && this.isOwnDomain(net, server.substring(dot + 1))
                : named.get().block() instanceof MainframeBlockEntity) {
            return true;
        }
        return Ipv4.parse(server).flatMap(address -> HostIndex.ipv4Of(this.level, net, address))
                .or(() -> HostIndex.indexedIpv6(this.level, net, server))
                .filter(host -> host.block() instanceof MainframeBlockEntity).isPresent();
    }

    /* Whether {@code domain} is {@code net}'s, the one its name gives it or one it gave itself. */
    private boolean isOwnDomain(final NetworkUuid net, final String domain) {
        return domain.equals(NetworkDns.zone(this.level.getServer(), net))
                || Domains.of(this.level.getServer(), net).stream().anyMatch(own -> own.name().equals(domain));
    }

    /* Whether a MOVE's {@code place} beside a bus is the network as a whole: its items, by any of their names. */
    private static boolean isWholeNetwork(final String place) {
        return place.isBlank() || WHOLE_NETWORK.contains(place.toLowerCase(Locale.ROOT));
    }

    /**
     * Network, or the one server {@code source} when given, to a named bus's external inventory: a timed export, the
     * same path the Export Bus uses.
     */
    private ICliComputer.OpResult moveToBus(final IqlOperation op, final MainframeBlockEntity mainframe,
                                            final NamedBus.Located bus, @Nullable final NodeUuid source) {
        if (bus.port().isEmpty()) {
            return ICliComputer.OpResult.fail(BUS_TOUCHES_NOTHING.with(op.to()));
        }
        final List<StorageKey> keys = this.keysFor(op, source);
        if (keys.isEmpty()) {
            return op.isAnyItem() ? ICliComputer.OpResult.ok(NOTHING_TO_MOVE)
                    : ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(op.item()));
        }
        final Map<StorageKey, Long> stock = (source == null
                ? NetworkStorage.of(this.level, this.terminal.networkUuid())
                : NetworkStorage.ofServers(this.level, List.of(source))).query();
        final long demand = OperationsService.demand(op.quantity());
        final String label = this.terminal.originLabel(MoveLabels.IQL);
        int queued = 0;
        for (final StorageKey key : keys) {
            if (stock.getOrDefault(key, 0L) <= 0L) {
                continue;
            }
            final NetworkSelectOperation export = prioritize(source == null
                    ? mainframe.networkOperations().export(key, demand, bus, label)
                    : mainframe.networkOperations().move(key, demand, bus, label, Set.of(source)), op);
            if (export != null) {
                export.abortWhen(bus::gone);
                queued++;
            }
        }
        return queued == 0 ? ICliComputer.OpResult.ok(NOTHING_TO_MOVE_TO.with(op.to()))
                : ICliComputer.OpResult.ok(queuedLine(MOVE_TO_BUS_QUEUED.with(describe(op, keys), op.to()), op, keys));
    }

    /**
     * A named bus's external inventory to the network. Pulls from the bus and inserts into the network as a timed
     * operation; anything the network cannot hold is returned to the source, so nothing is lost. What it takes goes on
     * to the bus {@code onTo} once it is in, when the MOVE names one.
     */
    private ICliComputer.OpResult moveFromBus(final IqlOperation op, final MainframeBlockEntity mainframe,
                                              final NamedBus.Located bus, @Nullable final NamedBus.Located onTo) {
        final ExternalDataPort port = bus.port();
        if (port.isEmpty()) {
            return ICliComputer.OpResult.fail(BUS_TOUCHES_NOTHING.with(op.from()));
        }
        if (onTo != null && onTo.port().isEmpty()) {
            return ICliComputer.OpResult.fail(BUS_TOUCHES_NOTHING.with(op.to()));
        }
        final StorageKey named = op.isAnyItem() ? null : StorageKey.byName(op.item());
        if (named == null && !op.isAnyItem()) {
            return ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(op.item()));
        }
        final List<StorageKey> keys = narrows(op) ? touched(op, letsGo(port), named, "")
                : named == null ? port.available() : List.of(named);
        if (keys.isEmpty()) {
            return ICliComputer.OpResult.ok(NOTHING_TO_IMPORT);
        }
        final long perKey = OperationsService.demand(op.quantity());
        int queued = 0;
        for (final StorageKey key : keys) {
            final long avail = port.extract(key, perKey, true);
            if (avail <= 0L) {
                continue;
            }
            final long pulled = port.extract(key, avail, false);
            if (pulled <= 0L) {
                continue;
            }
            final NetworkInsertOperation insert = prioritize(
                    mainframe.networkOperations().push(key, pulled, this.terminal.originLabel(MoveLabels.IQL)), op);
            if (insert != null) {
                insert.onSettle(() -> {
                    this.backTo(bus, mainframe, key, insert.leftover());
                    if (onTo != null) {
                        // The next tick, once the index knows of what has just come in.
                        mainframe.runNextTick(() -> this.sendOn(op, mainframe, onTo, key, pulled - insert.leftover()));
                    }
                });
                queued++;
            } else {
                this.backTo(bus, mainframe, key, pulled); // dispatch failed (engine off): lose nothing
            }
        }
        if (queued == 0) {
            return ICliComputer.OpResult.ok(NOTHING_TO_IMPORT_FROM.with(op.from()));
        }
        return ICliComputer.OpResult.ok(queuedLine(onTo == null ? IMPORT_QUEUED.with(op.from())
                : MOVE_QUEUED.with(describe(op, keys), op.from(), op.to()), op, keys));
    }

    /* The second half of a MOVE from one bus to another: what came in from the first goes out through {@code to}. */
    private void sendOn(final IqlOperation op, final MainframeBlockEntity mainframe, final NamedBus.Located to,
                        final StorageKey key, final long amount) {
        if (amount <= 0L || to.gone()) {
            return;
        }
        final NetworkSelectOperation export = prioritize(mainframe.networkOperations().export(key, amount, to,
                this.terminal.originLabel(MoveLabels.IQL)), op);
        if (export != null) {
            export.abortWhen(to::gone);
        }
    }

    /* What {@code port} lets go of, each kind with how many. */
    private static Map<StorageKey, Long> letsGo(final ExternalDataPort port) {
        final Map<StorageKey, Long> held = new LinkedHashMap<>();
        for (final StorageKey key : port.available()) {
            final long amount = port.extract(key, Long.MAX_VALUE, true);
            if (amount > 0L) {
                held.put(key, amount);
            }
        }
        return held;
    }

    /*
     * What the network could not hold, back where the bus took it from; what that takes back no more, as a furnace's
     * output takes nothing, the network is owed until it has room.
     */
    private void backTo(final NamedBus.Located bus, final MainframeBlockEntity mainframe, final StorageKey key,
                        final long amount) {
        final long left = amount <= 0L ? 0L : amount - bus.insert(key, amount, false);
        if (left > 0L && mainframe.networkUuid() != null) {
            InTransit.giveBack(this.level, mainframe.networkUuid(), key, left);
        }
    }

    /** Where a server's own storage takes what is moved into it, or null when that server cannot be reached. */
    @Nullable
    private IDataSink serverSink(final NodeUuid node) {
        return NetworkSystem.get(this.level).locationOf(node)
                .map(loc -> Loaded.blockEntity(this.level, BlockPos.of(loc.rackPos()))
                        instanceof IServerHost host
                        ? (IDataSink) new StoreSink(host.getServerStorage(loc.slot()))
                        : null)
                .orElse(null);
    }

    /*
     * Why nothing can go into the server {@code node}: out of reach, off, with no system to keep it, with no disk of its
     * own for it, or full; null for one that has room.
     */
    @Nullable
    private Text keepsNothing(final NodeUuid node) {
        final NetworkSystem.ServerLocation at = NetworkSystem.get(this.level).locationOf(node).orElse(null);
        if (at == null || !(Loaded.blockEntity(this.level, BlockPos.of(at.rackPos())) instanceof IServerHost host)) {
            return DESTINATION_UNAVAILABLE.text();
        }
        final String called = NetworkLookup.serverLabel(this.level, node);
        if (!host.unitRunning(at.slot())) {
            return DESTINATION_OFF.with(called);
        }
        if (host.unitHost(at.slot()).installedOsId() == null) {
            return DESTINATION_BARE.with(called);
        }
        final ServerStore store = host.getServerStorage(at.slot());
        if (store.capacity() <= 0L) {
            return DESTINATION_NO_DISKS.with(called);
        }
        return store.freeWeight() <= 0L ? DESTINATION_FULL.with(called) : null;
    }

    /**
     * Carries out a statement that changes something.
     *
     * <p>Every verb is answered here, on the machine's own services: the ones that move and make things go to the
     * work the prompt asks for through the same doors, and a read is refused, because a read is not an operation.
     */
    public ICliComputer.OpResult execute(final IqlOperation asked) {
        final List<StorageKey> several = this.sharingTheName(asked);
        if (several.size() > 1) {
            // A name several things go by is not guessed at: the player writes the id of the one they mean.
            final List<String> ids = new ArrayList<>();
            for (final StorageKey each : several.subList(0, Math.min(several.size(), ItemNames.MOST_MATCHES))) {
                ids.add(each.registryId().toString());
            }
            return ICliComputer.OpResult.fail(SEVERAL_NAMED.with(asked.item(), String.join(", ", ids)));
        }
        final IqlOperation op = this.byShownName(asked);
        final String spends = op.options().usingLock();
        // A RECEIVE spends a hold on the network it asks, which that network's own half spends.
        if (spends.isEmpty() || op.verb() == IqlVerb.RECEIVE) {
            return HeldItems.during(heldPolicy(op.options()), () -> this.run(op));
        }
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        final HandLocks locks = mainframe.networkIndex().handLocks();
        if (locks.named(spends) == null) {
            return ICliComputer.OpResult.fail(NO_SUCH_LOCK.with(spends));
        }
        // What the request takes as it is made comes out of the hold; a craft, which takes its items later, is let.
        final UUID before = this.operations.lastStartedId();
        final ICliComputer.OpResult result = locks.spending(spends,
                () -> HeldItems.during(heldPolicy(op.options()), () -> this.run(op)));
        final UUID started = this.operations.lastStartedId();
        if (started != null && !started.equals(before)) {
            locks.letSpend(started, spends);
        }
        return result;
    }

    /**
     * Carries out a request about the network's Operations or the upkeep of its storage: an Operation's life, MIGRATE,
     * SCRUB, RESTORE, EXPORT, CHECK CRAFT, a composed Operation.
     */
    public ICliComputer.OpResult request(final IIqlRequest request) {
        return new IqlRequests(this.terminal, this.level, this.operations, this).run(request);
    }

    /** Where items moved into the server {@code node} of this network go: its storage. */
    IDataSink serverSinkOf(final NodeUuid node) {
        return this.serverSink(node);
    }

    /** Who asks through this machine's statements, as the log names it: the machine and IQL. */
    String originLabel() {
        return this.terminal.originLabel(MoveLabels.IQL);
    }

    /* What a statement said about held items, as the Operations it makes read it. */
    private static HeldItems.Policy heldPolicy(final IqlOptions options) {
        return switch (options.held()) {
            case NOWAIT -> new HeldItems.Policy(HeldItems.Mode.NOWAIT, 0L);
            case SKIP_LOCKED -> new HeldItems.Policy(HeldItems.Mode.SKIP_LOCKED, 0L);
            case WAIT -> options.waitTicks() > 0L ? new HeldItems.Policy(HeldItems.Mode.WAIT, options.waitTicks())
                    : HeldItems.WAIT_THE_SERVERS_TIME;
        };
    }

    /* The statement's own work, the hold it spends and what it does with held items already set. */
    private ICliComputer.OpResult run(final IqlOperation op) {
        return switch (op.verb()) {
            case SELECT -> this.select(op);
            case INSERT -> this.insert(op);
            case CRAFT -> op.options().place().given() ? this.reach.craftThere(op) : op.byPattern()
                    ? this.operations.craftPattern(op.pattern(), op.quantity(), op.priority(), MoveLabels.IQL)
                    : this.operations.craft(op.item(), op.quantity(), op.priority(), MoveLabels.IQL);
            case DELETE -> this.destroy(op, "DELETE");
            case DROP -> this.destroy(op, "DROP");
            case MOVE -> this.move(op);
            case LOCK -> this.reach.lock(op);
            case UNLOCK -> this.operations.unlock(op.item());
            case ANALYZE, VACUUM, REINDEX -> this.operations.maintenance(op.verb());
            case UPDATE -> this.update(op);
            case BACKUP -> this.backup(op);
            case CANCEL -> this.operations.cancel(op);
            case SEND -> this.reach.send(op);
            case RECEIVE -> this.reach.receive(op);
            case QUERY, COUNT -> ICliComputer.OpResult.fail(READ_IS_NO_OPERATION);
        };
    }

    /*
     * An item written as the game shows it, "Oak Planks", stands for the kind of that name: the network's own first,
     * then any item there is, so a CRAFT can ask for something the network has none of yet. An id, the wildcard, a
     * pattern, the player's own inventory or a name nothing has is left as typed, and an unknown one is said as before.
     */
    private IqlOperation byShownName(final IqlOperation op) {
        if (!takesAShownName(op)) {
            return op;
        }
        final StorageKey key = ItemNames.exactly(op.item(), this.held());
        return key == null ? op : op.withItem(key.id());
    }

    /*
     * The things the shown name a statement wrote goes by, when the network holds none of that name: more than one
     * is a name the statement cannot act on. Empty for an id, the wildcard, a pattern, or a name the network settles.
     */
    private List<StorageKey> sharingTheName(final IqlOperation op) {
        return takesAShownName(op) ? ItemNames.sharingTheName(op.item(), this.held()) : List.of();
    }

    private boolean takesAShownName(final IqlOperation op) {
        // An UNLOCK of a lock's name names the lock, not an item.
        return NAMED_ITEM_VERBS.contains(op.verb()) && !op.item().isEmpty() && !op.isAnyItem() && !op.byPattern()
                && !op.playersOwn() && StorageKey.byName(op.item()) == null
                && (op.verb() != IqlVerb.UNLOCK || this.reach.lockNamed(op.item()) == null);
    }

    /* What this machine's network holds, by kind; nothing off a network. */
    private Map<StorageKey, Long> held() {
        final NetworkUuid net = this.terminal.networkUuid();
        return net == null ? Map.of() : NetworkStorage.of(this.level, net).query();
    }

    /* Runs one of the Backup Service's jobs by its name now, as a timed backup's Automation Engine job does. */
    private ICliComputer.OpResult backup(final IqlOperation op) {
        final NetworkUuid net = this.terminal.networkUuid();
        final ServerServices.Host host = BackupService.serviceOf(this.level, net);
        if (net == null || host == null) {
            return ICliComputer.OpResult.fail(BackupTexts.NO_SERVICE);
        }
        final BackupService.Outcome outcome = BackupService.run(this.level, net, host, op.item());
        return outcome.result() == BackupJob.RunState.RUNNING || outcome.result() == BackupJob.RunState.DONE
                ? ICliComputer.OpResult.ok(outcome.said()) : ICliComputer.OpResult.fail(outcome.said());
    }

    /**
     * Runs an UPDATE: a personal-use card of this machine changes the item the network holds, the variant the
     * statement's WHERE picks (the most worn first for a repair, else the one the network holds most of). Whoever is
     * acting pays the card's price. ENCHANT with no OFFER only lists the three offers and changes nothing.
     */
    public ICliComputer.OpResult update(final IqlOperation op) {
        final NetworkUuid net = this.terminal.networkUuid();
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null || net == null || !op.hasUpdate()) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        final Text unavailable = mainframe.networkOperations().refusal(EngineVerb.UPDATE);
        if (unavailable != null) {
            return ICliComputer.OpResult.fail(unavailable);
        }
        final IqlUpdate set = op.update();
        NodeUuid from = null;
        if (op.hasFrom()) {
            from = this.network.serverNamed(net, op.from());
            if (from == null) {
                return ICliComputer.OpResult.fail(NO_SERVER.with(op.from()));
            }
        }
        final StorageKey named = StorageKey.byName(op.item());
        if (named == null) {
            return ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(op.item()));
        }
        final List<StorageKey> keys = this.variants(op, from, set.action());
        if (keys.isEmpty()) {
            return ICliComputer.OpResult.fail(NOTHING_TO_UPDATE.with(named.displayName().getString()));
        }
        final StorageKey key = keys.get(0);
        final ServerPlayer payer = Acting.current().map(id -> this.level.getServer().getPlayerList().getPlayer(id))
                .orElse(null);
        final Text refused = UpdateDoor.refusal(this.level, this.terminal, key, set.action(), payer);
        if (refused != null) {
            return ICliComputer.OpResult.fail(refused);
        }
        if (set.action() == UpdateAction.ENCHANT && !set.hasOffer()) {
            return ICliComputer.OpResult.ok(UpdateDoor.offersText(payer, key));
        }
        final Map<StorageKey, Long> stock = NetworkStorage.of(this.level, net).query();
        // ALL means all the named server holds when FROM is given; the network-wide stock only feeds WITH.
        final Map<StorageKey, Long> source = from == null ? stock
                : NetworkStorage.ofServers(this.level, List.of(from)).query();
        final long quantity = op.quantity() == IqlOperation.ALL ? source.getOrDefault(key, 1L)
                : Math.max(1L, op.quantity());
        StorageKey with = null;
        if (set.action().takesSecond() && set.hasWith()) {
            final List<StorageKey> seconds = seconds(stock, key, quantity, set);
            if (seconds.isEmpty()) {
                return ICliComputer.OpResult.fail(NOTHING_TO_UPDATE.with(set.withKind().isEmpty() ? set.with()
                        : set.with() + " '" + set.withKind() + "'"));
            }
            // Kinds that give different enchantments are the player's to choose between: the one used is gone.
            final List<Text> kinds = enchantmentsOf(seconds);
            if (kinds.size() > 1) {
                return ICliComputer.OpResult.fail(WHICH_SECOND.with(seconds.getFirst().displayName().getString(),
                        TextLists.join("; ", kinds), set.with()));
            }
            with = seconds.getFirst();
        } else if (set.action().takesSecond()) {
            with = UpdateDoor.material(stock, key.stack(1));
            if (with == null) {
                return ICliComputer.OpResult.fail(UpdateDoor.NO_MATERIAL.with(key.displayName().getString()));
            }
        }
        final UpdateRequest request = new UpdateRequest(((BlockEntity) this.terminal).getBlockPos(), key, quantity,
                set.action(), set.offer() - 1, set.name(), with, from, payer == null ? null : payer.getUUID(),
                this.terminal.originLabel(MoveLabels.IQL));
        if (prioritize(mainframe.networkOperations().update(request), op) == null) {
            return ICliComputer.OpResult.fail(UPDATE_FAILED);
        }
        final Text queued = UPDATE_QUEUED.with(OperationsService.qtyLabel(quantity),
                key.displayName().getString(), set.action().name());
        return ICliComputer.OpResult.ok(with == null ? queued : UPDATE_QUEUED_WITH.with(queued, describe(with)));
    }

    /*
     * Every variant the network holds of the statement's item, its WHERE kept to and its ORDER BY and LIMIT applied;
     * with no ORDER BY, the most worn first for a repair and the one held most of first for anything else.
     */
    private List<StorageKey> variants(final IqlOperation op, @Nullable final NodeUuid scopeServer,
                                      final UpdateAction action) {
        final NetworkUuid net = this.terminal.networkUuid();
        final StorageKey named = StorageKey.byName(op.item());
        if (net == null || named == null) {
            return List.of();
        }
        final NetworkStorage storage = scopeServer == null
                ? NetworkStorage.of(this.level, net)
                : NetworkStorage.ofServers(this.level, List.of(scopeServer));
        final String server = scopeServer == null ? "" : NetworkLookup.serverLabel(this.level, scopeServer);
        final List<Map.Entry<StorageKey, Long>> rows = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> entry : storage.query().entrySet()) {
            if (entry.getKey().item() == named.item() && entry.getValue() > 0L && (op.where() == null
                    || op.where().matches(NetworkReadService.rowOf(entry.getKey(), entry.getValue(), server)))) {
                rows.add(entry);
            }
        }
        if (!op.orderBy().isEmpty()) {
            sortByField(rows, op, server);
        } else if (action == UpdateAction.REPAIR) {
            rows.sort(Comparator.comparingInt((Map.Entry<StorageKey, Long> entry) -> entry.getKey().stack(1)
                    .getDamageValue()).reversed());
        } else {
            rows.sort(Map.Entry.<StorageKey, Long>comparingByValue().reversed());
        }
        final int cap = op.limit() > 0 ? Math.min(op.limit(), MAX_WILDCARD_TYPES) : MAX_WILDCARD_TYPES;
        return rows.stream().limit(cap).map(Map.Entry::getKey).toList();
    }

    /*
     * Sorts the rows by the statement's ORDER BY field. The field is read once per row, not once per comparison:
     * for the stack-backed fields every read builds an item stack, which a comparator would repeat O(n log n) times.
     */
    private static void sortByField(final List<Map.Entry<StorageKey, Long>> rows, final IqlOperation op,
                                    final String server) {
        final List<SortKeyed> keyed = new ArrayList<>(rows.size());
        for (final Map.Entry<StorageKey, Long> entry : rows) {
            keyed.add(new SortKeyed(entry,
                    NetworkReadService.rowOf(entry.getKey(), entry.getValue(), server).apply(op.orderBy())));
        }
        final Comparator<SortKeyed> order = Comparator.comparing(SortKeyed::value, IqlService::compareFields);
        keyed.sort(op.orderByDescending() ? order.reversed() : order);
        rows.clear();
        for (final SortKeyed row : keyed) {
            rows.add(row.entry());
        }
    }

    /*
     * The variants of the item {@code set} works {@code target} with that the network holds, the one it holds most of
     * first, only those of the kind it names when it names one. The {@code quantity} of the target worked on is taken
     * out first, so one tool is never both the item worked on and the item it is worked with. With no kind named, one
     * with no enchantments goes before any that has some, since nothing is lost with it.
     */
    private static List<StorageKey> seconds(final Map<StorageKey, Long> stock, final StorageKey target,
                                            final long quantity, final IqlUpdate set) {
        final StorageKey named = StorageKey.byName(set.with());
        if (named == null) {
            return List.of();
        }
        final List<Map.Entry<StorageKey, Long>> held = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> entry : stock.entrySet()) {
            final long left = entry.getValue() - (entry.getKey().equals(target) ? quantity : 0L);
            if (entry.getKey().item() == named.item() && left > 0L && isKind(entry.getKey(), set.withKind())) {
                held.add(Map.entry(entry.getKey(), left));
            }
        }
        held.sort(Map.Entry.<StorageKey, Long>comparingByValue().reversed());
        final List<StorageKey> variants = held.stream().map(Map.Entry::getKey).toList();
        final List<StorageKey> plain = set.withKind().isEmpty() ? variants.stream()
                .filter(one -> IqlTables.enchantments(one.stack(1)).english().isEmpty()).toList() : List.of();
        return plain.isEmpty() ? variants : plain;
    }

    /* Whether {@code kind}, a word a statement wrote in quotes, is in that variant's name or its enchantments. */
    private static boolean isKind(final StorageKey key, final String kind) {
        final String wanted = kind.toLowerCase(Locale.ROOT);
        return wanted.isEmpty() || key.displayName().getString().toLowerCase(Locale.ROOT).contains(wanted)
                || IqlTables.enchantments(key.stack(1)).english().toLowerCase(Locale.ROOT).contains(wanted);
    }

    /* The different enchantments those variants carry, each once: a single empty text when none carries any. */
    private static List<Text> enchantmentsOf(final List<StorageKey> variants) {
        final Map<String, Text> kinds = new LinkedHashMap<>();
        for (final StorageKey one : variants) {
            final Text carried = IqlTables.enchantments(one.stack(1));
            kinds.putIfAbsent(carried.english(), carried.english().isEmpty() ? NO_ENCHANTMENT.text() : carried);
        }
        return List.copyOf(kinds.values());
    }

    /* A variant by its name, with its enchantments when it carries any. */
    private static Text describe(final StorageKey key) {
        final Text carried = IqlTables.enchantments(key.stack(1));
        final String name = key.displayName().getString();
        return carried.english().isEmpty() ? Text.literal(name) : WITH_ENCHANTMENTS.with(name, carried);
    }

    /** The whole of this machine the engine is handed: what it reads, and what it asks to be done. */
    public IIqlView view() {
        return new IIqlView() {
            @Override
            public List<ICliComputer.StoredItem> queryObject(final String object, final IIqlCondition where,
                                                             final String server, final int limit) {
                return IqlService.this.network.queryObject(object, where, server, limit);
            }

            @Override
            public IqlTable queryTable(final String object, final IIqlCondition where, final String server,
                                       final int limit, final String orderBy, final boolean descending) {
                return IqlService.this.network.queryTable(object, where, server, limit, orderBy, descending);
            }

            @Override
            public Text tableProblem(final String object) {
                return IqlService.this.network.tableProblem(object);
            }

            @Override
            public ICliComputer.OpResult execute(final IqlOperation operation) {
                return IqlService.this.execute(operation);
            }

            @Override
            public ICliComputer.OpResult request(final IIqlRequest request) {
                return IqlService.this.request(request);
            }

            @Override
            public ICliComputer.OpResult setRedstone(final IqlRedstoneStatement statement, final String by) {
                return IqlRedstoneSetter.apply(IqlService.this.level, IqlService.this.terminal, statement, by);
            }

            @Override
            public long fileSize(final String path) {
                return IqlService.this.files.sizeOf(path);
            }

            @Override
            public NodeUuid node() {
                return IqlService.this.terminal instanceof IOsHost machine ? machine.nodeUuid() : null;
            }

            @Override
            public String origin() {
                return IqlService.this.originLabel();
            }
        };
    }

    /** A file of statements, read the way a machine reads any file. */
    public ICliComputer.FsResult read(final String path) {
        return this.files.readFile(path);
    }

    /**
     * Runs a file of statements from the machine's drives.
     *
     * <p>Only a {@code .iql} file is run, and the extension is checked before the file is looked for, so a wrong
     * name is answered as a wrong name rather than as a missing file. What is inside goes through the very path the
     * {@code iql} command uses, so a statement in a file, whatever it does, and one typed at the prompt are the same
     * statement. The result carries what each answered.
     */
    public ICliComputer.FsResult runFile(final String path) {
        return this.runFile(path, null);
    }

    /** The same, a big query in it counted as the work of {@code typist}, who ran the file at a prompt. */
    public ICliComputer.FsResult runFile(final String path, @Nullable final UUID typist) {
        final String ext = extensionOf(path);
        if (!"iql".equalsIgnoreCase(ext)) {
            return ICliComputer.FsResult.fail(ONLY_IQL.with(path, ext.isEmpty() ? NO_EXTENSION : ext));
        }
        final ICliComputer.FsResult read = this.files.readFile(path);
        if (!read.ok()) {
            return read;
        }
        final List<NetworkOperationsService.Answered> answers =
                this.runScript(read.message().english(), ROW_LIMIT, this.view());
        if (answers.isEmpty()) {
            return ICliComputer.FsResult.fail(NOTHING_TO_RUN_IN.with(path));
        }
        // A statement nobody can read stops the file before any of it runs, and the file is named with it.
        if (!answers.getFirst().ran()) {
            return ICliComputer.FsResult.fail(CliTexts.SAID_BY.with(path, answers.getFirst().outcome().said()));
        }
        return ICliComputer.FsResult.answered(answers.stream()
                .map(answer -> this.answerOf(answer.outcome(), typist)).toList());
    }

    /**
     * Runs {@code text}, however many statements it holds, through the network's door
     * ({@link NetworkOperationsService#script}), read and done through {@code view}: what each statement answered, in
     * order, up to the first the network refuses.
     */
    public List<NetworkOperationsService.Answered> runScript(final String text, final int rowLimit,
                                                             final IIqlView view) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return List.of(new NetworkOperationsService.Answered(true, new IqlEngine.Outcome(false,
                    OperationsService.NO_MAINFRAME.text(), List.of())));
        }
        return mainframe.networkOperations().script(view, text, rowLimit);
    }

    /**
     * What a statement came to, as a prompt shows it. A big query takes its time there: on the network's supercomputer
     * as a job of {@code typist}'s, or on this machine alone.
     */
    public ICliComputer.StatementResult answerOf(final IqlEngine.Outcome outcome, @Nullable final UUID typist) {
        if (!outcome.ok() || outcome.scanned() < ParallelQueries.BIG) {
            return new ICliComputer.StatementResult(outcome.ok(), outcome.said(), outcome.rows(), outcome.table(), 0,
                    Text.EMPTY);
        }
        final double alone = this.terminal instanceof IOsHost os
                ? Supercomputers.aloneRmax(os.currentBuild().cpus()) : 0.0;
        final ParallelQueries.Timing timing = ParallelQueries.time(this.level, this.terminal.networkUuid(),
                outcome.scanned(), alone, typist);
        return new ICliComputer.StatementResult(true, outcome.said(), outcome.rows(), outcome.table(), timing.ticks(),
                timing.running());
    }

    /** The lowercase extension of a path (after the last dot), or {@code ""} when it has none. */
    private static String extensionOf(final String path) {
        final int dot = path.lastIndexOf('.');
        return dot >= 0 && dot < path.length() - 1 ? path.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
    }

    /**
     * Runs the statements of the file {@code text} for a program: the first refusal ends the run, and what the last
     * statement run answered is the answer.
     */
    public IqlEngine.Outcome runEach(final String text) {
        final List<NetworkOperationsService.Answered> answers = this.runScript(text, ROW_LIMIT, this.view());
        return answers.isEmpty() ? new IqlEngine.Outcome(true, NOTHING_TO_RUN.text(), List.of())
                : answers.getLast().outcome();
    }

    /** Whether the Midsoft IQL Server is the engine planning the network's work now. */
    private static boolean serving(final MainframeBlockEntity mainframe) {
        return NetworkEngines.MIDSOFT_IQL_SERVER.program().equals(mainframe.activeEngine())
                && mainframe.engineRunning();
    }

    /* A storage row paired with the ORDER BY value read from it once. */
    private record SortKeyed(Map.Entry<StorageKey, Long> entry, @Nullable String value) {
    }
}
