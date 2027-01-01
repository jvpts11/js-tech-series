/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.chain;

import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.client.ModelFacts;
import dev.jstech.core.client.machine.MachineWork;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitModel;
import dev.jstech.core.machine.WorkChannels;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelBone;
import dev.jstech.core.model.ModelData;
import dev.jstech.core.model.ModelPose;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import org.jetbrains.annotations.Nullable;

/**
 * Draws a formed chain machine from its terminal, as its approved mock draws it (computers/docs/design/survival.md):
 * its model over the whole machine, standing still at rest, and as it works beginning, going round its loop and
 * ending; the very things the recipe takes and makes carried on its bones, whole and in pieces; what stands for them
 * painted in their colours; only the bones of the form its charge falls in; and, while it works, what it gives off.
 * Nothing is drawn while it is not formed: its blocks show.
 */
public final class ChainMachineRenderer implements IKitDriver<ChainMachineBlockEntity> {

    private static final String MODE = "mode_";
    private static final String TINT = "_tint_";
    private static final String GLOW = "_glow";
    /* A liquid of its own that the work may not have: its bones are then not there. */
    private static final String LIQUID = "liquid";
    private static final int OPAQUE = 0xFF000000;
    private static final int WHITE = 0xFFFFFF;
    /* What each bone of a machine's model is for, worked out once from their names. */
    private static final ModelFacts<List<Role>> ROLES = new ModelFacts<>(ChainMachineRenderer::rolesOf);

    private ChainMachineRenderer() {
    }

    /** The renderer of {@code machine}'s terminal. */
    public static BlockEntityRenderer<ChainMachineBlockEntity> create(final ChainMachine machine) {
        return KitBlockEntityRenderer.<ChainMachineBlockEntity>formedOnly(machine.modelId())
                .driver(new ChainMachineRenderer())
                .carried((terminal, channel) -> ChainWork.of(terminal).channels().item(channel))
                .mostlyStill(ChainMachineRenderer::moving, ChainMachineRenderer::look)
                .build();
    }

    /**
     * The bones of a machine's model that do not stand still: those its stages move and those painted in a colour of
     * its work.
     */
    public static Set<String> moving(final KitModel model) {
        final Set<String> moving = model.animatedBones();
        model.data().bones().stream().map(ModelBone::name).filter(bone -> bone.contains(TINT)).forEach(moving::add);
        return moving;
    }

    /** How a machine looks standing still, as one number: the form its charge falls in, whose bones alone show. */
    public static long look(final ChainMachineBlockEntity terminal) {
        return ChainWork.of(terminal).channels().mode().hashCode();
    }

    @Override
    public void drive(final ChainMachineBlockEntity terminal, final ModelAnimator animator, final double seconds) {
        final MachineWork work = ChainWork.of(terminal);
        animator.stage(work.stages(), seconds);
        work.drawn();
    }

    @Override
    public void move(final ChainMachineBlockEntity terminal, final ModelPose pose, final double seconds) {
        final WorkChannels channels = ChainWork.of(terminal).channels();
        final String mode = MODE + channels.mode() + "_";
        for (final Role bone : ROLES.of(pose.model())) {
            if (bone.moded() && !bone.name().startsWith(mode)) {
                pose.setHidden(bone.index(), true);
            }
            if (bone.channel() == null) {
                continue;
            }
            if (bone.channel().startsWith(LIQUID) && !channels.colours().containsKey(bone.channel())) {
                pose.setHidden(bone.index(), true);
            }
            pose.setTint(bone.index(), OPAQUE | channels.colour(bone.channel(), WHITE));
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    /* The bones of a model that are ever hidden or painted, from their names. */
    private static List<Role> rolesOf(final ModelData model) {
        final List<Role> roles = new ArrayList<>();
        for (int bone = 0; bone < model.bones().size(); bone++) {
            final String name = model.bones().get(bone).name();
            final int at = name.indexOf(TINT);
            final Role role = new Role(bone, name, name.startsWith(MODE), at < 0 ? null
                    : name.substring(at + TINT.length()).replace(GLOW, ""));
            if (role.moded() || role.channel() != null) {
                roles.add(role);
            }
        }
        return List.copyOf(roles);
    }

    /* What a bone is for: whether it is one form's of a charge, and the channel it is painted by, or none. */
    private record Role(int index, String name, boolean moded, @Nullable String channel) {
    }
}
