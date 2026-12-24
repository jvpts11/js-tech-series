/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.cable;

import com.mojang.serialization.MapCodec;
import dev.jstech.core.connect.Neighbours;
import dev.jstech.core.multipart.PartRedstone;
import dev.jstech.core.multipart.PartStates;
import dev.jstech.core.multipart.SmallBlocks;
import dev.jstech.core.multipart.SpaceBlock;
import dev.jstech.core.multipart.SpaceSlots;
import dev.jstech.core.util.BlockEntityTickers;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;
import org.jetbrains.annotations.Nullable;

/**
 * The Core's cable block, which every mod's cables are laid in: its shape is its wires, its junction box and its
 * parts, as its block entity holds them. Using it with a dye dyes the wire looked at; using it bare uses the part
 * looked at; breaking it takes out the wire or the part looked at and leaves the rest, and takes the block only with
 * its last piece. Its state shows the light its parts give and whether any needs its tick ({@link PartStates}), and
 * its redstone is its parts', face by face ({@link PartRedstone}).
 */
public final class CableBlock extends Block implements EntityBlock, SimpleWaterloggedBlock {

    public static final MapCodec<CableBlock> CODEC = simpleCodec(CableBlock::new);
    /* A block whose entity is not there yet, or has not been told its wires yet, has the shape of a wire's core. */
    static final VoxelShape CORE = Block.box(6, 6, 6, 10, 10, 10);

