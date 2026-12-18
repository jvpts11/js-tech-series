/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import dev.jstech.computers.wan.PortSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * What a system keeps about dial-up, on its disk as its dialer's settings are: the connections Dial-Up Networking
 * dials, and how its modem answers.
 */
public final class DialUpState {

    private final List<DialUpConnection> connections = new ArrayList<>();
    private DialUpServer server = DialUpServer.OFF;

    /** The most connections a system keeps. */
    public static final int MOST_CONNECTIONS = 16;
    private static final String TAG = "DialUp";

    /** The connections, in the order they were made. */
    public List<DialUpConnection> connections() {
        return List.copyOf(connections);
    }

    /** Adds {@code connection}, numbering its name when another has it; false when no more fit. */
    public boolean add(final DialUpConnection connection) {
        if (connections.size() >= MOST_CONNECTIONS) {
            return false;
        }
        connections.add(connection.named(unique(connection.name(), -1)));
        return true;
    }

    /** Puts {@code connection} in place of the one at {@code index}; false when there is none. */
    public boolean set(final int index, final DialUpConnection connection) {
        if (index < 0 || index >= connections.size()) {
            return false;
        }
        connections.set(index, connection.named(unique(connection.name(), index)));
        return true;
    }

    /** Takes away the connection at {@code index}. */
    public void remove(final int index) {
        if (index >= 0 && index < connections.size()) {
            connections.remove(index);
        }
    }

    /** How the modem answers. */
    public DialUpServer server() {
        return server;
    }

    public void setServer(final DialUpServer now) {
        this.server = now == null ? DialUpServer.OFF : now;
    }

    public void save(final CompoundTag tag) {
        if (connections.isEmpty() && server.equals(DialUpServer.OFF)) {
            return;
        }
        final CompoundTag own = new CompoundTag();
        final ListTag list = new ListTag();
        for (final DialUpConnection connection : connections) {
            final CompoundTag entry = new CompoundTag();
            entry.putString("Name", connection.name());
            entry.putString("Number", connection.number());
            entry.putString("User", connection.user());
            entry.putString("Password", connection.password());
            list.add(entry);
        }
        own.put("Connections", list);
        own.putBoolean("Answer", server.allow());
        own.putString("Password", server.password());
        own.putInt("Rights", server.rights().bits());
        tag.put(TAG, own);
    }

    public void load(final CompoundTag tag) {
        connections.clear();
        server = DialUpServer.OFF;
        if (!tag.contains(TAG)) {
            return;
        }
        final CompoundTag own = tag.getCompound(TAG);
        for (final Tag entry : own.getList("Connections", Tag.TAG_COMPOUND)) {
            if (connections.size() < MOST_CONNECTIONS && entry instanceof CompoundTag read) {
                connections.add(new DialUpConnection(read.getString("Name"), read.getString("Number"),
                        read.getString("User"), read.getString("Password")));
            }
        }
        server = new DialUpServer(own.getBoolean("Answer"), own.getString("Password"),
                PortSettings.of(own.getInt("Rights")));
    }

    /* {@code name}, or with a number after it when another connection than the one at {@code self} has it. */
    private String unique(final String name, final int self) {
        String candidate = name;
        int n = 2;
        while (taken(candidate, self)) {
            candidate = name + " " + n++;
        }
        return candidate;
    }

    private boolean taken(final String name, final int self) {
        for (int i = 0; i < connections.size(); i++) {
            if (i != self && connections.get(i).name().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}
