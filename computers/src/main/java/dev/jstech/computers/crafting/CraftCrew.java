/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.core.util.Loaded;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Crafting Computers one craft works on (computers/docs/design/autocrafting.md). Without a supercomputer it is one
 * of those that hold the recipe, the fastest one free, claimed for the craft alone while it works at its bench. With
 * one it is every Crafting Computer of the network that is on, the recipe in one of them enough, as many as the
 * supercomputer has slots free: they share the craft out among them, and hold a slot each while they do.
 */
final class CraftCrew {

    private final List<CraftingComputerBlockEntity> computers = new ArrayList<>();
    private final ServerLevel level;
    private final UUID operationId;
    private final List<BlockPos> candidates;
    private final List<BlockPos> supercomputers;
    private final CraftRouting routing;
    /*
     * A pattern that travels with the request instead of living in a card's memory: a pipeline's bench stage carries
     * its own, so any computer that is on may work at it.
     */
    @Nullable
    private final CraftingPattern embedded;
    /* The supercomputer whose slots it holds, and how many; null while it holds none. */
    @Nullable
    private HbwInterfaceBlockEntity orchestrator;
    private int slotsHeld;
    /* Whether it claimed its one computer for itself, with no supercomputer to share it out. */
    private boolean claimedAlone;
    /*
     * Whether what it held is let go while only its machines work: it keeps its computers in mind, and claims again
     * once there is work for them.
     */
    private boolean parked;

    CraftCrew(final ServerLevel level, final UUID operationId, final List<BlockPos> candidates,
              final List<BlockPos> supercomputers, final CraftRouting routing,
              @Nullable final CraftingPattern embedded) {
        this.level = level;
        this.operationId = operationId;
        this.candidates = List.copyOf(candidates);
        this.supercomputers = List.copyOf(supercomputers);
        this.routing = routing;
        this.embedded = embedded;
    }

    /**
     * Gets it computers to work on, {@code root} the bench recipe of what the craft makes, or null when a machine
     * makes it; whether it got any. It waits in line otherwise, for a computer to be free or a slot of the
     * supercomputer's.
     */
    boolean claim(@Nullable final CraftingPattern root) {
        final List<CraftingComputerBlockEntity> able = able(root);
        if (able.isEmpty()) {
            return false;
        }
        final HbwInterfaceBlockEntity supercomputer = supercomputer();
        if (supercomputer != null) {
            final List<CraftingComputerBlockEntity> all = able(null);
            final int granted = supercomputer.acquireCraftSlots(operationId, routing.capped(all.size()));
            if (granted <= 0) {
                return false;
            }
            orchestrator = supercomputer;
            slotsHeld = granted;
            claimedAlone = false;
            set(all.subList(0, Math.min(granted, all.size())));
            return true;
        }
        for (final CraftingComputerBlockEntity computer : able) {
            if (computer.tryClaimCraft(operationId)) {
                orchestrator = null;
                claimedAlone = true;
                set(List.of(computer));
                return true;
            }
        }
        return false;
    }

    /** Lets go of the computer it claimed, or its slots, while there is nothing for its computers to do. */
    void park() {
        if (!parked) {
            release();
            parked = true;
        }
    }

    boolean parked() {
        return parked;
    }

    /** Lets go of all it holds: at the end of the craft, or while it is parked. */
    void release() {
        if (claimedAlone) {
            computers.forEach(computer -> computer.releaseCraft(operationId));
        } else if (orchestrator != null) {
            follow();
            orchestrator.releaseCraftSlot(operationId);
            orchestrator = null;
        }
    }

    /**
     * Follows the supercomputer it holds its slots on as it stands now: once its chunk was unloaded and loaded again
     * its interface is another object, which counts nobody's slots, so it is told of these and is the one let go of
     * at the end. Out of reach meanwhile, nothing is told until it is back.
     */
    void follow() {
        if (orchestrator != null && orchestrator.isRemoved()
                && Loaded.blockEntity(level, orchestrator.getBlockPos()) instanceof HbwInterfaceBlockEntity back) {
            back.holdAgain(operationId, slotsHeld);
            orchestrator = back;
        }
    }

