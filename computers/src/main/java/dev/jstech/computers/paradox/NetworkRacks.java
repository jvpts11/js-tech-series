/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.paradox;

import dev.jstech.computers.backup.TapeLibrary;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.operation.payload.paradox.ParadoxNetworkPayload.Rack;
import dev.jstech.computers.operation.payload.paradox.ParadoxNetworkPayload.Row;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.rack.RackThermals;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/** The racks of a network row by row, for a drawing of its server room. */
public final class NetworkRacks {

    private NetworkRacks() {
    }

    public static List<Rack> of(final ServerLevel level, final NetworkUuid network) {
        return TapeLibrary.racksOf(level, network).stream().map(NetworkRacks::rack).toList();
    }

    private static Rack rack(final ServerRackBlockEntity rack) {
        final List<Row> rows = new ArrayList<>();
        for (final RackLayout.Unit unit : rack.mountedUnits()) {
            final ItemStack mounted = rack.getServers().getStackInSlot(unit.topU());
            final boolean cools = RackUnitItem.is(mounted, RackUnitItem.Kind.COOLING_UNIT);
            rows.add(new Row(unit.topU(), unit.heightU(), idOf(mounted), rack.hostnameOf(unit.topU()),
                    (int) Math.round(rack.drawnWatts(unit.topU())),
                    cools && mounted.getItem() instanceof RackUnitItem one
                            ? RackThermals.coolingUnitWatts(one.era()) : 0));
        }
        rows.sort(Comparator.comparingInt(Row::row));
        return new Rack(rack.customName(), rack.getBlockPos().asLong(),
                idOf(rack.getBlockState().getBlock().asItem().getDefaultInstance()), rack.thermalBudgetWatts(),
                rack.upsReading().minutesLeft(), rows);
    }

    private static String idOf(final ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }
}
