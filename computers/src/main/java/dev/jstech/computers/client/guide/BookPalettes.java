/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.guide;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.guide.GuidePalettes;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/**
 * The colours of the books of the systems and the languages, each in the manner of the manuals of its systems' time:
 * white pages and Midsoft blue for the Frames Resource Kit, graphite and terminal green for the Linux Desk Reference,
 * kraft card and graph paper for Linux by Hand, red cloth and cream pages for the Daemon Handbook, purple for Learning
 * IQL, black on white with a blue for the Book of Sigma, black and gold for The Tech Larper Manual, and olive and orange
 * for the Programmer's Survival Guide. The band is
 * each book's second colour, which every other block of its thumb index is printed in; listings keep the colours the
 * game's editors give code.
 */
@PaletteHolder
public final class BookPalettes {

    public static final Palette<GuidePalettes.Binder> FRAMES_RESOURCE_KIT = Palettes.declare(JsComputers.MODID,
            "guide/frames_resource_kit", new GuidePalettes.Binder(
                    0xFF1F4E9A, 0xFF2C63B8, 0xFFFBFBF7, 0xFFE9E9E2, 0xFF1C1F26, 0xFF69707C, 0xFF1F4E9A, 0xFF1F4E9A,
                    0xFFB9C2D0, 0xFFDFE6F2, 0xFFF3E6C8, 0xFF3A3D44, 0xFFFBFBF7, 0xFF1C1F26, 0xFF1F4E9A, 0xFF1C1F26,
                    0xFF8A4F12, 0xFF1F4E9A, 0xFF1C1F26, 0xFF3B78D1, 0xFFDFE6F2, 0xFF16376C, 0xFF1C1F26,
                    0xFFF0F3F5, 0xFFDFE6F2, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF69707C, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFC49A3A));

    public static final Palette<GuidePalettes.Binder> LINUX_DESK_REFERENCE = Palettes.declare(JsComputers.MODID,
            "guide/linux_desk_reference", new GuidePalettes.Binder(
                    0xFF2B2F36, 0xFF3D434D, 0xFFF4F4EF, 0xFFE3E3DB, 0xFF1F2328, 0xFF6B7075, 0xFF2E7D4F, 0xFF2E7D4F,
                    0xFFB8BCB4, 0xFFE0E6DC, 0xFFF3E6C8, 0xFF3A3D44, 0xFFF4F4EF, 0xFF1F2328, 0xFF2E7D4F, 0xFF1F2328,
                    0xFF8A4F12, 0xFF2E7D4F, 0xFF1F2328, 0xFF3F9A66, 0xFFE0E6DC, 0xFF1E2126, 0xFF1F2328,
                    0xFFECEEE9, 0xFFE0E6DC, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF6B7075, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFC49A3A));

    /**
     * A lab notebook's: what can go wrong is written on a yellow sticky note, and the buttons are a lighter kraft, so
     * their marks still read on them while they are pressed.
     */
    public static final Palette<GuidePalettes.Binder> LINUX_BY_HAND = Palettes.declare(JsComputers.MODID,
            "guide/linux_by_hand", new GuidePalettes.Binder(
                    0xFF9C7448, 0xFFC69C6A, 0xFFF7F4EA, 0xFFEBE6D6, 0xFF232836, 0xFF6C6A62, 0xFF1D3A73, 0xFF1D3A73,
                    0xFFB9B3A2, 0xFFE6E1D0, 0xFFFFF6B8, 0xFF3A3D44, 0xFFF7F4EA, 0xFF232836, 0xFF1D3A73, 0xFF232836,
                    0xFF8A4F12, 0xFF1D3A73, 0xFF232836, 0xFF3A5A9A, 0xFFE4EBF2, 0xFF6D5132, 0xFF232836,
                    0xFFF0ECE0, 0xFFE6E1D0, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF6C6A62, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFC49A3A));

