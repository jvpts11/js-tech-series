/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.ai.WaferScale;
import dev.jstech.computers.block.FibreReach;
import dev.jstech.computers.block.UpsBlock;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.rack.IMountableRackUnit;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.rack.RackThermals;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * Equipment that serves the rack itself rather than being a computer: the KVM switch that lets one
 * monitor address several machines, the UPS that carries the whole cabinet through an outage and the
 * battery expansions that make it last, the PDU that measures every bay and lets the network switch
 * them, the cooling that buys a dense rack its thermal headroom, the fibre interface that brings the
 * fibre backbone into its back, and the drive shelf that extends the bays of the server above it. Rack
 * units spend the same rack-unit budget the servers do, which is what makes filling a cabinet a set of
 * real trade-offs.
 */
@TextHolder
public class RackUnitItem extends Item implements IMountableRackUnit {

    /** What a rack unit does for the cabinet. */
    public enum Kind {
        /** Multiplexes the rack's machines onto one linked monitor, as a channel bar. */
        KVM_SWITCH("kvm_switch", 1),
        /** Carries every machine in the rack through a power outage. */
        RACK_UPS("rack_ups", 1),
        /** Active cooling: raises the cabinet's thermal budget. */
        COOLING_UNIT("cooling_unit", 1),
        /** Brings the fibre backbone of its era, and the earlier fibre, into the cabinet's back. */
        FIBRE_INTERFACE("fibre_interface", 1),
        /** More battery for the rack's UPS: they stack. */
        UPS_BATTERY("ups_battery_expansion", 1),
        /** Measures the energy of every bay and lets the network switch the bays' power. */
        PDU("pdu", 1),
        /** Ten drive bays and no server: it extends the bays of the server right above it. */
        DRIVE_SHELF("drive_shelf", 2, RackLayout.Role.SHELF, 10),
        /** Passive ventilation, the cheap partner of the Cooling Unit: one for every era, in its rack's colour. */
        VENT_PANEL("vent_panel", 1),
        /** Ten tapes of its era and the drive that winds them: the Backup Service's cold storage. */
        TAPE_LIBRARY("tape_library", 2, RackLayout.Role.LIBRARY, 10),
        /** Joins the rack's servers and its CXL pools: no lending without it. */
        CXL_SWITCH("cxl_switch", 1),
        /** Ten trays of memory lent over CXL to the rack's servers short of it. */
        CXL_MEMORY_POOL("cxl_memory_pool", 2, RackLayout.Role.MEMORY_POOL, 10),
        /** Eight sleds of graphics and compute cards lent over CXL to the rack's servers whose work asks for them. */
        ACCELERATOR_POOL("accelerator_pool", 2, RackLayout.Role.ACCELERATOR_POOL, 8),
        /**
         * Joins the GPUs of every AI Server in an AI Rack into one, their video memory added up, for bigger models
         * (computers/docs/design/ai.md).
         */
        GPU_SWITCH("gpu_interconnect_switch", 1),
        /** Powers an AI Rack through a busbar, with redundant supplies. */
        POWER_SHELF("ai_power_shelf", 1),
        /** Joins an AI Rack to the High compute line, to train with several racks as one. */
        HC_SWITCH("high_compute_switch", 1),
        /** Water straight onto an AI Rack's chips: the rack's water carries twice the heat. */
        RACK_CDU("rack_cdu", 2),
        /**
         * The Cerebrum Systems CS-3, three bays tall: a whole wafer of cores lent to the rack's AI Servers, cooled by
         * the rack's CDU (computers/docs/design/ai.md).
         */
        CEREBRUM_CS3("cerebrum_cs3", 3),
        /** One another mod brings, whose item says its height, its face and what it does. */
        BROUGHT("brought", 1);

        private final String id;
        private final int heightU;
        private final RackLayout.Role role;
        private final int slots;

        Kind(final String id, final int heightU) {
            this(id, heightU, RackLayout.Role.EQUIPMENT, 0);
        }

        Kind(final String id, final int heightU, final RackLayout.Role role, final int slots) {
            this.id = id;
            this.heightU = heightU;
            this.role = role;
            this.slots = slots;
        }

        public String id() {
            return id;
        }

        public int heightU() {
            return heightU;
        }

        /** What a unit of this kind is to the rack. */
        public RackLayout.Role role() {
            return role;
        }

        /** How many of its rows' front slots it takes: drives, tapes, pool trays or sleds; none for most. */
        public int slots() {
            return slots;
        }

