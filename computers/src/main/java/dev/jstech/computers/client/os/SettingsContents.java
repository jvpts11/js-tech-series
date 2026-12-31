/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.audio.SoundOutput;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.gui.ChromoAge;
import dev.jstech.computers.gui.DroidixStyle;
import dev.jstech.computers.gui.EffectsPages;
import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.gui.UnixStyle;
import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.ExperienceIndex;
import dev.jstech.computers.internet.AddressPlan;
import dev.jstech.computers.notebook.PowerMode;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.ThisPcPayload;
import dev.jstech.computers.operation.payload.desktop.MachineAddressPayload;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.operation.payload.program.UpdatePayloads;
import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.DesktopEffects;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.autopilot.Autopilot;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.computers.program.Accents;
import dev.jstech.computers.program.ThemePreset;
import dev.jstech.computers.remote.RemoteAccess;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * What each subject of the settings holds (computers/docs/design/interface.md), said once for every system: a page is
 * told what to show and the system's own look draws it ({@link SettingsPage}).
 */
final class SettingsContents {

    private final MachineSettings machine;
    private final RenameComputerDialog renamer;
    private final SettingsOutline outline;
    private final ChromoAboutPage chromo;
    private final CinnamonThemes cinnamon;
    private final SettingsBackground background;
    /** Whether a fixed address is chosen, which the page asks before the machine has one. */
    private boolean fixed;
    /** The answer the choice was last taken from. */
    @Nullable
    private MachineAddressPayload answered;

    /** The sizes the desktop is drawn at, the largest first, as percentages of its own size. */
    private static final List<Integer> SCALES = List.of(100, 90, 80, 75, 66, 50);
    /** The accounts a system runs its own work as, as its process list names them. */
    private static final String FRAMES_SYSTEM = "SYSTEM";
    private static final String UNIX_ROOT = "root";
    /** The Frames that came with Remote Desktop: XP and every one after it. */
    private static final Set<PanelStyle> REMOTE_DESKTOP = EnumSet.of(PanelStyle.FRAMES_XP, PanelStyle.FRAMES_7,
            PanelStyle.FRAMES_10, PanelStyle.FRAMES_11);
    private static final String WAY_IN = "write";
    private static final String TO_READ = "read";
    private static final int PATH_MOST = 96;
    private static final int NAME_MOST = 24;
    private static final int ADDRESS_MOST = 24;
    private static final int SHARE_STEP = 10;
    private static final int THOUSAND = 1000;
    private static final int HUNDRED = 100;
    /** A game hour in ticks, for the lease's renewal: a day is 24000 ticks. */
    private static final long HOUR = 1000L;
    private static final int DAY = 24;
    private static final int LINE = 13;

    /** @param choose opens the system's file window on the player's drawings, for one to hang on the desktop */
    SettingsContents(final MachineSettings machine, final RenameComputerDialog renamer, final SettingsOutline outline,
                     final Runnable choose) {
        this.machine = machine;
        this.renamer = renamer;
        this.outline = outline;
        this.chromo = new ChromoAboutPage(machine.host());
        this.cinnamon = new CinnamonThemes(machine);
        this.background = new SettingsBackground(machine, outline, choose);
    }

    /** Whether the page has anything to say of that subject on the desktop the window is on. */
    static boolean has(final SettingsSubject subject) {
        final DesktopState desktop = DesktopScreen.current();
        final OsSkin skin = desktop == null ? OsSkin.fallback() : desktop.prefs().skin();
        final boolean unix = skin.unixInk() != null;
        return switch (subject) {
            case COLOURS -> unix || desktop != null && desktop.panelStyle() == PanelStyle.DROIDIX;
            case ICONS, PANEL, POINTER -> unix;
            case EFFECTS -> effects(desktop) != null;
            case DESK, PHONE -> desktop != null && desktop.panelStyle() == PanelStyle.DROIDIX;
            case ABOUT_CHROMO -> desktop != null && desktop.panelStyle() == PanelStyle.CHROMO;
            case FIRMWARE, LOOK, BACKGROUND, TASKBAR, CLOCK, DISPLAY, SOUND, STORAGE, MEMORY, NETWORK, SHARING,
                    ADDRESS, PROGRAMS, UPDATES, USERS, REMOTE, SYSTEM, AUTOPILOT -> true;
        };
    }

    /** Fills the page with a subject. */
    void draw(final SettingsSubject subject, final SettingsPage page) {
        final SettingsSnapshotPayload data = this.machine.data();
        if (data == null) {
            page.note(PagePen.say(SettingsTexts.LOADING));
            return;
        }
        switch (subject) {
            case LOOK -> this.look(page);
            case COLOURS -> this.colours(page);
            case ICONS -> this.piece(page, "icons", SettingsTexts.ICONS_TOLD, this.machine.unixStyle().icons());
            case PANEL -> this.piece(page, "panel", SettingsTexts.PANEL_TOLD, this.machine.unixStyle().panel());
            case POINTER -> this.piece(page, "pointer", SettingsTexts.POINTER_TOLD,
                    this.machine.unixStyle().pointer());
            case BACKGROUND -> this.background.draw(page);
            case TASKBAR -> page.pick("taskbar", PagePen.say(SettingsTexts.TASKBAR),
                    PagePen.say(SettingsTexts.TASKBAR_TOLD),
                    List.of(PagePen.say(SettingsTexts.CENTER), PagePen.say(SettingsTexts.LEFT)),
                    this.machine.centred() ? 0 : 1, to -> this.machine.set(MachineSettings.TASKBAR,
                            to == 0 ? MachineSettings.CENTER : MachineSettings.LEFT));
            case CLOCK -> page.pick("clock", PagePen.say(SettingsTexts.CLOCK), PagePen.say(SettingsTexts.CLOCK_TOLD),
                    List.of(PagePen.say(SettingsTexts.HOUR_24), PagePen.say(SettingsTexts.HOUR_12)),
                    this.machine.halfDay() ? 1 : 0, to -> this.machine.set(MachineSettings.CLOCK,
                            to == 1 ? MachineSettings.HALF_DAY : MachineSettings.WHOLE_DAY));
            case EFFECTS -> this.effects(page);
            case DISPLAY -> this.display(page);
            case SOUND -> this.sound(page, data.sound());
            case STORAGE -> storage(page, data);
            case MEMORY -> memory(page, data);
            case NETWORK -> this.network(page);
            case SHARING -> this.sharing(page, data);
            case ADDRESS -> this.address(page);
            case PROGRAMS -> this.programs(page, data);
            case UPDATES -> this.updates(page);
            case USERS -> users(page);
            case REMOTE -> this.remote(page);
            case SYSTEM -> this.system(page, data);
            case FIRMWARE -> page.act("firmware", PagePen.say(SettingsTexts.FIRMWARE_NAME),
                    PagePen.say(SettingsTexts.FIRMWARE_TOLD), PagePen.say(SettingsTexts.RESTART),
                    this.machine.monitor() != null, this.machine::restartToFirmware);
            case DESK -> desk(page);
            case PHONE -> page.act("phone", PagePen.say(SettingsTexts.PHONE_NAME),
                    PagePen.say(SettingsTexts.PHONE_TOLD), PagePen.say(SettingsTexts.OPEN), true,
                    () -> DesktopScreen.requestOpen("jsc:your_phone"));
            case AUTOPILOT -> this.autopilot(page);
            case ABOUT_CHROMO -> this.chromo.draw(page);
        }
    }

