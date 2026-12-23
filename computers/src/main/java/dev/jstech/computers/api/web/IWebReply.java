/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.web;

import dev.jstech.core.text.Text;
import org.jetbrains.annotations.ApiStatus;

/** Who is told what came of asking a site from a computer: one of the two, once, on the server's thread. */
@ApiStatus.Experimental
public interface IWebReply {

    /** The site answered, whatever its status says. */
    void answered(WebAnswer answer);

    /** Nothing answered: no such name, no way there, a firewall or a certificate in the way. */
    void refused(Text why);
}
