/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.paradox;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlParseResult;
import dev.jstech.computers.program.iql.IqlParser;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The plans of production that go on by themselves once they were sent to a network (computers/docs/design/
 * programs.md): one told to load new machines puts its recipes in every machine that joins and can run them, and one
 * told to wait for its machines makes its jobs as the last of them comes in. Looked at every few seconds, and only for
 * the networks that keep such a plan.
 */
public final class PlanLoaders {

    /* How often, in ticks, the networks that keep a plan are looked at. */
    private static final int LOOK_EVERY = 100;

    private static final Codec<Loaded> LOADED = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.listOf().fieldOf("machines").forGetter(Loaded::machines),
            NetworkRecipe.CODEC.fieldOf("recipe").forGetter(Loaded::recipe),
            Codec.INT.optionalFieldOf("needed", 0).forGetter(Loaded::needed)
    ).apply(i, Loaded::new));
    private static final Codec<Plan> PLAN = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(Plan::name),
            LOADED.listOf().fieldOf("recipes").forGetter(Plan::recipes),
            Codec.BOOL.optionalFieldOf("loads_new", false).forGetter(Plan::loadsNew),
            Codec.STRING.listOf().optionalFieldOf("jobs", List.of()).forGetter(Plan::jobs)
    ).apply(i, Plan::new));
    /* The plans each network keeps. */
    private static final ServerState<Map<NetworkUuid, List<Plan>>> PLANS = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "production_plans"),
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value),
                            PLAN.listOf()), Map.<NetworkUuid, List<Plan>>of())
            .fileName("jsc_production_plans")
            .server();
    /* The last machine that came in on each network, while the server runs. */
    private static final Map<MinecraftServer, Map<NetworkUuid, Arrival>> ARRIVALS = new WeakHashMap<>();

    private PlanLoaders() {
    }

    /**
     * A recipe a plan keeps in its machines.
     *
     * @param machines the items that show the machines it runs in
     * @param needed   how many of them the plan needs
     */
    public record Loaded(List<String> machines, NetworkRecipe recipe, int needed) {

        public Loaded {
            machines = List.copyOf(machines);
        }
    }

    /**
     * A plan a network keeps.
     *
     * @param loadsNew whether machines that join are given its recipes
     * @param jobs     the jobs to make once every machine it needs is in, as statements; empty when none wait
     */
    public record Plan(String name, List<Loaded> recipes, boolean loadsNew, List<String> jobs) {

        public Plan {
            recipes = List.copyOf(recipes);
            jobs = List.copyOf(jobs);
        }
    }

    /**
     * A machine that came in and was given a plan's recipe.
     *
     * @param machine the item that shows it
     * @param count   how many of its kind there are now
     * @param needed  how many the plan needs
     * @param at      when, in game time
     */
    public record Arrival(String plan, String machine, int count, int needed, long at) {
    }

    /** Keeps the plans with the world and looks after them, once, from the mod's constructor. */
    public static void register() {
        CoreStates.register(PLANS);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> {
            if (event.getServer().getTickCount() % LOOK_EVERY == 0) {
                look(event.getServer());
            }
        });
    }

    /** Keeps a plan for a network, in the place of one of that name; one with nothing left to do is not kept. */
    public static void keep(final MinecraftServer server, final NetworkUuid network, final Plan plan) {
        PLANS.update(server, all -> {
            final List<Plan> ours = new ArrayList<>(all.getOrDefault(network, List.of()));
            ours.removeIf(one -> one.name().equals(plan.name()));
            if (plan.loadsNew() || !plan.jobs().isEmpty()) {
                ours.add(plan);
            }
            final Map<NetworkUuid, List<Plan>> out = new LinkedHashMap<>(all);
            if (ours.isEmpty()) {
                out.remove(network);
            } else {
                out.put(network, List.copyOf(ours));
            }
            return Map.copyOf(out);
        });
    }

    /** The plan a network keeps under that name, or null. */
    @Nullable
    public static Plan kept(final MinecraftServer server, final NetworkUuid network, final String name) {
        return PLANS.get(server).getOrDefault(network, List.of()).stream().filter(one -> one.name().equals(name))
                .findFirst().orElse(null);
    }

    /** The last machine a plan of a network's was joined by, or null. */
    @Nullable
    public static Arrival lastIn(final MinecraftServer server, final NetworkUuid network, final String plan) {
        final Arrival last = ARRIVALS.getOrDefault(server, Map.of()).get(network);
        return last != null && last.plan().equals(plan) ? last : null;
    }

    /** Lets go of the plans of a network that is gone. */
    public static void forget(final MinecraftServer server, final NetworkUuid network) {
        if (PLANS.get(server).containsKey(network)) {
            PLANS.update(server, all -> {
                final Map<NetworkUuid, List<Plan>> out = new LinkedHashMap<>(all);
                out.remove(network);
                return Map.copyOf(out);
            });
        }
    }

    /** Looks after the plans of every network whose Mainframe is loaded. */
    public static void look(final MinecraftServer server) {
        for (final Map.Entry<NetworkUuid, List<Plan>> kept : List.copyOf(PLANS.get(server).entrySet())) {
            final MainframeBlockEntity mainframe = DataWires.mainframeOf(server.overworld(), kept.getKey());
            if (mainframe != null && mainframe.getLevel() instanceof ServerLevel level) {
                final PlanFloor floor = PlanFloor.of(level, kept.getKey());
                kept.getValue().forEach(plan -> look(level, kept.getKey(), mainframe, floor, plan));
            }
        }
    }

    private static void look(final ServerLevel level, final NetworkUuid network, final MainframeBlockEntity mainframe,
                             final PlanFloor floor, final Plan plan) {
        final Map<String, Integer> counts = floor.counts();
        boolean allIn = true;
        for (final Loaded one : plan.recipes()) {
            final int there = one.machines().stream().mapToInt(item -> counts.getOrDefault(item, 0)).sum();
            allIn &= there >= one.needed();
            if (plan.loadsNew() && floor.put(one.machines(), one.recipe(), true).takes() > 0) {
                ARRIVALS.computeIfAbsent(level.getServer(), none -> new HashMap<>()).put(network, new Arrival(
                        plan.name(), one.machines().getFirst(), there, one.needed(), level.getGameTime()));
            }
        }
        if (allIn && !plan.jobs().isEmpty()) {
            plan.jobs().forEach(job -> make(mainframe, job));
            keep(level.getServer(), network, new Plan(plan.name(), plan.recipes(), plan.loadsNew(), List.of()));
        }
    }

    /** Makes the job a statement tells of on a network's Mainframe; whether it is one. */
    public static boolean make(final MainframeBlockEntity mainframe, final String statement) {
        final IqlParseResult read = IqlParser.tryParse(statement);
        final IqlDefinition job = read.ok() && read.isDefinition() ? read.definition() : null;
        if (job == null || job.verb() != IqlDefinition.Verb.CREATE
                || job.objectType() != IqlDefinition.ObjectType.JOB) {
            return false;
        }
        mainframe.deleteJob(job.name());
        mainframe.iqlCatalog().put(new IqlSavedObject(IqlDefinition.ObjectType.JOB, job.name(), job.body(),
                job.triggerKind(), job.triggerSpec()));
        mainframe.restartJob(job.name());
        mainframe.markIqlCatalogChanged();
        return true;
    }
}
