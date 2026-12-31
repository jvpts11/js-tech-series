/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.NetMapCards;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The Map as a hierarchy: the Mainframe between its Subframes, and every other machine in a card for what holds it, a
 * datacenter's section, a supercomputer or its kind. A card is as wide as its names ask, so no name ever covers
 * another, and one with too many machines comes up shut, saying only how many.
 */
final class NetMapHierarchy {

    private final NetManagerModel model;
    private final NetMapPage map;
    /* The cards the player opened or shut, against how each comes up. */
    private final Set<String> turned = new HashSet<>();
    private int groups;

    private static final int CORE_W = 50;
    private static final int WIDEST_CORE = 96;
    private static final int CORE_H = 45;
    private static final int SUB_AWAY = 74;
    private static final int NODE_H = 37;
    private static final int LEAST_PITCH = 27;
    private static final int LONGEST_NAME = 54;
    /* Machines in a card past which it comes up shut. */
    private static final int MOST_OPEN = 12;
    private static final int ROOM = 8;

    NetMapHierarchy(final NetManagerModel model, final NetMapPage map) {
        this.model = model;
        this.map = map;
    }

    /** What the legend's end says: how many machines, in how many cards. */
    String said() {
        final int count = this.model.machines().size();
        return PagePen.say(NetManagerTexts.IN_GROUPS.of(this.groups, NetManagerTexts.MACHINES.of(count),
                this.groups));
    }

