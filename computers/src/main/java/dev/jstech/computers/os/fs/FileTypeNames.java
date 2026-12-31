/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What each kind of file the machines know is called in a listing's Type column and in a New menu. The kinds a
 * language owns are named by that language instead, so they have no name here.
 */
@TextHolder
final class FileTypeNames {

    static final TextKey IQL = TextKey.of("jsc.file_type.iql", "IQL script");
    static final TextKey TXT = TextKey.of("jsc.file_type.txt", "Text");
    static final TextKey RTF = TextKey.of("jsc.file_type.rtf", "Rich Text");
    static final TextKey LOG = TextKey.of("jsc.file_type.log", "Log");
    static final TextKey CFG = TextKey.of("jsc.file_type.cfg", "Configuration");
    static final TextKey CSV = TextKey.of("jsc.file_type.csv", "Table");
    static final TextKey CSS = TextKey.of("jsc.file_type.css", "Style sheet");
    static final TextKey CMD = TextKey.of("jsc.file_type.cmd", "Shell script");
    static final TextKey CRAFT = TextKey.of("jsc.file_type.craft", "Craft pattern");
    static final TextKey ADK = TextKey.of("jsc.file_type.adk", "AutodeckCAD drawing");
    static final TextKey MWB = TextKey.of("jsc.file_type.mwb", "Database model");
    static final TextKey VPX = TextKey.of("jsc.file_type.vpx", "Visual Paradox diagram");
    static final TextKey WALLET = TextKey.of("jsc.file_type.wallet", "Teracoin wallet");
    static final TextKey DAT = TextKey.of("jsc.file_type.dat", "Stored item");
    static final TextKey EXE = TextKey.of("jsc.file_type.exe", "Installer");
    static final TextKey DLL = TextKey.of("jsc.file_type.dll", "Library");
    static final TextKey SH = TextKey.of("jsc.file_type.sh", "Install script");
    static final TextKey PKG = TextKey.of("jsc.file_type.pkg", "Package manifest");
    static final TextKey INF = TextKey.of("jsc.file_type.inf", "Setup information");
    static final TextKey BIN = TextKey.of("jsc.file_type.bin", "Installer data");
    static final TextKey CPK = TextKey.of("jsc.file_type.cpk", "Program package");
    static final TextKey APK = TextKey.of("jsc.file_type.apk", "Droidix app");
    static final TextKey QPA = TextKey.of("jsc.file_type.qpa", "qOS app");
    static final TextKey CAB = TextKey.of("jsc.file_type.cab", "Frames Pocket app");
    static final TextKey SLN = TextKey.of("jsc.file_type.sln", "Solution");
    static final TextKey SGSPROJ = TextKey.of("jsc.file_type.sgsproj", "Σ# project");
    static final TextKey SGPROJ = TextKey.of("jsc.file_type.sgproj", "Σ project");
    static final TextKey OGG = TextKey.of("jsc.file_type.ogg", "Ogg Vorbis audio");
    static final TextKey WAV = TextKey.of("jsc.file_type.wav", "Wave audio");
    static final TextKey PIX = TextKey.of("jsc.file_type.pix", "Picture");
    static final TextKey PNG = TextKey.of("jsc.file_type.png", "PNG picture");
    static final TextKey MP4 = TextKey.of("jsc.file_type.mp4", "MP4 video");
    static final TextKey BAK = TextKey.of("jsc.file_type.bak", "Backup");
    static final TextKey BOOK = TextKey.of("jsc.file_type.book", "Book");
    static final TextKey ENCH = TextKey.of("jsc.file_type.ench", "Enchanted book");
    static final TextKey MAP = TextKey.of("jsc.file_type.map", "Map");
    static final TextKey LIC = TextKey.of("jsc.file_type.lic", "Licence");
    static final TextKey DS = TextKey.of("jsc.file_type.ds", "Dataset");
    static final TextKey MDL = TextKey.of("jsc.file_type.mdl", "AI model");
    static final TextKey CKPT = TextKey.of("jsc.file_type.ckpt", "Training checkpoint");

    private FileTypeNames() {
    }
}
