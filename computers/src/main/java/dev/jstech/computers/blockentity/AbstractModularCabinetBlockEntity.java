/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.database.IndexMemory;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleChain;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleRows;
import dev.jstech.computers.mainframe.SideCovers;
import dev.jstech.computers.plant.CoolingModuleBlockEntity;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.persistence.IIdentified;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A cabinet modules dock on along its sides (computers/docs/design/computers.md): a Mainframe, a Subframe or a WAN
 * Gateway Computer. What its modules hold is its own: their disks are more of its bays, their cards sit past its
 * board's slots, their discs and sticks are its drives, and what their cooling carries away counts in its budget.
 */
public abstract class AbstractModularCabinetBlockEntity extends AbstractCabinetComputerBlockEntity {

    private final MainframeModuleRows modules = new MainframeModuleRows(this);
    /* The sides with a row of modules, sent to the players so the cabinet's blanking covers there come off. */
    private final DerivedInt moduleSides = fields().derived("ModuleSides", modules::sides).toClient();
    private final SideCovers sideCovers = new SideCovers(this);

    /* No seat of the cabinet's own: a card asked about for a module's. */
    private static final int NO_SEAT = -1;
    /* What each kind of module that holds parts takes, as the cabinet would seat it itself. */
    private static final Map<MainframeModuleKind, BiPredicate<AbstractModularCabinetBlockEntity, ItemStack>>
            MODULE_PARTS = new EnumMap<>(Map.of(
                    MainframeModuleKind.STORAGE, AbstractModularCabinetBlockEntity::acceptsDisk,
                    MainframeModuleKind.CARD_EXPANSION, AbstractModularCabinetBlockEntity::takesModuleCard,
                    MainframeModuleKind.MEMORY_EXPANSION, AbstractModularCabinetBlockEntity::isValidRam));

    protected AbstractModularCabinetBlockEntity(final BlockEntityType<?> type, final BlockPos pos,
                                                final BlockState state) {
        super(type, pos, state);
    }

    /** The modules docked along its sides. */
    public MainframeModuleRows modules() {
        return modules;
    }

    /** A module came or went along one of its sides: its rows are walked again on the next tick. */
    public void modulesChanged() {
        modules.changed();
    }

    /** What one of its modules holds changed: its build is worked out again. */
    public void moduleHardwareChanged() {
        frontDisksChanged();
    }

    /** A disc or a stick came or went in one of its I/O Modules, or a disk there was written to; its build stands. */
    public void moduleMediaChanged() {
        // What was put in may be a copy of one in another drive, which it is told apart from.
        identitiesChanged();
    }

    /** What one of its Cooling Modules carries away changed: its thermal budget is worked out again. */
    public void moduleCoolingChanged() {
        markBuildDirty();
    }

    /** The sides with a row of modules, as a mask of their bits, as the players see them. */
    public int moduleSides() {
        return moduleSides.getAsInt();
    }

    /** The covers over the module ports of its two sides. */
    public SideCovers sideCovers() {
        return sideCovers;
    }

    /**
     * Whether it is seen on a Console Module docked on its side rather than on a monitor plugged into it: every
     * cabinet that takes modules is, unless the server lets monitors be plugged straight into them.
     */
    public boolean seenOnItsConsole() {
        return MainframeModuleChain.styleOf(getBlockState()) != null && !ComputersServerConfig.monitorsOnCabinets();
    }

    /** No new monitor on a cabinet seen on its console; one plugged into it before stays until it is taken away. */
    @Override
    public boolean takesMore(final PortKind kind) {
        return super.takesMore(kind) && (kind != PortKind.VIDEO || !seenOnItsConsole());
    }

    /**
     * Whether a module of {@code kind} docked on it takes {@code stack}, as the cabinet would seat it itself: a disk
     * of its era or an older one, a card its board takes, memory its board takes.
     */
    public boolean acceptsModulePart(final MainframeModuleKind kind, final ItemStack stack) {
        final BiPredicate<AbstractModularCabinetBlockEntity, ItemStack> takes = MODULE_PARTS.get(kind);
        return takes != null && takes.test(this, stack);
    }

