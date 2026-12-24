/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.SeismicDevices;
import dev.jstech.computers.block.MainframeStructure;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.integration.IBridgeAdapter;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.NetworkBridgeBlockEntity;
import dev.jstech.computers.integration.create.Contraptions;
import dev.jstech.computers.integration.refined.RefinedComputers;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.ItemSecrets;
import dev.jstech.computers.seismic.SeismicMapData;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.ColdkeyData;
import dev.jstech.computers.wireless.KnownWifi;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What is carried arrives whole and tells nobody what it should not: a Seismic Map of the largest square goes through
 * a save, a Coldkey's key and a phone's Wi-Fi passwords never go to a player's game and are still there when an item
 * comes back from one, a result owed to Refined Storage keeps its enchantments, and a contraption takes all of a
 * machine or, while it installs a system, none of it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CarriedThingsGameTests {

    private static final String ARENA = "empty";
    private static final int LARGEST = 256;
    private static final String ADDRESS = "trcaddresswritteninthetest";
    private static final String SECRET = "thekeynobodyelsemayread";
    private static final String PASSWORD = "wifi-password-kept-here";
    private static final String NETWORK = "00000000-0000-0000-0000-00000000c0de";
    private static final BlockPos MAINFRAME = new BlockPos(3, 2, 3);
    private static final BlockPos RACK = new BlockPos(9, 2, 9);
    private static final BlockPos BRIDGE = new BlockPos(3, 2, 3);
    /* The ticks an interface takes to meet the other mod, with room to spare. */
    private static final int MET = 5;

    private CarriedThingsGameTests() {
    }

    /*
     * The map of the largest square is longer than a string of a save may be: it threw as the printer holding it was
     * sent to a player, and a save wrote it empty. A shorter one is saved as every one was before.
     */
    @GameTest(template = ARENA)
    public static void seismicMap_ofAnySquareGoesThroughASaveWhole(final GameTestHelper helper) {
        final HolderLookup.Provider registries = helper.getLevel().registryAccess();
        for (final int side : List.of(32, LARGEST)) {
            final ItemStack map = new ItemStack(SeismicDevices.SEISMIC_MAP.get());
            map.set(ComputingComponents.SEISMIC_MAP.get(), new SeismicMapData("Station 1", -128, -128, side, -64, 320,
                    List.of("minecraft:iron_ore"), "a".repeat(side * side)).encode());
            final ItemStack back = ItemStack.parse(registries, throughASave(map.save(registries)))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(ItemStack.matches(map, back), "a map of " + side + " blocks a side comes back whole");
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void coldkey_tellsNoPlayersGameItsKey(final GameTestHelper helper) {
        final ItemStack coldkey = new ItemStack(ComputingModule.VAULTIS_COLDKEY.get());
        coldkey.set(ComputingComponents.COLDKEY.get(), new ColdkeyData(ADDRESS, SECRET, 5L));
        sentWithout(helper, coldkey, ADDRESS, SECRET);
        final ColdkeyData shown = ItemSecrets.shown(coldkey).get(ComputingComponents.COLDKEY.get());
        helper.assertTrue(shown != null && shown.address().equals(ADDRESS) && shown.key().isEmpty(),
                "nor does an update that carries it as it is saved: " + shown);
        helper.assertTrue(coldkey.get(ComputingComponents.COLDKEY.get()).key().equals(SECRET),
                "and the Coldkey itself still has it");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void phone_tellsNoPlayersGameItsWifiPasswords(final GameTestHelper helper) {
        // Any item stands for the phone: the component is the device's, whichever it is.
        final ItemStack phone = new ItemStack(ComputingModule.VAULTIS_COLDKEY.get());
        phone.set(ComputingComponents.KNOWN_WIFI.get(), List.of(new KnownWifi(NETWORK, PASSWORD),
                new KnownWifi("an-open-one", "")));
        sentWithout(helper, phone, NETWORK, PASSWORD);
        final List<KnownWifi> shown = ItemSecrets.shown(phone).get(ComputingComponents.KNOWN_WIFI.get());
        helper.assertTrue(shown != null && shown.size() == 2 && shown.getFirst().network().equals(NETWORK)
                && shown.getFirst().password().isEmpty(), "nor does an update that carries it as it is saved");
        helper.succeed();
    }

    /* An enchantment is one of the world's registries', so a result that has one is written and read by them. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void refinedInterface_keepsWhatItOwesWithItsEnchantments(final GameTestHelper helper) {
        if (!RefinedComputers.on() || IntegrationBlocks.REFINED_INTERFACE == null) {
            helper.succeed();
            return;
        }
        helper.setBlock(BRIDGE, IntegrationBlocks.REFINED_INTERFACE.get());
        helper.runAfterDelay(MET, () -> {
            final NetworkBridgeBlockEntity bridge = NetworkBridgeBlockEntity.of(helper.getBlockEntity(BRIDGE));
            final IBridgeAdapter adapter = bridge == null ? null : bridge.adapter();
            helper.assertTrue(adapter != null, "the interface met Refined Storage");
            final HolderLookup.Provider registries = helper.getLevel().registryAccess();
            final StorageKey book = StorageKey.of(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(
                    registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 5)));
            final CompoundTag owing = new CompoundTag();
            owing.put("Key", StorageKey.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE),
                    book).getOrThrow());
            owing.putLong("Amount", 3L);
            final ListTag owed = new ListTag();
            owed.add(owing);
            final CompoundTag saved = new CompoundTag();
            saved.put("Owed", owed);
            adapter.load(saved, registries);
            final CompoundTag again = new CompoundTag();
            adapter.save(again, registries);
            helper.assertTrue(again.getList("Owed", Tag.TAG_COMPOUND).equals(owed),
                    "it still owes the three enchanted books: " + again);
            helper.succeed();
        });
    }

    /* Held by its origin alone, a Mainframe installing a system rode off in parts and left the origin behind. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void contraption_takesNoPartOfAMainframeInstallingASystem(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.formRunningMainframe(helper, MAINFRAME,
                Direction.NORTH);
        final ServerLevel level = helper.getLevel();
        final BlockPos part = MainframeStructure.partPositions(mainframe.getBlockPos(), Direction.NORTH).getFirst();
        helper.assertTrue(mayCarry(level, part), "a part of a running Mainframe may ride");
        mainframe.setInstalling(job());
        helper.assertFalse(mayCarry(level, part) || mayCarry(level, mainframe.getBlockPos()),
                "neither it nor its origin while it installs a system");
        mainframe.setInstalling(null);
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void contraption_leavesARackWhoseServerInstallsASystem(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final ServerRackBlockEntity rack = world.placeSeededRack(RACK);
        final ServerLevel level = helper.getLevel();
        final int row = rack.computerSlots().getFirst();
        helper.assertTrue(mayCarry(level, rack.getBlockPos()), "a rack may ride");
        rack.unitHost(row).setInstalling(job());
        helper.assertFalse(mayCarry(level, rack.getBlockPos()), "not while one of its servers installs a system");
        rack.unitHost(row).setInstalling(null);
        helper.succeed();
    }

    /* A contraption that took the terminal's lower half alone lost the terminal as it set it down. */
    @GameTest(template = ARENA)
    public static void contraption_takesBothHalvesOfACryptoShopTerminal(final GameTestHelper helper) {
        final BlockState lower = ComputingModule.CRYPTO_SHOP_TERMINAL.get().defaultBlockState()
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        helper.setBlock(BRIDGE, lower);
        helper.setBlock(BRIDGE.above(), lower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,
                DoubleBlockHalf.UPPER));
        final ServerLevel level = helper.getLevel();
        final BlockPos at = helper.absolutePos(BRIDGE);
        helper.assertTrue(Contraptions.sameMachine(level, at, at.above())
                && Contraptions.sameMachine(level, at.above(), at), "each half holds on to the other");
        helper.assertFalse(Contraptions.sameMachine(level, at, at.north())
                || Contraptions.sameMachine(level, at, at.below()), "and to nothing else beside it");
        helper.succeed();
    }

    /* What a player's game is sent of {@code stack} names {@code shown} and not {@code hidden}; back, it is whole. */
    private static void sentWithout(final GameTestHelper helper, final ItemStack stack, final String shown,
                                    final String hidden) {
        final RegistryFriendlyByteBuf wire = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        try {
            ItemStack.STREAM_CODEC.encode(wire, stack);
            final String sent = wire.toString(StandardCharsets.ISO_8859_1);
            helper.assertTrue(sent.contains(shown), "the game is told what it shows");
            helper.assertFalse(sent.contains(hidden), "and never the secret");
            helper.assertTrue(ItemStack.matches(stack, ItemStack.STREAM_CODEC.decode(wire)),
                    "an item a creative player's game sends back has its secret again");
        } finally {
            wire.release();
        }
    }

    private static boolean mayCarry(final ServerLevel level, final BlockPos pos) {
        return Contraptions.mayCarry(level.getBlockState(pos), level, pos);
    }

    private static OsInstallJob job() {
        return new OsInstallJob(TestWorldBuilder.NETWORK_OS.toString(), -1, OsInstallJob.NO_READER, 10_000, 10_000);
    }

    private static Tag throughASave(final Tag tag) {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            NbtIo.writeAnyTag(tag, new DataOutputStream(out));
            return NbtIo.readAnyTag(new DataInputStream(new ByteArrayInputStream(out.toByteArray())),
                    NbtAccounter.unlimitedHeap());
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
