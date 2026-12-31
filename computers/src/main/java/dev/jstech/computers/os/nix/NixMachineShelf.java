/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.ProgramVersions;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** What there is for one machine to be configured with: every program its system takes, by the names packages have. */
final class NixMachineShelf implements INixShelf {

    private final List<Entry> desktops = new ArrayList<>();
    private final List<Entry> services = new ArrayList<>();
    private final Map<String, Entry> programs = new LinkedHashMap<>();

    /* The names NixOS has for desktops the game calls otherwise. */
    private static final Map<String, String> DESKTOPS = Map.of("kde_plasma", "plasma6");
    /* The desktops a configuration's own comment names, the usual ones, before the others there are. */
    static final List<String> USUAL = List.of("gnome", "plasma6", "cinnamon");
    /* The services that serve pages, all of them at the port a browser asks. */
    private static final Map<String, Integer> PORTS = Map.of("mirror_server", 80, "opensouk", 80, "knothub", 80);

    NixMachineShelf(final List<ProgramSpec> available) {
        for (final ProgramSpec spec : available) {
            final String named = spec.commandName();
            final boolean desktop = spec.kind() == ProgramKind.DESKTOP_ENVIRONMENT;
            final boolean engine = spec.kind() == ProgramKind.NETWORK_ENGINE;
            final Entry entry = new Entry(desktop ? desktopName(spec) : named, spec.id().toString(),
                    ProgramVersions.of(spec.id()), PORTS.getOrDefault(spec.id().getPath(), 0), engine);
            if (desktop) {
                this.desktops.add(entry);
            } else if (engine || spec.hostScope() == HostScope.MAINFRAME && spec.kind().runsInBackground()
                    || OpenBsdServices.isDaemon(spec)) {
                this.services.add(entry);
            } else {
                this.programs.put(entry.name(), entry);
            }
        }
        this.desktops.sort((one, other) -> Integer.compare(place(one), place(other)));
    }

    @Override
    public List<Entry> desktops() {
        return this.desktops;
    }

    @Override
    public List<Entry> services() {
        return this.services;
    }

    @Override
    @Nullable
    public Entry program(final String name) {
        final Entry known = this.programs.get(name);
        if (known != null) {
            return known;
        }
        // By its id as well, whichever way its two words are joined.
        final String path = name.replace('-', '_');
        return this.programs.values().stream().filter(entry -> pathOf(entry).equals(path)).findFirst().orElse(null);
    }

    @Override
    public List<String> programs() {
        return List.copyOf(this.programs.keySet());
    }

    /** The desktops there are to name to somebody who has none yet. */
    List<String> usualDesktops() {
        return this.desktops.stream().map(Entry::name).filter(USUAL::contains).toList();
    }

    /** What that program is on this shelf, or null when it is no program of the system's. */
    @Nullable
    Entry byId(final String id) {
        for (final List<Entry> each : List.of(this.desktops, this.services, List.copyOf(this.programs.values()))) {
            for (final Entry entry : each) {
                if (entry.id().equals(id)) {
                    return entry;
                }
            }
        }
        return null;
    }

    /** What a configuration calls that desktop. */
    static String desktopName(final ProgramSpec desktop) {
        return DESKTOPS.getOrDefault(desktop.id().getPath(), desktop.commandName());
    }

    @Nullable
    static ProgramSpec specOf(final String id) {
        return OsRegistry.getProgram(ResourceLocation.parse(id));
    }

    private static int place(final Entry desktop) {
        final int at = USUAL.indexOf(desktop.name());
        return at < 0 ? USUAL.size() : at;
    }

    private static String pathOf(final Entry entry) {
        return entry.id().substring(entry.id().indexOf(':') + 1);
    }
}
