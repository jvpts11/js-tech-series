/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.synthetic;

import dev.jstech.computers.ai.FlowSettlement;
import dev.jstech.computers.ai.OutsideBalance;
import dev.jstech.computers.ai.ReversibleRecipes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.storage.StorageVolume;
import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Follows the synthetic items through a world's stores (computers/docs/design/ai.md). Every store keeps its own count
 * ({@link StorageVolume#synthetic}); this class watches what they give and take in a tick and, at its end, settles each
 * item: as many of the adds as were taken are the same items moving inside the networks and carry their synthetic share
 * to where they landed; what was taken and added nowhere left, and its synthetic part goes to the world's outside
 * balance; what came in from outside counts as synthetic first while that balance lasts.
 *
 * <p>Some work says what its moves are, inside a scope: an INFER {@link #generating generates} (what it adds is
 * synthetic in full), a SAMPLE {@link #reading reads} and a DELETE destroys (what they take is gone, not left), and a
 * craft {@link #crafting passes} its ingredients' share to its products. Only the server thread is followed.
 */
public final class SyntheticFlow {

    private static final Map<String, Tally> TICK = new LinkedHashMap<>();
    private static final Deque<IScope> SCOPES = new ArrayDeque<>();
    @Nullable
    private static Thread serverThread;
    @Nullable
    private static MinecraftServer running;
    private static ReversibleRecipes recipes = new ReversibleRecipes();

    private SyntheticFlow() {
    }

    /** Hooks the flow on the game bus: it starts with the server, settles every tick and learns the recipes. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> started(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> stopped());
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> settle(event.getServer()));
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null && running != null) {
                recipes = reversible(running);
            }
        });
    }

    /** A store took in {@code amount} of {@code key}: counted at the tick's end, or by the scope it came in. */
    public static void added(final StorageVolume volume, final StorageKey key, final long amount) {
        if (!following() || amount <= 0L) {
            return;
        }
        final IScope scope = SCOPES.peek();
        if (scope != null && scope.added(volume, key, amount)) {
            return;
        }
        tally(key).adds.add(new Add(volume, key, amount));
    }

    /** A store gave {@code amount} of {@code key}, {@code synthetic} of them synthetic. */
    public static void taken(final StorageKey key, final long amount, final long synthetic) {
        if (!following() || amount <= 0L) {
            return;
        }
        final IScope scope = SCOPES.peek();
        if (scope != null && scope.taken(key, amount, synthetic)) {
            return;
        }
        final Tally tally = tally(key);
        tally.taken = saturated(tally.taken, amount);
        tally.synthetic = saturated(tally.synthetic, synthetic);
    }

    /** Runs {@code work}, every item it adds to a store being synthetic: an INFER's output. */
    public static <T> T generating(final Supplier<T> work) {
        return within(new Generating(), work);
    }

    /** Runs {@code work}, what it takes being read away: a SAMPLE. The reading says how many and how many synthetic. */
    public static <T> T reading(final Reading reading, final Supplier<T> work) {
        return within(reading, work);
    }

    /** Runs {@code work}, what it takes being destroyed, not left: a DELETE that clears, a DROP. */
    public static <T> T destroying(final Supplier<T> work) {
        return within(new Reading(), work);
    }

    /** Runs {@code work} as part of a craft: its takes are the ingredients, its adds the products, with their share. */
    public static <T> T crafting(final CraftShare share, final Supplier<T> work) {
        return within(share, work);
    }

    /**
     * {@code synthetic} synthetic ones of {@code key} are in no store now and come back later as any item does, owed to
     * a network that had no room for them: they are on the outside balance meanwhile, so what comes back is synthetic.
     */
    public static void owed(final MinecraftServer server, final StorageKey key, final long synthetic) {
        if (synthetic > 0L) {
            final SyntheticBook book = SyntheticBook.of(server);
            book.outside().leave(unitOf(key).base(), recipes.baseUnits(nameOf(key), synthetic));
            book.changed();
        }
    }

    /**
     * The SAMPLE {@code operation} holds {@code synthetic} synthetic ones of {@code key} it read and wrote nowhere yet,
     * 0 once it holds none: what a save written meanwhile counts, should the SAMPLE never be heard of again.
     */
    public static void held(final MinecraftServer server, final UUID operation, final StorageKey key,
                            final long synthetic) {
        SyntheticBook.of(server).holds(operation, unitOf(key).base(), recipes.baseUnits(nameOf(key), synthetic));
    }

    /** The base form and multiplier {@code key} is measured in on the outside balance. */
    public static ReversibleRecipes.Unit unitOf(final StorageKey key) {
        return recipes.unit(nameOf(key));
    }

    /** The name the outside balance knows {@code key} by: an item's registry id, any other key's id. */
    public static String nameOf(final StorageKey key) {
        return key.isItem() ? BuiltInRegistries.ITEM.getKey(key.item()).toString() : key.id();
    }

    /** The reversible recipes this world knows, built when the server started and at each reload. */
    public static ReversibleRecipes recipes() {
        return recipes;
    }

    private static <T> T within(final IScope scope, final Supplier<T> work) {
        if (!following()) {
            return work.get();
        }
        SCOPES.push(scope);
        try {
            return work.get();
        } finally {
            SCOPES.pop();
        }
    }

    private static void started(final MinecraftServer server) {
        running = server;
        serverThread = Thread.currentThread();
        recipes = reversible(server);
        TICK.clear();
    }

    private static void stopped() {
        running = null;
        serverThread = null;
        TICK.clear();
        SCOPES.clear();
    }

    private static boolean following() {
        return serverThread != null && Thread.currentThread() == serverThread;
    }

    private static Tally tally(final StorageKey key) {
        return TICK.computeIfAbsent(key.fullId(), id -> new Tally(key));
    }

    /* Settles the tick's moves, item by item. */
    private static void settle(final MinecraftServer server) {
        if (TICK.isEmpty()) {
            return;
        }
        final SyntheticBook book = SyntheticBook.of(server);
        final OutsideBalance outside = book.outside();
        boolean changed = false;
        for (final Tally tally : TICK.values()) {
            final ReversibleRecipes.Unit unit = unitOf(tally.key);
            final long[] adds = new long[tally.adds.size()];
            for (int i = 0; i < adds.length; i++) {
                adds[i] = tally.adds.get(i).amount();
            }
            final FlowSettlement.Result result = FlowSettlement.settle(tally.taken, tally.synthetic, adds,
                    outside.of(unit.base()) / unit.multiplier());
            for (int i = 0; i < adds.length; i++) {
                if (result.credited()[i] > 0L) {
                    final Add add = tally.adds.get(i);
                    add.volume().creditSynthetic(add.key(), result.credited()[i]);
                }
            }
            if (result.leaving() > 0L) {
                outside.leave(unit.base(), recipes.baseUnits(nameOf(tally.key), result.leaving()));
                changed = true;
            }
            if (result.drawn() > 0L) {
                outside.enter(unit.base(), recipes.baseUnits(nameOf(tally.key), result.drawn()));
                changed = true;
            }
        }
        TICK.clear();
        if (changed) {
            book.changed();
        }
    }

    /* The crafting recipes that undo each other: nine (or four) of one item make one, and the one gives them back. */
    private static ReversibleRecipes reversible(final MinecraftServer server) {
        final Map<String, Map<String, Long>> makes = new LinkedHashMap<>();
        final Map<String, Map<String, Long>> gives = new LinkedHashMap<>();
        for (final RecipeHolder<CraftingRecipe> holder
                : server.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            final ItemStack result = holder.value().getResultItem(server.registryAccess());
            if (result.isEmpty()) {
                continue;
            }
            final List<Ingredient> used = holder.value().getIngredients().stream().filter(i -> !i.isEmpty()).toList();
            final String only = onlyItem(used);
            if (only == null) {
                continue;
            }
            final String made = BuiltInRegistries.ITEM.getKey(result.getItem()).toString();
            if (result.getCount() == 1 && used.size() > 1) {
                makes.computeIfAbsent(made, k -> new LinkedHashMap<>()).put(only, (long) used.size());
            } else if (used.size() == 1 && result.getCount() > 1) {
                gives.computeIfAbsent(only, k -> new LinkedHashMap<>()).put(made, (long) result.getCount());
            }
        }
        final List<String[]> pairs = new ArrayList<>();
        makes.forEach((compact, parts) -> parts.forEach((part, count) -> {
            final Long back = gives.getOrDefault(compact, Map.of()).get(part);
            if (back != null && back.equals(count)) {
                pairs.add(new String[] {compact, part, Long.toString(count)});
            }
        }));
        final ReversibleRecipes built = new ReversibleRecipes();
        for (final String[] pair : pairs) {
            built.pair(pair[0], pair[1], Long.parseLong(pair[2]));
        }
        return built;
    }

    /* The one item every ingredient of a recipe is, or null when they are not all the same single item. */
    @Nullable
    private static String onlyItem(final List<Ingredient> used) {
        String only = null;
        for (final Ingredient ingredient : used) {
            final ItemStack[] items = ingredient.getItems();
            if (items.length != 1) {
                return null;
            }
            final String id = BuiltInRegistries.ITEM.getKey(items[0].getItem()).toString();
            if (only != null && !only.equals(id)) {
                return null;
            }
            only = id;
        }
        return only;
    }

    private static long saturated(final long a, final long b) {
        return a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b;
    }

    /** Something that says what the moves inside it are; true when it took the move, false to leave it to the tick. */
    private interface IScope {

        boolean added(StorageVolume volume, StorageKey key, long amount);

        boolean taken(StorageKey key, long amount, long synthetic);
    }

    /** An INFER: what it adds is synthetic in full; what it takes, it leaves to the tick. */
    private static final class Generating implements IScope {

        @Override
        public boolean added(final StorageVolume volume, final StorageKey key, final long amount) {
            volume.creditSynthetic(key, amount);
            return true;
        }

        @Override
        public boolean taken(final StorageKey key, final long amount, final long synthetic) {
            return false;
        }
    }

    /** A SAMPLE or a destruction: what it takes is gone, counted here. Adds are left to the tick. */
    public static final class Reading implements IScope {

        private long count;
        private long synthetic;

        /** How many were read away. */
        public long count() {
            return count;
        }

        /** How many of those were synthetic. */
        public long synthetic() {
            return synthetic;
        }

        @Override
        public boolean added(final StorageVolume volume, final StorageKey key, final long amount) {
            return false;
        }

        @Override
        public boolean taken(final StorageKey key, final long amount, final long synthetic) {
            this.count = saturated(this.count, amount);
            this.synthetic = saturated(this.synthetic, synthetic);
            return true;
        }
    }

    /**
     * A craft's share: the ingredients it took and how many were synthetic, which its products carry in proportion,
     * the fraction carried from one product to the next. A craft keeps one for its whole run and saves it with itself.
     */
    public static final class CraftShare implements IScope {

        private long taken;
        private long synthetic;
        private long products;
        private long credited;

        public CraftShare() {
        }

        /** A share as a craft saved it. */
        public CraftShare(final long taken, final long synthetic, final long products, final long credited) {
            this.taken = Math.max(0L, taken);
            this.synthetic = Math.max(0L, Math.min(this.taken, synthetic));
            this.products = Math.max(0L, products);
            this.credited = Math.max(0L, credited);
        }

        public long taken() {
            return taken;
        }

        public long synthetic() {
            return synthetic;
        }

        public long products() {
            return products;
        }

        public long credited() {
            return credited;
        }

        @Override
        public boolean added(final StorageVolume volume, final StorageKey key, final long amount) {
            products = saturated(products, amount);
            if (taken > 0L && synthetic > 0L) {
                // The products so far owe the ingredients' share of them; what was not credited yet is credited now.
                final long owed = BigInteger.valueOf(products).multiply(BigInteger.valueOf(synthetic))
                        .divide(BigInteger.valueOf(taken)).min(BigInteger.valueOf(Long.MAX_VALUE)).longValue();
                final long credit = Math.max(0L, Math.min(amount, owed - credited));
                credited = saturated(credited, credit);
                volume.creditSynthetic(key, credit);
            }
            return true;
        }

        @Override
        public boolean taken(final StorageKey key, final long amount, final long synthetic) {
            this.taken = saturated(this.taken, amount);
            this.synthetic = saturated(this.synthetic, synthetic);
            return true;
        }
    }

    /** One store's add of one key in the tick. */
    private record Add(StorageVolume volume, StorageKey key, long amount) {
    }

    /** One item's moves in the tick. */
    private static final class Tally {
        private final StorageKey key;
        private final List<Add> adds = new ArrayList<>();
        private long taken;
        private long synthetic;

        private Tally(final StorageKey key) {
            this.key = key;
        }
    }
}
