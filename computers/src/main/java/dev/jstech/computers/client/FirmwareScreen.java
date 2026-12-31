/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.client.firmware.ISetupLink;
import dev.jstech.computers.client.firmware.Setup;
import dev.jstech.computers.client.firmware.SetupCanvas;
import dev.jstech.computers.client.firmware.SetupFaces;
import dev.jstech.computers.client.firmware.SetupPage;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.MachinePowerPayload;
import dev.jstech.computers.operation.payload.RequestFirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.FirmwareListingPayload;
import dev.jstech.computers.operation.payload.firmware.NetBootPayloads;
import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The computer's firmware setup on its monitor (computers/docs/design/operating-systems.md): the machine's own board
 * decides which one, each age's after the real ones of its years, or the one its maker wrote for it where that is not
 * a PC's ({@link SetupFaces}). It lists what the machine can
 * start from as the server reports it, boots it, installs a system from a linked installer, orders the disks, formats
 * one, sets the storage controller's array and the processor's clock.
 *
 * <p>The screen is only the glass: it hands the setup ({@link Setup}) the player's keys and clicks and the machine's
 * answers, and carries what the setup asks of the machine to the server. While the network's menu is up
 * ({@link NetBootMenu}) it is that menu the keys go to.
 */
public class FirmwareScreen extends AbstractComputerScreen<MonitorSessionMenu> {

    private final IHostAddress computerPos;
    private final IHostAddress monitorPos;
    private final FirmwareKind kind;
    private final Setup setup;
    private final SetupCanvas canvas = new SetupCanvas();

    /** Ticks since the machine was last asked what it holds. */
    private int sinceAsked;
    /* The boot device picked up with the button held, which dropped before another goes in front; -1 for none. */
    private int dragged = -1;
    /* The Mirror's menu once the network has been asked and answered, over the setup; null when not open. */
    @Nullable
    private NetBootMenu network;

    private static final int W = MonitorGlass.WIDTH;
    private static final int H = MonitorGlass.HEIGHT;
    /** How often the setup asks the machine what it holds, in ticks: often enough to see a disc swapped. */
    private static final int ASK_EVERY = 10;

    /** The screen currently open, so the state reply finds it. */
    private static FirmwareScreen active;
    /** Which firmware the machine last described wears, kept until the session that shows it is built. */
    @Nullable
    private static FirmwareKind pending;
    /** Whose firmware that is, a PC's or its maker's own. */
    private static FirmwareHouse pendingHouse = FirmwareHouse.PC;
    /** What a screen being built to draw a monitor's face shows, with the parts it lists, taken at once. */
    @Nullable
    private static FirmwareKind forFace;
    @Nullable
    private static FirmwareStatePayload forFaceState;

    public FirmwareScreen(final MonitorSessionMenu session, final Inventory inventory, final Component title) {
        super(session, inventory, title);
        this.imageWidth = W;
        this.imageHeight = H;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
        this.computerPos = session.hostAddress();
        this.monitorPos = session.screenAddress();
        this.kind = forFace != null ? forFace : pending != null ? pending : FirmwareKind.forEra(
                session.hardwareEra() == null ? HardwareEra.STANDARD : session.hardwareEra());
        final FirmwareHouse house = forFace == null ? pendingHouse
                : forFaceState == null ? FirmwareHouse.PC : forFaceState.house().house();
        this.setup = new Setup(SetupFaces.of(house, era()), era(), new Link());
        // A face is handed the parts the machine reads, since it asks the machine nothing itself.
        if (forFace != null && forFaceState != null) {
            this.setup.accept(forFaceState);
        }
        forFace = null;
        forFaceState = null;
        share(this.computerPos, MonitorSessionMenu.Phase.FIRMWARE, this::shares);
    }

    /** Which firmware this machine wears and whose it is, said before its setup is opened. */
    public static void expect(final FirmwareKind kind, final FirmwareHouse house) {
        pending = kind;
        pendingHouse = house;
    }

    /**
     * The same, for the next screen built to draw a monitor's face, with the parts the machine reads, which say whose
     * firmware it is.
     */
    public static void faceWith(final FirmwareKind kind, @Nullable final FirmwareStatePayload state) {
        forFace = kind;
        forFaceState = state;
    }

    /** Routes the server's answer to the open setup. */
    public static void accept(final FirmwareStatePayload payload) {
        if (active != null && active.computerPos.equals(payload.hostPos())) {
            active.setup.accept(payload);
        }
    }

