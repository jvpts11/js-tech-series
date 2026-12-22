/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What a portable's gallery says over a picture or a video open out of its album. */
@TextHolder
final class GalleryTexts {

    static final TextKey ALBUM = TextKey.of("jsc.mobile.gallery.album", "Album");
    static final TextKey EDIT = TextKey.of("jsc.mobile.gallery.edit", "Edit");
    static final TextKey CANCEL = TextKey.of("jsc.mobile.gallery.cancel", "Cancel");
    /* The day and the time it was taken. */
    static final TextKey WHEN = TextKey.of("jsc.mobile.gallery.when", "Day %s, %s");
    static final TextKey LOADING = TextKey.of("jsc.mobile.gallery.loading", "Loading");
    static final TextKey SAVE_AS_NEW = TextKey.of("jsc.mobile.gallery.save_as_new", "Save as a new video");
    static final TextKey DELETE_IT = TextKey.of("jsc.mobile.gallery.delete_it", "Delete %s?");
    static final TextKey GONE_FOR_GOOD = TextKey.of("jsc.mobile.gallery.gone_for_good",
            "It goes from this device for good.");
    static final TextKey OPEN = TextKey.of("jsc.mobile.gallery.open", "Open");
    /* How a video was taken, how long it is and the day. */
    static final TextKey FILMED_ON = TextKey.of("jsc.mobile.gallery.filmed_on", "%s · %s · Day %s");

    private GalleryTexts() {
    }
}
