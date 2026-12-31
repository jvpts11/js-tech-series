/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.PortableBoot;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.Portables;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A portable in use, wherever its player has it in front of them: held up over the world, or on the screen of a
 * computer that shows it. It stands in the place it is given, is worked with the mouse and the keys, opens on what it
 * was left showing, and tells its server what it shows, so its glass shows the same wherever it is seen.
 */
final class PhoneInUse {

    private final PortableModel model;
    /* The device it began with, or null for one that had no id yet. */
    @Nullable
    private final UUID device;
    private final PortableStand stand;
    private final MobileFinger finger;
    private List<MobileCanvas.Press> presses = List.of();
    /* What its server was last told it shows, so it is told again only when that changes. */
    private String told = "";

    /* How often a gallery not known yet is asked for, in ticks. */
    private static final long ASK_GALLERY = 10L;

    /** The device in {@code stack}, of {@code model}, taken up now: its server is told its screen is up. */
    PhoneInUse(final PortableModel model, final ItemStack stack) {
        this.model = model;
        this.device = Portables.id(stack);
        this.stand = new PortableStand(model);
        this.finger = new MobileFinger(model, PortableFace.of(model));
        if (this.device != null) {
            final PortableViewPayload view = PortableViews.of(this.device);
            final MobileSession session = PortableViews.session(this.device);
            session.raised(view == null ? List.of() : view.alerts(), Portables.shown(stack));
            this.told = session.shownName();
            send(PortableActionPayload.of(this.device, PortableActionPayload.Action.RAISED));
        }
    }

    PortableModel model() {
        return this.model;
    }

    @Nullable
    UUID device() {
        return this.device;
    }

    PortableStand stand() {
        return this.stand;
    }

    /** The places that can be pressed on its screen, as it was last drawn, the topmost first. */
    List<MobileCanvas.Press> presses() {
        return this.presses;
    }

    /** Draws it where it stands, its empty battery when {@code flat}, the pointer at {@code (mouseX, mouseY)}. */
    void paint(final GuiGraphics g, final ItemStack stack, final double mouseX, final double mouseY,
               final boolean flat) {
        final MobileSession session = session(stack);
        final UUID id = Portables.id(stack);
        final PortableViewPayload view = id == null ? null : PortableViews.of(id);
        if (session != null && view != null) {
            session.alertsCame(view.alerts(), this.look().balloons());
        }
        this.stand.turn(PortableStand.turns(this.model, session, PortableViews.setup(id)));
        this.presses = this.stand.paint(g, stack, session, mouseX, mouseY, flat);
    }

    /** A tick with it in front of its player. */
    void tick(final ItemStack stack) {
        final MobileSession session = session(stack);
        final Minecraft game = Minecraft.getInstance();
        if (session == null || game.level == null) {
            return;
        }
        final long now = game.level.getGameTime();
        if (ready(stack)) {
            MobileApps.tick(session, this.model, now);
            this.finger.tick(session, this.look());
        }
        if (this.device == null) {
            return;
        }
        if (this.model.cameraWidth() > 0 && PortableApps.gallery(this.device) == null && now % ASK_GALLERY == 0) {
            // A picture of its gallery may be its wallpaper, and its screen's recorder asks how much room there is.
            send(PortableActionPayload.of(this.device, PortableActionPayload.Action.GALLERY));
        }
        // Its server hears what it shows now, which its glass shows wherever it is seen.
        if (!session.shownName().equals(this.told)) {
            this.told = session.shownName();
            send(PortableActionPayload.named(this.device, PortableActionPayload.Action.SHOWN, this.told));
        }
    }

    /**
     * Put down with an app open, the Messenger is told the player has gone, and its server that its screen is closed,
     * which its auto-lock counts from. The app stays open on it. A video of its screen ends there.
     */
    void putDown() {
        if (this.device == null) {
            return;
        }
        if (CameraVideos.of(this.device) != null) {
            CameraVideos.stop();
        }
        PortableViews.session(this.device).putDown(PhoneInUse::send);
        send(PortableActionPayload.of(this.device, PortableActionPayload.Action.PUT_DOWN));
    }

    /** A letter typed; false when nothing on it takes one. */
    boolean typed(final ItemStack stack, final char letter) {
        final MobileSession session = session(stack);
        if (session != null && session.page() == MobilePage.LOCK) {
            session.pad().digit(session.device(), letter, PhoneInUse::send);
            return true;
        }
        if (session != null && MobileApps.typed(session, letter)) {
            PhoneSounds.key(session.device());
            return true;
        }
        return false;
    }

    /** Backspace rubs out what is being typed, and only when nothing is goes back; Enter ends what is typed. */
    boolean key(final ItemStack stack, final int keyCode) {
        final MobileSession session = session(stack);
        if (session == null) {
            return false;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            final boolean rubbed = session.page() == MobilePage.LOCK ? session.pad().open()
                    && session.pad().entry().rub() : MobileApps.erased(session);
            if (!rubbed) {
                session.tap(MobileTap.BACK, PhoneInUse::send);
            }
            return true;
        }
        return (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) && MobileApps.entered(session);
    }

    /** The mouse pressed at {@code (x, y)}: the right button goes back, the left is a finger on its glass. */
    void press(final ItemStack stack, final double x, final double y, final int button) {
        final MobileSession session = session(stack);
        if (session == null || !ready(stack)) {
            return;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            session.tap(MobileTap.BACK, PhoneInUse::send);
            return;
        }
        final MobileTap pressed = this.stand.buttonAt(x, y);
        if (pressed != null) {
            this.finger.button(session, this.look(), pressed);
            return;
        }
        this.finger.down(session, this.presses, this.stand.screenX(x), this.stand.screenY(y));
    }

    void drag(final ItemStack stack, final double x, final double y) {
        final MobileSession session = session(stack);
        if (session != null) {
            this.finger.move(session, this.look(), this.stand.screenX(x), this.stand.screenY(y));
        }
    }

    void release(final ItemStack stack, final double x, final double y) {
        final MobileSession session = session(stack);
        if (session != null) {
            this.finger.up(session, this.look(), this.presses, this.stand.screenX(x), this.stand.screenY(y));
        }
    }

    void wheel(final ItemStack stack, final boolean up) {
        final MobileSession session = session(stack);
        if (session != null) {
            this.finger.wheel(session, up);
        }
    }

    /** Its lock button. */
    void lock(final ItemStack stack) {
        final MobileSession session = session(stack);
        if (session != null && ready(stack)) {
            session.lock(PhoneInUse::send);
        }
    }

    /** The system of the device in {@code stack}, when it has an id. */
    @Nullable
    static MobileSession session(final ItemStack stack) {
        final UUID id = Portables.id(stack);
        return stack.isEmpty() || id == null ? null : PortableViews.session(id);
    }

    /** Whether the device has finished its start and shows its system. */
    static boolean ready(final ItemStack stack) {
        final Minecraft game = Minecraft.getInstance();
        final long now = game.level == null ? 0L : game.level.getGameTime();
        return PortableBoot.stage(Portables.onSince(stack), now) == PortableBoot.Stage.READY;
    }

    static void send(final PortableActionPayload action) {
        PacketDistributor.sendToServer(action);
    }

    /* How its system draws its screens and what a slide does on them, as its settings have it now. */
    private IMobileLook look() {
        return IMobileLook.of(this.model.system(), PortableViews.setup(this.device).style());
    }
}
