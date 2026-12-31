/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.neural.NeuralRequestPayload;
import dev.jstech.computers.operation.payload.neural.NeuralStatePayload;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.Util;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Neural Manager on MC-DOS (computers/docs/design/ai.md), as the approved picture draws it: blue boxes of its
 * models, its training, the machine and its log under a title bar, and a bar of function keys. F4, F5 and F6 open a
 * line to type a TRAIN, a SAMPLE or an INFER on, which goes to the network as typed; F10 quits.
 */
public final class NeuralKeys implements TtyEditor.IKeys {

    private @Nullable IHostAddress machine;
    private @Nullable NeuralStatePayload state;
    private int picked;
    private long askedAt;
    /* The statement being typed after F4, F5 or F6, or null while none is. */
    private @Nullable StringBuilder typing;
    /* What came of the last statement, kept in sight longer than the look that follows it, and when it came. */
    private Text said = Text.EMPTY;
    private long saidAt;

    private static final long ASK_MS = 1_000L;
    private static final long SAID_MS = 10_000L;
    private static final int LEAST_COLUMNS = 78;
    private static final int LEFT = 2;
    private static final int TRAIN_BAR = 40;
    private static final Set<NeuralKeys> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    /** Routes the computer's answer to the screens open on that computer. */
    public static void accept(final NeuralStatePayload payload) {
        for (final NeuralKeys keys : List.copyOf(OPEN)) {
            if (keys.machine != null && !keys.machine.equals(payload.hostPos())
                    && !IHostAddress.NOWHERE.equals(payload.hostPos())) {
                continue;
            }
            keys.state = payload;
            if (!payload.note().english().isEmpty()) {
                keys.said = payload.note();
                keys.saidAt = Util.getMillis();
            }
        }
    }

    @Override
    public String status(final TtyEditor editor) {
        return "";
    }

    @Override
    public void opened(final TtyEditor editor, final boolean existed) {
        this.machine = editor.machine();
        OPEN.add(this);
        send(NeuralRequestPayload.LOOK, List.of(NeuralRequestPayload.OPENED));
    }

    @Override
    public void closed(final TtyEditor editor) {
        OPEN.remove(this);
    }

    @Override
    public boolean typed(final TtyEditor editor, final char c) {
        if (typing != null && c >= ' ' && typing.length() < NeuralRequestPayload.MOST_CHARS) {
            typing.append(c);
        }
        return true;
    }

