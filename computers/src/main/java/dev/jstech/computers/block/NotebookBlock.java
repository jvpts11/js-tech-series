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
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.hardware.CaseFrontLayout;
import dev.jstech.computers.hardware.CaseGlass;
import dev.jstech.computers.hardware.FrontArea;
import dev.jstech.computers.menu.NotebookDockMenu;
import dev.jstech.computers.menu.NotebookMenu;
import dev.jstech.computers.notebook.NotebookCatalogue;
import dev.jstech.computers.notebook.NotebookCords;
import dev.jstech.computers.notebook.NotebookMachines;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.computers.notebook.NotebookShape;
import dev.jstech.computers.notebook.NotebookTexts;
import dev.jstech.core.connect.Connection;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.jstechseries.energy.SharedEnergy;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.text.GameText;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A notebook standing on a desk (computers/docs/design/computers.md): its base on the desk's top, its lid open and its
 * glass the live picture, as an all-in-one's is. A click on the glass sits the player down at it; sneaking, the lid
 * closes and it sleeps, every window kept. With the lid closed a click opens it again, and sneaking turns it over to
 * its underside, where what swaps is changed. Picked up, it keeps running in the hand.
 */
public class NotebookBlock extends AbstractSmallComputerBlock<NotebookBlockEntity> {

    private final NotebookModel model;
    /* Its outline on the desk, base and open lid, facing each way, on each dock it can stand on. */
    private final Map<NotebookDock, Map<Direction, VoxelShape>> shapes;
    /* Where a player in creative is taking one, which leaves no item: its machine goes, not into the save. */
    private final Set<BlockPos> takenInCreative = ConcurrentHashMap.newKeySet();

    /** The dock it stands on, or none. */
    public static final EnumProperty<NotebookDock> DOCK = EnumProperty.create("dock", NotebookDock.class);
    /**
     * Whether it has the port each kind of line needs, every notebook but a Formwork always: charging, from a charger
     * or through a dock; its peripherals, its monitors and USB devices; the network cable, or a dock's network.
     */
    public static final BooleanProperty CHARGES = BooleanProperty.create("charges");
    public static final BooleanProperty PERIPHERALS = BooleanProperty.create("peripherals");
    public static final BooleanProperty NETWORK = BooleanProperty.create("network");

