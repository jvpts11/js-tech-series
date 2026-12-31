/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.gui.layout.CrashLayout;
import dev.jstech.computers.gui.layout.InstallerLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.InstallerActionPayload;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.computers.os.install.OpenBsdInstall;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/**
 * OpenBSD's installer on the glass: its terminal, what it printed so far and the question waiting, with what is being
 * typed after it (computers/docs/design/operating-systems.md). Enter gives the answer, and the machine is told what it
 * means; an answer it does not take is echoed and the question asked again, as the real one does.
 */
@PaletteHolder
final class InstallerOpenBsd implements IOwnInstallerPage {

    private final Consumer<InstallerActionPayload> send;
    private final IHostAddress host;
    private final IHostAddress monitor;
    /* The machine's memory as its firmware last described it, which the layout's swap is the size of. */
    private final IntSupplier memoryMb;
    /* How wide its processor is, as its firmware said: what the installer calls the machine, as the kernel does. */
    private final IntSupplier cpuBits;
    /* What was typed on this page and refused, and what the installer said back, a line each. */
    private final List<OpenBsdInstall.Line> echoes = new ArrayList<>();
    private InstallerFlow flow;
    private OpenBsdInstall.Answers answers;
    private final TypedText typing = new TypedText(MOST_TYPED);

    /** The terminal's ground, its text and the bright it prints answers and its one loud line in. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "installer/openbsd",
            new Colours(0xFF000000, 0xFFC8C8C8, 0xFFFFFFFF));
    /*
     * Where each column of the installer's tables goes, from the left of the terminal; a negative stop right-aligns
     * its cell there: the layout's five, the sets' three and a set's bar's five.
     */
    private static final int[] LAYOUT = {0, -65, -115, 125, 160};
    private static final int[] SETS = {14, 75, 145};
    private static final int[] BARS = {0, -115, 120, -260, 267};
    /** The longest answer the terminal takes, longer than a machine's name may be. */
    private static final int MOST_TYPED = InstallerFlow.MOST_NAME_LETTERS;
    private static final int CARET_TICKS = 10;
    /* The lines of a page that are no question of the installer's: the words, and what was typed after them. */
    private static final Codec<List<OpenBsdInstall.Line>> ECHOES = RecordCodecBuilder.<OpenBsdInstall.Line>create(
            line -> line.group(TextCodecs.CODEC.listOf().fieldOf("words").forGetter(OpenBsdInstall.Line::parts),
                    Codec.STRING.fieldOf("typed").forGetter(OpenBsdInstall.Line::typed)).apply(line,
                    (words, typed) -> new OpenBsdInstall.Line(words, typed, false, false))).listOf();

    InstallerOpenBsd(final InstallerFlow flow, final IHostAddress host, final IHostAddress monitor,
                     final Consumer<InstallerActionPayload> send, final IntSupplier memoryMb,
                     final IntSupplier cpuBits) {
        this.send = send;
        this.host = host;
        this.monitor = monitor;
        this.memoryMb = memoryMb;
        this.cpuBits = cpuBits;
        this.accept(flow, false);
    }

    @Override
    public void accept(final InstallerFlow given, final boolean samePage) {
        this.flow = given;
        if (!samePage) {
            this.answers = OpenBsdInstall.Answers.fresh(given);
            this.echoes.clear();
            // The machine's name is offered where it is asked, as the field the player types it in.
            this.typing.set(given.page() == InstallerPage.NAME ? given.computerName() : "");
        }
    }

    /** The whole page: what was answered on it, what was refused and said back, and the answer being typed. */
    @Override
    public void shares(final String page, final SharedFields fields) {
        fields.text(page + "typing", this.typing::text, this.typing::follow)
                .words(page + "answers", () -> this.answers.written(),
                        to -> this.answers = OpenBsdInstall.Answers.read(to, this.answers))
                .coded(page + "echoes", ECHOES, () -> this.echoes, to -> {
                    this.echoes.clear();
                    this.echoes.addAll(to);
                });
    }

