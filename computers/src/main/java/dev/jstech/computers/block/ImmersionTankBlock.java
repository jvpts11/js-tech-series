/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.MapCodec;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.menu.ImmersionTankMenu;
import dev.jstech.computers.plant.WaterBuckets;
import dev.jstech.computers.rack.IMountableRackUnit;
import dev.jstech.core.bigblock.BigBlockFootprint;
import dev.jstech.core.bigblock.IBigBlockGeometry;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.BlockEntityTickers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * The immersion tank (computers/docs/design/servers-and-racks.md), the Exa's rack type of its own: a big block lying on
 * the floor, 3 long, 2 deep and 2 tall ({@link ImmersionTankStructure}), its eight seats along its length taking
 * servers set in upright from the top, the 1U, storage and compute servers and the qServes of every era and nothing
 * else. It is a rack in all but its shape and its cooling, so it is one of the rack's family: on the network by its
 * back, its servers on its energy. A bucket of its fluid is poured in from above, as a pipe on its roof fills it.
 */
@TextHolder
public class ImmersionTankBlock extends ServerRackBlock {

    public static final MapCodec<ImmersionTankBlock> CODEC = simpleCodec(ImmersionTankBlock::new);
    public static final TextKey SEAT_TAKEN =
            TextKey.of("block.jsc.immersion_tank.seat_taken", "That seat is taken, or too narrow for this server");

    public ImmersionTankBlock(final Properties properties) {
        super(properties, HardwareEra.EXA, FacePorts.builder()
                .port(FaceRule.BACK, DataLines.upTo(HardwareEra.EXA, DataLine.BACKBONE))
                .port(FaceRule.EVERY, PeripheralLine.of(HardwareEra.EXA))
                .build());
        // It carries the Exa's own optical port: no Fibre Optic Interface goes in it.
        registerDefaultState(defaultBlockState().setValue(OpticalPort.FIBRE, FibreReach.EXA));
    }

    @Override
    protected MapCodec<ImmersionTankBlock> codec() {
        return CODEC;
    }

    /*
     * A bucket of water poured into its COLD inlet; one of its fluid poured in, or an empty one drawn from it; a server
     * held set in the seat under the crosshair on its roof, or in the first free one.
     */
    @Override
    public ItemInteractionResult useHeld(final ServerRackBlockEntity rack, final BlockPos originPos,
                                         final BlockPos hitPos, final ItemStack stack, final Player player,
                                         final BlockHitResult hit) {
        if (!(rack instanceof ImmersionTankBlockEntity tank)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        final InteractionHand hand = WaterBuckets.handOf(player, stack);
        if (WaterBuckets.holdsWater(stack)) {
            return WaterBuckets.pour(player, hand, tank.waterInlet());
        }
        if (FluidUtil.getFluidHandler(stack).isPresent()) {
            return FluidUtil.interactWithFluidHandler(player, hand, tank.immersionFluid())
                    ? ItemInteractionResult.sidedSuccess(false) : ItemInteractionResult.CONSUME;
        }
        if (IMountableRackUnit.of(stack) == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!tank.acceptsChassis(stack)) {
            tell(player, WRONG_CHASSIS);
            return ItemInteractionResult.sidedSuccess(false);
        }
        final ItemStackHandler seats = tank.getServers();
        final int aimed = aimedSeat(tank, originPos, hit);
        if (aimed >= 0) {
            if (seats.getStackInSlot(aimed).isEmpty() && seats.isItemValid(aimed, stack)) {
                seats.setStackInSlot(aimed, stack.split(1));
            } else {
                tell(player, SEAT_TAKEN);
            }
            return ItemInteractionResult.sidedSuccess(false);
        }
        for (int i = 0; i < seats.getSlots(); i++) {
            if (seats.getStackInSlot(i).isEmpty() && seats.isItemValid(i, stack)) {
                seats.setStackInSlot(i, stack.split(1));
                return ItemInteractionResult.sidedSuccess(false);
            }
        }
        tell(player, SEAT_TAKEN);
        return ItemInteractionResult.sidedSuccess(false);
    }

    /** Opens the tank's own screen, its seats, its fluid and its water, from any block of it. */
    @Override
    public void openFor(final ServerPlayer player, final ServerRackBlockEntity rack, final BlockPos originPos) {
        if (!(rack instanceof ImmersionTankBlockEntity tank)) {
            return;
        }
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new ImmersionTankMenu(id, inv, tank),
                rack.getBlockState().getBlock().getName()), buf -> buf.writeBlockPos(originPos));
    }

    @Override
    protected IBigBlockGeometry geometry() {
        return new BigBlockFootprint(ImmersionTankStructure.PATTERN);
    }

    /* Its parts are the racks' own part block, raised flat, in the tank's era, on its backbone as a rack is. */
    @Override
    protected BlockState partStateFor(final BlockPos origin, final Direction facing,
                                      final BlockPos part, final BlockState originState) {
        return ComputingModule.SERVER_RACK_PART.get().defaultBlockState()
                .setValue(ServerRackPartBlock.TOP, ImmersionTankStructure.isTopLayer(origin, part))
                .setValue(ServerRackPartBlock.FACING, facing)
                .setValue(ServerRackPartBlock.ERA, PartEras.valueFor(era()))
                .setValue(ServerRackPartBlock.COMPUTE, false)
                .setValue(ServerRackPartBlock.FRONT, false)
                .setValue(OpticalPort.FIBRE, originState.hasProperty(OpticalPort.FIBRE)
                        ? originState.getValue(OpticalPort.FIBRE) : FibreReach.NONE);
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new ImmersionTankBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            final Level level, final BlockState state, final BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return BlockEntityTickers.create(type, ComputingModule.IMMERSION_TANK_BE.get(),
                AbstractServerHostBlockEntity::serverTick);
    }

    /*
     * The seat under the crosshair when the hit lands on the tank's roof: its eight seats run along it from the end
     * clockwise of its front, where its ports are; -1 elsewhere.
     */
    private static int aimedSeat(final ImmersionTankBlockEntity tank, final BlockPos originPos,
                                 final BlockHitResult hit) {
        final BlockState state = tank.getBlockState();
        if (hit.getDirection() != Direction.UP || !state.hasProperty(FACING)) {
            return -1;
        }
        final Direction clockwise = state.getValue(FACING).getClockWise();
        // How far in from the ports' end the point is, in blocks: the end's outer face is 1.5 blocks past the origin.
        final double along = (hit.getLocation().x - (originPos.getX() + 0.5)) * clockwise.getStepX()
                + (hit.getLocation().z - (originPos.getZ() + 0.5)) * clockwise.getStepZ();
        return ImmersionTankStructure.seatAt(1.5 - along);
    }

    private static void tell(final Player player, final TextKey sentence) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(GameText.component(sentence), true);
        }
    }
}
