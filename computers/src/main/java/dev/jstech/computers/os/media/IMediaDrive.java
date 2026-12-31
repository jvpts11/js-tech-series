/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.CaseFront;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.storage.ServerStorageContents;
import dev.jstech.core.text.Text;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * One drive a machine reads removable media in, as {@link MachineMedia} finds them: a reader on a cable, a disk in a
 * Dock Station's tray, or a drive or a port on the computer's own front. Whatever asks for a machine's media sees
 * every kind of drive the same way: where it is, what it holds, how a change to that is kept and how it gives its
 * medium back.
 */
public sealed interface IMediaDrive {

    /** Where the drive is, as the explorers and the screens address it. */
    MediaVolume volume();

    /** What the machine reads in it: the medium, or nothing when it holds none or holds it where it cannot be read. */
    ItemStack medium();

    /** The kind of drive. */
    MediaDriveType type();

    /** Keeps a change made in place to what the drive holds, and shows it to the players near it. */
    void commit();

    /** The machine read or wrote what the drive holds just now, for a drive with a lamp of its own to show it. */
    default void worked() {
    }

    /**
     * What the eject of a screen does: an optical drive opens its tray, the disc waiting on it for a hand; any other
     * hands its medium to the player, or drops it by the drive when the player has no room. Answers why nothing
     * moved, a tray that is out already or a disc being read, for the screen to say; null when it did as asked.
     */
    @Nullable
    Text eject(ServerLevel level, ServerPlayer player);

    /** The block the drive is in. */
    default BlockPos pos() {
        return BlockPos.of(volume().readerPos());
    }

    /** The kind of medium it holds, or null when it holds none or what it holds is not a medium. */
    @Nullable
    default MediaKind kind() {
        final ItemStack medium = medium();
        return medium.getItem() instanceof MediaItem ? MediaItem.kind(medium) : null;
    }

    /** The system or program the medium installs, or null when it installs none. */
    @Nullable
    default ResourceLocation payload() {
        final ItemStack medium = medium();
        return medium.getItem() instanceof MediaItem ? MediaItem.payload(medium) : null;
    }

    /** The format of the medium it holds, or null when it holds none or one with no format. */
    @Nullable
    default MediaFormat format() {
        return medium().getItem() instanceof FormattedMediaItem media ? media.format() : null;
    }

    /** What a data medium holds, empty for any other. */
    default ServerStorageContents data() {
        final ItemStack medium = medium();
        return medium.getItem() instanceof MediaItem ? MediaItem.data(medium) : ServerStorageContents.EMPTY;
    }

    /** Whether it holds a medium of that kind that names what it installs. */
    default boolean installs(final MediaKind kind) {
        return kind() == kind && payload() != null;
    }

    /**
     * A reader on a cable: a floppy drive, an optical drive, or a Dock Station's own port.
     *
     * @param reader the reader's block entity
     */
    record Reader(MediaReaderBlockEntity reader) implements IMediaDrive {

        @Override
        public MediaVolume volume() {
            return new MediaVolume(reader.getBlockPos().asLong(), MediaVolume.MEDIUM);
        }

        @Override
        public ItemStack medium() {
            return reader.readableMedium();
        }

        @Override
        public MediaDriveType type() {
            return reader.driveType();
        }

        @Override
        public void commit() {
            reader.setChanged();
            reader.fields().syncToClients();
        }

        @Override
        @Nullable
        public Text eject(final ServerLevel level, final ServerPlayer player) {
            if (reader.driveType().ejectButton() == null) {
                give(level, player, pos(), reader.ejectMedia());
                return null;
            }
            final Text stays = whyItStays(reader.reading(), reader.tray().isOpen());
            if (stays == null) {
                reader.tray().press(level, reader.getBlockPos());
            }
            return stays;
        }
    }

    /**
     * A disk in one of a Dock Station's trays, an external drive of its own.
     *
     * @param dock the dock
     * @param bay  its tray
     */
    record Docked(DockStationBlockEntity dock, int bay) implements IMediaDrive {

        @Override
        public MediaVolume volume() {
            return new MediaVolume(dock.getBlockPos().asLong(), bay);
        }

        @Override
        public ItemStack medium() {
            return dock.disk(bay);
        }

