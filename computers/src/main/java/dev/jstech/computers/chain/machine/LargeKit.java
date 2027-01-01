/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.computers.block.FloorServerBlock;
import dev.jstech.computers.block.MainframeBlock;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.blockentity.PartRefusals;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * What the Large Prebuilder builds (computers/docs/design/survival.md): a Mainframe, a Subframe or a WAN Gateway with
 * its hardware, a Floor Server with its own and its drives, and a Mainframe's module that holds parts, each by the
 * rules of its own window. What comes out is the machine's one item with everything inside, which stands assembled
 * where it is placed.
 */
@TextHolder
public final class LargeKit implements IKit {

    public static final LargeKit KIT = new LargeKit();
    /** What it says when none of what it was given is a cabinet it builds in. */
    public static final TextKey NOT_A_CASE = TextKey.of("jsc.prebuilder.not_a_large_case",
            "No empty cabinet among its parts: it builds Mainframes, Subframes, WAN Gateways, Floor Servers and a"
                    + " Mainframe's Storage, Card Expansion and Memory Expansion Modules");
    /* The modules whose places take parts of a computer; the others hold media, or none. */
    private static final Set<MainframeModuleKind> MODULES = EnumSet.of(MainframeModuleKind.STORAGE,
            MainframeModuleKind.CARD_EXPANSION, MainframeModuleKind.MEMORY_EXPANSION);
    /* As many as a Mainframe has banks of memory. */
    private static final int SLOT_HOLDS = 8;
    /* How long an arm's trip with a part holds the next one back, in ticks. */
    private static final int PART_TICKS = 10;

    private LargeKit() {
    }

    /** Whether {@code stack} is a computer whose body is a cabinet, which the Large Preinstaller writes onto. */
    public static boolean isCabinet(final ItemStack stack) {
        final Block block = Block.byItem(stack.getItem());
        return block instanceof MainframeBlock || block instanceof WanGatewayBlock;
    }

    @Override
    public boolean isCase(final ItemStack stack) {
        final Block block = Block.byItem(stack.getItem());
        final boolean built = isCabinet(stack) || block instanceof FloorServerBlock
                || block instanceof MainframeModuleBlock module && MODULES.contains(module.kind());
        return built && !stack.has(ComputingComponents.ASSEMBLED_HARDWARE.get());
    }

    /* The rules are the machine's own: one that stands nowhere is put together and asked. */
    @Override
    public ComputerKit.Built assemble(final ItemStack theCase, final List<ItemStack> parts) {
        final Block block = Block.byItem(theCase.getItem());
        final BlockEntity machine = isCase(theCase) && block instanceof EntityBlock made
                ? made.newBlockEntity(BlockPos.ZERO, block.defaultBlockState()) : null;
        final ComputerKit.Seated seated = switch (machine) {
            case AbstractCabinetComputerBlockEntity cabinet -> ComputerKit.seat(
                    new CombinedInvWrapper(cabinet.partPlaces().toArray(IItemHandlerModifiable[]::new)), parts,
                    cabinet::takesPart, cabinet::partRefusal);
            case FloorServerBlockEntity floor -> server(floor, parts);
            case PartsModuleBlockEntity module -> ComputerKit.seat(module.slots(), parts,
                    (place, part) -> module.takes(part), (place, part) -> module.whyNot(part));
            case null, default -> null;
        };
        if (seated == null) {
            return ComputerKit.Built.refused(NOT_A_CASE.text());
        }
        if (seated.refused()) {
            return ComputerKit.Built.refused(seated.said());
        }
        final ItemStack built = theCase.copyWithCount(1);
        built.applyComponents(machine.collectComponents());
        if (machine instanceof AbstractCabinetComputerBlockEntity) {
            built.set(ComputingComponents.NEVER_STARTED.get(), Unit.INSTANCE);
        }
        return new ComputerKit.Built(built, seated.said(), seated.used());
    }

    @Override
    public TextKey notACase() {
        return NOT_A_CASE;
    }

    @Override
    public int slotHolds() {
        return SLOT_HOLDS;
    }

    @Override
    public int ticks(final ItemStack theCase, final int parts) {
        return IN_AND_OUT + PART_TICKS * parts;
    }

    /* Its own server's parts on its board, then its drives in the bays of its front the board cables. */
    private static ComputerKit.Seated server(final FloorServerBlockEntity floor, final List<ItemStack> parts) {
        floor.ensureServer();
        final ServerHardwareHandler hardware = new ServerHardwareHandler(
                floor.getServers().getStackInSlot(FloorServerBlockEntity.SERVER_ROW));
        final ItemStackHandler bays = floor.getFrontSlots();
        final int board = hardware.getSlots();
        return ComputerKit.seat(new CombinedInvWrapper(hardware, bays), parts,
                (slot, part) -> slot < board ? hardware.isItemValid(slot, part) : drive(floor, slot - board, part),
                (slot, part) -> slot < board ? hardware.refusal(slot, part) : PartRefusals.NOT_THIS_SLOT);
    }

    /* A bay a drive goes in: a tape's slot or a card's in the same front is no place for a part of its kit. */
    private static boolean drive(final FloorServerBlockEntity floor, final int bay, final ItemStack part) {
        return floor.frontSlotsOf(RackLayout.SlotRole.DRIVE).contains(bay)
                && floor.getFrontSlots().isItemValid(bay, part);
    }
}
