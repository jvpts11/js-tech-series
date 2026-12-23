/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus;

/**
 * Something that answers what Frames 12's Autopilot could not: a question that asks for none of the few things the
 * small model on the computer's neural processor does. It is registered with {@link AutopilotAnswerers} from client
 * setup, and runs on the client of the player who asked.
 */
@ApiStatus.Experimental
public interface IAutopilotAnswerer {

    /** What answers, as the foot of Autopilot's pane names it: {@code Claude}. */
    Component name();

    /**
     * Whether it can answer this player on {@code computer} now; when none can, Autopilot says what it does itself. It
     * is asked as the pane is drawn, so it reads what it already knows and never goes out to find out.
     */
    boolean ready(IHostAddress computer);

    /**
     * Answers {@code question}, now or later, into {@code reply}. The client goes on drawing meanwhile, so anything
     * that takes time is done on a thread of its own.
     */
    void answer(IHostAddress computer, String question, IReply reply);

    /** Where an answer is written; each call may come from any thread. */
    interface IReply {

        /** Shows the answer as far as it has come, in place of what was shown of it before. */
        void soFar(String text);

        /** The answer is whole: the player may ask again. */
        void done(String text);

        /** There is no answer, and why: the player may ask again. */
        void failed(Component why);
    }
}
