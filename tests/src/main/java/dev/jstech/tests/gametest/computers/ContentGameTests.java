/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.chain.machine.ChainMachineTerminalBlock;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.item.CabinetBlockItem;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.registry.OwnHardware;
import dev.jstech.computers.os.OsBootstrap;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.JsCore;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.Drops;
import dev.jstech.core.content.GeoLook;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.content.ModContent;
import dev.jstech.core.material.CatalogueItems;
import dev.jstech.core.material.MaterialLiquid;
import dev.jstech.core.pack.ContentPacks;
import dev.jstech.core.material.MaterialLiquids;
import dev.jstech.core.material.MaterialUses;
import dev.jstech.core.material.RegisteredThing;
import dev.jstech.core.variant.Variant;
import dev.jstech.core.variant.Variants;
import dev.jstech.tests.JsTests;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Everything a block or an item needs before it can be called done, checked for every one the mods of the series
 * register: it was declared rather than registered by hand, it has its block state and models, a name, a place in
 * a creative tab, the drop it declares, the tool it needs, and a block entity that accepts it. A missing piece used
 * to be found in game; here it fails the build, whichever block it is and whoever added it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ContentGameTests {

    private static final String ARENA = "empty";
    /** The board forms the small computers' cases hold. */
    private static final Set<FormFactor> SMALL_BOARDS = Set.of(FormFactor.BABY_AT, FormFactor.AT, FormFactor.ATX,
            FormFactor.EATX);
    /*
     * The items a mod declares only in some games, by id: the Programmer's Survival Guide only without J's Industrial,
     * and the blocks for other mods only beside their mod (Create's, AE2's, Refined Storage's). Their models are made
     * where they are declared, and stay for a game that has them.
     */
    private static final Set<String> IN_SOME_GAMES = Set.of(JsComputers.MODID + ":programmers_survival_guide",
            JsComputers.MODID + ":rotational_interface", JsComputers.MODID + ":rotational_scanner",
            JsComputers.MODID + ":station_monitor", JsComputers.MODID + ":portable_computational_interface",
            JsComputers.MODID + ":logistics_uplink", JsComputers.MODID + ":me_computational_interface",
            JsComputers.MODID + ":refined_computational_interface", JsCore.MODID + ":portable_je_interface",
            JsCore.MODID + ":portable_fe_interface");

    private ContentGameTests() {
    }

    /** Nothing is registered around the declarations, so nothing escapes what they generate and what is checked. */
    @GameTest(template = ARENA)
    public static void declaredContent_coversEveryRegisteredBlockAndItem(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        final Set<String> mods = new HashSet<>();
        ModContent.all().forEach(content -> mods.add(content.modid()));
        if (!mods.containsAll(Set.of("jscore", "jsc", "jsindustrial"))) {
            wrong.add("the series declared content only for " + mods);
        }
        for (final ModContent content : ModContent.all()) {
            final Set<ResourceLocation> blocks = new HashSet<>();
            final Set<ResourceLocation> items = new HashSet<>();
            for (final BlockEntry<?> block : content.declaredBlocks()) {
                blocks.add(block.getId());
                if (block.hasItem()) {
                    items.add(block.getId());
                }
            }
            content.declaredItems().forEach(item -> items.add(item.getId()));
            // The things of the materials' uses are declared as uses and registered by the Core, which checks them.
            for (final RegisteredThing thing : MaterialUses.registered()) {
                items.add(thing.id());
                if (thing.isBlock()) {
                    blocks.add(thing.id());
                }
            }
            for (final MaterialLiquid liquid : MaterialLiquids.registered()) {
                blocks.add(liquid.id());
                items.add(liquid.bucketId());
            }
            // And the pieces of each ore that lie over its veins, a block with no item, which OrePiecesGameTests reads.
            blocks.addAll(MaterialUses.pieces().values());
            CatalogueItems.registered().forEach(entry -> items.add(entry.id()));
            // So are the variants of the kinds a mod declared, which VariantGameTests reads.
            for (final Variant variant : Variants.registered()) {
                blocks.add(variant.id());
                items.add(variant.id());
            }
            BuiltInRegistries.BLOCK.keySet().stream()
                    .filter(id -> id.getNamespace().equals(content.modid()) && !blocks.contains(id))
                    .forEach(id -> wrong.add("block " + id));
            BuiltInRegistries.ITEM.keySet().stream()
                    .filter(id -> id.getNamespace().equals(content.modid()) && !items.contains(id))
                    .forEach(id -> wrong.add("item " + id));
        }
        report(helper, wrong, "registered without being declared");
    }

    /** Every block has its block state and every item its model; no model is left over for an item that is gone. */
    @GameTest(template = ARENA)
    public static void declaredContent_hasItsFilesAndNoneLeftOver(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final ModContent content : ModContent.all()) {
            // A content pack's files are made as the game loads, which ContentPackGameTests reads.
            if (ContentPacks.isPack(content.modid())) {
                continue;
            }
            final String mod = content.modid();
            final Set<String> items = new HashSet<>();
            for (final BlockEntry<?> block : content.declaredBlocks()) {
                if (!Files.exists(resource(mod, "blockstates", block.getId().getPath() + ".json"))) {
                    wrong.add("no block state for " + block.getId());
                }
                if (block.hasItem()) {
                    items.add(block.getId().getPath());
                }
            }
            for (final ItemEntry<?> item : content.declaredItems()) {
                items.add(item.getId().getPath());
                // An item with a mark painted on it turns into its model with the mark while it has one.
                if (item.look() instanceof IItemLook.Marked) {
                    items.add(item.getId().getPath() + "_marked");
                }
            }
            for (final String item : items) {
                if (!Files.exists(resource(mod, "models", "item", item + ".json"))) {
                    wrong.add("no item model for " + mod + ":" + item);
                }
            }
            final List<String> models = fileNames(resource(mod, "models", "item"));
            if (models.isEmpty() && !items.isEmpty()) {
                wrong.add("the item models of " + mod + " were not found where they are read from");
            }
            for (final String model : models) {
                if (!items.contains(model) && !IN_SOME_GAMES.contains(mod + ":" + model)) {
                    wrong.add("an item model for no item: " + mod + ":" + model);
                }
            }
        }
        report(helper, wrong, "files missing or left over");
    }

    /** Every block and item reads as a name, in English here and in whatever language a player has. */
    @GameTest(template = ARENA)
    public static void declaredContent_isNamed(final GameTestHelper helper) {
        final Language english = Language.getInstance();
        final List<String> wrong = new ArrayList<>();
        for (final ModContent content : ModContent.all()) {
            // A content pack's names are in a language file made on a player's game; ContentPackGameTests reads it.
            if (ContentPacks.isPack(content.modid())) {
                continue;
            }
            for (final BlockEntry<?> block : content.declaredBlocks()) {
                if (!english.has(block.get().getDescriptionId())) {
                    wrong.add(block.get().getDescriptionId());
                }
            }
            for (final ItemEntry<?> item : content.declaredItems()) {
                if (!english.has(item.get().getDescriptionId())) {
                    wrong.add(item.get().getDescriptionId());
                }
            }
        }
        report(helper, wrong, "without a name in the language file");
    }

    /**
     * Every item is in a creative tab, which is where a creative player finds it: one of the series, or one of the
     * game's own where the series puts a thing beside its kin, as the vehicles go with the game's tools. The
     * exceptions: a chain machine's picture, its own terminal's item, which only shows the formed machine in the recipe
     * viewers and places nothing; and a block for another mod, shown only while that mod is installed.
     */
    @GameTest(template = ARENA)
    public static void declaredItems_areInACreativeTab(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> mods = new HashSet<>();
        ModContent.all().forEach(content -> mods.add(content.modid()));
        mods.add(ResourceLocation.DEFAULT_NAMESPACE);
        final Set<Item> shown = new HashSet<>();
        final CreativeModeTab.ItemDisplayParameters parameters = new CreativeModeTab.ItemDisplayParameters(
                level.enabledFeatures(), true, level.registryAccess());
        for (final var tab : BuiltInRegistries.CREATIVE_MODE_TAB.entrySet()) {
            if (mods.contains(tab.getKey().location().getNamespace())
                    && tab.getValue().getType() == CreativeModeTab.Type.CATEGORY) {
                tab.getValue().buildContents(parameters);
                tab.getValue().getDisplayItems().forEach(stack -> shown.add(stack.getItem()));
            }
        }
        final List<String> wrong = new ArrayList<>();
        for (final ModContent content : ModContent.all()) {
            for (final BlockEntry<?> block : content.declaredBlocks()) {
                if (block.hasItem() && !shown.contains(block.item())
                        && !(block.get() instanceof ChainMachineTerminalBlock)
                        && IntegrationBlocks.shown(block.item())) {
                    wrong.add(block.getId().toString());
                }
            }
            for (final ItemEntry<?> item : content.declaredItems()) {
                if (!shown.contains(item.get())) {
                    wrong.add(item.getId().toString());
                }
            }
        }
        report(helper, wrong, "in no creative tab");
    }

    /**
     * A block that drops itself drops just its own item, mined with the best tool, and so does one that keeps its
     * contents in the item (empty here, with no block entity behind it); one that drops nothing, nothing. One whose
     * loot table is written by hand drops what its table says, which the test of that block checks.
     */
    @GameTest(template = ARENA)
    public static void declaredBlocks_dropWhatTheyDeclare(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final ModContent content : ModContent.all()) {
            for (final BlockEntry<?> block : content.declaredBlocks()) {
                if (block.drops() == Drops.HANDMADE) {
                    continue;
                }
                final List<ItemStack> drops = block.get().defaultBlockState().getDrops(
                        new LootParams.Builder(helper.getLevel())
                                .withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                                .withParameter(LootContextParams.TOOL, new ItemStack(Items.NETHERITE_PICKAXE)));
                final boolean right = block.drops() != Drops.NONE
                        ? drops.size() == 1 && drops.getFirst().is(block.item()) && drops.getFirst().getCount() == 1
                        : drops.isEmpty();
                if (!right) {
                    wrong.add(block.getId() + " declared " + block.drops() + " and dropped " + drops);
                }
            }
        }
        report(helper, wrong, "not dropping what they declare");
    }

    /** A block that needs the right tool to come away has a tool that is right for it. */
    @GameTest(template = ARENA)
    public static void declaredBlocks_thatNeedATool_haveOne(final GameTestHelper helper) {
        final List<ItemStack> tools = List.of(new ItemStack(Items.NETHERITE_PICKAXE),
                new ItemStack(Items.NETHERITE_AXE), new ItemStack(Items.NETHERITE_SHOVEL),
                new ItemStack(Items.NETHERITE_HOE));
        final List<String> wrong = new ArrayList<>();
        for (final ModContent content : ModContent.all()) {
            for (final BlockEntry<?> block : content.declaredBlocks()) {
                final BlockState state = block.get().defaultBlockState();
                if (state.requiresCorrectToolForDrops()
                        && tools.stream().noneMatch(tool -> tool.isCorrectToolForDrops(state))) {
                    wrong.add(block.getId().toString());
                }
            }
        }
        report(helper, wrong, "needing a tool that no tool is right for");
    }

    /** A block that makes a block entity is one its entity accepts, so no variant is left out of its type. */
    @GameTest(template = ARENA)
    public static void declaredBlocks_areValidForTheEntityTheyMake(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final ModContent content : ModContent.all()) {
            for (final BlockEntry<?> block : content.declaredBlocks()) {
                if (block.get() instanceof EntityBlock maker) {
                    final BlockState state = block.get().defaultBlockState();
                    final BlockEntity made = maker.newBlockEntity(BlockPos.ZERO, state);
                    if (made != null && !made.getType().isValid(state)) {
                        wrong.add(block.getId() + " makes "
                                + BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(made.getType()));
                    }
                }
            }
        }
        report(helper, wrong, "not accepted by the block entity they make");
    }

    /**
     * A block drawn with GeckoLib has the model, the atlas and the animation its look names for the entity it makes,
     * and its item, which shows the machine in a slot, is drawn with that very model.
     */
    @GameTest(template = ARENA)
    public static void declaredGeoBlocks_haveTheFilesTheirLookNames(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        int drawn = 0;
        for (final ModContent content : ModContent.all()) {
            for (final BlockEntry<?> block : content.declaredBlocks()) {
                if (block.geoLook().isEmpty()) {
                    continue;
                }
                drawn++;
                final BlockState state = block.get().defaultBlockState();
                final BlockEntity made = block.get() instanceof EntityBlock maker
                        ? maker.newBlockEntity(BlockPos.ZERO, state) : null;
                if (made == null) {
                    wrong.add(block.getId() + " is drawn by a block entity it does not make");
                    continue;
                }
                final List<ResourceLocation> files;
                try {
                    files = filesOf(block.geoLook().get(), made);
                } catch (final ClassCastException e) {
                    wrong.add(block.getId() + " is drawn as a family its block entity is not of");
                    continue;
                }
                files.stream().filter(file -> !exists(file))
                        .forEach(file -> wrong.add(block.getId() + " has no " + file));
                if (block.hasItem() && block.item() instanceof CabinetBlockItem cabinet
                        && !cabinet.modelResource().equals(files.getFirst())) {
                    wrong.add(block.getId() + " shows " + cabinet.modelResource() + " in a slot, not "
                            + files.getFirst());
                }
            }
        }
        if (drawn == 0) {
            wrong.add("no block declares how GeckoLib draws it");
        }
        report(helper, wrong, "GeckoLib looks without their files");
    }

    /**
     * Every part a small computer or a Mainframe takes is drawn inside it by a model, its own or the one of the part it
     * is drawn as, its processor's cooler and its case fans too: a case brings neither of its own.
     */
    @GameTest(template = ARENA)
    public static void installableParts_haveTheModelsTheComputersDrawThemBy(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        int parts = 0;
        for (final Item item : BuiltInRegistries.ITEM) {
            final ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (!JsComputers.MODID.equals(id.getNamespace()) || !installable(item)) {
                continue;
            }
            parts++;
            partFiles(OwnHardware.modelOf(id).getPath()).stream().filter(file -> !exists(file))
                    .forEach(file -> wrong.add(id + " has no " + file));
        }
        if (parts == 0) {
            wrong.add("no item goes into a small computer");
        }
        report(helper, wrong, "parts the computers cannot draw");
    }

    /**
     * Every board a small computer's case holds carries a seat for each of its processors and one for its memory, the
     * places its parts are drawn on: a part with no seat to stand on is not drawn at all.
     */
    @GameTest(template = ARENA)
    public static void smallComputerBoards_haveASeatForEachProcessorAndTheirMemory(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        int boards = 0;
        for (final Item item : BuiltInRegistries.ITEM) {
            final ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            final HardwareRegistry.Part part = HardwareRegistry.part(item);
            if (!JsComputers.MODID.equals(id.getNamespace()) || part == null
                    || !(part.spec() instanceof MotherboardSpec board) || !SMALL_BOARDS.contains(board.formFactor())) {
                continue;
            }
            boards++;
            final Path model = resource(JsComputers.MODID, "geo", "part", OwnHardware.modelOf(id).getPath()
                    + ".geo.json");
            if (!Files.exists(model)) {
                continue;
            }
            final Set<String> bones = boneNames(model);
            for (int k = 0; k < board.cpuSlots(); k++) {
                final String seat = k == 0 ? "seat_cpu" : "seat_cpu_" + k;
                if (!bones.contains(seat)) {
                    wrong.add(id + " has no " + seat);
                }
            }
            if (!bones.contains("seat_ram_0")) {
                wrong.add(id + " has no seat_ram_0");
            }
        }
        if (boards == 0) {
            wrong.add("no board goes into a small computer");
        }
        report(helper, wrong, "seats missing on the boards");
    }

    /** Every program says what it does, in the language file, where its install disc and the lists show it. */
    @GameTest(template = ARENA)
    public static void programs_sayWhatTheyDo(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final ProgramSpec program : OsBootstrap.builtinPrograms()) {
            if (program.description().isBlank() || !Language.getInstance().has(program.descriptionKey())) {
                wrong.add(program.id().toString());
            }
        }
        report(helper, wrong, "programs saying nothing about what they do");
    }

    private static void report(final GameTestHelper helper, final List<String> wrong, final String what) {
        if (!wrong.isEmpty()) {
            helper.fail(wrong.size() + " " + what + ": " + wrong);
        }
        helper.succeed();
    }

    /** A file in the mod's own resources, whether written by hand or generated. */
    private static Path resource(final String mod, final String... path) {
        final String[] full = new String[path.length + 2];
        full[0] = "assets";
        full[1] = mod;
        System.arraycopy(path, 0, full, 2, path.length);
        return ModList.get().getModFileById(mod).getFile().findResource(full);
    }

    /* The model, the atlas and the animation a look names for what a block makes; a look of another family throws. */
    @SuppressWarnings("unchecked")
    private static List<ResourceLocation> filesOf(final GeoLook<?> look, final BlockEntity made) {
        final GeoLook<Object> family = (GeoLook<Object>) look;
        return List.of(family.modelOf(made), family.textureOf(made), family.animationFile());
    }

    /**
     * Whether a computer takes the item and draws it: a board of the forms a small computer's cases hold, for one
     * processor or two, a Mainframe's MTX board, or any other part.
     */
    private static boolean installable(final Item item) {
        final HardwareRegistry.Part part = HardwareRegistry.part(item);
        if (part != null && part.spec() instanceof MotherboardSpec board) {
            return SMALL_BOARDS.contains(board.formFactor()) || board.formFactor() == FormFactor.MTX;
        }
        // A quantum processor module goes into the quantum computer's chandelier, never into a computer's case.
        return part != null && part.kind() != HardwareRegistry.Kind.QUANTUM_MODULE;
    }

    /** The model a part is drawn by inside a computer, and its atlas. */
    private static List<ResourceLocation> partFiles(final String part) {
        return List.of(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "geo/part/" + part + ".geo.json"),
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/model/part/" + part + ".png"));
    }

    /** The names of the bones a GeckoLib model file declares. */
    private static Set<String> boneNames(final Path model) {
        final Set<String> names = new HashSet<>();
        try (Reader reader = Files.newBufferedReader(model)) {
            final JsonObject geometry = JsonParser.parseReader(reader).getAsJsonObject()
                    .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            for (final JsonElement bone : geometry.getAsJsonArray("bones")) {
                names.add(bone.getAsJsonObject().get("name").getAsString());
            }
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        return names;
    }

    /** Whether a file of a mod's assets is there. */
    private static boolean exists(final ResourceLocation file) {
        return Files.exists(resource(file.getNamespace(), file.getPath().split("/")));
    }

    /** The names of the JSON files in a folder of the mod's resources, without the extension. */
    private static List<String> fileNames(final Path folder) {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(".json"))
                    .map(name -> name.substring(0, name.length() - ".json".length()))
                    .toList();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
