/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gateway;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.NetworkGatewayBlockEntity;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.engine.EngineVerb;
import dev.jstech.computers.engine.NetworkOperationsService;
import dev.jstech.computers.machine.ProgramLauncher;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkInsertOperation;
import dev.jstech.computers.operation.NetworkSelectOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.vm.program.IProgramParent;
import dev.jstech.computers.vm.program.ProgramPriority;
import dev.jstech.computers.vm.system.CallCost;
import dev.jstech.computers.vm.system.SigmaCosts;
import dev.jstech.core.chemical.ChemicalBridges;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwner;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalLong;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * What the other side may ask of the network through a Gateway, answered the way the host computer's own
 * programs are answered: through the host's shell, out of the host's budget, under the Gateway's
 * permissions and call cap, with every request signed by who asked. Free of ComputerCraft types, so it is
 * tested without a ComputerCraft computer and can serve other callers.
 *
 * <p>Names follow ComputerCraft's habit: an item is its registry id ({@code minecraft:iron_ingot}, the
 * namespace optional for vanilla), a fluid is {@code fluid/} and its id, a chemical {@code chemical/} and
 * its id. An operation is named by its id; a prefix of the id is enough where it is unambiguous.
 *
 * <p>Why a request was refused is declared here and handed on in English, the machine's language: the other side
 * is another machine that reads it as data. The Gateway's log keeps it as text, read in the language of whoever
 * looks at the log.
 */
@TextHolder
public final class GatewayService {

    /** Queued on a computer that watches a name when its total changes: name, total, previous. */
    public static final String EVENT_STOCK = "jsc_stock";
    /** Queued on the computer that started an operation when it settles: id, status. */
    public static final String EVENT_OPERATION = "jsc_operation";

    private static final String FLUID_PREFIX = "fluid/";
    private static final String CHEMICAL_PREFIX = "chemical/";
    private static final int WHAT_LENGTH = GatewayLog.TEXT_LENGTH;
    /* An hour of the world's clock, in ticks: how long a settled operation is still looked up by its id. */
    private static final long HOUR_TICKS = 72_000L;
    /* How many names one computer watches at most. */
    private static final int MOST_WATCHES = 32;

    /** A list the other side asks for, priced as a program's read is, by how many rows it brings back. */
    private static final CallCost ROWS = CallCost.perRow(SigmaCosts.READ);

