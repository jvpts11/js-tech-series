/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.os.web.PageView;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.web.css.CssTyping;
import dev.jstech.computers.operation.payload.network.BrowsePicturePayload;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.computers.sigma.blazar.BlazarBuild;
import dev.jstech.computers.sigma.blazar.BlazarPreview;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * Virtual Studio's preview of a site (computers/docs/design/internet.md): beside a style sheet of a Blazar project, one
 * of the project's pages as a browser would show it with the sheet as it is being written, words of its own standing
 * where the site would put its values. The page is the one looked at last, or the site's first.
 */
final class VirtualStudioPreview {

    private final IHostAddress host;
    private final CodeWorkspace workspace;
    private final VirtualStudioLoader loader;
    private final PageView view = new PageView();
    /* The project's files as its disk has them, by their paths, and the project they are of. */
    private final Map<String, String> read = new HashMap<>();
    private String readFor = "";
    /* The page looked at last. */
    private String component = "";
    private int x;
    private int y;
    private int w;
    private int h;

    private static final int CAPTION_H = 11;
    private static final float SCALE = 0.6f;
    private static final int LEAST_W = 90;
    private static final int LEAST_CODE = 110;
    private static final int SCROLL = 24;
    private static final String PICTURE = "." + PixImage.EXTENSION;

    VirtualStudioPreview(final IHostAddress host, final CodeWorkspace workspace, final VirtualStudioLoader loader) {
        this.host = host;
        this.workspace = workspace;
        this.loader = loader;
    }

    /** How much of {@code width} it takes beside {@code doc}; 0 beside anything but a site's sheet, or in no room. */
    int width(@Nullable final CodeWorkspace.Doc doc, final int width) {
        this.w = 0;
        if (doc == null) {
            return 0;
        }
        final ProjectFile project = this.loader.projects().get(this.loader.projectOf(doc.path()));
        if (project == null || !BlazarBuild.LANGUAGE.equals(project.language())) {
            return 0;
        }
        if (BlazarBuild.isComponent(doc.path())) {
            this.component = doc.path();
        }
        final int room = width - Math.max(LEAST_CODE, width / 2);
        return CssTyping.is(doc.path()) && room >= LEAST_W ? room : 0;
    }

    /** Draws it in that box, for the sheet {@code doc}. */
    void draw(final GuiGraphics g, final Font font, final StudioSkin skin, final CodeWorkspace.Doc doc,
              final int left, final int top, final int width, final int height) {
        this.x = left;
        this.y = top;
        this.w = width;
        this.h = height;
        final String name = this.loader.projectOf(doc.path());
        this.follow(name);
        final String page = this.pageOf(name);
        final String source = page.isEmpty() ? "" : this.textOf(page);
        this.view.show(BlazarPreview.html(source), doc.area().text());
        skin.panel(g, left, top, width, CAPTION_H);
        final String address = BlazarPreview.address(source);
        Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(VirtualStudioTexts.PREVIEW.with(address.isEmpty()
                ? VirtualStudioLoader.shortName(page) : address)), width - 6), left + 3, top + 2, skin.dim());
        this.view.draw(g, font, left + 1, top + CAPTION_H, width - 1, height - CAPTION_H, SCALE);
    }

    /** Turns the page under the mouse; false when the mouse is somewhere else. */
    boolean mouseScrolled(final double mx, final double my, final double delta) {
        if (this.w == 0 || mx < this.x || mx >= this.x + this.w || my < this.y || my >= this.y + this.h) {
            return false;
        }
        this.view.scroll((int) Math.round(-delta * SCROLL));
        return true;
    }

    /** Lets go of its pictures, the window closed. */
    void close() {
        this.view.pictures().forget();
    }

    /*
     * Reads the project's pages and pictures off the disk the first time it is shown, and again when it has other files
     * or a file of it was opened or closed, since one just closed may have been saved with something new.
     */
    private void follow(final String name) {
        final List<String> files = this.filesOf(name);
        final String asked = name + files + this.workspace.docs().size();
        if (asked.equals(this.readFor)) {
            return;
        }
        this.readFor = asked;
        final List<String> wanted = new ArrayList<>();
        for (final String path : files) {
            if (BlazarBuild.isComponent(path) || path.endsWith(PICTURE)) {
                wanted.add(path);
            }
        }
        VirtualStudioSources.read(this.host, wanted, List.of(), came -> {
            if (!asked.equals(this.readFor)) {
                return;
            }
            this.read.clear();
            this.read.putAll(came.texts());
            came.texts().forEach((path, text) -> {
                if (path.endsWith(PICTURE)) {
                    this.pictured(path, text);
                }
            });
            this.view.relay();
        });
    }

    /* A page may ask for a picture from the site's top or from beside itself. */
    private void pictured(final String path, final String text) {
        final String address = BlazarBuild.addressOf(path);
        this.view.pictures().accept(new BrowsePicturePayload(0, address, text));
        this.view.pictures().accept(new BrowsePicturePayload(0, address.substring(1), text));
    }

    private List<String> filesOf(final String name) {
        final ProjectFile project = this.loader.projects().get(name);
        return project == null ? List.of() : project.sources().stream()
                .map(source -> VirtualStudioLoader.join(this.loader.projectDir(name), source)).toList();
    }

    /* The page to show: the one looked at last when it is of the project, else the first that has an address. */
    private String pageOf(final String name) {
        String any = "";
        for (final String path : this.filesOf(name)) {
            if (!BlazarBuild.isComponent(path)) {
                continue;
            }
            if (path.equals(this.component)) {
                return path;
            }
            if (any.isEmpty() || !BlazarPreview.address(this.textOf(path)).isEmpty()
                    && BlazarPreview.address(this.textOf(any)).isEmpty()) {
                any = path;
            }
        }
        return any;
    }

    private String textOf(final String path) {
        for (final CodeWorkspace.Doc doc : this.workspace.docs()) {
            if (doc.path().equals(path)) {
                return doc.area().text();
            }
        }
        return this.read.getOrDefault(path, "");
    }
}
