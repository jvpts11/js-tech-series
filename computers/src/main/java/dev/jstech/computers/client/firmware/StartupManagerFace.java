/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

/**
 * The Startup Manager of the Transition's and the Standard's Quinces (computers/docs/design/quince.md): on the grey of
 * a Quince that is starting, everything it could start from in a row, a light over the one picked and an arrow under it
 * that starts it, or with Control held starts it now and from then on.
 */
@PaletteHolder
final class StartupManagerFace extends AbstractHouseFace {

    private int at;

    private static final Palette<Grey> GREY = Palettes.declare(JsComputers.MODID, "firmware/startup_manager",
            new Grey(0xFFB8B8BC, 0x30FFFFFF, 0xFF2A2A2E, 0xFF66666C, 0xFF4A4A50, 0xFF5A5A60, 0xFF6A6A70, 0xFF8E8E94,
                    0xFFE4E4EA, 0xFFD2D2DA));

    private static final ResourceLocation DISK = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "textures/gui/quince/disk_flat.png");
    private static final int DISK_SIZE = 40;
    private static final float DISK_SCALE = 1.334f;
    private static final int PITCH = 96;
    private static final int MOST = 5;
    private static final int LIGHT_W = 80;
    private static final int LIGHT_Y = 108;
    private static final int LIGHT_H = 92;
    private static final int PICTURE_Y = 140;
    private static final int NAME_Y = 172;
    private static final int SIZE_Y = 184;
    private static final int ARROW_Y = 206;
    private static final int ARROW_W = 14;
    private static final int ARROW_H = 8;
    private static final int FOOT_Y = 300;
    private static final int DISC_R = 20;

    @Override
    public void shares(final SharedFields fields) {
        fields.number("at", () -> at, to -> at = Math.max(0, to));
    }

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        final Grey g = GREY.get();
        c.fill(0, 0, W, H, g.ground());
        final List<FirmwareStatePayload.Entry> all = volumes(setup);
        if (all.isEmpty()) {
            HousePen.middle(c, words(HouseTexts.SM_NOTHING), W / 2, NAME_Y, W - 20, g.name());
            return;
        }
        at = Math.clamp(at, 0, all.size() - 1);
        final int from = Math.clamp(at - MOST + 1, 0, Math.max(0, all.size() - MOST));
        final int shown = Math.min(MOST, all.size() - from);
        final int x0 = (W - shown * PITCH) / 2;
        for (int i = 0; i < shown; i++) {
            final int place = from + i;
            final FirmwareStatePayload.Entry e = all.get(place);
            final int middle = x0 + PITCH / 2 + i * PITCH;
            if (place == at) {
                c.fill(middle - LIGHT_W / 2, LIGHT_Y, LIGHT_W, LIGHT_H, g.light());
                arrow(c, middle);
                c.answers(middle - ARROW_W, ARROW_Y - 4, ARROW_W * 2, ARROW_H + 8, () -> start(setup));
            }
            volume(c, e, middle);
            c.answers(middle - LIGHT_W / 2, LIGHT_Y, LIGHT_W, LIGHT_H, () -> at = place);
        }
        HousePen.middle(c, words(HouseTexts.SM_ALWAYS), W / 2, FOOT_Y, W - 20, g.foot());
    }

    @Override
    void pressed(final int key, final Setup setup) {
        final int count = volumes(setup).size();
        if (count == 0) {
            return;
        }
        switch (key) {
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_UP -> at = Math.floorMod(at - 1, count);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_DOWN -> at = Math.floorMod(at + 1, count);
            default -> {
                if (enter(key)) {
                    start(setup);
                }
            }
        }
    }

    @Override
    public NetColours network() {
        final Grey g = GREY.get();
        return new NetColours(g.ground(), g.shine(), g.shade(), g.arrow(), g.shine(), g.name(), g.size());
    }

    private void start(final Setup setup) {
        final List<FirmwareStatePayload.Entry> all = volumes(setup);
        final FirmwareStatePayload.Entry e = all.get(Math.clamp(at, 0, all.size() - 1));
        if (Screen.hasControlDown() && e.kind() == FirmwareStatePayload.KIND_DISK) {
            setup.act(FirmwareActionPayload.ACTION_SET_BOOT, e.ref());
        }
        setup.startNow(e, false);
    }

    /* What can be started, and nothing else: a Quince's firmware never showed what it could not. */
    private static List<FirmwareStatePayload.Entry> volumes(final Setup setup) {
        return setup.rows().stream().filter(FirmwareStatePayload.Entry::bootable).toList();
    }

    private static void volume(final SetupCanvas c, final FirmwareStatePayload.Entry e, final int middle) {
        final Grey g = GREY.get();
        final boolean network = e.kind() == FirmwareStatePayload.KIND_NETWORK;
        final boolean disc = e.kind() == FirmwareStatePayload.KIND_MEDIA;
        if (network) {
            globe(c, middle);
        } else if (disc) {
            disc(c, middle);
        } else {
            HousePen.picture(c, DISK, DISK_SIZE, DISK_SIZE, middle - DISK_SIZE * DISK_SCALE / 2.0f, 113.0f,
                    DISK_SCALE);
        }
        c.textMid(network ? words(HouseTexts.SM_NETWORK) : HouseMachine.holds(e), middle, NAME_Y, PITCH - 6, g.name());
        final String under = disc ? words(HouseTexts.SM_DISC) : network ? "" : e.size();
        HousePen.middle(c, under, middle, SIZE_Y, PITCH - 6, g.size());
    }

    /* The network, as the arcs its waves make over a point. */
    private static void globe(final SetupCanvas c, final int middle) {
        final int ink = GREY.get().waves();
        for (final int r : new int[] {26, 18, 10}) {
            for (int a = -52; a <= 52; a += 3) {
                final double turn = Math.toRadians(a - 90.0);
                c.fill((int) Math.round(middle + Math.cos(turn) * r) - 1, (int) Math.round(156 + Math.sin(turn) * r) - 1,
                        3, 3, ink);
            }
        }
        c.fill(middle - 2, 153, 5, 5, ink);
    }

    /* A disc: its rim, the light across it and the hole in its middle, a row at a time. */
    private static void disc(final SetupCanvas c, final int middle) {
        final Grey g = GREY.get();
        for (int y = -DISC_R; y <= DISC_R; y++) {
            for (int x = -DISC_R; x <= DISC_R; x++) {
                final double r = Math.hypot(x, y);
                if (r <= DISC_R) {
                    c.fill(middle + x, PICTURE_Y + y, 1, 1, r < 3.4 ? g.ground() : r < 5.0 || r > 19.0 ? g.rim()
                            : Math.floorMod(x + y, 13) > 4 ? g.shine() : g.shade());
                }
            }
        }
    }

    private static void arrow(final SetupCanvas c, final int middle) {
        for (int row = 0; row < ARROW_H / 2; row++) {
            final int half = 1 + row * 2;
            c.fill(middle - half, ARROW_Y + row * 2, half * 2, 2, GREY.get().arrow());
        }
    }

    /**
     * The manager's colours: its grey, the light over the volume picked, the volumes' names and what is under them, the
     * arrow, the line at the foot, the network's waves, and a disc's rim, its shine and the rest of it.
     */
    private record Grey(int ground, int light, int name, int size, int arrow, int foot, int waves, int rim, int shine,
                        int shade) {
    }
}
