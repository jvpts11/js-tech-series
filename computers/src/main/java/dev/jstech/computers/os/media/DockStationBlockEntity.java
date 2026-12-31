/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import com.mojang.serialization.Codec;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.PartFitting;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.machine.DriveTable;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.printer.Printers;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.persistence.IIdentified;
import dev.jstech.core.util.Loaded;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Dock Station: a reader on the desk that takes a disk of its era or an older one besides the flash drive in its
 * port. Its three trays take the disks by size, a hard disk in the 3.5" bay (the IDE disks of old and the Keep), a
 * SATA disk in the 2.5" bay (the Link and the Swift), an NVMe in the M.2 tray (the Bolt); the stick goes in the USB
 * port, which is the reader's own slot, so a system installs from it as it did. The computer it is linked to sees each
 * docked disk as an external drive, to open and copy to.
 *
 * <p>The players who see it are sent the disks in its trays, the letter each has on the computer and which is being
 * read, which its front and its window show; the window takes the disks in and out too.
 */
public class DockStationBlockEntity extends MediaReaderBlockEntity {

    /* A tray takes one disk, of the size it is cut for and of the dock's era or an older one. */
    private final FieldItemHandler bays = fields().items("Bays", BAYS).save().toClient().dropsWhenBroken()
            .slotLimit(1).accepts((bay, stack) -> bayOf(stack) == bay && ofItsEra(stack)).onChange(this::bayMoved)
            .onLoad(this::settleBays);
    /** The letter of each tray's disk and the stick on the linked computer, a space for none, kept a second old. */
    private final ValueField<String> letters = fields().value("Letters", Codec.STRING, "    ").toClient();
    /** What the computer it is docked to is called, empty while it is docked to none. */
    private final ValueField<String> host = fields().value("Host", Codec.STRING, "").toClient();
    /** Whether that computer is on, which is when it has any of the dock's disks mounted. */
    private final BoolField hostUp = fields().flag("HostUp", false).toClient();
    /** The trays whose disk the computer read or wrote a moment ago, a bit each, which their lamps show. */
    private final ValueField<Integer> working = fields().value("Working", Codec.INT, 0).toClient();
    /** What each tray held a moment ago, so a change is heard as a disk going in or coming out. */
    private final ItemStack[] held = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
    /** When each tray's lamp stops blinking, on the server. */
    private final long[] workedUntil = new long[BAYS];
    /** When this game saw each tray's disk put in, for it to be drawn coming down into its slot. */
    private final long[] putInAt = {LONG_AGO, LONG_AGO, LONG_AGO};
    /** Whether what the trays hold was told once: what they come with was not just put in. */
    private boolean settled;
    /** Whether the block is being broken, when its disks leave without the sound of a tray. */
    private boolean breaking;

    /** The trays, in the order they stand on the front, top to bottom. */
    public static final int BAY_HDD = 0;
    public static final int BAY_SSD = 1;
    public static final int BAY_NVME = 2;
    public static final int BAYS = 3;
    /** Where the stick's letter is kept, after the trays'. */
    public static final int USB = 3;
    /** How often the letters are read again off the linked computer. */
    private static final int LETTER_TICKS = 20;
    /** How long a tray's lamp blinks after its disk is read or written, and how often that is looked at again. */
    private static final int WORKING_TICKS = 24;
    private static final int WORKING_LOOK = 4;
    private static final long LONG_AGO = Long.MIN_VALUE / 2;

