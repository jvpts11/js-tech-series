/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.PeripheralLinks;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.audio.MediaBaySounds;
import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.client.audio.MachineSoundSources;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.install.SetupJob;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.storage.ServerStorageContents;
import dev.jstech.core.audio.IAudible;
import dev.jstech.core.audio.LoopRequest;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.jstechseries.peripheral.IPeripheralEndpoint;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.jstechseries.peripheral.PeripheralLink;
import dev.jstech.core.look.IDescribed;
import dev.jstech.core.persistence.HeldIdentities;
import dev.jstech.core.persistence.IIdentified;
import dev.jstech.core.persistence.IIdentityHolder;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The block entity of a {@link MediaReaderBlock}: one slot holding a {@link MediaItem} of a format the drive reads,
 * whose payload, kind and data a linked computer reads through {@link #insertedPayload()}, {@link #insertedKind()}
 * and {@link #insertedData()}.
 *
 * <p>It is a peripheral on the computing cable: it links to the computer the cables reach, and a computer can find
 * installation media in any drive linked to it. The medium, the link and whether the computer is reading the drive
 * are sent to the players who see it, and the block shows whether it holds a medium.
 *
 * <p>The floppy, CD, DVD and Blu-ray drives are drawn as models of the drives of their day: the medium in the drive
 * is the very item the player put in, the floppy's slot plays its clip as a floppy goes in or comes out, and the lamps
 * say whether a computer is linked and whether it is reading the drive. An optical drive has a {@link DiscTray tray}
 * its eject button opens and closes: a disc is laid on it and lifted off it only while it is out, and a disc on an
 * open tray is not read. The Dock Station is a reader of a kind of its own, its stick port being this slot, with
 * trays for disks besides.
 */
@TextHolder
public class MediaReaderBlockEntity extends SyncedBlockEntity
        implements IPeripheralEndpoint, IAudible, IDescribed, IIdentityHolder {

    /** What the drive sounds like taking a medium in and giving it back. */
    private final MediaBaySounds baySounds = new MediaBaySounds();
    /** On the client, the medium drawn in the drive, kept a moment after it is taken so its way out is seen. */
    private final MediaBay bay = new MediaBay();
    private final FieldItemHandler slot = fields().items("MediaSlot", 1).save().toClient().dropsWhenBroken()
            .slotLimit(1).accepts((index, stack) -> acceptsMedia(stack))
            .onChange(index -> mediaMoved()).onLoad(() -> baySounds.settle(mediaStack()));
    private final PeripheralLink link = new PeripheralLink(fields(), PeripheralCableType.COMPUTING,
            PeripheralLinks.COMPUTING);
    /*
     * Whether the linked computer is installing a system or a program from the medium in this drive: the server
     * works it out, and the client hears the drive read and sees its activity lamp blink while it is true.
     */
    private final BoolField reading = fields().flag("Reading", false).toClient();
    /** The tray of an optical drive, which its eject button opens and closes; a floppy drive's never opens. */
    private final DiscTray tray = new DiscTray(fields());
    /** The medium held just before an update from the server was read, on the client. */
    private ItemStack beforeUpdate = ItemStack.EMPTY;
    /** Whether the block is being broken, when the medium leaves without the sound of an eject. */
    private boolean breaking;
    /** Which medium it holds, so a copy of one in another drive becomes a medium of its own before it is read. */
    private final HeldIdentities<MediaReaderBlockEntity> identities = new HeldIdentities<>(this);

    /*
     * What a player looking at the drive reads: the computer it is linked to, or that none reaches it. Its port takes
     * every era's peripheral cable, so a drive is unlinked only for want of a computer at the cable's other end that
     * takes that cable.
     */
    private static final TextKey LINKED_TO = TextKey.of("jsc.media_reader.linked_to", "Linked to %s at %s, %s, %s");
    private static final TextKey NOT_LINKED = TextKey.of("jsc.media_reader.not_linked",
            "Not linked: no computer reaches it on a peripheral cable");

    public MediaReaderBlockEntity(final BlockPos pos, final BlockState state) {
        this(ComputingModule.MEDIA_READER_BE.get(), pos, state);
    }

    /** A reader of a kind of its own, as the Dock Station is, which holds disks besides its stick. */
    protected MediaReaderBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
        fields().mirror(MediaReaderBlock.LOADED, this::hasMedia);
        fields().whenBroken((level, at) -> breaking = true);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final MediaReaderBlockEntity drive) {
        if (level instanceof ServerLevel server) {
            drive.identities.tick(server);
            drive.link.tick(server, pos);
            drive.reading.set(drive.installingFromHere(server));
        }
    }

    /** The drive type of this reader's block, deciding which media formats its slot accepts. */
    public MediaDriveType driveType() {
        return getBlockState().getBlock() instanceof MediaReaderBlock drive
                ? drive.driveType() : MediaDriveType.FLOPPY_DRIVE;
    }

    /**
     * Whether this reader takes the given stack. A {@link FormattedMediaItem} is taken only when this drive reads its
     * {@link MediaFormat}; generic media is taken by any drive.
     */
    public boolean acceptsMedia(final ItemStack stack) {
        if (stack.getItem() instanceof FormattedMediaItem media) {
            return driveType().accepts(media.format());
        }
        return stack.getItem() instanceof MediaItem;
    }

    /** The format of the medium the drive reads, or null when it reads none. */
    @Nullable
    public MediaFormat insertedFormat() {
        return readableMedium().getItem() instanceof FormattedMediaItem media ? media.format() : null;
    }

    @Override
    public PeripheralCableType cableType() {
        return link.cableType();
    }

    @Override
    public Optional<Long> linkedOwner() {
        return link.linkedOwner();
    }

    @Override
    public void onOwnerLinked(final long ownerPos) {
        link.linked(ownerPos);
    }

    @Override
    public void onOwnerUnlinked() {
        link.unlinked();
    }

    /** The linked computer's position, or null while unlinked. */
    @Nullable
    public BlockPos ownerPos() {
        return link.ownerPos();
    }

    @Override
    public void describe(final List<Text> lines, final boolean details) {
        final BlockPos owner = ownerPos();
        if (owner == null || level == null) {
            lines.add(NOT_LINKED.text());
            return;
        }
        lines.add(LINKED_TO.with(GameText.of(level.getBlockState(owner).getBlock().getName()), owner.getX(),
                owner.getY(), owner.getZ()));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide()) {
            MachineSoundSources.track(this);
        }
    }

    /** What it holds with an identity: the medium in it, when something was written to it. */
    @Override
    public Map<Integer, IIdentified> identified() {
        final Map<Integer, IIdentified> out = new TreeMap<>();
        MachineIdentities.disks(out, List.of(mediaStack()), 0, this::written);
        return out;
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        identities.unloading();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        identities.removed();
        if (level != null && level.isClientSide()) {
            MachineSoundSources.untrack(this);
        }
    }

    @Override
    public double audioX() {
        return worldPosition.getX() + 0.5;
    }

    @Override
    public double audioY() {
        return worldPosition.getY() + 0.5;
    }

    @Override
    public double audioZ() {
        return worldPosition.getZ() + 0.5;
    }

    /**
     * A floppy drive's head stepping, or a disc turning, while a system or a program installs from what the drive
     * holds. A USB drive has nothing that moves.
     */
    @Override
    public List<LoopRequest> loops() {
        final MediaFormat format = insertedFormat();
        if (!reading.get() || format == null) {
            return List.of();
        }
        return switch (format) {
            case FLOPPY -> List.of(LoopRequest.of(ComputingSounds.FLOPPY_READ));
            case CD, DVD, BLU_RAY -> List.of(LoopRequest.of(ComputingSounds.OPTICAL_READ));
            case USB -> List.of();
        };
    }

    /** Whether this reader plays a drive's clips as its medium moves: the drives do, the Dock Station has none. */
    public boolean modelled() {
        return driveType() != MediaDriveType.DOCK_STATION;
    }

    /** Whether the linked computer is reading this drive now, which its activity lamp shows by blinking. */
    public boolean reading() {
        return reading.get();
    }

    /** The medium the client draws in the drive, kept a moment after it is taken so its way out is seen. */
    public ItemStack drawnMedium() {
        return bay.drawn(mediaStack(), level);
    }

    /** The OS or program id the medium the drive reads carries, or null when it reads none or it carries none. */
    @Nullable
    public ResourceLocation insertedPayload() {
        final ItemStack stack = readableMedium();
        return stack.isEmpty() ? null : MediaItem.payload(stack);
    }

    /** The kind of the medium the drive reads, or null when it reads none. */
    @Nullable
    public MediaKind insertedKind() {
        final ItemStack stack = readableMedium();
        return stack.isEmpty() ? null : MediaItem.kind(stack);
    }

    /**
     * The storage snapshot of the DATA medium the drive reads, or {@link ServerStorageContents#EMPTY} when it reads
     * none or the medium holds no data.
     */
    public ServerStorageContents insertedData() {
        final ItemStack stack = readableMedium();
        return stack.isEmpty() ? ServerStorageContents.EMPTY : MediaItem.data(stack);
    }

    /**
     * The medium the drive reads: the one in it, or nothing while it lies on an open tray, where a computer sees an
     * empty drive.
     */
    public ItemStack readableMedium() {
        final ItemStack held = mediaStack();
        return tray.reads(held) ? held : ItemStack.EMPTY;
    }

    /** The drive's disc tray, closed for good on a drive with none. */
    public DiscTray tray() {
        return tray;
    }

    /** Whether the drive holds a medium, read or not. */
    public boolean hasMedia() {
        return !mediaStack().isEmpty();
    }

    /**
     * Puts the given medium in the drive.
     *
     * @return what is left over: empty when it went in, the stack unchanged when the drive already holds one
     */
    public ItemStack insertMedia(final ItemStack stack) {
        return slot.insertItem(0, stack, false);
    }

    /** Takes out and returns the medium in the drive, or {@link ItemStack#EMPTY} when it is empty. */
    public ItemStack ejectMedia() {
        final ItemStack held = mediaStack();
        if (held.isEmpty()) {
            return ItemStack.EMPTY;
        }
        slot.setStackInSlot(0, ItemStack.EMPTY);
        return held;
    }

    /** The drive's slot. */
    public ItemStackHandler mediaSlot() {
        return slot;
    }

    /** What it holds changed, or may have: whether it is a copy of a medium elsewhere is settled on its next tick. */
    protected final void identitiesChanged() {
        identities.changed();
    }

    /** Saves and shows what it holds, its components just changed in place. */
    protected final void written() {
        setChanged();
        fields().syncToClients();
    }

    @Override
    protected void beforeClientUpdate() {
        beforeUpdate = mediaStack().copy();
    }

    @Override
    protected void afterClientUpdate() {
        bay.seen(beforeUpdate, mediaStack(), level);
    }

    private ItemStack mediaStack() {
        return slot.getStackInSlot(0);
    }

    /*
     * A medium went in or came out: the drive sounds it, a USB stick is a device coming or going for the linked
     * computer's system, and the slot plays its clip; a disc only lies on the tray. A medium spilled as the drive
     * breaks is silent.
     */
    private void mediaMoved() {
        identitiesChanged();
        if (breaking) {
            baySounds.settle(mediaStack());
            return;
        }
        final MediaBaySounds.Move move = baySounds.changed(level, worldPosition, mediaStack());
        if (move == null || move.format() == null) {
            return;
        }
        if (move.format() == MediaFormat.USB && level instanceof ServerLevel server) {
            deviceMoved(server, move.in());
        }
        final String clip = MediaBay.clip(move.format(), move.in());
        if (modelled() && clip != null) {
            MediaBay.play(this, clip);
        }
    }

    /*
     * Whether the linked computer is installing something from the medium in this very drive: a system, whose job
     * names the drive it reads from, or a program, whose setup is for the one this medium carries. One switched off
     * halfway reads nothing, though its install waits for it: its disc can be taken out.
     */
    private boolean installingFromHere(final ServerLevel level) {
        final BlockPos owner = link.ownerPos();
        if (owner == null || readableMedium().isEmpty()
                || !(Loaded.blockEntity(level, owner) instanceof IOsHost host) || !host.isRunning()) {
            return false;
        }
        final OsInstallJob job = host.installing();
        if (job != null && job.reads(new MediaVolume(worldPosition.asLong(), MediaVolume.MEDIUM))) {
            return true;
        }
        final ComputerConsoleState console = host.console();
        final SetupJob setup = console == null ? null : console.setup();
        final ResourceLocation program = insertedPayload();
        return setup != null && !setup.removing() && program != null && program.toString().equals(setup.programId());
    }

    /*
     * A USB drive plugged in or pulled out is a device coming and going for the system of the computer it is linked
     * to, which says so with its own sound when it is up at its desktop; a drive it disabled it does not hear.
     */
    private void deviceMoved(final ServerLevel server, final boolean in) {
        final BlockPos owner = link.ownerPos();
        if (owner != null && Loaded.blockEntity(server, owner) instanceof IOsHost host && host.isRunning()
                && host.bootedDesktopId() != null && !host.isDisabled(worldPosition.asLong())) {
            host.systemSound(server, in ? SystemSound.DEVICE_CONNECT : SystemSound.DEVICE_DISCONNECT);
        }
    }
}
