/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import dev.jstech.computers.hardware.ModemModel;
import java.util.Objects;

/**
 * The modem a computer has in it.
 *
 * @param model  which modem it is
 * @param number the telephone number it answers at, empty until the server has given it one
 */
public record InstalledModem(ModemModel model, String number) {

    public InstalledModem {
        Objects.requireNonNull(model, "model");
        number = Objects.requireNonNullElse(number, "");
    }
}
