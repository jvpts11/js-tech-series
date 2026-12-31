/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.crafting.PendingCraftOperation;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * The branches of an order a supercomputer has federated networks make, on their way: each made there and brought over
 * as it is made, holding a slot of the supercomputer's while it lasts. A branch that cannot be made there after all,
 * the network gone, switched off or short by then, is made here for what it still lacks, so sharing an order out
 * never loses it.
 */
@TextHolder
public final class BranchRuns {

    private static final TextKey HERE_ROW = TextKey.of("jsc.wan.branch.here", "%s, here instead of at %s");

    private final List<Branch> branches = new ArrayList<>();

    /**
     * Starts {@code shared}'s branches through the network {@code home}'s Mainframe runs, for {@code label}, all into
     * {@code into}: the order's own pool. In the log each says it is a part of {@code order}
     * ({@link FederatedSupply#partOf}).
     */
    public BranchRuns(final MainframeBlockEntity home, final List<FederatedSupply.Import> shared,
                      final IDataSink into, final String label, final String order) {
        for (final FederatedSupply.Import branch : shared) {
            branches.add(new Branch(home, branch, into, label, order));
        }
    }

    /** Carries every branch on. */
    public void tick() {
        branches.forEach(Branch::tick);
    }

    /** Whether any is still being made or on its way. */
    public boolean underWay() {
        for (final Branch branch : branches) {
            if (!branch.over) {
                return true;
            }
        }
        return false;
    }

    /** How much of {@code key} is still to come. */
    public long coming(final StorageKey key) {
        long coming = 0L;
        for (final Branch branch : branches) {
            if (!branch.over && branch.wanted.key().equals(key)) {
                coming += Math.max(0L, branch.wanted.amount() - branch.arrived);
            }
        }
        return coming;
    }

    /** How much of {@code key} has come so far. */
    public long arrived(final StorageKey key) {
        long arrived = 0L;
        for (final Branch branch : branches) {
            if (branch.wanted.key().equals(key)) {
                arrived += branch.arrived;
            }
        }
        return arrived;
    }

    /** Stops what is still on its way; what was on a line goes back where it came from. */
    public void cancel() {
        branches.forEach(Branch::cancel);
    }

    /** The order's rows for its branches: each as it is made at its network, and here when it fell to this one. */
    public List<OperationRecord.SubRow> rows() {
        final List<OperationRecord.SubRow> rows = new ArrayList<>();
        branches.forEach(branch -> branch.rows(rows));
        return rows;
    }

    private static final class Branch {

        private final UUID slot = UUID.randomUUID();
        private final MainframeBlockEntity home;
        private final FederatedSupply.Import wanted;
        private final IDataSink into;
        private final String label;
        private final FederatedSupply.Run there;
        /* Where the supercomputer it holds a slot of stands, or null when it holds none. */
        @Nullable
        private BlockPos supercomputer;
        /* The craft of what the far network could not make, here, or null while it needs none. */
        @Nullable
        private INetworkOperation here;
        private long arrived;
        private boolean over;

        private Branch(final MainframeBlockEntity home, final FederatedSupply.Import wanted, final IDataSink into,
                       final String label, final String order) {
            this.home = home;
            this.wanted = wanted;
            this.into = into;
            this.label = label;
            takeSlot();
            this.there = new FederatedSupply.Run(home, List.of(wanted), this::arrive, order);
        }

        private void tick() {
            if (over) {
                return;
            }
            if (here != null) {
                if (PendingCraftOperation.following(here).isDone()) {
                    end();
                }
                return;
            }
            there.tick();
            if (there.over()) {
                end();
            } else if (there.failure() != null) {
                makeHere();
            }
        }

        /* Has this network make what the far one did not, once; where nothing here can, the order goes without. */
        private void makeHere() {
            giveSlotBack();
            final long lacking = wanted.amount() - arrived;
            here = lacking <= 0L ? null : home.networkOperations().craft(CraftRequest.of(wanted.key(), lacking, true,
                    label, null));
            if (here == null) {
                over = true;
            } else {
                here.deliverResultTo(this::arrive);
            }
        }

        private long arrive(final StorageKey key, final long amount, final boolean simulate) {
            final long taken = into.insert(key, amount, simulate);
            if (!simulate && key.equals(wanted.key())) {
                arrived += taken;
            }
            return taken;
        }

        private void cancel() {
            if (over) {
                return;
            }
            there.cancel();
            if (here != null) {
                final INetworkOperation now = PendingCraftOperation.following(here);
                if (!now.isDone() && !home.cancelOperation(now.operationId())) {
                    now.cancel();
                }
            }
            end();
        }

        private void end() {
            over = true;
            giveSlotBack();
        }

        private void takeSlot() {
            final List<HbwInterfaceBlockEntity> ready = new ArrayList<>();
            for (final BlockPos pos : home.supercomputerPositions()) {
                if (home.getLevel() != null
                        && Loaded.blockEntity(home.getLevel(), pos) instanceof HbwInterfaceBlockEntity one
                        && one.clusterOnline()) {
                    ready.add(one);
                }
            }
            final HbwInterfaceBlockEntity least = NetworkCraftOperation.chooseLeastLoaded(ready);
            if (least != null && least.acquireCraftSlots(slot, 1) > 0) {
                supercomputer = least.getBlockPos();
            }
        }

        private void giveSlotBack() {
            if (supercomputer != null && home.getLevel() != null
                    && Loaded.blockEntity(home.getLevel(), supercomputer) instanceof HbwInterfaceBlockEntity one) {
                one.releaseCraftSlot(slot);
            }
            supercomputer = null;
        }

        private void rows(final List<OperationRecord.SubRow> rows) {
            rows.addAll(there.rows());
            if (here != null) {
                final OperationRecord made = PendingCraftOperation.following(here).toRecord();
                rows.add(new OperationRecord.SubRow(GameText.resolve(HERE_ROW.with(
                        wanted.key().displayName().getString(), wanted.source().name())), made.requested(),
                        made.moved(), !over ? OperationRecord.SubRow.SUB_STREAMING
                                : arrived >= wanted.amount() ? OperationRecord.SubRow.SUB_COMPLETED
                                : OperationRecord.SubRow.SUB_FAILED, OperationRecord.TYPE_CRAFT));
            }
        }
    }
}
