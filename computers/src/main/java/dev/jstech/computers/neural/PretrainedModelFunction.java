/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ContextWindow;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.ModelRoom;
import dev.jstech.computers.ai.SampleAccuracy;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.MachineSeal;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * {@code jsc:pretrained_model} (computers/docs/design/ai.md): the loot function any mod or data pack puts on a medium
 * in a loot table, so a chest holds "a USB stick with a model". The model's architecture, the items it knows (always
 * on the AI's list), its accuracy and its size are as the table says, or chosen at random. Its context window is the
 * longest the hardware of its era holds beside its weights ({@link ModelRoom}), and it knows only what that window
 * makes: the era is the one the table says the place is of, its architecture's own when it says none, and a later one
 * for a model too big for that. The model is written on the medium as a file, which an AI Server's media slot loads. A
 * language model another mod brings is left the same way, named by its id, and then the table says nothing else of it:
 * it comes trained, with the longest window it takes.
 *
 * <pre>
 * {"function": "jsc:pretrained_model", "architecture": "moe", "items": ["minecraft:iron_ingot"],
 *  "accuracy": 0.95, "parameters": 47000000000, "era": "advanced"}
 * {"function": "jsc:pretrained_model", "language": "mymod:babble"}
 * </pre>
 */
public final class PretrainedModelFunction extends LootItemConditionalFunction {

    private final Optional<String> architecture;
    private final List<String> items;
    private final Optional<Float> accuracy;
    private final Optional<Long> parameters;
    private final Optional<ResourceLocation> language;
    private final Optional<Era> era;

