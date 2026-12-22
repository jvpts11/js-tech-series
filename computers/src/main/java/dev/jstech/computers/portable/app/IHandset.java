/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What the app of a telephone asks it for (computers/docs/design/sigma.md): a portable answers for itself, and a
 * computer for the one Virtual Studio's emulator shows.
 */
public interface IHandset {

    /** Nobody has said yet whether the app may, somebody said it may, or somebody said it may not. */
    int UNSAID = 0;
    int YES = 1;
    int NO = 2;

    /** Whether the app may use the permission named {@code what}, asked of who holds the telephone if it was not. */
    int ask(String what);

    /** Where it is. */
    int x();

    int y();

    int z();

    String dimension();

    String biome();

    /** Its battery, in hundredths. */
    int battery();

    /** Its screen, in its own pixels. */
    int width();

    int height();

    String model();

    String system();

    String owner();

    boolean dark();

    /** Whether it is on a network. */
    boolean online();

    /** Whether the app is on its screen. */
    boolean shown();

    /** The veins it feels within {@code range} blocks, the nearest first. */
    List<Vein> veins(int range);

    /** Opens its camera over the app; false when it has none, or the app is not on its screen. */
    boolean openCamera();

    /** Whether the camera the app opened is still open. */
    boolean cameraOpen();

    /** The picture taken since the app opened the camera, or null for none. */
    @Nullable
    Taken photo();

    /** Puts something among its notifications; false when it is kept quiet. */
    boolean notify(String title, String text);

    /** Keeps {@code value} for the app under {@code key}; false when it has no room for it. */
    boolean keep(String key, String value);

    @Nullable
    String kept(String key);

    boolean forget(String key);

    List<String> keys();

    /** Whether the app has something to do while it is not on the screen. */
    void background(boolean wanted);

    /** Closes the app. */
    void close();

    /**
     * A vein it feels.
     *
     * @param ore       what it is of, in words
     * @param distance  about how far, in blocks: read off how strongly it shows, so a large vein reads as nearer
     * @param direction which way, as {@code NE}
     * @param strength  how strongly it shows, from 1 to 5
     */
    record Vein(String ore, int distance, String direction, int strength) {
    }

    /** A picture its camera took: its number in the gallery and its size. */
    record Taken(int number, int width, int height) {
    }
}
