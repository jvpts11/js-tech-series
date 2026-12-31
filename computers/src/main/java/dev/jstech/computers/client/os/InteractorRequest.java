/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.block.DataLinkNames;
import dev.jstech.computers.gui.RequestSums;
import dev.jstech.computers.operation.payload.ItemStandingPayload;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.operation.payload.wan.FederationRequestPayload;
import dev.jstech.computers.operation.payload.wan.FederationStatePayload;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.LongSupplier;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Network Interactor's one request window, for what this network holds, what a federated one does and what this
 * computer keeps: how many, where from, where to, how soon and when it arrives, laid out the same for all three.
 */
final class InteractorRequest extends Popup {

    private final NetworkInteractorApp app;
    private final ComputerPicker dest;
    private final TaskHits hits = new TaskHits();
    private final ContextMenu more = new ContextMenu(110, 11);
    /** What it is for, the first of them named in its head; empty while it is closed. */
    private final List<NetworkItemEntry> entries = new ArrayList<>();
    /** The places picked by hand, when the network is not left to choose. */
    private final Set<String> picked = new HashSet<>();
    private Side side = Side.NETWORK;
    private Mode mode = Mode.TAKE;
    private OperationPriority priority = OperationPriority.DEFAULT;
    @Nullable
    private ItemStandingPayload standing;
    private boolean byHand;
    private int destIndex;
    private long qty;
    /** Whether the next digit typed begins the number again, as it does over one that was only offered. */
    private boolean offered;
    private boolean sliding;
    private boolean copied;
    /** Whether what lands in this computer goes on into the player's inventory, kept from one request to the next. */
    private boolean hand;
    private int firstPlace;
    private int placesShown = MOST_PLACES;
    private boolean roomForWay = true;
    private boolean roomForRights = true;
    private int[] slider = {0, 0, 1};

    static final int WIDTH = 244;
    private static final int PAD = 9;
    private static final int HEAD_H = 34;
    private static final int MODES_H = 20;
    private static final int AMOUNT_H = 35;
    private static final int CAPTION_H = 9;
    private static final int PLACE_H = 17;
    private static final int ENDS_H = 35;
    private static final int HAND_H = 13;
    private static final int WAY_H = 34;
    private static final int ROAD_H = 45;
    private static final int RIGHTS_H = 36;
    private static final int FOOT_H = 26;
    private static final int NOTE_H = 30;
    private static final int MOST_PLACES = 3;
    private static final int STEPS = 1_000;
    private static final long MOST_TYPED = 999_999_999L;
    private static final long MOST_CRAFTED = 99_999L;
    private static final int STACK = 64;
    private static final OperationPriority[] LEVELS = {OperationPriority.LOW, OperationPriority.MEDIUM,
        OperationPriority.HIGH};
    private static final TextKey[] LEVEL_WORDS = {InteractorRequestTexts.LOW, InteractorRequestTexts.MEDIUM,
        InteractorRequestTexts.HIGH};
    private static final WanRight[] RIGHTS = {WanRight.TAKE, WanRight.SEND, WanRight.CRAFT, WanRight.STORE};

    /** Whose items it is about. */
    enum Side {
        NETWORK(Mode.TAKE, Mode.CRAFT, Mode.LOCK),
        FEDERATED(Mode.TAKE, Mode.CRAFT_THERE, Mode.SEND),
        LOCAL(Mode.TO_INVENTORY, Mode.TO_NETWORK);

        private final List<Mode> modes;

        Side(final Mode... modes) {
            this.modes = List.of(modes);
        }
    }

    /** What is done with them. */
    enum Mode {
        TAKE(InteractorRequestTexts.TAKE, InteractorRequestTexts.TAKE_N),
        CRAFT(InteractorRequestTexts.CRAFT, InteractorRequestTexts.TAKE_N),
        LOCK(InteractorRequestTexts.LOCK, InteractorRequestTexts.LOCK_N),
        CRAFT_THERE(InteractorRequestTexts.CRAFT_THERE, InteractorRequestTexts.CRAFT_N),
        SEND(InteractorRequestTexts.SEND, InteractorRequestTexts.SEND_N),
        TO_INVENTORY(InteractorRequestTexts.TO_INVENTORY, InteractorRequestTexts.PUT_N),
        TO_NETWORK(InteractorRequestTexts.TO_NETWORK, InteractorRequestTexts.PUT_N);

        private final TextKey title;
        private final TextKey act;

        Mode(final TextKey title, final TextKey act) {
            this.title = title;
            this.act = act;
        }
    }

    InteractorRequest(final NetworkInteractorApp app) {
        super("", WIDTH, 1);
        this.app = app;
        this.dest = add(new ComputerPicker(app::destChoices, () -> this.destIndex, chosen -> {
            this.destIndex = chosen;
            this.copied = false;
        }));
        setDim(InteractorPalette.get().popupDim());
        setOnClose(() -> {
            this.entries.clear();
            this.standing = null;
            this.more.close();
        });
    }

    /** Opens it for {@code what}, a stack of it offered to begin with. */
    void openFor(final List<NetworkItemEntry> what, final Side whose, final Mode first) {
        this.entries.clear();
        this.entries.addAll(what);
        this.side = whose;
        this.mode = first;
        this.standing = null;
        this.picked.clear();
        this.byHand = false;
        this.destIndex = 0;
        this.firstPlace = 0;
        this.priority = OperationPriority.DEFAULT;
        this.copied = false;
        this.offer(first == Mode.CRAFT_THERE ? 1L : this.entry().key().batch());
        this.open();
        this.ask();
    }

