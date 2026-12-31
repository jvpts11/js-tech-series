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
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.program.cli.ICliComputer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * Teracoin's wallets as files on a computer's disks (computers/docs/design/teracoin.md): a wallet is a small text file
 * the Crypto Wallet makes, keeping the address and the key that spends from it. The address belongs to the file, not
 * to the machine: taking the file to another computer takes the address, and whoever has a copy spends the same
 * coins. A computer's wallets are the files in its wallets folder, and those at the top of, or in a Wallets folder
 * on, any other drive it sees, such as a USB stick.
 */
public final class WalletFiles {

    /** The ending of a wallet's file. */
    public static final String EXTENSION = ".wallet";
    /** The most wallets one computer lists. */
    public static final int MOST = 16;
    /** The letters of a wallet's name at most, its ending left out. */
    public static final int NAME_MOST = 24;
    /* The first line of every wallet's file, so one is told from any other text. */
    private static final String HEADER = "Blockwright Crypto Wallet, Teracoin";
    private static final String ADDRESS = "address=";
    private static final String KEY = "key=";
    /* A wallet switched to Ethera once keeps its Ethera address and key below its Teracoin ones. */
    private static final String ETA_ADDRESS = "eta_address=";
    private static final String ETA_KEY = "eta_key=";
    /* The hash of the PIN that confirms a payment from the wallet, once one is chosen. */
    private static final String PIN = "pin=";

    private WalletFiles() {
    }

    /** The hash of the PIN of the wallet's file at {@code path}, or empty while it has none. */
    public static String pinOf(final FileService files, final String path) {
        final ICliComputer.FsResult read = files.readFile(path);
        if (!read.ok()) {
            return "";
        }
        for (final String line : read.message().english().split("\n")) {
            if (line.trim().startsWith(PIN)) {
                return line.trim().substring(PIN.length());
            }
        }
        return "";
    }

    /** Gives the wallet's file at {@code path} the PIN whose hash is {@code hash}; whether it was written. */
    public static boolean setPin(final FileService files, final String path, final String hash) {
        return pinOf(files, path).isEmpty() && files.append(path, PIN + hash + "\n");
    }

    /**
     * The folders {@code host}'s wallets and validator keys are looked for in: its wallets folder, then the top of, and
     * a Wallets folder on, every other drive it sees.
     */
    public static List<String> folders(final FileService files, final IOsHost host) {
        final Set<String> folders = new LinkedHashSet<>();
        folders.add(folder(host));
        for (final ICliComputer.MountInfo mount : files.mounts()) {
            if (mount.ready() && mount.drive() != 'C') {
                folders.add(mount.drive() + ":/");
                folders.add(mount.drive() + ":/Wallets");
            }
        }
        return List.copyOf(folders);
    }

    /** The text of a wallet's file holding Teracoin's {@code keys} and, when not null, Ethera's {@code eta}. */
    public static String content(final TeracoinChain.Keys keys, @Nullable final TeracoinChain.Keys eta) {
        final String trc = content(keys);
        return eta == null ? trc : trc + ETA_ADDRESS + eta.address() + "\n" + ETA_KEY + eta.key() + "\n";
    }

    /**
     * Writes Ethera's {@code eta} into the file of {@code wallet}, which had none: the wallet as it is now, or none
     * when the file could not be written.
     */
    public static Optional<Wallet> addEthera(final FileService files, final Wallet wallet,
                                             final TeracoinChain.Keys eta) {
        final String pin = pinOf(files, wallet.path());
        final String text = content(new TeracoinChain.Keys(wallet.address(), wallet.key()), eta)
                + (pin.isEmpty() ? "" : PIN + pin + "\n");
        if (!files.write(wallet.path(), text)) {
            return Optional.empty();
        }
        return Optional.of(new Wallet(wallet.path(), wallet.file(), wallet.address(), wallet.key(), eta.address(),
                eta.key()));
    }

    /** The folder {@code host}'s system keeps wallets in, on its system disk, as its paths are written. */
    public static String folder(final IOsHost host) {
        final OsDef os = host.installedOs();
        final String folder = os == null ? SystemLayout.WALLETS_DIR
                : SystemLayout.walletsDirFor(os, OsRegistry.kernelOf(os));
        return "C:/" + folder;
    }

    /** The text of a wallet's file holding {@code keys}. */
    public static String content(final TeracoinChain.Keys keys) {
        return HEADER + "\n" + ADDRESS + keys.address() + "\n" + KEY + keys.key() + "\n";
    }

    /** The wallet in the file at {@code path}, or none when it holds none. */
    public static Optional<Wallet> read(final FileService files, final String path) {
        final ICliComputer.FsResult read = files.readFile(path);
        return read.ok() ? parse(path, read.message().english()) : Optional.empty();
    }

