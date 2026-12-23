/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import java.util.List;

/**
 * A computer's files, on the drives it sees and in the folders its network shares with it.
 *
 * <p>A path is written as the computer's own prompt writes it: {@code C:\NOTES\TODO.TXT} on MC-DOS and Frames,
 * {@code /home/player/todo.txt} on the Unix systems. One that says no drive and no root is read from the root of the
 * system disk, wherever the player's prompt stands. Everything a player could not do at that prompt is refused here in
 * the same words: a full disk, a file that is only ever read, a disc that is not there.
 *
 * <p>Reading and writing take their time on the server's thread and none of the computer's: a program that moves a
 * great deal does it a file a tick.
 */
public interface IComputerFiles {

    /** What the file at that path holds, or why it could not be read. */
    FileAnswer read(String path);

    /** Puts {@code content} in the file at that path in place of what it held, making the file when there is none. */
    FileAnswer write(String path, String content);

    /** Adds {@code content} at the end of the file at that path, making the file when there is none. */
    FileAnswer append(String path, String content);

    /** Deletes the file at that path. */
    FileAnswer delete(String path);

    /** Moves, or renames, the file or folder at {@code from} to {@code to}. */
    FileAnswer move(String from, String to);

    /** Makes a folder at that path. */
    FileAnswer makeFolder(String path);

    /** Whether there is a file to read at that path. */
    boolean exists(String path);

    /** Whether there is a folder at that path. */
    boolean folderExists(String path);

    /** What is in the folder at that path; nothing when there is no such folder. */
    List<FileEntry> list(String path);

    /**
     * Where this computer's system keeps {@code folder}, with forward slashes on every system, so that a slash and a
     * name after it is a path in it: {@code C:/Users/Public/Documents}, {@code /home/player/Documents}. The folder may
     * not be there yet; {@link #makeFolder} makes it.
     */
    String folder(ComputerFolder folder);
}
