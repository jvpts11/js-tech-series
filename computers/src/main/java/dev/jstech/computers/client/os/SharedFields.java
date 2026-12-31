/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.ShownStates;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiComponent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

/**
 * What a program's window shows that a person put there: the page picked, the row chosen, what is typed. The window is
 * the machine's, so all of it is told to everybody else who has it in front of them, comes back when the desktop is
 * opened again, and is there after the world was closed.
 *
 * <p>A program declares each thing once ({@link IDesktopApp#shares}), with how it is read and how it is set, and a
 * whole page of the toolkit's components in one word ({@link #panel}). What the machine tells the program is no part
 * of it, nor what is each player's own: where the pointer is, a password being typed.
 */
public final class SharedFields {

    private final List<Field> fields = new ArrayList<>();
    private final List<Group> groups = new ArrayList<>();
    private final List<Page> pages = new ArrayList<>();

    /* What the components of a page are named after: the page, and their place in it. */
    private static final char OF_PAGE = '/';
    /* What stands between several texts told as one: a letter nobody types. */
    private static final String BETWEEN = "\u001F";
    private static final Codec<Map<String, String>> TEXTS = Codec.unboundedMap(Codec.STRING, Codec.STRING);

    /** What {@code app} shares. */
    static SharedFields of(final IDesktopApp app) {
        return of(app::shares);
    }

    /** What {@code shares} declares. */
    static SharedFields of(final Consumer<SharedFields> shares) {
        final SharedFields out = new SharedFields();
        shares.accept(out);
        return out;
    }

    /** A text, as a search or the path in a bar. */
    public SharedFields text(final String name, final Supplier<String> get, final Consumer<String> set) {
        this.fields.add(new Field(name, get, set));
        return this;
    }

    /** A number, as the row chosen or how far a list is scrolled. */
    public SharedFields number(final String name, final IntSupplier get, final IntConsumer set) {
        return this.text(name, () -> Integer.toString(get.getAsInt()), told -> {
            try {
                set.accept(Integer.parseInt(told));
            } catch (final NumberFormatException unreadable) {
                // Not a number a window wrote: what is shown stays.
                return;
            }
        });
    }

    /** A longer number, as a device's or an amount. */
    public SharedFields whole(final String name, final LongSupplier get, final LongConsumer set) {
        return this.text(name, () -> Long.toString(get.getAsLong()), told -> {
            try {
                set.accept(Long.parseLong(told));
            } catch (final NumberFormatException unreadable) {
                // Not a number a window wrote: what is shown stays.
                return;
            }
        });
    }

    /** Something that is on or off, as a box ticked. */
    public SharedFields on(final String name, final BooleanSupplier get, final Consumer<Boolean> set) {
        return this.text(name, () -> get.getAsBoolean() ? "1" : "0", told -> set.accept("1".equals(told)));
    }

    /** One of {@code all}, as the page shown, by the name it has in the code; null for a choice of none. */
    public <E extends Enum<E>> SharedFields one(final String name, final Supplier<E> get, final Consumer<E> set,
                                                final E[] all) {
        return this.text(name, () -> get.get() == null ? "" : get.get().name(), told -> {
            if (told.isEmpty()) {
                set.accept(null);
                return;
            }
            for (final E each : all) {
                if (each.name().equals(told)) {
                    set.accept(each);
                    return;
                }
            }
        });
    }

    /** Several texts in their order, as the files put on a list or the rows ticked. */
    public SharedFields words(final String name, final Supplier<? extends Collection<String>> get,
                              final Consumer<List<String>> set) {
        return this.text(name, () -> String.join(BETWEEN, get.get()),
                told -> set.accept(told.isEmpty() ? List.of() : List.of(told.split(BETWEEN, -1))));
    }

    /** Several numbers in their order, as the rows picked out of a list. */
    public SharedFields numbers(final String name, final Supplier<? extends Collection<Integer>> get,
                                final Consumer<List<Integer>> set) {
        return this.words(name, () -> get.get().stream().map(String::valueOf).toList(), told -> {
            final List<Integer> numbers = new ArrayList<>();
            for (final String each : told) {
                try {
                    numbers.add(Integer.parseInt(each));
                } catch (final NumberFormatException unreadable) {
                    // Not a number a window wrote: what is shown stays.
                    return;
                }
            }
            set.accept(numbers);
        });
    }

    /** Texts by name, as the notes on a stack's cards: {@code live} is emptied and filled with what is told. */
    public SharedFields map(final String name, final Map<String, String> live) {
        return this.coded(name, TEXTS, () -> new TreeMap<>(live), told -> {
            live.clear();
            if (told != null) {
                live.putAll(told);
            }
        });
    }

    /**
     * Several texts, each told by itself under a name of its own, as what is written on each file open: two people
     * writing on two of them, or on two places of one, both keep what they wrote. One no longer told of is left as it
     * was.
     */
    public SharedFields each(final String name, final Supplier<Map<String, String>> get,
                             final BiConsumer<String, String> set) {
        this.groups.add(new Group(name + OF_PAGE, get, set));
        return this;
    }

