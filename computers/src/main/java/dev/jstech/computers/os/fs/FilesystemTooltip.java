/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Builds the item-tooltip lines that describe the files stored on a medium or disk. A few files are
 * listed by name directly; a larger set collapses to a per-type breakdown ({@code "8 .craft · 4 .txt"})
 * with a Shift hint that expands the list of the first ones. Used by the removable-media and disk item tooltips so a
 * medium carrying recipe files reads as such instead of as a blank installer.
 *
 * <p>This is a client-side rendering helper (it reads {@link Screen#hasShiftDown()}); it reads the summary the item
 * carries ({@link FilesSummary}), the files themselves being kept in the world's save.
 */
public final class FilesystemTooltip {

    /** Up to this many files are listed by name without holding Shift. */
    private static final int LIST_THRESHOLD = 4;

    private FilesystemTooltip() {
    }

    /**
     * Appends a description of the files {@code files} sums up to {@code tooltip}. Does nothing when there are none,
     * so the caller can fall back to its own "blank" text.
     */
    public static void append(final FilesSummary files, final List<Component> tooltip) {
        if (files.isEmpty()) {
            return;
        }
        final int total = files.total();
        if (total <= LIST_THRESHOLD || Screen.hasShiftDown()) {
            tooltip.add(GameText.component(total == 1 ? FilesystemTooltipTexts.ONE_FILE.text()
                    : FilesystemTooltipTexts.FILES.with(total)).withStyle(ChatFormatting.AQUA));
            for (final String name : files.names()) {
                tooltip.add(Component.literal("  " + name).withStyle(ChatFormatting.GRAY));
                // A licence file is for its program, which loads it once it is copied to a computer.
                if (name.toLowerCase(Locale.ROOT).endsWith("." + FileType.LIC.extension())) {
                    tooltip.add(GameText.component(FilesystemTooltipTexts.LICENCE_HINT)
                            .withStyle(ChatFormatting.DARK_GRAY));
                }
            }
            if (total > files.names().size()) {
                tooltip.add(GameText.component(FilesystemTooltipTexts.AND_MORE.with(total - files.names().size()))
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            return;
        }
        // Many files: collapse to a per-type breakdown and let Shift expand the list.
        final StringBuilder breakdown = new StringBuilder();
        for (final Map.Entry<String, Integer> kind : files.kinds().entrySet()) {
            if (breakdown.length() > 0) {
                breakdown.append(" · ");
            }
            breakdown.append(kind.getValue()).append(" .").append(kind.getKey());
        }
        tooltip.add(GameText.component(FilesystemTooltipTexts.BY_KIND.with(total, breakdown.toString()))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(GameText.component(FilesystemTooltipTexts.HOLD_SHIFT).withStyle(ChatFormatting.DARK_GRAY));
    }
}
