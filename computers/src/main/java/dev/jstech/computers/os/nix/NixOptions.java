/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The options a machine's configuration may set (computers/docs/design/nixos.md): the ones every machine has, and those
 * that come of what there is for this one, a desktop, a service or a program each bringing its own.
 *
 * <p>An option that sets nothing in this world, the time zone or the keyboard, is known all the same, so a
 * configuration written for a real machine is read here; it is said that it sets nothing.
 */
public final class NixOptions {

    private final INixShelf shelf;
    private final List<Option> all = new ArrayList<>();

    static final String HOST_NAME = "networking.hostName";
    static final String FIREWALL = "networking.firewall.enable";
    static final String TCP_PORTS = "networking.firewall.allowedTCPPorts";
    static final String UDP_PORTS = "networking.firewall.allowedUDPPorts";
    static final String PACKAGES = "environment.systemPackages";
    static final String IMPORTS = "imports";
    static final String SSH = "services.openssh.enable";
    static final String CRON = "services.cron.enable";
    static final String LOADER = "boot.loader.systemd-boot.enable";
    static final String DESKTOP = "services.desktopManager.";
    /* Where a desktop's switch stood before it had a place of its own, which many a configuration still says. */
    static final String OLD_DESKTOP = "services.xserver.desktopManager.";
    static final String USERS = "users.users.";
    static final String SERVICES = "services.";
    static final String PROGRAMS = "programs.";
    static final String CONTAINERS = "services.harborer.containers.";
    static final String ENABLE = ".enable";
    static final String DATABASES = ".databases";
    static final String NORMAL_USER = ".isNormalUser";
    static final String GROUPS = ".extraGroups";
    static final String THEIR_PACKAGES = ".packages";
    static final String IMAGE = ".image";
    static final String PORTS = ".ports";
    /* Stands for the name the player gives: a person's, a container's. */
    private static final String ANY = "*";
    /* The most names an error offers for a wrong one. */
    private static final int MOST_MEANT = 3;

    /** The kinds of value an option takes. */
    public enum Kind {
        FLAG("boolean"), WORDS("string"), NUMBER("signed integer"), PORT_LIST("list of 16 bit unsigned integer"),
        WORD_LIST("list of string"), PACKAGE_LIST("list of package"), FILE_LIST("list of module"), ANYTHING("anything");

        private final String shown;

        Kind(final String shown) {
            this.shown = shown;
        }

        /** What nixos-rebuild calls it. */
        String shown() {
            return this.shown;
        }
    }

    /** What an option does here: it sets something, it is read and sets nothing, or a tool wrote it for itself. */
    enum Weight {
        SETS, SETS_NOTHING, TOOLS_OWN
    }

    /** An option: its name, with a star where the player names something, what it takes and what it does. */
    record Option(String name, Kind kind, Weight weight) {
    }

    public NixOptions(final INixShelf shelf) {
        this.shelf = shelf;
        this.everyMachines();
        this.shelfs();
    }

    /** How many options there are to set. */
    public int count() {
        return this.all.size();
    }

    /** The option written out as {@code typed}, or null when there is none. */
    @Nullable
    Option find(final String typed) {
        final String[] parts = typed.split("\\.");
        for (final Option option : this.all) {
            if (option.name().equals(typed) || option.name().contains(ANY) && matches(option.name().split("\\."),
                    parts)) {
                return option;
            }
        }
        return typed.startsWith(PROGRAMS) && typed.endsWith(ENABLE)
                && this.shelf.program(named(typed, PROGRAMS, ENABLE)) != null
                ? new Option(typed, Kind.FLAG, Weight.SETS) : null;
    }

    /**
     * How much of a name no option has begins as one does: {@code services.desktopManager.plasma7} of
     * {@code services.desktopManager.plasma7.enable}, which is what is said not to exist.
     */
    String unknownPart(final String typed) {
        final String[] parts = typed.split("\\.");
        final StringBuilder so = new StringBuilder();
        for (final String part : parts) {
            so.append(so.isEmpty() ? "" : ".").append(part);
            if (!this.begins(so.toString())) {
                return so.toString();
            }
        }
        return typed;
    }

