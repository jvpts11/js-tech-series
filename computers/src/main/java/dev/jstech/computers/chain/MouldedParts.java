/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain;

import static dev.jstech.computers.chain.ChainParts.englishName;
import static dev.jstech.computers.chain.ChainParts.part;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * The plastic parts the Injection Moulder moulds besides the board components' bodies (computers/docs/design/
 * recipes.md): each era's fan frame, the frame and rotor its case fan is built on, each case's, screen's and
 * machine's bezel, the moulded front it takes, with the liquid coolers' pump covers and the robot arm's cover, and
 * each cable's jacket. Each is shaped in its own steel tool, a mould or, for a jacket, an extrusion die, cut on a Mould
 * Blank at the moulder by the computer linked to it and lent to every job; so no product's lot makes another, the
 * products of a family differing by their own part.
 */
public final class MouldedParts {

    /** Each era's fan frame, in the order of the eras. */
    public static final List<Part> FAN_FRAMES = List.of(
            frame(HardwareEra.VINTAGE), frame(HardwareEra.LEGACY), frame(HardwareEra.TRANSITION),
            frame(HardwareEra.STANDARD), frame(HardwareEra.ADVANCED), frame(HardwareEra.EXA));
    /**
     * The bezels and covers, family by family: the server cases, the Personal Computers, the monitors, the mainframes,
     * the server racks, the liquid coolers and the two left, the floppy drive and the robot arm. A product named with
     * its own parentheses has them after a comma in its part's name.
     */
    public static final List<Part> BEZELS = List.of(
            bezel(HardwareEra.VINTAGE, "vintage_server_case").named("Bezel (Vintage Server Case)"),
            bezel(HardwareEra.VINTAGE, "vintage_compute_server_case").named("Bezel (Vintage Compute Server Case)"),
            bezel(HardwareEra.VINTAGE, "vintage_storage_server_case").named("Bezel (Vintage Storage Server Case)"),
            bezel(HardwareEra.LEGACY, "legacy_server_case").named("Bezel (Legacy Server Case)"),
            bezel(HardwareEra.LEGACY, "legacy_compute_server_case").named("Bezel (Legacy Compute Server Case)"),
            bezel(HardwareEra.LEGACY, "legacy_storage_server_case").named("Bezel (Legacy Storage Server Case)"),
            bezel(HardwareEra.TRANSITION, "transition_server_case").named("Bezel (Transition Server Case)"),
            bezel(HardwareEra.TRANSITION, "transition_compute_server_case")
                    .named("Bezel (Transition Compute Server Case)"),
            bezel(HardwareEra.TRANSITION, "transition_storage_server_case")
                    .named("Bezel (Transition Storage Server Case)"),
            bezel(HardwareEra.STANDARD, "server_case").named("Bezel (Server Case)"),
            bezel(HardwareEra.STANDARD, "compute_server_case").named("Bezel (Compute Server Case)"),
            bezel(HardwareEra.STANDARD, "storage_server_case").named("Bezel (Storage Server Case)"),
            bezel(HardwareEra.ADVANCED, "advanced_server_case").named("Bezel (Advanced Server Case)"),
            bezel(HardwareEra.ADVANCED, "advanced_compute_server_case").named("Bezel (Advanced Compute Server Case)"),
            bezel(HardwareEra.ADVANCED, "advanced_storage_server_case").named("Bezel (Advanced Storage Server Case)"),
            bezel(HardwareEra.VINTAGE, "vintage_personal_computer").named("Bezel (Vintage Personal Computer)"),
            bezel(HardwareEra.LEGACY, "legacy_personal_computer").named("Bezel (Legacy Personal Computer)"),
            bezel(HardwareEra.TRANSITION, "transition_personal_computer").named("Bezel (Transition Personal Computer)"),
            bezel(HardwareEra.STANDARD, "personal_computer").named("Bezel (Personal Computer)"),
            bezel(HardwareEra.ADVANCED, "advanced_personal_computer").named("Bezel (Advanced Personal Computer)"),
            bezel(HardwareEra.STANDARD, "aesthetic_personal_computer").named("Bezel (Aesthetic Personal Computer)"),
            bezel(HardwareEra.ADVANCED, "advanced_aesthetic_personal_computer")
                    .named("Bezel (Advanced Aesthetic Personal Computer)"),
            bezel(HardwareEra.STANDARD, "high_performance_personal_computer")
                    .named("Bezel (High Performance Personal Computer)"),
            bezel(HardwareEra.ADVANCED, "advanced_high_performance_personal_computer")
                    .named("Bezel (Advanced High Performance Personal Computer)"),
            bezel(HardwareEra.VINTAGE, "vintage_workstation_computer").named("Bezel (Vintage Workstation Computer)"),
            bezel(HardwareEra.LEGACY, "legacy_workstation_computer").named("Bezel (Legacy Workstation Computer)"),
            bezel(HardwareEra.TRANSITION, "transition_workstation_computer")
                    .named("Bezel (Transition Workstation Computer)"),
            bezel(HardwareEra.STANDARD, "workstation_computer").named("Bezel (Workstation Computer)"),
            bezel(HardwareEra.ADVANCED, "advanced_workstation_computer")
                    .named("Bezel (Advanced Workstation Computer)"),
            bezel(HardwareEra.VINTAGE, "sun_sparkstation_1").named("Bezel (Sun SPARKstation 1)"),
            bezel(HardwareEra.VINTAGE, "sun_sparkstation_5").named("Bezel (Sun SPARKstation 5)"),
            bezel(HardwareEra.VINTAGE, "sun_sparkstation_20").named("Bezel (Sun SPARKstation 20)"),
            bezel(HardwareEra.VINTAGE, "sun_ultra_1").named("Bezel (Sun Ultra 1)"),
            bezel(HardwareEra.VINTAGE, "sun_ultra_60").named("Bezel (Sun Ultra 60)"),
            bezel(HardwareEra.LEGACY, "sun_blade_1000").named("Bezel (Sun Blade 1000)"),
            bezel(HardwareEra.LEGACY, "pakard_zx6000").named("Bezel (Pakard zx6000)"),
            bezel(HardwareEra.VINTAGE, "sun_enterprise_450").named("Bezel (Sun Enterprise 450)"),
            bezel(HardwareEra.LEGACY, "floor_server_legacy").named("Bezel (Legacy Floor Server)"),
            bezel(HardwareEra.TRANSITION, "floor_server_transition").named("Bezel (Transition Floor Server)"),
            bezel(HardwareEra.STANDARD, "floor_server").named("Bezel (Floor Server)"),
            bezel(HardwareEra.ADVANCED, "floor_server_advanced").named("Bezel (Advanced Floor Server)"),
            bezel(HardwareEra.LEGACY, "pakard_integrum_rx4640").named("Bezel (Pakard Integrum rx4640)"),
            bezel(HardwareEra.TRANSITION, "pakard_integrum_rx3600").named("Bezel (Pakard Integrum rx3600)"),
            bezel(HardwareEra.VINTAGE, "vintage_monitor").named("Bezel (Mono II Monitor)"),
            bezel(HardwareEra.VINTAGE, "mono_i_monitor").named("Bezel (Mono I Monitor)"),
            bezel(HardwareEra.VINTAGE, "amber_monitor").named("Bezel (Amber Monitor)"),
            bezel(HardwareEra.VINTAGE, "cga_monitor").named("Bezel (CGA Monitor)"),
            bezel(HardwareEra.LEGACY, "legacy_monitor").named("Bezel (Legacy Monitor)"),
            bezel(HardwareEra.TRANSITION, "transition_monitor").named("Bezel (Transition Monitor)"),
            bezel(HardwareEra.STANDARD, "monitor").named("Bezel (Monitor)"),
            bezel(HardwareEra.ADVANCED, "color_monitor").named("Bezel (Color Monitor)"),
            bezel(HardwareEra.LEGACY, "quince_legacy_monitor").named("Bezel (Quince Display, Legacy)"),
            bezel(HardwareEra.TRANSITION, "quince_transition_monitor").named("Bezel (Quince Display, Transition)"),
            bezel(HardwareEra.STANDARD, "quince_standard_monitor").named("Bezel (Quince Display, Standard)"),
            bezel(HardwareEra.ADVANCED, "quince_advanced_monitor").named("Bezel (Quince Display, Advanced)"),
            bezel(HardwareEra.VINTAGE, "vintage_mainframe").named("Bezel (Vintage Mainframe)"),
            bezel(HardwareEra.LEGACY, "legacy_mainframe").named("Bezel (Legacy Mainframe)"),
            bezel(HardwareEra.TRANSITION, "transition_mainframe").named("Bezel (Transition Mainframe)"),
            bezel(HardwareEra.STANDARD, "mainframe").named("Bezel (Mainframe)"),
            bezel(HardwareEra.ADVANCED, "advanced_mainframe").named("Bezel (Advanced Mainframe)"),
            bezel(HardwareEra.TRANSITION, "quince_mainframe_transition").named("Bezel (Quince Mainframe, Transition)"),
            bezel(HardwareEra.STANDARD, "quince_mainframe_standard").named("Bezel (Quince Mainframe, Standard)"),
            bezel(HardwareEra.ADVANCED, "quince_mainframe_advanced").named("Bezel (Quince Mainframe, Advanced)"),
            bezel(HardwareEra.VINTAGE, "starflare_mainframe").named("Bezel (Sun Starflare)"),
            bezel(HardwareEra.LEGACY, "hyperdome_mainframe").named("Bezel (Pakard Hyperdome)"),
            bezel(HardwareEra.TRANSITION, "hyperdome_2_mainframe").named("Bezel (Pakard Hyperdome 2)"),
            bezel(HardwareEra.TRANSITION, "quince_wan_gateway_transition")
                    .named("Bezel (Quince WAN Gateway Computer, Transition)"),
            bezel(HardwareEra.STANDARD, "quince_wan_gateway_standard")
                    .named("Bezel (Quince WAN Gateway Computer, Standard)"),
            bezel(HardwareEra.ADVANCED, "quince_wan_gateway_advanced")
                    .named("Bezel (Quince WAN Gateway Computer, Advanced)"),
            bezel(HardwareEra.VINTAGE, "vintage_server_rack").named("Bezel (Vintage Server Rack)"),
            bezel(HardwareEra.LEGACY, "legacy_server_rack").named("Bezel (Legacy Server Rack)"),
            bezel(HardwareEra.TRANSITION, "transition_server_rack").named("Bezel (Transition Server Rack)"),
            bezel(HardwareEra.STANDARD, "server_rack").named("Bezel (Server Rack)"),
            bezel(HardwareEra.ADVANCED, "advanced_server_rack").named("Bezel (Advanced Server Rack)"),
            pumpCover(HardwareEra.STANDARD, "aqualoop_240_standard").named("Pump Cover (MF AquaLoop 240, Standard)"),
            pumpCover(HardwareEra.STANDARD, "aqualoop_360_standard").named("Pump Cover (MF AquaLoop 360, Standard)"),
            pumpCover(HardwareEra.ADVANCED, "aqualoop_240_advanced").named("Pump Cover (MF AquaLoop 240, Advanced)"),
            pumpCover(HardwareEra.ADVANCED, "aqualoop_360_advanced").named("Pump Cover (MF AquaLoop 360, Advanced)"),
            pumpCover(HardwareEra.EXA, "aqualoop_240_exa").named("Pump Cover (MF AquaLoop 240, Exa)"),
            pumpCover(HardwareEra.EXA, "aqualoop_360_exa").named("Pump Cover (MF AquaLoop 360, Exa)"),
            bezel(HardwareEra.VINTAGE, "floppy_drive").named("Bezel (Floppy Drive)"),
            armCover(HardwareEra.VINTAGE, "prebuilder_robot_arm").named("Arm Cover (Robot Arm)"),
            // The Exa's, last: its server cases, its computers, its Mainframe and its rack.
            bezel(HardwareEra.EXA, "exa_server_case").named("Bezel (Exa Server Case)"),
            bezel(HardwareEra.EXA, "exa_compute_server_case").named("Bezel (Exa Compute Server Case)"),
            bezel(HardwareEra.EXA, "exa_storage_server_case").named("Bezel (Exa Storage Server Case)"),
            bezel(HardwareEra.EXA, "exa_personal_computer").named("Bezel (Exa Personal Computer)"),
            bezel(HardwareEra.EXA, "exa_high_performance_personal_computer")
                    .named("Bezel (Exa High Performance Personal Computer)"),
            bezel(HardwareEra.EXA, "exa_aesthetic_personal_computer").named("Bezel (Exa Aesthetic Personal Computer)"),
            bezel(HardwareEra.EXA, "exa_workstation_computer").named("Bezel (Exa Workstation Computer)"),
            bezel(HardwareEra.EXA, "floor_server_exa").named("Bezel (Exa Floor Server)"),
            bezel(HardwareEra.EXA, "exa_mainframe").named("Bezel (IMB Exa Mainframe)"),
            bezel(HardwareEra.EXA, "exa_server_rack").named("Bezel (Exa Server Rack)"),
            // The makers' own WAN gateways.
            bezel(HardwareEra.VINTAGE, "sun_netra_t1").named("Bezel (Sun Netra T1)"),
            bezel(HardwareEra.LEGACY, "sun_netra_240").named("Bezel (Sun Netra 240)"),
            bezel(HardwareEra.TRANSITION, "sun_netra_t2000").named("Bezel (Sun Netra T2000)"),
            bezel(HardwareEra.STANDARD, "prophet_netra_sparc_t4_1").named("Bezel (Prophet Netra SPARC T4-1)"),
            bezel(HardwareEra.ADVANCED, "prophet_netra_sparc_s7_2").named("Bezel (Prophet Netra SPARC S7-2)"),
            bezel(HardwareEra.LEGACY, "pakard_integrum_cx2600").named("Bezel (Pakard Integrum cx2600)"),
            bezel(HardwareEra.TRANSITION, "pakard_integrum_cx2620").named("Bezel (Pakard Integrum cx2620)"),
            bezel(HardwareEra.STANDARD, "pakard_integrum_cx2800_i2").named("Bezel (Pakard Integrum cx2800 i2)"),
            bezel(HardwareEra.ADVANCED, "pakard_integrum_cx2800_i6").named("Bezel (Pakard Integrum cx2800 i6)"),
            // The Subframes.
            bezel(HardwareEra.VINTAGE, "vintage_subframe").named("Bezel (Vintage Subframe)"),
            bezel(HardwareEra.LEGACY, "legacy_subframe").named("Bezel (Legacy Subframe)"),
            bezel(HardwareEra.TRANSITION, "transition_subframe").named("Bezel (Transition Subframe)"),
            bezel(HardwareEra.STANDARD, "subframe").named("Bezel (Subframe)"),
            bezel(HardwareEra.ADVANCED, "advanced_subframe").named("Bezel (Advanced Subframe)"),
            bezel(HardwareEra.EXA, "exa_subframe").named("Bezel (Exa Subframe)"));
    /** Each cable's jacket, extruded through the cable's own die, in the order of the eras. */
    public static final List<Part> JACKETS = List.of(
            jacket(HardwareEra.VINTAGE, "thin_coax_cable").named("Jacket (Thin Coaxial Cable)"),
            jacket(HardwareEra.VINTAGE, "thick_coax_cable").named("Jacket (Thick Coaxial Cable)"),
            jacket(HardwareEra.VINTAGE, "telephone_line").named("Jacket (Telephone Line)"),
            jacket(HardwareEra.VINTAGE, "crafting_cable").named("Jacket (Crafting Cable)"),
            jacket(HardwareEra.VINTAGE, "vintage_peripheral_cable").named("Jacket (Vintage Peripheral Cable)"),
            jacket(HardwareEra.LEGACY, "ethernet_cable").named("Jacket (Ethernet Cable)"),
            jacket(HardwareEra.LEGACY, "hbw_cable").named("Jacket (HBW Cable)"),
            jacket(HardwareEra.LEGACY, "leased_line").named("Jacket (Leased Line)"),
            jacket(HardwareEra.LEGACY, "legacy_peripheral_cable").named("Jacket (Legacy Peripheral Cable)"),
            jacket(HardwareEra.TRANSITION, "cat5e_cable").named("Jacket (Cat 5e Cable)"),
            jacket(HardwareEra.TRANSITION, "cx4_cable").named("Jacket (10GBASE-CX4 Cable)"),
            jacket(HardwareEra.TRANSITION, "t3_line").named("Jacket (T3 Line)"),
            jacket(HardwareEra.TRANSITION, "infiniband_cable").named("Jacket (InfiniBand Cable)"),
            jacket(HardwareEra.TRANSITION, "transition_peripheral_cable").named("Jacket (Transition Peripheral Cable)"),
            jacket(HardwareEra.STANDARD, "gigabit_cable").named("Jacket (Gigabit Ethernet Cable)"),
            jacket(HardwareEra.STANDARD, "fibre_cable").named("Jacket (Fibre Optic Cable)"),
            jacket(HardwareEra.STANDARD, "vldc_cable").named("Jacket (VLDC Cable)"),
            jacket(HardwareEra.STANDARD, "hpc_cable").named("Jacket (High Compute Cable)"),
            jacket(HardwareEra.STANDARD, "peripheral_cable").named("Jacket (Peripheral Cable)"),
            jacket(HardwareEra.ADVANCED, "cat6a_cable").named("Jacket (Cat 6a Cable)"),
            jacket(HardwareEra.ADVANCED, "om5_cable").named("Jacket (OM5 Fibre Cable)"),
            jacket(HardwareEra.ADVANCED, "dark_fibre_cable").named("Jacket (Dark Fibre Cable)"),
            jacket(HardwareEra.ADVANCED, "osfp_cable").named("Jacket (OSFP Cable)"),
            jacket(HardwareEra.ADVANCED, "advanced_peripheral_cable").named("Jacket (Advanced Peripheral Cable)"),
            jacket(HardwareEra.EXA, "cat8_cable").named("Jacket (Cat 8 Cable)"),
            jacket(HardwareEra.EXA, "cpo_fibre_cable").named("Jacket (CPO Fibre Cable)"),
            jacket(HardwareEra.EXA, "hollow_core_fibre_cable").named("Jacket (Hollow-Core Fibre Cable)"),
            jacket(HardwareEra.EXA, "photonic_link_cable").named("Jacket (Photonic Link Cable)"),
            jacket(HardwareEra.EXA, "exa_peripheral_cable").named("Jacket (Exa Peripheral Cable)"));

