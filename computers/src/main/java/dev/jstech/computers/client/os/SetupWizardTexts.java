/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;

/**
 * What the setups that ask say: Frames 95's and XP's wizards, Virtual Studio's own installer, and the window a disc
 * opens on Quince. The parts name themselves; the names of programs, folders and files are data.
 */
@TextHolder
final class SetupWizardTexts {

    static final TextKey WELCOME = TextKey.of("jsc.setup_wizard.welcome", "Welcome");
    static final TextKey WELCOME_95 = TextKey.of("jsc.setup_wizard.welcome_95",
            "Welcome to the %s Setup program. This program will install %s on your computer.\n\n"
                    + "It is strongly recommended that you exit all Frames programs before running this Setup program.\n\n"
                    + "Click Cancel to quit Setup, then close any programs you have running. Click Next to continue."
                    + "\n\nWARNING: this program is protected by copyright law and international treaties.");
    static final TextKey CHANGE_95 = TextKey.of("jsc.setup_wizard.change_95",
            "%s is on this computer already. Setup can add parts to it, or take parts off.\n\n"
                    + "Click Cancel to quit Setup. Click Next to choose the parts.");
    static final TextKey SELECT_COMPONENTS = TextKey.of("jsc.setup_wizard.select_components", "Select Components");
    static final TextKey SELECT_95 = TextKey.of("jsc.setup_wizard.select_95",
            "Select the components you want to install, clear the ones you do not.");
    static final TextKey COMPONENTS = TextKey.of("jsc.setup_wizard.components", "Components");
    static final TextKey DESCRIPTION = TextKey.of("jsc.setup_wizard.description", "Description");
    static final TextKey DESTINATION = TextKey.of("jsc.setup_wizard.destination", "Destination:");
    static final TextKey BROWSE = TextKey.of("jsc.setup_wizard.browse", "Browse...");
    static final TextKey SPACE_REQUIRED = TextKey.of("jsc.setup_wizard.space_required", "Space Required:");
    static final TextKey SPACE_AVAILABLE = TextKey.of("jsc.setup_wizard.space_available", "Space Available:");
    static final TextKey KB = TextKey.of("jsc.setup_wizard.kb", "%s KB");
    static final TextKey BACK = TextKey.of("jsc.setup_wizard.back", "< Back");
    static final TextKey NEXT = TextKey.of("jsc.setup_wizard.next", "Next >");
    static final TextKey FINISH = TextKey.of("jsc.setup_wizard.finish", "Finish");
    static final TextKey HELP = TextKey.of("jsc.setup_wizard.help", "Help");

