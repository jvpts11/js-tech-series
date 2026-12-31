/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.FrontArea;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.IoModuleLayout;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.media.EjectButton;
import dev.jstech.computers.os.media.IDriveFront;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.Coldkeys;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.content.IStandingParts;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The front of a Mainframe's I/O Module, in every style of Mainframe: each of its parts is drawn where a click works
 * it, and works as on a small computer's case. The eject button opens and closes its drive's tray and the bezel round
 * it does not, a disc goes on the open tray and comes off it, a stick plugs into the port it is clicked on, a disk
 * slides into the hot-swap bay, and what stands out of the front is looked at and worked where it stands.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class IoModuleFrontGameTests {

    private static final String ARENA = "wan";
    private static final BlockPos MAINFRAME = new BlockPos(7, 1, 4);
    private static final BlockPos ALONE = new BlockPos(7, 1, 5);
    private static final Direction FACING = Direction.NORTH;
    private static final int SETTLE = 4;
    private static final StorageKey DIAMOND = StorageKey.of(Items.DIAMOND);
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ubuntu");
    /* The model is drawn sixteen pixels a block, its middle at 0 across, and it is two blocks tall. */
    private static final double TO_SIXTY_FOURTHS = 4.0;
    private static final double HALF_A_BLOCK = 8.0;
    private static final double TALL = 32.0;

    private IoModuleFrontGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void everyPartOfEveryStyle_answersItsClick(final GameTestHelper helper) {
        final FakePlayer player = player(helper);
        Direction facing = FACING;
        try {
            for (final MainframeStyle style : MainframeStyle.values()) {
                // Each the next way round, so every way a module faces is worked.
                facing = facing.getClockWise();
                final IoModuleBlockEntity module = place(helper, ALONE, MainframeModuleKind.IO, style, facing,
                        IoModuleBlockEntity.class);
                final IoModuleLayout layout = module.layout();
                for (int bay = 0; bay < IDriveFront.BAYS; bay++) {
                    final BayDriveSpec.Kind kind = module.kind(bay);
                    final String name = "bay " + bay + " of the " + style.path() + " module";
                    if (kind == BayDriveSpec.Kind.HOT_SWAP) {
                        hotSwap(helper, player, module, bay, name);
                    } else if (kind != null) {
                        drive(helper, player, module, bay, name);
                    }
                }
                helper.assertValueEqual(layout.ports().size(), module.ports(), "ports of the " + style.path());
                for (int port = 0; port < module.ports(); port++) {
                    give(player, ComputingModule.USB_FLASH_DRIVE.get());
                    click(helper, module, player, layout.ports().get(port).middleX(),
                            layout.ports().get(port).middleY());
                    helper.assertTrue(module.stick(port).is(ComputingModule.USB_FLASH_DRIVE.get()),
                            "a stick plugs into port " + port + " of the " + style.path() + " module");
                }
            }
        } finally {
            player.setShiftKeyDown(false);
            player.getInventory().clearContent();
        }
        helper.succeed();
    }

    /** The bezels, the sockets and the peripheral port are where the module's model draws them, in every style. */
    @GameTest(template = ARENA)
    public static void model_drawsEachPartWhereItIsWorked(final GameTestHelper helper) {
        for (final MainframeStyle style : MainframeStyle.values()) {
            final IoModuleLayout layout = IoModuleLayout.of(style);
            for (final JsonElement one : bones(style)) {
                final JsonObject bone = one.getAsJsonObject();
                final String name = bone.get("name").getAsString();
                if (name.matches("bay\\d_drive")) {
                    final FrontArea bezel = layout.bays().get(name.charAt(3) - '1');
                    helper.assertTrue(cubes(bone).contains(bezel), "the " + style.path() + " module's " + name
                            + " is drawn at " + cubes(bone) + ", worked at " + bezel);
                } else if (name.matches("usb_\\d")) {
                    final FrontArea socket = layout.ports().get(name.charAt(4) - '0');
                    final JsonArray pivot = bone.getAsJsonArray("pivot");
                    final double x = (pivot.get(0).getAsDouble() + HALF_A_BLOCK) * TO_SIXTY_FOURTHS;
                    final double y = (TALL - pivot.get(1).getAsDouble()) * TO_SIXTY_FOURTHS;
                    helper.assertTrue(x == socket.middleX() && y == socket.middleY(), "the " + style.path()
                            + " module's stick " + name + " is drawn at " + x + ", " + y + ", its socket " + socket);
                }
            }
        }
        helper.succeed();
    }

    /** An open tray and a stick stand out of the module's upper block, and a click on each works it there. */
    @GameTest(template = ARENA)
    public static void whatStandsOut_isAimedAtAndWorkedWhereItStands(final GameTestHelper helper) {
        final FakePlayer player = player(helper);
        final IoModuleBlockEntity module = place(helper, ALONE, MainframeModuleKind.IO, MainframeStyle.TRANSITION,
                Direction.WEST, IoModuleBlockEntity.class);
        try {
            helper.assertTrue(standing(helper, module, module.top()).isEmpty(), "nothing stands out at rest");
            module.tray(1).press(helper.getLevel(), module.at());
            module.insert(IDriveFront.portSlot(3), new ItemStack(ComputingModule.USB_FLASH_DRIVE.get()));
            helper.assertValueEqual(standing(helper, module, module.top()).size(), 2, "the tray and the stick out");
            for (final BlockPos back : List.of(module.at().relative(module.facing().getOpposite()),
                    module.top().relative(module.facing().getOpposite()))) {
                helper.assertTrue(standing(helper, module, back).isEmpty(), "none stands out of a back block");
            }
            give(player, ComputingModule.CD_ROM.get());
            clickPart(helper, module, player, 1);
            helper.assertTrue(module.held(1).is(ComputingModule.CD_ROM.get()), "a disc is laid on the tray out there");
            clickPart(helper, module, player, 1);
            helper.assertFalse(module.tray(1).isOpen(), "and the tray, pushed with an empty hand, slides in");
            player.setShiftKeyDown(true);
            clickPart(helper, module, player, 0);
            helper.assertTrue(module.stick(3).isEmpty(), "a sneak-click on the stick pulls it out");
        } finally {
            player.setShiftKeyDown(false);
            player.getInventory().clearContent();
        }
        helper.succeed();
    }

    /** A Coldkey in a port of a Mainframe's module is one of the Mainframe's wallets, by the port it is in. */
    @GameTest(template = ARENA)
    public static void coldkeyInAPort_isAWalletOfTheMainframe(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final IoModuleBlockEntity module = docked(helper, MainframeModuleKind.IO, IoModuleBlockEntity.class);
        helper.runAfterDelay(SETTLE, () -> {
            module.insert(IDriveFront.portSlot(1), new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
            final TeracoinState state = TeracoinState.of(helper.getLevel().getServer());
            final List<WalletFiles.Wallet> wallets = Coldkeys.on(mainframe, state, new SplittableRandom(5));
            helper.assertValueEqual(wallets.stream().map(WalletFiles.Wallet::path).toList(),
                    List.of(Coldkeys.pathOf(2)), "the wallet in USB 2");
            helper.assertValueEqual(ColdkeyItem.data(module.stick(1)).orElseThrow().address(),
                    wallets.getFirst().address(), "the device keeps the address it was given");
            Coldkeys.saw(mainframe, Coldkeys.pathOf(2), Trc.of(7));
            helper.assertValueEqual(ColdkeyItem.data(module.stick(1)).orElseThrow().lastSeen(), Trc.of(7),
                    "and notes the balance it saw there");
            helper.succeed();
        });
    }

    /** While the Mainframe installs from the disc in a drive, neither its button nor the system opens the tray. */
    @GameTest(template = ARENA)
    public static void trayBeingRead_staysIn(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final IoModuleBlockEntity module = docked(helper, MainframeModuleKind.IO, IoModuleBlockEntity.class);
        final FakePlayer player = player(helper);
        helper.runAfterDelay(SETTLE, () -> {
            final ItemStack disc = new ItemStack(ComputingModule.BD_ROM.get());
            MediaItem.setKind(disc, MediaKind.OS_INSTALL);
            MediaItem.setPayload(disc, UBUNTU);
            module.tray(0).press(helper.getLevel(), module.at());
            module.insert(0, disc);
            module.tray(0).press(helper.getLevel(), module.at());
            final MediaVolume volume = module.volume(0);
            helper.assertFalse(module.reading(0), "a disc nobody installs from is not being read");
            mainframe.setInstalling(new OsInstallJob(UBUNTU.toString(), -1, volume.readerPos(), volume.bay(), 900,
                    900));
            helper.assertTrue(module.reading(0), "the disc the Mainframe installs from is");
            clickEject(helper, module, player, 0);
            MachineMedia.of(mainframe, helper.getLevel()).find(volume).eject(helper.getLevel(), player);
            helper.assertFalse(module.tray(0).isOpen(), "and its tray stays in");
            mainframe.setInstalling(null);
            clickEject(helper, module, player, 0);
            helper.assertTrue(module.tray(0).isOpen(), "until the work is done");
            helper.succeed();
        });
    }

    /**
     * A disk of a mirror pulled out of a module leaves the items the mirror holds on the disk that stays, out of the
     * I/O Module's hot-swap bay and out of the Storage Module alike, as one pulled out of the cabinet does.
     */
    @GameTest(template = ARENA)
    public static void disksOfAMirror_leaveAModuleWithoutItsItems(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.formRunningMainframe(helper, MAINFRAME, FACING);
        final IoModuleBlockEntity io = docked(helper, MainframeModuleKind.IO, IoModuleBlockEntity.class);
        final PartsModuleBlockEntity storage = place(helper, MainframeModuleStructure.place(MAINFRAME, FACING,
                MainframeSide.RIGHT, 1), MainframeModuleKind.STORAGE, MainframeStyle.STANDARD, FACING,
                PartsModuleBlockEntity.class);
        final FakePlayer player = player(helper);
        helper.runAfterDelay(SETTLE, () -> {
            try {
                io.insert(1, disk());
                storage.setPart(0, disk());
                storage.setPart(1, disk());
                // The cabinet's own disk is the first, then its modules', the left row's before the right's.
                mirror(helper, mainframe, "md0", "sdb", "sdc");
                final FrontArea bay = io.layout().bays().get(1);
                click(helper, io, player, bay.middleX(), bay.middleY());
                helper.assertTrue(io.held(1).isEmpty(), "the hot-swap bay gives its disk at an empty hand's click");
                assertLeftWithout(helper, mainframe, player);

                io.insert(1, disk());
                helper.assertTrue(MdArrays.stop(mainframe, "md0").ok(), "the mirror of one disk is stopped");
                mirror(helper, mainframe, "md1", "sdb", "sdd");
                player.setShiftKeyDown(true);
                storage.used(ItemStack.EMPTY, storage.getBlockPos(), player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(storage.getBlockPos()), FACING, storage.getBlockPos(),
                                false));
                helper.assertTrue(storage.disk(1).isEmpty(), "the Storage Module gives its last disk");
                assertLeftWithout(helper, mainframe, player);
            } finally {
                player.setShiftKeyDown(false);
                player.getInventory().clearContent();
            }
            helper.succeed();
        });
    }

    /* A mirror of two of the Mainframe's disks, ninety diamonds kept on it. */
    private static void mirror(final GameTestHelper helper, final MainframeBlockEntity mainframe, final String name,
                               final String first, final String second) {
        final MdArrays.Result made = MdArrays.create(mainframe, name, List.of(first, second), 0L);
        helper.assertTrue(made.ok(), "the mirror is made; said " + made.message().english());
        final long there = mainframe.localStore().count(DIAMOND);
        helper.assertValueEqual(mainframe.localStore().insert(DIAMOND, 90L - there), 90L - there, "diamonds kept");
    }

    /* The disk just pulled out into the player's hands holds none of the mirror's items, and the Mainframe has them. */
    private static void assertLeftWithout(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                          final FakePlayer player) {
        ItemStack pulled = ItemStack.EMPTY;
        for (final ItemStack stack : player.getInventory().items) {
            pulled = stack.is(disk().getItem()) ? stack : pulled;
        }
        helper.assertFalse(pulled.isEmpty(), "the disk is in the player's hands");
        helper.assertValueEqual(new LocalStore(List.of(pulled), () -> { }).count(DIAMOND), 0L, "what left with it");
        helper.assertValueEqual(mainframe.localStore().count(DIAMOND), 90L, "what the Mainframe still holds");
        player.getInventory().clearContent();
    }

    /* A drive: its button opens and closes the tray, its bezel does not, and a disc goes on it and comes off. */
    private static void drive(final GameTestHelper helper, final FakePlayer player, final IoModuleBlockEntity module,
                              final int bay, final String name) {
        final FrontArea bezel = module.layout().bays().get(bay);
        click(helper, module, player, bezel.left() + 8, bezel.middleY());
        helper.assertFalse(module.tray(bay).isOpen(), "an empty hand on the bezel opens nothing: " + name);
        clickEject(helper, module, player, bay);
        helper.assertTrue(module.tray(bay).isOpen(), "the eject button opens the tray: " + name);
        final Item disc = module.kind(bay) == BayDriveSpec.Kind.CD ? ComputingModule.CD_ROM.get()
                : module.kind(bay) == BayDriveSpec.Kind.DVD ? ComputingModule.DVD_RW.get()
                : ComputingModule.BD_ROM.get();
        give(player, disc);
        click(helper, module, player, bezel.left() + 8, bezel.middleY());
        helper.assertTrue(module.held(bay).is(disc) && player.getMainHandItem().isEmpty(), "takes a disc: " + name);
        player.setShiftKeyDown(true);
        click(helper, module, player, bezel.left() + 8, bezel.middleY());
        player.setShiftKeyDown(false);
        helper.assertTrue(module.held(bay).isEmpty() && player.getInventory().contains(new ItemStack(disc)),
                "and gives it back to a sneak-click: " + name);
        player.getInventory().clearContent();
        clickEject(helper, module, player, bay);
        helper.assertFalse(module.tray(bay).isOpen(), "and the button closes it: " + name);
    }

    /* A hot-swap bay: a disk slides in with a click and comes out with a click of the empty hand. */
    private static void hotSwap(final GameTestHelper helper, final FakePlayer player, final IoModuleBlockEntity module,
                                final int bay, final String name) {
        final FrontArea bezel = module.layout().bays().get(bay);
        player.setItemInHand(InteractionHand.MAIN_HAND, disk());
        click(helper, module, player, bezel.middleX(), bezel.middleY());
        helper.assertTrue(module.held(bay).is(disk().getItem()) && player.getMainHandItem().isEmpty(),
                "a disk slides in: " + name);
        click(helper, module, player, bezel.middleX(), bezel.middleY());
        helper.assertTrue(module.held(bay).isEmpty() && player.getInventory().contains(disk()),
                "and out: " + name);
        player.getInventory().clearContent();
    }

    private static ItemStack disk() {
        return new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500));
    }

    private static void give(final FakePlayer player, final Item item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
    }

    private static void clickEject(final GameTestHelper helper, final IoModuleBlockEntity module,
                                   final FakePlayer player, final int bay) {
        final EjectButton button = module.layout().ejectButton(bay, module.kind(bay));
        click(helper, module, player, (button.left() + button.right()) / 2.0,
                (button.top() + button.bottom()) / 2.0);
    }

    /* Clicks the module's front at (x, y), as its layout counts, on whichever of its two blocks lies there. */
    private static void click(final GameTestHelper helper, final IoModuleBlockEntity module, final FakePlayer player,
                              final double x, final double y) {
        final BlockPos at = y < EjectButton.FRONT ? module.top() : module.at();
        final double down = y < EjectButton.FRONT ? y : y - EjectButton.FRONT;
        final Direction front = module.facing();
        final Direction right = front.getCounterClockWise();
        final double across = x / EjectButton.FRONT;
        final double fromLow = right.getAxisDirection() == Direction.AxisDirection.POSITIVE ? across : 1.0 - across;
        final double hx = right.getAxis() == Direction.Axis.X ? fromLow : front.getStepX() > 0 ? 1.0 : 0.0;
        final double hz = right.getAxis() == Direction.Axis.Z ? fromLow : front.getStepZ() > 0 ? 1.0 : 0.0;
        use(helper, player, at, new Vec3(at.getX() + hx, at.getY() + 1.0 - down / EjectButton.FRONT, at.getZ() + hz),
                front);
    }

    /* Clicks the {@code n}th part standing out of the module, at its middle: its sticks come before its trays. */
    private static void clickPart(final GameTestHelper helper, final IoModuleBlockEntity module,
                                  final FakePlayer player, final int n) {
        final Vec3 middle = standing(helper, module, module.top()).get(n).getCenter();
        use(helper, player, module.top(), middle.add(Vec3.atLowerCornerOf(module.top())), module.facing());
    }

    private static void use(final GameTestHelper helper, final FakePlayer player, final BlockPos at, final Vec3 where,
                            final Direction face) {
        // Counted from the arena's corner: the game's own way back to it answers half a turn round.
        helper.useBlock(at.subtract(helper.absolutePos(BlockPos.ZERO)), player,
                new BlockHitResult(where, face, at, false));
    }

    private static List<AABB> standing(final GameTestHelper helper, final IoModuleBlockEntity module,
                                       final BlockPos at) {
        final BlockState state = helper.getLevel().getBlockState(at);
        return state.getBlock() instanceof IStandingParts parts ? parts.standingParts(state, helper.getLevel(), at)
                : List.of();
    }

    /* The Standard module of that kind on the Mainframe's left. */
    private static <T> T docked(final GameTestHelper helper, final MainframeModuleKind kind, final Class<T> type) {
        return place(helper, MainframeModuleStructure.place(MAINFRAME, FACING, MainframeSide.LEFT, 1), kind,
                MainframeStyle.STANDARD, FACING, type);
    }

    /* The module of that kind and style raised whole at {@code at}, facing {@code facing}. */
    private static <T> T place(final GameTestHelper helper, final BlockPos at, final MainframeModuleKind kind,
                               final MainframeStyle style, final Direction facing, final Class<T> type) {
        final MainframeModuleBlock block = MainframeModules.block(kind, style);
        if (block == null) {
            throw new IllegalStateException("no " + kind + " module of " + style);
        }
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
        // One standing there goes first, all four of its blocks with it.
        helper.setBlock(at, Blocks.AIR);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
        if (!type.isInstance(helper.getBlockEntity(at))) {
            throw new IllegalStateException("no module at " + at);
        }
        return type.cast(helper.getBlockEntity(at));
    }

    private static FakePlayer player(final GameTestHelper helper) {
        final FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.getInventory().clearContent();
        player.setShiftKeyDown(false);
        return player;
    }

    /* The bones of the I/O Module's model of that style, as its file has them. */
    private static JsonArray bones(final MainframeStyle style) {
        final String file = "/assets/jsc/geo/" + style.path() + "_io_module.geo.json";
        try (InputStream in = MainframeModules.class.getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalStateException("no " + file);
            }
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject()
                    .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
        } catch (final IOException unreadable) {
            throw new UncheckedIOException(unreadable);
        }
    }

    /* What each cube of a bone covers of the front, as the layout counts it. */
    private static List<FrontArea> cubes(final JsonObject bone) {
        final List<FrontArea> out = new ArrayList<>();
        for (final JsonElement cube : bone.getAsJsonArray("cubes")) {
            final JsonArray origin = cube.getAsJsonObject().getAsJsonArray("origin");
            final JsonArray size = cube.getAsJsonObject().getAsJsonArray("size");
            final double left = (origin.get(0).getAsDouble() + HALF_A_BLOCK) * TO_SIXTY_FOURTHS;
            final double bottom = (TALL - origin.get(1).getAsDouble()) * TO_SIXTY_FOURTHS;
            out.add(new FrontArea((int) Math.round(left),
                    (int) Math.round(bottom - size.get(1).getAsDouble() * TO_SIXTY_FOURTHS),
                    (int) Math.round(left + size.get(0).getAsDouble() * TO_SIXTY_FOURTHS), (int) Math.round(bottom)));
        }
        return out;
    }
}