    private MouldedParts() {
    }

    /** Declares the parts, from the mod's constructor. */
    public static void declare() {
        // Loading the class declares them.
    }

    /** Every part, family by family. */
    public static List<Part> all() {
        return Stream.of(FAN_FRAMES, BEZELS, JACKETS).flatMap(List::stream).toList();
    }

    /** Era {@code era}'s fan frame. */
    public static Part fanFrame(final Era era) {
        return FAN_FRAMES.stream().filter(frame -> frame.era() == era).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no fan frame of " + era.id()));
    }

    /** The part moulded for the product whose item is {@code product}: "vintage_server_case". */
    public static Part of(final String product) {
        return all().stream().filter(part -> part.product().equals(product)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no moulded part for " + product));
    }

    /* Era {@code era}'s fan frame, "Fan Frame (Vintage)", and its mould, "Mould (Fan Frame, Vintage)". */
    private static Part frame(final Era era) {
        return new Declaration(Piece.FAN_FRAME, era, "case_fan_" + era.path())
                .named("Fan Frame (" + englishName(era) + ")");
    }

    private static Declaration bezel(final Era era, final String product) {
        return new Declaration(Piece.BEZEL, era, product);
    }

    private static Declaration pumpCover(final Era era, final String product) {
        return new Declaration(Piece.PUMP_COVER, era, product);
    }

    private static Declaration armCover(final Era era, final String product) {
        return new Declaration(Piece.ARM_COVER, era, product);
    }

    private static Declaration jacket(final Era era, final String cable) {
        return new Declaration(Piece.JACKET, era, cable);
    }

    /** What a part is, the list of the tools the lithography program offers it in. */
    public enum Family {
        FANS,
        BEZELS,
        CABLES
    }

    /** What a moulded part is to its product. */
    public enum Piece {
        FAN_FRAME(Family.FANS),
        BEZEL(Family.BEZELS),
        PUMP_COVER(Family.BEZELS),
        ARM_COVER(Family.BEZELS),
        JACKET(Family.CABLES);

        private final Family family;

        Piece(final Family family) {
            this.family = family;
        }

        /** The list its tools are offered in. */
        public Family family() {
            return family;
        }
    }

    /**
     * One part.
     *
     * @param piece   what it is to its product
     * @param era     the era it is first made in
     * @param product the item of the product it is moulded for, "vintage_server_case"
     * @param item    its item
     * @param tool    the steel tool it is shaped in, cut from a Mould Blank: its mould, or a jacket's extrusion die
     */
    public record Part(Piece piece, Era era, String product, ItemEntry<Item> item, ItemEntry<Item> tool) {

        /** The list its tool is offered in. */
        public Family family() {
            return piece.family();
        }

        /** The product's item. */
        public Item productItem() {
            return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, product));
        }
    }

    /*
     * A part declared by its piece, era and product, named last, which registers it, its item the piece's and the
     * product's, "bezel_server_case", and its tool, named after it: "Bezel (Server Case)" gives "Mould (Bezel, Server
     * Case)", and a jacket's is its cable's extrusion die, "Extrusion Die (Cat 5e Cable)". A fan frame's item is the
     * era's, "fan_frame_vintage".
     */
    private record Declaration(Piece piece, Era era, String product) {

        Part named(final String english) {
            final String id = piece == Piece.FAN_FRAME ? "fan_frame_" + era.path()
                    : piece.name().toLowerCase(Locale.ROOT) + "_" + product;
            final ItemEntry<Item> item = part(id, era).named(english).register();
            final ItemEntry<Item> tool = piece == Piece.JACKET
                    ? part("extrusion_die_" + product, era).named("Extrusion Die" + english.substring(english
                            .indexOf(" ("))).register()
                    : part("mould_" + id, era).named("Mould (" + english.replaceFirst(" \\(", ", ")).register();
            return new Part(piece, era, product, item, tool);
        }
    }
}
