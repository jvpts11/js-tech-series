/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.client.os.ExplorerMarks.FolderMark;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.files.StarredFilesPayload;
import dev.jstech.computers.program.SettingKey;
import dev.jstech.computers.program.StarredFiles;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * An explorer's own places, which no folder on a disk is: This PC, with the person's folders, every drive the machine
 * letters with how full it is, and the network's stored items under the network locations; and Quick access, its
 * pinned and frequent folders over the files opened last. Drawn into the explorer's list well; what was drawn where is
 * handed back so a click finds it.
 */
@TextHolder
@PaletteHolder
final class ExplorerHome {

    /** This PC, as the explorer keys it. */
    static final String COMPUTER = "pc:";
    /** Quick access, as the explorer keys it. */
    static final String QUICK = "quick:";
    /** Frames 7's Libraries, as the explorer keys it. */
    static final String LIBRARIES_KEY = "libs:";

    static final TextKey FOLDERS = TextKey.of("jsc.explorer.home.folders", "Folders (%s)");
    static final TextKey DRIVES = TextKey.of("jsc.explorer.home.drives", "Devices and drives (%s)");
    static final TextKey NETWORK_LOCATIONS = TextKey.of("jsc.explorer.home.network_locations",
            "Network locations (%s)");
    static final TextKey FREQUENT = TextKey.of("jsc.explorer.home.frequent", "Frequent folders (%s)");
    static final TextKey RECENT = TextKey.of("jsc.explorer.home.recent", "Recent files (%s)");
    static final TextKey NAME_COLUMN = TextKey.of("jsc.explorer.home.name_column", "Name");
    static final TextKey LOCATION_COLUMN = TextKey.of("jsc.explorer.home.location_column", "Location");
    static final TextKey FREE_OF = TextKey.of("jsc.explorer.home.free_of", "%s free of %s");
    static final TextKey ZERO_BYTES = TextKey.of("jsc.explorer.home.zero_bytes", "0 bytes");
    static final TextKey STORAGE_ON = TextKey.of("jsc.explorer.home.storage_on", "Storage on %s");
    static final TextKey STORED_ITEMS = TextKey.of("jsc.explorer.home.stored_items", "The network's stored items");
    // Frames 11's headings, which count nothing, and what its Home says.
    static final TextKey HOME = TextKey.of("jsc.explorer.home.home", "Home");
    static final TextKey GALLERY = TextKey.of("jsc.explorer.home.gallery", "Gallery");
    static final TextKey DRIVES_PLAIN = TextKey.of("jsc.explorer.home.drives_plain", "Devices and drives");
    static final TextKey NETWORK_PLAIN = TextKey.of("jsc.explorer.home.network_plain", "Network locations");
    static final TextKey RECENT_PLAIN = TextKey.of("jsc.explorer.home.recent_plain", "Recent");
    static final TextKey FAVORITES = TextKey.of("jsc.explorer.home.favorites", "Favorites");
    static final TextKey FAVORITES_EMPTY = TextKey.of("jsc.explorer.home.favorites_empty",
            "After you've favorited some files, they'll show here.");
    static final TextKey STORED_LOCALLY = TextKey.of("jsc.explorer.home.stored_locally", "Stored locally");
    // Frames 7's Computer and Libraries.
    static final TextKey HARD_DISKS = TextKey.of("jsc.explorer.home.hard_disks", "Hard Disk Drives (%s)");
    static final TextKey REMOVABLE = TextKey.of("jsc.explorer.home.removable",
            "Devices with Removable Storage (%s)");
    static final TextKey NETWORK_LOCATION = TextKey.of("jsc.explorer.home.network_location", "Network Location (%s)");
    static final TextKey STORAGE_SHARE = TextKey.of("jsc.explorer.home.storage_share", "Storage (\\\\%s)");
    static final TextKey LIBRARIES = TextKey.of("jsc.explorer.home.libraries", "Libraries (%s)");
    static final TextKey LIBRARIES_PLACE = TextKey.of("jsc.explorer.home.libraries_place", "Libraries");
    static final TextKey FAVORITES_PLACE = TextKey.of("jsc.explorer.home.favorites_place", "Favorites");
    static final TextKey RECENT_PLACES = TextKey.of("jsc.explorer.home.recent_places", "Recent Places");
    static final TextKey COMPUTER_PLACE = TextKey.of("jsc.explorer.home.computer_place", "Computer");
    // Frames XP's and 95's My Computer.
    static final TextKey MY_COMPUTER = TextKey.of("jsc.explorer.home.my_computer", "My Computer");
    static final TextKey STORED_HERE = TextKey.of("jsc.explorer.home.stored_here", "Files Stored on This Computer");
    static final TextKey HARD_DISKS_PLAIN = TextKey.of("jsc.explorer.home.hard_disks_plain", "Hard Disk Drives");
    static final TextKey REMOVABLE_PLAIN = TextKey.of("jsc.explorer.home.removable_plain",
            "Devices with Removable Storage");
    static final TextKey NETWORK_DRIVES = TextKey.of("jsc.explorer.home.network_drives", "Network Drives");
    static final TextKey NETWORK_DRIVE = TextKey.of("jsc.explorer.home.network_drive", "Network Drive");
    static final TextKey NETWORK_DRIVE_NAME = TextKey.of("jsc.explorer.home.network_drive_name", "Storage on '%s'");
    /** Frames 95's Control Panel among My Computer's icons, which opens the settings. */
    static final String CONTROL_PANEL_KEY = "control:";
    // GNOME Files' Other Locations.
    static final TextKey OTHER_LOCATIONS = TextKey.of("jsc.explorer.home.other_locations", "Other Locations");
    static final TextKey ON_THIS_COMPUTER = TextKey.of("jsc.explorer.home.on_this_computer", "On This Computer");
    static final TextKey NETWORKS = TextKey.of("jsc.explorer.home.networks", "Networks");
    static final TextKey AVAILABLE_OF = TextKey.of("jsc.explorer.home.available_of", "%s / %s available");
    static final TextKey CONNECT_TO_SERVER = TextKey.of("jsc.explorer.home.connect_to_server", "Connect to Server");
    static final TextKey CONNECT = TextKey.of("jsc.explorer.home.connect", "Connect");
    static final TextKey SERVER_HINT = TextKey.of("jsc.explorer.home.server_hint", "Enter server address...");
    // Nemo's Computer, its free space over two lines.
    static final TextKey FREE_LINE = TextKey.of("jsc.explorer.home.free_line", "%s free");
    static final TextKey OF_LINE = TextKey.of("jsc.explorer.home.of_line", "of %s");
    /** GNOME Files' Other Locations, as the explorer keys it. */
    static final String OTHER_KEY = "other:";
    /** An eject control on Other Locations, its drive's key after it. */
    static final String EJECT = "eject:";
    /** The network's shared folders, as the explorer keys them. */
    static final String NET_KEY = "net:";

