/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.nix.INixDisc;
import dev.jstech.computers.os.nix.INixShelf;
import dev.jstech.computers.os.nix.NixGeneration;
import dev.jstech.computers.os.nix.NixOptions;
import dev.jstech.computers.os.nix.NixWriter;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NixStepsTest {

    private static final String CONFIGURATION = "/mnt/etc/nixos/configuration.nix";
    private LiveInstallState live;
    private final Disc disc = new Disc();

    @BeforeEach
    void setUp() {
        this.live = new LiveInstallState(LiveInstallState.Distro.NIXOS);
    }

    @Test
    void install_makesTheMachineItsFileSays() {
        this.disks();
        this.does("nixos-generate-config --root /mnt");
        final String written = this.live.fileAt(CONFIGURATION);
        assertTrue(written.contains("networking.hostName = \"nixos\";"));
        assertTrue(this.live.fileAt("/mnt/etc/nixos/hardware-configuration.nix")
                .contains("device = \"/dev/disk/by-label/nixos\";"));
        assertTrue(this.live.writeFileAt(CONFIGURATION, written.replace("\"nixos\"", "\"studio\"")
                .replace("[ ];", "[ pkgs.vim ];").replace("  # services.desktopManager.gnome",
                        "  services.desktopManager.gnome")));
        this.does("nixos-install");
        final LiveTurn reboot = this.live.run("reboot", this.env());
        assertTrue(reboot.complete(), () -> said(reboot));
        assertEquals("studio", this.live.chosenName());
        final NixGeneration made = NixGeneration.read(1, this.live.generation());
        assertEquals(List.of("jsc:gnome", "jsc:vim"), made.ids());
        assertEquals(List.of("wheel"), made.groups());
        assertEquals(List.of("configuration.nix", "hardware-configuration.nix"),
                List.copyOf(this.live.filesOf("/etc/nixos").keySet()));
    }

    @Test
    void install_saysWhatIsWrongAndMakesNothing() {
        this.disks();
        this.does("nixos-generate-config --root /mnt");
        this.live.writeFileAt(CONFIGURATION, "{\n  networking.hostNam = \"studio\";\n}\n");
        final LiveTurn turn = this.live.run("nixos-install", this.env());
        assertFalse(turn.ok());
        assertTrue(said(turn).contains("The option `networking.hostNam' does not exist."));
        assertTrue(said(turn).contains("Did you mean networking.hostName?"), () -> said(turn));
        assertFalse(this.live.run("reboot", this.env()).ok());
    }

    @Test
    void install_needsTheDiskAndTheFile() {
        assertFalse(this.live.run("nixos-generate-config --root /mnt", this.env()).ok(), "nothing is mounted yet");
        this.disks();
        assertTrue(said(this.live.run("nixos-install", this.env())).contains("nixos-generate-config --root /mnt"));
        this.does("nixos-generate-config --root /mnt");
        this.does("umount /mnt/boot");
        assertTrue(said(this.live.run("nixos-install", this.env())).contains("/mnt/boot is not mounted"));
    }

    @Test
    void install_isRefusedWhatCannotBeFetched() {
        this.disks();
        this.does("nixos-generate-config --root /mnt");
        this.live.writeFileAt(CONFIGURATION, "{ services.desktopManager.gnome.enable = true; }");
        this.disc.refusal = Text.literal("unable to download 'gnome'");
        final LiveTurn turn = this.live.run("nixos-install", this.env());
        assertFalse(turn.ok());
        assertTrue(said(turn).contains("error: unable to download 'gnome'"));
    }

    @Test
    void layout_isTheTableAndTheFoldersOfTheSession() {
        this.does("parted /dev/sda -- mklabel gpt");
        this.does("parted /dev/sda -- mkpart ESP fat32 1MB 512MB");
        this.does("parted /dev/sda -- mkpart root ext4 512MB 20GB");
        this.does("parted /dev/sda -- mkpart home ext4 20GB 100%");
        this.does("parted /dev/sda -- set 1 esp on");
        this.does("mkfs.fat -F 32 -n boot /dev/sda1");
        this.does("mkfs.ext4 -L nixos /dev/sda2");
        this.does("mkfs.ext4 /dev/sda3");
        this.does("mount /dev/disk/by-label/nixos /mnt");
        this.does("mount --mkdir /dev/disk/by-label/boot /mnt/boot");
        this.does("mount --mkdir /dev/sda3 /mnt/home");
        final LiveInstallState.Layout layout = this.live.layout(40_960L);
        assertTrue(layout.written() && layout.gpt());
        assertEquals(2, layout.root());
        assertEquals(Map.of("home", 3), layout.folders());
        assertEquals(new LiveInstallState.Layout.Part(3, 20_000L, 20_960L, false, true, ""), layout.parts().get(2));
        assertEquals("nixos", layout.parts().get(1).label());
        final LiveInstallState again = LiveInstallState.deserialize(this.live.serialize());
        assertNotNull(again);
        again.run("lsblk", this.env());
        assertEquals(layout, again.layout(40_960L));
        assertTrue(said(this.live.run("umount /mnt", this.env())).contains("busy"));
        this.does("umount -R /mnt");
    }

    @Test
    void parted_refusesWhatDoesNotFit() {
        assertTrue(said(this.live.run("parted /dev/sda -- mkpart root ext4 1MB 100%", this.env()))
                .contains("unrecognised disk label"));
        this.does("parted -s /dev/sda mklabel gpt");
        this.does("parted /dev/sda -- mkpart ESP fat32 1MB 512MB");
        assertTrue(said(this.live.run("parted /dev/sda -- mkpart root ext4 200MB 100%", this.env()))
                .contains("The closest location we can manage is 512MB"));
        assertTrue(said(this.live.run("parted /dev/sda -- mkpart root ext4 lots 100%", this.env()))
                .contains("invalid token: lots"));
        assertTrue(said(this.live.run("parted /dev/sdz -- print", this.env())).contains("Could not stat device"));
        this.does("parted /dev/sda -- mkpart root ext4 512MB -8GB");
        this.does("parted /dev/sda -- rm 2");
        assertTrue(said(this.live.run("parted /dev/sda -- set 2 esp on", this.env())).contains("doesn't exist"));
    }

    @Test
    void shell_hasOnlyItsOwnTools() {
        assertTrue(said(this.live.run("pacstrap /mnt", this.env())).contains("pacstrap: command not found"));
        assertTrue(said(this.live.run("grub-install /dev/sda", this.env())).contains("command not found"));
        assertEquals("[root@nixos:~]#", this.live.prompt());
        assertTrue(said(this.live.run("nixos-help", this.env())).contains("nixos-generate-config --root /mnt"));
        assertNull(this.live.fileAt(CONFIGURATION));
    }

    private void disks() {
        this.does("parted /dev/sda -- mklabel gpt");
        this.does("parted /dev/sda -- mkpart ESP fat32 1MB 512MB");
        this.does("parted /dev/sda -- mkpart root ext4 512MB 100%");
        this.does("parted /dev/sda -- set 1 esp on");
        this.does("mkfs.fat -F 32 -n boot /dev/sda1");
        this.does("mkfs.ext4 -L nixos /dev/sda2");
        this.does("mount /dev/disk/by-label/nixos /mnt");
        this.does("mount --mkdir /dev/disk/by-label/boot /mnt/boot");
    }

    /* Types a line that has to work, and lets what it starts run to its end. */
    private void does(final String line) {
        final LiveTurn turn = this.live.run(line, this.env());
        assertTrue(turn.ok(), () -> line + ": " + said(turn));
        if (turn.tool() != null) {
            turn.tool().begin(0L);
            turn.tool().advance(1_000_000L, null);
            assertTrue(turn.tool().over(), line);
        }
    }

    private LiveInstallState.Env env() {
        return new LiveInstallState.Env(List.of(new LiveInstallState.Device("sda", 40_960)), true, 0L, 4, 2_000, 1,
                true, 30_000L, false, (typed, byCategory) -> null, "x86_64", this.disc);
    }

    private static String said(final LiveTurn turn) {
        return String.join("\n", turn.lines().stream().map(CliLine::text).toList());
    }

    /* A machine with a Mirror that has GNOME and vim. */
    private static final class Disc implements INixDisc, INixShelf {

        private Text refusal;

        @Override
        public NixOptions options() {
            return new NixOptions(this);
        }

        @Override
        public NixWriter.Hardware hardware(final List<NixWriter.Mounted> mounts) {
            return new NixWriter.Hardware(List.of("ahci", "sd_mod"), List.of("kvm"), "x86_64-linux", mounts);
        }

        @Override
        public List<String> usual() {
            return List.of("gnome");
        }

        @Override
        public int networkCards() {
            return 1;
        }

        @Override
        public Text refuses(final List<String> programs) {
            return this.refusal;
        }

        @Override
        public int sizeMb(final String program) {
            return 200;
        }

        @Override
        public int systemMb() {
            return 6_144;
        }

        @Override
        public List<Entry> desktops() {
            return List.of(new Entry("gnome", "jsc:gnome", "46", 0, false));
        }

        @Override
        public List<Entry> services() {
            return List.of();
        }

        @Override
        public Entry program(final String name) {
            return name.equals("vim") ? new Entry("vim", "jsc:vim", "9.1", 0, false) : null;
        }

        @Override
        public List<String> programs() {
            return List.of("vim");
        }
    }
}
