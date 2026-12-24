/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Industrial.
 */
package dev.jstech.industrial.integration.computers;

import dev.jstech.computers.api.ComputersRegisterEvent;
import dev.jstech.computers.api.machine.OwnComputer;
import dev.jstech.computers.api.machine.OwnComputers;
import dev.jstech.computers.block.CaseStyle;
import dev.jstech.computers.os.HostScope;
import dev.jstech.core.content.BlockBuilder;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.jstechseries.operation.RegisterOperationTypesEvent;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.industrial.IndustrialModule;
import dev.jstech.industrial.JsIndustrial;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Industrial Controller Computers, one in each case J's Computers ships: the Vintage, the Legacy and the
 * Transition in their one case each, the Standard and the Advanced in the Neutral, High Performance and Aesthetic
 * cases. A new machine, the Industrial Controller: a computer like a Personal Computer of its era (a system, programs,
 * the data network, a screen) whose Fieldbus Cards read the machines on its industrial control cables and command
 * them, which is its {@link ControllerBehaviour}. Its case is drawn from this mod's own models: the panel under the
 * front with its RUN, BUS and FAULT lamps, the LOCAL/REMOTE key and the terminal strip. Like all of J's Computers'
 * hardware today they have no recipe.
 *
 * <p>All of it is made with J's Computers' public API alone, as any add-on's computer is.
 */
@TextHolder
public final class IndustrialControllers {

    /** The machine, as a sentence names it. */
    public static final TextKey AN_INDUSTRIAL_CONTROLLER = TextKey.of("jsindustrial.machine.industrial_controller",
            "an Industrial Controller Computer");
    /** What the package manager says of a program made for it asked onto another machine. */
    public static final TextKey INDUSTRIAL_CONTROLLER_ONLY = TextKey.of(
            "jsindustrial.machine.industrial_controller_only", "%s only installs on an Industrial Controller Computer");
    /** The machine every Industrial Controller Computer is, and that only the Fieldbus Cards are made for. */
    public static final HostScope MACHINE = new HostScope("jsindustrial:industrial_controller",
            AN_INDUSTRIAL_CONTROLLER, INDUSTRIAL_CONTROLLER_ONLY);
    /* The block entity every controller was saved with up to 0.6.9a. */
    private static final String OLD_ENTITY = "industrial_controller_computer";
    /* The one every small computer another mod brings to J's Computers is saved with. */
    private static final ResourceLocation SHARED_ENTITY = ResourceLocation.fromNamespaceAndPath("jsc",
            "small_computer");
    /* Its cases, in this mod's own files, one for each case J's Computers ships. */
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(JsIndustrial.MODID,
            "industrial_controller_computer");

