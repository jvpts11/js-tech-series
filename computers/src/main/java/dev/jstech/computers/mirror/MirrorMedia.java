/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What can be uploaded into a mirror's repository (computers/docs/design/internet.md): the medium in a drive of the
 * mirror's own computer, a system's installer carrying its desktops and a share of its packages as big as the disc is,
 * and the boot image of the system it installs, or a program's disc carrying that program; or what another computer of
 * the network installed, which it keeps and can hand over.
 */
public final class MirrorMedia {

    /* How much of a system's packages its installer medium carries, by format. */
    private static final Map<MediaFormat, Double> SHARE = Map.of(MediaFormat.FLOPPY, 0.05, MediaFormat.CD, 0.25,
            MediaFormat.DVD, 0.5, MediaFormat.USB, 0.5, MediaFormat.BLU_RAY, 0.75);
    /** Ticks a package takes to upload from a disc. */
    public static final int DISC_TICKS = 4;
    /** Ticks a package takes to upload from another computer over the network. */
    public static final int NETWORK_TICKS = 2;

    private MirrorMedia() {
    }

    /** What the first medium in {@code machine}'s drives offers {@code repository}, if one offers it anything. */
    public static Optional<Offer> inDrives(final ServerLevel level, final IOsHost machine,
                                           final MirrorRepository repository) {
        for (final IMediaDrive drive : MachineMedia.of(machine, level).drives()) {
            final ItemStack medium = drive.medium();
            if (medium.isEmpty()) {
                continue;
            }
            final List<MirrorIndex.Entry> carried = carried(medium, drive.format(), repository);
            if (!carried.isEmpty()) {
                return Optional.of(new Offer(labelOf(medium), carried));
            }
        }
        return Optional.empty();
    }

    /**
     * What each other computer of {@code network} running a system of {@code repository} installed of it: machines,
     * servers in racks and guests alike, every one but the mirror's own ({@code mirror}).
     */
    public static List<Offer> onComputers(final ServerLevel level, @Nullable final NetworkUuid network,
                                          final NodeUuid mirror, final MirrorRepository repository) {
        final List<Offer> out = new ArrayList<>();
        if (network == null) {
            return out;
        }
        final List<MirrorIndex.Entry> catalogue = MirrorRepositories.catalogue(repository);
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            final IOsHost machine = host.osHost().orElse(null);
            final ComputerConsoleState console = machine == null ? null : machine.console();
            if (machine == null || host.node().equals(mirror) || console == null
                    || MirrorRepositories.forSystem(machine.installedOs()) != repository) {
                continue;
            }
            final List<MirrorIndex.Entry> installed = new ArrayList<>();
            for (final ProgramSpec spec : OsRegistry.programs()) {
                if (console.isInstalled(spec.id().toString()) && inCatalogue(catalogue, spec.commandName())) {
                    installed.add(MirrorRepositories.entryOf(spec));
                }
            }
            if (!installed.isEmpty()) {
                out.add(new Offer(host.hostname(), installed));
            }
        }
        return out;
    }

    /** What {@code medium} of {@code format} carries of {@code repository}. */
    public static List<MirrorIndex.Entry> carried(final ItemStack medium, final MediaFormat format,
                                                  final MirrorRepository repository) {
        final ResourceLocation payload = MediaItem.payload(medium);
        if (payload == null) {
            return List.of();
        }
        final MediaKind kind = MediaItem.kind(medium);
        if (kind == MediaKind.OS_INSTALL) {
            final OsDef system = OsRegistry.getOs(payload);
            if (system == null) {
                return List.of();
            }
            if (repository.kind() == MirrorRepository.Kind.BOOT_IMAGES) {
                return List.of(new MirrorIndex.Entry(system.id().getPath(), "1.0", system.footprintMb(), "systems"));
            }
            if (MirrorRepositories.forSystem(system) != repository) {
                return List.of();
            }
            return shareOf(MirrorRepositories.catalogue(repository), SHARE.getOrDefault(format, 0.25));
        }
        if (kind == MediaKind.PROGRAM_INSTALL) {
            final ProgramSpec spec = OsRegistry.getProgram(payload);
            if (spec != null && inCatalogue(MirrorRepositories.catalogue(repository), spec.commandName())) {
                return List.of(MirrorRepositories.entryOf(spec));
            }
        }
        return List.of();
    }

    /** The entries of {@code offered} that {@code held} has not got yet. */
    public static List<MirrorIndex.Entry> lacking(final List<MirrorIndex.Entry> offered,
                                                  final Map<String, MirrorIndex.Entry> held) {
        final List<MirrorIndex.Entry> out = new ArrayList<>();
        for (final MirrorIndex.Entry entry : offered) {
            if (!held.containsKey(entry.name())) {
                out.add(entry);
            }
        }
        return out;
    }

    /*
     * The part of a system's packages its installer carries: every desktop, which comes on no disc of its own, then
     * the first of the others, as many as the medium has room for.
     */
    private static List<MirrorIndex.Entry> shareOf(final List<MirrorIndex.Entry> catalogue, final double share) {
        final List<MirrorIndex.Entry> out = new ArrayList<>();
        for (final MirrorIndex.Entry entry : catalogue) {
            if (entry.section().equals(MirrorRepositories.DESKTOPS)) {
                out.add(entry);
            }
        }
        final int room = Math.max(1, (int) Math.round(catalogue.size() * share));
        for (final MirrorIndex.Entry entry : catalogue) {
            if (out.size() >= room) {
                break;
            }
            if (!entry.section().equals(MirrorRepositories.DESKTOPS)) {
                out.add(entry);
            }
        }
        return out;
    }

    private static boolean inCatalogue(final List<MirrorIndex.Entry> catalogue, final String name) {
        for (final MirrorIndex.Entry entry : catalogue) {
            if (entry.name().equals(name)) {
                return true;
            }
        }
        return false;
    }

    /* A medium as the upload names it: what it installs, then the medium. */
    private static String labelOf(final ItemStack medium) {
        final ResourceLocation payload = MediaItem.payload(medium);
        final OsDef system = payload == null ? null : OsRegistry.getOs(payload);
        final ProgramSpec program = payload == null ? null : OsRegistry.getProgram(payload);
        final String what = system != null ? system.displayName() : program != null ? program.displayName() : "";
        final String item = medium.getHoverName().getString();
        return what.isEmpty() ? item : what + " (" + item + ")";
    }

    /**
     * What a medium or a computer can upload.
     *
     * @param label   what the upload calls it: the medium, or the computer's name
     * @param entries the packages it carries of the repository
     */
    public record Offer(String label, List<MirrorIndex.Entry> entries) {
    }
}
