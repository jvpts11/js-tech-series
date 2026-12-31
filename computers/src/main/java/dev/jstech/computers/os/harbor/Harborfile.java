/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.harbor;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A Harborfile (computers/docs/design/virtual-machines.md): what an image of a player's own is made of, one
 * instruction a line, read as a Dockerfile's are. {@code FROM} names what it starts from, {@code COPY} brings files
 * from the folder it is built in, {@code WORKDIR} is where the program runs, {@code EXPOSE} the port it listens on and
 * {@code CMD} the program with its arguments.
 *
 * <p>Pure: no Minecraft in it.
 *
 * @param from    the base image, {@code sigma} or {@code scratch}, or another image's name and tag
 * @param copies  the files it brings, in order
 * @param workdir the folder in the container its program runs in, from the root
 * @param expose  the port its program listens on, 0 for none
 * @param command the program and its arguments
 * @param steps   its lines as written, without the blank ones and the comments, for the build to say as it does them
 */
@TextHolder
public record Harborfile(String from, List<Copy> copies, String workdir, int expose, List<String> command,
                         List<String> steps) {

    /** The name of the file, in the folder an image is built in. */
    public static final String NAME = "Harborfile";
    /** Where a program runs when its Harborfile names no folder. */
    public static final String DEFAULT_WORKDIR = "app";

    private static final TextKey UNKNOWN = TextKey.of("jsc.harborfile.unknown",
            "Harborfile:%s: unknown instruction: %s");
    private static final TextKey NEEDS = TextKey.of("jsc.harborfile.needs", "Harborfile:%s: %s requires %s");
    private static final TextKey FROM_FIRST = TextKey.of("jsc.harborfile.from_first",
            "Harborfile:%s: FROM must come first: FROM sigma");
    private static final TextKey NO_COMMAND = TextKey.of("jsc.harborfile.no_command",
            "Harborfile: no CMD: say which program the container runs");
    private static final TextKey EMPTY = TextKey.of("jsc.harborfile.empty", "Harborfile is empty");
    private static final TextKey ONE_NAME = TextKey.of("jsc.harborfile.one_name", "one image");
    private static final TextKey FROM_TO = TextKey.of("jsc.harborfile.from_to", "a file and where it goes");
    private static final TextKey A_FOLDER = TextKey.of("jsc.harborfile.a_folder", "a folder");
    private static final TextKey A_PORT = TextKey.of("jsc.harborfile.a_port", "a port from 1 to 65535");
    private static final TextKey A_PROGRAM = TextKey.of("jsc.harborfile.a_program", "a program");
    private static final int MOST_PORT = 65_535;

    public Harborfile {
        copies = List.copyOf(copies);
        command = List.copyOf(command);
        steps = List.copyOf(steps);
    }

    /** Reads {@code text}: the file, or the first thing wrong with it and on which line. */
    public static Read read(final String text) {
        String from = "";
        String workdir = DEFAULT_WORKDIR;
        int expose = 0;
        List<String> command = List.of();
        final List<Copy> copies = new ArrayList<>();
        final List<String> steps = new ArrayList<>();
        final String[] lines = text.split("\\R", -1);
        for (int i = 0; i < lines.length; i++) {
            final String line = lines[i].strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            final int space = line.indexOf(' ');
            final String word = (space < 0 ? line : line.substring(0, space)).toUpperCase(Locale.ROOT);
            final String rest = space < 0 ? "" : line.substring(space + 1).strip();
            final List<String> words = words(rest);
            if (from.isEmpty() && !word.equals("FROM")) {
                return Read.wrong(FROM_FIRST.with(i + 1));
            }
            switch (word) {
                case "FROM" -> {
                    if (words.size() != 1) {
                        return Read.wrong(NEEDS.with(i + 1, word, ONE_NAME));
                    }
                    from = words.getFirst();
                }
                case "COPY", "ADD" -> {
                    if (words.size() != 2) {
                        return Read.wrong(NEEDS.with(i + 1, word, FROM_TO));
                    }
                    copies.add(new Copy(words.get(0), inside(workdir, words.get(1)), words.get(1).endsWith("/")
                            || words.get(1).equals(".")));
                }
                case "WORKDIR" -> {
                    if (words.size() != 1) {
                        return Read.wrong(NEEDS.with(i + 1, word, A_FOLDER));
                    }
                    workdir = inside(workdir, words.getFirst());
                }
                case "EXPOSE" -> {
                    expose = port(rest);
                    if (expose == 0) {
                        return Read.wrong(NEEDS.with(i + 1, word, A_PORT));
                    }
                }
                case "CMD", "ENTRYPOINT" -> {
                    if (words.isEmpty()) {
                        return Read.wrong(NEEDS.with(i + 1, word, A_PROGRAM));
                    }
                    command = words;
                }
                default -> {
                    return Read.wrong(UNKNOWN.with(i + 1, word));
                }
            }
            steps.add(line);
        }
        if (steps.isEmpty()) {
            return Read.wrong(EMPTY.text());
        }
        return command.isEmpty() ? Read.wrong(NO_COMMAND.text())
                : new Read(new Harborfile(from, copies, workdir, expose, command, steps), Text.EMPTY);
    }

    /**
     * {@code path} as it stands inside a container, from its root with no slash before it: one starting with a slash
     * from the root, any other from {@code folder}, and none above the root however many times it goes up.
     */
    public static String inside(final String folder, final String path) {
        final List<String> out = new ArrayList<>();
        final String forward = path.replace('\\', '/');
        for (final String part : ((forward.startsWith("/") ? "" : folder + "/") + forward).split("/")) {
            if (part.equals("..")) {
                if (!out.isEmpty()) {
                    out.removeLast();
                }
            } else if (!part.isEmpty() && !part.equals(".")) {
                out.add(part);
            }
        }
        return String.join("/", out);
    }

    /* The words of a line, or the list of them written as ["a", "b"]. */
    private static List<String> words(final String rest) {
        final boolean list = rest.startsWith("[") && rest.endsWith("]");
        final String said = list ? rest.substring(1, rest.length() - 1) : rest;
        final List<String> out = new ArrayList<>();
        final StringBuilder word = new StringBuilder();
        boolean quoted = false;
        boolean any = false;
        for (final char c : said.toCharArray()) {
            if (c == '"') {
                quoted = !quoted;
                any = true;
            } else if (!quoted && (Character.isWhitespace(c) || list && c == ',')) {
                if (any || !word.isEmpty()) {
                    out.add(word.toString());
                }
                word.setLength(0);
                any = false;
            } else {
                word.append(c);
            }
        }
        if (any || !word.isEmpty()) {
            out.add(word.toString());
        }
        return out;
    }

    private static int port(final String said) {
        final String digits = said.endsWith("/tcp") ? said.substring(0, said.length() - 4) : said;
        if (digits.isEmpty() || digits.length() > 5 || !digits.chars().allMatch(Character::isDigit)) {
            return 0;
        }
        final int port = Integer.parseInt(digits);
        return port <= MOST_PORT ? port : 0;
    }

    /**
     * A file brought into the image.
     *
     * @param source its path in the folder the image is built in, {@code .} for all of it
     * @param target where it goes in the container, from its root
     * @param into   whether the target is a folder the file goes into by its own name
     */
    public record Copy(String source, String target, boolean into) {
    }

    /** What reading a Harborfile gave: the file, or null and what is wrong with it. */
    public record Read(Harborfile file, Text wrong) {

        static Read wrong(final Text wrong) {
            return new Read(null, wrong);
        }
    }
}
