/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.hardware.AnchorCardSpec;
import dev.jstech.computers.hardware.CaseFanSpec;
import dev.jstech.computers.hardware.ClusterInterfaceCardSpec;
import dev.jstech.computers.hardware.CoolerSpec;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.CraftingCardSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.ModemCardSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.NetworkCardSpec;
import dev.jstech.computers.hardware.NpuCardSpec;
import dev.jstech.computers.hardware.PhiCoprocessorSpec;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.QpuSpec;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.hardware.SoundCardSpec;
import dev.jstech.computers.hardware.StorageCardSpec;
import dev.jstech.computers.hardware.WanCardSpec;
import dev.jstech.computers.hardware.WifiCardSpec;
import dev.jstech.computers.hardware.WorkshopCardSpec;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Optional;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * What kind of thing a part is, in plain words. A part goes by its maker's name for it, "MF PowerBasic 200", which says
 * nothing to whoever is looking for a power supply: its tooltip says so, and a search finds it by that.
 */
@TextHolder
public final class PartKinds {

    private static final TextKey PROCESSOR = TextKey.of("jsc.item.kind.processor", "Processor");
    private static final TextKey GRAPHICS_CARD = TextKey.of("jsc.item.kind.graphics_card", "Graphics card");
    private static final TextKey MEMORY = TextKey.of("jsc.item.kind.memory", "Memory");
    private static final TextKey DISK = TextKey.of("jsc.item.kind.disk", "Disk");
    private static final TextKey MOTHERBOARD = TextKey.of("jsc.item.kind.motherboard", "Motherboard");
    private static final TextKey POWER_SUPPLY = TextKey.of("jsc.item.kind.power_supply", "Power supply");
    private static final TextKey COOLER = TextKey.of("jsc.item.kind.cooler", "Cooler");
    private static final TextKey CASE_FAN = TextKey.of("jsc.item.kind.case_fan", "Case fan");
    private static final TextKey QUANTUM_PROCESSOR = TextKey.of("jsc.item.kind.quantum_processor", "Quantum processor");
    private static final TextKey SOUND_CARD = TextKey.of("jsc.item.kind.sound_card", "Sound card");
    private static final TextKey NETWORK_CARD = TextKey.of("jsc.item.kind.network_card", "Network card");
    private static final TextKey ANCHOR_CARD = TextKey.of("jsc.item.kind.anchor_card", "Anchor card");
    private static final TextKey WAN_CARD = TextKey.of("jsc.item.kind.wan_card", "WAN card");
    private static final TextKey WIFI_CARD = TextKey.of("jsc.item.kind.wifi_card", "Wi-Fi card");
    private static final TextKey MODEM = TextKey.of("jsc.item.kind.modem", "Modem");
    private static final TextKey STORAGE_CARD = TextKey.of("jsc.item.kind.storage_card", "Storage card");
    private static final TextKey CRAFTING_CARD = TextKey.of("jsc.item.kind.crafting_card", "Crafting card");
    private static final TextKey WORKSHOP_CARD = TextKey.of("jsc.item.kind.workshop_card", "Workshop card");
    private static final TextKey CLUSTER_CARD = TextKey.of("jsc.item.kind.cluster_card", "Cluster interface card");
    private static final TextKey COPROCESSOR = TextKey.of("jsc.item.kind.coprocessor", "Coprocessor");
    private static final TextKey NEURAL_CARD = TextKey.of("jsc.item.kind.neural_card", "AI accelerator");
    private static final TextKey EXPANSION_CARD = TextKey.of("jsc.item.kind.expansion_card", "Expansion card");

    private PartKinds() {
    }

    /** What kind of part {@code item} is; empty for one that is no part, or whose sheet is of a kind of its own. */
    public static Optional<TextKey> of(@Nullable final Item item) {
        final HardwareRegistry.Part part = HardwareRegistry.part(item);
        if (part == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(switch (part.spec()) {
            case CpuSpec cpu -> PROCESSOR;
            case GpuSpec gpu -> GRAPHICS_CARD;
            case RamSpec ram -> MEMORY;
            case DiskSpec disk -> DISK;
            case MotherboardSpec board -> MOTHERBOARD;
            case PsuSpec psu -> POWER_SUPPLY;
            case CoolerSpec cooler -> COOLER;
            case CaseFanSpec fan -> CASE_FAN;
            case QpuSpec qpu -> QUANTUM_PROCESSOR;
            case IExpansionCardSpec card -> cardKind(card);
            default -> null;
        });
    }

    private static TextKey cardKind(final IExpansionCardSpec card) {
        return switch (card) {
            case SoundCardSpec sound -> SOUND_CARD;
            case NetworkCardSpec network -> NETWORK_CARD;
            case AnchorCardSpec anchor -> ANCHOR_CARD;
            case WanCardSpec wan -> WAN_CARD;
            case WifiCardSpec wifi -> WIFI_CARD;
            case ModemCardSpec modem -> MODEM;
            case StorageCardSpec storage -> STORAGE_CARD;
            case CraftingCardSpec crafting -> CRAFTING_CARD;
            case WorkshopCardSpec workshop -> WORKSHOP_CARD;
            case ClusterInterfaceCardSpec cluster -> CLUSTER_CARD;
            case PhiCoprocessorSpec phi -> COPROCESSOR;
            case NpuCardSpec npu -> NEURAL_CARD;
            default -> EXPANSION_CARD;
        };
    }
}
