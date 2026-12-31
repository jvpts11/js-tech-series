/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.computers.block.AbstractSmallComputerBlock;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.os.BoardFirmware;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsGating;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.install.SetupGate;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.parts.InstalledCopy;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * What the Preinstaller writes (computers/docs/design/survival.md), one job at a time: onto an assembled computer its
 * board's firmware, then a system and programs onto its system disk; onto a loose motherboard its firmware; onto a
 * loose disk a system and programs, which is how a rack server's bay drives get their system; onto a rack server its
 * board's firmware. The firmware is the board's era's; the system and the programs come from the install media put in
 * it, read and never used up, and are written as an installer would write them, by its rules. Where there is nothing
 * to write, or the rules refuse, it says why.
 */
@TextHolder
public final class Preinstalls {

    public static final TextKey NOTHING_TO_WRITE = TextKey.of("jsc.preinstaller.nothing_to_write",
            "Nothing to write: its firmware is written, and no medium brings a system or a program it lacks");
    public static final TextKey NO_DISK = TextKey.of("jsc.preinstaller.no_disk", "No disk in it to write %s onto");
    public static final TextKey NO_ROOM = TextKey.of("jsc.preinstaller.no_room", "No room on its disk for %s");
    public static final TextKey WRONG_PROCESSOR = TextKey.of("jsc.preinstaller.wrong_processor",
            "%s does not run on its processor");
    public static final TextKey NEEDS_ERA = TextKey.of("jsc.preinstaller.needs_era",
            "%s needs a computer of the %s or later");
    public static final TextKey MISSING_DISKS = TextKey.of("jsc.preinstaller.missing_disks",
            "%s comes on %s disks, and %s of them are in");
    public static final TextKey TWO_SYSTEMS = TextKey.of("jsc.preinstaller.two_systems",
            "Its media bring two systems, %s and %s: keep the one to write");
    public static final TextKey NEEDS_SYSTEM = TextKey.of("jsc.preinstaller.needs_system",
            "%s needs a system on the disk first");
    public static final TextKey WRONG_PLATFORM = TextKey.of("jsc.preinstaller.wrong_platform",
            "%s does not run on %s");
    /** Of a loose disk's system, older than a program asks for. */
    public static final TextKey NEEDS_NEWER_SYSTEM = TextKey.of("jsc.preinstaller.needs_newer_system",
            "%s needs %s or newer, and the disk has %s");
    /** Of a rack server given a system's or a program's medium: what it writes onto one is its firmware alone. */
    public static final TextKey SERVER_DRIVES = TextKey.of("jsc.preinstaller.server_drives",
            "A server's system goes on its drives: put each in by itself, as a loose disk");
    /** Of a notebook, whose machine is not in its item to be written onto. */
    public static final TextKey NOTEBOOK = TextKey.of("jsc.preinstaller.notebook",
            "A notebook's system goes on its disk: take the disk out and put it in by itself");
    /* Of a job, a second more for every hundred megabytes it writes, on top of its machine's step. */
    private static final int MEGABYTES_A_SECOND = 100;

    private Preinstalls() {
    }

    /**
     * Whether {@code stack} is something it writes onto: a computer with its parts, a board, a disk, a server; and a
     * notebook, which it takes only to say how one is prepared.
     */
    public static boolean isWork(final ItemStack stack) {
        return HardwareRegistry.board(stack) != null || HardwareRegistry.disk(stack) != null
                || stack.getItem() instanceof ServerItem || isComputer(stack) || isNotebook(stack);
    }

    /** Whether {@code stack} is an install medium it reads: a system's or a program's. */
    public static boolean isMedium(final ItemStack stack) {
        return stack.getItem() instanceof FormattedMediaItem && MediaItem.payload(stack) != null
                && MediaItem.kind(stack) != MediaKind.DATA;
    }

    /** Whether {@code stack} is something the large one writes onto: a cabinet's computer with its parts inside. */
    public static boolean isLargeWork(final ItemStack stack) {
        return LargeKit.isCabinet(stack) && stack.has(ComputingComponents.ASSEMBLED_HARDWARE.get());
    }

