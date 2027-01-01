/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import static dev.jstech.computers.registry.ComputingContent.CONTENT;
import static dev.jstech.computers.registry.ComputingContent.shelf;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.WorkbenchBlockEntity;
import dev.jstech.computers.chain.ChainBenches;
import dev.jstech.computers.plant.ChillerBlockEntity;
import dev.jstech.computers.plant.CoolingTowerBlockEntity;
import dev.jstech.computers.plant.DryCoolerBlockEntity;
import dev.jstech.computers.printer.LargeScalePrinterBlockEntity;
import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.Device;
import dev.jstech.core.content.Device.IMenuFactory;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.jstechseries.SharedUses;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.upgrade.SharedUpgrades;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.MachineBlockEntity;
import dev.jstech.core.machine.MachineMenu;
import dev.jstech.core.machine.ProcessingKind;
import dev.jstech.core.machine.ProcessingMachineBlockEntity.Layout;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.multiblock.BlockMatch;
import dev.jstech.core.multiblock.MultiblockPattern;
import dev.jstech.core.multiblock.MultiblockPatterns;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.core.multiblock.PortProducts;
import dev.jstech.core.multiblock.Projectables;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

/**
 * The chain's machines (computers/docs/design/survival.md), each declared once here: its shape as its approved mock
 * draws it, the seconds a step and the watts the design gives it, its slots and tanks for the
 * recipes it works, and what that makes: its pattern, its formed model, its own terminal and that terminal's block
 * entity, and its kind of recipe. The Electronics Assembly Line of an era works the recipes of its era's bench and the
 * older eras', as the bench does, drawing the bench's watts.
 */
public final class ChainMachines {

    /** The family every Lithography Station belongs to, whatever its era. */
    public static final String LITHOGRAPHY = "lithography";
    /** The family every Electronics Assembly Line belongs to, whatever its era. */
    public static final String ASSEMBLY = "assembly";

    private static final Map<String, Declared> DECLARED = new LinkedHashMap<>();
    /* What a tank holds, of a liquid or a gas, in millibuckets, and a gas tank's pressure over the open air's. */
    private static final int TANK = 4_000;
    private static final long PRESSURE = 10;
    private static final String TEXTURES = "block/chain/machine/";
    /* The game's ticks a second, over which a draw in watts is spent as joules a tick. */
    private static final int TICKS = 20;
    /* The upgrade slots of a machine of recipes: of the Vintage; of the Legacy and the Transition; from the Standard. */
    private static final int VINTAGE_UPGRADES = 2;
    private static final int LEGACY_UPGRADES = 3;
    private static final int STANDARD_UPGRADES = 4;

