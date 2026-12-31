/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import java.util.ArrayList;
import java.util.List;

/**
 * The two files a NixOS machine is declared in, as they are first written: {@code configuration.nix}, which is the
 * player's from then on, and {@code hardware-configuration.nix}, which says what the machine is made of and is
 * nixos-generate-config's. They are files on the machine's disk, so they read the same in every language.
 */
public final class NixWriter {

    /** The file that says what the machine is made of. */
    public static final String HARDWARE = "hardware-configuration.nix";

    private NixWriter() {
    }

    /**
     * What a configuration is first written with.
     *
     * @param hostName the machine's name
     * @param desktop  the desktop it has, empty for none
     * @param ssh      whether others of its network may sign in
     * @param cron     whether its crontab runs
     * @param services what runs in its background
     * @param account  its account
     * @param packages the names of its programs
     */
    public record Start(String hostName, String desktop, boolean ssh, boolean cron, List<String> services,
                        String account, List<String> packages) {

        public Start {
            services = List.copyOf(services);
            packages = List.copyOf(packages);
        }
    }

    /** Where a file system is mounted, as the hardware's file says it. */
    public record Mounted(String point, String device, String type) {
    }

    /**
     * What a machine is made of.
     *
     * @param early    the modules it needs to find its own disk
     * @param modules  the others it loads as it starts
     * @param platform its processor, as Nix names it: {@code x86_64-linux}
     * @param mounts   its file systems, the root first
     */
    public record Hardware(List<String> early, List<String> modules, String platform, List<Mounted> mounts) {

        public Hardware {
            early = List.copyOf(early);
            modules = List.copyOf(modules);
            mounts = List.copyOf(mounts);
        }
    }

    /** The configuration a machine begins with; {@code desktops} are the names there are, for the line that tells. */
    public static String configuration(final Start start, final List<String> desktops, final String release) {
        final List<String> out = new ArrayList<>(List.of(
                "# The whole computer, in one file. nixos-rebuild switch makes it so.",
                "{ config, pkgs, ... }:",
                "{",
                "  imports = [ ./" + HARDWARE + " ];",
                "",
                "  networking.hostName = \"" + start.hostName() + "\";",
                "  # networking.firewall.allowedTCPPorts = [ 22 80 ];",
                "",
                "  # The desktop: " + oneOf(desktops) + ".",
                start.desktop().isEmpty() ? "  # services.desktopManager." + first(desktops) + ".enable = true;"
                        : "  services.desktopManager." + start.desktop() + ".enable = true;",
                "",
                (start.ssh() ? "  " : "  # ") + "services.openssh.enable = true;"));
        if (start.cron()) {
            out.add("  services.cron.enable = true;");
        }
        start.services().forEach(service -> out.add("  services." + service + ".enable = true;"));
        out.addAll(List.of(
                "",
                "  users.users." + start.account() + " = {",
                "    isNormalUser = true;",
                "    extraGroups = [ \"wheel\" ];",
                "  };",
                "",
                "  environment.systemPackages = with pkgs; [ " + String.join(" ", start.packages())
                        + (start.packages().isEmpty() ? "];" : " ];"),
                "",
                "  boot.loader.systemd-boot.enable = true;",
                "",
                "  system.stateVersion = \"" + release + "\";",
                "}",
                ""));
        return String.join("\n", out);
    }

    /** What the machine is made of, which nixos-generate-config writes again whenever it is asked to. */
    public static String hardware(final Hardware of) {
        final List<String> out = new ArrayList<>(List.of(
                "# What this computer is made of, as nixos-generate-config found it.",
                "# It writes this file again each time it runs: change configuration.nix instead.",
                "{ config, lib, pkgs, ... }:",
                "{",
                "  boot.initrd.availableKernelModules = [ " + quoted(of.early()) + "];",
                "  boot.kernelModules = [ " + quoted(of.modules()) + "];",
                ""));
        for (final Mounted mounted : of.mounts()) {
            out.add("  fileSystems.\"" + mounted.point() + "\" = {");
            out.add("    device = \"" + mounted.device() + "\";");
            out.add("    fsType = \"" + mounted.type() + "\";");
            out.add("  };");
        }
        out.addAll(List.of("  swapDevices = [ ];", "", "  nixpkgs.hostPlatform = \"" + of.platform() + "\";"));
        out.addAll(List.of("}", ""));
        return String.join("\n", out);
    }

    private static String first(final List<String> names) {
        return names.isEmpty() ? "gnome" : names.getFirst();
    }

    /* The names, the last after an "or": gnome, plasma6 or cinnamon. */
    private static String oneOf(final List<String> names) {
        if (names.size() < 2) {
            return first(names);
        }
        return String.join(", ", names.subList(0, names.size() - 1)) + " or " + names.getLast();
    }

    private static String quoted(final List<String> names) {
        final StringBuilder out = new StringBuilder();
        names.forEach(name -> out.append('"').append(name).append("\" "));
        return out.toString();
    }
}
