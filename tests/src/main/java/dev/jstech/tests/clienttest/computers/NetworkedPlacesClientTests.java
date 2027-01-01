/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.abandoned.AbandonedBuilding;
import dev.jstech.computers.abandoned.AbandonedBuildings;
import dev.jstech.computers.abandoned.AbandonedMachines;
import dev.jstech.computers.abandoned.HyperscaleHouse;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.villager.NetworkedVillages;
import dev.jstech.computers.villager.VillageMachines;
import dev.jstech.computers.villager.VillageShops;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.worldgen.structure.ChosenElement;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

/**
 * The two largest places computers are found in, as a player sees them: the Hyperscale Datacenter of each era it was
 * built in, from the air and in its rooms, and the Networked Village of each kind, a village of another era each. The
 * client holds every rack and every screen the server does, the screens drawn lit where they are at work.
 */
public final class NetworkedPlacesClientTests {

    /*
     * Far from where the other tests stand and as far from one another, so what is laid is unloaded, and costs
     * nothing, once left, and no place runs into the next.
     */
    private static final int AWAY = 600;
    /* The first of the two plants' places, past the campuses and the villages. */
    private static final int PLANTS = 10;
    private static final List<Era> CAMPUS_ERAS = List.of(HardwareEra.STANDARD, HardwareEra.ADVANCED, HardwareEra.EXA);
    private static final int SETTLE = 40;
    private static final int DRAWN = 100;
    private static final int WAIT = 400;

    private NetworkedPlacesClientTests() {
    }

    @ClientTest(timeoutTicks = 3_000)
    public static void campus_ofTheStandardIsSeenWhole(final ClientTestContext ctx) {
        campus(ctx, HardwareEra.STANDARD, HyperscaleHouse.DOODLE);
    }

    @ClientTest(timeoutTicks = 3_000)
    public static void campus_ofTheAdvancedIsSeenWhole(final ClientTestContext ctx) {
        campus(ctx, HardwareEra.ADVANCED, HyperscaleHouse.AMAZONE);
    }

    @ClientTest(timeoutTicks = 3_000)
    public static void campus_ofTheExaIsSeenWhole(final ClientTestContext ctx) {
        campus(ctx, HardwareEra.EXA, HyperscaleHouse.CLOSEDAI);
    }

    @ClientTest(timeoutTicks = 3_000)
    public static void village_ofThePlainsIsSeenWhole(final ClientTestContext ctx) {
        village(ctx, "plains", HardwareEra.VINTAGE);
    }

    @ClientTest(timeoutTicks = 3_000)
    public static void village_ofTheDesertIsSeenWhole(final ClientTestContext ctx) {
        village(ctx, "desert", HardwareEra.LEGACY);
    }

    @ClientTest(timeoutTicks = 3_000)
    public static void village_ofTheSavannaIsSeenWhole(final ClientTestContext ctx) {
        village(ctx, "savanna", HardwareEra.TRANSITION);
    }

    @ClientTest(timeoutTicks = 3_000)
    public static void village_ofTheSnowIsSeenWhole(final ClientTestContext ctx) {
        village(ctx, "snowy", HardwareEra.STANDARD);
    }

    @ClientTest(timeoutTicks = 3_000)
    public static void village_ofTheTaigaIsSeenWhole(final ClientTestContext ctx) {
        village(ctx, "taiga", HardwareEra.ADVANCED);
    }

    /* The Chillers and the towers of the two other places with a plant, each pipe on the face that shows its port. */
    @ClientTest(timeoutTicks = 3_000)
    public static void plants_ofTheDatacenterAndTheCentreArePiped(final ClientTestContext ctx) {
        final BlockPos roof = new BlockPos(0, 1, AWAY * PLANTS);
        laid(ctx, roof, AbandonedBuildings.template(AbandonedBuilding.DATACENTER, HardwareEra.STANDARD, true),
                new AbandonedMachines(AbandonedBuilding.DATACENTER, HardwareEra.STANDARD, true));
        view(ctx, roof, new Vec3(23, 12, 4), new Vec3(15, 7, 11), "datacenter-roof-front");
        view(ctx, roof, new Vec3(25, 12, 18), new Vec3(15, 7, 11), "datacenter-roof-back");
        view(ctx, roof, new Vec3(44, 8, 4), new Vec3(33, 3, 13), "datacenter-tower");
        final BlockPos yard = new BlockPos(0, 1, AWAY * (PLANTS + 1));
        laid(ctx, yard, AbandonedBuildings.template(AbandonedBuilding.SUPERCOMPUTING_CENTRE, HardwareEra.STANDARD,
                true), new AbandonedMachines(AbandonedBuilding.SUPERCOMPUTING_CENTRE, HardwareEra.STANDARD, true));
        view(ctx, yard, new Vec3(36, 5, 2), new Vec3(30, 1, 10), "centre-chiller-front");
        view(ctx, yard, new Vec3(42, 6, 14), new Vec3(32, 2, 12), "centre-yard-east");
    }

