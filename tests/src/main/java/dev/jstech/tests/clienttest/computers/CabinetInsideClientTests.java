/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * What an open cabinet shows inside (computers/docs/design/computers.md): every Mainframe and WAN Gateway with its
 * service panel off, its parts between their cages, plates and cables, and one with nothing in it; and every Floor
 * Server with the parts its own server holds.
 */
public final class CabinetInsideClientTests {

    private static final int SETTLE = 6;
    private static final double AROUND = 12.0;
    private static final BlockPos CABINET = new BlockPos(6, 2, 9);
    /* Where the player stands before the open front, and what of the cabinet they look at. */
    private static final BlockPos BEFORE = CABINET.offset(1, 0, -3);
    private static final Vec3 FRONT = new Vec3(0.55, 0.95, 0.35);
    /* Over the Floor Server's front left corner, on a block to stand on. */
    private static final BlockPos OVER = CABINET.offset(-1, 2, -2);
    private static final Vec3 LYING = new Vec3(1.0, 0.4, 0.95);

    private static final List<Kit> MAINFRAMES = List.of(
            new Kit("mainframe", "motherboard_mtx_s_2011", "cpu_integra_servo_2620", "tower_cooler_standard",
                    "ram_ddr3_16384_rdimm", List.of("gpu_tessera_k40", "", "gpu_tessera_k40"), "psu_5500t",
                    List.of("disk_ssd_1t", "disk_ssd_1t", "disk_hdd_4t")),
            new Kit("vintage_mainframe", "motherboard_mtx_vintage", "cpu_integra_pentix_pro_200",
                    "stock_cooler_vintage", "ram_simm_16", List.of("gpu_vga_256"), "psu_300",
                    List.of("disk_vaultis_trench_100m")),
            new Kit("legacy_mainframe", "motherboard_mtx_legacy", "cpu_integra_servo_2800", "stock_cooler_legacy",
                    "ram_ddr_1024", List.of("gpu_radiance_9800_pro", "", "", "gpu_radiance_9800_pro"), "psu_350",
                    List.of("disk_hdd_500g", "disk_hdd_500g")),
            new Kit("transition_mainframe", "motherboard_mtx_t", "cpu_integra_servo_5450", "stock_cooler_transition",
                    "ram_ddr2_4096_rdimm", List.of("gpu_radiance_hd_4670", "", "gpu_radiance_hd_4670"), "psu_1200p",
                    List.of("disk_hdd_1t", "disk_hdd_1t", "disk_ssd_500g")),
            new Kit("advanced_mainframe", "motherboard_mtx_a_sp5", "cpu_velocion_epic_9654", "tower_cooler_advanced",
                    "ram_ddr5_65536_rdimm", List.of("gpu_tessera_a100", "gpu_tessera_a100", "", "",
                            "optical_network_card"), "psu_5500t",
                    List.of("disk_nvme_4t", "disk_ssd_4t", "disk_hdd_20t", "disk_hdd_20t")),
            new Kit("exa_mainframe", "motherboard_mtx_exa_quad_sp7", "cpu_velocion_epic_9996", "tower_cooler_exa",
                    "ram_ddr6_262144_rdimm", List.of("gpu_tessera_n200", "gpu_tessera_n200"), "psu_12000t",
                    List.of("disk_nvme_64t", "disk_ssd_16t", "disk_hdd_100t")),
            new Kit("wan_gateway", "motherboard_mtx_s_2011", "cpu_integra_servo_2620", "tower_cooler_standard",
                    "ram_ddr3_16384_rdimm", List.of("optical_network_card"), "psu_650g",
                    List.of("disk_ssd_1t", "disk_hdd_4t")),
            Kit.empty("starflare_mainframe"), Kit.empty("hyperdome_mainframe"), Kit.empty("hyperdome_2_mainframe"),
            Kit.empty("quince_mainframe_standard"));
    private static final List<Kit> FLOOR_SERVERS = List.of(
            new Kit("floor_server", "motherboard_eeb_s_2011", "cpu_integra_servo_2620", "", "ram_ddr3_16384_rdimm",
                    List.of("gpu_tessera_k40", "", "", "optical_network_card"), "psu_1200p", List.of()),
            new Kit("floor_server_legacy", "motherboard_eatx_legacy_604", "cpu_integra_servo_2800", "",
                    "ram_ddr_1024", List.of("gpu_radiance_9800_pro"), "psu_500b", List.of()),
            new Kit("floor_server_transition", "motherboard_eeb_t_1366", "cpu_integra_servo_5570", "",
                    "ram_ddr3_4096", List.of("gpu_radiance_hd_4670"), "psu_1200p", List.of()),
            new Kit("floor_server_advanced", "motherboard_eeb_a_sp5", "cpu_velocion_epic_9654", "",
                    "ram_ddr5_65536_rdimm", List.of("gpu_tessera_a100", "", "", "optical_network_card"), "psu_1600p",
                    List.of()),
            new Kit("floor_server_exa", "motherboard_eeb_exa_dual_sp7", "cpu_velocion_epic_9996", "",
                    "ram_ddr6_262144_rdimm", List.of("gpu_tessera_n200", "", "", "gpu_tessera_n200"), "psu_3000p",
                    List.of()),
            new Kit("sun_enterprise_450", "sun_board_gigaplane", "cpu_sun_ultraspark_ii_400", "", "", List.of(),
                    "psu_300", List.of()),
            new Kit("pakard_integrum_rx3600", "pakard_board_zx2", "cpu_integra_itanic_2_9050", "",
                    "ram_ddr2_4096_rdimm", List.of(), "psu_1200p", List.of()));

    private CabinetInsideClientTests() {
    }

