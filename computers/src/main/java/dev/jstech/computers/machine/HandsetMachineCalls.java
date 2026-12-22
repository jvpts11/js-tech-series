/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.portable.app.HandsetCalls;
import dev.jstech.computers.vm.system.MemberId;
import java.util.Map;

/**
 * The calls of the phone library on a computer, which answers for the telephone Virtual Studio's emulator shows
 * (computers/docs/design/sigma.md). A machine that is no computer reaches none, and stops the app that asks.
 */
final class HandsetMachineCalls {

    private HandsetMachineCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        HandsetCalls.all().forEach((id, answer) -> MachineCalls.bind(bindings, MachineServices::handset, id.owner(),
                id.name(), (phone, call, target, arguments, line) -> answer.of(phone, arguments),
                id.parameters().toArray(String[]::new)));
    }
}
