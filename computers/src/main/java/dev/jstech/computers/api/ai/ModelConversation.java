/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.ai;

import java.util.UUID;
import org.jetbrains.annotations.ApiStatus;

/**
 * A conversation with a language model, as the machine that answers it holds it (computers/docs/design/ai.md). It takes
 * room on the machine's cards beside the model's weights, more with every token of it, and gives it all back once it is
 * forgotten. One left alone waits in the machine's memory when the cards are full, and comes back when it is answered.
 *
 * @param id     which conversation it is, the same every time it is answered
 * @param title  what it is called, as the machine lists it
 * @param holder whose it is, as the machine lists them
 * @param tokens how long it is now, everything the model reads of it counted
 */
@ApiStatus.Experimental
public record ModelConversation(UUID id, String title, String holder, long tokens) {
}
