/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.terminal;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.operation.DataHandoff;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.LocalStorageSnapshotPayload;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.operation.payload.TerminalDiskPrivacyPayload;
import dev.jstech.computers.operation.payload.TerminalLocalDepositPayload;
import dev.jstech.computers.operation.payload.TerminalLocalUploadPayload;
import dev.jstech.computers.operation.payload.TerminalLocalWithdrawPayload;
import dev.jstech.computers.storage.DataContainers;
import dev.jstech.computers.storage.DiskPrivacy;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.List;

import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;
import static dev.jstech.computers.operation.payload.terminal.MoveDestinations.gone;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.hostOf;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.inventoryRoomFor;
import static dev.jstech.computers.operation.payload.terminal.TerminalPayloads.sendSnapshot;

/**
 * The payloads that move items between a terminal's local storage, the player's inventory and the network.
 */
public final class TerminalLocalPayloads {

    private TerminalLocalPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        registrar.playToClient(LocalStorageSnapshotPayload.TYPE, LocalStorageSnapshotPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(TerminalLocalPayloads::handleLocalSnapshot));
        ComputerAccess.onHostMenu(registrar, TerminalLocalWithdrawPayload.TYPE,
                TerminalLocalWithdrawPayload.STREAM_CODEC,
                ComputerTerminalMenu.class, ComputerTerminalMenu::hostAddress, TerminalLocalWithdrawPayload::hostPos,
                TerminalLocalPayloads::handleLocalWithdraw);
        ComputerAccess.onHostMenu(registrar, TerminalDiskPrivacyPayload.TYPE, TerminalDiskPrivacyPayload.STREAM_CODEC,
                ComputerTerminalMenu.class, ComputerTerminalMenu::hostAddress, TerminalDiskPrivacyPayload::hostPos,
                TerminalLocalPayloads::handleDiskPrivacy);
        ComputerAccess.onHostMenu(registrar, TerminalLocalDepositPayload.TYPE,
                TerminalLocalDepositPayload.STREAM_CODEC,
                ComputerTerminalMenu.class, ComputerTerminalMenu::hostAddress, TerminalLocalDepositPayload::hostPos,
                TerminalLocalPayloads::handleLocalDeposit);
        ComputerAccess.onHostMenu(registrar, TerminalLocalUploadPayload.TYPE, TerminalLocalUploadPayload.STREAM_CODEC,
                ComputerTerminalMenu.class, ComputerTerminalMenu::hostAddress, TerminalLocalUploadPayload::hostPos,
                TerminalLocalPayloads::handleLocalUpload);
    }

    private static void handleLocalUpload(final TerminalLocalUploadPayload payload, final ComputerTerminalMenu menu,
                                          final ServerPlayer player, final ServerLevel level) {
        final IComputerTerminalHost host = hostOf(menu, payload.monitorPos(), level);
        if (host == null || host.networkUuid() == null || payload.quantity() <= 0L) {
            return;
        }
        final NetworkUuid net = host.networkUuid();
        final MainframeBlockEntity mainframe = resolveMainframe(level, net);
        if (mainframe == null) {
            return;
        }
        final StorageKey key = payload.key();
        /*
         * Take the items out of local storage and carry them in the Operation; whatever the network
         * cannot hold is returned to local storage when it settles, so nothing is ever lost.
         */
        final long taken = host.localStore().extract(key,
                Math.min(payload.quantity(), host.localStore().count(key)));
        if (taken <= 0L) {
            return;
        }
        final var op = mainframe.networkOperations().push(key, taken, "local");
        if (op == null) {
            host.localStore().insert(key, taken); // no live dispatcher: put it straight back
            return;
        }
        op.onSettle(() -> {
            final long leftover = op.leftover();
            // Who sent them, as they are in the world now: one who left is not there, and one who died is another.
            final ServerPlayer sender = level.getServer().getPlayerList().getPlayer(player.getUUID());
            if (leftover > 0L && key.isItem() && gone(host).getAsBoolean() && sender != null && sender.isAlive()) {
                // The machine was broken while its items were on their way: what came back goes to who sent them.
                for (long left = leftover; left > 0L; ) {
                    final int count = (int) Math.min(left, key.item().getDefaultMaxStackSize());
                    sender.getInventory().placeItemBackInInventory(key.stack(count));
                    left -= count;
                }
            } else if (leftover > 0L) {
                /*
                 * One filled up meanwhile takes back less of it, and one broken no liquid, nor items whose sender is
                 * not there to be handed them: the network keeps the rest.
                 */
                final long back = gone(host).getAsBoolean() ? 0L : host.localStore().insert(key, leftover);
                InTransit.giveBack(level, net, key, leftover - back);
            }
            if (sender != null) {
                dispatchLocalSnapshot(sender, host);
                sendSnapshot(sender, level, net);
            }
        });
    }

    private static void handleLocalSnapshot(final LocalStorageSnapshotPayload payload, final Player player) {
        if (player.containerMenu instanceof ComputerTerminalMenu menu) {
            menu.setLocalItems(payload.items());
            menu.setDiskPrivacy(payload.disks());
        }
    }

    public static void dispatchLocalSnapshot(final ServerPlayer player, final IComputerTerminalHost host) {
        final List<NetworkItemEntry> entries = NetworkItemEntry.ranked(host.localStore().view(), key -> List.of());
        /*
         * Per-disk privacy state for the Storage tab's slider; empty for a host with no slider, which
         * makes the Storage tab show the static "always public" badge instead of a control.
         */
        final List<LocalStorageSnapshotPayload.DiskInfo> disks = new ArrayList<>();
        if (host.storageHasSlider()) {
            final int count = Math.min(host.diskPrivacyDiskCount(), LocalStorageSnapshotPayload.MAX_DISKS);
            for (int i = 0; i < count; i++) {
                disks.add(new LocalStorageSnapshotPayload.DiskInfo(
                        host.diskPrivacyPermille(i), host.diskUsedWeight(i), host.diskCapacityWeight(i)));
            }
        }
        PacketDistributor.sendToPlayer(player, new LocalStorageSnapshotPayload(entries, disks));
    }

    private static void handleLocalWithdraw(final TerminalLocalWithdrawPayload payload,
                                            final ComputerTerminalMenu menu, final ServerPlayer player,
                                            final ServerLevel level) {
        final IComputerTerminalHost host = hostOf(menu, payload.monitorPos(), level);
        if (host == null || payload.quantity() <= 0L) {
            return;
        }
        final StorageKey key = payload.key();
        if (!key.isItem()) {
            return; // a fluid or chemical cannot be held in the inventory, withdraw it via an Export Bus
        }
        final int maxStack = Math.max(1, key.stack(1).getMaxStackSize());
        /*
         * Take only as much as the player's inventory can actually hold, so a "withdraw all" on a
         * huge stack never extracts more than fits, since items must never be destroyed by overflow.
         */
        final long want = Math.min(payload.quantity(), host.localStore().count(key));
        final long toWithdraw = Math.min(want, inventoryRoomFor(player, key, maxStack));
        if (toWithdraw <= 0L) {
            return;
        }
        long remaining = host.localStore().extract(key, toWithdraw);
        while (remaining > 0L) {
            final int batch = (int) Math.min(remaining, maxStack);
            final ItemStack out = key.stack(batch);
            player.getInventory().add(out); // mutates out to whatever did not fit
            final int placed = batch - out.getCount();
            remaining -= placed;
            if (placed <= 0) {
                break; // inventory unexpectedly full, return the remainder below
            }
        }
        if (remaining > 0L) {
            host.localStore().insert(key, remaining); // belt-and-braces: never lose the remainder
        }
        dispatchLocalSnapshot(player, host);
    }

    private static void handleDiskPrivacy(final TerminalDiskPrivacyPayload payload, final ComputerTerminalMenu menu,
                                          final ServerPlayer player, final ServerLevel level) {
        final IComputerTerminalHost host = hostOf(menu, payload.monitorPos(), level);
        if (host == null) {
            return;
        }
        /*
         * A Server or the Mainframe is always fully public: it carries no slider, so a privacy
         * write to one is a stale or spoofed packet. Warn lightly and ignore it.
         */
        if (!host.storageHasSlider()
                || !(host instanceof PersonalComputerBlockEntity pc)) {
            JsComputers.LOGGER.warn("Ignoring disk-privacy write to a host without a storage slider at {}",
                    payload.hostPos());
            return;
        }
        if (payload.diskIndex() < 0 || payload.diskIndex() >= pc.diskPrivacyDiskCount()) {
            return;
        }
        // Whitelist + clamp: only a value inside the valid per-mille range is ever applied.
        final int permille = DiskPrivacy
                .clampPermille(payload.permille());
        pc.setDiskPrivacy(payload.diskIndex(), permille); // a no-op + no counter bump if the slot has no disk
        // Refresh the owner's Storage tab so the readout reflects the authoritative value.
        dispatchLocalSnapshot(player, host);
    }

    private static void handleLocalDeposit(final TerminalLocalDepositPayload payload,
                                           final ComputerTerminalMenu menu, final ServerPlayer player,
                                           final ServerLevel level) {
        final IComputerTerminalHost host = hostOf(menu, payload.monitorPos(), level);
        if (host == null) {
            return;
        }
        final int idx = payload.slotIndex();
        final DataHandoff.ISource source = TerminalHosts.sourceOf(menu, player, idx,
                TerminalLocalDepositPayload.CURSOR, TerminalLocalDepositPayload.CURSOR_ONE);
        if (source == null) {
            return;
        }
        /*
         * A right-click hands over ONE: one item, or what a held container holds, and a held empty
         * container over a fluid or chemical entry fills from the disks instead. Left click and
         * shift-click deposit the stack as items, the way a chest takes them.
         */
        final boolean one = idx == TerminalLocalDepositPayload.CURSOR_ONE;
        final DataHandoff.Outcome outcome;
        if (one && payload.entry().isPresent() && DataContainers.canTake(source.get(), payload.entry().get())) {
            outcome = DataHandoff.fillFromLocalStore(host.localStore(), player, source, payload.entry().get());
        } else {
            outcome = DataHandoff.intoLocalStore(host.localStore(), player, source,
                    one ? 1 : source.get().getCount(), one);
        }
        if (outcome == DataHandoff.Outcome.DEPOSITED || outcome == DataHandoff.Outcome.FILLED) {
            dispatchLocalSnapshot(player, host);
        }
    }
}