    @Override
    public void paint(final GuiGraphics g, final Font font, final int x, final int y, final int ticksDone,
                      final int blink, final int mouseX, final int mouseY) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + InstallerLayout.WIDTH, y + InstallerLayout.HEIGHT, c.ground());
        final List<OpenBsdInstall.Line> lines = OpenBsdInstall.lines(this.flow, this.answers, this.echoes, ticksDone,
                this.memoryMb.getAsInt(), KernelNames.architecture(Platform.OPENBSD, this.cpuBits.getAsInt()));
        final int first = Math.max(0, lines.size() - rows());
        int top = y + CrashLayout.CONSOLE_MARGIN;
        final int left = x + CrashLayout.CONSOLE_MARGIN;
        for (int i = first; i < lines.size(); i++) {
            final OpenBsdInstall.Line line = lines.get(i);
            if (line.table() != OpenBsdInstall.Table.NONE) {
                columns(g, font, line, left, top, c.text());
            } else {
                final String said = GameText.resolve(line.parts().getFirst());
                TextWall.draw(g, font, said, left, top, line.loud() ? c.bright() : c.text());
                final int after = said.isEmpty() ? 0 : TextWall.width(font, said + " ");
                if (line.open()) {
                    this.typing.draw(g, font, left + after, top,
                            InstallerLayout.WIDTH - 2 * CrashLayout.CONSOLE_MARGIN - after, TextWall.SCALE, c.bright(),
                            blink / CARET_TICKS % 2 == 0);
                } else if (!line.typed().isEmpty()) {
                    TextWall.draw(g, font, line.typed(), left + after, top, c.bright());
                }
            }
            top += TextWall.ROW;
        }
    }

    @Override
    public boolean key(final int key, final int modifiers) {
        if (this.typing.press(key, modifiers) || key != GLFW.GLFW_KEY_ENTER && key != GLFW.GLFW_KEY_KP_ENTER) {
            // Every other key is the terminal's, so none of them reaches the game's own bindings.
            return true;
        }
        final String typed = this.typing.text();
        final OpenBsdInstall.Step step = OpenBsdInstall.enter(this.flow, this.answers, typed);
        if (step.refused()) {
            this.echoes.add(OpenBsdInstall.refused(this.flow, this.answers, typed));
            if (!step.said().isEmpty()) {
                this.echoes.add(OpenBsdInstall.said(step.said()));
            }
            // Only the last screenful can be seen, so no more than that is kept, however often Enter is refused.
            while (this.echoes.size() > rows()) {
                this.echoes.removeFirst();
            }
        }
        this.answers = step.answers();
        this.typing.clear();
        for (final OpenBsdInstall.Action action : step.actions()) {
            this.send.accept(payloadOf(action));
        }
        return true;
    }

    @Override
    public boolean typed(final char letter) {
        this.typing.type(letter);
        return true;
    }

    @Override
    public boolean click(final double mouseX, final double mouseY) {
        return false;
    }

    /* The installer's own payload for one of the actions Enter decided on. */
    private InstallerActionPayload payloadOf(final OpenBsdInstall.Action action) {
        if (action.kind() == OpenBsdInstall.Action.NAME) {
            return InstallerActionPayload.named(this.host, this.monitor, action.text());
        }
        final int code = switch (action.kind()) {
            case OpenBsdInstall.Action.SSHD -> InstallerActionPayload.ACTION_SSHD;
            case OpenBsdInstall.Action.OPTIONS -> InstallerActionPayload.ACTION_OPTIONS;
            case OpenBsdInstall.Action.SELECT_DISK -> InstallerActionPayload.ACTION_SELECT_DISK;
            case OpenBsdInstall.Action.ERASE -> InstallerActionPayload.ACTION_ERASE;
            case OpenBsdInstall.Action.CANCEL_ERASE -> InstallerActionPayload.ACTION_CANCEL_ERASE;
            case OpenBsdInstall.Action.MIRROR -> InstallerActionPayload.ACTION_MIRROR;
            case OpenBsdInstall.Action.REBOOT -> InstallerActionPayload.ACTION_REBOOT;
            case OpenBsdInstall.Action.HALT -> InstallerActionPayload.ACTION_HALT;
            default -> InstallerActionPayload.ACTION_NEXT;
        };
        return InstallerActionPayload.of(this.host, this.monitor, code, action.value());
    }

    /* A row of one of the installer's tables, each cell at its column's stop. */
    private static void columns(final GuiGraphics g, final Font font, final OpenBsdInstall.Line line, final int left,
                                final int top, final int colour) {
        final int[] stops = switch (line.table()) {
            case LAYOUT -> LAYOUT;
            case SETS -> SETS;
            default -> BARS;
        };
        final List<Text> parts = line.parts();
        for (int i = 0; i < parts.size() && i < stops.length; i++) {
            final String cell = GameText.resolve(parts.get(i));
            if (cell.isEmpty()) {
                continue;
            }
            final int stop = stops[i];
            TextWall.draw(g, font, cell, left + (stop < 0 ? -stop - TextWall.width(font, cell) : stop), top, colour);
        }
    }

    /* How many lines the terminal shows at once. */
    private static int rows() {
        return (InstallerLayout.HEIGHT - 2 * CrashLayout.CONSOLE_MARGIN) / TextWall.ROW;
    }

    /** The terminal's colours, as the palette above names them. */
    private record Colours(int ground, int text, int bright) {
    }
}
