/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DesktopFilesPayload;
import dev.jstech.computers.os.boot.BootSequence;
import dev.jstech.computers.remote.ControllerReadings;
import dev.jstech.computers.remote.RemoteLine;
import dev.jstech.computers.remote.ServerControllers;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A remote session's traffic (computers/docs/design/programs.md). Client to server: connecting from a computer to
 * another's screen ({@link Connect}) and ending the session ({@link Disconnect}). Server to client: the session on,
 * for the connection bar ({@link Started}), or why it did not start ({@link Refused}). The far side's: its monitor
 * locked by a session ({@link Lock}), signing in there ({@link SignIn}, which {@link Ended} tells the one who was on
 * it), and its Remote tab ({@link AccessAsk}, {@link Access}, {@link SetAccess}).
 */
public final class RemotePayload {

    /** The longest address or name carried. */
    public static final int MOST_TEXT = 128;
    /** The most computers a list carries. */
    public static final int MOST_TARGETS = 128;
    /** The most players a Remote tab names, as allowed or as on the computer now. */
    public static final int MOST_USERS = 32;
    /** The longest player name: the game's own limit. */
    public static final int MOST_NAME = 16;
    /* The steps of a system coming up, as many as a sequence has. */
    private static final StreamCodec<ByteBuf, List<Text>> STEPS =
            TextCodecs.STREAM_CODEC.apply(ByteBufCodecs.list(BootSequence.MOST_LINES));

    private RemotePayload() {
    }

