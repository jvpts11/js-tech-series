/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.event;

import dev.jstech.computers.api.machine.IComputer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;

/**
 * Something that happened to a computer, on the server's thread, once it has happened: none of these can be stopped
 * or changed.
 *
 * <pre>{@code
 * NeoForge.EVENT_BUS.addListener(ComputerEvent.SystemStarted.class,
 *         event -> LOGGER.info("{} is up", event.computer().name()));
 * }</pre>
 */
public abstract class ComputerEvent extends Event {

    private final IComputer computer;

    protected ComputerEvent(final IComputer computer) {
        this.computer = computer;
    }

    /** The computer it happened to. */
    public IComputer computer() {
        return computer;
    }

    /** Its switch went on: it begins its self-test, and its system is not up yet. */
    public static final class TurnedOn extends ComputerEvent {

        public TurnedOn(final IComputer computer) {
            super(computer);
        }
    }

    /** It went dark: switched off, shut down or cut from its power. */
    public static final class TurnedOff extends ComputerEvent {

        public TurnedOff(final IComputer computer) {
            super(computer);
        }
    }

    /** Its system finished starting: its services are running, its prompt answers and its desktop opens. */
    public static final class SystemStarted extends ComputerEvent {

        public SystemStarted(final IComputer computer) {
            super(computer);
        }
    }

    /** Something that happened to one of its programs. */
    public abstract static class Program extends ComputerEvent {

        private final ResourceLocation program;

        protected Program(final IComputer computer, final ResourceLocation program) {
            super(computer);
            this.program = program;
        }

        /** The id of the program. */
        public ResourceLocation program() {
            return program;
        }
    }

    /** A program was put on it, however it was: a medium, a package manager, a store, a cluster's job. */
    public static final class ProgramInstalled extends Program {

        public ProgramInstalled(final IComputer computer, final ResourceLocation program) {
            super(computer, program);
        }
    }

    /** A program was taken off it. */
    public static final class ProgramRemoved extends Program {

        public ProgramRemoved(final IComputer computer, final ResourceLocation program) {
            super(computer, program);
        }
    }

    /** A program's window opened on its desktop. */
    public static final class ProgramOpened extends Program {

        public ProgramOpened(final IComputer computer, final ResourceLocation program) {
            super(computer, program);
        }
    }

    /** A program's window closed, by its player's hand or by the system for want of memory. */
    public static final class ProgramClosed extends Program {

        public ProgramClosed(final IComputer computer, final ResourceLocation program) {
            super(computer, program);
        }
    }

    /**
     * A file of its changed: written, added to, moved, copied or deleted by its prompt, one of its programs, its text
     * editors or another mod. What the system keeps for itself, a trash's records or a package's own files, is not
     * told.
     */
    public static final class FileChanged extends ComputerEvent {

        private final String path;
        private final boolean gone;

        public FileChanged(final IComputer computer, final String path, final boolean gone) {
            super(computer);
            this.path = path;
            this.gone = gone;
        }

        /** The file's path as whatever changed it wrote it, which may leave the drive or the root out. */
        public String path() {
            return path;
        }

        /** Whether nothing is at that path any more: the file was deleted, or moved elsewhere. */
        public boolean gone() {
            return gone;
        }
    }
}
