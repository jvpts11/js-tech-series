/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.PortableItems;
import dev.jstech.computers.client.portable.EmulatedPhone;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.program.StudioPhonePayload;
import dev.jstech.computers.operation.payload.program.StudioPhonePayload.Action;
import dev.jstech.computers.operation.payload.program.StudioPhonesPayload;
import dev.jstech.computers.operation.payload.program.StudioPhonesPayload.Phone;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableKind;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Dropdown;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What Virtual Studio has for an app of a telephone (computers/docs/design/sigma.md): the family it is built for and
 * the telephone it runs on, chosen on the toolbar; the emulator where the Solution Explorer stands, which shows the
 * app inside that telephone while it runs; and, when one of the player's own telephones is chosen, the package sent to
 * it over the Wi-Fi and opened there.
 */
@TextHolder
final class VirtualStudioPhone {

    private final IHostAddress host;
    private final VirtualStudioBuild build;
    private final Supplier<StudioSkin> skin;
    private final Panel bar = new Panel();
    private final Panel pane = new Panel();
    private final Dropdown target;
    private final Dropdown device;
    private final Button stop;
    private final EmulatedPhone phone;
    private MobileFamily family = MobileFamily.DROIDIX;
    /* The player's telephones on the network, as last told, and what the toolbar's list has: them, then the models. */
    private List<Phone> own = List.of();
    private final List<Choice> choices = new ArrayList<>();
    private int chosen;
    private boolean started;
    private long askedAt = Long.MIN_VALUE;

    /* The families as the toolbar lists them, the one most telephones run first. */
    private static final List<MobileFamily> FAMILIES = List.of(MobileFamily.DROIDIX, MobileFamily.QOS,
            MobileFamily.FRAMES_POCKET);
    private static final TextKey TARGET = TextKey.of("jsc.studio.phone.target", "%s (.%s)");
    private static final TextKey OVER_WIFI = TextKey.of("jsc.studio.phone.over_wifi", "%s (Wi-Fi)");
    private static final TextKey EMULATED = TextKey.of("jsc.studio.phone.emulated", "%s (Emulator)");
    private static final TextKey EMULATOR = TextKey.of("jsc.studio.phone.emulator", "EMULATOR");
    private static final TextKey STOP = TextKey.of("jsc.studio.phone.stop", "Stop");
    private static final TextKey RUNNING_ON = TextKey.of("jsc.studio.phone.running_on", "Running on %s");
    private static final TextKey EMULATOR_RUN = TextKey.of("jsc.studio.phone.emulator_run",
            "Run: %s started in the emulator");
    private static final TextKey EMULATOR_DEBUG = TextKey.of("jsc.studio.phone.emulator_debug",
            "Run: %s started in the emulator, debugger attached");
    /* The room beside a list's words for its arrow, and the least a list is made. */
    private static final int ARROW = 18;
    private static final int LEAST_LIST = 40;
    private static final int GAP = 3;
    /* The bar with the emulator's name, and the line with the telephone's and what stops it. */
    private static final int HEAD = StudioSkin.TOOL_HEAD + 13;
    private static final int STOP_W = 26;
    /* How often the telephones on the network are asked for again while a phone app is open, in milliseconds. */
    private static final long ASK_EVERY = 5_000L;

    /** The studios asking for telephones: one on each desktop the player has open. */
    private static final List<VirtualStudioPhone> OPEN = new ArrayList<>();

    VirtualStudioPhone(final IHostAddress host, final VirtualStudioBuild build, final Supplier<StudioSkin> skin) {
        this.host = host;
        this.build = build;
        this.skin = skin;
        this.phone = new EmulatedPhone(host);
        this.target = this.bar.add(new Dropdown(FAMILIES.stream().<Supplier<String>>map(one -> () ->
                targetOf(one)).toList(),
                () -> FAMILIES.indexOf(this.family), index -> this.choose(FAMILIES.get(index)), word -> word));
        this.device = this.bar.add(new Dropdown(List.of(), () -> this.chosen, index -> this.chosen = index,
                word -> word));
        this.stop = this.pane.add(new Button(GameText.resolve(STOP), this::end));
        this.list();
        OPEN.add(this);
    }

