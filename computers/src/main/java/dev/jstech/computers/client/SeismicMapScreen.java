/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.seismic.SeismicMapData;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * A Seismic Map read (computers/docs/design/servers-and-racks.md): its parchment as large as the screen allows, the x
 * along its foot, the title it was printed with and the ores it shows under it.
 */
@TextHolder
public final class SeismicMapScreen extends Screen {

    private final SeismicMapData map;

    static final TextKey SHOWS = TextKey.of("jsc.seismic_map.shows", "%s at %s %s %s");
    static final TextKey AND_NEAR = TextKey.of("jsc.seismic_map.and_near", "%s; %s near");
    static final TextKey NO_ORE = TextKey.of("jsc.seismic_map.no_ore", "no ore in this band");
    private static final int TITLE_GAP = 6;
    private static final int TICKS = 3;

    public SeismicMapScreen(final SeismicMapData map) {
        super(Component.literal(map.title()));
        this.map = map;
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        final SeismicMapPicture.Colours c = SeismicMapPicture.colours();
        final int words = 3 * font.lineHeight + 2 * TITLE_GAP;
        final int outer = Math.max(64, Math.min(width - 40, height - 40 - words));
        final int left = (width - outer) / 2;
        final int top = (height - outer - words) / 2;
        // The picture carries its parchment and sheet; the map itself sits two bands in.
        final int texture = SeismicMapPicture.size(map.side());
        g.blit(SeismicMapPicture.of(map), left, top, outer, outer, 0, 0, texture, texture, texture, texture);
        final int inset = outer * 2 * SeismicMapPicture.band(map.side()) / texture;
        final int px = left + inset;
        final int py = top + inset;
        final int size = outer - 2 * inset;
        for (int t = 0; t < TICKS; t++) {
            final String label = String.format(Locale.ROOT, "%,d", map.x0() + t * map.side() / 2);
            final int at = px + t * size / 2 - Texts.smallWidth(font, label) / 2;
            Texts.small(g, font, label, at, py + size + 1, c.ink());
        }
        final int under = top + outer + TITLE_GAP;
        Texts.scaled(g, font, map.title(), left, under, 4F / 3F, c.title());
        Draw.text(g, font, Texts.clip(font, shows(), width - left), left, under + font.lineHeight + TITLE_GAP * 2,
                c.subtitle());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /* The deepest ore it shows with where, and the others near it. */
    private String shows() {
        final List<String> names = new ArrayList<>();
        for (final String kind : map.kinds()) {
            final ResourceLocation key = ResourceLocation.tryParse(kind);
            names.add(key == null || !BuiltInRegistries.BLOCK.containsKey(key) ? kind
                    : BuiltInRegistries.BLOCK.get(key).getName().getString().toLowerCase(Locale.ROOT));
        }
        if (names.isEmpty()) {
            return GameText.resolve(NO_ORE);
        }
        final int[] at = firstCell(0);
        final String first = GameText.resolve(SHOWS.with(names.getFirst(), String.format(Locale.ROOT, "%,d", at[0]),
                (map.yLow() + map.yHigh()) / 2, at[1]));
        return names.size() == 1 ? first : GameText.resolve(AND_NEAR.with(first,
                String.join(", ", names.subList(1, names.size()))));
    }

    /* Where the middle of ore kind {@code kind}'s cells lies, in world x and z. */
    private int[] firstCell(final int kind) {
        long sx = 0;
        long sz = 0;
        int count = 0;
        for (int dz = 0; dz < map.side(); dz++) {
            for (int dx = 0; dx < map.side(); dx++) {
                if (map.kindAt(dx, dz) == kind) {
                    sx += dx;
                    sz += dz;
                    count++;
                }
            }
        }
        return count == 0 ? new int[] {map.x0(), map.z0()}
                : new int[] {map.x0() + (int) (sx / count), map.z0() + (int) (sz / count)};
    }
}
