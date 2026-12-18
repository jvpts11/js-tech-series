/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.blockentity.ChargingDockBlockEntity;
import dev.jstech.computers.client.monitor.PowerStrip;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableBoot;
import dev.jstech.computers.portable.PortableDocking;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.computers.portable.Portables;
import dev.jstech.core.text.GameText;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A portable held up (computers/docs/design/wireless.md): raised to the middle of the view over the blurred world,
 * its own face framing its screen, at the size the K0.10 pages gave its screen, smaller only where the window has no
 * room for it. Its screen is pressed with the mouse, its buttons round the screen too; a slide or a swipe lets its
 * lock go, a pull from the top brings its alerts, the right button goes back; the Lock button beside it locks it. It
 * opens on what it was left showing, and its server hears what it shows, so its glass shows the same wherever it is
 * seen. The game goes on behind it, and it goes down when the device leaves the hand, or the dock it is used in.
 */
public final class PortableScreen extends Screen {

    /* Where the device is: in the hand it was held up from, or in the dock it is used in. */
    private final Supplier<ItemStack> source;
    private final PortableModel model;
    private final PortableFace face;
    private final IMobileLook look;
    /* The device the screen was opened with, or null for one that had no id yet. */
    @Nullable
    private final UUID device;
    /* The game time it was held up at: a flat device answers that with its empty battery for a few seconds. */
    private final long heldUpAt;
    private int left;
    private int top;
    private float scale = 1.0F;
    private List<MobileCanvas.Press> presses = List.of();
    /* Where the button went down, in the screen's own pixels; NaN while it is up. */
    private double pressX = Double.NaN;
    private double pressY = Double.NaN;
    /* What its server was last told it shows, so it is told again only when that changes. */
    private String told = "";

    /* The room kept round the face, in the GUI's pixels. */
    private static final int MARGIN = 8;
    /* A press that moves less than this is a tap, more a slide, a swipe or a pull. */
    private static final double TAP_SLOP = 4.0;
    /* How far a slide or a swipe goes, of the screen's width or height, before the lock lets go. */
    private static final float LETS_GO = 0.85F;
    private static final float SLIDE_SPAN = 0.7F;
    private static final float SWIPE_SPAN = 0.35F;
    private static final float PULL = 0.2F;
    private static final int EDGE = 16;
    /* How long a flat device held up shows its empty battery before its screen goes dark: three seconds. */
    private static final long FLAT_SHOWN = 60L;
    /* How often a device left held up is told again it was put down: two seconds. */
    private static final long RETELL = 40L;
    /* When each device left held up was last told it was put down, by the game's clock. */
    private static final Map<UUID, Long> PUT_DOWN_TOLD = new HashMap<>();

    public PortableScreen(final InteractionHand hand, final PortableModel model) {
        this(() -> {
            final Minecraft game = Minecraft.getInstance();
            return game.player == null ? ItemStack.EMPTY : game.player.getItemInHand(hand);
        }, model);
    }

    /*
     * Held up from {@code source}: it shows what it was left showing, as its server keeps it, and its server is told
     * its screen is up.
     */
    private PortableScreen(final Supplier<ItemStack> source, final PortableModel model) {
        super(Component.empty());
        this.source = source;
        this.model = model;
        this.face = PortableFace.of(model);
        this.look = IMobileLook.of(model.system());
        final ItemStack stack = held();
        final UUID id = Portables.id(stack);
        this.device = id;
        final Minecraft game = Minecraft.getInstance();
        this.heldUpAt = game.level == null ? 0L : game.level.getGameTime();
        if (id != null) {
            final PortableViewPayload view = PortableViews.of(id);
            final MobileSession session = PortableViews.session(id);
            session.raised(view == null ? List.of() : view.alerts(), Portables.shown(stack));
            told = session.shownName();
            PacketDistributor.sendToServer(PortableActionPayload.of(id, PortableActionPayload.Action.RAISED));
        }
    }

    /**
     * A device carried that its server keeps held up, with no screen of it up on the player's game, as after a return
     * to the world: its server is told it was put down, at most once every two seconds.
     */
    public static void putDownIfLeft(final ItemStack stack) {
        final UUID id = Portables.id(stack);
        if (id == null || Portables.shown(stack).closedAt() != PortableShown.HELD_UP) {
            return;
        }
        final Minecraft game = Minecraft.getInstance();
        if (game.screen instanceof PortableScreen open && id.equals(open.device) || game.level == null) {
            return;
        }
        final long now = game.level.getGameTime();
        final Long told = PUT_DOWN_TOLD.get(id);
        if (told != null && now - told < RETELL) {
            return;
        }
        PUT_DOWN_TOLD.put(id, now);
        PacketDistributor.sendToServer(PortableActionPayload.of(id, PortableActionPayload.Action.PUT_DOWN));
    }

