/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

/**
 * Reads USD, the scenes Pixar's format carries between Blender, Maya, Houdini and the rest: a layer as text
 * ({@code .usda}), in binary ({@code .usdc}), or packed with its pictures ({@code .usdz}, its first layer the stage's);
 * the prims it references, in itself or in other files beside it or in its package, taken in where they are
 * referenced; and the stage made a model ({@link UsdScene}). Sublayers, variants other than the default, payloads
 * loaded later and the other arcs of composition are let go. Pure.
 */
public final class UsdReader {

    private final Function<String, byte[]> files;
    private final Map<String, UsdPrim> layers = new HashMap<>();
    /* The looks taken in from outside the prims referenced: a number for each layer, those taken, those still to be. */
    private final Map<UsdPrim, Integer> numbers = new IdentityHashMap<>();
    private final Set<UsdPrim> taken = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Deque<Runnable> outside = new ArrayDeque<>();

    private static final int MOST_DEPTH = 8;
    private static final List<String> LAYER_ENDINGS = List.of(".usda", ".usdc", ".usd");
    /* What a look is joined by: a mesh's binding to its material, and a material's and a shader's connections. */
    private static final List<String> LOOKS = List.of("material:binding", "inputs:", "outputs:");
    /* The prim the looks taken in from outside are kept under. */
    private static final String OUTSIDE = "__jstech_outside";

    private UsdReader(final Function<String, byte[]> files) {
        this.files = files;
    }

    /**
     * The model a USD file holds.
     *
     * @param beside the bytes of a file the stage names beside it, by the path it writes; null for one not there
     * @throws ModelFormatException when it is not one
     */
    public static ModelData read(final String name, final byte[] bytes, final Function<String, byte[]> beside) {
        byte[] layer = bytes;
        Function<String, byte[]> files = beside;
        if (bytes.length > 2 && bytes[0] == 'P' && bytes[1] == 'K') {
            final PackageFiles packed = PackageFiles.of(name, bytes);
            String first = null;
            for (final String path : packed.paths()) {
                if (LAYER_ENDINGS.stream().anyMatch(path::endsWith)) {
                    first = path;
                    break;
                }
            }
            if (first == null) {
                throw new ModelFormatException("the USD package " + name + " holds no layer");
            }
            final String root = first;
            layer = packed.file(root).orElseThrow();
            files = path -> packed.file(PackageFiles.resolve(root, strip(path))).orElseGet(() -> beside.apply(path));
        }
        final Function<String, byte[]> found = files;
        final UsdReader reader = new UsdReader(found);
        final UsdPrim stage = reader.layer(name, layer);
        reader.compose(stage, stage, 0);
        return new UsdScene(name, stage, path -> found.apply(strip(path))).model();
    }

    /** Whether {@code bytes} begin as a USD layer or package does. */
    public static boolean readsUsd(final byte[] bytes) {
        return UsdCrate.isCrate(bytes) || UsdaParser.isText(bytes)
                || bytes.length > 2 && bytes[0] == 'P' && bytes[1] == 'K';
    }

    private UsdPrim layer(final String name, final byte[] bytes) {
        if (UsdCrate.isCrate(bytes)) {
            return UsdCrate.read(name, bytes);
        }
        if (UsdaParser.isText(bytes)) {
            return UsdaParser.parse(name, new String(bytes, StandardCharsets.UTF_8));
        }
        throw new ModelFormatException("the file " + name + " is not a USD layer");
    }

    /* Takes the prims every prim references into it, in the same layer or another, deepest first. */
    private void compose(final UsdPrim stage, final UsdPrim prim, final int depth) {
        if (depth > MOST_DEPTH) {
            return;
        }
        for (final Reference reference : references(prim.metadata.get("references"))) {
            final UsdPrim source = source(stage, reference);
            if (source != null && source != prim) {
                final UsdPrim layer = reference.asset().isEmpty() ? stage
                        : this.layers.get(reference.asset().toLowerCase(Locale.ROOT));
                merge(prim, source, new Moved(stage, layer, source.path, prim.path));
                while (!this.outside.isEmpty()) {
                    this.outside.removeFirst().run();
                }
            }
        }
        for (final UsdPrim child : new ArrayList<>(prim.children)) {
            compose(stage, child, depth + 1);
        }
    }

    /* The prim a reference names: in this stage, or the default prim of another layer, or one at its path there. */
    @Nullable
    private UsdPrim source(final UsdPrim stage, final Reference reference) {
        UsdPrim layer = stage;
        if (!reference.asset().isEmpty()) {
            final String key = reference.asset().toLowerCase(Locale.ROOT);
            if (!this.layers.containsKey(key)) {
                final byte[] bytes = this.files.apply(strip(reference.asset()));
                final UsdPrim read = bytes == null ? null : layer(reference.asset(), bytes);
                // Kept before its own references are taken in: a layer they lead to, or one leading back, finds it.
                this.layers.put(key, read);
                if (read != null) {
                    compose(read, read, 1);
                }
            }
            layer = this.layers.get(key);
            if (layer == null) {
                return null;
            }
        }
        if (!reference.path().isEmpty()) {
            return layer.find(reference.path());
        }
        final Object named = layer.metadata.get("defaultPrim");
        if (named != null) {
            return layer.find("/" + named);
        }
        return layer.children.isEmpty() ? null : layer.children.getFirst();
    }

