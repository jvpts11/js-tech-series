/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.MkdirPayload;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.os.edit.project.ProjectTemplate;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.ScrollBar;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Exposure's New Project window, the way the editor it imitates asks: a tree of wizards, General first, then each
 * language's kinds of project, narrowed by a filter; then the project's name. Finish makes the project's folder in
 * the workspace with its src, res and bin, its project file, and its first source, which it opens.
 */
final class ExposureWizard {

    private final IHostAddress host;
    /** The workspace's folder, where a project's folder goes. */
    private final Supplier<String> workspace;
    /** Told the path of the first source once the project is made, to open it. */
    private final Consumer<String> made;
    /** The icon set of the system's look, which the rows' icons are drawn from. */
    private final Supplier<String> iconSet;
    private final Popup popup = new Popup(GameText.resolve(ExposureTexts.NEW_PROJECT), 230, 170)
            .setLayouter(this::layout);
    private final Label heading = new Label(() -> GameText.resolve(this.naming ? ExposureTexts.PROJECT_NAME
            : ExposureTexts.SELECT_WIZARD));
    private final Label hint;
    private final TextField filter = new TextField(32);
    private final TextField name = new TextField(32);
    private final ListView<Wizard> list;
    private final ScrollBar bar;
    private final Button back;
    private final Button next;
    private final Button finish;
    private final Button cancel;
    private boolean naming;
    @Nullable
    private Wizard chosen;
    /* How many times Finish has asked the machine what is there already: only the last one's answers count. */
    private int asked;

    /** The rows hold a 16-pixel icon, as the editor's own file tree does. */
    private static final int ROW_H = 17;
    private static final int TEXT_DY = 5;
    private static final int PAD = 4;
    private static final int BUTTON_H = 11;
    private static final int SCROLL_W = 4;

    ExposureWizard(final IHostAddress host, final Supplier<String> workspace, final Consumer<String> made,
                   final Supplier<String> iconSet) {
        this.host = host;
        this.workspace = workspace;
        this.made = made;
        this.iconSet = iconSet;
        this.hint = new Label(this::standingHint, Label.Tone.DIM);
        this.popup.add(this.heading);
        this.popup.add(this.hint);
        this.popup.add(this.filter.setPlaceholder(GameText.resolve(ExposureTexts.FILTER)));
        this.list = this.popup.add(new ListView<>(this::shown, ROW_H, this::drawRow).setSelectable(true)
                .setOnClick((index, button, mx, my) -> pick(index)));
        this.bar = this.popup.add(new ScrollBar(() -> Math.max(0, shown().size() - this.list.visibleRows()),
                this.list::scroll, this.list::setScroll));
        this.popup.add(this.name);
        this.back = this.popup.add(new Button(GameText.resolve(ExposureTexts.BACK), () -> turnTo(false)));
        this.next = this.popup.add(new Button(GameText.resolve(ExposureTexts.NEXT), this::toNaming)
                .setPrimary(true));
        this.finish = this.popup.add(new Button(GameText.resolve(ExposureTexts.FINISH), this::create));
        this.cancel = this.popup.add(new Button(GameText.resolve(StudioTexts.CANCEL), this.popup::close));
    }

    Popup popup() {
        return this.popup;
    }

    boolean isOpen() {
        return this.popup.isOpen();
    }

    void open() {
        turnTo(false);
        this.asked++;
        this.chosen = null;
        this.filter.set("");
        this.name.set("");
        this.list.setSelected(-1);
        this.popup.open();
    }

    /** One row of the tree: a group, or a kind of project in one language. */
    private record Wizard(String label, int depth, @Nullable ProjectTemplate template, LanguageLevel language,
                          FileIcons.Kind icon) {

        boolean group() {
            return this.template == null;
        }
    }

    /** Every row of the tree, General first, then Σ#'s kinds of project, then Σ's. */
    private static List<Wizard> all() {
        final List<Wizard> out = new ArrayList<>();
        final LanguageLevel sharp = LanguageLevel.SIGMA_SHARP;
        final LanguageLevel sigma = LanguageLevel.SIGMA;
        out.add(new Wizard(GameText.resolve(ExposureTexts.GENERAL), 0, null, sharp, FileIcons.Kind.FOLDER));
        out.add(new Wizard(GameText.resolve(ExposureTexts.PLAIN_PROJECT), 1, ProjectTemplate.EMPTY_PROJECT, sharp,
                FileIcons.Kind.FOLDER));
        out.add(new Wizard(sharp.mark(), 0, null, sharp, FileIcons.Kind.FOLDER));
        for (final ProjectTemplate template : List.of(ProjectTemplate.CONSOLE_APP, ProjectTemplate.DESKTOP_APP,
                ProjectTemplate.SCRIPT, ProjectTemplate.SERVICE, ProjectTemplate.CLASS_LIBRARY,
                ProjectTemplate.PACKAGE, ProjectTemplate.OPERATING_SYSTEM)) {
            out.add(wizard(template, sharp));
        }
        // The smaller language has no windows, services, packages or systems of its own to make.
        out.add(new Wizard(sigma.mark(), 0, null, sigma, FileIcons.Kind.FOLDER));
        for (final ProjectTemplate template : List.of(ProjectTemplate.CONSOLE_APP, ProjectTemplate.SCRIPT,
                ProjectTemplate.CLASS_LIBRARY)) {
            out.add(wizard(template, sigma));
        }
        return out;
    }

