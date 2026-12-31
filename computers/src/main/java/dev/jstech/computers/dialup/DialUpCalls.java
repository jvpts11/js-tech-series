/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.hardware.ModemModel;
import dev.jstech.computers.wan.FederationEdge;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.FailoverRole;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The telephone calls of one dimension (computers/docs/design/internet.md). A modem dials a number; the computer whose
 * modem answers at it, in the same dimension, picks up if its modem answers; the two modems shake hands for as long as
 * the slower one takes, and the password is looked at. Then, while the call lasts, the two networks are federated at
 * the call's speed and lag, each network doing on the other what that side allows. A call ends when either side hangs
 * up, or a computer goes off, loses its modem or its network, or its chunk is unloaded: the modem's NO CARRIER. Never
 * saved: calls drop when the world stops, as real ones do.
 */
@TextHolder
public final class DialUpCalls {

    private final List<DialUpCall> calls = new ArrayList<>();

    /** The port a call is published under: a computer is no gateway, so no gateway port is taken. */
    public static final int PORT = 0;
    static final TextKey NO_MODEM = TextKey.of("jsc.dialup.no_modem", "No modem is installed on this computer");
    static final TextKey BAD_NUMBER = TextKey.of("jsc.dialup.bad_number",
            "%s is no telephone number: three digits, a hyphen and four, as 555-0142");
    static final TextKey NO_ANSWER = TextKey.of("jsc.dialup.no_answer", "NO ANSWER: nothing answers at %s");
    static final TextKey BUSY = TextKey.of("jsc.dialup.busy", "BUSY: the line at %s is in a call");
    static final TextKey IN_CALL = TextKey.of("jsc.dialup.in_call", "This modem is in a call already");
    static final TextKey OWN_NUMBER = TextKey.of("jsc.dialup.own_number", "%s is this modem's own number");
    static final TextKey NO_NETWORK = TextKey.of("jsc.dialup.no_network",
            "This computer is on no network with a Mainframe of its own to federate");
    static final TextKey FAR_NO_NETWORK = TextKey.of("jsc.dialup.far_no_network",
            "The computer at %s is on no network with a Mainframe of its own");
    static final TextKey SAME_NETWORK = TextKey.of("jsc.dialup.same_network",
            "The computer at %s is on this network already");
    static final TextKey WRONG_PASSWORD = TextKey.of("jsc.dialup.wrong_password",
            "The computer at %s did not accept the user name and password");
    static final TextKey NOT_ANSWERING = TextKey.of("jsc.dialup.not_answering",
            "NO ANSWER: the modem at %s does not take calls");
    static final TextKey NO_CARRIER = TextKey.of("jsc.dialup.no_carrier", "NO CARRIER");
    static final TextKey HUNG_UP = TextKey.of("jsc.dialup.hung_up", "hung up");
    static final TextKey CALLER_DROPPED = TextKey.of("jsc.dialup.caller_dropped", "the caller was disconnected");
    static final TextKey CALL_OUT = TextKey.of("jsc.event_log.dialup_out",
            "Dial-up call to %s (%s) connected at %s bps");
    static final TextKey CALL_IN = TextKey.of("jsc.event_log.dialup_in",
            "Dial-up call from %s (%s) connected at %s bps");
    static final TextKey CALL_ENDED = TextKey.of("jsc.event_log.dialup_ended", "Dial-up call with %s ended: %s");
    /* What a telephone line is: the Vintage's long-distance line, one item a tick at most, paced slower by a call. */
    private static final DataLink TELEPHONE = new DataLink(DataLine.LONG_DISTANCE, HardwareEra.VINTAGE);
    /* What the answering network may do on the caller's: nothing, as a dialler only reaches out. */
    private static final PortSettings CALLER_SIDE = PortSettings.of(0).withOn(true);
    /* Per dimension, held only as long as the dimension itself. */
    private static final Map<ServerLevel, DialUpCalls> PER_LEVEL = new WeakHashMap<>();

    private DialUpCalls() {
    }

    /** The calls of {@code level}. */
    public static DialUpCalls of(final ServerLevel level) {
        return PER_LEVEL.computeIfAbsent(level, ignored -> new DialUpCalls());
    }