    /** Hands what the server told of the player's telephones to the studio that asked. */
    static void deliver(final StudioPhonesPayload told) {
        for (final VirtualStudioPhone studio : OPEN) {
            if (studio.host.equals(told.hostPos())) {
                studio.take(told);
            }
        }
    }

    /** The family the app is built for. */
    MobileFamily family() {
        return this.family;
    }

    /** Builds for {@code picked} from now on, on the newest telephone of it. */
    void choose(final MobileFamily picked) {
        if (picked != this.family) {
            this.family = picked;
            this.own = List.of();
            this.chosen = 0;
            this.askedAt = Long.MIN_VALUE;
            this.list();
        }
    }

    /** The words of the toolbar's list of telephones, for a test. */
    List<String> deviceLabels() {
        return this.choices.stream().map(VirtualStudioPhone::labelOf).toList();
    }

    /** Runs on the telephone listed {@code index}th from now on. */
    void pick(final int index) {
        this.chosen = Math.clamp(index, 0, this.choices.size() - 1);
    }

    /** The telephone in the emulator. */
    EmulatedPhone emulator() {
        return this.phone;
    }

    /** Whether the emulator stands where the Solution Explorer does. */
    boolean shows() {
        return this.phone.showing();
    }

    /** Whether the app runs now, or is about to. */
    boolean running() {
        return this.started || this.phone.showing();
    }

    /**
     * The app of {@code project} built clean and is about to run: the emulator becomes the telephone chosen, the app's
     * pictures with it, and one of the player's own is sent the package at {@code packaged}.
     */
    void start(final String project, final String packaged, final Map<String, String> pictures,
               final boolean debugged) {
        final Choice choice = this.choices.get(Math.clamp(this.chosen, 0, this.choices.size() - 1));
        this.phone.become(choice.model());
        this.phone.bring(project, pictures);
        this.started = true;
        this.ask(Action.EMULATE, choice.model().serializedName(), "");
        if (choice.own() == null) {
            this.build.print((debugged ? EMULATOR_DEBUG : EMULATOR_RUN).with(project));
        } else {
            this.ask(Action.DEPLOY, choice.own().toString(), packaged);
        }
    }

    /** Takes {@code window} when it is the app's in the emulator; false when it is another program's. */
    boolean take(final UiWindowPayload window) {
        if (this.phone.shows(window) || this.started && window.open() && window.phone()) {
            this.started = false;
            this.phone.take(window);
            return true;
        }
        return false;
    }

    /** The app is ended, as the Stop over the emulator does. */
    void end() {
        this.started = false;
        this.phone.stop();
    }

    /** The studio is closed: the app in its emulator goes with it. */
    void close() {
        this.end();
        OPEN.remove(this);
    }

    /** What the package of {@code project} is called for the family chosen. */
    String packageName(final String project) {
        return AppPackage.fileName(project, this.family);
    }

    /** What the status bar says while the app runs, or empty. */
    String status() {
        return this.phone.showing() ? GameText.resolve(RUNNING_ON.with(nameOf(this.phone.model()))) : "";
    }

    /** Lays the toolbar's two lists out from {@code x}. */
    void layoutToolbar(final int x, final int y, final int height, final int most) {
        this.bar.setBounds(x, y, most, height);
        final Font font = Minecraft.getInstance().font;
        // Each as wide as the longest it may say, its arrow beside it; the second gives way when there is no room.
        final int targetW = widest(font, FAMILIES.stream().map(VirtualStudioPhone::targetOf).toList());
        this.target.setBounds(x, y, targetW, height);
        this.device.setBounds(x + targetW + GAP, y, Math.max(LEAST_LIST, Math.min(widest(font, this.deviceLabels()),
                most - targetW - GAP)), height);
        final long now = System.currentTimeMillis();
        if (now - this.askedAt >= ASK_EVERY || this.askedAt == Long.MIN_VALUE) {
            this.askedAt = now;
            this.ask(Action.DEVICES, this.family.serializedName(), "");
        }
    }

