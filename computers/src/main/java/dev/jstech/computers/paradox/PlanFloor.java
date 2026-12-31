/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.paradox;

import dev.jstech.computers.block.part.CraftingInterfacePart;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.crafting.CraftingFloor;
import dev.jstech.computers.crafting.InterfaceRoutes;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * The machines a network can give work to: its Crafting Computers, which work the benches, and every machine a Crafting
 * Interface of theirs feeds, by the item that shows it; and how a recipe is put in them
 * (computers/docs/design/programs.md).
 */
public final class PlanFloor {

    private final ServerLevel level;
    private final List<CraftingComputerBlockEntity> computers = new ArrayList<>();
    private final Map<BlockPos, Fed> machines = new LinkedHashMap<>();

    /** The item a bench goes by. */
    public static final String BENCH = BuiltInRegistries.ITEM.getKey(Items.CRAFTING_TABLE).toString();

    private PlanFloor(final ServerLevel level) {
        this.level = level;
    }

    /**
     * A machine the network feeds.
     *
     * @param item       the item that shows it
     * @param interfaces the interfaces that feed it
     * @param drivenBy   the Crafting Computer that drives the first of them, or null when none does
     */
    private record Fed(String item, List<Site> interfaces, @Nullable BlockPos drivenBy) {
    }

    private record Site(CraftingInterfacePart part, CraftingFloor.Reach reach, boolean driven) {
    }

    /** The machines of {@code network} as they stand. */
    public static PlanFloor of(final ServerLevel level, final NetworkUuid network) {
        final PlanFloor out = new PlanFloor(level);
        final Set<CraftingFloor.Site> seen = new HashSet<>();
        for (final NetworkSystem.CraftingComputerNode node : NetworkSystem.get(level).craftingComputersOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(node.pos())) instanceof CraftingComputerBlockEntity computer) {
                out.computers.add(computer);
                final CraftingFloor floor = computer.floor();
                if (floor != null) {
                    out.gather(floor, seen);
                }
            }
        }
        return out;
    }

    private void gather(final CraftingFloor floor, final Set<CraftingFloor.Site> seen) {
        for (final CraftingFloor.Site site : floor.interfaces()) {
            final CraftingInterfacePart part = seen.add(site) ? site.part(this.level, CraftingInterfacePart.class)
                    : null;
            final BlockPos machine = part == null ? null : floor.machineFed(site);
            if (machine == null) {
                continue;
            }
            final BlockPos drivenBy = floor.drivenBy(site);
            this.machines.computeIfAbsent(machine, at -> new Fed(this.itemOf(at), new ArrayList<>(), drivenBy))
                    .interfaces().add(new Site(part, floor.reach(site), drivenBy != null));
        }
    }

    /* The item that shows a machine, or its block's own name for one that has no item. */
    private String itemOf(final BlockPos machine) {
        final Block block = this.level.getBlockState(machine).getBlock();
        return (block.asItem() == Items.AIR ? BuiltInRegistries.BLOCK.getKey(block)
                : BuiltInRegistries.ITEM.getKey(block.asItem())).toString();
    }

    /** How many machines of each kind there are, by the item that shows each. */
    public Map<String, Integer> counts() {
        final Map<String, Integer> out = new LinkedHashMap<>();
        if (!this.computers.isEmpty()) {
            out.put(BENCH, this.computers.size());
        }
        this.machines.values().forEach(one -> out.merge(one.item(), 1, Integer::sum));
        return out;
    }

    /**
     * What putting a recipe in the machines that run it comes to.
     *
     * @param found    how many machines that run it there are
     * @param takes    how many of them take it now, or took it
     * @param there    how many hold it already
     * @param full     how many have no room for another recipe
     * @param unrouted how many have no router for one of its inputs, so it would never run there
     * @param drivenBy what the network calls the computer that drives the first of them, or empty
     */
    public record Outcome(int found, int takes, int there, int full, int unrouted, String drivenBy) {
    }

    /**
     * Puts a recipe in every machine that runs it and does not hold it; with {@code really} false, only says what
     * would come of it. No recipe a machine holds is taken out.
     *
     * @param kinds the items that show the machines it runs in
     */
    public Outcome put(final Collection<String> kinds, final NetworkRecipe recipe, final boolean really) {
        if (recipe.bench().isPresent()) {
            return this.bench(recipe, really);
        }
        final Set<String> wanted = new LinkedHashSet<>(kinds);
        int found = 0;
        int takes = 0;
        int there = 0;
        int full = 0;
        int unrouted = 0;
        BlockPos drivenBy = null;
        for (final Fed machine : this.machines.values()) {
            if (!wanted.contains(machine.item())) {
                continue;
            }
            found++;
            drivenBy = drivenBy == null ? machine.drivenBy() : drivenBy;
            if (machine.interfaces().stream().anyMatch(one -> one.part().holds(recipe))) {
                there++;
                continue;
            }
            final Site room = machine.interfaces().stream()
                    .filter(one -> one.part().patterns().size() < one.part().capacity()).findFirst().orElse(null);
            if (room == null) {
                full++;
            } else if (!this.routed(room, recipe)) {
                unrouted++;
            } else if (!really || room.part().place(recipe)) {
                takes++;
            }
        }
        return new Outcome(found, takes, there, full, unrouted, this.nameOf(drivenBy));
    }

    private boolean routed(final Site site, final NetworkRecipe recipe) {
        final ProcessingPattern pattern = recipe.proc().orElse(null);
        return pattern == null || InterfaceRoutes.runs(this.level,
                new CraftingInterfacePart.HeldPattern(recipe, Map.of()), pattern, site.reach());
    }

    /* A bench recipe goes in one computer's card: every computer of the network then has it made there. */
    private Outcome bench(final NetworkRecipe recipe, final boolean really) {
        for (final CraftingComputerBlockEntity computer : this.computers) {
            if (computer.romContains(recipe.bench().orElseThrow())) {
                return new Outcome(this.computers.size(), 0, 1, 0, 0, computer.hostname());
            }
        }
        for (final CraftingComputerBlockEntity computer : this.computers) {
            if (computer.romUsed() < computer.romSize()
                    && (!really || computer.loadPattern(recipe.bench().orElseThrow()))) {
                return new Outcome(this.computers.size(), 1, 0, 0, 0, computer.hostname());
            }
        }
        return new Outcome(this.computers.size(), 0, 0, this.computers.size(), 0, "");
    }

    private String nameOf(@Nullable final BlockPos computer) {
        return computer != null && Loaded.blockEntity(this.level, computer) instanceof CraftingComputerBlockEntity one
                ? one.hostname() : "";
    }
}
