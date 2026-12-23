/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.portable;

import dev.jstech.core.jstechseries.tier.Era;
import java.util.List;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;

/**
 * An app a mod brings to the portables, registered on both sides through {@code ComputersRegisterEvent.phoneApp}; what
 * draws it is registered on the client with {@code PhoneApps}. The store of every device it runs on lists it, where
 * the device's network has a Mirror to serve it, and it is installed, opened and taken off as any app there is.
 *
 * @param id         its id
 * @param title      its name, 24 characters at most
 * @param maker      who made it, 32 at most
 * @param version    its version: {@code 1.0.0}
 * @param about      what it does, in a line of 120 at most
 * @param game       whether it is a game, which the stores list by themselves
 * @param firstEra   the first era whose devices it runs on
 * @param colour     its icon's colour, {@code 0xRRGGBB}
 * @param icon       its icon's drawing, twelve rows of twelve: {@code X} for a square drawn, anything else for one not
 * @param characters what it weighs on a device, in characters, as the apps players make weigh theirs
 */
public record PhoneAppDef(ResourceLocation id, String title, String maker, String version, String about, boolean game,
                          Era firstEra, int colour, List<String> icon, int characters) {

    private static final int SIDE = 12;
    private static final int MOST_TITLE = 24;
    private static final int MOST_MAKER = 32;
    private static final int MOST_ABOUT = 120;

    public PhoneAppDef {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(firstEra, "firstEra");
        icon = List.copyOf(icon);
        if (icon.size() != SIDE || icon.stream().anyMatch(row -> row.length() != SIDE)) {
            throw new IllegalArgumentException("an app's icon is twelve rows of twelve: " + id);
        }
        if (title.isBlank() || title.length() > MOST_TITLE || maker.length() > MOST_MAKER
                || about.length() > MOST_ABOUT) {
            throw new IllegalArgumentException("an app's name, maker or description is too long: " + id);
        }
        characters = Math.max(1, characters);
    }
}
