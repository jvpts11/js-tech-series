/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.abandoned;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.jstechseries.tier.Era;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The programs other mods bring, in the chests of the abandoned buildings (computers/docs/design/survival.md). A
 * chest's own table was written before any other mod was known, so it holds this mod's programs alone: each boxed
 * program a chest draws may be one of another mod's instead, by as good a chance as any program of that building and
 * era has. That is also what the recipe viewers say of where a program is found, whoever wrote it.
 */
public final class BroughtSoftwareLoot extends LootModifier {

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> MODIFIERS = DeferredRegister.create(
            NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, JsComputers.MODID);
    public static final MapCodec<BroughtSoftwareLoot> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).apply(instance, BroughtSoftwareLoot::new));
    private static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<BroughtSoftwareLoot>> TYPE =
            MODIFIERS.register("brought_software", () -> CODEC);

    /* The tables of the buildings' chests, each with whose it is. */
    private static final Map<ResourceLocation, Chest> CHESTS = chests();

    public BroughtSoftwareLoot(final LootItemCondition[] conditions) {
        super(conditions);
    }

    /** Registers the modifier's kind on the mod bus. */
    public static void register(final IEventBus modBus) {
        MODIFIERS.register(modBus);
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return TYPE.get();
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(final ObjectArrayList<ItemStack> drawn, final LootContext context) {
        final Chest chest = CHESTS.get(context.getQueriedLootTableId());
        if (chest == null) {
            return drawn;
        }
        final List<ProgramSpec> all = AbandonedSoftware.programs(chest.building(), chest.era());
        final List<ProgramSpec> brought = all.stream().filter(BroughtSoftwareLoot::isBrought).toList();
        if (brought.isEmpty()) {
            return drawn;
        }
        for (int i = 0; i < drawn.size(); i++) {
            if (isOwnProgram(drawn.get(i)) && context.getRandom().nextInt(all.size()) < brought.size()) {
                drawn.set(i, AbandonedSoftware.boxed(brought.get(context.getRandom().nextInt(brought.size()))));
            }
        }
        if (brought.size() == all.size()) {
            // Nothing of this mod's was written for the building in that era, so its chests drew no program at all.
            drawn.add(AbandonedSoftware.boxed(brought.get(context.getRandom().nextInt(brought.size()))));
        }
        return drawn;
    }

    private static boolean isBrought(final ProgramSpec program) {
        return !program.id().getNamespace().equals(JsComputers.MODID);
    }

    /* Whether it is the box of one of this mod's programs, as the chest's table draws them. */
    private static boolean isOwnProgram(final ItemStack drawn) {
        final ResourceLocation holds = drawn.get(ComputingComponents.MEDIA_PAYLOAD.get());
        final ProgramSpec program = holds == null ? null : OsRegistry.getProgram(holds);
        return program != null && !isBrought(program);
    }

    private static Map<ResourceLocation, Chest> chests() {
        final Map<ResourceLocation, Chest> out = new HashMap<>();
        for (final AbandonedBuilding building : AbandonedBuilding.values()) {
            for (final Era era : building.eras()) {
                out.put(AbandonedLoot.table(building, era), new Chest(building, era));
                out.put(AbandonedLoot.main(building, era), new Chest(building, era));
            }
        }
        return Map.copyOf(out);
    }

    /* Whose chests a table fills. */
    private record Chest(AbandonedBuilding building, Era era) {
    }
}
