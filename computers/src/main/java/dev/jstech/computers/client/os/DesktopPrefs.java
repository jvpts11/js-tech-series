/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.gui.CdePalette;
import dev.jstech.computers.gui.CdeStyle;
import dev.jstech.computers.gui.DroidixStyle;
import dev.jstech.computers.gui.UnixStyle;
import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.os.DesktopEffects;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SolarixFamily;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.time.GameCalendar;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * How the machine's owner chose its desktop should look, and the skin that dresses it: the accent, the brightness,
 * the clock's format, the wallpaper, where the taskbar's buttons stand, the dark theme, and CDE's palette and
 * backdrops. The choices are the machine's, kept on the server; this holds the copy the desktop is drawn from.
 *
 * <p>Also the two readings of the world a desktop shows beside them: the time on its clock, and the era of the
 * machine it runs on, which picks the skin's period look.
 */
final class DesktopPrefs {

    private final DesktopState desktop;
    private final ResourceLocation desktopId;
    /** The accent the owner put over the skin's own, or 0 for the skin's. */
    private int accent;
    /** How bright the screen is, 0 to 100. */
    private int brightness = 100;
    private boolean clock12h;
    /** Frames 11's taskbar: its buttons centred (the default) or at the left beside Start. */
    private boolean taskbarCentered = true;
    /** Frames 11's dark theme, which darkens the window chrome and the Start menu. */
    private boolean darkMode;
    /** The wallpaper the owner chose, or empty for the system's own. */
    private String wallpaper = "";
    /** CDE's palette and the backdrop of each workspace, worn while one is chosen. */
    private CdeStyle cdeStyle = CdeStyle.DEFAULT;
    /** Droidix's theme, light, Night Light and widgets, and whether it was dark when the skin was last made. */
    private DroidixStyle droidixStyle = DroidixStyle.DEFAULT;
    /** The theme, tone and colour GNOME, KDE Plasma or Cinnamon wears, and what its panel's colours give the rest. */
    private UnixStyle unixStyle = UnixStyle.DEFAULT;
    @Nullable
    private UnixInk unixPanel;
    @Nullable
    private DesktopTheme unixTheme;
    private OsSkin skin;
    /** The system's visual effects the owner switched off on its settings page, and how long the rest take. */
    private DesktopEffects effects = DesktopEffects.ALL_ON;

    private static final int MINUTES_PER_HOUR = 60;
    /* A calendar page shows days up to this, then starts again at one. */
    private static final int LAST_PAGE = 9999;

    DesktopPrefs(final DesktopState desktop, final ResourceLocation desktopId) {
        this.desktop = desktop;
        this.desktopId = desktopId;
        // A provisional skin: rebuildSkin() refines it with the host's era once the level is reachable.
        this.skin = OsSkin.forDesktop(desktopId);
    }

    /** Takes a whole set of choices at once, as the machine's listing or the Settings app sends them. */
    void apply(final int accent, final int brightness, final boolean clock12h, final String wallpaper,
               final boolean taskbarCentered, final boolean darkMode) {
        this.accent = accent;
        this.brightness = brightness;
        this.clock12h = clock12h;
        this.wallpaper = wallpaper == null ? "" : wallpaper;
        this.taskbarCentered = taskbarCentered;
        this.darkMode = darkMode;
        rebuildSkin();
    }

    /**
     * Dresses the desktop in its skin again, from the choices and the host's era: a Linux desktop on Legacy hardware
     * wears its own period, instead of a modern flat theme on a machine from another decade. CDE is drawn from the
     * palette the machine keeps, which is a choice and not a fact of its era; the dark theme applies to the flat
     * Frames desktops alone.
     */
    void rebuildSkin() {
        if (desktop.panelStyle() == PanelStyle.DROIDIX) {
            final boolean dark = droidixDark();
            this.skin = (dark ? OsSkin.DROIDIX : OsSkin.DROIDIX_DAY)
                    .withIcons(OsSkin.DROIDIX_ICONS)
                    .withAccent(DroidixInk.accentOf(droidixStyle.light(),
                            droidixStyle.light() == DroidixStyle.Light.WALLPAPER ? WallpaperFrost.of(desktop) : null,
                            dark));
            return;
        }
        final ServerLook server = desktop.serverLook();
        OsSkin base = desktop.panelStyle() == PanelStyle.CDE ? OsSkin.motif(cdeStyle.scheme())
                : server != null ? server.skin() : OsSkin.forDesktop(desktopId, lookEra());
        if (base.unixInk() != null) {
            this.skin = OsSkin.unix(unixInk(base.unixInk().desk(), unixStyle.theme()))
                    .withIcons(IconLooks.of(desktopId, desktop.platform()));
            this.unixPanel = null;
            this.unixTheme = null;
            return;
        }
        if (darkMode) {
            base = base.darkVariant();
        }
        // A card too weak for the system's effects: Frames 7 falls back to Basic, the others keep their look.
        if (effects.basic()) {
            base = base.basicVariant();
        }
        // A desktop that drew its own icons over a face it shares draws with them (Frames 12, Solarix's Blueprint).
        this.skin = base.withAccent(accent).withIcons(IconLooks.of(desktopId, desktop.platform()));
    }