        @Override
        public MediaDriveType type() {
            return MediaDriveType.DOCK_STATION;
        }

        @Override
        public void commit() {
            dock.diskChanged();
        }

        @Override
        public void worked() {
            dock.diskWorked(bay);
        }

        @Override
        @Nullable
        public Text eject(final ServerLevel level, final ServerPlayer player) {
            give(level, player, pos(), dock.ejectDisk(bay));
            return null;
        }
    }

    /**
     * A drive on a computer's own front: an internal optical drive in one of its bays, which reads the disc on its
     * tray with the tray in, or a USB flash drive in one of its ports.
     *
     * @param computer the computer
     * @param slot     the slot on its front: a bay's, then a port's
     */
    record OnFront(AbstractSmallComputerBlockEntity computer, int slot) implements IMediaDrive {

        @Override
        public MediaVolume volume() {
            return computer.front().volume(slot);
        }

        @Override
        public ItemStack medium() {
            final CaseFront front = computer.front();
            return slot < CaseFront.BAYS ? front.readable(slot) : front.stick(slot - CaseFront.BAYS);
        }

        @Override
        public MediaDriveType type() {
            final BayDriveSpec.Kind kind = slot < CaseFront.BAYS ? computer.front().kind(slot) : null;
            return kind != null && kind.reads() != null ? kind.reads() : MediaDriveType.USB_PORT;
        }

        @Override
        public void commit() {
            computer.setChanged();
            computer.fields().syncToClients();
        }

        @Override
        @Nullable
        public Text eject(final ServerLevel level, final ServerPlayer player) {
            final CaseFront front = computer.front();
            final Text stays = slot < CaseFront.BAYS && hasTray(front.kind(slot))
                    ? whyItStays(front.reading(slot), front.tray(slot).isOpen()) : null;
            front.eject(slot, level, player);
            return stays;
        }
    }

    /**
     * A drive on a Mainframe's I/O Module, which its Mainframe reads as its own: an optical drive in one of its bays,
     * reading the disc on its tray with the tray in, or a USB flash drive in one of its ports.
     *
     * @param module the I/O Module
     * @param slot   the slot on its front: a bay's, then a port's
     */
    record OnModule(IoModuleBlockEntity module, int slot) implements IMediaDrive {

        @Override
        public MediaVolume volume() {
            return MediaVolume.front(module.getBlockPos().asLong(), slot);
        }

        @Override
        public ItemStack medium() {
            return slot < IoModuleBlockEntity.BAYS ? module.readable(slot)
                    : module.stick(slot - IoModuleBlockEntity.BAYS);
        }

        @Override
        public MediaDriveType type() {
            final BayDriveSpec.Kind kind = slot < IoModuleBlockEntity.BAYS ? module.kind(slot) : null;
            return kind != null && kind.reads() != null ? kind.reads() : MediaDriveType.USB_PORT;
        }

        @Override
        public void commit() {
            module.setChanged();
            module.fields().syncToClients();
        }

        @Override
        @Nullable
        public Text eject(final ServerLevel level, final ServerPlayer player) {
            final Text stays = slot < IoModuleBlockEntity.BAYS && hasTray(module.kind(slot))
                    ? whyItStays(module.reading(slot), module.tray(slot).isOpen()) : null;
            module.eject(slot, level, player);
            return stays;
        }
    }

    /* Whether a bay's part is an optical drive, which gives its disc back on a tray. */
    private static boolean hasTray(@Nullable final BayDriveSpec.Kind kind) {
        return kind != null && kind.reads() != null;
    }

    /* Why a tray asked out does not move: its disc is being read, or it is out already; null when it comes out. */
    @Nullable
    private static Text whyItStays(final boolean reading, final boolean open) {
        return reading ? MediaReaderBlock.READING_WAIT.text() : open ? MediaReaderBlock.TRAY_OUT.text() : null;
    }

    /** Puts what came out of a drive in the player's inventory, or by the drive when it has no room. */
    private static void give(final ServerLevel level, final ServerPlayer player, final BlockPos at,
                             final ItemStack ejected) {
        if (!ejected.isEmpty() && !player.addItem(ejected)) {
            Containers.dropItemStack(level, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, ejected);
        }
    }
}
