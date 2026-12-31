/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.ai.SpokenWindow;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import java.util.List;

/** What the screens that show a machine's cards read of the account of their memory ({@link CardAccount}). */
public final class CardUse {

    private CardUse() {
    }

    /** What the monitors and the graphics windows of {@code found} take of its cards' memory, in bytes. */
    public static long screensOf(final NeuralMachines.Found found) {
        return found.machine().running() ? CardAccount.screensOf(found) : 0L;
    }

    /** What {@code model} takes on a machine with {@code free} left: its weights, and the window it keeps ready. */
    public static long weighs(final ModelFile model, final Offload free) {
        return model.speaks() ? model.bytes()
                : SpokenWindow.bytes(model, NeuralWork.windowFor(model, 0L, free));
    }

    /** The models being read into the machines of {@code mainframe}'s network. */
    public static List<LoadOperation> loadsOf(final MainframeBlockEntity mainframe) {
        return NeuralWork.loadsUnderWay(mainframe);
    }
}
