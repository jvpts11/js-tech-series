/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.machine.HttpAnswer;
import dev.jstech.computers.machine.IHttpRequester;
import dev.jstech.computers.portable.PortableBrowser;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.computers.vm.program.IHost;
import dev.jstech.computers.vm.program.IWorldFunction;
import dev.jstech.computers.vm.program.Process;
import dev.jstech.computers.vm.program.ProgramImage;
import dev.jstech.computers.vm.program.UiWidgets;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * One app made by a player running on a portable (computers/docs/design/wireless.md): its program on the device's own
 * processor and in its own memory, what it asks of the device and of its network, and what its screen shows. It runs
 * while the app is on the screen; behind another one it is stopped where it is, but for the moments its background
 * work is let have.
 */
@TextHolder
public final class AppRun implements IHost {

    static final TextKey NOT_FOR_THIS = TextKey.of("jsc.phone_app.not_for_this",
            "This app was not built for this device's processor");
    static final TextKey STOPPED = TextKey.of("jsc.phone_app.stopped", "The app stopped: %s");

    private static final Logger LOGGER = LoggerFactory.getLogger(AppRun.class);
    /* An app works behind another one this seldom, in ticks, and only this long after it was last on the screen. */
    private static final int BEHIND_EVERY = 200;
    private static final long BEHIND_FOR = 24_000L;
    /* The least a device's processor does in a tick, how much of that behind another app, and a turn of it. */
    private static final int LEAST_CREDITS = 32;
    private static final int MEGAHERTZ_A_CREDIT = 8;
    private static final int BEHIND_SHARE = 4;
    private static final int TURN = 256;
    /* How much of a device's memory an app is given, between how little and how much, in megabytes. */
    private static final int MEMORY_SHARE = 8;
    private static final int LEAST_MEMORY = 4;
    private static final int MOST_MEMORY = 32;
    private static final int MEGABYTE = 1 << 20;
    /* How much of its shown work each tick replaces: a twentieth, so a second counts in full. */
    private static final double SHOWN_STEP = 0.05;
    private static final int TICKS_A_DAY = 24_000;

    private final ServerLevel level;
    private final UUID device;
    private final String app;
    private final Map<AppPermission, String> reasons;
    private final PhoneHandset handset;
    private final PhoneNetwork network;
    private final int credits;
    private final int memory;
    /* The answers to what it asked the web, handed over between its turns. */
    private final Deque<Answered> answers = new ArrayDeque<>();
    @Nullable
    private Process process;
    private Text failure = Text.EMPTY;
    private long shownAt;
    private long asked;
    private double work;

    private AppRun(final ServerLevel level, final UUID device, final PortableState state, final OwnApp own) {
        this.level = level;
        this.device = device;
        this.app = own.id();
        this.reasons = own.installed().facts().reasons();
        this.handset = new PhoneHandset(level, device, app);
        this.network = new PhoneNetwork(level, device);
        this.credits = creditsOf(state.model().cores(), state.model().clockMhz());
        this.memory = Math.clamp(state.model().memoryMb() / MEMORY_SHARE, LEAST_MEMORY, MOST_MEMORY);
        this.shownAt = level.getGameTime();
    }

    /** What a processor of {@code cores} at {@code megahertz} does in a tick, as a computer's does. */
    public static int creditsOf(final int cores, final int megahertz) {
        return Math.max(LEAST_CREDITS, cores * megahertz / MEGAHERTZ_A_CREDIT);
    }

    /** Starts {@code own} on the device, or fails saying why, which its screen shows. */
    static AppRun start(final ServerLevel level, final UUID device, final PortableState state, final OwnApp own) {
        final AppRun run = new AppRun(level, device, state, own);
        final Optional<AsmProgram> build = own.installed().buildFor(state.model().isa());
        final ProgramImage image = build.map(ProgramImage::of).orElse(null);
        if (image == null || !image.problems().isEmpty() || image.entryPoint() == null) {
            run.failure = image == null || image.problems().isEmpty() ? NOT_FOR_THIS.text()
                    : image.problems().getFirst().text();
            return run;
        }
        final Process made = new Process(image, (long) run.memory * MEGABYTE, run);
        final Values.Obj script = made.create(image.entryPoint());
        if (script != null) {
            made.begin(script, "OnInit");
        }
        run.process = made;
        return run;
    }

    public String app() {
        return app;
    }

    /** Why it is not running, or empty while it is. */
    public Text failure() {
        return failure;
    }

    /** What it waits for its player to say to, or null for nothing. */
    @Nullable
    public AppPermission asking() {
        return handset.asking();
    }