    void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        final List<Card> cards = this.cards(pen);
        this.groups = cards.size();
        final List<int[]> sizes = cards.stream().map(card -> new int[] {card.w(), card.h()}).toList();
        final NetMapCards.Placed placed = NetMapCards.place(sizes, w - 2 * ROOM, CORE_H);
        final double scale = this.map.zoom();
        pen.graphics().pose().pushPose();
        final double fit = Math.min(1.0, (h - 2.0 * ROOM) / placed.height());
        final float shown = (float) (scale * Math.max(0.5, fit));
        final double left = x + w / 2.0 + this.map.panX();
        final double top = y + ROOM + this.map.panY() + Math.max(0.0, (h - 2.0 * ROOM - placed.height() * shown) / 2.0);
        // Laid out in its own pixels round the middle of its width, and drawn whole at the zoom.
        final PagePen inside = pen.within(left, top, shown);
        final int core = 0;
        final int coreY = placed.coreY();
        final NetManagerModel.Machine main = this.first(NetworkNodeInfo.KIND_MAINFRAME);
        final List<NetManagerModel.Machine> subs = this.model.machines().stream()
                .filter(machine -> machine.node().kind() == NetworkNodeInfo.KIND_SUBFRAME).toList();
        pen.graphics().pose().translate(left, top, 0);
        pen.graphics().pose().scale(shown, shown, 1.0F);
        for (int i = 0; i < cards.size(); i++) {
            final Card card = cards.get(i);
            final int[][] run = Arrays.stream(placed.runs().get(i))
                    .map(point -> new int[] {point[0] - (w - 2 * ROOM) / 2, point[1]}).toArray(int[][]::new);
            NetMapPage.run(inside, run, card.cable());
            NetMapPage.flow(inside, run, card.cable(), NetMapPage.dotsOf(card.traffic()));
        }
        // As wide as its hostname asks, within reason, the Subframes at its sides standing off by as much.
        final int coreW = main == null ? CORE_W : Math.clamp(pen.smallW(nameOf(main)) + 8, CORE_W, WIDEST_CORE);
        final int away = SUB_AWAY + (coreW - CORE_W) / 2;
        final int subY = coreY + CORE_H / 2 - 11;
        for (int i = 0; i < Math.min(2, subs.size()); i++) {
            final int sx = core + (i == 0 ? -away : away);
            final int[][] run = {{sx, subY + 11}, {core, subY + 11}};
            final NetMapPage.Cable cable = NetMapPage.cableOf(subs.get(i));
            NetMapPage.run(inside, run, cable);
            NetMapPage.flow(inside, run, cable, 2);
        }
        for (int i = 0; i < cards.size(); i++) {
            final int[] at = placed.at().get(i);
            this.card(inside, at[0] - (w - 2 * ROOM) / 2, at[1], cards.get(i));
        }
        for (int i = 0; i < Math.min(2, subs.size()); i++) {
            this.map.node(inside, core + (i == 0 ? -away : away), subY, subs.get(i), LONGEST_NAME);
        }
        if (main != null) {
            this.core(inside, core - coreW / 2, coreY, coreW, main);
        }
        this.map.card(inside, (int) ((x - left) / shown), (int) ((y - top) / shown), (int) (w / shown),
                (int) (h / shown));
        pen.graphics().pose().popPose();
    }

    private void core(final PagePen pen, final int x, final int y, final int w, final NetManagerModel.Machine main) {
        final int colour = NetManagerPalette.get().mainframe();
        pen.fill(x, y, w, CORE_H, pen.page());
        pen.outline(x, y, w, CORE_H, colour);
        pen.fill(x, y, w, 3, colour);
        MachinePictures.large(pen.graphics(), x + w / 2 - 12, y + 5, main.node().kind(), main.era(), pen.skin(), 1.5F);
        pen.smallMid(pen.cut(nameOf(main), w - 6), x + w / 2, y + 32, pen.ink());
        this.map.drawn(pen, main, x + w / 2, y + CORE_H / 2);
        pen.spot("map.machine." + main.id(), x, y, w, CORE_H, () -> this.map.press(main.id()));
    }

    private static String nameOf(final NetManagerModel.Machine machine) {
        return machine.hostname().isEmpty() ? machine.name() : machine.hostname();
    }

    private void card(final PagePen pen, final int x, final int y, final Card card) {
        pen.fill(x, y, card.w(), card.h(), pen.page());
        pen.outline(x, y, card.w(), card.h(), pen.line());
        pen.fill(x + 1, y + 1, card.w() - 2, 11, pen.soft());
        pen.strong(card.title(), x + 5, y + 3, pen.ink());
        pen.smallTo(card.where(), x + card.w() - 5, y + 3, pen.dim());
        pen.spot("map.card." + card.id(), x, y, card.w(), 12, () -> {
            if (!this.turned.remove(card.id())) {
                this.turned.add(card.id());
            }
        });
        if (!card.open()) {
            return;
        }
        final int across = card.pitch().length;
        final int machines = card.machines().size();
        final int left = x + (card.w() - sum(card.pitch())) / 2;
        int at = left;
        for (int i = 0; i < machines + card.peers().size(); i++) {
            final int pitch = card.pitch()[i % across];
            at = i % across == 0 ? left : at;
            final int top = y + 16 + i / across * NODE_H;
            if (i < machines) {
                this.map.node(pen, at + pitch / 2, top, card.machines().get(i), pitch - 4);
            } else {
                cloud(pen, at + pitch / 2, top, card.peers().get(i - machines).name(), pitch - 4);
            }
            at += pitch;
        }
    }

    /* A network federated with this one, past the gateway beside it: there to be seen, and nothing to be done to. */
    private static void cloud(final PagePen pen, final int middle, final int y, final String name, final int room) {
        final int colour = NetManagerPalette.get().wan();
        pen.fill(middle - 11, y, 22, 22, pen.page());
        pen.outline(middle - 11, y, 22, 22, colour);
        pen.fill(middle - 11, y, 22, 2, colour);
        MachinePictures.cloud(pen.graphics(), middle - 8, y + 4, pen.skin());
        pen.smallMid(pen.cut(name, room), middle, y + 25, pen.ink());
    }

    /* The machines in what holds them, the Mainframe and the first two Subframes left out: they are the middle. */
    private List<Card> cards(final PagePen pen) {
        final Map<String, String> parents = new HashMap<>();
        final Map<String, NetworkMapPayload.Group> known = new HashMap<>();
        final NetworkMapPayload places = this.map.places();
        if (places != null) {
            places.nodes().forEach(node -> parents.put(node.id(), node.parent()));
            places.groups().forEach(group -> known.put(group.id(), group));
        }
        final Map<String, List<NetManagerModel.Machine>> held = new LinkedHashMap<>();
        final Map<String, String> titles = new HashMap<>();
        int subs = 0;
        for (final NetManagerModel.Machine machine : this.model.machines()) {
            if (machine.node().kind() == NetworkNodeInfo.KIND_MAINFRAME
                    || machine.node().kind() == NetworkNodeInfo.KIND_SUBFRAME && subs++ < 2) {
                continue;
            }
            final NetworkMapPayload.Group group = known.get(parents.getOrDefault(machine.id(), ""));
            final NetManagerModel.Machine parent = this.model.machine(parents.getOrDefault(machine.id(), ""));
            final String id;
            if (group != null && group.kind() == NetworkMapPayload.GROUP_SECTION) {
                id = group.id();
                titles.put(id, PagePen.say(NetManagerTexts.SECTION_NAMED.with(group.name())));
            } else if (parent != null && parent.node().kind() == NetworkNodeInfo.KIND_SUPERCOMPUTER) {
                id = "sc:" + parent.id();
                titles.put(id, parent.name());
            } else {
                final NetDevicesPage.Group kind = NetDevicesPage.Group.of(machine.node().kind());
                id = "kind:" + kind;
                titles.put(id, PagePen.say(kind.title()));
            }
            held.computeIfAbsent(id, any -> new ArrayList<>()).add(machine);
        }
        final List<Card> out = new ArrayList<>();
        held.forEach((id, machines) -> out.add(this.card(pen, id, titles.get(id), machines, places != null
                && id.equals("kind:" + NetDevicesPage.Group.OUTSIDE) ? places.peers() : List.of())));
        return out;
    }

    private Card card(final PagePen pen, final String id, final String title,
                      final List<NetManagerModel.Machine> machines, final List<NetworkMapPayload.Peer> peers) {
        final List<String> names = new ArrayList<>();
        machines.forEach(machine -> names.add(nameOf(machine)));
        peers.forEach(peer -> names.add(peer.name()));
        final int count = names.size();
        final boolean open = count <= MOST_OPEN != this.turned.contains(id);
        // The one way out of the network is named beside the networks past it.
        final String where = !peers.isEmpty() && machines.size() == 1
                ? PagePen.say(NetManagerTexts.THROUGH.with(names.getFirst())) : String.valueOf(count);
        final int titleW = pen.strongW(title) + pen.smallW(where) + 16;
        int traffic = 0;
        for (final NetManagerModel.Machine machine : machines) {
            traffic += machine.row() == null ? 0 : machine.row().traffic();
        }
        final NetMapPage.Cable cable = NetMapPage.cableOf(machines.getFirst());
        if (!open) {
            return new Card(id, title, where, machines, peers, new int[] {LEAST_PITCH}, false, Math.max(60, titleW),
                    13, cable, traffic);
        }
        final int across = count <= 4 ? count : count <= 8 ? 4 : 6;
        final int[] pitch = new int[across];
        for (int i = 0; i < count; i++) {
            pitch[i % across] = Math.max(pitch[i % across],
                    Math.max(LEAST_PITCH, Math.min(LONGEST_NAME, pen.smallW(names.get(i))) + 6));
        }
        final int rows = (count + across - 1) / across;
        return new Card(id, title, where, machines, peers, pitch, true, Math.max(sum(pitch) + 8, titleW),
                16 + rows * NODE_H, cable, traffic);
    }

    @Nullable
    private NetManagerModel.Machine first(final int kind) {
        for (final NetManagerModel.Machine machine : this.model.machines()) {
            if (machine.node().kind() == kind) {
                return machine;
            }
        }
        return null;
    }

    private static int sum(final int[] values) {
        int sum = 0;
        for (final int value : values) {
            sum += value;
        }
        return sum;
    }

    /*
     * A card: what its head says, its machines, the federated networks past them, the width each of its columns takes,
     * whether it is open, its size and its cable.
     */
    private record Card(String id, String title, String where, List<NetManagerModel.Machine> machines,
                        List<NetworkMapPayload.Peer> peers, int[] pitch, boolean open, int w, int h,
                        NetMapPage.Cable cable, int traffic) {
    }
}
