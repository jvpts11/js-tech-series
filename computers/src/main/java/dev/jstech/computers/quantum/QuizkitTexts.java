/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** Every sentence of Quizkit, IMB's tool for quantum computers at the prompt. */
@TextHolder
public final class QuizkitTexts {

    public static final TextKey SUMMARY = TextKey.of("jsc.quizkit.summary",
            "the network's quantum computers, their jobs, and Shor's algorithm");
    public static final TextKey USAGE = TextKey.of("jsc.quizkit.usage", "quizkit backends | jobs | shor ADDRESS");
    public static final TextKey DESCRIPTION = TextKey.of("jsc.quizkit.description",
            "quizkit backends lists the quantum computers of this computer's network, what each processor takes and"
                    + " how it stands; quizkit jobs lists the problems they are on.");
    public static final TextKey DESCRIPTION_SHOR = TextKey.of("jsc.quizkit.description_shor",
            "quizkit shor ADDRESS runs Shor's algorithm on the public key of a wallet that spent before, and saves"
                    + " the key it finds as a wallet file, where this computer keeps its wallets. It takes a processor"
                    + " of 2,330 logical qubits, and this computer has to stay on.");
    public static final TextKey EXAMPLE_BACKENDS = TextKey.of("jsc.quizkit.example.backends",
            "the network's quantum computers");
    public static final TextKey EXAMPLE_SHOR = TextKey.of("jsc.quizkit.example.shor",
            "find the key of a wallet whose public key is on the chain");
    public static final TextKey CANNOT = TextKey.of("jsc.quizkit.cannot", "This machine is on no network.");
    public static final TextKey BANNER = TextKey.of("jsc.quizkit.banner", "Quizkit %s, IMB");
    public static final TextKey NAME = TextKey.of("jsc.quizkit.column.name", "NAME");
    public static final TextKey QUBITS = TextKey.of("jsc.quizkit.column.qubits", "QUBITS");
    public static final TextKey GATES = TextKey.of("jsc.quizkit.column.gates", "GATES");
    public static final TextKey STATUS = TextKey.of("jsc.quizkit.column.status", "STATUS");
    public static final TextKey JOBS = TextKey.of("jsc.quizkit.column.jobs", "JOBS");
    public static final TextKey PROBLEM = TextKey.of("jsc.quizkit.column.problem", "PROBLEM");
    public static final TextKey ON = TextKey.of("jsc.quizkit.column.on", "ON");
    public static final TextKey DONE = TextKey.of("jsc.quizkit.column.done", "DONE");
    public static final TextKey NO_BACKENDS = TextKey.of("jsc.quizkit.no_backends",
            "No quantum computer on this network.");
    public static final TextKey NO_JOBS = TextKey.of("jsc.quizkit.no_jobs",
            "No job on the network's quantum computers.");
    public static final TextKey SENT = TextKey.of("jsc.quizkit.sent",
            "Searching for the key of %s. It is saved as %s once it is found; this computer has to stay on.");
    public static final TextKey SWITCHED_OFF = TextKey.of("jsc.quizkit.switched_off",
            "This server keeps every wallet safe from quantum computers.");
    public static final TextKey NO_NETWORK = TextKey.of("jsc.quizkit.no_network",
            "This computer is on no network with its Mainframe running.");
    public static final TextKey NO_WALLET = TextKey.of("jsc.quizkit.no_wallet", "%s is no wallet's address.");
    public static final TextKey QUANTUM_SAFE = TextKey.of("jsc.quizkit.quantum_safe",
            "%s signs with ML-DSA: no quantum computer finds its key.");
    public static final TextKey NOT_EXPOSED = TextKey.of("jsc.quizkit.not_exposed",
            "%s never spent anything, so its public key is not on the chain: there is nothing to start from.");
    public static final TextKey TOO_SMALL = TextKey.of("jsc.quizkit.too_small",
            "It takes %s logical qubits and %s gates, and no quantum computer of this network has them.");
    public static final TextKey SEARCHED = TextKey.of("jsc.quizkit.searched",
            "The network is searching for the key of %s already.");

    private QuizkitTexts() {
    }
}
