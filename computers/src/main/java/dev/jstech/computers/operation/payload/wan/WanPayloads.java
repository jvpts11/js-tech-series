/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.wan;

import dev.jstech.computers.block.WanGatewayStructure;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.client.os.BorderLinkApp;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.hardware.WanCardSpec;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.NetworkEventsPayload;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.wan.BorderLink;
import dev.jstech.computers.wan.GatewayLinks;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanLink;
import dev.jstech.computers.wan.WanLinks;
import dev.jstech.computers.wan.WanTexts;
import dev.jstech.computers.host.Hosts;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Nouvell BorderLink's payloads: its panel asks for the gateway's ports and sets their switches.
 */
public final class WanPayloads {

    private WanPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        // Asking for the state (port 0) only reads what the window shows, so a face in sight may ask; setting may not.
        ComputerAccess.accept(registrar, BorderLinkRequestPayload.TYPE, BorderLinkRequestPayload.STREAM_CODEC,
                ComputerAccess.machineOrFaceWhen(BorderLinkRequestPayload::hostPos, payload -> payload.port() == 0),
                WanPayloads::handleRequest);
        registrar.playToClient(BorderLinkStatePayload.TYPE, BorderLinkStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(WanPayloads::handleState));
        ComputerAccess.accept(registrar, BorderLinkLinkPayload.TYPE, BorderLinkLinkPayload.STREAM_CODEC,
                ComputerAccess.machine(BorderLinkLinkPayload::hostPos), WanPayloads::handleLink);
        FederationPayloads.register(registrar);
    }

    /* An interdimensional port's Link or Unlink: the address it dials from now, and what BorderLink then shows. */
    private static void handleLink(final BorderLinkLinkPayload payload, final ServerPlayer player,
                                   final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof WanGatewayBlockEntity gateway)) {
            return;
        }
        if (BorderLink.installed(gateway) && interdimensional(gateway, payload.port())) {
            gateway.setIciTarget(payload.port(), payload.target());
        }
        PacketDistributor.sendToPlayer(player, state(gateway, level));
    }

    /* Whether port {@code port} of {@code gateway} holds an Interdimensional Communication Interface, 1 to 4. */
    private static boolean interdimensional(final WanGatewayBlockEntity gateway, final int port) {
        final List<WanCardSpec> cards = gateway.wanCards();
        return port >= 1 && port <= cards.size() && cards.get(port - 1).interdimensional();
    }

    /** What BorderLink shows of {@code gateway}, in {@code level}. */
    public static BorderLinkStatePayload state(final WanGatewayBlockEntity gateway, final ServerLevel level) {
        final List<BorderLinkStatePayload.Port> ports = new ArrayList<>(WanGatewayStructure.PORTS);
        final List<WanCardSpec> cards = gateway.wanCards();
        final GatewayLinks links = gateway.links();
        for (int port = 1; port <= WanGatewayStructure.PORTS; port++) {
            final WanLink link = links.link(port);
            final boolean ici = port <= cards.size() && cards.get(port - 1).interdimensional();
            final String line = port > cards.size() || ici ? ""
                    : (link != null ? link.line() : cards.get(port - 1).line()).serializedName();
            final NetworkUuid far = links.farNetwork(port);
            final List<Text> lines = links.iciLines(port);
            final BorderLinkStatePayload.Ici shown = !ici ? BorderLinkStatePayload.Ici.NONE
                    : new BorderLinkStatePayload.Ici(true, gateway.iciTarget(port),
                    lines.isEmpty() ? Text.EMPTY : lines.get(0), lines.size() < 2 ? Text.EMPTY : lines.get(1));
            ports.add(new BorderLinkStatePayload.Port((byte) links.state(port), (byte) links.shownMode(port).id(),
                    line, links.farName(port), far == null ? "" : ShortId.of(far.asString()),
                    far == null ? "" : NetworkNames.of(level.getServer(), far).orElse(""),
                    gateway.portSettings(port).bits(), shown,
                    links.unfederated(port) ? PartSetup.leftOut(ProgramParts.BORDERLINK, ProgramParts.FEDERATION)
                            : ici || port > cards.size() || link != null ? Text.EMPTY : gap(gateway, level, port)));
        }
        // The network the gateway stands on, by the name its players gave it, else its short id.
        final NetworkUuid home = gateway.networkUuid();
        final String homeName = home == null ? "" : NetworkNames.of(level.getServer(), home)
                .orElse(ShortId.of(home.asString()));
        return new BorderLinkStatePayload(Hosts.addressOf(gateway), gateway.displayName(), homeName,
                BorderLink.version(gateway.cabinetEra()), ports, log(gateway, level));
    }

    /* What a port with a card and no gateway at the end of its line says of it: no line, or where the line stops. */
    private static Text gap(final WanGatewayBlockEntity gateway, final ServerLevel level, final int port) {
        final WanLinks.OpenEnd end = WanLinks.openEnd(level, gateway.getBlockPos(),
                gateway.getBlockState().getValue(HorizontalDirectionalBlock.FACING), port);
        return end == null ? WanTexts.NO_LINE.text() : WanTexts.LINE_ENDS.of(end.cables(), end.cables(),
                end.at().getX(), end.at().getY(), end.at().getZ());
    }

    /* The newest events the gateway wrote into its network's log, as BorderLink's log shows them. */
    private static List<NetworkEventsPayload.Row> log(final WanGatewayBlockEntity gateway, final ServerLevel level) {
        final NetworkUuid network = gateway.networkUuid();
        final NodeUuid node = gateway.nodeUuid();
        final List<NetworkEventsPayload.Row> rows = new ArrayList<>();
        if (network == null || node == null) {
            return rows;
        }
        for (final NetworkEvent event : NetworkEventLog.of(level).newest(network, level.getGameTime(),
                event -> node.equals(event.machine()), BorderLinkStatePayload.LOG_ROWS)) {
            rows.add(new NetworkEventsPayload.Row(event.time(), event.dayTime(), (byte) event.level().id(),
                    NetworkEventsPayload.clip(event.machineName()), event.message()));
        }
        return rows;
    }

    /* Sets a port's switches when asked to, on a gateway that runs BorderLink, and answers with the state. */
    private static void handleRequest(final BorderLinkRequestPayload payload, final ServerPlayer player,
                                      final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof WanGatewayBlockEntity gateway)) {
            return;
        }
        if (payload.port() >= 1 && payload.port() <= WanGatewayStructure.PORTS && BorderLink.installed(gateway)) {
            gateway.setPortSettings(payload.port(), PortSettings.of(payload.bits()));
        }
        PacketDistributor.sendToPlayer(player, state(gateway, level));
    }

    /* Hands the state to BorderLink's window on a desktop, and to its operating space when that is what is open. */
    private static void handleState(final BorderLinkStatePayload payload, final Player player) {
        BorderLinkApp.accept(payload);
        if (player.containerMenu instanceof ComputerTerminalMenu menu
                && menu.hostAddress().equals(payload.hostPos())) {
            menu.setBorderLink(payload);
        }
    }
}
