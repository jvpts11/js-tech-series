/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.machine.IqlService;
import dev.jstech.computers.machine.IqlTables;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.program.iql.IIqlCondition;
import dev.jstech.computers.program.iql.IIqlRequest;
import dev.jstech.computers.program.iql.IIqlView;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlRedstoneStatement;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.program.cli.ICliWifi;
import dev.jstech.computers.program.cli.SecureRun;
import dev.jstech.computers.program.iql.IqlVerb;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wan.FederatedNetwork;
import dev.jstech.computers.wan.FederatedNetworks;
import dev.jstech.computers.wireless.WifiJoin;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwnerSupport;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A shell's network: the other machines it reaches, what the network holds, and the Operations and IQL it asks of
 * it. Effecting verbs route through the same Mainframe dispatch the graphical terminal uses. The layer of
 * {@link ServerCliComputer} over its files.
 */
abstract class ServerCliNetwork extends ServerCliFiles {

    protected ServerCliNetwork(final IComputerTerminalHost host, final ServerLevel level,
                               @Nullable final ServerPlayer typist) {
        super(host, level, typist);
    }

    @Override
    public boolean onNetwork() {
        // The process keeping the network up ended takes it down with it, until it is started again.
        final ComputerConsoleState console = host.console();
        if (console != null && console.networkDown(level.getGameTime())) {
            return false;
        }
        return networkReads().online();
    }

    @Override
    public String networkId() {
        return networkReads().id();
    }

    @Override
    public boolean isMainframe() {
        return networkReads().isMainframe();
    }

    @Override
    public boolean wifiCard() {
        return ServerCliWifi.card(hostBlock);
    }

    @Override
    public String wifiStandard() {
        return ServerCliWifi.standard(hostBlock);
    }

    @Override
    public List<ICliWifi.Wifi> wifiInReach() {
        return ServerCliWifi.inReach(hostBlock, level);
    }

    @Override
    public WifiJoin joinWifi(final String name, final String password) {
        return ServerCliWifi.join(hostBlock, level, name, password);
    }

    @Override
    public WifiJoin joinWifiByKey(final String name, final String psk) {
        return ServerCliWifi.joinByKey(hostBlock, level, name, psk);
    }

    @Override
    public boolean wifiRadio() {
        return ServerCliWifi.radio(hostBlock);
    }

    @Override
    public void setWifiRadio(final boolean on) {
        ServerCliWifi.setRadio(hostBlock, on);
    }

    @Override
    @Nullable
    public ICliWifi.Wifi wifiOn() {
        return ServerCliWifi.on(hostBlock, level);
    }

    @Override
    public List<String> wifiRemembered() {
        return ServerCliWifi.remembered(hostBlock, level);
    }

    /**
     * Every machine on this network a remote shell can reach, keyed by host name: the Mainframe, the personal
     * computers, and the servers in their racks, for callers outside the CLI (Remote Control's list). The local
     * machine is left out, since you cannot ssh into the terminal you are already sitting at, and so is one that
     * lets nobody in: {@code config remote off} keeps Remote Control out as it does ssh.
     */
    public Map<String, BlockEntity> remoteMachines() {
        final Map<String, BlockEntity> machines = remotes().machines();
        machines.values().removeIf(machine -> machine instanceof IComputerTerminalHost there
                && !RemoteComputerService.letsOthersIn(there));
        return machines;
    }

    /** The machine on this network that {@code name} picks out, as its own shell; null when none or several. */
    @Nullable
    public ServerCliComputer remoteShell(final String name) {
        return remotes().find(name);
    }

    /** Whether this machine takes programs and commands from the other computers on its network. */
    public boolean remoteAllowed() {
        final ComputerConsoleState console = host.console();
        return console != null && console.settings().remoteAllowed();
    }

    @Override
    public List<RemoteHost> reachableHosts() {
        return remotes().hosts();
    }

    @Override
    public OpResult sshConnect(final String hostname) {
        return AtTerminal.of(session, () -> remotes().connect(hostname));
    }

    @Override
    public SecureRun sshRun(final String hostname, final String line, final int width) {
        return AtTerminal.of(session, () -> remotes().run(hostname, line, width));
    }

    @Override
    public OpResult zoneLogin(final String zone) {
        return AtTerminal.of(session, () -> remotes().zoneLogin(zone));
    }

    @Override
    public OpResult sshDisconnect() {
        return AtTerminal.of(session, () -> remotes().disconnect());
    }

    @Override
    public String sshSession() {
        // Asked of this shell's own terminal, whichever is being spoken for: a session's prompt names its near end.
        return AtTerminal.of(session, () -> remotes().session());
    }

    @Override
    public boolean takeLostSession() {
        final ComputerConsoleState console = host.console();
        return console != null && AtTerminal.of(session, console::takeLostSession);
    }

