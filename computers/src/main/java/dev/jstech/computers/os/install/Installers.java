/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.mirror.NetworkMirror;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.disk.DiskLayout;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.PartitionEntry;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.disk.PartitionScheme;
import dev.jstech.computers.os.disk.ZfsMirrors;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.MountedFolders;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Reads a machine for the things its installer has to ask about: the disks it has, what each already holds, and
 * the desktops a Mirror could serve along with the system.
 *
 * <p>Everything here is read the moment it is wanted, and nothing of it is saved. What is saved with the machine
 * are the answers, so an installer that comes back after a reload is built again from the machine as it is now:
 * a disk pulled out while nobody was looking is gone from the list, which is the truth.
 */
public final class Installers {

    /** Marks a chosen file system as the EFI system partition's, after its name ({@code fat32@efi}). */
    public static final String EFI_MARK = "@efi";

    private Installers() {
    }

    /**
     * The disks the installer can offer, in slot order, each named the way its maker called it, or, when
     * {@code adaNames} is set, the way {@code bsdinstall} names one instead: {@code ada0}, {@code ada1} and so on,
     * counted the same way {@link Installers#adaLabel} and the boot lines count them, so the two never disagree
     * about which drive is which.
     *
     * <p>What is free on a disk is what would really fit on it, so the free room is counted in whole units of
     * whatever this generation of disk stores a file in, and the system already on it is part of what is taken.
     * Counting it any other way would let a page offer a disk that the write then refuses.
     */
    public static List<InstallerFlow.Disk> disksOf(final IOsHost machine, final InstallerStyle style) {
        final List<InstallerFlow.Disk> disks = new ArrayList<>();
        int drive = 0;
        int ide = 0;
        int sata = 0;
        for (int slot = 0; slot < machine.diskSlots(); slot++) {
            final ItemStack stack = machine.diskInSlot(slot);
            if (!(HardwareRegistry.disk(stack) instanceof DiskSpec disk)) {
                continue;
            }
            final Era era = disk.era();
            final long sizeMb = disk.capacityItems() * EraStorage.mbPerItem(era);
            final List<DiskSpot> spots = spotsOf(stack);
            long freeMb = 0L;
            for (final DiskSpot spot : spots) {
                freeMb += spot.isFree() || spot.holdsData() ? spot.freeMb() : 0L;
            }
            final String label = switch (style) {
                case BSD_INSTALL -> adaLabel(drive);
                case OPENBSD -> ideDisk(era) ? "wd" + ide++ : "sd" + sata++;
                default -> stack.getHoverName().getString();
            };
            disks.add(new InstallerFlow.Disk(slot, label,
                    (int) Math.min(Integer.MAX_VALUE, sizeMb), (int) Math.min(Integer.MAX_VALUE, freeMb),
                    holderOf(stack, spots), disk.tier().speedMultiplier(), DiskPartitions.layout(stack).scheme(),
                    spots));
            drive++;
        }
        return disks;
    }

    /**
     * What the installer knows of the machine beyond its pages (computers/docs/design/storage-devices.md): the file
     * system the system's installer formats with on this machine, the ones it installs onto as they stand, the swap
     * partition it makes (as big as the memory, on Linux, UNIX and the BSDs) and the table it writes on a disk it
     * takes whole, MBR under a BIOS and GPT under UEFI.
     */
    public static InstallPlan.Facts factsFor(final IOsHost machine, final OsDef system) {
        final Era era = machine.installedEra();
        final List<FileSystemType> carriers = new ArrayList<>();
        for (final FileSystemType type : FileSystemType.values()) {
            if (type.carriesSystem(system.platform(), era) && type.formattableIn(era)) {
                carriers.add(type);
            }
        }
        final boolean swaps = switch (system.platform()) {
            case LINUX, FREEBSD, OPENBSD, NETBSD, UNIX, SOLARIX, PK_UX -> true;
            default -> false;
        };
        return new InstallPlan.Facts(OsRegistry.fileSystemOf(system, era), carriers,
                swaps ? machine.ramTotalMb() : 0, DiskPartitions.schemeFor(era));
    }

