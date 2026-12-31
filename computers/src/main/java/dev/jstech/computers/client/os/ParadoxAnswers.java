/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.paradox.ParadoxFactsPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxNetworkPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxSentPayload;

/** Hands what the server answers to the windows of Visual Paradox that are open on the computer that asked. */
public final class ParadoxAnswers {

    private ParadoxAnswers() {
    }

    public static void facts(final ParadoxFactsPayload payload) {
        ParadoxApp.facts(payload);
    }

    public static void network(final ParadoxNetworkPayload payload) {
        ParadoxApp.network(payload);
    }

    public static void sent(final ParadoxSentPayload payload) {
        ParadoxApp.sent(payload);
    }

    public static void missing(final ParadoxMissingPayload payload) {
        ParadoxApp.missing(payload);
    }
}