    static final TextKey WIZARD_WELCOME = TextKey.of("jsc.setup_wizard.wizard_welcome",
            "Welcome to the Installation Wizard for %s");
    static final TextKey WIZARD_INSTALLS = TextKey.of("jsc.setup_wizard.wizard_installs",
            "The wizard will install %s with the parts you choose. This computer has what it needs:");
    static final TextKey WIZARD_CHANGES = TextKey.of("jsc.setup_wizard.wizard_changes",
            "%s is on this computer already. The wizard can add parts to it, or take parts off.");
    static final TextKey WIZARD_CANNOT = TextKey.of("jsc.setup_wizard.wizard_cannot",
            "The wizard cannot install %s on this computer:");
    static final TextKey CLICK_NEXT = TextKey.of("jsc.setup_wizard.click_next", "To continue, click Next.");
    static final TextKey CLICK_CANCEL = TextKey.of("jsc.setup_wizard.click_cancel", "To close the wizard, click Cancel.");
    static final TextKey CUSTOM_SETUP = TextKey.of("jsc.setup_wizard.custom_setup", "Custom Setup");
    static final TextKey SELECT_FEATURES = TextKey.of("jsc.setup_wizard.select_features",
            "Select the features you want installed.");
    static final TextKey CLICK_AN_ICON = TextKey.of("jsc.setup_wizard.click_an_icon",
            "Click an icon in the list below to change how a feature is installed.");
    static final TextKey FEATURE_DESCRIPTION = TextKey.of("jsc.setup_wizard.feature_description",
            "Feature Description");
    static final TextKey FEATURE_NEEDS = TextKey.of("jsc.setup_wizard.feature_needs",
            "This feature needs %s on your disk.");
    static final TextKey FEATURE_REQUIRED = TextKey.of("jsc.setup_wizard.feature_required",
            "The program does not run without it.");
    static final TextKey FEATURE_CANNOT = TextKey.of("jsc.setup_wizard.feature_cannot",
            "It cannot go on this computer: %s");
    static final TextKey INSTALL_TO = TextKey.of("jsc.setup_wizard.install_to", "Install to:");
    static final TextKey CHANGE = TextKey.of("jsc.setup_wizard.change", "Change...");
    static final TextKey SPACE_LINE = TextKey.of("jsc.setup_wizard.space_line",
            "Space needed: %s      Left on C: after it: %s");
    static final TextKey SPACE_SHORT = TextKey.of("jsc.setup_wizard.space_short",
            "Space needed: %s      C: is short of %s");
    static final TextKey INSTALLING = TextKey.of("jsc.setup_wizard.installing", "Installing %s");
    static final TextKey BEING_INSTALLED = TextKey.of("jsc.setup_wizard.being_installed",
            "The program features you selected are being installed.");
    static final TextKey PLEASE_WAIT = TextKey.of("jsc.setup_wizard.please_wait",
            "Please wait while the wizard installs %s.");
    static final TextKey MAY_TAKE = TextKey.of("jsc.setup_wizard.may_take", "This may take about %s seconds.");
    static final TextKey STATUS = TextKey.of("jsc.setup_wizard.status", "Status:");
    static final TextKey COPYING_FILE = TextKey.of("jsc.setup_wizard.copying_file", "Copying new files: %s");
    static final TextKey COPYING_FILES = TextKey.of("jsc.setup_wizard.copying_files", "Copying new files");
    static final TextKey REGISTERING = TextKey.of("jsc.setup_wizard.registering", "Registering the program");
    static final TextKey OF_FROM = TextKey.of("jsc.setup_wizard.of_from", "%s of %s, from the %s");
    static final TextKey COMPLETE = TextKey.of("jsc.setup_wizard.complete", "Setup Complete");
    static final TextKey COMPLETED = TextKey.of("jsc.setup_wizard.completed", "%s is installed");
    static final TextKey COMPLETED_WORDS = TextKey.of("jsc.setup_wizard.completed_words",
            "Setup has put %s on your computer. Run it from the Start menu.\n\nTo add a part you left out, or to take one"
                    + " off, run this setup again from the disc.");
    static final TextKey STOPPED = TextKey.of("jsc.setup_wizard.stopped", "Setup did not finish");
    static final TextKey CLICK_FINISH = TextKey.of("jsc.setup_wizard.click_finish", "Click Finish to end the wizard.");

