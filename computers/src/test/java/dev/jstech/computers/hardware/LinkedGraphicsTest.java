/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class LinkedGraphicsTest {

    private static final GpuBridgeSpec SLX_2 = new GpuBridgeSpec(GpuLink.SLX, 2, false);
    private static final GpuBridgeSpec SLX_3 = new GpuBridgeSpec(GpuLink.SLX, 3, false);

    @Test
    void of_twoCardsOfOneChipOnTheirBridge_giveOnePointEightAndMirrorTheMemory() {
        final LinkedGraphics linked = LinkedGraphics.of(List.of(maxwell("GM200", 6144), maxwell("GM200", 6144)),
                lanes(2, SlotWidth.X8), SLX_2);

        assertNotNull(linked);
        assertEquals(List.of(0, 1), linked.cards());
        assertEquals(1.8, linked.gain(), 1e-9);
        assertEquals(6144, linked.vramMb());
    }

    @Test
    void of_noBridge_linksNone() {
        assertNull(LinkedGraphics.of(List.of(maxwell("GM200", 6144), maxwell("GM200", 6144)),
                lanes(2, SlotWidth.X16), null));
    }

    @Test
    void of_cardsOfTwoChips_linkNone() {
        assertNull(LinkedGraphics.of(List.of(maxwell("GM200", 6144), maxwell("GM204", 4096)),
                lanes(2, SlotWidth.X16), SLX_2));
    }

    @Test
    void of_aCardOnFourLanes_linksNone() {
        assertNull(LinkedGraphics.of(List.of(maxwell("GM200", 6144), maxwell("GM200", 6144)),
                List.of(SlotWidth.X16, SlotWidth.X4), SLX_2));
    }

    @Test
    void of_aTwoWayBridge_linksTheFirstTwoOfThree() {
        final LinkedGraphics linked = LinkedGraphics.of(List.of(maxwell("GM200", 6144), maxwell("GM200", 6144),
                maxwell("GM200", 6144)), lanes(3, SlotWidth.X8), SLX_2);

        assertNotNull(linked);
        assertEquals(List.of(0, 1), linked.cards());
    }

    @Test
    void of_threeCardsOnAThreeWayBridge_giveTwoPointFour() {
        final LinkedGraphics linked = LinkedGraphics.of(List.of(maxwell("GM200", 6144), maxwell("GM200", 6144),
                maxwell("GM200", 6144)), lanes(3, SlotWidth.X8), SLX_3);

        assertNotNull(linked);
        assertEquals(2.4, linked.gain(), 1e-9);
    }

    @Test
    void of_pascal_linksNoMoreThanTwo() {
        final GpuSpec pascal = new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 2560, 8192, 180)
                .on(Microarchitectures.PASCAL, "GP104", 1607).linking(GpuLink.SLX);
        final LinkedGraphics linked = LinkedGraphics.of(List.of(pascal, pascal, pascal), lanes(3, SlotWidth.X8),
                SLX_3);

        assertNotNull(linked);
        assertEquals(2, linked.cards().size());
    }

    @Test
    void of_pascalOnAnOlderBridge_givesLessThanOnTheHighBandwidthOne() {
        final GpuSpec pascal = new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 2560, 8192, 180)
                .on(Microarchitectures.PASCAL, "GP104", 1607).linking(GpuLink.SLX);
        final List<IExpansionCardSpec> pair = List.of(pascal, pascal);
        final LinkedGraphics older = LinkedGraphics.of(pair, lanes(2, SlotWidth.X8), SLX_2);
        final LinkedGraphics wide = LinkedGraphics.of(pair, lanes(2, SlotWidth.X8),
                new GpuBridgeSpec(GpuLink.SLX, 2, true));

        assertNotNull(older);
        assertNotNull(wide);
        assertEquals(1.5, older.gain(), 1e-9);
        assertEquals(1.8, wide.gain(), 1e-9);
    }

    @Test
    void of_evlink_poolsTheMemory() {
        final GpuSpec v100 = new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_3_0, 5120, 32768, 250)
                .on(Microarchitectures.VOLTA, "GV100", 1380).linking(GpuLink.EVLINK);
        final LinkedGraphics linked = LinkedGraphics.of(List.of(v100, v100), lanes(2, SlotWidth.X16),
                new GpuBridgeSpec(GpuLink.EVLINK, 2, false));

        assertNotNull(linked);
        assertEquals(65536, linked.vramMb());
    }

    @Test
    void of_bridgelessCrossWire_linksCardsOfOneDesignWithNoBridge() {
        final GpuSpec r290x = new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 2816, 4096, 290)
                .on(Microarchitectures.GCN, "Hawaii", 1000).linking(GpuLink.CROSSWIRE_XDMA);
        final GpuSpec r290 = new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 2560, 4096, 275)
                .on(Microarchitectures.GCN, "Hawaii Pro", 947).linking(GpuLink.CROSSWIRE_XDMA);
        final LinkedGraphics linked = LinkedGraphics.of(List.of(r290x, r290), lanes(2, SlotWidth.X8), null);

        assertNotNull(linked);
        assertEquals(1.8, linked.gain(), 1e-9);
    }

    @Test
    void of_aCardThatDoesNotLink_linksNone() {
        final GpuSpec plain = new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 2048, 3072, 250);
        assertNull(LinkedGraphics.of(List.of(plain, plain), lanes(2, SlotWidth.X16), SLX_2));
    }

    private static GpuSpec maxwell(final String chip, final int vramMb) {
        return new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 2816, vramMb, 250)
                .on(Microarchitectures.MAXWELL, chip, 1000).linking(GpuLink.SLX);
    }

    private static List<SlotWidth> lanes(final int cards, final SlotWidth each) {
        return Collections.nCopies(cards, each);
    }
}
