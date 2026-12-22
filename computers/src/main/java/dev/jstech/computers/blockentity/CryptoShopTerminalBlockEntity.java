/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.CryptoShopTerminalBlock;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.shop.ShopTerminals;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A Crypto Shop Terminal's kiosk (computers/docs/design/teracoin.md, "The Crypto Shop Terminal"): its name on its
 * network, which its topper shows and Shop Manager and OpenSouk pick it by; its tray, where what it sells comes out
 * and what it buys goes in; and the slot of the stick a buyer pays from, a USB stick with a wallet's file on it or a
 * Vaultis Coldkey. It finds its network through the data cable on its back, once a second.
 */
public final class CryptoShopTerminalBlockEntity extends SyncedBlockEntity {

    private final ValueField<String> name = fields().value("TerminalName", Codec.STRING, "").save().toClient();
    private final FieldItemHandler tray = fields().items("Tray", TRAY).save().dropsWhenBroken();
    private final FieldItemHandler stick = fields().items("Stick", 1).save().dropsWhenBroken()
            .accepts((slot, stack) -> holdsWallet(stack)).slotLimit(1);
    @Nullable
    private NetworkUuid network;
    private int clock;

    /** The tray's slots. */
    public static final int TRAY = 3;
    /** The name a terminal takes on a network, numbered when the first is taken. */
    public static final String FIRST_NAME = "terminal";
    private static final int SECOND = 20;

    public CryptoShopTerminalBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.CRYPTO_SHOP_TERMINAL_BE.get(), pos, state);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final CryptoShopTerminalBlockEntity terminal) {
        if (level instanceof ServerLevel server) {
            terminal.tick(server);
        }
    }

    /** Whether {@code stack} may go in the stick's slot: a USB stick, or a Coldkey. */
    public static boolean holdsWallet(final ItemStack stack) {
        return stack.getItem() instanceof ColdkeyItem || stack.is(ComputingModule.USB_FLASH_DRIVE.get())
                || stack.is(ComputingModule.USB_FLASH_DRIVE_8G.get())
                || stack.is(ComputingModule.USB_FLASH_DRIVE_16G.get());
    }

    /** The terminal's name on its network. */
    public String terminalName() {
        final String named = name.get();
        return named == null || named.isEmpty() ? FIRST_NAME : named;
    }

    /** Gives the terminal the name {@code named}. */
    public void rename(final String named) {
        name.set(named.trim());
        setChanged();
    }

    /** The network the cable on its back is on, or null. */
    @Nullable
    public NetworkUuid network() {
        return network;
    }

    public FieldItemHandler tray() {
        return tray;
    }

    public FieldItemHandler stick() {
        return stick;
    }

    /** The way the kiosk faces, its screen's side. */
    public Direction facing() {
        return getBlockState().getValue(CryptoShopTerminalBlock.FACING);
    }

    private void tick(final ServerLevel level) {
        if (++clock < SECOND) {
            if (network != null) {
                ShopTerminals.of(level).publish(worldPosition.asLong(), network, level.getGameTime());
            }
            return;
        }
        clock = 0;
        final BlockPos back = worldPosition.relative(facing().getOpposite());
        network = Loaded.blockEntity(level, back) instanceof CableBlockEntity cable ? DataWires.networkOf(cable) : null;
        if (network == null) {
            return;
        }
        final String named = name.get();
        if (named == null || named.isEmpty()) {
            rename(freeName(level, network));
        }
        ShopTerminals.of(level).publish(worldPosition.asLong(), network, level.getGameTime());
    }

    /* The first name no other terminal of the network has: terminal, terminal 2, terminal 3... */
    private String freeName(final ServerLevel level, final NetworkUuid on) {
        final ShopTerminals terminals = ShopTerminals.of(level);
        String candidate = FIRST_NAME;
        for (int n = 2; terminals.named(on, candidate) != null && n < 1000; n++) {
            candidate = FIRST_NAME + " " + n;
        }
        return candidate;
    }
}
