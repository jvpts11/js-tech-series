/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.core.jstechseries.tier.Era;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A flatbed scanner of a mod's own, declared with {@link OwnDevices#scanner}: it reads what lies on its glass into a
 * file of its computer's as this mod's own do.
 *
 * @param era       the era it belongs to, as tall as the scanner of that era
 * @param pageTicks how many ticks it takes over a page
 * @param model     where its model is, in the mod's own files: {@code mymod:lab_scanner} is drawn from
 *                  {@code geo/lab_scanner.geo.json} and {@code textures/model/scanner/lab_scanner.png} of
 *                  {@code mymod}, and scatters {@code textures/block/scanner/lab_scanner_particle.png} as it breaks;
 *                  null for this mod's scanner of its era
 */
public record OwnScanner(Era era, int pageTicks, @Nullable ResourceLocation model) {
}
