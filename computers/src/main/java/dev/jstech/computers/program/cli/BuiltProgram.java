/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.core.text.Text;

/**
 * A program built the way a person's system builds one (computers/docs/design/sigma.md): beside its source, in
 * {@code bin\Debug} or {@code bin\Release}, under the name its system runs programs by ({@code name.exe} on the
 * Frames, the bare name on a Unix, {@code name.app} on Quince), with a {@code .config} beside it saying its version,
 * what it was built for and the memory it asks for. The listing a person reads goes to {@code obj} when asked for.
 *
 * <p>A built program needs no runtime: the machine runs the listing in it itself. Only source run with
 * {@code sigma run} needs the Sigma Runtime.
 *
 * @param program what the program was written as, as the prompt shows it
 * @param listing the listing written beside it, or empty when none was asked for
 * @param failure what went wrong, or empty when it was built
 */
record BuiltProgram(String program, String listing, Text failure) {

    /**
     * Writes the built program from the listing compiled from {@code source}.
     *
     * @param release whether it goes to {@code bin\Release} rather than {@code bin\Debug}
     * @param withListing whether the listing goes to {@code obj} too
     * @param builtFor the instruction sets it was built for, as a person reads them
     * @param heapMb the memory it asks for in the {@code .config} beside it, in megabytes; 0 for the machine's own
     */
    static BuiltProgram write(final ICliComputer computer, final String source, final String program,
                              final boolean release, final boolean withListing, final String builtFor,
                              final int heapMb) {
        final String separator = computer.shellFamily() == ShellFamily.DOS ? "\\" : "/";
        final int slash = Math.max(source.lastIndexOf('/'), source.lastIndexOf('\\'));
        final String folder = besideSources(slash < 0 ? "" : source.substring(0, slash + 1));
        final String leaf = slash < 0 ? source : source.substring(slash + 1);
        final int dot = leaf.lastIndexOf('.');
        final String name = dot < 0 ? leaf : leaf.substring(0, dot);
        final String bin = folder + "bin" + separator + (release ? "Release" : "Debug");
        computer.makeDir(SigmaCommands.at(computer, folder + "bin"));
        computer.makeDir(SigmaCommands.at(computer, bin));
        final String built = bin + separator + MachineListing.builtName(name, computer.platform());
        final ICliComputer.FsResult written = computer.writeMade(SigmaCommands.at(computer, built), program);
        if (!written.ok()) {
            return new BuiltProgram("", "", written.message());
        }
        computer.writeMade(SigmaCommands.at(computer, built + MachineListing.CONFIG),
                MachineListing.config(computer.platform(), builtFor, heapMb));
        String listing = "";
        if (withListing) {
            computer.makeDir(SigmaCommands.at(computer, folder + "obj"));
            listing = folder + "obj" + separator + name + "." + MachineListing.EXTENSION;
            final ICliComputer.FsResult kept = computer.writeFile(SigmaCommands.at(computer, listing), program);
            if (!kept.ok()) {
                return new BuiltProgram("", "", kept.message());
            }
        }
        return new BuiltProgram(built, listing, Text.EMPTY);
    }

    /*
     * The folder bin and obj go in: the sources' own, or, for sources kept in a src folder the way the editors lay a
     * program out, the folder around it, so the program sits at the top of what was opened.
     */
    private static String besideSources(final String folder) {
        final String trimmed = folder.isEmpty() ? "" : folder.substring(0, folder.length() - 1);
        final int slash = Math.max(trimmed.lastIndexOf('/'), trimmed.lastIndexOf('\\'));
        final String last = trimmed.substring(slash + 1);
        return "src".equalsIgnoreCase(last) ? trimmed.substring(0, slash + 1) : folder;
    }
}