    /**
     * This PC's own colours, {@code jsc:app/explorer_home}: a drive's bar, and the same bar once the drive is nine
     * tenths full, which Explorer draws red.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/explorer_home",
            new Colours(0xFF26A0DA, 0xFFDA2626));
    /* The files opened last on each machine, newest first, and how often each folder was gone to. */
    private static final Map<IHostAddress, List<String>> RECENT_FILES = HostMemory.ofAll();
    private static final Map<IHostAddress, Map<String, Integer>> VISITS = HostMemory.ofAll();
    /* The files and folders starred on each machine, as it last said it keeps them. */
    private static final Map<IHostAddress, StarredFiles> STARRED = HostMemory.ofAll();
    private static final int MOST_RECENT = 8;
    private static final int MOST_FREQUENT = 6;
    private static final int HEADING_H = 12;
    private static final int TILE_H = 22;
    private static final int DRIVE_H = 30;
    private static final int RECENT_H = 12;
    private static final int ICON = 16;
    private static final int PAD = 4;
    /* The most columns folders stand in, the room a pinned one's pin takes, and a line of small words. */
    private static final int MOST_COLUMNS = 3;
    private static final int PIN_W = 9;
    private static final int HINT_H = 8;
    /* A drive's usage bar, its edge included: four pixels of fill, as This PC draws it. */
    private static final int BAR_H = 6;
    /* A recent file's picture, at the size its row has room for. */
    private static final float SMALL_ICON = 0.625F;
    /* One of Frames 95's big icons with its name under it. */
    private static final int BIG_CELL = 48;
    /* A row of Other Locations, with the room under it. */
    private static final int LOCATION_H = 22;
    /* One of Nemo's Computer icons, with its name, its bar and its two lines of free space. */
    private static final int NEMO_CELL_W = 70;
    private static final int NEMO_CELL_H = 54;

    private ExplorerHome() {
    }

    /**
     * One of a person's folders as a place shows it, or one of the files opened last.
     *
     * @param name  what it is called
     * @param path  where it is, as the explorer goes to it or opens it
     * @param mark  the picture on its folder: the desktop's, the downloads', and so on
     * @param where under which place it lives, as Quick access says it, or empty
     */
    record Folder(String name, String path, FolderMark mark, String where) {
    }

    /**
     * What a click on a place finds: a folder or a drive to go to, or a file to open.
     *
     * @param target where it goes, or the file it opens
     * @param file   whether it is a file rather than a place to go to
     */
    record Hit(int x, int y, int w, int h, String target, boolean file) {

