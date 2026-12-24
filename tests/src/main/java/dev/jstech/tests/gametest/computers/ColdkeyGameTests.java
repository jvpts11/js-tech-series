/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.CaseFront;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.operation.payload.teracoin.WalletPayloads;
import dev.jstech.computers.operation.payload.teracoin.WalletRequestPayload;
import dev.jstech.computers.operation.payload.teracoin.WalletStatePayload;
import dev.jstech.computers.teracoin.ColdkeyData;
import dev.jstech.computers.teracoin.Coldkeys;
import dev.jstech.computers.teracoin.FoundBlock;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Vaultis Coldkey (computers/docs/design/teracoin.md, "The cold wallet"): plugged into a computer's USB port it is
 * a wallet of its own, given its Teracoin address the first time; a send from it waits for its right button, the left
 * rejects it, and it is no wallet at all on Ethera, as its key is Teracoin's alone.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ColdkeyGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    private static final BlockPos AT = new BlockPos(2, 2, 2);
    private static final String PORT_ONE = Coldkeys.pathOf(1);

    private ColdkeyGameTests() {
    }

    /* Plugged into USB 1, the Coldkey is listed with the computer's wallets, its address made then. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void coldkey_inAUsbPort_isAWalletWithItsOwnAddress(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        final ItemStack key = new ItemStack(ComputingModule.VAULTIS_COLDKEY.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(pc.front().accepts(CaseFront.BAYS, key), "a USB port takes the Coldkey");
                    pc.front().insert(CaseFront.BAYS, key);
                    final WalletStatePayload shown = look(helper, pc, PORT_ONE, 0);
                    helper.assertTrue(shown.wallets().stream().anyMatch(one -> one.path().equals(PORT_ONE)),
                            "the Coldkey is listed with the computer's wallets; got " + shown.wallets());
                    helper.assertTrue(shown.current().cold() && shown.current().address().startsWith("trc1q"),
                            "opened, it is a Teracoin wallet that signs on the device; got " + shown.current());
                    helper.assertValueEqual(shown.current().folder(), "USB 1", "where it is");
                    final ColdkeyData data = ColdkeyItem.data(pc.front().held(CaseFront.BAYS)).orElse(null);
                    helper.assertTrue(data != null && data.address().equals(shown.current().address()),
                            "the device keeps the address it was given");
                    helper.assertValueEqual(look(helper, pc, PORT_ONE, 0).current().address(), data.address(),
                            "and looked at again, the same address");
                })
                .thenSucceed();
    }

    /* A send from the Coldkey goes only once its right button signs it; the left rejects it. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void coldkey_sendsOnlyOnceSignedOnItsButton(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pc.front().insert(CaseFront.BAYS, new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
                    final String from = look(helper, pc, PORT_ONE, 0).current().address();
                    final TeracoinState state = TeracoinState.of(helper.getLevel().getServer());
                    state.chain().creditAlone(new FoundBlock(state.chain().height(), helper.getLevel().getGameTime(),
                            0L, Trc.of(50), 1L, "test", "test", from, "", false));
                    final String to = state.chain().createWallet(new SplittableRandom(3)).address();
                    helper.assertValueEqual(send(helper, pc, to, 0).current().note(),
                            WalletStatePayload.NOTE_SIGN_ON_COLDKEY, "unsigned, it waits for the device");
                    helper.assertValueEqual(state.chain().balance(from), Trc.of(50), "and nothing left");
                    helper.assertValueEqual(send(helper, pc, to, WalletPayloads.REJECTED).current().note(),
                            WalletStatePayload.NOTE_REJECTED, "the left button rejects it");
                    helper.assertValueEqual(state.chain().balance(from), Trc.of(50), "still nothing left");
                    final WalletStatePayload sent = send(helper, pc, to, WalletPayloads.SIGNED);
                    helper.assertValueEqual(sent.current().note(), WalletStatePayload.NOTE_SENT,
                            "signed on its right button, it goes");
                    helper.assertValueEqual(state.chain().balance(from), Trc.of(40), "10 TRC left it");
                    helper.assertValueEqual(ColdkeyItem.data(pc.front().held(CaseFront.BAYS)).orElseThrow()
                            .lastSeen(), Trc.of(40), "and its screen saw the balance after");
                })
                .thenSucceed();
    }

    /* Switched to Ethera, the Coldkey is no wallet: its key is Teracoin's alone, and nothing is written for it. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void coldkey_onEthera_isNoWallet(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pc.front().insert(CaseFront.BAYS, new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
                    final WalletStatePayload shown = look(helper, pc, PORT_ONE, 1);
                    helper.assertFalse(shown.current().cold() && shown.current().any(),
                            "on Ethera the Coldkey shows no wallet; got " + shown.current());
                    helper.assertFalse(pc.services().files().exists(PORT_ONE), "and no file is written for it");
                })
                .thenSucceed();
    }

    /* A print, or Auto print, asked of the Coldkey is refused for what it is, and not for a key gone from a file. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void coldkey_askedToPrint_saysItPaysForNoPrints(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pc.front().insert(CaseFront.BAYS, new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
                    helper.assertTrue(look(helper, pc, PORT_ONE, 0).current().cold(), "the Coldkey is the one shown");
                    for (final int action : new int[] {WalletRequestPayload.PRINT, WalletRequestPayload.AUTO_PRINT}) {
                        helper.assertValueEqual(answer(helper, new WalletRequestPayload(pc.hostAddress(), action,
                                        PORT_ONE, "minecraft:emerald", "", 0L, 0L, 1, 0)).current().note(),
                                WalletStatePayload.NOTE_COLDKEY_NO_PRINTS, "a Coldkey pays for no prints");
                    }
                })
                .thenSucceed();
    }

    private static WalletStatePayload look(final GameTestHelper helper, final PersonalComputerBlockEntity pc,
                                           final String path, final int coin) {
        return answer(helper, WalletRequestPayload.look(pc.hostAddress(), path, coin));
    }

    private static WalletStatePayload send(final GameTestHelper helper, final PersonalComputerBlockEntity pc,
                                           final String to, final int signed) {
        return answer(helper, new WalletRequestPayload(pc.hostAddress(), WalletRequestPayload.SEND, PORT_ONE, to, "",
                Trc.of(10), 0L, signed, 0));
    }

    private static WalletStatePayload answer(final GameTestHelper helper, final WalletRequestPayload payload) {
        final ServerPlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        final WalletStatePayload answered = WalletPayloads.answer(payload, player, helper.getLevel());
        helper.assertTrue(answered != null, "the computer answers");
        return answered;
    }
}
