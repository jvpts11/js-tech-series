/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.slurry;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * Why Slurry's queue takes no job (computers/docs/design/servers-and-racks.md), said the same at the prompt and in the
 * Cluster Manager: how many nodes it wanted and how many there are, or what it was asked to work on that is not there.
 */
@TextHolder
public final class SlurryTexts {

    public static final TextKey SENT = TextKey.of("jsc.slurry.sent", "In the Slurry queue as job %s");
    public static final TextKey NOT_YET = TextKey.of("jsc.slurry.refused.not_yet",
            "The queue takes no jobs of that kind yet");
    public static final TextKey TOO_FEW_NODES = TextKey.of("jsc.slurry.refused.too_few_nodes",
            "Nodes needed: %s; %s has %s");
    public static final TextKey TOO_FEW_UP = TextKey.of("jsc.slurry.refused.too_few_up",
            "Nodes needed: %s; up on %s: %s");
    public static final TextKey NO_NODE_UP = TextKey.of("jsc.slurry.refused.no_node_up",
            "No node of the machine is up");
    public static final TextKey NO_MACHINE = TextKey.of("jsc.slurry.refused.no_machine",
            "No supercomputer on the network to run it");
    public static final TextKey NO_MACHINE_CALLED = TextKey.of("jsc.slurry.refused.no_machine_called",
            "No supercomputer called %s on the network");
    public static final TextKey NO_SURVEY = TextKey.of("jsc.slurry.refused.no_survey", "No survey numbered %s");
    public static final TextKey SURVEY_NEEDS_EXA = TextKey.of("jsc.slurry.refused.survey_needs_exa",
            "A survey that wide needs a supercomputer of the Exa");
    public static final TextKey QUEUED_ALREADY = TextKey.of("jsc.slurry.refused.queued_already",
            "Job %s trains that model on that dataset already");

    private SlurryTexts() {
    }
}