    private static final TextKey COULD_NOT_START =
            TextKey.of("jsc.service.gateway.could_not_start", "could not start the %s");
    private static final TextKey BUFFER_HOLDS_NONE =
            TextKey.of("jsc.service.gateway.buffer_holds_none", "the buffer holds no %s");
    private static final TextKey NO_PATTERN = TextKey.of("jsc.service.gateway.no_pattern", "no pattern crafts %s");
    private static final TextKey WOULD_NOT_STOP = TextKey.of("jsc.service.gateway.would_not_stop", "would not stop");
    private static final TextKey NOT_RUNNING = TextKey.of("jsc.service.gateway.not_running", "not running");
    private static final TextKey AMBIGUOUS_ID = TextKey.of("jsc.service.gateway.ambiguous_id",
            "more than one operation starts with %s; give more of the id");
    private static final TextKey LOG_RETURN_TO_BUFFER =
            TextKey.of("jsc.service.gateway.log.return_to_buffer", "return to buffer");
    private static final TextKey LOG_DROPPED =
            TextKey.of("jsc.service.gateway.log.dropped", "buffer full, %s dropped at the Gateway");
    /* How a request went, as the Gateway's log shows it. */
    private static final TextKey LOG_STOPPED = TextKey.of("jsc.service.gateway.log.stopped", "stopped");
    private static final TextKey LOG_PROCESS = TextKey.of("jsc.service.gateway.log.process", "process %s");
    private static final TextKey LOG_OK = TextKey.of("jsc.service.gateway.log.ok", "ok");
    private static final TextKey LOG_STARTED = TextKey.of("jsc.service.gateway.log.started", "started");
    private static final TextKey LOG_DONE = TextKey.of("jsc.service.gateway.log.done", "done");
    private static final TextKey LOG_PARTIAL = TextKey.of("jsc.service.gateway.log.partial", "partial");
    private static final TextKey LOG_FAILED = TextKey.of("jsc.service.gateway.log.failed", "failed");
    private static final TextKey LOG_RUNNING = TextKey.of("jsc.service.gateway.log.running", "running");
    private static final TextKey LOG_WAITING = TextKey.of("jsc.service.gateway.log.waiting", "waiting");
    private static final TextKey LOG_LOCKED = TextKey.of("jsc.service.gateway.log.locked", "locked");
    private static final TextKey LOG_PENDING = TextKey.of("jsc.service.gateway.log.pending", "pending");
    private static final TextKey LOG_DISCARDED = TextKey.of("jsc.service.gateway.log.discarded", "discarded");
    private static final TextKey LOG_UNKNOWN = TextKey.of("jsc.service.gateway.log.unknown", "unknown");
    private static final TextKey NO_SUCH_COMPUTER =
            TextKey.of("jsc.service.gateway.no_such_computer", "%s: no such computer on this network");
    private static final TextKey POWERED_OFF = TextKey.of("jsc.service.gateway.powered_off", "%s is powered off");
    private static final TextKey NO_REMOTE_PROGRAMS = TextKey.of("jsc.service.gateway.no_remote_programs",
            "%s does not take programs from other computers");
    private static final TextKey CANNOT_RUN =
            TextKey.of("jsc.service.gateway.cannot_run", "%s cannot run programs");
    private static final TextKey NO_RUNNER =
            TextKey.of("jsc.service.gateway.no_runner", "%s: nothing installed runs a program of this kind");
    private static final TextKey NO_MEMORY =
            TextKey.of("jsc.service.gateway.no_memory", "%s: %s MB will not fit in %s MB of free memory");
    private static final TextKey BUSY = TextKey.of("jsc.service.gateway.busy", "busy: %s calls a tick");
    private static final TextKey READING_OFF =
            TextKey.of("jsc.service.gateway.reading_off", "denied: reading the network is off");
    private static final TextKey OPERATIONS_OFF =
            TextKey.of("jsc.service.gateway.operations_off", "denied: operations are off");
    private static final TextKey NOT_IN_WORLD =
            TextKey.of("jsc.service.gateway.not_in_world", "the Gateway is not in a world");
    private static final TextKey NOT_LINKED =
            TextKey.of("jsc.service.gateway.not_linked", "the Gateway is not linked to a computer");
    private static final TextKey DISABLED =
            TextKey.of("jsc.service.gateway.disabled", "the Gateway is disabled on its computer");
    private static final TextKey WHICH_ITEM = TextKey.of("jsc.service.gateway.which_item", "which item?");
    private static final TextKey UNKNOWN_FLUID = TextKey.of("jsc.service.gateway.unknown_fluid", "unknown fluid: %s");
    private static final TextKey UNKNOWN_CHEMICAL =
            TextKey.of("jsc.service.gateway.unknown_chemical", "unknown chemical: %s");
    private static final TextKey TOO_MANY_WATCHES = TextKey.of("jsc.service.gateway.too_many_watches",
            "a computer watches %s names at most: stop watching one first");
    private static final TextKey UNKNOWN_ITEM = TextKey.of("jsc.service.gateway.unknown_item", "unknown item: %s");
    private static final TextKey NOT_ON_NETWORK =
            TextKey.of("jsc.service.gateway.not_on_network", "the computer is not on a network");
    private static final TextKey NO_MAINFRAME =
            TextKey.of("jsc.service.gateway.no_running_mainframe", "the network has no running Mainframe");

    /** Who is asking, from the other side: a ComputerCraft computer by its id. */
    public record Caller(int id) {

        public String label() {
            return "CC #" + id;
        }
    }

    private final NetworkGatewayBlockEntity gateway;
    private final ServerLevel level;
    private final IComputerTerminalHost terminal;
    private final ServerCliComputer shell;

    private GatewayService(final NetworkGatewayBlockEntity gateway, final ServerLevel level,
                           final IComputerTerminalHost terminal) {
        this.gateway = gateway;
        this.level = level;
        this.terminal = terminal;
        this.shell = new ServerCliComputer(terminal, level);
    }

    /**
     * The service for a linked Gateway; refused while the Gateway has no computer to answer for it, or its computer
     * disabled it.
     */
    public static GatewayService of(final NetworkGatewayBlockEntity gateway) throws GatewayRefusedException {
        if (!(gateway.getLevel() instanceof ServerLevel level)) {
            throw new GatewayRefusedException(NOT_IN_WORLD.text());
        }
        final IPeripheralOwner owner = gateway.owner();
        if (!(owner instanceof IComputerTerminalHost terminal) || !(owner instanceof BlockEntity)) {
            throw new GatewayRefusedException(NOT_LINKED.text());
        }
        if (owner.isDisabled(gateway.getBlockPos().asLong())) {
            throw new GatewayRefusedException(DISABLED.text());
        }
        return new GatewayService(gateway, level, terminal);
    }

