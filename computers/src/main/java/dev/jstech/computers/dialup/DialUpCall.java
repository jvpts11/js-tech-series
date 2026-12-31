/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import dev.jstech.computers.hardware.ModemModel;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;

/**
 * A telephone call between two modems: who dialled whom, the speed the two agreed on, and whether the modems are still
 * shaking hands or the call is up. While it is up the two networks are federated, at the call's speed.
 */
public final class DialUpCall {

    private final BlockPos caller;
    private final BlockPos answerer;
    private final NetworkUuid callerNetwork;
    private final NetworkUuid answerNetwork;
    private final String callerNumber;
    private final String answerNumber;
    private final ModemModel model;
    private final long dialledAt;
    /* What the caller signs in with, asked for once the modems agree, and who is told when it is turned down. */
    private final String password;
    private final Consumer<Text> turnedDown;
    private long upAt = -1L;

    DialUpCall(final BlockPos caller, final BlockPos answerer, final NetworkUuid callerNetwork,
               final NetworkUuid answerNetwork, final String callerNumber, final String answerNumber,
               final ModemModel model, final long dialledAt, final String password, final Consumer<Text> turnedDown) {
        this.caller = caller.immutable();
        this.answerer = answerer.immutable();
        this.callerNetwork = Objects.requireNonNull(callerNetwork, "callerNetwork");
        this.answerNetwork = Objects.requireNonNull(answerNetwork, "answerNetwork");
        this.callerNumber = callerNumber;
        this.answerNumber = answerNumber;
        this.model = model;
        this.dialledAt = dialledAt;
        this.password = Objects.requireNonNullElse(password, "");
        this.turnedDown = Objects.requireNonNull(turnedDown, "turnedDown");
    }

    /** The computer that dialled. */
    public BlockPos caller() {
        return caller;
    }

    /** The computer that answered. */
    public BlockPos answerer() {
        return answerer;
    }

    public NetworkUuid callerNetwork() {
        return callerNetwork;
    }

    public NetworkUuid answerNetwork() {
        return answerNetwork;
    }

    /** The number of the modem that dialled. */
    public String callerNumber() {
        return callerNumber;
    }

    /** The number dialled. */
    public String answerNumber() {
        return answerNumber;
    }

    /** The modem the call runs at: the slower of the two. */
    public ModemModel model() {
        return model;
    }

    /** The game tick the number was dialled at. */
    public long dialledAt() {
        return dialledAt;
    }

    /** Whether the modems have agreed and the call is up. */
    public boolean up() {
        return upAt >= 0;
    }

    /** The game tick the call came up at, or -1 while the modems still shake hands. */
    public long upAt() {
        return upAt;
    }

    /** Whether {@code computer} is one end of the call. */
    public boolean involves(final BlockPos computer) {
        return caller.equals(computer) || answerer.equals(computer);
    }

    /** Whether the handshake has lasted long enough, at game tick {@code now}, for the call to come up. */
    boolean agreedBy(final long now) {
        return !up() && now - dialledAt >= model.connectTicks();
    }

    /** What the caller signs in with. */
    String password() {
        return password;
    }

    /** Tells what dialled it why it was turned down. */
    void turnedDown(final Text why) {
        turnedDown.accept(why);
    }

    void connect(final long now) {
        this.upAt = now;
    }
}
