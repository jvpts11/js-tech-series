/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * An order a player sends from the software catalogue they carry. What it costs is worked out here from what is asked:
 * nothing the message says of a price is asked for or believed.
 *
 * @param lines what is ordered
 * @param pays  what it is paid with, by its id
 */
public record CatalogueOrderPayload(List<CatalogueOrder.Line> lines, String pays) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CatalogueOrderPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "catalogue_order"));
    private static final int PAYS_CHARS = 16;
    public static final StreamCodec<RegistryFriendlyByteBuf, CatalogueOrderPayload> STREAM_CODEC =
            StreamCodec.composite(
                    CatalogueOrder.Line.STREAM_CODEC.apply(ByteBufCodecs.list(CatalogueOrder.MOST)),
                    CatalogueOrderPayload::lines,
                    ByteBufCodecs.stringUtf8(PAYS_CHARS), CatalogueOrderPayload::pays,
                    CatalogueOrderPayload::new);

    public CatalogueOrderPayload {
        lines = List.copyOf(lines);
    }

    @Override
    public CustomPacketPayload.Type<CatalogueOrderPayload> type() {
        return TYPE;
    }

    /** Registers it, taken only from a player who has a catalogue with them. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, TYPE, STREAM_CODEC, ComputerAccess.carrying(SoftwareCatalogueItem::with),
                CatalogueOrderPayload::take);
    }

    /** What {@code lines} cost, each thing priced in {@code pays} as the catalogue's page shows it. */
    public static int cost(final List<CatalogueOrder.Line> lines, final Payment pays) {
        long cost = 0L;
        for (final CatalogueOrder.Line line : lines) {
            cost += (long) line.count() * Catalogue.find(line.id(), line.system())
                    .map(sold -> pays.worth(sold.emeralds())).orElse(0);
        }
        return (int) Math.min(Integer.MAX_VALUE, cost);
    }

    /** Takes the order {@code order} of {@code player}: paid for, it is on its way. */
    public static void take(final CatalogueOrderPayload order, final ServerPlayer player, final ServerLevel level) {
        final List<CatalogueOrder.Line> lines = order.lines();
        if (lines.isEmpty() || lines.stream().anyMatch(line -> line.count() < 1 || line.count() > CatalogueOrder.MOST)
                || CatalogueOrder.things(lines) > CatalogueOrder.MOST
                || lines.stream().anyMatch(line -> Catalogue.find(line.id(), line.system()).isEmpty())) {
            return;
        }
        player.displayClientMessage(GameText.component(answer(lines, Payment.byId(order.pays()), player, level)), true);
    }

    private static Text answer(final List<CatalogueOrder.Line> lines, final Payment pays, final ServerPlayer player,
                               final ServerLevel level) {
        if (!CatalogueSettings.orders()) {
            return CatalogueTexts.NO_ORDERS.text();
        }
        // Whoever has everything pays nothing, as at a villager's or a bench.
        if (!player.hasInfiniteMaterials()) {
            final int cost = cost(lines, pays);
            if (pays.carried(player.getInventory()) < cost) {
                return CatalogueTexts.NOT_ENOUGH.text();
            }
            pays.take(player.getInventory(), cost);
        }
        CatalogueOrders.get(player.server).add(player.getUUID(), new CatalogueOrder(level.getGameTime()
                + CatalogueSettings.ticks(), lines, false));
        final int minutes = CatalogueSettings.minutes();
        return minutes == 0 ? CatalogueTexts.SENT_NOW.text() : CatalogueTexts.SENT.of(minutes);
    }
}
