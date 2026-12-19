/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.IsmsDatabaseLayout;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * The design of a player's table in the studio (computers/docs/design/databases.md), as Midsoft's table designer
 * shows one: its columns with their types, whether each takes no value and where it comes from (the items' own for a
 * table of items, or added by the player), then the table's properties.
 */
final class IsmsTableDesign {

    /* The columns of the grid, from its left: the key, the name, the type, nulls, where it comes from. */
    private static final int[] COLUMNS = {0, 10, 96, 150, 196};
    private static final int CHECK = 6;

    private IsmsTableDesign() {
    }

    /** Draws the design of {@code table} in the box from {@code x, top}, {@code w} wide, down to {@code bottom}. */
    static void render(final GuiGraphics g, final Font font, final IsmsLook.Colours c,
                       @Nullable final IsmsSchemaPayload.DbTable table, final int x, final int top, final int w,
                       final int bottom) {
        g.fill(x, top, x + w, bottom, c.panel());
        if (table == null) {
            Draw.text(g, font, GameText.resolve(IsmsTexts.DESIGN_GONE), x + 4, top + 4, c.dim(), c.panel());
            return;
        }
        final int row = IsmsDatabaseLayout.ROW_H;
        final int gridX = x + 4;
        final int gridW = w - 8;
        int y = top + 4;
        final int rows = table.columns().size();
        g.fill(gridX, y, gridX + gridW, y + (rows + 1) * row + 1, c.window());
        Draw.outline(g, gridX, y, gridW, (rows + 1) * row + 1, c.edge());
        g.fill(gridX + 1, y + 1, gridX + gridW - 1, y + row, c.head());
        final List<TextKey> heads = List.of(IsmsTexts.COLUMN_NAME, IsmsTexts.DATA_TYPE, IsmsTexts.ALLOW_NULLS,
                IsmsTexts.COMES_FROM);
        for (int col = 0; col < heads.size(); col++) {
            text(g, font, c, GameText.resolve(heads.get(col)), gridX + COLUMNS[col + 1] + 2, y + 1,
                    right(gridX, gridW, col + 1), c.headText(), c.head());
        }
        for (int r = 0; r < rows; r++) {
            final int ry = y + (r + 1) * row + 1;
            final String flags = r < table.flags().size() ? table.flags().get(r) : "";
            final boolean own = !table.items() || r >= 2;
            if (flags.contains(IsmsSchemaPayload.DbTable.KEY)) {
                // The key: a small key's head and blade.
                g.fill(gridX + 2, ry + 2, gridX + 5, ry + 5, c.warn());
                g.fill(gridX + 5, ry + 3, gridX + 9, ry + 4, c.warn());
            }
            text(g, font, c, table.columns().get(r), gridX + COLUMNS[1] + 2, ry, right(gridX, gridW, 1), c.text(),
                    c.window());
            text(g, font, c, r < table.types().size() ? table.types().get(r) : "", gridX + COLUMNS[2] + 2, ry,
                    right(gridX, gridW, 2), c.text(), c.window());
            final int bx = gridX + COLUMNS[3] + 4;
            Draw.outline(g, bx, ry + 1, CHECK, CHECK, c.edge());
            if (!flags.contains(IsmsSchemaPayload.DbTable.NOT_NULL)) {
                g.fill(bx + 2, ry + 3, bx + CHECK - 2, ry + CHECK - 1, c.text());
            }
            text(g, font, c, GameText.resolve(own && table.items() ? IsmsTexts.ADDED_BY_PLAYER : table.items()
                    ? IsmsTexts.FROM_ITEMS : IsmsTexts.ADDED_BY_PLAYER), gridX + COLUMNS[4] + 2, ry,
                    right(gridX, gridW, 4), own ? c.good() : c.dim(), c.window());
        }
        y += (rows + 1) * row + 6;
        Draw.text(g, font, GameText.resolve(IsmsTexts.TABLE_PROPERTIES), gridX, y, c.text(), c.panel());
        y += row + 1;
        property(g, font, c, IsmsTexts.HOLDS_ITEMS_FACT, GameText.resolve(table.items() ? IsmsTexts.HOLDS_ITEMS_YES
                : IsmsTexts.NO), gridX, y, gridW);
        property(g, font, c, IsmsTexts.ROWS_FACT, String.format(Locale.ROOT, "%,d", table.rows()), gridX, y + row,
                gridW);
        property(g, font, c, IsmsTexts.KEPT_IN_MEMORY, GameText.resolve(IsmsTexts.KEPT_IN_MEMORY_VALUE.with(
                String.format(Locale.ROOT, "%,d", table.rows()))), gridX, y + row * 2, gridW);
        property(g, font, c, IsmsTexts.TRIGGERS, table.triggers().isEmpty() ? "-" : String.join(", ",
                table.triggers()), gridX, y + row * 3, gridW);
    }

    private static int right(final int gridX, final int gridW, final int col) {
        return col + 1 < COLUMNS.length ? gridX + COLUMNS[col + 1] : gridX + gridW - 2;
    }

    private static void property(final GuiGraphics g, final Font font, final IsmsLook.Colours c,
                                 final TextKey name, final String value, final int x, final int y, final int w) {
        Draw.text(g, font, GameText.resolve(name), x, y, c.dim(), c.panel());
        Draw.text(g, font, Texts.clip(font, value, w - IsmsDatabaseLayout.FACT_W), x + IsmsDatabaseLayout.FACT_W, y,
                c.text(), c.panel());
    }

    private static void text(final GuiGraphics g, final Font font, final IsmsLook.Colours c, final String value,
                             final int x, final int y, final int right, final int colour, final int ground) {
        Draw.text(g, font, Texts.clip(font, value, Math.max(0, right - x - 2)), x, y, colour, ground);
    }
}
