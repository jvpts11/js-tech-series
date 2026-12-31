/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.audio.MusicImports;
import dev.jstech.computers.audio.SongSources;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.portable.ContinuityPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.QuinceFamily;
import dev.jstech.computers.os.fs.RecordingFile;
import dev.jstech.computers.program.SoundfoundryState;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Quince's Continuity between a qPhone and a quinceOS computer (computers/docs/design/wireless.md): when its carrier
 * sits at the computer, the note left open on the phone is offered in the computer's Dock, to go on with in TextPad,
 * and the song the phone is playing moves to the computer's qTunes, from where it was. The shared clipboard is the
 * player's own, a qPhone's copy put on it by the phone.
 */
public final class Continuity {

    private Continuity() {
    }

    /** {@code player} sat at the computer at {@code host}: what their qPhone hands it, told them, if anything. */
    public static void sat(final ServerPlayer player, final ServerLevel level, final IHostAddress host,
                           final IOsHost computer) {
        final OsDef os = computer.installedOs();
        if (os == null || os.platform() != Platform.QUINCE || QuinceFamily.classic(os.familyRank())) {
            return;
        }
        final Carried phone = qPhoneOf(player);
        if (phone == null) {
            return;
        }
        final PortableNotebook.Note note = phone.state().notebook().open();
        final String song = computer instanceof AbstractComputerBlockEntity machine
                ? moveMusic(level, phone, machine) : "";
        final ContinuityPayload payload = new ContinuityPayload(host, phone.name(), note == null ? "" : note.title(),
                note == null ? "" : note.text(), song);
        if (payload.handsOver()) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    /*
     * The song the phone is playing, moved to the computer's qTunes from where it was: kept in its music folder when
     * it is not there yet, put on its list, played and the phone stopped. Its title, or empty when nothing moved.
     */
    private static String moveMusic(final ServerLevel level, final Carried phone,
                                    final AbstractComputerBlockEntity computer) {
        // Only to a computer that plays it aloud: moved to one with no sound card, the song would go silent.
        if (!computer.audioHost().audioDevice().samples()) {
            return "";
        }
        final PortableMusic.Position at = PortableMusic.position(level, phone.device(), phone.state());
        if (at == null || at.paused() || at.index() >= phone.state().songs().songs().size()) {
            return "";
        }
        final PortableSongs.Song song = phone.state().songs().songs().get(at.index());
        final RecordingFile file = song.file();
        if (file == null) {
            return "";
        }
        String path = SongSources.local(level, computer).get(file.media());
        if (path == null) {
            path = MusicImports.keepAt(level, computer, "", false, song.fileName(), file.media(), file.info()).path();
        }
        if (path.isEmpty()) {
            return "";
        }
        final SoundfoundryState list = computer.console().soundfoundry();
        int index = list.songs().indexOf(path);
        if (index < 0 && list.add(List.of(path)) > 0) {
            index = list.size() - 1;
        }
        if (index < 0) {
            return "";
        }
        PortableMusic.stop(level, phone.device());
        computer.musicPlayer().play(level, index);
        computer.musicPlayer().seek(level, at.millis());
        computer.setChanged();
        return file.info().tags().title().isEmpty() ? song.fileName() : file.info().tags().title();
    }

    /* The qPhone switched on in {@code player}'s inventory, the first found; null for none. */
    @Nullable
    private static Carried qPhoneOf(final ServerPlayer player) {
        final PortableDevices devices = PortableDevices.get(player.getServer());
        for (final ItemStack stack : player.getInventory().items) {
            if (!(stack.getItem() instanceof PortableItem item)
                    || item.model().system().family() != MobileFamily.QOS || !Portables.isOn(stack)) {
                continue;
            }
            final UUID id = Portables.id(stack);
            final PortableState state = id == null ? null : devices.find(id);
            if (state != null) {
                return new Carried(id, state, stack.getHoverName().getString());
            }
        }
        return null;
    }

    /** A qPhone in its carrier's inventory: its id, what it keeps and its name. */
    private record Carried(UUID device, PortableState state, String name) {
    }
}