    static {
        // Its machines of recipes take the series' shared upgrades in their upgrade slots.
        SharedUpgrades.all().forEach(upgrade -> SharedUses.declare(JsComputers.MODID, upgrade::get));
        // A machine's shape is called what the machine is, in the projector and the builder as in its windows.
        Projectables.addNames(ChainMachines::nameOfShape);
        // The Crusher's four outputs: the crushed ore and up to three byproducts, as zinc ore gives indium, germanium
        // and sulfur; the work starts only when all of it fits.
        machine("crusher").named("Crusher").step(8, 2_000).slots(1, 4, 0, 0, 0, 0)
                .shape("aba,cac,ada", "aa#,aea,aaa", "aaa,afa,aaa")
                .legend("a=machine_casing,b=item_outlet,c=crusher_drive,d=power_entry,e=crusher_roll,f=item_inlet")
                .declareRecipes();
        machine("grinder").named("Grinder").step(4, 1_000).slots(1, 1, 0, 0, 0, 0)
                .shape("ab,cd", "#b,ef")
                .legend("a=item_outlet,b=grinder_drum,c=power_entry,d=machine_casing,e=grinder_drive,f=item_inlet")
                .openOnce('f').declareRecipes();
        machine("induction_furnace").named("Induction Furnace").step(8, 4_000).slots(3, 1, 0, 1, 0, 0)
                .shape("aba,cda,eaa", "aa#,ada,afa", "aaa,gaa,aaa")
                .legend("a=refractory_casing,b=item_outlet,c=liquid_outlet,d=induction_furnace_coil,e=power_entry,"
                        + "f=induction_furnace_capacitor_bank,g=item_inlet")
                .openOnce('g').declareRecipes();
        machine("electrolytic_cell").named("Electrolytic Cell").step(10, 3_000).slots(4, 2, 1, 0, 0, 2)
                .shape("abd,fbe", "fb#,fbg")
                .legend("a=item_outlet,b=electrolytic_cell_cell_stack,d=power_entry,e=liquid_inlet,f=gas_outlet,"
                        + "g=item_inlet")
                // The anode's gas leaves by the outlet of its kind, on the service end: oxygen from water, under
                // chlorine from brine; the energy comes in at the head's end instead.
                .products('f', "jscore:oxygen", "jscore:hydrogen", "jscore:chlorine")
                .openOnce('g').declareRecipes();
        machine("rolling_mill").named("Rolling Mill").step(4, 1_500).slots(1, 1, 0, 0, 0, 0)
                .shape("aba,cde", "#fg,aea")
                .legend("a=machine_casing,b=rolling_mill_roller_table,c=power_entry,d=item_outlet,"
                        + "e=rolling_mill_mill_housing,f=rolling_mill_work_roll,g=item_inlet")
                .openOnce('g').declareRecipes();
        machine("wire_drawer").named("Wire Drawer").step(4, 1_000).slots(1, 1, 0, 0, 0, 0)
                .shape("a#b", "ccd")
                .legend("a=item_outlet,b=power_entry,c=wire_drawer_capstan,d=item_inlet")
                .openOnce('d').declareRecipes();
        machine("coke_oven").named("Coke Oven").step(30, 0).slots(1, 1, 0, 1, 0, 0)
                .shape("aba,aca,daa", "#ea,acc,aaa", "aaa,afa,aga")
                .legend("a=refractory_casing,b=item_outlet,c=coke_oven_oven_chamber,d=liquid_outlet,"
                        + "e=coke_oven_oven_door,f=item_inlet,g=coke_oven_standpipe")
                .declareRecipes();
        // Two liquids out at once: titanium's chloride and the iron's, which its ore gives together.
        machine("chemical_reactor").named("Chemical Reactor").step(10, 2_000).slots(3, 2, 2, 2, 2, 1)
                .shape("dabc,ccce", "dcb#,ccff", "cghi,ccjj")
                .legend("a=item_outlet,b=chemical_reactor_vessel,c=lined_casing,d=liquid_outlet,e=power_entry,"
                        + "f=liquid_inlet,g=gas_outlet,h=chemical_reactor_agitator,i=item_inlet,j=gas_inlet")
                .roles('d').roles('f').roles('j')
                .declareRecipes();
        machine("air_separation_unit").named("Air Separation Unit").step(10, 3_000).slots(0, 0, 0, 0, 0, 5)
                .shape("abc,ccc,dcc,dcc,ccc", "cc#,cee,fcg,fgg,fcg", "ccc,ccc,fcc,fcg,ccg")
                .legend("a=power_entry,b=air_separation_unit_compressor,c=vacuum_casing,"
                        + "d=air_separation_unit_vaporizer,e=air_separation_unit_adsorber,f=gas_outlet,"
                        + "g=air_separation_unit_column")
                .products('f', "jscore:krypton", "jscore:helium", "jscore:argon", "jscore:nitrogen", "jscore:oxygen")
                .works(AirSeparationBlockEntity::new).declareRecipes();
        machine("siemens_reactor").named("Siemens Reactor").step(60, 5_000).slots(1, 1, 0, 0, 2, 0)
                .shape("ab,cd", "e#,fb", "eb,fg")
                .legend("a=siemens_reactor_base_plate,b=refractory_casing,c=item_outlet,d=power_entry,"
                        + "e=siemens_reactor_bell,f=gas_inlet,g=item_inlet")
                .products('f', "jscore:hydrogen_chloride", "jscore:hydrogen")
                .openOnce('g').declareRecipes();
        machine("crystal_puller").named("Crystal Puller").step(120, 6_000).slots(4, 1, 0, 0, 1, 0)
                .shape("ab,cd", "c#,eb", "fb,bg")
                .legend("a=item_outlet,b=refractory_casing,c=crystal_puller_hot_zone,d=power_entry,e=gas_inlet,"
                        + "f=crystal_puller_pull_chamber,g=item_inlet")
                .openOnce('g').declareRecipes();
        machine("wafer_saw").named("Wafer Saw").step(20, 2_000).slots(1, 1, 0, 0, 0, 0)
                .shape("ab,cd", "b#,ef")
                .legend("a=wafer_saw_wire_web,b=machine_casing,c=item_outlet,d=power_entry,e=wafer_saw_wire_spool,"
                        + "f=item_inlet")
                .openOnce('f').declareRecipes();
        machine("plasma_etcher").named("Plasma Etcher").step(10, 3_000).slots(1, 1, 1, 0, 2, 0)
                .shape("ab,cd", "e#,fd")
                .legend("a=item_inlet,b=power_entry,c=item_outlet,d=gas_inlet,e=plasma_etcher_etch_chamber,"
                        + "f=liquid_inlet")
                .products('d', "jscore:chlorine", "jscore:argon")
                .works(WaferMachineBlockEntity::new).declareRecipes();
        machine("ion_implanter").named("Ion Implanter").step(10, 4_000).slots(2, 1, 0, 0, 0, 0)
                .shape("abb,cbd", "ef#,bbb")
                .legend("a=item_inlet,b=vacuum_casing,c=item_outlet,d=power_entry,e=ion_implanter_end_station,"
                        + "f=ion_implanter_analyzer_magnet")
                .works(WaferMachineBlockEntity::new).declareRecipes();
        // Four inlets: the Standard's wafer takes its copper, its tungsten and its gate's hafnium at once; and its
        // process gas, the breath of oxygen a qubit's junctions are evaporated in.
        machine("deposition_chamber").named("Deposition Chamber").step(10, 3_000).slots(4, 1, 0, 0, 1, 0)
                .shape("ab,cd", "e#,ge")
                .legend("a=item_inlet,b=vacuum_casing,c=item_outlet,d=power_entry,"
                        + "e=deposition_chamber_sputter_chamber,g=gas_inlet")
                // One built before it took a gas has a third sputter chamber there: it stands, for what needs no gas.
                .older('g', "deposition_chamber_sputter_chamber")
                .works(WaferMachineBlockEntity::new).declareRecipes();
        // Seven outputs, the bins its dies are sorted into: the plain chips, then classes A to F.
        machine("packaging_line").named("Packaging Line").step(20, 2_000).slots(4, 7, 0, 0, 0, 0)
                .shape("abc,bdb", "ef#,bbb")
                .legend("a=item_outlet,b=machine_casing,c=item_inlet,d=power_entry,e=packaging_line_mould_press,"
                        + "f=packaging_line_wire_bonder")
                .works(PackagingLineBlockEntity::new).declareRecipes();
        machine("laminator").named("Laminator").step(10, 1_500).slots(3, 1, 0, 0, 0, 0)
                .shape("abc,dee", "eb#,efe")
                .legend("a=item_outlet,b=laminator_hot_platen,c=item_inlet,d=power_entry,e=machine_casing,"
                        + "f=laminator_press_crown")
                .declareRecipes();
        // Its second inlet holds the phototool the job lends it while the laminate is etched through it.
        machine("board_etcher").named("Board Etcher").step(10, 1_500).slots(2, 1, 1, 0, 0, 0)
                .shape("abc,def", "gg#,fff")
                .legend("a=item_outlet,b=board_etcher_etchant_sump,c=item_inlet,d=power_entry,e=liquid_inlet,"
                        + "f=lined_casing,g=board_etcher_spray_tunnel")
                .declareRecipes();
        machine("ceramic_kiln").named("Ceramic Kiln").step(20, 3_000).slots(3, 1, 0, 0, 0, 0)
                .shape("ab,cd", "e#,ef")
                .legend("a=ceramic_kiln_kiln_car,b=item_inlet,c=item_outlet,d=power_entry,e=ceramic_kiln_kiln_chamber,"
                        + "f=refractory_casing")
                .declareRecipes();
        machine("coil_winder").named("Coil Winder").step(4, 500).slots(3, 1, 0, 0, 0, 0)
                .shape("abc", "de#")
                .legend("a=item_outlet,b=power_entry,c=item_inlet,d=coil_winder_supply_spool,"
                        + "e=coil_winder_winding_head")
                .declareRecipes();
        machine("optical_polisher").named("Optical Polisher").step(10, 1_000).slots(2, 1, 0, 0, 0, 0)
                .shape("ab,cd", "e#,fe")
                .legend("a=optical_polisher_polishing_lap,b=item_inlet,c=item_outlet,d=power_entry,e=machine_casing,"
                        + "f=optical_polisher_draw_tower")
                .declareRecipes();
        machine("display_line").named("Display Line").step(30, 3_000).slots(4, 1, 2, 0, 0, 0)
                .shape("abc,bdb", "ef#,ggb", "bhb,bbb")
                .legend("a=item_outlet,b=vacuum_casing,c=item_inlet,d=power_entry,e=display_line_fill_chamber,"
                        + "f=display_line_test_stand,g=liquid_inlet,h=display_line_gantry")
                .products('g', "jscore:liquid_crystal", "jscore:mercury")
                .declareRecipes();
        // The plastic bodies of sockets, slots and connectors, fan frames, bezels and cable jackets, each moulded in
        // the mould its job lends it, which a computer on its peripheral port cuts from a Mould Blank.
        machine("injection_moulder").named("Injection Moulder").step(10, 2_000).slots(2, 1, 0, 0, 0, 0)
                .shape("abc,bdb", "ef#,bbg")
                .legend("a=item_inlet,b=machine_casing,c=item_outlet,d=power_entry,e=injection_moulder_injection_unit,"
                        + "f=injection_moulder_clamp,g=peripheral_port")
                .works(MoulderBlockEntity::new).declareRecipes();
        machine("lithography_vintage").named("Vintage Lithography Station").era(HardwareEra.VINTAGE)
                .step(20, 2_000).slots(2, 1, 1, 0, 0, 0)
                .shape("abc,dae", "af#,aga", "aha,aaa")
                .legend("a=clean_room_casing,b=lithography_wafer_stage,c=item_inlet,d=power_entry,e=item_outlet,"
                        + "f=lithography_glass_optics,g=liquid_inlet,h=lithography_mercury_lamp")
                .works(WaferMachineBlockEntity::new).declareRecipes();
        machine("lithography_legacy").named("Legacy Lithography Station").era(HardwareEra.LEGACY)
                .step(20, 3_000).slots(2, 1, 1, 0, 1, 0).linked()
                .shape("abc,dae", "fg#,hij", "aaa,aaa")
                .legend("a=clean_room_casing,b=lithography_wafer_stage,c=item_inlet,d=power_entry,e=item_outlet,"
                        + "f=lithography_krf_laser,g=lithography_glass_optics,h=gas_inlet,i=liquid_inlet,"
                        + "j=peripheral_port")
                .works(WaferMachineBlockEntity::new).declareRecipes();
        // The Transition's and the Standard's stations are built of the same blocks, so they are one, of both eras.
        machine("lithography_arf").named("ArF Lithography Station").era(HardwareEra.TRANSITION)
                .serves(HardwareEra.TRANSITION, 4_000).serves(HardwareEra.STANDARD, 6_000)
                .step(20, 6_000).slots(2, 1, 2, 0, 1, 0).linked()
                .shape("abc,def", "gh#,iej", "aaa,aaa")
                .legend("a=clean_room_casing,b=lithography_wafer_stage,c=item_inlet,d=power_entry,e=liquid_inlet,"
                        + "f=item_outlet,g=lithography_arf_laser,h=lithography_fluoride_optics,i=gas_inlet,"
                        + "j=peripheral_port")
                .products('e', "jscore:ultrapure_water", "jscore:photoresist")
                .works(WaferMachineBlockEntity::new).declareRecipes();
        machine("lithography_advanced").named("Advanced Lithography Station").era(HardwareEra.ADVANCED)
                .step(20, 10_000).slots(3, 1, 1, 0, 0, 0).linked()
                .shape("abc,dae", "fg#,ahi", "aaa,aaa")
                .legend("a=clean_room_casing,b=lithography_wafer_stage,c=item_inlet,d=power_entry,e=item_outlet,"
                        + "f=lithography_euv_source,g=lithography_mirror_optics,h=liquid_inlet,i=peripheral_port")
                .works(WaferMachineBlockEntity::new).declareRecipes();
        // The Exa's extreme ultraviolet, its optics of a high numerical aperture: finer lines from the same source.
        machine("lithography_exa").named("Exa Lithography Station").era(HardwareEra.EXA)
                .step(20, 15_000).slots(3, 1, 1, 0, 0, 0).linked()
                .shape("abc,dae", "fg#,ahi", "aaa,aaa")
                .legend("a=clean_room_casing,b=lithography_wafer_stage,c=item_inlet,d=power_entry,e=item_outlet,"
                        + "f=lithography_euv_source,g=lithography_high_na_optics,h=liquid_inlet,i=peripheral_port")
                .works(WaferMachineBlockEntity::new).declareRecipes();
        for (final Era era : List.of(HardwareEra.VINTAGE, HardwareEra.LEGACY, HardwareEra.TRANSITION,
                HardwareEra.STANDARD, HardwareEra.ADVANCED)) {
            final String solder = era.isAtMost(HardwareEra.LEGACY) ? "assembly_wave_solder"
                    : "assembly_" + era.path() + "_reflow_oven";
            machine("assembly_" + era.path()).named(englishEra(era) + " Electronics Assembly Line").era(era)
                    .step(0, WorkbenchBlockEntity.watts(era)).slots(WorkbenchBlockEntity.TRAYS, 1, 0, 0, 0, 0)
                    .shape("abc,ded", "fg#,ddd")
                    .legend("a=item_outlet,b=assembly_feeder_bank,c=item_inlet,d=machine_casing,e=power_entry,f="
                            + solder + ",g=assembly_" + era.path() + "_placement_head")
                    .declareRecipes();
        }
        // The Exa's line ends in a robot's cell, whose arm lifts what is made into its tray.
        machine("assembly_exa").named("Exa Electronics Assembly Line").era(HardwareEra.EXA)
                .step(0, WorkbenchBlockEntity.watts(HardwareEra.EXA))
                .slots(WorkbenchBlockEntity.TRAYS, 1, 0, 0, 0, 0)
                .shape("abc,ded", "fg#,hdd")
                .legend("a=item_outlet,b=assembly_feeder_bank,c=item_inlet,d=machine_casing,e=power_entry,"
                        + "f=assembly_exa_reflow_oven,g=assembly_exa_placement_head,h=assembly_robot_cell")
                .declareRecipes();
        // The Exa's two machines of their own (computers/docs/design/survival.md): dies bonded copper to copper, and
        // fibre drawn down a tower from a preform melted at its top, helium purging the furnace.
        machine("hybrid_bonder").named("Hybrid Bonder").first(HardwareEra.EXA).step(20, 4_000).slots(6, 1, 0, 0, 0, 0)
                .shape("abc,dee", "fe#,ehe")
                .legend("a=item_outlet,b=hybrid_bonder_bond_head,c=item_inlet,d=power_entry,e=clean_room_casing,"
                        + "f=hybrid_bonder_plasma_chamber,h=hybrid_bonder_anneal_oven")
                .declareRecipes();
        machine("fibre_draw_tower").named("Fibre Draw Tower").first(HardwareEra.EXA).step(20, 5_000)
                .slots(2, 1, 0, 0, 1, 0)
                .shape("a#,bc", "de,ff", "fg,ff", "fg,ff", "fh,ff", "fi,jf")
                // Its draw furnace first of its own blocks, the one its terminal is made of.
                .legend("a=item_inlet,b=power_entry,c=item_outlet,i=fibre_draw_tower_draw_furnace,"
                        + "d=fibre_draw_tower_winder,e=fibre_draw_tower_capstan,f=machine_casing,"
                        + "g=fibre_draw_tower_coater,h=fibre_draw_tower_diameter_gauge,j=gas_inlet")
                .declareRecipes();
        // The two that turn parts into working computers, one of each for every era, doing work of their own.
        machine("prebuilder").named("Prebuilder").step(10, 1_000).slots(PrebuilderBlockEntity.INPUTS, 1, 0, 0, 0, 0)
                .shape("abc,dee", "#ff,eeg", "eee,eee")
                .legend("a=item_outlet,b=prebuilder_case_lift,c=item_inlet,d=power_entry,e=machine_casing,"
                        + "f=prebuilder_robot_arm,g=prebuilder_parts_tray")
                .openOnce('a', 'c', 'd').works(PrebuilderBlockEntity::small).declare();
        machine("preinstaller").named("Preinstaller").step(10, 1_000)
                .slots(PreinstallerBlockEntity.INPUTS, 1, 0, 0, 0, 0)
                .shape("ab,cd", "#e,fg")
                .legend("a=item_outlet,b=preinstaller_cradle,c=power_entry,d=item_inlet,e=preinstaller_console,"
                        + "f=preinstaller_disk_dock,g=preinstaller_board_fixture")
                .openOnce('a', 'c', 'd').works(PreinstallerBlockEntity::small).declare();
        // The same two for the computers of several blocks, seven wide, five tall and six deep, the machine worked on
        // in the open space of their middle: two heavy arms and a scanner's bar; two towers and the head that plugs in.
        machine("large_prebuilder").named("Large Prebuilder").step(20, 3_000)
                .slots(PrebuilderBlockEntity.INPUTS, 1, 0, 0, 0, 0)
                .shape("aaaaaaa,aabbbaa,aabbbaa,aacccaa,aacccaa,aacccaa",
                        "#e...ea,d.....d,d.....d,d.....d,.......,pa...oi",
                        "a.....a,d.....d,d.....d,d.....d,.......,aa...aa",
                        "a.....a,.......,.......,.......,.......,aaaaaaa",
                        "fffffff,a.....a,a.....a,aagggaa,a.....a,aaaaaaa")
                .legend("a=machine_casing,b=chassis_dock,c=assembly_rail,d=kitting_table,e=heavy_robot_arm,"
                        + "f=gantry_beam,g=scanner_bar,i=item_inlet,o=item_outlet,p=power_entry")
                .madeOf("chassis_dock")
                .works(PrebuilderBlockEntity::large).declare();
        machine("large_preinstaller").named("Large Preinstaller").step(14, 3_000)
                .slots(PreinstallerBlockEntity.INPUTS, 1, 0, 0, 0, 0)
                .shape("aaaaaaa,aabbbaa,aabbbaa,aabbbaa,aaaaaaa,aaaaaaa",
                        "#....ll,a.....a,a.....a,o.....a,i.....a,pa...aa",
                        "t....mm,a.....a,a.....a,a.....a,a.....a,aa...aa",
                        "t....mm,a.....a,a..h..a,a.....a,a.....a,aaaaaaa",
                        "aaaaaaa,a.....a,aaahaaa,a.....a,a.....a,aaaaaaa")
                .legend("a=machine_casing,b=chassis_dock,l=disc_lift,m=media_library,t=console_tower,h=plug_head,"
                        + "i=item_inlet,o=item_outlet,p=power_entry")
                .madeOf("console_tower")
                .works(PreinstallerBlockEntity::large).declare();
        // The Legacy's book factory and the only printer of books, with a Queue tab of its own; its draw is an estimate.
        machine("large_scale_printer").named("Large Scale Printer").step(2, 2_000)
                .slots(LargeScalePrinterBlockEntity.INPUTS, LargeScalePrinterBlockEntity.OUTPUTS, 0, 0, 0, 0)
                .shape("abbc,bbbd,ebbb", "fgg#,bbbb,bbbh", "bbib,bbbb,bbbb")
                .legend("a=item_outlet,b=machine_casing,c=large_scale_printer_paper_feeder,d=item_inlet,"
                        + "e=power_entry,f=large_scale_printer_perfect_binder,g=large_scale_printer_print_unit,"
                        + "h=peripheral_port,i=large_scale_printer_inking_unit")
                .works(LargeScalePrinterBlockEntity::new).declare();
        // The datacenter's cooling plant (computers/docs/design/temperature.md): the tower takes the Chiller's hot
        // water on its left with its make-up water, and gives cold water back on its right; the Chiller cools the
        // racks' water on its water box's end and heats the tower's on its front and back.
        machine("cooling_tower").named("Cooling Tower").era(HardwareEra.STANDARD)
                .step(1, CoolingTowerBlockEntity.FAN_WATTS)
                .slots(0, 0, 2, 1, 0, 0)
                .shape("aaa,aba,aaa", "ccc,cdc,ccc", "a#f,gda,ahf", "aaa,aea,aaa")
                .legend("a=machine_casing,b=cooling_tower_basin,c=cooling_tower_louvre,d=cooling_tower_fill,"
                        + "e=cooling_tower_fan,f=liquid_inlet,g=liquid_outlet,h=power_entry")
                .products('f', "jsc:hot_water", "minecraft:water").products('g', "jsc:cold_water")
                .openOnce('f').works(CoolingTowerBlockEntity::new).declare();
        machine("chiller").named("Chiller").era(HardwareEra.STANDARD).step(1, ChillerBlockEntity.COMPRESSOR_WATTS)
                .slots(0, 0, 2, 2, 0, 0)
                .shape("hbg,acf", "#df,aag")
                .legend("a=machine_casing,b=chiller_evaporator,c=chiller_condenser,d=chiller_compressor,"
                        + "f=liquid_inlet,g=liquid_outlet,h=power_entry")
                .products('f', "jsc:hot_water", "jsc:cold_water|minecraft:water")
                .products('g', "jsc:cold_water", "jsc:hot_water")
                .openOnce('f', 'g', 'h').works(ChillerBlockEntity::new).declare();
        // The plant's air-cooled heat rejection: the Hot Water in at its header end, the Cold Water out beside it, its
        // fans on top, its control box at the other end; how much it cools follows the outside air.
        machine("dry_cooler").named("Dry Cooler").era(HardwareEra.STANDARD).step(1, DryCoolerBlockEntity.FAN_WATTS)
                .slots(0, 0, 1, 1, 0, 0)
                .shape("pco,cci", "#fh,ffh")
                .legend("c=dry_cooler_coil,f=dry_cooler_fan,h=dry_cooler_header,i=liquid_inlet,o=liquid_outlet,"
                        + "p=power_entry")
                .products('i', "jsc:hot_water").products('o', "jsc:cold_water")
                .works(DryCoolerBlockEntity::new).declare();
    }

