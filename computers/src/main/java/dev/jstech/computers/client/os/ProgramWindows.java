/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.host.IHostAddress;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The windows of one program that are up, by the machine each is a window of, for the server's answers to find them.
 *
 * <p>There is more than one more often than it seems: a monitor in the world draws its machine's desktop with windows
 * of its own, while the player sits at another machine's screen with the same program open. An answer says which
 * machine it is about, and is for every window of the program there ({@link #each}), or for the one that asked last
 * ({@link #asker}) when what it says is for that window alone.
 *
 * <p>A window is not kept from going by being here: the desktop it is on holds it.
 *
 * @param <A> the program
 */
final class ProgramWindows<A> {

    /* The windows of each machine, the one that asked last at the end. */
    private final Map<IHostAddress, List<WeakReference<A>>> up = HostMemory.ofAll();

    /**
     * Sends the server what {@code window}, one of the machine at {@code host}, asks, or asks it to do. One drawn on a
     * monitor's face in the world asks as {@link FaceReach} lets it, which its program sees to as it is drawn.
     */
    void ask(final IHostAddress host, final A window, final CustomPacketPayload question) {
        this.asks(host, window);
        PacketDistributor.sendToServer(question);
    }

    /** Takes in that {@code window} asks something next, sent by a page of its own: what is answered is for it. */
    void asks(final IHostAddress host, final A window) {
        final List<WeakReference<A>> there = this.up.computeIfAbsent(host, at -> new ArrayList<>());
        there.removeIf(one -> one.refersTo(null) || one.refersTo(window));
        there.add(new WeakReference<>(window));
    }

    /** Hands {@code answer} every window of the machine at {@code host}. */
    void each(final IHostAddress host, final Consumer<A> answer) {
        for (final WeakReference<A> one : List.copyOf(this.up.getOrDefault(host, List.of()))) {
            final A window = one.get();
            if (window != null) {
                answer.accept(window);
            }
        }
    }

    /** The window of the machine at {@code host} that asked last, or null with none up. */
    @Nullable
    A asker(final IHostAddress host) {
        final List<WeakReference<A>> there = this.up.getOrDefault(host, List.of());
        for (int i = there.size() - 1; i >= 0; i--) {
            final A window = there.get(i).get();
            if (window != null) {
                return window;
            }
        }
        return null;
    }

    /** Takes in that {@code window} was closed: nothing more is for it. */
    void closed(final IHostAddress host, final A window) {
        final List<WeakReference<A>> there = this.up.get(host);
        if (there != null) {
            there.removeIf(one -> one.refersTo(null) || one.refersTo(window));
        }
    }
}
