/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

/** The drawings opened last on a computer, kept in a file of the program's own beside its other files. */
final class ParadoxRecent {

    private final DbFiles files;
    private final List<Opened> all = new ArrayList<>();
    private static final String FILE = "ProgramData/Paradox/recent.txt";
    private static final int MOST = 12;

    ParadoxRecent(final DbFiles files) {
        this.files = files;
    }

    /**
     * A drawing opened.
     *
     * @param day the day of the world it was opened on last
     */
    record Opened(String path, Drawing.Kind kind, String title, long day) {

        private String written() {
            return this.day + "\t" + this.kind.word() + "\t" + this.path + "\t" + this.title;
        }

        @Nullable
        private static Opened read(final String line) {
            final String[] parts = line.split("\t", 4);
            final Drawing kind = parts.length < 4 ? null : Drawing.read("visual paradox 1\nkind " + parts[1] + "\n");
            try {
                return kind == null ? null : new Opened(parts[2], kind.kind(), parts[3], Long.parseLong(parts[0]));
            } catch (final NumberFormatException none) {
                return null;
            }
        }
    }

    /** The list a picture has. */
    void example() {
        this.all.clear();
        this.all.add(new Opened("", Drawing.Kind.PLAN, PagePen.say(ParadoxExampleTexts.RAILWAY), today() - 1));
        this.all.add(new Opened("", Drawing.Kind.HALL, PagePen.say(ParadoxExampleTexts.NEW_HALL), 126));
        this.all.add(new Opened("", Drawing.Kind.AUTOMATION, PagePen.say(ParadoxExampleTexts.NIGHT_SHIFT), 124));
        this.all.add(new Opened("", Drawing.Kind.TABLES, "shop", 121));
    }

    List<Opened> all() {
        return List.copyOf(this.all);
    }

    void read() {
        this.files.read(FILE, (words, there) -> {
            if (there) {
                this.all.clear();
                words.lines().map(Opened::read).filter(one -> one != null).forEach(this.all::add);
            }
        });
    }

    void opened(final String path, final Drawing drawing) {
        this.all.removeIf(one -> one.path().equals(path));
        this.all.addFirst(new Opened(path, drawing.kind(), drawing.title().isBlank() ? path : drawing.title(),
                today()));
        while (this.all.size() > MOST) {
            this.all.removeLast();
        }
        this.files.write(FILE, this.all.stream().map(Opened::written).collect(Collectors.joining("\n", "", "\n")));
    }

    /** When it was, as somebody would say it. */
    static String when(final long day) {
        final long ago = today() - day;
        return ago <= 0 ? PagePen.say(ParadoxTexts.TODAY) : ago == 1 ? PagePen.say(ParadoxTexts.YESTERDAY)
                : PagePen.say(ParadoxTexts.ON_DAY.with(day));
    }

    private static long today() {
        final Minecraft game = Minecraft.getInstance();
        return game.level == null ? 0L : GameCalendar.day(game.level.getDayTime());
    }
}
