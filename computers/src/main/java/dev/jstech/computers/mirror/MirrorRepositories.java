/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.ProgramVersions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The repositories every Mirror Server knows (computers/docs/design/internet.md): one for each system's package
 * manager, Midsoft's for the Frames, the Quince and Droidix Stores, and the boot images; and what each would hold, its
 * catalogue, which its folder fills towards as packages are uploaded, synced or restored.
 */
public final class MirrorRepositories {

    public static final MirrorRepository DEBIAN = packages("debian", "Debian 12 (main)");
    public static final MirrorRepository MINT = packages("mint", "Linux Mint 22");
    public static final MirrorRepository FEDORA = packages("fedora", "Fedora 40");
    public static final MirrorRepository ARCH = packages("arch", "Arch Linux (core, extra)");
    public static final MirrorRepository GENTOO = packages("gentoo", "Gentoo distfiles");
    public static final MirrorRepository NIXOS = packages("nixos", "Nixpkgs 24.05");
    public static final MirrorRepository FREEBSD = packages("freebsd", "FreeBSD 14 (quarterly)");
    public static final MirrorRepository OPENBSD = packages("openbsd", "OpenBSD 7.5 packages");
    public static final MirrorRepository NETBSD = packages("netbsd", "pkgsrc 2024Q2");
    public static final MirrorRepository SOLARIX = packages("solarix", "Solarix packages");
    public static final MirrorRepository PK_UX = packages("pkux", "PK-UX depot");
    public static final MirrorRepository MIDSOFT = new MirrorRepository("midsoft", "Midsoft Update",
            MirrorRepository.Kind.UPDATES);
    public static final MirrorRepository QUINCE = new MirrorRepository("quince", "Quince Store",
            MirrorRepository.Kind.STORE);
    public static final MirrorRepository DROIDIX = new MirrorRepository("droidix", "Droidix Store",
            MirrorRepository.Kind.STORE);
    public static final MirrorRepository BOOT = new MirrorRepository("boot", "Boot images",
            MirrorRepository.Kind.BOOT_IMAGES);
    /* Those above, then the ones other mods' systems have, added while the game loads. */
    private static final List<MirrorRepository> KNOWN = new CopyOnWriteArrayList<>(List.of(DEBIAN, MINT, FEDORA,
            ARCH, GENTOO, NIXOS, FREEBSD, OPENBSD, NETBSD, SOLARIX, PK_UX, MIDSOFT, QUINCE, DROIDIX, BOOT));
    /** Every one, in the order the lists show them. */
    public static final List<MirrorRepository> ALL = Collections.unmodifiableList(KNOWN);
    /* The repositories of other mods' systems, by the system each is of. */
    private static final Map<ResourceLocation, MirrorRepository> BROUGHT = new ConcurrentHashMap<>();
    /** The section the desktops are filed in, which come on a system's disc and on none of their own. */
    public static final String DESKTOPS = "x11";
    /** What a tape is marked with that holds every repository there is, each complete. */
    public static final String EVERYTHING = "everything";
    /* Words in a program's id that file it in a section. */
    private static final String[][] SECTIONS = {
        {"devel", "studio", "sigma", "compiler", "knot", "ide", "asm", "debug", "make", "build"},
        {"editors", "editor", "emacs", "vim", "notepad", "writer", "office", "word"},
        {"database", "iql", "sql", "nextgre", "prophet", "engine"},
        {"games", "game", "doom", "tetric", "chess", "solitaire", "mines"},
        {"graphics", "paint", "photo", "image", "draw", "glimpse"},
        {"sound", "music", "audio", "tunes"},
        {"web", "browser", "mosaik", "netscope", "expedition", "fireferret", "chromo", "safaro", "ledge", "postie"}};
    private static final String UTILS = "utils";
    private static final String PLAYER_PREFIX = MirrorDisk.PLAYERS + "/";
    private static final String PLAYER_SUFFIX = " (Sigma#)";

    private MirrorRepositories() {
    }

    /**
     * Gives the system {@code system} of another mod's a repository of its own, in the folder {@code id} of every
     * mirror and called {@code name}, while the game loads.
     *
     * @throws IllegalStateException when a repository of that name is there already
     */
    public static void declare(final ResourceLocation system, final String id, final String name) {
        final MirrorRepository repository = packages(id, name);
        if (byId(repository.id()).isPresent() || BROUGHT.putIfAbsent(system, repository) != null) {
            throw new IllegalStateException("the repository " + id + " of " + system + " is there already");
        }
        KNOWN.add(repository);
    }

    /** The repositories a tape marked {@code mark} holds complete: one, every one, or none for a tape of no mirror. */
    public static List<MirrorRepository> onTape(@Nullable final String mark) {
        return mark == null ? List.of() : EVERYTHING.equals(mark) ? List.copyOf(ALL) : byId(mark).stream().toList();
    }

    /** How many packages a tape of {@code repositories} holds. */
    public static int packagesOf(final List<MirrorRepository> repositories) {
        return repositories.stream().mapToInt(repository -> catalogue(repository).size()).sum();
    }

