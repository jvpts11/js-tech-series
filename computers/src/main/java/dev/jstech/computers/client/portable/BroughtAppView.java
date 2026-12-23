/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.api.client.IPhoneScreen;
import dev.jstech.computers.api.client.PhoneApp;
import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.portable.MobileApp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * An app another mod brings, on the screen of the portable it is open on (computers/docs/design/api.md): the mod draws
 * it, on a page that draws what the systems draw as the device's own does.
 */
public final class BroughtAppView {

    /* What the systems' own rows leave at either side, which a button a mod places keeps to as well. */
    private static final float MARGIN = 8.0F;

    private static final Map<String, Supplier<? extends PhoneApp>> MADE_BY = new HashMap<>();
    /* The apps as they are on each device, by the device and the app. */
    private static final Map<OnDevice, PhoneApp> OPEN = new HashMap<>();

    private BroughtAppView() {
    }

    /** Says what the app of that id is. */
    public static void register(final ResourceLocation id, final Supplier<? extends PhoneApp> made) {
        MADE_BY.put(id.toString(), made);
    }

    /** The app {@code id} as it is on that device, or null for one no mod brought. */
    @Nullable
    static PhoneApp on(final UUID device, @Nullable final String id) {
        final Supplier<? extends PhoneApp> made = id == null ? null : MADE_BY.get(id);
        return made == null ? null : OPEN.computeIfAbsent(new OnDevice(device, id), any -> made.get());
    }

    /** Draws it on {@code page}, over the ground of its device's look. */
    static void paint(final AppPage page, final PhoneApp app) {
        app.draw(new Screen(page));
    }

    /** What is typed goes to {@code app}. */
    static IMobileTyping typing(final PhoneApp app) {
        return new IMobileTyping() {

            @Override
            public boolean type(final char letter) {
                return app.typed(letter);
            }

            @Override
            public boolean erase() {
                return app.erased();
            }

            @Override
            public boolean enter() {
                return app.entered();
            }

            @Override
            public boolean back() {
                return app.back();
            }
        };
    }

    /** Lets every one go, as the player leaves the world. */
    static void forget() {
        OPEN.clear();
    }

    private record OnDevice(UUID device, String app) {
    }

    /* The page as the mod sees it, over the canvas and the kit every app of this mod's draws with. */
    private record Screen(AppPage page) implements IPhoneScreen {

        @Override
        public UUID device() {
            return page.device();
        }

        @Override
        public float width() {
            return page.width();
        }

        @Override
        public float margin() {
            return MARGIN;
        }

        @Override
        public float top() {
            return page.top();
        }

        @Override
        public float bottom() {
            return page.bottom();
        }

        @Override
        public boolean dark() {
            return page.kit().dark(MobileApp.PLAYER);
        }

        @Override
        public int ink() {
            return page.kit().ink(Tone.TEXT);
        }

        @Override
        public int dim() {
            return page.kit().ink(Tone.DIM);
        }

        @Override
        public int accent() {
            return page.kit().ink(Tone.ACCENT);
        }

        @Override
        public float heading(final String title) {
            return page.kit().heading(page.c(), page.top(), title);
        }

        @Override
        public float section(final float y, final String label) {
            return page.kit().section(page.c(), y, label);
        }

        @Override
        public float row(final float y, final String name, final String value, @Nullable final Runnable pressed) {
            return page.kit().row(page.c(), y, null, name, value, Tone.DIM, pressed == null ? null
                    : MobileTap.run(pressed), false);
        }

        @Override
        public float toggle(final float y, final String label, final boolean on, final Runnable pressed) {
            return page.kit().toggle(page.c(), y, label, on, MobileTap.run(pressed));
        }

        @Override
        public float button(final float x, final float y, final float width, final String label, final boolean main,
                            final Runnable pressed) {
            return page.kit().button(page.c(), x, y, width, label, main, MobileTap.run(pressed));
        }

        @Override
        public void rect(final float x, final float y, final float width, final float height, final int argb) {
            page.c().rect(x, y, width, height, argb);
        }

        @Override
        public float text(final String text, final float x, final float y, final int argb, final float size) {
            return page.c().text(text, x, y, argb, size);
        }

        @Override
        public float textWidth(final String text, final float size) {
            return page.c().width(text, size);
        }

        @Override
        public List<String> wrap(final String text, final float most, final float size) {
            return page.c().wrap(text, most, size);
        }

        @Override
        public void picture(final ResourceLocation texture, final int pictureWidth, final int pictureHeight,
                            final float x, final float y, final float width, final float height) {
            page.c().picture(texture, pictureWidth, pictureHeight, 0, 0, pictureWidth, pictureHeight, x, y, width,
                    height);
        }

        @Override
        public void item(final ItemStack stack, final float x, final float y, final float size) {
            page.c().item(stack, x, y, size);
        }

        @Override
        public void clipped(final float x, final float y, final float width, final float height,
                            final Runnable drawing) {
            page.c().clipped(x, y, width, height, drawing);
        }

        @Override
        public void touch(final float x, final float y, final float width, final float height,
                          final Runnable pressed) {
            page.c().press(x, y, width, height, MobileTap.run(pressed));
        }
    }
}