    /** Moves every dimension's calls on once a server tick, and lets them go when the server stops. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> tickAll(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> PER_LEVEL.clear());
    }

    /**
     * Dials {@code number} from {@code caller}'s modem, signing in with {@code password}; why not, if the call cannot
     * even start. A call that starts shakes hands first and comes up later, or is turned down then for its password,
     * which {@link DialUpState#takeRefusal} answers.
     */
    public Optional<Text> dial(final ServerLevel level, final AbstractComputerBlockEntity caller, final String number,
                               final String password) {
        final DialUpState state = caller.console().dialUp();
        state.refused(Text.EMPTY, level.getGameTime());
        return dial(level, caller, number, password, why -> state.refused(why, level.getGameTime()));
    }

    /**
     * The same, telling {@code turnedDown} why when the far end does not accept the password. The far end asks for it
     * once the modems agree and not before, as a real one does, so a wrong one is heard of after the handshake.
     */
    public Optional<Text> dial(final ServerLevel level, final AbstractComputerBlockEntity caller, final String number,
                               final String password, final Consumer<Text> turnedDown) {
        final Text cannot = callerRefusal(level, caller, number);
        if (cannot != null) {
            return Optional.of(cannot);
        }
        final String shown = shown(number);
        final Optional<AbstractComputerBlockEntity> found = answering(level, number);
        if (found.isEmpty()) {
            return Optional.of(NO_ANSWER.with(shown));
        }
        final AbstractComputerBlockEntity answerer = found.get();
        final NetworkUuid home = caller.networkUuid();
        final Text refused = answererRefusal(level, answerer, home, shown);
        if (refused != null) {
            return Optional.of(refused);
        }
        final InstalledModem mine = caller.modem();
        final InstalledModem theirs = answerer.modem();
        calls.add(new DialUpCall(caller.getBlockPos(), answerer.getBlockPos(), home, answerer.networkUuid(),
                mine.number(), theirs == null ? shown : theirs.number(), ModemModel.agreed(mine.model(),
                theirs == null ? mine.model() : theirs.model()), level.getGameTime(), password, turnedDown));
        return Optional.empty();
    }

    /** Ends the call {@code computer} is in, if any, saying {@code why} in both networks' logs. */
    public void hangUp(final ServerLevel level, final BlockPos computer, final Text why) {
        callOf(computer).ifPresent(call -> end(level, call, why));
    }

    /** The call {@code computer} is in, dialled or answered. */
    public Optional<DialUpCall> callOf(final BlockPos computer) {
        for (final DialUpCall call : calls) {
            if (call.involves(computer)) {
                return Optional.of(call);
            }
        }
        return Optional.empty();
    }

    /** What the far end of {@code call}, seen from {@code computer}, is called: its network's name, else its number. */
    public static String farName(final ServerLevel level, final DialUpCall call, final BlockPos computer) {
        final boolean dialled = call.caller().equals(computer);
        final NetworkUuid far = dialled ? call.answerNetwork() : call.callerNetwork();
        final String number = dialled ? call.answerNumber() : call.callerNumber();
        return NetworkNames.of(level.getServer(), far).orElse(number);
    }

    /** The number of the far end of {@code call}, seen from {@code computer}. */
    public static String farNumber(final DialUpCall call, final BlockPos computer) {
        return call.caller().equals(computer) ? call.answerNumber() : call.callerNumber();
    }

    /** Why a call ended when its own side hung up. */
    public static Text hungUp() {
        return HUNG_UP.text();
    }

    /** Why a call ended when the answering side disconnected the caller. */
    public static Text callerDropped() {
        return CALLER_DROPPED.text();
    }

    /** {@code number} written as the directory writes numbers, 555-0142; as typed when it is none. */
    public static String shown(final String number) {
        final String digits = TelephoneNumbers.digits(number);
        return digits.isEmpty() ? number : digits.substring(0, 3) + "-" + digits.substring(3);
    }

