/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.harbor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class ContainerTest {

    @Test
    void parse_readsBackWhatItWrote() {
        final Container shop = new Container(Container.idFor("shop", 1), "shop", "webshop:2.1", 1024, "8080:80",
                true, 1_200L, 0);
        assertEquals(Optional.of(shop), Container.parse(shop.serialised()));
        final Container own = new Container("1f3a9c", "till", "shop:1.0", 512, "9090:80", true, 1_200L, 0, 1_004, true);
        assertEquals(Optional.of(own), Container.parse(own.serialised()));
    }

    @Test
    void parse_refusesALineThatIsNoContainer() {
        assertTrue(Container.parse("not a container").isEmpty());
    }

    @Test
    void validName_takesLowerCaseNamesOnly() {
        assertTrue(Container.validName("web-1.shop_a"));
        assertFalse(Container.validName("Shop"));
        assertFalse(Container.validName("-shop"));
    }

    @Test
    void validPorts_takesHostToContainerOrNothing() {
        assertTrue(Container.validPorts(""));
        assertTrue(Container.validPorts("8080:80"));
        assertFalse(Container.validPorts("8080"));
    }

    @Test
    void validPorts_refusesAPortNoMachineHas() {
        assertFalse(Container.validPorts("0:80"));
        assertFalse(Container.validPorts("70000:80"));
        assertTrue(Container.validPorts("65535:1"));
    }

    @Test
    void stopped_keepsHowItEnded() {
        final Container shop = new Container("abc123", "shop", "webshop:2.1", 64, "", true, 0L, 0);
        final Container killed = shop.stopped(40L, Container.KILLED);
        assertFalse(killed.running());
        assertEquals(Container.KILLED, killed.exitCode());
        assertTrue(killed.started(80L, 0).running());
    }

    @Test
    void images_findByNameOrReference() {
        assertEquals("webshop:2.1", HarborImages.find("webshop").orElseThrow().ref());
        assertEquals("beacon:3.0", HarborImages.find("beacon:3.0").orElseThrow().ref());
        assertTrue(HarborImages.find("nothing:1").isEmpty());
    }

    @Test
    void logLines_writeOneLineEveryFiveSecondsUpToTheMost() {
        final HarborImages.Image shop = HarborImages.find("webshop").orElseThrow();
        assertEquals("shop listening on :80", shop.logLines("shop", 0, 0, 8).getFirst());
        assertEquals(8, shop.logLines("shop", 600, 0, 8).size());
    }
}