    private ChainMachines() {
    }

    /** Declares the machines, from the mod's constructor. */
    public static void declare() {
        // Loading the class declares them.
    }

    /**
     * The upgrade slots of a machine of recipes of {@code era}: 2 of the Vintage, 3 of the Legacy and the Transition, 4
     * from the Standard on. A machine that serves every era, {@code null}, is built of Vintage parts and has the
     * Vintage's; more of it is what makes it faster.
     */
    public static int upgradeSlots(final @Nullable Era era) {
        final int index = era == null ? 0 : HardwareEra.seriesIndex(era);
        if (index < HardwareEra.seriesIndex(HardwareEra.LEGACY)) {
            return VINTAGE_UPGRADES;
        }
        return index < HardwareEra.seriesIndex(HardwareEra.STANDARD) ? LEGACY_UPGRADES : STANDARD_UPGRADES;
    }

    /** Every machine of the chain, in the order the design lists them. */
    public static Collection<ChainMachine> all() {
        return DECLARED.values().stream().map(Declared::machine).toList();
    }

    /** The machine of {@code id}, if it is one. */
    public static Optional<ChainMachine> byId(final String id) {
        return Optional.ofNullable(DECLARED.get(id)).map(Declared::machine);
    }

    /* The name of the machine whose shape is {@code patternId}, or none for any other shape. */
    private static Optional<Text> nameOfShape(final ResourceLocation patternId) {
        final String prefix = "chain/";
        if (!JsComputers.MODID.equals(patternId.getNamespace()) || !patternId.getPath().startsWith(prefix)) {
            return Optional.empty();
        }
        return byId(patternId.getPath().substring(prefix.length())).map(machine -> machine.nameKey().text());
    }