    // Names

    /** The key a name on the other side stands for. */
    public static StorageKey resolve(final String name) throws GatewayRefusedException {
        if (name == null || name.isBlank()) {
            throw new GatewayRefusedException(WHICH_ITEM.text());
        }
        final String given = name.trim().toLowerCase(Locale.ROOT);
        if (given.startsWith(FLUID_PREFIX)) {
            final ResourceLocation id = ResourceLocation.tryParse(given.substring(FLUID_PREFIX.length()));
            final Fluid fluid = id == null ? null : BuiltInRegistries.FLUID.getOptional(id).orElse(null);
            if (fluid == null) {
                throw new GatewayRefusedException(UNKNOWN_FLUID.with(name));
            }
            return StorageKey.of(new FluidStack(fluid, 1));
        }
        if (given.startsWith(CHEMICAL_PREFIX)) {
            final ResourceLocation id = ResourceLocation.tryParse(given.substring(CHEMICAL_PREFIX.length()));
            // Only a chemical the game knows, as a fluid's or an item's name must be one it knows.
            if (id == null || !ChemicalBridges.exists(id)) {
                throw new GatewayRefusedException(UNKNOWN_CHEMICAL.with(name));
            }
            return StorageKey.chemical(id);
        }
        // A gas, a plasma and the other states of matter by their kind and their material: gas/jscore:hydrogen.
        final int slash = given.indexOf('/');
        if (slash > 0) {
            final StorageKey matter = StorageKey.byId(given.substring(0, slash) + "|" + given.substring(slash + 1));
            if (matter == null || !matter.isMatter()) {
                throw new GatewayRefusedException(UNKNOWN_CHEMICAL.with(name));
            }
            return matter;
        }
        final ResourceLocation id = ResourceLocation.tryParse(given.contains(":") ? given : "minecraft:" + given);
        final Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        if (item == null) {
            throw new GatewayRefusedException(UNKNOWN_ITEM.with(name));
        }
        return StorageKey.of(item);
    }

    /** The name the other side knows a key by. */
    public static String nameOf(final StorageKey key) {
        return switch (key.kind()) {
            case ITEM -> key.registryId().toString();
            case FLUID -> FLUID_PREFIX + key.registryId();
            case CHEMICAL -> CHEMICAL_PREFIX + key.registryId();
            default -> key.kind().serializedName() + "/" + key.registryId();
        };
    }

    /**
     * What the network holds of {@code name}, for the watches; none while the gateway cannot look, disabled or
     * refused, or for a name it does not know, which is not the same as holding nothing of it.
     */
    public static OptionalLong stockOf(final NetworkGatewayBlockEntity gateway, final String name) {
        try {
            final GatewayService service = of(gateway);
            return OptionalLong.of(service.storage().count(resolve(name)));
        } catch (final GatewayRefusedException refused) {
            return OptionalLong.empty();
        }
    }

    // Reads

    public long capacity(final Caller caller) throws GatewayRefusedException {
        read(caller, "capacity");
        final long value = shell.networkUse().capacity();
        charge(SigmaCosts.GLANCE_NETWORK);
        return value;
    }

    public long used(final Caller caller) throws GatewayRefusedException {
        read(caller, "used");
        final long value = shell.networkUse().stored();
        charge(SigmaCosts.GLANCE_NETWORK);
        return value;
    }

    /** Every kind of thing the network holds, by name, with its total. */
    public Map<String, Long> types(final Caller caller) throws GatewayRefusedException {
        read(caller, "types");
        final Map<String, Long> out = new LinkedHashMap<>();
        for (final Map.Entry<StorageKey, Long> entry : storage().query().entrySet()) {
            if (entry.getValue() > 0L) {
                out.put(nameOf(entry.getKey()), entry.getValue());
            }
        }
        charge(ROWS.at(out.size(), 0));
        return out;
    }

    public long total(final Caller caller, final String name) throws GatewayRefusedException {
        read(caller, "total " + name);
        final long value = storage().count(resolve(name));
        charge(SigmaCosts.READ);
        return value;
    }

