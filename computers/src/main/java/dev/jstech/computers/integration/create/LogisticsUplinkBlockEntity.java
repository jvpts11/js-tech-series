/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.computers.wan.ForeignSupplies;
import dev.jstech.computers.wan.IForeignSupply;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.LongField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.BlockDrops;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A Logistics Uplink's own state (computers/docs/design/implementation.md, "Create"): the door between the network at
 * its back and Create's logistics network. A Create Packager stands against its item face as against a chest, and a
 * Stock Link on that Packager joins Create's network: Create then sees the network's storage as that chest's stock,
 * packs what it is asked for out of it, and unpacks into it what comes for the Packager's address. The uplink reads
 * Create's stock back for the network, orders from it to that address, and, while FOR CRAFTS is on, lets the network's
 * crafts order from it what they lack. Each package is a move in its activity and an Operation in the network's log.
 */
@TextHolder
public final class LogisticsUplinkBlockEntity extends SyncedBlockEntity {

    /** The name a player gave it; empty until one is given, when it answers to the word for it. */
    private final ValueField<String> name = fields().value("UplinkName", Codec.STRING, "").save().toClient();
    /** What it lets Create see: {@link #EVERYTHING}, {@link #ONLY_THESE} or {@link #ALL_BUT_THESE}. */
    private final IntField shows = fields().integer("Shows", EVERYTHING).save().toClient();
    /** The items its filter names. */
    private final ValueField<List<ItemStack>> filter = fields().value("Filter",
            ItemStack.OPTIONAL_CODEC.listOf(), blankFilter()).save().toClient();
    /** How many of each kind it keeps, never sent away. */
    private final LongField keep = fields().longInteger("Keep", STARTING_KEEP).save().toClient();
    /** Whether Create may take from the network through it. */
    private final BoolField takesOrders = fields().flag("TakesOrders", true).save().toClient();
    /** Whether the network's crafts may order from Create through it what they lack. */
    private final BoolField forCrafts = fields().flag("ForCrafts", true).save().toClient();
    /** Whether a Packager with a Stock Link stands against its item face. */
    private final BoolField linked = fields().flag("Linked", false).toClient();
    /** That Packager's address. */
    private final ValueField<String> address = fields().value("Address", Codec.STRING, "").toClient();
    /** The network at its back, as its screen names it. */
    private final ValueField<String> networkName = fields().value("NetworkName", Codec.STRING, "").toClient();
    /** What it did lately. */
    private final ValueField<UplinkActivity> activity = fields().value("Activity", UplinkActivity.CODEC,
            UplinkActivity.NONE).save().toClient();
    /** The orders it placed that wait for their package. */
    private final ValueField<List<Order>> orders = fields().value("Orders", Order.CODEC.listOf(), List.of()).save();
    private final UplinkInventory inventory = new UplinkInventory(this);
    private final IForeignSupply supply = new CreateStockSupply();
    /* The network at its back, worked out every tick; the logistics network, and Create's stock, every second. */
    private @Nullable NetworkUuid network;
    private ILogistics.@Nullable Link link;
    private Map<StorageKey, Long> createStock = Map.of();
    private int clock;
    /* What went out and came in this tick, written down at the next as one move a kind. */
    private final Map<StorageKey, Long> packedNow = new LinkedHashMap<>();
    private final Map<StorageKey, Long> unpackedNow = new LinkedHashMap<>();
    private final Map<Across, Long> acrossNow = new LinkedHashMap<>();

    /** It lets Create see every kind of item. */
    public static final int EVERYTHING = 0;
    /** It lets Create see only the kinds its filter names. */
    public static final int ONLY_THESE = 1;
    /** It lets Create see every kind but those its filter names. */
    public static final int ALL_BUT_THESE = 2;
    /** How many kinds its filter names. */
    public static final int FILTER_SLOTS = 3;
    /** How many of each kind a new uplink keeps. */
    public static final long STARTING_KEEP = 64;
    /** The longest name it takes. */
    public static final int MAX_NAME = 32;
    /** How often it reads Create's network, in ticks. */
    public static final int READ_EVERY = 20;
    /* How long an order made for a craft may wait for its package, in ticks, before the craft gives up on it. */
    private static final long ORDER_WAITS = 20L * 60 * 5;