    /** The job of writing onto {@code work} from {@code media}: what comes out and in how long, or why it will not. */
    public static Job prepare(final ItemStack work, final List<ItemStack> media) {
        final ItemStack one = work.copyWithCount(1);
        if (isNotebook(one)) {
            return Job.refused(NOTEBOOK.text());
        }
        final Given given = Given.of(media);
        if (!given.refusal().isEmpty()) {
            return Job.refused(given.refusal());
        }
        if (HardwareRegistry.board(one) != null) {
            return BoardFirmware.blank(one) ? new Job(BoardFirmware.written(one), Station.BOARD_FIXTURE, 0, 0, true,
                    Text.EMPTY) : Job.refused(NOTHING_TO_WRITE.text());
        }
        if (HardwareRegistry.disk(one) != null) {
            return disk(one, given);
        }
        if (one.getItem() instanceof ServerItem) {
            final boolean more = given.os() != null || !given.programs().isEmpty();
            if (!BoardFirmware.blank(ServerItem.board(one))) {
                return Job.refused(more ? SERVER_DRIVES.text() : NOTHING_TO_WRITE.text());
            }
            ServerItem.replaceBoard(one, BoardFirmware.written(ServerItem.board(one)));
            return new Job(one, Station.CRADLE, 0, 0, true, more ? SERVER_DRIVES.text() : Text.EMPTY);
        }
        return computer(one, given);
    }

    /**
     * {@code done} as it comes out of the machine: a disk in it that had files before has them put back in the world's
     * save at once. A disk written for the first time carries the few its system lays down until a machine first reads
     * it, so the disks of a line stack; a used one may hold thousands, which would go with the item to every player
     * who sees it, past what one packet carries.
     */
    static ItemStack kept(final ItemStack done) {
        return eachDisk(done, disk -> {
            if (disk.has(ComputingComponents.FILES_ID.get())) {
                // Read on the server, a disk gives the files that ride on its item to the save.
                DiskFiles.of(disk);
            }
        });
    }

    /** {@code done} as the players' games draw it at work: without the files of its disks, which none of them shows. */
    static ItemStack shown(final ItemStack done) {
        return eachDisk(done, disk -> disk.remove(ComputingComponents.FILESYSTEM.get()));
    }

    /* A copy of {@code thing} with {@code change} made to each disk of it: the thing itself, or its parts that are. */
    private static ItemStack eachDisk(final ItemStack thing, final Consumer<ItemStack> change) {
        final ItemStack copy = thing.copy();
        if (HardwareRegistry.disk(copy) != null) {
            change.accept(copy);
            return copy;
        }
        final ItemContainerContents parts = copy.get(ComputingComponents.ASSEMBLED_HARDWARE.get());
        if (parts == null) {
            return copy;
        }
        final List<ItemStack> changed = new ArrayList<>();
        for (int slot = 0; slot < parts.getSlots(); slot++) {
            final ItemStack part = parts.getStackInSlot(slot);
            if (HardwareRegistry.disk(part) != null) {
                change.accept(part);
            }
            changed.add(part);
        }
        copy.set(ComputingComponents.ASSEMBLED_HARDWARE.get(), ItemContainerContents.fromItems(changed));
        return copy;
    }

    /* A loose disk: the system of its media and their programs, written as an installer writes them. */
    private static Job disk(final ItemStack disk, final Given given) {
        final ItemStack[] held = {disk};
        int systemMb = 0;
        int programsMb = 0;
        boolean wrote = false;
        if (given.os() != null && !OsDisks.systemsOn(disk).has(given.os().id())) {
            if (!OsDisks.installOs(1, slot -> held[0], (stack, slot) -> held[0] = stack, given.os().id(), 0)) {
                return Job.refused(NO_ROOM.with(given.os().displayName()));
            }
            final ComputerConsoleState console = consoleOf(held[0]);
            OsDisks.installBundledSpace(given.os(), console);
            keep(held[0], console);
            systemMb = given.os().footprintMb();
            wrote = true;
        }
        final ResourceLocation systemId = OsDisks.systemOn(held[0]);
        final OsDef system = systemId == null ? null : OsRegistry.getOs(systemId);
        final ComputerConsoleState console = consoleOf(held[0]);
        for (final ProgramSpec program : given.programs()) {
            if (program.preinstalled() || console.isInstalled(program.id().toString())) {
                continue;
            }
            if (system == null) {
                return Job.refused(NEEDS_SYSTEM.with(program.displayName()));
            }
            if (!program.platforms().contains(system.platform())) {
                return Job.refused(WRONG_PLATFORM.with(program.displayName(), system.displayName()));
            }
            /*
             * The rules an installer keeps that the disk alone answers; what a program asks of the machine is looked
             * at as it starts, in whichever one the disk goes into.
             */
            if (OsRegistry.belowRank(system, program)) {
                return Job.refused(NEEDS_NEWER_SYSTEM.with(program.displayName(), OsRegistry.oldestFor(program),
                        system.displayName()));
            }
            if (freeMb(held[0]) < program.minDiskMb()) {
                return Job.refused(NO_ROOM.with(program.displayName()));
            }
            install(console, program, true);
            // The next program finds the room this one leaves.
            OsDisks.keepPrograms(held[0], systemId, console.programsMb());
            programsMb += program.minDiskMb();
            wrote = true;
        }
        keep(held[0], console);
        return wrote ? new Job(held[0], Station.DISK_DOCK, systemMb, programsMb, false, Text.EMPTY)
                : Job.refused(NOTHING_TO_WRITE.text());
    }

