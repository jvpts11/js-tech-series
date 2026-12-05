/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.integration.create.CreateComputers;
import dev.jstech.computers.integration.create.LogisticsUplinkBlockEntity;
import dev.jstech.computers.integration.create.RotationalInterface;
import dev.jstech.computers.integration.create.RotationalScanner;
import dev.jstech.computers.program.IqlDeviceSetter;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

import java.util.Map;

/**
 * The calls a program makes on J's Computers' blocks for other mods (computers/docs/design/implementation.md,
 * "Create"), answered by its {@link DeviceService}: a Rotational Interface driven or reading
 * ({@code rotation("North lift").Drive(64, 2048);}), a Rotational Scanner's network read
 * ({@code scanner("Mill").Stress}), a train its Station Monitors watch held, sent on or pointed elsewhere
 * ({@code train("Ore Express").Hold();}), and an order from Create through a Logistics Uplink
 * ({@code uplink("Depot uplink").Order("copper_ingot", 64);}). Each object is found again by its name at each call,
 * and a block no longer there stops the program, saying why.
 */
@TextHolder
final class DeviceCalls {

    private static final String STRING = "string";
    private static final String INT = "int";
    private static final String LONG = "long";
    private static final String ROTATION = "Rotation";
    private static final String SCANNER = "Scanner";
    private static final String TRAIN = "Train";
    private static final String UPLINK = "Uplink";
    private static final String CREATE = "Create";

    static final TextKey NO_ROTATION = TextKey.of("jsc.service.device.rotation_gone",
            "no Rotational Interface named '%s' is linked to this machine");
    static final TextKey NO_SCANNER = TextKey.of("jsc.service.device.scanner_gone",
            "no Rotational Scanner named '%s' is linked to this machine");
    static final TextKey NO_TRAIN = TextKey.of("jsc.service.device.train_gone",
            "no Station Monitor of this machine watches a train named '%s'");
    static final TextKey NO_UPLINK = TextKey.of("jsc.service.device.uplink_gone",
            "no Logistics Uplink named '%s' is on this machine's network");
    static final TextKey NOT_A_SPEED = TextKey.of("jsc.service.device.not_a_speed",
            "%s is not a speed a shaft turns at, which runs from -256 to 256 RPM");

