/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: an answer given to the installer, or a page turned in it.
 *
 * <p>The screen never decides anything by itself. It says what the player did and the machine works out what
 * that means, which is why closing the monitor halfway through changes nothing: the answers were the machine's
 * as soon as they were given.
 *
 * @param action what the player did, one of the constants here
 * @param value  the disk, the desktop or the page the action is about, where it is about one
 * @param text   the name typed, the file system chosen or the size typed, where the action is about one
 * @param amount the partition, the place on the disk or the size the action is about, where it is about one
 */
public record InstallerActionPayload(IHostAddress hostPos, IHostAddress monitorPos, int action, int value,
                                     String text, long amount) implements CustomPacketPayload {

    /** On to the next page, once the one it is on has what it needs. */
    public static final int ACTION_NEXT = 1;

    /** Back a page, which is only possible while nothing has been written. */
    public static final int ACTION_BACK = 2;

    /** The disk the system goes on. */
    public static final int ACTION_SELECT_DISK = 3;

    /** The name the computer takes. */
    public static final int ACTION_NAME = 4;

    /** The desktop that comes with the system, or none for the terminal alone. */
    public static final int ACTION_DESKTOP = 5;

    /** Erase a disk, already confirmed on the screen; it happens when the work starts, not before. */
    public static final int ACTION_ERASE = 6;

    /** Straight to a page, which is how the installer that lists its questions reaches one. */
    public static final int ACTION_GO_TO = 7;

    /** Leave the installer with nothing written, which only the pages before the work allow. */
    public static final int ACTION_QUIT = 8;

    /** Restart into what was just installed. */
    public static final int ACTION_REBOOT = 9;

    /** Leaves a disk that was offered for erasing exactly as it was, the choice bsdinstall's settings page draws. */
    public static final int ACTION_CANCEL_ERASE = 10;

    /** Ticks or unticks bsdinstall's one optional component: the value is {@code 1} for on, {@code 0} for off. */
    public static final int ACTION_PORTS = 11;

    /** Chooses whether the Mirror that answered is used: {@code 1} to use it, {@code 0} for none. */
    public static final int ACTION_MIRROR = 12;

    /** Ticks or unticks the {@code cron} service on the services page: {@code 1} for on, {@code 0} for off. */
    public static final int ACTION_CRON = 13;

    /** Ticks or unticks the {@code sshd} service on the services page: {@code 1} for on, {@code 0} for off. */
    public static final int ACTION_SSHD = 14;

    /** Gives OpenBSD's own answers, the value carrying them as the installer's option bits. */
    public static final int ACTION_OPTIONS = 15;

    /** The last page's other way out: halt, which leaves the machine switched off rather than restarting it. */
    public static final int ACTION_HALT = 16;

    /** Linux Mint's Continue Testing: back to the live desktop, the system written and waiting for a restart. */
    public static final int ACTION_CONTINUE_TESTING = 17;

    /** The partition or free space the system goes on: the value is the disk, the amount where it starts. */
    public static final int ACTION_PLACE = 18;

    /** The file system the system's partition is formatted with, as the text; {@code keep} leaves it as it is. */
    public static final int ACTION_FORMAT_AS = 19;

    /** Beside the system on the chosen disk, whose partition is left at the amount, in megabytes. */
    public static final int ACTION_SHRINK = 20;

    /** The disk in the value's slot as the second of a ZFS mirror, or none for {@link InstallerFlow#NO_DISK}. */
    public static final int ACTION_MIRROR_DISK = 21;

    /** Deletes the partition numbered by the amount on the value's disk, already confirmed on the screen. */
    public static final int ACTION_DELETE_PARTITION = 22;

    /**
     * Makes a partition in the free space starting at the amount on the value's disk, as many megabytes as the text
     * says, or all of that space when it says none. A file system after the size ({@code 8192 swap}, {@code 512
     * fat32@efi}) is the one the player chose, as a partitioner of one's own takes it, with no system partition put
     * in first; with none it is the installer's own.
     */
    public static final int ACTION_NEW_PARTITION = 23;

    /**
     * Formats the partition numbered by the amount on the value's disk, already confirmed on the screen: with the file
     * system the text names when it names one, else the installer's own.
     */
    public static final int ACTION_FORMAT_PARTITION = 24;

    /** Grows the partition numbered by the amount on the value's disk into the free space right after it. */
    public static final int ACTION_EXTEND_PARTITION = 25;

    /** Reads the machine's disks again, as Setup's Refresh does, so a disk put in since shows. */
    public static final int ACTION_REFRESH_DISKS = 26;

    /** ChromoOS Flex's Try it first: the system run from its medium, with nothing written to any disk. */
    public static final int ACTION_TRY_FIRST = 27;

    /**
     * Puts the folder of the system the text names on the partition starting at the amount, on the disk the system goes
     * on; with no name, puts every folder back where the system is.
     */
    public static final int ACTION_MOUNT = 28;

    public static final CustomPacketPayload.Type<InstallerActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "installer_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, InstallerActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, InstallerActionPayload::hostPos,
                    IHostAddress.STREAM_CODEC, InstallerActionPayload::monitorPos,
                    ByteBufCodecs.VAR_INT, InstallerActionPayload::action,
                    ByteBufCodecs.VAR_INT, InstallerActionPayload::value,
                    ByteBufCodecs.stringUtf8(InstallerFlow.MOST_NAME_LETTERS), InstallerActionPayload::text,
                    ByteBufCodecs.VAR_LONG, InstallerActionPayload::amount,
                    InstallerActionPayload::new);

    /** An action about nothing in particular: a page turned, or the installer left. */
    public static InstallerActionPayload of(final IHostAddress hostPos, final IHostAddress monitorPos,
            final int action) {
        return new InstallerActionPayload(hostPos, monitorPos, action, 0, "", 0L);
    }

    /** An action about a disk, a desktop or a page. */
    public static InstallerActionPayload of(final IHostAddress hostPos, final IHostAddress monitorPos, final int action,
                                            final int value) {
        return new InstallerActionPayload(hostPos, monitorPos, action, value, "", 0L);
    }

    /** An action about a partition, a place or a size on a disk. */
    public static InstallerActionPayload of(final IHostAddress hostPos, final IHostAddress monitorPos, final int action,
                                            final int value, final long amount) {
        return new InstallerActionPayload(hostPos, monitorPos, action, value, "", amount);
    }

    /** A new partition of {@code sizeMb} in the free space starting at {@code startMb} on the disk in that slot. */
    public static InstallerActionPayload newPartition(final IHostAddress hostPos, final IHostAddress monitorPos,
            final int slot,
                                                      final long startMb, final long sizeMb) {
        return new InstallerActionPayload(hostPos, monitorPos, ACTION_NEW_PARTITION, slot, Long.toString(sizeMb),
                startMb);
    }

    /** The size a new partition was given, in megabytes; 0 for all the free space, or for a size that is no number. */
    public long sizeMb() {
        try {
            return Math.max(0L, Long.parseLong(this.text.strip().split(" ")[0]));
        } catch (final NumberFormatException none) {
            return 0L;
        }
    }

    /**
     * The file system a new or formatted partition is given, as the text names it after any size ({@code swap},
     * {@code fat32@efi}); empty for the installer's own.
     */
    public String chosenFileSystem() {
        final String[] words = this.text.strip().split(" ");
        final String last = words[words.length - 1];
        return last.isEmpty() || Character.isDigit(last.charAt(0)) ? "" : last;
    }

    /** A partition to be made, of that size or all the space for 0, with the file system the player chose. */
    public static InstallerActionPayload newPartition(final IHostAddress hostPos, final IHostAddress monitorPos,
                                                      final int slot, final long startMb, final long sizeMb,
                                                      final String fileSystem) {
        return new InstallerActionPayload(hostPos, monitorPos, ACTION_NEW_PARTITION, slot,
                TextBounds.clip(sizeMb + " " + fileSystem, InstallerFlow.MOST_NAME_LETTERS), startMb);
    }

    /** A partition to be formatted with the file system the player chose. */
    public static InstallerActionPayload formatPartition(final IHostAddress hostPos, final IHostAddress monitorPos,
                                                         final int slot, final int number, final String fileSystem) {
        return new InstallerActionPayload(hostPos, monitorPos, ACTION_FORMAT_PARTITION, slot,
                TextBounds.clip(fileSystem, InstallerFlow.MOST_NAME_LETTERS), number);
    }

    /** The file system the system's partition is formatted with, or {@code keep}. */
    public static InstallerActionPayload formattedAs(final IHostAddress hostPos, final IHostAddress monitorPos,
                                                     final String fileSystem) {
        return new InstallerActionPayload(hostPos, monitorPos, ACTION_FORMAT_AS, 0,
                TextBounds.clip(fileSystem, InstallerFlow.MOST_NAME_LETTERS), 0L);
    }

    /** A folder of the system on the partition starting at {@code startMb}; an empty one for none on their own. */
    public static InstallerActionPayload mounted(final IHostAddress hostPos, final IHostAddress monitorPos,
                                                 final String folder, final long startMb) {
        return new InstallerActionPayload(hostPos, monitorPos, ACTION_MOUNT, 0,
                TextBounds.clip(folder, InstallerFlow.MOST_NAME_LETTERS), startMb);
    }

    /** The name typed for the computer, trimmed to what a name may be before it is ever sent. */
    public static InstallerActionPayload named(final IHostAddress hostPos, final IHostAddress monitorPos,
                                               final String name) {
        final String trimmed = name == null ? "" : name.strip();
        return new InstallerActionPayload(hostPos, monitorPos, ACTION_NAME, 0,
                TextBounds.clip(trimmed, InstallerFlow.MOST_NAME_LETTERS), 0L);
    }

    @Override
    public CustomPacketPayload.Type<InstallerActionPayload> type() {
        return TYPE;
    }
}
