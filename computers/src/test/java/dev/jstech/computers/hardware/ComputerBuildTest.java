/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.jstechseries.tier.IndustrialTier;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComputerBuildTest {

    private static MotherboardSpec mtxStandard() {
        return new MotherboardSpec(FormFactor.MTX, HardwareEra.STANDARD, CpuSocketId.LGA_2011, 4,
                Set.of(RamGeneration.DDR3), 24, PcieGeneration.PCIE_3_0, 10, 4);
    }

    private static CpuSpec standardCpu() {
        // 8 cores at 3500 MHz -> 1120 items/tick
        return new CpuSpec(HardwareEra.STANDARD, CpuSocketId.LGA_2011, 8, 3500, 130, false);
    }

    private static RamSpec ddr3() {
        return new RamSpec(HardwareEra.STANDARD, RamGeneration.DDR3, 2048, 15);
    }

    private static GpuSpec standardGpu() {
        return new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 2048, 3072, 250);
    }

    private static CraftingCardSpec craftingCard() {
        return new CraftingCardSpec(HardwareEra.STANDARD, IndustrialTier.T3, PcieGeneration.PCIE_3_0, 1.5, 8, 40);
    }

    private static PsuSpec psu(final int watts) {
        return new PsuSpec(watts, 90);
    }

    private static DiskSpec disk(final StorageTier tier, final long capacityItems, final int tdp) {
        return new DiskSpec(tier, HardwareEra.STANDARD, capacityItems, tdp);
    }

    @Test
    void validBuild_isPowered() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650));
        assertTrue(build.isPowered());
        assertTrue(build.validate().problems().isEmpty());
    }

    @Test
    void validate_isWorkedOutOnce() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650));
        assertSame(build.validate(), build.validate());
    }

    @Test
    void equals_isByEveryPart() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650));
        final ComputerBuild same = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650));
        final ComputerBuild other = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3(), ddr3()), psu(650));
        assertEquals(build, same);
        assertEquals(build.hashCode(), same.hashCode());
        assertNotEquals(build, other);
    }

    @Test
    void noCpu_isNotPowered() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(), List.of(), List.of(ddr3()), psu(650));
        assertFalse(build.validate().valid());
    }

    @Test
    void noRam_isNotPowered() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(), psu(650));
        assertFalse(build.isPowered(), "a computer with no RAM is not a working build");
    }

    @Test
    void tooManyCpus_isNotPowered() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu(), standardCpu(), standardCpu(), standardCpu(), standardCpu()),
                List.of(), List.of(ddr3()), psu(3000));
        assertFalse(build.isPowered());
    }

    @Test
    void wrongSocketCpu_isNotPowered() {
        final CpuSpec sp5Cpu = new CpuSpec(HardwareEra.STANDARD, CpuSocketId.SP5, 8, 3500, 130, false);
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(sp5Cpu), List.of(), List.of(ddr3()), psu(650));
        assertFalse(build.isPowered());
    }

    @Test
    void isa_isTheProcessors() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650));
        assertEquals(Isas.X86_64, build.isa());
    }

    @Test
    void isa_withNoCpu_isNothing() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(), List.of(), List.of(ddr3()), psu(650));
        assertNull(build.isa());
    }

    @Test
    void mixedIsas_isNotPowered() {
        final CpuSpec odd = new CpuSpec(HardwareEra.STANDARD, Isas.X86, CpuSocketId.LGA_2011,
                8, 3500, 130, false);
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu(), odd), List.of(), List.of(ddr3()), psu(650));
        assertFalse(build.isPowered(), "a machine cannot run two instruction sets at once");
    }

    @Test
    void sameIsaTwice_isPowered() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu(), standardCpu()), List.of(), List.of(ddr3()), psu(650));
        assertTrue(build.isPowered());
    }

    @Test
    void agpCardInPcieBoard_isNotPowered() {
        // AGP and PCIe are physically distinct bus families, so an AGP card cannot enter a PCIe slot.
        final GpuSpec agpGpu = new GpuSpec(HardwareEra.LEGACY, PcieGeneration.AGP_8X, 8, 128, 70);
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(agpGpu), List.of(ddr3()), psu(650));
        assertFalse(build.isPowered());
    }

    @Test
    void pcieCardNewerGenerationInPcieBoard_isPowered() {
        // All PCIe generations are cross-compatible, so a PCIe 5.0 card fits a PCIe 3.0 slot.
        final GpuSpec pcie5Gpu = new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 19456, 192000, 750);
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(pcie5Gpu), List.of(ddr3()), psu(2000));
        assertTrue(build.isPowered());
    }

    @Test
    void pcie1CardInPcie3Board_isPowered() {
        // All PCIe generations are cross-compatible, so a PCIe 1.0 card fits a PCIe 3.0 slot.
        final GpuSpec pcie1Gpu = new GpuSpec(HardwareEra.LEGACY, PcieGeneration.PCIE_1_0, 112, 512, 110);
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(pcie1Gpu), List.of(ddr3()), psu(650));
        assertTrue(build.isPowered());
    }

    @Test
    void wrongRamGeneration_isNotPowered() {
        final RamSpec ddr4 = new RamSpec(HardwareEra.ADVANCED, RamGeneration.DDR4, 4096, 20);
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr4), psu(650));
        assertFalse(build.isPowered());
    }

    @Test
    void psuInsufficient_isNotPowered() {
        // 4 x 130W CPU + 250W GPU + 15W RAM = 785W, exceeds a 300W PSU.
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu(), standardCpu(), standardCpu(), standardCpu()),
                List.of(standardGpu()), List.of(ddr3()), psu(300));
        assertFalse(build.isPowered());
    }

    @Test
    void autoScalingPsuBelowDraw_isPowered() {
        /*
         * 4 x 130W CPU + 250W GPU + 15W RAM = 785W draw, far above the nominal 1W wattage, but an
         * auto-scaling PSU dimensions itself to the draw and always satisfies it.
         */
        final PsuSpec alienPsu = new PsuSpec(1, 100, true);
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu(), standardCpu(), standardCpu(), standardCpu()),
                List.of(standardGpu()), List.of(ddr3()), alienPsu);
        assertTrue(build.isPowered(), "an auto-scaling PSU always satisfies the power draw");
        assertTrue(build.validate().problems().isEmpty());
    }

    @Test
    void fixedPsuBelowDraw_isNotPowered() {
        // Same heavy build on a conventional fixed-wattage PSU below the draw must still fail.
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu(), standardCpu(), standardCpu(), standardCpu()),
                List.of(standardGpu()), List.of(ddr3()), psu(300));
        assertFalse(build.isPowered());
    }

    @Test
    void totalCapacity_sumsCpus() {
        // Two CPUs at 1120 each = 2240.
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu(), standardCpu()), List.of(), List.of(ddr3()), psu(650));
        assertEquals(2240L, build.totalCapacity());
    }

    @Test
    void parallelQueues_oneBasePlusOnePerGpu() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(standardGpu(), standardGpu()), List.of(ddr3()), psu(1000));
        assertEquals(3, build.parallelQueues());
    }

    @Test
    void parallelQueues_noGpu_isOne() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650));
        assertEquals(1, build.parallelQueues());
    }

    @Test
    void parallelQueues_countsOnlyGpus_andMatchesGpusAccessor() {
        /*
         * Two GPUs plus a non-GPU card (a Crafting Card): only the GPUs add parallel queues,
         * and the count must agree with the typed gpus() accessor, a single GPU-detection path.
         */
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()),
                List.of(standardGpu(), craftingCard(), standardGpu()),
                List.of(ddr3()), psu(1000));
        assertEquals(2, build.gpus().size());
        assertEquals(1 + build.gpus().size(), build.parallelQueues());
        assertEquals(3, build.parallelQueues(), "a non-GPU card must not add a parallel queue");
    }

    @Test
    void ramBuffer_sumsModules() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3(), ddr3(), ddr3()), psu(650));
        assertEquals(6144L, build.ramBuffer());
    }

    @Test
    void bestRamLatencyTicks_returnsMinAcrossModules() {
        // DDR3 = 1 tick; mixing a slower EDO (4) and a faster DDR3 (1) yields 1.
        final RamSpec edo = new RamSpec(HardwareEra.VINTAGE, RamGeneration.EDO, 4, 2);
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(edo, ddr3()), psu(650));
        assertEquals(1, build.bestRamLatencyTicks());
    }

    @Test
    void bestRamLatencyTicks_singleSlowModule() {
        final RamSpec simm = new RamSpec(HardwareEra.VINTAGE, RamGeneration.SIMM, 1, 1);
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(simm), psu(650));
        assertEquals(5, build.bestRamLatencyTicks());
    }

    @Test
    void bestRamLatencyTicks_noRam_returnsZero() {
        // An empty RAM list is an invalid build, but bestRamLatencyTicks must not throw.
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(), psu(650));
        assertEquals(0, build.bestRamLatencyTicks());
    }

    @Test
    void powerDraw_sumsAllComponents() {
        // 130W CPU + 250W GPU + 15W RAM = 395W.
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(standardGpu()), List.of(ddr3()), psu(650));
        assertEquals(395, build.powerDraw());
    }

    @Test
    void disklessConvenienceConstructor_hasNoDisks() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650));
        assertTrue(build.disks().isEmpty());
        assertEquals(0L, build.totalStorageItems());
        assertEquals(0L, build.storageMb());
    }

    @Test
    void totalStorageItems_sumsDisks() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650),
                List.of(disk(StorageTier.HDD, 100_000, 6), disk(StorageTier.SSD, 50_000, 3)));
        assertEquals(150_000L, build.totalStorageItems());
    }

    @Test
    void storageMb_isItemsTimes256() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650),
                List.of(disk(StorageTier.NVME, 1_000, 4)));
        assertEquals(256_000L, build.storageMb());
    }

    @Test
    void powerDraw_includesDisks() {
        // 130W CPU + 15W RAM + (6W + 3W) disks = 154W.
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650),
                List.of(disk(StorageTier.HDD, 100_000, 6), disk(StorageTier.SSD, 50_000, 3)));
        assertEquals(154, build.powerDraw());
    }

    @Test
    void tooManyDisks_isNotPowered() {
        // mtxStandard has 4 disk slots; 5 disks must fail validation.
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650),
                List.of(disk(StorageTier.HDD, 100, 6), disk(StorageTier.HDD, 100, 6),
                        disk(StorageTier.HDD, 100, 6), disk(StorageTier.HDD, 100, 6),
                        disk(StorageTier.HDD, 100, 6)));
        assertFalse(build.isPowered());
    }

    @Test
    void frontDisks_holdDrawAndRunButTakeNoDiskSlot() {
        // Four disks fill mtxStandard's four slots; a fifth in a hot-swap bay takes none of them.
        final List<DiskSpec> slots = List.of(disk(StorageTier.HDD, 100, 6), disk(StorageTier.HDD, 100, 6),
                disk(StorageTier.HDD, 100, 6), disk(StorageTier.HDD, 100, 6));
        final ComputerBuild build = new ComputerBuild(mtxStandard(), List.of(standardCpu()), List.of(),
                List.of(ddr3()), psu(650), slots, List.of(disk(StorageTier.NVME, 1_000, 4)));
        assertTrue(build.isPowered(), "a hot-swap bay's disk takes no disk slot of the board");
        assertEquals(1_400L, build.totalStorageItems());
        assertEquals(130 + 15 + 4 * 6 + 4, build.powerDraw());
        assertEquals(StorageTier.NVME, build.fastestDiskTier());
        assertEquals(5, build.allDisks().size());
        assertEquals(4, build.disks().size());
    }

    @Test
    void allDisks_isTheBoardsAloneWithNoFrontDisk() {
        final List<DiskSpec> slots = List.of(disk(StorageTier.SSD, 50, 3));
        final ComputerBuild build = new ComputerBuild(mtxStandard(), List.of(standardCpu()), List.of(),
                List.of(ddr3()), psu(650), slots);
        assertEquals(slots, build.allDisks());
        assertTrue(build.frontDisks().isEmpty());
    }

    @Test
    void disksWithinSlots_isPowered() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu()), List.of(), List.of(ddr3()), psu(650),
                List.of(disk(StorageTier.NVME, 262_144, 5), disk(StorageTier.SSD, 262_144, 3)));
        assertTrue(build.isPowered());
    }

    @Test
    void constructor_rejectsNullPsu() {
        assertThrows(NullPointerException.class,
                () -> new ComputerBuild(mtxStandard(), List.of(standardCpu()), List.of(), List.of(ddr3()), null));
    }

    /** A chip that carries memory in its package makes a computer with no module in a slot, as Quince's own do. */
    @Test
    void validate_aChipWithMemoryInItsPackage_needsNoModule() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu().withMemory(2048L)), List.of(), List.of(), psu(650));
        assertTrue(build.validate().valid(), "the package's memory is the machine's: " + build.validate().problems());
    }

    @Test
    void ramBuffer_addsThePackagesMemoryToTheModules() {
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu().withMemory(2048L), standardCpu().withMemory(1024L)), List.of(),
                List.of(ddr3()), psu(650));
        assertEquals(3072L, build.packageMemory());
        assertEquals(3072L + 2048L, build.ramBuffer());
    }

    @Test
    void bestRamLatencyTicks_memoryInThePackage_keepsNothingWaiting() {
        final RamSpec simm = new RamSpec(HardwareEra.VINTAGE, RamGeneration.SIMM, 1, 1);
        final ComputerBuild build = new ComputerBuild(mtxStandard(),
                List.of(standardCpu().withMemory(2048L)), List.of(), List.of(simm), psu(650));
        assertEquals(0, build.bestRamLatencyTicks());
    }

    @Test
    void slotFactor_aCardInASlotWiredX8_keepsHalf() {
        final ComputerBuild build = seated(ChipsetSlots.server(PcieGeneration.PCIE_3_0, 1, 1, 0),
                List.of(standardGpu()), List.of(1));
        assertEquals(0.5, build.slotFactor(standardGpu()), 1e-9);
    }

    @Test
    void gpuSlotFactors_twoCardsAlike_eachKeepsWhatItsOwnSlotGives() {
        final ComputerBuild build = seated(ChipsetSlots.server(PcieGeneration.PCIE_3_0, 1, 1, 0),
                List.of(standardGpu(), standardGpu()), List.of(0, 1));
        assertEquals(List.of(1.0, 0.5), build.gpuSlotFactors());
    }

    @Test
    void gpuSlotFactors_twoVideoSlotsBothFull_runBothAtX8() {
        final ComputerBuild build = seated(ChipsetSlots.desktop(PcieGeneration.PCIE_3_0, true, 2, 0),
                List.of(standardGpu(), standardGpu()), List.of(0, 2));
        assertEquals(List.of(0.5, 0.5), build.gpuSlotFactors());
    }

    @Test
    void gpuSlotFactors_theFirstVideoSlotAlone_runsAtX16() {
        final ComputerBuild build = seated(ChipsetSlots.desktop(PcieGeneration.PCIE_3_0, true, 2, 0),
                List.of(standardGpu()), List.of(0));
        assertEquals(List.of(1.0), build.gpuSlotFactors());
    }

    @Test
    void validate_aGraphicsCardInAnX1Slot_isTooWide() {
        final ComputerBuild build = seated(ChipsetSlots.desktop(PcieGeneration.PCIE_3_0, false, 2, 0),
                List.of(standardGpu()), List.of(1));
        assertTrue(build.validate().problems().stream()
                .anyMatch(problem -> problem.english().equals("an X16 card does not go in an X1 slot")),
                () -> "got " + build.validate().problems());
    }

    @Test
    void validate_aGraphicsCardOnARiser_fitsAnX1Slot() {
        final ComputerBuild build = seated(ChipsetSlots.mining(PcieGeneration.PCIE_3_0, 3),
                List.of(standardGpu()), List.of(2));
        assertTrue(build.validate().problems().isEmpty(), () -> "got " + build.validate().problems());
    }

    @Test
    void parallelQueues_twoLinkedCards_takeOneQueue() {
        final GpuSpec gpu = standardGpu().on(Microarchitectures.MAXWELL, "GM200", 1000).linking(GpuLink.SLX);
        final MotherboardSpec board = MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.STANDARD,
                CpuSocketId.LGA_2011, 1, Set.of(RamGeneration.DDR3), 4, 2,
                ChipsetSlots.server(PcieGeneration.PCIE_3_0, 2, 0, 0));
        final ComputerBuild linked = new ComputerBuild(board, List.of(standardCpu()), List.of(gpu, gpu),
                List.of(ddr3()), psu(1200), List.of(), List.of(), List.of(0, 1),
                new GpuBridgeSpec(GpuLink.SLX, 2, false));
        final ComputerBuild apart = new ComputerBuild(board, List.of(standardCpu()), List.of(gpu, gpu),
                List.of(ddr3()), psu(1200), List.of(), List.of(), List.of(0, 1));

        assertEquals(2, linked.parallelQueues());
        assertEquals(3, apart.parallelQueues());
        assertEquals(Math.round(gpu.power() * 1.8), linked.graphics().getFirst().power());
    }

    private static ComputerBuild seated(final ExpansionSlotGroup[] groups, final List<IExpansionCardSpec> cards,
                                        final List<Integer> seats) {
        final MotherboardSpec board = MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.STANDARD,
                CpuSocketId.LGA_2011, 1, Set.of(RamGeneration.DDR3), 4, 2, groups);
        return new ComputerBuild(board, List.of(standardCpu()), cards, List.of(ddr3()), psu(1200), List.of(),
                List.of(), seats);
    }
}