    /** The skin the desktop is drawn in. */
    OsSkin skin() {
        return skin;
    }

    int brightness() {
        return brightness;
    }

    /** Dims the screen at once, before the machine's next listing says so, and has the machine keep it. */
    void keepBrightness(final int percent) {
        this.brightness = Math.max(0, Math.min(100, percent));
        PacketDistributor.sendToServer(new SetSettingPayload(desktop.hostPos(), "brightness",
                Integer.toString(this.brightness)));
    }

    boolean taskbarCentered() {
        return taskbarCentered;
    }

    boolean darkMode() {
        return darkMode;
    }

    /** The visual effects switched off and their speed, as the machine keeps them. */
    DesktopEffects effects() {
        return effects;
    }

    /** Takes the visual effects the machine keeps, as its listing or the Settings program brings them. */
    void takeEffects(final DesktopEffects choice) {
        final boolean wasBasic = effects.basic();
        this.effects = choice == null ? DesktopEffects.ALL_ON : choice;
        if (effects.basic() != wasBasic) {
            rebuildSkin();
            // Frames 7 said so in its notification area when it dropped to Basic, once, when it happened. A server
            // never wore the glass, so nothing of it changes.
            if (effects.basic() && skin.form() == OsSkin.Form.AERO && desktop.serverLook() == null) {
                desktop.notices().showBalloon(GameText.resolve(DesktopTexts.BASIC_SCHEME),
                        GameText.resolve(DesktopTexts.BASIC_SCHEME_BODY));
            }
        }
    }

    /** The wallpaper the owner chose, or empty for the system's own. */
    String wallpaper() {
        return wallpaper;
    }

    /** Hangs that wallpaper at once, before the machine's next listing says so. */
    void setWallpaper(final String choice) {
        this.wallpaper = choice == null ? "" : choice;
    }

    /** CDE's look as this desktop is wearing it, which is what the Style Manager starts from. */
    CdeStyle cdeStyle() {
        return cdeStyle;
    }

    /** The palette a CDE desktop is drawn from. */
    CdePalette cdePalette() {
        return cdeStyle.colours();
    }

    /** Takes the look the machine keeps, as its listing brings it; the skin follows at the next rebuild. */
    void takeCdeStyle(final CdeStyle style) {
        this.cdeStyle = style == null ? CdeStyle.DEFAULT : style;
    }

    /**
     * Puts a look on the desktop at once, frames and panel and backdrop, without telling the machine: the Style
     * Manager shows a palette this way while it is being chosen, and puts the kept one back on Cancel.
     */
    void wearCdeStyle(final CdeStyle style) {
        takeCdeStyle(style);
        rebuildSkin();
    }

    /** Puts a look on the desktop and has the machine keep it, so it is there for whoever looks next. */
    void keepCdeStyle(final CdeStyle style) {
        wearCdeStyle(style);
        PacketDistributor.sendToServer(new SetSettingPayload(desktop.hostPos(), "cdestyle", cdeStyle.encoded()));
    }

    /** The look GNOME, KDE Plasma or Cinnamon has here, as the machine keeps it. */
    UnixStyle unixStyle() {
        return unixStyle;
    }

    /** Takes the look the machine keeps, as its listing brings it; the skin follows at the next rebuild. */
    void takeUnixStyle(final UnixStyle style) {
        this.unixStyle = style;
    }

    /** Puts a look on the desktop and has the machine keep it. */
    void keepUnixStyle(final UnixStyle style) {
        this.unixStyle = style;
        rebuildSkin();
        PacketDistributor.sendToServer(new SetSettingPayload(desktop.hostPos(), "unixstyle", style.encoded()));
    }

    /** The colours of the panel and the menu, which may wear another theme than the windows. */
    UnixInk unixPanel() {
        if (unixPanel == null) {
            final UnixInk windows = Objects.requireNonNull(skin.unixInk(), "a desktop with a theme");
            unixPanel = unixStyle.panel() == UnixTheme.SYSTEM ? windows : unixInk(windows.desk(), unixStyle.panel());
        }
        return unixPanel;
    }

    /** The colours of the panel, the menu and the desktop's names, for what every desktop draws alike. */
    DesktopTheme unixTheme() {
        if (unixTheme == null) {
            unixTheme = DesktopTheme.unix(unixPanel());
        }
        return unixTheme;
    }

    /** Whether a Night Light is on over the screen now: Droidix's by its hours, GNOME's while it is asked for. */
    boolean warm() {
        return desktop.panelStyle() == PanelStyle.DROIDIX ? droidixStyle.warmAt(minuteOfDay() / MINUTES_PER_HOUR)
                : skin.unixInk() != null && unixStyle.warm();
    }

