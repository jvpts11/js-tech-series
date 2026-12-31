/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit;

import com.mojang.logging.LogUtils;
import dev.jstech.tests.JsTests;
import java.lang.annotation.ElementType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import org.slf4j.Logger;

/**
 * Runs only some of the GameTests, so a change is proved by the tests that cover it without waiting for all of them.
 * {@code -PgtMods=core,industrial} keeps the suites of those mods ({@link TestSuites}). {@code
 * -PgtOnly=DockStationGameTests,fs_append} keeps every test of a named class, and every test whose name holds one of
 * the other words. Given both, a test runs when it is in one of the suites and is named; with neither, every test runs.
 * In every run, a test that {@link NeedsMods needs} a mod the run does not have is left out, and the log says which.
 * Shared out over several servers ({@code runGameTests0 runGameTests1 --parallel}), each server keeps its share of the
 * classes, every class whole on one of them, and the shares together are every test.
 *
 * <p>The game test server takes its own copy of the tests when it is made and groups that copy into batches only as it
 * starts, so the copy is narrowed in between, as the server is about to start.
 */
@EventBusSubscriber(modid = JsTests.MODID)
public final class GameTestSelection {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String ONLY = "jsc.gametests.only";
    private static final String MODS = "jsc.gametests.mods";
    private static final String SHARD = "jsc.gametests.shard";
    private static final String SHARDS = "jsc.gametests.shards";

    private GameTestSelection() {
    }

    @SubscribeEvent
    public static void onAboutToStart(final ServerAboutToStartEvent event) {
        final String only = System.getProperty(ONLY, "").strip();
        final String mods = System.getProperty(MODS, "").strip();
        if (!(event.getServer() instanceof GameTestServer server)) {
            return;
        }
        final List<TestFunction> tests;
        try {
            final Field field = GameTestServer.class.getDeclaredField("testFunctions");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            final List<TestFunction> found = (List<TestFunction>) field.get(server);
            tests = found;
        } catch (final ReflectiveOperationException | RuntimeException e) {
            LOGGER.error("[JSC-GT] could not narrow the GameTests to {} {}; running all of them", mods, only, e);
            return;
        }
        final Map<String, Class<?>> holders = holders();
        leaveOutWhatNeedsAbsentMods(tests, holders);
        if (!only.isEmpty() || !mods.isEmpty()) {
            keepAsked(tests, holders, only, mods);
        }
        shareOut(tests, holders, Integer.getInteger(SHARD, 0), Integer.getInteger(SHARDS, 1));
    }

    /* Keeps the tests of the suites {@code mods} names, and of those the ones {@code only} names. */
    private static void keepAsked(final List<TestFunction> tests, final Map<String, Class<?>> holders,
                                  final String only, final String mods) {
        final int all = tests.size();
        // A mistyped suite stops the server: a smaller battery, or none, would end on "All 0 required tests passed".
        final Set<String> suites = TestSuites.asked(mods);
        final Set<String> inSuites = new HashSet<>();
        for (final Class<?> holder : holders.values()) {
            if (suites.contains(TestSuites.of(holder))) {
                addTests(holder, inSuites);
            }
        }
        final Set<String> names = new HashSet<>();
        final Set<String> words = new HashSet<>();
        for (final String entry : only.split(",")) {
            final String word = entry.strip();
            if (word.isEmpty()) {
                continue;
            }
            // Two suites may have a class of one name; naming it asks for both.
            final List<Class<?>> named = holders.values().stream()
                    .filter(holder -> holder.getSimpleName().equals(word)).toList();
            named.forEach(holder -> addTests(holder, names));
            if (named.isEmpty()) {
                words.add(word.toLowerCase(Locale.ROOT));
            }
        }
        tests.removeIf(test -> !(suites.isEmpty() || inSuites.contains(test.testName()))
                || !(only.isEmpty() || names.contains(test.testName())
                        || words.stream().anyMatch(test.testName()::contains)));
        if (tests.isEmpty()) {
            throw new IllegalStateException("no GameTest is in the suites [" + mods + "] and named [" + only
                    + "], so the run would prove nothing");
        }
        LOGGER.info("[JSC-GT] running {} of {} GameTests for suites [{}] and names [{}]", tests.size(), all, mods,
                only);
    }

