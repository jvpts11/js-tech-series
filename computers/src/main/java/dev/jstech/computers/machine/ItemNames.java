/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.unify.Unification;
import dev.jstech.core.unify.UnifyPlan;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * What a player means by the name they typed.
 *
 * <p>A registry id is what a machine calls a thing; nobody types one at a prompt when they can help it. This
 * turns {@code cobblestone}, {@code minecraft:cobblestone} and {@code "oak log"} alike into the things they
 * could stand for, in the order a person would expect: the one thing named exactly, then the things whose name
 * begins with it, then the things whose name has it somewhere. What the network is holding comes first among
 * equals, since a name typed at a network terminal nearly always means something that is in there.
 *
 * <p>Several answers is an answer. A name that fits more than one thing is not a failure to be guessed at: the
 * caller shows them and asks which, which is the whole reason this does not return one key.
 */
public final class ItemNames {

    /** How many things a name may fit before the list is cut short rather than filling the glass. */
    public static final int MOST_MATCHES = 8;

    /*
     * Every item there is by the name it shows and by its id's path, in lower case, read once for the language the
     * game reads its names in, and the language it was read for: a statement that names something the network holds
     * none of looks it up here instead of reading every item there is again.
     */
    private static Map<String, StorageKey> byName = Map.of();
    /* Every item by the name it shows, in lower case: several where several share it. */
    private static Map<String, List<StorageKey>> byShown = Map.of();
    /* Every item by the end of its id: several where two mods end one the same. */
    private static Map<String, List<StorageKey>> byPath = Map.of();
    @Nullable
    private static Language namesRead;
    /* Which items stood for which when the names were read: a world's data loaded again may have changed it. */
    @Nullable
    private static UnifyPlan planRead;

    private ItemNames() {
    }