    /**
     * Writes on the disk where the installer puts the system, as the copy starts (computers/docs/design/
     * storage-devices.md): the whole disk erased when it is taken whole, the table the plan leaves, every partition
     * made or formatted for it emptied, and the system's partition opened, so the copy writes there. A ZFS mirror's
     * second disk is laid out the same way, and the folders the player put on partitions of their own are kept there
     * from the first file on. Nothing is written when the plan refuses.
     *
     * @return whether the disk was laid out for the system
     */
    public static boolean prepareDisk(final IOsHost machine, final InstallerFlow flow) {
        final InstallPlan.Plan plan = flow.plan();
        if (!plan.ok() || plan.layout() == null) {
            return false;
        }
        write(machine, plan);
        MountedFolders.set(machine.diskInSlot(plan.slot()), foldersOf(flow.placement(), plan, plan.layout()));
        final InstallPlan.Plan mirror = InstallPlan.mirror(flow);
        if (mirror != null && mirror.ok() && mirror.layout() != null) {
            write(machine, mirror);
            ZfsMirrors.pair(machine.diskInSlot(plan.slot()), plan.systemPartition(),
                    machine.diskInSlot(mirror.slot()), mirror.systemPartition());
        }
        machine.markChanged();
        return true;
    }

    /**
     * Deletes a partition from the disk step, at once and with what it held, as Frames XP's D and Frames 7 to 11's
     * Delete did once the player had said yes.
     *
     * @return whether the table changed
     */
    public static boolean deletePartition(final IOsHost machine, final InstallerFlow flow, final int slot,
                                          final int number) {
        final ItemStack disk = editable(machine, flow, slot);
        if (disk.isEmpty()) {
            return false;
        }
        return rewrite(machine, flow, disk, tableOf(disk).delete(number), false);
    }

    /**
     * Makes a partition of {@code sizeMb} of the free space starting at {@code startMb}, or of all of it for 0,
     * formatted with the installer's own file system, as Frames 7 to 11's New did; under UEFI the EFI system partition
     * comes first when the disk has none. What the new partition does not take stays unallocated.
     *
     * @return whether the table changed
     */
    public static boolean newPartition(final IOsHost machine, final InstallerFlow flow, final int slot,
                                       final long startMb, final long sizeMb) {
        return newPartition(machine, flow, slot, startMb, sizeMb, "");
    }

    /**
     * The same with the file system the player chose ({@code swap}, {@code fat32@efi}), as a partitioner of one's own
     * makes it: no system partition is put in first, and the stretch is the player's to lay out. Empty is the
     * installer's own, as above.
     *
     * @return whether the table changed
     */
    public static boolean newPartition(final IOsHost machine, final InstallerFlow flow, final int slot,
                                       final long startMb, final long sizeMb, final String chosen) {
        final ItemStack disk = editable(machine, flow, slot);
        if (disk.isEmpty()) {
            return false;
        }
        if (!chosen.isEmpty()) {
            final DiskLayout layout = tableOf(disk);
            long room = 0L;
            for (final DiskLayout.FreeSpace gap : layout.free()) {
                if (gap.startMb() <= startMb && startMb < gap.startMb() + gap.sizeMb()) {
                    room = gap.startMb() + gap.sizeMb() - startMb;
                }
            }
            final FileSystemType fs = FileSystemType.byName(fileSystemOf(chosen));
            final long size = Math.min(sizeMb > 0L ? Math.min(room, sizeMb) : room, fs.mostPartitionMb());
            return rewrite(machine, flow, disk, layout.create(startMb, size, fs, roleOf(chosen)), true);
        }
        DiskLayout layout = tableOf(disk);
        long at = startMb;
        /*
         * Under UEFI an empty disk still under the old table is given the new one first, as Setup does with a disk left
         * empty: the system partition UEFI starts from has no place in the old one.
         */
        if (flow.facts().scheme() == PartitionScheme.GPT && layout.scheme() != PartitionScheme.GPT
                && layout.partitions().isEmpty()) {
            final DiskLayout.Change gpt = layout.convert(PartitionScheme.GPT);
            if (gpt.ok() && !gpt.layout().free().isEmpty()) {
                layout = gpt.layout();
                at = layout.free().getFirst().startMb();
            }
        }
        long room = 0L;
        for (final DiskLayout.FreeSpace gap : layout.free()) {
            if (gap.startMb() == at) {
                room = gap.sizeMb();
            }
        }
        if (flow.facts().scheme() == PartitionScheme.GPT && layout.scheme() == PartitionScheme.GPT
                && !InstallPlan.hasEfi(layout) && room > InstallPlan.EFI_MB) {
            final DiskLayout.Change efi = layout.create(at, InstallPlan.EFI_MB, FileSystemType.FAT32,
                    PartitionRole.EFI);
            if (efi.ok()) {
                layout = efi.layout();
                at += InstallPlan.EFI_MB;
                room -= InstallPlan.EFI_MB;
            }
        }
        final FileSystemType fs = flow.facts().fileSystem();
        final long size = Math.min(sizeMb > 0L ? Math.min(room, sizeMb) : room, fs.mostPartitionMb());
        return rewrite(machine, flow, disk, layout.create(at, size, fs, PartitionRole.DATA), true);
    }