    /** Which servers hold {@code name}, and how much each. */
    public List<Map<String, Object>> find(final Caller caller, final String name) throws GatewayRefusedException {
        read(caller, "find " + name);
        final List<Map<String, Object>> rows = new ArrayList<>();
        for (final Map.Entry<NodeUuid, Long> entry : storage().breakdown(resolve(name)).entrySet()) {
            if (entry.getValue() > 0L) {
                rows.add(luaTable("server", NetworkLookup.serverLabel(level, entry.getKey()),
                        "quantity", entry.getValue()));
            }
        }
        charge(ROWS.at(rows.size(), 0));
        return rows;
    }

    public List<Map<String, Object>> servers(final Caller caller) throws GatewayRefusedException {
        read(caller, "servers");
        final List<Map<String, Object>> rows = new ArrayList<>();
        for (final ICliComputer.ServerUse server : shell.servers()) {
            rows.add(luaTable("name", server.name(), "used", server.stored(), "capacity", server.capacity(),
                    "online", true));
        }
        charge(ROWS.at(rows.size(), 0));
        return rows;
    }

    /** The computers of this network, with the folders each shares. */
    public List<Map<String, Object>> computers(final Caller caller) throws GatewayRefusedException {
        read(caller, "computers");
        final Map<String, List<String>> sharesByHost = new LinkedHashMap<>();
        for (final ICliComputer.NetworkShare share : shell.networkShares()) {
            sharesByHost.computeIfAbsent(share.hostname(), k -> new ArrayList<>()).add(share.share().name());
        }
        final List<Map<String, Object>> rows = new ArrayList<>();
        for (final ICliComputer.RemoteHost host : shell.reachableHosts()) {
            rows.add(luaTable("name", host.hostname(), "label", host.name(), "os", host.os(), "type", host.type(),
                    "online", host.running(), "shares", sharesByHost.getOrDefault(host.hostname(), List.of())));
        }
        charge(ROWS.at(rows.size(), 0));
        return rows;
    }

    // Operations

    /** Pulls {@code quantity} of {@code name} from the network into the buffer; the operation's id. */
    public String pull(final Caller caller, final String name, final long quantity, @Nullable final String priority)
            throws GatewayRefusedException {
        final String what = "pull " + count(quantity) + " " + name;
        operations(caller, what);
        final StorageKey key = resolve(name);
        final NetworkSelectOperation op = mainframe().networkOperations().pull(key, demand(quantity),
                new BufferSink(gateway.buffer()), label(caller));
        if (op == null) {
            throw denied(caller, what, COULD_NOT_START.with("SELECT"));
        }
        op.setPriority(priorityOf(priority));
        op.abortWhen(gateway::isRemoved);
        op.onSettle(() -> settled(caller, op));
        return started(caller, what, op, SigmaCosts.SUBMIT);
    }

    /** Pushes up to {@code quantity} of {@code name} from the buffer into the network; the operation's id. */
    public String push(final Caller caller, final String name, final long quantity, @Nullable final String priority)
            throws GatewayRefusedException {
        final String what = "push " + count(quantity) + " " + name;
        operations(caller, what);
        final StorageKey key = resolve(name);
        // Asked for before the buffer is touched: with no Mainframe up it is refused here, and nothing left the buffer.
        final MainframeBlockEntity mainframe = mainframe();
        final ItemStackHandler buffer = gateway.buffer();
        final long wanted = demand(quantity);
        long taken = 0L;
        for (int slot = 0; slot < buffer.getSlots() && taken < wanted; slot++) {
            final ItemStack held = buffer.getStackInSlot(slot);
            if (!held.isEmpty() && StorageKey.of(held).equals(key)) {
                final int want = (int) Math.min(held.getCount(), wanted - taken);
                taken += buffer.extractItem(slot, want, false).getCount();
            }
        }
        if (taken == 0L) {
            throw denied(caller, what, BUFFER_HOLDS_NONE.with(name));
        }
        final NetworkInsertOperation op = mainframe.networkOperations().push(key, taken, label(caller));
        if (op == null) {
            returnToBuffer(key, taken, caller.label());
            throw denied(caller, what, COULD_NOT_START.with("INSERT"));
        }
        op.setPriority(priorityOf(priority));
        op.onSettle(() -> {
            returnToBuffer(key, op.leftover(), caller.label());
            settled(caller, op);
        });
        return started(caller, what, op, SigmaCosts.SUBMIT);
    }