    /** How the item stands, when it is the one this is open for. */
    void take(final ItemStandingPayload told) {
        if (this.isOpen() && this.entries.size() == 1 && told.key().equals(this.entry().key())
                && told.network().equals(this.network())) {
            this.standing = told;
            this.qty = Math.max(1L, Math.min(this.qty, Math.max(1L, this.most())));
        }
    }

    private void ask() {
        if (this.entries.size() == 1 && this.side != Side.LOCAL) {
            this.app.askStanding(this.entry().key(), this.network(), ItemStandingPayload.Ask.ASK, 0L);
        }
    }

    private NetworkItemEntry entry() {
        return this.entries.getFirst();
    }

    /* The federated network it is about, as the server knows it; empty for this one. */
    private String network() {
        return this.side == Side.FEDERATED ? this.app.federation().shown() : "";
    }

    private String theirs() {
        return this.app.federation().shownLabel();
    }

    private void offer(final long amount) {
        this.qty = Math.max(1L, Math.min(amount, Math.max(1L, this.most())));
        this.offered = true;
        this.copied = false;
    }

    /** The most it can be asked for: what is free of it where it is, or a craft's most. */
    private long most() {
        if (this.mode == Mode.CRAFT_THERE) {
            return MOST_CRAFTED;
        }
        if (this.standing != null && this.mode != Mode.TAKE) {
            return this.mode == Mode.SEND ? this.standing.ours() : this.standing.free();
        }
        return this.entries.stream().mapToLong(NetworkItemEntry::total).max().orElse(0L);
    }

    // where from

    private List<ItemStandingPayload.Place> places() {
        return this.standing == null || this.mode != Mode.TAKE ? List.of() : this.standing.where();
    }

    /* What each place gives of what is asked for: the network's own choice, or what was picked. */
    private List<Long> shares() {
        final List<ItemStandingPayload.Place> all = this.places();
        return RequestSums.shares(all.stream().map(ItemStandingPayload.Place::qty).toList(), i -> all.get(i).mine()
                && (!this.byHand || this.picked.contains(all.get(i).source())), this.qty);
    }

    private void turn(final ItemStandingPayload.Place place) {
        if (!this.byHand) {
            // The first press begins from what the network had chosen by itself.
            this.byHand = true;
            this.picked.clear();
            final List<Long> now = this.shares();
            final List<Long> chosen = this.chosenAlone();
            for (int i = 0; i < now.size(); i++) {
                if (chosen.get(i) > 0L) {
                    this.picked.add(this.places().get(i).source());
                }
            }
        }
        if (!this.picked.remove(place.source())) {
            this.picked.add(place.source());
        }
        this.copied = false;
    }

    private List<Long> chosenAlone() {
        final List<ItemStandingPayload.Place> all = this.places();
        return RequestSums.shares(all.stream().map(ItemStandingPayload.Place::qty).toList(), i -> all.get(i).mine(),
                this.qty);
    }

    private List<String> sources() {
        return !this.byHand ? List.of() : this.places().stream().map(ItemStandingPayload.Place::source)
                .filter(this.picked::contains).toList();
    }

    private boolean nowhere() {
        return this.byHand && this.sources().isEmpty();
    }

    // whether it may

    private boolean may(final Mode which) {
        return switch (which) {
            case CRAFT -> this.entries.size() == 1 && this.app.craftable(this.entry().key());
            case LOCK -> this.entries.size() == 1;
            case TAKE -> this.side != Side.FEDERATED || this.app.federation().allows(WanRight.TAKE);
            case CRAFT_THERE -> this.entries.size() == 1 && this.app.federation().canCraft(this.entry().key());
            case SEND -> this.entries.size() == 1 && this.app.federation().allows(WanRight.SEND);
            case TO_INVENTORY -> this.entries.stream().anyMatch(one -> one.key().isItem());
            case TO_NETWORK -> true;
        };
    }

    /* Whether the other network has none of it to give now, so that it can only be made there. */
    private boolean noneFree() {
        return this.side == Side.FEDERATED && this.entries.stream().allMatch(one -> one.total() <= 0L);
    }

    private boolean ready() {
        return this.qty > 0L && this.may(this.mode) && this.qty <= Math.max(this.most(), 1L) && this.most() > 0L
                && !(this.mode == Mode.TAKE && this.nowhere());
    }

    private void choose(final Mode which) {
        if (which == Mode.CRAFT) {
            // A craft of this network's is planned in its own window, with its recipes and what it lacks.
            this.app.openCraft(this.entry().key());
            return;
        }
        this.mode = which;
        this.offer(which == Mode.CRAFT_THERE ? 1L : this.entry().key().batch());
    }