    /*
     * Takes {@code source}'s properties and children into {@code into} where it has none of its own, every path
     * within the source made the same path within the prim.
     */
    private void merge(final UsdPrim into, final UsdPrim source, final Moved moved) {
        if (into.type.isEmpty()) {
            into.type = source.type;
        }
        // An over says nothing of whether the prim is there: what it takes in says it.
        if (into.specifier.equals("over") && source.specifier.equals("def")) {
            into.specifier = source.specifier;
        }
        source.metadata.forEach(into.metadata::putIfAbsent);
        source.properties.forEach((propertyName, property) -> {
            if (into.properties.containsKey(propertyName)) {
                return;
            }
            final UsdPrim.Property copy = into.property(propertyName);
            copy.typeName = property.typeName;
            copy.value = property.value;
            copy.relationship = property.relationship;
            copy.samples.putAll(property.samples);
            copy.metadata.putAll(property.metadata);
            final boolean look = LOOKS.stream().anyMatch(propertyName::startsWith);
            for (final String target : property.targets) {
                copy.targets.add(within(target, moved.from()) ? moved(target, moved.from(), moved.to())
                        : look && moved.layer() != moved.stage() ? takeIn(target, moved) : target);
            }
        });
        for (final UsdPrim child : source.children) {
            final boolean there = into.children.stream().anyMatch(own -> own.name.equals(child.name));
            final UsdPrim made = into.child(child.name);
            if (!there) {
                made.specifier = child.specifier;
            }
            merge(made, child, moved);
        }
    }

    /*
     * Where a look that {@code target} names, outside the prim taken in from another layer, is in this stage: the
     * material a mesh is bound to, or a shader one is joined to, standing beside the prim there. It is taken in too,
     * under a prim of the reader's own that places nothing, or the mesh would lose its look.
     */
    private String takeIn(final String target, final Moved moved) {
        final int property = target.indexOf('.', target.lastIndexOf('/') + 1);
        final String path = property < 0 ? target : target.substring(0, property);
        final UsdPrim there = moved.layer().find(path);
        if (there == null || there == moved.layer()) {
            return target;
        }
        final UsdPrim held = moved.stage().child(OUTSIDE);
        held.specifier = "class";
        UsdPrim here = held.child("layer_" + this.numbers.computeIfAbsent(moved.layer(), key -> this.numbers.size()));
        for (final String name : there.path.substring(1).split("/")) {
            here = here.child(name);
        }
        if (this.taken.add(here)) {
            // Left for after this one: a chain of shaders each joined to the next may be as long as its file.
            final UsdPrim into = here;
            this.outside.addLast(() -> merge(into, there, new Moved(moved.stage(), moved.layer(), there.path,
                    into.path)));
        }
        return property < 0 ? here.path : here.path + target.substring(property);
    }

    /* Whether {@code target} names the prim at {@code root}, one under it, or a property of either. */
    private static boolean within(final String target, final String root) {
        return root.equals("/") || target.equals(root) || target.startsWith(root + "/")
                || target.startsWith(root + ".");
    }

    /* {@code target}, within {@code from}, as the same path within {@code to}. */
    private static String moved(final String target, final String from, final String to) {
        return to + (from.equals("/") ? target : target.substring(from.length()));
    }

    /* The references a prim's metadata writes, in either layer's way: paths, assets, or "asset@path". */
    private static List<Reference> references(@Nullable final Object written) {
        final List<Reference> out = new ArrayList<>();
        if (written instanceof List<?> list) {
            for (final Object each : list) {
                out.addAll(references(each));
            }
        } else if (written instanceof UsdPrim.Asset asset) {
            out.add(new Reference(asset.path(), asset.prim()));
        } else if (written instanceof String text) {
            final int at = text.indexOf('@');
            if (at >= 0) {
                out.add(new Reference(text.substring(0, at), text.substring(at + 1)));
            } else if (text.startsWith("/")) {
                out.add(new Reference("", text));
            }
        }
        return out;
    }

    /* A path as the file writes it, without the "./" before it. */
    private static String strip(final String path) {
        return path.startsWith("./") ? path.substring(2) : path;
    }

    /* A reference: the asset it is in, empty for this stage, and the path of the prim, empty for its default. */
    private record Reference(String asset, String path) {
    }

    /* A prim being taken into {@code stage} from {@code layer}, the stage itself or another: from there, to here. */
    private record Moved(UsdPrim stage, UsdPrim layer, String from, String to) {
    }
}
