/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * What a machine that puts computers together builds, and by whose rules (computers/docs/design/survival.md): the
 * Prebuilder's the computers of one block and the rack servers ({@link ComputerKit}), the Large Prebuilder's those of
 * several blocks ({@link LargeKit}).
 */
public interface IKit {

    /** Whether {@code stack} is an empty case it builds in. */
    boolean isCase(ItemStack stack);

    /** {@code theCase} with {@code parts} in their seats, as many of each as it has room for, or why not. */
    ComputerKit.Built assemble(ItemStack theCase, List<ItemStack> parts);

    /** What it says when none of what it was given is a case it builds in. */
    TextKey notACase();

    /** The most of one kind of part one of its input slots holds; what the part stacks to when it stacks to less. */
    int slotHolds();
}
