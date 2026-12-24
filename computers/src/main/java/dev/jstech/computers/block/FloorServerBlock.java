/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.advancement.MachineOperators;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.ChunkAnchor;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.hardware.FloorServer;
import dev.jstech.computers.hardware.FloorServers;
import dev.jstech.computers.menu.FloorServerMenu;
import dev.jstech.core.bigblock.AbstractBigBlock;
import dev.jstech.core.bigblock.BigBlockFootprint;
import dev.jstech.core.bigblock.IBigBlockGeometry;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.multiblock.IBlockMatcher;
import dev.jstech.core.multiblock.MultiblockPattern;
import dev.jstech.core.util.BlockDrops;
import dev.jstech.core.util.BlockEntityTickers;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * A Floor Server (computers/docs/design/computers.md), a big block placed whole: two blocks wide, one tall and two
 * deep, lying on the floor with its top cover off. The origin is the block the player places, at the front on the
 * right of a player facing it; its three other blocks are its parts ({@link FloorServerPartBlock}). It holds one
 * server, built in its own chassis, which it is given back with when it breaks, its drives in its bays.
 */
public class FloorServerBlock extends AbstractBigBlock implements IFaceConnector, IEraChassisBlock {

    private final FloorServer model;
    /* The server it holds, an item made only for it. */
    private final Supplier<? extends Item> machine;
    /* Its data cable of its era or an earlier one at its back, and the peripheral cable on any face. */
    private final FacePorts ports;

    /** Its cells: the origin and the block beside it at the front, the two behind them. */
    public static final BigBlockFootprint FOOTPRINT = new BigBlockFootprint(MultiblockPattern.builder("floor_server")
            .layer("#P", "PP")
            .where('P', IBlockMatcher.any())
            .build());
    /** Which of the eight Floor Servers one is, by its model's name. */
    public static final Codec<FloorServer> MODEL_CODEC = Codec.STRING.comapFlatMap(name -> FloorServers.named(name)
            .map(DataResult::success).orElseGet(() -> DataResult.error(() -> "no Floor Server " + name)),
            FloorServer::model);
    /* Which of the eight it is and the machine it holds, so a block read back is the Floor Server written. */
    public static final MapCodec<FloorServerBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            MODEL_CODEC.fieldOf("model").forGetter(FloorServerBlock::model),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("machine").forGetter(FloorServerBlock::machine)
    ).apply(instance, (properties, model, machine) -> new FloorServerBlock(properties, model, () -> machine)));

    public FloorServerBlock(final Properties properties, final FloorServer model,
                            final Supplier<? extends Item> machine) {
        super(properties);
        this.model = model;
        this.machine = machine;
        this.ports = portsOf(model.era());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** Which of the Floor Servers this is. */
    public FloorServer model() {
        return model;
    }

    /** The server it holds, as an item: a Server built in its own chassis. */
    public Item machine() {
        return machine.get();
    }

    @Override
    public Era chassisEra() {
        return model.era();
    }

    @Override
    public FacePorts ports() {
        return ports;
    }

    /** What a Floor Server of {@code era} takes: its data cable or an earlier one at its back, peripherals anywhere. */
    public static FacePorts portsOf(final Era era) {
        return FacePorts.builder()
                .port(FaceRule.BACK, DataLines.upTo(era, DataLine.ACCESS, DataLine.BACKBONE))
                .port(FaceRule.EVERY, PeripheralLine.of(era))
                .build();
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction facing = context.getHorizontalDirection().getOpposite();
        final Level level = context.getLevel();
        final List<BlockPos> obstructed = getObstructedBlocks(level, context.getClickedPos(), facing);
        if (!obstructed.isEmpty()) {
            // No room for the whole of it: nothing is placed, and what is in the way is shown.
            spawnMisplaceParticles(level, obstructed);
            return null;
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    /*
     * Placed, it stands with the server and the drives its item carries, or with a new server of its own when the item
     * carries none; a block set by other means than a player's placing gets its new server at its first tick.
     */
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state,
                            @Nullable final LivingEntity placer, final ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FloorServerBlockEntity floor) {
            floor.applyComponentsFromItemStack(stack);
            floor.ensureServer();
        }
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new FloorServerBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state,
                                                                  final BlockEntityType<T> type) {
        return level.isClientSide() ? null : BlockEntityTickers.create(type,
                ComputingModule.FLOOR_SERVER_BE.get(), AbstractServerHostBlockEntity::serverTick);
    }

    /** Opens the Floor Server's window for {@code player}, from its origin or one of its parts. */
    static InteractionResult openAt(final Level level, final BlockPos origin, final Player player) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(origin) instanceof FloorServerBlockEntity floor) {
            MachineOperators.note(floor, player);
            serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new FloorServerMenu(id, inventory,
                    floor), floor.getBlockState().getBlock().getName()), buf -> buf.writeBlockPos(origin));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        return openAt(level, pos, player);
    }

    @Override
    protected MapCodec<? extends FloorServerBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /* The case and all it holds are one model drawn by the block entity; the block paints nothing over it. */
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected IBigBlockGeometry geometry() {
        return FOOTPRINT;
    }

    @Override
    protected boolean isOwnPart(final BlockState state) {
        return state.getBlock() instanceof FloorServerPartBlock;
    }

    @Override
    protected boolean isOwnOrigin(final BlockState state) {
        return state.getBlock() instanceof FloorServerBlock;
    }

    @Override
    protected BlockState partStateFor(final BlockPos origin, final Direction facing, final BlockPos part,
                                      final BlockState originState) {
        return ComputingModule.FLOOR_SERVER_PART.get().defaultBlockState()
                .setValue(FACING, facing)
                .setValue(FloorServerPartBlock.ERA, PartEras.valueFor(model.era()));
    }

    /* It is given back whole: its server, with every part in it, and the drives in its bays. */
    @Override
    protected void dropContents(final ServerLevel level, final BlockPos origin) {
        BlockDrops.drop(level, origin, level.getBlockEntity(origin) instanceof FloorServerBlockEntity floor
                ? floor.asItem() : new ItemStack(asItem()));
    }

    @Override
    protected void onOriginBroken(final ServerLevel level, final BlockPos origin) {
        if (level.getBlockEntity(origin) instanceof FloorServerBlockEntity floor) {
            floor.onBroken(level); // its server leaves the network
        }
    }

    @Override
    protected void onRemove(final BlockState state, final Level level, final BlockPos pos,
                            final BlockState newState, final boolean movedByPiston) {
        ChunkAnchor.leaving(level, pos, state, newState);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
