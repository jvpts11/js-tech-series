/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * A place to type a line in takes the keys every other does: Control and A, the arrows with Shift, a paste. One that
 * reads Backspace by itself takes none of them, so a screen has a TextField, or a TypedText where it draws the line in
 * a look of its own. What is listed here reads that key for something else: a full-screen program's own keys, a
 * terminal, a way back, a number's digits, or the keyboard itself.
 */
class HandDrawnFieldsTest {

    private static final String KEY = "KEY_BACKSPACE";
    private static final Path CLIENT = Path.of("src/main/java/dev/jstech/computers/client");
    /* A program that has the whole terminal, with the keys of the real one. */
    private static final List<String> TERMINAL_PROGRAMS = List.of("AutodeckKeys", "DosHelpKeys", "DosShellDialog",
            "EeKeys", "EmacsKeys", "InfoKeys", "InteracTuiKeys", "LessKeys", "NanoKeys", "NanoMoves", "NeuralKeys",
            "PaceKeys", "VimKeys", "ShellView", "VmConsoleApp", "OperatorConsoleFace", "CrashScreen", "LineSelection",
            "TaskPrompt");
    /* A key on the glass, a player's program that is handed every key, and a telephone's own keyboard. */
    private static final List<String> KEYBOARDS = List.of("TouchKeyboard", "TouchTypingScreen", "SigmaInput",
            "SigmaTextWindows", "PhoneInUse");
    /* Whole pages of writing, which have their own keys and take the same ones. */
    private static final List<String> PAGES = List.of("CodeArea", "StellarOfficeApp");
    /* A number of a few digits, a way back to where one came from, or what deletes the thing that is picked. */
    private static final List<String> OTHERS = List.of("AutopilotSetupPage", "BootManagerFace", "CalculatorApp",
            "ComputerPicker", "FileDialog", "FilesApp", "HelpViewerApp", "InstallerScreen", "InteractorRequest",
            "MintPartitionForm", "NetworkInteractorApp", "PaintApp", "ParadoxApp", "PostieApp", "QuinceInfoApp",
            "WifiPopup");

    @Test
    void backspace_isReadByNoFieldThatDrawsItself() throws IOException {
        final Set<String> known = Stream.of(TERMINAL_PROGRAMS, KEYBOARDS, PAGES, OTHERS).flatMap(List::stream)
                .collect(Collectors.toCollection(TreeSet::new));
        final Set<String> found = new TreeSet<>();
        try (Stream<Path> files = Files.walk(CLIENT)) {
            for (final Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                if (Files.readString(file).contains(KEY)) {
                    found.add(file.getFileName().toString().replace(".java", ""));
                }
            }
        }
        assertEquals(known, found, "type in a TextField, or in a TypedText drawn in the screen's own look; what reads"
                + " Backspace for something else is listed here, and what no longer reads it is taken off");
    }
}
