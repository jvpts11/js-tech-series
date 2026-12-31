/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.supercomputer;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** Why the computer did not take a server into one of the Cluster Manager's groups. */
@TextHolder
final class ClusterAnswerTexts {

    static final TextKey NO_NAME = TextKey.of("jsc.cluster.add.no_name", "Not added: say which server");
    static final TextKey NO_SERVER = TextKey.of("jsc.cluster.add.no_server",
            "Not added: no server called %s on the networks reached from here");
    static final TextKey WRONG_PASSWORD = TextKey.of("jsc.cluster.add.wrong_password",
            "Not added: that is not the admin password of %s");

    private ClusterAnswerTexts() {
    }
}