    /** A notebook by its id, as its block keeps it. */
    static final Codec<NotebookModel> MODEL = Codec.STRING.comapFlatMap(id -> NotebookCatalogue.byId(id)
            .map(DataResult::success).orElseGet(() -> DataResult.error(() -> "no notebook " + id)),
            NotebookModel::id);
    public static final MapCodec<NotebookBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            MODEL.fieldOf("model").forGetter(NotebookBlock::model)
    ).apply(i, NotebookBlock::new));
    /* A notebook has no power button on a front: its lid wakes it and puts it to sleep. */
    private static final CaseFrontLayout NO_FRONT = new CaseFrontLayout(FrontArea.NOWHERE, List.of(), List.of());
    /* A block's sixteenths, and a dock's plate's margin to the block's edge. */
    private static final double SIXTEENTHS = 16.0;
    private static final double DOCK_MARGIN = 1.5;

    public NotebookBlock(final Properties properties, final NotebookModel model) {
        super(properties, model.era(), CaseStyle.SOLE, NO_FRONT, ports(model), NotebookBlockEntity.class,
                Notebooks.NOTEBOOK_BE::get, NotebookBlockEntity::serverTick);
        this.model = model;
        this.shapes = new EnumMap<>(NotebookDock.class);
        for (final NotebookDock dock : NotebookDock.values()) {
            shapes.put(dock, shapes(model.shape(), dock));
        }
        registerDefaultState(defaultBlockState().setValue(DOCK, NotebookDock.NONE).setValue(CHARGES, true)
                .setValue(PERIPHERALS, true).setValue(NETWORK, true));
    }

    /** The back of a notebook in {@code state}, where its lines come in: the dock's back, when it stands on one. */
    public static Direction back(final BlockState state) {
        return state.getValue(FACING).getOpposite();
    }

    /** Whether a notebook in {@code state} stands on a dock. */
    public static boolean docked(final BlockState state) {
        return state.hasProperty(DOCK) && state.getValue(DOCK) != NotebookDock.NONE;
    }

    /**
     * Its lines come in behind it, each only while it has its port: the network cable and its peripherals as any
     * notebook's; the power line through a dock alone, since a notebook on a desk charges by its charger's cord.
     */
    @Override
    public boolean accepts(final BlockState state, final Direction face, final Connection offered) {
        if (SharedEnergy.LOW_VOLTAGE_LINE.line().equals(offered.line())) {
            return face == back(state) && docked(state) && state.getValue(CHARGES);
        }
        if (DataLines.isData(offered.line()) && !state.getValue(NETWORK)
                || PeripheralLine.is(offered.line()) && !state.getValue(PERIPHERALS)) {
            return false;
        }
        return super.accepts(state, face, offered);
    }

    /** Which notebook it is. */
    public NotebookModel model() {
        return model;
    }

    @Override
    public String machineName() {
        return "notebook";
    }

    @Override
    public String caseModel() {
        return model.id();
    }

    @Override
    public boolean drawsSupplyLead() {
        return false;
    }

    /** Its lid's glass, seen from the front as the player sitting at it sees it. */
    @Override
    public CaseGlass glass() {
        final NotebookShape shape = model.shape();
        return new CaseGlass(new FrontArea(shape.leftOnFace(), shape.lidTopOnFace(), shape.rightOnFace(),
                shape.baseTopOnFace()), shape.glassDepth(), model.screen());
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new NotebookBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state,
                            @Nullable final LivingEntity placer, final ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof NotebookBlockEntity notebook) {
            NotebookMachines.placedFrom(notebook, stack);
        }
    }

    /** Taken by a player in creative, it leaves no item behind, so nothing will carry its machine again. */
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state,
                                        final Player player) {
        if (!level.isClientSide() && player.getAbilities().instabuild) {
            takenInCreative.add(pos.immutable());
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos,
                                  final CollisionContext context) {
        return shapes.get(state.getValue(DOCK)).get(state.getValue(FACING));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DOCK, CHARGES, PERIPHERALS, NETWORK);
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof NotebookBlockEntity notebook)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            final BlockPos cordFrom = NotebookCords.held(serverPlayer);
            if (cordFrom != null) {
                plugCord(serverPlayer, level, cordFrom, pos, state);
            } else if (onDock(state, pos, hit)) {
                // A click on the dock's plate, under the notebook, opens the dock's window.
                serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new NotebookDockMenu(id,
                        inventory, notebook), Notebooks.dockBlock(state.getValue(DOCK)).getName()),
                        buf -> buf.writeBlockPos(pos));
            } else if (notebook.lidOpen() == player.isShiftKeyDown()) {
                // Open and sneaking, the lid closes; closed and not, it opens.
                notebook.setLidOpen(!notebook.lidOpen());
            } else if (notebook.lidOpen()) {
                notebook.wakeAtItsKeyboard();
                MonitorBlock.sitDown(serverPlayer, level, notebook, notebook.hostAddress());
            } else {
                serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> createMenu(id, inventory,
                        notebook), menuTitle()), buf -> buf.writeBlockPos(pos));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected void onRemove(final BlockState state, final Level level, final BlockPos pos,
                            final BlockState newState, final boolean movedByPiston) {
        // Picked up, its machine is put away as it stands, to run on in the hand that takes it.
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server
                && level.getBlockEntity(pos) instanceof NotebookBlockEntity notebook) {
            if (takenInCreative.remove(pos)) {
                NotebookMachines.takenWhole(notebook);
            } else {
                NotebookMachines.pickedUp(notebook);
            }
            if (docked(state)) {
                leaveDock(server, pos, state);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected MapCodec<? extends NotebookBlock> codec() {
        return CODEC;
    }

    @Override
    protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory,
                                               final NotebookBlockEntity computer) {
        return new NotebookMenu(containerId, inventory, computer);
    }

    @Override
    protected Component menuTitle() {
        return getName();
    }

    @Override
    protected boolean sideComesOff() {
        return false;
    }

    /*
     * {@code player}, holding the cord of the charger at {@code charger}, plugs it into the notebook at {@code pos}:
     * when it reaches and the notebook has a port to charge by; either way they let go of it.
     */
    private void plugCord(final ServerPlayer player, final Level level, final BlockPos charger, final BlockPos pos,
                          final BlockState state) {
        NotebookCords.letGo(player);
        if (!(level.getBlockEntity(charger) instanceof NotebookChargerBlockEntity brick)) {
            return;
        }
        if (!NotebookCords.reaches(charger, pos)) {
            player.displayClientMessage(GameText.component(NotebookTexts.CORD_TOO_FAR), true);
        } else if (!state.getValue(CHARGES)) {
            player.displayClientMessage(GameText.component(NotebookTexts.CORD_NO_PORT), true);
        } else {
            brick.plug(pos);
            player.displayClientMessage(GameText.component(NotebookTexts.CORD_PLUGGED.with(model.name())), true);
        }
    }

    /* Whether {@code hit} is on the plate of the dock a notebook in {@code state} stands on, under the notebook. */
    private static boolean onDock(final BlockState state, final BlockPos pos, final BlockHitResult hit) {
        return docked(state) && (hit.getLocation().y - pos.getY()) * SIXTEENTHS < state.getValue(DOCK).height();
    }

    /*
     * The dock a notebook stood on stays where it stood once the notebook is picked up: set back the next tick, the
     * block being cleared now, or dropped there when something else has taken its place.
     */
    private static void leaveDock(final ServerLevel level, final BlockPos pos, final BlockState state) {
        final BlockState dock = Notebooks.dockBlock(state.getValue(DOCK)).defaultBlockState()
                .setValue(FACING, state.getValue(FACING));
        final BlockPos at = pos.immutable();
        level.getServer().tell(new TickTask(level.getServer().getTickCount() + 1, () -> {
            if (level.getBlockState(at).isAir()) {
                level.setBlock(at, dock, Block.UPDATE_ALL);
            } else {
                Block.popResource(level, at, new ItemStack(dock.getBlock()));
            }
        }));
    }

    /*
     * The network port behind it, the access line of its era and the older ones, its peripherals behind it, and the
     * power line, which only a dock under it takes.
     */
    private static FacePorts ports(final NotebookModel model) {
        return FacePorts.builder().port(FaceRule.BACK, DataLines.upTo(model.era(), DataLine.ACCESS))
                .port(FaceRule.BACK, PeripheralLine.of(model.era()))
                .port(FaceRule.BACK, SharedEnergy.LOW_VOLTAGE_LINE).build();
    }

    /*
     * Its base and its open lid as one box raised by {@code dock}'s plate and as far forward as its ports have it, with
     * the plate under it, facing north as drawn and turned for the other faces.
     */
    private static Map<Direction, VoxelShape> shapes(final NotebookShape shape, final NotebookDock dock) {
        final Map<Direction, VoxelShape> out = new EnumMap<>(Direction.class);
        final double halfWide = shape.width() / 2.0;
        final double halfDeep = shape.depth() / 2.0;
        final double raised = dock.height();
        for (final Direction facing : Direction.Plane.HORIZONTAL) {
            final boolean across = facing.getAxis() == Direction.Axis.X;
            final double x = across ? halfDeep : halfWide;
            final double z = across ? halfWide : halfDeep;
            final double forward = dock.forward((float) halfDeep);
            final double midX = 8.0 + facing.getStepX() * forward;
            final double midZ = 8.0 + facing.getStepZ() * forward;
            final VoxelShape notebook = Block.box(midX - x, raised, midZ - z, midX + x,
                    Math.min(16.0, raised + shape.height()), midZ + z);
            out.put(facing, dock == NotebookDock.NONE ? notebook : Shapes.or(notebook,
                    Block.box(DOCK_MARGIN, 0.0, DOCK_MARGIN, 16.0 - DOCK_MARGIN, raised, 16.0 - DOCK_MARGIN)));
        }
        return out;
    }
}
