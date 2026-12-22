/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.vm.listing.AsmWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

/**
 * An app of a player's built into the package of a family (computers/docs/design/sigma.md): its program compiled for
 * the processors of every phone and tablet there is, one build after another, with what its {@code app.manifest} says
 * and its pictures, by Virtual Studio and by the prompt's {@code sigma build --app} alike.
 */
public final class AppBuild {

    /** What the pictures an app brings are kept as. */
    public static final String PICTURE = ".pix";

    private AppBuild() {
    }

    /**
     * Builds the app of the project {@code project}.
     *
     * @param manifest what its {@code app.manifest} says, or empty for a project with none, which goes by its name
     * @param maker    who builds it, its maker when its manifest names none
     * @param pictures the pictures it brings, by their files' names
     * @param compile  compiles its sources for the processor of that id
     */
    public static Built build(final MobileFamily family, final String project, final String manifest,
                              final String maker, final Map<String, String> pictures,
                              final Function<String, IProgrammingLanguage.CompileResult> compile) {
        final List<String> listings = new ArrayList<>();
        for (final String isa : List.of(Isas.ARM32.id(), Isas.ARM64.id())) {
            final IProgrammingLanguage.CompileResult result = compile.apply(isa);
            if (!result.ok()) {
                return new Built(null, result.complaints());
            }
            listings.add(result.binary());
        }
        final AppFacts said = manifest.isBlank() ? AppFacts.fresh(project, maker) : AppFacts.read(manifest);
        final AppFacts facts = (said.title().isBlank() ? said.titled(project) : said).madeBy(maker);
        return new Built(new AppPackage(family, facts, AsmWriter.universal(listings), pictures), List.of());
    }

    /** The year of the first system of {@code family}, which every app made for it runs on. */
    public static int since(final MobileFamily family) {
        int first = Integer.MAX_VALUE;
        for (final MobileSystem system : MobileSystem.values()) {
            if (system.family() == family) {
                first = Math.min(first, system.year());
            }
        }
        return first;
    }

    /**
     * What a build came to.
     *
     * @param app        the package, or null when it did not build
     * @param complaints why it did not
     */
    public record Built(@Nullable AppPackage app, List<IProgrammingLanguage.Complaint> complaints) {

        public Built {
            complaints = List.copyOf(complaints);
        }
    }
}
