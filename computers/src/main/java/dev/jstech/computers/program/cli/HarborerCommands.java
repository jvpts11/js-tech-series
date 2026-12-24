/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.harbor.HarborImages;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;

/**
 * Harborer's command on Linux (computers/docs/design/virtual-machines.md): {@code harborer run} pulls an image from
 * the network registry and starts a container of it, held to {@code -m} and publishing {@code -p}; {@code ps},
 * {@code stats}, {@code images} and {@code logs} show them; {@code stop}, {@code start} and {@code rm} change them.
 */
@TextHolder
final class HarborerCommands {

    /** The program the command comes with, by its id's path. */
    static final String PROGRAM = "harborer";

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.harborer.summary",
            "run programs in containers that share this system");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.harborer.about",
            "harborer run [-d] [-m 512m|1g] [-p 8080:80] [--name NAME] IMAGE starts a container; ps [-a], stats"
                    + " --no-stream, images and logs NAME show them; stop, start and rm NAME change them. A container"
                    + " holds its program's memory up to its limit and shares this system: no machine of its own to"
                    + " pay for.");
    private static final TextKey USAGE = TextKey.of("jsc.cli.harborer.usage",
            "Usage: harborer run|ps|stats|images|logs|stop|start|rm [options]");
    private static final TextKey PULLING = TextKey.of("jsc.cli.harborer.pulling",
            "Pulling %s from the network registry... done");
    private static final TextKey NO_CONTAINERS = TextKey.of("jsc.cli.harborer.no_containers", "No containers.");
    private static final TextKey SHARED = TextKey.of("jsc.cli.harborer.shared",
            "# containers share this system: no machine of their own to pay for");
    private static final TextKey NO_SUCH = TextKey.of("jsc.cli.harborer.no_such", "Error: No such container: %s");
    private static final TextKey NEEDS_NAME = TextKey.of("jsc.cli.harborer.needs_name",
            "\"harborer %s\" requires a container name.");
    private static final TextKey NEEDS_IMAGE = TextKey.of("jsc.cli.harborer.needs_image",
            "\"harborer run\" requires an image: harborer run webshop:2.1");
    private static final int LOG_LINES = 10;
    /* The verbs that change one container, by the word a player types. */
    private static final Map<String, ICliVirtual.HarborVerb> CHANGES = Map.of(
            "stop", ICliVirtual.HarborVerb.STOP, "start", ICliVirtual.HarborVerb.START,
            "rm", ICliVirtual.HarborVerb.REMOVE);
    /* The verbs that show, each its printing. */
    private static final Map<String, BiConsumer<CliContext, List<String>>> SHOWS = Map.of(
            "ps", HarborerCommands::ps, "stats", HarborerCommands::stats, "images", HarborerCommands::images,
            "logs", HarborerCommands::logs, "run", HarborerCommands::run);

    private HarborerCommands() {
    }

    /** The commands. */
    static List<ICliCommand> all() {
        return List.of(new Harborer());
    }

    /** How long ago {@code since} was, in ticks to {@code now}, as Harborer writes an age: "8 seconds", "2 days". */
    static String age(final long since, final long now) {
        final long seconds = Math.max(0L, (now - since) / 20L);
        if (seconds < 60L) {
            return seconds + (seconds == 1L ? " second" : " seconds");
        }
        if (seconds < 3_600L) {
            return seconds / 60L + (seconds / 60L == 1L ? " minute" : " minutes");
        }
        if (seconds < 86_400L) {
            return seconds / 3_600L + (seconds / 3_600L == 1L ? " hour" : " hours");
        }
        return seconds / 86_400L + (seconds / 86_400L == 1L ? " day" : " days");
    }

    /** A memory size typed as Harborer takes one ({@code 512m}, {@code 1g}, {@code 256}), in megabytes; 0 for none. */
    static int megabytes(final String typed) {
        final String t = typed.toLowerCase(Locale.ROOT).strip();
        try {
            if (t.endsWith("g")) {
                return Math.multiplyExact(Integer.parseInt(t.substring(0, t.length() - 1)), 1024);
            }
            if (t.endsWith("m")) {
                return Integer.parseInt(t.substring(0, t.length() - 1));
            }
            return Integer.parseInt(t);
        } catch (final NumberFormatException | ArithmeticException e) {
            // Words, or more gigabytes than a size holds, are no size: never a small one wrapped round.
            return 0;
        }
    }

    private static void run(final CliContext ctx, final List<String> args) {
        String name = "";
        String ports = "";
        int mb = 0;
        String image = "";
        for (int i = 1; i < args.size(); i++) {
            final String a = args.get(i);
            if ((a.equals("-m") || a.equals("--memory")) && i + 1 < args.size()) {
                mb = megabytes(args.get(++i));
            } else if ((a.equals("-p") || a.equals("--publish")) && i + 1 < args.size()) {
                ports = args.get(++i);
            } else if (a.equals("--name") && i + 1 < args.size()) {
                name = args.get(++i);
            } else if (!a.startsWith("-")) {
                image = a;
            }
        }
        if (image.isEmpty()) {
            ctx.out().error(NEEDS_IMAGE);
            return;
        }
        final String ref = HarborImages.find(image).map(HarborImages.Image::ref).orElse(image);
        boolean pulled = false;
        for (final Container container : ctx.computer().containers()) {
            pulled |= container.image().equals(ref);
        }
        if (!pulled && HarborImages.find(image).isPresent()) {
            ctx.out().line(GameText.resolve(PULLING.with(ref)));
        }
        say(ctx, ctx.computer().harbor(ICliVirtual.HarborVerb.RUN, name, image, mb, ports));
    }

    private static void ps(final CliContext ctx, final List<String> args) {
        final boolean all = args.contains("-a") || args.contains("--all");
        final List<Container> containers = ctx.computer().containers();
        ctx.out().line(String.format(Locale.ROOT, "%-11s %-17s %-17s %-13s %s", "CONTAINER", "IMAGE", "STATUS",
                "PORTS", "NAME"));
        final long now = ctx.computer().gameTime();
        for (final Container c : containers) {
            if (!all && !c.running()) {
                continue;
            }
            final String status = c.running() ? "Up " + age(c.since(), now) : "Exited (" + c.exitCode() + ")";
            final String ports = c.ports().isEmpty() ? "" : c.ports().replace(":", "->");
            final String row = String.format(Locale.ROOT, "%-11s %-17s %-17s %-13s %s", c.id(), c.image(), status,
                    ports, c.name());
            if (c.running()) {
                ctx.out().line(row);
            } else {
                ctx.out().dim(row);
            }
        }
    }

    private static void stats(final CliContext ctx, final List<String> args) {
        ctx.out().line(String.format(Locale.ROOT, "%-10s %-8s %-20s %s", "NAME", "CPU", "MEMORY", "NET"));
        final long now = ctx.computer().gameTime();
        for (final Container c : ctx.computer().containers()) {
            if (!c.running()) {
                continue;
            }
            final HarborImages.Image image = HarborImages.find(c.image()).orElse(null);
            final int permille = image == null ? 5 : image.cpuPermille();
            // The share moves a little from second to second, as a program's does.
            final int tenths = Math.max(1, permille + (int) ((now / 20L + c.name().hashCode()) % 7L) - 3);
            final String cpu = tenths / 10 + "." + tenths % 10 + " %";
            final String memory = size(Harbor.heldMb(c)) + " / " + size(c.memoryMb());
            final int net = image == null ? 1 : image.netKbps();
            final String row = String.format(Locale.ROOT, "%-10s %-8s %-20s %s", c.name(), cpu, memory,
                    net >= 1_000 ? net / 1_000 + "." + net % 1_000 / 100 + " MB/s" : net + " kB/s");
            if (permille >= 250) {
                ctx.out().warn(row);
            } else {
                ctx.out().line(row);
            }
        }
    }

    private static void images(final CliContext ctx, final List<String> args) {
        final Set<String> pulled = new LinkedHashSet<>();
        for (final Container c : ctx.computer().containers()) {
            pulled.add(c.image());
        }
        ctx.out().line(String.format(Locale.ROOT, "%-18s %-8s %s", "IMAGE", "SIZE", "MADE"));
        for (final String ref : pulled) {
            HarborImages.find(ref).ifPresent(image -> ctx.out().line(String.format(Locale.ROOT, "%-18s %-8s %s",
                    image.ref(), image.sizeMb() + " MB", image.madeDays() + " days ago")));
        }
        ctx.out().dim(SHARED);
    }

    private static void logs(final CliContext ctx, final List<String> args) {
        final String name = args.size() > 1 ? args.getLast() : "";
        if (name.isEmpty() || name.startsWith("-")) {
            ctx.out().error(GameText.resolve(NEEDS_NAME.with("logs")));
            return;
        }
        final Container c = Harbor.find(ctx.computer().containers(), name);
        if (c == null) {
            ctx.out().error(GameText.resolve(NO_SUCH.with(name)));
            return;
        }
        final HarborImages.Image image = HarborImages.find(c.image()).orElse(null);
        if (image == null) {
            return;
        }
        final long seconds = c.running() ? (ctx.computer().gameTime() - c.since()) / 20L : 0L;
        for (final String line : image.logLines(c.name(), seconds, ctx.computer().network().indexedTypes(),
                LOG_LINES)) {
            ctx.out().line(line);
        }
    }

    private static void say(final CliContext ctx, final ICliComputer.OpResult result) {
        if (result.ok()) {
            ctx.out().line(result.message());
        } else {
            ctx.out().error(result.message());
        }
    }

    private static String size(final int mb) {
        return mb >= 1_024 ? (mb % 1_024 == 0 ? mb / 1_024 + " GB" : mb / 1_024 + "." + mb % 1_024 * 10 / 1_024 + " GB")
                : mb + " MB";
    }

    /** harborer: the engine's one command, its first word the verb. */
    static final class Harborer implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        /* On Linux only, and only where the engine is installed; the id is made past the platform's check. */
        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer)
                    && computer.hasProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, PROGRAM));
        }

        @Override public String name() {
            return "harborer";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public Offered next(final WordAt at) {
            return at.following("run [-d] [-m <size>] [-p <ports>] [--name <name>] <image> | ps [-a] | stats"
                    + " [--no-stream] | images | logs <container> | stop <container> | start <container>"
                    + " | rm <container>", Map.of("image", there -> Offered.words(HarborImages.ALL.stream()
                            .map(HarborImages.Image::ref).toList()), "container", there -> Offered.words(there
                            .computer().containers().stream().map(Container::name).toList())));
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = new ArrayList<>(ctx.args());
            if (args.isEmpty()) {
                ctx.out().line(USAGE);
                return;
            }
            final String verb = args.getFirst();
            final BiConsumer<CliContext, List<String>> show = SHOWS.get(verb);
            if (show != null) {
                show.accept(ctx, args);
                return;
            }
            final ICliVirtual.HarborVerb change = CHANGES.get(verb);
            if (change == null) {
                ctx.out().line(USAGE);
                return;
            }
            if (args.size() < 2) {
                ctx.out().error(GameText.resolve(NEEDS_NAME.with(verb)));
                return;
            }
            if (ctx.computer().containers().isEmpty()) {
                ctx.out().error(NO_CONTAINERS);
                return;
            }
            say(ctx, ctx.computer().harbor(change, args.get(1), "", 0, ""));
        }
    }
}