    /** What an uplink with no name of its own answers to. */
    public static final TextKey DEFAULT_NAME = TextKey.of("jsc.logistics_uplink.default_name", "Logistics Uplink");
    static final TextKey SUPPLY_NAME = TextKey.of("jsc.logistics_uplink.supply", "Create (%s)");
    static final TextKey NOT_DELIVERED = TextKey.of("jsc.logistics_uplink.not_delivered",
            "Create's logistics network did not deliver %s in time");
    static final TextKey NO_ORDER = TextKey.of("jsc.logistics_uplink.no_order",
            "Create's logistics network took no order for %s");
    static final TextKey TAKEN_ACROSS = TextKey.of("jsc.logistics_uplink.taken_across",
            "Taken across the line for a package of Create's, by %s");

    public LogisticsUplinkBlockEntity(final BlockPos pos, final BlockState state) {
        super(IntegrationBlocks.LOGISTICS_UPLINK_BE.get(), pos, state);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final LogisticsUplinkBlockEntity uplink) {
        if (level instanceof ServerLevel server) {
            uplink.tick(server);
        }
    }

    /** The uplink whose block entity {@code there} is, or null. */
    public static @Nullable LogisticsUplinkBlockEntity of(final Object there) {
        return there instanceof LogisticsUplinkBlockEntity uplink ? uplink : null;
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        withdraw();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        withdraw();
    }

    /** What its item face shows the Packager against it. */
    public IItemHandler inventory() {
        return inventory;
    }

    /** The name a player gave it; empty while it has none. */
    public String name() {
        final String given = name.get();
        return given == null ? "" : given;
    }

    /** The name programs find it by: the one a player gave it, or the word for it while it has none. */
    public String answersTo() {
        return name().isEmpty() ? DEFAULT_NAME.text().english() : name();
    }

    /** Names it {@code wanted}, clipped to {@link #MAX_NAME}; empty gives it back the word for it. */
    public void rename(final String wanted) {
        final String stripped = wanted.strip();
        name.set(stripped.length() > MAX_NAME ? stripped.substring(0, MAX_NAME) : stripped);
    }

    public int showsMode() {
        return shows.get();
    }

    public void setShows(final int mode) {
        shows.set(Math.max(EVERYTHING, Math.min(ALL_BUT_THESE, mode)));
        inventory.stale();
    }

    /** The items its filter names, {@link #FILTER_SLOTS} of them, empty where it names none. */
    public List<ItemStack> filter() {
        final List<ItemStack> held = filter.get();
        return held == null || held.size() != FILTER_SLOTS ? blankFilter() : held;
    }

    /** Names {@code item} in the filter's slot {@code slot}, or clears it for an empty one. */
    public void setFilter(final int slot, final ItemStack item) {
        if (slot < 0 || slot >= FILTER_SLOTS) {
            return;
        }
        final List<ItemStack> next = new ArrayList<>(filter());
        next.set(slot, item.isEmpty() ? ItemStack.EMPTY : item.copyWithCount(1));
        filter.set(List.copyOf(next));
        inventory.stale();
    }

    public long keep() {
        return keep.get();
    }

    public void setKeep(final long kept) {
        keep.set(Math.max(0L, kept));
        inventory.stale();
    }

    public boolean takesOrders() {
        return takesOrders.get();
    }

    public void setTakesOrders(final boolean takes) {
        takesOrders.set(takes);
        inventory.stale();
    }

    public boolean forCrafts() {
        return forCrafts.get();
    }

    public void setForCrafts(final boolean crafts) {
        forCrafts.set(crafts);
    }

    /** Whether a Packager with a Stock Link stands against its item face. */
    public boolean linked() {
        return linked.get();
    }

    /** That Packager's address; empty without one. */
    public String address() {
        final String at = address.get();
        return at == null ? "" : at;
    }

    /** The network at its back, as its screen names it; empty without one. */
    public String networkName() {
        final String named = networkName.get();
        return named == null ? "" : named;
    }

    /** What it did lately. */
    public UplinkActivity activity() {
        return activity.get();
    }

    /** What Create's logistics network holds besides the network's own, as last read; on the server. */
    public Map<StorageKey, Long> createStock() {
        return createStock;
    }

    /** Whether Create sees {@code key} through it, as its filter says. */
    public boolean shows(final StorageKey key) {
        final int mode = shows.get();
        if (mode == EVERYTHING) {
            return true;
        }
        boolean named = false;
        for (final ItemStack item : filter()) {
            if (!item.isEmpty() && StorageKey.of(item).equals(key)) {
                named = true;
                break;
            }
        }
        return mode == ONLY_THESE ? named : !named;
    }

    /**
     * Orders {@code amount} of {@code key} from Create's logistics network, packed for its Packager's address:
     * whether the order went out.
     */
    public boolean order(final StorageKey key, final long amount) {
        return place(key, amount) != null;
    }

