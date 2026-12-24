/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.cli.ICliComputer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * Ethera's validator keys as files (computers/docs/design/teracoin.md, "Ethera"): the Crypto Wallet writes one beside
 * the wallet that staked it, {@code validator_1.key}, and a validator client signs for every key file its computer
 * sees, where it sees wallets. The key belongs to the file: a copy of it on a second machine is a second signer, and
 * two signers for one key are slashed.
 */
public final class ValidatorKeys {

    /** The ending of a validator key's file. */
    public static final String EXTENSION = ".key";
    /** The most key files one computer's client signs for. */
    public static final int MOST = 64;
    /* The first line of every key file, so one is told from any other. */
    private static final String HEADER = "Lightkeep validator key, Ethera";
    private static final String VALIDATOR = "validator=";
    private static final String KEY = "key=";

    private ValidatorKeys() {
    }

    /** The file name of a wallet's validator {@code number}: validator_1.key. */
    public static String fileName(final int number) {
        return "validator_" + number + EXTENSION;
    }

    /** The text of the key file of the validator {@code index} on the chain, whose key is {@code secret}. */
    public static String content(final int index, final String secret) {
        return HEADER + "\n" + VALIDATOR + index + "\n" + KEY + secret + "\n";
    }

    /**
     * Writes the key of the validator {@code index}, the wallet's {@code number}, into {@code folder}. The path
     * written, or null when it could not be.
     */
    @Nullable
    public static String write(final FileService files, final String folder, final int number, final int index,
                               final String secret) {
        final String path = reserve(files, folder, number);
        return path != null && fill(files, path, index, secret) ? path : null;
    }

    /**
     * Makes the file a validator's key will go into, before anything is staked, so a stake never ends with no place
     * for its key: the file of the wallet's {@code number}, or the next number no other wallet's key is under in
     * {@code folder}. Its path, or null when the folder takes no file.
     */
    @Nullable
    public static String reserve(final FileService files, final String folder, final int number) {
        if (!files.folderExists(folder)) {
            files.makeFolder(folder);
        }
        int free = number;
        while (files.exists(WalletFiles.join(folder, fileName(free)))) {
            free++;
        }
        // As long as any key is, so the disk has the room when the key comes.
        final String path = WalletFiles.join(folder, fileName(free));
        return files.write(path, content(Integer.MAX_VALUE, "0".repeat(TeracoinAddress.KEY_LENGTH))) ? path : null;
    }

    /** Writes the key of the validator {@code index} into the file {@link #reserve} made. Whether it did. */
    public static boolean fill(final FileService files, final String path, final int index, final String secret) {
        return files.write(path, content(index, secret));
    }

    /** The validator key in the file at {@code path}, or none when it holds none. */
    public static Optional<KeyFile> read(final FileService files, final String path) {
        final ICliComputer.FsResult read = files.readFile(path);
        if (!read.ok()) {
            return Optional.empty();
        }
        boolean header = false;
        int index = 0;
        String secret = "";
        for (final String line : read.message().english().split("\n")) {
            final String trimmed = line.trim();
            if (trimmed.equals(HEADER)) {
                header = true;
            } else if (trimmed.startsWith(VALIDATOR)) {
                try {
                    index = Integer.parseInt(trimmed.substring(VALIDATOR.length()));
                } catch (final NumberFormatException wrong) {
                    index = 0;
                }
            } else if (trimmed.startsWith(KEY)) {
                secret = trimmed.substring(KEY.length());
            }
        }
        if (!header || index <= 0 || secret.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new KeyFile(path, WalletFiles.fileName(path), index, secret));
    }

    /** Every validator key file {@code host} sees, where it sees wallets, at most {@link #MOST}. */
    public static List<KeyFile> all(final FileService files, final IOsHost host) {
        final List<KeyFile> out = new ArrayList<>();
        for (final String folder : WalletFiles.folders(files, host)) {
            for (final String name : files.list(folder)) {
                if (out.size() >= MOST) {
                    return out;
                }
                if (!name.endsWith("/") && name.toLowerCase(Locale.ROOT).endsWith(EXTENSION)) {
                    read(files, WalletFiles.join(folder, name)).ifPresent(found -> {
                        // The same key seen twice on one machine, its disk and a stick, is still one signer.
                        if (out.stream().noneMatch(one -> one.index() == found.index())) {
                            out.add(found);
                        }
                    });
                }
            }
        }
        return out;
    }

    /** A validator key found on a computer: where its file is, its name, the validator and its key. */
    public record KeyFile(String path, String file, int index, String secret) {
    }
}
