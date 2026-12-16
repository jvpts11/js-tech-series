/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.core.cable.CableItem;
import dev.jstech.core.grid.GridKind;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The console cable (computers/docs/design/computers.md): a short jumper from an I/O Module's peripheral port to the
 * video input of the Console Module beside it, in the same row. It goes in by using a peripheral cable on either port,
 * a length of cable spent, and comes out by using either with an empty hand while sneaking, the cable given back. Each
 * module keeps the side the jumper leaves it by, for its half of the cable to be drawn.
 */
@TextHolder
public final class ConsoleJumper {

    public static final TextKey NO_PARTNER = TextKey.of("jsc.mainframe_module.jumper.no_partner",
            "The console cable is short: it joins an I/O Module and the Console Module right beside it.");
    public static final TextKey PUT_IN = TextKey.of("jsc.mainframe_module.jumper.put_in",
            "The console cable joins the I/O Module to the Console Module.");

    private ConsoleJumper() {
    }

    /** Whether {@code stack} is a peripheral cable, whose length makes the jumper. */
    public static boolean isCable(final ItemStack stack) {
        return stack.getItem() instanceof CableItem cable && cable.type().grid() == GridKind.PERIPHERAL;
    }

    /**
     * The hand of {@code player} on the port of {@code module}, an I/O Module or a Console Module: a peripheral cable
     * puts the jumper in toward the other kind beside it, an empty hand while sneaking takes it out.
     */
    public static ItemInteractionResult use(final ServerLevel level, final AbstractMainframeModuleBlockEntity module,
                                            final ItemStack held, final Player player) {
        final IJumpered self = (IJumpered) module;
        if (held.isEmpty() && player.isShiftKeyDown() && self.jumper() != null) {
            final AbstractMainframeModuleBlockEntity other = partner(level, module);
            // The length of cable is kept by the module it was put in from: it comes back from whichever keeps it.
            ItemStack cable = self.jumperCable();
            self.setJumper(null);
            if (other instanceof IJumpered jumpered) {
                cable = cable.isEmpty() ? jumpered.jumperCable() : cable;
                jumpered.setJumper(null);
            }
            if (!cable.isEmpty() && !player.addItem(cable)) {
                player.drop(cable, false);
            }
            return ItemInteractionResult.SUCCESS;
        }
        if (!isCable(held)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        for (final MainframeSide side : MainframeSide.values()) {
            final AbstractMainframeModuleBlockEntity beside = besideOn(level, module, side);
            if (beside instanceof IJumpered other && beside.getClass() != module.getClass()
                    && self.jumper() == null && other.jumper() == null) {
                self.setJumper(side);
                other.setJumper(side.opposite());
                self.keepCable(held.copyWithCount(1));
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                player.displayClientMessage(GameText.component(PUT_IN), true);
                return ItemInteractionResult.SUCCESS;
            }
        }
        player.displayClientMessage(GameText.component(NO_PARTNER), true);
        return ItemInteractionResult.SUCCESS;
    }

    /** The module the jumper of {@code module} runs to, while both stand side by side and it is in; none otherwise. */
    @Nullable
    public static AbstractMainframeModuleBlockEntity partner(final Level level,
                                                             final AbstractMainframeModuleBlockEntity module) {
        final MainframeSide side = ((IJumpered) module).jumper();
        if (side == null) {
            return null;
        }
        final AbstractMainframeModuleBlockEntity beside = besideOn(level, module, side);
        return beside instanceof IJumpered other && side.opposite() == other.jumper() ? beside : null;
    }

    /* The module of the same style and facing whose origin stands right beside {@code module} on {@code side}. */
    @Nullable
    private static AbstractMainframeModuleBlockEntity besideOn(final Level level,
                                                               final AbstractMainframeModuleBlockEntity module,
                                                               final MainframeSide side) {
        return Loaded.blockEntity(level, module.getBlockPos().relative(side.toward(module.facing())))
                instanceof AbstractMainframeModuleBlockEntity beside && beside.style() == module.style()
                && beside.facing() == module.facing() && beside.origin().equals(beside.getBlockPos()) ? beside : null;
    }

    /** A module the console cable joins: the I/O Module and the Console Module. */
    public interface IJumpered {

        /** The side its jumper leaves it by, or none while it has none. */
        @Nullable
        MainframeSide jumper();

        /** Sets the side its jumper leaves it by, none to take it out. */
        void setJumper(@Nullable MainframeSide side);

        /** Keeps the length of cable the jumper was made of, to give it back. */
        void keepCable(ItemStack cable);

        /** Gives up the length of cable it keeps, or an empty stack. */
        ItemStack jumperCable();
    }
}
