/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.registry.ClientHook;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.seismic.SeismicMapData;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * A Seismic Map (computers/docs/design/servers-and-racks.md): a survey's ore printed on parchment, with its square and
 * the band of heights it was cut through. Its tooltip says where it lies; used, it opens to be read; in the hand and in
 * an item frame it shows its picture, as a map does.
 */
@TextHolder
public class SeismicMapItem extends Item {

    private static final TextKey BLANK = TextKey.of("jsc.seismic_map.blank", "A blank Seismic Map");
    private static final TextKey AREA = TextKey.of("jsc.seismic_map.area", "x %s to %s, z %s to %s");
    private static final TextKey BAND = TextKey.of("jsc.seismic_map.band", "y %s to %s, %s by %s blocks");
    private static final ClientHook<IReader> READER = new ClientHook<>();

    public SeismicMapItem(final Properties properties) {
        super(properties);
    }

    /** What {@code stack} carries, if it carries a map. */
    public static Optional<SeismicMapData> data(final ItemStack stack) {
        final String text = stack.get(ComputingComponents.SEISMIC_MAP.get());
        return text == null ? Optional.empty() : SeismicMapData.decode(text);
    }

    /** Sets what opens a map to be read, on the client. */
    public static void reader(final IReader reader) {
        READER.set(reader);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            data(stack).ifPresent(map -> READER.ifPresent(reader -> reader.read(map)));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        final Optional<SeismicMapData> map = data(stack);
        if (map.isEmpty()) {
            tooltip.add(GameText.component(BLANK).withStyle(ChatFormatting.GRAY));
            return;
        }
        final SeismicMapData m = map.get();
        tooltip.add(Component.literal(m.title()).withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(AREA.with(m.x0(), m.x0() + m.side() - 1, m.z0(), m.z0() + m.side() - 1))
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(GameText.component(BAND.with(m.yLow(), m.yHigh(), m.side(), m.side()))
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    /** What opens a Seismic Map to be read: a screen, on the client. */
    @FunctionalInterface
    public interface IReader {
        void read(SeismicMapData map);
    }
}
