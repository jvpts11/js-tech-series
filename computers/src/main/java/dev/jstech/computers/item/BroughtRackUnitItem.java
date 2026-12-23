/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.machine.IRackUnitWork;
import dev.jstech.computers.api.machine.OwnRackUnit;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.RackUnitHost;
import dev.jstech.computers.machine.OpenComputer;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * A rack unit another mod brings (computers/docs/design/api.md): seated, drawn, powered and cooled as this mod's own
 * are, and doing on each tick of its rack what its mod says.
 */
@TextHolder
public final class BroughtRackUnitItem extends RackUnitItem {

    private final OwnRackUnit unit;

    private static final TextKey DRAWS = TextKey.of("item.jsc.rack_unit.draws", "Draws %s W while its bay is on");

    public BroughtRackUnitItem(final Properties properties, final OwnRackUnit unit) {
        super(properties, Kind.BROUGHT, unit.era());
        this.unit = unit;
    }

    @Override
    public int heightU() {
        return unit.face().heightU();
    }

    @Override
    public Kind face() {
        return unit.face().drawnAs();
    }

    @Override
    public boolean fitsAiRack() {
        return unit.aiRack();
    }

    @Override
    public int coolingWatts() {
        return unit.coolingWatts();
    }

    @Override
    public int watts() {
        return unit.watts();
    }

    /** Does what the mod says it does, seated at {@code row} of {@code rack}. */
    public void work(final ServerLevel level, final AbstractServerHostBlockEntity rack, final int row,
                     final ItemStack stack) {
        if (unit.work() != null) {
            unit.work().tick(new Seat(level, rack, row, stack));
        }
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        tooltip.add(GameText.component(unit.says()).withStyle(ChatFormatting.GRAY));
        if (unit.coolingWatts() > 0) {
            tooltip.add(GameText.component(COOLING_WATTS.with(unit.coolingWatts()))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        if (unit.watts() > 0) {
            tooltip.add(GameText.component(DRAWS.with(unit.watts())).withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(GameText.component(EQUIPMENT.with(heightU())).withStyle(ChatFormatting.DARK_GRAY));
        HardwareTooltip.appendEra(tooltip, era());
    }

    /** Where the unit is, for one tick. */
    private record Seat(ServerLevel level, AbstractServerHostBlockEntity host, int row, ItemStack stack)
            implements IRackUnitWork.ISeat {

        @Override
        public BlockPos rack() {
            return host.getBlockPos();
        }

        @Override
        public boolean on() {
            return host.bayPowerOn(row);
        }

        @Override
        public List<IComputer> computers() {
            return host.computerSlots().stream().map(slot -> OpenComputer.of(new RackUnitHost(host, slot)))
                    .flatMap(Optional::stream).toList();
        }

        @Override
        public void changed() {
            host.setChanged();
        }
    }
}
