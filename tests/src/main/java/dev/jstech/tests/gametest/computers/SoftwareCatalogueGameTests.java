/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.catalogue.Catalogue;
import dev.jstech.computers.catalogue.CatalogueContent;
import dev.jstech.computers.catalogue.CatalogueOrder;
import dev.jstech.computers.catalogue.CatalogueOrderPayload;
import dev.jstech.computers.catalogue.CatalogueOrders;
import dev.jstech.computers.catalogue.CatalogueSettings;
import dev.jstech.computers.catalogue.DeliveryRocket;
import dev.jstech.computers.catalogue.ParcelItem;
import dev.jstech.computers.catalogue.Payment;
import dev.jstech.computers.catalogue.RocketFlight;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The software catalogue: every number sells and nothing that is sold on a disk is missing from them; an order is paid
 * for in emeralds, iron or diamonds and kept over a save; and its rocket lands near its player on the ground as it is,
 * gives its parcel to them alone, and goes.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SoftwareCatalogueGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos STANDS = new BlockPos(3, 2, 3);
    private static final ResourceLocation MC_DOS = ResourceLocation.fromNamespaceAndPath("jsc", "mc_dos");
    private static final ResourceLocation SNAKE = ResourceLocation.fromNamespaceAndPath("jsc", "snake");
    private static final double WITHIN = 24.0;

    private SoftwareCatalogueGameTests() {
    }

    @GameTest(template = ARENA)
    public static void catalogue_sellsEverySystemAndProgramOnceWithNoEraToReach(final GameTestHelper helper) {
        final Set<String> seen = new HashSet<>();
        for (final Era era : Catalogue.numbers()) {
            for (final Catalogue.Listing sold : Catalogue.of(era)) {
                helper.assertTrue(seen.add((sold.system() ? "system " : "program ") + sold.id()),
                        sold.id() + " is in two numbers");
                helper.assertTrue(sold.emeralds() > 0, sold.id() + " has a price");
                helper.assertFalse(sold.disks().isEmpty(), sold.id() + " comes on something");
                helper.assertTrue(sold.equals(Catalogue.find(sold.id(), sold.system()).orElse(null)),
                        sold.id() + " is found as it is listed");
            }
        }
        helper.assertTrue(Catalogue.numbers().containsAll(List.of(HardwareEra.VINTAGE, HardwareEra.LEGACY,
                HardwareEra.TRANSITION, HardwareEra.STANDARD, HardwareEra.ADVANCED, HardwareEra.EXA)),
                "a number for every era: " + Catalogue.numbers());
        final List<ResourceLocation> missing = OsRegistry.programs().stream().filter(program -> program.installable()
                        && program.kind() != ProgramKind.DESKTOP_ENVIRONMENT)
                .map(program -> program.id()).filter(id -> !seen.contains("program " + id)).toList();
        helper.assertTrue(missing.isEmpty(), "programs in no number: " + missing);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void payment_isWorthTheSameInEveryKind(final GameTestHelper helper) {
        helper.assertTrue(Payment.EMERALD.worth(6) == 6 && Payment.IRON.worth(6) == 24
                && Payment.DIAMOND.worth(6) == 2 && Payment.DIAMOND.worth(12) == 3, "six emeralds are "
                + Payment.IRON.worth(6) + " ingots and " + Payment.DIAMOND.worth(6) + " diamonds");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void order_isPaidForInAnyOfTheThreeAndKeptOverASave(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final ServerPlayer player = buyer(helper, "catalogue-buyer");
        final CatalogueOrders orders = CatalogueOrders.get(level.getServer());
        final List<CatalogueOrder.Line> snake = List.of(new CatalogueOrder.Line(SNAKE, false, 2));
        final int price = CatalogueOrderPayload.cost(snake, Payment.EMERALD);
        CatalogueOrderPayload.take(new CatalogueOrderPayload(snake, "emerald"), player, level);
        helper.assertTrue(orders.of(player.getUUID()).isEmpty(), "with nothing to pay with, nothing is ordered");
        for (final Payment pays : Payment.ALL) {
            final int cost = CatalogueOrderPayload.cost(snake, pays);
            final int had = give(player, pays.shown(), cost + 1);
            CatalogueOrderPayload.take(new CatalogueOrderPayload(snake, pays.id()), player, level);
            helper.assertTrue(pays.carried(player.getInventory()) == had - cost, "it took " + cost + " of "
                    + pays.id() + "; left " + pays.carried(player.getInventory()));
        }
        helper.assertTrue(price == 12, "two programs of the Vintage are twelve emeralds: " + price);
        final List<CatalogueOrder> sent = orders.of(player.getUUID());
        helper.assertTrue(sent.size() == 3 && sent.getFirst().due() == level.getGameTime() + CatalogueSettings.ticks(),
                "three orders on their way: " + sent);
        final CompoundTag saved = orders.save(new CompoundTag(), level.registryAccess());
        final CatalogueOrders read = CatalogueOrders.factory().deserializer().apply(saved, level.registryAccess());
        helper.assertTrue(read.of(player.getUUID()).equals(sent), "and read back as they were: "
                + read.of(player.getUUID()));
        GameTestPlayers.leave(player);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void order_refusesWhatTheCatalogueDoesNotSell(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final ServerPlayer player = buyer(helper, "catalogue-forger");
        give(player, Items.EMERALD, 64);
        for (final List<CatalogueOrder.Line> wrong : List.of(List.<CatalogueOrder.Line>of(),
                List.of(new CatalogueOrder.Line(SNAKE, true, 1)),
                List.of(new CatalogueOrder.Line(ResourceLocation.withDefaultNamespace("diamond"), false, 1)),
                List.of(new CatalogueOrder.Line(SNAKE, false, -3)),
                List.of(new CatalogueOrder.Line(SNAKE, false, CatalogueOrder.MOST),
                        new CatalogueOrder.Line(MC_DOS, true, 1)))) {
            CatalogueOrderPayload.take(new CatalogueOrderPayload(wrong, "emerald"), player, level);
        }
        helper.assertTrue(CatalogueOrders.get(level.getServer()).of(player.getUUID()).isEmpty()
                && Payment.EMERALD.carried(player.getInventory()) == 64, "none of them is taken, or paid for");
        GameTestPlayers.leave(player);
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 500)
    public static void rocket_landsNearItsPlayerAndGivesThemItsParcel(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final ServerPlayer player = buyer(helper, "catalogue-waits");
        final ServerPlayer other = buyer(helper, "catalogue-thief");
        final DeliveryRocket[] rocket = new DeliveryRocket[1];
        CatalogueOrders.get(level.getServer()).add(player.getUUID(), new CatalogueOrder(level.getGameTime(),
                List.of(new CatalogueOrder.Line(SNAKE, false, 1), new CatalogueOrder.Line(MC_DOS, true, 1)), false));
        helper.startSequence()
                .thenWaitUntil(() -> {
                    rocket[0] = rocketNear(level, player);
                    helper.assertTrue(rocket[0] != null, "a rocket is let go of");
                })
                .thenExecute(() -> {
                    helper.assertTrue(CatalogueOrders.get(level.getServer()).of(player.getUUID()).isEmpty(),
                            "the order is no longer on its way");
                    final Vec3 lands = rocket[0].lands();
                    helper.assertTrue(level.getBlockState(BlockPos.containing(lands)).isAir(), "on free ground");
                    helper.assertTrue(level.isPositionEntityTicking(BlockPos.containing(lands)),
                            "over land where things move, or it would hang in the sky");
                    // Its player may stand higher or lower than it lands, so only the level way counts.
                    final Vec3 way = player.position().subtract(lands).multiply(1.0, 0.0, 1.0).normalize();
                    helper.assertTrue(rocket[0].getLookAngle().dot(way) > 0.99, "its doors towards its player; it "
                            + "faces " + rocket[0].getLookAngle() + ", they are " + way);
                    helper.assertFalse(rocket[0].take(player), "and gives nothing on its way down");
                    helper.assertFalse(rocket[0].canBeCollidedWith(), "nor stops anybody");
                })
                .thenWaitUntil(() -> helper.assertTrue(RocketFlight.offers(rocket[0].age(0), rocket[0].taken(0)),
                        "it lands and opens"))
                .thenExecute(() -> {
                    helper.assertTrue(rocket[0].position().distanceTo(rocket[0].lands()) < 0.01, "where it said");
                    helper.assertTrue(rocket[0].canBeCollidedWith(), "and stands there");
                    helper.assertFalse(rocket[0].take(other), "it is not for anybody who passes");
                    helper.assertTrue(rocket[0].take(player), "it is for who paid for it");
                    helper.assertFalse(rocket[0].take(player), "once");
                    open(helper, player);
                })
                .thenWaitUntil(() -> helper.assertTrue(rocket[0].isRemoved(), "and it climbs away"))
                .thenExecute(() -> {
                    GameTestPlayers.leave(player);
                    GameTestPlayers.leave(other);
                })
                .thenSucceed();
    }

    /* The parcel is with the player, and opened gives what was ordered on its own media. */
    private static void open(final GameTestHelper helper, final ServerPlayer player) {
        final int at = slotOf(player, CatalogueContent.PARCEL.get());
        helper.assertTrue(at >= 0, "the parcel is in their inventory");
        final ItemStack parcel = player.getInventory().removeItemNoUpdate(at);
        final List<ItemStack> disks = ParcelItem.disks(parcel);
        helper.assertTrue(disks.size() == 1 + Catalogue.find(MC_DOS, true).orElseThrow().disks().size(),
                "with every disk of it: " + disks);
        player.setItemInHand(InteractionHand.MAIN_HAND, parcel);
        // As a player's click does it, which leaves in the hand what the use hands back.
        player.gameMode.useItem(player, helper.getLevel(), parcel, InteractionHand.MAIN_HAND);
        int got = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            got += player.getInventory().getItem(slot).getCount();
        }
        helper.assertTrue(got == disks.size(), "every disk is theirs, the one that fell in the hand too: " + got
                + " of " + disks.size());
        helper.assertTrue(player.getInventory().contains(stack -> SNAKE.equals(stack.get(
                ComputingComponents.MEDIA_PAYLOAD.get()))) && player.getInventory().contains(stack -> MC_DOS.equals(
                stack.get(ComputingComponents.MEDIA_PAYLOAD.get()))), "opened, both are theirs");
        helper.assertTrue(slotOf(player, CatalogueContent.PARCEL.get()) < 0, "and the box is gone");
    }

    /* A player who is logged in: orders come down for those the server counts as there, and tell them so. */
    private static ServerPlayer buyer(final GameTestHelper helper, final String name) {
        final ServerPlayer player = GameTestPlayers.connected(helper, name);
        player.setGameMode(GameType.SURVIVAL);
        final Vec3 at = Vec3.atBottomCenterOf(helper.absolutePos(STANDS));
        player.teleportTo(helper.getLevel(), at.x, at.y, at.z, 0.0F, 0.0F);
        player.getInventory().clearContent();
        return player;
    }

    /* Puts {@code count} of the item in their inventory; how many of it they carry then. */
    private static int give(final ServerPlayer player, final Item item, final int count) {
        for (int left = count; left > 0; left -= item.getDefaultMaxStackSize()) {
            player.getInventory().add(new ItemStack(item, Math.min(left, item.getDefaultMaxStackSize())));
        }
        return player.getInventory().countItem(item);
    }

    private static int slotOf(final ServerPlayer player, final Item item) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(item)) {
                return slot;
            }
        }
        return -1;
    }

    private static DeliveryRocket rocketNear(final ServerLevel level, final ServerPlayer player) {
        return level.getEntitiesOfClass(DeliveryRocket.class, new AABB(player.blockPosition()).inflate(80.0, 260.0,
                80.0), one -> one.lands().distanceTo(player.position()) < WITHIN).stream().findFirst().orElse(null);
    }
}
