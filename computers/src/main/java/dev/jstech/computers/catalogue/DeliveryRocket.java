/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import dev.jstech.computers.registry.ClientHook;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.audio.SoundKey;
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
 * The rocket an order of the software catalogue comes down in (computers/docs/design/survival.md). It is where
 * {@link RocketFlight} says for its age, on the server and on every player's game alike; it lands on the ground as it
 * is, its doors towards its player, harms nothing and is harmed by nothing, and stays open until its player, or
 * somebody of their team, takes the parcel off its tray.
 */
public final class DeliveryRocket extends Entity {

    /* Who the parcel is for, and what is in it; kept by the server alone. */
    @Nullable
    private UUID buyer;
    private final List<ItemStack> parcel = new ArrayList<>();

    private static final EntityDataAccessor<Long> LAUNCHED = SynchedEntityData.defineId(DeliveryRocket.class,
            EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> TAKEN = SynchedEntityData.defineId(DeliveryRocket.class,
            EntityDataSerializers.LONG);
    private static final EntityDataAccessor<BlockPos> SPOT = SynchedEntityData.defineId(DeliveryRocket.class,
            EntityDataSerializers.BLOCK_POS);
    private static final SaveLayout LAYOUT = SaveLayout.of("jsc:delivery_rocket");
    private static final long NEVER = -1L;
    /* How near its player has to be for the line that says it landed, in blocks. */
    private static final double TOLD_WITHIN = 96.0;
    /* How far its fire is seen from, in blocks. */
    private static final double SEEN_FROM = 512.0;
    private static final double MIDDLE = 0.5;
    /* Every how many ticks the roar of its engine sounds again. */
    private static final int ROARS_EVERY = 3;
    private static final ClientHook<Consumer<DeliveryRocket>> SHOWN = new ClientHook<>();

    public DeliveryRocket(final EntityType<? extends DeliveryRocket> type, final Level level) {
        super(type, level);
        // Drawn wherever it is: its fire is looked for in the sky long before its box is on the screen.
        this.noCulling = true;
        this.noPhysics = true;
    }

    /** Lets go of a rocket over {@code spot} with {@code disks} for the player {@code buyer}. */
    public static DeliveryRocket launch(final ServerLevel level, final BlockPos spot, final UUID buyer,
                                        final List<ItemStack> disks) {
        final DeliveryRocket rocket = new DeliveryRocket(CatalogueContent.ROCKET.get(), level);
        rocket.buyer = buyer;
        rocket.parcel.addAll(disks);
        rocket.entityData.set(SPOT, spot);
        rocket.entityData.set(LAUNCHED, level.getGameTime());
        rocket.stand();
        final Player player = level.getPlayerByUUID(buyer);
        if (player != null) {
            rocket.face(player.position());
        }
        level.addFreshEntity(rocket);
        return rocket;
    }

    /** What the player's game does each tick beside it: its fire, its dust. */
    public static void shown(final Consumer<DeliveryRocket> show) {
        SHOWN.set(show);
    }

    /** The ticks since it was let go of, {@code partial} of this one counted. */
    public double age(final float partial) {
        return level().getGameTime() - entityData.get(LAUNCHED) + partial;
    }

    /** The ticks since its parcel was taken, below zero while it is there. */
    public double taken(final float partial) {
        final long at = entityData.get(TAKEN);
        return at == NEVER ? RocketFlight.NOT_TAKEN : level().getGameTime() - at + partial;
    }

    /** Where it lands: the middle of the block it stands on, at its foot. */
    public Vec3 lands() {
        final BlockPos spot = entityData.get(SPOT);
        return new Vec3(spot.getX() + MIDDLE, spot.getY(), spot.getZ() + MIDDLE);
    }

    /** Gives its parcel to {@code player}; false when it is not out, is gone, or is for somebody else. */
    public boolean take(final ServerPlayer player) {
        if (!RocketFlight.offers(age(0), taken(0))) {
            return false;
        }
        if (!isFor(player)) {
            player.displayClientMessage(GameText.component(CatalogueTexts.FOR_ANOTHER.with(buyerName(player))), true);
            return false;
        }
        player.getInventory().placeItemBackInInventory(ParcelItem.of(parcel));
        parcel.clear();
        entityData.set(TAKEN, level().getGameTime());
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 0.8F);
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
        if (taken(0) > RocketFlight.GONE) {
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
        if (!RocketFlight.offers(age(0), taken(0))) {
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
        return RocketFlight.offers(age(0), taken(0));
    }

    /** On the ground it stands in the way as anything of steel does; in the air nothing is stopped by it. */
    @Override
    public boolean canBeCollidedWith() {
        return RocketFlight.stands(age(0), taken(0));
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

    /**
     * Where it is goes by its age, not by what the server says of its place; being told of it at all puts it there, so
     * one that began in a chunk this player's game does not have still comes down.
     */
    @Override
    public void lerpTo(final double x, final double y, final double z, final float yaw, final float pitch,
                       final int steps) {
        stand();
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

    /*
     * Puts it where its flight has it at this tick. The server keeps it straight over the spot, whose chunk it has seen
     * loaded: off to the side it could fall through one that does not tick, and hang there. The curve of its fall is
     * for the players' games to draw.
     */
    private void stand() {
        final Vec3 lands = lands();
        final double age = age(0);
        final double taken = taken(0);
        final boolean falls = taken < 0.0 && level().isClientSide();
        setPos(lands.x + (falls ? RocketFlight.east(age) : 0.0), lands.y + RocketFlight.height(age, taken),
                lands.z + (falls ? RocketFlight.south(age) : 0.0));
    }

    /* Turns its doors towards {@code to}, as they will be once it has landed. */
    private void face(final Vec3 to) {
        final Vec3 way = to.subtract(lands());
        setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
        this.yRotO = getYRot();
    }

    /* The sounds of its flight and the word that it landed, each at its tick. */
    private void tell() {
        final int age = (int) age(0);
        final int taken = (int) taken(0);
        switch (age) {
            // Heard where it will land: up where it is, nobody would.
            case 1 -> sound(RocketSounds.FALLS, lands(), 1.0F, 0.5F);
            case RocketFlight.BRAKES -> sound(RocketSounds.LIGHTS, position(), 1.0F, 0.6F);
            case RocketFlight.LANDS -> sound(RocketSounds.LANDS, position(), 0.7F, 0.6F);
            case RocketFlight.OPENS -> sound(RocketSounds.OPENS, position(), 1.0F, 0.7F);
            case RocketFlight.OPEN -> landed();
            default -> { }
        }
        switch (taken) {
            case RocketFlight.SHUTS -> sound(RocketSounds.TRAY, position(), 0.7F, 0.6F);
            case RocketFlight.SHUT -> sound(RocketSounds.SHUTS, position(), 1.0F, 0.7F);
            case RocketFlight.LIFTS -> sound(RocketSounds.LIFTS, position(), 1.0F, 0.6F);
            default -> { }
        }
        if (RocketFlight.burns(age, taken) && age % ROARS_EVERY == 0) {
            sound(RocketSounds.BURNS, position(), 1.0F, 0.4F);
        }
    }

    private void landed() {
        sound(RocketSounds.TRAY, position(), 0.7F, 0.7F);
        if (buyer != null && level().getPlayerByUUID(buyer) instanceof ServerPlayer player
                && player.distanceToSqr(this) < TOLD_WITHIN * TOLD_WITHIN) {
            player.displayClientMessage(GameText.component(CatalogueTexts.LANDED), true);
        }
    }

    private void sound(final SoundKey sound, final Vec3 at, final float volume, final float pitch) {
        if (level() instanceof ServerLevel server) {
            Audio.at(server, at.x, at.y, at.z, sound, volume, pitch);
        }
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
