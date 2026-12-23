/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.printer.PrinterModel;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.TextKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A printer of a mod's own, declared with {@link OwnDevices#printer}: it links to a computer, takes paper, queues what
 * the programs print and turns it out as this mod's own do.
 *
 * @param era       the era it belongs to, whose sound it makes while a page comes out
 * @param sheet     the paper it turns out
 * @param ink       how it puts a picture on that paper
 * @param pageTicks how many ticks a page takes to come out
 * @param queueName the name of its queue, a short word a player can type: {@code lp -d plotter}
 * @param name      the name it was sold under
 * @param model     where its model is, in the mod's own files: {@code mymod:lab_printer} is drawn from
 *                  {@code geo/lab_printer.geo.json} and {@code textures/model/printer/lab_printer.png} of
 *                  {@code mymod}, and scatters {@code textures/block/lab_printer_particle.png} as it breaks; null
 *                  for this mod's printer of its era
 */
public record OwnPrinter(Era era, PrinterModel.Sheet sheet, PrinterModel.Ink ink, int pageTicks, String queueName,
                         TextKey name, @Nullable ResourceLocation model) {
}