    /** Why a Card Expansion Module docked on it does not take {@code stack}, as one of its own seats would say it. */
    public TextKey moduleCardRefusal(final ItemStack stack) {
        return cardRefusal(stack, NO_SEAT);
    }

    /** The index it holds in its memory, weighed as last measured: nothing for a cabinet that holds none. */
    public IndexMemory.State indexMemory() {
        return IndexMemory.State.EMPTY;
    }

    /** What its four disks and its modules' disks hold, the store its file manager and the network's index read. */
    @Override
    public LocalStore localStore() {
        final List<MainframeModuleRows.DiskBay> bays = modules.diskBays();
        final List<ItemStack> disks = new ArrayList<>(DISK_SLOTS + bays.size());
        for (int i = 0; i < DISK_SLOTS; i++) {
            disks.add(getHardware().getStackInSlot(DISK_SLOTS_START + i));
        }
        for (final MainframeModuleRows.DiskBay bay : bays) {
            disks.add(bay.disk());
        }
        return new LocalStore(disks, () -> {
            setChanged();
            for (final MainframeModuleRows.DiskBay bay : bays) {
                bay.module().disksWritten();
            }
        });
    }

    /** With what it holds itself, the discs and sticks in its I/O Modules, each kept by its module's own block. */
    @Override
    public Map<Integer, IIdentified> identified() {
        final Map<Integer, IIdentified> out = super.identified();
        int first = MachineIdentities.FRONT_MEDIA;
        for (final IoModuleBlockEntity module : modules.of(IoModuleBlockEntity.class)) {
            final List<ItemStack> media = new ArrayList<>();
            for (int bay = 0; bay < IoModuleBlockEntity.BAYS; bay++) {
                // A disk in a hot-swap bay is one of the machine's disks already.
                media.add(module.kind(bay) == BayDriveSpec.Kind.HOT_SWAP ? ItemStack.EMPTY : module.held(bay));
            }
            for (int port = 0; port < IoModuleBlockEntity.PORTS; port++) {
                media.add(module.stick(port));
            }
            MachineIdentities.disks(out, media, first, module::setChanged);
            first += media.size();
        }
        return out;
    }

    /** Whether a Card Expansion Module docked on it takes {@code stack}: a card its board takes. */
    protected boolean takesModuleCard(final ItemStack stack) {
        return isValidPcieCard(stack);
    }

    /** Its rows walked again when a module came or went; what they hold then counts in its build. */
    protected final void tickModules(final ServerLevel level) {
        if (modules.tick(level)) {
            frontDisksChanged();
            fields().syncToClients();
        }
    }

    /** Lets its modules go, as the cabinet is broken. */
    protected final void releaseModules() {
        modules.release();
    }

    /** The watts its Cooling Modules carried away in their last second, which its thermal budget counts. */
    @Override
    protected int moduleCoolingWatts() {
        int watts = 0;
        for (final CoolingModuleBlockEntity cooling : modules.of(CoolingModuleBlockEntity.class)) {
            watts += cooling.carriedWatts();
        }
        return watts;
    }

    /** The disks in its modules' bays count as its own: its system sees each as a bay after the cabinet's four. */
    @Override
    protected int frontDiskSlots() {
        return modules.diskBays().size();
    }

    @Override
    protected ItemStack frontDisk(final int bay) {
        final List<MainframeModuleRows.DiskBay> bays = modules.diskBays();
        return bay >= 0 && bay < bays.size() ? bays.get(bay).disk() : ItemStack.EMPTY;
    }

    @Override
    protected void putFrontDisk(final int bay, final ItemStack stack) {
        final List<MainframeModuleRows.DiskBay> bays = modules.diskBays();
        if (bay >= 0 && bay < bays.size()) {
            bays.get(bay).module().putDisk(bays.get(bay).bay(), stack);
        }
    }

    /** Its modules' cards, behind each Card Expansion Module's switch, counted after the board's own. */
    @Override
    protected List<ItemStack> moduleCards() {
        return modules.cards();
    }
}
