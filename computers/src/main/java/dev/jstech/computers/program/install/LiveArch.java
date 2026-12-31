/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliSpan;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.program.tty.TtyQuestion;
import dev.jstech.core.text.Text;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What the installing tools of a live medium call the processor they run on. The tools are written out for the
 * x86-64, as the media most people know are; on any other processor the same tools name that one: its triplet, its
 * folder of the kernel's source, the image the kernel is built into and the platform the bootloader is put on for.
 *
 * <p>Pure: no game types.
 */
final class LiveArch {

    private static final String X86_64 = "x86_64";
    /* Each processor's words for the x86-64's, the longer ones first so none is read as part of another. */
    private static final Map<String, Map<String, String>> WORDS = Map.of(
            "i686", words("i686", "i686-pc-linux-gnu", "x86", "bzImage", "i386-efi", "i386-pc"),
            "aarch64", words("aarch64", "aarch64-unknown-linux-gnu", "arm64", "Image.gz", "arm64-efi", "arm64-efi"),
            "armv7l", words("armv7l", "armv7a-unknown-linux-gnueabihf", "arm", "zImage", "arm-efi", "arm-uboot"),
            "ia64", words("ia64", "ia64-unknown-linux-gnu", "ia64", "vmlinux.gz", "ia64-efi", "ia64-efi"),
            "ppc", words("ppc", "powerpc-unknown-linux-gnu", "powerpc", "zImage", "powerpc-ieee1275",
                    "powerpc-ieee1275"),
            "sparc64", words("sparc64", "sparc64-unknown-linux-gnu", "sparc", "image", "sparc64-ieee1275",
                    "sparc64-ieee1275"),
            "sparc", words("sparc", "sparc-unknown-linux-gnu", "sparc", "image", "sparc64-ieee1275",
                    "sparc64-ieee1275"),
            "m68k", words("m68k", "m68k-unknown-linux-gnu", "m68k", "vmlinux.gz", "m68k-emile", "m68k-emile"));

    private LiveArch() {
    }

    /** That turn as the tools say it on a processor a Linux calls {@code arch}. */
    static LiveTurn in(final LiveTurn turn, final String arch) {
        final Map<String, String> words = WORDS.get(arch);
        return words == null ? turn : new LiveTurn(turn.ok(), turn.lines().stream().map(line -> said(line, words))
                .toList(), turn.tool() == null ? null : new Renamed(turn.tool(), words), turn.complete());
    }

    /** A line typed on that processor as the steps read it, which know the x86-64's names alone. */
    static String typed(final String line, final String arch) {
        return WORDS.containsKey(arch) ? line.replace("-gentoo-" + arch, "-gentoo-" + X86_64) : line;
    }

    /** A text as it is said on that processor. */
    static String said(final String text, final String arch) {
        final Map<String, String> words = WORDS.get(arch);
        return words == null ? text : replaced(text, words);
    }

    private static Map<String, String> words(final String arch, final String triplet, final String source,
                                             final String image, final String efi, final String bios) {
        final Map<String, String> out = new LinkedHashMap<>();
        out.put("x86_64-pc-linux-gnu", triplet);
        out.put("x86_64-efi", efi);
        out.put("i386-pc", bios);
        out.put("arch/x86_64/", "arch/" + source + "/");
        out.put("arch/x86/", "arch/" + source + "/");
        out.put("bzImage", image);
        out.put(X86_64, arch);
        return out;
    }

    private static String replaced(final String text, final Map<String, String> words) {
        String out = text;
        for (final Map.Entry<String, String> word : words.entrySet()) {
            out = out.replace(word.getKey(), word.getValue());
        }
        return out;
    }

    private static CliLine said(final CliLine line, final Map<String, String> words) {
        return new CliLine(line.spans().stream().map(span -> new CliSpan(said(span.text(), words), span.style(),
                span.fill())).toList());
    }

    /* The words that are data are put in the processor's; a sentence keeps its own and has its data changed. */
    private static Text said(final Text text, final Map<String, String> words) {
        return switch (text) {
            case Text.Literal literal -> Text.literal(replaced(literal.value(), words));
            case Text.Translated sentence -> new Text.Translated(sentence.key(),
                    sentence.args().stream().map(arg -> said(arg, words)).toList());
        };
    }

    /** A tool whose lines are said on another processor. */
    private record Renamed(ITtyProcess tool, Map<String, String> words) implements ITtyProcess {

        @Override
        public void begin(final long now) {
            this.tool.begin(now);
        }

        @Override
        public void advance(final long now, @Nullable final ITtySink out) {
            this.tool.advance(now, this.through(out));
        }

        @Override
        @Nullable
        public TtyQuestion asking() {
            return this.tool.asking();
        }

        @Override
        public void answer(final String line, final long now, @Nullable final ITtySink out) {
            this.tool.answer(line, now, this.through(out));
        }

        @Override
        public void interrupt(final long now, @Nullable final ITtySink out) {
            this.tool.interrupt(now, this.through(out));
        }

        @Override
        public boolean over() {
            return this.tool.over();
        }

        @Nullable
        private ITtySink through(@Nullable final ITtySink out) {
            return out == null ? null : new ITtySink() {

                @Override
                public void line(final CliLine line) {
                    out.line(said(line, words));
                }

                @Override
                public void redraw(final CliLine line) {
                    out.redraw(said(line, words));
                }

                @Override
                public void redraw(final CliLine line, final int fromLast) {
                    out.redraw(said(line, words), fromLast);
                }
            };
        }
    }
}
