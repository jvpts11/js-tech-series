/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.audio;

import dev.jstech.core.audio.SoundCue;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The sounds the systems and the desktops of other mods play at the moments a system has one for
 * (computers/docs/design/api.md): a desktop's before its system's, and this mod's own where neither has one.
 */
public final class BroughtSounds {

    private static final Map<ResourceLocation, Map<SystemSound, SoundCue>> CUES = new HashMap<>();

    private BroughtSounds() {
    }

    /** Has the system, or the desktop, under that id play {@code cue} at {@code moment}. */
    public static void declare(final ResourceLocation of, final SystemSound moment, final SoundCue cue) {
        CUES.computeIfAbsent(of, any -> new EnumMap<>(SystemSound.class)).put(moment, cue);
    }

    /** What a machine running that desktop on that system plays at {@code moment}, or null for this mod's own. */
    @Nullable
    public static SoundCue of(@Nullable final ResourceLocation desktop, @Nullable final ResourceLocation system,
                       final IMachineCue moment) {
        if (CUES.isEmpty() || !(moment instanceof SystemSound sound)) {
            return null;
        }
        final SoundCue desktops = CUES.getOrDefault(desktop, Map.of()).get(sound);
        return desktops != null ? desktops : CUES.getOrDefault(system, Map.of()).get(sound);
    }
}
