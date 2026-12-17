/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.virt;

/**
 * One virtual machine a server holds: its name and number, the system it runs, the processor cores and memory it is
 * given while it runs, and whether it runs, since which tick.
 *
 * @param name     the guest's name, which its commands and its console go by
 * @param number   its number on the host, from one
 * @param systemId the id of the system it runs, or empty for a container that shares the host's
 * @param vcpus    the processor cores it is given
 * @param memoryMb the memory it is given, in megabytes
 * @param running  whether it runs
 * @param since    the game tick it was started at, for its uptime
 */
public record GuestVm(String name, int number, String systemId, int vcpus, int memoryMb, boolean running,
                      long since) {

    /** The longest name a guest can have, as the hypervisors' own lists leave room for. */
    public static final int NAME_MAX = 24;

    public GuestVm {
        name = name == null ? "" : name;
        systemId = systemId == null ? "" : systemId;
        vcpus = Math.max(1, vcpus);
        memoryMb = Math.max(1, memoryMb);
    }

    /** The same guest, started at {@code tick}. */
    public GuestVm started(final long tick) {
        return new GuestVm(name, number, systemId, vcpus, memoryMb, true, tick);
    }

    /** The same guest, stopped. */
    public GuestVm stopped() {
        return new GuestVm(name, number, systemId, vcpus, memoryMb, false, 0L);
    }

    /** The same guest given {@code cores} and {@code mb} instead. */
    public GuestVm resized(final int cores, final int mb) {
        return new GuestVm(name, number, systemId, cores, mb, running, since);
    }

    /** Whether {@code candidate} is a name a guest can have: letters, digits, dash and underscore, not too long. */
    public static boolean validName(final String candidate) {
        if (candidate == null || candidate.isEmpty() || candidate.length() > NAME_MAX) {
            return false;
        }
        for (int i = 0; i < candidate.length(); i++) {
            final char c = candidate.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '-' && c != '_') {
                return false;
            }
        }
        return true;
    }
}
