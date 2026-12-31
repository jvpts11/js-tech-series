/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.block.RedstoneInterfaceBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.RedstoneInterfaceBlockEntity;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.core.moving.MovingStructure;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.moving.StructureResult;
import dev.jstech.core.moving.StructureYard;
import dev.jstech.core.moving.YardLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A small airship of a test's: a hull with a bridge, a computer on it that joins the ground's network by Wi-Fi, two
 * Redstone Interfaces the computer works, and a barrel in the hold; on the ground the network and its access point.
 */
public final class TestAirship {

    /** The ground's network. */
    public static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos ACCESS_POINT = new BlockPos(5, 2, 2);
    /** The ship's box, its deck one up from its keel. */
    private static final BlockPos FROM = new BlockPos(2, 5, 8);
    private static final BlockPos TO = new BlockPos(6, 11, 14);
    public static final BlockPos COMPUTER = new BlockPos(4, 7, 10);
    public static final BlockPos BURNER = COMPUTER.east();
    public static final BlockPos LAMP = COMPUTER.west();
    private static final BlockPos BARREL = new BlockPos(4, 7, 12);
    private static final int CARD_SLOT = PersonalComputerBlockEntity.GPU_SLOTS_START + 1;
    public static final int STOWED = 48;

    private TestAirship() {
    }

    /** Builds the ground's network and the ship standing over it, not yet a structure. */
    public static MainframeBlockEntity build(final TestWorldBuilder world) {
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        world.setBlock(ACCESS_POINT, ComputingModule.STANDARD_ACCESS_POINT.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
        hull(world);
        final PersonalComputerBlockEntity aboard = world.placeRunningPersonalComputer(COMPUTER);
        aboard.getHardware().setStackInSlot(CARD_SLOT, new ItemStack(ComputingModule.WIFI_CARD_STANDARD.get()));
        final BlockState lens = ComputingModule.VINTAGE_REDSTONE_INTERFACE.get().defaultBlockState();
        world.setBlock(BURNER, lens.setValue(RedstoneInterfaceBlock.FACING, Direction.EAST));
        world.setBlock(LAMP, lens.setValue(RedstoneInterfaceBlock.FACING, Direction.WEST));
        world.setBlock(BARREL, Blocks.BARREL);
        world.blockEntity(BARREL, BarrelBlockEntity.class).setItem(0, new ItemStack(Items.IRON_INGOT, STOWED));
        return mainframe;
    }

    private static void hull(final TestWorldBuilder world) {
        for (int x = FROM.getX(); x <= TO.getX(); x++) {
            for (int z = FROM.getZ(); z <= TO.getZ(); z++) {
                world.setBlock(new BlockPos(x, FROM.getY(), z), plank(x, z));
                world.setBlock(new BlockPos(x, FROM.getY() + 1, z), Blocks.SPRUCE_PLANKS);
                final boolean rim = x == FROM.getX() || x == TO.getX();
                world.setBlock(new BlockPos(x, TO.getY(), z), rim ? Blocks.WHITE_WOOL : z == 11 ? Blocks.RED_WOOL
                        : Blocks.WHITE_WOOL);
            }
        }
        for (int y = FROM.getY() + 2; y < TO.getY(); y++) {
            world.setBlock(new BlockPos(FROM.getX(), y, FROM.getZ()), Blocks.DARK_OAK_LOG);
            world.setBlock(new BlockPos(TO.getX(), y, TO.getZ()), Blocks.DARK_OAK_LOG);
        }
    }

    private static Block plank(final int x, final int z) {
        return (x + z) % 2 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS;
    }

    /** Names the interfaces, once the computer aboard has them; false until it does. */
    public static boolean name(final TestWorldBuilder world) {
        final RedstoneInterfaceBlockEntity burner = world.blockEntity(BURNER, RedstoneInterfaceBlockEntity.class);
        final RedstoneInterfaceBlockEntity lamp = world.blockEntity(LAMP, RedstoneInterfaceBlockEntity.class);
        if (burner.linkedOwner().isEmpty() || lamp.linkedOwner().isEmpty()) {
            return false;
        }
        burner.rename("Burner");
        lamp.rename("Landing lamp");
        return true;
    }

    /** Makes the ship one moving structure, held where it is. */
    public static StructureResult launch(final TestWorldBuilder world) {
        final ServerLevel level = world.level();
        warm(level);
        final StructureResult made = MovingStructures.assemble(level, world.absolute(FROM), world.absolute(TO));
        if (made.ok()) {
            MovingStructures.freeze(made.structure(), true);
        }
        return made;
    }

    /* Loads the chunks of the next plot of the yard, so the ship is there as it is made. */
    private static void warm(final ServerLevel level) {
        final int plot = StructureYard.nextPlot(level);
        final int cx = YardLayout.centreX(plot) >> 4;
        final int cz = YardLayout.centreZ(plot) >> 4;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                level.getChunk(cx + dx, cz + dz);
            }
        }
    }

    /** The computer aboard as it runs in the yard, or null until it does. */
    @Nullable
    public static PersonalComputerBlockEntity computer(@Nullable final MovingStructure ship) {
        if (ship == null) {
            return null;
        }
        final BlockPos at = new BlockPos(ship.bounds().minX(), ship.bounds().minY(), ship.bounds().minZ())
                .offset(COMPUTER.subtract(FROM));
        final BlockEntity there = ship.level().getBlockEntity(at);
        return there instanceof PersonalComputerBlockEntity computer ? computer : null;
    }
}
