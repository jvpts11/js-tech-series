/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.block.CaseStyle;
import dev.jstech.computers.os.HostScope;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A computer of a mod's own, in one of the cases this mod ships: assembled as a Personal Computer of its era, on the
 * same screen and from the same parts, with its system, its programs, its screen and its place on the network.
 *
 * @param era       the era it belongs to, which decides the boards it takes
 * @param caseStyle which of the cases of its era it stands in
 * @param machine   what machine it is, which the programs and the cards made only for it name; declared through
 *                  {@code ComputersRegisterEvent.machine}, or {@link HostScope#PERSONAL_COMPUTER}
 * @param model     where its case's model is, in the mod's own files: {@code mymod:lab_computer} is drawn from
 *                  {@code geo/computer_<case>_lab_computer.geo.json} of {@code mymod}; null for the Personal
 *                  Computer's own case
 * @param behaviour makes what it does besides, for each that stands in the world; null for nothing
 */
public record OwnComputer(Era era, CaseStyle caseStyle, HostScope machine, @Nullable ResourceLocation model,
                          @Nullable Function<IOwnComputer, ? extends ComputerBehaviour> behaviour) {

    public OwnComputer {
        Objects.requireNonNull(era, "era");
        Objects.requireNonNull(caseStyle, "caseStyle");
        Objects.requireNonNull(machine, "machine");
    }
}
