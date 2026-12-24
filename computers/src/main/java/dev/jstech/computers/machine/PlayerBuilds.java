/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.computers.os.player.PlayerSystem;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.program.cli.ICliSystems;
import dev.jstech.computers.sigma.DesktopFacts;
import dev.jstech.computers.sigma.SystemFacts;
import dev.jstech.computers.sigma.pack.Manifest;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * What a machine does with an operating system or a desktop a player built at its prompt
 * (computers/docs/design/player-systems.md): keeps it for the world, writes a system's installer onto a medium in one
 * of its drives, and publishes what was built to the network's Mirror as the player's own.
 */
@TextHolder
public final class PlayerBuilds {

    private static final TextKey NO_KERNEL = TextKey.of("jsc.machine.player_builds.no_kernel",
            "there is no kernel called %s");
    /* The medium and the drive it is in: "the CD-RW in the Internal CD Drive". */
    private static final TextKey ON_DRIVE = TextKey.of("jsc.machine.player_builds.on_drive", "the %s in the %s");
    private static final TextKey NOT_KEPT = TextKey.of("jsc.machine.player_builds.not_kept",
            "%s is not kept in this world any more: build it again");
    private static final TextKey NO_BLANK = TextKey.of("jsc.machine.player_builds.no_blank",
            "Put a blank disc that can be written in the drive picked to burn onto");
    private static final TextKey BURNED = TextKey.of("jsc.machine.player_builds.burned",
            "Burned %s onto the %s: start a machine from it to install the system");
    private static final TextKey NOTHING_BUILT = TextKey.of("jsc.machine.player_builds.nothing_built",
            "nothing was built from %s here: build it with 'sigma build --os %s' first");
    private static final TextKey NO_MIRROR = TextKey.of("jsc.machine.player_builds.no_mirror",
            "no Mirror answers on this network");
    private static final TextKey ANOTHER_PLAYERS = TextKey.of("jsc.machine.player_builds.another_players",
            "%s is another player's system: build yours under another author, name or version");
    private static final TextKey ANOTHER_PLAYERS_DESKTOP = TextKey.of(
            "jsc.machine.player_builds.another_players_desktop",
            "%s is another player's desktop: build yours under another name");
    private static final TextKey TAKEN_DESKTOP = TextKey.of("jsc.machine.player_builds.taken_desktop",
            "%s is the name of a desktop systems already install: build yours under another name");

    private PlayerBuilds() {
    }

    /**
     * Keeps the system and writes its installer onto the first blank medium that can be written. An installer always
     * fits on its medium: what the system takes counts on the disk it is installed to, not on the medium.
     *
     * @param builder who builds it, null for a build with no player at it; another player's system of that author,
     *                name and version is not built over, since the machines it is installed on run from what is kept
     */
    public static ICliSystems.Kept keepSystem(final IOsHost machine, final ServerLevel level, final SystemFacts facts,
                                              final String folder, final Map<String, String> files,
                                              @Nullable final UUID builder) {
        if (!facts.kernel().own() && OsRegistry.getKernel(
                ResourceLocation.fromNamespaceAndPath("jsc", facts.kernel().base())) == null) {
            return ICliSystems.Kept.refused(NO_KERNEL.with(facts.kernel().base()));
        }
        final PlayerSystem system = new PlayerSystem(PlayerSystem.idOf(facts), facts, leaf(folder), files);
        final PlayerSystems store = PlayerSystems.get(level.getServer());
        if (!store.mayBuild(system.id(), builder)) {
            return ICliSystems.Kept.refused(ANOTHER_PLAYERS.with(facts.label()));
        }
        store.put(system);
        store.builtBy(system.id(), builder);
        final int size = system.footprintMb();
        for (final IMediaDrive drive : MachineMedia.of(machine, level).drives()) {
            final ItemStack medium = drive.medium();
            if (blank(medium) && medium.getItem() instanceof FormattedMediaItem item && item.writable()) {
                MediaItem.setKind(medium, MediaKind.OS_INSTALL);
                MediaItem.setPayload(medium, system.id());
                MediaItem.setPart(medium, 1);
                drive.commit();
                return ICliSystems.Kept.kept(ON_DRIVE.with(GameText.of(medium.getHoverName()),
                        drive.type().driveName()), size);
            }
        }
        return ICliSystems.Kept.kept(Text.EMPTY, size);
    }

    /**
     * Burns a system image onto the blank disc in the drive at {@code target}: the disc then installs the system, as
     * one a build wrote at once does. Says why not, or what was burned.
     */
    public static Text burn(final IOsHost machine, final ServerLevel level, final SystemImage image,
                            final long target) {
        if (PlayerSystems.get(level.getServer()).system(image.system()) == null) {
            return NOT_KEPT.with(image.label());
        }
        for (final IMediaDrive drive : MachineMedia.of(machine, level).drives()) {
            final ItemStack medium = drive.medium();
            if (drive.pos().asLong() != target) {
                continue;
            }
            if (!blank(medium) || !(medium.getItem() instanceof FormattedMediaItem item) || !item.writable()) {
                return NO_BLANK.text();
            }
            MediaItem.setKind(medium, MediaKind.OS_INSTALL);
            MediaItem.setPayload(medium, image.system());
            MediaItem.setPart(medium, 1);
            drive.commit();
            return BURNED.with(image.label(), GameText.of(medium.getHoverName()));
        }
        return NO_BLANK.text();
    }

