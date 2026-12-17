/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.harbor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The images Harborer pulls from the network registry (computers/docs/design/virtual-machines.md), each a program ready
 * to run in a container: its size, how long ago it was made, the port it listens on, the memory it holds and the share
 * of a core it keeps busy, and the lines its log writes.
 *
 * <p>Pure: no Minecraft in it.
 */
public final class HarborImages {

    /** The images on the registry, by name and tag. */
    public static final List<Image> ALL = List.of(
            new Image("webshop", "2.1", 84, 12, 80, 180, 21, 12,
                    List.of("%s listening on :80", "GET /stock  200  3 ms", "GET /order  200  5 ms")),
            new Image("itemindex", "5", 210, 41, 0, 1_200, 314, 3_100,
                    List.of("%s reading the network's storage", "indexed %d items", "index up to date")),
            new Image("beacon", "3.0", 96, 41, 9_090, 240, 10, 40,
                    List.of("%s scraping every 15 s", "%d machines answered", "rules evaluated, 0 firing")),
            new Image("mirror", "1.4", 130, 60, 8_000, 300, 5, 900,
                    List.of("%s serving packages on :8000", "synced the package lists", "sent 3 packages")),
            new Image("helmsman-agent", "1.30", 58, 41, 10_250, 120, 8, 20,
                    List.of("%s joined the cluster", "heartbeat sent", "pods in step")));

    private HarborImages() {
    }

    /** The image {@code ref} names ({@code name:tag}, or the name alone for its only tag), if the registry has it. */
    public static Optional<Image> find(final String ref) {
        final String wanted = ref.toLowerCase(Locale.ROOT);
        for (final Image image : ALL) {
            if (image.ref().equals(wanted) || image.name().equals(wanted)) {
                return Optional.of(image);
            }
        }
        return Optional.empty();
    }

    /**
     * An image on the registry.
     *
     * @param name       its name
     * @param tag        its version
     * @param sizeMb     its size on the disk
     * @param madeDays   how many days ago it was made
     * @param port       the port its program listens on, 0 for none
     * @param useMb      the memory its program holds running
     * @param cpuPermille the share of one core it keeps busy, in thousandths
     * @param netKbps    what it sends and takes on the network, in kilobytes a second
     * @param log        the lines its log writes, in turn; {@code %s} is the container's name, {@code %d} a count
     */
    public record Image(String name, String tag, int sizeMb, int madeDays, int port, int useMb, int cpuPermille,
                        int netKbps, List<String> log) {

        /* How often its log writes a line, in seconds. */
        private static final int LOG_EVERY = 5;

        public Image {
            log = List.copyOf(log);
        }

        /** Its name and tag, as a run names it. */
        public String ref() {
            return name + ":" + tag;
        }

        /**
         * The last {@code most} lines its log has written by {@code seconds} after it started, for a container named
         * {@code container}, {@code count} standing where a line counts something; one line every five seconds.
         */
        public List<String> logLines(final String container, final long seconds, final long count, final int most) {
            final int written = (int) Math.max(1, Math.min(Integer.MAX_VALUE, seconds / LOG_EVERY + 1));
            final int first = Math.max(0, written - most);
            final List<String> out = new ArrayList<>();
            for (int i = first; i < written; i++) {
                // The first line is the program starting; the rest take turns.
                final String line = i == 0 ? log.getFirst() : log.get(1 + (i - 1) % (log.size() - 1));
                out.add(String.format(Locale.ROOT, line.replace("%d", String.valueOf(count)), container));
            }
            return out;
        }
    }
}