    /**
     * Packs {@code amount} of {@code key} out of this network for {@code address} through its Packager, into Create's
     * logistics, as a SEND TO CREATE asks: how many it took to pack, none when it is not joined.
     */
    public long send(final StorageKey key, final long amount, final String address) {
        final ServerLevel level = serverLevel();
        final ILogistics.Link joined = link;
        if (level == null || joined == null || amount <= 0L || !key.isItem()) {
            return 0L;
        }
        final int asked = (int) Math.min(Integer.MAX_VALUE, amount);
        final int packed = CreateComputers.logistics().send(level, worldPosition,
                getBlockState().getValue(LogisticsUplinkBlock.FACING), joined.network(), key.prototype(), asked,
                address);
        remember(level, key.displayName().getString(), packed > 0 ? packed : amount,
                packed > 0 ? UplinkActivity.PACKED : UplinkActivity.REFUSED);
        return packed;
    }

    /**
     * A package of Create's opened against it: with {@code simulate}, whether its network has room for all of
     * {@code items} together; without, each goes into the network, and what finds no room after all falls by the
     * uplink, since Create has the package gone by then and keeps none of it. Whether it takes the package.
     */
    public boolean unpack(final List<ItemStack> items, final boolean simulate) {
        final ServerLevel level = serverLevel();
        if (simulate || level == null) {
            return inventory.fits(items);
        }
        for (final ItemStack stack : items) {
            final ItemStack over = inventory.insertItem(0, stack, false);
            if (!over.isEmpty()) {
                BlockDrops.drop(level, worldPosition, over);
            }
        }
        return true;
    }

    /** The network at its back, or null. */
    @Nullable NetworkUuid network() {
        return network;
    }

    /** Its level on the server, or null on the client. */
    @Nullable ServerLevel serverLevel() {
        return level instanceof ServerLevel server ? server : null;
    }

    /** A package went out to Create with {@code amount} of {@code key}. */
    void packed(final StorageKey key, final long amount) {
        packedNow.merge(key, amount, Long::sum);
    }

    /**
     * A package went out to Create with {@code amount} of {@code key} taken from the federated network {@code far},
     * called {@code farName}, across the line between them.
     */
    void packedAcross(final StorageKey key, final long amount, final NetworkUuid far, final String farName) {
        acrossNow.merge(new Across(key, far, farName), amount, Long::sum);
    }

    /** A package from Create was unpacked into the network, with {@code amount} of {@code key}. */
    void unpacked(final StorageKey key, final long amount) {
        unpackedNow.merge(key, amount, Long::sum);
        long left = amount;
        final List<Order> next = new ArrayList<>();
        for (final Order waiting : orders.get()) {
            if (left > 0L && waiting.key().equals(key.fullId()) && waiting.arrived() < waiting.amount()) {
                final long counted = Math.min(left, waiting.amount() - waiting.arrived());
                left -= counted;
                next.add(waiting.withArrived(waiting.arrived() + counted));
            } else {
                next.add(waiting);
            }
        }
        orders.set(List.copyOf(next));
    }

    /* Gone or its chunk unloaded: what it lent the network's crafts is lent no more. */
    private void withdraw() {
        final ServerLevel server = serverLevel();
        if (server != null) {
            ForeignSupplies.of(server).forget(worldPosition.asLong());
        }
    }

    private void tick(final ServerLevel level) {
        final Direction face = getBlockState().getValue(LogisticsUplinkBlock.FACING);
        final BlockPos back = worldPosition.relative(face.getOpposite());
        network = Loaded.blockEntity(level, back) instanceof CableBlockEntity cable ? DataWires.networkOf(cable)
                : null;
        networkName.set(network == null ? "" : ShortId.of(network.asString()));
        if (++clock >= READ_EVERY) {
            clock = 0;
            final ILogistics logistics = CreateComputers.logistics();
            link = logistics.linkAt(level, worldPosition, face);
            linked.set(link != null);
            address.set(link == null ? "" : link.address());
            createStock = link == null ? Map.of() : logistics.stock(link.network(), inventory);
        }
        writeDown(level);
        final long now = level.getGameTime();
        if (network != null) {
            LogisticsUplinks.of(level).publish(worldPosition.asLong(), network, now);
            if (forCrafts() && link != null) {
                ForeignSupplies.of(level).publish(worldPosition.asLong(), network, supply, now);
            }
        }
        /*
         * An order whose package is all here is told once; it stays a while, for the craft that asked for it to take
         * its items, and every order goes when it is old enough, whether its package came or not.
         */
        final List<Order> left = new ArrayList<>();
        boolean changed = false;
        for (final Order waiting : orders.get()) {
            if (now - waiting.placedAt() > ORDER_WAITS) {
                changed = true;
            } else if (waiting.arrived() >= waiting.amount() && !waiting.told()) {
                remember(level, waiting.name(), waiting.amount(), UplinkActivity.ARRIVED);
                left.add(waiting.toldNow());
                changed = true;
            } else {
                left.add(waiting);
            }
        }
        if (changed) {
            orders.set(List.copyOf(left));
        }
    }

