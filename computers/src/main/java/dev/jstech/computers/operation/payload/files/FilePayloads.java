/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.files;

import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.CodeFileReplies;
import dev.jstech.computers.client.os.FilesApps;
import dev.jstech.computers.client.os.TeamPeekerFilesApp;
import dev.jstech.computers.gui.help.HelpViews;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.machine.DriveTable;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.files.FileAccess.DatIndex;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.FileContentPayload;
import dev.jstech.computers.operation.payload.FolderContentPayload;
import dev.jstech.computers.operation.payload.RequestDiskFilesPayload;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.RequestFolderContentPayload;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.VolumeLabel;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.defrag.DefragRunner;
import dev.jstech.computers.os.defrag.DefragState;
import dev.jstech.computers.os.disk.DiskCommand;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.InstallerLayout;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.InstallerProjection;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.FetchView;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.cli.interac.InteracState;
import dev.jstech.computers.program.cli.interac.InteracView;
import dev.jstech.computers.program.cli.interac.InteracWire;
import dev.jstech.computers.program.cli.menushell.MenuShellListing;
import dev.jstech.computers.program.cli.menushell.MenuShellView;
import dev.jstech.computers.program.cli.msd.MsdState;
import dev.jstech.computers.program.cli.msd.MsdView;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.host.Hosts;
import dev.jstech.core.network.payload.IPayloadGate;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import io.netty.buffer.ByteBufUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import static dev.jstech.computers.operation.payload.files.FileAccess.NET_ROOT;
import static dev.jstech.computers.operation.payload.files.FileAccess.datIndexOf;
import static dev.jstech.computers.operation.payload.files.FileAccess.filesystemKindOf;
import static dev.jstech.computers.operation.payload.files.FileAccess.mediaStackFor;
import static dev.jstech.computers.operation.payload.files.FileAccess.mediaSubPath;
import static dev.jstech.computers.operation.payload.files.FileAccess.netDos;
import static dev.jstech.computers.operation.payload.files.FileAccess.netShell;
import static dev.jstech.computers.operation.payload.files.FileAccess.volumeOf;

/**
 * The payloads that list a computer's drives and folders and read the contents of a file.
 */
public final class FilePayloads {

    private static final long BYTES_A_MEGABYTE = 1_048_576L;
    private static final String FILES = WindowKeys.of(Programs.FILES);
    private static final String THIS_PC = WindowKeys.of(Programs.THIS_PC);
    private static final IPayloadGate<RequestDiskFilesPayload> AT_THE_MACHINE =
            ComputerAccess.machine(RequestDiskFilesPayload::hostPos);
    private static final IPayloadGate<RequestFileContentPayload> AT_THE_FILES_MACHINE =
            ComputerAccess.machine(RequestFileContentPayload::hostPos);

