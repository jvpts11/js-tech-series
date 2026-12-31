/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.audio.SoundOutput;
import dev.jstech.computers.notebook.PowerMode;
import dev.jstech.computers.os.QuincePartitions;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.ZoneDef;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * A machine's settings as its save keeps them, under the one compound they are written to.
 */
final class SettingsStorage {

    private static final String KEY = "Settings";

    private SettingsStorage() {
    }

    static void save(final ComputerSettings settings, final CompoundTag tag) {
        final CompoundTag s = new CompoundTag();
        s.putInt("Accent", settings.accent());
        s.putBoolean("Clock12h", settings.clock12h());
        s.putInt("GuiScale", settings.guiScale());
        s.putInt("Brightness", settings.brightness());
        s.putInt("Volume", settings.volume());
        s.putBoolean("Muted", settings.muted());
        s.putString("SoundOutput", settings.soundOutput().id());
        s.putString("SaveDrive", String.valueOf(settings.defaultSaveDrive()));
        s.putLong("DefaultPrinter", settings.defaultPrinter());
        if (!settings.session().isEmpty()) {
            s.putString("Session", settings.session());
        }
        if (!settings.guests().isEmpty()) {
            final ListTag guests = new ListTag();
            for (final GuestVm guest : settings.guests()) {
                final CompoundTag g = new CompoundTag();
                g.putString("Name", guest.name());
                g.putInt("Number", guest.number());
                g.putString("System", guest.systemId());
                g.putInt("Vcpus", guest.vcpus());
                g.putInt("MemoryMb", guest.memoryMb());
                g.putBoolean("Running", guest.running());
                g.putLong("Since", guest.since());
                guests.add(g);
            }
            s.put("Guests", guests);
        }
        if (!settings.zones().isEmpty()) {
            final ListTag zones = new ListTag();
            for (final ZoneDef zone : settings.zones()) {
                final CompoundTag z = new CompoundTag();
                z.putString("Name", zone.name());
                z.putInt("Number", zone.number());
                z.putString("State", zone.state().serializedName());
                z.putInt("Shares", zone.shares());
                z.putInt("CapMb", zone.capMb());
                zones.add(z);
            }
            s.put("Zones", zones);
        }
        // A package made before its cluster is applied is kept as well: any part of a cluster keeps the whole.
        if (!settings.clusterNodes().isEmpty() || !settings.clusterPackages().isEmpty()
                || !settings.clusterName().isEmpty()) {
            s.putString("ClusterName", settings.clusterName());
            s.put("ClusterNodes", strings(settings.clusterNodes()));
            s.put("ClusterPackages", strings(settings.clusterPackages()));
        }
        if (!settings.jumpStartSystem().isEmpty()) {
            s.putString("JumpStartSystem", settings.jumpStartSystem());
            s.put("JumpStartClients", strings(settings.jumpStartClients()));
        }
        if (!settings.allLines().isEmpty()) {
            final CompoundTag lines = new CompoundTag();
            settings.allLines().forEach((key, held) -> lines.put(key, strings(held)));
            s.put("Lines", lines);
        }
        s.putBoolean("RemovableAutoOpen", settings.removableAutoOpen());
        s.putBoolean("Autopilot", settings.autopilot());
        s.putBoolean("RemoteAllowed", settings.remoteAllowed());
        s.putBoolean("CronEnabled", settings.cronEnabled());
        s.putBoolean("XenodmEnabled", settings.xenodmEnabled());
        s.putInt("SetsLeftOut", settings.setsLeftOut());
        s.putInt("PatchesInstalled", settings.patchesInstalled());
        if (!settings.daemonsEnabled().isEmpty()) {
            s.put("DaemonsEnabled", strings(settings.daemonsEnabled()));
        }
        s.putBoolean("TaskbarCentered", settings.taskbarCentered());
        s.putBoolean("DarkMode", settings.darkMode());
        s.putString("PowerMode", settings.powerMode().id());
        if (!settings.effectsOff().isEmpty()) {
            s.put("EffectsOff", strings(new ArrayList<>(settings.effectsOff())));
        }
        s.putInt("EffectSpeed", settings.effectSpeed());
        // Always written, even empty: a machine whose player unpinned everything must not get the default back.
        s.put("Pinned", strings(settings.pinned()));
        s.putBoolean("PinsChosen", settings.pinsChosen());
        // Always written too: a Start the player emptied stays empty.
        s.put("StartTiles", strings(settings.startTiles().encoded()));
        saveStartUse(settings.startUse(), s);
        if (!settings.favourites().isEmpty()) {
            s.put("Favourites", strings(settings.favourites()));
        }
        if (!settings.starredFiles().encoded().isEmpty()) {
            s.put("StarredFiles", strings(settings.starredFiles().encoded()));
        }
        if (!settings.shares().isEmpty()) {
            final ListTag shares = new ListTag();
            for (final ComputerSettings.Share share : settings.shares()) {
                final CompoundTag each = new CompoundTag();
                each.putString("Name", share.name());
                each.putString("Path", share.path());
                each.putBoolean("Write", share.writable());
                shares.add(each);
            }
            s.put("Shares", shares);
        }
        if (!settings.recipeChoices().isEmpty()) {
            final CompoundTag choices = new CompoundTag();
            settings.recipeChoices().forEach(choices::putInt);
            s.put("RecipeChoices", choices);
        }
        if (!settings.partitions().isEmpty()) {
            final CompoundTag blocks = new CompoundTag();
            settings.partitions().forEach((program, block) ->
                    blocks.putIntArray(program, new int[] {block.minimumMb(), block.preferredMb()}));
            s.put("Partitions", blocks);
        }
        if (!settings.themePreset().isEmpty()) {
            s.putString("Theme", settings.themePreset());
        }
        if (!settings.defaultApps().isEmpty()) {
            final CompoundTag apps = new CompoundTag();
            settings.defaultApps().forEach(apps::putString);
            s.put("DefaultApps", apps);
        }
        if (!settings.driveLetters().isEmpty()) {
            final CompoundTag letters = new CompoundTag();
            settings.driveLetters().forEach(letters::putString);
            s.put("DriveLetters", letters);
        }
        if (!settings.variables().isEmpty()) {
            final CompoundTag named = new CompoundTag();
            settings.variables().forEach(named::putString);
            s.put("Variables", named);
        }
        tag.put(KEY, s);
    }