    /** Asks the network to craft {@code quantity} of {@code name}; the operation's id. */
    public String craft(final Caller caller, final String name, final long quantity, @Nullable final String priority)
            throws GatewayRefusedException {
        final String what = "craft " + count(quantity) + " " + name;
        operations(caller, what);
        final StorageKey key = resolve(name);
        final NetworkOperationsService network = mainframe().networkOperations();
        final Text unavailable = network.refusal(EngineVerb.CRAFT);
        if (unavailable != null) {
            throw denied(caller, what, unavailable);
        }
        final INetworkOperation[] made = new INetworkOperation[1];
        final INetworkOperation op = network.craft(CraftRequest.of(key, demand(quantity), true, label(caller), () -> {
            if (made[0] != null) {
                settled(caller, made[0]);
            }
        }));
        if (op == null) {
            throw denied(caller, what, NO_PATTERN.with(name));
        }
        made[0] = op;
        op.setPriority(priorityOf(priority));
        return started(caller, what, op, SigmaCosts.SUBMIT);
    }

    /** One operation by id (or an unambiguous prefix), in flight or settled this past hour; null when unknown. */
    @Nullable
    public Map<String, Object> operation(final Caller caller, final String id) throws GatewayRefusedException {
        read(caller, "operation " + id);
        charge(SigmaCosts.READ);
        final MainframeBlockEntity mainframe = mainframe();
        final List<INetworkOperation> lives = liveMatching(mainframe, id);
        final List<OperationRecord> records = new ArrayList<>();
        final long now = mainframe.getLevel() == null ? 0L : mainframe.getLevel().getGameTime();
        for (final OperationRecord record : mainframe.recentOperations()) {
            // Settled this past hour only: the log keeps its last few however long ago they settled.
            if (matches(record.id(), id) && now - record.settledAt() <= HOUR_TICKS) {
                records.add(record);
            }
        }
        if (lives.size() + records.size() > 1) {
            throw denied(caller, "operation " + id, AMBIGUOUS_ID.with(id));
        }
        if (!lives.isEmpty()) {
            return luaTable(lives.get(0).liveRecord());
        }
        return records.isEmpty() ? null : luaTable(records.get(0));
    }

    /** Every operation in flight on the network. */
    public List<Map<String, Object>> operations(final Caller caller) throws GatewayRefusedException {
        read(caller, "operations");
        final List<Map<String, Object>> rows = new ArrayList<>();
        for (final OperationRecord record : mainframe().activeOperationRecords()) {
            rows.add(luaTable(record));
        }
        charge(ROWS.at(rows.size(), 0));
        return rows;
    }

    /** Stops an operation in flight; whether one by that id was still running. */
    public boolean cancel(final Caller caller, final String id) throws GatewayRefusedException {
        final String what = "cancel " + id;
        operations(caller, what);
        charge(SigmaCosts.SUBMIT);
        final MainframeBlockEntity mainframe = mainframe();
        final List<INetworkOperation> lives = liveMatching(mainframe, id);
        if (lives.size() > 1) {
            throw denied(caller, what, AMBIGUOUS_ID.with(id));
        }
        if (!lives.isEmpty()) {
            final UUID live = lives.get(0).operationId();
            final boolean stopped = mainframe.cancelOperation(live);
            gateway.logged(caller.label(), what, (stopped ? LOG_STOPPED : WOULD_NOT_STOP).text(),
                    stopped ? GatewayLog.Tone.OK : GatewayLog.Tone.BUSY);
            return stopped;
        }
        gateway.logged(caller.label(), what, NOT_RUNNING.text(), GatewayLog.Tone.BUSY);
        return false;
    }

    /** Starts a compiled program on another computer of the network, as its prompt would; the process id. */
    public int run(final Caller caller, final String computer, final String program, final List<String> args,
                   @Nullable final String priority) throws GatewayRefusedException {
        final String what = "run " + program + " on " + computer;
        operations(caller, what);
        final ServerCliComputer remote = shell.remoteShell(computer);
        if (remote == null) {
            throw denied(caller, what, NO_SUCH_COMPUTER.with(computer));
        }
        if (!remote.running()) {
            throw denied(caller, what, POWERED_OFF.with(computer));
        }
        if (!remote.remoteAllowed()) {
            throw denied(caller, what, NO_REMOTE_PROGRAMS.with(computer));
        }
        if (!(remote.machine() instanceof AbstractComputerBlockEntity machine)) {
            throw denied(caller, what, CANNOT_RUN.with(computer));
        }
        final ProgramLauncher.Launch launch = ProgramLauncher.launch(machine, program, remote::readFile,
                new ArrayList<>(args), IProgramParent.NONE, programPriorityOf(priority), 0);
        if (!launch.ok()) {
            throw denied(caller, what, switch (launch.refusal()) {
                case NO_RUNNER -> NO_RUNNER.with(program);
                case NO_MEMORY -> NO_MEMORY.with(computer, launch.roomMb(), launch.freeMb());
                case UNREADABLE, NOT_STARTED -> CliTexts.SAID_BY.with(computer, launch.message());
            });
        }
        gateway.stats().count(GatewayStats.Kind.OPERATION, now());
        gateway.logged(caller.label(), what, LOG_PROCESS.with(launch.id()), GatewayLog.Tone.OK);
        charge(SigmaCosts.SUBMIT);
        return launch.id();
    }