    private FilePayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        // At the machine any folder; in sight of its desktop on a monitor, the one its own window there shows.
        ComputerAccess.accept(registrar, RequestDiskFilesPayload.TYPE, RequestDiskFilesPayload.STREAM_CODEC,
                ComputerAccess.anyOf(AT_THE_MACHINE,
                        ComputerAccess.inSightOfFace(RequestDiskFilesPayload::hostPos)),
                FilePayloads::handleRequestDiskFiles,
                (player, asked) -> unanswered(player, FileUnansweredPayload.LISTING, asked.dir()));
        registrar.playToClient(DiskFilesPayload.TYPE, DiskFilesPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(FilePayloads::handleDiskFiles));
        registrar.playToClient(StarredFilesPayload.TYPE, StarredFilesPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> FilesApps.acceptStarred(payload)));
        // At the machine any file; in sight of its desktop, one that a window there has open.
        ComputerAccess.accept(registrar, RequestFileContentPayload.TYPE, RequestFileContentPayload.STREAM_CODEC,
                ComputerAccess.anyOf(AT_THE_FILES_MACHINE,
                        ComputerAccess.inSightOfFace(RequestFileContentPayload::hostPos)),
                FilePayloads::handleRequestFileContent,
                (player, asked) -> unanswered(player, FileUnansweredPayload.CONTENT, asked.path()));
        ComputerAccess.accept(registrar, RequestFolderContentPayload.TYPE, RequestFolderContentPayload.STREAM_CODEC,
                ComputerAccess.machine(RequestFolderContentPayload::hostPos),
                FilePayloads::handleRequestFolderContent,
                (player, asked) -> unanswered(player, FileUnansweredPayload.FOLDER, asked.dir()));
        registrar.playToClient(FileUnansweredPayload.TYPE, FileUnansweredPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(FilePayloads::handleUnanswered));
        registrar.playToClient(FolderContentPayload.TYPE, FolderContentPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(FilePayloads::handleFolderContent));
        registrar.playToClient(FileContentPayload.TYPE, FileContentPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(FilePayloads::handleFileContent));
    }

    /*
     * Whether a Files window open on that computer shows the folder {@code dir}: the one it stands in, or one above it,
     * which a view in columns lists beside it.
     */
    private static boolean onItsGlass(final IOsHost computer, final String dir) {
        for (final OpenWindow open : computer.openWindows()) {
            if ((open.key().startsWith(FILES) || open.key().startsWith(THIS_PC)) && open.standsIn(dir)) {
                return true;
            }
        }
        return false;
    }

    /*
     * Whether a window open on that computer has the file {@code path} open, which its glass then shows to anybody. A
     * path that asks something of the machine, as the disk tools' do, is no file and is asked at its screen alone.
     */
    private static boolean shownOpen(final IOsHost computer, final String path) {
        return !DefragState.names(path) && !DiskCommand.names(path) && !SshFiles.names(path)
                && computer.openWindows().stream().anyMatch(open -> open.hasOpen(path));
    }

    private static void handleRequestDiskFiles(final RequestDiskFilesPayload payload, final ServerPlayer player,
                                               final ServerLevel level) {
        if (!AT_THE_MACHINE.admits(player, payload)
                && !(Hosts.at(level, payload.hostPos()) instanceof IOsHost shown && onItsGlass(shown, payload.dir()))) {
            unanswered(player, FileUnansweredPayload.LISTING, payload.dir());
            return;
        }
        final List<DiskFilesPayload.WireFile> wire = new ArrayList<>();
        final List<DiskFilesPayload.WireVolume> volumes = new ArrayList<>();
        long diskMb = 0L;
        long freeMb = 0L;
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer) {
            final DiskSpec system = HardwareRegistry.disk(computer.systemDisk());
            if (system != null) {
                diskMb = system.capacityMb();
                freeMb = computer.systemDiskFreeMb();
            }
            volumes.addAll(driveVolumes(computer, level));
            // The other machines' shared folders, reached through this machine's own shell.
            if (netShell(level, computer) != null) {
                volumes.add(new DiskFilesPayload.WireVolume(NET_ROOT, DiskFilesPayload.NETWORK.text()));
            }
            final String reqDir = payload.dir();
            if (reqDir.startsWith(NET_ROOT)) {
                listNetworkInto(wire, level, computer, reqDir);
            } else if (reqDir.startsWith("media:")) {
                // Browsing a removable medium in a linked drive.
                listMediaInto(wire, level, computer, reqDir);
            } else {
                final ItemStack disk = computer.systemDisk();
                final FilesystemKind kind =
                        filesystemKindOf(computer);
                if (!disk.isEmpty()
                        && kind != FilesystemKind.NONE) {
                    // Subdirectories first (folders before files, Windows-style).
                    for (final String d
                            : DiskFilesystem.listDirs(
                                    disk, reqDir, kind)) {
                        wire.add(new DiskFilesPayload.WireFile(d, "", 0L, false, true));
                    }
                    addFiles(wire, disk, DiskFilesystem.list(disk, reqDir, kind), "");
                    /*
                     * The system's own files and the installed programs' folders are generated, not
                     * stored, and take their place among the real entries; a real one with the same
                     * name (a folder the player made) wins.
                     */
                    final Set<String> seen = new HashSet<>();
                    for (final DiskFilesPayload.WireFile f : wire) {
                        seen.add(f.path());
                    }
                    for (final InstallerLayout.Entry e
                            : ProgramFilesProjection.list(computer, reqDir)) {
                        if (seen.add(e.path())) {
                            /*
                             * A generated folder stays; a generated file is the player's to delete, warned first.
                             * Both are the system's, which is what a refusal on the folder says.
                             */
                            wire.add(new DiskFilesPayload.WireFile(e.path(),
                                    e.directory() ? "" : e.type().extension(),
                                    e.directory() ? 0L : ProgramFilesProjection.weightOf(computer, e.path()),
                                    e.directory(), e.directory(), "", 0L, true));
                        }
                    }
                }
                /*
                 * A disc in a drive is a volume of its own, listed beside the disk under This PC and
                 * in the explorer's tree; it is not a folder inside the disk, so the disk's root does
                 * not list it.
                 */
            }
        }
        // A crowded folder, or a machine of more drives than the packet names, is clipped by the payload itself.
        PacketDistributor.sendToPlayer(player, new DiskFilesPayload(payload.hostPos(), payload.dir(), wire, volumes,
                diskMb, freeMb, networkName(level, Hosts.at(level, payload.hostPos()))));
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer && computer.console() != null) {
            PacketDistributor.sendToPlayer(player, new StarredFilesPayload(payload.hostPos(),
                    computer.console().settings().starredFiles().encoded()));
        }
    }

    /* The machine's network by the name it was given, or its short id while it has none; empty off any network. */
    private static String networkName(final ServerLevel level, @Nullable final BlockEntity block) {
        final NetworkUuid network = block instanceof IOsHost computer ? computer.networkUuid() : null;
        return network == null ? "" : NetworkNames.of(level.getServer(), network)
                .orElse(ShortId.of(network.asString()));
    }

    /**
     * The volumes a computer mounts, as its drive tree lists them: the system disk, when it has a filesystem, then
     * each linked drive with a medium in it, keyed {@code ""} and {@code media:<readerPos>}. The order gives the drive
     * letters, so every window that names a drive counts them from this list.
     */
    public static List<DiskFilesPayload.WireVolume> driveVolumes(final IOsHost computer, final ServerLevel level) {
        final List<DiskFilesPayload.WireVolume> volumes = new ArrayList<>();
        final Set<Character> taken = new HashSet<>();
        if (!computer.systemDisk().isEmpty() && filesystemKindOf(computer) != FilesystemKind.NONE) {
            // Quince's systems call the disk they start from Quince HD until the player names it.
            final OsDef os = computer.installedOs();
            final TextKey unnamed = os != null && os.platform() == Platform.QUINCE ? DiskFilesPayload.QUINCE_DISK
                    : DiskFilesPayload.LOCAL_DISK;
            // Frames 95 calls a disk nobody named by its letter alone, (C:), as the real one did.
            final boolean bare = os != null && os.platform() == Platform.FRAMES && os.familyRank() == 1;
            final long[] figures = figuresOf(computer.systemDisk());
            volumes.add(new DiskFilesPayload.WireVolume("", VolumeLabel.of(computer.systemDisk(),
                    bare ? Text.EMPTY : unnamed.text()), "C", figures[0], figures[1],
                    DiskFilesPayload.WireVolume.SYSTEM));
            taken.add('C');
        }
        /*
         * The machine's other volumes, at the letters it keeps for them: the other partitions of its disks and the
         * other disks themselves, each reached by a key as a removable one is.
         */
        final Map<String, Character> letters = DriveTable.volumeLetters(computer);
        final long here = ((BlockEntity) computer).getBlockPos().asLong();
        for (int slot = 0; slot < computer.diskSlots(); slot++) {
            final ItemStack disk = computer.diskInSlot(slot);
            if (disk.isEmpty() || !DriveVolumes.isDisk(disk)) {
                continue;
            }
            for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
                final int number = volume.partition() == null ? 0 : volume.partition().number();
                final Character letter = letters.get(DriveTable.placeOf(slot, number));
                if (letter == null) {
                    continue;
                }
                final long[] figures = figuresOf(volume.stack());
                volumes.add(new DiskFilesPayload.WireVolume(MediaVolume.internal(here, slot, number).key(),
                        VolumeLabel.of(volume.stack(), DiskFilesPayload.NEW_VOLUME.text()), String.valueOf(letter),
                        figures[0], figures[1], DiskFilesPayload.WireVolume.DISK));
                taken.add(letter);
            }
        }
        // Each removable drive at the letter it keeps, as the shell and every other window letter it.
        final List<IMediaDrive> drives = MachineMedia.of(computer, level).drives();
        final List<Character> driveLetters = DriveTable.mediaLetters(computer, drives, taken);
        for (int d = 0; d < drives.size(); d++) {
            final IMediaDrive drive = drives.get(d);
            final String letter = d < driveLetters.size() ? String.valueOf(driveLetters.get(d)) : "";
            final ItemStack medium = drive.medium();
            if (medium.isEmpty()) {
                // A drive with nothing in it is still listed, by what it is and with no size (WireVolume.noMedium).
                volumes.add(new DiskFilesPayload.WireVolume(drive.volume().key(), drive.type().driveName(), letter,
                        0L, 0L, drive.type().serializedName()));
                continue;
            }
            /*
             * An installer's drive is named for what it installs ("Frames 11 Setup"), so the tree says what is in the
             * drive before it is opened. A docked disk is named as the disk is.
             */
            final Text fallback = drive.volume().docked() ? GameText.of(medium.getHoverName())
                    : InstallerProjection.facts(medium)
                            .map(f -> DiskFilesPayload.SETUP.with(f.name()))
                            .orElse(DiskFilesPayload.REMOVABLE_DRIVE.text());
            final long[] figures = figuresOf(medium);
            volumes.add(new DiskFilesPayload.WireVolume(drive.volume().key(), VolumeLabel.of(medium, fallback),
                    letter, figures[0], figures[1], drive.type().serializedName()));
        }
        return volumes;
    }

    /* How large a volume is and how much of it is free, in megabytes: what its bar under This PC is drawn from. */
    private static long[] figuresOf(final ItemStack stack) {
        final long capacityWeight;
        final long totalMb;
        if (HardwareRegistry.disk(stack) != null) {
            final long items = DiskPartitions.capacityItems(stack);
            capacityWeight = DriveVolumes.usableCapacity(stack, items) * StorageKey.MB_EQ_PER_ITEM;
            totalMb = items * EraStorage.mbPerItem(DiskFilesystem.eraOf(stack));
        } else if (stack.getItem() instanceof FormattedMediaItem medium) {
            capacityWeight = medium.capacityWeight();
            totalMb = medium.format().capacityBytes() / BYTES_A_MEGABYTE;
        } else {
            return new long[] {0L, 0L};
        }
        final long free = capacityWeight <= 0L ? 0L
                : Math.min(totalMb, totalMb * DriveTable.freeWeightOf(stack) / capacityWeight);
        return new long[] {totalMb, Math.max(0L, free)};
    }

    /** Lists what a network path holds into {@code wire}: hosts, a host's shares, or a shared folder. */
    private static void listNetworkInto(final List<DiskFilesPayload.WireFile> wire,
            final ServerLevel level, final IOsHost computer, final String reqDir) {
        final ServerCliComputer shell = netShell(level, computer);
        if (shell == null) {
            return;
        }
        final ICliComputer.FsResult listing = shell.listDisk(netDos(reqDir));
        if (!listing.ok() || listing.entries() == null) {
            return;
        }
        final String prefix = reqDir.equals(NET_ROOT) ? NET_ROOT : reqDir + "/";
        for (final ICliComputer.FsEntry entry : listing.entries()) {
            wire.add(new DiskFilesPayload.WireFile(prefix + entry.name(), entry.ext(), entry.weightMbEq(),
                    entry.readOnly(), entry.isDir()));
        }
    }

    /** Lists a removable medium's files into {@code wire}, paths prefixed {@code media:<readerPos>/}. */
    private static void listMediaInto(final List<DiskFilesPayload.WireFile> wire,
            final ServerLevel level,
            final IOsHost computer,
            final String reqDir) {
        final ItemStack media = mediaStackFor(level, computer, reqDir);
        if (media.isEmpty()) {
            return;
        }
        final MediaVolume volume = MediaVolume.parse(reqDir);
        if (volume == null) {
            return;
        }
        final String subDir = MediaVolume.subPath(reqDir);
        final FilesystemKind kind =
                FilesystemKind.HIERARCHICAL;
        final String prefix = volume.key() + "/";
        /*
         * An installer shows the disc of its era: setup, readme, manifest and payload, generated from
         * the medium's stamp the way a disk's .dat files are generated from its storage. It carries no
         * stored files of its own, so the projection is the whole listing; a data medium lists what it
         * really holds.
         */
        for (final InstallerLayout.Entry e
                : InstallerProjection.list(media, subDir)) {
            wire.add(new DiskFilesPayload.WireFile(prefix + e.path(),
                    e.directory() ? "" : e.type().extension(), 0L, true, e.directory()));
        }
        for (final String d : DiskFilesystem.listDirs(
                media, subDir, kind)) {
            wire.add(new DiskFilesPayload.WireFile(prefix + d, "", 0L, false, true));
        }
        addFiles(wire, media, DiskFilesystem.list(media, subDir, kind), prefix);
    }

    /**
     * A listed file on the wire. A {@code .dat} row also carries the item it projects and how many are
     * stored, so the explorer shows the item and its count rather than a file name a player has to decode.
     */
    private static void addFiles(final List<DiskFilesPayload.WireFile> wire, final ItemStack volume,
            final List<DiskFilesystem.FileEntry> entries, final String prefix) {
        // The storage is projected once per listing, and only when a .dat row needs it.
        DatIndex datIndex = null;
        for (final DiskFilesystem.FileEntry e : entries) {
            String itemId = "";
            long count = 0L;
            if (e.type() == FileType.DAT && DriveVolumes.isDisk(volume)) {
                if (datIndex == null) {
                    datIndex = datIndexOf(volume);
                }
                final StorageKey key = datIndex.keys().get(e.path());
                if (key != null && key.item() != null) {
                    itemId = BuiltInRegistries.ITEM.getKey(key.item()).toString();
                    count = datIndex.storage().items().getOrDefault(key, 0L);
                }
            }
            wire.add(new DiskFilesPayload.WireFile(prefix + e.path(), e.type().extension(), e.weight(),
                    e.readOnly(), false, itemId, count));
        }
    }

    private static void handleDiskFiles(final DiskFilesPayload payload, final Player player) {
        // The drives a listing names are the machine's, whoever asked, so the desktop takes them from any of them.
        ActiveDesktop.acceptVolumes(payload);
        if (!CodeFileReplies.listing(payload)) {
            FilesApps.accept(payload);
            TeamPeekerFilesApp.accept(payload);
        }
    }

    /**
     * Reads a whole folder of one kind of file at once.
     *
     * <p>An editor that reports on a program's neighbours has to read them all, and twenty files one at
     * a time is twenty round trips for what is really one question. Only the machine's own disk is read,
     * because a removable medium is browsed rather than compiled against.
     */
    private static void handleRequestFolderContent(final RequestFolderContentPayload payload, final ServerPlayer player,
                                                   final ServerLevel level) {
        final List<FolderContentPayload.WireFile> files = new ArrayList<>();
        long bytes = 0L;
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer) {
            final ItemStack disk = computer.systemDisk();
            final FilesystemKind kind = filesystemKindOf(computer);
            if (!disk.isEmpty() && kind != FilesystemKind.NONE) {
                final String suffix = payload.extension().toLowerCase(Locale.ROOT);
                for (final DiskFilesystem.FileEntry entry
                        : DiskFilesystem.list(disk, payload.dir(), kind)) {
                    if (files.size() >= FolderContentPayload.MAX_FILES) {
                        break;
                    }
                    if (!entry.path().toLowerCase(Locale.ROOT).endsWith(suffix)) {
                        continue;
                    }
                    final String text = DiskFilesystem
                            .read(disk, entry.path()).orElse("");
                    /*
                     * A file too long for one reply is left out rather than cut: half a program
                     * would compile to complaints that are the payload's fault, not the player's.
                     */
                    // The reply stops before it would pass what one packet may carry, however wide its letters.
                    final int size = ByteBufUtil.utf8Bytes(text) + ByteBufUtil.utf8Bytes(entry.path());
                    if (bytes + size > FolderContentPayload.MOST_BYTES) {
                        break;
                    }
                    if (text.length() <= FolderContentPayload.MAX_TEXT) {
                        files.add(new FolderContentPayload.WireFile(entry.path(), text));
                        bytes += size;
                    }
                }
            }
        }
        PacketDistributor.sendToPlayer(player, new FolderContentPayload(payload.dir(), files));
    }

    private static void handleFolderContent(final FolderContentPayload payload, final Player player) {
        CodeFileReplies.folder(payload);
    }

    private static void handleRequestFileContent(final RequestFileContentPayload payload, final ServerPlayer player,
                                                 final ServerLevel level) {
        if (!AT_THE_FILES_MACHINE.admits(player, payload) && !(Hosts.at(level, payload.hostPos())
                instanceof IOsHost shown && shownOpen(shown, payload.path()))) {
            unanswered(player, FileUnansweredPayload.CONTENT, payload.path());
            return;
        }
        if (SshFiles.names(payload.path())) {
            sendFarFile(payload, player, level);
            return;
        }
        String content = "";
        boolean exists = false;
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer) {
            final Optional<String> interac = interacScreen(level, computer, player, payload.path());
            final Optional<String> shown = interac.isPresent() ? interac
                    : fetchScreen(level, computer, player, payload.path());
            final Optional<String> msd = shown.isPresent() ? shown
                    : msdScreen(level, computer, player, payload.path());
            final Optional<String> listed = msd.isPresent() ? msd
                    : menuShellListing(level, computer, player, payload.path());
            // The Defrag's state, after whatever the request asks of it, for its screen, its windows and fsck.
            final Optional<String> defrag = listed.isPresent() ? listed : DefragState.names(payload.path())
                    ? Optional.of(DefragRunner.reply(computer, level, payload.path())) : Optional.empty();
            // The disks, after whatever change a disk tool asks of them, for Disk Management and its kin.
            final Optional<String> drawn = defrag.isPresent() ? defrag : DiskCommand.names(payload.path())
                    ? Optional.of(DiskTools.reply(computer, level, payload.path())) : Optional.empty();
            // A help viewer draws from the player's manuals; what it was opened on is all it needs, and no disk has it.
            final Optional<String> help = drawn.isPresent() ? drawn
                    : HelpViews.names(payload.path()) ? Optional.of("") : Optional.empty();
            final Optional<String> read = help.isPresent() ? help
                    : readDiskFile(level, computer, payload.path());
            if (read.isPresent()) {
                content = read.get();
                exists = true;
            }
        }
        /*
         * A file past what the packet may carry is said to be too large rather than handed over: the cap
         * throws when it is given more than it takes, so this used to take the packet down instead.
         */
        if (content.length() > FileContentPayload.MAX_CONTENT) {
            PacketDistributor.sendToPlayer(player, FileContentPayload.tooLarge(payload.path()));
            return;
        }
        PacketDistributor.sendToPlayer(player, new FileContentPayload(payload.path(), content, exists));
    }

    /* Answers with a file of the machine an ssh session reaches. */
    private static void sendFarFile(final RequestFileContentPayload payload, final ServerPlayer player,
                                    final ServerLevel level) {
        final Optional<String> read = Hosts.at(level, payload.hostPos()) instanceof IOsHost near
                ? readFarFile(level, near, payload.path()) : Optional.empty();
        final String text = read.orElse("");
        PacketDistributor.sendToPlayer(player, text.length() > FileContentPayload.MAX_CONTENT
                ? FileContentPayload.tooLarge(payload.path())
                : new FileContentPayload(payload.path(), text, read.isPresent()));
    }

    /**
     * The full-screen view of the network, read by the machine that is on it, when that is what was asked
     * for rather than a file.
     *
     * <p>It comes this way because a screen is asked for exactly as a file is: the terminal names the state it
     * wants and is handed back what is on it, to lay out in its player's language. Anything the name says was asked
     * of the network happens here too, on the machine, with the player who typed it in hand, so a row taken into
     * somebody's hands goes into the right hands.
     */
    private static Optional<String> interacScreen(final ServerLevel level, final IOsHost computer,
                                                  final ServerPlayer player, final String path) {
        if (!InteracState.names(path) || !(computer instanceof IComputerTerminalHost terminal)) {
            return Optional.empty();
        }
        final ServerCliComputer shell = new ServerCliComputer(terminal, level, player);
        return Optional.of(InteracWire.write(InteracView.screen(shell, InteracState.of(path))));
    }

    /* fetch's logo and readout of the machine asked, when that is what was asked for; an empty view off a system. */
    private static Optional<String> fetchScreen(final ServerLevel level, final IOsHost computer,
                                                final ServerPlayer player, final String path) {
        if (!FetchView.names(path) || !(computer instanceof IComputerTerminalHost terminal)) {
            return Optional.empty();
        }
        final ServerCliComputer shell = new ServerCliComputer(terminal, level, player);
        final ICliComputer.SystemInfo info = shell.systemInfo();
        return Optional.of(info == null ? "" : String.join("\n", FetchView.screen(shell, info)));
    }

    /**
     * The diagnostics screen of the Vintage systems, drawn by the machine, when that is what was asked for: asked
     * for as a file is, and anything the name says was asked of a port carried out here, on the machine.
     */
    private static Optional<String> msdScreen(final ServerLevel level, final IOsHost computer,
                                              final ServerPlayer player, final String path) {
        if (!MsdState.names(path) || !(computer instanceof IComputerTerminalHost terminal)) {
            return Optional.empty();
        }
        final ServerCliComputer shell = new ServerCliComputer(terminal, level, player);
        return Optional.of(String.join("\n", MsdView.screen(shell, MsdState.of(path))));
    }

    /**
     * What a text-mode shell of the Vintage systems asked the machine, when that is what was asked for: a folder and
     * what is round it, or a search, read by the machine's own commands and handed back as lines.
     */
    private static Optional<String> menuShellListing(final ServerLevel level, final IOsHost computer,
                                                     final ServerPlayer player, final String path) {
        if (!MenuShellListing.names(path) || !(computer instanceof IComputerTerminalHost terminal)) {
            return Optional.empty();
        }
        return Optional.of(MenuShellView.answer(new ServerCliComputer(terminal, level, player), path));
    }

    /**
     * Reads a file the file explorer named, which is a path from the root of a disk rather than one
     * relative to wherever a shell happens to be.
     */
    public static Optional<String> readDiskFile(
            final ServerLevel level, final IOsHost computer, final String path) {
        if (LiveSessionFiles.names(path)) {
            // A file of a by-hand install, which is on no disk until the install is finished.
            return LiveSessionFiles.read(computer, path);
        }
        if (path.startsWith(NET_ROOT)) {
            final ServerCliComputer shell = netShell(level, computer);
            if (shell == null) {
                return Optional.empty();
            }
            final ICliComputer.FsResult read = shell.readFile(netDos(path));
            return read.ok() ? Optional.of(read.message().english()) : Optional.empty();
        }
        final boolean media = path.startsWith("media:");
        final ItemStack vol = volumeOf(level, computer, path);
        if (vol.isEmpty()) {
            return Optional.empty();
        }
        /*
         * A projected file on an installer (its readme, manifest or autorun) has no stored bytes to
         * read: its text is generated from the medium's stamp.
         */
        final Optional<String> projected = media
                ? InstallerProjection.text(vol, mediaSubPath(path))
                : ProgramFilesProjection.text(computer, path);
        return projected.isPresent() ? projected
                : DiskFilesystem.read(vol, media ? mediaSubPath(path) : path);
    }

    /**
     * Reads a file the terminal of {@code near} was given over ssh, by the name {@link SshFiles} gives it: read on the
     * machine it is on, and nothing once the session that reaches it is closed.
     */
    public static Optional<String> readFarFile(final ServerLevel level, final IOsHost near, final String path) {
        final SshTerminal.Session session = SshFiles.sessionOf(near, level, path);
        final String own = SshFiles.own(path);
        return session == null || !(session.terminal() instanceof IOsHost far) ? Optional.empty()
                : session.run(() -> readDiskFile(SshFiles.levelOf(far, level), far, own));
    }

    /* Tells a window that asked from no screen of the machine that nothing is coming, so that it waits no longer. */
    private static void unanswered(final ServerPlayer player, final byte asked, final String about) {
        PacketDistributor.sendToPlayer(player, new FileUnansweredPayload(asked, about));
    }

    private static void handleUnanswered(final FileUnansweredPayload payload, final Player player) {
        CodeFileReplies.unanswered(payload);
    }

    private static void handleFileContent(final FileContentPayload payload, final Player player) {
        /*
         * Every window that opens a file says it is waiting for that file, by name, before it asks.
         * An answer nobody is waiting for belongs to a window that has since closed, and is dropped.
         */
        CodeFileReplies.content(
                payload.path(), payload.content(), payload.exists(), payload.tooLarge());
    }
}