    static void load(final ComputerSettings settings, final CompoundTag tag) {
        final CompoundTag s = tag.getCompound(KEY);
        settings.setAccent(s.getInt("Accent"));
        settings.setClock12h(s.getBoolean("Clock12h"));
        settings.setGuiScale(s.getInt("GuiScale"));
        settings.setBrightness(s.contains("Brightness") ? s.getInt("Brightness") : 100);
        settings.setVolume(s.contains("Volume") ? s.getInt("Volume") : 100);
        settings.setMuted(s.getBoolean("Muted"));
        settings.setSoundOutput(SoundOutput.byId(s.getString("SoundOutput")));
        final String saveDrive = s.getString("SaveDrive");
        // A tag without the keys below is a blank disk, which starts from the defaults rather than inheriting
        // what the disk read before it had set.
        settings.setDefaultSaveDrive(saveDrive.isEmpty() ? 'C' : saveDrive.charAt(0));
        settings.setDefaultPrinter(s.getLong("DefaultPrinter"));
        settings.setSession(s.getString("Session"));
        final List<GuestVm> guests = new ArrayList<>();
        final ListTag held = s.getList("Guests", Tag.TAG_COMPOUND);
        for (int i = 0; i < held.size(); i++) {
            final CompoundTag g = held.getCompound(i);
            guests.add(new GuestVm(g.getString("Name"), g.getInt("Number"), g.getString("System"), g.getInt("Vcpus"),
                    g.getInt("MemoryMb"), g.getBoolean("Running"), g.getLong("Since")));
        }
        settings.setGuests(guests);
        final List<ZoneDef> zones = new ArrayList<>();
        final ListTag zoneTags = s.getList("Zones", Tag.TAG_COMPOUND);
        for (int i = 0; i < zoneTags.size(); i++) {
            final CompoundTag z = zoneTags.getCompound(i);
            zones.add(new ZoneDef(z.getString("Name"), z.getInt("Number"), ZoneDef.State.byId(z.getString("State")),
                    z.getInt("Shares"), z.getInt("CapMb")));
        }
        settings.setZones(zones);
        settings.setJumpStartSystem(s.getString("JumpStartSystem"));
        final List<String> clients = new ArrayList<>();
        final ListTag clientTags = s.getList("JumpStartClients", Tag.TAG_STRING);
        for (int i = 0; i < clientTags.size(); i++) {
            clients.add(clientTags.getString(i));
        }
        settings.setJumpStartClients(clients);
        settings.setClusterName(s.getString("ClusterName"));
        settings.setClusterNodes(strings(s.getList("ClusterNodes", Tag.TAG_STRING)));
        settings.setClusterPackages(strings(s.getList("ClusterPackages", Tag.TAG_STRING)));
        final CompoundTag lines = s.getCompound("Lines");
        for (final String kept : settings.allLines().keySet()) {
            settings.setLines(kept, List.of());
        }
        for (final String key : lines.getAllKeys()) {
            settings.setLines(key, strings(lines.getList(key, Tag.TAG_STRING)));
        }
        settings.setRemovableAutoOpen(!s.contains("RemovableAutoOpen") || s.getBoolean("RemovableAutoOpen"));
        settings.setAutopilot(!s.contains("Autopilot") || s.getBoolean("Autopilot"));
        settings.setRemoteAllowed(!s.contains("RemoteAllowed") || s.getBoolean("RemoteAllowed"));
        settings.setCronEnabled(!s.contains("CronEnabled") || s.getBoolean("CronEnabled"));
        settings.setXenodmEnabled(s.getBoolean("XenodmEnabled"));
        settings.setSetsLeftOut(s.getInt("SetsLeftOut"));
        settings.setPatchesInstalled(s.getInt("PatchesInstalled"));
        settings.setDaemonsEnabled(strings(s.getList("DaemonsEnabled", Tag.TAG_STRING)));
        settings.setTaskbarCentered(!s.contains("TaskbarCentered") || s.getBoolean("TaskbarCentered"));
        settings.setDarkMode(s.getBoolean("DarkMode"));
        final PowerMode power = PowerMode.of(s.getString("PowerMode"));
        settings.setPowerMode(power == null ? PowerMode.BALANCED : power);
        settings.setEffectsOff(strings(s.getList("EffectsOff", Tag.TAG_STRING)));
        settings.setEffectSpeed(s.contains("EffectSpeed") ? s.getInt("EffectSpeed")
                : ComputerSettings.EFFECT_SPEED_NORMAL);
        if (s.contains("Pinned")) {
            settings.setPinned(strings(s.getList("Pinned", Tag.TAG_STRING)));
        } else {
            settings.setPinned(List.of(ComputerSettings.DEFAULT_PINNED));
        }
        // A machine from before this was kept whose row is not the one it came with had it changed by somebody.
        settings.setPinsChosen(s.getBoolean("PinsChosen")
                || !settings.pinned().equals(List.of(ComputerSettings.DEFAULT_PINNED)));
        if (s.contains("StartTiles")) {
            settings.startTiles().setEncoded(strings(s.getList("StartTiles", Tag.TAG_STRING)));
        } else {
            settings.startTiles().restoreDefaults();
        }
        loadStartUse(settings.startUse(), s);
        settings.setFavourites(strings(s.getList("Favourites", Tag.TAG_STRING)));
        settings.starredFiles().setEncoded(strings(s.getList("StarredFiles", Tag.TAG_STRING)));
        final List<ComputerSettings.Share> shares = new ArrayList<>();
        final ListTag sharesTag = s.getList("Shares", Tag.TAG_COMPOUND);
        for (int i = 0; i < sharesTag.size(); i++) {
            final CompoundTag each = sharesTag.getCompound(i);
            shares.add(new ComputerSettings.Share(each.getString("Name"), each.getString("Path"),
                    each.getBoolean("Write")));
        }
        settings.setShares(shares);
        final Map<String, Integer> choices = new LinkedHashMap<>();
        final CompoundTag choicesTag = s.getCompound("RecipeChoices");
        for (final String key : choicesTag.getAllKeys()) {
            choices.put(key, choicesTag.getInt(key));
        }
        settings.putRecipeChoices(choices);
        final Map<String, QuincePartitions.Partition> blocks = new LinkedHashMap<>();
        final CompoundTag blocksTag = s.getCompound("Partitions");
        for (final String program : blocksTag.getAllKeys()) {
            final int[] sizes = blocksTag.getIntArray(program);
            if (sizes.length == 2) {
                blocks.put(program, new QuincePartitions.Partition(sizes[0], sizes[1]));
            }
        }
        settings.putPartitions(blocks);
        settings.setThemePreset(s.getString("Theme"));
        settings.putDefaultApps(texts(s.getCompound("DefaultApps")));
        settings.putDriveLetters(texts(s.getCompound("DriveLetters")));
        settings.putVariables(texts(s.getCompound("Variables")));
    }

