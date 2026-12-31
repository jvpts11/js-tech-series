/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.energy;

import dev.jstech.core.JsCore;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.energy.EnergyPorts;
import dev.jstech.core.guide.GuideFamilies;
import dev.jstech.core.integration.create.CreateIntegration;
import dev.jstech.core.jstechseries.JsTechTab;
import dev.jstech.core.jstechseries.SharedUses;
import dev.jstech.core.registry.CoreItems;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.data.loading.DatagenModLoader;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

/**
 * The Portable JE Interface and the Portable FE Interface, the Core's own blocks beside Create: Create's Portable
 * Storage Interface for energy, so a train charges its batteries at the platform, or brings energy to a base. They are
 * there only with Create installed, as a block of Create's would be, made of its andesite casing; the data generator
 * declares them for every game. A world that had them and is opened without Create loses them, as it loses Create's.
 */
@TextHolder
public final class PortableEnergyInterfaces {

    public static final TextKey BY_ITSELF = TextKey.of("jscore.portable_interface.by_itself",
            "By itself: the one that stands gives to the one that is carried");
    public static final TextKey GIVES = TextKey.of("jscore.portable_interface.gives",
            "Always gives energy to the one it meets");
    public static final TextKey TAKES = TextKey.of("jscore.portable_interface.takes",
            "Always takes energy from the one it meets");
    public static final TextKey ALONE = TextKey.of("jscore.portable_interface.alone",
            "Nothing in front of its face");
    public static final TextKey ANOTHER_KIND = TextKey.of("jscore.portable_interface.another_kind",
            "The one it faces is of another energy or voltage: they do not dock");
    public static final TextKey GIVING = TextKey.of("jscore.portable_interface.giving", "Docked, giving");
    public static final TextKey TAKING = TextKey.of("jscore.portable_interface.taking", "Docked, taking");
    public static final TextKey RESTING = TextKey.of("jscore.portable_interface.resting",
            "Docked, but both are set the same way: nothing passes");
    public static final TextKey PASSING = TextKey.of("jscore.portable_interface.passing", "Passing: %s");
    public static final TextKey FE_A_TICK = TextKey.of("jscore.portable_interface.fe_a_tick", "%s FE/t");

    private static final boolean CREATE = CreateIntegration.isLoaded() || DatagenModLoader.isRunningDataGen();
    private static final String MODELS = "portable_interface/";

    /** The one for J's Energy; null without Create. */
    public static final @Nullable BlockEntry<PortableEnergyInterfaceBlock> JE = !CREATE ? null : block(
            "portable_je_interface", "Portable JE Interface", false);
    /** The one for the game's FE; null without Create. */
    public static final @Nullable BlockEntry<PortableEnergyInterfaceBlock> FE = !CREATE ? null : block(
            "portable_fe_interface", "Portable FE Interface", true);
    public static final @Nullable DeferredHolder<BlockEntityType<?>, BlockEntityType<PortableJeInterfaceBlockEntity>>
            JE_BE = !CREATE ? null : CoreItems.CONTENT.blockEntity("portable_je_interface",
                    PortableJeInterfaceBlockEntity::new, JE);
    public static final @Nullable DeferredHolder<BlockEntityType<?>, BlockEntityType<PortableFeInterfaceBlockEntity>>
            FE_BE = !CREATE ? null : CoreItems.CONTENT.blockEntity("portable_fe_interface",
                    PortableFeInterfaceBlockEntity::new, FE);

    static {
        for (final BlockEntry<PortableEnergyInterfaceBlock> each : all()) {
            SharedUses.declare(JsCore.MODID, each::get);
        }
        // Their page of the manual lists none without Create.
        GuideFamilies.register(JsCore.MODID + ":portable_energy_interfaces",
                () -> all().stream().map(each -> each.getId().toString()).toList());
    }

    private PortableEnergyInterfaces() {
    }

    /** Declares the interfaces, from the Core's constructor, while the Core's content is declared. */
    public static void declare() {
        // Loading the class declares them.
    }

    /** Hands the mod's bus what this answers, once, from the Core's constructor. */
    public static void listen(final IEventBus modBus) {
        if (CREATE) {
            modBus.addListener(RegisterCapabilitiesEvent.class, PortableEnergyInterfaces::onRegisterCapabilities);
        }
    }

    /** The two of them; none without Create. */
    public static List<BlockEntry<PortableEnergyInterfaceBlock>> all() {
        return Stream.of(JE, FE).filter(Objects::nonNull).toList();
    }

    /** What an interface set that way says of itself. */
    public static TextKey said(final EnergyWay way) {
        return switch (way) {
            case BY_ITSELF -> BY_ITSELF;
            case GIVES -> GIVES;
            case TAKES -> TAKES;
        };
    }

    /** The class's short name, as its art and its models are named. */
    public static String shortName(final VoltageClass voltage) {
        return switch (voltage) {
            case LOW -> "lv";
            case MEDIUM -> "mv";
            case HIGH -> "hv";
            case EXTRA_HIGH -> "ehv";
            case ULTRA_HIGH -> "uhv";
        };
    }

    static TextKey said(final EnergyWay.Role role) {
        return switch (role) {
            case RESTS -> RESTING;
            case GIVES -> GIVING;
            case TAKES -> TAKING;
        };
    }

    static BlockEntityType<PortableJeInterfaceBlockEntity> jeEntity() {
        return Objects.requireNonNull(JE_BE, "there is no Portable JE Interface without Create").get();
    }

    static BlockEntityType<PortableFeInterfaceBlockEntity> feEntity() {
        return Objects.requireNonNull(FE_BE, "there is no Portable FE Interface without Create").get();
    }

    private static void onRegisterCapabilities(final RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(EnergyPorts.PORT, jeEntity(), PortableJeInterfaceBlockEntity::port);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, jeEntity(), PortableJeInterfaceBlockEntity::fe);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, feEntity(), PortableFeInterfaceBlockEntity::fe);
    }

    private static BlockEntry<PortableEnergyInterfaceBlock> block(final String id, final String english,
                                                                  final boolean fe) {
        return CoreItems.CONTENT.block(id, properties -> new PortableEnergyInterfaceBlock(properties, fe))
                .named(english)
                .properties(properties -> properties.mapColor(MapColor.STONE).strength(1.5F).sound(SoundType.WOOD))
                .look(IBlockLook.byState(state -> model(state, fe)))
                .item().itemLook(IItemLook.parent("block/" + MODELS + (fe ? "fe_north" : "je_lv_north")))
                .tag(BlockTags.MINEABLE_WITH_PICKAXE).tab(JsTechTab.BLOCKS_AND_TOOLS)
                .withMod(CreateIntegration.MOD_ID).register();
    }

    /* Its model by the way it faces and, for J's Energy, the colour of its line's class on its back. */
    private static IBlockModel model(final BlockState state, final boolean fe) {
        final String way = state.getValue(BlockStateProperties.FACING).getSerializedName();
        final VoltageClass voltage = VoltageClass.ofRank(state.getValue(EnergyConverterBlock.VOLTAGE))
                .orElse(VoltageClass.LOW);
        return new IBlockModel.Handmade(MODELS + (fe ? "fe_" : "je_" + shortName(voltage) + "_") + way);
    }
}
