/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.engine.EngineRole;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.os.HostScope;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.SubframeNode;
import dev.jstech.core.util.BlockDrops;
import java.util.List;
import java.util.Optional;
import java.util.function.ToLongFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * The Subframe (computers/docs/design/computers.md): the Mainframe's software on a server's board, in a cabinet of its
 * own one block wide, made to lend its processors to the network's Mainframe from the moment it is put down. It
 * contests no network: it runs one only while its Mainframe is gone, and gives it back to the one that comes.
 *
 * <p>Beside the supply every computer has it takes a second one, which stands by: when the first fails or is pulled out
 * while the machine runs, the second goes into its place and nothing goes dark.
 *
 * <p>Its parts are behind its door, which stays as a hand or its window's switch left it, and stands open for as long
 * as somebody is at its assembly window. That window says the Mainframe it adds to and what it adds, and the
 * Operations of the network it works for.
 */
public class SubframeBlockEntity extends MainframeBlockEntity {

    /* The second supply, standing by. */
    private final FieldItemHandler spare = fields().items("SpareSupply", 1).save().toClient().slotLimit(1)
            .accepts((place, stack) -> isValidForSlot(PSU_SLOT, stack));
    /* What its assembly window shows of the Mainframe it lends to: its name, what it lends, what the network does. */
    private final ValueField<String> addsTo = fields().value("AssemblyAddsTo", Codec.STRING, "").toClient();
    private final DerivedInt inCharge = fields().derived("AssemblyInCharge",
            () -> engineRole() == EngineRole.ORCHESTRATOR).toMenu();
    private final DerivedInt lendsCapacity = fields().derived("AssemblyLends",
            () -> clamped(lent(SubframeNode::contributedCapacity))).toMenu();
    private final DerivedInt lendsQueues = fields().derived("AssemblyLendsQueues",
            () -> clamped(lent(SubframeNode::contributedQueues))).toMenu();
    private final DerivedInt networkPending = fields().derived("AssemblyNetworkPending",
            () -> clamped(ofItsNetwork(MainframeBlockEntity::pendingOps))).toMenu();
    private final DerivedInt networkRunning = fields().derived("AssemblyNetworkRunning",
            () -> clamped(ofItsNetwork(MainframeBlockEntity::runningOps))).toMenu();
    private final DerivedInt networkDone = fields().derived("AssemblyNetworkDone",
            () -> clamped(ofItsNetwork(MainframeBlockEntity::completedOps))).toMenu();
    /* How many are at its assembly window, on the server: the door stands open for them. */
    private int atTheWindow;
    /* How far open the door is seen, from shut to 1, and when it was last looked at, on the client. */
    private double swing;
    private double seenAt = NEVER;

    private static final double NEVER = -1.0;
    /* How long the door takes to open or to shut, in seconds. */
    private static final double SWING_SECONDS = 0.6;