    /** What there is to set in an entry of Frames 10's home, by the entry's name. */
    static TextKey about(final String entry) {
        return switch (entry) {
            case "display" -> SettingsTexts.DISPLAY_ABOUT;
            case "sound" -> SettingsTexts.SOUND_ABOUT;
            case "storage" -> SettingsTexts.STORAGE_ABOUT;
            case "address" -> SettingsTexts.ADDRESS_ABOUT;
            case "network" -> SettingsTexts.NETWORK_ABOUT;
            case "personalize" -> SettingsTexts.PERSONALIZE_ABOUT;
            case "programs" -> SettingsTexts.PROGRAMS_ABOUT;
            case "users" -> SettingsTexts.USERS_ABOUT;
            default -> SettingsTexts.SYSTEM_ABOUT;
        };
    }

    /** What an entry of the list has to say of a subject in a few words, for a system that tells it under the name. */
    String told(final SettingsSubject subject) {
        final SettingsSnapshotPayload data = this.machine.data();
        if (data == null) {
            return "";
        }
        return switch (subject) {
            case NETWORK -> PagePen.say(DesktopState.hostNetworked(this.machine.host()) ? SettingsTexts.LINKED
                    : SettingsTexts.UNLINKED);
            case PHONE -> PagePen.say(SettingsTexts.PHONE_SHORT);
            case PROGRAMS -> PagePen.say(SettingsTexts.INSTALLED.with(data.installed().size()));
            case BACKGROUND, DISPLAY -> PagePen.say(SettingsTexts.DISPLAY_SHORT);
            case SOUND -> this.machine.muted() ? PagePen.say(SettingsTexts.MUTE) : percent(this.machine.volume());
            case STORAGE -> {
                long used = 0;
                long whole = 0;
                for (final SettingsSnapshotPayload.DiskUse disk : data.disks()) {
                    used += disk.usedMb();
                    whole += disk.capMb();
                }
                yield PagePen.say(SettingsTexts.USED_OF.with(DiskSpec.sizeLabel(used), DiskSpec.sizeLabel(whole)));
            }
            case USERS -> player();
            case SYSTEM -> data.osLabel();
            default -> "";
        };
    }

    /** Opens the rename of the computer's two names: the one people see and the one the network knows. */
    void rename() {
        final MachineAddressPayload a = this.machine.address();
        final SettingsSnapshotPayload data = this.machine.data();
        final DesktopState desktop = DesktopScreen.current();
        this.renamer.open(desktop != null && desktop.prefs().skin().frames(), data == null ? "" : data.computerName(),
                a == null ? "" : a.hostname(), a == null ? "" : a.zone(), a == null ? List.of() : a.taken());
    }

    /** The name of the player at the screen. */
    static String player() {
        final Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? "" : mc.player.getGameProfile().getName();
    }

    static String percent(final int value) {
        return PagePen.say(SettingsTexts.PERCENT.with(value));
    }

    /** The effects page of a desktop, or null for a system with nothing to switch. */
    @Nullable
    static EffectsPages.Page effects(@Nullable final DesktopState desktop) {
        return desktop == null ? null : EffectsPages.of(desktop.panelStyle(), desktop.periodPanel());
    }

    // how it looks

    private void look(final SettingsPage page) {
        final DesktopState desktop = DesktopScreen.current();
        final OsSkin skin = page.pen().skin();
        if (desktop != null && skin.unixInk() != null) {
            this.unixThemes(page, desktop, skin.unixInk());
            return;
        }
        final List<ThemePreset> presets = List.of(ThemePreset.values());
        final List<String> names = List.of(PagePen.say(SettingsTexts.THEME_SYSTEM),
                PagePen.say(SettingsTexts.THEME_OCEAN), PagePen.say(SettingsTexts.THEME_SLATE));
        page.pick("theme", PagePen.say(SettingsTexts.THEME), PagePen.say(SettingsTexts.THEME_TOLD), names,
                presets.indexOf(ThemePreset.byId(this.machine.theme())),
                to -> this.machine.set(MachineSettings.THEME, presets.get(to).id()));
        final List<Integer> accents = Accents.PALETTE.get().all();
        int chosen = -1;
        for (int i = 0; i < accents.size(); i++) {
            if ((accents.get(i) & 0xFFFFFF) == this.machine.accent()) {
                chosen = i;
            }
        }
        page.colours("accent", PagePen.say(SettingsTexts.ACCENT), accents, chosen,
                to -> this.machine.setAccent(accents.get(to)));
        final boolean darkByAge = desktop != null && desktop.panelStyle() == PanelStyle.CHROMO
                && ChromoAge.of(desktop.prefs().era()).dark();
        if (skin.hasDarkTheme() && !darkByAge) {
            page.flip("dark", PagePen.say(SettingsTexts.DARK_MODE), PagePen.say(SettingsTexts.DARK_TOLD),
                    this.machine.dark(), on -> this.machine.set(MachineSettings.DARK,
                            on ? MachineSettings.ON : MachineSettings.OFF));
        }
    }

