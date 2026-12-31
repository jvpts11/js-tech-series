/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Why a machine that is on no network is on none (computers/docs/design/network.md), as its window says it: read from
 * the cables that stand against it, which the client sees as well as the server does.
 *
 * @param word what its network readout says, in a word or two
 * @param why  the whole of it, for the tooltip
 */
@TextHolder
record NetworkTrouble(Component word, Component why) {

    private static final TextKey NO_CABLE = TextKey.of("jsc.network_trouble.no_cable", "NO CABLE");
    private static final TextKey NO_CABLE_WHY = TextKey.of("jsc.network_trouble.no_cable.why",
            "No data cable reaches it: it takes %s, on any face.");
    private static final TextKey NO_CABLE_BACK = TextKey.of("jsc.network_trouble.no_cable.back",
            "No data cable reaches it: it takes %s, at its back.");
    private static final TextKey WRONG = TextKey.of("jsc.network_trouble.wrong", "WRONG CABLE");
    private static final TextKey WRONG_WHY = TextKey.of("jsc.network_trouble.wrong.why",
            "Its port takes %s, and the %s against it is %s.");
    private static final TextKey WRONG_FACE_WHY = TextKey.of("jsc.network_trouble.wrong_face.why",
            "A data cable touches it, but not at its port, which is on its back.");
    private static final TextKey NEWER_WHY = TextKey.of("jsc.network_trouble.newer.why",
            "The %s against it is newer than its port: it takes a cable of its era or an earlier one.");
    private static final TextKey ALONE = TextKey.of("jsc.network_trouble.alone", "NO NETWORK");
    private static final TextKey ALONE_WHY = TextKey.of("jsc.network_trouble.alone.why",
            "Its cable is joined, and no Mainframe is at the other end of it.");
    private static final TextKey OR = TextKey.of("jsc.network_trouble.or", "%s or %s");
    private static final TextKey ACCESS = TextKey.of("jsc.network_trouble.access", "access cable");
    private static final TextKey BACKBONE = TextKey.of("jsc.network_trouble.backbone", "backbone cable");
    private static final TextKey OTHER = TextKey.of("jsc.network_trouble.other", "cable of another line");

    /** What keeps the machine whose blocks are {@code cells} off the network; null where no port of its own is. */
    @Nullable
    static NetworkTrouble of(final Level level, final List<BlockPos> cells) {
        final String takes = takes(level, cells);
        if (takes.isEmpty()) {
            return null;
        }
        NetworkTrouble found = null;
        boolean back = false;
        for (final BlockPos cell : cells) {
            final BlockState state = level.getBlockState(cell);
            if (!(state.getBlock() instanceof IFaceConnector port)) {
                continue;
            }
            back |= port.ports().ports().stream().anyMatch(one -> one.faces() == FaceRule.BACK);
            for (final Direction face : Direction.values()) {
                if (cells.contains(cell.relative(face))
                        || !(level.getBlockEntity(cell.relative(face)) instanceof CableBlockEntity cable)) {
                    continue;
                }
                for (final Wire wire : cable.wires()) {
                    final DataLink link = wire.type().grid().carriesNetwork()
                            ? DataLines.linkOf(wire.type().line()) : null;
                    if (link == null || link.line() == DataLine.CRAFTING || link.line() == DataLine.HPC) {
                        continue;
                    }
                    if (port.accepts(state, face, wire.type().line())) {
                        return new NetworkTrouble(GameText.component(ALONE), GameText.component(ALONE_WHY));
                    }
                    found = refused(port.ports(), state, face, wire, link, takes);
                }
            }
        }
        return found != null ? found : new NetworkTrouble(GameText.component(NO_CABLE),
                GameText.component((back ? NO_CABLE_BACK : NO_CABLE_WHY).with(takes)));
    }

    /* Why the port refuses {@code wire}: another line's, too new a one, or a face with no port on it. */
    private static NetworkTrouble refused(final FacePorts ports, final BlockState state, final Direction face,
                                          final Wire wire, final DataLink link, final String takes) {
        final String cable = wire.type().stack().getHoverName().getString();
        final boolean line = ports.lines().contains(DataLines.id(link.line()));
        final boolean here = ports.ports().stream().anyMatch(port -> port.faces().matches(state, face)
                && port.takes().stream().anyMatch(taken -> DataLines.isData(taken.line())));
        final Component why = !here ? GameText.component(WRONG_FACE_WHY)
                : line ? GameText.component(NEWER_WHY.with(cable))
                : GameText.component(WRONG_WHY.with(takes, cable, GameText.resolve(word(link.line()))));
        return new NetworkTrouble(GameText.component(WRONG), why);
    }

    /* The cables the machine's ports take, by their line: access, backbone, or one and the other. */
    private static String takes(final Level level, final List<BlockPos> cells) {
        boolean access = false;
        boolean backbone = false;
        for (final BlockPos cell : cells) {
            if (level.getBlockState(cell).getBlock() instanceof IFaceConnector port) {
                access |= port.lines().contains(DataLines.id(DataLine.ACCESS));
                backbone |= port.lines().contains(DataLines.id(DataLine.BACKBONE));
            }
        }
        if (access && backbone) {
            return GameText.resolve(OR.with(GameText.resolve(ACCESS), GameText.resolve(BACKBONE)));
        }
        return access ? GameText.resolve(ACCESS) : backbone ? GameText.resolve(BACKBONE) : "";
    }

    private static TextKey word(final DataLine line) {
        return switch (line) {
            case ACCESS -> ACCESS;
            case BACKBONE -> BACKBONE;
            default -> OTHER;
        };
    }
}
