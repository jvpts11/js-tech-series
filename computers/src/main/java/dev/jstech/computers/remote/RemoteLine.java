/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * The kind of line a remote session runs over, and the picture it carries (computers/docs/design/programs.md): fibre
 * or a high bandwidth cable the whole picture sixty frames a second, Ethernet thirty, the WAN fifteen in fewer
 * colours, the telephone two in grey. What a viewer says of its session and what it draws are both read here.
 *
 * <p>Pure: no part of the game.
 */
@TextHolder
public enum RemoteLine implements IStableId {

    FIBRE(0, 60, 2, Colours.ALL),
    ETHERNET(1, 30, 12, Colours.ALL),
    WAN(2, 15, 41, Colours.FEWER),
    TELEPHONE(3, 2, 180, Colours.GREY);

    private final int id;
    private final int framesPerSecond;
    private final int pingMs;
    private final Colours colours;

    private static final StableIds<RemoteLine> IDS = StableIds.of(RemoteLine.class);
    private static final TextKey FIBRE_NAME = TextKey.of("jsc.remote.line.fibre", "fibre");
    private static final TextKey ETHERNET_NAME = TextKey.of("jsc.remote.line.ethernet", "ethernet");
    private static final TextKey WAN_NAME = TextKey.of("jsc.remote.line.wan", "WAN");
    private static final TextKey TELEPHONE_NAME = TextKey.of("jsc.remote.line.telephone", "telephone");
    private static final TextKey FIBRE_WAY = TextKey.of("jsc.remote.line.fibre_way", "Fibre or HBW, same network");
    private static final TextKey ETHERNET_WAY = TextKey.of("jsc.remote.line.ethernet_way", "Ethernet, same network");
    private static final TextKey WAN_WAY = TextKey.of("jsc.remote.line.wan_way", "Federated, through the WAN");
    private static final TextKey TELEPHONE_WAY = TextKey.of("jsc.remote.line.telephone_way", "A telephone line");
    private static final TextKey FULL_PICTURE = TextKey.of("jsc.remote.line.full_picture",
            "full picture, %s frames a second");
    private static final TextKey FEWER_COLOURS = TextKey.of("jsc.remote.line.fewer_colours",
            "fewer colours, %s frames a second");
    private static final TextKey GREY_PICTURE = TextKey.of("jsc.remote.line.grey_picture",
            "grey picture, %s frames a second");

    RemoteLine(final int id, final int framesPerSecond, final int pingMs, final Colours colours) {
        this.id = id;
        this.framesPerSecond = framesPerSecond;
        this.pingMs = pingMs;
        this.colours = colours;
    }

    /** The line of id {@code id}, or the plainest one, Ethernet, for an id no line has. */
    public static RemoteLine byId(final int id) {
        return IDS.byId(id, ETHERNET);
    }

    /**
     * The line a stretch of {@code cable} is: the backbone's and the high compute cables carry the whole picture, the
     * access cables are the Ethernet of each era, the long distance ones the WAN, and its first, the telephone.
     */
    public static RemoteLine of(final DataLink cable) {
        return switch (cable.line()) {
            case BACKBONE, HPC -> FIBRE;
            case ACCESS, CRAFTING -> ETHERNET;
            case LONG_DISTANCE -> cable.era().equals(HardwareEra.VINTAGE) ? TELEPHONE : WAN;
        };
    }

    @Override
    public int id() {
        return id;
    }

    /** The frames a second of the far screen it carries. */
    public int framesPerSecond() {
        return framesPerSecond;
    }

    /** How long a message takes over it, in milliseconds, as a viewer's window says. */
    public int pingMs() {
        return pingMs;
    }

    /** Whether the picture comes in fewer colours. */
    public boolean fewerColours() {
        return colours == Colours.FEWER;
    }

    /** Whether the picture comes in grey. */
    public boolean grey() {
        return colours == Colours.GREY;
    }

    /** This line or {@code other}, whichever carries less: a way is no better than its worst stretch. */
    public RemoteLine orWorse(final RemoteLine other) {
        return other.framesPerSecond < framesPerSecond ? other : this;
    }

    /** What a session's window calls it. */
    public TextKey named() {
        return switch (this) {
            case FIBRE -> FIBRE_NAME;
            case ETHERNET -> ETHERNET_NAME;
            case WAN -> WAN_NAME;
            case TELEPHONE -> TELEPHONE_NAME;
        };
    }

    /** Where it runs, as Remote Desktop Connection's Experience lists the lines. */
    public TextKey way() {
        return switch (this) {
            case FIBRE -> FIBRE_WAY;
            case ETHERNET -> ETHERNET_WAY;
            case WAN -> WAN_WAY;
            case TELEPHONE -> TELEPHONE_WAY;
        };
    }

    /** The picture it carries, in the same list. */
    public Text picture() {
        return switch (colours) {
            case ALL -> FULL_PICTURE.with(framesPerSecond);
            case FEWER -> FEWER_COLOURS.with(framesPerSecond);
            case GREY -> GREY_PICTURE.with(framesPerSecond);
        };
    }

    /** How much of the colour comes through. */
    private enum Colours {
        ALL, FEWER, GREY
    }
}
