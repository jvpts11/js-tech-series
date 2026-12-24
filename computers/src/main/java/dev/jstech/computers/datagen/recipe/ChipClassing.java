/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import com.mojang.serialization.JsonOps;
import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ChipClasses;
import dev.jstech.computers.chain.ChipItem;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.machine.ProcessingRecipe;
import dev.jstech.core.matter.MatterStack;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * Gives each model of a family its own class of the chip that makes it (computers/docs/design/survival.md, "How a
 * chip is made"), so no processing recipe's lot holds another's whole: fed an NVMe 8T's nine memory chips, a line
 * must not make a 4T from eight of them. It holds every processing recipe the mod writes until all are written, then
 * finds each pair of the same kind where one's inputs all fit in the other's (more of each, or the same) and both are
 * made by the same chip: the die for a processor or a graphics card, the memory for a disk or a module, the controller
 * for the rest. The models of each chip are given classes so no two that fit take the same one, the model taking the
 * most of the chip first, class A; a model that fits no other keeps the plain chip. A family of more models than the
 * Packaging Line has classes, as the Exa's eight NVMe drives, takes a class of its controller chip too; one that has
 * no controller to class either stops the run.
 *
 * <p>A model already published keeps the class it had ({@link ChipPins}), and the new ones are given theirs round it.
 * One published with a plain chip that now needs a class takes the plain chip as well, so what a player stored for it
 * still makes it.
 */
final class ChipClassing implements RecipeOutput {

    private final RecipeOutput out;
    private final List<Held> held = new ArrayList<>();
    /* How many classes each chip's dies are sorted into, once every recipe is written. */
    private final Map<Item, Integer> counted = new HashMap<>();
    private final ChipPins pins = ChipPins.published();

    private static final int DIE = 3;
    private static final int MEMORY = 2;
    private static final int CONTROLLER = 1;
    /* What a model published with a plain chip is pinned to. */
    private static final Optional<Integer> PLAIN = Optional.of(0);

    ChipClassing(final RecipeOutput out) {
        this.out = out;
    }

    /** How many classes the Packaging Line sorts {@code chip}'s dies into, A first; 0 for none. Read after finish. */
    int classesOf(final Item chip) {
        return counted.getOrDefault(chip, 0);
    }

    @Override
    public void accept(final ResourceLocation id, final Recipe<?> recipe, @Nullable final AdvancementHolder advancement,
                       final ICondition... conditions) {
        if (recipe instanceof ProcessingRecipe processing) {
            final Item main = chipOf(processing, DIE, MEMORY, CONTROLLER);
            final Item second = chipOf(processing, CONTROLLER);
            held.add(new Held(id, processing, advancement, conditions, lot(processing), made(processing), main,
                    second == main ? null : second));
        } else {
            out.accept(id, recipe, advancement, conditions);
        }
    }

    @Override
    public Advancement.Builder advancement() {
        return out.advancement();
    }

    /** Writes every recipe held, each model's chip of its class. */
    void finish() {
        final Map<Held, Classes> classes = classes();
        for (final Held recipe : held) {
            final Classes given = classes.get(recipe);
            if (given != null) {
                counted.merge(recipe.chip(), given.main(), Math::max);
                if (given.second() > 0) {
                    counted.merge(recipe.second(), given.second(), Math::max);
                }
            }
            out.accept(recipe.id(), given == null ? recipe.recipe()
                    : classed(recipe, given, pins.of(recipe.id()).equals(PLAIN)), recipe.advancement(),
                    recipe.conditions());
        }
    }

    /* The classes each recipe in a pair that fits takes of its chips; none for the rest. */
    private Map<Held, Classes> classes() {
        final Map<Item, Map<Held, Set<Held>>> fits = new LinkedHashMap<>();
        final Map<ResourceLocation, List<Held>> byKind = held.stream().collect(Collectors.groupingBy(
                recipe -> recipe.recipe().kind().id(), LinkedHashMap::new, Collectors.toList()));
        for (final List<Held> kind : byKind.values()) {
            for (final Held big : kind) {
                for (final Held small : kind) {
                    if (big != small && big.chip() != null && big.chip() == small.chip()
                            && !big.made().equals(small.made()) && fitsIn(small.lot(), big.lot())) {
                        final Map<Held, Set<Held>> graph = fits.computeIfAbsent(big.chip(), chip -> new HashMap<>());
                        graph.computeIfAbsent(big, recipe -> new HashSet<>()).add(small);
                        graph.computeIfAbsent(small, recipe -> new HashSet<>()).add(big);
                    }
                }
            }
        }
        final Map<Held, Classes> classes = new HashMap<>();
        for (final Map.Entry<Item, Map<Held, Set<Held>>> chip : fits.entrySet()) {
            final Map<Held, Set<Held>> graph = chip.getValue();
            final String key = key(chip.getKey());
            final List<Held> order = new ArrayList<>(graph.keySet());
            order.sort(Comparator.<Held>comparingLong(recipe -> -recipe.lot().get(key))
                    .thenComparingInt(recipe -> -graph.get(recipe).size())
                    .thenComparing(recipe -> recipe.id().toString()));
            for (final Held recipe : order) {
                pins.of(recipe.id()).filter(pinned -> pinned > 0).ifPresent(pinned ->
                        classes.put(recipe, pinnedTo(recipe, new Classes(pinned, 0), graph.get(recipe), classes)));
            }
            for (final Held recipe : order) {
                if (!classes.containsKey(recipe)) {
                    classes.put(recipe, firstFree(recipe, graph.get(recipe), classes));
                }
            }
        }
        return classes;
    }

    /* The published classes of {@code recipe}, which its published {@code neighbours} must still leave it. */
    private static Classes pinnedTo(final Held recipe, final Classes pinned, final Set<Held> neighbours,
                                    final Map<Held, Classes> given) {
        for (final Held other : neighbours) {
            if (given.containsKey(other) && clash(recipe, pinned, other, given.get(other))) {
                throw new IllegalStateException(recipe.id() + " and " + other.id() + " were published with one class "
                        + "of chip, and now one's lot holds the other's; give one of them another ingredient");
            }
        }
        return pinned;
    }

    /*
     * The first classes {@code recipe} may take beside its {@code neighbours} that have theirs: of its own chip alone
     * while that is enough, then of its controller chip too.
     */
    private static Classes firstFree(final Held recipe, final Set<Held> neighbours, final Map<Held, Classes> given) {
        final int most = recipe.second() == null ? 0 : ChipClasses.MOST;
        for (int second = 0; second <= most; second++) {
            for (int main = 1; main <= ChipClasses.MOST; main++) {
                final Classes tried = new Classes(main, second);
                final boolean free = neighbours.stream().noneMatch(other -> given.containsKey(other)
                        && clash(recipe, tried, other, given.get(other)));
                if (free) {
                    return tried;
                }
            }
        }
        throw new IllegalStateException(recipe.id() + " would need more classes than its chips have; give some of the "
                + "models of its family another ingredient");
    }

    /* Whether, of two recipes of these classes, one's lot would still make the other. */
    private static boolean clash(final Held a, final Classes ofA, final Held b, final Classes ofB) {
        return makes(a, ofA, b, ofB) || makes(b, ofB, a, ofA);
    }

    /*
     * Whether the lot of {@code big} would make {@code small}: it holds it whole, and its chips are of the classes
     * {@code small} asks, which asks none of a chip it takes plain.
     */
    private static boolean makes(final Held big, final Classes ofBig, final Held small, final Classes ofSmall) {
        return fitsIn(small.lot(), big.lot()) && ofSmall.main() == ofBig.main()
                && (ofSmall.second() == 0 || ofSmall.second() == ofBig.second());
    }

    /* The recipe with its chips of the classes given, as many as before; {@code plain} takes the plain chip too. */
    private static ProcessingRecipe classed(final Held held, final Classes given, final boolean plain) {
        final ProcessingRecipe recipe = held.recipe();
        final List<SizedIngredient> inputs = new ArrayList<>();
        for (final SizedIngredient input : recipe.inputs()) {
            final Item only = only(input.ingredient());
            final int grade = only == null ? 0 : only == held.chip() ? given.main()
                    : only == held.second() ? given.second() : 0;
            inputs.add(grade > 0 ? new SizedIngredient(graded(only, grade, plain && only == held.chip()),
                    input.count()) : input);
        }
        return new ProcessingRecipe(recipe.kind(), inputs, recipe.fluidInputs(), recipe.outputs(),
                recipe.fluidOutputs(), recipe.ticks(), recipe.energyPerTick(), recipe.catalysts(),
                recipe.matterInputs(), recipe.matterOutputs(), recipe.byproducts(), recipe.conditions(),
                recipe.knowledge());
    }

    /* {@code chip} of class {@code grade}, or the plain one as well, which is a chip with nothing marked on it. */
    private static Ingredient graded(final Item chip, final int grade, final boolean plain) {
        final Ingredient classed = DataComponentIngredient.of(false, ComputingComponents.CHIP_CLASS.get(), grade, chip);
        return plain ? CompoundIngredient.of(classed, DataComponentIngredient.of(true, new ItemStack(chip))) : classed;
    }

    /* Whether every input of {@code small} is in {@code big}, as many or more. */
    private static boolean fitsIn(final Map<String, Long> small, final Map<String, Long> big) {
        for (final Map.Entry<String, Long> input : small.entrySet()) {
            if (big.getOrDefault(input.getKey(), 0L) < input.getValue()) {
                return false;
            }
        }
        return true;
    }

    /* What a lot of the recipe holds: each item input, liquid and matter by what it is, and how much of it. */
    private static Map<String, Long> lot(final ProcessingRecipe recipe) {
        final Map<String, Long> lot = new HashMap<>();
        for (final SizedIngredient input : recipe.inputs()) {
            final Item only = only(input.ingredient());
            lot.merge(only != null ? key(only) : Ingredient.CODEC.encodeStart(JsonOps.INSTANCE, input.ingredient())
                    .getOrThrow().toString(), (long) input.count(), Long::sum);
        }
        for (final SizedFluidIngredient fluid : recipe.fluidInputs()) {
            lot.merge("fluid:" + FluidIngredient.CODEC.encodeStart(JsonOps.INSTANCE, fluid.ingredient()).getOrThrow(),
                    (long) fluid.amount(), Long::sum);
        }
        for (final MatterStack matter : recipe.matterInputs()) {
            lot.merge("matter:" + matter.material().id(), matter.amount(), Long::sum);
        }
        return lot;
    }

    /* What the recipe makes, by the ids of its items, or of its liquids for one that makes none. */
    private static String made(final ProcessingRecipe recipe) {
        if (!recipe.outputs().isEmpty()) {
            return recipe.outputs().stream().map(stack -> key(stack.getItem())).collect(Collectors.joining(","));
        }
        return recipe.fluidOutputs().stream().map(fluid -> BuiltInRegistries.FLUID.getKey(fluid.getFluid())
                .toString()).collect(Collectors.joining(","));
    }

    /*
     * The chip that makes the recipe's model, of the ranks given: its die, else its memory chip, else its controller
     * chip, the one it takes most of; none when it takes no such chip.
     */
    private static @Nullable Item chipOf(final ProcessingRecipe recipe, final int... ranks) {
        for (final int asked : ranks) {
            Item best = null;
            int bestCount = 0;
            for (final SizedIngredient input : recipe.inputs()) {
                final Item only = only(input.ingredient());
                if (only instanceof ChipItem && rank(only) == asked && input.count() > bestCount) {
                    best = only;
                    bestCount = input.count();
                }
            }
            if (best != null) {
                return best;
            }
        }
        return null;
    }

    /* A die first, then a memory chip, then a controller chip. */
    private static int rank(final Item chip) {
        if (ChainChips.dieOf(chip).isPresent()) {
            return DIE;
        }
        for (int i = 0; i < ChainParts.ERAS.size(); i++) {
            if (ChainParts.MEMORY_CHIPS.get(i).get() == chip) {
                return MEMORY;
            }
            if (ChainParts.CONTROLLER_CHIPS.get(i).get() == chip) {
                return CONTROLLER;
            }
        }
        return 0;
    }

    /* The one item an ingredient of a single item stands for, or none for a tag, a custom one or several. */
    private static @Nullable Item only(final Ingredient ingredient) {
        if (ingredient.isCustom() || ingredient.getValues().length != 1
                || !(ingredient.getValues()[0] instanceof Ingredient.ItemValue value)) {
            return null;
        }
        return value.item().getItem();
    }

    private static String key(final Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    /* The class a recipe takes of its main chip, 1 for A, and of its controller chip, 0 for a plain one. */
    private record Classes(int main, int second) {
    }

    /*
     * A processing recipe held until all are written, with its lot, what it makes, its main chip, and its controller
     * chip when that is not its main one.
     */
    private record Held(ResourceLocation id, ProcessingRecipe recipe, @Nullable AdvancementHolder advancement,
                        ICondition[] conditions, Map<String, Long> lot, String made, @Nullable Item chip,
                        @Nullable Item second) {
    }
}
