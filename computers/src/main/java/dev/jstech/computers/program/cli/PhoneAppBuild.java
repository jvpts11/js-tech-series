/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.app.AppBuild;
import dev.jstech.computers.portable.app.AppFacts;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaVersions;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * {@code sigma build --app <folder> --target <family>} (computers/docs/design/sigma.md): the telephone app a folder
 * holds, its Σ# sources, its {@code app.manifest} and its pictures, built into the package of a family of mobile
 * systems, which goes into the folder's {@code bin}.
 */
@TextHolder
final class PhoneAppBuild {

    static final TextKey USAGE = TextKey.of("jsc.cli.phone_app.usage",
            "build --app <folder> [--target droidix|qos|frames_pocket]");
    private static final TextKey NO_SOURCES =
            TextKey.of("jsc.cli.phone_app.no_sources", "%s holds no Σ# sources (.sgs)");
    private static final TextKey NO_TARGET = TextKey.of("jsc.cli.phone_app.no_target",
            "no telephones run '%s': droidix, qos or frames_pocket");
    private static final TextKey TOO_BIG = TextKey.of("jsc.cli.phone_app.too_big",
            "%s came out too big for a package: its pictures are the first thing to look at");
    /* The app, the package, the family, its first year and the package's size. */
    private static final TextKey BUILT = TextKey.of("jsc.cli.phone_app.built", "%s -> %s   (%s %s and later, %s KB)");
    private static final TextKey PUBLISH_IT = TextKey.of("jsc.cli.phone_app.publish_it",
            "Publish it to the family's store: sgpack publish %s");
    private static final TextKey ONE_ERROR = TextKey.of("jsc.cli.phone_app.one_error", "1 error");
    private static final TextKey ERRORS = TextKey.of("jsc.cli.phone_app.errors", "%s errors");
    private static final String TARGET = "--target";
    private static final String BIN = "bin";
    private static final int KILOBYTE = 1_024;

    private PhoneAppBuild() {
    }

    /** Builds what the command's words name. */
    static void build(final CliContext ctx, final String verb) {
        final String folder = ctx.arg(2);
        if (folder.isEmpty() || folder.startsWith("--")) {
            ctx.out().error(CliTexts.USAGE.with(verb, USAGE));
            return;
        }
        MobileFamily family = MobileFamily.DROIDIX;
        if (TARGET.equals(ctx.arg(3))) {
            family = familyOf(ctx.arg(4));
            if (family == null) {
                ctx.out().error(CliTexts.SAID_BY.with(verb, NO_TARGET.with(ctx.arg(4))));
                return;
            }
        }
        final String separator = ctx.computer().shellFamily() == ShellFamily.DOS ? "\\" : "/";
        final String within = folder.endsWith(separator) ? folder : folder + separator;
        final List<IProgrammingLanguage.SourceText> sources = new ArrayList<>();
        final Map<String, String> pictures = new LinkedHashMap<>();
        String manifest = "";
        for (final String name : ctx.computer().fileNames(SigmaCommands.at(ctx.computer(), folder))) {
            final String lower = name.toLowerCase(Locale.ROOT);
            final boolean source = lower.endsWith("." + LanguageLevel.SIGMA_SHARP.sourceExtension());
            if (!source && !lower.endsWith(AppBuild.PICTURE) && !AppFacts.FILE.equals(lower)) {
                continue;
            }
            final ICliComputer.FsResult read = ctx.computer().readFile(SigmaCommands.at(ctx.computer(),
                    within + name));
            if (!read.ok()) {
                ctx.out().error(CliTexts.SAID_BY.with(verb, read.message()));
                return;
            }
            final String text = read.message().english();
            if (source) {
                sources.add(new IProgrammingLanguage.SourceText(name, text));
            } else if (lower.endsWith(AppBuild.PICTURE)) {
                pictures.put(name, text);
            } else {
                manifest = text;
            }
        }
        if (sources.isEmpty()) {
            ctx.out().error(CliTexts.SAID_BY.with(verb, NO_SOURCES.with(folder)));
            return;
        }
        final String project = projectOf(ctx, folder);
        final AppBuild.Built built = compile(ctx, family, project, manifest, pictures, sources);
        if (built.app() == null) {
            ctx.computer().report(JscEvents.SIGMA_COMPILE_ERROR, "");
            built.complaints().forEach(complaint -> ctx.out().error(complaint.text()));
            final int errors = built.complaints().size();
            ctx.out().error(CliTexts.SAID_BY.with(verb, errors == 1 ? ONE_ERROR : ERRORS.with(errors)));
            return;
        }
        final String text = built.app().write();
        if (text.length() > AppPackage.MOST_CHARS) {
            ctx.out().error(CliTexts.SAID_BY.with(verb, TOO_BIG.with(project)));
            return;
        }
        ctx.computer().makeDir(SigmaCommands.at(ctx.computer(), within + BIN));
        final String path = within + BIN + separator + AppPackage.fileName(project, family);
        final ICliComputer.FsResult written = ctx.computer().writeMade(SigmaCommands.at(ctx.computer(), path),
                text);
        if (!written.ok()) {
            ctx.out().error(CliTexts.SAID_BY.with(verb, written.message()));
            return;
        }
        ctx.out().ok(BUILT.with(project, path, family.word(), AppBuild.since(family),
                Math.max(1, text.length() / KILOBYTE)));
        ctx.out().dim(PUBLISH_IT.with(path));
    }

    private static AppBuild.Built compile(final CliContext ctx, final MobileFamily family, final String project,
                                          final String manifest, final Map<String, String> pictures,
                                          final List<IProgrammingLanguage.SourceText> sources) {
        final IProgrammingLanguage language = JsComputersApi.languages().sourceOf(
                LanguageLevel.SIGMA_SHARP.sourceExtension());
        if (language == null) {
            throw new IllegalStateException(JsComputers.MODID + " registers its own language");
        }
        final List<String> defines = List.of(SigmaVersions.symbolOf(ctx.computer().era().id()));
        // Whoever publishes it is its maker, when its manifest names none.
        return AppBuild.build(family, project, manifest, "", pictures,
                isa -> language.compile(sources, new IProgrammingLanguage.CompileOptions(isa,
                        IProgrammingLanguage.CompileOptions.NEWEST, defines)));
    }

    /* The project's name: its folder's, or the last folder of the prompt's when it is built from inside. */
    private static String projectOf(final CliContext ctx, final String folder) {
        final String here = ".".equals(folder) ? ctx.computer().currentLocation().storagePath() : folder;
        final String plain = here.replace('\\', '/').replaceAll("/+$", "");
        final String leaf = plain.substring(plain.lastIndexOf('/') + 1);
        return leaf.isEmpty() || leaf.endsWith(":") ? "App" : leaf;
    }

    private static MobileFamily familyOf(final String said) {
        for (final MobileFamily family : MobileFamily.values()) {
            if (family.serializedName().equalsIgnoreCase(said) || family.packageExtension().equalsIgnoreCase(said)) {
                return family;
            }
        }
        return null;
    }
}
