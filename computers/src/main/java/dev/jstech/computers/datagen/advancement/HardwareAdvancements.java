/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.advancement;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.QuantumDevices;
import dev.jstech.computers.advancement.HardwareMilestones;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.block.IComputerCase;
import dev.jstech.computers.block.MainframeBlock;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The machines themselves: putting one together, the eras it can be built in, and the racks, datacenters, clusters
 * and supercomputers they grow into. Only the eras with a build task here count towards Time Traveller; the
 * other eras join it when they get their own build task.
 */
public final class HardwareAdvancements extends JscAdvancementTab {

    public HardwareAdvancements() {
        super("hardware", ResourceLocation.withDefaultNamespace("textures/block/iron_block.png"));
        this.root(ComputingModule.PERSONAL_COMPUTER.item(), "Hardware", "Get your hands on a computer",
                () -> InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(computers())));

        this.task("pc_master_race", "root", ComputingModule.MONITOR.item(), "PC Master Race",
                "Watch a computer pass its power-on self-test", on(JscEvents.POST_PASSED));
        this.task("off_and_on_again", "pc_master_race", Items.LEVER, "Have You Tried Turning It Off and On Again?",
                "Restart a running computer from its power menu", on(JscEvents.POWER_CYCLED));
        this.task("download_more_ram", "pc_master_race", ComputingModule.RAM_DDR3_8192.get(), "Download More RAM",
                "Fill every RAM slot on a motherboard", on(JscEvents.RAM_FILLED));
        this.task("save_icon", "pc_master_race", ComputingModule.FLOPPY_DISK.get(), "The Save Icon",
                "Save a file to a floppy disk", on(JscEvents.FLOPPY_SAVED));
        this.goal("battlestation", "pc_master_race", ComputingModule.MONITOR.item(), "Battlestation",
                "Link four monitors to one computer", on(JscEvents.BATTLESTATION));

        this.task("vintage_build", "pc_master_race", ComputingModule.VINTAGE_PERSONAL_COMPUTER.item(),
                "640K Ought to Be Enough", "Build a working Vintage computer", built(HardwareEra.VINTAGE));
        this.task("legacy_build", "vintage_build", ComputingModule.LEGACY_PERSONAL_COMPUTER.item(),
                "Party Like It's 1999", "Build a working Legacy computer", built(HardwareEra.LEGACY));
        this.task("standard_build", "legacy_build", ComputingModule.PERSONAL_COMPUTER.item(),
                "Moore's Law Isn't Dead", "Build a working Standard computer", built(HardwareEra.STANDARD));
        final Map<String, Supplier<Criterion<?>>> everyEra = new LinkedHashMap<>();
        for (final Era era : new Era[] {HardwareEra.VINTAGE, HardwareEra.LEGACY,
                HardwareEra.TRANSITION, HardwareEra.STANDARD, HardwareEra.ADVANCED}) {
            everyEra.put(HardwareMilestones.eraDetail(era), built(era));
        }
        this.challengeOfAll("time_traveller", "standard_build", Items.CLOCK, "Time Traveller",
                "Build a working computer of every era: Vintage, Legacy, Transition, Standard and Advanced", everyEra);

        this.goal("rack_em_up", "root", ComputingModule.SERVER_RACK.item(), "Rack 'Em Up",
                "Fill every unit of a Server Rack", on(JscEvents.RACK_FILLED));
        this.goal("someone_elses_computer", "rack_em_up", ComputingModule.SERVER_ROUTER.item(),
                "It's Just Someone Else's Computer", "Form a datacenter section behind a Server Router",
                on(JscEvents.DATACENTER_FORMED));
        this.goal("herding_cats", "someone_elses_computer",
                ComputingModule.CLUSTER_MANAGEMENT_COMPUTER.item(), "Herding Cats",
                "Run a whole cluster from a Cluster Management Computer", on(JscEvents.CLUSTER_RUN));
        this.challenge("top500", "herding_cats", ComputingModule.SUPERCOMPUTER_RACK.item(), "TOP500",
                "Bring a supercomputer online: Supercomputer Racks on High Compute Cable",
                on(JscEvents.SUPERCOMPUTER_ONLINE));
        this.challenge("number_one", "top500", ComputingModule.SUPERCOMPUTER_RACK.item(), "Number One",
                "Put a supercomputer at the top of the server's TOP500 list with LINPACK",
                on(JscEvents.TOP500_FIRST));
        this.challenge("absolute_zero_roughly", "rack_em_up", QuantumDevices.CHANDELIER.item(),
                "Absolute Zero, Roughly", "Get a quantum computer cold and calibrated", on(JscEvents.QUANTUM_READY));
        this.goal("all_of_the_above", "absolute_zero_roughly", QuantumDevices.CONTROL_ELECTRONICS.item(),
                "All of the Above", "Have a quantum computer answer one of its network's searches",
                on(JscEvents.QUANTUM_ANSWERED));

        this.task("megahertz_myth", "legacy_build", item("jsc:transition_personal_computer"), "The Megahertz Myth",
                "Build a working Transition computer", built(HardwareEra.TRANSITION));
        this.task("hyperthreaded", "standard_build", item("jsc:advanced_personal_computer"), "Hyperthreaded",
                "Build a working Advanced computer", built(HardwareEra.ADVANCED));
        this.secret("magic_smoke", "pc_master_race", item("jsc:psu_200"), "Magic Smoke", "Burn a power supply",
                on(JscEvents.PSU_FAILED));
        this.secret("cpu_over_temperature", "pc_master_race", Items.FIRE_CHARGE, "CPU Over Temperature",
                "Trip a computer's thermal protection", on(JscEvents.THERMAL_TRIP));
        this.task("uninterruptible", "pc_master_race", item("jsc:standard_ups"), "Uninterruptible",
                "Ride out a power loss on a UPS", on(JscEvents.UPS_CARRIED));
        this.task("a_pea_sized_dot", "pc_master_race", item("jsc:thermal_paste"), "A Pea-Sized Dot",
                "Fit a cooler with thermal paste", on(JscEvents.PASTE_FITTED));
        this.goal("rgb_makes_it_faster", "a_pea_sized_dot", item("jsc:case_fan_advanced"), "RGB Makes It Faster",
                "Fill every fan slot of a case with Advanced case fans", on(JscEvents.ADVANCED_FANS));
        this.goal("n_plus_one", "rack_em_up", item("jsc:psu_3000p"), "N+1",
                "Keep a server running when one unit of its redundant power supply fails",
                on(JscEvents.PSU_UNIT_LOST));
        this.task("it_just_works", "pc_master_race", item("jsc:russet_128k"), "It Just Works",
                "Build a working Quince machine", on(JscEvents.QUINCE_BUILT));
        this.task("hard_copy", "pc_master_race", Items.BOOK, "Hard Copy", "Print a book on the Large Scale Printer",
                on(JscEvents.BOOK_PRINTED));
    }

    private Supplier<Criterion<?>> built(final Era era) {
        return on(JscEvents.ERA_BUILT, HardwareMilestones.eraDetail(era));
    }

    /**
     * Every computer a player can hold: the small ones in every age and case, and the Mainframes and the WAN Gateway
     * Computers of every age.
     */
    private static ItemLike[] computers() {
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof BlockItem held && (held.getBlock() instanceof IComputerCase
                        || held.getBlock() instanceof MainframeBlock || held.getBlock() instanceof WanGatewayBlock))
                .toArray(ItemLike[]::new);
    }
}