    /** A hardback's: what can go wrong stands on a deeper cream than the pages, so it shows on them. */
    public static final Palette<GuidePalettes.Binder> DAEMON_HANDBOOK = Palettes.declare(JsComputers.MODID,
            "guide/daemon_handbook", new GuidePalettes.Binder(
                    0xFF7A1818, 0xFF952424, 0xFFF1E9D2, 0xFFE2D7B9, 0xFF2A2220, 0xFF75695A, 0xFF8E1D1D, 0xFF8E1D1D,
                    0xFFC4B593, 0xFFE6DBBD, 0xFFEAD6AA, 0xFF3A3D44, 0xFFF1E9D2, 0xFF2A2220, 0xFF8E1D1D, 0xFF2A2220,
                    0xFF8A4F12, 0xFF8E1D1D, 0xFF2A2220, 0xFFB23A2A, 0xFFE6DBBD, 0xFF551111, 0xFF2A2220,
                    0xFFEDE3CA, 0xFFE6DBBD, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF75695A, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFC49A3A));

    public static final Palette<GuidePalettes.Binder> LEARNING_IQL = Palettes.declare(JsComputers.MODID,
            "guide/learning_iql", new GuidePalettes.Binder(
                    0xFF3F2466, 0xFF55337F, 0xFFFCFBFD, 0xFFEBE7F0, 0xFF21202A, 0xFF6D6878, 0xFF4B2A7A, 0xFF4B2A7A,
                    0xFFC3B8D4, 0xFFE9E2F3, 0xFFF3E6C8, 0xFF3A3D44, 0xFFFCFBFD, 0xFF21202A, 0xFF4B2A7A, 0xFF21202A,
                    0xFF8A4F12, 0xFF4B2A7A, 0xFF21202A, 0xFF7046A8, 0xFFE9E2F3, 0xFF2C1947, 0xFF21202A,
                    0xFFF3EFF9, 0xFFDDD2EC, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF6D6878, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFC49A3A));

    public static final Palette<GuidePalettes.Binder> BOOK_OF_SIGMA = Palettes.declare(JsComputers.MODID,
            "guide/book_of_sigma", new GuidePalettes.Binder(
                    0xFFE9E7E0, 0xFFD9D6CC, 0xFFFDFDFB, 0xFFECECE6, 0xFF141518, 0xFF666A70, 0xFF1D4FA3, 0xFF1D4FA3,
                    0xFFC3C6CC, 0xFFE8EDF6, 0xFFF3E6C8, 0xFF3A3D44, 0xFFFDFDFB, 0xFF141518, 0xFF1D4FA3, 0xFF141518,
                    0xFF8A4F12, 0xFF1D4FA3, 0xFF141518, 0xFF3A6FC4, 0xFFE8EDF6, 0xFFA3A29C, 0xFF141518,
                    0xFFF3F5F9, 0xFFDDE3EE, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF666A70, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFC49A3A));

    /**
     * An airport paperback's: black and gold outside, the pages a warm white, its headings in the gold of the coin and
     * what can go wrong on a pale gold, its links and notes in the green of a chart going up.
     */
    public static final Palette<GuidePalettes.Binder> TECH_LARPER_MANUAL = Palettes.declare(JsComputers.MODID,
            "guide/tech_larper_manual", new GuidePalettes.Binder(
                    0xFF121216, 0xFF2A2A33, 0xFFFBF8F1, 0xFFECE6D6, 0xFF1C1C21, 0xFF6E6A63, 0xFF8A5E0E, 0xFF1F6E4A,
                    0xFFC9C1AE, 0xFFEFEADC, 0xFFFFF1C4, 0xFF3A3D44, 0xFFF5C451, 0xFF121216, 0xFFD8A23A, 0xFF121216,
                    0xFF8A4F12, 0xFF1F8A52, 0xFF121216, 0xFF39D67A, 0xFFE4EBF2, 0xFF0A0A0D, 0xFFF5C451,
                    0xFFF4F0E6, 0xFFE6DFCC, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF6E6A63, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFC49A3A));

