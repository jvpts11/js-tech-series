/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableBattery;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableGallery;
import dev.jstech.computers.portable.PortableHandover;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableLink;
import dev.jstech.computers.portable.PortableMirrors;
import dev.jstech.computers.portable.PortableSongs;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** Answers what Your phone asks of the server (computers/docs/design/operating-systems.md). */
public final class YourPhones {

    private YourPhones() {
    }

    static void handle(final YourPhoneActPayload asked, final ServerPlayer player, final ServerLevel level) {
        if (asked.act() == YourPhoneActPayload.Act.LEAVE) {
            PortableMirrors.leave(player);
            return;
        }
        final UUID device = asked.device();
        final ItemStack stack = PortableMirrors.carried(player, device);
        Text note = Text.EMPTY;
        if (stack.getItem() instanceof PortableItem item && Portables.isOn(stack)
                && item.model().system().family() == MobileFamily.DROIDIX) {
            PortableMirrors.use(player, device);
            final PortableState state = PortableDevices.get(level.getServer()).of(device, item.model());
            if (asked.act() != YourPhoneActPayload.Act.ASK
                    && Hosts.at(level, asked.host()) instanceof IOsHost computer) {
                note = Portables.shut(stack, state) ? PortableHandover.LOCKED.text()
                        : done(asked, player, level, computer, state);
            }
        }
        tell(player, level, asked.host(), note);
    }

    /** The Droidix phones {@code player} carries, as Your phone shows them. */
    public static List<YourPhonePayload.Phone> of(final ServerPlayer player, final ServerLevel level) {
        final PortableDevices devices = PortableDevices.get(level.getServer());
        final List<YourPhonePayload.Phone> phones = new ArrayList<>();
        final List<ItemStack> carried = new ArrayList<>(player.getInventory().items);
        carried.addAll(player.getInventory().offhand);
        for (final ItemStack stack : carried) {
            final UUID device = Portables.id(stack);
            if (device == null || !(stack.getItem() instanceof PortableItem portable)
                    || portable.model().system().family() != MobileFamily.DROIDIX) {
                continue;
            }
            final PortableState state = devices.of(device, portable.model());
            final PortableLink link = stack.get(ComputingComponents.PORTABLE_LINK.get());
            final List<String> files = new ArrayList<>(state.songs().songs().stream().map(PortableSongs.Song::fileName)
                    .toList());
            files.addAll(state.own().downloads().keySet());
            // What a locked one keeps is nobody's to see until it is unlocked.
            phones.add(new YourPhonePayload.Phone(device, stack.getHoverName().getString(),
                    PortableBattery.percent(Portables.battery(stack, portable.model()),
                            PortableBattery.capacity(portable.model())),
                    link == null ? "" : link.shownName(), Portables.shut(stack, state) ? List.of() : files));
        }
        return phones;
    }

    private static void tell(final ServerPlayer player, final ServerLevel level, final IHostAddress host,
                             final Text note) {
        PacketDistributor.sendToPlayer(player, new YourPhonePayload(host, of(player, level), note));
    }

    /* Hands the phone a file of the computer, or keeps one of its pictures there; says what came of it. */
    private static Text done(final YourPhoneActPayload asked, final ServerPlayer player, final ServerLevel level,
                             final IOsHost computer, final PortableState state) {
        if (asked.act() == YourPhoneActPayload.Act.GIVE) {
            return PortableHandover.give(player, level, computer, asked.device(), state, asked.named());
        }
        final String name = computer instanceof IComputerTerminalHost machine ? machine.hostname()
                : computer.customName();
        return PortableGallery.keepOn(player, level, new PortableGallery.Named(computer, name), state,
                numberIn(asked.named()));
    }

    private static int numberIn(final String named) {
        try {
            return Integer.parseInt(named);
        } catch (final NumberFormatException none) {
            return -1;
        }
    }
}
