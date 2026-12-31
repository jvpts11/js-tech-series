/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.os.media.MediaDriveType;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the file explorer, and the desktop where it shares the explorer's work, say in words of their own: the
 * places, the kinds of row, the status bar, the properties and the right-button menu. File, folder, volume,
 * machine and program names are data. The words the explorer shares with the system's file window, such as the
 * columns and the drives, are that window's. Kept apart from the windows so the language generator can read it on
 * a server too, where windows do not exist.
 */
@TextHolder
final class FilesTexts {

    // The places.
    static final TextKey QUICK_ACCESS = TextKey.of("jsc.files.quick_access", "Quick access");
    static final TextKey STORAGE = TextKey.of("jsc.files.storage", "Storage");
    static final TextKey NETWORK = TextKey.of("jsc.files.network", "Network");
    /* A person's folders, as This PC and its tree name them. */
    static final TextKey FOLDER_DESKTOP = TextKey.of("jsc.files.folder.desktop", "Desktop");
    static final TextKey FOLDER_DOCUMENTS = TextKey.of("jsc.files.folder.documents", "Documents");
    static final TextKey FOLDER_DOWNLOADS = TextKey.of("jsc.files.folder.downloads", "Downloads");
    static final TextKey FOLDER_MUSIC = TextKey.of("jsc.files.folder.music", "Music");
    static final TextKey FOLDER_PICTURES = TextKey.of("jsc.files.folder.pictures", "Pictures");
    static final TextKey FOLDER_VIDEOS = TextKey.of("jsc.files.folder.videos", "Videos");
    static final TextKey SEARCH_IN = TextKey.of("jsc.files.search_in", "Search %s");
    static final TextKey SHARES = TextKey.of("jsc.files.shares", "Shares");
    static final TextKey SHARED_FOLDERS = TextKey.of("jsc.files.shared_folders", "Shared folders");

    static final TextKey NOTHING_FOUND = TextKey.of("jsc.files.nothing_found", "No items match your search.");

    // What a row is.
    static final TextKey STORED_ITEMS = TextKey.of("jsc.files.stored_items", "Stored items");
    static final TextKey STORED_ITEM = TextKey.of("jsc.files.stored_item", "Stored item");
    static final TextKey COUNT = TextKey.of("jsc.files.count", "%s it");
    static final TextKey REMOVABLE_DRIVE = TextKey.of("jsc.files.removable_drive", "Removable drive");
    static final TextKey COMPUTER = TextKey.of("jsc.files.computer", "Computer");
    static final TextKey SHARED_FOLDER = TextKey.of("jsc.files.shared_folder", "Shared folder");
    static final TextKey FILE = TextKey.of("jsc.files.file", "File");
    static final TextKey EXTENSION_FILE = TextKey.of("jsc.files.extension_file", "%s file");
    static final TextKey SOURCE = TextKey.of("jsc.files.source", "%s source");
    static final TextKey PROGRAM = TextKey.of("jsc.files.program", "%s program");

    // The status bar.
    static final TextKey WITH_SELECTED = TextKey.of("jsc.files.with_selected", "%s · %s selected");
    // Frames 10's and 11's status bar: the items, then how many are chosen.
    static final TextKey ONE_SELECTED = TextKey.of("jsc.files.one_selected", "%s    %s item selected");
    static final TextKey MANY_SELECTED = TextKey.of("jsc.files.many_selected", "%s    %s items selected");
    static final TextKey WITH_NAME = TextKey.of("jsc.files.with_name", "%s · %s");
    static final TextKey READ_ONLY_MEDIUM = TextKey.of("jsc.files.read_only_medium", "read-only medium");
    static final TextKey USED = TextKey.of("jsc.files.used", "%s mB used");

    // Quince's Seeker: the disk's figures over its list or along its foot, and a folder of its sidebar.
    static final TextKey IN_DISK = TextKey.of("jsc.files.seeker.in_disk", "%sK in disk");
    static final TextKey K_FREE = TextKey.of("jsc.files.seeker.free", "%sK free");
    static final TextKey AVAILABLE = TextKey.of("jsc.files.seeker.available", "%s, %s available");
    static final TextKey DOCUMENTS = TextKey.of("jsc.files.seeker.documents", "Documents");

