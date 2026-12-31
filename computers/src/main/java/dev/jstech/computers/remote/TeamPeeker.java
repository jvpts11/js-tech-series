/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

/**
 * TeamPeeker, the remote control anyone can use (computers/docs/design/programs.md): a computer running it is reached
 * by its name and a one-time code, from any system on any federated network, through TeamPeeker's own way round, so
 * no port need be forwarded. Its free licence is for personal use; a licence file, found on a stick in an abandoned
 * datacenter or office, loaded once, makes a computer's TeamPeeker licensed for good, on as many computers as load it.
 */
@TextHolder
public final class TeamPeeker {

    /** The program a computer must run to be peeked at, and to peek. */
    public static final String PROGRAM = JsComputers.MODID + ":teampeeker";
    /** How long a free licence's session runs before TeamPeeker suspects commercial use, and then how long it lasts. */
    public static final int NAG_TICKS = 3 * 60 * 20;
    public static final int NAG_SECONDS = 10;
    /** The first line of every licence file, which the program looks for. */
    public static final String LICENCE_HEADER = "TeamPeeker licence";
    /** The companies whose licences were left on sticks in the places they abandoned. */
    public static final List<String> LICENSEES = List.of("Northbank Data Systems", "Mesa Works",
            "Harbour Freight Lines", "Cobalt Ridge Hosting", "Ashford & Lyle Accounting");

    static final TextKey NOT_A_LICENCE = TextKey.of("jsc.teampeeker.not_a_licence",
            "%s is not a TeamPeeker licence.");
    static final TextKey FORGED = TextKey.of("jsc.teampeeker.forged",
            "%s is a licence whose seal does not match: it was changed by hand.");
    static final TextKey NO_FILE = TextKey.of("jsc.teampeeker.no_file", "There is no file at %s.");
    static final TextKey NOT_FOUND = TextKey.of("jsc.teampeeker.not_found",
            "TeamPeeker finds no partner called %s on this network or the networks federated with it.");
    static final TextKey NOT_RUNNING = TextKey.of("jsc.teampeeker.not_running",
            "%s does not have TeamPeeker on it.");
    static final TextKey WRONG_CODE = TextKey.of("jsc.teampeeker.wrong_code",
            "That is not %s's code: the code changes each time its TeamPeeker opens.");
    static final TextKey NO_TEAMPEEKER = TextKey.of("jsc.teampeeker.no_teampeeker",
            "This computer does not have TeamPeeker on it.");
    static final TextKey TOO_MANY_CODES = TextKey.of("jsc.teampeeker.too_many_codes",
            "Too many wrong codes: TeamPeeker takes another from you in %s seconds.");
    static final TextKey NOT_KEPT = TextKey.of("jsc.teampeeker.not_kept",
            "The licence could not be kept on this computer: %s");

    /*
     * Each computer's one-time code, made the first time someone asks for it after its TeamPeeker opened. The servers
     * of a rack share the rack's address, so each is told from the others by its row: one's code opens no other.
     */
    private static final Map<Place, String> CODES = new ConcurrentHashMap<>();
    /* The row of a computer that is no rack's server. */
    private static final int NO_ROW = -1;
    /* The wrong codes players tried lately, which make them wait. */
    private static final CodeTries TRIES = new CodeTries();
    private static final long TICKS_A_SECOND = 20L;
    private static final String LICENSED_TO = "Licensed to: ";
    private static final String KIND = "Kind: ";
    private static final String VALID = "Valid: ";
    private static final String SEAL = "Seal: ";
    private static final String FRAMES_FOLDER = "C:\\ProgramData\\TeamPeeker";
    private static final String FRAMES_FILE = FRAMES_FOLDER + "\\licence.lic";
    private static final String UNIX_FILE = "/etc/teampeeker.lic";

    private TeamPeeker() {
    }

    /**
     * The one-time code of the computer at {@code host}, the server it shows when it is a rack, as its TeamPeeker shows
     * it: {@code 7 41 29}.
     */
    public static String codeOf(final ServerLevel level, final IHostAddress host) {
        return CODES.computeIfAbsent(placeOf(level, host), at -> freshCode(level.getRandom()));
    }

    /** Gives the computer at {@code host} a new code, as TeamPeeker does each time it opens. */
    public static String newCode(final ServerLevel level, final IHostAddress host) {
        final String code = freshCode(level.getRandom());
        CODES.put(placeOf(level, host), code);
        return code;
    }

    /** Why no code of {@code player}'s is looked at at {@code now}, after too many wrong ones; null when one is. */
    @Nullable
    static Text waitFor(final UUID player, final long now) {
        final long wait = TRIES.waits(player, now);
        return wait <= 0L ? null : TOO_MANY_CODES.with((wait + TICKS_A_SECOND - 1) / TICKS_A_SECOND);
    }

    /**
     * Whether {@code typed}, tried by {@code player} at {@code now}, is the code of the computer at {@code host}, or of
     * the server in its row {@code row} when it is a rack, -1 for a computer that is none; spaces aside.
     */
    static boolean tried(final UUID player, final IHostAddress host, final int row, final String typed,
                         final long now) {
        final String code = CODES.get(new Place(host, row));
        if (code != null && digits(code).equals(digits(typed))) {
            return true;
        }
        TRIES.wrong(player, now);
        return false;
    }

    /** Forgets every code and every wrong try, as the server stops. */
    public static void forgetAll() {
        CODES.clear();
        TRIES.clear();
    }