    /**
     * What a machine counts as for the advancements: {@link #LITHOGRAPHY} for a Lithography Station and
     * {@link #ASSEMBLY} for an Electronics Assembly Line of any era, its own id for every other.
     */
    public static String familyOf(final ChainMachine machine) {
        if (machine.id().startsWith(LITHOGRAPHY + "_")) {
            return LITHOGRAPHY;
        }
        return machine.id().startsWith(ASSEMBLY + "_") ? ASSEMBLY : machine.id();
    }

    /** The block entity type of {@code machine}'s terminal. */
    public static BlockEntityType<ChainMachineBlockEntity> typeOf(final ChainMachine machine) {
        return DECLARED.get(machine.id()).type().get();
    }

    /** The block of {@code machine}'s own terminal. */
    public static BlockEntry<ChainMachineTerminalBlock> terminalOf(final ChainMachine machine) {
        return DECLARED.get(machine.id()).terminal();
    }

    /** The formed model of {@code machine}, which its terminal's item is drawn as too. */
    public static ResourceLocation modelOf(final ChainMachine machine) {
        return DECLARED.get(machine.id()).model();
    }

    /** The kinds of recipe {@code machine} works, the first first, each with the era it is a station's for. */
    public static List<Worked> workedBy(final ChainMachine machine) {
        return DECLARED.get(machine.id()).worked();
    }