    /** Does what its button says. */
    void act(final boolean intoHand) {
        if (!this.ready()) {
            return;
        }
        final String to = this.app.destKey(this.destIndex);
        for (final NetworkItemEntry one : List.copyOf(this.entries)) {
            final long amount = this.entries.size() > 1 ? Math.min(this.qty, one.total()) : this.qty;
            if (amount <= 0L) {
                continue;
            }
            final FederationRequestPayload.How how = new FederationRequestPayload.How(this.sources(), to,
                    this.priority);
            switch (this.mode) {
                case TAKE -> {
                    if (this.side == Side.FEDERATED) {
                        this.app.federation().act(FederationRequestPayload.TAKE, one.key(), amount, how);
                    } else {
                        this.app.request(one.key(), amount, this.sources(), to, this.priority,
                                (this.hand || intoHand) && this.destIndex == 0);
                    }
                }
                case LOCK -> this.app.askStanding(one.key(), "", ItemStandingPayload.Ask.LOCK, amount);
                case CRAFT_THERE -> this.app.federation().act(FederationRequestPayload.CRAFT, one.key(), amount, how);
                case SEND -> this.app.federation().act(FederationRequestPayload.SEND_STORED, one.key(), amount, how);
                case TO_INVENTORY, TO_NETWORK -> {
                    if (one.key().isItem() || this.mode == Mode.TO_NETWORK) {
                        this.app.moveLocal(one.key(), amount, this.mode == Mode.TO_INVENTORY, this.priority);
                    }
                }
                case CRAFT -> {
                }
            }
        }
        this.close();
    }

    /** What asks the same in the query language, or empty for what has no statement. */
    String statement() {
        if (this.entries.size() != 1 || this.side == Side.LOCAL || !this.entry().key().isItem()) {
            return "";
        }
        final ResourceLocation id = this.entry().key().registryId();
        final String item = ResourceLocation.DEFAULT_NAMESPACE.equals(id.getNamespace()) ? id.getPath()
                : id.toString();
        final String level = this.priority == OperationPriority.DEFAULT ? ""
                : this.priority.serializedName().toUpperCase(Locale.ROOT);
        final String there = FederationStatePayload.ALL.equals(this.network()) ? "" : this.theirs();
        return switch (this.mode) {
            // A SELECT comes to the computer that asks; to another one there is no statement that brings it.
            case TAKE -> this.destIndex != 0 ? "" : this.side == Side.FEDERATED
                    ? RequestSums.receive(this.qty, item, there, level) : this.byHand ? this.takes(item, level)
                    : RequestSums.take(this.qty, item, "", level);
            case SEND -> there.isEmpty() ? "" : RequestSums.send(this.qty, item, there, level);
            case LOCK -> RequestSums.lock(this.qty, item);
            default -> "";
        };
    }

    /* A statement names one server, so what comes from several takes one each. */
    private String takes(final String item, final String level) {
        final List<Long> shares = this.shares();
        final Map<String, Long> each = new LinkedHashMap<>();
        for (int i = 0; i < shares.size(); i++) {
            if (shares.get(i) > 0L) {
                each.merge(this.places().get(i).server(), shares.get(i), Long::sum);
            }
        }
        return each.entrySet().stream().map(one -> RequestSums.take(one.getValue(), item, one.getKey(), level))
                .collect(Collectors.joining(" "));
    }

    // how it is laid out

    @Override
    public void placeIn(final int cx, final int cy, final int cw, final int ch) {
        final int room = ch - 16;
        final boolean takes = this.mode == Mode.TAKE;
        final int fixed = HEAD_H + MODES_H + AMOUNT_H + FOOT_H + (this.side == Side.LOCAL ? 0 : ENDS_H)
                + (this.handable() ? HAND_H : 0);
        final int places = !takes ? 0 : this.entries.size() > 1 ? 1 : Math.max(1, Math.min(MOST_PLACES,
                this.places().size()));
        final int middle = this.side == Side.LOCAL ? 0 : takes ? CAPTION_H : NOTE_H;
        final int way = this.side == Side.LOCAL ? 0 : this.side == Side.FEDERATED ? ROAD_H : takes ? WAY_H : 0;
        final int rights = this.side == Side.FEDERATED ? RIGHTS_H : 0;
        int tall = fixed + middle + places * PLACE_H + way + rights;
        // A low window gives up first the list of rights, then the places past two, then the way it comes by.
        this.roomForRights = rights > 0 && tall <= room;
        tall -= this.roomForRights ? 0 : rights;
        this.placesShown = places;
        while (this.placesShown > 2 && tall > room) {
            this.placesShown--;
            tall -= PLACE_H;
        }
        this.roomForWay = way > 0 && tall <= room;
        tall -= this.roomForWay ? 0 : way;
        while (this.placesShown > 1 && tall > room) {
            this.placesShown--;
            tall -= PLACE_H;
        }
        setPreferredSize(WIDTH, tall);
        super.placeIn(cx, cy, cw, ch);
        this.dest.setVisible(this.side != Side.LOCAL && takes);
        final int ends = this.bottom() - FOOT_H - (this.roomForRights ? RIGHTS_H : 0)
                - (this.side == Side.NETWORK && this.roomForWay ? WAY_H : 0) - ENDS_H
                - (this.handable() ? HAND_H : 0);
        this.dest.setBounds(x() + PAD, ends + 13, width() / 2 - 14, 15);
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        if (this.entries.isEmpty()) {
            return;
        }
        super.render(g, ctx);
        this.hits.clear();
        final PagePen pen = new PagePen(g, ctx.font(), ctx.skin() instanceof OsSkin own ? own : OsSkin.fallback(),
                this.hits, ctx.mouseX(), ctx.mouseY());
        final int left = x() + PAD;
        final int wide = width() - 2 * PAD;
        int at = this.head(pen, left, y());
        at = this.modes(pen, left, at, wide);
        at = this.amount(pen, left, at, wide);
        if (this.side != Side.LOCAL) {
            at = this.mode == Mode.TAKE ? this.from(pen, left, at, wide) : this.note(pen, left, at, wide);
            if (this.side == Side.FEDERATED && this.roomForWay) {
                at = this.road(pen, left, at, wide);
            }
            this.ends(pen, left, at + 4);
            at += ENDS_H;
            if (this.handable()) {
                this.handed(pen, left, at);
                at += HAND_H;
            }
            if (this.side == Side.NETWORK && this.roomForWay) {
                at = this.way(pen, left, at, wide);
            }
            if (this.roomForRights) {
                this.rights(pen, left, at, wide);
            }
        }
        this.foot(pen, left, this.bottom() - FOOT_H, wide);
        if (this.dest.overlayOpen()) {
            this.dest.renderOverlay(g, ctx);
        }
        this.more.render(g, ctx);
    }