        /** Whether only an AI Rack seats it: the units made for the AI Servers. */
        public boolean aiOnly() {
            return this == GPU_SWITCH || this == POWER_SHELF || this == HC_SWITCH || this == RACK_CDU
                    || this == CEREBRUM_CS3;
        }

        /** Whether an AI Rack seats it besides its own units: the vents, the power and the Exa's CXL. */
        public boolean fitsAiRack() {
            return aiOnly() || this == VENT_PANEL || this == PDU || this == CXL_SWITCH || this == CXL_MEMORY_POOL
                    || this == ACCELERATOR_POOL;
        }
    }

    private final Kind kind;
    /** The era of the unit: a rack seats the units of its own era and of the earlier ones. */
    private final Era era;

    /**
     * The AI Rack Power Shelf as a supply: 12 kW across four units, each able to carry the load, that wear as a
     * redundant supply's do (computers/docs/design/ai.md).
     */
    public static final PsuSpec SHELF_SUPPLY = new PsuSpec(12_000, 94, true, PsuSpec.DEFAULT_LIFE_DAYS, 4);
    private static final TextKey KVM_TOOLTIP = TextKey.of("item.jsc.kvm_switch.tooltip",
            "Lets one monitor address every machine in the rack");
    private static final TextKey UPS_TOOLTIP = TextKey.of("item.jsc.rack_ups.tooltip",
            "Carries the whole rack through a power outage");
    private static final TextKey COOLING_TOOLTIP = TextKey.of("item.jsc.cooling_unit.tooltip",
            "Active cooling: raises the rack's thermal budget");
    static final TextKey COOLING_WATTS = TextKey.of("item.jsc.cooling_unit.watts",
            "+%s W to the rack's heat budget");
    private static final TextKey FIBRE_TOOLTIP = TextKey.of("item.jsc.fibre_interface.tooltip",
            "Lets the rack's back take the fibre backbone");
    private static final TextKey FIBRE_STANDARD = TextKey.of("item.jsc.fibre_interface.standard",
            "Takes the Fibre Optic Cable");
    private static final TextKey FIBRE_ADVANCED = TextKey.of("item.jsc.fibre_interface.advanced",
            "Takes the Fibre Optic Cable and the OM5 Fibre Cable");
    private static final TextKey FIBRE_EXA = TextKey.of("item.jsc.fibre_interface.exa",
            "Takes every fibre, the Exa's 800G links too");
    /* What each reach's interface says it takes. */
    private static final Map<FibreReach, TextKey> FIBRE_TAKES = Map.of(FibreReach.NONE, FIBRE_STANDARD,
            FibreReach.STANDARD, FIBRE_STANDARD, FibreReach.ADVANCED, FIBRE_ADVANCED, FibreReach.EXA, FIBRE_EXA);
    static final TextKey EQUIPMENT = TextKey.of("item.jsc.rack_unit.equipment",
            "%sU - rack equipment, not a computer");
    private static final TextKey UPS_BATTERY_TOOLTIP = TextKey.of("item.jsc.ups_battery_expansion.tooltip",
            "More battery for the rack's UPS: they stack");
    private static final TextKey PDU_TOOLTIP = TextKey.of("item.jsc.pdu.tooltip",
            "Measures every bay's energy and lets the network switch their power");
    private static final TextKey SHELF_TOOLTIP = TextKey.of("item.jsc.drive_shelf.tooltip",
            "Ten drive bays for the server right above it");
    private static final TextKey VENT_TOOLTIP = TextKey.of("item.jsc.vent_panel.tooltip",
            "Passive ventilation: raises the rack's thermal budget");
    private static final TextKey VENT_EVERY_ERA = TextKey.of("item.jsc.vent_panel.every_era",
            "Fits a rack of every era, in the rack's colour");
    private static final TextKey ADDS = TextKey.of("item.jsc.rack_unit.adds", "+%s to the rack's UPS");
    private static final TextKey TAPE_TOOLTIP = TextKey.of("item.jsc.tape_library.tooltip",
            "Ten tapes of its era for the Backup Service: cold storage, huge and slow");
    private static final TextKey CXL_SWITCH_TOOLTIP = TextKey.of("item.jsc.cxl_switch.tooltip",
            "Joins the rack's servers to its CXL pools: no lending without it");
    private static final TextKey MEMORY_POOL_TOOLTIP = TextKey.of("item.jsc.cxl_memory_pool.tooltip",
            "Ten trays of memory, lent to the rack's servers that run short; pooled memory runs at half speed");
    private static final TextKey ACCELERATOR_POOL_TOOLTIP = TextKey.of("item.jsc.accelerator_pool.tooltip",
            "Eight sleds of graphics and compute cards, lent to the rack's servers whose work asks for them");
    private static final TextKey GPU_SWITCH_TOOLTIP = TextKey.of("item.jsc.gpu_interconnect_switch.tooltip",
            "Joins the rack's AI Servers' GPUs, video memory added up");
    private static final TextKey POWER_SHELF_TOOLTIP = TextKey.of("item.jsc.ai_power_shelf.tooltip",
            "Powers the AI Rack on a busbar, redundant supplies");
    private static final TextKey HC_SWITCH_TOOLTIP = TextKey.of("item.jsc.high_compute_switch.tooltip",
            "Joins the AI Rack to the High compute line");
    private static final TextKey RACK_CDU_TOOLTIP = TextKey.of("item.jsc.rack_cdu.tooltip",
            "Water onto the chips: the rack's water takes twice the heat");
    private static final TextKey AI_ONLY = TextKey.of("item.jsc.rack_unit.ai_only", "Fits only an AI Rack");
    private static final TextKey CS3_TOOLTIP = TextKey.of("item.jsc.cerebrum_cs3.tooltip",
            "A wafer-scale engine: the fastest tokens of all while a model fits on its wafer");
    private static final TextKey CS3_WAFER = TextKey.of("item.jsc.cerebrum_cs3.wafer",
            "%s on the wafer, lent to the rack's AI Servers; bigger models stream their weights in");
    private static final TextKey CS3_NEEDS_CDU = TextKey.of("item.jsc.cerebrum_cs3.needs_cdu",
            "Water-cooled: runs only with a Rack CDU in the rack");