    /**
     * Client to server: connects from the computer at {@code hostPos} to {@code target} over {@code protocol}, the far
     * desktop in a window of the near one when {@code windowed}, else over the whole screen, and the near computer's
     * disk seen on the far one as a share when {@code drives}.
     */
    public record Connect(IHostAddress hostPos, String target, int protocol, boolean windowed, boolean drives)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Connect> TYPE = typeOf("remote_connect");
        public static final StreamCodec<RegistryFriendlyByteBuf, Connect> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeUtf(p.target(), MOST_TEXT);
                    buf.writeVarInt(p.protocol());
                    buf.writeBoolean(p.windowed());
                    buf.writeBoolean(p.drives());
                },
                buf -> new Connect(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT), buf.readVarInt(),
                        buf.readBoolean(), buf.readBoolean()));

        /** A connection that shares no disk, as every viewer but Remote Desktop Connection makes. */
        public Connect(final IHostAddress hostPos, final String target, final int protocol, final boolean windowed) {
            this(hostPos, target, protocol, windowed, false);
        }

        public Connect {
            target = TextBounds.clip(target, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<Connect> type() {
            return TYPE;
        }
    }

    /** Client to server: ends the session on the computer at {@code hostPos}, the far one. */
    public record Disconnect(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Disconnect> TYPE = typeOf("remote_disconnect");
        public static final StreamCodec<RegistryFriendlyByteBuf, Disconnect> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> IHostAddress.STREAM_CODEC.encode(buf, p.hostPos()),
                buf -> new Disconnect(IHostAddress.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<Disconnect> type() {
            return TYPE;
        }
    }

    /**
     * Server to client: the session is on.
     *
     * @param far        the computer reached
     * @param given      the name its owner gave it, empty for none
     * @param name       its full name, which the connection bar shows
     * @param protocol   how it is reached
     * @param line       the line it runs over, which decides the picture
     * @param via        the computer it was connected from
     * @param windowed   whether the far desktop is drawn in a window of the near one
     * @param osId       the far machine's system, for a window to draw its desktop; empty over the whole screen
     * @param desktopId  the desktop it booted
     * @param ramTotalMb the memory it may promise
     * @param ramReservedMb what its system and services already hold
     * @param era        its era, null when not known
     */
    public record Started(IHostAddress far, String given, String name, int protocol, RemoteLine line,
                          IHostAddress via, boolean windowed, String osId, String desktopId, int ramTotalMb,
                          int ramReservedMb, @Nullable Era era) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Started> TYPE = typeOf("remote_started");
        public static final StreamCodec<RegistryFriendlyByteBuf, Started> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.far());
                    buf.writeUtf(p.given(), MOST_TEXT);
                    buf.writeUtf(p.name(), MOST_TEXT);
                    buf.writeVarInt(p.protocol());
                    buf.writeVarInt(p.line().id());
                    IHostAddress.STREAM_CODEC.encode(buf, p.via());
                    buf.writeBoolean(p.windowed());
                    buf.writeUtf(p.osId(), MOST_TEXT);
                    buf.writeUtf(p.desktopId(), MOST_TEXT);
                    buf.writeVarInt(p.ramTotalMb());
                    buf.writeVarInt(p.ramReservedMb());
                    EraCodecs.OPTIONAL_STREAM_CODEC.encode(buf, p.era());
                },
                buf -> new Started(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readVarInt(), RemoteLine.byId(buf.readVarInt()),
                        IHostAddress.STREAM_CODEC.decode(buf), buf.readBoolean(), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readVarInt(),
                        buf.readVarInt(), EraCodecs.OPTIONAL_STREAM_CODEC.decode(buf)));

        public Started {
            given = TextBounds.clip(given, MOST_TEXT);
            name = TextBounds.clip(name, MOST_TEXT);
            osId = TextBounds.clip(osId, MOST_TEXT);
            desktopId = TextBounds.clip(desktopId, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<Started> type() {
            return TYPE;
        }
    }

    /** Server to client: the session from {@code hostPos} did not start, and why. */
    public record Refused(IHostAddress hostPos, Text why) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Refused> TYPE = typeOf("remote_refused");
        public static final StreamCodec<RegistryFriendlyByteBuf, Refused> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    TextCodecs.STREAM_CODEC.encode(buf, p.why());
                },
                buf -> new Refused(IHostAddress.STREAM_CODEC.decode(buf), TextCodecs.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<Refused> type() {
            return TYPE;
        }
    }

    /** Server to client: the desktop listing of the far machine of a session in a window, for that window. */
    public record Listing(IHostAddress far, DesktopFilesPayload listing) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Listing> TYPE = typeOf("remote_listing");
        public static final StreamCodec<RegistryFriendlyByteBuf, Listing> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.far());
                    DesktopFilesPayload.STREAM_CODEC.encode(buf, p.listing());
                },
                buf -> new Listing(IHostAddress.STREAM_CODEC.decode(buf),
                        DesktopFilesPayload.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<Listing> type() {
            return TYPE;
        }
    }

    /** Client to server: the computers the remote desktop program on {@code hostPos} offers. */
    public record TargetsAsk(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<TargetsAsk> TYPE = typeOf("remote_targets_ask");
        public static final StreamCodec<RegistryFriendlyByteBuf, TargetsAsk> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> IHostAddress.STREAM_CODEC.encode(buf, p.hostPos()),
                buf -> new TargetsAsk(IHostAddress.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<TargetsAsk> type() {
            return TYPE;
        }
    }

    /** Server to client: the computers to connect to, the last connected to first, and the asking one's own name. */
    public record Targets(IHostAddress hostPos, String self, List<Target> targets) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Targets> TYPE = typeOf("remote_targets");
        public static final StreamCodec<RegistryFriendlyByteBuf, Targets> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeUtf(TextBounds.clip(p.self(), MOST_TEXT), MOST_TEXT);
                    buf.writeVarInt(Math.min(p.targets().size(), MOST_TARGETS));
                    for (int i = 0; i < p.targets().size() && i < MOST_TARGETS; i++) {
                        final Target target = p.targets().get(i);
                        buf.writeUtf(TextBounds.clip(target.name(), MOST_TEXT), MOST_TEXT);
                        buf.writeUtf(TextBounds.clip(target.fullName(), MOST_TEXT), MOST_TEXT);
                        buf.writeUtf(TextBounds.clip(target.address(), MOST_TEXT), MOST_TEXT);
                        buf.writeBoolean(target.federated());
                        buf.writeBoolean(target.recent());
                        buf.writeUtf(TextBounds.clip(target.number(), MOST_TEXT), MOST_TEXT);
                        buf.writeBoolean(target.waits());
                    }
                },
                buf -> {
                    final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
                    final String self = buf.readUtf(MOST_TEXT);
                    final int count = Math.min(buf.readVarInt(), MOST_TARGETS);
                    final List<Target> targets = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        targets.add(new Target(buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                                buf.readBoolean(), buf.readBoolean(), buf.readUtf(MOST_TEXT), buf.readBoolean()));
                    }
                    return new Targets(host, self, targets);
                });

        public Targets {
            targets = List.copyOf(targets);
        }

        @Override
        public CustomPacketPayload.Type<Targets> type() {
            return TYPE;
        }
    }

    /**
     * A computer to connect to: its given name, full name, address, whether federated, whether recent, the telephone
     * number its network is reached at over the asking computer's call, empty for none, and whether PC Elsewhere waits
     * for calls on it.
     */
    public record Target(String name, String fullName, String address, boolean federated, boolean recent,
                         String number, boolean waits) {
    }

    /**
     * Server to client: whether a session locks the monitor of the computer at {@code far}, and, when one does, who
     * is on it, from which computer and since when, as Frames' lock screen says it.
     *
     * @param locked   whether an RDP session holds it
     * @param who      the player on it
     * @param from     the computer they are on it from, by the name its owner gave it, else its hostname
     * @param fromFull that computer's full name
     * @param since    the world's time of day the session started
     */
    public record Lock(IHostAddress far, boolean locked, String who, String from, String fromFull, long since)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Lock> TYPE = typeOf("remote_lock");
        public static final StreamCodec<RegistryFriendlyByteBuf, Lock> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.far());
                    buf.writeBoolean(p.locked());
                    buf.writeUtf(p.who(), MOST_TEXT);
                    buf.writeUtf(p.from(), MOST_TEXT);
                    buf.writeUtf(p.fromFull(), MOST_TEXT);
                    buf.writeVarLong(p.since());
                },
                buf -> new Lock(IHostAddress.STREAM_CODEC.decode(buf), buf.readBoolean(), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readVarLong()));

        public Lock {
            who = TextBounds.clip(who, MOST_TEXT);
            from = TextBounds.clip(from, MOST_TEXT);
            fromFull = TextBounds.clip(fromFull, MOST_TEXT);
        }

        /** The monitor of {@code far} is free. */
        public static Lock free(final IHostAddress far) {
            return new Lock(far, false, "", "", "", 0L);
        }

        @Override
        public CustomPacketPayload.Type<Lock> type() {
            return TYPE;
        }
    }

    /** Client to server: signing in at the locked monitor of the computer at {@code far}, which ends the session. */
    public record SignIn(IHostAddress far) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<SignIn> TYPE = typeOf("remote_sign_in");
        public static final StreamCodec<RegistryFriendlyByteBuf, SignIn> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> IHostAddress.STREAM_CODEC.encode(buf, p.far()),
                buf -> new SignIn(IHostAddress.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<SignIn> type() {
            return TYPE;
        }
    }

    /** Server to client: the session to the computer at {@code far} was ended by someone signing in at it. */
    public record Ended(IHostAddress far) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Ended> TYPE = typeOf("remote_ended");
        public static final StreamCodec<RegistryFriendlyByteBuf, Ended> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> IHostAddress.STREAM_CODEC.encode(buf, p.far()),
                buf -> new Ended(IHostAddress.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<Ended> type() {
            return TYPE;
        }
    }

    /** Client to server: how the computer at {@code host} lets others reach its screen, for its Remote tab. */
    public record AccessAsk(IHostAddress host) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<AccessAsk> TYPE = typeOf("remote_access_ask");
        public static final StreamCodec<RegistryFriendlyByteBuf, AccessAsk> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> IHostAddress.STREAM_CODEC.encode(buf, p.host()),
                buf -> new AccessAsk(IHostAddress.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<AccessAsk> type() {
            return TYPE;
        }
    }

    /**
     * Server to client: how the computer at {@code host} lets others reach its screen, and who is on it now.
     *
     * @param allow    whether it takes remote connections
     * @param users    who may connect; empty for anyone on its network and the networks federated with it
     * @param vnc      whether its screen is shared over VNC
     * @param network  its network's name, for "Anyone on" it
     * @param sessions who is on it now: each line a player, the computer they are on it from, and since when
     */
    public record Access(IHostAddress host, boolean allow, List<String> users, boolean vnc, String network,
                         List<SessionLine> sessions) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Access> TYPE = typeOf("remote_access");
        public static final StreamCodec<RegistryFriendlyByteBuf, Access> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeBoolean(p.allow());
                    writeNames(buf, p.users());
                    buf.writeBoolean(p.vnc());
                    buf.writeUtf(p.network(), MOST_TEXT);
                    buf.writeVarInt(Math.min(p.sessions().size(), MOST_USERS));
                    for (int i = 0; i < p.sessions().size() && i < MOST_USERS; i++) {
                        final SessionLine line = p.sessions().get(i);
                        buf.writeUtf(TextBounds.clip(line.who(), MOST_TEXT), MOST_TEXT);
                        buf.writeUtf(TextBounds.clip(line.from(), MOST_TEXT), MOST_TEXT);
                        buf.writeVarLong(line.since());
                    }
                },
                buf -> {
                    final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
                    final boolean allow = buf.readBoolean();
                    final List<String> users = readNames(buf);
                    final boolean vnc = buf.readBoolean();
                    final String network = buf.readUtf(MOST_TEXT);
                    final int count = Math.min(buf.readVarInt(), MOST_USERS);
                    final List<SessionLine> sessions = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        sessions.add(new SessionLine(buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                                buf.readVarLong()));
                    }
                    return new Access(host, allow, users, vnc, network, sessions);
                });

        public Access {
            users = List.copyOf(users);
            network = TextBounds.clip(network, MOST_TEXT);
            sessions = List.copyOf(sessions);
        }

        @Override
        public CustomPacketPayload.Type<Access> type() {
            return TYPE;
        }
    }

    /** Who is on a computer now: the player, the computer they are on it from, and the time of day they came. */
    public record SessionLine(String who, String from, long since) {
    }

    /** Client to server: the Remote tab's OK, writing how the computer at {@code host} lets others reach it. */
    public record SetAccess(IHostAddress host, boolean allow, List<String> users, boolean vnc)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<SetAccess> TYPE = typeOf("remote_set_access");
        public static final StreamCodec<RegistryFriendlyByteBuf, SetAccess> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeBoolean(p.allow());
                    writeNames(buf, p.users());
                    buf.writeBoolean(p.vnc());
                },
                buf -> new SetAccess(IHostAddress.STREAM_CODEC.decode(buf), buf.readBoolean(), readNames(buf),
                        buf.readBoolean()));

        public SetAccess {
            users = List.copyOf(users);
        }

        @Override
        public CustomPacketPayload.Type<SetAccess> type() {
            return TYPE;
        }
    }

    /** Client to server: TeamPeeker on {@code host} opened, asking its name and code, a new code when {@code fresh}. */
    public record PeekCodeAsk(IHostAddress host, boolean fresh) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<PeekCodeAsk> TYPE = typeOf("teampeeker_code_ask");
        public static final StreamCodec<RegistryFriendlyByteBuf, PeekCodeAsk> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeBoolean(p.fresh());
                },
                buf -> new PeekCodeAsk(IHostAddress.STREAM_CODEC.decode(buf), buf.readBoolean()));

        @Override
        public CustomPacketPayload.Type<PeekCodeAsk> type() {
            return TYPE;
        }
    }

    /**
     * Server to client: how TeamPeeker on {@code host} is known to partners and its code.
     *
     * @param given    the name its owner gave the computer, empty for none
     * @param full     its full name
     * @param code     its one-time code
     * @param licensee who its licence is to, empty for the free licence
     * @param network  its network's name
     */
    public record PeekCode(IHostAddress host, String given, String full, String code, String licensee,
                           String network) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<PeekCode> TYPE = typeOf("teampeeker_code");
        public static final StreamCodec<RegistryFriendlyByteBuf, PeekCode> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeUtf(p.given(), MOST_TEXT);
                    buf.writeUtf(p.full(), MOST_TEXT);
                    buf.writeUtf(p.code(), MOST_TEXT);
                    buf.writeUtf(p.licensee(), MOST_TEXT);
                    buf.writeUtf(p.network(), MOST_TEXT);
                },
                buf -> new PeekCode(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT)));

        public PeekCode {
            given = TextBounds.clip(given, MOST_TEXT);
            full = TextBounds.clip(full, MOST_TEXT);
            code = TextBounds.clip(code, MOST_TEXT);
            licensee = TextBounds.clip(licensee, MOST_TEXT);
            network = TextBounds.clip(network, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<PeekCode> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: TeamPeeker on {@code host} peeks at {@code partner} with its {@code code}, for a File transfer
     * when {@code transfer}, else for remote control.
     */
    public record Peek(IHostAddress host, String partner, String code, boolean transfer)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Peek> TYPE = typeOf("teampeeker_peek");
        public static final StreamCodec<RegistryFriendlyByteBuf, Peek> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeUtf(p.partner(), MOST_TEXT);
                    buf.writeUtf(p.code(), MOST_TEXT);
                    buf.writeBoolean(p.transfer());
                },
                buf -> new Peek(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readBoolean()));

        public Peek {
            partner = TextBounds.clip(partner, MOST_TEXT);
            code = TextBounds.clip(code, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<Peek> type() {
            return TYPE;
        }
    }

    /**
     * Server to client: a File transfer is on between {@code via} and {@code far}: the partner's disk is seen from
     * {@code via} as the share {@code share} on {@code farHost}.
     *
     * @param named    the partner as TeamPeeker names it
     * @param farHost  the partner's hostname, the share's host
     * @param share    the share its disk is seen as
     */
    public record PeekFiles(IHostAddress far, IHostAddress via, String named, String farHost, String share)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<PeekFiles> TYPE = typeOf("teampeeker_files");
        public static final StreamCodec<RegistryFriendlyByteBuf, PeekFiles> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.far());
                    IHostAddress.STREAM_CODEC.encode(buf, p.via());
                    buf.writeUtf(p.named(), MOST_TEXT);
                    buf.writeUtf(p.farHost(), MOST_TEXT);
                    buf.writeUtf(p.share(), MOST_TEXT);
                },
                buf -> new PeekFiles(IHostAddress.STREAM_CODEC.decode(buf), IHostAddress.STREAM_CODEC.decode(buf),
                        buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT)));

        public PeekFiles {
            named = TextBounds.clip(named, MOST_TEXT);
            farHost = TextBounds.clip(farHost, MOST_TEXT);
            share = TextBounds.clip(share, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<PeekFiles> type() {
            return TYPE;
        }
    }

    /**
     * Server to client: TeamPeeker suspects commercial use of a free licence's session to {@code far} and ends it in
     * {@code seconds}; {@code server} when the partner is a server, which TeamPeeker says looks like work.
     */
    public record Nag(IHostAddress far, IHostAddress via, int seconds, boolean server) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Nag> TYPE = typeOf("teampeeker_nag");
        public static final StreamCodec<RegistryFriendlyByteBuf, Nag> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.far());
                    IHostAddress.STREAM_CODEC.encode(buf, p.via());
                    buf.writeVarInt(p.seconds());
                    buf.writeBoolean(p.server());
                },
                buf -> new Nag(IHostAddress.STREAM_CODEC.decode(buf), IHostAddress.STREAM_CODEC.decode(buf),
                        buf.readVarInt(), buf.readBoolean()));

        @Override
        public CustomPacketPayload.Type<Nag> type() {
            return TYPE;
        }
    }

    /** Client to server: TeamPeeker on {@code host} loads the licence file at {@code path} on it. */
    public record LoadLicence(IHostAddress host, String path) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<LoadLicence> TYPE = typeOf("teampeeker_load_licence");
        public static final StreamCodec<RegistryFriendlyByteBuf, LoadLicence> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeUtf(p.path(), MOST_TEXT);
                },
                buf -> new LoadLicence(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT)));

        public LoadLicence {
            path = TextBounds.clip(path, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<LoadLicence> type() {
            return TYPE;
        }
    }

    /**
     * Server to client: how loading a licence on {@code host} went: whom it is to, its kind and how long it holds, or
     * why it did not load.
     */
    public record LicenceLoaded(IHostAddress host, String licensee, String kind, String valid, Text refusal)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<LicenceLoaded> TYPE = typeOf("teampeeker_licence_loaded");
        public static final StreamCodec<RegistryFriendlyByteBuf, LicenceLoaded> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeUtf(p.licensee(), MOST_TEXT);
                    buf.writeUtf(p.kind(), MOST_TEXT);
                    buf.writeUtf(p.valid(), MOST_TEXT);
                    TextCodecs.STREAM_CODEC.encode(buf, p.refusal());
                },
                buf -> new LicenceLoaded(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), TextCodecs.STREAM_CODEC.decode(buf)));

        public LicenceLoaded {
            licensee = TextBounds.clip(licensee, MOST_TEXT);
            kind = TextBounds.clip(kind, MOST_TEXT);
            valid = TextBounds.clip(valid, MOST_TEXT);
        }

        /** Whether the licence loaded. */
        public boolean loaded() {
            return !licensee.isEmpty();
        }

        @Override
        public CustomPacketPayload.Type<LicenceLoaded> type() {
            return TYPE;
        }
    }

    /** Client to server: a browser on {@code host} asks the server controller called {@code name} how it stands. */
    public record ControllerAsk(IHostAddress host, String name) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<ControllerAsk> TYPE = typeOf("controller_ask");
        public static final StreamCodec<RegistryFriendlyByteBuf, ControllerAsk> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeUtf(p.name(), MOST_TEXT);
                },
                buf -> new ControllerAsk(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT)));

        public ControllerAsk {
            name = TextBounds.clip(name, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<ControllerAsk> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: the server controller called {@code name} is asked, from {@code host}'s browser, to power its
     * server on ({@code 0}), off ({@code 1}) or reset it ({@code 2}).
     */
    public record ControllerAct(IHostAddress host, String name, int action) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<ControllerAct> TYPE = typeOf("controller_act");
        public static final StreamCodec<RegistryFriendlyByteBuf, ControllerAct> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeUtf(p.name(), MOST_TEXT);
                    buf.writeVarInt(p.action());
                },
                buf -> new ControllerAct(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT),
                        buf.readVarInt()));

        public ControllerAct {
            name = TextBounds.clip(name, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<ControllerAct> type() {
            return TYPE;
        }
    }

    /**
     * Server to client: how the server behind the controller called {@code name} stands, for {@code host}'s browser;
     * {@code found} false when no server answers to that name.
     *
     * @param server   the name its owner gave the server, else its hostname
     * @param hostname its hostname
     * @param mgmt     the controller's full name
     * @param address  the address it answers at
     * @param powered  whether its power is on
     * @param running  whether it is on with parts that make a computer
     * @param os       its system's name, empty for none
     * @param cpus     how many processors it holds
     * @param cpuMhz   their clock
     * @param ramMb    its memory
     * @param disks    how many disks it holds
     * @param screen   what is on its own screen
     * @param started  the steps its system has reached while it comes up, empty at any other time
     * @param readings what the controller reads of its parts, its power, its heat and its log
     */
    public record ControllerState(IHostAddress host, String name, boolean found, String server, String hostname,
                                  String mgmt, String address, boolean powered, boolean running, String os,
                                  int cpus, int cpuMhz, int ramMb, int disks, ServerControllers.Screen screen,
                                  List<Text> started, ControllerReadings readings) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<ControllerState> TYPE = typeOf("controller_state");
        public static final StreamCodec<RegistryFriendlyByteBuf, ControllerState> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeUtf(p.name(), MOST_TEXT);
                    buf.writeBoolean(p.found());
                    buf.writeUtf(p.server(), MOST_TEXT);
                    buf.writeUtf(p.hostname(), MOST_TEXT);
                    buf.writeUtf(p.mgmt(), MOST_TEXT);
                    buf.writeUtf(p.address(), MOST_TEXT);
                    buf.writeBoolean(p.powered());
                    buf.writeBoolean(p.running());
                    buf.writeUtf(p.os(), MOST_TEXT);
                    buf.writeVarInt(p.cpus());
                    buf.writeVarInt(p.cpuMhz());
                    buf.writeVarInt(p.ramMb());
                    buf.writeVarInt(p.disks());
                    buf.writeVarInt(p.screen().id());
                    STEPS.encode(buf, p.started());
                    ControllerReadings.STREAM_CODEC.encode(buf, p.readings());
                },
                buf -> new ControllerState(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT),
                        buf.readBoolean(), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readBoolean(), buf.readBoolean(), buf.readUtf(MOST_TEXT),
                        buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                        ServerControllers.Screen.byId(buf.readVarInt()), STEPS.decode(buf),
                        ControllerReadings.STREAM_CODEC.decode(buf)));

        public ControllerState {
            name = TextBounds.clip(name, MOST_TEXT);
            server = TextBounds.clip(server, MOST_TEXT);
            hostname = TextBounds.clip(hostname, MOST_TEXT);
            mgmt = TextBounds.clip(mgmt, MOST_TEXT);
            address = TextBounds.clip(address, MOST_TEXT);
            os = TextBounds.clip(os, MOST_TEXT);
            started = List.copyOf(started.size() > BootSequence.MOST_LINES
                    ? started.subList(0, BootSequence.MOST_LINES) : started);
        }

        /** No server answers to the name. */
        public static ControllerState none(final IHostAddress host, final String name) {
            return new ControllerState(host, name, false, "", "", "", "", false, false, "", 0, 0, 0, 0,
                    ServerControllers.Screen.DARK, List.of(), ControllerReadings.NONE);
        }

        @Override
        public CustomPacketPayload.Type<ControllerState> type() {
            return TYPE;
        }
    }

    /* A list of player names, as many as travel. */
    private static void writeNames(final RegistryFriendlyByteBuf buf, final List<String> names) {
        buf.writeVarInt(Math.min(names.size(), MOST_USERS));
        for (int i = 0; i < names.size() && i < MOST_USERS; i++) {
            buf.writeUtf(TextBounds.clip(names.get(i), MOST_NAME), MOST_NAME);
        }
    }

    private static List<String> readNames(final RegistryFriendlyByteBuf buf) {
        final int count = Math.min(buf.readVarInt(), MOST_USERS);
        final List<String> names = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            names.add(buf.readUtf(MOST_NAME));
        }
        return names;
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> typeOf(final String path) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path));
    }
}
