/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.api.event.ComputerEvent;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.work.MachineActivity;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

/** Tells other mods what happens to the computers (computers/docs/design/api.md), from where each thing happens. */
public final class ComputerEvents {

    private ComputerEvents() {
    }

    /** The machine's switch went on or off. */
    public static void switched(final IOsHost host, final boolean on) {
        tell(host, on ? ComputerEvent.TurnedOn::new : ComputerEvent.TurnedOff::new);
    }

    /** The machine's system finished starting. */
    public static void started(final IOsHost host) {
        tell(host, ComputerEvent.SystemStarted::new);
    }

    /** A program was put on the machine, or taken off it. */
    public static void program(final IOsHost host, final String program, final boolean installed) {
        final ResourceLocation id = ResourceLocation.tryParse(program);
        if (id != null) {
            final ProgramSpec spec = Programs.get(id);
            MachineJournals.program(host, spec == null ? Text.literal(id.getPath()) : spec.name().text(), installed);
            tell(host, computer -> installed ? new ComputerEvent.ProgramInstalled(computer, id)
                    : new ComputerEvent.ProgramRemoved(computer, id));
        }
    }

    /** The windows open on the machine's desktop went from {@code before} to {@code after}. */
    public static void windows(final IOsHost host, final List<OpenWindow> before, final List<OpenWindow> after) {
        final Set<ResourceLocation> had = programsOf(before);
        final Set<ResourceLocation> has = programsOf(after);
        if (had.equals(has)) {
            return;
        }
        final List<Function<IComputer, ComputerEvent>> events = new ArrayList<>();
        for (final ResourceLocation closed : had) {
            if (!has.contains(closed)) {
                events.add(computer -> new ComputerEvent.ProgramClosed(computer, closed));
            }
        }
        for (final ResourceLocation opened : has) {
            if (!had.contains(opened)) {
                MachineActivity.started(host, opened);
                events.add(computer -> new ComputerEvent.ProgramOpened(computer, opened));
            }
        }
        events.forEach(event -> tell(host, event));
    }

    /** The file at {@code path} changed, or is gone from there. */
    public static void file(@Nullable final IOsHost host, final String path, final boolean gone) {
        tell(host, computer -> new ComputerEvent.FileChanged(computer, path, gone));
    }

    /* A machine with no block in a server's level, a preview or one drawn in a manual, is nobody's computer. */
    private static void tell(@Nullable final IOsHost host, final Function<IComputer, ComputerEvent> event) {
        if (host != null) {
            OpenComputer.of(host).ifPresent(computer -> NeoForge.EVENT_BUS.post(event.apply(computer)));
        }
    }

    private static Set<ResourceLocation> programsOf(final List<OpenWindow> windows) {
        final Set<ResourceLocation> found = new HashSet<>();
        for (final OpenWindow window : windows) {
            final ProgramSpec program = WindowKeys.program(window.key());
            if (program != null) {
                found.add(program.id());
            }
        }
        return found;
    }
}
