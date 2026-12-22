/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * {@code fetch}: the system's logo turning in three dimensions, shaded with characters, beside a readout of the
 * machine, until a key is pressed (computers/docs/design/programs.md). It comes with every system of the Transition
 * era and after, whatever its shell; the earlier ones have screenfetch to install. It takes the whole terminal while
 * the logo turns, and any key gives it back.
 */
@TextHolder
public final class FetchCommand implements ICliCommand, CliShell.IHandOver {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.fetch.summary",
            "show the system's logo turning, with the machine beside it");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.fetch.about", "Takes the whole terminal and turns the"
            + " system's logo in three dimensions, shaded with characters, beside who is signed in and a readout of"
            + " the machine: its system, kernel, uptime, packages, shell, desktop, processor, memory and disk. Any key"
            + " gives the terminal back.");
    private static final TextKey EXAMPLE = TextKey.of("jsc.cli.fetch.example", "the turning logo and the readout");

    @Override
    public CommandScope scope() {
        return CommandScope.everywhere();
    }

    @Override
    public String name() {
        return "fetch";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.MACHINE;
    }

    @Override
    public Text summary() {
        return SUMMARY.text();
    }

    @Override
    public List<Text> description() {
        return List.of(ABOUT.text());
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("fetch", EXAMPLE));
    }

    /** Only on a system of the Transition era or after, by the system's own era: the earlier ones never knew it. */
    @Override
    public boolean available(final ICliComputer computer) {
        final ICliComputer.SystemInfo info = computer.systemInfo();
        if (info == null) {
            return false;
        }
        final OsDef system = OsRegistry.getOs(ResourceLocation.fromNamespaceAndPath("jsc", info.distroId()));
        return system != null && onSystem(system);
    }

    @Override
    public boolean onSystem(final OsDef os) {
        return os.minEra().isAtLeast(HardwareEra.TRANSITION);
    }

    /** The terminal is always given to the turning logo. */
    @Override
    public String fileOf(final ICliComputer computer, final List<String> args) {
        return FetchView.SCREEN;
    }

    @Override
    public void run(final CliContext ctx) {
        // The terminal has been given away; what fetch ran on counts towards running it everywhere.
        final ICliComputer.SystemInfo info = ctx.computer().systemInfo();
        if (info != null) {
            ctx.computer().report(JscEvents.FETCH, info.distroId());
        }
    }
}