    /**
     * A field guide's: an olive drab cover, cream pages, its headings in a deep olive, its chapter tabs and links in the
     * safety orange of its band, what can go wrong on a pale orange.
     */
    public static final Palette<GuidePalettes.Binder> PROGRAMMERS_SURVIVAL_GUIDE = Palettes.declare(JsComputers.MODID,
            "guide/programmers_survival_guide", new GuidePalettes.Binder(
                    0xFF4F5B33, 0xFF5E6B3D, 0xFFF5F1E3, 0xFFE6E0CB, 0xFF22241C, 0xFF6A6A58, 0xFF3D4A22, 0xFFB0520F,
                    0xFFC6BF9F, 0xFFEDE7D2, 0xFFFBE3C6, 0xFF3A3D44, 0xFFF5F1E3, 0xFF22241C, 0xFFE2731F, 0xFF22241C,
                    0xFF8A3A12, 0xFF4F7A2A, 0xFF22241C, 0xFFC9621A, 0xFFE4EBF2, 0xFF2F3720, 0xFFE2731F,
                    0xFFF4F0E6, 0xFFE6DFCC, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF6A6A58, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFE2731F));

    /**
     * The OpenBSD book's: a yellow cover with a black spine, a paper of the palest yellow, its headings and links in a
     * deep ochre that reads on it, its thumb index in the cover's yellow, and what can go wrong on a pale yellow.
     */
    public static final Palette<GuidePalettes.Binder> SECURE_BY_DEFAULT = Palettes.declare(JsComputers.MODID,
            "guide/secure_by_default", new GuidePalettes.Binder(
                    0xFFF2C21B, 0xFFE0AE12, 0xFFFBFAF3, 0xFFEBE7D6, 0xFF1E1D1A, 0xFF6B665A, 0xFF6E4C00, 0xFF7A5400,
                    0xFFD3C9A4, 0xFFF6E8B0, 0xFFFFF1C4, 0xFF3A3D44, 0xFFFBFAF3, 0xFF1E1D1A, 0xFFD9A800, 0xFF1E1D1A,
                    0xFF8A3A12, 0xFF7A5400, 0xFF1E1D1A, 0xFFB88C00, 0xFFE4EBF2, 0xFF1B1A17, 0xFF1B1A17,
                    0xFFF4F0E6, 0xFFE6DFCC, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF6B665A, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFD9A800));

    /**
     * The Wi-Fi booklet's: a teal cover, white pages, its headings and links in the cover's teal and a deeper one, its
     * thumb index in teal with white numbers, and the lighter teal of its waves for the band and the ribbon.
     */
    public static final Palette<GuidePalettes.Binder> WIRELESS_HANDBOOK = Palettes.declare(JsComputers.MODID,
            "guide/wireless_handbook", new GuidePalettes.Binder(
                    0xFF0E6F7A, 0xFF17808C, 0xFFFCFDFD, 0xFFE6EEEF, 0xFF1A2326, 0xFF62737A, 0xFF0E6F7A, 0xFF0B5F69,
                    0xFFB5D0D4, 0xFFD8EEF0, 0xFFDDF3F5, 0xFF3A3D44, 0xFFFCFDFD, 0xFF1A2326, 0xFF0E6F7A, 0xFFFFFFFF,
                    0xFF8A3A12, 0xFF0B5F69, 0xFF1A2326, 0xFF2AA3B0, 0xFFE4EBF2, 0xFF08484F, 0xFF08484F,
                    0xFFF1F6F7, 0xFFDCE8EA, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF62737A, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFF2AA3B0));

    /**
     * The BorderLink binder's: a red vinyl cover, white pages on silver rings, its headings and links in the maker's
     * red, and white plastic tabs with their numbers in red.
     */
    public static final Palette<GuidePalettes.Binder> BORDERLINK_GUIDE = Palettes.declare(JsComputers.MODID,
            "guide/borderlink_guide", new GuidePalettes.Binder(
                    0xFFA8161C, 0xFFBD252B, 0xFFFEFEFE, 0xFFECECEC, 0xFF1C1C1C, 0xFF6D6767, 0xFFA8161C, 0xFF8E1218,
                    0xFFD6C6C6, 0xFFF5DDDD, 0xFFFBE8E8, 0xFFC8C8C8, 0xFFFEFEFE, 0xFF1C1C1C, 0xFFF4F1F1, 0xFFA8161C,
                    0xFF8A3A12, 0xFF8E1218, 0xFF1C1C1C, 0xFFC8343A, 0xFFE4EBF2, 0xFF6E0D11, 0xFF6E0D11,
                    0xFFF7F4F4, 0xFFEDE3E3, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF6D6767, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFC8343A));

