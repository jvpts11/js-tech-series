/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.Portables;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A portable its player carries, on the screen of a computer (computers/docs/design/operating-systems.md): its own face
 * round its own screen, live, worked with the computer's mouse and keys as it would be in the hand. One is used at a
 * time, and it is put down when the window it is on closes.
 */
public final class MirroredPhone {

    private final UUID device;
    private final PhoneInUse phone;
    /* Where the place it stands in was last drawn, and how large that is. */
    private int left;
    private int top;
    private int wide;
    private int tall;

    /* The one on a screen now, or null. */
    @Nullable
    private static UUID used;

    private MirroredPhone(final UUID device, final PortableModel model, final ItemStack stack) {
        this.device = device;
        this.phone = new PhoneInUse(model, stack);
        used = device;
    }

    /** The device {@code device} its player carries, taken up on a computer's screen; null when they carry it off. */
    @Nullable
    public static MirroredPhone of(final UUID device) {
        final ItemStack stack = carried(device);
        return stack.getItem() instanceof PortableItem item && Portables.isOn(stack)
                ? new MirroredPhone(device, item.model(), stack) : null;
    }

    /** Whether the device {@code device} is on a computer's screen now, where it is used though in no hand. */
    static boolean uses(final UUID device) {
        return device.equals(used);
    }

    public UUID device() {
        return this.device;
    }

    /** Whether its player has it still, on. */
    public boolean here() {
        return Portables.isOn(carried(this.device));
    }

    /** Draws it in the middle of the place {@code w} by {@code h} at {@code (x, y)}, as large as it has room for. */
    public void paint(final GuiGraphics g, final int x, final int y, final int w, final int h, final double mouseX,
                      final double mouseY) {
        this.left = x;
        this.top = y;
        if (w != this.wide || h != this.tall) {
            this.wide = w;
            this.tall = h;
            this.phone.stand().fit(w, h, this.phone.stand().sideways());
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        this.phone.paint(g, carried(this.device), mouseX - x, mouseY - y, false);
        g.pose().popPose();
    }

    public void tick() {
        this.phone.tick(carried(this.device));
    }

    /** Whether {@code (x, y)} is in the place it stands in. */
    public boolean over(final double x, final double y) {
        return x >= this.left && x < this.left + this.wide && y >= this.top && y < this.top + this.tall;
    }

    public void press(final double x, final double y, final int button) {
        this.phone.press(carried(this.device), x - this.left, y - this.top, button);
    }

    public void drag(final double x, final double y) {
        this.phone.drag(carried(this.device), x - this.left, y - this.top);
    }

    public void release(final double x, final double y) {
        this.phone.release(carried(this.device), x - this.left, y - this.top);
    }

    public void wheel(final boolean up) {
        this.phone.wheel(carried(this.device), up);
    }

    public boolean typed(final char letter) {
        return this.phone.typed(carried(this.device), letter);
    }

    public boolean key(final int keyCode) {
        return this.phone.key(carried(this.device), keyCode);
    }

    /** Opens {@code app} on it, when it is not locked. */
    public void open(final MobileApp app) {
        final MobileSession session = PhoneInUse.session(carried(this.device));
        if (session != null && session.page() != MobilePage.LOCK) {
            session.tap(MobileTap.open(app), PhoneInUse::send);
        }
    }

    /** Whether its lock is up, behind which nothing on it is shown. */
    public boolean locked() {
        final MobileSession session = PhoneInUse.session(carried(this.device));
        return session == null || session.page() == MobilePage.LOCK;
    }

    /** Rings it as loud as it can be, whatever its settings say, so that it is found. */
    public void ring() {
        PhoneSounds.find();
    }

    /** Whether it is wider than it is tall, as a tablet lies. */
    public boolean lies() {
        final PortableFace face = PortableFace.of(this.phone.model());
        return face.width() > face.height();
    }

    /** The window it was on closed. */
    public void putDown() {
        if (uses(this.device)) {
            used = null;
        }
        this.phone.putDown();
    }

    /* The device wherever it is in its player's inventory. */
    private static ItemStack carried(final UUID device) {
        final LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return ItemStack.EMPTY;
        }
        for (final ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof PortableItem && device.equals(Portables.id(stack))) {
                return stack;
            }
        }
        final ItemStack off = player.getOffhandItem();
        return off.getItem() instanceof PortableItem && device.equals(Portables.id(off)) ? off : ItemStack.EMPTY;
    }
}
