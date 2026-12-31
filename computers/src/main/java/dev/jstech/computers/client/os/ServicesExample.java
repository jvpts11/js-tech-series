/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.engine.EngineCapability;
import dev.jstech.computers.engine.EngineDef;
import dev.jstech.computers.engine.EngineRole;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.NetworkServicesPayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.program.Programs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * The Services tab of an example network, as a manual pictures it: the Midsoft IQL Server running on its Mainframe,
 * NextgreIQL installed beside it, two Subframes lending their share, and the Automation Engine and a Mirror Server.
 * The names, versions and capabilities come from the programs themselves, so the picture follows them as they change.
 */
final class ServicesExample {

    private static final ResourceLocation ENGINE = ResourceLocation.fromNamespaceAndPath("jsc", "iqlengine");
    private static final ResourceLocation BESIDE = ResourceLocation.fromNamespaceAndPath("jsc", "nextgreiql");
    private static final String HOST = "MF-3c9a";
    /* A day and a half of the engine being up, in ticks, and what it did in it. */
    private static final long UP_TICKS = 36_000L;
    private static final int ITEM_TYPES = 412;
    private static final int SERVERS = 3;
    private static final int PLANS_TODAY = 128;
    private static final int IN_FLIGHT = 3;

    private ServicesExample() {
    }

    /** The example network's services, as its Mainframe at {@code host} would send them. */
    static NetworkServicesPayload of(final IHostAddress host) {
        final ProgramSpec spec = OsRegistry.getProgram(ENGINE);
        final EngineDef def = NetworkEngines.def(ENGINE);
        final List<String> capabilities = new ArrayList<>();
        if (def != null) {
            for (final EngineCapability capability : EngineCapability.values()) {
                if (def.offers(capability)) {
                    capabilities.add(capability.serializedName());
                }
            }
        }
        final NetworkServicesPayload.Engine engine = new NetworkServicesPayload.Engine(ENGINE.toString(),
                nameOf(ENGINE), ProgramVersions.of(ENGINE), vendorOf(ENGINE), HOST,
                NetworkServicesPayload.ENGINE_RUNNING, def == null ? "" : def.dialect(),
                spec == null ? 0 : spec.ramMb(), capabilities, ITEM_TYPES, SERVERS, UP_TICKS, PLANS_TODAY, IN_FLIGHT,
                (byte) EngineRole.ORCHESTRATOR.id(), "", "", false);
        final List<NetworkServicesPayload.EngineRow> installed = List.of(
                new NetworkServicesPayload.EngineRow(ENGINE.toString(), nameOf(ENGINE), vendorOf(ENGINE),
                        ProgramVersions.of(ENGINE), NetworkServicesPayload.ROW_ACTIVE),
                new NetworkServicesPayload.EngineRow(BESIDE.toString(), nameOf(BESIDE), vendorOf(BESIDE),
                        ProgramVersions.of(BESIDE), NetworkServicesPayload.ROW_INSTALLED));
        final List<NetworkServicesPayload.SubframeRow> subframes = List.of(
                new NetworkServicesPayload.SubframeRow("MF-71d0", nameOf(ENGINE), nameOf(ENGINE),
                        NetworkServicesPayload.SUBFRAME_LENDS, 640L, 2),
                new NetworkServicesPayload.SubframeRow("MF-a04e", nameOf(ENGINE), nameOf(ENGINE),
                        NetworkServicesPayload.SUBFRAME_LENDS, 480L, 1));
        final List<NetworkServicesPayload.ServiceRow> services = List.of(
                service(Programs.AUTOMATION_ENGINE, NetworkServicesPayload.SERVICE_RUNNING),
                service(Programs.MIRROR_SERVER, NetworkServicesPayload.SERVICE_ABSENT));
        return new NetworkServicesPayload(host, engine, installed, subframes, services,
                NetworkServicesPayload.Replacement.NONE);
    }

    private static NetworkServicesPayload.ServiceRow service(final ResourceLocation program, final byte state) {
        return new NetworkServicesPayload.ServiceRow(program.toString(), nameOf(program), vendorOf(program),
                ProgramVersions.of(program), state);
    }

    private static String nameOf(final ResourceLocation program) {
        final ProgramSpec spec = OsRegistry.getProgram(program);
        return spec == null ? program.toString() : spec.displayName();
    }

    private static String vendorOf(final ResourceLocation program) {
        final ProgramSpec spec = OsRegistry.getProgram(program);
        return spec == null || spec.house().bundled() ? "" : spec.house().name();
    }
}
