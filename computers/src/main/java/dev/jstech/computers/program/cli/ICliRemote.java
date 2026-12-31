/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * What a command reaches of the other machines of a computer's network: which of them a remote shell could reach, and
 * opening and closing one.
 *
 * <p>Every member answers as a computer that cannot open a remote shell would.
 */
public interface ICliRemote {

    /** Every machine on this network a remote shell could reach, by host name. */
    default List<ICliComputer.RemoteHost> reachableHosts() {
        return List.of();
    }

    /**
     * Opens a remote shell on {@code hostname}: from here on the session's commands run on that
     * machine until it is closed. Same network means access, a federated one its leave to call its
     * computers, and authentication arrives with the security module.
     */
    default ICliComputer.OpResult sshConnect(final String hostname) {
        return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with("ssh", RemoteWords.NOT_SUPPORTED));
    }

    /**
     * Runs one line on {@code hostname}, as {@code ssh <host> <line>} does: in a login of its own that ends with it,
     * whatever session is open here, with what it prints and what it ends with brought back.
     *
     * @param width how many columns the terminal it is read at has
     */
    default SecureRun sshRun(final String hostname, final String line, final int width) {
        return SecureRun.refused(CliTexts.SAID_BY.with("ssh", RemoteWords.NOT_SUPPORTED));
    }

    /**
     * Copies a file between this machine and one a remote shell reaches, each end written {@code [user@]host:path} or
     * as a path of this machine; {@code folders} lets a folder go with all in it.
     */
    default SecureCopied secureCopy(final String from, final String to, final boolean folders) {
        return SecureCopied.refused(RemoteWords.NOT_SUPPORTED.text());
    }

    /**
     * Opens a shell inside the running zone {@code zone} of this machine: from here on the session's commands run in
     * the zone, its files, programs and services its own, until exit.
     */
    default ICliComputer.OpResult zoneLogin(final String zone) {
        return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with("zlogin", RemoteWords.NOT_SUPPORTED));
    }

    /** Closes the remote shell and returns to the local one; fails when there is no session. */
    default ICliComputer.OpResult sshDisconnect() {
        return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with("exit", RemoteWords.NOT_CONNECTED));
    }

    /** The host name of the machine this session is connected to, or {@code ""} when local. */
    default String sshSession() {
        return "";
    }

    /**
     * Whether the line about to be run was typed into a remote shell whose far end has just gone away, so it is not
     * this machine's to run; asking takes the word back, so it holds for the one line.
     */
    default boolean takeLostSession() {
        return false;
    }

    /** What a computer that cannot open a remote shell answers. */
    @TextHolder
    final class RemoteWords {

        static final TextKey NOT_SUPPORTED =
                TextKey.of("jsc.cli.remote.not_supported", "not supported on this computer");
        static final TextKey NOT_CONNECTED = TextKey.of("jsc.cli.remote.not_connected", "not connected");

        private RemoteWords() {
        }
    }
}
