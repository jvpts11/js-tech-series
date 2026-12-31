/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.devices.DeviceMap;
import dev.jstech.computers.os.devices.DeviceMaps;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/** What Morton SysInfo finds in a machine, in the order it lists it, and the sheet it prints of it. */
@TextHolder
public final class MortonFacts {

    public static final TextKey INDEX = TextKey.of("jsc.morton.index", "Computing index");
    private static final TextKey COMPUTER = TextKey.of("jsc.morton.computer", "Computer");
    private static final TextKey SYSTEM = TextKey.of("jsc.morton.system", "System");
    private static final TextKey PROCESSOR = TextKey.of("jsc.morton.processor", "Processor");
    private static final TextKey COPROCESSOR = TextKey.of("jsc.morton.coprocessor", "Coprocessor");
    private static final TextKey BELOW = TextKey.of("jsc.morton.conventional", "Conventional");
    private static final TextKey ABOVE = TextKey.of("jsc.morton.extended", "Extended");
    private static final TextKey VIDEO = TextKey.of("jsc.morton.video", "Video");
    private static final TextKey DISK_C = TextKey.of("jsc.morton.disk", "Disk C");
    private static final TextKey PLUGS = TextKey.of("jsc.morton.ports", "Ports");
    /** What each fact is of. */
    public static final List<TextKey> LABELS = List.of(COMPUTER, SYSTEM, PROCESSOR, COPROCESSOR, BELOW, ABOVE, VIDEO,
            DISK_C, PLUGS);
    private static final TextKey AT_CLOCK = TextKey.of("jsc.morton.at_clock", "%s, %s MHz");
    private static final TextKey BUILT_IN = TextKey.of("jsc.morton.coprocessor.built_in", "in the processor");
    private static final TextKey CONVENTIONAL = TextKey.of("jsc.morton.conventional.free", "%s K, %s K free");
    private static final TextKey KILOBYTES = TextKey.of("jsc.morton.kilobytes", "%s K");
    private static final TextKey NONE = TextKey.of("jsc.morton.none", "none");
    private static final TextKey DISK = TextKey.of("jsc.morton.disk.facts", "%s MB, %s ms");
    private static final TextKey PORTS = TextKey.of("jsc.morton.ports.facts", "%s serial, %s parallel");
    private static final TextKey ON_THE_BOARD = TextKey.of("jsc.morton.ports.of_board", "%s on the board");
    /* The first 640 K, and what DOS itself keeps of them. */
    private static final int CONVENTIONAL_K = 640;
    private static final int DOS_K = 69;
    private static final int K = 1_024;
    private static final int MICROS = 1_000;
    private static final int LABEL_WIDTH = 16;
    private static final double TENTHS = 10.0;
    private static final String WITHOUT = "486sx";

    private MortonFacts() {
    }

    /** The machine, its system, its processor and its helper, its memory below and above, video, disk and ports. */
    public static List<Text> of(final ServerLevel level, final AbstractComputerBlockEntity machine) {
        final BenchSetting set = machine.benchmarks().setting();
        final ComputerBuild build = machine.currentBuild();
        final OsDef system = machine.installedOsId() == null ? null : OsRegistry.getOs(machine.installedOsId());
        final DeviceMap map = DeviceMaps.of(level, machine);
        final int ports = map.devicePorts().size();
        final int extended = machine.ramLedger().totalMb() * K - K;
        return List.of(GameText.of(new ItemStack(machine.getBlockState().getBlock()).getHoverName()), system == null
                        ? NONE.text() : Text.literal(system.displayName()), AT_CLOCK.with(set.processor(), set.mhz()),
                (helped(machine) ? BUILT_IN : NONE).text(), CONVENTIONAL.with(CONVENTIONAL_K, CONVENTIONAL_K - DOS_K),
                extended <= 0 ? NONE.text() : KILOBYTES.with(String.format(Locale.ROOT, "%,d", extended)),
                set.card().isEmpty() ? NONE.text() : set.card(), build == null || build.allDisks().isEmpty()
                        ? NONE.text() : DISK.with(String.format(Locale.ROOT, "%,d", build.storageMb()), Math.max(1,
                        build.fastestDiskTier().seekMicros() / MICROS)), map.family() == DeviceMap.PortFamily.SERIAL_PARALLEL
                        ? PORTS.with((ports + 1) / 2, ports / 2) : ON_THE_BOARD.with(ports));
    }

    /* Whether its processor does its own sums with fractions: every one but the 486SX, sold with that part cut. */
    private static boolean helped(final AbstractComputerBlockEntity machine) {
        return machine.hardwareStacks().stream().filter(part -> HardwareRegistry.cpu(part) != null).noneMatch(part ->
                BuiltInRegistries.ITEM.getKey(part.getItem()).getPath().contains(WITHOUT));
    }

    /** The sheet it prints: each fact on a line, and the index of its last run. */
    public static String sheet(final ServerLevel level, final AbstractComputerBlockEntity machine) {
        final StringBuilder out = new StringBuilder();
        final List<Text> facts = of(level, machine);
        for (int i = 0; i < facts.size(); i++) {
            out.append(line(LABELS.get(i), facts.get(i).english()));
        }
        final List<Integer> index = machine.benchmarks().index();
        return out.append(line(INDEX, index.isEmpty() ? NONE.english() : String.format(Locale.ROOT, "%.1f",
                index.getLast() / TENTHS))).toString();
    }

    private static String line(final TextKey label, final String value) {
        final String name = label.english();
        return name + " ".repeat(Math.max(1, LABEL_WIDTH - name.length())) + value + "\n";
    }
}