    private DeviceCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        rotation(bindings);
        scanner(bindings);
        train(bindings);
        uplink(bindings);
    }

    private static void rotation(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        MachineCalls.bind(bindings, MachineServices::devices, ROTATION, "Named",
                (devices, call, target, arguments, line) -> {
                    ExternalCalls.installed(CreateComputers.on(), CREATE, line);
                    final RotationalInterface found = devices.rotation(text(arguments, 0));
                    return found == null ? null : made(ROTATION, found.peripheral().answersTo());
                }, STRING);
        MachineCalls.bind(bindings, MachineServices::devices, ROTATION, "Drive",
                (devices, call, target, arguments, line) -> {
                    final long rpm = number(arguments, 0);
                    if (Math.abs(rpm) > RotationalInterface.MAX_SPEED) {
                        throw new Halt(Halt.Reason.OUT_OF_RANGE, line, NOT_A_SPEED.with(rpm));
                    }
                    rotation(devices, target, line).drive((int) rpm, number(arguments, 1), RedstoneCalls.by(call));
                    return target;
                }, INT, LONG);
        MachineCalls.bind(bindings, MachineServices::devices, ROTATION, "Read",
                (devices, call, target, arguments, line) -> {
                    rotation(devices, target, line).read(RedstoneCalls.by(call));
                    return target;
                });
        MachineCalls.bind(bindings, MachineServices::devices, ROTATION, "Speed",
                (devices, call, target, arguments, line) -> rotation(devices, target, line).speed());
        MachineCalls.bind(bindings, MachineServices::devices, ROTATION, "Stress",
                (devices, call, target, arguments, line) -> rotation(devices, target, line).stress());
        MachineCalls.bind(bindings, MachineServices::devices, ROTATION, "Capacity",
                (devices, call, target, arguments, line) -> rotation(devices, target, line).networkCapacity());
        MachineCalls.bind(bindings, MachineServices::devices, ROTATION, "Overstressed",
                (devices, call, target, arguments, line) -> rotation(devices, target, line).overstressed());
    }

    private static void scanner(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        MachineCalls.bind(bindings, MachineServices::devices, SCANNER, "Named",
                (devices, call, target, arguments, line) -> {
                    ExternalCalls.installed(CreateComputers.on(), CREATE, line);
                    final RotationalScanner found = devices.scanner(text(arguments, 0));
                    return found == null ? null : made(SCANNER, found.peripheral().answersTo());
                }, STRING);
        MachineCalls.bind(bindings, MachineServices::devices, SCANNER, "Blocks",
                (devices, call, target, arguments, line) -> scanner(devices, target, line).scan().members().size());
        MachineCalls.bind(bindings, MachineServices::devices, SCANNER, "Speed",
                (devices, call, target, arguments, line) -> scanner(devices, target, line).scan().rpm());
        MachineCalls.bind(bindings, MachineServices::devices, SCANNER, "Stress",
                (devices, call, target, arguments, line) -> scanner(devices, target, line).scan().stress());
        MachineCalls.bind(bindings, MachineServices::devices, SCANNER, "Capacity",
                (devices, call, target, arguments, line) -> scanner(devices, target, line).scan().capacity());
        MachineCalls.bind(bindings, MachineServices::devices, SCANNER, "Overstressed",
                (devices, call, target, arguments, line) -> scanner(devices, target, line).scan().overstressed());
    }

    private static void train(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        MachineCalls.bind(bindings, MachineServices::devices, TRAIN, "Named",
                (devices, call, target, arguments, line) -> {
                    ExternalCalls.installed(CreateComputers.on(), CREATE, line);
                    final DeviceService.Watched found = devices.train(text(arguments, 0));
                    return found == null ? null : made(TRAIN, found.train().name());
                }, STRING);
        MachineCalls.bind(bindings, MachineServices::devices, TRAIN, "Hold",
                (devices, call, target, arguments, line) -> {
                    final DeviceService.Watched watched = train(devices, target, line);
                    watched.monitor().hold(watched.train().id(), true);
                    return target;
                });
        MachineCalls.bind(bindings, MachineServices::devices, TRAIN, "Release",
                (devices, call, target, arguments, line) -> {
                    final DeviceService.Watched watched = train(devices, target, line);
                    watched.monitor().hold(watched.train().id(), false);
                    return target;
                });
        MachineCalls.bind(bindings, MachineServices::devices, TRAIN, "Send",
                (devices, call, target, arguments, line) -> {
                    final DeviceService.Watched watched = train(devices, target, line);
                    return watched.monitor().send(watched.train().id());
                });
        MachineCalls.bind(bindings, MachineServices::devices, TRAIN, "Destination",
                (devices, call, target, arguments, line) -> {
                    final DeviceService.Watched watched = train(devices, target, line);
                    return watched.monitor().setDestination(watched.train().id(), (int) number(arguments, 0) - 1,
                            text(arguments, 1));
                }, INT, STRING);
        MachineCalls.bind(bindings, MachineServices::devices, TRAIN, "AtPlatform",
                (devices, call, target, arguments, line) -> train(devices, target, line).train().atPlatform());
        MachineCalls.bind(bindings, MachineServices::devices, TRAIN, "Held",
                (devices, call, target, arguments, line) -> train(devices, target, line).train().held());
        MachineCalls.bind(bindings, MachineServices::devices, TRAIN, "Eta",
                (devices, call, target, arguments, line) -> {
                    final int ticks = train(devices, target, line).train().etaTicks();
                    return ticks < 0 ? -1 : ticks / 20;
                });
        MachineCalls.bind(bindings, MachineServices::devices, TRAIN, "Carriages",
                (devices, call, target, arguments, line) -> train(devices, target, line).train().carriages());
    }

    private static void uplink(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        MachineCalls.bind(bindings, MachineServices::devices, UPLINK, "Named",
                (devices, call, target, arguments, line) -> {
                    ExternalCalls.installed(CreateComputers.on(), CREATE, line);
                    final LogisticsUplinkBlockEntity found = devices.uplink(text(arguments, 0));
                    return found == null ? null : made(UPLINK, found.answersTo());
                }, STRING);
        MachineCalls.bind(bindings, MachineServices::devices, UPLINK, "Order",
                (devices, call, target, arguments, line) -> {
                    final LogisticsUplinkBlockEntity uplink = uplink(devices, target, line);
                    final StorageKey key = IqlDeviceSetter.itemNamed(text(arguments, 0), uplink);
                    return key != null && uplink.order(key, number(arguments, 1));
                }, STRING, LONG);
        MachineCalls.bind(bindings, MachineServices::devices, UPLINK, "Keep",
                (devices, call, target, arguments, line) -> {
                    uplink(devices, target, line).setKeep(number(arguments, 0));
                    return target;
                }, LONG);
        MachineCalls.bind(bindings, MachineServices::devices, UPLINK, "Stock",
                (devices, call, target, arguments, line) -> {
                    final LogisticsUplinkBlockEntity uplink = uplink(devices, target, line);
                    final StorageKey key = IqlDeviceSetter.itemNamed(text(arguments, 0), uplink);
                    return key == null ? 0L : uplink.createStock().getOrDefault(key, 0L);
                }, STRING);
    }

    private static Values.Obj made(final String owner, final String name) {
        final Values.Obj made = new Values.Obj(owner);
        made.set("Name", name);
        return made;
    }

    private static String nameOf(final Object target) {
        return target instanceof Values.Obj held && held.get("Name") instanceof String named ? named : "";
    }

    private static RotationalInterface rotation(final DeviceService devices, final Object target, final int line) {
        final RotationalInterface found = devices.rotation(nameOf(target));
        if (found == null) {
            throw new Halt(Halt.Reason.NO_OBJECT, line, NO_ROTATION.with(nameOf(target)));
        }
        return found;
    }

    private static RotationalScanner scanner(final DeviceService devices, final Object target, final int line) {
        final RotationalScanner found = devices.scanner(nameOf(target));
        if (found == null) {
            throw new Halt(Halt.Reason.NO_OBJECT, line, NO_SCANNER.with(nameOf(target)));
        }
        return found;
    }

    private static DeviceService.Watched train(final DeviceService devices, final Object target, final int line) {
        final DeviceService.Watched found = devices.train(nameOf(target));
        if (found == null) {
            throw new Halt(Halt.Reason.NO_OBJECT, line, NO_TRAIN.with(nameOf(target)));
        }
        return found;
    }

    private static LogisticsUplinkBlockEntity uplink(final DeviceService devices, final Object target,
                                                     final int line) {
        final LogisticsUplinkBlockEntity found = devices.uplink(nameOf(target));
        if (found == null) {
            throw new Halt(Halt.Reason.NO_OBJECT, line, NO_UPLINK.with(nameOf(target)));
        }
        return found;
    }

    private static String text(final Object[] arguments, final int at) {
        return arguments.length <= at ? "" : String.valueOf(arguments[at]);
    }

    private static long number(final Object[] arguments, final int at) {
        return arguments.length > at && arguments[at] instanceof Number value ? value.longValue() : 0L;
    }
}
