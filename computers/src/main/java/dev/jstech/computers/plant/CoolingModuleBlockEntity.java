/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.plant;

import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.mainframe.IMainframeModule;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleChain;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.SideCovers;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.energy.EnergyStore;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.inventory.FaceEnergyStorage;
import dev.jstech.core.inventory.FaceFluidHandler;
import dev.jstech.core.inventory.FaceMode;
import dev.jstech.core.inventory.ItemFilter;
import dev.jstech.core.inventory.ProductFluidHandler;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.machine.MachineEnergy;
import dev.jstech.core.machine.MachineMenu;
import dev.jstech.core.machine.MachineSounds;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.core.machine.ProcessingInput;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * A Mainframe's Cooling Module at work (computers/docs/design/temperature.md, computers/docs/design/computers.md): a
 * coolant distribution unit against the cabinet's side, the Advanced's and the Exa's. The Mainframe's loop runs through
 * the module port, and each second its pumps carry the Mainframe's heat into the facility's water: for every kilowatt
 * the Mainframe draws, a millibucket of Cold Water comes in and leaves it hot, up to {@link #MOST_A_SECOND} (16 kW).
 * What it carries adds to the Mainframe's thermal budget. Its two water ports are flush on its roof, COLD in over its
 * front block and HOT out over its back one, as the plant's CDU has them; its energy at its back. Used, it shows its
 * machine screen, or takes the bucket of water in the hand into its COLD inlet.
 */
public class CoolingModuleBlockEntity extends ProcessingMachineBlockEntity implements IMainframeModule {

    private final IntField docked = fields().integer("DockedSides", 0).save().toClient();
    /* The side of its Mainframe its row runs along, by its ordinal; -1 docked nowhere. */
    private final IntField rowSide = fields().integer("RowSide", -1).save().toClient();
    private final SideCovers covers = new SideCovers(this);
    /* The watts it carried away in its last second, which its Mainframe's budget counts and its front shows. */
    private final IntField carried = fields().integer("Carried", 0).toClient();
    /* The watts the work it was last asked for would carry, which it does only while it is really at it. */
    private int moving;

    /** The most of the Mainframe's heat it carries a second, in millibuckets of water: 16 kW; an estimate. */
    public static final int MOST_A_SECOND = 16;
    /** What its pumps draw at full load, in watts; an estimate. */
    public static final int PUMP_WATTS = 500;
    /** The heat a millibucket of water carries in a second: a kilowatt, as everywhere in the plant. */
    public static final int WATTS_A_MILLIBUCKET = 1_000;
    /** What each of its two waters has room for, in millibuckets. */
    public static final int TANK = 2_000;
    private static final int TICKS = 20;
    private static final int INPUTS = 1;
    private static final int OUTPUTS = 1;
    private static final long STORE_SECONDS = 4;
    private static final Layout LAYOUT = new Layout(0, 0, 0, INPUTS, OUTPUTS, TANK);
    private static final int TOP = MainframeModuleStructure.HEIGHT - 1;
    /* Its pumps' hum, a running loop while they move water. */
    private static final MachineSounds SOUNDS = new MachineSounds(null, ComputingSounds.CDU_PUMPS, null);
    private static final Set<ResourceLocation> HOT = Set.of(CoolingWater.HOT_WATER.id());
    private static final Set<ResourceLocation> COLD = Set.of(CoolingWater.COLD_WATER.id());

    public CoolingModuleBlockEntity(final BlockPos pos, final BlockState state) {
        super(MainframeModules.COOLING_BE.get(), pos, state, LAYOUT, MachineEnergy.of(JsEnergy.ENERGY, JsEnergy.LOW,
                PUMP_WATTS * STORE_SECONDS, 2L * PUMP_WATTS / TICKS), PUMP_WATTS / TICKS);
    }

    /** The watts it carried away from its Mainframe in its last second, on either side. */
    public int carriedWatts() {
        return carried.get();
    }

    /** How much of its Hot Water it holds, or of its Cold Water, in millibuckets. */
    public int water(final boolean hot) {
        return (hot ? outputTank(0) : inputTank(0)).getFluidAmount();
    }

    /** Opens the window every machine has, with its switch, its redstone, who may use it, its fuse and its battery. */
    public void openControls(final ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new MachineMenu(id, inventory, this),
                getBlockState().getBlock().getName()), buf -> buf.writeBlockPos(worldPosition));
    }

    /**
     * The water port at {@code part}, one of its own blocks, on {@code side}: on its roof, COLD in over its front block
     * and HOT out over its back one; none elsewhere.
     */
    @Nullable
    public IFluidHandler waterPort(final BlockPos part, @Nullable final Direction side) {
        if (side != null && side != Direction.UP) {
            return null;
        }
        if (part.equals(MainframeModuleStructure.at(worldPosition, facing(), TOP, 0))) {
            return waterInlet();
        }
        return part.equals(MainframeModuleStructure.at(worldPosition, facing(), TOP, 1))
                ? port(fluidsOut(), FaceMode.OUT, HOT) : null;
    }

    /** Its two water ports, COLD in and HOT out. */
    @Override
    @Nullable
    public TextKey portName(final BlockPos part) {
        if (part.equals(MainframeModuleStructure.at(worldPosition, facing(), TOP, 0))) {
            return PlantTexts.COLD_INLET;
        }
        return part.equals(MainframeModuleStructure.at(worldPosition, facing(), TOP, 1)) ? PlantTexts.HOT_OUTLET
                : null;
    }

    /** Its energy's port, of J's Energy, on the back of its bottom back block, or none. */
    @Nullable
    public IEnergyPort energyClassPort(final BlockPos part, @Nullable final Direction side) {
        return powerEntry(part, side) ? power().portStore() : null;
    }

    /** The same port, as FE, for a cable of FE. */
    @Nullable
    public IEnergyStorage feEnergyPort(final BlockPos part, @Nullable final Direction side) {
        final EnergyStore store = power().portStore();
        if (!powerEntry(part, side) || store == null || !store.energy().acceptsFe()) {
            return null;
        }
        return new FaceEnergyStorage(store.asFe(), FaceMode.IN);
    }

    /* Its pumps draw energy unless the server lets the computers and the machines run free, as the plant's do. */
    @Override
    public boolean takesEnergy() {
        return ComputersServerConfig.drawEnergy();
    }

    @Override
    public MainframeStyle style() {
        return getBlockState().getBlock() instanceof MainframeModuleBlock block ? block.style()
                : MainframeStyle.ADVANCED;
    }

    @Override
    public MainframeModuleKind kind() {
        return MainframeModuleKind.COOLING;
    }

    @Override
    public BlockPos origin() {
        return worldPosition;
    }

    @Override
    public int dockedSides() {
        return docked.get();
    }

    @Override
    public void dock(final int sides, @Nullable final MainframeSide row) {
        final int side = row == null ? -1 : row.id();
        if (docked.get() != sides || rowSide.get() != side) {
            docked.set(sides);
            rowSide.set(side);
            setChanged();
            fields().syncToClients();
        }
    }

    @Override
    @Nullable
    public MainframeSide row() {
        final int side = rowSide.get();
        return side < 0 ? null : MainframeSide.byId(side);
    }

    @Override
    public SideCovers sideCovers() {
        return covers;
    }

    /** A bucket of water used on any of its blocks is poured into its COLD inlet; an empty hand opens its window. */
    @Override
    public ItemInteractionResult used(final ItemStack held, final BlockPos clicked, final Player player,
                                      final InteractionHand hand, final BlockHitResult hit) {
        final IFluidHandler inlet = waterInlet();
        if (inlet != null && WaterBuckets.holdsWater(held)) {
            return player instanceof ServerPlayer ? WaterBuckets.pour(player, hand, inlet)
                    : ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void spill(final ServerLevel level) {
        // The fuse and the battery in its protection bays.
        fields().broken(level, worldPosition);
    }

    /* Its pumps humming while they move water. */
    @Override
    protected MachineSounds sounds() {
        return SOUNDS;
    }

    /* A second's work: as much of the Mainframe's heat as its pumps, the Cold Water and the outlet's room allow. */
    @Override
    protected Optional<Processing> process(final Level level, final ProcessingInput held) {
        // One saved with plain water in it has it made Cold Water, which its inlet can then add to.
        final ProcessingInput input = PlantTanks.settle(this, held, INPUTS);
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        final int heat = mainframe == null || !mainframe.isRunning() ? 0
                : (int) Math.min(MOST_A_SECOND, Math.ceil(mainframe.lineWatts() / (double) WATTS_A_MILLIBUCKET));
        final int plant = PlantTanks.holding(input, CoolingWater.COLD.get());
        final int moved = Math.min(heat, Math.min(PlantTanks.amount(input, plant),
                PlantTanks.room(this, OUTPUTS, CoolingWater.HOT.get())));
        moving = Math.max(0, moved) * WATTS_A_MILLIBUCKET;
        if (moved <= 0) {
            return Optional.empty();
        }
        return Optional.of(new Processing(List.of(), List.of(new Take(plant, moved)), List.of(),
                List.of(new FluidStack(CoolingWater.HOT.get(), moved)), TICKS,
                PlantTanks.energyPerTick(PUMP_WATTS, moved, MOST_A_SECOND), List.of(), List.of(), List.of(),
                List.of()));
    }

    /*
     * What it carries is what its work of this tick moves, and nothing in a tick it did not work: switched off, held
     * by redstone, out of water, out of energy or with nowhere to put the hot water, its pumps stand still. Its
     * Mainframe is told when that changed, so its budget is worked out again.
     */
    @Override
    protected void settled(final ServerLevel level, final MachineStatus status) {
        super.settled(level, status);
        final int watts = status == MachineStatus.WORKING ? moving : 0;
        if (carried.get() != watts) {
            carried.set(watts);
            fields().syncToClients();
            final AbstractModularCabinetBlockEntity mainframe = mainframe();
            if (mainframe != null) {
                mainframe.moduleCoolingChanged();
            }
        }
    }

    /* The Mainframe its row docks it on, while it is loaded; none docked nowhere. */
    @Nullable
    private AbstractModularCabinetBlockEntity mainframe() {
        if (level == null || docked.get() == 0) {
            return null;
        }
        final MainframeModuleChain.Docking docking = MainframeModuleChain.dockingOf(level, worldPosition, facing(),
                style());
        return docking != null && Loaded.blockEntity(level, docking.mainframe())
                instanceof AbstractModularCabinetBlockEntity cabinet ? cabinet : null;
    }

    /* Its COLD inlet, which takes plain water as Cold Water, as every COLD inlet does: how a loop is first filled. */
    @Nullable
    private IFluidHandler waterInlet() {
        final IFluidHandler cold = port(fluidsIn(), FaceMode.IN, COLD);
        return cold == null ? null : new ColdInlet(cold);
    }

    private boolean powerEntry(final BlockPos part, @Nullable final Direction side) {
        return (side == null || side == facing().getOpposite())
                && part.equals(MainframeModuleStructure.at(worldPosition, facing(), 0, 1));
    }

    private Direction facing() {
        return getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)
                ? getBlockState().getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
    }

    private static @Nullable IFluidHandler port(final @Nullable IFluidHandler tanks, final FaceMode mode,
                                                final Set<ResourceLocation> products) {
        return tanks == null ? null : new ProductFluidHandler(new FaceFluidHandler(tanks, mode, ItemFilter.EVERYTHING),
                products);
    }
}
