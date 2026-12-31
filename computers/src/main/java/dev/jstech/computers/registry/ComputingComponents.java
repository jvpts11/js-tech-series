/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.registry;

import com.mojang.serialization.Codec;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.backup.TapeContents;
import dev.jstech.computers.chain.ChipClasses;
import dev.jstech.computers.crafting.CraftingEras;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.glasses.GlassesMark;
import dev.jstech.computers.hardware.LiquidNitrogen;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.os.DiskSystems;
import dev.jstech.computers.os.disk.PartitionTable;
import dev.jstech.computers.os.disk.PartitionView;
import dev.jstech.computers.os.disk.ZfsMember;
import dev.jstech.computers.os.fs.FilesSummary;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.portable.PortableLink;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.computers.wireless.KnownWifi;
import dev.jstech.computers.printer.PrintedDocument;
import dev.jstech.computers.printer.PrintedDocuments;
import dev.jstech.computers.program.RenamedPrograms;
import dev.jstech.computers.storage.DiskHealth;
import dev.jstech.computers.storage.DiskUsage;
import dev.jstech.computers.storage.ServerStorageContents;
import dev.jstech.computers.teracoin.ColdkeyData;
import dev.jstech.core.id.StableCodecs;
import dev.jstech.core.persistence.SaveLayout;
import dev.jstech.core.text.LongText;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The data the mod's items carry: what a server stores and is built from, what a disk holds and boots, what a medium
 * carries, and the names a player gives them.
 *
 * <p>Every one is saved with the version of its layout beside its value ({@link SaveLayout#codec}), so a later change
 * to what one holds can bring an item saved before it up to date; a value saved before components had versions is
 * read as version 0, as it was written. What travels to the players is the value alone.
 */
public final class ComputingComponents {

    /* The longest a Seismic Map's text gets: the largest square's cells, its title and its kinds. */
    private static final int SEISMIC_MAP_CHARS = 256 * 256 + 4096;
    /* The longest model file a card or a mask set carries: its header, its numbers and what it knows. */
    private static final int CAST_MODEL_CHARS = 8192;

    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(JsComputers.MODID);

    /*
     * A Server item carries its state in its NBT: the items it stores, the hardware it is built from, and its network
     * node identity.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ServerStorageContents>>
            SERVER_STORAGE = saved("server_storage", ServerStorageContents.CODEC, ServerStorageContents.STREAM_CODEC);

    /*
     * A drive's stored items live in the save-wide volume store, not on the item: the item carries the
     * volume's id and a usage summary, so a drive holding thousands of types stays a tiny item.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>>
            DISK_VOLUME = saved("disk_volume", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DiskUsage>>
            DISK_USAGE = saved("disk_usage", DiskUsage.CODEC, DiskUsage.STREAM_CODEC);

    /*
     * What corruption did to a drive, beside its usage summary: what waits for the Defrag, the bad sectors and a death.
     * Absent on a drive nothing happened to.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DiskHealth>>
            DISK_HEALTH = saved("disk_health", DiskHealth.CODEC, DiskHealth.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>>
            SERVER_HARDWARE = saved("server_hardware", ItemContainerContents.CODEC,
                    ItemContainerContents.STREAM_CODEC);

    /*
     * The drives of a server taken out of its rack, in the order of its own bays: they go with it and back into its
     * bays wherever it is mounted again. Absent while it is mounted, and on a server that held none.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>>
            SERVER_DRIVES = saved("server_drives", ItemContainerContents.CODEC, ItemContainerContents.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>>
            SERVER_NODE_UUID = saved("server_node_uuid", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    /*
     * A Sun Ray smart card: its number, which a Sun Ray server keeps a session under, and whose it is, written the
     * first time it goes into a unit.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>>
            SMART_CARD_ID = saved("smart_card_id", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            SMART_CARD_OWNER = saved("smart_card_owner", Codec.STRING, ByteBufCodecs.STRING_UTF8);

    /*
     * A modem's telephone number, which the server gives it the first time it is put in a computer and which it keeps
     * wherever it goes after (computers/docs/design/internet.md).
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            MODEM_NUMBER = saved("modem_number", Codec.STRING, ByteBufCodecs.STRING_UTF8);

    /*
     * A RAID controller card carries its array configuration: the mode it runs and how many member
     * drives the array was formed with (so a missing member reads as degraded rather than smaller).
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            RAID_MODE = saved("raid_mode", Codec.STRING, ByteBufCodecs.STRING_UTF8);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>>
            RAID_MEMBERS = saved("raid_members", Codec.INT, ByteBufCodecs.VAR_INT);

    /* The size of the volume a RAID controller's array was formed with, kept so a degraded array does not resize. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>>
            RAID_VOLUME = saved("raid_volume", Codec.LONG, ByteBufCodecs.VAR_LONG);

    /*
     * Where a rack server's software state (console history, installed programs, settings, its programs) was kept
     * before it moved into the world's save: read once from a server saved so, handed to the save and the component
     * taken off (rack.ServerConsoles). Nothing writes it any more.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>>
            SERVER_CONSOLE = saved("server_console", CompoundTag.CODEC,
                    ByteBufCodecs.fromCodecWithRegistries(CompoundTag.CODEC));

    /*
     * The id a rack server's software state is kept under in the world's save, so the machine still moves between
     * racks with its item without its whole session going into the chunk and to every player who opens the rack.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>>
            SERVER_CONSOLE_ID = saved("server_console_id", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    // The drive a rack server's firmware was last told to boot from, -1 for none: what the rack's screen shows.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>>
            SERVER_BOOT_DISK = saved("server_boot_disk", Codec.INT, ByteBufCodecs.VAR_INT);

    /*
     * The software a disk carries: installed programs and their versions, the desktop preferences, and
     * the shell history. It rides on the DISK, not on the computer, because that is what it is: moving
     * a system disk to another machine takes its programs along, and a fresh disk boots clean. Keeping
     * this on the block entity meant a newly installed system still believed the old one's programs
     * were present. It travels to the players as the server console does.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>>
            DISK_CONSOLE = saved("disk_console", CompoundTag.CODEC,
                    ByteBufCodecs.fromCodecWithRegistries(CompoundTag.CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            COMPUTER_NAME = saved("computer_name", Codec.STRING, ByteBufCodecs.STRING_UTF8);

    /*
     * The system's own files a player deleted from the disk, by their paths as SystemTree compares them: the system's
     * files are generated from the system installed, so deleting one is written down here, and the disk goes without
     * it until the system is installed again.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<String>>>
            REMOVED_FILES = saved("removed_files", Codec.STRING.listOf(),
                    ByteBufCodecs.stringUtf8(FsPaths.MAX_PATH_LENGTH).apply(ByteBufCodecs.list(RemovedFiles.MOST)));

    /*
     * How much of a (non-Server) computer disk's storage is public, as a per-mille 0..1000. The
     * component rides on the disk ItemStack so the split travels with the disk when it is pulled
     * and reinserted. An absent component reads as fully private (see DriveVolumes.publicPermille).
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>>
            DISK_PUBLIC_PERMILLE = saved("disk_public_permille", Codec.intRange(0, 1000), ByteBufCodecs.VAR_INT);

    /*
     * The media: components that together describe the content of a MediaItem. A medium carries exactly one kind
     * and the matching content component for that kind.
     */

    // Installer payload (OS_INSTALL / PROGRAM_INSTALL): the OS or program id.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>>
            MEDIA_PAYLOAD = saved("media_payload", RenamedPrograms.CODEC, ResourceLocation.STREAM_CODEC);

    // Which disk of a system that comes on several this one is, counting from one; absent on the first or only one.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>>
            MEDIA_PART = saved("media_part", Codec.intRange(1, 16), ByteBufCodecs.VAR_INT);

    // The disc of a system that starts at a prompt and is installed by hand, of one that has a guided installer too.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>>
            MEDIA_BY_HAND = saved("media_by_hand", Codec.unit(Unit.INSTANCE), StreamCodec.unit(Unit.INSTANCE));

    // An installer found in an abandoned building, as its chest held it; a copy of it is not one.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>>
            MEDIA_FOUND = saved("media_found", Codec.unit(Unit.INSTANCE), StreamCodec.unit(Unit.INSTANCE));

    /*
     * Which of the three content kinds this medium carries. Absent component → OS_INSTALL (safe
     * default that keeps legacy blank media behaving as installer media).
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MediaKind>>
            MEDIA_KIND = saved("media_kind", StableCodecs.byName(MediaKind.class),
                    StableCodecs.byId(MediaKind.class, MediaKind.OS_INSTALL));

    // Data contents (DATA kind): a portable item/fluid storage snapshot.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ServerStorageContents>>
            MEDIA_DATA = saved("media_data", ServerStorageContents.CODEC, ServerStorageContents.STREAM_CODEC);

    // Capacity of a DATA medium in item-equivalents. Absent → MediaItem.DEFAULT_CAPACITY.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>>
            MEDIA_CAPACITY = saved("media_capacity", Codec.INT, ByteBufCodecs.VAR_INT);

    /*
     * Disk filesystem components: files and the installed OS live on the disk's stack so
     * they travel with the disk when it is inserted or removed.
     */

    /*
     * Where a disk's files were kept before they moved into the world's save: read once from a disk saved so, its files
     * handed to the save and the component taken off (os.fs.DiskFiles). Nothing writes it any more.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FilesystemContents>>
            FILESYSTEM = saved("filesystem", FilesystemContents.CODEC, FilesystemContents.STREAM_CODEC);

    /*
     * The id a disk's files are kept under in the world's save. The files never ride on the item: thousands of them
     * went into the chunk and to every player who opened the machine, past what one packet carries.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>>
            FILES_ID = saved("files_id", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    /*
     * The folders of the system on this volume that are on partitions of their own (MountedFolders), each with the
     * partition's number on the same disk.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Map<String, Integer>>>
            MOUNTED_FOLDERS = saved("mounted_folders", Codec.unboundedMap(Codec.STRING, Codec.INT),
                    ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT));

    // What the disk's tooltip shows of its files: how many, the first names, how many of each kind.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FilesSummary>>
            FILES_SUMMARY = saved("files_summary", FilesSummary.CODEC, FilesSummary.STREAM_CODEC);

    /*
     * The systems a disk carries and which of them it boots, with what each of them remembers about having been
     * met. Present only on bootable disks; absent on plain data disks. It used to be one system written straight
     * onto the disk, so installing a second wrote over the first, and one mark for the disk rather than one per
     * system, which would have had a second system arrive already met.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DiskSystems>>
            DISK_SYSTEMS = saved("disk_systems", DiskSystems.CODEC, DiskSystems.STREAM_CODEC);

    /*
     * A disk its system had in use when its machine went dark suddenly, as a real file system's dirty bit: the next
     * system to come up from it checks it first. It rides on the disk, so a disk moved to another machine is checked
     * there. Absent on a disk shut down cleanly.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>>
            DISK_UNCLEAN = saved("disk_unclean", Codec.BOOL, ByteBufCodecs.BOOL);

    /*
     * The partition table written on a disk (computers/docs/design/storage-devices.md): the partitions, what each but
     * the open one holds, and which is open. Absent on a disk nothing has partitioned, which reads as one partition
     * over all of it.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PartitionTable>>
            PARTITION_TABLE = saved("partition_table", PartitionTable.CODEC, PartitionTable.STREAM_CODEC);

    /* The mark of a partition's view: which partition of its disk it is, its size and its file system. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PartitionView>>
            PARTITION_VIEW = saved("partition_view", PartitionView.CODEC, PartitionView.STREAM_CODEC);

    /* A partition's place in a ZFS mirror: its pool, and whether the pool is read from it or repaired by it. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ZfsMember>>
            ZFS_MEMBER = saved("zfs_member", ZfsMember.CODEC, ZfsMember.STREAM_CODEC);

    /*
     * A user-chosen label for a disk or media volume, shown in This PC and the explorer drive tree and
     * editable there. Rides on the ItemStack so it travels with the disk/medium. Absent → the volume's
     * default name (e.g. "Local Disk" for a system disk, "Removable Drive" for a medium).
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            VOLUME_LABEL = saved("volume_label", Codec.STRING, ByteBufCodecs.STRING_UTF8);

    /* What a Printed Paper carries: the document a printer printed, read page by page as it came out. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PrintedDocument>>
            PRINTED_DOCUMENT = saved("printed_document", PrintedDocuments.CODEC, PrintedDocuments.STREAM_CODEC);

    /*
     * What a Seismic Map carries: its title, its square and band, and the ore of each cell, as written. The map of the
     * largest square is longer than a string of a save may be, so it is kept as text of any length.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            SEISMIC_MAP = saved("seismic_map", LongText.CODEC, ByteBufCodecs.stringUtf8(SEISMIC_MAP_CHARS));

    /*
     * What a Vaultis Coldkey keeps: its Teracoin address and key, made the first time a computer sees it. The key
     * stays on the server: whoever sees the item would read it otherwise.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ColdkeyData>>
            COLDKEY = saved("coldkey", ColdkeyData.CODEC, ItemSecrets.COLDKEY);

    /*
     * The model a Tallas HX1 has cast into its silicon, or a mask set carries to cast, as its file reads: the card
     * serves only that model and never changes it (computers/docs/design/ai.md).
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            CAST_MODEL = saved("cast_model", Codec.STRING, ByteBufCodecs.stringUtf8(CAST_MODEL_CHARS));

    /*
     * The model a medium found in the world carries, as its file reads, beside the file itself on the medium: what its
     * tooltip says it holds, read where the files are not.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            CARRIED_MODEL = saved("carried_model", Codec.STRING, ByteBufCodecs.stringUtf8(CAST_MODEL_CHARS));

    /*
     * The bench recipes a Crafting Card's own ROM keeps: they travel with the card, so a card moved to another
     * Crafting Computer brings its recipes with it. Its era says how many there may be.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<CraftingPattern>>>
            RECIPE_ROM = saved("recipe_rom", CraftingPattern.CODEC.listOf(),
                    CraftingPattern.STREAM_CODEC.apply(ByteBufCodecs.list(CraftingEras.MAX_ROM_PER_CARD)));

    /*
     * What a Crafting Interface taken off its cable was: its patterns, its name and how it was set, as its own save
     * writes them, so a pattern of a mod that is gone never costs the item. Absent on a new one.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>>
            INTERFACE_SETUP = saved("interface_setup", CompoundTag.CODEC,
                    ByteBufCodecs.fromCodecWithRegistries(CompoundTag.CODEC));

    /*
     * How worn a power supply is, its own life and each unit's wear: it rides on the supply, so the wear goes with it
     * from machine to machine. Absent on a supply never turned on.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PsuCondition>>
            PSU_CONDITION = saved("psu_condition", PsuConditions.CODEC, PsuConditions.STREAM_CODEC);

    /*
     * A motherboard that came out of the chain blank, with no firmware until a Preinstaller writes it
     * (computers/docs/design/survival.md). Absent on every other board, which carries the firmware of its era.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>>
            NO_FIRMWARE = saved("no_firmware", Codec.unit(Unit.INSTANCE), StreamCodec.unit(Unit.INSTANCE));

    /*
     * The parts inside a one-block computer carried as an item: the assembled computer a Prebuilder makes, or a
     * computer broken with its parts in it. Placed, the computer stands with them; absent on an empty case.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>>
            ASSEMBLED_HARDWARE = saved("assembled_hardware", ItemContainerContents.CODEC,
                    ItemContainerContents.STREAM_CODEC);

    /* An assembled computer a machine made that has never been started: its first start runs its self-test. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>>
            NEVER_STARTED = saved("never_started", Codec.unit(Unit.INSTANCE), StreamCodec.unit(Unit.INSTANCE));

    /*
     * The class a chip's die tested into at the Packaging Line, 1 to 6 for A to F, absent on a plain chip: the model a
     * recipe makes takes its own class of its chip, so no recipe's lot holds another's.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>>
            CHIP_CLASS = saved("chip_class", Codec.intRange(1, ChipClasses.MOST), ByteBufCodecs.VAR_INT);

    /* The liquid nitrogen in a Dewar, in millibuckets; absent on an empty one. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>>
            NITROGEN_HELD = saved("nitrogen_held", Codec.intRange(0, LiquidNitrogen.DEWAR), ByteBufCodecs.VAR_INT);

    /*
     * A portable device's id, which its state on the server is kept by (its apps, its alerts): given the first time
     * it is carried, so every device is its own. Absent on one never carried, as the creative tab shows it.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>>
            PORTABLE_ID = saved("portable_id", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    /*
     * A notebook's identity, the key its machine is kept by on the server, given the first time it is carried or
     * placed. Absent on one never used, as the creative tab shows it.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>>
            NOTEBOOK_ID = saved("notebook_id", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    /*
     * How full a notebook's battery is, in millionths: one battery of an era fits every notebook of it, its watt-hours
     * that notebook's. Absent on one never used: full, as a new battery comes.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>>
            NOTEBOOK_BATTERY_CHARGE = saved("notebook_battery_charge", Codec.INT, ByteBufCodecs.VAR_INT);

    /* How many full charges a notebook's battery has been through, in thousandths: what wears it. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>>
            NOTEBOOK_BATTERY_CYCLES = saved("notebook_battery_cycles", Codec.INT, ByteBufCodecs.VAR_INT);

    /* What a portable's battery holds, in millijoules: its bar under its icon. Absent on one never carried: full. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>>
            PORTABLE_BATTERY = saved("portable_battery", Codec.INT, ByteBufCodecs.VAR_INT);

    /*
     * The game time a portable was last switched on, which its start is played from wherever it shows: in the hand,
     * held up. Absent while it is off, its battery flat or in its dock.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>>
            PORTABLE_ON_SINCE = saved("portable_on_since", Codec.LONG, ByteBufCodecs.VAR_LONG);

    /* The link a portable is on, while an access point reaches it: for its tooltip and its system. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PortableLink>>
            PORTABLE_LINK = saved("portable_link", PortableLink.CODEC, PortableLink.STREAM_CODEC);

    /*
     * What a portable's screen shows (its page and app last open, its lock, when it was closed, its auto-lock time):
     * kept by the server and drawn alike on its glass wherever it is seen. Absent on one never held up: locked.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PortableShown>>
            PORTABLE_SHOWN = saved("portable_shown", PortableShown.CODEC, PortableShown.STREAM_CODEC);

    /*
     * The Wi-Fi networks a device was joined to by its player, which it joins again by itself in reach: it rides on
     * the device, so it remembers them whoever carries it. Their passwords stay on the server.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<KnownWifi>>>
            KNOWN_WIFI = saved("known_wifi", KnownWifi.CODEC.listOf(),
                    ItemSecrets.KNOWN_WIFI.apply(ByteBufCodecs.list(KnownWifi.MOST)));

    /* The machine a pair of augmented reality glasses leads its wearer to; absent while it leads to none. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlassesMark>>
            GLASSES_MARK = saved("glasses_mark", GlassesMark.CODEC, GlassesMark.STREAM_CODEC);

    /*
     * What a tape holds: its label, where each backup on it lies and where its head stopped. The backups themselves are
     * kept by the save, so a tape stays a small item however much it keeps.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TapeContents>>
            TAPE_CONTENTS = saved("tape_contents", TapeContents.CODEC, TapeContents.STREAM_CODEC);

    /*
     * The repository a tape found in the world holds complete (computers/docs/design/internet.md), by its id: a
     * datacenter kept its mirror on tape, and a tape library restores it onto a Mirror Server at once.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            MIRROR_TAPE = saved("mirror_tape", Codec.STRING, ByteBufCodecs.STRING_UTF8);

    private ComputingComponents() {
    }

    public static void register(final IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }

    /*
     * Declares the component {@code id}: saved by {@code codec} with the version of its own layout, named for the
     * component, and sent to the players by {@code stream}.
     */
    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> saved(
            final String id, final Codec<T> codec, final StreamCodec<? super RegistryFriendlyByteBuf, T> stream) {
        final SaveLayout layout = SaveLayout.of(JsComputers.MODID + ":" + id);
        return COMPONENTS.registerComponentType(id, builder -> builder.persistent(layout.codec(codec))
                .networkSynchronized(stream));
    }
}