    /**
     * What that name could stand for, best first.
     *
     * @param typed  what the player wrote, with or without a namespace, in any case
     * @param stored what the network is holding, which is what a name most likely means at a terminal
     */
    public static List<StorageKey> matching(final String typed, final Map<StorageKey, Long> stored) {
        final String wanted = typed == null ? "" : typed.trim().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return List.of();
        }
        /*
         * A name written the way a machine writes one is that thing and nothing else, so it never opens a
         * question. Everything else is a search, and what is in the network is searched before the registry.
         */
        final StorageKey exact = exact(wanted, stored);
        if (exact != null) {
            return List.of(exact);
        }
        final Map<StorageKey, Integer> found = new LinkedHashMap<>();
        for (final StorageKey key : stored.keySet()) {
            rank(key, wanted, found);
        }
        /*
         * The registry is only read when the network is holding nothing of that name, which is the one case
         * where it has to be: asking to craft something there is none of. Reading it is reading every item
         * there is, so a name that the network can answer never pays for that.
         */
        if (found.isEmpty()) {
            for (final Item item : BuiltInRegistries.ITEM) {
                rank(StorageKey.of(item), wanted, found);
            }
        }
        final List<StorageKey> out = new ArrayList<>(found.keySet());
        out.sort((left, right) -> Integer.compare(found.get(left), found.get(right)));
        return out.size() > MOST_MATCHES ? List.copyOf(out.subList(0, MOST_MATCHES)) : List.copyOf(out);
    }

    /**
     * The one thing named exactly so, by its id or by the name the game shows, or null when nothing is.
     *
     * <p>What a statement that acts on items means by a name: a near match would act on the wrong thing, so a
     * name that only begins or holds the one typed is no answer here. What the network holds comes first, and the
     * registry is read only when the network holds nothing of that name, as for a CRAFT of something there is none
     * of yet; between two things of one name, the first found is taken.
     */
    @Nullable
    public static StorageKey exactly(final String typed, final Map<StorageKey, Long> stored) {
        final String wanted = typed == null ? "" : typed.trim().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return null;
        }
        final StorageKey exact = exact(wanted, stored);
        if (exact != null) {
            return exact;
        }
        for (final StorageKey key : stored.keySet()) {
            if (named(key, wanted)) {
                return key;
            }
        }
        return everyItemNamed(wanted);
    }

    /**
     * Every thing named exactly so by the name the game shows, when the network holds none of that name: what a
     * statement asks of a name the network cannot settle. One thing is the answer; several are a question the player
     * answers by writing an id. Empty when the network holds one of that name, or nothing goes by it.
     */
    public static List<StorageKey> sharingTheName(final String typed, final Map<StorageKey, Long> stored) {
        final String wanted = typed == null ? "" : typed.trim().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty() || exact(wanted, stored) != null) {
            return List.of();
        }
        for (final StorageKey key : stored.keySet()) {
            if (named(key, wanted)) {
                return List.of(key);
            }
        }
        return List.copyOf(everyItemShowing(wanted));
    }

    /**
     * The one thing that name is whatever a network holds: by its id, Minecraft's when it is written without a
     * namespace, else the only item whose id ends in it, else the only one the game shows by it. None when nothing goes
     * by the name, or when several do.
     */
    public static Optional<StorageKey> alone(final String typed) {
        final String wanted = typed == null ? "" : typed.trim().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return Optional.empty();
        }
        final StorageKey exact = exact(wanted, Map.of());
        if (exact != null) {
            return Optional.of(exact);
        }
        final List<StorageKey> ending = everyItemEnding(wanted);
        final List<StorageKey> found = ending.isEmpty() ? everyItemShowing(wanted) : ending;
        return found.size() == 1 ? Optional.of(found.getFirst()) : Optional.empty();
    }

    /* The item of that name or path among every item there is, air aside, from the names read once a language. */
    @Nullable
    private static synchronized StorageKey everyItemNamed(final String wanted) {
        readNames();
        return byName.get(wanted);
    }

    /* Every item showing exactly that name, from the names read once a language. */
    private static synchronized List<StorageKey> everyItemShowing(final String wanted) {
        readNames();
        return byShown.getOrDefault(wanted, List.of());
    }

    /* Every item whose id ends in exactly that, from the names read once a language. */
    private static synchronized List<StorageKey> everyItemEnding(final String wanted) {
        readNames();
        return byPath.getOrDefault(wanted, List.of());
    }

    /* Reads every item's name and id once for the language the game reads its names in. */
    private static void readNames() {
        final Language language = Language.getInstance();
        final UnifyPlan plan = Unification.current();
        if (language == namesRead && plan == planRead) {
            return;
        }
        final Map<String, StorageKey> names = new HashMap<>();
        final Map<String, List<StorageKey>> shown = new HashMap<>();
        final Map<String, List<StorageKey>> ending = new HashMap<>();
        for (final Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) {
                continue;
            }
            // A copy is found by its own name and id too, as the item the network keeps it as.
            final StorageKey key = StorageKey.of(item);
            final String name = new ItemStack(item).getHoverName().getString().toLowerCase(Locale.ROOT);
            final String path = BuiltInRegistries.ITEM.getKey(item).getPath();
            names.putIfAbsent(name, key);
            names.putIfAbsent(path, key);
            addOnce(shown, name, key);
            addOnce(ending, path, key);
        }
        byName = names;
        byShown = shown;
        byPath = ending;
        namesRead = language;
        planRead = plan;
    }

    /* Several copies of one thing are that thing once, so none of them makes a question of its name. */
    private static void addOnce(final Map<String, List<StorageKey>> names, final String name, final StorageKey key) {
        final List<StorageKey> sharing = names.computeIfAbsent(name, ignored -> new ArrayList<>());
        if (!sharing.contains(key)) {
            sharing.add(key);
        }
    }

    /* Whether {@code key} shows that name, or has it as the path of its id. */
    private static boolean named(final StorageKey key, final String wanted) {
        return key.displayName().getString().toLowerCase(Locale.ROOT).equals(wanted)
                || key.registryId().getPath().equals(wanted);
    }

    /**
     * The one thing that name is, written as a machine writes one, or null when it is a name to search for.
     *
     * <p>A name with a namespace is a registry id and answers for every kind of thing a network holds; one
     * without is taken as vanilla's when an item answers to it, which is what {@code iron_ingot} means.
     */
    private static StorageKey exact(final String wanted, final Map<StorageKey, Long> stored) {
        if (wanted.contains(":")) {
            for (final StorageKey key : stored.keySet()) {
                if (key.registryId().toString().equals(wanted)) {
                    return key;
                }
            }
            // An item first, then a liquid or a gas by the same id: a network holds all three, and makes them too.
            return StorageKey.byName(wanted);
        }
        return StorageKey.byName(wanted);
    }

    /** Scores how well a key answers to the name, and remembers the best score it has had. */
    private static void rank(final StorageKey key, final String wanted, final Map<StorageKey, Integer> found) {
        final String display = key.displayName().getString().toLowerCase(Locale.ROOT);
        final String path = key.registryId().getPath();
        final int score;
        if (display.equals(wanted) || path.equals(wanted)) {
            score = 0;
        } else if (display.startsWith(wanted) || path.startsWith(wanted)) {
            score = 1;
        } else if (display.contains(wanted) || path.contains(wanted)) {
            score = 2;
        } else {
            return;
        }
        found.merge(key, score, Math::min);
    }
}