    /**
     * The device standing in the dock at {@code dock}, used where it stands, still charging; null when the dock holds
     * none.
     */
    @Nullable
    public static PortableScreen docked(final BlockPos dock) {
        final ItemStack stack = dockStack(dock);
        return stack.getItem() instanceof PortableItem item ? new PortableScreen(() -> dockStack(dock), item.model())
                : null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Where the point {@code x} pixels across the device's screen is, across the window's GUI. */
    public double guiX(final double x) {
        return left + (face.screenX() + x) * scale;
    }

    /** Where the point {@code y} pixels down the device's screen is, down the window's GUI. */
    public double guiY(final double y) {
        return top + (face.screenY() + y) * scale;
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        final ItemStack stack = held();
        if (stack.isEmpty()) {
            return;
        }
        final MobileSession session = session(stack);
        final UUID id = Portables.id(stack);
        final PortableViewPayload view = id == null ? null : PortableViews.of(id);
        if (session != null && view != null) {
            session.alertsCame(view.alerts(), look.balloons());
        }
        g.pose().pushPose();
        g.pose().translate(left, top, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.pose().pushPose();
        g.pose().translate(face.screenX(), face.screenY(), 0.0F);
        if (showsFlat(stack)) {
            MobileDisplay.flat(g, model);
            presses = List.of();
        } else {
            presses = MobileDisplay.paint(g, stack, model, session, screenX(mouseX), screenY(mouseY));
        }
        g.pose().popPose();
        g.blit(MobileArt.face(model), 0, 0, face.width(), face.height(), 0.0F, 0.0F, face.width() * 2,
                face.height() * 2, face.width() * 2, face.height() * 2);
        g.pose().popPose();
        // Beside it, its Lock button, saying what it does under the pointer.
        if (PowerStrip.renderLock(g, left, top, mouseX, mouseY)) {
            g.renderTooltip(font, GameText.component(model.kind().lockWord()), mouseX, mouseY);
        }
    }

    @Override
    public void tick() {
        final ItemStack stack = held();
        if (stack.isEmpty()) {
            onClose();
            return;
        }
        final MobileSession session = session(stack);
        final Minecraft game = Minecraft.getInstance();
        if (session != null && game.level != null && ready(stack)) {
            MobileApps.tick(session, game.level.getGameTime());
        }
        // Its server hears what it shows now, which its glass shows wherever it is seen.
        if (session != null && device != null && !session.shownName().equals(told)) {
            told = session.shownName();
            PacketDistributor.sendToServer(PortableActionPayload.named(device, PortableActionPayload.Action.SHOWN,
                    told));
        }
    }

    /*
     * Put down with an app open, the Messenger is told the player has gone, and its server that its screen is closed,
     * which its auto-lock counts from: by the device the screen was opened with, as one that left the hand is no
     * longer there to ask. The app stays open on it.
     */
    @Override
    public void removed() {
        if (device != null) {
            PortableViews.session(device).putDown(PacketDistributor::sendToServer);
            PacketDistributor.sendToServer(PortableActionPayload.of(device, PortableActionPayload.Action.PUT_DOWN));
        }
        super.removed();
    }

    @Override
    public boolean charTyped(final char letter, final int modifiers) {
        final MobileSession session = session(held());
        if (session != null && MobileApps.typed(session, letter)) {
            return true;
        }
        return super.charTyped(letter, modifiers);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        final ItemStack stack = held();
        final MobileSession session = session(stack);
        if (session == null || !ready(stack)) {
            return true;
        }
        if (PowerStrip.overLock(mouseX, mouseY, left, top)) {
            session.lock(PacketDistributor::sendToServer);
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            session.tap(MobileTap.BACK, PacketDistributor::sendToServer);
            return true;
        }
        final MobileTap pressed = face.buttonAt((mouseX - left) / scale, (mouseY - top) / scale);
        if (pressed != null) {
            session.tap(pressed, PacketDistributor::sendToServer);
            return true;
        }
        pressX = screenX(mouseX);
        pressY = screenY(mouseY);
        return true;
    }

    @Override
    public boolean mouseDragged(final double mouseX, final double mouseY, final int button, final double dragX,
                                final double dragY) {
        final MobileSession session = session(held());
        if (session == null || Double.isNaN(pressX) || session.page() != MobilePage.LOCK) {
            return true;
        }
        switch (look.unlock()) {
            case SLIDE -> session.slideTo((float) ((screenX(mouseX) - pressX) / (model.screenWidth() * SLIDE_SPAN)));
            case SWIPE_UP -> session.slideTo((float) ((pressY - screenY(mouseY))
                    / (model.screenHeight() * SWIPE_SPAN)));
            case TAP -> {
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
        final MobileSession session = session(held());
        if (session == null || Double.isNaN(pressX)) {
            return true;
        }
        final double dx = screenX(mouseX) - pressX;
        final double dy = screenY(mouseY) - pressY;
        if (Math.abs(dx) < TAP_SLOP && Math.abs(dy) < TAP_SLOP) {
            for (final MobileCanvas.Press press : presses) {
                if (press.has(pressX, pressY)) {
                    session.pressing(press);
                    session.tap(press.tap(), PacketDistributor::sendToServer);
                    break;
                }
            }
        } else {
            gesture(session, dy);
        }
        session.slideTo(0.0F);
        pressX = Double.NaN;
        pressY = Double.NaN;
        return true;
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX,
                                 final double scrollY) {
        final MobileSession session = session(held());
        if (session == null || scrollY == 0) {
            return true;
        }
        // The wheel brings the map nearer or takes it further, moves the browser's page, and elsewhere scrolls a list.
        if (session.page() == MobilePage.APP && session.app() == MobileApp.MAPS) {
            session.apps().zoom(scrollY > 0);
        } else if (session.page() == MobilePage.APP && session.app() == MobileApp.BROWSER) {
            session.browser().scroll(scrollY < 0);
        } else {
            session.scrollBy(scrollY > 0 ? -1 : 1);
        }
        return true;
    }

    @Override
    public boolean keyPressed(final int keyCode, final int scanCode, final int modifiers) {
        final MobileSession session = session(held());
        if (session != null && keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            // Rubs out what is being typed, and only when nothing is goes back.
            if (!MobileApps.erased(session)) {
                session.tap(MobileTap.BACK, PacketDistributor::sendToServer);
            }
            return true;
        }
        if (session != null && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)
                && MobileApps.entered(session)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    /* The face fitted to the window, at its own size where there is room and smaller where there is not. */
    @Override
    protected void init() {
        scale = Math.min(1.0F, Math.min((float) (width - 2 * MARGIN) / face.width(),
                (float) (height - 2 * MARGIN) / face.height()));
        left = Math.round((width - face.width() * scale) / 2.0F);
        top = Math.round((height - face.height() * scale) / 2.0F);
    }

    /* What a slide, a swipe or a pull ending {@code dy} below where it started does on the page. */
    private void gesture(final MobileSession session, final double dy) {
        final double tall = model.screenHeight();
        if (session.page() == MobilePage.LOCK) {
            if (session.slide() >= LETS_GO) {
                session.tap(MobileTap.UNLOCK, PacketDistributor::sendToServer);
            }
        } else if (look.pullsAlerts() && pressY < EDGE && dy > tall * PULL) {
            session.tap(MobileTap.ALERTS, PacketDistributor::sendToServer);
        } else if (session.page() == MobilePage.ALERTS && dy < -tall * PULL) {
            session.tap(MobileTap.BACK, PacketDistributor::sendToServer);
        } else if (!face.hasHomeButton() && pressY > tall - EDGE && dy < -tall * PULL) {
            // A swipe up from the foot is the way home of a device with no home button, as the qPhone X's.
            session.tap(MobileTap.HOME, PacketDistributor::sendToServer);
        }
    }

    /* Whether the device, held up with nothing in its battery, still answers that with its empty battery. */
    private boolean showsFlat(final ItemStack stack) {
        final Minecraft game = Minecraft.getInstance();
        return !Portables.isOn(stack) && Portables.battery(stack, model) <= 0 && game.level != null
                && game.level.getGameTime() - heldUpAt < FLAT_SHOWN;
    }

    /* The device's system, when it has an id and is in the hand. */
    @Nullable
    private static MobileSession session(final ItemStack stack) {
        final UUID id = Portables.id(stack);
        return stack.isEmpty() || id == null ? null : PortableViews.session(id);
    }

    /* Whether the device has finished its start and shows its system. */
    private static boolean ready(final ItemStack stack) {
        final Minecraft game = Minecraft.getInstance();
        final long now = game.level == null ? 0L : game.level.getGameTime();
        return PortableBoot.stage(Portables.onSince(stack), now) == PortableBoot.Stage.READY;
    }

    /* The pointer across the screen, in the screen's own pixels. */
    private double screenX(final double mouseX) {
        return (mouseX - left) / scale - face.screenX();
    }

    private double screenY(final double mouseY) {
        return (mouseY - top) / scale - face.screenY();
    }

    /* The device of this model still where it was held up from; empty once it is gone from there. */
    private ItemStack held() {
        final ItemStack stack = source.get();
        return stack.getItem() instanceof PortableItem item && item.model() == model ? stack : ItemStack.EMPTY;
    }

    /* The device standing in the dock at {@code dock}, while its player stands near; else an empty stack. */
    private static ItemStack dockStack(final BlockPos dock) {
        final Minecraft game = Minecraft.getInstance();
        if (game.level == null || game.player == null
                || game.player.blockPosition().distSqr(dock) > PortableDocking.REACH * PortableDocking.REACH
                || !(game.level.getBlockEntity(dock) instanceof ChargingDockBlockEntity held)) {
            return ItemStack.EMPTY;
        }
        return held.held();
    }
}
