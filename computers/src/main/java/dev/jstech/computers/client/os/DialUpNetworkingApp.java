/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.dialup.DialUpServer;
import dev.jstech.computers.gui.layout.DialUpLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.DialUpPayload;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.RadioGroup;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Frames' Dial-Up Networking (computers/docs/design/internet.md): Make New Connection and every connection the
 * computer keeps, each dialled from its Connect To dialog; while the modems shake hands the Connecting to box says so,
 * and once the call is up Connected to tells its speed, how long it has lasted and the lag of a call across it. The
 * Connections menu opens the Dial-Up Server, where the modem is set to answer, with a password and what a caller's
 * network may do here. Its places come from {@link DialUpLayout}.
 */
@PaletteHolder
public final class DialUpNetworkingApp implements IDesktopApp {

    private final IHostAddress host;
    private final ContextMenu context = new ContextMenu(120, 11);
    private final Popup connectDialog = new Popup(() -> GameText.resolve(DialUpTexts.CONNECT_TO),
            DialUpLayout.CONNECT_W, DialUpLayout.CONNECT_H);
    private final TextField userField = new TextField(DialUpPayload.MOST_TEXT);
    private final TextField passwordField = new TextField(DialUpPayload.MOST_TEXT).setMasked(() -> true);
    private final TextField numberField = new TextField(DialUpPayload.MOST_TEXT);
    private final TextField fromField = new TextField(DialUpPayload.MOST_TEXT);
    private final Button connectButton = new Button(GameText.resolve(DialUpTexts.CONNECT), this::dial)
            .setPrimary(true);
    private final Popup callDialog = new Popup(this::callTitle, DialUpLayout.CONNECTED_W, DialUpLayout.CONNECTED_H);
    private final Button disconnectButton = new Button(() -> GameText.resolve(stage() == DialUpPayload.UP
            ? DialUpTexts.DISCONNECT : DialUpTexts.CANCEL), this::hangUp);
    private final Popup serverDialog = new Popup(() -> GameText.resolve(DialUpTexts.SERVER_TITLE),
            DialUpLayout.SERVER_W, DialUpLayout.SERVER_H);
    private final List<Checkbox> rightBoxes = new ArrayList<>();
    private final Button dropButton = new Button(GameText.resolve(DialUpTexts.DISCONNECT_USER), () -> act("drop"));
    private final Popup passwordDialog = new Popup(() -> GameText.resolve(DialUpTexts.PASSWORD_TITLE),
            DialUpLayout.PASSWORD_W, DialUpLayout.PASSWORD_H);
    private final TextField newField = new TextField(DialUpPayload.MOST_TEXT).setMasked(() -> true);
    private final TextField confirmField = new TextField(DialUpPayload.MOST_TEXT).setMasked(() -> true);
    @Nullable
    private DialUpPayload data;
    private long receivedAt;
    @Nullable
    private DesktopPopup error;
    /* What the error box open says, so a different refusal replaces it. */
    private String errorText = "";
    private OsSkin skin = OsSkin.fallback();
    /* The chosen icon: -1 none, 0 Make New Connection, then the connections; and when it was last clicked. */
    private int chosen = -1;
    private long clickedAt;
    /* The connection the Connect To dialog dials, and whether its password is kept. */
    private int dialling = -1;
    private boolean savePassword = true;
    /* Whether a dial was sent and its answer not yet heard, and whether a New was, to open what it made. */
    private boolean awaitingDial;
    private boolean awaitingNew;
    /* The Dial-Up Server dialog's working copy, applied with OK or Apply. */
    private boolean allowDraft;
    private PortSettings rightsDraft = DialUpServer.OFF.rights();
    private final Every refresh = new Every(REFRESH_MS);
    /* The dialogs that take the window's clicks and keys under the password one, in the order they are asked. */
    private final List<Popup> dialogs = List.of(connectDialog, callDialog, serverDialog);
    /* The icon set the pictures below were looked up for: the window is handed its skin on every frame. */
    @Nullable
    private String spritesFor;
    private ResourceLocation makeNewSprite;
    private ResourceLocation networkSprite;
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    /** What the window goes by on the desktop. */
    public static final String KEY = "jsc:dial_up_networking";
    /* How often the window asks again while it is open: often enough to follow a call as it is dialled. */
    private static final long REFRESH_MS = 500L;
    private static final long DOUBLE_CLICK_MS = 400L;
    /** The folder's menu bar, as Frames 95 named its menus. */
    private static final List<TextKey> MENUS = List.of(DialUpTexts.FILE, DialUpTexts.EDIT, DialUpTexts.VIEW,
            DialUpTexts.CONNECTIONS, DialUpTexts.HELP);
    /* The room between one menu's word and the next. */
    private static final int MENU_GAP = 10;
    private static final long MS_PER_TICK = 50L;
    private static final int SECONDS_PER_MINUTE = 60;
    private static final int SECONDS_PER_HOUR = 3600;
    private static final int TICKS_PER_SECOND = 20;
    /** The folder's colours, as the approved picture draws them, and its dialogs' dim, which is none. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/dial_up_networking",
            new Colours(0xFF000080, 0xFFFFFFFF, 0xFF000000, 0x00000000));
    /* The rights the Dial-Up Server lists, in its two columns' order, then relaying. */
    private static final List<WanRight> RIGHTS = DialUpServer.OFFERED;
    private static final Map<WanRight, TextKey> RIGHT_WORDS = Map.of(WanRight.SEE, DialUpTexts.SEE, WanRight.TAKE,
            DialUpTexts.TAKE, WanRight.SEND, DialUpTexts.SEND, WanRight.CRAFT, DialUpTexts.CRAFT, WanRight.CALL,
            DialUpTexts.CALL);
    /* Where each switch of the Dial-Up Server stands: left column See, Send, Call; right Take, Craft, Relay. */
    private static final int[][] RIGHT_SEATS = {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {0, 2}};
    private static final int[] RELAY_SEAT = {1, 2};

