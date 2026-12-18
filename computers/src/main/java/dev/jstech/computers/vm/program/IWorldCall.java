/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

/**
 * What a call to the world tells the runtime about itself while it is answered, and what it may ask of the program
 * making it: a call priced by how much it reads or writes says how much that was, and a call through a Gateway asks
 * which one the program chose.
 */
@FunctionalInterface
public interface IWorldCall {

    /** Counts that many bytes read or written towards what the call is charged. */
    void moved(long bytes);

    /**
     * Counts the rows a call brought back inside what it answers towards what it is charged, for a call whose answer
     * is a record holding them rather than the list of them itself.
     */
    default void rows(final int count) {
    }

    /**
     * The name of the class the asking program was started from, for what the world writes down of who asked: a base
     * runs many programs at once, and a record that only says "a program" is one a player cannot act on.
     */
    default String caller() {
        return "";
    }

    /**
     * The number the machine lists the asking program under, or 0 for a program it never numbered: the parent of what
     * the program starts, and the sender of what it sends.
     */
    default int callerId() {
        return 0;
    }

    /** How many files the asking program holds open, which a machine holds to a number of its own. */
    default int openFiles() {
        return 0;
    }

    /**
     * The name of the Gateway the asking program chose to reach the ComputerCraft side through, or empty for whichever
     * its machine lists first.
     */
    default String gateway() {
        return "";
    }

    /** Makes that the Gateway the asking program's calls go through from now on, which it keeps across a reload. */
    default void chooseGateway(final String name) {
    }

    /**
     * Tells the asking program why the call answered no, which it reads back as its last error: the way a program in
     * the new Σ, which has no exceptions, learns why (computers/docs/SIGMA.md).
     */
    default void failed(final String why) {
    }

    /**
     * Remembers, for the asking program, who to tell when the connection {@code id} it asked for opens or is refused
     * (computers/docs/design/internet.md).
     */
    default void expectConnection(final long id, final Values.DelegateValue onOpen) {
    }

    /** Tells the asking program it closed the connection it holds as {@code connection}, which reads closed now. */
    default void closedHere(final Values.Obj connection) {
    }

    /** Whether the asking program holds the connection {@code connection} open. */
    default boolean holdsOpen(final Values.Obj connection) {
        return false;
    }

    /** The port the asking program's single messages go out from: the first it is bound to, or 0 for none. */
    default int sendingPort() {
        return 0;
    }
}