    /* What the Start menu learned: the programs still new, and each person's starts and recent files. */
    private static void saveStartUse(final StartUse use, final CompoundTag s) {
        if (!use.unopened().isEmpty()) {
            s.put("StartNew", strings(use.unopened()));
        }
        final ListTag people = new ListTag();
        for (final UUID who : use.known()) {
            final CompoundTag person = new CompoundTag();
            person.putUUID("Who", who);
            final CompoundTag started = new CompoundTag();
            use.startedBy(who).forEach(started::putInt);
            person.put("Started", started);
            person.put("Recent", strings(use.recentOf(who)));
            people.add(person);
        }
        if (!people.isEmpty()) {
            s.put("StartUse", people);
        }
    }

    private static void loadStartUse(final StartUse use, final CompoundTag s) {
        use.restoreUnopened(strings(s.getList("StartNew", Tag.TAG_STRING)));
        for (final Tag each : s.getList("StartUse", Tag.TAG_COMPOUND)) {
            if (!(each instanceof CompoundTag person) || !person.hasUUID("Who")) {
                continue;
            }
            final CompoundTag kept = person.getCompound("Started");
            final Map<String, Integer> started = new LinkedHashMap<>();
            for (final String key : kept.getAllKeys()) {
                started.put(key, kept.getInt(key));
            }
            use.restore(person.getUUID("Who"), started, strings(person.getList("Recent", Tag.TAG_STRING)));
        }
    }

    private static ListTag strings(final List<String> values) {
        final ListTag list = new ListTag();
        for (final String value : values) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    private static List<String> strings(final ListTag list) {
        final List<String> out = new ArrayList<>();
        for (final Tag entry : list) {
            out.add(entry.getAsString());
        }
        return out;
    }

    private static Map<String, String> texts(final CompoundTag tag) {
        final Map<String, String> out = new LinkedHashMap<>();
        for (final String key : tag.getAllKeys()) {
            out.put(key, tag.getString(key));
        }
        return out;
    }
}
