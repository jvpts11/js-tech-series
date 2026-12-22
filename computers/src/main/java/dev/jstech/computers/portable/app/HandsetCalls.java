/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.vm.program.UiWidgets;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.computers.vm.system.SystemApi;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * The calls the phone library makes of the telephone its app runs on (computers/docs/design/sigma.md), each answered
 * by an {@link IHandset}: a portable for its own apps, a computer for its emulator.
 */
public final class HandsetCalls {

    private static final String OWNER = "Handset";
    private static final String STRING = "string";
    private static final String INT = "int";
    private static final String BOOL = "bool";
    private static final Map<MemberId, IAnswer> ANSWERS = build();

    private HandsetCalls() {
    }

    /** What answers the call {@code id}, or null when it is not one of a telephone's. */
    @Nullable
    public static IAnswer find(final MemberId id) {
        return ANSWERS.get(id);
    }

    /** Every call a telephone answers, with what answers it. */
    public static Map<MemberId, IAnswer> all() {
        return ANSWERS;
    }

    private static Map<MemberId, IAnswer> build() {
        final Map<MemberId, IAnswer> out = new HashMap<>();
        bind(out, "Ask", (phone, with) -> phone.ask(text(with, 0)), STRING);
        bind(out, "X", (phone, with) -> phone.x());
        bind(out, "Y", (phone, with) -> phone.y());
        bind(out, "Z", (phone, with) -> phone.z());
        bind(out, "Dimension", (phone, with) -> phone.dimension());
        bind(out, "Biome", (phone, with) -> phone.biome());
        bind(out, "Battery", (phone, with) -> phone.battery());
        bind(out, "Width", (phone, with) -> phone.width());
        bind(out, "Height", (phone, with) -> phone.height());
        bind(out, "Model", (phone, with) -> phone.model());
        bind(out, "System", (phone, with) -> phone.system());
        bind(out, "Owner", (phone, with) -> phone.owner());
        bind(out, "Dark", (phone, with) -> phone.dark());
        bind(out, "Online", (phone, with) -> phone.online());
        bind(out, "Shown", (phone, with) -> phone.shown());
        bind(out, "CameraOpen", (phone, with) -> phone.cameraOpen());
        bind(out, "OpenCamera", (phone, with) -> phone.openCamera());
        bind(out, "Veins", (phone, with) -> {
            final Values.ListValue veins = new Values.ListValue();
            for (final IHandset.Vein vein : phone.veins(with[0] instanceof Number range ? range.intValue() : 0)) {
                final Values.Obj made = new Values.Obj("VeinInfo");
                made.set("Ore", vein.ore());
                made.set("Distance", vein.distance());
                made.set("Direction", vein.direction());
                made.set("Strength", vein.strength());
                veins.items().add(made);
            }
            return veins;
        }, INT);
        bind(out, "Photo", (phone, with) -> {
            final IHandset.Taken taken = phone.photo();
            if (taken == null) {
                return null;
            }
            final Values.Obj made = new Values.Obj("PhotoInfo");
            made.set("Number", taken.number());
            made.set("Width", taken.width());
            made.set("Height", taken.height());
            return made;
        });
        bind(out, "Notify", (phone, with) -> phone.notify(text(with, 0), text(with, 1)), STRING, STRING);
        bind(out, "Keep", (phone, with) -> phone.keep(text(with, 0), text(with, 1)), STRING, STRING);
        bind(out, "Kept", (phone, with) -> phone.kept(text(with, 0)), STRING);
        bind(out, "Forget", (phone, with) -> phone.forget(text(with, 0)), STRING);
        bind(out, "KeptKeys", (phone, with) -> {
            final Values.ListValue keys = new Values.ListValue();
            keys.items().addAll(phone.keys());
            return keys;
        });
        bind(out, "Background", (phone, with) -> {
            // A true written out is a one, which the assembly has no other word for.
            phone.background(with[0] instanceof Number value ? value.longValue() != 0L : Boolean.TRUE.equals(with[0]));
            return null;
        }, BOOL);
        bind(out, "Screen", (phone, with) -> {
            if (with[0] instanceof Values.Obj window) {
                window.set(UiWidgets.PHONE, Boolean.TRUE);
            }
            return null;
        }, UiWidgets.WINDOW);
        bind(out, "Close", (phone, with) -> {
            phone.close();
            return null;
        });
        return Map.copyOf(out);
    }

    private static void bind(final Map<MemberId, IAnswer> out, final String name, final IAnswer answer,
                             final String... parameters) {
        if (SystemApi.member(OWNER, name, List.of(parameters)) == null) {
            throw new IllegalStateException(OWNER + "." + name + " is not a call the system declares");
        }
        out.put(new MemberId(OWNER, name, List.of(parameters)), answer);
    }

    private static String text(final Object[] with, final int at) {
        return at >= with.length || with[at] == null ? "" : String.valueOf(with[at]);
    }

    /** What answers a call, given the telephone asked and what the call was handed. */
    @FunctionalInterface
    public interface IAnswer {

        @Nullable
        Object of(IHandset phone, Object[] with);
    }
}
