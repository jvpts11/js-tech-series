/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import dev.jstech.computers.registry.ClientHook;
import dev.jstech.core.persistence.SaveLayout;
import dev.jstech.core.team.CoreTeams;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The capsule an order of the software catalogue comes down in (computers/docs/design/survival.md). It is where
 * {@link CapsuleFlight} says for its age, on the server and on every player's game alike; it lands on the ground as it
 * is, harms nothing and is harmed by nothing, and stays open until its player, or somebody of their team, takes the
 * parcel out of it.
 */
public final class DeliveryCapsule extends Entity {

    /* Who the parcel is for, and what is in it; kept by the server alone. */
    @Nullable
    private UUID buyer;
    private final List<ItemStack> parcel = new ArrayList<>();

    private static final EntityDataAccessor<Long> LAUNCHED = SynchedEntityData.defineId(DeliveryCapsule.class,
            EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> TAKEN = SynchedEntityData.defineId(DeliveryCapsule.class,
            EntityDataSerializers.LONG);
    private static final EntityDataAccessor<BlockPos> SPOT = SynchedEntityData.defineId(DeliveryCapsule.class,
            EntityDataSerializers.BLOCK_POS);
    private static final SaveLayout LAYOUT = SaveLayout.of("jsc:delivery_capsule");
    private static final long NEVER = -1L;
    /* How near its player has to be for the line that says it landed, in blocks. */
    private static final double TOLD_WITHIN = 96.0;
    /* How far its fire is seen from, in blocks. */
    private static final double SEEN_FROM = 512.0;
    private static final double MIDDLE = 0.5;
    private static final ClientHook<Consumer<DeliveryCapsule>> SHOWN = new ClientHook<>();

    public DeliveryCapsule(final EntityType<? extends DeliveryCapsule> type, final Level level) {
        super(type, level);
        // Drawn wherever it is: its fire is looked for in the sky long before its box is on the screen.
        this.noCulling = true;
        this.noPhysics = true;
    }

    /** Lets go of a capsule over {@code spot} with {@code disks} for the player {@code buyer}. */
    public static DeliveryCapsule launch(final ServerLevel level, final BlockPos spot, final UUID buyer,
                                         final List<ItemStack> disks) {
        final DeliveryCapsule capsule = new DeliveryCapsule(CatalogueContent.CAPSULE.get(), level);
        capsule.buyer = buyer;
        capsule.parcel.addAll(disks);
        capsule.entityData.set(SPOT, spot);
        capsule.entityData.set(LAUNCHED, level.getGameTime());
        capsule.stand();
        level.addFreshEntity(capsule);
        return capsule;
    }

    /** What the player's game does each tick beside it: its fire, its dust. */
    public static void shown(final Consumer<DeliveryCapsule> show) {
        SHOWN.set(show);
    }

    /** The ticks since it was let go of, {@code partial} of this one counted. */
    public double age(final float partial) {
        return level().getGameTime() - entityData.get(LAUNCHED) + partial;
    }

    /** The ticks since its parcel was taken, below zero while it is there. */
    public double taken(final float partial) {
        final long at = entityData.get(TAKEN);
        return at == NEVER ? CapsuleFlight.NOT_TAKEN : level().getGameTime() - at + partial;
    }

    /** Where it lands: the middle of the block it stands on, at its foot. */
    public Vec3 lands() {
        final BlockPos spot = entityData.get(SPOT);
        return new Vec3(spot.getX() + MIDDLE, spot.getY(), spot.getZ() + MIDDLE);
    }

    /** Takes its parcel out for {@code player}; false when it is not open, is empty, or is for somebody else. */
    public boolean take(final ServerPlayer player) {
        if (!CapsuleFlight.offers(age(0), taken(0))) {
            return false;
        }
        if (!isFor(player)) {
            player.displayClientMessage(GameText.component(CatalogueTexts.FOR_ANOTHER.with(buyerName(player))), true);
            return false;
        }
        player.getInventory().placeItemBackInInventory(ParcelItem.of(parcel));
        parcel.clear();
        entityData.set(TAKEN, level().getGameTime());
        sound(SoundEvents.ITEM_PICKUP, 0.6F, 0.8F);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        stand();
        if (level().isClientSide()) {
            SHOWN.ifPresent(show -> show.accept(this));
            return;
        }
        if (taken(0) > CapsuleFlight.GONE) {
            discard();
            return;
        }
        tell();
    }

    /** Told once more as it leaves the player's game, so its fire goes with it. */
    @Override
    public void onClientRemoval() {
        super.onClientRemoval();
        SHOWN.ifPresent(show -> show.accept(this));
    }

    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        if (!CapsuleFlight.offers(age(0), taken(0))) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer server) {
            take(server);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    /** Something to aim at only while its parcel is there to be taken. */
    @Override
    public boolean isPickable() {
        return CapsuleFlight.offers(age(0), taken(0));
    }

    @Override
    public boolean hurt(final DamageSource source, final float amount) {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return distance < SEEN_FROM * SEEN_FROM;
    }

    /** Where it is goes by its age, so what the server says of its place on the way adds nothing. */
    @Override
    public void lerpTo(final double x, final double y, final double z, final float yaw, final float pitch,
                       final int steps) {
    }

    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(LAUNCHED, 0L);
        builder.define(TAKEN, NEVER);
        builder.define(SPOT, BlockPos.ZERO);
    }

