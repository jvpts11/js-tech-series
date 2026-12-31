/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.language.IProgrammingLanguage.Complaint;
import dev.jstech.computers.api.language.IProgrammingLanguage.CompileReport;
import dev.jstech.computers.api.language.IProgrammingLanguage.CompileResult;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.studio.StudioBuildPayload;
import dev.jstech.computers.operation.payload.studio.StudioBuildTimePayload;
import dev.jstech.computers.sigma.BuildTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * One compile of the studio, for as long as it takes on the computer the studio runs on. The sources are compiled off
 * the game's own thread, so a big program never holds the picture still, and what came of them is handed over only once
 * the computer has had the time its processors need, which the computer says ({@link StudioBuildTimePayload}); until
 * then each source is named as the compiler reaches it.
 *
 * <p>Moved along by itself and not by the window being drawn: a studio put away keeps building, as a real one does.
 */
public final class VirtualStudioCompile {

    private final IHostAddress host;
    private final int number;
    private final List<String> files;
    private final CompletableFuture<CompileReport> said;
    private final Consumer<String> reaches;
    private final Consumer<CompileReport> done;
    /* How long it takes on the computer, or {@link #NOT_SAID} until the computer has said. */
    private int ticks = NOT_SAID;
    private long startedAt;
    private int reached;
    private int waited;

    private static final int NOT_SAID = -1;
    /* How often it is moved along, in milliseconds: a couple of ticks, since nothing it shows changes faster. */
    private static final long STEP_MS = 100L;
    /* How many steps the computer is waited for before the build goes by the quickest there is. */
    private static final int MOST_WAITED = 50;

    /* The compiles going on, by their numbers, for the computer's answers to find theirs. */
    private static final Map<Integer, VirtualStudioCompile> GOING = new HashMap<>();
    private static int last;

    private VirtualStudioCompile(final IHostAddress host, final List<String> files,
                                 final Supplier<CompileReport> compile, final Consumer<String> reaches,
                                 final Consumer<CompileReport> done) {
        this.host = host;
        this.number = ++last;
        this.files = List.copyOf(files);
        this.reaches = reaches;
        this.done = done;
        final String first = files.isEmpty() ? "" : files.getFirst();
        this.said = CompletableFuture.supplyAsync(compile, Util.backgroundExecutor())
                .exceptionally(broken -> broke(first, broken));
    }

    /**
     * Starts compiling {@code files} on the computer at {@code host}.
     *
     * @param chars   the characters of source in all of them
     * @param release whether it is a Release build
     * @param compile compiles them, on another thread
     * @param reaches told each file as the compiler reaches it
     * @param done    handed what the compiler said, once the time is up; never, for one stopped before
     */
    static VirtualStudioCompile start(final IHostAddress host, final List<String> files, final int chars,
                                      final boolean release, final Supplier<CompileReport> compile,
                                      final Consumer<String> reaches, final Consumer<CompileReport> done) {
        final VirtualStudioCompile made = new VirtualStudioCompile(host, files, compile, reaches, done);
        GOING.put(made.number, made);
        PacketDistributor.sendToServer(new StudioBuildPayload(host, made.number, chars, release, true));
        made.later();
        return made;
    }

    /** What a computer said of how long one of the builds takes on it. */
    public static void timed(final StudioBuildTimePayload payload) {
        final VirtualStudioCompile compile = GOING.get(payload.build());
        if (compile != null) {
            compile.begin(payload.ticks());
        }
    }

    /** Lets go of it: nothing it was to say is said, and the computer's compiler ends. */
    void stop() {
        if (GOING.remove(this.number) != null && Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new StudioBuildPayload(this.host, this.number, 0, false, false));
        }
    }

    /** How much of its time has gone by, from none to all of it; none before the computer has said how long it takes. */
    float share() {
        return this.ticks == NOT_SAID ? 0 : Math.min(1, (now() - this.startedAt) / (float) Math.max(1, this.ticks));
    }

    /** The seconds it has been at it. */
    float seconds() {
        return this.ticks == NOT_SAID ? 0 : (now() - this.startedAt) / (float) BuildTime.TICKS_PER_SECOND;
    }

    private void begin(final int takes) {
        this.ticks = takes;
        this.startedAt = now();
    }

    private void later() {
        CompletableFuture.delayedExecutor(STEP_MS, TimeUnit.MILLISECONDS, Minecraft.getInstance())
                .execute(this::step);
    }

    /* Moves it along to now: the sources reached since, and what the compiler said once its time is up. */
    private void step() {
        if (!GOING.containsKey(this.number)) {
            return;
        }
        if (Minecraft.getInstance().level == null) {
            // The world was left with the build going: there is no computer left for it to be on.
            GOING.remove(this.number);
            return;
        }
        if (this.ticks == NOT_SAID && ++this.waited > MOST_WAITED) {
            this.begin(BuildTime.TICKS_PER_SECOND);
        }
        if (this.ticks == NOT_SAID) {
            this.later();
            return;
        }
        final long into = now() - this.startedAt;
        final int upTo = BuildTime.reached(this.files.size(), into, this.ticks);
        while (this.reached < upTo) {
            this.reaches.accept(this.files.get(this.reached++));
        }
        if (into < this.ticks || !this.said.isDone()) {
            this.later();
            return;
        }
        GOING.remove(this.number);
        this.done.accept(this.said.join());
    }

    private static long now() {
        final ClientLevel level = Minecraft.getInstance().level;
        return level == null ? 0L : level.getGameTime();
    }

    /* A compiler another mod brought, broken on these sources, fails the build rather than the player's game. */
    private static CompileReport broke(final String file, final Throwable broken) {
        JsComputers.LOGGER.error("A compiler broke on the build of {}", file, broken);
        return new CompileReport(CompileResult.failed(List.of(new Complaint(file, 1, 1, "",
                EditorTexts.COMPILER_BROKE.text()))), List.of(), false);
    }
}