    /** Why it wants what it waits for, as its maker wrote it; empty when they did not, or it waits for nothing. */
    public String reason() {
        final AppPermission permission = asking();
        return permission == null ? "" : reasons.getOrDefault(permission, "");
    }

    /** Whether it opened the camera and waits for it to be closed. */
    public boolean inCamera() {
        return handset.cameraOpen();
    }

    /** Whether it is over: it closed itself, or was backed out of. */
    public boolean over() {
        return handset.closing() || process != null && failure.isEmpty()
                && process.state() == Process.State.FINISHED && process.exited();
    }

    /** How much of the device's processor it used over the last second, from 0 to 1. */
    public double work() {
        return work;
    }

    /** What it shows, or null before it opened its window. */
    @Nullable
    public Values.Obj window() {
        final List<Values.Obj> open = process == null ? List.of() : process.windows();
        return open.isEmpty() ? null : open.getFirst();
    }

    /** How many times what it shows changed. */
    public long revision() {
        final Values.Obj window = window();
        return window != null && window.get(UiWidgets.REVISION) instanceof Number number ? number.longValue() : 0L;
    }

    /** Its player touched it. */
    void touched(final long widget, final String kind, final List<Object> values) {
        final Values.Obj window = window();
        if (process != null && window != null && window.get(UiWidgets.ID) instanceof Number id) {
            process.deliverUiEvent(id.longValue(), widget, kind, values);
        }
    }

    /** Its player said to what it asked for; the settings keep it already. */
    void answered() {
        handset.answered();
    }

    /** The camera it opened was closed. */
    void cameraClosed() {
        handset.cameraClosed();
    }

    /**
     * A tick of it with the device at {@code at}, its battery holding {@code percent} hundredths, on its screen or
     * not: as many instructions as its processor does, and no more real time than until {@code deadline}.
     */
    void tick(final BlockPos at, final int percent, final boolean shown, final boolean saving, final long deadline) {
        final long now = level.getGameTime();
        // While the camera it opened is on the screen, it goes on waiting for the picture.
        final boolean front = shown || handset.cameraOpen();
        handset.now(at, percent, front);
        if (front) {
            shownAt = now;
        }
        if (process == null || !failure.isEmpty()) {
            work = 0.0;
            return;
        }
        // Counted from when it went behind, which is no turn of its own.
        final long away = now - shownAt;
        final boolean behind = !front && handset.worksBehind() && !saving && away > 0L && away < BEHIND_FOR
                && away % BEHIND_EVERY == 0;
        if (!front && !behind) {
            work = 0.0;
            return;
        }
        for (Answered answer = answers.poll(); answer != null; answer = answers.poll()) {
            process.deliverHttpReply(answer.id(), answer.answer().status(), answer.answer().body(),
                    answer.answer().headers(), answer.answer().error());
        }
        if (process.script() != null && process.readyForTurn("OnTick")) {
            process.begin(process.script(), "OnTick");
        }
        final int budget = front ? credits : credits / BEHIND_SHARE;
        int used = 0;
        while (used < budget && System.nanoTime() < deadline) {
            final int turn = process.step(Math.min(TURN, budget - used));
            used += turn;
            if (turn < TURN) {
                break;
            }
        }
        work += ((double) used / credits - work) * SHOWN_STEP;
        if (process.state() == Process.State.HALTED) {
            failure = STOPPED.with(process.message());
        }
    }

    @Override
    public long tick() {
        return level.getGameTime();
    }

    @Override
    public long dayTime() {
        return level.getDayTime() % TICKS_A_DAY;
    }

    @Override
    public long day() {
        return level.getDayTime() / TICKS_A_DAY;
    }

    @Override
    @Nullable
    public IWorldFunction bind(final MemberId id) {
        final HandsetCalls.IAnswer answer = HandsetCalls.find(id);
        return answer != null ? (call, target, with, line) -> answer.of(handset, with) : network.find(id);
    }

    @Override
    public boolean hasDesktop() {
        return true;
    }

    @Override
    public void fault(final String program, final int line, final RuntimeException cause) {
        LOGGER.error("The app '{}' on the device {} failed inside the runtime at instruction {}", app, device, line,
                cause);
    }

    @Override
    public long sendHttp(final int program, final String method, final String url, final String body,
                         final List<String> headers, final boolean verify) {
        final IHttpRequester web = PortableBrowser.requester(level, device);
        if (web == null) {
            return 0L;
        }
        final long id = ++asked;
        web.requestFor(answer -> answers.add(new Answered(id, answer)), method, url, body, headers, verify);
        return id;
    }

    /* What came back of a request, by its number. */
    private record Answered(long id, HttpAnswer answer) {
    }
}