    @Override
    public boolean key(final TtyEditor editor, final int key, final int modifiers) {
        if (typing != null) {
            switch (key) {
                case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                    send(NeuralRequestPayload.STATEMENT, List.of(typing.toString()));
                    typing = null;
                }
                case GLFW.GLFW_KEY_ESCAPE -> typing = null;
                case GLFW.GLFW_KEY_BACKSPACE -> {
                    if (!typing.isEmpty()) {
                        typing.setLength(typing.length() - 1);
                    }
                }
                default -> {
                    // Letters come through typed().
                }
            }
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_F10, GLFW.GLFW_KEY_ESCAPE -> editor.quit();
            case GLFW.GLFW_KEY_UP -> picked = Math.max(0, picked - 1);
            case GLFW.GLFW_KEY_DOWN -> picked = Math.min(Math.max(0, models().size() - 1), picked + 1);
            case GLFW.GLFW_KEY_F4 -> typing = new StringBuilder("TRAIN ");
            case GLFW.GLFW_KEY_F5 -> typing = new StringBuilder("SAMPLE ");
            case GLFW.GLFW_KEY_F6 -> typing = new StringBuilder("INFER ");
            default -> {
                // Any other key is not one of this program's.
            }
        }
        return true;
    }

    @Override
    public TextScreen screen(final TtyEditor editor, final int columns, final int rows) {
        if (Util.getMillis() - askedAt >= ASK_MS) {
            send(NeuralRequestPayload.LOOK, List.of());
        }
        final int white = TextScreen.cga(TextScreen.WHITE);
        final int blue = TextScreen.cga(TextScreen.BLUE);
        final int cyan = TextScreen.cga(TextScreen.CYAN);
        final int black = TextScreen.cga(TextScreen.BLACK);
        final int yellow = TextScreen.cga(TextScreen.YELLOW);
        final int grey = TextScreen.cga(TextScreen.GREY);
        final int green = TextScreen.cga(TextScreen.LIGHT_GREEN);
        final int wide = Math.max(LEAST_COLUMNS, columns);
        final TextScreen screen = new TextScreen(wide, rows, white, blue);
        screen.fill(0, 0, wide, 1, black, cyan);
        final String title = GameText.resolve(NeuralManagerTexts.TUI_TITLE.with(ProgramVersions.of(
                Programs.NEURAL_MANAGER)));
        screen.put(1, 0, title, black, cyan);
        if (state != null) {
            screen.put(LEFT + title.length() + 4, 0, state.framework(), black, cyan);
            screen.put(Math.max(0, wide - 26), 0, upper(state.network()), black, cyan);
        }
        if (state == null) {
            screen.put(LEFT, 3, GameText.resolve(NeuralManagerTexts.ASKING), white, blue);
            keys(screen, wide, rows, black, cyan);
            return screen;
        }
        final int boxH = Math.max(4, Math.min(state.models().size() + 4, 7));
        screen.box(1, 2, wide - 2, boxH, white, blue, true);
        screen.put(3, 2, " " + upper(GameText.resolve(NeuralManagerTexts.MODELS)) + " ", yellow, blue);
        final int[] cols = {LEFT, 16, 22, 41, 50};
        final String[] heads = {upper(GameText.resolve(NeuralManagerTexts.NAME)),
            upper(GameText.resolve(NeuralManagerTexts.KIND)), upper(GameText.resolve(NeuralManagerTexts.KNOWS)),
            GameText.resolve(NeuralManagerTexts.TUI_SIZE), upper(GameText.resolve(NeuralManagerTexts.WHERE))};
        for (int i = 0; i < heads.length; i++) {
            screen.put(cols[i], 3, heads[i], yellow, blue);
        }
        final List<NeuralStatePayload.ModelRow> models = models();
        picked = Math.max(0, Math.min(Math.max(0, models.size() - 1), picked));
        for (int i = 0; i < models.size() && i < boxH - 3; i++) {
            final NeuralStatePayload.ModelRow model = models.get(i);
            final boolean chosen = i == picked;
            final int ink = chosen ? black : white;
            final int ground = chosen ? cyan : blue;
            if (chosen) {
                screen.fill(LEFT, 4 + i, 70, 1, black, cyan);
            }
            screen.put(cols[0], 4 + i, eight(model.file()), ink, ground);
            screen.put(cols[1], 4 + i, upper(model.architecture()), ink, ground);
            final String knows = model.known().isEmpty() ? "-" : shortItem(model.known().getFirst().item());
            screen.put(cols[2], 4 + i, knows, ink, ground);
            if (!model.known().isEmpty()) {
                screen.put(cols[2] + 13, 4 + i, model.known().getFirst().bp() / 100 + "%", ink, ground);
            }
            screen.put(cols[3], 4 + i, UnitFormatter.forCurrentLocale().compact(model.bytes(), Unit.BYTES), ink,
                    ground);
            screen.put(cols[4], 4 + i, model.loadedOn().isEmpty() ? model.path()
                    : GameText.resolve(NeuralManagerTexts.TUI_IN_MEMORY.with(upper(model.loadedOn()))), ink, ground);
        }
        int row = 2 + boxH + 1;
        screen.box(1, row, wide - 2, 5, white, blue, false);
        screen.put(3, row, " " + upper(GameText.resolve(NeuralManagerTexts.TRAINING)) + " ", yellow, blue);
        if (state.trainings().isEmpty()) {
            screen.put(LEFT, row + 1, GameText.resolve(NeuralManagerTexts.NO_TRAINING), grey, blue);
        } else {
            final NeuralStatePayload.TrainingRow t = state.trainings().getFirst();
            screen.put(LEFT, row + 1, GameText.resolve(NeuralManagerTexts.TUI_TRAINING.with(upper(t.model()),
                    upper(t.dataset()), UnitFormatter.forCurrentLocale().compact(t.samples()))), white, blue);
            final int filled = TRAIN_BAR * t.permille() / 1_000;
            screen.put(LEFT, row + 2, "[" + "#".repeat(filled) + ".".repeat(TRAIN_BAR - filled) + "]  "
                    + t.permille() / 10 + "%", green, blue);
            screen.put(LEFT, row + 3, GameText.resolve(NeuralManagerTexts.CHECKPOINT_EVERY.with(
                    minutes(t.checkpointEvery()))) + "      " + GameText.resolve(NeuralManagerTexts.LEFT.with(
                    minutes(t.ticksLeft()))), grey, blue);
        }
        row += 6;
        screen.box(1, row, wide - 2, 4, white, blue, false);
        // The network's name heads the screen; its machines' box is the network as this computer sees it.
        screen.put(3, row, " " + upper(GameText.resolve(NeuralManagerTexts.TUI_THIS_NETWORK)) + " ", yellow, blue);
        if (!state.servers().isEmpty()) {
            final NeuralStatePayload.ServerRow server = state.servers().getFirst();
            screen.put(LEFT, row + 1, GameText.resolve(NeuralManagerTexts.TUI_MACHINE.with(upper(server.name()),
                    server.cards().size())), white, blue);
            screen.put(LEFT, row + 2, GameText.resolve(NeuralManagerTexts.TUI_TOKENS.with(
                    UnitFormatter.forCurrentLocale().compact(server.tokensPerSecond()),
                    UnitFormatter.forCurrentLocale().compact(server.memoryBytes(), Unit.BYTES))), white, blue);
        } else {
            screen.put(LEFT, row + 1, GameText.resolve(NeuralManagerTexts.NO_MACHINES), grey, blue);
        }
        row += 5;
        final int logH = Math.max(3, Math.min(state.log().size() + 2, rows - row - 3));
        screen.box(1, row, wide - 2, logH, white, blue, false);
        screen.put(3, row, " " + GameText.resolve(NeuralManagerTexts.TUI_LOG) + " ", yellow, blue);
        for (int i = 0; i < state.log().size() && i < logH - 2; i++) {
            final NeuralStatePayload.LogRow line = state.log().get(state.log().size() - Math.min(state.log().size(),
                    logH - 2) + i);
            screen.put(LEFT, row + 1 + i, line.said(), white, blue);
            final int tone = switch (line.tone()) {
                case 0 -> green;
                case 2 -> yellow;
                case 3 -> TextScreen.cga(TextScreen.LIGHT_RED);
                default -> TextScreen.cga(TextScreen.LIGHT_CYAN);
            };
            screen.put(Math.max(LEFT, wide - 3 - line.result().length()), row + 1 + i, line.result(), tone, blue);
        }
        if (typing != null) {
            screen.fill(0, rows - 2, wide, 1, white, black);
            screen.put(1, rows - 2, "> " + typing + "_", white, black);
        } else if (!said.english().isEmpty() && Util.getMillis() - saidAt < SAID_MS) {
            screen.put(LEFT, rows - 2, GameText.resolve(said), yellow, blue);
        }
        keys(screen, wide, rows, black, cyan);
        return screen;
    }

    /** The models the screen lists, for a test; none until the computer has answered. */
    public List<NeuralStatePayload.ModelRow> models() {
        return state == null ? List.of() : state.models();
    }

    private static void keys(final TextScreen screen, final int wide, final int rows, final int ink,
                             final int ground) {
        screen.fill(0, rows - 1, wide, 1, ink, ground);
        screen.put(1, rows - 1, GameText.resolve(NeuralManagerTexts.TUI_KEYS), ink, ground);
        final String quit = GameText.resolve(NeuralManagerTexts.TUI_QUIT);
        screen.put(Math.max(0, wide - quit.length() - 1), rows - 1, quit, ink, ground);
    }

    private void send(final int action, final List<String> args) {
        askedAt = Util.getMillis();
        if (machine != null) {
            PacketDistributor.sendToServer(new NeuralRequestPayload(machine, action, args));
        }
    }

    private static String upper(final String text) {
        return text.toUpperCase(Locale.ROOT);
    }

    /* A file's name as an old prompt shows it: eight letters at most. */
    private static String eight(final String name) {
        final String plain = upper(name.replace("-", ""));
        return plain.length() > 8 ? plain.substring(0, 8) : plain;
    }

    private static String shortItem(final String id) {
        final int colon = id.indexOf(':');
        return colon < 0 ? id : id.substring(colon + 1);
    }

    private static String minutes(final long ticks) {
        return ticks < 0L ? "-" : Math.max(1L, ticks / 1_200L) + " min";
    }
}