    // The properties.
    static final TextKey PROPERTIES = TextKey.of("jsc.files.properties", "Properties");
    static final TextKey CLOSE = TextKey.of("jsc.files.close", "Close");
    static final TextKey WHERE = TextKey.of("jsc.files.where", "Where");
    static final TextKey ACCESS = TextKey.of("jsc.files.access", "Access");
    static final TextKey READ_ONLY = TextKey.of("jsc.files.read_only", "read-only");
    static final TextKey READ_WRITE = TextKey.of("jsc.files.read_write", "read/write");

    // The right-button menu.
    static final TextKey OPEN = TextKey.of("jsc.files.open", "Open");
    static final TextKey RUN = TextKey.of("jsc.files.run", "Run");
    static final TextKey OPEN_WITH = TextKey.of("jsc.files.open_with", "Open with");
    static final TextKey CHOOSE_ANOTHER = TextKey.of("jsc.files.choose_another", "Choose another program...");
    static final TextKey CUT = TextKey.of("jsc.files.cut", "Cut");
    static final TextKey COPY = TextKey.of("jsc.files.copy", "Copy");
    static final TextKey PASTE = TextKey.of("jsc.files.paste", "Paste");
    /* What a cut pasted onto a name already taken asks: Yes replaces, No skips and leaves the file where it was. */
    static final TextKey REPLACE_TITLE = TextKey.of("jsc.files.replace_title", "Replace or Skip Files");
    static final TextKey REPLACE_ONE = TextKey.of("jsc.files.replace_one",
            "The destination already has a file named %s. Replace it with the one being moved? No skips it and"
                    + " leaves it where it was.");
    static final TextKey REPLACE_MANY = TextKey.of("jsc.files.replace_many",
            "The destination already has %s files with the same names. Replace them with the ones being moved? No"
                    + " skips them and leaves them where they were.");
    static final TextKey RENAME = TextKey.of("jsc.files.rename", "Rename");
    static final TextKey FORMAT = TextKey.of("jsc.files.format", "Format...");
    static final TextKey STAR = TextKey.of("jsc.files.star", "Star");
    static final TextKey UNSTAR = TextKey.of("jsc.files.unstar", "Unstar");
    static final TextKey STARRED = TextKey.of("jsc.files.starred", "Starred");
    static final TextKey DELETE = TextKey.of("jsc.files.delete", "Delete");
    static final TextKey NEW = TextKey.of("jsc.files.new", "New");
    static final TextKey NEW_FOLDER = TextKey.of("jsc.files.new_folder", "Folder");
    static final TextKey NEW_OF_TYPE = TextKey.of("jsc.files.new_of_type", "%s (.%s)");
    static final TextKey OPEN_IN = TextKey.of("jsc.files.open_in", "Open in %s");
    static final TextKey EJECT = TextKey.of("jsc.files.eject", "Eject");
    static final TextKey REFRESH = TextKey.of("jsc.files.refresh", "Refresh");
    static final TextKey EXTRACT_HERE = TextKey.of("jsc.files.extract_here", "Extract here");
    static final TextKey PLAY = TextKey.of("jsc.files.play", "Play");
    static final TextKey ADD_TO_LIST = TextKey.of("jsc.files.add_to_list", "Add to %s list");
    static final TextKey COMPRESS_TO = TextKey.of("jsc.files.compress_to", "Compress to %s");