    // Watches and the log

    /** Asks to be told when the total of {@code name} changes; the total now. */
    public long watch(final Caller caller, final String name) throws GatewayRefusedException {
        read(caller, "watch " + name);
        final StorageKey key = resolve(name);
        // A computer watches so many names at most: each is looked up every second, at its host's cost.
        if (!gateway.watchesOf(caller.id()).containsKey(nameOf(key))
                && gateway.watchesOf(caller.id()).size() >= MOST_WATCHES) {
            throw denied(caller, "watch " + nameOf(key), TOO_MANY_WATCHES.with(MOST_WATCHES));
        }
        final long total = storage().count(key);
        gateway.watch(caller.id(), nameOf(key), total);
        gateway.logged(caller.label(), "watch " + nameOf(key), LOG_OK.text(), GatewayLog.Tone.OK);
        charge(SigmaCosts.READ);
        return total;
    }

    /** Stops watching {@code name}; whether it was being watched. */
    public boolean unwatch(final Caller caller, final String name) throws GatewayRefusedException {
        admit(caller, "unwatch " + name);
        final boolean was = gateway.unwatch(caller.id(), nameOf(resolve(name)));
        charge(SigmaCosts.GLANCE_NETWORK);
        return was;
    }

    /** Writes a line into the Gateway's log, signed by the caller: {@code error}, {@code warn} or anything else. */
    public void log(final Caller caller, final String levelName, final String text) throws GatewayRefusedException {
        admit(caller, "log");
        final String kind = TextBounds.clip(levelName, WHAT_LENGTH).toLowerCase(Locale.ROOT);
        final GatewayLog.Tone tone = kind.startsWith("err") ? GatewayLog.Tone.DENIED
                : kind.startsWith("warn") ? GatewayLog.Tone.BUSY : GatewayLog.Tone.OK;
        final String line = TextBounds.clip(text, WHAT_LENGTH);
        // The level is the caller's own word for it, written down as it was given.
        gateway.logged(caller.label(), line, Text.literal(kind.isEmpty() ? "info" : kind), tone);
        charge(SigmaCosts.GLANCE_NETWORK);
    }

    // The gate every request goes through

    /** Counts the call against the cap; refused once the tick's calls are spent. */
    private void admit(final Caller caller, final String what) throws GatewayRefusedException {
        if (!gateway.admit()) {
            throw denied(caller, what, BUSY.with(gateway.permissions().callCap()));
        }
    }

    private void read(final Caller caller, final String what) throws GatewayRefusedException {
        admit(caller, what);
        if (!gateway.permissions().read()) {
            throw denied(caller, what, READING_OFF.text());
        }
    }

    private void operations(final Caller caller, final String what) throws GatewayRefusedException {
        admit(caller, what);
        if (!gateway.permissions().operations()) {
            throw denied(caller, what, OPERATIONS_OFF.text());
        }
    }

    private GatewayRefusedException denied(final Caller caller, final String what, final Text why) {
        gateway.logged(caller.label(), what, why, GatewayLog.Tone.DENIED);
        return new GatewayRefusedException(why);
    }

    private void charge(final int credits) {
        gateway.charge(credits);
    }

    private long now() {
        return level.getGameTime();
    }

    private NetworkStorage storage() throws GatewayRefusedException {
        final NetworkUuid net = terminal.networkUuid();
        if (net == null) {
            throw new GatewayRefusedException(NOT_ON_NETWORK.text());
        }
        return NetworkStorage.of(level, net);
    }

    private MainframeBlockEntity mainframe() throws GatewayRefusedException {
        final MainframeBlockEntity mainframe = shell.mainframe();
        if (mainframe == null || !mainframe.isRunning()) {
            throw new GatewayRefusedException(NO_MAINFRAME.text());
        }
        return mainframe;
    }