    @Override
    public List<NetworkShare> networkShares() {
        return remotes().networkShares();
    }

    @Override
    public NetSummary network() {
        return networkReads().summary();
    }

    @Override
    public List<FederatedNetwork> federatedNetworks() {
        return host.networkUuid() == null ? List.of() : FederatedNetworks.of(level, host.networkUuid());
    }

    @Override
    public List<StoredItem> query(final IIqlCondition where, final String server, final int limit) {
        return networkReads().query(where, server, limit);
    }

    @Override
    public List<StoredItem> queryObject(final String object, final IIqlCondition where, final String server,
                                        final int limit) {
        if (!IqlTables.INVENTORY_TABLE.equalsIgnoreCase(object)) {
            return networkReads().queryObject(object, where, server, limit);
        }
        // What the player typing carries, a row a stack, with the slot it is in.
        final List<StoredItem> rows = new ArrayList<>();
        if (typist != null) {
            final List<ItemStack> carried = typist.getInventory().items;
            for (int slot = 0; slot < carried.size() && (limit <= 0 || rows.size() < limit); slot++) {
                final ItemStack stack = carried.get(slot);
                if (!stack.isEmpty() && IqlTables.keeps(where, IqlTables.inventoryRow(stack))) {
                    rows.add(new StoredItem(GameText.of(stack.getHoverName()), stack.getCount(),
                            Text.literal(Integer.toString(slot)),
                            BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()));
                }
            }
        }
        return rows;
    }

    @Override
    public IqlTable queryTable(final String object, final IIqlCondition where, final String server, final int limit,
                               final String orderBy, final boolean descending) {
        if (IqlTables.INVENTORY_TABLE.equalsIgnoreCase(object)) {
            return IqlTables.inventory(typist, where, limit, orderBy, descending);
        }
        return networkReads().queryTable(object, where, server, limit, orderBy, descending);
    }

    /** The player typing has a table of their own, what they carry; anywhere else it is said why there is none. */
    @Override
    @Nullable
    public Text tableProblem(final String object) {
        if (IqlTables.INVENTORY_TABLE.equalsIgnoreCase(object) && typist != null) {
            return null;
        }
        return networkReads().tableProblem(object);
    }

    @Override
    public List<ServerUse> servers() {
        return networkReads().servers();
    }

    @Override
    public ServerUse networkUse() {
        return networkReads().use();
    }

    @Override
    public List<Holding> find(final String item) {
        return networkReads().find(item);
    }

    @Override
    public List<ItemMatch> matching(final String text) {
        return networkReads().matching(text);
    }

    @Override
    public List<String> itemsBeginning(final String typed, final int most) {
        return networkReads().itemsBeginning(typed, most);
    }

    @Override
    public ItemDetail itemDetail(final String id) {
        return networkReads().itemDetail(id);
    }

    @Override
    public OpResult select(final String item, final long quantity) {
        return select(item, quantity, MoveLabels.SHELL);
    }

    @Override
    public OpResult select(final String item, final long quantity, final String origin) {
        return operations().select(item, quantity, origin);
    }

    @Override
    public OpResult takeToHand(final String item, final long quantity) {
        return operations().takeToHand(typist, item, quantity, MoveLabels.SHELL);
    }

    @Override
    public OpResult storeFromHand(final long quantity) {
        return operations().storeFromHand(typist, quantity, MoveLabels.SHELL);
    }

    @Override
    public OpResult fillHeld(final String item) {
        return operations().fillHeld(typist, item, MoveLabels.SHELL);
    }

    @Override
    public List<OperationStat> operationStats() {
        return mainframeStats().work();
    }

    @Override
    public int peakOperationsToday() {
        return mainframeStats().peakToday();
    }

    @Override
    public OpResult repriorityOperation(final String id, final String priority) {
        return operations().reprioritise(id, priority);
    }

    public OpResult cancelOperation(final String id) {
        return operations().cancel(id);
    }

    @Override
    public OpResult insert(final String item, final long quantity) {
        return operations().insert(item, quantity, OperationPriority.DEFAULT, MoveLabels.SHELL);
    }

    @Override
    public OpResult insert(final String item, final long quantity, final String origin) {
        return operations().insert(item, quantity, OperationPriority.DEFAULT, origin);
    }

    @Override
    public OpResult craft(final String item, final long quantity) {
        return operations().craft(item, quantity, OperationPriority.DEFAULT, MoveLabels.SHELL);
    }

    @Override
    public OpResult craft(final String item, final long quantity, final String origin) {
        return operations().craft(item, quantity, OperationPriority.DEFAULT, origin);
    }

    @Override
    public OpResult lock(final String item, final long quantity) {
        return operations().lock(item, quantity);
    }

    @Override
    public OpResult unlock(final String item) {
        return operations().unlock(item);
    }

