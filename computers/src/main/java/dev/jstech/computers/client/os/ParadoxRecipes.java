/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.MachineTimes;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.crafting.ProcessingPattern.ProcessingInput;
import dev.jstech.computers.crafting.ProcessingPattern.ProcessingOutput;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.diagram.plan.PlanSolver.Amount;
import dev.jstech.computers.paradox.PlanFloor;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.machine.Byproduct;
import dev.jstech.core.machine.ProcessingKind;
import dev.jstech.core.machine.ProcessingRecipe;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.recipeview.RecipeView;
import dev.jstech.core.recipeview.RecipeViewKind;
import dev.jstech.core.recipeview.RecipeViews;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Every way the game has of making a thing, as a step of a plan takes it: the machines of J's Tech Series with their
 * time and energy, the benches, the furnaces, and the recipes of any other mod that says what goes in and what comes
 * out, whose time only the network or the player can tell. Read once from the recipes the world has, and again when it
 * has others.
 */
final class ParadoxRecipes {

    private final Map<String, List<Way>> byThing = new HashMap<>();
    private final Map<String, Way> byId = new LinkedHashMap<>();

    @Nullable
    private static ParadoxRecipes read;
    private static RecipeManager readFrom;
    private static int readSize;
    private static final double TICKS = 20.0;
    /* How long a bench takes over one, and how long a recipe that does not say is taken to, in seconds. */
    private static final double BENCH_SECONDS = 0.5;
    private static final double UNTOLD_SECONDS = 10.0;
    private static final int GRID = 3;

    private ParadoxRecipes() {
    }

    /** What comes out of a run: how much, and how often in a hundred. */
    record Out(String thing, long amount, int chance) {

        double average() {
            return this.amount * this.chance / 100.0;
        }
    }

    /**
     * A way of making something.
     *
     * @param recipe   the recipe's id
     * @param machine  the item that shows the machine
     * @param machines the items of every machine that runs it
     * @param icon     the item it is drawn with
     * @param name     what the machine is called
     * @param takes    what a run takes
     * @param tools    what has to be in the machine and is not used up
     * @param gives    what a run gives, what it is for first
     * @param seconds  how long a run takes
     * @param joules   its energy
     * @param told     whether the recipe says how long it takes
     * @param grid     a bench's nine cells, or nothing for a machine's
     */
    record Way(String recipe, String machine, List<String> machines, String icon, String name, List<Amount> takes,
               List<String> tools, List<Out> gives, double seconds, double joules, boolean told,
               List<ItemStack> grid) {

        /** What makes it out from another way of the same thing: what goes into it first. */
        String mainly() {
            return this.takes.isEmpty() ? "" : this.takes.getFirst().thing();
        }

        /** Writes it in a shape: a step of a plan. */
        void into(final Shape shape) {
            shape.say(PlanShapes.RECIPE, this.recipe).say(PlanShapes.MACHINE, this.machine)
                    .say(PlanShapes.NAME, this.name).say("icon", this.icon)
                    .say(PlanShapes.SECONDS, PlanShapes.plain(this.seconds))
                    .say(PlanShapes.JOULES, PlanShapes.plain(this.joules)).list("machines", this.machines);
            PlanShapes.amounts(shape, PlanShapes.TAKES, this.takes);
            PlanShapes.amounts(shape, PlanShapes.GIVES, this.gives.stream()
                    .map(one -> new Amount(one.thing(), one.average())).toList());
            shape.say(PlanShapes.TIME, this.told ? "" : PlanShapes.OWN)
                    .say(PlanShapes.OWN, this.told ? "" : PlanShapes.plain(this.seconds));
        }
    }

    /** Every way of making a thing, the machines' of the series first and the benches' last. */
    static List<Way> of(final String thing) {
        return now().byThing.getOrDefault(thing, List.of());
    }

    @Nullable
    static Way byId(final String recipe) {
        return now().byId.get(recipe);
    }

    /**
     * A recipe only a viewer knows of: what goes in and comes out as it shows them, with no machine told, and a time
     * the network or the player has to say.
     */
    static Way shown(final String recipe, final List<PatternWorkbench.DataCell> takes,
                     final List<PatternWorkbench.DataCell> gives, final List<Integer> chances) {
        final Map<String, Double> in = new LinkedHashMap<>();
        takes.forEach(one -> in.merge(one.key().id(), (double) one.amount(), Double::sum));
        final List<Out> out = new ArrayList<>();
        for (int i = 0; i < gives.size(); i++) {
            out.add(new Out(gives.get(i).key().id(), gives.get(i).amount(), i < chances.size() ? chances.get(i) : 100));
        }
        final ItemStack icon = ParadoxThings.item(out.getFirst().thing());
        final String machine = icon.isEmpty() ? "" : ParadoxThings.idOf(icon);
        return new Way(recipe, "", List.of(), machine, ParadoxThings.name(out.getFirst().thing()), amounts(in),
                List.of(), out, UNTOLD_SECONDS, 0.0, false, List.of());
    }

