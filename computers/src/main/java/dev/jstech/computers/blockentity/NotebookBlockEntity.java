/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.RamForm;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.hardware.WifiCardSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.host.NotebookId;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.item.FormworkCardItem;
import dev.jstech.computers.item.NotebookBatteryItem;
import dev.jstech.computers.notebook.FormworkPort;
import dev.jstech.computers.notebook.NotebookBatteryWear;
import dev.jstech.computers.notebook.NotebookMachines;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.computers.notebook.NotebookParts;
import dev.jstech.computers.notebook.PowerMode;
import dev.jstech.computers.os.SolderedParts;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.persistence.Identity;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * A notebook's machine (computers/docs/design/computers.md): a Personal Computer in its role, its own screen as an
 * all-in-one is, built on its own board with its processor, graphics and whatever else of it soldered, its memory and
 * disks in the seats it has, and a battery in its own seat. It goes by its notebook's identity, carried or on a desk:
 * standing on a desk it is the block's; carried, it stands in no block, follows whoever carries it and is ticked by
 * them ({@link NotebookMachines}). With its lid closed it sleeps, every window kept.
 */
@TextHolder
public class NotebookBlockEntity extends PersonalComputerBlockEntity {

    /* The notebook it is, which its screens and records go by wherever it is; its item carries the same. */
    private final ValueField<UUID> notebook = fields().value("Notebook", UUIDUtil.CODEC, NO_NOTEBOOK).save()
            .toClient();
    /* Whether its lid is open: closed, it sleeps, its windows kept, its glass dark. */
    private final ValueField<Boolean> lidOpen = fields().value("LidOpen", Codec.BOOL, true).save().toClient();
    /* Whether, its lid closed on a dock, it runs on with its picture on the dock's monitors, or sleeps. */
    private final ValueField<Boolean> drivesDisplaysClosed = fields().value("LidClosedDisplays", Codec.BOOL, true)
            .save().toClient();
    /* Whether its line brought it energy this tick, so its battery charges: its BATT lamp. */
    private final ValueField<Boolean> onLine = fields().value("OnLine", Codec.BOOL, false).toClient();
    /* How its system spends the battery, and how long the battery lasts at that, in minutes, for its own screens. */
    private final ValueField<String> powerMode = fields().value("PowerMode", Codec.STRING, PowerMode.BALANCED.id())
            .toClient();
    private final ValueField<Integer> minutesLeft = fields().value("MinutesLeft", Codec.INT, 0).toClient();
    /* Its battery's seat, which every notebook has, taking a battery of its era. */
    private final FieldItemHandler battery = fields().items("Battery", 1).save().toClient()
            .accepts((slot, stack) -> stack.getItem() instanceof NotebookBatteryItem item
                    && item.era().equals(model().era()));
    /* A Formwork's four expansion bays, each a port on its side; none on any other notebook. */
    private final FieldItemHandler bays = fields().items("Bays", NotebookParts.EXPANSION_BAYS).save()
            .accepts((slot, stack) -> stack.getItem() instanceof FormworkCardItem
                    && slot < NotebookParts.expansionBays(model()))
            .onChange(slot -> refreshPorts());
    /* Whether its block has been told, since it was loaded, which ports its cards give it. */
    private boolean portsShown;
    /* While it is carried, who carries it and where they stand; null for one on a desk. */
    @Nullable
    private UUID carrier;
    private BlockPos carriedAt = BlockPos.ZERO;
    /* The parts soldered in it, worked out once from its notebook. */
    @Nullable
    private BuiltInParts soldered;
    /* The game time it was last ticked by whoever carries it, so a stack seen twice in a tick runs it once. */
    private long carriedTick = Long.MIN_VALUE;
    /* Whether it has gone to sleep and left its network, which it joins again on its first tick awake. */
    private boolean asleep;

