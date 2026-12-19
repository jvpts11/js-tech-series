/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.virt;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.uuid.NodeUuid;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * A guest of a machine as a computer of its own (computers/docs/design/virtual-machines.md): every question asked of it
 * is put to its machine with the guest in focus, so what it answers (its programs, its services, its system, its
 * files) is the guest's, and only its node, which its address is leased for, is its own.
 *
 * <p>Made as a proxy of the machine's interface rather than a class spelling out each of its many questions: every one
 * is answered the same way, so the one rule here stays true of questions the interface gains later.
 */
public final class GuestHosts {

    private GuestHosts() {
    }

    /** The guest {@code guest} of {@code machine}, with its own node {@code node}. */
    public static IOsHost of(final IOsHost machine, final GuestKey guest, final NodeUuid node) {
        return (IOsHost) Proxy.newProxyInstance(IOsHost.class.getClassLoader(), new Class<?>[] {IOsHost.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "nodeUuid" -> node;
                    case "equals" -> proxy == arguments[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "toString" -> "guest " + guest.number() + (guest.zone() ? " (zone)" : "") + " of " + machine;
                    default -> machine.asItself(() -> machine.asGuest(guest, () -> call(method, machine, arguments)));
                });
    }

    /* Asks {@code machine} what {@code method} asks, as the code it calls would throw what it throws. */
    private static Object call(final Method method, final IOsHost machine, final Object[] arguments) {
        try {
            return method.invoke(machine, arguments);
        } catch (final InvocationTargetException thrown) {
            if (thrown.getCause() instanceof RuntimeException unchecked) {
                throw unchecked;
            }
            if (thrown.getCause() instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException(thrown.getCause());
        } catch (final IllegalAccessException denied) {
            throw new IllegalStateException(denied);
        }
    }
}
