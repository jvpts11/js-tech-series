/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.CdePalette;
import dev.jstech.computers.gui.CdeScheme;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Grounds;
import dev.jstech.core.client.gui.component.IMenuLook;
import dev.jstech.core.api.client.ISkin;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The one drawing framework every desktop program paints through, so a program looks like the OS it runs on
 * rather than carrying its own hardcoded chrome. A skin is resolved from the installed desktop. Each skin is a
 * <em>distinct design</em>, not a recolour of one layout: its {@link Form} is drawn by a chrome of its own, and the
 * skin adds the colours that are its alone. It is the core's {@link ISkin}, so the core's components paint through
 * it as well.
 *
 * <ul>
 *   <li>{@link Form#BEVEL} (Frames 95): raised/sunken 3D bevels, a navy title, grey chrome, square.</li>
 *   <li>{@link Form#LUNA} (Frames XP): blue gradients, white title text, green active tab; only the TOP
 *       window corners are rounded (XP kept square bottom corners).</li>
 *   <li>{@link Form#AERO} (Frames 7): a frame and title of tinted glass the desktop shows through, the title on a
 *       white glow, a red close button, the top corners rounded.</li>
 *   <li>{@link Form#METRO} (Frames 10): square, a white window with a thin accent border, caption buttons with no
 *       face until hovered, flat grey push buttons.</li>
 *   <li>{@link Form#FLAT} (Frames 11 and the modern Linux desktops): light chrome with DARK title text, flat
 *       fills, a thin accent line, all four window corners gently rounded.</li>
 * </ul>
 *
 * <p>Every colour is a declared palette, which a resource pack can recolour: each skin's own,
 * {@code jsc:skin/<skin>}, and each form's chrome, {@code jsc:chrome/<form>}. They are asked for each time something
 * is painted, so a change of pack reaches a program that is already open.
 */
@PaletteHolder
public final class OsSkin implements ISkin {

    /**
     * The shape language a skin draws its primitives in. A period Unix desktop is not the Frames 95
     * bevel in other colours (it has its own geometry) so KDE and GNOME on Legacy hardware each get
     * a form of their own rather than a recolour.
     */
    public enum Form {
        BEVEL, LUNA,
        /** Frames 7: glass frames over the desktop, rounded at the top. */
        AERO,
        /** Frames 10: square, white, a thin accent border. */
        METRO,
        FLAT,
        /** KDE of the early 2000s: vertical title gradient, single-pixel borders, soft greys. */
        KDE2,
        /** GNOME of the late 1990s: thick frame, centred title, warm greys, chunky bevelled studs. */
        GNOME1,
        /** KDE 4 of the Transition: Oxygen windows, a soft grey title centred, round buttons, top corners rounded. */
        OXYGEN,
        /** GNOME 2 of the Transition: Clearlooks, a blue title with white words, glossy studs, warm grey bodies. */
        CLEARLOOKS,
        /** Motif, which is CDE: one grey, light and shade for relief, and a palette everything is read from. */
        MOTIF,
        /** The Quince System: one bit, black on white, its titles striped. */
        ONE_BIT,
        /** Quince OS 9's Platinum: light greys, bevels and pinstripes. */
        PLATINUM,
        /** Quince OS X's Pulp: gel buttons and lights, brushed greys and pinstripes. */
        PULP,
        /** OPEN LOOK, OpenWindows': one light grey, black outlines, the title centred, the window menu and the pin. */
        OPEN_LOOK,
        /** CTWM, NetBSD's: black outlines, an orange title with the focus, white boxes for its buttons. */
        CTWM
    }

    /** A window-control glyph, so the control's shape can vary independently of its meaning. */
    public enum Control {
        MINIMIZE, MAXIMIZE, RESTORE, CLOSE
    }

    /** Where a window's buttons stand on its title bar. */
    public enum Controls {
        /** All three at the right end, close outermost: every Frames edition and most Unix desktops. */
        RIGHT(3, 13),
        /** Motif's: the window's menu, its one way out, at the left end; minimise and maximise at the right. */
        MENU_LEFT(0, 0),
        /** The Quince System's: the close box at the left end, and nothing else on the bar. */
        CLOSE_LEFT(0, 0),
        /** Quince OS 9's: the close box at the left end, the zoom and collapse boxes at the right. */
        CLASSIC(0, 0),
        /** Quince OS X's and after: the three lights at the left end, close, minimise and zoom. */
        LIGHTS(0, 0),
        /** Droidix's: all three at the right end, well apart, in the middle of a taller bar. */
        SPACED(6, 16),
        /** Plasma's and Ubuntu's: all three at the right end, a little apart, in the middle of the bar. */
        WIDE(8, 14),
        /** Cinnamon's: three little squares at the right end, in the middle of the bar. */
        SNUG(5, 13),
        /** GNOME's: its one button at the right end. A window is put away from the panel, and maximised by its bar. */
        CLOSE_RIGHT(6, 0);

        /* How far the last button is from the right edge, and each from the next, for those that stand there. */
        private final int margin;
        private final int step;

        Controls(final int margin, final int step) {
            this.margin = margin;
            this.step = step;
        }

        /** Whether the window has a minimise and a maximise of its own. */
        public boolean both() {
            return this != CLOSE_LEFT && this != CLOSE_RIGHT;
        }

        /** Whether every button stands at the right end of the bar, close outermost. */
        boolean atRight() {
            return this.margin > 0;
        }

        /** Whether the buttons stand in the middle of the bar rather than near its top. */
        boolean inTheMiddle() {
            return this.atRight() && this != RIGHT;
        }

        int margin() {
            return this.margin;
        }

        int step() {
            return this.step;
        }
    }

    private final IFormChrome chrome;
    private final Supplier<SkinColours> colours;
    /** The accent chosen for this computer in Settings, over the skin's own, or {@code 0} for none. */
    private final int accentOverride;
    private final int topRadius;
    private final int bottomRadius;
    private final boolean titleShadow;
    /** The desktop environment id path this skin belongs to (the icon set and wallpaper key). */
    private final String desktopPath;
    /** The icon set of a desktop that drew its own over a face it shares with another, or null for the face's. */
    private final String ownIcons;

    /** The icon set the Transition Unix desktops draw with: Frames XP's, glossy as theirs were. */
    private static final String TRANSITION_ICONS = "frames_xp";
    /* A block progress bar: the gap round its blocks, and a block with the gap after it. */
    private static final int PROGRESS_INSET = 2;
    private static final int PROGRESS_PITCH = 6;

    // Frames 95: classic grey bevel, navy title, square corners.
    static final OsSkin FRAMES_95 = new OsSkin(BevelChrome.INSTANCE, 0, 0, false, "frames_95",
            Palettes.declare(JsComputers.MODID, "skin/frames_95", new SkinColours(
                    0xFFFFFFFF, 0xFFC0C0C0, 0xFF000000, 0xFF000080, 0xFF000000, 0xFF505050, 0xFFFFFFFF,
                    0xFF000080, 0xFFFFFFFF, 0xFFD4D0C8)));

    // Frames XP: Luna blue gradients, white title, cream client; ONLY the top corners are rounded.
    static final OsSkin FRAMES_XP = new OsSkin(LunaChrome.INSTANCE, 2, 0, true, "frames_xp",
            Palettes.declare(JsComputers.MODID, "skin/frames_xp", new SkinColours(
                    0xFFFFFFFF, 0xFFECECF6, 0xFF0831D9, 0xFF2C66BD, 0xFF10203A, 0xFF5A6B85, 0xFFFFFFFF,
                    0xFF2C66BD, 0xFFFFFFFF, 0xFFD8E4FB)));

    // Frames 7: glass frames with black titles on a white glow, a pale dialog face; the top corners rounded.
    static final OsSkin FRAMES_7 = new OsSkin(AeroChrome.INSTANCE, 3, 0, false, "frames_7",
            Palettes.declare(JsComputers.MODID, "skin/frames_7", new SkinColours(
                    0xFF000000, 0xFFF0F0F0, 0xFF283C5A, 0xFF3399FF, 0xFF000000, 0xFF6B6B6B, 0xFFFFFFFF,
                    0xFFCCE8FF, 0xFF000000, 0xFFE5F3FB)));

    // Frames 7 Basic: the same frames on a card that cannot run the glass, opaque, as the system fell back to them.
    private static final OsSkin FRAMES_7_BASIC = new OsSkin(AeroChrome.BASIC, 3, 0, false, "frames_7",
            Palettes.declare(JsComputers.MODID, "skin/frames_7_basic", new SkinColours(
                    0xFF000000, 0xFFF0F0F0, 0xFF6D84A3, 0xFF3399FF, 0xFF000000, 0xFF6B6B6B, 0xFFFFFFFF,
                    0xFFCCE8FF, 0xFF000000, 0xFFE5F3FB)));

    // Frames Server 2003: XP's programs and icons in the classic grey windows it was set to.
    static final OsSkin FRAMES_SERVER_2003 = new OsSkin(BevelChrome.SERVER, 0, 0, false, "frames_xp",
            Palettes.declare(JsComputers.MODID, "skin/frames_server_2003", new SkinColours(
                    0xFFFFFFFF, 0xFFD4D0C8, 0xFF404040, 0xFF0A246A, 0xFF000000, 0xFF505050, 0xFFFFFFFF,
                    0xFF0A246A, 0xFFFFFFFF, 0xFFE4E2DC)));

    // Frames Server 2008: Frames 7's frames with no glass and no rounded corner.
    static final OsSkin FRAMES_SERVER_2008 = new OsSkin(AeroChrome.SERVER, 0, 0, false, "frames_7",
            Palettes.declare(JsComputers.MODID, "skin/frames_server_2008", new SkinColours(
                    0xFF101820, 0xFFF0F0F0, 0xFF2A3A4C, 0xFF2A7A9C, 0xFF000000, 0xFF6B6B6B, 0xFFFFFFFF,
                    0xFFCCE8FF, 0xFF000000, 0xFFE5F3FB)));

    // Frames 10: white square windows with a thin accent border and black titles; nothing rounded.
    static final OsSkin FRAMES_10 = new OsSkin(MetroChrome.LIGHT, 0, 0, false, "frames_10",
            Palettes.declare(JsComputers.MODID, "skin/frames_10", new SkinColours(
                    0xFF000000, 0xFFFFFFFF, 0xFF1883D7, 0xFF0078D7, 0xFF000000, 0xFF6D6D6D, 0xFFFFFFFF,
                    0xFFCCE8FF, 0xFF000000, 0xFFE5F3FF)));

    /* Frames 10 (dark): the same square form on the near black of its dark mode, chosen in Settings. */
    private static final OsSkin FRAMES_10_DARK = new OsSkin(MetroChrome.DARK, 0, 0, false, "frames_10",
            Palettes.declare(JsComputers.MODID, "skin/frames_10_dark", new SkinColours(
                    0xFFFFFFFF, 0xFF2B2B2B, 0xFF3A3A3A, 0xFF2D8FE2, 0xFFFFFFFF, 0xFFA6A6A6, 0xFF1F1F1F,
                    0xFF0063B1, 0xFFFFFFFF, 0xFF3A3A3A)));

    // Frames 11: flat light chrome with DARK title text and a thin accent; all corners rounded.
    static final OsSkin FRAMES_11 = new OsSkin(FlatChrome.LIGHT, 2, 2, false, "frames_11",
            Palettes.declare(JsComputers.MODID, "skin/frames_11", new SkinColours(
                    0xFF202434, 0xFFFAFAFE, 0xFFC0C4D2, 0xFF3A6AE0, 0xFF202434, 0xFF6B7488, 0xFFFFFFFF,
                    0xFFE7EEFC, 0xFF1D4ED8, 0xFFF0F1F7)));

    /*
     * Frames 11 (dark): the same flat shape language on a dark slate palette, chosen in Settings. A brighter
     * accent keeps contrast on the dark ground.
     */
    private static final OsSkin FRAMES_11_DARK = new OsSkin(FlatChrome.DARK, 2, 2, false, "frames_11",
            Palettes.declare(JsComputers.MODID, "skin/frames_11_dark", new SkinColours(
                    0xFFE7E9EF, 0xFF1E212A, 0xFF3A4150, 0xFF5B84F0, 0xFFE7E9EF, 0xFF9AA2B2, 0xFF14171F,
                    0xFF2A3A63, 0xFFDCE7FF, 0xFF262B36)));

    // Frames 12: its Autopilot's pane for every window, white falling to a pale blue, by day and by night; all square.
    static final OsSkin FRAMES_12 = new OsSkin(AutopilotChrome.DAY, 0, 0, false, "frames_12",
            Palettes.declare(JsComputers.MODID, "skin/frames_12", new SkinColours(
                    0xFF1B2033, 0xFFF7F9FF, 0xFFC9D3E8, 0xFF2F6FE0, 0xFF1B2033, 0xFF626A82, 0xFFFFFFFF,
                    0xFFDFEAFD, 0xFF1D56C4, 0xFFEEF3FE)));
    private static final OsSkin FRAMES_12_DARK = new OsSkin(AutopilotChrome.NIGHT, 0, 0, false, "frames_12",
            Palettes.declare(JsComputers.MODID, "skin/frames_12_dark", new SkinColours(
                    0xFFECEFF8, 0xFF222735, 0xFF454D62, 0xFF6C97F5, 0xFFECEFF8, 0xFFA2ABC0, 0xFF1A1E29,
                    0xFF263655, 0xFFDCE7FF, 0xFF2A3040)));

    /*
     * GNOME, KDE Plasma and Cinnamon as their makers ship them, one face an age; what a distribution's theme or the
     * player makes of them is another of the same, mixed for the machine.
     */
    static final OsSkin KDE_PLASMA = unix(UnixInk.plain(UnixInk.Desk.PLASMA, HardwareEra.STANDARD));
    static final OsSkin KDE_PLASMA_ADVANCED = unix(UnixInk.plain(UnixInk.Desk.PLASMA, HardwareEra.ADVANCED));
    static final OsSkin KDE_PLASMA_EXA = unix(UnixInk.plain(UnixInk.Desk.PLASMA, HardwareEra.EXA));
    static final OsSkin GNOME = unix(UnixInk.plain(UnixInk.Desk.GNOME, HardwareEra.STANDARD));
    static final OsSkin GNOME_ADVANCED = unix(UnixInk.plain(UnixInk.Desk.GNOME, HardwareEra.ADVANCED));
    static final OsSkin GNOME_EXA = unix(UnixInk.plain(UnixInk.Desk.GNOME, HardwareEra.EXA));
    static final OsSkin CINNAMON = unix(UnixInk.plain(UnixInk.Desk.CINNAMON, HardwareEra.STANDARD));
    static final OsSkin CINNAMON_EXA = unix(UnixInk.plain(UnixInk.Desk.CINNAMON, HardwareEra.EXA));

    // OpenWindows on Solarix 2: OPEN LOOK's greys, black ink, Sun's blue for what is chosen.
    static final OsSkin OPEN_LOOK = new OsSkin(OpenLookChrome.INSTANCE, 0, 0, false, "cde",
            Palettes.declare(JsComputers.MODID, "skin/open_look", new SkinColours(
                    0xFF000000, 0xFFCCCCCC, 0xFF000000, 0xFF3A5A9A, 0xFF000000, 0xFF5A5A5A, 0xFFFFFFFF,
                    0xFF3A5A9A, 0xFFFFFFFF, 0xFFBDBDBD)));

    // CTWM on NetBSD: X's black and white, its panels grey, its orange for what has the focus.
    static final OsSkin CTWM = new OsSkin(CtwmChrome.INSTANCE, 0, 0, false, "cde",
            Palettes.declare(JsComputers.MODID, "skin/ctwm", new SkinColours(
                    0xFF000000, 0xFFFFFFFF, 0xFF000000, 0xFFF08A20, 0xFF000000, 0xFF5A5A5A, 0xFFFFFFFF,
                    0xFFF08A20, 0xFF000000, 0xFFC4C4C4)));

    /*
     * Droidix on the PC, of the Exa: flat tones from its wallpaper by day and by night, and the icons of its phones on
     * both.
     */
    static final String DROIDIX_ICONS = "droidix";
    static final OsSkin DROIDIX = new OsSkin(DroidixChrome.NIGHT, 0, 0, false, DROIDIX_ICONS,
            Palettes.declare(JsComputers.MODID, "skin/droidix", new SkinColours(
                    0xFFE2EAB9, 0xFF1B1B16, 0xFF45443A, 0xFFC3CC93, 0xFFE8E5D8, 0xFFA5A294, 0xFF2F2F27,
                    0xFF434A21, 0xFFE2EAB9, 0xFF23231D)));
    static final OsSkin DROIDIX_DAY = new OsSkin(DroidixChrome.DAY, 0, 0, false, DROIDIX_ICONS,
            Palettes.declare(JsComputers.MODID, "skin/droidix_day", new SkinColours(
                    0xFF2C3209, 0xFFF7F5EC, 0xFFCFCCB9, 0xFF59612F, 0xFF1D1C16, 0xFF625F54, 0xFFE3E1D1,
                    0xFFDDE4B8, 0xFF2C3209, 0xFFEEECDF)));

    /*
     * ChromoOS, one face an age (computers/docs/design/operating-systems.md): square windows, a grey title on the
     * Standard, a bluer one on the Advanced and navy on the Exa, Doodle's blue for the accent on all three.
     */
    static final OsSkin CHROMO_STANDARD = new OsSkin(FlatChrome.CHROMO, 0, 0, false, "chromo_os",
            Palettes.declare(JsComputers.MODID, "skin/chromo_standard", new SkinColours(
                    0xFF3C4043, 0xFFF1F3F4, 0xFFC9CED6, 0xFF1A73E8, 0xFF3C4043, 0xFF5F6368, 0xFFFFFFFF,
                    0xFFD2E3FC, 0xFF1967D2, 0xFFE8EAED)));
    static final OsSkin CHROMO_ADVANCED = new OsSkin(FlatChrome.CHROMO, 0, 0, false, "chromo_os",
            Palettes.declare(JsComputers.MODID, "skin/chromo_advanced", new SkinColours(
                    0xFF3C4043, 0xFFE9EEF6, 0xFFC9CED6, 0xFF1A73E8, 0xFF3C4043, 0xFF5F6368, 0xFFFFFFFF,
                    0xFFD2E3FC, 0xFF1967D2, 0xFFDDE5F2)));
    static final OsSkin CHROMO_EXA = new OsSkin(FlatChrome.CHROMO_DARK, 0, 0, false, "chromo_os",
            Palettes.declare(JsComputers.MODID, "skin/chromo_exa", new SkinColours(
                    0xFFE8EAED, 0xFF152238, 0xFF2B3B58, 0xFF8AB4F8, 0xFFE8EAED, 0xFF9AA7B8, 0xFF0D1626,
                    0xFF1F3A5F, 0xFF8AB4F8, 0xFF1C2A44)));

    /*
     * The same desktops as they looked on Legacy-era hardware. These are not the modern skins in older
     * colours: each carries its own geometry, because that is what actually told the two apart at the
     * time. KDE ran cold blue-grey with vertical gradients and hairline borders; GNOME ran warm putty
     * with a thick frame and a centred title, since a separate window manager drew its decoration.
     */

    static final OsSkin KDE_PLASMA_LEGACY = new OsSkin(Kde2Chrome.INSTANCE, 0, 0, true, "kde_plasma",
            Palettes.declare(JsComputers.MODID, "skin/kde_plasma_legacy", new SkinColours(
                    0xFFFFFFFF, 0xFFD6D2CD, 0xFF6F6A64, 0xFF1D4C80, 0xFF1A1A1A, 0xFF5F5A54, 0xFFFFFFFF,
                    0xFF33679F, 0xFFFFFFFF, 0xFFC7C2BB)));

    static final OsSkin GNOME_LEGACY = new OsSkin(Gnome1Chrome.INSTANCE, 0, 0, true, "gnome",
            Palettes.declare(JsComputers.MODID, "skin/gnome_legacy", new SkinColours(
                    0xFFFFFFFF, 0xFFD6D2C8, 0xFFB0AA9C, 0xFF6D5A78, 0xFF1A1A1A, 0xFF5C574E, 0xFFFFFFFF,
                    0xFF6D5A78, 0xFFFFFFFF, 0xFFC4BFB2)));

    /*
     * The same desktops on Transition hardware, as they looked at the end of the 2000s: KDE 4 with Plasma's Air and
     * Oxygen's grey windows, GNOME 2 with Clearlooks' blue titles. Their icons are the glossy ones of the period.
     */

    static final OsSkin KDE_PLASMA_TRANSITION = new OsSkin(OxygenChrome.INSTANCE, 4, 0, false, "kde_plasma",
            Palettes.declare(JsComputers.MODID, "skin/kde_plasma_transition", new SkinColours(
                    0xFF232323, 0xFFE0DFDE, 0xFF9D9B99, 0xFF4C93DC, 0xFF232323, 0xFF6E6C6A, 0xFFFFFFFF,
                    0xFF7CB7EF, 0xFFFFFFFF, 0xFFD3E4F5)));

    static final OsSkin GNOME_TRANSITION = new OsSkin(ClearlooksChrome.INSTANCE, 3, 0, false, "gnome",
            Palettes.declare(JsComputers.MODID, "skin/gnome_transition", new SkinColours(
                    0xFFFFFFFF, 0xFFEDEDED, 0xFF6D8FB8, 0xFF6A96CF, 0xFF1A1A1A, 0xFF6B6964, 0xFFFFFFFF,
                    0xFF86ABD9, 0xFFFFFFFF, 0xFFDCE5F2)));

    /*
     * Quince's five faces (computers/docs/design/quince.md): the Quince System in one bit, Quince OS 9 in Platinum,
     * Quince OS X in Pulp up to the Transition and flat after it, and quinceOS's own; their icons are the three sets
     * Quince drew, classic, Platinum, and the one every system from Quince OS X on shares.
     */
    static final OsSkin QUINCE_ONE_BIT = new OsSkin(QuinceChrome.ONE_BIT, 0, 0, false, "quince_system",
            Palettes.declare(JsComputers.MODID, "skin/quince_system", new SkinColours(
                    0xFF000000, 0xFFFFFFFF, 0xFF000000, 0xFF000000, 0xFF000000, 0xFF000000, 0xFFFFFFFF,
                    0xFF000000, 0xFFFFFFFF, 0xFFFFFFFF)));

    static final OsSkin QUINCE_PLATINUM = new OsSkin(QuinceChrome.PLATINUM, 0, 0, false, "quince_os_9",
            Palettes.declare(JsComputers.MODID, "skin/quince_os_9", new SkinColours(
                    0xFF000000, 0xFFDDDDDD, 0xFF555555, 0xFF3A3A9C, 0xFF000000, 0xFF6A6A6A, 0xFFFFFFFF,
                    0xFF3A3A9C, 0xFFFFFFFF, 0xFFCCCCDD)));

    static final OsSkin QUINCE_PULP = new OsSkin(QuinceChrome.PULP, 0, 0, false, "quince_os_x",
            Palettes.declare(JsComputers.MODID, "skin/quince_pulp", new SkinColours(
                    0xFF2A2A2A, 0xFFECECEC, 0xFF6A6A6A, 0xFF3D7FD8, 0xFF1A1A1A, 0xFF6A6A6A, 0xFFFFFFFF,
                    0xFF3D7FD8, 0xFFFFFFFF, 0xFFDCE8F8)));

    static final OsSkin QUINCE_FLAT = new OsSkin(QuinceChrome.FLAT, 0, 0, false, "quince_os_x",
            Palettes.declare(JsComputers.MODID, "skin/quince_flat", new SkinColours(
                    0xFF2A2A2A, 0xFFF4F4F6, 0xFFB8B8BC, 0xFF2A6FE0, 0xFF1A1A1A, 0xFF7A7E86, 0xFFFFFFFF,
                    0xFF2A6FE0, 0xFFFFFFFF, 0xFFE4ECFA)));

    static final OsSkin QUINCE_OS = new OsSkin(QuinceChrome.QUINCE_OS, 5, 5, false, "quince_os_x",
            Palettes.declare(JsComputers.MODID, "skin/quinceos", new SkinColours(
                    0xFF2A2A2A, 0xFFF4F2F6, 0xFFB8B8BC, 0xFF6A5AE0, 0xFF1A1A1A, 0xFF7A7490, 0xFFFFFFFF,
                    0xFF6A5AE0, 0xFFFFFFFF, 0xFFEAE6F6)));

    // quinceOS 30: quinceOS's shapes, its windows white over the glass, the sidebar lilac.
    static final OsSkin QUINCE_GLASS = new OsSkin(QuinceChrome.GLASS, 5, 5, false, "quince_os_x",
            Palettes.declare(JsComputers.MODID, "skin/quinceos_30", new SkinColours(
                    0xFF1D1D1F, 0xFFFBFBFD, 0xFFD8D4E0, 0xFF6A5AE0, 0xFF1D1D1F, 0xFF8E8E93, 0xFFFFFFFF,
                    0xFF6A5AE0, 0xFFFFFFFF, 0xFFECE8F4)));

    /** CDE in each of its schemes, made once, so choosing one in the Style Manager builds nothing. */
    private static final Map<CdeScheme, OsSkin> MOTIF = motifSkins();

    /* CDE in the scheme it ships with; the Style Manager's choice is another of the same. */
    static final OsSkin CDE = motif(CdeScheme.DEFAULT);

    private OsSkin(final IFormChrome chrome, final int topRadius, final int bottomRadius, final boolean titleShadow,
                   final String desktopPath, final Supplier<SkinColours> colours) {
        this(chrome, topRadius, bottomRadius, titleShadow, desktopPath, colours, 0, null);
    }

    private OsSkin(final IFormChrome chrome, final int topRadius, final int bottomRadius, final boolean titleShadow,
                   final String desktopPath, final Supplier<SkinColours> colours, final int accentOverride,
                   final String ownIcons) {
        this.chrome = chrome;
        this.topRadius = topRadius;
        this.bottomRadius = bottomRadius;
        this.titleShadow = titleShadow;
        this.desktopPath = desktopPath;
        this.colours = colours;
        this.accentOverride = accentOverride;
        this.ownIcons = ownIcons;
    }

    /** The skin for a desktop as it looks on hardware of {@code era}, as its look says. */
    public static OsSkin forDesktop(final ResourceLocation desktopId, final Era era) {
        return DesktopLook.of(desktopId).skinOn(era);
    }

    /** The skin of the desktop under that id, as its look names it. */
    public static OsSkin forDesktop(final ResourceLocation desktopId) {
        return DesktopLook.of(desktopId).skin();
    }

    /**
     * CDE drawn from that scheme. Everything such a skin answers, the frames, the text, the wells and what is
     * picked out in a list, is one of the scheme's colours, so choosing another scheme changes all of it.
     */
    public static OsSkin motif(final CdeScheme scheme) {
        return MOTIF.get(scheme);
    }

    /** A safe default skin (Frames 95) for a field that needs a non-null value before the first render. */
    public static OsSkin fallback() {
        return FRAMES_95;
    }

    /** The skin of GNOME, KDE Plasma or Cinnamon in {@code ink}: the desktop's own windows in a theme's colours. */
    static OsSkin unix(final UnixInk ink) {
        final String icons = switch (ink.desk()) {
            case GNOME -> "gnome";
            case PLASMA -> "kde_plasma";
            case CINNAMON -> "cinnamon";
        };
        return new OsSkin(new UnixChrome(ink, new UnixMenu(ink, icons)), 0, 0, false, icons, ink::skin);
    }

    /**
     * The skin of a desktop a player wrote: its frames drawn by {@code chrome} in the colours it declared, square at
     * every corner, with the icons of today's Unix desktops for the mod's own programs on it.
     */
    static OsSkin player(final IFormChrome chrome, final Supplier<SkinColours> colours) {
        return new OsSkin(chrome, 0, 0, false, "kde_plasma", colours);
    }

    /**
     * Returns this skin with its accent replaced by {@code argb} (a per-computer override chosen in
     * Settings), or this skin unchanged when {@code argb} is {@code 0} (no override) or already the
     * current accent. Every control the skin draws (primary buttons, tab and field accents, the flat
     * list-selection bar) then uses the chosen colour.
     *
     * @param argb the override accent as an opaque ARGB int, or {@code 0} to keep the skin default
     * @return a skin using the override accent, or {@code this}
     */
    public OsSkin withAccent(final int argb) {
        // A Motif skin has no accent of its own to override: its colours are its scheme's, all of them.
        if (argb == 0 || argb == accent() || form() == Form.MOTIF) {
            return this;
        }
        return new OsSkin(chrome, topRadius, bottomRadius, titleShadow, desktopPath, colours, argb, ownIcons);
    }

    /**
     * This skin drawing its program and file pictures from {@code icons}, the set of a desktop that had its own over
     * a face it shares (Solarix's Blueprint over GNOME's), or unchanged for null.
     */
    public OsSkin withIcons(final String icons) {
        if (icons == null || icons.equals(ownIcons)) {
            return this;
        }
        return new OsSkin(chrome, topRadius, bottomRadius, titleShadow, desktopPath, colours, accentOverride, icons);
    }

    /**
     * The dark-theme counterpart of this skin, or {@code this} when the skin has no dark variant. Frames 10, 11 and
     * 12 define one each; the earlier editions have no historical dark mode, and
     * the other flat desktops none here, so they are returned as-is: in Frames 11's they would be Frames to every
     * program that asks, with its drives, its icons and its settings.
     */
    public OsSkin darkVariant() {
        if (!hasDarkTheme()) {
            return this;
        }
        // ChromoOS's dark face is the one the Exa has from the start.
        return form() == Form.METRO ? FRAMES_10_DARK : chromo() ? CHROMO_EXA : twelve() ? FRAMES_12_DARK
                : FRAMES_11_DARK;
    }

    /** Whether the desktop this skin draws has a dark theme beside its light one, whichever of the two this is. */
    public boolean hasDarkTheme() {
        return form() == Form.METRO
                || form() == Form.FLAT && (chromo() || twelve() || FRAMES_11.desktopPath.equals(desktopPath));
    }

    /** Whether it draws Frames 12's desktop, whose windows and panes are in the manner of its Autopilot's. */
    public boolean twelve() {
        return chrome instanceof AutopilotChrome;
    }

    /**
     * This skin as it falls back on a graphics card too weak for its effects: Frames 7 Basic in place of its glass.
     * The flat desktops look the same in their basic mode, their transparency and animations simply off.
     */
    public OsSkin basicVariant() {
        // Server 2008 is of Frames 7's form too, and has no glass to give up.
        return this.chrome == AeroChrome.INSTANCE ? FRAMES_7_BASIC : this;
    }

    /**
     * Whether this skin draws in one of the two flat forms, Frames 10's square one or the rounded one of Frames 11
     * and the modern Linux desktops: what a control asks when it only has to know whether to draw relief.
     */
    public boolean flatForm() {
        return form() == Form.FLAT || form() == Form.METRO;
    }

    /**
     * Whether this skin is one of the two glossy Frames forms, XP's Luna or 7's glass, which fill a bar in green and
     * mark the tab in front with colour rather than a line.
     */
    public boolean glossForm() {
        return form() == Form.LUNA || form() == Form.AERO;
    }

    /** Whether this is one of Quince's faces, whose windows and widgets keep their rounded corners. */
    public boolean quince() {
        return chrome instanceof QuinceChrome;
    }

    /** Whether it draws ChromoOS's desktop, of whatever age. */
    public boolean chromo() {
        return CHROMO_EXA.desktopPath.equals(desktopPath);
    }

    /** Whether this is the dark-theme variant. */
    public boolean isDark() {
        return chrome.dark();
    }

    /** The desktop environment id path this skin represents (frames_95/xp/11, kde_plasma, gnome, cinnamon). */
    public String osPath() {
        return desktopPath;
    }

    /**
     * Whether the desktop this skin draws stands on a Unix family, which sees one tree from {@code /} rather
     * than lettered drives. The desktop says so through its panel style, so a program asks here instead of
     * keeping a list of desktop names that the next desktop is missing from.
     */
    public boolean unixLike() {
        final DesktopEnvironmentDef desktop =
                OsRegistry.getDesktop(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, desktopPath));
        return desktop != null && desktop.panelStyle().unixLike();
    }

    /**
     * Whether this is one of the Frames desktops, the ones standing on neither a Unix family nor Quince: where a
     * screen of the shared programs belongs to Frames' own way of doing a thing, a program asks here.
     */
    public boolean frames() {
        return !unixLike() && !quince();
    }

    /**
     * The program-icon set this skin draws with: its own desktop's, the period set for the two Legacy Unix desktops,
     * which have artwork of their own age, and Frames XP's glossy set for the two Transition ones, whose Oxygen and
     * Tango icons stood closest to that treatment.
     */
    public String iconSet() {
        if (ownIcons != null) {
            return ownIcons;
        }
        return switch (form()) {
            case KDE2, GNOME1 -> desktopPath + ProgramIcons.PERIOD_SUFFIX;
            case OXYGEN, CLEARLOOKS -> TRANSITION_ICONS;
            default -> desktopPath;
        };
    }

    /** Whether this skin is one the Unix desktops wore on Transition hardware, KDE 4's or GNOME 2's. */
    public boolean transitionForm() {
        return form() == Form.OXYGEN || form() == Form.CLEARLOOKS;
    }

    public Form form() {
        return chrome.form();
    }

    @Override
    public int accent() {
        return accentOverride != 0 ? accentOverride : colours.get().accent();
    }

    /** Frames XP's and Frames 7's bars fill green whatever their accent; every other look fills with its accent. */
    @Override
    public int progressFill() {
        return glossForm() ? DesktopShellPalette.get().lunaProgress() : accent();
    }

    /**
     * A progress bar. Frames XP's fills in separate green blocks on a white field, as its own did; every other look
     * fills in one run.
     */
    @Override
    public void progress(final GuiGraphics g, final int x, final int y, final int w, final int h,
                         final double fraction) {
        if (!chrome.blockProgress()) {
            ISkin.super.progress(g, x, y, w, h, fraction);
            return;
        }
        Grounds.fill(g, x, y, x + w, y + h, fieldBg());
        Draw.outline(g, x, y, w, h, edge());
        final int room = w - 2 * PROGRESS_INSET;
        final int blocks = (int) (room * Math.max(0.0, Math.min(1.0, fraction))) / PROGRESS_PITCH;
        for (int i = 0; i < blocks; i++) {
            final int bx = x + PROGRESS_INSET + i * PROGRESS_PITCH;
            g.fill(bx, y + PROGRESS_INSET, bx + PROGRESS_PITCH - 1, y + h - PROGRESS_INSET, progressFill());
        }
    }

    @Override
    public int text() {
        return colours.get().text();
    }

    @Override
    public int dim() {
        return colours.get().dim();
    }

    @Override
    public int buttonText(final boolean primary) {
        return chrome.buttonText(this, primary);
    }

    @Override
    public int windowBg() {
        return colours.get().windowBg();
    }

    public int windowBorder() {
        return colours.get().windowBorder();
    }

    public int titleText() {
        return colours.get().titleText();
    }

    public boolean textShadow() {
        return titleShadow;
    }

    /** The fill of a content panel (grey 95 / cream XP / white 11). */
    @Override
    public int panelBg() {
        return chrome.panelFill(this);
    }

    /** The fill of a text field. */
    @Override
    public int fieldBg() {
        return colours.get().fieldBg();
    }

    /** A 1px border/separator colour for panels and bands, per skin. */
    @Override
    public int edge() {
        return chrome.edge(this);
    }

    /** The hover-row background. */
    @Override
    public int listHover() {
        return colours.get().listHover();
    }

    /** The selected-row background, which is what the text of a selected row is written on. */
    public int listSelect() {
        return colours.get().listSelect();
    }

    // window chrome

    /**
     * The window body background and its outer border, with the skin's per-corner rounding (XP rounds only the
     * top; 11 rounds all four; 95 none). Rounded corner pixels are left unpainted, so they show what is behind.
     */
    @Override
    public void windowFrame(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        chrome.windowFrame(g, this, x, y, w, h);
    }

    /**
     * The same for a window with a title bar {@code titleH} tall over content kept {@code inset} in from its edges,
     * which a glass frame leaves see-through. The title bar is drawn over it afterwards.
     */
    public void windowFrame(final GuiGraphics g, final int x, final int y, final int w, final int h,
                            final int titleH, final int inset) {
        chrome.windowFrame(g, this, x, y, w, h, titleH, inset);
    }

    /**
     * Writes the window's name on its bar in this skin's own hand, {@code w} wide from ({@code x}, {@code y}), and what
     * it is {@code about}; answers whether it did, which a skin that writes names as most do leaves to the window.
     */
    boolean title(final GuiGraphics g, final Font font, final int x, final int y, final int w, final String title,
                  final String about, @Nullable final ResourceLocation icon, final boolean active) {
        return chrome.title(g, font, x, y, w, title, about, icon, iconSet(), active);
    }

    /** The colours GNOME, KDE Plasma or Cinnamon is drawn in from the Standard on, or null on any other skin. */
    @Nullable
    UnixInk unixInk() {
        return chrome instanceof UnixChrome unix ? unix.ink() : null;
    }

    /** Whatever this skin lays behind a title's words before they are written: a glow on glass, else nothing. */
    public void titleGlow(final GuiGraphics g, final int x, final int y, final int textW) {
        chrome.titleGlow(g, x, y, textW);
    }

    /** The title bar fill (solid navy / Luna gradient / flat light), rounding only the top corners. */
    public void titleBar(final GuiGraphics g, final int x, final int y, final int w, final int titleH) {
        titleBar(g, x, y, w, titleH, true);
    }

    /**
     * A window's title bar, lit when the window has focus and greyed when it does not. Every desktop
     * this mod imitates says which window is in front the same way (the active bar keeps its colour
     * and the rest fall back to a flat grey) and without that a stack of open programs gives the
     * player nothing to read.
     */
    public void titleBar(final GuiGraphics g, final int x, final int y, final int w, final int titleH,
                         final boolean active) {
        titleBar(g, x, y, w, titleH, active, 0, 0);
    }

    /**
     * The same, told how much of each end of the bar the window's buttons take. Only Motif asks: it lights the
     * strip the title is written on and leaves the buttons the frame's own grey, so it has to know where the
     * strip starts and stops. Every other form colours the whole bar and draws its buttons over it.
     */
    public void titleBar(final GuiGraphics g, final int x, final int y, final int w, final int titleH,
                         final boolean active, final int left, final int right) {
        chrome.titleBar(g, this, x, y, w, titleH, active, left, right);
    }

    /**
     * Whether this skin centres a window title. Only the GNOME and Motif forms do, which is exactly why they
     * read as different desktops rather than repainted ones.
     */
    public boolean titleCentered() {
        return chrome.titleCentered();
    }

    /**
     * Whether a window's one way out sits at the LEFT end of its bar, as Motif's menu button does, with
     * minimise and maximise alone at the right. Every other form keeps all three at the right.
     */
    public boolean menuAtLeft() {
        return chrome.menuAtLeft();
    }

    /** Where this skin stands a window's buttons on its title bar. */
    public Controls controls() {
        return chrome.controls();
    }

    /** Whether the window in front is outlined in the accent; the Quince faces mark it by its title alone. */
    public boolean focusOutline() {
        return chrome.focusOutline();
    }

    /** The thickness of the window frame in pixels; the GNOME and Motif forms draw a chunky border. */
    public int frameThickness() {
        return chrome.frameThickness();
    }

    /** How tall a window's title bar is ({@link IFormChrome}). */
    public int titleHeight() {
        return chrome.titleHeight();
    }

    /** The same for a window that says what it is {@code about}, written under its name by a skin that does. */
    public int titleHeight(final boolean about) {
        return chrome.titleHeight(about);
    }

    /** Whether the bar's picture and name are the skin's to draw, not the window's. */
    boolean drawsTitle() {
        return chrome.titleCentered() || twelve();
    }

    /** How large the program's icon is on that bar. */
    public int titleIcon() {
        return chrome.titleIcon();
    }

    /** Whether a window's name on its bar opens a menu of what may be done with it. */
    public boolean titleMenu() {
        return chrome.titleMenu();
    }

    /** Whether a window has a mark in its corner to be stretched by. */
    public boolean grip() {
        return chrome.grip();
    }

    /** Whatever is drawn round a window once its program has been. */
    public void windowEdge(final GuiGraphics g, final int x, final int y, final int w, final int h,
                           final boolean active) {
        chrome.windowEdge(g, this, x, y, w, h, active);
    }

    /** How near a window's edges its program may be drawn without covering the frame ({@link IFormChrome}). */
    public int leastInset() {
        return chrome.leastInset(this);
    }

    /** One title-bar control, shaped per skin, with a real pressed state so a click reads. */
    public void windowControl(final GuiGraphics g, final Font font, final int x, final int y, final int bw,
                              final int bh, final Control control, final boolean hovered, final boolean pressed) {
        chrome.control(g, font, this, x, y, bw, bh, control, hovered, pressed);
    }

    // widgets (used by the programs' content)

    /** A group panel/box: sunken bevel (95), soft border (XP), or hairline (11). */
    @Override
    public void panel(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        chrome.panel(g, this, x, y, w, h);
    }

    /**
     * A push button, optionally the primary/default one, with a pressed state. In a window it lights under the pointer
     * whether or not its program said the pointer is there ({@link ButtonPointer}).
     */
    @Override
    public void button(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                       final String label, final boolean hovered, final boolean pressed, final boolean primary) {
        face(g, font, x, y, w, h, label, hovered || ButtonPointer.over(x, y, w, h), pressed, primary);
    }

    /** The same, or one that cannot be pressed now, which never lights and is faded over. */
    @Override
    public void button(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                       final String label, final boolean hovered, final boolean pressed, final boolean primary,
                       final boolean enabled) {
        if (enabled) {
            button(g, font, x, y, w, h, label, hovered, pressed, primary);
            return;
        }
        face(g, font, x, y, w, h, label, false, false, primary);
        Draw.disabled(g, x, y, w, h);
    }

    /**
     * The face of a button nothing answers to now, for whoever writes its own dim words on it: it never lights under
     * the pointer.
     */
    void deadButton(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        chrome.button(g, this, x, y, w, h, false, false, false);
    }

    /* A button as its chrome draws it, and its label. */
    private void face(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                      final String label, final boolean hovered, final boolean pressed, final boolean primary) {
        chrome.button(g, this, x, y, w, h, hovered, pressed, primary);
        // The chrome says what face it painted, and the label is shadowed by that.
        Draw.text(g, font, label, x + (w - font.width(label)) / 2, y + (h - 7) / 2 + (pressed ? 1 : 0),
                chrome.buttonText(this, primary));
    }

    /** A text input field. */
    @Override
    public void field(final GuiGraphics g, final int x, final int y, final int w, final int h,
                      final boolean focused) {
        Grounds.fill(g, x, y, x + w, y + h, fieldBg());
        chrome.field(g, this, x, y, w, h, focused);
    }

    /** A tab in a tab strip. */
    @Override
    public void tab(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                    final String label, final boolean active) {
        chrome.tab(g, this, x, y, w, h, active);
        Draw.text(g, font, label, x + (w - font.width(label)) / 2, y + (h - 7) / 2, chrome.tabText(this, active));
    }

    /** A list/grid row background for the hover and selection states. */
    @Override
    public void listRow(final GuiGraphics g, final int x, final int y, final int w, final int h,
                        final boolean hovered, final boolean selected) {
        if (selected) {
            Grounds.fill(g, x, y, x + w, y + h, listSelect());
            if (chrome.selectionBar()) {
                g.fill(x, y, x + 3, y + h, accent());
            }
        } else if (hovered) {
            Grounds.fill(g, x, y, x + w, y + h, listHover());
        }
    }

    /**
     * Frames 12's menus are panes of Autopilot's and Frames 11's its own, with what is done most to a file at their
     * head; GNOME, Plasma and Cinnamon have each their own from the Standard on; every other system's are the
     * toolkit's in its colours.
     */
    @Override
    @Nullable
    public IMenuLook menus() {
        if (twelve()) {
            return isDark() ? AutopilotMenu.NIGHT : AutopilotMenu.DAY;
        }
        if (chrome instanceof UnixChrome unix) {
            return unix.menu();
        }
        return !(chrome instanceof FlatChrome) ? null : isDark() ? ElevenMenu.NIGHT : ElevenMenu.DAY;
    }

    /** The text colour for a list row, given its selection state. */
    @Override
    public int listRowText(final boolean selected) {
        return selected ? colours.get().listSelectText() : text();
    }

    /** A scrollbar thumb. */
    @Override
    public void scrollThumb(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        chrome.scrollThumb(g, this, x, y, w, h);
    }

    /** A status/footer bar background. */
    @Override
    public void statusBar(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        chrome.statusBar(g, this, x, y, w, h);
    }

    /**
     * A soft drop shadow behind a window, so it lifts off the wallpaper. Drawn just before the window frame at
     * the same depth: the offset fringe stays visible while the opaque body covers the rest.
     */
    public void windowShadow(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final int spread = chrome.shadowSpread();
        final int base = chrome.shadowStrength();
        /*
         * Farther layers are lighter; nearer layers stack on top, so the fringe just outside the window is
         * darkest and it fades out toward the edge.
         */
        for (int i = spread; i >= 1; i--) {
            final int a = Math.min(0xFF, base * (spread - i + 1));
            g.fill(x + i, y + i + 1, x + w + i, y + h + i + 1, a << 24);
        }
    }

    int topRadius() {
        return topRadius;
    }

    int bottomRadius() {
        return bottomRadius;
    }

    private static Map<CdeScheme, OsSkin> motifSkins() {
        final Map<CdeScheme, OsSkin> out = new EnumMap<>(CdeScheme.class);
        for (final CdeScheme scheme : CdeScheme.ALL) {
            out.put(scheme, new OsSkin(new MotifFormChrome(scheme), 0, 0, false, "cde",
                    Palettes.derive(() -> fromCde(scheme.colours()))));
        }
        return out;
    }

    /** The skin's colours out of a CDE scheme, each one of the scheme's own. */
    private static SkinColours fromCde(final CdePalette p) {
        return new SkinColours(p.activeInk(), p.window(), p.shade(), p.active(), p.ink(), p.shade(), p.inset(),
                p.active(), p.activeInk(), p.inset());
    }
}