    /** Whether what {@link #burn} said is that the disc was burned, rather than why it was not. */
    public static boolean burned(final Text said) {
        return said instanceof Text.Translated translated && translated.key().equals(BURNED);
    }

    /**
     * Keeps the desktop, for any machine to install as it installs one of the mod's desktop packages; another
     * player's of that name is not built over, as another's system is not.
     */
    public static ICliSystems.Kept keepDesktop(final ServerLevel level, final DesktopFacts facts, final String folder,
                                               final Map<String, String> files, @Nullable final UUID builder) {
        if (PlayerSystemService.modDesktopNamed(facts.name()) != null) {
            return ICliSystems.Kept.refused(TAKEN_DESKTOP.with(facts.name()));
        }
        final PlayerDesktop desktop = new PlayerDesktop(PlayerDesktop.idOf(facts.name()), facts, leaf(folder), files);
        final PlayerSystems store = PlayerSystems.get(level.getServer());
        if (!store.mayBuild(desktop.id(), builder)) {
            return ICliSystems.Kept.refused(ANOTHER_PLAYERS_DESKTOP.with(facts.name()));
        }
        store.put(desktop);
        store.builtBy(desktop.id(), builder);
        long chars = 0;
        for (final String content : files.values()) {
            chars += content.length();
        }
        return ICliSystems.Kept.kept(Text.EMPTY, (int) Math.max(1, (chars + (1 << 20) - 1) >> 20));
    }

    /**
     * Publishes what was last built from {@code folder}, the system and the desktop beside it, to the Mirror of the
     * machine's network, each as a package of its author's.
     */
    public static ICliSystems.Published publish(final IOsHost machine, final ServerLevel level, final String folder) {
        final PlayerSystems store = PlayerSystems.get(level.getServer());
        final PlayerSystem system = store.lastBuiltFrom(leaf(folder));
        final PlayerDesktop desktop = store.lastDesktopFrom(leaf(folder));
        if (system == null && desktop == null) {
            return ICliSystems.Published.refused(NOTHING_BUILT.with(folder, folder));
        }
        final String host = Installers.mirrorHost(machine, level);
        if (host.isEmpty()) {
            return ICliSystems.Published.refused(NO_MIRROR.text());
        }
        final String author = system != null ? system.facts().author() : desktop.facts().author();
        final List<String> published = new ArrayList<>();
        if (system != null) {
            final Manifest manifest = new Manifest(system.facts().packageName(), system.facts().version(),
                    system.facts().author(), system.id().toString(), Manifest.DEFAULT_ICON, system.facts().memoryMb(),
                    List.copyOf(system.files().keySet()), system.facts().label(), Manifest.SYSTEM);
            final Text refused = keep(machine, level, manifest, system.files());
            if (refused != null) {
                return new ICliSystems.Published(published, refused, host, author);
            }
            published.add(manifest.label());
        }
        if (desktop != null) {
            final Manifest manifest = desktop.manifest();
            final Text refused = keep(machine, level, manifest, desktop.files());
            if (refused != null) {
                return new ICliSystems.Published(published, refused, host, author);
            }
            published.add(manifest.label());
        }
        return new ICliSystems.Published(published, Text.EMPTY, host, author);
    }

    /*
     * Keeps one package in a player's repository on a Mirror Server of the network that admits its author. Why it
     * could not, or null.
     */
    @Nullable
    private static Text keep(final IOsHost machine, final ServerLevel level, final Manifest manifest,
                             final Map<String, String> files) {
        final String packed = new Packed(manifest, files).write();
        return MirrorService.keepInRepository(level, machine.networkUuid(), manifest, packed).isPresent() ? null
                : MirrorService.NO_REPOSITORY.with(manifest.house());
    }

    /* Whether a medium holds nothing: no installer, no files and no items. */
    private static boolean blank(final ItemStack medium) {
        if (medium.isEmpty() || !(medium.getItem() instanceof MediaItem)) {
            return false;
        }
        final ResourceLocation payload = MediaItem.payload(medium);
        final boolean empty = !DiskFiles.hasFiles(medium);
        // A medium that already carries a player's system is written over by a new build, as a rewritable disc is.
        final boolean ours = payload != null && payload.getPath().startsWith("player/");
        return empty && MediaItem.data(medium).items().isEmpty() && (payload == null || ours);
    }

    /* The folder's own name, without the folders it is in: where the system's paths start from. */
    private static String leaf(final String folder) {
        final String trimmed = folder.replace('\\', '/').replaceAll("/+$", "");
        final int slash = trimmed.lastIndexOf('/');
        return slash < 0 ? trimmed : trimmed.substring(slash + 1);
    }
}