    /**
     * The products {@code machine}'s repeated ports are bound to, a port each, as its tags name them (the Air
     * Separation Unit's N2, O2, AR and KR): a bound port takes in or gives out its own alone.
     */
    public static PortProducts products(final ChainMachine machine) {
        return DECLARED.get(machine.id()).products();
    }

    /**
     * The letters of {@code machine}'s shape whose ports are bound by role, A then B as the shape is read, each to the
     * tank of its own (the Chemical Reactor's): see {@link RolePorts}.
     */
    public static Set<Character> roles(final ChainMachine machine) {
        return DECLARED.get(machine.id()).roles();
    }

    /**
     * The letters of {@code machine}'s shape whose ports met a pipe on any side out of it until its model came to show
     * which face each is on: a machine built before then meets one on those sides still, so no line of it stops.
     */
    public static Set<Character> openOnce(final ChainMachine machine) {
        return DECLARED.get(machine.id()).openOnce();
    }

    /** Every machine's terminal block entity type, for the renderers and the capabilities. */
    public static List<DeferredHolder<BlockEntityType<?>, BlockEntityType<ChainMachineBlockEntity>>> types() {
        return DECLARED.values().stream().map(Declared::type).toList();
    }

    /**
     * The block of {@code machine}'s own that its terminal is made of, with the Machine Terminal: the one its line in
     * the table names, or the first of its blocks no other machine is built of, as a Plasma Etcher's etch chamber.
     *
     * @throws IllegalStateException for a machine built only of blocks other machines have too, naming none
     */
    public static String keyBlock(final ChainMachine machine) {
        final String named = DECLARED.get(machine.id()).madeOf();
        if (!named.isEmpty()) {
            return named;
        }
        for (final String block : machine.legend().values()) {
            final long builtOf = DECLARED.values().stream()
                    .filter(other -> other.machine().legend().containsValue(block)).count();
            if (builtOf == 1) {
                return block;
            }
        }
        throw new IllegalStateException(machine.id() + " has no block of its own to make its terminal of");
    }

