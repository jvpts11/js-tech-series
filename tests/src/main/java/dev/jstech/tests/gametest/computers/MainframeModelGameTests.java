/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Mainframe is drawn as one cabinet from its origin, with a bone per installed part, so the
 * block entity has to report what is seated, what condition the machine is in and whether the service
 * panel is off. None of that is in the client's copy of a computer by default: it travels in the block
 * update, which is what these tests pin down.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MainframeModelGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;

    private MainframeModelGameTests() {
    }

    private static MainframeBlockEntity place(final GameTestHelper helper, final BlockPos pos, final Block block) {
        helper.setBlock(pos, block);
        if (!(helper.getBlockEntity(pos) instanceof MainframeBlockEntity mainframe)) {
            throw new IllegalStateException("no mainframe at " + pos);
        }
        return mainframe;
    }

    /* The id of the item in hardware slot {@code slot}. */
    private static String idIn(final MainframeBlockEntity mainframe, final int slot) {
        return BuiltInRegistries.ITEM.getKey(mainframe.getHardware().getStackInSlot(slot).getItem()).toString();
    }

    /** Board, one processor, one memory stick, one graphics card, the power supply and a disk. */
    private static void fitMinimalBuild(final MainframeBlockEntity mainframe) {
        final ItemStackHandler hardware = mainframe.getHardware();
        hardware.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
        hardware.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START,
                new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
        hardware.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START,
                new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        hardware.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START,
                new ItemStack(ComputingModule.GPU_HD_7970.get()));
        hardware.setStackInSlot(MainframeBlockEntity.PSU_SLOT,
                new ItemStack(ComputingModule.PSU_650G.get()));
        hardware.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
    }

    @GameTest(template = ARENA)
    public static void mainframeModel_everyInstalledPartIsReportedToTheRenderer(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = place(helper, new BlockPos(2, 2, 2), ComputingModule.MAINFRAME.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertFalse(mainframe.hardwareInstalled(MainframeBlockEntity.CPU_SLOTS_START),
                            "an untouched cabinet shows no processor");
                    fitMinimalBuild(mainframe);
                    helper.assertTrue(mainframe.hardwareInstalled(MainframeBlockEntity.CPU_SLOTS_START),
                            "the first processor socket reports the part seated in it");
                    helper.assertFalse(mainframe.hardwareInstalled(MainframeBlockEntity.CPU_SLOTS_START + 1),
                            "an empty socket beside it stays empty");
                    helper.assertTrue(mainframe.hardwareInstalled(MainframeBlockEntity.RAM_SLOTS_START)
                                    && mainframe.hardwareInstalled(MainframeBlockEntity.GPU_SLOTS_START)
                                    && mainframe.hardwareInstalled(MainframeBlockEntity.PSU_SLOT)
                                    && mainframe.hardwareInstalled(MainframeBlockEntity.DISK_SLOTS_START),
                            "memory, graphics, the power supply and the disk each report their own slot");
                    helper.assertFalse(mainframe.diskCarriesSystem(0),
                            "a blank disk lights no system lamp");
                    helper.assertFalse(mainframe.hardwareInstalled(MainframeBlockEntity.TOTAL_SLOTS),
                            "a slot index past the hardware is never reported as filled");
                    helper.assertTrue(mainframe.getHardware().getSlots() == MainframeBlockEntity.TOTAL_SLOTS
                                    && mainframe.bridgeSlot() == MainframeBlockEntity.BRIDGE_SLOT,
                            "the cabinet's slots are as many as it says, its bridge's the last; got "
                                    + mainframe.getHardware().getSlots() + " slots, the bridge's "
                                    + mainframe.bridgeSlot());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void mainframeModel_blockUpdateCarriesTheCabinetsLook(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = place(helper, new BlockPos(2, 2, 2), ComputingModule.MAINFRAME.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    fitMinimalBuild(mainframe);
                    final CompoundTag tag = mainframe.getUpdateTag(helper.getLevel().registryAccess());
                    // The item in each slot, which the client draws each part by.
                    final ListTag installed = tag.getList("Installed", Tag.TAG_STRING);
                    helper.assertTrue(installed.getString(MainframeBlockEntity.CPU_SLOTS_START)
                                    .equals(idIn(mainframe, MainframeBlockEntity.CPU_SLOTS_START)),
                            "the update carries the seated processor for the client's model");
                    helper.assertTrue(installed.getString(MainframeBlockEntity.PSU_SLOT)
                                    .equals(idIn(mainframe, MainframeBlockEntity.PSU_SLOT)),
                            "and the power supply, which decides whether the build comes up");
                    helper.assertTrue(installed.getString(MainframeBlockEntity.CPU_SLOTS_START + 1)
                                    .equals(BuiltInRegistries.ITEM.getKey(Items.AIR).toString()),
                            "an empty socket is sent as empty");
                    helper.assertTrue(tag.contains("VisualSystems") && tag.contains("VisualFlags"),
                            "the disk lamps and the machine's condition travel with it");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void mainframeModel_servicePanelComesOffAndTravels(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = place(helper, new BlockPos(2, 2, 2), ComputingModule.MAINFRAME.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertFalse(mainframe.servicePanelOff(), "the service panel starts on, hiding the bay");
                    mainframe.toggleServicePanel();
                    helper.assertTrue(mainframe.servicePanelOff(), "sneak-use takes it off");
                    final CompoundTag tag = mainframe.getUpdateTag(helper.getLevel().registryAccess());
                    helper.assertTrue((tag.getInt("VisualFlags") & 8) != 0,
                            "the panel state travels to the client with the block update");
                    mainframe.toggleServicePanel();
                    helper.assertFalse(mainframe.servicePanelOff(), "and puts it back");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void mainframeModel_eachEraDrawsItsOwnCabinetOverTheWholeFootprint(final GameTestHelper helper) {
        final MainframeBlockEntity standard = place(helper, new BlockPos(1, 2, 1), ComputingModule.MAINFRAME.get());
        final MainframeBlockEntity vintage = place(helper, new BlockPos(5, 2, 1),
                ComputingModule.VINTAGE_MAINFRAME.get());
        final MainframeBlockEntity legacy = place(helper, new BlockPos(1, 2, 5),
                ComputingModule.LEGACY_MAINFRAME.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(standard.cabinetEra() == HardwareEra.STANDARD
                                    && vintage.cabinetEra() == HardwareEra.VINTAGE
                                    && legacy.cabinetEra() == HardwareEra.LEGACY,
                            "each cabinet reports its own era, which picks its model and atlas");
                    /*
                     * The cabinet is three wide, two tall and two deep; culling by the origin's own
                     * block would blink the whole machine out as the player walks past it.
                     */
                    final net.minecraft.world.phys.AABB box = standard.renderBox();
                    helper.assertTrue(box.getXsize() >= 3.0D && box.getYsize() >= 2.0D && box.getZsize() >= 2.0D,
                            "the render box covers the whole footprint, not just the origin");
                })
                .thenSucceed();
    }

    /** The Transition and Advanced cabinets, each drawn by the model of its own age. */
    @GameTest(template = ARENA)
    public static void mainframeModel_transitionAndAdvancedDrawTheirOwnCabinets(final GameTestHelper helper) {
        final MainframeBlockEntity transition = place(helper, new BlockPos(1, 2, 1),
                ComputingModule.TRANSITION_MAINFRAME.get());
        final MainframeBlockEntity advanced = place(helper, new BlockPos(5, 2, 1),
                ComputingModule.ADVANCED_MAINFRAME.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertValueEqual(ComputingLooks.MAINFRAME.modelOf(transition),
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                                    "geo/transition_mainframe.geo.json"), "the Transition cabinet's model");
                    helper.assertValueEqual(ComputingLooks.MAINFRAME.modelOf(advanced),
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                                    "geo/advanced_mainframe.geo.json"), "the Advanced cabinet's model");
                })
                .thenSucceed();
    }
}