    /** Makes the skin again when the sun has gone down or come up over a desktop that follows it. */
    void followTheSun() {
        final UnixInk ink = skin.unixInk();
        if (ink != null && !ink.glass() && ink.dark() != unixStyle.darkAt(minuteOfDay() / MINUTES_PER_HOUR, system())) {
            rebuildSkin();
        }
    }

    /** The colours this desktop would have in another style: what a theme is picked by. */
    UnixInk inkFor(final UnixStyle style) {
        final UnixInk worn = Objects.requireNonNull(skin.unixInk(), "a desktop with a theme");
        return UnixInk.of(worn.desk(), era(), style.theme().on(system()), darkIn(style),
                style.accent() == UnixStyle.NO_ACCENT ? accent : 0xFF << 24 | style.accent());
    }

    /** Whether this desktop would be dark in that style, at this hour. */
    boolean darkIn(final UnixStyle style) {
        return style.darkAt(minuteOfDay() / MINUTES_PER_HOUR, system());
    }

    /* {@code theme} as it is on this system, at this hour, in the colour picked for it. */
    private UnixInk unixInk(final UnixInk.Desk desk, final UnixTheme theme) {
        final int picked = unixStyle.accent() == UnixStyle.NO_ACCENT ? accent : 0xFF << 24 | unixStyle.accent();
        return UnixInk.of(desk, era(), theme.on(system()), unixStyle.darkAt(minuteOfDay() / MINUTES_PER_HOUR,
                system()), picked);
    }

    private String system() {
        final ResourceLocation os = desktop.osId();
        return os == null ? "" : os.getPath();
    }

    /** Droidix's look as this desktop wears it. */
    DroidixStyle droidixStyle() {
        return droidixStyle;
    }

    /** Whether Droidix is dark now, which on a machine that follows the sun changes with the hour. */
    boolean droidixDark() {
        return droidixStyle.darkAt(minuteOfDay() / MINUTES_PER_HOUR);
    }

    /** Takes the look the machine keeps, as its listing brings it; the skin follows at the next rebuild. */
    void takeDroidixStyle(final DroidixStyle style) {
        this.droidixStyle = style;
    }

    /** Puts a look on the desktop and has the machine keep it. */
    void keepDroidixStyle(final DroidixStyle style) {
        this.droidixStyle = style;
        rebuildSkin();
        PacketDistributor.sendToServer(new SetSettingPayload(desktop.hostPos(), "droidixstyle", style.encoded()));
    }

    /**
     * The host computer's hardware era, read from its block entity so the skin and the monitor frame match the
     * chassis. Never null: a host that cannot name an era yet (a rack whose unit the client has not received) gets
     * the era it was handed in with, a manual's picture of a desktop the one its page names, and otherwise the
     * Standard one, since the frame's geometry is asked for every frame by the recipe viewer as well.
     */
    Era era() {
        if (ClientHosts.at(desktop.hostPos()) instanceof IOsHost be) {
            final Era era = be.displayEra();
            if (era != null) {
                return era;
            }
        }
        final Era given = desktop.givenEra();
        return given != null ? given : HardwareEra.STANDARD;
    }

    /**
     * The era the desktop's look goes by. A Linux distribution brings the GNOME of the machine's own time; a Solarix
     * came with one GNOME for each version of it, and has that one on whatever machine it runs.
     */
    Era lookEra() {
        final OsDef system = OsRegistry.getOs(desktop.osId());
        return system == null || system.platform() != Platform.SOLARIX ? era()
                : SolarixFamily.deskEra(system.familyRank(), era());
    }

    /** The world's time of day as the taskbar clock shows it, in the format the owner chose (dayTime 0 is 06:00). */
    String clockText() {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return "";
        }
        final int totalMin = minuteOfDay();
        final int hour24 = totalMin / 60;
        final int minute = totalMin % 60;
        if (clock12h) {
            final int h12 = hour24 % 12 == 0 ? 12 : hour24 % 12;
            return String.format(Locale.ROOT, "%d:%02d %s", h12, minute, hour24 < 12 ? "AM" : "PM");
        }
        return String.format(Locale.ROOT, "%02d:%02d", hour24, minute);
    }

    /** The minute of the world's day counted from midnight, for a clock that has hands instead of figures. */
    int minuteOfDay() {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return 0;
        }
        final long dayTime = mc.level.getDayTime();
        return GameCalendar.hourOf(dayTime) * MINUTES_PER_HOUR + GameCalendar.minuteOf(dayTime);
    }

    /** Which day of the world it is, counted from zero as every machine's clock counts it, for a calendar page. */
    int dayOfWorld() {
        final Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0 : (int) (GameCalendar.day(mc.level.getDayTime()) % (LAST_PAGE + 1));
    }
}
