/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.client.assembly.RigColours;
import dev.jstech.computers.hardware.RigGeometry;
import dev.jstech.computers.hardware.RigPower;
import dev.jstech.core.client.model.kit.KitModels;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * The cables that bring each card of a Mining Computer its watts, from the supply that feeds it, in that supply's
 * colour: off the card's front end, down before the board's deck and into the supply on the deck below. A cable whose
 * supply gives nothing is dark. And the wide cable that feeds the board from the first supply. They go by the cards'
 * own height, so they are bent again when a card or a supply changes, and drawn otherwise as they were.
 */
final class RigCables {

    private static final Map<MiningComputerBlockEntity, Kept> KEPT = new WeakHashMap<>();
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "textures/model/computer/case_cable.png");
    private static final float PIXEL = 1.0F / 16.0F;
    /* From farther than this, in blocks, the cables are too small to see. */
    private static final float SEEN = 32.0F;
    private static final float HALF = 0.27F;
    /* The board's cable: its wires, side by side, and how thick each is to a side. */
    private static final int LEAD_WIRES = 8;
    private static final float WIRE = 0.12F;
    private static final float PLUG = 1.4F;
    /* The frame's bars, how far over the rail a card stands, where its back end is, and the farthest its front goes. */
    private static final float BAR = 0.9F;
    static final float CARD_LIFT = 0.7F;
    static final float CARD_BACK = 2.0F;
    private static final float FARTHEST = 13.4F;
    /* Before the decks, seen from the front, and into a supply's top. */
    private static final float BEFORE = 14.3F;
    private static final float SHELF = 5.6F;
    private static final float SUPPLY_TOP = 4.7F;
    private static final float INTO = 13.6F;
    /* How far apart the cables into one supply are. */
    private static final float APART = 1.5F;
    private static final Vector3f FORWARD = new Vector3f(0, 0, -1);

    private RigCables() {
    }

    /** Draws {@code rig}'s cables, {@code poses} standing where its frame does, the middle of its origin's floor. */
    static void draw(final MiningComputerBlockEntity rig, final PoseStack poses, final MultiBufferSource buffers,
                     final int light, final int overlay) {
        if (poses.last().pose().getTranslation(new Vector3f()).length() > SEEN) {
            return;
        }
        final List<CableLoom.Strand> strands = strands(rig);
        if (strands.isEmpty()) {
            return;
        }
        poses.pushPose();
        poses.translate(-0.5F, 0, -0.5F);
        poses.scale(PIXEL, PIXEL, PIXEL);
        final PoseStack.Pose at = poses.last();
        final VertexConsumer out = buffers.getBuffer(RenderType.entitySolid(TEXTURE));
        for (final CableLoom.Strand strand : strands) {
            strand.emit(out, at, light, overlay);
        }
        poses.popPose();
    }

    private static List<CableLoom.Strand> strands(final MiningComputerBlockEntity rig) {
        final List<@Nullable ResourceLocation> cards = new ArrayList<>();
        for (int k = 0; k < rig.riserCount(); k++) {
            cards.add(rig.hasRiser(k) ? rig.cardPart(k) : null);
        }
        final RigPower power = rig.sharing();
        final boolean running = rig.visualRunning();
        final boolean board = rig.supplyPart(0) != null
                && rig.installedPart(MiningComputerBlockEntity.MOTHERBOARD_SLOT) != null;
        final Kept kept = KEPT.get(rig);
        if (kept != null && kept.models() == KitModels.reloadedAt() && kept.running() == running
                && kept.board() == board && kept.power().equals(power) && kept.cards().equals(cards)) {
            return kept.strands();
        }
        final RigGeometry geometry = RigGeometry.of(rig.rigEra());
        final CableLoom loom = new CableLoom(RigColours.plug());
        if (board) {
            board(loom, geometry, rig.rigEra().isAtLeast(HardwareEra.EXA));
        }
        cards(loom, geometry, cards, power, running);
        final List<CableLoom.Strand> strands = List.copyOf(loom.laid());
        KEPT.put(rig, new Kept(cards, power, running, board, KitModels.reloadedAt(), strands));
        return strands;
    }

    /* The board's own power: the wide cable out of the first supply's back, up behind the deck and into the board. */
    private static void board(final CableLoom loom, final RigGeometry geometry, final boolean white) {
        final int[] shades = RigColours.lead(white);
        final int[] wires = new int[LEAD_WIRES];
        for (int i = 0; i < wires.length; i++) {
            wires[i] = shades[i % shades.length];
        }
        final float out = geometry.width() - BAR - (geometry.width() - 2 * BAR) / RigPower.PLACES / 2 + 0.6F;
        final float in = geometry.width() - 2.6F;
        loom.cable(WIRE, wires, true, at(out, 3.2F, 4.2F), at(out, 3.2F, 1.4F), at(out, 6.9F, 1.4F),
                at(in, 6.9F, 1.4F), at(in, 6.9F, 2.8F));
    }

    private static void cards(final CableLoom loom, final RigGeometry geometry,
                              final List<@Nullable ResourceLocation> cards, final RigPower power,
                              final boolean running) {
        final float place = (geometry.width() - 2 * BAR) / RigPower.PLACES;
        for (int k = 0; k < cards.size(); k++) {
            final int feeder = power.feeder(k);
            final float[] reach = PartModels.reach(cards.get(k));
            if (reach == null || feeder < 0) {
                continue;
            }
            // Seen from the front, the first riser and the first supply are on the left: the farthest east.
            final float x = (float) geometry.riserX(k);
            final float into = geometry.width() - BAR - place * (feeder + 0.5F)
                    - (among(power, k) - (fed(power, feeder) - 1) / 2.0F) * APART;
            final float head = (float) RigGeometry.RAIL_Y + CARD_LIFT + reach[3];
            final float tip = Math.min(FARTHEST, CARD_BACK - reach[2]);
            final int colour = running && power.works(feeder) ? RigColours.feed(feeder) : RigColours.dead(feeder);
            loom.plug(at(x, head + 0.05F, tip - 2.2F), FORWARD, HALF, 1, PLUG, RigColours.plug());
            loom.cable(HALF, new int[] {colour}, false, at(x, head + 0.2F, tip - 1.4F), at(x, head + 0.35F, tip),
                    at(x, head - 0.6F, BEFORE), at(x, SHELF - 0.7F, BEFORE), at(into, SUPPLY_TOP, INTO));
        }
    }

    /* Which of the cards its supply feeds the one on riser {@code riser} is, from 0 on the left. */
    private static int among(final RigPower power, final int riser) {
        int out = 0;
        for (int k = 0; k < riser; k++) {
            out += power.feeder(k) == power.feeder(riser) ? 1 : 0;
        }
        return out;
    }

    /* How many cards the supply in {@code place} feeds. */
    private static int fed(final RigPower power, final int place) {
        int out = 0;
        for (final int feeder : power.feeders()) {
            out += feeder == place ? 1 : 0;
        }
        return out;
    }

    /* A point {@code ahead} pixels in from the rig's back, in pixels from its block's corner, the rig facing north. */
    private static Vector3f at(final float x, final float y, final float ahead) {
        return new Vector3f(x, y, 1 / PIXEL - ahead);
    }

    /* A rig's cables: what they were bent for, when the models were read, and the cables. */
    private record Kept(List<@Nullable ResourceLocation> cards, RigPower power, boolean running, boolean board,
                        long models, List<CableLoom.Strand> strands) {
    }
}
