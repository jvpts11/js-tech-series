/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.block.ImmersionTankStructure;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.ImmersionTankScreen;
import dev.jstech.computers.client.ServerAssemblyScreen;
import dev.jstech.computers.client.ServerRackScreen;
import dev.jstech.computers.gui.layout.ServerRackLayout;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.ServerDrivesHandler;
import dev.jstech.computers.plant.ImmersionFluids;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.ServerStacks;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.lwjgl.glfw.GLFW;

/**
 * The Exa's racks on screen (computers/docs/design/servers-and-racks.md): the Immersion Tank's screen with its servers
 * standing in its oil, a storage server's assembly screen with its drive bays past its fans, and an Exa Server Rack's
 * card of a server borrowing from the rack's CXL Memory Pool.
 */
public final class ExaRackClientTests {

    private static final BlockPos TANK = new BlockPos(2, 2, 20);
    private static final BlockPos RACK = new BlockPos(2, 2, 20);
    private static final int SETTLE = 6;
    private static final int SCREEN_WAIT = 60;
    /** How far the player before the tank looks down into it. */
    private static final float LOOK_INTO_THE_TANK = 18F;
    private static final int SERVER_ROW = 0;
    private static final int SWITCH_ROW = 2;
    private static final int POOL_ROW = 3;

    private ExaRackClientTests() {
    }

