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
import dev.jstech.computers.block.DeviceFront;
import dev.jstech.computers.blockentity.CarriedParts;
import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.blockentity.PartRefusals;
import dev.jstech.computers.hardware.PartFitting;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.BlockDrops;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.Nullable;

/**
 * A module that holds parts the player puts in by hand, as in a computer (computers/docs/design/computers.md): the
 * Storage Module's six disk bays, the Card Expansion Module's seven slots behind its cover and the Memory Expansion
 * Module's sixteen banks. A click on one of its bays works that bay ({@link BayHands}). Anywhere else, a part goes in
 * the first free place and an empty hand opens its window, or while sneaking takes the last part out; the Card
 * Expansion Module's cover turns that way too, and its cards go in and out only with the cover open. What they hold
 * counts in the Mainframe's build as its own.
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
    /* The Storage Module's sleds and the Memory Expansion Module's drawers that are pulled out, one bit each. */
    private final IntField baysOut = fields().integer("BaysOut", 0).save().toClient();
    /* How the bays, or the cover, are seen to move, on the client. */
    private final BayRide ride;
    /* A copy made only to be looked at, as the machine that fills one draws it, with its cover off. */
    private boolean shownOpen;
    /* What a hand reaches on its lower front block and on its upper one, as it stood when last asked. */
    private Reach lower = Reach.NOTHING;
    private Reach upper = Reach.NOTHING;
    private int reachedFor = NEVER_ASKED;

    /** What a block event of its block says: a bay that will not come out. */
    static final int BAY_REFUSED = 1;
    private static final int NEVER_ASKED = -1;
    private static final double TICKS_A_SECOND = 20.0;
    public static final TextKey COVER_ON = TextKey.of("jsc.mainframe_module.cover_on",
            "Open its cover first: click on it with an empty hand.");
    public static final TextKey FULL = TextKey.of("jsc.mainframe_module.full", "Every place in this module is taken.");
    public static final TextKey TAKEN = TextKey.of("jsc.mainframe_module.taken", "There is no free place in this one.");
    public static final TextKey REFUSED = TextKey.of("jsc.mainframe_module.refused",
            "That part does not fit this Mainframe.");
    public static final TextKey IN_USE = TextKey.of("jsc.mainframe_module.disk_in_use",
            "The Mainframe is running from this disk: shut it down before you pull it out.");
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
        this.ride = new BayRide(Math.max(1, ModuleBays.count(kind)));
        this.diskIn = new boolean[places];
        this.parts = fields().items("Parts", places).save().toClient().slotLimit(1)
                .accepts((slot, stack) -> fits(stack)).onChange(this::changed).onLoad(this::settle);
    }

    /**
     * The module of this kind whose front the block at {@code pos} carries, its origin or the block over it, or null
     * for any other block, a module's back blocks among them.
     */
    public static @Nullable PartsModuleBlockEntity frontAt(final BlockGetter level, final BlockPos pos) {
        final BlockEntity found = level.getBlockEntity(pos);
        if (found instanceof PartsModuleBlockEntity module) {
            return module;
        }
        final BlockPos origin = found instanceof MainframeModulePartBlockEntity part ? part.originPos() : null;
        return origin != null && pos.equals(origin.above())
                && level.getBlockEntity(origin) instanceof PartsModuleBlockEntity module ? module : null;
    }

    /** What a hand reaches on its front block at {@code pos}, each a box in that block, as it stands now. */
    public List<AABB> standingBoxes(final BlockPos pos) {
        return reach(pos).boxes();
    }

    /** Whether bay {@code bay}, a sled or a drawer, is pulled out. */
    public boolean isOut(final int bay) {
        return (baysOut.get() & 1 << bay) != 0;
    }

    /** Pulls bay {@code bay} out, or pushes it back in. */
    public void slide(final ServerLevel server, final int bay) {
        baysOut.set(baysOut.get() ^ 1 << bay);
        fields().syncToClients();
        setChanged();
        Audio.at(server, getBlockPos(), isOut(bay) ? ComputingSounds.RACK_SLIDE_OUT : ComputingSounds.RACK_SLIDE_IN);
    }

    /** How its bays are seen to move; asked on the client. */
    public BayRide ride() {
        return ride;
    }

    /** Whether it is a copy shown open, only to be looked at. */
    public boolean shownOpen() {
        return shownOpen;
    }

    /** A bay that will not come out blinks its lamp, for the players who see it. */
    @Override
    public boolean triggerEvent(final int event, final int bay) {
        if (event != BAY_REFUSED) {
            return super.triggerEvent(event, bay);
        }
        if (level != null && level.isClientSide()) {
            ride.refuse(bay, level.getGameTime() / TICKS_A_SECOND);
        }
        return true;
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
        return kind() == MainframeModuleKind.CARD_EXPANSION && cover.get() && !shownOpen;
    }

    /** Shows it with its cover off, or on, on a copy made on a client only to be looked at. */
    public void showOpen(final boolean open) {
        shownOpen = open;
    }

    /** Takes the Card Expansion Module's cover off, or puts it back on. */
    public void turnCover(final ServerLevel server) {
        if (kind() == MainframeModuleKind.CARD_EXPANSION) {
            cover.set(!cover.get());
            fields().syncToClients();
            setChanged();
            Audio.at(server, getBlockPos(), cover.get() ? ComputingSounds.RACK_SLIDE_IN
                    : ComputingSounds.RACK_SLIDE_OUT);
        }
    }

    /** Its places, as its window's slots hold them. */
    public IItemHandlerModifiable slots() {
        return parts;
    }

    /** The part in place {@code n} is about to come out by its window: a disk goes with all its system wrote on it. */
    public void partLeaves(final int n) {
        if (n < diskBays()) {
            diskLeaves(disk(n));
        }
    }

    /** Whether {@code stack} is a part it takes, its place aside. */
    public boolean takes(final ItemStack stack) {
        return fits(stack);
    }

    /** Why {@code stack}, a thing it does not take, stays out of it, as the seats of its Mainframe would say it. */
    public TextKey whyNot(final ItemStack stack) {
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        return switch (kind()) {
            case STORAGE -> HardwareRegistry.disk(stack) == null ? PartRefusals.NOT_THIS_SLOT
                    : PartRefusals.DISK_TOO_NEW;
            case MEMORY_EXPANSION -> HardwareRegistry.ram(stack) == null ? PartRefusals.NOT_THIS_SLOT
                    : PartRefusals.RAM;
            default -> mainframe == null ? PartRefusals.NOT_THIS_SLOT : mainframe.moduleCardRefusal(stack);
        };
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
        final int bay = bayAt(clicked, hit.getLocation());
        if (bay != ModuleBays.NONE) {
            BayHands.use(this, server, bay, held, player);
            return ItemInteractionResult.SUCCESS;
        }
        final boolean cards = kind() == MainframeModuleKind.CARD_EXPANSION;
        if (held.isEmpty()) {
            if (!player.isShiftKeyDown()) {
                // Its window opens.
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (cards) {
                turnCover(server);
                return ItemInteractionResult.SUCCESS;
            }
            return takeLast(server, player, 0, parts.getSlots());
        }
        if (cards && cover.get()) {
            player.displayClientMessage(GameText.component(COVER_ON), true);
            return ItemInteractionResult.SUCCESS;
        }
        return putIn(server, held, player, 0, parts.getSlots());
    }

    @Override
    public void spill(final ServerLevel level) {
        for (int bay = 0; bay < diskBays(); bay++) {
            diskLeaves(disk(bay));
        }
        BlockDrops.spill(level, getBlockPos(), parts);
    }

    /* Placed from one a machine filled, it stands with the parts its item carries, each in its place. */
    @Override
    protected void applyImplicitComponents(final DataComponentInput input) {
        super.applyImplicitComponents(input);
        final ItemContainerContents held = input.get(ComputingComponents.ASSEMBLED_HARDWARE.get());
        if (held != null) {
            CarriedParts.putIn(held, List.of(parts));
        }
    }

    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        CarriedParts.collectParts(components, List.of(parts));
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
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        if (mainframe != null) {
            return mainframe.acceptsModulePart(kind(), stack);
        }
        final BiPredicate<ItemStack, Era> takes = UNDOCKED_PARTS.get(kind());
        return takes != null && takes.test(stack, style().era());
    }

    /*
     * What a hand reaches on its front block at {@code pos}, worked out again when its bays, its cover or the way it
     * faces are no longer as they were.
     */
    private Reach reach(final BlockPos pos) {
        final Direction facing = facing();
        final int now = baysOut.get() << 4 | facing.get2DDataValue() << 1 | (coverOn() ? 1 : 0);
        if (now != reachedFor) {
            reachedFor = now;
            final List<ModuleBays.Spot> all = ModuleBays.spots(kind(), style(), baysOut.get(), !coverOn());
            lower = Reach.of(all, false, facing);
            upper = Reach.of(all, true, facing);
        }
        return pos.equals(getBlockPos()) ? lower : upper;
    }

    /* The bay a click at {@code location} on its block {@code clicked} landed on, or none of them. */
    private int bayAt(final BlockPos clicked, final Vec3 location) {
        if (!clicked.equals(getBlockPos()) && !clicked.equals(getBlockPos().above())) {
            return ModuleBays.NONE;
        }
        final Reach reach = reach(clicked);
        final int spot = DeviceFront.partAt(reach.boxes(), clicked, location);
        return spot < 0 ? ModuleBays.NONE : reach.spots().get(spot).bay();
    }

    /** The part in the hand into the first free place from {@code from} until {@code to}, one of it. */
    ItemInteractionResult putIn(final ServerLevel server, final ItemStack held, final Player player, final int from,
                                final int to) {
        if (!fits(held)) {
            player.displayClientMessage(GameText.component(REFUSED), true);
            return ItemInteractionResult.SUCCESS;
        }
        for (int n = from; n < to; n++) {
            if (parts.getStackInSlot(n).isEmpty()) {
                parts.setStackInSlot(n, held.copyWithCount(1));
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                Audio.at(server, getBlockPos(), ComputingSounds.RACK_SLIDE_IN);
                return ItemInteractionResult.SUCCESS;
            }
        }
        player.displayClientMessage(GameText.component(to - from < parts.getSlots() ? TAKEN : FULL), true);
        return ItemInteractionResult.SUCCESS;
    }

    /** The last part it holds from {@code from} until {@code to} into the hand, or on the floor when it is full. */
    ItemInteractionResult takeLast(final ServerLevel server, final Player player, final int from, final int to) {
        for (int n = to - 1; n >= from; n--) {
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

    /** What a hand reaches on one block of the front, and the box each of them fills in it. */
    private record Reach(List<ModuleBays.Spot> spots, List<AABB> boxes) {

        static final Reach NOTHING = new Reach(List.of(), List.of());

        static Reach of(final List<ModuleBays.Spot> all, final boolean upper, final Direction facing) {
            final List<ModuleBays.Spot> here = all.stream().filter(spot -> spot.upper() == upper).toList();
            return new Reach(here, here.stream().map(spot -> spot.box(facing)).toList());
        }
    }
}
