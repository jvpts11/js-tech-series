/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.PortableItems;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.app.IHandset;
import dev.jstech.computers.portable.app.NearVeins;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The telephone Virtual Studio's emulator shows, as the computer running the app answers for it
 * (computers/docs/design/sigma.md): the model picked, standing where the computer stands, its battery full; an app
 * may do whatever it asks for, since whoever runs it wrote it, its camera takes nothing, and what it keeps goes when
 * the computer forgets it.
 */
public final class EmulatedHandset implements IHandset {

    private final ServerLevel level;
    private final BlockPos at;
    private final BooleanSupplier online;
    private final Map<String, String> kept = new LinkedHashMap<>();
    private PortableModel model = PortableModel.SUNSUNG_NEBULA_S10;

    private static final int FULL = 100;
    private static final int MOST_KEPT = 256;

    EmulatedHandset(final ServerLevel level, final BlockPos at, final BooleanSupplier online) {
        this.level = level;
        this.at = at.immutable();
        this.online = online;
    }

    /** Stands in for a {@code picked} from now on. */
    public void become(final PortableModel picked) {
        model = picked;
    }

    @Override
    public int ask(final String what) {
        return YES;
    }

    @Override
    public int x() {
        return at.getX();
    }

    @Override
    public int y() {
        return at.getY();
    }

    @Override
    public int z() {
        return at.getZ();
    }

    @Override
    public String dimension() {
        return level.dimension().location().toString();
    }

    @Override
    public String biome() {
        return level.registryAccess().registryOrThrow(Registries.BIOME).getResourceKey(level.getBiome(at).value())
                .map(key -> key.location().toString()).orElse("");
    }

    @Override
    public int battery() {
        return FULL;
    }

    @Override
    public int width() {
        return model.screenWidth();
    }

    @Override
    public int height() {
        return model.screenHeight();
    }

    @Override
    public String model() {
        return PortableItems.item(model).getDescription().getString();
    }

    @Override
    public String system() {
        return model.system().family().word().english() + " " + model.system().version();
    }

    @Override
    public String owner() {
        return "";
    }

    @Override
    public boolean dark() {
        return false;
    }

    @Override
    public boolean online() {
        return online.getAsBoolean();
    }

    @Override
    public boolean shown() {
        return true;
    }

    @Override
    public List<Vein> veins(final int range) {
        return NearVeins.around(level, at, range);
    }

    @Override
    public boolean openCamera() {
        return false;
    }

    @Override
    public boolean cameraOpen() {
        return false;
    }

    @Override
    @Nullable
    public Taken photo() {
        return null;
    }

    @Override
    public boolean notify(final String title, final String text) {
        return true;
    }

    @Override
    public boolean keep(final String key, final String value) {
        if (!kept.containsKey(key) && kept.size() >= MOST_KEPT) {
            return false;
        }
        kept.put(key, value);
        return true;
    }

    @Override
    @Nullable
    public String kept(final String key) {
        return kept.get(key);
    }

    @Override
    public boolean forget(final String key) {
        return kept.remove(key) != null;
    }

    @Override
    public List<String> keys() {
        return new ArrayList<>(kept.keySet());
    }

    @Override
    public void background(final boolean wanted) {
        // Its app is always on the screen of the emulator.
    }

    @Override
    public void close() {
        // The app's window is gone already, which ends its program.
    }
}
