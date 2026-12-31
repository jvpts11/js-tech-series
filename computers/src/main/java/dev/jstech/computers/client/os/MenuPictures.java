/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.IMenuPicture;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The pictures before what a file, a folder or the desktop can be asked to do: a program's own where one does it, as
 * the trash is where a file is thrown away, and a little drawing of the doing where none does. The skins whose menus
 * show pictures draw them, a program's in their own set of icons, and the others never do.
 */
final class MenuPictures {

    /** What goes before each thing a menu says. */
    private static final Map<TextKey, IMenuPicture> PICTURES = pictures();
    private static final int SIZE = 16;

    private MenuPictures() {
    }

    /** That entry with the picture of what it says, or as it is where nothing is drawn for it. */
    static ContextMenu.Item put(final ContextMenu.Item item, final TextKey said) {
        final IMenuPicture picture = PICTURES.get(said);
        return picture == null ? item : item.with(picture);
    }

    /** That entry with the icon of the program it opens something with. */
    static ContextMenu.Item put(final ContextMenu.Item item, @Nullable final ResourceLocation program) {
        return program == null ? item : item.with(new Icon(program, ""));
    }

    /** What that picture is a drawing of doing, as {@code cut}, or empty for one of anything else. */
    static String actionOf(@Nullable final IMenuPicture picture) {
        return picture instanceof Action action ? action.name() : picture instanceof Icon icon ? icon.doing() : "";
    }

    /** The program whose icon that picture is, or null for a picture that is none's. */
    @Nullable
    static ResourceLocation programOf(@Nullable final IMenuPicture picture) {
        return picture instanceof Icon icon ? icon.program() : null;
    }

    /** A drawing of something done, or of a place no program has an icon for, by its name: {@code cut}. */
    static IMenuPicture action(final String name) {
        return new Action(name, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                "textures/gui/action/frames_12/" + name + ".png"));
    }

    private static IMenuPicture program(final String path) {
        return new Icon(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path), "");
    }

    private static Map<TextKey, IMenuPicture> pictures() {
        final Map<TextKey, IMenuPicture> out = new HashMap<>();
        all(out, program("files"), FilesTexts.OPEN, DesktopTexts.OPEN, FilesTexts.NEW_FOLDER, DesktopTexts.FOLDER,
                FilesTexts.NEW_FOLDER_COMMAND);
        all(out, new Icon(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "trash"), "delete"),
                FilesTexts.DELETE, DesktopTexts.DELETE);
        all(out, program("trash"), DesktopTexts.UNINSTALL);
        all(out, program("media_player"), FilesTexts.PLAY, FilesTexts.ADD_TO_LIST);
        all(out, program("command_prompt"), FilesTexts.OPEN_IN);
        all(out, program("settings"), FilesTexts.PROPERTIES);
        all(out, program("this_pc"), DesktopTexts.PROPERTIES);
        all(out, program("paint"), DesktopTexts.PERSONALIZE);
        all(out, action("run"), FilesTexts.RUN);
        all(out, action("new"), FilesTexts.NEW, DesktopTexts.NEW);
        all(out, action("open_with"), FilesTexts.OPEN_WITH, DesktopTexts.OPEN_WITH, FilesTexts.CHOOSE_ANOTHER,
                DesktopTexts.CHOOSE_ANOTHER);
        all(out, action("cut"), FilesTexts.CUT);
        all(out, action("copy"), FilesTexts.COPY);
        all(out, action("path"), FilesTexts.COPY_AS_PATH);
        all(out, action("paste"), FilesTexts.PASTE);
        all(out, action("rename"), FilesTexts.RENAME, DesktopTexts.RENAME);
        all(out, action("display"), DesktopTexts.DISPLAY_SETTINGS);
        all(out, action("refresh"), FilesTexts.REFRESH, DesktopTexts.REFRESH);
        all(out, action("compress"), FilesTexts.EXTRACT_HERE, DesktopTexts.EXTRACT_HERE, FilesTexts.COMPRESS_TO,
                DesktopTexts.COMPRESS_TO);
        all(out, action("eject"), FilesTexts.EJECT);
        all(out, action("pin"), DesktopTexts.PIN, DesktopTexts.UNPIN);
        return Map.copyOf(out);
    }

    private static void all(final Map<TextKey, IMenuPicture> out, final IMenuPicture picture, final TextKey... said) {
        for (final TextKey key : said) {
            out.put(key, picture);
        }
    }

    /* Draws something made sixteen across in a square of any side, at a place that need not be whole. */
    private static void scaled(final GuiGraphics g, final float x, final float y, final float side,
                               final Runnable drawn) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(side / SIZE, side / SIZE, 1.0F);
        drawn.run();
        g.pose().popPose();
    }

    /** A program's icon, which the menu that shows it draws in its desktop's set, and what is done where it stands. */
    private record Icon(ResourceLocation program, String doing) implements IMenuPicture {

        @Override
        public void draw(final GuiGraphics g, final float x, final float y, final float side) {
            scaled(g, x, y, side, () -> ProgramIcons.draw(g, 0, 0, SIZE, SIZE, this.program, ""));
        }
    }

    /** A drawing of its own, of what it goes by. */
    private record Action(String name, ResourceLocation texture) implements IMenuPicture {

        @Override
        public void draw(final GuiGraphics g, final float x, final float y, final float side) {
            scaled(g, x, y, side, () -> Draw.blended(() -> g.blit(this.texture, 0, 0, 0.0F, 0.0F, SIZE, SIZE, SIZE,
                    SIZE)));
        }
    }
}
