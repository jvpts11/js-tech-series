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

/**
 * A portable held up (computers/docs/design/wireless.md): raised to the middle of the view over the blurred world,
 * its own face framing its screen, each model's screen at a size of its own, smaller only where the window has no
 * room for it ({@link PortableStand}). Its screen is touched with the mouse, its buttons round the screen too
 * ({@link PhoneInUse}); the right button goes back; the Lock button beside it locks it. The game goes on behind it,
 * and it goes down when the device leaves the hand, or the dock it is used in.
 */
public final class PortableScreen extends Screen {

    /* Where the device is: in the hand it was held up from, or in the dock it is used in. */
    private final Supplier<ItemStack> source;
    private final PortableModel model;
    private final PhoneInUse phone;
    /* The game time it was held up at: a flat device answers that with its empty battery for a few seconds. */
    private final long heldUpAt;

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

    /* Held up from {@code source}. */
    private PortableScreen(final Supplier<ItemStack> source, final PortableModel model) {
        super(Component.empty());
        this.source = source;
        this.model = model;
        this.phone = new PhoneInUse(model, held());
        final Minecraft game = Minecraft.getInstance();
        this.heldUpAt = game.level == null ? 0L : game.level.getGameTime();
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
        if (game.screen instanceof PortableScreen open && id.equals(open.phone.device()) || CameraAim.aims(id)
                || MirroredPhone.uses(id) || game.level == null) {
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
        if (!(Minecraft.getInstance().screen instanceof PortableScreen open) || open.phone.device() == null) {
            return;
        }
        final UUID device = open.phone.device();
        final MobileSession session = PortableViews.session(device);
        if (CameraVideos.of(device) != null) {
            CameraVideos.stop();
            return;
        }
        final PortableStand stand = open.phone.stand();
        final Text refused = CameraVideos.screen(session, open.model, stand.windowWidth(), stand.windowHeight());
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
        return phone.stand().viewX(x);
    }

    /** Where the point {@code y} pixels down the device's screen is, down the window's GUI. */
    public double guiY(final double y) {
        return phone.stand().viewY(y);
    }

    /** The places that can be pressed on its screen, as it was last drawn, the topmost first. */
    public List<MobileCanvas.Press> presses() {
        return phone.presses();
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        final ItemStack stack = held();
        if (stack.isEmpty()) {
            return;
        }
        phone.paint(g, stack, mouseX, mouseY, showsFlat(stack));
        final UUID id = Portables.id(stack);
        if (id != null) {
            phone.stand().filmed(g, id);
        }
        // Beside it, its Lock button, saying what it does under the pointer.
        if (PowerStrip.renderLock(g, phone.stand().left(), phone.stand().top(), mouseX, mouseY)) {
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
        phone.tick(stack);
    }

    /*
     * Put down by the device the screen was opened with, as one that left the hand is no longer there to ask. One
     * whose camera is aimed from here on is held up still, and nobody is told anything.
     */
    @Override
    public void removed() {
        if (phone.device() != null && !CameraAim.aims(phone.device())) {
            phone.putDown();
        }
        super.removed();
    }

    @Override
    public boolean charTyped(final char letter, final int modifiers) {
        return phone.typed(held(), letter) || super.charTyped(letter, modifiers);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        final ItemStack stack = held();
        if (PowerStrip.overLock(mouseX, mouseY, phone.stand().left(), phone.stand().top())) {
            phone.lock(stack);
        } else {
            phone.press(stack, mouseX, mouseY, button);
        }
        return true;
    }

    @Override
    public boolean mouseDragged(final double mouseX, final double mouseY, final int button, final double dragX,
                                final double dragY) {
        phone.drag(held(), mouseX, mouseY);
        return true;
    }

    @Override
    public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
        phone.release(held(), mouseX, mouseY);
        return true;
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX,
                                 final double scrollY) {
        if (scrollY != 0) {
            phone.wheel(held(), scrollY > 0);
        }
        return true;
    }

    @Override
    public boolean keyPressed(final int keyCode, final int scanCode, final int modifiers) {
        return phone.key(held(), keyCode) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    /* The device in the middle of the window, as large as it has room for. */
    @Override
    protected void init() {
        phone.stand().fit(width, height, phone.stand().sideways());
    }

    /* Whether the device, held up with nothing in its battery, still answers that with its empty battery. */
    private boolean showsFlat(final ItemStack stack) {
        final Minecraft game = Minecraft.getInstance();
        return !Portables.isOn(stack) && Portables.battery(stack, model) <= 0 && game.level != null
                && game.level.getGameTime() - heldUpAt < FLAT_SHOWN;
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
                || !PortableDocking.near(game.player, dock)
                || !(game.level.getBlockEntity(dock) instanceof ChargingDockBlockEntity held)) {
            return ItemStack.EMPTY;
        }
        return held.held();
    }
}