    /**
     * Embarrassingly Parallel's, the supercomputer centres' paperback: a navy board, white pages, its headings and
     * links in a deep blue, and thumb tabs in the navy and a teal by turns.
     */
    public static final Palette<GuidePalettes.Binder> EMBARRASSINGLY_PARALLEL = Palettes.declare(JsComputers.MODID,
            "guide/embarrassingly_parallel", new GuidePalettes.Binder(
                    0xFF10233F, 0xFF22406A, 0xFFFBFCFD, 0xFFE7EBF1, 0xFF1A1F28, 0xFF646D7A, 0xFF1C3A64, 0xFF1C3A64,
                    0xFFBCC6D4, 0xFFDEE6F1, 0xFFE9F1FA, 0xFFC8C8C8, 0xFFFBFCFD, 0xFF1A1F28, 0xFF10233F, 0xFFFFFFFF,
                    0xFF8A3A12, 0xFF1C3A64, 0xFF1A1F28, 0xFF1F8A99, 0xFFE4EBF2, 0xFF08142A, 0xFF08142A,
                    0xFFF1F4F8, 0xFFDFE6EF, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF646D7A, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFF39C6D6));

    /**
     * Teach Your Graphics Card to Hallucinate's, the AI's glossy paperback: a night-violet board, white pages, its
     * headings and links in violet, and thumb tabs in the violet and a magenta by turns.
     */
    public static final Palette<GuidePalettes.Binder> TEACH_YOUR_GRAPHICS_CARD = Palettes.declare(JsComputers.MODID,
            "guide/teach_your_graphics_card", new GuidePalettes.Binder(
                    0xFF170C24, 0xFF3A2160, 0xFFFCFBFE, 0xFFECE8F2, 0xFF1E1A26, 0xFF6B6478, 0xFF6A2FA0, 0xFF6A2FA0,
                    0xFFC6BAD8, 0xFFECE3F6, 0xFFF3EEF9, 0xFFC8C8C8, 0xFFFCFBFE, 0xFF1E1A26, 0xFF6A2FA0, 0xFFFFFFFF,
                    0xFF8A3A12, 0xFF6A2FA0, 0xFF1E1A26, 0xFFE0369A, 0xFFEEE8F4, 0xFF0B0612, 0xFF0B0612,
                    0xFFF5F2F9, 0xFFE6DEF0, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF6B6478, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFE0369A));

    /**
     * Paying More for Less's, Quince's owner's handbook: a pale grey board, white pages, its headings in a soft grey,
     * and thumb tabs in a light grey and the quince's yellow by turns.
     */
    public static final Palette<GuidePalettes.Binder> PAYING_MORE_FOR_LESS = Palettes.declare(JsComputers.MODID,
            "guide/paying_more_for_less", new GuidePalettes.Binder(
                    0xFFEFEFEC, 0xFFD9D9D5, 0xFFFFFFFF, 0xFFEFEFEC, 0xFF1C1C1E, 0xFF8A8A8E, 0xFF5A5A60, 0xFF5A5A60,
                    0xFFD6D6D2, 0xFFF2F2F0, 0xFFF7F7F5, 0xFFC8C8C8, 0xFFFFFFFF, 0xFF1C1C1E, 0xFFC9C9C5, 0xFF1C1C1E,
                    0xFF8A3A12, 0xFF5A5A60, 0xFF1C1C1E, 0xFFE7C64A, 0xFFF0F0EE, 0xFFD6D6D2, 0xFFB4B4B8,
                    0xFFF7F7F5, 0xFFECECEA, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF8A8A8E, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFE7C64A));

    /**
     * Doomscrolling for Beginners', the telephones' handbook: a telephone's black body, cool white pages, blue
     * headings, and thumb tabs in that blue and the glasses' cyan by turns.
     */
    public static final Palette<GuidePalettes.Binder> DOOMSCROLLING_FOR_BEGINNERS = Palettes.declare(
            JsComputers.MODID, "guide/doomscrolling_for_beginners", new GuidePalettes.Binder(
                    0xFF1B1E27, 0xFF3A3F4E, 0xFFFBFCFE, 0xFFE9EDF4, 0xFF171B25, 0xFF626B7E, 0xFF1F55C8, 0xFF1F55C8,
                    0xFFC3CBDB, 0xFFE4EBF8, 0xFFEEF3FC, 0xFFC8C8C8, 0xFFFBFCFE, 0xFF171B25, 0xFF1F55C8, 0xFFFFFFFF,
                    0xFF8A3A12, 0xFF1F55C8, 0xFF171B25, 0xFF16A0B8, 0xFFEDF1F8, 0xFF0A0B0F, 0xFF0A0B0F,
                    0xFFF3F6FB, 0xFFE2E8F3, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF626B7E, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFF16A0B8));