    public RackUnitItem(final Properties properties, final Kind kind, final Era era) {
        super(properties.stacksTo(1));
        this.kind = kind;
        this.era = era;
    }

    public Kind kind() {
        return kind;
    }

    public Era era() {
        return era;
    }

    /** Whether a rack of {@code rackEra} seats the unit: one of its own era or an earlier one. */
    public boolean fitsRackOf(final Era rackEra) {
        return era.isAtMost(rackEra);
    }

    /**
     * What the Cooling Unit or the Vent Panel in {@code stack} adds to its rack's heat budget: nothing for any other
     * unit.
     */
    public static int coolingWattsOf(final ItemStack stack) {
        return stack.getItem() instanceof RackUnitItem unit ? unit.coolingWatts() : 0;
    }

    /** How much heat it takes away from its rack, in watts. */
    public int coolingWatts() {
        return switch (kind) {
            case COOLING_UNIT -> RackThermals.coolingUnitWatts(era);
            case VENT_PANEL -> RackThermals.VENT_PANEL_W;
            default -> 0;
        };
    }

    /** What it draws by itself while its bay is on, in watts; this mod's own are counted where they work. */
    public int watts() {
        return 0;
    }

    /** The kind whose face it wears in the rack: its own, but for one another mod brings. */
    public Kind face() {
        return kind;
    }

    /** Whether an AI Rack seats it. */
    public boolean fitsAiRack() {
        return kind.fitsAiRack();
    }

    /** How much of the fibre the unit in {@code stack} lets into its rack: none for anything but a fibre interface. */
    public static FibreReach fibreReachOf(final ItemStack stack) {
        return stack.getItem() instanceof RackUnitItem unit && unit.kind == Kind.FIBRE_INTERFACE
                ? FibreReach.upTo(unit.era) : FibreReach.NONE;
    }

    @Override
    public int heightU() {
        return kind.heightU();
    }

    /** A drive shelf's bays, a tape library's slots and a pool's trays or sleds; the other units cable none. */
    @Override
    public int driveSlots() {
        return kind.slots();
    }

    @Override
    public RackLayout.Role rackRole() {
        return kind.role();
    }

    /** The rack-unit kind of a stack, or null when the stack is not a rack unit. */
    @Nullable
    public static Kind kindOf(final ItemStack stack) {
        return stack.getItem() instanceof RackUnitItem unit ? unit.kind() : null;
    }

    /** Whether the stack is a rack unit of the given kind. */
    public static boolean is(final ItemStack stack, final Kind kind) {
        return kindOf(stack) == kind;
    }

