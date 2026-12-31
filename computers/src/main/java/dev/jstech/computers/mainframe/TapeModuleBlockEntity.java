/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.backup.BackupArchive;
import dev.jstech.computers.backup.BackupService;
import dev.jstech.computers.backup.ITapeHost;
import dev.jstech.computers.backup.TapeDrive;
import dev.jstech.computers.backup.TapeFormat;
import dev.jstech.computers.backup.TapeWork;
import dev.jstech.computers.backup.TapeWorkNbt;
import dev.jstech.computers.item.TapeItem;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.BlockDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A Mainframe's Tape Library Module (computers/docs/design/computers.md): ten tapes of its era with their accessor and
 * a drive, a Tape Library of its own for the Backup Service of its Mainframe's network, as a rack's 2U library is. Used
 * with a tape, the tape goes in the first free slot; used with an empty hand while sneaking, the last tape comes out,
 * but not one the drive is winding. Docked nowhere, its drive does no work.
 */
@TextHolder
public class TapeModuleBlockEntity extends AbstractMainframeModuleBlockEntity implements ITapeHost {

    private final FieldItemHandler tapes = fields().items("Tapes", MainframeModuleKind.TAPE_LIBRARY.places()).save()
            .toClient().slotLimit(1).accepts((slot, stack) -> takes(stack)).onChange(slot -> setChanged());
    private final TapeDrive drive = new TapeDrive();
    private final ArrayDeque<TapeWork> queue = new ArrayDeque<>();
    /* The queue as its save has it, until the first tick reads it with the world's backups; null once it is read. */
    @Nullable
    private ListTag savedQueue;
    /* Whether its drive is at work, sent to the players for its accessor and its reels to move. */
    private final DerivedInt working = fields().derived("Working", drive::busy).toClient();

    public static final TextKey NOT_ITS_TAPE = TextKey.of("jsc.mainframe_module.tape.not_its_tape",
            "This library takes the tapes of its own era.");
    public static final TextKey AT_THE_DRIVE = TextKey.of("jsc.mainframe_module.tape.at_the_drive",
            "That tape is in the drive: wait until it is done.");
    /* Its slots, all of them a library's tape slots. */
    private static final List<Integer> SLOTS = IntStream.range(0, MainframeModuleKind.TAPE_LIBRARY.places()).boxed()
            .toList();
    /* The most work queued at its drive, as at a rack's library. */
    private static final int MOST_WORK = 8;
    private static final String QUEUE = "TapeWork";

    public TapeModuleBlockEntity(final BlockPos pos, final BlockState state) {
        super(MainframeModules.TAPE_BE.get(), pos, state);
        fields().part(QUEUE, IFieldPart.of(
                (tag, registries) -> tag.put(QUEUE, savedQueue != null ? savedQueue : TapeWorkNbt.save(queue)),
                (tag, registries) -> savedQueue = tag.getList(QUEUE, Tag.TAG_COMPOUND))).save();
    }

    /** Its server tick: its drive's work, while it is docked. */
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final TapeModuleBlockEntity module) {
        if (level instanceof ServerLevel server) {
            if (module.savedQueue != null) {
                module.queue.clear();
                module.queue.addAll(TapeWorkNbt.load(module.savedQueue, BackupArchive.of(server)));
                module.savedQueue = null;
            }
            final boolean before = module.drive.busy();
            if (module.isDocked()) {
                BackupService.tick(server, module, 1);
            }
            if (before != module.drive.busy()) {
                module.fields().syncToClients();
            }
        }
    }

    /** Whether its drive is at work, on either side: on the client as its players were last told. */
    public boolean working() {
        return working.isSet();
    }

    /** How many tapes are in it, on either side. */
    public int held() {
        int held = 0;
        for (int slot = 0; slot < tapes.getSlots(); slot++) {
            held += tapes.getStackInSlot(slot).isEmpty() ? 0 : 1;
        }
        return held;
    }

    @Override
    @Nullable
    public Level tapeLevel() {
        return level;
    }

    @Override
    public BlockPos tapeHostPos() {
        return getBlockPos();
    }

    /** The era of its tapes; it is a library at row 0 alone. */
    @Override
    @Nullable
    public Era libraryEra(final int row) {
        return row == 0 ? style().era() : null;
    }

    @Override
    public List<Integer> tapeSlots(final int row) {
        return row == 0 ? SLOTS : List.of();
    }

    @Override
    public IItemHandlerModifiable tapes() {
        return tapes;
    }

    @Override
    public void tapesWritten() {
        setChanged();
    }

    @Override
    public TapeDrive tapeDrive(final int row) {
        return drive;
    }

    @Override
    @Nullable
    public TapeWork tapeWork(final int row) {
        return row == 0 ? queue.peekFirst() : null;
    }

    @Override
    public List<TapeWork> tapeQueue(final int row) {
        return row == 0 ? List.copyOf(queue) : List.of();
    }

    @Override
    public boolean queueTapeWork(final int row, final TapeWork work) {
        if (row != 0 || queue.size() >= MOST_WORK) {
            return false;
        }
        queue.addLast(work);
        setChanged();
        return true;
    }

    @Override
    public void continueTapeWork(final int row, final TapeWork next) {
        if (row == 0 && queue.pollFirst() != null) {
            queue.addFirst(next);
            setChanged();
        }
    }

    @Override
    public void tapeWorkDone(final int row) {
        if (row == 0) {
            queue.pollFirst();
            setChanged();
        }
    }

    @Override
    public ItemInteractionResult used(final ItemStack held, final BlockPos clicked, final Player player,
                                      final InteractionHand hand, final BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) {
            return ItemInteractionResult.SUCCESS;
        }
        if (held.isEmpty()) {
            // Without sneaking, its window opens.
            return player.isShiftKeyDown() ? takeLast(server, player)
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(held.getItem() instanceof TapeItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!takes(held)) {
            player.displayClientMessage(GameText.component(NOT_ITS_TAPE), true);
            return ItemInteractionResult.SUCCESS;
        }
        for (int n = 0; n < tapes.getSlots(); n++) {
            if (tapes.getStackInSlot(n).isEmpty()) {
                tapes.setStackInSlot(n, held.copyWithCount(1));
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                Audio.at(server, getBlockPos(), ComputingSounds.RACK_SLIDE_IN);
                return ItemInteractionResult.SUCCESS;
            }
        }
        player.displayClientMessage(GameText.component(PartsModuleBlockEntity.FULL), true);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void spill(final ServerLevel level) {
        BlockDrops.spill(level, getBlockPos(), tapes);
    }

    /* Whether {@code stack} is a tape of its era. */
    private boolean takes(final ItemStack stack) {
        return stack.getItem() instanceof TapeItem tape && tape.format() == TapeFormat.of(style().era());
    }

    /* The last tape out into the hand, but not one its drive is winding. */
    private ItemInteractionResult takeLast(final ServerLevel server, final Player player) {
        for (int n = tapes.getSlots() - 1; n >= 0; n--) {
            if (tapes.getStackInSlot(n).isEmpty()) {
                continue;
            }
            if (drive.busy() && drive.tape() == n) {
                player.displayClientMessage(GameText.component(AT_THE_DRIVE), true);
                return ItemInteractionResult.SUCCESS;
            }
            final ItemStack out = tapes.extractItem(n, 1, false);
            if (!player.addItem(out)) {
                player.drop(out, false);
            }
            Audio.at(server, getBlockPos(), ComputingSounds.RACK_SLIDE_OUT);
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.SUCCESS;
    }
}