    /** The name a step's recipe goes by where its times are kept. */
    static String timeKey(final Shape step) {
        final List<Amount> gives = PlanShapes.amounts(step, PlanShapes.GIVES);
        return MachineTimes.key(gives.isEmpty() ? "" : gives.getFirst().thing(),
                PlanShapes.amounts(step, PlanShapes.TAKES).stream().map(Amount::thing).toList());
    }

    /** A step's recipe as a network keeps it, or null for one no machine can be told. */
    @Nullable
    static NetworkRecipe forNetwork(final Shape step) {
        final Way way = byId(step.says(PlanShapes.RECIPE));
        if (way != null && !way.grid().isEmpty()) {
            final StorageKey made = ParadoxThings.key(way.gives().getFirst().thing());
            return made == null ? null : NetworkRecipe.ofBench(new CraftingPattern(way.grid(),
                    made.stack((int) way.gives().getFirst().amount())));
        }
        final List<ProcessingInput> takes = new ArrayList<>();
        final List<ProcessingOutput> gives = new ArrayList<>();
        for (final Amount one : PlanShapes.amounts(step, PlanShapes.TAKES)) {
            final StorageKey key = ParadoxThings.key(one.thing());
            if (key == null) {
                return null;
            }
            takes.add(new ProcessingInput(key, Math.max(1L, Math.round(one.amount()))));
        }
        for (final String tool : way == null ? List.<String>of() : way.tools()) {
            final StorageKey key = ParadoxThings.key(tool);
            if (key != null) {
                takes.add(new ProcessingInput(key, 1L, false, ProcessingInput.MOST_LASTS));
            }
        }
        final List<Out> outs = way != null ? way.gives() : PlanShapes.amounts(step, PlanShapes.GIVES).stream()
                .map(one -> new Out(one.thing(), Math.max(1L, Math.round(one.amount())),
                        one.amount() < 1.0 ? (int) Math.max(1L, Math.round(one.amount() * 100)) : 100)).toList();
        for (final Out one : outs) {
            final StorageKey key = ParadoxThings.key(one.thing());
            if (key != null) {
                gives.add(new ProcessingOutput(key, one.amount(), one.chance()));
            }
        }
        // Several runs may be in a machine at once, and a machine may be slowed by its heat.
        final int patience = (int) Math.min(Integer.MAX_VALUE, Math.max(ProcessingPattern.DEFAULT_TIMEOUT_TICKS,
                PlanShapes.seconds(step) * TICKS * 4));
        return takes.isEmpty() || gives.isEmpty() ? null
                : NetworkRecipe.ofProcessing(new ProcessingPattern(takes, gives, patience));
    }

    private static ParadoxRecipes now() {
        final Level level = Minecraft.getInstance().level;
        final RecipeManager from = level == null ? null : level.getRecipeManager();
        if (from == null) {
            return new ParadoxRecipes();
        }
        // The recipes of a world told again, as after a reload, are other ones in the same place.
        final int size = from.getRecipes().size();
        if (read == null || readFrom != from || readSize != size) {
            read = new ParadoxRecipes();
            readFrom = from;
            readSize = size;
            read.gather(level);
        }
        return read;
    }

    private void gather(final Level level) {
        final Map<String, RecipeViewKind<?>> pages = new HashMap<>();
        RecipeViews.declared().forEach(kind -> pages.put(kind.id().toString(), kind));
        final List<RecipeHolder<?>> others = new ArrayList<>();
        for (final RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
            if (holder.value() instanceof ProcessingRecipe recipe) {
                this.add(series(holder.id().toString(), recipe, pages.get(recipe.kind().id().toString())));
            } else {
                others.add(holder);
            }
        }
        RecipeViews.declared().stream().filter(RecipeViewKind::holders).forEach(kind -> this.paged(kind, level));
        for (final RecipeHolder<?> holder : others) {
            if (!this.byId.containsKey(holder.id().toString())) {
                this.add(anyone(holder, level));
            }
        }
        this.byThing.values().forEach(all -> all.sort((one, other) -> Integer.compare(rank(one), rank(other))));
    }

    /* A machine's own way before a bench's, and one that says how long it takes before one that does not. */
    private static int rank(final Way way) {
        return (way.grid().isEmpty() ? 0 : 1) + (way.told() ? 0 : 2);
    }