    /** The options a wrong name may have been meant for, the likeliest first, whole or as far as they differ. */
    List<String> meant(final String unknown) {
        final int dot = unknown.lastIndexOf('.');
        final String under = dot < 0 ? "" : unknown.substring(0, dot + 1);
        final String wrong = unknown.substring(dot + 1);
        final Set<String> beside = new LinkedHashSet<>();
        for (final Option option : this.all) {
            if (option.name().startsWith(under) && option.name().length() > under.length()) {
                final String rest = option.name().substring(under.length());
                final int next = rest.indexOf('.');
                final String step = next < 0 ? rest : rest.substring(0, next);
                if (!step.equals(ANY)) {
                    beside.add(step);
                }
            }
        }
        final List<String> near = near(wrong, beside, beside.size() <= MOST_MEANT + 1);
        final List<String> out = new ArrayList<>();
        for (final String one : near) {
            // The first is said whole, and the ones after it by what sets them apart.
            out.add(out.isEmpty() ? under + one : one);
        }
        return out;
    }

    /** The names of programs a wrong one may have been meant for, the likeliest first. */
    List<String> programsLike(final String wrong) {
        return near(wrong, this.shelf.programs(), false);
    }

    /**
     * The options, or the pieces of their names, that go on from what is typed: up to the next dot of each, so that a
     * name is ended a piece at a time.
     */
    public List<String> goingOn(final String typed) {
        final Set<String> out = new LinkedHashSet<>();
        for (final Option option : this.all) {
            if (option.name().startsWith(typed) && !option.name().equals(typed)) {
                final int next = option.name().indexOf('.', typed.length());
                final String so = next < 0 ? option.name() : option.name().substring(0, next + 1);
                out.add(so.endsWith(ANY + ".") ? so.substring(0, so.length() - 2) : so);
            }
        }
        out.remove(typed);
        return List.copyOf(out);
    }

    /** The programs whose names go on from what is typed. */
    public List<String> programsGoingOn(final String typed) {
        return this.shelf.programs().stream().filter(name -> name.startsWith(typed)).toList();
    }

    INixShelf shelf() {
        return this.shelf;
    }

    /** What the player named in an option between its two ends: {@code museum} of a container's image. */
    static String named(final String option, final String from, final String to) {
        return option.substring(from.length(), Math.max(from.length(), option.length() - to.length()));
    }

    private void everyMachines() {
        this.sets(IMPORTS, Kind.FILE_LIST);
        this.sets(HOST_NAME, Kind.WORDS);
        this.sets(FIREWALL, Kind.FLAG);
        this.sets(TCP_PORTS, Kind.PORT_LIST);
        this.sets(UDP_PORTS, Kind.PORT_LIST);
        this.sets(PACKAGES, Kind.PACKAGE_LIST);
        this.sets(SSH, Kind.FLAG);
        this.sets(CRON, Kind.FLAG);
        this.sets(LOADER, Kind.FLAG);
        this.sets(USERS + ANY + NORMAL_USER, Kind.FLAG);
        this.sets(USERS + ANY + GROUPS, Kind.WORD_LIST);
        this.sets(USERS + ANY + THEIR_PACKAGES, Kind.PACKAGE_LIST);
        this.sets("system.stateVersion", Kind.WORDS);
        for (final String idle : List.of("time.timeZone", "i18n.defaultLocale", "console.keyMap", "console.font",
                "services.xserver.xkb.layout", "services.xserver.layout", USERS + ANY + ".description",
                USERS + ANY + ".initialPassword", USERS + ANY + ".shell")) {
            this.all.add(new Option(idle, Kind.WORDS, Weight.SETS_NOTHING));
        }
        for (final String idle : List.of("networking.networkmanager.enable", "networking.wireless.enable",
                "networking.useDHCP", "services.xserver.enable", "services.displayManager.gdm.enable",
                "services.displayManager.sddm.enable", "services.xserver.displayManager.gdm.enable",
                "services.xserver.displayManager.lightdm.enable", "services.printing.enable",
                "services.pipewire.enable", "services.pipewire.alsa.enable", "services.pipewire.pulse.enable",
                "security.rtkit.enable", "hardware.graphics.enable", "hardware.bluetooth.enable",
                "nixpkgs.config.allowUnfree", "boot.loader.efi.canTouchEfiVariables", "programs.zsh.enable")) {
            this.all.add(new Option(idle, Kind.FLAG, Weight.SETS_NOTHING));
        }
        // What nixos-generate-config writes down of the machine, for whoever reads it.
        for (final String own : List.of("boot.initrd.availableKernelModules", "boot.initrd.kernelModules",
                "boot.kernelModules", "boot.extraModulePackages", "fileSystems.*.device", "fileSystems.*.fsType",
                "fileSystems.*.options", "swapDevices", "nixpkgs.hostPlatform",
                "hardware.cpu.intel.updateMicrocode", "hardware.cpu.amd.updateMicrocode")) {
            this.all.add(new Option(own, Kind.ANYTHING, Weight.TOOLS_OWN));
        }
    }

