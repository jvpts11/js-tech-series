/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import com.mojang.authlib.GameProfile;
import dev.jstech.core.guide.ManualLecterns;
import dev.jstech.core.protection.Actor;
import dev.jstech.core.protection.IProtectionAdapter;
import dev.jstech.core.protection.ProtectedAction;
import dev.jstech.core.protection.Protection;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestGuide;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A manual on a lectern in protected land: Take asks the protections itself, since the packet that asks for it needs
 * no click on the lectern before it for them to stop.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ManualLecternClaimGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos LECTERN = new BlockPos(1, 1, 1);
    /* Who the library's protection lets use nothing; it says nothing of anybody else. */
    private static final UUID STRANGER = UUID.fromString("6a737465-7374-7300-0000-00000000011b");

    private ManualLecternClaimGameTests() {
    }

    @GameTest(template = ARENA)
    public static void takeOff_leavesTheManualToWhoeverMayNotUseTheLectern(final GameTestHelper helper) {
        if (!Protection.names().contains(Library.NAME)) {
            Protection.register(Library.NAME, new Library());
        }
        final BlockPos at = helper.absolutePos(LECTERN);
        helper.setBlock(LECTERN, Blocks.LECTERN.defaultBlockState());
        final FakePlayer reader = player(helper, UUID.randomUUID(), "jstests-reader");
        final FakePlayer stranger = player(helper, STRANGER, "jstests-library");
        LecternBlock.tryPlaceBook(reader, helper.getLevel(), at, helper.getLevel().getBlockState(at),
                new ItemStack(TestGuide.MANUAL_ITEM.get()));
        helper.assertBlockProperty(LECTERN, LecternBlock.HAS_BOOK, true);
        helper.assertFalse(ManualLecterns.takeOff(stranger, helper.getLevel(), at),
                "a protection that stops the player stops Take");
        helper.assertBlockProperty(LECTERN, LecternBlock.HAS_BOOK, true);
        helper.assertTrue(ManualLecterns.takeOff(reader, helper.getLevel(), at), "anybody it lets be may take it");
        helper.assertBlockProperty(LECTERN, LecternBlock.HAS_BOOK, false);
        reader.getInventory().clearContent();
        helper.succeed();
    }

    private static FakePlayer player(final GameTestHelper helper, final UUID id, final String name) {
        final FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(id, name));
        player.setGameMode(GameType.SURVIVAL);
        player.getInventory().clearContent();
        return player;
    }

    /** A protection as a claim mod's: the stranger may use nothing. */
    private static final class Library implements IProtectionAdapter {

        private static final String NAME = "jstests:library";

        @Override
        public Verdict ask(final Actor actor, final ProtectedAction action, final ServerLevel level,
                           final BlockPos pos) {
            return action == ProtectedAction.USE && actor.who().equals(Optional.of(STRANGER)) ? Verdict.DENY
                    : Verdict.ABSTAIN;
        }
    }
}