    public DockStationBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.DOCK_STATION_BE.get(), pos, state);
        fields().whenBroken((level, at) -> breaking = true);
    }

    public static void dockTick(final Level level, final BlockPos pos, final BlockState state,
                                final DockStationBlockEntity dock) {
        serverTick(level, pos, state, dock);
        if (level instanceof ServerLevel server && server.getGameTime() % LETTER_TICKS == 0) {
            dock.readLetters(server);
        }
        if (dock.working.get() != 0 && level.getGameTime() % WORKING_LOOK == 0) {
            dock.settleLamps(level.getGameTime());
        }
    }

    /** What it holds with an identity: the stick in its port, and the disks in its trays after it. */
    @Override
    public Map<Integer, IIdentified> identified() {
        final Map<Integer, IIdentified> out = super.identified();
        MachineIdentities.disks(out, List.of(disk(BAY_HDD), disk(BAY_SSD), disk(BAY_NVME)), 1, this::diskChanged);
        return out;
    }

    /** The tray a disk goes in by its size, or -1 for what is not a disk. */
    public static int bayOf(final ItemStack stack) {
        if (!(HardwareRegistry.disk(stack) instanceof DiskSpec disk)) {
            return -1;
        }
        return bayOf(disk.tier());
    }

    /**
     * Whether {@code stack} is a disk of the dock's era, the Standard, or of an older one: a tray takes no disk newer
     * than the dock itself, as a machine takes none newer than itself (computers/docs/design/eras.md).
     */
    public static boolean ofItsEra(final ItemStack stack) {
        return HardwareRegistry.disk(stack) instanceof DiskSpec disk
                && PartFitting.diskFits(disk, MediaDriveType.DOCK_STATION.era());
    }

    /** The tray a size of disk goes in. */
    public static int bayOf(final StorageTier tier) {
        return switch (tier) {
            case HDD -> BAY_HDD;
            case SSD -> BAY_SSD;
            case NVME -> BAY_NVME;
        };
    }

    public ItemStackHandler bays() {
        return bays;
    }

    /** The disk in a tray, empty when it holds none. */
    public ItemStack disk(final int bay) {
        return bay >= 0 && bay < BAYS ? bays.getStackInSlot(bay) : ItemStack.EMPTY;
    }

    /** Puts a disk in its tray; what is left over, the disk itself when its tray is taken or it is no disk. */
    public ItemStack insertDisk(final ItemStack stack) {
        final int bay = bayOf(stack);
        return bay < 0 ? stack : bays.insertItem(bay, stack, false);
    }

    /** Takes the disk out of a tray, or nothing when it is empty. */
    public ItemStack ejectDisk(final int bay) {
        if (bay < 0 || bay >= BAYS) {
            return ItemStack.EMPTY;
        }
        final ItemStack out = bays.getStackInSlot(bay);
        bays.setStackInSlot(bay, ItemStack.EMPTY);
        return out;
    }

    /** The letter the linked computer gives a tray's disk, or the stick's at {@link #USB}; a space for none. */
    public char letter(final int slot) {
        final String now = letters.get();
        return slot >= 0 && slot < now.length() ? now.charAt(slot) : ' ';
    }

    /** The places that hold something, a bit each: the trays as they are numbered, and the port at {@link #USB}. */
    public int heldPlaces() {
        int out = mediaSlot().getStackInSlot(0).isEmpty() ? 0 : 1 << USB;
        for (int bay = 0; bay < BAYS; bay++) {
            out |= disk(bay).isEmpty() ? 0 : 1 << bay;
        }
        return out;
    }

    /** Whether the computer read or wrote a tray's disk a moment ago, which its lamp shows by blinking. */
    public boolean busy(final int bay) {
        return (working.get() >> bay & 1) != 0;
    }

    /** The computer read or wrote a tray's disk just now. */
    public void diskWorked(final int bay) {
        if (level == null || bay < 0 || bay >= BAYS || disk(bay).isEmpty()) {
            return;
        }
        workedUntil[bay] = level.getGameTime() + WORKING_TICKS;
        working.set(working.get() | 1 << bay);
    }

    /** How long ago, in ticks, this game saw a tray's disk put in; a very long while for one that came with it. */
    public float sincePutIn(final int bay, final float partialTick) {
        return level == null ? Float.MAX_VALUE : level.getGameTime() - putInAt[bay] + partialTick;
    }

    /** What the computer the dock is docked to is called, empty for none. */
    public String hostName() {
        return host.get();
    }

    /** Whether that computer is on. */
    public boolean hostUp() {
        return hostUp.get();
    }

    /** Saves and shows a disk whose files were just changed in place, as the drives' are. */
    public void diskChanged() {
        setChanged();
        fields().syncToClients();
    }

    /*
     * A disk going into a tray or coming out sounds like a sled sliding in or out of a server rack, and the linked
     * computer's system hears a device come or go, as it hears the stick.
     */
    private void bayMoved(final int bay) {
        identitiesChanged();
        final ItemStack now = bays.getStackInSlot(bay);
        final boolean in = held[bay].isEmpty() && !now.isEmpty();
        final boolean out = !held[bay].isEmpty() && now.isEmpty();
        held[bay] = now.copy();
        if (breaking || !(level instanceof ServerLevel server) || !(in || out)) {
            return;
        }
        Audio.at(server, worldPosition, in ? ComputingSounds.RACK_SLIDE_IN : ComputingSounds.RACK_SLIDE_OUT);
        final BlockPos owner = ownerPos();
        if (owner != null && Loaded.blockEntity(server, owner) instanceof IOsHost machine && machine.isRunning()
                && machine.bootedDesktopId() != null && !machine.isDisabled(worldPosition.asLong())) {
            machine.systemSound(server, in ? SystemSound.DEVICE_CONNECT : SystemSound.DEVICE_DISCONNECT);
        }
    }

    /*
     * What the trays hold as they come back from a save or a packet, which is not a disk going in, though a player
     * who had the dock in sight sees one that was not there come down into its slot.
     */
    private void settleBays() {
        for (int bay = 0; bay < BAYS; bay++) {
            final ItemStack now = bays.getStackInSlot(bay);
            if (settled && level != null && level.isClientSide() && held[bay].isEmpty() && !now.isEmpty()) {
                putInAt[bay] = level.getGameTime();
            }
            held[bay] = now.copy();
        }
        settled = true;
    }

    /* Puts out the lamps of the disks that were let be for a while. */
    private void settleLamps(final long now) {
        int still = 0;
        for (int bay = 0; bay < BAYS; bay++) {
            still |= now < workedUntil[bay] && !disk(bay).isEmpty() ? 1 << bay : 0;
        }
        working.set(still);
    }

    /* Each docked disk's letter and the stick's, as the linked computer letters its drives. */
    private void readLetters(final ServerLevel server) {
        final char[] found = {' ', ' ', ' ', ' '};
        final BlockPos owner = ownerPos();
        final BlockEntity computer = owner == null ? null : Loaded.blockEntity(server, owner);
        host.set(computer instanceof IOsHost machine ? calledOf(machine) : "");
        final boolean up = computer instanceof IOsHost machine && machine.isRunning();
        hostUp.set(up);
        // A computer that is off has nothing mounted: its letters come back with it.
        if (up && computer instanceof IOsHost machine && !machine.isDisabled(worldPosition.asLong())) {
            for (final DriveTable.Drive drive : DriveTable.of(computer, server).all()) {
                for (int bay = 0; bay < BAYS; bay++) {
                    if (!disk(bay).isEmpty() && drive.disk() == disk(bay)) {
                        found[bay] = drive.drive();
                    }
                }
                if (!mediaSlot().getStackInSlot(0).isEmpty() && drive.disk() == mediaSlot().getStackInSlot(0)) {
                    found[USB] = drive.drive();
                }
            }
        }
        letters.set(new String(found));
    }

    /* What the computer is called: the name a player gave it, else its host name. */
    private static String calledOf(final IOsHost machine) {
        final String given = machine.customName();
        return given == null || given.isBlank() ? Printers.machineName(machine) : given;
    }
}
