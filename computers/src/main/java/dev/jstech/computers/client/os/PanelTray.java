/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.FramesEmblem;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.power.UpsTexts;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The corner of the panel that reports on the machine: the network, the sound, the memory and the clock.
 *
 * <p>Every desktop has one and every desktop puts it in the same corner, whatever else it does differently,
 * so the drawing of it belongs in one place rather than being repeated once per panel. GNOME is the one that
 * splits it up, keeping its clock in the middle of the top bar and only the status group at the right end,
 * which is why the group can be drawn on its own.
 *
 * <p>The network icon is drawn greyed and badged when this computer is on no network, which is the fastest way a
 * player has of telling whether the cable behind the case is doing anything. The speaker loses its waves to a cross
 * while the system is muted, and opens the system's volume control.
 *
 * <p>How wide all this runs matters beyond the corner itself: it is where a panel's task buttons have to
 * stop, so the clock can never be written over by a row of open windows.
 *
 * <p>Its own colours are the palette {@code jsc:panel/tray}.
 */
@PaletteHolder
final class PanelTray {

    /** The padding at each end of the notification area. */
    static final int PAD = 5;

    private static final int ICON = 9;
    private static final int GAP = 4;

    /** The two status pictures, white so the panel's text colour can be laid over them, and the badge of no link. */
    private static final ResourceLocation NETWORK =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/tray/network.png");
    private static final ResourceLocation SPEAKER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/tray/speaker.png");
    private static final ResourceLocation OFFLINE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/tray/offline_badge.png");
    private static final int BADGE = 4;
    private static final int RAM_BAR_W = 26;
    private static final int RAM_BAR_H = 6;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "panel/tray",
            new Colours(0xFF101318, 0xFFF2F4F8, 0xFF202430, 0xFF505868, 0xFF2A2F3A, 0xFF11151E, 0xFF5FE07A,
                    0xFFF0B23A, 0xFFEF6A5A, 0xFFEF6A5A, 0x80FFFFFF, 0x1FFFFFFF));
    /** Frames 7's corner that shows the desktop, and Frames 10's button of the Action Center. */
    private static final int SHOW_DESKTOP_W = 7;
    private static final int ACTION_CENTER_W = 16;
    /** How many columns of the speaker picture are its body; the rest are the waves a muted speaker loses. */
    private static final int SPEAKER_BODY = 4;
    private static final int MUTE_MARK = 4;

    private final DesktopState desktop;
    /* The pictures of the status group, in their order: the system's own, then the programs'. */
    private final List<ITrayIcon> icons;
    /* Where the programs' pictures were drawn last on a panel that draws the system's own signs itself. */
    private final Map<ITrayIcon, Integer> guests = new LinkedHashMap<>();

    /* The system's own pictures, which a panel that has signs of its own for them leaves out. */
    private static final List<ITrayIcon> OWN = List.of(NetworkIcon.INSTANCE, SpeakerIcon.INSTANCE,
            MemoryIcon.INSTANCE);

    PanelTray(final DesktopState desktop) {
        this.desktop = desktop;
        final List<ITrayIcon> all = new ArrayList<>(List.of(NetworkIcon.INSTANCE, SpeakerIcon.INSTANCE,
                MemoryIcon.INSTANCE));
        all.addAll(TrayIcons.programs());
        this.icons = List.copyOf(all);
    }

    /**
     * How wide the status group runs: the battery of the machine's UPS while it has one, the network icon, the speaker
     * and the memory bar, and after them the programs' pictures that have something to show.
     */
    int statusWidth() {
        int width = batteryRoom();
        boolean first = true;
        for (final ITrayIcon icon : icons) {
            if (icon.shown(desktop)) {
                width += (first ? 0 : GAP) + icon.width(desktop);
                first = false;
            }
        }
        return width;
    }

    /** Whether a desktop-local point is on the Update Manager's shield, which opens it. */
    boolean onUpdateShield(final double mx, final double my, final int sw, final int panelY) {
        if (!UpdateShieldTray.INSTANCE.shown(desktop)) {
            return false;
        }
        final int x = left(sw) + PAD + lead() + offsetOf(UpdateShieldTray.INSTANCE);
        return mx >= x && mx < x + UpdateShieldTray.INSTANCE.width(desktop) && my >= panelY
                && my < panelY + DesktopScreen.TASKBAR_H;
    }

    /** How wide the whole notification area runs: the status group, the clock, and the padding around them. */
    int width() {
        return PAD + lead() + statusWidth() + GAP + clockWidth() + PAD + trail();
    }

    /**
     * What stands before the status group: Frames 7's action-center flag, which is where that system said it had
     * something to tell; nothing on the others.
     */
    int lead() {
        return desktop.panelStyle() == PanelStyle.FRAMES_7 ? FramesEmblem.SIZE + GAP : 0;
    }

    /**
     * What closes the notification area at the panel's end: Frames 7's corner that shows the desktop, Frames 10's
     * button of the Action Center; nothing on the others.
     */
    int trail() {
        return switch (desktop.panelStyle()) {
            case FRAMES_7 -> SHOW_DESKTOP_W;
            case FRAMES_10 -> ACTION_CENTER_W;
            default -> 0;
        };
    }

    /** Whether the clock carries the day under the time, as Frames 7 and 10 wrote it. */
    boolean dated() {
        return desktop.panelStyle() == PanelStyle.FRAMES_7 || desktop.panelStyle() == PanelStyle.FRAMES_10;
    }

    /** Whether a desktop-local point is on Frames 7's corner that shows the desktop. */
    boolean onShowDesktop(final double mx, final double my, final int sw, final int panelY) {
        return desktop.panelStyle() == PanelStyle.FRAMES_7 && my >= panelY && mx >= sw - SHOW_DESKTOP_W;
    }

    /** Whether a desktop-local point is on Frames 10's button of the Action Center. */
    boolean onActionCenter(final double mx, final double my, final int sw, final int panelY) {
        return desktop.panelStyle() == PanelStyle.FRAMES_10 && my >= panelY && mx >= sw - ACTION_CENTER_W;
    }

    /** The left edge of the notification area on a panel {@code sw} wide. */
    int left(final int sw) {
        return desktop.unixShell().active() ? desktop.unixShell().trayLeft() : sw - width();
    }

    /**
     * What stands before the signs a panel draws itself, ending at {@code right} on the band that starts at
     * {@code panelY}: the battery of the machine's UPS, and the pictures the programs keep there while they have
     * something to show. Answers where the first of them starts.
     */
    int drawGuests(final GuiGraphics g, final int right, final int panelY, final int textColor) {
        guests.clear();
        int x = right;
        for (final ITrayIcon icon : icons) {
            if (OWN.contains(icon) || !icon.shown(desktop)) {
                continue;
            }
            x -= icon.width(desktop);
            icon.draw(g, desktop, x, panelY, textColor);
            guests.put(icon, x);
            x -= GAP;
        }
        final UpsReading ups = desktop.ups();
        if (ups.present()) {
            x -= ICON;
            drawBattery(g, x, panelY + (DesktopScreen.TASKBAR_H - ICON) / 2, ups, textColor);
            x -= GAP;
        }
        return x;
    }

    /** A click on one of them, on a panel that draws its own signs: the program it is of answers it. */
    boolean clickedGuest(final double mx) {
        for (final Map.Entry<ITrayIcon, Integer> guest : guests.entrySet()) {
            final ITrayIcon icon = guest.getKey();
            if (mx < guest.getValue() - 1 || mx >= guest.getValue() + icon.width(desktop) + 1) {
                continue;
            }
            if (icon == UpdateShieldTray.INSTANCE) {
                desktop.opener().openOrFocus(WindowKeys.of(UpdateShieldTray.UPDATE_MANAGER));
                return true;
            }
            return icon.clicked(desktop);
        }
        return false;
    }

    /** How the machine is, a line to each: its network, its memory and its battery, its own or its UPS's. */
    List<String> figures() {
        final List<String> lines = new ArrayList<>();
        lines.add(GameText.resolve(desktop.onNetwork() ? PanelTexts.NETWORK_CONNECTED : PanelTexts.NO_NETWORK));
        lines.add(GameText.resolve(PanelTexts.RAM.with(desktop.memory().meterText())));
        final UpsReading ups = desktop.ups();
        if (ups.present()) {
            lines.add(GameText.resolve(UpsTexts.TIP.with(desktop.notebook() != null ? BatteryPane.lasting(ups)
                    : UpsTexts.mode(ups.mode()), ups.percent())));
        }
        return lines;
    }

    /** Where a panel's task buttons must stop: clear of the notification area at its right end. */
    int taskStripRight(final int sw) {
        return left(sw) - 4;
    }

    /**
     * The whole notification area: the status group and then the clock, right-aligned on the panel.
     *
     * <p>The icons take their tone from the panel's own text, which is the one thing that already knows
     * whether this panel is a dark band or a light one.
     */
    void draw(final GuiGraphics g, final int panelY, final int sw, final int textColor) {
        int x = left(sw) + PAD;
        if (desktop.panelStyle() == PanelStyle.FRAMES_7) {
            FramesEmblem.draw(g, x, panelY + (DesktopScreen.TASKBAR_H - FramesEmblem.SIZE) / 2, PanelStyle.FRAMES_7);
        }
        x += lead();
        drawStatus(g, x, panelY, textColor);
        final int clockX = x + statusWidth() + GAP;
        final String time = desktop.prefs().clockText();
        if (dated()) {
            final String day = dateText();
            final int w = clockWidth();
            Draw.text(g, desktop.textFont(), time, clockX + (w - desktop.textFont().width(time)) / 2, panelY + 3,
                    textColor);
            Draw.text(g, desktop.textFont(), day, clockX + (w - desktop.textFont().width(day)) / 2, panelY + 13,
                    textColor);
        } else {
            Draw.text(g, desktop.textFont(), time, clockX, panelY + 8, textColor);
        }
        drawTrail(g, panelY, sw, textColor);
    }

    /** The clock's width: the time, or the wider of the time and the day under it. */
    private int clockWidth() {
        final int time = desktop.textFont().width(desktop.prefs().clockText());
        return dated() ? Math.max(time, desktop.textFont().width(dateText())) : time;
    }

    /** The day the clock writes under the time. */
    private String dateText() {
        return GameText.resolve(PanelTexts.DAY.with(desktop.prefs().dayOfWorld()));
    }

    /**
     * The end of the area: Frames 7's corner, a pane of its own past a hairline, and Frames 10's button, a speech
     * bubble that opens the Action Center.
     */
    private void drawTrail(final GuiGraphics g, final int panelY, final int sw, final int textColor) {
        final Colours c = PALETTE.get();
        final int bottom = panelY + DesktopScreen.TASKBAR_H;
        if (desktop.panelStyle() == PanelStyle.FRAMES_7) {
            final int x = sw - SHOW_DESKTOP_W;
            g.fill(x, panelY + 1, x + 1, bottom, c.cornerLine());
            g.fill(x + 1, panelY + 1, sw, bottom, c.cornerPane());
        } else if (desktop.panelStyle() == PanelStyle.FRAMES_10) {
            final int x = sw - ACTION_CENTER_W + 3;
            final int y = panelY + (DesktopScreen.TASKBAR_H - 9) / 2;
            Draw.outline(g, x, y, 10, 7, textColor);
            g.fill(x + 2, y + 7, x + 4, y + 8, textColor);
            g.fill(x + 2, y + 8, x + 3, y + 9, textColor);
            if (desktop.notices().unread() > 0) {
                g.fill(x + 3, y + 2, x + 7, y + 3, textColor);
                g.fill(x + 3, y + 4, x + 6, y + 5, textColor);
            }
        }
    }

    /** The status group alone, for a panel that puts its clock somewhere else of its own. */
    void drawStatus(final GuiGraphics g, final int x, final int panelY, final int textColor) {
        final int iconY = panelY + (DesktopScreen.TASKBAR_H - ICON) / 2;
        final UpsReading ups = desktop.ups();
        if (ups.present()) {
            drawBattery(g, x, iconY, ups, textColor);
        }
        int at = x + batteryRoom();
        for (final ITrayIcon icon : icons) {
            if (icon.shown(desktop)) {
                icon.draw(g, desktop, at, panelY, textColor);
                at += icon.width(desktop) + GAP;
            }
        }
    }

    /* How far into the status group {@code wanted} stands: after the battery and every picture shown before it. */
    private int offsetOf(final ITrayIcon wanted) {
        int at = batteryRoom();
        for (final ITrayIcon icon : icons) {
            if (icon == wanted) {
                return at;
            }
            if (icon.shown(desktop)) {
                at += icon.width(desktop) + GAP;
            }
        }
        return at;
    }

    /*
     * The battery of the machine's UPS, in the panel's own tone, filled as far as it is charged: green on the line,
     * amber on the battery, red once the system is about to shut itself down or while the UPS is in bypass.
     */
    private void drawBattery(final GuiGraphics g, final int x, final int y, final UpsReading ups,
                             final int textColor) {
        final Colours c = PALETTE.get();
        final int fill = switch (ups.mode()) {
            case ON_BATTERY -> ups.permille() <= UpsRating.SHUTDOWN_PERMILLE ? c.barFull() : c.barHigh();
            case BYPASS -> c.barFull();
            default -> c.barLow();
        };
        BatteryGlyph.draw(g, x, y + 2, ICON, ICON - 4, ups.percent(), textColor, fill);
    }

    /* The room the battery takes at the start of the status group: none without a UPS. */
    private int batteryRoom() {
        return desktop.ups().present() ? ICON + GAP : 0;
    }

    /**
     * The speaker, in the panel's own tone; a muted one keeps its body and loses its waves to a red cross. The
     * volume control draws it too, beside its slider.
     */
    static void speaker(final GuiGraphics g, final int x, final int y, final int argb, final boolean muted) {
        if (!muted) {
            tinted(g, SPEAKER, x, y, argb);
            return;
        }
        g.setColor((argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F, 1.0F);
        Draw.blended(() -> g.blit(SPEAKER, x, y, 0.0F, 0.0F, SPEAKER_BODY, ICON, ICON, ICON));
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        final int mark = PALETTE.get().muted();
        for (int i = 0; i < MUTE_MARK; i++) {
            g.fill(x + 5 + i, y + 3 + i, x + 6 + i, y + 4 + i, mark);
            g.fill(x + 8 - i, y + 3 + i, x + 9 - i, y + 4 + i, mark);
        }
    }

    /** How far into the status group the speaker stands, for a panel that places the group itself. */
    int speakerOffset() {
        return offsetOf(SpeakerIcon.INSTANCE);
    }

    /** How far into the status group the network icon stands: after the UPS's battery, when there is one. */
    int networkOffset() {
        return offsetOf(NetworkIcon.INSTANCE);
    }

    /** How wide the speaker is. */
    static int speakerWidth() {
        return ICON;
    }

    /** Where the speaker stands on a panel {@code sw} wide: in the notification area, or at the top bar's end. */
    int speakerX(final int sw, final boolean topBar) {
        if (desktop.unixShell().active()) {
            return desktop.unixShell().soundX();
        }
        return (topBar ? sw - PAD - statusWidth() : left(sw) + PAD + lead()) + speakerOffset();
    }

    /** Whether a desktop-local point is on the speaker of the panel whose band starts at {@code panelY}. */
    boolean onSpeaker(final double mx, final double my, final int sw, final int panelY, final boolean topBar) {
        final int x = speakerX(sw, topBar);
        return mx >= x - 2 && mx < x + ICON + 2 && my >= panelY && my < panelY + DesktopScreen.TASKBAR_H;
    }

    /** Whether a desktop-local point is on the battery of the panel whose band starts at {@code panelY}. */
    boolean onBattery(final double mx, final double my, final int sw, final int panelY, final boolean topBar) {
        if (batteryRoom() == 0 || desktop.unixShell().active()) {
            return false;
        }
        final int x = speakerX(sw, topBar) - speakerOffset();
        return mx >= x - 2 && mx < x + ICON + 2 && my >= panelY && my < panelY + DesktopScreen.TASKBAR_H;
    }

    /** The middle of the battery on the panel at the foot of a desktop {@code sw} wide. */
    int batteryX(final int sw) {
        return speakerX(sw, false) - speakerOffset() + ICON / 2;
    }

    /** Where the network icon stands: just before the speaker. */
    int networkX(final int sw, final boolean topBar) {
        if (desktop.unixShell().active()) {
            return desktop.unixShell().networkX();
        }
        return speakerX(sw, topBar) - speakerOffset() + networkOffset();
    }

    /** Whether a desktop-local point is on the network icon of the panel whose band starts at {@code panelY}. */
    boolean onNetwork(final double mx, final double my, final int sw, final int panelY, final boolean topBar) {
        final int x = networkX(sw, topBar);
        return mx >= x - 2 && mx < x + NetworkIcon.INSTANCE.width(desktop) + 2 && my >= panelY
                && my < panelY + DesktopScreen.TASKBAR_H;
    }

    /**
     * A left click at a desktop-local point of the panel whose band starts at {@code panelY}: handed to the program's
     * picture it is on, whose answer says whether it took it.
     */
    boolean clickedProgram(final double mx, final double my, final int sw, final int panelY, final boolean topBar) {
        if (my < panelY || my >= panelY + DesktopScreen.TASKBAR_H) {
            return false;
        }
        final int groupX = speakerX(sw, topBar) - speakerOffset();
        for (final ITrayIcon icon : icons) {
            final int x = groupX + offsetOf(icon);
            if (icon.shown(desktop) && mx >= x - 1 && mx < x + icon.width(desktop) + 1 && icon.clicked(desktop)) {
                return true;
            }
        }
        return false;
    }

    /** The figures behind the tray, shown while the cursor rests on it: the link, the memory and the UPS. */
    void drawTip(final GuiGraphics g, final int panelY, final int sw) {
        if (!desktop.hoverBeyond(left(sw), panelY)) {
            return;
        }
        // On the speaker itself the tip is the volume, alone.
        if (desktop.hoverIn(speakerX(sw, false) - 2, panelY, ICON + 4, DesktopScreen.TASKBAR_H)) {
            final String volume = desktop.volumeTip();
            final int w = desktop.textFont().width(volume) + 8;
            final int x = Math.max(2, sw - w - 2);
            final int y = panelY - 13 - 2;
            final Colours c = PALETTE.get();
            g.fill(x - 1, y - 1, x + w + 1, y + 14, c.tipBorder());
            g.fill(x, y, x + w, y + 13, c.tip());
            Draw.text(g, desktop.textFont(), volume, x + 4, y + 3, c.tipInk());
            return;
        }
        // A picture with its own words says them alone: the modem's lights, their call.
        final int groupX = left(sw) + PAD + lead();
        final boolean unix = desktop.unixShell().active();
        for (final ITrayIcon icon : icons) {
            final List<String> lines = icon.shown(desktop) ? icon.tip(desktop) : List.of();
            final int iconX = unix ? guests.getOrDefault(icon, -DesktopScreen.TASKBAR_H * 4) : groupX + offsetOf(icon);
            if (!lines.isEmpty() && desktop.hoverIn(iconX - 2, panelY, icon.width(desktop) + 4,
                    DesktopScreen.TASKBAR_H)) {
                drawLines(g, lines, panelY, sw);
                return;
            }
        }
        // A panel with an arrow of its own shows the rest behind it.
        if (!unix) {
            drawLines(g, figures(), panelY, sw);
        }
    }

    /* A tip of its own lines, over the panel at its right end, the first line in ink and the rest dimmer. */
    private void drawLines(final GuiGraphics g, final List<String> lines, final int panelY, final int sw) {
        int w = 0;
        for (final String line : lines) {
            w = Math.max(w, desktop.textFont().width(line));
        }
        w += 8;
        final int h = 4 + lines.size() * 9;
        final int x = Math.max(2, sw - w - 2);
        final int y = panelY - h - 2;
        final Colours c = PALETTE.get();
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, c.tipBorder());
        g.fill(x, y, x + w, y + h, c.tip());
        for (int i = 0; i < lines.size(); i++) {
            Draw.text(g, desktop.textFont(), lines.get(i), x + 4, y + 3 + i * 9, i == 0 ? c.tipInk() : c.tipDim());
        }
    }

    /**
     * The network icon: two linked machines, faded and badged when this computer is on no network. It is
     * the one status here that says something true about the machine rather than decorating it.
     */
    private static void drawNetworkIcon(final GuiGraphics g, final int x, final int y, final boolean up,
                                        final int textColor) {
        tinted(g, NETWORK, x, y, up ? textColor : faded(textColor));
        if (!up) {
            Draw.blended(() -> g.blit(OFFLINE, x + ICON - BADGE, y + ICON - BADGE, 0.0F, 0.0F, BADGE, BADGE, BADGE,
                    BADGE));
        }
    }

    /**
     * The network icon of a machine off a cable with a Wi-Fi card (computers/docs/design/wireless.md): four bars
     * rising, as many lit as its signal reaches; faded and badged while it is on no Wi-Fi, which a click on it lets it
     * pick.
     */
    private static void drawWifiIcon(final GuiGraphics g, final int x, final int y, final int signal,
                                     final int textColor) {
        final boolean up = signal >= 0;
        final int lit = up ? WifiInReach.barsOf(signal) : 0;
        for (int i = 0; i < 4; i++) {
            final int h = 3 + i * 2;
            g.fill(x + 1 + i * 2, y + ICON - h, x + 2 + i * 2, y + ICON, i < lit ? textColor : faded(textColor));
        }
        if (!up) {
            Draw.blended(() -> g.blit(OFFLINE, x + ICON - BADGE, y + ICON - BADGE, 0.0F, 0.0F, BADGE, BADGE, BADGE,
                    BADGE));
        }
    }

    /**
     * A white picture drawn in the panel's own text colour, so it is pale on a dark band and dark on a pale one
     * without a picture for each.
     */
    private static void tinted(final GuiGraphics g, final ResourceLocation mask, final int x, final int y,
                               final int argb) {
        g.setColor((argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F, 1.0F);
        Draw.blended(() -> g.blit(mask, x, y, 0.0F, 0.0F, ICON, ICON, ICON, ICON));
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** The colour halfway to grey, which is how a status that is out reads on either kind of panel. */
    private static int faded(final int argb) {
        final int r = ((argb >> 16 & 0xFF) + 0x80) / 2;
        final int gr = ((argb >> 8 & 0xFF) + 0x80) / 2;
        final int b = ((argb & 0xFF) + 0x80) / 2;
        return 0xFF << 24 | r << 16 | gr << 8 | b;
    }

    /** The memory bar: a dark trough filled green shading to amber, and red once the machine is nearly full. */
    private static void drawRamBar(final GuiGraphics g, final DesktopState desktop, final int x, final int y) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + RAM_BAR_W, y + RAM_BAR_H, c.barEdge());
        g.fill(x + 1, y + 1, x + RAM_BAR_W - 1, y + RAM_BAR_H - 1, c.barTrough());
        final int innerW = RAM_BAR_W - 2;
        final int used = desktop.memory().shownUsedMb();
        final int total = desktop.memory().totalMb();
        if (total <= 0 || used <= 0) {
            return;
        }
        final int fillW = (int) Math.min(innerW, (long) innerW * used / total);
        final boolean nearlyFull = used * 100L >= total * 95L;
        for (int px = 0; px < fillW; px++) {
            final float t = innerW <= 1 ? 0f : (float) px / (innerW - 1);
            final int color = nearlyFull ? c.barFull() : blend(c.barLow(), c.barHigh(), t);
            g.fill(x + 1 + px, y + 1, x + 2 + px, y + RAM_BAR_H - 1, color);
        }
    }

    /** Linear blend of two opaque colours, {@code t} from the first (0) to the second (1). */
    private static int blend(final int from, final int to, final float t) {
        final int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        final int gr = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        final int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return 0xFF << 24 | (r << 16) | (gr << 8) | b;
    }

    /*
     * The network: two linked machines, or the Wi-Fi's bars on a machine off a cable with a card; on Frames 95, the
     * modem's two lamps in its place while a telephone call is up.
     */
    private static final class NetworkIcon implements ITrayIcon {

        private static final NetworkIcon INSTANCE = new NetworkIcon();

        @Override
        public boolean shown(final DesktopState desktop) {
            return true;
        }

        @Override
        public int width(final DesktopState desktop) {
            return ModemLights.inNetworksPlace(desktop) ? ModemLights.pairWidth() : ICON;
        }

        @Override
        public void draw(final GuiGraphics g, final DesktopState desktop, final int x, final int panelY,
                         final int textColor) {
            final int y = panelY + (DesktopScreen.TASKBAR_H - ICON) / 2;
            if (ModemLights.inNetworksPlace(desktop)) {
                ModemLights.pair(g, x, y + 1);
            } else if (desktop.hasWifiCard() && (desktop.wifiSignal() >= 0 || !desktop.onNetwork())) {
                drawWifiIcon(g, x, y, desktop.wifiSignal(), textColor);
            } else {
                drawNetworkIcon(g, x, y, desktop.onNetwork(), textColor);
            }
        }

        @Override
        public List<String> tip(final DesktopState desktop) {
            return ModemLights.inNetworksPlace(desktop) ? ModemLights.pairTip(desktop) : List.of();
        }
    }

    /* The speaker, which opens the system's volume control. */
    private static final class SpeakerIcon implements ITrayIcon {

        private static final SpeakerIcon INSTANCE = new SpeakerIcon();

        @Override
        public boolean shown(final DesktopState desktop) {
            return true;
        }

        @Override
        public int width(final DesktopState desktop) {
            return ICON;
        }

        @Override
        public void draw(final GuiGraphics g, final DesktopState desktop, final int x, final int panelY,
                         final int textColor) {
            speaker(g, x, panelY + (DesktopScreen.TASKBAR_H - ICON) / 2, textColor, desktop.soundMuted());
        }
    }

    /* The memory bar. */
    private static final class MemoryIcon implements ITrayIcon {

        private static final MemoryIcon INSTANCE = new MemoryIcon();

        @Override
        public boolean shown(final DesktopState desktop) {
            return true;
        }

        @Override
        public int width(final DesktopState desktop) {
            return RAM_BAR_W;
        }

        @Override
        public void draw(final GuiGraphics g, final DesktopState desktop, final int x, final int panelY,
                         final int textColor) {
            drawRamBar(g, desktop, x, panelY + (DesktopScreen.TASKBAR_H - RAM_BAR_H) / 2);
        }
    }

    /**
     * The tray's own colours: the tip's border, paper and two inks, the memory bar's edge and trough with the
     * green it starts at, the amber it shades to and the red of a machine that is nearly full, the cross of a
     * muted speaker, and the hairline and pane of Frames 7's corner that shows the desktop.
     */
    private record Colours(int tipBorder, int tip, int tipInk, int tipDim, int barEdge, int barTrough, int barLow,
                           int barHigh, int barFull, int muted, int cornerLine, int cornerPane) {
    }
}