    @Override
    protected void readAdditionalSaveData(final CompoundTag saved) {
        final CompoundTag tag = LAYOUT.read(saved);
        entityData.set(LAUNCHED, tag.getLong("Launched"));
        entityData.set(TAKEN, tag.contains("Taken") ? tag.getLong("Taken") : NEVER);
        NbtUtils.readBlockPos(tag, "Spot").ifPresent(spot -> entityData.set(SPOT, spot));
        buyer = tag.hasUUID("Buyer") ? tag.getUUID("Buyer") : null;
        parcel.clear();
        for (final Tag disk : tag.getList("Parcel", Tag.TAG_COMPOUND)) {
            ItemStack.parse(registryAccess(), disk).ifPresent(parcel::add);
        }
    }

    @Override
    protected void addAdditionalSaveData(final CompoundTag tag) {
        tag.putLong("Launched", entityData.get(LAUNCHED));
        if (entityData.get(TAKEN) != NEVER) {
            tag.putLong("Taken", entityData.get(TAKEN));
        }
        tag.put("Spot", NbtUtils.writeBlockPos(entityData.get(SPOT)));
        if (buyer != null) {
            tag.putUUID("Buyer", buyer);
        }
        final ListTag disks = new ListTag();
        parcel.stream().filter(disk -> !disk.isEmpty()).forEach(disk -> disks.add(disk.save(registryAccess())));
        tag.put("Parcel", disks);
        LAYOUT.stamp(tag);
    }

    /* Puts it where its flight has it at this tick. */
    private void stand() {
        final Vec3 lands = lands();
        final double age = age(0);
        final double taken = taken(0);
        final boolean falls = taken < 0.0;
        setPos(lands.x + (falls ? CapsuleFlight.east(age) : 0.0), lands.y + CapsuleFlight.height(age, taken),
                lands.z + (falls ? CapsuleFlight.south(age) : 0.0));
    }

    /* The sounds of its flight and the word that it landed, each at its tick. */
    private void tell() {
        final int age = (int) age(0);
        final int taken = (int) taken(0);
        switch (age) {
            case 1 -> sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 6.0F, 0.5F);
            case CapsuleFlight.BRAKES -> sound(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST_FAR, 8.0F, 0.6F);
            case CapsuleFlight.LANDS -> sound(SoundEvents.ANVIL_LAND, 0.7F, 0.6F);
            case CapsuleFlight.OPENS -> sound(SoundEvents.IRON_DOOR_OPEN, 1.0F, 0.7F);
            case CapsuleFlight.OPEN -> landed();
            default -> { }
        }
        switch (taken) {
            case CapsuleFlight.SHUTS -> sound(SoundEvents.IRON_DOOR_CLOSE, 1.0F, 0.7F);
            case CapsuleFlight.LIFTS -> sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 3.0F, 0.6F);
            default -> { }
        }
        // The roar of the rockets, for as long as they burn.
        if (CapsuleFlight.burns(age, taken) && age % 4 == 0) {
            sound(SoundEvents.BLAZE_SHOOT, 1.2F, 0.5F);
        }
    }

    private void landed() {
        if (buyer != null && level().getPlayerByUUID(buyer) instanceof ServerPlayer player
                && player.distanceToSqr(this) < TOLD_WITHIN * TOLD_WITHIN) {
            player.displayClientMessage(GameText.component(CatalogueTexts.LANDED), true);
        }
    }

    private void sound(final SoundEvent event, final float volume, final float pitch) {
        level().playSound(null, getX(), getY(), getZ(), event, SoundSource.BLOCKS, volume, pitch);
    }

    /* Whether {@code player} may take it: who paid for it, one of their team, or whoever may take anything. */
    private boolean isFor(final ServerPlayer player) {
        return buyer == null || buyer.equals(player.getUUID()) || player.isCreative()
                || CoreTeams.membersOf(player.server, CoreTeams.teamOf(player.server, buyer))
                .contains(player.getUUID());
    }

    private Component buyerName(final ServerPlayer asking) {
        return buyer == null ? GameText.component(CatalogueTexts.SOMEBODY) : CoreTeams.nameOf(asking.server, buyer)
                .<Component>map(Component::literal).orElseGet(() -> GameText.component(CatalogueTexts.SOMEBODY));
    }
}
