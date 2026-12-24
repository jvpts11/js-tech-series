/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Each notebook's own colours, as its model is painted (computers/docs/design/computers.md): the lid and the deck,
 * the keys and their legends, and the black round the glass. Each notebook has a palette of its own, named for it,
 * so a resource pack that repaints one notebook's model can give its window's frame and its underside the same
 * colours.
 */
@PaletteHolder
public final class NotebookColours {

    /* Every notebook's palette, in the catalogue's order. */
    private static final List<Palette<Colours>> LOOKS = List.of(
            Palettes.declare(JsComputers.MODID, "notebook/look/kompakt_portable",
                    new Colours(0xFFC9C1AE, 0xFFBDB5A0, 0xFF6E685C, 0xFFE8E2D2, 0xFF3E3A34)),
            Palettes.declare(JsComputers.MODID, "notebook/look/tokiba_t1100",
                    new Colours(0xFFD6D0C0, 0xFFCEC7B4, 0xFF5E5A52, 0xFFE6E0D0, 0xFF6A665C)),
            Palettes.declare(JsComputers.MODID, "notebook/look/kompakt_lte_286",
                    new Colours(0xFF3A3B3E, 0xFF404145, 0xFF26262A, 0xFFB8B8BC, 0xFF2E2F32)),
            Palettes.declare(JsComputers.MODID, "notebook/look/powerq_book_100",
                    new Colours(0xFF3C3D40, 0xFF46474A, 0xFF2C2C2E, 0xFFC0C0C4, 0xFF34353A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/imb_thinkpack_700c",
                    new Colours(0xFF1E1E20, 0xFF26262A, 0xFF141416, 0xFF8A8A90, 0xFF121214)),
            Palettes.declare(JsComputers.MODID, "notebook/look/powerq_book_5300",
                    new Colours(0xFF3C3D40, 0xFF46474A, 0xFF2C2C2E, 0xFFC0C0C4, 0xFF34353A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/tokiba_libretta_70ct",
                    new Colours(0xFFB4B6BA, 0xFFA6A8AE, 0xFF3A3B3E, 0xFFD8D8DC, 0xFF56585E)),
            Palettes.declare(JsComputers.MODID, "notebook/look/dwell_latitudo_cpi",
                    new Colours(0xFF46484C, 0xFF3A3C40, 0xFF202124, 0xFFA8AAB0, 0xFF2C2E32)),
            Palettes.declare(JsComputers.MODID, "notebook/look/imb_thinkpack_600e",
                    new Colours(0xFF1E1E20, 0xFF26262A, 0xFF141416, 0xFF8A8A90, 0xFF121214)),
            Palettes.declare(JsComputers.MODID, "notebook/look/kompakt_armado_m700",
                    new Colours(0xFF2E3036, 0xFF9A9CA2, 0xFF26272A, 0xFFC8C8CC, 0xFF2A2C30)),
            Palettes.declare(JsComputers.MODID, "notebook/look/qbook_g3",
                    new Colours(0xFFF08A1E, 0xFFE6E4DF, 0xFFF4F2EE, 0xFF6E6C68, 0xFFE6E4DF)),
            Palettes.declare(JsComputers.MODID, "notebook/look/powerq_book_g3_pismo",
                    new Colours(0xFF1C1C1F, 0xFF2A2620, 0xFF2A251E, 0xFFA08A60, 0xFF16161A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/kompakt_evolo_n600c",
                    new Colours(0xFF3A3C42, 0xFF3E4046, 0xFF26272A, 0xFFC8C8CC, 0xFF2A2C30)),
            Palettes.declare(JsComputers.MODID, "notebook/look/dwell_inspirion_8200",
                    new Colours(0xFF9EA2A8, 0xFF8E9298, 0xFF2A2B2E, 0xFFC8CACE, 0xFF3A3C40)),
            Palettes.declare(JsComputers.MODID, "notebook/look/tokiba_satelight_2410",
                    new Colours(0xFFA8ABB0, 0xFF2E3034, 0xFF1C1D20, 0xFFB0B2B8, 0xFF2A2C30)),
            Palettes.declare(JsComputers.MODID, "notebook/look/imb_thinkpack_t40",
                    new Colours(0xFF1E1E20, 0xFF26262A, 0xFF141416, 0xFF8A8A90, 0xFF121214)),
            Palettes.declare(JsComputers.MODID, "notebook/look/dwell_latitudo_d600",
                    new Colours(0xFF5A5D62, 0xFF3A3C40, 0xFF202124, 0xFFA8AAB0, 0xFF2C2E32)),
            Palettes.declare(JsComputers.MODID, "notebook/look/pakard_pavillon_zt3000",
                    new Colours(0xFFB8BBC0, 0xFF2C2E32, 0xFF1A1B1E, 0xFFA8AAB0, 0xFF1E2024)),
            Palettes.declare(JsComputers.MODID, "notebook/look/powerq_book_g4_15",
                    new Colours(0xFFC3C6CA, 0xFFC9CCD0, 0xFFE2E4E6, 0xFF5A5C60, 0xFFC3C6CA)),
            Palettes.declare(JsComputers.MODID, "notebook/look/qbook_g4",
                    new Colours(0xFFF2F2F0, 0xFFEFEFED, 0xFFF7F7F5, 0xFF7A7A78, 0xFFF2F2F0)),
            Palettes.declare(JsComputers.MODID, "notebook/look/imb_thinkpack_t43",
                    new Colours(0xFF1E1E20, 0xFF26262A, 0xFF141416, 0xFF8A8A90, 0xFF121214)),
            Palettes.declare(JsComputers.MODID, "notebook/look/legendo_thinkpack_t60",
                    new Colours(0xFF1E1E20, 0xFF26262A, 0xFF141416, 0xFF8A8A90, 0xFF121214)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_book_pro_15",
                    new Colours(0xFFC3C6CA, 0xFFC9CCD0, 0xFFD8DADC, 0xFF5A5C60, 0xFFC3C6CA)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_book",
                    new Colours(0xFFF2F2F0, 0xFFEFEFED, 0xFFF7F7F5, 0xFF7A7A78, 0xFFF2F2F0)),
            Palettes.declare(JsComputers.MODID, "notebook/look/pakard_pavillon_dv9000",
                    new Colours(0xFF2A2C30, 0xFF2C2E32, 0xFF1A1B1E, 0xFFA8AAB0, 0xFF1E2024)),
            Palettes.declare(JsComputers.MODID, "notebook/look/mf_eeh_pc_701",
                    new Colours(0xFFF2F2F0, 0xFFECECEA, 0xFF2A2A2C, 0xFFC0C0C4, 0xFF202024)),
            Palettes.declare(JsComputers.MODID, "notebook/look/mf_eeh_pc_901",
                    new Colours(0xFFF2F2F0, 0xFFECECEA, 0xFF2A2A2C, 0xFFC0C0C4, 0xFF202024)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_air",
                    new Colours(0xFFC6C8CC, 0xFFCDCFD3, 0xFF1E1E20, 0xFF9A9AA0, 0xFFC6C8CC)),
            Palettes.declare(JsComputers.MODID, "notebook/look/dwell_latitudo_e6400",
                    new Colours(0xFF9EA2A8, 0xFF3A3C40, 0xFF202124, 0xFFA8AAB0, 0xFF2C2E32)),
            Palettes.declare(JsComputers.MODID, "notebook/look/pakard_elitetome_2530p",
                    new Colours(0xFFA9ADB2, 0xFF9DA1A6, 0xFF1E1F22, 0xFFB4B6BA, 0xFF2A2C30)),
            Palettes.declare(JsComputers.MODID, "notebook/look/tokiba_satelight_a300",
                    new Colours(0xFF5A3E36, 0xFF2E3034, 0xFF1C1D20, 0xFFB0B2B8, 0xFF2A2C30)),
            Palettes.declare(JsComputers.MODID, "notebook/look/alienwarp_m17x",
                    new Colours(0xFF2A2C30, 0xFF1E2024, 0xFF141518, 0xFF3FB8F0, 0xFF141518)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_air_13",
                    new Colours(0xFFC6C8CC, 0xFFCDCFD3, 0xFF1E1E20, 0xFF9A9AA0, 0xFFC6C8CC)),
            Palettes.declare(JsComputers.MODID, "notebook/look/mf_zenbuk_ux31",
                    new Colours(0xFFB8BCC2, 0xFFB4B8BE, 0xFF26282C, 0xFFC0C4CA, 0xFF0A0C12)),
            Palettes.declare(JsComputers.MODID, "notebook/look/pakard_pavillon_dm1",
                    new Colours(0xFF7A2230, 0xFF2C2E32, 0xFF1A1B1E, 0xFFA8AAB0, 0xFF1E2024)),
            Palettes.declare(JsComputers.MODID, "notebook/look/mf_eeh_pc_1015px",
                    new Colours(0xFF1E1E20, 0xFF26262A, 0xFF2A2A2C, 0xFFC0C0C4, 0xFF202024)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_book_pro_retina_15",
                    new Colours(0xFFC3C6CA, 0xFFC9CCD0, 0xFF1E1E20, 0xFF9A9AA0, 0xFFC3C6CA)),
            Palettes.declare(JsComputers.MODID, "notebook/look/legendo_yogi_13",
                    new Colours(0xFFE06A1E, 0xFF3A3C40, 0xFF1C1D20, 0xFFB0B2B8, 0xFF121214)),
            Palettes.declare(JsComputers.MODID, "notebook/look/legendo_thinkpack_x1_carbon",
                    new Colours(0xFF1E1E20, 0xFF26262A, 0xFF141416, 0xFF8A8A90, 0xFF121214)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_pro",
                    new Colours(0xFF2A2C30, 0xFF1E1F22, 0xFF14161A, 0xFF7A8290, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_pro_3",
                    new Colours(0xFFB8BCC2, 0xFF1F3A6E, 0xFF14161A, 0xFF7A8290, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/alienwarp_17",
                    new Colours(0xFF2A2C30, 0xFF1E2024, 0xFF141518, 0xFF3FB8F0, 0xFF141518)),
            Palettes.declare(JsComputers.MODID, "notebook/look/dwell_xpz_13",
                    new Colours(0xFFC3C6CA, 0xFF26262A, 0xFF141416, 0xFFC0C0C4, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_book_12",
                    new Colours(0xFFE2C8A6, 0xFFE6CEAE, 0xFF1E1E20, 0xFF9A9AA0, 0xFF0A0A10)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_book",
                    new Colours(0xFFC6C9CE, 0xFFC6C9CE, 0xFFE6E8EA, 0xFF5A5C62, 0xFF0A0A0C)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_3",
                    new Colours(0xFFB8BCC2, 0xFF6E2A6E, 0xFF14161A, 0xFF7A8290, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/pakard_spectro_13",
                    new Colours(0xFF2A2A2E, 0xFF2E2E32, 0xFF18181A, 0xFFC8A06A, 0xFF0A0A0C)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_book_pro_15_2016",
                    new Colours(0xFF7C7F84, 0xFF82858A, 0xFF1E1E20, 0xFF9A9AA0, 0xFFC3C6CA)),
            Palettes.declare(JsComputers.MODID, "notebook/look/mf_realm_g752",
                    new Colours(0xFF2A2D33, 0xFF24272C, 0xFF141518, 0xFFE8343C, 0xFF121316)),
            Palettes.declare(JsComputers.MODID, "notebook/look/tokiba_portage_z930",
                    new Colours(0xFF2C3448, 0xFF3A3E46, 0xFF1E2026, 0xFFB0B6C2, 0xFF1A1C22)),
            Palettes.declare(JsComputers.MODID, "notebook/look/doodle_chromobook_pixel",
                    new Colours(0xFF8C9096, 0xFF8C9096, 0xFF1E1F22, 0xFFC8CCD2, 0xFF8C9096)),
            Palettes.declare(JsComputers.MODID, "notebook/look/pakard_chromobook_11",
                    new Colours(0xFFF4F5F6, 0xFFF1F2F3, 0xFFFAFAFB, 0xFF5F6368, 0xFFE9EAEC)),
            Palettes.declare(JsComputers.MODID, "notebook/look/tokiba_chromobook_2",
                    new Colours(0xFFC3C6CA, 0xFFC9CCD0, 0xFF26282C, 0xFFC8CCD2, 0xFF2A2C30)),
            Palettes.declare(JsComputers.MODID, "notebook/look/tokiba_portage_x30",
                    new Colours(0xFF2C3448, 0xFF3A3E46, 0xFF1E2026, 0xFFB0B6C2, 0xFF1A1C22)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_pro_x",
                    new Colours(0xFF2A2C30, 0xFF1E1F22, 0xFF14161A, 0xFF7A8290, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_laptop_3",
                    new Colours(0xFFC3C6CC, 0xFFA3A8B0, 0xFFC2C6CC, 0xFF3A3C42, 0xFF0A0A0C)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_air_q1",
                    new Colours(0xFFD2BFA4, 0xFFD8C6AC, 0xFF1E1E20, 0xFF9A9AA0, 0xFFC6C8CC)),
            Palettes.declare(JsComputers.MODID, "notebook/look/dwell_xpz_13_9310",
                    new Colours(0xFFC3C6CA, 0xFF26262A, 0xFF141416, 0xFFC0C0C4, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/formwork_notebook_13",
                    new Colours(0xFFB9BCC1, 0xFFBDC0C5, 0xFF202226, 0xFFB4B8BE, 0xFF1C1E22)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_pro_8",
                    new Colours(0xFFB8BCC2, 0xFF1F3A6E, 0xFF14161A, 0xFF7A8290, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_book_pro_14",
                    new Colours(0xFF7C7F84, 0xFF82858A, 0xFF1E1E20, 0xFF9A9AA0, 0xFF0A0A10)),
            Palettes.declare(JsComputers.MODID, "notebook/look/legio_7",
                    new Colours(0xFF2E3036, 0xFF2A2C31, 0xFF16171A, 0xFF3FA8F0, 0xFF121316)),
            Palettes.declare(JsComputers.MODID, "notebook/look/alienwarp_m18",
                    new Colours(0xFF2A2C30, 0xFF1E2024, 0xFF141518, 0xFF3FB8F0, 0xFF141518)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_book_pro_16",
                    new Colours(0xFF1E1F22, 0xFF232428, 0xFF1E1E20, 0xFF9A9AA0, 0xFF0A0A10)),
            Palettes.declare(JsComputers.MODID, "notebook/look/formwork_notebook_16",
                    new Colours(0xFFB9BCC1, 0xFFBDC0C5, 0xFF202226, 0xFFB4B8BE, 0xFF1C1E22)),
            Palettes.declare(JsComputers.MODID, "notebook/look/mf_zenbuk_14_oled",
                    new Colours(0xFF2A3550, 0xFF2E3A56, 0xFF1A2236, 0xFFB8C0D8, 0xFF0A0C12)),
            Palettes.declare(JsComputers.MODID, "notebook/look/pakard_spectro_x360_14",
                    new Colours(0xFF1E2A3A, 0xFF223042, 0xFF18181A, 0xFFC8A06A, 0xFF0A0A0C)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_pro_11",
                    new Colours(0xFFB8BCC2, 0xFF2E5E3A, 0xFF14161A, 0xFF7A8290, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_laptop_7",
                    new Colours(0xFFC3C6CC, 0xFFB9BDC4, 0xFF2A2C30, 0xFFB0B4BA, 0xFF0A0A0C)),
            Palettes.declare(JsComputers.MODID, "notebook/look/dwell_xpz_13_arm",
                    new Colours(0xFFC3C6CA, 0xFFC3C6CA, 0xFF1A1A1C, 0xFFC0C0C4, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/mf_zenbuk_s_16",
                    new Colours(0xFF8A8C90, 0xFF8E9094, 0xFF1A2236, 0xFFB8C0D8, 0xFF0A0C12)),
            Palettes.declare(JsComputers.MODID, "notebook/look/pakard_omnitome_ultra_14",
                    new Colours(0xFFB8BCC2, 0xFFB0B4BA, 0xFF26282C, 0xFFC0C4CA, 0xFF0A0A0C)),
            Palettes.declare(JsComputers.MODID, "notebook/look/legendo_thinkpack_x1_carbon_aura",
                    new Colours(0xFF1E1E20, 0xFF26262A, 0xFF141416, 0xFF8A8A90, 0xFF121214)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_air_13_q4",
                    new Colours(0xFF9DB4CC, 0xFFA3B9D0, 0xFF1E1E20, 0xFF9A9AA0, 0xFF0A0A10)),
            Palettes.declare(JsComputers.MODID, "notebook/look/mf_realm_flow_z13",
                    new Colours(0xFF2A2D33, 0xFF1A1C20, 0xFF141518, 0xFFE8343C, 0xFF121316)),
            Palettes.declare(JsComputers.MODID, "notebook/look/mf_realm_strix_scar_18",
                    new Colours(0xFF2A2D33, 0xFF24272C, 0xFF141518, 0xFFE8343C, 0xFF121316)),
            Palettes.declare(JsComputers.MODID, "notebook/look/formwork_notebook_13_ai",
                    new Colours(0xFFB9BCC1, 0xFFBDC0C5, 0xFF202226, 0xFFB4B8BE, 0xFFE0662A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_book_pro_14_q5",
                    new Colours(0xFFC3C6CA, 0xFFC9CCD0, 0xFF1E1E20, 0xFF9A9AA0, 0xFF0A0A10)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_book_pro_16_q5_max",
                    new Colours(0xFF1E1F22, 0xFF232428, 0xFF1E1E20, 0xFF9A9AA0, 0xFF0A0A10)),
            Palettes.declare(JsComputers.MODID, "notebook/look/dwell_xpz_14",
                    new Colours(0xFF3A3D44, 0xFF3A3D44, 0xFF141416, 0xFFC0C0C4, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/doodle_pixelbook",
                    new Colours(0xFFD4D7DB, 0xFFE9EBEE, 0xFFC9CCD1, 0xFF4A4C52, 0xFF8C9096)),
            Palettes.declare(JsComputers.MODID, "notebook/look/dwell_chromobook_3100",
                    new Colours(0xFF3A3D44, 0xFF33363C, 0xFF1B1C20, 0xFFB8BCC4, 0xFF1E2025)),
            Palettes.declare(JsComputers.MODID, "notebook/look/legendo_flex_5_chromobook",
                    new Colours(0xFF4A4D55, 0xFF42454C, 0xFF1C1D21, 0xFFC0C4CC, 0xFF101114)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_book_pro_14_q6",
                    new Colours(0xFFC3C6CA, 0xFFC9CCD0, 0xFF1E1E20, 0xFF9A9AA0, 0xFF0A0A10)),
            Palettes.declare(JsComputers.MODID, "notebook/look/legendo_thinkpack_x1_nova",
                    new Colours(0xFF1E1E20, 0xFF26262A, 0xFF141416, 0xFF8A8A90, 0xFF121214)),
            Palettes.declare(JsComputers.MODID, "notebook/look/formwork_notebook_13_medusa",
                    new Colours(0xFFB9BCC1, 0xFFBDC0C5, 0xFF202226, 0xFFB4B8BE, 0xFF3A6AD0)),
            Palettes.declare(JsComputers.MODID, "notebook/look/mf_realm_strix_scar_18_rtx_60",
                    new Colours(0xFF2A2D33, 0xFF24272C, 0xFF141518, 0xFFE8343C, 0xFF121316)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_pro_12",
                    new Colours(0xFFB8BCC2, 0xFF3A3D44, 0xFF14161A, 0xFF7A8290, 0xFF08080A)),
            Palettes.declare(JsComputers.MODID, "notebook/look/alienwarp_m18_exa",
                    new Colours(0xFF8A8F96, 0xFF2A2C30, 0xFF141518, 0xFF3FB8F0, 0xFF141518)),
            Palettes.declare(JsComputers.MODID, "notebook/look/russet_air_q10",
                    new Colours(0xFFC6C8CC, 0xFFCDCFD3, 0xFF1E1E20, 0xFF9A9AA0, 0xFF0A0A10)),
            Palettes.declare(JsComputers.MODID, "notebook/look/midsoft_surfaze_laptop_8",
                    new Colours(0xFF8A8F96, 0xFFA3A8B0, 0xFFC2C6CC, 0xFF3A3C42, 0xFF0A0A0C)),
            Palettes.declare(JsComputers.MODID, "notebook/look/formwork_notebook_13_exa",
                    new Colours(0xFF8A8F96, 0xFF8E939A, 0xFF202226, 0xFFB4B8BE, 0xFF3FD6F0)),
            Palettes.declare(JsComputers.MODID, "notebook/look/legio_9",
                    new Colours(0xFF8A8F96, 0xFF2A2C31, 0xFF16171A, 0xFF3FA8F0, 0xFF121316)),
            Palettes.declare(JsComputers.MODID, "notebook/look/doodle_pixelbook_exa",
                    new Colours(0xFFE8ECF0, 0xFFDDE2E8, 0xFFF6F8FA, 0xFF4A5562, 0xFF8C9096)),
            Palettes.declare(JsComputers.MODID, "notebook/look/pakard_chromobook_exa_14",
                    new Colours(0xFF8A8F96, 0xFF8E939A, 0xFF1C2026, 0xFF5EEAF4, 0xFF0A0A10)));
    /* Where each notebook's palette is, by the notebook's id, the last part of the palette's path. */
    private static final Map<String, Palette<Colours>> BY_ID = LOOKS.stream().collect(Collectors.toUnmodifiableMap(
            palette -> palette.path().substring(palette.path().lastIndexOf('/') + 1), palette -> palette));

    private NotebookColours() {
    }

    /** {@code model}'s colours, as a resource pack may have repainted them. */
    public static Colours of(final NotebookModel model) {
        return of(model.id());
    }

    /**
     * The colours of the notebook {@code id}, as a resource pack may have repainted them.
     *
     * @throws IllegalArgumentException when {@code id} names no notebook of the catalogue
     */
    public static Colours of(final String id) {
        final Palette<Colours> palette = BY_ID.get(id);
        if (palette == null) {
            throw new IllegalArgumentException("no colours for the notebook " + id);
        }
        return palette.get();
    }

    /** Whether {@code id} names a notebook with colours of its own. */
    public static boolean has(final String id) {
        return BY_ID.containsKey(id);
    }

    /** How many notebooks have colours. */
    public static int count() {
        return BY_ID.size();
    }

    /**
     * A notebook's colours.
     *
     * @param lid    the lid round its glass, and its underside
     * @param deck   the deck the keys sit in
     * @param key    a key's face
     * @param legend the letters on the keys and the maker's word under the glass
     * @param bezel  the panel's black round the glass
     */
    public record Colours(int lid, int deck, int key, int legend, int bezel) {
    }
}