    /** Reads the machine's disks again, as Setup's Refresh does: a disk put in since the setup began shows. */
    public static void refreshDisks(final IOsHost machine, final InstallerFlow flow) {
        flow.refreshDisks(disksOf(machine, flow.style()));
    }

    /**
     * Formats a partition with the installer's own file system, emptying it, as Frames 7 to 11's Format did once the
     * player had said yes.
     *
     * @return whether the partition was formatted
     */
    public static boolean formatPartition(final IOsHost machine, final InstallerFlow flow, final int slot,
                                          final int number) {
        return formatPartition(machine, flow, slot, number, "");
    }

    /** The same with the file system the player chose ({@code swap}, {@code fat32@efi}), or the installer's own. */
    public static boolean formatPartition(final IOsHost machine, final InstallerFlow flow, final int slot,
                                          final int number, final String chosen) {
        final ItemStack disk = editable(machine, flow, slot);
        if (disk.isEmpty()) {
            return false;
        }
        final FileSystemType fs = chosen.isEmpty() ? flow.facts().fileSystem()
                : FileSystemType.byName(fileSystemOf(chosen));
        return rewrite(machine, flow, disk, tableOf(disk).format(number, fs, roleOf(chosen)), true);
    }

    /* The file system a choice names, without the mark of the EFI system partition. */
    private static String fileSystemOf(final String chosen) {
        return chosen.endsWith(EFI_MARK) ? chosen.substring(0, chosen.length() - EFI_MARK.length()) : chosen;
    }

    /* What a partition chosen so is for: the EFI system partition when marked, else data (a swap area included). */
    private static PartitionRole roleOf(final String chosen) {
        return chosen.endsWith(EFI_MARK) ? PartitionRole.EFI : PartitionRole.DATA;
    }

    /**
     * Grows a partition into all the free space right after it, as Frames 7 to 11's Extend did; one whose file system
     * cannot grow stays as it is.
     *
     * @return whether the partition grew
     */
    public static boolean extendPartition(final IOsHost machine, final InstallerFlow flow, final int slot,
                                          final int number) {
        final ItemStack disk = editable(machine, flow, slot);
        if (disk.isEmpty()) {
            return false;
        }
        final DiskLayout layout = tableOf(disk);
        final PartitionEntry partition = layout.find(number);
        if (partition == null) {
            return false;
        }
        final long room = layout.roomAfter(partition);
        return room > 0L && rewrite(machine, flow, disk, layout.resize(number, partition.sizeMb() + room, false,
                0L), false);
    }

    /**
     * Remembers where the player put the system with the rest of the installer's answers, and the Mirror that answered
     * and the desktop chosen from it, which a machine that comes back before its network does could not ask for again.
     */
    public static void savePlacement(final CompoundTag pages, final InstallerFlow flow) {
        final InstallerFlow.Desktop desktop = flow.desktop();
        if (flow.mirrorAnswers()) {
            pages.putString("Mirror", flow.mirrorHost());
        }
        if (desktop != null) {
            pages.putString("DesktopName", desktop.name());
            pages.putInt("DesktopMb", desktop.sizeMb());
            pages.putInt("DesktopTicks", desktop.ticks());
        }
        final Placement placement = flow.placement();
        pages.putLong("Place", placement.startMb());
        pages.putString("Fs", placement.fileSystem());
        pages.putLong("Shrink", placement.shrinkToMb());
        pages.putInt("MirrorSlot", placement.mirrorSlot());
        final CompoundTag folders = new CompoundTag();
        placement.folders().forEach(folders::putLong);
        pages.put("Folders", folders);
        final MediaVolume source = flow.source();
        if (source != null) {
            pages.putLong("SourceReader", source.readerPos());
            pages.putInt("SourceBay", source.bay());
        }
    }

