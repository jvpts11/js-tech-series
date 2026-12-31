/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.WindowChangesPayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.os.SharedGlass;
import dev.jstech.computers.os.WindowChange;
import dev.jstech.computers.os.WindowCopy;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What is typed and chosen on a screen a computer stands at before its desktop, as this player's copy of it: the boot
 * manager, the firmware's setup, an installer. It is the computer's, so each thing done here is told to the machine,
 * and what somebody else does at the same screen shows here as they do it.
 *
 * <p>A screen declares what it shares as a program does ({@link SharedFields}). It hears from the machine first, and
 * tells only what its player did: how a page comes up by itself is the same for everybody and nobody's to say.
 */
public final class SharedScreen {

    private final IHostAddress host;
    private final int number;
    private final Consumer<SharedFields> shares;
    /* What the machine has it show, null until the machine has said. */
    @Nullable
    private WindowCopy copy;
    /* Whether this player did something since somebody else last did. */
    private boolean touched;
    private int ticks;

    /** How often what was done is told, in ticks: often enough to read somebody's typing as they type. */
    private static final int TOLD_EVERY = 4;
    /** What a copy that has just come up says it was made on, which the machine answers with all there is. */
    private static final int NOTHING_YET = -1;

    /** The one on this player's screen, which what the machine says is for. */
    @Nullable
    private static SharedScreen open;

    /**
     * @param host   the machine
     * @param screen which of its screens this is
     * @param shares what is shared on it, asked for again each time, since it may turn a page
     */
    public SharedScreen(final IHostAddress host, final MonitorSessionMenu.Phase screen,
                        final Consumer<SharedFields> shares) {
        this.host = host;
        this.number = SharedGlass.numberOf(screen);
        this.shares = shares;
    }

    /** Takes what the machine says of the screen this player is at; ignored when they are at it no more. */
    public static void take(final WindowChangesPayload payload) {
        if (open != null && open.number == payload.window() && open.host.equals(payload.host())) {
            open.told(payload);
        }
    }

    /** Asks the machine what it shows, as it comes up on this player's screen; said again, it asks nothing. */
    public void opened() {
        if (open != this) {
            open = this;
            this.copy = null;
            this.send(NOTHING_YET, List.of());
        }
    }

    /** The player pressed a key or clicked: what the screen shows from now on is theirs to tell. */
    public void touched() {
        this.touched = true;
    }

    /** Tells the machine what the player did, a few times a second. */
    public void tick() {
        if (++this.ticks % TOLD_EVERY == 0) {
            this.tell();
        }
    }

    /** Tells the machine now, as the screen goes. */
    public void tell() {
        if (this.copy == null || !this.touched) {
            return;
        }
        final List<WindowChange> changes = this.copy.toTell(this.now());
        if (!changes.isEmpty()) {
            this.send(this.copy.revision(), changes);
        }
    }

    /** The screen has gone from this player's. */
    public void closed() {
        if (open == this) {
            open = null;
        }
    }

    /** Shows what {@code state} says, on a screen drawing a monitor's face in the world, which tells nothing back. */
    public void show(final String state) {
        if (!state.isEmpty()) {
            SharedFields.of(this.shares).read(state);
        }
    }

    private void told(final WindowChangesPayload payload) {
        if (payload.anew()) {
            final Map<String, String> fields = WindowChange.applied(Map.of(), payload.changes());
            if (this.copy == null) {
                this.copy = new WindowCopy(fields, payload.revision());
            } else {
                this.copy.told(fields, payload.revision());
            }
            this.show(KeptFields.stateOf(fields));
            return;
        }
        if (this.copy == null) {
            return;
        }
        if (payload.yours()) {
            this.copy.taken(payload.changes());
            return;
        }
        this.show(KeptFields.stateOf(this.copy.followed(payload.changes(), this.now())));
        this.touched = false;
    }

    private Map<String, String> now() {
        return KeptFields.of(SharedFields.of(this.shares).write());
    }

    private void send(final int madeOn, final List<WindowChange> changes) {
        PacketDistributor.sendToServer(new WindowChangesPayload(this.host, this.number, madeOn, false, false, changes));
    }
}
