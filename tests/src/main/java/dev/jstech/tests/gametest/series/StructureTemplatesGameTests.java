/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.series;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.JsCore;
import dev.jstech.industrial.JsIndustrial;
import dev.jstech.space.JsSpace;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The structure templates every mod of the series ships. A template saved by a structure block holds nothing where
 * structure void stood, and the game places a structure_void a template does hold as a real block; one listing them
 * fills the world round what it builds with blocks a player cannot see or take away.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class StructureTemplatesGameTests {

    private static final String ARENA = "empty";
    private static final Set<String> SERIES = Set.of(JsCore.MODID, JsComputers.MODID, JsIndustrial.MODID,
            JsSpace.MODID, JsTests.MODID);
    private static final String FOLDER = "structure";
    private static final String NBT = ".nbt";

    private StructureTemplatesGameTests() {
    }

    @GameTest(template = ARENA)
    public static void templates_ofEverySeriesModListNoStructureVoid(final GameTestHelper helper) {
        final List<ResourceLocation> listing = new ArrayList<>();
        final List<String> voided = new ArrayList<>();
        helper.getLevel().getServer().getResourceManager().listResources(FOLDER,
                id -> SERIES.contains(id.getNamespace()) && id.getPath().endsWith(NBT)).keySet().forEach(file -> {
            final String path = file.getPath();
            listing.add(ResourceLocation.fromNamespaceAndPath(file.getNamespace(),
                    path.substring(FOLDER.length() + 1, path.length() - NBT.length())));
        });
        for (final ResourceLocation id : listing) {
            final Optional<StructureTemplate> template = helper.getLevel().getStructureManager().get(id);
            helper.assertTrue(template.isPresent(), "the template " + id + " loads");
            final int voids = template.get().filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(),
                    Blocks.STRUCTURE_VOID).size();
            if (voids > 0) {
                voided.add(id + " (" + voids + ")");
            }
        }
        helper.assertTrue(!listing.isEmpty(), "the series ships its templates");
        helper.assertTrue(voided.isEmpty(), "no template lists structure_void: " + voided);
        helper.succeed();
    }
}
