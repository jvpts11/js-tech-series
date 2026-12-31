/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * The editions the Frames servers were sold in (computers/docs/design/operating-systems.md), which each says after its
 * name: in the corner of its desktop, and over the pages of its Setup.
 */
@TextHolder
public final class ServerEditions {

    /** Server 2003's id, whose Setup is Frames XP's with pages of its own. */
    public static final String SERVER_2003 = "jsc:frames_server_2003";
    private static final String SERVER_2008 = "jsc:frames_server_2008";

    private static final TextKey ENTERPRISE = TextKey.of("jsc.server_edition.enterprise", "Enterprise Edition");
    private static final TextKey STANDARD = TextKey.of("jsc.server_edition.standard", "Standard");
    private static final TextKey NAMED = TextKey.of("jsc.server_edition.named", "%s, %s");

    private static final Map<String, TextKey> BY_SYSTEM = Map.of(SERVER_2003, ENTERPRISE, SERVER_2008, STANDARD);

    private ServerEditions() {
    }

    /** The edition of the server {@code system}, or null for a system that is none. */
    @Nullable
    public static TextKey of(final String system) {
        return BY_SYSTEM.get(system);
    }

    /** What {@code system} is called in full: its name and its edition, or its name alone for one with no edition. */
    public static Text named(final String system, final String name) {
        final TextKey edition = of(system);
        return edition == null ? Text.literal(name) : NAMED.with(name, edition.text());
    }
}
