/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.multiblock.plan;

import dev.jstech.core.audio.Audio;
import dev.jstech.core.audio.SoundKey;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.multiblock.BuildBalance;
import dev.jstech.core.protection.Actor;
import dev.jstech.core.protection.ProtectedAction;
import dev.jstech.core.protection.Protection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * A machine that lays the blocks of a planned build by itself, one at a time at the pace a builder places them
 * ({@link BuildBalance#blocksPerSecond}), from the blocks it holds: a crane over a rocket in its hangar, robot arms
 * over a ship in its dock. What it holds comes in through its {@link #inbox()}, which takes only the blocks the plan
 * still wants, and no more of each than the plan wants, from whatever puts items in: a hopper, a pipe, another mod's
 * exporter, a network. What the plan stops wanting, as a player lays a block by hand or a new plan takes the old one's
 * place, goes back out through the same inbox to whatever pulls from it. It lays the lowest missing block it holds
 * first, layer by layer, where nothing stands in the way and no protection stops it, as the world's own machine.
 *
 * <p>Its owner declares it among its fields, which saves what it holds, ticks it on the server, and tells it which
 * build to lay ({@link #build}). With nothing it can lay, it sleeps until blocks come in or the plan changes
 * ({@link #wake}), looking again once a second for a place something stood in. Given robot arms ({@link #arms}), it
 * hands each block to a free arm that reaches its place, which sets it down once it has swung it there; a block an arm
 * carries is still the assembler's, and comes back to it if its place is taken meanwhile.
 */
public final class PlanAssembler implements IFieldPart {

    private final BlockPos by;
    private final Runnable onChange;
    private final Map<Item, Integer> held = new HashMap<>();
    /* What it holds by kind, in the order the kinds came in: the inbox's places. */
    private final List<Item> kinds = new ArrayList<>();
    /* What it held of kinds no mod in the game has now, by id: saved again as it was, for when that mod comes back. */
    private final Map<String, Integer> unknown = new HashMap<>();
    private final Inbox inbox = new Inbox();
    private @Nullable PlannedBuild build;
    private @Nullable PlanArms arms;
    /* What its arms are heard by, as they move and as they weld; none for arms that set their blocks down unheard. */
    private @Nullable SoundKey armMove;
    private @Nullable SoundKey armWeld;
    /* The game's tick its arms were last heard up to; none yet since it loaded. */
    private long heardUpTo = -1;
    private int credit;
    private int sleep;
    private boolean waiting;

    /** Where what it holds is saved. */
    public static final String KEY = "Held";
    private static final int TICKS_PER_SECOND = 20;
    /* How long it sleeps with nothing it can lay before looking again, for a place something stood in. */
    private static final int SLEEP = TICKS_PER_SECOND;

    /**
     * An assembler for the machine at {@code by}, which places its blocks as the world's own machine there; it runs
     * {@code onChange} each time what it holds changes, for its owner to save.
     */
    public PlanAssembler(final BlockPos by, final Runnable onChange) {
        this.by = by.immutable();
        this.onChange = Objects.requireNonNull(onChange, "onChange");
    }

    /**
     * Lays {@code to} from now on, or nothing while it is null; what it holds stays held, and what the new build does
     * not want may be pulled out of the inbox.
     */
    public void build(final @Nullable PlannedBuild to) {
        if (this.arms != null && to != this.build) {
            // The blocks carried to the old build's places come back to be laid again.
            this.arms.giveBack(this::takeBack);
        }
        this.build = to;
        this.waiting = false;
        wake();
    }

    /**
     * Lays its blocks through the robot arms {@code hands} from now on, each set down as its arm's swing ends, rather
     * than at once; before it is ticked.
     *
     * @return this
     */
    public PlanAssembler arms(final PlanArms hands) {
        this.arms = Objects.requireNonNull(hands, "hands");
        return this;
    }

    /**
     * Its robot arms heard at work: {@code move} at an arm's shoulder each time it sets off, for a block, swinging it
     * over, and folding back to rest after; {@code weld} at the block as the arm sets it down and welds it, in place
     * of the block's own sound of being placed. While an arm welds, only the weld is heard of it.
     *
     * @return this
     */
    public PlanAssembler armSounds(final SoundKey move, final SoundKey weld) {
        this.armMove = Objects.requireNonNull(move, "move");
        this.armWeld = Objects.requireNonNull(weld, "weld");
        return this;
    }

    /** The build it lays, if it has one. */
    public Optional<PlannedBuild> build() {
        return Optional.ofNullable(this.build);
    }

    /** Wakes it to look for a block to lay on its next tick: its plan's counts changed. */
    public void wake() {
        this.sleep = 0;
    }

    /** Where blocks for the build go in, and what it no longer wants comes out: a port passes this on. */
    public IItemHandler inbox() {
        return this.inbox;
    }

    /** How many of {@code item} it holds. */
    public int held(final Item item) {
        return this.held.getOrDefault(item, 0);
    }

    /** Everything it holds, by item. */
    public Map<Item, Integer> held() {
        return Map.copyOf(this.held);
    }

    /**
     * What it waits for: each block item its build still wants beyond what it holds, and how many more, in the order
     * the places wanting them come to be laid; nothing without a build.
     */
    public Map<Item, Integer> needs() {
        final PlannedBuild now = this.build;
        final Map<Item, Integer> out = new LinkedHashMap<>();
        if (now == null) {
            return out;
        }
        for (final Map.Entry<ResourceLocation, Integer> wanted : now.wanted().entrySet()) {
            final Item item = BuiltInRegistries.BLOCK.get(wanted.getKey()).asItem();
            final int more = wanted.getValue() - held(item) - carried(wanted.getKey());
            if (item != Items.AIR && more > 0) {
                out.put(item, more);
            }
        }
        return out;
    }

    /** Whether it waits for blocks: its build is not done, and it found nothing it could lay when it last looked. */
    public boolean waiting() {
        final PlannedBuild now = this.build;
        return this.waiting && now != null && !now.complete();
    }

    /**
     * Lays as many blocks as the pace gives this tick, on the server, each the lowest missing one of its build it
     * holds and can set down; with arms, hands them to its free arms, and sets down those whose swing is over.
     *
     * @return how many it laid, or handed to its arms
     */
    public int tick(final ServerLevel level) {
        final PlannedBuild now = this.build;
        final long time = level.getGameTime();
        if (this.arms != null) {
            heardSwinging(level, time);
            this.arms.tick(time, job -> setDown(level, job));
        }
        if (now == null || now.complete()) {
            this.credit = 0;
            return 0;
        }
        if (this.sleep > 0) {
            this.sleep--;
            return 0;
        }
        final int pace = BuildBalance.blocksPerSecond();
        this.credit = Math.min(this.credit + pace, Math.max(TICKS_PER_SECOND, pace));
        int laid = 0;
        while (this.credit >= TICKS_PER_SECOND) {
            final PlanArms hands = this.arms;
            if (hands != null && !hands.anyFree(time)) {
                // Every arm is at work: it looks again next tick, waiting for none of its blocks.
                this.waiting = false;
                return laid;
            }
            final Optional<PlanSpot> next = now.next(spot -> canLay(level, now, spot)
                    && (hands == null || hands.free(now.where(spot), time).isPresent()));
            if (next.isEmpty()) {
                this.waiting = hands == null || !hands.working(time);
                this.sleep = hands != null && hands.working(time) ? 0 : SLEEP;
                return laid;
            }
            this.waiting = false;
            this.credit -= TICKS_PER_SECOND;
            if (hands == null) {
                lay(level, now, next.get());
            } else {
                final BlockPos at = now.where(next.get());
                take(BuiltInRegistries.BLOCK.get(next.get().block()).asItem());
                final int arm = hands.free(at, time).orElseThrow();
                hands.start(arm, at, next.get().block(), time);
                heardMoving(level, arm, time);
            }
            laid++;
        }
        return laid;
    }

    /** Drops everything it holds at {@code at}, as its machine is broken, the blocks its arms carry too. */
    public void spill(final Level level, final BlockPos at) {
        if (this.arms != null) {
            this.arms.giveBack(this::takeBack);
        }
        for (final Map.Entry<Item, Integer> kept : this.held.entrySet()) {
            int left = kept.getValue();
            final int most = new ItemStack(kept.getKey()).getMaxStackSize();
            while (left > 0) {
                final int count = Math.min(left, most);
                Containers.dropItemStack(level, at.getX(), at.getY(), at.getZ(), new ItemStack(kept.getKey(), count));
                left -= count;
            }
        }
        this.held.clear();
        this.kinds.clear();
        this.onChange.run();
    }

    @Override
    public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final CompoundTag kept = new CompoundTag();
        this.held.forEach((item, count) -> kept.putInt(BuiltInRegistries.ITEM.getKey(item).toString(), count));
        this.unknown.forEach(kept::putInt);
        tag.put(KEY, kept);
    }

    @Override
    public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
        this.held.clear();
        this.kinds.clear();
        this.unknown.clear();
        // Kind by kind, so one of a mod taken out of the game never takes the others with it.
        final CompoundTag kept = tag.getCompound(KEY);
        for (final String id : kept.getAllKeys()) {
            final int count = kept.getInt(id);
            if (count <= 0) {
                continue;
            }
            Optional.ofNullable(ResourceLocation.tryParse(id)).flatMap(BuiltInRegistries.ITEM::getOptional)
                    .ifPresentOrElse(item -> add(item, count), () -> this.unknown.put(id, count));
        }
    }

    /* How many more of {@code item} its build takes than it holds; none for an item that is no block. */
    private int room(final Item item) {
        final PlannedBuild now = this.build;
        final Block block = Block.byItem(item);
        if (now == null || block == Blocks.AIR) {
            return 0;
        }
        final ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return Math.max(0, now.wanted(id) - held(item) - carried(id));
    }

    /* How many of the block {@code block} its arms carry and have not set down. */
    private int carried(final ResourceLocation block) {
        return this.arms == null ? 0 : this.arms.carried(block);
    }

    /* The block of {@code job}, which an arm carried and did not set down, held again. */
    private void takeBack(final PlanArms.Job job) {
        final Item item = BuiltInRegistries.BLOCK.get(job.block()).asItem();
        if (item != Items.AIR) {
            add(item, 1);
            this.onChange.run();
        }
    }

    /*
     * An arm's swing is over: it sets its block down where it carried it, as a player placing it would be heard, if
     * its build still wants that block there and nothing keeps it from going there; else the block is held again.
     */
    private void setDown(final ServerLevel level, final PlanArms.Job job) {
        final PlannedBuild now = this.build;
        final Block block = BuiltInRegistries.BLOCK.get(job.block());
        final Optional<PlanSpot> spot = now == null ? Optional.empty() : now.spotAt(job.at());
        if (spot.isEmpty() || !spot.get().block().equals(job.block()) || !free(level, job.at(), block)) {
            takeBack(job);
            wake();
            return;
        }
        if (this.armWeld == null) {
            place(level, job.at(), block);
        } else {
            // Welded on, it is heard welded and nothing else.
            setBlock(level, job.at(), block);
            Audio.at(level, job.at(), this.armWeld);
        }
    }

    /*
     * Each arm that set off again since it was last ticked, up to {@code time}, heard moving: swinging the block it
     * gripped over to its place, or folding back to rest once its weld cooled.
     */
    private void heardSwinging(final ServerLevel level, final long time) {
        final long since = this.heardUpTo < 0 ? time - 1 : this.heardUpTo;
        this.heardUpTo = time;
        if (this.armMove == null || this.arms == null) {
            return;
        }
        for (int arm = 0; arm < this.arms.arms().size(); arm++) {
            final Optional<PlanArms.Job> job = this.arms.job(arm);
            if (job.isEmpty()) {
                continue;
            }
            final long swings = job.get().start() + ArmMotion.FETCH + ArmMotion.GRIP;
            final long folds = job.get().start() + ArmMotion.END + ArmMotion.REST;
            if (since < swings && swings <= time || since < folds && folds <= time) {
                heardMoving(level, arm, time);
            }
        }
    }

    /*
     * The arm {@code arm} heard on the move from its shoulder, where its servos are, as it stands along its rail at
     * {@code time}: two arms sharing a feeder set off from it apart, each heard.
     */
    private void heardMoving(final ServerLevel level, final int arm, final long time) {
        if (this.armMove == null || this.arms == null) {
            return;
        }
        final double rail = this.arms.state(arm, time).rail();
        final double[] shoulder = this.arms.arms().get(arm).rig().shoulder(rail);
        Audio.at(level, shoulder[0], shoulder[1], shoulder[2], this.armMove, 1.0F, 1.0F);
    }

    /* How many of {@code item} it holds that its build does not want: all of them, without a build. */
    private int surplus(final Item item) {
        final PlannedBuild now = this.build;
        final int has = held(item);
        if (now == null) {
            return has;
        }
        final ResourceLocation id = BuiltInRegistries.BLOCK.getKey(Block.byItem(item));
        // What its arms carry goes to places still wanted; a place a player filled meanwhile no longer takes from the
        // hold, but what the hold gives back is never more than it holds.
        return Math.max(0, has - Math.max(0, now.wanted(id) - carried(id)));
    }

    /* Whether it can lay the block wanted at {@code spot} now: it holds one, and nothing keeps it from going there. */
    private boolean canLay(final ServerLevel level, final PlannedBuild now, final PlanSpot spot) {
        final Block block = BuiltInRegistries.BLOCK.get(spot.block());
        if (held(block.asItem()) <= 0 || block.asItem() == Items.AIR) {
            return false;
        }
        final BlockPos at = now.where(spot);
        return (this.arms == null || !this.arms.carrying(at)) && free(level, at, block);
    }

    /* Whether nothing keeps {@code block} from going at {@code at} now. */
    private boolean free(final ServerLevel level, final BlockPos at, final Block block) {
        if (!level.isLoaded(at) || !level.getBlockState(at).canBeReplaced()) {
            return false;
        }
        final BlockState placing = block.defaultBlockState();
        return placing.canSurvive(level, at) && level.isUnobstructed(placing, at, CollisionContext.empty())
                && Protection.may(Actor.world(this.by), ProtectedAction.PLACE, level, at);
    }

    /* Sets the block wanted at {@code spot} down, as a player placing it would be heard, and takes it from the hold. */
    private void lay(final ServerLevel level, final PlannedBuild now, final PlanSpot spot) {
        final Block block = BuiltInRegistries.BLOCK.get(spot.block());
        take(block.asItem());
        place(level, now.where(spot), block);
    }

    /* Sets {@code block} down at {@code at}, as a player placing it would be heard. */
    private void place(final ServerLevel level, final BlockPos at, final Block block) {
        final BlockState placing = setBlock(level, at, block);
        final SoundType sound = placing.getSoundType(level, at, null);
        level.playSound(null, at, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F,
                sound.getPitch() * 0.8F);
    }

    /* Sets {@code block} down at {@code at}, unheard; the block set. */
    private static BlockState setBlock(final ServerLevel level, final BlockPos at, final Block block) {
        final BlockState placing = block.defaultBlockState();
        // Its neighbours told, the world's index of structures tells the build its place is filled.
        level.setBlock(at, placing, Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_PLACE, at, GameEvent.Context.of(placing));
        return placing;
    }

    /* Holds {@code count} more of {@code item}. */
    private void add(final Item item, final int count) {
        if (this.held.merge(item, count, Integer::sum) == count) {
            this.kinds.add(item);
        }
    }

    /* Takes one {@code item} from the hold. */
    private void take(final Item item) {
        takeSome(item, 1);
    }

    /* Takes {@code count} of {@code item} from the hold, letting go of a kind it has no more of. */
    private void takeSome(final Item item, final int count) {
        final int left = held(item) - count;
        if (left > 0) {
            this.held.put(item, left);
        } else {
            this.held.remove(item);
            this.kinds.remove(item);
        }
        this.onChange.run();
    }

    /*
     * The hold as an item handler: a place for each kind it holds, which takes more of that kind and gives back what
     * the build does not want of it, and one empty place more, which takes any block the build wants.
     */
    private final class Inbox implements IItemHandler {

        @Override
        public int getSlots() {
            return kinds.size() + 1;
        }

        @Override
        public ItemStack getStackInSlot(final int slot) {
            final Item item = itemIn(slot);
            if (item == null) {
                return ItemStack.EMPTY;
            }
            final ItemStack one = new ItemStack(item);
            return one.copyWithCount(Math.min(held(item), one.getMaxStackSize()));
        }

        @Override
        public ItemStack insertItem(final int slot, final ItemStack stack, final boolean simulate) {
            final Item in = itemIn(slot);
            // A block with data of its own, a named one, is not one the plan wants.
            if (stack.isEmpty() || in != null && in != stack.getItem() || !stack.getComponentsPatch().isEmpty()) {
                return stack;
            }
            final int taking = Math.min(room(stack.getItem()), stack.getCount());
            if (taking <= 0) {
                return stack;
            }
            if (!simulate) {
                add(stack.getItem(), taking);
                wake();
                onChange.run();
            }
            return stack.copyWithCount(stack.getCount() - taking);
        }

        @Override
        public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
            final Item item = itemIn(slot);
            if (item == null || amount <= 0) {
                return ItemStack.EMPTY;
            }
            final ItemStack one = new ItemStack(item);
            final int out = Math.min(Math.min(amount, one.getMaxStackSize()), surplus(item));
            if (out <= 0) {
                return ItemStack.EMPTY;
            }
            if (!simulate) {
                takeSome(item, out);
            }
            return one.copyWithCount(out);
        }

        @Override
        public int getSlotLimit(final int slot) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isItemValid(final int slot, final ItemStack stack) {
            final Item in = itemIn(slot);
            return (in == null || in == stack.getItem()) && room(stack.getItem()) > 0;
        }

        /* The kind held at {@code slot}; none for the empty place, or a place past the end. */
        private @Nullable Item itemIn(final int slot) {
            return slot >= 0 && slot < kinds.size() ? kinds.get(slot) : null;
        }
    }
}
