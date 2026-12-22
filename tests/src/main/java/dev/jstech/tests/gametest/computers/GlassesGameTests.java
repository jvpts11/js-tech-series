/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.WearableItems;
import dev.jstech.computers.blockentity.ChargingDockBlockEntity;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.glasses.ArGlassesItem;
import dev.jstech.computers.glasses.Glasses;
import dev.jstech.computers.glasses.GlassesActionPayload;
import dev.jstech.computers.glasses.GlassesMark;
import dev.jstech.computers.glasses.GlassesViewPayload;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.portable.AlertKind;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.remote.RemoteAccess;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.ShortId;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.NeedsMods;
import dev.jstech.tests.testkit.computers.TestPhones;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/**
 * The augmented reality glasses (computers/docs/design/peripherals.md): with a telephone that is on a network carried
 * beside them they show the machines before their wearer, the cable looked at and what the event log warned of; they
 * lead to a machine, open its desktop in the air for as long as they are on and charged, and charge on the Advanced
 * dock.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class GlassesGameTests {

    private static final String ARENA = "empty";
    /* The Mainframe's own cable, with nothing between it and the wearer; and where a computer's monitor stands. */
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    private static final BlockPos MONITOR = TestPhones.COMPUTER.south();
    private static final BlockPos DOCK = new BlockPos(3, 2, 3);
    /* Every slot Curios gives an entity, as one handler: asked by its name, so no class of Curios' is needed. */
    private static final EntityCapability<IItemHandler, Void> CURIOS = EntityCapability.createVoid(
            ResourceLocation.fromNamespaceAndPath("curios", "item_handler"), IItemHandler.class);

    private GlassesGameTests() {
    }

    /** They reach the network through the telephone, and see it: with none carried they are on no network. */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void view_isTheNetworksOnlyWithATelephoneOnIt(final GameTestHelper helper) {
        final TestPhones.Base base = TestPhones.network(helper);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(TestPhones.COMPUTER);
        final ServerPlayer player = wearer(helper);
        helper.assertTrue(view(player).via().isEmpty() && view(player).cards().isEmpty(),
                "with no telephone they are on no network");
        final ItemStack phone = TestPhones.carry(player, PortableItems.QPHONE_X.get());
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 2, 6))));
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(TestPhones.joined(player, phone) && pc.networkUuid() != null, "it is up");
                })
                .thenWaitUntil(() -> {
                    look(helper, player, TestPhones.COMPUTER);
                    final GlassesViewPayload seen = view(player);
                    helper.assertFalse(seen.via().isEmpty(), "through the access point the telephone knows");
                    helper.assertTrue(!seen.cards().isEmpty() && seen.cards().getFirst().aimed()
                            && seen.cards().getFirst().at().equals(pc.getBlockPos()),
                            "the computer looked at comes first, whole; got " + seen.cards());
                    helper.assertTrue(seen.cards().getFirst().name().english().equals(pc.hostname()),
                            "by its name; got " + seen.cards().getFirst().name().english());
                })
                .thenExecute(() -> {
                    look(helper, player, CABLE);
                    final GlassesViewPayload seen = view(player);
                    helper.assertTrue(seen.cables().size() == 1 && !seen.cables().getFirst().network().isEmpty(),
                            "the cable looked at says its network; got " + seen.cables());
                    helper.assertTrue(seen.notice().isEmpty(), "nothing went wrong yet");
                    NetworkEvents.alert(helper.getLevel(), base.mainframe().networkUuid(), EventLevel.WARN,
                            AlertKind.POWER, null, "", Text.literal("the supply is worn"));
                    final Optional<GlassesViewPayload.Notice> notice = view(player).notice();
                    helper.assertTrue(notice.isPresent() && !notice.get().error()
                            && notice.get().text().english().contains("the supply is worn"),
                            "what the log warns of is told; got " + notice);
                })
                .thenSucceed();
    }

    /** Taken off, or flat, they show nothing; worn, their battery goes down with the game's ticks. */
    @GameTest(template = ARENA)
    public static void view_isNothingWhileTheyAreOffOrFlat(final GameTestHelper helper) {
        final ServerPlayer player = wearer(helper);
        final ItemStack glasses = player.getItemBySlot(EquipmentSlot.HEAD);
        helper.assertTrue(Glasses.viewOf(player).isPresent(), "worn, they show");
        ArGlassesItem.setBattery(glasses, 0);
        helper.assertTrue(Glasses.viewOf(player).isEmpty(), "flat, they do not");
        ArGlassesItem.setBattery(glasses, ArGlassesItem.CAPACITY);
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.MAIN_HAND, glasses);
        helper.assertTrue(Glasses.viewOf(player).isEmpty(), "in the hand, neither");
        helper.succeed();
    }

    /** The face slot the mod gives Curios takes them and no helmet, and in it they show with the head left free. */
    @NeedsMods("curios")
    @GameTest(template = ARENA)
    public static void faceSlot_ofCurios_wearsThem(final GameTestHelper helper) {
        // One who came into the world as players do, which is when Curios gives them their slots.
        final ServerPlayer player = joined(helper);
        final IItemHandler slots = player.getCapability(CURIOS);
        helper.assertTrue(slots != null && slots.getSlots() > 0, "Curios gives a player its slots");
        helper.assertTrue(!ItemHandlerHelper.insertItem(slots, new ItemStack(Items.IRON_HELMET), false).isEmpty(),
                "a helmet goes in none of them");
        helper.assertTrue(ItemHandlerHelper.insertItem(slots, new ItemStack(WearableItems.AR_GLASSES.get()), false)
                .isEmpty(), "the glasses go on the face");
        helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && Glasses.viewOf(player).isPresent(),
                "and show from there, the head free for a helmet");
        helper.succeed();
    }

    /** Picked on the Network Manager of a computer the player is at, a machine is where they lead. */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void mark_isTheMachinePickedOnTheNetworkManager(final GameTestHelper helper) {
        final TestPhones.Base base = TestPhones.network(helper);
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(TestPhones.COMPUTER);
        world.placeMonitor(MONITOR, Direction.SOUTH);
        final ServerPlayer player = wearer(helper);
        final ItemStack glasses = player.getItemBySlot(EquipmentSlot.HEAD);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(pc.networkUuid() != null
                        && world.blockEntity(MONITOR, MonitorBlockEntity.class).shows(Hosts.addressOf(pc)),
                        "the computer is on the network, and its monitor shows it"))
                .thenExecute(() -> {
                    final String node = ShortId.of(base.mainframe().nodeUuid().asString());
                    Glasses.act(new GlassesActionPayload(GlassesActionPayload.Action.MARK, node), player,
                            helper.getLevel());
                    helper.assertTrue(glasses.get(ComputingComponents.GLASSES_MARK.get()) == null,
                            "at no computer, nothing is picked");
                    final IHostAddress host = Hosts.addressOf(pc);
                    player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(MONITOR.south())));
                    player.containerMenu = new DesktopMenu(1, player.getInventory(),
                            IHostAddress.of(helper.absolutePos(MONITOR)), host, TestWorldBuilder.DESKTOP_OS,
                            "desktop", 4_096, 512);
                    Glasses.act(new GlassesActionPayload(GlassesActionPayload.Action.MARK, node), player,
                            helper.getLevel());
                    final GlassesMark mark = glasses.get(ComputingComponents.GLASSES_MARK.get());
                    helper.assertTrue(mark != null && mark.at().equals(GlobalPos.of(helper.getLevel().dimension(),
                            base.mainframe().getBlockPos())), "they lead to the Mainframe; got " + mark);
                    Glasses.act(new GlassesActionPayload(GlassesActionPayload.Action.UNMARK, ""), player,
                            helper.getLevel());
                    helper.assertTrue(glasses.get(ComputingComponents.GLASSES_MARK.get()) == null, "and let go");
                })
                .thenSucceed();
    }

    /** The desktop looked at opens once its owner allows it, and closes with the glasses off or flat. */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void desktop_opensInTheAirWhileTheyAreOn(final GameTestHelper helper) {
        TestPhones.network(helper);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(TestPhones.COMPUTER);
        final ServerPlayer player = wearer(helper);
        final ItemStack phone = TestPhones.carry(player, PortableItems.QPHONE_X.get());
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 2, 6))));
        final GlassesActionPayload open = new GlassesActionPayload(GlassesActionPayload.Action.DESKTOP, "");
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(TestPhones.joined(player, phone) && pc.networkUuid() != null, "it is up");
                })
                .thenExecuteAfter(10, () -> {
                    look(helper, player, TestPhones.COMPUTER);
                    Glasses.act(open, player, helper.getLevel());
                    helper.assertTrue(RemoteSessions.of(player.getUUID()).isEmpty(),
                            "a computer that takes no sessions stays closed");
                    helper.assertTrue(RemoteConnect.setAccess(helper.getLevel(), pc,
                            new RemoteAccess(true, List.of(), true)), "its owner allows them");
                    Glasses.act(open, player, helper.getLevel());
                    final IHostAddress far = Hosts.addressOf(pc);
                    helper.assertTrue(RemoteSessions.of(player.getUUID()).filter(session -> session.fromGlasses()
                            && session.far().equals(far)).isPresent(), "it opens in the air");
                    helper.assertTrue(RemoteSessions.allows(player, far), "and may be worked on from here");
                    final DesktopMenu menu = new DesktopMenu(1, player.getInventory(), far, far,
                            TestWorldBuilder.DESKTOP_OS, "desktop", 4_096, 512);
                    player.setPos(player.position().add(0.0, 0.0, 20.0));
                    helper.assertTrue(menu.stillValid(player), "however far the wearer walks");
                    ArGlassesItem.setBattery(player.getItemBySlot(EquipmentSlot.HEAD), 0);
                    helper.assertFalse(menu.stillValid(player), "until they are flat");
                    menu.removed(player);
                    helper.assertTrue(RemoteSessions.of(player.getUUID()).isEmpty(), "closed, its session ends");
                })
                .thenSucceed();
    }

    /** They stand on the Advanced dock alone, and an empty hand takes them back. */
    @GameTest(template = ARENA)
    public static void dock_holdsThemOnlyWhereItChargesWithoutAContact(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "glasses-dock");
        final ItemStack glasses = new ItemStack(WearableItems.AR_GLASSES.get());
        ArGlassesItem.setBattery(glasses, 1_000);
        player.setItemInHand(InteractionHand.MAIN_HAND, glasses);
        helper.setBlock(DOCK, PortableItems.STANDARD_CHARGING_DOCK.get());
        use(helper, player);
        helper.assertTrue(dock(helper).held().isEmpty(), "a stand with a plug has no place for them");
        helper.setBlock(DOCK, PortableItems.ADVANCED_CHARGING_DOCK.get());
        use(helper, player);
        helper.assertTrue(dock(helper).held().getItem() instanceof ArGlassesItem
                && player.getMainHandItem().isEmpty(), "the Advanced dock takes them");
        helper.assertValueEqual(ArGlassesItem.battery(dock(helper).held()), 1_000, "as they were");
        use(helper, player);
        helper.assertTrue(dock(helper).held().isEmpty() && player.getInventory().contains(stack ->
                stack.getItem() instanceof ArGlassesItem), "and an empty hand takes them");
        helper.succeed();
    }

    /* A player with the glasses on, near the access point, looking at nothing yet. */
    private static ServerPlayer wearer(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "glasses-test");
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(WearableItems.AR_GLASSES.get()));
        return player;
    }

    /* A player who joined the server, over a connection that takes whatever any mod sends. */
    private static ServerPlayer joined(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(),
                "glasses-face"), false);
        final ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(),
                cookie.clientInformation());
        final Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        NetworkRegistry.configureMockConnection(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        return player;
    }

    private static GlassesViewPayload view(final ServerPlayer player) {
        return Glasses.viewOf(player).orElseThrow(() -> new GameTestAssertException("the glasses show nothing"));
    }

    private static void look(final GameTestHelper helper, final ServerPlayer player, final BlockPos at) {
        player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(helper.absolutePos(at)));
        // What the game keeps of the frame before, which a look is taken between.
        player.xRotO = player.getXRot();
        player.yRotO = player.getYRot();
        player.yHeadRotO = player.getYHeadRot();
        player.xo = player.getX();
        player.yo = player.getY();
        player.zo = player.getZ();
    }

    private static void use(final GameTestHelper helper, final ServerPlayer player) {
        final BlockPos at = helper.absolutePos(DOCK);
        player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
    }

    private static ChargingDockBlockEntity dock(final GameTestHelper helper) {
        return TestWorldBuilder.forGameTest(helper).blockEntity(DOCK, ChargingDockBlockEntity.class);
    }
}