        boolean contains(final double mx, final double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    /**
     * A place as it was drawn: where a click lands on it, and how tall all of it is, more than its well when there is
     * more to scroll to.
     */
    record Page(List<Hit> hits, int tall) {
    }

    /**
     * Forgets what was opened, visited and starred on every machine, as the player leaves a world: a computer
     * standing at the same place in the next one is another computer.
     */
    static void forgetAll() {
        RECENT_FILES.clear();
        VISITS.clear();
        STARRED.clear();
    }

    /** Remembers that a file was opened on the machine at {@code host}, for Quick access's recent files. */
    static void opened(final IHostAddress host, final String path) {
        final List<String> recent = RECENT_FILES.computeIfAbsent(host, any -> new ArrayList<>());
        recent.remove(path);
        recent.addFirst(path);
        while (recent.size() > MOST_RECENT) {
            recent.removeLast();
        }
    }

    /** Takes in what the machine at a payload's address keeps starred. */
    static void accept(final StarredFilesPayload payload) {
        starredOn(payload.host()).setEncoded(payload.starred());
    }

    /** Stars or unstars a file or a folder on the machine at {@code host}, which keeps it, as GNOME Files does. */
    static void star(final IHostAddress host, final String path, final boolean on, final boolean folder) {
        final String encoded = StarredFiles.encode(path, folder);
        if (on) {
            starredOn(host).star(encoded);
        } else {
            starredOn(host).unstar(path);
        }
        PacketDistributor.sendToServer(on ? new SetSettingPayload(host, SettingKey.STAR.key(), encoded)
                : new SetSettingPayload(host, SettingKey.UNSTAR.key(), path));
    }

    /** The starred folders on that machine, the rest of what it starred being files. */
    static Set<String> starredFolders(final IHostAddress host) {
        final Set<String> folders = new HashSet<>();
        for (final String each : starredOn(host).encoded()) {
            if (StarredFiles.folder(each)) {
                folders.add(StarredFiles.path(each));
            }
        }
        return folders;
    }

    /** Whether that file or folder is starred on that machine. */
    static boolean isStarred(final IHostAddress host, final String path) {
        return starred(host).contains(path);
    }

    /** The files and folders starred on that machine, in the order they were starred. */
    static List<String> starred(final IHostAddress host) {
        return starredOn(host).encoded().stream().map(StarredFiles::path).toList();
    }

    /**
     * GNOME Files' Starred: each starred file and folder with its name and where it lives, and the star that marks it
     * at the row's end.
     */
    static Page drawStarred(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                            final int w, final int h, final List<Folder> starred, final Set<String> folders,
                            final String chosen, final IconSet icons) {
        final List<Hit> hits = new ArrayList<>();
        Draw.pushScissor(g, x, y, x + w, y + h);
        Draw.text(g, font, GameText.resolve(NAME_COLUMN), x + PAD + 14, y + 3, skin.dim());
        Draw.text(g, font, GameText.resolve(LOCATION_COLUMN), x + w / 2, y + 3, skin.dim());
        int ty = y + HEADING_H + 2;
        for (final Folder file : starred) {
            final String path = file.path();
            if (path.equals(chosen)) {
                g.fill(x + PAD, ty, x + w - PAD, ty + RECENT_H, skin.listSelect());
            }
            final String name = file.name();
            final boolean folder = folders.contains(path);
            g.pose().pushPose();
            g.pose().translate(x + PAD + 2, ty + 1, 0);
            g.pose().scale(SMALL_ICON, SMALL_ICON, 1F);
            FileIcons.draw(g, 0, 0, FileIcons.kindOfPath(path, folder), icons.name());
            g.pose().popPose();
            Draw.text(g, font, Texts.clip(font, name, w / 2 - 20), x + PAD + 14, ty + 2, skin.text());
            Draw.text(g, font, Texts.clip(font, file.where(), w / 2 - 24), x + w / 2, ty + 2, skin.dim());
            drawStar(g, x + w - PAD - 9, ty + 2, skin.accent());
            // A starred folder is gone into, a starred file opened.
            hits.add(new Hit(x + PAD, ty, w - PAD * 2, RECENT_H, path, !folder));
            ty += RECENT_H;
        }
        Draw.popScissor(g);
        return new Page(hits, ty - y);
    }

    /* A star, seven pixels across: its point, its arms and its two feet. */
    private static void drawStar(final GuiGraphics g, final int x, final int y, final int colour) {
        g.fill(x + 3, y, x + 4, y + 2, colour);
        g.fill(x, y + 2, x + 7, y + 4, colour);
        g.fill(x + 1, y + 4, x + 6, y + 5, colour);
        g.fill(x + 1, y + 5, x + 3, y + 7, colour);
        g.fill(x + 4, y + 5, x + 6, y + 7, colour);
    }

    /** Remembers that a folder was gone to on the machine at {@code host}, for Quick access's frequent folders. */
    static void visited(final IHostAddress host, final String path) {
        if (!path.isEmpty() && !path.endsWith(":")) {
            VISITS.computeIfAbsent(host, any -> new LinkedHashMap<>()).merge(path, 1, Integer::sum);
        }
    }

    /** The files opened last on that machine, newest first. */
    static List<String> recentFiles(final IHostAddress host) {
        return List.copyOf(RECENT_FILES.getOrDefault(host, List.of()));
    }

    /** The folders gone to most on that machine, beyond those pinned, most first. */
    static List<String> frequentFolders(final IHostAddress host, final List<String> pinned) {
        final List<Map.Entry<String, Integer>> visits = new ArrayList<>(
                VISITS.getOrDefault(host, Map.of()).entrySet());
        visits.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        final List<String> out = new ArrayList<>();
        for (final Map.Entry<String, Integer> visit : visits) {
            if (!pinned.contains(visit.getKey()) && out.size() + pinned.size() < MOST_FREQUENT) {
                out.add(visit.getKey());
            }
        }
        return out;
    }

    /**
     * Draws This PC into the well at {@code (x, y)}: the folders three to a row, the drives two to a row with how full
     * each is, then the network's storage. Hands back where each was drawn.
     */
    static Page drawComputer(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                             final int w, final int h, final List<Folder> folders,
                             final List<DiskFilesPayload.WireVolume> drives, final String networkName,
                             final String chosen, final IconSet icons, final Form form) {
        if (form == Form.XP || form == Form.NINETY_FIVE) {
            return downToTheLast(drawMyComputer(g, font, skin, x, y, w, h, folders, drives, networkName, chosen,
                    icons, form), y);
        }
        if (form == Form.NEMO) {
            return downToTheLast(drawNemoComputer(g, font, skin, x, y, w, h, drives, chosen), y);
        }
        final List<Hit> hits = new ArrayList<>();
        Draw.pushScissor(g, x, y, x + w, y + h);
        int ty = y + 2;
        // Frames 11's This PC and Frames 7's Computer are the drives alone: the folders are elsewhere.
        final List<Folder> shown = form == Form.TEN ? folders : List.of();
        if (!shown.isEmpty()) {
            ty = heading(g, font, skin, x, ty, w, GameText.resolve(FOLDERS.with(shown.size())));
        }
        final int columns = folderColumns(font, shown, w - PAD * 2, 0);
        final int folderW = (w - PAD * 2) / columns;
        for (int i = 0; i < shown.size(); i++) {
            final Folder folder = shown.get(i);
            final int fx = x + PAD + i % columns * folderW;
            final int fy = ty + i / columns * TILE_H;
            final boolean lit = folder.path().equals(chosen);
            if (lit) {
                g.fill(fx, fy, fx + folderW - 2, fy + TILE_H - 2, skin.listSelect());
            }
            FolderMark.draw(g, fx + 2, fy + 2, folder.mark(), icons);
            Draw.text(g, font, Texts.clip(font, folder.name(), folderW - ICON - 10), fx + ICON + 6, fy + 7,
                    skin.text());
            hits.add(new Hit(fx, fy, folderW - 2, TILE_H - 2, folder.path(), false));
        }
        ty += (shown.size() + columns - 1) / columns * TILE_H + (shown.isEmpty() ? 0 : 2);
        final int driveW = (w - PAD * 2) / 2;
        if (form == Form.SEVEN) {
            // Frames 7 groups the drives by kind: the hard disks, then what takes a removable medium.
            final List<DiskFilesPayload.WireVolume> fixed = new ArrayList<>();
            final List<DiskFilesPayload.WireVolume> removable = new ArrayList<>();
            for (final DiskFilesPayload.WireVolume drive : drives) {
                (drive.removable() ? removable : fixed).add(drive);
            }
            ty = heading(g, font, skin, x, ty, w, GameText.resolve(HARD_DISKS.with(fixed.size())));
            ty = drawDrives(g, font, skin, x, ty, driveW, fixed, chosen, hits);
            if (!removable.isEmpty()) {
                ty = heading(g, font, skin, x, ty, w, GameText.resolve(REMOVABLE.with(removable.size())));
                ty = drawDrives(g, font, skin, x, ty, driveW, removable, chosen, hits);
            }
        } else {
            ty = heading(g, font, skin, x, ty, w, GameText.resolve(form == Form.ELEVEN ? DRIVES_PLAIN.text()
                    : DRIVES.with(drives.size())));
            ty = drawDrives(g, font, skin, x, ty, driveW, drives, chosen, hits);
        }
        if (!networkName.isEmpty()) {
            ty = heading(g, font, skin, x, ty, w, GameText.resolve(switch (form) {
                case ELEVEN -> NETWORK_PLAIN.text();
                case SEVEN -> NETWORK_LOCATION.with(1);
                default -> NETWORK_LOCATIONS.with(1);
            }));
            final boolean lit = FilesApp.STORAGE_KEY.equals(chosen);
            if (lit) {
                g.fill(x + PAD, ty, x + PAD + driveW - 2, ty + DRIVE_H - 2, skin.listSelect());
            }
            ExplorerMarks.drawDrive(g, x + PAD + 2, ty + 5, DiskFilesPayload.WireVolume.NETWORK_ICON);
            final String storage = GameText.resolve(form == Form.SEVEN ? STORAGE_SHARE.with(networkName)
                    : STORAGE_ON.with(networkName));
            Draw.text(g, font, Texts.clip(font, storage, driveW - ICON - 14), x + PAD + ICON + 8, ty + 4, skin.text());
            Texts.small(g, font, GameText.resolve(STORED_ITEMS), x + PAD + ICON + 8, ty + 15, skin.dim());
            hits.add(new Hit(x + PAD, ty, driveW - 2, DRIVE_H - 2, FilesApp.STORAGE_KEY, false));
            ty += DRIVE_H;
        }
        Draw.popScissor(g);
        return new Page(hits, ty - y);
    }

    /*
     * My Computer as the older Frames drew it. Frames XP: Tiles in groups, the folders stored on the computer, the hard
     * disks, what takes a removable medium, and the network's drive, each with what kind it is under its name. Frames
     * 95: big icons in rows, the drives, the network's drive and the Control Panel, with nothing under them.
     */
    private static List<Hit> drawMyComputer(final GuiGraphics g, final Font font, final OsSkin skin, final int x,
                                            final int y, final int w, final int h, final List<Folder> folders,
                                            final List<DiskFilesPayload.WireVolume> drives,
                                            final String networkName, final String chosen, final IconSet icons,
                                            final Form form) {
        final List<Hit> hits = new ArrayList<>();
        Draw.pushScissor(g, x, y, x + w, y + h);
        final List<Place> fixed = new ArrayList<>();
        final List<Place> removable = new ArrayList<>();
        for (final DiskFilesPayload.WireVolume drive : drives) {
            final String name = drive.letter().isEmpty() ? GameText.resolve(drive.label())
                    : GameText.resolve(drive.label()) + " (" + drive.letter() + ":)";
            (drive.removable() ? removable : fixed).add(new Place(name, GameText.resolve(drive.removable()
                    ? FilesTexts.REMOVABLE_DRIVE : FilesTexts.LOCAL_DISK_KIND), drive.key(), drive.icon(), null));
        }
        final List<Place> network = networkName.isEmpty() ? List.of() : List.of(new Place(
                GameText.resolve(NETWORK_DRIVE_NAME.with(networkName)), GameText.resolve(NETWORK_DRIVE),
                FilesApp.STORAGE_KEY, DiskFilesPayload.WireVolume.NETWORK_ICON, null));
        if (form == Form.NINETY_FIVE) {
            final List<Place> all = new ArrayList<>(fixed);
            all.addAll(removable);
            all.addAll(network);
            all.add(new Place(GameText.resolve(FilesTexts.CONTROL_PANEL), "", CONTROL_PANEL_KEY, "", FolderMark.PLAIN));
            final int cell = BIG_CELL;
            final int perRow = Math.max(1, (w - PAD * 2) / cell);
            for (int i = 0; i < all.size(); i++) {
                final Place place = all.get(i);
                final int cx = x + PAD + i % perRow * cell;
                final int cy = y + PAD + i / perRow * (cell - 6);
                drawPlaceIcon(g, cx + (cell - ICON) / 2, cy + 2, place, icons);
                // The name whole, on two lines when one is not enough, as Frames 95's big icons broke theirs.
                final List<String> lines = twoLines(font, place.name(), cell - 2);
                final boolean lit = place.key().equals(chosen);
                for (int line = 0; line < lines.size(); line++) {
                    final String text = lines.get(line);
                    final int lx = cx + (cell - font.width(text)) / 2;
                    final int ly = cy + ICON + 4 + line * 9;
                    if (lit) {
                        g.fill(lx - 1, ly - 1, lx + font.width(text) + 1, ly + 9, skin.listSelect());
                    }
                    Draw.text(g, font, text, lx, ly, skin.listRowText(lit));
                }
                hits.add(new Hit(cx, cy, cell - 2, cell - 8, place.key(), false));
            }
            Draw.popScissor(g);
            return hits;
        }
        final List<Place> stored = new ArrayList<>();
        for (final Folder folder : folders) {
            stored.add(new Place(folder.name(), GameText.resolve(FileDialogTexts.FOLDER), folder.path(), "",
                    folder.mark()));
        }
        int ty = y + 2;
        ty = tiles(g, font, skin, x, ty, w, GameText.resolve(STORED_HERE), stored, chosen, icons, hits);
        ty = tiles(g, font, skin, x, ty, w, GameText.resolve(HARD_DISKS_PLAIN), fixed, chosen, icons, hits);
        ty = tiles(g, font, skin, x, ty, w, GameText.resolve(REMOVABLE_PLAIN), removable, chosen, icons, hits);
        tiles(g, font, skin, x, ty, w, GameText.resolve(NETWORK_DRIVES), network, chosen, icons, hits);
        Draw.popScissor(g);
        return hits;
    }

    /*
     * Nemo's Computer: the file system and every drive as icons in a row, each with its name, a bar of how full it is
     * and its free space over two lines under it, then the network.
     */
    private static List<Hit> drawNemoComputer(final GuiGraphics g, final Font font, final OsSkin skin, final int x,
                                              final int y, final int w, final int h,
                                              final List<DiskFilesPayload.WireVolume> drives, final String chosen) {
        final List<Hit> hits = new ArrayList<>();
        Draw.pushScissor(g, x, y, x + w, y + h);
        final int perRow = Math.max(1, (w - PAD * 2) / NEMO_CELL_W);
        final List<DiskFilesPayload.WireVolume> all = new ArrayList<>(drives);
        for (int i = 0; i <= all.size(); i++) {
            final boolean network = i == all.size();
            final DiskFilesPayload.WireVolume drive = network ? null : all.get(i);
            final String key = network ? NET_KEY : drive.key();
            final int cx = x + PAD + i % perRow * NEMO_CELL_W;
            final int cy = y + PAD + i / perRow * NEMO_CELL_H;
            if (key.equals(chosen)) {
                g.fill(cx, cy, cx + NEMO_CELL_W - 2, cy + NEMO_CELL_H - 4, skin.listSelect());
            }
            ExplorerMarks.drawDrive(g, cx + (NEMO_CELL_W - ICON) / 2, cy + 2,
                    network ? DiskFilesPayload.WireVolume.NETWORK_ICON : drive.icon());
            final String name = network ? GameText.resolve(FilesTexts.NETWORK) : key.isEmpty()
                    ? GameText.resolve(FilesTexts.FILE_SYSTEM) : GameText.resolve(drive.label());
            final String shown = Texts.clip(font, name, NEMO_CELL_W - 4);
            Draw.text(g, font, shown, cx + (NEMO_CELL_W - font.width(shown)) / 2, cy + ICON + 4, skin.text());
            if (!network && drive.totalMb() > 0L) {
                final int bx = cx + 6;
                final int bw = NEMO_CELL_W - 14;
                g.fill(bx, cy + ICON + 14, bx + bw, cy + ICON + 16, skin.edge());
                g.fill(bx, cy + ICON + 14, bx + (int) (bw * (drive.totalMb() - drive.freeMb()) / drive.totalMb()),
                        cy + ICON + 16, skin.accent());
                // Nemo breaks the caption over two lines rather than cutting it.
                final String free = GameText.resolve(FREE_LINE.with(DiskSpec.sizeLabel(drive.freeMb())));
                final String of = GameText.resolve(OF_LINE.with(DiskSpec.sizeLabel(drive.totalMb())));
                Texts.small(g, font, free, cx + (NEMO_CELL_W - Texts.smallWidth(font, free)) / 2, cy + ICON + 18,
                        skin.dim());
                Texts.small(g, font, of, cx + (NEMO_CELL_W - Texts.smallWidth(font, of)) / 2, cy + ICON + 25,
                        skin.dim());
            }
            hits.add(new Hit(cx, cy, NEMO_CELL_W - 2, NEMO_CELL_H - 4, key, false));
        }
        Draw.popScissor(g);
        return hits;
    }

    /* A group of Frames XP's Tiles: its heading over a fading rule, then its tiles two to a row. */
    private static int tiles(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int top,
                             final int w, final String heading, final List<Place> places, final String chosen,
                             final IconSet icons, final List<Hit> hits) {
        if (places.isEmpty()) {
            return top;
        }
        Draw.text(g, font, heading, x + PAD, top + 1, skin.text());
        g.fill(x + PAD, top + 10, x + w - PAD * 4, top + 11, skin.accent());
        int ty = top + HEADING_H + 1;
        final int tileW = (w - PAD * 2) / 2;
        for (int i = 0; i < places.size(); i++) {
            final Place place = places.get(i);
            final int tx = x + PAD + i % 2 * tileW;
            final int tyy = ty + i / 2 * TILE_H;
            final boolean lit = place.key().equals(chosen);
            drawPlaceIcon(g, tx + 1, tyy + 2, place, icons);
            final String name = Texts.clip(font, place.name(), tileW - ICON - 8);
            if (lit) {
                g.fill(tx + ICON + 3, tyy + 1, tx + ICON + 5 + font.width(name), tyy + 10, skin.listSelect());
            }
            Draw.text(g, font, name, tx + ICON + 4, tyy + 2, skin.listRowText(lit));
            Texts.small(g, font, Texts.clip(font, place.kind(), tileW - ICON - 8), tx + ICON + 4, tyy + 12,
                    skin.dim());
            hits.add(new Hit(tx, tyy, tileW - 2, TILE_H - 2, place.key(), false));
        }
        ty += (places.size() + 1) / 2 * TILE_H + 2;
        return ty;
    }

    /* A place's picture: a folder with its mark, or a drive as the kind of drive it is. */
    /* A name in two lines of {@code width} at most, broken between words; the second cut short when it must be. */
    private static List<String> twoLines(final Font font, final String name, final int width) {
        if (font.width(name) <= width) {
            return List.of(name);
        }
        int split = -1;
        for (int i = name.indexOf(' '); i > 0 && font.width(name.substring(0, i)) <= width;
                i = name.indexOf(' ', i + 1)) {
            split = i;
        }
        if (split < 0) {
            return List.of(Texts.clip(font, name, width));
        }
        return List.of(name.substring(0, split), Texts.clip(font, name.substring(split + 1), width));
    }

    private static void drawPlaceIcon(final GuiGraphics g, final int x, final int y, final Place place,
                                      final IconSet icons) {
        // The Control Panel wears the settings' own picture, as Frames 95's did, not a folder's.
        if (place.key().equals(CONTROL_PANEL_KEY)) {
            SkinSprites.draw(g, SkinSprites.find("program", "settings", "frames_95", icons.name()), x, y, ICON, ICON,
                    FileIcons.SIZE);
            return;
        }
        if (place.mark() != null) {
            FolderMark.draw(g, x, y, place.mark(), icons);
        } else {
            ExplorerMarks.drawDrive(g, x, y, place.icon());
        }
    }

    /* A folder or a drive as My Computer shows it: its name, its kind, where it goes, and its picture. */
    private record Place(String name, String kind, String key, String icon, @Nullable FolderMark mark) {
    }

    /**
     * Draws GNOME Files' Other Locations: On This Computer, the computer's own disk and every drive, each with a bar of
     * how full it is and how much is available, an eject on what can be taken out; then Networks, the network's
     * storage and its shared folders. An eject is handed back as a place keyed {@link #EJECT} and the drive's key.
     */
    static List<Hit> drawOtherLocations(final GuiGraphics g, final Font font, final OsSkin skin, final int x,
                                        final int y, final int w, final int h, final String computerName,
                                        final long diskMb, final long freeMb,
                                        final List<DiskFilesPayload.WireVolume> drives, final String networkName,
                                        final String chosen) {
        final List<Hit> hits = new ArrayList<>();
        Draw.pushScissor(g, x, y, x + w, y + h);
        int ty = y + 4;
        Draw.text(g, font, GameText.resolve(ON_THIS_COMPUTER), x + PAD + 2, ty, skin.dim());
        ty += HEADING_H;
        ty = location(g, font, skin, x, ty, w, computerName, DiskFilesPayload.WireVolume.SYSTEM, diskMb, freeMb,
                "", false, chosen, hits);
        for (final DiskFilesPayload.WireVolume drive : drives) {
            ty = location(g, font, skin, x, ty, w, GameText.resolve(drive.label()), drive.icon(), drive.totalMb(),
                    drive.freeMb(), drive.key(), drive.removable(), chosen, hits);
        }
        ty += 4;
        Draw.text(g, font, GameText.resolve(NETWORKS), x + PAD + 2, ty, skin.dim());
        ty += HEADING_H;
        if (!networkName.isEmpty()) {
            ty = location(g, font, skin, x, ty, w, GameText.resolve(STORAGE_ON.with(networkName)),
                    DiskFilesPayload.WireVolume.NETWORK_ICON, 0L, 0L, FilesApp.STORAGE_KEY, false, chosen, hits);
        }
        location(g, font, skin, x, ty, w, GameText.resolve(FilesTexts.SHARED_FOLDERS),
                DiskFilesPayload.WireVolume.NETWORK_ICON, 0L, 0L, NET_KEY, false, chosen, hits);
        Draw.popScissor(g);
        return hits;
    }

    /* One row of Other Locations: the picture, the name, the bar and what is available, the eject at the right. */
    private static int location(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                                final int w, final String name, final String icon, final long totalMb,
                                final long freeMb, final String key, final boolean eject, final String chosen,
                                final List<Hit> hits) {
        final int rx = x + PAD;
        final int rw = w - PAD * 2;
        g.fill(rx, y, rx + rw, y + LOCATION_H - 2, key.equals(chosen) ? skin.listSelect() : skin.fieldBg());
        Draw.outline(g, rx, y, rw, LOCATION_H - 2, skin.edge());
        ExplorerMarks.drawDrive(g, rx + 3, y + (LOCATION_H - 2 - ICON) / 2, icon);
        Draw.text(g, font, Texts.clip(font, name, rw / 2 - ICON - 8), rx + ICON + 7, y + 3, skin.text());
        if (totalMb > 0L) {
            final int barW = Math.min(80, rw / 3);
            g.fill(rx + ICON + 7, y + 14, rx + ICON + 7 + barW, y + 16, skin.edge());
            g.fill(rx + ICON + 7, y + 14, rx + ICON + 7 + (int) (barW * (totalMb - freeMb) / totalMb), y + 16,
                    skin.accent());
            final String available = GameText.resolve(AVAILABLE_OF.with(DiskSpec.sizeLabel(freeMb),
                    DiskSpec.sizeLabel(totalMb)));
            Texts.small(g, font, available, rx + rw - Texts.smallWidth(font, available) - (eject ? 14 : 4), y + 7,
                    skin.dim());
        }
        if (eject) {
            final int ex = rx + rw - 10;
            final int ey = y + 6;
            g.fill(ex + 2, ey, ex + 4, ey + 1, skin.dim());
            g.fill(ex + 1, ey + 1, ex + 5, ey + 2, skin.dim());
            g.fill(ex, ey + 2, ex + 6, ey + 3, skin.dim());
            g.fill(ex, ey + 4, ex + 6, ey + 5, skin.dim());
            hits.add(new Hit(ex - 2, y, 10, LOCATION_H - 2, EJECT + key, false));
        }
        hits.add(new Hit(rx, y, rw - (eject ? 12 : 0), LOCATION_H - 2, key, false));
        return y + LOCATION_H;
    }

    /**
     * Draws Frames 7's Libraries: the four libraries side by side, each a folder with its mark. Hands back where each
     * was drawn.
     */
    static Page drawLibraries(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                              final int w, final int h, final List<Folder> libraries, final String chosen,
                              final IconSet icons) {
        final List<Hit> hits = new ArrayList<>();
        Draw.pushScissor(g, x, y, x + w, y + h);
        final int ty = heading(g, font, skin, x, y + 2, w, GameText.resolve(LIBRARIES.with(libraries.size())));
        final int tileW = (w - PAD * 2) / 4;
        for (int i = 0; i < libraries.size(); i++) {
            final Folder library = libraries.get(i);
            final int fx = x + PAD + i % 4 * tileW;
            final int fy = ty + i / 4 * (TILE_H + 10);
            if (library.path().equals(chosen)) {
                g.fill(fx, fy, fx + tileW - 2, fy + TILE_H + 8, skin.listSelect());
            }
            FolderMark.draw(g, fx + (tileW - ICON) / 2, fy + 2, library.mark(), icons);
            final String name = Texts.clip(font, library.name(), tileW - 4);
            Draw.text(g, font, name, fx + (tileW - font.width(name)) / 2, fy + ICON + 6, skin.text());
            hits.add(new Hit(fx, fy, tileW - 2, TILE_H + 8, library.path(), false));
        }
        Draw.popScissor(g);
        return downToTheLast(hits, y);
    }

    /*
     * Draws drives two to a row from {@code top}, each with its name, the bar of how full it is and how much is free;
     * gives where the rows end.
     */
    private static int drawDrives(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int top,
                                  final int driveW, final List<DiskFilesPayload.WireVolume> drives, final String chosen,
                                  final List<Hit> hits) {
        final int ty = top;
        for (int i = 0; i < drives.size(); i++) {
            final DiskFilesPayload.WireVolume drive = drives.get(i);
            final int dx = x + PAD + i % 2 * driveW;
            final int dy = ty + i / 2 * DRIVE_H;
            final boolean lit = drive.key().equals(chosen);
            if (lit) {
                g.fill(dx, dy, dx + driveW - 2, dy + DRIVE_H - 2, skin.listSelect());
            }
            ExplorerMarks.drawDrive(g, dx + 2, dy + 5, drive.icon());
            final int textX = dx + ICON + 8;
            final int room = driveW - ICON - 14;
            final String name = drive.letter().isEmpty() ? GameText.resolve(drive.label())
                    : GameText.resolve(drive.label()) + " (" + drive.letter() + ":)";
            Draw.text(g, font, Texts.clip(font, name, room), textX, dy + 2, skin.text());
            if (drive.totalMb() > 0L) {
                final int barW = room - 4;
                g.fill(textX, dy + 12, textX + barW, dy + 12 + BAR_H, skin.edge());
                g.fill(textX + 1, dy + 13, textX + barW - 1, dy + 11 + BAR_H, skin.panelBg());
                final long used = drive.totalMb() - drive.freeMb();
                final int filled = (int) ((barW - 2) * used / drive.totalMb());
                // A drive nine tenths full is drawn red, as Explorer warns of one running out of room.
                g.fill(textX + 1, dy + 13, textX + 1 + filled, dy + 11 + BAR_H,
                        used * 10 >= drive.totalMb() * 9 ? PALETTE.get().full() : PALETTE.get().bar());
                // A full drive, a pressed disc above all, has "0 bytes" free, as Explorer says it.
                final String free = drive.freeMb() <= 0L ? GameText.resolve(ZERO_BYTES)
                        : DiskSpec.sizeLabel(drive.freeMb());
                // Kept to its own tile: a narrow window left it running into the next tile's column.
                Texts.small(g, font, Texts.clip(font, GameText.resolve(FREE_OF.with(free,
                        DiskSpec.sizeLabel(drive.totalMb()))), Texts.smallFits(room)), textX, dy + 19, skin.dim());
            }
            hits.add(new Hit(dx, dy, driveW - 2, DRIVE_H - 2, drive.key(), false));
        }
        return ty + (drives.size() + 1) / 2 * DRIVE_H + 2;
    }

    /**
     * Draws Quick access: the frequent folders three to a row, or as many as show their names whole, each with where it
     * lives, then the files opened last. Frames 11's Home is the same page under its own headings, with its Favorites
     * between them.
     */
    static Page drawQuick(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                          final int w, final int h, final List<Folder> frequent, final List<Folder> recent,
                          final String chosen, final IconSet icons, final Form form) {
        final List<Hit> hits = new ArrayList<>();
        Draw.pushScissor(g, x, y, x + w, y + h);
        int ty = y + 2;
        final boolean eleven = form == Form.ELEVEN;
        // Dolphin's Recent Files is the list of files alone, under no heading of folders.
        if (form != Form.RECENT) {
            ty = heading(g, font, skin, x, ty, w, GameText.resolve(eleven ? FilesTexts.QUICK_ACCESS.text()
                    : FREQUENT.with(frequent.size())));
        }
        // A folder pinned to Quick access carries the pin, at its tile's top right, as File Explorer marks it.
        final boolean pinned = form == Form.TEN || eleven;
        final int columns = folderColumns(font, frequent, w - PAD * 2, pinned ? PIN_W : 0);
        final int folderW = (w - PAD * 2) / columns;
        for (int i = 0; i < frequent.size(); i++) {
            final Folder folder = frequent.get(i);
            final int fx = x + PAD + i % columns * folderW;
            final int fy = ty + i / columns * TILE_H;
            if (folder.path().equals(chosen)) {
                g.fill(fx, fy, fx + folderW - 2, fy + TILE_H - 2, skin.listSelect());
            }
            FolderMark.draw(g, fx + 2, fy + 2, folder.mark(), icons);
            final int nameW = folderW - ICON - 10 - (pinned ? PIN_W : 0);
            Draw.text(g, font, Texts.clip(font, folder.name(), nameW), fx + ICON + 6, fy + 2, skin.text());
            // Frames 11 says where a pinned folder is kept: on the machine itself.
            final String where = eleven && !folder.path().equals(FilesApp.STORAGE_KEY)
                    ? GameText.resolve(STORED_LOCALLY) : folder.where();
            Texts.small(g, font, Texts.clip(font, where, Texts.smallFits(folderW - ICON - 10)), fx + ICON + 6,
                    fy + 12, skin.dim());
            if (pinned) {
                drawPin(g, fx + folderW - PIN_W, fy + 3, skin.dim());
            }
            hits.add(new Hit(fx, fy, folderW - 2, TILE_H - 2, folder.path(), false));
        }
        ty += (frequent.size() + columns - 1) / columns * TILE_H + (form == Form.RECENT ? 0 : 2);
        if (eleven) {
            ty = heading(g, font, skin, x, ty, w, GameText.resolve(FAVORITES));
            for (final FormattedText line : font.getSplitter().splitLines(GameText.resolve(FAVORITES_EMPTY),
                    Texts.smallFits(w - PAD * 2 - 6), Style.EMPTY)) {
                Texts.small(g, font, line.getString().strip(), x + PAD + 6, ty, skin.dim());
                ty += HINT_H;
            }
            ty += RECENT_H - HINT_H;
        }
        ty = heading(g, font, skin, x, ty, w, GameText.resolve(eleven ? RECENT_PLAIN.text()
                : RECENT.with(recent.size())));
        for (final Folder file : recent) {
            final String path = file.path();
            if (path.equals(chosen)) {
                g.fill(x + PAD, ty, x + w - PAD, ty + RECENT_H, skin.listSelect());
            }
            final String name = file.name();
            final int dot = name.lastIndexOf('.');
            g.pose().pushPose();
            g.pose().translate(x + PAD + 2, ty + 1, 0);
            g.pose().scale(SMALL_ICON, SMALL_ICON, 1F);
            FileIcons.draw(g, 0, 0, FileIcons.kindOf(dot < 0 ? "" : name.substring(dot + 1)), icons.name());
            g.pose().popPose();
            Draw.text(g, font, Texts.clip(font, name, w / 2 - 20), x + PAD + 14, ty + 2, skin.text());
            Draw.text(g, font, Texts.clip(font, file.where(), w / 2 - PAD), x + w / 2, ty + 2, skin.dim());
            hits.add(new Hit(x + PAD, ty, w - PAD * 2, RECENT_H, path, true));
            ty += RECENT_H;
        }
        Draw.popScissor(g);
        return new Page(hits, ty - y);
    }

    /* A pin, five pixels wide: its head, the bar under it, and its point. */
    static void drawPin(final GuiGraphics g, final int x, final int y, final int colour) {
        g.fill(x + 1, y, x + 4, y + 3, colour);
        g.fill(x, y + 3, x + 5, y + 4, colour);
        g.fill(x + 2, y + 4, x + 3, y + 7, colour);
    }

    /* A place whose last thing drawn is its end. */
    private static Page downToTheLast(final List<Hit> hits, final int y) {
        int bottom = y;
        for (final Hit hit : hits) {
            bottom = Math.max(bottom, hit.y() + hit.h());
        }
        return new Page(hits, bottom - y);
    }

    /*
     * How many columns folders stand in across {@code room}: three, or fewer when three would cut a name, each beside
     * its icon with {@code extra} kept at its end.
     */
    private static int folderColumns(final Font font, final List<Folder> folders, final int room, final int extra) {
        int widest = 0;
        for (final Folder folder : folders) {
            widest = Math.max(widest, font.width(folder.name()));
        }
        return Math.max(1, Math.min(MOST_COLUMNS, room / Math.max(1, ICON + 10 + widest + extra)));
    }

    private static StarredFiles starredOn(final IHostAddress host) {
        return STARRED.computeIfAbsent(host, any -> new StarredFiles());
    }

    /* A section's heading: its chevron, its words in the accent colour, a rule after them. Gives where it ends. */
    private static int heading(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                               final int w, final String words) {
        Draw.text(g, font, "v " + words, x + PAD, y + 2, skin.accent());
        final int after = x + PAD + font.width("v " + words) + 4;
        g.fill(after, y + 6, x + w - PAD, y + 7, skin.edge());
        return y + HEADING_H;
    }

    /** The look a place's pictures are drawn in: the desktop's set. */
    record IconSet(String name) {
    }

    /**
     * Which system's explorer draws the place: Frames 10's, Frames 11's with its Home and drives-only This PC, or
     * Frames 7's with its drives grouped by kind and its Libraries.
     */
    enum Form {
        TEN, ELEVEN, SEVEN, XP, NINETY_FIVE,
        /** Nemo's Computer: the file system and every drive as big icons, a bar and the free space under each. */
        NEMO,
        /** Dolphin's Recent Files: the files opened last, and nothing else. */
        RECENT
    }

    /** This PC's colours: a drive's bar, and the bar of one nearly full. */
    private record Colours(int bar, int full) {
    }
}
