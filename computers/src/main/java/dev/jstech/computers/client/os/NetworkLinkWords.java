/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.block.DataLinkNames;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NodeLink;
import dev.jstech.computers.wireless.WirelessStandard;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import net.minecraft.core.BlockPos;

/**
 * What the Network Manager says of a machine's link: its cable and speed, or that it is down; and under it how long its
 * run is and what it goes through, why it is down, or how a machine on Wi-Fi goes at its speed.
 */
final class NetworkLinkWords {

    private NetworkLinkWords() {
    }

    /** A link in a few words: its cable and speed, or that it is down; nothing for one the screen cannot tell. */
    static String of(final NodeLink link) {
        final NodeLink.Wifi wifi = link.wifi();
        if (wifi != null) {
            return GameText.resolve(NetworkLinkTexts.SPEED.with(NetworkLinkTexts.WIFI.text(),
                    JsTechTheme.fmt(speedOf(wifi).itemsPerTick())));
        }
        final DataLink cable = link.dataLink();
        if (cable == null) {
            return "";
        }
        final Text name = DataLinkNames.of(cable).text();
        return GameText.resolve(link.up() ? NetworkLinkTexts.SPEED.with(name, JsTechTheme.fmt(cable.throughput()))
                : NetworkLinkTexts.DOWN.with(name));
    }

    /** What there is to know of {@code node}'s link past its cable and its speed; empty where there is nothing. */
    static String about(final NetworkNodeInfo node) {
        final NodeLink link = node.link();
        final NodeLink.Wifi wifi = link.wifi();
        if (wifi != null) {
            return ofWifi(node, wifi);
        }
        final DataLink cable = link.dataLink();
        if (link.reason() == NodeLink.REASON_BENDS) {
            return GameText.resolve(NetworkLinkTexts.BENDS.with(node.displayName(), place(link.where())));
        }
        if (cable == null) {
            return "";
        }
        if (link.reason() == NodeLink.REASON_TOO_LONG) {
            return GameText.resolve(NetworkLinkTexts.TOO_LONG.with(node.displayName(), link.runLength(),
                    DataLinkNames.of(cable).text(), cable.range()));
        }
        if (!link.up() || link.runLength() <= 0) {
            return "";
        }
        return GameText.resolve(link.router() == NodeLink.NO_PLACE
                ? NetworkLinkTexts.RUN.with(link.runLength(), cable.range())
                : NetworkLinkTexts.RUN_THROUGH.with(link.runLength(), cable.range(), place(link.router())));
    }

    private static String ofWifi(final NetworkNodeInfo node, final NodeLink.Wifi wifi) {
        final WirelessStandard card = WirelessStandard.byName(wifi.card());
        final WirelessStandard point = WirelessStandard.byName(wifi.accessPoint());
        // A portable speaks its own Wi-Fi; a computer speaks its card's.
        final boolean portable = node.kind() == NetworkNodeInfo.KIND_PDA
                || node.kind() == NetworkNodeInfo.KIND_SMARTPHONE || node.kind() == NetworkNodeInfo.KIND_TABLET;
        return GameText.resolve((portable ? NetworkLinkTexts.PORTABLE_WIFI_EXPLAINED
                : NetworkLinkTexts.WIFI_EXPLAINED).with(node.displayName(), wifi.through(), card.cardName(),
                card.itemsPerTick(), point.accessPointName(), point.itemsPerTick()));
    }

    private static String place(final long pos) {
        final BlockPos at = BlockPos.of(pos);
        return GameText.resolve(NetworkLinkTexts.PLACE.with(at.getX(), at.getY(), at.getZ()));
    }

    /* The Wi-Fi a link goes at: the older of its card's and its access point's. */
    private static WirelessStandard speedOf(final NodeLink.Wifi wifi) {
        return WirelessStandard.older(WirelessStandard.byName(wifi.card()),
                WirelessStandard.byName(wifi.accessPoint()));
    }
}