    private void add(@Nullable final Way way) {
        if (way == null || way.gives().isEmpty() || way.takes().isEmpty()
                || this.byId.putIfAbsent(way.recipe(), way) != null) {
            return;
        }
        // What it only gives besides is made that way too, though nobody would plan it for that alone.
        way.gives().stream().map(Out::thing).distinct().forEach(thing ->
                this.byThing.computeIfAbsent(thing, none -> new ArrayList<>()).add(way));
    }

    /* A recipe of a machine of the series, which tells everything. */
    private static Way series(final String id, final ProcessingRecipe recipe,
                              @Nullable final RecipeViewKind<?> page) {
        final Map<String, Double> takes = new LinkedHashMap<>();
        recipe.inputs().forEach(one -> sum(takes, first(one.ingredient()), one.count()));
        recipe.fluidInputs().stream().filter(one -> one.getFluids().length > 0).forEach(one ->
                takes.merge(StorageKey.of(one.getFluids()[0]).id(), (double) one.amount(), Double::sum));
        recipe.matterInputs().forEach(one -> takes.merge(idOf(one), (double) one.amount(), Double::sum));
        final List<Out> gives = new ArrayList<>();
        recipe.outputs().forEach(one -> gives.add(new Out(StorageKey.of(one).id(), one.getCount(), 100)));
        recipe.fluidOutputs().forEach(one -> gives.add(new Out(StorageKey.of(one).id(), one.getAmount(), 100)));
        recipe.matterOutputs().forEach(one -> gives.add(new Out(idOf(one), one.amount(), 100)));
        recipe.byproducts().forEach(one -> gives.add(besides(one)));
        final List<String> machines = recipe.kind().machines().stream()
                .map(one -> ParadoxThings.idOf(new ItemStack(one))).distinct().toList();
        final String machine = machines.isEmpty() ? "" : machines.getFirst();
        final ItemStack icon = page == null ? ItemStack.EMPTY : page.icon();
        return new Way(id, machine, machines, icon.isEmpty() ? machine : ParadoxThings.idOf(icon),
                GameText.resolve(recipe.kind().title()), amounts(takes), recipe.catalysts().stream()
                        .map(one -> StorageKey.of(first(one.ingredient())).id()).toList(), gives,
                Math.max(1, recipe.ticks()) / TICKS, (double) recipe.ticks() * (recipe.energyPerTick() > 0
                        ? recipe.energyPerTick() : ownDraw(recipe.kind())), true, List.of());
    }

    /* What a tick of a kind's recipes spends when they say nothing: what the machine that works it draws, or 0. */
    private static long ownDraw(final ProcessingKind kind) {
        for (final ChainMachine machine : ChainMachines.all()) {
            for (final ChainMachines.Worked worked : ChainMachines.workedBy(machine)) {
                if (worked.kind().id().equals(kind.id())) {
                    return worked.joulesATick() > 0 ? worked.joulesATick() : machine.joulesATick();
                }
            }
        }
        return 0L;
    }

    /* A byproduct that comes by chance keeps it; one counted by shares gives that much on the average. */
    private static Out besides(final Byproduct one) {
        final String thing = StorageKey.of(one.stack()).id();
        return one.draw() == Byproduct.Draw.CHANCE
                ? new Out(thing, one.stack().getCount(), Math.max(1, Math.round(one.amount() * 100)))
                : one.amount() >= 1.0F ? new Out(thing, Math.round(one.amount()), 100)
                : new Out(thing, 1, Math.max(1, Math.round(one.amount() * 100)));
    }

    /* The recipes of the series' pages that no machine's common recipe tells. */
    private <T> void paged(final RecipeViewKind<T> kind, final Level level) {
        final List<ItemStack> stations = kind.workstations();
        if (stations.isEmpty()) {
            return;
        }
        final List<String> machines = stations.stream().map(ParadoxThings::idOf).distinct().toList();
        for (final T recipe : kind.recipes(level)) {
            final String id = String.valueOf(kind.idOf(recipe));
            if (this.byId.containsKey(id)) {
                continue;
            }
            final RecipeView page = kind.view(recipe);
            final Map<String, Double> takes = new LinkedHashMap<>();
            page.slots(RecipeView.Role.INPUT).forEach(slot -> slotOf(slot).forEach((thing, much) ->
                    takes.merge(thing, much, Double::sum)));
            final List<Out> gives = page.slots(RecipeView.Role.OUTPUT).stream().flatMap(slot -> slotOf(slot).entrySet()
                    .stream().map(one -> new Out(one.getKey(), Math.round(one.getValue()),
                            Math.max(1, Math.round(slot.chance() * 100))))).toList();
            final int ticks = page.arrow().map(RecipeView.Arrow::ticks).orElse(0);
            this.add(new Way(id, machines.getFirst(), machines, ParadoxThings.idOf(kind.icon()),
                    GameText.resolve(kind.title()), amounts(takes), List.of(), gives,
                    ticks > 0 ? ticks / TICKS : UNTOLD_SECONDS, 0.0, ticks > 0, List.of()));
        }
    }