    /** Signs an operation the way the network's log wants it: the host, then who asked through it. */
    private String label(final Caller caller) {
        return MoveLabels.via(shell.hostname(), caller.label());
    }

    private OperationPriority priorityOf(@Nullable final String name) {
        final OperationPriority asked = name == null ? OperationPriority.DEFAULT
                : OperationPriority.fromKeyword(name).orElse(OperationPriority.DEFAULT);
        return gateway.permissions().cap(asked);
    }

    /*
     * The level a program it starts runs at: what was asked, never above the gateway's ceiling, which no request
     * through it outranks, whether it starts an Operation or a program.
     */
    private ProgramPriority programPriorityOf(@Nullable final String name) {
        final ProgramPriority asked = ProgramPriority.named(name);
        final OperationPriority ceiling = gateway.permissions().cap(OperationPriority.HIGH);
        final ProgramPriority most = ceiling.compareTo(OperationPriority.MEDIUM) < 0 ? ProgramPriority.LOW
                : ceiling.compareTo(OperationPriority.HIGH) < 0 ? ProgramPriority.MEDIUM : ProgramPriority.HIGH;
        return rank(asked) <= rank(most) ? asked : most;
    }

    /* How high a program's level stands, the one that runs only when all else waits lowest. */
    private static int rank(final ProgramPriority priority) {
        return switch (priority) {
            case IDLE -> 0;
            case LOW -> 1;
            case MEDIUM -> 2;
            case HIGH -> 3;
        };
    }

    private String started(final Caller caller, final String what, final INetworkOperation op, final int cost) {
        gateway.stats().count(GatewayStats.Kind.OPERATION, now());
        gateway.logged(caller.label(), what, LOG_STARTED.text(), GatewayLog.Tone.BUSY);
        charge(cost);
        return op.operationId().toString();
    }

    /** An operation the caller started has settled: the log and the computer both hear how it went. */
    private void settled(final Caller caller, final INetworkOperation op) {
        final OperationRecord record = op.toRecord();
        gateway.logged(caller.label(), typeName(record.type()) + " " + record.moved() + " " + nameOf(record.key()),
                statusText(record.status()), record.status() == OperationRecord.STATUS_COMPLETED ? GatewayLog.Tone.OK
                        : record.status() == OperationRecord.STATUS_PARTIAL ? GatewayLog.Tone.BUSY : GatewayLog.Tone.DENIED);
        gateway.eventTo(caller.id(), EVENT_OPERATION, op.operationId().toString(), status(record.status()));
    }

    /** The same state as the Gateway's log shows it, in the language of whoever reads the log. */
    private static Text statusText(final byte status) {
        return (switch (status) {
            case OperationRecord.STATUS_COMPLETED -> LOG_DONE;
            case OperationRecord.STATUS_PARTIAL -> LOG_PARTIAL;
            case OperationRecord.STATUS_FAILED -> LOG_FAILED;
            case OperationRecord.STATUS_PROCESSING -> LOG_RUNNING;
            case OperationRecord.STATUS_WAITING -> LOG_WAITING;
            case OperationRecord.STATUS_RESOURCE_LOCKED -> LOG_LOCKED;
            case OperationRecord.STATUS_PENDING -> LOG_PENDING;
            case OperationRecord.STATUS_DISCARDED -> LOG_DISCARDED;
            default -> LOG_UNKNOWN;
        }).text();
    }

    /**
     * Puts items that left the buffer for the network back into it. The buffer may have refilled while they were
     * away, so whatever no longer fits is dropped at the Gateway and logged rather than lost.
     */
    public static void returnToBuffer(final ServerLevel level, final NetworkGatewayBlockEntity gateway,
                               final StorageKey key, final long amount, final String by) {
        // A Gateway broken meanwhile has dropped its buffer already: nothing put into it now would be seen again.
        final long held = gateway.isRemoved() ? 0L : new BufferSink(gateway.buffer()).insert(key, amount, false);
        long left = amount - held;
        if (left <= 0L) {
            return;
        }
        final long dropped = left;
        final BlockPos at = gateway.getBlockPos();
        final int max = Math.max(1, key.prototype().getMaxStackSize());
        while (left > 0L) {
            final int batch = (int) Math.min(left, max);
            Containers.dropItemStack(level, at.getX() + 0.5D, at.getY() + 1.0D, at.getZ() + 0.5D, key.stack(batch));
            left -= batch;
        }
        gateway.logged(by, LOG_RETURN_TO_BUFFER.text(), LOG_DROPPED.with(dropped), GatewayLog.Tone.BUSY);
    }

