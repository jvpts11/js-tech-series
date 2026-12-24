/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.app.AppFacts;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.portable.app.AppPermission;
import dev.jstech.computers.portable.app.OwnApps;
import dev.jstech.tests.JsTests;
import java.util.Map;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * An app on a telephone is updated by its own maker alone (computers/docs/design/wireless.md): another maker's app of
 * the same title, which goes by the same name, is not put over it, so it never has what the first was let do and kept.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PhoneAppMakerGameTests {

    private static final String ARENA = "empty";
    private static final String TITLE = "Weather";

    private PhoneAppMakerGameTests() {
    }

    @GameTest(template = ARENA)
    public static void anotherMakersAppOfTheSameName_isNotPutOverTheFirst(final GameTestHelper helper) {
        final OwnApps apps = new OwnApps();
        final AppPackage alices = app("Alice", "one");
        helper.assertTrue(apps.install(alices), "Alice's app goes on the device");
        apps.say(alices.id(), AppPermission.LOCATION, true);

        final AppPackage mallorys = app("Mallory", "two");
        helper.assertTrue(mallorys.id().equals(alices.id()), "the other goes by the same name");
        helper.assertFalse(apps.install(mallorys), "and is not put over it");
        helper.assertTrue(apps.find(alices.id()).installed().equals(alices), "Alice's is still the one there");

        final AppPackage newer = app("Alice", "three");
        helper.assertTrue(apps.install(newer) && apps.find(alices.id()).installed().equals(newer),
                "her own newer version is");
        helper.assertTrue(Boolean.TRUE.equals(apps.find(alices.id()).said(AppPermission.LOCATION)),
                "and keeps what it was let do");

        apps.remove(alices.id());
        helper.assertTrue(apps.install(mallorys)
                        && apps.find(mallorys.id()).said(AppPermission.LOCATION) == null,
                "with hers off the device, the other goes on it, let do nothing");
        helper.succeed();
    }

    private static AppPackage app(final String maker, final String listing) {
        return new AppPackage(MobileFamily.DROIDIX, AppFacts.fresh(TITLE, maker), listing, Map.of());
    }
}
