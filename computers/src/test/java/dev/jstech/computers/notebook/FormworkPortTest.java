/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class FormworkPortTest {

    @Test
    void usbC_chargesLinksPeripheralsAndJoinsADock() {
        assertTrue(FormworkPort.USB_C.charges());
        assertTrue(FormworkPort.USB_C.peripherals());
        assertTrue(FormworkPort.USB_C.dock());
        assertFalse(FormworkPort.USB_C.network());
    }

    @Test
    void ethernet_takesTheNetworkCableAlone() {
        assertTrue(FormworkPort.ETHERNET.network());
        assertFalse(FormworkPort.ETHERNET.charges());
        assertFalse(FormworkPort.ETHERNET.peripherals());
        assertFalse(FormworkPort.ETHERNET.dock());
    }

    @Test
    void hdmiAndUsbA_linkPeripheralsAndNothingElse() {
        for (final FormworkPort port : List.of(FormworkPort.HDMI, FormworkPort.USB_A)) {
            assertTrue(port.peripherals(), port.name());
            assertFalse(port.charges() || port.network() || port.dock(), port.name());
        }
    }

    @Test
    void onlyUsbC_charges() {
        assertEquals(List.of(FormworkPort.USB_C), Arrays.stream(FormworkPort.values()).filter(FormworkPort::charges)
                .toList());
    }

    @Test
    void path_namesEachCardsItem() {
        assertEquals(List.of("usb_c", "usb_a", "hdmi", "ethernet"), Arrays.stream(FormworkPort.values())
                .map(FormworkPort::path).toList());
    }
}
