/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.os.edit.ProblemReport;
import dev.jstech.computers.sigma.blazar.BlazarBuild;
import dev.jstech.computers.sigma.blazar.BlazarTexts;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;

/**
 * Midsoft Blazar (computers/docs/design/internet.md), the language of a site's pages: {@code .blz} components of the
 * browser's simple HTML mixed with Sigma#, built with the site's own Sigma# into the listing a server runs as its web
 * server. It compiles and runs nothing itself, as Sigma# does not: it reads its components into Sigma# and hands the
 * whole site to Sigma#'s compiler.
 */
public final class BlazarLanguage implements IProgrammingLanguage {

    /** The language the registry holds. */
    public static final BlazarLanguage INSTANCE = new BlazarLanguage();

    private static final ResourceLocation ID = ResourceLocation.parse(BlazarBuild.LANGUAGE);
    private static final Pattern DIRECTIVE = Pattern.compile("@[A-Za-z]+");
    private static final Pattern TAG = Pattern.compile("</?[A-Za-z][A-Za-z0-9]*");
    private static final Pattern QUOTED = Pattern.compile("\"[^\"\\n]*\"");
    private static final String CODE = "@code";

    private BlazarLanguage() {
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public String displayName() {
        return BlazarTexts.NAME.english();
    }

    @Override
    public Set<String> sourceExtensions() {
        return Set.of(BlazarBuild.EXTENSION);
    }

    @Override
    public Set<String> binaryExtensions() {
        return Set.of();
    }

    @Override
    public CompileResult compile(final List<SourceText> sources) {
        return compile(sources, CompileOptions.forIsa(""));
    }

    @Override
    public CompileResult compile(final List<SourceText> sources, final String isa) {
        return compile(sources, CompileOptions.forIsa(isa));
    }

    @Override
    public CompileResult compile(final List<SourceText> sources, final CompileOptions options) {
        return report(sources, options).result();
    }

    @Override
    public CompileReport report(final List<SourceText> sources, final CompileOptions options) {
        final BlazarBuild.Built built = BlazarBuild.assemble(sources);
        if (!built.complaints().stream().allMatch(ProblemReport::aboutTheWhole)) {
            return new CompileReport(CompileResult.failed(built.complaints()), List.of(), false);
        }
        // A site serves HTTP, which came with Sigma# 3: it is built at the newest version whatever it was held to.
        final CompileOptions held = new CompileOptions(options.isa(), CompileOptions.NEWEST, options.defined());
        final CompileReport said = SigmaLanguage.SIGMA_SHARP.report(built.files(), held);
        // A site whose own Sigma# only helps its pages is started as one with no Sigma# of its own is.
        return placed(built, startsNowhere(said) ? SigmaLanguage.SIGMA_SHARP.report(built.started().files(), held)
                : said);
    }

    @Override
    public List<Token> tokenize(final String text) {
        final List<Token> out = new ArrayList<>();
        final int code = text.indexOf(CODE);
        final int open = code < 0 ? -1 : text.indexOf('{', code);
        final String markup = open < 0 ? text : text.substring(0, open + 1);
        final String[] lines = markup.split("\n", -1);
        for (int n = 0; n < lines.length; n++) {
            marks(out, lines[n], n + 1, DIRECTIVE, Kind.KEYWORD);
            marks(out, lines[n], n + 1, TAG, Kind.NAME);
            marks(out, lines[n], n + 1, QUOTED, Kind.TEXT);
        }
        if (open >= 0) {
            // The members of @code are Sigma#, coloured as Sigma# colours them, where they stand in the file.
            final int lineOffset = lines.length - 1;
            final int firstColumn = lines[lines.length - 1].length();
            for (final Token token : SigmaLanguage.SIGMA_SHARP.tokenize(text.substring(open + 1))) {
                out.add(new Token(token.line() + lineOffset, token.line() == 1 ? token.column() + firstColumn
                        : token.column(), token.length(), token.kind()));
            }
        }
        out.sort(Comparator.comparingInt(Token::line).thenComparingInt(Token::column));
        return out;
    }

    /* Whether all that is wrong is that nothing in the sources starts. */
    private static boolean startsNowhere(final CompileReport said) {
        final List<Complaint> wrong = said.result().complaints();
        return wrong.size() == 1 && ProblemReport.startsNowhere(wrong.getFirst());
    }

    /*
     * What the compiler said, each complaint and warning told of the file its player wrote, and after them that the
     * site has no page, when it has none: its components are checked all the same, since a library is only those.
     */
    private static CompileReport placed(final BlazarBuild.Built built, final CompileReport said) {
        final List<Complaint> wrong = new ArrayList<>(said.result().complaints().stream().map(built::placed).toList());
        wrong.addAll(built.complaints());
        return new CompileReport(wrong.isEmpty() ? said.result() : CompileResult.failed(wrong),
                said.warnings().stream().map(built::placed).toList(), said.more());
    }

    private static void marks(final List<Token> out, final String line, final int number, final Pattern pattern,
                              final Kind kind) {
        final Matcher m = pattern.matcher(line);
        while (m.find()) {
            out.add(new Token(number, m.start() + 1, m.end() - m.start(), kind));
        }
    }
}