    private static Builder machine(final String id) {
        return new Builder(id);
    }

    /* The English name of an era as a machine's name carries it: "Vintage". */
    private static String englishEra(final Era era) {
        final String path = era.path();
        return Character.toUpperCase(path.charAt(0)) + path.substring(1);
    }

    /**
     * A kind of recipe a machine works, and the era whose recipes those are when the machine is a Lithography Station,
     * which asks for the computer of the era before; none for every other machine. A station of two eras draws each
     * era's own on its recipes.
     *
     * @param kind        the kind
     * @param era         the era of a station's kind; none for another machine's
     * @param joulesATick what a tick of its recipes spends when they say nothing, in joules; 0 for the machine's own
     */
    public record Worked(ProcessingKind kind, @Nullable Era era, int joulesATick) {
    }

    /* Makes the block entity of a machine's terminal. */
    @FunctionalInterface
    private interface IEntityMaker {

        ChainMachineBlockEntity make(ChainMachine machine, BlockPos pos, BlockState state);
    }

    /*
     * A machine as declared: its record, its terminal, its terminal's type, its formed model, the kinds of recipe it
     * works, the products its repeated ports are bound to, the letters of its ports bound by role and of those once
     * open on every side (see ChainMachines.products, roles and openOnce), and the block its terminal is made of,
     * empty to work it out.
     */
    private record Declared(ChainMachine machine, BlockEntry<ChainMachineTerminalBlock> terminal,
                            DeferredHolder<BlockEntityType<?>, BlockEntityType<ChainMachineBlockEntity>> type,
                            ResourceLocation model, List<Worked> worked, PortProducts products, Set<Character> roles,
                            Set<Character> openOnce, String madeOf) {
    }