    /*
     * Why {@code caller} cannot dial {@code number} at all, before anything answers: no modem, a number that is no
     * number or its own, a call under way, no network of its own; null when it may.
     */
    @Nullable
    private Text callerRefusal(final ServerLevel level, final AbstractComputerBlockEntity caller,
                               final String number) {
        final InstalledModem mine = caller.modem();
        if (mine == null) {
            return NO_MODEM.text();
        }
        if (!TelephoneNumbers.valid(number)) {
            return BAD_NUMBER.with(number);
        }
        if (TelephoneNumbers.same(number, mine.number())) {
            return OWN_NUMBER.with(shown(number));
        }
        if (callOf(caller.getBlockPos()).isPresent()) {
            return IN_CALL.text();
        }
        final NetworkUuid home = caller.networkUuid();
        return home == null || !owned(level, home) ? NO_NETWORK.text() : null;
    }

    /*
     * Why {@code answerer}, found at the number {@code shown}, does not pick up a call from the network {@code home}:
     * in a call, not answering, no network or the caller's own; null when it does.
     */
    @Nullable
    private Text answererRefusal(final ServerLevel level, final AbstractComputerBlockEntity answerer,
                                 final NetworkUuid home, final String shown) {
        if (callOf(answerer.getBlockPos()).isPresent()) {
            return BUSY.with(shown);
        }
        final DialUpServer server = answerer.console().dialUp().server();
        if (!server.allow() || !answerer.isRunning()) {
            return NOT_ANSWERING.with(shown);
        }
        final NetworkUuid far = answerer.networkUuid();
        if (far == null || !owned(level, far)) {
            return FAR_NO_NETWORK.with(shown);
        }
        return far.equals(home) ? SAME_NETWORK.with(shown) : null;
    }

    private static void tickAll(final MinecraftServer server) {
        for (final ServerLevel level : server.getAllLevels()) {
            final DialUpCalls here = PER_LEVEL.get(level);
            if (here != null && !here.calls.isEmpty()) {
                here.tick(level);
            }
        }
    }

    private void tick(final ServerLevel level) {
        final long now = level.getGameTime();
        // The calls that end do so after the pass, so the list is walked as it is, not copied each tick.
        List<DialUpCall> dropped = null;
        List<DialUpCall> turnedDown = null;
        for (final DialUpCall call : calls) {
            final AbstractComputerBlockEntity caller = computer(level, call.caller());
            final AbstractComputerBlockEntity answerer = computer(level, call.answerer());
            if (!holds(level, caller, call.callerNetwork(), call.callerNumber())
                    || !holds(level, answerer, call.answerNetwork(), call.answerNumber())
                    || !answerer.console().dialUp().server().allow()) {
                dropped = dropped == null ? new ArrayList<>() : dropped;
                dropped.add(call);
                continue;
            }
            if (call.agreedBy(now)) {
                if (!answerer.console().dialUp().server().admits(call.password())) {
                    turnedDown = turnedDown == null ? new ArrayList<>() : turnedDown;
                    turnedDown.add(call);
                    continue;
                }
                connected(level, call, caller, answerer, now);
            }
            if (call.up()) {
                publish(level, call, answerer.console().dialUp().server().rights(), now);
            }
        }
        if (dropped != null) {
            dropped.forEach(call -> end(level, call, NO_CARRIER.text()));
        }
        if (turnedDown != null) {
            for (final DialUpCall call : turnedDown) {
                final Text why = WRONG_PASSWORD.with(shown(call.answerNumber()));
                end(level, call, why);
                call.turnedDown(why);
            }
        }
    }

    /* The modems agreed: the call is up, both networks' logs say so, and the caller's connection takes its name. */
    private static void connected(final ServerLevel level, final DialUpCall call,
                                  final AbstractComputerBlockEntity caller, final AbstractComputerBlockEntity answerer,
                                  final long now) {
        call.connect(now);
        final String bps = String.format(Locale.ROOT, "%,d", call.model().bitsPerSecond());
        final String reached = farName(level, call, call.caller());
        caller.logCall(level, EventLevel.INFO, CALL_OUT.with(reached, call.answerNumber(), bps));
        answerer.logCall(level, EventLevel.INFO, CALL_IN.with(farName(level, call, call.answerer()),
                call.callerNumber(), bps));
        nameConnection(caller, call.answerNumber(), reached);
        caller.callChanged();
        answerer.callChanged();
    }

