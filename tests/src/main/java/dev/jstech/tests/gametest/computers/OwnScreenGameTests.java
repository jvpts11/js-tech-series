/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.host.NotebookId;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.knot.IKnotFiles;
import dev.jstech.computers.knot.KnotFolder;
import dev.jstech.computers.knot.KnotHub;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.notebook.NotebookCatalogue;
import dev.jstech.computers.operation.DataHandoff;
import dev.jstech.computers.operation.payload.KnotActionPayload;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.operation.payload.NetworkInteractorPayload;
import dev.jstech.computers.operation.payload.NiGridClickPayload;
import dev.jstech.computers.operation.payload.RequestNetworkInteractorPayload;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.program.KnotAtMachine;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.remote.RemoteAccess;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * What a player does at a computer's screen: the Network Interactor of a far computer works for whoever has it in a
 * window of the near one, and for nobody standing beside them; a notebook goes into no store through its own screen;
 * and Knot leaves on the disk an edit nobody committed.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class OwnScreenGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath("jsc", "debian");
    private static final BlockPos NEAR = new BlockPos(5, 2, 2);
    private static final BlockPos FAR = new BlockPos(5, 2, 3);
    /* Against the computer at NEAR, and a corner away from the one at FAR, which it links to never. */
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos AT_MONITOR = new BlockPos(8, 2, 2);
    /* The first hotbar slot in a desktop's window, after the twenty-seven of the inventory. */
    private static final int HOTBAR = 27;
    private static final StorageKey STONE = StorageKey.of(Items.STONE);
    private static final String FILE = "app/notes.txt";
    private static final String EDITED = "written here and never committed";

    private OwnScreenGameTests() {
    }

    /**
     * A player with a far computer's desktop in a window of the near one is sent what the far one holds and takes
     * things out of it, though the monitor they are at is not linked to it. Another at the same monitor does neither.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void interactor_worksForWhoeverIsAtTheScreenAlone(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, NEAR.west(), ComputingModule.ETHERNET_CABLE);
        TestCables.lay(helper, FAR.west(), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity near = world.placeRunningPersonalComputer(NEAR, FRAMES_XP);
        final PersonalComputerBlockEntity far = world.placeRunningPersonalComputer(FAR, FRAMES_XP);
        world.placeMonitor(MONITOR, Direction.EAST);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(shows(helper, near.hostAddress()), "the monitor is linked"))
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerPlayer player = at(helper, "at-the-screen");
                    final ServerPlayer beside = at(helper, "beside-it");
                    try {
                        helper.assertValueEqual(far.localStore().insert(STONE, 10L), 10L, "the far one's stone");
                        connect(helper, player, near, far);
                        final NiGridClickPayload take = new NiGridClickPayload(far.hostAddress(), monitor(helper),
                                STONE, 4L, NiGridClickPayload.MODE_LOCAL_TO_INV, OperationPriority.DEFAULT);
                        final RequestNetworkInteractorPayload list =
                                new RequestNetworkInteractorPayload(far.hostAddress(), monitor(helper));

                        send(beside, take);
                        send(beside, list);
                        final NetworkInteractorPayload hidden = sent(beside, NetworkInteractorPayload.class);
                        helper.assertTrue(far.localStore().count(STONE) == 10L && (hidden == null
                                || hidden.localItems().isEmpty()), "who only stands there takes and is told nothing");

                        send(player, take);
                        helper.assertTrue(player.getInventory().countItem(Items.STONE) == 4
                                && far.localStore().count(STONE) == 6L, "the one at the screen takes four of them");
                        send(player, list);
                        final NetworkInteractorPayload told = sent(player, NetworkInteractorPayload.class);
                        helper.assertTrue(told != null && told.localItems().stream().anyMatch(entry ->
                                entry.key().equals(STONE) && entry.total() == 6L), "and is told of the six left");
                    } finally {
                        GameTestPlayers.leave(player);
                        GameTestPlayers.leave(beside);
                    }
                })
                .thenSucceed();
    }

    /**
     * A notebook is not put in what its own screen shows, where it would hold itself: not from its slot, nor from
     * another one a number key moved it to, nor off the cursor. Any other notebook is.
     */
    @GameTest(template = ARENA)
    public static void notebook_isNotStoredThroughItsOwnScreen(final GameTestHelper helper) {
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "notebook"));
        final NotebookId id = NotebookId.random();
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        final LocalStore store = new LocalStore(List.of(disk), () -> { });
        player.getInventory().setItem(0, notebook(id));
        final DesktopMenu desktop = new DesktopMenu(1, player.getInventory(), IHostAddress.of(id),
                IHostAddress.of(id), FRAMES_XP, "Notebook", 8192, 0);
        player.containerMenu = desktop;
        helper.assertValueEqual(deposit(store, player, DataHandoff.inventory(player, 0)), DataHandoff.Outcome.NOTHING,
                "what is done with it in the hand");

        desktop.clicked(HOTBAR, 1, ClickType.SWAP, player);
        helper.assertTrue(player.getInventory().getItem(0).isEmpty(), "a number key moves it a slot along");
        helper.assertValueEqual(deposit(store, player, DataHandoff.slot(desktop.getSlot(HOTBAR + 1), player)),
                DataHandoff.Outcome.NOTHING, "what is done with it there");
        helper.assertTrue(player.getInventory().getItem(1).has(ComputingComponents.NOTEBOOK_ID.get()),
                "and it is still there");

        desktop.setCarried(notebook(id));
        helper.assertValueEqual(deposit(store, player, DataHandoff.cursor(player)), DataHandoff.Outcome.NOTHING,
                "what is done with it on the cursor");
        desktop.setCarried(ItemStack.EMPTY);
        helper.assertTrue(store.view().isEmpty(), "the disk holds nothing; it holds " + store.view());

        player.getInventory().setItem(2, notebook(NotebookId.random()));
        helper.assertValueEqual(deposit(store, player, DataHandoff.inventory(player, 2)),
                DataHandoff.Outcome.DEPOSITED, "what is done with another notebook");
        player.containerMenu = player.inventoryMenu;
        DriveVolumes.erase(disk);
        helper.succeed();
    }

    /** A pull that would write over an edit nobody committed is refused, names the file, and leaves it as it was. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void knotPull_leavesAnEditNobodyCommitted(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        final CraftingComputerBlockEntity computer = net.cc();
        world.placeMonitor(MONITOR, Direction.EAST);
        helper.assertTrue(net.rack().unitHost(0).installOs(DEBIAN), "the server takes a system");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(shows(helper, computer.hostAddress())
                        && computer.networkUuid() != null, "the computer is on its network, with a monitor"))
                .thenExecuteAfter(SETTLE, () -> {
                    net.rack().consoleOf(0).install(Programs.KNOT_HUB.toString());
                    final KnotHub hub = net.rack().knotAt(0);
                    hub.create("ada", "app", new KnotHub.Start("", true, false, true, true), 0L);
                    final KnotHub.Repo repo = hub.repo("ada", "app");
                    final String name = FILE.substring(FILE.lastIndexOf('/') + 1);
                    KnotHub.commit(repo.shelf(), KnotFolder.MAIN, Map.of(name, "first"), "ada", 0L, "first");
                    final IKnotFiles files = new KnotAtMachine(computer, helper.getLevel(), "ada").files("app");
                    final KnotFolder folder = KnotFolder.make(files);
                    final String address = "http://" + HostIndex.nodeOf(helper.getLevel(), computer.networkUuid(),
                            net.rack().unitHost(0).nodeUuid()).map(NetworkHosts.Host::hostname).orElse("")
                            + "/ada/app";
                    folder.remote("origin", address);
                    final ServerPlayer player = at(helper, "knot-pull");
                    try {
                        player.containerMenu = desktop(helper, player, computer.hostAddress());
                        final KnotActionPayload pull = new KnotActionPayload(computer.hostAddress(), monitor(helper),
                                KnotActionPayload.PULL, "app", "", "", List.of("origin"));
                        send(player, pull);
                        helper.assertValueEqual(files.read(name), "first", "the first pull brings the file");
                        KnotHub.commit(repo.shelf(), KnotFolder.MAIN, Map.of(name, "committed"), "ada", 1L, "next");
                        files.write(name, EDITED);
                        send(player, pull);
                        final KnotStatePayload answer = sent(player, KnotStatePayload.class);
                        helper.assertTrue(answer != null, "Knot answers");
                        helper.assertTrue(answer.note().english().contains(name), "it names the file; it says "
                                + answer.note().english());
                        helper.assertValueEqual(DiskFilesystem.read(computer.systemDisk(), FILE).orElse(""), EDITED,
                                "the file");
                    } finally {
                        GameTestPlayers.leave(player);
                    }
                })
                .thenSucceed();
    }

    /* A player logged in, with nothing open, standing at the monitor. */
    private static ServerPlayer at(final GameTestHelper helper, final String name) {
        final ServerPlayer player = GameTestPlayers.connected(helper, name);
        final Vec3 place = helper.absoluteVec(Vec3.atBottomCenterOf(AT_MONITOR));
        player.setPos(place.x, place.y, place.z);
        return player;
    }

    /* Opens the near computer's desktop for {@code player}, with the far one's in a window of it. */
    private static void connect(final GameTestHelper helper, final ServerPlayer player,
                                final PersonalComputerBlockEntity near, final PersonalComputerBlockEntity far) {
        helper.assertTrue(RemoteConnect.setAccess(helper.getLevel(), far, new RemoteAccess(true, List.of(), true)),
                "the far computer lets anybody in");
        final RemoteConnect.Outcome session = RemoteConnect.connect(helper.getLevel(), player, near,
                Hosts.addressOf(near), far.hostname(), RemoteProtocol.VNC, true);
        helper.assertTrue(session.refusal() == null, "the session starts; refused with " + session.refusal());
        player.containerMenu = desktop(helper, player, near.hostAddress());
    }

    private static DesktopMenu desktop(final GameTestHelper helper, final ServerPlayer player,
                                       final IHostAddress host) {
        return new DesktopMenu(1, player.getInventory(), monitor(helper), host, FRAMES_XP, "Desk", 8192, 0);
    }

    private static IHostAddress monitor(final GameTestHelper helper) {
        return IHostAddress.of(helper.absolutePos(MONITOR));
    }

    private static boolean shows(final GameTestHelper helper, final IHostAddress machine) {
        return helper.getBlockEntity(MONITOR) instanceof MonitorBlockEntity monitor && monitor.shows(machine);
    }

    private static ItemStack notebook(final NotebookId id) {
        final ItemStack stack = new ItemStack(Notebooks.block(NotebookCatalogue.ALL.getFirst()));
        stack.set(ComputingComponents.NOTEBOOK_ID.get(), id.value());
        return stack;
    }

    private static DataHandoff.Outcome deposit(final LocalStore into, final ServerPlayer player,
                                               final DataHandoff.ISource from) {
        return DataHandoff.intoLocalStore(into, player, from, 1, false);
    }

    /* What {@code player}'s game sends the server, handled at once as this is the server's thread. */
    private static void send(final ServerPlayer player, final CustomPacketPayload payload) {
        player.connection.handleCustomPayload(new ServerboundCustomPayloadPacket(payload));
    }

    /* The last payload of that kind the server sent {@code player}'s game, or null. */
    @Nullable
    private static <P extends CustomPacketPayload> P sent(final ServerPlayer player, final Class<P> kind) {
        final EmbeddedChannel channel = (EmbeddedChannel) player.connection.getConnection().channel();
        // The server sends a tick's packets out at its end; they are let out here, to be read.
        channel.flushOutbound();
        P last = null;
        for (final Object message : channel.outboundMessages()) {
            if (message instanceof ClientboundCustomPayloadPacket packet && kind.isInstance(packet.payload())) {
                last = kind.cast(packet.payload());
            }
        }
        return last;
    }
}
