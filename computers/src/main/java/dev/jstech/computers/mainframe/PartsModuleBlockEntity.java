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
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.PartFitting;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.BlockDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

/**
 * A module that holds parts the player puts in by hand, as in a computer (computers/docs/design/computers.md): the
 * Storage Module's six disk bays, the Card Expansion Module's seven slots behind its cover and the Memory Expansion
 * Module's sixteen banks. Used with a part, the part goes in the first free place; used with an empty hand while
 * sneaking, the last part comes out; the Card Expansion Module's cover comes off and goes back the same way, and its
 * cards go in and out only with the cover off. What they hold counts in the Mainframe's build as its own.
 */
@TextHolder
public class PartsModuleBlockEntity extends AbstractMainframeModuleBlockEntity implements IModuleDisks {

    private final FieldItemHandler parts;
    /*
     * Whether each bay held a disk a moment ago: the system writes to a disk in place, which swaps the stack in the bay
     * for another, and only a disk going in or coming out changes the Mainframe's build.
     */
    private final boolean[] diskIn;
    /* The Card Expansion Module's cover, on as it is made; the other kinds have none. */
    private final BoolField cover = fields().flag("CoverOn", true).save().toClient();

    public static final TextKey COVER_ON = TextKey.of("jsc.mainframe_module.cover_on",
            "Take the cover off first: use the module with an empty hand while sneaking.");
    public static final TextKey FULL = TextKey.of("jsc.mainframe_module.full", "Every place in this module is taken.");
    public static final TextKey REFUSED = TextKey.of("jsc.mainframe_module.refused",
            "That part does not fit this Mainframe.");
    /* What each kind takes docked on no Mainframe, by its style's era: a disk of it or older, any card, its memory. */
    private static final Map<MainframeModuleKind, BiPredicate<ItemStack, Era>> UNDOCKED_PARTS = new EnumMap<>(Map.of(
            MainframeModuleKind.STORAGE, (stack, era) -> HardwareRegistry.disk(stack) != null
                    && PartFitting.diskFits(HardwareRegistry.disk(stack), era),
            MainframeModuleKind.CARD_EXPANSION, (stack, era) -> HardwareRegistry.card(stack) != null,
            MainframeModuleKind.MEMORY_EXPANSION, (stack, era) -> HardwareRegistry.ram(stack) != null
                    && HardwareRegistry.ram(stack).era() == era));

    public PartsModuleBlockEntity(final BlockPos pos, final BlockState state) {
        super(MainframeModules.PARTS_BE.get(), pos, state);
        final MainframeModuleKind kind = state.getBlock() instanceof MainframeModuleBlock block ? block.kind()
                : MainframeModuleKind.STORAGE;
        final int places = Math.max(1, kind.places());
        this.diskIn = new boolean[places];
        this.parts = fields().items("Parts", places).save().toClient().slotLimit(1)
                .accepts((slot, stack) -> fits(stack)).onChange(this::changed).onLoad(this::settle);
    }

    /** The part in place {@code n}, counted from 0, or an empty stack. */
    public ItemStack part(final int n) {
        return n >= 0 && n < parts.getSlots() ? parts.getStackInSlot(n) : ItemStack.EMPTY;
    }

    /** How many places it has. */
    public int places() {
        return parts.getSlots();
    }

    /** Every part it holds, in place order, the empty places left out. */
    public List<ItemStack> held() {
        final List<ItemStack> out = new ArrayList<>(parts.getSlots());
        for (int n = 0; n < parts.getSlots(); n++) {
            if (!parts.getStackInSlot(n).isEmpty()) {
                out.add(parts.getStackInSlot(n));
            }
        }
        return out;
    }

    /** The memory its banks add to its Mainframe's index, in items of 4 MB; none for another kind. */
    public long memoryItems() {
        if (kind() != MainframeModuleKind.MEMORY_EXPANSION) {
            return 0L;
        }
        long items = 0L;
        for (final ItemStack stack : held()) {
            final RamSpec ram = HardwareRegistry.ram(stack);
            items += ram == null ? 0L : ram.bufferItems();
        }
        return items;
    }

    /** Whether the Card Expansion Module's cover is on. */
    public boolean coverOn() {
        return kind() == MainframeModuleKind.CARD_EXPANSION && cover.get();
    }