    /** A Unix desktop's themes, each a little desk wearing it. */
    private void unixThemes(final SettingsPage page, final DesktopState desktop, final UnixInk ink) {
        final UnixStyle style = this.machine.unixStyle();
        if (ink.desk() == UnixInk.Desk.GNOME && !ink.glass()) {
            page.head(PagePen.say(SettingsTexts.STYLE));
            final List<UnixStyle.Tone> tones = List.of(UnixStyle.Tone.LIGHT, UnixStyle.Tone.DARK);
            final boolean dark = desktop.prefs().darkIn(style);
            page.pictures("tone", tones.size(), DeskThumb.W, DeskThumb.H, List.of(PagePen.say(SettingsTexts.LIGHT),
                    PagePen.say(SettingsTexts.DARK)), dark ? 1 : 0, (at, x, y, w, h) -> DeskThumb.draw(page.pen(), x,
                    y, 1.0F, desktop, style.withTone(tones.get(at))),
                    to -> this.machine.setUnixStyle(style.withTone(tones.get(to))));
            final List<UnixTheme> themes = themes(ink.desk());
            page.pick("theme", PagePen.say(SettingsTexts.THEME), PagePen.say(SettingsTexts.UNIX_THEME_TOLD),
                    names(themes, desktop), themes.indexOf(style.theme()),
                    to -> this.machine.setUnixStyle(style.withTheme(themes.get(to))));
            return;
        }
        final List<UnixTheme> themes = themes(ink.desk());
        if (this.outline == SettingsOutline.CINNAMON) {
            this.cinnamon.draw(page, desktop, ink, themes, names(themes, desktop));
            return;
        }
        page.pictures("theme", themes.size(), DeskThumb.W * 3 / 4, DeskThumb.H * 3 / 4, names(themes, desktop),
                themes.indexOf(style.theme()), (at, x, y, w, h) -> DeskThumb.draw(page.pen(), x, y, 0.75F, desktop,
                        style.withTheme(themes.get(at))),
                to -> this.machine.setUnixStyle(style.withTheme(themes.get(to))));
        page.note(PagePen.say(SettingsTexts.THEMES_NOTE));
    }