    /** The wallet a file at {@code path} holding {@code text} is, or none when it is not a wallet's. */
    public static Optional<Wallet> parse(final String path, final String text) {
        String address = "";
        String key = "";
        String etaAddress = "";
        String etaKey = "";
        boolean header = false;
        for (final String line : text.split("\n")) {
            final String trimmed = line.trim();
            if (trimmed.equals(HEADER)) {
                header = true;
            } else if (trimmed.startsWith(ETA_ADDRESS)) {
                etaAddress = trimmed.substring(ETA_ADDRESS.length());
            } else if (trimmed.startsWith(ETA_KEY)) {
                etaKey = trimmed.substring(ETA_KEY.length());
            } else if (trimmed.startsWith(ADDRESS)) {
                address = trimmed.substring(ADDRESS.length());
            } else if (trimmed.startsWith(KEY)) {
                key = trimmed.substring(KEY.length());
            }
        }
        if (!header || !TeracoinAddress.valid(address) || !TeracoinAddress.validKey(key)) {
            return Optional.empty();
        }
        if (!Coin.ETA.valid(etaAddress) || !TeracoinAddress.validKey(etaKey)) {
            etaAddress = "";
            etaKey = "";
        }
        return Optional.of(new Wallet(path, fileName(path), address, key, etaAddress, etaKey));
    }

    /** Every wallet {@code host} sees, those in its wallets folder first, at most {@link #MOST}. */
    public static List<Wallet> all(final FileService files, final IOsHost host) {
        final List<Wallet> out = new ArrayList<>();
        for (final String folder : folders(files, host)) {
            for (final String name : files.list(folder)) {
                if (out.size() >= MOST) {
                    return out;
                }
                if (!name.endsWith("/") && name.toLowerCase(Locale.ROOT).endsWith(EXTENSION)) {
                    read(files, join(folder, name)).ifPresent(out::add);
                }
            }
        }
        return out;
    }

    /**
     * The letter of a drive a copy may go to beside the system disk, a USB stick or the like; 0 when there is none. A
     * Coldkey in a USB port has a letter too and holds no files, so what has no room at all is no drive for a copy.
     */
    public static char copyDrive(final FileService files) {
        for (final ICliComputer.MountInfo mount : files.mounts()) {
            if (mount.ready() && mount.drive() != 'C' && mount.capacityMbEq() > 0L
                    && files.folderExists(mount.drive() + ":/")) {
                return mount.drive();
            }
        }
        return 0;
    }

    /** A wallet's name as a player typed it, cut to what a file may be called; empty when nothing of it is left. */
    public static String cleanName(final String typed) {
        final StringBuilder out = new StringBuilder();
        for (final char c : typed.trim().toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == '-' || c == '_') {
                out.append(c);
            }
            if (out.length() >= NAME_MOST) {
                break;
            }
        }
        return out.toString();
    }

    /** Where the wallet named {@code name} in {@code folder} is written, the folder's own slash kept to one. */
    public static String pathOf(final String folder, final String name) {
        return join(folder, name + EXTENSION);
    }

    /** Where the copy of the wallet named {@code name} goes on the drive {@code drive}: at its top. */
    public static String copyPath(final char drive, final String name) {
        return drive + ":/" + name + EXTENSION;
    }

    /**
     * Writes a new wallet holding {@code keys} as {@code name} in {@code folder}, and a copy at the top of the drive
     * {@code copyTo} when it is not 0 and nothing of that name is there. The path written, or null when it could not
     * be.
     */
    @Nullable
    public static String write(final FileService files, final String folder, final String name,
                               final TeracoinChain.Keys keys, final char copyTo) {
        final String path = pathOf(folder, name);
        if (files.exists(path)) {
            return null;
        }
        if (!files.folderExists(folder)) {
            files.makeFolder(folder);
        }
        if (!files.write(path, content(keys))) {
            return null;
        }
        if (copyTo != 0 && !files.exists(copyPath(copyTo, name))) {
            files.write(copyPath(copyTo, name), content(keys));
        }
        return path;
    }

    /** The file name at the end of {@code path}. */
    public static String fileName(final String path) {
        final String forward = path.replace('\\', '/');
        return forward.substring(forward.lastIndexOf('/') + 1);
    }

    /** The folder {@code path} is in. */
    public static String folderOf(final String path) {
        final String forward = path.replace('\\', '/');
        final int slash = forward.lastIndexOf('/');
        return slash < 0 ? "" : forward.substring(0, slash);
    }

    /** {@code name} in {@code folder}, the folder's own slash kept to one. */
    public static String join(final String folder, final String name) {
        return folder.endsWith("/") ? folder + name : folder + "/" + name;
    }

    /**
     * A wallet found on a computer: where its file is, its name, its Teracoin address and key, and its Ethera address
     * and key, empty until it is first switched to Ethera.
     */
    public record Wallet(String path, String file, String address, String key, String etaAddress, String etaKey) {

        /** A wallet that has never been switched to Ethera. */
        public Wallet(final String path, final String file, final String address, final String key) {
            this(path, file, address, key, "", "");
        }

        /** Whether it has an Ethera address. */
        public boolean hasEthera() {
            return !etaAddress.isEmpty();
        }

        /** Its address on {@code coin}. */
        public String addressOf(final Coin coin) {
            return coin == Coin.ETA ? etaAddress : address;
        }

        /** Its key on {@code coin}. */
        public String keyOf(final Coin coin) {
            return coin == Coin.ETA ? etaKey : key;
        }
    }
}
