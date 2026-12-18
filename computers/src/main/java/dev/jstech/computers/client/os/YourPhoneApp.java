/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.YourPhonePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Droidix for PCs' Your Phone (computers/docs/design/operating-systems.md): the Droidix phone the player carries, its
 * name, whether it is on the network and its battery; the apps the PC opens for it (Messenger and Wallet open here,
 * Maps and Camera stay the phone's); where its photos are, and how files reach it.
 */
@PaletteHolder
@TextHolder
public final class YourPhoneApp implements IDesktopApp {

    private static final Set<YourPhoneApp> OPEN = new HashSet<>();

    private final IHostAddress host;
    private YourPhonePayload view;
    private String said = "";
    private long askedAt = Long.MIN_VALUE;
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("your_phone");
    private int lastX;
    private int lastY;

    private static final long ASK_EVERY_TICKS = 40L;
    private static final int TILE = 22;
    private static final int TILE_GAP = 46;
    /* The apps' signs, in the tiles' order, and their size. */
    private static final List<String> APP_PICTURES = List.of("messenger", "wallet", "maps", "camera");
    private static final int APP_ICON = 12;
    /** Your Phone's colours: the phone, its screen, each app's tile, the ink on a tile. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/your_phone",
            new Colours(0xFF2A2E36, 0xFF101820, 0xFF1F6FE0, 0xFFF0A800, 0xFF2EA050, 0xFF4A4E58, 0xFFFFFFFF,
                    0xFF7AD08A));

    private static final TextKey TITLE = TextKey.of("jsc.your_phone.title", "Your phone");
    private static final TextKey ON_NETWORK = TextKey.of("jsc.your_phone.on_network", "On the network");
    private static final TextKey OFF_NETWORK = TextKey.of("jsc.your_phone.off_network", "Not on a network");
    private static final TextKey BATTERY = TextKey.of("jsc.your_phone.battery", "Battery %s %%");
    private static final TextKey APPS = TextKey.of("jsc.your_phone.apps", "Apps on your phone, open them here");
    private static final TextKey MESSENGER = TextKey.of("jsc.your_phone.messenger", "Messenger");
    private static final TextKey WALLET = TextKey.of("jsc.your_phone.wallet", "Wallet");
    private static final TextKey MAPS = TextKey.of("jsc.your_phone.maps", "Maps");
    private static final TextKey CAMERA = TextKey.of("jsc.your_phone.camera", "Camera");
    private static final TextKey PHOTOS = TextKey.of("jsc.your_phone.photos", "Recent photos");
    private static final TextKey PHOTOS_TOLD = TextKey.of("jsc.your_phone.photos_told",
            "The photos the phone takes stay in its Gallery; it sends one to a computer of its network from there.");
    private static final TextKey FILES = TextKey.of("jsc.your_phone.files", "Send files to your phone");
    private static final TextKey FILES_TOLD = TextKey.of("jsc.your_phone.files_told",
            "Files reach the phone through this network's shared folders, which its Files app opens.");
    private static final TextKey NO_PHONE = TextKey.of("jsc.your_phone.no_phone",
            "Carry a Droidix phone and it shows here: its battery, whether it is on the network, its apps.");
    private static final TextKey PHONE_ONLY = TextKey.of("jsc.your_phone.phone_only",
            "%s runs on the phone itself.");

    public YourPhoneApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        ask();
    }

    /** The player's phones came back: each open window takes them. */
    public static void accept(final YourPhonePayload payload) {
        for (final YourPhoneApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.view = payload;
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 230;
    }

    @Override
    public int defaultHeight() {
        return 250;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getGameTime() - askedAt >= ASK_EVERY_TICKS) {
            ask();
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        if (view == null) {
            return;
        }
        if (view.phones().isEmpty()) {
            wrap(g, font, GameText.resolve(NO_PHONE), x + 8, y + 8, width - 16);
            return;
        }
        final Colours c = PALETTE.get();
        final YourPhonePayload.Phone phone = view.phones().getFirst();
        g.fill(x + 8, y + 8, x + 26, y + 40, c.phone());
        g.fill(x + 10, y + 12, x + 24, y + 36, c.screen());
        g.fill(x + 12, y + 20, x + 15, y + 23, c.messenger());
        g.fill(x + 16, y + 20, x + 19, y + 23, c.wallet());
        g.fill(x + 20, y + 20, x + 23, y + 23, c.maps());
        Draw.text(g, font, Texts.clip(font, phone.name(), width - 44), x + 34, y + 10, skin.text());
        Texts.small(g, font, GameText.resolve(phone.online() ? ON_NETWORK : OFF_NETWORK), x + 34, y + 22, skin.dim());
        Texts.small(g, font, GameText.resolve(BATTERY.with(phone.battery())), x + 34, y + 30, skin.dim());
        Draw.text(g, font, GameText.resolve(APPS), x + 8, y + 48, skin.text());
        final TextKey[] apps = {MESSENGER, WALLET, MAPS, CAMERA};
        final int[] colours = {c.messenger(), c.wallet(), c.maps(), c.camera()};
        for (int i = 0; i < apps.length; i++) {
            final int tx = x + 14 + i * TILE_GAP;
            g.fill(tx, y + 60, tx + TILE, y + 60 + TILE, colours[i]);
            // Each app's sign in white on its tile's colour.
            final int inset = (TILE - APP_ICON) / 2;
            icons.draw(g, APP_PICTURES.get(i), skin.iconSet(), tx + inset, y + 60 + inset, APP_ICON);
            final String name = GameText.resolve(apps[i]);
            Texts.small(g, font, name, tx + TILE / 2 - Texts.smallWidth(font, name) / 2, y + 85, skin.text());
        }
        if (!said.isEmpty()) {
            Texts.small(g, font, Texts.clip(font, said, width - 16), x + 8, y + 93, PALETTE.get().online());
        }
        Draw.text(g, font, GameText.resolve(PHOTOS), x + 8, y + 100, skin.text());
        wrap(g, font, GameText.resolve(PHOTOS_TOLD), x + 8, y + 112, width - 16);
        Draw.text(g, font, GameText.resolve(FILES), x + 8, y + 150, skin.text());
        Draw.outline(g, x + 8, y + 162, width - 16, 40, skin.edge());
        wrap(g, font, GameText.resolve(FILES_TOLD), x + 12, y + 166, width - 24);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (view == null || view.phones().isEmpty() || mouseY < lastY + 60 || mouseY > lastY + 60 + TILE) {
            return;
        }
        // On a tile, not in the gap beside it: each tile is TILE wide, one every TILE_GAP.
        final double along = mouseX - lastX - 14;
        if (along < 0 || along % TILE_GAP >= TILE) {
            return;
        }
        final int index = (int) (along / TILE_GAP);
        if (index == 0) {
            ActiveDesktop.openProgramById("messenger");
        } else if (index == 1) {
            ActiveDesktop.openProgramById("crypto_wallet");
        } else if (index == 2 || index == 3) {
            said = GameText.resolve(PHONE_ONLY.with(GameText.resolve(index == 2 ? MAPS : CAMERA)));
        }
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    private void ask() {
        final Minecraft mc = Minecraft.getInstance();
        askedAt = mc.level == null ? 0L : mc.level.getGameTime();
        PacketDistributor.sendToServer(YourPhonePayload.asking(host));
    }

    private void wrap(final GuiGraphics g, final Font font, final String words, final int x, final int y,
                      final int w) {
        int ly = y;
        for (final FormattedCharSequence line : font.split(Component.literal(words), w)) {
            Draw.text(g, font, line, x, ly, skin.dim());
            ly += 9;
        }
    }

    /** Your Phone's colours. */
    public record Colours(int phone, int screen, int messenger, int wallet, int maps, int camera, int ink,
                          int online) {
    }
}
