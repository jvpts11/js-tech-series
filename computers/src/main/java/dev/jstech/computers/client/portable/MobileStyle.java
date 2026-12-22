/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableSettings;

/**
 * How a portable's settings have its system drawn (computers/docs/design/wireless.md): light words on dark pages, the
 * size of the words read on its pages, and whether they are bold.
 *
 * @param night whether dark mode is on
 * @param words how large the words read on a page are, one as they come
 * @param bold  whether those words are bold
 */
public record MobileStyle(boolean night, float words, boolean bold) {

    /** A system as it comes. */
    public static final MobileStyle AS_IT_COMES = new MobileStyle(false, 1.0F, false);
    /* The three sizes of the words: smaller, as they come, larger. */
    private static final float[] SIZES = {0.9F, 1.0F, 1.15F};

    /** What {@code settings} have a system drawn like. */
    public static MobileStyle of(final PortableSettings settings) {
        return new MobileStyle(settings.on(MobileSetting.DARK_MODE), SIZES[settings.value(MobileSetting.TEXT_SIZE)],
                settings.on(MobileSetting.BOLD_TEXT));
    }

    /** The size of the words read on a page, on the canvas. */
    public float small() {
        return MobileCanvas.SMALL * words;
    }
}
