/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.guide;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What stands in the list of a manual's bookmarks in place of the line that marks the page, when the page cannot be
 * marked. Kept apart from the list, which exists only on a client, because every class that declares sentences is read
 * on the server as well.
 */
@TextHolder
final class ManualMarkTexts {

    static final TextKey PAGE_MARKED = TextKey.of("jscore.guide.page_marked", "This page is marked");
    static final TextKey BOOKMARKS_FULL = TextKey.of("jscore.guide.bookmarks_full", "Every bookmark is in use");

    private ManualMarkTexts() {
    }
}
