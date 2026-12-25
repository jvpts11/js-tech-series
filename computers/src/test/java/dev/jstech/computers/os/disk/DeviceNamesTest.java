/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.disk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.Platform;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DeviceNamesTest {

    @Test
    void partition_isNamedAsEachSystemNamesIt() {
        assertEquals("sda1", DeviceNames.partition(Platform.LINUX, 0, 1));
        assertEquals("ada0p2", DeviceNames.partition(Platform.FREEBSD, 0, 2));
        assertEquals("wd1a", DeviceNames.partition(Platform.OPENBSD, 1, 1));
        assertEquals("dsk/c0t0d0s0", DeviceNames.partition(Platform.SOLARIX, 0, 1));
        assertEquals("vg00/lvol3", DeviceNames.partition(Platform.PK_UX, 0, 3));
        assertEquals("dsk/0s1", DeviceNames.partition(Platform.UNIX, 0, 1));
        assertEquals("disk0s2", DeviceNames.partition(Platform.QUINCE, 0, 2));
    }

    @Test
    void everyDrive_hasANameOfItsOwnOnOneMachine() {
        for (final Platform platform : Platform.values()) {
            final Set<String> names = new HashSet<>();
            int asked = 0;
            for (int disk = 0; disk < 4; disk++) {
                for (int part = 1; part <= 2; part++) {
                    names.add(DeviceNames.partition(platform, disk, part));
                    asked++;
                }
                names.add(DeviceNames.whole(platform, disk + 4));
                names.add(DeviceNames.optical(platform, disk));
                asked += 2;
            }
            assertTrue(names.size() == asked, platform + " gives two drives one name: " + names);
        }
    }
}