    /** Its computers that are still there and can work. */
    List<CraftingComputerBlockEntity> alive() {
        final List<CraftingComputerBlockEntity> alive = new ArrayList<>(computers.size());
        for (final CraftingComputerBlockEntity computer : computers) {
            if (!computer.isRemoved() && computer.canCraft()) {
                alive.add(computer);
            }
        }
        return alive;
    }

    /**
     * The computers that lend a machine step of the craft their work beside the one that drives its machine: all of
     * them while a supercomputer shares the craft out, none otherwise.
     */
    List<CraftingComputerBlockEntity> helpers() {
        return sharedOut() ? alive() : List.of();
    }

    /** Whether a supercomputer shares the craft out among its computers right now. */
    boolean sharedOut() {
        return orchestrator != null && !parked;
    }

    /** Whether the network has a supercomputer ready to share the craft out, whether or not it does right now. */
    boolean sharesOut() {
        return supercomputer() != null;
    }

    /** How many of the craft's machine steps may run at once: the threads of its computers' cards, together. */
    int threads() {
        int threads = 0;
        for (final CraftingComputerBlockEntity computer : alive()) {
            threads += computer.craftingThreads();
        }
        return threads;
    }

    /** How many computers it last worked on. */
    int size() {
        return computers.size();
    }

    /** Whether the craft may run on the supercomputer whose interface sits at {@code hub}. */
    boolean mayUse(final BlockPos hub) {
        return supercomputers.contains(hub);
    }

    /** Where its first computer stands, or null when it never had one. */
    @Nullable
    BlockPos leadAt() {
        return computers.isEmpty() ? null : computers.getFirst().getBlockPos();
    }

    /** Its first computer's name, and how many others share the craft with it, as the logs show them. */
    String label() {
        if (computers.isEmpty()) {
            return "CC";
        }
        final String base = nameOf(computers.getFirst());
        return computers.size() > 1 ? base + " +" + (computers.size() - 1) : base;
    }

    /** What {@code computer} is called where the craft's work is listed. */
    static String nameOf(final CraftingComputerBlockEntity computer) {
        return computer.customName().isEmpty() ? "CC" : computer.customName();
    }

    private void set(final List<CraftingComputerBlockEntity> chosen) {
        final List<CraftingComputerBlockEntity> next = List.copyOf(chosen);
        computers.clear();
        computers.addAll(next);
        parked = false;
    }

    /**
     * The supercomputer it asks for slots: the ready one with the most free. Each has a line of its own, so a craft
     * never waits on a full one while another has room; when none has, the first is asked, and the craft waits.
     */
    @Nullable
    private HbwInterfaceBlockEntity supercomputer() {
        final List<HbwInterfaceBlockEntity> ready = new ArrayList<>();
        for (final BlockPos pos : supercomputers) {
            if (Loaded.blockEntity(level, pos) instanceof HbwInterfaceBlockEntity one && one.clusterOnline()) {
                ready.add(one);
            }
        }
        return NetworkCraftOperation.chooseLeastLoaded(ready);
    }

    /* The computers that can work and hold {@code root}, or whatever they hold when it is null, fastest first. */
    private List<CraftingComputerBlockEntity> able(@Nullable final CraftingPattern root) {
        final List<CraftingComputerBlockEntity> able = new ArrayList<>();
        for (final BlockPos pos : candidates) {
            if (Loaded.blockEntity(level, pos) instanceof CraftingComputerBlockEntity computer && computer.canCraft()
                    && (root == null || root.equals(embedded) || computer.romContains(root))) {
                able.add(computer);
            }
        }
        able.sort((a, b) -> Double.compare(b.craftingRate(), a.craftingRate()));
        return able;
    }
}
