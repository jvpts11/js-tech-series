/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.harbor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * An image a player built with a Harborfile (computers/docs/design/virtual-machines.md), as the manifest beside its
 * files says it: a program of their own ready to run in a container, on this machine or, once it is on the network's
 * Mirror, on any other.
 *
 * <p>Pure: no Minecraft in it.
 *
 * @param name    its name
 * @param tag     its version
 * @param author  who built it, whom a player's repository of the Mirror may have to admit
 * @param made    the world's day it was built on
 * @param workdir the folder in the container its program runs in, from the root
 * @param port    the port its program listens on, 0 for none said
 * @param command the program and its arguments
 * @param files   its files, each from the container's root
 * @param bytes   what its files weigh together
 */
public record OwnImage(String name, String tag, String author, long made, String workdir, int port,
                       List<String> command, List<String> files, long bytes) {

    /** The tag of an image built or named with none. */
    public static final String LATEST = "latest";
    /** The name of the manifest's file. */
    public static final String MANIFEST = "manifest.txt";
    private static final String HEAD = "harborer image 1";
    private static final Pattern NAME = Pattern.compile("[a-z0-9][a-z0-9_.-]{0,31}");
    private static final Pattern TAG = Pattern.compile("[A-Za-z0-9][A-Za-z0-9_.-]{0,15}");

    public OwnImage {
        command = List.copyOf(command);
        files = List.copyOf(files);
    }

    /** The name and the tag {@code ref} says ({@code name:tag}, or the name alone for its latest); none for neither. */
    public static Optional<Ref> ref(final String ref) {
        final int colon = ref.indexOf(':');
        final String name = (colon < 0 ? ref : ref.substring(0, colon)).toLowerCase(Locale.ROOT);
        final String tag = colon < 0 ? LATEST : ref.substring(colon + 1);
        return NAME.matcher(name).matches() && TAG.matcher(tag).matches() ? Optional.of(new Ref(name, tag))
                : Optional.empty();
    }

    /** Its name and tag, as a run names it. */
    public String ref() {
        return name + ":" + tag;
    }

    /** The short number it goes by, six hexadecimal digits. */
    public String id() {
        return String.format(Locale.ROOT, "%06x", (ref() + "#" + made + "#" + bytes).hashCode() & 0xFFFFFF);
    }

    /** Its manifest, a field a line. */
    public String write() {
        final StringBuilder out = new StringBuilder(HEAD).append("\nname ").append(name).append("\ntag ").append(tag)
                .append("\nauthor ").append(author).append("\nmade ").append(made).append("\nworkdir ")
                .append(workdir).append("\nport ").append(port).append("\nbytes ").append(bytes);
        command.forEach(word -> out.append("\ncmd ").append(word));
        files.forEach(file -> out.append("\nfile ").append(file));
        return out.append('\n').toString();
    }

    /** The image a manifest says, or none for a text that is not one. */
    public static Optional<OwnImage> read(final String text) {
        final String[] lines = text.split("\\R");
        if (lines.length == 0 || !lines[0].equals(HEAD)) {
            return Optional.empty();
        }
        final Fields fields = new Fields();
        for (final String line : lines) {
            final int space = line.indexOf(' ');
            if (space > 0) {
                fields.take(line.substring(0, space), line.substring(space + 1));
            }
        }
        return ref(fields.name + ":" + fields.tag).map(ref -> new OwnImage(ref.name(), ref.tag(), fields.author,
                fields.made, fields.workdir, (int) fields.port, fields.command, fields.files, fields.bytes));
    }

    /** An image's name and its tag. */
    public record Ref(String name, String tag) {

        /** Both, as a run names it. */
        public String whole() {
            return name + ":" + tag;
        }
    }

    /* A manifest's fields as its lines are read. */
    private static final class Fields {

        private final List<String> command = new ArrayList<>();
        private final List<String> files = new ArrayList<>();
        private String name = "";
        private String tag = "";
        private String author = "";
        private String workdir = Harborfile.DEFAULT_WORKDIR;
        private long made;
        private long port;
        private long bytes;

        private void take(final String field, final String said) {
            switch (field) {
                case "name" -> name = said;
                case "tag" -> tag = said;
                case "author" -> author = said;
                case "workdir" -> workdir = said;
                case "made" -> made = number(said);
                case "port" -> port = number(said);
                case "bytes" -> bytes = number(said);
                case "cmd" -> command.add(said);
                case "file" -> files.add(said);
                default -> {
                    // A field a later version writes is left alone.
                }
            }
        }

        private static long number(final String said) {
            return !said.isEmpty() && said.length() < 19 && said.chars().allMatch(Character::isDigit)
                    ? Long.parseLong(said) : 0L;
        }
    }
}
