/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CaseFront;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.machine.PlayerBuilds;
import dev.jstech.computers.machine.SystemImage;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.edit.project.OsProject;
import dev.jstech.computers.os.edit.project.SystemPartsTemplate;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.player.PlayerSystem;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.os.player.SystemRun;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.SigmaError;
import dev.jstech.computers.sigma.SystemFacts;
import dev.jstech.computers.vm.program.InputSent;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraNetwork;
import dev.jstech.tests.testkit.computers.TerminalHand;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A system written in parts (computers/docs/design/player-systems.md): its project file and its folders built at a
 * prompt into a boot sector, a kernel image and its programs, kept by the world with an image and install files beside
 * it; installed, it comes up from its boot sector into its kernel, whose keyboard driver and tty hand what the player
 * types to its shell, which reaches the kernel with a system call.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SystemPartsGameTests {

    private static final String BENCH = "bench";
    private static final String ARENA = "empty";
    private static final int TIMEOUT = 2_400;
    private static final int TRANSCRIPT = 1_200;
    private static final int ENTER = 257;
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);

    private SystemPartsGameTests() {
    }

    /** The build says what it made of each part, writes the files a machine boots and keeps the system. */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void partsBuild_writesEveryPartAndItsImageAndKeepsTheSystem(final GameTestHelper helper) {
        final EraNetwork network = EraNetwork.lay(TestWorldBuilder.forGameTest(helper), EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning(), "the computer is up"))
                .thenExecute(() -> {
                    final TerminalHand hand = build(helper, computer, "Ember", template("Ember"));
                    final String said = hand.transcript(TRANSCRIPT);
                    for (final String line : List.of("-> boot.bin", "-> kernel.img", "4 drivers",
                            "fs_fat (the mod's library)", "checks   boot entry", "6 of 24 system calls")) {
                        helper.assertTrue(said.contains(line), "the build says '" + line + "'; got " + said);
                    }
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    for (final String file : List.of("/ember/obj/boot.bin", "/ember/obj/kernel.img",
                            "/ember/obj/shell.asm", "/ember/obj/setup.asm", "/ember/out/Ember-1.0.img",
                            "/ember/out/media/setup.exe", "/ember/out/media/autorun.inf",
                            "/ember/out/media/sources/install.img")) {
                        helper.assertTrue(cli.readFile(file).ok(), "the build wrote " + file);
                    }
                    // What it builds on the way is kept apart from the sources, none of it loose beside them.
                    for (final String loose : List.of("/ember/boot.bin", "/ember/kernel.img", "/ember/shell.asm")) {
                        helper.assertTrue(!cli.readFile(loose).ok(), "the build leaves nothing loose: " + loose);
                    }
                    // Installed, the system has its boot sector and kernel at its own root, where its boot reads them.
                    final Map<String, String> kept = PlayerSystems.withFiles(idOf("Ember")).files();
                    helper.assertTrue(kept.containsKey("boot.bin") && kept.containsKey("kernel.img")
                            && kept.containsKey("shell.asm") && !kept.containsKey("obj/boot.bin"),
                            "the kept system holds its pieces at its root; got " + kept.keySet());
                    final SystemImage image = SystemImage.read(cli.readFile("/ember/out/Ember-1.0.img").message()
                            .english());
                    helper.assertTrue(image != null && image.system().equals(idOf("Ember")),
                            "the image names the system the world keeps; got " + image);
                    helper.assertTrue(PlayerSystems.withFiles(idOf("Ember")) != null, "the world keeps the system");
                })
                .thenSucceed();
    }

    /** A kernel with no memory manager is refused before anything is written, saying what it lacks. */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void partsBuild_refusesAKernelWithNoMemoryManager(final GameTestHelper helper) {
        final EraNetwork network = EraNetwork.lay(TestWorldBuilder.forGameTest(helper), EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning(), "the computer is up"))
                .thenExecute(() -> {
                    final Map<String, String> files = template("Ash");
                    files.remove("kernel/mm.sg");
                    final TerminalHand hand = write(computer, helper, "ash", files);
                    final String said = hand.type("sigma build --os ash");
                    helper.assertTrue(said.contains(SigmaError.NO_MEMORY_MANAGER.code()),
                            "the build says the kernel has no memory manager; got " + hand.transcript(TRANSCRIPT));
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    helper.assertTrue(!cli.readFile("/ash/obj/boot.bin").ok()
                            && !cli.readFile("/ash/obj/kernel.img").ok(), "and writes nothing");
                    helper.assertTrue(PlayerSystems.withFiles(idOf("Ash")) == null, "nor keeps a system");
                })
                .thenSucceed();
    }

    /**
     * Installed, the system comes up from its boot sector into kmain, whose lines show on the screen; the keys typed
     * at the monitor reach the shell as a line, through the keyboard's interrupt and the tty, and the shell's time
     * command reaches the kernel's syscall.
     */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void kernel_bootsFromItsSectorAndItsShellAnswersWhatIsTyped(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final EraNetwork network = EraNetwork.lay(world, EraKit.STANDARD);
        final PersonalComputerBlockEntity second = EraNetwork.secondComputer(world, EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning() && second.isRunning(),
                        "both computers are up"))
                .thenExecute(() -> {
                    build(helper, computer, "Cinder", template("Cinder"));
                    second.togglePower();
                    second.formatDisk(0);
                    helper.assertTrue(second.installOs(idOf("Cinder")), "the system installs");
                    second.togglePower();
                })
                .thenWaitUntil(() -> helper.assertTrue(second.isRunning() && second.systemRun() != null
                        && second.systemRun().done(), "the kernel comes up; " + state(second)))
                .thenWaitUntil(() -> {
                    final String shown = screen(second);
                    for (final String line : List.of("Cinder boot 1.0", "loading kernel.img", "Cinder kernel 1.0",
                            "memory   ", "sched    round robin", "init     starting the shell", "Cinder 1.0")) {
                        helper.assertTrue(shown.contains(line), "the screen shows '" + line + "'; got " + shown);
                    }
                })
                .thenExecute(() -> type(second, "help"))
                .thenWaitUntil(() -> helper.assertTrue(screen(second).contains("help  time  exit"),
                        "the shell answers the line typed; got " + screen(second)))
                .thenExecute(() -> type(second, "time"))
                .thenWaitUntil(() -> helper.assertTrue(screen(second).contains("tick "),
                        "the shell's system call reaches the kernel; got " + screen(second)))
                .thenSucceed();
    }

    /** An image reads back as it was written, and a text that is no image is none. */
    @GameTest(template = ARENA)
    public static void systemImage_readsBackWhatItWrote(final GameTestHelper helper) {
        final SystemImage image = new SystemImage(idOf("Ember"), "Ember 1.0", "Alex", "64 MB, x86-64");
        helper.assertTrue(image.equals(SystemImage.read(image.write())), "the image reads back whole");
        helper.assertTrue(SystemImage.read("[system]\nname=Ember\n") == null, "a project file is no image");
        helper.succeed();
    }

    /** An image burned onto a blank disc makes it a disc that installs the system, as a build onto one does. */
    @GameTest(template = ARENA)
    public static void burn_makesABlankDiscOneThatInstallsTheSystem(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final ResourceLocation id = idOf("Flint");
        PlayerSystems.get(level.getServer()).put(new PlayerSystem(id, facts("Flint"), "flint", Map.of()));
        final PersonalComputerBlockEntity pc = legacyWithACdDrive(helper);
        final CaseFront front = pc.front();
        front.tray(0).press(level, pc.getBlockPos());
        front.insert(0, new ItemStack(ComputingModule.CD_RW.get()));
        front.tray(0).press(level, pc.getBlockPos());
        final IMediaDrive drive = MachineMedia.of(pc, level).find(front.volume(0));
        helper.assertTrue(drive != null, "the machine has its CD drive");
        final SystemImage image = new SystemImage(id, "Flint 1.0", "Alex", "64 MB, x86-64");
        PlayerBuilds.burn(pc, level, image, drive.pos().asLong());
        final ItemStack burned = MachineMedia.of(pc, level).find(front.volume(0)).medium();
        helper.assertTrue(MediaItem.kind(burned) == MediaKind.OS_INSTALL && id.equals(MediaItem.payload(burned)),
                "the disc installs the system; got " + MediaItem.kind(burned) + " " + MediaItem.payload(burned));
        helper.succeed();
    }

    /* Every file of a new system called {@code name}, its project file saying Alex wrote it. */
    private static Map<String, String> template(final String name) {
        final Map<String, String> files = new LinkedHashMap<>(SystemPartsTemplate.files(name));
        files.put(name + "." + OsProject.EXTENSION, new OsProject(name, "1.0", "Alex", "Standard", "X86_64", 64,
                OsProject.FS_FAT).write());
        return files;
    }

    /* Writes the files into the system's folder and builds it at the computer's prompt. */
    private static TerminalHand build(final GameTestHelper helper, final PersonalComputerBlockEntity computer,
                                      final String name, final Map<String, String> files) {
        final String folder = name.toLowerCase(Locale.ROOT);
        final TerminalHand hand = write(computer, helper, folder, files);
        final String built = hand.type("sigma build --os " + folder);
        helper.assertTrue(PlayerSystems.withFiles(idOf(name)) != null, "the system builds; got " + built + "\n"
                + hand.transcript(TRANSCRIPT));
        return hand;
    }

    /* The files in {@code folder} on the computer, and a hand at its prompt in the disk's root. */
    private static TerminalHand write(final PersonalComputerBlockEntity computer, final GameTestHelper helper,
                                      final String folder, final Map<String, String> files) {
        for (final String id : new String[] {"sgsc", "scc", "sigma"}) {
            computer.console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, id).toString());
        }
        for (final Map.Entry<String, String> file : files.entrySet()) {
            final String path = folder + "/" + file.getKey();
            DiskFilesystem.write(computer.systemDisk(), path, FileType.ofPath(path), file.getValue(), Long.MAX_VALUE,
                    FilesystemKind.HIERARCHICAL);
        }
        final TerminalHand hand = new TerminalHand(computer, helper.getLevel());
        hand.type("cd \\");
        hand.type("cd /");
        return hand;
    }

    /* Types a line at the monitor of a machine running a kernel of the player's: each key, then Enter. */
    private static void type(final PersonalComputerBlockEntity machine, final String line) {
        final SystemRun run = machine.systemRun();
        for (int i = 0; i < line.length(); i++) {
            machine.programs().deliverKernelKey(run, new InputSent(InputSent.CHAR, 0, line.substring(i, i + 1), 0,
                    0, 0));
        }
        machine.programs().deliverKernelKey(run, new InputSent(InputSent.KEY, ENTER, "", 0, 0, 0));
    }

    /* The text on the screen of a machine running a player's system, a row a line. */
    private static String screen(final PersonalComputerBlockEntity machine) {
        final SystemRun run = machine.systemRun();
        return run == null ? "no system" : String.join("\n", run.screen().rows());
    }

    /* How a machine running a player's system stands, for a failure to say. */
    private static String state(final PersonalComputerBlockEntity machine) {
        final SystemRun run = machine.systemRun();
        return "running " + machine.isRunning() + ", os " + machine.installedOsId() + ", halted '"
                + (run == null ? "" : run.halted()) + "' " + (run == null ? "" : run.trace()) + ", page "
                + machine.crashPage() + ", screen [" + screen(machine).strip() + "]";
    }

    private static SystemFacts facts(final String name) {
        return new SystemFacts(name, "1.0", "Alex", "Standard", "X86_64", 64, SystemFacts.Kernel.OWN, List.of());
    }

    private static ResourceLocation idOf(final String name) {
        return PlayerSystem.idOf(facts(name));
    }

    /* A Legacy computer, switched on, with an internal CD drive in its first bay. */
    private static PersonalComputerBlockEntity legacyWithACdDrive(final GameTestHelper helper) {
        helper.setBlock(WHERE, ComputingModule.LEGACY_PERSONAL_COMPUTER.get());
        final PersonalComputerBlockEntity pc = helper.getBlockEntity(WHERE);
        pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.BAY_SLOTS_START,
                new ItemStack(HardwareItems.INTERNAL_CD_DRIVE.get()));
        pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775.get()));
        pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_PENTIX_4_560.get()));
        pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_DDR_1024.get()));
        pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT,
                new ItemStack(HardwareItems.PSU_500B.get()));
        pc.togglePower();
        return pc;
    }
}
