/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.ServerRouterBlockEntity;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.network.NetworkMapPayloads;
import dev.jstech.core.util.ShortId;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Network Manager's Map: every machine of the network with the place it stands and what it hangs from, the
 * Mainframe at the top, a computer on its cable straight under it, and a rack's servers under the datacenter section
 * their Server Router keeps (computers/docs/design/interface.md).
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NetworkMapGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 3);
    private static final BlockPos CABLE = new BlockPos(2, 2, 3);
    private static final BlockPos ROUTER = new BlockPos(3, 2, 3);
    private static final BlockPos SECTION_CABLE = new BlockPos(4, 2, 3);
    private static final BlockPos RACK = new BlockPos(5, 2, 3);

    private NetworkMapGameTests() {
    }

    /**
     * The Mainframe hangs from nothing; a computer behind a Personal Router, with no optical router on its way, hangs
     * from it, and with no optical router nor Server Router there is no group.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void build_hangsAComputerOnTheCableFromTheMainframe(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = net.mainframe();
        final CraftingComputerBlockEntity pc = net.cc();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null
                        && mainframe.networkUuid().equals(pc.networkUuid()), "the computer joins the network"))
                .thenWaitUntil(() -> helper.assertTrue(node(map(helper, mainframe), pc.getBlockPos()).isPresent(),
                        "the computer is on the Map; it holds " + map(helper, mainframe).nodes()))
                .thenExecute(() -> {
                    final NetworkMapPayload map = map(helper, mainframe);
                    final String main = ShortId.of(mainframe.nodeUuid().asString());
                    final NetworkMapPayload.Node top = node(map, mainframe.getBlockPos()).orElse(null);
                    helper.assertTrue(top != null && top.id().equals(main) && top.parent().isEmpty(),
                            "the Mainframe is at the top, hanging from nothing; got " + top);
                    final NetworkMapPayload.Node computer = node(map, pc.getBlockPos()).orElseThrow();
                    helper.assertValueEqual(computer.parent(), main, "the computer hangs from the Mainframe");
                    helper.assertTrue(computer.state() != NetworkMapPayload.STATE_OFF, "and shows as running");
                    helper.assertTrue(map.groups().isEmpty(), "with no router there is no group; got "
                            + map.groups());
                })
                .thenSucceed();
    }

    /** A rack's server hangs from its datacenter section, a group named A under the Mainframe. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void build_hangsARacksServerFromItsDatacenterSection(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = datacenter(helper);
        final ServerRouterBlockEntity router = routerAt(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.isRunning() && mainframe.networkUuid() != null
                        && !router.sections().isEmpty(), "the section stands on a running network"))
                .thenWaitUntil(() -> helper.assertTrue(node(map(helper, mainframe), rackAt(helper).getBlockPos())
                        .isPresent(), "the rack's server is on the Map; it holds " + map(helper, mainframe).nodes()))
                .thenExecute(() -> {
                    final NetworkMapPayload map = map(helper, mainframe);
                    final String main = ShortId.of(mainframe.nodeUuid().asString());
                    final NetworkMapPayload.Node server = node(map, rackAt(helper).getBlockPos()).orElseThrow();
                    final NetworkMapPayload.Group section = map.groups().stream()
                            .filter(group -> group.id().equals(server.parent())).findFirst().orElse(null);
                    helper.assertTrue(section != null, "the server hangs from a group; its parent is "
                            + server.parent() + ", the groups " + map.groups());
                    helper.assertTrue(section.kind() == NetworkMapPayload.GROUP_SECTION && "A".equals(section.name()),
                            "a datacenter section, named A; got " + section);
                    helper.assertValueEqual(section.parent(), main, "which hangs from the Mainframe");
                    helper.assertValueEqual(section.pos(), helper.absolutePos(ROUTER).asLong(),
                            "standing where its router stands");
                })
                .thenSucceed();
    }

    private static NetworkMapPayload map(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkMapPayloads.build(helper.getLevel(), mainframe);
    }

    private static Optional<NetworkMapPayload.Node> node(final NetworkMapPayload map, final BlockPos at) {
        return map.nodes().stream().filter(node -> node.pos() == at.asLong()).findFirst();
    }

    /* A running Mainframe, a Standard Server Router uplinked to it, and a rack with one server east of the router. */
    private static MainframeBlockEntity datacenter(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE, ComputingModule.HBW_CABLE);
        helper.setBlock(ROUTER, ComputingModule.SERVER_ROUTER.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.WEST)); // its front, the input, meets the cable
        TestCables.lay(helper, SECTION_CABLE, ComputingModule.HBW_CABLE);
        helper.setBlock(RACK, ComputingModule.SERVER_RACK.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)); // its rear meets the section cable
        TestWorldBuilder.mountDefaultServer(rackAt(helper), 0);
        return mainframe;
    }

    private static ServerRouterBlockEntity routerAt(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(ROUTER) instanceof ServerRouterBlockEntity router)) {
            throw new IllegalStateException("no Server Router at " + ROUTER);
        }
        return router;
    }

    private static ServerRackBlockEntity rackAt(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no rack at " + RACK);
        }
        return rack;
    }
}