    /* The packages of this tick, as moves of its activity and Operations of the network's log. */
    private void writeDown(final ServerLevel level) {
        if (packedNow.isEmpty() && unpackedNow.isEmpty() && acrossNow.isEmpty()) {
            return;
        }
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        for (final Map.Entry<StorageKey, Long> out : packedNow.entrySet()) {
            remember(level, out.getKey().displayName().getString(), out.getValue(), UplinkActivity.PACKED);
            if (mainframe != null) {
                mainframe.recordOperation(OperationRecord.TYPE_SELECT, out.getKey().stack(1), out.getValue(),
                        out.getValue(), OperationRecord.STATUS_COMPLETED, List.of());
            }
        }
        for (final Map.Entry<StorageKey, Long> in : unpackedNow.entrySet()) {
            remember(level, in.getKey().displayName().getString(), in.getValue(), UplinkActivity.UNPACKED);
            if (mainframe != null) {
                mainframe.recordOperation(OperationRecord.TYPE_INSERT, in.getKey().stack(1), in.getValue(),
                        in.getValue(), OperationRecord.STATUS_COMPLETED, List.of());
            }
        }
        // What came across the line is written down on both sides: crossing in this network's log, taken in the far
        // network's.
        for (final Map.Entry<Across, Long> out : acrossNow.entrySet()) {
            final Across across = out.getKey();
            final long amount = out.getValue();
            remember(level, across.key().displayName().getString(), amount, UplinkActivity.PACKED);
            if (mainframe != null) {
                mainframe.recordOperation(new OperationRecord(OperationRecord.NO_ID, OperationRecord.TYPE_SELECT,
                        across.key(), amount, amount, OperationRecord.STATUS_COMPLETED, OperationPriority.DEFAULT,
                        List.of(), List.of(), 0L, 0L, OperationFailure.of(TAKEN_ACROSS, answersTo()),
                        FederatedOperation.KIND, across.farName(), ""));
            }
            final MainframeBlockEntity far = DataWires.mainframeOf(level, across.far());
            if (far != null) {
                far.recordOperation(OperationRecord.TYPE_SELECT, across.key().stack(1), amount, amount,
                        OperationRecord.STATUS_COMPLETED, List.of());
            }
        }
        packedNow.clear();
        unpackedNow.clear();
        acrossNow.clear();
    }

    private void remember(final ServerLevel level, final String shown, final long amount, final byte kind) {
        activity.set(activity.get().with(new UplinkActivity.Entry(level.getDayTime(), shown, amount, kind,
                address())));
    }

    /* Places an order with Create and waits for it: the order, or null when Create took none. */
    private @Nullable Order place(final StorageKey key, final long amount) {
        final ServerLevel level = serverLevel();
        final ILogistics.Link joined = link;
        final String shown = key.displayName().getString();
        if (level == null || joined == null || amount <= 0L || !key.isItem()) {
            if (level != null) {
                remember(level, shown, amount, UplinkActivity.REFUSED);
            }
            return null;
        }
        final int asked = (int) Math.min(Integer.MAX_VALUE, amount);
        if (!CreateComputers.logistics().order(joined.network(), key.prototype(), asked, joined.address(),
                inventory)) {
            remember(level, shown, amount, UplinkActivity.REFUSED);
            return null;
        }
        final Order placed = new Order(UUID.randomUUID(), key.fullId(), shown, asked, 0, level.getGameTime(),
                false);
        final List<Order> next = new ArrayList<>(orders.get());
        next.add(placed);
        orders.set(List.copyOf(next));
        remember(level, shown, amount, UplinkActivity.ORDERED);
        return placed;
    }

    private @Nullable Order orderOf(final UUID id) {
        for (final Order waiting : orders.get()) {
            if (waiting.id().equals(id)) {
                return waiting;
            }
        }
        return null;
    }