    public CableBlock(final Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(PartStates.LIGHT, 0)
                .setValue(PartStates.TICKING, false).setValue(BlockStateProperties.WATERLOGGED, false));
    }

    /**
     * The state a new cable block takes at {@code pos}: under water, full of it. Water stands in a cable block and
     * flows through it as through a fence; any other liquid flows round it and leaves it standing, where it broke the
     * block as it does a torch and cut its wires without a word.
     */
    BlockState placedAt(final LevelReader level, final BlockPos pos) {
        return defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,
                level.getFluidState(pos).getType() == Fluids.WATER);
    }

    /** Where a player's look runs within reach, from the eyes. */
    public static Vec3[] lookOf(final Player player) {
        final Vec3 start = player.getEyePosition();
        final Vec3 end = start.add(player.getViewVector(1.0F).scale(player.blockInteractionRange() + 1.0));
        return new Vec3[] {start, end};
    }

    /** What {@code player} aims at in the cable block at {@code pos}, or nothing when it is no cable block. */
    public static CableBlockEntity.Aim aimOf(final BlockGetter level, final BlockPos pos, final Player player) {
        if (!(level.getBlockEntity(pos) instanceof CableBlockEntity cable)) {
            return CableBlockEntity.Aim.NOTHING;
        }
        final Vec3[] look = lookOf(player);
        return cable.aim(look[0], look[1]);
    }

    /**
     * What a strike on the block at {@code pos} takes out: the piece {@code player} aims at, or nothing when the block
     * holds fewer than two pieces (it then breaks whole, as any block does). The client decides whether to hold back
     * its own break and the server decides which piece goes with this one rule, so the two cannot disagree.
     */
    public static CableBlockEntity.Aim strikeAimOf(final BlockGetter level, final BlockPos pos, final Player player) {
        if (!(level.getBlockEntity(pos) instanceof CableBlockEntity cable) || cable.pieces() < 2) {
            return CableBlockEntity.Aim.NOTHING;
        }
        return aimOf(level, pos, player);
    }

    @Override
    protected MapCodec<CableBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos,
                                  final CollisionContext context) {
        return level.getBlockEntity(pos) instanceof CableBlockEntity cable ? cable.voxelShape() : CORE;
    }

    /*
     * The game keeps what one block hides of another by their states alone, and a cable's shape is its block
     * entity's: so it says it hides nothing, and its microblocks' faces are drawn against any neighbour rather than
     * hidden by an answer the game kept for another cable.
     */
    @Override
    protected VoxelShape getOcclusionShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PartStates.LIGHT, PartStates.TICKING, BlockStateProperties.WATERLOGGED);
    }

    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false)
                : super.getFluidState(state);
    }

    /* The water standing in it keeps flowing on, as a waterlogged block's does. */
    @Override
    protected BlockState updateShape(final BlockState state, final Direction direction, final BlockState neighbour,
                                     final LevelAccessor level, final BlockPos pos, final BlockPos neighbourPos) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos,
                            final Direction direction) {
        return PartRedstone.signal(level, pos, direction);
    }

    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos,
                                  final Direction direction) {
        return PartRedstone.directSignal(level, pos, direction);
    }

    @Override
    public boolean canConnectRedstone(final BlockState state, final BlockGetter level, final BlockPos pos,
                                      @Nullable final Direction direction) {
        return PartRedstone.joins(level, pos, direction);
    }

    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos) {
        return PartRedstone.comparator(level, pos);
    }

    /* A cable read from an older save whose state does not show its parts is set right a tick after it loads. */
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos,
                        final RandomSource random) {
        if (level.getBlockEntity(pos) instanceof CableBlockEntity cable) {
            PartStates.show(level, pos, cable.parts());
            cable.settleLinks();
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        // A cable in hand lays cable: a click on a wire never goes on through its arm into the block behind it
        // (throughTheArm is for an empty hand), or laying against a machine's port would open the machine instead.
        if (stack.getItem() instanceof CableItem && aimOf(level, pos, player).part() == null) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(stack.getItem() instanceof DyeItem dye)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        final CableBlockEntity.Aim aim = aimOf(level, pos, player);
        if (aim.wire() == null || aim.wire().colour().filter(dye.getDyeColor()::equals).isPresent()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof CableBlockEntity cable
                && cable.dye(aim.wire().type(), dye.getDyeColor())) {
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            stack.consume(1, player);
            return ItemInteractionResult.CONSUME;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CableBlockEntity cable)) {
            return InteractionResult.PASS;
        }
        final CableBlockEntity.Aim aim = aimOf(level, pos, player);
        final Direction face = aim.part();
        if (face == null) {
            return aim.wire() != null ? throughTheArm(level, pos, player, cable) : InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel server && player instanceof ServerPlayer user
                && SpaceBlock.use(server, cable.parts(), face, user)) {
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /*
     * A wire's arm into a block stands in front of that block's face, and the arms of two wires side by side fill
     * most of it, so the block could not be opened from that side. A click with an empty hand does nothing to a wire,
     * so it goes on to the block the eye meets through the cable, when a wire crosses into it: as if that block's
     * face had been clicked.
     */
    private static InteractionResult throughTheArm(final Level level, final BlockPos pos, final Player player,
                                                   final CableBlockEntity cable) {
        final Vec3 eye = player.getEyePosition();
        final Vec3 look = player.getViewVector(1.0F);
        // Where the ray leaves the cable's block: the side whose plane it reaches first going out.
        Direction out = null;
        double leaves = Double.MAX_VALUE;
        for (final Direction.Axis axis : Direction.Axis.values()) {
            final double step = look.get(axis);
            if (step == 0.0) {
                continue;
            }
            final double at = (pos.get(axis) + (step > 0.0 ? 1.0 : 0.0) - eye.get(axis)) / step;
            if (at < leaves) {
                leaves = at;
                out = Direction.fromAxisAndDirection(axis,
                        step > 0.0 ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
            }
        }
        if (out == null || cable.wiresThrough(out).isEmpty()) {
            return InteractionResult.PASS;
        }
        final BlockPos beyond = pos.relative(out);
        final BlockState there = level.getBlockState(beyond);
        if (there.isAir() || there.getBlock() instanceof CableBlock) {
            return InteractionResult.PASS;
        }
        final BlockHitResult through = new BlockHitResult(eye.add(look.scale(leaves)), out.getOpposite(), beyond,
                false);
        if (!mayUse(level, player, through)) {
            return InteractionResult.PASS;
        }
        return there.useWithoutItem(level, player, through);
    }

    /*
     * Whether {@code player} may click the block behind the cable as if they had clicked it: the game asked only of
     * the cable, which may be theirs while the machine behind it lies in another's claim.
     */
    private static boolean mayUse(final Level level, final Player player, final BlockHitResult hit) {
        if (level.isClientSide()) {
            return true;
        }
        return level.mayInteract(player, hit.getBlockPos())
                && !CommonHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, hit.getBlockPos(), hit)
                        .isCanceled();
    }

    /* A torch, a lever, a button or a plate on the cable has no collision, as the game's own has none. */
    @Override
    protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos,
                                           final CollisionContext context) {
        return level.getBlockEntity(pos) instanceof CableBlockEntity cable ? cable.collisionShape() : CORE;
    }

    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity) {
        if (level.getBlockEntity(pos) instanceof CableBlockEntity cable) {
            SmallBlocks.entityInside(level, cable.parts(), entity);
        }
    }

    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos,
                            final RandomSource random) {
        if (level.getBlockEntity(pos) instanceof CableBlockEntity cable) {
            SmallBlocks.animateTick(level, cable.parts(), random);
        }
    }

    @Override
    public ItemStack getCloneItemStack(final BlockState state, final HitResult target, final LevelReader level,
                                       final BlockPos pos, final Player player) {
        final CableBlockEntity.Aim aim = aimOf(level, pos, player);
        if (aim.wire() != null) {
            return aim.wire().type().stack();
        }
        if (aim.microblock() && level.getBlockEntity(pos) instanceof CableBlockEntity cable) {
            return SpaceBlock.itemOf(cable.parts(), aim.micro());
        }
        if (aim.part() != null && level.getBlockEntity(pos) instanceof CableBlockEntity cable) {
            return SpaceBlock.itemOf(cable.parts(), SpaceSlots.face(aim.part().get3DDataValue()));
        }
        return ItemStack.EMPTY;
    }

    /*
     * A cable block sounds as the wire in its first lane is made, struck and walked on; a block of parts alone as the
     * block does. A wire laid or taken out plays its own sound, whatever the block holds besides.
     */
    @Override
    public SoundType getSoundType(final BlockState state, final LevelReader level, final BlockPos pos,
                                  @Nullable final Entity entity) {
        if (level.getBlockEntity(pos) instanceof CableBlockEntity cable && !cable.wires().isEmpty()) {
            return cable.wires().getFirst().type().sound();
        }
        return super.getSoundType(state, level, pos, entity);
    }

    /* The block gives back every wire's cable and every part; its loot table gives nothing of its own. */
    @Override
    protected List<ItemStack> getDrops(final BlockState state, final LootParams.Builder params) {
        final BlockEntity entity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        return entity instanceof CableBlockEntity cable ? cable.drops() : List.of();
    }

    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos,
                                   final Block neighbourBlock, final BlockPos neighbourPos,
                                   final boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbourBlock, neighbourPos, movedByPiston);
        final Direction face = Neighbours.faceTowards(pos, neighbourPos);
        if (face != null && level.getBlockEntity(pos) instanceof CableBlockEntity cable) {
            cable.fields().neighbourChanged(level, face);
            // A small block whose block beside the cable went falls off.
            SmallBlocks.checkHeld(level, cable.parts());
        }
        PartRedstone.neighbourChanged(level, pos, neighbourPos);
    }

    @Override
    protected void onRemove(final BlockState state, final Level level, final BlockPos pos,
                            final BlockState newState, final boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server
                && level.getBlockEntity(pos) instanceof CableBlockEntity cable) {
            // Never void what the parts are holding, on any way the block goes.
            cable.dropAllBuffers(server);
            cable.leaveGrids(server);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new CableBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state,
                                                                            final BlockEntityType<T> type) {
        // Only a cable whose parts need their tick is ticked, as its state says.
        if (level.isClientSide() || !state.getValue(PartStates.TICKING)) {
            return null;
        }
        return BlockEntityTickers.create(type, CoreCables.BLOCK_ENTITY.get(), CableBlockEntity::serverTick);
    }
}