    /*
     * An assembled computer: its board's firmware, then the system of its media onto its system disk and their
     * programs, by the rules the computer's own installer keeps; a computer that stands nowhere is asked.
     */
    private static Job computer(final ItemStack item, final Given given) {
        final Block block = Block.byItem(item.getItem());
        if (!(block instanceof EntityBlock made) || !(made.newBlockEntity(BlockPos.ZERO, block.defaultBlockState())
                instanceof AbstractComputerBlockEntity computer)) {
            return Job.refused(NOTHING_TO_WRITE.text());
        }
        // Its parts go in as they do when it is placed, a Subframe's second supply among them.
        computer.applyComponentsFromItemStack(item);
        final ItemStackHandler seats = computer.getHardware();
        int systemMb = 0;
        int programsMb = 0;
        boolean wrote = false;
        boolean firmware = false;
        final int boardSlot = computer.hardwareLayout().motherboardSlot();
        if (BoardFirmware.blank(seats.getStackInSlot(boardSlot))) {
            seats.setStackInSlot(boardSlot, BoardFirmware.written(seats.getStackInSlot(boardSlot)));
            firmware = true;
            wrote = true;
        }
        final OsDef os = given.os();
        if (os != null && (computer.installedOs() == null || !computer.installedOs().id().equals(os.id()))) {
            final Optional<Text> refused = systemRefusal(computer, os);
            if (refused.isPresent()) {
                return Job.refused(refused.get());
            }
            systemMb = os.footprintMb();
            wrote = true;
        }
        for (final ProgramSpec program : given.programs()) {
            if (program.preinstalled() || computer.console().isInstalled(program.id().toString())) {
                continue;
            }
            final Optional<Text> refused = SetupGate.refusal(computer, program, false, true);
            if (refused.isPresent()) {
                return Job.refused(refused.get());
            }
            install(computer.console(), program, false);
            PartSetup.weigh(computer);
            programsMb += program.minDiskMb();
            wrote = true;
        }
        // What was written goes back onto the system disk, as every change to the software does.
        computer.setChanged();
        if (!wrote) {
            return Job.refused(NOTHING_TO_WRITE.text());
        }
        final ItemStack done = item.copy();
        done.set(ComputingComponents.ASSEMBLED_HARDWARE.get(), computer.collectComponents()
                .getOrDefault(ComputingComponents.ASSEMBLED_HARDWARE.get(), ItemContainerContents.EMPTY));
        return new Job(done, Station.CRADLE, systemMb, programsMb, firmware, Text.EMPTY);
    }

    /* Writes {@code os} onto the computer's system disk; why not, when its era, its processor or its disk refuse. */
    private static Optional<Text> systemRefusal(final AbstractComputerBlockEntity computer, final OsDef os) {
        boolean disk = false;
        for (int slot = 0; slot < computer.diskSlots() && !disk; slot++) {
            disk = !computer.diskInSlot(slot).isEmpty();
        }
        if (!disk) {
            return Optional.of(NO_DISK.with(os.displayName()));
        }
        if (computer.displayEra() != null && !OsGating.canInstall(os.platform(), os.minEra(), computer.displayEra())) {
            return Optional.of(NEEDS_ERA.with(os.displayName(), os.minEra().named()));
        }
        if (!computer.runsSystem(os)) {
            return Optional.of(WRONG_PROCESSOR.with(os.displayName()));
        }
        /*
         * Onto the disk it starts from, where it has one: left to choose, the installer takes the first disk with no
         * system, and the computer went on starting the old one from the other.
         */
        return computer.installOs(os.id(), computer.systemDiskSlot()) ? Optional.empty()
                : Optional.of(NO_ROOM.with(os.displayName()));
    }

    /* The room left on a loose disk for a program, in megabytes, as the computer it goes into would count it. */
    private static long freeMb(final ItemStack disk) {
        final DiskSpec spec = HardwareRegistry.disk(disk);
        return spec == null ? 0L : OsDisks.systemDiskFreeWeight(disk) * EraStorage.mbPerItem(spec.era())
                / StorageKey.MB_EQ_PER_ITEM;
    }

