/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */

/**
 * Videos on the player's game: {@link VideoRecorder} takes one of whatever is drawn on a texture, {@link HeardSounds}
 * what is heard meanwhile, and {@link VideoPlayer} plays one on a screen. The game's thread only asks and draws; what
 * takes time is done on threads of their own.
 */
@ApiStatus.Experimental
package dev.jstech.core.client.video;

import org.jetbrains.annotations.ApiStatus;
