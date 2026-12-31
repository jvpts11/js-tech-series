/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.OwnDomain;
import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.MessengerTies;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Messenger Service a network's people are on, and the ones of the networks federated with it: what each is called,
 * how an address of one is read by another, and where a conversation named here is kept.
 *
 * @param level   the world the network is in
 * @param host    the server that runs the service
 * @param network the network
 * @param book    what the service keeps
 */
public record MessengerPlace(ServerLevel level, ServerServices.Host host, NetworkUuid network, MessengerBook book) {

    /** The service {@code network} has running, or null for none. */
    @Nullable
    public static MessengerPlace on(final ServerLevel level, @Nullable final NetworkUuid network) {
        return network == null ? null
                : of(level, network, ServerServices.find(level, network, Programs.MESSENGER_SERVICE));
    }

    /** The service {@code host} runs for {@code network}, or null when there is none. */
    @Nullable
    static MessengerPlace of(final ServerLevel level, final NetworkUuid network,
                             @Nullable final ServerServices.Host host) {
        final MessengerBook book = host == null ? null : host.holder().messengerAt(host.slot());
        return book == null ? null : new MessengerPlace(level, host, network, book);
    }

    /** What stands after the at sign of an address of this network where another names it. */
    public String home() {
        return network.asString();
    }

    /** What stands there for a player to read: the first domain the network gave itself, or its name's. */
    public String domain() {
        return domainOf(level, network);
    }

    /** What the network is called, or its short id while nobody named it. */
    public String networkName() {
        return NetworkNames.of(level.getServer(), network).orElse(ShortId.of(network.asString()));
    }

    public long now() {
        return level.getGameTime();
    }

    /** What the world's clock showed at the game time {@code at}, whatever it has been set to since. */
    public long clockAt(final long at) {
        return book.clock().clockAt(at, level.getGameTime(), level.getDayTime());
    }

    /**
     * The service of the network whose id is {@code home}, while that one and this trust each other and both services
     * take people of other networks; or null.
     */
    @Nullable
    public MessengerPlace far(final String home) {
        if (!book.rules().federated()) {
            return null;
        }
        final NetworkUuid other;
        try {
            other = new NetworkUuid(UUID.fromString(home));
        } catch (final IllegalArgumentException malformed) {
            return null;
        }
        if (other.equals(network) || !NetworkDns.reached(level, network).contains(other)) {
            return null;
        }
        final MessengerPlace place = on(DataWires.homeOf(level, other), other);
        return place == null || !place.book.rules().federated() ? null : place;
    }

    /** Every service of the networks federated with this one that takes this one's people. */
    public List<MessengerPlace> allFar() {
        return NetworkDns.reached(level, network).stream().map(other -> far(other.asString()))
                .filter(place -> place != null).toList();
    }

    /** What {@code address}, as {@code from} names somebody, is here. */
    public String seen(final MessengerPlace from, final String address) {
        if (from.network.equals(network)) {
            return address;
        }
        if (!MessengerAddress.far(address)) {
            return MessengerAddress.at(address, from.home());
        }
        return MessengerAddress.homeOf(address).equals(home()) ? MessengerAddress.bare(address) : address;
    }

    /**
     * Where the conversation {@code room} is kept that {@code who} names here: a room of another network's service is
     * there, and everything else here. Null while that service cannot be reached.
     */
    @Nullable
    public Where where(final String room, final String who) {
        if (MessengerLog.isPrivate(room) || !MessengerAddress.far(room)) {
            return new Where(this, room, who);
        }
        final MessengerPlace far = far(MessengerAddress.homeOf(room));
        return far == null ? null : new Where(far, MessengerAddress.bare(room), far.seen(this, who));
    }

    /**
     * Whom {@code typed} is, as they are named here: somebody of this service by the name before the at sign, somebody
     * of another by the whole address, its network named by its domain, its name or its id. Null for a network there is
     * no way to.
     */
    @Nullable
    public String resolve(final String typed) {
        final String plain = typed.strip().toLowerCase(Locale.ROOT);
        final String end = MessengerAddress.homeOf(plain);
        final String bare = MessengerAddress.bare(plain);
        if (end.isEmpty() || goesBy(this, end)) {
            return bare;
        }
        for (final MessengerPlace far : allFar()) {
            if (goesBy(far, end)) {
                return MessengerAddress.at(bare, far.home());
            }
        }
        return null;
    }

    /** The account {@code address} names here, whichever service has it, with the way it knows {@code of}; or null. */
    @Nullable
    MessengerTies.Side side(final String address) {
        final MessengerPlace place = MessengerAddress.far(address) ? far(MessengerAddress.homeOf(address)) : this;
        final MessengerAccount account = place == null ? null : place.book.find(MessengerAddress.bare(address));
        return account == null ? null : new MessengerTies.Side(account, address);
    }

    /** The place an address belongs to: this one, another it can reach, or null. */
    @Nullable
    MessengerPlace placeOf(final String address) {
        return MessengerAddress.far(address) ? far(MessengerAddress.homeOf(address)) : this;
    }

    /** Writes down what changed, and takes off the disk the files no line waits on any more. */
    void changed() {
        book.clock().note(level.getGameTime(), level.getDayTime());
        MessengerParcels.sweep(this);
        host.changed();
    }

    /** What stands after the at sign of the people of {@code network}, as a player reads it. */
    static String domainOf(final ServerLevel level, final NetworkUuid network) {
        final List<OwnDomain> own = Domains.of(level.getServer(), network);
        return own.isEmpty() ? NetworkDns.zone(level.getServer(), network) : own.getFirst().name();
    }

    private static boolean goesBy(final MessengerPlace place, final String end) {
        return place.home().equals(end) || NetworkDns.zone(place.level.getServer(), place.network).equals(end)
                || Domains.of(place.level.getServer(), place.network).stream().anyMatch(d -> d.name().equals(end));
    }

    /**
     * A conversation where it is kept.
     *
     * @param place the service that keeps it
     * @param room  what it goes by there
     * @param who   what whoever asked about it is named there
     */
    public record Where(MessengerPlace place, String room, String who) {

        /** The room itself, or null for a conversation between two. */
        @Nullable
        MessengerRoom kept() {
            return place.book.room(room);
        }
    }
}