    /**
     * Puts back where the player had put the system and what it is read off; a save from before there was any reads
     * as none.
     */
    public static void restorePlacement(final CompoundTag memo, final InstallerFlow flow) {
        if (memo.contains("SourceReader")) {
            flow.readFrom(new MediaVolume(memo.getLong("SourceReader"), memo.getInt("SourceBay")));
        }
        if (!memo.contains("Place")) {
            return;
        }
        final CompoundTag folders = memo.getCompound("Folders");
        flow.restorePlacement(new Placement(memo.getLong("Place"), memo.getString("Fs"), memo.getLong("Shrink"),
                memo.getInt("MirrorSlot"), folders.getAllKeys().stream()
                .collect(Collectors.toMap(Function.identity(), folders::getLong))));
    }

    /**
     * A disk drive by FreeBSD's own name for one, {@code ada<n>}: shared here rather than kept inline wherever a
     * drive is named this way, so {@code bsdinstall}'s disk page and the boot lines never spell the same drive
     * two different ways.
     */
    public static String adaLabel(final int driveIndex) {
        return "ada" + driveIndex;
    }

    /**
     * Whether a disk of that era is on IDE, which OpenBSD names {@code wd}, rather than SATA, which it names
     * {@code sd}: the Vintage and Legacy disks are IDE, the later ones SATA (computers/docs/design/storage-devices.md).
     */
    public static boolean ideDisk(final Era era) {
        return era.isAtMost(HardwareEra.LEGACY);
    }

