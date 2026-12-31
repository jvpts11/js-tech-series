/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.computers.machine.MirrorService;
import dev.jstech.computers.machine.PackageService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** NixOS's installation medium on one machine: the Mirror it reaches, and the hardware it finds. */
@TextHolder
public final class NixDisc implements INixDisc {

    private final IOsHost host;
    private final PackageService packages;
    private final NixMachineShelf shelf;

    private static final TextKey CANNOT_FETCH =
            TextKey.of("jsc.nix.disc.cannot_fetch", "unable to download '%s': %s");
    private static final TextKey NOT_SERVED =
            TextKey.of("jsc.nix.disc.not_served", "no Mirror this computer reaches has it");

    public NixDisc(final IOsHost host, final PackageService packages) {
        this.host = host;
        this.packages = packages;
        this.shelf = new NixMachineShelf(PackageService.linuxPrograms());
    }

    /** The options of a machine that may have every program there is for a Linux, as an editor knows them. */
    public static NixOptions everything() {
        return new NixOptions(new NixMachineShelf(PackageService.linuxPrograms()));
    }

    @Override
    public NixOptions options() {
        return new NixOptions(this.shelf);
    }

    @Override
    public NixWriter.Hardware hardware(final List<NixWriter.Mounted> mounts) {
        return NixHardware.with(this.host, mounts);
    }

    @Override
    public List<String> usual() {
        return this.shelf.usualDesktops();
    }

    @Override
    public int networkCards() {
        return 1;
    }

    @Override
    @Nullable
    public Text refuses(final List<String> programs) {
        for (final String id : programs) {
            final ProgramSpec spec = NixMachineShelf.specOf(id);
            if (spec == null) {
                continue;
            }
            // Asked of the machine and not of its system, which it has none of yet.
            final Text not = this.packages.refusesWhileInstalling(spec);
            if (not != null) {
                return not;
            }
            if (!this.packages.mirror().reachable()) {
                return CANNOT_FETCH.with(spec.commandName(), MirrorService.NO_MIRROR_SERVICE.text());
            }
            if (!this.packages.served(spec)) {
                return CANNOT_FETCH.with(spec.commandName(), NOT_SERVED.text());
            }
        }
        return null;
    }

    @Override
    public int sizeMb(final String program) {
        final ProgramSpec spec = NixMachineShelf.specOf(program);
        return spec == null ? 0 : spec.minDiskMb();
    }

    @Override
    public int systemMb() {
        final OsDef system = OsRegistry.getOs(ResourceLocation.fromNamespaceAndPath("jsc", "nixos"));
        return system == null ? 0 : system.footprintMb();
    }
}
