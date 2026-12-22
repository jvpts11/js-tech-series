/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableBoot;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.Portables;
import dev.jstech.core.client.gui.component.Draw;
import java.util.UUID;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Aiming a portable's camera (computers/docs/design/wireless.md): the device stays held up in the middle of the view
 * while the mouse turns the player and the keys walk them, as with nothing in the way, so a picture is composed and a
 * video is taken on the move. The left button is the shutter; the right one, or Escape, gives the mouse back to the
 * device's screen. It ends when the device leaves the hand or another screen opens, a video being taken kept.
 */
public final class CameraAim {

    private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "camera_aim");
    private static final int UNDER = 4;

    @Nullable
    private static Aimed aimed;

    private CameraAim() {
    }

    /** Hands the buses what this answers, once, as the game starts. */
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerAboveAll(LAYER, CameraAim::draw));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> tick());
        NeoForge.EVENT_BUS.addListener(InputEvent.InteractionKeyMappingTriggered.class, CameraAim::pressed);
        NeoForge.EVENT_BUS.addListener(InputEvent.MouseScrollingEvent.class, event -> {
            // The wheel would change what is in the hand, and put the device away.
            if (aiming()) {
                event.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, CameraAim::opening);
        NeoForge.EVENT_BUS.addListener(RenderHandEvent.class, event -> {
            if (aiming()) {
                event.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener(RenderGuiLayerEvent.Pre.class, event -> {
            if (aiming() && event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
                event.setCanceled(true);
            }
        });
    }

    /** Whether the player is aiming a device's camera now. */
    static boolean aiming() {
        return aimed != null && Minecraft.getInstance().screen == null;
    }

    /** Whether {@code device} is the one aimed, which its server keeps as held up. */
    static boolean aims(final UUID device) {
        return aimed != null && aimed.device.equals(device);
    }

    /**
     * Aims the camera of {@code device}, whose screen is open: the mouse goes back to the view. One used in its dock
     * is in no hand to aim it with, and stays as it is.
     */
    static void aim(final UUID device, final PortableModel model) {
        final Minecraft game = Minecraft.getInstance();
        for (final InteractionHand hand : InteractionHand.values()) {
            if (game.player != null && device.equals(Portables.id(game.player.getItemInHand(hand)))) {
                aimed = new Aimed(hand, model, device, new PortableStand(model));
                game.setScreen(null);
                return;
            }
        }
    }

    /** Lets it go, as the player leaves the world. */
    static void clear() {
        aimed = null;
    }

    private static void draw(final GuiGraphics g, final DeltaTracker delta) {
        final Aimed now = aimed;
        final Minecraft game = Minecraft.getInstance();
        if (now == null || game.screen != null || game.options.hideGui) {
            return;
        }
        final ItemStack stack = now.held();
        if (stack.isEmpty()) {
            return;
        }
        final MobileSession session = PortableViews.session(now.device);
        now.stand.fit(g.guiWidth(), g.guiHeight(), false);
        now.stand.paint(g, stack, session, -1.0, -1.0, false);
        now.stand.filmed(g, now.device);
        final boolean filming = CameraVideos.of(now.device) != null;
        final String what = MobileTexts.say(filming ? CameraTexts.AIM_STOP : session.camera().mode()
                == CameraState.Mode.PHOTO ? CameraTexts.AIM_PHOTO : CameraTexts.AIM_FILM);
        final String back = MobileTexts.say(CameraTexts.AIM_BACK);
        final int width = g.guiWidth();
        final int x = Math.min(width - Math.max(game.font.width(what), game.font.width(back)) - UNDER,
                width / 2 + PortableFace.of(now.model).width() / 2 + UNDER);
        final int y = now.stand.foot() - 2 * (game.font.lineHeight + 2);
        // Over the world itself, so with the shadow words on the game's HUD have.
        Draw.text(g, game.font, Component.literal(what), x, y, MobileParts.colours().white(), true);
        Draw.text(g, game.font, Component.literal(back), x, y + game.font.lineHeight + 2,
                MobileParts.colours().white(), true);
    }

    private static void tick() {
        final Aimed now = aimed;
        final Minecraft game = Minecraft.getInstance();
        if (now == null) {
            return;
        }
        final MobileSession session = PortableViews.session(now.device);
        final ItemStack stack = now.held();
        final boolean on = !stack.isEmpty() && game.level != null
                && PortableBoot.stage(Portables.onSince(stack), game.level.getGameTime()) == PortableBoot.Stage.READY
                && session.page() == MobilePage.APP && session.app() == MobileApp.CAMERA;
        if (!on || game.screen != null) {
            // Gone from the hand, switched off, or another screen over it: it is put down, its video kept.
            CameraVideos.stop();
            aimed = null;
            if (!(game.screen instanceof PortableScreen)) {
                PacketDistributor.sendToServer(PortableActionPayload.of(now.device,
                        PortableActionPayload.Action.PUT_DOWN));
            }
            return;
        }
        MobileApps.tick(session, now.model, game.level.getGameTime());
    }

    /* The left button takes the picture, or starts and stops the video; the right one gives the mouse back. */
    private static void pressed(final InputEvent.InteractionKeyMappingTriggered event) {
        final Aimed now = aimed;
        if (now == null || !aiming()) {
            return;
        }
        event.setSwingHand(false);
        event.setCanceled(true);
        if (event.isAttack()) {
            CameraAppView.shutter(PortableViews.session(now.device), now.model);
        } else if (event.isUseItem()) {
            back(now);
        }
    }

    /* Escape gives the mouse back to the device, not the game's menu; its screen opens in the menu's place. */
    private static void opening(final ScreenEvent.Opening event) {
        final Aimed now = aimed;
        if (now != null && event.getNewScreen() instanceof PauseScreen && !now.held().isEmpty()
                && Minecraft.getInstance().isWindowActive()) {
            aimed = null;
            event.setNewScreen(new PortableScreen(now.hand, now.model));
        }
    }

    private static void back(final Aimed now) {
        aimed = null;
        Minecraft.getInstance().setScreen(new PortableScreen(now.hand, now.model));
    }

    /* A device aimed: the hand it is in, and where it stands in the view. */
    private record Aimed(InteractionHand hand, PortableModel model, UUID device, PortableStand stand) {

        /* The device while it is still in that hand; empty once it is not. */
        private ItemStack held() {
            final Minecraft game = Minecraft.getInstance();
            final ItemStack stack = game.player == null ? ItemStack.EMPTY : game.player.getItemInHand(hand);
            return stack.getItem() instanceof PortableItem && device.equals(Portables.id(stack)) ? stack
                    : ItemStack.EMPTY;
        }
    }
}