    /**
     * The desktops a Mirror that holds {@code held} serves with that system on a machine of that generation.
     *
     * <p>A desktop cannot predate the hardware it was written for, and it has to be a desktop the system's own
     * platform runs, which is why a machine of the first age is offered none at all.
     */
    public static List<InstallerFlow.Desktop> desktopsFor(final OsDef system, final Era era, final int eraFactor,
                                                          final Set<String> held) {
        final List<InstallerFlow.Desktop> desktops = new ArrayList<>();
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.kind() != ProgramKind.DESKTOP_ENVIRONMENT || OsRegistry.getDesktop(spec.id()) == null
                    || !held.contains(spec.commandName())) {
                continue;
            }
            if (!spec.platforms().contains(system.platform()) || era == null || era.level() < spec.minEra().level()) {
                continue;
            }
            // The one the system lays down by itself is what choosing none of these gives already.
            if (system.bundledDesktop().filter(spec.id()::equals).isPresent()
                    || system.packages().contains(spec.id())) {
                continue;
            }
            desktops.add(new InstallerFlow.Desktop(spec.id().toString(), spec.displayName(), spec.minDiskMb(),
                    SetupTiming.networkTicks(spec.minDiskMb(), false, eraFactor)));
        }
        return desktops;
    }

    /**
     * The Mirror serving this machine, by the name its network's first Mirror Server goes by; empty when none answers.
     */
    public static String mirrorHost(final IOsHost machine, final ServerLevel level) {
        return NetworkMirror.of(machine, level).host();
    }

    /**
     * The Mainframe of the network this machine is on, by the name it goes by; empty when it is on none.
     *
     * <p>Being on a network and being served by a Mirror are two different things, and a machine can be the
     * first without the second: the network may simply have no Mirror Server.
     */
    public static String networkHost(final IOsHost machine, final ServerLevel level) {
        final MainframeBlockEntity mainframe = mainframeOf(machine, level);
        return mainframe == null ? "" : nameOf(mainframe);
    }

    /**
     * What this machine's network runs, named: its Mainframe's engine and the services beside it, and a Mirror Server
     * on any of its computers; nothing when it runs nothing.
     *
     * <p>Beside {@link #networkHost} and {@link #mirrorHost} because it answers the same kind of question: what a
     * machine finds when it looks up its own network.
     *
     * <p>The services are named as they are sold, which is data in every language.
     */
    public static Text servicesOn(final IOsHost machine, final ServerLevel level) {
        final MainframeBlockEntity mainframe = mainframeOf(machine, level);
        if (mainframe == null) {
            return Text.EMPTY;
        }
        final ProgramSpec engine = mainframe.activeEngine() == null ? null : Programs.get(mainframe.activeEngine());
        return Text.literal(String.join(", ", Stream.of(
                        engine == null ? null : engine.name().english(),
                        mainframe.isAutomationEngineInstalled() ? "Automation Engine" : null,
                        mirrorHost(machine, level).isEmpty() ? null : "Mirror Server")
                .filter(Objects::nonNull).toList()));
    }

    /** The Mainframe orchestrating this machine's network, or null when it belongs to none. */
    @Nullable
    private static MainframeBlockEntity mainframeOf(final IOsHost machine, final ServerLevel level) {
        final NetworkUuid net = machine.networkUuid();
        if (net == null) {
            return null;
        }
        return NetworkSystem.get(level).mainframePositionOf(net)
                .map(pos -> Loaded.blockEntity(level, BlockPos.of(pos)) instanceof MainframeBlockEntity mf ? mf : null)
                .orElse(null);
    }

    /** A Mainframe by the name it goes by, or the plain word when it was never given one. */
    private static String nameOf(final MainframeBlockEntity mainframe) {
        final String name = mainframe.console() == null ? "" : mainframe.console().computerName();
        return name == null || name.isBlank() ? "mainframe" : name;
    }

    /**
     * An installation about to be set up on this machine, with the disk and the name it suggests already filled
     * in and the desktops it could offer gathered.
     *
     * @param baseRate what this machine copies at with the disk left out, in megabytes a second: the medium it
     *                 reads from and the processor that unpacks it. The disk joins it when one is chosen
     */
    public static InstallerFlow beginning(final IOsHost machine, final ServerLevel level, final OsDef system,
                                          final double baseRate) {
        return beginning(machine, level, system, baseRate, false);
    }

    /**
     * The same, read from the system's own medium when {@code fromMedium}: a Linux's carries every desktop of it, so
     * its installer offers them with no Mirror on the network, as a real distribution's disc does.
     */
    public static InstallerFlow beginning(final IOsHost machine, final ServerLevel level, final OsDef system,
                                          final double baseRate, final boolean fromMedium) {
        final String mirror = system.installerStyle().asksMirror() ? mirrorHost(machine, level) : "";
        final boolean carried = fromMedium && carriesDesktops(system);
        final List<InstallerFlow.Desktop> desktops = carried ? desktopsCarried(machine, system)
                : desktopsServed(machine, level, system, mirror);
        final InstallerFlow flow = InstallerFlow.beginning(system.installerStyle(), system.id().toString(),
                system.displayName(), system.footprintMb(), baseRate, disksOf(machine, system.installerStyle()),
                nameToInstallUnder(machine), desktops, mirror);
        flow.setFacts(factsFor(machine, system));
        if (carried) {
            flow.bringsItsDesktops();
        }
        flow.suggestDisk();
        // OpenBSD asks where the sets come from, and offers the medium first, as its [cd0] does.
        if (system.installerStyle() == InstallerStyle.OPENBSD) {
            flow.setUseMirror(false);
        }
        // Trying the system first is for a machine that can run it from its medium, and is not doing so already.
        if (machine.keepsLiveSessions() && !machine.liveSession()) {
            flow.offerTry();
        }
        return flow;
    }

    /**
     * An installation put back on a machine as it stands now, with the answers it had been given, including
     * bsdinstall's own pages.
     *
     * <p>The disks are read again rather than remembered, so a disk pulled out while the world was away is simply not
     * on the list any more; so are the desktops, but the one chosen, which stays with the installation it is part of
     * whether the machine has found its network yet or not.
     */
    public static InstallerFlow restored(final IOsHost machine, final ServerLevel level, final OsDef system,
                                         final CompoundTag memo) {
        final String answers = system.installerStyle().asksMirror() ? mirrorHost(machine, level) : "";
        final String mirror = answers.isEmpty() ? memo.getString("Mirror") : answers;
        final boolean carried = (memo.getInt("Options") & InstallerFlow.OWN_DESKTOPS) != 0;
        final List<InstallerFlow.Desktop> desktops = new ArrayList<>(carried ? desktopsCarried(machine, system)
                : desktopsServed(machine, level, system, answers));
        final String chosen = memo.getString("Desktop");
        if (memo.contains("DesktopName") && desktops.stream().noneMatch(one -> one.id().equals(chosen))) {
            desktops.add(new InstallerFlow.Desktop(chosen, memo.getString("DesktopName"), memo.getInt("DesktopMb"),
                    memo.getInt("DesktopTicks")));
        }
        final InstallerFlow flow = InstallerFlow.restored(system.installerStyle(), system.id().toString(),
                system.displayName(), system.footprintMb(), memo.getInt("Copy"),
                disksOf(machine, system.installerStyle()), desktops, mirror, memo.getInt("Stage"),
                memo.getInt("Slot"), memo.getString("Name"), chosen, memo.getInt("Erase"), memo.getBoolean("Ports"),
                memo.getBoolean("UseMirror"), memo.getBoolean("Cron"), memo.getBoolean("Sshd"),
                memo.getInt("Options"));
        flow.setFacts(factsFor(machine, system));
        return flow;
    }

    /**
     * What this computer calls itself: the name it was given, else the one on the assembly screen, else the
     * plain word.
     *
     * <p>Not the host name, which is this lowered and hyphenated for the network. This is the name a player
     * typed and should see written back to them.
     */
    public static String machineName(final IOsHost machine) {
        final String console = machine.console() == null ? "" : machine.console().computerName();
        if (console != null && !console.isBlank()) {
            return console;
        }
        final String custom = machine.customName();
        return custom == null || custom.isBlank() ? "computer" : custom;
    }

    /**
     * The name this computer answers to on a network and at a Unix prompt: its own name lowered and hyphenated,
     * or its system's when it was never given one. What a system writes about its host name on its way up has
     * to be this, since it is what the prompt will say a moment later.
     */
    public static String hostName(final IOsHost machine) {
        return machine instanceof IComputerTerminalHost terminal ? terminal.hostname() : machineName(machine);
    }

    /* Whether that system's medium brings desktops its installer asks about: a Linux's does. */
    private static boolean carriesDesktops(final OsDef system) {
        return system.platform() == Platform.LINUX && system.installerStyle().asksMirror();
    }

    /* The desktops on the system's own medium, which are all of that system's, read as fast as the disc is. */
    private static List<InstallerFlow.Desktop> desktopsCarried(final IOsHost machine, final OsDef system) {
        final Era era = machine.installedEra();
        final Set<String> all = OsRegistry.programs().stream()
                .filter(spec -> spec.kind() == ProgramKind.DESKTOP_ENVIRONMENT).map(ProgramSpec::commandName)
                .collect(Collectors.toSet());
        return desktopsFor(system, era, SetupTiming.eraFactor(era), all).stream()
                .map(desktop -> new InstallerFlow.Desktop(desktop.id(), desktop.name(), desktop.sizeMb(),
                        SetupTiming.ticks(desktop.sizeMb(), MediaFormat.DVD, false, SetupTiming.eraFactor(era))))
                .toList();
    }

    /* The desktops the machine's Mirror has for the system it is setting up; none with no Mirror to ask. */
    private static List<InstallerFlow.Desktop> desktopsServed(final IOsHost machine, final ServerLevel level,
                                                              final OsDef system, final String mirror) {
        final Era era = machine.installedEra();
        return mirror.isEmpty() ? List.of() : desktopsFor(system, era, SetupTiming.eraFactor(era),
                NetworkMirror.of(machine, level).held(level, MirrorRepositories.forSystem(system)).keySet());
    }

    /*
     * The name a new system is installed under: the one the computer itself was given, on its own screen, else the
     * name its system went by, else the one its network knows it by. The computer's own comes first because the other
     * is the disk's: a disk brought from another computer still carries that computer's name, which the computer was
     * never called. A plain word for every computer with no name would give two of them the same one, and whoever took
     * what the installer offered twice had two computers of one name on a network.
     */
    private static String nameToInstallUnder(final IOsHost machine) {
        final String custom = machine.customName();
        if (custom != null && !custom.isBlank()) {
            return custom;
        }
        final String called = machine.console() == null ? "" : machine.console().computerName();
        return called == null || called.isBlank() ? hostName(machine) : called;
    }

    /*
     * The disk's partitions and the free space between them, in the order they lie, each with what it holds: its free
     * room, its system and its label read off the partition itself.
     */
    /*
     * The disk's table as an installer reads it: the one written on it, or none at all for a new disk, nothing written
     * to it and no table, which every setup shows as unallocated space. A disk used whole without a table, with stored
     * items, files or a system on it, keeps the one partition over it all, so what it holds is never offered as empty
     * space.
     */
    private static DiskLayout tableOf(final ItemStack disk) {
        final DiskLayout layout = DiskPartitions.layout(disk);
        final FilesystemContents files = DiskFiles.of(disk);
        if (DiskPartitions.written(disk) || !files.files().isEmpty() || !files.directories().isEmpty()
                || !OsDisks.systemsOn(disk).ids().isEmpty() || DriveVolumes.peek(disk).usedWeight() > 0L) {
            return layout;
        }
        return DiskLayout.empty(layout.scheme(), layout.diskMb());
    }

    private static List<DiskSpot> spotsOf(final ItemStack disk) {
        final DiskLayout layout = tableOf(disk);
        final List<DiskSpot> spots = new ArrayList<>();
        for (final PartitionEntry partition : layout.partitions()) {
            final String fs = partition.fs() == null ? "" : partition.fs().serializedName();
            if (!partition.holdsData()) {
                spots.add(new DiskSpot(partition.number(), partition.startMb(), partition.sizeMb(),
                        partition.sizeMb(), fs, "", "", partition.role(), partition.active()));
                continue;
            }
            final ItemStack volume = DiskPartitions.view(disk, partition.number());
            final long freeMb = DiskPartitions.freeMbOf(volume);
            final String label = volume.getOrDefault(ComputingComponents.VOLUME_LABEL.get(), "");
            spots.add(new DiskSpot(partition.number(), partition.startMb(), partition.sizeMb(), freeMb, fs,
                    systemNameOn(volume), label, partition.role(), partition.active()));
        }
        for (final DiskLayout.FreeSpace gap : layout.free()) {
            spots.add(DiskSpot.free(gap.startMb(), gap.sizeMb()));
        }
        spots.sort(Comparator.comparingLong(DiskSpot::startMb));
        return spots;
    }

    /*
     * The disk in that slot, when the installer may still change its table: before the copy starts, and only a disk
     * the installer offers. Empty otherwise.
     */
    private static ItemStack editable(final IOsHost machine, final InstallerFlow flow, final int slot) {
        if (flow.started() || flow.diskAt(slot) == null || slot < 0 || slot >= machine.diskSlots()) {
            return ItemStack.EMPTY;
        }
        return machine.diskInSlot(slot);
    }

    /*
     * Writes a change the disk step made to a table, emptying the partition it touched when {@code empties} (a
     * partition made or formatted), and reads the disks again so the page lists them as they now are.
     */
    private static boolean rewrite(final IOsHost machine, final InstallerFlow flow, final ItemStack disk,
                                   final DiskLayout.Change change, final boolean empties) {
        if (!change.ok() || change.layout() == null) {
            return false;
        }
        if (empties) {
            forgetSoftwareOn(machine, disk, List.of(change.number()));
        }
        DiskPartitions.relayout(disk, change.layout());
        if (empties) {
            DiskPartitions.wipe(disk, change.number());
        }
        flow.refreshDisks(disksOf(machine, flow.style()));
        machine.markChanged();
        return true;
    }

    /**
     * Leaves the disk in {@code slot} as an installation by hand laid it out: its table, the filesystems made on it, and
     * open at the partition the system goes on. Nothing is touched of a disk the system takes whole.
     */
    public static void layOut(final IOsHost machine, final int slot, final LiveInstallState.Layout by) {
        final ItemStack disk = slot < 0 || slot >= machine.diskSlots() ? ItemStack.EMPTY : machine.diskInSlot(slot);
        if (disk.isEmpty() || by.root() == 0) {
            return;
        }
        final DiskLayout was = DiskPartitions.layout(disk);
        final List<PartitionEntry> parts = new ArrayList<>();
        final List<Integer> made = new ArrayList<>();
        for (final LiveInstallState.Layout.Part part : by.parts()) {
            final PartitionEntry before = was.find(part.number());
            final boolean same = before != null && before.startMb() == part.startMb()
                    && before.sizeMb() == part.sizeMb();
            // One the session left as it found it keeps its filesystem, and all there is on it.
            final FileSystemType fs = part.made() ? part.esp() ? FileSystemType.FAT32 : FileSystemType.EXT4
                    : same ? before.fs() : null;
            parts.add(new PartitionEntry(part.number(), part.startMb(), part.sizeMb(), fs,
                    part.esp() ? PartitionRole.EFI : PartitionRole.DATA, !by.gpt() && part.number() == by.root()));
            if (part.made() || !same) {
                made.add(part.number());
            }
        }
        final DiskLayout next = by.written() ? new DiskLayout(by.gpt() ? PartitionScheme.GPT : PartitionScheme.MBR,
                was.diskMb(), parts) : new DiskLayout(was.scheme(), was.diskMb(), parts);
        if (next.find(by.root()) == null) {
            return;
        }
        forgetSoftwareOn(machine, disk, made);
        DiskPartitions.relayout(disk, next);
        for (final int number : made) {
            DiskPartitions.wipe(disk, number);
        }
        DiskPartitions.open(disk, by.root());
        for (final LiveInstallState.Layout.Part part : by.parts()) {
            final ItemStack volume = part.label().isEmpty() ? ItemStack.EMPTY
                    : DiskPartitions.view(disk, part.number());
            if (!volume.isEmpty() && !part.esp()) {
                volume.set(ComputingComponents.VOLUME_LABEL.get(), part.label());
                DiskPartitions.commit(disk, volume);
            }
        }
        MountedFolders.set(disk, by.folders());
        machine.markChanged();
    }

    /*
     * The folders on partitions of their own, by the partition each one starts at in the table the plan leaves. One whose
     * partition is gone by then, or is the system's, its swap or the firmware's, stays where the system is.
     */
    private static Map<String, Integer> foldersOf(final Placement placement, final InstallPlan.Plan plan,
                                                  final DiskLayout layout) {
        final Map<String, Integer> folders = new HashMap<>();
        if (plan.wholeDisk()) {
            return folders;
        }
        placement.folders().forEach((folder, startMb) -> {
            for (final PartitionEntry partition : layout.partitions()) {
                if (partition.startMb() == startMb && partition.number() != plan.systemPartition()
                        && partition.role() == PartitionRole.DATA && !partition.swap()) {
                    folders.put(folder, partition.number());
                }
            }
        });
        return folders;
    }

    /* Writes a plan on its disk: erased first when it takes the disk whole, then laid out, emptied and opened. */
    private static void write(final IOsHost machine, final InstallPlan.Plan plan) {
        if (plan.wholeDisk()) {
            machine.formatDisk(plan.slot());
        }
        final ItemStack disk = machine.diskInSlot(plan.slot());
        if (!plan.wholeDisk()) {
            forgetSoftwareOn(machine, disk, plan.made());
        }
        DiskPartitions.relayout(disk, plan.layout());
        for (final int number : plan.made()) {
            DiskPartitions.wipe(disk, number);
        }
        DiskPartitions.open(disk, plan.systemPartition());
    }

    /*
     * The programs a system had installed, its history and its settings are held by the machine while it runs and
     * written back to the partition it starts from. When that very partition is about to be emptied they go with
     * it: left in the machine they were written back after the format, and the system installed over the old one
     * came up with the old one's programs on its desktop. Asked before the partition is touched, while the machine
     * still answers with the console of the system that is going.
     */
    private static void forgetSoftwareOn(final IOsHost machine, final ItemStack disk, final List<Integer> emptied) {
        if (disk.isEmpty() || disk != machine.systemDisk() || machine.console() == null) {
            return;
        }
        if (emptied.contains(DiskPartitions.table(disk).open())) {
            machine.console().wipeSoftware();
        }
    }

    /**
     * The system on that disk, by the name a person reads: the one on the partition it starts from, else the first on
     * any other, or empty when it carries none.
     */
    private static String holderOf(final ItemStack disk, final List<DiskSpot> spots) {
        final String open = systemNameOn(disk);
        if (!open.isEmpty()) {
            return open;
        }
        for (final DiskSpot spot : spots) {
            if (spot.hasSystem()) {
                return spot.holds();
            }
        }
        return "";
    }

    /** The system on that volume, by the name a person reads, or empty when it carries none. */
    private static String systemNameOn(final ItemStack volume) {
        final ResourceLocation osId = OsDisks.systemOn(volume);
        @Nullable final OsDef held = osId == null ? null : OsRegistry.getOs(osId);
        return held == null ? "" : held.displayName();
    }
}