    private static Map<String, Double> slotOf(final RecipeView.Slot slot) {
        return !slot.items().isEmpty() && !slot.items().getFirst().isEmpty()
                ? Map.of(StorageKey.of(slot.items().getFirst()).id(), (double) slot.items().getFirst().getCount())
                : !slot.fluids().isEmpty() && !slot.fluids().getFirst().isEmpty()
                ? Map.of(StorageKey.of(slot.fluids().getFirst()).id(), (double) slot.fluids().getFirst().getAmount())
                : Map.of();
    }

    /* The game's own recipes and any other mod's, as far as the game itself can tell what they do. */
    @Nullable
    private static Way anyone(final RecipeHolder<?> holder, final Level level) {
        final Recipe<?> recipe = holder.value();
        final ItemStack made;
        final List<Ingredient> needs;
        try {
            made = recipe.getResultItem(level.registryAccess());
            needs = recipe.getIngredients();
        } catch (final RuntimeException unready) {
            // Another mod's recipe may not be made to be asked this; it is left out rather than spoil the rest.
            return null;
        }
        if (recipe.isSpecial() || made == null || made.isEmpty() || needs.stream().allMatch(Ingredient::isEmpty)) {
            return null;
        }
        final Map<String, Double> takes = new LinkedHashMap<>();
        needs.stream().filter(one -> !one.isEmpty()).forEach(one -> sum(takes, first(one), 1));
        if (takes.isEmpty()) {
            return null;
        }
        final boolean bench = recipe instanceof CraftingRecipe;
        final boolean cooks = recipe instanceof AbstractCookingRecipe;
        final ItemStack station = bench ? new ItemStack(Items.CRAFTING_TABLE) : recipe.getToastSymbol();
        final String machine = bench ? PlanFloor.BENCH : ParadoxThings.idOf(station);
        final double seconds = recipe instanceof AbstractCookingRecipe cooked ? cooked.getCookingTime() / TICKS
                : bench ? BENCH_SECONDS : UNTOLD_SECONDS;
        return new Way(holder.id().toString(), machine, List.of(machine), machine,
                bench ? made.getHoverName().getString() : station.getHoverName().getString(), amounts(takes),
                List.of(), List.of(new Out(StorageKey.of(made).id(), made.getCount(), 100)), seconds, 0.0,
                bench || cooks, bench ? grid(recipe, needs) : List.of());
    }

    /* The nine cells of a bench's recipe, in its own shape. */
    private static List<ItemStack> grid(final Recipe<?> recipe, final List<Ingredient> needs) {
        final List<ItemStack> out = new ArrayList<>(Collections.nCopies(CraftingPattern.GRID_SIZE, ItemStack.EMPTY));
        final int wide = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : GRID;
        for (int i = 0; i < needs.size(); i++) {
            final int cell = i / wide * GRID + i % wide;
            if (cell < out.size() && !needs.get(i).isEmpty()) {
                out.set(cell, first(needs.get(i)).copyWithCount(1));
            }
        }
        return List.copyOf(out);
    }

    /* The first thing that will do, the game's own before another mod's. */
    private static ItemStack first(final Ingredient of) {
        final Stream<ItemStack> all = Arrays.stream(of.getItems()).filter(one -> !one.isEmpty());
        return all.reduce((one, other) -> own(other) && !own(one) ? other : one).orElse(ItemStack.EMPTY);
    }

    private static boolean own(final ItemStack stack) {
        return ParadoxThings.idOf(stack).startsWith("minecraft:");
    }

    private static void sum(final Map<String, Double> into, final ItemStack stack, final int count) {
        if (!stack.isEmpty()) {
            into.merge(StorageKey.of(stack).id(), (double) count, Double::sum);
        }
    }

    private static String idOf(final MatterStack matter) {
        return StorageKey.matter(MatterState.GAS, matter.material()).id();
    }

    private static List<Amount> amounts(final Map<String, Double> all) {
        return all.entrySet().stream().map(one -> new Amount(one.getKey(), one.getValue())).toList();
    }
}
