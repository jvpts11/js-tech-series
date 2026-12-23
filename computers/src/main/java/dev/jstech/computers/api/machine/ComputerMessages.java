/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ComputerAccess;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The messages a program's window sends the computer it is open on.
 *
 * <p>A window lives on its player's game and the computer on the server, so what a program does to its computer goes
 * over as a payload. A payload can be sent by anybody with a changed game, naming any computer; registered here, it
 * is handled only when its sender has that computer's screen open, on the server's thread, and it finds the computer
 * already looked up. One that does not pass is dropped. An answer goes back as any payload to a player does.
 *
 * <pre>{@code
 * final PayloadRegistrar registrar = event.registrar("1");
 * ComputerMessages.register(registrar, SaveNote.TYPE, SaveNote.CODEC, SaveNote::computer,
 *         (note, player, computer) -> computer.files().write("notes.txt", note.text()));
 * }</pre>
 */
public final class ComputerMessages {

    private ComputerMessages() {
    }

    /** What a message does, on the server's thread. */
    @FunctionalInterface
    public interface IHandler<P extends CustomPacketPayload> {

        /** Does what {@code message} asks of {@code computer}, whose screen {@code sender} has open. */
        void handle(P message, ServerPlayer sender, IComputer computer);
    }

    /**
     * Registers a payload a window sends, in the register event of payload handlers.
     *
     * @param computer reads from a message the address of the computer it is for
     */
    public static <P extends CustomPacketPayload> void register(
            final PayloadRegistrar registrar, final CustomPacketPayload.Type<P> type,
            final StreamCodec<? super RegistryFriendlyByteBuf, P> codec, final Function<P, IHostAddress> computer,
            final IHandler<P> handler) {
        ComputerAccess.accept(registrar, type, codec, ComputerAccess.machine(computer),
                (message, sender, level) -> Computers.at(level, computer.apply(message))
                        .ifPresent(found -> handler.handle(message, sender, found)));
    }
}
