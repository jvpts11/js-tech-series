/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.IciLinks;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Interdimensional Communication Interface (computers/docs/design/internet.md): a gateway in the Overworld dials a
 * network in the Nether by its name, the Nether gateway's free interdimensional port answers, and the two networks are
 * federated in both dimensions with the link's lag; an address nothing answers to is no link, and unlinking ends it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class IciGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos GATEWAY = new BlockPos(4, 2, 1);
    private static final BlockPos CABLE = new BlockPos(6, 2, 1);
    private static final BlockPos MAINFRAME = new BlockPos(7, 2, 1);
    /* How far above the Nether's floor the far place is built, in its own cleared box. */
    private static final int NETHER_Y = 100;
    private static final int BOX = 12;
    private static final int BOX_HEIGHT = 6;

    private IciGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void aLink_federatesNetworksInTwoDimensionsUntilUnlinked(final GameTestHelper helper) {
        final WanGatewayBlockEntity near = iciGateway(helper);
        TestCables.lay(helper, CABLE, ComputingModule.HBW_CABLE);
        final MainframeBlockEntity nearMainframe = TestWorldBuilder.forGameTest(helper)
                .placeMainframeWithSystem(MAINFRAME, TestWorldBuilder.NETWORK_OS);
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "the server has a Nether");
        final BlockPos base = new BlockPos(helper.absolutePos(BlockPos.ZERO).getX(), NETHER_Y,
                helper.absolutePos(BlockPos.ZERO).getZ());
        final List<ChunkPos> forced = force(nether, base);
        final TestWorldBuilder there = TestWorldBuilder.at(nether, base);
        final WanGatewayBlockEntity far = farGateway(nether, there);
        there.setBlock(CABLE, ComputingModule.HBW_CABLE);
        final MainframeBlockEntity farMainframe = there.placeMainframeWithSystem(MAINFRAME,
                TestWorldBuilder.NETWORK_OS);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(nearMainframe.ownsANetwork() && farMainframe.ownsANetwork()
                        && near.networkUuid() != null && far.networkUuid() != null, "both places run networks"))
                .thenExecute(() -> {
                    NetworkNames.name(helper.getLevel().getServer(), far.networkUuid(), "Nether Works");
                    near.setIciTarget(1, "nowhere-at-all.com");
                })
                .thenWaitUntil(() -> helper.assertTrue(near.links().state(1) == WanGatewayBlockEntity.LINE_NO_LINK
                        && said(near).contains("Nothing answers"), "an address nothing answers to is no link; got "
                        + said(near)))
                // Dialled by the domain its name gives it: a world kept from an earlier run may hold the name already.
                .thenExecute(() -> near.setIciTarget(1, NetworkDns.zone(helper.getLevel().getServer(),
                        far.networkUuid())))
                .thenWaitUntil(() -> helper.assertTrue(path(helper.getLevel(), near, far).isPresent()
                                && path(nether, far, near).isPresent(),
                        "dialled by its name, the Nether network is federated in both dimensions; near "
                                + near.links().state(1) + " " + said(near)))
                .thenExecute(() -> {
                    helper.assertValueEqual(path(helper.getLevel(), near, far).orElseThrow().lagTicks(),
                            IciLinks.LAG_TICKS, "a call across the link waits its lag");
                    helper.assertValueEqual(far.links().state(1), WanGatewayBlockEntity.LINE_UP,
                            "the Nether gateway's free port answers and is up");
                    helper.assertTrue(said(far).contains("Dialled by"), "and says who dialled it; got " + said(far));
                    near.setIciTarget(1, "");
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper.getLevel(), near, far).isEmpty()
                                && path(nether, far, near).isEmpty(),
                        "unlinked, the federation ends in both dimensions"))
                .thenExecute(() -> forced.forEach(chunk -> nether.setChunkForced(chunk.x, chunk.z, false)))
                .thenSucceed();
    }

    // helpers

    /* A running WAN Gateway with BorderLink and an Interdimensional Communication Interface in its first port. */
    private static WanGatewayBlockEntity iciGateway(final GameTestHelper helper) {
        final WanGatewayBlockEntity gateway = NetworkFixtures.formRunningGateway(helper, GATEWAY, Direction.NORTH);
        equip(gateway);
        return gateway;
    }

    /* The same in the Nether, built in its own cleared box with a floor under it. */
    private static WanGatewayBlockEntity farGateway(final ServerLevel nether, final TestWorldBuilder there) {
        for (int x = 0; x < BOX; x++) {
            for (int z = 0; z < BOX; z++) {
                there.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                for (int y = 2; y < BOX_HEIGHT; y++) {
                    there.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                }
            }
        }
        there.setBlock(GATEWAY, ComputingModule.WAN_GATEWAY.get().defaultBlockState()
                .setValue(WanGatewayBlock.FACING, Direction.NORTH));
        ComputingModule.WAN_GATEWAY.get().setPlacedBy(nether, there.absolute(GATEWAY),
                there.getBlockState(GATEWAY), null, ItemStack.EMPTY);
        final WanGatewayBlockEntity gateway = there.blockEntity(GATEWAY, WanGatewayBlockEntity.class);
        TestWorldBuilder.installMainframeBuild(gateway, null);
        gateway.togglePower();
        equip(gateway);
        return gateway;
    }

    private static void equip(final WanGatewayBlockEntity gateway) {
        gateway.getInventory().setStackInSlot(AbstractCabinetComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        gateway.getInventory().setStackInSlot(AbstractCabinetComputerBlockEntity.GPU_SLOTS_START,
                new ItemStack(ComputingModule.ICI_CARD.get()));
        if (!gateway.installOs(TestWorldBuilder.NETWORK_OS)) {
            throw new IllegalStateException("could not install the network system on the gateway");
        }
        gateway.console().install(Programs.BORDERLINK.toString());
    }

    /* Keeps the far box's chunks loaded through the test, as an Anchor Card would. */
    private static List<ChunkPos> force(final ServerLevel nether, final BlockPos base) {
        final ChunkPos from = new ChunkPos(base);
        final ChunkPos to = new ChunkPos(base.offset(BOX, 0, BOX));
        final List<ChunkPos> out = new ArrayList<>();
        for (int x = from.x; x <= to.x; x++) {
            for (int z = from.z; z <= to.z; z++) {
                nether.setChunkForced(x, z, true);
                out.add(new ChunkPos(x, z));
            }
        }
        return out;
    }

    private static Optional<FederationPath> path(final ServerLevel level, final WanGatewayBlockEntity from,
                                                 final WanGatewayBlockEntity to) {
        if (from.networkUuid() == null || to.networkUuid() == null) {
            return Optional.empty();
        }
        return WanFederation.of(level).path(from.networkUuid(), to.networkUuid(), level.getGameTime());
    }

    /* What BorderLink says of the gateway's first port. */
    private static String said(final WanGatewayBlockEntity gateway) {
        return String.join(" | ", gateway.links().iciLines(1).stream().map(Text::english).toList());
    }
}