    /* The identity of a notebook not yet given one. */
    private static final UUID NO_NOTEBOOK = new UUID(0L, 0L);
    private static final TextKey SYSTEM_BOARD = TextKey.of("jsc.notebook.system_board", "%s system board");
    private static final TextKey CHARGER = TextKey.of("jsc.notebook.charger", "%s W charger");
    private static final int PERMILLE = 1_000;
    /* How often what its battery lasts is worked out anew, in ticks. */
    private static final int LASTS_EVERY = 20;

    public NotebookBlockEntity(final BlockPos pos, final BlockState state) {
        super(Notebooks.NOTEBOOK_BE.get(), pos, state);
    }

    /** The machine of a notebook of {@code state}'s block carried in {@code level}, standing in no block. */
    public static NotebookBlockEntity carried(final BlockState state, final Level level) {
        final NotebookBlockEntity machine = new NotebookBlockEntity(BlockPos.ZERO, state);
        machine.setLevel(level);
        return machine;
    }

    /**
     * A notebook on a desk, or carried, ticks as a Personal Computer does while its lid is open; closed, it sleeps,
     * unless it stands on a dock, where it runs on with its picture on the dock's monitors. Going to sleep it leaves its
     * network, as a sleeping notebook's network does, so the network never counts on one carried out of its reach; its
     * first tick awake joins it again.
     */
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final NotebookBlockEntity notebook) {
        if (!notebook.portsShown) {
            notebook.portsShown = true;
            notebook.refreshPorts();
        }
        if (notebook.carrier == null && level instanceof ServerLevel server) {
            // One copied with its desk is told from the one it was copied from before either is read, asleep too.
            notebook.partFromCarried();
            notebook.settleIdentities(server);
            NotebookMachines.placed(notebook);
        }
        if (notebook.awake()) {
            notebook.asleep = false;
            PersonalComputerBlockEntity.serverTick(level, pos, state, notebook);
        } else if (level instanceof ServerLevel server) {
            if (!notebook.asleep) {
                notebook.asleep = true;
                notebook.leaveNetwork(server);
                // Asleep it is silent: its song waits where it had got to, and whatever else held a voice stops.
                if (notebook.musicPlayer().playing(server)) {
                    notebook.musicPlayer().pause(server);
                }
                notebook.voices().silence(server);
            }
            // Asleep on a dock it still charges, from the dock's line.
            if (notebook.docked()) {
                notebook.chargeAsleep();
            }
            // Asleep it makes no heat, and cools.
            notebook.coolAtRest(server);
        }
    }

    /** Whether it runs: its lid open, or closed on a dock that it is set to drive the monitors of. */
    public boolean awake() {
        return lidOpen() || docked() && drivesDisplaysClosed();
    }

    /** Whether, its lid closed on a dock, it runs on with its picture on the dock's monitors. */
    public boolean drivesDisplaysClosed() {
        return Boolean.TRUE.equals(drivesDisplaysClosed.get());
    }

    /** Sets whether, its lid closed on a dock, it runs on with its picture on the dock's monitors or sleeps. */
    public void setDrivesDisplaysClosed(final boolean drives) {
        drivesDisplaysClosed.set(drives);
    }

    /** Which notebook it is. */
    public NotebookModel model() {
        return ((NotebookBlock) getBlockState().getBlock()).model();
    }

    @Override
    public SolderedParts solderedParts() {
        final NotebookModel model = model();
        return new SolderedParts(SYSTEM_BOARD.with(model.name()), Text.literal(model.processor().name()),
                Text.literal(model.graphics().name()), CHARGER.with(NotebookParts.chargerWatts(model.era())));
    }

    /** Its notebook's identity, or null before it was given one. */
    @Nullable
    public NotebookId notebookId() {
        final UUID id = notebook.get();
        return NO_NOTEBOOK.equals(id) ? null : new NotebookId(id);
    }

    /** Gives it the identity of {@code id}'s notebook, which it goes by from now on. */
    public void identify(final NotebookId id) {
        notebook.set(id.value());
    }

    /** Its notebook's address, by which every screen and record of it finds it wherever it is. */
    @Override
    public IHostAddress hostAddress() {
        final NotebookId id = notebookId();
        return id == null ? super.hostAddress() : IHostAddress.of(id);
    }

    /** Where it is: its block on a desk, or where whoever carries it stands. */
    @Override
    public BlockPos getBlockPos() {
        return carrier != null ? carriedAt : super.getBlockPos();
    }

    /** Its glass, as the windows opened on it find it: its block on a desk, its notebook in a hand. */
    @Override
    public IHostAddress screenAddress() {
        return carrier != null ? hostAddress() : super.screenAddress();
    }

    /** Whether it is carried, standing in no block. */
    public boolean isCarried() {
        return carrier != null;
    }

    /** Who carries it now, or null for one on a desk. */
    @Nullable
    public UUID carrier() {
        return carrier;
    }

    /**
     * {@code player} carries it this tick: it follows them, into their level too. Answers whether it has not been
     * ticked yet this tick, so whoever carries it ticks it once.
     */
    public boolean carriedBy(final Player player) {
        carrier = player.getUUID();
        carriedAt = player.blockPosition();
        if (level != player.level()) {
            // Into another level, it leaves the network it was on in the one it left.
            if (level instanceof ServerLevel left) {
                leaveNetwork(left);
            }
            setLevel(player.level());
        }
        final long now = player.level().getGameTime();
        if (carriedTick == now) {
            return false;
        }
        carriedTick = now;
        return true;
    }

    /** Whether its lid is open. */
    public boolean lidOpen() {
        return Boolean.TRUE.equals(lidOpen.get());
    }

    /** Opens its lid, waking it, or closes it, putting it to sleep with every window kept. */
    public void setLidOpen(final boolean open) {
        lidOpen.set(open);
    }

    /** Presses the power key over its keyboard when it is off, as whoever sits down at an open one does. */
    public void wakeAtItsKeyboard() {
        if (!isManualOn()) {
            togglePower();
        }
    }

    /** Its battery's seat. */
    public FieldItemHandler batterySeat() {
        return battery;
    }

    /** The battery in its seat, or an empty stack. */
    public ItemStack battery() {
        return battery.getStackInSlot(0);
    }

    /** A Formwork's expansion bays. */
    public FieldItemHandler bays() {
        return bays;
    }

    /**
     * Whether it has a port that does what {@code does} asks: every notebook but a Formwork has its ports built in; a
     * Formwork has those of the cards in its bays alone.
     */
    public boolean hasPort(final Predicate<FormworkPort> does) {
        if (NotebookParts.expansionBays(model()) == 0) {
            return true;
        }
        for (int i = 0; i < bays.getSlots(); i++) {
            if (bays.getStackInSlot(i).getItem() instanceof FormworkCardItem card && does.test(card.port())) {
                return true;
            }
        }
        return false;
    }

    /** Whether it stands on a dock; one carried stands on none. */
    public boolean docked() {
        return carrier == null && NotebookBlock.docked(getBlockState());
    }

    /** Its energy port as the dock under it offers it, behind it, while it has a port to charge by; else nothing. */
    @Nullable
    public IEnergyPort dockEnergy(@Nullable final Direction side) {
        final BlockState state = getBlockState();
        return docked() && state.getValue(NotebookBlock.CHARGES) && side == NotebookBlock.back(state)
                ? energyPort() : null;
    }

    /** What the game's FE capability sees of the same, while the series speaks FE. */
    @Nullable
    public IEnergyStorage dockFeEnergy(@Nullable final Direction side) {
        return dockEnergy(side) != null ? feEnergy() : null;
    }

    /**
     * Its charger gives it {@code joules} this tick: awake, they come into its line, which runs it and charges its
     * battery; asleep, they go to the battery itself. Answers how many it took.
     */
    public long chargeBy(final long joules) {
        if (awake()) {
            return energyPort().receive(joules, false);
        }
        final long taken = NotebookBattery.topUp(battery(), model().batteryWh(), joules);
        if (taken > 0L) {
            setChanged();
        }
        return taken;
    }

    /** Whether its line brings it energy, so it runs on the line and its battery charges, not on its battery. */
    public boolean onLine() {
        return Boolean.TRUE.equals(onLine.get());
    }

    /** Its battery's charge, from nothing to all, as its readout and its tray show it; nothing with no battery in. */
    public double batteryShare() {
        return battery().isEmpty() ? 0.0 : NotebookBattery.fullness(battery()) / (double) NotebookBatteryWear.FULL;
    }

    /** How its battery stands, as its system tells it: none with no battery in its seat. Read on either side. */
    public UpsReading batteryReading() {
        return battery().isEmpty() ? UpsReading.NONE : new UpsReading(onLine() ? UpsReading.Mode.ON_LINE
                : UpsReading.Mode.ON_BATTERY, (int) Math.round(batteryShare() * PERMILLE), minutesLeft.get());
    }

    /** How its system spends the battery. Read on either side. */
    public PowerMode powerMode() {
        final PowerMode mode = PowerMode.of(powerMode.get());
        return mode == null ? PowerMode.BALANCED : mode;
    }

    /** The share of its clock it works at: what its heat leaves it, as its power mode has it. */
    @Override
    public double heatClock() {
        return super.heatClock() * powerMode().clock();
    }

    /** Leaves the network it is on in {@code level}: asleep, put away, or carried out of that level. */
    public void leaveNetwork(final ServerLevel level) {
        attachment().leave(level);
    }

    /** Ticks it once for whoever carries it, in their level. */
    public void tickCarried(final ServerLevel level) {
        serverTick(level, getBlockPos(), getBlockState(), this);
    }

    /** The game time whoever carries it last ticked it. */
    public long carriedTick() {
        return carriedTick;
    }

    /** Puts into its seats the parts it comes with from the factory, as a notebook never used has. */
    public void fitAtFactory() {
        NotebookFitting.fit(this);
    }

    /** The whole notebook as an item: its machine is kept by its identity, which the item carries. */
    @Override
    public ItemStack asItem() {
        final ItemStack item = new ItemStack(getBlockState().getBlock());
        final NotebookId id = notebookId();
        if (id != null) {
            item.set(ComputingComponents.NOTEBOOK_ID.get(), id.value());
        }
        return item;
    }

    @Override
    public void setChanged() {
        // Carried, it stands in no chunk: its keeper saves it.
        if (carrier != null) {
            NotebookMachines.changed(this);
            return;
        }
        super.setChanged();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (carrier == null) {
            NotebookMachines.placed(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        NotebookMachines.removed(this);
    }

    /**
     * A disk seat takes a disk of its kind (a hard disk's seat a hard disk, an M.2 seat an NVMe drive), and the Wi-Fi
     * card's seat a Wi-Fi card.
     */
    @Override
    public boolean isValidForSlot(final int slot, final ItemStack stack) {
        if (slot >= layout().pcieStart() && slot < layout().pcieStart() + layout().pcieCount()) {
            return HardwareRegistry.card(stack) instanceof WifiCardSpec;
        }
        final int seat = slot - layout().diskStart();
        if (seat < 0 || seat >= layout().diskCount()) {
            return super.isValidForSlot(slot, stack);
        }
        final DiskSpec disk = HardwareRegistry.disk(stack);
        final List<StorageTier> seats = NotebookParts.seatTiers(model());
        return disk != null && seat < seats.size() && disk.tier() == seats.get(seat);
    }

    @Override
    protected void ownIdentities(final List<Identity> into) {
        super.ownIdentities(into);
        final NotebookId id = notebookId();
        if (id != null) {
            into.add(new Identity(MachineIdentities.NOTEBOOK, id.value()));
        }
    }

    /** It is a copy of a notebook that is elsewhere: it goes by an identity of its own from now on. */
    @Override
    protected void becomeItsOwn() {
        NotebookMachines.removed(this);
        identify(NotebookId.random());
        super.becomeItsOwn();
        NotebookMachines.placed(this);
    }

    /** A memory seat takes a SO-DIMM of the generation its board takes, of any age. */
    @Override
    protected boolean isValidRam(final ItemStack stack) {
        final RamSpec ram = HardwareRegistry.ram(stack);
        return ram != null && ram.form() == RamForm.SO_DIMM
                && builtInParts().board().acceptedRam().contains(ram.generation());
    }

    /*
     * A player's game puts the block down before the server says which notebook it is, and the server may say it is
     * another later: it is found by the identity it has now, and by no other, in place of the picture of it carried.
     */
    @Override
    protected void afterClientUpdate() {
        super.afterClientUpdate();
        if (carrier == null && !isRemoved()) {
            NotebookMachines.placed(this);
        }
    }

    /* A carried notebook is in no block, so only its carrier says where it is: one on a desk by its name is a copy. */
    private void partFromCarried() {
        final NotebookId id = notebookId();
        if (id != null && NotebookMachines.isCarried(id)) {
            becomeItsOwn();
        }
    }

    /* Carried, it shows its glass in the hand, not on a block. */
    @Override
    protected boolean faceInWorld() {
        return carrier == null;
    }

    /*
     * Tells its block which ports it has, so the cables behind it take only what it has a port for: every notebook all
     * of them; a Formwork those its cards give it, a dock's network through a USB-C card.
     */
    private void refreshPorts() {
        if (!(level instanceof ServerLevel) || carrier != null
                || !(getBlockState().getBlock() instanceof NotebookBlock)) {
            return;
        }
        final BlockState state = getBlockState();
        final boolean docked = NotebookBlock.docked(state);
        final BlockState wanted = state.setValue(NotebookBlock.CHARGES, hasPort(FormworkPort::charges))
                .setValue(NotebookBlock.PERIPHERALS, hasPort(FormworkPort::peripherals))
                .setValue(NotebookBlock.NETWORK, hasPort(FormworkPort::network)
                        || docked && hasPort(FormworkPort::dock));
        if (wanted != state) {
            level.setBlock(getBlockPos(), wanted, Block.UPDATE_ALL);
        }
    }

    @Override
    BuiltInParts builtInParts() {
        if (soldered == null) {
            final NotebookModel model = model();
            // Its soldered disks are disks in seats no hand reaches, where the system keeps its files: none built in.
            soldered = new BuiltInParts(NotebookParts.board(model), NotebookParts.supply(model),
                    List.of(NotebookParts.processor(model)), List.of(NotebookParts.graphics(model)),
                    NotebookParts.solderedMemory(model), List.of());
        }
        return soldered;
    }

    @Override
    void feedFromBattery(final IUpsLine line, final double watts) {
        NotebookBattery.carry(battery(), model().batteryWh(), line, watts);
    }

    @Override
    int fullDraw(final ComputerBuild build) {
        return (int) Math.round(super.fullDraw(build) * powerMode().watts());
    }

    @Override
    void chargeBattery(final IUpsLine line, final double watts) {
        onLine.set(line.fed());
        powerMode.set(console().settings().powerMode().id());
        if (level != null && level.getGameTime() % LASTS_EVERY == 0L) {
            minutesLeft.set((int) Math.min(Integer.MAX_VALUE, UpsRating.minutesLeft(NotebookBatteryWear.joules(
                    NotebookBattery.fullness(battery()), NotebookBattery.capacity(battery(), model().batteryWh())),
                    watts)));
        }
        NotebookBattery.recharge(battery(), model().batteryWh(), NotebookParts.chargerWatts(model().era()), line,
                watts);
    }
}