    public SubframeBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.SUBFRAME_BE.get(), pos, state);
    }

    @Override
    public boolean madeToLend() {
        return true;
    }

    /** The place of the second supply. */
    public FieldItemHandler spare() {
        return spare;
    }

    /** The Mainframe it lends to, as the open window was last told; empty for none, and while it runs the network. */
    public String addsTo() {
        return addsTo.get();
    }

    /** Whether it runs the network itself, its Mainframe gone, as the open window was last told. */
    public boolean inCharge() {
        return inCharge.isSet();
    }

    /** What it lends of its capacity, in items per tick, as the open window was last told. */
    public int lendsCapacity() {
        return lendsCapacity.getAsInt();
    }

    /** How many queues it lends, as the open window was last told. */
    public int lendsQueues() {
        return lendsQueues.getAsInt();
    }

    /**
     * How far open its door is seen at {@code seconds} of the client's clock, 0 shut to 1: it swings rather than
     * jumps, and one seen for the first time stands as it is.
     */
    public float doorAt(final double seconds) {
        final double wanted = servicePanelOff() ? 1.0 : 0.0;
        if (seenAt == NEVER) {
            swing = wanted;
        } else {
            final double step = Math.max(0.0, seconds - seenAt) / SWING_SECONDS;
            swing = wanted > swing ? Math.min(wanted, swing + step) : Math.max(wanted, swing - step);
        }
        seenAt = seconds;
        return (float) Mth.smoothstep(swing);
    }

    /** Whether anything of its insides is seen past its door, as the door was last looked at. */
    public boolean doorAjar() {
        return swing > 0.0;
    }

    /** Its door swings out past its blocks. */
    @Override
    public AABB renderBox() {
        return super.renderBox().inflate(1.0);
    }

    /* Its window's strip counts the Operations of the network it works for, which its Mainframe runs. */
    @Override
    public int assemblyPendingOps() {
        return networkPending.getAsInt();
    }

    @Override
    public int assemblyRunningOps() {
        return networkRunning.getAsInt();
    }

    @Override
    public long assemblyCompletedOps() {
        return networkDone.getAsInt();
    }

    @Override
    public void windowOpened() {
        atTheWindow++;
    }

    @Override
    public void windowClosed() {
        atTheWindow = Math.max(0, atTheWindow - 1);
    }

    /* The second supply goes with it in its item, after its hardware. */
    @Override
    public List<IItemHandlerModifiable> partPlaces() {
        return List.of(getHardware(), spare);
    }

    @Override
    public boolean takesPart(final int at, final ItemStack stack) {
        return super.takesPart(at, stack) || at == getHardware().getSlots() && isValidForSlot(PSU_SLOT, stack);
    }

    @Override
    public void spillExtras(final ServerLevel server, final BlockPos at) {
        final ItemStack supply = spare.getStackInSlot(0);
        if (!supply.isEmpty()) {
            spare.setStackInSlot(0, ItemStack.EMPTY);
            BlockDrops.drop(server, at, supply);
        }
    }

    @Override
    protected boolean standsOpen() {
        return super.standsOpen() || atTheWindow > 0;
    }

    /* The Mainframe's name is worked out only while somebody is there to read it. */
    @Override
    protected void tickBootPhases(final ServerLevel server) {
        super.tickBootPhases(server);
        if (atTheWindow > 0) {
            final MainframeBlockEntity mainframe = engineRole() == EngineRole.SUBFRAME ? orchestrator() : null;
            addsTo.set(mainframe == null || mainframe.nodeUuid() == null ? "" : NetworkEvents.machineName(
                    mainframe.customName(), HostScope.MAINFRAME, mainframe.nodeUuid()));
        }
    }

    /*
     * The first supply pulled out of a machine that is on: the second goes in at once, and that change is told on. It
     * is asked for its switch, since with no supply it already makes no computer that runs.
     */
    @Override
    void hardwareChanged() {
        if (level != null && !level.isClientSide() && isManualOn() && spareReady()
                && getHardware().getStackInSlot(PSU_SLOT).isEmpty()) {
            putSpareIn(ItemStack.EMPTY);
            return;
        }
        super.hardwareChanged();
    }

    @Override
    boolean spareTakesOver() {
        if (!spareReady()) {
            return false;
        }
        putSpareIn(getHardware().getStackInSlot(PSU_SLOT).copy());
        return true;
    }

    private boolean spareReady() {
        final ItemStack supply = spare.getStackInSlot(0);
        return !supply.isEmpty() && !PsuConditions.failed(supply);
    }

    /* The second supply into the first's place, and {@code left}, what was there, into its own. */
    private void putSpareIn(final ItemStack left) {
        final ItemStack ready = spare.getStackInSlot(0).copy();
        spare.setStackInSlot(0, left);
        getHardware().setStackInSlot(PSU_SLOT, ready);
    }

    /* What {@code of} says of its share, as its Mainframe counts it: nothing without one that runs its engine. */
    private long lent(final ToLongFunction<SubframeNode> of) {
        final MainframeBlockEntity mainframe = orchestrator();
        if (mainframe == null || mainframe == this || !(level instanceof ServerLevel server)) {
            return 0L;
        }
        final ResourceLocation engine = mainframe.activeEngine();
        final Optional<SubframeNode> own = NetworkSystem.get(server).subframesOf(networkUuid()).stream()
                .filter(node -> node.nodeUuid().equals(nodeUuid())
                        && node.orchestratingMainframeUuid().isPresent()
                        && node.runsWith(engine == null ? SubframeNode.ANY_SOFTWARE : engine.toString()))
                .findFirst();
        return own.isPresent() ? of.applyAsLong(own.get()) : 0L;
    }

    /* What {@code of} says of the Mainframe that runs its network, itself while it does; 0 for none. */
    private long ofItsNetwork(final ToLongFunction<MainframeBlockEntity> of) {
        final MainframeBlockEntity mainframe = orchestrator();
        return mainframe == null ? 0L : of.applyAsLong(mainframe);
    }

    private static int clamped(final long value) {
        return (int) Math.min(Integer.MAX_VALUE, value);
    }
}