    public static final BlockEntry<? extends Block> INDUSTRIAL_CONTROLLER_COMPUTER = controller(
            "industrial_controller_computer", HardwareEra.STANDARD, CaseStyle.NEUTRAL)
            .named("Industrial Controller Computer").register();
    public static final BlockEntry<? extends Block> HIGH_PERFORMANCE_INDUSTRIAL_CONTROLLER_COMPUTER =
            controller("high_performance_industrial_controller_computer", HardwareEra.STANDARD,
                    CaseStyle.HIGH_PERFORMANCE).named("High Performance Industrial Controller Computer").register();
    public static final BlockEntry<? extends Block> AESTHETIC_INDUSTRIAL_CONTROLLER_COMPUTER = controller(
            "aesthetic_industrial_controller_computer", HardwareEra.STANDARD, CaseStyle.AESTHETIC)
            .named("Aesthetic Industrial Controller Computer").register();
    public static final BlockEntry<? extends Block> VINTAGE_INDUSTRIAL_CONTROLLER_COMPUTER = controller(
            "vintage_industrial_controller_computer", HardwareEra.VINTAGE, CaseStyle.SOLE)
            .named("Vintage Industrial Controller Computer").register();
    public static final BlockEntry<? extends Block> LEGACY_INDUSTRIAL_CONTROLLER_COMPUTER = controller(
            "legacy_industrial_controller_computer", HardwareEra.LEGACY, CaseStyle.SOLE)
            .named("Legacy Industrial Controller Computer").register();
    public static final BlockEntry<? extends Block> TRANSITION_INDUSTRIAL_CONTROLLER_COMPUTER = controller(
            "transition_industrial_controller_computer", HardwareEra.TRANSITION, CaseStyle.SOLE)
            .named("Transition Industrial Controller Computer").register();
    public static final BlockEntry<? extends Block> ADVANCED_INDUSTRIAL_CONTROLLER_COMPUTER = controller(
            "advanced_industrial_controller_computer", HardwareEra.ADVANCED, CaseStyle.NEUTRAL)
            .named("Advanced Industrial Controller Computer").register();
    public static final BlockEntry<? extends Block> ADVANCED_HIGH_PERFORMANCE_INDUSTRIAL_CONTROLLER_COMPUTER =
            controller("advanced_high_performance_industrial_controller_computer", HardwareEra.ADVANCED,
                    CaseStyle.HIGH_PERFORMANCE).named("Advanced High Performance Industrial Controller Computer")
            .register();
    public static final BlockEntry<? extends Block> ADVANCED_AESTHETIC_INDUSTRIAL_CONTROLLER_COMPUTER =
            controller("advanced_aesthetic_industrial_controller_computer", HardwareEra.ADVANCED,
                    CaseStyle.AESTHETIC).named("Advanced Aesthetic Industrial Controller Computer").register();
    /** Every Industrial Controller Computer, the oldest first. */
    public static final List<BlockEntry<? extends Block>> ALL = List.of(
            VINTAGE_INDUSTRIAL_CONTROLLER_COMPUTER, LEGACY_INDUSTRIAL_CONTROLLER_COMPUTER,
            TRANSITION_INDUSTRIAL_CONTROLLER_COMPUTER, INDUSTRIAL_CONTROLLER_COMPUTER,
            HIGH_PERFORMANCE_INDUSTRIAL_CONTROLLER_COMPUTER, AESTHETIC_INDUSTRIAL_CONTROLLER_COMPUTER,
            ADVANCED_INDUSTRIAL_CONTROLLER_COMPUTER, ADVANCED_HIGH_PERFORMANCE_INDUSTRIAL_CONTROLLER_COMPUTER,
            ADVANCED_AESTHETIC_INDUSTRIAL_CONTROLLER_COMPUTER);

    private IndustrialControllers() {
    }

    /**
     * Declares the computers, their cards and their cable, and listens for J's Computers' register event to make
     * them what they are; through the guard, once J's Computers is found installed.
     */
    static void declare(final IEventBus modEventBus) {
        FieldbusCards.declare();
        IndustrialControlCable.declare();
        ControllerTables.declare();
        keepOldEntities(modEventBus);
        modEventBus.addListener(ComputersRegisterEvent.class, IndustrialControllers::register);
        modEventBus.addListener(RegisterOperationTypesEvent.class, ControllerOperations::register);
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, MachineMonitorPayloads::register);
    }

    /* The machine, the cards and each computer, on J's Computers' register event. */
    private static void register(final ComputersRegisterEvent event) {
        event.machine(MACHINE);
        FieldbusCards.register(event);
        MachineMonitor.register(event);
        for (final BlockEntry<? extends Block> controller : ALL) {
            event.ownComputer(controller.get());
        }
    }

    /*
     * Up to 0.6.9a the controllers had a block entity of their own, and every one placed in a world is saved under its
     * name. They share J's Computers' now, which reads the same tags: by the old name the new one is found, or each
     * would load empty, its parts, disks and system gone.
     */
    private static void keepOldEntities(final IEventBus modEventBus) {
        final DeferredRegister<BlockEntityType<?>> former = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,
                JsIndustrial.MODID);
        former.addAlias(ResourceLocation.fromNamespaceAndPath(JsIndustrial.MODID, OLD_ENTITY), SHARED_ENTITY);
        former.register(modEventBus);
    }

    /* A controller of {@code era} in the case of {@code style}. */
    private static BlockBuilder<? extends Block> controller(final String id, final Era era, final CaseStyle style) {
        return OwnComputers.block(IndustrialModule.CONTENT, id,
                        new OwnComputer(era, style, MACHINE, MODEL, ControllerBehaviour::new))
                .tab(IndustrialModule.CONTROLLERS);
    }
}
