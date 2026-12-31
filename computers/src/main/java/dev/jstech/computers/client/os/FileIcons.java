/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.api.machine.FileKindDef;
import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.os.fs.BroughtFileKinds;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.sigma.blazar.BlazarBuild;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The small icons every program draws beside a file: a folder, a page marked by what it holds, a cartridge for
 * what cannot be opened.
 *
 * <p>They live in one place so the explorer, the studios' trees and a picker all show the same thing for the same
 * file, and a new kind of file gets its icon once. Each kind is a picture per desktop look at
 * {@code textures/gui/file/<kind>/<skin>.png}; a look without its own falls back the way {@link SkinSprites} says,
 * down to the plain page.
 */
public final class FileIcons {

    /** How big the pictures are drawn, which is the size they are made at. */
    public static final int SIZE = 16;

    /**
     * What an icon stands for, by the folder its pictures are in; one another mod's kind of file has is named with
     * that mod, {@code mymod:recipe}.
     */
    public record Kind(String picture) {
        public static final Kind UP = new Kind("up");
        public static final Kind FOLDER = new Kind("folder");
        public static final Kind HOME = new Kind("home");
        public static final Kind IQL = new Kind("iql");
        public static final Kind DOC = new Kind("doc");
        public static final Kind DAT = new Kind("dat");
        public static final Kind EXE = new Kind("exe");
        public static final Kind PKG = new Kind("pkg");
        public static final Kind INF = new Kind("inf");
        public static final Kind BIN = new Kind("bin");
        public static final Kind CFG = new Kind("cfg");
        public static final Kind LOG = new Kind("log");
        public static final Kind CRAFT = new Kind("craft");
        public static final Kind SOURCE = new Kind("source");
        public static final Kind PROGRAM = new Kind("program");
        public static final Kind BUNDLE = new Kind("bundle");
        public static final Kind IMAGE = new Kind("image");
        public static final Kind AUDIO = new Kind("audio");
        public static final Kind BOOK = new Kind("book");
        public static final Kind ENCH = new Kind("ench");
        public static final Kind MAP = new Kind("map");
        public static final Kind BLZ = new Kind("blz");
        /** A model's weights, the data one is trained on, and a training stopped half way to go on from. */
        public static final Kind MODEL = new Kind("model");
        public static final Kind DATASET = new Kind("dataset");
        public static final Kind CHECKPOINT = new Kind("checkpoint");
    }

    private FileIcons() {
    }

    /**
     * The icon for a file with that extension: the machine's listings get the program page, and a language's own files
     * the source and program pages.
     */
    public static Kind kindOf(final String ext) {
        final String lower = ext == null ? "" : ext.toLowerCase(Locale.ROOT);
        if (MachineListing.claims(lower)) {
            return Kind.PROGRAM;
        }
        // A Blazar component wears its own page: markup and code together.
        if (BlazarBuild.EXTENSION.equals(lower)) {
            return Kind.BLZ;
        }
        final var language = JsComputersApi.languages().byExtension(lower);
        if (language != null) {
            return language.sourceExtensions().contains(lower) ? Kind.SOURCE : Kind.PROGRAM;
        }
        final FileKindDef brought = BroughtFileKinds.of(lower);
        if (brought != null) {
            return brought.icon() == null ? Kind.DOC : new Kind(brought.icon().toString());
        }
        // Every kind of file is named here, so a new one cannot be added without its icon being chosen.
        return switch (FileType.of(lower)) {
            case IQL -> Kind.IQL;
            case DAT -> Kind.DAT;
            case DS -> Kind.DATASET;
            case MDL -> Kind.MODEL;
            case CKPT -> Kind.CHECKPOINT;
            case EXE, SH -> Kind.EXE;
            case PKG -> Kind.PKG;
            case INF, INI -> Kind.INF;
            case BIN, SYS, FON, DLL -> Kind.BIN;
            // A licence is a program's settings its maker sealed.
            case CFG, LIC, WALLET -> Kind.CFG;
            case LOG -> Kind.LOG;
            case CRAFT -> Kind.CRAFT;
            // An archive, or a backup, is a thing with other things inside it, which is what the parcel stands for.
            case CPK, APK, QPA, CAB, SLN, SGSPROJ, SGPROJ, ARK, BAK -> Kind.BUNDLE;
            // A drawing is a picture of what is to be built, which the picture's icon stands for.
            case PIX, PNG, MP4, ADK, MWB, VPX -> Kind.IMAGE;
            case CSS -> Kind.SOURCE;
            case OGG, WAV -> Kind.AUDIO;
            case BOOK -> Kind.BOOK;
            case ENCH -> Kind.ENCH;
            case MAP -> Kind.MAP;
            case TXT, RTF, CSV, CMD, SGS, SG, ASM, OTHER -> Kind.DOC;
        };
    }

    /** The icon for a path, by its extension, or a folder's when {@code directory}. */
    public static Kind kindOfPath(final String path, final boolean directory) {
        if (directory) {
            return Kind.FOLDER;
        }
        final int dot = path.lastIndexOf('.');
        return kindOf(dot >= 0 && dot < path.length() - 1 ? path.substring(dot + 1) : "");
    }

    /**
     * Draws the icon with its top-left at ({@code x}, {@code y}), {@link #SIZE} square, in the look of that
     * desktop.
     *
     * @param skin the desktop's icon set, a Frames edition or a desktop's id
     */
    public static void draw(final GuiGraphics g, final int x, final int y, final Kind type, final String skin) {
        SkinSprites.draw(g, SkinSprites.find("file", type.picture(), "doc", skin), x, y, SIZE, SIZE, SIZE);
    }
}