    private static boolean isNotebook(final ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof NotebookBlock;
    }

    private static boolean isComputer(final ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof AbstractSmallComputerBlock<?>
                && stack.has(ComputingComponents.ASSEMBLED_HARDWARE.get());
    }

    /* Whole, as an unattended setup leaves it; {@code loose} onto a disk no computer was asked about. */
    private static void install(final ComputerConsoleState console, final ProgramSpec program, final boolean loose) {
        final String id = program.id().toString();
        console.install(id);
        console.keepCopy(id, new InstalledCopy(Set.of(), "", program.minDiskMb(), loose));
        console.setInstalledVersion(id, ProgramVersions.of(id));
    }

    /* The software state written on a loose disk, or a fresh one for a disk that keeps none. */
    private static ComputerConsoleState consoleOf(final ItemStack disk) {
        final ComputerConsoleState console = new ComputerConsoleState();
        final CompoundTag saved = disk.get(ComputingComponents.DISK_CONSOLE.get());
        if (saved != null) {
            console.load(saved);
        }
        return console;
    }

    private static void keep(final ItemStack disk, final ComputerConsoleState console) {
        final CompoundTag saved = new CompoundTag();
        console.save(saved);
        disk.set(ComputingComponents.DISK_CONSOLE.get(), saved);
    }

    /** Which of its stations does a job: the cradle a computer, the fixture a board, the dock a disk. */
    public enum Station implements IStableName {
        CRADLE("cradle"),
        BOARD_FIXTURE("board_fixture"),
        DISK_DOCK("disk_dock");

        private final String serializedName;

        Station(final String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }

    /**
     * One job: what comes out, at which station, how much it writes, whether it writes the firmware; or why it will
     * not do it.
     *
     * @param result     what comes out; empty when it was refused
     * @param station    the station that does it
     * @param systemMb   how much of a system it writes, in megabytes
     * @param programsMb how much of programs it writes after it
     * @param firmware   whether it writes a board's firmware first
     * @param refusal    why it will not, or what it will leave undone; empty when it does everything asked
     */
    public record Job(ItemStack result, Station station, int systemMb, int programsMb, boolean firmware,
                      Text refusal) {

        /** Whether it does the job. */
        public boolean done() {
            return !result.isEmpty();
        }

        /** How long it takes, in seconds: the machine's step, and a second more for every hundred megabytes. */
        public int seconds(final int step) {
            return step + (systemMb + programsMb + MEGABYTES_A_SECOND - 1) / MEGABYTES_A_SECOND;
        }

        /**
         * How much of what it writes the system is, from 0 to 1, the firmware counted as {@code step} seconds of it;
         * what neither is, is the programs.
         */
        public float systemShare(final int step) {
            final float written = (firmware ? step * MEGABYTES_A_SECOND : 0) + systemMb + programsMb;
            return written <= 0 ? 0 : systemMb / written;
        }

        static Job refused(final Text why) {
            return new Job(ItemStack.EMPTY, Station.CRADLE, 0, 0, false, why);
        }
    }

    /* What its media bring: one system, whole on its disks, and programs; or why they cannot be read together. */
    private record Given(@Nullable OsDef os, List<ProgramSpec> programs, Text refusal) {

        static Given of(final List<ItemStack> media) {
            OsDef os = null;
            final TreeSet<Integer> parts = new TreeSet<>();
            final List<ProgramSpec> programs = new ArrayList<>();
            for (final ItemStack medium : media) {
                final ResourceLocation payload = MediaItem.payload(medium);
                if (payload == null) {
                    continue;
                }
                if (MediaItem.kind(medium) == MediaKind.PROGRAM_INSTALL) {
                    final ProgramSpec program = OsRegistry.getProgram(payload);
                    if (program != null && !programs.contains(program)) {
                        programs.add(program);
                    }
                    continue;
                }
                final OsDef system = OsRegistry.getOs(payload);
                if (system == null) {
                    continue;
                }
                if (os != null && !os.id().equals(system.id())) {
                    return new Given(null, List.of(), TWO_SYSTEMS.with(os.displayName(), system.displayName()));
                }
                os = system;
                parts.add(MediaItem.part(medium));
            }
            if (os != null) {
                // The disks it is read from are what it needs; one more than those in the machine is only not read.
                final int needed = Math.max(1, os.installerStyle().disks().size());
                final int read = parts.subSet(1, true, needed, true).size();
                if (read < needed) {
                    return new Given(null, List.of(), MISSING_DISKS.with(os.displayName(), needed, read));
                }
            }
            return new Given(os, List.copyOf(programs), Text.EMPTY);
        }
    }
}