    /** Routes a folder of one of the machine's disks to the open setup that asked for it. */
    public static void acceptListing(final FirmwareListingPayload payload) {
        if (active != null && active.computerPos.equals(payload.host())) {
            active.setup.listed(payload.files());
        }
    }

    /**
     * Routes the Mirror's answer to the open setup: its menu when one answered, and the reason in the footer when
     * none did or a choice was refused.
     */
    public static void acceptNetwork(final NetBootPayloads.Menu menu) {
        final FirmwareScreen screen = active;
        if (screen == null || !screen.computerPos.equals(menu.host())) {
            return;
        }
        if (!menu.refusal().isEmpty()) {
            screen.setup.notice(menu.refusal());
        }
        if (!menu.answered()) {
            screen.network = null;
        } else if (screen.network != null) {
            screen.network.update(menu);
        } else if (menu.refusal().isEmpty()) {
            screen.network = new NetBootMenu(screen.setup.face().network(), menu);
        }
    }

    /** The rows of the boot devices that are disks, in order, from the first (client tests pick one by its key). */
    public List<Integer> diskRows() {
        final List<Integer> out = new ArrayList<>();
        for (int row = 0; row < this.setup.rows().size(); row++) {
            if (this.setup.rows().get(row).kind() == FirmwareStatePayload.KIND_DISK) {
                out.add(row);
            }
        }
        return out;
    }

    /** Where to press on the screen to install a system, on the page drawn last (client tests click it). */
    public int[] installButtonCenter() {
        final int[] spot = this.canvas.installSpot();
        return spot == null ? new int[] {this.width / 2, this.height / 2}
                : new int[] {this.leftPos + spot[0], this.topPos + spot[1]};
    }

    /** Turns the setup to a page (client tests look at each). */
    public void open(final SetupPage page) {
        this.setup.open(page);
    }

    /** The pages this machine's setup has. */
    public List<SetupPage> pages() {
        return this.setup.face().pages();
    }

    @Override
    public void removed() {
        if (active == this) {
            active = null;
        }
        super.removed();
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        touched();
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (this.network != null) {
            clickedNetwork(mouseX, mouseY);
            return true;
        }
        final double x = mouseX - this.leftPos;
        final double y = mouseY - this.topPos;
        this.dragged = this.canvas.deviceAt(x, y);
        return this.canvas.press(x, y) || super.mouseClicked(mouseX, mouseY, button);
    }

