/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.helm;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Where a Helmsman cluster runs its pods (computers/docs/design/virtual-machines.md): each deployment asks so many
 * copies of its image, spread over the nodes in turn; a pod whose node stops answering moves to the next node that
 * answers, and goes back home when its node is ready again. With no node answering a pod waits.
 *
 * <p>Pure: the same deployments over the same nodes always give the same pods, so every face shows the same cluster.
 */
public final class HelmPlan {

    /** The most copies a deployment asks. */
    public static final int MOST_REPLICAS = 20;

    /* The field mark of a settings line, and the letters of a pod's name. */
    private static final char FIELD = '\u001F';
    private static final String LETTERS = "bcdfghjklmnpqrstvwxz2456789";

    private HelmPlan() {
    }

    /** The pods {@code deployments} ask, placed over {@code nodes} in their order, {@code ready} those that answer. */
    public static List<Pod> place(final List<Deployment> deployments, final List<String> nodes,
                                  final Set<String> ready) {
        final List<Pod> pods = new ArrayList<>();
        for (int d = 0; d < deployments.size(); d++) {
            final Deployment deployment = deployments.get(d);
            for (int i = 0; i < deployment.replicas(); i++) {
                final String name = podName(deployment.name(), i);
                if (nodes.isEmpty()) {
                    pods.add(new Pod(name, deployment.name(), deployment.image(), "", "", false));
                    continue;
                }
                final int homeAt = (d + i) % nodes.size();
                final String home = nodes.get(homeAt);
                if (ready.contains(home)) {
                    pods.add(new Pod(name, deployment.name(), deployment.image(), home, "", true));
                    continue;
                }
                String moved = "";
                for (int k = 1; k < nodes.size() && moved.isEmpty(); k++) {
                    final String next = nodes.get((homeAt + k) % nodes.size());
                    if (ready.contains(next)) {
                        moved = next;
                    }
                }
                pods.add(new Pod(name, deployment.name(), deployment.image(), moved, home, !moved.isEmpty()));
            }
        }
        return pods;
    }

    /** The name of copy {@code index} of {@code deployment}: its name, a mark of the deployment and one of the copy. */
    public static String podName(final String deployment, final int index) {
        return deployment + "-" + letters(deployment.hashCode(), 5) + "-" + letters((deployment + index).hashCode(), 5);
    }

    private static String letters(final int seed, final int count) {
        final StringBuilder out = new StringBuilder();
        int value = seed & Integer.MAX_VALUE;
        for (int i = 0; i < count; i++) {
            out.append(LETTERS.charAt(value % LETTERS.length()));
            value = value / LETTERS.length() + (i + 1) * 7_919;
        }
        return out.toString();
    }

    /**
     * A deployment: its name, the image its pods run, how many copies it asks, and the tick it was made at.
     *
     * @param name      its name
     * @param image     the image, {@code name:tag}
     * @param replicas  the copies it asks
     * @param createdAt the game tick it was made
     */
    public record Deployment(String name, String image, int replicas, long createdAt) {

        public Deployment {
            replicas = Math.max(0, Math.min(MOST_REPLICAS, replicas));
        }

        /** The same, asking {@code count} copies. */
        public Deployment scaled(final int count) {
            return new Deployment(name, image, count, createdAt);
        }

        /** Its line in the machine's settings. */
        public String serialised() {
            return name + FIELD + image + FIELD + replicas + FIELD + createdAt;
        }

        /** The deployment a settings line holds, or nothing. */
        public static Optional<Deployment> parse(final String line) {
            final String[] parts = line.split(String.valueOf(FIELD), -1);
            if (parts.length != 4) {
                return Optional.empty();
            }
            try {
                return Optional.of(new Deployment(parts[0], parts[1].toLowerCase(Locale.ROOT),
                        Integer.parseInt(parts[2]), Long.parseLong(parts[3])));
            } catch (final NumberFormatException e) {
                return Optional.empty();
            }
        }
    }

    /**
     * A pod: its name, its deployment and image, the node it runs on (empty while it waits), the node it moved from
     * (empty at home), and whether it runs.
     */
    public record Pod(String name, String deployment, String image, String node, String movedFrom, boolean ready) {
    }
}