    /* The windows open, on whichever computers: each hears of its own, and one left behind hears again when back. */
    private static final List<DialUpNetworkingApp> OPEN = new ArrayList<>();

    public DialUpNetworkingApp(final IHostAddress host) {
        this.host = host;
        buildConnect();
        buildCall();
        buildServer();
        buildPassword();
        // Frames 95's dialogs stand over the folder without darkening it, as the approved pictures show them.
        for (final Popup dialog : List.of(connectDialog, callDialog, serverDialog, passwordDialog)) {
            dialog.setDim(PALETTE.get().dialogDim());
        }
        applySkin(skin);
        OPEN.add(this);
        request();
    }

    /** Hands what the server sent to every window open on that computer. */
    public static void accept(final DialUpPayload payload) {
        for (final DialUpNetworkingApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.onData(payload);
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(DialUpTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return DialUpLayout.DEFAULT_W;
    }

    @Override
    public int defaultHeight() {
        return DialUpLayout.DEFAULT_H;
    }

    @Override
    public int minWidth() {
        return DialUpLayout.MIN_W;
    }

    @Override
    public int minHeight() {
        return DialUpLayout.MIN_H;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
        if (spritesFor == null || !spritesFor.equals(osSkin.iconSet())) {
            spritesFor = osSkin.iconSet();
            makeNewSprite = SkinSprites.app("dial_up_networking", "new_connection", spritesFor);
            networkSprite = SkinSprites.find("program", "dial_up_networking", "network", spritesFor);
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        if (!OffscreenDesktop.drawingFace() && !typing() && refresh.due()) {
            request();
        }
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final int[] spans = menuSpans(font);
        for (int i = 0; i < MENUS.size(); i++) {
            Draw.text(g, font, GameText.resolve(MENUS.get(i)), x + spans[i], y + 2, skin.text());
        }
        final int top = y + DialUpLayout.MENU_H;
        final int bottom = y + height - DialUpLayout.STATUS_H;
        skin.field(g, x + 1, top, width - 2, bottom - top, false);
        final int icons = icons();
        for (int i = 0; i < icons; i++) {
            final int[] at = DialUpLayout.cell(width, i);
            drawIcon(g, font, c, i, x + at[0], y + at[1]);
        }
        skin.field(g, x + 1, bottom + 1, DialUpLayout.STATUS_LEFT_W, DialUpLayout.STATUS_H - 2, false);
        skin.field(g, x + DialUpLayout.STATUS_LEFT_W + 3, bottom + 1, width - DialUpLayout.STATUS_LEFT_W - 4,
                DialUpLayout.STATUS_H - 2, false);
        final String left = GameText.resolve(chosen < 0 ? DialUpTexts.OBJECTS.with(icons)
                : DialUpTexts.SELECTED.with(1));
        Draw.text(g, font, Texts.clip(font, left, DialUpLayout.STATUS_LEFT_W - 4), x + 3, bottom + 2, skin.text());
        Draw.text(g, font, Texts.clip(font, modemLine(), width - DialUpLayout.STATUS_LEFT_W - 8),
                x + DialUpLayout.STATUS_LEFT_W + 5, bottom + 2, skin.text());
        if (context.isOpen()) {
            context.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
        }
    }

    @Override
    public boolean modalActive() {
        return openDialog() != null;
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        final Popup open = openDialog();
        if (open == null) {
            return;
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, 0f);
        open.renderIn(g, ctx, x, y, width, height);
        if (open == connectDialog) {
            renderConnect(g, font);
        } else if (open == callDialog) {
            renderCall(g, font);
        } else if (open == serverDialog) {
            renderServer(g, font);
        } else if (open == passwordDialog) {
            renderPassword(g, font);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final Popup open = openDialog();
        if (open != null) {
            open.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (context.isOpen()) {
            context.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (mouseY < lastY + DialUpLayout.MENU_H) {
            openMenuBar(mouseX);
            return;
        }
        clickIcons(mouseX, mouseY, button);
    }

    /*
     * A click among the folder's icons: picks the one under it; a second click on it opens Make New Connection or
     * Connect To, a right click on a connection its menu.
     */
    private void clickIcons(final double mouseX, final double mouseY, final int button) {
        final int index = DialUpLayout.iconAt(lastW, icons(), (int) Math.floor(mouseX) - lastX,
                (int) Math.floor(mouseY) - lastY);
        final int was = chosen;
        chosen = index;
        final long now = Util.getMillis();
        final boolean again = chosen >= 0 && chosen == was && now - clickedAt < DOUBLE_CLICK_MS;
        clickedAt = now;
        if (button == 1 && chosen > 0) {
            context.open(connectionItems(chosen - 1), (int) mouseX, (int) mouseY, lastX, lastY, lastW, lastH);
        } else if (again && chosen == 0) {
            makeNew();
        } else if (again) {
            openConnect(chosen - 1);
        }
    }

    @Override
    public boolean charTyped(final char c) {
        final Popup open = openDialog();
        return open != null && open.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        final Popup open = openDialog();
        if (open != null) {
            return open.keyPressed(key, scanCode, modifiers);
        }
        return context.isOpen() && context.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return typing();
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public void onRestored() {
        if (!OPEN.contains(this)) {
            OPEN.add(this);
        }
        request();
    }

    // what the client tests read and click

    /** The window opened last and still open, or null. */
    @Nullable
    public static DialUpNetworkingApp current() {
        return OPEN.isEmpty() ? null : OPEN.getLast();
    }

    /** Whether the server has said what the window shows. */
    public boolean ready() {
        return data != null;
    }

    /** The connections' names, in the folder's order. */
    public List<String> connectionNames() {
        final List<String> out = new ArrayList<>();
        if (data != null) {
            data.connections().forEach(connection -> out.add(connection.name()));
        }
        return out;
    }

    /** The stage of the call the computer is in: {@link DialUpPayload#NO_CALL}, dialling or up. */
    public int stage() {
        return data == null ? DialUpPayload.NO_CALL : data.call().stage();
    }

    /** Whether the Dial-Up Server answers, as the server last said. */
    public boolean answering() {
        return data != null && data.answer().allow();
    }

    /** The number the computer's modem answers at, as the server last said. */
    public String number() {
        return data == null ? "" : data.number();
    }

    /** Why the last thing done was refused, as the server said it. */
    public String notice() {
        return data == null ? "" : GameText.resolve(data.notice());
    }

    /** The centre of icon {@code index} from the last frame drawn: 0 is Make New Connection. */
    public int[] iconPoint(final int index) {
        final int[] at = DialUpLayout.cell(lastW, index);
        return new int[] {lastX + at[0] + DialUpLayout.CELL_W / 2, lastY + at[1] + DialUpLayout.ICON / 2};
    }

    /** Opens the Dial-Up Server dialog, as the Connections menu does. */
    public void openServerDialog() {
        openServer();
    }

    /** Which dialog is open: {@code connect}, {@code call}, {@code server}, {@code password}, or empty. */
    public String openDialogName() {
        final Popup open = openDialog();
        if (open == connectDialog) {
            return "connect";
        }
        if (open == callDialog) {
            return "call";
        }
        if (open == serverDialog) {
            return "server";
        }
        return open == passwordDialog ? "password" : "";
    }

    /**
     * The centre of a dialog's part: {@code user}, {@code password}, {@code number}, {@code connect},
     * {@code disconnect}, {@code drop}, {@code right0} to {@code right5}, {@code new} and {@code confirm}; null while
     * it is hidden.
     */
    @Nullable
    public int[] partCenter(final String part) {
        final UiComponent found = switch (part) {
            case "user" -> userField;
            case "password" -> passwordField;
            case "number" -> numberField;
            case "connect" -> connectButton;
            case "disconnect" -> disconnectButton;
            case "drop" -> dropButton;
            case "new" -> newField;
            case "confirm" -> confirmField;
            default -> part.startsWith("right") ? rightBoxes.get(Integer.parseInt(part.substring(5))) : null;
        };
        return found == null || !found.visible() ? null : found.center();
    }

    /** The centre of the Dial-Up Server's choice {@code allow}: Allow caller access, or No caller access. */
    public int[] accessPoint(final boolean allow) {
        return new int[] {serverDialog.x() + DialUpLayout.RADIO_X + 6, serverDialog.contentTop()
                + (allow ? DialUpLayout.ACCESS_Y : DialUpLayout.NO_ACCESS_Y) + DialUpLayout.RADIO_H / 2};
    }

    /** The centre of the Dial-Up Server's button {@code index}: OK, Cancel, Apply. */
    public int[] serverButtonPoint(final int index) {
        return new int[] {serverDialog.x() + DialUpLayout.SERVER_BUTTON_X[index] + DialUpLayout.SERVER_BUTTON_W[index]
                / 2, serverDialog.contentTop() + DialUpLayout.SERVER_BUTTONS_Y + DialUpLayout.BUTTON_H / 2};
    }

    // the dialogs, each put together once, its parts added in the order they are drawn and tabbed through

    /* Connect To: user name, password, keep it, the number and where it is dialled from; Connect or Cancel. */
    private void buildConnect() {
        connectDialog.add(userField);
        connectDialog.add(passwordField);
        final Checkbox saveBox = connectDialog.add(new Checkbox(() -> GameText.resolve(DialUpTexts.SAVE_PASSWORD),
                () -> savePassword, () -> savePassword = !savePassword));
        connectDialog.add(numberField);
        connectDialog.add(fromField);
        fromField.sync(GameText.resolve(DialUpTexts.DEFAULT_LOCATION));
        fromField.setEnabled(false);
        final Button properties = connectDialog.add(new Button(GameText.resolve(DialUpTexts.DIAL_PROPERTIES),
                () -> { }));
        properties.setEnabled(false);
        connectDialog.add(connectButton);
        final Button connectCancel = connectDialog.add(new Button(GameText.resolve(DialUpTexts.CANCEL),
                connectDialog::close));
        connectDialog.setLayouter(p -> layoutConnect(p, saveBox, properties, connectCancel));
    }

    /* Connected to: OK, and Disconnect, which is Cancel while the call is still being made. */
    private void buildCall() {
        final Button callOk = callDialog.add(new Button(GameText.resolve(DialUpTexts.OK), callDialog::close));
        callDialog.add(disconnectButton);
        callDialog.setLayouter(p -> layoutCall(p, callOk));
    }

    /* The Dial-Up Server: answering or not, the password, what a caller's network may do, and its caller. */
    private void buildServer() {
        final List<Supplier<String>> access = List.of(() -> GameText.resolve(DialUpTexts.NO_ACCESS),
                () -> GameText.resolve(DialUpTexts.ALLOW_ACCESS));
        final RadioGroup accessGroup = serverDialog.add(new RadioGroup(access, () -> allowDraft ? 1 : 0,
                chosenAccess -> allowDraft = chosenAccess == 1));
        final Button change = serverDialog.add(new Button(GameText.resolve(DialUpTexts.CHANGE_PASSWORD),
                this::openPassword));
        for (final WanRight right : RIGHTS) {
            rightBoxes.add(serverDialog.add(new Checkbox(() -> GameText.resolve(RIGHT_WORDS.get(right)),
                    () -> rightsDraft.allows(right), () -> rightsDraft = rightsDraft.with(right,
                    !rightsDraft.allows(right)))));
        }
        rightBoxes.add(serverDialog.add(new Checkbox(() -> GameText.resolve(DialUpTexts.RELAY),
                () -> rightsDraft.relay(), () -> rightsDraft = rightsDraft.withRelay(!rightsDraft.relay()))));
        serverDialog.add(dropButton);
        final Button serverOk = serverDialog.add(new Button(GameText.resolve(DialUpTexts.OK), () -> {
            applyServer();
            serverDialog.close();
        }).setPrimary(true));
        final Button serverCancel = serverDialog.add(new Button(GameText.resolve(DialUpTexts.CANCEL),
                serverDialog::close));
        final Button apply = serverDialog.add(new Button(GameText.resolve(DialUpTexts.APPLY), this::applyServer));
        serverDialog.setLayouter(p -> layoutServer(p, accessGroup, change, List.of(serverOk, serverCancel, apply)));
    }

    /* Change Password: the new one twice; OK or Cancel. */
    private void buildPassword() {
        passwordDialog.add(newField);
        passwordDialog.add(confirmField);
        final Button passwordOk = passwordDialog.add(new Button(GameText.resolve(DialUpTexts.OK),
                this::changePassword).setPrimary(true));
        final Button passwordCancel = passwordDialog.add(new Button(GameText.resolve(DialUpTexts.CANCEL),
                passwordDialog::close));
        passwordDialog.setLayouter(p -> layoutPassword(p, passwordOk, passwordCancel));
    }

    // what is done

    private void onData(final DialUpPayload payload) {
        this.data = payload;
        this.receivedAt = Util.getMillis();
        if (chosen > icons() - 1) {
            chosen = -1;
        }
        final String notice = GameText.resolve(payload.notice());
        if (awaitingNew) {
            awaitingNew = false;
            if (notice.isEmpty() && !payload.connections().isEmpty()) {
                openConnect(payload.connections().size() - 1);
            }
        }
        if (awaitingDial) {
            awaitingDial = false;
            if (notice.isEmpty()) {
                callDialog.open();
            }
        }
        // A refusal that says something else takes the place of one still open, which would otherwise hide it.
        if (!notice.isEmpty() && (error == null || !error.isOpen() || !notice.equals(errorText))) {
            error = new DesktopPopup(GameText.resolve(DialUpTexts.TITLE), notice, Minecraft.getInstance().font);
            errorText = notice;
        }
        if (callDialog.isOpen() && payload.call().stage() == DialUpPayload.NO_CALL) {
            callDialog.close();
        }
    }

    private void request() {
        PacketDistributor.sendToServer(new DialUpPayload.Request(host));
    }

    private void act(final String verb, final String... args) {
        PacketDistributor.sendToServer(new DialUpPayload.Act(host, verb, List.of(args)));
    }

    private void makeNew() {
        awaitingNew = true;
        act("new");
    }

    private void openConnect(final int index) {
        if (data == null || index < 0 || index >= data.connections().size()) {
            return;
        }
        final DialUpPayload.Connection connection = data.connections().get(index);
        dialling = index;
        userField.sync(connection.user());
        passwordField.sync("");
        savePassword = connection.password() || connection.user().isEmpty();
        numberField.sync(connection.number());
        connectDialog.open();
        connectDialog.focus(connection.number().isEmpty() ? numberField : userField);
    }

    private void dial() {
        if (dialling < 0) {
            return;
        }
        awaitingDial = true;
        act("dial", String.valueOf(dialling), userField.edit().strip(), passwordField.edit(), savePassword ? "1" : "0",
                numberField.edit().strip());
        connectDialog.close();
    }

    private void hangUp() {
        act("hangup");
        callDialog.close();
    }

    private void openServer() {
        if (data == null) {
            // What the computer answers with now is not known yet, and OK would put the dialog's blanks in its place.
            return;
        }
        allowDraft = data.answer().allow();
        rightsDraft = PortSettings.of(data.answer().rights());
        serverDialog.open();
    }

    private void applyServer() {
        act("answer", allowDraft ? "1" : "0", String.valueOf(rightsDraft.withOn(true).bits()));
    }

    private void openPassword() {
        newField.sync("");
        confirmField.sync("");
        passwordDialog.open();
        passwordDialog.focus(newField);
    }

    private void changePassword() {
        if (!newField.edit().equals(confirmField.edit())) {
            errorText = GameText.resolve(DialUpTexts.NO_MATCH);
            error = new DesktopPopup(GameText.resolve(DialUpTexts.PASSWORD_TITLE), errorText,
                    Minecraft.getInstance().font);
            return;
        }
        act("password", newField.edit());
        passwordDialog.close();
    }

    /* The dialog that takes the window's clicks and keys: an error over all, then the one open. */
    @Nullable
    private Popup openDialog() {
        if (error != null && error.isOpen()) {
            return error;
        }
        if (passwordDialog.isOpen()) {
            return passwordDialog;
        }
        for (final Popup popup : dialogs) {
            if (popup.isOpen()) {
                return popup;
            }
        }
        return null;
    }

    private boolean typing() {
        return connectDialog.isOpen() || passwordDialog.isOpen();
    }

    private int icons() {
        return 1 + (data == null ? 0 : data.connections().size());
    }

    private String callTitle() {
        final String far = data == null ? "" : data.call().farName();
        return GameText.resolve((stage() == DialUpPayload.UP ? DialUpTexts.CONNECTED_TO : DialUpTexts.CONNECTING_TO)
                .with(far));
    }

    private String modemLine() {
        if (data == null || data.modem().isEmpty()) {
            return GameText.resolve(DialUpTexts.NO_MODEM);
        }
        return GameText.resolve((data.answer().allow() ? DialUpTexts.ANSWERING : DialUpTexts.MODEM)
                .with(data.modem(), data.port()));
    }

    /* A connection's own menu: connect, delete, close. */
    private List<ContextMenu.Item> connectionItems(final int index) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(new ContextMenu.Item(GameText.resolve(DialUpTexts.CONNECT), true, () -> openConnect(index)));
        out.add(new ContextMenu.Item(GameText.resolve(DialUpTexts.DELETE), true, () -> {
            act("delete", String.valueOf(index));
            chosen = -1;
        }));
        out.add(ContextMenu.Item.separator());
        out.add(new ContextMenu.Item(GameText.resolve(DialUpTexts.CLOSE), true,
                () -> ActiveDesktop.requestClose(KEY)));
        return out;
    }

    private void openMenuBar(final double mouseX) {
        final int[] spans = menuSpans(Minecraft.getInstance().font);
        for (int i = 0; i < MENUS.size(); i++) {
            // A menu's word with a little room each side, short of the gap before the next one.
            final int from = lastX + spans[i] - 2;
            if (mouseX >= from && mouseX < lastX + spans[i + 1] - MENU_GAP + 4) {
                context.open(menuItems(MENUS.get(i)), from, lastY + DialUpLayout.MENU_H, lastX, lastY, lastW, lastH);
                return;
            }
        }
    }

    /*
     * Where each menu of the bar starts, from the window's left, then where one after the last would: what the bar is
     * drawn by and clicked by.
     */
    private static int[] menuSpans(final Font font) {
        final int[] at = new int[MENUS.size() + 1];
        int mx = 4;
        for (int i = 0; i < MENUS.size(); i++) {
            at[i] = mx;
            mx += font.width(GameText.resolve(MENUS.get(i))) + MENU_GAP;
        }
        at[MENUS.size()] = mx;
        return at;
    }

    private List<ContextMenu.Item> menuItems(final TextKey menu) {
        if (menu == DialUpTexts.FILE) {
            return chosen > 0 ? connectionItems(chosen - 1) : List.of(new ContextMenu.Item(
                    GameText.resolve(DialUpTexts.CLOSE), true, () -> ActiveDesktop.requestClose(KEY)));
        }
        if (menu == DialUpTexts.EDIT) {
            return List.of(new ContextMenu.Item(GameText.resolve(DialUpTexts.DELETE), chosen > 0, () -> {
                act("delete", String.valueOf(chosen - 1));
                chosen = -1;
            }));
        }
        if (menu == DialUpTexts.VIEW) {
            return List.of(new ContextMenu.Item(GameText.resolve(DialUpTexts.REFRESH), true, this::request));
        }
        if (menu == DialUpTexts.CONNECTIONS) {
            return List.of(new ContextMenu.Item(GameText.resolve(DialUpTexts.MAKE_NEW), true, this::makeNew),
                    new ContextMenu.Item(GameText.resolve(DialUpTexts.SERVER_ITEM), data != null, this::openServer));
        }
        return List.of(new ContextMenu.Item(GameText.resolve(DialUpTexts.HELP_TOPICS), true,
                () -> ActiveDesktop.openProgramById("help_viewer")));
    }

    /* One icon: Make New Connection first, then each connection, its name under it. */
    private void drawIcon(final GuiGraphics g, final Font font, final Colours c, final int index, final int cx,
                          final int cy) {
        final boolean make = index == 0;
        SkinSprites.draw(g, make ? makeNewSprite : networkSprite, cx + (DialUpLayout.CELL_W - DialUpLayout.ICON) / 2,
                cy, DialUpLayout.ICON, DialUpLayout.ICON, DialUpLayout.ICON);
        final String name = make ? GameText.resolve(DialUpTexts.MAKE_NEW)
                : data == null ? "" : data.connections().get(index - 1).name();
        final List<String> lines = wrap(font, name, DialUpLayout.CELL_W - 4);
        for (int i = 0; i < lines.size(); i++) {
            final String line = lines.get(i);
            final int lw = font.width(line);
            final int lx = cx + (DialUpLayout.CELL_W - lw) / 2;
            final int ly = cy + DialUpLayout.ICON + 3 + i * DialUpLayout.NAME_LINE_H;
            final boolean selected = index == chosen;
            if (selected) {
                g.fill(lx - 1, ly - 1, lx + lw + 1, ly + 8, c.selection());
            }
            Draw.text(g, font, line, lx, ly, selected ? c.selectedInk() : c.ink());
        }
    }

    private void renderConnect(final GuiGraphics g, final Font font) {
        final int x = connectDialog.x();
        final int top = connectDialog.contentTop();
        final String name = data == null || dialling < 0 || dialling >= data.connections().size() ? ""
                : data.connections().get(dialling).name();
        SkinSprites.draw(g, networkSprite, x + DialUpLayout.CONNECT_ICON_X, top + DialUpLayout.CONNECT_ICON_Y,
                DialUpLayout.ICON, DialUpLayout.ICON, DialUpLayout.ICON);
        Draw.text(g, font, Texts.clip(font, name, DialUpLayout.CONNECT_W - DialUpLayout.CONNECT_NAME_X - 12),
                x + DialUpLayout.CONNECT_NAME_X, top + DialUpLayout.CONNECT_NAME_Y, skin.text());
        rule(g, x + DialUpLayout.LABEL_X, top + DialUpLayout.CONNECT_RULE_Y,
                DialUpLayout.CONNECT_W - 2 * DialUpLayout.LABEL_X);
        final TextKey[] labels = {DialUpTexts.USER_NAME, DialUpTexts.PASSWORD, DialUpTexts.PHONE_NUMBER,
            DialUpTexts.DIALING_FROM};
        final int[] rows = {DialUpLayout.USER_Y, DialUpLayout.PASSWORD_Y, DialUpLayout.NUMBER_Y, DialUpLayout.FROM_Y};
        for (int i = 0; i < labels.length; i++) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(labels[i]), DialUpLayout.FIELD_X
                    - DialUpLayout.LABEL_X - 4), x + DialUpLayout.LABEL_X, top + rows[i] + 2, skin.text());
        }
    }

    private void renderCall(final GuiGraphics g, final Font font) {
        final int x = callDialog.x();
        final int top = callDialog.contentTop();
        SkinSprites.draw(g, networkSprite, x + DialUpLayout.CONNECTED_ICON_X, top + DialUpLayout.CONNECTED_ICON_Y,
                DialUpLayout.ICON, DialUpLayout.ICON, DialUpLayout.ICON);
        final List<String> lines = new ArrayList<>();
        if (data != null && data.call().stage() == DialUpPayload.UP) {
            lines.add(GameText.resolve(DialUpTexts.CONNECTED_AT.with(bps(data.call().bps()))));
            lines.add(GameText.resolve(DialUpTexts.DURATION.with(duration(elapsedTicks()))));
            lines.add(GameText.resolve(DialUpTexts.LAG.with(data.call().lagMs())));
        } else if (data != null) {
            final boolean late = elapsedTicks() * 2 >= data.call().handshake();
            lines.add(GameText.resolve(late ? DialUpTexts.VERIFYING : DialUpTexts.DIALING));
        }
        for (int i = 0; i < lines.size(); i++) {
            Draw.text(g, font, Texts.clip(font, lines.get(i), DialUpLayout.CONNECTED_W - DialUpLayout.CONNECTED_TEXT_X
                    - 6), x + DialUpLayout.CONNECTED_TEXT_X, top + DialUpLayout.CONNECTED_LINE_Y
                    + i * DialUpLayout.CONNECTED_LINE_H, skin.text());
        }
    }

    private void renderServer(final GuiGraphics g, final Font font) {
        final int x = serverDialog.x();
        final int top = serverDialog.contentTop();
        final int textW = DialUpLayout.SERVER_W - 2 * DialUpLayout.SERVER_TEXT_X;
        final String modem = data == null ? "" : data.modem();
        final String number = data == null ? "" : data.number();
        Draw.text(g, font, Texts.clip(font, modem.isEmpty() ? GameText.resolve(DialUpTexts.NO_MODEM) : modem, textW),
                x + DialUpLayout.SERVER_TEXT_X, top + DialUpLayout.MODEM_Y, skin.text());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(number.isEmpty() ? DialUpTexts.NO_NUMBER.text()
                : DialUpTexts.ANSWERS_AT.with(number)), textW), x + DialUpLayout.SERVER_TEXT_X,
                top + DialUpLayout.ANSWERS_Y, skin.text());
        rule(g, x + DialUpLayout.SERVER_TEXT_X, top + DialUpLayout.SERVER_RULE_Y, textW);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(DialUpTexts.MAY_DO), textW),
                x + DialUpLayout.SERVER_TEXT_X, top + DialUpLayout.RIGHTS_HEADING_Y, skin.text());
        rule(g, x + DialUpLayout.SERVER_TEXT_X, top + DialUpLayout.STATUS_RULE_Y, textW);
        Draw.text(g, font, GameText.resolve(DialUpTexts.STATUS), x + DialUpLayout.SERVER_TEXT_X,
                top + DialUpLayout.STATUS_Y, skin.text());
        final List<String> status = new ArrayList<>();
        final boolean incoming = data != null && data.call().stage() != DialUpPayload.NO_CALL
                && !data.call().outgoing();
        if (incoming) {
            status.add(GameText.resolve(DialUpTexts.CALLER.with(data.call().farName(), data.call().farNumber())));
            status.add(GameText.resolve(data.call().stage() == DialUpPayload.UP ? DialUpTexts.CONNECTED_FOR.with(
                    bps(data.call().bps()), duration(elapsedTicks())) : DialUpTexts.VERIFYING.text()));
        } else {
            status.add(GameText.resolve(DialUpTexts.IDLE));
        }
        final int statusW = DialUpLayout.SERVER_W - DialUpLayout.STATUS_TEXT_X - DialUpLayout.SERVER_TEXT_X;
        for (int i = 0; i < status.size(); i++) {
            Draw.text(g, font, Texts.clip(font, status.get(i), statusW), x + DialUpLayout.STATUS_TEXT_X,
                    top + DialUpLayout.STATUS_Y + i * DialUpLayout.LINE_H, skin.text());
        }
        dropButton.setEnabled(incoming);
    }

    private void renderPassword(final GuiGraphics g, final Font font) {
        final int x = passwordDialog.x();
        final int top = passwordDialog.contentTop();
        Draw.text(g, font, GameText.resolve(DialUpTexts.NEW_PASSWORD), x + DialUpLayout.LABEL_X,
                top + DialUpLayout.NEW_Y + 2, skin.text());
        Draw.text(g, font, GameText.resolve(DialUpTexts.CONFIRM), x + DialUpLayout.LABEL_X,
                top + DialUpLayout.CONFIRM_Y + 2, skin.text());
    }

    private void layoutConnect(final Popup p, final Checkbox saveBox, final Button properties,
                               final Button cancel) {
        final int x = p.x();
        final int top = p.contentTop();
        userField.setBounds(x + DialUpLayout.FIELD_X, top + DialUpLayout.USER_Y, DialUpLayout.FIELD_W,
                DialUpLayout.FIELD_H);
        passwordField.setBounds(x + DialUpLayout.FIELD_X, top + DialUpLayout.PASSWORD_Y, DialUpLayout.FIELD_W,
                DialUpLayout.FIELD_H);
        saveBox.setBounds(x + DialUpLayout.FIELD_X, top + DialUpLayout.SAVE_Y, DialUpLayout.FIELD_W,
                DialUpLayout.CHECK_H);
        numberField.setBounds(x + DialUpLayout.FIELD_X, top + DialUpLayout.NUMBER_Y, DialUpLayout.FIELD_W,
                DialUpLayout.FIELD_H);
        fromField.setBounds(x + DialUpLayout.FIELD_X, top + DialUpLayout.FROM_Y, DialUpLayout.FROM_W,
                DialUpLayout.FIELD_H);
        properties.setBounds(x + DialUpLayout.PROPERTIES_X, top + DialUpLayout.FROM_Y - 1, DialUpLayout.PROPERTIES_W,
                DialUpLayout.SMALL_BUTTON_H);
        connectButton.setBounds(x + DialUpLayout.CONNECT_X, top + DialUpLayout.CONNECT_BUTTONS_Y,
                DialUpLayout.CONNECT_BUTTON_W, DialUpLayout.BUTTON_H);
        cancel.setBounds(x + DialUpLayout.CANCEL_X, top + DialUpLayout.CONNECT_BUTTONS_Y, DialUpLayout.CANCEL_W,
                DialUpLayout.BUTTON_H);
    }

    private void layoutCall(final Popup p, final Button ok) {
        final int x = p.x();
        final int y = p.contentTop() + DialUpLayout.CONNECTED_BUTTONS_Y;
        ok.setBounds(x + DialUpLayout.OK_X, y, DialUpLayout.OK_W, DialUpLayout.BUTTON_H);
        ok.setVisible(stage() == DialUpPayload.UP);
        disconnectButton.setBounds(x + DialUpLayout.DISCONNECT_X, y, DialUpLayout.DISCONNECT_W, DialUpLayout.BUTTON_H);
    }

    private void layoutServer(final Popup p, final RadioGroup access, final Button change,
                              final List<Button> buttons) {
        final int x = p.x();
        final int top = p.contentTop();
        access.setBounds(x + DialUpLayout.RADIO_X, top + DialUpLayout.NO_ACCESS_Y, DialUpLayout.RADIO_W,
                DialUpLayout.ACCESS_Y - DialUpLayout.NO_ACCESS_Y + DialUpLayout.RADIO_H);
        change.setBounds(x + DialUpLayout.CHANGE_X, top + DialUpLayout.CHANGE_Y, DialUpLayout.SIDE_BUTTON_W,
                DialUpLayout.SMALL_BUTTON_H);
        for (int i = 0; i < rightBoxes.size(); i++) {
            final int[] seat = i < RIGHT_SEATS.length ? RIGHT_SEATS[i] : RELAY_SEAT;
            rightBoxes.get(i).setBounds(x + DialUpLayout.RIGHTS_X[seat[0]], top + DialUpLayout.RIGHTS_Y
                    + seat[1] * DialUpLayout.RIGHTS_ROW_H, DialUpLayout.RIGHT_W, DialUpLayout.CHECK_H);
            rightBoxes.get(i).setEnabled(allowDraft);
        }
        dropButton.setBounds(x + DialUpLayout.CHANGE_X, top + DialUpLayout.DROP_Y, DialUpLayout.SIDE_BUTTON_W,
                DialUpLayout.SMALL_BUTTON_H);
        for (int i = 0; i < buttons.size(); i++) {
            buttons.get(i).setBounds(x + DialUpLayout.SERVER_BUTTON_X[i], top + DialUpLayout.SERVER_BUTTONS_Y,
                    DialUpLayout.SERVER_BUTTON_W[i], DialUpLayout.BUTTON_H);
        }
    }

    private void layoutPassword(final Popup p, final Button ok, final Button cancel) {
        final int x = p.x();
        final int top = p.contentTop();
        final int fieldX = x + DialUpLayout.LABEL_X + DialUpLayout.PASSWORD_LABEL_W;
        final int fieldW = DialUpLayout.PASSWORD_W - DialUpLayout.LABEL_X - DialUpLayout.PASSWORD_LABEL_W
                - DialUpLayout.LABEL_X;
        newField.setBounds(fieldX, top + DialUpLayout.NEW_Y, fieldW, DialUpLayout.FIELD_H);
        confirmField.setBounds(fieldX, top + DialUpLayout.CONFIRM_Y, fieldW, DialUpLayout.FIELD_H);
        final int right = x + DialUpLayout.PASSWORD_W - DialUpLayout.LABEL_X;
        cancel.setBounds(right - DialUpLayout.OK_W, top + DialUpLayout.PASSWORD_BUTTONS_Y, DialUpLayout.OK_W,
                DialUpLayout.BUTTON_H);
        ok.setBounds(right - 2 * DialUpLayout.OK_W - 6, top + DialUpLayout.PASSWORD_BUTTONS_Y, DialUpLayout.OK_W,
                DialUpLayout.BUTTON_H);
    }

    /* A line across a dialog, sunk as Frames 95 drew them: dark over light. */
    private void rule(final GuiGraphics g, final int x, final int y, final int w) {
        g.fill(x, y, x + w, y + 1, skin.edge());
        g.fill(x, y + 1, x + w, y + 2, skin.fieldBg());
    }

    /* How many ticks the call has lasted, the server's count when it last spoke and the time since. */
    private long elapsedTicks() {
        if (data == null) {
            return 0L;
        }
        return data.call().elapsed() + (Util.getMillis() - receivedAt) / MS_PER_TICK;
    }

    private static String bps(final int bps) {
        return String.format(Locale.ROOT, "%,d", bps);
    }

    /* A call's length as Dial-Up Networking counts it: hours, minutes and seconds, 000:04:17. */
    private static String duration(final long ticks) {
        final long seconds = ticks / TICKS_PER_SECOND;
        return String.format(Locale.ROOT, "%03d:%02d:%02d", seconds / SECONDS_PER_HOUR,
                seconds % SECONDS_PER_HOUR / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE);
    }

    /* The name in lines no wider than the cell, word by word, as the folder wrapped icon names. */
    private static List<String> wrap(final Font font, final String text, final int width) {
        final List<String> lines = TextWrap.lines(font, text, width);
        return lines.subList(0, Math.min(DialUpLayout.NAME_LINES, lines.size()));
    }

    /** The folder's colours, as the palette names them. */
    private record Colours(int selection, int selectedInk, int ink, int dialogDim) {
    }
}
