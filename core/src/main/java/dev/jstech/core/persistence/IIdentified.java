/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.persistence;

import java.util.List;
import org.jetbrains.annotations.ApiStatus;

/**
 * A thing that carries identities ({@link Identity}) and can be told apart from a copy of it: an item in a machine's
 * slot, or the machine itself.
 */
@ApiStatus.Experimental
public interface IIdentified {

    /** The identities it carries now; none for a thing nothing has named yet. */
    List<Identity> identities();

    /**
     * It is a copy of a thing that is elsewhere, so it becomes a thing of its own: every identity it carries is given
     * anew, and whatever the world keeps under the old ones is copied under the new, so neither loses anything.
     */
    void becomeItsOwn();
}
