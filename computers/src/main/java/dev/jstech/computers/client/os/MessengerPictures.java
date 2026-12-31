/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.operation.payload.MessengerPicturePayload;
import dev.jstech.computers.os.fs.ColourPicture;
import dev.jstech.computers.os.fs.PixImage;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The pictures of the Messenger, on a computer and on a telephone alike: whose face, item or drawing stands beside each
 * name, and what was sent in the conversations. Each drawing is asked of the service once and kept as a texture until
 * the world is left.
 */
public final class MessengerPictures {

    /** The side of a drawing somebody is known by, in its own dots. */
    static final int SIDE = 24;

    private static final int ITEM_SIDE = 16;
    private static final Map<String, Drawn> KEPT = new HashMap<>();
    private static final Set<String> ASKED = new HashSet<>();

    private MessengerPictures() {
    }

    /** Asks the service for a picture: a drawing by its mark, or what came with a line of the conversation named. */
    @FunctionalInterface
    public interface IAsker {

        void ask(String room, String what);
    }

    /**
     * A picture as a texture.
     *
     * @param texture the texture, or null for one that did not read or is gone
     */
    public record Drawn(@Nullable ResourceLocation texture, int width, int height) {
    }

    /**
     * Hands {@code use} the drawing {@code what} is the mark of, or, with a conversation named, the picture that came
     * with its line numbered {@code what}; asked for the first time it is wanted, and handed over once it has come.
     */
    public static void with(final IAsker asker, final String room, final String what, final Consumer<Drawn> use) {
        final String known = room.isEmpty() ? what : room + "/" + what;
        final Drawn drawn = KEPT.get(known);
        if (drawn != null) {
            use.accept(drawn);
        } else if (ASKED.add(known)) {
            asker.ask(room, what);
        }
    }

    /** Draws what somebody is known by, {@code side} pixels a side: a player's face, an item, or a drawing. */
    public static void face(final GuiGraphics g, final IAsker asker, final String picture, final int x, final int y,
                            final int side) {
        if (picture.startsWith(MessengerBook.ITEM)) {
            final ResourceLocation id = ResourceLocation.tryParse(picture.substring(MessengerBook.ITEM.length()));
            if (id != null && BuiltInRegistries.ITEM.containsKey(id)) {
                item(g, new ItemStack(BuiltInRegistries.ITEM.get(id)), x, y, side);
                return;
            }
        }
        if (picture.startsWith(MessengerBook.DRAWING)) {
            final String mark = picture.substring(MessengerBook.DRAWING.length());
            with(asker, "", mark, drawn -> draw(g, drawn, x, y, side, side));
            if (KEPT.containsKey(mark)) {
                return;
            }
        }
        final String player = picture.startsWith(MessengerBook.SKIN) ? picture.substring(MessengerBook.SKIN.length())
                : picture;
        PlayerFaceRenderer.draw(g, skinOf(player), x, y, side);
    }

    /** Draws a picture into a box, whole. */
    public static void draw(final GuiGraphics g, final Drawn drawn, final int x, final int y, final int w,
                            final int h) {
        if (drawn.texture() != null) {
            g.blit(drawn.texture(), x, y, w, h, 0.0F, 0.0F, drawn.width(), drawn.height(), drawn.width(),
                    drawn.height());
        }
    }

    static void accept(final MessengerPicturePayload payload) {
        if (payload.content().isEmpty()) {
            // Still on its way to the server, most often: it may be asked for again.
            ASKED.remove(payload.known());
            return;
        }
        if (ColourPicture.is(payload.content())) {
            keep(payload.known(), PixImage.decode(payload.content()));
        } else {
            // A telephone's photograph, which the file only names: it comes from the server's store of recordings.
            PhotoToPaint.open(payload.content(), picture -> keep(payload.known(), picture));
        }
    }

    /** A drawing this player just made and nobody has seen yet, by its own text. */
    static Drawn own(final String content) {
        if (!KEPT.containsKey(content)) {
            keep(content, PixImage.decode(content));
        }
        return KEPT.get(content);
    }

    static void clear() {
        for (final Drawn drawn : KEPT.values()) {
            if (drawn.texture() != null) {
                Minecraft.getInstance().getTextureManager().release(drawn.texture());
            }
        }
        KEPT.clear();
        ASKED.clear();
    }

    /* An item in the box given it, drawn at its own size and brought to that. */
    private static void item(final GuiGraphics g, final ItemStack stack, final int x, final int y, final int side) {
        final float times = side / (float) ITEM_SIDE;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(times, times, 1.0F);
        DesktopItems.item(g, stack, 0, 0);
        g.pose().popPose();
    }

    /* The skin of a player who is in the world, or the one the game gives whoever it knows nothing of. */
    private static PlayerSkin skinOf(final String player) {
        final Minecraft minecraft = Minecraft.getInstance();
        final PlayerInfo info = minecraft.getConnection() == null ? null
                : minecraft.getConnection().getPlayerInfo(player);
        return info != null ? info.getSkin() : DefaultPlayerSkin.get(UUIDUtil.createOfflinePlayerUUID(player));
    }

    private static void keep(final String known, @Nullable final PixImage image) {
        if (image == null) {
            KEPT.put(known, new Drawn(null, 0, 0));
            return;
        }
        KEPT.put(known, new Drawn(PixTexture.of(image).id(), image.width(), image.height()));
    }
}
