/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.portable.app.AppBuild;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.wireless.AccessPointMount;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/**
 * A portable in a test: a small network with an access point to join, a player holding a device, the device's ticks as
 * the game gives them, what its player does on it, and an app made by a player to put on it.
 */
public final class TestPhones {

    /** Where the network's Mainframe, its server and its access point stand, and where the player does. */
    public static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    public static final BlockPos RACK = new BlockPos(2, 2, 1);
    public static final BlockPos ACCESS_POINT = new BlockPos(5, 2, 2);
    public static final BlockPos NEAR = new BlockPos(5, 2, 6);
    /** Where a computer joins the network's access line. */
    public static final BlockPos COMPUTER = new BlockPos(4, 2, 3);

    private TestPhones() {
    }

    /** A Mainframe, a server in a rack, a router, the access line and an access point at its end. */
    public static Base network(final GameTestHelper helper) {
        return network(TestWorldBuilder.forGameTest(helper));
    }

    /** The same, on whatever ground {@code world} builds on. */
    public static Base network(final TestWorldBuilder world) {
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = world.placeSeededRack(RACK);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        world.setBlock(ACCESS_POINT, ComputingModule.TRANSITION_ACCESS_POINT.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
        return new Base(mainframe, rack);
    }

    /** A fake player of the test's own, by {@code name}, standing near the access point with nothing on them. */
    public static ServerPlayer player(final GameTestHelper helper, final String name) {
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), name));
        player.getInventory().clearContent();
        player.setPos(Vec3.atCenterOf(helper.absolutePos(NEAR)));
        return player;
    }

    /** A new device of {@code item} in {@code player}'s main hand, carried once, so it is on. */
    public static ItemStack hold(final ServerPlayer player, final PortableItem item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        final ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        tick(player, held);
        return held;
    }

    /** A new device of {@code item} at the end of {@code player}'s hotbar, carried once, the hand left free. */
    public static ItemStack carry(final ServerPlayer player, final PortableItem item) {
        player.getInventory().setItem(Inventory.getSelectionSize() - 1, new ItemStack(item));
        final ItemStack carried = player.getInventory().getItem(Inventory.getSelectionSize() - 1);
        tick(player, carried);
        return carried;
    }

    /** The game's tick of a carried device, its player having picked the Wi-Fi in reach once. */
    public static void tick(final ServerPlayer player, final ItemStack stack) {
        TestWifi.pickInReach(player, stack);
        stack.getItem().inventoryTick(stack, player.level(), player, 0, true);
    }

    /** What {@code player} does on a device they hold. */
    public static void act(final ServerPlayer player, final PortableActionPayload action) {
        Portables.act(action, player, player.serverLevel());
    }

    /** The same, by its name, its text and its number. */
    public static void act(final ServerPlayer player, final ItemStack device, final Action action, final String named,
                           final String text, final long amount) {
        act(player, new PortableActionPayload(Portables.id(device), action, named, text, Optional.empty(), amount));
    }

    /** What the server keeps of the device in {@code stack}. */
    public static PortableState state(final ServerPlayer player, final ItemStack stack) {
        final PortableState found = PortableDevices.get(player.server).find(Portables.id(stack));
        if (found == null) {
            throw new GameTestAssertException("the server keeps nothing of the device");
        }
        return found;
    }

    /** Whether the device in {@code stack} is on a network now. */
    public static boolean joined(final ServerPlayer player, final ItemStack stack) {
        return PortableLinks.of(player.serverLevel(), Portables.id(stack)) != null;
    }

    /** The app {@code project} for {@code family}, built from {@code source} and its {@code manifest}. */
    public static AppPackage app(final MobileFamily family, final String project, final String manifest,
                                 final String source) {
        final IProgrammingLanguage language = JsComputersApi.languages().sourceOf("sgs");
        if (language == null) {
            throw new GameTestAssertException("no language takes .sgs");
        }
        final AppBuild.Built built = AppBuild.build(family, project, manifest, "Kai", Map.of(), isa ->
                language.compile(List.of(new IProgrammingLanguage.SourceText("MainPage.sgs", source)),
                        new IProgrammingLanguage.CompileOptions(isa, IProgrammingLanguage.CompileOptions.NEWEST,
                                List.of())));
        if (built.app() == null) {
            throw new GameTestAssertException("the app does not build: " + built.complaints());
        }
        return built.app();
    }

    /** The network of a test: its Mainframe and the rack whose server holds its stock. */
    public record Base(MainframeBlockEntity mainframe, ServerRackBlockEntity rack) {
    }
}
