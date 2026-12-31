/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.boot.BootLines;
import dev.jstech.computers.os.boot.BootManager;
import dev.jstech.computers.os.boot.BootMenu;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.MountedFolders;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.computers.os.media.LiveMedium;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.os.nix.NixActivation;
import dev.jstech.computers.os.nix.NixGeneration;
import dev.jstech.computers.os.nix.NixGenerations;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TerminalHand;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A NixOS machine: installed by hand from its second disc, made again from its one file, taken back to an older
 * generation, and with a folder of its own on a partition of its own.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NixosGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final int SETTLE = 8;
    private static final int A_WHOLE_INSTALL = 12_000;
    private static final int LONG = 4_000;
    private static final String CONFIGURATION = "/mnt/etc/nixos/configuration.nix";
    private static final String VIM = "jsc:vim";
    private static final String GNOME = "jsc:gnome";
    private static final String KNOT = "jsc:knot";

    private NixosGameTests() {
    }

    /** From the disc that starts at a prompt to a machine that is what its file says, its home on its own partition. */
    @GameTest(template = ARENA, timeoutTicks = A_WHOLE_INSTALL)
    public static void byHand_makesTheMachineItsFileSays(final GameTestHelper helper) {
        final MainframeBlockEntity machine = machineWithDisc(helper);
        TestMirrors.across(TestWorldBuilder.forGameTest(helper), WHERE);
        final TerminalAt term = new TerminalAt(machine, helper.getLevel());
        final GameTestSequence steps = helper.startSequence().thenExecuteAfter(SETTLE, () -> {
            helper.assertTrue(LiveMedium.holding(helper.getLevel(), machine, LiveInstallState.Distro.NIXOS)
                    == LiveMedium.Answer.PRESENT, "the second disc is one to install by hand from");
            machine.console().startLiveInstall(LiveInstallState.Distro.NIXOS);
            helper.assertTrue("[root@nixos:~]#".equals(term.prompt()), "a root prompt: " + term.prompt());
        });
        for (final String line : List.of("parted /dev/sda -- mklabel gpt",
                "parted /dev/sda -- mkpart ESP fat32 1MB 512MB", "parted /dev/sda -- mkpart root ext4 512MB 60GB",
                "parted /dev/sda -- mkpart home ext4 60GB 100%", "parted /dev/sda -- set 1 esp on",
                "mkfs.fat -F 32 -n boot /dev/sda1", "mkfs.ext4 -L nixos /dev/sda2", "mkfs.ext4 -L home /dev/sda3",
                "mount /dev/disk/by-label/nixos /mnt", "mount --mkdir /dev/disk/by-label/boot /mnt/boot",
                "mount --mkdir /dev/disk/by-label/home /mnt/home", "nixos-generate-config --root /mnt")) {
            typed(helper, steps, term, line);
        }
        steps.thenExecute(() -> {
            final LiveInstallState live = machine.console().liveInstall();
            final String written = live.fileAt(CONFIGURATION);
            helper.assertTrue(written != null, "the tools write a file to begin from");
            helper.assertTrue(live.writeFileAt(CONFIGURATION, written.replace("\"nixos\"", "\"studio\"")
                    .replace("[ ];", "[ vim ];").replace("  # services.desktopManager.gnome",
                            "  services.desktopManager.gnome")), "the file is the player's to change");
        });
        typed(helper, steps, term, "nixos-install");
        steps.thenExecute(() -> {
            final String said = term.type("reboot");
            helper.assertTrue(rl("nixos").equals(machine.installedOsId()), "the machine runs what was made: " + said);
            helper.assertTrue(machine.console().chosenHostname().equals("studio"), "by the name in the file");
            helper.assertTrue(machine.console().isInstalled(GNOME) && machine.console().isInstalled(VIM),
                    "with the desktop and the program it asks for: " + machine.console().installed());
            helper.assertTrue(term.prompt().equals("[player@studio:~]$"), "its own prompt: " + term.prompt());
            final ItemStack disk = machine.systemDisk();
            helper.assertTrue(DiskPartitions.layout(disk).partitions().size() == 3
                    && DiskPartitions.table(disk).open() == 2 && MountedFolders.of(disk).get("home") == 3,
                    "the table made by hand is the disk's: " + DiskPartitions.layout(disk));
            term.type("echo hello > ~/notes.txt");
            helper.assertTrue(term.type("cat ~/notes.txt").contains("hello"), "a file of the home folder reads back");
            helper.assertTrue(DiskFilesystem.read(DiskPartitions.view(disk, 3), "player/notes.txt").orElse("")
                    .contains("hello"), "and lies on the partition the folder is on: "
                    + DiskFiles.of(DiskPartitions.view(disk, 3)).files().keySet());
            helper.assertTrue(term.type("df").lines().anyMatch(line -> line.startsWith("/dev/sda3")
                    && line.endsWith(" /home")), "df shows the folder's own partition: " + term.type("df"));
            final String home = term.type("df /home/player");
            helper.assertTrue(home.contains("/dev/sda3") && !home.contains("/dev/sda2"),
                    "and it alone for a file that is on it: " + home);
            helper.assertTrue(term.type("lsblk").lines().anyMatch(line -> line.contains("sda3")
                    && line.endsWith(" /home")), "and so does lsblk: " + term.type("lsblk"));
        }).thenSucceed();
    }

    /** The graphical install writes the same files, and the file rules the machine from then on. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void rebuild_makesTheMachineWhatTheFileSaysAndBack(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(WHERE, rl("nixos"));
        helper.startSequence().thenExecuteAfter(SETTLE, () -> {
            helper.assertTrue(pc.console().isInstalled(GNOME), "the system comes with its desktop");
            final TerminalHand term = new TerminalHand(pc, helper.getLevel());
            final String dry = term.type("nixos-rebuild dry-activate");
            helper.assertTrue(dry.contains("Nothing is different from generation 1"),
                    "the file says what the machine is: " + dry);
            write(pc, config(pc).replace("services.desktopManager.gnome.enable", "services.desktopManager.gnom.enable"));
            final String wrong = term.type("nixos-rebuild switch");
            helper.assertTrue(wrong.contains("does not exist") && wrong.contains("services.desktopManager.gnome")
                    && wrong.contains("Nothing was changed"), "what is wrong is told, and where: " + wrong);
            write(pc, config(pc).replace("services.desktopManager.gnom.enable = true",
                    "services.desktopManager.gnome.enable = false").replace("networking.hostName = \"nixos\"",
                    "networking.hostName = \"bench\"").replace("# networking.firewall", "networking.firewall"));
            final String made = term.type("nixos-rebuild switch");
            helper.assertFalse(pc.console().isInstalled(GNOME), "what the file no longer asks for goes: " + made);
            helper.assertTrue(pc.console().isInstalled(VIM), "and what it asks for stays");
            helper.assertTrue(pc.console().chosenHostname().equals("bench"), "the name is the file's");
            helper.assertTrue(pc.console().firewall().rules().size() == 2, "and so are the ports: "
                    + pc.console().firewall());
            final String list = term.type("nixos-rebuild list-generations");
            helper.assertTrue(list.contains("2 current") && list.contains("the first one"), list);
            final BootMenu menu = BootLines.menuFor(pc, 0);
            helper.assertTrue(menu.manager() == BootManager.SYSTEMD_BOOT && menu.defaultIndex() == 0
                    && menu.entries().get(1).against().stream().anyMatch(line -> line.contains("gnome")),
                    "the menu says how the older one is not as the newest: " + menu);
            final String back = term.type("nixos-rebuild switch --rollback");
            helper.assertTrue(pc.console().isInstalled(GNOME) && pc.console().chosenHostname().equals("nixos"),
                    "going back needs no Mirror: what it needs is in the store: " + back);
            helper.assertTrue(NixGenerations.startsBy(pc.systemDisk()) == 1, "and it is what the machine starts");
            NixActivation.start(pc, helper.getLevel(), 2);
            final NixGeneration now = NixGenerations.running(pc.systemDisk());
            helper.assertTrue(now != null && now.number() == 2 && !pc.console().isInstalled(GNOME)
                    && NixGenerations.startsBy(pc.systemDisk()) == 1, "one picked at the menu is for that start alone");
            helper.assertTrue(term.type("nixos-rebuild switch --rollback").contains("no generation before 1"),
                    "there is none before the first");
        }).thenSucceed();
    }

    /** Programs come from the Mirror; one in a nix-shell is there until it is left, and old generations give room. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void shell_hasAProgramUntilItIsLeft(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        net.mainframe().installOs(rl("nixos"));
        TestMirrors.whole(net.mainframe());
        final MainframeBlockEntity machine = net.mainframe();
        helper.startSequence().thenExecuteAfter(SETTLE, () -> {
            helper.assertTrue(rl("nixos").equals(machine.installedOsId()), "it runs " + machine.installedOsId());
            final TerminalHand term = new TerminalHand(machine, helper.getLevel());
            final String fetched = term.type("nix-shell -p knot");
            helper.assertTrue(machine.console().isInstalled(KNOT) && term.prompt().startsWith("[nix-shell:"),
                    "it is there, in a shell of its own: " + term.prompt() + fetched);
            term.type("exit");
            helper.assertTrue(!machine.console().isInstalled(KNOT) && !term.prompt().startsWith("[nix-shell:"),
                    "and goes with the shell");
            write(machine, config(machine).replace("[ vim ]", "[ knot ]"));
            final String made = term.type("nixos-rebuild switch");
            helper.assertTrue(machine.console().isInstalled(KNOT) && !machine.console().isInstalled(VIM),
                    "the Mirror brings what the file asks for: " + made);
            helper.assertTrue(NixActivation.storeMb(machine) > 0, "the older generation's program is still on the disk");
            helper.assertTrue(term.type("nix-collect-garbage -d").contains("removing generation 1"),
                    "until it is let go of");
            helper.assertTrue(NixActivation.storeMb(machine) == 0 && NixGenerations.on(machine.systemDisk()).size() == 1,
                    "which gives its room back");
        }).thenSucceed();
    }

    private static String config(final IOsHost machine) {
        return DiskFilesystem.read(machine.systemDisk(), NixGenerations.CONFIG).orElse("");
    }

    private static void write(final IOsHost machine, final String text) {
        NixGenerations.lay(machine.systemDisk(), NixGenerations.CONFIG, text);
    }

    /** Types a line, and waits for whatever it left running to give the prompt back. */
    private static void typed(final GameTestHelper helper, final GameTestSequence steps, final TerminalAt term,
                              final String line) {
        steps.thenExecute(() -> term.type(line));
        steps.thenWaitUntil(() -> helper.assertFalse(term.busy(), "a tool is still in front of the terminal"));
    }

    private static ResourceLocation rl(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /** A running machine of the modern firmware with a blank disk, and beside it a drive with NixOS's second disc. */
    private static MainframeBlockEntity machineWithDisc(final GameTestHelper helper) {
        helper.setBlock(WHERE, ComputingModule.MAINFRAME.get());
        if (!(helper.getBlockEntity(WHERE) instanceof MainframeBlockEntity machine)) {
            throw new IllegalStateException("no mainframe at " + WHERE);
        }
        final ItemStackHandler parts = machine.getInventory();
        parts.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
        parts.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START, new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
        parts.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START, new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        parts.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(ComputingModule.PSU_650G.get()));
        parts.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START, new ItemStack(ComputingModule.GPU_HD_7970.get()));
        parts.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        machine.togglePower();
        final BlockPos beside = WHERE.east();
        helper.setBlock(beside, ComputingModule.DVD_DRIVE.get());
        if (!(helper.getBlockEntity(beside) instanceof MediaReaderBlockEntity reader)) {
            throw new IllegalStateException("no drive at " + beside);
        }
        reader.mediaSlot().setStackInSlot(0, InstallerStacks.byHand(OsRegistry.getOs(rl("nixos"))));
        return machine;
    }
}
