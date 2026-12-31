/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The nine Mainframe cabinets a module is drawn for (computers/docs/design/computers.md): the five eras' own and the
 * makers' four. Each style has its own modules, on a cabinet whose front is that Mainframe's bezel, and its modules
 * dock only on a Mainframe of the same style, or on the Subframe of that style's era.
 */
@ApiStatus.Experimental
public enum MainframeStyle implements IStableName {

    VINTAGE("vintage", "Vintage", HardwareEra.VINTAGE, "vintage_mainframe"),
    LEGACY("legacy", "Legacy", HardwareEra.LEGACY, "legacy_mainframe"),
    TRANSITION("transition", "Transition", HardwareEra.TRANSITION, "transition_mainframe"),
    STANDARD("standard", "Standard", HardwareEra.STANDARD, "mainframe"),
    ADVANCED("advanced", "Advanced", HardwareEra.ADVANCED, "advanced_mainframe"),
    STARFLARE("starflare", "Starflare", HardwareEra.VINTAGE, "starflare_mainframe"),
    HYPERDOME("hyperdome", "Hyperdome", HardwareEra.LEGACY, "hyperdome_mainframe"),
    HYPERDOME_2("hyperdome_2", "Hyperdome 2", HardwareEra.TRANSITION, "hyperdome_2_mainframe"),
    EXA("exa", "Exa", HardwareEra.EXA, "exa_mainframe");

    private final String path;
    private final String label;
    private final Era era;
    private final String cabinet;

    /* Each style by the model of the cabinet it is drawn for. */
    private static final Map<String, MainframeStyle> BY_CABINET = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(MainframeStyle::cabinet, Function.identity()));
    /* The eras' own styles, the oldest first: every one but the makers'. */
    private static final List<MainframeStyle> ERAS = List.of(VINTAGE, LEGACY, TRANSITION, STANDARD, ADVANCED, EXA);

    MainframeStyle(final String path, final String label, final Era era, final String cabinet) {
        this.path = path;
        this.label = label;
        this.era = era;
        this.cabinet = cabinet;
    }

    /** The style of the Mainframe whose cabinet is drawn with {@code cabinetModel}, or null for one with no modules. */
    @Nullable
    public static MainframeStyle ofCabinet(final String cabinetModel) {
        return BY_CABINET.get(cabinetModel);
    }

    /** The style of the modules an era's Subframe takes: its era's own, or the latest before it for one with none. */
    public static MainframeStyle ofEra(final Era era) {
        MainframeStyle found = VINTAGE;
        for (final MainframeStyle style : ERAS) {
            if (style.era.isAtMost(era)) {
                found = style;
            }
        }
        return found;
    }

    /** Its module blocks save it by its path. */
    @Override
    public String serializedName() {
        return path;
    }

    /** How its blocks are named in ids: {@code hyperdome_2}. */
    public String path() {
        return path;
    }

    /** How its blocks are named for the player: "Hyperdome 2". */
    public String label() {
        return label;
    }

    /** The hardware era of its Mainframe, whose parts its modules take. */
    public Era era() {
        return era;
    }

    /** The model of the Mainframe cabinet it is drawn for. */
    public String cabinet() {
        return cabinet;
    }
}