    /** Whether {@code machine} has TeamPeeker on it. */
    public static boolean installedOn(final IOsHost machine) {
        return machine.console() != null && machine.console().isInstalled(PROGRAM);
    }

    /** The licence {@code machine}'s TeamPeeker has loaded, if any. */
    public static Optional<Licence> licenceOf(final ServerLevel level, final IOsHost machine) {
        if (!(machine instanceof IComputerTerminalHost terminal)) {
            return Optional.empty();
        }
        final ServerCliComputer shell = new ServerCliComputer(terminal, level);
        final ICliComputer.FsResult read = shell.readFile(fileOf(shell));
        return read.ok() ? Licence.read(read.message().english()) : Optional.empty();
    }

    /**
     * Loads the licence file at {@code path} on {@code machine} into its TeamPeeker: the licence it holds once it is
     * one and its seal matches, else why not.
     */
    public static Loaded load(final ServerLevel level, final IOsHost machine, final String path) {
        if (!(machine instanceof IComputerTerminalHost terminal)) {
            return Loaded.refused(NO_FILE.with(path));
        }
        final ServerCliComputer shell = new ServerCliComputer(terminal, level);
        final ICliComputer.FsResult read = shell.readFile(path);
        if (!read.ok()) {
            return Loaded.refused(NO_FILE.with(path));
        }
        final String content = read.message().english();
        if (!content.startsWith(LICENCE_HEADER)) {
            return Loaded.refused(NOT_A_LICENCE.with(path));
        }
        final Optional<Licence> licence = Licence.read(content);
        if (licence.isEmpty()) {
            return Loaded.refused(FORGED.with(path));
        }
        if (shell.shellFamily() == ShellFamily.DOS) {
            shell.makeDir("C:\\ProgramData");
            shell.makeDir(FRAMES_FOLDER);
        } else {
            shell.makeDir("/etc");
        }
        // The program's own copy is a file it keeps, of a kind nobody edits as a document.
        final ICliComputer.FsResult kept = shell.writeMade(fileOf(shell), content);
        return kept.ok() ? new Loaded(licence.get(), null) : Loaded.refused(NOT_KEPT.with(kept.message()));
    }

    /** A licence file's whole text for {@code licensee}, sealed, as the sticks left in abandoned places hold one. */
    public static String licenceFile(final String licensee) {
        final String kind = "Corporate, commercial use";
        final String valid = "no end date";
        return LICENCE_HEADER + "\n" + LICENSED_TO + licensee + "\n" + KIND + kind + "\n" + VALID + valid + "\n"
                + SEAL + seal(licensee, kind, valid) + "\n";
    }

    /* The computer {@code host} answers as now: a machine of its own, or the server a rack shows, by its row. */
    private static Place placeOf(final ServerLevel level, final IHostAddress host) {
        return new Place(host, Hosts.at(level, host) instanceof AbstractServerHostBlockEntity cabinet
                ? cabinet.shownRow() : NO_ROW);
    }

    private static String fileOf(final ServerCliComputer shell) {
        return shell.shellFamily() == ShellFamily.DOS ? FRAMES_FILE : UNIX_FILE;
    }

    /* Six digits, shown as TeamPeeker shows a code: one, then two pairs. */
    private static String freshCode(final RandomSource random) {
        final int n = random.nextInt(1_000_000);
        final String six = String.format(Locale.ROOT, "%06d", n);
        return six.charAt(0) + " " + six.substring(1, 3) + " " + six.substring(3);
    }

    private static String digits(final String code) {
        return code.replaceAll("[^0-9]", "");
    }

    /* The maker's seal over what a licence says, so one changed by hand no longer loads. */
    private static String seal(final String licensee, final String kind, final String valid) {
        return Integer.toHexString(("teampeeker|" + licensee + "|" + kind + "|" + valid).hashCode());
    }

    /**
     * What a licence says.
     *
     * @param licensee who it is licensed to
     * @param kind     what use it allows
     * @param valid    until when
     */
    public record Licence(String licensee, String kind, String valid) {

        /** The licence {@code content} holds, if it is one and its seal matches. */
        static Optional<Licence> read(final String content) {
            String licensee = null;
            String kind = null;
            String valid = null;
            String seal = null;
            for (final String line : content.split("\n")) {
                if (line.startsWith(LICENSED_TO)) {
                    licensee = line.substring(LICENSED_TO.length()).trim();
                } else if (line.startsWith(KIND)) {
                    kind = line.substring(KIND.length()).trim();
                } else if (line.startsWith(VALID)) {
                    valid = line.substring(VALID.length()).trim();
                } else if (line.startsWith(SEAL)) {
                    seal = line.substring(SEAL.length()).trim();
                }
            }
            if (licensee == null || kind == null || valid == null || !seal(licensee, kind, valid).equals(seal)) {
                return Optional.empty();
            }
            return Optional.of(new Licence(licensee, kind, valid));
        }
    }

    /**
     * How loading a licence went: the licence, or why not.
     *
     * @param licence the licence loaded, null when it was not
     * @param refusal why not, null when it was
     */
    public record Loaded(@Nullable Licence licence, @Nullable Text refusal) {

        static Loaded refused(final Text why) {
            return new Loaded(null, why);
        }
    }

    /* A computer a code belongs to: where it answers, and its row when it is one of a rack's servers. */
    private record Place(IHostAddress host, int row) {
    }
}