    /* A campus is laid with its floor in the ground's place. */
    private static void campus(final ClientTestContext ctx, final Era era, final HyperscaleHouse house) {
        final String name = "campus-" + era.path();
        final BlockPos at = new BlockPos(0, 1, AWAY * (1 + CAMPUS_ERAS.indexOf(era)));
        laid(ctx, at, AbandonedBuildings.template(AbandonedBuilding.HYPERSCALE_DATACENTER, era, true),
                new AbandonedMachines(AbandonedBuilding.HYPERSCALE_DATACENTER, era, true, Optional.of(house)));
        view(ctx, at, new Vec3(18, 26, -16), new Vec3(46, 2, 26), name + "-air");
        view(ctx, at, new Vec3(40, 4, -8), new Vec3(40, 5, 8), name + "-front");
        view(ctx, at, new Vec3(23.5, 2.95, 15.65), new Vec3(24.2, 3.4, 10), name + "-noc");
        view(ctx, at, new Vec3(35, 1, 28.5), new Vec3(8, 2.4, 28.5), name + "-hall-west");
        view(ctx, at, new Vec3(44.5, 1, 28.5), new Vec3(71, 2.4, 28.5), name + "-hall-east");
        view(ctx, at, new Vec3(35, 1, 34.5), new Vec3(20, 2, 38), name + "-hall-third-pair");
        view(ctx, at, new Vec3(94, 13, 8), new Vec3(84, 1, 30), name + "-plant");
    }

    /* A village is laid with its first layer, the earth under its street, under the ground. */
    private static void village(final ClientTestContext ctx, final String kind, final Era era) {
        final String name = "village-" + kind + "-" + era.path();
        final BlockPos at = new BlockPos(0, 0, AWAY * (1 + CAMPUS_ERAS.size() + VillageShops.KINDS.indexOf(kind)));
        laid(ctx, at, NetworkedVillages.template(kind), new VillageMachines(kind, era));
        view(ctx, at, new Vec3(18, 30, 70), new Vec3(42, 3, 26), name + "-air");
        view(ctx, at, new Vec3(20.5, 3, 25.5), new Vec3(50, 6, 23), name + "-street");
        view(ctx, at, new Vec3(41.3, 4.2, 8.6), new Vec3(36, 4, 6), name + "-server-room");
        view(ctx, at, new Vec3(50.3, 3, 38.2), new Vec3(47, 4, 35.8), name + "-lan-house");
    }

    /* The place read from {@code template} laid at {@code at} whole, its machines as {@code machines} makes them. */
    private static void laid(final ClientTestContext ctx, final BlockPos at, final ResourceLocation template,
                             final StructureProcessor machines) {
        final Vec3i[] size = new Vec3i[1];
        final int[] held = new int[2];
        ctx.afterTest(() -> ctx.mc().options.hideGui = false);
        ctx.thenServer(0, level -> {
            // Flying over it before it is laid, so its chunks are the player's as it comes to be.
            final ServerPlayer player = ctx.serverPlayer();
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            final BlockPos corner = ctx.abs(at);
            player.teleportTo(level, corner.getX() + 40.0, corner.getY() + 30.0, corner.getZ() + 30.0, 0F, 60F);
        }).thenWaitUntil(() -> ctx.mc().level.isLoaded(ctx.abs(at)), WAIT, "the land the place is laid on")
                .thenServer(SETTLE, level -> {
                    final BlockPos corner = ctx.abs(at);
                    final StructureTemplate whole = level.getStructureManager().get(template).orElseThrow();
                    size[0] = whole.getSize();
                    ChosenElement.placeTemplate(template, whole, level, corner, corner, new StructurePlaceSettings()
                            .setKnownShape(true).addProcessor(machines), RandomSource.create(1));
                })
                .thenServer(DRAWN, level -> {
                    held[0] = count(level, ctx.abs(at), size[0], AbstractServerHostBlockEntity.class);
                    held[1] = count(level, ctx.abs(at), size[0], MonitorBlockEntity.class);
                })
                .then(0, () -> ctx.mc().options.hideGui = true)
                .thenWaitUntil(() -> count(ctx.mc().level, ctx.abs(at), size[0], AbstractServerHostBlockEntity.class)
                        == held[0] && count(ctx.mc().level, ctx.abs(at), size[0], MonitorBlockEntity.class) == held[1],
                        WAIT, "the client to hold every rack and screen the server does")
                .then(0, () -> ctx.assertTrue(held[0] > 0 && held[1] > 0, "racks " + held[0] + ", screens " + held[1]));
    }

    /* A picture from {@code eyes} toward {@code to}, both told from the place's corner. */
    private static void view(final ClientTestContext ctx, final BlockPos at, final Vec3 eyes, final Vec3 to,
                             final String label) {
        ctx.thenServer(0, level -> {
            // Flying again at each view: a player who touched the ground at the last one flies no more.
            final ServerPlayer player = ctx.serverPlayer();
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            final Vec3 feet = Vec3.atLowerCornerOf(ctx.abs(at)).add(eyes);
            player.teleportTo(level, feet.x, feet.y, feet.z, Direction.SOUTH.toYRot(), 0F);
        })
                .then(SETTLE, () -> ctx.lookAt(Vec3.atLowerCornerOf(ctx.abs(at)).add(to)))
                .thenScreenshot(SETTLE, label);
    }

    /* How many block entities of {@code type} stand in the box from {@code from}, on whichever side is asked. */
    private static int count(final Level level, final BlockPos from, final Vec3i size,
                             final Class<? extends BlockEntity> type) {
        int found = 0;
        for (int x = from.getX() >> 4; x <= from.getX() + size.getX() >> 4; x++) {
            for (int z = from.getZ() >> 4; z <= from.getZ() + size.getZ() >> 4; z++) {
                for (final BlockEntity each : level.getChunk(x, z).getBlockEntities().values()) {
                    found += type.isInstance(each) ? 1 : 0;
                }
            }
        }
        return found;
    }
}
