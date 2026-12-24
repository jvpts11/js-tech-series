/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.program.cli.BuiltinCommands;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.tests.JsTests;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** That a line typed into a remote shell whose far end went away is run on no machine at all. */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class LostSessionGameTests {

    private static final int COLUMNS = 80;

    private LostSessionGameTests() {
    }

    /** The prompt says the line was not run, and nothing else is asked of the machine it came back to. */
    @GameTest(template = "empty")
    public static void line_ofASessionJustLostIsDropped(final GameTestHelper helper) {
        final List<String> asked = new ArrayList<>();
        final CliShell.Response response = new CliShell(BuiltinCommands.all(), COLUMNS)
                .run("rm -rf /srv/shop", lostSession(asked));
        helper.assertTrue(asked.equals(List.of("takeLostSession")), "the machine was asked " + asked);
        helper.assertTrue(response.lines().size() == 1, "it said " + response.lines());
        helper.assertTrue(response.lines().getFirst().style() == CliStyle.ERROR
                && response.lines().getFirst().text().contains("was not run"), "it said " + response.lines());
        helper.succeed();
    }

    /* A computer whose remote session has just been lost, writing down all it is asked. */
    private static ICliComputer lostSession(final List<String> asked) {
        return (ICliComputer) Proxy.newProxyInstance(LostSessionGameTests.class.getClassLoader(),
                new Class<?>[] {ICliComputer.class}, (proxy, method, arguments) -> {
                    asked.add(method.getName());
                    return method.getReturnType() == boolean.class ? Boolean.TRUE : null;
                });
    }
}
