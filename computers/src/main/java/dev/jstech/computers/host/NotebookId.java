/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.host;

import java.util.Objects;
import java.util.UUID;
import org.jetbrains.annotations.ApiStatus;

/**
 * A notebook's identity: its machine is kept by it on the server, the same machine whether the notebook is carried or
 * stands on a desk (computers/docs/design/computers.md).
 */
@ApiStatus.Experimental
public record NotebookId(UUID value) {

    public NotebookId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static NotebookId random() {
        return new NotebookId(UUID.randomUUID());
    }
}