    /**
     * The UPS the {@code count} units {@code unitAt} reads make up, or null without a Rack UPS among them: every Rack
     * UPS mounted carries 3 kW and holds 2.7 MJ, every UPS Battery Expansion another 2.7 MJ.
     */
    @Nullable
    public static UpsRating rackUps(final int count, final IntFunction<ItemStack> unitAt) {
        int upses = 0;
        int expansions = 0;
        for (int slot = 0; slot < count; slot++) {
            final ItemStack unit = unitAt.apply(slot);
            if (is(unit, Kind.RACK_UPS)) {
                upses++;
            } else if (is(unit, Kind.UPS_BATTERY)) {
                expansions++;
            }
        }
        return upses == 0 ? null : new UpsRating(UpsRating.RACK.batteryJoules() * upses
                + UpsRating.EXPANSION_JOULES * expansions, UpsRating.RACK.carryWatts() * upses);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context,
                                final List<Component> tooltip, final TooltipFlag flag) {
        final TextKey what = switch (kind) {
            case KVM_SWITCH -> KVM_TOOLTIP;
            case RACK_UPS -> UPS_TOOLTIP;
            case COOLING_UNIT -> COOLING_TOOLTIP;
            case FIBRE_INTERFACE -> FIBRE_TOOLTIP;
            case UPS_BATTERY -> UPS_BATTERY_TOOLTIP;
            case PDU -> PDU_TOOLTIP;
            case DRIVE_SHELF -> SHELF_TOOLTIP;
            case VENT_PANEL -> VENT_TOOLTIP;
            case TAPE_LIBRARY -> TAPE_TOOLTIP;
            case CXL_SWITCH -> CXL_SWITCH_TOOLTIP;
            case CXL_MEMORY_POOL -> MEMORY_POOL_TOOLTIP;
            case ACCELERATOR_POOL -> ACCELERATOR_POOL_TOOLTIP;
            case GPU_SWITCH -> GPU_SWITCH_TOOLTIP;
            case POWER_SHELF -> POWER_SHELF_TOOLTIP;
            case HC_SWITCH -> HC_SWITCH_TOOLTIP;
            case RACK_CDU -> RACK_CDU_TOOLTIP;
            case CEREBRUM_CS3 -> CS3_TOOLTIP;
            // Its own item says what it does, and never comes here.
            case BROUGHT -> null;
        };
        if (what == null) {
            return;
        }
        tooltip.add(GameText.component(what).withStyle(ChatFormatting.GRAY));
        if (kind.aiOnly()) {
            tooltip.add(GameText.component(AI_ONLY).withStyle(ChatFormatting.DARK_GRAY));
        }
        if (kind == Kind.CEREBRUM_CS3) {
            tooltip.add(GameText.component(CS3_WAFER.with(UnitFormatter.forCurrentLocale().compact(
                    WaferScale.WAFER_BYTES, Unit.BYTES))).withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(GameText.component(CS3_NEEDS_CDU).withStyle(ChatFormatting.DARK_GRAY));
        }
        if (kind == Kind.RACK_UPS) {
            tooltip.add(GameText.component(UpsBlock.holds(UpsRating.RACK)).withStyle(ChatFormatting.DARK_GRAY));
        }
        if (kind == Kind.POWER_SHELF) {
            // A redundant supply of its own: its rating, its units, and how worn each is.
            PowerSupplyTooltip.append(SHELF_SUPPLY, stack, tooltip);
        }
        if (kind == Kind.UPS_BATTERY) {
            tooltip.add(GameText.component(ADDS.with(JsEnergy.ENERGY.amount(UpsRating.EXPANSION_JOULES)))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        if (kind == Kind.FIBRE_INTERFACE) {
            tooltip.add(GameText.component(FIBRE_TAKES.get(fibreReachOf(stack))).withStyle(ChatFormatting.DARK_GRAY));
        }
        if (kind == Kind.COOLING_UNIT || kind == Kind.VENT_PANEL) {
            tooltip.add(GameText.component(COOLING_WATTS.with(coolingWattsOf(stack)))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(GameText.component(EQUIPMENT.with(kind.heightU())).withStyle(ChatFormatting.DARK_GRAY));
        if (kind == Kind.VENT_PANEL) {
            tooltip.add(GameText.component(VENT_EVERY_ERA).withStyle(ChatFormatting.DARK_GRAY));
        } else {
            HardwareTooltip.appendEra(tooltip, era);
        }
    }
}