    private void colours(final SettingsPage page) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop == null) {
            return;
        }
        if (desktop.panelStyle() == PanelStyle.DROIDIX) {
            this.droidixColours(page, desktop);
            return;
        }
        final UnixInk ink = page.pen().skin().unixInk();
        if (ink == null) {
            return;
        }
        final UnixStyle style = this.machine.unixStyle();
        // Cinnamon's colours and tones stand on its page of themes, where they are seen on the desk.
        final boolean apart = this.outline == SettingsOutline.CINNAMON;
        if (!apart) {
            final List<Integer> all = accentsOf(ink, style);
            page.colours("accent", PagePen.say(SettingsTexts.ACCENT), all,
                    style.accent() == UnixStyle.NO_ACCENT ? 0 : all.indexOf(style.accent()),
                    to -> this.machine.setUnixStyle(style.withAccent(to == 0 ? UnixStyle.NO_ACCENT : all.get(to))));
        }
        if (ink.glass()) {
            page.note(PagePen.say(SettingsTexts.GLASS_IS_DARK));
            return;
        }
        if (ink.desk() != UnixInk.Desk.GNOME && !apart) {
            final List<UnixStyle.Tone> tones = List.of(UnixStyle.Tone.THEME, UnixStyle.Tone.LIGHT,
                    UnixStyle.Tone.DARK);
            page.pick("tone", PagePen.say(SettingsTexts.STYLE), null, List.of(PagePen.say(SettingsTexts.AS_THE_THEME),
                    PagePen.say(SettingsTexts.LIGHT), PagePen.say(SettingsTexts.DARK)),
                    Math.max(0, tones.indexOf(style.tone())),
                    to -> this.machine.setUnixStyle(style.withTone(tones.get(to))));
        }
        page.flip("sun", PagePen.say(SettingsTexts.FOLLOW_SUN), PagePen.say(SettingsTexts.FOLLOW_SUN_TOLD),
                style.tone() == UnixStyle.Tone.SUN, on -> this.machine.setUnixStyle(
                        style.withTone(on ? UnixStyle.Tone.SUN : UnixStyle.Tone.THEME)));
        page.flip("warm", PagePen.say(UnixTexts.NIGHT_LIGHT), PagePen.say(SettingsTexts.WARM_TOLD), style.warm(),
                on -> this.machine.setUnixStyle(style.withWarm(on)));
    }

    /** One piece of the theme picked apart: whose icons, panel or pointer. */
    private void piece(final SettingsPage page, final String id, final TextKey told, final UnixTheme now) {
        final DesktopState desktop = DesktopScreen.current();
        final UnixInk ink = page.pen().skin().unixInk();
        if (desktop == null || ink == null) {
            return;
        }
        final List<UnixTheme> themes = new ArrayList<>(themes(ink.desk()));
        final List<String> names = new ArrayList<>(names(themes, desktop));
        names.set(0, PagePen.say(SettingsTexts.WITH_THE_THEME));
        page.pick("piece." + id, PagePen.say(told), null, names, Math.max(0, themes.indexOf(now)), to -> {
            final UnixStyle style = this.machine.unixStyle();
            final UnixTheme picked = themes.get(to);
            this.machine.setUnixStyle(switch (id) {
                case "icons" -> style.withIcons(picked);
                case "panel" -> style.withPanel(picked);
                default -> style.withPointer(picked);
            });
        });
    }

    private void droidixColours(final SettingsPage page, final DesktopState desktop) {
        final DroidixStyle style = desktop.prefs().droidixStyle();
        final List<DroidixStyle.Light> lights = List.of(DroidixStyle.Light.values());
        final List<Integer> colours = new ArrayList<>();
        for (final DroidixStyle.Light light : lights) {
            colours.add(DroidixInk.accentOf(light, light == DroidixStyle.Light.WALLPAPER ? WallpaperFrost.of(desktop)
                    : null, desktop.prefs().droidixDark()) & 0xFFFFFF);
        }
        page.colours("accent", PagePen.say(SettingsTexts.ACCENT), colours, lights.indexOf(style.light()),
                to -> this.keep(desktop, style.withLight(lights.get(to))));
        final List<DroidixStyle.Theme> themes = List.of(DroidixStyle.Theme.DARK, DroidixStyle.Theme.LIGHT,
                DroidixStyle.Theme.DUSK);
        page.pick("dark", PagePen.say(SettingsTexts.DARK_THEME), PagePen.say(SettingsTexts.DARK_THEME_TOLD),
                List.of(PagePen.say(SettingsTexts.ON), PagePen.say(SettingsTexts.OFF),
                        PagePen.say(SettingsTexts.AT_DUSK)), themes.indexOf(style.theme()),
                to -> this.keep(desktop, style.withTheme(themes.get(to))));
        final List<DroidixStyle.NightLight> nights = List.of(DroidixStyle.NightLight.OFF, DroidixStyle.NightLight.ON,
                DroidixStyle.NightLight.DUSK);
        page.pick("warm", PagePen.say(UnixTexts.NIGHT_LIGHT), PagePen.say(SettingsTexts.WARM_TOLD),
                List.of(PagePen.say(SettingsTexts.OFF), PagePen.say(SettingsTexts.ON),
                        PagePen.say(SettingsTexts.AT_DUSK)), nights.indexOf(style.nightLight()),
                to -> this.keep(desktop, style.withNightLight(nights.get(to))));
    }

    /** Droidix's bar of tasks and the widgets on its desk. */
    private static void desk(final SettingsPage page) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop == null) {
            return;
        }
        final DroidixStyle style = desktop.prefs().droidixStyle();
        page.flip("bar", PagePen.say(SettingsTexts.BAR_OF_TASKS), PagePen.say(SettingsTexts.BAR_TOLD),
                !style.barHides(), on -> desktop.prefs().keepDroidixStyle(style.withBarHides(!on)));
        page.flip("widgets", PagePen.say(SettingsTexts.WIDGETS), PagePen.say(SettingsTexts.WIDGETS_TOLD),
                !style.widgets().isEmpty(), on -> desktop.prefs().keepDroidixStyle(new DroidixStyle(style.theme(),
                        style.light(), style.nightLight(), style.barHides(),
                        on ? DroidixStyle.STARTING : List.of())));
    }

    private void keep(final DesktopState desktop, final DroidixStyle style) {
        desktop.prefs().keepDroidixStyle(style);
        this.machine.changed();
    }

    /** What moves and what shines, by the system's own words for each ({@link EffectsPages}). */
    private void effects(final SettingsPage page) {
        final EffectsPages.Page defined = effects(DesktopScreen.current());
        if (defined == null) {
            return;
        }
        final DesktopEffects now = this.machine.effects();
        if (noVideoDriver()) {
            page.note(PagePen.say(SettingsTexts.NO_VIDEO_DRIVER));
        } else if (now.basic()) {
            page.note(PagePen.say(EffectsPageTexts.BASIC_NOTE));
        }
        int nth = 0;
        for (final EffectsPages.IRow row : defined.rows()) {
            final String id = "effect." + nth++;
            switch (row) {
                case EffectsPages.Heading heading -> page.head(PagePen.say(heading.text()));
                case EffectsPages.Note note -> page.note(PagePen.say(note.text()));
                case EffectsPages.Check check -> page.flip(id, PagePen.say(check.label()), null,
                        check.inverted() == now.switchedOff(check.effect()),
                        on -> this.machine.setEffects(List.of(check.effect()), on != check.inverted()));
                case EffectsPages.Toggle toggle -> page.flip(id, PagePen.say(toggle.label()),
                        toggle.description() == null ? null : PagePen.say(toggle.description()),
                        toggle.inverted() == now.switchedOff(toggle.effect()),
                        on -> this.machine.setEffects(List.of(toggle.effect()), on != toggle.inverted()));
                case EffectsPages.Slider slider -> page.slide(id, PagePen.say(slider.label()),
                        nearest(slider.speeds(), now.speed()), 0, slider.speeds().size() - 1, 1,
                        at -> at == 0 ? PagePen.say(slider.low()) : at == slider.speeds().size() - 1
                                ? PagePen.say(slider.high()) : "",
                        at -> this.speed(slider.speeds().get(at)));
                case EffectsPages.Choice choice -> page.pick(id, PagePen.say(choice.label()), null,
                        List.of(PagePen.say(choice.on()), PagePen.say(choice.off())),
                        now.switchedOff(choice.effect()) ? 1 : 0,
                        to -> this.machine.setEffects(List.of(choice.effect()), to == 0));
                case EffectsPages.SpeedChoice speed -> page.pick(id, PagePen.say(speed.label()), null,
                        speed.names().stream().map(PagePen::say).toList(), nearest(speed.speeds(), now.speed()),
                        to -> this.speed(speed.speeds().get(to)));
                case EffectsPages.Presets presets -> page.pick(id, "", null,
                        presets.names().stream().map(PagePen::say).toList(), preset(presets, now), to -> {
                            if (to != EffectsPages.PRESET_CUSTOM) {
                                this.machine.setEffects(presets.effects(), to != EffectsPages.PRESET_PERFORMANCE);
                            }
                        });
            }
        }
    }

    private void speed(final int percent) {
        this.machine.set(MachineSettings.EFFECT_SPEED, Integer.toString(percent));
    }

    // what it is made of

    /* Whether the system's own display driver is gone from its disk, deleted or lost to corruption. */
    private static boolean noVideoDriver() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop != null && desktop.lacks(SystemTree.Role.VIDEO);
    }

    private void display(final SettingsPage page) {
        // Frames 10 heads each thing on a page and has the ways to what goes with it at the page's foot.
        final boolean headed = this.outline == SettingsOutline.FRAMES_10;
        if (headed) {
            page.head(PagePen.say(SettingsTexts.BRIGHTNESS));
        }
        page.slide("brightness", PagePen.say(headed ? SettingsTexts.CHANGE_BRIGHTNESS : SettingsTexts.BRIGHTNESS),
                this.machine.brightness(), 0, HUNDRED, 1, SettingsContents::percent,
                to -> this.machine.set(MachineSettings.BRIGHTNESS, Integer.toString(to)));
        final int now = this.machine.scale();
        final List<Integer> sizes = new ArrayList<>(SCALES);
        if (!sizes.contains(now)) {
            sizes.add(now);
            sizes.sort((a, b) -> b - a);
        }
        if (headed) {
            page.space(5);
            page.head(PagePen.say(SettingsTexts.SCALE_AND_LAYOUT));
        }
        if (noVideoDriver()) {
            // The one size a desktop without its driver has: nothing to choose, and why.
            page.fact(PagePen.say(SettingsTexts.SCALE), percent(now));
            page.note(PagePen.say(SettingsTexts.NO_VIDEO_DRIVER));
        } else {
            page.pick("scale", PagePen.say(headed ? SettingsTexts.SCALE_TOLD : SettingsTexts.SCALE),
                    headed ? null : PagePen.say(SettingsTexts.SCALE_TOLD),
                    sizes.stream().map(SettingsContents::percent).toList(), sizes.indexOf(now),
                    to -> this.machine.set(MachineSettings.SCALE, Integer.toString(sizes.get(to))));
        }
        if (headed) {
            page.space(5);
            page.head(PagePen.say(SettingsTexts.MONITOR_NAME));
        }
        page.fact(PagePen.say(SettingsTexts.MONITOR_NAME), PagePen.say(SettingsTexts.MONITOR_LINKED));
        final ThisPcPayload.WireMachine parts = this.machine.machine();
        page.fact(PagePen.say(SettingsTexts.GRAPHICS), parts.gpuLabel().isEmpty() ? PagePen.say(ThisPcTexts.NONE)
                : PagePen.say(parts.gpuLabel()));
        if (headed) {
            page.space(5);
            page.head(PagePen.say(SettingsTexts.RELATED));
            page.link("related.wallpaper", PagePen.say(SettingsTexts.WALLPAPER),
                    () -> ActiveDesktop.openSettingsPage(SettingsSubject.BACKGROUND));
            page.link("related.graphics", PagePen.say(SettingsTexts.GRAPHICS_CARD),
                    () -> DesktopScreen.requestOpen("jsc:device_manager"));
            page.link("related.effects", PagePen.say(SettingsSubject.EFFECTS.title()),
                    () -> ActiveDesktop.openSettingsPage(SettingsSubject.EFFECTS));
        }
    }

    private void sound(final SettingsPage page, final SettingsSnapshotPayload.Sound sound) {
        page.slide("volume", PagePen.say(SettingsTexts.VOLUME), this.machine.volume(), 0, HUNDRED, 1,
                SettingsContents::percent, to -> this.machine.set(MachineSettings.VOLUME, Integer.toString(to)));
        page.flip("mute", PagePen.say(SettingsTexts.MUTE), null, this.machine.muted(),
                on -> this.machine.set(MachineSettings.MUTE, on ? MachineSettings.ON : MachineSettings.OFF));
        final List<SoundOutput> outputs = List.of(SoundOutput.values());
        page.pick("output", PagePen.say(SettingsTexts.OUTPUT), null, outputs.stream().map(one -> PagePen.say(
                switch (one) {
                    case MONITOR -> SettingsTexts.OUTPUT_MONITOR;
                    case SPEAKERS -> SettingsTexts.OUTPUT_SPEAKERS;
                    case BOTH -> SettingsTexts.OUTPUT_BOTH;
                })).toList(), outputs.indexOf(SoundOutput.byId(this.machine.output())),
                to -> this.machine.set(MachineSettings.OUTPUT, outputs.get(to).id()));
        page.fact(PagePen.say(SettingsTexts.SOUND_HARDWARE), sound.hardware().isEmpty()
                ? PagePen.say(SettingsTexts.NO_SOUND_HARDWARE) : PagePen.say(sound.hardware()));
        if (sound.speakers().isEmpty()) {
            page.fact(PagePen.say(SettingsTexts.SPEAKERS), PagePen.say(SettingsTexts.NO_SPEAKERS));
        }
        for (final SettingsSnapshotPayload.SpeakerRow speaker : sound.speakers()) {
            page.fact(speaker.name().isEmpty() ? PagePen.say(SettingsTexts.UNNAMED_SPEAKER) : speaker.name(),
                    PagePen.say(switch (speaker.side()) {
                        case LEFT -> SettingsTexts.SIDE_LEFT;
                        case RIGHT -> SettingsTexts.SIDE_RIGHT;
                        case BOTH -> SettingsTexts.SIDE_BOTH;
                    }));
        }
        page.act("test", PagePen.say(SettingsTexts.TEST_NAME), null, PagePen.say(SettingsTexts.TEST), sound.plays(),
                this.machine::testSound);
    }

    private static void storage(final SettingsPage page, final SettingsSnapshotPayload data) {
        for (final SettingsSnapshotPayload.DiskUse disk : data.disks()) {
            page.bar(PagePen.say(disk.system() ? SettingsTexts.SYSTEM_DISK.with(disk.label()) : disk.label()),
                    PagePen.say(SettingsTexts.USED_OF.with(DiskSpec.sizeLabel(disk.usedMb()),
                            DiskSpec.sizeLabel(disk.capMb()))),
                    disk.capMb() > 0 ? (int) Math.min(HUNDRED, HUNDRED * disk.usedMb() / disk.capMb()) : 0);
        }
        if (data.disks().isEmpty()) {
            page.note(PagePen.say(SettingsTexts.NO_DISKS));
        }
    }

    private static void memory(final SettingsPage page, final SettingsSnapshotPayload data) {
        page.bar(PagePen.say(SettingsTexts.MEMORY), PagePen.say(SettingsTexts.USED_OF.with(
                PagePen.say(SettingsTexts.MEGABYTES.with(grouped(data.ramUsedMb()))),
                PagePen.say(SettingsTexts.MEGABYTES.with(grouped(data.ramMb()))))),
                data.ramMb() > 0 ? Math.min(HUNDRED, HUNDRED * data.ramUsedMb() / data.ramMb()) : 0);
        for (final SettingsSnapshotPayload.RamUse use : data.ramUses()) {
            page.fact(use.label(), PagePen.say(SettingsTexts.MEGABYTES.with(grouped(use.mb()))));
        }
    }

    /** The link, the part of the system disk the network may use, and whether others may run programs here. */
    private void network(final SettingsPage page) {
        final boolean linked = DesktopState.hostNetworked(this.machine.host());
        page.fact(PagePen.say(SettingsTexts.LINK_NAME), PagePen.say(linked ? SettingsTexts.LINKED
                : SettingsTexts.UNLINKED));
        page.slide("netshare", PagePen.say(SettingsTexts.PUBLIC_SHARE), this.machine.netShare(), 0, THOUSAND,
                SHARE_STEP, at -> String.format(Locale.ROOT, "%.1f%%", at / 10.0),
                to -> this.machine.set(MachineSettings.NET_SHARE, Integer.toString(to)));
        page.flip("remote", PagePen.say(SettingsTexts.REMOTE_PROGRAMS), PagePen.say(SettingsTexts.REMOTE_TOLD),
                this.machine.remoteAllowed(), on -> this.machine.set(MachineSettings.REMOTE,
                        on ? MachineSettings.ON : MachineSettings.OFF));
    }

    /** The folders the computer shares, each with its mode, and a field to share another. */
    private void sharing(final SettingsPage page, final SettingsSnapshotPayload data) {
        this.machine.askAddress();
        int nth = 0;
        for (final SettingsSnapshotPayload.ShareRow share : data.shares()) {
            final String id = "share." + nth++;
            page.row(share.path(), null, share.writable(), List.of(
                    new SettingsPage.Key(id + ".read", PagePen.say(SettingsTexts.READ), !share.writable(), true,
                            () -> this.machine.act(MachineSettings.SHARE, share.path() + " " + TO_READ)),
                    new SettingsPage.Key(id + ".write", PagePen.say(SettingsTexts.WRITE), share.writable(), true,
                            () -> this.machine.act(MachineSettings.SHARE, share.path() + " " + WAY_IN)),
                    new SettingsPage.Key(id + ".remove", PagePen.say(SettingsTexts.REMOVE),
                            () -> this.machine.act(MachineSettings.UNSHARE, share.name()))));
        }
        if (data.shares().isEmpty()) {
            page.note(PagePen.say(SettingsTexts.NO_SHARES));
        }
        final TextField field = page.field("share.path", PagePen.say(SettingsTexts.SHARE_ANOTHER), "",
                PagePen.say(SettingsTexts.SHARE_HINT), PATH_MOST, true, null);
        page.buttons(List.of(
                new SettingsPage.Key("share.to_read", PagePen.say(SettingsTexts.SHARE_READ_ONLY),
                        () -> this.share(field, TO_READ)),
                new SettingsPage.Key("share.to_write", PagePen.say(SettingsTexts.SHARE_FOR_WRITING),
                        () -> this.share(field, WAY_IN))));
        final MachineAddressPayload a = this.machine.address();
        final String host = a != null && !a.fqdn().isEmpty() ? a.fqdn().split("\\.", 2)[0]
                : data.computerName().isEmpty() ? "computer"
                : data.computerName().toLowerCase(Locale.ROOT).replace(' ', '-');
        page.note(PagePen.say(SettingsTexts.REACHED_AS.with(host)) + " "
                + PagePen.say(SettingsTexts.CC_REACHES_AS.with(host)));
    }

    /** Shares the folder that was typed; nothing typed, nothing sent. */
    private void share(final TextField field, final String mode) {
        final String path = field.edit().strip();
        if (!path.isEmpty()) {
            this.machine.act(MachineSettings.SHARE, path + " " + mode);
            field.set("");
        }
    }

    /**
     * The computer's addresses (computers/docs/design/internet.md): the name it is known by, its IPv4 address from the
     * Mainframe or fixed by hand with the gateway and DNS server beside it, and its IPv6 one, which it makes itself.
     */
    private void address(final SettingsPage page) {
        this.machine.askAddress();
        final MachineAddressPayload a = this.machine.address();
        if (a == null) {
            page.note(PagePen.say(SettingsTexts.LOADING));
            return;
        }
        if (a != this.answered) {
            this.answered = a;
            this.renamer.takenNow(a.zone(), a.taken());
            // A refused address leaves the choice as it was made, so the address can be typed again.
            if (a.notice().isEmpty()) {
                this.fixed = a.fixed();
            }
        }
        if (a.ipv4().isEmpty()) {
            page.note(PagePen.say(SettingsTexts.NO_ADDRESS));
            return;
        }
        page.fact(PagePen.say(SettingsTexts.KNOWN_AS), a.fqdn());
        if (!a.reserved()) {
            page.pick("address.source", PagePen.say(SettingsTexts.IPV4), null, List.of(
                    PagePen.say(SettingsTexts.FROM_MAINFRAME), PagePen.say(SettingsTexts.FIXED_ADDRESS)),
                    this.fixed ? 1 : 0, to -> {
                        this.fixed = to == 1;
                        this.machine.changed();
                    });
        }
        final Map<TextKey, String> own = new LinkedHashMap<>();
        own.put(SettingsTexts.IP_ADDRESS, a.ipv4());
        own.put(SettingsTexts.PREFIX, "/" + AddressPlan.PREFIX_LENGTH + "  "
                + AddressPlan.mask(AddressPlan.PREFIX_LENGTH));
        own.put(SettingsTexts.GATEWAY, a.gateway());
        own.put(SettingsTexts.DNS_SERVER, a.dns());
        final List<TextField> boxes = new ArrayList<>();
        final boolean typed = this.fixed && !a.reserved();
        for (final Map.Entry<TextKey, String> one : own.entrySet()) {
            final TextField box = page.hands().field("address." + boxes.size());
            // What was typed for a fixed address stays until it is applied, whatever the machine answers meanwhile.
            boxes.add(page.field("address." + boxes.size(), PagePen.say(one.getKey()),
                    typed && box != null && !box.edit().isEmpty() ? box.edit() : one.getValue(), "", ADDRESS_MOST,
                    typed, null));
        }
        final String state = !a.notice().isEmpty() ? PagePen.say(a.notice())
                : PagePen.say(a.reserved() ? SettingsTexts.RESERVED_LINE.text()
                : a.fixed() ? SettingsTexts.FIXED_LINE.with(a.ipv4()) : renewal(a.renewsInTicks()));
        if (a.notice().isEmpty()) {
            page.note(state);
        } else {
            page.say(state);
        }
        if (!a.reserved()) {
            page.buttons(List.of(new SettingsPage.Key("address.apply", PagePen.say(SettingsTexts.APPLY),
                    () -> this.machine.setAddress(this.fixed, boxes.stream().map(TextField::edit).toList()))));
        }
        page.fact(PagePen.say(SettingsTexts.IPV6), a.ipv6().isEmpty() ? PagePen.say(ThisPcTexts.NONE) : a.ipv6());
        page.note(PagePen.say(a.ipv6().isEmpty() ? SettingsTexts.NO_IPV6 : SettingsTexts.IPV6_SELF));
    }

    /** What the Mirror has newer, each with its Update, or that there is nothing. */
    private void updates(final SettingsPage page) {
        final Map<String, UpdatePayloads.Update> updates = this.machine.updates();
        if (updates.isEmpty()) {
            page.say(PagePen.say(SettingsTexts.UP_TO_DATE));
            return;
        }
        this.updateAll(page, updates);
        for (final Map.Entry<String, UpdatePayloads.Update> one : new TreeMap<>(updates).entrySet()) {
            page.row(programName(one.getKey()), PagePen.say(SettingsTexts.UPDATE_AVAILABLE.with(
                    one.getValue().available(), one.getValue().installed().isEmpty() ? "-"
                            : one.getValue().installed())), false, List.of(new SettingsPage.Key(
                    "update." + one.getKey(), PagePen.say(SettingsTexts.UPDATE), true, true,
                    () -> this.machine.update(List.of(one.getKey())))));
        }
    }

    /** How many the Mirror has newer, and the key that gets them all. */
    private void updateAll(final SettingsPage page, final Map<String, UpdatePayloads.Update> updates) {
        page.row(PagePen.say((updates.size() == 1 ? SettingsTexts.UPDATES_ONE : SettingsTexts.UPDATES_MANY)
                .with(updates.size())), null, true, List.of(new SettingsPage.Key("update.all",
                PagePen.say(SettingsTexts.UPDATE_ALL), true, true,
                () -> this.machine.update(List.copyOf(updates.keySet())))));
    }

    private static String programName(final String id) {
        final ResourceLocation key = ResourceLocation.tryParse(id);
        final ProgramSpec spec = key == null ? null : OsRegistry.getProgram(key);
        return spec != null ? spec.displayName() : id.substring(id.indexOf(':') + 1);
    }

    /** The programs, each with its Uninstall, and those the Mirror has newer marked with an Update. */
    private void programs(final SettingsPage page, final SettingsSnapshotPayload data) {
        final Map<String, UpdatePayloads.Update> updates = this.machine.updates();
        if (!updates.isEmpty()) {
            this.updateAll(page, updates);
        }
        if (data.installed().isEmpty()) {
            page.note(PagePen.say(SettingsTexts.NO_PROGRAMS));
        }
        for (final String id : data.installed()) {
            final String name = programName(id);
            final UpdatePayloads.Update waiting = updates.get(id);
            final List<SettingsPage.Key> keys = new ArrayList<>();
            if (waiting != null) {
                keys.add(new SettingsPage.Key("update." + id, PagePen.say(SettingsTexts.UPDATE), true, true,
                        () -> this.machine.update(List.of(id))));
            }
            keys.add(new SettingsPage.Key("uninstall." + id, PagePen.say(SettingsTexts.UNINSTALL),
                    () -> this.machine.uninstall(id)));
            page.row(name, waiting == null ? null : PagePen.say(SettingsTexts.UPDATE_AVAILABLE.with(
                    waiting.available(), waiting.installed().isEmpty() ? "-" : waiting.installed())), waiting != null,
                    keys);
        }
    }

    private static void users(final SettingsPage page) {
        final OsSkin skin = page.pen().skin();
        page.fact(PagePen.say(SettingsTexts.SIGNED_IN), player());
        page.fact(PagePen.say(SettingsTexts.ACCOUNT), ProcessDef.PLAYER);
        // The Quince systems of the classic years had one user and no account above them.
        if (!skin.quince()) {
            page.fact(PagePen.say(SettingsTexts.SYSTEM_ACCOUNT), skin.frames() ? FRAMES_SYSTEM : UNIX_ROOT);
        }
    }

    /** Who may use the screen from another computer, as the computer's Remote settings say, and who does now. */
    private void remote(final SettingsPage page) {
        this.machine.askAccess();
        final RemotePayload.Access a = this.machine.access();
        if (a == null) {
            page.note(PagePen.say(SettingsTexts.LOADING));
            return;
        }
        page.say(PagePen.say(!a.allow() ? SettingsTexts.NOBODY_ELSE.text() : a.users().isEmpty()
                ? SettingsTexts.ANYONE_ELSE.text() : SettingsTexts.ONLY_THESE.with(String.join(", ", a.users()))));
        if (a.allow() && a.vnc()) {
            page.say(PagePen.say(SettingsTexts.VNC_TOO));
        }
        page.space(2);
        page.head(PagePen.say(SettingsTexts.USING_NOW));
        if (a.sessions().isEmpty()) {
            page.note(PagePen.say(SettingsTexts.NOBODY_NOW));
        }
        for (final RemotePayload.SessionLine on : a.sessions()) {
            page.fact(on.who(), on.from());
        }
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null && REMOTE_DESKTOP.contains(desktop.panelStyle())) {
            page.buttons(List.of(new SettingsPage.Key("remote.desktop", PagePen.say(SettingsTexts.REMOTE_DESKTOP),
                    SystemPropertiesApp::openOnRemote)));
        } else {
            page.note(PagePen.say(SettingsTexts.SET_IN.with(page.pen().skin().frames() ? RemoteAccess.FRAMES_FILE
                    : RemoteAccess.UNIX_FILE)));
        }
    }

    /** The machine: its names, its parts and its system. */
    private void system(final SettingsPage page, final SettingsSnapshotPayload d) {
        this.machine.askAddress();
        final OsSkin skin = page.pen().skin();
        final ThisPcPayload.WireMachine m = this.machine.machine();
        final MachineAddressPayload a = this.machine.address();
        final String none = PagePen.say(ThisPcTexts.NONE);
        page.field("name", PagePen.say(SettingsTexts.COMPUTER_NAME), d.computerName(),
                PagePen.say(SettingsTexts.UNNAMED), NAME_MOST, true,
                name -> this.machine.act(MachineSettings.NAME, name));
        if (a != null && !a.fqdn().isEmpty()) {
            page.fact(PagePen.say(SettingsTexts.FULL_NAME), a.fqdn());
        }
        page.buttons(List.of(new SettingsPage.Key("rename", PagePen.say(skin.frames() ? SettingsTexts.RENAME_PC
                : ThisPcTexts.RENAME_TITLE), this::rename)));
        final DesktopState desktop = DesktopScreen.current();
        final NotebookBlockEntity notebook = desktop == null ? null : desktop.notebook();
        if (notebook != null) {
            final List<PowerMode> modes = List.of(PowerMode.values());
            page.pick("power_mode", PagePen.say(SettingsTexts.POWER_MODE), PagePen.say(SettingsTexts.POWER_MODE_TOLD),
                    modes.stream().map(mode -> PagePen.say(mode.label())).toList(), modes.indexOf(notebook.powerMode()),
                    to -> this.machine.set(MachineSettings.POWER_MODE, modes.get(to).id()));
        }
        page.head(PagePen.say(SettingsTexts.DEVICE_SPECS));
        if (skin.form() == OsSkin.Form.AERO) {
            this.rating(page, d.experience());
        }
        page.fact(PagePen.say(SettingsTexts.BOARD), m.boardLabel().isEmpty() ? none : PagePen.say(m.boardLabel()));
        page.fact(PagePen.say(SettingsTexts.PROCESSOR), m.cpuLabel().isEmpty()
                ? PagePen.say(SettingsTexts.PROCESSOR_VALUE.with(d.cpuLabel(), d.cpuMhz()))
                : PagePen.say(m.processors()));
        if (!d.cpuArch().isEmpty()) {
            // Read off the processor itself: what the Linux About pages are told of it, a Frames is told nothing of.
            page.fact(PagePen.say(SettingsTexts.SYSTEM_TYPE), PagePen.say(ThisPcTexts.OS_TYPE_VALUE.with(
                    (this.machine.wideProcessor() ? ThisPcTexts.BITS_64 : ThisPcTexts.BITS_32).text(), d.cpuArch())));
        }
        page.fact(PagePen.say(SettingsTexts.INSTALLED_MEMORY), d.ramMb() > 0
                ? PagePen.say(SettingsTexts.MEGABYTES.with(grouped(d.ramMb()))) : none);
        page.fact(PagePen.say(SettingsTexts.GRAPHICS), !m.gpuLabel().isEmpty() ? PagePen.say(m.gpuLabel())
                : d.vramMb() > 0 ? PagePen.say(SettingsTexts.VRAM.with(d.vramMb())) : none);
        page.fact(PagePen.say(SettingsTexts.POWER_SUPPLY), m.psuLabel().isEmpty() ? none : PagePen.say(m.psuLabel()));
        page.fact(PagePen.say(SettingsTexts.PERIPHERALS), m.peripherals().isEmpty()
                ? PagePen.say(ThisPcTexts.NONE_LINKED) : PagePen.say(m.peripherals()));
        page.space(4);
        final String house = d.osLabel().isEmpty() ? "" : Branding.houseOf(d.osLabel()).name();
        page.head(PagePen.say(SettingsTexts.SYSTEM_SPECS.with(house.isEmpty()
                ? PagePen.say(SettingsSubject.SYSTEM.title()) : house)));
        page.fact(PagePen.say(SettingsTexts.EDITION), d.osLabel().isEmpty() ? PagePen.say(ThisPcTexts.NO_SYSTEM)
                : d.osLabel());
        page.fact(PagePen.say(SettingsTexts.PLATFORM), d.platform());
        page.fact(PagePen.say(SettingsTexts.BUILD), PagePen.say(m.buildValid() ? ThisPcTexts.COMES_UP
                : ThisPcTexts.NOT_VALID));
    }

    /** Frames 7's rating of the machine: its base score, what set it, and the five it is the lowest of. */
    private void rating(final SettingsPage page, final ExperienceIndex index) {
        final Map<TextKey, Integer> scores = scores(index);
        TextKey lowest = SettingsTexts.PROCESSOR_SCORE;
        for (final Map.Entry<TextKey, Integer> one : scores.entrySet()) {
            if (one.getValue() == index.base()) {
                lowest = one.getKey();
                break;
            }
        }
        page.fact(PagePen.say(SettingsTexts.RATING), PagePen.say(SettingsTexts.SET_BY.with(
                ExperienceIndex.shown(index.base()), PagePen.say(lowest.with("")).strip())));
        final List<String> all = new ArrayList<>();
        scores.forEach((name, score) -> all.add(PagePen.say(name.with(ExperienceIndex.shown(score)))));
        page.note(String.join(", ", all));
    }

    static Map<TextKey, Integer> scores(final ExperienceIndex index) {
        final Map<TextKey, Integer> out = new LinkedHashMap<>();
        out.put(SettingsTexts.PROCESSOR_SCORE, index.processor());
        out.put(SettingsTexts.MEMORY_SCORE, index.memory());
        out.put(SettingsTexts.DISK_SCORE, index.disk());
        out.put(SettingsTexts.GRAPHICS_SCORE, index.graphics());
        out.put(SettingsTexts.GAMING_SCORE, index.gaming());
        return out;
    }

    /** Frames 12's assistant: whether the machine can run it, and whether it does. */
    private void autopilot(final SettingsPage page) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop == null) {
            return;
        }
        final boolean on = FramesAutopilot.on(desktop);
        final int tops = FramesAutopilot.tops(desktop);
        final boolean can = tops >= Autopilot.LEAST_TOPS;
        page.fact(PagePen.say(SettingsTexts.AUTOPILOT_NPU), PagePen.say(tops > 0 ? SettingsTexts.TOPS.with(tops)
                : ThisPcTexts.NONE.text()));
        if (can) {
            page.flip("autopilot", PagePen.say(SettingsSubject.AUTOPILOT.title()),
                    PagePen.say(SettingsTexts.AUTOPILOT_TOLD), on, to -> FramesAutopilot.turn(desktop, to));
        } else {
            page.note(PagePen.say(SettingsTexts.AUTOPILOT_NEEDS.with(Autopilot.LEAST_TOPS)));
        }
    }

    // small helps

    /** The themes a desk offers: its own, the system's, and every distribution's. */
    /** The colours what is chosen may be marked in: the theme's own first. */
    static List<Integer> accentsOf(final UnixInk ink, final UnixStyle style) {
        final List<Integer> all = new ArrayList<>();
        all.add(UnixInk.themed(style.theme() == UnixTheme.SYSTEM ? ink.theme() : style.theme(), ink.desk())
                & 0xFFFFFF);
        for (final int colour : UnixInk.choices()) {
            if (!all.contains(colour & 0xFFFFFF)) {
                all.add(colour & 0xFFFFFF);
            }
        }
        return all;
    }

    private static List<UnixTheme> themes(final UnixInk.Desk desk) {
        final List<UnixTheme> out = new ArrayList<>();
        out.add(UnixTheme.SYSTEM);
        for (final UnixTheme theme : UnixTheme.values()) {
            if (theme != UnixTheme.SYSTEM && (theme.anyDesktop() || desk == UnixInk.Desk.PLASMA)) {
                out.add(theme);
            }
        }
        return out;
    }

    private static List<String> names(final List<UnixTheme> themes, final DesktopState desktop) {
        return themes.stream().map(theme -> PagePen.say(theme == UnixTheme.SYSTEM ? SettingsTexts.AS_IT_CAME
                : UnixThemeTexts.of(theme, desktop.panelStyle()))).toList();
    }

    private static int nearest(final List<Integer> speeds, final int now) {
        int best = 0;
        for (int i = 1; i < speeds.size(); i++) {
            if (Math.abs(speeds.get(i) - now) < Math.abs(speeds.get(best) - now)) {
                best = i;
            }
        }
        return best;
    }

    private static int preset(final EffectsPages.Presets presets, final DesktopEffects now) {
        int off = 0;
        for (final String effect : presets.effects()) {
            off += now.switchedOff(effect) ? 1 : 0;
        }
        return off == 0 ? EffectsPages.PRESET_CHOOSE : off == presets.effects().size()
                ? EffectsPages.PRESET_PERFORMANCE : EffectsPages.PRESET_CUSTOM;
    }

    /** The lease's line: when the Mainframe renews it, at half its length, as a DHCP client renews. */
    private static Text renewal(final long ticks) {
        final long hours = ticks / HOUR;
        if (hours >= 2 * DAY) {
            return SettingsTexts.RENEWS_DAYS.with(hours / DAY);
        }
        if (hours >= DAY) {
            return SettingsTexts.RENEWS_DAY.text();
        }
        return hours >= 2 ? SettingsTexts.RENEWS_HOURS.with(hours) : SettingsTexts.RENEWS_SOON.text();
    }

    static String grouped(final long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }
}
