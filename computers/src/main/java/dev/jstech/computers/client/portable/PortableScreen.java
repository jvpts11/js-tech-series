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
import dev.jstech.computers.portable.PortableBoot;
import dev.jstech.computers.portable.PortableDocking;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.computers.portable.Portables;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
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
 * room for it ({@link PortableStand}). Its screen is touched with the mouse, its buttons round the screen too
 * ({@link MobileFinger} says what each touch, slide and swipe does); the right button goes back; the Lock button
 * beside it locks it. It opens on what it was left showing, and its server hears what it shows, so its glass shows the
 * same wherever it is seen. The game goes on behind it, and it goes down when the device leaves the hand, or the dock
 * it is used in.
 */
public final class PortableScreen extends Screen {

    /* Where the device is: in the hand it was held up from, or in the dock it is used in. */
    private final Supplier<ItemStack> source;
    private final PortableModel model;
    private final PortableStand stand;
    private final MobileFinger finger;
    /* The device the screen was opened with, or null for one that had no id yet. */
    @Nullable
    private final UUID device;
    /* The game time it was held up at: a flat device answers that with its empty battery for a few seconds. */
    private final long heldUpAt;
    private List<MobileCanvas.Press> presses = List.of();
    /* What its server was last told it shows, so it is told again only when that changes. */
    private String told = "";

    /* How long a flat device held up shows its empty battery before its screen goes dark: three seconds. */
    private static final long FLAT_SHOWN = 60L;
    /* How often a device left held up is told again it was put down: two seconds. */
    private static final long RETELL = 40L;
    /* How often a gallery not known yet is asked for, in ticks. */
    private static final long ASK_GALLERY = 10L;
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
        this.stand = new PortableStand(model);
        this.finger = new MobileFinger(model, PortableFace.of(model));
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
        if (game.screen instanceof PortableScreen open && id.equals(open.device) || CameraAim.aims(id)
                || game.level == null) {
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

    /** Starts recording the screen of the device held up, its controls put away first; or ends it. */
    static void recordOrStop() {
        if (!(Minecraft.getInstance().screen instanceof PortableScreen open) || open.device == null) {
            return;
        }
        final MobileSession session = PortableViews.session(open.device);
        if (CameraVideos.of(open.device) != null) {
            CameraVideos.stop();
            return;
        }
        final Text refused = CameraVideos.screen(session, open.model, open.stand.windowWidth(),
                open.stand.windowHeight());
        if (refused.isEmpty()) {
            session.tap(MobileTap.BACK, PacketDistributor::sendToServer);
        } else {
            session.overlay().say(MobileTexts.say(refused));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Where the point {@code x} pixels across the device's screen is, across the window's GUI. */
    public double guiX(final double x) {
        return stand.viewX(x);
    }

    /** Where the point {@code y} pixels down the device's screen is, down the window's GUI. */
    public double guiY(final double y) {
        return stand.viewY(y);
    }

    /** The places that can be pressed on its screen, as it was last drawn, the topmost first. */
    public List<MobileCanvas.Press> presses() {
        return presses;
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
            session.alertsCame(view.alerts(), look().balloons());
        }
        stand.turn(PortableStand.turns(model, session, PortableViews.setup(id)));
        presses = stand.paint(g, stack, session, mouseX, mouseY, showsFlat(stack));
        if (id != null) {
            stand.filmed(g, id);
        }
        // Beside it, its Lock button, saying what it does under the pointer.
        if (PowerStrip.renderLock(g, stand.left(), stand.top(), mouseX, mouseY)) {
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
            MobileApps.tick(session, model, game.level.getGameTime());
            finger.tick(session, look());
        }
        if (session != null && device != null && game.level != null && model.cameraWidth() > 0
                && PortableApps.gallery(device) == null && game.level.getGameTime() % ASK_GALLERY == 0) {
            // A picture of its gallery may be its wallpaper, and its screen's recorder asks how much room there is.
            PacketDistributor.sendToServer(PortableActionPayload.of(device, PortableActionPayload.Action.GALLERY));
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
     * longer there to ask. The app stays open on it. A video of its screen ends there. One whose camera is aimed from
     * here on is held up still, and nobody is told anything.
     */
    @Override
    public void removed() {
        if (device != null && !CameraAim.aims(device)) {
            if (CameraVideos.of(device) != null) {
                CameraVideos.stop();
            }
            PortableViews.session(device).putDown(PacketDistributor::sendToServer);
            PacketDistributor.sendToServer(PortableActionPayload.of(device, PortableActionPayload.Action.PUT_DOWN));
        }
        super.removed();
    }

    @Override
    public boolean charTyped(final char letter, final int modifiers) {
        final MobileSession session = session(held());
        if (session != null && session.page() == MobilePage.LOCK) {
            session.pad().digit(session.device(), letter, PacketDistributor::sendToServer);
            return true;
        }
        if (session != null && MobileApps.typed(session, letter)) {
            PhoneSounds.key(session.device());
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
        if (PowerStrip.overLock(mouseX, mouseY, stand.left(), stand.top())) {
            session.lock(PacketDistributor::sendToServer);
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            session.tap(MobileTap.BACK, PacketDistributor::sendToServer);
            return true;
        }
        final MobileTap pressed = stand.buttonAt(mouseX, mouseY);
        if (pressed != null) {
            finger.button(session, look(), pressed);
            return true;
        }
        finger.down(session, presses, stand.screenX(mouseX), stand.screenY(mouseY));
        return true;
    }

    @Override
    public boolean mouseDragged(final double mouseX, final double mouseY, final int button, final double dragX,
                                final double dragY) {
        final MobileSession session = session(held());
        if (session != null) {
            finger.move(session, look(), stand.screenX(mouseX), stand.screenY(mouseY));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
        final MobileSession session = session(held());
        if (session != null) {
            finger.up(session, look(), presses, stand.screenX(mouseX), stand.screenY(mouseY));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX,
                                 final double scrollY) {
        final MobileSession session = session(held());
        if (session != null && scrollY != 0) {
            finger.wheel(session, scrollY > 0);
        }
        return true;
    }

    @Override
    public boolean keyPressed(final int keyCode, final int scanCode, final int modifiers) {
        final MobileSession session = session(held());
        if (session != null && keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            // Rubs out what is being typed, and only when nothing is goes back.
            final boolean rubbed = session.page() == MobilePage.LOCK ? session.pad().open()
                    && session.pad().entry().rub() : MobileApps.erased(session);
            if (!rubbed) {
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

    /* The device in the middle of the window, as large as it has room for. */
    @Override
    protected void init() {
        stand.fit(width, height, stand.sideways());
    }

    /* How its system draws its screens and what a slide does on them, as its settings have it now. */
    private IMobileLook look() {
        return IMobileLook.of(model.system(), PortableViews.setup(device).style());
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