    /* Declares one machine, a step at a time as its line in the table reads. */
    private static final class Builder {

        private final String id;
        private String english = "";
        private Era era;
        /* The era a machine that serves every one is first built in, whose parts it is of: its shelf, its upgrades. */
        private Era first = HardwareEra.VINTAGE;
        private int seconds;
        private int watts;
        private Layout layout = Layout.items(0, 0);
        private List<List<String>> layers = List.of();
        private Map<Character, String> legend = Map.of();
        private final Map<Era, Integer> serves = new LinkedHashMap<>();
        private boolean linked;
        private IEntityMaker entity = ChainMachineBlockEntity::new;
        private PortProducts products = PortProducts.NONE;
        private final Set<Character> roles = new LinkedHashSet<>();
        private final Set<Character> openOnce = new LinkedHashSet<>();
        /* The block its terminal is made of, where that is not the first no other machine has. */
        private String madeOf = "";
        /* What an earlier version built at a letter's place, which one standing since then still has. */
        private final Map<Character, String> older = new LinkedHashMap<>();

        Builder(final String id) {
            this.id = id;
        }

        /*
         * Its ports of {@code letter} bound, in the order the shape is read (layers from the bottom, rows from the front,
         * each row from its first character), one each to the product {@code ids} name: a liquid's or a material's id,
         * or a few joined by '|' for a port that gives whichever of them its recipe makes.
         */
        Builder products(final char letter, final String... ids) {
            final List<Set<ResourceLocation>> ports = new ArrayList<>();
            for (final String each : ids) {
                ports.add(Arrays.stream(each.split("\\|")).map(ResourceLocation::parse).collect(Collectors.toSet()));
            }
            this.products = this.products.withPorts(letter, ports);
            return this;
        }

        /*
         * Its ports of {@code letter} bound by role, in the order the shape is read: the first fills or gives its first
         * tank of the port's state, the second its second ({@link RolePorts}).
         */
        Builder roles(final char letter) {
            this.roles.add(letter);
            return this;
        }

        /*
         * Its ports of {@code letters} met a pipe on any side before its model showed the face of each, and go on doing
         * so on a machine built then ({@link ChainMachines#openOnce}).
         */
        Builder openOnce(final char... letters) {
            for (final char letter : letters) {
                this.openOnce.add(letter);
            }
            return this;
        }

        /*
         * At {@code letter}'s place the machine also stands with {@code block}, as an earlier version built it: a shape
         * that asked for another block from one version to the next took every machine already standing apart.
         */
        Builder older(final char letter, final String block) {
            this.older.put(letter, block);
            return this;
        }

        /* Its terminal is the Machine Terminal over {@code block}, one no other machine's terminal is made of. */
        Builder madeOf(final String block) {
            this.madeOf = block;
            return this;
        }

        /* A machine that does work of its own rather than recipes: its terminal's block entity. */
        Builder works(final IEntityMaker maker) {
            this.entity = maker;
            return this;
        }

        Builder named(final String name) {
            this.english = name;
            return this;
        }

        Builder era(final Era of) {
            this.era = of;
            this.first = of;
            return this;
        }

        /* A machine of no one era's recipes, but built only from {@code of} on. */
        Builder first(final Era of) {
            this.first = of;
            return this;
        }

        /* An era whose recipes a station works, when they are more than its own, and what it draws on them. */
        Builder serves(final Era of, final int drawWatts) {
            this.serves.put(of, drawWatts);
            return this;
        }

        Builder step(final int stepSeconds, final int drawWatts) {
            this.seconds = stepSeconds;
            this.watts = drawWatts;
            return this;
        }

        /* Its item inputs and outputs, then its liquid tanks in and out, then its gas tanks in and out. */
        Builder slots(final int in, final int out, final int liquidIn, final int liquidOut, final int gasIn,
                      final int gasOut) {
            Layout made = Layout.items(in, out);
            if (liquidIn + liquidOut > 0) {
                made = made.withTanks(liquidIn, liquidOut, TANK);
            }
            if (gasIn + gasOut > 0) {
                made = made.withMatter(MatterState.GAS, gasIn, gasOut, TANK, PRESSURE);
            }
            this.layout = made;
            return this;
        }

        Builder linked() {
            this.linked = true;
            return this;
        }

        /* Its layers from the bottom, each its rows from the front split by commas. */
        Builder shape(final String... drawn) {
            this.layers = ChainShapes.layers(drawn);
            return this;
        }