    /** A boot device let go over one before it goes first, as dragging one to the front of a real UEFI's row does. */
    @Override
    public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
        final int from = this.dragged;
        this.dragged = -1;
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && from >= 0 && this.network == null) {
            final int onto = this.canvas.deviceAt(mouseX - this.leftPos, mouseY - this.topPos);
            if (onto >= 0 && onto < from) {
                this.setup.putFirst(from);
                return true;
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX,
                                 final double scrollY) {
        touched();
        if (scrollY != 0) {
            final int way = scrollY > 0 ? -1 : 1;
            if (this.network != null) {
                this.network.move(way);
                return true;
            }
            if (this.setup.onDevices()) {
                this.setup.select(this.setup.selected() + way);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(final int key, final int scan, final int mods) {
        touched();
        if (this.network != null) {
            switch (key) {
                case GLFW.GLFW_KEY_ESCAPE -> this.network = null; // back to the setup
                case GLFW.GLFW_KEY_UP -> this.network.move(-1);
                case GLFW.GLFW_KEY_DOWN -> this.network.move(1);
                case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> chooseNetwork();
                default -> {
                }
            }
            return true;
        }
        return this.setup.key(key, mods) || super.keyPressed(key, scan, mods);
    }

    /** A maker's prompt takes the letters typed at it. */
    @Override
    public boolean charTyped(final char typed, final int modifiers) {
        touched();
        return this.network == null && this.setup.face().typed(typed, this.setup) || super.charTyped(typed, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** The setup as it stands (client tests read it). */
    public Setup setup() {
        return this.setup;
    }

    @Override
    protected void init() {
        super.init();
        if (!onFace()) {
            active = this;
        }
        send(new RequestFirmwareStatePayload(this.computerPos));
    }

    /**
     * Asks the machine what it has again, now and then, while the setup is open.
     *
     * <p>A setup reads the machine every time it is looked at, because what is in the machine is what a player is in
     * there to change: read once, a disc swapped for another would leave the list saying the one that was removed, and
     * booting it would install the wrong system.
     */
    @Override
    protected void containerTick() {
        super.containerTick();
        this.sinceAsked++;
        if (this.sinceAsked >= ASK_EVERY) {
            this.sinceAsked = 0;
            send(new RequestFirmwareStatePayload(this.computerPos));
        }
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = this.leftPos;
        final int y = this.topPos;
        MonitorFrame.renderBody(g, x, y, W, H, era(), this.font, screenAddress());
        if (this.network != null) {
            // The card's own agent takes the whole glass; a graphic firmware lists the systems in its own colours.
            if (this.network.agent()) {
                this.network.renderAgent(g, this.font, x, y);
            } else {
                this.network.renderHttp(g, this.font, x, y, mouseX, mouseY);
            }
            return;
        }
        this.canvas.frame(g, this.font, x, y, mouseX, mouseY, this.setup.face().scale(),
                () -> this.setup.face().paint(this.canvas, this.setup));
    }

    /** The machine's own generation, so the bezel is the monitor that machine would really have. */
    @Override
    @Nullable
    protected Era screenEra() {
        return this.getMenu().hardwareEra();
    }

    /*
     * The same, never null: a firmware whose machine cannot say its age is read back off the look it wears, which is
     * the one thing about it that always came from that age.
     */
    private Era era() {
        final Era said = this.screenEra();
        if (said != null) {
            return said;
        }
        return switch (this.kind) {
            case CLI_BIOS -> HardwareEra.VINTAGE;
            case BLUE_BIOS -> HardwareEra.LEGACY;
            case UEFI -> HardwareEra.STANDARD;
        };
    }

    /*
     * Boots what the Mirror's menu has chosen: one of its systems, which the machine restarts into, or the local
     * disk, which boots as the boot devices' own does.
     */
    private void chooseNetwork() {
        final NetBootMenu menu = this.network;
        if (menu == null) {
            return;
        }
        if (menu.onLocalDisk()) {
            this.network = null;
            send(FirmwareActionPayload.of(this.computerPos, this.monitorPos, FirmwareActionPayload.ACTION_BOOT_DISK,
                    this.setup.state() == null ? -1 : this.setup.state().bootSlot(), -1));
            return;
        }
        send(new NetBootPayloads.Boot(this.computerPos, this.monitorPos, menu.chosenSystem()));
    }

    /*
     * What is chosen and changed at the setup, and the row of the Mirror's menu, or that somebody closed it: the menu
     * itself comes from the machine to everybody at the setup at once.
     */
    private void shares(final SharedFields fields) {
        this.setup.shares(fields);
        fields.number("network", () -> this.network == null ? 0 : this.network.chosen() + 1, to -> {
            if (to == 0) {
                this.network = null;
            } else if (this.network != null) {
                this.network.move(to - 1 - this.network.chosen());
            }
        });
    }

    /* A click while the Mirror's menu is up: a row picks it and a second click boots it, INSTALL boots, BACK leaves. */
    private void clickedNetwork(final double mouseX, final double mouseY) {
        final NetBootMenu menu = this.network;
        final int row = menu.rowAt(mouseX, mouseY);
        if (row >= 0) {
            if (menu.pick(row)) {
                chooseNetwork();
            }
        } else if (menu.overInstall(mouseX, mouseY)) {
            chooseNetwork();
        } else if (menu.overBack(mouseX, mouseY)) {
            this.network = null;
        }
    }

    /** What the setup asks, carried to the machine it sets up. */
    private final class Link implements ISetupLink {

        @Override
        public void act(final int action, final long ref, final int target) {
            send(FirmwareActionPayload.of(computerPos, monitorPos, action, ref, target));
        }

        @Override
        public void onMedium(final int action, final FirmwareStatePayload.Entry medium, final int target) {
            send(FirmwareActionPayload.onMedium(computerPos, monitorPos, action, medium, target));
        }

        @Override
        public void onSystem(final int action, final FirmwareStatePayload.Entry disk) {
            send(new FirmwareActionPayload(computerPos, monitorPos, action, disk.ref(), disk.partition(),
                    disk.osId()));
        }

        @Override
        public void list(final int slot, final String folder) {
            // A path longer than the firmware's line is one no folder on the disk has.
            send(new FirmwareActionPayload(computerPos, monitorPos, FirmwareActionPayload.ACTION_LIST, slot, -1,
                    folder.length() > FirmwareActionPayload.MAX_ID
                            ? folder.substring(0, FirmwareActionPayload.MAX_ID) : folder));
        }

        @Override
        public void switchOff() {
            send(new MachinePowerPayload(computerPos, monitorPos, MachinePowerPayload.ACTION_SHUTDOWN));
        }

        @Override
        public void askNetwork() {
            send(new NetBootPayloads.Ask(computerPos, monitorPos));
        }

        @Override
        public void leave() {
            onClose();
        }
    }
}
