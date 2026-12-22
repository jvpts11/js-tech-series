/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.operation.payload.social.SocialPayloads;
import dev.jstech.computers.program.MessengerLog;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * A portable's Messenger on the server (computers/docs/design/wireless.md): the same service a computer's Messenger
 * speaks to, run by a server of the network the device is on, its rooms and its people the same; and what is said
 * there, which comes to the devices of those who are not in that room as an alert.
 */
@TextHolder
public final class PortableMessenger {

    /* Who wrote to everybody. */
    static final TextKey IN_THE_LOBBY = TextKey.of("jsc.portable.messenger.in_the_lobby", "%s in the lobby");
    static final TextKey NUDGED = TextKey.of("jsc.portable.messenger.nudged", "sent you a nudge");

    private PortableMessenger() {
    }

    /**
     * What {@code player} did in the Messenger of the device {@code device}: looked at {@code room}, said
     * {@code text} in it, or left; answered by the service, or told there is none on its network.
     */
    public static void talk(final ServerPlayer player, final ServerLevel level, final UUID device, final int action,
                            final String room, final String text) {
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        SocialPayloads.talk(player, level, joined == null ? null
                : ServerServices.find(level, joined.network(), Programs.MESSENGER_SERVICE), action, room, text);
    }

    /**
     * {@code message} was said in the Messenger {@code log} keeps for {@code network}: it comes to the devices there
     * with a Messenger whose owner may read it, but the one who said it and whoever has that room before them.
     */
    public static void said(final ServerLevel level, @Nullable final NetworkUuid network, final MessengerLog log,
                            final MessengerLog.Message message) {
        if (network == null) {
            return;
        }
        final PortableDevices devices = PortableDevices.get(level.getServer());
        final Text from = MessengerLog.isPrivate(message.room()) ? Text.literal(message.from())
                : IN_THE_LOBBY.with(message.from());
        final Text words = message.nudge() ? NUDGED.text() : Text.literal(message.text());
        for (final PortableLinks.Joined joined : PortableLinks.on(level, network)) {
            final PortableState state = devices.find(joined.device());
            final String owner = state == null ? "" : state.ownerName();
            final boolean reads = !owner.isEmpty() && !owner.equalsIgnoreCase(message.from())
                    && state.installed().contains(MobileApp.MESSENGER) && MessengerLog.mayEnter(message.room(), owner)
                    && !(log.connected().contains(owner) && log.roomOf(owner).equals(message.room()));
            if (reads) {
                devices.deliver(joined.device(), PortableAlert.ofApp(MobileApp.MESSENGER.serializedName(), from, words,
                        level.getGameTime()));
            }
        }
    }
}