        Builder legend(final String drawn) {
            this.legend = ChainShapes.legend(drawn);
            return this;
        }

        /*
         * Declares a machine of recipes: its pattern, model, terminal and type, the kinds of recipe it works, and the
         * upgrade slots of its era.
         */
        void declareRecipes() {
            this.layout = this.layout.withUpgrades(upgradeSlots(first));
            declareWith(this::kinds);
        }

        /* Declares a machine that does work of its own, with no kind of recipe. */
        void declare() {
            declareWith((machine, terminal) -> List.of());
        }

        private void declareWith(
                final BiFunction<ChainMachine, BlockEntry<ChainMachineTerminalBlock>, List<Worked>> worked) {
            if (!ChainShapes.sound(layers, legend)) {
                throw new IllegalStateException("the shape of " + id + " is not a whole box with one terminal");
            }
            final ChainMachine machine = new ChainMachine(id, english, era, seconds, watts, layout, layers, legend,
                    linked);
            pattern(machine, older);
            final ResourceLocation model = CONTENT.model("chain/" + id).file("jsmodels/chain/" + id + ".glb")
                    .formedFrom(machine.patternId()).register().id();
            // Its terminal wears the casing it is built in, as a GregTech controller; the plain one if it has none.
            final String casing = TEXTURES + legend.values().stream().filter(ChainMachineBlocks::isCasing)
                    .findFirst().orElse(ChainMachineBlocks.MACHINE_CASING.getId().getPath());
            final IMenuFactory<ChainMachineBlockEntity> opened = MachineMenu::new;
            final BlockEntry<ChainMachineTerminalBlock> terminal = CONTENT.block(machine.terminalPath(),
                            properties -> new ChainMachineTerminalBlock(properties,
                                    Device.of(() -> DECLARED.get(id).type().get())
                                            .ticks(MachineBlockEntity::serverTick).opensMenu(opened), id))
                    .named(english + " Terminal")
                    .properties(properties -> properties.mapColor(MapColor.METAL).strength(3.0F)
                            .sound(SoundType.METAL))
                    .look(IBlockLook.facing(new IBlockModel.Controller(machine.terminalPath(), casing,
                            TEXTURES + "terminal")).whileOn(ChainFormedBlock.FORMED,
                            new IBlockModel.ParticleOnly(machine.terminalPath() + "_formed", casing)))
                    .tag(BlockTags.MINEABLE_WITH_PICKAXE)
                    // Its item is drawn as the formed machine, which the recipe viewers show its recipes by too.
                    .item().itemLook(IItemLook.DRAWN_BY_ENTITY)
                    .tab(shelf(Shelf.CHAIN, first))
                    .register();
            final IEntityMaker maker = entity;
            final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChainMachineBlockEntity>> type =
                    CONTENT.blockEntity(machine.terminalPath(), (pos, state) -> maker.make(machine, pos, state),
                            terminal);
            DECLARED.put(id, new Declared(machine, terminal, type, model, worked.apply(machine, terminal), products,
                    Set.copyOf(roles), Set.copyOf(openOnce), madeOf));
        }

        /*
         * The kinds of recipe it works, each shown by the machine itself, its terminal: an assembly line its era's
         * bench's and the older eras', a station a kind for each era it serves, every other machine a kind of its own.
         */
        private List<Worked> kinds(final ChainMachine machine, final BlockEntry<ChainMachineTerminalBlock> shownBy) {
            if (id.startsWith("assembly_")) {
                final List<Worked> bench = new ArrayList<>();
                for (final ProcessingKind kind : ChainBenches.assembledAt(era)) {
                    kind.alsoWorkedBy(shownBy);
                    bench.add(new Worked(kind, null, 0));
                }
                return Collections.unmodifiableList(bench);
            }
            if (era == null) {
                final ProcessingKind made = CONTENT.processing(id, english, shownBy).exactInputs();
                return List.of(new Worked(machine.takesEnergy() ? made.runsOn(JsEnergy.ENERGY) : made, null, 0));
            }
            final List<Worked> stations = new ArrayList<>();
            for (final Map.Entry<Era, Integer> of : (serves.isEmpty() ? Map.of(era, watts) : serves).entrySet()) {
                final Era served = of.getKey();
                stations.add(new Worked(CONTENT.processing(served.path() + "_lithography", englishEra(served)
                        + " Lithography", shownBy).runsOn(JsEnergy.ENERGY).exactInputs(), served,
                        of.getValue() / TICKS));
            }
            return List.copyOf(stations);
        }

        /* Its pattern: each letter its block, each entry the port it makes, its own terminal at its place. */
        private static void pattern(final ChainMachine machine, final Map<Character, String> older) {
            final MultiblockPattern.Builder drawn = MultiblockPattern.builder(machine.id());
            for (final List<String> layer : machine.layers()) {
                drawn.layer(layer.toArray(String[]::new));
            }
            machine.legend().forEach((letter, block) -> {
                final String before = older.get(letter);
                final String today = JsComputers.MODID + ":" + block;
                drawn.where(letter, before == null ? BlockMatch.blocks(today)
                        : BlockMatch.blocks(today, JsComputers.MODID + ":" + before));
                final PortKind port = ChainMachineBlocks.PORTS.get(block);
                if (port != null) {
                    drawn.port(letter, port);
                }
            });
            drawn.terminal(JsComputers.MODID + ":" + machine.terminalPath());
            MultiblockPatterns.declare(machine.patternId(), drawn.build());
        }
    }
}
