/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.jstechseries.SeriesCompounds;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.Eras;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.material.Material;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * Each chip's wafers on their one pass through the machines (computers/docs/design/survival.md, "How a chip is made"):
 * exposed by its era's Lithography Station through the chip's mask, etched by the Plasma Etcher, doped by the Ion
 * Implanter and finished by the Deposition Chamber, from which the Packaging Line cuts it into its chips. Each step is
 * a recipe of its own, from one of these items to the next, so a recipe viewer shows every step and any autocrafting
 * makes them in turn. A wafer of light (laser diodes, LEDs) takes the same pass from its own material's wafer. A
 * qubit's wafer goes from its exposure straight to the Deposition Chamber, where its junctions are evaporated.
 */
public final class ChipWafers {

    /*
     * The wafers of the light: the era each is first made in, its material, its mask and what it is cut into, named
     * after their material, AlGaInP by its letters, and gallium nitride's two after what they become.
     */
    private static final List<Light> LIGHTS = List.of(
            new Light("gallium_arsenide", SeriesCompounds.GALLIUM_ARSENIDE_NAME.text().english(), HardwareEra.LEGACY,
                    SeriesCompounds.GALLIUM_ARSENIDE, ChainChips.LASER_DIODE_MASK,
                    ChainParts.GALLIUM_ARSENIDE_LASER_DIODE, 16),
            new Light("algainp", "AlGaInP", HardwareEra.TRANSITION, SeriesCompounds.ALGAINP,
                    ChainChips.LASER_DIODE_MASK, ChainParts.ALGAINP_LASER_DIODE, 16),
            new Light("gallium_nitride_laser", SeriesCompounds.GALLIUM_NITRIDE_NAME.text().english() + " Laser",
                    HardwareEra.STANDARD, SeriesCompounds.GALLIUM_NITRIDE, ChainChips.LASER_DIODE_MASK,
                    ChainParts.GALLIUM_NITRIDE_LASER_DIODE, 16),
            new Light("gallium_nitride_led", SeriesCompounds.GALLIUM_NITRIDE_NAME.text().english() + " LED",
                    HardwareEra.STANDARD, SeriesCompounds.GALLIUM_NITRIDE, ChainChips.LED_MASK, ChainParts.LED, 32));
    /* The steps of a qubit's wafer: its junctions are evaporated over the exposed pattern, with nothing etched. */
    private static final Set<Step> EVAPORATED = EnumSet.of(Step.EXPOSED, Step.FINISHED);
    private static final List<Wafers> ALL = declared();
    /* The wafers of the chips other mods brought: added to only while the game loads. */
    private static final List<Wafers> BROUGHT = new CopyOnWriteArrayList<>();
    private static final Map<Item, Stage> BY_ITEM = new HashMap<>();

    private ChipWafers() {
    }

    /** Declares every chip's wafers, from the mod's constructor. */
    public static void declare() {
        // Loading the class declares them.
    }

    /**
     * Has the machines and the tooltips know the wafers of another mod's chip, while the game loads.
     *
     * @throws IllegalStateException once the game has loaded
     */
    public static void add(final Wafers wafers) {
        if (Eras.settled()) {
            throw new IllegalStateException("the wafers of " + wafers.path() + " are added after the game has loaded");
        }
        BROUGHT.add(wafers);
    }

    /** Every one of this mod's own chips' wafers and every wafer of light's, silicon first. */
    public static List<Wafers> all() {
        return ALL;
    }

    /** The wafers a chip (a memory, controller, processor, graphics, hashing or mobile chip) is made of, if any. */
    public static Optional<Wafers> ofChip(final Item chip) {
        return everyone().filter(wafers -> wafers.made().get() == chip).findFirst();
    }

    /** Where {@code item} stands on its pass, when it is one of these wafers. */
    public static Optional<Stage> stageOf(final Item item) {
        if (BY_ITEM.isEmpty()) {
            synchronized (BY_ITEM) {
                if (BY_ITEM.isEmpty()) {
                    everyone().forEach(wafers -> wafers.steps().forEach((step, wafer) ->
                            BY_ITEM.put(wafer.get(), new Stage(wafers, step))));
                }
            }
        }
        return Optional.ofNullable(BY_ITEM.get(item));
    }

    /** Whether {@code item} is a mask a Lithography Station exposes a wafer through: a chip's or a light's. */
    public static boolean isMask(final Item item) {
        return everyone().anyMatch(wafers -> wafers.mask().get() == item);
    }

    /* This mod's wafers, then the other mods'. */
    private static Stream<Wafers> everyone() {
        return Stream.concat(ALL.stream(), BROUGHT.stream());
    }

