/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.player;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.os.KernelDef;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The kernel of its own a player's system declared (computers/docs/design/player-systems.md), as both the server and
 * the clients know it: where its folders stand and what its disks are formatted with are read off it on either side.
 *
 * @param system the system it is the kernel of
 * @param kernel how its file system, scheduler and shell read
 * @param files  the file system it chose, by its word
 */
public record OwnKernel(ResourceLocation system, KernelDef kernel, String files) {

    public static final Codec<OwnKernel> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ResourceLocation.CODEC.fieldOf("system").forGetter(OwnKernel::system),
            KernelDef.CODEC.fieldOf("kernel").forGetter(OwnKernel::kernel),
            Codec.STRING.fieldOf("files").forGetter(OwnKernel::files)
    ).apply(inst, OwnKernel::new));

    /** The kernel of its own {@code system} declared, or null for one on a kernel of the mod's. */
    @Nullable
    static OwnKernel of(final PlayerSystem system) {
        final KernelDef kernel = system.ownKernel();
        return kernel == null ? null : new OwnKernel(system.id(), kernel, system.facts().kernel().fileSystem());
    }
}
