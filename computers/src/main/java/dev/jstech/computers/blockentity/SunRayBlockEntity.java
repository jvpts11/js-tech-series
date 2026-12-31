/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.monitor.IScreen;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.boot.NetworkAddresses;
import dev.jstech.computers.os.sunray.SunRayServers;
import dev.jstech.computers.registry.ComputingComponents;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A Sun Ray desktop unit (computers/docs/design/operating-systems.md): the card in it, if any, and the server it last
 * found on its network. It holds no session of its own: with a card in, it is the glass of the card's session on the
 * Sun Ray server, as a monitor is the glass of its computer.
 */
public class SunRayBlockEntity extends BlockEntity implements IScreen {

    private ItemStack card = ItemStack.EMPTY;
    /* The server it last found, packed; 0 for none. */
    private long serverPos;

    private static final String CARD_KEY = "Card";
    private static final String SERVER_KEY = "Server";

    public SunRayBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.SUN_RAY_BE.get(), pos, state);
    }

    /** The card in the unit, empty for none. */
    public ItemStack card() {
        return card;
    }

    /** The number of the card in the unit, or null for none. */
    @Nullable
    public UUID cardId() {
        return card.isEmpty() ? null : card.get(ComputingComponents.SMART_CARD_ID.get());
    }

    /** Puts {@code inserted} in the unit, as the card goes into its slot. */
    public void insert(final ItemStack inserted) {
        this.card = inserted.copyWithCount(1);
        setChanged();
    }

    /** Takes the card out, answering it. */
    public ItemStack eject() {
        final ItemStack out = card;
        card = ItemStack.EMPTY;
        setChanged();
        return out;
    }

    /** The unit's name as its server lists it: sunray- and the last digits of its hardware address. */
    public String unitName() {
        return "sunray-" + ethernet().substring(6).toLowerCase(Locale.ROOT);
    }

    /** The unit's hardware address, twelve hex digits as utwho shows it, which Sun's own begin with 080020. */
    public String ethernet() {
        // A card's address is written in spaced pairs ("52 54 00 3A 91 0C"): its last three take Sun's prefix.
        return "080020" + NetworkAddresses.card(getBlockPos().asLong()).replace(" ", "").substring(6);
    }

    /** The Sun Ray server of its network, found again now, which it remembers. */
    @Nullable
    public IOsHost findServer() {
        if (!(level instanceof ServerLevel server)) {
            return null;
        }
        final Direction back = getBlockState().getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        final IOsHost found = SunRayServers.serverFor(server, getBlockPos(), back).orElse(null);
        // Remembered by the block its screens name it by: its own, or, for a server in a cabinet, the cabinet's.
        final BlockEntity block = found == null ? null : found.block();
        final long pos = block == null ? 0L : block.getBlockPos().asLong();
        if (pos != serverPos) {
            serverPos = pos;
            setChanged();
        }
        return found;
    }

    @Override
    public boolean lit() {
        return !card.isEmpty();
    }

    @Override
    public IHostAddress shownMachine() {
        return serverPos == 0L ? IHostAddress.of(getBlockPos()) : IHostAddress.of(BlockPos.of(serverPos));
    }

    @Override
    public boolean shows(final IHostAddress machine) {
        return !card.isEmpty() && serverPos != 0L && machine.equals(IHostAddress.of(BlockPos.of(serverPos)));
    }

    @Override
    public void setRemoteSession(@Nullable final IHostAddress machine) {
        // A unit shows its server's session and no other: there is nothing to switch it to.
    }

    @Override
    protected void saveAdditional(final CompoundTag tag, final HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!card.isEmpty()) {
            tag.put(CARD_KEY, card.save(registries));
        }
        tag.putLong(SERVER_KEY, serverPos);
    }

    @Override
    protected void loadAdditional(final CompoundTag tag, final HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        card = tag.contains(CARD_KEY) ? ItemStack.parseOptional(registries, tag.getCompound(CARD_KEY))
                : ItemStack.EMPTY;
        serverPos = tag.getLong(SERVER_KEY);
    }
}