    private static List<ItemStack> blankFilter() {
        final List<ItemStack> blank = new ArrayList<>(FILTER_SLOTS);
        for (int i = 0; i < FILTER_SLOTS; i++) {
            blank.add(ItemStack.EMPTY);
        }
        return List.copyOf(blank);
    }

    /** What a package took from a federated network: the kind, the network and what it is called. */
    private record Across(StorageKey key, NetworkUuid far, String farName) {
    }

    /**
     * An order it placed with Create, waiting for its package.
     *
     * @param id       the order
     * @param key      what it is for, by the key's full id
     * @param name     what it is for, as the activity names it
     * @param amount   how many
     * @param arrived  how many came so far
     * @param placedAt the game time it went out at
     * @param told     whether its package's coming was written down
     */
    record Order(UUID id, String key, String name, long amount, long arrived, long placedAt, boolean told) {

        static final Codec<Order> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("id").forGetter(Order::id),
                Codec.STRING.fieldOf("key").forGetter(Order::key),
                Codec.STRING.optionalFieldOf("name", "").forGetter(Order::name),
                Codec.LONG.fieldOf("amount").forGetter(Order::amount),
                Codec.LONG.fieldOf("arrived").forGetter(Order::arrived),
                Codec.LONG.fieldOf("placed").forGetter(Order::placedAt),
                Codec.BOOL.optionalFieldOf("told", false).forGetter(Order::told)
        ).apply(i, Order::new));

        Order withArrived(final long now) {
            return new Order(id, key, name, amount, now, placedAt, told);
        }

        Order toldNow() {
            return new Order(id, key, name, amount, arrived, placedAt, true);
        }
    }

    /*
     * Create's stock as the network's crafts draw on it: what it holds, never what it makes; brought by an order to the
     * Packager's address, and, as its package is unpacked into the network, moved into the craft's own pool.
     */
    private final class CreateStockSupply implements IForeignSupply {

        @Override
        public String name() {
            return SUPPLY_NAME.with(answersTo()).english();
        }

        @Override
        public Map<StorageKey, Long> stock() {
            return createStock;
        }

        @Override
        public Set<StorageKey> makes() {
            return Set.of();
        }

        @Override
        public @Nullable Delivery bring(final StorageKey key, final long amount, final boolean made,
                                        final IDataSink into) {
            final Order placed = made ? null : place(key, amount);
            return placed == null ? null : new Arriving(placed, key, amount, into);
        }
    }

    /*
     * An order for a craft: as its package's items arrive in the network, they are moved into the craft's pool. It
     * always ends, whatever becomes of the uplink: one broken or carried off takes its orders with it, and one whose
     * chunk stays away past the time an order waits is given up on.
     */
    private final class Arriving implements IForeignSupply.Delivery {

        private final UUID order;
        private final long placedAt;
        private final StorageKey key;
        private final long amount;
        private final IDataSink into;
        private long brought;
        private boolean stopped;
        private @Nullable OperationFailure failure;

        private Arriving(final Order placed, final StorageKey key, final long amount, final IDataSink into) {
            this.order = placed.id();
            this.placedAt = placed.placedAt();
            this.key = key;
            this.amount = amount;
            this.into = into;
        }

        @Override
        public void tick() {
            final ServerLevel level = serverLevel();
            if (stopped || failure != null || level == null) {
                return;
            }
            /*
             * The uplink as it stands there now: one whose chunk went and came back is another object, which counts
             * what arrives, and the one the order was placed through never hears of it.
             */
            final LogisticsUplinkBlockEntity uplink = LogisticsUplinkBlockEntity.of(
                    Loaded.blockEntity(level, worldPosition));
            final Order waiting = uplink == null ? null : uplink.orderOf(order);
            final boolean dropped = waiting == null && (uplink != null || Loaded.at(level, worldPosition));
            if (dropped || level.getGameTime() - placedAt > ORDER_WAITS) {
                failure = OperationFailure.of(NOT_DELIVERED, key.displayName().getString());
                return;
            }
            final NetworkUuid home = uplink == null ? null : uplink.network;
            if (waiting == null || home == null) {
                return;
            }
            final long due = Math.min(waiting.arrived(), amount) - brought;
            if (due > 0L) {
                brought += NetworkStorage.of(level, home).select(key, due, into);
            }
        }

        @Override
        public boolean done() {
            return stopped || failure != null || brought >= amount;
        }

        @Override
        public long brought() {
            return brought;
        }

        @Override
        public @Nullable OperationFailure failure() {
            return failure;
        }

        @Override
        public void cancel() {
            stopped = true;
        }
    }
}
