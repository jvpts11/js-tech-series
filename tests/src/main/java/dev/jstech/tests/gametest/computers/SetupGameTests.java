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
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SetupProgressPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.desktop.BeginSetupPayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.install.SetupJob;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.install.SetupTiming;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Installing a program as something a machine does over time.
 *
 * <p>An install used to be a flag that flipped the instant it was asked. Now it is a job the machine
 * holds and ticks: nothing is installed until the last tick, cancelling leaves nothing behind, a
 * refusal comes with its reason, and a job survives the machine being saved and loaded.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SetupGameTests {

    private SetupGameTests() {
    }

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    private static final ResourceLocation FRAMES_95 = jsc("frames_95");
    private static final ResourceLocation MINESWEEPER = jsc("minesweeper");
    private static final ResourceLocation NEXTGRE = jsc("nextgreiql");
    /* More ticks than any setup takes, so one that never ended fails its test instead of holding it. */
    private static final int MOST_TICKS = 100_000;

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /** A Frames 95 Mainframe with a floppy drive beside it, the program's floppy in the drive. */
    private static MainframeBlockEntity machineWithFloppy(final GameTestHelper helper, final BlockPos pos,
                                                          final ResourceLocation program) {
        helper.setBlock(pos, ComputingModule.MAINFRAME.get());
        if (!(helper.getBlockEntity(pos) instanceof MainframeBlockEntity mainframe)) {
            throw new IllegalStateException("no Mainframe at " + pos);
        }
        final ItemStackHandler inv = mainframe.getInventory();
        inv.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT, new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
        inv.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START, new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
        inv.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START, new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        inv.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(ComputingModule.PSU_650G.get()));
        inv.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        // A GPU gives the Mainframe peripheral ports so the adjacent drive can link to it.
        inv.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START, new ItemStack(ComputingModule.GPU_HD_7970.get()));
        mainframe.togglePower();
        if (!mainframe.installOs(FRAMES_95)) {
            throw new IllegalStateException("could not install Frames 95 on the test Mainframe");
        }
        final BlockPos readerPos = pos.east();
        helper.setBlock(readerPos, ComputingModule.FLOPPY_DRIVE.get());
        if (!(helper.getBlockEntity(readerPos) instanceof MediaReaderBlockEntity reader)) {
            throw new IllegalStateException("no floppy drive at " + readerPos);
        }
        final ItemStack floppy = new ItemStack(ComputingModule.FLOPPY_DISK.get());
        MediaItem.setKind(floppy, MediaKind.PROGRAM_INSTALL);
        MediaItem.setPayload(floppy, program);
        reader.mediaSlot().setStackInSlot(0, floppy);
        return mainframe;
    }

    private static ProgramSpec spec(final ResourceLocation id) {
        final ProgramSpec spec = OsRegistry.getProgram(id);
        if (spec == null) {
            throw new IllegalStateException("no program " + id);
        }
        return spec;
    }

    /** Nothing is installed until the last tick, and then it is. */
    @GameTest(template = ARENA, timeoutTicks = 500)
    public static void setup_installsWhenItsTimeIsUpAndNotBefore(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        final MainframeBlockEntity mainframe = machineWithFloppy(helper, pos, MINESWEEPER);
        final int ticks = SetupTiming.ticks(spec(MINESWEEPER).minDiskMb(), MediaFormat.FLOPPY, false,
                SetupTiming.eraFactor(mainframe.displayEra()));
        final List<?>[] glassAtStart = new List<?>[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    final Optional<Text> refusal = SetupRunner.begin(mainframe, helper.getLevel(),
                            IHostAddress.of(helper.absolutePos(pos)), spec(MINESWEEPER), MediaFormat.FLOPPY, false);
                    helper.assertTrue(refusal.isEmpty(),
                            "the machine takes the program: " + refusal.map(Text::english).orElse(""));
                    final SetupJob job = mainframe.console().setup();
                    glassAtStart[0] = mainframe.console().glass();
                    helper.assertTrue(job != null && !job.removing(), "a setup job is running");
                    helper.assertTrue(job.ticksTotal() == ticks, "the job takes the floppy's time: " + job.ticksTotal());
                    helper.assertFalse(mainframe.console().isInstalled(MINESWEEPER.toString()),
                            "nothing is installed while Setup is copying");
                })
                .thenExecuteAfter(ticks / 2, () -> {
                    helper.assertFalse(mainframe.console().isInstalled(MINESWEEPER.toString()),
                            "still nothing at the halfway mark");
                    // Nobody is at the machine, and its glass, which a monitor in the world shows, still has the bar.
                    helper.assertFalse(mainframe.console().glass().equals(glassAtStart[0]),
                            "the setup's bar is on the machine's glass with nobody watching");
                })
                .thenExecuteAfter(ticks / 2 + 10, () -> {
                    helper.assertTrue(mainframe.console().isInstalled(MINESWEEPER.toString()),
                            "the program is installed once the time is up");
                    helper.assertTrue(mainframe.console().setup() == null, "the job is over");
                })
                .thenSucceed();
    }

    /** Cancel stops the job, and the machine is as it was. */
    @GameTest(template = ARENA, timeoutTicks = 500)
    public static void setup_cancelLeavesNothingInstalled(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        final MainframeBlockEntity mainframe = machineWithFloppy(helper, pos, MINESWEEPER);
        final int ticks = SetupTiming.ticks(spec(MINESWEEPER).minDiskMb(), MediaFormat.FLOPPY, false,
                SetupTiming.eraFactor(mainframe.displayEra()));
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> SetupRunner.begin(mainframe, helper.getLevel(),
                        IHostAddress.of(helper.absolutePos(pos)), spec(MINESWEEPER), MediaFormat.FLOPPY, false))
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(mainframe.console().setup() != null, "the job is running");
                    SetupRunner.cancel(mainframe, helper.getLevel(), IHostAddress.of(helper.absolutePos(pos)));
                    helper.assertTrue(mainframe.console().setup() == null, "cancel ends the job");
                })
                .thenExecuteAfter(ticks + 10, () -> helper.assertFalse(
                        mainframe.console().isInstalled(MINESWEEPER.toString()),
                        "a cancelled setup installs nothing, however long you wait"))
                .thenSucceed();
    }

    /**
     * An engine installed on a network that has one is not the one that plans from then on, so its setup says which one
     * goes on and where to change it; the first engine of a network has nothing to say.
     */
    @GameTest(template = ARENA)
    public static void setup_saysWhichEngineGoesOnWhenTheNetworkHasOne(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        final MainframeBlockEntity mainframe = machineWithFloppy(helper, pos, NEXTGRE);
        final IHostAddress at = IHostAddress.of(helper.absolutePos(pos));
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    helper.assertTrue(!NEXTGRE.equals(mainframe.activeEngine()) && mainframe.activeEngine() != null,
                            "the network has another engine: " + mainframe.activeEngine());
                    helper.assertTrue(SetupRunner.begin(mainframe, helper.getLevel(), at, spec(NEXTGRE),
                            MediaFormat.FLOPPY, false).isEmpty(), "the machine takes the engine");
                    for (int tick = 0; tick < MOST_TICKS && mainframe.console().setup() != null; tick++) {
                        SetupRunner.tick(mainframe, helper.getLevel(), at);
                    }
                    final String goesOn = "The network goes on with " + spec(mainframe.activeEngine()).displayName();
                    helper.assertTrue(mainframe.installedEngines().containsKey(NEXTGRE)
                                    && !NEXTGRE.equals(mainframe.activeEngine()),
                            "the engine is installed, and the other goes on planning");
                    helper.assertTrue(mainframe.console().glass().stream().map(WireLine::text)
                            .anyMatch(line -> line.contains(goesOn)),
                            "which the prompt says: " + mainframe.console().glass());
                })
                .thenSucceed();
    }

    /**
     * The disc's own setup, run by its path at the prompt as its README says to, starts the installation: from the
     * drive's own letter, with its extension or without. A path that only looks like it finds nothing.
     */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void setup_runByItsPathAtThePromptInstallsWhatItsDiscHolds(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        final MainframeBlockEntity mainframe = machineWithFloppy(helper, pos, MINESWEEPER);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(mainframe, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 80);
                    final char letter = cli.mounts().stream().filter(mount -> mount.drive() != 'C').findFirst()
                            .orElseThrow().drive();
                    shell.run(letter + ":\\SUPPORT\\SETUP.EXE", cli);
                    helper.assertTrue(mainframe.console().setup() == null, "a setup that is not there starts nothing");
                    final String said = shell.run(letter + ":\\SETUP", cli).lines().stream().map(CliLine::text)
                            .toList().toString();
                    final SetupJob job = mainframe.console().setup();
                    helper.assertTrue(job != null && !job.removing(), "the setup is under way; it said " + said);
                })
                .thenSucceed();
    }

    /** A program the machine cannot take is refused with the reason, and no job starts. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void setup_refusesWithTheReason(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        final MainframeBlockEntity mainframe = machineWithFloppy(helper, pos, MINESWEEPER);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    // Virtual Studio wants Frames XP or newer; this machine runs Frames 95.
                    final Optional<Text> refusal = SetupRunner.begin(mainframe, helper.getLevel(),
                            IHostAddress.of(helper.absolutePos(pos)), spec(jsc("virtual_studio")), MediaFormat.DVD,
                            false);
                    helper.assertTrue(refusal.isPresent(), "a program the system is too old for is refused");
                    final String why = refusal.get().english();
                    helper.assertTrue(why.contains("or newer") || why.contains("needs"),
                            "the refusal says why: " + why);
                    helper.assertTrue(mainframe.console().setup() == null, "no job starts for a refused program");
                    // Removing what is not there is refused too.
                    final Optional<Text> notThere = SetupRunner.begin(mainframe, helper.getLevel(),
                            IHostAddress.of(helper.absolutePos(pos)), spec(MINESWEEPER), null, true);
                    helper.assertTrue(notThere.isPresent() && notThere.get().english().contains("not installed"),
                            "removing a program that is not there says so: "
                                    + notThere.map(Text::english).orElse(""));
                })
                .thenSucceed();
    }

    /** A job half done goes with the machine and comes back where it was. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void setup_survivesTheConsoleBeingSavedAndLoaded(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        final MainframeBlockEntity mainframe = machineWithFloppy(helper, pos, MINESWEEPER);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> SetupRunner.begin(mainframe, helper.getLevel(),
                        IHostAddress.of(helper.absolutePos(pos)), spec(MINESWEEPER), MediaFormat.FLOPPY, false))
                .thenExecuteAfter(10, () -> {
                    final SetupJob before = mainframe.console().setup();
                    helper.assertTrue(before != null, "the job is running");
                    final CompoundTag tag = new CompoundTag();
                    mainframe.console().save(tag);
                    final ComputerConsoleState loaded = new ComputerConsoleState();
                    loaded.load(tag);
                    final SetupJob after = loaded.setup();
                    helper.assertTrue(after != null, "the job is saved with the console");
                    helper.assertTrue(after.programId().equals(before.programId())
                                    && after.ticksLeft() == before.ticksLeft()
                                    && after.ticksTotal() == before.ticksTotal()
                                    && after.source().equals(before.source()),
                            "the job comes back exactly where it was");
                })
                .thenSucceed();
    }

    /** Removing is the same job backwards, quicker than installing, and the program is gone at the end. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void setup_removingIsQuickerThanInstallingAndUninstalls(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        final MainframeBlockEntity mainframe = machineWithFloppy(helper, pos, MINESWEEPER);
        final int factor = SetupTiming.eraFactor(mainframe.displayEra());
        final int install = SetupTiming.networkTicks(spec(MINESWEEPER).minDiskMb(), false, factor);
        final int remove = SetupTiming.networkTicks(spec(MINESWEEPER).minDiskMb(), true, factor);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    mainframe.console().install(MINESWEEPER.toString());
                    final Optional<Text> refusal = SetupRunner.begin(mainframe, helper.getLevel(),
                            IHostAddress.of(helper.absolutePos(pos)), spec(MINESWEEPER), null, true);
                    helper.assertTrue(refusal.isEmpty(),
                            "removing an installed program is allowed: " + refusal.map(Text::english).orElse(""));
                    final SetupJob job = mainframe.console().setup();
                    helper.assertTrue(job != null && job.removing(), "a removal job is running");
                    // A small program sits at the floor on install, so removing is shorter but not a fifth to the tick.
                    helper.assertTrue(job.ticksTotal() == remove && remove < install,
                            "removing is quicker than installing: " + job.ticksTotal() + " of " + install);
                })
                .thenExecuteAfter(remove + 10, () -> helper.assertFalse(
                        mainframe.console().isInstalled(MINESWEEPER.toString()), "the program is gone at the end"))
                .thenSucceed();
    }

    /** The prompt's install starts the job rather than finishing on the spot. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void install_atThePromptStartsASetup(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        final MainframeBlockEntity mainframe = machineWithFloppy(helper, pos, MINESWEEPER);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(mainframe, helper.getLevel());
                    final ICliComputer.OpResult result = cli.install("minesweeper");
                    helper.assertTrue(result.ok(), "install is accepted: " + result.message());
                    final String said = result.message().english();
                    helper.assertTrue(said.contains("Setting up") && said.contains("floppy"),
                            "the prompt says what it is doing and from where: " + said);
                    helper.assertTrue(mainframe.console().setup() != null, "a job is running");
                    helper.assertFalse(mainframe.console().isInstalled(MINESWEEPER.toString()),
                            "the program is not there the instant it was asked for");
                    final ICliComputer.OpResult again = cli.install("minesweeper");
                    helper.assertFalse(again.ok(), "a second install while one runs is refused");
                    helper.assertTrue(again.message().english().contains("still setting up"),
                            "and says why: " + again.message());
                })
                .thenSucceed();
    }

    /** The prompt's install takes a program by the package name its disc shows, as a package manager does. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void install_takesThePackageNameTheDiscShows(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        final MainframeBlockEntity mainframe = machineWithFloppy(helper, pos, MINESWEEPER);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    final String shown = spec(MINESWEEPER).commandName();
                    helper.assertFalse(shown.equals(MINESWEEPER.getPath()),
                            "the Minesweeper's package name is not its id: " + shown);
                    final ServerCliComputer cli = new ServerCliComputer(mainframe, helper.getLevel());
                    final ICliComputer.OpResult result = cli.install(shown.toUpperCase(Locale.ROOT));
                    helper.assertTrue(result.ok(), "install " + shown + " is accepted: " + result.message());
                    final SetupJob job = mainframe.console().setup();
                    helper.assertTrue(job != null && job.programId().equals(MINESWEEPER.toString()),
                            "and sets up the Minesweeper");
                })
                .thenSucceed();
    }

    /** Every program installs by the package name its disc shows, or by its id, and nothing else is a program. */
    @GameTest(template = ARENA)
    public static void programs_areNamedByTheirPackageNameOrTheirId(final GameTestHelper helper) {
        for (final ProgramSpec program : OsRegistry.programs()) {
            helper.assertTrue(Programs.named(program.commandName()) == program,
                    program.id() + " is named by its package name " + program.commandName());
            // By the path of its id too, unless that is the package name of another, which is asked first.
            final ProgramSpec byPath = Programs.named(program.id().getPath());
            helper.assertTrue(byPath == program || byPath != null
                    && byPath.commandName().equalsIgnoreCase(program.id().getPath()),
                    program.id() + " is named by the path of its id");
            helper.assertTrue(Programs.named(program.id().toString()) == program, program.id() + " by its id");
        }
        final ProgramSpec kde = Programs.named("kde-plasma");
        helper.assertTrue(kde != null && kde.id().equals(jsc("kde_plasma")),
                "kde-plasma, as its disc shows it, is KDE Plasma");
        helper.assertTrue(Programs.named("no-such-program") == null && Programs.named(" ") == null,
                "a name no program has is none");
        helper.succeed();
    }

    /** The progress payload encodes at the longest every one of its strings may be. */
    @GameTest(template = ARENA)
    public static void setupProgress_encodesAtItsLongest(final GameTestHelper helper) {
        final String id = "x".repeat(64);
        final String name = "n".repeat(64);
        final String text = "m".repeat(160);
        final SetupProgressPayload payload = new SetupProgressPayload(IHostAddress.of(new BlockPos(1, 2, 3)), id, name,
                name, 512,
                Text.literal(name), 999, Text.literal(name), SetupProgressPayload.STATE_REFUSED, Text.literal(text),
                true);
        final RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        try {
            SetupProgressPayload.STREAM_CODEC.encode(buf, payload);
        } catch (final RuntimeException e) {
            helper.fail("the payload does not encode at its longest: " + e.getMessage());
            return;
        }
        final SetupProgressPayload back = SetupProgressPayload.STREAM_CODEC.decode(buf);
        helper.assertTrue(back.equals(payload), "the payload survives the wire whole");
        // Longer than the wire allows is clipped, never fatal.
        final SetupProgressPayload longer = new SetupProgressPayload(IHostAddress.of(new BlockPos(1, 2, 3)), id, name,
                name, 1,
                Text.literal(name), 0, Text.literal(name), SetupProgressPayload.STATE_REFUSED,
                Text.literal("m".repeat(400)), false);
        final RegistryFriendlyByteBuf buf2 = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        SetupProgressPayload.STREAM_CODEC.encode(buf2, longer);
        helper.assertTrue(SetupProgressPayload.STREAM_CODEC.decode(buf2).message().english().length() == 160,
                "a refusal too long for the wire is shortened");
        helper.succeed();
    }

    /** What a setup's window asks of the Mirror is never taken for a disc's: the two were told by one number once. */
    @GameTest(template = ARENA)
    public static void setup_ofTheMirrorIsNoDrives(final GameTestHelper helper) {
        final int mirror = BeginSetupPayload.MIRROR;
        final long computer = new BlockPos(1, 2, 3).asLong();
        helper.assertTrue(mirror != MediaVolume.MEDIUM && mirror < 0, "nor a drive's own medium nor a dock's tray");
        for (int slot = 0; slot < 64; slot++) {
            helper.assertTrue(MediaVolume.front(computer, slot).bay() != mirror, "nor a slot on a computer's front");
            helper.assertTrue(MediaVolume.internal(computer, slot, 255).bay() != mirror, "nor a partition of a disk");
        }
        helper.succeed();
    }
}
