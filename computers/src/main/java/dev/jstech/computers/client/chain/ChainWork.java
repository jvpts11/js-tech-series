/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.chain;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ShownWork;
import dev.jstech.core.client.machine.MachineWork;
import dev.jstech.core.machine.WorkChannels;
import dev.jstech.core.multiblock.Orientation;
import net.minecraft.resources.ResourceLocation;

/** Where a chain machine is in its work on a player's game, and what goes through it ({@link MachineWork}). */
public final class ChainWork {

    private static final String FOLDER = "chain/";

    private ChainWork() {
    }

    /** The work of {@code terminal}, brought up to now. */
    public static MachineWork of(final ChainMachineBlockEntity terminal) {
        return MachineWork.of(terminal, () -> {
            final Through through = new Through(terminal);
            return MachineWork.Plan.of(model(terminal.machine().id()), terminal::formed,
                    () -> terminal.formed() && terminal.running(), through::now,
                    () -> terminal.structure().orientation().orElse(Orientation.NORTH));
        });
    }

    /** The place of the model of the machine of {@code id} under the models' folder. */
    public static ResourceLocation model(final String id) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, FOLDER + id);
    }

    /* What goes through one machine, read anew only as its work changes. */
    private static final class Through {

        private final ChainMachineBlockEntity terminal;
        private ShownWork seen = ShownWork.NONE;
        private WorkChannels channels = WorkChannels.NONE;

        private Through(final ChainMachineBlockEntity terminal) {
            this.terminal = terminal;
        }

        private WorkChannels now(final boolean working) {
            final ShownWork now = working ? this.terminal.shown() : this.terminal.shown().resting();
            if (!now.equals(this.seen)) {
                this.seen = now;
                this.channels = ChainChannels.of(this.terminal.machine().id(), now);
            }
            return this.channels;
        }
    }
}
