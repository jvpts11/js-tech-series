/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.glasses;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteLocks;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * A computer's desktop in the air (computers/docs/design/peripherals.md): the wearer of augmented reality glasses looks
 * at a computer of their network, or is led to one, and has its desktop opened before them through Remote Desktop, for
 * as long as the glasses are on, charged and on the network.
 */
@TextHolder
public final class GlassesDesktop {

    static final TextKey NOT_LINKED = TextKey.of("jsc.glasses.not_linked", "The glasses are on no network");
    static final TextKey NOTHING_AIMED = TextKey.of("jsc.glasses.nothing_aimed",
            "Look at a computer of your network, or mark one in the Network Manager");

    private GlassesDesktop() {
    }

    /** Opens before {@code player} the desktop of the computer they look at, else of the one the glasses lead to. */
    static void open(final ServerPlayer player, final ServerLevel level) {
        final Optional<ItemStack> worn = ArGlassesItem.worn(player);
        if (worn.isEmpty() || ArGlassesItem.battery(worn.get()) <= 0) {
            return;
        }
        final GlassesLink link = GlassesLink.of(player, level);
        if (link == null) {
            say(player, NOT_LINKED.text());
            return;
        }
        final GlassesMark mark = worn.get().get(ComputingComponents.GLASSES_MARK.get());
        final Optional<NetworkHosts.Host> target = GlassesSight.looked(player, level, link.network())
                .or(() -> mark == null ? Optional.empty() : HostIndex.hostsOf(level, link.network()).stream()
                        .filter(host -> host.node().asString().equals(mark.node())).findFirst());
        if (target.isEmpty()) {
            say(player, NOTHING_AIMED.text());
            return;
        }
        final RemoteConnect.Outcome outcome = RemoteConnect.fromGlasses(level, player, link.network(), target.get());
        if (outcome.refusal() != null || outcome.far() == null) {
            say(player, outcome.refusal() == null ? NOTHING_AIMED.text() : outcome.refusal());
            return;
        }
        PacketDistributor.sendToPlayer(player, new GlassesDesktopPayload(outcome.far(), outcome.given().isBlank()
                ? outcome.fullName() : outcome.given()));
        MonitorBlock.openBootTarget(player, level, outcome.far(), outcome.far());
        JscEvents.award(player, JscEvents.GLASSES_DESKTOP);
    }

    /** Whether {@code player}'s glasses show the desktop of the computer at {@code host}, and still can. */
    public static boolean shows(final Player player, final IHostAddress host) {
        return RemoteSessions.of(player.getUUID()).filter(session -> session.fromGlasses()
                        && session.far().equals(host)).isPresent()
                && ArGlassesItem.worn(player).filter(stack -> ArGlassesItem.battery(stack) > 0).isPresent();
    }

    /** {@code player} closed the desktop of the computer at {@code host}: one the glasses showed ends its session. */
    public static void closed(final Player player, final IHostAddress host) {
        if (player.level() instanceof ServerLevel level && RemoteSessions.of(player.getUUID())
                .filter(session -> session.fromGlasses() && session.far().equals(host)).isPresent()) {
            RemoteSessions.end(player.getUUID());
            RemoteLocks.tellWatchers(level, host);
        }
    }

    private static void say(final ServerPlayer player, final Text what) {
        player.displayClientMessage(GameText.component(what), true);
    }
}