    /** Draws the toolbar's lists, an open one over everything under it. */
    void renderToolbar(final GuiGraphics g, final UiContext ctx) {
        this.bar.render(g, ctx);
    }

    /** Draws the emulator in the place {@code width} by {@code height} at {@code (x, y)}. */
    void renderPane(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                    final int height) {
        final StudioSkin look = this.skin.get();
        final ShellPen pen = new ShellPen(g, ctx.font(), null, -1, -1);
        look.tool(g, ctx.font(), x, y, width, height, GameText.resolve(EMULATOR), 0);
        pen.text(pen.cut(GameText.resolve(nameOf(this.phone.model())), width - STOP_W - 14, ShellPen.SMALL), x + 5,
                y + StudioSkin.TOOL_HEAD + 4, look.text(), ShellPen.SMALL);
        this.pane.setBounds(x, y, width, HEAD);
        this.stop.setBounds(x + width - STOP_W - 3, y + StudioSkin.TOOL_HEAD + 1, STOP_W, 11);
        this.pane.render(g, ctx);
        this.phone.paint(g, x + 4, y + HEAD + 2, width - 8, height - HEAD - 6, ctx.mouseX(), ctx.mouseY());
    }

    /** Whether the toolbar's lists take a click at {@code (x, y)}, an open one's lines with them; does it. */
    boolean clickToolbar(final double x, final double y, final int button) {
        final boolean open = this.target.isOpen() || this.device.isOpen();
        if (!open && !this.target.contains(x, y) && !this.device.contains(x, y)) {
            return false;
        }
        this.bar.mouseClicked(x, y, button);
        return true;
    }

    /** Whether the emulator takes a click at {@code (x, y)}, on Stop or on the telephone's screen; does it. */
    boolean clickPane(final double x, final double y, final int button) {
        return this.shows() && (this.stop.contains(x, y) && this.pane.mouseClicked(x, y, button)
                || this.phone.down(x, y));
    }

    private void take(final StudioPhonesPayload told) {
        if (!told.phones().equals(this.own) && told.said().isEmpty()) {
            final Choice before = this.choices.isEmpty() ? null : this.choices.get(this.chosen);
            this.own = told.phones();
            this.list();
            // The telephone chosen stays chosen, wherever it now is in the list.
            this.chosen = Math.max(0, this.choices.indexOf(before));
        }
        for (final Text line : told.said()) {
            this.build.print(line, told.failed() ? VirtualStudioBuild.Tone.FAILED : VirtualStudioBuild.Tone.PLAIN);
        }
    }

    /* The player's telephones of the family, then an emulator of each of its models, the newest first. */
    private void list() {
        this.choices.clear();
        this.own.forEach(one -> this.choices.add(new Choice(one.model(), one.id())));
        // The telephones before the tablets.
        List.of(PortableModel.values()).reversed().stream().filter(model -> model.system().family() == this.family)
                .sorted(Comparator.comparing(model -> model.kind() == PortableKind.TABLET))
                .forEach(model -> this.choices.add(new Choice(model, null)));
        this.device.setOptions(this.choices.stream().<Supplier<String>>map(one -> () -> labelOf(one)).toList());
    }

    private void ask(final Action action, final String named, final String path) {
        PacketDistributor.sendToServer(new StudioPhonePayload(this.host, action, named, path));
    }

    /* How wide a list is that says any of {@code labels}, with its arrow. */
    private static int widest(final Font font, final List<String> labels) {
        return labels.stream().mapToInt(font::width).max().orElse(0) + ARROW;
    }

    /* What a family is called in the list of what an app is built for: its name, and what its packages end in. */
    private static String targetOf(final MobileFamily family) {
        return GameText.resolve(TARGET.with(family.word(), family.packageExtension()));
    }

    private static String labelOf(final Choice choice) {
        return GameText.resolve((choice.own() == null ? EMULATED : OVER_WIFI).with(nameOf(choice.model())));
    }

    private static Text nameOf(final PortableModel model) {
        return GameText.of(PortableItems.item(model).getDescription());
    }

    /* A telephone the app can run on: its model, and which of the player's own it is, or null in the emulator. */
    private record Choice(PortableModel model, @Nullable UUID own) {
    }
}