    /*
     * Takes out every test that needs a mod this run has not loaded, or needs absent one it has, its own NeedsMods or
     * its class's, and says how many went for each mod: a run without Mekanism proves the rest, not the Mekanism
     * bridge, and a run with Curios does not prove what the game does without it.
     */
    private static void leaveOutWhatNeedsAbsentMods(final List<TestFunction> tests,
                                                    final Map<String, Class<?>> holders) {
        final Map<String, String> missing = new HashMap<>();
        for (final Class<?> holder : holders.values()) {
            final NeedsMods onClass = holder.getAnnotation(NeedsMods.class);
            for (final Method method : holder.getDeclaredMethods()) {
                if (!method.isAnnotationPresent(GameTest.class)) {
                    continue;
                }
                final NeedsMods onMethod = method.getAnnotation(NeedsMods.class);
                for (final NeedsMods needs : new NeedsMods[] {onClass, onMethod}) {
                    if (needs == null) {
                        continue;
                    }
                    for (final String mod : needs.value()) {
                        if (!ModList.get().isLoaded(mod)) {
                            missing.putIfAbsent(method.getName().toLowerCase(Locale.ROOT), mod);
                        }
                    }
                    for (final String mod : needs.absent()) {
                        if (ModList.get().isLoaded(mod)) {
                            missing.putIfAbsent(method.getName().toLowerCase(Locale.ROOT), "with " + mod);
                        }
                    }
                }
            }
        }
        final Map<String, Integer> byMod = new HashMap<>();
        tests.removeIf(test -> {
            final String mod = missing.get(test.testName());
            if (mod != null) {
                byMod.merge(mod, 1, Integer::sum);
            }
            return mod != null;
        });
        if (!byMod.isEmpty()) {
            LOGGER.info("[JSC-GT] left out the GameTests whose mods this run has not loaded, or has: {}", byMod);
        }
    }

    /*
     * Keeps the share of server {@code shard} of {@code shards}: the classes handed out from the one with the most
     * tests to the one with the fewest, each to the server with the fewest so far, so the servers end near together. A
     * test no class here claims, one a generator makes say, stays with the first server, so none is lost.
     */
    private static void shareOut(final List<TestFunction> tests, final Map<String, Class<?>> holders, final int shard,
                                 final int shards) {
        if (shards <= 1) {
            return;
        }
        final Set<String> asked = new HashSet<>();
        tests.forEach(test -> asked.add(test.testName()));
        final Map<String, Set<String>> byClass = new HashMap<>();
        holders.forEach((name, holder) -> {
            final Set<String> held = new HashSet<>();
            addTests(holder, held);
            held.retainAll(asked);
            byClass.put(name, held);
        });
        final List<String> order = new ArrayList<>(byClass.keySet());
        order.sort(Comparator.comparingInt((String name) -> -byClass.get(name).size())
                .thenComparing(Comparator.naturalOrder()));
        final int[] load = new int[shards];
        final Set<String> mine = new HashSet<>();
        final Set<String> claimed = new HashSet<>();
        for (final String name : order) {
            int least = 0;
            for (int i = 1; i < shards; i++) {
                least = load[i] < load[least] ? i : least;
            }
            load[least] += byClass.get(name).size();
            claimed.addAll(byClass.get(name));
            if (least == shard) {
                mine.addAll(byClass.get(name));
            }
        }
        final int all = tests.size();
        tests.removeIf(test -> !mine.contains(test.testName())
                && (shard != 0 || claimed.contains(test.testName())));
        LOGGER.info("[JSC-GT] server {} of {} keeps {} of {} GameTests", shard + 1, shards, tests.size(), all);
    }

    /* Every GameTest holder of the tests mod, by its full name: two suites may have a class of one simple name. */
    private static Map<String, Class<?>> holders() {
        final Map<String, Class<?>> found = new HashMap<>();
        final List<String> classNames = ModList.get().getModFileById(JsTests.MODID).getFile().getScanResult()
                .getAnnotatedBy(GameTestHolder.class, ElementType.TYPE)
                .map(annotation -> annotation.clazz().getClassName()).toList();
        for (final String className : classNames) {
            try {
                final Class<?> holder = Class.forName(className, false, GameTestSelection.class.getClassLoader());
                found.put(className, holder);
            } catch (final ClassNotFoundException missing) {
                LOGGER.warn("[JSC-GT] the GameTest holder {} could not be loaded", className, missing);
            }
        }
        return found;
    }

    /* Adds the names of every GameTest the class holds, as the server names them. */
    private static void addTests(final Class<?> holder, final Set<String> names) {
        for (final Method method : holder.getDeclaredMethods()) {
            if (method.isAnnotationPresent(GameTest.class)) {
                names.add(method.getName().toLowerCase(Locale.ROOT));
            }
        }
    }
}