    private int head(final PagePen pen, final int x, final int y) {
        final StorageKey key = this.entry().key();
        pen.graphics().pose().pushPose();
        pen.graphics().pose().translate(x, y + 9, 0F);
        pen.graphics().pose().scale(1.33F, 1.33F, 1F);
        DesktopItems.data(pen.graphics(), pen.font(), key, 0, 0, null);
        pen.graphics().pose().popPose();
        final int room = width() - 2 * PAD - 42;
        if (this.seated()) {
            // Its window's bar has the name and closes it.
            pen.small(pen.cut(this.under(), width() - 2 * PAD - 27), x + 27, y + 16, pen.ink());
            return y + HEAD_H;
        }
        pen.title(pen.font().plainSubstrByWidth(this.title(), room), x + 27, y + 10, pen.ink());
        pen.small(pen.cut(this.under(), room), x + 27, y + 22, pen.dim());
        final int cx = x() + width() - 15;
        pen.glyph(KnotPaint.CLOSE, cx, y + 10, pen.over(cx - 4, y + 6, 13, 13) ? pen.accent() : pen.dim());
        pen.spot("close", cx - 4, y + 6, 13, 13, this::close);
        return y + HEAD_H;
    }

    /** The item's name, or how many items it is for. */
    @Override
    public String title() {
        return this.entries.isEmpty() ? "" : this.entries.size() > 1 ? PagePen.say(InteractorRequestTexts.SEVERAL.with(
                this.entries.size())) : this.entry().name().getString();
    }

    private String under() {
        if (this.entries.size() > 1) {
            return String.join(", ", this.entries.stream().map(one -> one.name().getString()).toList());
        }
        final StorageKey key = this.entry().key();
        final String free = this.app.amountOf(key, this.standing == null ? this.entry().total()
                : this.standing.free());
        return PagePen.say(switch (this.side) {
            case LOCAL -> InteractorRequestTexts.HERE.with(free);
            case FEDERATED -> InteractorRequestTexts.FREE_ON.with(free, this.theirs());
            case NETWORK -> this.standing == null || this.standing.locked() == 0L
                    ? InteractorRequestTexts.FREE.with(free)
                    : InteractorRequestTexts.FREE_LOCKED.with(free, this.app.amountOf(key, this.standing.locked()));
        });
    }

    private int modes(final PagePen pen, final int x, final int y, final int w) {
        final int wide = (w - (this.side.modes.size() - 1) * 2) / this.side.modes.size();
        for (int i = 0; i < this.side.modes.size(); i++) {
            final Mode one = this.side.modes.get(i);
            final int at = x + i * (wide + 2);
            final boolean on = one == this.mode;
            final boolean may = this.may(one) && !(one == Mode.TAKE && this.noneFree());
            pen.fill(at, y, wide, 15, on ? pen.accent() : may && pen.over(at, y, wide, 15) ? pen.soft() : pen.page());
            pen.outline(at, y, wide, 15, on ? pen.accent() : pen.line());
            pen.smallMid(pen.cut(PagePen.say(one.title), wide - 4), at + wide / 2, y + 5, on
                    ? pen.skin().buttonText(true) : may ? pen.ink() : pen.dim());
            if (may && !on) {
                pen.spot("mode." + one.name().toLowerCase(Locale.ROOT), at, y, wide, 15, () -> this.choose(one));
            }
        }
        return y + MODES_H;
    }