    /**
     * Spooky Action at a Premium's, the quantum computer's coffee-table book: its glass case's night on the board,
     * white pages, its headings and links in the module's violet, and thumb tabs in the violet and the chandelier's
     * gold by turns.
     */
    public static final Palette<GuidePalettes.Binder> SPOOKY_ACTION_AT_A_PREMIUM = Palettes.declare(
            JsComputers.MODID, "guide/spooky_action_at_a_premium", new GuidePalettes.Binder(
                    0xFF0C0E16, 0xFF2A2E40, 0xFFFCFBFE, 0xFFEBE9F3, 0xFF1A1B26, 0xFF66687C, 0xFF5530B4, 0xFF5530B4,
                    0xFFC4C2DA, 0xFFE8E3F7, 0xFFF1EEFA, 0xFFC8C8C8, 0xFFFCFBFE, 0xFF1A1B26, 0xFF5530B4, 0xFFFFFFFF,
                    0xFF8A3A12, 0xFF5530B4, 0xFF1A1B26, 0xFFB07A18, 0xFFEDEBF6, 0xFF05060A, 0xFF05060A,
                    0xFFF4F3FA, 0xFFE4E1F1, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF66687C, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFB07A18));

    /**
     * It Works on My Machine's, the book of virtual machines and containers: the deep sea's navy on the board, white
     * pages, its headings and links in the harbour's blue, and thumb tabs in that blue and a container's rust by
     * turns.
     */
    public static final Palette<GuidePalettes.Binder> IT_WORKS_ON_MY_MACHINE = Palettes.declare(
            JsComputers.MODID, "guide/it_works_on_my_machine", new GuidePalettes.Binder(
                    0xFF0A2F4A, 0xFF1D5C88, 0xFFFBFDFE, 0xFFE5EDF3, 0xFF15202A, 0xFF5F7080, 0xFF1A6596, 0xFF1A6596,
                    0xFFBCCDDA, 0xFFDFECF5, 0xFFECF4F9, 0xFFC8C8C8, 0xFFFBFDFE, 0xFF15202A, 0xFF1A6596, 0xFFFFFFFF,
                    0xFF8A3A12, 0xFF1A6596, 0xFF15202A, 0xFFB5560F, 0xFFE6EEF4, 0xFF06202F, 0xFF06202F,
                    0xFFF2F7FA, 0xFFDFE9F1, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF5F7080, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFB5560F));

    /**
     * Ship It on Friday's, the book of sites: Blazar's purple on the board, white pages, its headings and links in a
     * lighter purple, and thumb tabs in that purple and the red of the button by turns.
     */
    public static final Palette<GuidePalettes.Binder> SHIP_IT_ON_FRIDAY = Palettes.declare(
            JsComputers.MODID, "guide/ship_it_on_friday", new GuidePalettes.Binder(
                    0xFF2B1460, 0xFF4A2696, 0xFFFDFCFF, 0xFFECE7F7, 0xFF1D1730, 0xFF6D6585, 0xFF5A2FB8, 0xFF5A2FB8,
                    0xFFCBC0E4, 0xFFEBE3FA, 0xFFF3EEFC, 0xFFC8C8C8, 0xFFFDFCFF, 0xFF1D1730, 0xFF5A2FB8, 0xFFFFFFFF,
                    0xFF8A3A12, 0xFF5A2FB8, 0xFF1D1730, 0xFFC92A24, 0xFFEEE9F8, 0xFF180A38, 0xFF180A38,
                    0xFFF6F3FC, 0xFFE6DFF5, 0xFF1F3F8A, 0xFF0F6E66, 0xFF9A3B16, 0xFF7A2D8A, 0xFF6D6585, 0xFFCFE8CF,
                    0xFFE8B0B0, 0xFFC92A24));

    private BookPalettes() {
    }
}
