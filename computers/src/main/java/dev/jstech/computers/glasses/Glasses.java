/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.glasses;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.registry.ClientHook;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.network.payload.ClientPayloads;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The augmented reality glasses worn on the server (computers/docs/design/peripherals.md): their battery spent, their
 * link found, and what they show told to their wearer alone, a few times a second.
 */
@TextHolder
public final class Glasses {

    /** Where what the glasses are told goes on the player's game, which only that game has. */
    private static final ClientHook<Consumer<GlassesViewPayload>> VIEW = new ClientHook<>();
    private static final ClientHook<Consumer<GlassesDesktopPayload>> DESKTOP = new ClientHook<>();
    static final TextKey MARKED = TextKey.of("jsc.glasses.marked", "Your glasses lead you to %s");
    static final TextKey NO_GLASSES = TextKey.of("jsc.glasses.none",
            "Put on, or carry, augmented reality glasses to be led to a machine");
    /* How often they are told what they show, and how often their battery is spent, in ticks. */
    private static final int TOLD_EVERY = 5;
    private static final int SPENT_EVERY = 20;

    private Glasses() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                tick(player);
            }
        });
    }

    /** Registers the payloads. */
    public static void register(final PayloadRegistrar registrar) {
        registrar.playToClient(GlassesViewPayload.TYPE, GlassesViewPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> VIEW.ifPresent(sink -> sink.accept(payload))));
        registrar.playToClient(GlassesDesktopPayload.TYPE, GlassesDesktopPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) ->
                        DESKTOP.ifPresent(sink -> sink.accept(payload))));
        // A machine is marked from a computer's screen, on glasses worn or carried; the rest asks for them worn.
        ClientPayloads.accept(registrar, GlassesActionPayload.TYPE, GlassesActionPayload.STREAM_CODEC,
                (player, payload) -> payload.action() != GlassesActionPayload.Action.DESKTOP
                        || ArGlassesItem.worn(player).isPresent(), Glasses::act);
    }

    /** Says where what the glasses are told goes: the player's game does, once, as it starts. */
    public static void useClient(final Consumer<GlassesViewPayload> view,
                                 final Consumer<GlassesDesktopPayload> desktop) {
        VIEW.set(view);
        DESKTOP.set(desktop);
    }

    /** What the glasses {@code player} wears show now, or none for a player with none on, or flat. */
    public static Optional<GlassesViewPayload> viewOf(final ServerPlayer player) {
        final Optional<ItemStack> worn = ArGlassesItem.worn(player);
        if (worn.isEmpty() || ArGlassesItem.battery(worn.get()) <= 0) {
            return Optional.empty();
        }
        final ServerLevel level = player.serverLevel();
        final GlassesLink link = GlassesLink.of(player, level);
        final int percent = ArGlassesItem.percent(worn.get());
        return Optional.of(link == null
                ? new GlassesViewPayload(Text.EMPTY, percent, List.of(), GlassesSight.cables(player, level),
                        Optional.empty(), List.of())
                : new GlassesViewPayload(link.via(), percent, GlassesSight.cards(player, level, link.network()),
                        GlassesSight.cables(player, level), GlassesSight.notice(level, link.network()),
                        GlassesSight.moves(player, level)));
    }

    /** Does what {@code player} asked of their glasses. */
    public static void act(final GlassesActionPayload payload, final ServerPlayer player, final ServerLevel level) {
        switch (payload.action()) {
            case DESKTOP -> GlassesDesktop.open(player, level);
            case MARK -> mark(player, level, payload.node());
            case UNMARK -> glassesOf(player).ifPresent(stack -> stack.remove(ComputingComponents.GLASSES_MARK.get()));
        }
    }

    /* The machine of {@code node}, on the network the glasses reach, is where they lead from now on. */
    private static void mark(final ServerPlayer player, final ServerLevel level, final String node) {
        final Optional<ItemStack> glasses = glassesOf(player);
        if (glasses.isEmpty()) {
            player.displayClientMessage(GameText.component(NO_GLASSES), true);
            return;
        }
        final IHostAddress at = MarkSource.of(player);
        final Optional<NetworkHosts.Host> host = at == null ? Optional.empty()
                : MarkSource.network(level, at).flatMap(network -> HostIndex.hostsOf(level, network).stream()
                        .filter(one -> one.node().asString().equals(node) || MarkSource.isShort(one, node))
                        .findFirst());
        if (host.isEmpty() || host.get().block().getLevel() == null) {
            return;
        }
        final String name = host.get().description().isBlank() ? host.get().hostname() : host.get().description();
        glasses.get().set(ComputingComponents.GLASSES_MARK.get(), new GlassesMark(GlobalPos.of(
                host.get().block().getLevel().dimension(), host.get().block().getBlockPos()),
                host.get().node().asString(), name));
        player.displayClientMessage(GameText.component(MARKED.with(name)), true);
    }

    /* The pair worn, or the first carried. */
    private static Optional<ItemStack> glassesOf(final ServerPlayer player) {
        return ArGlassesItem.worn(player).or(() -> player.getInventory().items.stream()
                .filter(stack -> stack.getItem() instanceof ArGlassesItem).findFirst());
    }

    private static void tick(final ServerPlayer player) {
        final long now = player.serverLevel().getGameTime();
        if (now % TOLD_EVERY != 0) {
            return;
        }
        final Optional<ItemStack> worn = ArGlassesItem.worn(player);
        if (worn.isEmpty()) {
            return;
        }
        if (now % SPENT_EVERY == 0 && !player.hasInfiniteMaterials()) {
            ArGlassesItem.setBattery(worn.get(), ArGlassesItem.battery(worn.get())
                    - SPENT_EVERY * ArGlassesItem.DRAWN_A_TICK);
        }
        viewOf(player).ifPresent(view -> {
            PacketDistributor.sendToPlayer(player, view);
            if (now % SPENT_EVERY == 0 && !view.cards().isEmpty()) {
                JscEvents.award(player, JscEvents.GLASSES_WORN);
            }
        });
    }
}