    private static List<Wafers> declared() {
        final List<Wafers> out = new ArrayList<>();
        for (int i = 0; i < ChainParts.ERAS.size(); i++) {
            final Era era = ChainParts.ERAS.get(i);
            final String eraName = ChainParts.englishName(era);
            out.add(silicon("memory_" + era.path(), "Memory", eraName, era, ChainParts.MEMORY_MASKS.get(i),
                    ChainParts.MEMORY_CHIPS.get(i)));
            out.add(silicon("controller_" + era.path(), "Controller", eraName, era,
                    ChainParts.CONTROLLER_MASKS.get(i), ChainParts.CONTROLLER_CHIPS.get(i)));
        }
        for (final ChainChips.Die die : ChainChips.all()) {
            final String eraName = ChainParts.englishName(die.era());
            final String suffix = die.path().isEmpty() ? die.era().path() : die.era().path() + "_" + die.path();
            final String word = switch (die.kind()) {
                case PROCESSOR -> "Processor";
                case GRAPHICS -> "Graphics";
                case HASHING -> "Hashing";
                case MOBILE -> "Mobile";
                case QUBIT -> "Qubit";
            };
            // A hashing die and a qubit's are their era's one; any other goes by its microarchitecture too.
            final String detail = die.path().isEmpty() ? eraName : die.english() + ", " + eraName;
            final Set<Step> steps = die.kind() == ChainChips.Kind.QUBIT ? EVAPORATED : EnumSet.allOf(Step.class);
            out.add(silicon(word.toLowerCase(Locale.ROOT) + "_" + suffix, word, detail, die.era(), die.mask(),
                    die.chip(), steps));
        }
        for (final Light light : LIGHTS) {
            final Map<Step, Supplier<Item>> steps = new EnumMap<>(Step.class);
            for (final Step step : Step.values()) {
                final String model = step == Step.FINISHED ? "wafer/finished_" + light.finishedLook()
                        : "wafer/" + step.path() + "_" + light.era().path();
                steps.put(step, ChainParts.part(step.path() + "_wafer_" + light.path(), light.era())
                        .look(IItemLook.parent(JsComputers.MODID + ":item/" + model))
                        .named(step.english() + " " + light.english() + " Wafer").register());
            }
            out.add(new Wafers(light.path(), light.era(), light.mask(), light.made(), light.cut(), light.material(),
                    steps));
        }
        return List.copyOf(out);
    }

    /* A silicon chip's wafers that takes the whole pass. */
    private static Wafers silicon(final String path, final String kind, final String detail, final Era era,
                                  final ItemEntry<Item> mask, final ItemEntry<Item> chip) {
        return silicon(path, kind, detail, era, mask, chip, EnumSet.allOf(Step.class));
    }

    /*
     * A silicon chip's wafers at each step of its {@code pass}, named by the step each comes out of, the chip's
     * {@code kind} and the {@code detail} in brackets after it (its microarchitecture and era), each drawn as its era's
     * wafer at that step.
     */
    private static Wafers silicon(final String path, final String kind, final String detail, final Era era,
                                  final ItemEntry<Item> mask, final ItemEntry<Item> chip, final Set<Step> pass) {
        final Map<Step, Supplier<Item>> steps = new EnumMap<>(Step.class);
        for (final Step step : pass) {
            steps.put(step, ChainParts.part(step.path() + "_wafer_" + path, era)
                    .look(IItemLook.parent(JsComputers.MODID + ":item/wafer/" + step.path() + "_" + era.path()))
                    .named(step.english() + " " + kind + " Wafer (" + detail + ")").register());
        }
        return new Wafers(path, era, mask, chip, 0, null, steps);
    }

    /** A wafer's place on its pass, by the machine it came out of. */
    public enum Step {
        EXPOSED("exposed", "Exposed"),
        ETCHED("etched", "Etched"),
        DOPED("doped", "Doped"),
        FINISHED("finished", "Finished");

        private final String path;
        private final String english;

        Step(final String path, final String english) {
            this.path = path;
            this.english = english;
        }

        public String path() {
            return path;
        }

        String english() {
            return english;
        }
    }

    /**
     * One chip's wafers, or one wafer of light's.
     *
     * @param path     what their ids end in: the chip's, or the light's
     * @param era      the era of the station that exposes them
     * @param mask     the mask they are exposed through
     * @param made     what the Packaging Line cuts the finished wafer into
     * @param cut      for a wafer of light, how many it is cut into; 0 for a silicon chip's, which goes by its dies
     * @param material for a wafer of light, the material whose wafer it starts from; none for silicon's
     * @param steps    the wafer after each step
     */
    public record Wafers(String path, Era era, Supplier<Item> mask, Supplier<Item> made, int cut,
                         @Nullable Material material, Map<Step, Supplier<Item>> steps) {

        public Wafers {
            steps = Collections.unmodifiableMap(new EnumMap<>(steps));
        }

        /** The wafer at {@code step}, one it takes. */
        public Supplier<Item> at(final Step step) {
            return Objects.requireNonNull(steps.get(step), () -> path + " takes no step " + step.path());
        }

        /**
         * Whether its pass is a qubit's: from its exposure straight to the Deposition Chamber, where its junctions are
         * evaporated, never etched nor doped.
         */
        public boolean evaporated() {
            return !steps.containsKey(Step.ETCHED);
        }

        /** Whether these are a wafer of light's. */
        public boolean light() {
            return material != null;
        }
    }

    /**
     * Where a wafer stands on its pass.
     *
     * @param wafers the chip's wafers it is one of
     * @param step   the step it came out of
     */
    public record Stage(Wafers wafers, Step step) {
    }

    /* A wafer of light: its ids' end, its English name, its era, material, mask, what it is cut into and how many. */
    private record Light(String path, String english, Era era, Material material, ItemEntry<Item> mask,
                         Supplier<Item> made, int cut) {

        /* The finished wafer's picture: Gallium Nitride's is one for its laser diodes and its LEDs. */
        String finishedLook() {
            return path.startsWith("gallium_nitride") ? "gallium_nitride" : path;
        }
    }
}
