/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.client.os.CodeFileReplies;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Which window a machine's answer about a file goes to when several asked at once: a file to whoever asked for that
 * path, and a save's answer to whoever sent that save, even when saves nobody waits for went out between two.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FileRepliesGameTests {

    private static final String ARENA = "empty";

    private FileRepliesGameTests() {
    }

    @GameTest(template = ARENA)
    public static void content_reachesEachWindowThatAskedForIt(final GameTestHelper helper) {
        final Window editor = new Window();
        final Window sheet = new Window();
        CodeFileReplies.expectContent(editor, "replies/a.txt");
        CodeFileReplies.expectContent(sheet, "replies/b.csv");
        CodeFileReplies.expectContent(editor, "replies/c.txt");
        CodeFileReplies.content("replies/a.txt", "one", true);
        CodeFileReplies.content("replies/b.csv", "two", true);
        CodeFileReplies.content("replies/c.txt", "three", true);
        helper.assertTrue(editor.heard.equals(List.of("replies/a.txt=one", "replies/c.txt=three")),
                "the first window hears both its files, heard " + editor.heard);
        helper.assertTrue(sheet.heard.equals(List.of("replies/b.csv=two")),
                "the second window hears its own, heard " + sheet.heard);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void content_opensAFileAskedForTwiceOnce(final GameTestHelper helper) {
        final Window editor = new Window();
        CodeFileReplies.expectContent(editor, "replies/twice.txt");
        CodeFileReplies.expectContent(editor, "replies/twice.txt");
        CodeFileReplies.content("replies/twice.txt", "text", true);
        final boolean second = CodeFileReplies.content("replies/twice.txt", "text", true);
        helper.assertTrue(editor.heard.size() == 1 && !second,
                "a file clicked twice opens once, heard " + editor.heard);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void content_passesByAWindowThatClosed(final GameTestHelper helper) {
        final Window closed = new Window();
        final Window open = new Window();
        CodeFileReplies.expectContent(closed, "replies/shared.txt");
        CodeFileReplies.expectContent(open, "replies/shared.txt");
        CodeFileReplies.forget(closed);
        CodeFileReplies.content("replies/shared.txt", "first", true);
        CodeFileReplies.content("replies/shared.txt", "second", true);
        helper.assertTrue(closed.heard.isEmpty(), "a window gone hears nothing, heard " + closed.heard);
        helper.assertTrue(open.heard.equals(List.of("replies/shared.txt=second")),
                "the one still open hears the answer to its own question, heard " + open.heard);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void saved_tellsEachWindowOfItsOwnSave(final GameTestHelper helper) {
        final Window editor = new Window();
        // A build wrote its listing, which nobody waits for; then the player saved, and that save was refused.
        CodeFileReplies.expectSavedUnheard();
        CodeFileReplies.expectSaved(editor);
        final boolean taken = CodeFileReplies.saved(true, Text.literal("built"));
        helper.assertTrue(!taken && editor.heard.isEmpty(),
                "the build's answer is not the editor's, heard " + editor.heard);
        CodeFileReplies.saved(false, Text.literal("no room"));
        helper.assertTrue(editor.heard.equals(List.of("saved=false")),
                "the editor hears its own save was refused, heard " + editor.heard);
        helper.succeed();
    }

    /* A window that writes down what it is told. */
    private static final class Window implements CodeFileReplies.IReader {

        private final List<String> heard = new ArrayList<>();

        @Override
        public void onContent(final String path, final String content, final boolean exists) {
            heard.add(path + "=" + content);
        }

        @Override
        public void onSaved(final boolean ok, final Text message) {
            heard.add("saved=" + ok);
        }
    }
}
