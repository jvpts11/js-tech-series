/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.computers.mainframe.IMainframeModule;
import dev.jstech.computers.mainframe.MainframeModuleChain;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.core.id.StableNames;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The rows of the Mainframe a module stands at, as its window draws them: the kinds along each side from the cabinet
 * out, and where the module itself is. One right past a full row is shown at the place it would have taken; one that
 * stands at no Mainframe has no rows at all.
 *
 * @param left  the kinds of the modules along the left side, by their serialized names, from the cabinet out
 * @param right the same along the right side
 * @param side  the side the module is on, by its id; 0 at no Mainframe
 * @param place its place along that side, from 1
 * @param loose whether it is docked on nothing
 */
public record ModuleRow(List<String> left, List<String> right, int side, int place, boolean loose) {

    /** At no Mainframe. */
    public static final ModuleRow NOWHERE = new ModuleRow(List.of(), List.of(), 0, 0, true);

    private static final int MOST_A_SIDE = 8;
    private static final int MOST_NAME = 64;
    private static final StableNames<MainframeModuleKind> KIND_NAMES = StableNames.of(MainframeModuleKind.class);

    private static final StreamCodec<RegistryFriendlyByteBuf, List<String>> KINDS = ByteBufCodecs.stringUtf8(MOST_NAME)
            .<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(MOST_A_SIDE));
    public static final StreamCodec<RegistryFriendlyByteBuf, ModuleRow> STREAM_CODEC = StreamCodec.composite(
            KINDS, ModuleRow::left,
            KINDS, ModuleRow::right,
            ByteBufCodecs.VAR_INT, ModuleRow::side,
            ByteBufCodecs.VAR_INT, ModuleRow::place,
            ByteBufCodecs.BOOL, ModuleRow::loose,
            ModuleRow::new);

    public ModuleRow {
        left = List.copyOf(left);
        right = List.copyOf(right);
    }

    /** The rows that module stands at now. */
    public static ModuleRow of(final Level level, final IMainframeModule module) {
        final MainframeModuleChain.Standing at = MainframeModuleChain.standingOf(level, module);
        return at == null ? NOWHERE : new ModuleRow(kinds(level, at, MainframeSide.LEFT),
                kinds(level, at, MainframeSide.RIGHT), at.side().id(), at.place(), at.loose());
    }

    /** Whether there is a Mainframe there at all. */
    public boolean atAMainframe() {
        return this.side != 0;
    }

    /** How many modules are docked along that side. */
    public int count(final MainframeSide along) {
        return this.row(along).size();
    }

    /** The kind at {@code place} along that side, or null where none stands. */
    @Nullable
    public MainframeModuleKind kindAt(final MainframeSide along, final int at) {
        final List<String> row = this.row(along);
        return at >= 1 && at <= row.size() ? KIND_NAMES.byName(row.get(at - 1), MainframeModuleKind.BROUGHT) : null;
    }

    /** Whether the module this was read from is the one at {@code place} along that side. */
    public boolean isHere(final MainframeSide along, final int at) {
        return this.side == along.id() && this.place == at;
    }

    private List<String> row(final MainframeSide along) {
        return along == MainframeSide.LEFT ? this.left : this.right;
    }

    private static List<String> kinds(final Level level, final MainframeModuleChain.Standing at,
                                      final MainframeSide along) {
        return MainframeModuleChain.row(level, at.mainframe(), along).stream()
                .map(one -> one.kind().serializedName()).toList();
    }
}