    /* Both sides of the federation the call makes, said again this tick so it stands one more. */
    private static void publish(final ServerLevel level, final DialUpCall call, final PortSettings granted,
                                final long now) {
        final FederationEdge.Pace pace = new FederationEdge.Pace(call.model().ticksPerItem(),
                call.model().lagTicks());
        final WanFederation federation = WanFederation.of(level);
        federation.publish(new FederationEdge(call.callerNetwork(), call.answerNetwork(), call.caller().asLong(), PORT,
                call.answerer().asLong(), PORT, TELEPHONE, 1L, CALLER_SIDE, pace), now);
        federation.publish(new FederationEdge(call.answerNetwork(), call.callerNetwork(), call.answerer().asLong(),
                PORT, call.caller().asLong(), PORT, TELEPHONE, 1L, granted, pace), now);
    }

    private void end(final ServerLevel level, final DialUpCall call, final Text why) {
        calls.remove(call);
        final WanFederation federation = WanFederation.of(level);
        federation.withdraw(call.caller().asLong(), PORT);
        federation.withdraw(call.answerer().asLong(), PORT);
        tell(level, call.caller(), call.callerNetwork(), CALL_ENDED.with(farName(level, call, call.caller()), why));
        tell(level, call.answerer(), call.answerNetwork(), CALL_ENDED.with(farName(level, call, call.answerer()),
                why));
        // Both ends' modem lights go out, those whose computers are still there.
        for (final BlockPos end : List.of(call.caller(), call.answerer())) {
            final AbstractComputerBlockEntity computer = computer(level, end);
            if (computer != null) {
                computer.callChanged();
            }
        }
    }

    /* Writes a line in the log of the network {@code network}, through its computer when that is still there. */
    private static void tell(final ServerLevel level, final BlockPos pos, final NetworkUuid network,
                             final Text message) {
        final AbstractComputerBlockEntity computer = computer(level, pos);
        if (computer != null) {
            computer.logCall(level, EventLevel.WARN, message);
        } else {
            NetworkEvents.record(level, network, EventLevel.WARN, null, "", message);
        }
    }

    /* A connection still named as every new one is takes the name of the network it reached. */
    private static void nameConnection(final AbstractComputerBlockEntity caller, final String number,
                                       final String farName) {
        final DialUpState state = caller.console().dialUp();
        final List<DialUpConnection> connections = state.connections();
        for (int i = 0; i < connections.size(); i++) {
            final DialUpConnection connection = connections.get(i);
            if (connection.unnamed() && TelephoneNumbers.same(connection.number(), number) && !farName.isEmpty()) {
                state.set(i, connection.named(farName));
                caller.setChanged();
            }
        }
    }

    /* Whether {@code computer} is still there, running, on its network, with its modem of that number. */
    private static boolean holds(final ServerLevel level, @Nullable final AbstractComputerBlockEntity computer,
                                 final NetworkUuid network, final String number) {
        if (computer == null || !computer.isRunning() || !network.equals(computer.networkUuid())
                || !owned(level, network)) {
            return false;
        }
        final InstalledModem modem = computer.modem();
        return modem != null && TelephoneNumbers.same(modem.number(), number);
    }

    /* The running computer whose modem answers at {@code number} in this dimension, its chunk loaded. */
    private static Optional<AbstractComputerBlockEntity> answering(final ServerLevel level, final String number) {
        final Optional<TelephoneDirectory.Line> line = TelephoneDirectory.find(level, number);
        if (line.isEmpty() || !line.get().dimension().equals(level.dimension().location().toString())) {
            return Optional.empty();
        }
        final AbstractComputerBlockEntity computer = computer(level, line.get().blockPos());
        if (computer == null) {
            return Optional.empty();
        }
        final InstalledModem modem = computer.modem();
        return modem != null && TelephoneNumbers.same(modem.number(), number) ? Optional.of(computer)
                : Optional.empty();
    }

    @Nullable
    private static AbstractComputerBlockEntity computer(final ServerLevel level, final BlockPos pos) {
        return Loaded.blockEntity(level, pos) instanceof AbstractComputerBlockEntity computer ? computer : null;
    }

    private static boolean owned(final ServerLevel level, final NetworkUuid network) {
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        // A standby that took the network over runs it as its owner did.
        return mainframe != null && (mainframe.ownsANetwork()
                || mainframe.isRunning() && mainframe.failoverRole() == FailoverRole.ACTIVE);
    }
}