    private void shelfs() {
        for (final INixShelf.Entry desktop : this.shelf.desktops()) {
            this.sets(DESKTOP + desktop.name() + ENABLE, Kind.FLAG);
            this.sets(OLD_DESKTOP + desktop.name() + ENABLE, Kind.FLAG);
        }
        for (final INixShelf.Entry service : this.shelf.services()) {
            this.sets(SERVICES + service.name() + ENABLE, Kind.FLAG);
            if (service.engine()) {
                this.sets(SERVICES + service.name() + DATABASES, Kind.WORD_LIST);
            }
            if (CONTAINERS.startsWith(SERVICES + service.name() + ".")) {
                this.sets(CONTAINERS + ANY + IMAGE, Kind.WORDS);
                this.sets(CONTAINERS + ANY + PORTS, Kind.WORD_LIST);
            }
        }
        for (final String program : this.shelf.programs()) {
            this.sets(PROGRAMS + program + ENABLE, Kind.FLAG);
        }
    }

    private void sets(final String name, final Kind kind) {
        this.all.add(new Option(name, kind, Weight.SETS));
    }

    /* Whether some option's name is that, or goes on from it after a dot. */
    private boolean begins(final String typed) {
        final String[] parts = typed.split("\\.");
        for (final Option option : this.all) {
            final String[] pattern = option.name().split("\\.");
            if (pattern.length >= parts.length) {
                boolean same = true;
                for (int i = 0; i < parts.length && same; i++) {
                    same = pattern[i].equals(ANY) || pattern[i].equals(parts[i]);
                }
                if (same) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matches(final String[] pattern, final String[] parts) {
        // A place in the tree of folders is one name, though it has dots of its own.
        if (pattern.length != parts.length) {
            return pattern.length == 3 && parts.length > 3 && pattern[0].equals("fileSystems")
                    && parts[0].equals(pattern[0]) && parts[parts.length - 1].equals(pattern[2]);
        }
        for (int i = 0; i < pattern.length; i++) {
            if (!pattern[i].equals(ANY) && !pattern[i].equals(parts[i])) {
                return false;
            }
        }
        return true;
    }

    /* The names nearest the wrong one: a few letters apart, or all of them where there are few to choose from. */
    private static List<String> near(final String wrong, final Iterable<String> names, final boolean all) {
        final List<String> out = new ArrayList<>();
        final int most = Math.max(2, wrong.length() / 3);
        for (final String name : names) {
            if (all || apart(wrong, name) <= most || wrong.length() > 2 && name.startsWith(wrong)) {
                out.add(name);
            }
        }
        out.sort(Comparator.comparingInt(name -> apart(wrong, name)));
        return out.subList(0, Math.min(MOST_MEANT, out.size()));
    }

    /* How many letters have to be put in, taken out or changed to make one word of the other. */
    private static int apart(final String one, final String other) {
        int[] row = new int[other.length() + 1];
        for (int j = 0; j < row.length; j++) {
            row[j] = j;
        }
        for (int i = 1; i <= one.length(); i++) {
            final int[] next = new int[row.length];
            next[0] = i;
            for (int j = 1; j < row.length; j++) {
                next[j] = Math.min(Math.min(next[j - 1], row[j]) + 1,
                        row[j - 1] + (one.charAt(i - 1) == other.charAt(j - 1) ? 0 : 1));
            }
            row = next;
        }
        return row[other.length()];
    }
}
