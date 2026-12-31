/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.mixin;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * What the creative inventory's tabs were last built for, which the game keeps to itself: forgotten, they are built
 * again the next time they are shown, as when the items a world hides from them change with its data.
 */
@Mixin(CreativeModeTabs.class)
public interface CreativeModeTabsAccessor {

    /** Sets what the tabs count as built for; none builds them again. */
    @Accessor("CACHED_PARAMETERS")
    static void jscore$setCachedParameters(@Nullable final CreativeModeTab.ItemDisplayParameters parameters) {
        throw new AssertionError("the game's own class answers this");
    }
}
