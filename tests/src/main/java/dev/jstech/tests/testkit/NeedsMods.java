/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The mods a GameTest, or every GameTest of a class, proves something about: in a run without one of them (the CI's
 * run with no other mod, {@code -PwithoutIntegrations}) {@link GameTestSelection} leaves the test out and says so in
 * the log, rather than letting it fail on the mod's absence or pass without proving anything. A test of what happens
 * without a mod names it in {@link #absent}, and is left out of the runs that have it (the CI's run with every mod).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface NeedsMods {

    /** The ids of the mods the test needs, as their mods list names them ({@code mekanism}, {@code jei}). */
    String[] value() default {};

    /** The ids of the mods the test needs absent: it proves what the game does without them. */
    String[] absent() default {};
}