    @ClientTest(timeoutTicks = 600)
    public static void immersionTank_opensItsScreenWithItsServersInTheOil(final ClientTestContext ctx) {
        ctx.thenGive(0).thenServer(0, level -> {
            final BlockPos origin = raise(ctx, level, ComputingModule.IMMERSION_TANK.get(), TANK);
            if (!(level.getBlockEntity(origin) instanceof ServerRackBlockEntity tank)) {
                throw new ClientTestFailure("no tank at " + origin);
            }
            tank.getServers().setStackInSlot(0, ServerStacks.defaultServer());
            tank.getServers().setStackInSlot(3, ServerStacks.defaultServer());
            final IFluidHandler roof = level.getCapability(Capabilities.FluidHandler.BLOCK,
                    ImmersionTankStructure.at(origin, Direction.SOUTH, 0, 1, 0), Direction.UP);
            if (roof == null || roof.fill(new FluidStack(ImmersionFluids.OIL_FLUID.get(), 14_000),
                    IFluidHandler.FluidAction.EXECUTE) != 14_000) {
                throw new ClientTestFailure("the tank's roof took no oil");
            }
        })
                .thenTeleport(SETTLE, TANK.south(2), Direction.NORTH)
                .thenRightClick(SETTLE, TANK)
                .thenAwaitScreen(ImmersionTankScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE, "immersion-tank")
                .thenAssert(0, () -> ctx.openScreen(ImmersionTankScreen.class) != null,
                        "the tank's screen must open and stay")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** The tank's oil stands as high as there is of it, its servers seen through it. */
    @ClientTest(timeoutTicks = 900)
    public static void immersionTank_showsHowHighItsOilStands(final ClientTestContext ctx) {
        tank(ctx, ImmersionFluids.OIL_FLUID.get(), List.of(2_000, 4_000, 8_000), "oil");
    }

    /** The two-phase fluid boils off the chips of the servers that run, under its cold coil. */
    @ClientTest(timeoutTicks = 900)
    public static void immersionTank_boilsItsTwoPhaseFluid(final ClientTestContext ctx) {
        tank(ctx, ImmersionFluids.TWO_PHASE_FLUID.get(), List.of(14_000), "two-phase");
    }

    @ClientTest(timeoutTicks = 600)
    public static void storageServer_showsItsDriveBaysPastItsFans(final ClientTestContext ctx) {
        final ItemStack server = ServerStacks.defaultStorageServer();
        new ServerDrivesHandler(() -> server, () -> { }).insertItem(0,
                new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)), false);
        ctx.thenGive(0, server)
                .then(SETTLE, () -> ctx.selectHotbar(0))
                .then(2, () -> Objects.requireNonNull(ctx.mc().gameMode, "no game mode")
                        .useItem(ctx.player(), InteractionHand.MAIN_HAND))
                .thenAwaitScreen(ServerAssemblyScreen.class, SCREEN_WAIT)
                .thenAssert(SETTLE, () -> ctx.screen(ServerAssemblyScreen.class).getMenu().driveBays() == 10
                        && ctx.screen(ServerAssemblyScreen.class).getMenu().drivesIn() == 1,
                        "its ten bays, one with the drive it carries")
                .thenScreenshot(0, "storage-server-bays")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    @ClientTest(timeoutTicks = 900)
    public static void exaRack_cardReadsWhatTheServerBorrows(final ClientTestContext ctx) {
        ctx.thenGive(0).thenServer(0, level -> {
            final BlockPos origin = raise(ctx, level, ComputingModule.EXA_SERVER_RACK.get(), RACK);
            if (!(level.getBlockEntity(origin) instanceof ServerRackBlockEntity rack)) {
                throw new ClientTestFailure("no rack at " + origin);
            }
            rack.getServers().setStackInSlot(SERVER_ROW, ServerStacks.defaultServer());
            rack.getServers().setStackInSlot(SWITCH_ROW, new ItemStack(ComputingModule.CXL_SWITCH.get()));
            rack.getServers().setStackInSlot(POOL_ROW, new ItemStack(ComputingModule.CXL_MEMORY_POOL.get()));
            for (final int tray : rack.frontSlotsOf(RackLayout.SlotRole.MODULE).subList(0, 2)) {
                rack.getFrontSlots().insertItem(tray, new ItemStack(ExaModules.RAM_DDR5_49152.get()), false);
            }
            rack.pinCxlReserve(SERVER_ROW, 64L * 1024L, 0);
        })
                .thenTeleport(SETTLE, RACK.south(2), Direction.NORTH)
                .thenRightClick(2 * SETTLE + 20, RACK)
                .thenAwaitScreen(ServerRackScreen.class, SCREEN_WAIT)
                // A click on the server's faceplate puts it on the card, which reads its loans.
                .then(SETTLE, () -> ctx.clickGui(ServerRackLayout.PWR_X - 8, ServerRackLayout.rowY(SERVER_ROW) + 6))
                .thenAssert(SETTLE, () -> ctx.screen(ServerRackScreen.class).getMenu().cxlFigure(SERVER_ROW,
                        AbstractServerHostBlockEntity.CXL_SWITCH) == 1 && ctx.screen(ServerRackScreen.class).getMenu()
                        .cxlFigure(SERVER_ROW, AbstractServerHostBlockEntity.CXL_POOLED_MB) > 0,
                        "the card reads the switch and the memory lent")
                .thenScreenshot(0, "exa-rack-cxl-card")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* {@code block}, facing south at {@code relative}, raised whole as a player's placing raises it. */
    /*
     * A tank with five servers in it, switched on, seen from its front; {@code more} millibuckets of {@code fluid} go
     * in at a time, and the tank is looked at after each.
     */
    private static void tank(final ClientTestContext ctx, final Fluid fluid, final List<Integer> more,
                             final String label) {
        ctx.thenGive(0).thenServer(0, level -> {
            final BlockPos origin = raise(ctx, level, ComputingModule.IMMERSION_TANK.get(), TANK);
            final ImmersionTankBlockEntity tank = tankAt(ctx, level);
            for (final int seat : new int[] {0, 1, 3, 4, 6}) {
                tank.getServers().setStackInSlot(seat, ServerStacks.defaultServer());
                if (!tank.bayPowerOn(seat)) {
                    tank.toggleBayPower(seat);
                }
            }
            final BlockPos eye = origin.south(2);
            ctx.serverPlayer().teleportTo(level, eye.getX() + 0.5, eye.getY(), eye.getZ() + 1.2,
                    Direction.NORTH.toYRot(), LOOK_INTO_THE_TANK);
        });
        int filled = 0;
        for (final int amount : more) {
            filled += amount;
            final int expected = filled;
            ctx.thenServer(SETTLE, level -> {
                final IFluidHandler roof = level.getCapability(Capabilities.FluidHandler.BLOCK,
                        ImmersionTankStructure.at(ctx.origin().offset(TANK), Direction.SOUTH, 0, 1, 0), Direction.UP);
                if (roof == null || roof.fill(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE)
                        != amount) {
                    throw new ClientTestFailure("the tank's roof did not take " + amount + " mB");
                }
            })
                    .thenWaitUntil(() -> ctx.mc().level.getBlockEntity(ctx.origin().offset(TANK)) instanceof
                                    ImmersionTankBlockEntity seen && seen.levelShown() >= 1
                                    && Math.abs(seen.levelShown() - 25 * expected / 16_000) <= 4, SCREEN_WAIT,
                            "the client to see how high the fluid stands")
                    .thenScreenshot(SETTLE * 4, label + "-" + expected);
        }
    }

    private static ImmersionTankBlockEntity tankAt(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.origin().offset(TANK)) instanceof ImmersionTankBlockEntity tank) {
            return tank;
        }
        throw new ClientTestFailure("no tank at " + TANK);
    }

    private static BlockPos raise(final ClientTestContext ctx, final ServerLevel level, final Block block,
                                  final BlockPos relative) {
        final BlockPos origin = ctx.origin().offset(relative);
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
                Direction.SOUTH);
        level.setBlock(origin, state, Block.UPDATE_ALL);
        block.setPlacedBy(level, origin, state, null, ItemStack.EMPTY);
        return origin;
    }
}
