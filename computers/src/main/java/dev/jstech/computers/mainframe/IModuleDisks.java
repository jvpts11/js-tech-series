/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import net.minecraft.world.item.ItemStack;

/**
 * A module with disk bays its Mainframe uses as its own: the Storage Module's six and the I/O Module's hot-swap bays.
 * Their disks hold, draw and run as the cabinet's do, and the Mainframe's system and its network's index see them.
 */
public interface IModuleDisks {

    /** How many disk bays it has. */
    int diskBays();

    /** The disk in bay {@code bay}, or an empty stack. */
    ItemStack disk(int bay);

    /** Puts {@code disk} in bay {@code bay}, as the Mainframe's system writes one back. */
    void putDisk(int bay, ItemStack disk);

    /** Says what its disks hold changed in place, so it is kept with the world. */
    void disksWritten();
}
