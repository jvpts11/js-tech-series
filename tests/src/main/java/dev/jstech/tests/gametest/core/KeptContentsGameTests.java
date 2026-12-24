/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.blockentity.BlockEntityFields;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.energy.CoreEnergy;
import dev.jstech.core.grid.LineSurvey;
import dev.jstech.core.jstechseries.energy.BatteryBankBlockEntity;
import dev.jstech.core.jstechseries.energy.SharedEnergy;
import dev.jstech.core.jstechseries.probe.ProbeReading;
import dev.jstech.core.jstechseries.probe.SignalReading;
import dev.jstech.core.multiblock.plan.PlanAssembler;
import dev.jstech.core.signal.Band;
import dev.jstech.core.util.BlockDrops;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * What a block holds is never lost to a rule, a stack too large, a slot taken away or a mod taken out of the game: its
 * contents fall whatever the rule on blocks' own drops says, in stacks the world can save; items with no place are kept
 * aside in the save; a plan's machine keeps every kind it knows, and those it does not for later; a battery keeps its
 * charge in its item. And a probe that cannot list all it read still says how much there is.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class KeptContentsGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos PLACE = new BlockPos(3, 2, 3);
    private static final String THINGS = "Things";
    /* An item of a mod that is not in the game. */
    private static final String GONE = "jstests_gone:thing";
    private static final int STACK = 64;
    private static final long CHARGE = 12_345_678L;

    private KeptContentsGameTests() {
    }

    @GameTest(template = ARENA)
    public static void spill_letsTheContentsFallWithBlockDropsOff(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final ItemStackHandler held = new ItemStackHandler(2);
        held.setStackInSlot(0, new ItemStack(Items.DIAMOND, 5));
        held.setStackInSlot(1, new ItemStack(Items.STICK, 3));
        final GameRules.BooleanValue rule = level.getGameRules().getRule(GameRules.RULE_DOBLOCKDROPS);
        final boolean before = rule.get();
        try {
            rule.set(false, level.getServer());
            BlockDrops.spill(level, helper.absolutePos(PLACE), held);
        } finally {
            rule.set(before, level.getServer());
        }
        final List<ItemStack> fallen = fallen(helper);
        helper.assertTrue(count(fallen, Items.DIAMOND) == 5 && count(fallen, Items.STICK) == 3,
                "the rule withholds the block, never what it held: " + fallen);
        helper.assertTrue(held.getStackInSlot(0).isEmpty() && held.getStackInSlot(1).isEmpty(), "and it holds nothing");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void spill_letsAGrownStackFallInStacksTheWorldSaves(final GameTestHelper helper) {
        final ItemStackHandler held = new ItemStackHandler(1);
        held.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 3 * STACK + 8));
        BlockDrops.spill(helper.getLevel(), helper.absolutePos(PLACE), held);
        final List<ItemStack> fallen = fallen(helper);
        helper.assertTrue(count(fallen, Items.COBBLESTONE) == 3 * STACK + 8, "all of it falls: " + fallen);
        helper.assertTrue(fallen.stream().allMatch(stack -> stack.getCount() <= STACK),
                "none in a stack the world cannot save: " + fallen);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void items_withNoPlaceAreKeptInTheSaveAndFallWithTheBlock(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final HolderLookup.Provider registries = level.registryAccess();
        helper.setBlock(PLACE, Blocks.CHEST);
        final BlockEntity owner = level.getBlockEntity(helper.absolutePos(PLACE));
        final BlockEntityFields three = BlockEntityFields.of(owner);
        final FieldItemHandler first = three.items(THINGS, 3).save();
        first.setStackInSlot(0, new ItemStack(Items.STICK, 5));
        first.setStackInSlot(2, new ItemStack(Items.DIAMOND, 7));
        final CompoundTag saved = new CompoundTag();
        three.save(saved, registries);
        final CompoundTag gone = new CompoundTag();
        gone.putInt("Slot", 1);
        gone.putString("id", GONE);
        gone.putInt("count", 4);
        saved.getCompound(THINGS).getList("Items", Tag.TAG_COMPOUND).add(gone);

        // The machine has two slots now, and the mod of the item in the second is out of the game.
        final BlockEntityFields two = BlockEntityFields.of(owner);
        final FieldItemHandler fewer = two.items(THINGS, 2).save().dropsWhenBroken();
        two.load(saved, registries);
        helper.assertTrue(fewer.getStackInSlot(0).getCount() == 5 && fewer.getStackInSlot(1).isEmpty(),
                "what has a slot is back in it");
        final CompoundTag again = new CompoundTag();
        two.save(again, registries);

        // It has three again: the diamonds are back in the last, and what no mod knows is still in the save.
        final BlockEntityFields grown = BlockEntityFields.of(owner);
        final FieldItemHandler back = grown.items(THINGS, 3).save().toClient();
        grown.load(again, registries);
        helper.assertTrue(back.getStackInSlot(2).is(Items.DIAMOND) && back.getStackInSlot(2).getCount() == 7,
                "a slot given back finds its items: " + back.getStackInSlot(2));
        final CompoundTag last = new CompoundTag();
        grown.save(last, registries);
        final ListTag aside = last.getCompound(THINGS).getList("Aside", Tag.TAG_COMPOUND);
        helper.assertTrue(aside.size() == 1 && aside.getCompound(0).getString("id").equals(GONE)
                && aside.getCompound(0).getInt("count") == 4, "an item of a mod taken out waits for it: " + aside);
        helper.assertFalse(grown.writeClient(registries).getCompound(THINGS).contains("Aside"),
                "the players' games are not told of it");

        two.broken(level, helper.absolutePos(PLACE));
        final List<ItemStack> fallen = fallen(helper);
        helper.assertTrue(count(fallen, Items.STICK) == 5 && count(fallen, Items.DIAMOND) == 7,
                "broken with two slots, it lets the third's items fall too: " + fallen);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void assembler_keepsEveryKindItKnowsAndTheOthersForLater(final GameTestHelper helper) {
        final HolderLookup.Provider registries = helper.getLevel().registryAccess();
        final CompoundTag kinds = new CompoundTag();
        kinds.putInt("minecraft:iron_block", 3);
        kinds.putInt("minecraft:gold_block", 2);
        kinds.putInt(GONE, 9);
        final CompoundTag saved = new CompoundTag();
        saved.put(PlanAssembler.KEY, kinds);
        final PlanAssembler assembler = new PlanAssembler(helper.absolutePos(PLACE), () -> { });
        assembler.load(saved, registries);
        helper.assertTrue(assembler.held(Items.IRON_BLOCK) == 3 && assembler.held(Items.GOLD_BLOCK) == 2
                && assembler.held().size() == 2, "it holds the kinds it knows: " + assembler.held());
        final CompoundTag again = new CompoundTag();
        assembler.save(again, registries);
        helper.assertTrue(again.getCompound(PlanAssembler.KEY).equals(kinds),
                "and saves all of them again: " + again);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void battery_keepsItsChargeInItsItem(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos other = PLACE.east(2);
        helper.setBlock(PLACE, SharedEnergy.BATTERY.get());
        helper.setBlock(other, SharedEnergy.BATTERY.get());
        final BatteryBankBlockEntity full = helper.getBlockEntity(PLACE);
        final BatteryBankBlockEntity placed = helper.getBlockEntity(other);
        final BlockPos at = helper.absolutePos(PLACE);
        final List<ItemStack> empty = Block.getDrops(level.getBlockState(at), level, at, full);
        helper.assertTrue(empty.size() == 1 && !empty.getFirst().has(CoreEnergy.ENERGY.get()),
                "an empty one is as one never placed, so they stack: " + empty);
        full.store().setStored(CHARGE);
        final List<ItemStack> drops = Block.getDrops(level.getBlockState(at), level, at, full);
        helper.assertTrue(drops.size() == 1 && drops.getFirst().getOrDefault(CoreEnergy.ENERGY.get(), 0L) == CHARGE,
                "broken, its item holds its charge: " + drops);
        placed.applyComponentsFromItemStack(drops.getFirst());
        helper.assertTrue(placed.store().stored() == CHARGE, "and placed again it holds it: "
                + placed.store().stored());
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void probes_tellHowMuchThereIsPastWhatTheyList(final GameTestHelper helper) {
        final List<ProbeReading.Group> groups = new ArrayList<>();
        final int kinds = ProbeReading.MOST_GROUPS + 50;
        for (int kind = 0; kind < kinds; kind++) {
            groups.add(new ProbeReading.Group(kind % 2 == 0 ? LineSurvey.Role.SOURCE : LineSurvey.Role.CONSUMER,
                    ResourceLocation.fromNamespaceAndPath(JsTests.MODID, "kind_" + kind), 2, 10L, List.of()));
        }
        final ProbeReading line = new ProbeReading(true, ProbeReading.Unit.FLUID, Optional.empty(), "",
                ResourceLocation.fromNamespaceAndPath(JsTests.MODID, "cable"), 1, 0L, 0L, 0L, Optional.empty(),
                List.of(), groups);
        helper.assertTrue(line.groups().size() <= ProbeReading.MOST_GROUPS, "it lists what it has room for");
        helper.assertTrue(line.count(LineSurvey.Role.SOURCE) == kinds && line.count(LineSurvey.Role.CONSUMER) == kinds
                && line.total(LineSurvey.Role.SOURCE) == kinds * 5L, "and counts every block: "
                + line.count(LineSurvey.Role.SOURCE) + ", " + line.total(LineSurvey.Role.SOURCE));

        final List<SignalReading.Row> rows = new ArrayList<>();
        for (int number = 0; number < SignalReading.MOST_ROWS; number++) {
            rows.add(row(Band.PAIR, number));
        }
        rows.add(row(Band.PRIVATE, 1));
        rows.add(row(Band.TEAM, 2));
        final SignalReading heard = new SignalReading(false, 0L, 0, 0, rows, rows.size());
        helper.assertTrue(heard.rows().size() == SignalReading.MOST_ROWS && heard.heardHere() == rows.size(),
                "a signal probe says how many it hears, those it has no room for too");
        helper.assertTrue(heard.rows().stream().anyMatch(row -> row.band() == Band.PRIVATE)
                && heard.rows().stream().anyMatch(row -> row.band() == Band.TEAM),
                "and leaves out pairs before a private frequency or a team's");
        helper.succeed();
    }

    /* A frequency heard at full strength. */
    private static SignalReading.Row row(final Band band, final int number) {
        return new SignalReading.Row(band, number, "", 0L, "", 1.0, false, 4, 1, false);
    }

    /* What lies on the ground by the test's place, picked up. */
    private static List<ItemStack> fallen(final GameTestHelper helper) {
        final List<ItemStack> fallen = new ArrayList<>();
        for (final ItemEntity entity : helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(PLACE)).inflate(1.5))) {
            fallen.add(entity.getItem().copy());
            entity.discard();
        }
        return fallen;
    }

    private static int count(final List<ItemStack> stacks, final Item item) {
        return stacks.stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }
}