    private static Wizard wizard(final ProjectTemplate template, final LanguageLevel language) {
        final TextKey label = switch (template) {
            case CONSOLE_APP -> ExposureTexts.CONSOLE_PROJECT;
            case DESKTOP_APP -> ExposureTexts.DESKTOP_PROJECT;
            case SCRIPT -> ExposureTexts.SCRIPT_PROJECT;
            case SERVICE -> ExposureTexts.SERVICE_PROJECT;
            case CLASS_LIBRARY -> ExposureTexts.LIBRARY_PROJECT;
            case PACKAGE -> ExposureTexts.PACKAGE_PROJECT;
            case OPERATING_SYSTEM -> ExposureTexts.SYSTEM_PROJECT;
            // The shapes of Virtual Studio's own kinds of work are made there, and Exposure offers none of them.
            case EMPTY_PROJECT, BLAZAR_WEB_APP, BLAZAR_COMPONENT_LIBRARY, PHONE_APP, HTTP_SERVICE, GAME ->
                    ExposureTexts.PLAIN_PROJECT;
        };
        final FileIcons.Kind icon = switch (template) {
            case CLASS_LIBRARY -> FileIcons.Kind.BUNDLE;
            case PACKAGE -> FileIcons.Kind.PKG;
            case OPERATING_SYSTEM -> FileIcons.Kind.BIN;
            default -> FileIcons.Kind.SOURCE;
        };
        return new Wizard(GameText.resolve(label.with(language.mark())), 1, template, language, icon);
    }

    /* The rows the filter leaves: every kind whose words hold what was typed, under its group. */
    private List<Wizard> shown() {
        final String typed = this.filter.edit().trim().toLowerCase(Locale.ROOT);
        if (typed.isEmpty()) {
            return all();
        }
        final List<Wizard> out = new ArrayList<>();
        Wizard group = null;
        for (final Wizard row : all()) {
            if (row.group()) {
                group = row;
            } else if (row.label().toLowerCase(Locale.ROOT).contains(typed)) {
                if (group != null) {
                    out.add(group);
                    group = null;
                }
                out.add(row);
            }
        }
        return out;
    }

