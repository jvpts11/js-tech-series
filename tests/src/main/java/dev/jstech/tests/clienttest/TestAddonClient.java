/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest;

import dev.jstech.computers.api.client.AutopilotAnswerers;
import dev.jstech.computers.api.client.BootSplashes;
import dev.jstech.computers.api.client.DesktopLooks;
import dev.jstech.computers.api.client.IAutopilotAnswerer;
import dev.jstech.computers.api.client.IPhoneScreen;
import dev.jstech.computers.api.client.ITerminal;
import dev.jstech.computers.api.client.ITrayProgram;
import dev.jstech.computers.api.client.PhoneApp;
import dev.jstech.computers.api.client.PhoneApps;
import dev.jstech.computers.api.client.TerminalProgram;
import dev.jstech.computers.api.client.TerminalPrograms;
import dev.jstech.computers.api.client.TrayPrograms;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestAddon;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

/**
 * What the add-on made on J's Computers' public API ({@link TestAddon}) draws on a player's game, registered as
 * another mod registers it: a program that takes the whole terminal, an icon in the tray, a wallpaper, a system's boot
 * picture, a phone app's screen, and what answers Autopilot. The tray and the answers stay out of the other tests'
 * desktops until a test turns them on.
 */
public final class TestAddonClient {

    public static final ResourceLocation WALLPAPER = id("lab_wallpaper");
    public static final ResourceLocation SPLASH = id("lab_splash");
    /** Whether the add-on's icon stands in the tray. */
    public static final AtomicBoolean TRAY = new AtomicBoolean();
    /** Whether the add-on answers what Autopilot has no command for. */
    public static final AtomicBoolean ANSWERS = new AtomicBoolean();
    /** What the terminal program was opened with, and how many keys it took; null while it has no terminal. */
    public static final AtomicReference<String> TERMINAL = new AtomicReference<>();
    /** The line the player typed that opened it. */
    public static final AtomicReference<String> TYPED = new AtomicReference<>("");
    public static final AtomicInteger KEYS = new AtomicInteger();
    /** The last question Autopilot handed over. */
    public static final AtomicReference<String> ASKED = new AtomicReference<>("");
    /** How many times the phone app's button was pressed. */
    public static final AtomicInteger PRESSED = new AtomicInteger();
    public static final AtomicInteger SPLASHES = new AtomicInteger();

    private static final int TEAL = 0xFF2E7D6B;
    private static final int NIGHT = 0xFF101820;

    private TestAddonClient() {
    }

    /** Registers it all, from the test mod's client entry point. */
    public static void register() {
        TerminalPrograms.register(TestAddon.PROBE, ProbeTerminal::new);
        TrayPrograms.register(new ProbeTray());
        DesktopLooks.wallpaper(WALLPAPER);
        BootSplashes.register(SPLASH, NIGHT, (graphics, font, moment) -> {
            SPLASHES.incrementAndGet();
            graphics.fill(moment.x(), moment.y(), moment.x() + moment.width(), moment.y() + moment.height(), NIGHT);
            final int middle = moment.x() + moment.width() / 2;
            final int bar = moment.width() / 3 * moment.ticks() / Math.max(1, moment.total());
            graphics.drawCenteredString(font, moment.system(), middle, moment.y() + moment.height() / 2 - 12,
                    0xFFFFFFFF);
            graphics.fill(middle - moment.width() / 6, moment.y() + moment.height() / 2 + 4,
                    middle - moment.width() / 6 + bar, moment.y() + moment.height() / 2 + 8, TEAL);
        });
        PhoneApps.register(TestAddon.PHONE_APP, PocketApp::new);
        AutopilotAnswerers.register(new Answers());
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsTests.MODID, path);
    }

    /** The probe's terminal: a framed page with what it was opened with, and how many keys it took; Q leaves it. */
    private static final class ProbeTerminal extends TerminalProgram {

        @Override
        public void opened(final ITerminal terminal) {
            KEYS.set(0);
            TERMINAL.set(terminal.argument());
            TYPED.set(terminal.typedLine());
        }

        @Override
        public TextScreen draw(final ITerminal terminal, final int columns, final int rows) {
            final int ink = TextScreen.cga(TextScreen.WHITE);
            final int ground = TextScreen.cga(TextScreen.BLUE);
            return new TextScreen(columns, rows, ink, ground)
                    .box(0, 0, columns, rows, TextScreen.cga(TextScreen.LIGHT_CYAN), ground, true)
                    .put(2, 0, " Lab Probe ", TextScreen.cga(TextScreen.YELLOW), ground)
                    .put(2, 2, "opened with " + terminal.argument(), ink)
                    .put(2, 3, "keys " + KEYS.get(), ink)
                    .put(2, rows - 1, " Q quits ", TextScreen.cga(TextScreen.LIGHT_GREEN), ground);
        }

        @Override
        public boolean keyPressed(final ITerminal terminal, final int key, final int modifiers) {
            KEYS.incrementAndGet();
            if (key == GLFW.GLFW_KEY_Q) {
                terminal.close(List.of(new CliLine("the probe took " + KEYS.get() + " keys", CliStyle.PLAIN)));
            }
            return key != GLFW.GLFW_KEY_ESCAPE;
        }

        @Override
        public void closed() {
            TERMINAL.set(null);
        }
    }

    /** The probe's icon in the tray: a teal square with a light in it. */
    private static final class ProbeTray implements ITrayProgram {

        @Override
        public ResourceLocation program() {
            return TestAddon.PROBE;
        }

        @Override
        public boolean shown(final IHostAddress computer) {
            return TRAY.get();
        }

        @Override
        public void draw(final GuiGraphics graphics, final IHostAddress computer, final int x, final int y,
                         final int ink) {
            graphics.fill(x, y, x + width(), y + 11, TEAL);
            graphics.fill(x + 4, y + 4, x + 7, y + 7, 0xFFF5F5F5);
        }

        @Override
        public List<Component> tip(final IHostAddress computer) {
            return List.of(Component.literal("Lab Probe"));
        }
    }

    /** The phone app's page: a heading, two rows and a button that counts. */
    private static final class PocketApp extends PhoneApp {

        @Override
        public void draw(final IPhoneScreen screen) {
            float y = screen.heading("Lab Pocket");
            y = screen.section(y, "Today");
            y = screen.row(y, "Samples", "42", null);
            y = screen.row(y, "Pressed", String.valueOf(PRESSED.get()), PRESSED::incrementAndGet);
            y = screen.toggle(y, "Counting", true, () -> { });
            screen.button(screen.margin(), y + 4.0F, screen.width() - 2.0F * screen.margin(), "Count one", true,
                    PRESSED::incrementAndGet);
        }
    }

    /** Answers Autopilot in two steps, the first at once, as a model that writes as it goes does. */
    private static final class Answers implements IAutopilotAnswerer {

        @Override
        public Component name() {
            return Component.literal("the lab");
        }

        @Override
        public boolean ready(final IHostAddress computer) {
            return ANSWERS.get();
        }

        @Override
        public void answer(final IHostAddress computer, final String question, final IReply reply) {
            ASKED.set(question);
            reply.soFar("The lab");
            reply.done("The lab has read your question and knows the answer: 42.");
        }
    }
}
