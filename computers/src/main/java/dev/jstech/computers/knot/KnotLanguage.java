/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/** What a repository is written in, told by the ending of its files, as a hub counts it. */
public enum KnotLanguage {
    SIGMA_SHARP("Sigma#", "sgs"),
    SIGMA("Sigma", "sg"),
    IQL("IQL", "iql"),
    HTML("HTML", "html", "htm"),
    CSS("CSS", "css"),
    ASSEMBLY("Assembly", "asm"),
    SHELL("Shell", "cmd", "sh", "bat", "ps1");

    private final String shown;
    private final List<String> endings;
    private static final int WHOLE = 100;

    KnotLanguage(final String shown, final String... endings) {
        this.shown = shown;
        this.endings = List.of(endings);
    }

    /** What it is called. */
    public String shown() {
        return this.shown;
    }

    /** The language of the file at {@code path}, or null for one that is no program. */
    @Nullable
    public static KnotLanguage of(final String path) {
        final String ending = path.substring(path.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        return Arrays.stream(values()).filter(one -> one.endings.contains(ending)).findFirst().orElse(null);
    }

    /** The one called {@code shown}, or null. */
    @Nullable
    public static KnotLanguage named(final String shown) {
        return Arrays.stream(values()).filter(one -> one.shown.equals(shown)).findFirst().orElse(null);
    }

    /** How much of a repository is in one of them, of a hundred. */
    public record Part(KnotLanguage language, int hundredths) {
    }

    /**
     * How much of {@code weights}, the size of each file by its path, is in each language, the most first. The parts
     * come to a hundred: what rounding leaves goes to the first.
     */
    public static List<Part> parts(final Map<String, Integer> weights) {
        final Map<KnotLanguage, Long> sizes = new EnumMap<>(KnotLanguage.class);
        long all = 0L;
        for (final Map.Entry<String, Integer> file : weights.entrySet()) {
            final KnotLanguage language = of(file.getKey());
            if (language != null && file.getValue() > 0) {
                sizes.merge(language, (long) file.getValue(), Long::sum);
                all += file.getValue();
            }
        }
        final List<Map.Entry<KnotLanguage, Long>> sorted = new ArrayList<>(sizes.entrySet());
        sorted.sort((one, other) -> Long.compare(other.getValue(), one.getValue()));
        final List<Part> out = new ArrayList<>();
        int left = WHOLE;
        for (final Map.Entry<KnotLanguage, Long> one : sorted) {
            final int part = (int) (one.getValue() * WHOLE / all);
            out.add(new Part(one.getKey(), part));
            left -= part;
        }
        if (!out.isEmpty()) {
            out.set(0, new Part(out.getFirst().language(), out.getFirst().hundredths() + left));
        }
        out.removeIf(one -> one.hundredths() == 0);
        return out;
    }
}
