/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.portable.MobileFamily;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** The package that names another mod's app: kept by the device that has it, and read from no file. */
class AppPackageBroughtTest {

    private static final String ID = "othermod:radar";

    @Test
    void kept_readsBackAnotherModsAppADeviceHas() {
        final AppPackage app = AppPackage.kept(brought().write()).orElseThrow();
        assertEquals(Optional.of(ID), app.brought());
        assertEquals(ID, app.id());
    }

    @Test
    void read_isNothingForAFileThatNamesAnotherModsApp() {
        assertTrue(AppPackage.read(brought().write()).isEmpty());
    }

    private static AppPackage brought() {
        final AppFacts facts = AppFacts.read("title: Radar\nversion: 1.0.0\nmaker: Other\n");
        return AppPackage.brought(MobileFamily.DROIDIX, facts, ID, 200);
    }
}
