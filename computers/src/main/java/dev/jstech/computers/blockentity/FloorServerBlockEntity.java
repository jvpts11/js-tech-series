/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.FloorServerBlock;
import dev.jstech.computers.hardware.FloorServer;
import dev.jstech.computers.hardware.FloorServers;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * A Floor Server (computers/docs/design/computers.md): one server standing on the floor in its own block, with the
 * machinery every server host shares. Its server is its own, built in its chassis at row 0 and never taken out; the
 * drives go in the bays of its front, the rows its chassis cables. Broken, it is given back whole, its server and its
 * drives inside its item, and placed again it is the same server.
 */
public class FloorServerBlockEntity extends AbstractServerHostBlockEntity {

    /**
     * The item in each slot of its server's hardware, air where there is none, told to the players who see it: it lies
     * open, so they see each part on its board.
     */
    private final ValueField<List<ResourceLocation>> parts =
            fields().value("ServerParts", ResourceLocation.CODEC.listOf(), List.of()).save().toClient();
    /* The hardware the record above was written from. */
    private @Nullable ItemContainerContents shown;

    /** The row its server stands at, the only one it has. */
    public static final int SERVER_ROW = 0;

    public FloorServerBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.FLOOR_SERVER_BE.get(), pos, state);
    }

    /** Which of the Floor Servers this is, by its block. */
    public FloorServer model() {
        return getBlockState().getBlock() instanceof FloorServerBlock floor ? floor.model() : FloorServers.STANDARD;
    }

    @Override
    public Era hostEra() {
        return model().era();
    }

    @Override
    public RackChassis.RackType rackType() {
        return RackChassis.RackType.FLOOR;
    }

    /** It seats nothing but its own server, which it is made with. */
    @Override
    public boolean acceptsChassis(final ItemStack stack) {
        return model().chassis().equals(ServerItem.chassisOf(stack));
    }

    /**
     * Puts a new server of its own in, when it holds none: a Floor Server always holds its server, which is built in it
     * rather than slid in, so no rail is heard.
     */
    public void ensureServer() {
        if (getServers().getStackInSlot(SERVER_ROW).isEmpty()) {
            final ItemStack server = new ItemStack(getBlockState().getBlock() instanceof FloorServerBlock floor
                    ? floor.machine() : ComputingModule.FLOOR_SERVER_MACHINE.get());
            quietly(() -> getServers().setStackInSlot(SERVER_ROW, server));
        }
    }

    /** Its server was changed in its assembly, where it stands: it is read afresh, as one put back in. */
    public void serverChanged() {
        reseat(SERVER_ROW);
    }

    /**
     * The whole Floor Server as an item, as it is given back when it breaks: its server and its drives inside, what its
     * system did since the world was last saved written onto the server first. Its programs end, as it loses its power.
     */
    public ItemStack asItem() {
        writeLastSession(SERVER_ROW);
        final ItemStack whole = new ItemStack(getBlockState().getBlock());
        whole.applyComponents(collectComponents());
        return whole;
    }

    @Override
    protected List<BlockPos> footprint(final BlockPos origin, final Direction facing) {
        return FloorServerBlock.FOOTPRINT.allPositions(origin, facing);
    }

    /* A Floor Server set by other means than a player's placing, by a command or a structure, gets its server here. */
    @Override
    protected void tickHost(final ServerLevel level) {
        ensureServer();
        showParts();
    }

    /** The id of the item in slot {@code slot} of its server's hardware, as the players who see it know it, or null. */
    public @Nullable ResourceLocation serverPart(final int slot) {
        final List<ResourceLocation> seen = parts.get();
        if (slot < 0 || slot >= seen.size()) {
            return null;
        }
        final ResourceLocation part = seen.get(slot);
        return part.equals(BuiltInRegistries.ITEM.getKey(Items.AIR)) ? null : part;
    }

    /* Tells the players who see it the parts its server holds, when they are no longer the ones told last. */
    private void showParts() {
        final ItemContainerContents now = ServerItem.hardware(getServers().getStackInSlot(SERVER_ROW));
        if (now == shown) {
            return;
        }
        shown = now;
        final List<ResourceLocation> ids = new ArrayList<>(now.getSlots());
        for (int slot = 0; slot < now.getSlots(); slot++) {
            ids.add(BuiltInRegistries.ITEM.getKey(now.getStackInSlot(slot).getItem()));
        }
        if (!ids.equals(parts.get())) {
            parts.set(List.copyOf(ids));
        }
    }

    /*
     * Placed from its item, it stands with the server and the drives the item carries: the server first, then bays. The
     * game hands a block its item more than once as it is placed, and the drives go in the second time over themselves:
     * as drives moved with their array, since one that counted as pulled out would cost a stripe all it holds.
     */
    @Override
    protected void applyImplicitComponents(final DataComponentInput input) {
        super.applyImplicitComponents(input);
        final ItemContainerContents held = input.getOrDefault(ComputingComponents.ASSEMBLED_HARDWARE.get(),
                ItemContainerContents.EMPTY);
        if (held.getSlots() == 0) {
            return;
        }
        final ItemStack server = held.getStackInSlot(0).copy();
        quietly(() -> getServers().setStackInSlot(SERVER_ROW, server));
        final ItemStackHandler bays = getFrontSlots();
        reseating(() -> {
            for (int slot = 0; slot < bays.getSlots() && slot + 1 < held.getSlots(); slot++) {
                bays.setStackInSlot(slot, held.getStackInSlot(slot + 1).copy());
            }
        });
    }

    /* As an item, it carries its server and every bay's drive, the server first. */
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        final ItemStack server = getServers().getStackInSlot(SERVER_ROW);
        if (server.isEmpty()) {
            return;
        }
        final ItemStackHandler bays = getFrontSlots();
        final List<ItemStack> held = new ArrayList<>(bays.getSlots() + 1);
        held.add(server.copy());
        for (int slot = 0; slot < bays.getSlots(); slot++) {
            held.add(bays.getStackInSlot(slot).copy());
        }
        components.set(ComputingComponents.ASSEMBLED_HARDWARE.get(), ItemContainerContents.fromItems(held));
    }
}
