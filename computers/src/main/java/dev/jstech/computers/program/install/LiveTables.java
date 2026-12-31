/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.PartitionNames;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.disk.PartitionScheme;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * How the disks of a machine being installed by hand are partitioned: as they were found, until the session writes a
 * table of its own on one, and by that table from then on.
 *
 * <p>What was found is the machine's and is read again for every line typed, so it is never saved with the session.
 */
final class LiveTables {

    /**
     * The partitions the session wrote onto each disk, by the disk's name; none for one whose table went when a
     * filesystem was made over all of it.
     */
    private final Map<String, List<LiveDisks.Partition>> written = new LinkedHashMap<>();

    /**
     * The disks the session gave a GPT label, by name, partitions or none: a label written before any partition is a
     * table the disk keeps, and one the editor finds again when it is opened on it.
     */
    private final Set<String> labelled = new LinkedHashSet<>();

    /** The disks something was on already, by name. */
    private final Map<String, DiskReport.Disk> found = new LinkedHashMap<>();

    /** What a table's line is saved under, before the disk's name. */
    private static final String TABLE = "table:";

    /** Reads what is on the machine's disks, as they are now. */
    void see(final List<LiveInstallState.Device> devices) {
        this.found.clear();
        for (final LiveInstallState.Device device : devices) {
            if (device.held() != null) {
                this.found.put(device.name(), device.held());
            }
        }
    }

    /** The partitions of that disk: those the session wrote, or those found on it while it has written none. */
    List<LiveDisks.Partition> of(final String disk) {
        final List<LiveDisks.Partition> own = this.written.get(disk);
        if (own != null) {
            return own;
        }
        final DiskReport.Disk held = this.found.get(disk);
        if (held == null) {
            return List.of();
        }
        final List<LiveDisks.Partition> parts = new ArrayList<>();
        for (final DiskReport.Part part : held.parts()) {
            parts.add(new LiveDisks.Partition(part.number(), (int) Math.min(Integer.MAX_VALUE, part.sizeMb()),
                    part.role() == PartitionRole.EFI, held.scheme() == PartitionScheme.GPT
                            ? PartitionNames.gpt(part) : PartitionNames.dos(part).substring(3),
                    PartitionNames.lsblk(part), part.label(), part.startMb()));
        }
        return parts;
    }

    /** The disks with partitions to name, the session's own first. */
    Set<String> disks() {
        final Set<String> all = new LinkedHashSet<>(this.written.keySet());
        all.addAll(this.found.keySet());
        return all;
    }

    /** Whether the session wrote a table on that disk, with partitions or still without. */
    boolean writtenOn(final String disk) {
        return this.labelled.contains(disk) || !this.written.getOrDefault(disk, List.of()).isEmpty();
    }

    /** The label of the table on that disk, {@code gpt} or {@code dos}, and empty when it has none. */
    String label(final String disk) {
        if (this.labelled.contains(disk)) {
            return "gpt";
        }
        final List<LiveDisks.Partition> own = this.written.get(disk);
        if (own != null) {
            return own.isEmpty() ? "" : "dos";
        }
        final DiskReport.Disk held = this.found.get(disk);
        return held == null ? "" : held.scheme() == PartitionScheme.GPT ? "gpt" : "dos";
    }

    /** Writes the table onto the disk, and the label with it when {@code gpt}, though it holds no partition yet. */
    void write(final String disk, final List<LiveDisks.Partition> table, final boolean gpt) {
        this.written.put(disk, List.copyOf(table));
        if (gpt) {
            this.labelled.add(disk);
        } else {
            this.labelled.remove(disk);
        }
    }

    /** The partition of that name, or null when nothing on this machine is called it. */
    @Nullable
    LiveDisks.Partition named(final String name) {
        for (final String disk : this.disks()) {
            for (final LiveDisks.Partition part : this.of(disk)) {
                if (part.on(disk).equals(name)) {
                    return part;
                }
            }
        }
        return null;
    }

    void save(final LiveSaved out) {
        out.put("labelled", String.join(" ", this.labelled));
        for (final Map.Entry<String, List<LiveDisks.Partition>> disk : this.written.entrySet()) {
            final List<String> parts = new ArrayList<>();
            for (final LiveDisks.Partition part : disk.getValue()) {
                parts.add(String.join(":", Integer.toString(part.number()), Integer.toString(part.sizeMb()),
                        part.esp() ? "1" : "0", clean(part.kind()), clean(part.fs()), clean(part.label()),
                        Long.toString(part.startMb())));
            }
            out.put(TABLE + disk.getKey(), String.join(",", parts));
        }
    }

    void load(final LiveSaved saved) {
        for (final String disk : saved.value("labelled", "").split(" ")) {
            if (!disk.isEmpty()) {
                this.labelled.add(disk);
            }
        }
        for (final Map.Entry<String, String> line : saved.all().entrySet()) {
            if (line.getKey().startsWith(TABLE)) {
                this.written.put(line.getKey().substring(TABLE.length()), partitions(line.getValue()));
            }
        }
    }

    /**
     * A partition table read back from the one line it was written as; a session saved before a partition remembered
     * what was on it wrote its first three fields alone, and one from before it remembered where it starts, six.
     */
    private static List<LiveDisks.Partition> partitions(final String written) {
        final List<LiveDisks.Partition> table = new ArrayList<>();
        for (final String one : written.split(",")) {
            final String[] field = one.split(":", -1);
            if (field.length != 3 && field.length != 6 && field.length != 7) {
                continue;
            }
            try {
                final int number = Integer.parseInt(field[0]);
                final int sizeMb = Integer.parseInt(field[1]);
                final boolean esp = field[2].equals("1");
                table.add(field.length == 3 ? new LiveDisks.Partition(number, sizeMb, esp)
                        : new LiveDisks.Partition(number, sizeMb, esp, field[3], field[4], field[5],
                                field.length == 6 ? LiveDisks.Partition.AFTER_THE_LAST : Long.parseLong(field[6])));
            } catch (final NumberFormatException wrong) {
                return List.copyOf(table);
            }
        }
        return List.copyOf(table);
    }

    /* The marks between fields and between partitions belong to the line, so a name never carries one. */
    private static String clean(final String text) {
        return text.replace(':', ' ').replace(',', ' ').replace('\n', ' ');
    }
}