    private void returnToBuffer(final StorageKey key, final long amount, final String by) {
        returnToBuffer(level, gateway, key, amount, by);
    }

    /** The live operations an id or a prefix of one names; one entry when it is unambiguous. */
    private List<INetworkOperation> liveMatching(final MainframeBlockEntity mainframe, final String id) {
        final List<INetworkOperation> found = new ArrayList<>();
        for (final INetworkOperation live : mainframe.liveOperations()) {
            if (matches(live.operationId(), id)) {
                found.add(live);
            }
        }
        return found;
    }

    private static boolean matches(final UUID id, final String asked) {
        final String prefix = asked == null ? "" : asked.trim().toLowerCase(Locale.ROOT);
        return !prefix.isEmpty() && id.toString().startsWith(prefix);
    }

    private static long demand(final long quantity) {
        return quantity <= 0L ? Long.MAX_VALUE : quantity;
    }

    private static String count(final long quantity) {
        return quantity <= 0L ? "all" : Long.toString(quantity);
    }

    private static Map<String, Object> luaTable(final OperationRecord record) {
        return luaTable("id", record.id().toString(), "type", typeName(record.type()),
                "status", status(record.status()), "item", record.key() == null ? "" : nameOf(record.key()),
                "requested", record.requested(), "moved", record.moved(),
                "priority", record.priority().serializedName());
    }

    /** A table for the other side, its field names first and their values after each: names a program reads by. */
    private static Map<String, Object> luaTable(final Object... pairs) {
        final Map<String, Object> made = new LinkedHashMap<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            made.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return made;
    }

    /** The one word the other side gets for an operation's state, the same the prompt prints. */
    public static String status(final byte status) {
        return switch (status) {
            case OperationRecord.STATUS_COMPLETED -> "done";
            case OperationRecord.STATUS_PARTIAL -> "partial";
            case OperationRecord.STATUS_FAILED -> "failed";
            case OperationRecord.STATUS_PROCESSING -> "running";
            case OperationRecord.STATUS_WAITING -> "waiting";
            case OperationRecord.STATUS_RESOURCE_LOCKED -> "locked";
            case OperationRecord.STATUS_PENDING -> "pending";
            case OperationRecord.STATUS_DISCARDED -> "discarded";
            default -> "unknown";
        };
    }

    private static String typeName(final byte type) {
        return switch (type) {
            case OperationRecord.TYPE_SELECT -> "pull";
            case OperationRecord.TYPE_INSERT -> "push";
            case OperationRecord.TYPE_DELETE -> "delete";
            case OperationRecord.TYPE_MOVE -> "move";
            case OperationRecord.TYPE_CRAFT -> "craft";
            case OperationRecord.TYPE_ANALYZE -> "analyze";
            case OperationRecord.TYPE_REINDEX -> "reindex";
            case OperationRecord.TYPE_VACUUM -> "vacuum";
            case OperationRecord.TYPE_DROP -> "drop";
            case OperationRecord.TYPE_UPDATE -> "update";
            case OperationRecord.TYPE_RUN -> "run";
            case OperationRecord.TYPE_FETCH -> "fetch";
            case OperationRecord.TYPE_STORE -> "store";
            case OperationRecord.TYPE_SAMPLE -> "sample";
            case OperationRecord.TYPE_TRAIN -> "train";
            case OperationRecord.TYPE_INFER -> "infer";
            case OperationRecord.TYPE_LOAD -> "load";
            case OperationRecord.TYPE_LOCK -> "lock";
            case OperationRecord.TYPE_UNLOCK -> "unlock";
            case OperationRecord.TYPE_SEND -> "send";
            case OperationRecord.TYPE_RECEIVE -> "receive";
            case OperationRecord.TYPE_BACKUP -> "backup";
            case OperationRecord.TYPE_RESTORE -> "restore";
            case OperationRecord.TYPE_MIGRATE -> "migrate";
            case OperationRecord.TYPE_SCRUB -> "scrub";
            case OperationRecord.TYPE_EXPORT -> "export";
            case OperationRecord.TYPE_COMPOSED -> "composed";
            case OperationRecord.TYPE_OPTIMIZE -> "optimize";
            case OperationRecord.TYPE_CRACK -> "crack";
            default -> "operation";
        };
    }
}
