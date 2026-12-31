/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.api.machine.OwnMainframeModule;
import dev.jstech.computers.mainframe.window.ModuleReader;
import dev.jstech.computers.menu.MainframeModuleMenu;
import dev.jstech.computers.plant.PlantTexts;
import dev.jstech.core.bigblock.AbstractBigBlock;
import dev.jstech.core.bigblock.IBigBlockGeometry;
import dev.jstech.core.content.IStandingParts;
import dev.jstech.core.id.StableCodecs;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A Mainframe module (computers/docs/design/computers.md): a big block of its own, one by two by two, set against a
 * Mainframe's side or against the outer side of the module before it, which docks through the module port behind the
 * blanking covers. Each kind in each Mainframe style is its own block; what it holds and does is its block entity's.
 */
@TextHolder
public class MainframeModuleBlock extends AbstractBigBlock implements IStandingParts {

    private final MainframeStyle style;
    private final MainframeModuleKind kind;
    @Nullable
    private final OwnMainframeModule own;

    private static final TextKey ROW_FULL = TextKey.of("jsc.mainframe_module.row_full",
            "This side of the Mainframe has its %s modules already: this one docks on nothing.");

    public static final MapCodec<MainframeModuleBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            StableCodecs.byName(MainframeStyle.class).fieldOf("style").forGetter(MainframeModuleBlock::style),
            StableCodecs.byName(MainframeModuleKind.class).fieldOf("kind").forGetter(MainframeModuleBlock::kind)
    ).apply(i, MainframeModuleBlock::new));

    public MainframeModuleBlock(final Properties properties, final MainframeStyle style,
                                final MainframeModuleKind kind) {
        this(properties, style, kind, null);
    }

    /** The block of that module of another mod's. */
    public MainframeModuleBlock(final Properties properties, final OwnMainframeModule own) {
        this(properties, own.style(), MainframeModuleKind.BROUGHT, own);
    }

    private MainframeModuleBlock(final Properties properties, final MainframeStyle style,
                                 final MainframeModuleKind kind, @Nullable final OwnMainframeModule own) {
        super(properties);
        this.style = style;
        this.kind = kind;
        this.own = own;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** What the mod it is of says it is; null for one of this mod's own. */
    @Nullable
    public OwnMainframeModule own() {
        return own;
    }

    /** The Mainframe style it is drawn in, whose Mainframe it docks on. */
    public MainframeStyle style() {
        return style;
    }

    /** What kind of module it is. */
    public MainframeModuleKind kind() {
        return kind;
    }

    /** Where a Cooling Module takes its water and gives it back, which nothing else tells before it is placed. */
    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context,
                                final List<Component> tooltip, final TooltipFlag flag) {
        if (kind == MainframeModuleKind.COOLING) {
            tooltip.add(GameText.component(PlantTexts.MODULE_PORTS).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction facing = context.getHorizontalDirection().getOpposite();
        final Level level = context.getLevel();
        final List<BlockPos> obstructed = getObstructedBlocks(level, context.getClickedPos(), facing);
        if (!obstructed.isEmpty()) {
            // No room for the module: nothing is placed, and what is in the way is shown.
            spawnMisplaceParticles(level, obstructed);
            return null;
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state,
                            @Nullable final LivingEntity placer, final ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level instanceof ServerLevel server) {
            MainframeModuleChain.changed(server, pos, state.getValue(FACING), style);
            // One past a full row looks docked and is not: whoever put it there is told, since nothing else says it.
            if (placer instanceof Player player
                    && MainframeModuleChain.pastAFullRow(server, pos, state.getValue(FACING), style)) {
                player.displayClientMessage(GameText.component(ROW_FULL.with(MainframeModuleStructure.MOST_A_SIDE)),
                        true);
            }
        }
    }

    /**
     * Used on its block at {@code clicked}, one of its own, its origin at {@code origin}: whatever the module does
     * with what the hand holds, as its block entity says, and its window for an empty hand it has no other use for.
     */
    public ItemInteractionResult used(final ItemStack held, final Level level, final BlockPos origin,
                                      final BlockPos clicked, final Player player, final InteractionHand hand,
                                      final BlockHitResult hit) {
        if (!(level.getBlockEntity(origin) instanceof IMainframeModule module)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        // An empty hand on the cover over a side's module port takes it off, and on the bare port puts it back.
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && !player.isShiftKeyDown()
                && SideCovers.at(origin, level.getBlockState(origin).getValue(FACING), hit) != null) {
            final boolean moved = level.isClientSide() || module.sideCovers().click(origin,
                    level.getBlockState(origin).getValue(FACING), module.dockedSides(), hit);
            if (moved) {
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }
        }
        final ItemInteractionResult did = module.used(held, clicked, player, hand, hit);
        if (did.consumesAction() || !held.isEmpty() || hand != InteractionHand.MAIN_HAND || player.isShiftKeyDown()
                || !ModuleReader.hasWindow(kind)) {
            return did;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            MainframeModuleMenu.open(serverPlayer, module);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    /** The bays on the lower half of a module of parts' front, out or in, looked at and clicked each by itself. */
    @Override
    public List<AABB> standingParts(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PartsModuleBlockEntity parts ? parts.standingBoxes(pos)
                : List.of();
    }

    /* What a module says to the players who see it, such as that a bay stays shut, is its block entity's to show. */
    @Override
    protected boolean triggerEvent(final BlockState state, final Level level, final BlockPos pos, final int event,
                                   final int value) {
        final BlockEntity module = level.getBlockEntity(pos);
        return module != null && module.triggerEvent(event, value);
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack held, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        return used(held, level, pos, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        return InteractionResult.PASS;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return MainframeModules.newEntity(kind, pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state,
                                                                  final BlockEntityType<T> type) {
        return level.isClientSide() ? null : MainframeModules.ticker(kind, type);
    }

    /** Another mod's is written as the block it is, since what its mod says of it cannot be read back. */
    @Override
    protected MapCodec<? extends MainframeModuleBlock> codec() {
        return own == null ? CODEC : MapCodec.unit(this);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected IBigBlockGeometry geometry() {
        return MainframeModuleStructure.FOOTPRINT;
    }

    @Override
    protected boolean isOwnPart(final BlockState state) {
        return state.getBlock() instanceof MainframeModulePartBlock;
    }

    @Override
    protected boolean isOwnOrigin(final BlockState state) {
        return state.getBlock() instanceof MainframeModuleBlock;
    }

    @Override
    protected BlockState partStateFor(final BlockPos origin, final Direction facing, final BlockPos part,
                                      final BlockState originState) {
        return MainframeModules.PART.get().defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected void dropContents(final ServerLevel level, final BlockPos origin) {
        Block.popResource(level, origin, new ItemStack(asItem()));
        if (level.getBlockEntity(origin) instanceof IMainframeModule module) {
            module.spill(level);
        }
    }

    /* Gone from its row, the module's Mainframe and the rest of the row take it out; the old state still faces. */
    @Override
    protected void onRemove(final BlockState state, final Level level, final BlockPos pos, final BlockState newState,
                            final boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server) {
            MainframeModuleChain.changed(server, pos, state.getValue(FACING), style);
        }
    }
}
