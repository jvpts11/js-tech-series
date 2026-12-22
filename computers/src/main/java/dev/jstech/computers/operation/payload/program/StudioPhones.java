/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.PortableItems;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.audio.SongFiles;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.EmulatedHandset;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.program.StudioPhonesPayload.Phone;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.app.AppInstalls;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.portable.app.AppRuns;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * Virtual Studio and its player's portables, on the server (computers/docs/design/sigma.md): the ones on the
 * computer's network it can send an app to, the model its emulator stands in for, and an app it built installed on
 * one of them over the Wi-Fi and opened there. A studio only ever reaches the portables of whoever uses it.
 */
@TextHolder
public final class StudioPhones {

    /* The portable and the network's short id. */
    static final TextKey DEPLOYED = TextKey.of("jsc.studio.phone.deployed", "Deploy: sent to %s over Wi-Fi %s");
    static final TextKey STARTED = TextKey.of("jsc.studio.phone.started", "Run: %s started on the device");
    static final TextKey INSTALLED = TextKey.of("jsc.studio.phone.installed",
            "Run: %s is installed; the device is not with you to open it on");
    static final TextKey FAILED = TextKey.of("jsc.studio.phone.failed", "Deploy: %s");
    static final TextKey NO_DEVICE = TextKey.of("jsc.studio.phone.no_device",
            "the device is not on this computer's network");
    static final TextKey NO_PACKAGE = TextKey.of("jsc.studio.phone.no_package", "the package is not there to send");

    private StudioPhones() {
    }

    /** Registers the payloads. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, StudioPhonePayload.TYPE, StudioPhonePayload.STREAM_CODEC,
                ComputerAccess.machineOrSession(StudioPhonePayload::hostPos), StudioPhones::handle);
        registrar.playToClient(StudioPhonesPayload.TYPE, StudioPhonesPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> IStudioPhonesSink.Holder.accept(payload)));
    }

    /** Does what a studio asked. */
    public static void handle(final StudioPhonePayload payload, final ServerPlayer player, final ServerLevel level) {
        switch (payload.action()) {
            case DEVICES -> {
                final MobileFamily family = familyOf(payload.named());
                PacketDistributor.sendToPlayer(player, new StudioPhonesPayload(payload.hostPos(), family == null
                        ? List.of() : phones(player, level, payload.hostPos(), family), List.of(), false));
            }
            case EMULATE -> {
                final EmulatedHandset handset = handsetOf(level, payload.hostPos());
                final PortableModel model = PortableModel.byName(payload.named());
                if (handset != null && model != null) {
                    handset.become(model);
                }
            }
            case DEPLOY -> deploy(payload, player, level);
            case END -> end(payload, level);
        }
    }

    /** {@code player}'s portables of {@code family} on the network of the computer at {@code host}. */
    public static List<Phone> phones(final ServerPlayer player, final ServerLevel level, final IHostAddress host,
                                     final MobileFamily family) {
        final NetworkUuid network = Hosts.at(level, host) instanceof IOsHost computer ? computer.networkUuid() : null;
        final List<Phone> out = new ArrayList<>();
        for (final PortableLinks.Joined joined : network == null ? List.<PortableLinks.Joined>of()
                : PortableLinks.on(level, network)) {
            final PortableState state = PortableDevices.get(level.getServer()).find(joined.device());
            if (state != null && state.belongsTo(player.getUUID()) && joined.model().system().family() == family
                    && out.size() < StudioPhonesPayload.MOST_PHONES) {
                out.add(new Phone(joined.device(), joined.model()));
            }
        }
        return out;
    }

    /* Ends the emulator's app, which its studio does itself: nobody went to the Task Manager for it. */
    private static void end(final StudioPhonePayload payload, final ServerLevel level) {
        final OptionalInt program = numberOf(payload.named());
        if (program.isPresent() && Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity computer
                && computer.programs().stop(program.getAsInt())) {
            computer.setChanged();
        }
    }

    private static OptionalInt numberOf(final String said) {
        try {
            return OptionalInt.of(Integer.parseInt(said));
        } catch (final NumberFormatException none) {
            return OptionalInt.empty();
        }
    }

    /* Installs the package on the portable and opens it there; says how each went. */
    private static void deploy(final StudioPhonePayload payload, final ServerPlayer player, final ServerLevel level) {
        final Optional<AppPackage> app = Hosts.at(level, payload.hostPos()) instanceof IOsHost computer
                ? SongFiles.content(level, computer, payload.path()).flatMap(AppPackage::read) : Optional.empty();
        final List<Phone> phones = app.isEmpty() ? List.of()
                : phones(player, level, payload.hostPos(), app.get().family());
        final Phone to = phones.stream().filter(phone -> phone.id().toString().equals(payload.named())).findFirst()
                .orElse(null);
        if (app.isEmpty() || to == null) {
            answer(player, payload, phones, List.of(FAILED.with((app.isEmpty() ? NO_PACKAGE : NO_DEVICE).text())),
                    true);
            return;
        }
        final UUID device = to.id();
        final PortableState state = PortableDevices.get(level.getServer()).of(device, to.model());
        final Text refused = AppInstalls.fromStudio(level, device, state, app.get());
        if (!refused.isEmpty()) {
            answer(player, payload, phones, List.of(FAILED.with(refused)), true);
            return;
        }
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        final List<Text> said = new ArrayList<>();
        said.add(DEPLOYED.with(GameText.of(PortableItems.item(to.model()).getDescription()),
                joined == null ? "" : ShortId.of(joined.network().asString())));
        final boolean opened = AppRuns.launch(player, level, device, state, app.get().id());
        said.add((opened ? STARTED : INSTALLED).with(app.get().facts().title()));
        if (opened) {
            JscEvents.award(player, JscEvents.PHONE_APP_RUN);
        }
        answer(player, payload, phones, said, false);
    }

    private static void answer(final ServerPlayer player, final StudioPhonePayload payload, final List<Phone> phones,
                               final List<Text> said, final boolean failed) {
        PacketDistributor.sendToPlayer(player, new StudioPhonesPayload(payload.hostPos(), phones, said, failed));
    }

    @Nullable
    private static EmulatedHandset handsetOf(final ServerLevel level, final IHostAddress host) {
        final MachineServices services = Hosts.at(level, host) instanceof IOsHost machine ? machine.services() : null;
        return services == null ? null : services.handset();
    }

    @Nullable
    private static MobileFamily familyOf(final String name) {
        for (final MobileFamily family : MobileFamily.values()) {
            if (family.serializedName().equals(name)) {
                return family;
            }
        }
        return null;
    }
}