    private void drawRow(final GuiGraphics g, final UiContext ctx, final Wizard row, final int index, final int x,
                         final int y, final int width, final int height, final boolean hovered,
                         final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height, hovered && !row.group(), selected && !row.group());
        int textX = x + 2 + row.depth() * 10;
        if (row.group()) {
            Draw.text(g, ctx.font(), "v", textX, y + TEXT_DY, ctx.skin().dim());
            textX += 6;
        }
        FileIcons.draw(g, textX, y, row.icon(), this.iconSet.get());
        textX += FileIcons.SIZE + 3;
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(row.label(), x + width - textX - 2), textX,
                y + TEXT_DY, ctx.skin().listRowText(selected && !row.group()));
    }

    private void pick(final int index) {
        final List<Wizard> rows = shown();
        this.chosen = index >= 0 && index < rows.size() && !rows.get(index).group() ? rows.get(index) : null;
        if (this.chosen == null) {
            this.list.setSelected(-1);
        }
    }

    private void toNaming() {
        if (this.chosen != null) {
            turnTo(true);
            this.popup.focus(this.name);
        }
    }

    /* Shows the page that asks the name, or the one of the wizards, with what was wrong on the other taken down. */
    private void turnTo(final boolean toNaming) {
        this.naming = toNaming;
        this.hint.setText(this::standingHint);
    }

    /*
     * The project's folder, its src, res and bin, its project file and its first source; then the source opens. Nothing
     * the player has is written over: with any of those files there already it says so, and waits for another name.
     */
    private void create() {
        final Wizard wizard = this.chosen;
        if (wizard == null || wizard.template() == null) {
            return;
        }
        if (!this.naming) {
            toNaming();
            return;
        }
        final String project = this.name.edit().trim();
        if (!ProjectTemplate.isValidProjectName(project)) {
            this.hint.setText(GameText.resolve(ExposureTexts.NOT_A_NAME));
            return;
        }
        final ProjectTemplate template = wizard.template();
        final LanguageLevel language = wizard.language();
        // The workspace may be the disk itself, whose folder is written as nothing at all.
        final String dir = FsPaths.join(this.workspace.get(), project);
        final String first = template.firstSource(project, language);
        ProjectFile file = template.project(project, language);
        // Every file the project starts with, by its path, in the order they are written.
        final Map<String, String> files = new LinkedHashMap<>();
        final Map<String, String> parts = template.moreFiles(project, language);
        final String opened;
        if (!parts.isEmpty()) {
            // A system written in Σ keeps its parts beside its .osproj, where its build looks for them.
            opened = dir + "/" + first;
            files.put(opened, template.source(project, language));
            for (final Map.Entry<String, String> part : parts.entrySet()) {
                files.put(dir + "/" + part.getKey(), part.getValue());
            }
        } else if (!first.isEmpty()) {
            file = file.withoutSource(first).withSource("src/" + first);
            opened = dir + "/src/" + first;
            files.put(opened, template.source(project, language));
        } else {
            opened = dir + "/" + file.fileName();
        }
        files.put(dir + "/" + file.fileName(), file.write());
        for (final Map.Entry<String, String> written : files.entrySet()) {
            if (written.getKey().length() > FsPaths.MAX_PATH_LENGTH) {
                // Deeper than a disk's paths go: nothing of the project could be written, so nothing is started.
                this.hint.setText(GameText.resolve(FileSaves.tooLong(written.getKey(), written.getValue())));
                return;
            }
        }
        this.asked++;
        whenAbsent(new ArrayDeque<>(files.keySet()), this.asked, project, () -> write(dir, files, opened));
    }

    /* The folders made and the files written, then the source to begin with opened. */
    private void write(final String dir, final Map<String, String> files, final String opened) {
        for (final String folder : List.of(dir, dir + "/src", dir + "/res", dir + "/bin")) {
            PacketDistributor.sendToServer(new MkdirPayload(this.host, folder));
        }
        for (final Map.Entry<String, String> file : files.entrySet()) {
            if (!FileSaves.sendUnheard(this.host, file.getKey(), file.getValue())) {
                this.hint.setText(GameText.resolve(FileSaves.tooLong(file.getKey(), file.getValue())));
                return;
            }
        }
        this.popup.close();
        this.made.accept(opened);
    }

    /*
     * Runs {@code then} once the machine says none of {@code paths} is there; else says {@code project} is, and writes
     * none. {@code ask} says which Finish this is: the answers to an earlier one do nothing any more.
     */
    private void whenAbsent(final Deque<String> paths, final int ask, final String project, final Runnable then) {
        final String path = paths.pollFirst();
        if (path == null) {
            then.run();
            return;
        }
        CodeFileReplies.expectContent(new CodeFileReplies.IReader() {
            @Override
            public void onContent(final String at, final String content, final boolean exists) {
                if (ask != ExposureWizard.this.asked || !isOpen()) {
                    return;
                }
                if (exists) {
                    alreadyThere(project);
                } else {
                    whenAbsent(paths, ask, project, then);
                }
            }

            @Override
            public void onContentTooLarge(final String at) {
                alreadyThere(project);
            }
        }, path);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, path));
    }

    private void alreadyThere(final String project) {
        this.hint.setText(GameText.resolve(VirtualStudioTexts.ALREADY_THERE.with(project)));
    }

    /* What the wizard says under its heading while nothing is wrong. */
    private String standingHint() {
        return GameText.resolve(this.naming
                ? ExposureTexts.GOES_IN.with("C:\\" + this.workspace.get().replace('/', '\\'))
                : ExposureTexts.SELECT_WIZARD_HINT.text());
    }

    private void layout(final Popup p) {
        final int x = p.x() + PAD;
        final int w = p.width() - PAD * 2;
        int y = p.contentTop() + 2;
        this.heading.setBounds(x, y, w, 9);
        this.hint.setBounds(x, y + 10, w, 9);
        y += 22;
        this.filter.setVisible(!this.naming);
        this.list.setVisible(!this.naming);
        this.bar.setVisible(!this.naming);
        this.name.setVisible(this.naming);
        final int listBottom = p.bottom() - BUTTON_H - PAD * 2;
        this.filter.setBounds(x, y, w, BUTTON_H);
        this.list.setBounds(x, y + BUTTON_H + 2, w - SCROLL_W - 1, listBottom - y - BUTTON_H - 2);
        this.bar.setBounds(x + w - SCROLL_W, y + BUTTON_H + 2, SCROLL_W, listBottom - y - BUTTON_H - 2);
        this.name.setBounds(x, y, w, BUTTON_H);
        final int by = p.bottom() - BUTTON_H - PAD;
        final int bw = 40;
        this.cancel.setBounds(p.right() - PAD - bw, by, bw, BUTTON_H);
        this.finish.setBounds(p.right() - PAD - bw * 2 - 3, by, bw, BUTTON_H);
        this.next.setBounds(p.right() - PAD - bw * 3 - 6, by, bw, BUTTON_H);
        this.back.setBounds(p.right() - PAD - bw * 4 - 9, by, bw, BUTTON_H);
        this.back.setEnabled(this.naming);
        this.next.setEnabled(!this.naming && this.chosen != null);
        this.finish.setEnabled(this.chosen != null);
    }
}