    /** Puts {@code stack} in place {@code n} as it is, for a structure or a test that fills a module. */
    public void setPart(final int n, final ItemStack stack) {
        parts.setStackInSlot(n, stack);
    }

    /** A Storage Module's bays are its places; another kind has none. */
    @Override
    public int diskBays() {
        return kind() == MainframeModuleKind.STORAGE ? parts.getSlots() : 0;
    }

    @Override
    public ItemStack disk(final int bay) {
        return bay < diskBays() ? parts.getStackInSlot(bay) : ItemStack.EMPTY;
    }

    @Override
    public void putDisk(final int bay, final ItemStack disk) {
        if (bay < diskBays()) {
            parts.setStackInSlot(bay, disk);
        }
    }

    @Override
    public void disksWritten() {
        setChanged();
    }

    @Override
    public ItemInteractionResult used(final ItemStack held, final BlockPos clicked, final Player player,
                                      final InteractionHand hand, final BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) {
            return ItemInteractionResult.SUCCESS;
        }
        final boolean cards = kind() == MainframeModuleKind.CARD_EXPANSION;
        if (held.isEmpty() && player.isShiftKeyDown() && cards) {
            cover.set(!cover.get());
            fields().syncToClients();
            setChanged();
            Audio.at(server, getBlockPos(), ComputingSounds.RACK_SLIDE_OUT);
            return ItemInteractionResult.SUCCESS;
        }
        if (cards && cover.get()) {
            player.displayClientMessage(GameText.component(COVER_ON), true);
            return ItemInteractionResult.SUCCESS;
        }
        if (held.isEmpty()) {
            return player.isShiftKeyDown() || cards ? takeLast(server, player) : ItemInteractionResult.SUCCESS;
        }
        return putIn(server, held, player);
    }

    @Override
    public void spill(final ServerLevel level) {
        for (int bay = 0; bay < diskBays(); bay++) {
            diskLeaves(disk(bay));
        }
        BlockDrops.spill(level, getBlockPos(), parts);
    }

    /* Place {@code slot} changed: a disk written to in place is the same disk, any other change is a part's. */
    private void changed(final int slot) {
        final boolean was = diskIn[slot];
        diskIn[slot] = !parts.getStackInSlot(slot).isEmpty();
        if (diskBays() > 0 && was && diskIn[slot]) {
            setChanged();
        } else {
            partsChanged();
        }
    }

    private void settle() {
        for (int slot = 0; slot < diskIn.length; slot++) {
            diskIn[slot] = !parts.getStackInSlot(slot).isEmpty();
        }
    }

    /* Whether {@code stack} is a part this module takes, as its Mainframe would seat it, or by its era undocked. */
    private boolean fits(final ItemStack stack) {
        final MainframeBlockEntity mainframe = mainframe();
        if (mainframe != null) {
            return mainframe.acceptsModulePart(kind(), stack);
        }
        final BiPredicate<ItemStack, Era> takes = UNDOCKED_PARTS.get(kind());
        return takes != null && takes.test(stack, style().era());
    }

    /* The part in the hand into the first free place, one of it. */
    private ItemInteractionResult putIn(final ServerLevel server, final ItemStack held, final Player player) {
        if (!fits(held)) {
            player.displayClientMessage(GameText.component(REFUSED), true);
            return ItemInteractionResult.SUCCESS;
        }
        for (int n = 0; n < parts.getSlots(); n++) {
            if (parts.getStackInSlot(n).isEmpty()) {
                parts.setStackInSlot(n, held.copyWithCount(1));
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                Audio.at(server, getBlockPos(), ComputingSounds.RACK_SLIDE_IN);
                return ItemInteractionResult.SUCCESS;
            }
        }
        player.displayClientMessage(GameText.component(FULL), true);
        return ItemInteractionResult.SUCCESS;
    }

    /* The last part it holds out into the hand, or by the module when the hand has no room. */
    private ItemInteractionResult takeLast(final ServerLevel server, final Player player) {
        for (int n = parts.getSlots() - 1; n >= 0; n--) {
            if (n < diskBays()) {
                diskLeaves(disk(n));
            }
            final ItemStack out = parts.extractItem(n, 1, false);
            if (!out.isEmpty()) {
                if (!player.addItem(out)) {
                    player.drop(out, false);
                }
                Audio.at(server, getBlockPos(), ComputingSounds.RACK_SLIDE_OUT);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.SUCCESS;
    }
}