    // Frames 7's command bar and Frames 10's ribbon: its tabs, its commands and the captions of their groups.
    static final TextKey ORGANIZE = TextKey.of("jsc.files.organize", "Organize");
    static final TextKey NEW_FOLDER_COMMAND = TextKey.of("jsc.files.new_folder_command", "New folder");
    static final TextKey FILE_TAB = TextKey.of("jsc.files.file_tab", "File");
    static final TextKey HOME_TAB = TextKey.of("jsc.files.home_tab", "Home");
    static final TextKey VIEW_TAB = TextKey.of("jsc.files.view_tab", "View");
    // Frames 11's command bar: its menus' words.
    static final TextKey SORT = TextKey.of("jsc.files.sort", "Sort");
    static final TextKey FILTER = TextKey.of("jsc.files.filter", "Filter");
    static final TextKey FILTER_ALL = TextKey.of("jsc.files.filter_all", "All items");
    static final TextKey FILTER_FOLDERS = TextKey.of("jsc.files.filter_folders", "Folders");
    static final TextKey FILTER_FILES = TextKey.of("jsc.files.filter_files", "Files");
    static final TextKey ASCENDING = TextKey.of("jsc.files.ascending", "Ascending");
    static final TextKey DESCENDING = TextKey.of("jsc.files.descending", "Descending");
    // This PC's ribbon tab, and a folder's Share tab.
    static final TextKey COMPUTER_TAB = TextKey.of("jsc.files.computer_tab", "Computer");
    static final TextKey SHARE_TAB = TextKey.of("jsc.files.share_tab", "Share");
    static final TextKey LOCATION = TextKey.of("jsc.files.location", "Location");
    static final TextKey SYSTEM_GROUP = TextKey.of("jsc.files.system_group", "System");
    static final TextKey OPEN_SETTINGS = TextKey.of("jsc.files.open_settings", "Open Settings");
    static final TextKey UNINSTALL = TextKey.of("jsc.files.uninstall", "Uninstall or change a program");
    static final TextKey SYSTEM_PROPERTIES = TextKey.of("jsc.files.system_properties", "System properties");
    static final TextKey SHARE_WITH = TextKey.of("jsc.files.share_with", "Share with");
    static final TextKey SHARE_READ = TextKey.of("jsc.files.share_read", "Network (read)");
    static final TextKey SHARE_WRITE = TextKey.of("jsc.files.share_write", "Network (read and write)");
    static final TextKey ADVANCED_SHARING = TextKey.of("jsc.files.advanced_sharing", "Advanced sharing");
    static final TextKey MAP_DRIVE = TextKey.of("jsc.files.map_drive", "Map network drive");
    // Frames XP's and 95's menu bar, toolbar and address row.
    static final TextKey MENU_FILE = TextKey.of("jsc.files.menu.file", "File");
    static final TextKey MENU_EDIT = TextKey.of("jsc.files.menu.edit", "Edit");
    static final TextKey MENU_VIEW = TextKey.of("jsc.files.menu.view", "View");
    static final TextKey MENU_FAVORITES = TextKey.of("jsc.files.menu.favorites", "Favorites");
    static final TextKey MENU_TOOLS = TextKey.of("jsc.files.menu.tools", "Tools");
    static final TextKey MENU_HELP = TextKey.of("jsc.files.menu.help", "Help");
    static final TextKey MENU_GO = TextKey.of("jsc.files.menu.go", "Go");
    // CDE's File Manager.
    static final TextKey MENU_SELECTED = TextKey.of("jsc.files.menu.selected", "Selected");
    // Quince OS X's action menu.
    static final TextKey GET_INFO = TextKey.of("jsc.files.get_info", "Get Info");
    static final TextKey MOVE_TO_TRASH = TextKey.of("jsc.files.move_to_trash", "Move to Trash");
    static final TextKey SHOW_HIDDEN = TextKey.of("jsc.files.show_hidden", "Show Hidden Objects");
    static final TextKey NEW_FOLDER_DOTS = TextKey.of("jsc.files.new_folder_dots", "New Folder...");
    static final TextKey NEW_FILE_DOTS = TextKey.of("jsc.files.new_file_dots", "New File...");
    static final TextKey GO_HOME = TextKey.of("jsc.files.go_home", "Go Home");
    static final TextKey GO_UP = TextKey.of("jsc.files.go_up", "Go Up");
    static final TextKey GO_TO = TextKey.of("jsc.files.go_to", "Go To...");
    static final TextKey OPEN_TERMINAL = TextKey.of("jsc.files.open_terminal", "Open Terminal");
    static final TextKey OPEN_FLOPPY = TextKey.of("jsc.files.open_floppy", "Open Floppy");
    static final TextKey OPEN_CDROM = TextKey.of("jsc.files.open_cdrom", "Open CD-ROM");
    static final TextKey PUT_IN_TRASH = TextKey.of("jsc.files.put_in_trash", "Put in Trash");
    static final TextKey CURRENT_FOLDER = TextKey.of("jsc.files.current_folder", "Current Folder:");
    static final TextKey MOUNTED_DISK = TextKey.of("jsc.files.mounted_disk", "Mounted disk");
    static final TextKey CDE_ITEMS = TextKey.of("jsc.files.cde_items", "%s Items  %s Hidden");
    static final TextKey CDE_AVAILABLE = TextKey.of("jsc.files.cde_available", "%s: %s available of %s");
    static final TextKey FILE_SYSTEM = TextKey.of("jsc.files.file_system", "File System");
    static final TextKey ITEMS_FREE = TextKey.of("jsc.files.items_free", "Free space: %s");
    // What a later file manager's foot says after how many items there are.
    static final TextKey ROOM_LEFT = TextKey.of("jsc.files.room_left", "%s free");
    static final TextKey ABOUT_SYSTEM = TextKey.of("jsc.files.about_system", "About this computer");
    static final TextKey SELECT_ALL = TextKey.of("jsc.files.select_all", "Select All");
    static final TextKey BACK_BUTTON = TextKey.of("jsc.files.back_button", "Back");
    // Frames 95's Explorer: the headings over its panes, and its title.
    static final TextKey ALL_FOLDERS = TextKey.of("jsc.files.all_folders", "All Folders");
    static final TextKey CONTENTS_OF = TextKey.of("jsc.files.contents_of", "Contents of '%s'");
    static final TextKey EXPLORING = TextKey.of("jsc.files.exploring", "Exploring - %s");
    static final TextKey OBJECTS = TextKey.of("jsc.files.objects", "%s object(s)");
    static final TextKey OBJECTS_SELECTED = TextKey.of("jsc.files.objects_selected", "%s object(s) selected");
    static final TextKey DISK_FREE = TextKey.of("jsc.files.disk_free", "%s (Disk free space: %s)");
    static final TextKey SEARCH_BUTTON = TextKey.of("jsc.files.search_button", "Search");
    static final TextKey FOLDERS_BUTTON = TextKey.of("jsc.files.folders_button", "Folders");
    static final TextKey VIEWS_BUTTON = TextKey.of("jsc.files.views_button", "Views");
    static final TextKey ADDRESS = TextKey.of("jsc.files.address", "Address");
    static final TextKey GO = TextKey.of("jsc.files.go", "Go");
    // Frames XP's task pane.
    static final TextKey SYSTEM_TASKS = TextKey.of("jsc.files.system_tasks", "System Tasks");
    static final TextKey VIEW_SYSTEM_INFO = TextKey.of("jsc.files.view_system_info", "View system information");
    static final TextKey ADD_REMOVE = TextKey.of("jsc.files.add_remove", "Add or remove programs");
    static final TextKey CHANGE_SETTING = TextKey.of("jsc.files.change_setting", "Change a setting");
    static final TextKey OTHER_PLACES = TextKey.of("jsc.files.other_places", "Other Places");
    static final TextKey NETWORK_PLACES = TextKey.of("jsc.files.network_places", "My Network Places");
    static final TextKey MY_DOCUMENTS = TextKey.of("jsc.files.my_documents", "My Documents");
    static final TextKey SHARED_DOCUMENTS = TextKey.of("jsc.files.shared_documents", "Shared Documents");
    static final TextKey CONTROL_PANEL = TextKey.of("jsc.files.control_panel", "Control Panel");
    static final TextKey FILE_TASKS = TextKey.of("jsc.files.file_tasks", "File and Folder Tasks");
    static final TextKey RENAME_THIS = TextKey.of("jsc.files.rename_this", "Rename this item");
    static final TextKey MOVE_THIS = TextKey.of("jsc.files.move_this", "Move this item");
    static final TextKey COPY_THIS = TextKey.of("jsc.files.copy_this", "Copy this item");
    static final TextKey DELETE_THIS = TextKey.of("jsc.files.delete_this", "Delete this item");
    static final TextKey MAKE_FOLDER = TextKey.of("jsc.files.make_folder", "Make a new folder");
    static final TextKey SHARE_THIS = TextKey.of("jsc.files.share_this", "Share this folder");
    static final TextKey UP_PLACE = TextKey.of("jsc.files.up_place", "The folder this one is in");
    static final TextKey LOCAL_DISK_KIND = TextKey.of("jsc.files.local_disk_kind", "Local Disk");
    // A drive's own menu and its properties.
    static final TextKey OPEN_NEW_WINDOW = TextKey.of("jsc.files.open_new_window", "Open in new window");
    static final TextKey USED_SPACE = TextKey.of("jsc.files.used_space", "Used space");
    static final TextKey FREE_SPACE_LABEL = TextKey.of("jsc.files.free_space_label", "Free space");
    static final TextKey CAPACITY = TextKey.of("jsc.files.capacity", "Capacity");
    static final TextKey FREE_SPACE = TextKey.of("jsc.files.free_space", "Free Space: %s");
    static final TextKey TOTAL_SIZE = TextKey.of("jsc.files.total_size", "Total Size: %s");
    static final TextKey SYSTEM_FOLDER = TextKey.of("jsc.files.system_folder", "System Folder");
    static final TextKey FREE_AND_CAPACITY = TextKey.of("jsc.files.free_and_capacity", "Free Space: %s, Capacity: %s");
    static final TextKey NETWORK_NEIGHBORHOOD = TextKey.of("jsc.files.network_neighborhood", "Network Neighborhood");
    // Dolphin's.
    static final TextKey SPLIT = TextKey.of("jsc.files.split", "Split");
    static final TextKey FREE = TextKey.of("jsc.files.free", "%s free");
    static final TextKey PLACES = TextKey.of("jsc.files.places", "Places");
    static final TextKey REMOTE = TextKey.of("jsc.files.remote", "Remote");
    static final TextKey RECENT = TextKey.of("jsc.files.recent", "Recent");
    static final TextKey RECENT_FILES = TextKey.of("jsc.files.recent_files", "Recent Files");
    static final TextKey DEVICES = TextKey.of("jsc.files.devices", "Devices");
    static final TextKey BOOKMARKS = TextKey.of("jsc.files.bookmarks", "Bookmarks");
    static final TextKey INFORMATION = TextKey.of("jsc.files.information", "Information");
    static final TextKey DOLPHIN_TITLE = TextKey.of("jsc.files.dolphin_title", "%s - Dolphin");
    static final TextKey CDE_TITLE = TextKey.of("jsc.files.cde_title", "File Manager - %s");
    // GNOME Files' floating status.
    static final TextKey SELECTED_ONE = TextKey.of("jsc.files.selected_one", "\"%s\" selected");
    static final TextKey SELECTED_MANY = TextKey.of("jsc.files.selected_many", "%s items selected");
    // Frames 7's details pane under Computer.
    static final TextKey MEMORY_LINE = TextKey.of("jsc.files.memory_line", "Memory: %s");
    static final TextKey PROCESSOR_LINE = TextKey.of("jsc.files.processor_line", "Processor: %s");
    static final TextKey CLIPBOARD = TextKey.of("jsc.files.clipboard", "Clipboard");
    static final TextKey LAYOUT = TextKey.of("jsc.files.layout", "Layout");
    static final TextKey DETAILS = TextKey.of("jsc.files.details", "Details");
    static final TextKey LARGE_ICONS = TextKey.of("jsc.files.large_icons", "Large icons");
    static final TextKey DETAILS_PANE = TextKey.of("jsc.files.details_pane", "Details pane");
    static final TextKey FORWARD = TextKey.of("jsc.files.forward", "Forward");
    static final TextKey COPY_AS_PATH = TextKey.of("jsc.files.copy_as_path", "Copy as path");
    // Frames 12's first entry of a file's menu, and of a folder's.
    static final TextKey ASK_ABOUT_FILE = TextKey.of("jsc.files.ask_about_file", "Ask about this file");
    static final TextKey ASK_ABOUT_FOLDER = TextKey.of("jsc.files.ask_about_folder", "Ask about this folder");

    // What packing or unpacking came to, when it did not work.
    static final TextKey COULD_NOT = TextKey.of("jsc.files.could_not", "Could not do that");

    private FilesTexts() {
    }

    /** What kind of drive a volume is in: a hard disk, the drive by its own name, or whatever a stick goes into. */
    static Text kindOf(final DiskFilesPayload.WireVolume volume) {
        if (!volume.removable()) {
            return LOCAL_DISK_KIND.text();
        }
        final MediaDriveType type = MediaDriveType.find(volume.icon());
        return type == null || type == MediaDriveType.USB_PORT || type == MediaDriveType.DOCK_STATION
                ? REMOVABLE_DRIVE.text() : type.driveName();
    }
}
