/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import dev.jstech.computers.autodeck.AdkAssist;
import dev.jstech.computers.autodeck.AdkFile;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.files.FileAccess;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.iql.IqlScript;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * The files of their own some parts of a program bring, laid in its folder as its setup ends and taken away with the
 * part: AutodeckCAD's drawings to start from, the Midsoft IQL Server's reference of the language and the script of its
 * sample database, which is run then and there on a network that can keep one.
 */
final class PartFiles {

    private static final String IQL_FILES = "/data/jsc/program_files/iql_server/";
    private static final List<String> BOOKS = List.of("QUERY", "SELECT", "MOVING", "CRAFT", "VIEWS", "JOBS", "TABLES");
    private static final String SAMPLE_SCRIPT = "samples/ores.iql";
    /* What the drawings to start from are asked of Assist as, by the name each is saved under. */
    private static final Map<String, String> DRAWINGS = Map.of("Tower.adk", "a tower five by five, nine tall",
            "House.adk", "a house seven by six, a spruce floor", "Gatehouse.adk", "a gatehouse nine by seven");
    private static final int MOST_ROWS = 64;

    private PartFiles() {
    }

    /** Lays the files of the parts that are in {@code after} and were not before, and takes away the others'. */
    static void settle(final IOsHost host, final ServerLevel level, final ProgramSpec spec, final Set<String> before,
                       final Set<String> after) {
        final String program = spec.id().toString();
        final String folder = ProgramFilesProjection.folderOf(host, spec);
        final ItemStack disk = host.systemDisk();
        if (folder.isEmpty() || disk == null || disk.isEmpty()) {
            return;
        }
        for (final String part : ProgramParts.whole(program)) {
            final Map<String, String> files = filesOf(program, part);
            if (files.isEmpty() || before.contains(part) && after.contains(part)) {
                continue;
            }
            if (after.contains(part)) {
                files.forEach((name, text) -> lay(host, level, disk, folder + "/" + name, text));
                if (program.equals(ProgramParts.IQL_SERVER) && part.equals(ProgramParts.SAMPLES)) {
                    makeSampleDatabase(host, level);
                }
            } else {
                files.keySet().forEach(name -> DiskFilesystem.delete(disk, folder + "/" + name));
            }
        }
    }

    private static Map<String, String> filesOf(final String program, final String part) {
        final Map<String, String> out = new LinkedHashMap<>();
        if (program.equals(ProgramParts.AUTODECK) && part.equals(ProgramParts.SAMPLES)) {
            DRAWINGS.forEach((name, said) -> out.put("Samples/" + name,
                    AdkFile.write(AdkAssist.drafts(said, Map.of()).getFirst().drawing())));
        } else if (program.equals(ProgramParts.IQL_SERVER) && part.equals(ProgramParts.SAMPLES)) {
            out.put("Samples/ores.iql", text(IQL_FILES + SAMPLE_SCRIPT));
        } else if (program.equals(ProgramParts.IQL_SERVER) && part.equals(ProgramParts.BOOKS)) {
            BOOKS.forEach(book -> out.put("Books/" + book + ".txt", text(IQL_FILES + "books/" + book + ".txt")));
        }
        return out;
    }

    private static void lay(final IOsHost host, final ServerLevel level, final ItemStack disk, final String path,
                            final String text) {
        final FilesystemKind kind = FileAccess.filesystemKindOf(host);
        final String name = path.substring(path.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (DiskFilesystem.mkdirs(disk, path.substring(0, path.lastIndexOf('/')), kind)) {
            DiskFilesystem.write(disk, path, FileType.of(name), text,
                    host.systemDiskFreeWeight() + DiskFilesystem.weightOf(disk, path), kind, level.getDayTime());
        }
    }

    /*
     * The sample database made on the network this Mainframe runs, up to the first statement it refuses: with no
     * server to keep it, or one of that name already, the script is left in the folder to be run when there is.
     */
    private static void makeSampleDatabase(final IOsHost host, final ServerLevel level) {
        if (!(host instanceof MainframeBlockEntity mainframe)) {
            return;
        }
        final ServerCliComputer machine = new ServerCliComputer(mainframe, level);
        for (final IqlScript.Statement statement : IqlScript.split(text(IQL_FILES + SAMPLE_SCRIPT))) {
            if (!mainframe.networkOperations().query(IqlEngine.viewOf(machine), statement.text(), MOST_ROWS).ok()) {
                return;
            }
        }
    }

    private static String text(final String path) {
        try (InputStream in = PartFiles.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("no file at " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