    @ClientTest(timeoutTicks = 3000)
    public static void openCabinets_showTheirPartsInTheirPlaces(final ClientTestContext ctx) {
        ctx.thenGive(0).thenTeleport(SETTLE, BEFORE, Direction.SOUTH);
        for (final Kit kit : MAINFRAMES) {
            ctx.thenBuild(0, world -> {
                place(world, block(kit.cabinet()));
                final AbstractCabinetComputerBlockEntity cabinet = world.blockEntity(CABINET,
                        AbstractCabinetComputerBlockEntity.class);
                final IItemHandlerModifiable slots = cabinet.getHardware();
                put(slots, AbstractCabinetComputerBlockEntity.MOTHERBOARD_SLOT, kit.board());
                fill(slots, AbstractCabinetComputerBlockEntity.CPU_SLOTS_START,
                        AbstractCabinetComputerBlockEntity.CPU_SLOTS, kit.cpu());
                fill(slots, AbstractCabinetComputerBlockEntity.COOLER_SLOTS_START,
                        AbstractCabinetComputerBlockEntity.CPU_SLOTS, kit.cooler());
                fill(slots, AbstractCabinetComputerBlockEntity.RAM_SLOTS_START,
                        AbstractCabinetComputerBlockEntity.RAM_SLOTS, kit.ram());
                each(slots, AbstractCabinetComputerBlockEntity.GPU_SLOTS_START, kit.cards());
                put(slots, AbstractCabinetComputerBlockEntity.PSU_SLOT, kit.psu());
                each(slots, AbstractCabinetComputerBlockEntity.DISK_SLOTS_START, kit.disks());
                cabinet.toggleServicePanel();
            })
                    .then(SETTLE, () -> ctx.lookAt(Vec3.atLowerCornerOf(ctx.abs(CABINET)).add(FRONT)))
                    .thenScreenshot(SETTLE, "inside-" + kit.cabinet().replace('_', '-'))
                    .thenBuild(0, CabinetInsideClientTests::clear);
        }
    }

    @ClientTest(timeoutTicks = 2400)
    public static void floorServers_showTheirOwnServersParts(final ClientTestContext ctx) {
        ctx.thenGive(0).thenBuild(0, world -> world.setBlock(OVER.below(), Blocks.GLASS))
                .thenTeleport(SETTLE, OVER, Direction.SOUTH);
        for (final Kit kit : FLOOR_SERVERS) {
            ctx.thenBuild(0, world -> {
                place(world, block(kit.cabinet()));
                final FloorServerBlockEntity floor = world.blockEntity(CABINET, FloorServerBlockEntity.class);
                floor.ensureServer();
                final IItemHandlerModifiable slots = new ServerHardwareHandler(floor.getServers()
                        .getStackInSlot(FloorServerBlockEntity.SERVER_ROW));
                put(slots, ServerHardwareHandler.MOBO, kit.board());
                fill(slots, ServerHardwareHandler.CPU_START, 2, kit.cpu());
                fill(slots, ServerHardwareHandler.RAM_START, ServerHardwareHandler.RAM, kit.ram());
                each(slots, ServerHardwareHandler.GPU_START, kit.cards());
                put(slots, ServerHardwareHandler.PSU, kit.psu());
                floor.serverChanged();
            })
                    .then(SETTLE, () -> ctx.lookAt(Vec3.atLowerCornerOf(ctx.abs(CABINET)).add(LYING)))
                    .thenAssert(0, () -> ctx.mc().level.getBlockEntity(ctx.abs(CABINET))
                                    instanceof FloorServerBlockEntity floor
                                    && id(kit.board()).equals(floor.serverPart(ServerHardwareHandler.MOBO)),
                            "the player sees the board of the " + kit.cabinet())
                    .thenScreenshot(SETTLE, "floor-inside-" + kit.cabinet().replace('_', '-'))
                    .thenBuild(0, CabinetInsideClientTests::clear);
        }
    }

    private static void place(final TestWorldBuilder world, final Block block) {
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
                Direction.NORTH);
        world.setBlock(CABINET, state);
        block.setPlacedBy(world.level(), world.absolute(CABINET), state, null, ItemStack.EMPTY);
    }

    /* The cabinet gone and nothing it held left lying in the next picture. */
    private static void clear(final TestWorldBuilder world) {
        world.level().removeBlock(world.absolute(CABINET), false);
        world.level().getEntitiesOfClass(ItemEntity.class, new AABB(world.absolute(CABINET)).inflate(AROUND))
                .forEach(ItemEntity::discard);
    }

    private static void each(final IItemHandlerModifiable slots, final int from, final List<String> parts) {
        for (int k = 0; k < parts.size(); k++) {
            put(slots, from + k, parts.get(k));
        }
    }

    private static void fill(final IItemHandlerModifiable slots, final int from, final int count, final String part) {
        for (int k = 0; k < count; k++) {
            put(slots, from + k, part);
        }
    }

    private static void put(final IItemHandlerModifiable slots, final int slot, final String part) {
        if (!part.isEmpty()) {
            slots.setStackInSlot(slot, new ItemStack(BuiltInRegistries.ITEM.getOptional(id(part)).orElseThrow(
                    () -> new IllegalArgumentException("no part is called " + part))));
        }
    }

    private static Block block(final String name) {
        return BuiltInRegistries.BLOCK.getOptional(id(name)).orElseThrow(
                () -> new IllegalArgumentException("no cabinet is called " + name));
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /** A cabinet and the parts of its age it is built with, by their ids; an empty name is a place left free. */
    private record Kit(String cabinet, String board, String cpu, String cooler, String ram, List<String> cards,
                       String psu, List<String> disks) {

        static Kit empty(final String cabinet) {
            return new Kit(cabinet, "", "", "", "", List.of(), "", List.of());
        }
    }
}