    /** Something with a written form of its own, as an item looked at; null for none of it. */
    public <T> SharedFields coded(final String name, final Codec<T> codec, final Supplier<T> get,
                                  final Consumer<T> set) {
        return this.text(name, () -> get.get() == null ? "" : codec.encodeStart(ops(), get.get()).result()
                .map(JsonElement::toString).orElse(""), told -> {
            if (told.isEmpty()) {
                set.accept(null);
                return;
            }
            try {
                codec.parse(ops(), JsonParser.parseString(told)).result().ifPresent(set);
            } catch (final JsonParseException unreadable) {
                // Nothing a window wrote: what is shown stays.
                return;
            }
        });
    }

    /** One component of the toolkit's, for a program that draws its page by hand with a field or two in it. */
    public SharedFields component(final String name, final UiComponent component) {
        return this.text(name, () -> {
            final String state = component.shownState();
            return state == null ? "" : state;
        }, told -> {
            if (component.shownState() != null) {
                component.showState(told);
            }
        });
    }

    /**
     * The fields of a page made as they are drawn, by names of their own, but for one whose letters are hidden. What
     * is typed in one that has yet to be drawn here goes to {@code awaited}, for when it is.
     */
    public SharedFields typed(final String name, final Map<String, TextField> drawn,
                              final Map<String, String> awaited) {
        return this.text(name, () -> {
            final Map<String, String> typed = new TreeMap<>();
            drawn.forEach((id, field) -> {
                if (field.visible() && field.shownState() != null) {
                    typed.put(id, field.shownState());
                }
            });
            return KeptFields.stateOf(typed);
        }, told -> KeptFields.of(told).forEach((id, typed) -> {
            final TextField field = drawn.get(id);
            if (field == null) {
                awaited.put(id, typed);
            } else if (field.shownState() != null && !field.shownState().equals(typed)) {
                field.showState(typed);
            }
        }));
    }

    /** A dialog over the window, up or not, with all that is typed and picked in it. */
    public SharedFields dialog(final String name, final Popup dialog) {
        return this.dialog(name, dialog, dialog::open);
    }

    /** The same, for a dialog the program puts up with {@code open}, which lays it out or finds its place. */
    public SharedFields dialog(final String name, final Popup dialog, final Runnable open) {
        return this.on(name, dialog::isOpen, told -> {
            if (told) {
                open.run();
            } else {
                dialog.close();
            }
        }).panel(name, dialog);
    }

    /** Every component of a page: each says and takes back what a person put in it. Set after everything else. */
    public SharedFields panel(final String name, final Panel root) {
        this.pages.add(new Page(name, root));
        return this;
    }

    /** Whether the program declared nothing: it keeps what it shows in words of its own, or shows nothing to keep. */
    boolean none() {
        return this.fields.isEmpty() && this.groups.isEmpty() && this.pages.isEmpty();
    }

    /** All of it, written down. */
    String write() {
        final KeptFields out = new KeptFields();
        this.fields.forEach(field -> out.put(field.name(), field.get().get()));
        this.groups.forEach(group -> group.get().get().forEach((id, text) -> out.put(group.name() + id, text)));
        for (final Page page : this.pages) {
            // What was left in a dialog that is down is nothing anybody sees.
            if (!(page.root() instanceof Popup dialog) || dialog.isOpen()) {
                ShownStates.tell(page.root(),
                        (component, state) -> out.put(page.name() + OF_PAGE + component, state));
            }
        }
        return out.write();
    }

    /** Has the program show what {@code state} tells of; a thing that is so already is not set again. */
    void read(final String state) {
        final KeptFields told = KeptFields.read(state);
        for (final Field field : this.fields) {
            if (told.has(field.name())
                    && !told.get(field.name()).equals(Objects.requireNonNullElse(field.get().get(), ""))) {
                field.set().accept(told.get(field.name()));
            }
        }
        for (final Group group : this.groups) {
            final Map<String, String> now = group.get().get();
            for (final String each : told.names()) {
                if (each.startsWith(group.name())) {
                    final String id = each.substring(group.name().length());
                    if (!told.get(each).equals(now.get(id))) {
                        group.set().accept(id, told.get(each));
                    }
                }
            }
        }
        for (final Page page : this.pages) {
            ShownStates.show(page.root(), component -> {
                final String name = page.name() + OF_PAGE + component;
                return told.has(name) ? told.get(name) : null;
            });
        }
    }

    /* What an item is written with, which needs the world's own registries. */
    private static DynamicOps<JsonElement> ops() {
        final ClientLevel level = Minecraft.getInstance().level;
        return level == null ? JsonOps.INSTANCE : level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
    }

    /* One thing a window shows, how it is read and how it is set. */
    private record Field(String name, Supplier<String> get, Consumer<String> set) {
    }

    /* Several texts told apart, by what their names begin with. */
    private record Group(String name, Supplier<Map<String, String>> get, BiConsumer<String, String> set) {
    }

    /* A page of components. */
    private record Page(String name, Panel root) {
    }
}