    /** The repository named {@code id}, if it is one of these or a player's ({@code ppa/<name>}). */
    public static Optional<MirrorRepository> byId(final String id) {
        final String wanted = id.toLowerCase(Locale.ROOT);
        if (wanted.startsWith(PLAYER_PREFIX) && wanted.length() > PLAYER_PREFIX.length()) {
            return Optional.of(player(wanted.substring(PLAYER_PREFIX.length())));
        }
        for (final MirrorRepository repository : ALL) {
            if (repository.id().equals(wanted)) {
                return Optional.of(repository);
            }
        }
        return Optional.empty();
    }

    /** A player's repository of their own Σ# programs, at {@code ppa/<name>}. */
    public static MirrorRepository player(final String name) {
        // Its folder's name, which no name of dots alone may make one above it.
        final String clean = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "").replaceFirst("^\\.+", "");
        return new MirrorRepository(PLAYER_PREFIX + clean, clean + PLAYER_SUFFIX, MirrorRepository.Kind.PLAYER);
    }

    /** The repository a machine running {@code system} installs its programs from, or null for one that has none. */
    @Nullable
    public static MirrorRepository forSystem(@Nullable final OsDef system) {
        if (system == null) {
            return null;
        }
        final MirrorRepository brought = BROUGHT.get(system.id());
        if (brought != null) {
            return brought;
        }
        if (system.platform() == Platform.FRAMES) {
            return MIDSOFT;
        }
        if (system.platform() == Platform.QUINCE) {
            return system.packageManager() == PackageManagerKind.NONE ? null : QUINCE;
        }
        return switch (system.packageManager()) {
            case APT -> system.id().getPath().contains("mint") ? MINT : DEBIAN;
            case DNF -> FEDORA;
            case PACMAN -> ARCH;
            case EMERGE -> GENTOO;
            case NIX -> NIXOS;
            case PKG -> FREEBSD;
            case PKG_ADD -> OPENBSD;
            case PKGSRC -> NETBSD;
            case PKGADD, IPS -> SOLARIX;
            case SWINSTALL -> PK_UX;
            case KEG -> QUINCE;
            case DROIDIX_STORE -> DROIDIX;
            case PCKMGR -> MIDSOFT;
            case NONE -> null;
        };
    }

    /**
     * What {@code repository} holds complete: for a system's packages, an update source or a store, every program
     * that can be installed on its platform; for the boot images, every system a machine can install; for a player's,
     * nothing past what was published to it.
     */
    public static List<MirrorIndex.Entry> catalogue(final MirrorRepository repository) {
        final List<MirrorIndex.Entry> out = new ArrayList<>();
        if (repository.kind() == MirrorRepository.Kind.BOOT_IMAGES) {
            for (final OsDef system : OsRegistry.oses()) {
                out.add(new MirrorIndex.Entry(system.id().getPath(), "1.0", system.footprintMb(), "systems"));
            }
            return out;
        }
        final Platform platform = platformOf(repository);
        if (platform == null) {
            return out;
        }
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.installable() && spec.platforms().contains(platform)) {
                out.add(entryOf(spec));
            }
        }
        return out;
    }

    /** The line a repository's index keeps for {@code spec}. */
    public static MirrorIndex.Entry entryOf(final ProgramSpec spec) {
        return new MirrorIndex.Entry(spec.commandName(), ProgramVersions.of(spec.id()), spec.minDiskMb(),
                sectionOf(spec));
    }

    /** The section {@code spec} is filed in: by what it is, then by the words of its name. */
    public static String sectionOf(final ProgramSpec spec) {
        if (spec.kind() == ProgramKind.SERVICE || spec.kind() == ProgramKind.HYBRID) {
            return "net";
        }
        if (spec.kind() == ProgramKind.DESKTOP_ENVIRONMENT || spec.kind() == ProgramKind.OPERATING_SPACE) {
            return DESKTOPS;
        }
        if (spec.kind() == ProgramKind.NETWORK_ENGINE) {
            return "database";
        }
        final String id = spec.id().getPath();
        for (final String[] section : SECTIONS) {
            for (int i = 1; i < section.length; i++) {
                if (id.contains(section[i])) {
                    return section[0];
                }
            }
        }
        return UTILS;
    }

    private static MirrorRepository packages(final String id, final String name) {
        return new MirrorRepository(id, name, MirrorRepository.Kind.PACKAGES);
    }

    /* The platform whose programs a repository serves. */
    @Nullable
    private static Platform platformOf(final MirrorRepository repository) {
        return switch (repository.id()) {
            case "debian", "mint", "fedora", "arch", "gentoo", "nixos" -> Platform.LINUX;
            case "freebsd" -> Platform.FREEBSD;
            case "openbsd" -> Platform.OPENBSD;
            case "netbsd" -> Platform.NETBSD;
            case "solarix" -> Platform.SOLARIX;
            case "pkux" -> Platform.PK_UX;
            case "midsoft" -> Platform.FRAMES;
            case "quince" -> Platform.QUINCE;
            case "droidix" -> Platform.DROIDIX;
            default -> BROUGHT.entrySet().stream().filter(each -> each.getValue().equals(repository))
                    .map(each -> OsRegistry.getOs(each.getKey())).filter(Objects::nonNull).map(OsDef::platform)
                    .findFirst().orElse(null);
        };
    }
}