    @Override
    public List<StoredItem> locks() {
        return operations().locks();
    }

    @Override
    public List<LockRow> lockRows() {
        return operations().lockRows();
    }

    @Override
    public List<ActiveOp> activeOps() {
        return operations().list();
    }

    @Override
    public OpResult maintenance(final IqlVerb action) {
        return operations().maintenance(action);
    }

    @Override
    public List<String> peripherals() {
        if (hostBlock instanceof IPeripheralOwnerSupport owner) {
            final List<String> rows = new ArrayList<>();
            for (final long endpoint : owner.peripheralEndpoints()) {
                final BlockPos pos = BlockPos.of(endpoint);
                rows.add(level.getBlockState(pos).getBlock().getName().getString()
                        + " @ " + pos.getX() + "," + pos.getY() + "," + pos.getZ());
            }
            return rows;
        }
        return List.of();
    }

    @Override
    public OpResult engineControl(final String action) {
        return iql().control(action);
    }

    @Override
    public OpResult engineRole(final String word) {
        return iql().role(word);
    }

    @Override
    public List<ServiceStatus> services() {
        return packages().mirror().services();
    }

    @Override
    public boolean iqlEngineInstalled() {
        return iql().installed();
    }

    /**
     * An INSERT FROM INVENTORY takes from the player typing it and a MOVE TO INVENTORY hands to them, nobody else, so
     * both are done here, where the shell knows who that is; the network's language itself, run by a script or a
     * service, has nobody's inventory.
     */
    @Override
    public OpResult execute(final IqlOperation op) {
        if (op.fromInventory()) {
            return operations().insertFromInventory(typist, op, MoveLabels.IQL);
        }
        if (op.toInventory()) {
            return operations().moveToInventory(typist, op);
        }
        return iql().execute(op);
    }

    @Override
    public OpResult request(final IIqlRequest request) {
        return iql().request(request);
    }

    @Override
    public OpResult setRedstone(final IqlRedstoneStatement statement, final String by) {
        return IqlRedstoneSetter.apply(level, host, statement, by);
    }

    @Override
    public StatementResult runStatement(final String statement, final int rowLimit) {
        final IqlService iql = iql();
        return iql.answerOf(iql.run(statement, rowLimit, typedView(iql.view())), typistId());
    }

    @Override
    public List<StatementResult> runStatements(final String text, final int rowLimit) {
        final IqlService iql = iql();
        return iql.runScript(text, rowLimit, typedView(iql.view())).stream()
                .map(answer -> iql.answerOf(answer.outcome(), typistId())).toList();
    }

    /*
     * A statement typed at this prompt is read and done through the machine's own view, except what is the player's:
     * the {@code inventory} table, an INSERT FROM INVENTORY and a MOVE TO INVENTORY, which only the player typing has.
     */
    private IIqlView typedView(final IIqlView machine) {
        return new IIqlView() {
            @Override
            public List<StoredItem> queryObject(final String object, final IIqlCondition where, final String server,
                                                final int limit) {
                return IqlTables.INVENTORY_TABLE.equalsIgnoreCase(object)
                        ? ServerCliNetwork.this.queryObject(object, where, server, limit)
                        : machine.queryObject(object, where, server, limit);
            }

            @Override
            public IqlTable queryTable(final String object, final IIqlCondition where, final String server,
                                       final int limit, final String orderBy, final boolean descending) {
                return IqlTables.INVENTORY_TABLE.equalsIgnoreCase(object)
                        ? ServerCliNetwork.this.queryTable(object, where, server, limit, orderBy, descending)
                        : machine.queryTable(object, where, server, limit, orderBy, descending);
            }

            @Override
            public Text tableProblem(final String object) {
                return IqlTables.INVENTORY_TABLE.equalsIgnoreCase(object)
                        ? ServerCliNetwork.this.tableProblem(object) : machine.tableProblem(object);
            }

            @Override
            public OpResult execute(final IqlOperation operation) {
                return operation.playersOwn() ? ServerCliNetwork.this.execute(operation)
                        : machine.execute(operation);
            }

            @Override
            public OpResult request(final IIqlRequest request) {
                return machine.request(request);
            }

            @Override
            public OpResult setRedstone(final IqlRedstoneStatement redstone, final String by) {
                return machine.setRedstone(redstone, by);
            }

            @Override
            public long fileSize(final String path) {
                return ServerCliNetwork.this.fileSize(path);
            }

            @Override
            public NodeUuid node() {
                return ServerCliNetwork.this.hostNode();
            }

            @Override
            public String origin() {
                return ServerCliNetwork.this.originLabel();
            }
        };
    }

    /* Who is typing, for what a big query's work is credited to; none for a script. */
    @Nullable
    private UUID typistId() {
        return typist == null ? null : typist.getUUID();
    }
}
