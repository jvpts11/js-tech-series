/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.advancement;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.neural.AiSlop;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

/**
 * The network and the work it does: machines joining a Mainframe, Operations, IQL, autocrafting, and the ways an
 * Operation or a network goes wrong, which stay hidden until they happen to somebody.
 */
public final class NetworkAdvancements extends JscAdvancementTab {

    private static final String COMPUTERCRAFT = "computercraft";

    public NetworkAdvancements() {
        super("networks", ResourceLocation.withDefaultNamespace("textures/block/polished_deepslate.png"));
        this.root(ComputingModule.MAINFRAME.item(), "Networks & Operations", "Bring a Mainframe onto a network",
                on(JscEvents.MAINFRAME_NETWORK));

        this.task("series_of_tubes", "root", ComputingModule.ETHERNET_CABLE.item(), "Series of Tubes",
                "Join a computer to a Mainframe's network", on(JscEvents.COMPUTER_JOINED));
        this.goal("information_superhighway", "root", ComputingModule.WAN_GATEWAY.item(), "Information Superhighway",
                "Join two networks through their WAN Gateways", on(JscEvents.WAN_JOINED));
        this.task("select_from_chest", "series_of_tubes", Items.CHEST, "SELECT * FROM chest",
                "Take items out of network storage with an Operation", on(JscEvents.SELECT_DONE));
        this.task("drop_database", "select_from_chest", Items.WRITABLE_BOOK, "DROP DATABASE production_database",
                "Run an IQL statement", on(JscEvents.IQL_QUERY));
        this.goal("set_it_and_forget_it", "drop_database", Items.REPEATER, "Set It and Forget It",
                "Have an IQL JOB run on its own", on(JscEvents.IQL_JOB));
        this.secret("two_out_of_three", "select_from_chest", Items.BUNDLE, "Two Out of Three Ain't Bad",
                "Have an Operation finish only partly done", on(JscEvents.OPERATION_PARTIAL));
        this.secret("deadlock", "select_from_chest", Items.CHAIN, "Deadlock",
                "Have an Operation give up waiting on a locked resource", on(JscEvents.OPERATION_LOCKED));

        this.task("recipe_for_success", "series_of_tubes", ComputingModule.PATTERN_ENCODER.item(),
                "Recipe for Success", "Encode a crafting pattern", on(JscEvents.PATTERN_ENCODED));
        this.task("the_factory_must_grow", "recipe_for_success", ComputingModule.CRAFTING_COMPUTER.item(),
                "The Factory Must Grow", "Finish an autocraft", on(JscEvents.AUTOCRAFT_DONE));
        this.goal("machine_learning", "the_factory_must_grow", Items.FURNACE, "Machine Learning",
                "Finish an autocraft through a machine", on(JscEvents.MACHINE_AUTOCRAFT));
        this.challenge("supply_chain_issues", "the_factory_must_grow", Items.HOPPER, "Supply Chain Issues",
                "Finish an autocraft of ten stages or more", on(JscEvents.LONG_AUTOCRAFT));
        this.task("just_in_time", "series_of_tubes", ComputingModule.IMPORT_BUS_ITEM.get(), "Just-in-Time",
                "Put an Import Bus and an Export Bus on one network", on(JscEvents.BUSES_PAIRED));
        this.secret("who_unplugged_the_server", "series_of_tubes", Items.SHEARS, "Who Unplugged the Server?",
                "Cut the last cable between a running computer and its Mainframe", on(JscEvents.MAINFRAME_CUT));

        this.secret("there_can_be_only_one", "root", ComputingModule.MAINFRAME.item(), "There Can Be Only One",
                "Put two Mainframes on one network", on(JscEvents.MAINFRAME_CONFLICT));
        this.goalWith(COMPUTERCRAFT, "talking_to_the_neighbours", "root",
                ComputingModule.NETWORK_GATEWAY.item(), "Talking to the Neighbours",
                "Hear a ComputerCraft computer through a Network Gateway", on(JscEvents.COMPUTERCRAFT_MESSAGE));

        this.task("pretty_fly_for_a_wifi", "series_of_tubes", item("jsc:legacy_access_point"),
                "Pretty Fly for a Wi-Fi", "Join a computer or a portable to an access point",
                on(JscEvents.ACCESS_POINT_JOINED));
        this.task("remote_work", "pretty_fly_for_a_wifi", item("jsc:sunsung_nebula_s10"), "Remote Work",
                "Request items from the network on a portable", on(JscEvents.PORTABLE_REQUEST));
        this.task("pics_or_it_didnt_happen", "pretty_fly_for_a_wifi", item("jsc:qphone_x"),
                "Pics or It Didn't Happen", "Take a photo on a portable and send it to a computer",
                on(JscEvents.PHOTO_SENT));
        this.task("data_mining", "pretty_fly_for_a_wifi", Items.COMPASS, "Data Mining",
                "Find a vein with the prospecting app", on(JscEvents.VEIN_FOUND));
        this.task("theres_an_app_for_that", "pretty_fly_for_a_wifi", item("jsc:qphone_5"),
                "There's an App for That", "Install an app a player made from a portable's store",
                on(JscEvents.PLAYER_APP_INSTALLED));
        this.task("developers_developers", "theres_an_app_for_that", item("jsc:hightide_wave"),
                "Developers, Developers, Developers", "Run an app on a portable from Virtual Studio",
                on(JscEvents.PHONE_APP_RUN));
        this.task("future_so_bright", "remote_work", item("jsc:ar_glasses"), "The Future's So Bright",
                "Wear AR glasses in front of a machine of your network", on(JscEvents.GLASSES_WORN));
        this.task("no_monitor", "future_so_bright", ComputingModule.MAINFRAME.item(), "Look, Ma, No Monitor",
                "Open a computer's desktop in the air with AR glasses", on(JscEvents.GLASSES_DESKTOP));
        this.task("asl", "series_of_tubes", Items.PAPER, "a/s/l?", "Send a message on the Messenger",
                on(JscEvents.MESSAGE_SENT));
        this.task("thin_client", "series_of_tubes", ComputingModule.ETHERNET_CABLE.item(), "Thin Client",
                "Boot a computer over the network", on(JscEvents.NETWORK_BOOT));
        this.challenge("model_collapse", "series_of_tubes", AiSlop.ITEM.get(), "Model Collapse",
                "Train a model that collapses, on a dataset more than half synthetic", on(JscEvents.MODEL_COLLAPSE));
    }
}
