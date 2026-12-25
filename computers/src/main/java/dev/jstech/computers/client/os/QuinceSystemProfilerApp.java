/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestSettingsPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Quince System Profiler (computers/docs/design/quince.md): the computer, its processor and speed, whether the
 * processor has AltiVec, and its memory. A PowerPC G4 or G5 has AltiVec, and the media programs (qTunes, the picture
 * and film editors) do their sums on it four at a time, so they ask a quarter of the processor and qTunes imports four
 * times as fast.
 */
@TextHolder
public final class QuinceSystemProfilerApp implements IDesktopApp {

    private final IHostAddress host;
    private final QuinceLook look;
    @Nullable
    private SettingsSnapshotPayload data;
    private long askedAt = Long.MIN_VALUE / 2;

    private static final TextKey COMPUTER = TextKey.of("jsc.quince.profiler.computer", "Computer:");
    private static final TextKey PROCESSOR = TextKey.of("jsc.quince.profiler.processor", "Processor:");
    private static final TextKey SPEED = TextKey.of("jsc.quince.profiler.speed", "Speed:");
    private static final TextKey ALTIVEC = TextKey.of("jsc.quince.profiler.altivec", "AltiVec:");
    private static final TextKey MEMORY = TextKey.of("jsc.quince.profiler.memory", "Memory:");
    private static final TextKey YES = TextKey.of("jsc.quince.profiler.yes", "Yes");
    private static final TextKey NO = TextKey.of("jsc.quince.profiler.no", "No");
    private static final TextKey WITH = TextKey.of("jsc.quince.profiler.with",
            "Media programs run their sums on it, four at a time.");
    private static final TextKey WITHOUT = TextKey.of("jsc.quince.profiler.without",
            "Media programs run their sums one at a time.");
    private static final long ASK_EVERY = 40L;
    private static final int LABEL_RIGHT = 70;

    /** The open profilers, which take the machine's answers. */
    private static final List<QuinceSystemProfilerApp> OPEN = new ArrayList<>();
    /** Whether each machine's processor has AltiVec, as its last answer said; qTunes reads it as it imports. */
    private static final Map<IHostAddress, Boolean> ALTIVEC_OF = HostMemory.ofAll();

    QuinceSystemProfilerApp(final IHostAddress host, final ResourceLocation desktopId) {
        this.host = host;
        // The machine's own era picks the look, as the About window's does: Quince OS X on older hardware is Pulp.
        final QuinceLook face = QuinceLook.ofMachine(desktopId, host);
        this.look = face == null ? QuinceLook.PULP : face;
        OPEN.add(this);
    }

    /** Takes a machine's answer about itself: each open profiler of that machine shows it, and AltiVec is noted. */
    public static void accept(final SettingsSnapshotPayload payload) {
        ALTIVEC_OF.put(payload.hostPos(), payload.altivec());
        for (final QuinceSystemProfilerApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.data = payload;
            }
        }
    }

    /** Whether the machine's processor has AltiVec, as far as this client has heard; false before it has heard. */
    static boolean altivec(final IHostAddress host) {
        return ALTIVEC_OF.getOrDefault(host, false);
    }

    @Override
    public String title() {
        return QuinceAboutApp.programName("system_profiler");
    }

    @Override
    public int defaultWidth() {
        return 240;
    }

    @Override
    public int defaultHeight() {
        return 110;
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        ask();
        final QuinceLook.Colours c = look.colours();
        g.fill(x, y, x + width, y + height, c.face());
        final SettingsSnapshotPayload d = data;
        if (d == null) {
            return;
        }
        // A machine never named says so, as the Settings window does, rather than leaving the row blank.
        final String name = d.computerName().isEmpty() ? GameText.resolve(SettingsTexts.UNNAMED) : d.computerName();
        final String[][] rows = {
            {GameText.resolve(COMPUTER), name},
            {GameText.resolve(PROCESSOR), GameText.resolve(d.cpuLabel())},
            {GameText.resolve(SPEED), d.cpuMhz() + " MHz"},
            {GameText.resolve(ALTIVEC), GameText.resolve(d.altivec() ? YES : NO)},
            {GameText.resolve(MEMORY), d.ramMb() + " MB"}};
        int ty = y + 8;
        for (int i = 0; i < rows.length; i++) {
            Draw.text(g, font, rows[i][0], x + LABEL_RIGHT - font.width(rows[i][0]), ty, c.ink());
            final int vx = x + LABEL_RIGHT + 6;
            final String value = Texts.clip(font, rows[i][1], width - LABEL_RIGHT - 14);
            if (i == 3 && d.altivec()) {
                g.fill(vx - 2, ty - 1, vx + font.width(value) + 2, ty + 9, c.select());
                Draw.text(g, font, value, vx, ty, c.selectInk());
            } else {
                Draw.text(g, font, value, vx, ty, c.ink());
            }
            ty += 12;
        }
        Draw.text(g, font, Texts.clip(font, GameText.resolve(d.altivec() ? WITH : WITHOUT), width - 12), x + 6,
                ty + 6, c.ink());
    }

    private void ask() {
        final Minecraft minecraft = Minecraft.getInstance();
        final long now = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        if (now - askedAt >= ASK_EVERY) {
            askedAt = now;
            PacketDistributor.sendToServer(new RequestSettingsPayload(host));
        }
    }
}
