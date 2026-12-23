/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.api.portable.PhoneAppDef;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableModel;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * The apps other mods bring to the portables (computers/docs/design/api.md): each is listed, installed and kept as an
 * app a player made is, in a package that names it instead of holding a program, and drawn by its mod.
 */
public final class BroughtPhoneApps {

    private static final Map<ResourceLocation, PhoneAppDef> APPS = new LinkedHashMap<>();

    private BroughtPhoneApps() {
    }

    /**
     * Declares one, while the game loads.
     *
     * @throws IllegalStateException when one of the same id is declared already
     */
    public static void declare(final PhoneAppDef app) {
        if (APPS.putIfAbsent(app.id(), app) != null) {
            throw new IllegalStateException("the phone app " + app.id() + " is declared twice");
        }
    }

    /** The app of that id, as a device knows it, or empty for one no mod brings any more. */
    public static Optional<PhoneAppDef> of(final String id) {
        final ResourceLocation key = ResourceLocation.tryParse(id);
        return key == null ? Optional.empty() : Optional.ofNullable(APPS.get(key));
    }

    /** The packages of every one a device of {@code model} is new enough for. */
    static List<AppPackage> packagesFor(final PortableModel model) {
        return APPS.values().stream().filter(app -> app.firstEra().isAtMost(model.era()))
                .map(app -> packed(app, model.system().family())).toList();
    }

    /** The package of the app {@code id} for a device of {@code model}; none for a device older than it. */
    static Optional<AppPackage> packageFor(final String id, final PortableModel model) {
        return of(id).filter(app -> app.firstEra().isAtMost(model.era()))
                .map(app -> packed(app, model.system().family()));
    }

    private static AppPackage packed(final PhoneAppDef app, final MobileFamily family) {
        return AppPackage.brought(family, new AppFacts(app.title(), app.version(), app.maker(), app.game(),
                app.about(), app.colour(), app.icon(), Map.of()), app.id().toString(), app.characters());
    }
}
