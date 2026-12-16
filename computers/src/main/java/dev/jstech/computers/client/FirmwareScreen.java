/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import static dev.jstech.computers.client.FirmwareScreenTexts.APPLIES_MODE;
import static dev.jstech.computers.client.FirmwareScreenTexts.ARCH_BITS;
import static dev.jstech.computers.client.FirmwareScreenTexts.ARRAY_MODE;
import static dev.jstech.computers.client.FirmwareScreenTexts.AUTOMATIC;
import static dev.jstech.computers.client.FirmwareScreenTexts.BESIDE;
import static dev.jstech.computers.client.FirmwareScreenTexts.BOOT;
import static dev.jstech.computers.client.FirmwareScreenTexts.BOOT_DEVICE_PRIORITY;
import static dev.jstech.computers.client.FirmwareScreenTexts.BOOT_DEVICE_PRIORITY_LIST;
import static dev.jstech.computers.client.FirmwareScreenTexts.BOOT_HELP;
import static dev.jstech.computers.client.FirmwareScreenTexts.BOOT_MANAGER;
import static dev.jstech.computers.client.FirmwareScreenTexts.BOOT_MENU;
import static dev.jstech.computers.client.FirmwareScreenTexts.BOOT_MENU_LIST;
import static dev.jstech.computers.client.FirmwareScreenTexts.BOOT_SELECTED;
import static dev.jstech.computers.client.FirmwareScreenTexts.CAPACITY_ITEMS;
import static dev.jstech.computers.client.FirmwareScreenTexts.CORES_AT;
import static dev.jstech.computers.client.FirmwareScreenTexts.COUNT_OF;
import static dev.jstech.computers.client.FirmwareScreenTexts.DEGRADED;
import static dev.jstech.computers.client.FirmwareScreenTexts.DETECTING;
import static dev.jstech.computers.client.FirmwareScreenTexts.DETECTING_DEVICES;
import static dev.jstech.computers.client.FirmwareScreenTexts.DETECTING_DRIVES_OLD;
import static dev.jstech.computers.client.FirmwareScreenTexts.DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.DISK_NAMED;
import static dev.jstech.computers.client.FirmwareScreenTexts.DRIVE;
import static dev.jstech.computers.client.FirmwareScreenTexts.EXIT;
import static dev.jstech.computers.client.FirmwareScreenTexts.FIRST;
import static dev.jstech.computers.client.FirmwareScreenTexts.FIRST_TAG;
import static dev.jstech.computers.client.FirmwareScreenTexts.FORMAT_ARMED;
import static dev.jstech.computers.client.FirmwareScreenTexts.HARDWARE_HELP;
import static dev.jstech.computers.client.FirmwareScreenTexts.HEALTHY;
import static dev.jstech.computers.client.FirmwareScreenTexts.INSTALL_OS;
import static dev.jstech.computers.client.FirmwareScreenTexts.INSTALL_SYSTEM;
import static dev.jstech.computers.client.FirmwareScreenTexts.INSTALL_TO_DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.ITEM_HELP;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_ARRAY_STATE;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_BOARD;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_BOOT_DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_CONTROLLER;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_CORES;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_GRAPHICS;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_HARDWARE_ERA;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_INSTALL_TARGET;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_ISA;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_MEMBER_DRIVES;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_MEMORY;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_MONITORS;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_POWER_SUPPLY;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_CPU_TEMPERATURE;
import static dev.jstech.computers.client.FirmwareScreenTexts.CPU_TEMPERATURE;
import static dev.jstech.computers.client.FirmwareScreenTexts.CPU_TEMPERATURE_FANS;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_PROCESSOR;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_VIDEO;
import static dev.jstech.computers.client.FirmwareScreenTexts.MONITORS_PORTS;
import static dev.jstech.computers.client.FirmwareScreenTexts.MORE;
import static dev.jstech.computers.client.FirmwareScreenTexts.MOUNT_CONTROLLER;
import static dev.jstech.computers.client.FirmwareScreenTexts.NEEDS_DRIVES;
import static dev.jstech.computers.client.FirmwareScreenTexts.NEEDS_HARDWARE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NET_HELP;
import static dev.jstech.computers.client.FirmwareScreenTexts.NONE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NONE_INDEPENDENT;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_BOOTABLE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_BOOTABLE_FOUND_SENTENCE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_CONTROLLER;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_INSTALLABLE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_INSTALLER_ON_MEDIUM;
import static dev.jstech.computers.client.FirmwareScreenTexts.ORDER_HELP;
import static dev.jstech.computers.client.FirmwareScreenTexts.PAGE_BOOT_NAME;
import static dev.jstech.computers.client.FirmwareScreenTexts.PAGE_BOOT_ORDER;
import static dev.jstech.computers.client.FirmwareScreenTexts.PAGE_HARDWARE_NAME;
import static dev.jstech.computers.client.FirmwareScreenTexts.PAGE_STORAGE_NAME;
import static dev.jstech.computers.client.FirmwareScreenTexts.PSU_LINE;
import static dev.jstech.computers.client.FirmwareScreenTexts.PSU_LINE_DEGRADED;
import static dev.jstech.computers.client.FirmwareScreenTexts.PSU_LINE_NAMED;
import static dev.jstech.computers.client.FirmwareScreenTexts.PSU_WORN;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAID0_STRENGTH;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAID1_STRENGTH;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAID5_STRENGTH;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAID_ARMED;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAID_CONTROLLER;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAM_SLOTS;
import static dev.jstech.computers.client.FirmwareScreenTexts.SCANNING_DEVICES;
import static dev.jstech.computers.client.FirmwareScreenTexts.SETUP_KEYS;
import static dev.jstech.computers.client.FirmwareScreenTexts.SETUP_UTILITY;
import static dev.jstech.computers.client.FirmwareScreenTexts.SET_AS_FIRST;
import static dev.jstech.computers.client.FirmwareScreenTexts.SET_FIRST;
import static dev.jstech.computers.client.FirmwareScreenTexts.STORAGE_CONTROLLER;
import static dev.jstech.computers.client.FirmwareScreenTexts.STORAGE_HELP;
import static dev.jstech.computers.client.FirmwareScreenTexts.SYSTEM_INFORMATION;
import static dev.jstech.computers.client.FirmwareScreenTexts.UNCONFIGURED;
import static dev.jstech.computers.client.FirmwareScreenTexts.WHERE_BUT;
import static dev.jstech.computers.client.FirmwareScreenTexts.of;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.gui.layout.FirmwareLayout;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.PsuTexts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.RequestFirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.NetBootPayloads;
import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.os.InstallMode;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The computer's firmware: a real boot manager, worn in the era-correct look chosen by {@link FirmwareKind}:
 * <ul>
 *   <li>{@link FirmwareKind#CLI_BIOS}, a green monochrome phosphor POST screen with a numbered boot menu;</li>
 *   <li>{@link FirmwareKind#BLUE_BIOS}, a classic blue setup utility with Boot / Hardware / Exit tabs;</li>
 *   <li>{@link FirmwareKind#UEFI}, a modern graphical boot manager with a side navigation.</li>
 * </ul>
 * It lists every boot entry the server reports ({@link FirmwareStatePayload}): each installed disk (with or
 * without a system) and each linked drive holding a medium (an installer or live medium is bootable). The
 * player can boot an entry, install a medium's OS onto a disk, and set the preferred boot disk, so a computer
 * with two systems dual-boots by choice. Arrow keys / digits select, Enter boots, Tab switches pages, Esc exits.
 *
 * <p>The primary INSTALL action keeps the original one-click behaviour (install from any linked installer
 * medium onto the default disk, then close), which the client journey tests drive through
 * {@link #installButtonCenter()}.
 */
@PaletteHolder
public class FirmwareScreen extends AbstractComputerScreen<MonitorSessionMenu> {

    private static final int W = MonitorGlass.WIDTH;
    private static final int H = MonitorGlass.HEIGHT;

    /*
     * The three looks' colours: Vintage's in the greys its tube lights (green on a green tube, amber on an amber one),
     * Legacy's classic blue, Standard's modern UEFI.
     */
    private static final Palette<Cli> CLI = Palettes.declare(JsComputers.MODID, "firmware/cli",
            new Cli(0xFF121212, 0xFFD1D1D1, 0xFFFFFFFF, 0xFF7C7C7C));
    static final Palette<Bios> BIOS = Palettes.declare(JsComputers.MODID, "firmware/bios",
            new Bios(0xFF0000A8, 0xFFB9B9B9, 0xFF6FB7FF, 0xFFFFFFFF, 0xFF39D6C4, 0xFFFFE14D, 0xFFB9C4D6,
                    0xFFD9D9D9));
    static final Palette<Uefi> UEFI = Palettes.declare(JsComputers.MODID, "firmware/uefi",
            new Uefi(0xFF1E2030, 0xFF11131F, 0xFF2A2D3E, 0xFF3A4060, 0xFFE6ECF6, 0xFFA8B2C6, 0xFF5FA8D3,
                    0xFFF0B23A, 0xFF5FE07A, 0xFF8090A8, 0xFF23405A, 0xFF0B1018));
    /** The storage controller's page, whatever look it is in: a degraded array, and the mode in force. */
    private static final Palette<Storage> STORAGE = Palettes.declare(JsComputers.MODID, "firmware/storage",
            new Storage(0xFFF0B23A, 0xFF39D6C4));

    private static final int PAGE_BOOT = 0;
    private static final int PAGE_ORDER = 1;
    private static final int PAGE_HARDWARE = 2;
    /** The storage controller's own setup, present only on a machine that has one. */
    private static final int PAGE_STORAGE = 3;

    /** The array mode highlighted on the storage page, and where its rows were drawn. */
    private RaidMode storageSel = RaidMode.NONE;
    /* Whether Enter was pressed once on a change to a working array, which a second press applies. */
    private boolean raidArmed;
    private int storageRowY;
    private int storageRowH = 10;
    private static final TextKey[] PAGES = {PAGE_BOOT_NAME, PAGE_BOOT_ORDER, PAGE_HARDWARE_NAME, PAGE_STORAGE_NAME};

    /** How often the setup asks the machine what it holds, in ticks: often enough to see a disc swapped. */
    private static final int ASK_EVERY = 10;

    /** The screen currently open, so the state reply finds it. */
    private static FirmwareScreen active;

    /** The setup the machine last described, kept until the session that shows it is built. */
    @Nullable
    private static Setup pending;
    /** What a screen being built to draw a monitor's face shows, with the parts it lists, taken at once. */
    @Nullable
    private static Setup forFace;
    @Nullable
    private static FirmwareStatePayload forFaceState;

    private final IHostAddress computerPos;
    private final IHostAddress monitorPos;
    private final FirmwareKind kind;
    private final String machineName;

    private FirmwareStatePayload state;
    private int page = PAGE_BOOT;
    private int selected;
    /** Ticks since the machine was last asked what it holds. */
    private int sinceAsked;

    // Hit boxes recomputed each frame for the active layout.
    private final List<int[]> rowHits = new ArrayList<>();
    private final int[][] tabHits = new int[PAGES.length][];
    private int[] bootHit;
    private int[] installHit;
    /* Exit, drawn as a word beside the tabs or under the menu, which leaves the setup as Escape does. */
    private int[] exitHit;

    // A refusal shown in the footer for a few seconds, where every firmware look draws its key hints.
    private String notice = "";
    private long noticeUntil;
    /* The Mirror's menu once the network has been asked and answered, over the boot page; null when not open. */
    @Nullable
    private NetBootMenu network;

    public FirmwareScreen(final MonitorSessionMenu session, final Inventory inventory, final Component title) {
        super(session, inventory, title);
        this.imageWidth = W;
        this.imageHeight = H;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
        this.computerPos = session.hostAddress();
        this.monitorPos = session.screenAddress();
        final Setup setup = forFace != null ? forFace : pending != null ? pending
                : new Setup(FirmwareKind.forEra(
                        session.hardwareEra() == null ? HardwareEra.STANDARD : session.hardwareEra()), "");
        this.kind = setup.kind();
        this.machineName = setup.machineName();
        // A face is handed the parts the machine reads, since it asks the machine nothing itself.
        this.state = forFace != null ? forFaceState : null;
        forFace = null;
        forFaceState = null;
    }

    /** Which firmware this machine wears and what it is called, said before its setup is opened. */
    public static void expect(final FirmwareKind kind, final String machineName) {
        pending = new Setup(kind, machineName);
    }

    /** The same, for the next screen built to draw a monitor's face, with the parts the machine reads. */
    public static void faceWith(final FirmwareKind kind, final String machineName,
                                @Nullable final FirmwareStatePayload state) {
        forFace = new Setup(kind, machineName);
        forFaceState = state;
    }

    /** One machine's setup: the look its board's age gives it, and the name written across the top. */
    private record Setup(FirmwareKind kind, String machineName) {

        Setup {
            machineName = machineName == null ? "" : machineName;
        }
    }

    @Override
    protected void init() {
        super.init();
        if (!onFace()) {
            active = this;
        }
        send(new RequestFirmwareStatePayload(computerPos));
    }

    /**
     * Asks the machine what it has again, now and then, while the setup is open.
     *
     * <p>A setup reads the machine every time it is looked at, because what is in the machine is what a player
     * is in there to change: taking one installation disc out of a drive and putting another in used to leave
     * the boot list saying the disc that had been removed, so booting it installed the wrong system. The list
     * was read once when the screen opened and never again.
     */
    @Override
    protected void containerTick() {
        super.containerTick();
        this.sinceAsked++;
        if (this.sinceAsked >= ASK_EVERY) {
            this.sinceAsked = 0;
            send(new RequestFirmwareStatePayload(computerPos));
        }
    }

    @Override
    public void removed() {
        if (active == this) {
            active = null;
        }
        super.removed();
    }

    /** Routes the server's boot-entry state to the open firmware screen. */
    public static void accept(final FirmwareStatePayload payload) {
        if (active != null && active.computerPos.equals(payload.hostPos())) {
            final boolean first = active.state == null;
            active.state = payload;
            if (first) {
                active.storageSel = active.currentRaid();
            }
            active.selected = Math.max(0, Math.min(active.selected, Math.max(0, active.rows().size() - 1)));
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
            screen.notice(menu.refusal());
        }
        if (!menu.answered()) {
            screen.network = null;
        } else if (screen.network != null) {
            screen.network.update(menu);
        } else if (menu.refusal().isEmpty()) {
            screen.network = new NetBootMenu(screen.kind == FirmwareKind.BLUE_BIOS, menu);
        }
    }

    // Model

    /**
     * The entries shown on the current page: all of them on Boot, with the network's last when the machine boots from
     * it, and only disks on Boot Order.
     */
    private List<FirmwareStatePayload.Entry> rows() {
        if (state == null) {
            return List.of();
        }
        if (page == PAGE_ORDER) {
            final List<FirmwareStatePayload.Entry> disks = new ArrayList<>();
            for (final FirmwareStatePayload.Entry e : state.entries()) {
                if (e.kind() == FirmwareStatePayload.KIND_DISK) {
                    disks.add(e);
                }
            }
            return disks;
        }
        if (page == PAGE_BOOT && state.network() != null) {
            final List<FirmwareStatePayload.Entry> all = new ArrayList<>(state.entries());
            all.add(state.network());
            return all;
        }
        return state.entries();
    }

    private FirmwareStatePayload.Entry selectedEntry() {
        final List<FirmwareStatePayload.Entry> rows = rows();
        return selected >= 0 && selected < rows.size() ? rows.get(selected) : null;
    }

    private boolean hasInstaller() {
        if (state == null) {
            return false;
        }
        for (final FirmwareStatePayload.Entry e : state.entries()) {
            if (e.kind() == FirmwareStatePayload.KIND_MEDIA && e.bootable()) {
                return true;
            }
        }
        return false;
    }

    // Actions

    /** Boots the selected entry (a disk with a system, or a bootable medium), or sets the boot order on that page. */
    private void activateSelected() {
        // On the storage page Enter applies the highlighted array mode; there are no boot entries there.
        if (page == PAGE_STORAGE) {
            final RaidMode now = currentRaid();
            if (state == null || !state.raid().present() || storageSel == now
                    || storageSel != RaidMode.NONE && state.raid().drives() < storageSel.minDrives()) {
                raidArmed = false;
                return;
            }
            // A working array may lose what it holds when its mode changes: the first press arms it, as format does.
            if (now != RaidMode.NONE && !raidArmed) {
                raidArmed = true;
                return;
            }
            raidArmed = false;
            send(FirmwareActionPayload.of(computerPos, monitorPos,
                    FirmwareActionPayload.ACTION_RAID_MODE, storageSel.id(), -1));
            return;
        }
        final FirmwareStatePayload.Entry e = selectedEntry();
        if (e == null) {
            return;
        }
        if (page == PAGE_ORDER) {
            if (e.kind() == FirmwareStatePayload.KIND_DISK) {
                send(FirmwareActionPayload.of(computerPos, monitorPos,
                        FirmwareActionPayload.ACTION_SET_BOOT, e.ref(), -1));
            }
            return;
        }
        // The network: the firmware asks the Mirror first, and its menu comes up when it answers.
        if (e.kind() == FirmwareStatePayload.KIND_NETWORK) {
            send(new NetBootPayloads.Ask(computerPos, monitorPos));
            return;
        }
        if (!e.bootable()) {
            // A medium the machine cannot start says why, as the install button says it for the same medium.
            if (e.kind() == FirmwareStatePayload.KIND_MEDIA) {
                notice(e.installMode() < 0 ? NO_INSTALLER_ON_MEDIUM.text()
                        : NEEDS_HARDWARE.with(systemNameOf(e), e.note()));
            }
            return;
        }
        /*
         * Booting a guided installer means installing it: that is one act, and it goes through the
         * installation sequence so both routes to a new system look and feel the same. A live medium
         * (Arch, Gentoo) really does just boot, and its system is put on the disk by hand afterwards.
         */
        if (e.kind() == FirmwareStatePayload.KIND_MEDIA && e.installMode() == InstallMode.GUIDED.id()) {
            openInstaller(e);
            return;
        }
        send(e.kind() == FirmwareStatePayload.KIND_DISK
                ? FirmwareActionPayload.of(computerPos, monitorPos, FirmwareActionPayload.ACTION_BOOT_DISK, e.ref(), -1)
                : FirmwareActionPayload.onMedium(computerPos, monitorPos, FirmwareActionPayload.ACTION_BOOT_MEDIA, e,
                        -1));
        /*
         * And nothing else: the machine puts the next screen up, and this one goes when that one arrives.
         * Closing here as well sent the server a close right behind the request, and the server handles them
         * in that order: it opened the self-test for this player and then closed it again, while the client,
         * which had already been told to show it, showed it. The player sat at a screen the server did not
         * know they were looking at, so the self-test ended and handed over to nobody, and a terminal
         * reached that way answered nothing at all, since no line typed into it came from a screen the
         * server had open.
         */
    }

    /**
     * The primary install action: both the selected-medium route and the "install from whatever is
     * linked" route hand over to the installation sequence.
     */
    private void install() {
        final FirmwareStatePayload.Entry e = selectedEntry();
        if (e != null && e.kind() == FirmwareStatePayload.KIND_NETWORK) {
            activateSelected();
            return;
        }
        if (e != null && e.kind() == FirmwareStatePayload.KIND_MEDIA && page == PAGE_BOOT) {
            if (!e.bootable()) {
                /*
                 * A medium this machine cannot install (a system newer than its era, or no installer on
                 * it) is refused here, in words. Falling through to "whatever is linked" used to open the
                 * installer anyway, which then played a write the server refused without saying so.
                 */
                notice(e.installMode() < 0 ? NO_INSTALLER_ON_MEDIUM.text()
                        : NEEDS_HARDWARE.with(systemNameOf(e), e.note()));
                return;
            }
            /*
             * A live/source medium (Arch, Gentoo) has no one-click install: "installing" it means booting
             * its shell and putting the system on the disk by hand, so the action boots the medium.
             */
            if (e.installMode() != InstallMode.GUIDED.id()) {
                activateSelected();
                return;
            }
            openInstaller(e);
            return;
        }
        // The primary action with a disk or nothing selected: install from whatever linked medium fits.
        if (!hasInstaller()) {
            notice(NO_INSTALLABLE.text());
            return;
        }
        // A reference of -1 asks for any installer medium the machine has.
        final int target = state == null ? -1 : state.installTargetSlot();
        send(FirmwareActionPayload.of(computerPos, monitorPos, FirmwareActionPayload.ACTION_INSTALL, -1L, target));
    }

    private void notice(final Text text) {
        notice = of(text);
        noticeUntil = System.currentTimeMillis() + 5000L;
    }

    /*
     * Boots what the Mirror's menu has chosen: one of its systems, which the machine restarts into, or the local
     * disk, which boots as the boot page's disk would.
     */
    private void chooseNetwork() {
        final NetBootMenu menu = this.network;
        if (menu == null) {
            return;
        }
        if (menu.onLocalDisk()) {
            this.network = null;
            send(FirmwareActionPayload.of(computerPos, monitorPos, FirmwareActionPayload.ACTION_BOOT_DISK,
                    state == null ? -1 : state.bootSlot(), -1));
            return;
        }
        send(new NetBootPayloads.Boot(computerPos, monitorPos, menu.chosenSystem()));
    }

    /** The system a medium carries, by its own name, asked of the registry rather than read out of the row. */
    private static String systemNameOf(final FirmwareStatePayload.Entry e) {
        final ResourceLocation id = ResourceLocation.tryParse(e.osId());
        final OsDef os = id == null ? null : OsRegistry.getOs(id);
        return os != null ? os.displayName() : e.osId();
    }

    /**
     * The boot disk as the hardware page names it: the slot, and the system that slot actually boots.
     *
     * <p>A slot number on its own tells a player which disk the machine reaches for and not what it will get,
     * which on a machine with a system on each disk is the only part of the answer worth having.
     */
    private String bootDiskLine() {
        if (state == null || state.bootSlot() < 0) {
            return of(AUTOMATIC);
        }
        final Text slot = DISK.with(diskNumber(state.bootSlot()));
        for (final FirmwareStatePayload.Entry e : state.entries()) {
            if (e.kind() == FirmwareStatePayload.KIND_DISK && e.ref() == state.bootSlot()) {
                return of(BESIDE.with(slot, e.label()));
            }
        }
        return of(slot);
    }

    /**
     * Where an entry lives, as a setup page names it: the disk by its slot and its model, or a drive by the
     * kind of drive it is, with whatever stands in the way of booting it said after.
     */
    private String entryWhere(final FirmwareStatePayload.Entry e) {
        final Text where = e.kind() == FirmwareStatePayload.KIND_DISK
                ? DISK_NAMED.with(diskNumber(e.ref()), e.device()) : e.device();
        return of(e.note().isEmpty() ? where : WHERE_BUT.with(where, e.note()));
    }

    /*
     * The number a disk goes by: its place among the machine's disks, as the self-test counts them, never the bay it
     * sits in, which on a rack's server is far past the disks it has.
     */
    private int diskNumber(final long slot) {
        if (state == null) {
            return (int) slot;
        }
        final List<Long> disks = new ArrayList<>();
        for (final FirmwareStatePayload.Entry e : state.entries()) {
            if (e.kind() == FirmwareStatePayload.KIND_DISK && !disks.contains(e.ref())) {
                disks.add(e.ref());
            }
        }
        final int at = disks.indexOf(slot);
        return at < 0 ? (int) slot : at;
    }

    /**
     * Hands over to the installation sequence: the machine is told to start, and what it answers decides
     * which screen the player lands on.
     *
     * <p>The firmware deliberately opens nothing itself. A system with an installer of its own puts the
     * machine into it and the player gets that installer, drawn the way that system was drawn; a system
     * that only copies gets the plain progress; and a machine that writes it there and then goes straight
     * back to the prompt. The firmware cannot tell which of the three it is, because that depends on the
     * medium and on what the machine can hold, and only the machine knows both.
     *
     * <p>Opening a screen here would settle that question before asking it, which is what used to happen:
     * every install wore the same box whatever system it was, and the installers each system was drawn for
     * were never reached from this button.
     */
    private void openInstaller(final FirmwareStatePayload.Entry medium) {
        final int target = state == null ? -1 : state.installTargetSlot();
        send(FirmwareActionPayload.onMedium(computerPos, monitorPos, FirmwareActionPayload.ACTION_INSTALL, medium,
                target));
    }

    /** The rows of the boot page that list a disk, in order, from the first (client tests pick one by its key). */
    public List<Integer> diskRows() {
        final List<Integer> out = new ArrayList<>();
        if (state != null) {
            for (int row = 0; row < state.entries().size(); row++) {
                if (state.entries().get(row).kind() == FirmwareStatePayload.KIND_DISK) {
                    out.add(row);
                }
            }
        }
        return out;
    }

    /** Screen centre of the primary install action drawn on the last frame (client tests click it). */
    public int[] installButtonCenter() {
        return installHit == null ? new int[]{width / 2, height / 2}
                : new int[]{installHit[0] + installHit[2] / 2, installHit[1] + installHit[3] / 2};
    }

    // Render

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        rowHits.clear();
        bootHit = null;
        installHit = null;
        exitHit = null;
        final int x = this.leftPos;
        final int y = this.topPos;
        MonitorFrame.renderBody(g, x, y, W, H, era(), font, screenAddress());
        // The card's PXE agent takes the whole screen while its menu is up; the UEFI's list stays in its panel.
        if (network != null && kind == FirmwareKind.BLUE_BIOS) {
            network.renderAgent(g, font, x, y);
            return;
        }
        switch (kind) {
            case CLI_BIOS  -> renderCliBios(g, x, y, mouseX, mouseY);
            case BLUE_BIOS -> renderBlueBios(g, x, y, mouseX, mouseY);
            case UEFI      -> renderUefi(g, x, y, mouseX, mouseY);
        }
    }

    /** The machine's own generation, so the bezel is the monitor that machine would really have. */
    @Override
    @Nullable
    protected Era screenEra() {
        return this.getMenu().hardwareEra();
    }

    /**
     * The same, never null: a firmware whose machine cannot say its age is read back off the look it wears,
     * which is the one thing about it that always came from that age.
     */
    private Era era() {
        final Era said = this.screenEra();
        if (said != null) {
            return said;
        }
        return switch (kind) {
            case CLI_BIOS -> HardwareEra.VINTAGE;
            case BLUE_BIOS -> HardwareEra.LEGACY;
            case UEFI -> HardwareEra.STANDARD;
        };
    }

    private static boolean in(final int[] r, final double mx, final double my) {
        return r != null && mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
    }

    private String eraLabel() {
        final Era era = state == null ? null : EraCodecs.orNone(state.eraPlace());
        return era == null ? "-" : of(era.text());
    }

    // Vintage: green phosphor CLI BIOS

    private void renderCliBios(final GuiGraphics g, final int x, final int y, final int mouseX, final int mouseY) {
        g.fill(x, y, x + W, y + H, CLI.get().ground());
        border(g, x, y, CLI.get().dim());
        final int tx = x + FirmwareLayout.CLI_MARGIN;
        int ty = y + FirmwareLayout.CLI_TITLE_Y;
        final String title = Branding.biosBanner(era());
        Draw.text(g, font, title, tx, ty, CLI.get().bright());
        // The machine's name takes what is left of the line, cut short rather than drawn over the title.
        final int nameRoom = x + W - FirmwareLayout.CLI_MARGIN - (tx + font.width(title) + 10);
        final String name = font.width(machineName) > nameRoom ? trimTo(machineName, nameRoom) : machineName;
        Draw.text(g, font, name, x + W - font.width(name) - FirmwareLayout.CLI_MARGIN, ty, CLI.get().dim());
        ty += FirmwareLayout.CLI_TABS_DY;
        // Page "tabs" as a bracketed menu line.
        int px = tx;
        for (int i = 0; i < PAGES.length; i++) {
            final String label = (i == page ? "[" : " ") + of(PAGES[i]) + (i == page ? "]" : " ");
            tabHits[i] = new int[]{px, ty, font.width(label), FirmwareLayout.CLI_TAB_H};
            Draw.text(g, font, label, px, ty, i == page ? CLI.get().bright() : CLI.get().dim());
            px += font.width(label) + FirmwareLayout.CLI_TAB_GAP;
        }
        ty += FirmwareLayout.CLI_CONTENT_DY;
        if (page == PAGE_HARDWARE) {
            renderHardwareLines(g, tx, ty, FirmwareLayout.CLI_LINE_STEP, CLI.get().text(), CLI.get().bright(),
                    CLI.get().dim(), CLI.get().bright(), W - FirmwareLayout.CLI_CONTENT_WIDTH_MARGIN);
        } else if (page == PAGE_STORAGE) {
            renderStorageLines(g, tx, ty, FirmwareLayout.CLI_LINE_STEP, CLI.get().text(), CLI.get().bright(),
                    CLI.get().dim(), W - FirmwareLayout.CLI_CONTENT_WIDTH_MARGIN);
        } else {
            Draw.text(g, font, of(page == PAGE_ORDER ? BOOT_DEVICE_PRIORITY_LIST : BOOT_MENU_LIST), tx, ty,
                    CLI.get().text());
            ty += FirmwareLayout.CLI_LIST_HEADER_DY;
            final List<FirmwareStatePayload.Entry> rows = rows();
            if (state == null) {
                Draw.text(g, font, "  " + of(DETECTING_DRIVES_OLD), tx, ty, CLI.get().dim());
            } else if (rows.isEmpty()) {
                Draw.text(g, font, "  " + of(NO_BOOTABLE_FOUND_SENTENCE), tx, ty, CLI.get().dim());
            }
            for (int i = 0; i < rows.size(); i++) {
                final FirmwareStatePayload.Entry e = rows.get(i);
                final boolean sel = i == selected;
                final String mark = page == PAGE_ORDER && state.bootSlot() == e.ref()
                        && e.kind() == FirmwareStatePayload.KIND_DISK ? "*" : " ";
                final String line = (sel ? ">" : " ") + mark + (i + 1) + ". "
                        + of(BESIDE.with(e.label(), entryWhere(e)));
                rowHits.add(new int[]{tx, ty, W - FirmwareLayout.CLI_CONTENT_WIDTH_MARGIN, FirmwareLayout.ROW_H});
                Draw.text(g, font, line, tx, ty, e.bootable() || page == PAGE_ORDER
                        ? (sel ? CLI.get().bright() : CLI.get().text()) : CLI.get().dim());
                ty += FirmwareLayout.ROW_H;
            }
            ty += FirmwareLayout.CLI_BOOT_GAP_DY;
            final String boot = " " + of(page == PAGE_ORDER ? SET_FIRST : BOOT) + " ";
            bootHit = new int[]{tx, ty, font.width(boot) + 4, FirmwareLayout.CLI_BUTTON_H};
            g.fill(bootHit[0], bootHit[1], bootHit[0] + bootHit[2], bootHit[1] + bootHit[3],
                    in(bootHit, mouseX, mouseY) ? CLI.get().text() : CLI.get().bright());
            Draw.text(g, font, boot, bootHit[0] + 2, bootHit[1] + 3, CLI.get().ground());
            final String inst = " " + of(INSTALL_OS) + " ";
            installHit = new int[]{bootHit[0] + bootHit[2] + FirmwareLayout.CLI_BUTTON_GAP, ty,
                    font.width(inst) + 4, FirmwareLayout.CLI_BUTTON_H};
            g.fill(installHit[0], installHit[1], installHit[0] + installHit[2], installHit[1] + installHit[3],
                    in(installHit, mouseX, mouseY) ? CLI.get().text()
                            : (hasInstaller() ? CLI.get().bright() : CLI.get().dim()));
            Draw.text(g, font, inst, installHit[0] + 2, installHit[1] + 3, CLI.get().ground());
        }
        Draw.text(g, font, hintText(), tx, y + H - FirmwareLayout.CLI_HINT_BOTTOM_MARGIN, CLI.get().dim());
    }

    // Legacy: classic blue BIOS setup utility

    private void renderBlueBios(final GuiGraphics g, final int x, final int y, final int mouseX, final int mouseY) {
        g.fill(x, y, x + W, y + H, BIOS.get().ground());
        border(g, x, y, BIOS.get().border());
        g.fill(x, y, x + W, y + FirmwareLayout.BIOS_TITLE_BAR_H, BIOS.get().title());
        // The house that made the board, not the mod: no screen inside the fiction names the mod.
        drawCentered(g, of(SETUP_UTILITY.with(Branding.HARDWARE_HOUSE)), x + W / 2,
                y + FirmwareLayout.BIOS_TITLE_TEXT_Y, BIOS.get().ground());
        int px = x + FirmwareLayout.BIOS_TAB_X;
        for (int i = 0; i < PAGES.length; i++) {
            final String name = of(PAGES[i]);
            tabHits[i] = new int[]{px - 3, y + FirmwareLayout.BIOS_TAB_Y, font.width(name) + 6,
                    FirmwareLayout.BIOS_TAB_H};
            if (i == page) {
                g.fill(tabHits[i][0], tabHits[i][1], tabHits[i][0] + tabHits[i][2], tabHits[i][1] + tabHits[i][3],
                        BIOS.get().title());
            }
            Draw.text(g, font, name, px, y + FirmwareLayout.BIOS_TAB_TEXT_DY, i == page ? BIOS.get().ground()
                    : BIOS.get().dim());
            px += font.width(name) + FirmwareLayout.BIOS_TAB_GAP;
        }
        final String exit = of(EXIT);
        exitHit = new int[]{x + W - font.width(exit) - FirmwareLayout.BIOS_EXIT_MARGIN - 3,
                y + FirmwareLayout.BIOS_TAB_Y, font.width(exit) + 6, tabHits[0][3]};
        Draw.text(g, font, exit, x + W - font.width(exit) - FirmwareLayout.BIOS_EXIT_MARGIN,
                y + FirmwareLayout.BIOS_TAB_TEXT_DY, in(exitHit, mouseX, mouseY) ? BIOS.get().title()
                        : BIOS.get().dim());
        g.fill(x, y + FirmwareLayout.BIOS_RULE_Y, x + W, y + FirmwareLayout.BIOS_RULE_Y + 1, BIOS.get().border());

        final int top = y + FirmwareLayout.BIOS_CONTENT_TOP;
        final int boxW = FirmwareLayout.BIOS_BOX_W;
        final int boxX = x + FirmwareLayout.BIOS_BOX_X;
        final int helpX = x + FirmwareLayout.biosHelpX();
        final int helpW = FirmwareLayout.biosHelpW();
        final int boxH = FirmwareLayout.biosContentH();
        final int insetX = FirmwareLayout.BIOS_CONTENT_INSET_X;
        final int insetY = FirmwareLayout.BIOS_CONTENT_INSET_Y;
        final String help;
        if (page == PAGE_HARDWARE) {
            drawBox(g, boxX, top, boxW, boxH, of(SYSTEM_INFORMATION));
            renderHardwareLines(g, boxX + insetX, top + insetY, FirmwareLayout.BIOS_LINE_STEP, BIOS.get().text(),
                    BIOS.get().value(), BIOS.get().dim(), BIOS.get().amber(),
                    boxW - 2 * FirmwareLayout.BIOS_CONTENT_INSET_X);
            help = of(HARDWARE_HELP);
        } else if (page == PAGE_STORAGE) {
            drawBox(g, boxX, top, boxW, boxH, of(STORAGE_CONTROLLER));
            renderStorageLines(g, boxX + insetX, top + insetY, FirmwareLayout.BIOS_LINE_STEP, BIOS.get().text(),
                    BIOS.get().value(), BIOS.get().dim(), boxW - 2 * FirmwareLayout.BIOS_CONTENT_INSET_X);
            help = of(STORAGE_HELP);
        } else {
            drawBox(g, boxX, top, boxW, boxH, of(page == PAGE_ORDER ? BOOT_DEVICE_PRIORITY : BOOT_MENU));
            int ry = top + FirmwareLayout.BIOS_CONTENT_INSET_Y;
            final List<FirmwareStatePayload.Entry> rows = rows();
            if (state == null) {
                Draw.text(g, font, of(DETECTING_DEVICES), boxX + FirmwareLayout.BIOS_CONTENT_INSET_X, ry,
                        BIOS.get().dim());
                ry += FirmwareLayout.ROW_H; // the message occupies a row; the actions below must not land on it
            } else if (rows.isEmpty()) {
                Draw.text(g, font, of(NO_BOOTABLE), boxX + FirmwareLayout.BIOS_CONTENT_INSET_X, ry, BIOS.get().amber());
                ry += FirmwareLayout.ROW_H;
            }
            for (int i = 0; i < rows.size(); i++) {
                final FirmwareStatePayload.Entry e = rows.get(i);
                final boolean sel = i == selected;
                rowHits.add(new int[]{boxX + FirmwareLayout.BIOS_ROW_INSET, ry - FirmwareLayout.BIOS_ROW_INSET,
                        boxW - 2 * FirmwareLayout.BIOS_ROW_INSET, FirmwareLayout.ROW_H});
                if (sel) {
                    g.fill(boxX + FirmwareLayout.BIOS_ROW_INSET, ry - FirmwareLayout.BIOS_ROW_INSET,
                            boxX + boxW - FirmwareLayout.BIOS_ROW_INSET,
                            ry + FirmwareLayout.ROW_H - FirmwareLayout.BIOS_ROW_INSET, BIOS.get().selection());
                }
                final String order = page == PAGE_ORDER
                        ? (state.bootSlot() == e.ref() && e.kind() == FirmwareStatePayload.KIND_DISK
                                ? of(FIRST) + " " : "    ")
                        : "";
                Draw.text(g, font, order + of(e.label()), boxX + FirmwareLayout.BIOS_CONTENT_INSET_X, ry,
                        sel ? BIOS.get().ground() : (e.bootable() ? BIOS.get().text() : BIOS.get().dim()));
                final String right = of(e.kind() == FirmwareStatePayload.KIND_DISK ? DISK.with(e.ref())
                        : e.kind() == FirmwareStatePayload.KIND_NETWORK ? e.device() : DRIVE.text());
                Draw.text(g, font, right, boxX + boxW - font.width(right) - FirmwareLayout.BIOS_CONTENT_INSET_X, ry,
                        sel ? BIOS.get().ground() : BIOS.get().value());
                ry += FirmwareLayout.ROW_H;
            }
            ry += FirmwareLayout.BIOS_BOOT_GAP_DY;
            final String bootLabel = "> " + of(page == PAGE_ORDER ? SET_AS_FIRST : BOOT_SELECTED);
            bootHit = new int[]{boxX + FirmwareLayout.BIOS_ROW_INSET, ry - FirmwareLayout.BIOS_BUTTON_Y_OFFSET,
                    boxW - 2 * FirmwareLayout.BIOS_ROW_INSET, FirmwareLayout.BIOS_BUTTON_H};
            if (in(bootHit, mouseX, mouseY)) {
                g.fill(bootHit[0], bootHit[1], bootHit[0] + bootHit[2], bootHit[1] + bootHit[3],
                        BIOS.get().selection());
            }
            Draw.text(g, font, bootLabel, bootHit[0] + 6, bootHit[1] + 3,
                    in(bootHit, mouseX, mouseY) ? BIOS.get().ground() : BIOS.get().amber());
            ry += FirmwareLayout.BIOS_BUTTON_ROW_GAP;
            installHit = new int[]{boxX + FirmwareLayout.BIOS_ROW_INSET, ry - FirmwareLayout.BIOS_BUTTON_Y_OFFSET,
                    boxW - 2 * FirmwareLayout.BIOS_ROW_INSET, FirmwareLayout.BIOS_BUTTON_H};
            if (in(installHit, mouseX, mouseY)) {
                g.fill(installHit[0], installHit[1], installHit[0] + installHit[2], installHit[1] + installHit[3],
                        BIOS.get().selection());
            }
            Draw.text(g, font, "> " + of(INSTALL_SYSTEM), installHit[0] + 6, installHit[1] + 3,
                    in(installHit, mouseX, mouseY) ? BIOS.get().ground()
                            : (hasInstaller() ? BIOS.get().amber() : BIOS.get().dim()));
            final FirmwareStatePayload.Entry chosen = selectedEntry();
            help = of(page == PAGE_ORDER ? ORDER_HELP.text()
                    : chosen != null && chosen.kind() == FirmwareStatePayload.KIND_NETWORK ? NET_HELP.text()
                    : BOOT_HELP.with(state == null ? "-" : Integer.toString(state.installTargetSlot())));
        }
        drawBox(g, helpX, top, helpW, boxH, of(ITEM_HELP));
        drawWrapped(g, help, helpX + FirmwareLayout.BIOS_HELP_TEXT_X_INSET, top + FirmwareLayout.BIOS_CONTENT_INSET_Y,
                helpW - FirmwareLayout.BIOS_HELP_TEXT_WIDTH_MARGIN, BIOS.get().dim());
        g.fill(x, y + H - FirmwareLayout.BIOS_FOOT_H, x + W, y + H, BIOS.get().title());
        Draw.text(g, font, hintText(), x + FirmwareLayout.BIOS_CONTENT_INSET_X,
                y + H - FirmwareLayout.BIOS_FOOT_TEXT_DY, BIOS.get().ground());
    }

    private void drawBox(final GuiGraphics g, final int x, final int y, final int w, final int h, final String header) {
        g.fill(x, y, x + w, y + 1, BIOS.get().border());
        g.fill(x, y + h - 1, x + w, y + h, BIOS.get().border());
        g.fill(x, y, x + 1, y + h, BIOS.get().border());
        g.fill(x + w - 1, y, x + w, y + h, BIOS.get().border());
        g.fill(x + 1, y + 1, x + w - 1, y + FirmwareLayout.BIOS_BOX_HEADER_H, BIOS.get().border());
        Draw.text(g, font, header, x + FirmwareLayout.BIOS_BOX_HEADER_TEXT_X, y + FirmwareLayout.BIOS_BOX_HEADER_TEXT_Y,
                BIOS.get().ground());
    }

    // Standard: modern UEFI boot manager

    private void renderUefi(final GuiGraphics g, final int x, final int y, final int mouseX, final int mouseY) {
        g.fill(x, y, x + W, y + H, UEFI.get().ground());
        border(g, x, y, UEFI.get().placeholder());
        g.fill(x, y, x + W, y + FirmwareLayout.UEFI_HEAD_H, UEFI.get().head());
        g.fill(x, y + FirmwareLayout.UEFI_HEAD_H, x + W, y + FirmwareLayout.UEFI_HEAD_H + FirmwareLayout.UEFI_ACCENT_H,
                UEFI.get().accent());
        Draw.text(g, font, Branding.HARDWARE_HOUSE, x + FirmwareLayout.UEFI_HEADER_TEXT_X,
                y + FirmwareLayout.UEFI_HEADER_TEXT_Y, UEFI.get().text());
        /*
         * The firmware's own version, from the one place that decides it, so this header and the self-test
         * that ran before it cannot disagree about which firmware the player is looking at.
         */
        final String version = "UEFI " + Branding.biosVersion(era());
        Draw.text(g, font, version, x + W - font.width(version) - FirmwareLayout.UEFI_HEADER_TEXT_X,
                y + FirmwareLayout.UEFI_HEADER_TEXT_Y, UEFI.get().dim());

        final int top = y + FirmwareLayout.UEFI_CONTENT_TOP;
        final int navX = x + FirmwareLayout.UEFI_NAV_X;
        final int navW = FirmwareLayout.UEFI_NAV_W;
        final int mainX = x + FirmwareLayout.uefiMainX();
        final int mainW = FirmwareLayout.uefiMainW();
        final int panelH = FirmwareLayout.uefiPanelH();
        g.fill(navX, top, navX + navW, top + panelH, UEFI.get().head());
        int ny = top + FirmwareLayout.UEFI_NAV_ROW_DY;
        final TextKey[] navLabels = {BOOT_MANAGER, PAGE_BOOT_ORDER, PAGE_HARDWARE_NAME};
        for (int i = 0; i < navLabels.length; i++) {
            final int itemTop = ny - FirmwareLayout.UEFI_NAV_ITEM_RISE;
            tabHits[i] = new int[]{navX, itemTop, navW, FirmwareLayout.UEFI_NAV_ITEM_H};
            if (i == page) {
                g.fill(navX, itemTop, navX + navW, itemTop + FirmwareLayout.UEFI_NAV_ITEM_H, UEFI.get().accent());
            }
            Draw.text(g, font, of(navLabels[i]), navX + FirmwareLayout.UEFI_NAV_TEXT_X,
                    ny + FirmwareLayout.UEFI_NAV_TEXT_DY, i == page ? UEFI.get().onAccent() : UEFI.get().key());
            ny += FirmwareLayout.UEFI_NAV_ROW_PITCH;
        }
        final int exitY = top + panelH - FirmwareLayout.UEFI_EXIT_BOTTOM_MARGIN;
        exitHit = new int[]{navX, exitY - FirmwareLayout.UEFI_NAV_TEXT_DY - FirmwareLayout.UEFI_NAV_ITEM_RISE, navW,
                FirmwareLayout.UEFI_NAV_ITEM_H};
        final boolean overExit = in(exitHit, mouseX, mouseY);
        if (overExit) {
            g.fill(exitHit[0], exitHit[1], exitHit[0] + exitHit[2], exitHit[1] + exitHit[3], UEFI.get().accent());
        }
        Draw.text(g, font, of(EXIT), navX + FirmwareLayout.UEFI_NAV_TEXT_X, exitY,
                overExit ? UEFI.get().onAccent() : UEFI.get().dim());

        final int uefiInsetX = FirmwareLayout.UEFI_CONTENT_INSET_X;
        final int uefiInsetY = FirmwareLayout.UEFI_CONTENT_INSET_Y;
        if (page == PAGE_HARDWARE) {
            panel(g, mainX, top, mainW, panelH, of(SYSTEM_INFORMATION));
            renderHardwareLines(g, mainX + uefiInsetX, top + uefiInsetY, FirmwareLayout.UEFI_LINE_STEP,
                    UEFI.get().key(), UEFI.get().text(), UEFI.get().dim(), UEFI.get().amber(),
                    mainW - FirmwareLayout.UEFI_CONTENT_WIDTH_MARGIN);
        } else if (page == PAGE_STORAGE) {
            panel(g, mainX, top, mainW, panelH, of(STORAGE_CONTROLLER));
            renderStorageLines(g, mainX + uefiInsetX, top + uefiInsetY, FirmwareLayout.UEFI_LINE_STEP,
                    UEFI.get().key(), UEFI.get().text(), UEFI.get().dim(),
                    mainW - FirmwareLayout.UEFI_CONTENT_WIDTH_MARGIN);
        } else if (network != null) {
            panel(g, mainX, top, mainW, panelH, network.httpTitle());
            network.renderHttp(g, font, mainX, top, mainW, panelH, mouseX, mouseY);
        } else {
            panel(g, mainX, top, mainW, panelH, of(page == PAGE_ORDER ? PAGE_BOOT_ORDER : BOOT_MANAGER));
            int ry = top + FirmwareLayout.UEFI_LIST_TOP_DY;
            final List<FirmwareStatePayload.Entry> rows = rows();
            if (state == null) {
                Draw.text(g, font, of(SCANNING_DEVICES), mainX + FirmwareLayout.UEFI_CONTENT_INSET_X,
                        ry + FirmwareLayout.UEFI_LIST_MSG_DY, UEFI.get().dim());
            } else if (rows.isEmpty()) {
                Draw.text(g, font, of(NO_BOOTABLE), mainX + FirmwareLayout.UEFI_CONTENT_INSET_X,
                        ry + FirmwareLayout.UEFI_LIST_MSG_DY, UEFI.get().amber());
            }
            /*
             * The action buttons sit at a fixed height at the foot of the panel, so the list has to stop
             * above them. Drawing past this point put BOOT and INSTALL TO DISK on top of real rows.
             */
            final int listBottom = top + panelH - FirmwareLayout.UEFI_LIST_BOTTOM_MARGIN
                    - FirmwareLayout.UEFI_LIST_BOTTOM_GAP;
            for (int i = 0; i < rows.size(); i++) {
                if (ry + FirmwareLayout.ROW_H + 2 > listBottom) {
                    // Say that the list is cut off; a device silently missing reads as a missing device.
                    final String more = of(MORE.with(rows.size() - i));
                    Draw.text(g, font, more, mainX + FirmwareLayout.UEFI_MORE_X,
                            listBottom - FirmwareLayout.UEFI_MORE_ABOVE, UEFI.get().dim());
                    break;
                }
                final FirmwareStatePayload.Entry e = rows.get(i);
                final boolean sel = i == selected;
                rowHits.add(new int[]{mainX + FirmwareLayout.UEFI_ROW_INSET, ry,
                        mainW - 2 * FirmwareLayout.UEFI_ROW_INSET,
                        FirmwareLayout.ROW_H + FirmwareLayout.UEFI_ROW_H_BONUS});
                g.fill(mainX + FirmwareLayout.UEFI_ROW_INSET, ry, mainX + mainW - FirmwareLayout.UEFI_ROW_INSET,
                        ry + FirmwareLayout.ROW_H + FirmwareLayout.UEFI_ROW_H_BONUS,
                        sel ? UEFI.get().selection() : UEFI.get().placeholder());
                if (sel) {
                    g.fill(mainX + FirmwareLayout.UEFI_ROW_INSET, ry,
                            mainX + FirmwareLayout.UEFI_ROW_INSET + FirmwareLayout.UEFI_ROW_ACCENT_W,
                            ry + FirmwareLayout.ROW_H + FirmwareLayout.UEFI_ROW_H_BONUS, UEFI.get().accent());
                }
                final int dot = e.kind() == FirmwareStatePayload.KIND_DISK
                        ? (e.bootable() ? UEFI.get().ok() : UEFI.get().dim())
                        : (e.bootable() ? UEFI.get().amber() : UEFI.get().dim());
                g.fill(mainX + FirmwareLayout.UEFI_DOT_X, ry + FirmwareLayout.UEFI_DOT_DY,
                        mainX + FirmwareLayout.UEFI_DOT_X + FirmwareLayout.UEFI_DOT_W,
                        ry + FirmwareLayout.UEFI_DOT_DY + FirmwareLayout.UEFI_DOT_H, dot);
                final String first = page == PAGE_ORDER && state.bootSlot() == e.ref()
                        && e.kind() == FirmwareStatePayload.KIND_DISK ? "  " + of(FIRST_TAG) : "";
                Draw.text(g, font, of(e.label()) + first, mainX + FirmwareLayout.UEFI_LABEL_X,
                        ry + FirmwareLayout.UEFI_LABEL_DY,
                        e.bootable() || page == PAGE_ORDER ? UEFI.get().text() : UEFI.get().dim());
                final String detail = entryWhere(e);
                final String shown = font.width(detail) > mainW - FirmwareLayout.UEFI_DETAIL_WIDTH_MARGIN
                        ? trimTo(detail, mainW - FirmwareLayout.UEFI_DETAIL_WIDTH_MARGIN) : detail;
                Draw.text(g, font, shown, mainX + mainW - font.width(shown) - FirmwareLayout.UEFI_DETAIL_RIGHT_MARGIN,
                        ry + FirmwareLayout.UEFI_LABEL_DY, UEFI.get().dim());
                ry += FirmwareLayout.ROW_H + FirmwareLayout.UEFI_ROW_PITCH_GAP;
            }
            final int by = top + panelH - FirmwareLayout.UEFI_ACTION_BOTTOM_MARGIN;
            final String bootLabel = of(page == PAGE_ORDER ? SET_FIRST : BOOT);
            bootHit = new int[]{mainX + FirmwareLayout.UEFI_BOOT_BTN_X, by, FirmwareLayout.UEFI_BOOT_BTN_W,
                    FirmwareLayout.UEFI_ACTION_BTN_H};
            g.fill(bootHit[0], bootHit[1], bootHit[0] + bootHit[2], bootHit[1] + bootHit[3],
                    in(bootHit, mouseX, mouseY) ? UEFI.get().text() : UEFI.get().accent());
            drawCentered(g, bootLabel, bootHit[0] + bootHit[2] / 2, by + FirmwareLayout.UEFI_ACTION_LABEL_DY,
                    UEFI.get().onAccent());
            installHit = new int[]{mainX + FirmwareLayout.UEFI_INSTALL_BTN_X, by, FirmwareLayout.UEFI_INSTALL_BTN_W,
                    FirmwareLayout.UEFI_ACTION_BTN_H};
            g.fill(installHit[0], installHit[1], installHit[0] + installHit[2], installHit[1] + installHit[3],
                    in(installHit, mouseX, mouseY) ? UEFI.get().text()
                            : (hasInstaller() ? UEFI.get().accent() : UEFI.get().placeholder()));
            drawCentered(g, of(INSTALL_TO_DISK), installHit[0] + installHit[2] / 2,
                    by + FirmwareLayout.UEFI_ACTION_LABEL_DY,
                    hasInstaller() || in(installHit, mouseX, mouseY) ? UEFI.get().onAccent() : UEFI.get().dim());
        }
        g.fill(x, y + H - FirmwareLayout.UEFI_FOOT_H, x + W, y + H, UEFI.get().head());
        final String hint = hintText();
        Draw.text(g, font, hint, x + W - font.width(hint) - FirmwareLayout.UEFI_HEADER_TEXT_X,
                y + H - FirmwareLayout.UEFI_FOOT_TEXT_DY, UEFI.get().dim());
    }

    private void panel(final GuiGraphics g, final int x, final int y, final int w, final int h, final String header) {
        final int headerH = FirmwareLayout.UEFI_PANEL_HEADER_H;
        g.fill(x, y, x + w, y + h, UEFI.get().panel());
        g.fill(x, y, x + w, y + headerH, UEFI.get().placeholder());
        g.fill(x, y, x + FirmwareLayout.UEFI_PANEL_ACCENT_W, y + headerH, UEFI.get().accent());
        Draw.text(g, font, header, x + FirmwareLayout.UEFI_PANEL_HEADER_TEXT_X,
                y + FirmwareLayout.UEFI_PANEL_HEADER_TEXT_Y, UEFI.get().text());
    }

    // Shared helpers

    /** The hardware page's key/value lines in the caller's palette, a degraded power supply in its warning colour. */
    private void renderHardwareLines(final GuiGraphics g, final int x, final int y, final int lh,
                                     final int keyColor, final int valueColor, final int dimColor,
                                     final int warnColor, final int width) {
        int ty = y;
        final FirmwareStatePayload.Machine machine = state == null ? null : state.machine();
        final String detecting = of(DETECTING);
        /*
         * What the firmware found, in its own words: the processor by model with its instruction set beside it,
         * memory in megabytes with the slots it fills, the board, the video card, and the monitors really
         * linked out of the board's ports. This page used to say "connected" whether one was or not.
         */
        final String cpu = machine == null || machine.cpuName().isEmpty() ? detecting : of(machine.cpuName());
        final String arch = machine == null || !machine.hasCpu() ? detecting
                : of(ARCH_BITS.with(machine.cpuArch(), machine.cpuBits()));
        final String cores = machine == null || !machine.hasCpu() ? detecting
                : of(CORES_AT.with(machine.cores(), machine.cpuMhz()));
        final String ram = machine == null ? detecting
                : of(RAM_SLOTS.with(machine.ramMb(), machine.ramModules(), machine.ramSlots()));
        final String video = machine == null || machine.gpuName().isEmpty() ? of(NONE) : of(machine.gpuName());
        final String board = machine == null || machine.boardName().isEmpty() ? detecting : of(machine.boardName());
        final String monitors = machine == null ? detecting
                : of(MONITORS_PORTS.with(machine.monitors(), machine.ports()));
        final String target = of(state == null || state.installTargetSlot() < 0 ? NO_DISK.text()
                : DISK.with(state.installTargetSlot()));
        final List<String[]> rows = new ArrayList<>(List.of(
                new String[] {of(LABEL_PROCESSOR), cpu},
                new String[] {of(LABEL_ISA), arch},
                new String[] {of(LABEL_CORES), cores},
                new String[] {of(LABEL_MEMORY), ram},
                /* The newest firmware calls the card graphics; the boards before it called it the video adapter. */
                new String[] {of(kind == FirmwareKind.UEFI ? LABEL_GRAPHICS : LABEL_VIDEO), video},
                new String[] {of(LABEL_BOARD), board},
                new String[] {of(LABEL_MONITORS), monitors},
                new String[] {of(LABEL_HARDWARE_ERA), eraLabel()},
                new String[] {of(LABEL_BOOT_DISK), bootDiskLine()},
                new String[] {of(LABEL_INSTALL_TARGET), target}));
        // The processor's temperature and the case fans that turn, as real BIOSes show them.
        final FirmwareStatePayload.Thermal thermal = state == null ? null : state.thermal();
        if (thermal != null) {
            rows.add(new String[] {of(LABEL_CPU_TEMPERATURE), thermal.fanSeats() > 0
                    ? of(CPU_TEMPERATURE_FANS.with(thermal.celsius(), thermal.fans(), thermal.fanSeats()))
                    : of(CPU_TEMPERATURE.with(thermal.celsius()))});
        }
        // Last, so it is the line a degraded supply turns to the warning colour.
        rows.add(new String[] {of(LABEL_POWER_SUPPLY), psuLine()});
        final String[][] kv = rows.toArray(String[][]::new);
        /*
         * The values start at a column and end where the page does. A board and a graphics card are named by
         * whoever made them, at whatever length they chose, and drawn at full length they ran out of the page
         * and across the help panel beside it.
         */
        final int valueAt = Math.min(FirmwareLayout.VALUE_COLUMN, width / 2);
        final int room = Math.max(20, width - valueAt);
        for (int row = 0; row < kv.length; row++) {
            final String[] pair = kv[row];
            Draw.text(g, font, InstallerFrames.clip(font, pair[0], valueAt - 6), x, ty, keyColor);
            final boolean warns = row == kv.length - 1 && psuNeedsAttention();
            Draw.text(g, font, InstallerFrames.clip(font, pair[1], room), x + valueAt, ty,
                    warns ? warnColor : detecting.equals(pair[1]) ? dimColor : valueColor);
            ty += lh;
        }
    }

    /*
     * The power supply as each firmware read it out: the text BIOS its name, its wear and its state; the blue BIOS
     * its wear alone; the UEFI its name and its wear. A redundant supply short of a unit says how many failed.
     */
    private String psuLine() {
        final FirmwareStatePayload.Psu psu = state == null ? null : state.psu();
        if (psu == null) {
            return of(NONE);
        }
        final String name = of(psu.name());
        if (!ComputersServerConfig.psuFailures()) {
            return name;
        }
        final PsuSpec spec = psu.spec();
        final PsuCondition condition = psu.condition();
        final int failed = condition.failedUnits(spec);
        final String worn = failed > 0 ? of(PsuTexts.NOTE_UNITS.with(failed, spec.units()))
                : of(PSU_WORN.with(PsuTexts.percent(condition.worst(spec))));
        return switch (kind) {
            case CLI_BIOS -> of((condition.degraded(spec) ? PSU_LINE_DEGRADED : PSU_LINE).with(name, worn));
            case BLUE_BIOS -> worn;
            case UEFI -> of(PSU_LINE_NAMED.with(name, worn));
        };
    }

    private boolean psuNeedsAttention() {
        final FirmwareStatePayload.Psu psu = state == null ? null : state.psu();
        return psu != null && psu.condition().degraded(psu.spec());
    }

    /**
     * The storage controller page: the array this machine's bay runs, and what each mode would give.
     * Drawn in whichever era palette the caller passes, exactly like the hardware page, so all three
     * firmware looks get it without three copies of the logic.
     */
    private void renderStorageLines(final GuiGraphics g, final int x, final int y, final int lh,
                                    final int keyColor, final int valueColor, final int dimColor,
                                    final int maxWidth) {
        final FirmwareStatePayload.RaidInfo raid = state == null ? null : state.raid();
        int ty = y;
        if (raid == null || !raid.present()) {
            Draw.text(g, font, of(NO_CONTROLLER), x, ty, dimColor);
            /*
             * Wrapped to the panel: this sentence is longer than the box, and drawn as one line it ran
             * straight through the border and over the help panel beside it.
             */
            ty += lh;
            for (final FormattedCharSequence line : font.split(GameText.component(MOUNT_CONTROLLER), maxWidth)) {
                Draw.text(g, font, line, x, ty, dimColor);
                ty += lh;
            }
            return;
        }
        final boolean degraded = raid.members() > 0 && raid.drives() < raid.members();
        final String health = of(raid.members() == 0 ? UNCONFIGURED : degraded ? DEGRADED : HEALTHY);
        Draw.text(g, font, of(LABEL_CONTROLLER), x, ty, keyColor);
        Draw.text(g, font, of(RAID_CONTROLLER), x + FirmwareLayout.VALUE_COLUMN, ty, valueColor);
        ty += lh;
        Draw.text(g, font, of(LABEL_MEMBER_DRIVES), x, ty, keyColor);
        Draw.text(g, font, raid.members() > 0 ? of(COUNT_OF.with(raid.drives(), raid.members()))
                        : Integer.toString(raid.drives()), x + FirmwareLayout.VALUE_COLUMN, ty, valueColor);
        ty += lh;
        Draw.text(g, font, of(LABEL_ARRAY_STATE), x, ty, keyColor);
        Draw.text(g, font, health, x + FirmwareLayout.VALUE_COLUMN, ty,
                degraded ? STORAGE.get().degraded() : valueColor);
        ty += lh + 4;
        Draw.text(g, font, of(ARRAY_MODE), x, ty, dimColor);
        ty += lh;
        storageRowY = ty;
        storageRowH = lh;
        // The server sends one capacity per mode, in the order the modes are declared, which is the order listed here.
        int row = 0;
        for (final RaidMode mode : RaidMode.values()) {
            final boolean current = mode.id() == raid.mode();
            final boolean usable = mode == RaidMode.NONE || raid.drives() >= mode.minDrives();
            final long capacity = row < raid.capacities().size() ? raid.capacities().get(row) : 0L;
            final String label = (storageSel == mode ? "> " : "  ")
                    + (mode == RaidMode.NONE ? of(NONE_INDEPENDENT) : mode.name());
            final String strength = switch (mode) {
                case NONE -> "";
                case RAID0 -> "  " + of(RAID0_STRENGTH);
                case RAID1 -> "  " + of(RAID1_STRENGTH);
                case RAID5 -> "  " + of(RAID5_STRENGTH);
            };
            final String detail = !usable ? of(NEEDS_DRIVES.with(mode.minDrives()))
                    : of(CAPACITY_ITEMS.with(capacity)) + strength;
            Draw.text(g, font, label, x, ty, current ? STORAGE.get().current() : usable ? valueColor : dimColor);
            Draw.text(g, font, detail, x + FirmwareLayout.DETAIL_COLUMN, ty, dimColor);
            ty += lh;
            row++;
        }
        Draw.text(g, font, of(APPLIES_MODE), x, ty + 4, dimColor);
    }

    private String trimTo(final String s, final int maxW) {
        String out = s;
        while (out.length() > 3 && font.width(out + "..") > maxW) {
            out = out.substring(0, out.length() - 1);
        }
        return out + "..";
    }

    private void border(final GuiGraphics g, final int x, final int y, final int color) {
        g.fill(x - 1, y - 1, x + W + 1, y, color);
        g.fill(x - 1, y + H, x + W + 1, y + H + 1, color);
        g.fill(x - 1, y, x, y + H, color);
        g.fill(x + W, y, x + W + 1, y + H, color);
    }

    private void drawCentered(final GuiGraphics g, final String s, final int cx, final int y, final int color) {
        Draw.text(g, font, s, cx - font.width(s) / 2, y, color);
    }

    private void drawWrapped(final GuiGraphics g, final String text, final int x, final int y,
                             final int maxW, final int color) {
        final StringBuilder lineBuf = new StringBuilder();
        int ly = y;
        for (final String word : text.split(" ")) {
            final String trial = lineBuf.isEmpty() ? word : lineBuf + " " + word;
            if (font.width(trial) > maxW && !lineBuf.isEmpty()) {
                Draw.text(g, font, lineBuf.toString(), x, ly, color);
                ly += 10;
                lineBuf.setLength(0);
                lineBuf.append(word);
            } else {
                lineBuf.setLength(0);
                lineBuf.append(trial);
            }
        }
        if (!lineBuf.isEmpty()) {
            Draw.text(g, font, lineBuf.toString(), x, ly, color);
        }
    }

    // Input

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (network != null && clickedNetwork(mouseX, mouseY)) {
            return true;
        }
        for (int i = 0; i < tabHits.length; i++) {
            if (in(tabHits[i], mouseX, mouseY)) {
                page = i;
                pageTurned();
                return true;
            }
        }
        for (int i = 0; i < rowHits.size(); i++) {
            if (in(rowHits.get(i), mouseX, mouseY)) {
                if (selected == i) {
                    activateSelected(); // a second click on the selected row activates it
                } else {
                    selected = i;
                }
                return true;
            }
        }
        if (in(bootHit, mouseX, mouseY)) {
            activateSelected();
            return true;
        }
        if (in(installHit, mouseX, mouseY)) {
            install();
            return true;
        }
        if (in(exitHit, mouseX, mouseY)) {
            onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /*
     * A click while the Mirror's menu is up: a row picks it and a second click boots it, INSTALL boots, BACK goes back
     * to the setup. On the UEFI the side's pages and Exit still answer, and leave the menu; answers whether the click
     * was the menu's to take.
     */
    private boolean clickedNetwork(final double mouseX, final double mouseY) {
        final NetBootMenu menu = this.network;
        final int row = menu.rowAt(mouseX, mouseY);
        if (row >= 0) {
            if (menu.pick(row)) {
                chooseNetwork();
            }
            return true;
        }
        if (menu.overInstall(mouseX, mouseY)) {
            chooseNetwork();
            return true;
        }
        if (menu.overBack(mouseX, mouseY)) {
            this.network = null;
            return true;
        }
        if (kind == FirmwareKind.BLUE_BIOS) {
            return true; // the agent's screen has nothing else to click
        }
        for (final int[] tab : tabHits) {
            if (in(tab, mouseX, mouseY)) {
                this.network = null;
                return false;
            }
        }
        if (in(exitHit, mouseX, mouseY)) {
            this.network = null;
            return false;
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX,
                                 final double scrollY) {
        if (network != null && scrollY != 0) {
            network.move(scrollY > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(final int key, final int scan, final int mods) {
        if (network != null) {
            switch (key) {
                case 256 -> network = null; // ESC: back to the setup
                case 265 -> network.move(-1);
                case 264 -> network.move(1);
                case 257, 335 -> chooseNetwork();
                default -> {
                }
            }
            return true;
        }
        switch (key) {
            case 256 -> { // ESC
                onClose();
                return true;
            }
            case 258 -> { // Tab
                page = (page + 1) % PAGES.length;
                pageTurned();
                return true;
            }
            case 265 -> { // Up
                if (page == PAGE_STORAGE) {
                    storageSel = storageSel.previous();
                    raidArmed = false;
                } else {
                    selected = Math.max(0, selected - 1);
                }
                confirmFormatRef = Long.MIN_VALUE;
                return true;
            }
            case 264 -> { // Down
                if (page == PAGE_STORAGE) {
                    storageSel = storageSel.next();
                    raidArmed = false;
                } else {
                    selected = Math.min(Math.max(0, rows().size() - 1), selected + 1);
                }
                confirmFormatRef = Long.MIN_VALUE;
                return true;
            }
            case 257, 335 -> { // Enter
                activateSelected();
                return true;
            }
            case 70 -> { // F: format the selected disk (pressed twice, the first press only arms it)
                formatSelected();
                return true;
            }
            default -> {
                if (key >= 49 && key <= 57) { // digits 1-9 select a row
                    final int idx = key - 49;
                    if (idx < rows().size()) {
                        selected = idx;
                    }
                    return true;
                }
            }
        }
        return super.keyPressed(key, scan, mods);
    }

    // Formatting asks twice: the first F arms the confirmation on that disk, the second one erases it.
    private long confirmFormatRef = Long.MIN_VALUE;

    private void formatSelected() {
        final FirmwareStatePayload.Entry e = selectedEntry();
        if (e == null || e.kind() != FirmwareStatePayload.KIND_DISK
                || (page != PAGE_BOOT && page != PAGE_ORDER)) {
            return;
        }
        if (confirmFormatRef != e.ref()) {
            confirmFormatRef = e.ref();
            return;
        }
        confirmFormatRef = Long.MIN_VALUE;
        send(FirmwareActionPayload.of(computerPos, monitorPos,
                FirmwareActionPayload.ACTION_FORMAT, e.ref(), -1));
    }

    /** The bottom-row hint, warning while a format confirmation is armed on the selected disk. */
    private String hintText() {
        if (System.currentTimeMillis() < noticeUntil) {
            return notice;
        }
        if (page == PAGE_STORAGE && raidArmed) {
            return of(RAID_ARMED);
        }
        final FirmwareStatePayload.Entry e = selectedEntry();
        if (e != null && e.kind() == FirmwareStatePayload.KIND_DISK && confirmFormatRef == e.ref()) {
            return of(FORMAT_ARMED);
        }
        return of(SETUP_KEYS);
    }

    /* A page turned to: nothing armed, and the storage page highlights the array's mode, so Enter alone keeps it. */
    private void pageTurned() {
        selected = 0;
        confirmFormatRef = Long.MIN_VALUE;
        storageSel = currentRaid();
        raidArmed = false;
    }

    /* The mode the machine's array is in now; independent volumes before the machine has said. */
    private RaidMode currentRaid() {
        return state == null ? RaidMode.NONE : RaidMode.find(state.raid().mode());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Vintage's look, in greys the monitor's tube lights: the ground, its text, the bright lines and the dim ones. */
    private record Cli(int ground, int text, int bright, int dim) {
    }

    /**
     * Legacy's classic blue setup: the ground, the title bar, the frame, the text, a value, what wants the eye, the
     * quiet lines, and the bar of the chosen line.
     */
    record Bios(int ground, int title, int border, int text, int value, int amber, int dim, int selection) {
    }

    /**
     * Standard's graphical boot manager: the ground, the head bar, a panel, a placeholder, the text, the keys, the
     * accent, what wants the eye, what is fine, the quiet lines, the chosen row, and the words written on the
     * accent.
     */
    record Uefi(int ground, int head, int panel, int placeholder, int text, int key, int accent, int amber,
                        int ok, int dim, int selection, int onAccent) {
    }

    /** The storage controller's page in any look: an array that has lost a drive, and the mode in force. */
    private record Storage(int degraded, int current) {
    }
}