    static final TextKey INSTALLING_STUDIO = TextKey.of("jsc.setup_wizard.installing_studio", "Installing: %s");
    static final TextKey WORKLOADS = TextKey.of("jsc.setup_wizard.workloads", "Workloads");
    static final TextKey INDIVIDUAL_PARTS = TextKey.of("jsc.setup_wizard.individual_parts", "Individual parts");
    static final TextKey LANGUAGES = TextKey.of("jsc.setup_wizard.languages", "Languages");
    static final TextKey LOCATION = TextKey.of("jsc.setup_wizard.location", "Location");
    static final TextKey GROUP_COMPUTERS = TextKey.of("jsc.setup_wizard.group_computers", "Computers and networks");
    static final TextKey GROUP_WEB = TextKey.of("jsc.setup_wizard.group_web", "Web");
    static final TextKey GROUP_PHONES = TextKey.of("jsc.setup_wizard.group_phones", "Phones and machines");
    static final TextKey WHAT_IT_INSTALLS = TextKey.of("jsc.setup_wizard.what_it_installs", "What it installs");
    static final TextKey ADD_LATER = TextKey.of("jsc.setup_wizard.add_later",
            "Add the rest any time by running this setup again.");
    static final TextKey LOCATION_LINE = TextKey.of("jsc.setup_wizard.location_line", "Location: %s");
    static final TextKey NEEDS_LINE = TextKey.of("jsc.setup_wizard.needs_line",
            "Needs %s, %s free. About %s seconds from %s.");
    /** The medium a setup copies from, where the sentence says what from: "this floppy", beside "the Mirror". */
    static final TextKey THIS_MEDIUM = TextKey.of("jsc.setup_wizard.this_medium", "this %s");
    static final TextKey INSTALL = TextKey.of("jsc.setup_wizard.install", "Install");
    static final TextKey MODIFY = TextKey.of("jsc.setup_wizard.modify", "Modify");
    static final TextKey LAUNCH = TextKey.of("jsc.setup_wizard.launch", "Launch");
    static final TextKey EVERY_LANGUAGE = TextKey.of("jsc.setup_wizard.every_language",
            "The studio writes, builds and debugs every language this computer knows:");
    static final TextKey WHERE_IT_GOES = TextKey.of("jsc.setup_wizard.where_it_goes",
            "The studio and its parts go in this folder:");
    static final TextKey BAR_LINE = TextKey.of("jsc.setup_wizard.bar_line", "%s%%   %s");

    static final TextKey COMPILER = TextKey.of("jsc.setup_wizard.item.compiler", "Compiler");
    static final TextKey DESIGNER = TextKey.of("jsc.setup_wizard.item.designer", "Window designer");
    static final TextKey SERVICES = TextKey.of("jsc.setup_wizard.item.services", "Install as a service");
    static final TextKey STUDIO_FOR_IQL = TextKey.of("jsc.setup_wizard.item.studio_for_iql", "Studio for IQL");
    static final TextKey PAGE_EDITOR = TextKey.of("jsc.setup_wizard.item.page_editor", "Page editor");
    static final TextKey LOCAL_SERVER = TextKey.of("jsc.setup_wizard.item.local_server", "Local server");
    static final TextKey PUBLISH = TextKey.of("jsc.setup_wizard.item.publish", "Publish to a server");
    static final TextKey HTTP_CLIENT = TextKey.of("jsc.setup_wizard.item.http_client", "Requests and answers");
    static final TextKey EMULATOR = TextKey.of("jsc.setup_wizard.item.emulator", "Emulator");
    static final TextKey STORE_PACKAGE = TextKey.of("jsc.setup_wizard.item.store_package", "Store packages");
    static final TextKey ARCADE_KIT = TextKey.of("jsc.setup_wizard.item.arcade_kit", "Arcade kit");

    static final TextKey DRAG = TextKey.of("jsc.setup_wizard.drag", "Drag %s into Applications");
    static final TextKey APPLICATIONS = TextKey.of("jsc.setup_wizard.applications", "Applications");
    static final TextKey ONE_ITEM = TextKey.of("jsc.setup_wizard.one_item", "1 item, %s. Eject the disk when it is done.");
    static final TextKey COPYING_TO = TextKey.of("jsc.setup_wizard.copying_to", "Copying %s to Applications: %s%%");
    static final TextKey IS_IN = TextKey.of("jsc.setup_wizard.is_in", "%s is in Applications. Eject the disk now.");
    static final TextKey THERE_ALREADY = TextKey.of("jsc.setup_wizard.there_already", "%s is in Applications already.");

    /** What each kind of work of Virtual Studio's brings, as its side lists it. */
    static final Map<String, List<TextKey>> ITEMS = Map.of(
            ProgramParts.SIGMA, List.of(COMPILER, DESIGNER, SERVICES),
            ProgramParts.JOBS, List.of(STUDIO_FOR_IQL),
            ProgramParts.BLAZAR, List.of(PAGE_EDITOR, LOCAL_SERVER, PUBLISH),
            ProgramParts.HTTP, List.of(HTTP_CLIENT),
            ProgramParts.PHONES, List.of(EMULATOR, STORE_PACKAGE),
            ProgramParts.GAMES, List.of(ARCADE_KIT));

    private SetupWizardTexts() {
    }
}