    private int amount(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, 20, pen.page());
        pen.outline(x, y, w, 20, pen.accent());
        final String number = NetOverviewPage.number(this.qty);
        pen.graphics().pose().pushPose();
        pen.graphics().pose().translate(x + 6F, y + 5F, 0F);
        pen.graphics().pose().scale(1.33F, 1.33F, 1F);
        Draw.text(pen.graphics(), pen.font(), number, 0, 0, pen.ink());
        pen.graphics().pose().popPose();
        final int after = x + 12 + Math.max(37, Math.round(pen.font().width(number) * 1.33F));
        int right = x + w - 3;
        right = this.quick(pen, "max", PagePen.say(InteractorRequestTexts.MAX), right, y, this::most);
        right = this.quick(pen, "half", PagePen.say(InteractorRequestTexts.HALF), right, y,
                () -> Math.max(1L, this.most() / 2));
        right = this.quick(pen, "stack", Integer.toString(this.entry().key().isItem() ? STACK
                : this.entry().key().batch()), right, y, () -> this.entry().key().isItem() ? STACK
                : this.entry().key().batch());
        right = this.quick(pen, "one", "1", right, y, () -> 1L);
        pen.small(pen.cut(this.stacks(), right - after - 2), after, y + 8, pen.dim());
        // The bar under it, dragged to how much of all there is.
        final long most = Math.max(1L, this.most());
        this.slider = new int[] {x, y + 20, w};
        final int filled = (int) Math.round((w - 5) * this.along(most));
        pen.fill(x, y + 25, w, 3, PagePen.mix(pen.page(), pen.line(), 0.7));
        pen.fill(x, y + 25, filled, 3, pen.accent());
        pen.fill(x + filled, y + 22, 5, 9, pen.accent());
        return y + AMOUNT_H;
    }

    private int quick(final PagePen pen, final String id, final String words, final int right, final int y,
                      final LongSupplier amount) {
        final int wide = Math.max(17, pen.smallW(words) + 8);
        final int x = right - wide;
        pen.fill(x, y + 4, wide, 12, pen.over(x, y + 4, wide, 12) ? PagePen.mix(pen.soft(), pen.accent(), 0.25)
                : pen.soft());
        pen.smallMid(words, x + wide / 2, y + 7, pen.ink());
        pen.spot("quick." + id, x, y + 4, wide, 12, () -> this.offer(amount.getAsLong()));
        return x - 2;
    }

    /* The slider goes by the square of its way, so a few of very many can still be told apart on it. */
    private double along(final long most) {
        return most <= 1L ? 1.0 : Math.sqrt((this.qty - 1.0) / (most - 1.0));
    }

    private void slide(final double mx) {
        final double way = Math.max(0.0, Math.min(1.0, (mx - this.slider[0] - 2) / Math.max(1, this.slider[2] - 5)));
        final long most = Math.max(1L, this.most());
        this.offer(1L + Math.round(way * way * (most - 1L)));
    }

    private String stacks() {
        if (this.entries.size() > 1) {
            return PagePen.say(InteractorRequestTexts.EACH);
        }
        final StorageKey key = this.entry().key();
        final long each = key.batch();
        if (!key.isItem() || each <= 1L || this.qty < each) {
            return key.isItem() ? "" : this.app.amountOf(key, this.qty);
        }
        final long whole = this.qty / each;
        final long rest = this.qty % each;
        return PagePen.say(rest > 0L ? InteractorRequestTexts.STACKS_AND.with(whole, each, rest)
                : whole == 1L ? InteractorRequestTexts.ONE_STACK.text() : InteractorRequestTexts.STACKS.with(whole));
    }

    private int from(final PagePen pen, final int x, final int y, final int w) {
        final boolean far = this.side == Side.FEDERATED;
        DbGrid.Tiny.draw(pen, PagePen.say(far ? InteractorRequestTexts.FROM.with(this.theirs().toUpperCase(Locale.ROOT))
                : InteractorRequestTexts.PULL_FROM.text()), x, y, pen.dim());
        final List<ItemStandingPayload.Place> all = this.places();
        final int top = y + CAPTION_H;
        if (all.isEmpty()) {
            pen.small(pen.cut(PagePen.say(InteractorRequestTexts.ANYWHERE), w), x, top + 4, pen.dim());
            return top + this.placesShown * PLACE_H;
        }
        final String best = PagePen.say(far ? InteractorRequestTexts.THEY_CHOOSE : InteractorRequestTexts.BEST_WAY);
        final int bw = DbGrid.Tiny.width(pen, best);
        DbGrid.Tiny.draw(pen, best, x + w - bw, y, this.byHand ? pen.accent() : pen.dim());
        pen.spot("best", x + w - bw - 3, y - 3, bw + 6, 11, () -> {
            this.byHand = false;
            this.copied = false;
        });
        final List<Long> shares = this.shares();
        this.firstPlace = Math.max(0, Math.min(this.firstPlace, all.size() - this.placesShown));
        for (int i = this.firstPlace; i < all.size() && i - this.firstPlace < this.placesShown; i++) {
            this.place(pen, all.get(i), shares.get(i), x, top + (i - this.firstPlace) * PLACE_H, w);
        }
        pen.scrolled(x + w - 3, top, this.placesShown * PLACE_H - 2, this.firstPlace, all.size(), this.placesShown,
                to -> this.firstPlace = to);
        return top + this.placesShown * PLACE_H;
    }

    private void place(final PagePen pen, final ItemStandingPayload.Place one, final long share, final int x,
                       final int y, final int w) {
        final boolean on = this.byHand ? this.picked.contains(one.source()) : share > 0L;
        pen.fill(x, y, w, PLACE_H - 1, on ? PagePen.mix(pen.page(), pen.accent(), 0.1) : one.mine()
                && pen.over(x, y, w, PLACE_H - 1) ? pen.soft() : pen.page());
        pen.outline(x, y, w, PLACE_H - 1, pen.line());
        pen.fill(x + 5, y + 4, 8, 8, on ? pen.accent() : pen.page());
        pen.outline(x + 5, y + 4, 8, 8, on ? pen.accent() : one.mine() ? pen.dim() : pen.line());
        if (on) {
            pen.glyph(YourIqlQueryPage.TICK, x + 5, y + 5, pen.skin().buttonText(true));
        }
        final String table = this.app.federation().all() && this.side == Side.FEDERATED
                ? PagePen.say(InteractorRequestTexts.ON_PORT.with(one.table())) : one.table();
        final int shareW = this.side == Side.NETWORK ? 42 : 0;
        final String held = this.app.amountOf(this.entry().key(), one.qty());
        final int names = w - 26 - shareW - pen.smallW(held);
        pen.small(pen.cut(one.server(), names / 2 - 4), x + 19, y + 5, one.mine() ? pen.ink() : pen.dim());
        pen.small(pen.cut(table, names / 2 - 4), x + 19 + names / 2, y + 5, pen.dim());
        pen.smallTo(held, x + w - 7 - shareW, y + 5, one.mine() ? pen.ink() : pen.dim());
        if (shareW > 0) {
            pen.smallTo(Long.toString(share), x + w - 7, y + 5, share > 0L ? pen.accent() : pen.dim());
        }
        if (one.mine()) {
            pen.spot("place." + one.server(), x, y, w, PLACE_H - 1, () -> this.turn(one));
        }
    }

    /* What a way with no places to pick does, in words. */
    private int note(final PagePen pen, final int x, final int y, final int w) {
        final Text words = switch (this.mode) {
            case CRAFT_THERE -> (this.noneFree() ? InteractorRequestTexts.MAKES_NONE_FREE
                    : InteractorRequestTexts.STAYS_THERE).with(this.theirs());
            case SEND -> InteractorRequestTexts.GOES_OVER.with(this.app.amountOf(this.entry().key(),
                    this.standing == null ? 0L : this.standing.ours()), this.theirs());
            default -> InteractorRequestTexts.HOLDS_THEM.text();
        };
        pen.wrap(PagePen.say(words), x, y + 2, w, pen.dim());
        return y + NOTE_H;
    }

    private void ends(final PagePen pen, final int x, final int y) {
        if (this.dest.visible()) {
            DbGrid.Tiny.draw(pen, PagePen.say(InteractorRequestTexts.SEND_TO), x, y, pen.dim());
        }
        if (this.mode == Mode.LOCK) {
            return;
        }
        final int left = x() + width() / 2 + 3;
        DbGrid.Tiny.draw(pen, PagePen.say(InteractorRequestTexts.PRIORITY), left, y, pen.dim());
        for (int i = 0; i < LEVELS.length; i++) {
            final OperationPriority level = LEVELS[i];
            final boolean on = level == this.priority;
            final int at = left + i * 37;
            pen.fill(at, y + 9, 36, 15, on ? PagePen.mix(pen.page(), pen.accent(), 0.2) : pen.over(at, y + 9, 36, 15)
                    ? pen.soft() : pen.page());
            pen.outline(at, y + 9, 36, 15, on ? pen.accent() : pen.line());
            pen.smallMid(pen.cut(PagePen.say(LEVEL_WORDS[i]), 33), at + 18, y + 14, pen.ink());
            pen.spot("level." + i, at, y + 9, 36, 15, () -> {
                this.priority = level;
                this.copied = false;
            });
        }
    }

    /* Whether what is taken could go on from this computer into the player's inventory: items of its own network's. */
    private boolean handable() {
        return this.side == Side.NETWORK && this.mode == Mode.TAKE
                && this.entries.stream().anyMatch(one -> one.key().isItem());
    }

    /* The tick that has what lands here go on into the player's inventory, which only this computer can do. */
    private void handed(final PagePen pen, final int x, final int y) {
        final boolean here = this.destIndex == 0;
        final boolean on = here && this.hand;
        final int ink = here ? pen.ink() : pen.dim();
        pen.fill(x, y, 9, 9, on ? pen.accent() : pen.page());
        pen.outline(x, y, 9, 9, on ? pen.accent() : pen.line());
        if (on) {
            pen.glyph(YourIqlQueryPage.TICK, x + 1, y + 2, pen.page());
        }
        final String words = PagePen.say(InteractorRequestTexts.INTO_MY_INVENTORY);
        pen.small(words, x + 13, y + 1, ink);
        pen.smallTo(PagePen.say(InteractorRequestTexts.SHIFT_ENTER), x() + width() - PAD, y + 1, pen.dim());
        if (here) {
            pen.spot("hand", x, y - 1, 15 + pen.smallW(words), 11, () -> this.hand = !this.hand);
        }
    }

    private String linkName() {
        final DataLink link = this.standing == null ? null : DataLink.byName(this.standing.line());
        return link == null ? "" : GameText.resolve(DataLinkNames.of(link));
    }

    /* When it is all here, over which cable, and the statement that asks the same. */
    private int way(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, 27, pen.soft());
        final long picks = this.shares().stream().mapToLong(Long::longValue).sum();
        final long speed = this.standing == null ? 0L : this.standing.speed();
        final long seconds = RequestSums.seconds(this.qty, speed, this.standing == null ? 0L : this.standing.busy(), 0);
        final String iql = PagePen.say(this.copied ? InteractorRequestTexts.COPIED : InteractorRequestTexts.ALSO_IQL);
        final boolean asks = !this.statement().isEmpty();
        final int room = w - 16 - (asks ? pen.smallW(iql) + 6 : 0);
        final Text first = this.mode != Mode.TAKE ? Text.EMPTY : this.nowhere() ? InteractorRequestTexts.NO_PLACE.text()
                : this.byHand && picks < this.qty ? InteractorRequestTexts.SHORT.with(picks, this.qty)
                : seconds == 1L ? InteractorRequestTexts.ARRIVES_ONE.text() : InteractorRequestTexts.ARRIVES.with(
                seconds);
        pen.small(pen.cut(this.copied ? this.statement() : PagePen.say(first), room), x + 6, y + 5, pen.ink());
        final String over = speed == 0L ? "" : PagePen.say(this.standing.busy() > 0L ? InteractorRequestTexts.OVER.with(
                this.linkName(), Math.min(speed, this.standing.busy()), speed) : InteractorRequestTexts.OVER_FREE.with(
                this.linkName(), speed));
        DbGrid.Tiny.draw(pen, over, x + 6, y + 16, pen.dim());
        if (asks) {
            this.link(pen, "iql", iql, x + w - 6 - pen.smallW(iql), y + 5, this::copy);
        }
        return y + WAY_H;
    }

    private void copy() {
        Minecraft.getInstance().keyboardHandler.setClipboard(this.statement());
        this.copied = true;
    }

    private void link(final PagePen pen, final String id, final String words, final int x, final int y,
                      final Runnable pressed) {
        final int wide = pen.smallW(words);
        final boolean over = pen.over(x - 2, y - 3, wide + 4, 12);
        pen.small(words, x, y, pen.accent());
        if (over) {
            pen.fill(x, y + 8, wide, 1, pen.accent());
        }
        pen.spot(id, x - 2, y - 3, wide + 4, 12, pressed);
    }

    /* The way between the two networks, a stop for each line it crosses, and what it carries. */
    private int road(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, 38, pen.soft());
        final String ours = PagePen.say(InteractorRequestTexts.THIS_NETWORK);
        pen.small(pen.cut(this.theirs(), w - 20 - pen.smallW(ours)), x + 6, y + 5, pen.ink());
        pen.smallTo(ours, x + w - 6, y + 5, pen.ink());
        pen.fill(x + 6, y + 18, w - 12, 1, PagePen.mix(pen.soft(), pen.accent(), 0.5));
        final FederationStatePayload.Peer peer = this.app.federation().peer();
        final int stops = peer == null ? 1 : Math.max(1, peer.hops());
        for (int i = 1; i < stops; i++) {
            pen.fill(x + 6 + (w - 12) * i / stops - 2, y + 17, 4, 4, pen.accent());
        }
        pen.fill(x + 4, y + 16, 6, 6, pen.accent());
        pen.fill(x + w - 10, y + 16, 6, 6, pen.accent());
        if (this.standing != null && this.standing.speed() > 0L) {
            final long seconds = RequestSums.seconds(this.qty, this.standing.speed(), 0L,
                    FederatedOperation.TRANSIT_TICKS);
            final String gateway = peer == null ? "-" : InteractorFederation.gatewayOf(peer.ourGateway());
            // What is made there stays there: nothing of it is to arrive.
            final String through = PagePen.say(this.mode == Mode.CRAFT_THERE
                    ? InteractorRequestTexts.THROUGH_ONLY.with(this.linkName(), gateway)
                    : InteractorRequestTexts.THROUGH.with(this.linkName(), gateway, this.standing.speed(), seconds));
            DbGrid.Tiny.draw(pen, pen.cut(through, Math.round((w - 12) * 1.25F)), x + 6, y + 28, pen.dim());
        }
        return y + ROAD_H;
    }

    private void rights(final PagePen pen, final int x, final int y, final int w) {
        DbGrid.Tiny.draw(pen, PagePen.say(InteractorRequestTexts.THEY_LET), x, y, pen.dim());
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        int at = x;
        for (final WanRight right : RIGHTS) {
            final boolean may = this.app.federation().allows(right);
            final String words = PagePen.say(InteractorFederation.shortLabel(right));
            pen.fill(at, y + 9, 8, 8, may ? c.good() : pen.line());
            pen.glyph(may ? YourIqlQueryPage.TICK : KnotPaint.CLOSE, at + (may ? 0 : 1), y + (may ? 10 : 11),
                    pen.page());
            pen.small(words, at + 11, y + 10, may ? pen.ink() : pen.dim());
            at += pen.smallW(words) + 18;
        }
        if (this.side.modes.stream().anyMatch(one -> !this.may(one))) {
            final String why = PagePen.say(InteractorRequestTexts.NOT_ALLOWED.with(this.theirs()));
            DbGrid.Tiny.draw(pen, pen.cut(why, Math.round(w * 1.25F)), x, y + 22, pen.dim());
        }
    }

    private void foot(final PagePen pen, final int x, final int y, final int w) {
        final String words = PagePen.say(this.mode.act.with(this.entry().key().isItem() ? Long.toString(this.qty)
                : this.app.amountOf(this.entry().key(), this.qty)));
        final int wide = Math.max(100, pen.smallW(words) + 12);
        final int bx = x + w - wide;
        final boolean ready = this.ready();
        pen.fill(bx, y + 1, wide, 17, !ready ? pen.line() : pen.over(bx, y + 1, wide, 17)
                ? PagePen.mix(pen.accent(), pen.page(), 0.12) : pen.accent());
        pen.smallMid(words, bx + wide / 2, y + 7, ready ? pen.skin().buttonText(true) : pen.dim());
        pen.spot("act", bx, y + 1, wide, 17, () -> this.act(false));
        if (this.side == Side.NETWORK && this.entries.size() == 1) {
            final String words2 = PagePen.say(InteractorRequestTexts.MORE);
            this.link(pen, "more", words2, x, y + 7, () -> PageMenus.drop(this.more, this.moreItems(), x, y + 17));
            pen.glyph(KnotPaint.OPENS, x + pen.smallW(words2) + 4, y + 9, pen.accent());
            this.alsoIql(pen, x + pen.smallW(words2) + 20, y + 7, !this.roomForWay);
        } else if (this.side == Side.FEDERATED) {
            this.alsoIql(pen, x, y + 7, true);
        }
    }

    /* The statement's link beside the button, where the box it stands in otherwise is not drawn. */
    private void alsoIql(final PagePen pen, final int x, final int y, final boolean here) {
        if (here && !this.statement().isEmpty()) {
            this.link(pen, "iql", PagePen.say(this.copied ? InteractorRequestTexts.COPIED_SHORT
                    : InteractorRequestTexts.ALSO_IQL), x, y, this::copy);
        }
    }

    private List<ContextMenu.Item> moreItems() {
        final long locked = this.standing == null ? 0L : this.standing.locked();
        return List.of(new ContextMenu.Item(PagePen.say(UpdatePopupTexts.OPEN), this.entry().key().isItem(),
                () -> this.app.openUpdate(this.entry())), new ContextMenu.Item(PagePen.say(
                InteractorRequestTexts.LET_GO.with(locked)), locked > 0L, () -> this.app.askStanding(
                this.entry().key(), "", ItemStandingPayload.Ask.UNLOCK, 0L)));
    }

    // hands

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (this.more.isOpen()) {
            this.more.mouseClicked(mx, my, button);
            return true;
        }
        if (button == 1) {
            this.close();
            return true;
        }
        if (this.dest.visible() && (this.dest.overlayOpen() ? this.dest.overlayContains(mx, my)
                : this.dest.contains(mx, my))) {
            this.dest.mouseClicked(mx, my, button);
            return true;
        }
        if (this.dest.overlayOpen()) {
            this.dest.closeOverlay();
            return true;
        }
        if (!this.contains(mx, my)) {
            this.close();
            return true;
        }
        if (mx >= this.slider[0] && mx < this.slider[0] + this.slider[2] && my >= this.slider[1]
                && my < this.slider[1] + 13) {
            this.sliding = true;
            this.slide(mx);
            return true;
        }
        this.hits.press(mx, my, button);
        return true;
    }

    @Override
    public boolean mouseDragged(final double mx, final double my, final int button) {
        if (this.sliding) {
            this.slide(mx);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(final double mx, final double my, final int button) {
        this.sliding = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(final double mx, final double my, final double delta) {
        if (this.dest.overlayOpen()) {
            return this.dest.mouseScrolled(mx, my, delta);
        }
        this.firstPlace = Math.max(0, this.firstPlace - (int) Math.signum(delta));
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        if (this.dest.overlayOpen()) {
            return this.dest.charTyped(c);
        }
        if (c >= '0' && c <= '9') {
            final long typed = (this.offered ? 0L : this.qty) * 10L + (c - '0');
            if (typed <= MOST_TYPED) {
                this.qty = typed;
                this.offered = false;
                this.copied = false;
            }
        }
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.more.isOpen()) {
            return this.more.keyPressed(key, scanCode, modifiers);
        }
        if (this.dest.overlayOpen()) {
            this.dest.keyPressed(key, scanCode, modifiers);
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_BACKSPACE -> {
                this.qty /= 10L;
                this.offered = false;
            }
            case GLFW.GLFW_KEY_UP -> this.offer(this.qty + 1L);
            case GLFW.GLFW_KEY_DOWN -> this.offer(this.qty - 1L);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> this.act((modifiers & GLFW.GLFW_MOD_SHIFT) != 0);
            case GLFW.GLFW_KEY_ESCAPE -> this.close();
            default -> {
            }
        }
        return true;
    }

    // for the tests

    /** The middle of something in it by its name, or null while it is not drawn. */
    int @Nullable [] at(final String id) {
        return this.hits.centre(id);
    }

    ComputerPicker dest() {
        return this.dest;
    }

    int destIndex() {
        return this.destIndex;
    }

    /** The names of what it can do, in their order: the same three places whatever the network. */
    List<String> modes() {
        return this.side.modes.stream().map(one -> PagePen.say(one.title)).toList();
    }

    /** The parts it shows now, by the names it draws them under. */
    boolean shows(final String id) {
        return this.hits.centre(id) != null;
    }

    long quantity() {
        return this.qty;
    }

    boolean known() {
        return this.standing != null;
    }
}