    public static final MapCodec<PretrainedModelFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            commonFields(instance).and(instance.group(
                    Codec.STRING.optionalFieldOf("architecture").forGetter(f -> f.architecture),
                    Codec.STRING.listOf().optionalFieldOf("items", List.of()).forGetter(f -> f.items),
                    Codec.floatRange(0F, 1F).optionalFieldOf("accuracy").forGetter(f -> f.accuracy),
                    Codec.LONG.optionalFieldOf("parameters").forGetter(f -> f.parameters),
                    ResourceLocation.CODEC.optionalFieldOf("language").forGetter(f -> f.language),
                    EraCodecs.CODEC.optionalFieldOf("era").forGetter(f -> f.era)))
                    .apply(instance, PretrainedModelFunction::new));
    /** The folder a found model is written in on its medium. */
    public static final String FOLDER = "models";

    private static final DeferredRegister<LootItemFunctionType<?>> FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, JsComputers.MODID);
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<PretrainedModelFunction>> TYPE =
            FUNCTIONS.register("pretrained_model", () -> new LootItemFunctionType<>(CODEC));
    /* The architectures a found model is of when the table says none: the ones that generate. */
    private static final List<Architecture> FOUND = List.of(Architecture.CNN, Architecture.DBN, Architecture.VAE,
            Architecture.GAN, Architecture.TRANSFORMER, Architecture.MOE, Architecture.SSM);
    /* How many times what its items take a model of no said size has, at random between the two. */
    private static final int LEAST_TIMES = 2;
    private static final int MOST_TIMES = 9;

    private PretrainedModelFunction(final List<LootItemCondition> conditions, final Optional<String> architecture,
                                    final List<String> items, final Optional<Float> accuracy,
                                    final Optional<Long> parameters, final Optional<ResourceLocation> language,
                                    final Optional<Era> era) {
        super(conditions);
        this.architecture = architecture;
        this.items = List.copyOf(items);
        this.accuracy = accuracy;
        this.parameters = parameters;
        this.language = language;
        this.era = era;
    }

    /** Registers the function's type on the mod bus. */
    public static void register(final IEventBus modBus) {
        FUNCTIONS.register(modBus);
    }

    /** The function as a table gives it with nothing said: every part of the model chosen at random. */
    public static LootItemConditionalFunction.Builder<?> builder() {
        return simpleBuilder(conditions -> new PretrainedModelFunction(conditions, Optional.empty(), List.of(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));
    }

    /** The same for a place of {@code era}, whose hardware the model is made for. */
    public static LootItemConditionalFunction.Builder<?> builder(final Era era) {
        return simpleBuilder(conditions -> new PretrainedModelFunction(conditions, Optional.empty(), List.of(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(era)));
    }

    /**
     * The function for one of the largest models of {@code era}: how good and how big it is said, the rest at random.
     */
    public static LootItemConditionalFunction.Builder<?> large(final Era era, final float accuracy,
                                                               final long parameters) {
        return simpleBuilder(conditions -> new PretrainedModelFunction(conditions, Optional.empty(), List.of(),
                Optional.of(accuracy), Optional.of(parameters), Optional.empty(), Optional.of(era)));
    }

    /** The name a found model's file goes by: its first item and its architecture, {@code iron-ingot-moe}. */
    public static String fileStem(final String item, final Architecture architecture) {
        return shortName(item) + "-" + architecture.serializedName();
    }

    /** The medium with a model's file written on it, in the folder of models. */
    static ItemStack carrying(final ItemStack stack, final String stem, final String file) {
        final ItemStack out = stack.copy();
        out.set(ComputingComponents.CARRIED_MODEL.get(), file);
        DiskFiles.set(out, DiskFiles.of(out).with(new StoredFile(FOLDER + "/" + stem + "." + ModelFile.EXTENSION,
                FileType.MDL, MachineSeal.sealed(FileType.MDL, file))));
        return out;
    }

    @Override
    public LootItemFunctionType<PretrainedModelFunction> getType() {
        return TYPE.get();
    }

    @Override
    protected ItemStack run(final ItemStack stack, final LootContext context) {
        if (language.isPresent()) {
            // A table naming a model of a mod that is not installed leaves the medium empty.
            return SpokenModels.get(language.get()).map(model -> SpokenModels.on(stack, model,
                    model.largestWindow())).orElse(stack);
        }
        final RandomSource random = context.getRandom();
        // A model is found knowing only what it could make: the items the window its era's hardware holds takes.
        final List<Architecture> able = new ArrayList<>();
        for (final Architecture each : FOUND) {
            if (!fitting(window(each, largest(each))).isEmpty()) {
                able.add(each);
            }
        }
        final Architecture built = architecture.map(Architecture::named).filter(Architecture::generates)
                .orElse(able.isEmpty() ? null : able.get(random.nextInt(able.size())));
        if (built == null) {
            return stack;
        }
        final List<String> fits = fitting(window(built, largest(built)));
        final List<String> known = new ArrayList<>();
        for (final String item : items) {
            if (fits.contains(item)) {
                known.add(item);
            }
        }
        if (known.isEmpty() && !fits.isEmpty()) {
            known.add(fits.get(random.nextInt(fits.size())));
        }
        if (known.isEmpty()) {
            return stack;
        }
        final long size = parameters.orElse(Math.max(1L, built.paramsPerItem() * known.size()
                * (LEAST_TIMES + random.nextInt(MOST_TIMES - LEAST_TIMES + 1))));
        final int bp = accuracy.map(a -> Math.round(a * 10_000F)).orElse(SampleAccuracy.bp(256L
                + random.nextInt(4_096)));
        final List<ModelFile.Known> knows = new ArrayList<>();
        for (final String item : known) {
            knows.add(new ModelFile.Known(item, Math.min(built.ceilingBp(), bp), 1_024L, ModelFile.Use.GENERATES));
        }
        final String stem = fileStem(known.getFirst(), built);
        final ModelFile model = new ModelFile(UUID.randomUUID(), title(known.getFirst()), "item:" + known.getFirst(),
                "#e8e0f6", built, size, window(built, size), knows, 1_024L * known.size(), 0L, "",
                ModelFile.WRITTEN, List.of());
        return carrying(stack, stem, model.write());
    }

    /* The longest window a model of {@code size} on {@code built} has on the hardware it is made for. */
    private long window(final Architecture built, final long size) {
        return ModelRoom.window(built, size, ModelRoom.eraOf(era.orElse(built.era()), built, largest(built)));
    }

    /* The most parameters the model may turn out to have, before what it knows is chosen. */
    private long largest(final Architecture built) {
        return parameters.orElse(Math.max(1L, built.paramsPerItem() * Math.max(1, items.size()) * MOST_TIMES));
    }

    private static String shortName(final String item) {
        final int colon = item.indexOf(':');
        return (colon < 0 ? item : item.substring(colon + 1)).replace('_', '-');
    }

    /* The items on the AI's list whose tokens a window of {@code window} takes: all the model could ever make. */
    private static List<String> fitting(final long window) {
        final List<String> out = new ArrayList<>();
        for (final Map.Entry<String, Long> entry : AiSettings.list().all().entrySet()) {
            if (ContextWindow.fits(entry.getValue(), window)) {
                out.add(entry.getKey());
            }
        }
        return out;
    }

    /* A found model's name, after what it knows: "Iron Ingot Model". */
    private static String title(final String item) {
        final StringBuilder out = new StringBuilder();
        for (final String word : shortName(item).split("-")) {
            if (!word.isEmpty()) {
                out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1)).append(' ');
            }
        }
        return out.append("Model").toString();
    }
}
