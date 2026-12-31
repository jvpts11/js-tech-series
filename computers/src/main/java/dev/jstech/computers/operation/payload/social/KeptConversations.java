/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.IKeptConversations;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/** What one server's Messenger Service keeps, for whoever is at that server's prompt. */
public final class KeptConversations implements IKeptConversations {

    private final MessengerPlace place;

    private KeptConversations(final MessengerPlace place) {
        this.place = place;
    }

    /** What the server at {@code host} keeps, or null when it has the Messenger Service not installed. */
    @Nullable
    public static KeptConversations at(final ServerLevel level, final ServerServices.Host host) {
        final NetworkUuid network = host.holder().networkUuid();
        if (network == null || !host.holder().hasService(host.slot(), Programs.MESSENGER_SERVICE)) {
            return null;
        }
        final MessengerPlace place = MessengerPlace.of(level, network, host);
        return place == null ? null : new KeptConversations(place);
    }

    @Override
    public MessengerBook book() {
        return place.book();
    }

    @Override
    public String host() {
        return place.host().hostname();
    }

    @Override
    public boolean running() {
        return place.host().holder().serviceUp(place.host().slot(), Programs.MESSENGER_SERVICE)
                && place.host().holder().unitRunning(place.host().slot());
    }

    @Override
    public String domain() {
        return place.domain();
    }

    @Override
    public long now() {
        return place.now();
    }

    @Override
    public long clockAt(final long at) {
        return place.clockAt(at);
    }

    @Override
    public void changed() {
        place.changed();
        MessengerActions.tellEveryone(place);
    }
}
